package com.example.smartclasst

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface ClassDao {
    @Query("SELECT * FROM classes")
    fun getAllClasses(): Flow<List<ClassEntry>> // Flow auto-updates the UI when data changes

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertClass(classEntry: ClassEntry)

    @Delete
    suspend fun deleteClass(classEntry: ClassEntry)
}