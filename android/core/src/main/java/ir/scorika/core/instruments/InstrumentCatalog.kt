package ir.scorika.core.instruments

import ir.scorika.core.R

/**
 * Shared instrument metadata and resources.
 * Instrument names and icons are owned by Core so every app module uses the same catalog.
 */
data class InstrumentInfo(
    val id: String,
    val titleEnRes: Int,
    val titleRes: Int,
    val iconRes: Int,
    /** Optional design asset path under app assets. */
    val designAsset: String? = null,
)

object InstrumentCatalog {

    const val ID_CPIANO = "cpiano"

    val all: List<InstrumentInfo> = listOf(
        InstrumentInfo(
            id = ID_CPIANO,
            titleEnRes = R.string.instrument_cpiano_name_en,
            titleRes = R.string.instrument_cpiano_name,
            iconRes = R.drawable.cpiano_icon,
            designAsset = "scorika/instruments/cpiano/cpiano.svg",
        ),
        // Future instruments register here.
    )

    fun find(id: String): InstrumentInfo? = all.find { it.id == id }
}
