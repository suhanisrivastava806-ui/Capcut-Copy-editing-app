package com.example.ui.components

import android.graphics.Bitmap
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoFixHigh
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Subtitles
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material.icons.filled.VolumeOff
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.data.AudioTrackClip
import com.example.data.PipOverlayClip
import com.example.data.SubtitleCue
import com.example.data.VideoClip
import com.example.data.VideoProject
import com.example.media.ThumbnailExtractor
import com.example.ui.theme.LocalStudioPalette
import java.util.Locale

@Composable
fun MultiTrackTimeline(
    project: VideoProject,
    playheadMs: Long,
    timelineZoom: Float,
    selectedClipId: String?,
    selectedPipId: String?,
    selectedAudioId: String?,
    selectedSubtitleId: String?,
    onSeek: (Long) -> Unit,
    onSelectClip: (String) -> Unit,
    onSelectPip: (String) -> Unit,
    onSelectAudio: (String) -> Unit,
    onSelectSubtitle: (String) -> Unit,
    onAddClipClick: () -> Unit,
    onToggleVideoMute: () -> Unit,
    onToggleVideoLock: () -> Unit,
    onTogglePipHide: () -> Unit,
    onToggleAudioMute: () -> Unit,
    onToggleSubtitleHide: () -> Unit,
    onToggleFxHide: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalStudioPalette.current
    val pxPerSecDp = (56f * timelineZoom).dp
    val totalSec = (project.totalDurationMs / 1000f).coerceAtLeast(6f)
    val contentWidthDp = (totalSec * 56f * timelineZoom).dp + 120.dp
    val scrollState = rememberScrollState()
    val density = LocalDensity.current

    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(palette.timelineBg)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(216.dp)
        ) {
            // Sticky Left Track Header Column (Mute/Hide/Lock per lane)
            Column(
                modifier = Modifier
                    .width(58.dp)
                    .fillMaxHeight()
                    .background(MaterialTheme.colorScheme.surface)
                    .padding(vertical = 4.dp),
                verticalArrangement = Arrangement.SpaceBetween,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Spacer(modifier = Modifier.height(18.dp))
                TrackHeaderControls(
                    icon = Icons.Default.Videocam,
                    tint = palette.trackVideo,
                    isMutedOrHidden = project.trackState.videoMuted,
                    isLocked = project.trackState.videoLocked,
                    onTogglePrimary = onToggleVideoMute,
                    onToggleLock = onToggleVideoLock,
                    isAudioType = true
                )
                TrackHeaderControls(
                    icon = Icons.Default.Layers,
                    tint = palette.trackPip,
                    isMutedOrHidden = project.trackState.pipHidden,
                    isLocked = project.trackState.pipLocked,
                    onTogglePrimary = onTogglePipHide,
                    onToggleLock = null,
                    isAudioType = false
                )
                TrackHeaderControls(
                    icon = Icons.Default.MusicNote,
                    tint = palette.trackAudio,
                    isMutedOrHidden = project.trackState.audioMuted,
                    isLocked = project.trackState.audioLocked,
                    onTogglePrimary = onToggleAudioMute,
                    onToggleLock = null,
                    isAudioType = true
                )
                TrackHeaderControls(
                    icon = Icons.Default.Subtitles,
                    tint = palette.trackSubtitle,
                    isMutedOrHidden = project.trackState.subtitleHidden,
                    isLocked = project.trackState.subtitleLocked,
                    onTogglePrimary = onToggleSubtitleHide,
                    onToggleLock = null,
                    isAudioType = false
                )
                TrackHeaderControls(
                    icon = Icons.Default.AutoFixHigh,
                    tint = palette.trackFx,
                    isMutedOrHidden = project.trackState.fxHidden,
                    isLocked = project.trackState.fxLocked,
                    onTogglePrimary = onToggleFxHide,
                    onToggleLock = null,
                    isAudioType = false
                )
            }

            // Scrollable Multi-Track Canvas
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .horizontalScroll(scrollState)
            ) {
                Column(
                    modifier = Modifier
                        .width(contentWidthDp)
                        .fillMaxHeight()
                        .padding(start = 16.dp, top = 2.dp, bottom = 4.dp),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    // Time Ruler + Scrubbing Gesture
                    TimeRulerRow(
                        totalSec = totalSec.toInt() + 1,
                        pxPerSecDp = pxPerSecDp,
                        onScrubDeltaPx = { dx ->
                            val dpPerMs = (56f * timelineZoom) / 1000f
                            val pxPerMs = with(density) { dpPerMs.dp.toPx() }
                            val deltaMs = (dx / pxPerMs.coerceAtLeast(0.01f)).toLong()
                            onSeek(playheadMs + deltaMs)
                        }
                    )

                    // Lane 1: Main Video Track
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(44.dp)
                            .background(palette.timelineLane.copy(alpha = 0.7f), RoundedCornerShape(6.dp))
                    ) {
                        project.mainClips.forEachIndexed { idx, clip ->
                            val clipWidth = ((clip.effectiveDurationMs / 1000f) * 56f * timelineZoom).dp.coerceAtLeast(44.dp)
                            VideoClipBlock(
                                clip = clip,
                                width = clipWidth,
                                isSelected = clip.id == selectedClipId,
                                accentColor = palette.trackVideo,
                                keyframeColor = palette.keyframe,
                                onClick = { onSelectClip(clip.id) }
                            )
                            if (idx < project.mainClips.lastIndex) {
                                // Transition diamond badge
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier
                                        .size(18.dp)
                                        .clip(CircleShape)
                                        .background(MaterialTheme.colorScheme.surfaceContainerHigh)
                                        .border(1.dp, MaterialTheme.colorScheme.primary, CircleShape)
                                ) {
                                    Text("⇄", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                                }
                            }
                        }
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .padding(start = 6.dp)
                                .size(34.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(MaterialTheme.colorScheme.primaryContainer)
                                .clickable(onClick = onAddClipClick)
                                .testTag("timeline_add_clip_button")
                        ) {
                            Icon(Icons.Default.Add, contentDescription = "Add clip", tint = MaterialTheme.colorScheme.onPrimaryContainer, modifier = Modifier.size(18.dp))
                        }
                    }

                    // Lane 2: PiP Overlay Track
                    TrackOverlayLane(
                        items = project.pipClips,
                        height = 28.dp,
                        laneColor = palette.timelineLane.copy(alpha = 0.55f),
                        startMsOf = { it.startTimeMs },
                        durationMsOf = { it.durationMs },
                        labelOf = { "PiP: ${it.displayName}" },
                        isSelected = { it.id == selectedPipId },
                        blockColor = palette.trackPip,
                        timelineZoom = timelineZoom,
                        onSelect = { onSelectPip(it.id) }
                    )

                    // Lane 3: Audio & Voiceover Track
                    TrackOverlayLane(
                        items = project.audioClips,
                        height = 30.dp,
                        laneColor = palette.timelineLane.copy(alpha = 0.55f),
                        startMsOf = { it.startTimeMs },
                        durationMsOf = { it.durationMs },
                        labelOf = { "${it.trackLane}: ${it.title}" },
                        isSelected = { it.id == selectedAudioId },
                        blockColor = palette.trackAudio,
                        timelineZoom = timelineZoom,
                        onSelect = { onSelectAudio(it.id) }
                    )

                    // Lane 4: Subtitles Track
                    TrackOverlayLane(
                        items = project.subtitles,
                        height = 28.dp,
                        laneColor = palette.timelineLane.copy(alpha = 0.55f),
                        startMsOf = { it.startMs },
                        durationMsOf = { (it.endMs - it.startMs).coerceAtLeast(400L) },
                        labelOf = { it.text },
                        isSelected = { it.id == selectedSubtitleId },
                        blockColor = palette.trackSubtitle,
                        timelineZoom = timelineZoom,
                        onSelect = { onSelectSubtitle(it.id) }
                    )

                    // Lane 5: Global FX & Grade Track
                    Box(
                        contentAlignment = Alignment.CenterStart,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(22.dp)
                            .background(palette.timelineLane.copy(alpha = 0.45f), RoundedCornerShape(4.dp))
                            .padding(horizontal = 8.dp)
                    ) {
                        val fxName = if (project.globalVideoFxId == "none") "Master FX / LUTs: Clean" else "FX Active: ${project.globalVideoFxId.uppercase()}"
                        Text(
                            text = fxName,
                            style = MaterialTheme.typography.labelSmall,
                            color = palette.trackFx
                        )
                    }
                }

                // Vertical Playhead Needle
                val playheadOffsetDp = 16.dp + ((playheadMs / 1000f) * 56f * timelineZoom).dp
                Box(
                    modifier = Modifier
                        .offset(x = playheadOffsetDp - 1.dp)
                        .width(2.dp)
                        .fillMaxHeight()
                        .background(Color.White)
                )
                Box(
                    modifier = Modifier
                        .offset(x = playheadOffsetDp - 6.dp)
                        .size(12.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primary)
                )
            }
        }
    }
}

@Composable
private fun TrackHeaderControls(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    tint: Color,
    isMutedOrHidden: Boolean,
    isLocked: Boolean,
    onTogglePrimary: () -> Unit,
    onToggleLock: (() -> Unit)?,
    isAudioType: Boolean
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center,
        modifier = Modifier.fillMaxWidth().height(30.dp)
    ) {
        IconButton(onClick = onTogglePrimary, modifier = Modifier.size(26.dp)) {
            val stateIcon = if (isAudioType) {
                if (isMutedOrHidden) Icons.Default.VolumeOff else Icons.Default.VolumeUp
            } else {
                if (isMutedOrHidden) Icons.Default.VisibilityOff else Icons.Default.Visibility
            }
            Icon(
                imageVector = if (isMutedOrHidden) stateIcon else icon,
                contentDescription = "Toggle track",
                tint = if (isMutedOrHidden) MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f) else tint,
                modifier = Modifier.size(16.dp)
            )
        }
        if (onToggleLock != null) {
            IconButton(onClick = onToggleLock, modifier = Modifier.size(24.dp)) {
                Icon(
                    imageVector = if (isLocked) Icons.Default.Lock else Icons.Default.LockOpen,
                    contentDescription = "Lock track",
                    tint = if (isLocked) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
                    modifier = Modifier.size(13.dp)
                )
            }
        }
    }
}

@Composable
private fun TimeRulerRow(
    totalSec: Int,
    pxPerSecDp: Dp,
    onScrubDeltaPx: (Float) -> Unit
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .height(20.dp)
            .pointerInput(pxPerSecDp) {
                detectHorizontalDragGestures { change, dragAmount ->
                    change.consume()
                    onScrubDeltaPx(dragAmount)
                }
            }
    ) {
        for (s in 0..totalSec) {
            Box(modifier = Modifier.width(pxPerSecDp)) {
                Text(
                    text = String.format(Locale.US, "%02d:%02d", s / 60, s % 60),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun VideoClipBlock(
    clip: VideoClip,
    width: Dp,
    isSelected: Boolean,
    accentColor: Color,
    keyframeColor: Color,
    onClick: () -> Unit
) {
    val context = LocalContext.current
    var thumbs by remember(clip.id, clip.trimStartMs, clip.trimEndMs) { mutableStateOf<List<Bitmap>>(emptyList()) }

    LaunchedEffect(clip.uriString, clip.trimStartMs, clip.trimEndMs, clip.isImage) {
        if (!clip.isImage) {
            thumbs = ThumbnailExtractor.extractFilmstrip(context, clip.uriString, clip.trimStartMs, clip.trimEndMs, count = 4)
        }
    }

    Box(
        modifier = Modifier
            .width(width)
            .fillMaxHeight()
            .padding(vertical = 2.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(accentColor.copy(alpha = 0.18f))
            .border(
                width = if (isSelected) 2.dp else 1.dp,
                color = if (isSelected) Color.White else accentColor.copy(alpha = 0.7f),
                shape = RoundedCornerShape(8.dp)
            )
            .clickable(onClick = onClick)
    ) {
        if (thumbs.isNotEmpty()) {
            Row(modifier = Modifier.fillMaxSize()) {
                thumbs.forEach { bmp ->
                    Image(
                        bitmap = bmp.asImageBitmap(),
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.weight(1f).fillMaxHeight()
                    )
                }
            }
        }
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.28f))
                .padding(horizontal = 6.dp, vertical = 2.dp)
        ) {
            Text(
                text = "${clip.displayName} (${String.format(Locale.US, "%.1fs", clip.effectiveDurationMs / 1000f)})",
                style = MaterialTheme.typography.labelSmall,
                color = Color.White,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.align(Alignment.TopStart)
            )
            if (clip.keyframes.isNotEmpty()) {
                Text(
                    text = "◆${clip.keyframes.size}",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = keyframeColor,
                    modifier = Modifier.align(Alignment.BottomEnd)
                )
            }
        }
    }
}

@Composable
private fun <T> TrackOverlayLane(
    items: List<T>,
    height: Dp,
    laneColor: Color,
    startMsOf: (T) -> Long,
    durationMsOf: (T) -> Long,
    labelOf: (T) -> String,
    isSelected: (T) -> Boolean,
    blockColor: Color,
    timelineZoom: Float,
    onSelect: (T) -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(height)
            .background(laneColor, RoundedCornerShape(6.dp))
    ) {
        items.forEach { item ->
            val startDp = ((startMsOf(item) / 1000f) * 56f * timelineZoom).dp
            val widthDp = ((durationMsOf(item) / 1000f) * 56f * timelineZoom).dp.coerceAtLeast(36.dp)
            val selected = isSelected(item)
            Box(
                contentAlignment = Alignment.CenterStart,
                modifier = Modifier
                    .offset(x = startDp)
                    .width(widthDp)
                    .fillMaxHeight()
                    .padding(vertical = 2.dp)
                    .clip(RoundedCornerShape(6.dp))
                    .background(blockColor.copy(alpha = if (selected) 0.45f else 0.25f))
                    .border(
                        width = if (selected) 1.5.dp else 1.dp,
                        color = if (selected) Color.White else blockColor,
                        shape = RoundedCornerShape(6.dp)
                    )
                    .clickable { onSelect(item) }
                    .padding(horizontal = 6.dp)
            ) {
                Text(
                    text = labelOf(item),
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.White,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}
