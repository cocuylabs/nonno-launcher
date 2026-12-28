package xyz.cocuylabs.nonno.checkin

import android.content.res.Resources
import android.text.format.DateFormat
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import xyz.cocuylabs.nonno.R
import xyz.cocuylabs.nonno.ui.HeaderNotice
import xyz.cocuylabs.nonno.ui.features.HeaderSlot
import java.time.LocalTime
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter

/** The prefilled messages. The person opens them and taps Send (D2). */
internal object CheckInMessages {
    fun daily(res: Resources): String = res.getString(R.string.checkin_message)

    /** Counts only: no number ever goes in (D3). */
    fun summary(
        res: Resources,
        counts: WeekCounts,
    ): String =
        res.getString(
            R.string.summary_message,
            res.getQuantityString(R.plurals.summary_unknown, counts.unknownCalls, counts.unknownCalls),
            res.getQuantityString(R.plurals.summary_warned, counts.warnedCalls, counts.warnedCalls),
            res.getQuantityString(R.plurals.summary_quieted, counts.quietedCalls, counts.quietedCalls),
            res.getQuantityString(R.plurals.summary_apps, counts.newApps, counts.newApps),
        )
}

/**
 * The Dynamic Header notice for «Estoy bien», then the weekly summary, with its own priority (`INTEGRATION.md` §1).
 * Only with a paired helper. [onSend] opens the prefilled message.
 */
@Composable
internal fun checkInNotices(
    state: CheckInState,
    paired: Boolean,
    now: ZonedDateTime,
    onDaily: () -> Unit,
    onSummary: () -> Unit,
): List<HeaderNotice> {
    if (!paired) return emptyList()
    val local = now.toLocalDateTime()
    val daily =
        if (CheckInRules.dailyShows(local, state.hour, state.doneOn)) {
            HeaderNotice(
                HeaderSlot.CHECK_IN,
                stringResource(R.string.checkin_question),
                null,
                R.drawable.ic_tile_family,
                action = stringResource(R.string.checkin_send),
                onClick = onDaily,
            )
        } else {
            null
        }
    val summaryHour = CheckInAlarms.hourFor(state)
    val summary =
        if (state.weekly && CheckInRules.summaryShows(local, summaryHour, state.doneWeek)) {
            HeaderNotice(
                HeaderSlot.CHECK_IN,
                stringResource(R.string.summary_question),
                null,
                R.drawable.ic_tile_family,
                action = stringResource(R.string.summary_send),
                onClick = onSummary,
            )
        } else {
            null
        }
    return listOfNotNull(daily, summary)
}

@Composable
internal fun summarySample(): String =
    stringResource(
        R.string.summary_message,
        pluralStringResource(R.plurals.summary_unknown, 3, 3),
        pluralStringResource(R.plurals.summary_warned, 1, 1),
        pluralStringResource(R.plurals.summary_quieted, 1, 1),
        pluralStringResource(R.plurals.summary_apps, 0, 0),
    )

/** [hour]:00 in the phone's own format, 12 or 24 hours. */
@Composable
internal fun hourText(hour: Int): String {
    val locale = LocalConfiguration.current.locales[0]
    val pattern =
        DateFormat.getBestDateTimePattern(
            locale,
            if (DateFormat.is24HourFormat(LocalContext.current)) "Hm" else "hm",
        )
    return LocalTime.of(hour, 0).format(DateTimeFormatter.ofPattern(pattern, locale))
}
