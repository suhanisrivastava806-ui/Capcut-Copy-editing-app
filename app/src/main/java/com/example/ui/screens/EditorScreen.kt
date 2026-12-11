package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Redo
import androidx.compose.material.icons.automirrored.filled.Undo
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material.icons.filled.AspectRatio
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.ColorLens
import androidx.compose.material.icons.filled.ContentCut
import androidx.compose.material.icons.filled.Diamond
import androidx.compose.material.icons.filled.FilterCenterFocus
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SkipPrevious
import androidx.compose.material.icons.filled.Subtitles
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.ZoomIn
import androidx.compose.material.icons.filled.ZoomOut
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.data.AspectRatioPreset
import com.example.data.EditorTab
import com.example.data.KeyframeEasing
import com.example.data.KeyframeProperty
import com.example.ui.StudioViewModel
import com.example.ui.components.MultiTrackTimeline
import com.example.ui.components.VideoPreviewCanvas
import com.example.ui.editor.AllFeaturesSheet
import com.example.ui.editor.AudioMixerPanel
import com.example.ui.editor.ColorAndTransitionsPanel
import com.example.ui.editor.ExportSheet
import com.example.ui.editor.KeyframePanel
import com.example.ui.editor.PipMaskChromaPanel
import com.example.ui.editor.SubtitlesPanel
import com.example.ui.editor.TransformPanel
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditorScreen(
    viewModel: StudioViewModel,
    onNavigateBack: () -> Unit
) {
    val context = LocalContext.current
    val project by viewModel.project.collectAsStateWithLifecycle()
    val playheadMs by viewModel.playheadMs.collectAsStateWithLifecycle()
    val isPlaying by viewModel.isPlaying.collectAsStateWithLifecycle()
    val timelineZoom by viewModel.timelineZoom.collectAsStateWithLifecycle()
    val activeTab by viewModel.activeTab.collectAsStateWithLifecycle()
    val selectedClipId by viewModel.selectedClipId.collectAsStateWithLifecycle()
    val selectedPipId by viewModel.selectedPipId.collectAsStateWithLifecycle()
    val selectedAudioId by viewModel.selectedAudioId.collectAsStateWithLifecycle()
    val selectedSubtitleId by viewModel.selectedSubtitleId.collectAsStateWithLifecycle()
    val canUndo by viewModel.canUndo.collectAsStateWithLifecycle()
    val canRedo by viewModel.canRedo.collectAsStateWithLifecycle()
    val copiedKeyframes by viewModel.copiedKeyframes.collectAsStateWithLifecycle()
    val aiState by viewModel.aiState.collectAsStateWithLifecycle()
    val exportState by viewModel.exportState.collectAsStateWithLifecycle()
    val isRecordingVoice by viewModel.isRecordingVoice.collectAsStateWithLifecycle()
    val micAmplitude by viewModel.micAmplitude.collectAsStateWithLifecycle()
    val toastMsg by viewModel.toastMessage.collectAsStateWithLifecycle()

    var showExportSheet by remember { mutableStateOf(false) }
    var showAllFeatures by remember { mutableStateOf(false) }
    var showAspectMenu by remember { mutableStateOf(false) }
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(toastMsg) {
        toastMsg?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.clearToast()
        }
    }

    BackHandler {
        viewModel.setPlayingExternal(false)
        onNavigateBack()
    }

    val mainMediaPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            val isImg = context.contentResolver.getType(uri).orEmpty().startsWith("image/")
            viewModel.addMainClipFromUri(uri, isImg)
        }
    }

    val pipMediaPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            val isImg = context.contentResolver.getType(uri).orEmpty().startsWith("image/")
            viewModel.addPipFromUri(uri, isImg)
        }
    }

    val audioFilePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            viewModel.addAudioFromUri(uri, lane = "Music")
        }
    }

    val activeClip = project.mainClips.firstOrNull { it.id == selectedClipId } ?: project.mainClips.firstOrNull()
    val activePip = project.pipClips.firstOrNull { it.id == selectedPipId } ?: project.pipClips.firstOrNull()
    val activeAudio = project.audioClips.firstOrNull { it.id == selectedAudioId } ?: project.audioClips.firstOrNull()

    Scaffold(
        contentWindowInsets = WindowInsets.safeDrawing,
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        containerColor = MaterialTheme.colorScheme.background
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // 1. Top Studio Toolbar
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.surface)
                    .padding(horizontal = 4.dp, vertical = 4.dp)
            ) {
                IconButton(
                    onClick = {
                        viewModel.setPlayingExternal(false)
                        onNavigateBack()
                    },
                    modifier = Modifier.size(40.dp).testTag("editor_back_button")
                ) {
                    Icon(
                        Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back to projects",
                        modifier = Modifier.size(20.dp)
                    )
                }

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .padding(horizontal = 4.dp)
                ) {
                    Text(
                        text = project.title,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        softWrap = false,
                        overflow = TextOverflow.Ellipsis
                    )
                    Box {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .clickable { showAspectMenu = true }
                                .padding(vertical = 2.dp, horizontal = 2.dp)
                                .testTag("aspect_ratio_button")
                        ) {
                            Icon(
                                Icons.Default.AspectRatio,
                                contentDescription = "Canvas aspect ratio",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(12.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "${project.aspectRatio.label} • ${project.exportSettings.resolution.label}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary,
                                maxLines = 1,
                                softWrap = false,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        DropdownMenu(expanded = showAspectMenu, onDismissRequest = { showAspectMenu = false }) {
                            AspectRatioPreset.entries.forEach { ratio ->
                                DropdownMenuItem(
                                    text = { Text(ratio.label) },
                                    onClick = {
                                        viewModel.setAspectRatio(ratio)
                                        showAspectMenu = false
                                    }
                                )
                            }
                        }
                    }
                }

                IconButton(
                    onClick = { viewModel.undo() },
                    enabled = canUndo,
                    modifier = Modifier.size(36.dp).testTag("undo_button")
                ) {
                    Icon(Icons.AutoMirrored.Filled.Undo, contentDescription = "Undo", modifier = Modifier.size(18.dp))
                }
                IconButton(
                    onClick = { viewModel.redo() },
                    enabled = canRedo,
                    modifier = Modifier.size(36.dp).testTag("redo_button")
                ) {
                    Icon(Icons.AutoMirrored.Filled.Redo, contentDescription = "Redo", modifier = Modifier.size(18.dp))
                }
                IconButton(
                    onClick = { showAllFeatures = true },
                    modifier = Modifier.size(36.dp).testTag("editor_all_tools_button")
                ) {
                    Icon(Icons.Default.Apps, contentDescription = "2000+ Features Directory", modifier = Modifier.size(18.dp))
                }
                Spacer(modifier = Modifier.width(2.dp))
                Button(
                    onClick = {
                        viewModel.resetExportState()
                        showExportSheet = true
                    },
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp),
                    modifier = Modifier
                        .height(34.dp)
                        .padding(end = 4.dp)
                        .testTag("editor_export_button")
                ) {
                    Text(
                        stringResource(R.string.export_video),
                        style = MaterialTheme.typography.labelMedium,
                        maxLines = 1,
                        softWrap = false
                    )
                }
            }

            // 2. Live Interactive Preview Stage
            VideoPreviewCanvas(
                project = project,
                playheadMs = playheadMs,
                isPlaying = isPlaying,
                selectedPipId = selectedPipId,
                onSelectPip = { viewModel.selectPip(it) },
                onMovePip = { pipId, dx, dy ->
                    viewModel.selectPip(pipId)
                    viewModel.updateActivePip {
                        it.copy(
                            offsetX = (it.offsetX + dx).coerceIn(-0.9f, 0.9f),
                            offsetY = (it.offsetY + dy).coerceIn(-0.9f, 0.9f)
                        )
                    }
                },
                onImportClick = {
                    mainMediaPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageAndVideo))
                },
                modifier = Modifier.weight(0.34f)
            )

            // 3. Precision Transport Bar
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.surface)
                    .padding(horizontal = 10.dp, vertical = 2.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "${formatTimecode(playheadMs)} / ${formatTimecode(project.totalDurationMs)}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = { viewModel.stepFrame(-1) }, modifier = Modifier.size(36.dp)) {
                        Icon(Icons.Default.SkipPrevious, contentDescription = "Previous frame", modifier = Modifier.size(18.dp))
                    }
                    IconButton(
                        onClick = { viewModel.togglePlayback() },
                        modifier = Modifier.size(40.dp).testTag("play_pause_button")
                    ) {
                        Icon(
                            imageVector = if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                            contentDescription = if (isPlaying) "Pause" else "Play",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(26.dp)
                        )
                    }
                    IconButton(onClick = { viewModel.stepFrame(1) }, modifier = Modifier.size(36.dp)) {
                        Icon(Icons.Default.SkipNext, contentDescription = "Next frame", modifier = Modifier.size(18.dp))
                    }
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = { viewModel.splitClipAtPlayhead() }, modifier = Modifier.size(34.dp)) {
                        Icon(Icons.Default.ContentCut, contentDescription = "Split clip", modifier = Modifier.size(17.dp))
                    }
                    IconButton(
                        onClick = {
                            viewModel.addOrUpdateKeyframe(KeyframeProperty.SCALE, activeClip?.scale ?: 1f, KeyframeEasing.EASE_IN_OUT)
                        },
                        modifier = Modifier.size(34.dp)
                    ) {
                        Icon(Icons.Default.Diamond, contentDescription = "Quick pin keyframe", tint = Color(0xFFFFD600), modifier = Modifier.size(17.dp))
                    }
                    IconButton(onClick = { viewModel.setTimelineZoom(timelineZoom - 0.25f) }, modifier = Modifier.size(32.dp)) {
                        Icon(Icons.Default.ZoomOut, contentDescription = "Zoom out timeline", modifier = Modifier.size(16.dp))
                    }
                    IconButton(onClick = { viewModel.setTimelineZoom(timelineZoom + 0.25f) }, modifier = Modifier.size(32.dp)) {
                        Icon(Icons.Default.ZoomIn, contentDescription = "Zoom in timeline", modifier = Modifier.size(16.dp))
                    }
                }
            }

            // 4. Multi-Track Timeline
            MultiTrackTimeline(
                project = project,
                playheadMs = playheadMs,
                timelineZoom = timelineZoom,
                selectedClipId = selectedClipId,
                selectedPipId = selectedPipId,
                selectedAudioId = selectedAudioId,
                selectedSubtitleId = selectedSubtitleId,
                onSeek = { viewModel.seekTo(it) },
                onSelectClip = { viewModel.selectClip(it) },
                onSelectPip = {
                    viewModel.selectPip(it)
                    viewModel.selectTab(EditorTab.PIP_MASK)
                },
                onSelectAudio = {
                    viewModel.selectAudio(it)
                    viewModel.selectTab(EditorTab.AUDIO)
                },
                onSelectSubtitle = {
                    viewModel.selectSubtitle(it)
                    viewModel.selectTab(EditorTab.SUBTITLES)
                },
                onAddClipClick = {
                    mainMediaPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageAndVideo))
                },
                onToggleVideoMute = { viewModel.toggleTrackState(videoMuted = !project.trackState.videoMuted) },
                onToggleVideoLock = { viewModel.toggleTrackState(videoLocked = !project.trackState.videoLocked) },
                onTogglePipHide = { viewModel.toggleTrackState(pipHidden = !project.trackState.pipHidden) },
                onToggleAudioMute = { viewModel.toggleTrackState(audioMuted = !project.trackState.audioMuted) },
                onToggleSubtitleHide = { viewModel.toggleTrackState(subtitleHidden = !project.trackState.subtitleHidden) },
                onToggleFxHide = { viewModel.toggleTrackState(fxHidden = !project.trackState.fxHidden) }
            )

            // 5. Contextual Pro Inspector Panel
            Box(
                modifier = Modifier
                    .weight(0.39f)
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.surfaceContainerLow)
            ) {
                when (activeTab) {
                    EditorTab.TRANSFORM -> TransformPanel(
                        clip = activeClip,
                        onSplit = { viewModel.splitClipAtPlayhead() },
                        onDuplicate = { viewModel.duplicateSelectedClip() },
                        onFreeze = { viewModel.freezeFrameSelectedClip() },
                        onExtractAudio = { viewModel.extractAudioFromSelectedClip() },
                        onDelete = { viewModel.deleteSelectedClip() },
                        onUpdateClip = { viewModel.updateActiveClip(it) }
                    )
                    EditorTab.PIP_MASK, EditorTab.CHROMA -> PipMaskChromaPanel(
                        isChromaMode = activeTab == EditorTab.CHROMA,
                        clip = activeClip,
                        pip = activePip,
                        onAddPipMedia = {
                            pipMediaPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageAndVideo))
                        },
                        onDeletePip = { viewModel.deleteSelectedPip() },
                        onUpdatePip = { viewModel.updateActivePip(it) },
                        onUpdateClipMask = { viewModel.updateClipMask(it) },
                        onUpdateClipChroma = { viewModel.updateClipChroma(it) }
                    )
                    EditorTab.KEYFRAME -> KeyframePanel(
                        clip = activeClip,
                        copiedCount = copiedKeyframes.size,
                        onAddKeyframe = { prop, value, easing -> viewModel.addOrUpdateKeyframe(prop, value, easing) },
                        onRemoveKeyframe = { viewModel.removeKeyframe(it) },
                        onCopyKeyframes = { viewModel.copyKeyframesFromClip() },
                        onPasteKeyframes = { viewModel.pasteKeyframesToClip() },
                        onClearKeyframes = { viewModel.clearClipKeyframes() }
                    )
                    EditorTab.SUBTITLES -> SubtitlesPanel(
                        cues = project.subtitles,
                        selectedCueId = selectedSubtitleId,
                        activeStyleId = project.activeSubtitleStyleId,
                        aiState = aiState,
                        onGenerateAiSubtitles = { lang, notes -> viewModel.runAiAutoSubtitles(lang, notes) },
                        onTranslateSubtitles = { lang -> viewModel.runAiTranslateSubtitles(lang) },
                        onAddManualCue = { txt -> viewModel.addManualSubtitle(txt) },
                        onSelectCue = { viewModel.selectSubtitle(it) },
                        onUpdateCue = { id, upd -> viewModel.updateSubtitleCue(id, upd) },
                        onDeleteCue = { viewModel.deleteSubtitleCue(it) },
                        onApplyStyleToAll = { styleId -> viewModel.applySubtitleStyleToAll(styleId) },
                        onDismissAiBanner = { viewModel.clearAiState() }
                    )
                    EditorTab.COLOR, EditorTab.TRANSITIONS -> ColorAndTransitionsPanel(
                        isTransitionsMode = activeTab == EditorTab.TRANSITIONS,
                        clip = activeClip,
                        globalFxId = project.globalVideoFxId,
                        aiState = aiState,
                        onRunAiColorGrade = { mood -> viewModel.runAiColorGrading(mood) },
                        onApplyColorPreset = { preset -> viewModel.applyColorPreset(preset) },
                        onUpdateColorGrade = { viewModel.updateColorGrade(it) },
                        onUpdateClip = { viewModel.updateActiveClip(it) },
                        onSetGlobalFx = { viewModel.setGlobalVideoFx(it) },
                        onDismissAiBanner = { viewModel.clearAiState() }
                    )
                    EditorTab.AUDIO -> AudioMixerPanel(
                        project = project,
                        activeClip = activeClip,
                        activeAudio = activeAudio,
                        isPlaying = isPlaying,
                        isRecordingVoice = isRecordingVoice,
                        micAmplitude = micAmplitude,
                        onAddAudioFile = { audioFilePicker.launch(arrayOf("audio/*")) },
                        onToggleVoiceRecord = { viewModel.toggleVoiceoverRecording() },
                        onPermissionDenied = { viewModel.showToast(context.getString(R.string.voice_perm_rationale)) },
                        onSetMasterVolume = { viewModel.setMasterVolume(it) },
                        onUpdateClipVoice = { voiceId -> viewModel.updateActiveClip { it.copy(voiceEffectId = voiceId) } },
                        onUpdateClipVolume = { vol -> viewModel.updateActiveClip { it.copy(volume = vol) } },
                        onUpdateAudio = { viewModel.updateActiveAudio(it) },
                        onDeleteAudio = { viewModel.deleteSelectedAudio() }
                    )
                }
            }

            // 6. Bottom Tool Dock
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.surface)
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 8.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                EditorTab.entries.forEach { tab ->
                    val selected = activeTab == tab
                    val icon = tabIcon(tab)
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (selected) MaterialTheme.colorScheme.primaryContainer else Color.Transparent)
                            .clickable { viewModel.selectTab(tab) }
                            .padding(horizontal = 12.dp, vertical = 6.dp)
                            .testTag("dock_tab_${tab.name.lowercase()}")
                    ) {
                        Icon(
                            imageVector = icon,
                            contentDescription = tab.label,
                            tint = if (selected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = tab.label,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                            color = if (selected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }

    if (showExportSheet) {
        ExportSheet(
            settings = project.exportSettings,
            exportState = exportState,
            estimatedSeconds = (project.totalDurationMs / 1000L).coerceAtLeast(1L),
            onUpdateSettings = { viewModel.updateExportSettings(it) },
            onStartExport = { viewModel.startExport() },
            onCancelExport = { viewModel.cancelExport() },
            onSaveToGallery = { file -> viewModel.saveExportToGallery(file) },
            onShareFile = { file ->
                val intent = viewModel.createShareIntent(file)
                context.startActivity(android.content.Intent.createChooser(intent, "Share Exported Video"))
            },
            onDismiss = { showExportSheet = false }
        )
    }

    if (showAllFeatures) {
        AllFeaturesSheet(
            onSelectToolTab = { tab, featureName ->
                viewModel.selectTab(tab)
                viewModel.showToast("Opened $featureName")
            },
            onDismiss = { showAllFeatures = false }
        )
    }
}

private fun tabIcon(tab: EditorTab): ImageVector = when (tab) {
    EditorTab.TRANSFORM -> Icons.Default.Tune
    EditorTab.PIP_MASK -> Icons.Default.Layers
    EditorTab.KEYFRAME -> Icons.Default.Diamond
    EditorTab.CHROMA -> Icons.Default.FilterCenterFocus
    EditorTab.SUBTITLES -> Icons.Default.Subtitles
    EditorTab.COLOR -> Icons.Default.ColorLens
    EditorTab.TRANSITIONS -> Icons.Default.AutoAwesome
    EditorTab.AUDIO -> Icons.Default.GraphicEq
}

private fun formatTimecode(ms: Long): String {
    val safe = ms.coerceAtLeast(0L)
    val totalSec = safe / 1000L
    val mins = totalSec / 60L
    val secs = totalSec % 60L
    val frames = ((safe % 1000L) / 33L).coerceIn(0L, 29L)
    return String.format(Locale.US, "%02d:%02d:%02d", mins, secs, frames)
}
