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
        val placed = placeBasicHome(order, deliveryOpen = false, quietRows = false)
        assertEquals(emptyList(), placed.banner)
        assertEquals(order, placed.grid)
        assertEquals(emptyList(), placed.quiet)
    }

    @Test
    fun anOpenDeliveryBecomesTheWideBanner() {
        val placed = placeBasicHome(order, deliveryOpen = true, quietRows = false)
        assertEquals(listOf(HomeTiles.DELIVERY), placed.banner)
        assertEquals(false, HomeTiles.DELIVERY in placed.grid)
        assertEquals(listOf(HomeTiles.PHONE, HomeTiles.MESSAGES), placed.grid.take(2))
    }

    @Test
    fun quietRowsStayOffTheFreeGrid() {
        val placed = placeBasicHome(order, deliveryOpen = false, quietRows = true)
        assertEquals(listOf(HomeTiles.PHONE, HomeTiles.MESSAGES, HomeTiles.SOS), placed.grid)
        assertEquals(listOf(HomeTiles.DELIVERY, HomeTiles.STORAGE, HomeTiles.HELP), placed.quiet)
    }

    @Test
    fun anOpenDeliveryIsNotAlsoAQuietRow() {
        val placed = placeBasicHome(order, deliveryOpen = true, quietRows = true)
        assertEquals(listOf(HomeTiles.DELIVERY), placed.banner)
        assertEquals(listOf(HomeTiles.STORAGE, HomeTiles.HELP), placed.quiet)
        assertEquals(false, HomeTiles.DELIVERY in placed.quiet)
    }
}
