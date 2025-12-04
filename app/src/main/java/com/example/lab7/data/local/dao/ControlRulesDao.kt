package com.example.lab7.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.lab7.data.models.ControlRules

@Dao
interface ControlRulesDao {

    @Query("SELECT * FROM control_rules WHERE id = 1")
    suspend fun getRules(): ControlRules?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrUpdate(rules: ControlRules)

    @Update
    suspend fun update(rules: ControlRules)
}