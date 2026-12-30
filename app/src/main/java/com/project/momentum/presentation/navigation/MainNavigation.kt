package com.project.momentum.presentation.navigation

import android.net.Uri
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.ExperimentalAnimationApi
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionLayout
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.NavBackStack
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberDecoratedNavEntries
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.LocalNavAnimatedContentScope
import androidx.navigation3.ui.NavDisplay
import com.project.momentum.domain.auth.model.LoginType
import com.project.momentum.presentation.account.ui.AccountRoot
import com.project.momentum.presentation.auth.ui.RegistrationFlow
import com.project.momentum.presentation.auth.ui.SignInFlow
import com.project.momentum.presentation.auth.ui.WelcomeScreen
import com.project.momentum.presentation.cameracontentpager.ui.CameraContentPager
import com.project.momentum.presentation.cameracontentpager.ui.MainScreenPage
import com.project.momentum.presentation.contentcreation.models.ContentCreationMode
import com.project.momentum.presentation.contentcreation.ui.DeviceMediaPreview
import com.project.momentum.presentation.editingaccount.ui.EditingAccountRoot
import com.project.momentum.presentation.editingaccount.viewmodel.AccountInfo
import com.project.momentum.presentation.friends.ui.FriendAccountRoot
import com.project.momentum.presentation.friends.ui.FriendsScreenRoute
import com.project.momentum.presentation.offline.ui.NoInternetScreen
import com.project.momentum.presentation.posts.ui.GalleryScreen
import com.project.momentum.presentation.posts.ui.WatchPhotoScreenRoute
import com.project.momentum.presentation.settings.ui.DeleteAccountCheckCodeScreenRoot
import com.project.momentum.presentation.settings.ui.SettingsMainScreenRoot
import com.project.momentum.presentation.settings.ui.SettingsPremiumScreenRoot
import com.project.momentum.presentation.navigation.viewmodel.AppStartState
import com.project.momentum.presentation.navigation.viewmodel.AppStartViewModel
import com.project.momentum.presentation.common.assets.MainTopBar
import com.project.momentum.presentation.common.common.LoadingOverlay
import com.project.momentum.presentation.common.theme.ThemeManager
import com.project.momentum.presentation.posts.ui.WatchHiddenPhotoScreenRoute
import com.project.momentum.presentation.settings.ui.HiddenPosts

private const val NAV_ENTER_DURATION_MS = 300
private const val NAV_EXIT_DURATION_MS = 250
private const val CAMERA_SCENE = "momentum.camera"

@OptIn(ExperimentalAnimationApi::class)
private fun cameraOverlayTransitions(enter: EnterTransition, exit: ExitTransition) =
    NavDisplay.transitionSpec {
        if (initialState.metadata[CAMERA_SCENE] == true) {
            enter togetherWith ExitTransition.KeepUntilTransitionsFinished
        } else null
    } + NavDisplay.popTransitionSpec {
        if (targetState.metadata[CAMERA_SCENE] == true) EnterTransition.None togetherWith exit else null
    } + NavDisplay.predictivePopTransitionSpec { _ ->
        if (targetState.metadata[CAMERA_SCENE] == true) EnterTransition.None togetherWith exit else null
    }

private val profileTransitions = cameraOverlayTransitions(
    enter = slideInHorizontally(tween(NAV_ENTER_DURATION_MS)) { -it },
    exit = slideOutHorizontally(tween(NAV_EXIT_DURATION_MS)) { -it }
)

private val settingsTransitions = cameraOverlayTransitions(
    enter = slideInHorizontally(tween(NAV_ENTER_DURATION_MS)) { it },
    exit = slideOutHorizontally(tween(NAV_EXIT_DURATION_MS)) { it }
)

private val friendsTransitions = cameraOverlayTransitions(
    enter = expandVertically(tween(NAV_ENTER_DURATION_MS), expandFrom = Alignment.Top),
    exit = shrinkVertically(tween(NAV_EXIT_DURATION_MS), shrinkTowards = Alignment.Top)
)

@OptIn(ExperimentalSharedTransitionApi::class, ExperimentalAnimationApi::class)
@Composable
fun MainScreen(
    themeManager: ThemeManager
) {

    val appStartViewModel: AppStartViewModel = hiltViewModel()
    val state = appStartViewModel.state

    LaunchedEffect(Unit) {
        appStartViewModel.restoreSession()
    }

    val startRoute = when (state) {
        AppStartState.Authorized -> NavRoutes.Camera
        AppStartState.Unauthorized -> NavRoutes.Welcome
        AppStartState.Loading -> null
        AppStartState.NoInternetConnection -> NavRoutes.NoInternetConnection
    }



    if (startRoute == null) {
        LoadingOverlay()
        return
    }
    val backStack: NavBackStack<NavKey> = rememberNavBackStack(startRoute)

    if (backStack.firstOrNull() == NavRoutes.RegistrationLogin) {
        LaunchedEffect(backStack) {
            backStack.clear()
            backStack.add(startRoute)
        }
        return
    }

    LaunchedEffect(state) {
        if (state == AppStartState.Authorized && backStack.firstOrNull() !is NavRoutes.Camera) {
            backStack.clear()
            backStack.add(NavRoutes.Camera)
        }
    }

    fun setBase(route: NavRoutes) {
        if (backStack.isEmpty()) {
            backStack.add(route)
            return
        }
        backStack[0] = route
    }

    fun openOverlay(route: NavRoutes) {
        backStack.add(route)
    }

    fun openAuthForm(from: NavRoutes, to: NavRoutes) {
        if (backStack.lastOrNull() == from) backStack.add(to)
    }

    fun closeOverlay() {
        val last = backStack.lastOrNull()
        if (last != null && last.isOverlayRoute() && backStack.size > 1) {
            backStack.removeAt(backStack.lastIndex)
        }
    }

    fun openCameraAfterSignIn() {
        backStack.clear()
        backStack.add(NavRoutes.Camera)
    }

    fun closeGallery() {
        val last = backStack.lastOrNull()
        if (last is NavRoutes.Gallery && backStack.size > 1) {
            backStack.removeAt(backStack.lastIndex)
        } else {
            setBase(NavRoutes.Camera)
        }
    }

    fun currentBackTo(): String {
        val lastBase = backStack.lastOrNull { !it.isOverlayRoute() }
        return when (lastBase) {
            is NavRoutes.Gallery -> "gallery"
            is NavRoutes.Recorder -> "recorder"
            else -> "camera"
        }
    }

    fun closeAllUntilUpperElement() {
        while (backStack.size != 1) {
            backStack.removeAt(0)
        }
    }

    @Composable
    fun BoxScope.NavigationTopBar() {
        fun openFromTopBar(route: NavRoutes) {
            val current = backStack.lastOrNull()
            if (current == NavRoutes.Camera || current.usesGlobalTopBar()) openOverlay(route)
        }

        MainTopBar(
            onProfileClick = { openFromTopBar(NavRoutes.Account(currentBackTo())) },
            onGoToFriends = { openFromTopBar(NavRoutes.Friends) },
            onGoToSettings = { openFromTopBar(NavRoutes.Settings(currentBackTo())) },
            modifier = Modifier
                .align(Alignment.TopCenter)
                .windowInsetsPadding(
                    WindowInsets.safeDrawing.only(
                        WindowInsetsSides.Top + WindowInsetsSides.Horizontal
                    )
                )
        )
    }

    val saveableStateHolder = rememberSaveableStateHolder()
    val savedStateDecorator = rememberSaveableStateHolderNavEntryDecorator<NavKey>(saveableStateHolder)
    val entryDecorators = if (backStack.firstOrNull() == NavRoutes.Welcome) {
        listOf(savedStateDecorator, rememberViewModelStoreNavEntryDecorator<NavKey>())
    } else {
        listOf(savedStateDecorator)
    }

    Box(Modifier.fillMaxSize()) {
        SharedTransitionLayout(Modifier.fillMaxSize()) {
            val sharedTransitionScope = this
            val navEntryProvider = entryProvider<NavKey> {
                entry<NavRoutes.NoInternetConnection> {
                    NoInternetScreen(
                        onRetryClick = {
                            appStartViewModel.retrySession()
                        },
                        onOpenSettingsClick = {}
                    )
                }

                entry<NavRoutes.Welcome> {
                    WelcomeScreen(
                        onRegister = { openAuthForm(NavRoutes.Welcome, NavRoutes.RegistrationLogin) },
                        onLogin = { openAuthForm(NavRoutes.Welcome, NavRoutes.AuthorizationLogin) },
                    )
                }

                entry<NavRoutes.RegistrationLogin> {
                    RegistrationFlow(
                        onExit = ::closeOverlay,
                        onLogin = { openAuthForm(NavRoutes.RegistrationLogin, NavRoutes.AuthorizationLogin) },
                        onAuthenticated = ::openCameraAfterSignIn,
                        onVkAuth = { appStartViewModel.onForeignIdAuth(LoginType.VKID) },
                    )
                }

                entry<NavRoutes.AuthorizationLogin> {
                    SignInFlow(
                        onExit = ::closeOverlay,
                        onAuthenticated = ::openCameraAfterSignIn,
                        onVkAuth = { appStartViewModel.onForeignIdAuth(LoginType.VKID) },
                    )
                }

                // Экраны создания контента

                entry<NavRoutes.Camera>(metadata = mapOf(CAMERA_SCENE to true)) {
                    Box(Modifier.fillMaxSize()) {
                        CameraContentPager(
                            initialMode = ContentCreationMode.Camera,
                            onGoToGallery = {
                                openOverlay(NavRoutes.Gallery)
                            },
                            sharedTransitionScope = sharedTransitionScope,
                            animatedVisibilityScope = LocalNavAnimatedContentScope.current
                        )
                        if (!backStack.lastOrNull().usesGlobalTopBar()) NavigationTopBar()
                    }
                }

                entry<NavRoutes.ContentWatch> { post ->

                    CameraContentPager(
                        mainScreenPage = MainScreenPage.MEDIA_VIEW,
                        initialMode = ContentCreationMode.Camera,
                        onGoToGallery = {
                            openOverlay(NavRoutes.Gallery)
                        },
                        sharedTransitionScope = sharedTransitionScope,
                        animatedVisibilityScope = LocalNavAnimatedContentScope.current,
                        currentPost = post.post
                    )
                }



                entry<NavRoutes.Recorder> {
                    CameraContentPager(
                        initialMode = ContentCreationMode.Audio,
                        onGoToGallery = {
                            openOverlay(NavRoutes.Gallery)
                        },
                        sharedTransitionScope = sharedTransitionScope,
                        animatedVisibilityScope = LocalNavAnimatedContentScope.current
                    )
                }

                entry<NavRoutes.Gallery> {
                    GalleryScreen(
                        onPostClick = { post ->
                            openOverlay(NavRoutes.ContentWatch(post = post))
                            closeAllUntilUpperElement()
                        },
                        onBackClick = ::closeGallery,
                        sharedTransitionScope = sharedTransitionScope,
                        animatedVisibilityScope = LocalNavAnimatedContentScope.current,
                    )
                }

                entry<NavRoutes.HiddenPosts> {
                    HiddenPosts(
                        onPostClick = { post ->
                            openOverlay(NavRoutes.PreviewHiddenPhoto(post = post))
                        },
                        onBackClick = {
                            closeOverlay()
                        },
                        sharedTransitionScope = sharedTransitionScope,
                        animatedVisibilityScope = LocalNavAnimatedContentScope.current,
                    )
                }

                entry<NavRoutes.PreviewHiddenPhoto> { route ->
                    WatchHiddenPhotoScreenRoute(
                        onGoToTakePhoto = {
                            openOverlay(NavRoutes.Camera)
                        },
                        onGoToGallery = {
                            closeOverlay()
                        },
                        postIndex = route.post,
                    )
                }

                entry<NavRoutes.Settings>(metadata = settingsTransitions) {
                    val isDefaultTheme by themeManager.isDefaultTheme.collectAsState()
                    SettingsMainScreenRoot(
                        onBackClick = {
                            closeOverlay()
                        },
                        onThemeChange = { themeManager.toggleTheme() },
                        onHiddenPosts = { openOverlay(NavRoutes.HiddenPosts) },
                        onPremiumClick = {
                            openOverlay(NavRoutes.Premium)
                        },
                        onLogoutClick = {
                            appStartViewModel.logout()
                            backStack.clear()
                            setBase(NavRoutes.Welcome)
                        },
                        onDeleteAccountClick = {
                            openOverlay(NavRoutes.DeleteAccountCheckCode)
                        },
                        appStartViewModel = appStartViewModel,
                        isDefaultTheme = isDefaultTheme
                    )
                }

                entry<NavRoutes.Account>(metadata = profileTransitions) {
                    AccountRoot(
                        onPostClick = { post, userId ->
                            openOverlay(
                                NavRoutes.PreviewPhoto(
                                    post = post,
                                    userId = userId
                                )
                            )
                        },
                        onGoToPreview = { uri, mediaType ->
                            openOverlay(NavRoutes.DeviceMedia(uri.toString(), mediaType))
                        },
                        onEditClick = { uiInfoState ->
                            openOverlay(
                                NavRoutes.EditAccount(
                                    currentUserInfo = AccountInfo(
                                        username = uiInfoState.name,
                                        email = uiInfoState.email,
                                        phone = uiInfoState.phone,
                                        profilePhotoURL = uiInfoState.profilePhotoURL
                                    )
                                )
                            )
                        },
                        onBackClick = {
                            closeOverlay()
                        },
                        onGoToCamera = {
                            backStack.clear()
                            setBase(NavRoutes.Camera)
                        },
                        sharedTransitionScope = sharedTransitionScope,
                        animatedVisibilityScope = LocalNavAnimatedContentScope.current,
                    )
                }

                entry<NavRoutes.Friends>(metadata = friendsTransitions) {
                    FriendsScreenRoute(
                        sharedTransitionScope = sharedTransitionScope,
                        animatedVisibilityScope = LocalNavAnimatedContentScope.current,
                        onBackClick = {
                            closeOverlay()
                        },
                        onFriendClick = { friend ->
                            openOverlay(NavRoutes.FriendAccount(friend))
                        }
                    )
                }

                entry<NavRoutes.FriendAccount> { route ->
                    FriendAccountRoot(
                        friend = route.friend,
                        sharedTransitionScope = sharedTransitionScope,
                        animatedVisibilityScope = LocalNavAnimatedContentScope.current,
                        onPostClick = { post, userId ->
                            openOverlay(
                                NavRoutes.PreviewPhoto(
                                    post = post,
                                    userId = userId
                                )
                            )
                        },
                        onBackClick = {
                            closeOverlay()
                        }
                    )
                }

                entry<NavRoutes.EditAccount> { route ->
                    EditingAccountRoot(
                        currentUserInfo = route.currentUserInfo,
                        onBackClick = { closeOverlay() },
                        onContinueClick = { closeOverlay() }
                    )
                }

                entry<NavRoutes.DeviceMedia> { route ->
                    DeviceMediaPreview(
                        uri = Uri.parse(route.uri),
                        mediaType = route.mediaTypeToSend,
                        onClose = ::closeOverlay
                    )
                }

                entry<NavRoutes.PreviewPhoto> { route ->

                    WatchPhotoScreenRoute(
                        onGoToTakePhoto = {
                            openOverlay(NavRoutes.Camera)
                        },
                        onGoToGallery = {
                            closeOverlay()
                        },
                        postIndex = route.post,
                        userId = route.userId,
                        sharedTransitionScope = sharedTransitionScope,
                        animatedVisibilityScope = LocalNavAnimatedContentScope.current,
                    )

                }


                entry<NavRoutes.DeleteAccountCheckCode> {
                    DeleteAccountCheckCodeScreenRoot(
                        onBackClick = {
                            closeOverlay()
                        },
                        onContinueClick = {
                            val toRemove = backStack.filter {
                                it is NavRoutes.DeleteAccountCheckCode
                            }
                            toRemove.forEach { backStack.remove(it) }
                            appStartViewModel.endSession()
                            backStack.clear()
                            setBase(NavRoutes.Welcome)
                        }
                    )
                }

                entry<NavRoutes.Premium> {
                    SettingsPremiumScreenRoot(onBackClick = ::closeOverlay)
                }
            }

            val entries = rememberDecoratedNavEntries(
                backStack = backStack,
                entryDecorators = entryDecorators,
                entryProvider = navEntryProvider
            )

            NavDisplay(
                entries = entries,
                transitionSpec = {
                    fadeIn(tween(NAV_ENTER_DURATION_MS)) togetherWith ExitTransition.KeepUntilTransitionsFinished
                },
                popTransitionSpec = {
                    EnterTransition.None togetherWith fadeOut(tween(NAV_EXIT_DURATION_MS))
                },
                predictivePopTransitionSpec = { _ ->
                    EnterTransition.None togetherWith fadeOut(tween(NAV_EXIT_DURATION_MS))
                },
                onBack = {
                    if (backStack.size > 1) {
                        backStack.removeAt(backStack.lastIndex)
                    }
                }
            )
        }
        if (backStack.lastOrNull().usesGlobalTopBar()) {
            NavigationTopBar()
        }
    }
}

private fun NavKey?.usesGlobalTopBar(): Boolean = when (this) {
    NavRoutes.Recorder,
    NavRoutes.Gallery,
    is NavRoutes.DeviceMedia,
    is NavRoutes.ContentWatch,
    is NavRoutes.PreviewPhoto,
    is NavRoutes.PreviewHiddenPhoto -> true

    else -> false
}

private fun NavKey.isOverlayRoute(): Boolean {
    return when (this) {
        is NavRoutes.NoInternetConnection,
        is NavRoutes.Camera,
        is NavRoutes.Recorder,
        is NavRoutes.Gallery,
        is NavRoutes.DeleteAccountConfirmation -> false

        else -> true
    }
}
