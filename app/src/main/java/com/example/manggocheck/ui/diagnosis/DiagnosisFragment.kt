package com.example.manggocheck.ui.diagnosis

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.example.manggocheck.R
import com.google.android.material.button.MaterialButton
import com.google.android.material.checkbox.MaterialCheckBox

class DiagnosisFragment : Fragment() {
    private val selectedCodes = linkedSetOf<String>()

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View =
        inflater.inflate(R.layout.fragment_diagnosis, container, false)

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val options = view.findViewById<LinearLayout>(R.id.layout_symptom_options)
        val countText = view.findViewById<TextView>(R.id.text_selection_count)
        val messageText = view.findViewById<TextView>(R.id.text_diagnosis_message)
        val runButton = view.findViewById<MaterialButton>(R.id.button_run_diagnosis)

        fun refresh() {
            countText.text = "Gejala dipilih: ${selectedCodes.size} dari 5 (minimal 4)"
            runButton.isEnabled = selectedCodes.size in 4..5
            messageText.text = if (selectedCodes.size < 4) {
                "Pilih minimal 4 gejala untuk melanjutkan."
            } else {
                "Periksa kembali pilihan gejala sebelum memproses diagnosis."
            }
        }

        ExpertSystemData.diseases.forEachIndexed { index, disease ->
            val header = TextView(requireContext()).apply {
                text = "${disease.code} — ${disease.name}"
                textSize = 17f
                setTypeface(null, android.graphics.Typeface.BOLD)
                setTextColor(resources.getColor(com.google.android.material.R.color.design_default_color_primary, null))
                setPadding(0, if (index == 0) 12 else 22, 0, 6)
            }
            options.addView(header)

            val range = when (disease.code) {
                "P01" -> 1..7
                "P02" -> 8..14
                "P03" -> 15..21
                "P04" -> 22..28
                "P05" -> 29..36
                else -> 37..43
            }
            ExpertSystemData.symptoms.filter {
                it.code.removePrefix("G").toInt() in range
            }.forEach { symptom ->
                val checkbox = MaterialCheckBox(requireContext()).apply {
                    text = "${symptom.code} — ${symptom.name}\n${symptom.description}"
                    textSize = 14f
                    setPadding(4, 8, 4, 8)
                    setOnCheckedChangeListener { button, checked ->
                        if (checked && selectedCodes.size >= 5) {
                            button.isChecked = false
                            Toast.makeText(requireContext(), "Maksimal 5 gejala dapat dipilih.", Toast.LENGTH_SHORT).show()
                        } else {
                            if (checked) selectedCodes.add(symptom.code) else selectedCodes.remove(symptom.code)
                            refresh()
                        }
                    }
                }
                options.addView(checkbox)
            }
        }

        runButton.setOnClickListener {
            val result = ForwardChainingEngine.diagnose(selectedCodes)
            if (result.candidates.isEmpty()) {
                messageText.text = "Belum ada aturan yang cocok. Periksa kembali gejala yang dipilih atau konsultasikan dengan ahli tanaman."
                return@setOnClickListener
            }
            val args = Bundle().apply {
                putStringArrayList("diseaseNames", ArrayList(result.candidates.map { it.disease.name }))
                putStringArrayList("diseaseCodes", ArrayList(result.candidates.map { it.disease.code }))
                putStringArrayList("diseaseDescriptions", ArrayList(result.candidates.map { it.disease.description }))
                putIntegerArrayList("ruleCounts", ArrayList(result.candidates.map { it.matchedRules.size }))
                putStringArrayList("matchedRules", ArrayList(result.candidates.map { score -> score.matchedRules.joinToString(", ") { it.code } }))
                putStringArrayList("selectedSymptoms", ArrayList(result.selectedSymptoms.map { "${it.code} — ${it.name}" }))
            }
            findNavController().navigate(R.id.action_diagnosis_to_diagnosis_detail, args)
        }
        refresh()
    }

    override fun onDestroyView() {
        selectedCodes.clear()
        super.onDestroyView()
    }
}