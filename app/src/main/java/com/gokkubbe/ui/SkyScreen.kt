package com.gokkubbe.ui

import android.content.Context
import android.hardware.*
import android.widget.Toast
import androidx.compose.foundation.*
import androidx.compose.foundation.gestures.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.gokkubbe.SkyViewModel
import com.gokkubbe.astro.cosD
import com.gokkubbe.data.Catalog

@Composable
fun SkyScreen(vm: SkyViewModel) {
    val renderer = remember { SkyRenderer() }
    var seconds by remember { mutableDoubleStateOf(0.0) }

    // Oyun döngüsü: her ekran karesinde zamanı ilerletir, Canvas kendiliğinden yeniden çizilir.
    LaunchedEffect(Unit) {
        var last = 0L
        while (true) withFrameNanos { now ->
            val dt = if (last == 0L) 0.0 else ((now - last) / 1e9).coerceAtMost(0.1)
            last = now
            seconds += dt
            vm.tick(dt)
        }
    }
    if (vm.sensorMode) RotationSensor(vm)

    Box(Modifier.fillMaxSize()) {
        Canvas(
            Modifier.fillMaxSize()
                .semantics { contentDescription = "Gökyüzü haritası" }
                .pointerInput(Unit) {
                    detectTransformGestures { _, pan, zoom, _ ->
                        if (zoom != 1f) vm.zoom(zoom.toDouble())
                        if (!vm.sensorMode) {
                            val degPerPx = vm.fov / size.width
                            vm.pan(-pan.x * degPerPx / cosD(vm.alt).coerceAtLeast(.25), pan.y * degPerPx)
                        }
                    }
                }
                .pointerInput(Unit) {
                    detectTapGestures { at ->
                        vm.selected = renderer.hit(vm, at, Size(size.width.toFloat(), size.height.toFloat()), density)
                    }
                },
        ) { with(renderer) { render(vm, seconds) } }

        TopControls(vm, Modifier.align(Alignment.TopCenter).statusBarsPadding())
        TimeControls(vm, Modifier.align(Alignment.BottomCenter))
    }
}

@Composable
private fun TopControls(vm: SkyViewModel, modifier: Modifier) {
    var cityMenu by remember { mutableStateOf(false) }
    val context = LocalContext.current
    Column(modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("Gökkubbe", style = HeadStyle.copy(fontSize = 26.sp))
                Box {
                    Row(Modifier.clickable { cityMenu = true }.padding(vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Place, "Şehir seç", Modifier.size(16.dp), tint = Gold)
                        Text(" ${vm.city.name}", color = Ice, fontSize = 14.sp)
                        Icon(Icons.Default.ArrowDropDown, null, tint = Muted)
                    }
                    DropdownMenu(cityMenu, { cityMenu = false }) {
                        Catalog.cities.forEach { c -> DropdownMenuItem({ Text(c.name) }, { vm.selectCity(c); cityMenu = false }) }
                    }
                }
            }
        }
        Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Toggle("Telefonu tut", vm.sensorMode) {
                val sm = context.getSystemService(Context.SENSOR_SERVICE) as SensorManager
                if (sm.getDefaultSensor(Sensor.TYPE_ROTATION_VECTOR) != null) vm.toggleSensor()
                else Toast.makeText(context, "Bu cihazda yön sensörü yok. Gökyüzünü parmağınla kaydır.", Toast.LENGTH_LONG).show()
            }
            Toggle("Çizgiler", vm.showLines) { vm.showLines = !vm.showLines }
            Toggle("Kırmızı ışık", vm.nightVision) { vm.nightVision = !vm.nightVision }
        }
        vm.target?.let { t ->
            Row(Modifier.padding(top = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                Text("Aranan: ${t.name}", color = Gold, fontSize = 14.sp)
                IconButton({ vm.clearTarget() }) { Icon(Icons.Default.Close, "Aramayı bitir", tint = Gold) }
            }
        }
    }
}

@Composable
private fun Toggle(label: String, on: Boolean, onClick: () -> Unit) = Surface(
    onClick, shape = RoundedCornerShape(50), color = if (on) Gold else Panel.copy(alpha = .8f),
    border = BorderStroke(1.dp, if (on) Gold else PanelLine),
) { Text(label, Modifier.padding(horizontal = 14.dp, vertical = 9.dp), color = if (on) Night else Ice, fontSize = 13.sp, fontWeight = FontWeight.Medium) }

@Composable
private fun TimeControls(vm: SkyViewModel, modifier: Modifier) {
    Surface(modifier.fillMaxWidth().padding(12.dp), RoundedCornerShape(24.dp), Panel.copy(alpha = .88f), border = BorderStroke(1.dp, PanelLine)) {
        Column(Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(formatTime(vm.timeMs, "HH:mm"), color = Ice, fontSize = 24.sp, fontWeight = FontWeight.Light)
                    Text(formatTime(vm.timeMs, "d MMMM yyyy"), color = Muted, fontSize = 13.sp)
                }
                if (vm.live) Text(if (vm.isDaylight()) "Canlı (şu an gündüz)" else "Canlı", color = Gold, fontSize = 13.sp)
                else TextButton({ vm.backToNow() }) { Text("Şimdiye dön") }
            }
            Row(Modifier.padding(top = 8.dp).horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Toggle(if (vm.speed == 1) "Zamanı akıt" else "Durdur", vm.speed != 1) { vm.changeSpeed(if (vm.speed == 1) 900 else 1) }
                Toggle("-1 gün", false) { vm.shiftTime(-24.0) }
                Toggle("-1 saat", false) { vm.shiftTime(-1.0) }
                Toggle("+1 saat", false) { vm.shiftTime(1.0) }
                Toggle("+1 gün", false) { vm.shiftTime(24.0) }
                Toggle("+1 ay", false) { vm.shiftTime(24.0 * 30) }
            }
        }
    }
}

/** Ekran açıkken yön sensörünü dinler, ekran kapanınca pili korumak için bırakır. */
@Composable
private fun RotationSensor(vm: SkyViewModel) {
    val context = LocalContext.current
    DisposableEffect(Unit) {
        val sm = context.getSystemService(Context.SENSOR_SERVICE) as SensorManager
        val listener = object : SensorEventListener {
            private val matrix = FloatArray(9)
            override fun onSensorChanged(e: SensorEvent) {
                SensorManager.getRotationMatrixFromVector(matrix, e.values)
                vm.onRotationMatrix(matrix)
            }
            override fun onAccuracyChanged(s: Sensor?, a: Int) = Unit
        }
        sm.registerListener(listener, sm.getDefaultSensor(Sensor.TYPE_ROTATION_VECTOR), SensorManager.SENSOR_DELAY_GAME)
        onDispose { sm.unregisterListener(listener) }
    }
}
