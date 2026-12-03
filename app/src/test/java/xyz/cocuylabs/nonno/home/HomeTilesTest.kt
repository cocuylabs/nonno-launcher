package xyz.cocuylabs.nonno.home

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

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

    @Test
    fun anUntouchedClassicHomeIsOneScreenAndNothingIsFixed() {
        val layout = HomeTiles.reconcile(StoredHomeTiles(), emptySet())
        assertEquals(1, layout.pageCount)
        assertEquals(emptyList(), layout.pinned)
        assertEquals(listOf(HomeTiles.DEFAULT), layout.pages)
    }

    @Test
    fun screensCanBeAddedUntilTheMaximumAndTheLastOneKeepsItsIcons() {
        var layout = HomeTiles.reconcile(StoredHomeTiles(), emptySet())
        repeat(HomeTiles.MAX_PAGES + 1) { layout = HomeTiles.addPage(layout) }
        assertEquals(HomeTiles.MAX_PAGES, layout.pageCount)
        layout = HomeTiles.applyDrop(layout, HomeTiles.CAMERA, ClassicDrop.End(2))
        layout = HomeTiles.removeLastPage(layout)
        assertEquals(HomeTiles.MAX_PAGES - 1, layout.pageCount)
        assertEquals(listOf(HomeTiles.CAMERA), layout.pages[2])
    }

    @Test
    fun aFixedAppLeavesTheScreenAndComesBackWhenItIsUnfixed() {
        val layout = HomeTiles.reconcile(StoredHomeTiles(), emptySet())
        val pinned = HomeTiles.applyDrop(layout, HomeTiles.MESSAGES, ClassicDrop.Pin)
        assertEquals(listOf(HomeTiles.MESSAGES), pinned.pinned)
        assertEquals(false, pinned.pages.any { HomeTiles.MESSAGES in it })
        val back = HomeTiles.applyDrop(pinned, HomeTiles.MESSAGES, ClassicDrop.End(0))
        assertEquals(emptyList(), back.pinned)
        assertEquals(HomeTiles.MESSAGES, back.pages[0].last())
    }

    @Test
    fun theFixedRowStopsAtFourAndPhoneCannotLeaveTheFirstScreen() {
        var layout = HomeTiles.reconcile(StoredHomeTiles(), emptySet())
        listOf(HomeTiles.MESSAGES, HomeTiles.CAMERA, HomeTiles.PHOTOS, HomeTiles.FAMILY).forEach { id ->
            layout = HomeTiles.applyDrop(layout, id, ClassicDrop.Pin)
        }
        assertEquals(HomeTiles.MAX_PINNED, layout.pinned.size)
        val calendar = HomeTiles.appId("com.google.android.calendar")
        layout =
            HomeTiles.reconcile(
                layout.copy(order = layout.order + calendar, pages = layout.pages),
                setOf("com.google.android.calendar"),
            )
        val still = HomeTiles.applyDrop(layout, calendar, ClassicDrop.Pin)
        assertEquals(false, calendar in still.pinned)
        val added = HomeTiles.addPage(layout)
        val stayed = HomeTiles.applyDrop(added, HomeTiles.PHONE, ClassicDrop.End(1))
        assertEquals(listOf(HomeTiles.PHONE), stayed.pages[0].take(1))
        assertEquals(false, stayed.pages.drop(1).any { HomeTiles.PHONE in it })
    }

    @Test
    fun droppingOnTheSameIconDoesNotMoveIt() {
        val slot =
            ClassicSlot(
                id = HomeTiles.PHONE,
                left = 0f,
                top = 0f,
                right = 10f,
                bottom = 10f,
                pinned = false,
            )
        assertNull(HomeTiles.resolveDrop(5f, 5f, 0, HomeTiles.PHONE, listOf(slot), null))
    }
}
