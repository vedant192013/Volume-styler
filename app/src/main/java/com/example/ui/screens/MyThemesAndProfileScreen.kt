package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CloudUpload
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.FileUpload
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.PrimaryScrollableTabRow
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.example.R
import com.example.data.firebase.signOutFromVolumeOs
import com.example.data.model.ThemeFolder
import com.example.data.model.VolumeSnapshot
import com.example.data.model.VolumeTheme
import com.example.ui.components.GlassSurfaceCard
import com.example.ui.components.GoogleSignInButton
import com.example.ui.components.VolumeOsAmbientBackground
import com.example.ui.components.VolumePanelPreview
import com.example.ui.viewmodel.CloudUiState
import com.example.ui.viewmodel.CloudViewModel
import com.example.ui.viewmodel.MainViewModel
import com.google.firebase.auth.FirebaseUser
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MyThemesScreen(
    mainViewModel: MainViewModel,
    cloudViewModel: CloudViewModel?,
    currentUser: FirebaseUser?,
    onAuthSuccess: () -> Unit,
    onOpenStudioWithTheme: (VolumeTheme) -> Unit,
    onCreateNewTheme: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val volumeSnapshot by mainViewModel.volumeSnapshot.collectAsStateWithLifecycle()
    val settings by mainViewModel.settings.collectAsStateWithLifecycle()
    val localThemes by mainViewModel.localThemes.collectAsStateWithLifecycle()
    val localFavIds by mainViewModel.localFavoriteIds.collectAsStateWithLifecycle()
    val allBuiltIn by mainViewModel.allBuiltInThemesResolved.collectAsStateWithLifecycle()

    val cloudPersonalState = cloudViewModel?.personalThemes?.collectAsStateWithLifecycle()?.value
    val cloudPersonal = (cloudPersonalState as? CloudUiState.Success)?.data ?: emptyList()
    val cloudFavorites = (cloudViewModel?.favorites?.collectAsStateWithLifecycle()?.value as? CloudUiState.Success)?.data ?: emptyList()
    val cloudDownloads = (cloudViewModel?.downloads?.collectAsStateWithLifecycle()?.value as? CloudUiState.Success)?.data ?: emptyList()
    val cachedCommunity = cloudViewModel?.cachedCommunityThemes?.collectAsStateWithLifecycle()?.value ?: emptyList()

    val favThemes = remember(allBuiltIn, localThemes, cloudPersonal, cloudDownloads, cachedCommunity, localFavIds, cloudFavorites) {
        val cloudFavIds = cloudFavorites.map { it.themeId }
        val combinedIds = (localFavIds + cloudFavIds).distinct()
        val extraCloudThemes = (cloudPersonal.map { it.toVolumeTheme() } +
            cloudDownloads.map { it.toVolumeTheme() } +
            cachedCommunity.map { it.toVolumeTheme() })
        combinedIds.mapNotNull { id ->
            allBuiltIn.firstOrNull { it.id == id }
                ?: localThemes.firstOrNull { it.id == id }
                ?: extraCloudThemes.firstOrNull { it.id == id }
        }
    }

    var selectedTab by remember { mutableIntStateOf(0) }
    val tabs = listOf("My Drafts", "Saved", "Published", "Favorites", "Downloaded")

    var pendingExportTheme by remember { mutableStateOf<VolumeTheme?>(null) }

    val exportLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        val theme = pendingExportTheme ?: return@rememberLauncherForActivityResult
        if (uri != null) {
            scope.launch {
                try {
                    val json = mainViewModel.exportThemeJson(theme)
                    context.contentResolver.openOutputStream(uri)?.bufferedWriter()?.use { it.write(json) }
                    mainViewModel.showBanner("Exported '${theme.name}' JSON")
                } catch (_: Exception) {
                    mainViewModel.showBanner("Could not write theme export file")
                }
            }
        }
    }

    val importLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            try {
                val json = context.contentResolver.openInputStream(uri)?.bufferedReader()?.readText().orEmpty()
                mainViewModel.importThemeJson(json)
            } catch (_: Exception) {
                mainViewModel.showBanner("Failed to read theme JSON")
            }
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
                            Text("Library", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                            Text("Saved themes, drafts & favorites", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                        }
                    },
                    actions = {
                        IconButton(onClick = { importLauncher.launch(arrayOf("application/json", "text/plain")) }) {
                            Icon(Icons.Rounded.FileUpload, contentDescription = "Import Theme JSON")
                        }
                        IconButton(onClick = onCreateNewTheme) {
                            Icon(Icons.Rounded.Add, contentDescription = "New Theme in Studio")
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
            PrimaryScrollableTabRow(selectedTabIndex = selectedTab, edgePadding = 12.dp) {
                tabs.forEachIndexed { idx, title ->
                    Tab(
                        selected = selectedTab == idx,
                        onClick = { selectedTab = idx },
                        text = { Text(title, maxLines = 1) }
                    )
                }
            }

            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                if (currentUser == null) {
                    item {
                        Card(
                            shape = RoundedCornerShape(20.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                        ) {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text("Cloud Library Sync (Optional)", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                Text(
                                    "Your local custom themes and favorites are saved on-device. Sign in with Google to sync across devices.",
                                    style = MaterialTheme.typography.bodySmall,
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
                }

                when (selectedTab) {
                    0 -> { // My Drafts
                        val cloudDrafts = cloudPersonal.filter { it.folder == ThemeFolder.DRAFT.name }
                        val itemsList = cloudDrafts.map { it.toVolumeTheme() to it.id }
                        if (itemsList.isEmpty()) {
                            item {
                                EmptyLibraryCard("No cloud drafts yet", "Save drafts from Theme Studio to edit them anytime.", onCreateNewTheme)
                            }
                        }
                        items(itemsList, key = { "draft_${it.second}" }) { (theme, docId) ->
                            LibraryThemeCard(
                                theme = theme,
                                badgeText = "CLOUD DRAFT",
                                volumeSnapshot = volumeSnapshot,
                                animationsEnabled = settings.animationsEnabled,
                                onApply = { mainViewModel.applyTheme(theme, true) },
                                onEdit = { onOpenStudioWithTheme(theme) },
                                onExportJson = {
                                    pendingExportTheme = theme
                                    exportLauncher.launch("${theme.name.replace(' ', '_')}.json")
                                },
                                onSyncCloud = null,
                                onDelete = { cloudViewModel?.deletePersonalTheme(docId) }
                            )
                        }
                    }
                    1 -> { // My Saved (Cloud SAVED + Local themes)
                        val cloudSaved = cloudPersonal.filter { it.folder == ThemeFolder.SAVED.name }
                        if (cloudSaved.isEmpty() && localThemes.isEmpty()) {
                            item {
                                EmptyLibraryCard("No saved custom themes", "Create or import a theme in Studio to see it here.", onCreateNewTheme)
                            }
                        }
                        items(cloudSaved, key = { "cs_${it.id}" }) { dto ->
                            val vt = dto.toVolumeTheme()
                            LibraryThemeCard(
                                theme = vt,
                                badgeText = "CLOUD SAVED",
                                volumeSnapshot = volumeSnapshot,
                                animationsEnabled = settings.animationsEnabled,
                                onApply = { mainViewModel.applyTheme(vt, true) },
                                onEdit = { onOpenStudioWithTheme(vt) },
                                onExportJson = {
                                    pendingExportTheme = vt
                                    exportLauncher.launch("${vt.name.replace(' ', '_')}.json")
                                },
                                onSyncCloud = null,
                                onDelete = { cloudViewModel?.deletePersonalTheme(dto.id) }
                            )
                        }
                        items(localThemes, key = { "local_${it.id}" }) { lt ->
                            LibraryThemeCard(
                                theme = lt,
                                badgeText = "LOCAL",
                                volumeSnapshot = volumeSnapshot,
                                animationsEnabled = settings.animationsEnabled,
                                onApply = { mainViewModel.applyTheme(lt, true) },
                                onEdit = { onOpenStudioWithTheme(lt) },
                                onExportJson = {
                                    pendingExportTheme = lt
                                    exportLauncher.launch("${lt.name.replace(' ', '_')}.json")
                                },
                                onSyncCloud = if (cloudViewModel != null) {
                                    { cloudViewModel.savePersonalThemeToCloud(lt, ThemeFolder.SAVED) }
                                } else null,
                                onDelete = { mainViewModel.deleteLocalTheme(lt.id) }
                            )
                        }
                    }
                    2 -> { // Published
                        val published = cloudPersonal.filter { it.folder == ThemeFolder.PUBLISHED.name }
                        if (published.isEmpty()) {
                            item {
                                EmptyLibraryCard("No published themes yet", "Open Theme Studio and tap Publish to share with the community.", onCreateNewTheme)
                            }
                        }
                        items(published, key = { "pub_${it.id}" }) { dto ->
                            val vt = dto.toVolumeTheme()
                            LibraryThemeCard(
                                theme = vt,
                                badgeText = "PUBLISHED",
                                volumeSnapshot = volumeSnapshot,
                                animationsEnabled = settings.animationsEnabled,
                                onApply = { mainViewModel.applyTheme(vt, true) },
                                onEdit = { onOpenStudioWithTheme(vt) },
                                onExportJson = {
                                    pendingExportTheme = vt
                                    exportLauncher.launch("${vt.name.replace(' ', '_')}.json")
                                },
                                onSyncCloud = null,
                                onDelete = {
                                    cloudViewModel?.deletePersonalTheme(dto.id)
                                    dto.publishedThemeId?.let { cloudViewModel?.deleteCommunityTheme(it) }
                                }
                            )
                        }
                    }
                    3 -> { // Favorites (local + cloud)
                        if (favThemes.isEmpty()) {
                            item {
                                EmptyLibraryCard("No favorite themes yet", "Tap the heart icon on any theme in Theme Store or Community.", onCreateNewTheme)
                            }
                        }
                        items(favThemes, key = { "fav_${it.id}" }) { fav ->
                            LibraryThemeCard(
                                theme = fav,
                                badgeText = "FAVORITE",
                                volumeSnapshot = volumeSnapshot,
                                animationsEnabled = settings.animationsEnabled,
                                onApply = { mainViewModel.applyTheme(fav, true) },
                                onEdit = { onOpenStudioWithTheme(fav) },
                                onExportJson = {
                                    pendingExportTheme = fav
                                    exportLauncher.launch("${fav.name.replace(' ', '_')}.json")
                                },
                                onSyncCloud = null,
                                onDelete = {
                                    if (localFavIds.contains(fav.id)) {
                                        mainViewModel.toggleLocalFavorite(fav.id)
                                    }
                                    if (cloudFavorites.any { it.themeId == fav.id }) {
                                        cloudViewModel?.toggleFavorite(fav, currentlyFavorite = true)
                                    }
                                }
                            )
                        }
                    }
                    4 -> { // Downloaded
                        if (cloudDownloads.isEmpty()) {
                            item {
                                EmptyLibraryCard("No downloaded community themes", "Browse the Community Store to download designs created by others.", onCreateNewTheme)
                            }
                        }
                        items(cloudDownloads, key = { "dl_${it.id}" }) { dl ->
                            val vt = dl.toVolumeTheme()
                            LibraryThemeCard(
                                theme = vt,
                                badgeText = "BY ${dl.creatorUsername.uppercase()}",
                                volumeSnapshot = volumeSnapshot,
                                animationsEnabled = settings.animationsEnabled,
                                onApply = { mainViewModel.applyTheme(vt, true) },
                                onEdit = { onOpenStudioWithTheme(vt) },
                                onExportJson = {
                                    pendingExportTheme = vt
                                    exportLauncher.launch("${vt.name.replace(' ', '_')}.json")
                                },
                                onSyncCloud = null,
                                onDelete = { cloudViewModel?.deleteDownload(dl.id) }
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
private fun EmptyLibraryCard(title: String, subtitle: String, onAction: () -> Unit) {
    Card(
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Button(onClick = onAction) { Text("Open Theme Studio") }
        }
    }
}

@Composable
private fun LibraryThemeCard(
    theme: VolumeTheme,
    badgeText: String,
    volumeSnapshot: VolumeSnapshot,
    animationsEnabled: Boolean,
    onApply: () -> Unit,
    onEdit: () -> Unit,
    onExportJson: () -> Unit,
    onSyncCloud: (() -> Unit)?,
    onDelete: () -> Unit
) {
    val context = LocalContext.current
    Card(
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(modifier = Modifier.width(114.dp), contentAlignment = Alignment.Center) {
                VolumePanelPreview(
                    theme = theme,
                    volumeSnapshot = volumeSnapshot,
                    compactPreviewOnly = true,
                    animationsEnabled = animationsEnabled,
                    onStreamFractionChange = { _, _ -> },
                    onToggleMute = {},
                    onSelectRingerMode = {}
                )
            }
            Spacer(modifier = Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(badgeText, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                Text(
                    text = theme.name,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                    Button(onClick = onApply, shape = RoundedCornerShape(12.dp)) {
                        Text("Apply")
                    }
                    IconButton(onClick = onEdit) {
                        Icon(Icons.Rounded.Edit, contentDescription = "Edit in Studio")
                    }
                    IconButton(onClick = onExportJson) {
                        Icon(Icons.Rounded.Download, contentDescription = "Export JSON")
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp), verticalAlignment = Alignment.CenterVertically) {
                    if (onSyncCloud != null) {
                        IconButton(onClick = onSyncCloud) {
                            Icon(Icons.Rounded.CloudUpload, contentDescription = "Sync to Cloud")
                        }
                    }
                    IconButton(onClick = {
                        val shareIntent = Intent(Intent.ACTION_SEND).apply {
                            type = "text/plain"
                            putExtra(Intent.EXTRA_SUBJECT, "VOLUME OS Theme: ${theme.name}")
                            putExtra(Intent.EXTRA_TEXT, "VOLUME OS Theme '${theme.name}' (${theme.category.label}) — Primary Accent ${theme.config.sliderFillHex}")
                        }
                        context.startActivity(Intent.createChooser(shareIntent, "Share Theme"))
                    }) {
                        Icon(Icons.Rounded.Share, contentDescription = "Share theme")
                    }
                    IconButton(onClick = onDelete) {
                        Icon(Icons.Rounded.Delete, contentDescription = "Remove theme", tint = MaterialTheme.colorScheme.error)
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UserProfileScreen(
    mainViewModel: MainViewModel,
    cloudViewModel: CloudViewModel?,
    currentUser: FirebaseUser?,
    onBack: (() -> Unit)? = null,
    onOpenSettings: (() -> Unit)? = null,
    onOpenPermissions: (() -> Unit)? = null,
    onAuthSuccess: () -> Unit,
    onSignedOut: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    val profileState = cloudViewModel?.userProfile?.collectAsStateWithLifecycle()?.value
    val profileDto = (profileState as? CloudUiState.Success)?.data
    val personalCount = (cloudViewModel?.personalThemes?.collectAsStateWithLifecycle()?.value as? CloudUiState.Success)?.data?.size ?: 0
    val downloadsCount = (cloudViewModel?.downloads?.collectAsStateWithLifecycle()?.value as? CloudUiState.Success)?.data?.size ?: 0
    val favCount = (cloudViewModel?.favorites?.collectAsStateWithLifecycle()?.value as? CloudUiState.Success)?.data?.size ?: 0

    var usernameInput by remember(profileDto?.username, currentUser?.displayName) {
        mutableStateOf(profileDto?.username ?: currentUser?.displayName ?: "VOLUME OS Creator")
    }
    var bioInput by remember(profileDto?.bio) {
        mutableStateOf(profileDto?.bio ?: "Customizing volume panels with VOLUME OS")
    }
    val savedAvatarPath by mainViewModel.savedAvatarPath.collectAsStateWithLifecycle()
    val savedAvatarFile = remember(savedAvatarPath) {
        savedAvatarPath?.let { java.io.File(it) }?.takeIf { it.exists() }
    }
    val appSettings by mainViewModel.settings.collectAsStateWithLifecycle()
    var showDeleteDialog by remember { mutableStateOf(false) }
    var showAppThemeDialog by remember { mutableStateOf(false) }

    // Zero-permission Android Photo Picker
    val photoPickerLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            mainViewModel.updateAvatarFromPicker(uri)
        }
    }

    val exportCloudLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        if (uri != null && cloudViewModel != null) {
            scope.launch {
                val res = cloudViewModel.exportCloudDataJson()
                res.fold(
                    onSuccess = { json ->
                        context.contentResolver.openOutputStream(uri)?.bufferedWriter()?.use { it.write(json) }
                        mainViewModel.showBanner("Cloud account data exported")
                    },
                    onFailure = { mainViewModel.showBanner(it.message ?: "Export failed") }
                )
            }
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
                            Text("Account", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                            Text("Cloud profile, settings & app information", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                        }
                    },
                    navigationIcon = {
                        if (onBack != null) {
                            IconButton(onClick = onBack) {
                                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                            }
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
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        if (savedAvatarFile != null) {
                            AsyncImage(
                                model = savedAvatarFile,
                                contentDescription = "Selected avatar",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.size(88.dp).clip(CircleShape)
                            )
                        } else if (currentUser?.photoUrl != null) {
                            AsyncImage(
                                model = currentUser.photoUrl,
                                contentDescription = "Account avatar",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.size(88.dp).clip(CircleShape)
                            )
                        } else {
                            Image(
                                painter = painterResource(id = R.drawable.img_default_avatar),
                                contentDescription = "Default creator avatar",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.size(88.dp).clip(CircleShape)
                            )
                        }

                        OutlinedButton(
                            onClick = {
                                photoPickerLauncher.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                )
                            }
                        ) {
                            Icon(Icons.Rounded.PhotoLibrary, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Choose Avatar Photo")
                        }

                        if (currentUser != null) {
                            Text(
                                text = profileDto?.username ?: currentUser.displayName ?: "Creator",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = currentUser.email ?: "Google Account Connected",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = "Firebase UID: ${currentUser.uid.take(12)}...",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                        } else {
                            Text("Guest Mode Active", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                            Text(
                                "Sign in with Google to unlock personal cloud sync, backups, and Community Store publishing.",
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
            }

            if (currentUser != null && cloudViewModel != null) {
                item {
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                        ProfileStatTile("Cloud Themes", personalCount.toString(), Modifier.weight(1f))
                        ProfileStatTile("Favorites", favCount.toString(), Modifier.weight(1f))
                        ProfileStatTile("Downloads", downloadsCount.toString(), Modifier.weight(1f))
                    }
                }

                item {
                    Card(
                        shape = RoundedCornerShape(22.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text("Edit Public Creator Profile", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            OutlinedTextField(
                                value = usernameInput,
                                onValueChange = { usernameInput = it },
                                label = { Text("Creator Username") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                            OutlinedTextField(
                                value = bioInput,
                                onValueChange = { bioInput = it },
                                label = { Text("Bio") },
                                modifier = Modifier.fillMaxWidth()
                            )
                            Button(
                                onClick = { cloudViewModel.updateProfile(usernameInput, bioInput) },
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(14.dp)
                            ) {
                                Text("Save Profile Changes")
                            }
                        }
                    }
                }

                item {
                    Card(
                        shape = RoundedCornerShape(22.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text("Account & Data Ownership", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            OutlinedButton(
                                onClick = { exportCloudLauncher.launch("volume_os_cloud_export.json") },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Icon(Icons.Rounded.Download, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Export My Cloud Data (JSON)")
                            }
                            OutlinedButton(
                                onClick = {
                                    signOutFromVolumeOs(credentialManager, scope) {
                                        onSignedOut()
                                    }
                                },
                                modifier = Modifier.fillMaxWidth().testTag("sign_out_button")
                            ) {
                                Icon(Icons.AutoMirrored.Rounded.Logout, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Sign Out")
                            }
                            OutlinedButton(
                                onClick = { showDeleteDialog = true },
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Icon(Icons.Rounded.Delete, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Delete Account & Cloud Data")
                            }
                        }
                    }
                }
            }

            if (onOpenSettings != null || onOpenPermissions != null) {
                item {
                    GlassSurfaceCard(
                        modifier = Modifier.fillMaxWidth(),
                        cornerRadius = 22.dp
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text("App Controls", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            OutlinedButton(
                                onClick = { showAppThemeDialog = true },
                                modifier = Modifier.fillMaxWidth().testTag("account_app_theme_button"),
                                shape = RoundedCornerShape(14.dp)
                            ) {
                                Icon(Icons.Rounded.Palette, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Change App Theme & Color")
                            }
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                if (onOpenSettings != null) {
                                    OutlinedButton(
                                        onClick = onOpenSettings,
                                        modifier = Modifier.weight(1f),
                                        shape = RoundedCornerShape(14.dp)
                                    ) {
                                        Icon(Icons.Rounded.Settings, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("Settings")
                                    }
                                }
                                if (onOpenPermissions != null) {
                                    OutlinedButton(
                                        onClick = onOpenPermissions,
                                        modifier = Modifier.weight(1f),
                                        shape = RoundedCornerShape(14.dp)
                                    ) {
                                        Icon(Icons.Rounded.Security, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("Permissions")
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // App Information section embedded inside Account as requested
            item {
                GlassSurfaceCard(
                    modifier = Modifier.fillMaxWidth().testTag("account_app_information"),
                    cornerRadius = 22.dp
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Info,
                                contentDescription = "App Information",
                                tint = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = "App Information",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Text(
                            text = "VOLUME OS — Ultimate Volume Customizer",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = "Version 1.0 • com.vedu.volumeos • Target SDK 36 (Android 16)",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = "Built with Jetpack Compose, Material 3, real Android AudioManager controls, 36+ OS-inspired & concept volume themes, 4-side RGB Edge Lighting, 10 home screen widgets, universal OEM permission diagnostics, and Firebase Cloud sync.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "Privacy & Play Policy Commitment",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "• Privacy-first optional volume key listener — intercepts only Volume Up/Down keys (never reads screen content).",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = "• Zero broad storage permissions — uses Android Photo Picker & Storage Access Framework.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = "• Zero-trust Firebase security rules — your private library & email stay isolated under your UID.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
        }
    }

    if (showDeleteDialog && cloudViewModel != null) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = { Text("Delete Account Permanently?") },
            text = {
                Text("This permanently deletes your private profile, saved cloud themes, favorites, and Firebase account. Local device settings remain unaffected.")
            },
            confirmButton = {
                Button(
                    onClick = {
                        showDeleteDialog = false
                        cloudViewModel.deleteAccount { onSignedOut() }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) {
                    Text("Delete Forever")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = false }) { Text("Cancel") }
            }
        )
    }

    if (showAppThemeDialog) {
        AppThemeAndColorDialog(
            settings = appSettings,
            onUpdateSettings = { transform -> mainViewModel.updateSettings(transform) },
            onDismiss = { showAppThemeDialog = false }
        )
    }
}

@Composable
private fun ProfileStatTile(label: String, value: String, modifier: Modifier = Modifier) {
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(value, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
            Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}
