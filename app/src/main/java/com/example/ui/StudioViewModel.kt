package com.example.ui

import android.app.Application
import android.content.Intent
import android.net.Uri
import android.util.Log
import androidx.core.content.FileProvider
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.ai.FirebaseAiStudioService
import com.example.data.AppDatabase
import com.example.data.AspectRatioPreset
import com.example.data.AudioTrackClip
import com.example.data.BlendModeOption
import com.example.data.ChromaKeyConfig
import com.example.data.ColorGradeSettings
import com.example.data.ColorPreset
import com.example.data.EditorTab
import com.example.data.ExportCodec
import com.example.data.ExportResolution
import com.example.data.ExportSettings
import com.example.data.Keyframe
import com.example.data.KeyframeEasing
import com.example.data.KeyframeProperty
import com.example.data.MaskConfig
import com.example.data.PipOverlayClip
import com.example.data.ProjectRepository
import com.example.data.StudioPreferences
import com.example.data.StudioSettings
import com.example.data.SubtitleCue
import com.example.data.VideoClip
import com.example.data.VideoProject
import com.example.media.ExportUiState
import com.example.media.ThumbnailExtractor
import com.example.media.VideoExportEngine
import com.example.media.VoiceAudioEngine
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.io.File
import java.util.UUID

sealed interface AiTaskState {
    data object Idle : AiTaskState
    data class Loading(val label: String) : AiTaskState
    data class Success(val message: String) : AiTaskState
    data class Error(val message: String) : AiTaskState
}

class StudioViewModel(application: Application) : AndroidViewModel(application) {

    private val appContext = application.applicationContext
    private val repository = ProjectRepository(AppDatabase.getInstance(appContext).projectDao())
    private val prefs = StudioPreferences(appContext)
    private val aiService = FirebaseAiStudioService(appContext)
    private val exportEngine = VideoExportEngine(appContext)
    private val voiceEngine = VoiceAudioEngine(appContext)

    val savedProjects: StateFlow<List<VideoProject>> = repository.projects
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val studioSettings: StateFlow<StudioSettings> = prefs.settings
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), StudioSettings())

    private val _project = MutableStateFlow(VideoProject())
    val project: StateFlow<VideoProject> = _project.asStateFlow()

    private val undoStack = ArrayDeque<VideoProject>()
    private val redoStack = ArrayDeque<VideoProject>()

    private val _canUndo = MutableStateFlow(false)
    val canUndo: StateFlow<Boolean> = _canUndo.asStateFlow()

    private val _canRedo = MutableStateFlow(false)
    val canRedo: StateFlow<Boolean> = _canRedo.asStateFlow()

    private val _playheadMs = MutableStateFlow(0L)
    val playheadMs: StateFlow<Long> = _playheadMs.asStateFlow()

    private val _isPlaying = MutableStateFlow(false)
    val isPlaying: StateFlow<Boolean> = _isPlaying.asStateFlow()

    private val _timelineZoom = MutableStateFlow(1f)
    val timelineZoom: StateFlow<Float> = _timelineZoom.asStateFlow()

    private val _activeTab = MutableStateFlow(EditorTab.TRANSFORM)
    val activeTab: StateFlow<EditorTab> = _activeTab.asStateFlow()

    private val _selectedClipId = MutableStateFlow<String?>(null)
    val selectedClipId: StateFlow<String?> = _selectedClipId.asStateFlow()

    private val _selectedPipId = MutableStateFlow<String?>(null)
    val selectedPipId: StateFlow<String?> = _selectedPipId.asStateFlow()

    private val _selectedAudioId = MutableStateFlow<String?>(null)
    val selectedAudioId: StateFlow<String?> = _selectedAudioId.asStateFlow()

    private val _selectedSubtitleId = MutableStateFlow<String?>(null)
    val selectedSubtitleId: StateFlow<String?> = _selectedSubtitleId.asStateFlow()

    private val _copiedKeyframes = MutableStateFlow<List<Keyframe>>(emptyList())
    val copiedKeyframes: StateFlow<List<Keyframe>> = _copiedKeyframes.asStateFlow()

    private val _aiState = MutableStateFlow<AiTaskState>(AiTaskState.Idle)
    val aiState: StateFlow<AiTaskState> = _aiState.asStateFlow()

    private val _exportState = MutableStateFlow<ExportUiState>(ExportUiState.Idle)
    val exportState: StateFlow<ExportUiState> = _exportState.asStateFlow()

    private val _isRecordingVoice = MutableStateFlow(false)
    val isRecordingVoice: StateFlow<Boolean> = _isRecordingVoice.asStateFlow()

    private val _micAmplitude = MutableStateFlow(0f)
    val micAmplitude: StateFlow<Float> = _micAmplitude.asStateFlow()

    private val _toastMessage = MutableStateFlow<String?>(null)
    val toastMessage: StateFlow<String?> = _toastMessage.asStateFlow()

    private var playbackLoopJob: Job? = null
    private var voiceRecordJob: Job? = null

    fun clearToast() {
        _toastMessage.value = null
    }

    fun showToast(msg: String) {
        _toastMessage.value = msg
    }

    fun clearAiState() {
        _aiState.value = AiTaskState.Idle
    }

    fun setDynamicColor(enabled: Boolean) {
        viewModelScope.launch { prefs.setDynamicColor(enabled) }
    }

    fun setDarkTheme(enabled: Boolean) {
        viewModelScope.launch { prefs.setDarkTheme(enabled) }
    }

    fun setDefaultResolution(res: ExportResolution) {
        viewModelScope.launch { prefs.setDefaultResolution(res) }
    }

    fun setSnapToGrid(enabled: Boolean) {
        viewModelScope.launch { prefs.setSnapToGrid(enabled) }
    }

    fun createNewProject(title: String = "Studio Edit ${(100..999).random()}"): String {
        val defaultRes = studioSettings.value.defaultResolution
        val fresh = VideoProject(
            title = title,
            exportSettings = ExportSettings(
                resolution = defaultRes,
                fps = 60,
                codec = ExportCodec.H265,
                bitrateMbps = defaultRes.defaultBitrateMbps
            )
        )
        loadProjectObject(fresh)
        viewModelScope.launch { repository.saveProject(fresh) }
        return fresh.id
    }

    fun createProjectWithInitialMedia(uris: List<Uri>, isImageList: List<Boolean>): String {
        val id = createNewProject("Edit ${java.text.SimpleDateFormat("MMM d HH:mm", java.util.Locale.US).format(java.util.Date())}")
        viewModelScope.launch {
            uris.forEachIndexed { idx, uri ->
                val isImg = isImageList.getOrElse(idx) { false }
                addMainClipFromUri(uri, isImg)
            }
        }
        return id
    }

    fun openProject(projectId: String) {
        viewModelScope.launch {
            val loaded = repository.getProject(projectId)
            if (loaded != null) {
                loadProjectObject(loaded)
            }
        }
    }

    fun deleteProject(projectId: String) {
        viewModelScope.launch {
            repository.deleteProject(projectId)
            _toastMessage.value = "Project deleted"
        }
    }

    private fun loadProjectObject(p: VideoProject) {
        undoStack.clear()
        redoStack.clear()
        _canUndo.value = false
        _canRedo.value = false
        _project.value = p
        _playheadMs.value = 0L
        _isPlaying.value = false
        _selectedClipId.value = p.mainClips.firstOrNull()?.id
        _selectedPipId.value = p.pipClips.firstOrNull()?.id
        _selectedAudioId.value = p.audioClips.firstOrNull()?.id
        _selectedSubtitleId.value = p.subtitles.firstOrNull()?.id
    }

    private fun commitEdit(transform: (VideoProject) -> VideoProject) {
        val current = _project.value
        val updated = transform(current)
        if (updated == current) return
        if (undoStack.size >= 30) undoStack.removeFirst()
        undoStack.addLast(current)
        redoStack.clear()
        _canUndo.value = undoStack.isNotEmpty()
        _canRedo.value = false
        _project.value = updated
        viewModelScope.launch { repository.saveProject(updated) }
    }

    fun undo() {
        if (undoStack.isEmpty()) return
        val prev = undoStack.removeLast()
        redoStack.addLast(_project.value)
        _project.value = prev
        _canUndo.value = undoStack.isNotEmpty()
        _canRedo.value = redoStack.isNotEmpty()
        viewModelScope.launch { repository.saveProject(prev) }
    }

    fun redo() {
        if (redoStack.isEmpty()) return
        val next = redoStack.removeLast()
        undoStack.addLast(_project.value)
        _project.value = next
        _canUndo.value = undoStack.isNotEmpty()
        _canRedo.value = redoStack.isNotEmpty()
        viewModelScope.launch { repository.saveProject(next) }
    }

    fun selectTab(tab: EditorTab) {
        _activeTab.value = tab
    }

    fun setTimelineZoom(zoom: Float) {
        _timelineZoom.value = zoom.coerceIn(0.4f, 4f)
    }

    fun seekTo(ms: Long) {
        _playheadMs.value = ms.coerceIn(0L, _project.value.totalDurationMs)
    }

    fun stepFrame(deltaFrames: Int) {
        _isPlaying.value = false
        playbackLoopJob?.cancel()
        val frameMs = (1000L / _project.value.exportSettings.fps.coerceAtLeast(24))
        seekTo(_playheadMs.value + deltaFrames * frameMs)
    }

    fun togglePlayback() {
        if (_isPlaying.value) {
            _isPlaying.value = false
            playbackLoopJob?.cancel()
        } else {
            _isPlaying.value = true
            playbackLoopJob?.cancel()
            playbackLoopJob = viewModelScope.launch {
                val startPlayhead = if (_playheadMs.value >= _project.value.totalDurationMs - 60L) 0L else _playheadMs.value
                _playheadMs.value = startPlayhead
                var lastTick = System.currentTimeMillis()
                while (_isPlaying.value) {
                    delay(33L)
                    val now = System.currentTimeMillis()
                    val dt = (now - lastTick).coerceIn(1L, 120L)
                    lastTick = now
                    val total = _project.value.totalDurationMs
                    val next = _playheadMs.value + dt
                    if (next >= total) {
                        _playheadMs.value = 0L
                        _isPlaying.value = false
                    } else {
                        _playheadMs.value = next
                    }
                }
            }
        }
    }

    fun setPlayingExternal(playing: Boolean) {
        if (playing != _isPlaying.value) {
            togglePlayback()
        }
    }

    fun renameProject(newTitle: String) {
        commitEdit { it.copy(title = newTitle.ifBlank { "Untitled Edit" }) }
    }

    fun setAspectRatio(ratio: AspectRatioPreset) {
        commitEdit { it.copy(aspectRatio = ratio) }
    }

    fun selectClip(id: String) {
        _selectedClipId.value = id
    }

    fun selectPip(id: String) {
        _selectedPipId.value = id
    }

    fun selectAudio(id: String) {
        _selectedAudioId.value = id
    }

    fun selectSubtitle(id: String) {
        _selectedSubtitleId.value = id
    }

    fun addMainClipFromUri(uri: Uri, isImage: Boolean) {
        viewModelScope.launch {
            runCatching {
                appContext.contentResolver.takePersistableUriPermission(
                    uri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            }
            val duration = ThumbnailExtractor.readMediaDurationMs(appContext, uri, isImage)
            val name = uri.lastPathSegment?.substringAfterLast('/')?.take(20) ?: if (isImage) "Photo" else "Clip"
            val newClip = VideoClip(
                uriString = uri.toString(),
                displayName = name,
                isImage = isImage,
                sourceDurationMs = duration,
                trimStartMs = 0L,
                trimEndMs = duration
            )
            commitEdit { proj ->
                proj.copy(mainClips = proj.mainClips + newClip)
            }
            _selectedClipId.value = newClip.id
        }
    }

    fun addPipFromUri(uri: Uri, isImage: Boolean) {
        viewModelScope.launch {
            runCatching {
                appContext.contentResolver.takePersistableUriPermission(
                    uri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            }
            val duration = ThumbnailExtractor.readMediaDurationMs(appContext, uri, isImage).coerceAtMost(12_000L)
            val name = uri.lastPathSegment?.substringAfterLast('/')?.take(16) ?: "PiP Layer"
            val pip = PipOverlayClip(
                uriString = uri.toString(),
                displayName = name,
                isImage = isImage,
                startTimeMs = _playheadMs.value,
                durationMs = duration
            )
            commitEdit { proj -> proj.copy(pipClips = proj.pipClips + pip) }
            _selectedPipId.value = pip.id
            _activeTab.value = EditorTab.PIP_MASK
        }
    }

    fun addAudioFromUri(uri: Uri, lane: String = "Music") {
        viewModelScope.launch {
            runCatching {
                appContext.contentResolver.takePersistableUriPermission(
                    uri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            }
            val duration = ThumbnailExtractor.readMediaDurationMs(appContext, uri, false)
            val name = uri.lastPathSegment?.substringAfterLast('/')?.take(18) ?: "$lane Track"
            val item = AudioTrackClip(
                uriString = uri.toString(),
                title = name,
                trackLane = lane,
                startTimeMs = _playheadMs.value,
                durationMs = duration
            )
            commitEdit { proj -> proj.copy(audioClips = proj.audioClips + item) }
            _selectedAudioId.value = item.id
            _activeTab.value = EditorTab.AUDIO
        }
    }

    fun extractAudioFromSelectedClip() {
        val clip = activeClip() ?: return
        val extracted = AudioTrackClip(
            uriString = clip.uriString,
            title = "${clip.displayName} Audio",
            trackLane = "Extracted",
            startTimeMs = clipStartOffsetMs(clip.id),
            durationMs = clip.effectiveDurationMs,
            volume = clip.volume
        )
        commitEdit { proj ->
            proj.copy(
                audioClips = proj.audioClips + extracted,
                mainClips = proj.mainClips.map { if (it.id == clip.id) it.copy(volume = 0f) else it }
            )
        }
        _selectedAudioId.value = extracted.id
        _toastMessage.value = "Audio extracted to mixer lane"
    }

    fun activeClip(): VideoClip? {
        val clips = _project.value.mainClips
        return clips.firstOrNull { it.id == _selectedClipId.value } ?: clips.firstOrNull()
    }

    fun activePip(): PipOverlayClip? {
        val pips = _project.value.pipClips
        return pips.firstOrNull { it.id == _selectedPipId.value } ?: pips.firstOrNull()
    }

    fun activeAudio(): AudioTrackClip? {
        val list = _project.value.audioClips
        return list.firstOrNull { it.id == _selectedAudioId.value } ?: list.firstOrNull()
    }

    fun activeSubtitle(): SubtitleCue? {
        val list = _project.value.subtitles
        return list.firstOrNull { it.id == _selectedSubtitleId.value } ?: list.firstOrNull()
    }

    fun clipStartOffsetMs(clipId: String): Long {
        var acc = 0L
        for (c in _project.value.mainClips) {
            if (c.id == clipId) return acc
            acc += c.effectiveDurationMs
        }
        return 0L
    }

    fun updateActiveClip(updater: (VideoClip) -> VideoClip) {
        val targetId = activeClip()?.id ?: return
        commitEdit { proj ->
            proj.copy(mainClips = proj.mainClips.map { if (it.id == targetId) updater(it) else it })
        }
    }

    fun updateActivePip(updater: (PipOverlayClip) -> PipOverlayClip) {
        val targetId = activePip()?.id ?: return
        commitEdit { proj ->
            proj.copy(pipClips = proj.pipClips.map { if (it.id == targetId) updater(it) else it })
        }
    }

    fun updateActiveAudio(updater: (AudioTrackClip) -> AudioTrackClip) {
        val targetId = activeAudio()?.id ?: return
        commitEdit { proj ->
            proj.copy(audioClips = proj.audioClips.map { if (it.id == targetId) updater(it) else it })
        }
    }

    fun splitClipAtPlayhead() {
        val clips = _project.value.mainClips
        var cursor = 0L
        for (clip in clips) {
            val end = cursor + clip.effectiveDurationMs
            if (_playheadMs.value in (cursor + 350L) until (end - 350L)) {
                val localElapsed = ((_playheadMs.value - cursor) * clip.speed).toLong()
                val splitSourceMs = (clip.trimStartMs + localElapsed).coerceIn(clip.trimStartMs + 300L, clip.trimEndMs - 300L)
                val left = clip.copy(trimEndMs = splitSourceMs)
                val right = clip.copy(id = UUID.randomUUID().toString(), trimStartMs = splitSourceMs, keyframes = emptyList())
                commitEdit { proj ->
                    val newList = proj.mainClips.flatMap { if (it.id == clip.id) listOf(left, right) else listOf(it) }
                    proj.copy(mainClips = newList)
                }
                _selectedClipId.value = right.id
                _toastMessage.value = "Clip split at playhead"
                return
            }
            cursor = end
        }
        _toastMessage.value = "Move playhead inside a clip to split"
    }

    fun duplicateSelectedClip() {
        val clip = activeClip() ?: return
        val copy = clip.copy(id = UUID.randomUUID().toString(), displayName = "${clip.displayName} Copy")
        commitEdit { proj ->
            val idx = proj.mainClips.indexOfFirst { it.id == clip.id }
            val mutable = proj.mainClips.toMutableList()
            mutable.add(idx + 1, copy)
            proj.copy(mainClips = mutable)
        }
        _selectedClipId.value = copy.id
        _toastMessage.value = "Clip duplicated"
    }

    fun freezeFrameSelectedClip() {
        val clip = activeClip() ?: return
        val freeze = clip.copy(
            id = UUID.randomUUID().toString(),
            displayName = "Freeze Frame",
            isImage = true,
            sourceDurationMs = 3000L,
            trimStartMs = 0L,
            trimEndMs = 3000L,
            speed = 1f,
            keyframes = emptyList()
        )
        commitEdit { proj ->
            val idx = proj.mainClips.indexOfFirst { it.id == clip.id }
            val mutable = proj.mainClips.toMutableList()
            mutable.add(idx + 1, freeze)
            proj.copy(mainClips = mutable)
        }
        _selectedClipId.value = freeze.id
        _toastMessage.value = "3s Freeze frame inserted"
    }

    fun deleteSelectedClip() {
        val clip = activeClip() ?: return
        commitEdit { proj ->
            proj.copy(mainClips = proj.mainClips.filterNot { it.id == clip.id })
        }
        _selectedClipId.value = _project.value.mainClips.firstOrNull()?.id
        _toastMessage.value = "Clip removed"
    }

    fun deleteSelectedPip() {
        val pip = activePip() ?: return
        commitEdit { proj -> proj.copy(pipClips = proj.pipClips.filterNot { it.id == pip.id }) }
        _selectedPipId.value = _project.value.pipClips.firstOrNull()?.id
    }

    fun deleteSelectedAudio() {
        val audio = activeAudio() ?: return
        commitEdit { proj -> proj.copy(audioClips = proj.audioClips.filterNot { it.id == audio.id }) }
        _selectedAudioId.value = _project.value.audioClips.firstOrNull()?.id
    }

    // --- Keyframe Tools (Add, Copy, Paste, Easing) ---
    fun addOrUpdateKeyframe(property: KeyframeProperty, value: Float, easing: KeyframeEasing) {
        val clip = activeClip() ?: return
        val start = clipStartOffsetMs(clip.id)
        val localOffset = (_playheadMs.value - start).coerceIn(0L, clip.effectiveDurationMs)
        val updatedKfs = clip.keyframes
            .filterNot { it.property == property && kotlin.math.abs(it.timeOffsetMs - localOffset) < 120L } +
            Keyframe(timeOffsetMs = localOffset, property = property, value = value, easing = easing)
        updateActiveClip { it.copy(keyframes = updatedKfs.sortedBy { k -> k.timeOffsetMs }) }
        _toastMessage.value = "Keyframe pinned (${property.label})"
    }

    fun removeKeyframe(kfId: String) {
        updateActiveClip { clip -> clip.copy(keyframes = clip.keyframes.filterNot { it.id == kfId }) }
    }

    fun copyKeyframesFromClip() {
        val clip = activeClip() ?: return
        if (clip.keyframes.isEmpty()) {
            _toastMessage.value = "No keyframes on this clip to copy"
            return
        }
        _copiedKeyframes.value = clip.keyframes
        _toastMessage.value = "Copied ${clip.keyframes.size} keyframe(s)"
    }

    fun pasteKeyframesToClip() {
        val copied = _copiedKeyframes.value
        if (copied.isEmpty()) {
            _toastMessage.value = "Copy keyframes from a clip first"
            return
        }
        val clip = activeClip() ?: return
        val pasted = copied.map {
            it.copy(
                id = UUID.randomUUID().toString(),
                timeOffsetMs = it.timeOffsetMs.coerceIn(0L, clip.effectiveDurationMs)
            )
        }
        updateActiveClip { it.copy(keyframes = pasted) }
        _toastMessage.value = "Pasted ${pasted.size} keyframe(s)"
    }

    fun clearClipKeyframes() {
        updateActiveClip { it.copy(keyframes = emptyList()) }
    }

    // --- Mask & Chroma Key ---
    fun updateClipMask(updater: (MaskConfig) -> MaskConfig) {
        updateActiveClip { it.copy(mask = updater(it.mask)) }
    }

    fun updateClipChroma(updater: (ChromaKeyConfig) -> ChromaKeyConfig) {
        updateActiveClip { it.copy(chromaKey = updater(it.chromaKey)) }
    }

    fun updatePipChroma(updater: (ChromaKeyConfig) -> ChromaKeyConfig) {
        updateActivePip { it.copy(chromaKey = updater(it.chromaKey)) }
    }

    // --- Color Grading & AI Colorist ---
    fun applyColorPreset(preset: ColorPreset) {
        updateActiveClip { it.copy(colorGrade = preset.grade) }
    }

    fun updateColorGrade(updater: (ColorGradeSettings) -> ColorGradeSettings) {
        updateActiveClip { it.copy(colorGrade = updater(it.colorGrade)) }
    }

    fun runAiColorGrading(moodPrompt: String) {
        val uri = activeClip()?.uriString
        viewModelScope.launch {
            _aiState.value = AiTaskState.Loading("Analyzing frame & lighting with Gemini AI...")
            try {
                val grade = aiService.analyzeColorGrade(uri, moodPrompt)
                if (activeClip() != null) {
                    updateActiveClip { it.copy(colorGrade = grade) }
                }
                _aiState.value = AiTaskState.Success(grade.aiRationale)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e("StudioViewModel", "AI Color grading failed", e)
                _aiState.value = AiTaskState.Error(e.localizedMessage ?: "AI Color grading failed.")
            }
        }
    }

    // --- Subtitles & AI Auto Captions ---
    fun runAiAutoSubtitles(language: String, spokenNotes: String) {
        val proj = _project.value
        val uri = activeClip()?.uriString
        viewModelScope.launch {
            _aiState.value = AiTaskState.Loading("Generating time-coded $language captions...")
            try {
                val cues = aiService.generateAutoSubtitles(
                    videoUri = uri,
                    totalDurationMs = proj.totalDurationMs,
                    language = language,
                    spokenNotes = spokenNotes,
                    styleId = proj.activeSubtitleStyleId
                )
                commitEdit { current -> current.copy(subtitles = cues) }
                _selectedSubtitleId.value = cues.firstOrNull()?.id
                _aiState.value = AiTaskState.Success("Generated ${cues.size} auto-synced captions.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e("StudioViewModel", "AI Auto Subtitles failed", e)
                _aiState.value = AiTaskState.Error(e.localizedMessage ?: "Auto subtitle generation failed.")
            }
        }
    }

    fun runAiTranslateSubtitles(targetLanguage: String) {
        val currentSubs = _project.value.subtitles
        if (currentSubs.isEmpty()) {
            _toastMessage.value = "Generate or add subtitles first"
            return
        }
        viewModelScope.launch {
            _aiState.value = AiTaskState.Loading("Translating captions to $targetLanguage...")
            try {
                val translated = aiService.translateSubtitles(currentSubs, targetLanguage)
                commitEdit { it.copy(subtitles = translated) }
                _aiState.value = AiTaskState.Success("Translated ${translated.size} captions to $targetLanguage.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e("StudioViewModel", "AI Translate failed", e)
                _aiState.value = AiTaskState.Error(e.localizedMessage ?: "Translation failed.")
            }
        }
    }

    fun addManualSubtitle(text: String) {
        val start = _playheadMs.value
        val end = (start + 2500L).coerceAtMost(_project.value.totalDurationMs.coerceAtLeast(start + 1500L))
        val cue = SubtitleCue(
            text = text.ifBlank { "New Caption" },
            startMs = start,
            endMs = end,
            styleId = _project.value.activeSubtitleStyleId
        )
        commitEdit { proj -> proj.copy(subtitles = (proj.subtitles + cue).sortedBy { it.startMs }) }
        _selectedSubtitleId.value = cue.id
    }

    fun updateSubtitleCue(cueId: String, updater: (SubtitleCue) -> SubtitleCue) {
        commitEdit { proj ->
            proj.copy(subtitles = proj.subtitles.map { if (it.id == cueId) updater(it) else it })
        }
    }

    fun deleteSubtitleCue(cueId: String) {
        commitEdit { proj -> proj.copy(subtitles = proj.subtitles.filterNot { it.id == cueId }) }
        _selectedSubtitleId.value = _project.value.subtitles.firstOrNull()?.id
    }

    fun applySubtitleStyleToAll(styleId: String) {
        commitEdit { proj ->
            proj.copy(
                activeSubtitleStyleId = styleId,
                subtitles = proj.subtitles.map { it.copy(styleId = styleId) }
            )
        }
    }

    // --- Track & Global FX / Audio Mixer ---
    fun toggleTrackState(
        videoLocked: Boolean? = null,
        videoMuted: Boolean? = null,
        pipLocked: Boolean? = null,
        pipHidden: Boolean? = null,
        audioLocked: Boolean? = null,
        audioMuted: Boolean? = null,
        subtitleLocked: Boolean? = null,
        subtitleHidden: Boolean? = null,
        fxLocked: Boolean? = null,
        fxHidden: Boolean? = null
    ) {
        commitEdit { proj ->
            val ts = proj.trackState
            proj.copy(
                trackState = ts.copy(
                    videoLocked = videoLocked ?: ts.videoLocked,
                    videoMuted = videoMuted ?: ts.videoMuted,
                    pipLocked = pipLocked ?: ts.pipLocked,
                    pipHidden = pipHidden ?: ts.pipHidden,
                    audioLocked = audioLocked ?: ts.audioLocked,
                    audioMuted = audioMuted ?: ts.audioMuted,
                    subtitleLocked = subtitleLocked ?: ts.subtitleLocked,
                    subtitleHidden = subtitleHidden ?: ts.subtitleHidden,
                    fxLocked = fxLocked ?: ts.fxLocked,
                    fxHidden = fxHidden ?: ts.fxHidden
                )
            )
        }
    }

    fun setMasterVolume(vol: Float) {
        commitEdit { it.copy(masterVolume = vol.coerceIn(0f, 1.5f)) }
    }

    fun setGlobalVideoFx(fxId: String) {
        commitEdit { it.copy(globalVideoFxId = fxId) }
    }

    fun toggleVoiceoverRecording() {
        if (_isRecordingVoice.value) {
            _isRecordingVoice.value = false
            return
        }
        val startAt = _playheadMs.value
        _isRecordingVoice.value = true
        voiceRecordJob = viewModelScope.launch {
            val wavFile = voiceEngine.recordVoiceoverWav(
                onAmplitude = { amp -> _micAmplitude.value = amp },
                shouldContinue = { _isRecordingVoice.value }
            )
            _isRecordingVoice.value = false
            _micAmplitude.value = 0f
            if (wavFile != null) {
                val uri = Uri.fromFile(wavFile)
                val dur = ThumbnailExtractor.readMediaDurationMs(appContext, uri, false)
                val vo = AudioTrackClip(
                    uriString = uri.toString(),
                    title = "Voiceover ${(_project.value.audioClips.size + 1)}",
                    trackLane = "Voiceover",
                    startTimeMs = startAt,
                    durationMs = dur,
                    volume = 1.0f
                )
                commitEdit { proj -> proj.copy(audioClips = proj.audioClips + vo) }
                _selectedAudioId.value = vo.id
                _toastMessage.value = "Voiceover saved to timeline"
            } else {
                _toastMessage.value = "No audio captured"
            }
        }
    }

    // --- 4K Export ---
    fun updateExportSettings(updater: (ExportSettings) -> ExportSettings) {
        commitEdit { it.copy(exportSettings = updater(it.exportSettings)) }
    }

    fun startExport() {
        _isPlaying.value = false
        playbackLoopJob?.cancel()
        exportEngine.startExport(_project.value) { state ->
            _exportState.value = state
        }
    }

    fun cancelExport() {
        exportEngine.cancelExport()
        _exportState.value = ExportUiState.Idle
    }

    fun resetExportState() {
        _exportState.value = ExportUiState.Idle
    }

    fun saveExportToGallery(file: File) {
        viewModelScope.launch(Dispatchers.Main) {
            val uri = exportEngine.saveExportToGallery(file, _project.value.title)
            _toastMessage.value = if (uri != null) {
                "Saved to Movies/CutStudio gallery"
            } else {
                "Could not save to gallery"
            }
        }
    }

    fun createShareIntent(file: File): Intent {
        val uri = FileProvider.getUriForFile(
            appContext,
            "${appContext.packageName}.fileprovider",
            file
        )
        return Intent(Intent.ACTION_SEND).apply {
            type = "video/mp4"
            putExtra(Intent.EXTRA_STREAM, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
    }

    override fun onCleared() {
        super.onCleared()
        playbackLoopJob?.cancel()
        voiceRecordJob?.cancel()
        exportEngine.cancelExport()
    }
}
