package xyz.cocuylabs.nonno.ui.features

import xyz.cocuylabs.nonno.R
import java.io.File
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import kotlin.test.fail

/**
 * Plan 018: the catalog keeps every feature in its own place, and `docs/FEATURES.md` is the map JC reads.
 * When the map in the repo does not match the catalog, the test writes the new one and fails, so the diff
 * shows any feature that moved.
 */
class FeatureCatalogTest {
    private val features = FeatureCatalog.features

    @Test
    fun idsAreUnique() {
        assertEquals(features.size, features.map { it.id }.toSet().size, "duplicate feature id")
    }

    @Test
    fun noTwoFeaturesShareAPlaceInSettings() {
        val clashes = features.groupBy { it.page to it.order }.filterValues { it.size > 1 }
        assertTrue(clashes.isEmpty(), "same page and position: ${clashes.values.map { list -> list.map { it.id } }}")
    }

    @Test
    fun theHomeBandNeverHasTwoNoticesAtOnePriority() {
        val banners = features.flatMap { f -> f.places.filterIsInstance<HomePlace.Header>().map { it.slot to f.id } }
        val clashes = banners.groupBy({ it.first }, { it.second }).filterValues { it.size > 1 }
        assertTrue(clashes.isEmpty(), "two features on one band slot: $clashes")
    }

    @Test
    fun aHomeButtonBelongsToOneFeature() {
        val buttons =
            features.flatMap { f ->
                f.places.mapNotNull {
                    when (it) {
                        is HomePlace.Tile -> it.tileId to f.id
                        is HomePlace.QuietRow -> it.tileId to f.id
                        else -> null
                    }
                }
            }
        val clashes = buttons.groupBy({ it.first }, { it.second }).filterValues { it.toSet().size > 1 }
        assertTrue(clashes.isEmpty(), "one home button claimed twice: $clashes")
    }

    @Test
    fun undoingNeverNeedsThePurchase() {
        // Plan 020, D3: accepting a number again, removing an app, unpairing, removing the photo and changing
        // the PIN stay free after the trial.
        val undo =
            setOf(
                FeatureCatalog.SILENCED_NUMBERS,
                FeatureCatalog.NEW_APPS,
                FeatureCatalog.ALLOWED_APPS,
                FeatureCatalog.PAIRING,
                FeatureCatalog.PHOTO,
                FeatureCatalog.PIN,
                FeatureCatalog.HOME_TILES,
            )
        val locked = features.filter { it.id in undo && it.afterTrial == AfterTrial.LOCKED }.map { it.id }
        assertEquals(emptyList(), locked)
    }

    @Test
    fun aChoiceStartsOnOneOfItsOptions() {
        features.forEach { f ->
            val control = f.control
            if (control is FeatureControl.Choice) {
                assertTrue(control.defaultIndex in control.options.indices, "${f.id} default is not an option")
            }
        }
    }

    @Test
    fun everyTextExistsInTheThreeLanguages() {
        val names = stringNames()
        val ids =
            features.flatMap { f ->
                listOfNotNull(f.title, f.explanation, f.short, f.example, f.limit) +
                    when (val c = f.control) {
                        is FeatureControl.Choice -> c.options.map { it.label }
                        else -> emptyList()
                    }
            } + SettingsPage.entries.map { it.title }
        val missing =
            LOCALES.flatMap { locale ->
                val keys = keysIn(locale)
                ids.map { names.getValue(it) }.filter { it !in keys }.map { "$locale/$it" }
            }
        assertEquals(emptyList(), missing.distinct())
    }

    @Test
    fun theMapInTheRepoMatchesTheCatalog() {
        val file = docsFile()
        val text = file.readText()
        val start = text.indexOf(BEGIN)
        val end = text.indexOf(END)
        if (start < 0 || end < 0) fail("docs/FEATURES.md lost its generated markers")
        val wanted = BEGIN + "\n" + render() + END
        val current = text.substring(start, end + END.length)
        if (current != wanted) {
            file.writeText(text.substring(0, start) + wanted + text.substring(end + END.length))
            fail("docs/FEATURES.md was out of date. It has been rewritten from the catalog: review and commit it.")
        }
    }

    private fun render(): String {
        val es = keyValues("values-es")
        val names = stringNames()

        fun text(id: Int?): String = id?.let { es[names.getValue(it)] }.orEmpty()

        val out = StringBuilder()
        out.appendLine()
        out.appendLine("### El Dynamic Header")
        out.appendLine()
        out.appendLine("Una sola a la vez; gana la de número menor (`HeaderSlot`).")
        out.appendLine()
        out.appendLine("| Prioridad | Aviso | Función |")
        out.appendLine("| --- | --- | --- |")
        HeaderSlot.entries.forEach { slot ->
            val owner = features.firstOrNull { f -> f.places.any { it == HomePlace.Header(slot) } }
            out.appendLine(
                "| ${slot.ordinal + 1} | `${slot.name}` | ${owner?.docName ?: "— (reservada por su plan)"} |",
            )
        }
        out.appendLine()
        out.appendLine("### Ajustes, por página")
        out.appendLine()
        out.appendLine(
            "| Página | Posición | Función | Control | En el inicio | Valor por defecto | Al vencer la prueba |",
        )
        out.appendLine("| --- | --- | --- | --- | --- | --- | --- |")
        SettingsPage.entries.forEach { page ->
            FeatureCatalog.on(page).forEach { f ->
                val control =
                    when (val c = f.control) {
                        is FeatureControl.Switch -> {
                            "Interruptor, con «Así se ve»"
                        }

                        is FeatureControl.Choice -> {
                            c.options.joinToString(", ") { it.docLabel ?: text(it.label) } +
                                ", con «Así se ve»"
                        }

                        FeatureControl.Screen -> {
                            "Pantalla o lista"
                        }
                    }
                val home = f.places.joinToString(", ") { place(it) }.ifEmpty { "—" }
                out.appendLine(
                    "| ${text(page.title)} | ${f.order} | ${f.docName} | $control | $home | ${f.defaultNote} |",
                )
            }
        }
        out.appendLine()
        return out.toString()
    }

    private fun afterTrial(a: AfterTrial): String =
        when (a) {
            AfterTrial.LOCKED -> "Cambiarlo pide la compra"
            AfterTrial.MIXED -> "Cambiar pide la compra; deshacer, no"
            AfterTrial.FREE -> "Libre"
        }

    private fun place(p: HomePlace): String =
        when (p) {
            is HomePlace.Tile -> "Botón `${p.tileId}`"
            is HomePlace.QuietRow -> "Fila tranquila `${p.tileId}`"
            is HomePlace.Header -> "Dynamic Header `${p.slot.name}`"
            HomePlace.Clock -> "Reloj"
        }

    private fun stringNames(): Map<Int, String> = R.string::class.java.fields.associate { it.getInt(null) to it.name }

    private fun keysIn(locale: String): Set<String> = keyValues(locale).keys

    private fun keyValues(locale: String): Map<String, String> {
        val xml = resFile("$locale/strings.xml").readText()
        return Regex("""<string name="([^"]+)"[^>]*>(.*?)</string>""", RegexOption.DOT_MATCHES_ALL)
            .findAll(xml)
            .associate { it.groupValues[1] to it.groupValues[2].replace("\\'", "'").trim() }
    }

    private fun resFile(path: String): File =
        listOf(File("src/main/res/$path"), File("app/src/main/res/$path")).firstOrNull { it.exists() }
            ?: fail("cannot find res/$path from ${File(".").absolutePath}")

    private fun docsFile(): File =
        listOf(File("../docs/FEATURES.md"), File("docs/FEATURES.md")).firstOrNull { it.exists() }
            ?: fail("cannot find docs/FEATURES.md from ${File(".").absolutePath}")

    private companion object {
        val LOCALES = listOf("values", "values-es", "values-pt-rBR")
        const val BEGIN = "<!-- Generado por FeatureCatalogTest: no editar a mano. -->"
        const val END = "<!-- Fin de lo generado. -->"
    }
}
