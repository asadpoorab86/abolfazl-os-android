package ir.asadpoorab86.abolfazlos

import android.content.Context
import android.content.SharedPreferences
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

object Prefs {
    private lateinit var sp: SharedPreferences
    fun init(ctx: Context) { sp = ctx.getSharedPreferences("abolfazlos", Context.MODE_PRIVATE) }
    fun getString(k: String, d: String = "") = sp.getString(k, d) ?: d
    fun putString(k: String, v: String) = sp.edit().putString(k, v).apply()
    fun getInt(k: String, d: Int = 0) = sp.getInt(k, d)
    fun putInt(k: String, v: Int) = sp.edit().putInt(k, v).apply()
    fun getBool(k: String, d: Boolean = false) = sp.getBoolean(k, d)
    fun putBool(k: String, v: Boolean) = sp.edit().putBoolean(k, v).apply()
}

data class Palette(val name: String, val primary: Color, val secondary: Color, val accent: Color, val bg: Color, val card: Color)
val Palettes = listOf(
    Palette("فیروزه‌ای سایبری (Cyber Cyan)", Color(0xFF22D3EE), Color(0xFFF472B6), Color(0xFF818CF8), Color(0xFF02040A), Color(0xFF0B1226)),
    Palette("طلایی سلطنتی (Solar Gold)", Color(0xFFFBBF24), Color(0xFFF59E0B), Color(0xFFF472B6), Color(0xFF0A0702), Color(0xFF1C1408)),
    Palette("بنفش نئونی (Neon Violet)", Color(0xFFC084FC), Color(0xFF22D3EE), Color(0xFFF472B6), Color(0xFF07030F), Color(0xFF160B2E)),
    Palette("سبز ماتریکس (Matrix Green)", Color(0xFF4ADE80), Color(0xFF2DD4BF), Color(0xFFFBBF24), Color(0xFF020A04), Color(0xFF0A1F12)),
)
val LocalPalette = compositionLocalOf { Palettes[0] }

val Vazir = FontFamily(
    Font(R.font.vazirmatn_regular, FontWeight.Normal),
    Font(R.font.vazirmatn_bold, FontWeight.Bold)
)

@Composable
fun AbolfazlTheme(palette: Palette, content: @Composable () -> Unit) {
    val colors = darkColorScheme(
        primary = palette.primary, secondary = palette.secondary, tertiary = palette.accent,
        background = palette.bg, surface = palette.card, onBackground = Color(0xFFE2E8F0),
        onSurface = Color(0xFFE2E8F0), onPrimary = Color(0xFF02040A)
    )
    val typo = Typography(
        headlineLarge = MaterialTheme.typography.headlineLarge.copy(fontFamily = Vazir, fontWeight = FontWeight.Bold),
        headlineMedium = MaterialTheme.typography.headlineMedium.copy(fontFamily = Vazir, fontWeight = FontWeight.Bold),
        titleLarge = MaterialTheme.typography.titleLarge.copy(fontFamily = Vazir, fontWeight = FontWeight.Bold),
        titleMedium = MaterialTheme.typography.titleMedium.copy(fontFamily = Vazir, fontWeight = FontWeight.Bold),
        bodyLarge = MaterialTheme.typography.bodyLarge.copy(fontFamily = Vazir),
        bodyMedium = MaterialTheme.typography.bodyMedium.copy(fontFamily = Vazir),
        bodySmall = MaterialTheme.typography.bodySmall.copy(fontFamily = Vazir),
        labelLarge = MaterialTheme.typography.labelLarge.copy(fontFamily = Vazir, fontWeight = FontWeight.Bold),
        labelMedium = MaterialTheme.typography.labelMedium.copy(fontFamily = Vazir),
    )
    CompositionLocalProvider(LocalPalette provides palette) {
        MaterialTheme(colorScheme = colors, typography = typo, content = content)
    }
}

@Composable
fun NeonCard(modifier: Modifier = Modifier, onClick: (() -> Unit)? = null, content: @Composable ColumnScope.() -> Unit) {
    val p = LocalPalette.current
    var m = modifier.clip(RoundedCornerShape(18.dp))
        .background(Brush.linearGradient(listOf(p.card, p.card.copy(alpha = 0.75f))))
        .border(1.dp, Brush.linearGradient(listOf(p.primary.copy(alpha = .55f), p.secondary.copy(alpha = .35f))), RoundedCornerShape(18.dp))
    if (onClick != null) m = m.clickable { onClick() }
    Column(m.padding(16.dp), content = content)
}

@Composable
fun SectionTitle(emoji: String, title: String, subtitle: String = "") {
    val p = LocalPalette.current
    Column(Modifier.padding(vertical = 6.dp)) {
        Text("$emoji  $title", style = MaterialTheme.typography.titleLarge, color = p.primary)
        if (subtitle.isNotEmpty()) Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = Color(0xFF94A3B8))
    }
}

@Composable
fun NeonButton(text: String, modifier: Modifier = Modifier, enabled: Boolean = true, onClick: () -> Unit) {
    val p = LocalPalette.current
    Button(onClick = onClick, enabled = enabled, modifier = modifier.height(50.dp),
        shape = RoundedCornerShape(14.dp),
        colors = ButtonDefaults.buttonColors(containerColor = p.primary, contentColor = Color(0xFF02040A), disabledContainerColor = Color(0xFF334155))) {
        Text(text, fontWeight = FontWeight.Bold, fontSize = 15.sp)
    }
}

@Composable
fun GhostButton(text: String, modifier: Modifier = Modifier, onClick: () -> Unit) {
    val p = LocalPalette.current
    OutlinedButton(onClick = onClick, modifier = modifier.height(50.dp), shape = RoundedCornerShape(14.dp),
        colors = ButtonDefaults.outlinedButtonColors(contentColor = p.primary)) {
        Text(text, fontWeight = FontWeight.Bold)
    }
}

@Composable
fun NeonChip(text: String, selected: Boolean, onClick: () -> Unit) {
    val p = LocalPalette.current
    Box(Modifier.clip(RoundedCornerShape(50)).background(if (selected) p.primary else p.card)
        .border(1.dp, p.primary.copy(alpha = .6f), RoundedCornerShape(50))
        .clickable { onClick() }.padding(horizontal = 14.dp, vertical = 8.dp)) {
        Text(text, color = if (selected) Color(0xFF02040A) else p.primary, fontWeight = FontWeight.Bold, fontSize = 13.sp)
    }
}

fun faNum(n: Int): String = n.toString().replace(Regex("\\B(?=(\\d{3})+(?!\\d))"), "٬")
    .map { if (it.isDigit()) "۰۱۲۳۴۵۶۷۸۹"[it - '0'] else it }.joinToString("")
fun faDigits(s: String): String = s.map { if (it.isDigit()) "۰۱۲۳۴۵۶۷۸۹"[it - '0'] else it }.joinToString("")

// ---------- محتوای واقعی سایت ----------
data class Skill(val name: String, val icon: String, val percent: Int, val desc: String, val category: String)
val Skills = listOf(
    Skill("HTML5", "</>", 92, "پیاده‌سازی ساختار استاندارد، معنایی (Semantic)، دسترس‌پذیر و بهینه برای موتورهای جستجو", "web"),
    Skill("CSS3 & UI Architecture", "#CSS", 90, "طراحی واکنش‌گرا، چیدمان‌های پیشرفته Grid/Flexbox، افکت‌های Glassmorphism و انیمیشن", "web"),
    Skill("Python", "Py", 84, "برنامه‌نویسی ساخت‌یافته، اتوماسیون، پردازش داده‌ها و حل مسائل الگوریتمی", "core"),
    Skill("C++", "C++", 80, "مدیریت حافظه، ساختمان داده‌ها، اشاره‌گرها و پیاده‌سازی الگوریتم‌های سریع", "core"),
)
data class Project(val num: String, val title: String, val tag: String, val desc: String, val tech: List<String>, val detail: String)
val Projects = listOf(
    Project("01", "پروژه طراحی وب", "تکمیل شده", "پورتفولیو تعاملی با ترمینال زنده، رادار نقشه و معماری PWA.",
        listOf("HTML5", "CSS3", "JavaScript"),
        "همین Abolfazl.os؛ پورتفولیوی تعاملی با صفحه ورود رمزدار، ترمینال زنده، رادار نقشه، حالت دسکتاپ، گیم‌روم سایبری، پیام‌رسان و معماری PWA — و حالا نسخه اپلیکیشن اندروید نیتیو با کاتلین و Jetpack Compose."),
    Project("02", "پروژه برنامه‌نویسی", "الگوریتمی", "پیاده‌سازی الگوریتم‌های بهینه و ساختار داده‌ها با زبان‌های پایتون و سی‌پلاس‌پلاس.",
        listOf("Python", "C++", "Algorithms"),
        "تمرکز بر الگوریتم‌های بهینه، ساختمان داده‌ها، مدیریت حافظه و اشاره‌گرها در C++ و حل مسائل الگوریتمی و اتوماسیون با Python."),
    Project("03", "پروژه دانشگاهی", "آکادمیک", "سامانه جمع‌آوری و اعتبارسنجی مشخصات دانشجویان با رابط کاربری استاندارد.",
        listOf("UI/UX", "Validation", "Web App"),
        "فرم ثبت اطلاعات دانشجو با اعتبارسنجی کد ملی، شماره دانشجویی، ایمیل و موبایل و رابط کاربری استاندارد و واکنش‌گرا."),
)
val GalleryItems = listOf(
    Triple(R.drawable.slide1, "تصویر اول", "توضیحی درباره تصویر اول و دستاوردهای مرتبط"),
    Triple(R.drawable.slide2, "تصویر دوم", "توضیحی درباره تصویر دوم و فعالیت‌های دانشگاهی"),
    Triple(R.drawable.slide3, "تصویر سوم", "توضیحی درباره تصویر سوم و پروژه‌های برنامه‌نویسی"),
    Triple(R.drawable.slide4, "تصویر چهارم", "توضیحی درباره تصویر چهارم و مسیر یادگیری"),
)
data class Station(val name: String, val en: String, val coords: String, val desc: String, val ping: String, val elev: String, val sector: String, val x: Float, val y: Float)
val Stations = listOf(
    Station("سیلیکون ولی، کالیفرنیا", "Silicon Valley • HQ", "37.3875° N, 122.0575° W", "قلب تپنده نوآوری، هوش مصنوعی و شرکت‌های پیشرو فناوری جهان در خلیج سانفرانسیسکو.", "18 ms", "32 m", "TECH HQ", 0.14f, 0.38f),
    Station("مشهد (موسسه حکیم طوس)", "Mashhad • Academic", "36.2972° N, 59.6067° E", "پایگاه آکادمیک ابوالفضل؛ موسسه آموزش عالی حکیم طوس، محل تحصیل کاردانی کامپیوتر از سال ۱۴۰۴.", "9 ms", "985 m", "ACADEMIC", 0.63f, 0.34f),
    Station("توکیو، ژاپن", "Tokyo • Robotics", "35.6762° N, 139.6503° E", "پایتخت رباتیک و فناوری‌های پیشرفته آسیا.", "42 ms", "40 m", "ROBOTICS", 0.86f, 0.40f),
    Station("زوریخ، سوئیس", "Zurich • AI Lab", "47.3769° N, 8.5417° E", "قطب پژوهش هوش مصنوعی و آزمایشگاه‌های تحقیقاتی اروپا.", "55 ms", "408 m", "AI LAB", 0.50f, 0.27f),
)
