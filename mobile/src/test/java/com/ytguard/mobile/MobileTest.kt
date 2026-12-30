package com.ytguard.mobile

import org.junit.Assert.*
import org.junit.Test

class MobileTest {
    @Test fun onlyDefaultToMobileApps() {
        assertEquals(setOf("com.google.android.youtube", "com.google.android.apps.youtube.kids",
            "com.google.android.apps.youtube.music"), AppRules.defaults)
        assertFalse("com.google.android.youtube.tv" in AppRules.defaults)
        assertTrue(AppRules.allowed(ShortsSignals.YOUTUBE, true, emptySet()))
    }

    @Test fun neverBlockLauncherPhoneOrOwnPackage() {
        for (pkg in listOf("com.ytguard.mobile", "com.ytguard.tv", BuildConfig.APPLICATION_ID,
            "com.google.android.dialer", "com.android.settings", "home.app")) {
            assertFalse(AppRules.allowed(pkg, false, setOf("home.app")))
        }
    }

    @Test fun timeRequiresConsecutiveSamplesFromOneManagedApp() {
        val watch = WatchInterval()
        assertEquals(0L, watch.sample(400, "A"))
        assertEquals(850L, watch.sample(1250, "A"))
        assertEquals(0L, watch.sample(1650, null))
        assertEquals(0L, watch.sample(7100, "A"))
        assertEquals(0L, watch.sample(8000, "B"))
        assertEquals(0L, watch.sample(12000, "B"))
        assertEquals(900L, watch.sample(12900, "B"))
    }

    @Test fun shortsRequireRecognizedYouTubePlayerId() {
        assertTrue(ShortsSignals.isPlayer("com.google.android.youtube:id/reel_watch_fragment_root"))
        assertTrue(ShortsSignals.isPlayer("com.google.android.youtube:id/reel_player_page_container"))
        for (id in listOf("other:id/reel_player_view", "com.google.android.youtube:id/shorts_shelf",
            "com.google.android.youtube:id/player_view", "Shorts", null)) assertFalse(ShortsSignals.isPlayer(id))
    }
}
