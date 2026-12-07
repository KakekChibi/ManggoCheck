package com.example.manggocheck.ui.camera

import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.FileProvider
import androidx.fragment.app.Fragment
import com.example.manggocheck.databinding.FragmentCameraBinding
import java.io.File

class CameraFragment : Fragment() {

    private var _binding: FragmentCameraBinding? = null
    private val binding get() = _binding!!

    private var cameraImageUri: Uri? = null
    private var selectedImageUri: Uri? = null

    private val galleryLauncher =
        registerForActivityResult(ActivityResultContracts.GetContent()) { uri ->
            uri?.let { displaySelectedImage(it, "Gambar berhasil dipilih dari galeri") }
        }

    private val cameraLauncher =
        registerForActivityResult(ActivityResultContracts.TakePicture()) { success ->
            if (success) {
                cameraImageUri?.let {
                    displaySelectedImage(it, "Foto berhasil diambil")
                }
            } else {
                binding.textImageStatus.text = "Pengambilan foto dibatalkan"
            }
        }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentCameraBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.buttonChooseGallery.setOnClickListener {
            galleryLauncher.launch("image/*")
        }

        binding.buttonTakePhoto.setOnClickListener {
            openCamera()
        }
    }

    private fun openCamera() {
        try {
            val imagesDirectory = File(requireContext().cacheDir, "camera_images")
            if (!imagesDirectory.exists()) {
                imagesDirectory.mkdirs()
            }

            val imageFile = File.createTempFile(
                "manggocheck_",
                ".jpg",
                imagesDirectory
            )

            cameraImageUri = FileProvider.getUriForFile(
                requireContext(),
                "${requireContext().packageName}.fileprovider",
                imageFile
            )

            cameraLauncher.launch(cameraImageUri)
        } catch (exception: Exception) {
            binding.textImageStatus.text =
                "Tidak dapat membuka kamera: ${exception.localizedMessage}"
        }
    }

    private fun displaySelectedImage(uri: Uri, message: String) {
        selectedImageUri = uri
        binding.imagePreview.setImageURI(uri)
        binding.textImageStatus.text = message
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
