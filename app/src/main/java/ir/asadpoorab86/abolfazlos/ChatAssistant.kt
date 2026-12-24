package ir.asadpoorab86.abolfazlos

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

data class ChatMsg(val from: String, val text: String, val time: String, val mine: Boolean)

fun assistantReply(text: String): Pair<String, Screen?> {
    val t = text.lowercase()
    fun has(vararg keys: String) = keys.any { t.contains(it) }
    return when {
        has("گیم‌روم", "گیم روم", "gameroom", "game room", "بازی") && !has("مار") ->
            "گیم‌روم سایبری با پنج بازی و سیستم امتیاز و سطح بازیکن آماده است 🎮 می‌برمت آنجا." to Screen.GAMEROOM
        has("مار", "snake", "آرکید") -> "مینی‌گیم مار سایبری آماده است 🐍 رکوردت را بشکن!" to Screen.SNAKE
        has("مهارت", "توانایی", "چی بلد", "skill") ->
            "مهارت‌های اصلی ابوالفضل:\n• HTML5 ‏(۹۲٪) و CSS3 و معماری رابط کاربری ‏(۹۰٪)\n• Python برای الگوریتم و پردازش داده ‏(۸۴٪)\n• C++ برای ساختمان داده و الگوریتم‌های سریع ‏(۸۰٪)\nالان می‌برمت به بخش مهارت‌ها." to Screen.SKILLS
        has("پروژه", "نمونه کار", "project") ->
            "سه پروژه منتخب:\n۱. پورتفولیوی تعاملی با ترمینال زنده و رادار نقشه\n۲. الگوریتم‌ها و ساختمان داده با Python و C++\n۳. سامانه جمع‌آوری مشخصات دانشجویان\nبخش پروژه‌ها را نشان می‌دهم." to Screen.PROJECTS
        has("دسکتاپ", "desktop") -> "حالت دسکتاپ Abolfazl.os با پنجره‌ها و برنامه‌هایش را باز می‌کنم 🖥️" to Screen.DESKTOP
        has("ترمینال", "terminal", "دستور") -> "ترمینال تعاملی را باز می‌کنم؛ آنجا help بزن 💻" to Screen.TERMINAL
        has("پومودورو", "ابزار", "جعبه", "معدل", "رمزساز", "تایپ") -> "جعبه‌ابزار دانشجویی شامل پومودورو، رمزساز، تست تایپ و محاسبه معدل است 🧰" to Screen.TOOLS
        has("نقشه", "لوکیشن", "موقعیت", "مشهد", "سیلیکون") -> "رادار موقعیت را باز می‌کنم 📡 ایستگاه‌ها: سیلیکون ولی، مشهد، توکیو و زوریخ." to Screen.MAP
        has("فرم", "ثبت اطلاعات", "دانشجو") -> "فرم اطلاعات دانشجو را باز می‌کنم 📝 اطلاعات فقط روی گوشی ذخیره می‌شود." to Screen.FORM
        has("چت", "پیام‌رسان", "پیام رسان") -> "پیام‌رسان Abolfazl.os را باز می‌کنم 💬" to Screen.CHAT
        has("تم", "رنگ", "طلایی", "بنفش", "فیروزه", "ماتریکس") -> "چهار تم نئونی داریم: فیروزه‌ای سایبری، طلایی سلطنتی، بنفش نئونی و سبز ماتریکس 🎨 از تنظیمات عوضش کن." to Screen.SETTINGS
        has("تحصیل", "دانشگاه", "حکیم طوس", "ورودی") ->
            "ابوالفضل دانشجوی کاردانی کامپیوتر در موسسه آموزش عالی حکیم طوس است و سال ۱۴۰۴ وارد دانشگاه شده 🎓" to null
        has("کی هست", "ابوالفضل", "درباره", "معرفی") ->
            "ابوالفضل چرخ‌تاب اسدپور، دانشجوی کاردانی کامپیوتر در موسسه آموزش عالی حکیم طوس و UI/UX Architect؛ علاقه‌مند به توسعه وب، Python و C++." to Screen.HOME
        has("ساعت", "تاریخ", "امروز") -> "الان ساعت ${SimpleDateFormat("HH:mm", Locale.US).format(Date())} است ⏰" to null
        has("سلام", "درود", "هی") -> "سلام! خوش آمدی به Abolfazl.os 👋 دوست داری اول مهارت‌ها را ببینی یا پروژه‌ها را؟" to null
        has("خداحافظ", "بای") -> "خداحافظ! هر وقت برگشتی، من اینجام 👋" to null
        has("کمک", "help", "چیکار", "چه کار") ->
            "می‌توانم:\n• درباره ابوالفضل، مهارت‌ها، تحصیل و پروژه‌ها بگویم\n• در بخش‌های اپ جابه‌جایت کنم\n• حالت دسکتاپ و برنامه‌هایش را باز کنم\n• درباره تم‌ها راهنمایی کنم\nمثلاً بپرس: «پروژه‌ها رو نشون بده»" to null
        else -> "این را هنوز بلد نیستم 🤔 ولی می‌توانی درباره مهارت‌ها، پروژه‌ها، تحصیل و گالری بپرسی. برای دیدن همه توانایی‌ها بنویس «کمک»." to null
    }
}

@Composable
fun ChatScreen() {
    val p = LocalPalette.current
    var name by remember { mutableStateOf(Prefs.getString("chat_name")) }
    var nameInput by remember { mutableStateOf("") }
    var input by remember { mutableStateOf("") }
    var typing by remember { mutableStateOf(false) }
    var messages by remember {
        val saved = Prefs.getString("chat_msgs")
        mutableStateOf(
            if (saved.isBlank()) listOf(ChatMsg("دستیار Abolfazl.os 🤖", "سلام! به پیام‌رسان Abolfazl.os خوش آمدی 💬 اینجا می‌توانی با دستیار هوشمند چت کنی؛ پیام‌هایت روی همین گوشی ذخیره می‌شود.", "", false))
            else saved.split("\n").mapNotNull { line ->
                val parts = line.split("|", limit = 4)
                if (parts.size == 4) ChatMsg(parts[0], parts[1], parts[2], parts[3] == "1") else null
            }
        )
    }
    val listState = rememberLazyListState()
    LaunchedEffect(messages.size, typing) { if (messages.isNotEmpty()) listState.animateScrollToItem(messages.lastIndex) }
    fun save() {
        Prefs.putString("chat_msgs", messages.joinToString("\n") { "${it.from}|${it.text.replace("\n", " ")}|${it.time}|${if (it.mine) 1 else 0}" })
    }
    val scope = rememberCoroutineScope()
    fun send(text: String) {
        if (text.isBlank()) return
        val time = SimpleDateFormat("HH:mm", Locale.US).format(Date())
        messages = messages + ChatMsg(name.ifBlank { "من" }, text, time, true); save(); input = ""
        typing = true
        scope.launch {
            delay(900)
            val (reply, _) = assistantReply(text)
            messages = messages + ChatMsg("دستیار Abolfazl.os 🤖", reply, SimpleDateFormat("HH:mm", Locale.US).format(Date()), false)
            typing = false; save()
        }
    }
    var mode by remember { mutableStateOf("p2p") }
    Column(Modifier.fillMaxSize().padding(16.dp)) {
        SectionTitle("💬", "پیام‌رسان Abolfazl.os", "چت واقعی P2P با شناسه ABOL-XXXX (سازگار با سایت) + دستیار هوشمند")
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(bottom = 10.dp)) {
            NeonChip("🔐 چت واقعی P2P", mode == "p2p") { mode = "p2p" }
            NeonChip("🤖 دستیار هوشمند", mode == "bot") { mode = "bot" }
        }
        if (mode == "p2p") { PeerChatPanel(name, { name = it }); return@Column }
        if (name.isBlank()) {
            NeonCard(Modifier.fillMaxWidth()) {
                Text("01 // YOUR IDENTITY — نام نمایشی‌ات را ثبت کن", fontWeight = FontWeight.Bold, color = p.primary)
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    OutlinedTextField(nameInput, { nameInput = it }, label = { Text("نام شما") }, singleLine = true, modifier = Modifier.weight(1f), shape = RoundedCornerShape(12.dp))
                    NeonButton("ثبت") { if (nameInput.isNotBlank()) { name = nameInput; Prefs.putString("chat_name", name) } }
                }
            }
            Spacer(Modifier.height(10.dp))
        } else {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("👤 $name • 🌐 اتاق عمومی Abolfazl.os", fontWeight = FontWeight.Bold, color = p.primary, fontSize = 13.sp)
                TextButton(onClick = { messages = emptyList(); Prefs.putString("chat_msgs", "") }) { Text("پاک کردن چت 🗑️", color = Color(0xFFF87171)) }
            }
        }
        Box(Modifier.weight(1f).fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(Color(0xFF030712)).padding(12.dp)) {
            LazyColumn(state = listState, verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(messages) { m ->
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = if (m.mine) Arrangement.Start else Arrangement.End) {
                        Column(
                            Modifier.widthIn(max = 300.dp).clip(RoundedCornerShape(16.dp))
                                .background(if (m.mine) p.primary.copy(alpha = .22f) else p.card)
                                .border(1.dp, (if (m.mine) p.primary else p.secondary).copy(alpha = .5f), RoundedCornerShape(16.dp))
                                .padding(12.dp)
                        ) {
                            Text(m.from, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = if (m.mine) p.primary else p.secondary)
                            Text(m.text, color = Color(0xFFE2E8F0))
                            if (m.time.isNotEmpty()) Text(faDigits(m.time), fontSize = 10.sp, color = Color(0xFF64748B))
                        }
                    }
                }
                if (typing) item { Text("دستیار در حال نوشتن است... ✍️", color = Color(0xFF94A3B8), fontSize = 12.sp) }
            }
        }
        Spacer(Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            listOf("👋", "🚀", "🔥", "💻", "😂", "❤️", "👍", "🎯").forEach { e ->
                TextButton(onClick = { input += e }, contentPadding = PaddingValues(4.dp)) { Text(e, fontSize = 19.sp) }
            }
        }
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(input, { input = it }, placeholder = { Text("پیامت را بنویس...") }, modifier = Modifier.weight(1f), shape = RoundedCornerShape(14.dp), maxLines = 3)
            NeonButton("ارسال ➤") { send(input) }
        }
    }
}

@Composable
fun AssistantScreen(onNavigate: (Screen) -> Unit, onTheme: (Int) -> Unit) {
    val p = LocalPalette.current
    var input by remember { mutableStateOf("") }
    var messages by remember {
        mutableStateOf(listOf("bot" to "سلام! من دستیار Abolfazl.os هستم 🤖\nمی‌توانم درباره ابوالفضل، مهارت‌ها و پروژه‌هایش راهنمایی کنم، در اپ جابه‌جایت کنم یا تم را عوض کنم.\nاز من بپرس یا یکی از گزینه‌های زیر را انتخاب کن."))
    }
    val quick = listOf("مهارت‌ها چیه؟", "پروژه‌ها رو نشون بده", "حالت دسکتاپ", "پومودورو", "جعبه‌ابزار", "تم طلایی", "گیم‌روم", "کمک")
    fun ask(q: String) {
        if (q.isBlank()) return
        messages = messages + ("me" to q)
        if (q.contains("تم طلایی")) { onTheme(1); messages = messages + ("bot" to "تم طلایی سلطنتی فعال شد ✨"); return }
        if (q.contains("تم بنفش")) { onTheme(2); messages = messages + ("bot" to "تم بنفش نئونی فعال شد 💜"); return }
        if (q.contains("تم فیروزه")) { onTheme(0); messages = messages + ("bot" to "تم فیروزه‌ای سایبری فعال شد 🩵"); return }
        if (q.contains("تم ماتریکس") || q.contains("تم سبز")) { onTheme(3); messages = messages + ("bot" to "تم سبز ماتریکس فعال شد 🟢"); return }
        val (reply, target) = assistantReply(q)
        messages = messages + ("bot" to reply)
        if (target != null) onNavigate(target)
    }
    Column(Modifier.fillMaxSize().padding(16.dp)) {
        SectionTitle("🤖", "دستیار هوشمند Abolfazl.os", "● آنلاین؛ راهنمای بخش‌های اپ")
        Box(Modifier.weight(1f).fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(Color(0xFF030712)).padding(12.dp)) {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(messages) { (who, text) ->
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = if (who == "me") Arrangement.Start else Arrangement.End) {
                        Box(Modifier.widthIn(max = 300.dp).clip(RoundedCornerShape(16.dp))
                            .background(if (who == "me") p.primary.copy(alpha = .22f) else p.card)
                            .border(1.dp, p.primary.copy(alpha = .4f), RoundedCornerShape(16.dp)).padding(12.dp)) {
                            Text(text, color = Color(0xFFE2E8F0))
                        }
                    }
                }
            }
        }
        Spacer(Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.padding(bottom = 8.dp)) {
            quick.take(4).forEach { q -> NeonChip(q, false) { ask(q) } }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.padding(bottom = 8.dp)) {
            quick.drop(4).forEach { q -> NeonChip(q, false) { ask(q) } }
        }
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(input, { input = it }, placeholder = { Text("از دستیار بپرس...") }, singleLine = true, modifier = Modifier.weight(1f), shape = RoundedCornerShape(14.dp))
            NeonButton("بپرس ➤") { ask(input); input = "" }
        }
    }
}

@Composable
fun TourDialog(onClose: () -> Unit, onNavigate: (Screen) -> Unit) {
    val p = LocalPalette.current
    val steps = listOf(
        Triple("🏠 خوش آمدی به Abolfazl.os", "این اپلیکیشن نیتیو اندروید پورتفولیوی ابوالفضل چرخ‌تاب، دانشجوی کاردانی کامپیوتر موسسه آموزش عالی حکیم طوس است.", Screen.HOME),
        Triple("💻 ترمینال تعاملی", "با دستورهایی مثل help و neofetch و skills با سیستم حرف بزن.", Screen.TERMINAL),
        Triple("⚡ مهارت‌ها", "HTML5 و CSS3 و Python و C++ با درصد تسلط و فیلتر دسته‌بندی.", Screen.SKILLS),
        Triple("📂 پروژه‌ها", "سه پروژه منتخب با جزئیات معماری و تکنولوژی‌ها.", Screen.PROJECTS),
        Triple("📡 رادار موقعیت", "نقشه تعاملی با ایستگاه‌های سیلیکون ولی، مشهد، توکیو و زوریخ.", Screen.MAP),
        Triple("🐍 مینی‌گیم مار", "مار سایبری با سه سطح سرعت و ثبت رکورد.", Screen.SNAKE),
        Triple("🧰 جعبه‌ابزار دانشجویی", "پومودورو، رمزساز امن، تست تایپ فارسی و محاسبه معدل.", Screen.TOOLS),
        Triple("🖥️ حالت دسکتاپ و گیم‌روم", "دسکتاپ کامل با پنجره و برنامه، و گیم‌روم سایبری با پنج بازی امتیازی. از منوی پایین هم به همه‌جا می‌رسی!", Screen.DESKTOP)
    )
    var step by remember { mutableIntStateOf(0) }
    AlertDialog(
        onDismissRequest = onClose,
        containerColor = p.card,
        title = { Text("🎓 تور راهنمای سایت — قدم ${faNum(step + 1)} از ${faNum(steps.size)}", color = p.primary, fontWeight = FontWeight.Bold) },
        text = {
            Column {
                LinearProgressIndicator(progress = { (step + 1f) / steps.size }, modifier = Modifier.fillMaxWidth(), color = p.primary)
                Spacer(Modifier.height(14.dp))
                Text(steps[step].first, style = MaterialTheme.typography.titleLarge, color = Color.White)
                Spacer(Modifier.height(6.dp))
                Text(steps[step].second, color = Color(0xFFCBD5E1))
            }
        },
        confirmButton = {
            if (step < steps.lastIndex) NeonButton("بعدی ←") { step++ }
            else NeonButton("شروع کاوش 🚀") { onNavigate(Screen.HOME) }
        },
        dismissButton = {
            Row {
                if (step > 0) TextButton(onClick = { step-- }) { Text("قبلی") }
                TextButton(onClick = { onNavigate(steps[step].third) }) { Text("برو به این بخش") }
                TextButton(onClick = onClose) { Text("رد کردن تور") }
            }
        }
    )
}

@Composable
fun SettingsScreen(themeIdx: Int, onTheme: (Int) -> Unit) {
    val p = LocalPalette.current
    var sound by remember { mutableStateOf(Prefs.getBool("sound", true)) }
    var vibrate by remember { mutableStateOf(Prefs.getBool("vibrate", true)) }
    var notifications by remember { mutableStateOf(Prefs.getBool("notifications", true)) }
    var fx by remember { mutableStateOf(Prefs.getBool("fx", true)) }
    var biometric by remember { mutableStateOf(Prefs.getBool("biometric_lock", false)) }
    var rememberSession by remember { mutableStateOf(Prefs.getBool("remember_session", false)) }
    val context = androidx.compose.ui.platform.LocalContext.current
    val scope = rememberCoroutineScope()
    var updateMsg by remember { mutableStateOf("") }
    LazyColumn(Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item { SectionTitle("🎨", "تم‌ها و تنظیمات", "ظاهر Abolfazl.os را به سلیقه خودت دربیاور") }
        items(Palettes.indices.toList()) { i ->
            val pal = Palettes[i]
            NeonCard(Modifier.fillMaxWidth(), onClick = { onTheme(i) }) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        listOf(pal.primary, pal.secondary, pal.accent).forEach { c ->
                            Box(Modifier.size(26.dp).clip(RoundedCornerShape(8.dp)).background(c))
                        }
                    }
                    Spacer(Modifier.width(14.dp))
                    Text(pal.name, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                    if (i == themeIdx) Text("✅ فعال", color = Color(0xFF4ADE80), fontWeight = FontWeight.Bold)
                }
            }
        }
        item {
            NeonCard(Modifier.fillMaxWidth()) {
                SettingRow("🔊 صدای پیام و رویدادها", sound) { sound = it; Prefs.putBool("sound", it); if (it) Feedback.play(context) }
                SettingRow("📳 ویبره پیام و رویدادها", vibrate) { vibrate = it; Prefs.putBool("vibrate", it); if (it) Feedback.play(context) }
                SettingRow("🔔 نوتیفیکیشن پیام‌های P2P", notifications) { notifications = it; Prefs.putBool("notifications", it) }
                SettingRow("✨ افکت‌های نئونی و انیمیشن", fx) { fx = it; Prefs.putBool("fx", it) }
                SettingRow("🔐 قفل اثرانگشت / رمز گوشی هنگام ورود", biometric) { biometric = it; Prefs.putBool("biometric_lock", it) }
                SettingRow("💾 به خاطر سپردن ورود", rememberSession) { rememberSession = it; Prefs.putBool("remember_session", it) }
            }
        }
        item {
            NeonCard(Modifier.fillMaxWidth()) {
                Text("🔗 اشتراک‌گذاری و آپدیت", style = MaterialTheme.typography.titleLarge, color = p.primary)
                Spacer(Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    NeonButton("اشتراک اپ 📤", Modifier.weight(1f)) {
                        shareText(context, "اپلیکیشن Abolfazl.os ابوالفضل چرخ‌تاب رو از گیت‌هاب دانلود کن: https://github.com/asadpoorab86/abolfazl-os-android/releases")
                    }
                    GhostButton("اشتراک سایت 🌐", Modifier.weight(1f)) {
                        shareText(context, "سایت Abolfazl.os: https://asadpoorab86.github.io")
                    }
                }
                Spacer(Modifier.height(10.dp))
                NeonButton("بررسی آپدیت از گیت‌هاب 🔄", Modifier.fillMaxWidth()) {
                    updateMsg = "در حال بررسی..."
                    scope.launch { updateMsg = checkForUpdate() }
                }
                if (updateMsg.isNotEmpty()) Text(updateMsg, color = Color(0xFFCBD5E1), modifier = Modifier.padding(top = 8.dp))
            }
        }
        item {
            NeonCard(Modifier.fillMaxWidth()) {
                Text("ℹ️ درباره اپلیکیشن", style = MaterialTheme.typography.titleLarge, color = p.primary)
                Text("Abolfazl.os Android نسخه ۱.۰ — اپلیکیشن نیتیو با Kotlin و Jetpack Compose؛ نسخه موبایل پورتفولیوی ابوالفضل چرخ‌تاب اسدپور، دانشجوی کاردانی کامپیوتر موسسه آموزش عالی حکیم طوس (ورودی ۱۴۰۴).", color = Color(0xFFCBD5E1))
            }
        }
    }
}

@Composable
fun SettingRow(label: String, value: Boolean, onChange: (Boolean) -> Unit) {
    Row(Modifier.fillMaxWidth().padding(vertical = 6.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
        Text(label, fontWeight = FontWeight.Bold)
        Switch(value, onChange)
    }
}

@Composable
fun PeerChatPanel(name: String, onName: (String) -> Unit) {
    val p = LocalPalette.current
    val context = androidx.compose.ui.platform.LocalContext.current
    val peer = remember { PeerChat(context.applicationContext) }
    var target by remember { mutableStateOf("") }
    var input by remember { mutableStateOf("") }
    var nameInput by remember { mutableStateOf(name) }
    val listState = rememberLazyListState()
    LaunchedEffect(peer.messages.size, peer.typing) {
        if (peer.messages.isNotEmpty()) listState.animateScrollToItem(peer.messages.lastIndex)
    }
    DisposableEffect(Unit) { onDispose { /* اتصال با خروج از صفحه حفظ می‌شود تا پیام‌ها برسند */ } }
    Column(Modifier.fillMaxSize()) {
        NeonCard(Modifier.fillMaxWidth()) {
            if (name.isBlank()) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    OutlinedTextField(nameInput, { nameInput = it }, label = { Text("نام نمایشی شما") }, singleLine = true, modifier = Modifier.weight(1f), shape = RoundedCornerShape(12.dp))
                    NeonButton("ثبت") { if (nameInput.isNotBlank()) { onName(nameInput); Prefs.putString("chat_name", nameInput) } }
                }
                Spacer(Modifier.height(8.dp))
            }
            Text("02 // DIRECT P2P NODE — شناسه اختصاصی شما:", fontSize = 12.sp, color = Color(0xFF94A3B8))
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(peer.myId, fontSize = 26.sp, fontWeight = FontWeight.Bold, color = p.primary, modifier = Modifier.weight(1f))
                GhostButton("کپی شناسه 📋") {
                    val cm = context.getSystemService(android.content.Context.CLIPBOARD_SERVICE) as android.content.ClipboardManager
                    cm.setPrimaryClip(android.content.ClipData.newPlainText("peer-id", peer.myId))
                }
                GhostButton("اشتراک دعوت 🔗") {
                    shareText(context, "بیا توی پیام‌رسان Abolfazl.os با هم چت کنیم! شناسه من: ${peer.myId} — یا از سایت: https://asadpoorab86.github.io/chat.html?connect=${peer.myId}")
                }
            }
            Spacer(Modifier.height(6.dp))
            Text(peer.status, color = if (peer.status.contains("آنلاین")) Color(0xFF4ADE80) else Color(0xFF94A3B8), fontSize = 13.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                NeonButton("شروع شبکه P2P 🌐", Modifier.weight(1f)) { peer.start() }
                GhostButton("قطع اتصال", Modifier.weight(1f)) { peer.stop() }
            }
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                OutlinedTextField(target, { target = it }, label = { Text("شناسه طرف مقابل (ABOL-XXXX)") }, singleLine = true, modifier = Modifier.weight(1f), shape = RoundedCornerShape(12.dp))
                NeonButton("اتصال 🔐") { peer.connectTo(target) }
            }
            Text("طرف مقابل می‌تواند اپ اندروید یا چت سایت (chat.html) باشد؛ شناسه‌اش را بگیر و اینجا وارد کن، یا شناسه خودت را برایش بفرست تا او وصل شود.", fontSize = 11.sp, color = Color(0xFF64748B), modifier = Modifier.padding(top = 6.dp))
        }
        Spacer(Modifier.height(10.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text(if (peer.connectedPeer != null) "🔐 متصل به ${peer.peerName.ifBlank { peer.connectedPeer!! }}" else "🌐 هنوز به کسی وصل نیستی", fontWeight = FontWeight.Bold, color = p.primary, fontSize = 13.sp)
            TextButton(onClick = { peer.clearMessages() }) { Text("پاک کردن چت 🗑️", color = Color(0xFFF87171)) }
        }
        Box(Modifier.weight(1f).fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(Color(0xFF030712)).padding(12.dp)) {
            LazyColumn(state = listState, verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(peer.messages) { m ->
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = if (m.mine) Arrangement.Start else Arrangement.End) {
                        Column(
                            Modifier.widthIn(max = 300.dp).clip(RoundedCornerShape(16.dp))
                                .background(if (m.mine) p.primary.copy(alpha = .22f) else p.card)
                                .border(1.dp, (if (m.mine) p.primary else p.secondary).copy(alpha = .5f), RoundedCornerShape(16.dp))
                                .padding(12.dp)
                        ) {
                            Text(m.from, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = if (m.mine) p.primary else p.secondary)
                            Text(m.text, color = Color(0xFFE2E8F0))
                            if (m.time.isNotEmpty()) Text(faDigits(m.time), fontSize = 10.sp, color = Color(0xFF64748B))
                        }
                    }
                }
                if (peer.typing) item { Text("طرف مقابل در حال نوشتن است... ✍️", color = Color(0xFF94A3B8), fontSize = 12.sp) }
            }
        }
        Spacer(Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            listOf("👋", "🚀", "🔥", "💻", "😂", "❤️", "👍", "🎯").forEach { e ->
                TextButton(onClick = { input += e }, contentPadding = PaddingValues(4.dp)) { Text(e, fontSize = 19.sp) }
            }
        }
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(input, { input = it; if (it.isNotEmpty()) peer.sendTyping() },
                placeholder = { Text("پیامت را بنویس...") }, modifier = Modifier.weight(1f), shape = RoundedCornerShape(14.dp), maxLines = 3)
            NeonButton("ارسال ➤") { peer.sendMessage(input); input = "" }
        }
    }
}
