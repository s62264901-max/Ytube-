package com.example.ui.components

import android.media.MediaPlayer
import android.net.Uri
import android.widget.VideoView
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.ui.model.ShortVideoUi
import com.example.ui.model.posterDrawableForKey
import com.example.ui.theme.AbyssBlack
import com.example.ui.theme.CrispWhite
import com.example.ui.theme.ElectricCoral
import com.example.ui.theme.GlassPillDark
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.io.File
import kotlin.math.roundToInt

@Composable
fun ShortVideoPlayerSurface(
    video: ShortVideoUi,
    isActive: Boolean,
    isMuted: Boolean,
    onDoubleTapLike: () -> Unit,
    modifier: Modifier = Modifier
) {
    var isPaused by remember(video.id) { mutableStateOf(false) }
    var showCenterIcon by remember(video.id) { mutableStateOf(false) }
    var heartBurstOffset by remember { mutableStateOf<Offset?>(null) }
    val heartScale = remember { Animatable(0f) }
    val heartAlpha = remember { Animatable(0f) }
    val scope = rememberCoroutineScope()

    var playbackProgress by remember(video.id) { mutableFloatStateOf(0f) }
    var videoViewRef by remember { mutableStateOf<VideoView?>(null) }
    var mediaPlayerRef by remember { mutableStateOf<MediaPlayer?>(null) }

    val hasLocalVideo = remember(video.entity.videoPath) {
        val path = video.entity.videoPath
        !path.isNullOrBlank() && File(path).exists()
    }

    // Apply mute state dynamically to MediaPlayer
    LaunchedEffect(isMuted, mediaPlayerRef) {
        runCatching {
            val vol = if (isMuted) 0f else 1f
            mediaPlayerRef?.setVolume(vol, vol)
        }
    }

    // Pause/resume when pager switches pages
    LaunchedEffect(isActive, isPaused) {
        val view = videoViewRef
        if (hasLocalVideo && view != null) {
            runCatching {
                if (isActive && !isPaused) {
                    view.start()
                } else {
                    view.pause()
                }
            }
        }
    }

    // Smooth progress bar update
    LaunchedEffect(isActive, isPaused, video.id, hasLocalVideo) {
        if (!isActive) {
            playbackProgress = 0f
            return@LaunchedEffect
        }
        val stepMs = 80L
        val total = video.entity.durationMs.coerceAtLeast(5000L).toFloat()
        while (true) {
            if (!isPaused) {
                if (hasLocalVideo) {
                    val view = videoViewRef
                    if (view != null && view.duration > 0) {
                        playbackProgress = (view.currentPosition.toFloat() / view.duration.toFloat())
                            .coerceIn(0f, 1f)
                    }
                } else {
                    playbackProgress = (playbackProgress + (stepMs / total)).let {
                        if (it >= 1f) 0f else it
                    }
                }
            }
            delay(stepMs)
        }
    }

    // Auto-hide center pause/play badge when playing
    LaunchedEffect(showCenterIcon, isPaused) {
        if (showCenterIcon && !isPaused) {
            delay(650L)
            showCenterIcon = false
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(AbyssBlack)
            .pointerInput(video.id) {
                detectTapGestures(
                    onTap = {
                        isPaused = !isPaused
                        showCenterIcon = true
                    },
                    onDoubleTap = { offset ->
                        onDoubleTapLike()
                        heartBurstOffset = offset
                        scope.launch {
                            heartScale.snapTo(0.2f)
                            heartAlpha.snapTo(1f)
                            launch {
                                heartScale.animateTo(
                                    targetValue = 1.45f,
                                    animationSpec = spring(dampingRatio = 0.5f, stiffness = 420f)
                                )
                            }
                            delay(240L)
                            heartAlpha.animateTo(0f, tween(340))
                            heartBurstOffset = null
                        }
                    }
                )
            }
    ) {
        if (hasLocalVideo) {
            val localPath = video.entity.videoPath!!
            DisposableEffect(localPath) {
                onDispose {
                    runCatching { videoViewRef?.stopPlayback() }
                    mediaPlayerRef = null
                    videoViewRef = null
                }
            }
            AndroidView(
                factory = { ctx ->
                    VideoView(ctx).apply {
                        setVideoURI(Uri.fromFile(File(localPath)))
                        setOnPreparedListener { mp ->
                            mediaPlayerRef = mp
                            mp.isLooping = true
                            val vol = if (isMuted) 0f else 1f
                            mp.setVolume(vol, vol)
                            if (isActive && !isPaused) start()
                        }
                        videoViewRef = this
                    }
                },
                modifier = Modifier.fillMaxSize()
            )
        } else {
            // Cinematic Ken Burns animated full-bleed short visual
            val infiniteTransition = rememberInfiniteTransition(label = "ken_burns")
            val zoom by infiniteTransition.animateFloat(
                initialValue = 1.02f,
                targetValue = if (isActive && !isPaused) 1.13f else 1.02f,
                animationSpec = infiniteRepeatable(
                    animation = tween(durationMillis = 11000, easing = FastOutSlowInEasing),
                    repeatMode = RepeatMode.Reverse
                ),
                label = "zoom"
            )
            val panX by infiniteTransition.animateFloat(
                initialValue = -14f,
                targetValue = if (isActive && !isPaused) 14f else -14f,
                animationSpec = infiniteRepeatable(
                    animation = tween(durationMillis = 13000, easing = LinearEasing),
                    repeatMode = RepeatMode.Reverse
                ),
                label = "panX"
            )
            val panY by infiniteTransition.animateFloat(
                initialValue = -10f,
                targetValue = if (isActive && !isPaused) 12f else -10f,
                animationSpec = infiniteRepeatable(
                    animation = tween(durationMillis = 9000, easing = FastOutSlowInEasing),
                    repeatMode = RepeatMode.Reverse
                ),
                label = "panY"
            )

            Image(
                painter = painterResource(id = posterDrawableForKey(video.entity.posterKey)),
                contentDescription = video.entity.title,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        scaleX = zoom
                        scaleY = zoom
                        translationX = panX
                        translationY = panY
                    }
            )

            // Subtle atmospheric ambient glow matching the reel accent color
            val accent = Color(video.entity.accentColorHex)
            Canvas(modifier = Modifier.fillMaxSize()) {
                drawRect(
                    brush = Brush.radialGradient(
                        colors = listOf(accent.copy(alpha = 0.10f), Color.Transparent),
                        center = Offset(size.width * 0.25f, size.height * 0.28f),
                        radius = size.width * 0.85f
                    )
                )
            }
        }

        // Top and bottom cinema scrims so text & buttons always stay crisp
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(170.dp)
                .align(Alignment.TopCenter)
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color.Black.copy(alpha = 0.65f),
                            Color.Transparent
                        )
                    )
                )
        )
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(320.dp)
                .align(Alignment.BottomCenter)
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color.Transparent,
                            Color.Black.copy(alpha = 0.45f),
                            Color.Black.copy(alpha = 0.90f)
                        )
                    )
                )
        )

        // Center pause/play indicator
        AnimatedVisibility(
            visible = showCenterIcon || isPaused,
            enter = fadeIn(tween(140)) + scaleIn(spring(dampingRatio = 0.65f)),
            exit = fadeOut(tween(180)) + scaleOut(tween(180)),
            modifier = Modifier.align(Alignment.Center)
        ) {
            Box(
                modifier = Modifier
                    .size(72.dp)
                    .clip(CircleShape)
                    .background(GlassPillDark),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (isPaused) Icons.Filled.PlayArrow else Icons.Filled.Pause,
                    contentDescription = if (isPaused) "Paused" else "Playing",
                    tint = CrispWhite,
                    modifier = Modifier.size(38.dp)
                )
            }
        }

        // Double-tap heart burst animation
        heartBurstOffset?.let { offset ->
            Icon(
                imageVector = Icons.Filled.Favorite,
                contentDescription = null,
                tint = ElectricCoral,
                modifier = Modifier
                    .offset {
                        IntOffset(
                            (offset.x - 52.dp.toPx()).roundToInt(),
                            (offset.y - 52.dp.toPx()).roundToInt()
                        )
                    }
                    .size(104.dp)
                    .scale(heartScale.value)
                    .alpha(heartAlpha.value)
            )
        }

        // Bottom thin progress track
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(2.5.dp)
                .align(Alignment.BottomCenter)
                .background(Color.White.copy(alpha = 0.22f))
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(playbackProgress.coerceIn(0f, 1f))
                    .height(2.5.dp)
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(ElectricCoral, CrispWhite)
                        )
                    )
            )
        }
    }
}
