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
    fun eachOfTheSixDiseaseGroupsShouldBeRecognizedWithThreeSymptoms() {
        val cases = mapOf(
            "P01" to setOf("G01", "G02", "G04"),
            "P02" to setOf("G08", "G10", "G14"),
            "P03" to setOf("G15", "G17", "G20"),
            "P04" to setOf("G22", "G24", "G27"),
            "P05" to setOf("G29", "G32", "G36"),
            "P06" to setOf("G37", "G41", "G42")
        )

        cases.forEach { (expectedDisease, selectedSymptoms) ->
            val result = ForwardChainingEngine.diagnose(selectedSymptoms)
            assertEquals(
                "Gejala untuk $expectedDisease seharusnya menghasilkan diagnosis yang sesuai",
                listOf(expectedDisease),
                result.candidates.map { it.disease.code }
            )
        }
    }

    @Test
    fun threeDiplodiaSymptomsShouldDiagnoseDiplodia() {
        val result = ForwardChainingEngine.diagnose(setOf("G15", "G17", "G20"))

        assertEquals(listOf("P03"), result.candidates.map { it.disease.code })
    }
}
