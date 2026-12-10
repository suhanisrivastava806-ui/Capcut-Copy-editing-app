package com.example.media

import com.example.data.Keyframe
import com.example.data.KeyframeEasing
import com.example.data.KeyframeProperty
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.pow
import kotlin.math.sin

object KeyframeInterpolator {
    fun evaluateProperty(
        keyframes: List<Keyframe>,
        property: KeyframeProperty,
        timeInClipMs: Long,
        fallbackValue: Float
    ): Float {
        val list = keyframes
            .filter { it.property == property }
            .sortedBy { it.timeOffsetMs }

        if (list.isEmpty()) return fallbackValue
        if (timeInClipMs <= list.first().timeOffsetMs) return list.first().value
        if (timeInClipMs >= list.last().timeOffsetMs) return list.last().value

        for (i in 0 until list.lastIndex) {
            val a = list[i]
            val b = list[i + 1]
            if (timeInClipMs in a.timeOffsetMs..b.timeOffsetMs) {
                val span = (b.timeOffsetMs - a.timeOffsetMs).coerceAtLeast(1L).toFloat()
                val rawT = ((timeInClipMs - a.timeOffsetMs).toFloat() / span).coerceIn(0f, 1f)
                val easedT = applyEasing(rawT, b.easing)
                return a.value + (b.value - a.value) * easedT
            }
        }
        return fallbackValue
    }

    private fun applyEasing(t: Float, easing: KeyframeEasing): Float = when (easing) {
        KeyframeEasing.LINEAR -> t
        KeyframeEasing.EASE_IN -> t * t
        KeyframeEasing.EASE_OUT -> 1f - (1f - t) * (1f - t)
        KeyframeEasing.EASE_IN_OUT -> (-(cos(PI * t) - 1.0) / 2.0).toFloat()
        KeyframeEasing.SPRING -> {
            if (t == 0f || t == 1f) t
            else (2.0.pow((-10f * t).toDouble()) * sin((t * 10f - 0.75f) * (2f * PI / 3f)) + 1.0).toFloat()
        }
    }
}
