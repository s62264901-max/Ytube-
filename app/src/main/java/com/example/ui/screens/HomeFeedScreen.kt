package com.example.ui.screens

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.pager.VerticalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.filled.VideoLibrary
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.ui.components.CreatorAvatarCircle
import com.example.ui.components.ShortVideoPlayerSurface
import com.example.ui.model.FeedFilter
import com.example.ui.model.ShortVideoUi
import com.example.ui.model.formatCompactCount
import com.example.ui.model.initialsOf
import com.example.ui.theme.AbyssBlack
import com.example.ui.theme.CrispWhite
import com.example.ui.theme.CyanPulse
import com.example.ui.theme.ElectricCoral
import com.example.ui.theme.GlassBorder
import com.example.ui.theme.GlassPillDark
import com.example.ui.theme.LikeRed
import com.example.ui.theme.MutedZinc
import com.example.ui.theme.SaveAmber
import com.example.ui.theme.SoftSilver
import com.example.ui.theme.SunsetAmber

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun HomeFeedScreen(
    videos: List<ShortVideoUi>,
    feedFilter: FeedFilter,
    isMuted: Boolean,
    initialVideoId: String? = null,
    isModalViewer: Boolean = false,
    onSelectFilter: (FeedFilter) -> Unit,
    onToggleMute: () -> Unit,
    onToggleLike: (String) -> Unit,
    onDoubleTapLike: (String) -> Unit,
    onToggleSave: (String) -> Unit,
    onToggleFollow: (String) -> Unit,
    onOpenComments: (String) -> Unit,
    onOpenShare: (ShortVideoUi) -> Unit,
    onVideoShown: (String) -> Unit,
    onSearchTagClick: (String) -> Unit,
    onCloseModal: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(AbyssBlack)
    ) {
        if (videos.isEmpty()) {
            EmptyFeedView(
                isFollowingTab = feedFilter == FeedFilter.FOLLOWING && !isModalViewer,
                onSwitchToForYou = { onSelectFilter(FeedFilter.FOR_YOU) }
            )
        } else {
            val startIndex = remember(videos, initialVideoId) {
                if (initialVideoId == null) 0
                else videos.indexOfFirst { it.id == initialVideoId }.coerceAtLeast(0)
            }
            val pagerState = rememberPagerState(
                initialPage = startIndex,
                pageCount = { videos.size }
            )

            LaunchedEffect(pagerState.currentPage, videos) {
                videos.getOrNull(pagerState.currentPage)?.let { current ->
                    onVideoShown(current.id)
                }
            }

            VerticalPager(
                state = pagerState,
                beyondViewportPageCount = 1,
                modifier = Modifier
                    .fillMaxSize()
                    .testTag("shorts_vertical_pager")
            ) { page ->
                val video = videos[page]
                val isCurrentPage = pagerState.currentPage == page
                ShortReelPage(
                    video = video,
                    isActive = isCurrentPage,
                    isMuted = isMuted,
                    onToggleLike = { onToggleLike(video.id) },
                    onDoubleTapLike = { onDoubleTapLike(video.id) },
                    onToggleSave = { onToggleSave(video.id) },
                    onToggleFollow = { onToggleFollow(video.entity.creatorId) },
                    onOpenComments = { onOpenComments(video.id) },
                    onOpenShare = { onOpenShare(video) },
                    onSearchTagClick = onSearchTagClick
                )
            }
        }

        // Top floating header bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .windowInsetsPadding(WindowInsets.statusBars)
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            if (isModalViewer && onCloseModal != null) {
                IconButton(
                    onClick = onCloseModal,
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(GlassPillDark)
                        .testTag("close_viewer_button")
                ) {
                    Icon(
                        imageVector = Icons.Filled.Close,
                        contentDescription = "Close video",
                        tint = CrispWhite
                    )
                }
                Text(
                    text = "Ytube",
                    style = MaterialTheme.typography.titleMedium,
                    color = CrispWhite
                )
            } else {
                // Brand micro mark
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(
                                Brush.linearGradient(listOf(ElectricCoral, SunsetAmber))
                            )
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Ytube",
                        style = MaterialTheme.typography.titleLarge,
                        color = CrispWhite,
                        fontWeight = FontWeight.ExtraBold
                    )
                }

                // Segmented glass switcher: For You | Following
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(24.dp))
                        .background(GlassPillDark)
                        .border(1.dp, GlassBorder, RoundedCornerShape(24.dp))
                        .padding(3.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    FilterPill(
                        label = "For You",
                        selected = feedFilter == FeedFilter.FOR_YOU,
                        tag = "feed_tab_for_you",
                        onClick = { onSelectFilter(FeedFilter.FOR_YOU) }
                    )
                    FilterPill(
                        label = "Following",
                        selected = feedFilter == FeedFilter.FOLLOWING,
                        tag = "feed_tab_following",
                        onClick = { onSelectFilter(FeedFilter.FOLLOWING) }
                    )
                }
            }

            IconButton(
                onClick = onToggleMute,
                modifier = Modifier
                    .clip(CircleShape)
                    .background(GlassPillDark)
                    .testTag("feed_mute_button")
            ) {
                Icon(
                    imageVector = if (isMuted) {
                        Icons.AutoMirrored.Filled.VolumeOff
                    } else {
                        Icons.AutoMirrored.Filled.VolumeUp
                    },
                    contentDescription = if (isMuted) "Unmute" else "Mute",
                    tint = CrispWhite,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

@Composable
private fun FilterPill(
    label: String,
    selected: Boolean,
    tag: String,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(20.dp))
            .background(if (selected) ElectricCoral else Color.Transparent)
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 7.dp)
            .testTag(tag),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = if (selected) CrispWhite else SoftSilver,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
        )
    }
}

@Composable
private fun ShortReelPage(
    video: ShortVideoUi,
    isActive: Boolean,
    isMuted: Boolean,
    onToggleLike: () -> Unit,
    onDoubleTapLike: () -> Unit,
    onToggleSave: () -> Unit,
    onToggleFollow: () -> Unit,
    onOpenComments: () -> Unit,
    onOpenShare: () -> Unit,
    onSearchTagClick: (String) -> Unit
) {
    var captionExpanded by remember(video.id) { mutableStateOf(false) }

    val likeScale by animateFloatAsState(
        targetValue = if (video.isLiked) 1.2f else 1f,
        animationSpec = spring(dampingRatio = 0.45f, stiffness = 500f),
        label = "like_scale"
    )

    val discTransition = rememberInfiniteTransition(label = "disc")
    val discAngle by discTransition.animateFloat(
        initialValue = 0f,
        targetValue = if (isActive) 360f else 0f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 5500, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "disc_angle"
    )

    val textShadow = Shadow(color = Color.Black.copy(alpha = 0.7f), blurRadius = 8f)

    Box(modifier = Modifier.fillMaxSize()) {
        ShortVideoPlayerSurface(
            video = video,
            isActive = isActive,
            isMuted = isMuted,
            onDoubleTapLike = onDoubleTapLike
        )

        // Bottom metadata & right-hand action rail
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.BottomCenter)
                .padding(start = 16.dp, end = 10.dp, bottom = 18.dp),
            verticalAlignment = Alignment.Bottom
        ) {
            // Left: Creator info, title, caption, hashtags, audio bar
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(end = 12.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "@${video.creatorHandle}",
                        style = MaterialTheme.typography.titleMedium.copy(shadow = textShadow),
                        color = CrispWhite,
                        fontWeight = FontWeight.Bold
                    )
                    if (video.creatorVerified) {
                        Icon(
                            imageVector = Icons.Filled.Verified,
                            contentDescription = "Verified creator",
                            tint = CyanPulse,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                    if (!video.isOwnedByCurrentUser) {
                        Box(
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .clip(RoundedCornerShape(16.dp))
                                .background(
                                    if (video.isFollowingCreator) Color.White.copy(alpha = 0.2f)
                                    else ElectricCoral
                                )
                                .clickable(onClick = onToggleFollow)
                                .padding(horizontal = 12.dp, vertical = 5.dp)
                                .testTag("follow_button_${video.id}")
                        ) {
                            Text(
                                text = if (video.isFollowingCreator) "Following" else "Follow",
                                style = MaterialTheme.typography.labelSmall,
                                color = CrispWhite,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = video.entity.title,
                    style = MaterialTheme.typography.titleLarge.copy(shadow = textShadow),
                    color = CrispWhite,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )

                if (video.entity.caption.isNotBlank()) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = video.entity.caption,
                        style = MaterialTheme.typography.bodyMedium.copy(shadow = textShadow),
                        color = SoftSilver,
                        maxLines = if (captionExpanded) 5 else 2,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.clickable { captionExpanded = !captionExpanded }
                    )
                }

                if (video.entity.hashtags.isNotBlank()) {
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        video.entity.hashtags
                            .split(" ")
                            .filter { it.isNotBlank() }
                            .take(3)
                            .forEach { tag ->
                                Text(
                                    text = tag,
                                    style = MaterialTheme.typography.labelMedium.copy(shadow = textShadow),
                                    color = CyanPulse,
                                    modifier = Modifier.clickable { onSearchTagClick(tag) }
                                )
                            }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))
                // Audio chip
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(14.dp))
                        .background(GlassPillDark)
                        .padding(horizontal = 10.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Filled.MusicNote,
                        contentDescription = null,
                        tint = CrispWhite,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = video.entity.audioTitle,
                        style = MaterialTheme.typography.labelSmall,
                        color = CrispWhite,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            // Right: Action rail (Avatar, Like, Comment, Save, Share, Spinning Disc)
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(contentAlignment = Alignment.BottomCenter) {
                    CreatorAvatarCircle(
                        initials = initialsOf(video.creatorName),
                        colorHex = video.creatorColorHex,
                        sizeDp = 46,
                        ringColor = CrispWhite,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )
                    if (!video.isOwnedByCurrentUser) {
                        Box(
                            modifier = Modifier
                                .size(22.dp)
                                .clip(CircleShape)
                                .background(if (video.isFollowingCreator) CrispWhite else ElectricCoral)
                                .clickable(onClick = onToggleFollow),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Check,
                                contentDescription = if (video.isFollowingCreator) "Following" else "Follow",
                                tint = if (video.isFollowingCreator) AbyssBlack else CrispWhite,
                                modifier = Modifier.size(13.dp)
                            )
                        }
                    }
                }

                ReelActionButton(
                    icon = if (video.isLiked) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                    count = formatCompactCount(video.likeCount),
                    contentDescription = "Like video",
                    tint = if (video.isLiked) LikeRed else CrispWhite,
                    iconScale = likeScale,
                    tag = "like_button_${video.id}",
                    onClick = onToggleLike
                )

                ReelActionButton(
                    icon = Icons.Outlined.ChatBubbleOutline,
                    count = formatCompactCount(video.commentCount),
                    contentDescription = "Open comments",
                    tint = CrispWhite,
                    tag = "comment_button_${video.id}",
                    onClick = onOpenComments
                )

                ReelActionButton(
                    icon = if (video.isSaved) Icons.Filled.Bookmark else Icons.Outlined.BookmarkBorder,
                    count = if (video.isSaved) "Saved" else "Save",
                    contentDescription = "Save video",
                    tint = if (video.isSaved) SaveAmber else CrispWhite,
                    tag = "save_button_${video.id}",
                    onClick = onToggleSave
                )

                ReelActionButton(
                    icon = Icons.Filled.Share,
                    count = formatCompactCount(video.entity.shareCount),
                    contentDescription = "Share video",
                    tint = CrispWhite,
                    tag = "share_button_${video.id}",
                    onClick = onOpenShare
                )

                Spacer(modifier = Modifier.height(2.dp))
                // Spinning vinyl audio disc
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .rotate(discAngle)
                        .clip(CircleShape)
                        .background(
                            Brush.radialGradient(
                                listOf(Color(0xFF3E3E4C), Color(0xFF14141A), Color(0xFF060608))
                            )
                        )
                        .border(1.5.dp, GlassBorder, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(14.dp)
                            .clip(CircleShape)
                            .background(Color(video.creatorColorHex))
                    )
                }
            }
        }
    }
}

@Composable
private fun ReelActionButton(
    icon: ImageVector,
    count: String,
    contentDescription: String,
    tint: Color,
    tag: String,
    iconScale: Float = 1f,
    onClick: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.testTag(tag)
    ) {
        IconButton(onClick = onClick) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(Color.Black.copy(alpha = 0.28f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = contentDescription,
                    tint = tint,
                    modifier = Modifier
                        .size(27.dp)
                        .scale(iconScale)
                )
            }
        }
        Text(
            text = count,
            style = MaterialTheme.typography.labelSmall.copy(
                shadow = Shadow(color = Color.Black.copy(alpha = 0.8f), blurRadius = 6f)
            ),
            color = CrispWhite,
            fontWeight = FontWeight.SemiBold
        )
    }
}

@Composable
private fun EmptyFeedView(
    isFollowingTab: Boolean,
    onSwitchToForYou: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(32.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(
            imageVector = Icons.Filled.VideoLibrary,
            contentDescription = null,
            tint = ElectricCoral,
            modifier = Modifier.size(56.dp)
        )
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = if (isFollowingTab) "No creators followed yet" else "Your feed is quiet",
            style = MaterialTheme.typography.headlineMedium,
            color = CrispWhite
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = if (isFollowingTab) {
                "Follow creators from the For You feed to see their latest shorts here."
            } else {
                "Tap Upload below to share your first vertical video."
            },
            style = MaterialTheme.typography.bodyLarge,
            color = MutedZinc
        )
        if (isFollowingTab) {
            Spacer(modifier = Modifier.height(20.dp))
            Button(
                onClick = onSwitchToForYou,
                colors = ButtonDefaults.buttonColors(containerColor = ElectricCoral),
                shape = RoundedCornerShape(24.dp),
                modifier = Modifier.testTag("switch_to_for_you_button")
            ) {
                Text("Explore For You")
            }
        }
    }
}
