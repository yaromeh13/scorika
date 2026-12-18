package ir.scorika.domain

import ir.scorika.core.domain.AuthorCardTitle
import ir.scorika.core.domain.resolveAuthorCardTitle
import ir.scorika.core.domain.resolveLocalizedTitle
import org.junit.Assert
import org.junit.Test

class LocalizedTitleTest {

    @Test
    fun selectedLocaleWinsOverEnglishAndOtherNames() {
        Assert.assertEquals(
            "عنوان فارسی",
            resolveLocalizedTitle(
                linkedMapOf("en" to "English title", "fa" to "عنوان فارسی"),
                "fa-IR"
            )
        )
    }

    @Test
    fun englishIsUsedWhenSelectedLocaleIsMissingOrBlank() {
        Assert.assertEquals(
            "English title",
            resolveLocalizedTitle(
                mapOf("fa" to "   ", "en" to "English title"),
                "fa"
            )
        )
    }

    @Test
    fun languageKeysAreMatchedCaseInsensitivelyAndWithEitherSeparator() {
        Assert.assertEquals(
            "Persian title",
            resolveLocalizedTitle(mapOf("FA_ir" to "Persian title"), "fa-IR")
        )
    }

    @Test
    fun firstNonEmptyNameIsTheFinalFallback() {
        Assert.assertEquals(
            "First available",
            resolveLocalizedTitle(
                linkedMapOf("fa" to " ", "de" to "First available", "fr" to "Another"),
                "ar"
            )
        )
    }

    @Test
    fun emptyNamesResolveToAnEmptyTitle() {
        Assert.assertEquals("", resolveLocalizedTitle(emptyMap(), "fa"))
        Assert.assertEquals("", resolveLocalizedTitle(null, "fa"))
    }

    @Test
    fun authorCardShowsOnlyEnglishWhenEnglishIsSelected() {
        Assert.assertEquals(
            AuthorCardTitle("English name", null),
            resolveAuthorCardTitle(
                mapOf("en" to "English name", "fa" to "نام فارسی"),
                "en-US"
            )
        )
    }

    @Test
    fun authorCardShowsLocalizedNameAndEnglishSubtitleForNonEnglishLocale() {
        Assert.assertEquals(
            AuthorCardTitle("نام فارسی", "English name"),
            resolveAuthorCardTitle(
                mapOf("en" to "English name", "fa" to "نام فارسی"),
                "fa-IR"
            )
        )
    }

    @Test
    fun authorCardFallsBackToEnglishWhenLocalizedNameIsMissing() {
        Assert.assertEquals(
            AuthorCardTitle("English name", null),
            resolveAuthorCardTitle(
                mapOf("en" to "English name", "de" to "Deutscher Name"),
                "fa"
            )
        )
    }

    @Test
    fun authorCardDoesNotRequireEnglishSubtitle() {
        Assert.assertEquals(
            AuthorCardTitle("نام فارسی", null),
            resolveAuthorCardTitle(mapOf("fa" to "نام فارسی"), "fa")
        )
    }

    @Test
    fun authorCardDoesNotUseAnUnrelatedLanguageAsFallback() {
        Assert.assertEquals(
            AuthorCardTitle("", null),
            resolveAuthorCardTitle(mapOf("de" to "Deutscher Name"), "fa")
        )
    }

}