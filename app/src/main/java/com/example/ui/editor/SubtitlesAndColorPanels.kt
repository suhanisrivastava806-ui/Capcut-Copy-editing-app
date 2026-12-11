package com.example.ui.editor

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.FormatSize
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
    var styleSearchQuery by remember { mutableStateOf("") }
    var manualText by remember { mutableStateOf("") }
    var showFullStyleSheet by remember { mutableStateOf(false) }

    val selectedCue = cues.firstOrNull { it.id == selectedCueId }
    val filteredStyles = remember(selectedCategory, styleSearchQuery) {
        val byCat = if (selectedCategory == SubtitleStyleCategory.ALL) {
            SubtitleStylesCatalog.styles
        } else {
            SubtitleStylesCatalog.styles.filter { it.category == selectedCategory }
        }
        if (styleSearchQuery.isBlank()) byCat
        else byCat.filter {
            it.name.contains(styleSearchQuery, ignoreCase = true) ||
                it.category.label.contains(styleSearchQuery, ignoreCase = true)
        }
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

        // Captions-style 2-Column Subtitle Styles Gallery (540+ Unique Styles)
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = "Subtitle Styles (${SubtitleStylesCatalog.styles.size})",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.primary
            )
            TextButton(onClick = { showFullStyleSheet = true }) {
                Icon(Icons.Default.GridView, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("Browse All")
            }
        }

        // Quick Captions-style Toolbar (Word Pill / Font / Color / Scale)
        Row(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState())
        ) {
            FilterChip(
                selected = selectedCategory == SubtitleStyleCategory.WORD_PILL,
                onClick = {
                    selectedCategory = if (selectedCategory == SubtitleStyleCategory.WORD_PILL) {
                        SubtitleStyleCategory.ALL
                    } else {
                        SubtitleStyleCategory.WORD_PILL
                    }
                },
                leadingIcon = { Icon(Icons.Default.Palette, contentDescription = null, modifier = Modifier.size(14.dp)) },
                label = { Text("Word Pill") }
            )
            FilterChip(
                selected = selectedCategory == SubtitleStyleCategory.EDITORIAL,
                onClick = {
                    selectedCategory = if (selectedCategory == SubtitleStyleCategory.EDITORIAL) {
                        SubtitleStyleCategory.ALL
                    } else {
                        SubtitleStyleCategory.EDITORIAL
                    }
                },
                leadingIcon = { Icon(Icons.Default.FormatSize, contentDescription = null, modifier = Modifier.size(14.dp)) },
                label = { Text("Aa Serif") }
            )
            if (selectedCue != null) {
                FilterChip(
                    selected = false,
                    onClick = {
                        val nextScale = if (selectedCue.fontSizeScale >= 1.5f) 0.9f else selectedCue.fontSizeScale + 0.15f
                        onUpdateCue(selectedCue.id) { it.copy(fontSizeScale = nextScale) }
                    },
                    label = { Text("A+ ${(selectedCue.fontSizeScale * 100).toInt()}%") }
                )
            }
        }

        OutlinedTextField(
            value = styleSearchQuery,
            onValueChange = { styleSearchQuery = it },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, modifier = Modifier.size(18.dp)) },
            placeholder = { Text("Search ${SubtitleStylesCatalog.styles.size} styles (e.g. Pill, Violet, Script)...") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            items(SubtitleStyleCategory.entries, key = { it.name }) { cat ->
                FilterChip(
                    selected = selectedCategory == cat,
                    onClick = { selectedCategory = cat },
                    label = { Text(cat.label) }
                )
            }
        }

        // 2-Column "Pick a style" Card Grid matching the reference UI
        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(264.dp)
        ) {
            items(filteredStyles, key = { it.id }) { spec ->
                val isSelected = spec.id == activeStyleId
                SubtitleStyleGridCard(
                    spec = spec,
                    isSelected = isSelected,
                    onClick = { onApplyStyleToAll(spec.id) }
                )
            }
        }
    }

    if (showFullStyleSheet) {
        FullSubtitleStylePickerSheet(
            styles = filteredStyles,
            activeStyleId = activeStyleId,
            selectedCategory = selectedCategory,
            searchQuery = styleSearchQuery,
            onSearchChange = { styleSearchQuery = it },
            onCategoryChange = { selectedCategory = it },
            onSelectStyle = {
                onApplyStyleToAll(it)
                showFullStyleSheet = false
            },
            onDismiss = { showFullStyleSheet = false }
        )
    }
}

@Composable
private fun SubtitleStyleGridCard(
    spec: com.example.data.SubtitleStyleSpec,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(Color(0xFF151821))
            .border(
                width = if (isSelected) 2.dp else 1.dp,
                color = if (isSelected) MaterialTheme.colorScheme.primary else Color(0xFF262A36),
                shape = RoundedCornerShape(14.dp)
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 8.dp, vertical = 10.dp)
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.height(50.dp).fillMaxWidth()
        ) {
            StyledSubtitleOverlay(
                text = spec.previewSample,
                styleId = spec.id,
                progressInCue = 0.72f,
                fontSizeScale = 0.72f
            )
        }
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = spec.name,
            style = MaterialTheme.typography.labelSmall,
            color = if (isSelected) MaterialTheme.colorScheme.primary else Color(0xFFB4BCD0),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun FullSubtitleStylePickerSheet(
    styles: List<com.example.data.SubtitleStyleSpec>,
    activeStyleId: String,
    selectedCategory: SubtitleStyleCategory,
    searchQuery: String,
    onSearchChange: (String) -> Unit,
    onCategoryChange: (SubtitleStyleCategory) -> Unit,
    onSelectStyle: (String) -> Unit,
    onDismiss: () -> Unit
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = Color(0xFF0D0F16)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .height(560.dp)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column {
                    Text("Pick a Caption Style", style = MaterialTheme.typography.titleLarge, color = Color.White)
                    Text("${styles.size} styles available", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                }
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Default.Close, contentDescription = "Close style picker", tint = Color.White)
                }
            }

            OutlinedTextField(
                value = searchQuery,
                onValueChange = onSearchChange,
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                placeholder = { Text("Search styles...") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                items(SubtitleStyleCategory.entries, key = { it.name }) { cat ->
                    FilterChip(
                        selected = selectedCategory == cat,
                        onClick = { onCategoryChange(cat) },
                        label = { Text(cat.label) }
                    )
                }
            }

            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                contentPadding = PaddingValues(bottom = 24.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.weight(1f)
            ) {
                items(styles, key = { it.id }) { spec ->
                    SubtitleStyleGridCard(
                        spec = spec,
                        isSelected = spec.id == activeStyleId,
                        onClick = { onSelectStyle(spec.id) }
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
        EmptyInspectorHint("Select a video or photo clip to run AI Color Grading or apply ${ColorPresetCatalog.presets.size} LUT presets.")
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

            Text("${ColorPresetCatalog.presets.size} Cinematic LUT Presets", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            LazyRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(ColorPresetCatalog.presets, key = { it.id }) { preset ->
                    val selected = clip.colorGrade.presetId == preset.id
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .width(86.dp)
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
                Text("${TransitionCatalog.presets.size} Clip Transition Presets", style = MaterialTheme.typography.titleMedium)
                LazyRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(TransitionCatalog.presets, key = { it.id }) { t ->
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

            Text("${VideoFxCatalog.presets.size} Real-Time Video FX Overlays", style = MaterialTheme.typography.titleMedium)
            LazyRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(VideoFxCatalog.presets, key = { it.id }) { fx ->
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
