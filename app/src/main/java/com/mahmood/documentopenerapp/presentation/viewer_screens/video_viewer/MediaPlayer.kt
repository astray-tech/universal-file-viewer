package com.mahmood.documentopenerapp.presentation.viewer_screens.video_viewer

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.net.Uri
import android.os.Handler
import android.os.Looper
import android.view.WindowManager
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.net.toUri
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.PlayerView
import coil.compose.AsyncImage
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random
import kotlin.time.DurationUnit
import kotlin.time.toDuration
import androidx.compose.animation.core.*
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import com.mahmood.documentopenerapp.R
import com.mahmood.documentopenerapp.presentation.topbar.CenterAlignedTopBar

/**
 * Main Media Player composable that handles both audio and video playback
 */
@Composable
fun MediaPlayer(
    fileName: String,
    uri: Uri,
    navController: NavHostController,
    onClose: () -> Unit = {}
) {
    val context = LocalContext.current

    // Determine media type based on Uri
    val mediaSource = remember(uri) {
        getMediaSource(context, uri)
    }

    // Create main composable content based on media type
    when (mediaSource) {
        MediaSource.AudioSource -> AudioPlayerScreen(uri, onClose)
        MediaSource.VideoSource -> VideoPlayerScreen(
            uri, navController,
            fileName = fileName
        )
        MediaSource.UnknownSource -> {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Text("Invalid media file")
                LaunchedEffect(Unit) {
                    onClose()
                }
            }
        }
    }
}

/**
 * Video Player Screen composable
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VideoPlayerScreen(
    uri: Uri,
    navController: NavHostController,
    fileName: String,

) {
    val context = LocalContext.current

    // Create and remember ExoPlayer instance
    val player = remember {
        ExoPlayer.Builder(context).build().apply {
            val mediaItem = MediaItem.fromUri(uri)
            setMediaItem(mediaItem)
            repeatMode = Player.REPEAT_MODE_ONE
            prepare()
        }
    }

    // Clean up resources when composable leaves composition
    DisposableEffect(Unit) {
        onDispose {
            player.release()
        }
    }

    // Auto-play video when screen is shown
    LaunchedEffect(Unit) {
        player.play()
    }

    // Keep screen on while playing video
    KeepScreenOn()

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(fileName,
                        fontSize = 24.sp,
                        color = Color.Black,
                        modifier = Modifier.width(150.dp),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis


                    )
                },
                navigationIcon = {
                    IconButton(onClick = {
                        navController.navigateUp()
                    }) {
                        Icon(painter = painterResource(R.drawable.ic_back),
                            contentDescription = "Back",
                            tint = Color.Black,
                        )
                    }
                }
            )

        }
    ) {paddingValues->
        Box(
            modifier = Modifier.fillMaxSize().padding(paddingValues),
            contentAlignment = Alignment.Center
        ) {
            AndroidView(
                modifier = Modifier.fillMaxSize(),
                factory = { ctx ->
                    PlayerView(ctx).apply {
                        useController = true
                        this.player = player
                    }
                },
                onRelease = {
                    it.player?.release()
                }
            )
        }
    }
    // Main video player layout

}

/**
 * Audio Player Screen composable
 */
@Composable
fun AudioPlayerScreen(
    uri: Uri,
    onClose: () -> Unit = {}
) {
    val context = LocalContext.current
    val audioManager = remember { AudioPlayerManager(context) }

    // Player state
    var playing by remember { mutableStateOf(false) }
    var title by remember { mutableStateOf("") }
    var artist by remember { mutableStateOf("") }
    var album by remember { mutableStateOf("") }
    var currentTime by remember { mutableLongStateOf(0L) }
    var duration by remember { mutableLongStateOf(0L) }
    var isDraggingSlider by remember { mutableStateOf(false) }
    var manualSeek by remember { mutableFloatStateOf(0f) }
    var artwork by remember { mutableStateOf<Any?>(null) }

    // Set up audio player
    LaunchedEffect(uri) {
        audioManager.prepare(uri)
        audioManager.setListener(object : AudioPlayerManager.AudioPlayerManagerListener {
            override fun onPlaybackStateChanged(isPlaying: Boolean) {
                playing = isPlaying
            }

            override fun onProgressUpdated(currentPosition: Long, remainingTime: Long) {
                currentTime = currentPosition
            }

            override fun onMetadataChanged(metadata: AudioPlayerManager.AudioMetadata) {
                title = metadata.title ?: ""
                artist = metadata.artist ?: ""
                album = metadata.album ?: ""
                duration = metadata.duration
                artwork = metadata.artwork
            }
        })
    }

    // Clean up resources when composable leaves composition
    DisposableEffect(Unit) {
        onDispose {
            audioManager.release()
        }
    }

    // Keep screen on while playing audio
    KeepScreenOn()

    // Main audio player layout
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.surfaceContainer)
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Album art or rotating disk area
        Box(
            modifier = Modifier
                .weight(1f)
                .padding(52.dp),
            contentAlignment = Alignment.Center
        ) {
            if (artwork != null) {
                AsyncImage(
                    model = artwork,
                    contentDescription = null,
                    modifier = Modifier
                        .fillMaxSize()
                )
            } else {
                RotatingDisk(
                    modifier = Modifier.fillMaxSize(),
                    enabled = playing
                )
            }
        }

        // Title
        Text(
            text = title.ifEmpty {
                uri.lastPathSegment ?: "Unknown"
            },
            color = MaterialTheme.colorScheme.onSurface,
            style = MaterialTheme.typography.titleLarge,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )

        Spacer(modifier = Modifier.height(12.dp))

        // Artist or album information
        Text(
            text = artist.ifEmpty { album.ifEmpty { "Unknown Artist" } },
            color = MaterialTheme.colorScheme.onSurface,
            style = MaterialTheme.typography.titleMedium
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Progress slider
        Slider(
            modifier = Modifier.fillMaxWidth(),
            value = if (isDraggingSlider) manualSeek else currentTime.toFloat(),
            onValueChange = {
                isDraggingSlider = true
                manualSeek = it
            },
            onValueChangeFinished = {
                audioManager.seekTo(manualSeek.toLong())
                currentTime = manualSeek.toLong()
                isDraggingSlider = false
            },
            valueRange = 0f..duration.toFloat().coerceAtLeast(1f)
        )

        // Time display
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp)
        ) {
            Text(
                text = formatDuration(if (isDraggingSlider) manualSeek.toLong() else currentTime),
                color = MaterialTheme.colorScheme.onSurface,
                style = MaterialTheme.typography.bodySmall
            )
            Spacer(modifier = Modifier.weight(1f))
            Text(
                text = formatDuration(duration),
                color = MaterialTheme.colorScheme.onSurface,
                style = MaterialTheme.typography.bodySmall
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Playback controls
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            FloatingActionButton(
                onClick = {
                    audioManager.backward()
                }
            ) {
                Text("-2s")
            }

            Spacer(modifier = Modifier.width(16.dp))

            FloatingActionButton(
                modifier = Modifier.size(FloatingActionButtonDefaults.LargeIconSize + 42.dp),
                shape = FloatingActionButtonDefaults.largeShape,
                onClick = {
                    if (playing) {
                        audioManager.pause()
                    } else {
                        audioManager.play()
                    }
                }
            ) {
                Icon(
                    modifier = Modifier.size(FloatingActionButtonDefaults.LargeIconSize),
                    imageVector = if (!playing) Icons.Rounded.PlayArrow else Icons.Rounded.Pause,
                    contentDescription = if (playing) "Pause" else "Play"
                )
            }

            Spacer(modifier = Modifier.width(16.dp))

            FloatingActionButton(
                onClick = {
                    audioManager.forward()
                }
            ) {
                Text("+2s")
            }
        }
    }
}

/**
 * Keep Screen On composable
 */
@Composable
fun KeepScreenOn() {
    val context = LocalContext.current
    DisposableEffect(Unit) {
        val window = context.findActivity()?.window
        window?.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        onDispose {
            window?.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        }
    }
}

/**
 * Helper function to format duration from milliseconds to readable format
 */
private fun formatDuration(milliseconds: Long): String {
    return buildString {
        milliseconds.toDuration(DurationUnit.MILLISECONDS)
            .toComponents { hours, minutes, seconds, _ ->
                if (hours > 0) {
                    append("%02d:".format(hours))
                }
                append("%02d:".format(minutes))
                append("%02d".format(seconds))
            }
    }
}

/**
 * Helper extension function to find activity from context
 */
private fun Context.findActivity(): Activity? {
    var context = this
    while (context is ContextWrapper) {
        if (context is Activity) {
            return context
        }
        context = context.baseContext
    }
    return null
}

/**
 * Rotating Disk animation for audio player when no album art is available
 */
@Composable
fun RotatingDisk(
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    diskColor: Color = MaterialTheme.colorScheme.surfaceContainerHighest,
    dotColor: Color = MaterialTheme.colorScheme.surfaceContainer
) {
    val rotation = remember { Animatable(0f) }
    val sizeAnimation = remember { Animatable(1f) }
    val dotRadiusFraction = remember { 0.056f }
    val dotMargin = remember { 15f }

    // Rotation animation
    LaunchedEffect(enabled) {
        if (enabled) {
            while (true) {
                rotation.animateTo(
                    targetValue = rotation.value + 1,
                    animationSpec = tween(durationMillis = 50, easing = LinearEasing)
                )
                if (rotation.value >= 360f) {
                    rotation.snapTo(0f)
                }
            }
        }
    }

    // Size pulsing animation
    LaunchedEffect(enabled) {
        if (enabled) {
            while (true) {
                sizeAnimation.animateTo(
                    targetValue = Random.nextInt(95, 105) / 100f,
                    animationSpec = tween(
                        durationMillis = Random.nextInt(50, 250),
                        easing = FastOutSlowInEasing
                    )
                )
            }
        }
    }

    Canvas(
        modifier = modifier.graphicsLayer {
            scaleX = sizeAnimation.value
            scaleY = sizeAnimation.value
        },
        onDraw = {
            val radius = size.minDimension / 2
            val dotRadius = radius * dotRadiusFraction
            val dotAngle = 45f

            drawRotatingDisk(diskColor, radius, rotation.value)
            drawRotatingDot(dotColor, radius, dotRadius, dotAngle, dotMargin, rotation.value)
        }
    )
}

/**
 * Helper function to draw the rotating disk
 */
fun DrawScope.drawRotatingDisk(color: Color, radius: Float, rotationValue: Float) {
    rotate(rotationValue, pivot = center) {
        drawCircle(
            color = color,
            radius = radius,
            center = center
        )
    }
}

/**
 * Helper function to draw the rotating dot on the disk
 */
fun DrawScope.drawRotatingDot(
    color: Color,
    radius: Float,
    dotRadius: Float,
    angle: Float,
    margin: Float,
    rotationValue: Float
) {
    val dotX = center.x + (radius - dotRadius - margin) * cos(Math.toRadians(angle.toDouble())).toFloat()
    val dotY = center.y - (radius - dotRadius - margin) * sin(Math.toRadians(angle.toDouble())).toFloat()

    rotate(rotationValue, pivot = center) {
        drawCircle(
            color = color,
            radius = dotRadius,
            center = Offset(dotX, dotY)
        )
    }
}

/**
 * Sealed class representing different types of media sources
 */
sealed class MediaSource {
    object AudioSource : MediaSource()
    object VideoSource : MediaSource()
    object UnknownSource : MediaSource()
}

/**
 * Helper function to determine media source type based on Uri
 */
fun getMediaSource(context: Context, uri: Uri): MediaSource {
    val contentResolver = context.contentResolver
    val mimeType = contentResolver.getType(uri) ?: return MediaSource.UnknownSource

    return when {
        mimeType.startsWith("audio/") -> MediaSource.AudioSource
        mimeType.startsWith("video/") -> MediaSource.VideoSource
        else -> MediaSource.UnknownSource
    }
}

/**
 * Audio Player Manager class to handle audio playback
 */
class AudioPlayerManager(context: Context) {

    private val exoPlayer: ExoPlayer = ExoPlayer.Builder(context).build()
    private var listener: AudioPlayerManagerListener? = null

    // Handler to update playback progress every second
    private val updateHandler = Handler(Looper.getMainLooper())
    private val updateRunnable = object : Runnable {
        override fun run() {
            val currentPosition = exoPlayer.currentPosition
            val duration = exoPlayer.duration.takeIf { it > 0 } ?: 0L
            val remaining = if (duration > currentPosition) duration - currentPosition else 0L
            listener?.onProgressUpdated(currentPosition, remaining)
            updateHandler.postDelayed(this, 1000)
        }
    }

    /**
     * Set a listener to receive callbacks
     */
    fun setListener(listener: AudioPlayerManagerListener) {
        this.listener = listener
    }

    /**
     * Prepares the player with the given audio URI
     */
    fun prepare(uri: Uri) {
        val mediaItem = MediaItem.fromUri(uri)
        exoPlayer.setMediaItem(mediaItem)
        exoPlayer.repeatMode = Player.REPEAT_MODE_ONE
        exoPlayer.prepare()

        // Listen for playback and metadata events
        exoPlayer.addListener(object : Player.Listener {
            override fun onPlaybackStateChanged(state: Int) {
                // For simplicity, we consider the player "playing" when playWhenReady is true and state is ready
                listener?.onPlaybackStateChanged(exoPlayer.playWhenReady && state == Player.STATE_READY)
            }

            override fun onMediaMetadataChanged(mediaMetadata: MediaMetadata) {
                val title = mediaMetadata.title?.toString()
                val album = mediaMetadata.albumTitle?.toString()
                val artist = mediaMetadata.artist?.toString()
                val artwork = mediaMetadata.artworkData ?: mediaMetadata.artworkUri
                val duration = exoPlayer.duration.takeIf { it > 0 } ?: 0L

                val metadata = AudioMetadata(title, album, artist, artwork, duration)
                listener?.onMetadataChanged(metadata)
            }
        })
    }

    /**
     * Starts playback and begins periodic progress updates
     */
    fun play() {
        exoPlayer.playWhenReady = true
        updateHandler.post(updateRunnable)
    }

    /**
     * Pauses playback and stops progress updates
     */
    fun pause() {
        exoPlayer.playWhenReady = false
        updateHandler.removeCallbacks(updateRunnable)
    }

    /**
     * Stops playback completely
     */
    fun stop() {
        exoPlayer.stop()
        updateHandler.removeCallbacks(updateRunnable)
    }

    /**
     * Fast-forwards playback by 2 seconds
     */
    fun forward() {
        val newPosition = exoPlayer.currentPosition + 2000L
        exoPlayer.seekTo(newPosition)
    }

    /**
     * Rewinds playback by 2 seconds
     */
    fun backward() {
        val newPosition = (exoPlayer.currentPosition - 2000L).coerceAtLeast(0L)
        exoPlayer.seekTo(newPosition)
    }

    /**
     * Seek to a specific position
     */
    fun seekTo(position: Long) {
        val newPosition = position.coerceIn(0, exoPlayer.duration)
        exoPlayer.seekTo(newPosition)
    }

    /**
     * Releases player resources
     */
    fun release() {
        updateHandler.removeCallbacks(updateRunnable)
        exoPlayer.release()
    }

    /**
     * Callback interface for playback state, progress, and metadata updates
     */
    interface AudioPlayerManagerListener {
        /**
         * Called when playback state changes
         */
        fun onPlaybackStateChanged(isPlaying: Boolean)

        /**
         * Called periodically with the current position and remaining time
         */
        fun onProgressUpdated(currentPosition: Long, remainingTime: Long)

        /**
         * Called when metadata for the current media item is available
         */
        fun onMetadataChanged(metadata: AudioMetadata)
    }

    /**
     * Data class to hold basic audio metadata
     */
    data class AudioMetadata(
        val title: String?,
        val album: String?,
        val artist: String?,
        val artwork: Any?,
        val duration: Long
    )
}