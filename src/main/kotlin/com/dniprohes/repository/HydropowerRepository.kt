package com.dniprohes.repository

import com.datastax.oss.driver.api.core.CqlSession
import com.datastax.oss.driver.api.core.cql.SimpleStatement
import com.dniprohes.model.AggregateOperational
import com.dniprohes.model.DailyStationReport
import com.dniprohes.model.ReservoirData
import com.dniprohes.model.ArchiveByStation
import com.dniprohes.model.ArchiveBySeason
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.ZoneId
import java.time.ZoneOffset

/**
 * Repository for working with Cassandra database
 */
class HydropowerRepository(private val session: CqlSession) {
    
    /**
     * Saves operational parameters of hydroaggregate to the database
     * @param data Operational data of hydroaggregate
     */
    fun saveAggregateOperational(data: AggregateOperational) {
        val query = "INSERT INTO aggregates_operational (station_id, date, aggregate_id, timestamp, water_level, flow_rate, pressure, power) VALUES (?, ?, ?, ?, ?, ?, ?, ?)"
        session.execute(SimpleStatement.newInstance(
            query,
            data.stationId,
            data.date,
            data.aggregateId,
            data.timestamp.toEpochMillis(), // Convert LocalDateTime to epoch millis
            data.waterLevel,
            data.flowRate,
            data.pressure,
            data.power
        ))
    }
    
    /**
     * Gets operational data of station hydroaggregates for a day
     * @param stationId Station identifier
     * @param date Date
     * @return List of operational data
     */
    fun getAggregateDataForDay(stationId: String, date: LocalDate): List<AggregateOperational> {
        val query = "SELECT * FROM aggregates_operational WHERE station_id = ? AND date = ?"
        val resultSet = session.execute(SimpleStatement.newInstance(query, stationId, date))
        
        val results = mutableListOf<AggregateOperational>()
        for (row in resultSet) {
            results.add(AggregateOperational(
                row.getString("station_id") ?: "",
                row.getLocalDate("date") ?: LocalDate.now(),
                row.getInt("aggregate_id"),
                row.getLong("timestamp").toLocalDateTime(), // Convert epoch millis to LocalDateTime
                row.getFloat("water_level"),
                row.getFloat("flow_rate"),
                row.getFloat("pressure"),
                row.getFloat("power")
            ))
        }
        return results
    }
    
    /**
     * Gets operational data of a specific hydroaggregate for a day
     * @param stationId Station identifier
     * @param date Date
     * @param aggregateId Aggregate identifier
     * @return List of operational data for a specific aggregate
     */
    fun getAggregateDataForDayAndId(stationId: String, date: LocalDate, aggregateId: Int): List<AggregateOperational> {
        val query = "SELECT * FROM aggregates_operational WHERE station_id = ? AND date = ? AND aggregate_id = ?"
        val resultSet = session.execute(SimpleStatement.newInstance(query, stationId, date, aggregateId))
        
        val results = mutableListOf<AggregateOperational>()
        for (row in resultSet) {
            results.add(AggregateOperational(
                row.getString("station_id") ?: "",
                row.getLocalDate("date") ?: LocalDate.now(),
                row.getInt("aggregate_id"),
                row.getLong("timestamp").toLocalDateTime(), // Convert epoch millis to LocalDateTime
                row.getFloat("water_level"),
                row.getFloat("flow_rate"),
                row.getFloat("pressure"),
                row.getFloat("power")
            ))
        }
        return results
    }
    
    /**
     * Saves reservoir data to the database
     * @param data Reservoir data
     */
    fun saveReservoirData(data: ReservoirData) {
        val query = "INSERT INTO reservoir_data (reservoir_id, date, timestamp, level, inflow, water_temp) VALUES (?, ?, ?, ?, ?, ?)"
        session.execute(SimpleStatement.newInstance(
            query,
            data.reservoirId,
            data.date,
            data.timestamp.toEpochMillis(), // Convert LocalDateTime to epoch millis
            data.level,
            data.inflow,
            data.waterTemp
        ))
    }
    
    /**
     * Saves daily station report to the database
     * @param report Daily report
     */
    fun saveDailyStationReport(report: DailyStationReport) {
        val query = "INSERT INTO daily_station_reports (station_id, date, avg_power, total_production, max_power, min_power, max_water_level, min_water_level) VALUES (?, ?, ?, ?, ?, ?, ?, ?)"
        session.execute(SimpleStatement.newInstance(
            query,
            report.stationId,
            report.date,
            report.avgPower,
            report.totalProduction,
            report.maxPower,
            report.minPower,
            report.maxWaterLevel,
            report.minWaterLevel
        ))
    }
    
    /**
     * Saves archive data by station to the database
     * @param archive Archive data by station
     */
    fun saveArchiveByStation(archive: ArchiveByStation) {
        val query = "INSERT INTO archive_by_station (station_id, year, season, total_production, avg_power, efficiency) VALUES (?, ?, ?, ?, ?, ?)"
        session.execute(SimpleStatement.newInstance(
            query,
            archive.stationId,
            archive.year,
            archive.season,
            archive.totalProduction,
            archive.avgPower,
            archive.efficiency
        ))
    }
    
    /**
     * Saves archive data by season to the database
     * @param archive Archive data by season
     */
    fun saveArchiveBySeason(archive: ArchiveBySeason) {
        val query = "INSERT INTO archive_by_season (year, season, station_id, total_production, avg_power, efficiency) VALUES (?, ?, ?, ?, ?, ?)"
        session.execute(SimpleStatement.newInstance(
            query,
            archive.year,
            archive.season,
            archive.stationId,
            archive.totalProduction,
            archive.avgPower,
            archive.efficiency
        ))
    }
    
    /**
     * Executes a count query
     * @param stationId Station identifier
     * @param date Date
     * @return Number of records
     */
    fun countRecords(stationId: String, date: LocalDate): Long {
        val query = "SELECT COUNT(*) FROM aggregates_operational WHERE station_id = ? AND date = ?"
        val resultSet = session.execute(SimpleStatement.newInstance(query, stationId, date))
        return resultSet.one()?.getLong(0) ?: 0
    }
    
    /**
     * Gets average power of an aggregate for a day
     * @param stationId Station identifier
     * @param date Date
     * @param aggregateId Aggregate identifier
     * @return Average power
     */
    fun getAveragePowerForAggregate(stationId: String, date: LocalDate, aggregateId: Int): Float {
        val query = "SELECT AVG(power) FROM aggregates_operational WHERE station_id = ? AND date = ? AND aggregate_id = ?"
        val resultSet = session.execute(SimpleStatement.newInstance(query, stationId, date, aggregateId))
        return resultSet.one()?.getFloat(0) ?: 0.0f
    }
    
    /**
     * Extension function to convert LocalDateTime to epoch milliseconds
     */
    private fun LocalDateTime.toEpochMillis(): Long {
        return this.toInstant(ZoneOffset.UTC).toEpochMilli()
    }
    
    /**
     * Extension function to convert epoch milliseconds to LocalDateTime
     */
    private fun Long.toLocalDateTime(): LocalDateTime {
        return LocalDateTime.ofInstant(java.time.Instant.ofEpochMilli(this), ZoneId.systemDefault())
    }
}