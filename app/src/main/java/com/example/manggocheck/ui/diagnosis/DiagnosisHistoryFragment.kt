package com.example.manggocheck.ui.diagnosis

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.example.manggocheck.R
import com.google.android.material.button.MaterialButton
import com.google.android.material.card.MaterialCardView
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class DiagnosisHistoryFragment : Fragment() {

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View = inflater.inflate(R.layout.fragment_diagnosis_history, container, false)

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        view.findViewById<MaterialButton>(R.id.button_new_diagnosis).setOnClickListener {
            findNavController().navigate(R.id.action_history_to_diagnosis_input)
        }
        renderHistory(view)
    }

    override fun onResume() {
        super.onResume()
        view?.let(::renderHistory)
    }

    private fun renderHistory(root: View) {
        val container = root.findViewById<LinearLayout>(R.id.layout_history_items)
        val emptyText = root.findViewById<TextView>(R.id.text_history_empty)
        container.removeAllViews()

        val records = DiagnosisHistoryStore.getAll(requireContext())
        emptyText.visibility = if (records.isEmpty()) View.VISIBLE else View.GONE

        records.forEach { record ->
            val card = MaterialCardView(requireContext()).apply {
                radius = 18f
                cardElevation = 2f
                strokeWidth = 1
                isClickable = true
                isFocusable = true
                setOnClickListener {
                    val args = Bundle().apply { putString("historyId", record.id) }
                    findNavController().navigate(R.id.action_history_to_diagnosis_detail, args)
                }
            }

            val content = LinearLayout(requireContext()).apply {
                orientation = LinearLayout.VERTICAL
                setPadding(18, 16, 18, 14)
            }

            val diseaseText = TextView(requireContext()).apply {
                text = record.diseaseNames.takeIf { it.isNotEmpty() }?.joinToString(", ")
                    ?: "Diagnosis belum dapat ditentukan"
                textSize = 17f
                setTextColor(resources.getColor(com.google.android.material.R.color.design_default_color_primary, null))
                setTypeface(null, android.graphics.Typeface.BOLD)
            }
            content.addView(diseaseText)

            val dateText = TextView(requireContext()).apply {
                text = SimpleDateFormat("dd MMMM yyyy, HH:mm", Locale("id", "ID"))
                    .format(Date(record.timestamp))
                textSize = 13f
                setPadding(0, 6, 0, 0)
            }
            content.addView(dateText)

            val symptomText = TextView(requireContext()).apply {
                text = "Gejala: " + record.selectedSymptoms.take(3).joinToString(", ") +
                    if (record.selectedSymptoms.size > 3) " dan lainnya" else ""
                textSize = 13f
                setPadding(0, 8, 0, 8)
            }
            content.addView(symptomText)

            val deleteButton = MaterialButton(
                requireContext(),
                null,
                com.google.android.material.R.attr.materialButtonOutlinedStyle
            ).apply {
                text = "Hapus riwayat"
                isAllCaps = false
                setOnClickListener {
                    AlertDialog.Builder(requireContext())
                        .setTitle("Hapus riwayat diagnosis?")
                        .setMessage("Riwayat ini akan dihapus dari perangkat dan tidak dapat dikembalikan.")
                        .setNegativeButton("Batal", null)
                        .setPositiveButton("Hapus") { _, _ ->
                            DiagnosisHistoryStore.delete(requireContext(), record.id)
                            renderHistory(root)
                        }
                        .show()
                }
            }
            content.addView(deleteButton)

            card.addView(content)
            val params = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { bottomMargin = 14 }
            container.addView(card, params)
        }
    }
}
