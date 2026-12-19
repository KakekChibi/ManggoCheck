package com.example.manggocheck.ui.symptoms

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.example.manggocheck.R
import com.example.manggocheck.databinding.FragmentSymptomsBinding

class SymptomsFragment : Fragment() {

    private var _binding: FragmentSymptomsBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentSymptomsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.cardAntraknosa.setOnClickListener { openDisease("Antraknosa") }
        binding.cardScab.setOnClickListener { openDisease("Kudis (Scab)") }
        binding.cardDiplodia.setOnClickListener { openDisease("Diplodia") }
        binding.cardPowderyMildew.setOnClickListener {
            openDisease("Embun Tepung (Powdery Mildew)")
        }
        binding.cardLeafSpot.setOnClickListener {
            openDisease("Bercak Daun (Leaf Spot)")
        }
        binding.cardSootyMold.setOnClickListener { openDisease("Sooty Mold") }
    }

    private fun openDisease(diseaseName: String) {
        findNavController().navigate(
            R.id.action_library_to_disease_info,
            Bundle().apply {
                putString("diseaseName", diseaseName)
            }
        )
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
