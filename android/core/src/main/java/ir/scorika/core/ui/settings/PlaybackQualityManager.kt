package ir.scorika.tv.settings

import ir.scorika.core.player.MediaType
import ir.scorika.tv.utils.AppState

object PlaybackQualityManager {

    private val sessionOverrides = mutableMapOf<MediaType, QualityLevel>()

    fun getPreferredQuality(type: MediaType): QualityLevel =
        sessionOverrides[type] ?: AppState.audioQuality

    fun setSessionQuality(type: MediaType, quality: QualityLevel) {
        sessionOverrides[type] = quality
    }

    fun getSessionQuality(type: MediaType): QualityLevel? = sessionOverrides[type]

    fun clearSessionQuality(type: MediaType) {
        sessionOverrides.remove(type)
    }

    fun clearAllSessionOverrides() {
        sessionOverrides.clear()
    }
}
