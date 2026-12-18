package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.components.CommentsBottomSheet
import com.example.ui.components.ShareBottomSheet
import com.example.ui.components.ShortsBottomNavBar
import com.example.ui.model.AppTab
import com.example.ui.model.FeedFilter
import com.example.ui.screens.HomeFeedScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.SearchScreen
import com.example.ui.screens.UploadScreen
import com.example.ui.theme.AbyssBlack
import com.example.ui.theme.CrispWhite
import com.example.ui.theme.ElectricCoral
import com.example.ui.theme.SlateSurface
import kotlinx.coroutines.flow.collectLatest

@Composable
fun KarthikShortsApp(viewModel: ShortsViewModel) {
    val selectedTab by viewModel.selectedTab.collectAsStateWithLifecycle()
    val feedFilter by viewModel.feedFilter.collectAsStateWithLifecycle()
    val mainState by viewModel.mainState.collectAsStateWithLifecycle()
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
    val searchCategory by viewModel.searchCategory.collectAsStateWithLifecycle()
    val searchResults by viewModel.filteredSearchVideos.collectAsStateWithLifecycle()
    val uploadDraft by viewModel.uploadDraft.collectAsStateWithLifecycle()
    val authState by viewModel.authState.collectAsStateWithLifecycle()
    val commentsVideoId by viewModel.commentsVideoId.collectAsStateWithLifecycle()
    val activeComments by viewModel.activeComments.collectAsStateWithLifecycle()
    val shareVideo by viewModel.shareVideo.collectAsStateWithLifecycle()
    val viewerVideoId by viewModel.viewerVideoId.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(Unit) {
        viewModel.snackbarEvents.collectLatest { message ->
            snackbarHostState.showSnackbar(message)
        }
    }

    // Back handler for modal viewer overlay & secondary tabs
    BackHandler(enabled = viewerVideoId != null) {
        viewModel.closeVideoViewer()
    }
    BackHandler(enabled = viewerVideoId == null && selectedTab != AppTab.HOME) {
        viewModel.selectTab(AppTab.HOME)
    }

    val homeVideos = when (feedFilter) {
        FeedFilter.FOR_YOU -> mainState.allVideos
        FeedFilter.FOLLOWING -> mainState.followingVideos
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Scaffold(
            containerColor = AbyssBlack,
            snackbarHost = {
                SnackbarHost(hostState = snackbarHostState) { data ->
                    Snackbar(
                        snackbarData = data,
                        containerColor = SlateSurface,
                        contentColor = CrispWhite,
                        actionColor = ElectricCoral
                    )
                }
            },
            bottomBar = {
                ShortsBottomNavBar(
                    selectedTab = selectedTab,
                    isOnImmersiveFeed = selectedTab == AppTab.HOME,
                    onSelectTab = viewModel::selectTab
                )
            }
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(bottom = innerPadding.calculateBottomPadding())
            ) {
                when (selectedTab) {
                    AppTab.HOME -> {
                        HomeFeedScreen(
                            videos = homeVideos,
                            feedFilter = feedFilter,
                            isMuted = mainState.isMuted,
                            onSelectFilter = viewModel::selectFeedFilter,
                            onToggleMute = viewModel::toggleMute,
                            onToggleLike = viewModel::toggleLike,
                            onDoubleTapLike = viewModel::setLiked,
                            onToggleSave = viewModel::toggleSave,
                            onToggleFollow = viewModel::toggleFollow,
                            onOpenComments = viewModel::openComments,
                            onOpenShare = viewModel::openShare,
                            onVideoShown = viewModel::recordView,
                            onSearchTagClick = { tag ->
                                viewModel.updateSearchQuery(tag)
                                viewModel.selectTab(AppTab.SEARCH)
                            }
                        )
                    }
                    AppTab.SEARCH -> {
                        SearchScreen(
                            query = searchQuery,
                            selectedCategory = searchCategory,
                            results = searchResults,
                            onQueryChange = viewModel::updateSearchQuery,
                            onCategorySelected = viewModel::selectSearchCategory,
                            onOpenVideo = viewModel::openVideoViewer
                        )
                    }
                    AppTab.UPLOAD -> {
                        UploadScreen(
                            currentUser = mainState.currentUser,
                            draft = uploadDraft,
                            onVideoPicked = viewModel::onVideoPickedFromGallery,
                            onTitleChange = viewModel::updateUploadTitle,
                            onCaptionChange = viewModel::updateUploadCaption,
                            onHashtagsChange = viewModel::updateUploadHashtags,
                            onCategoryChange = viewModel::updateUploadCategory,
                            onAudioChange = viewModel::updateUploadAudio,
                            onPublish = viewModel::publishUpload,
                            onGoToAuth = { viewModel.selectTab(AppTab.PROFILE) }
                        )
                    }
                    AppTab.PROFILE -> {
                        ProfileScreen(
                            currentUser = mainState.currentUser,
                            authState = authState,
                            stats = mainState.profileStats,
                            myVideos = mainState.myVideos,
                            likedVideos = mainState.likedVideos,
                            savedVideos = mainState.savedVideos,
                            onSignIn = viewModel::signIn,
                            onSignUp = viewModel::signUp,
                            onClearAuthError = viewModel::clearAuthError,
                            onSignOut = viewModel::signOut,
                            onUpdateProfile = viewModel::updateProfile,
                            onOpenVideo = viewModel::openVideoViewer,
                            onDeleteVideo = viewModel::deleteOwnVideo
                        )
                    }
                }
            }
        }

        // Full-screen modal VerticalPager when tapping a video from Search or Profile
        AnimatedVisibility(
            visible = viewerVideoId != null,
            enter = fadeIn() + slideInVertically { it / 8 },
            exit = fadeOut() + slideOutVertically { it / 8 }
        ) {
            viewerVideoId?.let { targetId ->
                HomeFeedScreen(
                    videos = mainState.allVideos,
                    feedFilter = FeedFilter.FOR_YOU,
                    isMuted = mainState.isMuted,
                    initialVideoId = targetId,
                    isModalViewer = true,
                    onSelectFilter = {},
                    onToggleMute = viewModel::toggleMute,
                    onToggleLike = viewModel::toggleLike,
                    onDoubleTapLike = viewModel::setLiked,
                    onToggleSave = viewModel::toggleSave,
                    onToggleFollow = viewModel::toggleFollow,
                    onOpenComments = viewModel::openComments,
                    onOpenShare = viewModel::openShare,
                    onVideoShown = viewModel::recordView,
                    onSearchTagClick = { tag ->
                        viewModel.closeVideoViewer()
                        viewModel.updateSearchQuery(tag)
                        viewModel.selectTab(AppTab.SEARCH)
                    },
                    onCloseModal = viewModel::closeVideoViewer
                )
            }
        }

        // Comments bottom sheet
        commentsVideoId?.let { vidId ->
            CommentsBottomSheet(
                comments = activeComments,
                currentUser = mainState.currentUser,
                onAddComment = { text -> viewModel.addComment(vidId, text) },
                onDeleteComment = viewModel::deleteComment,
                onSignInPrompt = viewModel::navigateToProfileAuth,
                onDismiss = viewModel::closeComments
            )
        }

        // Share bottom sheet
        shareVideo?.let { video ->
            ShareBottomSheet(
                video = video,
                onShared = { viewModel.recordShare(video.id) },
                onMessage = { msg -> viewModel.showMessage(msg) },
                onDismiss = viewModel::closeShare
            )
        }
    }
}
