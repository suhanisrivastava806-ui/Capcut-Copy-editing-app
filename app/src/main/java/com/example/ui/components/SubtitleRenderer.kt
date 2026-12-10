package com.example.ui.components

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.GenericShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.ColorGradeSettings
import com.example.data.MaskConfig
import com.example.data.MaskShape
import com.example.data.SubtitleAnimType
import com.example.data.SubtitleStyleSpec
import com.example.data.SubtitleStylesCatalog
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun StyledSubtitleOverlay(
    text: String,
    styleId: String,
    progressInCue: Float = 0.5f,
    fontSizeScale: Float = 1f,
    modifier: Modifier = Modifier
) {
    val style = SubtitleStylesCatalog.byId(styleId)
    val displayText = if (style.uppercase) text.uppercase() else text

    val infiniteTransition = rememberInfiniteTransition(label = "sub_glow")
    val pulse by infiniteTransition.animateFloat(
        initialValue = 0.88f,
        targetValue = 1.12f,
        animationSpec = infiniteRepeatable(tween(700), RepeatMode.Reverse),
        label = "pulse"
    )

    val animScale = when (style.animation) {
        SubtitleAnimType.POP -> if (progressInCue < 0.18f) 0.78f + (progressInCue / 0.18f) * 0.28f else 1f
        SubtitleAnimType.GLOW_PULSE -> pulse
        else -> 1f
    }

    val animAlpha = when (style.animation) {
        SubtitleAnimType.FADE -> (progressInCue * 4f).coerceIn(0f, 1f)
        else -> 1f
    }

    val shownText = if (style.animation == SubtitleAnimType.TYPEWRITER) {
        val count = ((progressInCue * 1.4f).coerceIn(0.1f, 1f) * displayText.length).toInt().coerceAtLeast(1)
        displayText.take(count)
    } else {
        displayText
    }

    val words = shownText.split(" ")
    val activeWordIdx = (progressInCue * words.size).toInt().coerceIn(0, (words.size - 1).coerceAtLeast(0))

    val annotated = buildAnnotatedString {
        words.forEachIndexed { idx, w ->
            val color = when {
                style.animation == SubtitleAnimType.KARAOKE && idx <= activeWordIdx -> style.highlightColor
                style.animation == SubtitleAnimType.POP && idx == activeWordIdx -> style.highlightColor
                else -> style.textColor
            }
            withStyle(SpanStyle(color = color)) {
                append(w)
            }
            if (idx < words.lastIndex) append(" ")
        }
    }

    val baseFontSize = (18f * fontSizeScale).coerceIn(11f, 34f).sp
    val bgMod = if (style.backgroundColor != null) {
        Modifier
            .clip(RoundedCornerShape(style.cornerRadiusDp.dp))
            .background(style.backgroundColor)
            .let { m ->
                if (style.borderColor != null) {
                    m.border(1.5.dp, style.borderColor, RoundedCornerShape(style.cornerRadiusDp.dp))
                } else m
            }
            .padding(horizontal = 12.dp, vertical = 6.dp)
    } else {
        Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
    }

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .scale(animScale)
            .rotate(style.tiltDeg)
            .alpha(animAlpha)
            .then(bgMod)
    ) {
        val shadow = style.shadowColor?.let {
            Shadow(color = it, offset = Offset(0f, 2f), blurRadius = style.shadowBlur)
        }

        if (style.strokeColor != null && style.strokeWidthPx > 0f) {
            Text(
                text = shownText,
                style = TextStyle(
                    fontFamily = style.fontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = baseFontSize,
                    letterSpacing = style.letterSpacingSp.sp,
                    color = style.strokeColor,
                    drawStyle = Stroke(width = style.strokeWidthPx, join = StrokeJoin.Round)
                ),
                textAlign = TextAlign.Center
            )
        }

        Text(
            text = annotated,
            style = TextStyle(
                fontFamily = style.fontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = baseFontSize,
                letterSpacing = style.letterSpacingSp.sp,
                shadow = shadow
            ),
            textAlign = TextAlign.Center
        )
    }
}

fun buildMaskShape(mask: MaskConfig): Shape? {
    if (mask.shape == MaskShape.NONE) return null
    val scale = mask.scale.coerceIn(0.2f, 1.4f)
    return GenericShape { size: Size, _ ->
        val cx = size.width * mask.centerX
        val cy = size.height * mask.centerY
        val r = minOf(size.width, size.height) * 0.48f * scale
        when (mask.shape) {
            MaskShape.NONE -> {}
            MaskShape.LINEAR -> {
                moveTo(0f, 0f)
                lineTo(size.width * scale.coerceIn(0.1f, 1f), 0f)
                lineTo(size.width * scale.coerceIn(0.1f, 1f), size.height)
                lineTo(0f, size.height)
                close()
            }
            MaskShape.MIRROR -> {
                val halfH = (size.height * 0.42f * scale).coerceAtLeast(24f)
                moveTo(0f, cy - halfH)
                lineTo(size.width, cy - halfH)
                lineTo(size.width, cy + halfH)
                lineTo(0f, cy + halfH)
                close()
            }
            MaskShape.CIRCLE -> {
                addOval(androidx.compose.ui.geometry.Rect(cx - r, cy - r, cx + r, cy + r))
            }
            MaskShape.RECTANGLE -> {
                val rw = size.width * 0.45f * scale
                val rh = size.height * 0.42f * scale
                addRoundRect(
                    androidx.compose.ui.geometry.RoundRect(
                        cx - rw, cy - rh, cx + rw, cy + rh,
                        androidx.compose.ui.geometry.CornerRadius(24f, 24f)
                    )
                )
            }
            MaskShape.DIAMOND -> {
                moveTo(cx, cy - r)
                lineTo(cx + r, cy)
                lineTo(cx, cy + r)
                lineTo(cx - r, cy)
                close()
            }
            MaskShape.STAR -> {
                val points = 5
                val outer = r
                val inner = r * 0.45f
                for (i in 0 until points * 2) {
                    val rad = if (i % 2 == 0) outer else inner
                    val angle = -PI / 2.0 + i * PI / points
                    val px = cx + (rad * cos(angle)).toFloat()
                    val py = cy + (rad * sin(angle)).toFloat()
                    if (i == 0) moveTo(px, py) else lineTo(px, py)
                }
                close()
            }
            MaskShape.HEART -> {
                val path = Path().apply {
                    moveTo(cx, cy + r * 0.78f)
                    cubicTo(cx - r * 1.3f, cy + r * 0.05f, cx - r * 0.65f, cy - r * 0.95f, cx, cy - r * 0.35f)
                    cubicTo(cx + r * 0.65f, cy - r * 0.95f, cx + r * 1.3f, cy + r * 0.05f, cx, cy + r * 0.78f)
                    close()
                }
                addPath(path)
            }
        }
    }
}

fun buildColorGradeMatrix(grade: ColorGradeSettings): ColorMatrix {
    val sat = (1f + grade.saturation + grade.vibrance * 0.4f).coerceIn(0f, 2.2f)
    val con = (1f + grade.contrast * 0.8f).coerceIn(0.3f, 2.0f)
    val exp = (1f + grade.exposure * 0.55f).coerceIn(0.4f, 1.8f)
    val fadeLift = grade.fade * 38f

    val satMatrix = ColorMatrix().apply { setToSaturation(sat) }

    val rMul = exp * con * (1f + grade.temperature * 0.22f)
    val gMul = exp * con * (1f - grade.tint * 0.18f)
    val bMul = exp * con * (1f - grade.temperature * 0.22f)
    val translate = ((1f - con) * 128f) + fadeLift + (grade.shadows * 18f) + (grade.highlights * 14f)

    val toneMatrix = ColorMatrix(
        floatArrayOf(
            rMul, 0f, 0f, 0f, translate,
            0f, gMul, 0f, 0f, translate,
            0f, 0f, bMul, 0f, translate,
            0f, 0f, 0f, 1f, 0f
        )
    )
    toneMatrix.timesAssign(satMatrix)
    return toneMatrix
}
