package xyz.cocuylabs.nonno.medicine

import android.content.Context
import androidx.core.content.edit
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.time.LocalDate
import java.util.UUID

/** Medicine reminders and today's «Ya la tomé» marks. Health data: only on this phone (D3, rule 10). */
class MedicineStore(
    context: Context,
) {
    private val app = context.applicationContext
    private val prefs = app.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
    private val _medicines = MutableStateFlow(read())
    private val _taken = MutableStateFlow(readTaken())
    val medicines: StateFlow<List<Medicine>> = _medicines.asStateFlow()
    val taken: StateFlow<Set<String>> = _taken.asStateFlow()

    fun add(
        name: String,
        minutes: List<Int>,
        days: Set<java.time.DayOfWeek>,
    ): Boolean {
        val medicine =
            MedicineSchedule.clean(Medicine(UUID.randomUUID().toString(), name, minutes, days)) ?: return false
        if (_medicines.value.size >= MedicineSchedule.MAX) return false
        save(_medicines.value + medicine)
        return true
    }

    fun remove(id: String) = save(_medicines.value.filterNot { it.id == id })

    fun markTaken(dose: Dose) {
        val next = MedicineSchedule.prune(_taken.value + dose.key, LocalDate.now())
        prefs.edit { putStringSet(KEY_TAKEN, next) }
        _taken.value = next
        MedicineNotifier.cancel(app)
    }

    /** True the first time for [dose]: the two alarms of the same reminder notify once. */
    fun markNotified(dose: Dose): Boolean {
        if (prefs.getString(KEY_NOTIFIED, null) == dose.key) return false
        prefs.edit { putString(KEY_NOTIFIED, dose.key) }
        return true
    }

    private fun read(): List<Medicine> =
        runCatching { MedicineSchedule.decode(prefs.getString(KEY_LIST, null)) }.getOrDefault(emptyList())

    private fun readTaken(): Set<String> =
        runCatching {
            MedicineSchedule.prune(prefs.getStringSet(KEY_TAKEN, null).orEmpty().toSet(), LocalDate.now())
        }.getOrDefault(emptySet())

    private fun save(list: List<Medicine>) {
        prefs.edit { putString(KEY_LIST, MedicineSchedule.encode(list)) }
        _medicines.value = list
        MedicineAlarms.scheduleNext(app, list)
    }

    private companion object {
        const val PREFS = "nonno_medicine"
        const val KEY_LIST = "medicines"
        const val KEY_TAKEN = "taken"
        const val KEY_NOTIFIED = "notified"
    }
}
