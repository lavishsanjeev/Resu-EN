package com.resuen.core.di

import android.content.Context
import androidx.room.Room
import com.resuen.history.ResumeDatabase
import com.resuen.history.ResumeHistoryDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideResumeDatabase(@ApplicationContext context: Context): ResumeDatabase {
        return Room.databaseBuilder(
            context,
            ResumeDatabase::class.java,
            "resume_enhancer_db"
        ).fallbackToDestructiveMigration().build()
    }

    @Provides
    @Singleton
    fun provideResumeHistoryDao(database: ResumeDatabase): ResumeHistoryDao {
        return database.resumeHistoryDao()
    }
}
