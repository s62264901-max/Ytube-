package com.example.ui.model

import androidx.annotation.DrawableRes
import com.example.R
import com.example.data.UserEntity
import com.example.data.VideoEntity
import kotlin.math.abs

enum class AppTab {
    HOME,
    SEARCH,
    UPLOAD,
    PROFILE
}

enum class FeedFilter {
    FOR_YOU,
    FOLLOWING
}

data class ShortVideoUi(
    val entity: VideoEntity,
    val creator: UserEntity?,
    val likeCount: Int,
    val commentCount: Int,
    val isLiked: Boolean,
    val isSaved: Boolean,
    val isFollowingCreator: Boolean,
    val isOwnedByCurrentUser: Boolean
) {
    val id: String get() = entity.id
    val creatorName: String get() = creator?.displayName ?: "Creator"
    val creatorHandle: String get() = creator?.handle ?: "creator"
    val creatorVerified: Boolean get() = creator?.isVerified ?: false
    val creatorColorHex: Long get() = creator?.avatarColorHex ?: entity.accentColorHex
}

data class UserProfileStats(
    val postCount: Int = 0,
    val followerCount: Int = 0,
    val followingCount: Int = 0,
    val totalLikesReceived: Int = 0
)

val SHORTS_CATEGORIES = listOf(
    "All",
    "Cinema",
    "Travel",
    "Food",
    "Music",
    "Tech",
    "Fitness",
    "Daily"
)

val TRENDING_HASHTAGS = listOf(
    "#cinema",
    "#nightwalk",
    "#streetfood",
    "#mountains",
    "#beats",
    "#editing",
    "#shorts",
    "#vibes"
)

@DrawableRes
fun posterDrawableForKey(key: String?): Int {
    return when (key) {
        "neon_street" -> R.drawable.img_short_neon_street_1797624318836
        "culinary_flame" -> R.drawable.img_short_culinary_flame_1797624320420
        "mountain_dawn" -> R.drawable.img_short_mountain_dawn_1797624317596
        "studio_beat" -> R.drawable.img_short_studio_beat_1797624319544
        else -> R.drawable.img_short_neon_street_1797624318836
    }
}

fun formatCompactCount(count: Int): String {
    val safe = count.coerceAtLeast(0)
    return when {
        safe >= 1_000_000 -> String.format("%.1fM", safe / 1_000_000f).replace(".0M", "M")
        safe >= 1_000 -> String.format("%.1fK", safe / 1_000f).replace(".0K", "K")
        else -> safe.toString()
    }
}

fun formatDuration(durationMs: Long): String {
    val totalSeconds = (durationMs / 1000L).coerceAtLeast(0L)
    val mins = totalSeconds / 60L
    val secs = totalSeconds % 60L
    return "%d:%02d".format(mins, secs)
}

fun formatRelativeTime(timestampMs: Long): String {
    val diff = abs(System.currentTimeMillis() - timestampMs)
    val minutes = diff / 60_000L
    val hours = minutes / 60L
    val days = hours / 24L
    return when {
        minutes < 1 -> "just now"
        minutes < 60 -> "${minutes}m ago"
        hours < 24 -> "${hours}h ago"
        days < 7 -> "${days}d ago"
        else -> "${days / 7}w ago"
    }
}

fun initialsOf(name: String): String {
    val parts = name.trim().split(Regex("\\s+")).filter { it.isNotEmpty() }
    return when {
        parts.isEmpty() -> "KS"
        parts.size == 1 -> parts[0].take(2).uppercase()
        else -> "${parts[0].first()}${parts[1].first()}".uppercase()
    }
}
