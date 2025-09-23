package com.example.yamasofttask.domain.validation

import java.util.Calendar

object VehicleValidator {
    // Visible constraints
    const val MIN_YEAR: Int = 1960
    const val VIN_MIN_LENGTH: Int = 11
    const val VIN_MAX_LENGTH: Int = 17

    data class Errors(
        val makeError: String? = null,
        val modelError: String? = null,
        val yearError: String? = null,
        val vinError: String? = null,
    ) {
        val isValid: Boolean get() =
            makeError == null && modelError == null && yearError == null && vinError == null
    }

    fun validateMake(make: String): String? =
        if (make.isBlank()) "Required" else null

    fun validateModel(model: String): String? =
        if (model.isBlank()) "Required" else null

    fun validateYear(yearText: String): String? {
        val currentYear = Calendar.getInstance().get(Calendar.YEAR) + 1
        val y = yearText.toIntOrNull()
        return when {
            yearText.isBlank() -> "Required"
            y == null -> "Invalid year"
            y < MIN_YEAR || y > currentYear -> "Year must be between $MIN_YEAR and $currentYear"
            else -> null
        }
    }

    fun validateVin(vin: String): String? {
        if (vin.isBlank()) return null
        return if (vin.length !in VIN_MIN_LENGTH..VIN_MAX_LENGTH) "VIN length should be $VIN_MIN_LENGTH-$VIN_MAX_LENGTH" else null
    }

    fun validateAll(
        make: String,
        model: String,
        yearText: String,
        vin: String,
    ): Errors {
        return Errors(
            makeError = validateMake(make),
            modelError = validateModel(model),
            yearError = validateYear(yearText),
            vinError = validateVin(vin),
        )
    }

    // Helper texts to show in UI
    fun yearHelperText(): String {
        val max = Calendar.getInstance().get(Calendar.YEAR) + 1
        return "Allowed: $MIN_YEAR–$max"
    }

    fun vinHelperText(): String = "Length: $VIN_MIN_LENGTH–$VIN_MAX_LENGTH (optional)"
}
