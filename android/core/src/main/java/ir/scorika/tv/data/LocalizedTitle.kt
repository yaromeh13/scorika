package ir.scorika.tv.domain

import ir.scorika.tv.utils.AppState
import java.util.Locale

/**
 * Common title contract for Scorika catalog entities.
 *
 * The API's canonical title source is [names]. The legacy singular [name]
 * field is intentionally not part of this contract.
 */
interface LocalizedTitle {
    val names: Map<String, String>?

    val title: String
        get() = resolveLocalizedTitle(names)
}

/**
 * Resolves a catalog title consistently across cards, lists and detail pages:
 * selected locale, its base language, English, then the first non-empty name.
 */
fun resolveLocalizedTitle(
    names: Map<String, String>?,
    language: String = AppState.language
): String {
    if (names.isNullOrEmpty()) return ""

    val normalizedLanguage = normalizeLanguageTag(language)
    val candidates = buildList {
        if (normalizedLanguage.isNotEmpty()) add(normalizedLanguage)
        val baseLanguage = normalizedLanguage.substringBefore('-')
        if (baseLanguage.isNotEmpty()) add(baseLanguage)
        add("en")
    }.distinct()

    for (candidate in candidates) {
        val value = names.entries
            .firstOrNull { normalizeLanguageTag(it.key) == candidate }
            ?.value
            ?.trim()
            ?.takeIf(String::isNotEmpty)
        if (value != null) return value
    }

    return names.values.firstOrNull { it.isNotBlank() }?.trim().orEmpty()
}

private fun normalizeLanguageTag(language: String): String =
    language.trim().replace('_', '-').lowercase(Locale.ROOT)
