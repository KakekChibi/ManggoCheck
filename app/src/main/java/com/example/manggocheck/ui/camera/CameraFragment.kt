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
import androidx.navigation.fragment.findNavController
import com.example.manggocheck.R
import com.example.manggocheck.databinding.FragmentCameraBinding
import java.io.File
import java.util.Locale
import java.util.concurrent.Executors

class CameraFragment : Fragment() {
    private var _binding: FragmentCameraBinding? = null
    private val binding get() = _binding!!
    private var cameraImageUri: Uri? = null
    private var selectedImageUri: Uri? = null
    private var classifierHelper: ImageClassifierHelper? = null
    private val inferenceExecutor = Executors.newSingleThreadExecutor()

    private val galleryLauncher =
        registerForActivityResult(ActivityResultContracts.GetContent()) { uri ->
            uri?.let { displaySelectedImage(it, "Gambar berhasil dipilih dari galeri") }
        }

    private val cameraLauncher =
        registerForActivityResult(ActivityResultContracts.TakePicture()) { success ->
            if (success) {
                cameraImageUri?.let { displaySelectedImage(it, "Foto berhasil diambil") }
            } else {
                _binding?.let {
                    it.textImageStatusLabel.text = "Pengambilan foto dibatalkan"
                    it.textImageStatus.visibility = View.VISIBLE
                }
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
        binding.buttonTakePhoto.setOnClickListener { openCamera() }
        binding.buttonChooseGalleryAgain.setOnClickListener {
            galleryLauncher.launch("image/*")
        }
        binding.buttonTakePhotoAgain.setOnClickListener { openCamera() }
        binding.buttonOpenDiagnosis.setOnClickListener {
            val args = Bundle().apply {
                selectedImageUri?.let { putString("scanImageUri", it.toString()) }
            }
            findNavController().navigate(R.id.action_camera_to_diagnosis, args)
        }

        showInitialState()
    }

    private fun showInitialState() {
        selectedImageUri = null
        _binding?.let { current ->
            current.textCameraTitle.visibility = View.VISIBLE
            current.textCameraSubtitle.visibility = View.VISIBLE
            current.imagePreview.visibility = View.GONE
            current.emptyPreviewContent.visibility = View.VISIBLE
            current.textImageStatus.visibility = View.GONE
            current.cardInitialInfo.visibility = View.VISIBLE
            current.cardScanResult.visibility = View.GONE
            current.layoutInitialActions.visibility = View.VISIBLE
            current.layoutResultActions.visibility = View.GONE
        }
    }

    private fun openCamera() {
        try {
            val directory = File(requireContext().cacheDir, "camera_images")
            if (!directory.exists()) directory.mkdirs()
            val imageFile = File.createTempFile("manggocheck_", ".jpg", directory)
            cameraImageUri = FileProvider.getUriForFile(
                requireContext(),
                "${requireContext().packageName}.fileprovider",
                imageFile
            )
            cameraLauncher.launch(cameraImageUri)
        } catch (exception: Exception) {
            _binding?.let { current ->
                current.textImageStatusLabel.text =
                    "Tidak dapat membuka kamera: ${exception.localizedMessage}"
                current.textImageStatus.visibility = View.VISIBLE
            }
        }
    }

    private fun displaySelectedImage(uri: Uri, message: String) {
        selectedImageUri = uri
        binding.textCameraTitle.visibility = View.GONE
        binding.textCameraSubtitle.visibility = View.GONE
        binding.imagePreview.setImageURI(uri)
        binding.imagePreview.visibility = View.VISIBLE
        binding.emptyPreviewContent.visibility = View.GONE
        binding.textImageStatusLabel.text = "Identifikasi selesai"
        binding.textImageStatus.visibility = View.VISIBLE
        binding.cardInitialInfo.visibility = View.GONE
        binding.cardScanResult.visibility = View.GONE
        binding.layoutInitialActions.visibility = View.GONE
        binding.layoutResultActions.visibility = View.VISIBLE
        binding.buttonOpenDiagnosis.visibility = View.GONE
        classifyImage(uri)
    }

    private fun classifyImage(uri: Uri) {
        val appContext = requireContext().applicationContext
        inferenceExecutor.execute {
            try {
                val bitmap = appContext.contentResolver.openInputStream(uri)
                    ?.use { BitmapFactory.decodeStream(it) }
                    ?: throw IllegalArgumentException("Gambar tidak dapat dibaca.")

                val result = try {
                    val helper = classifierHelper
                        ?: ImageClassifierHelper(appContext).also { classifierHelper = it }
                    helper.classify(bitmap)
                } finally {
                    bitmap.recycle()
                }

                val confidence = String.format(
                    Locale.getDefault(),
                    "%.2f%%",
                    result.confidence * 100f
                )

                val resultTitle: String
                val resultMessage: String
                val isWarning: Boolean

                when {
                    !result.isMango -> {
                        resultTitle = "Bukan Daun Mangga"
                        resultMessage =
                            "Gambar terdeteksi sebagai ${result.label}. Silakan ambil foto atau pilih gambar daun mangga untuk melanjutkan identifikasi."
                        isWarning = true
                    }
                    result.isHealthyMango -> {
                        resultTitle = "Daun Mangga Sehat"
                        resultMessage =
                            "Daun mangga teridentifikasi dalam kondisi sehat. Tetap lakukan pemantauan tanaman secara berkala."
                        isWarning = false
                    }
                    result.isUnhealthyMango -> {
                        resultTitle = "Daun Mangga Tidak Sehat"
                        resultMessage =
                            "Lanjutkan pemeriksaan melalui diagnosis gejala."
                        isWarning = true
                    }
                    else -> {
                        resultTitle = "Hasil Belum Dapat Ditentukan"
                        resultMessage =
                            "Model belum dapat menentukan kondisi gambar. Silakan gunakan foto daun mangga yang lebih jelas."
                        isWarning = true
                    }
                }

                activity?.runOnUiThread {
                    _binding?.let { current ->
                        current.textImageStatusLabel.text = "Identifikasi selesai"
                        current.textResultLabel.text = resultTitle
                        current.textConfidence.text =
                            confidence.replace(".", ",") + "\nkeyakinan"
                        current.textClassificationResult.text = resultMessage
                        current.textResultLabel.setBackgroundResource(
                            if (isWarning) R.drawable.bg_result_warning
                            else R.drawable.bg_result_success
                        )
                        current.textResultLabel.setTextColor(
                            requireContext().getColor(
                                if (isWarning) R.color.mango_olive
                                else R.color.mango_dark_green
                            )
                        )
                        current.cardScanResult.visibility = View.VISIBLE
                        current.buttonOpenDiagnosis.visibility =
                            if (result.isUnhealthyMango) View.VISIBLE else View.GONE
                    }
                }
            } catch (exception: Exception) {
                activity?.runOnUiThread {
                    _binding?.let { current ->
                        current.textImageStatusLabel.text = "Identifikasi gagal"
                        current.textResultLabel.text = "Gambar tidak dapat diproses"
                        current.textConfidence.text = "--\nkeyakinan"
                        current.textClassificationResult.text =
                            "Terjadi kesalahan saat memproses gambar: ${exception.localizedMessage}"
                        current.cardScanResult.visibility = View.VISIBLE
                        current.buttonOpenDiagnosis.visibility = View.GONE
                    }
                }
            }
        }
    }

    override fun onDestroyView() {
        _binding = null
        super.onDestroyView()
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