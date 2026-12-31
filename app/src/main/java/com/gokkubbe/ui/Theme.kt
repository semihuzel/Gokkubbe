package com.gokkubbe.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

val Night = Color(0xFF050714)
val Panel = Color(0xFF0C1024)
val PanelLine = Color(0xFF232A4D)
val Gold = Color(0xFFFFD479)
val Ice = Color(0xFFE8ECFF)
val Muted = Color(0xFF98A1C7)

val TitleStyle = TextStyle(fontFamily = FontFamily.Serif, fontWeight = FontWeight.Medium, fontSize = 32.sp, lineHeight = 38.sp, color = Ice)
val HeadStyle = TextStyle(fontFamily = FontFamily.Serif, fontWeight = FontWeight.Medium, fontSize = 20.sp, color = Ice)

private val turkish = Locale.forLanguageTag("tr")
private val istanbul = ZoneId.of("Europe/Istanbul")
fun formatTime(ms: Long, pattern: String): String =
    DateTimeFormatter.ofPattern(pattern, turkish).withZone(istanbul).format(Instant.ofEpochMilli(ms))
fun num(v: Double, digits: Int = 0): String = String.format(turkish, "%,.${digits}f", v)

/** Gözün karanlığa uyumunu bozmayan kırmızı gece modu: altındaki her şey kırmızıyla çarpılır. */
fun Modifier.redLight(on: Boolean): Modifier = if (!on) this else this
    .graphicsLayer(compositingStrategy = CompositingStrategy.Offscreen)
    .drawWithContent { drawContent(); drawRect(Color(0xFFFF2A1A), blendMode = BlendMode.Modulate) }   // Modulate: saydam yerler saydam kalır

@Composable
fun GokkubbeTheme(content: @Composable () -> Unit) = MaterialTheme(
    colorScheme = darkColorScheme(
        primary = Gold, onPrimary = Night, background = Night, onBackground = Ice, surface = Panel, onSurface = Ice,
        surfaceVariant = PanelLine, onSurfaceVariant = Muted, outline = PanelLine, surfaceContainerLow = Panel,
        surfaceContainer = Panel, surfaceContainerHigh = Panel,
    ),
    content = content,
)

@Composable
fun Card(modifier: Modifier = Modifier, onClick: (() -> Unit)? = null, content: @Composable ColumnScope.() -> Unit) {
    val shape = RoundedCornerShape(20.dp)
    val border = BorderStroke(1.dp, PanelLine)
    val body = @Composable { Column(Modifier.padding(16.dp), content = content) }
    if (onClick != null) Surface(onClick, modifier.fillMaxWidth(), shape = shape, color = Panel, border = border, content = body)
    else Surface(modifier.fillMaxWidth(), shape, Panel, border = border, content = body)
}
