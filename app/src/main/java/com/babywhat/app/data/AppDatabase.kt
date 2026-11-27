package com.babywhat.app.data

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.Update
import com.babywhat.app.analysis.CryReason
import com.babywhat.app.model.CareEvent
import com.babywhat.app.model.CryRecord
import kotlinx.coroutines.flow.Flow

@Dao
interface CareEventDao {
    @Query("SELECT * FROM care_events ORDER BY startTime DESC LIMIT :limit")
    fun observeRecent(limit: Int): Flow<List<CareEvent>>

    @Query(
        "SELECT * FROM care_events WHERE startTime >= :fromMillis OR (type = 'SLEEP' AND endTime IS NULL) " +
            "ORDER BY startTime DESC",
    )
    fun observeSince(fromMillis: Long): Flow<List<CareEvent>>

    @Query("SELECT * FROM care_events WHERE type = 'SLEEP' AND endTime IS NULL ORDER BY startTime DESC LIMIT 1")
    suspend fun ongoingSleep(): CareEvent?

    @Insert
    suspend fun insert(event: CareEvent): Long

    @Update
    suspend fun update(event: CareEvent)

    @Delete
    suspend fun delete(event: CareEvent)

    @Query("DELETE FROM care_events")
    suspend fun deleteAll()
}

@Dao
interface CryRecordDao {
    @Query("SELECT * FROM cry_records ORDER BY timestamp DESC")
    fun observeAll(): Flow<List<CryRecord>>

    @Query("SELECT * FROM cry_records ORDER BY timestamp DESC LIMIT 1")
    fun observeLatest(): Flow<CryRecord?>

    @Query("SELECT * FROM cry_records WHERE confirmedReason IS NOT NULL AND featureVersion = :version")
    suspend fun labeled(version: Int): List<CryRecord>

    @Insert
    suspend fun insert(record: CryRecord): Long

    @Query("UPDATE cry_records SET confirmedReason = :reason WHERE id = :id")
    suspend fun setConfirmed(id: Long, reason: CryReason?)

    @Query("DELETE FROM cry_records WHERE id = :id")
    suspend fun delete(id: Long)

    @Query("DELETE FROM cry_records")
    suspend fun deleteAll()
}

@Database(entities = [CareEvent::class, CryRecord::class], version = 1, exportSchema = true)
abstract class AppDatabase : RoomDatabase() {
    abstract fun careEventDao(): CareEventDao
    abstract fun cryRecordDao(): CryRecordDao

    companion object {
        fun build(context: Context): AppDatabase =
            Room.databaseBuilder(context, AppDatabase::class.java, "babywhat.db").build()
    }
}
