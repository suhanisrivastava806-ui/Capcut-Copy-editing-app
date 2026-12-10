package com.example.ui.editor

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material.icons.filled.AudioFile
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.ContentCut
import androidx.compose.material.icons.filled.ContentPaste
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Diamond
import androidx.compose.material.icons.filled.Flip
import androidx.compose.material.icons.filled.PauseCircle
import androidx.compose.material.icons.filled.RotateRight
import androidx.compose.material3.Button
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.BlendModeOption
import com.example.data.ChromaKeyConfig
import com.example.data.Keyframe
import com.example.data.KeyframeEasing
import com.example.data.KeyframeProperty
import com.example.data.MaskConfig
import com.example.data.MaskShape
import com.example.data.PipOverlayClip
import com.example.data.VideoClip
import java.util.Locale

@Composable
fun TransformPanel(
    clip: VideoClip?,
    onSplit: () -> Unit,
    onDuplicate: () -> Unit,
    onFreeze: () -> Unit,
    onExtractAudio: () -> Unit,
    onDelete: () -> Unit,
    onUpdateClip: ((VideoClip) -> VideoClip) -> Unit
) {
    if (clip == null) {
        EmptyInspectorHint("Import or select a video clip on the timeline to edit transforms, speed, trim, and blend modes.")
        return
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // Quick Action Row
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            ToolActionChip(Icons.Default.ContentCut, "Split", onSplit, "tool_split_button")
            ToolActionChip(Icons.Default.ContentCopy, "Duplicate", onDuplicate, "tool_duplicate_button")
            ToolActionChip(Icons.Default.PauseCircle, "Freeze", onFreeze, "tool_freeze_button")
            ToolActionChip(Icons.Default.RotateRight, "Rotate 90°", {
                onUpdateClip { it.copy(rotationDeg = (it.rotationDeg + 90f) % 360f) }
            }, "tool_rotate90_button")
            ToolActionChip(Icons.Default.Flip, "Mirror H", {
                onUpdateClip { it.copy(flipHorizontal = !it.flipHorizontal) }
            }, "tool_fliph_button")
            ToolActionChip(Icons.Default.AudioFile, "Extract Audio", onExtractAudio, "tool_extract_audio_button")
            ToolActionChip(Icons.Default.Delete, "Delete", onDelete, "tool_delete_clip_button", isDestructive = true)
        }

        // Trim In / Out
        if (!clip.isImage && clip.sourceDurationMs > 1000L) {
            val durSec = clip.sourceDurationMs / 1000f
            LabeledSlider(
                label = "Trim In",
                valueText = String.format(Locale.US, "%.1fs", clip.trimStartMs / 1000f),
                value = (clip.trimStartMs / 1000f),
                range = 0f..(durSec - 0.6f).coerceAtLeast(0.1f),
                onValueChange = { s ->
                    val ms = (s * 1000L).toLong().coerceAtMost(clip.trimEndMs - 500L)
                    onUpdateClip { it.copy(trimStartMs = ms) }
                }
            )
            LabeledSlider(
                label = "Trim Out",
                valueText = String.format(Locale.US, "%.1fs", clip.trimEndMs / 1000f),
                value = (clip.trimEndMs / 1000f),
                range = 0.5f..durSec,
                onValueChange = { s ->
                    val ms = (s * 1000L).toLong().coerceAtLeast(clip.trimStartMs + 500L)
                    onUpdateClip { it.copy(trimEndMs = ms) }
                }
            )
        }

        // Speed & Reverse
        LabeledSlider(
            label = "Speed",
            valueText = String.format(Locale.US, "%.2fx", clip.speed),
            value = clip.speed,
            range = 0.25f..4.0f,
            onValueChange = { v -> onUpdateClip { it.copy(speed = v) } }
        )

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Reverse Playback & Vertical Flip", style = MaterialTheme.typography.bodyMedium)
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                FilterChip(
                    selected = clip.isReversed,
                    onClick = { onUpdateClip { it.copy(isReversed = !it.isReversed) } },
                    label = { Text("Reverse") }
                )
                FilterChip(
                    selected = clip.flipVertical,
                    onClick = { onUpdateClip { it.copy(flipVertical = !it.flipVertical) } },
                    label = { Text("Flip V") }
                )
            }
        }

        // Scale, Free Rotation, Opacity
        LabeledSlider(
            label = "Canvas Scale",
            valueText = "${(clip.scale * 100).toInt()}%",
            value = clip.scale,
            range = 0.3f..3.0f,
            onValueChange = { v -> onUpdateClip { it.copy(scale = v) } }
        )
        LabeledSlider(
            label = "Free Angle",
            valueText = "${clip.rotationDeg.toInt()}°",
            value = clip.rotationDeg,
            range = -180f..180f,
            onValueChange = { v -> onUpdateClip { it.copy(rotationDeg = v) } }
        )
        LabeledSlider(
            label = "Opacity",
            valueText = "${(clip.opacity * 100).toInt()}%",
            value = clip.opacity,
            range = 0f..1f,
            onValueChange = { v -> onUpdateClip { it.copy(opacity = v) } }
        )

        Text("Blend Mode", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Row(
            modifier = Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            BlendModeOption.entries.forEach { mode ->
                FilterChip(
                    selected = clip.blendMode == mode,
                    onClick = { onUpdateClip { it.copy(blendMode = mode) } },
                    label = { Text(mode.label) }
                )
            }
        }
    }
}

@Composable
fun PipMaskChromaPanel(
    isChromaMode: Boolean,
    clip: VideoClip?,
    pip: PipOverlayClip?,
    onAddPipMedia: () -> Unit,
    onDeletePip: () -> Unit,
    onUpdatePip: ((PipOverlayClip) -> PipOverlayClip) -> Unit,
    onUpdateClipMask: ((MaskConfig) -> MaskConfig) -> Unit,
    onUpdateClipChroma: ((ChromaKeyConfig) -> ChromaKeyConfig) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        if (!isChromaMode) {
            // PiP Controls + Masking
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Button(
                    onClick = onAddPipMedia,
                    modifier = Modifier.testTag("add_pip_button")
                ) {
                    Icon(Icons.Default.AddPhotoAlternate, contentDescription = null, modifier = Modifier.size(18.dp))
                    Text("Add PiP Overlay", modifier = Modifier.padding(start = 6.dp))
                }
                if (pip != null) {
                    OutlinedButton(onClick = onDeletePip) {
                        Icon(Icons.Default.Delete, contentDescription = null, modifier = Modifier.size(16.dp))
                        Text("Remove PiP", modifier = Modifier.padding(start = 4.dp))
                    }
                }
            }

            if (pip != null) {
                Text("Active PiP: ${pip.displayName} (Drag directly on preview)", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                LabeledSlider("PiP Size", "${(pip.scale * 100).toInt()}%", pip.scale, 0.18f..0.85f) { v ->
                    onUpdatePip { it.copy(scale = v) }
                }
                LabeledSlider("PiP Rotation", "${pip.rotationDeg.toInt()}°", pip.rotationDeg, -180f..180f) { v ->
                    onUpdatePip { it.copy(rotationDeg = v) }
                }
                LabeledSlider("PiP Corner Radius", "${pip.cornerRadiusDp.toInt()}dp", pip.cornerRadiusDp, 0f..48f) { v ->
                    onUpdatePip { it.copy(cornerRadiusDp = v) }
                }
                LabeledSlider("PiP Opacity", "${(pip.opacity * 100).toInt()}%", pip.opacity, 0.1f..1f) { v ->
                    onUpdatePip { it.copy(opacity = v) }
                }
            }

            if (clip != null) {
                Text("Mask Shape (Main Clip)", style = MaterialTheme.typography.titleMedium)
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    MaskShape.entries.forEach { shape ->
                        FilterChip(
                            selected = clip.mask.shape == shape,
                            onClick = { onUpdateClipMask { it.copy(shape = shape) } },
                            label = { Text(shape.label) }
                        )
                    }
                }
                if (clip.mask.shape != MaskShape.NONE) {
                    LabeledSlider("Mask Scale", "${(clip.mask.scale * 100).toInt()}%", clip.mask.scale, 0.2f..1.3f) { v ->
                        onUpdateClipMask { it.copy(scale = v) }
                    }
                    LabeledSlider("Mask Feather", "${(clip.mask.feather * 100).toInt()}%", clip.mask.feather, 0f..0.5f) { v ->
                        onUpdateClipMask { it.copy(feather = v) }
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Invert Mask Region", style = MaterialTheme.typography.bodyMedium)
                        Switch(
                            checked = clip.mask.inverted,
                            onCheckedChange = { inv -> onUpdateClipMask { it.copy(inverted = inv) } }
                        )
                    }
                }
            }
        } else {
            // Chroma Key & Portrait Cutout
            if (clip == null) {
                EmptyInspectorHint("Select a video or PiP clip to apply Chroma Key green-screen removal and Portrait Cutout.")
                return
            }
            val chroma = clip.chromaKey
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column {
                    Text("Chroma Key Green/Blue Screen", style = MaterialTheme.typography.titleMedium)
                    Text("Remove solid studio backgrounds cleanly", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Switch(
                    checked = chroma.enabled,
                    onCheckedChange = { en -> onUpdateClipChroma { it.copy(enabled = en) } },
                    modifier = Modifier.testTag("chroma_enable_switch")
                )
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text("Key Color:", style = MaterialTheme.typography.labelMedium)
                val keyColors = listOf(
                    0xFF00FF00L to "Green",
                    0xFF0044FFL to "Blue",
                    0xFFFF00AAL to "Magenta",
                    0xFF00E5FFL to "Cyan"
                )
                keyColors.forEach { (hex, label) ->
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .clip(CircleShape)
                            .background(Color(hex))
                            .border(
                                width = if (chroma.keyColorHex == hex) 3.dp else 1.dp,
                                color = if (chroma.keyColorHex == hex) Color.White else Color.Gray,
                                shape = CircleShape
                            )
                            .clickable { onUpdateClipChroma { it.copy(enabled = true, keyColorHex = hex) } }
                    )
                }
            }

            LabeledSlider("Tolerance / Intensity", "${(chroma.intensity * 100).toInt()}%", chroma.intensity, 0f..1f) { v ->
                onUpdateClipChroma { it.copy(intensity = v) }
            }
            LabeledSlider("Shadow Edge", "${(chroma.shadowEdge * 100).toInt()}%", chroma.shadowEdge, 0f..1f) { v ->
                onUpdateClipChroma { it.copy(shadowEdge = v) }
            }
            LabeledSlider("Spill Suppression", "${(chroma.spillSuppression * 100).toInt()}%", chroma.spillSuppression, 0f..1f) { v ->
                onUpdateClipChroma { it.copy(spillSuppression = v) }
            }
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("AI Auto Portrait Cutout", style = MaterialTheme.typography.bodyMedium)
                Switch(
                    checked = chroma.autoCutoutPortrait,
                    onCheckedChange = { en -> onUpdateClipChroma { it.copy(enabled = true, autoCutoutPortrait = en) } }
                )
            }
        }
    }
}

@Composable
fun KeyframePanel(
    clip: VideoClip?,
    copiedCount: Int,
    onAddKeyframe: (KeyframeProperty, Float, KeyframeEasing) -> Unit,
    onRemoveKeyframe: (String) -> Unit,
    onCopyKeyframes: () -> Unit,
    onPasteKeyframes: () -> Unit,
    onClearKeyframes: () -> Unit
) {
    if (clip == null) {
        EmptyInspectorHint("Select a clip to pin, copy, paste, and ease motion keyframes.")
        return
    }

    var selectedProp by remember { mutableStateOf(KeyframeProperty.SCALE) }
    var selectedEasing by remember { mutableStateOf(KeyframeEasing.EASE_IN_OUT) }
    var propValue by remember(selectedProp) { mutableFloatStateOf(selectedProp.defaultVal) }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // Copy / Paste / Pin Keyframes Row
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Button(
                onClick = { onAddKeyframe(selectedProp, propValue, selectedEasing) },
                modifier = Modifier.testTag("pin_keyframe_button")
            ) {
                Icon(Icons.Default.Diamond, contentDescription = null, modifier = Modifier.size(16.dp))
                Text("Pin Keyframe", modifier = Modifier.padding(start = 6.dp))
            }
            FilledTonalButton(
                onClick = onCopyKeyframes,
                modifier = Modifier.testTag("copy_keyframes_button")
            ) {
                Icon(Icons.Default.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                Text("Copy (${clip.keyframes.size})", modifier = Modifier.padding(start = 4.dp))
            }
            FilledTonalButton(
                onClick = onPasteKeyframes,
                modifier = Modifier.testTag("paste_keyframes_button")
            ) {
                Icon(Icons.Default.ContentPaste, contentDescription = null, modifier = Modifier.size(16.dp))
                Text("Paste ($copiedCount)", modifier = Modifier.padding(start = 4.dp))
            }
            if (clip.keyframes.isNotEmpty()) {
                OutlinedButton(onClick = onClearKeyframes) {
                    Text("Clear")
                }
            }
        }

        // Property Selector
        Row(
            modifier = Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            KeyframeProperty.entries.forEach { prop ->
                FilterChip(
                    selected = selectedProp == prop,
                    onClick = {
                        selectedProp = prop
                        propValue = prop.defaultVal
                    },
                    label = { Text(prop.label) }
                )
            }
        }

        LabeledSlider(
            label = "${selectedProp.label} Value",
            valueText = String.format(Locale.US, "%.2f", propValue),
            value = propValue,
            range = selectedProp.minVal..selectedProp.maxVal,
            onValueChange = { propValue = it }
        )

        // Easing Curve Selector
        Text("Easing Curve", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Row(
            modifier = Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            KeyframeEasing.entries.forEach { easing ->
                FilterChip(
                    selected = selectedEasing == easing,
                    onClick = { selectedEasing = easing },
                    label = { Text(easing.label) }
                )
            }
        }

        if (clip.keyframes.isNotEmpty()) {
            Text("Clip Keyframes (${clip.keyframes.size})", style = MaterialTheme.typography.labelMedium)
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                clip.keyframes.forEach { kf ->
                    FilterChip(
                        selected = true,
                        onClick = { onRemoveKeyframe(kf.id) },
                        label = {
                            Text("◆ ${kf.property.label} @ ${String.format(Locale.US, "%.1fs", kf.timeOffsetMs / 1000f)} ×")
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun LabeledSlider(
    label: String,
    valueText: String,
    value: Float,
    range: ClosedFloatingPointRange<Float>,
    onValueChange: (Float) -> Unit
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(label, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
            Text(valueText, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
        }
        Slider(
            value = value.coerceIn(range.start, range.endInclusive),
            onValueChange = onValueChange,
            valueRange = range,
            modifier = Modifier.height(28.dp)
        )
    }
}

@Composable
fun ToolActionChip(
    icon: ImageVector,
    label: String,
    onClick: () -> Unit,
    tag: String,
    isDestructive: Boolean = false
) {
    val bg = if (isDestructive) MaterialTheme.colorScheme.tertiaryContainer else MaterialTheme.colorScheme.surfaceContainerHigh
    val fg = if (isDestructive) MaterialTheme.colorScheme.onTertiaryContainer else MaterialTheme.colorScheme.onSurface
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .clip(RoundedCornerShape(10.dp))
            .background(bg)
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 8.dp)
            .testTag(tag)
    ) {
        Icon(icon, contentDescription = label, tint = fg, modifier = Modifier.size(16.dp))
        Spacer(modifier = Modifier.width(6.dp))
        Text(label, style = MaterialTheme.typography.labelMedium, color = fg)
    }
}

@Composable
fun EmptyInspectorHint(message: String) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .fillMaxWidth()
            .padding(24.dp)
    ) {
        Text(
            text = message,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
