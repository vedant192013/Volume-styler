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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.CloudOff
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.StarBorder
import androidx.compose.material.icons.rounded.ThumbUp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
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
import com.example.data.model.CommunityThemeDto
import com.example.data.model.ThemeCategory
import com.example.data.model.VolumeSnapshot
import com.example.ui.components.GoogleSignInButton
import com.example.ui.components.VolumeOsAmbientBackground
import com.example.ui.components.VolumePanelPreview
import com.example.ui.theme.SolarAmber
import com.example.ui.viewmodel.CloudUiState
import com.example.ui.viewmodel.CloudViewModel
import com.example.ui.viewmodel.MainViewModel
import com.google.firebase.auth.FirebaseUser
import java.util.Locale

private enum class CommunitySort(val label: String) {
    EXPLORE("Explore"),
    TRENDING("Trending"),
    LATEST("Latest"),
    POPULAR("Popular")
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CommunityScreen(
    mainViewModel: MainViewModel,
    cloudViewModel: CloudViewModel?,
    currentUser: FirebaseUser?,
    onAuthSuccess: () -> Unit,
    onOpenStudio: () -> Unit
) {
    val volumeSnapshot by mainViewModel.volumeSnapshot.collectAsStateWithLifecycle()
    val settings by mainViewModel.settings.collectAsStateWithLifecycle()

    var searchQuery by remember { mutableStateOf("") }
    var selectedSort by remember { mutableStateOf(CommunitySort.EXPLORE) }
    var selectedCategory by remember { mutableStateOf<ThemeCategory?>(null) }

    var ratingTarget by remember { mutableStateOf<CommunityThemeDto?>(null) }
    var selectedStars by remember { mutableIntStateOf(5) }
    var reportTarget by remember { mutableStateOf<CommunityThemeDto?>(null) }
    var reportReason by remember { mutableStateOf("Inappropriate or broken theme") }

    val cloudState = cloudViewModel?.communityThemes?.collectAsStateWithLifecycle()?.value
    val cachedThemes = cloudViewModel?.cachedCommunityThemes?.collectAsStateWithLifecycle()?.value ?: emptyList()
    val favoritesState = cloudViewModel?.favorites?.collectAsStateWithLifecycle()?.value
    val favoriteIds = remember(favoritesState) {
        (favoritesState as? CloudUiState.Success)?.data?.map { it.themeId }?.toSet() ?: emptySet()
    }
    val selectedCreator = cloudViewModel?.selectedCreatorProfile?.collectAsStateWithLifecycle()?.value

    val rawThemes: List<CommunityThemeDto> = when (cloudState) {
        is CloudUiState.Success -> cloudState.data
        is CloudUiState.Error -> cachedThemes
        is CloudUiState.Loading -> cachedThemes
        null -> cachedThemes
    }

    val filteredThemes = remember(rawThemes, searchQuery, selectedSort, selectedCategory) {
        val q = searchQuery.trim()
        val matched = rawThemes.filter { dto ->
            val catOk = selectedCategory == null || dto.category == selectedCategory?.name
            val qOk = q.isBlank() ||
                dto.themeName.contains(q, ignoreCase = true) ||
                dto.creatorUsername.contains(q, ignoreCase = true) ||
                dto.description.contains(q, ignoreCase = true)
            catOk && qOk
        }
        when (selectedSort) {
            CommunitySort.EXPLORE -> matched.sortedByDescending { it.likes + it.downloads }
            CommunitySort.TRENDING -> matched.sortedByDescending { (it.likes * 2L) + it.downloads + it.ratingSum }
            CommunitySort.LATEST -> matched.sortedByDescending { it.createdAt?.seconds ?: 0L }
            CommunitySort.POPULAR -> matched.sortedByDescending { it.downloads }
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
                            Text("Store", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                            Text("Community volume styles from creators", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                        }
                    },
                    actions = {
                        if (currentUser != null) {
                            TextButton(onClick = onOpenStudio) {
                                Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Publish")
                            }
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
                placeholder = { Text("Search creator, theme name, style...") },
                leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = "Search community") },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { searchQuery = "" }) {
                            Icon(Icons.Rounded.Close, contentDescription = "Clear")
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 6.dp)
                    .testTag("community_search")
            )

            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(CommunitySort.entries) { sort ->
                    FilterChip(
                        selected = selectedSort == sort,
                        onClick = { selectedSort = sort },
                        label = { Text(sort.label) }
                    )
                }
            }

            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                item {
                    FilterChip(
                        selected = selectedCategory == null,
                        onClick = { selectedCategory = null },
                        label = { Text("All Categories") }
                    )
                }
                items(ThemeCategory.entries) { cat ->
                    FilterChip(
                        selected = selectedCategory == cat,
                        onClick = { selectedCategory = cat },
                        label = { Text(cat.label) }
                    )
                }
            }

            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                if (cloudViewModel == null || currentUser == null) {
                    item {
                        Card(
                            shape = RoundedCornerShape(22.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                        ) {
                            Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Text(
                                    text = "Sign in to explore & share Community Themes",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "Live community feeds, downloads, ratings, and publishing are secured by Google Sign-In + Firebase Firestore.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                GoogleSignInButton(
                                    onAuthSuccess = onAuthSuccess,
                                    onAuthError = { mainViewModel.showBanner(it) },
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                        }
                    }
                } else if (cloudState is CloudUiState.Loading && rawThemes.isEmpty()) {
                    item {
                        Box(modifier = Modifier.fillMaxWidth().padding(32.dp), contentAlignment = Alignment.Center) {
                            CircularProgressIndicator()
                        }
                    }
                } else if (cloudState is CloudUiState.Error) {
                    item {
                        Card(
                            shape = RoundedCornerShape(18.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer)
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Icon(Icons.Rounded.CloudOff, contentDescription = null)
                                Text(
                                    text = if (cachedThemes.isNotEmpty()) {
                                        "Offline mode: showing ${cachedThemes.size} cached community themes."
                                    } else {
                                        cloudState.message
                                    },
                                    style = MaterialTheme.typography.bodyMedium
                                )
                            }
                        }
                    }
                }

                if (cloudViewModel != null && cloudState is CloudUiState.Success && filteredThemes.isEmpty()) {
                    item {
                        Card(
                            shape = RoundedCornerShape(22.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                        ) {
                            Column(
                                modifier = Modifier.fillMaxWidth().padding(24.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Text(
                                    text = "No community themes match your filter yet",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "Be the first creator to publish your custom design from Theme Studio!",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Button(onClick = onOpenStudio) {
                                    Text("Create & Publish in Studio")
                                }
                            }
                        }
                    }
                }

                items(filteredThemes, key = { it.id }) { dto ->
                    CommunityThemeCard(
                        dto = dto,
                        volumeSnapshot = volumeSnapshot,
                        animationsEnabled = settings.animationsEnabled,
                        isFavorite = favoriteIds.contains(dto.id),
                        isOwnTheme = currentUser?.uid == dto.creatorId,
                        onCreatorClick = {
                            if (cloudViewModel != null) {
                                cloudViewModel.loadCreatorProfile(dto.creatorId)
                            } else {
                                mainViewModel.showBanner("Sign in with Google to view creator profiles.")
                            }
                        },
                        onDownloadAndApply = {
                            if (cloudViewModel != null) {
                                cloudViewModel.downloadCommunityTheme(dto) { volumeTheme ->
                                    mainViewModel.applyTheme(volumeTheme, true)
                                }
                            } else {
                                mainViewModel.applyTheme(dto.toVolumeTheme(), true)
                            }
                        },
                        onToggleLike = {
                            if (cloudViewModel != null) {
                                cloudViewModel.toggleLike(dto.id)
                            } else {
                                mainViewModel.showBanner("Sign in with Google to like community themes.")
                            }
                        },
                        onToggleFavorite = {
                            if (cloudViewModel != null) {
                                cloudViewModel.toggleFavorite(dto.toVolumeTheme(), favoriteIds.contains(dto.id))
                            } else {
                                mainViewModel.toggleLocalFavorite(dto.id)
                                mainViewModel.showBanner("Saved locally. Sign in to sync favorites.")
                            }
                        },
                        onOpenRate = {
                            if (cloudViewModel != null) {
                                selectedStars = 5
                                ratingTarget = dto
                            } else {
                                mainViewModel.showBanner("Sign in with Google to rate community themes.")
                            }
                        },
                        onOpenReport = {
                            if (cloudViewModel != null) {
                                reportReason = "Broken layout or misleading title"
                                reportTarget = dto
                            } else {
                                mainViewModel.showBanner("Sign in with Google to report themes.")
                            }
                        },
                        onDeleteOwn = { cloudViewModel?.deleteCommunityTheme(dto.id) }
                    )
                }
            }
        }
        }
    }

    if (ratingTarget != null) {
        val target = ratingTarget!!
        AlertDialog(
            onDismissRequest = { ratingTarget = null },
            title = { Text("Rate ${target.themeName}") },
            text = {
                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                    Text("Tap a star rating (1–5)", style = MaterialTheme.typography.bodyMedium)
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        for (star in 1..5) {
                            IconButton(onClick = { selectedStars = star }) {
                                Icon(
                                    imageVector = if (star <= selectedStars) Icons.Rounded.Star else Icons.Rounded.StarBorder,
                                    contentDescription = "$star stars",
                                    tint = SolarAmber,
                                    modifier = Modifier.size(32.dp)
                                )
                            }
                        }
                    }
                }
            },
            confirmButton = {
                Button(onClick = {
                    cloudViewModel?.rateTheme(target.id, selectedStars)
                    ratingTarget = null
                }) { Text("Submit Rating") }
            },
            dismissButton = {
                TextButton(onClick = { ratingTarget = null }) { Text("Cancel") }
            }
        )
    }

    if (reportTarget != null) {
        val target = reportTarget!!
        AlertDialog(
            onDismissRequest = { reportTarget = null },
            title = { Text("Report ${target.themeName}") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Help keep the VOLUME OS community safe and readable.", style = MaterialTheme.typography.bodyMedium)
                    OutlinedTextField(
                        value = reportReason,
                        onValueChange = { reportReason = it },
                        label = { Text("Reason") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(onClick = {
                    cloudViewModel?.reportTheme(target.id, reportReason)
                    reportTarget = null
                }) { Text("Send Report") }
            },
            dismissButton = {
                TextButton(onClick = { reportTarget = null }) { Text("Cancel") }
            }
        )
    }

    if (selectedCreator != null) {
        AlertDialog(
            onDismissRequest = { cloudViewModel?.clearCreatorProfile() },
            title = { Text(selectedCreator.username) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = selectedCreator.bio ?: "VOLUME OS Theme Creator",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Text(
                        text = "Published themes: ${selectedCreator.publishedCount}",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = { cloudViewModel?.clearCreatorProfile() }) { Text("Close") }
            }
        )
    }
}

@Composable
private fun CommunityThemeCard(
    dto: CommunityThemeDto,
    volumeSnapshot: VolumeSnapshot,
    animationsEnabled: Boolean,
    isFavorite: Boolean,
    isOwnTheme: Boolean,
    onCreatorClick: () -> Unit,
    onDownloadAndApply: () -> Unit,
    onToggleLike: () -> Unit,
    onToggleFavorite: () -> Unit,
    onOpenRate: () -> Unit,
    onOpenReport: () -> Unit,
    onDeleteOwn: () -> Unit
) {
    val previewTheme = remember(dto) { dto.toVolumeTheme() }
    Card(
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(modifier = Modifier.width(120.dp), contentAlignment = Alignment.Center) {
                    VolumePanelPreview(
                        theme = previewTheme,
                        volumeSnapshot = volumeSnapshot,
                        compactPreviewOnly = true,
                        animationsEnabled = animationsEnabled,
                        onStreamFractionChange = { _, _ -> },
                        onToggleMute = {},
                        onSelectRingerMode = {}
                    )
                }
                Spacer(modifier = Modifier.width(14.dp))
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = dto.themeName,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        modifier = Modifier.clip(RoundedCornerShape(8.dp)).clickable(onClick = onCreatorClick)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(Icons.Rounded.Person, contentDescription = null, modifier = Modifier.size(13.dp))
                            Text(dto.creatorUsername, style = MaterialTheme.typography.labelSmall)
                        }
                    }
                    if (dto.description.isNotBlank()) {
                        Text(
                            text = dto.description,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text("↓ ${dto.downloads}", style = MaterialTheme.typography.labelSmall)
                        Text("♥ ${dto.likes}", style = MaterialTheme.typography.labelSmall)
                        val ratingText = if (dto.ratingCount > 0L) {
                            String.format(Locale.US, "%.1f (%d)", dto.averageRating, dto.ratingCount)
                        } else {
                            "New"
                        }
                        Text("★ $ratingText", style = MaterialTheme.typography.labelSmall, color = SolarAmber)
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Button(
                    onClick = onDownloadAndApply,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Rounded.Download, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Download & Apply")
                }
                IconButton(onClick = onToggleLike) {
                    Icon(Icons.Rounded.ThumbUp, contentDescription = "Like theme")
                }
                IconButton(onClick = onToggleFavorite) {
                    Icon(
                        imageVector = if (isFavorite) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                        contentDescription = "Favorite community theme",
                        tint = if (isFavorite) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                IconButton(onClick = onOpenRate) {
                    Icon(Icons.Rounded.Star, contentDescription = "Rate theme", tint = SolarAmber)
                }
                if (isOwnTheme) {
                    IconButton(onClick = onDeleteOwn) {
                        Icon(Icons.Rounded.Delete, contentDescription = "Delete published theme", tint = MaterialTheme.colorScheme.error)
                    }
                } else {
                    IconButton(onClick = onOpenReport) {
                        Icon(Icons.Rounded.Flag, contentDescription = "Report theme")
                    }
                }
            }
        }
    }
}
