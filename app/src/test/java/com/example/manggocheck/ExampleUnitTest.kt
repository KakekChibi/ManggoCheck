package com.example.manggocheck

import com.example.manggocheck.ui.diagnosis.ForwardChainingEngine
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ExampleUnitTest {

    @Test
    fun arbitraryThreeAnthracnoseSymptomsShouldDiagnoseAnthracnose() {
        val result = ForwardChainingEngine.diagnose(setOf("G01", "G02", "G04"))

        assertEquals(listOf("P01"), result.candidates.map { it.disease.code })
        assertEquals(3, result.candidates.first().matchedSymptomCodes.size)
    }

    @Test
    fun fewerThanThreeMatchingSymptomsShouldNotProduceDiagnosis() {
        val result = ForwardChainingEngine.diagnose(setOf("G01", "G02", "G15", "G17"))

        assertTrue(result.candidates.isEmpty())
    }

    @Test
    fun diseaseWithMostMatchingSymptomsShouldBeSelected() {
        val result = ForwardChainingEngine.diagnose(
            setOf("G01", "G02", "G04", "G05", "G15")
        )

        assertEquals(listOf("P01"), result.candidates.map { it.disease.code })
        assertEquals(4, result.candidates.first().matchedSymptomCodes.size)
    }

    @Test
    fun threeDiplodiaSymptomsShouldDiagnoseDiplodia() {
        val result = ForwardChainingEngine.diagnose(setOf("G15", "G17", "G20"))

        assertEquals(listOf("P03"), result.candidates.map { it.disease.code })
    }
}
