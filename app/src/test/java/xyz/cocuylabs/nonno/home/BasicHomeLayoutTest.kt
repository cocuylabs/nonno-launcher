package xyz.cocuylabs.nonno.home

import kotlin.test.Test
import kotlin.test.assertEquals

class BasicHomeLayoutTest {
    private val order =
        listOf(
            HomeTiles.PHONE,
            HomeTiles.MESSAGES,
            HomeTiles.DELIVERY,
            HomeTiles.STORAGE,
            HomeTiles.HELP,
            HomeTiles.SOS,
        )

    @Test
    fun freeOrderKeepsEveryButtonInTheGrid() {
        val placed = placeBasicHome(order, quietRows = false)
        assertEquals(order, placed.grid)
        assertEquals(emptyList(), placed.quiet)
    }

    @Test
    fun quietRowsStayOffTheFreeGrid() {
        val placed = placeBasicHome(order, quietRows = true)
        assertEquals(listOf(HomeTiles.PHONE, HomeTiles.MESSAGES, HomeTiles.SOS), placed.grid)
        assertEquals(listOf(HomeTiles.DELIVERY, HomeTiles.STORAGE, HomeTiles.HELP), placed.quiet)
    }
}
