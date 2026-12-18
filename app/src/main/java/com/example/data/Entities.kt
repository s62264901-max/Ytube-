package com.example.data

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "users",
    indices = [
        Index(value = ["email"], unique = true),
        Index(value = ["handle"], unique = true)
    ]
)
data class UserEntity(
    @PrimaryKey val id: String,
    val displayName: String,
    val handle: String,
    val email: String,
    val passwordHash: String,
    val passwordSalt: String,
    val bio: String = "",
    val avatarColorHex: Long = 0xFFFF2E54,
    val isVerified: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "videos",
    indices = [Index(value = ["creatorId"]), Index(value = ["category"])]
)
data class VideoEntity(
    @PrimaryKey val id: String,
    val creatorId: String,
    val title: String,
    val caption: String,
    val hashtags: String,
    val category: String,
    val audioTitle: String,
    val videoPath: String? = null,
    val thumbnailPath: String? = null,
    val posterKey: String? = null,
    val accentColorHex: Long = 0xFFFF2E54,
    val durationMs: Long = 18000L,
    val baseLikeCount: Int = 0,
    val viewCount: Int = 0,
    val shareCount: Int = 0,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "comments",
    foreignKeys = [
        ForeignKey(
            entity = VideoEntity::class,
            parentColumns = ["id"],
            childColumns = ["videoId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["videoId"]), Index(value = ["userId"])]
)
data class CommentEntity(
    @PrimaryKey val id: String,
    val videoId: String,
    val userId: String,
    val authorName: String,
    val authorHandle: String,
    val authorColorHex: Long,
    val text: String,
    val likeCount: Int = 0,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "video_likes",
    primaryKeys = ["videoId", "userId"],
    foreignKeys = [
        ForeignKey(
            entity = VideoEntity::class,
            parentColumns = ["id"],
            childColumns = ["videoId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["userId"])]
)
data class VideoLikeEntity(
    val videoId: String,
    val userId: String,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "saved_videos",
    primaryKeys = ["videoId", "userId"],
    foreignKeys = [
        ForeignKey(
            entity = VideoEntity::class,
            parentColumns = ["id"],
            childColumns = ["videoId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["userId"])]
)
data class SavedVideoEntity(
    val videoId: String,
    val userId: String,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "follows",
    primaryKeys = ["followerId", "creatorId"],
    indices = [Index(value = ["creatorId"])]
)
data class FollowEntity(
    val followerId: String,
    val creatorId: String,
    val createdAt: Long = System.currentTimeMillis()
)
