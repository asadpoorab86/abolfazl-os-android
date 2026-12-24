package ir.asadpoorab86.abolfazlos

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.*
import kotlin.math.roundToInt

@Composable
fun DesktopScreen(go: (Screen) -> Unit) {
    val p = LocalPalette.current
    var openApp by remember { mutableStateOf<String?>(null) }
    var clock by remember { mutableStateOf("") }
    var offsetX by remember { mutableFloatStateOf(0f) }
    var offsetY by remember { mutableFloatStateOf(0f) }
    LaunchedEffect(Unit) {
        while (true) { clock = SimpleDateFormat("HH:mm", Locale.US).format(Date()); delay(5000) }
    }
    val apps = listOf(
        Triple("terminal", "💻", "ترمینال"), Triple("notes", "📝", "یادداشت"),
        Triple("calc", "🧮", "ماشین‌حساب"), Triple("gameroom", "🎮", "گیم‌روم"),
        Triple("chat", "💬", "پیام‌رسان"), Triple("tools", "🧰", "جعبه‌ابزار"),
        Triple("snake", "🐍", "مار سایبری"), Triple("settings", "⚙️", "تنظیمات"),
        Triple("assistant", "🤖", "دستیار"), Triple("map", "📡", "رادار نقشه"),
        Triple("calendar", "📅", "تقویم"), Triple("weather", "🌤️", "آب‌وهوا")
    )
    Column(
        Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(p.card, p.bg, Color(0xFF0F0524))))
    ) {
        // نوار بالای دسکتاپ
        Row(Modifier.fillMaxWidth().background(Color.Black.copy(alpha = .45f)).padding(horizontal = 14.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text("Abolfazl.os Desktop 🖥️", fontWeight = FontWeight.Bold, color = p.primary)
            Text("● ONLINE  ${faDigits(clock)}", color = Color(0xFF4ADE80), fontSize = 13.sp)
        }
        Box(Modifier.weight(1f).fillMaxWidth()) {
            Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                apps.chunked(4).forEach { row ->
                    Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                        row.forEach { (id, icon, label) ->
                            Column(
                                Modifier.width(72.dp).clip(RoundedCornerShape(16.dp))
                                    .background(Color.White.copy(alpha = .06f))
                                    .border(1.dp, p.primary.copy(alpha = .35f), RoundedCornerShape(16.dp))
                                    .clickable {
                                        when (id) {
                                            "gameroom" -> go(Screen.GAMEROOM)
                                            "chat" -> go(Screen.CHAT)
                                            "tools" -> go(Screen.TOOLS)
                                            "snake" -> go(Screen.SNAKE)
                                            "settings" -> go(Screen.SETTINGS)
                                            "assistant" -> go(Screen.ASSISTANT)
                                            "map" -> go(Screen.MAP)
                                            "terminal" -> go(Screen.TERMINAL)
                                            else -> { openApp = id; offsetX = 0f; offsetY = 0f }
                                        }
                                    }.padding(vertical = 10.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(icon, fontSize = 28.sp)
                                Text(label, fontSize = 11.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
                            }
                        }
                    }
                }
                Text("روی آیکن‌ها کلیک کن؛ پنجره‌ها را با کشیدن نوار عنوان جابه‌جا کن 🪟", fontSize = 12.sp, color = Color(0xFF94A3B8))
            }
            openApp?.let { app ->
                val title = when (app) { "notes" -> "📝 یادداشت"; "calc" -> "🧮 ماشین‌حساب"; "calendar" -> "📅 تقویم"; else -> "🌤️ آب‌وهوا" }
                Column(
                    Modifier.align(Alignment.Center).offset { IntOffset(offsetX.roundToInt(), offsetY.roundToInt()) }
                        .fillMaxWidth(.92f).clip(RoundedCornerShape(18.dp)).background(p.card)
                        .border(1.dp, p.primary, RoundedCornerShape(18.dp))
                ) {
                    Row(
                        Modifier.fillMaxWidth().background(Brush.horizontalGradient(listOf(p.primary.copy(alpha = .35f), p.secondary.copy(alpha = .25f))))
                            .pointerInput(Unit) {
                                detectDragGestures { change, drag -> change.consume(); offsetX += drag.x; offsetY += drag.y }
                            }.padding(horizontal = 14.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(title, fontWeight = FontWeight.Bold)
                        TextButton(onClick = { openApp = null }, contentPadding = PaddingValues(4.dp)) { Text("✕ بستن", color = Color(0xFFF87171)) }
                    }
                    Box(Modifier.padding(16.dp)) {
                        when (app) {
                            "notes" -> NotesApp()
                            "calc" -> CalcApp()
                            "calendar" -> CalendarApp()
                            else -> WeatherApp()
                        }
                    }
                }
            }
        }
        // تسک‌بار
        Row(Modifier.fillMaxWidth().background(Color.Black.copy(alpha = .55f)).padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            NeonButton("⊞ شروع") { go(Screen.MENU) }
            apps.take(5).forEach { (id, icon, _) ->
                TextButton(onClick = {
                    when (id) {
                        "terminal" -> go(Screen.TERMINAL); "gameroom" -> go(Screen.GAMEROOM)
                        "chat" -> go(Screen.CHAT); else -> { openApp = id; offsetX = 0f; offsetY = 0f }
                    }
                }) { Text(icon, fontSize = 20.sp) }
            }
            Spacer(Modifier.weight(1f))
            Text(faDigits(clock), fontWeight = FontWeight.Bold, color = p.primary)
        }
    }
}

@Composable
fun NotesApp() {
    var note by remember { mutableStateOf(Prefs.getString("desktop_note")) }
    var saved by remember { mutableStateOf(false) }
    Column {
        OutlinedTextField(note, { note = it; saved = false }, label = { Text("یادداشتت را بنویس...") },
            modifier = Modifier.fillMaxWidth().height(160.dp), shape = RoundedCornerShape(12.dp))
        Spacer(Modifier.height(10.dp))
        NeonButton(if (saved) "ذخیره شد ✅" else "ذخیره یادداشت 💾", Modifier.fillMaxWidth()) {
            Prefs.putString("desktop_note", note); saved = true
        }
    }
}

@Composable
fun CalcApp() {
    val p = LocalPalette.current
    var display by remember { mutableStateOf("0") }
    var acc by remember { mutableStateOf<Double?>(null) }
    var op by remember { mutableStateOf<String?>(null) }
    var fresh by remember { mutableStateOf(true) }
    fun calc(a: Double, b: Double, o: String) = when (o) { "+" -> a + b; "−" -> a - b; "×" -> a * b; "÷" -> if (b == 0.0) Double.NaN else a / b; else -> b }
    fun fmt(v: Double) = if (v.isNaN()) "خطا" else if (v == v.toLong().toDouble()) v.toLong().toString() else String.format(Locale.US, "%.4f", v).trimEnd('0').trimEnd('.')
    fun press(k: String) {
        when (k) {
            "C" -> { display = "0"; acc = null; op = null; fresh = true }
            "=" -> {
                val cur = display.toDoubleOrNull() ?: 0.0
                if (acc != null && op != null) { display = fmt(calc(acc!!, cur, op!!)); acc = null; op = null; fresh = true }
            }
            "+", "−", "×", "÷" -> {
                val cur = display.toDoubleOrNull() ?: 0.0
                acc = if (acc != null && op != null && !fresh) calc(acc!!, cur, op!!) else cur
                display = fmt(acc!!); op = k; fresh = true
            }
            else -> {
                display = if (fresh || display == "0") k else if (display.length < 14) display + k else display
                fresh = false
            }
        }
    }
    Column {
        Box(Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).background(Color(0xFF030712)).padding(16.dp)) {
            Text(faDigits(display), fontSize = 34.sp, fontWeight = FontWeight.Bold, color = p.primary)
        }
        Spacer(Modifier.height(10.dp))
        listOf(listOf("C", "÷", "×", "−"), listOf("7", "8", "9", "+"), listOf("4", "5", "6", "="), listOf("1", "2", "3", "0"), listOf(".", "00", "=", "C")).take(4).forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(vertical = 4.dp)) {
                row.forEach { k ->
                    if (k in listOf("+", "−", "×", "÷", "=", "C")) NeonButton(k, Modifier.weight(1f)) { press(k) }
                    else GhostButton(faDigits(k), Modifier.weight(1f)) { press(k) }
                }
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(vertical = 4.dp)) {
            GhostButton(".", Modifier.weight(1f)) { if (!display.contains(".")) { display += "."; fresh = false } }
            GhostButton(faDigits("00"), Modifier.weight(1f)) { press("0"); press("0") }
            NeonButton("=", Modifier.weight(2f)) { press("=") }
        }
    }
}

@Composable
fun CalendarApp() {
    val p = LocalPalette.current
    val cal = Calendar.getInstance()
    val today = cal.get(Calendar.DAY_OF_MONTH)
    val monthName = SimpleDateFormat("MMMM yyyy", Locale.US).format(cal.time)
    val first = Calendar.getInstance().apply { set(Calendar.DAY_OF_MONTH, 1) }
    val startDow = (first.get(Calendar.DAY_OF_WEEK) + 5) % 7 // شنبه=0
    val days = cal.getActualMaximum(Calendar.DAY_OF_MONTH)
    Column {
        Text("📅 $monthName", style = MaterialTheme.typography.titleLarge, color = p.primary)
        Spacer(Modifier.height(10.dp))
        Row(Modifier.fillMaxWidth()) {
            listOf("ش", "ی", "د", "س", "چ", "پ", "ج").forEach {
                Text(it, Modifier.weight(1f), textAlign = TextAlign.Center, fontWeight = FontWeight.Bold, color = Color(0xFF94A3B8))
            }
        }
        val cells = List(startDow) { 0 } + (1..days).toList()
        cells.chunked(7).forEach { week ->
            Row(Modifier.fillMaxWidth().padding(vertical = 3.dp)) {
                week.forEach { d ->
                    Box(Modifier.weight(1f).aspectRatio(1.4f).clip(RoundedCornerShape(8.dp))
                        .background(if (d == today) p.primary else Color.Transparent), contentAlignment = Alignment.Center) {
                        if (d > 0) Text(faNum(d), color = if (d == today) Color(0xFF02040A) else Color(0xFFE2E8F0), fontWeight = if (d == today) FontWeight.Bold else FontWeight.Normal)
                    }
                }
                repeat(7 - week.size) { Spacer(Modifier.weight(1f)) }
            }
        }
    }
}

@Composable
fun WeatherApp() {
    val p = LocalPalette.current
    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
        Text("🌤️", fontSize = 56.sp)
        Text("مشهد، ایران", style = MaterialTheme.typography.titleLarge, color = p.primary)
        Text("۱۸° سانتی‌گراد • نیمه‌ابری", fontSize = 20.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(10.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
            StatBox("۲۴°", "بیشینه"); StatBox("۹°", "کمینه"); StatBox("۴۵٪", "رطوبت"); StatBox("۱۲ km/h", "باد")
        }
        Spacer(Modifier.height(8.dp))
        Text("نمایش نمونه داخل دسکتاپ Abolfazl.os", fontSize = 11.sp, color = Color(0xFF64748B))
    }
}
