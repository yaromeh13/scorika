package ir.hamrahang.core.instruments

/**
 * Shared instrument metadata. UI layers render icons/widgets; core only describes them.
 */
data class InstrumentInfo(
    val id: String,
    val titleEn: String,
    val titleFa: String,
    /** Asset path under app assets, e.g. scorika/instruments/cpiano/cpiano.svg */
    val designAsset: String? = null,
    /** Drawable resource name hint for Android (without package), e.g. ic_instrument_cpiano */
    val iconDrawableName: String,
)

object InstrumentCatalog {

    const val ID_CPIANO = "cpiano"

    val all: List<InstrumentInfo> = listOf(
        InstrumentInfo(
            id = ID_CPIANO,
            titleEn = "Circular Piano",
            titleFa = "پیانو دایره‌ای",
            designAsset = "scorika/instruments/cpiano/cpiano.svg",
            iconDrawableName = "ic_instrument_cpiano",
        ),
        // Future instruments register here.
    )

    fun find(id: String): InstrumentInfo? = all.find { it.id == id }
}
