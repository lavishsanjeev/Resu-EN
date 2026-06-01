package com.resuen.history

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "resume_history")
data class ResumeHistory(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val fileName: String,
    val dateEnhanced: Long,
    val improvementScore: Int,
    val originalText: String,
    val enhancedText: String
)
