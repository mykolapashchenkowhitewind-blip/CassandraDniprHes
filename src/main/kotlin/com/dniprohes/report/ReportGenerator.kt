package com.dniprohes.report

import com.dniprohes.config.CassandraConnection
import com.dniprohes.repository.HydropowerRepository
import com.dniprohes.service.DataAnalyzer
import java.time.LocalDate
import java.time.format.DateTimeFormatter

/**
 * Class for generating reports for the laboratory work
 */
class ReportGenerator(private val repository: HydropowerRepository, private val analyzer: DataAnalyzer) {
    
    /**
     * Generates a report on power dynamics by hours for a day
     * for the "Dynamic" sub-variant
     */
    fun generateDynamicReport(stationId: String, date: LocalDate, aggregateId: Int): String {
        val report = analyzer.generateDailyReport(stationId, date, aggregateId)
        val analysisResult = analyzer.analyzePowerByHour(stationId, date, aggregateId)
        
        // Additional data for the report
        val sb = StringBuilder()
        sb.appendLine("==================================================")
        sb.appendLine("POWER DYNAMICS RESEARCH FOR A DAY")
        sb.appendLine("Sub-variant B - Dynamic")
        sb.appendLine("==================================================")
        sb.appendLine("Station: $stationId")
        sb.appendLine("Aggregate: #$aggregateId")
        sb.appendLine("Date: ${date.format(DateTimeFormatter.ofPattern("dd.MM.yyyy"))}")
        sb.appendLine("")
        sb.appendLine("Data by hours:")
        sb.appendLine("-----------------")
        
        // Table of power by hours
        sb.appendLine("| Hour | Power (MW) |")
        sb.appendLine("|---------|----------------|")
        
        // Output data by hours
        for (hour in 0..23) {
            val power = analysisResult.powerByHour[hour] ?: 0f
            sb.appendLine("| ${hour.toString().padStart(2, '0')}:00  | ${power.toInt().toString().padStart(4)} |")
        }
        
        sb.appendLine("")
        sb.appendLine("Conclusion:")
        sb.appendLine(analysisResult.generateReport())
        sb.appendLine("")
        sb.appendLine("From the graph, it is clear that the highest power is observed during peak hours ")
        sb.appendLine("of the power system load, and the lowest - at night, which ")
        sb.appendLine("corresponds to the typical pattern of electricity consumption.")
        
        return sb.toString()
    }
    
    /**
     * Generates a report on the effectiveness of primary key schemes
     */
    fun generateSchemaAnalysisReport(): String {
        val sb = StringBuilder()
        sb.appendLine("==================================================")
        sb.appendLine("ANALYSIS OF PRIMARY KEY SCHEMES EFFECTIVENESS")
        sb.appendLine("==================================================")
        sb.appendLine("")
        sb.appendLine("In this work, two variants of primary key schemes were implemented ")
        sb.appendLine("for the table of archive analytical indicators:")
        sb.appendLine("")
        sb.appendLine("1. By station (archive_by_station)")
        sb.appendLine("   - Primary key: station_id")
        sb.appendLine("   - Clustering keys: year, season")
        sb.appendLine("   - Advantages: optimal for querying data of a specific station across different periods")
        sb.appendLine("   - Disadvantages: inefficient for comparing different stations for one period")
        sb.appendLine("")
        sb.appendLine("2. By season/year (archive_by_season)")
        sb.appendLine("   - Primary key: (year, season)")
        sb.appendLine("   - Clustering keys: station_id")
        sb.appendLine("   - Advantages: optimal for comparing different stations for one period")
        sb.appendLine("   - Disadvantages: inefficient for the history of a single station")
        sb.appendLine("")
        sb.appendLine("Conclusions:")
        sb.appendLine("")
        sb.appendLine("1. For the analysis of HPS seasonal operation, the schema by season/year is optimal,")
        sb.appendLine("   as it allows quick analysis and comparison of the efficiency of different stations ")
        sb.appendLine("   for the same period.")
        sb.appendLine("")
        sb.appendLine("2. For operational monitoring of a specific station, the schema with the station primary key is ")
        sb.appendLine("   more effective.")
        sb.appendLine("")
        sb.appendLine("3. As part of this laboratory work, the advantage of the NoSQL approach was demonstrated ")
        sb.appendLine("   when tables are optimized for specific queries, which allows ")
        sb.appendLine("   significantly increase the productivity and scalability of monitoring systems.")
        
        return sb.toString()
    }
    
    /**
     * Generates a summary report on Cassandra effectiveness
     */
    fun generateCassandraEffectivenessReport(): String {
        val sb = StringBuilder()
        sb.appendLine("==================================================")
        sb.appendLine("CONCLUSIONS ON CASSANDRA EFFECTIVENESS FOR IoT-SYSTEMS")
        sb.appendLine("==================================================")
        sb.appendLine("")
        sb.appendLine("Based on the work performed, the following conclusions can be drawn about ")
        sb.appendLine("the effectiveness of using Apache Cassandra for energy IoT-systems:")
        sb.appendLine("")
        sb.appendLine("1. High write speed")
        sb.appendLine("   - Cassandra is optimized for fast writing of large volumes of data, which ")
        sb.appendLine("     is ideal for hydroaggregate monitoring systems, where ")
        sb.appendLine("     it is necessary to constantly store sensor data.")
        sb.appendLine("")
        sb.appendLine("2. Schema flexibility")
        sb.appendLine("   - The ability to create different tables for different types of queries ")
        sb.appendLine("     allows optimizing the data model for specific ")
        sb.appendLine("     usage scenarios.")
        sb.appendLine("")
        sb.appendLine("3. Scalability")
        sb.appendLine("   - The model of simple replication and horizontal scaling ")
        sb.appendLine("     allows easy cluster expansion with increasing number ")
        sb.appendLine("     of sensors or data volume.")
        sb.appendLine("")
        sb.appendLine("4. Optimization of queries through primary keys")
        sb.appendLine("   - The right choice of partition and clustering keys allows ")
        sb.appendLine("     achieving high productivity for both operational and ")
        sb.appendLine("     analytical queries.")
        sb.appendLine("")
        sb.appendLine("5. Limitations")
        sb.appendLine("   - The absence of full-fledged JOIN queries requires a certain refactoring ")
        sb.appendLine("     of query logic and data denormalization, which ")
        sb.appendLine("     differs from traditional relational databases.")
        sb.appendLine("")
        sb.appendLine("Overall, Apache Cassandra demonstrates high efficiency for ")
        sb.appendLine("energy IoT systems, especially in scenarios with a large number ")
        sb.appendLine("of sensors, frequent data recording, and the need for ")
        sb.appendLine("horizontal scaling.")
        
        return sb.toString()
    }
    
    /**
     * Launches the generation of all reports and outputs them to the console
     */
    fun generateAllReports() {
        val today = LocalDate.now()
        val stationId = "DniproHPS"
        val aggregateId = 1
        
        println(generateDynamicReport(stationId, today, aggregateId))
        println("\n\n")
        println(generateSchemaAnalysisReport())
        println("\n\n")
        println(generateCassandraEffectivenessReport())
    }
}

/**
 * Main function for launching the report generator
 */
fun main() {
    try {
        val connection = CassandraConnection()
        val session = connection.getSession()
        
        val repository = HydropowerRepository(session)
        val analyzer = DataAnalyzer(repository)
        val reportGenerator = ReportGenerator(repository, analyzer)
        
        reportGenerator.generateAllReports()
        
        connection.close()
    } catch (e: Exception) {
        println("Error generating report: ${e.message}")
        e.printStackTrace()
    }
}