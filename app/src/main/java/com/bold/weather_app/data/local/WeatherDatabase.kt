package com.bold.weather_app.data.local

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(
    entities = [LocationEntity::class, ForecastEntity::class, ForecastDayEntity::class],
    version = 1,
)
abstract class WeatherDatabase : RoomDatabase() {
    abstract fun weatherDao(): WeatherDao
}
