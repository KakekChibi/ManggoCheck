package com.example.manggocheck.ui.diagnosis

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.TextView
import androidx.fragment.app.Fragment
import com.example.manggocheck.R

class DiagnosisDetailFragment : Fragment() {
    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View =
        inflater.inflate(R.layout.fragment_diagnosis_detail, container, false)

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val names = arguments?.getStringArrayList("diseaseNames").orEmpty()
        val codes = arguments?.getStringArrayList("diseaseCodes").orEmpty()
        val descriptions = arguments?.getStringArrayList("diseaseDescriptions").orEmpty()
        val counts = arguments?.getIntegerArrayList("ruleCounts").orEmpty()
        val rules = arguments?.getStringArrayList("matchedRules").orEmpty()
        val symptoms = arguments?.getStringArrayList("selectedSymptoms").orEmpty()

        view.findViewById<TextView>(R.id.text_diagnosis_summary).text =
            if (names.size == 1) "Kandidat utama berdasarkan jumlah aturan terpenuhi"
            else "Hasil seri — semua kandidat dengan skor tertinggi ditampilkan"

        val resultContainer = view.findViewById<LinearLayout>(R.id.layout_disease_results)
        names.forEachIndexed { index, name ->
            val card = TextView(requireContext()).apply {
                text = "${codes.getOrNull(index).orEmpty()} — $name\n" +
                    "${descriptions.getOrNull(index).orEmpty()}\n\n" +
                    "Aturan terpenuhi: ${counts.getOrNull(index) ?: 0}\n" +
                    "Aturan: ${rules.getOrNull(index).orEmpty()}"
                textSize = 15f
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
    }
}