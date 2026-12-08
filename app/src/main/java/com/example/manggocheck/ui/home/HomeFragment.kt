
package com.example.manggocheck.ui.home

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.example.manggocheck.R
import com.example.manggocheck.databinding.FragmentHomeBinding

class HomeFragment : Fragment() {

    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {

        _binding = FragmentHomeBinding.inflate(
            inflater, container, false
        )

        return binding.root
    }

    override fun onViewCreated(
        view: View,
        savedInstanceState: Bundle?
    ) {
        super.onViewCreated(view, savedInstanceState)

        binding.cardSymptoms.setOnClickListener {
            findNavController().navigate(
                R.id.action_home_to_symptom_list
            )
        }

        binding.cardDiagnosis.setOnClickListener {
            findNavController().navigate(
                R.id.action_home_to_diagnosis
            )
        }

//        binding.cardAbout.setOnClickListener {
//            findNavController().navigate(
//                R.id.action_home_to_about
//            )
//        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
