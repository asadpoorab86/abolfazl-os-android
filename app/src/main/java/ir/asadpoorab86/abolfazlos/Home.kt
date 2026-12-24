package ir.asadpoorab86.abolfazlos

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun HomeScreen(go: (Screen) -> Unit) {
    val p = LocalPalette.current
    var lightbox by remember { mutableStateOf<Int?>(null) }
    var clock by remember { mutableStateOf("") }
    LaunchedEffect(Unit) {
        while (true) { clock = SimpleDateFormat("HH:mm:ss", Locale.US).format(Date()); kotlinx.coroutines.delay(1000) }
    }
    LazyColumn(Modifier.fillMaxSize().padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        item {
            Spacer(Modifier.height(6.dp))
            NeonCard(Modifier.fillMaxWidth()) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Image(painterResource(R.drawable.profile), null, Modifier.size(86.dp).clip(CircleShape).border(2.dp, p.primary, CircleShape), contentScale = ContentScale.Crop)
                    Spacer(Modifier.width(14.dp))
                    Column(Modifier.weight(1f)) {
                        Text("موسسه آموزش عالی حکیم طوس • مهندسی کامپیوتر", fontSize = 11.sp, color = p.secondary)
                        Text("سلام، من ابوالفضل چرخ‌تاب هستم؛\nدانشجوی کاردانی کامپیوتر", style = MaterialTheme.typography.titleLarge, color = Color.White)
                    }
                }
                Spacer(Modifier.height(10.dp))
                Text("خلق رابط‌های کاربری نسل جدید با ترکیب معماری مهندسی، تایپوگرافی دقیق و الگوریتم‌های بهینه. علاقه‌مند به دنیای توسعه وب، پایتون و ساخت تجربه‌های دیجیتال ماندگار.", color = Color(0xFFCBD5E1), fontSize = 14.sp)
                Spacer(Modifier.height(12.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    NeonButton("کاوش در پروژه‌ها 🚀", Modifier.weight(1f)) { go(Screen.PROJECTS) }
                    GhostButton("رادار موقعیت 📡", Modifier.weight(1f)) { go(Screen.MAP) }
                }
                Spacer(Modifier.height(14.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                    StatBox("۴", "تکنولوژی تخصصی"); StatBox("۱۴۰۴", "سال ورود به دانشگاه"); StatBox("۶۰", "موتور گرافیکی روان")
                }
                Spacer(Modifier.height(10.dp))
                Text("UI/UX Architect  •  <HTML5 • CSS3 • JS />  •  Python & C++", fontSize = 12.sp, color = p.accent, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
            }
        }
        item {
            SectionTitle("🖼️", "گالری تصاویر و مستندات", "01 // VISUAL ARCHIVE — برای بزرگ‌نمایی روی تصویر کلیک کنید")
            LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                items(GalleryItems.indices.toList()) { i ->
                    val (res, title, desc) = GalleryItems[i]
                    NeonCard(Modifier.width(240.dp), onClick = { lightbox = i }) {
                        Image(painterResource(res), title, Modifier.fillMaxWidth().height(135.dp).clip(RoundedCornerShape(12.dp)), contentScale = ContentScale.Crop)
                        Spacer(Modifier.height(8.dp))
                        Text("ARCHIVE 0${i + 1} / 04", fontSize = 10.sp, color = p.secondary)
                        Text(title, fontWeight = FontWeight.Bold)
                        Text(desc, fontSize = 12.sp, color = Color(0xFF94A3B8))
                    }
                }
            }
        }
        item {
            SectionTitle("👤", "درباره من", "02 // IDENTITY — مسیر من در دنیای مهندسی نرم‌افزار")
            NeonCard(Modifier.fillMaxWidth()) {
                Text("من ابوالفضل چرخ‌تاب هستم؛ دانشجوی کاردانی کامپیوتر در موسسه آموزش عالی حکیم طوس. هدف من تبدیل ایده‌های ذهنی به محصولات نرم‌افزاری دقیق، سریع و چشم‌نواز است.", color = Color(0xFFE2E8F0))
                Spacer(Modifier.height(8.dp))
                Text("در کنار یادگیری عمیق الگوریتم‌ها و ساختار داده‌ها با Python و C++، تمرکز ویژه‌ای بر استانداردهای مدرن طراحی رابط کاربری (UI/UX) و معماری وب دارم.", color = Color(0xFFCBD5E1))
                Spacer(Modifier.height(12.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Column { Text("ایران • مشهد (موسسه حکیم طوس)", fontSize = 12.sp, color = Color(0xFF94A3B8)); Text("STATUS: ONLINE & BUILDING", fontSize = 11.sp, color = Color(0xFF4ADE80)) }
                    Text(faDigits(clock), fontSize = 20.sp, fontWeight = FontWeight.Bold, color = p.primary)
                }
                Spacer(Modifier.height(12.dp))
                NeonButton("باز کردن ترمینال تعاملی 💻", Modifier.fillMaxWidth()) { go(Screen.TERMINAL) }
            }
        }
        item {
            SectionTitle("🎓", "سوابق تحصیلی", "04 // ACADEMIC PATH")
            NeonCard(Modifier.fillMaxWidth()) {
                EduRow("۱۴۰۴ - اکنون", "در حال تحصیل", "کاردانی کامپیوتر", "موسسه آموزش عالی حکیم طوس — تمرکز ویژه بر مهندسی نرم‌افزار، طراحی وب مدرن و مبانی الگوریتم")
                HorizontalDivider(Modifier.padding(vertical = 10.dp), color = p.primary.copy(alpha = .25f))
                EduRow("۱۴۰۱ - ۱۴۰۴", "فارغ‌التحصیل", "دوره متوسطه دوم", "اتمام موفق دوره متوسطه و آغاز فعالیت تخصصی در حوزه برنامه‌نویسی و فناوری اطلاعات")
            }
        }
        item {
            SectionTitle("🧭", "دسترسی سریع به بخش‌های سیستم", "همه آپشن‌های Abolfazl.os در یک نگاه")
            val quick = listOf(
                Triple("💻", "ترمینال", Screen.TERMINAL), Triple("⚡", "مهارت‌ها", Screen.SKILLS),
                Triple("📂", "پروژه‌ها", Screen.PROJECTS), Triple("📡", "رادار نقشه", Screen.MAP),
                Triple("🐍", "مار سایبری", Screen.SNAKE), Triple("🧰", "جعبه‌ابزار", Screen.TOOLS),
                Triple("🎮", "گیم‌روم", Screen.GAMEROOM), Triple("💬", "پیام‌رسان", Screen.CHAT),
                Triple("🖥️", "حالت دسکتاپ", Screen.DESKTOP), Triple("🤖", "دستیار", Screen.ASSISTANT),
                Triple("📝", "فرم دانشجو", Screen.FORM), Triple("🎨", "تم‌ها", Screen.SETTINGS)
            )
            quick.chunked(4).forEach { row ->
                Row(Modifier.fillMaxWidth().padding(vertical = 4.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    row.forEach { (icon, label, s) ->
                        NeonCard(Modifier.weight(1f), onClick = { go(s) }) {
                            Text(icon, fontSize = 24.sp, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
                            Text(label, fontSize = 12.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
                        }
                    }
                }
            }
            Spacer(Modifier.height(8.dp))
            Text("تمامی حقوق این اپلیکیشن متعلق به ابوالفضل چرخ‌تاب است. • Abolfazl.os Android • Kotlin + Jetpack Compose", fontSize = 11.sp, color = Color(0xFF64748B), textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
            Spacer(Modifier.height(16.dp))
        }
    }
    lightbox?.let { i ->
        val (res, title, desc) = GalleryItems[i]
        Dialog(onDismissRequest = { lightbox = null }) {
            NeonCard(Modifier.fillMaxWidth()) {
                Image(painterResource(res), title, Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)), contentScale = ContentScale.FillWidth)
                Spacer(Modifier.height(10.dp))
                Text(title, style = MaterialTheme.typography.titleLarge, color = p.primary)
                Text(desc, color = Color(0xFFCBD5E1))
                Spacer(Modifier.height(12.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    GhostButton("قبلی", Modifier.weight(1f)) { lightbox = (i + GalleryItems.size - 1) % GalleryItems.size }
                    GhostButton("بعدی", Modifier.weight(1f)) { lightbox = (i + 1) % GalleryItems.size }
                    NeonButton("بستن ✕", Modifier.weight(1f)) { lightbox = null }
                }
            }
        }
    }
}

@Composable
fun StatBox(value: String, label: String) {
    val p = LocalPalette.current
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value, fontSize = 24.sp, fontWeight = FontWeight.Bold, color = p.primary)
        Text(label, fontSize = 11.sp, color = Color(0xFF94A3B8))
    }
}

@Composable
fun EduRow(years: String, status: String, title: String, desc: String) {
    val p = LocalPalette.current
    Column {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(years, color = p.secondary, fontWeight = FontWeight.Bold, fontSize = 13.sp)
            Text(status, color = Color(0xFF4ADE80), fontSize = 12.sp)
        }
        Text(title, fontWeight = FontWeight.Bold, fontSize = 16.sp)
        Text(desc, color = Color(0xFF94A3B8), fontSize = 13.sp)
    }
}

@Composable
fun MenuScreen(go: (Screen) -> Unit) {
    val items = listOf(
        Triple("🏠", "خانه و گالری", Screen.HOME), Triple("💻", "ترمینال تعاملی", Screen.TERMINAL),
        Triple("⚡", "مهارت‌ها و تکنولوژی‌ها", Screen.SKILLS), Triple("📂", "پروژه‌های منتخب", Screen.PROJECTS),
        Triple("📡", "رادار موقعیت و نقشه", Screen.MAP), Triple("🐍", "مینی‌گیم مار سایبری", Screen.SNAKE),
        Triple("🧰", "جعبه‌ابزار دانشجویی", Screen.TOOLS), Triple("📝", "فرم اطلاعات دانشجو", Screen.FORM),
        Triple("🎮", "گیم‌روم سایبری", Screen.GAMEROOM), Triple("💬", "پیام‌رسان", Screen.CHAT),
        Triple("🖥️", "حالت دسکتاپ Abolfazl.os", Screen.DESKTOP), Triple("🤖", "دستیار هوشمند", Screen.ASSISTANT),
        Triple("🎨", "تم‌ها و تنظیمات", Screen.SETTINGS)
    )
    LazyColumn(Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        item { SectionTitle("☰", "منوی سیستم", "ABOLFAZL.OS // ALL MODULES") }
        items(items) { (icon, label, s) ->
            NeonCard(Modifier.fillMaxWidth(), onClick = { go(s) }) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(icon, fontSize = 24.sp); Spacer(Modifier.width(14.dp))
                    Text(label, fontWeight = FontWeight.Bold, fontSize = 16.sp, modifier = Modifier.weight(1f))
                    Text("←", color = LocalPalette.current.primary, fontSize = 18.sp)
                }
            }
        }
    }
}

@Composable
fun SkillsScreen() {
    val p = LocalPalette.current
    var filter by remember { mutableStateOf("all") }
    val shown = Skills.filter { filter == "all" || it.category == filter }
    LazyColumn(Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item {
            SectionTitle("⚡", "مهارت‌ها و تکنولوژی‌ها", "03 // TECHNICAL MATRIX — تسلط فنی در طراحی رابط کاربری و برنامه‌نویسی ساخت‌یافته")
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                NeonChip("همه مهارت‌ها", filter == "all") { filter = "all" }
                NeonChip("توسعه وب (Frontend)", filter == "web") { filter = "web" }
                NeonChip("برنامه‌نویسی هسته", filter == "core") { filter = "core" }
            }
        }
        items(shown) { skill ->
            var animate by remember(skill.name) { mutableStateOf(false) }
            LaunchedEffect(skill.name) { animate = true }
            val prog by animateFloatAsState(if (animate) skill.percent / 100f else 0f, tween(900), label = "prog")
            NeonCard(Modifier.fillMaxWidth()) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.size(52.dp).clip(RoundedCornerShape(14.dp)).background(Brush.linearGradient(listOf(p.primary, p.secondary))), contentAlignment = Alignment.Center) {
                        Text(skill.icon, fontWeight = FontWeight.Bold, color = Color(0xFF02040A), fontSize = 14.sp)
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text(skill.name, fontWeight = FontWeight.Bold, fontSize = 17.sp)
                        Text(if (skill.category == "web") "توسعه وب" else "برنامه‌نویسی هسته", fontSize = 12.sp, color = Color(0xFF94A3B8))
                    }
                    Text("${faNum(skill.percent)}٪", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = p.primary)
                }
                Spacer(Modifier.height(8.dp))
                Text(skill.desc, color = Color(0xFFCBD5E1), fontSize = 13.sp)
                Spacer(Modifier.height(10.dp))
                Box(Modifier.fillMaxWidth().height(10.dp).clip(RoundedCornerShape(50)).background(Color(0xFF1E293B))) {
                    Box(Modifier.fillMaxWidth(prog).fillMaxHeight().clip(RoundedCornerShape(50)).background(Brush.horizontalGradient(listOf(p.primary, p.secondary))))
                }
            }
        }
    }
}

@Composable
fun ProjectsScreen() {
    val p = LocalPalette.current
    var selected by remember { mutableStateOf<Project?>(null) }
    LazyColumn(Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item { SectionTitle("📂", "پروژه‌های منتخب", "05 // SELECTED WORKS — برای مشاهده جزئیات فنی روی کارت کلیک کنید") }
        items(Projects) { pr ->
            NeonCard(Modifier.fillMaxWidth(), onClick = { selected = pr }) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(pr.num, fontSize = 26.sp, fontWeight = FontWeight.Bold, color = p.secondary)
                    NeonChip(pr.tag, true) { selected = pr }
                }
                Text(pr.title, style = MaterialTheme.typography.titleLarge, color = Color.White)
                Text(pr.desc, color = Color(0xFFCBD5E1))
                Spacer(Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) { pr.tech.forEach { NeonChip(it, false) { selected = pr } } }
                Spacer(Modifier.height(8.dp))
                Text("بررسی معماری ←", color = p.primary, fontWeight = FontWeight.Bold)
            }
        }
    }
    selected?.let { pr ->
        Dialog(onDismissRequest = { selected = null }) {
            NeonCard(Modifier.fillMaxWidth()) {
                Text("PROJECT ARCHITECTURE", fontSize = 11.sp, color = p.secondary)
                Text(pr.title, style = MaterialTheme.typography.titleLarge, color = p.primary)
                Spacer(Modifier.height(8.dp))
                Text(pr.detail, color = Color(0xFFE2E8F0))
                Spacer(Modifier.height(12.dp))
                Text("TECH STACK & MODULES:", fontSize = 11.sp, color = Color(0xFF94A3B8))
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.padding(top = 6.dp)) { pr.tech.forEach { NeonChip(it, true) {} } }
                Spacer(Modifier.height(14.dp))
                NeonButton("بستن ✕", Modifier.fillMaxWidth()) { selected = null }
            }
        }
    }
}

@Composable
fun MapScreen() {
    val p = LocalPalette.current
    var idx by remember { mutableIntStateOf(0) }
    val st = Stations[idx]
    LazyColumn(Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item { SectionTitle("📡", "رادار موقعیت مکانی و نقشه تعاملی", "06 // GLOBAL GEO-RADAR & SATELLITE MAP") }
        item {
            NeonCard(Modifier.fillMaxWidth()) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("● SATELLITE LINK ACTIVE", color = Color(0xFF4ADE80), fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    Text(st.coords, color = p.accent, fontSize = 12.sp)
                }
                Spacer(Modifier.height(10.dp))
                Canvas(Modifier.fillMaxWidth().height(230.dp).clip(RoundedCornerShape(14.dp)).background(Color(0xFF04101F))) {
                    val w = size.width; val h = size.height
                    for (i in 1..7) {
                        drawLine(p.primary.copy(alpha = .14f), Offset(w * i / 8, 0f), Offset(w * i / 8, h), 1f)
                        drawLine(p.primary.copy(alpha = .14f), Offset(0f, h * i / 8), Offset(w, h * i / 8), 1f)
                    }
                    // قاره‌های شماتیک
                    val blobs = listOf(0.16f to 0.34f, 0.28f to 0.62f, 0.52f to 0.30f, 0.55f to 0.58f, 0.74f to 0.36f, 0.86f to 0.68f)
                    blobs.forEach { (bx, by) ->
                        drawCircle(p.primary.copy(alpha = .16f), radius = w * .085f, center = Offset(w * bx, h * by))
                        drawCircle(p.primary.copy(alpha = .30f), radius = w * .05f, center = Offset(w * bx, h * by))
                    }
                    Stations.forEachIndexed { i, s ->
                        val c = Offset(w * s.x, h * s.y)
                        drawCircle(if (i == idx) p.secondary else p.primary, radius = if (i == idx) 11f else 7f, center = c)
                        drawCircle((if (i == idx) p.secondary else p.primary).copy(alpha = .35f), radius = if (i == idx) 26f else 15f, center = c)
                    }
                    val sel = Offset(w * st.x, h * st.y)
                    drawLine(p.secondary.copy(alpha = .7f), Offset(sel.x, 0f), Offset(sel.x, h), 1.5f)
                    drawLine(p.secondary.copy(alpha = .7f), Offset(0f, sel.y), Offset(w, sel.y), 1.5f)
                }
                Spacer(Modifier.height(12.dp))
                Text("NODE // ${st.en}", fontSize = 11.sp, color = p.secondary)
                Text(st.name, style = MaterialTheme.typography.titleLarge, color = Color.White)
                Text(st.desc, color = Color(0xFFCBD5E1))
                Spacer(Modifier.height(12.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                    StatBox(st.ping, "SIGNAL PING"); StatBox(st.elev, "ELEVATION"); StatBox(st.sector, "SECTOR")
                }
            }
        }
        item {
            Text("انتخاب سریع ایستگاه جغرافیایی:", fontWeight = FontWeight.Bold, color = p.primary)
            Spacer(Modifier.height(8.dp))
            Stations.forEachIndexed { i, s ->
                NeonCard(Modifier.fillMaxWidth().padding(vertical = 4.dp), onClick = { idx = i }) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(if (i == idx) "📍" else "🌐", fontSize = 20.sp); Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) { Text(s.name, fontWeight = FontWeight.Bold); Text(s.en, fontSize = 12.sp, color = Color(0xFF94A3B8)) }
                        if (i == idx) Text("● فعال", color = Color(0xFF4ADE80), fontSize = 12.sp)
                    }
                }
            }
        }
    }
}

@Composable
fun FormScreen() {
    val p = LocalPalette.current
    var first by remember { mutableStateOf(Prefs.getString("form_first")) }
    var last by remember { mutableStateOf(Prefs.getString("form_last")) }
    var national by remember { mutableStateOf(Prefs.getString("form_national")) }
    var studentId by remember { mutableStateOf(Prefs.getString("form_sid")) }
    var email by remember { mutableStateOf(Prefs.getString("form_email")) }
    var mobile by remember { mutableStateOf(Prefs.getString("form_mobile")) }
    var gender by remember { mutableStateOf(Prefs.getString("form_gender", "مرد")) }
    var major by remember { mutableStateOf(Prefs.getString("form_major", "مهندسی کامپیوتر")) }
    var notes by remember { mutableStateOf(Prefs.getString("form_notes")) }
    var msg by remember { mutableStateOf("") }
    val fields = listOf(first, last, national, studentId, email, mobile)
    val completion = fields.count { it.isNotBlank() } * 100 / fields.size
    LazyColumn(Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        item {
            SectionTitle("📝", "فرم اطلاعات دانشجو", "09 // STUDENT PORTAL — اطلاعات فقط روی همین گوشی ذخیره می‌شود و به هیچ سروری ارسال نمی‌شود")
            NeonCard(Modifier.fillMaxWidth()) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("FORM COMPLETION", fontSize = 11.sp, color = Color(0xFF94A3B8))
                    Text("${faNum(completion)}٪", color = p.primary, fontWeight = FontWeight.Bold)
                }
                Spacer(Modifier.height(6.dp))
                Box(Modifier.fillMaxWidth().height(10.dp).clip(RoundedCornerShape(50)).background(Color(0xFF1E293B))) {
                    Box(Modifier.fillMaxWidth(completion / 100f).fillMaxHeight().clip(RoundedCornerShape(50)).background(Brush.horizontalGradient(listOf(p.primary, p.secondary))))
                }
            }
        }
        item {
            NeonCard(Modifier.fillMaxWidth()) {
                FormField("نام *", first) { first = it }
                FormField("نام خانوادگی *", last) { last = it }
                FormField("کد ملی * (${faNum(national.length)} / ۱۰)", national) { national = it.filter { c -> c.isDigit() }.take(10) }
                FormField("شماره دانشجویی *", studentId) { studentId = it }
                FormField("ایمیل", email) { email = it }
                FormField("شماره موبایل", mobile) { mobile = it.filter { c -> c.isDigit() }.take(11) }
                Text("جنسیت *", fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(vertical = 6.dp)) {
                    NeonChip("مرد", gender == "مرد") { gender = "مرد" }
                    NeonChip("زن", gender == "زن") { gender = "زن" }
                }
                Text("رشته تحصیلی", fontWeight = FontWeight.Bold)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.padding(vertical = 6.dp).horizontalScroll(rememberScrollState())) {
                    listOf("مهندسی کامپیوتر", "مهندسی برق", "مهندسی عمران", "مهندسی صنایع", "سایر رشته‌ها").forEach { m ->
                        NeonChip(m, major == m) { major = m }
                    }
                }
                FormField("توضیحات", notes) { notes = it }
                if (msg.isNotEmpty()) Text(msg, color = if (msg.startsWith("✅")) Color(0xFF4ADE80) else Color(0xFFF87171), modifier = Modifier.padding(vertical = 6.dp))
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    NeonButton("ثبت اطلاعات ✅", Modifier.weight(1f)) {
                        msg = when {
                            first.isBlank() || last.isBlank() -> "نام و نام خانوادگی الزامی است."
                            national.length != 10 -> "کد ملی باید دقیقاً ۱۰ رقم باشد."
                            studentId.isBlank() -> "شماره دانشجویی الزامی است."
                            email.isNotBlank() && !email.contains("@") -> "ایمیل معتبر نیست."
                            mobile.isNotBlank() && mobile.length != 11 -> "شماره موبایل باید ۱۱ رقم باشد."
                            else -> {
                                Prefs.putString("form_first", first); Prefs.putString("form_last", last)
                                Prefs.putString("form_national", national); Prefs.putString("form_sid", studentId)
                                Prefs.putString("form_email", email); Prefs.putString("form_mobile", mobile)
                                Prefs.putString("form_gender", gender); Prefs.putString("form_major", major)
                                Prefs.putString("form_notes", notes)
                                "✅ اطلاعات با موفقیت روی گوشی ذخیره شد."
                            }
                        }
                    }
                    GhostButton("پاک کردن فرم", Modifier.weight(1f)) {
                        first = ""; last = ""; national = ""; studentId = ""; email = ""; mobile = ""; notes = ""; msg = ""
                    }
                }
            }
        }
    }
}

@Composable
fun FormField(label: String, value: String, onChange: (String) -> Unit) {
    OutlinedTextField(value, onChange, label = { Text(label) }, singleLine = true,
        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp), shape = RoundedCornerShape(12.dp))
}
