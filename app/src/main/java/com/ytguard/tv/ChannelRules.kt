package com.ytguard.tv

import java.text.Normalizer

internal object ChannelRules {
    private val spaces = Regex("[\\p{Z}\\s]+")
    private val invalid = Regex("[\\p{Cc}\\u202a-\\u202e\\u2066-\\u2069]")
    private val unknown = setOf("unknown", "<unknown>", "unknown artist", "null", "youtube",
        "quảng cáo", "advertisement", "ad", "không xác định")

    // Compare complete display names. Keep accents and case to avoid merging distinct channels.
    fun name(input: String?): String? {
        if (input == null || input.length > 256 || invalid.containsMatchIn(input)) return null
        val value = Normalizer.normalize(spaces.replace(input, " ").trim(), Normalizer.Form.NFC)
        return value.takeIf { it.isNotBlank() && it.lowercase() !in unknown &&
            it.any { c -> !Character.isIdentifierIgnorable(c) } }
    }

    fun matches(expected: String, actual: String?) = actual != null && expected == actual

    fun fromMedia(artist: String?, subtitle: String?, ad: Boolean): String? {
        if (ad) return null
        return name(if (artist.isNullOrBlank()) subtitle else artist)
    }
}

internal class ChannelGate {
    private var pending: String? = null
    private var first = 0L
    private var retryAt = 0L

    // A new video can briefly inherit the previous video's metadata.
    fun sample(blocked: String?, now: Long): Boolean {
        if (blocked == null || blocked != pending || now - first !in 0..1400L) {
            pending = blocked
            first = now
            return false
        }
        if (now < retryAt || now - first < 250L) return false
        retryAt = now + 1300L
        pending = null
        return true
    }

    fun reset() { pending = null }
}

// YouTube TV may consume Back to dismiss its controls. Only retry while the
// original blocked player is still present, never from a browsing screen.
internal class ChannelExit(private val started: Long) {
    enum class Player { SAME, CHANGED, CLOSED, UNKNOWN }
    enum class Step { WAIT, BACK, HOME, DONE }

    private var backs = 0
    private var closedSamples = 0
    private var homeSent = false

    fun next(now: Long, player: Player): Step {
        if (now - started !in 0L..4500L) return Step.DONE
        if (player != Player.CLOSED) closedSamples = 0
        return when (player) {
            Player.UNKNOWN -> Step.WAIT
            Player.CHANGED -> Step.DONE
            Player.SAME -> if (backs >= 3 || homeSent) Step.DONE else {
                backs++
                Step.BACK
            }
            Player.CLOSED -> when {
                homeSent -> Step.DONE
                ++closedSamples < 2 -> Step.WAIT
                else -> {
                    homeSent = true
                    Step.HOME
                }
            }
        }
    }
}

internal class HoldOk {
    private var downAt: Long? = null

    fun down(time: Long) { downAt = time }
    fun cancel() { downAt = null }
    fun release(time: Long, threshold: Int): Boolean {
        val start = downAt ?: return false
        cancel()
        return time - start in threshold.toLong()..15000L
    }
}

/** Only a real playing -> paused transition for the same channel may offer the action. */
internal class PauseShortcut {
    private var watching: String? = null

    fun sample(name: String?, playing: Boolean): Boolean {
        val show = name != null && !playing && name == watching
        watching = if (playing) name else null
        return show
    }

    fun reset() { watching = null }
}
