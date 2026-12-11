package com.example.ui.editor

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AudioFile
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.RecordVoiceOver
import androidx.compose.material.icons.filled.SaveAlt
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.data.AudioTrackClip
import com.example.data.EditorTab
import com.example.data.ExportCodec
import com.example.data.ExportResolution
import com.example.data.ExportSettings
import com.example.data.FeatureCatalog
import com.example.data.VideoClip
import com.example.data.VideoProject
import com.example.data.VoicePresetCatalog
import com.example.media.ExportUiState
import java.io.File
import java.util.Locale

@Composable
fun AudioMixerPanel(
    project: VideoProject,
    activeClip: VideoClip?,
    activeAudio: AudioTrackClip?,
    isPlaying: Boolean,
    isRecordingVoice: Boolean,
    micAmplitude: Float,
    onAddAudioFile: () -> Unit,
    onToggleVoiceRecord: () -> Unit,
    onPermissionDenied: () -> Unit,
    onSetMasterVolume: (Float) -> Unit,
    onUpdateClipVoice: (String) -> Unit,
    onUpdateClipVolume: (Float) -> Unit,
    onUpdateAudio: ((AudioTrackClip) -> AudioTrackClip) -> Unit,
    onDeleteAudio: () -> Unit
) {
    val context = LocalContext.current
    val micPermLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) onToggleVoiceRecord() else onPermissionDenied()
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // Add Audio + Record Voiceover Row
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            FilledTonalButton(
                onClick = onAddAudioFile,
                modifier = Modifier.weight(1f).testTag("add_audio_track_button")
            ) {
                Icon(Icons.Default.AudioFile, contentDescription = null, modifier = Modifier.size(16.dp))
                Text("Add Music / SFX", modifier = Modifier.padding(start = 6.dp))
            }
            Button(
                onClick = {
                    val granted = ContextCompat.checkSelfPermission(
                        context,
                        Manifest.permission.RECORD_AUDIO
                    ) == PackageManager.PERMISSION_GRANTED
                    if (granted) onToggleVoiceRecord()
                    else micPermLauncher.launch(Manifest.permission.RECORD_AUDIO)
                },
                colors = if (isRecordingVoice) ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.tertiary)
                else ButtonDefaults.buttonColors(),
                modifier = Modifier.weight(1f).testTag("record_voiceover_button")
            ) {
                Icon(
                    if (isRecordingVoice) Icons.Default.Stop else Icons.Default.Mic,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp)
                )
                Text(if (isRecordingVoice) "Stop Mic" else "Voiceover", modifier = Modifier.padding(start = 6.dp))
            }
        }

        if (isRecordingVoice) {
            val animLevel by animateFloatAsState(targetValue = micAmplitude, label = "mic_vu")
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(MaterialTheme.colorScheme.tertiaryContainer)
                    .padding(10.dp)
            ) {
                Text("Recording Live Voiceover...", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onTertiaryContainer)
                Spacer(modifier = Modifier.height(6.dp))
                LinearProgressIndicator(progress = { animLevel.coerceIn(0.05f, 1f) }, modifier = Modifier.fillMaxWidth().height(8.dp))
            }
        }

        // Master Bus Fader + Animated Stereo VU Meter
        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerHigh),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Master Bus Output", style = MaterialTheme.typography.titleMedium)
                    Text("${(project.masterVolume * 100).toInt()}%", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                }
                StereoVuBar(level = if (isPlaying) (0.55f * project.masterVolume).coerceIn(0.05f, 1f) else 0.08f)
                Slider(
                    value = project.masterVolume,
                    onValueChange = onSetMasterVolume,
                    valueRange = 0f..1.5f,
                    modifier = Modifier.height(28.dp)
                )
            }
        }

        // 32 Voice Changer Presets
        val currentVoiceId = activeAudio?.voiceEffectId ?: activeClip?.voiceEffectId ?: "natural"
        Text("${VoicePresetCatalog.presets.size} Voice Changer FX", style = MaterialTheme.typography.titleMedium)
        LazyRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(VoicePresetCatalog.presets, key = { it.id }) { preset ->
                val selected = currentVoiceId == preset.id
                Column(
                    modifier = Modifier
                        .width(120.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(MaterialTheme.colorScheme.surfaceContainerHigh)
                        .border(
                            width = if (selected) 2.dp else 1.dp,
                            color = if (selected) MaterialTheme.colorScheme.primary else Color.Transparent,
                            shape = RoundedCornerShape(10.dp)
                        )
                        .clickable {
                            if (activeAudio != null) {
                                onUpdateAudio { it.copy(voiceEffectId = preset.id) }
                            } else {
                                onUpdateClipVoice(preset.id)
                            }
                        }
                        .padding(8.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.RecordVoiceOver, contentDescription = null, modifier = Modifier.size(14.dp), tint = MaterialTheme.colorScheme.primary)
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(preset.name, style = MaterialTheme.typography.labelMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                    Text(preset.description, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            }
        }

        if (activeClip != null) {
            LabeledSlider("Clip Original Audio Gain", "${(activeClip.volume * 100).toInt()}%", activeClip.volume, 0f..1.5f) {
                onUpdateClipVolume(it)
            }
        }

        // Selected Audio Track Pro Mixer Controls
        if (activeAudio != null) {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerHigh),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("${activeAudio.trackLane}: ${activeAudio.title}", style = MaterialTheme.typography.titleMedium)
                        IconButton(onClick = onDeleteAudio, modifier = Modifier.size(28.dp)) {
                            Icon(Icons.Default.Delete, contentDescription = "Delete audio", tint = MaterialTheme.colorScheme.tertiary, modifier = Modifier.size(16.dp))
                        }
                    }
                    LabeledSlider("Track Fader", "${(activeAudio.volume * 100).toInt()}%", activeAudio.volume, 0f..1.5f) { v ->
                        onUpdateAudio { it.copy(volume = v) }
                    }
                    LabeledSlider("Stereo Pan (L/R)", String.format(Locale.US, "%.2f", activeAudio.pan), activeAudio.pan, -1f..1f) { p ->
                        onUpdateAudio { it.copy(pan = p) }
                    }
                    LabeledSlider("Fade In", "${activeAudio.fadeInMs}ms", activeAudio.fadeInMs.toFloat(), 0f..3000f) { f ->
                        onUpdateAudio { it.copy(fadeInMs = f.toLong()) }
                    }
                    LabeledSlider("Fade Out", "${activeAudio.fadeOutMs}ms", activeAudio.fadeOutMs.toFloat(), 0f..3000f) { f ->
                        onUpdateAudio { it.copy(fadeOutMs = f.toLong()) }
                    }
                    LabeledSlider("Bass Boost EQ", "${(activeAudio.bassBoost * 100).toInt()}%", activeAudio.bassBoost, 0f..1f) { b ->
                        onUpdateAudio { it.copy(bassBoost = b) }
                    }
                    LabeledSlider("Treble Clarity EQ", "${(activeAudio.trebleBoost * 100).toInt()}%", activeAudio.trebleBoost, 0f..1f) { t ->
                        onUpdateAudio { it.copy(trebleBoost = t) }
                    }
                    Row(
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Vocal Denoise", style = MaterialTheme.typography.bodyMedium)
                        Switch(checked = activeAudio.denoiseEnabled, onCheckedChange = { d -> onUpdateAudio { it.copy(denoiseEnabled = d) } })
                    }
                    Row(
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Auto Speech Ducking", style = MaterialTheme.typography.bodyMedium)
                        Switch(checked = activeAudio.duckingEnabled, onCheckedChange = { d -> onUpdateAudio { it.copy(duckingEnabled = d) } })
                    }
                }
            }
        }
    }
}

@Composable
private fun StereoVuBar(level: Float) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(8.dp)
            .clip(RoundedCornerShape(4.dp))
            .background(Color(0xFF090B10))
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth(level.coerceIn(0.02f, 1f))
                .fillMaxHeight()
                .background(
                    Brush.horizontalGradient(
                        listOf(Color(0xFF10B981), Color(0xFFF59E0B), Color(0xFFFF5252))
                    )
                )
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExportSheet(
    settings: ExportSettings,
    exportState: ExportUiState,
    estimatedSeconds: Long,
    onUpdateSettings: ((ExportSettings) -> ExportSettings) -> Unit,
    onStartExport: () -> Unit,
    onCancelExport: () -> Unit,
    onSaveToGallery: (File) -> Unit,
    onShareFile: (File) -> Unit,
    onDismiss: () -> Unit
) {
    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 8.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("4K Pro Video Export", style = MaterialTheme.typography.headlineMedium)
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Default.Close, contentDescription = "Close export")
                }
            }

            when (exportState) {
                ExportUiState.Idle -> {
                    Text("Resolution", style = MaterialTheme.typography.labelMedium)
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        ExportResolution.entries.forEach { res ->
                            FilterChip(
                                selected = settings.resolution == res,
                                onClick = {
                                    onUpdateSettings { it.copy(resolution = res, bitrateMbps = res.defaultBitrateMbps) }
                                },
                                label = { Text(res.label) },
                                modifier = Modifier.testTag("export_res_${res.name.lowercase()}")
                            )
                        }
                    }

                    Text("Frame Rate & Codec", style = MaterialTheme.typography.labelMedium)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(24, 30, 60).forEach { fps ->
                            FilterChip(
                                selected = settings.fps == fps,
                                onClick = { onUpdateSettings { it.copy(fps = fps) } },
                                label = { Text("${fps}fps") }
                            )
                        }
                        ExportCodec.entries.forEach { codec ->
                            FilterChip(
                                selected = settings.codec == codec,
                                onClick = { onUpdateSettings { it.copy(codec = codec) } },
                                label = { Text(codec.name) }
                            )
                        }
                    }

                    LabeledSlider(
                        label = "Target Bitrate",
                        valueText = "${settings.bitrateMbps} Mbps",
                        value = settings.bitrateMbps.toFloat(),
                        range = 6f..60f,
                        onValueChange = { mb -> onUpdateSettings { it.copy(bitrateMbps = mb.toInt()) } }
                    )

                    val estMb = ((settings.bitrateMbps * estimatedSeconds.coerceAtLeast(1L)) / 8f).toInt().coerceAtLeast(1)
                    Text(
                        text = "Estimated size: ~${estMb} MB • Media3 Hardware Transformer",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Button(
                        onClick = onStartExport,
                        modifier = Modifier.fillMaxWidth().height(50.dp).testTag("start_4k_export_button")
                    ) {
                        Text("Render ${settings.resolution.label} Video")
                    }
                }

                is ExportUiState.Exporting -> {
                    Text(exportState.stageLabel, style = MaterialTheme.typography.titleMedium)
                    LinearProgressIndicator(
                        progress = { exportState.progressPercent / 100f },
                        modifier = Modifier.fillMaxWidth().height(10.dp).clip(RoundedCornerShape(5.dp))
                    )
                    Text("${exportState.progressPercent}% Complete", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                    OutlinedButton(onClick = onCancelExport, modifier = Modifier.fillMaxWidth()) {
                        Text("Cancel Export")
                    }
                }

                is ExportUiState.Completed -> {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.CheckCircle, contentDescription = null, tint = Color(0xFF10B981), modifier = Modifier.size(28.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Text("Export Complete!", style = MaterialTheme.typography.titleLarge)
                            Text(
                                "${exportState.resolutionLabel} • ${(exportState.fileSizeBytes / (1024f * 1024f)).let { String.format(Locale.US, "%.2f MB", it) }}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                        Button(
                            onClick = { onSaveToGallery(exportState.outputFile) },
                            modifier = Modifier.weight(1f).testTag("save_gallery_button")
                        ) {
                            Icon(Icons.Default.SaveAlt, contentDescription = null, modifier = Modifier.size(18.dp))
                            Text("Save to Gallery", modifier = Modifier.padding(start = 6.dp))
                        }
                        FilledTonalButton(
                            onClick = { onShareFile(exportState.outputFile) },
                            modifier = Modifier.weight(1f).testTag("share_export_button")
                        ) {
                            Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                            Text("Share MP4", modifier = Modifier.padding(start = 6.dp))
                        }
                    }
                }

                is ExportUiState.Failed -> {
                    Text("Export Issue: ${exportState.message}", style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.tertiary)
                    Button(onClick = onStartExport, modifier = Modifier.fillMaxWidth()) {
                        Text("Retry Export")
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AllFeaturesSheet(
    onSelectToolTab: (EditorTab, String) -> Unit,
    onDismiss: () -> Unit
) {
    var query by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf("All") }
    val all = FeatureCatalog.allFeatures
    val categories = remember(all) { listOf("All") + all.map { it.category }.distinct() }
    val filtered = remember(query, selectedCategory) {
        val byCat = if (selectedCategory == "All") all else all.filter { it.category == selectedCategory }
        if (query.isBlank()) byCat
        else byCat.filter {
            it.name.contains(query, ignoreCase = true) ||
                it.category.contains(query, ignoreCase = true) ||
                it.description.contains(query, ignoreCase = true)
        }
    }

    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .height(580.dp)
                .padding(horizontal = 16.dp)
        ) {
            Row(
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column {
                    Text("Pro Toolbox Directory", style = MaterialTheme.typography.titleLarge)
                    Text(
                        "${filtered.size} of ${all.size} built-in creator tools & presets",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Default.Close, contentDescription = "Close toolbox")
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                placeholder = { Text("Search 2000+ tools (e.g. Chroma, 4K, Karaoke, Keyframe)") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(8.dp))
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                items(categories, key = { it }) { cat ->
                    FilterChip(
                        selected = selectedCategory == cat,
                        onClick = { selectedCategory = cat },
                        label = { Text(cat) }
                    )
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.weight(1f)
            ) {
                items(filtered, key = { it.id }) { item ->
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerHigh),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                onSelectToolTab(item.targetTab, item.name)
                                onDismiss()
                            }
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(12.dp).fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(item.name, style = MaterialTheme.typography.titleMedium)
                                Text(item.description, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = item.category,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }
    }
}
