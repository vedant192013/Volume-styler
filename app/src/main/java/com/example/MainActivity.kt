package com.example

import android.media.AudioManager
import android.os.Bundle
import android.provider.Settings
import android.view.KeyEvent
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.core.content.ContextCompat
import androidx.compose.foundation.border
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CollectionsBookmark
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.data.audio.VolumeController
import com.example.data.firebase.CloudThemeRepository
import com.example.data.firebase.attemptAutoSignIn
import com.example.data.firebase.authStateFlow
import com.example.data.firebase.configureAppCheck
import com.example.data.local.LocalPreferencesRepository
import com.example.data.model.AppSettings
import com.example.data.model.AppThemeMode
import com.example.data.model.BuiltinThemes
import com.example.data.permissions.PermissionManager
import com.example.ui.screens.AboutScreen
import com.example.ui.screens.BackgroundAppearanceEditorScreen
import com.example.ui.screens.CommunityScreen
import com.example.ui.screens.HomeDashboardScreen
import com.example.ui.screens.LivePreviewScreen
import com.example.ui.screens.MyThemesScreen
import com.example.ui.screens.PermissionCenterScreen
import com.example.ui.screens.PermissionOnboardingScreen
import com.example.ui.screens.RgbLightingStudioScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.ThemeDetailScreen
import com.example.ui.screens.ThemeStoreScreen
import com.example.ui.screens.ThemeStudioScreen
import com.example.ui.screens.UserProfileScreen
import com.example.ui.screens.WelcomeAuthScreen
import com.example.ui.screens.WidgetGalleryScreen
import com.example.ui.theme.VolumeOsTheme
import com.example.ui.viewmodel.AiSliderViewModel
import com.example.ui.viewmodel.CloudViewModel
import com.example.ui.viewmodel.MainViewModel
import com.example.ui.viewmodel.PermissionViewModel
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import kotlinx.coroutines.flow.first

private object Routes {
    const val HOME = "home"
    const val THEME_STORE = "theme_store"
    const val THEME_STUDIO = "theme_studio?tab={tab}"
    const val COMMUNITY = "community"
    const val MY_THEMES = "my_themes"
    const val THEME_DETAIL = "theme_detail/{themeId}"
    const val LIVE_PREVIEW = "live_preview/{themeId}"
    const val OPACITY_EDITOR = "opacity_editor/{themeId}"
    const val RGB_STUDIO = "rgb_studio"
    const val WIDGETS = "widgets"
    const val PERMISSIONS = "permissions"
    const val PERMISSION_WIZARD = "permission_wizard"
    const val PROFILE = "profile"
    const val SETTINGS = "settings"
    const val ABOUT = "about"
    const val AUTH = "auth"

    fun themeStudio(tab: Int = 0) = "theme_studio?tab=$tab"
    fun themeDetail(id: String) = "theme_detail/$id"
    fun livePreview(id: String) = "live_preview/$id"
    fun opacityEditor(id: String) = "opacity_editor/$id"
}

private data class TopNavItem(
    val route: String,
    val label: String,
    val icon: ImageVector,
    val testTag: String
)

private val primaryNavItems = listOf(
    TopNavItem(Routes.HOME, "Home", Icons.Rounded.Home, "nav_home"),
    TopNavItem(Routes.THEME_STORE, "Styles", Icons.Rounded.Palette, "nav_themes"),
    TopNavItem(Routes.COMMUNITY, "Store", Icons.Rounded.Storefront, "nav_community"),
    TopNavItem(Routes.MY_THEMES, "Library", Icons.Rounded.CollectionsBookmark, "nav_library"),
    TopNavItem(Routes.PROFILE, "Account", Icons.Rounded.Person, "nav_account")
)

class MainActivity : ComponentActivity() {

    private var activeOverlayVolumeHandler: ((Int) -> Unit)? = null
    private var mainShellActive: Boolean = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        configureAppCheck(this, intent)
        enableEdgeToEdge()
        setContent {
            VolumeOsRootApp(
                onBindVolumeKeyHandler = { handler, active ->
                    activeOverlayVolumeHandler = handler
                    mainShellActive = active
                }
            )
        }
    }

    override fun dispatchKeyEvent(event: KeyEvent): Boolean {
        if (event.keyCode == KeyEvent.KEYCODE_VOLUME_UP || event.keyCode == KeyEvent.KEYCODE_VOLUME_DOWN) {
            val handler = activeOverlayVolumeHandler
            if (mainShellActive &&
                handler != null &&
                Settings.canDrawOverlays(this) &&
                com.example.service.VolumeKeyAccessibilityService.overlayEnabledCached
            ) {
                if (event.action == KeyEvent.ACTION_DOWN) {
                    val dir = if (event.keyCode == KeyEvent.KEYCODE_VOLUME_UP) {
                        AudioManager.ADJUST_RAISE
                    } else {
                        AudioManager.ADJUST_LOWER
                    }
                    handler(dir)
                }
                return true
            }
        }
        return super.dispatchKeyEvent(event)
    }
}

@Composable
private fun VolumeOsRootApp(
    onBindVolumeKeyHandler: ((Int) -> Unit, Boolean) -> Unit = { _, _ -> }
) {
    val context = LocalContext.current
    val appContext = context.applicationContext
    val scope = rememberCoroutineScope()

    val localPrefs = remember(appContext) { LocalPreferencesRepository(appContext) }
    val volumeController = remember(appContext) { VolumeController(appContext) }
    val permissionManager = remember(appContext) { PermissionManager(appContext) }
    val credentialManager = remember(context) { CredentialManager.create(context) }

    val mainViewModel: MainViewModel = viewModel(
        factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return MainViewModel(appContext, volumeController, localPrefs, permissionManager) as T
            }
        }
    )

    val permissionViewModel: PermissionViewModel = viewModel(
        factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return PermissionViewModel(permissionManager, localPrefs) as T
            }
        }
    )

    var settingsLoaded by remember { mutableStateOf(false) }
    val settings by mainViewModel.settings.collectAsStateWithLifecycle(initialValue = AppSettings())

    LaunchedEffect(mainViewModel, settings.onboardingCompleted, settings.permissionWizardCompleted) {
        val mainReady = settings.onboardingCompleted && settings.permissionWizardCompleted
        onBindVolumeKeyHandler({ dir ->
            mainViewModel.adjustSuggestedVolume(dir)
        }, mainReady)
    }

    LaunchedEffect(localPrefs) {
        localPrefs.settingsFlow.first()
        settingsLoaded = true
    }

    val currentUser by remember { Firebase.auth.authStateFlow() }
        .collectAsStateWithLifecycle(initialValue = Firebase.auth.currentUser)

    LaunchedEffect(Unit) {
        attemptAutoSignIn(
            context = context,
            credentialManager = credentialManager,
            onAuthSuccess = {},
            onUnauthenticated = {},
            scope = scope
        )
    }

    val darkTheme = when (settings.appThemeMode) {
        AppThemeMode.DARK -> true
        AppThemeMode.LIGHT -> false
        AppThemeMode.SYSTEM -> isSystemInDarkTheme()
    }

    VolumeOsTheme(
        darkTheme = darkTheme,
        dynamicColor = settings.useDynamicColors,
        colorPreset = settings.appColorPreset,
        customAccentHex = settings.customAppColorHex
    ) {
        if (!settingsLoaded) {
            Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
            }
            return@VolumeOsTheme
        }

        // Strict auth-gated CloudViewModel instantiation per UID
        val cloudViewModel: CloudViewModel? = currentUser?.let { user ->
            key(user.uid) {
                val cloudRepo = remember(appContext) { CloudThemeRepository(appContext) }
                viewModel(
                    key = "cloud_${user.uid}",
                    factory = object : ViewModelProvider.Factory {
                        @Suppress("UNCHECKED_CAST")
                        override fun <T : ViewModel> create(modelClass: Class<T>): T {
                            return CloudViewModel(cloudRepo, localPrefs, user.uid, user) as T
                        }
                    }
                )
            }
        }

        var sessionSkippedAuth by rememberSaveable { mutableStateOf(false) }

        when {
            !settings.onboardingCompleted && currentUser == null && !sessionSkippedAuth -> {
                WelcomeAuthScreen(
                    showOnboardingFirst = true,
                    onContinueAsGuest = {
                        sessionSkippedAuth = true
                        mainViewModel.updateSettings { it.copy(onboardingCompleted = true) }
                    },
                    onAuthSuccess = {
                        mainViewModel.updateSettings { it.copy(onboardingCompleted = true) }
                    }
                )
            }
            !settings.permissionWizardCompleted -> {
                PermissionOnboardingScreen(
                    permissionViewModel = permissionViewModel,
                    onFinishWizard = {
                        mainViewModel.updateSettings { it.copy(permissionWizardCompleted = true) }
                    }
                )
            }
            else -> {
                VolumeOsMainShell(
                    mainViewModel = mainViewModel,
                    permissionViewModel = permissionViewModel,
                    cloudViewModel = cloudViewModel,
                    currentUser = currentUser
                )
            }
        }
    }
}

@Composable
private fun VolumeOsMainShell(
    mainViewModel: MainViewModel,
    permissionViewModel: PermissionViewModel,
    cloudViewModel: CloudViewModel?,
    currentUser: com.google.firebase.auth.FirebaseUser?
) {
    val navController = rememberNavController()
    val aiSliderViewModel: AiSliderViewModel = viewModel()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination
    val snackbarHostState = remember { SnackbarHostState() }

    val statusBanner by mainViewModel.statusBanner.collectAsStateWithLifecycle()
    val cloudMessage = cloudViewModel?.actionMessage?.collectAsStateWithLifecycle()?.value

    LaunchedEffect(statusBanner) {
        val msg = statusBanner
        if (!msg.isNullOrBlank()) {
            snackbarHostState.showSnackbar(msg)
            mainViewModel.clearBanner()
        }
    }

    LaunchedEffect(cloudMessage) {
        if (!cloudMessage.isNullOrBlank()) {
            snackbarHostState.showSnackbar(cloudMessage)
            cloudViewModel?.clearMessage()
        }
    }

    val topLevelRoutes = remember { primaryNavItems.map { it.route }.toSet() }
    val showPrimaryNav = currentDestination?.route in topLevelRoutes

    val allThemes by mainViewModel.allBuiltInThemesResolved.collectAsStateWithLifecycle()
    val localThemes by mainViewModel.localThemes.collectAsStateWithLifecycle()
    val studioDraft by mainViewModel.studioDraft.collectAsStateWithLifecycle()

    fun resolveThemeById(themeId: String?): com.example.data.model.VolumeTheme {
        if (themeId == "studio_draft") return studioDraft
        return allThemes.firstOrNull { it.id == themeId }
            ?: localThemes.firstOrNull { it.id == themeId }
            ?: BuiltinThemes.findById(themeId ?: "android_17_concept")
    }

    fun navigateTopLevel(route: String) {
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 600.dp

        Row(modifier = Modifier.fillMaxSize()) {
            if (useRail && showPrimaryNav) {
                NavigationRail(modifier = Modifier.fillMaxHeight()) {
                    primaryNavItems.forEach { item ->
                        val selected = currentDestination?.hierarchy?.any { it.route == item.route } == true
                        NavigationRailItem(
                            selected = selected,
                            onClick = { navigateTopLevel(item.route) },
                            icon = { Icon(item.icon, contentDescription = item.label) },
                            label = { Text(item.label) },
                            modifier = Modifier.testTag(item.testTag)
                        )
                    }
                }
            }

            Scaffold(
                modifier = Modifier.weight(1f),
                contentWindowInsets = WindowInsets.safeDrawing,
                snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
                bottomBar = {
                    if (!useRail && showPrimaryNav) {
                        val isDark = MaterialTheme.colorScheme.background.luminance() < 0.35f
                        val navShape = RoundedCornerShape(topStart = 26.dp, topEnd = 26.dp)
                        NavigationBar(
                            containerColor = if (isDark) Color(0xFF101528) else MaterialTheme.colorScheme.surface,
                            tonalElevation = 0.dp,
                            modifier = Modifier
                                .clip(navShape)
                                .border(
                                    width = 1.dp,
                                    color = if (isDark) Color.White.copy(alpha = 0.08f) else MaterialTheme.colorScheme.outline.copy(alpha = 0.2f),
                                    shape = navShape
                                )
                        ) {
                            primaryNavItems.forEach { item ->
                                val selected = currentDestination?.hierarchy?.any { it.route == item.route } == true
                                NavigationBarItem(
                                    selected = selected,
                                    onClick = { navigateTopLevel(item.route) },
                                    icon = { Icon(item.icon, contentDescription = item.label) },
                                    label = { Text(item.label, maxLines = 1) },
                                    colors = NavigationBarItemDefaults.colors(
                                        indicatorColor = MaterialTheme.colorScheme.secondaryContainer,
                                        selectedIconColor = MaterialTheme.colorScheme.onSecondaryContainer,
                                        selectedTextColor = MaterialTheme.colorScheme.onSurface,
                                        unselectedIconColor = if (isDark) Color(0xFF8C97B4) else MaterialTheme.colorScheme.onSurfaceVariant,
                                        unselectedTextColor = if (isDark) Color(0xFF8C97B4) else MaterialTheme.colorScheme.onSurfaceVariant
                                    ),
                                    modifier = Modifier.testTag(item.testTag)
                                )
                            }
                        }
                    }
                }
            ) { innerPadding ->
                NavHost(
                    navController = navController,
                    startDestination = Routes.HOME,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    composable(Routes.HOME) {
                        HomeDashboardScreen(
                            mainViewModel = mainViewModel,
                            permissionViewModel = permissionViewModel,
                            currentUser = currentUser,
                            onOpenThemeStore = { navigateTopLevel(Routes.THEME_STORE) },
                            onOpenMyThemes = { navigateTopLevel(Routes.MY_THEMES) },
                            onOpenCommunity = { navigateTopLevel(Routes.COMMUNITY) },
                            onOpenRgbStudio = { navController.navigate(Routes.RGB_STUDIO) },
                            onOpenOpacityEditor = { id -> navController.navigate(Routes.opacityEditor(id)) },
                            onOpenThemeStudio = { navController.navigate(Routes.themeStudio(0)) },
                            onOpenAiSliderStudio = { navController.navigate(Routes.themeStudio(0)) },
                            onOpenWidgets = { navController.navigate(Routes.WIDGETS) },
                            onOpenPermissions = { navController.navigate(Routes.PERMISSIONS) },
                            onOpenProfile = { navigateTopLevel(Routes.PROFILE) },
                            onOpenSettings = { navController.navigate(Routes.SETTINGS) },
                            onOpenThemeDetail = { id -> navController.navigate(Routes.themeDetail(id)) }
                        )
                    }

                    composable(Routes.THEME_STORE) {
                        ThemeStoreScreen(
                            mainViewModel = mainViewModel,
                            onOpenThemeDetail = { id -> navController.navigate(Routes.themeDetail(id)) },
                            onOpenOpacityEditor = { id -> navController.navigate(Routes.opacityEditor(id)) }
                        )
                    }

                    composable(
                        route = Routes.THEME_STUDIO,
                        arguments = listOf(navArgument("tab") {
                            type = NavType.IntType
                            defaultValue = 0
                        })
                    ) { entry ->
                        val initialTab = entry.arguments?.getInt("tab") ?: 0
                        ThemeStudioScreen(
                            mainViewModel = mainViewModel,
                            aiSliderViewModel = aiSliderViewModel,
                            cloudViewModel = cloudViewModel,
                            onRequireSignIn = { navController.navigate(Routes.AUTH) },
                            onOpenLivePreview = { navController.navigate(Routes.livePreview("studio_draft")) },
                            initialTab = initialTab,
                            onBack = { navController.popBackStack() }
                        )
                    }

                    composable(Routes.COMMUNITY) {
                        CommunityScreen(
                            mainViewModel = mainViewModel,
                            cloudViewModel = cloudViewModel,
                            currentUser = currentUser,
                            onAuthSuccess = { mainViewModel.showBanner("Signed in with Google!") },
                            onOpenStudio = { navController.navigate(Routes.themeStudio(0)) }
                        )
                    }

                    composable(Routes.MY_THEMES) {
                        MyThemesScreen(
                            mainViewModel = mainViewModel,
                            cloudViewModel = cloudViewModel,
                            currentUser = currentUser,
                            onAuthSuccess = { mainViewModel.showBanner("Cloud library synced!") },
                            onOpenStudioWithTheme = { theme ->
                                mainViewModel.loadThemeIntoStudio(theme)
                                navController.navigate(Routes.themeStudio(1))
                            },
                            onCreateNewTheme = {
                                mainViewModel.resetStudioDraft()
                                navController.navigate(Routes.themeStudio(0))
                            }
                        )
                    }

                    composable(
                        route = Routes.THEME_DETAIL,
                        arguments = listOf(navArgument("themeId") { type = NavType.StringType })
                    ) { entry ->
                        val theme = resolveThemeById(entry.arguments?.getString("themeId"))
                        ThemeDetailScreen(
                            theme = theme,
                            mainViewModel = mainViewModel,
                            onBack = { navController.popBackStack() },
                            onOpenLivePreview = { id -> navController.navigate(Routes.livePreview(id)) },
                            onOpenOpacityEditor = { id -> navController.navigate(Routes.opacityEditor(id)) },
                            onCustomizeInStudio = { chosen ->
                                mainViewModel.loadThemeIntoStudio(chosen)
                                navController.navigate(Routes.themeStudio(1))
                            }
                        )
                    }

                    composable(
                        route = Routes.LIVE_PREVIEW,
                        arguments = listOf(navArgument("themeId") { type = NavType.StringType })
                    ) { entry ->
                        val theme = resolveThemeById(entry.arguments?.getString("themeId"))
                        LivePreviewScreen(
                            theme = theme,
                            mainViewModel = mainViewModel,
                            onBack = { navController.popBackStack() }
                        )
                    }

                    composable(
                        route = Routes.OPACITY_EDITOR,
                        arguments = listOf(navArgument("themeId") { type = NavType.StringType })
                    ) { entry ->
                        val theme = resolveThemeById(entry.arguments?.getString("themeId"))
                        BackgroundAppearanceEditorScreen(
                            baseTheme = theme,
                            mainViewModel = mainViewModel,
                            onBack = { navController.popBackStack() }
                        )
                    }

                    composable(Routes.RGB_STUDIO) {
                        RgbLightingStudioScreen(
                            mainViewModel = mainViewModel,
                            onBack = { navController.popBackStack() }
                        )
                    }

                    composable(Routes.WIDGETS) {
                        WidgetGalleryScreen(
                            mainViewModel = mainViewModel,
                            onBack = { navController.popBackStack() }
                        )
                    }

                    composable(Routes.PERMISSIONS) {
                        PermissionCenterScreen(
                            permissionViewModel = permissionViewModel,
                            onRunWizard = { navController.navigate(Routes.PERMISSION_WIZARD) },
                            onBack = { navController.popBackStack() }
                        )
                    }

                    composable(Routes.PERMISSION_WIZARD) {
                        PermissionOnboardingScreen(
                            permissionViewModel = permissionViewModel,
                            onFinishWizard = {
                                mainViewModel.updateSettings { it.copy(permissionWizardCompleted = true) }
                                navController.popBackStack()
                            }
                        )
                    }

                    composable(Routes.PROFILE) {
                        UserProfileScreen(
                            mainViewModel = mainViewModel,
                            cloudViewModel = cloudViewModel,
                            currentUser = currentUser,
                            onBack = null,
                            onOpenSettings = { navController.navigate(Routes.SETTINGS) },
                            onOpenPermissions = { navController.navigate(Routes.PERMISSIONS) },
                            onAuthSuccess = { mainViewModel.showBanner("Welcome to VOLUME OS Cloud!") },
                            onSignedOut = {
                                mainViewModel.showBanner("Signed out")
                            }
                        )
                    }

                    composable(Routes.SETTINGS) {
                        SettingsScreen(
                            mainViewModel = mainViewModel,
                            onBack = { navController.popBackStack() },
                            onOpenPermissions = { navController.navigate(Routes.PERMISSIONS) },
                            onRunPermissionWizard = { navController.navigate(Routes.PERMISSION_WIZARD) },
                            onOpenAbout = { navController.navigate(Routes.ABOUT) }
                        )
                    }

                    composable(Routes.ABOUT) {
                        AboutScreen(onBack = { navController.popBackStack() })
                    }

                    composable(Routes.AUTH) {
                        WelcomeAuthScreen(
                            showOnboardingFirst = false,
                            onContinueAsGuest = { navController.popBackStack() },
                            onAuthSuccess = {
                                mainViewModel.showBanner("Signed in with Google")
                                navController.popBackStack()
                            }
                        )
                    }
                }
            }
        }
    }
}
