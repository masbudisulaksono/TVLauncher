package com.example.doa

data class DailyDoa(
    val id: Int,
    val title: String,
    val arabic: String,
    val latin: String,
    val translation: String,
    val source: String
)

data class DoaRotationState(
    val currentDoa: DailyDoa,
    val currentIndex: Int,
    val totalCount: Int,
    val countdownToNextText: String,
    val progressFraction: Float
)

object DailyDoaRepository {

    const val ROTATION_INTERVAL_MS = 30L * 60L * 1000L // 30 menit sekali

    val doaList: List<DailyDoa> = listOf(
        DailyDoa(
            id = 1,
            title = "Do'a Kebaikan Dunia & Akhirat",
            arabic = "رَبَّنَا آتِنَا فِي الدُّنْيَا حَسَنَةً وَفِي الْآخِرَةِ حَسَنَةً وَقِنَا عَذَابَ النَّارِ",
            latin = "Rabbanaa aatinaa fid-dunyaa hasanatan wa fil-aakhirati hasanatan wa qinaa 'adzaaban-naar.",
            translation = "Ya Tuhan kami, berilah kami kebaikan di dunia dan kebaikan di akhirat, serta lindungilah kami dari azab neraka.",
            source = "QS. Al-Baqarah: 201"
        ),
        DailyDoa(
            id = 2,
            title = "Do'a Memohon Ilmu yang Bermanfaat",
            arabic = "اَللَّهُمَّ إِنِّي أَسْأَلُكَ عِلْمًا نَافِعًا، وَرِزْقًا طَيِّبًا، وَعَمَلًا مُتَقَبَّلًا",
            latin = "Allaahumma innii as-aluka 'ilman naafi'an, wa rizqan thayyiban, wa 'amalan mutaqabbalan.",
            translation = "Ya Allah, sesungguhnya aku memohon kepada-Mu ilmu yang bermanfaat, rezeki yang halal lagi baik, dan amal yang diterima.",
            source = "HR. Ibnu Majah"
        ),
        DailyDoa(
            id = 3,
            title = "Do'a Kedua Orang Tua",
            arabic = "رَبِّ اغْفِرْ لِي وَلِوَالِدَيَّ وَارْحَمْهُمَا كَمَا رَبَّيَانِي صَغِيرًا",
            latin = "Rabbighfir lii wa liwaalidayya warhamhumaa kamaa rabbayaanii shaghiiraa.",
            translation = "Ya Tuhanku, ampunilah dosaku dan dosa kedua orang tuaku, serta sayangilah mereka sebagaimana mereka menyayangiku di waktu kecil.",
            source = "QS. Al-Isra: 24 & HR. Muslim"
        ),
        DailyDoa(
            id = 4,
            title = "Do'a Masuk Rumah",
            arabic = "بِسْمِ اللهِ وَلَجْنَا، وَبِسْمِ اللهِ خَرَجْنَا، وَعَلَى اللهِ رَبِّنَا تَوَكَّلْنَا",
            latin = "Bismillaahi walajnaa, wa bismillaahi kharajnaa, wa 'alallaahi rabbinaa tawakkalnaa.",
            translation = "Dengan nama Allah kami masuk, dengan nama Allah kami keluar, dan kepada Allah Tuhan kami, kami bertawakkal.",
            source = "HR. Abu Dawud"
        ),
        DailyDoa(
            id = 5,
            title = "Do'a Keluar Rumah",
            arabic = "بِسْمِ اللهِ تَوَكَّلْتُ عَلَى اللهِ، لَا حَوْلَ وَلَا قُوَّةَ إِلَّا بِاللهِ",
            latin = "Bismillaahi tawakkaltu 'alallaahi, laa haula wa laa quwwata illaa billaah.",
            translation = "Dengan nama Allah aku bertawakkal kepada Allah; tiada daya dan tiada kekuatan melainkan dengan pertolongan Allah.",
            source = "HR. Abu Dawud & Tirmidzi"
        ),
        DailyDoa(
            id = 6,
            title = "Do'a Sebelum Makan",
            arabic = "اَللَّهُمَّ بَارِكْ لَنَا فِيمَا رَزَقْتَنَا وَقِنَا عَذَابَ النَّارِ",
            latin = "Allaahumma baarik lanaa fiimaa razaqtanaa wa qinaa 'adzaaban-naar.",
            translation = "Ya Allah, berkahilah kami dalam rezeki yang telah Engkau berikan kepada kami dan peliharalah kami dari siksa neraka.",
            source = "HR. Ibnu Sunni"
        ),
        DailyDoa(
            id = 7,
            title = "Do'a Sesudah Makan",
            arabic = "اَلْحَمْدُ لِلَّهِ الَّذِي أَطْعَمَنَا وَسَقَانَا وَجَعَلَنَا مُسْلِمِينَ",
            latin = "Alhamdulillaahilladzii ath'amanaa wa saqaanaa wa ja'alanaa muslimiin.",
            translation = "Segala puji bagi Allah yang telah memberi kami makan dan minum serta menjadikan kami termasuk golongan orang-orang muslim.",
            source = "HR. Abu Dawud & Tirmidzi"
        ),
        DailyDoa(
            id = 8,
            title = "Do'a Bangun Tidur",
            arabic = "اَلْحَمْدُ لِلَّهِ الَّذِي أَحْيَانَا بَعْدَ مَا أَمَاتَنَا وَإِلَيْهِ النُّشُورُ",
            latin = "Alhamdulillaahilladzii ahyaanaa ba'da maa amaatanaa wa ilaihin-nusyuur.",
            translation = "Segala puji bagi Allah yang telah menghidupkan kami kembali setelah mematikan kami, dan hanya kepada-Nya kami kembali.",
            source = "HR. Bukhari"
        ),
        DailyDoa(
            id = 9,
            title = "Do'a Sebelum Tidur",
            arabic = "بِاسْمِكَ اللَّهُمَّ أَمُوتُ وَأَحْيَا",
            latin = "Bismikallaahumma amuutu wa ahyaa.",
            translation = "Dengan menyebut nama-Mu ya Allah, aku mati (tidur) dan dengan nama-Mu aku hidup (bangun).",
            source = "HR. Bukhari"
        ),
        DailyDoa(
            id = 10,
            title = "Do'a Kemudahan Urusan",
            arabic = "رَبِّ اشْرَحْ لِي صَدْرِي وَيَسِّرْ لِي أَمْرِي",
            latin = "Rabbisyrah lii shadrii wa yassir lii amrii.",
            translation = "Ya Tuhanku, lapangkanlah dadaku dan mudahkanlah segala urusanku.",
            source = "QS. Thaha: 25-26"
        ),
        DailyDoa(
            id = 11,
            title = "Do'a Memohon Kesehatan & Keselamatan",
            arabic = "اَللَّهُمَّ عَافِنِي فِي بَدَنِي، اَللَّهُمَّ عَافِنِي فِي سَمْعِي، اَللَّهُمَّ عَافِنِي فِي بَصَرِي",
            latin = "Allaahumma 'aafinii fii badanii, Allaahumma 'aafinii fii sam'ii, Allaahumma 'aafinii fii basharii.",
            translation = "Ya Allah, sehatkanlah badanku. Ya Allah, sehatkanlah pendengaranku. Ya Allah, sehatkanlah penglihatanku.",
            source = "HR. Abu Dawud"
        ),
        DailyDoa(
            id = 12,
            title = "Do'a Perlindungan dari Penyakit & Keburukan",
            arabic = "اَللَّهُمَّ إِنِّي أَعُوذُ بِكَ مِنَ الْبَرَصِ وَالْجُنُونِ وَالْجُذَامِ وَمِنْ سَيِّئِ الْأَسْقَامِ",
            latin = "Allaahumma innii a'uudzu bika minal-barashi wal-junuuni wal-judzaami wa min sayyi-il-asqaam.",
            translation = "Ya Allah, sesungguhnya aku berlindung kepada-Mu dari penyakit belang, gila, kusta, dan dari segala penyakit yang buruk.",
            source = "HR. Abu Dawud & Nasa'i"
        ),
        DailyDoa(
            id = 13,
            title = "Do'a Masuk Masjid",
            arabic = "اَللَّهُمَّ افْتَحْ لِي أَبْوَابَ رَحْمَتِكَ",
            latin = "Allaahummaftah lii abwaaba rahmatik.",
            translation = "Ya Allah, bukakanlah bagiku pintu-pintu rahmat-Mu.",
            source = "HR. Muslim"
        ),
        DailyDoa(
            id = 14,
            title = "Do'a Keluar Masjid",
            arabic = "اَللَّهُمَّ إِنِّي أَسْأَلُكَ مِنْ فَضْلِكَ",
            latin = "Allaahumma innii as-aluka min fadhlik.",
            translation = "Ya Allah, sesungguhnya aku memohon kepada-Mu sebagian dari karunia-Mu.",
            source = "HR. Muslim"
        ),
        DailyDoa(
            id = 15,
            title = "Do'a Naik Kendaraan",
            arabic = "سُبْحَانَ الَّذِي سَخَّرَ لَنَا هَذَا وَمَا كُنَّا لَهُ مُقْرِنِينَ وَإِنَّا إِلَى رَبِّنَا لَمُنْقَلِبُونَ",
            latin = "Subhaanalladzii sakhkhara lanaa haadzaa wa maa kunnaa lahu muqriniin, wa innaa ilaa rabbinaa lamunqalibuun.",
            translation = "Maha Suci Tuhan yang telah menundukkan kendaraan ini bagi kami, padahal kami sebelumnya tidak mampu menguasainya, dan kepada Tuhan kamilah kami akan kembali.",
            source = "QS. Az-Zukhruf: 13-14"
        ),
        DailyDoa(
            id = 16,
            title = "Do'a Ketika Hujan Turun",
            arabic = "اَللَّهُمَّ صَيِّبًا نَافِعًا",
            latin = "Allaahumma shayyiban naafi'an.",
            translation = "Ya Allah, jadikanlah hujan ini sebagai hujan yang membawa manfaat dan keberkahan.",
            source = "HR. Bukhari"
        ),
        DailyDoa(
            id = 17,
            title = "Do'a Ketenangan Hati & Keluarga",
            arabic = "رَبَّنَا هَبْ لَنَا مِنْ أَزْوَاجِنَا وَذُرِّيَّاتِنَا قُرَّةَ أَعْيُنٍ وَاجْعَلْنَا لِلْمُتَّقِينَ إِمَامًا",
            latin = "Rabbanaa hab lanaa min azwaajinaa wa dzurriyyaatinaa qurrata a'yunin waj'alnaa lil-muttaqiina imaamaa.",
            translation = "Ya Tuhan kami, anugerahkanlah kepada kami pasangan dan keturunan kami sebagai penyejuk hati, dan jadikanlah kami pemimpin bagi orang-orang yang bertakwa.",
            source = "QS. Al-Furqan: 74"
        ),
        DailyDoa(
            id = 18,
            title = "Do'a Memohon Keteguhan Iman",
            arabic = "يَا مُقَلِّبَ الْقُلُوبِ ثَبِّتْ قَلْبِي عَلَى دِينِكَ",
            latin = "Yaa muqallibal-quluub tsabbit qalbii 'alaa diinik.",
            translation = "Wahai Dzat yang membolak-balikkan hati, teguhkanlah hatiku di atas agama-Mu.",
            source = "HR. Tirmidzi"
        ),
        DailyDoa(
            id = 19,
            title = "Do'a Pagi & Syukur Nikmat",
            arabic = "اَللَّهُمَّ مَا أَصْبَحَ بِي مِنْ نِعْمَةٍ فَمِنْكَ وَحْدَكَ لَا شَرِيكَ لَكَ، فَلَكَ الْحَمْدُ وَلَكَ الشُّكْرُ",
            latin = "Allaahumma maa ashbaha bii min ni'matin faminka wahdaka laa syariika laka, falakal-hamdu wa lakasy-syukr.",
            translation = "Ya Allah, nikmat apa pun yang aku terima di pagi ini berasal dari-Mu semata, tiada sekutu bagi-Mu; maka bagi-Mu segala puji dan syukur.",
            source = "HR. Abu Dawud"
        ),
        DailyDoa(
            id = 20,
            title = "Do'a Mohon Ampunan & Rahmat",
            arabic = "رَبَّنَا ظَلَمْنَا أَنْفُسَنَا وَإِنْ لَمْ تَغْفِرْ لَنَا وَتَرْحَمْنَا لَنَكُونَنَّ مِنَ الْخَاسِرِينَ",
            latin = "Rabbanaa zhalamnaa anfusanaa wa in lam taghfir lanaa wa tarhamnaa lanakuunanna minal-khaasiriin.",
            translation = "Ya Tuhan kami, kami telah menganiaya diri kami sendiri. Jika Engkau tidak mengampuni kami dan memberi rahmat kepada kami, niscaya kami termasuk orang-orang yang merugi.",
            source = "QS. Al-A'raf: 23"
        )
    )

    fun getRotationState(nowMillis: Long, manualOffset: Int): DoaRotationState {
        val slot = (nowMillis / ROTATION_INTERVAL_MS)
        val index = (((slot + manualOffset) % doaList.size) + doaList.size).toInt() % doaList.size
        val elapsedInSlot = nowMillis % ROTATION_INTERVAL_MS
        val remainingMs = (ROTATION_INTERVAL_MS - elapsedInSlot).coerceAtLeast(0L)
        val totalSec = remainingMs / 1000L
        val mins = totalSec / 60L
        val secs = totalSec % 60L
        val countdown = String.format("%02d:%02d", mins, secs)
        val progress = (elapsedInSlot.toFloat() / ROTATION_INTERVAL_MS.toFloat()).coerceIn(0f, 1f)

        return DoaRotationState(
            currentDoa = doaList[index],
            currentIndex = index,
            totalCount = doaList.size,
            countdownToNextText = countdown,
            progressFraction = progress
        )
    }
}
