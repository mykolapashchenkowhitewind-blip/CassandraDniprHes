package com.dniprohes

import com.dniprohes.config.CassandraConnection
import com.dniprohes.repository.HydropowerRepository
import com.dniprohes.service.DataGenerator
import com.dniprohes.service.DataAnalyzer
import com.dniprohes.util.SchemaInitializer
import com.dniprohes.util.SchemaReset
import java.time.LocalDate
import java.time.format.DateTimeFormatter

/**
 * Main class of the program for modeling monitoring system
 * of Dnipro cascade hydroelectric power stations
 */
fun main() {
    println("Starting Dnipro cascade hydroelectric power stations monitoring program")
    
    try {
        // Creating Cassandra connection
        val connection = CassandraConnection()
        val session = connection.getSession()
        
        println("Successfully connected to Cassandra")
        
        // Reset schema (drop and recreate tables) to ensure our schema changes take effect
        println("Resetting database schema...")
        val schemaReset = SchemaReset()
        schemaReset.resetSchema(session)
        println("Schema reset completed")
        
        // Creating repository, data generator and analyzer
        val repository = HydropowerRepository(session)
        val dataGenerator = DataGenerator()
        val analyzer = DataAnalyzer(repository)
        
        // Using current date for data generation
        val today = LocalDate.now()
        val dateFormatter = DateTimeFormatter.ofPattern("dd.MM.yyyy")
        println("Generating data for ${today.format(dateFormatter)}...")
        
        // Generating operational data
        println("Generating operational data for 15 hydroaggregates at 6 stations...")
        val operationalData = dataGenerator.generateOperationalData(today)
        
        println("Saving ${operationalData.size} records to database...")
        operationalData.forEach { repository.saveAggregateOperational(it) }
        println("Operational data saved.")
        
        // Generating reservoir data
        println("Generating reservoir data...")
        val reservoirData = dataGenerator.generateReservoirData(today)
        reservoirData.forEach { repository.saveReservoirData(it) }
        println("Reservoir data saved.")
        
        // Generating daily reports
        println("Generating daily station reports...")
        val dailyReports = dataGenerator.generateDailyStationReports(operationalData)
        dailyReports.forEach { repository.saveDailyStationReport(it) }
        println("Daily reports saved.")
        
        // Generating archive data
        println("Generating archive data...")
        val currentYear = today.year
        
        // Option 1: By station
        val archivesByStation = dataGenerator.generateArchiveByStation(currentYear)
        archivesByStation.forEach { repository.saveArchiveByStation(it) }
        
        // Option 2: By season
        val archivesBySeason = dataGenerator.generateArchiveBySeason(currentYear)
        archivesBySeason.forEach { repository.saveArchiveBySeason(it) }
        println("Archive data saved.")
        
        // Output general statistics
        println("\nStatistics:")
        println("Total number of generated records: ${operationalData.size}")
        
        // Analysis of sub-variant B (Dynamic)
        println("\n\n=============== Power Dynamics Analysis (Sub-variant B) ===============\n")
        
        // For example, we choose the first station and the first aggregate
        val stationId = "DniproHPS"
        val aggregateId = 1
        
        println("Power analysis of hydroaggregate #$aggregateId at station $stationId:")
        val report = analyzer.generateDailyReport(stationId, today, aggregateId)
        println(report)
        
        // Comparison of primary key schema efficiency
        println("\n=============== Comparison of Primary Key Schemas ===============\n")
        println("1. By station: optimal for queries about a specific station across different periods")
        println("2. By season/year: optimal for comparative analysis of different stations for a certain period")
        
        println("\nConclusion:\n")
        println("For HPS seasonal operation analytics, the schema by season/year is optimal,")
        println("as it allows quick analysis and comparison of different stations' efficiency for the same period.")
        println("For operational monitoring of a specific station, the schema with the station primary key is more effective.")
        
        // Closing connection
        connection.close()
        println("\nConnection closed. Program completed.")
        
    } catch (e: Exception) {
        println("Error executing program: ${e.message}")
        e.printStackTrace()
    }
}