package com.cdlzrn.kwave.presentation.utils

import android.content.Context
import android.media.MediaPlayer
import android.net.Uri

class AndroidAudioPlayer(
    private val context: Context
) {
    private var player: MediaPlayer? = null
    private var currentUri: Uri? = null

    fun playFile(uri: Uri) {
        if (currentUri == uri && player != null) {
            player?.start()
            return
        }
        
        stop()
        currentUri = uri
        player = MediaPlayer.create(context, uri).apply {
            setOnCompletionListener {
                currentUri = null
            }
            start()
        }
    }

    fun pause() {
        player?.pause()
    }

    fun stop() {
        player?.stop()
        player?.release()
        player = null
        currentUri = null
    }

    val isPlaying: Boolean
        get() = player?.isPlaying == true

    val currentPosition: Int
        get() = player?.currentPosition ?: 0

    val duration: Int
        get() = player?.duration ?: 0
}
