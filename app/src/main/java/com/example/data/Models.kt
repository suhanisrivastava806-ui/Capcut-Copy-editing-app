package com.example.data

import com.squareup.moshi.JsonClass
import java.util.UUID

enum class AspectRatioPreset(val label: String, val widthRatio: Int, val heightRatio: Int) {
    PORTRAIT_9_16("9:16", 9, 16),
    LANDSCAPE_16_9("16:9", 16, 9),
    SQUARE_1_1("1:1", 1, 1),
    SOCIAL_4_5("4:5", 4, 5),
    CINEMA_21_9("21:9", 21, 9)
}

enum class ExportResolution(val label: String, val shortSide: Int, val longSide: Int, val defaultBitrateMbps: Int) {
    HD_720P("720p HD", 720, 1280, 8),
    FHD_1080P("1080p FHD", 1080, 1920, 16),
    QHD_2K("2K QHD", 1440, 2560, 28),
    UHD_4K("4K UHD", 2160, 3840, 48)
}

enum class ExportCodec(val label: String, val mimeType: String) {
    H264("H.264 (AVC)", "video/avc"),
    H265("H.265 (HEVC)", "video/hevc")
}

enum class BlendModeOption(val label: String) {
    NORMAL("Normal"),
    SCREEN("Screen"),
    MULTIPLY("Multiply"),
    OVERLAY("Overlay"),
    ADD("Linear Dodge"),
    SOFT_LIGHT("Soft Light"),
    DIFFERENCE("Difference"),
    COLOR_DODGE("Color Dodge")
}

enum class MaskShape(val label: String) {
    NONE("None"),
    LINEAR("Linear Split"),
    MIRROR("Mirror Split"),
    CIRCLE("Circle"),
    RECTANGLE("Rectangle"),
    STAR("Star"),
    HEART("Heart"),
    DIAMOND("Diamond")
}

enum class KeyframeProperty(val label: String, val defaultVal: Float, val minVal: Float, val maxVal: Float) {
    POSITION_X("Pos X", 0f, -1f, 1f),
    POSITION_Y("Pos Y", 0f, -1f, 1f),
    SCALE("Scale", 1f, 0.2f, 3f),
    ROTATION("Rotation", 0f, -180f, 180f),
    OPACITY("Opacity", 1f, 0f, 1f),
    VOLUME("Volume", 1f, 0f, 2f)
}

enum class KeyframeEasing(val label: String) {
    LINEAR("Linear"),
    EASE_IN("Ease In"),
    EASE_OUT("Ease Out"),
    EASE_IN_OUT("Ease In-Out"),
    SPRING("Spring")
}

@JsonClass(generateAdapter = true)
data class Keyframe(
    val id: String = UUID.randomUUID().toString(),
    val timeOffsetMs: Long,
    val property: KeyframeProperty,
    val value: Float,
    val easing: KeyframeEasing = KeyframeEasing.EASE_IN_OUT
)

@JsonClass(generateAdapter = true)
data class MaskConfig(
    val shape: MaskShape = MaskShape.NONE,
    val feather: Float = 0.08f,
    val scale: Float = 0.72f,
    val rotationDeg: Float = 0f,
    val centerX: Float = 0.5f,
    val centerY: Float = 0.5f,
    val inverted: Boolean = false
)

@JsonClass(generateAdapter = true)
data class ChromaKeyConfig(
    val enabled: Boolean = false,
    val keyColorHex: Long = 0xFF00FF00L,
    val intensity: Float = 0.35f,
    val shadowEdge: Float = 0.2f,
    val spillSuppression: Float = 0.4f,
    val autoCutoutPortrait: Boolean = false,
    val backdropHex: Long = 0xFF10131CL
)

@JsonClass(generateAdapter = true)
data class ColorGradeSettings(
    val presetId: String = "original",
    val exposure: Float = 0f,       // -1f..1f
    val contrast: Float = 0f,       // -1f..1f
    val saturation: Float = 0f,     // -1f..1f
    val temperature: Float = 0f,    // -1f..1f
    val tint: Float = 0f,           // -1f..1f
    val highlights: Float = 0f,     // -1f..1f
    val shadows: Float = 0f,        // -1f..1f
    val vibrance: Float = 0f,       // -1f..1f
    val vignette: Float = 0f,       // 0f..1f
    val fade: Float = 0f,           // 0f..1f
    val sharpen: Float = 0f,        // 0f..1f
    val grain: Float = 0f,          // 0f..1f
    val aiRationale: String = ""
)

@JsonClass(generateAdapter = true)
data class VideoClip(
    val id: String = UUID.randomUUID().toString(),
    val uriString: String,
    val displayName: String,
    val isImage: Boolean = false,
    val sourceDurationMs: Long = 8000L,
    val trimStartMs: Long = 0L,
    val trimEndMs: Long = 8000L,
    val speed: Float = 1f,
    val isReversed: Boolean = false,
    val volume: Float = 1f,
    val pan: Float = 0f,
    val fadeInMs: Long = 0L,
    val fadeOutMs: Long = 0L,
    val voiceEffectId: String = "natural",
    val rotationDeg: Float = 0f,
    val flipHorizontal: Boolean = false,
    val flipVertical: Boolean = false,
    val scale: Float = 1f,
    val offsetX: Float = 0f,
    val offsetY: Float = 0f,
    val opacity: Float = 1f,
    val blendMode: BlendModeOption = BlendModeOption.NORMAL,
    val mask: MaskConfig = MaskConfig(),
    val chromaKey: ChromaKeyConfig = ChromaKeyConfig(),
    val colorGrade: ColorGradeSettings = ColorGradeSettings(),
    val transitionInId: String = "cut",
    val transitionDurationMs: Long = 500L,
    val videoFxId: String = "none",
    val keyframes: List<Keyframe> = emptyList()
) {
    val effectiveDurationMs: Long
        get() = (((trimEndMs - trimStartMs).coerceAtLeast(300L)) / speed.coerceIn(0.1f, 10f)).toLong()
}

@JsonClass(generateAdapter = true)
data class PipOverlayClip(
    val id: String = UUID.randomUUID().toString(),
    val uriString: String,
    val displayName: String,
    val isImage: Boolean = false,
    val startTimeMs: Long = 0L,
    val durationMs: Long = 5000L,
    val offsetX: Float = 0.22f,   // normalized -0.5..0.5
    val offsetY: Float = -0.22f,
    val scale: Float = 0.36f,
    val rotationDeg: Float = 0f,
    val opacity: Float = 1f,
    val cornerRadiusDp: Float = 12f,
    val borderWidthDp: Float = 2f,
    val blendMode: BlendModeOption = BlendModeOption.NORMAL,
    val mask: MaskConfig = MaskConfig(),
    val chromaKey: ChromaKeyConfig = ChromaKeyConfig(),
    val keyframes: List<Keyframe> = emptyList()
)

@JsonClass(generateAdapter = true)
data class AudioTrackClip(
    val id: String = UUID.randomUUID().toString(),
    val uriString: String,
    val title: String,
    val trackLane: String = "Music", // Music, SFX, Voiceover
    val startTimeMs: Long = 0L,
    val durationMs: Long = 10000L,
    val volume: Float = 0.85f,
    val pan: Float = 0f,             // -1f (L) .. 1f (R)
    val fadeInMs: Long = 400L,
    val fadeOutMs: Long = 600L,
    val bassBoost: Float = 0f,       // 0f..1f
    val trebleBoost: Float = 0f,     // 0f..1f
    val denoiseEnabled: Boolean = false,
    val duckingEnabled: Boolean = false,
    val voiceEffectId: String = "natural",
    val isMuted: Boolean = false,
    val isSolo: Boolean = false
)

enum class SubtitleAnimType(val label: String) {
    NONE("Static"),
    POP("Bounce Pop"),
    KARAOKE("Karaoke"),
    WORD_PILL("Word Pill"),
    TYPEWRITER("Typewriter"),
    SLIDE_UP("Slide Up"),
    GLOW_PULSE("Glow Pulse"),
    FADE("Soft Fade"),
    KINETIC_TILT("Kinetic Tilt")
}

@JsonClass(generateAdapter = true)
data class SubtitleCue(
    val id: String = UUID.randomUUID().toString(),
    val text: String,
    val startMs: Long,
    val endMs: Long,
    val styleId: String = "viral_cyan_pop",
    val posYNormalized: Float = 0.78f,
    val fontSizeScale: Float = 1f
)

@JsonClass(generateAdapter = true)
data class TrackVisibilityState(
    val videoLocked: Boolean = false,
    val videoMuted: Boolean = false,
    val pipLocked: Boolean = false,
    val pipHidden: Boolean = false,
    val audioLocked: Boolean = false,
    val audioMuted: Boolean = false,
    val subtitleLocked: Boolean = false,
    val subtitleHidden: Boolean = false,
    val fxLocked: Boolean = false,
    val fxHidden: Boolean = false
)

@JsonClass(generateAdapter = true)
data class ExportSettings(
    val resolution: ExportResolution = ExportResolution.UHD_4K,
    val fps: Int = 60,
    val codec: ExportCodec = ExportCodec.H265,
    val bitrateMbps: Int = 48
)

@JsonClass(generateAdapter = true)
data class VideoProject(
    val id: String = UUID.randomUUID().toString(),
    val title: String = "Untitled Edit",
    val updatedAtMs: Long = System.currentTimeMillis(),
    val aspectRatio: AspectRatioPreset = AspectRatioPreset.PORTRAIT_9_16,
    val mainClips: List<VideoClip> = emptyList(),
    val pipClips: List<PipOverlayClip> = emptyList(),
    val audioClips: List<AudioTrackClip> = emptyList(),
    val subtitles: List<SubtitleCue> = emptyList(),
    val activeSubtitleStyleId: String = "viral_cyan_pop",
    val globalVideoFxId: String = "none",
    val masterVolume: Float = 1f,
    val trackState: TrackVisibilityState = TrackVisibilityState(),
    val exportSettings: ExportSettings = ExportSettings()
) {
    val totalDurationMs: Long
        get() {
            val mainDur = mainClips.sumOf { it.effectiveDurationMs }
            val pipEnd = pipClips.maxOfOrNull { it.startTimeMs + it.durationMs } ?: 0L
            val audioEnd = audioClips.maxOfOrNull { it.startTimeMs + it.durationMs } ?: 0L
            val subEnd = subtitles.maxOfOrNull { it.endMs } ?: 0L
            return maxOf(mainDur, pipEnd, audioEnd, subEnd, 5000L)
        }
}
