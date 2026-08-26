package com.osa.di

import android.content.Context
import com.osa.data.db.OSADatabase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): OSADatabase {
        return OSADatabase.getDatabase(context)
    }

    @Provides
    @Singleton
    fun provideAdminDao(database: OSADatabase) = database.adminDao()

    @Provides
    @Singleton
    fun provideEmployeeDao(database: OSADatabase) = database.employeeDao()

    @Provides
    @Singleton
    fun provideFaceDataDao(database: OSADatabase) = database.faceDataDao()

    @Provides
    @Singleton
    fun provideAttendanceDao(database: OSADatabase) = database.attendanceDao()

    @Provides
    @Singleton
    fun provideAttendanceSessionDao(database: OSADatabase) = database.attendanceSessionDao()

    @Provides
    @Singleton
    fun provideNotificationDao(database: OSADatabase) = database.notificationDao()

    @Provides
    @Singleton
    fun provideWorkScheduleDao(database: OSADatabase) = database.workScheduleDao()

    @Provides
    @Singleton
    fun provideAppSettingsDao(database: OSADatabase) = database.appSettingsDao()
}
