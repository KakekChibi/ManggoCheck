package com.example.manggocheck.ui.diagnosis

import android.graphics.Typeface
import android.net.Uri
import java.io.File
import java.io.FileOutputStream
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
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

class DiagnosisFragment : Fragment() {
    private val selectedCodes = linkedSetOf<String>()

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View =
        inflater.inflate(R.layout.fragment_diagnosis, container, false)

    private fun dp(value: Int): Int = (value * resources.displayMetrics.density).toInt()

    private fun color(resourceId: Int): Int =
        requireContext().getColor(resourceId)

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val referenceCard = view.findViewById<MaterialCardView>(R.id.card_scan_reference)
        val referenceImage = view.findViewById<ImageView>(R.id.image_scan_reference)
        val scanImageUri = arguments?.getString("scanImageUri")
        if (!scanImageUri.isNullOrBlank()) {
            referenceImage.setImageURI(Uri.parse(scanImageUri))
            referenceCard.visibility = View.VISIBLE
        } else {
            referenceCard.visibility = View.GONE
        }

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

        fun addSectionHeader(title: String) {
            val heading = TextView(requireContext()).apply {
                text = title
                textSize = 16f
                setTypeface(typeface, Typeface.BOLD)
                setTextColor(color(R.color.mango_green))
                setPadding(0, dp(18), 0, dp(8))
            }
            options.addView(heading)
        }

        val leafSymptoms = ExpertSystemData.symptoms.filter { symptom ->
            val number = symptom.code.removePrefix("G").toInt()
            number !in 15..21
        }
        val branchAndStemSymptoms = ExpertSystemData.symptoms.filter { symptom ->
            val number = symptom.code.removePrefix("G").toInt()
            number in 15..21
        }

        addSectionHeader("Kondisi Daun")

        (leafSymptoms + branchAndStemSymptoms).forEachIndexed { index, symptom ->
            if (index == leafSymptoms.size) {
                addSectionHeader("Kondisi Ranting dan Batang")
            }

            val checkbox = MaterialCheckBox(requireContext()).apply {
                text = symptom.name
                textSize = 14f
                minHeight = dp(54)
                setPadding(dp(12), dp(8), dp(12), dp(8))
                setTextColor(color(R.color.mango_dark_green))
                buttonTintList = android.content.res.ColorStateList(
                    arrayOf(
                        intArrayOf(android.R.attr.state_checked),
                        intArrayOf()
                    ),
                    intArrayOf(
                        color(R.color.mango_green),
                        color(R.color.mango_olive)
                    )
                )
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
                strokeColor = color(R.color.mango_card_border)
                setCardBackgroundColor(color(R.color.white))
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
            val persistentImagePath = persistScanImage(scanImageUri)
            val result = ForwardChainingEngine.diagnose(selectedCodes)
            val diseaseNames = result.candidates.map { it.disease.name }
            val diseaseDescriptions = result.candidates.map { it.disease.description }
            val selectedSymptoms = result.selectedSymptoms.map { it.name }

            val historyId = DiagnosisHistoryStore.save(
                requireContext(),
                diseaseNames,
                diseaseDescriptions,
                selectedSymptoms,
                persistentImagePath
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

    private fun persistScanImage(uriString: String?): String? {
        if (uriString.isNullOrBlank()) return null
        return try {
            val sourceUri = Uri.parse(uriString)
            val sourceFile = if (sourceUri.scheme == "file") sourceUri.path?.let(::File) else null
            if (sourceFile != null && sourceFile.canonicalPath.startsWith(requireContext().filesDir.canonicalPath + File.separator)) {
                return sourceFile.absolutePath.takeIf { sourceFile.exists() }
            }
            val input = requireContext().contentResolver.openInputStream(sourceUri) ?: return null
            val destination = File(requireContext().filesDir, "diagnosis_scan_${System.currentTimeMillis()}.jpg")
            input.use { stream -> FileOutputStream(destination).use { output -> stream.copyTo(output) } }
            destination.absolutePath
        } catch (_: Exception) {
            null
        }
    }

    override fun onDestroyView() {
        selectedCodes.clear()
        super.onDestroyView()
    }
}