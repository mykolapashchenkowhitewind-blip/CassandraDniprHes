package com.dniprohes.util

import com.datastax.oss.driver.api.core.CqlSession
import java.io.File
import java.nio.file.Paths

/**
 * u0423u0442u0438u043bu0456u0442u0430 u0434u043bu044f u0456u043du0456u0446u0456u0430u043bu0456u0437u0430u0446u0456u0457 u0441u0445u0435u043cu0438 u0431u0430u0437u0438 u0434u0430u043du0438u0445 Cassandra
 */
class SchemaInitializer {
    
    /**
     * u0406u043du0456u0446u0456u0430u043bu0456u0437u0443u0454 u0441u0445u0435u043cu0443 u0431u0430u0437u0438 u0434u0430u043du0438u0445 u0437u0430 u0434u043eu043fu043eu043cu043eu0433u043eu044e SQL-u0444u0430u0439u043bu0443
     * 
     * @param session u0410u043au0442u0438u0432u043du0430 u0441u0435u0441u0456u044f Cassandra
     * @param schemaPath u0428u043bu044fu0445 u0434u043e u0444u0430u0439u043bu0443 u0441u0445u0435u043cu0438 (u044fu043au0449u043e u043du0435 u0432u043au0430u0437u0430u043du043e, u0432u0438u043au043eu0440u0438u0441u0442u043eu0432u0443u0454u0442u044cu0441u044f u0437u0430 u0437u0430u043cu043eu0432u0447u0443u0432u0430u043du043du044fu043c)
     */
    fun initializeSchema(session: CqlSession, schemaPath: String? = null) {
        val path = schemaPath ?: javaClass.classLoader.getResource("schema.cql")?.path
            ?: throw IllegalArgumentException("u0424u0430u0439u043b u0441u0445u0435u043cu0438 u043du0435 u0437u043du0430u0439u0434u0435u043du043e")
        
        val schemaFile = File(path)
        if (!schemaFile.exists()) {
            throw IllegalArgumentException("u0424u0430u0439u043b u0441u0445u0435u043cu0438 u043du0435 u0456u0441u043du0443u0454: $path")
        }
        
        println("u0417u0430u0432u0430u043du0442u0430u0436u0435u043du043du044f u0441u0445u0435u043cu0438 u0437 u0444u0430u0439u043bu0443: $path")
        
        // u0420u043eu0437u0434u0456u043bu044fu0454u043cu043e u0444u0430u0439u043b u043du0430 u043eu043au0440u0435u043cu0456 SQL-u0437u0430u043fu0438u0442u0438
        val schemaContent = schemaFile.readText()
        val statements = schemaContent.split(";").filter { it.trim().isNotEmpty() }
        
        println("u0412u0438u043au043eu043du0430u043du043du044f ${statements.size} SQL-u0437u0430u043fu0438u0442u0456u0432...")
        
        // u0412u0438u043au043eu043du0443u0454u043cu043e u043au043eu0436u0435u043d u0437u0430u043fu0438u0442
        for (statement in statements) {
            try {
                session.execute(statement.trim() + ";")
            } catch (e: Exception) {
                println("u041fu043eu043cu0438u043bu043au0430 u043fu0440u0438 u0432u0438u043au043eu043du0430u043du043du0456 u0437u0430u043fu0438u0442u0443: ${e.message}")
                println("u0417u0430u043fu0438u0442: ${statement.trim()}")
            }
        }
        
        println("u0421u0445u0435u043cu0430 u0431u0430u0437u0438 u0434u0430u043du0438u0445 u0456u043du0456u0446u0456u0430u043bu0456u0437u043eu0432u0430u043du0430 u0443u0441u043fu0456u0448u043du043e.")
    }
}