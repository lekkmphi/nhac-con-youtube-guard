package com.ytguard.tv

import android.content.Context
import android.media.*
import android.os.Build
import android.util.Log
import android.view.KeyEvent

@Suppress("DEPRECATION")
class PauseAudio(c: Context) {
    private val audio = c.getSystemService(AudioManager::class.java)
    private val listener = AudioManager.OnAudioFocusChangeListener { }
    private val request = if (Build.VERSION.SDK_INT >= 26) {
        AudioFocusRequest.Builder(AudioManager.AUDIOFOCUS_GAIN_TRANSIENT)
            .setAudioAttributes(AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_MEDIA).build())
            .setOnAudioFocusChangeListener(listener).build()
    } else null

    fun pause() {
        runCatching {
            val granted = if (Build.VERSION.SDK_INT >= 26) audio.requestAudioFocus(request!!)
                else audio.requestAudioFocus(listener, AudioManager.STREAM_MUSIC, AudioManager.AUDIOFOCUS_GAIN_TRANSIENT)
            if (BuildConfig.DEBUG) Log.i(TAG, "audioFocus=$granted")
        }.onFailure { Log.w(TAG, "Không lấy được quyền âm thanh", it) }
        runCatching {
            for (action in listOf(KeyEvent.ACTION_DOWN, KeyEvent.ACTION_UP))
                audio.dispatchMediaKeyEvent(KeyEvent(action, KeyEvent.KEYCODE_MEDIA_PAUSE))
            if (BuildConfig.DEBUG) Log.i(TAG, "MEDIA_PAUSE")
        }.onFailure { Log.w(TAG, "Không thể tạm dừng", it) }
    }
    fun release() {
        runCatching {
            if (Build.VERSION.SDK_INT >= 26) audio.abandonAudioFocusRequest(request!!)
            else audio.abandonAudioFocus(listener)
        }
    }
}
