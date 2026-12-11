package com.example.ui.components

import android.net.Uri
import android.view.ViewGroup
import androidx.annotation.OptIn
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.AspectRatioFrameLayout
import androidx.media3.ui.PlayerView
import coil.compose.AsyncImage
import com.example.R
import com.example.data.BlendModeOption
import com.example.data.KeyframeProperty
import com.example.data.PipOverlayClip
import com.example.data.VideoClip
import com.example.data.VideoProject
import com.example.media.KeyframeInterpolator
import kotlin.math.abs
import kotlin.math.roundToInt

@OptIn(UnstableApi::class)
@Composable
fun VideoPreviewCanvas(
    project: VideoProject,
    playheadMs: Long,
    isPlaying: Boolean,
    selectedPipId: String?,
    onSelectPip: (String) -> Unit,
    onMovePip: (String, Float, Float) -> Unit,
    onImportClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val aspect = project.aspectRatio.widthRatio.toFloat() / project.aspectRatio.heightRatio.toFloat()

    // Determine which main clip is active at playheadMs
    val activeClipInfo = remember(project.mainClips, playheadMs) {
        var cursor = 0L
        var found: Pair<VideoClip, Long>? = null
        for (c in project.mainClips) {
            val end = cursor + c.effectiveDurationMs
            if (playheadMs in cursor..end || c == project.mainClips.lastOrNull()) {
                found = c to (playheadMs - cursor).coerceAtLeast(0L)
                break
            }
            cursor = end
        }
        found
    }

    val activeClip = activeClipInfo?.first
    val localClipMs = activeClipInfo?.second ?: 0L

    // Real Media3 ExoPlayer instance for live video playback
    val exoPlayer = remember {
        ExoPlayer.Builder(context).build().apply {
            repeatMode = Player.REPEAT_MODE_OFF
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            exoPlayer.release()
        }
    }

    LaunchedEffect(activeClip?.id, activeClip?.uriString, activeClip?.trimStartMs, activeClip?.trimEndMs) {
        if (activeClip != null && !activeClip.isImage) {
            val mediaItem = MediaItem.Builder()
                .setUri(Uri.parse(activeClip.uriString))
                .setClippingConfiguration(
                    MediaItem.ClippingConfiguration.Builder()
                        .setStartPositionMs(activeClip.trimStartMs)
                        .setEndPositionMs(activeClip.trimEndMs.coerceAtLeast(activeClip.trimStartMs + 500L))
                        .build()
                )
                .build()
            exoPlayer.setMediaItem(mediaItem)
            exoPlayer.prepare()
        } else {
            exoPlayer.stop()
            exoPlayer.clearMediaItems()
        }
    }

    LaunchedEffect(activeClip?.speed, activeClip?.volume, project.masterVolume, project.trackState.videoMuted) {
        if (activeClip != null) {
            exoPlayer.setPlaybackSpeed(activeClip.speed.coerceIn(0.25f, 4f))
            exoPlayer.volume = if (project.trackState.videoMuted) 0f else (activeClip.volume * project.masterVolume).coerceIn(0f, 1f)
        }
    }

    LaunchedEffect(isPlaying, activeClip?.id) {
        if (activeClip != null && !activeClip.isImage) {
            if (isPlaying) {
                exoPlayer.play()
            } else {
                exoPlayer.pause()
            }
        }
    }

    LaunchedEffect(playheadMs, isPlaying, activeClip?.id) {
        if (activeClip != null && !activeClip.isImage && !isPlaying) {
            val targetPos = (localClipMs * activeClip.speed).toLong()
            if (abs(exoPlayer.currentPosition - targetPos) > 120L) {
                exoPlayer.seekTo(targetPos)
            }
        }
    }

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.background)
            .padding(horizontal = 16.dp, vertical = 8.dp)
    ) {
        BoxWithConstraints(
            contentAlignment = Alignment.Center,
            modifier = Modifier.fillMaxSize()
        ) {
            val stageWidthPx = constraints.maxWidth.toFloat()
            val stageHeightPx = constraints.maxHeight.toFloat()
            val containerModifier = if (maxWidth / maxHeight.coerceAtLeast(1.dp) > aspect) {
                Modifier.fillMaxHeight().aspectRatio(aspect)
            } else {
                Modifier.fillMaxWidth().aspectRatio(aspect)
            }

            Box(
                contentAlignment = Alignment.Center,
                modifier = containerModifier
                    .clip(RoundedCornerShape(14.dp))
                    .background(
                        if (activeClip?.chromaKey?.enabled == true) Color(activeClip.chromaKey.backdropHex)
                        else Color(0xFF07090F)
                    )
                    .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(14.dp))
                    .clipToBounds()
            ) {
                if (activeClip == null) {
                    // Polished empty studio stage
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                        modifier = Modifier.fillMaxSize().padding(20.dp)
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.img_empty_timeline_1796915789447),
                            contentDescription = "Empty studio preview",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(130.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .alpha(0.9f)
                        )
                        Text(
                            text = "Add clips to begin editing",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.padding(top = 10.dp)
                        )
                        Button(
                            onClick = onImportClick,
                            modifier = Modifier
                                .padding(top = 10.dp)
                                .testTag("preview_import_button")
                        ) {
                            Icon(Icons.Default.AddPhotoAlternate, contentDescription = null, modifier = Modifier.size(18.dp))
                            Text("Import Video / Photo", modifier = Modifier.padding(start = 6.dp))
                        }
                    }
                } else {
                    // Keyframe interpolation + transform evaluation
                    val kfScale = KeyframeInterpolator.evaluateProperty(activeClip.keyframes, KeyframeProperty.SCALE, localClipMs, 1f)
                    val kfRot = KeyframeInterpolator.evaluateProperty(activeClip.keyframes, KeyframeProperty.ROTATION, localClipMs, 0f)
                    val kfX = KeyframeInterpolator.evaluateProperty(activeClip.keyframes, KeyframeProperty.POSITION_X, localClipMs, 0f)
                    val kfY = KeyframeInterpolator.evaluateProperty(activeClip.keyframes, KeyframeProperty.POSITION_Y, localClipMs, 0f)
                    val kfAlpha = KeyframeInterpolator.evaluateProperty(activeClip.keyframes, KeyframeProperty.OPACITY, localClipMs, 1f)

                    // Transition entrance effect
                    val transProgress = if (activeClip.transitionInId != "cut" && localClipMs < activeClip.transitionDurationMs) {
                        (localClipMs.toFloat() / activeClip.transitionDurationMs.coerceAtLeast(100L)).coerceIn(0f, 1f)
                    } else 1f

                    val transAlpha = when (activeClip.transitionInId) {
                        "cross_dissolve", "fade_black", "fade_white", "blur_dissolve" -> transProgress
                        else -> 1f
                    }
                    val transScale = when (activeClip.transitionInId) {
                        "zoom_in" -> 0.55f + 0.45f * transProgress
                        "zoom_out" -> 1.45f - 0.45f * transProgress
                        "elastic_bounce" -> 0.75f + 0.25f * transProgress
                        else -> 1f
                    }
                    val transSlideX = when (activeClip.transitionInId) {
                        "slide_left", "whip_pan" -> (1f - transProgress) * 320f
                        "slide_right" -> -(1f - transProgress) * 320f
                        else -> 0f
                    }
                    val transRot = if (activeClip.transitionInId == "spin_360") (1f - transProgress) * 360f else 0f

                    val maskShape = remember(activeClip.mask) { buildMaskShape(activeClip.mask) }
                    val colorMatrix = remember(activeClip.colorGrade) { buildColorGradeMatrix(activeClip.colorGrade) }

                    val mediaModifier = Modifier
                        .fillMaxSize()
                        .let { m -> if (maskShape != null) m.clip(maskShape) else m }
                        .graphicsLayer {
                            val totalScale = activeClip.scale * kfScale * transScale
                            scaleX = totalScale * (if (activeClip.flipHorizontal) -1f else 1f)
                            scaleY = totalScale * (if (activeClip.flipVertical) -1f else 1f)
                            rotationZ = activeClip.rotationDeg + kfRot + transRot
                            translationX = (activeClip.offsetX + kfX) * size.width + transSlideX
                            translationY = (activeClip.offsetY + kfY) * size.height
                            alpha = (activeClip.opacity * kfAlpha * transAlpha).coerceIn(0f, 1f)
                        }

                    if (activeClip.isImage) {
                        AsyncImage(
                            model = Uri.parse(activeClip.uriString),
                            contentDescription = activeClip.displayName,
                            contentScale = ContentScale.Fit,
                            colorFilter = ColorFilter.colorMatrix(colorMatrix),
                            modifier = mediaModifier
                        )
                    } else {
                        Box(modifier = mediaModifier) {
                            AndroidView(
                                factory = { ctx ->
                                    PlayerView(ctx).apply {
                                        useController = false
                                        resizeMode = AspectRatioFrameLayout.RESIZE_MODE_FIT
                                        player = exoPlayer
                                        layoutParams = ViewGroup.LayoutParams(
                                            ViewGroup.LayoutParams.MATCH_PARENT,
                                            ViewGroup.LayoutParams.MATCH_PARENT
                                        )
                                    }
                                },
                                update = { view ->
                                    if (view.player !== exoPlayer) {
                                        view.player = exoPlayer
                                    }
                                    if (view.resizeMode != AspectRatioFrameLayout.RESIZE_MODE_FIT) {
                                        view.resizeMode = AspectRatioFrameLayout.RESIZE_MODE_FIT
                                    }
                                },
                                modifier = Modifier.fillMaxSize()
                            )
                            // Live color grading tint & vignette approximation overlay over video surface
                            LiveColorGradeOverlay(activeClip.colorGrade)
                        }
                    }

                    // Active Chroma Key badge indicator
                    if (activeClip.chromaKey.enabled) {
                        Box(
                            modifier = Modifier
                                .align(Alignment.TopStart)
                                .padding(8.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(Color(0xBB0B0D14))
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = if (activeClip.chromaKey.autoCutoutPortrait) "AI Portrait Cutout" else "Chroma Key Active",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }

                    // Global / Clip Video FX Canvas overlay
                    val activeFx = if (project.globalVideoFxId != "none") project.globalVideoFxId else activeClip.videoFxId
                    if (!project.trackState.fxHidden && activeFx != "none") {
                        LiveVideoFxOverlay(fxId = activeFx, playheadMs = playheadMs)
                    }

                    // PiP Overlays (draggable directly on preview canvas)
                    if (!project.trackState.pipHidden) {
                        project.pipClips.forEach { pip ->
                            if (playheadMs in pip.startTimeMs..(pip.startTimeMs + pip.durationMs)) {
                                PipCanvasItem(
                                    pip = pip,
                                    isSelected = pip.id == selectedPipId,
                                    containerWidthPx = stageWidthPx,
                                    containerHeightPx = stageHeightPx,
                                    onSelect = { onSelectPip(pip.id) },
                                    onMove = { dxNorm, dyNorm -> onMovePip(pip.id, dxNorm, dyNorm) }
                                )
                            }
                        }
                    }

                    // Live Animated Subtitles
                    if (!project.trackState.subtitleHidden) {
                        val activeCue = project.subtitles.firstOrNull { playheadMs in it.startMs..it.endMs }
                        if (activeCue != null) {
                            val cueSpan = (activeCue.endMs - activeCue.startMs).coerceAtLeast(1L).toFloat()
                            val prog = ((playheadMs - activeCue.startMs).toFloat() / cueSpan).coerceIn(0f, 1f)
                            val yBias = (activeCue.posYNormalized - 0.5f) * 2f
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(horizontal = 16.dp)
                            ) {
                                StyledSubtitleOverlay(
                                    text = activeCue.text,
                                    styleId = activeCue.styleId,
                                    progressInCue = prog,
                                    fontSizeScale = activeCue.fontSizeScale,
                                    modifier = Modifier.graphicsLayer {
                                        translationY = yBias * (size.height * 0.36f)
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PipCanvasItem(
    pip: PipOverlayClip,
    isSelected: Boolean,
    containerWidthPx: Float,
    containerHeightPx: Float,
    onSelect: () -> Unit,
    onMove: (Float, Float) -> Unit
) {
    val maskShape = remember(pip.mask) { buildMaskShape(pip.mask) }
    val shape = maskShape ?: RoundedCornerShape(pip.cornerRadiusDp.dp)

    Box(
        modifier = Modifier
            .fillMaxSize(pip.scale.coerceIn(0.18f, 0.85f))
            .graphicsLayer {
                translationX = pip.offsetX * (containerWidthPx * 0.45f)
                translationY = pip.offsetY * (containerHeightPx * 0.45f)
                rotationZ = pip.rotationDeg
                alpha = pip.opacity
            }
            .clip(shape)
            .border(
                width = if (isSelected) 2.dp else pip.borderWidthDp.dp,
                color = if (isSelected) Color(0xFF00E5FF) else Color.White.copy(alpha = 0.7f),
                shape = shape
            )
            .pointerInput(pip.id) {
                detectDragGestures(
                    onDragStart = { onSelect() },
                    onDrag = { change, dragAmount ->
                        change.consume()
                        val dx = dragAmount.x / (containerWidthPx * 0.45f).coerceAtLeast(1f)
                        val dy = dragAmount.y / (containerHeightPx * 0.45f).coerceAtLeast(1f)
                        onMove(dx, dy)
                    }
                )
            }
    ) {
        AsyncImage(
            model = Uri.parse(pip.uriString),
            contentDescription = pip.displayName,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
        if (pip.chromaKey.enabled) {
            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .background(Color(0xAA000000))
                    .padding(horizontal = 4.dp, vertical = 2.dp)
            ) {
                Text("KEYED", style = MaterialTheme.typography.labelSmall, color = Color(0xFF00E5FF))
            }
        }
    }
}

@Composable
private fun LiveColorGradeOverlay(grade: com.example.data.ColorGradeSettings) {
    Canvas(modifier = Modifier.fillMaxSize()) {
        // Warm/Cool temperature tint
        if (grade.temperature != 0f) {
            val tempColor = if (grade.temperature > 0f) Color(0xFFFF8C00) else Color(0xFF00B4FF)
            drawRect(color = tempColor.copy(alpha = (abs(grade.temperature) * 0.22f).coerceIn(0f, 0.28f)))
        }
        // Tint green/magenta
        if (grade.tint != 0f) {
            val tintColor = if (grade.tint > 0f) Color(0xFFE040FB) else Color(0xFF00E676)
            drawRect(color = tintColor.copy(alpha = (abs(grade.tint) * 0.16f).coerceIn(0f, 0.22f)))
        }
        // Exposure lift/dim
        if (grade.exposure != 0f) {
            val expColor = if (grade.exposure > 0f) Color.White else Color.Black
            drawRect(color = expColor.copy(alpha = (abs(grade.exposure) * 0.25f).coerceIn(0f, 0.35f)))
        }
        // Saturation B&W simulation when negative
        if (grade.saturation < -0.5f) {
            drawRect(
                color = Color(0xFF808080).copy(alpha = ((-grade.saturation - 0.5f) * 0.55f).coerceIn(0f, 0.35f)),
                blendMode = BlendMode.Saturation
            )
        }
        // Vignette
        if (grade.vignette > 0.02f) {
            drawRect(
                brush = Brush.radialGradient(
                    colors = listOf(Color.Transparent, Color.Black.copy(alpha = (grade.vignette * 0.85f).coerceIn(0f, 0.85f))),
                    radius = size.maxDimension * 0.68f
                )
            )
        }
    }
}

@Composable
private fun LiveVideoFxOverlay(fxId: String, playheadMs: Long) {
    Canvas(modifier = Modifier.fillMaxSize()) {
        when (fxId) {
            "vhs_lines" -> {
                var y = 0f
                while (y < size.height) {
                    drawLine(Color.Black.copy(alpha = 0.24f), Offset(0f, y), Offset(size.width, y), strokeWidth = 2f)
                    y += 8f
                }
            }
            "chromatic" -> {
                drawRect(Color.Red.copy(alpha = 0.08f), topLeft = Offset(-6f, 0f))
                drawRect(Color.Cyan.copy(alpha = 0.08f), topLeft = Offset(6f, 0f))
            }
            "night_vision" -> {
                drawRect(Color(0x4400FF66))
            }
            "thermal" -> {
                drawRect(
                    Brush.linearGradient(listOf(Color(0x44FF3D00), Color(0x33FFD600), Color(0x442962FF)))
                )
            }
            "halation", "dream_bloom" -> {
                drawRect(
                    Brush.radialGradient(listOf(Color(0x33FFF8E1), Color.Transparent), radius = size.maxDimension * 0.55f)
                )
            }
            "vignette_pro" -> {
                drawRect(
                    Brush.radialGradient(listOf(Color.Transparent, Color(0xCC000000)), radius = size.maxDimension * 0.6f)
                )
            }
            "split_2x2" -> {
                drawLine(Color.White.copy(alpha = 0.55f), Offset(size.width / 2f, 0f), Offset(size.width / 2f, size.height), strokeWidth = 2f)
                drawLine(Color.White.copy(alpha = 0.55f), Offset(0f, size.height / 2f), Offset(size.width, size.height / 2f), strokeWidth = 2f)
            }
            "film_grain" -> {
                val seed = (playheadMs / 40L).toInt()
                for (i in 0..40) {
                    val px = ((seed * 37 + i * 97) % 100) / 100f * size.width
                    val py = ((seed * 53 + i * 71) % 100) / 100f * size.height
                    drawCircle(Color.White.copy(alpha = 0.16f), radius = 1.5f, center = Offset(px, py))
                }
            }
            "sparkle_bokeh" -> {
                for (i in 0..10) {
                    val px = ((i * 83 + playheadMs / 35L) % 100) / 100f * size.width
                    val py = ((i * 47) % 100) / 100f * size.height
                    drawCircle(Color(0x55FFF59D), radius = 14f, center = Offset(px, py))
                }
            }
        }
    }
}
