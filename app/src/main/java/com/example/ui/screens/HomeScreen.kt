package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.ClosedCaption
import androidx.compose.material.icons.filled.ColorLens
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.FilterCenterFocus
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.HighQuality
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material.icons.filled.MovieCreation
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Subtitles
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material.icons.filled.VideoCall
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.EditorTab
import com.example.data.ExportResolution
import com.example.data.FeatureCatalog
import com.example.data.StudioSettings
import com.example.data.SubtitleStylesCatalog
import com.example.data.VideoProject
import com.example.ui.editor.AllFeaturesSheet
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    projects: List<VideoProject>,
    settings: StudioSettings,
    onCreateFromMedia: (List<Uri>, List<Boolean>, EditorTab?) -> Unit,
    onCreateBlank: (EditorTab?) -> Unit,
    onOpenProject: (String, EditorTab?) -> Unit,
    onDeleteProject: (String) -> Unit,
    onSetDynamicColor: (Boolean) -> Unit,
    onSetDarkTheme: (Boolean) -> Unit,
    onSetDefaultResolution: (ExportResolution) -> Unit,
    onSetSnapToGrid: (Boolean) -> Unit
) {
    val context = LocalContext.current
    var showSettings by remember { mutableStateOf(false) }
    var showAllFeatures by remember { mutableStateOf(false) }
    var pendingLaunchTab by remember { mutableStateOf<EditorTab?>(null) }

    val multiMediaPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickMultipleVisualMedia(maxItems = 12)
    ) { uris ->
        if (uris.isNotEmpty()) {
            val isImages = uris.map { uri ->
                val mime = context.contentResolver.getType(uri).orEmpty()
                mime.startsWith("image/")
            }
            onCreateFromMedia(uris, isImages, pendingLaunchTab)
            pendingLaunchTab = null
        }
    }

    Scaffold(
        contentWindowInsets = WindowInsets.safeDrawing,
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(stringResource(R.string.app_name), style = MaterialTheme.typography.titleLarge)
                        Text(
                            stringResource(R.string.studio_tagline),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                },
                actions = {
                    IconButton(
                        onClick = { showAllFeatures = true },
                        modifier = Modifier.testTag("home_all_tools_button")
                    ) {
                        Icon(Icons.Default.Apps, contentDescription = "2000+ Features Directory")
                    }
                    IconButton(
                        onClick = { showSettings = true },
                        modifier = Modifier.testTag("home_settings_button")
                    ) {
                        Icon(Icons.Default.Settings, contentDescription = "Studio Settings")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        }
    ) { innerPadding ->
        Box(
            contentAlignment = Alignment.TopCenter,
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                modifier = Modifier.fillMaxSize().widthIn(max = 720.dp)
            ) {
                // Hero Studio Card
                item {
                    Card(
                        shape = RoundedCornerShape(24.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Box(modifier = Modifier.fillMaxWidth().height(206.dp)) {
                            Image(
                                painter = painterResource(id = R.drawable.img_studio_hero_1796915790205),
                                contentDescription = "CutStudio cinema suite",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(
                                        Brush.verticalGradient(
                                            listOf(Color(0x550B0D14), Color(0xEE0B0D14))
                                        )
                                    )
                            )
                            Column(
                                verticalArrangement = Arrangement.Bottom,
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(18.dp)
                            ) {
                                Surface(
                                    color = MaterialTheme.colorScheme.primaryContainer,
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Text(
                                        text = "${FeatureCatalog.allFeatures.size} PRO TOOLS • 4K UHD",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = "Create Cinema-Grade Edits",
                                    style = MaterialTheme.typography.headlineMedium,
                                    color = Color.White
                                )
                                Spacer(modifier = Modifier.height(10.dp))
                                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                    Button(
                                        onClick = {
                                            pendingLaunchTab = null
                                            multiMediaPicker.launch(
                                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageAndVideo)
                                            )
                                        },
                                        modifier = Modifier.testTag("home_new_project_button")
                                    ) {
                                        Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                                        Text(stringResource(R.string.new_project), modifier = Modifier.padding(start = 6.dp))
                                    }
                                    FilledTonalButton(
                                        onClick = { onCreateBlank(null) },
                                        modifier = Modifier.testTag("home_blank_project_button")
                                    ) {
                                        Text("Blank Canvas")
                                    }
                                }
                            }
                        }
                    }
                }

                // Creator Studio AI Grid (inspired by modern AI video suites)
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            StudioHeroActionTile(
                                title = "AI Captions",
                                subtitle = "${SubtitleStylesCatalog.styles.size} Styles",
                                icon = Icons.Default.ClosedCaption,
                                badgeText = "New",
                                gradient = listOf(Color(0xFF284366), Color(0xFF152033)),
                                modifier = Modifier.weight(1.35f),
                                onClick = {
                                    if (projects.isNotEmpty()) {
                                        onOpenProject(projects.first().id, EditorTab.SUBTITLES)
                                    } else {
                                        onCreateBlank(EditorTab.SUBTITLES)
                                    }
                                }
                            )
                            StudioHeroActionTile(
                                title = "New Edit",
                                subtitle = "4K Multi-Track",
                                icon = Icons.Default.VideoCall,
                                badgeText = null,
                                gradient = listOf(Color(0xFF1D2940), Color(0xFF121826)),
                                modifier = Modifier.weight(1f),
                                onClick = {
                                    pendingLaunchTab = EditorTab.TRANSFORM
                                    multiMediaPicker.launch(
                                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageAndVideo)
                                    )
                                }
                            )
                        }

                        val gridTools = listOf(
                            HomeToolTileSpec("AI Color", Icons.Default.ColorLens, "New", Color(0xFFE11D48)) {
                                if (projects.isNotEmpty()) onOpenProject(projects.first().id, EditorTab.COLOR)
                                else onCreateBlank(EditorTab.COLOR)
                            },
                            HomeToolTileSpec("Caption Translate", Icons.Default.Translate, null, null) {
                                if (projects.isNotEmpty()) onOpenProject(projects.first().id, EditorTab.SUBTITLES)
                                else onCreateBlank(EditorTab.SUBTITLES)
                            },
                            HomeToolTileSpec("Video Edit", Icons.Default.MovieCreation, null, null) {
                                pendingLaunchTab = EditorTab.TRANSFORM
                                multiMediaPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.VideoOnly))
                            },
                            HomeToolTileSpec("Image Edit", Icons.Default.Image, null, null) {
                                pendingLaunchTab = EditorTab.TRANSFORM
                                multiMediaPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                            },
                            HomeToolTileSpec("PiP & Mask", Icons.Default.Layers, null, null) {
                                if (projects.isNotEmpty()) onOpenProject(projects.first().id, EditorTab.PIP_MASK)
                                else onCreateBlank(EditorTab.PIP_MASK)
                            },
                            HomeToolTileSpec("Chroma Key", Icons.Default.FilterCenterFocus, null, null) {
                                if (projects.isNotEmpty()) onOpenProject(projects.first().id, EditorTab.CHROMA)
                                else onCreateBlank(EditorTab.CHROMA)
                            },
                            HomeToolTileSpec("Voice FX", Icons.Default.GraphicEq, "New", Color(0xFFE11D48)) {
                                if (projects.isNotEmpty()) onOpenProject(projects.first().id, EditorTab.AUDIO)
                                else onCreateBlank(EditorTab.AUDIO)
                            },
                            HomeToolTileSpec("2000+ Tools", Icons.Default.Apps, null, null) {
                                showAllFeatures = true
                            }
                        )

                        gridTools.chunked(4).forEach { rowItems ->
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                rowItems.forEach { tile ->
                                    HomeCompactToolTile(
                                        spec = tile,
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }
                        }
                    }
                }

                // Projects Header
                item {
                    Row(
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Recent Studio Drafts", style = MaterialTheme.typography.titleLarge)
                        Text(
                            "${projects.size} saved",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                if (projects.isEmpty()) {
                    item {
                        Card(
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier.fillMaxWidth().padding(24.dp)
                            ) {
                                Image(
                                    painter = painterResource(id = R.drawable.img_empty_timeline_1796915789447),
                                    contentDescription = "Empty projects illustration",
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.size(140.dp).clip(RoundedCornerShape(18.dp))
                                )
                                Spacer(modifier = Modifier.height(12.dp))
                                Text(stringResource(R.string.empty_projects_title), style = MaterialTheme.typography.titleMedium)
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    stringResource(R.string.empty_projects_subtitle),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                } else {
                    items(projects, key = { it.id }) { proj ->
                        ProjectDraftCard(
                            project = proj,
                            onClick = { onOpenProject(proj.id, null) },
                            onDelete = { onDeleteProject(proj.id) }
                        )
                    }
                }
            }
        }
    }

    if (showSettings) {
        ModalBottomSheet(onDismissRequest = { showSettings = false }) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 12.dp)
                    .padding(bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text("CutStudio Preferences", style = MaterialTheme.typography.titleLarge)
                Row(
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column {
                        Text("Material You Dynamic Color", style = MaterialTheme.typography.bodyLarge)
                        Text("Adapt UI accent to your wallpaper (Android 12+)", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Switch(checked = settings.useDynamicColor, onCheckedChange = onSetDynamicColor)
                }
                Row(
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Studio Dark Theme", style = MaterialTheme.typography.bodyLarge)
                    Switch(checked = settings.darkTheme, onCheckedChange = onSetDarkTheme)
                }
                Row(
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Magnetic Timeline Snap", style = MaterialTheme.typography.bodyLarge)
                    Switch(checked = settings.snapToGrid, onCheckedChange = onSetSnapToGrid)
                }
                Text("Default Export Quality", style = MaterialTheme.typography.labelMedium)
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    ExportResolution.entries.forEach { res ->
                        FilterChip(
                            selected = settings.defaultResolution == res,
                            onClick = { onSetDefaultResolution(res) },
                            label = { Text(res.label) }
                        )
                    }
                }
            }
        }
    }

    if (showAllFeatures) {
        AllFeaturesSheet(
            onSelectToolTab = { tab, _ ->
                if (projects.isNotEmpty()) {
                    onOpenProject(projects.first().id, tab)
                } else {
                    onCreateBlank(tab)
                }
            },
            onDismiss = { showAllFeatures = false }
        )
    }
}

private data class HomeToolTileSpec(
    val label: String,
    val icon: ImageVector,
    val badge: String?,
    val badgeColor: Color?,
    val onClick: () -> Unit
)

@Composable
private fun StudioHeroActionTile(
    title: String,
    subtitle: String,
    icon: ImageVector,
    badgeText: String?,
    gradient: List<Color>,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Box(
        modifier = modifier
            .height(92.dp)
            .clip(RoundedCornerShape(18.dp))
            .background(Brush.linearGradient(gradient))
            .clickable(onClick = onClick)
            .padding(12.dp)
    ) {
        if (badgeText != null) {
            Surface(
                color = Color(0x33FFFFFF),
                shape = RoundedCornerShape(999.dp),
                modifier = Modifier.align(Alignment.TopEnd)
            ) {
                Text(
                    text = badgeText,
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.White,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                )
            }
        }
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.fillMaxSize()
        ) {
            Icon(icon, contentDescription = title, tint = Color.White, modifier = Modifier.size(26.dp))
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                color = Color.White,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelSmall,
                color = Color(0xFFB8C4D8),
                maxLines = 1
            )
        }
    }
}

@Composable
private fun HomeCompactToolTile(
    spec: HomeToolTileSpec,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .height(82.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(Color(0xFF12151E))
            .clickable(onClick = spec.onClick)
            .padding(horizontal = 6.dp, vertical = 8.dp)
    ) {
        if (spec.badge != null) {
            Surface(
                color = spec.badgeColor ?: MaterialTheme.colorScheme.primary,
                shape = RoundedCornerShape(999.dp),
                modifier = Modifier.align(Alignment.TopEnd)
            ) {
                Text(
                    text = spec.badge,
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp)
                )
            }
        }
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.fillMaxSize()
        ) {
            Icon(spec.icon, contentDescription = spec.label, tint = Color.White, modifier = Modifier.size(22.dp))
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = spec.label,
                style = MaterialTheme.typography.labelSmall,
                color = Color(0xFFD2D8E6),
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                textAlign = androidx.compose.ui.text.style.TextAlign.Center
            )
        }
    }
}

@Composable
private fun ProjectDraftCard(
    project: VideoProject,
    onClick: () -> Unit,
    onDelete: () -> Unit
) {
    val thumbUri = project.mainClips.firstOrNull()?.uriString
    val dateStr = remember(project.updatedAtMs) {
        SimpleDateFormat("MMM d • HH:mm", Locale.US).format(Date(project.updatedAtMs))
    }

    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .testTag("project_card_${project.id}")
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(12.dp)
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(72.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(MaterialTheme.colorScheme.surfaceContainerHigh)
            ) {
                if (thumbUri != null) {
                    AsyncImage(
                        model = Uri.parse(thumbUri),
                        contentDescription = project.title,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    Icon(Icons.Default.MovieCreation, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                }
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(project.title, style = MaterialTheme.typography.titleMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "${project.aspectRatio.label} • ${String.format(Locale.US, "%.1fs", project.totalDurationMs / 1000f)} • ${project.mainClips.size} clips",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = "$dateStr • ${project.exportSettings.resolution.label}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary
                )
            }
            IconButton(onClick = onDelete) {
                Icon(Icons.Default.Delete, contentDescription = "Delete project", tint = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}
