package ir.asadpoorab86.abolfazlos

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import java.security.SecureRandom
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun TerminalScreen(go: (Screen) -> Unit) {
    val p = LocalPalette.current
    var lines by remember { mutableStateOf(listOf("Welcome to AbolfazlOS v8.0 CLI. Type 'help' or click a command above.", "abolfazl@hakim-toos: ~ (Interactive Terminal)")) }
    var input by remember { mutableStateOf("") }
    val listState = rememberLazyListState()
    LaunchedEffect(lines.size) { if (lines.isNotEmpty()) listState.animateScrollToItem(lines.lastIndex) }
    fun run(raw: String) {
        val cmd = raw.trim().lowercase()
        val out = mutableListOf("guest@abolfazl:~$ $raw")
        when {
            cmd == "clear" -> { lines = emptyList(); return }
            cmd == "help" -> out += listOf("دستورهای موجود:", "help • about • whoami • skills • projects • education", "gameroom • chat • game • tools • desktop • locate • date • matrix • neofetch • clear")
            cmd == "about" || cmd == "whoami" -> out += "ابوالفضل چرخ‌تاب اسدپور — دانشجوی کاردانی کامپیوتر، موسسه آموزش عالی حکیم طوس (ورودی ۱۴۰۴). UI/UX Architect؛ علاقه‌مند به توسعه وب، Python و C++."
            cmd == "skills" -> out += Skills.map { "${it.name}: ${it.percent}%" }
            cmd == "projects" -> out += Projects.map { "${it.num}. ${it.title} — ${it.desc}" }
            cmd == "education" -> out += listOf("۱۴۰۴ - اکنون: کاردانی کامپیوتر، موسسه آموزش عالی حکیم طوس", "۱۴۰۱ - ۱۴۰۴: دوره متوسطه دوم")
            cmd == "date" -> out += SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US).format(Date())
            cmd == "locate" -> { out += "در حال باز کردن رادار موقعیت... 📡"; go(Screen.MAP) }
            cmd == "gameroom" -> { out += "در حال ورود به گیم‌روم سایبری... 🎮"; go(Screen.GAMEROOM) }
            cmd == "chat" -> { out += "در حال باز کردن پیام‌رسان... 💬"; go(Screen.CHAT) }
            cmd == "game" || cmd == "snake" -> { out += "اجرای مینی‌گیم مار سایبری... 🐍"; go(Screen.SNAKE) }
            cmd == "tools" -> { out += "باز کردن جعبه‌ابزار دانشجویی... 🧰"; go(Screen.TOOLS) }
            cmd == "desktop" -> { out += "ورود به حالت دسکتاپ Abolfazl.os... 🖥️"; go(Screen.DESKTOP) }
            cmd == "matrix" -> out += listOf("01001000 01100001 01101011 01101001 01101101", "Wake up, Abolfazl... The Matrix has you. 🟢")
            cmd == "neofetch" -> out += listOf(
                "Abolfazl@os", "-----------", "OS: Abolfazl.os v8.0 (Android Native)",
                "Host: Poco X3 Pro", "Kernel: Kotlin + Jetpack Compose", "Institute: Hakim Toos",
                "Entry: 1404", "Stack: HTML5, CSS3, JS, Python, C++, Kotlin", "Status: ONLINE & BUILDING")
            cmd == "profile" || cmd == "json" -> out += listOf("{", "  \"name\": \"Abolfazl Charkhtab\",", "  \"major\": \"Computer Science\",", "  \"institute\": \"Hakim Toos\",", "  \"entryYear\": 1404,", "  \"stack\": [\"HTML5\",\"CSS3\",\"Python\",\"C++\",\"Kotlin\"]", "}")
            cmd.isEmpty() -> {}
            else -> out += "دستور «$raw» شناخته نشد. برای راهنما help را بزنید."
        }
        lines = lines + out
    }
    Column(Modifier.fillMaxSize().padding(16.dp)) {
        SectionTitle("💻", "ترمینال سیستم", "02 // INTERACTIVE CLI — دستور بزن یا روی دکمه‌ها کلیک کن")
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.padding(bottom = 10.dp)) {
            listOf("help", "neofetch", "locate", "matrix", "game", "clear").forEach { c ->
                NeonChip(c, false) { run(c) }
            }
        }
        Box(Modifier.weight(1f).fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(Color(0xFF030712)).padding(14.dp)) {
            LazyColumn(state = listState) {
                items(lines) { line ->
                    Text(line, color = if (line.startsWith("guest@")) p.primary else Color(0xFF4ADE80),
                        fontFamily = FontFamily.Monospace, fontSize = 13.sp, modifier = Modifier.padding(vertical = 2.dp))
                }
            }
        }
        Spacer(Modifier.height(10.dp))
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(input, { input = it }, placeholder = { Text("guest@abolfazl:~$ دستور...") }, singleLine = true,
                modifier = Modifier.weight(1f), shape = RoundedCornerShape(12.dp))
            NeonButton("اجرا ↵") { run(input); input = "" }
        }
    }
}

// ---------------- جعبه‌ابزار ----------------
@Composable
fun ToolsScreen() {
    var tab by remember { mutableIntStateOf(0) }
    Column(Modifier.fillMaxSize().padding(16.dp)) {
        SectionTitle("🧰", "جعبه‌ابزار دانشجویی", "08 // STUDENT TOOLBOX — همه ابزارها داخل گوشی و بدون ارسال اطلاعات")
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.padding(bottom = 12.dp)) {
            listOf("🍅 پومودورو", "🔐 رمزساز", "⌨️ تست تایپ", "🎓 معدل").forEachIndexed { i, t ->
                NeonChip(t, tab == i) { tab = i }
            }
        }
        when (tab) { 0 -> Pomodoro(); 1 -> PasswordGen(); 2 -> TypingTest(); else -> GpaCalc() }
    }
}

@Composable
fun Pomodoro() {
    val p = LocalPalette.current
    var focusMin by remember { mutableIntStateOf(25) }
    var secondsLeft by remember { mutableIntStateOf(25 * 60) }
    var running by remember { mutableStateOf(false) }
    var phase by remember { mutableStateOf("focus") }
    var sessionRounds by remember { mutableIntStateOf(0) }
    var todayRounds by remember { mutableIntStateOf(Prefs.getInt("pomo_today", 0)) }
    LaunchedEffect(running) {
        while (running && secondsLeft > 0) { delay(1000); secondsLeft-- }
        if (running && secondsLeft == 0) {
            running = false
            if (phase == "focus") {
                sessionRounds++; todayRounds++; Prefs.putInt("pomo_today", todayRounds)
                phase = if (sessionRounds % 4 == 0) "long" else "break"
                secondsLeft = if (phase == "long") 15 * 60 else 5 * 60
            } else { phase = "focus"; secondsLeft = focusMin * 60 }
        }
    }
    NeonCard(Modifier.fillMaxWidth()) {
        Text("تایمر تمرکز پومودورو 🍅", style = MaterialTheme.typography.titleLarge, color = p.primary)
        Text("روی یک کار تمرکز کن، بعد استراحت کن. بعد از چهار دور تمرکز، استراحت طولانی ۱۵ دقیقه‌ای شروع می‌شود.", color = Color(0xFF94A3B8), fontSize = 13.sp)
        Spacer(Modifier.height(12.dp))
        Text("مدت تمرکز:", fontWeight = FontWeight.Bold)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(vertical = 8.dp)) {
            listOf(15, 25, 50).forEach { m -> NeonChip("${faNum(m)} دقیقه", focusMin == m) { focusMin = m; if (phase == "focus") { secondsLeft = m * 60; running = false } } }
        }
        Text(faDigits(String.format(Locale.US, "%02d:%02d", secondsLeft / 60, secondsLeft % 60)),
            fontSize = 64.sp, fontWeight = FontWeight.Bold, color = p.primary, modifier = Modifier.align(Alignment.CenterHorizontally))
        Text(when (phase) { "focus" -> "🎯 زمان تمرکز"; "break" -> "☕ استراحت کوتاه"; else -> "🌴 استراحت طولانی" } + if (running) " • در حال اجرا" else " • متوقف",
            modifier = Modifier.align(Alignment.CenterHorizontally), color = Color(0xFFCBD5E1))
        Spacer(Modifier.height(12.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
            StatBox(faNum(sessionRounds), "دور این نشست"); StatBox(faNum(todayRounds), "دورهای امروز"); StatBox(faNum(4 - sessionRounds % 4), "دور تا استراحت طولانی")
        }
        Spacer(Modifier.height(14.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            NeonButton(if (running) "توقف ⏸" else "شروع ▶", Modifier.weight(1f)) { running = !running }
            GhostButton("از اول", Modifier.weight(1f)) { running = false; phase = "focus"; secondsLeft = focusMin * 60 }
            GhostButton("رد کردن مرحله", Modifier.weight(1f)) { secondsLeft = 1; running = true }
        }
    }
}

@Composable
fun PasswordGen() {
    val p = LocalPalette.current
    val ctx = LocalContext.current
    var length by remember { mutableIntStateOf(16) }
    var upper by remember { mutableStateOf(true) }
    var lower by remember { mutableStateOf(true) }
    var digits by remember { mutableStateOf(true) }
    var symbols by remember { mutableStateOf(true) }
    var password by remember { mutableStateOf("") }
    var copied by remember { mutableStateOf(false) }
    fun generate() {
        var pool = ""
        if (upper) pool += "ABCDEFGHJKLMNPQRSTUVWXYZ"
        if (lower) pool += "abcdefghijkmnpqrstuvwxyz"
        if (digits) pool += "23456789"
        if (symbols) pool += "!@#\$%^&*()-_=+"
        if (pool.isEmpty()) pool = "abcdefghijkmnpqrstuvwxyz"
        val rnd = SecureRandom()
        password = (1..length).map { pool[rnd.nextInt(pool.length)] }.joinToString("")
        copied = false
    }
    LaunchedEffect(Unit) { generate() }
    NeonCard(Modifier.fillMaxWidth()) {
        Text("رمزساز امن 🔐", style = MaterialTheme.typography.titleLarge, color = p.primary)
        Text("رمزها با مولد تصادفی امن ساخته می‌شوند و هیچ‌جا ذخیره یا ارسال نمی‌شوند.", color = Color(0xFF94A3B8), fontSize = 13.sp)
        Spacer(Modifier.height(14.dp))
        Box(Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).background(Color(0xFF030712)).padding(16.dp)) {
            Text(password, fontFamily = FontFamily.Monospace, fontSize = 18.sp, color = Color(0xFF4ADE80))
        }
        Spacer(Modifier.height(12.dp))
        Text("طول رمز: ${faNum(length)}", fontWeight = FontWeight.Bold)
        Slider(length.toFloat(), { length = it.toInt() }, valueRange = 6f..32f, steps = 25)
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            NeonChip("حروف بزرگ", upper) { upper = !upper }
            NeonChip("حروف کوچک", lower) { lower = !lower }
            NeonChip("عدد", digits) { digits = !digits }
            NeonChip("نماد", symbols) { symbols = !symbols }
        }
        Spacer(Modifier.height(14.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            NeonButton("ساخت رمز جدید 🎲", Modifier.weight(1f)) { generate() }
            GhostButton(if (copied) "کپی شد ✅" else "کپی رمز 📋", Modifier.weight(1f)) {
                val cm = ctx.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                cm.setPrimaryClip(ClipData.newPlainText("password", password)); copied = true
            }
        }
    }
}

@Composable
fun TypingTest() {
    val p = LocalPalette.current
    val sentences = listOf(
        "برنامه نویسی هنر تبدیل ایده های ذهنی به محصولات نرم افزاری دقیق و سریع است",
        "دانشجوی کامپیوتر باید الگوریتم ها و ساختمان داده ها را عمیق یاد بگیرد",
        "رابط کاربری خوب تجربه ای ماندگار برای کاربر خلق می کند",
        "تمرین روزانه تایپ سرعت و دقت شما را به شکل چشمگیری افزایش می دهد"
    )
    var idx by remember { mutableIntStateOf(0) }
    var typed by remember { mutableStateOf("") }
    var timeLeft by remember { mutableIntStateOf(30) }
    var started by remember { mutableStateOf(false) }
    var finished by remember { mutableStateOf(false) }
    LaunchedEffect(started) {
        while (started && timeLeft > 0) { delay(1000); timeLeft-- }
        if (started && timeLeft == 0) { started = false; finished = true }
    }
    val target = sentences[idx]
    val correct = typed.zip(target).count { it.first == it.second }
    val accuracy = if (typed.isEmpty()) 100 else correct * 100 / typed.length
    val elapsed = 30 - timeLeft
    val wpm = if (elapsed > 0) (correct / 5) * 60 / elapsed else 0
    NeonCard(Modifier.fillMaxWidth()) {
        Text("تست سرعت تایپ فارسی ⌨️", style = MaterialTheme.typography.titleLarge, color = p.primary)
        Text("با اولین حرفی که تایپ کنی، تایمر ۳۰ ثانیه‌ای شروع می‌شود.", color = Color(0xFF94A3B8), fontSize = 13.sp)
        Spacer(Modifier.height(12.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
            StatBox(faNum(timeLeft), "ثانیه باقی‌مانده"); StatBox(faNum(wpm), "کلمه در دقیقه"); StatBox("${faNum(accuracy)}٪", "دقت تایپ")
        }
        Spacer(Modifier.height(12.dp))
        Box(Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).background(Color(0xFF030712)).padding(16.dp)) {
            Text(target, fontSize = 17.sp, color = Color(0xFFE2E8F0), lineHeight = 30.sp)
        }
        Spacer(Modifier.height(10.dp))
        OutlinedTextField(typed, { if (!finished) { typed = it; if (it.isNotEmpty() && !started && timeLeft == 30) started = true } },
            label = { Text("اینجا تایپ کن...") }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp), minLines = 2)
        if (finished) Text("🏁 تمام شد! سرعت: ${faNum(wpm)} کلمه در دقیقه • دقت: ${faNum(accuracy)}٪", color = Color(0xFF4ADE80), fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 8.dp))
        Spacer(Modifier.height(12.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            NeonButton("جمله جدید 🔄", Modifier.weight(1f)) { idx = (idx + 1) % sentences.size; typed = ""; timeLeft = 30; started = false; finished = false }
            GhostButton("شروع دوباره", Modifier.weight(1f)) { typed = ""; timeLeft = 30; started = false; finished = false }
        }
    }
}

data class Course(var name: String, var units: String, var grade: String)
@Composable
fun GpaCalc() {
    val p = LocalPalette.current
    var courses by remember { mutableStateOf(listOf(Course("", "3", ""), Course("", "2", ""), Course("", "3", ""))) }
    val valid = courses.mapNotNull { c ->
        val u = c.units.toDoubleOrNull(); val g = c.grade.toDoubleOrNull()
        if (u != null && g != null && u > 0 && g in 0.0..20.0) u to g else null
    }
    val totalUnits = valid.sumOf { it.first }
    val gpa = if (totalUnits > 0) valid.sumOf { it.first * it.second } / totalUnits else 0.0
    LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        item {
            NeonCard(Modifier.fillMaxWidth()) {
                Text("محاسبه معدل ترم 🎓", style = MaterialTheme.typography.titleLarge, color = p.primary)
                Text("نام درس، تعداد واحد و نمره از ۲۰ را وارد کن؛ معدل وزنی به‌صورت زنده محاسبه می‌شود.", color = Color(0xFF94A3B8), fontSize = 13.sp)
                Spacer(Modifier.height(10.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                    StatBox(faDigits(String.format(Locale.US, "%.2f", gpa)), "معدل وزنی")
                    StatBox(faNum(totalUnits.toInt()), "مجموع واحدها")
                    StatBox(when { gpa >= 17 -> "عالی 🌟"; gpa >= 14 -> "خوب 👍"; gpa >= 10 -> "قبول ✅"; totalUnits > 0 -> "نیاز به تلاش 💪"; else -> "—" }, "وضعیت")
                }
            }
        }
        items(courses.indices.toList()) { i ->
            NeonCard(Modifier.fillMaxWidth()) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    OutlinedTextField(courses[i].name, { v -> courses = courses.mapIndexed { j, c -> if (j == i) c.copy(name = v) else c } },
                        label = { Text("نام درس") }, singleLine = true, modifier = Modifier.weight(2f), shape = RoundedCornerShape(10.dp))
                    OutlinedTextField(courses[i].units, { v -> courses = courses.mapIndexed { j, c -> if (j == i) c.copy(units = v) else c } },
                        label = { Text("واحد") }, singleLine = true, modifier = Modifier.weight(1f), shape = RoundedCornerShape(10.dp))
                    OutlinedTextField(courses[i].grade, { v -> courses = courses.mapIndexed { j, c -> if (j == i) c.copy(grade = v) else c } },
                        label = { Text("نمره") }, singleLine = true, modifier = Modifier.weight(1f), shape = RoundedCornerShape(10.dp))
                    TextButton(onClick = { courses = courses.filterIndexed { j, _ -> j != i } }) { Text("🗑️") }
                }
            }
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                NeonButton("افزودن درس ➕", Modifier.weight(1f)) { courses = courses + Course("", "3", "") }
                GhostButton("پاک کردن همه", Modifier.weight(1f)) { courses = listOf(Course("", "3", "")) }
            }
        }
    }
}
