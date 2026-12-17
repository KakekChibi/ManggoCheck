package com.example.manggocheck.ui.diagnosis

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.navigation.NavOptions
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
            countText.text = "Gejala dipilih: ${selectedCodes.size}/5"
            runButton.isEnabled = selectedCodes.size in 4..5
            messageText.text = when {
                selectedCodes.size < 4 -> "Pilih minimal 4 gejala untuk melakukan diagnosis."
                selectedCodes.size == 5 -> "Anda telah memilih jumlah gejala maksimal. Tekan Diagnosis untuk melihat hasil."
                else -> "Anda dapat memilih satu gejala lagi atau langsung melakukan diagnosis."
            }
        }

        val leafHeader = TextView(requireContext()).apply {
            text = "Gejala pada Daun"
            textSize = 17f
            setTypeface(null, android.graphics.Typeface.BOLD)
            setTextColor(resources.getColor(com.google.android.material.R.color.design_default_color_primary, null))
            setPadding(0, 12, 0, 6)
        }
        options.addView(leafHeader)

        val branchHeader = TextView(requireContext()).apply {
            text = "Gejala pada Ranting dan Batang"
            textSize = 17f
            setTypeface(null, android.graphics.Typeface.BOLD)
            setTextColor(resources.getColor(com.google.android.material.R.color.design_default_color_primary, null))
            setPadding(0, 22, 0, 6)
        }

        ExpertSystemData.symptoms.forEach { symptom ->
            val number = symptom.code.removePrefix("G").toInt()
            if (number == 15) options.addView(branchHeader)

            val checkbox = MaterialCheckBox(requireContext()).apply {
                text = "${symptom.name}\n${symptom.description}"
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

        runButton.setOnClickListener {
            val result = ForwardChainingEngine.diagnose(selectedCodes)
            val diseaseNames = result.candidates.map { it.disease.name }
            val diseaseDescriptions = result.candidates.map { it.disease.description }
            val selectedSymptoms = result.selectedSymptoms.map { it.name }

            val historyId = DiagnosisHistoryStore.save(
                requireContext(),
                diseaseNames,
                diseaseDescriptions,
                selectedSymptoms
            )

            val args = Bundle().apply {
                putString("historyId", historyId)
                putBoolean("fromHistory", false)
            }

            // Diagnosis is complete: remove Camera and symptom selection from the
            // back stack so Back from the result returns to Home, not to the form.
            val options = NavOptions.Builder()
                .setPopUpTo(R.id.navigation_home, false)
                .setLaunchSingleTop(true)
                .build()

            findNavController().navigate(
                R.id.action_diagnosis_input_to_diagnosis_detail,
                args,
                options
            )
        }

        refresh()
    }

    override fun onDestroyView() {
        selectedCodes.clear()
        super.onDestroyView()
    }
}