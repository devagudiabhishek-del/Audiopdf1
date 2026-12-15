package com.audiopdf.reader

import android.content.Context
import android.os.Handler
import android.os.Looper
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import java.util.Locale

class Speaker(
    context: Context,
    private val onStateChanged: (index: Int, playing: Boolean) -> Unit = { _, _ -> }
) {
    private val mainHandler = Handler(Looper.getMainLooper())
    private var sentences: List<Sentence> = emptyList()
    private var ready = false
    private var pendingPlay = false
    private var speechRate = 1.0f

    var index: Int = 0
        private set
    var playing: Boolean = false
        private set

    private var tts: TextToSpeech? = null

    init {
        tts = TextToSpeech(context.applicationContext) { status ->
            if (status == TextToSpeech.SUCCESS) {
                tts?.language = Locale.getDefault()
                tts?.setSpeechRate(speechRate)
                tts?.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                    override fun onStart(utteranceId: String?) {}

                    override fun onDone(utteranceId: String?) {
                        mainHandler.post {
                            if (!playing) return@post
                            val next = (utteranceId?.toIntOrNull() ?: index) + 1
                            if (next < sentences.size) {
                                index = next
                                onStateChanged(index, true)
                                speakCurrent()
                            } else {
                                playing = false
                                onStateChanged(index, false)
                            }
                        }
                    }

                    @Deprecated("Deprecated in Java")
                    override fun onError(utteranceId: String?) {
                        mainHandler.post {
                            playing = false
                            onStateChanged(index, false)
                        }
                    }
                })
                ready = true
                if (pendingPlay) {
                    pendingPlay = false
                    speakCurrent()
                }
            }
        }
    }

    fun load(list: List<Sentence>, initialIndex: Int = 0) {
        stop()
        sentences = list
        index = if (list.isEmpty()) 0 else initialIndex.coerceIn(list.indices)
        onStateChanged(index, false)
    }

    fun playFrom(startIndex: Int) {
        if (sentences.isEmpty()) return
        index = startIndex.coerceIn(sentences.indices)
        playing = true
        onStateChanged(index, true)
        if (ready) {
            speakCurrent()
        } else {
            pendingPlay = true
        }
    }

    fun seekTo(targetIndex: Int) {
        if (sentences.isEmpty()) return
        val clamped = targetIndex.coerceIn(sentences.indices)
        if (playing) {
            playFrom(clamped)
        } else {
            index = clamped
            onStateChanged(index, false)
        }
    }

    fun setSpeechRate(rate: Float) {
        speechRate = rate.coerceIn(0.5f, 2.0f)
        tts?.setSpeechRate(speechRate)
    }

    fun stop() {
        pendingPlay = false
        playing = false
        tts?.stop()
        onStateChanged(index, false)
    }

    fun release() {
        stop()
        tts?.shutdown()
        tts = null
    }

    private fun speakCurrent() {
        val text = sentences.getOrNull(index)?.text ?: return
        tts?.speak(text, TextToSpeech.QUEUE_FLUSH, null, index.toString())
    }
}
