package dev.zeteny.ticketrail.data

import androidx.room3.ColumnInfo
import androidx.room3.Entity
import androidx.room3.PrimaryKey
import kotlin.time.Instant

// app-only data that belongs neither in the vault nor in the config files, e.g. last_full_scan_at
@Entity(tableName = "app_state")
data class AppStateEntity(
    @ColumnInfo(name = "key") @PrimaryKey val key: String,
    @ColumnInfo(name = "value") val value: String,
    @ColumnInfo(name = "updated_at") val updatedAt: Instant,
)
