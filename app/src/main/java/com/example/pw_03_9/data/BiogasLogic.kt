package com.example.pw_03_9.data

import com.example.pw_03_9.data.entity.BiogasRecord

const val METHANE_ENERGY = 9.97

const val NORMAL_TEMP_MIN = 35.0
const val NORMAL_TEMP_MAX = 40.0
const val NORMAL_PH_MIN = 6.8
const val NORMAL_PH_MAX = 7.5

enum class SortType(val title: String) {
    TIME("Час"),
    TEMPERATURE("Температура"),
    GAS_FLOW("Вихід газу")
}

data class BiogasSummary(
    val recordCount: Int,
    val deviationCount: Int,
    val avgTemperature: Double,
    val avgPh: Double,
    val avgPower: Double
)

fun checkValue(text: String, name: String, min: Double, max: Double): String? {
    if (text.isBlank()) {
        return "Поле \"$name\" не заповнене"
    }
    val value = text.replace(',', '.').toDoubleOrNull()
    if (value == null || value.isNaN()) {
        return "Поле \"$name\" має містити число"
    }
    if (value < min || value > max) {
        return "Поле \"$name\" має бути від ${min.toInt()} до ${max.toInt()}"
    }
    return null
}

fun checkRecord(name: String, temperature: String, ph: String, gasFlow: String, methane: String): String? {
    if (name.isBlank()) {
        return "Введіть назву реактора"
    }
    checkValue(temperature, "Температура", 0.0, 80.0)?.let { return it }
    checkValue(ph, "pH", 0.0, 14.0)?.let { return it }
    checkValue(gasFlow, "Вихід газу", 0.0, 1000.0)?.let { return it }
    checkValue(methane, "Метан", 0.0, 100.0)?.let { return it }
    return null
}

fun toNumber(text: String): Double {
    return text.replace(',', '.').toDouble()
}

fun calculatePower(gasFlow: Double, methane: Double): Double {
    return gasFlow * methane / 100 * METHANE_ENERGY
}

fun isDeviation(record: BiogasRecord): Boolean {
    val temperatureOk = record.temperature in NORMAL_TEMP_MIN..NORMAL_TEMP_MAX
    val phOk = record.ph in NORMAL_PH_MIN..NORMAL_PH_MAX
    return !(temperatureOk && phOk)
}
