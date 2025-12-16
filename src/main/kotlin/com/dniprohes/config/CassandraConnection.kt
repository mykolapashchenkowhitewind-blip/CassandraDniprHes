package com.dniprohes.config

import com.datastax.oss.driver.api.core.CqlSession
import com.datastax.oss.driver.api.core.CqlSessionBuilder
import com.datastax.oss.driver.api.core.config.DefaultDriverOption
import com.datastax.oss.driver.api.core.config.DriverConfigLoader
import com.datastax.oss.driver.api.core.type.codec.TypeCodecs
import com.datastax.oss.driver.api.core.type.codec.registry.MutableCodecRegistry
import java.net.InetSocketAddress
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime

/**
 * Class for establishing and managing connection to Cassandra database.
 */
class CassandraConnection {
    private var session: CqlSession? = null
    
    /**
     * Gets active Cassandra connection session. If session doesn't exist or is closed,
     * creates a new session with default settings.
     *
     * @return Active Cassandra session.
     */
    fun getSession(): CqlSession {
        if (session == null || session!!.isClosed) {
            // Configuration of codecs for Java 8 data types support
            val configLoader = DriverConfigLoader.programmaticBuilder()
                .withDuration(DefaultDriverOption.REQUEST_TIMEOUT, java.time.Duration.ofSeconds(30))
                .build()
            
            val sessionBuilder = CqlSession.builder()
                .addContactPoint(InetSocketAddress("localhost", 9042))
                .withLocalDatacenter("datacenter1")
                .withConfigLoader(configLoader)
            
            // Adding keyspace
            session = sessionBuilder.build()
            
            try {
                // Attempt to create keyspace if it doesn't exist
                val keyspaceQuery = "CREATE KEYSPACE IF NOT EXISTS dniprohes WITH REPLICATION = {'class' : 'SimpleStrategy', 'replication_factor' : 1};"
                session!!.execute(keyspaceQuery)
                session!!.close()
                
                // Connection with specified keyspace
                session = sessionBuilder
                    .withKeyspace("dniprohes")
                    .build()
                
                // We'll register the codecs that are needed for this application
                try {
                    val registry = session!!.context.codecRegistry
                    
                    // Only register the basic codecs that are available in TypeCodecs
                    // This should include support for most standard Java types
                    if (registry is MutableCodecRegistry) {
                        try {
                            registry.register(TypeCodecs.TIMESTAMP)
                            registry.register(TypeCodecs.DATE)
                            registry.register(TypeCodecs.TIME)
                            // Other standard codecs should be automatically registered
                            println("Standard codecs registered successfully")
                        } catch (e: Exception) {
                            println("Warning: Could not register standard codecs: ${e.message}")
                        }
                    }
                } catch (e: Exception) {
                    println("Warning: Error registering codecs: ${e.message}")
                }
                
            } catch (e: Exception) {
                println("Error initializing keyspace: ${e.message}")
                throw e
            }
        }
        return session!!
    }
    
    /**
     * Closes the current Cassandra connection session if it exists.
     */
    fun close() {
        session?.close()
    }
}