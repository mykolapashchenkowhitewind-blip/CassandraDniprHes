package com.dniprohes.model

import java.time.LocalDate
import java.time.LocalDateTime

/**
 * Operational parameters of hydroaggregates
 */
data class AggregateOperational(
    val stationId: String,
    val date: LocalDate,
    val aggregateId: Int,
    val timestamp: LocalDateTime,
    val waterLevel: Float, // water level (m)
    val flowRate: Float,   // flow rate (m³/s)
    val pressure: Float,   // pressure (m)
    val power: Float       // power (MW)
)

/**
 * Reservoir data
 */
data class ReservoirData(
    val reservoirId: String,
    val date: LocalDate,
    val timestamp: LocalDateTime,
    val level: Float,      // water level in the reservoir (m)
    val inflow: Float,     // inflow (m³/s)
    val waterTemp: Float   // water temperature (°C)
)

/**
 * Daily station reports
 */
data class DailyStationReport(
    val stationId: String,
    val date: LocalDate,
    val avgPower: Float,       // average power for the day (MW)
    val totalProduction: Float, // total production for the day (MWh)
    val maxPower: Float,       // maximum power for the day (MW)
    val minPower: Float,       // minimum power for the day (MW)
    val maxWaterLevel: Float,   // maximum water level for the day (m)
    val minWaterLevel: Float    // minimum water level for the day (m)
)

/**
 * Archive analytical indicators by station
 */
data class ArchiveByStation(
    val stationId: String,
    val year: Int,
    val season: String,           // Season (spring, summer, autumn, winter)
    val totalProduction: Float,    // total production for the season (MWh)
    val avgPower: Float,          // average power for the season (MW)
    val efficiency: Float          // efficiency (%)
)

/**
 * Archive analytical indicators by season/year
 */
data class ArchiveBySeason(
    val year: Int,
    val season: String,           // Season (spring, summer, autumn, winter)
    val stationId: String,
    val totalProduction: Float,    // total production for the season (MWh)
    val avgPower: Float,          // average power for the season (MW)
    val efficiency: Float          // efficiency (%)
)

/**
 * Power analysis result by hours
 */
data class PowerAnalysisResult(
    val powerByHour: Map<Int, Float>,  // Power by hours
    val minPower: Float,              // Minimum power
    val minHour: Int,                 // Hour with minimum power
    val maxPower: Float,              // Maximum power
    val maxHour: Int                  // Hour with maximum power
) {
    /**
     * Generates a text report about analysis results
     */
    fun generateReport(): String {
        return "Power analysis for the day:\n" +
               "Peak load is observed at ${maxHour}:00 (${maxPower.toInt()} MW),\n" +
               "minimum - at ${minHour}:00 (${minPower.toInt()} MW)."
    }
}