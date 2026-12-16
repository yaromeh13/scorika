package ir.scorika.tv.domain

import org.junit.Assert.assertEquals
import org.junit.Test

class LocalizedTitleTest {

    @Test
    fun selectedLocaleWinsOverEnglishAndOtherNames() {
        assertEquals(
            "عنوان فارسی",
            resolveLocalizedTitle(
                linkedMapOf("en" to "English title", "fa" to "عنوان فارسی"),
                "fa-IR"
            )
        )
    }

    @Test
    fun englishIsUsedWhenSelectedLocaleIsMissingOrBlank() {
        assertEquals(
            "English title",
            resolveLocalizedTitle(
                mapOf("fa" to "   ", "en" to "English title"),
                "fa"
            )
        )
    }

    @Test
    fun languageKeysAreMatchedCaseInsensitivelyAndWithEitherSeparator() {
        assertEquals(
            "Persian title",
            resolveLocalizedTitle(mapOf("FA_ir" to "Persian title"), "fa-IR")
        )
    }

    @Test
    fun firstNonEmptyNameIsTheFinalFallback() {
        assertEquals(
            "First available",
            resolveLocalizedTitle(
                linkedMapOf("fa" to " ", "de" to "First available", "fr" to "Another"),
                "ar"
            )
        )
    }

    @Test
    fun emptyNamesResolveToAnEmptyTitle() {
        assertEquals("", resolveLocalizedTitle(emptyMap(), "fa"))
        assertEquals("", resolveLocalizedTitle(null, "fa"))
    }
}
