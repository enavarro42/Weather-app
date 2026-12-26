package com.bold.weather_app.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
interface WeatherDao {
    @Upsert
    suspend fun upsertLocations(locations: List<LocationEntity>)

    @Query("SELECT * FROM locations ORDER BY lastSearchedAt DESC LIMIT 10")
    fun observeRecentLocations(): Flow<List<LocationEntity>>

    @Query(
        "SELECT * FROM locations " +
            "WHERE name LIKE '%' || :query || '%' OR country LIKE '%' || :query || '%' " +
            "ORDER BY lastSearchedAt DESC",
    )
    suspend fun searchCachedLocations(query: String): List<LocationEntity>

    @Transaction
    @Query("SELECT * FROM forecasts WHERE locationId = :locationId")
    fun observeForecast(locationId: Int): Flow<ForecastWithDays?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertForecast(forecast: ForecastEntity)

    @Query("DELETE FROM forecast_days WHERE locationId = :locationId")
    suspend fun deleteForecastDays(locationId: Int)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertForecastDays(days: List<ForecastDayEntity>)

    @Transaction
    suspend fun replaceForecast(forecast: ForecastEntity, days: List<ForecastDayEntity>) {
        upsertForecast(forecast)
        deleteForecastDays(forecast.locationId)
        insertForecastDays(days)
    }
}
