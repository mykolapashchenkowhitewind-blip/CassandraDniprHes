package com.dniprohes.service

import com.dniprohes.model.AggregateOperational
import com.dniprohes.model.PowerAnalysisResult
import com.dniprohes.repository.HydropowerRepository
import java.time.LocalDate

/**
 * Class for analyzing hydroelectric power station data
 */
class DataAnalyzer(private val repository: HydropowerRepository) {
    
    /**
     * Analyzes hydroaggregate power by hours
     * According to sub-variant B (Dynamic)
     * 
     * @param stationId Station identifier
     * @param date Date
     * @param aggregateId Aggregate identifier
     * @return Power analysis result
     */
    fun analyzePowerByHour(stationId: String, date: LocalDate, aggregateId: Int): PowerAnalysisResult {
        // Get data from repository
        val data = repository.getAggregateDataForDayAndId(stationId, date, aggregateId)
            .sortedBy { it.timestamp }
        
        if (data.isEmpty()) {
            return PowerAnalysisResult(emptyMap(), 0f, 0, 0f, 0)
        }
        
        // Group data by hours and calculate average power
        val powerByHour = data.groupBy { it.timestamp.hour }
            .mapValues { (_, values) -> values.map { it.power }.average().toFloat() }
        
        // Find minimum and maximum values
        val minPowerEntry = powerByHour.entries.minByOrNull { it.value } ?: mapOf(0 to 0f).entries.first()
        val maxPowerEntry = powerByHour.entries.maxByOrNull { it.value } ?: mapOf(0 to 0f).entries.first()
        
        return PowerAnalysisResult(
            powerByHour = powerByHour,
            minPower = minPowerEntry.value,
            minHour = minPowerEntry.key,
            maxPower = maxPowerEntry.value,
            maxHour = maxPowerEntry.key
        )
    }
    
    /**
     * Finds average power for the day
     * 
     * @param stationId Station identifier
     * @param date Date
     * @return Average power
     */
    fun getAveragePowerForDay(stationId: String, date: LocalDate): Float {
        val data = repository.getAggregateDataForDay(stationId, date)
        return if (data.isNotEmpty()) {
            data.map { it.power }.average().toFloat()
        } else {
            0f
        }
    }
    
    /**
     * Finds total production for the day
     * 
     * @param stationId Station identifier
     * @param date Date
     * @return Total production
     */
    fun getTotalProductionForDay(stationId: String, date: LocalDate): Float {
        val data = repository.getAggregateDataForDay(stationId, date)
        // Assuming data for each hour, just sum all values
        return data.sumOf { it.power.toDouble() }.toFloat()
    }
    
    /**
     * Generates text report about analysis results
     * 
     * @param stationId Station identifier
     * @param date Date
     * @param aggregateId Aggregate identifier
     * @return Text report
     */
    fun generateDailyReport(stationId: String, date: LocalDate, aggregateId: Int): String {
        val analysisResult = analyzePowerByHour(stationId, date, aggregateId)
        val averagePower = getAveragePowerForDay(stationId, date)
        val totalProduction = getTotalProductionForDay(stationId, date)
        
        val sb = StringBuilder()
        sb.appendLine("Daily report for station: $stationId, date: $date")
        sb.appendLine("Aggregate #$aggregateId")
        sb.appendLine("----------------------------------")
        sb.appendLine("Total production: ${totalProduction.toInt()} MWh")
        sb.appendLine("Average power: ${averagePower.toInt()} MW")
        sb.appendLine("")
        sb.appendLine("Power analysis by hour:")
        sb.appendLine("Hour\tPower (MW)")
        sb.appendLine("----------------------------------")
        
        for (hour in 0..23) {
            val power = analysisResult.powerByHour[hour] ?: 0f
            sb.appendLine("$hour:00\t${power.toInt()}")
        }
        
        sb.appendLine("")
        sb.appendLine(analysisResult.generateReport())
        
        return sb.toString()
    }
}