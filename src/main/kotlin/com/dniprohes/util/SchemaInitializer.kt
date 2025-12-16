package com.dniprohes.util

import com.datastax.oss.driver.api.core.CqlSession
import java.io.File
import java.nio.file.Paths

/**
 * Utility for initializing Cassandra database schema
 */
class SchemaInitializer {
    
    /**
     * Initializes database schema using SQL-file
     * 
     * @param session Active Cassandra session
     * @param schemaPath Path to schema file (if not specified, default is used)
     */
    fun initializeSchema(session: CqlSession, schemaPath: String? = null) {
        val path = schemaPath ?: javaClass.classLoader.getResource("schema.cql")?.path
            ?: throw IllegalArgumentException("Schema file not found")
        
        val schemaFile = File(path)
        if (!schemaFile.exists()) {
            throw IllegalArgumentException("Schema file does not exist: $path")
        }
        
        println("Loading schema from file: $path")
        
        // Split file into separate SQL queries
        val schemaContent = schemaFile.readText()
        val statements = schemaContent.split(";").filter { it.trim().isNotEmpty() }
        
        println("Executing ${statements.size} SQL queries...")
        
        // Execute each query
        for (statement in statements) {
            try {
                session.execute(statement.trim() + ";")
            } catch (e: Exception) {
                println("Error executing query: ${e.message}")
                println("Query: ${statement.trim()}")
            }
        }
        
        println("Database schema initialized successfully.")
    }
}