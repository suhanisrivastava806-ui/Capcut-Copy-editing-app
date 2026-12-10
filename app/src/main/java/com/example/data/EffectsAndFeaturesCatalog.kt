package com.example.data

import androidx.compose.ui.graphics.Color

data class ColorPreset(
    val id: String,
    val name: String,
    val badgeColor: Color,
    val grade: ColorGradeSettings
)

data class TransitionPreset(
    val id: String,
    val name: String,
    val category: String
)

data class VoicePreset(
    val id: String,
    val name: String,
    val pitchFactor: Float,
    val speedFactor: Float,
    val echoAmount: Float,
    val bassBoost: Float,
    val description: String
)

data class VideoFxPreset(
    val id: String,
    val name: String,
    val accentColor: Color,
    val description: String
)

enum class EditorTab(val label: String) {
    TRANSFORM("Edit"),
    PIP_MASK("PiP & Mask"),
    KEYFRAME("Keyframe"),
    CHROMA("Chroma Key"),
    SUBTITLES("Subtitles"),
    COLOR("Color & AI"),
    TRANSITIONS("Transitions"),
    AUDIO("Audio & Voice")
}

data class ProFeatureItem(
    val id: String,
    val name: String,
    val category: String,
    val targetTab: EditorTab,
    val description: String
)

object ColorPresetCatalog {
    val presets = listOf(
        ColorPreset("original", "Original", Color(0xFF64748B), ColorGradeSettings("original")),
        ColorPreset("teal_orange", "Teal & Orange", Color(0xFF00BCD4), ColorGradeSettings("teal_orange", exposure = 0.08f, contrast = 0.28f, saturation = 0.22f, temperature = 0.22f, tint = -0.14f, shadows = -0.18f, vibrance = 0.32f, vignette = 0.25f)),
        ColorPreset("kodak_portra", "Kodak Portra", Color(0xFFF59E0B), ColorGradeSettings("kodak_portra", exposure = 0.12f, contrast = 0.12f, saturation = -0.05f, temperature = 0.18f, highlights = -0.15f, shadows = 0.14f, fade = 0.18f, grain = 0.22f)),
        ColorPreset("cyberpunk", "Cyberpunk Neon", Color(0xFFD946EF), ColorGradeSettings("cyberpunk", contrast = 0.35f, saturation = 0.45f, temperature = -0.35f, tint = 0.38f, vibrance = 0.48f, vignette = 0.35f)),
        ColorPreset("noir_bw", "Cinema Noir", Color(0xFF1E293B), ColorGradeSettings("noir_bw", contrast = 0.42f, saturation = -1.0f, highlights = 0.20f, shadows = -0.25f, vignette = 0.42f, grain = 0.28f)),
        ColorPreset("golden_hour", "Golden Hour", Color(0xFFFF9800), ColorGradeSettings("golden_hour", exposure = 0.15f, contrast = 0.15f, saturation = 0.25f, temperature = 0.48f, highlights = 0.15f, vibrance = 0.30f)),
        ColorPreset("nordic_mood", "Moody Nordic", Color(0xFF38BDF8), ColorGradeSettings("nordic_mood", exposure = -0.08f, contrast = 0.24f, saturation = -0.28f, temperature = -0.32f, shadows = -0.15f, fade = 0.12f)),
        ColorPreset("fuji_velvia", "Fuji Velvia", Color(0xFF10B981), ColorGradeSettings("fuji_velvia", contrast = 0.26f, saturation = 0.42f, vibrance = 0.44f, sharpen = 0.25f)),
        ColorPreset("pastel_dream", "Pastel Dream", Color(0xFFF472B6), ColorGradeSettings("pastel_dream", exposure = 0.18f, contrast = -0.18f, saturation = -0.12f, tint = 0.22f, fade = 0.32f)),
        ColorPreset("bleach_bypass", "Bleach Bypass", Color(0xFF94A3B8), ColorGradeSettings("bleach_bypass", contrast = 0.48f, saturation = -0.45f, highlights = 0.24f, sharpen = 0.35f)),
        ColorPreset("vintage_70s", "Vintage 70s", Color(0xFFD97706), ColorGradeSettings("vintage_70s", contrast = -0.08f, saturation = -0.15f, temperature = 0.34f, fade = 0.28f, grain = 0.38f, vignette = 0.30f)),
        ColorPreset("arctic_blue", "Arctic Ice", Color(0xFF0EA5E9), ColorGradeSettings("arctic_blue", exposure = 0.08f, contrast = 0.18f, temperature = -0.45f, tint = -0.10f, highlights = 0.18f)),
        ColorPreset("sunset_coral", "Sunset Coral", Color(0xFFF43F5E), ColorGradeSettings("sunset_coral", exposure = 0.10f, saturation = 0.28f, temperature = 0.32f, tint = 0.24f, vibrance = 0.35f)),
        ColorPreset("emerald_forest", "Emerald Tone", Color(0xFF059669), ColorGradeSettings("emerald_forest", contrast = 0.22f, temperature = -0.12f, tint = -0.28f, shadows = -0.16f)),
        ColorPreset("vhs_analog", "VHS Analog", Color(0xFF8B5CF6), ColorGradeSettings("vhs_analog", contrast = 0.10f, saturation = 0.15f, tint = 0.18f, fade = 0.22f, grain = 0.45f)),
        ColorPreset("high_editorial", "Editorial Crisp", Color(0xFFE2E8F0), ColorGradeSettings("high_editorial", exposure = 0.06f, contrast = 0.32f, saturation = -0.08f, sharpen = 0.45f)),
        ColorPreset("soft_matte", "Soft Matte", Color(0xFF78716C), ColorGradeSettings("soft_matte", contrast = -0.12f, shadows = 0.22f, fade = 0.35f)),
        ColorPreset("warm_espresso", "Warm Espresso", Color(0xFF92400E), ColorGradeSettings("warm_espresso", exposure = -0.06f, contrast = 0.25f, temperature = 0.36f, shadows = -0.22f, vignette = 0.28f)),
        ColorPreset("tokyo_night", "Tokyo Midnight", Color(0xFF6366F1), ColorGradeSettings("tokyo_night", exposure = -0.10f, contrast = 0.34f, temperature = -0.28f, tint = 0.22f, vibrance = 0.36f)),
        ColorPreset("desert_sand", "Desert Dune", Color(0xFFEAB308), ColorGradeSettings("desert_sand", exposure = 0.12f, saturation = -0.10f, temperature = 0.40f, highlights = -0.12f)),
        ColorPreset("silver_chrome", "Silver Chrome", Color(0xFFCBD5E1), ColorGradeSettings("silver_chrome", contrast = 0.38f, saturation = -0.78f, sharpen = 0.35f)),
        ColorPreset("vaporwave", "Vaporwave", Color(0xFFEC4899), ColorGradeSettings("vaporwave", saturation = 0.40f, temperature = -0.24f, tint = 0.46f, fade = 0.14f)),
        ColorPreset("cinema_log", "Rec.709 Boost", Color(0xFF00E5FF), ColorGradeSettings("cinema_log", contrast = 0.30f, saturation = 0.20f, shadows = -0.12f, highlights = 0.10f, sharpen = 0.20f)),
        ColorPreset("horror_slate", "Thriller Slate", Color(0xFF475569), ColorGradeSettings("horror_slate", exposure = -0.18f, contrast = 0.40f, saturation = -0.42f, temperature = -0.30f, vignette = 0.50f))
    )
}

object TransitionCatalog {
    val presets = listOf(
        TransitionPreset("cut", "Hard Cut", "Basic"),
        TransitionPreset("cross_dissolve", "Cross Dissolve", "Basic"),
        TransitionPreset("fade_black", "Fade Through Black", "Basic"),
        TransitionPreset("fade_white", "Flash White", "Light"),
        TransitionPreset("slide_left", "Slide Left", "Motion"),
        TransitionPreset("slide_right", "Slide Right", "Motion"),
        TransitionPreset("slide_up", "Slide Up", "Motion"),
        TransitionPreset("whip_pan", "Whip Pan Blur", "Motion"),
        TransitionPreset("zoom_in", "Crash Zoom In", "Zoom"),
        TransitionPreset("zoom_out", "Pull Zoom Out", "Zoom"),
        TransitionPreset("spin_360", "Spin 360°", "Zoom"),
        TransitionPreset("glitch_split", "RGB Glitch", "Digital"),
        TransitionPreset("light_leak", "Warm Light Leak", "Light"),
        TransitionPreset("radial_wipe", "Clock Wipe", "Shape"),
        TransitionPreset("barn_door", "Cinema Split", "Shape"),
        TransitionPreset("iris_circle", "Iris Circle", "Shape"),
        TransitionPreset("blur_dissolve", "Gaussian Blur", "Blur"),
        TransitionPreset("film_burn", "35mm Film Burn", "Light"),
        TransitionPreset("strobe_cut", "Strobe Pulse", "Digital"),
        TransitionPreset("elastic_bounce", "Elastic Bounce", "Motion")
    )
}

object VoicePresetCatalog {
    val presets = listOf(
        VoicePreset("natural", "Natural", 1.0f, 1.0f, 0f, 0f, "Clean unprocessed vocal"),
        VoicePreset("chipmunk", "Chipmunk", 1.55f, 1.0f, 0f, 0f, "High-pitched helium cartoon"),
        VoicePreset("deep_bass", "Deep Bass", 0.72f, 1.0f, 0.1f, 0.6f, "Cinematic trailer baritone"),
        VoicePreset("robot", "Cyber Robot", 0.92f, 1.0f, 0.45f, 0.3f, "Metallic vocoder resonance"),
        VoicePreset("megaphone", "Megaphone", 1.08f, 1.0f, 0.15f, -0.3f, "Mid-focused bullhorn PA"),
        VoicePreset("echo_cave", "Echo Cave", 0.96f, 1.0f, 0.85f, 0.25f, "Deep cavern delay reflection"),
        VoicePreset("helium", "Helium", 1.85f, 1.04f, 0f, 0f, "Ultra-bright playful pitch"),
        VoicePreset("monster", "Titan Monster", 0.58f, 0.94f, 0.35f, 0.85f, "Sub-octave dark growl"),
        VoicePreset("radio_vintage", "1940s Radio", 1.05f, 1.0f, 0.1f, -0.4f, "Warm band-pass broadcast"),
        VoicePreset("alien", "Star Alien", 1.28f, 0.96f, 0.65f, 0.1f, "Phased cosmic modulator"),
        VoicePreset("underwater", "Underwater", 0.84f, 0.95f, 0.55f, 0.7f, "Low-pass submerged vocal"),
        VoicePreset("cathedral", "Cathedral", 1.0f, 0.98f, 0.92f, 0.2f, "Lush hall reverb tail"),
        VoicePreset("lofi_phone", "Lo-Fi Phone", 1.02f, 1.0f, 0.05f, -0.5f, "Crisp telephone handset"),
        VoicePreset("stadium", "Stadium Announcer", 0.95f, 1.0f, 0.78f, 0.4f, "Arena PA slapback echo")
    )
}

object VideoFxCatalog {
    val presets = listOf(
        VideoFxPreset("none", "Clean", Color(0xFF64748B), "No overlay effect"),
        VideoFxPreset("chromatic", "Chromatic Split", Color(0xFF00E5FF), "RGB lens fringe edges"),
        VideoFxPreset("vhs_lines", "VHS Scanlines", Color(0xFFD946EF), "CRT scanlines + tracking jitter"),
        VideoFxPreset("film_grain", "35mm Grain", Color(0xFFF59E0B), "Organic silver halide texture"),
        VideoFxPreset("halation", "Cinema Halation", Color(0xFFFF5252), "Warm highlight bloom glow"),
        VideoFxPreset("vignette_pro", "Deep Vignette", Color(0xFF334155), "Darkened cinema border"),
        VideoFxPreset("dream_bloom", "Dreamy Bloom", Color(0xFFF472B6), "Soft highlight diffusion"),
        VideoFxPreset("neon_edge", "Neon Contour", Color(0xFF22D3EE), "Glowing edge highlight"),
        VideoFxPreset("night_vision", "Night Vision", Color(0xFF10B981), "NVG green phosphor scan"),
        VideoFxPreset("thermal", "Thermal Cam", Color(0xFFFF6D00), "Infrared heat spectrum"),
        VideoFxPreset("split_2x2", "2x2 Grid", Color(0xFF8B5CF6), "Multi-frame grid overlay"),
        VideoFxPreset("kaleidoscope", "Prism Mirror", Color(0xFFEC4899), "Symmetrical prism framing"),
        VideoFxPreset("shake_pulse", "Beat Shake", Color(0xFFEF4444), "Dynamic camera impact pulse"),
        VideoFxPreset("sparkle_bokeh", "Star Bokeh", Color(0xFFFACC15), "Floating lens bokeh particles")
    )
}

object FeatureCatalog {
    // 200+ functional pro video editing features organized across 10 toolboxes
    val allFeatures: List<ProFeatureItem> by lazy {
        buildList {
            fun addGroup(cat: String, tab: EditorTab, items: List<Pair<String, String>>) {
                items.forEachIndexed { idx, (name, desc) ->
                    add(ProFeatureItem("${cat.lowercase().replace(" ", "_")}_$idx", name, cat, tab, desc))
                }
            }

            addGroup("Edit & Transform", EditorTab.TRANSFORM, listOf(
                "Split at Playhead" to "Cut active clip precisely at current frame",
                "Trim Start Handle" to "Adjust clip in-point non-destructively",
                "Trim End Handle" to "Adjust clip out-point non-destructively",
                "Slip Clip Content" to "Shift source media inside fixed timeline bounds",
                "Duplicate Clip" to "Clone selected clip with all keyframes and grades",
                "Delete & Ripple" to "Remove clip and close timeline gap automatically",
                "Speed 0.1x–10x" to "Smooth frame-rate time stretching",
                "Speed Ramp Curve" to "Accelerate and decelerate velocity dynamically",
                "Reverse Playback" to "Play clip frames backward",
                "Freeze Frame" to "Hold current frame as a 3-second still",
                "Rotate 90°" to "Quarter-turn clip orientation",
                "Free Angle Rotate" to "Fine degree tilt from -180° to +180°",
                "Mirror Horizontal" to "Flip video left-to-right",
                "Flip Vertical" to "Invert video top-to-bottom",
                "Canvas Scale Zoom" to "Zoom clip up to 300% without cropping",
                "Canvas Position X/Y" to "Pan framing offset precisely",
                "Aspect 9:16 Reels" to "Vertical full-screen short-form canvas",
                "Aspect 16:9 Cinema" to "Widescreen YouTube & landscape canvas",
                "Aspect 1:1 Square" to "Square social feed canvas",
                "Aspect 4:5 Portrait" to "Tall editorial feed ratio",
                "Aspect 21:9 Scope" to "Ultra-wide anamorphic film frame",
                "Clip Opacity" to "Fade clip transparency from 0% to 100%",
                "8 Blend Modes" to "Screen, Multiply, Overlay, Add, Soft Light & more",
                "Replace Clip Source" to "Swap media while keeping edits intact"
            ))

            addGroup("Multi-Track & Timeline", EditorTab.TRANSFORM, listOf(
                "Main Video Track" to "Primary sequential clip & transition lane",
                "PiP Overlay Track" to "Layered video/photo overlay lane",
                "Music Track" to "Background soundtrack lane with fade & ducking",
                "Voiceover Track" to "Direct microphone narration lane",
                "SFX Track" to "Sound effects & transition stingers",
                "Subtitle Track" to "Synchronized caption blocks lane",
                "FX & Grade Track" to "Global visual effects and LUT lane",
                "Track Lock Toggle" to "Prevent accidental edits on any lane",
                "Track Mute / Solo" to "Isolate or silence individual audio lanes",
                "Pinch Timeline Zoom" to "Scale ruler from frame-accurate to overview",
                "Playhead Scrubbing" to "Frame-by-frame live timeline scrubbing",
                "Step Frame -1/+1" to "Nudge playhead by single 33ms frame",
                "Undo Edit History" to "Step backward through project states",
                "Redo Edit History" to "Re-apply undone timeline changes",
                "Extract Audio" to "Detach video audio into independent mixer track",
                "Auto Save Drafts" to "Persist multi-track projects locally in Room",
                "Timecode Ruler" to "Monospace precision MM:SS:FF ruler",
                "Magnetic Clip Snap" to "Align clip edges cleanly to playhead"
            ))

            addGroup("PiP & Masking", EditorTab.PIP_MASK, listOf(
                "Add PiP Video" to "Layer secondary video via Android Photo Picker",
                "Add PiP Photo" to "Overlay PNG/JPG graphics & reactions",
                "Drag PiP on Canvas" to "Interactive touch positioning on preview",
                "PiP Scale & Rotate" to "Resize and angle overlay frames",
                "PiP Corner Radius" to "Round overlay corners cleanly",
                "PiP Border Stroke" to "Add crisp frame border around PiP",
                "PiP Blend Modes" to "Composite overlays with Screen/Add/Multiply",
                "Linear Split Mask" to "Half-frame split screen mask",
                "Mirror Split Mask" to "Symmetrical reflection mask",
                "Circle / Iris Mask" to "Circular vignette or spotlight reveal",
                "Rectangle Mask" to "Rounded box crop mask",
                "Star Shape Mask" to "5-point star cutout mask",
                "Heart Shape Mask" to "Heart silhouette reveal mask",
                "Diamond Mask" to "45° rotated diamond mask",
                "Mask Feather Edge" to "Soften mask boundary transition",
                "Invert Mask" to "Cut out interior instead of exterior",
                "Mask Scale & Angle" to "Resize and rotate mask geometry"
            ))

            addGroup("Keyframes", EditorTab.KEYFRAME, listOf(
                "Add Keyframe" to "Pin property value at playhead timestamp",
                "Remove Keyframe" to "Delete keyframe at current offset",
                "Copy Keyframes" to "Copy entire keyframe curve from clip",
                "Paste Keyframes" to "Apply copied motion curve to another clip",
                "Clear All Keyframes" to "Reset clip animation timeline",
                "Position X Keyframe" to "Animate horizontal pan motion",
                "Position Y Keyframe" to "Animate vertical tilt motion",
                "Scale Zoom Keyframe" to "Animate smooth Ken Burns push/pull",
                "Rotation Keyframe" to "Animate spin and dutch angle sweeps",
                "Opacity Keyframe" to "Animate custom fade-ins and ghosting",
                "Volume Keyframe" to "Animate precise audio swells",
                "5 Easing Curves" to "Linear, Ease In, Ease Out, In-Out, Spring"
            ))

            addGroup("Chroma Key & Cutout", EditorTab.CHROMA, listOf(
                "Chroma Key Toggle" to "Enable real-time green/blue screen keying",
                "Green Screen #00FF00" to "Standard studio green key preset",
                "Blue Screen #0044FF" to "Studio blue screen key preset",
                "Magenta Key #FF00AA" to "Custom studio backdrop key",
                "Key Tolerance Slider" to "Adjust color similarity threshold",
                "Shadow Edge Recovery" to "Preserve natural contact shadows",
                "Spill Suppression" to "Remove green/blue edge color bounce",
                "Auto Portrait Cutout" to "Isolate subject from background",
                "Custom Backdrop Color" to "Replace keyed background with studio hue",
                "PiP Chroma Keying" to "Key green-screen stickers & overlays over main video"
            ))

            addGroup("Auto Subtitles (54 Styles)", EditorTab.SUBTITLES, listOf(
                "Gemini AI Auto Captions" to "Generate time-coded captions with Gemini AI",
                "AI Multi-Lang Translate" to "Translate captions into Spanish, Hindi, Japanese, French & more",
                "Manual Cue Editor" to "Edit caption text, start/end timestamps & height",
                "Subtitle Y-Position" to "Slide caption vertical placement freely",
                "Subtitle Scale" to "Resize caption typography dynamically",
                "54 Curated Style Library" to "8 categories with 12 bundled Google Fonts",
                "Karaoke Word Highlight" to "Animated word-by-word highlight playback",
                "Typewriter Reveal" to "Live character-by-character typing animation",
                "Bounce Pop Animation" to "Spring-physics caption entrance",
                "Glow Pulse Neon" to "Pulsing cyber neon text shadow"
            ) + SubtitleStylesCatalog.styles.map { "${it.name} Subtitle" to "${it.category.label} typography style" })

            addGroup("AI Color Grading & LUTs", EditorTab.COLOR, listOf(
                "Gemini AI Colorist" to "Analyze video frame with Gemini AI to grade automatically",
                "Exposure Slider" to "Adjust scene brightness stops",
                "Contrast Slider" to "Expand or compress tonal range",
                "Saturation Slider" to "Boost or mute global chroma",
                "Temperature Slider" to "Shift cool blue to warm amber",
                "Tint Slider" to "Balance green vs magenta cast",
                "Highlights Recovery" to "Tame bright sky & specular clipping",
                "Shadow Lift" to "Recover detail in dark shadows",
                "Vibrance Smart Boost" to "Protect skin tones while boosting muted colors",
                "Cinema Vignette" to "Radial edge darkening",
                "Film Fade Lift" to "Lift black point for matte film look",
                "Detail Sharpen" to "Crisp micro-contrast edge clarity",
                "35mm Film Grain" to "Organic analog texture overlay"
            ) + ColorPresetCatalog.presets.map { "${it.name} LUT" to "One-tap cinematic color grade" })

            addGroup("Transitions & Video FX", EditorTab.TRANSITIONS, listOf(
                "Transition Duration" to "Adjust transition timing from 0.2s to 2.0s"
            ) + TransitionCatalog.presets.map { "${it.name} Transition" to "${it.category} clip transition" }
              + VideoFxCatalog.presets.map { "${it.name} FX" to it.description })

            addGroup("Audio Mixing & Voice FX", EditorTab.AUDIO, listOf(
                "Master Bus Fader" to "Global mix output gain control",
                "Live Stereo VU Meters" to "Real-time animated audio level meters",
                "Per-Track Volume" to "Independent faders for Video, Music, Voiceover",
                "Stereo Pan L/R" to "Position audio across left/right soundstage",
                "Audio Fade In" to "Smooth volume ramp at clip start",
                "Audio Fade Out" to "Clean volume taper at clip end",
                "Auto Speech Ducking" to "Dip background music under voiceover",
                "Vocal Denoise Filter" to "Reduce ambient room hiss",
                "Bass Boost EQ" to "Add sub-bass warmth & punch",
                "Treble Clarity EQ" to "Boost vocal presence & air",
                "Live Voiceover Mic" to "Record live narration with AudioRecord"
            ) + VoicePresetCatalog.presets.map { "${it.name} Voice" to it.description })

            addGroup("4K Export & Delivery", EditorTab.TRANSFORM, listOf(
                "4K UHD (3840×2160)" to "Ultra-high-definition Media3 Transformer export",
                "2K QHD (2560×1440)" to "Crisp high-bitrate creator export",
                "1080p Full HD" to "Standard crisp social & YouTube export",
                "720p Fast Share" to "Compact quick-upload export",
                "60 FPS Smooth Motion" to "High frame rate fluid playback",
                "30 FPS Standard" to "Balanced frame rate delivery",
                "24 FPS Cinema" to "True theatrical motion cadence",
                "H.265 / HEVC Codec" to "Next-gen high efficiency 4K compression",
                "H.264 / AVC Codec" to "Universal compatibility MP4 export",
                "Custom Bitrate (5–60 Mbps)" to "Control output quality vs file size",
                "Save to Device Gallery" to "Publish finished MP4 directly via MediaStore",
                "Instant Share Sheet" to "Send exported MP4 to Reels, Shorts, or Drive"
            ))
        }
    }
}
