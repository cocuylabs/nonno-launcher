package xyz.cocuylabs.nonno.apps

import java.io.File
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class RecommendedAppsTest {
    @Test
    fun everyAppHasItsSourcesInTheDoc() {
        // The doc is where each reason's facts, sources and dates live (plan 027, D1).
        val doc = File(DOC).readText()
        RecommendedApps.ALL.forEach { app ->
            assertTrue("`${app.packageName}`" in doc, "${app.packageName} has its entry in $DOC")
        }
        assertEquals(
            RecommendedApps.ALL.size,
            RecommendedApps.ALL
                .map { it.packageName }
                .toSet()
                .size,
            "no repeats",
        )
    }

    @Test
    fun noReasonCallsAnAppSafe() {
        // Rule 11: facts with a source, never a promise. Checked in the three languages.
        val unsafe = Regex("""\b(safe|segur[ao]s?|sicher)\b""", RegexOption.IGNORE_CASE)
        listOf("values", "values-es", "values-pt-rBR").forEach { folder ->
            val xml = File("src/main/res/$folder/strings.xml").readText()
            Regex("""<string name="rec_[a-z_]+_why">(.*?)</string>""").findAll(xml).forEach { reason ->
                assertFalse(unsafe.containsMatchIn(reason.groupValues[1]), "$folder: ${reason.groupValues[1]}")
            }
        }
    }

    private companion object {
        const val DOC = "../docs/APPS-RECOMENDADAS.md"
    }
}
