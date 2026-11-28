package com.xiaobu.nce.audio

import android.content.Context
import android.os.Handler
import android.os.Looper
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import java.util.Locale

/**
 * 音频能力统一入口：
 * 1) 整段点读：Media3 ExoPlayer 播放课文录音，可按句时间轴 seekTo；
 * 2) 逐句朗读：系统 TTS，没有音频文件时也能离线朗读。
 */
class AudioController(private val context: Context) {

    private var tts: TextToSpeech? = null
    private var initStatus: Int = STATE_NOT_STARTED
    private var configured = false
    private var ttsAvailable = false
    private var pendingAction: (() -> Unit)? = null
    private var onDoneCallback: (() -> Unit)? = null
    private var counter = 0

    private val mainHandler = Handler(Looper.getMainLooper())

    var isSpeaking by mutableStateOf(false)
        private set

    var isTtsReady by mutableStateOf(false)
        private set

    var speechRate by mutableFloatStateOf(1.0f)
        private set

    private var player: ExoPlayer? = null
    private var currentUri: String? = null

    var isPlayingAudio by mutableStateOf(false)
        private set

    // ---------------- TTS ----------------

    fun initTts() {
        if (tts != null || initStatus == STATE_PENDING) return
        initStatus = STATE_PENDING
        val engine = TextToSpeech(context.applicationContext) { status ->
            initStatus = status
            configureIfReady()
        }
        tts = engine
        engine.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
            override fun onStart(utteranceId: String?) {
                mainHandler.post { isSpeaking = true }
            }

            override fun onDone(utteranceId: String?) {
                mainHandler.post {
                    isSpeaking = false
                    val callback = onDoneCallback
                    onDoneCallback = null
                    callback?.invoke()
                }
            }

            override fun onError(utteranceId: String?) {
                mainHandler.post {
                    isSpeaking = false
                    val callback = onDoneCallback
                    onDoneCallback = null
                    callback?.invoke()
                }
            }
        })
        configureIfReady()
    }

    private fun configureIfReady() {
        if (configured) return
        if (initStatus != TextToSpeech.SUCCESS) return
        val engine = tts ?: return
        configured = true
        val result = engine.setLanguage(Locale.US)
        ttsAvailable = result != TextToSpeech.LANG_MISSING_DATA &&
            result != TextToSpeech.LANG_NOT_SUPPORTED
        engine.setSpeechRate(speechRate)
        isTtsReady = true
        val action = pendingAction
        pendingAction = null
        action?.invoke()
    }

    fun applySpeechRate(rate: Float) {
        speechRate = rate
        tts?.setSpeechRate(rate)
        player?.setPlaybackSpeed(rate)
    }

    fun speak(text: String, onDone: (() -> Unit)? = null) {
        if (text.isBlank()) return
        if (tts == null || !configured) {
            initTts()
            pendingAction = { speakInternal(text, onDone) }
            return
        }
        speakInternal(text, onDone)
    }

    private fun speakInternal(text: String, onDone: (() -> Unit)?) {
        val engine = tts
        if (engine == null || !ttsAvailable) {
            onDone?.invoke()
            return
        }
        onDoneCallback = onDone
        engine.setSpeechRate(speechRate)
        val id = "nce-${counter++}"
        isSpeaking = true
        engine.speak(text, TextToSpeech.QUEUE_FLUSH, null, id)
    }

    fun stopSpeaking() {
        onDoneCallback = null
        tts?.stop()
        isSpeaking = false
    }

    // ---------------- 课文录音 ----------------

    private fun ensurePlayer(): ExoPlayer {
        val existing = player
        if (existing != null) return existing
        val created = ExoPlayer.Builder(context.applicationContext).build()
        created.setPlaybackSpeed(speechRate)
        created.addListener(object : Player.Listener {
            override fun onIsPlayingChanged(playing: Boolean) {
                isPlayingAudio = playing
            }

            override fun onPlaybackStateChanged(playbackState: Int) {
                if (playbackState == Player.STATE_ENDED) {
                    isPlayingAudio = false
                }
            }
        })
        player = created
        return created
    }

    /** 播放课文录音；startPositionMs > 0 时从该句时间点开始（点读） */
    fun playAudio(uri: String, startPositionMs: Long = 0L) {
        stopSpeaking()
        val engine = ensurePlayer()
        if (currentUri != uri) {
            currentUri = uri
            engine.setMediaItem(MediaItem.fromUri(uri))
            engine.prepare()
        }
        engine.seekTo(startPositionMs.coerceAtLeast(0L))
        engine.play()
        isPlayingAudio = true
    }

    fun pauseAudio() {
        player?.pause()
        isPlayingAudio = false
    }

    fun stopAudio() {
        player?.pause()
        player?.seekTo(0)
        isPlayingAudio = false
    }

    fun positionMs(): Long = player?.currentPosition ?: 0L

    fun isPlaybackEnded(): Boolean = player?.playbackState == Player.STATE_ENDED

    /** 录音加载失败（多为无网络）：可退回 TTS 朗读 */
    fun hasError(): Boolean = player?.playerError != null

    fun durationMs(): Long {
        val d = player?.duration ?: 0L
        return if (d > 0) d else 0L
    }

    // ---------------- 生命周期 ----------------

    fun release() {
        stopSpeaking()
        player?.release()
        player = null
        currentUri = null
        isPlayingAudio = false
        tts?.shutdown()
        tts = null
        configured = false
        initStatus = STATE_NOT_STARTED
        isTtsReady = false
    }

    private companion object {
        const val STATE_NOT_STARTED = -2
        const val STATE_PENDING = -1
    }
}
