package com.dniprohes.service

import com.dniprohes.model.AggregateOperational
import com.dniprohes.model.PowerAnalysisResult
import com.dniprohes.repository.HydropowerRepository
import java.time.LocalDate

/**
 * Клас для аналізу даних гідроелектростанцій
 */
class DataAnalyzer(private val repository: HydropowerRepository) {
    
    /**
     * Аналізує потужність гідроагрегату за годинами
     * Згідно з підваріантом В (Динамічний)
     * 
     * @param stationId Ідентифікатор станції
     * @param date Дата
     * @param aggregateId Ідентифікатор агрегату
     * @return Результат аналізу потужності
     */
    fun analyzePowerByHour(stationId: String, date: LocalDate, aggregateId: Int): PowerAnalysisResult {
        // Отримуємо дані з репозиторію
        val data = repository.getAggregateDataForDayAndId(stationId, date, aggregateId)
            .sortedBy { it.timestamp }
        
        if (data.isEmpty()) {
            return PowerAnalysisResult(emptyMap(), 0f, 0, 0f, 0)
        }
        
        // Групуємо дані по годинах і обчислюємо середню потужність
        val powerByHour = data.groupBy { it.timestamp.hour }
            .mapValues { (_, values) -> values.map { it.power }.average().toFloat() }
        
        // Знаходимо мінімальне і максимальне значення
        val minPowerEntry = powerByHour.entries.minByOrNull { it.value } ?: mapOf(0 to 0f).entries.first()
        val maxPowerEntry = powerByHour.entries.maxByOrNull { it.value } ?: mapOf(0 to 0f).entries.first()
        
        return PowerAnalysisResult(
            powerByHour = powerByHour,
            minPower = minPowerEntry.value,
            minHour = minPowerEntry.key,
            maxPower = maxPowerEntry.value,
            maxHour = maxPowerEntry.key
        )
    }
    
    /**
     * Знаходить середню потужність за день
     * 
     * @param stationId Ідентифікатор станції
     * @param date Дата
     * @return Середня потужність
     */
    fun getAveragePowerForDay(stationId: String, date: LocalDate): Float {
        val data = repository.getAggregateDataForDay(stationId, date)
        return if (data.isNotEmpty()) {
            data.map { it.power }.average().toFloat()
        } else {
            0f
        }
    }
    
    /**
     * Знаходить загальне виробництво за день
     * 
     * @param stationId Ідентифікатор станції
     * @param date Дата
     * @return Загальне виробництво
     */
    fun getTotalProductionForDay(stationId: String, date: LocalDate): Float {
        val data = repository.getAggregateDataForDay(stationId, date)
        // Припускаємо, що дані за кожну годину, тому просто сумуємо всі значення
        return data.sumOf { it.power.toDouble() }.toFloat()
    }
    
    /**
     * Генерує текстовий звіт про результати аналізу
     * 
     * @param stationId Ідентифікатор станції
     * @param date Дата
     * @param aggregateId Ідентифікатор агрегату
     * @return Текстовий звіт
     */
    fun generateDailyReport(stationId: String, date: LocalDate, aggregateId: Int): String {
        val analysisResult = analyzePowerByHour(stationId, date, aggregateId)
        val averagePower = getAveragePowerForDay(stationId, date)
        val totalProduction = getTotalProductionForDay(stationId, date)
        
        val sb = StringBuilder()
        sb.appendLine("Щоденний звіт по станції: $stationId, дата: $date")
        sb.appendLine("Агрегат #$aggregateId")
        sb.appendLine("----------------------------------")
        sb.appendLine("Загальне виробництво: ${totalProduction.toInt()} МВт*г")
        sb.appendLine("Середня потужність: ${averagePower.toInt()} МВт")
        sb.appendLine("")
        sb.appendLine("Аналіз потужності за годинами:")
        sb.appendLine("Година\tПотужність (МВт)")
        sb.appendLine("----------------------------------")
        
        for (hour in 0..23) {
            val power = analysisResult.powerByHour[hour] ?: 0f
            sb.appendLine("$hour:00\t${power.toInt()}")
        }
        
        sb.appendLine("")
        sb.appendLine(analysisResult.generateReport())
        
        return sb.toString()
    }
}