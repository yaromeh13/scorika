package ir.scorika.core.domain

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

/**
 * The two-line title presentation used only by Author cards.
 *
 * A non-English selected language shows its localized name first and English
 * beneath it when both are available. English selection shows English only.
 */
data class AuthorCardTitle(
    val primary: String,
    val secondary: String?
)

/**
 * Resolves the title pair for Author cards without changing the general
 * [resolveLocalizedTitle] fallback contract used by other catalog entities.
 */
fun resolveAuthorCardTitle(
    names: Map<String, String>?,
    language: String = AppState.language
): AuthorCardTitle {
    val normalizedLanguage = normalizeLanguageTag(language)
    val englishName = findNameForLanguage(names, "en")

    if (normalizedLanguage.substringBefore('-') == "en") {
        return AuthorCardTitle(primary = englishName.orEmpty(), secondary = null)
    }

    val localizedName = findNameForLanguage(names, normalizedLanguage)
    return if (localizedName != null) {
        AuthorCardTitle(
            primary = localizedName,
            secondary = englishName?.takeIf { it != localizedName }
        )
    } else {
        AuthorCardTitle(primary = englishName.orEmpty(), secondary = null)
    }
}

private fun findNameForLanguage(
    names: Map<String, String>?,
    language: String
): String? {
    if (names.isNullOrEmpty() || language.isBlank()) return null
    val normalized = normalizeLanguageTag(language)
    val candidates = listOf(normalized, normalized.substringBefore('-')).distinct()
    return candidates.firstNotNullOfOrNull { candidate ->
        names.entries.firstOrNull { normalizeLanguageTag(it.key) == candidate }
            ?.value?.trim()?.takeIf(String::isNotEmpty)
    }
}