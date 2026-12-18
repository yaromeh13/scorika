package ir.scorika.core.data.home

import ir.scorika.core.data.Seller

data class AdvertiseResponseDto(
    val ads: List<AdvertiseDto> = emptyList()
)

data class AdvertiseDto(
    val name: String,
    val pos: Int,
    val act: Int,
    val data: AdvertiseDataDto
)

data class AdvertiseDataDto(
    val vdo: String,
    val tmb: String,
    val sel: List<Seller> = emptyList()
)
