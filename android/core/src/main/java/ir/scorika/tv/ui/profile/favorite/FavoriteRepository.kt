package ir.scorika.tv.data.favorite

import ir.scorika.tv.network.ApiClient

class FavoriteRepository {

    suspend fun favorites(): FavoriteResponseDto {

        return ApiClient.api.getFavorites()

    }

}