package com.example.data

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import com.example.ui.theme.BangersFamily
import com.example.ui.theme.BebasNeueFamily
import com.example.ui.theme.CinzelFamily
import com.example.ui.theme.FredokaFamily
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.OrbitronFamily
import com.example.ui.theme.OswaldFamily
import com.example.ui.theme.PacificoFamily
import com.example.ui.theme.PermanentMarkerFamily
import com.example.ui.theme.PlayfairDisplayFamily
import com.example.ui.theme.PlusJakartaSansFamily
import com.example.ui.theme.SpaceGroteskFamily

enum class SubtitleStyleCategory(val label: String) {
    ALL("All (54)"),
    VIRAL("Viral Shorts"),
    CINEMA("Cinema"),
    NEON("Neon Glow"),
    RETRO("Retro & VHS"),
    EDITORIAL("Editorial"),
    COMIC("Comic Pop"),
    GLASS("Minimal Glass"),
    KINETIC("Kinetic")
}

data class SubtitleStyleSpec(
    val id: String,
    val name: String,
    val category: SubtitleStyleCategory,
    val fontFamily: FontFamily,
    val textColor: Color,
    val highlightColor: Color,
    val strokeColor: Color? = null,
    val strokeWidthPx: Float = 0f,
    val backgroundColor: Color? = null,
    val borderColor: Color? = null,
    val cornerRadiusDp: Float = 8f,
    val shadowColor: Color? = null,
    val shadowBlur: Float = 0f,
    val uppercase: Boolean = false,
    val letterSpacingSp: Float = 0f,
    val tiltDeg: Float = 0f,
    val animation: SubtitleAnimType = SubtitleAnimType.POP
)

object SubtitleStylesCatalog {
    val styles: List<SubtitleStyleSpec> = listOf(
        // --- VIRAL SHORTS (8) ---
        SubtitleStyleSpec("viral_cyan_pop", "Cyan Pop", SubtitleStyleCategory.VIRAL, SpaceGroteskFamily, Color.White, Color(0xFF00E5FF), Color.Black, 6f, Color(0xB30B0D14), Color(0xFF00E5FF), 12f, Color(0xFF00E5FF), 14f, true, 0.5f, 0f, SubtitleAnimType.POP),
        SubtitleStyleSpec("viral_hormozi_yellow", "Creator Yellow", SubtitleStyleCategory.VIRAL, OswaldFamily, Color(0xFFFFEA00), Color(0xFF00FF87), Color.Black, 8f, null, null, 0f, Color.Black, 10f, true, 0.8f, -1.5f, SubtitleAnimType.KARAOKE),
        SubtitleStyleSpec("viral_mr_bold", "Beast Impact", SubtitleStyleCategory.VIRAL, BangersFamily, Color.White, Color(0xFFFF3D00), Color.Black, 10f, null, null, 0f, Color.Black, 12f, true, 1.2f, -2f, SubtitleAnimType.POP),
        SubtitleStyleSpec("viral_karaoke_mint", "Karaoke Mint", SubtitleStyleCategory.VIRAL, FredokaFamily, Color(0xFFE0FFF4), Color(0xFF10B981), Color(0xFF064E3B), 5f, Color(0xCC091318), null, 14f, null, 0f, false, 0f, 0f, SubtitleAnimType.KARAOKE),
        SubtitleStyleSpec("viral_coral_punch", "Coral Punch", SubtitleStyleCategory.VIRAL, BebasNeueFamily, Color.White, Color(0xFFFF5252), Color.Black, 6f, Color(0xE6FF5252), null, 10f, Color.Black, 8f, true, 1f, 0f, SubtitleAnimType.SLIDE_UP),
        SubtitleStyleSpec("viral_purple_hype", "Hype Violet", SubtitleStyleCategory.VIRAL, SpaceGroteskFamily, Color.White, Color(0xFFD946EF), Color(0xFF3B0764), 6f, Color(0xD91E1035), Color(0xFFA855F7), 16f, Color(0xFFA855F7), 16f, true, 0.4f, 0f, SubtitleAnimType.POP),
        SubtitleStyleSpec("viral_tiktok_classic", "Social Pill", SubtitleStyleCategory.VIRAL, PlusJakartaSansFamily, Color(0xFF111827), Color(0xFF00E5FF), null, 0f, Color(0xF5FFFFFF), null, 12f, Color(0x55000000), 8f, false, 0f, 0f, SubtitleAnimType.POP),
        SubtitleStyleSpec("viral_tiktok_dark", "Obsidian Pill", SubtitleStyleCategory.VIRAL, PlusJakartaSansFamily, Color.White, Color(0xFFFFB300), null, 0f, Color(0xE611141E), Color(0xFF2E364D), 12f, null, 0f, false, 0f, 0f, SubtitleAnimType.SLIDE_UP),

        // --- CINEMA (7) ---
        SubtitleStyleSpec("cinema_anamorphic", "Anamorphic Gold", SubtitleStyleCategory.CINEMA, CinzelFamily, Color(0xFFF6E7C1), Color(0xFFFFB300), Color.Black, 3f, null, null, 0f, Color.Black, 10f, true, 2.2f, 0f, SubtitleAnimType.FADE),
        SubtitleStyleSpec("cinema_netflix", "Stream Classic", SubtitleStyleCategory.CINEMA, PlusJakartaSansFamily, Color(0xFFF9FAFB), Color(0xFFE50914), Color.Black, 4f, null, null, 0f, Color.Black, 8f, false, 0.2f, 0f, SubtitleAnimType.FADE),
        SubtitleStyleSpec("cinema_letterbox", "Letterbox Serif", SubtitleStyleCategory.CINEMA, PlayfairDisplayFamily, Color(0xFFF3F4F6), Color(0xFFFBBF24), null, 0f, Color(0xCC000000), null, 2f, null, 0f, false, 0.5f, 0f, SubtitleAnimType.FADE),
        SubtitleStyleSpec("cinema_imax_steel", "IMAX Steel", SubtitleStyleCategory.CINEMA, OswaldFamily, Color(0xFFE2E8F0), Color(0xFF38BDF8), null, 0f, null, null, 0f, Color.Black, 12f, true, 3f, 0f, SubtitleAnimType.SLIDE_UP),
        SubtitleStyleSpec("cinema_noir_ivory", "Film Noir", SubtitleStyleCategory.CINEMA, PlayfairDisplayFamily, Color(0xFFFAF5E4), Color(0xFFD4AF37), Color(0xFF0A0A0A), 4f, null, null, 0f, Color.Black, 10f, false, 0.8f, 0f, SubtitleAnimType.FADE),
        SubtitleStyleSpec("cinema_docu_mono", "Docu Timecode", SubtitleStyleCategory.CINEMA, JetBrainsMonoFamily, Color(0xFFE5E7EB), Color(0xFF00E5FF), null, 0f, Color(0xCC0B0D14), Color(0xFF334155), 4f, null, 0f, true, 1.5f, 0f, SubtitleAnimType.TYPEWRITER),
        SubtitleStyleSpec("cinema_trailer_epic", "Trailer Epic", SubtitleStyleCategory.CINEMA, CinzelFamily, Color.White, Color(0xFFFF8F00), Color(0xFF1A1200), 4f, null, null, 0f, Color(0xFFFF8F00), 18f, true, 3.5f, 0f, SubtitleAnimType.GLOW_PULSE),

        // --- NEON GLOW (7) ---
        SubtitleStyleSpec("neon_cyber_cyan", "Cyber Cyan", SubtitleStyleCategory.NEON, OrbitronFamily, Color(0xFFE0FFFF), Color(0xFF00E5FF), Color(0xFF003B46), 4f, Color(0x9903131A), Color(0xFF00E5FF), 8f, Color(0xFF00E5FF), 22f, true, 1.4f, 0f, SubtitleAnimType.GLOW_PULSE),
        SubtitleStyleSpec("neon_magenta", "Synth Magenta", SubtitleStyleCategory.NEON, OrbitronFamily, Color(0xFFFFE4FA), Color(0xFFFF00E5), Color(0xFF4A0042), 4f, Color(0x991A0318), Color(0xFFFF00E5), 8f, Color(0xFFFF00E5), 22f, true, 1.2f, 0f, SubtitleAnimType.GLOW_PULSE),
        SubtitleStyleSpec("neon_acid_lime", "Acid Lime", SubtitleStyleCategory.NEON, SpaceGroteskFamily, Color(0xFFECFCCB), Color(0xFFA3E635), Color(0xFF1A2E05), 5f, Color(0xB3090F03), Color(0xFF84CC16), 10f, Color(0xFFA3E635), 20f, true, 0.8f, 0f, SubtitleAnimType.POP),
        SubtitleStyleSpec("neon_laser_red", "Laser Crimson", SubtitleStyleCategory.NEON, BebasNeueFamily, Color(0xFFFFE4E6), Color(0xFFFF1744), Color(0xFF45000E), 4f, null, null, 0f, Color(0xFFFF1744), 24f, true, 2f, 0f, SubtitleAnimType.GLOW_PULSE),
        SubtitleStyleSpec("neon_electric_amber", "Electric Amber", SubtitleStyleCategory.NEON, OrbitronFamily, Color(0xFFFFF8E1), Color(0xFFFFAB00), Color(0xFF3E2700), 4f, Color(0x99191000), Color(0xFFFFAB00), 8f, Color(0xFFFFAB00), 20f, true, 1f, 0f, SubtitleAnimType.KARAOKE),
        SubtitleStyleSpec("neon_ice_violet", "Plasma Violet", SubtitleStyleCategory.NEON, SpaceGroteskFamily, Color(0xFFF3E8FF), Color(0xFF8B5CF6), Color(0xFF2E1065), 4f, null, null, 0f, Color(0xFFA78BFA), 24f, false, 0.6f, 0f, SubtitleAnimType.GLOW_PULSE),
        SubtitleStyleSpec("neon_hud_green", "Matrix HUD", SubtitleStyleCategory.NEON, JetBrainsMonoFamily, Color(0xFF6EE7B7), Color(0xFF10B981), null, 0f, Color(0xCC021A10), Color(0xFF10B981), 6f, Color(0xFF10B981), 16f, true, 1.2f, 0f, SubtitleAnimType.TYPEWRITER),

        // --- RETRO & VHS (7) ---
        SubtitleStyleSpec("retro_vhs_90s", "VHS 1994", SubtitleStyleCategory.RETRO, JetBrainsMonoFamily, Color(0xFFFFF59D), Color(0xFF00E5FF), Color.Black, 4f, Color(0x99000080), null, 2f, Color(0xFFFF006E), 8f, true, 1.4f, 0f, SubtitleAnimType.TYPEWRITER),
        SubtitleStyleSpec("retro_miami_script", "Miami 80s", SubtitleStyleCategory.RETRO, PacificoFamily, Color(0xFFFF80AB), Color(0xFF18FFFF), Color(0xFF311B92), 5f, null, null, 0f, Color(0xFF00E5FF), 14f, false, 0.5f, -3f, SubtitleAnimType.SLIDE_UP),
        SubtitleStyleSpec("retro_arcade_pixel", "Arcade Bit", SubtitleStyleCategory.RETRO, OrbitronFamily, Color(0xFFFFD54F), Color(0xFFFF5252), Color(0xFF1A1A2E), 6f, Color(0xE616213E), Color(0xFFFFD54F), 4f, null, 0f, true, 1.6f, 0f, SubtitleAnimType.POP),
        SubtitleStyleSpec("retro_cassette", "Cassette Tape", SubtitleStyleCategory.RETRO, OswaldFamily, Color(0xFF1F2937), Color(0xFFEA580C), null, 0f, Color(0xF2FDE68A), Color(0xFF92400E), 6f, null, 0f, true, 1.2f, 0f, SubtitleAnimType.SLIDE_UP),
        SubtitleStyleSpec("retro_polaroid", "Polaroid Cream", SubtitleStyleCategory.RETRO, PlayfairDisplayFamily, Color(0xFF292524), Color(0xFFB45309), null, 0f, Color(0xF5F5F0E6), null, 4f, Color(0x44000000), 8f, false, 0.3f, -1f, SubtitleAnimType.FADE),
        SubtitleStyleSpec("retro_synth_sunset", "Synth Sunset", SubtitleStyleCategory.RETRO, BebasNeueFamily, Color(0xFFFFB74D), Color(0xFFE040FB), Color(0xFF2A0845), 6f, null, null, 0f, Color(0xFFFF4081), 16f, true, 2f, 0f, SubtitleAnimType.GLOW_PULSE),
        SubtitleStyleSpec("retro_camcorder", "Camcorder REC", SubtitleStyleCategory.RETRO, JetBrainsMonoFamily, Color.White, Color(0xFFFF3D00), Color.Black, 3f, Color(0x66000000), null, 0f, null, 0f, true, 1.8f, 0f, SubtitleAnimType.TYPEWRITER),

        // --- EDITORIAL (6) ---
        SubtitleStyleSpec("editorial_vogue", "Vogue Serif", SubtitleStyleCategory.EDITORIAL, PlayfairDisplayFamily, Color.White, Color(0xFFE2E8F0), null, 0f, null, null, 0f, Color(0xAA000000), 10f, false, 1.2f, 0f, SubtitleAnimType.FADE),
        SubtitleStyleSpec("editorial_magazine", "Mag Spread", SubtitleStyleCategory.EDITORIAL, CinzelFamily, Color(0xFF0F172A), Color(0xFF0284C7), null, 0f, Color(0xF5F8FAFC), Color(0xFF0F172A), 2f, null, 0f, true, 2f, 0f, SubtitleAnimType.SLIDE_UP),
        SubtitleStyleSpec("editorial_modern_clean", "Studio Clean", SubtitleStyleCategory.EDITORIAL, PlusJakartaSansFamily, Color.White, Color(0xFF38BDF8), null, 0f, Color(0xB30F172A), null, 18f, null, 0f, false, 0.3f, 0f, SubtitleAnimType.FADE),
        SubtitleStyleSpec("editorial_monolith", "Monolith Caps", SubtitleStyleCategory.EDITORIAL, BebasNeueFamily, Color(0xFFE5E7EB), Color(0xFF00E5FF), null, 0f, Color(0xD909090B), null, 0f, null, 0f, true, 3.2f, 0f, SubtitleAnimType.SLIDE_UP),
        SubtitleStyleSpec("editorial_warm_linen", "Warm Linen", SubtitleStyleCategory.EDITORIAL, PlayfairDisplayFamily, Color(0xFFFEF3C7), Color(0xFFF59E0B), Color(0xFF451A03), 3f, Color(0xB3291709), null, 10f, null, 0f, false, 0.4f, 0f, SubtitleAnimType.FADE),
        SubtitleStyleSpec("editorial_swiss", "Swiss Grid", SubtitleStyleCategory.EDITORIAL, SpaceGroteskFamily, Color(0xFF111111), Color(0xFFEF4444), null, 0f, Color(0xFFF3F4F6), Color(0xFFEF4444), 0f, null, 0f, true, 1f, 0f, SubtitleAnimType.POP),

        // --- COMIC POP (7) ---
        SubtitleStyleSpec("comic_pow", "Comic Pow!", SubtitleStyleCategory.COMIC, BangersFamily, Color(0xFFFFEA00), Color(0xFFFF1744), Color.Black, 9f, Color(0xE6D50000), Color.Black, 10f, Color.Black, 6f, true, 1.5f, -4f, SubtitleAnimType.POP),
        SubtitleStyleSpec("comic_marker_blue", "Marker Blue", SubtitleStyleCategory.COMIC, PermanentMarkerFamily, Color(0xFF80D8FF), Color(0xFFFFFF00), Color(0xFF01579B), 7f, null, null, 0f, Color.Black, 10f, false, 0.6f, -2f, SubtitleAnimType.KINETIC_TILT),
        SubtitleStyleSpec("comic_bubble_pink", "Bubble Pink", SubtitleStyleCategory.COMIC, FredokaFamily, Color.White, Color(0xFFFFEB3B), Color(0xFF880E4F), 6f, Color(0xECFF4081), Color.White, 22f, Color(0x66000000), 8f, false, 0.3f, 1.5f, SubtitleAnimType.POP),
        SubtitleStyleSpec("comic_marker_white", "Sharpie Ink", SubtitleStyleCategory.COMIC, PermanentMarkerFamily, Color.White, Color(0xFF00E5FF), Color.Black, 7f, null, null, 0f, Color.Black, 8f, false, 0.4f, -1.5f, SubtitleAnimType.POP),
        SubtitleStyleSpec("comic_superhero", "Hero Action", SubtitleStyleCategory.COMIC, BangersFamily, Color(0xFF00E5FF), Color(0xFFFFD600), Color(0xFF0D1B2A), 9f, Color(0xE61B263B), Color(0xFFFFD600), 8f, Color.Black, 10f, true, 1.8f, -2.5f, SubtitleAnimType.KARAOKE),
        SubtitleStyleSpec("comic_graffiti", "Street Spray", SubtitleStyleCategory.COMIC, PermanentMarkerFamily, Color(0xFFCCFF90), Color(0xFFFF4081), Color(0xFF1B5E20), 7f, Color(0xB3111827), Color(0xFF76FF03), 12f, Color(0xFF76FF03), 14f, true, 1f, -3f, SubtitleAnimType.KINETIC_TILT),
        SubtitleStyleSpec("comic_sunny_kid", "Sunny Toy", SubtitleStyleCategory.COMIC, FredokaFamily, Color(0xFF1E293B), Color(0xFFEA580C), Color.White, 5f, Color(0xFFFDE047), Color(0xFF1E293B), 20f, Color(0x44000000), 6f, false, 0.2f, 1f, SubtitleAnimType.POP),

        // --- MINIMAL GLASS (6) ---
        SubtitleStyleSpec("glass_frosted", "Frosted Glass", SubtitleStyleCategory.GLASS, PlusJakartaSansFamily, Color.White, Color(0xFF00E5FF), null, 0f, Color(0x4DFFFFFF), Color(0x80FFFFFF), 16f, Color(0x44000000), 10f, false, 0.2f, 0f, SubtitleAnimType.FADE),
        SubtitleStyleSpec("glass_obsidian", "Smoke Glass", SubtitleStyleCategory.GLASS, PlusJakartaSansFamily, Color(0xFFF1F5F9), Color(0xFF38BDF8), null, 0f, Color(0x800F172A), Color(0x4D94A3B8), 16f, null, 0f, false, 0.2f, 0f, SubtitleAnimType.FADE),
        SubtitleStyleSpec("glass_amber_tint", "Amber Frost", SubtitleStyleCategory.GLASS, SpaceGroteskFamily, Color(0xFFFFFBEB), Color(0xFFFBBF24), null, 0f, Color(0x66451A03), Color(0x80F59E0B), 14f, null, 0f, false, 0.3f, 0f, SubtitleAnimType.SLIDE_UP),
        SubtitleStyleSpec("glass_cyan_edge", "Cyan Rim", SubtitleStyleCategory.GLASS, SpaceGroteskFamily, Color(0xFFECFEFF), Color(0xFF06B6D4), null, 0f, Color(0x55083344), Color(0xAA22D3EE), 14f, Color(0xFF22D3EE), 12f, false, 0.3f, 0f, SubtitleAnimType.GLOW_PULSE),
        SubtitleStyleSpec("glass_whisper", "Whisper Thin", SubtitleStyleCategory.GLASS, PlusJakartaSansFamily, Color(0xFFE2E8F0), Color.White, null, 0f, Color(0x33000000), null, 20f, Color(0x88000000), 6f, false, 0.6f, 0f, SubtitleAnimType.FADE),
        SubtitleStyleSpec("glass_pill_rose", "Rose Quartz", SubtitleStyleCategory.GLASS, FredokaFamily, Color(0xFFFFF1F2), Color(0xFFFB7185), null, 0f, Color(0x664C0519), Color(0x88FDA4AF), 24f, null, 0f, false, 0.2f, 0f, SubtitleAnimType.POP),

        // --- KINETIC (6) ---
        SubtitleStyleSpec("kinetic_tilt_cyan", "Kinetic Skew", SubtitleStyleCategory.KINETIC, OswaldFamily, Color.White, Color(0xFF00E5FF), Color.Black, 6f, Color(0xCC0B0D14), Color(0xFF00E5FF), 8f, Color(0xFF00E5FF), 12f, true, 1f, -4f, SubtitleAnimType.KINETIC_TILT),
        SubtitleStyleSpec("kinetic_handscript", "Brush Flow", SubtitleStyleCategory.KINETIC, PacificoFamily, Color(0xFFFFF8E1), Color(0xFFFFB300), Color(0xFF1E1B18), 5f, null, null, 0f, Color.Black, 10f, false, 0.3f, -2f, SubtitleAnimType.SLIDE_UP),
        SubtitleStyleSpec("kinetic_type_terminal", "Terminal Live", SubtitleStyleCategory.KINETIC, JetBrainsMonoFamily, Color(0xFF38BDF8), Color(0xFF22C55E), null, 0f, Color(0xE6020617), Color(0xFF1E293B), 8f, null, 0f, false, 0.4f, 0f, SubtitleAnimType.TYPEWRITER),
        SubtitleStyleSpec("kinetic_slam", "Kinetic Slam", SubtitleStyleCategory.KINETIC, BebasNeueFamily, Color(0xFFFF5252), Color.White, Color.Black, 7f, Color(0xE6FFFFFF), null, 6f, Color.Black, 8f, true, 2f, 2f, SubtitleAnimType.POP),
        SubtitleStyleSpec("kinetic_karaoke_gold", "Gold Karaoke", SubtitleStyleCategory.KINETIC, SpaceGroteskFamily, Color.White, Color(0xFFFFD700), Color(0xFF1F1600), 6f, Color(0xCC111111), Color(0xFFFFD700), 12f, Color(0xFFFFD700), 14f, true, 0.6f, 0f, SubtitleAnimType.KARAOKE),
        SubtitleStyleSpec("kinetic_orbit", "Orbit Velocity", SubtitleStyleCategory.KINETIC, OrbitronFamily, Color(0xFFE0F2FE), Color(0xFF00E5FF), Color(0xFF0C4A6E), 4f, Color(0xB3082F49), Color(0xFF38BDF8), 10f, Color(0xFF38BDF8), 16f, true, 1.5f, -1.5f, SubtitleAnimType.KINETIC_TILT)
    )

    fun byId(id: String): SubtitleStyleSpec = styles.firstOrNull { it.id == id } ?: styles.first()
}
