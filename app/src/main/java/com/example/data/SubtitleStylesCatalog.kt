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
    ALL("All Styles"),
    WORD_PILL("Word Pill"),
    VIRAL("Viral Shorts"),
    CINEMA("Cinema"),
    NEON("Neon Glow"),
    RETRO("Retro & VHS"),
    EDITORIAL("Editorial"),
    COMIC("Comic Pop"),
    GLASS("Minimal Glass"),
    KINETIC("Kinetic"),
    GRADIENT("3D & Gradient"),
    SOCIAL("Social Reels"),
    GAMING("Gaming HUD"),
    PODCAST("Podcast & Vlog")
}

data class SubtitleStyleSpec(
    val id: String,
    val name: String,
    val category: SubtitleStyleCategory,
    val fontFamily: FontFamily,
    val textColor: Color,
    val highlightColor: Color,
    val activeWordBgColor: Color? = null,
    val activeWordBgSecondaryColor: Color? = null,
    val activeWordTextColor: Color? = null,
    val strokeColor: Color? = null,
    val strokeWidthPx: Float = 0f,
    val backgroundColor: Color? = null,
    val backgroundSecondaryColor: Color? = null,
    val borderColor: Color? = null,
    val cornerRadiusDp: Float = 8f,
    val shadowColor: Color? = null,
    val shadowBlur: Float = 0f,
    val uppercase: Boolean = false,
    val italic: Boolean = false,
    val bold: Boolean = true,
    val letterSpacingSp: Float = 0f,
    val tiltDeg: Float = 0f,
    val animation: SubtitleAnimType = SubtitleAnimType.POP,
    val previewSample: String = "Pick a style"
)

object SubtitleStylesCatalog {

    private data class ColorThemeSeed(
        val key: String,
        val label: String,
        val text: Color,
        val highlight: Color,
        val stroke: Color?,
        val bg: Color?,
        val bg2: Color?,
        val border: Color?,
        val shadow: Color?,
        val wordPillBg: Color? = null
    )

    private data class FontSeed(
        val key: String,
        val label: String,
        val family: FontFamily,
        val upper: Boolean,
        val spacing: Float
    )

    // Signature styles directly inspired by modern viral Reels / Captions templates
    private val curatedCore: List<SubtitleStyleSpec> = listOf(
        SubtitleStyleSpec(
            id = "sig_live_pink_pill",
            name = "Live Word Pill",
            category = SubtitleStyleCategory.WORD_PILL,
            fontFamily = PlusJakartaSansFamily,
            textColor = Color.White,
            highlightColor = Color.White,
            activeWordBgColor = Color(0xFFE6005C),
            activeWordBgSecondaryColor = Color(0xFFFF1F7A),
            activeWordTextColor = Color.White,
            strokeColor = null,
            strokeWidthPx = 0f,
            backgroundColor = Color(0xBD12141B),
            cornerRadiusDp = 10f,
            shadowColor = Color(0x88000000),
            shadowBlur = 8f,
            uppercase = false,
            italic = false,
            bold = true,
            letterSpacingSp = 0.1f,
            animation = SubtitleAnimType.WORD_PILL,
            previewSample = "It's written here"
        ),
        SubtitleStyleSpec(
            id = "sig_pick_pink_pill",
            name = "Pick Pink Pill",
            category = SubtitleStyleCategory.WORD_PILL,
            fontFamily = PlayfairDisplayFamily,
            textColor = Color.White,
            highlightColor = Color.White,
            activeWordBgColor = Color(0xFFC90052),
            activeWordBgSecondaryColor = Color(0xFFEA0F6B),
            activeWordTextColor = Color.White,
            strokeColor = Color(0xFF0A0C10),
            strokeWidthPx = 4f,
            backgroundColor = null,
            cornerRadiusDp = 8f,
            shadowColor = Color(0xAA000000),
            shadowBlur = 6f,
            uppercase = false,
            bold = true,
            letterSpacingSp = 0.2f,
            animation = SubtitleAnimType.WORD_PILL,
            previewSample = "Pick a style"
        ),
        SubtitleStyleSpec(
            id = "sig_violet_bubble_pill",
            name = "Violet Bubble",
            category = SubtitleStyleCategory.SOCIAL,
            fontFamily = FredokaFamily,
            textColor = Color.White,
            highlightColor = Color(0xFFFFEA00),
            strokeColor = Color(0xFF320A80),
            strokeWidthPx = 3f,
            backgroundColor = Color(0xFF5B18E6),
            backgroundSecondaryColor = Color(0xFF7B2FF7),
            borderColor = Color(0x66FFFFFF),
            cornerRadiusDp = 24f,
            shadowColor = Color(0x885B18E6),
            shadowBlur = 14f,
            uppercase = false,
            bold = true,
            letterSpacingSp = 0.2f,
            animation = SubtitleAnimType.POP,
            previewSample = "Pick a style"
        ),
        SubtitleStyleSpec(
            id = "sig_mono_gold",
            name = "Typewriter Gold",
            category = SubtitleStyleCategory.RETRO,
            fontFamily = JetBrainsMonoFamily,
            textColor = Color.White,
            highlightColor = Color(0xFFEAB308),
            strokeColor = null,
            strokeWidthPx = 0f,
            backgroundColor = null,
            bold = false,
            letterSpacingSp = 0.5f,
            animation = SubtitleAnimType.KARAOKE,
            previewSample = "Pick a style"
        ),
        SubtitleStyleSpec(
            id = "sig_italic_gold",
            name = "Italic Bold Gold",
            category = SubtitleStyleCategory.VIRAL,
            fontFamily = PlusJakartaSansFamily,
            textColor = Color(0xFFFDE047),
            highlightColor = Color(0xFFCA8A04),
            strokeColor = Color(0x99000000),
            strokeWidthPx = 3f,
            backgroundColor = null,
            shadowColor = Color(0x66FACC15),
            shadowBlur = 10f,
            italic = true,
            bold = true,
            letterSpacingSp = 0.2f,
            animation = SubtitleAnimType.KARAOKE,
            previewSample = "Pick a style"
        ),
        SubtitleStyleSpec(
            id = "sig_tall_editorial_serif",
            name = "Editorial Tall",
            category = SubtitleStyleCategory.EDITORIAL,
            fontFamily = PlayfairDisplayFamily,
            textColor = Color.White,
            highlightColor = Color(0xFFE2E8F0),
            strokeColor = null,
            strokeWidthPx = 0f,
            backgroundColor = null,
            shadowColor = Color(0x99000000),
            shadowBlur = 8f,
            bold = false,
            letterSpacingSp = 0.4f,
            animation = SubtitleAnimType.FADE,
            previewSample = "style"
        ),
        SubtitleStyleSpec(
            id = "sig_handwritten_outline",
            name = "Script Outline",
            category = SubtitleStyleCategory.COMIC,
            fontFamily = PacificoFamily,
            textColor = Color.White,
            highlightColor = Color(0xFF00E5FF),
            strokeColor = Color(0xFF090B10),
            strokeWidthPx = 7f,
            backgroundColor = null,
            shadowColor = Color(0xAA000000),
            shadowBlur = 6f,
            bold = false,
            letterSpacingSp = 0.3f,
            animation = SubtitleAnimType.POP,
            previewSample = "style"
        ),
        SubtitleStyleSpec(
            id = "sig_cyan_word_pill",
            name = "Cyan Word Pill",
            category = SubtitleStyleCategory.WORD_PILL,
            fontFamily = SpaceGroteskFamily,
            textColor = Color.White,
            highlightColor = Color(0xFF061018),
            activeWordBgColor = Color(0xFF00E5FF),
            activeWordTextColor = Color(0xFF061018),
            backgroundColor = Color(0xB80B0D14),
            cornerRadiusDp = 10f,
            shadowColor = Color(0x6600E5FF),
            shadowBlur = 12f,
            animation = SubtitleAnimType.WORD_PILL,
            previewSample = "Pick a style"
        ),
        SubtitleStyleSpec(
            id = "sig_emerald_word_pill",
            name = "Mint Word Pill",
            category = SubtitleStyleCategory.WORD_PILL,
            fontFamily = PlusJakartaSansFamily,
            textColor = Color.White,
            highlightColor = Color(0xFF022C22),
            activeWordBgColor = Color(0xFF10B981),
            activeWordTextColor = Color.White,
            backgroundColor = Color(0xBD090D14),
            cornerRadiusDp = 10f,
            animation = SubtitleAnimType.WORD_PILL,
            previewSample = "It's written here"
        ),
        SubtitleStyleSpec(
            id = "sig_amber_word_pill",
            name = "Solar Word Pill",
            category = SubtitleStyleCategory.WORD_PILL,
            fontFamily = OswaldFamily,
            textColor = Color.White,
            highlightColor = Color.Black,
            activeWordBgColor = Color(0xFFFFD600),
            activeWordTextColor = Color.Black,
            strokeColor = Color.Black,
            strokeWidthPx = 4f,
            backgroundColor = Color(0xAA11131C),
            cornerRadiusDp = 8f,
            uppercase = true,
            letterSpacingSp = 0.6f,
            animation = SubtitleAnimType.WORD_PILL,
            previewSample = "Pick a style"
        ),
        SubtitleStyleSpec(
            id = "viral_cyan_pop",
            name = "Cyan Pop",
            category = SubtitleStyleCategory.VIRAL,
            fontFamily = SpaceGroteskFamily,
            textColor = Color.White,
            highlightColor = Color(0xFF00E5FF),
            strokeColor = Color.Black,
            strokeWidthPx = 6f,
            backgroundColor = Color(0xB30B0D14),
            borderColor = Color(0xFF00E5FF),
            cornerRadiusDp = 12f,
            shadowColor = Color(0xFF00E5FF),
            shadowBlur = 14f,
            uppercase = true,
            letterSpacingSp = 0.5f,
            animation = SubtitleAnimType.POP
        ),
        SubtitleStyleSpec(
            id = "viral_hormozi_yellow",
            name = "Creator Yellow",
            category = SubtitleStyleCategory.VIRAL,
            fontFamily = OswaldFamily,
            textColor = Color(0xFFFFEA00),
            highlightColor = Color(0xFF00FF87),
            strokeColor = Color.Black,
            strokeWidthPx = 8f,
            shadowColor = Color.Black,
            shadowBlur = 10f,
            uppercase = true,
            letterSpacingSp = 0.8f,
            tiltDeg = -1.5f,
            animation = SubtitleAnimType.KARAOKE
        ),
        SubtitleStyleSpec(
            id = "viral_mr_bold",
            name = "Beast Impact",
            category = SubtitleStyleCategory.VIRAL,
            fontFamily = BangersFamily,
            textColor = Color.White,
            highlightColor = Color(0xFFFF3D00),
            strokeColor = Color.Black,
            strokeWidthPx = 10f,
            shadowColor = Color.Black,
            shadowBlur = 12f,
            uppercase = true,
            letterSpacingSp = 1.2f,
            tiltDeg = -2f,
            animation = SubtitleAnimType.POP
        ),
        SubtitleStyleSpec(
            id = "cinema_anamorphic",
            name = "Anamorphic Gold",
            category = SubtitleStyleCategory.CINEMA,
            fontFamily = CinzelFamily,
            textColor = Color(0xFFF6E7C1),
            highlightColor = Color(0xFFFFB300),
            strokeColor = Color.Black,
            strokeWidthPx = 3f,
            shadowColor = Color.Black,
            shadowBlur = 10f,
            uppercase = true,
            letterSpacingSp = 2.2f,
            animation = SubtitleAnimType.FADE
        ),
        SubtitleStyleSpec(
            id = "neon_cyber_cyan",
            name = "Cyber Cyan",
            category = SubtitleStyleCategory.NEON,
            fontFamily = OrbitronFamily,
            textColor = Color(0xFFE0FFFF),
            highlightColor = Color(0xFF00E5FF),
            strokeColor = Color(0xFF003B46),
            strokeWidthPx = 4f,
            backgroundColor = Color(0x9903131A),
            borderColor = Color(0xFF00E5FF),
            cornerRadiusDp = 8f,
            shadowColor = Color(0xFF00E5FF),
            shadowBlur = 22f,
            uppercase = true,
            letterSpacingSp = 1.4f,
            animation = SubtitleAnimType.GLOW_PULSE
        ),
        SubtitleStyleSpec(
            id = "glass_frosted",
            name = "Frosted Glass",
            category = SubtitleStyleCategory.GLASS,
            fontFamily = PlusJakartaSansFamily,
            textColor = Color.White,
            highlightColor = Color(0xFF00E5FF),
            backgroundColor = Color(0x4DFFFFFF),
            borderColor = Color(0x80FFFFFF),
            cornerRadiusDp = 16f,
            shadowColor = Color(0x44000000),
            shadowBlur = 10f,
            letterSpacingSp = 0.2f,
            animation = SubtitleAnimType.FADE
        )
    )

    private val paletteSeeds = listOf(
        ColorThemeSeed("pinkpill", "Crimson Pill", Color.White, Color.White, Color.Black, Color(0xB80E1118), null, null, Color.Black, Color(0xFFE6005C)),
        ColorThemeSeed("cyan", "Electric Cyan", Color.White, Color(0xFF00E5FF), Color.Black, Color(0xCC0B0D14), null, Color(0xFF00E5FF), Color(0xFF00E5FF), Color(0xFF00B8D4)),
        ColorThemeSeed("gold", "Solar Gold", Color(0xFFFFF8E1), Color(0xFFFFD600), Color(0xFF281900), Color(0xCC1A1200), null, Color(0xFFFFB300), Color(0xFFFFAB00), Color(0xFFFFC107)),
        ColorThemeSeed("coral", "Neon Coral", Color.White, Color(0xFFFF5252), Color(0xFF3F0005), Color(0xD9FF1744), Color(0xD9FF6D00), null, Color.Black, Color(0xFFFF1744)),
        ColorThemeSeed("mint", "Emerald Mint", Color(0xFFECFDF5), Color(0xFF10B981), Color(0xFF022C22), Color(0xCC064E3B), null, Color(0xFF34D399), Color(0xFF10B981), Color(0xFF10B981)),
        ColorThemeSeed("magenta", "Hyper Pink", Color(0xFFFFE4FA), Color(0xFFFF00E5), Color(0xFF3B0764), Color(0xCC2E023D), Color(0xCC7C3AED), Color(0xFFF472B6), Color(0xFFFF00E5), Color(0xFFD946EF)),
        ColorThemeSeed("lime", "Acid Lime", Color(0xFFF7FEE7), Color(0xFFA3E635), Color(0xFF1A2E05), Color(0xD9111827), null, Color(0xFF84CC16), Color(0xFFA3E635), Color(0xFF65A30D)),
        ColorThemeSeed("ivory", "Warm Ivory", Color(0xFFFAF5E4), Color(0xFFF59E0B), Color(0xFF1C1917), null, null, null, Color.Black, Color(0xFFD97706)),
        ColorThemeSeed("ice", "Arctic Ice", Color(0xFFE0F2FE), Color(0xFF38BDF8), Color(0xFF082F49), Color(0x990C4A6E), null, Color(0xFF7DD3FC), Color(0xFF38BDF8), Color(0xFF0284C7)),
        ColorThemeSeed("crimson", "Crimson Fury", Color(0xFFFFF1F2), Color(0xFFFB7185), Color.Black, Color(0xE6881337), null, Color(0xFFFDA4AF), Color(0xFFE11D48), Color(0xFFE11D48)),
        ColorThemeSeed("violet", "Plasma Violet", Color(0xFFF3E8FF), Color(0xFFC084FC), Color(0xFF2E1065), Color(0xFF5B18E6), Color(0xFF7C3AED), Color(0xFFA855F7), Color(0xFFA855F7), Color(0xFF6D28D9)),
        ColorThemeSeed("whitepill", "Clean White", Color(0xFF111827), Color(0xFF0284C7), null, Color(0xF5FFFFFF), null, Color(0xFFE2E8F0), Color(0x33000000), Color(0xFF0284C7)),
        ColorThemeSeed("obsidian", "Matte Obsidian", Color.White, Color(0xFF00E5FF), null, Color(0xE60F172A), null, Color(0xFF334155), Color(0x88000000), Color(0xFF2563EB)),
        ColorThemeSeed("sunset", "Sunset Blaze", Color.White, Color(0xFFFFEA00), Color(0xFF431407), Color(0xE6F97316), Color(0xE6EC4899), null, Color(0xFFF97316), Color(0xFFEA580C)),
        ColorThemeSeed("ocean", "Deep Ocean", Color(0xFFE0FFFF), Color(0xFF22D3EE), Color(0xFF083344), Color(0xE60F766E), Color(0xE61D4ED8), Color(0xFF2DD4BF), Color(0xFF06B6D4), Color(0xFF0D9488)),
        ColorThemeSeed("amberglass", "Amber Glass", Color(0xFFFFFBEB), Color(0xFFFBBF24), null, Color(0x66451A03), null, Color(0x99F59E0B), Color(0x55F59E0B), Color(0xFFB45309)),
        ColorThemeSeed("retroblue", "VHS Cobalt", Color(0xFFFFF59D), Color(0xFF00E5FF), Color.Black, Color(0xCC000080), null, Color.White, Color(0xFFFF006E), Color(0xFF1D4ED8)),
        ColorThemeSeed("paper", "Paper Kraft", Color(0xFF1F2937), Color(0xFFEA580C), null, Color(0xF2FDE68A), null, Color(0xFF92400E), null, Color(0xFFEA580C)),
        ColorThemeSeed("matrix", "Matrix Code", Color(0xFF6EE7B7), Color(0xFF10B981), Color(0xFF021A10), Color(0xD9021A10), null, Color(0xFF10B981), Color(0xFF10B981), Color(0xFF059669)),
        ColorThemeSeed("rose", "Rose Quartz", Color(0xFFFFF1F2), Color(0xFFF43F5E), null, Color(0x664C0519), null, Color(0x88FDA4AF), Color(0x66FB7185), Color(0xFFE11D48)),
        ColorThemeSeed("chrome", "Silver Chrome", Color(0xFFF8FAFC), Color(0xFF38BDF8), Color(0xFF0F172A), Color(0xCC1E293B), Color(0xCC475569), Color(0xFFCBD5E1), Color.Black, Color(0xFF0EA5E9)),
        ColorThemeSeed("cyberred", "Cyber Crimson", Color(0xFFFFE4E6), Color(0xFFFF1744), Color(0xFF45000E), Color(0xB3190005), null, Color(0xFFFF1744), Color(0xFFFF1744), Color(0xFFD50000))
    )

    private val fontSeeds = listOf(
        FontSeed("sg", "Grotesk", SpaceGroteskFamily, true, 0.5f),
        FontSeed("pjs", "Jakarta", PlusJakartaSansFamily, false, 0.2f),
        FontSeed("jbm", "Mono", JetBrainsMonoFamily, true, 1.1f),
        FontSeed("bebas", "Bebas", BebasNeueFamily, true, 1.8f),
        FontSeed("playfair", "Playfair", PlayfairDisplayFamily, false, 0.4f),
        FontSeed("pacifico", "Pacifico", PacificoFamily, false, 0.2f),
        FontSeed("oswald", "Oswald", OswaldFamily, true, 0.9f),
        FontSeed("bangers", "Bangers", BangersFamily, true, 1.3f),
        FontSeed("marker", "Marker", PermanentMarkerFamily, false, 0.4f),
        FontSeed("orbitron", "Orbitron", OrbitronFamily, true, 1.4f),
        FontSeed("cinzel", "Cinzel", CinzelFamily, true, 2.0f),
        FontSeed("fredoka", "Fredoka", FredokaFamily, false, 0.2f)
    )

    private val categoryList = SubtitleStyleCategory.entries.filter { it != SubtitleStyleCategory.ALL }
    private val animList = SubtitleAnimType.entries

    val styles: List<SubtitleStyleSpec> by lazy {
        val list = mutableListOf<SubtitleStyleSpec>()
        list.addAll(curatedCore)

        // Generate 528+ rich combinations including Word Pill, Italic, Editorial, and Capsule styles
        var idx = 0
        for (font in fontSeeds) {
            for (pal in paletteSeeds) {
                for (variant in 0..1) {
                    val id = "sty_${font.key}_${pal.key}_$variant"
                    if (list.any { it.id == id }) continue

                    val isWordPill = (idx % 5 == 0) && pal.wordPillBg != null
                    val cat = if (isWordPill) SubtitleStyleCategory.WORD_PILL else categoryList[idx % categoryList.size]
                    val anim = if (isWordPill) SubtitleAnimType.WORD_PILL else animList[idx % animList.size]
                    val usePillBg = (variant == 0) && pal.bg != null
                    val useOutline = (variant == 1) || pal.stroke != null
                    val useItalic = (idx % 7 == 0) && !font.upper
                    val tilt = when {
                        cat == SubtitleStyleCategory.COMIC -> if (idx % 2 == 0) -2.5f else 2f
                        cat == SubtitleStyleCategory.KINETIC -> -3f
                        else -> 0f
                    }
                    val suffix = when {
                        isWordPill -> "Word Pill"
                        variant == 0 -> "Box"
                        else -> "Glow"
                    }
                    list.add(
                        SubtitleStyleSpec(
                            id = id,
                            name = "${font.label} ${pal.label} $suffix",
                            category = cat,
                            fontFamily = font.family,
                            textColor = if (usePillBg && !isWordPill) pal.text else Color.White,
                            highlightColor = pal.highlight,
                            activeWordBgColor = if (isWordPill) pal.wordPillBg else null,
                            activeWordTextColor = if (isWordPill) Color.White else null,
                            strokeColor = if (useOutline) (pal.stroke ?: Color.Black) else null,
                            strokeWidthPx = if (useOutline) (if (font.family == BangersFamily || font.family == OswaldFamily) 7f else 5f) else 0f,
                            backgroundColor = if (usePillBg) pal.bg else null,
                            backgroundSecondaryColor = if (usePillBg && !isWordPill) pal.bg2 else null,
                            borderColor = if (usePillBg && !isWordPill) pal.border else null,
                            cornerRadiusDp = when (cat) {
                                SubtitleStyleCategory.GLASS -> 18f
                                SubtitleStyleCategory.RETRO -> 3f
                                SubtitleStyleCategory.EDITORIAL -> 2f
                                SubtitleStyleCategory.WORD_PILL -> 10f
                                else -> 12f
                            },
                            shadowColor = pal.shadow,
                            shadowBlur = if (pal.shadow != null) (if (cat == SubtitleStyleCategory.NEON) 20f else 10f) else 0f,
                            uppercase = font.upper,
                            italic = useItalic,
                            letterSpacingSp = font.spacing,
                            tiltDeg = tilt,
                            animation = anim,
                            previewSample = if (isWordPill) "It's written here" else "Pick a style"
                        )
                    )
                    idx++
                }
            }
        }
        list
    }

    fun byId(id: String): SubtitleStyleSpec = styles.firstOrNull { it.id == id } ?: styles.first()
}
