package com.example.manggocheck.ui.diagnosis

data class MangoSymptom(val code: String, val name: String, val description: String)
data class MangoDisease(val code: String, val name: String, val description: String)
data class DiagnosisRule(val code: String, val symptomCodes: Set<String>, val diseaseCode: String)
data class DiseaseScore(
    val disease: MangoDisease,
    val matchedRules: List<DiagnosisRule>,
    val matchedSymptomCodes: List<String>
)
data class DiagnosisResult(val candidates: List<DiseaseScore>, val selectedSymptomCodes: List<String>, val selectedSymptoms: List<MangoSymptom>)

object ExpertSystemData {
    val diseases = listOf(
        MangoDisease("P01", "Antraknosa (Anthracnose)", "Penyakit bercak cokelat hingga kehitaman yang dapat menyebabkan jaringan daun mengering."),
        MangoDisease("P02", "Kudis (Scab)", "Penyakit yang dapat menimbulkan bercak kecil, permukaan kasar, perubahan bentuk daun muda, dan kerusakan jaringan."),
        MangoDisease("P03", "Diplodia (Dieback)", "Penyakit pada ranting dan batang yang dapat menyebabkan pengeringan, perubahan warna, retakan, dan keluarnya getah."),
        MangoDisease("P04", "Embun Tepung (Powdery Mildew)", "Penyakit dengan lapisan putih menyerupai tepung pada permukaan daun."),
        MangoDisease("P05", "Bercak Daun (Leaf Spot)", "Penyakit dengan bercak pada permukaan daun, tepi gelap, penyebaran bercak, dan jaringan mengering."),
        MangoDisease("P06", "Sooty Mold (Jamur Jelaga)", "Pertumbuhan jamur hitam pada permukaan daun yang sering berkaitan dengan embun madu dari serangga pengisap.")
    )
    val symptoms = listOf(
        MangoSymptom("G01","Bercak cokelat tidak beraturan","Muncul bercak berwarna cokelat dengan bentuk tidak beraturan pada permukaan daun."),
        MangoSymptom("G02","Bercak kehitaman pada daun","Sebagian permukaan daun menunjukkan bercak berwarna cokelat tua hingga kehitaman."),
        MangoSymptom("G03","Bercak dengan lingkaran kekuningan","Bercak cokelat atau kehitaman dikelilingi area berwarna kekuningan pada jaringan daun."),
        MangoSymptom("G04","Bercak daun melebar","Bercak-bercak kecil berkembang dan bergabung sehingga membentuk area kerusakan yang lebih luas."),
        MangoSymptom("G05","Jaringan daun mengering","Bagian daun yang mengalami bercak berubah menjadi kering dan berwarna cokelat."),
        MangoSymptom("G06","Daun berlubang akibat jaringan mati","Bagian tengah bercak yang telah mengering terlepas sehingga meninggalkan lubang pada daun."),
        MangoSymptom("G07","Daun muda mengering","Daun yang masih muda mengalami kerusakan, kemudian mengering dan layu."),
        MangoSymptom("G08","Bercak kecil berwarna cokelat","Muncul bercak-bercak kecil berwarna cokelat pada permukaan daun, terutama daun muda."),
        MangoSymptom("G09","Bercak dengan bagian tengah keabu-abuan","Bercak pada daun memiliki bagian tengah berwarna abu-abu dengan tepi berwarna cokelat gelap."),
        MangoSymptom("G10","Permukaan bercak sedikit menonjol","Bagian daun yang terkena penyakit menunjukkan bercak dengan permukaan sedikit menonjol atau kasar."),
        MangoSymptom("G11","Daun muda berubah bentuk","Daun muda mengalami perubahan bentuk atau pertumbuhan yang tidak normal akibat infeksi."),
        MangoSymptom("G12","Daun mengeriting","Permukaan daun mengalami kerutan sehingga bentuk daun tidak lagi rata."),
        MangoSymptom("G13","Daun berlubang tidak beraturan","Bagian jaringan daun yang mengalami kerusakan terlepas sehingga membentuk lubang dengan bentuk tidak beraturan."),
        MangoSymptom("G14","Daun gugur sebelum waktunya","Daun yang terinfeksi mengalami kerusakan dan akhirnya gugur lebih cepat dari kondisi normal."),
        MangoSymptom("G15","Ujung ranting mengering","Bagian ujung ranting mengalami pengeringan yang kemudian dapat meluas ke bagian bawah ranting."),
        MangoSymptom("G16","Daun pada ranting mengering","Daun yang berada pada ranting terinfeksi berubah menjadi kering dan kehilangan kesegarannya."),
        MangoSymptom("G17","Ranting berubah warna menjadi cokelat kehitaman","Jaringan ranting yang terinfeksi menunjukkan perubahan warna menjadi cokelat tua hingga kehitaman."),
        MangoSymptom("G18","Kulit batang mengalami retakan","Permukaan kulit batang atau ranting menunjukkan retakan akibat kerusakan jaringan."),
        MangoSymptom("G19","Keluar getah dari batang","Batang atau ranting mengeluarkan cairan getah pada bagian yang mengalami luka atau infeksi."),
        MangoSymptom("G20","Jaringan bagian dalam ranting berubah cokelat","Ketika ranting dipotong, jaringan bagian dalam menunjukkan perubahan warna menjadi cokelat."),
        MangoSymptom("G21","Cabang mengalami kematian bertahap","Cabang yang terinfeksi mengalami pengeringan dan kematian jaringan secara bertahap."),
        MangoSymptom("G22","Lapisan putih seperti tepung","Permukaan daun ditutupi lapisan putih menyerupai taburan tepung akibat pertumbuhan jamur."),
        MangoSymptom("G23","Bercak putih pada permukaan daun","Muncul bercak-bercak putih pada sebagian permukaan daun, terutama pada daun muda."),
        MangoSymptom("G24","Lapisan putih semakin meluas","Bercak putih berkembang dan menyatu sehingga menutupi area permukaan daun yang lebih luas."),
        MangoSymptom("G25","Daun muda mengalami perubahan bentuk","Daun muda yang terinfeksi mengalami perubahan bentuk atau pertumbuhan yang tidak normal."),
        MangoSymptom("G26","Daun berubah warna menjadi kecokelatan","Bagian daun yang sebelumnya tertutup lapisan putih berubah menjadi cokelat atau keunguan."),
        MangoSymptom("G27","Daun mengering","Daun yang mengalami infeksi parah berubah menjadi kering dan kehilangan kesegarannya."),
        MangoSymptom("G28","Daun gugur sebelum waktunya","Daun yang mengalami kerusakan parah akhirnya terlepas dan gugur dari ranting."),
        MangoSymptom("G29","Bercak bulat pada daun","Muncul bercak berbentuk bulat pada permukaan daun dengan ukuran yang bervariasi."),
        MangoSymptom("G30","Bercak berwarna cokelat","Permukaan daun menunjukkan bercak berwarna cokelat yang berbeda dari warna jaringan daun sehat."),
        MangoSymptom("G31","Bercak dengan bagian tengah abu-abu","Bercak memiliki bagian tengah berwarna abu-abu dengan bagian tepi yang lebih gelap."),
        MangoSymptom("G32","Tepi bercak berwarna gelap","Bagian tepi bercak terlihat lebih gelap dibandingkan bagian tengahnya."),
        MangoSymptom("G33","Bercak menyebar pada permukaan daun","Bercak muncul di beberapa bagian permukaan daun dan dapat bertambah jumlahnya."),
        MangoSymptom("G34","Bercak saling menyatu","Beberapa bercak yang berdekatan berkembang dan menyatu membentuk area kerusakan yang lebih luas."),
        MangoSymptom("G35","Daun menguning di sekitar bercak","Jaringan daun di sekitar bercak mengalami perubahan warna menjadi kekuningan."),
        MangoSymptom("G36","Bagian daun mengering","Jaringan daun yang mengalami infeksi berubah menjadi kering dan berwarna kecokelatan."),
        MangoSymptom("G37","Lapisan hitam pada permukaan daun","Permukaan daun tertutup lapisan berwarna hitam menyerupai jelaga."),
        MangoSymptom("G38","Lapisan hitam menyebar pada daun","Lapisan hitam berkembang dan menutupi sebagian besar permukaan daun."),
        MangoSymptom("G39","Permukaan daun terlihat kotor","Permukaan daun terlihat kusam dan kotor akibat adanya lapisan jamur berwarna hitam."),
        MangoSymptom("G40","Lapisan hitam menutupi tulang daun","Pertumbuhan jamur berwarna hitam terlihat pada bagian tulang daun dan jaringan di sekitarnya."),
        MangoSymptom("G41","Daun terasa lengket","Permukaan daun terasa lengket akibat adanya cairan embun madu yang dihasilkan serangga pengisap."),
        MangoSymptom("G42","Lapisan hitam dapat terhapus ketika digosok","Lapisan hitam pada permukaan daun dapat terangkat atau berkurang ketika digosok secara perlahan."),
        MangoSymptom("G43","Permukaan daun tertutup lapisan tebal","Lapisan hitam yang terbentuk cukup tebal sehingga menutupi sebagian permukaan hijau daun.")
    )
    // Satu aturan mewakili kumpulan gejala karakteristik untuk setiap penyakit.
    // Diagnosis terpenuhi jika minimal tiga gejala dari kumpulan penyakit dipilih.
    const val MIN_MATCHED_SYMPTOMS = 3

    val rules = listOf(
        DiagnosisRule("R01", setOf("G01", "G02", "G03", "G04", "G05", "G06", "G07"), "P01"),
        DiagnosisRule("R02", setOf("G08", "G09", "G10", "G11", "G12", "G13", "G14"), "P02"),
        DiagnosisRule("R03", setOf("G15", "G16", "G17", "G18", "G19", "G20", "G21"), "P03"),
        DiagnosisRule("R04", setOf("G22", "G23", "G24", "G25", "G26", "G27", "G28"), "P04"),
        DiagnosisRule("R05", setOf("G29", "G30", "G31", "G32", "G33", "G34", "G35", "G36"), "P05"),
        DiagnosisRule("R06", setOf("G37", "G38", "G39", "G40", "G41", "G42", "G43"), "P06")
    )
}

object ForwardChainingEngine {
    fun diagnose(selectedCodes: Set<String>): DiagnosisResult {
        val selectedSymptoms = ExpertSystemData.symptoms.filter { it.code in selectedCodes }
        val validSelectedCodes = selectedSymptoms.map { it.code }.toSet()

        // Fakta awal adalah gejala yang dipilih pengguna. Setiap aturan diperiksa
        // untuk menghitung berapa fakta yang cocok dengan penyakit terkait.
        val scores = ExpertSystemData.rules.mapNotNull { rule ->
            val matchedCodes = rule.symptomCodes.intersect(validSelectedCodes).sorted()
            if (matchedCodes.size < ExpertSystemData.MIN_MATCHED_SYMPTOMS) {
                null
            } else {
                val disease = ExpertSystemData.diseases.firstOrNull {
                    it.code == rule.diseaseCode
                } ?: return@mapNotNull null

                DiseaseScore(
                    disease = disease,
                    matchedRules = listOf(rule),
                    matchedSymptomCodes = matchedCodes
                )
            }
        }

        // Kandidat dengan jumlah gejala cocok terbanyak dipilih.
        // Jika jumlahnya sama, semua kandidat dengan nilai tertinggi ditampilkan.
        val highestMatchCount = scores.maxOfOrNull { it.matchedSymptomCodes.size } ?: 0
        val winners = scores
            .filter { it.matchedSymptomCodes.size == highestMatchCount }
            .sortedBy { it.disease.code }

        return DiagnosisResult(
            candidates = winners,
            selectedSymptomCodes = selectedSymptoms.map { it.code },
            selectedSymptoms = selectedSymptoms
        )
    }
}
