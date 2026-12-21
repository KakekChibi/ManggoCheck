package com.example.manggocheck.ui.diagnosis

import android.os.Bundle
import android.view.Gravity
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.net.Uri
import java.io.File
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
                radius = dp(20).toFloat()
                cardElevation = dp(1).toFloat()
                strokeWidth = dp(1)
                strokeColor = requireContext().getColor(R.color.mango_card_border)
                setCardBackgroundColor(requireContext().getColor(R.color.white))
                isClickable = true
                isFocusable = true
                setOnClickListener {
                    val args = Bundle().apply {
                        putString("historyId", record.id)
                        putBoolean("fromHistory", true)
                    }
                    findNavController().navigate(R.id.action_history_to_diagnosis_detail, args)
                }
            }

            val content = LinearLayout(requireContext()).apply {
                orientation = LinearLayout.VERTICAL
                setPadding(dp(12), dp(12), dp(12), dp(12))
            }

            val topRow = LinearLayout(requireContext()).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
            }

            val thumbnail = ImageView(requireContext()).apply {
                layoutParams = LinearLayout.LayoutParams(dp(76), dp(76))
                scaleType = ImageView.ScaleType.CENTER_CROP
                background = android.graphics.drawable.GradientDrawable().apply {
                    setColor(requireContext().getColor(R.color.mango_light_green))
                    cornerRadius = dp(12).toFloat()
                }
                clipToOutline = true
                val imageFile = record.imagePath?.let(::File)
                if (imageFile != null && imageFile.exists()) {
                    setImageURI(Uri.fromFile(imageFile))
                } else {
                    setImageResource(R.drawable.ic_launcher_foreground)
                    imageTintList = android.content.res.ColorStateList.valueOf(
                        requireContext().getColor(R.color.mango_olive)
                    )
                }
                contentDescription = "Foto pemeriksaan"
            }
            topRow.addView(thumbnail)

            val textColumn = LinearLayout(requireContext()).apply {
                orientation = LinearLayout.VERTICAL
                setPadding(dp(14), 0, dp(6), 0)
                layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
            }

            val diseaseText = TextView(requireContext()).apply {
                text = record.diseaseNames.takeIf { it.isNotEmpty() }?.joinToString(", ")
                    ?: "Diagnosis belum dapat ditentukan"
                textSize = 15f
                setTextColor(requireContext().getColor(R.color.mango_dark_green))
                setTypeface(null, android.graphics.Typeface.BOLD)
                maxLines = 2
            }
            textColumn.addView(diseaseText)

            val dateText = TextView(requireContext()).apply {
                text = SimpleDateFormat("dd MMM yyyy • HH:mm", Locale("id", "ID"))
                    .format(Date(record.timestamp))
                textSize = 12f
                setTextColor(requireContext().getColor(R.color.mango_olive))
                setPadding(0, dp(5), 0, 0)
            }
            textColumn.addView(dateText)
            topRow.addView(textColumn)

            val isFound = record.diseaseNames.isNotEmpty()
            val statusBadge = TextView(requireContext()).apply {
                text = if (isFound) "Ditemukan" else "Belum\nditemukan"
                textSize = 10f
                setTypeface(null, android.graphics.Typeface.BOLD)
                gravity = Gravity.CENTER
                setPadding(dp(8), dp(5), dp(8), dp(5))
                setTextColor(requireContext().getColor(if (isFound) R.color.mango_green else R.color.mango_olive))
                background = android.graphics.drawable.GradientDrawable().apply {
                    setColor(requireContext().getColor(R.color.mango_light_green))
                    cornerRadius = dp(20).toFloat()
                }
            }
            topRow.addView(statusBadge)
            content.addView(topRow)

            val symptomText = TextView(requireContext()).apply {
                text = "Gejala: " + record.selectedSymptoms.take(3).joinToString(", ") +
                    if (record.selectedSymptoms.size > 3) " dan lainnya" else ""
                textSize = 12f
                setTextColor(requireContext().getColor(R.color.mango_olive))
                setPadding(0, dp(12), 0, dp(4))
            }
            content.addView(symptomText)

            val deleteButton = MaterialButton(
                requireContext(),
                null,
                com.google.android.material.R.attr.materialButtonOutlinedStyle
            ).apply {
                text = "Hapus riwayat"
                isAllCaps = false
                textSize = 12f
                setTextColor(requireContext().getColor(R.color.mango_green))
                strokeColor = android.content.res.ColorStateList.valueOf(
                    requireContext().getColor(R.color.mango_card_border)
                )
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
            ).apply { bottomMargin = dp(12) }
            container.addView(card, params)
        }
    }

    private fun dp(value: Int): Int =
        (value * resources.displayMetrics.density).toInt()
}
