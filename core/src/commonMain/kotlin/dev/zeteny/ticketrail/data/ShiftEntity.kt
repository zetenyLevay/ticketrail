package dev.zeteny.ticketrail.data

import androidx.room3.ColumnInfo
import androidx.room3.Entity
import androidx.room3.Index
import androidx.room3.PrimaryKey
import kotlinx.datetime.LocalDate
import kotlin.time.Instant

// one shift per working day; its receipt is the print with kind SHIFT_RECEIPT and this shift's id
@Entity(
    tableName = "shifts",
    indices = [Index("date", unique = true)],
)
data class ShiftEntity(
    @ColumnInfo(name = "id") @PrimaryKey(autoGenerate = true) val id: Long = 0,
    // the working day in local time, set once when the shift opens and never recomputed
    @ColumnInfo(name = "date") val date: LocalDate,
    @ColumnInfo(name = "opened_at") val openedAt: Instant,
    // null while the shift is open
    @ColumnInfo(name = "closed_at") val closedAt: Instant? = null,
    @ColumnInfo(name = "opened_by") val openedBy: String,
    @ColumnInfo(name = "closed_by") val closedBy: String? = null,
    @ColumnInfo(name = "host") val host: String,
    @ColumnInfo(name = "note") val note: String? = null,
)
