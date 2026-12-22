package dev.zeteny.ticketrail.data

import androidx.room3.ColumnInfo
import androidx.room3.Entity
import androidx.room3.PrimaryKey
import kotlinx.serialization.json.JsonObject
import kotlin.time.Instant

enum class AgentRunStatus {
    RUNNING,
    SUCCEEDED,
    FAILED,
}

// placeholder until the agents service exists (phase 3), widen it with a migration then
@Entity(tableName = "agent_runs")
data class AgentRunEntity(
    @ColumnInfo(name = "id") @PrimaryKey(autoGenerate = true) val id: Long = 0,
    @ColumnInfo(name = "agent") val agent: String,
    @ColumnInfo(name = "started_at") val startedAt: Instant,
    @ColumnInfo(name = "finished_at") val finishedAt: Instant? = null,
    @ColumnInfo(name = "status") val status: AgentRunStatus = AgentRunStatus.RUNNING,
    @ColumnInfo(name = "error") val error: String? = null,
    @ColumnInfo(name = "detail") val detail: JsonObject = JsonObject(emptyMap()),
)
