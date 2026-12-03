package xyz.cocuylabs.nonno.home

import kotlin.test.Test
import kotlin.test.assertEquals

class HomeTilesTest {
    @Test
    fun anUntouchedLayoutUsesTheDefaultOrder() {
        val layout = HomeTiles.reconcile(StoredHomeTiles(), emptySet())
        assertEquals(HomeTiles.DEFAULT, layout.order)
        assertEquals(emptySet(), layout.hidden)
    }

    @Test
    fun phoneCannotBeHiddenAndComesBackIfTheSavedOrderLostIt() {
        val hidden = HomeTiles.hide(StoredHomeTiles(HomeTiles.DEFAULT), HomeTiles.PHONE)
        assertEquals(HomeTiles.DEFAULT, hidden.order)
        val missing = HomeTiles.reconcile(StoredHomeTiles(order = listOf(HomeTiles.FAMILY)), emptySet())
        assertEquals(listOf(HomeTiles.PHONE, HomeTiles.FAMILY), missing.order)
    }

    @Test
    fun hideAndShowKeepPhoneAndPutTheButtonAtTheEnd() {
        val hidden = HomeTiles.hide(StoredHomeTiles(HomeTiles.DEFAULT), HomeTiles.MESSAGES)
        assertEquals(listOf(HomeTiles.PHONE, HomeTiles.CAMERA, HomeTiles.PHOTOS, HomeTiles.FAMILY), hidden.order)
        assertEquals(setOf(HomeTiles.MESSAGES), hidden.hidden)
        val shown = HomeTiles.show(hidden, HomeTiles.MESSAGES)
        assertEquals(
            listOf(HomeTiles.PHONE, HomeTiles.CAMERA, HomeTiles.PHOTOS, HomeTiles.FAMILY, HomeTiles.MESSAGES),
            shown.order,
        )
        assertEquals(emptySet(), shown.hidden)
    }

    @Test
    fun moveSwapsNeighborsAndStopsAtTheEnds() {
        val order = HomeTiles.DEFAULT
        assertEquals(
            listOf(HomeTiles.MESSAGES, HomeTiles.PHONE, HomeTiles.CAMERA, HomeTiles.PHOTOS, HomeTiles.FAMILY),
            HomeTiles.move(order, HomeTiles.PHONE, up = false),
        )
        assertEquals(order, HomeTiles.move(order, HomeTiles.PHONE, up = true))
        assertEquals(order, HomeTiles.move(order, HomeTiles.FAMILY, up = false))
    }

    @Test
    fun aNewlyAllowedAppIsAppendedUnlessTheHelperHidIt() {
        val calendar = HomeTiles.appId("com.google.android.calendar")
        val added = HomeTiles.reconcile(StoredHomeTiles(), setOf("com.google.android.calendar"))
        assertEquals(HomeTiles.DEFAULT + calendar, added.order)
        val hidden =
            HomeTiles.reconcile(
                StoredHomeTiles(hidden = setOf(calendar)),
                setOf("com.google.android.calendar"),
            )
        assertEquals(HomeTiles.DEFAULT, hidden.order)
        assertEquals(setOf(calendar), hidden.hidden)
    }

    @Test
    fun anAppThatIsNoLongerAllowedLeavesTheLayout() {
        val calendar = HomeTiles.appId("com.google.android.calendar")
        val stored = StoredHomeTiles(order = HomeTiles.DEFAULT + calendar, hidden = setOf(calendar))
        val cleared = HomeTiles.reconcile(stored, emptySet())
        assertEquals(HomeTiles.DEFAULT, cleared.order)
        assertEquals(emptySet(), cleared.hidden)
    }
}
