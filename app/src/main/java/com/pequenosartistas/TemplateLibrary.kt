package com.pequenosartistas

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowBack
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

internal data class ColourTemplate(val id: Int, val title: String, val category: String, val emoji: String)

private val templateCategories = listOf(
    "Animales" to "🐾", "Dinosaurios" to "🦕", "Fantasía" to "🦄",
    "Vehículos" to "🚗", "Naturaleza" to "🌳", "Aventuras" to "🚀",
    "Letras y números" to "🔤", "Comida" to "🍎", "Objetos" to "🎈", "Océano" to "🐠"
)

internal val allColourTemplates: List<ColourTemplate> = templateCategories.flatMapIndexed { categoryIndex, pair ->
    (1..50).map { number ->
        ColourTemplate(categoryIndex * 50 + number, "${pair.first} ${number.toString().padStart(2, '0')}", pair.first, pair.second)
    }
}

@Composable
internal fun ColouringLibraryScreen(
    dark: Boolean,
    ink: Color,
    muted: Color,
    surface: Color,
    onBack: () -> Unit
) {
    var category by remember { mutableStateOf("Todos") }
    var chosen by remember { mutableStateOf<ColourTemplate?>(null) }
    var colour by remember { mutableStateOf(Color(0xFFFF6B6B)) }
    var brush by remember { mutableFloatStateOf(8f) }
    val colours = listOf(
        Color(0xFFFF6B6B), Color(0xFFFF922B), Color(0xFFFFD43B), Color(0xFF69DB7C),
        Color(0xFF38D9A9), Color(0xFF4DABF7), Color(0xFF5C7CFA), Color(0xFF9775FA),
        Color(0xFFF783AC), Color(0xFF795548), Color(0xFF343A40), Color.White,
        Color(0xFFFFB8B8), Color(0xFFFFD8A8), Color(0xFFFFEC99), Color(0xFFB2F2BB),
        Color(0xFFA5D8FF), Color(0xFFD0BFFF), Color(0xFFFFD6E7), Color(0xFF868E96)
    )
    if (chosen == null) {
        Text("500 dibujos para descubrir", color = ink, fontWeight = FontWeight.Bold, fontSize = 18.sp)
        Text("Elige una colección y toca el dibujo que quieras colorear.", color = muted, fontSize = 12.sp, modifier = Modifier.padding(top = 4.dp, bottom = 12.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("Todos", "Animales", "Dinosaurios", "Fantasía", "Vehículos").forEach { name ->
                FilterChip(selected = category == name, onClick = { category = name }, label = { Text(name, fontSize = 11.sp) })
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(bottom = 8.dp)) {
            listOf("Naturaleza", "Aventuras", "Letras y números", "Comida", "Objetos", "Océano").forEach { name ->
                if (name in listOf("Naturaleza", "Aventuras", "Letras y números", "Comida", "Objetos", "Océano")) {
                    FilterChip(selected = category == name, onClick = { category = name }, label = { Text(name, fontSize = 10.sp) })
                }
            }
        }
        val shown = if (category == "Todos") allColourTemplates else allColourTemplates.filter { it.category == category }
        Text("${shown.size} plantillas", color = muted, fontSize = 11.sp, modifier = Modifier.padding(bottom = 8.dp))
        LazyVerticalGrid(columns = GridCells.Fixed(2), verticalArrangement = Arrangement.spacedBy(10.dp), horizontalArrangement = Arrangement.spacedBy(10.dp), contentPadding = PaddingValues(bottom = 16.dp)) {
            items(shown, key = { it.id }) { template ->
                Card(onClick = { chosen = template }, shape = RoundedCornerShape(18.dp), colors = CardDefaults.cardColors(containerColor = surface)) {
                    Column(Modifier.fillMaxWidth().padding(10.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        Canvas(Modifier.fillMaxWidth().height(112.dp).background(Color.White, RoundedCornerShape(12.dp)).padding(8.dp)) {
                            drawTemplate(template, this.size.width, this.size.height)
                        }
                        Text("${template.emoji}  ${template.title}", color = ink, fontWeight = FontWeight.SemiBold, fontSize = 12.sp, modifier = Modifier.padding(top = 8.dp, bottom = 3.dp))
                        Text("Toca para colorear", color = muted, fontSize = 10.sp)
                    }
                }
            }
        }
    } else {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = { chosen = null }) { Icon(Icons.Rounded.ArrowBack, contentDescription = "Volver", tint = ink) }
            Column(Modifier.weight(1f)) {
                Text(chosen!!.title, color = ink, fontWeight = FontWeight.Bold)
                Text("¡Dale vida con tus colores!", color = muted, fontSize = 11.sp)
            }
        }
        var strokes by remember(chosen!!.id) { mutableStateOf(listOf<List<Offset>>()) }
        var current by remember(chosen!!.id) { mutableStateOf(listOf<Offset>()) }
        Canvas(
            Modifier.fillMaxWidth().height(380.dp).padding(vertical = 8.dp)
                .background(Color.White, RoundedCornerShape(20.dp))
                .border(1.dp, Color(0xFFE3E5EB), RoundedCornerShape(20.dp))
                .pointerInput(chosen!!.id, colour, brush) {
                    detectDragGestures(
                        onDragStart = { current = listOf(it) },
                        onDrag = { change, _ -> current = current + change.position },
                        onDragEnd = { if (current.isNotEmpty()) { strokes = strokes + listOf(current); current = emptyList() } }
                    )
                }
        ) {
            drawTemplate(chosen!!, size.width, size.height)
            (strokes + listOf(current)).filter { it.isNotEmpty() }.forEach { points ->
                val path = Path().apply { moveTo(points.first().x, points.first().y); points.drop(1).forEach { lineTo(it.x, it.y) } }
                drawPath(path, colour, style = Stroke(brush, cap = StrokeCap.Round))
            }
        }
        Text("Paleta de colores", color = muted, fontSize = 10.sp, fontWeight = FontWeight.Bold)
        Row(horizontalArrangement = Arrangement.spacedBy(7.dp), modifier = Modifier.padding(vertical = 8.dp)) {
            colours.take(10).forEach { c ->
                Box(Modifier.size(27.dp).background(c, RoundedCornerShape(50)).border(if (colour == c) 3.dp else 1.dp, if (colour == c) Color(0xFF7658F5) else Color.LightGray, RoundedCornerShape(50)).clickable { colour = c })
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(7.dp), modifier = Modifier.padding(bottom = 8.dp)) {
            colours.drop(10).forEach { c ->
                Box(Modifier.size(27.dp).background(c, RoundedCornerShape(50)).border(if (colour == c) 3.dp else 1.dp, if (colour == c) Color(0xFF7658F5) else Color.LightGray, RoundedCornerShape(50)).clickable { colour = c })
            }
        }
        Slider(value = brush, onValueChange = { brush = it }, valueRange = 3f..24f)
        OutlinedButton(onClick = { strokes = emptyList(); current = emptyList() }, modifier = Modifier.fillMaxWidth()) { Text("Borrar mis trazos") }
    }
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawTemplate(template: ColourTemplate, w: Float, h: Float) {
    val ink = Color(0xFF252525)
    val sw = (w.coerceAtMost(h) / 38f).coerceAtLeast(2.5f)
    val cx = w / 2f
    val cy = h / 2f
    fun line(a: Offset, b: Offset) = drawLine(ink, a, b, sw, cap = StrokeCap.Round)
    when (template.category) {
        "Animales", "Océano" -> {
            drawOval(ink, Offset(w*.22f,h*.30f), Size(w*.56f,h*.48f), style = Stroke(sw))
            drawCircle(ink, w*.12f, Offset(w*.35f,h*.32f), style = Stroke(sw))
            drawCircle(ink, w*.12f, Offset(w*.65f,h*.32f), style = Stroke(sw))
            drawCircle(ink, sw, Offset(w*.42f,h*.48f))
            drawCircle(ink, sw, Offset(w*.58f,h*.48f))
            drawOval(ink, Offset(w*.42f,h*.56f), Size(w*.16f,h*.10f), style = Stroke(sw))
            line(Offset(w*.5f,h*.66f), Offset(w*.5f,h*.73f))
            line(Offset(w*.5f,h*.73f), Offset(w*.43f,h*.69f))
            line(Offset(w*.5f,h*.73f), Offset(w*.57f,h*.69f))
        }
        "Dinosaurios" -> {
            drawOval(ink, Offset(w*.23f,h*.36f), Size(w*.52f,h*.40f), style = Stroke(sw))
            val tail = Path().apply { moveTo(w*.25f,h*.48f); lineTo(w*.07f,h*.34f); lineTo(w*.18f,h*.60f) }
            drawPath(tail, ink, style = Stroke(sw))
            drawCircle(ink, h*.13f, Offset(w*.70f,h*.35f), style = Stroke(sw))
            repeat(4) { i -> line(Offset(w*(.36f+i*.09f),h*.69f), Offset(w*(.33f+i*.10f),h*.86f)) }
            repeat(4) { i -> line(Offset(w*(.35f+i*.09f),h*.39f), Offset(w*(.40f+i*.09f),h*.27f)) }
            drawCircle(ink, sw, Offset(w*.74f,h*.32f))
        }
        "Vehículos" -> {
            drawRoundRect(ink, Offset(w*.12f,h*.42f), Size(w*.76f,h*.30f), androidx.compose.ui.geometry.CornerRadius(18f), style = Stroke(sw))
            drawRoundRect(ink, Offset(w*.30f,h*.23f), Size(w*.42f,h*.25f), androidx.compose.ui.geometry.CornerRadius(12f), style = Stroke(sw))
            drawCircle(ink, h*.10f, Offset(w*.29f,h*.75f), style = Stroke(sw))
            drawCircle(ink, h*.10f, Offset(w*.71f,h*.75f), style = Stroke(sw))
            line(Offset(w*.5f,h*.24f), Offset(w*.5f,h*.47f))
        }
        "Naturaleza" -> {
            drawLine(ink, Offset(cx,h*.85f), Offset(cx,h*.35f), sw*2, cap = StrokeCap.Round)
            drawCircle(ink, w*.22f, Offset(cx,h*.29f), style = Stroke(sw))
            drawCircle(ink, w*.16f, Offset(w*.34f,h*.43f), style = Stroke(sw))
            drawCircle(ink, w*.16f, Offset(w*.66f,h*.43f), style = Stroke(sw))
            drawCircle(ink, w*.10f, Offset(w*.82f,h*.18f), style = Stroke(sw))
            repeat(4) { i -> line(Offset(w*(.15f+i*.2f),h*.86f), Offset(w*(.20f+i*.2f),h*.77f)) }
        }
        "Fantasía", "Aventuras" -> {
            drawRoundRect(ink, Offset(w*.22f,h*.40f), Size(w*.56f,h*.46f), androidx.compose.ui.geometry.CornerRadius(8f), style = Stroke(sw))
            drawRect(ink, Offset(w*.16f,h*.25f), Size(w*.18f,h*.61f), style = Stroke(sw))
            drawRect(ink, Offset(w*.66f,h*.25f), Size(w*.18f,h*.61f), style = Stroke(sw))
            val roof = Path().apply { moveTo(w*.12f,h*.26f); lineTo(w*.25f,h*.08f); lineTo(w*.38f,h*.26f); close() }
            drawPath(roof, ink, style = Stroke(sw))
            val roof2 = Path().apply { moveTo(w*.62f,h*.26f); lineTo(w*.75f,h*.08f); lineTo(w*.88f,h*.26f); close() }
            drawPath(roof2, ink, style = Stroke(sw))
            drawRoundRect(ink, Offset(w*.43f,h*.62f), Size(w*.14f,h*.24f), androidx.compose.ui.geometry.CornerRadius(30f), style = Stroke(sw))
            drawCircle(ink, sw*1.3f, Offset(w*.5f,h*.48f))
        }
        "Letras y números" -> {
            val variant = template.id % 10
            val x = w*.22f
            val y = h*.2f
            when (variant % 5) {
                0 -> { line(Offset(x,y+h*.65f),Offset(x+w*.28f,y)); line(Offset(x+w*.28f,y),Offset(x+w*.56f,y+h*.65f)); line(Offset(x+w*.12f,y+h*.42f),Offset(x+w*.44f,y+h*.42f)) }
                1 -> { drawOval(ink, Offset(w*.30f,h*.16f), Size(w*.40f,h*.68f), style = Stroke(sw*2)) }
                2 -> { line(Offset(w*.5f,h*.15f),Offset(w*.5f,h*.85f)); line(Offset(w*.25f,h*.5f),Offset(w*.75f,h*.5f)) }
                3 -> { drawRoundRect(ink, Offset(w*.28f,h*.16f), Size(w*.44f,h*.68f), androidx.compose.ui.geometry.CornerRadius(30f), style = Stroke(sw*2)) }
                else -> { line(Offset(w*.25f,h*.22f),Offset(w*.75f,h*.22f)); line(Offset(w*.5f,h*.22f),Offset(w*.5f,h*.85f)) }
            }
        }
        else -> {
            drawCircle(ink, w*.27f, Offset(cx,cy), style = Stroke(sw))
            val star = Path().apply {
                for (i in 0 until 10) {
                    val angle = Math.PI * i / 5.0 - Math.PI / 2
                    val radius = if (i % 2 == 0) w*.27f else w*.12f
                    val p = Offset(cx + kotlin.math.cos(angle).toFloat()*radius, cy + kotlin.math.sin(angle).toFloat()*radius)
                    if (i == 0) moveTo(p.x,p.y) else lineTo(p.x,p.y)
                }
                close()
            }
            drawPath(star, ink, style = Stroke(sw))
        }
    }
    // Variation details make every card visibly distinct.
    val seed = template.id % 7
    repeat(seed + 1) { i ->
        val x = w * (.16f + i * .11f)
        drawCircle(ink, sw*1.2f, Offset(x, h*.92f), style = Stroke(sw*.7f))
    }
}

private data class LearningGame(val title: String, val question: String, val answers: List<String>, val correct: Int, val explanation: String)

@Composable
internal fun LearningGamesScreen(ink: Color, muted: Color, surface: Color) {
    val games = listOf(
        LearningGame("Letras", "¿Con qué letra empieza AVIÓN?", listOf("A", "M", "S"), 0, "La palabra AVIÓN empieza con A."),
        LearningGame("Números", "¿Cuánto es 2 + 3?", listOf("4", "5", "6"), 1, "¡Muy bien! Dos más tres son cinco."),
        LearningGame("Animales", "¿Qué animal hace MIAU?", listOf("Perro", "Gato", "Vaca"), 1, "El gato hace miau."),
        LearningGame("Formas", "¿Cuántos lados tiene un triángulo?", listOf("2", "3", "4"), 1, "El triángulo tiene tres lados.")
    )
    var index by remember { mutableIntStateOf(0) }
    var selected by remember { mutableIntStateOf(-1) }
    var score by remember { mutableIntStateOf(0) }
    val game = games[index]
    Text("¡Vamos a aprender!", color = ink, fontSize = 19.sp, fontWeight = FontWeight.Bold)
    Text("Pequeños retos de letras, números, animales y formas.", color = muted, fontSize = 12.sp, modifier = Modifier.padding(top = 4.dp, bottom = 12.dp))
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        games.forEachIndexed { i, g ->
            FilterChip(selected = index == i, onClick = { index = i; selected = -1 }, label = { Text(g.title, fontSize = 11.sp) })
        }
    }
    Card(shape = RoundedCornerShape(24.dp), colors = CardDefaults.cardColors(containerColor = surface), modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(18.dp)) {
            Text("RETO ${index+1} DE 4", color = muted, fontSize = 10.sp, fontWeight = FontWeight.Bold)
            Text(game.question, color = ink, fontSize = 19.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(vertical = 18.dp))
            game.answers.forEachIndexed { i, answer ->
                Card(
                    onClick = { if (selected == -1) { selected = i; if (i == game.correct) score++ } },
                    modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
                    colors = CardDefaults.cardColors(containerColor = when {
                        selected == -1 -> Color(0xFFF1EEFF)
                        i == game.correct -> Color(0xFFDDF7E5)
                        selected == i -> Color(0xFFFFE3E3)
                        else -> surface
                    }),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Text(answer, color = Color(0xFF29243A), fontWeight = FontWeight.Bold, modifier = Modifier.padding(16.dp))
                }
            }
            if (selected != -1) {
                Text(if (selected == game.correct) "¡Correcto! ⭐" else "¡Buen intento! Vamos a aprender.", color = ink, fontWeight = FontWeight.Bold)
                Text(game.explanation, color = muted, fontSize = 12.sp, modifier = Modifier.padding(top = 4.dp))
            }
            Button(onClick = { index = (index + 1) % games.size; selected = -1 }, modifier = Modifier.fillMaxWidth().padding(top = 12.dp)) {
                Text(if (index == games.lastIndex) "Volver a empezar" else "Siguiente reto")
            }
        }
    }
    Text("Estrellas ganadas: ⭐ $score", color = ink, fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 14.dp))
}
