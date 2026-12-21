package com.example.manggocheck.ui.diagnosis

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.util.UUID

data class DiagnosisHistoryRecord(
    val id: String,
    val timestamp: Long,
    val diseaseNames: List<String>,
    val diseaseDescriptions: List<String>,
    val selectedSymptoms: List<String>,
    val imagePath: String? = null
)

object DiagnosisHistoryStore {
    private const val PREFS_NAME = "manggocheck_diagnosis_history"
    private const val KEY_RECORDS = "records"

    private fun preferences(context: Context) =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun getAll(context: Context): List<DiagnosisHistoryRecord> {
        val raw = preferences(context).getString(KEY_RECORDS, "[]") ?: "[]"
        return try {
            val array = JSONArray(raw)
            buildList {
                for (index in 0 until array.length()) {
                    val item = array.optJSONObject(index) ?: continue
                    add(
                        DiagnosisHistoryRecord(
                            id = item.optString("id"),
                            timestamp = item.optLong("timestamp"),
                            diseaseNames = item.optJSONArray("diseaseNames").toStringList(),
                            diseaseDescriptions = item.optJSONArray("diseaseDescriptions").toStringList(),
                            selectedSymptoms = item.optJSONArray("selectedSymptoms").toStringList(),
                            imagePath = item.optString("imagePath").takeIf { it.isNotBlank() && it != "null" }
                        )
                    )
                }
            }.sortedByDescending { it.timestamp }
        } catch (_: Exception) {
            emptyList()
        }
    }

    fun get(context: Context, id: String): DiagnosisHistoryRecord? =
        getAll(context).firstOrNull { it.id == id }

    fun save(
        context: Context,
        diseaseNames: List<String>,
        diseaseDescriptions: List<String>,
        selectedSymptoms: List<String>,
        imagePath: String? = null
    ): String {
        val record = DiagnosisHistoryRecord(
            id = UUID.randomUUID().toString(),
            timestamp = System.currentTimeMillis(),
            diseaseNames = diseaseNames,
            diseaseDescriptions = diseaseDescriptions,
            selectedSymptoms = selectedSymptoms,
            imagePath = imagePath
        )
        val records = getAll(context).toMutableList()
        records.add(0, record)
        persist(context, records)
        return record.id
    }

    fun delete(context: Context, id: String) {
        val records = getAll(context)
        val removed = records.firstOrNull { it.id == id }
        val remaining = records.filterNot { it.id == id }
        persist(context, remaining)
        val imagePath = removed?.imagePath
        if (!imagePath.isNullOrBlank() && remaining.none { it.imagePath == imagePath }) {
            runCatching { File(imagePath).delete() }
        }
    }

    private fun persist(context: Context, records: List<DiagnosisHistoryRecord>) {
        val array = JSONArray()
        records.forEach { record ->
            array.put(
                JSONObject().apply {
                    put("id", record.id)
                    put("timestamp", record.timestamp)
                    put("diseaseNames", record.diseaseNames.toJsonArray())
                    put("diseaseDescriptions", record.diseaseDescriptions.toJsonArray())
                    put("selectedSymptoms", record.selectedSymptoms.toJsonArray())
                    put("imagePath", record.imagePath)
                }
            )
        }
        preferences(context).edit().putString(KEY_RECORDS, array.toString()).apply()
    }

    private fun List<String>.toJsonArray(): JSONArray = JSONArray().also { array ->
        forEach { array.put(it) }
    }

    private fun JSONArray?.toStringList(): List<String> {
        if (this == null) return emptyList()
        return buildList {
            for (index in 0 until length()) add(optString(index))
        }
    }
}
