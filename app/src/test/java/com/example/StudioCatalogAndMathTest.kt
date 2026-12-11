package com.example

import com.example.data.ColorPresetCatalog
import com.example.data.FeatureCatalog
import com.example.data.Keyframe
import com.example.data.KeyframeEasing
import com.example.data.KeyframeProperty
import com.example.data.SubtitleStylesCatalog
import com.example.data.TransitionCatalog
import com.example.data.VideoFxCatalog
import com.example.data.VoicePresetCatalog
import com.example.media.KeyframeInterpolator
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class StudioCatalogAndMathTest {

    @Test
    fun catalogsMeetRequiredFeatureAndStyleCounts() {
        assertTrue(
            "Expected 2000+ features, found ${FeatureCatalog.allFeatures.size}",
            FeatureCatalog.allFeatures.size >= 2000
        )
        assertTrue(
            "Expected 500+ unique subtitle styles, found ${SubtitleStylesCatalog.styles.size}",
            SubtitleStylesCatalog.styles.size >= 500
        )
        assertEquals(
            SubtitleStylesCatalog.styles.size,
            SubtitleStylesCatalog.styles.map { it.id }.toSet().size
        )
        assertTrue(ColorPresetCatalog.presets.size >= 60)
        assertTrue(TransitionCatalog.presets.size >= 48)
        assertTrue(VoicePresetCatalog.presets.size >= 32)
        assertTrue(VideoFxCatalog.presets.size >= 36)
        assertTrue(SubtitleStylesCatalog.byId("sig_live_pink_pill").activeWordBgColor != null)
        assertTrue(SubtitleStylesCatalog.byId("sig_pick_pink_pill").activeWordBgColor != null)
    }

    @Test
    fun keyframeInterpolatorEvaluatesMidpointAndBounds() {
        val kfs = listOf(
            Keyframe(timeOffsetMs = 1000L, property = KeyframeProperty.SCALE, value = 1.0f, easing = KeyframeEasing.LINEAR),
            Keyframe(timeOffsetMs = 3000L, property = KeyframeProperty.SCALE, value = 2.0f, easing = KeyframeEasing.LINEAR)
        )
        assertEquals(1.0f, KeyframeInterpolator.evaluateProperty(kfs, KeyframeProperty.SCALE, 500L, 1.0f), 0.001f)
        assertEquals(1.5f, KeyframeInterpolator.evaluateProperty(kfs, KeyframeProperty.SCALE, 2000L, 1.0f), 0.001f)
        assertEquals(2.0f, KeyframeInterpolator.evaluateProperty(kfs, KeyframeProperty.SCALE, 4000L, 1.0f), 0.001f)
    }
}
