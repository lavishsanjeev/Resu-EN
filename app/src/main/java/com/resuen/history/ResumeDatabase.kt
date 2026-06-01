package com.resuen.history

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(entities = [ResumeHistory::class], version = 1, exportSchema = false)
abstract class ResumeDatabase : RoomDatabase() {
    abstract fun resumeHistoryDao(): ResumeHistoryDao
}
