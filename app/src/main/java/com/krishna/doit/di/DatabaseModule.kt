package com.krishna.doit.di

import android.content.Context
import androidx.room.Room
import com.krishna.doit.data.local.CategoryDao
import com.krishna.doit.data.local.DoItDatabase
import com.krishna.doit.data.local.TaskDao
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
    fun provideDatabase(@ApplicationContext context: Context): DoItDatabase =
        Room.databaseBuilder(context, DoItDatabase::class.java, "doit_database")
            .fallbackToDestructiveMigration()
            .build()

    @Provides
    fun provideTaskDao(database: DoItDatabase): TaskDao = database.taskDao()

    @Provides
    fun provideCategoryDao(database: DoItDatabase): CategoryDao = database.categoryDao()
}
