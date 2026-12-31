package com.gokkubbe.ui

import android.graphics.Paint
import android.graphics.Typeface
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import com.gokkubbe.Camera
import com.gokkubbe.SkyViewModel
import com.gokkubbe.astro.*
import com.gokkubbe.data.*
import kotlin.math.*
import kotlin.random.Random

/** Gök küresini ekrana düşüren stereografik izdüşüm. Geniş açıda bile takımyıldız şekillerini bozmaz. */
class Projection(private val cam: Camera, fov: Double, val size: Size) {
    private val k = size.width / 2 / (2 * tan(Math.toRadians(fov / 4)))
    fun project(v: Vec3): Offset? {
        val z = v.dot(cam.forward)
        if (z < -0.3) return null
        val s = 2 * k / (1 + z)
        return Offset((size.width / 2 + v.dot(cam.right) * s).toFloat(), (size.height / 2 - v.dot(cam.up) * s).toFloat())
    }
    fun onScreen(p: Offset, margin: Float = 60f) =
        p.x > -margin && p.y > -margin && p.x < size.width + margin && p.y < size.height + margin
}

private class Dust(val dir: Vec3, val radius: Float, val alpha: Float, val color: Color)
private class Cloud(val dir: Vec3, val sizeDeg: Float, val color: Color)

class SkyRenderer {
    /** Galaktik koordinatı ekvatorala çevirir; Samanyolu kuşağı gerçek yerinde çizilsin diye. */
    private fun galactic(l: Double, b: Double): Vec3 {
        val pole = sphere(192.8595, 27.1283)
        val center = sphere(266.405, -28.936)
        val v = sphere(l, b)
        return center * v.x + pole.cross(center) * v.y + pole * v.z
    }

    // Sönük arka plan yıldızları TEMSİLİDİR (rastgele üretilir). Katalogdaki yıldızlar gerçektir ve dokunulabilir.
    private val dust = Random(7).let { r ->
        List(1100) { i ->
            val dir = if (i < 650) galactic(r.nextDouble(360.0), (r.nextDouble() - r.nextDouble()) * 16)
            else sphere(r.nextDouble(360.0), Math.toDegrees(asin(r.nextDouble(-1.0, 1.0))))
            Dust(dir, 0.5f + r.nextFloat() * 0.9f, 0.15f + r.nextFloat() * 0.45f, if (r.nextInt(4) == 0) Color(0xFFFFE0B8) else Color(0xFFCBD6FF))
        }
    }
    private val clouds = Random(3).let { r ->
        List(80) { i ->
            val l = i * 4.5
            val core = exp(-(min(l, 360 - l) / 50).pow(2)).toFloat()   // galaksi merkezi daha parlak
            Cloud(
                galactic(l, (r.nextDouble() - 0.5) * 9), 20f + r.nextFloat() * 12,
                lerp(Color(0xFF5566C8), Color(0xFFD59A78), core * 0.8f).copy(alpha = 0.15f + 0.14f * core),
            )
        }
    }

    private val glow: ImageBitmap = ImageBitmap(96, 96).also { bmp ->
        Canvas(bmp).drawCircle(Offset(48f, 48f), 48f, androidx.compose.ui.graphics.Paint().apply {
            shader = RadialGradientShader(Offset(48f, 48f), 48f, listOf(Color.White, Color.White.copy(alpha = .35f), Color.White.copy(alpha = .08f), Color.Transparent), listOf(0f, .22f, .55f, 1f))
        })
    }

    private val text = Paint(Paint.ANTI_ALIAS_FLAG).apply { textAlign = Paint.Align.CENTER }
    private val sans = Typeface.create("sans-serif", Typeface.NORMAL)
    private val serif = Typeface.create(Typeface.SERIF, Typeface.ITALIC)

    fun DrawScope.glow(center: Offset, radius: Float, color: Color, blend: BlendMode = BlendMode.Plus) {
        val d = (radius * 2).roundToInt().coerceAtLeast(1)
        drawImage(
            glow, dstOffset = IntOffset((center.x - radius).roundToInt(), (center.y - radius).roundToInt()), dstSize = IntSize(d, d),
            alpha = color.alpha, colorFilter = ColorFilter.tint(color.copy(alpha = 1f)), blendMode = blend,
        )
    }

    private fun DrawScope.label(s: String, at: Offset, sp: Float, color: Color, face: Typeface = sans) {
        text.textSize = sp * density
        text.color = color.toArgb()
        text.typeface = face
        drawContext.canvas.nativeCanvas.drawText(s, at.x, at.y, text)
    }

    fun DrawScope.render(vm: SkyViewModel, seconds: Double) {
        val pr = Projection(vm.camera, vm.fov, size)
        val lst = vm.siderealNow()
        val lat = vm.city.lat
        val dp = density
        val zoom = (75 / vm.fov).coerceIn(0.7, 3.0).toFloat()
        val pxPerDeg = size.width / vm.fov.toFloat()

        drawRect(Brush.verticalGradient(listOf(Color(0xFF03040D), Color(0xFF080C24), Color(0xFF101A3E))))

        // 1) Samanyolu
        clouds.forEach { c ->
            val p = pr.project(Astronomy.toHorizon(c.dir, lst, lat)) ?: return@forEach
            val r = c.sizeDeg * pxPerDeg * 0.6f
            if (pr.onScreen(p, r)) glow(p, r, c.color)
        }
        dust.forEach { d ->
            val p = pr.project(Astronomy.toHorizon(d.dir, lst, lat)) ?: return@forEach
            if (pr.onScreen(p, 4f)) drawCircle(d.color, d.radius * dp * 0.75f, p, d.alpha)
        }

        // 2) Takımyıldızlar: ekranın ortasına en yakın olan parlayarak öne çıkar
        val starPos = HashMap<String, Offset>()
        Catalog.stars.forEach { s -> pr.project(Astronomy.toHorizon(s.fixedDirection!!, lst, lat))?.let { starPos[s.id] = it } }
        if (vm.showLines) {
            val mid = Offset(size.width / 2, size.height / 2)
            val centers = Catalog.constellations.mapNotNull { c ->
                val pts = c.lines.flatten().distinct().map { starPos[it] ?: return@mapNotNull null }
                Triple(c, Offset(pts.map { it.x }.average().toFloat(), pts.map { it.y }.average().toFloat()), pts.maxOf { it.y })
            }
            val focus = centers.minByOrNull { (it.second - mid).getDistance() }?.takeIf { (it.second - mid).getDistance() < size.width * .45f }?.first
            centers.forEach { (c, center, bottom) ->
                val hot = c == focus
                c.lines.forEach { line ->
                    line.zipWithNext { a, b ->
                        val p = starPos.getValue(a); val q = starPos.getValue(b)
                        val len = (q - p).getDistance()
                        if (len > 1f && len < size.height * 2 && (pr.onScreen(p, 200f) || pr.onScreen(q, 200f))) {
                            val gap = (q - p) * (min(7 * dp, len * .2f) / len)   // çizgi yıldıza değmesin
                            if (hot) drawLine(Color(0xFF7C8CFF), p + gap, q - gap, 5 * dp, StrokeCap.Round, alpha = .16f)
                            drawLine(if (hot) Color(0xFFB9C4FF) else Color(0xFF6A78C8), p + gap, q - gap, (if (hot) 1.5f else 1f) * dp, StrokeCap.Round, alpha = if (hot) .9f else .42f)
                        }
                    }
                }
                // Ad, şeklin en alttaki yıldızının altına yazılır ki çizgilere binmesin.
                val at = Offset(center.x, bottom + 34 * dp)
                if (pr.onScreen(at, 0f)) label(c.name, at, if (hot) 17f else 12.5f, if (hot) Gold else Color(0x998F9BDD), serif)
            }
        }

        // 3) Yıldızlar: parlaklık boyutu, tayf sınıfı rengi belirler; hafifçe göz kırparlar
        Catalog.stars.forEachIndexed { i, s ->
            val p = starPos[s.id] ?: return@forEachIndexed
            if (!pr.onScreen(p)) return@forEachIndexed
            val twinkle = 1f + 0.13f * sin(seconds * (2.2 + i % 5 * .6) + i * 1.7).toFloat()
            val r = (4.6f - s.magnitude.toFloat() * 0.78f).coerceIn(1f, 6f) * dp * (0.75f + zoom * .25f)
            val color = Color(s.color)
            glow(p, r * 3.4f * twinkle, color.copy(alpha = .75f))
            drawCircle(Color.White, r * .42f, p)
            if (s.magnitude < 0.6) {
                val ray = r * 4.2f * twinkle
                drawLine(color, p - Offset(ray, 0f), p + Offset(ray, 0f), .8f * dp, alpha = .35f)
                drawLine(color, p - Offset(0f, ray), p + Offset(0f, ray), .8f * dp, alpha = .35f)
            }
            if (s.magnitude < 1.7 || vm.fov < 38) label(s.name, p + Offset(0f, r * 2 + 13 * dp), 11.5f, Color(0xDDE8ECFF))
        }
        Catalog.andromeda.let { g ->
            pr.project(vm.horizonOf(g))?.takeIf { pr.onScreen(it) }?.let { p ->
                glow(p, 15 * dp * zoom, Color(g.color).copy(alpha = .6f))
                if (vm.fov < 60) label("Andromeda Galaksisi", p + Offset(0f, 22 * dp), 11.5f, Color(g.color))
            }
        }

        // 4) Güneş Sistemi
        Catalog.solarSystem.forEach { o ->
            val p = pr.project(vm.horizonOf(o))?.takeIf { pr.onScreen(it, 200f) } ?: return@forEach
            when (o.type) {
                SkyType.GUNES -> { glow(p, 90 * dp, Color(0xFFFFB347)); drawCircle(Color(0xFFFFF4D6), 15 * dp, p) }
                SkyType.AY -> {
                    glow(p, 60 * dp, Color(0xFFBFCBFF).copy(alpha = .55f))
                    val sun = pr.project(vm.horizonOf(Catalog.sun))
                    val angle = sun?.let { atan2(it.y - p.y, it.x - p.x) } ?: 0f
                    moon(p, 13 * dp, Astronomy.moonPhase(vm.jd).illumination.toFloat(), angle)
                }
                else -> {
                    val r = (5.6f - o.magnitude.toFloat() * .55f).coerceIn(2f, 7.5f) * dp
                    glow(p, r * 4, Color(o.color).copy(alpha = .8f))
                    drawCircle(Color(o.color), r * .75f, p)
                    if (o.planet == Planet.SATURN) drawOval(Color(o.color), p - Offset(r * 1.7f, r * .45f), Size(r * 3.4f, r * .9f), style = Stroke(1.3f * dp))
                }
            }
            label(o.name, p + Offset(0f, (if (o.type == SkyType.GEZEGEN) 25 else 33) * dp), 13f, Gold)
        }

        meteor(seconds, dp)
        horizon(pr, dp)

        // 5) Aranan cisim: halka ya da ekran dışındaysa yön oku
        vm.target?.let { t ->
            val v = vm.horizonOf(t)
            val p = pr.project(v)
            val mid = Offset(size.width / 2, size.height / 2)
            if (p != null && pr.onScreen(p, 0f)) {
                val pulse = (seconds % 1.6 / 1.6).toFloat()
                drawCircle(Gold, 20 * dp, p, style = Stroke(1.6f * dp))
                drawCircle(Gold, (20 + 22 * pulse) * dp, p, alpha = 1 - pulse, style = Stroke(1.2f * dp))
            } else {
                val cam = vm.camera
                val a = atan2(-v.dot(cam.up), v.dot(cam.right)).toFloat()
                val dir = Offset(cos(a), sin(a)); val side = Offset(-dir.y, dir.x)
                val tip = mid + dir * (size.width * .38f)
                drawPath(Path().apply {
                    val b = tip - dir * (22 * dp)
                    moveTo(tip.x, tip.y); lineTo((b + side * (12 * dp)).x, (b + side * (12 * dp)).y)
                    lineTo((b - side * (12 * dp)).x, (b - side * (12 * dp)).y); close()
                }, Gold)
                label("${t.name}: ${num(v.angleTo(cam.forward))}°", tip - dir * (44 * dp), 13f, Gold)
            }
        }
    }

    /** Ay'ı gerçek evresiyle çizer; aydınlık yüz Güneş'e bakar. */
    fun DrawScope.moon(c: Offset, r: Float, illumination: Float, sunAngle: Float) {
        drawCircle(Color(0xFF1B2140), r, c)
        val path = Path()
        val steps = 32
        fun add(fx: Float, fy: Float, first: Boolean) {
            val x = c.x + fx * cos(sunAngle) - fy * sin(sunAngle)
            val y = c.y + fx * sin(sunAngle) + fy * cos(sunAngle)
            if (first) path.moveTo(x, y) else path.lineTo(x, y)
        }
        for (i in 0..steps) { val t = PI.toFloat() * (i / steps.toFloat() - .5f); add(r * cos(t), r * sin(t), i == 0) }
        val k = 1 - 2 * illumination   // gölge sınırının elips yarıçapı
        for (i in steps downTo 0) { val t = PI.toFloat() * (i / steps.toFloat() - .5f); add(r * cos(t) * k, r * sin(t), false) }
        path.close()
        drawPath(path, Color(0xFFF6F3E7))
    }

    /** Ara sıra geçen kayan yıldız. Yalnızca süslemedir. */
    private fun DrawScope.meteor(t: Double, dp: Float) {
        val period = 11.0
        val phase = (t % period) / 0.9
        if (phase > 1) return
        val r = Random((t / period).toInt())
        val start = Offset(size.width * r.nextFloat(), size.height * (.12f + .3f * r.nextFloat()))
        val dir = Offset(if (r.nextBoolean()) .8f else -.8f, .5f)
        val head = start + dir * (phase.toFloat() * 260 * dp)
        val tail = head - dir * (90 * dp)
        drawLine(Brush.linearGradient(listOf(Color.Transparent, Color.White), tail, head), tail, head, 2 * dp, StrokeCap.Round, alpha = sin(phase * PI).toFloat())
    }

    private fun hill(az: Double) = 2.2 + 1.3 * sinD(az * 3 + 20) + .8 * sinD(az * 7) + .35 * sinD(az * 19)
    private fun dir(az: Double, alt: Double) = Vec3(cosD(alt) * sinD(az), cosD(alt) * cosD(az), sinD(alt))

    private fun DrawScope.horizon(pr: Projection, dp: Float) {
        for (az in 0 until 360 step 12) pr.project(dir(az.toDouble(), 1.0))?.takeIf { pr.onScreen(it, 400f) }?.let {
            glow(it, 130 * dp, Color(0xFF2F7F9E).copy(alpha = .10f))
        }
        val ground = Path()
        for (az in 0 until 360 step 3) {
            val a = az.toDouble(); val b = a + 3
            val rows = listOf(hill(a) to hill(b), -25.0 to -25.0, -55.0 to -55.0, -90.0 to -90.0)
            rows.zipWithNext { top, bottom ->
                val q = listOf(dir(a, top.first), dir(b, top.second), dir(b, bottom.second), dir(a, bottom.first)).map { pr.project(it) }
                if (q.all { it != null }) {
                    ground.moveTo(q[0]!!.x, q[0]!!.y); q.drop(1).forEach { ground.lineTo(it!!.x, it.y) }; ground.close()
                }
            }
        }
        drawPath(ground, Color(0xF2040610))
        listOf("K", "KD", "D", "GD", "G", "GB", "B", "KB").forEachIndexed { i, s ->
            pr.project(dir(i * 45.0, -2.5))?.takeIf { pr.onScreen(it) }?.let { label(s, it, if (s.length == 1) 18f else 13f, if (s == "K") Color(0xFFFF8A7A) else Color(0xFFB4BEEA)) }
        }
    }

    /** Dokunulan noktaya en yakın cismi bulur. Parlak cisimlere küçük bir öncelik verilir. */
    fun hit(vm: SkyViewModel, at: Offset, size: Size, density: Float): SkyObject? {
        val pr = Projection(vm.camera, vm.fov, size)
        return Catalog.all.mapNotNull { o ->
            val p = pr.project(vm.horizonOf(o)) ?: return@mapNotNull null
            val d = (p - at).getDistance() / density
            if (d < 30) o to d + o.magnitude.coerceIn(-4.0, 6.0) * 1.5 else null
        }.minByOrNull { it.second }?.first
    }
}
