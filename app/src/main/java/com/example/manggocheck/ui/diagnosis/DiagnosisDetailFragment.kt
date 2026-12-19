package com.example.manggocheck.ui.diagnosis

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.navigation.NavOptions
import androidx.navigation.fragment.findNavController
import com.example.manggocheck.R
import com.google.android.material.button.MaterialButton

class DiagnosisDetailFragment : Fragment() {
    private var currentHistoryId: String? = null
    private var openedFromHistory = false

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View = inflater.inflate(R.layout.fragment_diagnosis_detail, container, false)

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        currentHistoryId = arguments?.getString("historyId")
        openedFromHistory = arguments?.getBoolean("fromHistory", false) ?: false
        val record = currentHistoryId?.let { DiagnosisHistoryStore.get(requireContext(), it) }

        val names = record?.diseaseNames
            ?: arguments?.getStringArrayList("diseaseNames").orEmpty()
        val symptoms = record?.selectedSymptoms
            ?: arguments?.getStringArrayList("selectedSymptoms").orEmpty()

        view.findViewById<TextView>(R.id.text_diagnosis_summary).text = when {
            names.isEmpty() -> "Kombinasi gejala yang dipilih belum menunjukkan kecocokan dengan penyakit yang tersedia. Silakan pilih ulang gejala yang paling sesuai dengan kondisi tanaman."
            names.size == 1 -> "Berdasarkan gejala yang Anda pilih, kemungkinan penyakit pada tanaman mangga adalah:"
            else -> "Berdasarkan gejala yang Anda pilih, terdapat beberapa kemungkinan penyakit:"
        }

        val resultContainer = view.findViewById<LinearLayout>(R.id.layout_disease_results)
        resultContainer.removeAllViews()

        if (names.isEmpty()) {
            addDiseaseName(resultContainer, "Diagnosis belum dapat ditentukan", isUndetermined = true)
        } else {
            names.forEach { name -> addDiseaseName(resultContainer, name) }
        }

        view.findViewById<TextView>(R.id.text_selected_symptoms).text =
            symptoms.joinToString("\n\n") { "•  $it" }
                .ifBlank { "Tidak ada gejala yang tersimpan." }

        val primaryButton = view.findViewById<MaterialButton>(R.id.button_back_history)
        primaryButton.text = when {
            openedFromHistory -> "Kembali ke Riwayat"
            names.isEmpty() -> "Pilih Ulang Gejala"
            else -> "Kembali ke Riwayat"
        }
        primaryButton.setOnClickListener {
            when {
                openedFromHistory || names.isNotEmpty() -> navigateToHistory()
                else -> navigateToSymptomSelection()
            }
        }

        // Tombol ini secara langsung membuka tab/halaman Library yang berisi daftar penyakit.
        view.findViewById<MaterialButton>(R.id.button_disease_list).setOnClickListener {
            findNavController().navigate(
                R.id.navigation_library,
                null,
                NavOptions.Builder()
                    .setLaunchSingleTop(true)
                    .build()
            )
        }
    }

    private fun addDiseaseName(
        container: LinearLayout,
        name: String,
        isUndetermined: Boolean = false
    ) {
        val text = TextView(requireContext()).apply {
            this.text = name
            textSize = if (isUndetermined) 21f else 26f
            setTextColor(android.graphics.Color.parseColor("#263B20"))
            setTypeface(null, android.graphics.Typeface.BOLD)
            setLineSpacing(dp(2).toFloat(), 1f)
        }
        val params = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        ).apply {
            bottomMargin = dp(3)
        }
        container.addView(text, params)
    }

    private fun navigateToHistory() {
        findNavController().navigate(
            R.id.navigation_diagnosis,
            null,
            NavOptions.Builder()
                .setPopUpTo(R.id.navigation_home, false)
                .setLaunchSingleTop(true)
                .build()
        )
    }

    private fun navigateToSymptomSelection() {
        findNavController().navigate(
            R.id.navigation_diagnosis_input,
            null,
            NavOptions.Builder()
                .setPopUpTo(R.id.navigation_home, false)
                .setLaunchSingleTop(true)
                .build()
        )
    }

    private fun dp(value: Int): Int =
        (value * resources.displayMetrics.density).toInt()
}
