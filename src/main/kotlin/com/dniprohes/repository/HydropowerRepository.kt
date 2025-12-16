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

/**
 * u0420u0435u043fu043eu0437u0438u0442u043eu0440u0456u0439 u0434u043bu044f u0440u043eu0431u043eu0442u0438 u0437 u0431u0430u0437u043eu044e u0434u0430u043du0438u0445 Cassandra
 */
class HydropowerRepository(private val session: CqlSession) {
    
    /**
     * u0417u0431u0435u0440u0456u0433u0430u0454 u043eu043fu0435u0440u0430u0442u0438u0432u043du0456 u043fu0430u0440u0430u043cu0435u0442u0440u0438 u0433u0456u0434u0440u043eu0430u0433u0440u0435u0433u0430u0442u0443 u0432 u0431u0430u0437u0456 u0434u0430u043du0438u0445
     * @param data u041eu043fu0435u0440u0430u0442u0438u0432u043du0456 u0434u0430u043du0456 u0433u0456u0434u0440u043eu0430u0433u0440u0435u0433u0430u0442u0443
     */
    fun saveAggregateOperational(data: AggregateOperational) {
        val query = "INSERT INTO aggregates_operational (station_id, date, aggregate_id, timestamp, water_level, flow_rate, pressure, power) VALUES (?, ?, ?, ?, ?, ?, ?, ?)"
        session.execute(SimpleStatement.newInstance(
            query,
            data.stationId,
            data.date,
            data.aggregateId,
            data.timestamp,
            data.waterLevel,
            data.flowRate,
            data.pressure,
            data.power
        ))
    }
    
    /**
     * u041eu0442u0440u0438u043cu0443u0454 u043eu043fu0435u0440u0430u0442u0438u0432u043du0456 u0434u0430u043du0456 u0433u0456u0434u0440u043eu0430u0433u0440u0435u0433u0430u0442u0456u0432 u0441u0442u0430u043du0446u0456u0457 u0437u0430 u0434u0435u043du044c
     * @param stationId u0406u0434u0435u043du0442u0438u0444u0456u043au0430u0442u043eu0440 u0441u0442u0430u043du0446u0456u0457
     * @param date u0414u0430u0442u0430 
     * @return u0421u043fu0438u0441u043eu043a u043eu043fu0435u0440u0430u0442u0438u0432u043du0438u0445 u0434u0430u043du0438u0445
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
                row.getInstant("timestamp")?.let { LocalDateTime.ofInstant(it, java.time.ZoneId.systemDefault()) } ?: LocalDateTime.now(),
                row.getFloat("water_level"),
                row.getFloat("flow_rate"),
                row.getFloat("pressure"),
                row.getFloat("power")
            ))
        }
        return results
    }
    
    /**
     * u041eu0442u0440u0438u043cu0443u0454 u043eu043fu0435u0440u0430u0442u0438u0432u043du0456 u0434u0430u043du0456 u043au043eu043du043au0440u0435u0442u043du043eu0433u043e u0433u0456u0434u0440u043eu0430u0433u0440u0435u0433u0430u0442u0443 u0437u0430 u0434u0435u043du044c
     * @param stationId u0406u0434u0435u043du0442u0438u0444u0456u043au0430u0442u043eu0440 u0441u0442u0430u043du0446u0456u0457
     * @param date u0414u0430u0442u0430
     * @param aggregateId u0406u0434u0435u043du0442u0438u0444u0456u043au0430u0442u043eu0440 u0430u0433u0440u0435u0433u0430u0442u0443
     * @return u0421u043fu0438u0441u043eu043a u043eu043fu0435u0440u0430u0442u0438u0432u043du0438u0445 u0434u0430u043du0438u0445 u043au043eu043du043au0440u0435u0442u043du043eu0433u043e u0430u0433u0440u0435u0433u0430u0442u0443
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
                row.getInstant("timestamp")?.let { LocalDateTime.ofInstant(it, java.time.ZoneId.systemDefault()) } ?: LocalDateTime.now(),
                row.getFloat("water_level"),
                row.getFloat("flow_rate"),
                row.getFloat("pressure"),
                row.getFloat("power")
            ))
        }
        return results
    }
    
    /**
     * u0417u0431u0435u0440u0456u0433u0430u0454 u0434u0430u043du0456 u0432u043eu0434u043eu0441u0445u043eu0432u0438u0449u0430 u0432 u0431u0430u0437u0456 u0434u0430u043du0438u0445
     * @param data u0414u0430u043du0456 u0432u043eu0434u043eu0441u0445u043eu0432u0438u0449u0430
     */
    fun saveReservoirData(data: ReservoirData) {
        val query = "INSERT INTO reservoir_data (reservoir_id, date, timestamp, level, inflow, water_temp) VALUES (?, ?, ?, ?, ?, ?)"
        session.execute(SimpleStatement.newInstance(
            query,
            data.reservoirId,
            data.date,
            data.timestamp,
            data.level,
            data.inflow,
            data.waterTemp
        ))
    }
    
    /**
     * u0417u0431u0435u0440u0456u0433u0430u0454 u0449u043eu0434u0435u043du043du0438u0439 u0437u0432u0456u0442 u043fu043e u0441u0442u0430u043du0446u0456u0457 u0432 u0431u0430u0437u0456 u0434u0430u043du0438u0445
     * @param report u0429u043eu0434u0435u043du043du0438u0439 u0437u0432u0456u0442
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
     * u0417u0431u0435u0440u0456u0433u0430u0454 u0430u0440u0445u0456u0432u043du0456 u0434u0430u043du0456 u0437u0430 u0441u0442u0430u043du0446u0456u0454u044e u0432 u0431u0430u0437u0456 u0434u0430u043du0438u0445
     * @param archive u0410u0440u0445u0456u0432u043du0456 u0434u0430u043du0456 u0437u0430 u0441u0442u0430u043du0446u0456u0454u044e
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
     * u0417u0431u0435u0440u0456u0433u0430u0454 u0430u0440u0445u0456u0432u043du0456 u0434u0430u043du0456 u0437u0430 u0441u0435u0437u043eu043du043eu043c u0432 u0431u0430u0437u0456 u0434u0430u043du0438u0445
     * @param archive u0410u0440u0445u0456u0432u043du0456 u0434u0430u043du0456 u0437u0430 u0441u0435u0437u043eu043du043eu043c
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
     * u0412u0438u043au043eu043du0443u0454 u043bu0456u0447u0438u043bu044cu043du0438u0439 u0437u0430u043fu0438u0442 u0434u043eu0431u0443u0432u0430u044e
     * @param stationId u0406u0434u0435u043du0442u0438u0444u0456u043au0430u0442u043eu0440 u0441u0442u0430u043du0446u0456u0457
     * @param date u0414u0430u0442u0430
     * @return u041au0456u043bu044cu043au0456u0441u0442u044c u0437u0430u043fu0438u0441u0456u0432
     */
    fun countRecords(stationId: String, date: LocalDate): Long {
        val query = "SELECT COUNT(*) FROM aggregates_operational WHERE station_id = ? AND date = ?"
        val resultSet = session.execute(SimpleStatement.newInstance(query, stationId, date))
        return resultSet.one()?.getLong(0) ?: 0
    }
    
    /**
     * u041eu0442u0440u0438u043cu0443u0454 u0441u0435u0440u0435u0434u043du044e u043fu043eu0442u0443u0436u043du0456u0441u0442u044c u0430u0433u0440u0435u0433u0430u0442u0443 u0437u0430 u0434u0435u043du044c
     * @param stationId u0406u0434u0435u043du0442u0438u0444u0456u043au0430u0442u043eu0440 u0441u0442u0430u043du0446u0456u0457
     * @param date u0414u0430u0442u0430
     * @param aggregateId u0406u0434u0435u043du0442u0438u0444u0456u043au0430u0442u043eu0440 u0430u0433u0440u0435u0433u0430u0442u0443
     * @return u0421u0435u0440u0435u0434u043du044f u043fu043eu0442u0443u0436u043du0456u0441u0442u044c
     */
    fun getAveragePowerForAggregate(stationId: String, date: LocalDate, aggregateId: Int): Float {
        val query = "SELECT AVG(power) FROM aggregates_operational WHERE station_id = ? AND date = ? AND aggregate_id = ?"
        val resultSet = session.execute(SimpleStatement.newInstance(query, stationId, date, aggregateId))
        return resultSet.one()?.getFloat(0) ?: 0.0f
    }
}