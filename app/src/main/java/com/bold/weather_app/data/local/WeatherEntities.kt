package com.bold.weather_app.data.local

import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import androidx.room.Relation

@Entity(tableName = "locations")
data class LocationEntity(
    @PrimaryKey val id: Int,
    val name: String,
    val region: String,
    val country: String,
    val lastSearchedAt: Long,
)

@Entity(tableName = "forecasts")
data class ForecastEntity(
    @PrimaryKey val locationId: Int,
    val currentTempC: Double,
    val currentConditionText: String,
    val currentConditionIconUrl: String,
    val updatedAt: Long,
)

@Entity(
    tableName = "forecast_days",
    primaryKeys = ["locationId", "date"],
    foreignKeys = [
        ForeignKey(
            entity = ForecastEntity::class,
            parentColumns = ["locationId"],
            childColumns = ["locationId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index("locationId")],
)
data class ForecastDayEntity(
    val locationId: Int,
    val date: String,
    val averageTempC: Double,
    val conditionText: String,
    val conditionIconUrl: String,
)

data class ForecastWithDays(
    @Embedded val forecast: ForecastEntity,
    @Relation(parentColumn = "locationId", entityColumn = "locationId")
    val days: List<ForecastDayEntity>,
)
