package com.dniprohes.util

import com.datastax.oss.driver.api.core.CqlSession

/**
 * Utility class to reset schema (drop and recreate tables) when schema changes
 */
class SchemaReset {
    
    /**
     * Drops all tables in the dniprohes keyspace
     */
    fun dropAllTables(session: CqlSession) {
        val tables = listOf(
            "aggregates_operational",
            "reservoir_data",
            "daily_station_reports",
            "archive_by_station",
            "archive_by_season"
        )
        
        println("Dropping all tables...")
        tables.forEach { tableName ->
            try {
                val dropQuery = "DROP TABLE IF EXISTS dniprohes.$tableName"
                session.execute(dropQuery)
                println("Table $tableName dropped successfully")
            } catch (e: Exception) {
                println("Error dropping table $tableName: ${e.message}")
            }
        }
        println("All tables dropped successfully")
    }
    
    /**
     * Resets schema by dropping all tables and recreating them
     */
    fun resetSchema(session: CqlSession) {
        // First drop all tables
        dropAllTables(session)
        
        // Then recreate them using the SchemaInitializer
        val schemaInitializer = SchemaInitializer()
        schemaInitializer.initializeSchema(session)
        
        println("Schema reset completed successfully")
    }
}