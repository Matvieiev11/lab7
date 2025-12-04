package com.example.lab7.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.lab7.data.models.SensorReading
import kotlinx.coroutines.flow.Flow

@Dao
interface SensorReadingDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertReading(reading: SensorReading): Long

    @Query("SELECT * FROM sensor_readings WHERE timestamp BETWEEN :from AND :to ORDER BY timestamp ASC")
    suspend fun getReadingsInRange(from: Long, to: Long): List<SensorReading>

    @Query("SELECT * FROM sensor_readings ORDER BY timestamp DESC LIMIT 1")
    suspend fun getLastReading(): SensorReading?

    @Query("SELECT * FROM sensor_readings WHERE synced = 0 ORDER BY timestamp ASC")
    suspend fun getUnsynced(): List<SensorReading>

    @Query("UPDATE sensor_readings SET synced = 1 WHERE id IN (:ids)")
    suspend fun markAsSynced(ids: List<Long>)

    @Query("SELECT * FROM sensor_readings ORDER BY timestamp DESC LIMIT 1")
    fun getLastReadingFlow(): Flow<SensorReading?>

}