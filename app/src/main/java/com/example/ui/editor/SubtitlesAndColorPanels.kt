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
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.ColorGradeSettings
import com.example.data.ColorPreset
import com.example.data.ColorPresetCatalog
import com.example.data.SubtitleCue
import com.example.data.SubtitleStyleCategory
import com.example.data.SubtitleStylesCatalog
import com.example.data.TransitionCatalog
import com.example.data.VideoClip
import com.example.data.VideoFxCatalog
import com.example.ui.AiTaskState
import com.example.ui.components.StyledSubtitleOverlay

@Composable
fun SubtitlesPanel(
    cues: List<SubtitleCue>,
    selectedCueId: String?,
    activeStyleId: String,
    aiState: AiTaskState,
    onGenerateAiSubtitles: (String, String) -> Unit,
    onTranslateSubtitles: (String) -> Unit,
    onAddManualCue: (String) -> Unit,
    onSelectCue: (String) -> Unit,
    onUpdateCue: (String, (SubtitleCue) -> SubtitleCue) -> Unit,
    onDeleteCue: (String) -> Unit,
    onApplyStyleToAll: (String) -> Unit,
    onDismissAiBanner: () -> Unit
) {
    var spokenNotes by remember { mutableStateOf("") }
    var selectedLang by remember { mutableStateOf("English") }
    var selectedCategory by remember { mutableStateOf(SubtitleStyleCategory.ALL) }
    var manualText by remember { mutableStateOf("") }

    val selectedCue = cues.firstOrNull { it.id == selectedCueId }
    val filteredStyles = remember(selectedCategory) {
        if (selectedCategory == SubtitleStyleCategory.ALL) SubtitleStylesCatalog.styles
        else SubtitleStylesCatalog.styles.filter { it.category == selectedCategory }
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        AiStatusCard(aiState = aiState, onDismiss = onDismissAiBanner)

        // AI Auto Subtitles Section
        Text("AI Auto Subtitles Generator", style = MaterialTheme.typography.titleMedium)
        Row(
            modifier = Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            listOf("English", "Spanish", "Hindi", "Japanese", "French", "Korean", "German").forEach { lang ->
                FilterChip(
                    selected = selectedLang == lang,
                    onClick = { selectedLang = lang },
                    label = { Text(lang) }
                )
            }
        }

        OutlinedTextField(
            value = spokenNotes,
            onValueChange = { spokenNotes = it },
            label = { Text("Optional speech / topic context for AI") },
            placeholder = { Text("e.g. Fast-paced travel vlog hook about Tokyo") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
            Button(
                onClick = { onGenerateAiSubtitles(selectedLang, spokenNotes) },
                enabled = aiState !is AiTaskState.Loading,
                modifier = Modifier.weight(1f).testTag("generate_ai_subtitles_button")
            ) {
                Icon(Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                Text("Auto Generate", modifier = Modifier.padding(start = 6.dp))
            }
            FilledTonalButton(
                onClick = { onTranslateSubtitles(selectedLang) },
                enabled = aiState !is AiTaskState.Loading && cues.isNotEmpty(),
                modifier = Modifier.testTag("translate_subtitles_button")
            ) {
                Icon(Icons.Default.Translate, contentDescription = null, modifier = Modifier.size(16.dp))
                Text("Translate", modifier = Modifier.padding(start = 4.dp))
            }
        }

        // Manual Caption Adder & Editor
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(
                value = manualText,
                onValueChange = { manualText = it },
                label = { Text("Add / Edit Caption") },
                singleLine = true,
                modifier = Modifier.weight(1f)
            )
            FilledTonalButton(
                onClick = {
                    onAddManualCue(manualText)
                    manualText = ""
                },
                modifier = Modifier.testTag("add_manual_subtitle_button")
            ) {
                Icon(Icons.Default.Add, contentDescription = "Add caption")
            }
        }

        if (selectedCue != null) {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerHigh),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Selected Cue", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                        IconButton(onClick = { onDeleteCue(selectedCue.id) }, modifier = Modifier.size(28.dp)) {
                            Icon(Icons.Default.Delete, contentDescription = "Delete cue", tint = MaterialTheme.colorScheme.tertiary, modifier = Modifier.size(16.dp))
                        }
                    }
                    OutlinedTextField(
                        value = selectedCue.text,
                        onValueChange = { txt -> onUpdateCue(selectedCue.id) { it.copy(text = txt) } },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    LabeledSlider("Vertical Position", "${(selectedCue.posYNormalized * 100).toInt()}%", selectedCue.posYNormalized, 0.12f..0.92f) { y ->
                        onUpdateCue(selectedCue.id) { it.copy(posYNormalized = y) }
                    }
                    LabeledSlider("Text Scale", "${(selectedCue.fontSizeScale * 100).toInt()}%", selectedCue.fontSizeScale, 0.6f..1.8f) { sc ->
                        onUpdateCue(selectedCue.id) { it.copy(fontSizeScale = sc) }
                    }
                }
            }
        }

        if (cues.isNotEmpty()) {
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                cues.forEach { cue ->
                    FilterChip(
                        selected = cue.id == selectedCueId,
                        onClick = { onSelectCue(cue.id) },
                        label = { Text(cue.text, maxLines = 1, overflow = TextOverflow.Ellipsis) }
                    )
                }
            }
        }

        // 54 Unique Subtitle Styles Gallery
        Text(
            text = "Subtitle Style Gallery (${SubtitleStylesCatalog.styles.size} Unique Styles)",
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.primary
        )
        Row(
            modifier = Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            SubtitleStyleCategory.entries.forEach { cat ->
                FilterChip(
                    selected = selectedCategory == cat,
                    onClick = { selectedCategory = cat },
                    label = { Text(cat.label) }
                )
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            filteredStyles.forEach { spec ->
                val isSelected = spec.id == activeStyleId
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .width(126.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color(0xFF0A0C12))
                        .border(
                            width = if (isSelected) 2.dp else 1.dp,
                            color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
                            shape = RoundedCornerShape(12.dp)
                        )
                        .clickable { onApplyStyleToAll(spec.id) }
                        .padding(8.dp)
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier.height(44.dp).fillMaxWidth()
                    ) {
                        StyledSubtitleOverlay(
                            text = "STYLE",
                            styleId = spec.id,
                            fontSizeScale = 0.72f
                        )
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = spec.name,
                        style = MaterialTheme.typography.labelSmall,
                        color = if (isSelected) MaterialTheme.colorScheme.primary else Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Composable
fun ColorAndTransitionsPanel(
    isTransitionsMode: Boolean,
    clip: VideoClip?,
    globalFxId: String,
    aiState: AiTaskState,
    onRunAiColorGrade: (String) -> Unit,
    onApplyColorPreset: (ColorPreset) -> Unit,
    onUpdateColorGrade: ((ColorGradeSettings) -> ColorGradeSettings) -> Unit,
    onUpdateClip: ((VideoClip) -> VideoClip) -> Unit,
    onSetGlobalFx: (String) -> Unit,
    onDismissAiBanner: () -> Unit
) {
    if (clip == null && !isTransitionsMode) {
        EmptyInspectorHint("Select a video or photo clip to run AI Color Grading or apply 24 LUT presets.")
        return
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        if (!isTransitionsMode && clip != null) {
            AiStatusCard(aiState = aiState, onDismiss = onDismissAiBanner)

            var moodPrompt by remember { mutableStateOf("") }
            Text("AI-Powered Color Grading", style = MaterialTheme.typography.titleMedium)
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = moodPrompt,
                    onValueChange = { moodPrompt = it },
                    label = { Text("Mood or film look (optional)") },
                    placeholder = { Text("e.g. Moody cyber blade runner, warm sunset") },
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
                Button(
                    onClick = { onRunAiColorGrade(moodPrompt) },
                    enabled = aiState !is AiTaskState.Loading,
                    modifier = Modifier.testTag("ai_color_grade_button")
                ) {
                    Icon(Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                    Text("AI Grade", modifier = Modifier.padding(start = 4.dp))
                }
            }

            if (clip.colorGrade.aiRationale.isNotBlank()) {
                Text(
                    text = "AI Colorist: ${clip.colorGrade.aiRationale}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            Text("24 Cinematic LUT Presets", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ColorPresetCatalog.presets.forEach { preset ->
                    val selected = clip.colorGrade.presetId == preset.id
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .width(82.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(MaterialTheme.colorScheme.surfaceContainerHigh)
                            .border(
                                width = if (selected) 2.dp else 1.dp,
                                color = if (selected) MaterialTheme.colorScheme.primary else Color.Transparent,
                                shape = RoundedCornerShape(10.dp)
                            )
                            .clickable { onApplyColorPreset(preset) }
                            .padding(8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(28.dp)
                                .clip(CircleShape)
                                .background(preset.badgeColor)
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(preset.name, style = MaterialTheme.typography.labelSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                }
            }

            val cg = clip.colorGrade
            LabeledSlider("Exposure", "${(cg.exposure * 100).toInt()}", cg.exposure, -0.6f..0.6f) { v -> onUpdateColorGrade { it.copy(presetId = "custom", exposure = v) } }
            LabeledSlider("Contrast", "${(cg.contrast * 100).toInt()}", cg.contrast, -0.6f..0.6f) { v -> onUpdateColorGrade { it.copy(presetId = "custom", contrast = v) } }
            LabeledSlider("Saturation", "${(cg.saturation * 100).toInt()}", cg.saturation, -1f..0.7f) { v -> onUpdateColorGrade { it.copy(presetId = "custom", saturation = v) } }
            LabeledSlider("Temperature", "${(cg.temperature * 100).toInt()}", cg.temperature, -0.6f..0.6f) { v -> onUpdateColorGrade { it.copy(presetId = "custom", temperature = v) } }
            LabeledSlider("Tint", "${(cg.tint * 100).toInt()}", cg.tint, -0.5f..0.5f) { v -> onUpdateColorGrade { it.copy(presetId = "custom", tint = v) } }
            LabeledSlider("Highlights", "${(cg.highlights * 100).toInt()}", cg.highlights, -0.5f..0.5f) { v -> onUpdateColorGrade { it.copy(presetId = "custom", highlights = v) } }
            LabeledSlider("Shadows", "${(cg.shadows * 100).toInt()}", cg.shadows, -0.5f..0.5f) { v -> onUpdateColorGrade { it.copy(presetId = "custom", shadows = v) } }
            LabeledSlider("Vibrance", "${(cg.vibrance * 100).toInt()}", cg.vibrance, -0.4f..0.6f) { v -> onUpdateColorGrade { it.copy(presetId = "custom", vibrance = v) } }
            LabeledSlider("Vignette", "${(cg.vignette * 100).toInt()}%", cg.vignette, 0f..0.6f) { v -> onUpdateColorGrade { it.copy(presetId = "custom", vignette = v) } }
            LabeledSlider("Fade Matte", "${(cg.fade * 100).toInt()}%", cg.fade, 0f..0.4f) { v -> onUpdateColorGrade { it.copy(presetId = "custom", fade = v) } }
            LabeledSlider("Sharpen", "${(cg.sharpen * 100).toInt()}%", cg.sharpen, 0f..0.6f) { v -> onUpdateColorGrade { it.copy(presetId = "custom", sharpen = v) } }
            LabeledSlider("Film Grain", "${(cg.grain * 100).toInt()}%", cg.grain, 0f..0.5f) { v -> onUpdateColorGrade { it.copy(presetId = "custom", grain = v) } }
        } else {
            // Transitions & Video FX
            if (clip != null) {
                Text("20 Clip Transition Presets", style = MaterialTheme.typography.titleMedium)
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    TransitionCatalog.presets.forEach { t ->
                        FilterChip(
                            selected = clip.transitionInId == t.id,
                            onClick = { onUpdateClip { it.copy(transitionInId = t.id) } },
                            label = { Text(t.name) }
                        )
                    }
                }
                LabeledSlider(
                    label = "Transition Duration",
                    valueText = "${clip.transitionDurationMs}ms",
                    value = clip.transitionDurationMs.toFloat(),
                    range = 200f..2000f,
                    onValueChange = { v -> onUpdateClip { it.copy(transitionDurationMs = v.toLong()) } }
                )
            }

            Text("14 Real-Time Video FX Overlays", style = MaterialTheme.typography.titleMedium)
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                VideoFxCatalog.presets.forEach { fx ->
                    val selected = globalFxId == fx.id
                    Column(
                        modifier = Modifier
                            .width(108.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(MaterialTheme.colorScheme.surfaceContainerHigh)
                            .border(
                                width = if (selected) 2.dp else 1.dp,
                                color = if (selected) fx.accentColor else Color.Transparent,
                                shape = RoundedCornerShape(10.dp)
                            )
                            .clickable { onSetGlobalFx(fx.id) }
                            .padding(10.dp)
                    ) {
                        Text(fx.name, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = fx.accentColor, maxLines = 1)
                        Text(fx.description, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 2)
                    }
                }
            }
        }
    }
}

@Composable
fun AiStatusCard(aiState: AiTaskState, onDismiss: () -> Unit) {
    when (aiState) {
        AiTaskState.Idle -> Unit
        is AiTaskState.Loading -> {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(12.dp)
                ) {
                    CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(aiState.label, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onPrimaryContainer)
                }
            }
        }
        is AiTaskState.Success -> {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer),
                modifier = Modifier.fillMaxWidth().clickable(onClick = onDismiss)
            ) {
                Text(
                    text = "${aiState.message} (Tap to dismiss)",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                    modifier = Modifier.padding(12.dp)
                )
            }
        }
        is AiTaskState.Error -> {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.tertiaryContainer),
                modifier = Modifier.fillMaxWidth().clickable(onClick = onDismiss)
            ) {
                Text(
                    text = "AI Error: ${aiState.message} (Tap to dismiss)",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onTertiaryContainer,
                    modifier = Modifier.padding(12.dp)
                )
            }
        }
    }
}
