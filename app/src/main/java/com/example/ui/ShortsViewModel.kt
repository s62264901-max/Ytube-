package com.example.ui

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.AuthResult
import com.example.data.CommentEntity
import com.example.data.LocalVideoMeta
import com.example.data.ShortsRepository
import com.example.data.UserEntity
import com.example.ui.model.AppTab
import com.example.ui.model.FeedFilter
import com.example.ui.model.ShortVideoUi
import com.example.ui.model.UserProfileStats
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

private const val GUEST_ACTOR_ID = "__guest__"

data class UploadDraftState(
    val selectedMeta: LocalVideoMeta? = null,
    val title: String = "",
    val caption: String = "",
    val hashtags: String = "#shorts",
    val category: String = "Daily",
    val audioTitle: String = "",
    val isImporting: Boolean = false,
    val isPublishing: Boolean = false,
    val errorMessage: String? = null
)

data class AuthUiState(
    val isLoading: Boolean = false,
    val errorMessage: String? = null
)

data class ShortsMainState(
    val currentUser: UserEntity? = null,
    val allVideos: List<ShortVideoUi> = emptyList(),
    val followingVideos: List<ShortVideoUi> = emptyList(),
    val myVideos: List<ShortVideoUi> = emptyList(),
    val likedVideos: List<ShortVideoUi> = emptyList(),
    val savedVideos: List<ShortVideoUi> = emptyList(),
    val profileStats: UserProfileStats = UserProfileStats(),
    val isMuted: Boolean = false
)

class ShortsViewModel(private val repository: ShortsRepository) : ViewModel() {

    private val _selectedTab = MutableStateFlow(AppTab.HOME)
    val selectedTab: StateFlow<AppTab> = _selectedTab.asStateFlow()

    private val _feedFilter = MutableStateFlow(FeedFilter.FOR_YOU)
    val feedFilter: StateFlow<FeedFilter> = _feedFilter.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _searchCategory = MutableStateFlow("All")
    val searchCategory: StateFlow<String> = _searchCategory.asStateFlow()

    private val _uploadDraft = MutableStateFlow(UploadDraftState())
    val uploadDraft: StateFlow<UploadDraftState> = _uploadDraft.asStateFlow()

    private val _authState = MutableStateFlow(AuthUiState())
    val authState: StateFlow<AuthUiState> = _authState.asStateFlow()

    private val _commentsVideoId = MutableStateFlow<String?>(null)
    val commentsVideoId: StateFlow<String?> = _commentsVideoId.asStateFlow()

    private val _shareVideo = MutableStateFlow<ShortVideoUi?>(null)
    val shareVideo: StateFlow<ShortVideoUi?> = _shareVideo.asStateFlow()

    private val _viewerVideoId = MutableStateFlow<String?>(null)
    val viewerVideoId: StateFlow<String?> = _viewerVideoId.asStateFlow()

    private val _pendingAuthPrompt = MutableStateFlow(false)
    val pendingAuthPrompt: StateFlow<Boolean> = _pendingAuthPrompt.asStateFlow()

    private val _snackbarEvents = MutableSharedFlow<String>(extraBufferCapacity = 16)
    val snackbarEvents: SharedFlow<String> = _snackbarEvents.asSharedFlow()

    init {
        viewModelScope.launch {
            repository.ensureSeedData()
        }
    }

    private data class CoreBundle(
        val userId: String?,
        val users: List<UserEntity>,
        val videos: List<com.example.data.VideoEntity>,
        val isMuted: Boolean
    )

    private val coreFlow = combine(
        repository.currentUserIdFlow,
        repository.allUsersFlow,
        repository.allVideosFlow,
        repository.isMutedFlow
    ) { userId, users, videos, muted ->
        CoreBundle(userId, users, videos, muted)
    }

    private val socialFlow = combine(
        repository.allCommentsFlow,
        repository.allLikesFlow,
        repository.allSavedFlow,
        repository.allFollowsFlow
    ) { comments, likes, saved, follows ->
        SocialBundle(comments, likes, saved, follows)
    }

    private data class SocialBundle(
        val comments: List<CommentEntity>,
        val likes: List<com.example.data.VideoLikeEntity>,
        val saved: List<com.example.data.SavedVideoEntity>,
        val follows: List<com.example.data.FollowEntity>
    )

    val mainState: StateFlow<ShortsMainState> = combine(coreFlow, socialFlow) { core, social ->
        val usersById = core.users.associateBy { it.id }
        val currentUser = core.userId?.let { usersById[it] }
        val actorId = currentUser?.id ?: GUEST_ACTOR_ID

        val likesByVideo = social.likes.groupBy { it.videoId }
        val commentsByVideo = social.comments.groupBy { it.videoId }
        val savedSet = social.saved.filter { it.userId == actorId }.map { it.videoId }.toSet()
        val followingSet = social.follows.filter { it.followerId == actorId }.map { it.creatorId }.toSet()

        val uiVideos = core.videos.map { video ->
            val videoLikes = likesByVideo[video.id].orEmpty()
            val isLiked = videoLikes.any { it.userId == actorId }
            ShortVideoUi(
                entity = video,
                creator = usersById[video.creatorId],
                likeCount = video.baseLikeCount + videoLikes.size,
                commentCount = commentsByVideo[video.id]?.size ?: 0,
                isLiked = isLiked,
                isSaved = video.id in savedSet,
                isFollowingCreator = video.creatorId in followingSet,
                isOwnedByCurrentUser = currentUser != null && video.creatorId == currentUser.id
            )
        }

        val myVideos = if (currentUser != null) {
            uiVideos.filter { it.entity.creatorId == currentUser.id }
        } else {
            emptyList()
        }

        val stats = if (currentUser != null) {
            UserProfileStats(
                postCount = myVideos.size,
                followerCount = social.follows.count { it.creatorId == currentUser.id },
                followingCount = social.follows.count { it.followerId == currentUser.id },
                totalLikesReceived = myVideos.sumOf { it.likeCount }
            )
        } else {
            UserProfileStats()
        }

        ShortsMainState(
            currentUser = currentUser,
            allVideos = uiVideos,
            followingVideos = uiVideos.filter { it.isFollowingCreator || it.isOwnedByCurrentUser },
            myVideos = myVideos,
            likedVideos = uiVideos.filter { it.isLiked },
            savedVideos = uiVideos.filter { it.isSaved },
            profileStats = stats,
            isMuted = core.isMuted
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = ShortsMainState()
    )

    val filteredSearchVideos: StateFlow<List<ShortVideoUi>> = combine(
        mainState,
        _searchQuery,
        _searchCategory
    ) { state, query, category ->
        val q = query.trim().lowercase()
        state.allVideos.filter { item ->
            val matchesCategory = category == "All" || item.entity.category.equals(category, ignoreCase = true)
            val matchesQuery = q.isEmpty() ||
                item.entity.title.lowercase().contains(q) ||
                item.entity.caption.lowercase().contains(q) ||
                item.entity.hashtags.lowercase().contains(q) ||
                item.entity.category.lowercase().contains(q) ||
                item.creatorName.lowercase().contains(q) ||
                item.creatorHandle.lowercase().contains(q)
            matchesCategory && matchesQuery
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = emptyList()
    )

    val activeComments: StateFlow<List<CommentEntity>> = combine(
        repository.allCommentsFlow,
        _commentsVideoId
    ) { allComments, videoId ->
        if (videoId == null) emptyList() else allComments.filter { it.videoId == videoId }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = emptyList()
    )

    fun selectTab(tab: AppTab) {
        _selectedTab.value = tab
    }

    fun selectFeedFilter(filter: FeedFilter) {
        _feedFilter.value = filter
    }

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun selectSearchCategory(category: String) {
        _searchCategory.value = category
    }

    fun openVideoViewer(videoId: String) {
        _viewerVideoId.value = videoId
    }

    fun closeVideoViewer() {
        _viewerVideoId.value = null
    }

    fun openComments(videoId: String) {
        _commentsVideoId.value = videoId
    }

    fun closeComments() {
        _commentsVideoId.value = null
    }

    fun openShare(video: ShortVideoUi) {
        _shareVideo.value = video
    }

    fun closeShare() {
        _shareVideo.value = null
    }

    fun dismissAuthPrompt() {
        _pendingAuthPrompt.value = false
    }

    fun navigateToProfileAuth() {
        _pendingAuthPrompt.value = false
        _commentsVideoId.value = null
        _shareVideo.value = null
        _viewerVideoId.value = null
        _selectedTab.value = AppTab.PROFILE
    }

    fun clearAuthError() {
        _authState.value = _authState.value.copy(errorMessage = null)
    }

    fun showMessage(message: String) {
        _snackbarEvents.tryEmit(message)
    }

    private fun currentActorId(): String = mainState.value.currentUser?.id ?: GUEST_ACTOR_ID

    fun toggleMute() {
        val next = !mainState.value.isMuted
        viewModelScope.launch { repository.setMuted(next) }
    }

    fun toggleLike(videoId: String) {
        viewModelScope.launch {
            repository.toggleLike(videoId, currentActorId())
        }
    }

    fun setLiked(videoId: String) {
        viewModelScope.launch {
            val item = mainState.value.allVideos.find { it.id == videoId }
            if (item != null && !item.isLiked) {
                repository.toggleLike(videoId, currentActorId())
            }
        }
    }

    fun toggleSave(videoId: String) {
        val item = mainState.value.allVideos.find { it.id == videoId }
        viewModelScope.launch {
            repository.toggleSave(videoId, currentActorId())
            val msg = if (item?.isSaved == true) "Removed from Saved" else "Saved to your library"
            _snackbarEvents.tryEmit(msg)
        }
    }

    fun toggleFollow(creatorId: String) {
        val user = mainState.value.currentUser
        if (user == null) {
            _snackbarEvents.tryEmit("Sign in on Profile to follow creators")
            return
        }
        if (user.id == creatorId) return
        viewModelScope.launch {
            repository.toggleFollow(user.id, creatorId)
        }
    }

    fun addComment(videoId: String, text: String) {
        val user = mainState.value.currentUser
        if (user == null) {
            _pendingAuthPrompt.value = true
            _snackbarEvents.tryEmit("Sign in to post a comment")
            return
        }
        viewModelScope.launch {
            repository.addComment(videoId, user, text)
                .onFailure { _snackbarEvents.tryEmit(it.message ?: "Could not post comment") }
        }
    }

    fun deleteComment(commentId: String) {
        val user = mainState.value.currentUser ?: return
        viewModelScope.launch {
            repository.deleteComment(commentId, user.id)
        }
    }

    fun recordShare(videoId: String) {
        viewModelScope.launch { repository.recordShare(videoId) }
    }

    fun recordView(videoId: String) {
        viewModelScope.launch { repository.recordView(videoId) }
    }

    fun signUp(displayName: String, handle: String, email: String, password: String, bio: String) {
        viewModelScope.launch {
            _authState.value = AuthUiState(isLoading = true)
            when (val result = repository.signUp(displayName, handle, email, password, bio)) {
                is AuthResult.Success -> {
                    _authState.value = AuthUiState()
                    _snackbarEvents.tryEmit("Welcome to Ytube, ${result.user.displayName}!")
                }
                is AuthResult.Error -> {
                    _authState.value = AuthUiState(errorMessage = result.message)
                }
            }
        }
    }

    fun signIn(email: String, password: String) {
        viewModelScope.launch {
            _authState.value = AuthUiState(isLoading = true)
            when (val result = repository.signIn(email, password)) {
                is AuthResult.Success -> {
                    _authState.value = AuthUiState()
                    _snackbarEvents.tryEmit("Signed in as @${result.user.handle}")
                }
                is AuthResult.Error -> {
                    _authState.value = AuthUiState(errorMessage = result.message)
                }
            }
        }
    }

    fun signOut() {
        viewModelScope.launch {
            repository.signOut()
            _snackbarEvents.tryEmit("Signed out")
        }
    }

    fun updateProfile(displayName: String, bio: String) {
        val user = mainState.value.currentUser ?: return
        viewModelScope.launch {
            repository.updateProfile(user.id, displayName, bio)
                .onSuccess { _snackbarEvents.tryEmit("Profile updated") }
                .onFailure { _snackbarEvents.tryEmit("Could not update profile") }
        }
    }

    fun onVideoPickedFromGallery(uri: Uri) {
        viewModelScope.launch {
            _uploadDraft.value = _uploadDraft.value.copy(isImporting = true, errorMessage = null)
            repository.importGalleryVideo(uri)
                .onSuccess { meta ->
                    _uploadDraft.value = _uploadDraft.value.copy(
                        selectedMeta = meta,
                        isImporting = false,
                        errorMessage = null
                    )
                }
                .onFailure { err ->
                    _uploadDraft.value = _uploadDraft.value.copy(
                        isImporting = false,
                        errorMessage = err.message ?: "Failed to load video from gallery"
                    )
                }
        }
    }

    fun updateUploadTitle(value: String) {
        _uploadDraft.value = _uploadDraft.value.copy(title = value, errorMessage = null)
    }

    fun updateUploadCaption(value: String) {
        _uploadDraft.value = _uploadDraft.value.copy(caption = value)
    }

    fun updateUploadHashtags(value: String) {
        _uploadDraft.value = _uploadDraft.value.copy(hashtags = value)
    }

    fun updateUploadCategory(value: String) {
        _uploadDraft.value = _uploadDraft.value.copy(category = value)
    }

    fun updateUploadAudio(value: String) {
        _uploadDraft.value = _uploadDraft.value.copy(audioTitle = value)
    }

    fun publishUpload() {
        val user = mainState.value.currentUser
        if (user == null) {
            _selectedTab.value = AppTab.PROFILE
            _snackbarEvents.tryEmit("Sign in first to publish your Short")
            return
        }
        val draft = _uploadDraft.value
        val meta = draft.selectedMeta
        if (meta == null) {
            _uploadDraft.value = draft.copy(errorMessage = "Please select a video from your gallery first.")
            return
        }
        if (draft.title.trim().isEmpty()) {
            _uploadDraft.value = draft.copy(errorMessage = "Add a catchy title before publishing.")
            return
        }
        viewModelScope.launch {
            _uploadDraft.value = draft.copy(isPublishing = true, errorMessage = null)
            repository.publishShort(
                creator = user,
                meta = meta,
                title = draft.title,
                caption = draft.caption,
                hashtags = draft.hashtags,
                category = draft.category,
                audioTitle = draft.audioTitle
            ).onSuccess {
                _uploadDraft.value = UploadDraftState()
                _feedFilter.value = FeedFilter.FOR_YOU
                _selectedTab.value = AppTab.HOME
                _snackbarEvents.tryEmit("Your Short is live on the feed!")
            }.onFailure { err ->
                _uploadDraft.value = _uploadDraft.value.copy(
                    isPublishing = false,
                    errorMessage = err.message ?: "Failed to publish Short"
                )
            }
        }
    }

    fun deleteOwnVideo(video: ShortVideoUi) {
        val user = mainState.value.currentUser ?: return
        viewModelScope.launch {
            repository.deleteVideo(video.entity, user.id)
            _snackbarEvents.tryEmit("Short deleted")
        }
    }

    class Factory(private val repository: ShortsRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return ShortsViewModel(repository) as T
        }
    }
}
