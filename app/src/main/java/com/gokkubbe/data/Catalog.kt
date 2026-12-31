package com.gokkubbe.data

import com.gokkubbe.astro.Planet
import com.gokkubbe.astro.Vec3
import com.gokkubbe.astro.sphere
import kotlin.math.abs

enum class SkyType(val label: String) {
    YILDIZ("Yıldız"), GEZEGEN("Gezegen"), AY("Uydu"), GUNES("Yıldızımız"), GALAKSI("Galaksi")
}

/** Gökyüzündeki tek bir cisim. Yıldızların yönü sabittir; gezegenlerinki zamana göre hesaplanır. */
data class SkyObject(
    val id: String,
    val name: String,
    val type: SkyType,
    val constellation: String? = null,
    val fixedDirection: Vec3? = null,
    val planet: Planet? = null,
    val magnitude: Double,
    val distanceLy: Double? = null,
    val color: Long,
    val story: String? = null,
)

data class Constellation(val code: String, val name: String, val story: String, val lines: List<List<String>>)

data class City(val name: String, val lat: Double, val lon: Double)

object Catalog {
    val cities = listOf(
        City("Bartın", 41.63, 32.34), City("İstanbul", 41.01, 28.98), City("Ankara", 39.93, 32.86),
        City("İzmir", 38.42, 27.14), City("Antalya", 36.90, 30.70), City("Trabzon", 41.00, 39.72),
        City("Erzurum", 39.90, 41.27), City("Gaziantep", 37.07, 37.38), City("Van", 38.50, 43.38),
    )

    private val spectral = mapOf(
        'O' to 0xFF9DB4FF, 'B' to 0xFFAFC4FF, 'A' to 0xFFDCE6FF, 'F' to 0xFFFFFBF0,
        'G' to 0xFFFFEDB8, 'K' to 0xFFFFC98A, 'M' to 0xFFFF9A6B,
    )

    private val stories = mapOf(
        "Betelgeuse" to "Avcı'nın omzundaki kızıl üstdev. Güneş'in yerinde olsaydı Mars yörüngesinin ötesine uzanabilirdi. Ömrünün sonunda bir süpernova olarak patlayacak.",
        "Rigel" to "Avcı'nın ayağındaki mavi üstdev. Güneş'ten on binlerce kat daha parlaktır.",
        "Sirius" to "Gece göğünün en parlak yıldızı. Eski Mısır'da şafakla birlikte doğuşu, Nil'in taşma mevsimini haber verirdi. Türkçe adı Akyıldız.",
        "Polaris" to "Dünya'nın dönme eksenine çok yakın durduğu için bütün gökyüzü onun etrafında döner gibi görünür. Yüksekliği, bulunduğun enlemi verir. Türkler ona Demirkazık derdi.",
        "Vega" to "Yaklaşık 12.000 yıl sonra kutup yıldızlığı sırası ona gelecek. Güneş'ten sonra fotoğrafı çekilen ilk yıldızdır (1850).",
        "Antares" to "Adı 'Ares'in rakibi' demektir, çünkü kızıl rengi Mars'la karıştırılır.",
        "Altair" to "Kendi etrafında yaklaşık 9 saatte döner. Bu hız yüzünden kutuplarından basık bir şekli vardır.",
        "Deneb" to "Çıplak gözle görülen en uzak parlak yıldızlardan biri. Uzaklığı bu yüzden kesin değildir.",
        "Aldebaran" to "Boğa'nın gözü. Adı Arapça 'takip eden' demektir, çünkü gökyüzünde Ülker'in peşinden gider.",
        "Alcyone" to "Ülker (Pleiades) kümesinin en parlak yıldızı. Küme, birlikte doğmuş yüzlerce genç yıldızdan oluşur.",
        "Arcturus" to "Kuzey yarımkürenin en parlak yıldızı. Büyük Ayı'nın sapını izleyince ona ulaşırsın.",
        "Capella" to "Tek bir nokta gibi görünür ama aslında dört yıldızlı bir sistemdir.",
        "Algol" to "Şeytan Yıldızı. Yaklaşık 2,9 günde bir gözle fark edilecek kadar söner, çünkü eşi önünden geçer.",
        "Mizar" to "Yanındaki sönük Alkor ile birlikte eskiden göz testi olarak kullanılırdı.",
        "Spica" to "Birbirinin etrafında yalnızca 4 günde dönen iki sıcak yıldız.",
        "Fomalhaut" to "Çevresinde devasa bir toz diski bulunan genç bir yıldız.",
        "Procyon" to "Adı 'köpekten önce' demektir, çünkü Sirius'tan hemen önce doğar.",
        "Pollux" to "Çevresinde dev bir gezegen dolandığı bilinen, Güneş'e en yakın dev yıldızlardan biri.",
        "Regulus" to "Aslan'ın kalbi. Adı Latince 'küçük kral' demektir.",
        "Thuban" to "Piramitler inşa edilirken kutup yıldızı oydu.",
        "Albireo" to "Küçük bir teleskopla biri altın, biri mavi iki yıldıza ayrılır.",
    )

    /** Yıldız tanımlama kısayolu: sağ açıklık saat + dakika, dik açıklık derece (J2000). */
    private fun s(id: String, con: String?, h: Int, m: Double, dec: Double, mag: Double, ly: Double, sp: Char, name: String = id) =
        SkyObject(id, name, SkyType.YILDIZ, con, sphere((h + m / 60) * 15, dec), null, mag, ly, spectral.getValue(sp), stories[id])

    val stars: List<SkyObject> = listOf(
        s("Betelgeuse", "ORI", 5, 55.2, 7.41, 0.50, 548.0, 'M'), s("Rigel", "ORI", 5, 14.5, -8.20, 0.13, 863.0, 'B'),
        s("Bellatrix", "ORI", 5, 25.1, 6.35, 1.64, 250.0, 'B'), s("Alnilam", "ORI", 5, 36.2, -1.20, 1.69, 1340.0, 'B'),
        s("Alnitak", "ORI", 5, 40.8, -1.94, 1.77, 1260.0, 'O'), s("Mintaka", "ORI", 5, 32.0, -0.30, 2.23, 1200.0, 'O'),
        s("Saiph", "ORI", 5, 47.8, -9.67, 2.09, 650.0, 'B'), s("Meissa", "ORI", 5, 35.1, 9.93, 3.40, 1100.0, 'O'),
        s("Tabit", "ORI", 4, 49.8, 6.96, 3.19, 26.3, 'F'), s("Chi1 Ori", "ORI", 5, 54.4, 20.28, 4.40, 28.3, 'G', "Chi¹ Orionis"),
        s("Dubhe", "UMA", 11, 3.7, 61.75, 1.79, 123.0, 'K'), s("Merak", "UMA", 11, 1.8, 56.38, 2.37, 80.0, 'A'),
        s("Phecda", "UMA", 11, 53.8, 53.69, 2.44, 83.0, 'A'), s("Megrez", "UMA", 12, 15.4, 57.03, 3.31, 80.5, 'A'),
        s("Alioth", "UMA", 12, 54.0, 55.96, 1.77, 82.6, 'A'), s("Mizar", "UMA", 13, 23.9, 54.93, 2.04, 83.0, 'A'),
        s("Alkaid", "UMA", 13, 47.5, 49.31, 1.86, 104.0, 'B'),
        s("Polaris", "UMI", 2, 31.8, 89.26, 1.98, 433.0, 'F', "Kutup Yıldızı"), s("Kochab", "UMI", 14, 50.7, 74.16, 2.08, 131.0, 'K'),
        s("Pherkad", "UMI", 15, 20.7, 71.83, 3.05, 487.0, 'A'), s("Yildun", "UMI", 17, 32.2, 86.59, 4.36, 172.0, 'A'),
        s("Eps UMi", "UMI", 16, 46.0, 82.04, 4.20, 300.0, 'G', "Epsilon Ursae Minoris"), s("Zet UMi", "UMI", 15, 44.1, 77.79, 4.30, 369.0, 'A', "Zeta Ursae Minoris"),
        s("Eta UMi", "UMI", 16, 17.5, 75.76, 4.95, 97.0, 'F', "Eta Ursae Minoris"),
        s("Schedar", "CAS", 0, 40.5, 56.54, 2.23, 228.0, 'K'), s("Caph", "CAS", 0, 9.2, 59.15, 2.27, 54.7, 'F'),
        s("Navi", "CAS", 0, 56.7, 60.72, 2.47, 550.0, 'B'), s("Ruchbah", "CAS", 1, 25.8, 60.24, 2.68, 99.0, 'A'),
        s("Segin", "CAS", 1, 54.4, 63.67, 3.37, 410.0, 'B'), s("Achird", "CAS", 0, 49.1, 57.82, 3.45, 19.4, 'G'),
        s("Deneb", "CYG", 20, 41.4, 45.28, 1.25, 2600.0, 'A'), s("Sadr", "CYG", 20, 22.2, 40.26, 2.23, 1800.0, 'F'),
        s("Aljanah", "CYG", 20, 46.2, 33.97, 2.48, 72.7, 'K'), s("Fawaris", "CYG", 19, 45.0, 45.13, 2.87, 165.0, 'B'),
        s("Albireo", "CYG", 19, 30.7, 27.96, 3.08, 430.0, 'K'),
        s("Vega", "LYR", 18, 36.9, 38.78, 0.03, 25.0, 'A'), s("Sheliak", "LYR", 18, 50.1, 33.36, 3.50, 960.0, 'B'),
        s("Sulafat", "LYR", 18, 58.9, 32.69, 3.25, 620.0, 'B'), s("Del Lyr", "LYR", 18, 54.5, 36.90, 4.30, 740.0, 'M', "Delta² Lyrae"),
        s("Zet Lyr", "LYR", 18, 44.8, 37.61, 4.36, 156.0, 'A', "Zeta Lyrae"),
        s("Altair", "AQL", 19, 50.8, 8.87, 0.77, 16.7, 'A'), s("Tarazed", "AQL", 19, 46.3, 10.61, 2.72, 395.0, 'K'),
        s("Alshain", "AQL", 19, 55.3, 6.41, 3.71, 44.7, 'G'), s("Okab", "AQL", 19, 5.4, 13.86, 2.99, 83.0, 'A'),
        s("The Aql", "AQL", 20, 11.3, -0.82, 3.24, 286.0, 'B', "Theta Aquilae"), s("Del Aql", "AQL", 19, 25.5, 3.11, 3.36, 50.6, 'F', "Delta Aquilae"),
        s("Lam Aql", "AQL", 19, 6.2, -4.88, 3.43, 125.0, 'B', "Lambda Aquilae"),
        s("Regulus", "LEO", 10, 8.4, 11.97, 1.36, 79.3, 'B'), s("Denebola", "LEO", 11, 49.1, 14.57, 2.14, 35.9, 'A'),
        s("Algieba", "LEO", 10, 20.0, 19.84, 2.01, 130.0, 'K'), s("Zosma", "LEO", 11, 14.1, 20.52, 2.56, 58.4, 'A'),
        s("Chertan", "LEO", 11, 14.2, 15.43, 3.33, 165.0, 'A'), s("Adhafera", "LEO", 10, 16.7, 23.42, 3.43, 274.0, 'F'),
        s("Eta Leo", "LEO", 10, 7.3, 16.76, 3.49, 1270.0, 'A', "Eta Leonis"), s("Eps Leo", "LEO", 9, 45.9, 23.77, 2.98, 247.0, 'G', "Epsilon Leonis"),
        s("Rasalas", "LEO", 9, 52.8, 26.01, 3.88, 124.0, 'K'),
        s("Aldebaran", "TAU", 4, 35.9, 16.51, 0.86, 65.3, 'K'), s("Elnath", "TAU", 5, 26.3, 28.61, 1.65, 134.0, 'B'),
        s("Tianguan", "TAU", 5, 37.6, 21.14, 3.00, 440.0, 'B'), s("Alcyone", "TAU", 3, 47.5, 24.11, 2.87, 440.0, 'B', "Ülker (Alcyone)"),
        s("Gam Tau", "TAU", 4, 19.8, 15.63, 3.65, 154.0, 'K', "Gamma Tauri"), s("Ain", "TAU", 4, 28.6, 19.18, 3.53, 147.0, 'K'),
        s("Lam Tau", "TAU", 4, 0.7, 12.49, 3.47, 480.0, 'B', "Lambda Tauri"), s("Del Tau", "TAU", 4, 22.9, 17.54, 3.76, 156.0, 'K', "Delta Tauri"),
        s("Atlas", "TAU", 3, 49.2, 24.05, 3.63, 440.0, 'B'), s("Electra", "TAU", 3, 44.9, 24.11, 3.70, 440.0, 'B'),
        s("Maia", "TAU", 3, 45.8, 24.37, 3.87, 440.0, 'B'), s("Merope", "TAU", 3, 46.3, 23.95, 4.18, 440.0, 'B'),
        s("Taygeta", "TAU", 3, 45.2, 24.47, 4.30, 440.0, 'B'),
        s("Pollux", "GEM", 7, 45.3, 28.03, 1.14, 33.8, 'K'), s("Castor", "GEM", 7, 34.6, 31.89, 1.58, 51.0, 'A'),
        s("Alhena", "GEM", 6, 37.7, 16.40, 1.93, 109.0, 'A'), s("Mebsuta", "GEM", 6, 43.9, 25.13, 3.06, 840.0, 'G'),
        s("Tejat", "GEM", 6, 23.0, 22.51, 2.88, 230.0, 'M'), s("Wasat", "GEM", 7, 20.1, 21.98, 3.53, 60.0, 'F'),
        s("Mekbuda", "GEM", 7, 4.1, 20.57, 3.90, 1200.0, 'F'),
        s("Sirius", "CMA", 6, 45.1, -16.72, -1.46, 8.6, 'A', "Sirius (Akyıldız)"), s("Mirzam", "CMA", 6, 22.7, -17.96, 1.98, 490.0, 'B'),
        s("Wezen", "CMA", 7, 8.4, -26.39, 1.84, 1600.0, 'F'), s("Adhara", "CMA", 6, 58.6, -28.97, 1.50, 430.0, 'B'),
        s("Aludra", "CMA", 7, 24.1, -29.30, 2.45, 2000.0, 'B'),
        s("Procyon", "CMI", 7, 39.3, 5.22, 0.34, 11.5, 'F'), s("Gomeisa", "CMI", 7, 27.2, 8.29, 2.90, 160.0, 'B'),
        s("Capella", "AUR", 5, 16.7, 46.00, 0.08, 42.9, 'G'), s("Menkalinan", "AUR", 5, 59.5, 44.95, 1.90, 81.0, 'A'),
        s("Mahasim", "AUR", 5, 59.7, 37.21, 2.62, 166.0, 'A'), s("Hassaleh", "AUR", 4, 57.0, 33.17, 2.69, 490.0, 'K'),
        s("Haedus", "AUR", 5, 6.5, 41.23, 3.17, 243.0, 'B'),
        s("Markab", "PEG", 23, 4.8, 15.21, 2.49, 133.0, 'B'), s("Scheat", "PEG", 23, 3.8, 28.08, 2.42, 196.0, 'M'),
        s("Algenib", "PEG", 0, 13.2, 15.18, 2.83, 390.0, 'B'), s("Enif", "PEG", 21, 44.2, 9.88, 2.39, 690.0, 'K'),
        s("Homam", "PEG", 22, 41.5, 10.83, 3.40, 204.0, 'B'), s("Biham", "PEG", 22, 10.2, 6.20, 3.53, 92.0, 'A'),
        s("Matar", "PEG", 22, 43.0, 30.22, 2.94, 214.0, 'G'),
        s("Alpheratz", "AND", 0, 8.4, 29.09, 2.06, 97.0, 'B'), s("Mirach", "AND", 1, 9.7, 35.62, 2.05, 197.0, 'M'),
        s("Almach", "AND", 2, 3.9, 42.33, 2.10, 390.0, 'K'), s("Del And", "AND", 0, 39.3, 30.86, 3.27, 106.0, 'K', "Delta Andromedae"),
        s("Mirfak", "PER", 3, 24.3, 49.86, 1.79, 510.0, 'F'), s("Algol", "PER", 3, 8.2, 40.96, 2.12, 90.0, 'B'),
        s("Gam Per", "PER", 3, 4.8, 53.51, 2.93, 243.0, 'G', "Gamma Persei"), s("Del Per", "PER", 3, 42.9, 47.79, 3.01, 520.0, 'B', "Delta Persei"),
        s("Eps Per", "PER", 3, 57.9, 40.01, 2.89, 640.0, 'B', "Epsilon Persei"), s("Zet Per", "PER", 3, 54.1, 31.88, 2.85, 750.0, 'B', "Zeta Persei"),
        s("Iot Per", "PER", 3, 9.1, 49.61, 4.05, 34.4, 'G', "Iota Persei"),
        s("Hamal", "ARI", 2, 7.2, 23.46, 2.00, 66.0, 'K'), s("Sheratan", "ARI", 1, 54.6, 20.81, 2.64, 59.0, 'A'),
        s("Mesarthim", "ARI", 1, 53.5, 19.29, 3.90, 164.0, 'A'), s("Bharani", "ARI", 2, 50.0, 27.26, 3.63, 166.0, 'B'),
        s("Arcturus", "BOO", 14, 15.7, 19.18, -0.05, 36.7, 'K'), s("Izar", "BOO", 14, 45.0, 27.07, 2.37, 203.0, 'K'),
        s("Muphrid", "BOO", 13, 54.7, 18.40, 2.68, 37.0, 'G'), s("Seginus", "BOO", 14, 32.1, 38.31, 3.03, 87.0, 'A'),
        s("Nekkar", "BOO", 15, 1.9, 40.39, 3.50, 225.0, 'G'), s("Del Boo", "BOO", 15, 15.5, 33.31, 3.47, 122.0, 'G', "Delta Boötis"),
        s("Rho Boo", "BOO", 14, 31.8, 30.37, 3.58, 160.0, 'K', "Rho Boötis"), s("Xi Boo", "BOO", 14, 51.4, 19.10, 4.60, 21.9, 'G', "Xi Boötis"),
        s("Alphecca", "CRB", 15, 34.7, 26.71, 2.23, 75.0, 'A'), s("Nusakan", "CRB", 15, 27.8, 29.11, 3.68, 112.0, 'F'),
        s("Gam CrB", "CRB", 15, 42.7, 26.30, 3.84, 146.0, 'A', "Gamma Coronae Borealis"), s("The CrB", "CRB", 15, 32.9, 31.36, 4.14, 375.0, 'B', "Theta Coronae Borealis"),
        s("Eps CrB", "CRB", 15, 57.6, 26.88, 4.15, 221.0, 'K', "Epsilon Coronae Borealis"),
        s("Spica", "VIR", 13, 25.2, -11.16, 0.98, 250.0, 'B', "Spica (Başakçı)"), s("Porrima", "VIR", 12, 41.7, -1.45, 2.74, 38.0, 'F'),
        s("Vindemiatrix", "VIR", 13, 2.2, 10.96, 2.83, 110.0, 'G'), s("Minelauva", "VIR", 12, 55.6, 3.40, 3.38, 198.0, 'M'),
        s("Zavijava", "VIR", 11, 50.7, 1.76, 3.61, 36.0, 'F'), s("Heze", "VIR", 13, 34.7, -0.60, 3.37, 74.0, 'A'),
        s("Zaniah", "VIR", 12, 19.9, -0.67, 3.89, 265.0, 'A'), s("61 Vir", "VIR", 13, 18.4, -18.31, 4.74, 27.9, 'G', "61 Virginis"),
        s("Antares", "SCO", 16, 29.4, -26.43, 1.06, 550.0, 'M'), s("Dschubba", "SCO", 16, 0.3, -22.62, 2.29, 440.0, 'B'),
        s("Acrab", "SCO", 16, 5.4, -19.81, 2.56, 400.0, 'B'), s("Fang", "SCO", 15, 58.9, -26.11, 2.89, 590.0, 'B'),
        s("Alniyat", "SCO", 16, 21.2, -25.59, 2.90, 700.0, 'B'), s("Paikauhale", "SCO", 16, 35.9, -28.22, 2.82, 470.0, 'B'),
        s("Larawag", "SCO", 16, 50.2, -34.29, 2.29, 64.0, 'K'), s("Mu Sco", "SCO", 16, 51.9, -38.05, 3.00, 500.0, 'B', "Mu Scorpii"),
        s("Zet Sco", "SCO", 16, 54.6, -42.36, 3.62, 135.0, 'K', "Zeta² Scorpii"), s("Eta Sco", "SCO", 17, 12.2, -43.24, 3.32, 73.0, 'F', "Eta Scorpii"),
        s("Sargas", "SCO", 17, 37.3, -43.00, 1.86, 300.0, 'F'), s("Iot Sco", "SCO", 17, 47.6, -40.13, 3.00, 1900.0, 'F', "Iota¹ Scorpii"),
        s("Kap Sco", "SCO", 17, 42.5, -39.03, 2.39, 480.0, 'B', "Kappa Scorpii"), s("Shaula", "SCO", 17, 33.6, -37.10, 1.62, 570.0, 'B'),
        s("Kaus Australis", "SGR", 18, 24.2, -34.38, 1.85, 143.0, 'B'), s("Kaus Media", "SGR", 18, 21.0, -29.83, 2.70, 348.0, 'K'),
        s("Kaus Borealis", "SGR", 18, 28.0, -25.42, 2.81, 78.0, 'K'), s("Nunki", "SGR", 18, 55.3, -26.30, 2.05, 228.0, 'B'),
        s("Ascella", "SGR", 19, 2.6, -29.88, 2.59, 88.0, 'A'), s("Alnasl", "SGR", 18, 5.8, -30.42, 2.98, 97.0, 'K'),
        s("Phi Sgr", "SGR", 18, 45.7, -26.99, 3.17, 240.0, 'B', "Phi Sagittarii"), s("Tau Sgr", "SGR", 19, 6.9, -27.67, 3.32, 122.0, 'K', "Tau Sagittarii"),
        s("Kornephoros", "HER", 16, 30.2, 21.49, 2.77, 139.0, 'G'), s("Zet Her", "HER", 16, 41.3, 31.60, 2.81, 35.0, 'G', "Zeta Herculis"),
        s("Eta Her", "HER", 16, 42.9, 38.92, 3.53, 109.0, 'G', "Eta Herculis"), s("Pi Her", "HER", 17, 15.0, 36.81, 3.16, 377.0, 'K', "Pi Herculis"),
        s("Eps Her", "HER", 17, 0.3, 30.93, 3.92, 155.0, 'A', "Epsilon Herculis"), s("Sarin", "HER", 17, 15.0, 24.84, 3.14, 75.0, 'A'),
        s("Mu Her", "HER", 17, 46.5, 27.72, 3.42, 27.1, 'G', "Mu Herculis"),
        s("Alderamin", "CEP", 21, 18.6, 62.59, 2.51, 49.0, 'A'), s("Alfirk", "CEP", 21, 28.7, 70.56, 3.23, 690.0, 'B'),
        s("Errai", "CEP", 23, 39.3, 77.63, 3.21, 45.0, 'K'), s("Iot Cep", "CEP", 22, 49.7, 66.20, 3.52, 115.0, 'K', "Iota Cephei"),
        s("Zet Cep", "CEP", 22, 10.9, 58.20, 3.35, 840.0, 'K', "Zeta Cephei"),
        s("Eltanin", "DRA", 17, 56.6, 51.49, 2.23, 154.0, 'K'), s("Rastaban", "DRA", 17, 30.4, 52.30, 2.79, 380.0, 'G'),
        s("Grumium", "DRA", 17, 53.5, 56.87, 3.75, 113.0, 'K'), s("Altais", "DRA", 19, 12.6, 67.66, 3.07, 97.0, 'G'),
        s("Aldhibah", "DRA", 17, 8.8, 65.71, 3.17, 330.0, 'B'), s("Athebyne", "DRA", 16, 24.0, 61.51, 2.74, 92.0, 'G'),
        s("Edasich", "DRA", 15, 24.9, 58.97, 3.29, 101.0, 'K'), s("Thuban", "DRA", 14, 4.4, 64.38, 3.65, 303.0, 'A'),
        s("Kap Dra", "DRA", 12, 33.5, 69.79, 3.87, 490.0, 'B', "Kappa Draconis"), s("Giausar", "DRA", 11, 31.4, 69.33, 3.84, 333.0, 'M'),
        s("Alsafi", "DRA", 19, 32.4, 69.66, 4.68, 18.8, 'K'),
        s("Gienah", "CRV", 12, 15.8, -17.54, 2.59, 154.0, 'B'), s("Algorab", "CRV", 12, 29.9, -16.52, 2.95, 87.0, 'A'),
        s("Kraz", "CRV", 12, 34.4, -23.40, 2.65, 146.0, 'G'), s("Minkar", "CRV", 12, 10.1, -22.62, 3.00, 318.0, 'K'),
        s("Fomalhaut", null, 22, 57.7, -29.62, 1.16, 25.1, 'A'), s("Rasalhague", null, 17, 34.9, 12.56, 2.07, 48.6, 'A'),
        s("Alphard", null, 9, 27.6, -8.66, 1.98, 177.0, 'K'), s("Diphda", null, 0, 43.6, -17.99, 2.02, 96.0, 'K'),
        s("Menkar", null, 3, 2.3, 4.09, 2.53, 249.0, 'M'), s("Zubeneschamali", null, 15, 17.0, -9.38, 2.61, 185.0, 'B'),
        s("Zubenelgenubi", null, 14, 50.9, -16.04, 2.75, 76.0, 'A'), s("Canopus", null, 6, 24.0, -52.70, -0.74, 310.0, 'A'),
        s("Tau Cet", null, 1, 44.1, -15.94, 3.50, 11.9, 'G', "Tau Ceti"), s("Ran", null, 3, 32.9, -9.46, 3.73, 10.5, 'K', "Ran (Epsilon Eridani)"),
        s("70 Oph", null, 18, 5.5, 2.50, 4.03, 16.7, 'K', "70 Ophiuchi"), s("Gam Lep", null, 5, 44.5, -22.45, 3.60, 29.1, 'F', "Gamma Leporis"),
        s("Bet Com", null, 13, 11.9, 27.88, 4.26, 29.9, 'F', "Beta Comae Berenices"), s("Chara", null, 12, 33.7, 41.36, 4.25, 27.5, 'G'),
    )

    private val starById = stars.associateBy { it.id }
    fun star(id: String) = starById.getValue(id)

    private fun c(code: String, name: String, story: String, vararg lines: String) =
        Constellation(code, name, story, lines.map { it.split(">") })

    val constellations = listOf(
        c("ORI", "Avcı (Orion)", "Kış göğünün en görkemli takımyıldızı. Yan yana üç yıldız, avcının kemeridir.", "Meissa>Betelgeuse>Alnitak>Saiph>Rigel>Mintaka>Bellatrix>Meissa", "Alnitak>Alnilam>Mintaka", "Betelgeuse>Bellatrix>Tabit"),
        c("UMA", "Büyük Ayı", "Yedi parlak yıldızı kepçeye benzer. Türk kültüründe adı Yedigen'dir.", "Alkaid>Mizar>Alioth>Megrez>Phecda>Merak>Dubhe>Megrez"),
        c("UMI", "Küçük Ayı", "Kuyruğunun ucunda Kutup Yıldızı durur.", "Polaris>Yildun>Eps UMi>Zet UMi>Kochab>Pherkad>Eta UMi>Zet UMi"),
        c("CAS", "Kraliçe (Cassiopeia)", "Kibriyle ünlü kraliçe, tahtında W harfi gibi oturur.", "Caph>Schedar>Navi>Ruchbah>Segin"),
        c("CYG", "Kuğu", "Samanyolu boyunca uçan bir kuğu. Kuzey Haçı olarak da bilinir.", "Deneb>Sadr>Albireo", "Fawaris>Sadr>Aljanah"),
        c("LYR", "Çalgı (Lir)", "Orpheus'un liri. En parlak yıldızı Vega'dır.", "Vega>Zet Lyr>Sheliak>Sulafat>Del Lyr>Zet Lyr"),
        c("AQL", "Kartal", "Zeus'un şimşeklerini taşıyan kartal.", "Tarazed>Altair>Alshain>The Aql", "Altair>Del Aql>Lam Aql", "Del Aql>Okab>Tarazed"),
        c("LEO", "Aslan", "Herkül'ün yendiği Nemea aslanı. Ters soru işareti yelesidir.", "Eps Leo>Rasalas>Adhafera>Algieba>Eta Leo>Regulus>Chertan>Denebola>Zosma>Algieba", "Zosma>Chertan"),
        c("TAU", "Boğa", "Kızıl gözü Aldebaran, omzunda Ülker kümesi vardır.", "Elnath>Ain>Del Tau>Gam Tau>Aldebaran>Tianguan", "Gam Tau>Lam Tau"),
        c("GEM", "İkizler", "Castor ve Pollux adlı ayrılmaz kardeşler.", "Castor>Mebsuta>Tejat", "Pollux>Wasat>Mekbuda>Alhena", "Castor>Pollux"),
        c("CMA", "Büyük Köpek", "Avcı'nın peşindeki sadık köpek. Burnunda Sirius parlar.", "Mirzam>Sirius>Wezen>Aludra", "Wezen>Adhara"),
        c("CMI", "Küçük Köpek", "Avcı'nın ikinci köpeği. İki yıldızdan oluşur.", "Procyon>Gomeisa"),
        c("AUR", "Arabacı", "Capella'nın süslediği beşgen.", "Capella>Menkalinan>Mahasim>Elnath>Hassaleh>Haedus>Capella"),
        c("PEG", "Kanatlı At (Pegasus)", "Gövdesi, sonbahar göğünün Büyük Karesi'dir.", "Alpheratz>Scheat>Markab>Algenib>Alpheratz", "Markab>Homam>Biham>Enif", "Scheat>Matar"),
        c("AND", "Andromeda", "Zincire vurulan prenses. Yanında komşu galaksimiz bulunur.", "Alpheratz>Del And>Mirach>Almach"),
        c("PER", "Kahraman (Perseus)", "Medusa'yı yenen kahraman. Algol, Medusa'nın gözüdür.", "Gam Per>Mirfak>Del Per>Eps Per>Zet Per", "Mirfak>Algol"),
        c("ARI", "Koç", "Altın postlu koç.", "Bharani>Hamal>Sheratan>Mesarthim"),
        c("BOO", "Çoban", "Uçurtmaya benzer, dibinde Arcturus parlar.", "Muphrid>Arcturus>Izar>Del Boo>Nekkar>Seginus>Rho Boo>Arcturus"),
        c("CRB", "Kuzey Tacı", "Prenses Ariadne'nin düğün tacı.", "The CrB>Nusakan>Alphecca>Gam CrB>Eps CrB"),
        c("VIR", "Başak", "Elinde buğday başağı (Spica) tutan tanrıça.", "Spica>Porrima>Zaniah>Zavijava", "Porrima>Minelauva>Vindemiatrix", "Minelauva>Heze>Spica"),
        c("SCO", "Akrep", "Avcı'yı sokan akrep. Bu yüzden ikisi aynı anda gökte görünmez.", "Acrab>Dschubba>Fang", "Dschubba>Alniyat>Antares>Paikauhale>Larawag>Mu Sco>Zet Sco>Eta Sco>Sargas>Iot Sco>Kap Sco>Shaula"),
        c("SGR", "Yay", "Çaydanlık biçimi Samanyolu'nun merkezine bakar.", "Alnasl>Kaus Media>Kaus Australis>Alnasl", "Kaus Media>Kaus Borealis>Phi Sgr>Nunki>Tau Sgr>Ascella>Phi Sgr>Kaus Media", "Ascella>Kaus Australis"),
        c("HER", "Herkül", "On iki görevin kahramanı.", "Kornephoros>Zet Her>Eta Her>Pi Her>Eps Her>Zet Her", "Eps Her>Sarin"),
        c("CEP", "Kral (Cepheus)", "Kraliçe'nin eşi. Çocuk çizimi bir eve benzer.", "Alderamin>Alfirk>Errai>Iot Cep>Zet Cep>Alderamin", "Alfirk>Iot Cep"),
        c("DRA", "Ejderha", "Kutup Yıldızı'nın etrafına dolanan ejderha.", "Grumium>Rastaban>Eltanin>Grumium>Altais>Aldhibah>Athebyne>Edasich>Thuban>Kap Dra>Giausar"),
        c("CRV", "Karga", "Apollon'un küçük ama kolay tanınan kargası.", "Gienah>Algorab>Kraz>Minkar>Gienah"),
    )
    private val conByCode = constellations.associateBy { it.code }
    fun constellation(code: String?) = code?.let { conByCode[it] }

    private fun p(p: Planet, mag: Double, color: Long, story: String) =
        SkyObject(p.name, p.label, SkyType.GEZEGEN, planet = p, magnitude = mag, color = color, story = story)

    val planets = listOf(
        p(Planet.MERKUR, 0.2, 0xFFD8C7B0, "Güneş'e en yakın gezegen. Bir yılı yalnızca 88 gün sürer."),
        p(Planet.VENUS, -4.2, 0xFFFFF3D0, "Ay'dan sonra gecenin en parlak cismi. Halk arasında Çoban Yıldızı denir, ama bir gezegendir."),
        p(Planet.MARS, 0.5, 0xFFFF7A4D, "Kızıl gezegen. Rengini yüzeyindeki demir oksitten, yani pastan alır."),
        p(Planet.JUPITER, -2.3, 0xFFFFDDB0, "Güneş Sistemi'nin en büyük gezegeni. Bir dürbünle dört büyük uydusunu görebilirsin."),
        p(Planet.SATURN, 0.7, 0xFFF3DA9B, "Halkaları küçük bir teleskopla bile görülür."),
        p(Planet.URANUS, 5.7, 0xFF9FE8EA, "Yan yatmış gezegen. Güneş'in etrafında adeta yuvarlanarak döner."),
        p(Planet.NEPTUN, 7.8, 0xFF6F8FFF, "Gözlenmeden önce yeri matematikle hesaplanan ilk gezegen (1846). Teleskop gerektirir."),
    )
    val sun = SkyObject("SUN", "Güneş", SkyType.GUNES, magnitude = -26.7, color = 0xFFFFD060, story = "Işığı bize yaklaşık 8 dakikada ulaşır. Güneş'e asla çıplak gözle, dürbünle ya da teleskopla bakma.")
    val moon = SkyObject("MOON", "Ay", SkyType.AY, magnitude = -12.0, color = 0xFFF2F0E6, story = "Dünya'nın tek doğal uydusu. Her yıl bizden yaklaşık 3,8 cm uzaklaşır.")
    val andromeda = SkyObject("M31", "Andromeda Galaksisi", SkyType.GALAKSI, "AND", sphere(10.68, 41.27), null, 3.4, 2_500_000.0, 0xFFC9B8FF, "Çıplak gözle görebileceğin en uzak cisimlerden biri. Bir trilyon kadar yıldız barındırır.")

    val solarSystem = listOf(sun, moon) + planets
    val all = solarSystem + stars + andromeda
    private val byId = all.associateBy { it.id }
    fun find(id: String) = byId[id]

    /** Işığı, kullanıcının doğduğu yıllarda yola çıkmış yıldızı bulur. */
    fun birthStar(age: Int) = stars.minBy { abs(it.distanceLy!! - age) }

    private val history = listOf(
        -500 to "Klasik Yunan çağı başlıyordu", -44 to "Julius Caesar öldürülüyordu", 330 to "Konstantinopolis başkent oluyordu",
        622 to "Hicret yaşanıyordu", 762 to "Bağdat kuruluyordu", 1071 to "Malazgirt Savaşı yapılıyordu",
        1207 to "Mevlana doğuyordu", 1299 to "Osmanlı Beyliği kuruluyordu", 1453 to "İstanbul fethediliyordu",
        1481 to "Fatih Sultan Mehmet'in dönemi kapanıyordu", 1492 to "Kolomb Amerika'ya varıyordu", 1557 to "Süleymaniye Camii tamamlanıyordu", 1577 to "Takiyüddin İstanbul'da gözlemevi kuruyordu",
        1609 to "Galileo teleskobunu göğe çeviriyordu", 1687 to "Newton Principia'yı yayımlıyordu", 1789 to "Fransız Devrimi başlıyordu",
        1846 to "Neptün keşfediliyordu", 1881 to "Atatürk doğuyordu", 1903 to "Wright kardeşler ilk uçuşu yapıyordu",
        1923 to "Cumhuriyet ilan ediliyordu", 1945 to "İkinci Dünya Savaşı bitiyordu", 1961 to "Gagarin uzaya çıkıyordu",
        1969 to "İnsanlık Ay'a ayak basıyordu", 1990 to "Hubble Uzay Teleskobu fırlatılıyordu", 1999 to "Türkiye'den tam Güneş tutulması izleniyordu",
        2008 to "ilk Android telefon satışa çıkıyordu", 2012 to "Curiosity Mars'a iniyordu", 2021 to "James Webb Teleskobu fırlatılıyordu",
    )

    /** "Bu ışık yola çıktığında..." cümlesi için döneme en yakın olayı seçer. */
    fun eventNear(year: Int): Pair<Int, String>? =
        history.minBy { abs(it.first - year) }.takeIf { abs(it.first - year) <= maxOf(2, (2026 - year) / 40) }
}
