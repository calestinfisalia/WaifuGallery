package com.fisaliaproject.waifugallery

import android.app.Activity
import android.content.ActivityNotFoundException
import android.content.Context
import android.content.ContextWrapper
import android.content.Intent
import android.content.pm.ActivityInfo
import android.net.Uri
import android.os.Bundle
import android.media.AudioManager
import android.provider.Settings
import android.view.GestureDetector
import android.view.MotionEvent
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.rememberScrollableState
import androidx.compose.foundation.gestures.rememberTransformableState
import androidx.compose.foundation.gestures.scrollable
import androidx.compose.foundation.gestures.transformable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.Image
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.NavigateBefore
import androidx.compose.material.icons.automirrored.filled.NavigateNext
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Backup
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Cloud
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Fullscreen
import androidx.compose.material.icons.filled.FullscreenExit
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.SelectAll
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.SystemUpdateAlt
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.ScaffoldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.blur
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntRect
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.changedToDownIgnoreConsumed
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupPositionProvider
import androidx.compose.ui.window.PopupProperties
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.content.FileProvider
import coil.annotation.ExperimentalCoilApi
import coil.ImageLoader
import coil.compose.AsyncImage
import coil.disk.DiskCache
import coil.request.CachePolicy
import coil.request.ImageRequest
import kotlinx.coroutines.launch
import kotlinx.coroutines.delay
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlin.math.abs
import kotlin.math.min
import com.fisaliaproject.waifugallery.data.BooruApi
import com.fisaliaproject.waifugallery.data.AppPreferences
import com.fisaliaproject.waifugallery.data.LEGACY_APPLICATION_ID
import com.fisaliaproject.waifugallery.data.SearchSuggestion
import com.fisaliaproject.waifugallery.data.ImagePost
import com.fisaliaproject.waifugallery.data.downloadFilename
import com.fisaliaproject.waifugallery.data.hasAiGeneratedTag
import com.fisaliaproject.waifugallery.data.mediumPreviewCandidates
import com.fisaliaproject.waifugallery.data.orderedFavorites
import com.fisaliaproject.waifugallery.data.RatingFilter
import com.fisaliaproject.waifugallery.data.UserDataBackup
import com.fisaliaproject.waifugallery.data.UserDataBackupCodec
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.IOException
import java.security.GeneralSecurityException
import kotlinx.coroutines.CancellationException

private val AppBackground = Color(0xFF17171C)
private val Panel = Color(0xFF24242B)
private val Accent = Color(0xFF8057E8)

private fun Context.findActivity(): Activity? {
    var current: Context = this
    while (current is ContextWrapper) {
        if (current is Activity) return current
        current = current.baseContext
    }
    return current as? Activity
}

private fun Activity.currentScreenBrightness(): Float {
    val windowValue = window.attributes.screenBrightness
    if (windowValue >= 0f) return windowValue
    return try {
        Settings.System.getInt(contentResolver, Settings.System.SCREEN_BRIGHTNESS) / 255f
    } catch (_: Settings.SettingNotFoundException) {
        0.5f
    }
}

private fun openUpdateInstaller(context: Context, apk: File): String? {
    return try {
        val apkUri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            apk,
        )
        val intent = Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(apkUri, "application/vnd.android.package-archive")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(intent)
        null
    } catch (error: ActivityNotFoundException) {
        "No Android package installer is available."
    } catch (error: IllegalArgumentException) {
        "The downloaded APK could not be opened safely."
    } catch (error: SecurityException) {
        "Android blocked access to the downloaded APK."
    }
}

private fun openNewPackageRelease(context: Context): String? {
    return try {
        context.startActivity(
            Intent(
                Intent.ACTION_VIEW,
                Uri.parse("https://github.com/calestinfisalia/WaifuGallery/releases/tag/android-v0.1.33"),
            ),
        )
        null
    } catch (error: ActivityNotFoundException) {
        "No browser is available to open the new app release."
    } catch (error: SecurityException) {
        "Android blocked access to the new app release page."
    }
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        WindowCompat.setDecorFitsSystemWindows(window, false)
        setContent { WaifuGalleryApp() }
    }
}

internal fun panAfterCentroidZoom(
    currentPan: Offset,
    centroid: Offset,
    viewportCenter: Offset,
    zoomChange: Float,
    panChange: Offset,
): Offset = Offset(
    currentPan.x * zoomChange +
        (centroid.x - viewportCenter.x) * (1f - zoomChange) + panChange.x,
    currentPan.y * zoomChange +
        (centroid.y - viewportCenter.y) * (1f - zoomChange) + panChange.y,
)

@Composable
private fun WaifuGalleryApp(model: MainViewModel = viewModel()) {
    val state by model.state.collectAsState()
    val context = LocalContext.current
    val keyboardController = LocalSoftwareKeyboardController.current
    val focusManager = LocalFocusManager.current
    var searchFieldBounds by remember { mutableStateOf<Rect?>(null) }
    var pendingUpdateApk by remember { mutableStateOf<File?>(null) }
    val unknownSourcesSettings = rememberLauncherForActivityResult(
        ActivityResultContracts.StartActivityForResult(),
    ) {
        val apk = pendingUpdateApk
        pendingUpdateApk = null
        if (apk != null) {
            if (context.packageManager.canRequestPackageInstalls()) {
                openUpdateInstaller(context, apk)?.let(model::reportReleaseInstallError)
            } else {
                model.reportReleaseInstallError(
                    "Allow installs from Waifu Gallery in Android Settings, then try again.",
                )
            }
        }
    }
    val installUpdate: (String) -> Unit = { apkPath ->
        val apk = File(apkPath)
        if (!apk.isFile || apk.parentFile != File(context.cacheDir, "updates")) {
            model.reportReleaseInstallError("The downloaded APK could not be found.")
        } else if (!context.packageManager.canRequestPackageInstalls()) {
            pendingUpdateApk = apk
            try {
                unknownSourcesSettings.launch(
                    Intent(
                        Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
                        Uri.parse("package:${context.packageName}"),
                    ),
                )
            } catch (error: ActivityNotFoundException) {
                pendingUpdateApk = null
                model.reportReleaseInstallError(
                    "Could not open Android's install-permission settings.",
                )
            }
        } else {
            openUpdateInstaller(context, apk)?.let(model::reportReleaseInstallError)
        }
    }
    var aboutPost by remember { mutableStateOf<ImagePost?>(null) }
    var confirmFavoriteRemoval by remember { mutableStateOf<ImagePost?>(null) }
    var showGalleryFilters by remember { mutableStateOf(false) }
    var mediaFullscreen by remember { mutableStateOf(false) }
    val activity = remember(context) { context.findActivity() }
    val fullscreenPost = when (state.screen) {
        AppScreen.RANDOM -> state.image
        AppScreen.DETAIL -> state.detailImage
        else -> null
    }
    val fullscreenImage = mediaFullscreen && fullscreenPost?.mediaType == "image"
    var previousOrientation by rememberSaveable {
        mutableIntStateOf(activity?.requestedOrientation ?: ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED)
    }
    var orientationLocked by rememberSaveable { mutableStateOf(false) }
    var previousCutoutMode by rememberSaveable {
        mutableIntStateOf(
            activity?.window?.attributes?.layoutInDisplayCutoutMode
                ?: WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_DEFAULT,
        )
    }
    var cutoutModeLocked by rememberSaveable { mutableStateOf(false) }
    val latestPreviousOrientation by rememberUpdatedState(previousOrientation)
    val latestOrientationLocked by rememberUpdatedState(orientationLocked)
    val latestPreviousCutoutMode by rememberUpdatedState(previousCutoutMode)
    val latestCutoutModeLocked by rememberUpdatedState(cutoutModeLocked)
    DisposableEffect(activity) {
        onDispose {
            activity?.window?.let {
                WindowCompat.getInsetsController(it, it.decorView)
                    .show(WindowInsetsCompat.Type.systemBars())
                if (latestCutoutModeLocked) {
                    it.attributes = it.attributes.apply {
                        layoutInDisplayCutoutMode = latestPreviousCutoutMode
                    }
                }
            }
            if (latestOrientationLocked) {
                activity?.requestedOrientation = latestPreviousOrientation
            }
        }
    }
    SideEffect {
        val controller = activity?.window?.let {
            WindowCompat.getInsetsController(it, it.decorView)
        }
        if (mediaFullscreen) {
            controller?.systemBarsBehavior =
                androidx.core.view.WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
            controller?.hide(WindowInsetsCompat.Type.systemBars())
        } else {
            controller?.show(WindowInsetsCompat.Type.systemBars())
        }
    }
    LaunchedEffect(mediaFullscreen && fullscreenPost?.mediaType == "image") {
        val window = activity?.window ?: return@LaunchedEffect
        if (mediaFullscreen && fullscreenPost?.mediaType == "image") {
            if (!cutoutModeLocked) {
                previousCutoutMode = window.attributes.layoutInDisplayCutoutMode
                cutoutModeLocked = true
            }
            window.attributes = window.attributes.apply {
                layoutInDisplayCutoutMode =
                    WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES
            }
        } else if (cutoutModeLocked) {
            window.attributes = window.attributes.apply {
                layoutInDisplayCutoutMode = previousCutoutMode
            }
            cutoutModeLocked = false
        }
    }
    LaunchedEffect(mediaFullscreen, fullscreenPost?.id) {
        val currentActivity = activity ?: return@LaunchedEffect
        if (mediaFullscreen && fullscreenPost?.mediaType == "video") {
            if (!orientationLocked) {
                previousOrientation = currentActivity.requestedOrientation
                orientationLocked = true
            }
            val dimensions = fullscreenPost.videoVariants
                .firstOrNull { it.width > 0 && it.height > 0 }
                ?.let { it.width to it.height }
            val width = dimensions?.first ?: fullscreenPost.width
            val height = dimensions?.second ?: fullscreenPost.height
            currentActivity.requestedOrientation = if (width > height) {
                ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE
            } else {
                ActivityInfo.SCREEN_ORIENTATION_SENSOR_PORTRAIT
            }
        } else if (orientationLocked) {
            currentActivity.requestedOrientation = previousOrientation
            orientationLocked = false
        }
    }
    LaunchedEffect(state.screen) {
        if (state.screen != AppScreen.GALLERY) showGalleryFilters = false
        if (state.screen != AppScreen.RANDOM && state.screen != AppScreen.DETAIL) {
            mediaFullscreen = false
        }
    }
    LaunchedEffect(state.screen, state.image?.id, state.detailImage?.id) {
        val currentPost = if (state.screen == AppScreen.DETAIL) state.detailImage else state.image
        if (currentPost == null) mediaFullscreen = false
    }
    BackHandler(
        mediaFullscreen ||
            state.screen == AppScreen.DETAIL ||
            state.screen == AppScreen.GALLERY ||
            state.screen == AppScreen.FAVORITES ||
            (state.screen == AppScreen.RANDOM && state.searchVisible),
    ) {
        if (mediaFullscreen) {
            mediaFullscreen = false
        } else if (state.screen == AppScreen.DETAIL) {
            model.backToGallery()
        } else if (state.screen == AppScreen.GALLERY || state.screen == AppScreen.FAVORITES) {
            model.goHome()
        } else {
            model.toggleSearch()
        }
    }
    val folderPicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocumentTree()) { uri: Uri? ->
        uri?.let(model::rememberSaveFolder)
    }
    val imageLoader = remember(state.useDoh, state.dohProvider, state.customDohEndpoint) {
        val api = BooruApi(
            useDoh = { state.useDoh },
            gelbooruCredentials = { model.preferences.gelbooruUserId to model.preferences.gelbooruApiKey },
            rule34Credentials = { model.preferences.rule34UserId to model.preferences.rule34ApiKey },
            dohProvider = { state.dohProvider },
            customDohEndpoint = { state.customDohEndpoint },
        )
        ImageLoader.Builder(context)
            .okHttpClient(api.imageClient())
            .diskCache {
                DiskCache.Builder()
                    .directory(context.cacheDir.resolve("waifu-image-cache"))
                    .maxSizeBytes(128L * 1024 * 1024)
                    .build()
            }
            .crossfade(true)
            .build()
    }
    val favoritesImageLoader = remember(state.useDoh, state.dohProvider, state.customDohEndpoint) {
        val api = BooruApi(
            useDoh = { state.useDoh },
            gelbooruCredentials = { model.preferences.gelbooruUserId to model.preferences.gelbooruApiKey },
            rule34Credentials = { model.preferences.rule34UserId to model.preferences.rule34ApiKey },
            dohProvider = { state.dohProvider },
            customDohEndpoint = { state.customDohEndpoint },
        )
        ImageLoader.Builder(context)
            .okHttpClient(api.imageClient())
            .diskCache {
                DiskCache.Builder()
                    .directory(context.cacheDir.resolve("waifu-favorites-image-cache"))
                    .maxSizeBytes(128L * 1024 * 1024)
                    .build()
            }
            .crossfade(true)
            .build()
    }

    MaterialTheme(colorScheme = darkColorScheme(
        primary = Accent,
        onPrimary = Color.White,
        secondary = Color(0xFFB8A4FF),
        background = AppBackground,
        surface = Panel,
        onBackground = Color(0xFFF2F0F7),
        onSurface = Color(0xFFF2F0F7),
    )) {
        Surface(
            Modifier
                .fillMaxSize()
                .pointerInput(state.searchVisible, searchFieldBounds) {
                    awaitPointerEventScope {
                        while (true) {
                            val event = awaitPointerEvent(PointerEventPass.Initial)
                            val down = event.changes.firstOrNull { it.changedToDownIgnoreConsumed() } ?: continue
                            if (!state.searchVisible) continue
                            val position = down.position
                            val tappedSearch = searchFieldBounds?.contains(position) == true
                            if (!tappedSearch) {
                                keyboardController?.hide()
                                focusManager.clearFocus()
                            }
                        }
                    }
                },
            color = AppBackground,
        ) {
            if (state.screen == AppScreen.FAVORITES) {
                FavoritesScreen(
                    state = state,
                    imageLoader = favoritesImageLoader,
                    model = model,
                    modifier = Modifier.fillMaxSize(),
                    onRequestRemoval = { confirmFavoriteRemoval = it },
                    onClose = model::goHome,
                )
            } else {
                Scaffold(
                    containerColor = AppBackground,
                    contentWindowInsets = if (fullscreenImage) {
                        WindowInsets(0, 0, 0, 0)
                    } else {
                        ScaffoldDefaults.contentWindowInsets
                    },
                    topBar = {
                        if (!mediaFullscreen) HeaderBar(
                            isDetail = state.screen == AppScreen.DETAIL,
                            isGallery = state.screen == AppScreen.GALLERY,
                            showHome = state.screen == AppScreen.DETAIL && state.detailOrigin != AppScreen.RANDOM,
                            searchVisible = state.searchVisible && state.screen != AppScreen.DETAIL,
                            query = state.queryInput,
                            searchSuggestions = state.searchSuggestions,
                            showSearchSuggestions = state.showSearchSuggestions,
                            onQueryChanged = model::updateQuery,
                            onSearchFocusChanged = model::setSearchFieldFocused,
                            onSearchFieldBoundsChanged = { searchFieldBounds = it },
                            onSuggestionSelected = { query ->
                                keyboardController?.hide()
                                focusManager.clearFocus()
                                model.selectSearchSuggestion(query)
                            },
                            onRemoveRecentSearch = model::removeRecentSearch,
                            onSearchSubmit = {
                                keyboardController?.hide()
                                focusManager.clearFocus()
                                model.search()
                            },
                            onBack = model::backToGallery,
                            onHome = model::goHome,
                            onSearch = model::toggleSearch,
                            onSave = model::saveCurrentImage,
                            isFavorite = model.isFavorite(if (state.screen == AppScreen.DETAIL) state.detailImage else state.image),
                            onFavorite = {
                                val post = if (state.screen == AppScreen.DETAIL) state.detailImage else state.image
                                if (post != null) {
                                    if (model.isFavorite(post)) confirmFavoriteRemoval = post else model.toggleFavorite(post)
                                }
                            },
                            onSettings = model::openSettings,
                            onOpenFilters = { showGalleryFilters = true },
                            onDownloads = model::openDownloadQueue,
                            onFavorites = model::openFavorites,
                            onAbout = { aboutPost = if (state.screen == AppScreen.DETAIL) state.detailImage else state.image },
                            canSave = when (state.screen) {
                                AppScreen.RANDOM -> state.image != null && !state.isLoading
                                AppScreen.DETAIL -> state.detailImage != null && !state.isLoading
                                AppScreen.GALLERY, AppScreen.FAVORITES -> false
                            },
                        )
                    },
                ) { padding ->
                    val contentModifier = if (fullscreenImage) Modifier else Modifier.padding(padding)
                    when (state.screen) {
                        AppScreen.RANDOM -> RandomScreen(
                            state,
                            imageLoader,
                            contentModifier,
                            mediaFullscreen,
                            onRefresh = model::refresh,
                            onFullscreenChanged = { mediaFullscreen = it },
                            onVideoResolutionChanged = model::setVideoMaxHeight,
                        )
                        AppScreen.GALLERY -> GalleryScreen(
                            state,
                            imageLoader,
                            model,
                            Modifier.padding(padding),
                            showFilters = showGalleryFilters,
                            onCloseFilters = { showGalleryFilters = false },
                        )
                        AppScreen.FAVORITES -> Unit
                        AppScreen.DETAIL -> DetailScreen(
                            state,
                            imageLoader,
                            onPageSelected = model::selectDetail,
                            onLoadAdjacentPage = model::loadAdjacentDetailPage,
                            modifier = contentModifier,
                            mediaFullscreen = mediaFullscreen,
                            onFullscreenChanged = { mediaFullscreen = it },
                            onVideoResolutionChanged = model::setVideoMaxHeight,
                        )
                    }
                }
            }
        }
    state.error?.let { message ->
        AlertDialog(
            onDismissRequest = model::dismissError,
            title = { Text("Waifu Gallery") },
            text = { Text(message) },
            confirmButton = { TextButton(onClick = model::dismissError) { Text("Close") } },
        )
    }
    state.showSettings.let { visible ->
        if (visible) SettingsScreen(
            state = state,
            model = model,
            favoritesImageLoader = favoritesImageLoader,
            onChooseFolder = { folderPicker.launch(null) },
            onClose = model::closeSettings,
        )
    }
    if (state.requestGelbooruCredentials) {
        GelbooruCredentialsDialog(
            initialUserId = model.preferences.gelbooruUserId,
            initialApiKey = model.preferences.gelbooruApiKey,
            onSave = model::saveGelbooruCredentials,
            onDismiss = model::cancelGelbooruCredentials,
        )
    }
    if (state.requestRule34Credentials) {
        ProviderCredentialsDialog(
            provider = "Rule34.xxx",
            initialUserId = model.preferences.rule34UserId,
            initialApiKey = model.preferences.rule34ApiKey,
            onSave = model::saveRule34Credentials,
            onDismiss = model::cancelRule34Credentials,
        )
    }
    if (state.requestFavoritesUnlock) {
        SafetyPinEntryDialog(
            title = "Unlock Favorites",
            description = "Enter your Favorites PIN to continue.",
            onDismiss = model::cancelFavoritesUnlock,
            onVerify = model::verifyFavoritesUnlock,
            onVerified = {},
        )
    }
    confirmFavoriteRemoval?.let { post ->
        AlertDialog(
            onDismissRequest = { confirmFavoriteRemoval = null },
            title = { Text("Remove favorite?") },
            text = { Text("Remove this image from your local favorites?") },
            confirmButton = {
                TextButton(onClick = { model.removeFavorite(post); confirmFavoriteRemoval = null }) { Text("Remove") }
            },
            dismissButton = { TextButton(onClick = { confirmFavoriteRemoval = null }) { Text("Cancel") } },
        )
    }
    aboutPost?.let { post ->
        AboutDialog(
            post = post,
            onDismiss = { aboutPost = null },
            onTagClick = { tag ->
                aboutPost = null
                model.searchTag(tag)
            },
        )
    }
    state.releaseUpdate?.let { update ->
        val downloadedUpdateApk = state.downloadedUpdateApk
        AlertDialog(
            onDismissRequest = {
                if (!state.isDownloadingReleaseUpdate) {
                    model.dismissReleaseUpdate()
                }
            },
            title = { Text("Update available") },
            text = {
                Box(Modifier.heightIn(max = 320.dp)) {
                    DialogMascot(
                        Modifier
                            .align(Alignment.BottomEnd)
                            .size(width = 112.dp, height = 168.dp),
                    )
                    Column(
                        Modifier
                            .fillMaxWidth()
                            .padding(end = 88.dp)
                            .heightIn(max = 320.dp)
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Text("Waifu Gallery ${update.version}", fontWeight = FontWeight.SemiBold)
                        Text(update.notes.ifBlank { "A newer stable release is available." })
                        if (state.isDownloadingReleaseUpdate) {
                            val progress = state.releaseDownloadProgress
                            Text(if (progress == null) "Downloading APK..." else "Downloading APK... $progress%")
                            if (progress == null) {
                                LinearProgressIndicator(
                                    modifier = Modifier.fillMaxWidth(),
                                    color = Accent,
                                )
                            } else {
                                LinearProgressIndicator(
                                    progress = { progress / 100f },
                                    modifier = Modifier.fillMaxWidth(),
                                    color = Accent,
                                )
                            }
                        }
                        state.releaseDownloadError?.let { error ->
                            Text(error, color = MaterialTheme.colorScheme.error)
                        }
                    }
                }
            },
            confirmButton = {
                when {
                    downloadedUpdateApk != null -> TextButton(
                        onClick = { installUpdate(downloadedUpdateApk) },
                    ) {
                        Text("Install update")
                    }
                    state.isDownloadingReleaseUpdate -> TextButton(
                        onClick = {},
                        enabled = false,
                    ) {
                        Text("Downloading...")
                    }
                    else -> TextButton(onClick = model::downloadReleaseUpdate) {
                        Text(if (state.releaseDownloadError == null) "Download APK" else "Retry download")
                    }
                }
            },
            dismissButton = {
                TextButton(
                    onClick = model::dismissReleaseUpdate,
                    enabled = !state.isDownloadingReleaseUpdate,
                ) { Text("Later") }
            },
        )
    }
    if (state.showDownloadQueue) {
        DownloadQueueScreen(
            downloads = state.downloads,
            onOpen = model::openSavedDownload,
            onRetry = model::retryDownload,
            onRetryAll = model::retryAllFailedDownloads,
            onCancel = model::cancelDownload,
            onClearFinished = model::clearFinishedDownloads,
            onDismiss = model::closeDownloadQueue,
        )
    }
    state.notice?.let { message ->
        LaunchedEffect(message) {
            kotlinx.coroutines.delay(2200)
            model.dismissNotice()
        }
        Box(Modifier.fillMaxSize().padding(bottom = 24.dp), contentAlignment = Alignment.BottomCenter) {
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = Color(0xFF35323E),
                contentColor = Color.White,
            ) {
                Text(
                    message,
                    Modifier.padding(horizontal = 20.dp, vertical = 12.dp),
                    color = Color.White,
                )
            }
        }
    }
    }
}

@Composable
private fun HeaderBar(
    isDetail: Boolean,
    isGallery: Boolean,
    showHome: Boolean,
    searchVisible: Boolean,
    query: String,
    searchSuggestions: List<SearchSuggestion>,
    showSearchSuggestions: Boolean,
    onQueryChanged: (String) -> Unit,
    onSearchFocusChanged: (Boolean) -> Unit,
    onSearchFieldBoundsChanged: (Rect) -> Unit,
    onSuggestionSelected: (String) -> Unit,
    onRemoveRecentSearch: (String) -> Unit,
    onSearchSubmit: () -> Unit,
    onBack: () -> Unit,
    onHome: () -> Unit,
    onSearch: () -> Unit,
    onSave: () -> Unit,
    isFavorite: Boolean,
    onFavorite: () -> Unit,
    onSettings: () -> Unit,
    onOpenFilters: () -> Unit,
    onDownloads: () -> Unit,
    onFavorites: () -> Unit,
    onAbout: () -> Unit,
    canSave: Boolean,
) {
    var settingsMenuExpanded by remember { mutableStateOf(false) }
    Surface(color = Panel) {
        Row(Modifier.fillMaxWidth().statusBarsPadding().height(52.dp).padding(horizontal = 4.dp), verticalAlignment = Alignment.CenterVertically) {
            if (isGallery) {
                IconButton(onClick = onHome) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back to random")
                }
            } else if (searchVisible) {
                IconButton(onClick = onSearch) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back") }
            } else if (isDetail) {
                IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back to results") }
            }
            if (showHome) IconButton(onClick = onHome) { Icon(Icons.Default.Home, "Home") }
            if (searchVisible) {
                BoxWithConstraints(Modifier.weight(1f).height(44.dp)) {
                    BasicTextField(
                        value = query,
                        onValueChange = onQueryChanged,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(44.dp)
                            .onGloballyPositioned { onSearchFieldBoundsChanged(it.boundsInRoot()) }
                            .onFocusChanged { onSearchFocusChanged(it.isFocused) }
                            .clip(RoundedCornerShape(50.dp))
                            .background(Color(0xFF303038))
                            .padding(horizontal = 10.dp),
                        singleLine = true,
                        textStyle = MaterialTheme.typography.bodyLarge.copy(color = MaterialTheme.colorScheme.onSurface),
                        decorationBox = { innerTextField ->
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Search, contentDescription = null, tint = Color.LightGray)
                                Box(Modifier.weight(1f).padding(horizontal = 8.dp).offset(y = 2.dp)) {
                                    if (query.isEmpty()) {
                                        Text("Search name or tags", maxLines = 1, color = Color.LightGray, style = MaterialTheme.typography.bodyMedium)
                                    }
                                    innerTextField()
                                }
                                if (query.isNotEmpty()) {
                                    Icon(
                                        Icons.Default.Close,
                                        contentDescription = "Clear search",
                                        tint = Color.LightGray,
                                        modifier = Modifier
                                            .size(32.dp)
                                            .clickable { onQueryChanged("") }
                                            .padding(6.dp),
                                    )
                                }
                            }
                        },
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                        keyboardActions = KeyboardActions(onSearch = { onSearchSubmit() }),
                    )
                    if (showSearchSuggestions && searchSuggestions.isNotEmpty()) {
                        val density = androidx.compose.ui.platform.LocalDensity.current
                        val gapPx = with(density) { 8.dp.roundToPx() }
                        val popupPositionProvider = remember(gapPx) {
                            object : PopupPositionProvider {
                                override fun calculatePosition(
                                    anchorBounds: IntRect,
                                    windowSize: IntSize,
                                    layoutDirection: LayoutDirection,
                                    popupContentSize: IntSize,
                                ): IntOffset {
                                    val maxX = (windowSize.width - popupContentSize.width).coerceAtLeast(0)
                                    val left = if (layoutDirection == LayoutDirection.Ltr) {
                                        anchorBounds.left
                                    } else {
                                        anchorBounds.right - popupContentSize.width
                                    }
                                    return IntOffset(
                                        left.coerceIn(0, maxX),
                                        anchorBounds.bottom + gapPx,
                                    )
                                }
                            }
                        }
                        Popup(
                            popupPositionProvider = popupPositionProvider,
                            onDismissRequest = {},
                            properties = PopupProperties(
                                focusable = false,
                                dismissOnClickOutside = false,
                                dismissOnBackPress = false,
                            ),
                        ) {
                            Column(
                                Modifier
                                    .width(maxWidth)
                                    .heightIn(max = 280.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(Color(0xFF101116))
                                    .verticalScroll(rememberScrollState()),
                            ) {
                                searchSuggestions.forEach { suggestion ->
                                    Row(
                                        Modifier
                                            .fillMaxWidth()
                                            .heightIn(min = 48.dp)
                                            .padding(horizontal = 8.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        Row(
                                            Modifier
                                                .weight(1f)
                                                .clickable { onSuggestionSelected(suggestion.query) }
                                                .padding(horizontal = 8.dp, vertical = 12.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                        ) {
                                            Icon(
                                                if (suggestion.fromHistory) Icons.Default.History else Icons.Default.Search,
                                                contentDescription = if (suggestion.fromHistory) "Recent search" else "Search suggestion",
                                                tint = Color(0xFFB8A4FF),
                                            )
                                            Spacer(Modifier.width(12.dp))
                                            Text(
                                                suggestion.query.replace('_', ' '),
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                                modifier = Modifier.weight(1f),
                                            )
                                        }
                                        if (suggestion.fromHistory) {
                                            IconButton(onClick = { onRemoveRecentSearch(suggestion.query) }) {
                                                Icon(Icons.Default.Close, contentDescription = "Remove search history")
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            } else {
                if (!isDetail) IconButton(onClick = onSearch) { Icon(Icons.Default.Search, "Search") }
                Spacer(Modifier.weight(1f))
            }
            if (canSave && !searchVisible) IconButton(onClick = onSave) { Icon(Icons.Default.Download, "Save image") }
            if (canSave && !searchVisible) IconButton(onClick = onAbout) { Icon(Icons.Default.Info, "Media info") }
            if (canSave && !searchVisible) IconButton(onClick = onFavorite) {
                Icon(if (isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder, if (isFavorite) "Remove favorite" else "Add favorite", tint = if (isFavorite) Accent else MaterialTheme.colorScheme.onSurface)
            }
            Box {
                IconButton(onClick = { settingsMenuExpanded = true }) { Icon(Icons.Default.MoreVert, "More options") }
                DropdownMenu(expanded = settingsMenuExpanded, onDismissRequest = { settingsMenuExpanded = false }) {
                    if (isGallery) {
                        DropdownMenuItem(
                            text = { Text("Filters") },
                            onClick = { settingsMenuExpanded = false; onOpenFilters() },
                        )
                    }
                    DropdownMenuItem(
                        text = { Text("Settings") },
                        onClick = { settingsMenuExpanded = false; onSettings() },
                    )
                    DropdownMenuItem(
                        text = { Text("Downloads") },
                        onClick = { settingsMenuExpanded = false; onDownloads() },
                    )
                    DropdownMenuItem(
                        text = { Text("Favorites") },
                        onClick = { settingsMenuExpanded = false; onFavorites() },
                    )
                }
            }
        }
    }
}

@Composable
private fun DialogMascot(modifier: Modifier = Modifier) {
    Image(
        painter = painterResource(R.drawable.waifu_mascot_iro),
        contentDescription = null,
        modifier = modifier.graphicsLayer { alpha = 0.5f },
        contentScale = ContentScale.Fit,
    )
}

@Composable
@OptIn(ExperimentalMaterial3Api::class)
private fun RandomScreen(
    state: UiState,
    imageLoader: ImageLoader,
    modifier: Modifier = Modifier,
    mediaFullscreen: Boolean = false,
    onRefresh: () -> Unit,
    onFullscreenChanged: (Boolean) -> Unit = {},
    onVideoResolutionChanged: (Int) -> Unit = {},
) {
    val pullRefreshScrollState = rememberScrollableState { 0f }
    val randomContentModifier = Modifier
        .fillMaxSize()
        .then(
            if (mediaFullscreen) {
                Modifier
            } else {
                Modifier.scrollable(
                    state = pullRefreshScrollState,
                    orientation = Orientation.Vertical,
                    enabled = !state.isLoading,
                )
            },
        )
    val randomContent: @Composable BoxScope.() -> Unit = {
        Box(randomContentModifier, contentAlignment = Alignment.Center) {
            state.image?.let { post ->
                ImageFrame(
                    post.imageUrl,
                    post,
                    imageLoader,
                    Modifier.fillMaxSize(),
                    zoomEnabled = true,
                    showLoadingIndicator = !state.isLoading,
                    ambientMode = state.ambientMode,
                    autoLoadFullImage = state.autoLoadFullImage,
                    videoMaxHeight = state.videoMaxHeight,
                    mediaFullscreen = mediaFullscreen,
                    onFullscreenChanged = onFullscreenChanged,
                    onVideoResolutionChanged = onVideoResolutionChanged,
                )
            }
            if (state.image == null && !state.isLoading) Text("No image loaded")
            if (state.image == null && state.isLoading && !mediaFullscreen) {
                LoadingSpinner(Modifier.align(Alignment.Center))
            }
        }
    }
    if (mediaFullscreen) {
        Box(modifier.fillMaxSize(), content = randomContent)
    } else {
        PullToRefreshBox(
            isRefreshing = state.isLoading && state.image != null,
            onRefresh = { if (!state.isLoading) onRefresh() },
            modifier = modifier.fillMaxSize(),
            content = randomContent,
        )
    }
}

@Composable
@OptIn(ExperimentalMaterial3Api::class)
private fun GalleryScreen(
    state: UiState,
    imageLoader: ImageLoader,
    model: MainViewModel,
    modifier: Modifier = Modifier,
    showFilters: Boolean,
    onCloseFilters: () -> Unit,
) {
    val gridState = rememberLazyGridState()
    LaunchedEffect(state.page, state.galleryQuery, state.galleryProvider, state.rating) {
        gridState.scrollToItem(0)
    }
    Column(modifier.fillMaxSize().padding(horizontal = 10.dp)) {
        Text("${state.galleryProvider}  |  ${state.rating.label}", Modifier.padding(bottom = 5.dp), style = MaterialTheme.typography.labelSmall, color = Color.LightGray)
        PullToRefreshBox(
            isRefreshing = state.isLoading && state.gallery.isNotEmpty(),
            onRefresh = model::refresh,
            modifier = Modifier.weight(1f).fillMaxWidth(),
        ) {
            Box(Modifier.fillMaxSize()) {
                if (state.gallery.isNotEmpty()) {
                    LazyVerticalGrid(
                        state = gridState,
                        columns = GridCells.Adaptive(minSize = 145.dp),
                        contentPadding = PaddingValues(bottom = 8.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        items(state.gallery, key = { it.id }) { post ->
                            Card(
                                modifier = Modifier.fillMaxWidth().aspectRatio(0.95f).clickable { model.openDetail(post) },
                                shape = RoundedCornerShape(12.dp),
                                colors = CardDefaults.cardColors(containerColor = Panel),
                            ) {
                                Box(Modifier.fillMaxSize()) {
                                    ImageFrame(
                                        post.thumbnailUrl,
                                        post,
                                        imageLoader,
                                        Modifier.fillMaxSize(),
                                        allowThumbnailFallback = true,
                                    )
                                    if (post.mediaType == "video") {
                                        VideoPlayBadge(Modifier.align(Alignment.Center))
                                    }
                                }
                            }
                        }
                    }
                }
                if (state.isLoading && state.gallery.isEmpty()) Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    LoadingSpinner()
                }
                if (!state.isLoading && state.gallery.isEmpty()) Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    if (state.galleryProviderErrors.isEmpty()) {
                        Text("No images found")
                    } else {
                        Column(
                            Modifier.padding(horizontal = 24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Text("No results from available providers")
                            Text(
                                state.galleryProviderErrors.joinToString("\n"),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            TextButton(onClick = model::refresh) { Text("Try again") }
                        }
                    }
                }
            }
        }
        Row(Modifier.fillMaxWidth().padding(vertical = 5.dp), horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = { model.changePage(-1) }, enabled = state.page > 1) {
                Icon(Icons.AutoMirrored.Filled.NavigateBefore, contentDescription = "Previous page")
            }
            val pageCount = state.totalPages?.toString() ?: if (state.hasMore) "..." else state.page.toString()
            val imageCount = state.gallery.count { it.mediaType != "video" }
            val videoCount = state.gallery.size - imageCount
            val mediaCount = when (state.mediaFilter) {
                "video" -> "$videoCount videos"
                "png" -> "$imageCount PNG images"
                "all" -> "$imageCount images, $videoCount videos"
                else -> "$imageCount images"
            }
            Text("${state.page}/$pageCount  |  $mediaCount", Modifier.padding(horizontal = 8.dp), style = MaterialTheme.typography.labelMedium)
            IconButton(onClick = { model.changePage(1) }, enabled = state.hasMore) {
                Icon(Icons.AutoMirrored.Filled.NavigateNext, contentDescription = "Next page")
            }
        }
    }
    if (showFilters) {
        GalleryFiltersDialog(
            selectedProvider = state.galleryProvider,
            selectedRating = state.rating,
            allowNsfw = state.allowNsfw,
            onDismiss = onCloseFilters,
            onApply = { provider, rating ->
                onCloseFilters()
                model.setGalleryFilters(provider, rating)
            },
        )
    }
}

@Composable
private fun VideoPlayBadge(
    modifier: Modifier = Modifier,
    label: String? = null,
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(50.dp),
        color = Color(0xCC15151A),
    ) {
        Row(
            modifier = Modifier.padding(
                horizontal = if (label == null) 8.dp else 10.dp,
                vertical = 6.dp,
            ),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                Icons.Default.PlayArrow,
                contentDescription = if (label == null) "Video" else null,
                modifier = Modifier.size(22.dp),
                tint = Color.White,
            )
            if (label != null) {
                Text(
                    label,
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.White,
                )
            }
        }
    }
}

@Composable
private fun GalleryFiltersDialog(
    selectedProvider: String,
    selectedRating: RatingFilter,
    allowNsfw: Boolean,
    onDismiss: () -> Unit,
    onApply: (String, RatingFilter) -> Unit,
) {
    var provider by remember(selectedProvider) { mutableStateOf(selectedProvider) }
    var rating by remember(selectedRating) { mutableStateOf(selectedRating) }
    var providerMenu by remember { mutableStateOf(false) }
    var ratingMenu by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Filters") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("Provider", fontWeight = FontWeight.SemiBold)
                Box {
                    OutlinedButton(onClick = { providerMenu = true }, modifier = Modifier.fillMaxWidth()) {
                        Text(provider, Modifier.weight(1f))
                        Icon(Icons.Default.ArrowDropDown, contentDescription = "Choose provider")
                    }
                    DropdownMenu(expanded = providerMenu, onDismissRequest = { providerMenu = false }) {
                        listOf("All", "Danbooru", "yande.re", "Gelbooru", "Rule34.xxx").forEach { option ->
                            DropdownMenuItem(
                                text = { Text(option) },
                                trailingIcon = { if (provider == option) Icon(Icons.Default.Check, contentDescription = "Selected") },
                                onClick = { provider = option; providerMenu = false },
                            )
                        }
                    }
                }

                Text("Rating", fontWeight = FontWeight.SemiBold)
                if (!allowNsfw) {
                    Text(
                        "Enable NSFW results in Settings to use other ratings.",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.LightGray,
                    )
                }
                Box {
                    OutlinedButton(onClick = { ratingMenu = true }, modifier = Modifier.fillMaxWidth()) {
                        Text(rating.label, Modifier.weight(1f))
                        Icon(Icons.Default.ArrowDropDown, contentDescription = "Choose rating")
                    }
                    DropdownMenu(expanded = ratingMenu, onDismissRequest = { ratingMenu = false }) {
                        RatingFilter.entries.filter { allowNsfw || it == RatingFilter.SFW }.forEach { option ->
                            DropdownMenuItem(
                                text = { Text(option.label) },
                                trailingIcon = { if (rating == option) Icon(Icons.Default.Check, contentDescription = "Selected") },
                                onClick = { rating = option; ratingMenu = false },
                            )
                        }
                    }
                }
            }
        },
        confirmButton = { Button(onClick = { onApply(provider, rating) }) { Text("Apply") } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } },
    )
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun FavoritesScreen(
    state: UiState,
    imageLoader: ImageLoader,
    model: MainViewModel,
    modifier: Modifier = Modifier,
    onRequestRemoval: (ImagePost) -> Unit,
    onClose: () -> Unit,
) {
    var favoritesFilterDialogVisible by remember { mutableStateOf(false) }
    val mediaFilteredFavorites = state.favorites.filter { post ->
        model.parentalAllows(post) && when (state.favoritesMediaFilter) {
            "image" -> post.mediaType != "video"
            "video" -> post.mediaType == "video"
            "png" -> post.mediaType != "video" && post.extension.equals("png", ignoreCase = true) &&
                post.tags.any { it.equals("transparent_png", ignoreCase = true) }
            else -> true
        }
    }
    val visibleFavorites = orderedFavorites(
        mediaFilteredFavorites,
        newestFirst = state.favoritesSortOrder == "newest",
    )
    val imageCount = visibleFavorites.count { it.mediaType != "video" }
    val videoCount = visibleFavorites.size - imageCount
    val visibleIds = visibleFavorites.mapTo(mutableSetOf()) { it.id }
    var selectedIds by remember { mutableStateOf(emptySet<String>()) }
    var menuPostId by remember { mutableStateOf<String?>(null) }
    var confirmSelectedRemoval by remember { mutableStateOf(false) }
    var confirmSelectedDownload by remember { mutableStateOf(false) }
    val selectedPosts = visibleFavorites.filter { it.id in selectedIds }
    val selectionActive = selectedIds.isNotEmpty()

    LaunchedEffect(visibleIds) {
        val retained = selectedIds intersect visibleIds
        if (retained != selectedIds) {
            selectedIds = retained
            if (retained.isEmpty()) menuPostId = null
        }
    }

    Surface(modifier.fillMaxSize(), color = AppBackground) {
        Column(Modifier.fillMaxSize()) {
            Row(
                Modifier.fillMaxWidth().statusBarsPadding().height(64.dp).padding(horizontal = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconButton(onClick = onClose) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back to gallery")
                }
                Column(Modifier.weight(1f)) {
                    Text("Favorites", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold)
                    Text(
                        if (selectionActive) "${selectedIds.size} selected"
                        else "$imageCount images, $videoCount videos",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                if (selectionActive) {
                    IconButton(
                        onClick = {
                            selectedIds = if (selectedIds.size == visibleIds.size) {
                                emptySet()
                            } else {
                                visibleIds
                            }
                        },
                    ) {
                        Icon(Icons.Default.SelectAll, contentDescription = "Select all images")
                    }
                    IconButton(onClick = { confirmSelectedRemoval = true }) {
                        Icon(Icons.Default.Delete, contentDescription = "Remove selected favorites")
                    }
                    IconButton(onClick = { confirmSelectedDownload = true }) {
                        Icon(Icons.Default.Download, contentDescription = "Download selected images")
                    }
                } else {
                    IconButton(onClick = { favoritesFilterDialogVisible = true }) {
                        Icon(Icons.Default.FilterList, contentDescription = "Filter and sort favorites")
                    }
                }
            }
            if (visibleFavorites.isEmpty()) {
                Box(
                    Modifier.weight(1f).fillMaxWidth().navigationBarsPadding(),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        if (state.favorites.isEmpty()) "No favorites yet"
                        else "No favorites match the current filters",
                    )
                }
            } else {
                LazyVerticalGrid(
                    modifier = Modifier.weight(1f).fillMaxWidth().navigationBarsPadding(),
                    columns = GridCells.Adaptive(minSize = 145.dp),
                    contentPadding = PaddingValues(start = 10.dp, end = 10.dp, top = 8.dp, bottom = 10.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    items(visibleFavorites, key = { it.id }) { post ->
                        val isSelected = post.id in selectedIds
                        Box(Modifier.fillMaxWidth().aspectRatio(0.95f)) {
                            ImageFrame(
                                post.thumbnailUrl,
                                post,
                                imageLoader,
                                Modifier.fillMaxSize().combinedClickable(
                                    onClick = {
                                        if (selectionActive) {
                                            selectedIds = if (isSelected) selectedIds - post.id else selectedIds + post.id
                                        } else {
                                            model.openDetail(post)
                                        }
                                    },
                                    onLongClick = { menuPostId = post.id },
                                    onLongClickLabel = "Favorite actions",
                                ),
                                allowThumbnailFallback = true,
                                showMetadata = false,
                                imageCacheEnabled = state.favoritesImageCacheEnabled,
                            )
                            if (post.mediaType == "video") {
                                VideoPlayBadge(
                                    modifier = Modifier.align(Alignment.Center),
                                    label = "VIDEO",
                                )
                            }
                            IconButton(
                                onClick = { onRequestRemoval(post) },
                                modifier = Modifier.align(Alignment.TopEnd),
                            ) {
                                Icon(Icons.Default.Favorite, "Remove from favorites", tint = Accent)
                            }
                            if (selectionActive) {
                                Checkbox(
                                    checked = isSelected,
                                    onCheckedChange = { checked ->
                                        selectedIds = if (checked) selectedIds + post.id else selectedIds - post.id
                                    },
                                    modifier = Modifier.align(Alignment.TopStart).padding(4.dp),
                                )
                            }
                            DropdownMenu(
                                expanded = menuPostId == post.id,
                                onDismissRequest = { menuPostId = null },
                            ) {
                                DropdownMenuItem(
                                    text = { Text("Download") },
                                    leadingIcon = { Icon(Icons.Default.Download, contentDescription = null) },
                                    onClick = {
                                        model.queueFavoriteDownloads(listOf(post))
                                        menuPostId = null
                                    },
                                )
                                DropdownMenuItem(
                                    text = { Text(if (isSelected) "Deselect image" else "Select image") },
                                    leadingIcon = {
                                        Icon(
                                            if (isSelected) Icons.Default.Check else Icons.Default.SelectAll,
                                            contentDescription = null,
                                        )
                                    },
                                    onClick = {
                                        selectedIds = if (isSelected) selectedIds - post.id else selectedIds + post.id
                                        menuPostId = null
                                    },
                                )
                                DropdownMenuItem(
                                    text = { Text("Remove from favorites") },
                                    leadingIcon = { Icon(Icons.Default.Delete, contentDescription = null) },
                                    onClick = {
                                        menuPostId = null
                                        onRequestRemoval(post)
                                    },
                                )
                            }
                        }
                    }
                }
            }
        }
    }
    if (favoritesFilterDialogVisible) {
        Dialog(
            onDismissRequest = { favoritesFilterDialogVisible = false },
            properties = DialogProperties(usePlatformDefaultWidth = false),
        ) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp)
                    .widthIn(max = 360.dp),
                shape = RoundedCornerShape(20.dp),
                color = Panel,
                tonalElevation = 0.dp,
            ) {
                Column(
                    Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Text("Favorites filters", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                    Spacer(Modifier.height(4.dp))
                    Text(
                        "Media type",
                        Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    listOf("all" to "Show All", "image" to "Image Only", "video" to "Video Only", "png" to "PNG Only")
                        .forEach { (value, label) ->
                            FavoritesFilterOption(
                                label = label,
                                selected = state.favoritesMediaFilter == value,
                                onClick = {
                                    model.setFavoritesMediaFilter(value)
                                    favoritesFilterDialogVisible = false
                                },
                            )
                        }
                    HorizontalDivider(Modifier.padding(vertical = 4.dp))
                    Text(
                        "Time",
                        Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    listOf("newest" to "Newest first", "oldest" to "Oldest first")
                        .forEach { (value, label) ->
                            FavoritesFilterOption(
                                label = label,
                                selected = state.favoritesSortOrder == value,
                                onClick = {
                                    model.setFavoritesSortOrder(value)
                                    favoritesFilterDialogVisible = false
                                },
                            )
                        }
                }
            }
        }
    }
    if (confirmSelectedRemoval) {
        AlertDialog(
            onDismissRequest = { confirmSelectedRemoval = false },
            title = { Text("Remove selected favorites?") },
            text = { Text("Remove ${selectedPosts.size} selected media from your favorites?") },
            confirmButton = {
                TextButton(onClick = {
                    model.removeFavorites(selectedPosts)
                    selectedIds = emptySet()
                    confirmSelectedRemoval = false
                }) { Text("Remove") }
            },
            dismissButton = {
                TextButton(onClick = { confirmSelectedRemoval = false }) { Text("Cancel") }
            },
        )
    }
    if (confirmSelectedDownload) {
        AlertDialog(
            onDismissRequest = { confirmSelectedDownload = false },
            title = { Text("Download selected favorites?") },
            text = { Text("Add all ${selectedPosts.size} selected media to the download queue?") },
            confirmButton = {
                TextButton(onClick = {
                    model.queueFavoriteDownloads(selectedPosts)
                    confirmSelectedDownload = false
                }) { Text("Yes") }
            },
            dismissButton = {
                TextButton(onClick = { confirmSelectedDownload = false }) { Text("No") }
            },
        )
    }
}

@Composable
private fun FavoritesFilterOption(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
) {
    Row(
        Modifier
            .fillMaxWidth()
            .height(48.dp)
            .clip(RoundedCornerShape(10.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (selected) {
            Icon(Icons.Default.Check, contentDescription = "Selected", tint = MaterialTheme.colorScheme.primary)
        } else {
            Spacer(Modifier.size(24.dp))
        }
        Spacer(Modifier.width(12.dp))
        Text(label, style = MaterialTheme.typography.bodyLarge)
    }
}

@Composable
private fun SafetyPinEntryDialog(
    title: String,
    description: String,
    confirmLabel: String = "Unlock",
    onDismiss: () -> Unit,
    onVerify: (String) -> AppPreferences.PinVerification,
    onVerified: () -> Unit,
) {
    var pin by rememberSaveable { mutableStateOf("") }
    var error by rememberSaveable { mutableStateOf("") }
    var isVerifying by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    AlertDialog(
        onDismissRequest = { if (!isVerifying) onDismiss() },
        title = { Text(title) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(description)
                OutlinedTextField(
                    value = pin,
                    onValueChange = { value ->
                        pin = value.filter { it in '0'..'9' }.take(12)
                        error = ""
                    },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    label = { Text("PIN") },
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.NumberPassword,
                        imeAction = ImeAction.Done,
                    ),
                )
                if (error.isNotBlank()) {
                    Text(error, color = MaterialTheme.colorScheme.error)
                }
            }
        },
        confirmButton = {
            TextButton(
                enabled = pin.length in 4..12 && !isVerifying,
                onClick = {
                    isVerifying = true
                    scope.launch {
                        try {
                            val result = withContext(Dispatchers.Default) { onVerify(pin) }
                            if (result.accepted) {
                                onVerified()
                            } else {
                                error = if (result.retryAfterSeconds > 0) {
                                    "Too many attempts. Try again in ${result.retryAfterSeconds} seconds."
                                } else {
                                    "The PIN is incorrect."
                                }
                            }
                        } catch (failure: Exception) {
                            error = failure.message ?: "Could not verify the PIN."
                        } finally {
                            isVerifying = false
                        }
                    }
                },
            ) {
                Text(if (isVerifying) "Checking..." else confirmLabel)
            }
        },
        dismissButton = {
            TextButton(enabled = !isVerifying, onClick = onDismiss) { Text("Cancel") }
        },
    )
}

@Composable
private fun DetailScreen(
    state: UiState,
    imageLoader: ImageLoader,
    onPageSelected: (Int) -> Unit,
    onLoadAdjacentPage: (Int) -> Unit,
    modifier: Modifier = Modifier,
    mediaFullscreen: Boolean = false,
    onFullscreenChanged: (Boolean) -> Unit = {},
    onVideoResolutionChanged: (Int) -> Unit = {},
) {
    val posts = state.detailPosts
    val selectedIndex = posts.indexOfFirst { it.id == state.detailImage?.id }.coerceAtLeast(0)
    val pagerState = rememberPagerState(initialPage = selectedIndex, pageCount = { posts.size.coerceAtLeast(1) })
    val pagerScope = rememberCoroutineScope()

    LaunchedEffect(pagerState.currentPage, posts) {
        posts.getOrNull(pagerState.currentPage)?.let { post ->
            if (post.id != state.detailImage?.id) onPageSelected(pagerState.currentPage)
        }
    }
    LaunchedEffect(selectedIndex) {
        if (selectedIndex != pagerState.currentPage) pagerState.scrollToPage(selectedIndex)
    }
    LaunchedEffect(pagerState.currentPage, posts.size, state.detailFirstPage, state.detailLastPage, state.detailLoadingPrevious, state.detailLoadingNext, state.detailPreviousFailed, state.detailNextFailed) {
        if (posts.isEmpty()) return@LaunchedEffect
        if (!state.detailNextFailed && pagerState.currentPage >= posts.lastIndex - 2 && (state.totalPages?.let { state.detailLastPage < it } ?: state.detailHasMore)) {
            onLoadAdjacentPage(1)
        }
        if (!state.detailPreviousFailed && pagerState.currentPage <= 1 && state.detailFirstPage > 1) onLoadAdjacentPage(-1)
    }

    Column(modifier.fillMaxSize()) {
        Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
        if (posts.isNotEmpty()) {
            HorizontalPager(
                state = pagerState,
                modifier = Modifier.fillMaxSize(),
                beyondViewportPageCount = 1,
                key = { page -> posts[page].id },
            ) { page ->
                val post = posts[page]
                ImageFrame(
                    post.imageUrl,
                    post,
                    imageLoader,
                    Modifier.fillMaxSize(),
                    zoomEnabled = true,
                    showLoadingIndicator = true,
                    showMetadata = false,
                    ambientMode = state.ambientMode,
                    autoLoadFullImage = state.autoLoadFullImage,
                    playbackAllowed = page == pagerState.currentPage,
                    videoMaxHeight = state.videoMaxHeight,
                    mediaFullscreen = mediaFullscreen,
                    onFullscreenChanged = onFullscreenChanged,
                    onVideoResolutionChanged = onVideoResolutionChanged,
                )
            }
        } else {
            state.detailImage?.let { post ->
                ImageFrame(
                    post.imageUrl,
                    post,
                    imageLoader,
                    Modifier.fillMaxSize(),
                    zoomEnabled = true,
                    ambientMode = state.ambientMode,
                    autoLoadFullImage = state.autoLoadFullImage,
                    videoMaxHeight = state.videoMaxHeight,
                    mediaFullscreen = mediaFullscreen,
                    onFullscreenChanged = onFullscreenChanged,
                    onVideoResolutionChanged = onVideoResolutionChanged,
                )
            }
        }
        }
        if (posts.isNotEmpty() && !mediaFullscreen) {
            val absoluteIndex = (state.detailFirstPage - 1) * 50 + pagerState.currentPage + 1
            val total = state.totalResults ?: state.totalPages?.times(50)
            Surface(
                Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 6.dp),
                color = Panel,
                shape = RoundedCornerShape(12.dp),
            ) {
                Row(
                    Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center,
                ) {
                    if (state.detailOrigin == AppScreen.FAVORITES) {
                        IconButton(
                            onClick = { pagerScope.launch { pagerState.animateScrollToPage(pagerState.currentPage - 1) } },
                            enabled = pagerState.currentPage > 0,
                        ) { Icon(Icons.AutoMirrored.Filled.NavigateBefore, contentDescription = "Previous favorite") }
                    }
                    if (state.detailLoadingNext || state.detailLoadingPrevious) {
                        CircularProgressIndicator(color = Accent, modifier = Modifier.size(14.dp), strokeWidth = 2.dp)
                        Spacer(Modifier.width(8.dp))
                    }
                    Text("$absoluteIndex/${total ?: "..."}", style = MaterialTheme.typography.labelMedium)
                    if (state.detailOrigin == AppScreen.FAVORITES) {
                        IconButton(
                            onClick = { pagerScope.launch { pagerState.animateScrollToPage(pagerState.currentPage + 1) } },
                            enabled = pagerState.currentPage < posts.lastIndex,
                        ) { Icon(Icons.AutoMirrored.Filled.NavigateNext, contentDescription = "Next favorite") }
                    }
                }
            }
        }
    }
}

@Composable
@OptIn(ExperimentalMaterial3Api::class)
private fun ImageFrame(
    url: String,
    post: ImagePost,
    imageLoader: ImageLoader,
    modifier: Modifier = Modifier,
    allowThumbnailFallback: Boolean = false,
    imageCacheEnabled: Boolean = true,
    zoomEnabled: Boolean = false,
    autoLoadFullImage: Boolean = false,
    showLoadingIndicator: Boolean = false,
    showMetadata: Boolean = true,
    ambientMode: Boolean = false,
    playbackAllowed: Boolean = true,
    videoMaxHeight: Int = 0,
    mediaFullscreen: Boolean = false,
    onFullscreenChanged: (Boolean) -> Unit = {},
    onVideoResolutionChanged: (Int) -> Unit = {},
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val activity = remember(context) { context.findActivity() }
    val metadataControlInset = if (
        post.mediaType == "video" && !allowThumbnailFallback && !mediaFullscreen
    ) 78.dp else 0.dp
    var candidateIndex by remember(post.id, url) { mutableStateOf(0) }
    var showOriginal by remember(post.id) { mutableStateOf(false) }
    var previewLoaded by remember(post.id) { mutableStateOf(false) }
    var loadedPreviewUrl by remember(post.id, url) { mutableStateOf<String?>(null) }
    var imageLoadError by remember(post.id, url) { mutableStateOf(false) }
    var loadingDots by remember(post.id) { mutableIntStateOf(0) }
    val candidates = when {
        allowThumbnailFallback ->
            (listOf(post.thumbnailUrl) + post.thumbnailCandidates)
                .filter { it.isNotBlank() && it != post.imageUrl }
                .distinct()
        post.mediaType != "video" && zoomEnabled && !showOriginal ->
            post.mediumPreviewCandidates()
        else -> emptyList()
    }.ifEmpty { listOf(if (showOriginal) post.imageUrl else url) }
    val displayedUrl = candidates[candidateIndex.coerceAtMost(candidates.lastIndex)]
    val thumbnailPlaceholderUrl = post.thumbnailUrl.takeIf {
        post.mediaType == "image" &&
            zoomEnabled &&
            playbackAllowed &&
            !allowThumbnailFallback &&
            it.isNotBlank() &&
            it != post.imageUrl &&
            it != displayedUrl
    }
    val canLoadOriginal = post.mediaType != "video" &&
        zoomEnabled &&
        !allowThumbnailFallback &&
        !showOriginal &&
        post.thumbnailCandidates.any { it != post.imageUrl }
    var imageLoading by remember(post.id, url) { mutableStateOf(true) }
    LaunchedEffect(autoLoadFullImage, previewLoaded, canLoadOriginal, showOriginal) {
        if (autoLoadFullImage && previewLoaded && canLoadOriginal && !showOriginal) {
            showOriginal = true
            imageLoading = true
        }
    }
    LaunchedEffect(showOriginal, imageLoading) {
        if (showOriginal && imageLoading) {
            while (true) {
                loadingDots = loadingDots % 3 + 1
                delay(450)
            }
        } else {
            loadingDots = 0
        }
    }
    var fullscreenControlsVisible by remember(post.id) { mutableStateOf(true) }
    var fullscreenControlsInteraction by remember(post.id) { mutableIntStateOf(0) }
    val showFullscreenImageControls =
        !mediaFullscreen || post.mediaType != "image" || fullscreenControlsVisible
    var thumbnailPlaceholderLoaded by remember(
        post.id,
        displayedUrl,
        thumbnailPlaceholderUrl,
    ) { mutableStateOf(false) }
    var zoom by remember(post.id) { mutableFloatStateOf(1f) }
    var pan by remember(post.id) { mutableStateOf(Offset.Zero) }
    var animateDoubleTapZoom by remember(post.id) { mutableStateOf(false) }
    var doubleTapZoomAnimationKey by remember(post.id) { mutableIntStateOf(0) }
    val zoomAnimationSpec = if (animateDoubleTapZoom) {
        tween<Float>(durationMillis = 280, easing = FastOutSlowInEasing)
    } else {
        snap<Float>()
    }
    val displayedZoom by animateFloatAsState(
        targetValue = zoom,
        animationSpec = zoomAnimationSpec,
        label = "imageZoom",
    )
    val displayedPanX by animateFloatAsState(
        targetValue = pan.x,
        animationSpec = zoomAnimationSpec,
        label = "imagePanX",
    )
    val displayedPanY by animateFloatAsState(
        targetValue = pan.y,
        animationSpec = zoomAnimationSpec,
        label = "imagePanY",
    )
    var viewportSize by remember(post.id) { mutableStateOf(IntSize.Zero) }
    fun constrainPan(offset: Offset, scale: Float): Offset {
        val viewportWidth = viewportSize.width.toFloat()
        val viewportHeight = viewportSize.height.toFloat()
        if (viewportWidth <= 0f || viewportHeight <= 0f) return Offset.Zero
        val imageWidth = post.width.takeIf { it > 0 }?.toFloat() ?: viewportWidth
        val imageHeight = post.height.takeIf { it > 0 }?.toFloat() ?: viewportHeight
        val fitScale = min(viewportWidth / imageWidth, viewportHeight / imageHeight)
        val maxPanX = ((imageWidth * fitScale * scale - viewportWidth) / 2f).coerceAtLeast(0f)
        val maxPanY = ((imageHeight * fitScale * scale - viewportHeight) / 2f).coerceAtLeast(0f)
        return Offset(
            offset.x.coerceIn(-maxPanX, maxPanX),
            offset.y.coerceIn(-maxPanY, maxPanY),
        )
    }
    val transformState = rememberTransformableState { centroid, zoomChange, panChange, _ ->
        animateDoubleTapZoom = false
        val previousZoom = zoom
        val newZoom = (previousZoom * zoomChange).coerceIn(1f, 6f)
        zoom = newZoom
        pan = if (newZoom <= 1f) {
            Offset.Zero
        } else {
            val center = Offset(viewportSize.width / 2f, viewportSize.height / 2f)
            panAfterCentroidZoom(
                currentPan = pan,
                centroid = centroid,
                viewportCenter = center,
                zoomChange = newZoom / previousZoom,
                panChange = panChange,
            ).let { constrainPan(it, newZoom) }
        }
    }
    val currentZoom by rememberUpdatedState(zoom)
    val currentPan by rememberUpdatedState(pan)
    val zoomGesture = if (zoomEnabled) {
        Modifier
            .pointerInput(post.id, mediaFullscreen) {
                detectTapGestures(
                    onTap = {
                        if (mediaFullscreen && post.mediaType == "image") {
                            fullscreenControlsVisible = true
                            fullscreenControlsInteraction++
                        }
                    },
                    onDoubleTap = { tap ->
                        animateDoubleTapZoom = true
                        doubleTapZoomAnimationKey++
                        val oldZoom = currentZoom
                        if (oldZoom > 1f) {
                            zoom = 1f
                            pan = Offset.Zero
                        } else {
                            val newZoom = 2.5f
                            val ratio = newZoom / oldZoom
                            val centerX = size.width / 2f
                            val centerY = size.height / 2f
                            pan = Offset(
                                (tap.x - centerX) * (1f - ratio) + currentPan.x * ratio,
                                (tap.y - centerY) * (1f - ratio) + currentPan.y * ratio,
                            ).let { constrainPan(it, newZoom) }
                            zoom = newZoom
                        }
                    },
                )
            }
            .transformable(
                state = transformState,
                canPan = { zoom > 1f },
            )
    } else Modifier
    var videoPlaying by remember(post.id) { mutableStateOf(false) }
    var videoStarted by remember(post.id) { mutableStateOf(false) }
    var videoPrepared by remember(post.id) { mutableStateOf(false) }
    var videoView by remember(post.id) { mutableStateOf<android.widget.VideoView?>(null) }
    val currentVideoPlaying by rememberUpdatedState(videoPlaying)
    var videoDuration by remember(post.id) { mutableStateOf(0) }
    var videoPosition by remember(post.id) { mutableStateOf(0) }
    var videoError by remember(post.id) { mutableStateOf(false) }
    var videoBuffering by remember(post.id) { mutableStateOf(false) }
    var videoCompleted by remember(post.id) { mutableStateOf(false) }
    var previousVideoMaxHeight by remember(post.id) { mutableIntStateOf(videoMaxHeight) }
    var pendingVideoPosition by remember(post.id) { mutableIntStateOf(0) }
    var videoResolutionMenuExpanded by remember(post.id) { mutableStateOf(false) }
    var videoFeedback by remember(post.id) { mutableStateOf<String?>(null) }
    fun resumeVideo() {
        if (videoCompleted) {
            videoView?.seekTo(0)
            videoPosition = 0
            videoCompleted = false
        }
        videoPlaying = true
    }
    LaunchedEffect(videoFeedback) {
        if (videoFeedback != null) {
            delay(900)
            videoFeedback = null
        }
    }
    LaunchedEffect(doubleTapZoomAnimationKey, animateDoubleTapZoom) {
        if (animateDoubleTapZoom) {
            delay(280)
            animateDoubleTapZoom = false
        }
    }
    LaunchedEffect(
        mediaFullscreen,
        post.mediaType,
        fullscreenControlsVisible,
        fullscreenControlsInteraction,
    ) {
        if (mediaFullscreen && post.mediaType == "image" && fullscreenControlsVisible) {
            delay(3_000)
            fullscreenControlsVisible = false
        } else if (!mediaFullscreen || post.mediaType != "image") {
            fullscreenControlsVisible = true
        }
    }
    LaunchedEffect(post.id, playbackAllowed) {
        if (!playbackAllowed) {
            videoPlaying = false
            videoStarted = false
            videoPrepared = false
            videoError = false
            videoBuffering = false
        }
    }
    LaunchedEffect(post.id, videoMaxHeight) {
        if (previousVideoMaxHeight != videoMaxHeight) {
            if (videoStarted && playbackAllowed) {
                pendingVideoPosition = videoPosition
                videoPrepared = false
            }
            previousVideoMaxHeight = videoMaxHeight
        }
    }
    LaunchedEffect(videoPlaying, videoView) {
        while (videoPlaying) {
            val player = videoView ?: break
            videoPosition = player.currentPosition.coerceAtLeast(0)
            delay(500)
        }
    }
    DisposableEffect(lifecycleOwner, post.id) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_PAUSE) videoPlaying = false
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }
    Box(
        modifier
            .background(if (mediaFullscreen && post.mediaType == "image") Color.Black else Color.Transparent)
            .onSizeChanged { viewportSize = IntSize(it.width, it.height) }
            .then(if (post.mediaType == "video") Modifier else zoomGesture),
        contentAlignment = Alignment.Center,
    ) {
        if (ambientMode && !(mediaFullscreen && post.mediaType == "image")) AsyncImage(
            model = ImageRequest.Builder(LocalContext.current)
                .data(if (post.mediaType == "video") post.thumbnailUrl else thumbnailPlaceholderUrl ?: displayedUrl)
                .diskCachePolicy(if (imageCacheEnabled) CachePolicy.ENABLED else CachePolicy.DISABLED)
                .memoryCachePolicy(if (imageCacheEnabled) CachePolicy.ENABLED else CachePolicy.DISABLED)
                .build(),
            imageLoader = imageLoader,
            contentDescription = null,
            modifier = Modifier.fillMaxSize().blur(28.dp).graphicsLayer { scaleX = 1.12f; scaleY = 1.12f },
            contentScale = ContentScale.Crop,
        )
        if (showOriginal && (imageLoading || imageLoadError) && loadedPreviewUrl != null) {
            AsyncImage(
                model = ImageRequest.Builder(context)
                    .data(loadedPreviewUrl)
                    .diskCachePolicy(if (imageCacheEnabled) CachePolicy.ENABLED else CachePolicy.DISABLED)
                    .memoryCachePolicy(if (imageCacheEnabled) CachePolicy.ENABLED else CachePolicy.DISABLED)
                    .build(),
                imageLoader = imageLoader,
                contentDescription = "${post.provider} image preview",
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Fit,
            )
        }
        if (thumbnailPlaceholderUrl != null) {
            AsyncImage(
                model = ImageRequest.Builder(context)
                    .data(thumbnailPlaceholderUrl)
                    .diskCachePolicy(if (imageCacheEnabled) CachePolicy.ENABLED else CachePolicy.DISABLED)
                    .memoryCachePolicy(if (imageCacheEnabled) CachePolicy.ENABLED else CachePolicy.DISABLED)
                    .build(),
                imageLoader = imageLoader,
                contentDescription = null,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Fit,
                onSuccess = { thumbnailPlaceholderLoaded = true },
                onError = { thumbnailPlaceholderLoaded = false },
            )
        }
        if (post.mediaType == "video" && videoStarted && playbackAllowed && !allowThumbnailFallback && !videoError) {
            key(videoMaxHeight) {
                AndroidView(
                    modifier = Modifier.fillMaxSize(),
                    factory = { context ->
                        android.widget.VideoView(context).apply {
                        val playerView = this
                        videoView = playerView
                        val audioManager = context.getSystemService(Context.AUDIO_SERVICE) as AudioManager
                        var volumeDrag = 0f
                        val gestureDetector = GestureDetector(context, object : GestureDetector.SimpleOnGestureListener() {
                            override fun onDown(event: MotionEvent): Boolean = true

                            override fun onDoubleTap(event: MotionEvent): Boolean {
                                val duration = playerView.duration
                                if (duration <= 0) return false
                                val forward = event.x >= playerView.width / 2f
                                val destination = (playerView.currentPosition + (if (forward) 5_000 else -5_000))
                                    .coerceIn(0, (duration - 1).coerceAtLeast(0))
                                playerView.seekTo(destination)
                                videoFeedback = if (forward) "+5 seconds" else "-5 seconds"
                                return true
                            }

                            override fun onScroll(
                                first: MotionEvent?,
                                current: MotionEvent,
                                distanceX: Float,
                                distanceY: Float,
                            ): Boolean {
                                val start = first ?: return false
                                if (abs(distanceY) <= abs(distanceX)) return false
                                if (start.x < playerView.width / 2f) {
                                    val currentActivity = activity ?: return false
                                    val window = currentActivity.window
                                    val params = window.attributes
                                    val brightness = if (params.screenBrightness >= 0f) {
                                        params.screenBrightness
                                    } else {
                                        currentActivity.currentScreenBrightness()
                                    }
                                    params.screenBrightness =
                                        (brightness + distanceY / playerView.height.coerceAtLeast(1).toFloat()).coerceIn(0.01f, 1f)
                                    window.attributes = params
                                    videoFeedback = "Brightness ${(params.screenBrightness * 100).toInt()}%"
                                } else {
                                    val maximum = audioManager.getStreamMaxVolume(AudioManager.STREAM_MUSIC)
                                    if (maximum <= 0) return false
                                    volumeDrag += distanceY
                                    val pixelsPerStep = (playerView.height.toFloat() / maximum / 2f).coerceAtLeast(8f)
                                    val steps = (volumeDrag / pixelsPerStep).toInt()
                                    if (steps != 0) {
                                        volumeDrag -= steps * pixelsPerStep
                                        val volume = (audioManager.getStreamVolume(AudioManager.STREAM_MUSIC) + steps)
                                            .coerceIn(0, maximum)
                                        audioManager.setStreamVolume(AudioManager.STREAM_MUSIC, volume, 0)
                                    }
                                    val volume = audioManager.getStreamVolume(AudioManager.STREAM_MUSIC)
                                    videoFeedback = "Volume ${volume * 100 / maximum}%"
                                }
                                return true
                            }
                        })
                        setOnTouchListener { _, event ->
                            gestureDetector.onTouchEvent(event)
                            false
                        }
                        val headers = when (post.provider) {
                            "Gelbooru" -> mapOf("Referer" to "https://gelbooru.com/")
                            "Rule34.xxx" -> mapOf("Referer" to "https://rule34.xxx/")
                            else -> emptyMap()
                        }
                        val videoUrl = if (videoMaxHeight > 0) {
                            post.videoVariants
                                .filter { it.height in 1..videoMaxHeight }
                                .maxByOrNull { it.height }
                                ?.url
                                ?: post.imageUrl
                        } else {
                            post.imageUrl
                        }
                        setOnPreparedListener { player ->
                            player.isLooping = false
                            videoDuration = player.duration.coerceAtLeast(0)
                            videoBuffering = false
                            videoPrepared = true
                            if (pendingVideoPosition > 0) {
                                playerView.seekTo(pendingVideoPosition.coerceAtMost(videoDuration))
                                videoPosition = pendingVideoPosition.coerceAtMost(videoDuration)
                                pendingVideoPosition = 0
                            }
                            if (currentVideoPlaying) playerView.start() else playerView.pause()
                        }
                        setOnCompletionListener {
                            videoCompleted = true
                            videoPlaying = false
                            videoPosition = videoDuration
                        }
                        setOnInfoListener { _, what, _ ->
                            when (what) {
                                android.media.MediaPlayer.MEDIA_INFO_BUFFERING_START -> {
                                    videoBuffering = true
                                    true
                                }
                                android.media.MediaPlayer.MEDIA_INFO_BUFFERING_END -> {
                                    videoBuffering = false
                                    true
                                }
                                else -> false
                            }
                        }
                        setOnErrorListener { _, _, _ ->
                            videoPrepared = false
                            videoError = true
                            videoPlaying = false
                            videoBuffering = false
                            true
                        }
                        setVideoURI(Uri.parse(videoUrl), headers)
                    }
                    },
                    update = { view ->
                        if (videoPrepared) {
                            if (videoPlaying && !view.isPlaying) view.start()
                            else if (!videoPlaying && view.isPlaying) view.pause()
                        }
                    },
                    onRelease = {
                        if (videoView === it) videoView = null
                        it.stopPlayback()
                    },
                )
            }
        } else {
        AsyncImage(
            model = ImageRequest.Builder(LocalContext.current)
                .data(if (post.mediaType == "video") post.thumbnailUrl else displayedUrl)
                .diskCachePolicy(if (imageCacheEnabled) CachePolicy.ENABLED else CachePolicy.DISABLED)
                .memoryCachePolicy(if (imageCacheEnabled) CachePolicy.ENABLED else CachePolicy.DISABLED)
                .crossfade(true)
                .build(),
            imageLoader = imageLoader,
            contentDescription = "${post.provider} image, rating ${post.rating}",
            modifier = Modifier.fillMaxSize().graphicsLayer {
                scaleX = if (zoomEnabled) displayedZoom else 1f
                scaleY = if (zoomEnabled) displayedZoom else 1f
                translationX = if (zoomEnabled) displayedPanX else 0f
                translationY = if (zoomEnabled) displayedPanY else 0f
            },
            contentScale = ContentScale.Fit,
            onLoading = { imageLoading = true },
            onSuccess = {
                imageLoadError = false
                if (showOriginal) {
                    imageLoading = false
                } else {
                    previewLoaded = true
                    loadedPreviewUrl = displayedUrl
                    if (autoLoadFullImage && canLoadOriginal) {
                        showOriginal = true
                        imageLoading = true
                    } else {
                        imageLoading = false
                    }
                }
            },
            onError = {
                if (candidateIndex < candidates.lastIndex) {
                    candidateIndex++
                    imageLoading = true
                } else {
                    imageLoading = false
                    imageLoadError = true
                }
            },
        )
        }
        if (post.hasAiGeneratedTag() && showFullscreenImageControls) {
            Surface(
                modifier = Modifier
                    .align(if (allowThumbnailFallback) Alignment.BottomEnd else Alignment.TopStart)
                    .padding(12.dp),
                color = Color(0xDD111318),
                shape = RoundedCornerShape(9.dp),
            ) {
                Text(
                    "AI",
                    color = Color.White,
                    style = MaterialTheme.typography.labelSmall,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                )
            }
        }
        if (post.mediaType == "video" && !videoStarted && !videoError && !allowThumbnailFallback) {
            Surface(
                modifier = Modifier.align(Alignment.Center).size(68.dp).clickable {
                    videoError = false
                    videoStarted = true
                    videoPlaying = true
                },
                shape = RoundedCornerShape(50.dp), color = Color(0xBB111118),
            ) { Box(contentAlignment = Alignment.Center) { Icon(Icons.Default.PlayArrow, "Play video", tint = Color.White, modifier = Modifier.size(44.dp)) } }
        }
        if (
            post.mediaType == "video" &&
            videoStarted &&
            !videoPlaying &&
            !videoBuffering &&
            !videoError &&
            playbackAllowed &&
            !allowThumbnailFallback
        ) {
            Surface(
                modifier = Modifier.align(Alignment.Center).size(68.dp).clickable {
                    resumeVideo()
                },
                shape = RoundedCornerShape(50.dp),
                color = Color(0xBB111118),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(Icons.Default.PlayArrow, "Play video", tint = Color.White, modifier = Modifier.size(44.dp))
                }
            }
        }
        if (post.mediaType == "video" && videoError && !allowThumbnailFallback) {
            Surface(
                modifier = Modifier.align(Alignment.Center).padding(16.dp),
                color = Color(0xDD15151A),
                shape = RoundedCornerShape(12.dp),
            ) {
                Column(
                    Modifier.padding(horizontal = 18.dp, vertical = 12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Text("Video could not be played", style = MaterialTheme.typography.bodyMedium)
                    TextButton(onClick = { videoError = false; videoStarted = true; videoPlaying = true }) { Text("Try again") }
                }
            }
        }
        if (post.mediaType == "video" && playbackAllowed && !allowThumbnailFallback && !videoError) {
            Box(Modifier.align(Alignment.TopEnd).padding(8.dp)) {
                IconButton(onClick = { videoResolutionMenuExpanded = true }) {
                    Icon(Icons.Default.MoreVert, contentDescription = "Video resolution")
                }
                DropdownMenu(
                    expanded = videoResolutionMenuExpanded,
                    onDismissRequest = { videoResolutionMenuExpanded = false },
                ) {
                    listOf(0 to "Auto", 2160 to "2160p", 1080 to "1080p", 720 to "720p", 480 to "480p")
                        .forEach { (height, label) ->
                            DropdownMenuItem(
                                text = {
                                    Text(
                                        if (videoMaxHeight == height) "$label  ✓" else label,
                                    )
                                },
                                onClick = {
                                    videoResolutionMenuExpanded = false
                                    if (videoMaxHeight != height) onVideoResolutionChanged(height)
                                },
                            )
                        }
                }
            }
            if (videoStarted) {
                Surface(
                    Modifier.align(Alignment.BottomCenter).fillMaxWidth().padding(8.dp),
                    color = Color(0xEE1C1E28),
                    shape = RoundedCornerShape(12.dp),
                ) {
                    Row(
                        Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        IconButton(
                            onClick = {
                                if (videoPlaying) {
                                    videoPlaying = false
                                    videoBuffering = false
                                } else {
                                    resumeVideo()
                                }
                            },
                            enabled = playbackAllowed,
                        ) {
                            Icon(
                                if (videoPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                                contentDescription = if (videoPlaying) "Pause video" else "Play video",
                            )
                        }
                        Slider(
                            value = videoPosition.toFloat().coerceIn(0f, videoDuration.toFloat().coerceAtLeast(1f)),
                            onValueChange = { videoPosition = it.toInt() },
                            onValueChangeFinished = { videoView?.seekTo(videoPosition) },
                            valueRange = 0f..videoDuration.toFloat().coerceAtLeast(1f),
                            enabled = videoDuration > 0,
                            modifier = Modifier.weight(1f),
                            thumb = {
                                Box(
                                    Modifier
                                        .graphicsLayer { translationY = 4.dp.toPx() }
                                        .size(8.dp)
                                        .background(Color(0xFFE5E7EB), RoundedCornerShape(50)),
                                )
                            },
                            track = { sliderState ->
                                Canvas(
                                    Modifier
                                        .fillMaxWidth()
                                        .height(24.dp),
                                ) {
                                    val centerY = size.height / 2
                                    val trackHeight = 2.dp.toPx()
                                    val progressX = size.width * sliderState.coercedValueAsFraction
                                    drawLine(
                                        color = Color(0xFF55565E),
                                        start = Offset(0f, centerY),
                                        end = Offset(size.width, centerY),
                                        strokeWidth = trackHeight,
                                        cap = StrokeCap.Round,
                                    )
                                    if (progressX > 0f) {
                                        drawLine(
                                            color = Color(0xFFB8BBC2),
                                            start = Offset(0f, centerY),
                                            end = Offset(progressX, centerY),
                                            strokeWidth = trackHeight,
                                            cap = StrokeCap.Round,
                                        )
                                    }
                                }
                            },
                        )
                        Text(
                            "${formatPlaybackTime(videoPosition)}/${formatPlaybackTime(videoDuration)}",
                            style = MaterialTheme.typography.labelSmall,
                        )
                        IconButton(onClick = { onFullscreenChanged(!mediaFullscreen) }) {
                            Icon(
                                if (mediaFullscreen) Icons.Default.FullscreenExit else Icons.Default.Fullscreen,
                                contentDescription = if (mediaFullscreen) "Exit fullscreen" else "Enter fullscreen",
                            )
                        }
                    }
                }
            }
        }
        if (
            post.mediaType != "video" &&
            !allowThumbnailFallback &&
            playbackAllowed &&
            showFullscreenImageControls
        ) {
            Surface(
                modifier = Modifier.align(Alignment.BottomEnd).padding(12.dp),
                shape = RoundedCornerShape(50.dp),
                color = Color(0xCC15151A),
            ) {
                IconButton(onClick = { onFullscreenChanged(!mediaFullscreen) }) {
                    Icon(
                        if (mediaFullscreen) Icons.Default.FullscreenExit else Icons.Default.Fullscreen,
                        contentDescription = if (mediaFullscreen) "Exit fullscreen" else "Enter fullscreen",
                    )
                }
            }
        }
        if (videoBuffering && videoPlaying && playbackAllowed && !allowThumbnailFallback) {
            CircularProgressIndicator(
                modifier = Modifier.align(Alignment.Center)
                    .size(30.dp),
                color = Color(0xFFD1D5DB),
                strokeWidth = 3.dp,
            )
        }
        videoFeedback?.let { feedback ->
            Surface(
                Modifier.align(Alignment.Center),
                color = Color(0xCC15151A),
                shape = RoundedCornerShape(16.dp),
            ) {
                Text(feedback, Modifier.padding(horizontal = 16.dp, vertical = 10.dp), style = MaterialTheme.typography.labelLarge)
            }
        }
        if (
            showLoadingIndicator &&
            imageLoading &&
            (showOriginal || !(thumbnailPlaceholderUrl != null && thumbnailPlaceholderLoaded)) &&
            showFullscreenImageControls &&
            !(autoLoadFullImage && showOriginal)
        ) {
            if (showOriginal) {
                Column(
                    Modifier.align(Alignment.Center)
                        .background(Color(0xCC15151A), RoundedCornerShape(14.dp))
                        .padding(horizontal = 18.dp, vertical = 14.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    LoadingSpinner()
                    Text(
                        "Load Full Image${".".repeat(loadingDots)}",
                        style = MaterialTheme.typography.labelMedium,
                        color = Color.White,
                    )
                }
            } else {
                LoadingSpinner(Modifier.align(Alignment.Center))
            }
        }
        if (
            autoLoadFullImage &&
            showOriginal &&
            imageLoading &&
            !mediaFullscreen &&
            playbackAllowed &&
            !allowThumbnailFallback
        ) {
            LinearProgressIndicator(
                modifier = Modifier.align(Alignment.TopCenter).fillMaxWidth().height(3.dp),
                color = Accent,
                trackColor = Color.Transparent,
            )
        }
        if (imageLoadError && showFullscreenImageControls) {
            Surface(
                Modifier.align(Alignment.Center).fillMaxWidth().padding(24.dp),
                color = Color(0xE615151A),
                shape = RoundedCornerShape(14.dp),
            ) {
                Text(
                    "Image couldn't be loaded. Check your connection and try again.",
                    Modifier.padding(16.dp),
                    color = Color.White,
                    textAlign = TextAlign.Center,
                    softWrap = true,
                )
            }
        }
        if (canLoadOriginal && !autoLoadFullImage && showFullscreenImageControls) {
            Surface(
                modifier = Modifier.align(Alignment.TopEnd).padding(10.dp).clickable {
                    showOriginal = true
                    imageLoading = true
                    imageLoadError = false
                },
                color = Color(0xCC15151A),
                shape = RoundedCornerShape(8.dp),
            ) {
                Text(
                    "Load full image",
                    Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    style = MaterialTheme.typography.labelMedium,
                )
            }
        }
        if (showMetadata && showFullscreenImageControls) {
            Surface(
                Modifier.align(Alignment.BottomStart).padding(start = 8.dp, top = 8.dp, bottom = 8.dp + metadataControlInset),
                color = Color(0xAA15151A),
                shape = RoundedCornerShape(6.dp),
            ) {
                Text("${post.provider} | ${post.rating.uppercase()}", Modifier.padding(horizontal = 8.dp, vertical = 4.dp), style = MaterialTheme.typography.labelSmall)
            }
        }
    }
}

@Composable
private fun LoadingSpinner(modifier: Modifier = Modifier) {
    CircularProgressIndicator(
        modifier = modifier.size(30.dp),
        color = Color(0xFFD1D5DB),
        strokeWidth = 3.dp,
    )
}

private fun formatPlaybackTime(milliseconds: Int): String {
    val seconds = milliseconds.coerceAtLeast(0) / 1000
    return "%d:%02d".format(seconds / 60, seconds % 60)
}

@Composable
@OptIn(ExperimentalLayoutApi::class, ExperimentalCoilApi::class)
private fun SettingsScreen(
    state: UiState,
    model: MainViewModel,
    favoritesImageLoader: ImageLoader,
    onChooseFolder: () -> Unit,
    onClose: () -> Unit,
) {
    val context = LocalContext.current
    var selectedPage by rememberSaveable { mutableStateOf("") }
    var customTerm by rememberSaveable { mutableStateOf("") }
    var showCustomTermsDialog by rememberSaveable { mutableStateOf(false) }
    var showSearchCacheDialog by rememberSaveable { mutableStateOf(false) }
    var showSearchHistoryDialog by rememberSaveable { mutableStateOf(false) }
    var newBlockedTags by rememberSaveable { mutableStateOf("") }
    var showBlockedTagsDialog by rememberSaveable { mutableStateOf(false) }
    var providerMenu by remember { mutableStateOf(false) }
    var dohMenu by remember { mutableStateOf(false) }
    var ratingMenu by remember { mutableStateOf(false) }
    var mediaMenu by remember { mutableStateOf(false) }
    var videoResolutionMenu by remember { mutableStateOf(false) }
    var pendingProtectedPage by rememberSaveable { mutableStateOf("") }
    var showProtectedSettingsPrompt by rememberSaveable { mutableStateOf(false) }
    var favoritesCacheSize by remember(favoritesImageLoader) {
        mutableStateOf(favoritesImageLoader.diskCache?.size ?: 0L)
    }
    val cacheScope = rememberCoroutineScope()
    LaunchedEffect(favoritesImageLoader) {
        favoritesCacheSize = withContext(Dispatchers.IO) {
            favoritesImageLoader.diskCache?.size ?: 0L
        }
    }
    fun navigateToPage(page: String) {
        if (
            state.parentalControlEnabled &&
            state.parentalPinSet &&
            page in setOf("browsing", "providers", "filters", "backup")
        ) {
            pendingProtectedPage = page
            showProtectedSettingsPrompt = true
        } else {
            selectedPage = page
        }
    }
    fun navigateBack() {
        selectedPage = when (selectedPage) {
            "favoritesLock", "parentalControl" -> "safety"
            "providerDefault", "providerAccounts", "providerStatus" -> "providers"
            else -> ""
        }
    }
    BackHandler {
        if (selectedPage.isNotEmpty()) navigateBack() else onClose()
    }
    if (showProtectedSettingsPrompt) {
        SafetyPinEntryDialog(
            title = "Guardian PIN required",
            description = "Enter the guardian PIN to open these settings.",
            confirmLabel = "Verify PIN",
            onDismiss = {
                showProtectedSettingsPrompt = false
                pendingProtectedPage = ""
            },
            onVerify = { pin -> model.verifySafetyPin("parent", pin) },
            onVerified = {
                selectedPage = pendingProtectedPage
                pendingProtectedPage = ""
                showProtectedSettingsPrompt = false
            },
        )
    }

    val pageTitle = when (selectedPage) {
        "browsing" -> "Browsing"
        "providers" -> "Providers"
        "providerDefault" -> "Default provider"
        "providerAccounts" -> "Provider accounts"
        "providerStatus" -> "Connection status"
        "network" -> "Network"
        "filters" -> "Filters"
        "display" -> "Display"
        "downloads" -> "Downloads"
        "favorites" -> "Favorites"
        "backup" -> "Backup & restore"
        "safety" -> "Safety & privacy"
        "favoritesLock" -> "Favorites lock"
        "parentalControl" -> "Parental control"
        "updates" -> "Updates"
        "about" -> "About"
        else -> "Settings"
    }

    Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        Column(Modifier.fillMaxSize()) {
            Row(
                Modifier.fillMaxWidth().statusBarsPadding().height(64.dp).padding(horizontal = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconButton(
                    onClick = { if (selectedPage.isNotEmpty()) navigateBack() else onClose() },
                ) {
                    Icon(
                        Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = when (selectedPage) {
                            "favoritesLock", "parentalControl" -> "Back to Safety & privacy"
                            "providerDefault", "providerAccounts", "providerStatus" -> "Back to Providers"
                            "" -> "Back to gallery"
                            else -> "Back to settings"
                        },
                    )
                }
                Text(pageTitle, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold)
            }

            Column(
                Modifier.weight(1f).fillMaxWidth()
                    .then(
                        if (selectedPage == "updates") Modifier
                        else Modifier.verticalScroll(rememberScrollState()),
                    )
                    .navigationBarsPadding().padding(horizontal = 12.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                if (selectedPage.isEmpty()) {
                    SettingsCategoryRow("Browsing", "Custom random search terms", Icons.Default.Search, Color(0xFF9FC4FF)) {
                        navigateToPage("browsing")
                    }
                    SettingsCategoryRow("Providers", "Choose a source, manage accounts, and test connections", Icons.Default.Cloud, Color(0xFF90CAF9)) { navigateToPage("providers") }
                    SettingsCategoryRow("Network", "DNS-over-HTTPS settings", Icons.Default.Wifi, Color(0xFF80DEEA)) { navigateToPage("network") }
                    SettingsCategoryRow("Filters", "Rating and blocked content", Icons.Default.FilterList, Color(0xFFFFCC80)) { navigateToPage("filters") }
                    SettingsCategoryRow("Display", "Full-size loading, ambient background, and video resolution", Icons.Default.Fullscreen, Color(0xFFFFAB91)) { navigateToPage("display") }
                    SettingsCategoryRow("Downloads", "Choose where downloaded media is saved", Icons.Default.Download, Color(0xFFB39DDB)) { navigateToPage("downloads") }
                    SettingsCategoryRow("Favorites", "Sort favorites and manage their image cache", Icons.Default.Favorite, Color(0xFFF48FB1)) { navigateToPage("favorites") }
                    SettingsCategoryRow("Safety & privacy", "Favorites lock and parental content controls", Icons.Default.Security, Color(0xFFF48FB1)) { navigateToPage("safety") }
                    SettingsCategoryRow("Backup & restore", "Export or import encrypted user data", Icons.Default.Backup, Color(0xFF80CBC4)) { navigateToPage("backup") }
                    SettingsCategoryRow("Updates", "Check for the latest app version", Icons.Default.SystemUpdateAlt, Color(0xFFA5D6A7)) { navigateToPage("updates") }
                    SettingsCategoryRow("About", "App version, creator, and licenses", Icons.Default.Info, Color(0xFFB0BEC5)) { navigateToPage("about") }
                } else {
                    when (selectedPage) {
                        "safety" -> {
                            SettingsCategoryRow("Favorites lock", "Require a PIN to open Favorites", Icons.Default.Favorite) {
                                selectedPage = "favoritesLock"
                            }
                            SettingsCategoryRow("Parental control", "Restrict media by rating and allowed tags", Icons.Default.Info) {
                                selectedPage = "parentalControl"
                            }
                        }
                        "providers" -> {
                            SettingsCategoryRow(
                                "Default provider",
                                "Select which source is used for browsing",
                                Icons.Default.Search,
                            ) { selectedPage = "providerDefault" }
                            SettingsCategoryRow(
                                "Provider accounts",
                                "Sign in to providers that require API credentials",
                                Icons.Default.Cloud,
                            ) { selectedPage = "providerAccounts" }
                            SettingsCategoryRow(
                                "Connection status",
                                "Check API response status for each provider",
                                Icons.Default.Wifi,
                            ) { selectedPage = "providerStatus" }
                        }
                        "browsing" -> {
                            SettingsValueRow(
                                "Custom search terms",
                                "${state.customTerms.size} saved",
                            ) { showCustomTermsDialog = true }
                            if (showCustomTermsDialog) {
                                AlertDialog(
                                    onDismissRequest = { showCustomTermsDialog = false },
                                    title = { Text("Custom search terms") },
                                    text = {
                                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                OutlinedTextField(
                                                    value = customTerm,
                                                    onValueChange = { customTerm = it },
                                                    modifier = Modifier.weight(1f),
                                                    singleLine = true,
                                                    placeholder = { Text("Add a character or tag") },
                                                )
                                                IconButton(
                                                    onClick = {
                                                        model.addCustomTerm(customTerm)
                                                        customTerm = ""
                                                    },
                                                    enabled = customTerm.isNotBlank(),
                                                ) { Icon(Icons.Default.Add, "Add search term") }
                                            }
                                            Column(
                                                Modifier.heightIn(max = 240.dp).verticalScroll(rememberScrollState()),
                                            ) {
                                                state.customTerms.forEach { term ->
                                                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                                                        Text(term, Modifier.weight(1f))
                                                        IconButton(onClick = { model.removeCustomTerm(term) }) {
                                                            Icon(Icons.Default.Delete, "Remove $term")
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                    },
                                    confirmButton = {
                                        TextButton(onClick = { showCustomTermsDialog = false }) { Text("Done") }
                                    },
                                )
                            }
                            SettingsSectionCard(
                                title = "Search data",
                                description = "Manage cached provider suggestions and recent searches.",
                            ) {
                                SettingsValueRow(
                                    "Keyword cache",
                                    "${state.searchSuggestionCacheEntries.size} cached prefixes",
                                    grouped = true,
                                ) { showSearchCacheDialog = true }
                                SettingsPreferenceDivider()
                                SettingsValueRow(
                                    "Search history",
                                    "${state.recentSearchHistory.size} saved searches",
                                    grouped = true,
                                ) { showSearchHistoryDialog = true }
                                SettingsPreferenceDivider()
                                TextButton(
                                    onClick = model::clearSearchCacheAndHistory,
                                    enabled = state.searchSuggestionCacheEntries.isNotEmpty() || state.recentSearchHistory.isNotEmpty(),
                                    modifier = Modifier.fillMaxWidth(),
                                ) { Text("Clear cache and history") }
                            }
                            if (showSearchCacheDialog) {
                                AlertDialog(
                                    onDismissRequest = { showSearchCacheDialog = false },
                                    title = { Text("Keyword cache") },
                                    text = {
                                        Column(
                                            Modifier.heightIn(max = 280.dp).verticalScroll(rememberScrollState()),
                                            verticalArrangement = Arrangement.spacedBy(8.dp),
                                        ) {
                                            if (state.searchSuggestionCacheEntries.isEmpty()) {
                                                Text("No cached provider keywords.")
                                            } else {
                                                state.searchSuggestionCacheEntries.forEach { entry ->
                                                    Text("${entry.provider} · ${entry.prefix} · ${entry.suggestions.size} suggestions")
                                                }
                                            }
                                        }
                                    },
                                    confirmButton = {
                                        TextButton(
                                            onClick = {
                                                model.clearSearchSuggestionCache()
                                                showSearchCacheDialog = false
                                            },
                                            enabled = state.searchSuggestionCacheEntries.isNotEmpty(),
                                        ) { Text("Clear keyword cache") }
                                    },
                                    dismissButton = {
                                        TextButton(onClick = { showSearchCacheDialog = false }) { Text("Done") }
                                    },
                                )
                            }
                            if (showSearchHistoryDialog) {
                                AlertDialog(
                                    onDismissRequest = { showSearchHistoryDialog = false },
                                    title = { Text("Search history") },
                                    text = {
                                        Column(
                                            Modifier.heightIn(max = 280.dp).verticalScroll(rememberScrollState()),
                                            verticalArrangement = Arrangement.spacedBy(8.dp),
                                        ) {
                                            if (state.recentSearchHistory.isEmpty()) {
                                                Text("No recent searches.")
                                            } else {
                                                state.recentSearchHistory.forEach { Text(it.replace('_', ' ')) }
                                            }
                                        }
                                    },
                                    confirmButton = {
                                        TextButton(
                                            onClick = {
                                                model.clearSearchHistory()
                                                showSearchHistoryDialog = false
                                            },
                                            enabled = state.recentSearchHistory.isNotEmpty(),
                                        ) { Text("Clear search history") }
                                    },
                                    dismissButton = {
                                        TextButton(onClick = { showSearchHistoryDialog = false }) { Text("Done") }
                                    },
                                )
                            }
                        }
                        "providerDefault" -> {
                            SettingsSectionCard(
                                title = "Default provider",
                                description = "Select which source is used for browsing.",
                            ) {
                                Text("Search provider", style = MaterialTheme.typography.labelMedium)
                                Box {
                                    Surface(
                                        modifier = Modifier.fillMaxWidth().clickable { providerMenu = true },
                                        shape = RoundedCornerShape(12.dp),
                                        color = AppBackground,
                                    ) {
                                        Row(
                                            Modifier.fillMaxWidth().heightIn(min = 52.dp)
                                                .padding(horizontal = 14.dp, vertical = 10.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                        ) {
                                            Text(state.provider, Modifier.weight(1f))
                                            Icon(Icons.Default.ArrowDropDown, contentDescription = "Choose provider")
                                        }
                                    }
                                    DropdownMenu(
                                        expanded = providerMenu,
                                        onDismissRequest = { providerMenu = false },
                                    ) {
                                        listOf("Auto", "yande.re", "Gelbooru", "Rule34.xxx", "Danbooru").forEach { provider ->
                                            DropdownMenuItem(
                                                text = { Text(provider) },
                                                onClick = { providerMenu = false; model.setProvider(provider) },
                                            )
                                        }
                                    }
                                }
                            }
                        }
                        "providerAccounts" -> {
                            SettingsSectionCard(
                                title = "Provider accounts",
                                description = "Sign in to providers that require API credentials.",
                            ) {
                                ProviderAccountRow(
                                    "Gelbooru",
                                    model.hasGelbooruCredentials(),
                                    model::openGelbooruCredentials,
                                    { model.logoutProvider("Gelbooru") },
                                )
                                ProviderAccountRow(
                                    "Rule34.xxx",
                                    model.hasRule34Credentials(),
                                    model::openRule34Credentials,
                                    { model.logoutProvider("Rule34.xxx") },
                                )
                            }
                        }
                        "providerStatus" -> {
                            SettingsSectionCard(
                                title = "Status connection",
                                description = "Check API response status for each provider. A reachable API does not guarantee its search service is available.",
                            ) {
                                Button(
                                    onClick = model::testProviderConnections,
                                    enabled = !state.isTestingProviderConnections,
                                    modifier = Modifier.fillMaxWidth(),
                                ) {
                                    if (state.isTestingProviderConnections) {
                                        CircularProgressIndicator(
                                            modifier = Modifier.size(18.dp),
                                            strokeWidth = 2.dp,
                                            color = MaterialTheme.colorScheme.onPrimary,
                                        )
                                        Spacer(Modifier.width(8.dp))
                                    } else {
                                        Icon(Icons.Default.Refresh, contentDescription = null)
                                        Spacer(Modifier.width(8.dp))
                                    }
                                    Text(if (state.isTestingProviderConnections) "Testing providers..." else "Test providers")
                                }
                                state.providerConnectionError?.let { error ->
                                    Text(error, color = MaterialTheme.colorScheme.error)
                                }
                                state.providerConnectionStatuses.forEach { status ->
                                    Surface(
                                        modifier = Modifier.fillMaxWidth(),
                                        shape = RoundedCornerShape(12.dp),
                                        color = AppBackground,
                                    ) {
                                        Column(
                                            Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 9.dp),
                                            verticalArrangement = Arrangement.spacedBy(3.dp),
                                        ) {
                                            Text(status.providerName, fontWeight = FontWeight.Medium)
                                            Text(
                                                status.message,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = if (status.message.startsWith("HTTP 2")) {
                                                    Color(0xFF72D392)
                                                } else {
                                                    MaterialTheme.colorScheme.error
                                                },
                                            )
                                        }
                                    }
                                }
                            }
                        }
                        "network" -> {
                            SettingsPreferenceGroup {
                                SettingSwitch(
                                    "Use DNS over HTTPS",
                                    state.useDoh,
                                    "Resolve provider and image hosts through the selected DNS resolver",
                                    grouped = true,
                                ) { model.setUseDoh(it) }
                                SettingsPreferenceDivider()
                                Box {
                                    SettingsValueRow(
                                        "DNS provider",
                                        state.dohProvider,
                                        enabled = state.useDoh,
                                        grouped = true,
                                    ) { dohMenu = true }
                                    DropdownMenu(expanded = dohMenu, onDismissRequest = { dohMenu = false }) {
                                        listOf("Cloudflare", "Cloudflare Security", "Cloudflare Family", "Google Public DNS", "AdGuard DNS", "Custom").forEach { name ->
                                            DropdownMenuItem(
                                                text = { Text(name) },
                                                onClick = { model.setDohProvider(name); dohMenu = false },
                                            )
                                        }
                                    }
                                }
                                if (state.dohProvider == "Custom") {
                                    SettingsPreferenceDivider()
                                    OutlinedTextField(
                                        value = state.customDohEndpoint,
                                        onValueChange = model::setCustomDohEndpoint,
                                        modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp),
                                        singleLine = true,
                                        label = { Text("DNS-over-HTTPS URL") },
                                        placeholder = { Text("https://resolver.example/dns-query") },
                                        enabled = state.useDoh,
                                    )
                                }
                            }
                        }
                        "filters" -> {
                            SettingsPreferenceGroup {
                                Box {
                                    SettingsValueRow(
                                        "Media type",
                                        when (state.mediaFilter) {
                                            "image" -> "Images only"
                                            "video" -> "Videos only"
                                            "png" -> "PNG only"
                                            else -> "Images and videos"
                                        },
                                        grouped = true,
                                    ) { mediaMenu = true }
                                    DropdownMenu(expanded = mediaMenu, onDismissRequest = { mediaMenu = false }) {
                                        listOf(
                                            "image" to "Images only",
                                            "video" to "Videos only",
                                            "png" to "PNG only",
                                            "all" to "Images and videos",
                                        ).forEach { (value, label) ->
                                            DropdownMenuItem(
                                                text = { Text(label) },
                                                onClick = { model.setMediaFilter(value); mediaMenu = false },
                                            )
                                        }
                                    }
                                }
                                SettingsPreferenceDivider()
                                Box {
                                    SettingsValueRow("Default rating", state.rating.label, grouped = true) { ratingMenu = true }
                                    DropdownMenu(expanded = ratingMenu, onDismissRequest = { ratingMenu = false }) {
                                        RatingFilter.entries.forEach { option ->
                                            DropdownMenuItem(
                                                text = { Text(option.label) },
                                                trailingIcon = {
                                                    if (state.rating == option) Icon(Icons.Default.Check, contentDescription = "Selected")
                                                },
                                                onClick = {
                                                    model.setRatingPreference(option)
                                                    ratingMenu = false
                                                },
                                            )
                                        }
                                    }
                                }
                            }
                            val blockedTags = state.customBlockTags
                                .replace(",", " ")
                                .split(Regex("\\s+"))
                                .filter(String::isNotBlank)
                                .distinctBy(String::lowercase)
                            SettingsPreferenceGroup {
                                SettingSwitch(
                                    "Filter gore",
                                    state.filterGore,
                                    "Hide posts tagged with gore-related terms",
                                    grouped = true,
                                ) { model.setFilterGore(it) }
                                SettingsPreferenceDivider()
                                SettingSwitch(
                                    "Hide AI-generated posts",
                                    state.filterAiGenerated,
                                    "Hide posts tagged ai-generated or ai-assisted; untagged posts may remain visible",
                                    grouped = true,
                                ) { model.setFilterAiGenerated(it) }
                                SettingsPreferenceDivider()
                                SettingSwitch(
                                    "Exclude male-only posts",
                                    state.excludeMale,
                                    "Hide posts tagged as male-only",
                                    grouped = true,
                                ) { model.setExcludeMale(it) }
                                SettingsPreferenceDivider()
                                SettingsValueRow(
                                    "Custom blocked tags",
                                    "${blockedTags.size} tags",
                                    grouped = true,
                                ) { showBlockedTagsDialog = true }
                            }
                            if (showBlockedTagsDialog) {
                                AlertDialog(
                                    onDismissRequest = { showBlockedTagsDialog = false },
                                    title = { Text("Custom blocked tags") },
                                    text = {
                                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                OutlinedTextField(
                                                    value = newBlockedTags,
                                                    onValueChange = { newBlockedTags = it },
                                                    modifier = Modifier.weight(1f),
                                                    singleLine = true,
                                                    placeholder = { Text("Add blocked tags") },
                                                )
                                                IconButton(
                                                    onClick = {
                                                        val existing = blockedTags.map(String::lowercase).toSet()
                                                        val additions = newBlockedTags
                                                            .replace(",", " ")
                                                            .split(Regex("\\s+"))
                                                            .map { it.trim().lowercase().replace(Regex("\\s+"), "_") }
                                                            .filter { it.isNotBlank() && it !in existing }
                                                        if (additions.isNotEmpty()) {
                                                            model.setCustomBlockTags((blockedTags + additions).joinToString(", "))
                                                        }
                                                        newBlockedTags = ""
                                                    },
                                                    enabled = newBlockedTags.isNotBlank(),
                                                ) {
                                                    Icon(Icons.Default.Add, contentDescription = "Add blocked tags")
                                                }
                                            }
                                            Column(
                                                Modifier.heightIn(max = 280.dp).verticalScroll(rememberScrollState()),
                                            ) {
                                                if (blockedTags.isNotEmpty()) {
                                                    FlowRow(
                                                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                                                        verticalArrangement = Arrangement.spacedBy(4.dp),
                                                    ) {
                                                        blockedTags.forEach { tag ->
                                                            Surface(
                                                                shape = RoundedCornerShape(50),
                                                                color = Panel,
                                                            ) {
                                                                Row(
                                                                    Modifier.padding(start = 12.dp),
                                                                    verticalAlignment = Alignment.CenterVertically,
                                                                ) {
                                                                    Text(tag, style = MaterialTheme.typography.labelLarge)
                                                                    IconButton(
                                                                        onClick = {
                                                                            model.setCustomBlockTags(
                                                                                blockedTags.filterNot { it.equals(tag, ignoreCase = true) }
                                                                                    .joinToString(", "),
                                                                            )
                                                                        },
                                                                        modifier = Modifier.size(36.dp),
                                                                    ) {
                                                                        Icon(
                                                                            Icons.Default.Close,
                                                                            contentDescription = "Remove $tag",
                                                                            modifier = Modifier.size(16.dp),
                                                                        )
                                                                    }
                                                                }
                                                            }
                                                        }
                                                    }
                                                } else {
                                                    Text(
                                                        "No custom blocked tags",
                                                        style = MaterialTheme.typography.bodySmall,
                                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                    )
                                                }
                                            }
                                        }
                                    },
                                    confirmButton = {
                                        TextButton(onClick = { showBlockedTagsDialog = false }) { Text("Done") }
                                    },
                                )
                            }
                        }
                        "display" -> {
                            SettingsPreferenceGroup {
                                SettingSwitch(
                                    "Ambient background",
                                    state.ambientMode,
                                    "Use a blurred version of the current media behind it",
                                    grouped = true,
                                ) { model.setAmbientMode(it) }
                                SettingsPreferenceDivider()
                                SettingSwitch(
                                    "Auto load full image",
                                    state.autoLoadFullImage,
                                    "Load the full-resolution image automatically after its preview",
                                    grouped = true,
                                ) { model.setAutoLoadFullImage(it) }
                                SettingsPreferenceDivider()
                                Box {
                                    SettingsValueRow(
                                        "Video resolution",
                                        if (state.videoMaxHeight == 0) "Auto" else "Up to ${state.videoMaxHeight}p",
                                        grouped = true,
                                    ) { videoResolutionMenu = true }
                                    DropdownMenu(
                                        expanded = videoResolutionMenu,
                                        onDismissRequest = { videoResolutionMenu = false },
                                    ) {
                                        listOf(
                                            0 to "Auto",
                                            2160 to "Up to 2160p",
                                            1080 to "Up to 1080p",
                                            720 to "Up to 720p",
                                            480 to "Up to 480p",
                                        ).forEach { (height, label) ->
                                            DropdownMenuItem(
                                                text = { Text(label) },
                                                onClick = { model.setVideoMaxHeight(height); videoResolutionMenu = false },
                                            )
                                        }
                                    }
                                }
                            }
                        }
                        "favorites" -> {
                            SettingsPreferenceGroup {
                                SettingSwitch(
                                    "Enable image cache",
                                    state.favoritesImageCacheEnabled,
                                    "Cache favorite thumbnails on this device for faster loading",
                                    grouped = true,
                                ) { model.setFavoritesImageCacheEnabled(it) }
                                SettingsPreferenceDivider()
                                Row(
                                    Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Text(
                                        "Image cache",
                                        Modifier.weight(1f),
                                        style = MaterialTheme.typography.bodyMedium,
                                    )
                                    Text(
                                        android.text.format.Formatter.formatShortFileSize(
                                            LocalContext.current,
                                            favoritesCacheSize,
                                        ),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                                Button(
                                    onClick = {
                                        cacheScope.launch {
                                            withContext(Dispatchers.IO) {
                                                favoritesImageLoader.diskCache?.clear()
                                            }
                                            favoritesCacheSize = withContext(Dispatchers.IO) {
                                                favoritesImageLoader.diskCache?.size ?: 0L
                                            }
                                        }
                                    },
                                    enabled = favoritesCacheSize > 0,
                                    modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp),
                                ) {
                                    Text("Clear image cache")
                                }
                            }
                        }
                        "downloads" -> {
                            SettingsValueRow(
                                "Save location",
                                state.saveFolderLabel ?: "Default: Pictures/Waifu Gallery",
                            ) { onChooseFolder() }
                        }
                        "favoritesLock" -> SafetySettingsSection(state, model, showFavoritesLock = true)
                        "parentalControl" -> SafetySettingsSection(state, model, showParentalControl = true)
                        "backup" -> UserDataBackupSection(model)
                        "updates" -> {
                            Box(
                                Modifier.fillMaxSize(),
                                contentAlignment = Alignment.Center,
                            ) {
                                Column(
                                    Modifier.fillMaxWidth().widthIn(max = 360.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(16.dp),
                                ) {
                                    if (context.packageName == LEGACY_APPLICATION_ID) {
                                        Text(
                                            "This legacy app cannot update directly to the new package. " +
                                                "Back up your data, download the new app manually, then import " +
                                                "your backup before uninstalling this app.",
                                            style = MaterialTheme.typography.bodyMedium,
                                        )
                                        OutlinedButton(
                                            onClick = {
                                                openNewPackageRelease(context)?.let(model::reportReleaseInstallError)
                                            },
                                        ) {
                                            Text("Download new app manually")
                                        }
                                    }
                                    Image(
                                        painter = painterResource(R.mipmap.ic_launcher),
                                        contentDescription = "Waifu Gallery",
                                        modifier = Modifier.size(96.dp),
                                        contentScale = ContentScale.Fit,
                                    )
                                    Text(
                                        state.releaseUpdateCheckMessage ?: "Check GitHub Releases for the latest version.",
                                        style = MaterialTheme.typography.bodyMedium,
                                    )
                                    Button(
                                        onClick = model::checkForReleaseUpdate,
                                        enabled = !state.isCheckingReleaseUpdate,
                                    ) {
                                        if (state.isCheckingReleaseUpdate) {
                                            CircularProgressIndicator(
                                                modifier = Modifier.size(18.dp),
                                                strokeWidth = 2.dp,
                                                color = MaterialTheme.colorScheme.onPrimary,
                                            )
                                            Spacer(Modifier.width(8.dp))
                                        }
                                        Text(if (state.isCheckingReleaseUpdate) "Checking..." else "Check for updates")
                                    }
                                    if (state.isDownloadingReleaseUpdate) {
                                        val progress = state.releaseDownloadProgress
                                        Text(
                                            if (progress == null) "Downloading update..."
                                            else "Downloading update... $progress%",
                                        )
                                        if (progress == null) {
                                            LinearProgressIndicator(
                                                modifier = Modifier.fillMaxWidth(),
                                                color = Accent,
                                            )
                                        } else {
                                            LinearProgressIndicator(
                                                progress = { progress / 100f },
                                                modifier = Modifier.fillMaxWidth(),
                                                color = Accent,
                                            )
                                        }
                                    }
                                    state.releaseDownloadError?.let { error ->
                                        Text(error, color = MaterialTheme.colorScheme.error)
                                    }
                                }
                            }
                        }
                        "about" -> {
                            val context = LocalContext.current
                            val version = remember {
                                runCatching {
                                    context.packageManager.getPackageInfo(context.packageName, 0).versionName
                                }.getOrNull().orEmpty()
                            }
                            Column(
                                Modifier.fillMaxWidth().padding(vertical = 8.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(12.dp),
                            ) {
                                Image(
                                    painter = painterResource(R.drawable.waifu_mascot_iro),
                                    contentDescription = "Waifu Gallery mascot",
                                    modifier = Modifier.size(width = 112.dp, height = 168.dp),
                                    contentScale = ContentScale.Fit,
                                )
                                Text("Waifu Gallery", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold)
                                if (version.isNotBlank()) {
                                    Text("Version $version", style = MaterialTheme.typography.bodyMedium)
                                }
                                Text(
                                    "An independent Android media gallery for discovering, viewing, and " +
                                        "downloading images and videos.\nCreated by calestinfisalia",
                                    style = MaterialTheme.typography.bodyMedium,
                                )
                                Text(
                                    "Source code: GNU GPL version 3 or later.\n" +
                                        "Copyright (C) 2026 Calestin Fisalia. No warranty; see LICENSE.txt.\n" +
                                        "Bundled icons and artwork retain their own licenses and creator rights.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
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
private fun SafetySettingsSection(
    state: UiState,
    model: MainViewModel,
    showFavoritesLock: Boolean = false,
    showParentalControl: Boolean = false,
) {
    var pinAction by remember { mutableStateOf<SafetyPinAction?>(null) }
    var currentPin by rememberSaveable { mutableStateOf("") }
    var newPin by rememberSaveable { mutableStateOf("") }
    var confirmPin by rememberSaveable { mutableStateOf("") }
    var pinError by rememberSaveable { mutableStateOf("") }
    var isSaving by remember { mutableStateOf(false) }
    var maximumRating by remember(state.parentalMaximumRating) {
        mutableStateOf(state.parentalMaximumRating)
    }
    var allowedTags by remember(state.parentalAllowedTags) {
        mutableStateOf(state.parentalAllowedTags.joinToString(", "))
    }
    var showRatingDialog by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    val favoritesPinSet = state.favoritesPinSet
    val parentalPinSet = state.parentalPinSet

    fun requestPinAction(action: SafetyPinAction) {
        pinAction = action
        currentPin = ""
        newPin = ""
        confirmPin = ""
        pinError = ""
    }

    Column(
        Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        if (showFavoritesLock) {
            SettingSwitch(
                "Require a PIN to open Favorites",
                state.favoritesLockEnabled,
                if (state.favoritesLockEnabled && !favoritesPinSet) {
                    "Enabled without a PIN. Set a PIN or turn the lock off."
                } else {
                    "Ask for the Favorites PIN whenever the Favorites screen is opened."
                },
            ) { enabled ->
                when {
                    enabled && favoritesPinSet -> requestPinAction(SafetyPinAction.ENABLE_FAVORITES)
                    enabled -> requestPinAction(SafetyPinAction.ENABLE_FAVORITES)
                    favoritesPinSet -> requestPinAction(SafetyPinAction.DISABLE_FAVORITES)
                    else -> model.setFavoritesLockEnabled(false)
                }
            }
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                OutlinedButton(
                    modifier = Modifier.weight(1f),
                    onClick = { requestPinAction(SafetyPinAction.SET_FAVORITES) },
                ) {
                    Text(if (favoritesPinSet) "Change PIN" else "Set PIN")
                }
                if (favoritesPinSet) {
                    TextButton(onClick = { requestPinAction(SafetyPinAction.REMOVE_FAVORITES) }) {
                        Text("Remove PIN")
                    }
                }
            }
        }

        if (showParentalControl) {
            SettingSwitch(
                "Restrict content",
                state.parentalControlEnabled,
                if (state.parentalControlEnabled && !parentalPinSet) {
                    "Enabled without a PIN. Set a PIN or turn the restriction off."
                } else {
                    "Limit media by rating and, optionally, by allowed tags."
                },
            ) { enabled ->
                when {
                    enabled -> requestPinAction(SafetyPinAction.ENABLE_PARENT)
                    parentalPinSet -> requestPinAction(SafetyPinAction.DISABLE_PARENT)
                    else -> model.setParentalControlEnabled(false)
                }
            }
            SettingsValueRow(
                "Maximum rating",
                when (maximumRating) {
                    "q" -> "Questionable"
                    "e" -> "Explicit"
                    else -> "Safe"
                },
            ) { showRatingDialog = true }
            if (showRatingDialog) {
                AlertDialog(
                    onDismissRequest = { showRatingDialog = false },
                    title = { Text("Maximum rating") },
                    text = {
                        Column {
                            listOf("s" to "Safe", "q" to "Questionable", "e" to "Explicit")
                                .forEach { (value, label) ->
                                    Row(
                                        Modifier.fillMaxWidth().clickable {
                                            maximumRating = value
                                            showRatingDialog = false
                                        }.padding(vertical = 4.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        RadioButton(
                                            selected = maximumRating == value,
                                            onClick = {
                                                maximumRating = value
                                                showRatingDialog = false
                                            },
                                        )
                                        Text(label)
                                    }
                                }
                        }
                    },
                    confirmButton = {
                        TextButton(onClick = { showRatingDialog = false }) {
                            Text("Close")
                        }
                    },
                )
            }
            OutlinedTextField(
                value = allowedTags,
                onValueChange = { allowedTags = it },
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Allowed tags (optional)") },
                supportingText = { Text("Separate tags with commas. A post must match at least one.") },
            )
            Button(
                modifier = Modifier.fillMaxWidth(),
                onClick = { requestPinAction(SafetyPinAction.SAVE_PARENT_POLICY) },
            ) {
                Text("Save parental policy")
            }
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                OutlinedButton(
                    modifier = Modifier.weight(1f),
                    onClick = { requestPinAction(SafetyPinAction.SET_PARENT) },
                ) {
                    Text(if (parentalPinSet) "Change guardian PIN" else "Set guardian PIN")
                }
                if (parentalPinSet) {
                    TextButton(onClick = { requestPinAction(SafetyPinAction.REMOVE_PARENT) }) {
                        Text("Remove PIN")
                    }
                }
            }
            Text(
                "Parental controls filter provider metadata and tags; they are not a substitute for OS-level supervision.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        if (showFavoritesLock) {
            Text(
                "PINs are 4–12 digits and stored as salted hashes on this device. They are not included in encrypted user-data backups.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }

    pinAction?.let { action ->
        val isFavoritesAction = action.name.endsWith("FAVORITES")
        val prefix = if (isFavoritesAction) "favorites_lock" else "parent"
        val hasPin = if (isFavoritesAction) favoritesPinSet else parentalPinSet
        val requiresCurrentPin = hasPin && (
            action != SafetyPinAction.SAVE_PARENT_POLICY ||
                state.parentalControlEnabled
            )
        val needsNewPin = action == SafetyPinAction.SET_FAVORITES ||
            action == SafetyPinAction.SET_PARENT ||
            ((action == SafetyPinAction.ENABLE_FAVORITES || action == SafetyPinAction.ENABLE_PARENT) && !hasPin)
        val dialogTitle = when (action) {
            SafetyPinAction.SET_FAVORITES -> if (hasPin) "Change Favorites PIN" else "Set Favorites PIN"
            SafetyPinAction.ENABLE_FAVORITES -> "Enable Favorites lock"
            SafetyPinAction.DISABLE_FAVORITES -> "Disable Favorites lock"
            SafetyPinAction.REMOVE_FAVORITES -> "Remove Favorites PIN"
            SafetyPinAction.SET_PARENT -> if (hasPin) "Change guardian PIN" else "Set guardian PIN"
            SafetyPinAction.ENABLE_PARENT -> "Enable parental control"
            SafetyPinAction.DISABLE_PARENT -> "Disable parental control"
            SafetyPinAction.REMOVE_PARENT -> "Remove guardian PIN"
            SafetyPinAction.SAVE_PARENT_POLICY -> "Save parental policy"
        }
        AlertDialog(
            onDismissRequest = { if (!isSaving) pinAction = null },
            title = { Text(dialogTitle) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        when (action) {
                            SafetyPinAction.REMOVE_FAVORITES ->
                                "Enter the current PIN to remove it and disable the Favorites lock."
                            SafetyPinAction.REMOVE_PARENT ->
                                "Enter the current PIN to remove it and disable parental control. The saved policy will be kept."
                            SafetyPinAction.SAVE_PARENT_POLICY ->
                                if (requiresCurrentPin) {
                                    "Enter the guardian PIN to save these content restrictions."
                                } else {
                                    "Save these content restrictions for when Parental control is enabled."
                                }
                            SafetyPinAction.SET_FAVORITES ->
                                if (hasPin) {
                                    "Verify the current PIN and choose a new 4–12 digit PIN."
                                } else {
                                    "Choose a 4–12 digit PIN for Favorites."
                                }
                            SafetyPinAction.SET_PARENT ->
                                if (hasPin) {
                                    "Verify the current guardian PIN and choose a new 4–12 digit PIN."
                                } else {
                                    "Choose a 4–12 digit guardian PIN."
                                }
                            SafetyPinAction.ENABLE_FAVORITES, SafetyPinAction.ENABLE_PARENT ->
                                if (needsNewPin) "Choose a 4–12 digit PIN to enable this protection."
                                else "Enter the current PIN to enable this protection."
                            SafetyPinAction.DISABLE_FAVORITES, SafetyPinAction.DISABLE_PARENT ->
                                "Enter the current PIN to disable this protection."
                        },
                    )
                    if (requiresCurrentPin) {
                        OutlinedTextField(
                            value = currentPin,
                            onValueChange = { currentPin = it.filter { char -> char in '0'..'9' }.take(12); pinError = "" },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true,
                            label = { Text("Current PIN") },
                            visualTransformation = PasswordVisualTransformation(),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                        )
                    }
                    if (needsNewPin) {
                        OutlinedTextField(
                            value = newPin,
                            onValueChange = { newPin = it.filter { char -> char in '0'..'9' }.take(12); pinError = "" },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true,
                            label = { Text("New PIN (4–12 digits)") },
                            visualTransformation = PasswordVisualTransformation(),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                        )
                        OutlinedTextField(
                            value = confirmPin,
                            onValueChange = { confirmPin = it.filter { char -> char in '0'..'9' }.take(12); pinError = "" },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true,
                            label = { Text("Confirm new PIN") },
                            visualTransformation = PasswordVisualTransformation(),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                        )
                    }
                    if (pinError.isNotBlank()) {
                        Text(pinError, color = MaterialTheme.colorScheme.error)
                    }
                }
            },
            confirmButton = {
                TextButton(
                    enabled = !isSaving,
                    onClick = {
                        if (requiresCurrentPin && currentPin.length !in 4..12) {
                            pinError = "Enter your 4–12 digit current PIN."
                            return@TextButton
                        }
                        if (needsNewPin && newPin.length !in 4..12) {
                            pinError = "Choose a PIN with 4–12 digits."
                            return@TextButton
                        }
                        if (needsNewPin && newPin != confirmPin) {
                            pinError = "The new PINs do not match."
                            return@TextButton
                        }
                        isSaving = true
                        scope.launch {
                            try {
                                if (requiresCurrentPin) {
                                    val verification = withContext(Dispatchers.Default) {
                                        model.verifySafetyPin(prefix, currentPin)
                                    }
                                    if (!verification.accepted) {
                                        pinError = if (verification.retryAfterSeconds > 0) {
                                            "Too many attempts. Try again in ${verification.retryAfterSeconds} seconds."
                                        } else {
                                            "The current PIN is incorrect."
                                        }
                                        return@launch
                                    }
                                }
                                withContext(Dispatchers.Default) {
                                    when (action) {
                                        SafetyPinAction.SET_FAVORITES -> model.setSafetyPin(prefix, newPin)
                                        SafetyPinAction.ENABLE_FAVORITES -> {
                                            if (!hasPin) model.setSafetyPin(prefix, newPin)
                                            model.setFavoritesLockEnabled(true)
                                        }
                                        SafetyPinAction.DISABLE_FAVORITES -> model.setFavoritesLockEnabled(false)
                                        SafetyPinAction.REMOVE_FAVORITES -> model.removeSafetyPin(prefix)
                                        SafetyPinAction.SET_PARENT -> model.setSafetyPin(prefix, newPin)
                                        SafetyPinAction.ENABLE_PARENT -> {
                                            if (!hasPin) model.setSafetyPin(prefix, newPin)
                                            model.setParentalControlEnabled(true)
                                        }
                                        SafetyPinAction.DISABLE_PARENT -> model.setParentalControlEnabled(false)
                                        SafetyPinAction.REMOVE_PARENT -> model.removeSafetyPin(prefix)
                                        SafetyPinAction.SAVE_PARENT_POLICY ->
                                            model.setParentalPolicy(maximumRating, allowedTags)
                                    }
                                }
                                pinAction = null
                            } catch (failure: Exception) {
                                pinError = failure.message ?: "Could not update the safety settings."
                            } finally {
                                isSaving = false
                            }
                        }
                    },
                ) {
                    Text(if (isSaving) "Saving..." else "Continue")
                }
            },
            dismissButton = {
                TextButton(enabled = !isSaving, onClick = { pinAction = null }) { Text("Cancel") }
            },
        )
    }
}

private enum class SafetyPinAction {
    SET_FAVORITES,
    ENABLE_FAVORITES,
    DISABLE_FAVORITES,
    REMOVE_FAVORITES,
    SET_PARENT,
    ENABLE_PARENT,
    DISABLE_PARENT,
    REMOVE_PARENT,
    SAVE_PARENT_POLICY,
}

@Composable
private fun SettingsCategoryRow(
    title: String,
    description: String,
    icon: ImageVector,
    iconTint: Color = Accent,
    onClick: () -> Unit,
) {
    Surface(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick),
        shape = RoundedCornerShape(18.dp),
        color = Panel,
    ) {
        Row(
            Modifier.fillMaxWidth().heightIn(min = 68.dp).padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Surface(
                modifier = Modifier.size(38.dp),
                shape = RoundedCornerShape(50),
                color = iconTint,
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(icon, contentDescription = null, tint = AppBackground, modifier = Modifier.size(20.dp))
                }
            }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Medium)
                Text(
                    description,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Icon(
                Icons.AutoMirrored.Filled.NavigateNext,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(20.dp),
            )
        }
    }
}

@Composable
private fun SettingsPreferenceGroup(content: @Composable ColumnScope.() -> Unit) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = Panel,
    ) {
        Column(content = content)
    }
}

@Composable
private fun SettingsPreferenceDivider() {
    Box(
        Modifier.fillMaxWidth()
            .padding(horizontal = 14.dp)
            .height(1.dp)
            .background(MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.18f)),
    )
}

@Composable
private fun SettingsValueRow(
    title: String,
    summary: String,
    enabled: Boolean = true,
    grouped: Boolean = false,
    onClick: () -> Unit,
) {
    Surface(
        modifier = Modifier.fillMaxWidth().clickable(enabled = enabled, onClick = onClick),
        shape = if (grouped) RoundedCornerShape(0.dp) else RoundedCornerShape(16.dp),
        color = if (grouped) Color.Transparent else Panel,
    ) {
        Row(
            Modifier.fillMaxWidth().heightIn(min = 60.dp).padding(horizontal = 14.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.bodyLarge)
                Text(
                    summary,
                    style = MaterialTheme.typography.bodySmall,
                    color = if (enabled) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
                )
            }
            Icon(
                Icons.AutoMirrored.Filled.NavigateNext,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun SettingsSectionCard(
    title: String,
    description: String,
    content: @Composable ColumnScope.() -> Unit,
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = Panel,
    ) {
        Column(
            Modifier.fillMaxWidth().padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
            Text(
                description,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            content()
        }
    }
}

@Composable
private fun UserDataBackupSection(model: MainViewModel) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var exportPassphrase by remember { mutableStateOf("") }
    var confirmExportPassphrase by remember { mutableStateOf("") }
    var pendingExportPassphrase by remember { mutableStateOf("") }
    var pendingExportSections by remember { mutableStateOf(setOf("favorites", "providers", "settings")) }
    var selectedExportSections by remember { mutableStateOf(setOf("favorites", "providers", "settings")) }
    var importPassphrase by remember { mutableStateOf("") }
    var pendingImport by remember { mutableStateOf<UserDataBackup?>(null) }
    var pendingImportUri by remember { mutableStateOf<Uri?>(null) }
    var showFavoriteImportDialog by remember { mutableStateOf(false) }
    var showExportDialog by remember { mutableStateOf(false) }
    var showExportSectionsDialog by remember { mutableStateOf(false) }
    var showImportDialog by remember { mutableStateOf(false) }
    var isBusy by remember { mutableStateOf(false) }
    var status by remember { mutableStateOf("") }

    val exportLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("application/octet-stream"),
    ) { uri ->
        if (uri != null && pendingExportPassphrase.isNotEmpty()) {
            val passphrase = pendingExportPassphrase
            pendingExportPassphrase = ""
            scope.launch {
                isBusy = true
                try {
                    val content = withContext(Dispatchers.IO) {
                        UserDataBackupCodec.encrypt(
                            model.createUserDataBackup(pendingExportSections),
                            passphrase,
                        )
                    }
                    withContext(Dispatchers.IO) {
                        val output = context.contentResolver.openOutputStream(uri, "wt")
                            ?: throw IOException("Could not open the selected backup file.")
                        output.use { it.write(content.toByteArray(Charsets.UTF_8)) }
                    }
                    status = "Encrypted backup exported."
                } catch (error: Exception) {
                    if (error is CancellationException) throw error
                    if (error is IOException || error is GeneralSecurityException ||
                        error is IllegalArgumentException || error is SecurityException
                    ) {
                        status = "Could not export backup: ${error.message ?: "Unknown error"}"
                    } else {
                        throw error
                    }
                } finally {
                    isBusy = false
                }
            }
        } else {
            pendingExportPassphrase = ""
        }
    }

    val importLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument(),
    ) { uri ->
        if (uri != null) {
            pendingImportUri = uri
            showImportDialog = true
        }
    }

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            "Encrypted backups include favorites, provider credentials, and portable preferences. " +
                "Download locations stay on this device. The passphrase cannot be recovered.",
            style = MaterialTheme.typography.bodySmall,
        )
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(
                onClick = {
                    selectedExportSections = setOf("favorites", "providers", "settings")
                    exportPassphrase = ""
                    confirmExportPassphrase = ""
                    showExportSectionsDialog = true
                },
                enabled = !isBusy,
            ) { Text("Export data") }
            OutlinedButton(
                onClick = { importLauncher.launch(arrayOf("application/json", "application/octet-stream", "*/*")) },
                enabled = !isBusy,
            ) { Text("Import data") }
        }
        if (isBusy) CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
        if (status.isNotBlank()) Text(status, style = MaterialTheme.typography.bodySmall)
    }

    if (showExportDialog) {
        AlertDialog(
            onDismissRequest = { showExportDialog = false },
            title = { Text("Encrypt backup") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Choose a passphrase with at least 8 characters. Use the same passphrase when importing.")
                    OutlinedTextField(
                        value = exportPassphrase,
                        onValueChange = { exportPassphrase = it },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        label = { Text("Passphrase") },
                        visualTransformation = PasswordVisualTransformation(),
                    )
                    OutlinedTextField(
                        value = confirmExportPassphrase,
                        onValueChange = { confirmExportPassphrase = it },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        label = { Text("Confirm passphrase") },
                        visualTransformation = PasswordVisualTransformation(),
                    )
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        if (exportPassphrase.codePointCount(0, exportPassphrase.length) < 8) {
                            status = "Use a passphrase with at least 8 characters."
                        } else if (exportPassphrase != confirmExportPassphrase) {
                            status = "The passphrases do not match."
                        } else {
                            pendingExportPassphrase = exportPassphrase
                            pendingExportSections = selectedExportSections
                            showExportDialog = false
                            exportLauncher.launch("waifu-gallery-backup.wgbak")
                        }
                    },
                ) { Text("Choose file") }
            },
            dismissButton = { TextButton(onClick = { showExportDialog = false }) { Text("Cancel") } },
        )
    }

    if (showExportSectionsDialog) {
        val exportSections = listOf(
            "favorites" to "Favorites",
            "providers" to "Provider logins",
            "settings" to "Settings",
        )
        AlertDialog(
            onDismissRequest = { showExportSectionsDialog = false },
            title = { Text("Choose backup contents") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("Select the data to include in the encrypted backup.")
                    exportSections.forEach { (key, label) ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    selectedExportSections = if (key in selectedExportSections) {
                                        selectedExportSections - key
                                    } else {
                                        selectedExportSections + key
                                    }
                                },
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Checkbox(
                                checked = key in selectedExportSections,
                                onCheckedChange = { checked ->
                                    selectedExportSections = if (checked) {
                                        selectedExportSections + key
                                    } else {
                                        selectedExportSections - key
                                    }
                                },
                            )
                            Text(label)
                        }
                    }
                    Text(
                        "Theme is not available on Android.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        pendingExportSections = selectedExportSections
                        showExportSectionsDialog = false
                        showExportDialog = true
                    },
                    enabled = selectedExportSections.isNotEmpty(),
                ) { Text("Next") }
            },
            dismissButton = {
                TextButton(onClick = { showExportSectionsDialog = false }) { Text("Cancel") }
            },
        )
    }

    if (showImportDialog) {
        AlertDialog(
            onDismissRequest = {
                showImportDialog = false
                importPassphrase = ""
                pendingImportUri = null
            },
            title = { Text("Decrypt backup") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Enter the passphrase used when this backup was exported.")
                    OutlinedTextField(
                        value = importPassphrase,
                        onValueChange = { importPassphrase = it },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        label = { Text("Passphrase") },
                        visualTransformation = PasswordVisualTransformation(),
                    )
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        val passphrase = importPassphrase
                        showImportDialog = false
                        importPassphrase = ""
                        isBusy = true
                        scope.launch {
                            try {
                                val data = withContext(Dispatchers.IO) {
                                    val uri = pendingImportUri ?: throw IOException("No backup file was selected.")
                                    val text = context.contentResolver.openInputStream(uri)?.use { input ->
                                        val output = ByteArrayOutputStream()
                                        val buffer = ByteArray(8192)
                                        var total = 0
                                        while (true) {
                                            val count = input.read(buffer)
                                            if (count < 0) break
                                            total += count
                                            if (total > 32 * 1024 * 1024) {
                                                throw IOException("The backup file is too large.")
                                            }
                                            output.write(buffer, 0, count)
                                        }
                                        output.toString(Charsets.UTF_8.name())
                                    } ?: throw IOException("Could not read the selected backup file.")
                                    UserDataBackupCodec.decrypt(text, passphrase)
                                }
                                pendingImport = data
                                pendingImportUri = null
                                status = "Backup decrypted and validated."
                            } catch (error: Exception) {
                                if (error is CancellationException) throw error
                                if (error is IOException || error is GeneralSecurityException ||
                                    error is IllegalArgumentException || error is SecurityException
                                ) {
                                    status = "Could not import backup: ${error.message ?: "Unknown error"}"
                                } else {
                                    throw error
                                }
                            } finally {
                                isBusy = false
                            }
                        }
                    },
                    enabled = importPassphrase.codePointCount(0, importPassphrase.length) >= 8,
                ) { Text("Continue") }
            },
            dismissButton = { TextButton(onClick = { showImportDialog = false }) { Text("Cancel") } },
        )
    }

    fun importBackup(data: UserDataBackup, mergeFavorites: Boolean) {
        isBusy = true
        scope.launch {
            try {
                withContext(Dispatchers.IO) {
                    model.applyUserDataBackup(data, mergeFavorites = mergeFavorites)
                }
                status = "User data imported from backup."
            } catch (error: Exception) {
                if (error is CancellationException) throw error
                if (error is IllegalStateException || error is IllegalArgumentException) {
                    status = "Could not import backup: ${error.message ?: "Unknown error"}"
                } else {
                    throw error
                }
            } finally {
                isBusy = false
                showFavoriteImportDialog = false
                pendingImport = null
            }
        }
    }

    pendingImport?.takeIf { !showFavoriteImportDialog }?.let { data ->
        val includedSummary = buildList {
            if ("favorites" in data.includedSections) {
                add("${data.favorites.size} favorites")
            }
            if ("providers" in data.includedSections) {
                add(
                    "${listOf(data.gelbooruUserId, data.rule34UserId).count(String::isNotBlank)} provider logins",
                )
            }
            if ("theme" in data.includedSections) add("${data.theme} theme (not used on Android)")
            if ("settings" in data.includedSections) add("portable settings")
        }.joinToString()
        AlertDialog(
            onDismissRequest = { pendingImport = null },
            title = { Text("Import user data") },
            text = {
                Text(
                    "Import $includedSummary? If favorites are included, you can choose how " +
                        "to handle them next. Existing provider logins are kept; backup credentials " +
                        "fill accounts that are not configured yet.",
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        if ("favorites" in data.includedSections) {
                            showFavoriteImportDialog = true
                        } else {
                            importBackup(data, mergeFavorites = true)
                        }
                    },
                    enabled = !isBusy,
                ) { Text("Import") }
            },
            dismissButton = { TextButton(onClick = { pendingImport = null }) { Text("Cancel") } },
        )
    }

    if (showFavoriteImportDialog) {
        AlertDialog(
            onDismissRequest = {
                showFavoriteImportDialog = false
                pendingImport = null
            },
            title = { Text("Import favorites") },
            text = {
                Text(
                    "How should favorites from this backup be handled? Add new keeps existing " +
                        "favorites and adds only unique images. Replace all replaces the current list.",
                )
            },
            confirmButton = {
                TextButton(
                    onClick = { pendingImport?.let { importBackup(it, mergeFavorites = false) } },
                    enabled = !isBusy,
                ) { Text("Replace all") }
            },
            dismissButton = {
                Row {
                    TextButton(
                        onClick = { pendingImport?.let { importBackup(it, mergeFavorites = true) } },
                        enabled = !isBusy,
                    ) { Text("Add new") }
                    TextButton(
                        onClick = {
                            showFavoriteImportDialog = false
                            pendingImport = null
                        },
                        enabled = !isBusy,
                    ) { Text("Cancel") }
                }
            },
        )
    }
}

@Composable
private fun ProviderAccountRow(name: String, signedIn: Boolean, onSignIn: () -> Unit, onLogout: () -> Unit) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        color = AppBackground,
    ) {
        Row(
            Modifier.fillMaxWidth().padding(start = 12.dp, end = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(Modifier.weight(1f).padding(vertical = 9.dp)) {
                Text(name, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
                Text(
                    if (signedIn) "Signed in" else "Not signed in",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            TextButton(onClick = if (signedIn) onLogout else onSignIn) {
                Text(if (signedIn) "Log out" else "Sign in")
            }
        }
    }
}

@Composable
private fun ProviderCredentialsDialog(
    provider: String,
    initialUserId: String,
    initialApiKey: String,
    onSave: (String, String) -> Unit,
    onDismiss: () -> Unit,
) {
    var userId by remember(initialUserId) { mutableStateOf(initialUserId) }
    var apiKey by remember(initialApiKey) { mutableStateOf(initialApiKey) }
    val uriHandler = LocalUriHandler.current
    val accountUrl = if (provider == "Rule34.xxx") "https://rule34.xxx/index.php?page=account&s=options" else "https://gelbooru.com/index.php?page=account&s=options"
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Sign in to $provider") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Copy your user ID and API key from your account settings. Credentials are stored locally on this device.")
                OutlinedTextField(userId, { userId = it }, modifier = Modifier.fillMaxWidth(), singleLine = true, label = { Text("User ID") })
                OutlinedTextField(apiKey, { apiKey = it }, modifier = Modifier.fillMaxWidth(), singleLine = true, label = { Text("API key") }, visualTransformation = PasswordVisualTransformation())
                TextButton(onClick = { uriHandler.openUri(accountUrl) }) { Text("Open $provider account settings") }
            }
        },
        confirmButton = { TextButton(onClick = { onSave(userId.trim(), apiKey.trim()) }, enabled = userId.isNotBlank() && apiKey.isNotBlank()) { Text("Save") } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } },
    )
}

@Composable
private fun GelbooruCredentialsDialog(
    initialUserId: String,
    initialApiKey: String,
    onSave: (String, String) -> Unit,
    onDismiss: () -> Unit,
) {
    var userId by remember(initialUserId) { mutableStateOf(initialUserId) }
    var apiKey by remember(initialApiKey) { mutableStateOf(initialApiKey) }
    val uriHandler = LocalUriHandler.current
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Gelbooru login") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Enter your Gelbooru user ID and API key. They are stored locally on this device.", style = MaterialTheme.typography.bodyMedium)
                OutlinedTextField(
                    value = userId,
                    onValueChange = { userId = it },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    label = { Text("User ID") },
                )
                OutlinedTextField(
                    value = apiKey,
                    onValueChange = { apiKey = it },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    label = { Text("API key") },
                    visualTransformation = PasswordVisualTransformation(),
                )
                TextButton(onClick = { uriHandler.openUri("https://gelbooru.com/index.php?page=account&s=options") }) {
                    Text("Open Gelbooru account settings")
                }
            }
        },
        confirmButton = {
            TextButton(onClick = { onSave(userId.trim(), apiKey.trim()) }, enabled = userId.isNotBlank() && apiKey.isNotBlank()) {
                Text("Save and unlock")
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } },
    )
}

@Composable
@OptIn(ExperimentalLayoutApi::class)
private fun AboutDialog(post: ImagePost, onDismiss: () -> Unit, onTagClick: (String) -> Unit) {
    val uriHandler = LocalUriHandler.current
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Media info") },
        text = {
            Column(
                Modifier.fillMaxWidth().heightIn(max = 480.dp).verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text("Artist(s): ${post.artists.joinToString().ifBlank { "Not provided by the source" }}")
                Text("Provider: ${post.provider}")
                Text("Rating: ${post.rating.uppercase().ifBlank { "Unknown" }}")
                Text("Post ID: ${post.id.substringAfter('_')}")
                Text("Source", fontWeight = FontWeight.SemiBold)
                if (post.source.startsWith("https://") || post.source.startsWith("http://")) {
                    Text(post.source, color = MaterialTheme.colorScheme.primary, modifier = Modifier.clickable { uriHandler.openUri(post.source) })
                } else {
                    Text(post.source.ifBlank { "No source link provided" })
                }
                Text("Tags", fontWeight = FontWeight.SemiBold)
                if (post.tags.isEmpty()) {
                    Text("No tags provided", style = MaterialTheme.typography.bodySmall)
                } else {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        post.tags.sorted().forEach { tag ->
                            AssistChip(
                                onClick = { onTagClick(tag) },
                                label = {
                                    Text(
                                        tag,
                                        style = MaterialTheme.typography.bodySmall,
                                        maxLines = 1,
                                        softWrap = false,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                },
                                modifier = Modifier.widthIn(max = 280.dp),
                            )
                        }
                    }
                }
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text("Close") } },
    )
}

@Composable
private fun DownloadQueueScreen(
    downloads: List<DownloadItem>,
    onOpen: (String) -> Unit,
    onRetry: (String) -> Unit,
    onRetryAll: () -> Unit,
    onCancel: (String) -> Unit,
    onClearFinished: () -> Unit,
    onDismiss: () -> Unit,
) {
    var menuExpanded by remember { mutableStateOf(false) }
    val hasFinished = downloads.any {
        it.status == DownloadStatus.SAVED ||
            it.status == DownloadStatus.FAILED ||
            it.status == DownloadStatus.CANCELLED
    }
    val hasFailed = downloads.any { it.status == DownloadStatus.FAILED }
    BackHandler(onBack = onDismiss)
    Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        Column(Modifier.fillMaxSize()) {
            Row(
                Modifier.fillMaxWidth().statusBarsPadding().height(64.dp).padding(horizontal = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconButton(onClick = onDismiss) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back to gallery")
                }
                Column(Modifier.weight(1f)) {
                    Text("Downloads", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold)
                    Text(
                        "Downloads run one at a time",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Box {
                    IconButton(onClick = { menuExpanded = true }) {
                        Icon(Icons.Default.MoreVert, contentDescription = "Download options")
                    }
                    DropdownMenu(
                        expanded = menuExpanded,
                        onDismissRequest = { menuExpanded = false },
                    ) {
                        if (hasFailed) {
                            DropdownMenuItem(
                                text = { Text("Retry all failed") },
                                onClick = {
                                    menuExpanded = false
                                    onRetryAll()
                                },
                            )
                        }
                        DropdownMenuItem(
                            text = { Text("Clear download history") },
                            enabled = hasFinished,
                            onClick = {
                                menuExpanded = false
                                onClearFinished()
                            },
                        )
                    }
                }
            }
            if (downloads.isEmpty()) {
                Box(
                    Modifier.weight(1f).fillMaxWidth().navigationBarsPadding(),
                    contentAlignment = Alignment.Center,
                ) {
                    Text("No downloads yet")
                }
            } else {
                Column(
                    Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState())
                        .navigationBarsPadding().padding(horizontal = 12.dp, vertical = 6.dp),
                ) {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(18.dp),
                        color = Panel,
                    ) {
                        Column {
                            downloads.forEachIndexed { index, item ->
                                if (index > 0) {
                                    Box(
                                        Modifier.fillMaxWidth().padding(horizontal = 12.dp)
                                            .height(1.dp).background(Color.White.copy(alpha = 0.08f)),
                                    )
                                }
                                val statusText = when (item.status) {
                                    DownloadStatus.QUEUED -> "Queued"
                                    DownloadStatus.DOWNLOADING ->
                                        if (item.progress != null) "Downloading ${(item.progress * 100).toInt()}%" else "Downloading"
                                    DownloadStatus.SAVED ->
                                        item.savedLocation?.takeIf(String::isNotBlank)?.let { "Completed · Saved to $it" }
                                            ?: "Completed"
                                    DownloadStatus.FAILED -> "Failed: ${item.error ?: "Unknown error"}"
                                    DownloadStatus.CANCELLED -> "Cancelled"
                                }
                                Column(
                                    Modifier.fillMaxWidth()
                                        .clickable(enabled = item.status == DownloadStatus.SAVED) { onOpen(item.id) }
                                        .padding(horizontal = 12.dp, vertical = 8.dp),
                                    verticalArrangement = Arrangement.spacedBy(2.dp),
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(
                                            item.post.downloadFilename(),
                                            modifier = Modifier.weight(1f),
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.SemiBold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                        if (
                                            item.status == DownloadStatus.DOWNLOADING &&
                                            item.progress != 1f
                                        ) {
                                            IconButton(
                                                onClick = { onCancel(item.id) },
                                                modifier = Modifier.size(32.dp),
                                            ) {
                                                Icon(
                                                    Icons.Default.Close,
                                                    contentDescription = "Cancel download",
                                                    modifier = Modifier.size(18.dp),
                                                )
                                            }
                                        }
                                    }
                                    Text(
                                        "${item.post.provider} - ${item.post.artists.joinToString().ifBlank { "Artist info unavailable" }}",
                                        style = MaterialTheme.typography.bodySmall,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(
                                            statusText,
                                            Modifier.weight(1f),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                        if (item.status == DownloadStatus.FAILED) {
                                            TextButton(onClick = { onRetry(item.id) }) { Text("Retry") }
                                        }
                                    }
                                    if (item.status == DownloadStatus.DOWNLOADING) {
                                        if (item.progress == null) {
                                            LinearProgressIndicator(modifier = Modifier.fillMaxWidth(), color = Accent)
                                        } else {
                                            LinearProgressIndicator(
                                                progress = { item.progress },
                                                modifier = Modifier.fillMaxWidth(),
                                                color = Accent,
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

@Composable
private fun SettingSwitch(
    title: String,
    checked: Boolean,
    description: String,
    grouped: Boolean = false,
    onChecked: (Boolean) -> Unit,
) {
    Surface(
        modifier = Modifier.fillMaxWidth().clickable { onChecked(!checked) },
        shape = if (grouped) RoundedCornerShape(0.dp) else RoundedCornerShape(16.dp),
        color = if (grouped) Color.Transparent else Panel,
    ) {
        Row(
            Modifier.fillMaxWidth().heightIn(min = 60.dp).padding(horizontal = 14.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(Modifier.weight(1f).padding(end = 12.dp)) {
                Text(title, style = MaterialTheme.typography.bodyLarge)
                Text(description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Switch(checked = checked, onCheckedChange = onChecked)
        }
    }
}
