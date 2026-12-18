package com.example.data

import android.content.Context
import android.graphics.Bitmap
import android.media.MediaMetadataRetriever
import android.net.Uri
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.util.UUID

sealed interface AuthResult {
    data class Success(val user: UserEntity) : AuthResult
    data class Error(val message: String) : AuthResult
}

data class LocalVideoMeta(
    val localVideoPath: String,
    val localThumbnailPath: String?,
    val durationMs: Long
)

class ShortsRepository(
    private val context: Context,
    private val dao: ShortsDao,
    private val sessionManager: SessionManager
) {
    val currentUserIdFlow: Flow<String?> = sessionManager.currentUserIdFlow
    val isMutedFlow: Flow<Boolean> = sessionManager.isMutedFlow
    val allUsersFlow: Flow<List<UserEntity>> = dao.observeAllUsers()
    val allVideosFlow: Flow<List<VideoEntity>> = dao.observeAllVideos()
    val allCommentsFlow: Flow<List<CommentEntity>> = dao.observeAllComments()
    val allLikesFlow: Flow<List<VideoLikeEntity>> = dao.observeAllLikes()
    val allSavedFlow: Flow<List<SavedVideoEntity>> = dao.observeAllSaved()
    val allFollowsFlow: Flow<List<FollowEntity>> = dao.observeAllFollows()

    fun observeCommentsForVideo(videoId: String): Flow<List<CommentEntity>> =
        dao.observeCommentsForVideo(videoId)

    suspend fun ensureSeedData() = withContext(Dispatchers.IO) {
        if (dao.countVideos() > 0) return@withContext

        val now = System.currentTimeMillis()
        val dummySalt = PasswordHasher.generateSalt()
        val dummyHash = PasswordHasher.hashPassword(UUID.randomUUID().toString(), dummySalt)

        val creators = listOf(
            UserEntity(
                id = "creator_karthik",
                displayName = "Karthik M",
                handle = "karthik",
                email = "karthik@shorts.local",
                passwordHash = dummyHash,
                passwordSalt = dummySalt,
                bio = "Cinematic edits, night city walks & tech experiments.",
                avatarColorHex = 0xFFFF2E54,
                isVerified = true,
                createdAt = now - 86400_000L * 20
            ),
            UserEntity(
                id = "creator_ananya",
                displayName = "Ananya Kitchen",
                handle = "ananyacooks",
                email = "ananya@shorts.local",
                passwordHash = dummyHash,
                passwordSalt = dummySalt,
                bio = "Street-style flames in 30 seconds. Wok hei daily.",
                avatarColorHex = 0xFFFF8F3F,
                isVerified = true,
                createdAt = now - 86400_000L * 18
            ),
            UserEntity(
                id = "creator_rohan",
                displayName = "Rohan Aerial",
                handle = "rohanflies",
                email = "rohan@shorts.local",
                passwordHash = dummyHash,
                passwordSalt = dummySalt,
                bio = "Chasing golden hour above the clouds with FPV drones.",
                avatarColorHex = 0xFF22D3EE,
                isVerified = true,
                createdAt = now - 86400_000L * 14
            ),
            UserEntity(
                id = "creator_maya",
                displayName = "Maya Beats",
                handle = "mayasynths",
                email = "maya@shorts.local",
                passwordHash = dummyHash,
                passwordSalt = dummySalt,
                bio = "Late-night synth flips, lo-fi grooves & sound design.",
                avatarColorHex = 0xFFA855F7,
                isVerified = false,
                createdAt = now - 86400_000L * 10
            )
        )
        dao.insertUsersIgnore(creators)

        val starterVideos = listOf(
            VideoEntity(
                id = "vid_neon_tokyo",
                creatorId = "creator_karthik",
                title = "Midnight Rain in Shinjuku",
                caption = "Wet asphalt reflections turn every streetlamp into pure cinema. Shot handheld on 35mm at 1AM.",
                hashtags = "#cinema #nightwalk #neon #travel #reels",
                category = "Cinema",
                audioTitle = "Original Sound - Karthik M (Rain Ambience)",
                posterKey = "neon_street",
                accentColorHex = 0xFFFF2E54,
                durationMs = 24000L,
                baseLikeCount = 12840,
                viewCount = 184200,
                shareCount = 1940,
                createdAt = now - 3600_000L * 3
            ),
            VideoEntity(
                id = "vid_wok_flame",
                creatorId = "creator_ananya",
                title = "2-Minute Smoky Chili Noodles",
                caption = "High flame, toasted garlic oil, crisp bok choy. Wait for the toss at the end!",
                hashtags = "#food #wok #streetfood #cooking #shorts",
                category = "Food",
                audioTitle = "Sizzle & Fire - Ananya Kitchen Mix",
                posterKey = "culinary_flame",
                accentColorHex = 0xFFFF8F3F,
                durationMs = 19000L,
                baseLikeCount = 9420,
                viewCount = 142800,
                shareCount = 2610,
                createdAt = now - 3600_000L * 9
            ),
            VideoEntity(
                id = "vid_alpine_dawn",
                creatorId = "creator_rohan",
                title = "Above the Clouds at 5:42 AM",
                caption = "Hiked three hours in freezing wind just for four minutes of coral light over the ridge.",
                hashtags = "#travel #mountains #drone #sunrise #nature",
                category = "Travel",
                audioTitle = "Horizon Drift - Rohan Aerial",
                posterKey = "mountain_dawn",
                accentColorHex = 0xFF22D3EE,
                durationMs = 27000L,
                baseLikeCount = 21300,
                viewCount = 319500,
                shareCount = 4120,
                createdAt = now - 3600_000L * 18
            ),
            VideoEntity(
                id = "vid_midnight_synth",
                creatorId = "creator_maya",
                title = "Flipping a Rain Sample into Trap",
                caption = "Layered an analog bassline over glowing MIDI pads. Headphones strongly recommended.",
                hashtags = "#music #beats #producer #synth #studio",
                category = "Music",
                audioTitle = "Neon Pulse (WIP) - Maya Beats",
                posterKey = "studio_beat",
                accentColorHex = 0xFFA855F7,
                durationMs = 21000L,
                baseLikeCount = 7630,
                viewCount = 98400,
                shareCount = 1180,
                createdAt = now - 3600_000L * 26
            ),
            VideoEntity(
                id = "vid_color_grade",
                creatorId = "creator_karthik",
                title = "How I Grade Rainy Night Footage",
                caption = "Push cyan into the shadows, pull coral highlights up +8, keep blacks rich and crisp.",
                hashtags = "#tech #editing #cinema #colorgrading #tutorial",
                category = "Tech",
                audioTitle = "Midnight Groove - Karthik Studio",
                posterKey = "neon_street",
                accentColorHex = 0xFF22D3EE,
                durationMs = 31000L,
                baseLikeCount = 6190,
                viewCount = 82100,
                shareCount = 950,
                createdAt = now - 3600_000L * 40
            ),
            VideoEntity(
                id = "vid_dawn_mix",
                creatorId = "creator_maya",
                title = "Golden Hour Synth Session",
                caption = "Writing chill chords for a mountain timelapse edit. Drop a fire emoji if I should release this.",
                hashtags = "#music #lofi #fitness #vibes #shorts",
                category = "Music",
                audioTitle = "Cloudline Arp - Maya Beats",
                posterKey = "studio_beat",
                accentColorHex = 0xFFFF2E54,
                durationMs = 16000L,
                baseLikeCount = 5480,
                viewCount = 67300,
                shareCount = 620,
                createdAt = now - 3600_000L * 52
            )
        )
        dao.insertVideosIgnore(starterVideos)

        val starterComments = listOf(
            CommentEntity(
                id = "cmt_1",
                videoId = "vid_neon_tokyo",
                userId = "creator_rohan",
                authorName = "Rohan Aerial",
                authorHandle = "rohanflies",
                authorColorHex = 0xFF22D3EE,
                text = "Those wet asphalt reflections are unreal. What shutter speed did you shoot this at?",
                likeCount = 142,
                createdAt = now - 3600_000L * 2
            ),
            CommentEntity(
                id = "cmt_2",
                videoId = "vid_neon_tokyo",
                userId = "creator_maya",
                authorName = "Maya Beats",
                authorHandle = "mayasynths",
                authorColorHex = 0xFFA855F7,
                text = "Need to score a beat specifically for this clip!",
                likeCount = 87,
                createdAt = now - 3600_000L * 1
            ),
            CommentEntity(
                id = "cmt_3",
                videoId = "vid_wok_flame",
                userId = "creator_karthik",
                authorName = "Karthik M",
                authorHandle = "karthik",
                authorColorHex = 0xFFFF2E54,
                text = "The flame height on that toss is pure mastery. Making this tonight!",
                likeCount = 64,
                createdAt = now - 3600_000L * 5
            ),
            CommentEntity(
                id = "cmt_4",
                videoId = "vid_alpine_dawn",
                userId = "creator_ananya",
                authorName = "Ananya Kitchen",
                authorHandle = "ananyacooks",
                authorColorHex = 0xFFFF8F3F,
                text = "Looks like a movie poster straight out of the clouds.",
                likeCount = 219,
                createdAt = now - 3600_000L * 10
            ),
            CommentEntity(
                id = "cmt_5",
                videoId = "vid_midnight_synth",
                userId = "creator_karthik",
                authorName = "Karthik M",
                authorHandle = "karthik",
                authorColorHex = 0xFFFF2E54,
                text = "Drop the full track ASAP, this groove hits hard on headphones.",
                likeCount = 51,
                createdAt = now - 3600_000L * 14
            )
        )
        dao.insertCommentsIgnore(starterComments)
    }

    suspend fun signUp(
        displayName: String,
        rawHandle: String,
        email: String,
        password: String,
        bio: String
    ): AuthResult = withContext(Dispatchers.IO) {
        val cleanName = displayName.trim()
        val cleanHandle = rawHandle.trim().removePrefix("@").lowercase().replace(" ", "")
        val cleanEmail = email.trim().lowercase()

        if (cleanName.length < 2) {
            return@withContext AuthResult.Error("Enter a display name with at least 2 characters.")
        }
        if (cleanHandle.length < 3 || !cleanHandle.matches(Regex("^[a-z0-9_\\.]+$"))) {
            return@withContext AuthResult.Error("Handle must be 3+ letters, numbers, dots, or underscores.")
        }
        if (!cleanEmail.contains("@") || !cleanEmail.contains(".")) {
            return@withContext AuthResult.Error("Enter a valid email address.")
        }
        if (password.length < 6) {
            return@withContext AuthResult.Error("Password must be at least 6 characters.")
        }
        if (dao.getUserByEmail(cleanEmail) != null) {
            return@withContext AuthResult.Error("An account with this email already exists.")
        }
        if (dao.getUserByHandle(cleanHandle) != null) {
            return@withContext AuthResult.Error("@$cleanHandle is already taken.")
        }

        val palette = listOf(0xFFFF2E54, 0xFFFF8F3F, 0xFF22D3EE, 0xFFA855F7, 0xFF22C55E)
        val salt = PasswordHasher.generateSalt()
        val hash = PasswordHasher.hashPassword(password, salt)
        val user = UserEntity(
            id = "user_${UUID.randomUUID()}",
            displayName = cleanName,
            handle = cleanHandle,
            email = cleanEmail,
            passwordHash = hash,
            passwordSalt = salt,
            bio = bio.trim().ifEmpty { "Sharing moments on Ytube." },
            avatarColorHex = palette.random(),
            isVerified = false,
            createdAt = System.currentTimeMillis()
        )
        dao.insertUser(user)
        sessionManager.setCurrentUserId(user.id)
        AuthResult.Success(user)
    }

    suspend fun signIn(email: String, password: String): AuthResult = withContext(Dispatchers.IO) {
        val cleanEmail = email.trim().lowercase()
        if (cleanEmail.isBlank() || password.isBlank()) {
            return@withContext AuthResult.Error("Enter both email and password.")
        }
        val user = dao.getUserByEmail(cleanEmail)
            ?: return@withContext AuthResult.Error("No local account found for that email.")
        if (!PasswordHasher.verifyPassword(password, user.passwordSalt, user.passwordHash)) {
            return@withContext AuthResult.Error("Incorrect password. Please try again.")
        }
        sessionManager.setCurrentUserId(user.id)
        AuthResult.Success(user)
    }

    suspend fun signOut() {
        sessionManager.setCurrentUserId(null)
    }

    suspend fun updateProfile(
        userId: String,
        displayName: String,
        bio: String
    ): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            val user = dao.getUserById(userId) ?: error("Account not found")
            val updated = user.copy(
                displayName = displayName.trim().ifEmpty { user.displayName },
                bio = bio.trim()
            )
            dao.updateUser(updated)
        }
    }

    suspend fun setMuted(muted: Boolean) {
        sessionManager.setMuted(muted)
    }

    suspend fun toggleLike(videoId: String, actorId: String) = withContext(Dispatchers.IO) {
        if (dao.isVideoLiked(videoId, actorId)) {
            dao.deleteLike(videoId, actorId)
        } else {
            dao.insertLike(VideoLikeEntity(videoId = videoId, userId = actorId))
        }
    }

    suspend fun toggleSave(videoId: String, actorId: String) = withContext(Dispatchers.IO) {
        if (dao.isVideoSaved(videoId, actorId)) {
            dao.deleteSaved(videoId, actorId)
        } else {
            dao.insertSaved(SavedVideoEntity(videoId = videoId, userId = actorId))
        }
    }

    suspend fun toggleFollow(followerId: String, creatorId: String) = withContext(Dispatchers.IO) {
        if (followerId == creatorId) return@withContext
        if (dao.isFollowing(followerId, creatorId)) {
            dao.deleteFollow(followerId, creatorId)
        } else {
            dao.insertFollow(FollowEntity(followerId = followerId, creatorId = creatorId))
        }
    }

    suspend fun addComment(
        videoId: String,
        user: UserEntity,
        text: String
    ): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            val clean = text.trim()
            require(clean.isNotEmpty()) { "Comment cannot be empty" }
            dao.insertComment(
                CommentEntity(
                    id = "cmt_${UUID.randomUUID()}",
                    videoId = videoId,
                    userId = user.id,
                    authorName = user.displayName,
                    authorHandle = user.handle,
                    authorColorHex = user.avatarColorHex,
                    text = clean,
                    likeCount = 0,
                    createdAt = System.currentTimeMillis()
                )
            )
        }
    }

    suspend fun deleteComment(commentId: String, userId: String) = withContext(Dispatchers.IO) {
        dao.deleteCommentByOwner(commentId, userId)
    }

    suspend fun recordShare(videoId: String) = withContext(Dispatchers.IO) {
        dao.incrementShareCount(videoId)
    }

    suspend fun recordView(videoId: String) = withContext(Dispatchers.IO) {
        dao.incrementViewCount(videoId)
    }

    suspend fun importGalleryVideo(uri: Uri): Result<LocalVideoMeta> = withContext(Dispatchers.IO) {
        runCatching {
            val uploadsDir = File(context.filesDir, "uploads").apply { mkdirs() }
            val thumbsDir = File(context.filesDir, "thumbs").apply { mkdirs() }
            val id = UUID.randomUUID().toString()
            val destFile = File(uploadsDir, "short_$id.mp4")

            val input = context.contentResolver.openInputStream(uri)
                ?: error("Unable to open selected video")
            input.use { src ->
                FileOutputStream(destFile).use { dst ->
                    src.copyTo(dst)
                }
            }

            var durationMs = 15000L
            var thumbPath: String? = null
            val retriever = MediaMetadataRetriever()
            try {
                retriever.setDataSource(destFile.absolutePath)
                durationMs = retriever
                    .extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION)
                    ?.toLongOrNull()
                    ?.coerceAtLeast(1000L) ?: 15000L

                val bitmap = retriever.getFrameAtTime(
                    500_000L,
                    MediaMetadataRetriever.OPTION_CLOSEST_SYNC
                )
                if (bitmap != null) {
                    val thumbFile = File(thumbsDir, "thumb_$id.jpg")
                    FileOutputStream(thumbFile).use { out ->
                        bitmap.compress(Bitmap.CompressFormat.JPEG, 85, out)
                    }
                    bitmap.recycle()
                    thumbPath = thumbFile.absolutePath
                }
            } catch (_: Exception) {
                // Keep default metadata if a codec lacks frame extraction
            } finally {
                runCatching { retriever.release() }
            }

            LocalVideoMeta(
                localVideoPath = destFile.absolutePath,
                localThumbnailPath = thumbPath,
                durationMs = durationMs
            )
        }
    }

    suspend fun publishShort(
        creator: UserEntity,
        meta: LocalVideoMeta,
        title: String,
        caption: String,
        hashtags: String,
        category: String,
        audioTitle: String
    ): Result<VideoEntity> = withContext(Dispatchers.IO) {
        runCatching {
            val cleanTitle = title.trim()
            require(cleanTitle.isNotEmpty()) { "Add a title for your Short." }
            val formattedTags = hashtags.trim().split(Regex("\\s+"))
                .filter { it.isNotBlank() }
                .joinToString(" ") { if (it.startsWith("#")) it else "#$it" }
            val video = VideoEntity(
                id = "vid_${UUID.randomUUID()}",
                creatorId = creator.id,
                title = cleanTitle,
                caption = caption.trim(),
                hashtags = formattedTags.ifEmpty { "#shorts" },
                category = category,
                audioTitle = audioTitle.trim().ifEmpty { "Original Sound - ${creator.displayName}" },
                videoPath = meta.localVideoPath,
                thumbnailPath = meta.localThumbnailPath,
                posterKey = null,
                accentColorHex = creator.avatarColorHex,
                durationMs = meta.durationMs,
                baseLikeCount = 0,
                viewCount = 1,
                shareCount = 0,
                createdAt = System.currentTimeMillis()
            )
            dao.insertVideo(video)
            video
        }
    }

    suspend fun deleteVideo(video: VideoEntity, ownerId: String) = withContext(Dispatchers.IO) {
        if (video.creatorId != ownerId) return@withContext
        dao.deleteVideoByOwner(video.id, ownerId)
        video.videoPath?.let { path -> runCatching { File(path).delete() } }
        video.thumbnailPath?.let { path -> runCatching { File(path).delete() } }
    }
}
