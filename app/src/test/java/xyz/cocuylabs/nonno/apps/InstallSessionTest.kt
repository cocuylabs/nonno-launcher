package xyz.cocuylabs.nonno.apps

import kotlin.test.Test
import kotlin.test.assertEquals

class InstallSessionTest {
    private val start = 1_000_000L

    @Test
    fun onlyWhatArrivedAfterInstallOpensItsCard() {
        // TikTok was already waiting before «Instalar una app»: it stays in the list, it does not jump out.
        val before = setOf("com.zhiliaoapp.musically")
        val now = before + "com.brave.browser"
        assertEquals(listOf("com.brave.browser"), InstallSession.arrivedSince(before, now, start, start + 60_000L))
    }

    @Test
    fun noSessionOrAnOldOneOpensNothing() {
        val now = setOf("com.brave.browser")
        assertEquals(emptyList(), InstallSession.arrivedSince(emptySet(), now, 0L, start))
        assertEquals(
            emptyList(),
            InstallSession.arrivedSince(emptySet(), now, start, start + InstallSession.WINDOW_MILLIS + 1),
        )
    }
}

class PickNewsTest {
    private val installed = setOf("com.brave.browser", "com.android.chrome", "org.news.app")

    @Test
    fun theChosenAppComesFirstThenBraveThenTheBrowser() {
        assertEquals("org.news.app", pickNews("org.news.app", installed, "com.android.chrome", emptySet()))
        assertEquals("com.brave.browser", pickNews(null, installed, "com.android.chrome", emptySet()))
        assertEquals(
            "com.android.chrome",
            pickNews(null, setOf("com.android.chrome"), "com.android.chrome", emptySet()),
        )
    }

    @Test
    fun anAppWaitingForTheHelperOrGoneIsSkipped() {
        assertEquals(
            "com.android.chrome",
            pickNews("org.news.app", installed, "com.android.chrome", setOf("org.news.app", "com.brave.browser")),
        )
        assertEquals("com.brave.browser", pickNews("org.gone.app", installed, "com.android.chrome", emptySet()))
    }
}
