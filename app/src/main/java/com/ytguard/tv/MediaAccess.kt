package com.ytguard.tv

import android.content.ComponentName
import android.content.Context
import android.media.MediaMetadata
import android.media.session.MediaController
import android.media.session.MediaSessionManager
import android.media.session.PlaybackState
import android.service.notification.NotificationListenerService
import android.view.KeyEvent

// Android grants access to media sessions through this component. Never inspect notifications.
class MediaAccess : NotificationListenerService() {
    override fun onListenerConnected() {
        super.onListenerConnected()
        connected = true
    }

    override fun onListenerDisconnected() {
        connected = false
        super.onListenerDisconnected()
    }

    override fun onDestroy() {
        connected = false
        super.onDestroy()
    }

    companion object {
        var connected = false
            private set
    }
}

internal class ChannelPlayer(context: Context) {
    private val sessions = context.getSystemService(MediaSessionManager::class.java)
    private val listener = ComponentName(context, MediaAccess::class.java)
    class Playback(val name: String, val playing: Boolean, private val controller: MediaController) {
        fun sameSession(other: MediaController) = controller.sessionToken == other.sessionToken

        fun resume() {
            runCatching { controller.transportControls.play() }
        }

        fun pause() {
            runCatching { controller.transportControls.pause() }
        }

        fun sendPauseKey() {
            runCatching {
                controller.dispatchMediaButtonEvent(KeyEvent(KeyEvent.ACTION_DOWN, KeyEvent.KEYCODE_MEDIA_PAUSE))
                controller.dispatchMediaButtonEvent(KeyEvent(KeyEvent.ACTION_UP, KeyEvent.KEYCODE_MEDIA_PAUSE))
            }
        }
    }

    private fun read(controller: MediaController, allowPaused: Boolean): Playback? {
        val state = controller.playbackState?.state
        val playing = state == PlaybackState.STATE_PLAYING
        if (!playing && !(allowPaused && state == PlaybackState.STATE_PAUSED)) return null
        val data = controller.metadata ?: return null
        val name = ChannelRules.fromMedia(
            data.getString(MediaMetadata.METADATA_KEY_ARTIST),
            data.getString(MediaMetadata.METADATA_KEY_DISPLAY_SUBTITLE),
            data.getLong("android.media.metadata.ADVERTISEMENT") != 0L
        ) ?: return null
        return Playback(name, playing, controller)
    }

    fun current(allowPaused: Boolean = false): Playback? = runCatching {
        val all = sessions.getActiveSessions(listener)
        val controller = all
            .singleOrNull { it.packageName == ShortsSignals.YOUTUBE } ?: return null
        read(controller, allowPaused)
    }.onFailure { if (BuildConfig.DEBUG) android.util.Log.w(TAG,"Media access ${it.javaClass.simpleName}") }.getOrNull()

    fun exitState(original: Playback): ChannelExit.Player = runCatching {
        val youtube = sessions.getActiveSessions(listener).filter { it.packageName == ShortsSignals.YOUTUBE }
        if (youtube.isEmpty()) return ChannelExit.Player.CLOSED
        val current = youtube.singleOrNull() ?: return ChannelExit.Player.UNKNOWN
        if (!original.sameSession(current)) return ChannelExit.Player.CHANGED
        val state = current.playbackState?.state
        if (state == PlaybackState.STATE_STOPPED || state == PlaybackState.STATE_NONE) return ChannelExit.Player.CLOSED
        val video = read(current, true) ?: return ChannelExit.Player.UNKNOWN
        if (original.name == video.name) ChannelExit.Player.SAME else ChannelExit.Player.CHANGED
    }.getOrDefault(ChannelExit.Player.UNKNOWN)
}
