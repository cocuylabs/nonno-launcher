package xyz.cocuylabs.nonno.home

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class GridColumnsTest {
    @Test
    fun columnsFollowTheWidthTheScaleAndTheLongestName() {
        val expected =
            mapOf(
                Triple(1f, 320f, "Phone") to 4,
                Triple(1f, 320f, "Messages") to 3,
                Triple(1f, 320f, "Fotografias") to 2,
                Triple(1f, 320f, "Configurações") to 2,
                Triple(1f, 360f, "Phone") to 4,
                Triple(1f, 360f, "Messages") to 4,
                Triple(1f, 360f, "Fotografias") to 3,
                Triple(1f, 360f, "Configurações") to 2,
                Triple(1f, 411f, "Phone") to 4,
                Triple(1f, 411f, "Messages") to 4,
                Triple(1f, 411f, "Fotografias") to 3,
                Triple(1f, 411f, "Configurações") to 2,
                Triple(1.5f, 320f, "Phone") to 3,
                Triple(1.5f, 320f, "Messages") to 2,
                Triple(1.5f, 320f, "Fotografias") to 1,
                Triple(1.5f, 320f, "Configurações") to 1,
                Triple(1.5f, 360f, "Phone") to 4,
                Triple(1.5f, 360f, "Messages") to 2,
                Triple(1.5f, 360f, "Fotografias") to 2,
                Triple(1.5f, 360f, "Configurações") to 1,
                Triple(1.5f, 411f, "Phone") to 4,
                Triple(1.5f, 411f, "Messages") to 3,
                Triple(1.5f, 411f, "Fotografias") to 2,
                Triple(1.5f, 411f, "Configurações") to 2,
                Triple(2f, 320f, "Phone") to 2,
                Triple(2f, 320f, "Messages") to 1,
                Triple(2f, 320f, "Fotografias") to 1,
                Triple(2f, 320f, "Configurações") to 1,
                Triple(2f, 360f, "Phone") to 3,
                Triple(2f, 360f, "Messages") to 2,
                Triple(2f, 360f, "Fotografias") to 1,
                Triple(2f, 360f, "Configurações") to 1,
                Triple(2f, 411f, "Phone") to 3,
                Triple(2f, 411f, "Messages") to 2,
                Triple(2f, 411f, "Fotografias") to 1,
                Triple(2f, 411f, "Configurações") to 1,
            )
        expected.forEach { (key, columns) ->
            val (scale, width, name) = key
            assertEquals(
                columns,
                visibleColumns(width, scale, chosenColumns = 4, names = listOf(name)),
                "$name at ${width.toInt()}dp and scale $scale",
            )
        }
    }

    @Test
    fun theHelperChoiceIsTheCeiling() {
        assertEquals(2, visibleColumns(411f, fontScale = 1f, chosenColumns = 2, names = listOf("Phone")))
        assertEquals(4, visibleColumns(411f, fontScale = 1f, chosenColumns = 4, names = listOf("Phone", "Messages")))
        assertEquals(
            4,
            visibleColumns(363f, fontScale = 1f, chosenColumns = 4, names = listOf("Messages", "Phone", "Photos")),
        )
    }

    @Test
    fun twoWordsUseTwoLinesAndASingleWordIsNeverSplit() {
        assertTrue(nameFits("Phone space", textWidthDp = 74f, fontScale = 1f))
        assertEquals(
            false,
            nameFits("Messages", textWidthDp = 74f, fontScale = 1f),
        )
        assertEquals(
            3,
            visibleColumns(360f, fontScale = 2f, chosenColumns = 4, names = listOf("I need help")),
        )
    }

    @Test
    fun theIconShrinksTo48BeforeAColumnIsDropped() {
        assertEquals(64f, iconSizeDp(80f))
        assertEquals(50f, iconSizeDp(50f))
        assertEquals(48f, iconSizeDp(40f))
        val narrow = visibleColumns(200f, fontScale = 1f, chosenColumns = 4, names = listOf("A"))
        assertEquals(3, narrow)
        assertTrue(cellWidthDp(200f, narrow) >= ICON_MIN_DP)
    }

    @Test
    fun aMeasuredWordWiderThanTheGuessDropsAColumn() {
        val guessed =
            visibleColumns(availableWidthDp = 363f, fontScale = 1f, chosenColumns = 4, names = listOf("Messages"))
        val measured =
            visibleColumns(
                availableWidthDp = 363f,
                fontScale = 1f,
                chosenColumns = 4,
                names = listOf("Messages"),
                wordWidthDp = { word -> word.length * 20f * 0.56f },
            )
        assertEquals(4, guessed)
        assertEquals(3, measured)
    }
}
