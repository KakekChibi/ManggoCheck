package com.example.manggocheck.ui.diagnosis

import android.graphics.Typeface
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
import com.google.android.material.card.MaterialCardView
import com.google.android.material.checkbox.MaterialCheckBox
import com.google.android.material.color.MaterialColors

class DiagnosisFragment : Fragment() {
    private val selectedCodes = linkedSetOf<String>()

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View =
        inflater.inflate(R.layout.fragment_diagnosis, container, false)

    private fun dp(value: Int): Int = (value * resources.displayMetrics.density).toInt()

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val options = view.findViewById<LinearLayout>(R.id.layout_symptom_options)
        val countText = view.findViewById<TextView>(R.id.text_selection_count)
        val messageText = view.findViewById<TextView>(R.id.text_diagnosis_message)
        val runButton = view.findViewById<MaterialButton>(R.id.button_run_diagnosis)

        fun refresh() {
            countText.text = "${selectedCodes.size} dari 5 gejala dipilih"
            runButton.isEnabled = selectedCodes.size in 4..5
            messageText.text = when {
                selectedCodes.size < 4 -> "Pilih minimal 4 gejala untuk melanjutkan."
                selectedCodes.size == 5 -> "Batas pilihan tercapai. Anda dapat mulai melakukan diagnosis."
                else -> "Pilihan sudah cukup. Anda dapat memilih satu gejala lagi atau langsung diagnosis."
            }
        }

        fun addSectionHeader(title: String, subtitle: String) {
            val header = LinearLayout(requireContext()).apply {
                orientation = LinearLayout.VERTICAL
                setPadding(0, dp(18), 0, dp(8))
            }
            val heading = TextView(requireContext()).apply {
                text = title
                textSize = 16f
                setTypeface(typeface, Typeface.BOLD)
                setTextColor(MaterialColors.getColor(options, com.google.android.material.R.attr.colorPrimary))
            }
            val description = TextView(requireContext()).apply {
                text = subtitle
                textSize = 12f
                setTextColor(MaterialColors.getColor(options, com.google.android.material.R.attr.colorOnSurfaceVariant))
                setPadding(0, dp(3), 0, 0)
            }
            header.addView(heading)
            header.addView(description)
            options.addView(header)
        }

        addSectionHeader("Kondisi Daun", "Pilih gejala yang terlihat pada daun mangga.")

        ExpertSystemData.symptoms.forEach { symptom ->
            val number = symptom.code.removePrefix("G").toInt()
            if (number == 15) {
                addSectionHeader("Kondisi Ranting dan Batang", "Pilih gejala yang terlihat pada ranting atau batang.")
            }
            if (number == 22) {
                addSectionHeader("Kondisi Daun", "Pilih gejala yang terlihat pada daun mangga.")
            }

            val checkbox = MaterialCheckBox(requireContext()).apply {
                text = symptom.name
                textSize = 14f
                minHeight = dp(54)
                setPadding(dp(12), dp(8), dp(12), dp(8))
                setTextColor(MaterialColors.getColor(options, com.google.android.material.R.attr.colorOnSurface))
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

            val card = MaterialCardView(requireContext()).apply {
                radius = dp(12).toFloat()
                cardElevation = 0f
                strokeWidth = dp(1)
                strokeColor = MaterialColors.getColor(options, com.google.android.material.R.attr.colorOutline)
                setCardBackgroundColor(MaterialColors.getColor(options, com.google.android.material.R.attr.colorSurface))
                useCompatPadding = false
                addView(
                    checkbox,
                    ViewGroup.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.WRAP_CONTENT
                    )
                )
            }
            val cardParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply {
                bottomMargin = dp(8)
            }
            options.addView(card, cardParams)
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

            val navOptions = NavOptions.Builder()
                .setPopUpTo(R.id.navigation_home, false)
                .setLaunchSingleTop(true)
                .build()

            findNavController().navigate(
                R.id.action_diagnosis_input_to_diagnosis_detail,
                args,
                navOptions
            )
        }

        refresh()
    }

    override fun onDestroyView() {
        selectedCodes.clear()
        super.onDestroyView()
    }
}
