package com.dniprohes

import com.dniprohes.config.CassandraConnection
import com.dniprohes.repository.HydropowerRepository
import com.dniprohes.service.DataGenerator
import com.dniprohes.service.DataAnalyzer
import com.dniprohes.util.SchemaInitializer
import java.time.LocalDate
import java.time.format.DateTimeFormatter

/**
 * Головний клас програми для моделювання системи 
 * моніторингу гідроелектростанцій Дніпровського каскаду
 */
fun main() {
    println("Запуск програми моніторингу гідроелектростанцій Дніпровського каскаду")
    
    try {
        // Створюємо підключення до Cassandra
        val connection = CassandraConnection()
        val session = connection.getSession()
        
        println("Успішно підключено до Cassandra")
        
        // Ініціалізуємо схему бази даних
        val schemaInitializer = SchemaInitializer()
        schemaInitializer.initializeSchema(session)
        
        // Створюємо репозиторій, генератор даних та аналізатор
        val repository = HydropowerRepository(session)
        val dataGenerator = DataGenerator()
        val analyzer = DataAnalyzer(repository)
        
        // Використовуємо поточну дату для генерації даних
        val today = LocalDate.now()
        val dateFormatter = DateTimeFormatter.ofPattern("dd.MM.yyyy")
        println("Генерація даних за ${today.format(dateFormatter)}...")
        
        // Генеруємо оперативні дані
        println("Генерація оперативних даних для 15 гідроагрегатів на 6 станціях...")
        val operationalData = dataGenerator.generateOperationalData(today)
        
        println("Збереження ${operationalData.size} записів в базу даних...")
        operationalData.forEach { repository.saveAggregateOperational(it) }
        println("Оперативні дані збережено.")
        
        // Генеруємо дані водосховищ
        println("Генерація даних водосховищ...")
        val reservoirData = dataGenerator.generateReservoirData(today)
        reservoirData.forEach { repository.saveReservoirData(it) }
        println("Дані водосховищ збережено.")
        
        // Генеруємо щоденні звіти
        println("Генерація щоденних звітів по станціях...")
        val dailyReports = dataGenerator.generateDailyStationReports(operationalData)
        dailyReports.forEach { repository.saveDailyStationReport(it) }
        println("Щоденні звіти збережено.")
        
        // Генеруємо архівні дані
        println("Генерація архівних даних...")
        val currentYear = today.year
        
        // Варіант 1: За станцією
        val archivesByStation = dataGenerator.generateArchiveByStation(currentYear)
        archivesByStation.forEach { repository.saveArchiveByStation(it) }
        
        // Варіант 2: За сезоном
        val archivesBySeason = dataGenerator.generateArchiveBySeason(currentYear)
        archivesBySeason.forEach { repository.saveArchiveBySeason(it) }
        println("Архівні дані збережено.")
        
        // Виводимо загальну статистику
        println("\nСтатистика:")
        println("Загальна кількість згенерованих записів: ${operationalData.size}")
        
        // Аналіз підваріанту В (Динамічний)
        println("\n\n=============== Аналіз динаміки потужності (Підваріант В) ===============\n")
        
        // Для прикладу вибираємо першу станцію та перший агрегат
        val stationId = "ДніпроГЕС"
        val aggregateId = 1
        
        println("Аналіз потужності гідроагрегату #$aggregateId на станції $stationId:")
        val report = analyzer.generateDailyReport(stationId, today, aggregateId)
        println(report)
        
        // Порівняння ефективності схем первинних ключів
        println("\n=============== Порівняння схем первинних ключів ===============\n")
        println("1. За станцією: оптимальна для запитів по конкретній станції за різні періоди")
        println("2. За сезоном/роком: оптимальна для порівняльного аналізу різних станцій за певний період")
        
        println("\nВисновок:\n")
        println("Для аналітики по сезонності роботи ГЕС оптимальною є схема за сезоном/роком,")
        println("оскільки вона дозволяє швидко аналізувати та порівнювати ефективність різних станцій за один і той самий період.")
        println("Для оперативного моніторингу конкретної станції більш ефективною є схема з первинним ключем за станцією.")
        
        // Закриваємо підключення
        connection.close()
        println("\nПідключення закрито. Програма завершена.")
        
    } catch (e: Exception) {
        println("Помилка при виконанні програми: ${e.message}")
        e.printStackTrace()
    }
}