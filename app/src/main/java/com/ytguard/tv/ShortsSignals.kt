package com.ytguard.tv

import kotlin.math.abs

internal object ShortsSignals {
    const val YOUTUBE = "com.google.android.youtube.tv"

    private val playerIds = setOf("shorts_player", "shorts_player_container", "shorts_player_view",
        "reel_watch_player", "reel_watch_fragment_root", "shorts_watch_player")

    fun isPlayerId(id: String?) = id?.substringAfterLast('/') in playerIds

    // On YouTube TV's web UI the video layer ends at 5/8 of the screen, leaving
    // room for the Shorts controls. Regular portrait playback is centered.
    fun isShortsFrame(width: Int, height: Int, left: Int, top: Int, right: Int, bottom: Int): Boolean {
        if (width <= height || height <= 0 || left < 0) return false
        val margin = maxOf(2, height / 200)
        if (abs(top) > margin || abs(height - bottom) > margin) return false
        val videoWidth = right - left
        return videoWidth in (height * 2 / 5)..(height + margin) &&
            abs(right - width * 5 / 8) <= margin && abs(left + right - width) > margin * 2
    }
}

/** Confirm a stable player twice, then wait for it to close before sending Back again. */
internal class ShortsGate {
    private var lastWindow = -1
    private var firstSeen: Long? = null
    private var sent = false
    private var nextAllowed = 0L
    val awaitingConfirmation get() = firstSeen != null && !sent

    fun sample(window: Int, now: Long, playing: Boolean, frame: Boolean, explicitPlayer: Boolean): Boolean {
        if (window != lastWindow) {
            reset()
            lastWindow = window
        }
        // YouTube may retain the last frame on its home screen after Back.
        if (!explicitPlayer && !(frame && playing)) {
            reset()
            return false
        }
        if (sent || now < nextAllowed) return false
        val first = firstSeen
        if (first == null || now - first > 1100L) {
            firstSeen = now
            return false
        }
        if (now - first < 140L) return false
        sent = true
        nextAllowed = now + 1200
        return true
    }

    fun reset() {
        firstSeen = null
        sent = false
    }
}
