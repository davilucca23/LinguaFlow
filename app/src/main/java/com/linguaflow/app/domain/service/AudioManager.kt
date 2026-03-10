package com.linguaflow.app.domain.service

import android.content.Context
import androidx.annotation.OptIn
import androidx.media3.common.MediaItem
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.datasource.cache.CacheDataSource
import androidx.media3.datasource.cache.LeastRecentlyUsedCacheEvictor
import androidx.media3.datasource.cache.SimpleCache
import androidx.media3.datasource.DefaultDataSource
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.exoplayer.source.DefaultMediaSourceFactory
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.io.File
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Audio playback manager using ExoPlayer (Media3).
 * Handles audio playback for exercises with caching support.
 */
@Singleton
class AudioManager @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private var player: ExoPlayer? = null
    private var cache: SimpleCache? = null
    
    private val _playbackState = MutableStateFlow<PlaybackState>(PlaybackState.Idle)
    val playbackState: StateFlow<PlaybackState> = _playbackState.asStateFlow()
    
    private val _currentPosition = MutableStateFlow(0L)
    val currentPosition: StateFlow<Long> = _currentPosition.asStateFlow()
    
    private val _duration = MutableStateFlow(0L)
    val duration: StateFlow<Long> = _duration.asStateFlow()
    
    private val _isPlaying = MutableStateFlow(false)
    val isPlaying: StateFlow<Boolean> = _isPlaying.asStateFlow()
    
    private var onCompletionCallback: (() -> Unit)? = null
    
    /**
     * Initialize the player with optional caching.
     */
    @OptIn(UnstableApi::class)
    fun initialize(enableCaching: Boolean = true) {
        if (player != null) return
        
        // Setup cache for offline audio
        if (enableCaching && cache == null) {
            val cacheDir = File(context.cacheDir, "audio_cache")
            val cacheEvictor = LeastRecentlyUsedCacheEvictor(100 * 1024 * 1024) // 100 MB cache
            cache = SimpleCache(cacheDir, cacheEvictor)
        }
        
        val mediaSourceFactory = if (enableCaching && cache != null) {
            val dataSourceFactory = DefaultDataSource.Factory(context)
            val cacheDataSourceFactory = CacheDataSource.Factory()
                .setCache(cache!!)
                .setUpstreamDataSourceFactory(dataSourceFactory)
                .setFlags(CacheDataSource.FLAG_IGNORE_CACHE_ON_ERROR)
            
            DefaultMediaSourceFactory(cacheDataSourceFactory)
        } else {
            DefaultMediaSourceFactory(context)
        }
        
        player = ExoPlayer.Builder(context)
            .setMediaSourceFactory(mediaSourceFactory)
            .build()
            .also { exoPlayer ->
                exoPlayer.addListener(createPlayerListener())
            }
    }
    
    private fun createPlayerListener() = object : Player.Listener {
        override fun onPlaybackStateChanged(playbackState: Int) {
            when (playbackState) {
                Player.STATE_IDLE -> _playbackState.value = PlaybackState.Idle
                Player.STATE_BUFFERING -> _playbackState.value = PlaybackState.Loading
                Player.STATE_READY -> {
                    _playbackState.value = PlaybackState.Ready
                    _duration.value = player?.duration ?: 0L
                }
                Player.STATE_ENDED -> {
                    _playbackState.value = PlaybackState.Completed
                    onCompletionCallback?.invoke()
                }
            }
        }
        
        override fun onIsPlayingChanged(playing: Boolean) {
            _isPlaying.value = playing
            if (playing) {
                _playbackState.value = PlaybackState.Playing
            }
        }
        
        override fun onPlayerError(error: PlaybackException) {
            _playbackState.value = PlaybackState.Error(error.message ?: "Unknown error")
        }
    }
    
    /**
     * Play audio from URL or local file path.
     */
    fun play(audioSource: String, onCompletion: (() -> Unit)? = null) {
        if (player == null) initialize()
        
        onCompletionCallback = onCompletion
        
        val mediaItem = MediaItem.fromUri(audioSource)
        player?.apply {
            setMediaItem(mediaItem)
            prepare()
            play()
        }
    }
    
    /**
     * Play audio at a specific speed (for learning).
     */
    fun playAtSpeed(audioSource: String, speed: Float, onCompletion: (() -> Unit)? = null) {
        if (player == null) initialize()
        
        onCompletionCallback = onCompletion
        
        player?.setPlaybackSpeed(speed.coerceIn(0.25f, 2.0f))
        
        val mediaItem = MediaItem.fromUri(audioSource)
        player?.apply {
            setMediaItem(mediaItem)
            prepare()
            play()
        }
    }
    
    /**
     * Play audio slowly (0.7x speed) for learning.
     */
    fun playSlowly(audioSource: String, onCompletion: (() -> Unit)? = null) {
        playAtSpeed(audioSource, 0.7f, onCompletion)
    }
    
    /**
     * Pause playback.
     */
    fun pause() {
        player?.pause()
    }
    
    /**
     * Resume playback.
     */
    fun resume() {
        player?.play()
    }
    
    /**
     * Stop playback and reset.
     */
    fun stop() {
        player?.stop()
        player?.clearMediaItems()
        _playbackState.value = PlaybackState.Idle
        onCompletionCallback = null
    }
    
    /**
     * Seek to position.
     */
    fun seekTo(positionMs: Long) {
        player?.seekTo(positionMs)
        _currentPosition.value = positionMs
    }
    
    /**
     * Set playback speed.
     */
    fun setSpeed(speed: Float) {
        player?.setPlaybackSpeed(speed.coerceIn(0.25f, 2.0f))
    }
    
    /**
     * Set volume (0.0 to 1.0).
     */
    fun setVolume(volume: Float) {
        player?.volume = volume.coerceIn(0f, 1f)
    }
    
    /**
     * Update current position (call this periodically for progress updates).
     */
    fun updatePosition() {
        _currentPosition.value = player?.currentPosition ?: 0L
    }
    
    /**
     * Release resources.
     */
    @OptIn(UnstableApi::class)
    fun release() {
        player?.release()
        player = null
        cache?.release()
        cache = null
        _playbackState.value = PlaybackState.Idle
        _isPlaying.value = false
        onCompletionCallback = null
    }
    
    /**
     * Preload audio for faster playback.
     */
    fun preload(audioSource: String) {
        if (player == null) initialize()
        
        val mediaItem = MediaItem.fromUri(audioSource)
        player?.apply {
            setMediaItem(mediaItem)
            prepare()
        }
    }
    
    /**
     * Get progress as percentage (0.0 - 1.0).
     */
    fun getProgress(): Float {
        val currentDuration = _duration.value
        if (currentDuration <= 0) return 0f
        return (_currentPosition.value.toFloat() / currentDuration).coerceIn(0f, 1f)
    }
}

/**
 * Playback state for UI.
 */
sealed class PlaybackState {
    data object Idle : PlaybackState()
    data object Loading : PlaybackState()
    data object Ready : PlaybackState()
    data object Playing : PlaybackState()
    data object Completed : PlaybackState()
    data class Error(val message: String) : PlaybackState()
}

/**
 * Speed presets for language learning.
 */
object PlaybackSpeed {
    const val VERY_SLOW = 0.5f
    const val SLOW = 0.7f
    const val NORMAL = 1.0f
    const val FAST = 1.25f
    const val VERY_FAST = 1.5f
}
