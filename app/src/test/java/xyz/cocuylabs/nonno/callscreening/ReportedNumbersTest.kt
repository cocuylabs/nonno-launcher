package xyz.cocuylabs.nonno.callscreening

import java.io.File
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class ReportedNumbersTest {
    @Test
    fun aNorthAmericanNumberReadsTheSameInAnyForm() {
        assertEquals(2025550147L, ReportedNumbers.key("+1 202 555 0147"))
        assertEquals(2025550147L, ReportedNumbers.key("12025550147"))
        assertEquals(2025550147L, ReportedNumbers.key("(202) 555-0147"))
    }

    @Test
    fun anythingElseHasNoKey() {
        assertNull(ReportedNumbers.key(null))
        assertNull(ReportedNumbers.key("911"))
        assertNull(ReportedNumbers.key("+44 20 7946 0958"))
        // An area code or an exchange that starts with 0 or 1 is not a real number.
        assertNull(ReportedNumbers.key("1025550147"))
        assertNull(ReportedNumbers.key("2021550147"))
    }

    @Test
    fun onlyAPhoneInTheUsUsesTheList() {
        assertTrue(ReportedNumbers.appliesTo("US"))
        assertFalse(ReportedNumbers.appliesTo("CL"))
        assertFalse(ReportedNumbers.appliesTo(null))
    }

    @Test
    fun theListIgnoresNotesAndFindsANumber() {
        val list = ReportedNumbers.parse(sequenceOf("# note", "3055550100", "2025550147,4,3", "", "not a number"))
        assertEquals(2, list.size)
        assertTrue(ReportedNumbers.listed(list, "+1 202 555 0147"))
        assertFalse(ReportedNumbers.listed(list, "+1 202 555 0148"))
        assertFalse(ReportedNumbers.listed(list, null))
    }

    @Test
    fun theShippedListIsWellFormed() {
        // A broken rebuild must fail here, not reach a phone.
        val lines = File(SHIPPED).readLines()
        val numbers = lines.filter { it.isNotEmpty() && !it.startsWith("#") }
        assertTrue(numbers.size in MIN_SIZE..MAX_SIZE, "the list has ${numbers.size} numbers")
        assertTrue(numbers.all { ReportedNumbers.key(it)?.toString() == it }, "every line is 10 plain digits")
        assertEquals(numbers.sorted(), numbers, "sorted")
        assertEquals(numbers.size, numbers.toSet().size, "no repeats")
        assertTrue(lines.first().startsWith("#"), "it says where it comes from")
    }

    private companion object {
        const val SHIPPED = "src/main/res/raw/ftc_numbers.txt"
        const val MIN_SIZE = 500
        const val MAX_SIZE = 200_000
    }
}
