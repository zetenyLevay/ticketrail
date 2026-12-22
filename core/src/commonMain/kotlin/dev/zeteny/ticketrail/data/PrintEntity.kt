package dev.zeteny.ticketrail.data

import androidx.room3.ColumnInfo
import androidx.room3.Entity
import androidx.room3.Index
import androidx.room3.PrimaryKey
import kotlin.time.Instant

enum class PrintKind {
    TICKET,
    REPRINT,
    SHIFT_RECEIPT,
}

// a pending print is cancelled when its ticket goes gone (spec 9.4)
enum class PrintState {
    QUEUED,
    PRINTED,
    FAILED,
    CANCELLED,
}

// no foreign keys, so print history outlives the ticket and the shift
@Entity(
    tableName = "prints",
    indices = [Index("ticket_id"), Index("shift_id")],
)
data class PrintEntity(
    @ColumnInfo(name = "id") @PrimaryKey(autoGenerate = true) val id: Long = 0,
    @ColumnInfo(name = "kind") val kind: PrintKind,
    @ColumnInfo(name = "ticket_id") val ticketId: String? = null,
    @ColumnInfo(name = "ticket_hash") val ticketHash: String? = null,
    @ColumnInfo(name = "shift_id") val shiftId: Long? = null,
    @ColumnInfo(name = "state") val state: PrintState = PrintState.QUEUED,
    @ColumnInfo(name = "created_at") val createdAt: Instant,
    @ColumnInfo(name = "printed_at") val printedAt: Instant? = null,
    @ColumnInfo(name = "host") val host: String,
    @ColumnInfo(name = "attempts") val attempts: Int = 0,
    @ColumnInfo(name = "error") val error: String? = null,
)
