package com.gokkubbe

import android.app.Application
import android.content.Context
import android.hardware.GeomagneticField
import androidx.compose.runtime.*
import androidx.core.content.edit
import androidx.lifecycle.AndroidViewModel
import com.gokkubbe.astro.*
import com.gokkubbe.data.*
import org.json.JSONObject
import java.time.ZoneId
import java.time.ZonedDateTime
import kotlin.math.*

/** Kameranın baktığı yön: üç dik birim vektör (doğu-kuzey-yukarı eksenlerinde). */
data class Camera(val right: Vec3, val up: Vec3, val forward: Vec3) {
    companion object {
        fun of(az: Double, alt: Double) = Camera(
            right = Vec3(cosD(az), -sinD(az), 0.0),
            up = Vec3(-sinD(alt) * sinD(az), -sinD(alt) * cosD(az), cosD(alt)),
            forward = Vec3(cosD(alt) * sinD(az), cosD(alt) * cosD(az), sinD(alt)),
        )
    }
}

data class DaySample(val hourOffset: Double, val altitude: Double)
data class RiseSet(val rise: Double?, val set: Double?, val samples: List<DaySample>)

class SkyViewModel(app: Application) : AndroidViewModel(app) {
    private val prefs = app.getSharedPreferences("gokkubbe", Context.MODE_PRIVATE)

    // --- Zaman ve konum ---
    var city by mutableStateOf(Catalog.cities.firstOrNull { it.name == prefs.getString("city", null) } ?: Catalog.cities[0])
        private set
    var timeMs by mutableLongStateOf(System.currentTimeMillis())
        private set
    private var offsetMs = 0.0
    /** Zaman çarpanı: 1 = gerçek zaman, 600 = her saniyede on dakika. */
    var speed by mutableIntStateOf(1)
    var live by mutableStateOf(true)
        private set

    val jd get() = Astronomy.julianDate(timeMs)
    private fun lst(jd: Double) = Astronomy.siderealTime(jd, city.lon)

    // --- Kamera ---
    var az by mutableDoubleStateOf(125.0)
        private set
    var alt by mutableDoubleStateOf(38.0)
        private set
    var fov by mutableDoubleStateOf(75.0)
        private set
    var sensorMode by mutableStateOf(false)
        private set
    private var sensorCamera by mutableStateOf<Camera?>(null)
    val camera: Camera get() = sensorCamera?.takeIf { sensorMode } ?: Camera.of(az, alt)

    // --- Arayüz durumu ---
    var selected by mutableStateOf<SkyObject?>(null)
    var target by mutableStateOf<SkyObject?>(null)
        private set
    private var flying = false
    var nightVision by mutableStateOf(false)
    var showLines by mutableStateOf(true)
    val notes = mutableStateMapOf<String, String>()

    init {
        val saved = JSONObject(prefs.getString("notes", "{}") ?: "{}")
        saved.keys().forEach { notes[it] = saved.getString(it) }
        if (isDaylight()) goToEvening()
    }

    /** Her karede çağrılır: zamanı ilerletir ve kamerayı hedefe doğru kaydırır. */
    fun tick(dtSec: Double) {
        if (speed != 1) offsetMs += (speed - 1) * dtSec * 1000
        timeMs = System.currentTimeMillis() + offsetMs.toLong()
        val t = target
        if (flying && t != null && !sensorMode) {
            val v = horizonOf(t)
            val dAz = ((Astronomy.azimuth(v) - az + 540) % 360) - 180
            val dAlt = Astronomy.altitude(v) - alt
            val k = 1 - exp(-3.5 * dtSec)
            az = norm360(az + dAz * k)
            alt += dAlt * k
            fov += (55 - fov) * k
            if (abs(dAz) < 0.2 && abs(dAlt) < 0.2) flying = false
        }
    }

    fun isDaylight() = horizonOf(Catalog.sun).z > -0.1

    /** Gündüz yıldız görünmez; bu yüzden uygulama gündüz açılırsa o akşamın 21.00 göğü gösterilir. */
    fun goToEvening() {
        val evening = ZonedDateTime.now(ZoneId.of("Europe/Istanbul")).withHour(21).withMinute(0).withSecond(0)
        offsetMs = (evening.toInstant().toEpochMilli() - System.currentTimeMillis()).toDouble()
        timeMs = evening.toInstant().toEpochMilli()
        live = false
    }

    fun shiftTime(hours: Double) { offsetMs += hours * 3_600_000; live = false; timeMs = System.currentTimeMillis() + offsetMs.toLong() }
    fun changeSpeed(s: Int) { speed = s; if (s != 1) live = false }
    fun backToNow() { offsetMs = 0.0; speed = 1; live = true }

    fun pan(dAz: Double, dAlt: Double) {
        flying = false
        az = norm360(az + dAz)
        alt = (alt + dAlt).coerceIn(-30.0, 89.0)
    }
    fun zoom(factor: Double) { flying = false; fov = (fov / factor).coerceIn(12.0, 110.0) }

    fun toggleSensor() {
        // Sensörden çıkarken görüntü zıplamasın diye bakılan yön korunur.
        if (sensorMode) sensorCamera?.let {
            az = Astronomy.azimuth(it.forward)
            alt = Astronomy.altitude(it.forward).coerceIn(-30.0, 89.0)
        }
        sensorMode = !sensorMode
        sensorCamera = null
    }

    /** Dönüş vektörü sensöründen gelen 3x3 matrisi kameraya çevirir ve titremeyi yumuşatır. */
    fun onRotationMatrix(r: FloatArray) {
        val decl = GeomagneticField(city.lat.toFloat(), city.lon.toFloat(), 100f, System.currentTimeMillis()).declination.toDouble()
        // Pusula manyetik kuzeyi gösterir; gerçek kuzeye çevirmek için sapma açısı kadar döndürülür.
        fun column(i: Int): Vec3 {
            val x = r[i].toDouble(); val y = r[i + 3].toDouble()
            return Vec3(x * cosD(decl) + y * sinD(decl), -x * sinD(decl) + y * cosD(decl), r[i + 6].toDouble())
        }
        val old = sensorCamera
        val f = column(2) * -1.0
        val u = column(1)
        val fwd = (if (old == null) f else old.forward * 0.85 + f * 0.15).normalized()
        val upRaw = if (old == null) u else old.up * 0.85 + u * 0.15
        val up = (upRaw - fwd * upRaw.dot(fwd)).normalized()
        sensorCamera = Camera(fwd.cross(up), up, fwd)
    }

    fun flyTo(o: SkyObject) { target = o; flying = true; selected = null }
    fun clearTarget() { target = null; flying = false }

    fun selectCity(c: City) { city = c; prefs.edit { putString("city", c.name) } }

    // --- Gök cismi hesapları ---
    fun position(o: SkyObject, jd: Double = this.jd): Position = when {
        o.fixedDirection != null -> Position(o.fixedDirection, (o.distanceLy ?: 0.0) * 63_241.0)
        o.planet != null -> Astronomy.planet(o.planet, jd)
        o.type == SkyType.AY -> Astronomy.moon(jd)
        else -> Astronomy.sun(jd)
    }

    fun horizonOf(o: SkyObject, jd: Double = this.jd): Vec3 {
        val v = Astronomy.toHorizon(position(o, jd).direction, lst(jd), city.lat)
        if (o.type != SkyType.AY) return v
        // Ay yakın olduğu için yüzeyden bakınca yaklaşık 1 derece daha alçak görünür.
        val a = Astronomy.altitude(v)
        val low = a - 0.95 * cosD(a)
        val z = Astronomy.azimuth(v)
        return Vec3(cosD(low) * sinD(z), cosD(low) * cosD(z), sinD(low))
    }

    fun siderealNow() = lst(jd)

    fun riseSet(o: SkyObject): RiseSet {
        val start = jd
        val samples = (0..96).map { DaySample(it / 4.0, Astronomy.altitude(horizonOf(o, start + it / 96.0))) }
        fun crossing(up: Boolean) = samples.zipWithNext().firstOrNull { (a, b) ->
            if (up) a.altitude < 0 && b.altitude >= 0 else a.altitude >= 0 && b.altitude < 0
        }?.let { (a, b) -> a.hourOffset + 0.25 * a.altitude / (a.altitude - b.altitude) }
        return RiseSet(crossing(true), crossing(false), samples)
    }

    // --- Gözlem defteri ---
    fun isSaved(o: SkyObject) = o.id in notes
    fun toggleSaved(o: SkyObject) { if (isSaved(o)) notes.remove(o.id) else notes[o.id] = ""; persist() }
    fun setNote(id: String, text: String) { notes[id] = text; persist() }
    private fun persist() = prefs.edit { putString("notes", JSONObject(notes.toMap()).toString()) }
}
