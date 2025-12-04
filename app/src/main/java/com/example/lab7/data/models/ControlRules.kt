package com.example.lab7.data.models

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.google.firebase.firestore.IgnoreExtraProperties

@Entity(tableName = "control_rules")
@IgnoreExtraProperties
data class ControlRules(
    @PrimaryKey
    val id: Int = 1,

    val tempMax: Float = 55f,
    val voltageMin: Float = 30f,
    val currentMax: Float = 15f,
    val currentMaxDurationHours: Float = 2f
)