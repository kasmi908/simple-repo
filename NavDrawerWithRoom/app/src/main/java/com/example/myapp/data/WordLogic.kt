package com.example.myapp.data

import java.text.Collator
import java.text.Normalizer
import java.util.Locale

enum class SearchScope { BOTH, SOURCE, TARGET }

enum class BrowseMode { ALPHABET, CATEGORY }

private val diacritics = Regex("\\p{Mn}+")

/** Lower-cases and removes accents, so that "dzien" matches "Dzień" and "jablko" matches "Jabłko". */
fun normalize(text: String): String =
    Normalizer.normalize(text.trim().lowercase(Locale.ROOT), Normalizer.Form.NFD)
        .replace(diacritics, "")
        .replace('ł', 'l') // ł has no Unicode decomposition

fun searchWords(words: List<Word>, query: String, scope: SearchScope): List<Word> {
    val q = normalize(query)
    if (q.isEmpty()) return words
    return words.filter { word ->
        val inSource = scope != SearchScope.TARGET && q in normalize(word.sourceText)
        val inTarget = scope != SearchScope.SOURCE && q in normalize(word.translation)
        inSource || inTarget
    }
}

/**
 * Splits words into titled sections, either by first letter or by category.
 * Sections and the words inside them are sorted alphabetically for [locale].
 */
fun groupWords(
    words: List<Word>,
    mode: BrowseMode,
    locale: Locale = Locale.ENGLISH
): List<Pair<String, List<Word>>> {
    val collator = Collator.getInstance(locale)
    val sorted = words.sortedWith { a, b -> collator.compare(a.sourceText, b.sourceText) }
    val grouped = sorted.groupBy { word ->
        when (mode) {
            BrowseMode.ALPHABET -> {
                val first = word.sourceText.trim().firstOrNull()
                if (first != null && first.isLetter()) first.uppercase() else "#"
            }
            BrowseMode.CATEGORY -> word.category
        }
    }
    return grouped.entries
        .sortedWith { a, b -> collator.compare(a.key, b.key) }
        .map { it.key to it.value }
}
