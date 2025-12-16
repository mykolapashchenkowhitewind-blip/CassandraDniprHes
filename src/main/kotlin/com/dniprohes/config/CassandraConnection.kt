package com.dniprohes.config

import com.datastax.oss.driver.api.core.CqlSession
import com.datastax.oss.driver.api.core.CqlSessionBuilder
import com.datastax.oss.driver.api.core.config.DefaultDriverOption
import com.datastax.oss.driver.api.core.config.DriverConfigLoader
import com.datastax.oss.driver.api.core.type.codec.TypeCodecs
import com.datastax.oss.driver.api.core.type.codec.registry.CodecRegistry
import java.net.InetSocketAddress
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime

/**
 * Клас для встановлення та управління підключенням до бази даних Cassandra.
 */
class CassandraConnection {
    private var session: CqlSession? = null
    
    /**
     * Отримує активну сесію підключення до Cassandra. Якщо сесія ще не існує або закрита,
     * створює нову сесію з налаштуваннями за замовчуванням.
     *
     * @return Активна сесія Cassandra.
     */
    fun getSession(): CqlSession {
        if (session == null || session!!.isClosed) {
            // Налаштування кодеків для підтримки Java 8 типів даних
            val configLoader = DriverConfigLoader.programmaticBuilder()
                .withDuration(DefaultDriverOption.REQUEST_TIMEOUT, java.time.Duration.ofSeconds(30))
                .build()
            
            val sessionBuilder = CqlSession.builder()
                .addContactPoint(InetSocketAddress("localhost", 9042))
                .withLocalDatacenter("datacenter1")
                .withConfigLoader(configLoader)
            
            // Додавання keyspace
            session = sessionBuilder.build()
            
            try {
                // Спроба створити keyspace, якщо він не існує
                val keyspaceQuery = "CREATE KEYSPACE IF NOT EXISTS dniprohes WITH REPLICATION = {'class' : 'SimpleStrategy', 'replication_factor' : 1};"
                session!!.execute(keyspaceQuery)
                session!!.close()
                
                // Підключення з вказаним keyspace
                session = sessionBuilder
                    .withKeyspace("dniprohes")
                    .build()
                
                // Реєстрація кодеків для типів Java 8
                val registry = session!!.context.codecRegistry
                registry.register(TypeCodecs.TIMESTAMP)
                registry.register(TypeCodecs.DATE)
                registry.register(TypeCodecs.TIME)
                registry.register(TypeCodecs.LOCAL_DATE)
                registry.register(TypeCodecs.LOCAL_TIME)
                
            } catch (e: Exception) {
                println("Помилка при ініціалізації keyspace: ${e.message}")
                throw e
            }
        }
        return session!!
    }
    
    /**
     * Закриває поточну сесію підключення до Cassandra, якщо вона існує.
     */
    fun close() {
        session?.close()
    }
}