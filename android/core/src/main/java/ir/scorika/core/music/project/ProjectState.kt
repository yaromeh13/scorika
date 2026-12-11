package ir.scorika.core.music.project

import ir.scorika.core.music.model.Score
import ir.scorika.core.music.playback.PlaybackRoutingConfig

const val SCORIKA_PROJECT_SCHEMA_VERSION = 1

data class ScorikaProject(
    val id: String,
    val name: String,
    val score: Score,
    val playback: PlaybackRoutingConfig = PlaybackRoutingConfig(),
    val schemaVersion: Int = SCORIKA_PROJECT_SCHEMA_VERSION,
    val createdAtEpochMillis: Long,
    val updatedAtEpochMillis: Long,
)

enum class ViewOrientation { AUTO, PORTRAIT, LANDSCAPE }

data class WorkspaceState(
    val projectId: String?,
    val selectedElementId: String? = null,
    val selectedMeasureId: String? = null,
    val zoom: Float = 1f,
    val horizontalScroll: Float = 0f,
    val verticalScroll: Float = 0f,
    val orientation: ViewOrientation = ViewOrientation.AUTO,
) {
    init { require(zoom in 0.25f..4f) }
}

data class ProjectSummary(
    val id: String,
    val name: String,
    val updatedAtEpochMillis: Long,
)

/** Platform adapters can implement this with Room on Android or IndexedDB on the Web. */
interface ProjectRepository {
    fun save(project: ScorikaProject)
    fun get(projectId: String): ScorikaProject?
    fun list(): List<ProjectSummary>
    fun delete(projectId: String)
}
