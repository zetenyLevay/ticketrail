package dev.zeteny.ticketrail.data

import androidx.room3.AutoMigration
import androidx.room3.ColumnTypeConverters
import androidx.room3.ConstructedBy
import androidx.room3.Database
import androidx.room3.DeleteColumn
import androidx.room3.RoomDatabase
import androidx.room3.RoomDatabaseConstructor
import androidx.room3.migration.AutoMigrationSpec
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO

@Database(
    entities = [
        TicketEntity::class,
        TicketTagEntity::class,
        EventEntity::class,
        PrintEntity::class,
        ShiftEntity::class,
        AgentRunEntity::class,
        AppStateEntity::class,
    ],
    version = 2,
    autoMigrations = [AutoMigration(from = 1, to = 2, spec = TicketDatabase.Migration1To2::class)],
)
@ConstructedBy(TicketDatabaseConstructor::class)
@ColumnTypeConverters(Converters::class)
abstract class TicketDatabase : RoomDatabase(){
    abstract fun getTicketDao(): TicketDao

    // v2: tags moved to ticket_tags, history tables added
    @DeleteColumn(tableName = "tickets_db", columnName = "tags")
    class Migration1To2 : AutoMigrationSpec
}

@Suppress("KotlinNoActualForExpect")
expect object TicketDatabaseConstructor : RoomDatabaseConstructor<TicketDatabase> {
    override fun initialize(): TicketDatabase
}

fun getRoomDatabase(
    builder: RoomDatabase.Builder<TicketDatabase>
): TicketDatabase {
    return builder
        .addMigrations()
        .fallbackToDestructiveMigrationOnDowngrade(true)
        .setDriver(BundledSQLiteDriver())
        .setQueryCoroutineContext(Dispatchers.IO)
        .build()
}

fun getTicketDao(ticketDatabase: TicketDatabase) = ticketDatabase.getTicketDao()