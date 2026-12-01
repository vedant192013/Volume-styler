package com.example.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.Fullscreen
import androidx.compose.material.icons.rounded.Opacity
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.model.OsCollection
import com.example.data.model.VolumeTheme
import com.example.ui.components.ConceptBadge
import com.example.ui.components.VolumeOsAmbientBackground
import com.example.ui.components.VolumePanelPreview
import com.example.ui.viewmodel.MainViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ThemeStoreScreen(
    mainViewModel: MainViewModel,
    onOpenThemeDetail: (String) -> Unit,
    onOpenOpacityEditor: (String) -> Unit
) {
    val themes by mainViewModel.allBuiltInThemesResolved.collectAsStateWithLifecycle()
    val activeTheme by mainViewModel.activeTheme.collectAsStateWithLifecycle()
    val volumeSnapshot by mainViewModel.volumeSnapshot.collectAsStateWithLifecycle()
    val localFavorites by mainViewModel.localFavoriteIds.collectAsStateWithLifecycle()

    var selectedCollection by remember { mutableStateOf(OsCollection.ALL) }
    var searchQuery by remember { mutableStateOf("") }

    val filteredThemes = remember(themes, selectedCollection, searchQuery) {
        themes.filter { theme ->
            val matchesCollection = when (selectedCollection) {
                OsCollection.ALL -> true
                OsCollection.CONCEPT -> theme.conceptTheme
                else -> theme.osCollection == selectedCollection
            }
            val q = searchQuery.trim()
            val matchesQuery = q.isBlank() ||
                theme.name.contains(q, ignoreCase = true) ||
                theme.description.contains(q, ignoreCase = true) ||
                theme.category.label.contains(q, ignoreCase = true)
            matchesCollection && matchesQuery
        }
    }

    VolumeOsAmbientBackground(modifier = Modifier.fillMaxSize()) {
        Scaffold(
            containerColor = Color.Transparent,
            topBar = {
                TopAppBar(
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent),
                    title = {
                        Column {
                            Text("Volume Styles", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                            Text("${themes.size} OS-Inspired & Custom Styles", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                        }
                    }
                )
            }
        ) { innerPadding ->
            Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text("Search iOS 26, Android 17, RGB, Nothing...") },
                leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = "Search") },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { searchQuery = "" }) {
                            Icon(Icons.Rounded.Close, contentDescription = "Clear search")
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 6.dp)
                    .testTag("theme_store_search")
            )

            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(OsCollection.entries) { col ->
                    FilterChip(
                        selected = selectedCollection == col,
                        onClick = { selectedCollection = col },
                        label = { Text(col.label) }
                    )
                }
            }

            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(filteredThemes, key = { it.id }) { theme ->
                    val isActive = activeTheme.id == theme.id
                    val isFav = localFavorites.contains(theme.id)
                    Card(
                        shape = RoundedCornerShape(24.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(24.dp))
                            .clickable { onOpenThemeDetail(theme.id) }
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(modifier = Modifier.width(122.dp), contentAlignment = Alignment.Center) {
                                VolumePanelPreview(
                                    theme = theme,
                                    volumeSnapshot = volumeSnapshot,
                                    compactPreviewOnly = true,
                                    onStreamFractionChange = { _, _ -> },
                                    onToggleMute = {},
                                    onSelectRingerMode = {}
                                )
                            }
                            Spacer(modifier = Modifier.width(14.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(
                                        text = theme.category.label.uppercase(),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    if (theme.conceptTheme) {
                                        ConceptBadge("CONCEPT")
                                    } else if (theme.exclusiveBadge != null) {
                                        ConceptBadge(theme.exclusiveBadge, MaterialTheme.colorScheme.tertiary)
                                    }
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = theme.name,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = theme.description,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Spacer(modifier = Modifier.height(10.dp))
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Button(
                                        onClick = { mainViewModel.applyTheme(theme, true) },
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Text(if (isActive) "Active" else "Apply")
                                    }
                                    IconButton(onClick = { onOpenOpacityEditor(theme.id) }) {
                                        Icon(Icons.Rounded.Opacity, contentDescription = "Opacity & Appearance")
                                    }
                                    IconButton(onClick = { mainViewModel.toggleLocalFavorite(theme.id) }) {
                                        Icon(
                                            imageVector = if (isFav) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                                            contentDescription = "Favorite theme",
                                            tint = if (isFav) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ThemeDetailScreen(
    theme: VolumeTheme,
    mainViewModel: MainViewModel,
    onBack: () -> Unit,
    onOpenLivePreview: (String) -> Unit,
    onOpenOpacityEditor: (String) -> Unit,
    onCustomizeInStudio: (VolumeTheme) -> Unit
) {
    val volumeSnapshot by mainViewModel.volumeSnapshot.collectAsStateWithLifecycle()
    val settings by mainViewModel.settings.collectAsStateWithLifecycle()
    val activeTheme by mainViewModel.activeTheme.collectAsStateWithLifecycle()
    val localFavorites by mainViewModel.localFavoriteIds.collectAsStateWithLifecycle()
    val isFav = localFavorites.contains(theme.id)

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(theme.name, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    IconButton(onClick = { mainViewModel.toggleLocalFavorite(theme.id) }) {
                        Icon(
                            imageVector = if (isFav) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                            contentDescription = "Favorite",
                            tint = if (isFav) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Card(
                    shape = RoundedCornerShape(26.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "${theme.osCollection.label} • ${theme.category.label}",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.primary
                            )
                            if (theme.conceptTheme) {
                                ConceptBadge("CONCEPT EDITION")
                            }
                        }
                        Spacer(modifier = Modifier.height(16.dp))
                        VolumePanelPreview(
                            theme = theme,
                            volumeSnapshot = volumeSnapshot,
                            animationsEnabled = settings.animationsEnabled,
                            onStreamFractionChange = { s, f -> mainViewModel.setStreamFraction(s, f) },
                            onToggleMute = { s -> mainViewModel.toggleMute(s) },
                            onSelectRingerMode = { m -> mainViewModel.setRingerMode(m) }
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = theme.description,
                            style = MaterialTheme.typography.bodyLarge
                        )
                        if (theme.conceptTheme) {
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "Note: Concept editions are unofficial futuristic design concepts created for VOLUME OS.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.secondary
                            )
                        }
                    }
                }
            }

            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Button(
                        onClick = { mainViewModel.applyTheme(theme, startOverlayIfPermitted = true) },
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.fillMaxWidth().height(52.dp).testTag("detail_apply_button")
                    ) {
                        Text(if (activeTheme.id == theme.id) "Currently Active Theme" else "Apply Theme")
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                        FilledTonalButton(
                            onClick = { onOpenOpacityEditor(theme.id) },
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Rounded.Opacity, contentDescription = null)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Opacity & Glass")
                        }
                        FilledTonalButton(
                            onClick = { onOpenLivePreview(theme.id) },
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Rounded.Fullscreen, contentDescription = null)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Live Preview")
                        }
                    }
                    OutlinedButton(
                        onClick = { onCustomizeInStudio(theme) },
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Open Copy in Theme Creator Studio")
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LivePreviewScreen(
    theme: VolumeTheme,
    mainViewModel: MainViewModel,
    onBack: () -> Unit
) {
    val volumeSnapshot by mainViewModel.volumeSnapshot.collectAsStateWithLifecycle()
    val settings by mainViewModel.settings.collectAsStateWithLifecycle()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Live Preview • ${theme.name}") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(24.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                VolumePanelPreview(
                    theme = theme,
                    volumeSnapshot = volumeSnapshot,
                    animationsEnabled = settings.animationsEnabled,
                    onStreamFractionChange = { s, f -> mainViewModel.setStreamFraction(s, f) },
                    onToggleMute = { s -> mainViewModel.toggleMute(s) },
                    onSelectRingerMode = { m -> mainViewModel.setRingerMode(m) }
                )
                Spacer(modifier = Modifier.height(20.dp))
                Text(
                    text = "Drag any slider above to adjust real Android device volume in real time.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(14.dp))
                Button(onClick = { mainViewModel.applyTheme(theme, true) }) {
                    Text("Apply This Theme")
                }
            }
        }
    }
}
