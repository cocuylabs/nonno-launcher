package xyz.cocuylabs.nonno.family

import kotlin.test.Test
import kotlin.test.assertEquals

class FavoriteListTest {
    private val ana = Favorite("+16505550101", "Ana")
    private val luis = Favorite("+16505550102", "Luis")

    @Test
    fun addingKeepsOrderAndReplacesTheSameNumber() {
        val list = FavoriteList.add(FavoriteList.add(emptyList(), ana), luis)
        assertEquals(listOf(ana, luis), list)
        assertEquals(listOf(luis, ana.copy(name = "Ana B")), FavoriteList.add(list, ana.copy(name = "Ana B")))
    }

    @Test
    fun atMostEightAndNeverABrokenOne() {
        val many =
            (1..12).fold(
                emptyList<Favorite>(),
            ) { acc, i -> FavoriteList.add(acc, Favorite("+1650555%04d".format(i), "P$i")) }
        assertEquals(FavoriteList.MAX, many.size)
        assertEquals(emptyList(), FavoriteList.add(emptyList(), Favorite("123", "No plus")))
        assertEquals(emptyList(), FavoriteList.add(emptyList(), Favorite("+16505550101", "  ")))
    }

    @Test
    fun movingUpAndDownStaysInside() {
        val list = listOf(ana, luis)
        assertEquals(listOf(luis, ana), FavoriteList.move(list, 1, -1))
        assertEquals(list, FavoriteList.move(list, 0, -1))
        assertEquals(list, FavoriteList.move(list, 1, 1))
    }

    @Test
    fun itReadsBackAndDropsBrokenLines() {
        val list = listOf(ana, luis)
        assertEquals(list, FavoriteList.decode(FavoriteList.encode(list)))
        assertEquals(listOf(ana), FavoriteList.decode("garbage\n+16505550101\tAna\n+1\t"))
        assertEquals(emptyList(), FavoriteList.decode(null))
    }
}
