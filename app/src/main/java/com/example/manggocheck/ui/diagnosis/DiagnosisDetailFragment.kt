package com.example.manggocheck.ui.diagnosis

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.net.Uri
import android.widget.ImageView
import java.io.File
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

        val record = currentHistoryId?.let { historyId ->
            DiagnosisHistoryStore.get(requireContext(), historyId)
        }

        val imageView = view.findViewById<ImageView>(R.id.image_diagnosis_record)
        val imagePlaceholder = view.findViewById<TextView>(R.id.text_scan_placeholder)
        val imageFile = record?.imagePath?.let(::File)
        if (imageFile != null && imageFile.exists()) {
            imageView.setImageURI(Uri.fromFile(imageFile))
            imageView.visibility = View.VISIBLE
            imagePlaceholder.visibility = View.GONE
        } else {
            imageView.visibility = View.GONE
            imagePlaceholder.visibility = View.VISIBLE
        }

        val diseaseNames = record?.diseaseNames
            ?: arguments?.getStringArrayList("diseaseNames").orEmpty()

        val selectedSymptoms = record?.selectedSymptoms
            ?: arguments?.getStringArrayList("selectedSymptoms").orEmpty()

        val resultContainer =
            view.findViewById<LinearLayout>(R.id.layout_disease_results)

        // Hanya membersihkan dan mengisi container hasil diagnosis.
        // Tidak ada lagi layout_diagnosis_explanations karena bagian penjelasan dihapus.
        resultContainer.removeAllViews()

        if (diseaseNames.isEmpty()) {
            addDiseaseName(
                resultContainer,
                "Diagnosis belum dapat ditentukan",
                isUndetermined = true
            )
            view.findViewById<TextView>(R.id.text_diagnosis_summary).text =
                "Kombinasi gejala yang dipilih belum menunjukkan kecocokan dengan penyakit yang tersedia. Silakan pilih ulang gejala yang paling sesuai dengan kondisi tanaman."
        } else {
            diseaseNames.forEach { diseaseName ->
                addDiseaseName(resultContainer, diseaseName)
            }

            view.findViewById<TextView>(R.id.text_diagnosis_summary).text =
                if (diseaseNames.size == 1) {
                    "Berdasarkan gejala yang Anda pilih, kemungkinan penyakit pada tanaman mangga adalah:"
                } else {
                    "Berdasarkan gejala yang Anda pilih, terdapat beberapa kemungkinan penyakit:"
                }
        }

        view.findViewById<TextView>(R.id.text_selected_symptoms).text =
            selectedSymptoms.joinToString("\n\n") { "•  $it" }
                .ifBlank { "Tidak ada gejala yang tersimpan." }

        // Tombol utama tetap mempertahankan fungsi navigasi aplikasi.
        val primaryButton =
            view.findViewById<MaterialButton>(R.id.button_back_history)

        primaryButton.text = when {
            openedFromHistory -> "Kembali ke Riwayat"
            diseaseNames.isEmpty() -> "Pilih Ulang Gejala"
            else -> "Kembali ke Riwayat"
        }

        primaryButton.setOnClickListener {
            when {
                openedFromHistory || diseaseNames.isNotEmpty() -> navigateToHistory()
                else -> navigateToSymptomSelection()
            }
        }

        // Tombol tambahan membuka halaman Library / Daftar Penyakit.
        view.findViewById<MaterialButton>(R.id.button_disease_list)
            .setOnClickListener {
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
        val diseaseNameView = TextView(requireContext()).apply {
            text = name
            textSize = if (isUndetermined) 21f else 26f
            setTextColor(requireContext().getColor(R.color.mango_dark_green))
            setTypeface(null, android.graphics.Typeface.BOLD)
            setLineSpacing(2f, 1f)
        }

        val params = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        ).apply {
            bottomMargin = (3 * resources.displayMetrics.density).toInt()
        }

        container.addView(diseaseNameView, params)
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
        val imagePath = currentHistoryId?.let { id ->
            DiagnosisHistoryStore.get(requireContext(), id)?.imagePath
        }
        val args = Bundle().apply {
            if (!imagePath.isNullOrBlank() && File(imagePath).exists()) {
                putString("scanImageUri", Uri.fromFile(File(imagePath)).toString())
            }
        }
        findNavController().navigate(
            R.id.navigation_diagnosis_input,
            args,
            NavOptions.Builder()
                .setPopUpTo(R.id.navigation_home, false)
                .setLaunchSingleTop(true)
                .build()
        )
    }
}
