package com.example.smartclasst

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "classes")
data class ClassEntry(
    val courseCode: String,
    val courseName: String,
    val venue: String,
    val startTime: String,
    val endTime: String,
    val day: String,
    @PrimaryKey(autoGenerate = true) val id: Int = 0
)