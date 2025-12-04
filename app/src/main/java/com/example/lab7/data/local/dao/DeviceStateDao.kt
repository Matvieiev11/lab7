package com.example.lab7.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.lab7.data.models.DeviceState
import kotlinx.coroutines.flow.Flow

@Dao
interface DeviceStateDao {

    @Query("SELECT * FROM device_state WHERE id = 1")
    suspend fun getState(): DeviceState?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrUpdate(state: DeviceState)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertState(state: DeviceState)

    @Update
    suspend fun update(state: DeviceState)

    @Query("SELECT * FROM device_state LIMIT 1")
    fun getDeviceStateFlow(): Flow<DeviceState?>
}