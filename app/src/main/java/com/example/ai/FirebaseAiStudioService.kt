package com.example.ai

import android.content.Context
import android.graphics.Bitmap
import android.media.MediaMetadataRetriever
import android.net.Uri
import android.util.Log
import com.example.data.ColorGradeSettings
import com.example.data.SubtitleCue
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeout
import org.json.JSONArray
import org.json.JSONObject

private const val TAG = "FirebaseAiStudio"
private const val PRIMARY_TIMEOUT_MS = 25_000L
private const val FALLBACK_TIMEOUT_MS = 35_000L

private val TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:429|503|504)\\b")
private val NON_TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:400|401|403)\\b")
private val TRANSIENT_SERVER_ERROR_PHRASES = listOf(
    "unavailable",
    "overloaded",
    "high demand",
    "resource exhausted",
    "resource_exhausted",
    "quota",
    "rate limit",
    "too many requests",
    "deadline exceeded",
)

class FirebaseAiStudioService(private val context: Context) {

    private val subtitleSchema = Schema.obj(
        properties = mapOf(
            "cues" to Schema.array(
                items = Schema.obj(
                    properties = mapOf(
                        "text" to Schema.string(description = "Concise caption phrase (3 to 8 words)"),
                        "startMs" to Schema.integer(description = "Start timestamp in milliseconds"),
                        "endMs" to Schema.integer(description = "End timestamp in milliseconds")
                    )
                ),
                description = "Time-coded subtitle cues covering the video duration"
            )
        )
    )

    private val colorGradeSchema = Schema.obj(
        properties = mapOf(
            "presetName" to Schema.string(description = "Short cinematic look name"),
            "exposure" to Schema.double(description = "Exposure offset from -0.5 to 0.5"),
            "contrast" to Schema.double(description = "Contrast offset from -0.4 to 0.5"),
            "saturation" to Schema.double(description = "Saturation offset from -0.8 to 0.5"),
            "temperature" to Schema.double(description = "Warm/cool temperature from -0.5 to 0.5"),
            "tint" to Schema.double(description = "Green/magenta tint from -0.4 to 0.4"),
            "highlights" to Schema.double(description = "Highlights adjustment from -0.4 to 0.4"),
            "shadows" to Schema.double(description = "Shadows adjustment from -0.4 to 0.4"),
            "vibrance" to Schema.double(description = "Vibrance adjustment from -0.3 to 0.5"),
            "vignette" to Schema.double(description = "Vignette strength from 0.0 to 0.5"),
            "fade" to Schema.double(description = "Matte black lift from 0.0 to 0.35"),
            "sharpen" to Schema.double(description = "Detail sharpen from 0.0 to 0.5"),
            "grain" to Schema.double(description = "Film grain from 0.0 to 0.4"),
            "rationale" to Schema.string(description = "One-sentence colorist explanation")
        )
    )

    private fun subtitleConfig(level: ThinkingLevel) = generationConfig {
        responseMimeType = "application/json"
        responseSchema = subtitleSchema
        maxOutputTokens = 8192
        thinkingConfig = thinkingConfig {
            thinkingLevel = level
        }
    }

    private fun colorConfig(level: ThinkingLevel) = generationConfig {
        responseMimeType = "application/json"
        responseSchema = colorGradeSchema
        maxOutputTokens = 4096
        thinkingConfig = thinkingConfig {
            thinkingLevel = level
        }
    }

    private val primarySubtitleModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-4-hydrogen",
            generationConfig = subtitleConfig(ThinkingLevel.LOW)
        )
    }

    private val fallbackSubtitleModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-3.5-flash-lite",
            generationConfig = subtitleConfig(ThinkingLevel.MINIMAL)
        )
    }

    private val primaryColorModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-4-hydrogen",
            generationConfig = colorConfig(ThinkingLevel.LOW)
        )
    }

    private val fallbackColorModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-3.5-flash-lite",
            generationConfig = colorConfig(ThinkingLevel.MINIMAL)
        )
    }

    private fun isTransientAiFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) {
            return true
        }
        if (e is ServerException) {
            val message = e.message.orEmpty().lowercase()
            if ("app check" in message || NON_TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message)) {
                return false
            }
            return TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message) ||
                TRANSIENT_SERVER_ERROR_PHRASES.any { phrase -> phrase in message }
        }
        return false
    }

    private suspend fun <T> runWithFallback(
        primary: GenerativeModel,
        fallback: GenerativeModel,
        block: suspend (GenerativeModel) -> T
    ): T {
        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) { block(primary) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary model timed out; falling back to gemini-3.5-flash-lite", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientAiFailure(e)) {
                throw e
            }
            Log.w(TAG, "Primary model hit transient error; falling back", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallback) }
    }

    private fun ensureFirebaseInitialized() {
        if (com.google.firebase.FirebaseApp.getApps(context).isEmpty()) {
            com.google.firebase.FirebaseApp.initializeApp(context)
        }
        if (com.google.firebase.FirebaseApp.getApps(context).isEmpty()) {
            throw IllegalStateException(
                "Firebase is not configured in this APK build (google-services.json missing). Add GOOGLE_SERVICES_JSON to GitHub Secrets or build the APK from AI Studio."
            )
        }
    }

    suspend fun generateAutoSubtitles(
        videoUri: String?,
        totalDurationMs: Long,
        language: String,
        spokenNotes: String,
        styleId: String
    ): List<SubtitleCue> {
        ensureFirebaseInitialized()
        val sampleFrames = withContext(Dispatchers.IO) {
            extractSampleFrames(videoUri, totalDurationMs, maxFrames = 3)
        }
        val safeDuration = totalDurationMs.coerceAtLeast(3000L)
        val promptContent = content {
            sampleFrames.forEach { bitmap -> image(bitmap) }
            text(
                buildString {
                    appendLine("You are a pro video editor auto-captioning engine.")
                    appendLine("Generate time-coded, natural subtitle cues in $language for a video of total duration ${safeDuration}ms.")
                    if (spokenNotes.isNotBlank()) {
                        appendLine("Creator speech / transcript / context: \"$spokenNotes\"")
                    } else if (sampleFrames.isNotEmpty()) {
                        appendLine("Transcribe/narrate the visual story and likely spoken commentary matching the sampled video frames.")
                    } else {
                        appendLine("Create engaging creator hook and narration captions tailored to a fast-paced social edit.")
                    }
                    appendLine("Rules:")
                    appendLine("- Keep each cue between 2 and 7 words for punchy readability.")
                    appendLine("- Ensure startMs >= 0, endMs <= $safeDuration, and cues do not overlap.")
                    appendLine("- Generate 4 to 10 cues evenly paced across 0..$safeDuration ms.")
                }
            )
        }

        val jsonString = runWithFallback(primarySubtitleModel, fallbackSubtitleModel) { model ->
            val buffer = StringBuilder()
            model.generateContentStream(promptContent).collect { chunk ->
                buffer.append(chunk.text.orEmpty())
            }
            buffer.toString()
        }

        if (jsonString.isBlank()) {
            throw IllegalStateException("AI returned an empty subtitle response.")
        }

        val root = JSONObject(jsonString)
        val cuesArray = root.optJSONArray("cues") ?: JSONArray()
        val parsed = mutableListOf<SubtitleCue>()
        for (i in 0 until cuesArray.length()) {
            val obj = cuesArray.getJSONObject(i)
            val text = obj.optString("text").trim()
            val start = obj.optLong("startMs", 0L).coerceIn(0L, safeDuration)
            val end = obj.optLong("endMs", (start + 1500L)).coerceIn(start + 350L, safeDuration)
            if (text.isNotEmpty()) {
                parsed.add(
                    SubtitleCue(
                        text = text,
                        startMs = start,
                        endMs = end,
                        styleId = styleId
                    )
                )
            }
        }
        if (parsed.isEmpty()) {
            throw IllegalStateException("No valid subtitle cues were returned.")
        }
        return parsed.sortedBy { it.startMs }
    }

    suspend fun translateSubtitles(
        cues: List<SubtitleCue>,
        targetLanguage: String
    ): List<SubtitleCue> {
        ensureFirebaseInitialized()
        if (cues.isEmpty()) return emptyList()
        val inputJson = JSONArray().apply {
            cues.forEach { cue ->
                put(JSONObject().apply {
                    put("text", cue.text)
                    put("startMs", cue.startMs)
                    put("endMs", cue.endMs)
                })
            }
        }
        val prompt = """
            Translate these video subtitle cues naturally into $targetLanguage while preserving exact startMs and endMs timestamps and concise caption length:
            $inputJson
        """.trimIndent()

        val jsonString = runWithFallback(primarySubtitleModel, fallbackSubtitleModel) { model ->
            val buffer = StringBuilder()
            model.generateContentStream(prompt).collect { chunk ->
                buffer.append(chunk.text.orEmpty())
            }
            buffer.toString()
        }
        val root = JSONObject(jsonString)
        val array = root.optJSONArray("cues") ?: return cues
        return cues.mapIndexed { idx, original ->
            val translated = array.optJSONObject(idx)?.optString("text")?.takeIf { it.isNotBlank() }
            original.copy(text = translated ?: original.text)
        }
    }

    suspend fun analyzeColorGrade(
        videoUri: String?,
        moodPrompt: String
    ): ColorGradeSettings {
        ensureFirebaseInitialized()
        val frame = withContext(Dispatchers.IO) {
            extractSampleFrames(videoUri, 4000L, maxFrames = 1).firstOrNull()
        }
        val promptContent = content {
            if (frame != null) image(frame)
            text(
                buildString {
                    appendLine("You are a master DI film colorist.")
                    if (frame != null) {
                        appendLine("Analyze the lighting, dynamic range, and color palette of this video frame.")
                    }
                    appendLine("Target aesthetic / mood: \"${moodPrompt.ifBlank { "Cinematic balanced filmic grade" }}\".")
                    appendLine("Return calibrated color grading parameters within their specified bounds.")
                }
            )
        }

        val jsonString = runWithFallback(primaryColorModel, fallbackColorModel) { model ->
            val buffer = StringBuilder()
            model.generateContentStream(promptContent).collect { chunk ->
                buffer.append(chunk.text.orEmpty())
            }
            buffer.toString()
        }
        if (jsonString.isBlank()) {
            throw IllegalStateException("AI colorist returned an empty response.")
        }

        val json = JSONObject(jsonString)
        return ColorGradeSettings(
            presetId = "ai_custom",
            exposure = json.optDouble("exposure", 0.0).toFloat().coerceIn(-0.6f, 0.6f),
            contrast = json.optDouble("contrast", 0.15).toFloat().coerceIn(-0.6f, 0.6f),
            saturation = json.optDouble("saturation", 0.1).toFloat().coerceIn(-1f, 0.7f),
            temperature = json.optDouble("temperature", 0.0).toFloat().coerceIn(-0.6f, 0.6f),
            tint = json.optDouble("tint", 0.0).toFloat().coerceIn(-0.5f, 0.5f),
            highlights = json.optDouble("highlights", 0.0).toFloat().coerceIn(-0.5f, 0.5f),
            shadows = json.optDouble("shadows", 0.0).toFloat().coerceIn(-0.5f, 0.5f),
            vibrance = json.optDouble("vibrance", 0.15).toFloat().coerceIn(-0.4f, 0.6f),
            vignette = json.optDouble("vignette", 0.15).toFloat().coerceIn(0f, 0.6f),
            fade = json.optDouble("fade", 0.0).toFloat().coerceIn(0f, 0.4f),
            sharpen = json.optDouble("sharpen", 0.15).toFloat().coerceIn(0f, 0.6f),
            grain = json.optDouble("grain", 0.05).toFloat().coerceIn(0f, 0.5f),
            aiRationale = json.optString("rationale", "Balanced cinematic tone curve applied.")
        )
    }

    private fun extractSampleFrames(
        uriString: String?,
        durationMs: Long,
        maxFrames: Int
    ): List<Bitmap> {
        if (uriString.isNullOrBlank()) return emptyList()
        val retriever = MediaMetadataRetriever()
        return try {
            retriever.setDataSource(context, Uri.parse(uriString))
            val safeDur = durationMs.coerceAtLeast(1000L)
            (0 until maxFrames).mapNotNull { idx ->
                val timeUs = ((safeDur * (idx + 1)) / (maxFrames + 1)) * 1000L
                retriever.getFrameAtTime(timeUs, MediaMetadataRetriever.OPTION_CLOSEST_SYNC)?.let { raw ->
                    scaleBitmapDown(raw, 480)
                }
            }
        } catch (e: Exception) {
            Log.w(TAG, "Frame extraction skipped for AI prompt: ${e.message}")
            emptyList()
        } finally {
            runCatching { retriever.release() }
        }
    }

    private fun scaleBitmapDown(bitmap: Bitmap, maxWidth: Int): Bitmap {
        if (bitmap.width <= maxWidth) return bitmap
        val ratio = maxWidth.toFloat() / bitmap.width.toFloat()
        val height = (bitmap.height * ratio).toInt().coerceAtLeast(1)
        return Bitmap.createScaledBitmap(bitmap, maxWidth, height, true)
    }
}
