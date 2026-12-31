package com.gokkubbe.astro

import kotlin.math.*

/** Üç boyutlu vektör. Gökyüzündeki her yön, birim vektör olarak tutulur. */
data class Vec3(val x: Double, val y: Double, val z: Double) {
    operator fun plus(o: Vec3) = Vec3(x + o.x, y + o.y, z + o.z)
    operator fun minus(o: Vec3) = Vec3(x - o.x, y - o.y, z - o.z)
    operator fun times(k: Double) = Vec3(x * k, y * k, z * k)
    fun dot(o: Vec3) = x * o.x + y * o.y + z * o.z
    fun cross(o: Vec3) = Vec3(y * o.z - z * o.y, z * o.x - x * o.z, x * o.y - y * o.x)
    fun length() = sqrt(dot(this))
    fun normalized() = this * (1.0 / length())
    fun angleTo(o: Vec3) = Math.toDegrees(acos((dot(o) / (length() * o.length())).coerceIn(-1.0, 1.0)))
}

fun sinD(d: Double) = sin(Math.toRadians(d))
fun cosD(d: Double) = cos(Math.toRadians(d))
fun norm360(d: Double) = ((d % 360.0) + 360.0) % 360.0

/** Boylam/enlem benzeri iki açıdan birim vektör üretir. */
fun sphere(lon: Double, lat: Double) = Vec3(cosD(lat) * cosD(lon), cosD(lat) * sinD(lon), sinD(lat))

enum class Planet(val label: String) {
    MERKUR("Merkür"), VENUS("Venüs"), DUNYA("Dünya"), MARS("Mars"),
    JUPITER("Jüpiter"), SATURN("Satürn"), URANUS("Uranüs"), NEPTUN("Neptün")
}

data class MoonPhase(val illumination: Double, val waxing: Boolean, val name: String)

/** Dünya'dan bakıldığında bir cismin yönü (J2000 ekvatoral) ve AB cinsinden uzaklığı. */
data class Position(val direction: Vec3, val distanceAu: Double)

/**
 * Uygulamanın hesap motoru. Android'e bağımlı değildir, bu yüzden birim testleriyle sınanabilir.
 * Gezegenler: JPL'in 1800-2050 için yaklaşık Kepler elemanları. Ay: düşük hassasiyetli almanak serisi.
 */
object Astronomy {
    private const val EPS = 23.43928            // Dünya ekseninin eğikliği (derece)
    const val AU_KM = 149_597_870.7

    fun julianDate(epochMs: Long) = epochMs / 86_400_000.0 + 2_440_587.5
    private fun century(jd: Double) = (jd - 2_451_545.0) / 36_525.0

    /** Yerel yıldız zamanı (derece). */
    fun siderealTime(jd: Double, lonDeg: Double) =
        norm360(280.46061837 + 360.98564736629 * (jd - 2_451_545.0) + lonDeg)

    /** Ekvatoral vektörü yerel ufuk eksenlerine çevirir: x = doğu, y = kuzey, z = başucu. */
    fun toHorizon(v: Vec3, lst: Double, lat: Double): Vec3 {
        val xh = v.x * cosD(lst) + v.y * sinD(lst)
        val yh = -v.x * sinD(lst) + v.y * cosD(lst)
        return Vec3(yh, -sinD(lat) * xh + cosD(lat) * v.z, cosD(lat) * xh + sinD(lat) * v.z)
    }

    fun altitude(h: Vec3) = Math.toDegrees(asin(h.z.coerceIn(-1.0, 1.0)))
    fun azimuth(h: Vec3) = norm360(Math.toDegrees(atan2(h.x, h.y)))

    private fun eclipticToEquatorial(v: Vec3) =
        Vec3(v.x, v.y * cosD(EPS) - v.z * sinD(EPS), v.y * sinD(EPS) + v.z * cosD(EPS))

    // a, e, i, L, günberi boylamı, düğüm boylamı ve ardından bunların yüzyıllık değişimleri
    private val elements = mapOf(
        Planet.MERKUR to doubleArrayOf(0.38709927, 0.20563593, 7.00497902, 252.25032350, 77.45779628, 48.33076593, 0.00000037, 0.00001906, -0.00594749, 149472.67411175, 0.16047689, -0.12534081),
        Planet.VENUS to doubleArrayOf(0.72333566, 0.00677672, 3.39467605, 181.97909950, 131.60246718, 76.67984255, 0.00000390, -0.00004107, -0.00078890, 58517.81538729, 0.00268329, -0.27769418),
        Planet.DUNYA to doubleArrayOf(1.00000261, 0.01671123, -0.00001531, 100.46457166, 102.93768193, 0.0, 0.00000562, -0.00004392, -0.01294668, 35999.37244981, 0.32327364, 0.0),
        Planet.MARS to doubleArrayOf(1.52371034, 0.09339410, 1.84969142, -4.55343205, -23.94362959, 49.55953891, 0.00001847, 0.00007882, -0.00813131, 19140.30268499, 0.44441088, -0.29257343),
        Planet.JUPITER to doubleArrayOf(5.20288700, 0.04838624, 1.30439695, 34.39644051, 14.72847983, 100.47390909, -0.00011607, -0.00013253, -0.00183714, 3034.74612775, 0.21252668, 0.20469106),
        Planet.SATURN to doubleArrayOf(9.53667594, 0.05386179, 2.48599187, 49.95424423, 92.59887831, 113.66242448, -0.00125060, -0.00050991, 0.00193609, 1222.49362201, -0.41897216, -0.28867794),
        Planet.URANUS to doubleArrayOf(19.18916464, 0.04725744, 0.77263783, 313.23810451, 170.95427630, 74.01692503, -0.00196176, -0.00004397, -0.00242939, 428.48202785, 0.40805281, 0.04240589),
        Planet.NEPTUN to doubleArrayOf(30.06992276, 0.00859048, 1.77004347, -55.12002969, 44.96476227, 131.78422574, 0.00026291, 0.00005105, 0.00035372, 218.45945325, -0.32241464, -0.00508664),
    )

    /** Gezegenin Güneş merkezli ekliptik konumu (AB). Kepler denklemi Newton yöntemiyle çözülür. */
    private fun heliocentric(p: Planet, t: Double): Vec3 {
        val k = elements.getValue(p)
        fun el(i: Int) = k[i] + k[i + 6] * t
        val a = el(0); val e = el(1); val inc = el(2); val peri = el(4); val node = el(5)
        val m = Math.toRadians(norm360(el(3) - peri))
        var ea = m + e * sin(m)
        repeat(8) { ea -= (ea - e * sin(ea) - m) / (1 - e * cos(ea)) }
        val x = a * (cos(ea) - e)
        val y = a * sqrt(1 - e * e) * sin(ea)
        val w = peri - node
        val u = x * cosD(w) - y * sinD(w)
        val v = x * sinD(w) + y * cosD(w)
        return Vec3(
            u * cosD(node) - v * sinD(node) * cosD(inc),
            u * sinD(node) + v * cosD(node) * cosD(inc),
            v * sinD(inc),
        )
    }

    fun planet(p: Planet, jd: Double): Position {
        val t = century(jd)
        val g = heliocentric(p, t) - heliocentric(Planet.DUNYA, t)
        return Position(eclipticToEquatorial(g).normalized(), g.length())
    }

    fun sun(jd: Double): Position {
        val g = heliocentric(Planet.DUNYA, century(jd)) * -1.0
        return Position(eclipticToEquatorial(g).normalized(), g.length())
    }

    fun moon(jd: Double): Position {
        val t = century(jd)
        val lon = 218.32 + 481267.881 * t + 6.29 * sinD(135.0 + 477198.87 * t) -
            1.27 * sinD(259.3 - 413335.36 * t) + 0.66 * sinD(235.7 + 890534.22 * t) +
            0.21 * sinD(269.9 + 954397.74 * t) - 0.19 * sinD(357.5 + 35999.05 * t) -
            0.11 * sinD(186.5 + 966404.03 * t) - 1.397 * t   // son terim: J2000'e indirgeme
        val lat = 5.13 * sinD(93.3 + 483202.02 * t) + 0.28 * sinD(228.2 + 960400.89 * t) -
            0.28 * sinD(318.3 + 6003.15 * t) - 0.17 * sinD(217.6 - 407332.21 * t)
        val parallax = 0.9508 + 0.0518 * cosD(135.0 + 477198.87 * t) + 0.0095 * cosD(259.3 - 413335.36 * t) +
            0.0078 * cosD(235.7 + 890534.22 * t) + 0.0028 * cosD(269.9 + 954397.74 * t)
        return Position(eclipticToEquatorial(sphere(lon, lat)), 6378.14 / sinD(parallax) / AU_KM)
    }

    fun moonPhase(jd: Double): MoonPhase {
        val s = sun(jd).direction
        val m = moon(jd).direction
        val illum = (1 - s.dot(m)) / 2
        // Ekliptik kuzeyine göre dönüş yönü: Ay Güneş'in doğusundaysa büyüyordur.
        val north = eclipticToEquatorial(Vec3(0.0, 0.0, 1.0))
        val waxing = s.cross(m).dot(north) > 0
        val name = when {
            illum < 0.03 -> "Yeni Ay"
            illum > 0.97 -> "Dolunay"
            illum in 0.45..0.55 -> if (waxing) "İlk Dördün" else "Son Dördün"
            illum < 0.5 -> if (waxing) "Büyüyen Hilal" else "Küçülen Hilal"
            else -> if (waxing) "Büyüyen Şişkin Ay" else "Küçülen Şişkin Ay"
        }
        return MoonPhase(illum, waxing, name)
    }
}
