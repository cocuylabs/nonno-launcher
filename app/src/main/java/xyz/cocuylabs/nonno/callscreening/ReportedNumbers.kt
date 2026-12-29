package xyz.cocuylabs.nonno.callscreening

import android.content.Context
import android.util.Log
import xyz.cocuylabs.nonno.R

/**
 * Numbers reported to the FTC for unwanted calls (plan 013): 3 reports or more from 2 states or more in the last
 * month, rebuilt by `scripts/ftc-numbers.py` and shipped inside the APK, with no internet. The FTC does not verify
 * reports, so a number here only warns ([CallRiskScorer.quietLevel]), and only on a phone in the US: elsewhere the
 * list says nothing about who calls (JC, 2026-12-29).
 */
internal object ReportedNumbers {
    const val REGION = "US"
    private const val NANP_DIGITS = 10
    private const val TAG = "NonnoReported"

    @Volatile private var cache: LongArray? = null

    fun appliesTo(region: String?): Boolean = region == REGION

    /** A North American number as its 10 digits, from «+1 202 555 0147», «12025550147» or «2025550147». */
    fun key(number: String?): Long? {
        val digits = number.orEmpty().filter { it.isDigit() }
        val national = if (digits.length == NANP_DIGITS + 1 && digits.first() == '1') digits.drop(1) else digits
        if (national.length != NANP_DIGITS) return null
        // An area code and an exchange never start with 0 or 1.
        if (national[0] < '2' || national[3] < '2') return null
        return national.toLongOrNull()
    }

    /** The list file: one number per line, «#» lines are notes. Sorted, so a lookup is a binary search. */
    fun parse(lines: Sequence<String>): LongArray =
        lines
            .filter { it.firstOrNull()?.isDigit() == true }
            .mapNotNull { key(it.substringBefore(',')) }
            .toList()
            .toLongArray()
            .also { it.sort() }

    fun listed(
        sorted: LongArray,
        number: String?,
    ): Boolean = key(number)?.let { sorted.binarySearch(it) >= 0 } ?: false

    /** False on any error: a list that fails to load never changes how a call rings (rule 6). */
    fun isReported(
        context: Context,
        number: String?,
    ): Boolean {
        val list =
            cache ?: runCatching { load(context) }
                .onFailure { Log.i(TAG, "list not loaded: ${it.javaClass.simpleName}") }
                .getOrNull()
                ?.also { cache = it }
                ?: return false
        return listed(list, number)
    }

    private fun load(context: Context): LongArray =
        context.resources
            .openRawResource(R.raw.ftc_numbers)
            .bufferedReader()
            .useLines { parse(it) }
}
