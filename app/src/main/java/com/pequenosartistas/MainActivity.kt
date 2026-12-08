package com.pequenosartistas

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Brush
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Draw
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Redo
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Undo
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { PequenosArtistasApp() }
    }
}

private data class PaintLine(val points: List<Offset>, val color: Color, val width: Float)

@Composable
private fun PequenosArtistasApp() {
    var dark by remember { mutableStateOf(false) }
    var tab by remember { mutableStateOf("Inicio") }
    var selectedColor by remember { mutableStateOf(Color(0xFF5C7CFA)) }
    var brushWidth by remember { mutableFloatStateOf(12f) }
    var lines by remember { mutableStateOf(listOf<PaintLine>()) }
    var redoLines by remember { mutableStateOf(listOf<PaintLine>()) }
    var currentPoints by remember { mutableStateOf(listOf<Offset>()) }
    val palette = listOf(
        Color(0xFFFF6B6B), Color(0xFFFF922B), Color(0xFFFFD43B), Color(0xFF69DB7C),
        Color(0xFF38D9A9), Color(0xFF4DABF7), Color(0xFF5C7CFA), Color(0xFF9775FA),
        Color(0xFFF783AC), Color(0xFF795548), Color(0xFF343A40), Color.White,
        Color(0xFFFFB8B8), Color(0xFFFFD8A8), Color(0xFFFFEC99), Color(0xFFB2F2BB),
        Color(0xFFA5D8FF), Color(0xFFD0BFFF), Color(0xFFFFD6E7), Color(0xFF868E96)
    )
    val bg = if (dark) Color(0xFF000000) else Color(0xFFF7F8FC)
    val surface = if (dark) Color(0xFF111318) else Color.White
    val ink = if (dark) Color(0xFFF4F5F7) else Color(0xFF25283A)
    val muted = if (dark) Color(0xFF9AA3AE) else Color(0xFF777F91)
    val accent = Color(0xFF7658F5)

    MaterialTheme(colorScheme = if (dark) darkColorScheme(primary = Color(0xFFB6A5FF), background = bg, surface = surface)
        else lightColorScheme(primary = accent, background = bg, surface = surface)) {
        Scaffold(containerColor = bg, bottomBar = {
            NavigationBar(containerColor = surface, tonalElevation = 0.dp) {
                listOf("Inicio", "Dibujar", "Colorear", "Aprender", "Ajustes").forEach { item ->
                    NavigationBarItem(
                        selected = tab == item, onClick = { tab = item },
                        icon = { Icon(when(item) {
                            "Dibujar" -> Icons.Rounded.Draw
                            "Colorear" -> Icons.Rounded.Palette
                            "Aprender" -> Icons.Rounded.AutoAwesome
                            "Ajustes" -> Icons.Rounded.Settings
                            else -> Icons.Rounded.Brush
                        }, contentDescription = item) },
                        label = { Text(item, fontSize = 10.sp) }
                    )
                }
            }
        }) { padding ->
            Column(Modifier.fillMaxSize().padding(padding).padding(horizontal = 18.dp)) {
                Spacer(Modifier.height(14.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("PEQUEÑOS ARTISTAS", color = muted, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 2.sp)
                        Text(when(tab) {
                            "Dibujar" -> "¡A dibujar!"
                            "Colorear" -> "Elige y colorea"
                            "Aprender" -> "Aprender jugando"
                            "Ajustes" -> "Personaliza tu espacio"
                            else -> "¡Hola, artista! ✨"
                        }, color = ink, fontSize = 25.sp, fontWeight = FontWeight.ExtraBold)
                    }
                    Surface(shape = CircleShape, color = if (dark) Color(0xFF24202F) else Color(0xFFF0ECFF)) {
                        Text("🎨", Modifier.padding(12.dp), fontSize = 23.sp)
                    }
                }
                Spacer(Modifier.height(18.dp))
                when(tab) {
                    "Ajustes" -> {
                        Card(colors = CardDefaults.cardColors(containerColor = surface), shape = RoundedCornerShape(24.dp)) {
                            Column(Modifier.padding(18.dp)) {
                                Text("Apariencia", color = ink, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                                Text("Elige el estilo que más te guste.", color = muted, modifier = Modifier.padding(top = 8.dp))
                                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(top = 14.dp)) {
                                    Column(Modifier.weight(1f)) {
                                        Text(if (dark) "Modo oscuro AMOLED" else "Modo claro", color = ink, fontWeight = FontWeight.SemiBold)
                                        Text("Negro puro para pantallas AMOLED", color = muted, fontSize = 12.sp)
                                    }
                                    Switch(checked = dark, onCheckedChange = { dark = it })
                                }
                            }
                        }
                        Text("La experiencia creativa principal está diseñada para funcionar sin conexión.", color = muted, modifier = Modifier.padding(top = 14.dp))
                    }
                    "Aprender" -> {
                        listOf("🔤  Letras y primeras palabras", "🔢  Números y conteo", "🐾  Conoce los animales", "🔺  Formas y colores").forEach { label ->
                            Card(Modifier.fillMaxWidth().padding(bottom = 10.dp), shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(containerColor = surface)) {
                                Text(label, Modifier.padding(20.dp), color = ink, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                            }
                        }
                    }
                    "Inicio" -> {
                        Card(shape = RoundedCornerShape(28.dp), colors = CardDefaults.cardColors(containerColor = if (dark) Color(0xFF211B35) else Color(0xFFEDE8FF))) {
                            Column(Modifier.fillMaxWidth().padding(20.dp)) {
                                Text("Tu imaginación no tiene límites", color = if (dark) Color.White else Color(0xFF34265F), fontSize = 20.sp, fontWeight = FontWeight.ExtraBold)
                                Text("Dibuja, colorea y descubre algo nuevo cada día.", color = if (dark) Color(0xFFD2C8F5) else Color(0xFF65558F), modifier = Modifier.padding(top = 6.dp))
                                Text("🌈  ✏️  🦕  🚀  🌼", fontSize = 28.sp, modifier = Modifier.padding(top = 16.dp))
                            }
                        }
                        Spacer(Modifier.height(16.dp))
                        Text("CREA A TU MANERA", color = muted, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.5.sp)
                        Spacer(Modifier.height(10.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            HomeTile("✏️", "Dibujo libre", "Lienzo para crear", surface, ink, Modifier.weight(1f)) { tab = "Dibujar" }
                            HomeTile("🖍️", "Colorear", "Plantillas infantiles", surface, ink, Modifier.weight(1f)) { tab = "Colorear" }
                        }
                        Spacer(Modifier.height(10.dp))
                        HomeTile("⭐", "Aprender jugando", "Letras, números, animales y formas", surface, ink, Modifier.fillMaxWidth()) { tab = "Aprender" }
                    }
                    else -> {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(if (tab == "Colorear") "Plantilla de práctica" else "Mi lienzo", color = ink, fontWeight = FontWeight.Bold, fontSize = 16.sp, modifier = Modifier.weight(1f))
                            IconButton(onClick = { if (lines.isNotEmpty()) { redoLines = redoLines + lines.last(); lines = lines.dropLast(1) } }) { Icon(Icons.Rounded.Undo, null, tint = ink) }
                            IconButton(onClick = { if (redoLines.isNotEmpty()) { lines = lines + redoLines.last(); redoLines = redoLines.dropLast(1) } }) { Icon(Icons.Rounded.Redo, null, tint = ink) }
                            IconButton(onClick = { lines = emptyList(); redoLines = emptyList(); currentPoints = emptyList() }) { Icon(Icons.Rounded.Delete, null, tint = ink) }
                        }
                        Canvas(
                            Modifier.fillMaxWidth().weight(1f).padding(bottom = 8.dp)
                                .background(Color.White, RoundedCornerShape(22.dp))
                                .border(1.dp, if (dark) Color(0xFF30343A) else Color(0xFFE6E8EF), RoundedCornerShape(22.dp))
                                .pointerInput(selectedColor, brushWidth) {
                                    detectDragGestures(
                                        onDragStart = { point -> currentPoints = listOf(point) },
                                        onDrag = { change, _ -> currentPoints = currentPoints + change.position },
                                        onDragEnd = {
                                            if (currentPoints.isNotEmpty()) {
                                                lines = lines + PaintLine(currentPoints, selectedColor, brushWidth)
                                                redoLines = emptyList()
                                                currentPoints = emptyList()
                                            }
                                        }
                                    )
                                }
                        ) {
                            (lines + if (currentPoints.isNotEmpty()) listOf(PaintLine(currentPoints, selectedColor, brushWidth)) else emptyList()).forEach { line ->
                                if (line.points.size == 1) drawCircle(line.color, line.width / 2, line.points.first())
                                else {
                                    val path = Path().apply {
                                        moveTo(line.points.first().x, line.points.first().y)
                                        line.points.drop(1).forEach { lineTo(it.x, it.y) }
                                    }
                                    drawPath(path, line.color, style = Stroke(width = line.width, cap = StrokeCap.Round))
                                }
                            }
                        }
                        Text("COLORES", color = muted, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.5.sp)
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(9.dp), contentPadding = PaddingValues(vertical = 10.dp)) {
                            items(palette) { color ->
                                Box(Modifier.size(34.dp).background(color, CircleShape)
                                    .border(if (selectedColor == color) 3.dp else 1.dp, if (selectedColor == color) accent else Color.LightGray, CircleShape)
                                    .clickable { selectedColor = color })
                            }
                        }
                        Slider(value = brushWidth, onValueChange = { brushWidth = it }, valueRange = 4f..32f)
                        Text("Desliza el dedo sobre el lienzo para dibujar.", color = muted, fontSize = 11.sp, modifier = Modifier.padding(bottom = 8.dp))
                    }
                }
            }
        }
    }
}

@Composable
private fun HomeTile(emoji: String, title: String, subtitle: String, surface: Color, ink: Color, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Card(onClick = onClick, modifier = modifier, shape = RoundedCornerShape(22.dp), colors = CardDefaults.cardColors(containerColor = surface)) {
        Column(Modifier.padding(16.dp)) {
            Text(emoji, fontSize = 25.sp)
            Spacer(Modifier.height(8.dp))
            Text(title, color = ink, fontWeight = FontWeight.Bold)
            Text(subtitle, color = Color.Gray, fontSize = 11.sp)
        }
    }
}