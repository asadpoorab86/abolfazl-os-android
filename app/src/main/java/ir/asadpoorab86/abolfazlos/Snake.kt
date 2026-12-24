package ir.asadpoorab86.abolfazlos

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import kotlin.math.abs
import kotlin.random.Random

@Composable
fun SnakeScreen() {
    val p = LocalPalette.current
    val grid = 18
    var snake by remember { mutableStateOf(listOf(9 to 9, 8 to 9, 7 to 9)) }
    var dir by remember { mutableStateOf(1 to 0) }
    var pendingDir by remember { mutableStateOf(1 to 0) }
    var food by remember { mutableStateOf(13 to 9) }
    var score by remember { mutableIntStateOf(0) }
    var best by remember { mutableIntStateOf(Prefs.getInt("snake_best", 0)) }
    var running by remember { mutableStateOf(false) }
    var gameOver by remember { mutableStateOf(false) }
    var speed by remember { mutableStateOf("عادی") }
    val delayMs = when (speed) { "توربو" -> 110L; "هکر" -> 65L; else -> 170L }

    fun reset() {
        snake = listOf(9 to 9, 8 to 9, 7 to 9); dir = 1 to 0; pendingDir = 1 to 0
        food = 13 to 9; score = 0; gameOver = false
    }
    fun setDir(d: Pair<Int, Int>) {
        if (d.first != -dir.first || d.second != -dir.second) pendingDir = d
    }
    LaunchedEffect(running, speed) {
        while (running && !gameOver) {
            delay(delayMs)
            dir = pendingDir
            val head = (snake.first().first + dir.first) to (snake.first().second + dir.second)
            if (head.first !in 0 until grid || head.second !in 0 until grid || head in snake) {
                gameOver = true; running = false
                if (score > best) { best = score; Prefs.putInt("snake_best", best) }
                break
            }
            if (head == food) {
                score += 10
                snake = listOf(head) + snake
                var f: Pair<Int, Int>
                do { f = Random.nextInt(grid) to Random.nextInt(grid) } while (f in snake)
                food = f
            } else {
                snake = listOf(head) + snake.dropLast(1)
            }
        }
    }
    Column(Modifier.fillMaxSize().padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        SectionTitle("🐍", "مینی‌گیم مار سایبری (Neon Snake)", "07 // CYBER ARCADE — گوی‌های انرژی را جمع کنید و رکورد بزنید")
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
            StatBox(faNum(score), "SCORE"); StatBox(faNum(best), "BEST RECORD")
            StatBox(speed, "سطح سرعت")
        }
        Spacer(Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("عادی", "توربو", "هکر").forEach { s -> NeonChip(s, speed == s) { speed = s } }
        }
        Spacer(Modifier.height(12.dp))
        Box(
            Modifier.fillMaxWidth().aspectRatio(1f).clip(RoundedCornerShape(18.dp)).background(Color(0xFF030712))
                .pointerInput(Unit) {
                    detectDragGestures { change, drag ->
                        change.consume()
                        if (abs(drag.x) > abs(drag.y)) setDir(if (drag.x > 0) 1 to 0 else -1 to 0)
                        else setDir(if (drag.y > 0) 0 to 1 else 0 to -1)
                    }
                }
        ) {
            Canvas(Modifier.fillMaxSize()) {
                val cell = size.width / grid
                for (i in 0..grid) {
                    drawLine(p.primary.copy(alpha = .08f), Offset(i * cell, 0f), Offset(i * cell, size.height), 1f)
                    drawLine(p.primary.copy(alpha = .08f), Offset(0f, i * cell), Offset(size.width, i * cell), 1f)
                }
                drawCircle(p.secondary, cell * .38f, Offset((food.first + .5f) * cell, (food.second + .5f) * cell))
                drawCircle(p.secondary.copy(alpha = .3f), cell * .62f, Offset((food.first + .5f) * cell, (food.second + .5f) * cell))
                snake.forEachIndexed { i, seg ->
                    val col = if (i == 0) p.primary else p.primary.copy(alpha = 1f - i * .03f)
                    drawRoundRect(col, Offset(seg.first * cell + 2, seg.second * cell + 2), Size(cell - 4, cell - 4), CornerRadius(8f, 8f))
                }
            }
            if (!running) {
                Column(Modifier.align(Alignment.Center), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(if (gameOver) "💥 بازی تمام شد! امتیاز: ${faNum(score)}" else "آماده شروع بازی؟", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Color.White)
                    Text("با دکمه‌های جهت‌نما یا کشیدن انگشت روی صفحه حرکت کنید", fontSize = 12.sp, color = Color(0xFF94A3B8))
                }
            }
        }
        Spacer(Modifier.height(12.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            NeonButton(if (running) "توقف ⏸" else if (gameOver) "شروع مجدد 🔄" else "شروع بازی ▶", Modifier.weight(1f)) {
                if (gameOver) reset()
                running = !running
            }
            GhostButton("از اول", Modifier.weight(1f)) { reset(); running = false }
        }
        Spacer(Modifier.height(14.dp))
        // دکمه‌های جهت‌نما
        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(6.dp)) {
            NeonButton("▲") { setDir(0 to -1) }
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                NeonButton("◄") { setDir(-1 to 0) }
                NeonButton("▼") { setDir(0 to 1) }
                NeonButton("►") { setDir(1 to 0) }
            }
        }
    }
}
