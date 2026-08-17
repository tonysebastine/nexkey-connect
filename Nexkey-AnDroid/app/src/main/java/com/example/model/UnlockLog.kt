package com.example.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "unlock_logs")
data class UnlockLog(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val pcId: String,
    val pcName: String,
    val timestamp: Long = System.currentTimeMillis(),
    val status: String,
    val detail: String = ""
)
