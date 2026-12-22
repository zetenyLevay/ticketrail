package dev.zeteny.ticketrail.data

import androidx.room3.ColumnInfo
import androidx.room3.Entity
import androidx.room3.Index
import androidx.room3.PrimaryKey
import kotlinx.serialization.json.JsonObject
import kotlin.time.Instant

enum class EventType {
    CREATED,
    STATUS_CHANGED,
    EDITED,
    STALE_REFUSED,
    GONE,
    RETURNED,
}

enum class Source {
    VAULT,
    APP,
    SERVER,
    AGENT,
}

// no foreign key to tickets_db, the history of a gone ticket must be kept (spec 9.4)
@Entity(
    tableName = "events",
    indices = [Index("ticket_id"), Index("shift_id"), Index("at")],
)
data class EventEntity(
    @ColumnInfo(name = "id") @PrimaryKey(autoGenerate = true) val id: Long = 0,
    @ColumnInfo(name = "ticket_id") val ticketId: String,
    @ColumnInfo(name = "shift_id") val shiftId: Long? = null,
    @ColumnInfo(name = "type") val type: EventType,
    @ColumnInfo(name = "at") val at: Instant,
    @ColumnInfo(name = "source") val source: Source,
    @ColumnInfo(name = "from_status") val fromStatus: Status? = null,
    @ColumnInfo(name = "to_status") val toStatus: Status? = null,
    @ColumnInfo(name = "detail") val detail: JsonObject = JsonObject(emptyMap()),
)
