package xyz.cocuylabs.nonno.medicine

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardCapitalization
import kotlinx.coroutines.delay
import xyz.cocuylabs.nonno.R
import xyz.cocuylabs.nonno.ui.ActionRow
import xyz.cocuylabs.nonno.ui.ConfirmRemove
import xyz.cocuylabs.nonno.ui.DisclaimerNote
import xyz.cocuylabs.nonno.ui.HeaderNotice
import xyz.cocuylabs.nonno.ui.InfoNote
import xyz.cocuylabs.nonno.ui.NonnoForm
import xyz.cocuylabs.nonno.ui.NonnoScreen
import xyz.cocuylabs.nonno.ui.OptionGroup
import xyz.cocuylabs.nonno.ui.ScreenHeader
import xyz.cocuylabs.nonno.ui.SwitchRow
import xyz.cocuylabs.nonno.ui.WideButton
import xyz.cocuylabs.nonno.ui.features.HeaderSlot
import xyz.cocuylabs.nonno.ui.theme.MinTouchTarget
import xyz.cocuylabs.nonno.ui.theme.NonnoType
import xyz.cocuylabs.nonno.ui.theme.Space
import java.time.DayOfWeek
import java.time.LocalTime
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle
import java.time.format.TextStyle

/** The common times the helper picks from; one screen, no clock picker (plan 010, «Agregar»). */
internal val MEDICINE_HOURS = listOf(7, 8, 12, 14, 18, 20, 22)

/** Now, again at every new minute, so a reminder appears and leaves on time while the home screen is open. */
@Composable
internal fun rememberMinute(): ZonedDateTime {
    val now by produceState(ZonedDateTime.now()) {
        while (true) {
            val current = ZonedDateTime.now()
            value = current
            delay((60 - current.second) * 1000L)
        }
    }
    return now
}

/** The Dynamic Header notice for the earliest dose due now, priority 3 (`INTEGRATION.md` §1), with «Ya la tomé». */
@Composable
internal fun medicineNotice(
    store: MedicineStore,
    now: ZonedDateTime,
    medicines: List<Medicine>,
    taken: Set<String>,
): HeaderNotice? {
    val dose = MedicineSchedule.due(medicines, now, taken).firstOrNull() ?: return null
    return HeaderNotice(
        HeaderSlot.MEDICINE,
        stringResource(R.string.medicine_due, dose.medicine.name),
        null,
        R.drawable.ic_tile_medicine,
        action = stringResource(R.string.medicine_taken),
        onClick = { store.markTaken(dose) },
    )
}

@Composable
internal fun medicineTime(minute: Int): String {
    val locale = LocalConfiguration.current.locales[0]
    return LocalTime
        .of(
            minute / 60,
            minute % 60,
        ).format(DateTimeFormatter.ofLocalizedTime(FormatStyle.SHORT).withLocale(locale))
}

@Composable
private fun daysText(days: Set<DayOfWeek>): String {
    if (days.isEmpty()) return stringResource(R.string.medicine_every_day)
    val locale = LocalConfiguration.current.locales[0]
    return days.sorted().joinToString(", ") { it.getDisplayName(TextStyle.FULL, locale) }
}

/** The helper's list, behind the PIN (D2). */
@Composable
internal fun MedicinesScreen(
    medicines: List<Medicine>,
    onAdd: () -> Unit,
    onRemove: (String) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    NonnoScreen(modifier, onBack = onBack) {
        ScreenHeader(stringResource(R.string.medicines_title))
        InfoNote(explanation = stringResource(R.string.medicines_body))
        DisclaimerNote(stringResource(R.string.medicines_limit))
        if (medicines.isEmpty()) Text(stringResource(R.string.medicines_empty), style = NonnoType.body)
        medicines.forEach { medicine ->
            OptionGroup {
                Text(medicine.name, style = NonnoType.label)
                Text(
                    medicine.minutes.map { medicineTime(it) }.joinToString(" · ") + " — " + daysText(medicine.days),
                    style = NonnoType.help,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                ConfirmRemove(
                    stringResource(R.string.medicines_remove, medicine.name),
                    stringResource(R.string.medicines_remove_question, medicine.name),
                ) { onRemove(medicine.id) }
            }
        }
        if (medicines.size < MedicineSchedule.MAX) ActionRow(stringResource(R.string.medicines_add), onAdd)
    }
}

@Composable
internal fun MedicineAddScreen(
    onSave: (String, List<Int>, Set<DayOfWeek>) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var name by rememberSaveable { mutableStateOf("") }
    var hours by rememberSaveable { mutableStateOf(listOf<Int>()) }
    var everyDay by rememberSaveable { mutableStateOf(true) }
    var days by rememberSaveable { mutableStateOf(listOf<Int>()) }
    val ready = name.isNotBlank() && hours.isNotEmpty() && (everyDay || days.isNotEmpty())
    NonnoForm(
        modifier = modifier,
        onBack = onBack,
        bottom = {
            WideButton(stringResource(R.string.medicines_save), {
                onSave(name, hours.map { it * 60 }, if (everyDay) emptySet() else days.map { DayOfWeek.of(it) }.toSet())
            }, enabled = ready)
        },
    ) {
        ScreenHeader(stringResource(R.string.medicines_add))
        Text(stringResource(R.string.medicines_name_hint), style = NonnoType.body)
        OutlinedTextField(
            value = name,
            onValueChange = { name = it.take(MedicineSchedule.NAME_MAX) },
            modifier = Modifier.fillMaxWidth().heightIn(min = MinTouchTarget),
            textStyle = MaterialTheme.typography.bodyLarge,
            keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.None),
            singleLine = true,
        )
        Text(stringResource(R.string.medicines_when), style = NonnoType.label)
        OptionGroup {
            MEDICINE_HOURS.forEach { hour ->
                SwitchRow(
                    medicineTime(hour * 60),
                    hour in hours,
                    { on -> hours = if (on) hours + hour else hours - hour },
                )
            }
        }
        Text(stringResource(R.string.medicines_days), style = NonnoType.label)
        OptionGroup {
            SwitchRow(stringResource(R.string.medicine_every_day), everyDay, { everyDay = it })
            if (!everyDay) {
                Column(verticalArrangement = Arrangement.spacedBy(Space.xxs)) {
                    val locale = LocalConfiguration.current.locales[0]
                    DayOfWeek.entries.forEach { day ->
                        SwitchRow(
                            day.getDisplayName(TextStyle.FULL, locale),
                            day.value in days,
                            { on -> days = if (on) days + day.value else days - day.value },
                        )
                    }
                }
            }
        }
    }
}
