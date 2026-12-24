package xyz.cocuylabs.nonno.home

import kotlin.test.Test
import kotlin.test.assertEquals

class PhotoPlaceTest {
    @Test
    fun whoeverHadABackgroundPhotoKeepsIt() {
        assertEquals(PhotoPlace.BACKGROUND, PhotoPlace.resolve(stored = null, hadPhotoBefore = true))
    }

    @Test
    fun everyoneElseGetsTheClock() {
        assertEquals(PhotoPlace.CLOCK, PhotoPlace.resolve(stored = null, hadPhotoBefore = false))
        assertEquals(PhotoPlace.CLOCK, PhotoPlace.resolve(stored = "garbage", hadPhotoBefore = false))
    }

    @Test
    fun aStoredChoiceWins() {
        assertEquals(PhotoPlace.FRAME, PhotoPlace.resolve(stored = "FRAME", hadPhotoBefore = true))
    }

    @Test
    fun theClassicHomeHasNoFrame() {
        assertEquals(PhotoPlace.CLOCK, PhotoPlace.FRAME.inClassic())
        assertEquals(PhotoPlace.BACKGROUND, PhotoPlace.BACKGROUND.inClassic())
    }
}
