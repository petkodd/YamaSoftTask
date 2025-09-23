package com.example.yamasofttask.domain.validation

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class VehicleValidatorTest {

    @Test
    fun `validateMake requires non-blank`() {
        assertEquals("Required", VehicleValidator.validateMake(""))
        assertEquals("Required", VehicleValidator.validateMake("   "))
        assertNull(VehicleValidator.validateMake("Tesla"))
    }

    @Test
    fun `validateModel requires non-blank`() {
        assertEquals("Required", VehicleValidator.validateModel(""))
        assertEquals("Required", VehicleValidator.validateModel("   "))
        assertNull(VehicleValidator.validateModel("Model S"))
    }

    @Test
    fun `validateYear enforces bounds and format`() {
        // blank
        assertEquals("Required", VehicleValidator.validateYear(""))
        // non numeric
        assertEquals("Invalid year", VehicleValidator.validateYear("abcd"))
        // below min
        assertEquals(true, VehicleValidator.validateYear("1500")!!.startsWith("Year must be between ${VehicleValidator.MIN_YEAR}"))
        // above max (far future)
        assertEquals(true, VehicleValidator.validateYear("9999")!!.startsWith("Year must be between ${VehicleValidator.MIN_YEAR}"))
        // valid current year
        val currentYearPlusOne = java.util.Calendar.getInstance().get(java.util.Calendar.YEAR) + 1
        assertNull(VehicleValidator.validateYear(currentYearPlusOne.toString()))
        // valid typical year
        assertNull(VehicleValidator.validateYear("2020"))
    }

    @Test
    fun `validateVin allows blank and checks length 11-17`() {
        // blank allowed
        assertNull(VehicleValidator.validateVin(""))
        // too short
        assertEquals("VIN length should be 11-17", VehicleValidator.validateVin("1234567890"))
        // too long
        assertEquals("VIN length should be 11-17", VehicleValidator.validateVin("123456789012345678"))
        // edge lengths valid
        assertNull(VehicleValidator.validateVin("12345678901"))
        assertNull(VehicleValidator.validateVin("12345678901234567"))
    }

    @Test
    fun `validateAll returns no errors for valid data`() {
        val errs = VehicleValidator.validateAll(
            make = "Tesla",
            model = "Model 3",
            yearText = "2021",
            vin = "12345678901234567"
        )
        assertTrue(errs.isValid)
        assertNull(errs.makeError)
        assertNull(errs.modelError)
        assertNull(errs.yearError)
        assertNull(errs.vinError)
    }

    @Test
    fun `helper texts reflect constraints`() {
        val yearHelper = VehicleValidator.yearHelperText()
        val currentYearPlusOne = java.util.Calendar.getInstance().get(java.util.Calendar.YEAR) + 1
        assertTrue(yearHelper.contains(VehicleValidator.MIN_YEAR.toString()))
        assertTrue(yearHelper.contains(currentYearPlusOne.toString()))

        val vinHelper = VehicleValidator.vinHelperText()
        assertTrue(vinHelper.contains(VehicleValidator.VIN_MIN_LENGTH.toString()))
        assertTrue(vinHelper.contains(VehicleValidator.VIN_MAX_LENGTH.toString()))
    }
}
