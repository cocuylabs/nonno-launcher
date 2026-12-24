package xyz.cocuylabs.nonno.family

import android.content.Context
import androidx.core.content.edit
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/** A person the helper chose for the Favorites screen (plan 002). The name is kept, so contacts are not needed. */
data class Favorite(
    val e164: String,
    val name: String,
)

internal object FavoriteList {
    /** Plan 002, Abierto: up to 8, so the screen barely scrolls. */
    const val MAX = 8
    const val NAME_MAX = 40

    fun add(
        list: List<Favorite>,
        favorite: Favorite,
    ): List<Favorite> {
        val clean =
            favorite.copy(
                name =
                    favorite.name
                        .replace(Regex("\\s+"), " ")
                        .trim()
                        .take(NAME_MAX),
            )
        if (!clean.e164.startsWith("+") || clean.name.isEmpty()) return list
        val rest = list.filterNot { HelperNumbers.sameDigits(it.e164, clean.e164) }
        return (rest + clean).take(MAX)
    }

    fun move(
        list: List<Favorite>,
        index: Int,
        delta: Int,
    ): List<Favorite> {
        val target = index + delta
        if (index !in list.indices || target !in list.indices) return list
        return list.toMutableList().apply { add(target, removeAt(index)) }
    }

    fun remove(
        list: List<Favorite>,
        e164: String,
    ): List<Favorite> = list.filterNot { it.e164 == e164 }

    fun encode(list: List<Favorite>): String =
        list.joinToString("\n") {
            "${it.e164}\t${it.name.replace('\t', ' ').replace('\n', ' ')}"
        }

    /** A broken line is dropped, never thrown (rule 6). */
    fun decode(raw: String?): List<Favorite> =
        raw
            .orEmpty()
            .lineSequence()
            .mapNotNull { line ->
                val parts = line.split('\t', limit = 2)
                if (parts.size != 2) return@mapNotNull null
                Favorite(parts[0], parts[1]).takeIf { it.e164.startsWith("+") && it.name.isNotBlank() }
            }.fold(emptyList<Favorite>()) { acc, f -> add(acc, f) }
}

/** The favorites, in private preferences. The call service reads them fresh so they always ring. */
class FavoritesStore(
    context: Context,
) {
    private val prefs = context.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
    private val _favorites = MutableStateFlow(read())
    val favorites: StateFlow<List<Favorite>> = _favorites.asStateFlow()

    fun add(favorite: Favorite) = save(FavoriteList.add(_favorites.value, favorite))

    fun move(
        index: Int,
        delta: Int,
    ) = save(FavoriteList.move(_favorites.value, index, delta))

    fun remove(e164: String) = save(FavoriteList.remove(_favorites.value, e164))

    /** Numbers only, read from disk: for the call service, which may run without the app open. */
    fun numbers(): Set<String> = read().map { it.e164 }.toSet()

    private fun read(): List<Favorite> =
        runCatching {
            FavoriteList.decode(prefs.getString(KEY, null))
        }.getOrDefault(emptyList())

    private fun save(list: List<Favorite>) {
        prefs.edit { putString(KEY, FavoriteList.encode(list)) }
        _favorites.value = list
    }

    private companion object {
        const val PREFS = "nonno_favorites"
        const val KEY = "favorites"
    }
}
