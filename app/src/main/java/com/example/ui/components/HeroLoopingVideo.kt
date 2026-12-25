package com.example.ui.components

import android.graphics.Matrix
import android.graphics.SurfaceTexture
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.view.Surface
import android.view.TextureView
import androidx.annotation.RawRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner

/**
 * Optimized muted, looping, center-cropped background video using TextureView + MediaPlayer.
 * - Uses opaque rendering once ready to eliminate expensive per-frame alpha blending lag.
 * - Caches dimensions so the center-crop matrix is only recomputed when sizes actually change.
 * - Releases MediaPlayer immediately when disabled, paused, or disposed.
 */
@Composable
fun HeroLoopingVideo(
    @RawRes videoResId: Int,
    posterResId: Int,
    enabled: Boolean = true,
    modifier: Modifier = Modifier
) {
    if (!enabled) {
        Image(
            painter = painterResource(id = posterResId),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = modifier
        )
        return
    }

    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    var isVideoRendering by remember { mutableStateOf(false) }
    var isPrepared by remember { mutableStateOf(false) }
    var videoWidth by remember { mutableIntStateOf(0) }
    var videoHeight by remember { mutableIntStateOf(0) }
    var mediaPlayerRef by remember { mutableStateOf<MediaPlayer?>(null) }
    var surfaceRef by remember { mutableStateOf<Surface?>(null) }
    var textureViewRef by remember { mutableStateOf<TextureView?>(null) }

    // Cache last applied transform geometry to avoid redundant Matrix work every frame
    val lastTransformKey = remember { IntArray(4) }

    fun applyTransformIfNeeded(view: TextureView, vw: Int, vh: Int) {
        val w = view.width
        val h = view.height
        if (w <= 0 || h <= 0 || vw <= 0 || vh <= 0) return
        if (lastTransformKey[0] == w && lastTransformKey[1] == h &&
            lastTransformKey[2] == vw && lastTransformKey[3] == vh
        ) {
            return
        }
        lastTransformKey[0] = w
        lastTransformKey[1] = h
        lastTransformKey[2] = vw
        lastTransformKey[3] = vh

        val videoAspect = vw.toFloat() / vh.toFloat()
        val viewAspect = w.toFloat() / h.toFloat()
        val scaleX: Float
        val scaleY: Float
        if (videoAspect > viewAspect) {
            scaleX = videoAspect / viewAspect
            scaleY = 1f
        } else {
            scaleX = 1f
            scaleY = viewAspect / videoAspect
        }
        val matrix = Matrix()
        matrix.setScale(scaleX, scaleY, w / 2f, h / 2f)
        view.setTransform(matrix)
    }

    fun releasePlayer() {
        val mp = mediaPlayerRef
        mediaPlayerRef = null
        isPrepared = false
        isVideoRendering = false
        lastTransformKey.fill(0)
        if (mp != null) {
            runCatching { if (mp.isPlaying) mp.stop() }
            runCatching { mp.reset() }
            runCatching { mp.release() }
        }
        val surface = surfaceRef
        surfaceRef = null
        runCatching { surface?.release() }
    }

    fun startVideoOnSurface(textureView: TextureView, surfaceTexture: SurfaceTexture) {
        releasePlayer()
        val surface = Surface(surfaceTexture)
        surfaceRef = surface
        runCatching {
            val mp = MediaPlayer()
            mediaPlayerRef = mp
            mp.setAudioAttributes(
                AudioAttributes.Builder()
                    .setContentType(AudioAttributes.CONTENT_TYPE_MOVIE)
                    .setUsage(AudioAttributes.USAGE_MEDIA)
                    .build()
            )
            context.resources.openRawResourceFd(videoResId).use { afd ->
                mp.setDataSource(afd.fileDescriptor, afd.startOffset, afd.length)
            }
            mp.setSurface(surface)
            mp.isLooping = true
            mp.setVolume(0f, 0f)
            mp.setOnVideoSizeChangedListener { callbackMp, vw, vh ->
                if (mediaPlayerRef !== callbackMp) return@setOnVideoSizeChangedListener
                videoWidth = vw
                videoHeight = vh
                applyTransformIfNeeded(textureView, vw, vh)
            }
            mp.setOnInfoListener { callbackMp, what, _ ->
                if (mediaPlayerRef === callbackMp && what == MediaPlayer.MEDIA_INFO_VIDEO_RENDERING_START) {
                    isVideoRendering = true
                }
                false
            }
            mp.setOnPreparedListener { preparedMp ->
                if (mediaPlayerRef !== preparedMp) return@setOnPreparedListener
                isPrepared = true
                preparedMp.isLooping = true
                preparedMp.setVolume(0f, 0f)
                videoWidth = preparedMp.videoWidth
                videoHeight = preparedMp.videoHeight
                applyTransformIfNeeded(textureView, preparedMp.videoWidth, preparedMp.videoHeight)
                if (lifecycleOwner.lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED)) {
                    runCatching { preparedMp.start() }
                }
            }
            mp.setOnErrorListener { errorMp, _, _ ->
                if (mediaPlayerRef === errorMp) {
                    releasePlayer()
                }
                true
            }
            mp.prepareAsync()
        }.onFailure {
            releasePlayer()
        }
    }

    LaunchedEffect(isVideoRendering) {
        textureViewRef?.isOpaque = isVideoRendering
    }

    DisposableEffect(lifecycleOwner, videoResId) {
        val observer = LifecycleEventObserver { _, event ->
            val mp = mediaPlayerRef
            when (event) {
                Lifecycle.Event.ON_RESUME -> {
                    if (mp != null) {
                        if (isPrepared) {
                            runCatching {
                                mp.setVolume(0f, 0f)
                                if (!mp.isPlaying) mp.start()
                            }
                        }
                    } else {
                        val tv = textureViewRef
                        val st = tv?.surfaceTexture
                        if (tv != null && tv.isAvailable && st != null) {
                            startVideoOnSurface(tv, st)
                        }
                    }
                }
                Lifecycle.Event.ON_PAUSE, Lifecycle.Event.ON_STOP -> {
                    if (mp != null && isPrepared) {
                        runCatching {
                            if (mp.isPlaying) mp.pause()
                        }
                    }
                }
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            releasePlayer()
            textureViewRef = null
        }
    }

    Box(modifier = modifier) {
        if (!isVideoRendering) {
            Image(
                painter = painterResource(id = posterResId),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        }

        AndroidView(
            factory = { ctx ->
                TextureView(ctx).apply {
                    isOpaque = false
                    textureViewRef = this
                    surfaceTextureListener = object : TextureView.SurfaceTextureListener {
                        override fun onSurfaceTextureAvailable(
                            surface: SurfaceTexture,
                            width: Int,
                            height: Int
                        ) {
                            startVideoOnSurface(this@apply, surface)
                        }

                        override fun onSurfaceTextureSizeChanged(
                            surface: SurfaceTexture,
                            width: Int,
                            height: Int
                        ) {
                            applyTransformIfNeeded(this@apply, videoWidth, videoHeight)
                        }

                        override fun onSurfaceTextureDestroyed(surface: SurfaceTexture): Boolean {
                            releasePlayer()
                            return true
                        }

                        override fun onSurfaceTextureUpdated(surface: SurfaceTexture) {
                            if (!isVideoRendering && isPrepared) {
                                isVideoRendering = true
                            }
                        }
                    }
                }
            },
            update = { view ->
                textureViewRef = view
                if (videoWidth > 0 && videoHeight > 0) {
                    applyTransformIfNeeded(view, videoWidth, videoHeight)
                }
            },
            modifier = Modifier.fillMaxSize()
        )
    }
}
