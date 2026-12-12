package com.example.manggocheck.ui.camera

import android.graphics.BitmapFactory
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
import java.util.Locale
import java.util.concurrent.Executors

class CameraFragment : Fragment() {

    private var _binding: FragmentCameraBinding? = null
    private val binding get() = _binding!!

    private var cameraImageUri: Uri? = null
    private var classifierHelper: ImageClassifierHelper? = null

    private val inferenceExecutor = Executors.newSingleThreadExecutor()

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
                _binding?.textImageStatus?.text = "Pengambilan foto dibatalkan"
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
        binding.imagePreview.setImageURI(uri)
        binding.textImageStatus.text = message
        binding.textClassificationResult.text = "Sedang mengidentifikasi gambar..."
        classifyImage(uri)
    }

    private fun classifyImage(uri: Uri) {
        val appContext = requireContext().applicationContext

        inferenceExecutor.execute {
            try {
                val bitmap = appContext.contentResolver.openInputStream(uri)?.use { stream ->
                    BitmapFactory.decodeStream(stream)
                } ?: throw IllegalArgumentException("Gambar tidak dapat dibaca.")

                val result = try {
                    val helper = classifierHelper
                        ?: ImageClassifierHelper(appContext).also { classifierHelper = it }
                    helper.classify(bitmap)
                } finally {
                    bitmap.recycle()
                }

                val confidenceText = String.format(
                    Locale.getDefault(),
                    "%.2f%%",
                    result.confidence * 100f
                )

                val resultMessage = when {
                    !result.isMango -> {
                        "Gambar terdeteksi sebagai ${result.label}. " +
                            "Gambar tersebut bukan daun mangga. Silakan pilih foto daun mangga."
                    }

                    result.isHealthyMango -> {
                        "Hasil identifikasi: DAUN MANGGA SEHAT\n" +
                            "Keyakinan model: $confidenceText"
                    }

                    result.isUnhealthyMango -> {
                        "Hasil identifikasi: DAUN MANGGA TIDAK SEHAT\n" +
                            "Keyakinan model: $confidenceText\n\n" +
                            "Daun perlu diperiksa lebih lanjut melalui diagnosis gejala."
                    }

                    else -> "Model tidak dapat menentukan kelas gambar."
                }

                activity?.runOnUiThread {
                    _binding?.let { currentBinding ->
                        currentBinding.textImageStatus.text = "Identifikasi selesai"
                        currentBinding.textClassificationResult.text = resultMessage
                    }
                }
            } catch (exception: Exception) {
                activity?.runOnUiThread {
                    _binding?.let { currentBinding ->
                        currentBinding.textImageStatus.text = "Identifikasi gagal"
                        currentBinding.textClassificationResult.text =
                            "Terjadi kesalahan saat memproses gambar: ${exception.localizedMessage}"
                    }
                }
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    override fun onDestroy() {
        inferenceExecutor.execute {
            classifierHelper?.close()
            classifierHelper = null
        }
        inferenceExecutor.shutdown()
        super.onDestroy()
    }
}
