package xyz.cocuylabs.nonno.home

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class HomeTilesTest {
    @Test
    fun anUntouchedLayoutUsesTheDefaultOrder() {
        val layout = HomeTiles.reconcile(StoredHomeTiles(), emptySet())
        assertEquals(HomeTiles.DEFAULT, layout.order)
        assertEquals(HomeTiles.OPTIONAL.toSet(), layout.hidden, "optional buttons start hidden")
    }

    @Test
    fun phoneAndHelpCanBeHiddenAndStayHidden() {
        val hiddenPhone = HomeTiles.hide(StoredHomeTiles(HomeTiles.DEFAULT), HomeTiles.PHONE)
        assertEquals(false, HomeTiles.PHONE in hiddenPhone.order)
        assertEquals(true, HomeTiles.PHONE in hiddenPhone.hidden)
        val stillPhone = HomeTiles.reconcile(hiddenPhone, emptySet())
        assertEquals(false, HomeTiles.PHONE in stillPhone.order)
        val hiddenHelp = HomeTiles.hide(StoredHomeTiles(HomeTiles.DEFAULT), HomeTiles.HELP)
        assertEquals(false, HomeTiles.HELP in hiddenHelp.order)
        val stillHelp = HomeTiles.reconcile(hiddenHelp, emptySet())
        assertEquals(false, HomeTiles.HELP in stillHelp.order)
        val shown = HomeTiles.show(stillHelp, HomeTiles.HELP)
        assertEquals(true, HomeTiles.HELP in shown.order)
        assertEquals(false, HomeTiles.HELP in shown.hidden)
    }

    @Test
    fun aButtonMissingFromTheSavedOrderComesBackUnlessItWasHidden() {
        val missing = HomeTiles.reconcile(StoredHomeTiles(order = listOf(HomeTiles.FAMILY)), emptySet())
        assertEquals(true, HomeTiles.PHONE in missing.order)
        assertEquals(true, HomeTiles.HELP in missing.order)
    }

    @Test
    fun hideAndShowKeepPhoneAndPutTheButtonAtTheEnd() {
        val hidden = HomeTiles.hide(StoredHomeTiles(HomeTiles.DEFAULT), HomeTiles.MESSAGES)
        assertEquals(HomeTiles.DEFAULT.filter { it != HomeTiles.MESSAGES }, hidden.order)
        assertEquals(setOf(HomeTiles.MESSAGES), hidden.hidden)
        val shown = HomeTiles.show(hidden, HomeTiles.MESSAGES)
        assertEquals(
            HomeTiles.DEFAULT.filter { it != HomeTiles.MESSAGES } + HomeTiles.MESSAGES,
            shown.order,
        )
        assertEquals(emptySet(), shown.hidden)
    }

    @Test
    fun moveSwapsNeighborsAndStopsAtTheEnds() {
        val order = HomeTiles.DEFAULT
        assertEquals(
            listOf(HomeTiles.MESSAGES, HomeTiles.PHONE) + HomeTiles.DEFAULT.drop(2),
            HomeTiles.move(order, HomeTiles.PHONE, up = false),
        )
        assertEquals(order, HomeTiles.move(order, HomeTiles.PHONE, up = true))
        assertEquals(order, HomeTiles.move(order, HomeTiles.HELP, up = false))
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
        assertEquals(setOf(calendar) + HomeTiles.OPTIONAL, hidden.hidden)
    }

    @Test
    fun anAppThatIsNoLongerAllowedLeavesTheLayout() {
        val calendar = HomeTiles.appId("com.google.android.calendar")
        val stored = StoredHomeTiles(order = HomeTiles.DEFAULT + calendar, hidden = setOf(calendar))
        val cleared = HomeTiles.reconcile(stored, emptySet())
        assertEquals(HomeTiles.DEFAULT, cleared.order)
        assertEquals(HomeTiles.OPTIONAL.toSet(), cleared.hidden)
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
    fun aNarrowScreenSendsTheExtraFixedIconBackToAPage() {
        var layout = HomeTiles.reconcile(StoredHomeTiles(), emptySet())
        listOf(HomeTiles.MESSAGES, HomeTiles.CAMERA, HomeTiles.PHOTOS, HomeTiles.FAMILY).forEach { id ->
            layout = HomeTiles.applyDrop(layout, id, ClassicDrop.Pin)
        }
        val (pages, dock) = HomeTiles.fitDock(layout.pages, layout.pinned, 3)
        assertEquals(listOf(HomeTiles.MESSAGES, HomeTiles.CAMERA, HomeTiles.PHOTOS), dock)
        assertEquals(HomeTiles.FAMILY, pages.last().last())
        assertEquals(4, layout.pinned.size)
    }

    @Test
    fun theDockGetsItsIconsBackWhenTheTextShrinks() {
        var layout = HomeTiles.reconcile(StoredHomeTiles(), emptySet())
        listOf(HomeTiles.MESSAGES, HomeTiles.PHOTOS).forEach { id ->
            layout = HomeTiles.applyDrop(layout, id, ClassicDrop.Pin)
        }
        val (bigPages, bigDock) = HomeTiles.fitDock(layout.pages, layout.pinned, 1)
        assertEquals(1, bigDock.size)
        assertEquals(layout.pages.flatten().size + 1, bigPages.flatten().size)
        val (pages, dock) = HomeTiles.fitDock(layout.pages, layout.pinned, 4)
        assertEquals(layout.pinned, dock)
        assertEquals(layout.pages, pages)
    }

    @Test
    fun theFixedRowStopsAtFourAndAnIconCanMoveToAnotherScreen() {
        var layout = HomeTiles.reconcile(StoredHomeTiles(), emptySet())
        listOf(HomeTiles.MESSAGES, HomeTiles.CAMERA, HomeTiles.PHOTOS, HomeTiles.FAMILY).forEach { id ->
            layout = HomeTiles.applyDrop(layout, id, ClassicDrop.Pin)
        }
        assertEquals(FixedLayout.LINE_4.capacity, layout.pinned.size)
        val calendar = HomeTiles.appId("com.google.android.calendar")
        layout =
            HomeTiles.reconcile(
                layout.copy(order = layout.order + calendar, pages = layout.pages),
                setOf("com.google.android.calendar"),
            )
        val still = HomeTiles.applyDrop(layout, calendar, ClassicDrop.Pin)
        assertEquals(false, calendar in still.pinned)
        val added = HomeTiles.addPage(layout)
        val moved = HomeTiles.applyDrop(added, HomeTiles.PHONE, ClassicDrop.End(1))
        assertEquals(listOf(HomeTiles.PHONE), moved.pages[1])
        assertEquals(false, HomeTiles.PHONE in moved.pages[0])
    }

    @Test
    fun holdingTheScreenAddsAPageAfterThisOneAndRemovingItKeepsTheIcons() {
        val start = HomeTiles.reconcile(StoredHomeTiles(), emptySet())
        val added = HomeTiles.addPageAfter(start, 0)
        assertEquals(2, added.pageCount)
        assertEquals(emptyList(), added.pages[1])
        val withCamera = HomeTiles.applyDrop(added, HomeTiles.CAMERA, ClassicDrop.End(1))
        val removed = HomeTiles.removePage(withCamera, 1)
        assertEquals(1, removed.pageCount)
        assertEquals(true, HomeTiles.CAMERA in removed.pages[0])
    }

    @Test
    fun aScreenDisappearsWhenItsLastIconLeaves() {
        val start = HomeTiles.addPage(HomeTiles.reconcile(StoredHomeTiles(), emptySet()))
        val moved = HomeTiles.applyDrop(start, HomeTiles.CAMERA, ClassicDrop.End(1))
        val kept = HomeTiles.removeEmptiedPages(start, moved)
        assertEquals(2, kept.pageCount)
        val back = HomeTiles.applyDrop(kept, HomeTiles.CAMERA, ClassicDrop.End(0))
        val gone = HomeTiles.removeEmptiedPages(kept, back)
        assertEquals(1, gone.pageCount)
        assertEquals(true, HomeTiles.CAMERA in gone.pages[0])
    }

    @Test
    fun twoRowsOfFourHoldEightAndASmallerChoiceReturnsTheRest() {
        val packages = (1..8).map { "com.example.app$it" }.toSet()
        var layout = HomeTiles.reconcile(StoredHomeTiles(), packages, FixedLayout.GRID_4.capacity)
        packages.forEach { packageName ->
            layout =
                HomeTiles.applyDrop(
                    layout,
                    HomeTiles.appId(packageName),
                    ClassicDrop.Pin,
                    FixedLayout.GRID_4.capacity,
                )
        }
        assertEquals(8, layout.pinned.size)
        val smaller = HomeTiles.reconcile(layout, packages, FixedLayout.LINE_4.capacity)
        assertEquals(layout.pinned.take(4), smaller.pinned)
        assertEquals(true, layout.pinned.drop(4).all { it in smaller.pages.flatten() })
    }

    @Test
    fun anOldTwoColumnFixedChoiceBecomesRows() {
        assertEquals(FixedLayout.LINE_4, FixedLayout.fromName("LINE_2"))
        assertEquals(FixedLayout.GRID_4, FixedLayout.fromName("GRID_2"))
        assertEquals(FixedLayout.GRID_4, FixedLayout.fromName("GRID_4"))
        assertEquals(FixedLayout.LINE_4, FixedLayout.fromName(null))
    }

    @Test
    fun aSavedScreenChoiceIsAColumnCount() {
        assertEquals(PageColumns.FOUR, PageColumns.fromStored(null))
        assertEquals(4, PageColumns.fromStored("GRID_4").count)
        assertEquals(4, PageColumns.fromStored("LINE_4").count)
        assertEquals(2, PageColumns.fromStored("GRID_2").count)
        assertEquals(2, PageColumns.fromStored("LINE_2").count)
        assertEquals(3, PageColumns.fromStored("THREE").count)
        assertEquals(1, PageColumns.fromStored("ONE").count)
    }

    @Test
    fun aScreenOpenedDuringADragGoesAwayWhenTheIconLandsOnTheDock() {
        val start = HomeTiles.reconcile(StoredHomeTiles(), emptySet())
        val spawned = HomeTiles.addPage(start)
        val pinned = HomeTiles.applyDrop(spawned, HomeTiles.PHONE, ClassicDrop.Pin)
        val settled = HomeTiles.removeEmptiedPages(spawned, pinned)
        val cleaned = HomeTiles.withoutEmptyTail(settled)
        assertEquals(true, HomeTiles.PHONE in cleaned.pinned)
        assertEquals(1, cleaned.pageCount)
        assertEquals(false, cleaned.pages.any { HomeTiles.PHONE in it })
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

    @Test
    fun theFingerInTheFixedBandPinsTheIcon() {
        val page =
            ClassicSlot(
                id = HomeTiles.PHONE,
                left = 0f,
                top = 0f,
                right = 40f,
                bottom = 40f,
                pinned = false,
            )
        val zone =
            ClassicSlot(
                id = "pinned-zone",
                left = 0f,
                top = 80f,
                right = 120f,
                bottom = 160f,
                pinned = true,
            )
        assertEquals(
            ClassicDrop.Pin,
            HomeTiles.resolveDrop(60f, 120f, 0, HomeTiles.MESSAGES, listOf(page), zone),
        )
    }

    @Test
    fun theFixedBandWinsWhenTheDraggedSlotStillCoversIt() {
        val own =
            ClassicSlot(
                id = HomeTiles.PHONE,
                left = 0f,
                top = 80f,
                right = 120f,
                bottom = 160f,
                pinned = false,
            )
        val zone =
            ClassicSlot(
                id = "pinned-zone",
                left = 0f,
                top = 80f,
                right = 120f,
                bottom = 160f,
                pinned = true,
            )
        assertEquals(
            ClassicDrop.Pin,
            HomeTiles.resolveDrop(60f, 120f, 1, HomeTiles.PHONE, listOf(own), zone),
        )
    }

    @Test
    fun theFingerOnAFixedIconInsertsBeforeIt() {
        val pinnedIcon =
            ClassicSlot(
                id = HomeTiles.CAMERA,
                left = 0f,
                top = 80f,
                right = 40f,
                bottom = 160f,
                pinned = true,
            )
        val zone =
            ClassicSlot(
                id = "pinned-zone",
                left = 0f,
                top = 80f,
                right = 120f,
                bottom = 160f,
                pinned = true,
            )
        assertEquals(
            ClassicDrop.BeforePinned(HomeTiles.CAMERA),
            HomeTiles.resolveDrop(20f, 100f, 0, HomeTiles.MESSAGES, listOf(pinnedIcon), zone),
        )
    }

    @Test
    fun aNewInstallStartsWithoutDeliveryAndStorage() {
        val layout = HomeTiles.reconcile(HomeTiles.keepAfterUpdate(StoredHomeTiles(), updated = false), emptySet())
        assertEquals(false, HomeTiles.DELIVERY in layout.order)
        assertEquals(false, HomeTiles.STORAGE in layout.order)
        assertEquals(true, HomeTiles.SOS in layout.order, "Necesito ayuda stays on the factory home")
    }

    @Test
    fun anUpdateKeepsDeliveryAndStorageWhereTheyWere() {
        val untouched = HomeTiles.reconcile(HomeTiles.keepAfterUpdate(StoredHomeTiles(), updated = true), emptySet())
        assertEquals(true, HomeTiles.DELIVERY in untouched.order)
        assertEquals(true, HomeTiles.STORAGE in untouched.order)
        val hid =
            StoredHomeTiles(order = listOf(HomeTiles.PHONE, HomeTiles.STORAGE), hidden = setOf(HomeTiles.DELIVERY))
        val kept = HomeTiles.reconcile(HomeTiles.keepAfterUpdate(hid, updated = true), emptySet())
        assertEquals(false, HomeTiles.DELIVERY in kept.order, "what the helper hid stays hidden")
        assertEquals(true, HomeTiles.STORAGE in kept.order)
    }

    @Test
    fun aFullPageSendsItsLastIconToTheStartOfTheNext() {
        val full = listOf("photos", "family", "sos", "delivery", "storage", "help", "camera", "app:a", "app:b", "news")
        val one = StoredHomeTiles(order = full, pageCount = 1, pages = listOf(full))
        val spilled = HomeTiles.spill(one, page = 0)
        assertEquals(2, spilled.pageCount, "a new page when there is none")
        assertEquals(full.dropLast(1), spilled.pages[0])
        assertEquals(listOf("news"), spilled.pages[1])
        // With a next page already there, it goes first on it, ahead of what was there.
        val two = StoredHomeTiles(order = full + "torch", pageCount = 2, pages = listOf(full, listOf("torch")))
        assertEquals(listOf("news", "torch"), HomeTiles.spill(two, page = 0).pages[1])
    }

    @Test
    fun aLonePageIconOrTheLastPageAllowedStaysPut() {
        val lone = StoredHomeTiles(order = listOf("news"), pageCount = 1, pages = listOf(listOf("news")))
        assertEquals(lone.pages, HomeTiles.spill(lone, page = 0).pages)
        val pages = List(HomeTiles.MAX_PAGES) { listOf("a$it", "b$it") }
        val atLimit = StoredHomeTiles(order = pages.flatten(), pageCount = pages.size, pages = pages)
        assertEquals(atLimit.pages, HomeTiles.spill(atLimit, page = HomeTiles.MAX_PAGES - 1).pages)
    }
}
