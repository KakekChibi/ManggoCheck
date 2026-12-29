package com.example.manggocheck.ui.library

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.example.manggocheck.R
import com.example.manggocheck.databinding.FragmentDiseaseInfoBinding

class DiseaseInfoFragment : Fragment() {

    private var _binding: FragmentDiseaseInfoBinding? = null
    private val binding get() = _binding!!

    private data class DiseaseInfo(
        val title: String,
        val imageRes: Int,
        val explanation: String,
        val treatments: List<String>
    )

    private val diseaseInformation = mapOf(
        "Antraknosa" to DiseaseInfo(
            title = "Antraknosa (Anthracnose)",
            imageRes = R.drawable.img_antraknosa,
            explanation = """Antraknosa merupakan penyakit tanaman mangga yang disebabkan oleh infeksi jamur. Penyakit ini dapat menyerang berbagai bagian tanaman, seperti daun, ranting muda, bunga, dan buah. Infeksi umumnya berkembang lebih cepat pada kondisi lingkungan dengan kelembapan tinggi dan curah hujan yang sering.

Pada daun, penyakit ini ditandai dengan munculnya bercak cokelat hingga kehitaman yang bentuknya tidak beraturan. Bercak dapat berkembang dan menyatu sehingga menyebabkan jaringan daun mengering dan mengalami kerusakan.""",
            treatments = listOf(
                "Pangkas daun, ranting, dan cabang yang menunjukkan gejala infeksi berat.",
                "Kumpulkan daun dan ranting yang terinfeksi, kemudian musnahkan agar tidak menjadi sumber penyebaran jamur.",
                "Lakukan pemangkasan cabang yang terlalu rapat untuk meningkatkan sirkulasi udara dan mengurangi kelembapan.",
                "Hindari penyiraman yang membasahi daun secara berlebihan, terutama pada sore atau malam hari.",
                "Gunakan fungisida yang terdaftar dan sesuai untuk tanaman mangga apabila diperlukan, mengikuti petunjuk label."
            )
        ),
        "Kudis (Scab)" to DiseaseInfo(
            title = "Kudis (Mango Scab)",
            imageRes = R.drawable.img_kudis,
            explanation = """Kudis merupakan penyakit tanaman mangga yang menyerang daun, ranting, bunga, dan buah. Penyakit ini umumnya menyerang jaringan tanaman yang masih muda. Infeksi menyebabkan terbentuknya bercak kecil berwarna cokelat hingga keabu-abuan yang dapat berkembang menjadi jaringan kasar atau menyerupai keropeng.

Pada daun, penyakit kudis dapat menyebabkan perubahan bentuk, permukaan daun menjadi tidak rata, serta munculnya lubang akibat jaringan yang mengalami kerusakan. Kondisi lingkungan yang lembap dan adanya air pada permukaan tanaman dapat mendukung perkembangan penyakit.""",
            treatments = listOf(
                "Pangkas bagian tanaman yang terinfeksi, terutama ranting dan daun yang mengalami kerusakan berat.",
                "Bersihkan sisa daun dan ranting yang gugur di sekitar tanaman.",
                "Lakukan pemangkasan untuk memperbaiki sirkulasi udara di antara cabang.",
                "Hindari luka mekanis pada daun, ranting, dan buah karena jaringan yang terluka lebih rentan mengalami infeksi.",
                "Gunakan fungisida berbahan aktif yang terdaftar dan direkomendasikan untuk penyakit kudis mangga sesuai petunjuk penggunaannya."
            )
        ),
        "Diplodia" to DiseaseInfo(
            title = "Diplodia (Dieback)",
            imageRes = R.drawable.img_diplodia,
            explanation = """Diplodia atau dieback merupakan penyakit yang menyerang jaringan ranting, cabang, dan batang tanaman mangga. Penyakit ini menyebabkan jaringan tanaman mengalami kerusakan dan pengeringan yang dimulai dari bagian ujung ranting, kemudian dapat meluas ke bagian bawah.

Pada kondisi serangan berat, daun pada cabang yang terinfeksi akan mengering dan gugur. Kulit batang atau ranting dapat mengalami perubahan warna menjadi cokelat kehitaman, retakan, serta mengeluarkan getah. Apabila tidak ditangani, kerusakan dapat menyebabkan kematian cabang secara bertahap.""",
            treatments = listOf(
                "Potong ranting atau cabang yang terinfeksi hingga mencapai jaringan yang masih sehat.",
                "Bersihkan alat pemangkasan sebelum dan sesudah digunakan untuk mengurangi risiko penyebaran patogen.",
                "Buang dan musnahkan bagian tanaman yang telah dipangkas.",
                "Hindari melukai batang dan cabang tanaman.",
                "Jaga kondisi tanaman dengan penyiraman dan pemupukan yang seimbang agar tidak mengalami stres.",
                "Pada luka pemangkasan, gunakan bahan pelindung luka tanaman yang direkomendasikan oleh petugas pertanian atau penyuluh setempat."
            )
        ),
        "Embun Tepung (Powdery Mildew)" to DiseaseInfo(
            title = "Embun Tepung (Powdery Mildew)",
            imageRes = R.drawable.img_embun_tepung,
            explanation = """Embun tepung merupakan penyakit yang ditandai dengan munculnya lapisan putih menyerupai tepung pada permukaan daun, bunga, dan buah muda tanaman mangga. Lapisan tersebut merupakan pertumbuhan jamur pada jaringan tanaman.

Penyakit ini dapat menyerang daun muda sehingga menyebabkan perubahan bentuk dan warna daun. Pada serangan yang lebih berat, jaringan daun dapat berubah menjadi kecokelatan, mengering, dan akhirnya gugur. Penyakit ini juga dapat mengganggu perkembangan bunga dan pembentukan buah.""",
            treatments = listOf(
                "Pangkas bagian tanaman yang mengalami infeksi berat.",
                "Bersihkan daun dan bagian tanaman yang gugur di sekitar pohon.",
                "Lakukan pemangkasan cabang yang terlalu rapat agar sirkulasi udara lebih baik.",
                "Lakukan pemantauan secara berkala, terutama pada masa pertumbuhan daun muda dan pembungaan.",
                "Apabila serangan berkembang, gunakan fungisida yang terdaftar untuk pengendalian embun tepung pada mangga, misalnya produk berbahan aktif sulfur apabila sesuai dengan petunjuk label."
            )
        ),
        "Bercak Daun (Leaf Spot)" to DiseaseInfo(
            title = "Bercak Daun (Leaf Spot)",
            imageRes = R.drawable.img_bercak_daun,
            explanation = """Bercak daun merupakan penyakit yang ditandai dengan munculnya bercak pada permukaan daun mangga. Bercak dapat berbentuk bulat, lonjong, atau bersudut dengan warna cokelat hingga kehitaman.

Pada beberapa kasus, bagian tengah bercak terlihat lebih terang atau keabu-abuan, sedangkan bagian tepinya tampak lebih gelap. Apabila infeksi berkembang, bercak dapat menyebar dan bergabung sehingga menyebabkan sebagian jaringan daun mengering. Serangan berat dapat menyebabkan daun gugur sebelum waktunya.""",
            treatments = listOf(
                "Pangkas dan buang daun yang mengalami infeksi berat.",
                "Bersihkan daun yang gugur di sekitar tanaman.",
                "Jaga jarak dan kerapatan cabang agar sirkulasi udara tetap baik.",
                "Hindari penyiraman yang menyebabkan daun terus-menerus basah.",
                "Perhatikan perkembangan bercak secara berkala untuk mengetahui apakah infeksi semakin meluas.",
                "Jika diperlukan, gunakan fungisida yang sesuai dengan penyebab penyakit dan terdaftar untuk tanaman mangga."
            )
        ),
        "Sooty Mold" to DiseaseInfo(
            title = "Sooty Mold (Jamur Jelaga)",
            imageRes = R.drawable.img_sooty_mold,
            explanation = """Sooty mold atau jamur jelaga merupakan pertumbuhan jamur berwarna hitam pada permukaan daun, ranting, dan bagian tanaman lainnya. Berbeda dengan beberapa penyakit jamur lainnya, jamur jelaga umumnya tumbuh pada cairan embun madu yang dikeluarkan oleh serangga pengisap, bukan dengan menginfeksi jaringan daun secara langsung.

Lapisan hitam tersebut dapat menutupi permukaan daun sehingga mengurangi penerimaan cahaya matahari dan mengganggu proses fotosintesis. Pada serangan berat, permukaan daun dapat tertutup lapisan hitam yang cukup tebal.""",
            treatments = listOf(
                "Periksa keberadaan kutu putih, kutu sisik, dan kutu daun pada daun maupun ranting.",
                "Kendalikan serangga penghasil embun madu sebagai sumber utama pertumbuhan jamur jelaga.",
                "Gunakan musuh alami serangga pengganggu apabila tersedia dan sesuai dengan kondisi tanaman.",
                "Bersihkan permukaan daun yang tertutup jamur secara hati-hati apabila memungkinkan.",
                "Pangkas bagian tanaman yang mengalami kerusakan berat.",
                "Hindari pemupukan nitrogen secara berlebihan karena dapat mendukung peningkatan populasi beberapa jenis serangga pengisap.",
                "Jika diperlukan, gunakan insektisida yang terdaftar dan sesuai dengan jenis serangga pengganggu, mengikuti petunjuk label."
            )
        )
    )

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentDiseaseInfoBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val diseaseName = arguments?.getString("diseaseName").orEmpty()
        val info = diseaseInformation[diseaseName]

        if (info == null) {
            binding.textDiseaseTitle.text = "Informasi penyakit tidak ditemukan"
            binding.textDiseaseExplanation.text = "Silakan kembali ke Library dan pilih penyakit yang tersedia."
            binding.textDiseaseTreatments.text = ""
            return
        }

        binding.textDiseaseTitle.text = info.title
        binding.imageDisease.setImageResource(info.imageRes)
        binding.textDiseaseExplanation.text = info.explanation
        binding.textDiseaseTreatments.text = info.treatments.mapIndexed { index, treatment ->
            "• $treatment"
        }.joinToString("\n\n")
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
