package com.example.manggocheck.ui.diagnosis

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.navigation.NavOptions
import androidx.navigation.fragment.findNavController
import com.example.manggocheck.R
import com.google.android.material.button.MaterialButton

class DiagnosisDetailFragment : Fragment() {
    private var currentHistoryId: String? = null
    private var openedFromHistory = false

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View =
        inflater.inflate(R.layout.fragment_diagnosis_detail, container, false)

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
            names.isEmpty() -> "Hasil diagnosis belum dapat ditentukan berdasarkan kombinasi gejala yang dipilih. Periksa kembali kondisi tanaman atau konsultasikan dengan ahli tanaman."
            names.size == 1 -> "Berdasarkan gejala yang Anda pilih, hasil diagnosis menunjukkan:"
            else -> "Terdapat beberapa kemungkinan penyakit berdasarkan gejala yang Anda pilih:"
        }

        val resultContainer = view.findViewById<LinearLayout>(R.id.layout_disease_results)
        resultContainer.removeAllViews()
        names.forEachIndexed { index, name ->
            val card = TextView(requireContext()).apply {
                text = name + "\n\n" + descriptions.getOrNull(index).orEmpty()
                textSize = 16f
                setTextColor(resources.getColor(android.R.color.black, null))
                setPadding(20, 20, 20, 20)
                setBackgroundResource(android.R.drawable.dialog_holo_light_frame)
            }
            val params = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
            params.bottomMargin = 12
            resultContainer.addView(card, params)
        }

        view.findViewById<TextView>(R.id.text_selected_symptoms).text =
            symptoms.joinToString("\n") { "• $it" }

        val backButton = view.findViewById<MaterialButton>(R.id.button_back_history)
        backButton.text = if (openedFromHistory) "Kembali ke Riwayat" else "Selesai"
        backButton.setOnClickListener {
            if (openedFromHistory) navigateToHistory() else navigateToHome()
        }

        view.findViewById<MaterialButton>(R.id.button_delete_history).setOnClickListener {
            val id = currentHistoryId
            if (id == null) {
                if (openedFromHistory) navigateToHistory() else navigateToHome()
            } else {
                AlertDialog.Builder(requireContext())
                    .setTitle("Hapus hasil diagnosis?")
                    .setMessage("Hasil ini akan dihapus dari riwayat diagnosis.")
                    .setNegativeButton("Batal", null)
                    .setPositiveButton("Hapus") { _, _ ->
                        DiagnosisHistoryStore.delete(requireContext(), id)
                        if (openedFromHistory) navigateToHistory() else navigateToHome()
                    }
                    .show()
            }
        }
    }

    private fun navigateToHistory() {
        val navController = findNavController()
        val returnedToHistory = navController.popBackStack(R.id.navigation_diagnosis, false)
        if (!returnedToHistory) {
            navController.navigate(
                R.id.navigation_diagnosis,
                null,
                NavOptions.Builder()
                    .setPopUpTo(R.id.navigation_home, false)
                    .setLaunchSingleTop(true)
                    .build()
            )
        }
    }

    private fun navigateToHome() {
        val navController = findNavController()
        if (!navController.popBackStack(R.id.navigation_home, false)) {
            navController.navigate(
                R.id.navigation_home,
                null,
                NavOptions.Builder()
                    .setPopUpTo(R.id.mobile_navigation, true)
                    .setLaunchSingleTop(true)
                    .build()
            )
        }
    }
}