package com.android.finance.calendar.di

import android.content.Context
import androidx.room.Room
import com.android.finance.calendar.data.local.CalendarDatabase
import com.android.finance.calendar.data.local.PanchangamDao
import com.android.finance.calendar.data.remote.NasaHorizonsService
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import retrofit2.Retrofit
import retrofit2.converter.scalars.ScalarsConverterFactory
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object CalendarModule {

    @Provides
    @Singleton
    fun provideNasaService(): NasaHorizonsService {
        return Retrofit.Builder()
            .baseUrl("https://ssd.jpl.nasa.gov/")
            .addConverterFactory(ScalarsConverterFactory.create())
            .build()
            .create(NasaHorizonsService::class.java)
    }

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): CalendarDatabase {
        return Room.databaseBuilder(
            context,
            CalendarDatabase::class.java,
            "calendar_db"
        ).build()
    }

    @Provides
    fun provideDao(db: CalendarDatabase): PanchangamDao {
        return db.panchangamDao()
    }
}
