package dev.zeteny.ticketrail.data

import androidx.room3.ColumnInfo
import androidx.room3.ColumnTypeConverters
import androidx.room3.Entity
import androidx.room3.ForeignKey
import androidx.room3.Index
import androidx.room3.PrimaryKey
import kotlinx.datetime.LocalDate
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonObject
import kotlin.time.Instant

@Serializable
enum class TicketKind {
    @SerialName("line") LINE,
    @SerialName("note") NOTE,
}

@Serializable
data class Subtask(
    val text: String,
    val done: Boolean,
)
@Serializable
enum class Status{
    @SerialName("inbox") INBOX,
    @SerialName("ready") READY,
    @SerialName("in_progress") IN_PROGRESS,
    @SerialName("blocked") BLOCKED,
    @SerialName("done") DONE,
    @SerialName("dropped") DROPPED;

    companion object{
        fun statusFromCheckbox(char: Char, queue: String?): Status?{
            return when (char){
                ' ' if queue == null -> INBOX
                ' ' -> READY
                '/' -> IN_PROGRESS
                'x', 'X' -> DONE
                'b' -> BLOCKED
                '-' -> DROPPED
                else -> null
            }
        }

        // null when the word is missing or unknown, so the caller can report unknown_status
        // the enum names lowercased are exactly the spec's status words (spec 2.1)
        fun fromWord(rawStatus: String?): Status? = entries.firstOrNull { it.name.lowercase() == rawStatus }

        // unknown status is indexed as ready, and a ready note with no queue is inbox (spec 2.1, 4.2)
        fun statusFromNotes(rawStatus: String?, queue: String?): Status {
            val status = fromWord(rawStatus) ?: READY
            return if (status == READY && queue == null) INBOX else status
        }
    }
}

enum class Priority(val value: Int, val defaultEmoji: String?, val extraEmoji: String? = null) {
    HIGHEST(1, "⏫", "🔺"),
    HIGH(2, "🔼"),
    MEDIUM(3, null),
    LOW(4, "🔽", "⏬");

    companion object {
        val DEFAULT = MEDIUM

        // null when n is outside 1..4, so the caller can report bad_priority
        fun fromNumber(n: Int): Priority? = entries.firstOrNull { it.value == n }

        // accepts the written and the read-only emoji, ignoring variation selectors (spec 3.1)
        fun fromEmoji(emoji: String): Priority? {
            val stripped = emoji.replace("️", "")
            return entries.firstOrNull { stripped == it.defaultEmoji || stripped == it.extraEmoji }
        }
    }
}

@Serializable
@Entity(tableName = "tickets_db")
@ColumnTypeConverters(Converters::class)
data class TicketEntity(
    @ColumnInfo(name = "id") @PrimaryKey val id: String,
    @ColumnInfo(name = "kind") val kind: TicketKind,
    @SerialName("note_type") @ColumnInfo(name = "note_type") val noteType: String? = null,
    @ColumnInfo(name = "title") val title: String,
    @ColumnInfo(name = "status") val status: Status,
    @ColumnInfo(name = "queue") val queue: String? = null,
    @ColumnInfo(name = "priority") val priority: Int,
    @SerialName("do_date") @ColumnInfo(name = "do_date") val doDate: LocalDate? = null,
    @SerialName("due_date") @ColumnInfo(name = "due_date") val dueDate: LocalDate? = null,
    @SerialName("start_date") @ColumnInfo(name = "start_date") val startDate: LocalDate? = null,
    @SerialName("created_date") @ColumnInfo(name = "created_date") val createdDate: LocalDate? = null,
    @SerialName("done_date") @ColumnInfo(name = "done_date") val doneDate: LocalDate? = null,
    @SerialName("cancelled_date") @ColumnInfo(name = "cancelled_date") val cancelledDate: LocalDate? = null,
    @ColumnInfo(name = "recurrence") val recurrence: String? = null,
    @ColumnInfo(name = "links") val links: Map<String, String> = emptyMap(),
    @ColumnInfo(name = "path") val path: String,
    @ColumnInfo(name = "line") val line: Int? = null,
    @ColumnInfo(name = "heading") val heading: String? = null,
    @ColumnInfo(name = "subtasks") val subtasks: List<Subtask> = emptyList(),
    @ColumnInfo(name = "hash") val hash: String,
    @ColumnInfo(name = "raw") val raw: String,
    @ColumnInfo(name = "extra") val extra: JsonObject = JsonObject(emptyMap()),
    // null while the ticket is in the vault, set when a full scan doesn't find it (spec 9.4)
    @SerialName("gone_at") @ColumnInfo(name = "gone_at") val goneAt: Instant? = null,
    @SerialName("indexed_at") @ColumnInfo(name = "indexed_at", defaultValue = "0") val indexedAt: Instant,
)

// tags live in their own table so tickets can be filtered by tag
// rewrite a ticket's tags in the same transaction as the ticket, and never write tickets with
// OnConflictStrategy.REPLACE: it deletes the old row, and the cascade takes the tags with it
@Entity(
    tableName = "ticket_tags",
    primaryKeys = ["ticket_id", "tag"],
    foreignKeys = [
        ForeignKey(
            entity = TicketEntity::class,
            parentColumns = ["id"],
            childColumns = ["ticket_id"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index("tag")],
)
data class TicketTagEntity(
    @ColumnInfo(name = "ticket_id") val ticketId: String,
    @ColumnInfo(name = "tag") val tag: String,
)
