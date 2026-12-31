package com.gokkubbe.ui

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.gokkubbe.SkyViewModel
import com.gokkubbe.astro.Astronomy
import com.gokkubbe.data.*
import java.util.Locale
import kotlin.math.*

private val directions = listOf("kuzey", "kuzeydoğu", "doğu", "güneydoğu", "güney", "güneybatı", "batı", "kuzeybatı")
private fun directionName(az: Double) = directions[((az + 22.5) / 45).toInt() % 8]

/** Cismin kendi rengiyle parlayan küçük küre. */
@Composable
private fun Orb(o: SkyObject, size: Dp) = Canvas(Modifier.size(size)) {
    val c = Color(o.color)
    drawCircle(halo(c, this.size.minDimension / 2))
}

private const val SOFT = 2.6f

/** Kenarında halka izi bırakmayan, üstel olarak sönen ışık halesi. */
private fun halo(c: Color, radius: Float) = Brush.radialGradient(
    *Array(17) { i ->
        val t = i / 16f
        val fade = (exp(-SOFT * t) - exp(-SOFT)) / (1 - exp(-SOFT))
        t to lerp(c, Color.White, (1 - t * 2.4f).coerceIn(0f, 1f)).copy(alpha = fade)
    }, radius = radius,
)

/** Yaşıt yıldız için nefes alan, ışınları ağır ağır dönen büyük yıldız. */
@Composable
private fun LivingStar(o: SkyObject, size: Dp) {
    val anim = rememberInfiniteTransition(label = "yıldız")
    val turn by anim.animateFloat(0f, 360f, infiniteRepeatable(tween(90_000, easing = LinearEasing)), label = "dönüş")
    val pulse by anim.animateFloat(.92f, 1f, infiniteRepeatable(tween(2600), RepeatMode.Reverse), label = "nabız")
    val c = Color(o.color)
    Canvas(Modifier.size(size)) {
        val r = this.size.minDimension / 2
        repeat(48) { i ->
            val a = Math.toRadians(turn + i * 7.5)
            val len = r * (.62f + .34f * abs(sin(i * 2.4f + turn / 9f))) * pulse
            val end = center + Offset(cos(a).toFloat(), sin(a).toFloat()) * len
            drawLine(Brush.linearGradient(listOf(c.copy(alpha = .55f), Color.Transparent), center, end), center, end, 1.6.dp.toPx(), StrokeCap.Round)
        }
        drawCircle(halo(c, r * pulse))
        drawCircle(Brush.radialGradient(listOf(Color.White, lerp(Color.White, c, .35f), c), radius = r * .27f), r * .27f)
    }
}

@Composable
private fun ObjectRow(vm: SkyViewModel, o: SkyObject) {
    val h = vm.horizonOf(o)
    val alt = Astronomy.altitude(h)
    Card(onClick = { vm.selected = o }) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Orb(o, 40.dp)
            Column(Modifier.weight(1f).padding(start = 14.dp)) {
                Text(o.name, color = Ice, fontSize = 16.sp, fontWeight = FontWeight.Medium)
                Text(Catalog.constellation(o.constellation)?.name ?: o.type.label, color = Muted, fontSize = 13.sp)
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(if (alt > 0) "${num(alt)}° yüksekte" else "Ufkun altında", color = if (alt > 0) Gold else Muted, fontSize = 13.sp)
                if (alt > 0) Text(directionName(Astronomy.azimuth(h)), color = Muted, fontSize = 13.sp)
            }
        }
    }
}

@Composable
fun TonightScreen(vm: SkyViewModel, show: (SkyObject) -> Unit) {
    var query by rememberSaveable { mutableStateOf("") }
    val tr = Locale.forLanguageTag("tr")
    val phase = Astronomy.moonPhase(vm.jd)
    val renderer = remember { SkyRenderer() }
    val q = query.trim().lowercase(tr)
    val found = if (q.isEmpty()) emptyList() else Catalog.all.filter {
        it.name.lowercase(tr).contains(q) || Catalog.constellation(it.constellation)?.name?.lowercase(tr)?.contains(q) == true
    }
    val planets = Catalog.planets.sortedByDescending { vm.horizonOf(it).z }
    val bright = Catalog.stars.filter { vm.horizonOf(it).z > 0.1 }.sortedBy { it.magnitude }.take(8)
    val cons = Catalog.constellations.map { c -> c to c.lines.flatten().distinct().map { vm.horizonOf(Catalog.star(it)).z }.average() }
        .filter { it.second > 0.3 }.sortedByDescending { it.second }.take(6)

    LazyColumn(Modifier.fillMaxSize().statusBarsPadding(), contentPadding = PaddingValues(20.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        item {
            Text("Bu gece ${vm.city.name} göğünde", style = TitleStyle)
            Text(formatTime(vm.timeMs, "d MMMM yyyy, HH:mm"), color = Muted, modifier = Modifier.padding(top = 4.dp, bottom = 8.dp))
            OutlinedTextField(
                query, { query = it }, Modifier.fillMaxWidth(), singleLine = true, shape = RoundedCornerShape(16.dp),
                placeholder = { Text("Yıldız, gezegen veya takımyıldız ara") }, leadingIcon = { Icon(Icons.Default.Search, null) },
                trailingIcon = { if (query.isNotEmpty()) IconButton({ query = "" }) { Icon(Icons.Default.Clear, "Temizle") } },
            )
        }
        if (q.isNotEmpty()) {
            if (found.isEmpty()) item { Text("\"$query\" bulunamadı. Vega, Jüpiter ya da Avcı yazmayı dene.", color = Muted) }
            items(found, key = { it.id }) { ObjectRow(vm, it) }
            return@LazyColumn
        }
        item {
            Card(onClick = { vm.selected = Catalog.moon }) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Canvas(Modifier.size(84.dp)) {
                        with(renderer) { moon(center, size.minDimension / 2.3f, phase.illumination.toFloat(), if (phase.waxing) 0f else PI.toFloat()) }
                    }
                    Column(Modifier.padding(start = 18.dp)) {
                        Text(phase.name, style = HeadStyle)
                        Text("Yüzeyinin %${num(phase.illumination * 100)} kadarı aydınlık", color = Muted, fontSize = 14.sp)
                        Text(if (phase.illumination < .35) "Sönük yıldızlar için iyi bir gece" else "Ay ışığı sönük yıldızları bastırabilir", color = Gold, fontSize = 14.sp)
                    }
                }
            }
        }
        item { Text("Gezegenler", style = HeadStyle, modifier = Modifier.padding(top = 12.dp)) }
        items(planets, key = { it.id }) { ObjectRow(vm, it) }
        item { Text("Tepedeki takımyıldızlar", style = HeadStyle, modifier = Modifier.padding(top = 12.dp)) }
        items(cons, key = { it.first.code }) { (c, _) ->
            Card(onClick = { show(c.lines.flatten().map(Catalog::star).minBy { it.magnitude }) }) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    ConstellationArt(c, 74.dp)
                    Column(Modifier.padding(start = 16.dp)) {
                        Text(c.name, style = HeadStyle.copy(fontSize = 17.sp))
                        Text(c.story, color = Muted, fontSize = 13.sp, lineHeight = 18.sp)
                    }
                }
            }
        }
        item { Text("En parlak yıldızlar", style = HeadStyle, modifier = Modifier.padding(top = 12.dp)) }
        items(bright, key = { it.id }) { ObjectRow(vm, it) }
    }
}

/** Takımyıldızın küçük resmi, gerçek yıldız konumlarından çizilir. */
@Composable
private fun ConstellationArt(c: Constellation, size: Dp) = Canvas(Modifier.size(size)) {
    val stars = c.lines.flatten().distinct().map(Catalog::star)
    val mid = stars.map { it.fixedDirection!! }.reduce { a, b -> a + b }.normalized()
    val east = com.gokkubbe.astro.Vec3(-mid.y, mid.x, 0.0).normalized()
    val north = mid.cross(east)
    val flat = stars.associate { it.id to Offset(-it.fixedDirection!!.dot(east).toFloat(), -it.fixedDirection.dot(north).toFloat()) }
    val minX = flat.values.minOf { it.x }; val maxX = flat.values.maxOf { it.x }
    val minY = flat.values.minOf { it.y }; val maxY = flat.values.maxOf { it.y }
    val k = this.size.minDimension * .82f / maxOf(maxX - minX, maxY - minY)
    fun at(id: String) = center + (flat.getValue(id) - Offset((minX + maxX) / 2, (minY + maxY) / 2)) * k
    c.lines.forEach { l -> l.zipWithNext { a, b -> drawLine(Color(0xFF7C8CFF), at(a), at(b), 1.2.dp.toPx(), alpha = .7f) } }
    stars.forEach { drawCircle(Color(it.color), (3.6f - it.magnitude.toFloat() * .5f).coerceIn(1.4f, 4f).dp.toPx(), at(it.id)) }
}

@Composable
fun BirthStarScreen(vm: SkyViewModel, show: (SkyObject) -> Unit) {
    var age by rememberSaveable { mutableFloatStateOf(20f) }
    val star = Catalog.birthStar(age.toInt())
    val year = formatTime(vm.timeMs, "yyyy").toInt()
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).statusBarsPadding().padding(20.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Text("Işığı seninle yaşıt yıldız", style = TitleStyle, modifier = Modifier.fillMaxWidth())
        Text(
            "Yıldızlara bakmak geçmişe bakmaktır. Yaşını seç, sen doğduğun sıralarda yola çıkıp gözüne ancak şimdi ulaşan ışığı bul.",
            color = Muted, lineHeight = 21.sp, modifier = Modifier.padding(top = 8.dp),
        )
        LivingStar(star, 260.dp)
        Text(star.name, style = TitleStyle)
        Text("${num(star.distanceLy!!, 1)} ışık yılı uzakta", color = Gold, modifier = Modifier.padding(top = 4.dp, bottom = 20.dp))
        Text("${age.toInt()} yaşındayım", color = Ice, fontSize = 18.sp)
        Slider(age, { age = it }, valueRange = 9f..90f, modifier = Modifier.fillMaxWidth(), colors = SliderDefaults.colors(inactiveTrackColor = PanelLine))
        val left = year - star.distanceLy.toInt()
        Card(Modifier.padding(vertical = 12.dp)) {
            Text("Bugün gördüğün ışık yaklaşık $left yılında yola çıktı.", color = Ice, lineHeight = 22.sp)
            Catalog.eventNear(left)?.let { (y, e) -> Text("O dönemde $e ($y).", color = Muted, modifier = Modifier.padding(top = 6.dp)) }
        }
        Button({ show(star) }, Modifier.fillMaxWidth().height(52.dp)) { Text("Yıldızımı gökyüzünde göster") }
        TextButton({ vm.selected = star }) { Text("Ayrıntılarını gör") }
    }
}

@Composable
fun NotebookScreen(vm: SkyViewModel, show: (SkyObject) -> Unit) {
    val saved = vm.notes.keys.mapNotNull(Catalog::find).sortedBy { it.name }
    LazyColumn(Modifier.fillMaxSize().statusBarsPadding().imePadding(), contentPadding = PaddingValues(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item {
            Text("Gözlem defterim", style = TitleStyle)
            Text(
                if (saved.isEmpty()) "Defterin boş. Gökyüzünde bir cisme dokun ve \"Deftere ekle\"yi seç." else "${saved.size} cisim kaydettin",
                color = Muted, modifier = Modifier.padding(top = 4.dp), lineHeight = 21.sp,
            )
        }
        if (saved.isEmpty()) {
            item { Text("Bu akşam bunlarla başla", style = HeadStyle, modifier = Modifier.padding(top = 12.dp)) }
            val ideas = (Catalog.planets.filter { it.magnitude < 2 } + Catalog.moon + Catalog.andromeda + Catalog.stars.filter { it.magnitude < 1 && it.story != null })
                .filter { vm.horizonOf(it).z > .25 }.take(5)
            items(ideas, key = { "oneri-${it.id}" }) { ObjectRow(vm, it) }
        }
        items(saved, key = { it.id }) { o ->
            Card {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Orb(o, 36.dp)
                    Text(o.name, style = HeadStyle, modifier = Modifier.weight(1f).padding(start = 12.dp))
                    IconButton({ show(o) }) { Icon(Icons.Default.Place, "${o.name} gökyüzünde göster", tint = Gold) }
                    IconButton({ vm.toggleSaved(o) }) { Icon(Icons.Default.Delete, "${o.name} defterden sil", tint = Muted) }
                }
                OutlinedTextField(
                    vm.notes[o.id].orEmpty(), { vm.setNote(o.id, it) }, Modifier.fillMaxWidth().padding(top = 8.dp),
                    placeholder = { Text("Ne gördün? Notunu yaz") }, shape = RoundedCornerShape(14.dp),
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetailSheet(vm: SkyViewModel, o: SkyObject, onShow: () -> Unit) {
    val h = vm.horizonOf(o)
    val alt = Astronomy.altitude(h)
    // Günlük eğri pahalı bir hesaptır, bu yüzden yalnızca cisim veya şehir değişince yenilenir.
    val opened = remember(o.id, vm.city) { vm.timeMs }
    val day = remember(o.id, vm.city) { vm.riseSet(o) }
    fun clock(offset: Double?) = offset?.let { formatTime(opened + (it * 3_600_000).toLong(), "HH:mm") }

    ModalBottomSheet(
        { vm.selected = null }, sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = if (vm.nightVision) Color(0xFF0C0304) else Panel,
        dragHandle = { BottomSheetDefaults.DragHandle(color = if (vm.nightVision) Color(0xFF98201A) else Muted) },
    ) {
        Column(Modifier.redLight(vm.nightVision).verticalScroll(rememberScrollState()).padding(horizontal = 24.dp).padding(bottom = 28.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Orb(o, 84.dp)
                Column(Modifier.padding(start = 16.dp)) {
                    Text(o.name, style = TitleStyle.copy(fontSize = 27.sp))
                    Text(listOfNotNull(o.type.label, Catalog.constellation(o.constellation)?.name).joinToString(", "), color = Gold)
                }
            }
            (o.story ?: Catalog.constellation(o.constellation)?.let { "${it.name} takımyıldızının bir üyesi. ${it.story}" })?.let {
                Text(it, color = Ice, lineHeight = 23.sp, modifier = Modifier.padding(top = 14.dp))
            }
            lightStory(vm, o)?.let {
                Text(it, color = Gold, lineHeight = 22.sp, modifier = Modifier.padding(top = 14.dp).fillMaxWidth().background(Night, RoundedCornerShape(14.dp)).padding(14.dp))
            }
            Row(Modifier.fillMaxWidth().padding(vertical = 18.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                Fact("Yükseklik", "${num(alt)}°")
                Fact("Yön", directionName(Astronomy.azimuth(h)))
                Fact("Doğuş", clock(day.rise) ?: "-")
                Fact("Batış", clock(day.set) ?: "-")
            }
            if (day.rise == null && day.set == null)
                Text(if (alt > 0) "Bu cisim ${vm.city.name} göğünde hiç batmaz." else "Bu cisim ${vm.city.name} göğünde hiç doğmaz.", color = Muted, modifier = Modifier.padding(bottom = 10.dp))
            Text("Önümüzdeki 24 saatte yüksekliği", color = Muted, fontSize = 13.sp)
            Canvas(Modifier.fillMaxWidth().height(110.dp).padding(vertical = 8.dp)) {
                fun at(s: com.gokkubbe.DaySample) = Offset((s.hourOffset / 24 * size.width).toFloat(), (size.height / 2 * (1 - s.altitude / 90)).toFloat())
                val curve = Path().apply { day.samples.forEachIndexed { i, s -> at(s).let { if (i == 0) moveTo(it.x, it.y) else lineTo(it.x, it.y) } } }
                drawLine(PanelLine, Offset(0f, size.height / 2), Offset(size.width, size.height / 2), 1.dp.toPx())
                val fill = Path().apply { addPath(curve); lineTo(size.width, size.height / 2); lineTo(0f, size.height / 2); close() }
                clipRect(bottom = size.height / 2) { drawPath(fill, Gold, alpha = .16f); drawPath(curve, Gold, style = Stroke(2.dp.toPx())) }
                clipRect(top = size.height / 2) { drawPath(curve, Muted, alpha = .5f, style = Stroke(1.5.dp.toPx())) }
                drawCircle(Ice, 4.dp.toPx(), at(day.samples.first()))
            }
            Row(Modifier.fillMaxWidth()) {
                listOf(0.0, 6.0, 12.0, 18.0).forEach { Text(clock(it)!!, Modifier.weight(1f), color = Muted, fontSize = 12.sp) }
            }
            Row(Modifier.padding(top = 20.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Button(onShow, Modifier.weight(1f).height(50.dp)) { Text("Gökte göster") }
                OutlinedButton({ vm.toggleSaved(o) }, Modifier.weight(1f).height(50.dp)) { Text(if (vm.isSaved(o)) "Defterden çıkar" else "Deftere ekle") }
            }
        }
    }
}

@Composable
private fun Fact(label: String, value: String) = Column {
    Text(label, color = Muted, fontSize = 12.sp)
    Text(value, color = Ice, fontSize = 17.sp, fontWeight = FontWeight.Medium)
}

/** Cismin ışığının yolculuğunu anlaşılır bir cümleye çevirir. */
private fun lightStory(vm: SkyViewModel, o: SkyObject): String? {
    if (o.type == SkyType.GALAKSI) return "Gördüğün ışık yaklaşık 2,5 milyon yıl önce yola çıktı. O sırada Dünya'da henüz modern insan yoktu."
    val ly = o.distanceLy
    if (ly == null) {
        val au = vm.position(o).distanceAu
        val sec = au * 499.0
        val travel = if (sec < 60) "${num(sec, 1)} saniye" else if (sec < 3600) "${num(sec / 60)} dakika" else "${num(sec / 3600, 1)} saat"
        val km = au * Astronomy.AU_KM
        return "Şu an ${if (km < 1e6) "${num(km / 1000)} bin" else "${num(km / 1e6)} milyon"} km uzakta. Işığı sana $travel içinde ulaşıyor."
    }
    val year = formatTime(vm.timeMs, "yyyy").toInt() - ly.toInt()
    val whenText = if (year > 0) "yaklaşık $year yılında" else "yaklaşık ${num(ly)} yıl önce"
    val event = Catalog.eventNear(year)?.let { (y, e) -> " O dönemde $e (${if (y < 0) "MÖ ${-y}" else "$y"})." }.orEmpty()
    return "${num(ly, if (ly < 100) 1 else 0)} ışık yılı uzakta. Gördüğün ışık $whenText yola çıktı.$event"
}
