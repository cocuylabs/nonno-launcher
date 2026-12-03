package xyz.cocuylabs.nonno.home

import kotlin.test.Test
import kotlin.test.assertEquals

class HomePhotoScaleTest {
    @Test
    fun aPhotoAlreadySmallEnoughIsNotReduced() {
        assertEquals(1, HomePhotoScale.sampleSize(1000, 800))
        assertEquals(1000 to 500, HomePhotoScale.fittedSize(1000, 500))
    }

    @Test
    fun aLargePhotoIsSampledThenFittedToTheLongEdge() {
        assertEquals(2, HomePhotoScale.sampleSize(4000, 3000))
        assertEquals(8, HomePhotoScale.sampleSize(10_000, 8000))
        assertEquals(1080 to 540, HomePhotoScale.fittedSize(2160, 1080))
        assertEquals(540 to 1080, HomePhotoScale.fittedSize(1080, 2160))
    }

    @Test
    fun aMissingSizeStaysUntouched() {
        assertEquals(1, HomePhotoScale.sampleSize(0, 0))
        assertEquals(0 to 0, HomePhotoScale.fittedSize(0, 400))
    }
}
