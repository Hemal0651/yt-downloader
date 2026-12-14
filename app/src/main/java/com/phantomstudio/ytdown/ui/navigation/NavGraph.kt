package com.phantomstudio.ytdown.ui.navigation

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowCircleDown
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import com.phantomstudio.ytdown.model.AudioContainer
import com.phantomstudio.ytdown.model.DownloadStatus
import com.phantomstudio.ytdown.repository.DownloadRepository
import com.phantomstudio.ytdown.ui.screens.BrowserScreen
import com.phantomstudio.ytdown.ui.screens.DownloadsScreen
import com.phantomstudio.ytdown.ui.screens.LinkDownloaderScreen
import com.phantomstudio.ytdown.ui.screens.SettingsScreen
import com.phantomstudio.ytdown.ui.theme.Carbon
import com.phantomstudio.ytdown.ui.theme.Coral
import com.phantomstudio.ytdown.ui.theme.Graphite
import com.phantomstudio.ytdown.ui.theme.Hairline
import com.phantomstudio.ytdown.ui.theme.Manrope
import com.phantomstudio.ytdown.ui.theme.Mist
import com.phantomstudio.ytdown.ui.theme.Paper
import com.phantomstudio.ytdown.ui.theme.Rose
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch

/** Height of the floating bottom bar, for screens that must offset around the IME. */
val LocalBottomBarHeightPx = compositionLocalOf { 0 }

sealed class Screen(val route: String, val title: String) {
    object LinkDownloader : Screen("link_downloader", "Home")
    object Browser : Screen("browser", "Browse")
    object Downloads : Screen("downloads", "Library")
    object Settings : Screen("settings", "Settings")
}

val bottomNavScreens = listOf(
    Screen.LinkDownloader,
    Screen.Browser,
    Screen.Downloads,
    Screen.Settings
)

@Composable
fun MainAppNavigation(
    navController: NavHostController,
    sharedUrl: String = ""
) {
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    // Scaffold already offsets the snackbar above the bottom bar. When the IME
    // is open the bottom bar sits behind it, so only the difference between the
    // keyboard height and that bar needs to be added to land right above the IME.
    var bottomBarHeightPx by remember { mutableIntStateOf(0) }
    var playerExpanded by remember { mutableStateOf(false) }

    // A link shared from YouTube should always bring the user back to Home.
    LaunchedEffect(sharedUrl) {
        if (sharedUrl.isNotBlank() && currentRoute != Screen.LinkDownloader.route) {
            navController.navigate(Screen.LinkDownloader.route) {
                popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                launchSingleTop = true
                restoreState = true
            }
        }
    }

    fun openLibrary() {
        navController.navigate(Screen.Downloads.route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    // Downloads run in the background, so instead of yanking the user to the
    // Library after every tap, confirm inline and offer an optional shortcut.
    fun showDownloadSnackbar(message: String, completed: Boolean) {
        scope.launch {
            snackbarHostState.currentSnackbarData?.dismiss()
            val result = snackbarHostState.showSnackbar(
                DownloadSnackbarVisuals(
                    message = message,
                    actionLabel = "View",
                    duration = SnackbarDuration.Short,
                    completed = completed
                )
            )
            if (result == SnackbarResult.ActionPerformed) openLibrary()
        }
    }

    fun announceDownloadStarted(container: AudioContainer) {
        showDownloadSnackbar("Downloading ${container.name}", completed = false)
    }

    // Announce finished background downloads too, so the user knows the song
    // is ready without opening the Library. Seeded from the restored list so
    // old library entries don't fire on launch.
    val knownStatuses = remember { mutableStateMapOf<String, DownloadStatus>() }
    LaunchedEffect(Unit) {
        var seeded = false
        DownloadRepository.downloads.collect { list ->
            if (!seeded) {
                list.forEach { knownStatuses[it.id] = it.status }
                seeded = true
                return@collect
            }
            val present = HashSet<String>(list.size)
            list.forEach { item ->
                present.add(item.id)
                val previous = knownStatuses[item.id]
                knownStatuses[item.id] = item.status
                if (previous != null &&
                    previous != DownloadStatus.COMPLETED &&
                    item.status == DownloadStatus.COMPLETED
                ) {
                    showDownloadSnackbar("Downloaded · ${item.title}", completed = true)
                }
            }
            knownStatuses.keys.retainAll(present)
        }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = if (playerExpanded) {
            WindowInsets(0, 0, 0, 0)
        } else {
            ScaffoldDefaults.contentWindowInsets
        },
        snackbarHost = {
            val density = LocalDensity.current
            val liftPx = (WindowInsets.ime.getBottom(density) - bottomBarHeightPx).coerceAtLeast(0)
            SnackbarHost(
                hostState = snackbarHostState,
                modifier = Modifier.padding(bottom = with(density) { liftPx.toDp() })
            ) { data -> DownloadSnackbar(data) }
        },
        bottomBar = {
            if (!playerExpanded) {
                Surface(
                    modifier = Modifier
                        .onSizeChanged { bottomBarHeightPx = it.height }
                        .navigationBarsPadding()
                        .padding(horizontal = 20.dp, vertical = 12.dp),
                    shape = RoundedCornerShape(26.dp),
                    // Fully opaque: the translucent bar let the sliding mini
                    // player ghost through it.
                    color = Carbon,
                    border = BorderStroke(1.dp, Hairline),
                    // Flat: a 24dp shadow painted a large tinted plate across
                    // the bottom of the content (visible behind the mini player
                    // and when it animates away).
                    shadowElevation = 0.dp
                ) {
                Row(
                    Modifier
                        .fillMaxWidth()
                        .padding(6.dp)
                        .selectableGroup()
                ) {
                    bottomNavScreens.forEach { screen ->
                        val active = currentRoute == screen.route
                        val background by animateColorAsState(
                            targetValue = if (active) Rose else Color.Transparent,
                            label = "navBackground"
                        )
                        val foreground by animateColorAsState(
                            targetValue = if (active) Coral else Mist,
                            label = "navForeground"
                        )
                        Box(
                            Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .clip(RoundedCornerShape(20.dp))
                                .background(background)
                                .selectable(
                                    selected = active,
                                    role = Role.Tab,
                                    onClick = {
                                        navController.navigate(screen.route) {
                                            popUpTo(navController.graph.findStartDestination().id) {
                                                saveState = true
                                            }
                                            launchSingleTop = true
                                            restoreState = true
                                        }
                                    }
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                screen.title,
                                fontFamily = Manrope,
                                fontSize = 12.5.sp,
                                fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                                letterSpacing = 0.1.sp,
                                color = foreground
                            )
                        }
                        }
                    }
                }
            }
        }
    ) { innerPadding ->
        CompositionLocalProvider(LocalBottomBarHeightPx provides bottomBarHeightPx) {
            NavHost(
                navController = navController,
                startDestination = Screen.LinkDownloader.route,
                modifier = Modifier.padding(innerPadding)
            ) {
                composable(Screen.LinkDownloader.route) {
                    LinkDownloaderScreen(
                        initialUrl = sharedUrl,
                        onNavigateToDownloads = ::openLibrary,
                        onDownloadStarted = ::announceDownloadStarted
                    )
                }
                composable(Screen.Browser.route) {
                    BrowserScreen(onDownloadStarted = ::announceDownloadStarted)
                }
                composable(Screen.Downloads.route) {
                    DownloadsScreen(onPlayerExpandedChange = { playerExpanded = it })
                }
                composable(Screen.Settings.route) {
                    SettingsScreen()
                }
            }
        }
    }
}

@Composable
private fun DownloadSnackbar(data: SnackbarData) {
    val completed = (data.visuals as? DownloadSnackbarVisuals)?.completed ?: true
    Surface(
        modifier = Modifier.padding(horizontal = 20.dp, vertical = 6.dp),
        shape = RoundedCornerShape(18.dp),
        color = Graphite,
        border = BorderStroke(1.dp, Hairline),
        shadowElevation = 16.dp
    ) {
        Row(
            Modifier.padding(start = 16.dp, end = 6.dp, top = 10.dp, bottom = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                if (completed) Icons.Rounded.CheckCircle else Icons.Rounded.ArrowCircleDown,
                contentDescription = null,
                tint = Coral,
                modifier = if (completed) {
                    Modifier.size(20.dp)
                } else {
                    // Optical centering: the text's baseline sits slightly below
                    // its line box, so nudge the glyph down to match the words.
                    Modifier.size(22.dp).offset(y = 1.dp)
                }
            )
            Spacer(Modifier.width(10.dp))
            Text(
                data.visuals.message,
                Modifier.weight(1f),
                color = Paper,
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            data.visuals.actionLabel?.let { label ->
                TextButton(onClick = { data.performAction() }) {
                    Text(label, color = Coral, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                }
            }
        }
    }
}

/**
 * Lets the snackbar host know whether the icon should be a download arrow
 * (still downloading) or a completion tick.
 */
private data class DownloadSnackbarVisuals(
    override val message: String,
    override val actionLabel: String?,
    override val withDismissAction: Boolean = false,
    override val duration: SnackbarDuration = SnackbarDuration.Short,
    val completed: Boolean = false
) : SnackbarVisuals
