package com.example.media

import android.content.ContentValues
import android.content.Context
import android.graphics.Matrix
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.os.Handler
import android.os.Looper
import android.provider.MediaStore
import android.text.SpannableString
import android.text.style.ForegroundColorSpan
import androidx.annotation.OptIn
import androidx.media3.common.Effect
import androidx.media3.common.MediaItem
import androidx.media3.common.MimeTypes
import androidx.media3.common.audio.AudioProcessor
import androidx.media3.common.audio.ChannelMixingAudioProcessor
import androidx.media3.common.audio.ChannelMixingMatrix
import androidx.media3.common.audio.SonicAudioProcessor
import androidx.media3.common.util.UnstableApi
import androidx.media3.effect.Contrast
import androidx.media3.effect.HslAdjustment
import androidx.media3.effect.MatrixTransformation
import androidx.media3.effect.OverlayEffect
import androidx.media3.effect.Presentation
import androidx.media3.effect.RgbAdjustment
import androidx.media3.effect.ScaleAndRotateTransformation
import androidx.media3.effect.TextOverlay
import androidx.media3.transformer.Composition
import androidx.media3.transformer.DefaultEncoderFactory
import androidx.media3.transformer.EditedMediaItem
import androidx.media3.transformer.EditedMediaItemSequence
import androidx.media3.transformer.Effects
import androidx.media3.transformer.ExportException
import androidx.media3.transformer.ExportResult
import androidx.media3.transformer.ProgressHolder
import androidx.media3.transformer.Transformer
import androidx.media3.transformer.VideoEncoderSettings
import com.example.data.AspectRatioPreset
import com.example.data.ExportCodec
import com.example.data.KeyframeProperty
import com.example.data.SubtitleStylesCatalog
import com.example.data.VideoClip
import com.example.data.VideoProject
import com.example.data.VoicePresetCatalog
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileInputStream

sealed interface ExportUiState {
    data object Idle : ExportUiState
    data class Exporting(val progressPercent: Int, val stageLabel: String) : ExportUiState
    data class Completed(val outputFile: File, val fileSizeBytes: Long, val resolutionLabel: String) : ExportUiState
    data class Failed(val message: String) : ExportUiState
}

@OptIn(UnstableApi::class)
class VideoExportEngine(private val context: Context) {

    private var activeTransformer: Transformer? = null
    private val mainHandler = Handler(Looper.getMainLooper())

    fun startExport(
        project: VideoProject,
        onStateChange: (ExportUiState) -> Unit
    ) {
        if (project.mainClips.isEmpty()) {
            onStateChange(ExportUiState.Failed("Add at least one video or image clip before exporting."))
            return
        }

        val exportDir = File(context.filesDir, "exports").apply { mkdirs() }
        val safeName = project.title.replace(Regex("[^A-Za-z0-9_-]"), "_").ifBlank { "CutStudio_Edit" }
        val outFile = File(exportDir, "${safeName}_${System.currentTimeMillis()}.mp4")

        val (targetW, targetH) = resolveTargetDimensions(project.aspectRatio, project.exportSettings.resolution.shortSide, project.exportSettings.resolution.longSide)
        val settings = project.exportSettings

        try {
            val editedVideoItems = project.mainClips.map { clip ->
                buildEditedVideoItem(clip, project, targetW, targetH)
            }

            val sequences = mutableListOf<EditedMediaItemSequence>()
            val mainSequence = if (project.trackState.videoMuted) {
                EditedMediaItemSequence.withVideoFrom(editedVideoItems)
            } else {
                EditedMediaItemSequence.withAudioAndVideoFrom(editedVideoItems)
            }
            sequences.add(mainSequence)

            // Mix additional non-muted audio tracks (Music, SFX, Voiceover) into the Composition
            if (!project.trackState.audioMuted) {
                val activeAudioClips = project.audioClips.filter { !it.isMuted && it.uriString.isNotBlank() }
                if (activeAudioClips.isNotEmpty()) {
                    val audioItems = activeAudioClips.map { audio ->
                        val gain = (audio.volume * project.masterVolume).coerceIn(0f, 2f)
                        val voice = VoicePresetCatalog.presets.firstOrNull { it.id == audio.voiceEffectId }
                        val processors = buildAudioProcessors(
                            volumeGain = gain,
                            pitch = voice?.pitchFactor ?: 1f,
                            speed = voice?.speedFactor ?: 1f
                        )
                        EditedMediaItem.Builder(MediaItem.fromUri(Uri.parse(audio.uriString)))
                            .setEffects(Effects(processors, emptyList()))
                            .build()
                    }
                    sequences.add(EditedMediaItemSequence.withAudioFrom(audioItems))
                }
            }

            // Composition-wide presentation scaling (supports 4K UHD 3840x2160, 2K, 1080p, 720p) + Subtitle overlays
            val compEffects = buildList<Effect> {
                add(Presentation.createForWidthAndHeight(targetW, targetH, Presentation.LAYOUT_SCALE_TO_FIT_WITH_CROP))
                if (!project.trackState.subtitleHidden && project.subtitles.isNotEmpty()) {
                    val firstSub = project.subtitles.first()
                    val style = SubtitleStylesCatalog.byId(firstSub.styleId)
                    val colorInt = android.graphics.Color.argb(
                        (style.textColor.alpha * 255).toInt(),
                        (style.textColor.red * 255).toInt(),
                        (style.textColor.green * 255).toInt(),
                        (style.textColor.blue * 255).toInt()
                    )
                    val spannable = SpannableString(firstSub.text).apply {
                        setSpan(ForegroundColorSpan(colorInt), 0, length, 0)
                    }
                    add(OverlayEffect(listOf(TextOverlay.createStaticTextOverlay(spannable))))
                }
            }

            val composition = Composition.Builder(sequences)
                .setEffects(Effects(emptyList(), compEffects))
                .build()

            val encoderFactory = DefaultEncoderFactory.Builder(context)
                .setRequestedVideoEncoderSettings(
                    VideoEncoderSettings.Builder()
                        .setBitrate(settings.bitrateMbps * 1_000_000)
                        .build()
                )
                .build()

            val mimeType = if (settings.codec == ExportCodec.H265) MimeTypes.VIDEO_H265 else MimeTypes.VIDEO_H264

            val transformer = Transformer.Builder(context)
                .setVideoMimeType(mimeType)
                .setAudioMimeType(MimeTypes.AUDIO_AAC)
                .setEncoderFactory(encoderFactory)
                .addListener(object : Transformer.Listener {
                    override fun onCompleted(composition: Composition, exportResult: ExportResult) {
                        onStateChange(
                            ExportUiState.Completed(
                                outputFile = outFile,
                                fileSizeBytes = outFile.length(),
                                resolutionLabel = "${settings.resolution.label} (${targetW}×${targetH}) • ${settings.fps}fps"
                            )
                        )
                    }

                    override fun onError(
                        composition: Composition,
                        exportResult: ExportResult,
                        exception: ExportException
                    ) {
                        onStateChange(
                            ExportUiState.Failed(
                                exception.localizedMessage ?: "Media3 export failed on this device."
                            )
                        )
                    }
                })
                .build()

            activeTransformer = transformer
            onStateChange(ExportUiState.Exporting(2, "Initializing ${settings.resolution.label} encoder..."))
            transformer.start(composition, outFile.absolutePath)

            val progressHolder = ProgressHolder()
            mainHandler.post(object : Runnable {
                override fun run() {
                    val current = activeTransformer ?: return
                    val state = current.getProgress(progressHolder)
                    if (state == Transformer.PROGRESS_STATE_AVAILABLE) {
                        val pct = progressHolder.progress.coerceIn(0, 99)
                        onStateChange(ExportUiState.Exporting(pct, "Rendering ${settings.resolution.label} (${settings.codec.label})..."))
                        mainHandler.postDelayed(this, 250L)
                    } else if (state == Transformer.PROGRESS_STATE_WAITING_FOR_AVAILABILITY) {
                        onStateChange(ExportUiState.Exporting(5, "Preparing timeline tracks..."))
                        mainHandler.postDelayed(this, 250L)
                    }
                }
            })
        } catch (e: Exception) {
            onStateChange(ExportUiState.Failed(e.localizedMessage ?: "Unable to configure Media3 export."))
        }
    }

    fun cancelExport() {
        runCatching { activeTransformer?.cancel() }
        activeTransformer = null
    }

    private fun buildEditedVideoItem(
        clip: VideoClip,
        project: VideoProject,
        targetW: Int,
        targetH: Int
    ): EditedMediaItem {
        val mediaItemBuilder = MediaItem.Builder().setUri(Uri.parse(clip.uriString))
        if (clip.isImage) {
            mediaItemBuilder.setImageDurationMs(clip.effectiveDurationMs)
        } else {
            mediaItemBuilder.setClippingConfiguration(
                MediaItem.ClippingConfiguration.Builder()
                    .setStartPositionMs(clip.trimStartMs)
                    .setEndPositionMs(clip.trimEndMs.coerceAtLeast(clip.trimStartMs + 500L))
                    .build()
            )
        }

        val videoEffects = mutableListOf<Effect>()

        // Rotation & Flip/Scale
        val sx = (if (clip.flipHorizontal) -1f else 1f) * clip.scale
        val sy = (if (clip.flipVertical) -1f else 1f) * clip.scale
        if (clip.rotationDeg != 0f || sx != 1f || sy != 1f) {
            videoEffects.add(
                ScaleAndRotateTransformation.Builder()
                    .setRotationDegrees(-clip.rotationDeg)
                    .setScale(sx, sy)
                    .build()
            )
        }

        // Keyframe animation matrix transformation
        if (clip.keyframes.isNotEmpty()) {
            videoEffects.add(MatrixTransformation { presentationTimeUs ->
                val tMs = presentationTimeUs / 1000L
                val m = Matrix()
                val kfScale = KeyframeInterpolator.evaluateProperty(clip.keyframes, KeyframeProperty.SCALE, tMs, 1f)
                val kfRot = KeyframeInterpolator.evaluateProperty(clip.keyframes, KeyframeProperty.ROTATION, tMs, 0f)
                val kfX = KeyframeInterpolator.evaluateProperty(clip.keyframes, KeyframeProperty.POSITION_X, tMs, 0f)
                val kfY = KeyframeInterpolator.evaluateProperty(clip.keyframes, KeyframeProperty.POSITION_Y, tMs, 0f)
                m.postScale(kfScale, kfScale)
                m.postRotate(-kfRot)
                m.postTranslate(kfX, kfY)
                m
            })
        }

        // Color grading adjustments (Exposure, Contrast, Saturation, Temperature/Tint)
        val cg = clip.colorGrade
        if (cg.contrast != 0f) {
            videoEffects.add(Contrast(cg.contrast.coerceIn(-0.9f, 0.9f)))
        }
        if (cg.saturation != 0f || cg.exposure != 0f) {
            videoEffects.add(
                HslAdjustment.Builder()
                    .adjustSaturation((cg.saturation * 100f).coerceIn(-100f, 100f))
                    .adjustLightness((cg.exposure * 50f).coerceIn(-100f, 100f))
                    .build()
            )
        }
        if (cg.temperature != 0f || cg.tint != 0f) {
            val rScale = (1f + cg.temperature * 0.35f).coerceIn(0.5f, 1.5f)
            val gScale = (1f - cg.tint * 0.25f).coerceIn(0.5f, 1.5f)
            val bScale = (1f - cg.temperature * 0.35f).coerceIn(0.5f, 1.5f)
            videoEffects.add(
                RgbAdjustment.Builder()
                    .setRedScale(rScale)
                    .setGreenScale(gScale)
                    .setBlueScale(bScale)
                    .build()
            )
        }

        videoEffects.add(Presentation.createForWidthAndHeight(targetW, targetH, Presentation.LAYOUT_SCALE_TO_FIT_WITH_CROP))

        val voice = VoicePresetCatalog.presets.firstOrNull { it.id == clip.voiceEffectId }
        val audioProcessors = buildAudioProcessors(
            volumeGain = (clip.volume * project.masterVolume).coerceIn(0f, 2f),
            pitch = voice?.pitchFactor ?: 1f,
            speed = (clip.speed * (voice?.speedFactor ?: 1f)).coerceIn(0.25f, 4f)
        )

        val builder = EditedMediaItem.Builder(mediaItemBuilder.build())
            .setEffects(Effects(audioProcessors, videoEffects))
        if (clip.isImage) {
            builder.setFrameRate(project.exportSettings.fps)
        }
        return builder.build()
    }

    private fun buildAudioProcessors(
        volumeGain: Float,
        pitch: Float,
        speed: Float
    ): List<AudioProcessor> {
        val processors = mutableListOf<AudioProcessor>()
        if (pitch != 1f || speed != 1f) {
            val sonic = SonicAudioProcessor().apply {
                setPitch(pitch.coerceIn(0.4f, 2.5f))
                setSpeed(speed.coerceIn(0.25f, 4f))
            }
            processors.add(sonic)
        }
        if (volumeGain != 1f) {
            val mixer = ChannelMixingAudioProcessor()
            val gainMatrix = ChannelMixingMatrix.createForConstantGain(2, 2).scaleBy(volumeGain)
            mixer.putChannelMixingMatrix(gainMatrix)
            mixer.putChannelMixingMatrix(ChannelMixingMatrix.createForConstantGain(1, 1).scaleBy(volumeGain))
            processors.add(mixer)
        }
        return processors
    }

    private fun resolveTargetDimensions(
        aspect: AspectRatioPreset,
        shortSide: Int,
        longSide: Int
    ): Pair<Int, Int> {
        val raw = when (aspect) {
            AspectRatioPreset.PORTRAIT_9_16 -> shortSide to longSide
            AspectRatioPreset.LANDSCAPE_16_9 -> longSide to shortSide
            AspectRatioPreset.SQUARE_1_1 -> shortSide to shortSide
            AspectRatioPreset.SOCIAL_4_5 -> shortSide to ((shortSide * 5) / 4)
            AspectRatioPreset.CINEMA_21_9 -> longSide to ((longSide * 9) / 21)
        }
        // Ensure even dimensions for hardware H.264/H.265 codecs
        return (raw.first and 1.inv()) to (raw.second and 1.inv())
    }

    suspend fun saveExportToGallery(file: File, displayName: String): Uri? = withContext(Dispatchers.IO) {
        val values = ContentValues().apply {
            put(MediaStore.Video.Media.DISPLAY_NAME, "$displayName.mp4")
            put(MediaStore.Video.Media.MIME_TYPE, "video/mp4")
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                put(MediaStore.Video.Media.RELATIVE_PATH, "${Environment.DIRECTORY_MOVIES}/CutStudio")
                put(MediaStore.Video.Media.IS_PENDING, 1)
            }
        }
        val resolver = context.contentResolver
        val uri = resolver.insert(MediaStore.Video.Media.EXTERNAL_CONTENT_URI, values) ?: return@withContext null
        try {
            resolver.openOutputStream(uri)?.use { out ->
                FileInputStream(file).use { input ->
                    input.copyTo(out)
                }
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                values.clear()
                values.put(MediaStore.Video.Media.IS_PENDING, 0)
                resolver.update(uri, values, null, null)
            }
            uri
        } catch (_: Exception) {
            runCatching { resolver.delete(uri, null, null) }
            null
        }
    }
}
