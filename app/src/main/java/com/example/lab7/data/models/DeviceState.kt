package com.example.lab7.data.models

import androidx.room.Entity
import androidx.room.PrimaryKey


@Entity(tableName = "device_state")
data class DeviceState(
    @PrimaryKey val id: Int = 1,

    val coolingOn: Boolean = false,
    val coolingMode: Int = 1,

    val chargerMode: Int = 1,

    val manual: Boolean = false,

    val updatedAt: Long = System.currentTimeMillis()
)