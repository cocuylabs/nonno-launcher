package xyz.cocuylabs.nonno.home

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class PhotoCarouselTest {
    private val all: (String) -> Boolean = { true }

    @Test
    fun thePhotoFromBeforeTheCarouselBecomesTheFirst() {
        assertEquals(listOf(PhotoCarousel.LEGACY), PhotoCarousel.read(null, all))
        assertEquals(emptyList(), PhotoCarousel.read(null) { false }, "no photo before")
    }

    @Test
    fun aBrokenOrderKeepsWhatIsReal() {
        val stored = listOf("home-photo-a1.jpg", "../secret", "", "home-photo-a1.jpg", "home-photo-b2.jpg ", "x.png")
        assertEquals(listOf("home-photo-a1.jpg", "home-photo-b2.jpg"), PhotoCarousel.read(stored, all))
        assertEquals(
            listOf("home-photo-b2.jpg"),
            PhotoCarousel.read(stored) { it != "home-photo-a1.jpg" },
            "a deleted file is skipped",
        )
        val many = (1..15).map { "home-photo-$it.jpg" }
        assertEquals(PhotoCarousel.MAX, PhotoCarousel.read(many, all).size)
    }

    @Test
    fun thePhotoChangesEachDayInOrder() {
        assertEquals(-1, PhotoCarousel.indexFor(0, 20_000))
        assertEquals(0, PhotoCarousel.indexFor(1, 20_000))
        assertEquals(listOf(2, 0, 1, 2), (20_000L..20_003L).map { PhotoCarousel.indexFor(3, it) })
        assertTrue(PhotoCarousel.indexFor(3, -1) in 0..2, "a clock before 1970 still picks one")
    }

    @Test
    fun movingStaysInsideTheList() {
        val names = listOf("a", "b", "c")
        assertEquals(listOf("b", "a", "c"), PhotoCarousel.move(names, 1, -1))
        assertEquals(listOf("a", "c", "b"), PhotoCarousel.move(names, 1, 1))
        assertEquals(names, PhotoCarousel.move(names, 0, -1))
        assertEquals(names, PhotoCarousel.move(names, 2, 1))
        assertEquals(names, PhotoCarousel.move(names, 7, 1))
    }

    @Test
    fun previousAndNextGoRound() {
        assertEquals(0, PhotoCarousel.next(4, 5))
        assertEquals(4, PhotoCarousel.previous(0, 5))
        assertEquals(0, PhotoCarousel.next(0, 1))
        assertEquals(0, PhotoCarousel.previous(0, 0))
    }
}
