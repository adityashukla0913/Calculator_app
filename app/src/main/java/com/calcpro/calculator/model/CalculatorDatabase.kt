package com.calcpro.calculator.model

import androidx.room.*
import kotlinx.coroutines.flow.Flow

// ─────────────────────────────────────────────
// ROOM ENTITY
// ─────────────────────────────────────────────

/**
 * Room database entity for storing calculation history.
 * Each row = one completed calculation.
 */
@Entity(tableName = "calculation_history")
data class HistoryEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,

    @ColumnInfo(name = "expression")
    val expression: String,

    @ColumnInfo(name = "result")
    val result: String,

    @ColumnInfo(name = "timestamp")
    val timestamp: Long = System.currentTimeMillis()
)

// ─────────────────────────────────────────────
// ROOM DAO
// ─────────────────────────────────────────────

/**
 * Data Access Object for calculation history.
 * All database operations are suspend functions (coroutines-friendly).
 */
@Dao
interface HistoryDao {

    /** Insert a new history entry */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertHistory(entry: HistoryEntity)

    /** Get all history entries, newest first. Returns Flow for reactive UI updates. */
    @Query("SELECT * FROM calculation_history ORDER BY timestamp DESC LIMIT 50")
    fun getAllHistory(): Flow<List<HistoryEntity>>

    /** Delete a specific history entry */
    @Delete
    suspend fun deleteHistory(entry: HistoryEntity)

    /** Clear all history */
    @Query("DELETE FROM calculation_history")
    suspend fun clearAllHistory()

    /** Get total count of history entries */
    @Query("SELECT COUNT(*) FROM calculation_history")
    suspend fun getHistoryCount(): Int
}

// ─────────────────────────────────────────────
// ROOM DATABASE
// ─────────────────────────────────────────────

/**
 * Main Room database class.
 * Singleton pattern ensures only one database instance exists.
 */
@Database(
    entities = [HistoryEntity::class],
    version = 1,
    exportSchema = false
)
abstract class CalculatorDatabase : RoomDatabase() {
    abstract fun historyDao(): HistoryDao

    companion object {
        @Volatile
        private var INSTANCE: CalculatorDatabase? = null

        fun getDatabase(context: android.content.Context): CalculatorDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    CalculatorDatabase::class.java,
                    "calculator_database"
                )
                    .fallbackToDestructiveMigration() // Simple migration strategy for v1
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}

// ─────────────────────────────────────────────
// MAPPER EXTENSION
// ─────────────────────────────────────────────

/** Convert DB entity to domain model */
fun HistoryEntity.toHistoryEntry() = HistoryEntry(
    expression = expression,
    result = result,
    timestamp = timestamp
)

/** Convert domain model to DB entity */
fun HistoryEntry.toEntity() = HistoryEntity(
    expression = expression,
    result = result,
    timestamp = timestamp
)
