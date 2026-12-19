package com.example.manggocheck.ui.diagnosis

import android.os.Bundle
import android.view.Gravity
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
import com.google.android.material.card.MaterialCardView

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
        val descriptions = record?.diseaseDescriptions
            ?: arguments?.getStringArrayList("diseaseDescriptions").orEmpty()
        val symptoms = record?.selectedSymptoms
            ?: arguments?.getStringArrayList("selectedSymptoms").orEmpty()

        view.findViewById<TextView>(R.id.text_diagnosis_summary).text = when {
            names.isEmpty() -> "Hasil diagnosis belum dapat ditentukan berdasarkan kombinasi gejala yang dipilih. Silakan pilih ulang gejala yang paling sesuai dengan kondisi tanaman."
            names.size == 1 -> "Berdasarkan gejala yang Anda pilih, hasil diagnosis menunjukkan:"
            else -> "Terdapat beberapa kemungkinan penyakit berdasarkan gejala yang Anda pilih:"
        }

        val resultContainer = view.findViewById<LinearLayout>(R.id.layout_disease_results)
        val explanationContainer =
            view.findViewById<LinearLayout>(R.id.layout_diagnosis_explanations)
        resultContainer.removeAllViews()
        explanationContainer.removeAllViews()

        if (names.isEmpty()) {
            addResultTitle(resultContainer, "Diagnosis belum dapat ditentukan")
            addExplanationCard(
                explanationContainer,
                1,
                "Kombinasi gejala yang dipilih belum menunjukkan kecocokan dengan penyakit yang tersedia. Anda dapat memilih ulang gejala yang paling sesuai."
            )
        } else {
            names.forEachIndexed { index, name ->
                addResultTitle(resultContainer, name)
                val description = descriptions.getOrNull(index).orEmpty()
                if (description.isNotBlank()) {
                    addExplanationCard(explanationContainer, index + 1, description)
                }
            }
        }

        view.findViewById<TextView>(R.id.text_selected_symptoms).text =
            symptoms.joinToString("\n") { "• $it" }.ifBlank { "Tidak ada gejala yang tersimpan." }

        // Pertahankan tombol utama dan perilaku navigasi yang sudah digunakan aplikasi.
        val existingButton = view.findViewById<MaterialButton>(R.id.button_back_history)
        existingButton.text = when {
            openedFromHistory -> "Kembali ke Riwayat"
            names.isEmpty() -> "Pilih Ulang Gejala"
            else -> "Kembali ke Riwayat"
        }
        existingButton.setOnClickListener {
            when {
                openedFromHistory || names.isNotEmpty() -> navigateToHistory()
                else -> navigateToSymptomSelection()
            }
        }

        // Tombol tambahan untuk membuka Library / daftar penyakit.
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

    private fun addResultTitle(container: LinearLayout, title: String) {
        val text = TextView(requireContext()).apply {
            this.text = title
            textSize = 22f
            setTextColor(android.graphics.Color.parseColor("#1B2E0F"))
            setTypeface(null, android.graphics.Typeface.BOLD)
        }
        container.addView(text)
    }

    private fun addExplanationCard(container: LinearLayout, number: Int, description: String) {
        val card = MaterialCardView(requireContext()).apply {
            radius = dp(16).toFloat()
            cardElevation = 0f
            strokeWidth = dp(1)
            strokeColor = android.graphics.Color.parseColor("#E6E8E0")
            setCardBackgroundColor(android.graphics.Color.WHITE)
        }

        val row = LinearLayout(requireContext()).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.TOP
            setPadding(dp(12), dp(12), dp(12), dp(12))
        }

        val numberBadge = TextView(requireContext()).apply {
            text = number.toString()
            gravity = Gravity.CENTER
            textSize = 14f
            setTypeface(null, android.graphics.Typeface.BOLD)
            setTextColor(android.graphics.Color.parseColor("#2E7D32"))
            background = android.graphics.drawable.GradientDrawable().apply {
                setColor(android.graphics.Color.parseColor("#E8F5E9"))
                cornerRadius = dp(10).toFloat()
            }
        }
        row.addView(numberBadge, LinearLayout.LayoutParams(dp(28), dp(28)))

        val descriptionText = TextView(requireContext()).apply {
            text = description
            textSize = 13f
            setTextColor(android.graphics.Color.parseColor("#5A6658"))
            setLineSpacing(dp(3).toFloat(), 1f)
        }
        val descriptionParams = LinearLayout.LayoutParams(
            0,
            ViewGroup.LayoutParams.WRAP_CONTENT,
            1f
        ).apply {
            marginStart = dp(12)
        }
        row.addView(descriptionText, descriptionParams)
        card.addView(row)

        val params = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        ).apply {
            bottomMargin = dp(12)
        }
        container.addView(card, params)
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
