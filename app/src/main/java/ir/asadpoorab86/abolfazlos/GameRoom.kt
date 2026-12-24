package ir.asadpoorab86.abolfazlos

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.*
import kotlin.math.*
import kotlin.random.Random

class Wallet {
    var balance by mutableIntStateOf(Prefs.getInt("gr_points", 1000))
    fun add(n: Int) { balance = max(0, balance + n); Prefs.putInt("gr_points", balance) }
    fun spend(n: Int): Boolean = if (balance >= n) { add(-n); true } else false
    val rank: Triple<String, String, Int> get() = when {
        balance >= 10000 -> Triple("👑", "MASTER", 10000)
        balance >= 5000 -> Triple("💎", "DIAMOND", 10000)
        balance >= 3000 -> Triple("🥇", "GOLD", 5000)
        balance >= 1500 -> Triple("🥈", "SILVER", 3000)
        else -> Triple("🥉", "BRONZE", 1500)
    }
}

@Composable
fun GameRoomScreen() {
    val p = LocalPalette.current
    val wallet = remember { Wallet() }
    var entry by remember { mutableIntStateOf(50) }
    var game by remember { mutableStateOf<String?>(null) }
    var msg by remember { mutableStateOf("") }
    val today = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
    var dailyClaimed by remember { mutableStateOf(Prefs.getString("gr_daily") == today) }
    val games = listOf(
        Triple("rocket", "🚀 پرواز موشکی (Rocket Flight)", "موشک نئونی اوج می‌گیرد و ضریب بالا می‌رود؛ قبل از سقوط امتیاز را ثبت کنید! MAX: 50.00x"),
        Triple("mines", "💎 مین‌روب الماس (Diamond Mines)", "خانه‌های شبکه ۵×۵ را باز کنید، الماس جمع کنید و قبل از بمب امتیاز را ثبت کنید."),
        Triple("reels", "🎮 دستگاه شانس (Lucky Reels)", "سه چرخنده نئونی می‌چرخند؛ جایزه ویژه تا ۲۵ برابر امتیاز!"),
        Triple("wheel", "🎡 گردونه امتیاز", "گردونه ۸ بخشی با ضرایب امتیاز تا ۱۰ برابر."),
        Triple("dice", "🎲 تاس و پیش‌بینی Hi-Lo", "حدس بزنید عدد بعدی بالاتر یا پایین‌تر است؛ با محاسبه زنده احتمال.")
    )
    LazyColumn(Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item {
            SectionTitle("🎮", "گیم‌روم سایبری", "GAME ROOM // PROBABILITY ARCADE")
            NeonCard(Modifier.fillMaxWidth()) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Column {
                        Text("${wallet.rank.first} سطح بازیکن: ${wallet.rank.second}", fontWeight = FontWeight.Bold, color = p.secondary)
                        Text("⭐ ${faNum(wallet.balance)} امتیاز", fontSize = 26.sp, fontWeight = FontWeight.Bold, color = p.primary)
                    }
                    NeonButton(if (dailyClaimed) "امتیاز روزانه گرفته شد ✅" else "+ امتیاز روزانه 🎁", enabled = !dailyClaimed) {
                        wallet.add(500); Prefs.putString("gr_daily", today); dailyClaimed = true; msg = "🎁 ۵۰۰ امتیاز رایگان روزانه اضافه شد!"
                    }
                }
                Spacer(Modifier.height(8.dp))
                val prog = (wallet.balance.toFloat() / wallet.rank.third).coerceIn(0f, 1f)
                Box(Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(50)).background(Color(0xFF1E293B))) {
                    Box(Modifier.fillMaxWidth(prog).fillMaxHeight().clip(RoundedCornerShape(50)).background(p.secondary))
                }
                Text("تا سطح بعدی: ${faNum(wallet.rank.third)} امتیاز • با افزایش امتیاز سطح بازیکن تا MASTER ارتقا می‌یابد.", fontSize = 12.sp, color = Color(0xFF94A3B8))
                Spacer(Modifier.height(6.dp))
                Text("این بخش شبیه‌سازی احتمال و تصمیم‌گیری با امتیاز مجازی است و پول واقعی در آن وجود ندارد.", fontSize = 12.sp, color = Color(0xFF94A3B8))
                if (msg.isNotEmpty()) Text(msg, color = Color(0xFF4ADE80), fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 6.dp))
                if (wallet.balance < 10) {
                    Spacer(Modifier.height(8.dp))
                    NeonButton("دریافت ۱۰۰۰ امتیاز رایگان 🆓", Modifier.fillMaxWidth()) { wallet.add(1000); msg = "۱۰۰۰ امتیاز رایگان اضافه شد؛ ادامه بده!" }
                }
            }
        }
        item {
            NeonCard(Modifier.fillMaxWidth()) {
                Text("ENTRY POINTS (امتیاز هر دور): ${faNum(entry)} امتیاز", fontWeight = FontWeight.Bold, color = p.primary)
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf(10, 50, 100, 250, 500).forEach { v -> NeonChip(faNum(v), entry == v) { entry = v } }
                    NeonChip("2x", false) { entry = (entry * 2).coerceAtMost(5000) }
                    NeonChip("MAX", false) { entry = wallet.balance.coerceAtLeast(10) }
                }
            }
        }
        if (game == null) {
            items(games.size) { i ->
                val (id, title, desc) = games[i]
                NeonCard(Modifier.fillMaxWidth(), onClick = { game = id }) {
                    Text(title, style = MaterialTheme.typography.titleLarge, color = Color.White)
                    Text(desc, color = Color(0xFFCBD5E1), fontSize = 13.sp)
                    Spacer(Modifier.height(8.dp))
                    Text("ورود به بازی ←", color = p.primary, fontWeight = FontWeight.Bold)
                }
            }
            item {
                Text("LIVE SCORES • 🚀 بازیکن #409 در پرواز موشکی ضریب 8.40x گرفت (+۲٬۱۰۰ امتیاز) • 💎 جایزه ویژه الماس 15x • 🎡 گردونه روی 10x متوقف شد",
                    fontSize = 11.sp, color = Color(0xFF64748B), textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
            }
        } else {
            item {
                GhostButton("→ بازگشت به لیست بازی‌ها", Modifier.fillMaxWidth()) { game = null }
                Spacer(Modifier.height(10.dp))
                when (game) {
                    "rocket" -> RocketGame(wallet, entry)
                    "mines" -> MinesGame(wallet, entry)
                    "reels" -> ReelsGame(wallet, entry)
                    "wheel" -> WheelGame(wallet, entry)
                    "dice" -> DiceGame(wallet, entry)
                }
            }
        }
    }
}

@Composable
fun RocketGame(wallet: Wallet, entry: Int) {
    val p = LocalPalette.current
    var flying by remember { mutableStateOf(false) }
    var mult by remember { mutableFloatStateOf(1f) }
    var crashAt by remember { mutableFloatStateOf(0f) }
    var status by remember { mutableStateOf("آماده پرتاب موشک 🚀") }
    var history by remember { mutableStateOf(listOf(2.45f, 1.18f, 6.80f, 3.12f, 1.00f)) }
    LaunchedEffect(flying) {
        if (flying) {
            while (flying && mult < crashAt && mult < 50f) { delay(90); mult *= 1.045f }
            if (flying) {
                flying = false
                status = "💥 موشک در ضریب ${String.format(Locale.US, "%.2f", crashAt)}x سقوط کرد! امتیاز این دور از دست رفت."
                history = listOf(crashAt) + history.take(4)
            }
        }
    }
    NeonCard(Modifier.fillMaxWidth()) {
        Text("🚀 پرواز موشکی", style = MaterialTheme.typography.titleLarge, color = p.primary)
        Text("ROCKET FLIGHT // TELEMETRY ENGINE", fontSize = 11.sp, color = Color(0xFF94A3B8))
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.padding(vertical = 8.dp)) {
            history.forEach { NeonChip(String.format(Locale.US, "%.2fx", it), it >= 2f) {} }
        }
        Box(Modifier.fillMaxWidth().height(190.dp).clip(RoundedCornerShape(16.dp)).background(Color(0xFF030712))) {
            Canvas(Modifier.fillMaxSize()) {
                val prog = (ln(mult.toDouble()) / ln(50.0)).toFloat().coerceIn(0f, 1f)
                val x = size.width * (0.08f + 0.84f * prog)
                val y = size.height * (0.88f - 0.76f * prog)
                var prev = Offset(size.width * .08f, size.height * .88f)
                for (i in 1..24) {
                    val t = prog * i / 24
                    val pt = Offset(size.width * (0.08f + 0.84f * t), size.height * (0.88f - 0.76f * t * t))
                    drawLine(p.primary, prev, pt, 4f); prev = pt
                }
                drawCircle(p.secondary, 16f, Offset(x, y))
                drawCircle(p.secondary.copy(alpha = .3f), 30f, Offset(x, y))
            }
            Text("🚀", fontSize = 34.sp, modifier = Modifier.align(Alignment.TopEnd).padding(10.dp))
            Text(String.format(Locale.US, "%.2fx", mult), fontSize = 44.sp, fontWeight = FontWeight.Bold,
                color = if (flying) Color(0xFF4ADE80) else p.primary, modifier = Modifier.align(Alignment.Center))
        }
        Spacer(Modifier.height(10.dp))
        Text(status, color = Color(0xFFE2E8F0))
        Spacer(Modifier.height(10.dp))
        if (!flying) {
            NeonButton("🚀 شروع پرواز (${faNum(entry)} امتیاز)", Modifier.fillMaxWidth()) {
                if (wallet.spend(entry)) {
                    mult = 1f
                    crashAt = (1f / (1f - Random.nextFloat() * 0.97f)).coerceIn(1.01f, 50f)
                    flying = true; status = "موشک در حال اوج‌گیری است... قبل از سقوط ثبت کن! 📈"
                } else status = "امتیاز کافی نداری! امتیاز روزانه یا رایگان بگیر."
            }
        } else {
            NeonButton("✅ ثبت امتیاز: ${faNum((entry * mult).toInt())} امتیاز", Modifier.fillMaxWidth()) {
                val win = (entry * mult).toInt()
                flying = false; wallet.add(win)
                status = "🎉 عالی! در ضریب ${String.format(Locale.US, "%.2f", mult)}x ثبت کردی و ${faNum(win)} امتیاز گرفتی."
                history = listOf(mult) + history.take(4)
            }
        }
    }
}

@Composable
fun MinesGame(wallet: Wallet, entry: Int) {
    val p = LocalPalette.current
    var bombsCount by remember { mutableIntStateOf(3) }
    var bombs by remember { mutableStateOf<Set<Int>>(emptySet()) }
    var opened by remember { mutableStateOf<Set<Int>>(emptySet()) }
    var active by remember { mutableStateOf(false) }
    var status by remember { mutableStateOf("تعداد بمب را انتخاب و شروع کنید") }
    fun multFor(openCount: Int): Double {
        var m = 1.0
        for (i in 0 until openCount) m *= (25.0 - i) / (25.0 - bombsCount - i)
        return m * 0.97
    }
    NeonCard(Modifier.fillMaxWidth()) {
        Text("💎 مین‌روب الماس", style = MaterialTheme.typography.titleLarge, color = p.primary)
        Text("DIAMOND MINES // 5x5 MATRIX", fontSize = 11.sp, color = Color(0xFF94A3B8))
        Spacer(Modifier.height(8.dp))
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            Text("تعداد بمب:", fontWeight = FontWeight.Bold)
            listOf(3, 5, 7).forEach { b -> NeonChip("$b 💣", bombsCount == b) { if (!active) bombsCount = b } }
        }
        Spacer(Modifier.height(8.dp))
        val curMult = if (opened.isEmpty()) 1.0 else multFor(opened.size)
        Text("ضریب فعلی: ${String.format(Locale.US, "%.2f", curMult)}x • امتیاز فعلی: ${faNum((entry * curMult).toInt())}", color = p.accent, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(10.dp))
        for (row in 0 until 5) {
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.padding(vertical = 3.dp)) {
                for (col in 0 until 5) {
                    val idx = row * 5 + col
                    val isOpen = idx in opened
                    val isBomb = idx in bombs
                    Box(
                        Modifier.weight(1f).aspectRatio(1f).clip(RoundedCornerShape(12.dp))
                            .background(when { isOpen && isBomb -> Color(0xFF7F1D1D); isOpen -> Color(0xFF064E3B); else -> p.card })
                            .border(1.dp, p.primary.copy(alpha = .5f), RoundedCornerShape(12.dp))
                            .clickable {
                                if (active && !isOpen) {
                                    opened = opened + idx
                                    if (isBomb) { active = false; status = "💣 بمب! امتیاز این دور از دست رفت. همه خانه‌ها نمایش داده شدند."; opened = (0 until 25).toSet() }
                                    else status = "💎 الماس پیدا شد! ضریب ${String.format(Locale.US, "%.2f", multFor(opened.size))}x — ادامه بده یا ثبت کن."
                                }
                            },
                        contentAlignment = Alignment.Center
                    ) { Text(if (isOpen) if (isBomb) "💣" else "💎" else "✨", fontSize = 20.sp) }
                }
            }
        }
        Spacer(Modifier.height(10.dp))
        Text(status, color = Color(0xFFE2E8F0))
        Spacer(Modifier.height(10.dp))
        if (!active) {
            NeonButton("💎 شروع بازی مین‌روب (${faNum(entry)} امتیاز)", Modifier.fillMaxWidth()) {
                if (wallet.spend(entry)) {
                    bombs = (0 until 25).shuffled().take(bombsCount).toSet()
                    opened = emptySet(); active = true; status = "بازی شروع شد! خانه‌ها را باز کن 💎"
                } else status = "امتیاز کافی نداری!"
            }
        } else {
            NeonButton("✅ ثبت امتیاز: ${faNum((entry * curMult).toInt())} امتیاز", Modifier.fillMaxWidth(), enabled = opened.isNotEmpty()) {
                val win = (entry * curMult).toInt(); wallet.add(win); active = false
                status = "🎉 ${faNum(win)} امتیاز ثبت شد!"; opened = (0 until 25).toSet()
            }
        }
    }
}

@Composable
fun ReelsGame(wallet: Wallet, entry: Int) {
    val p = LocalPalette.current
    val symbols = listOf("⭐", "💎", "👑", "⚡", "🍒")
    val prizes = mapOf("⭐" to 25, "💎" to 15, "👑" to 10, "⚡" to 5, "🍒" to 3)
    var reels by remember { mutableStateOf(listOf("💎", "⭐", "💎")) }
    var spinning by remember { mutableStateOf(false) }
    var status by remember { mutableStateOf("اهرم را بکشید یا دکمه را بزنید!") }
    LaunchedEffect(spinning) {
        if (spinning) {
            repeat(14) { reels = List(3) { symbols.random() }; delay(90) }
            reels = List(3) { symbols.random() }
            spinning = false
            val win = when {
                reels[0] == reels[1] && reels[1] == reels[2] -> entry * (prizes[reels[0]] ?: 3)
                reels[0] == reels[1] || reels[1] == reels[2] || reels[0] == reels[2] -> (entry * 1.5).toInt()
                else -> 0
            }
            if (win > 0) { wallet.add(win); status = "🎉 برنده شدی! ${faNum(win)} امتیاز اضافه شد." }
            else status = "این دور نشد؛ دوباره امتحان کن! 🎮"
        }
    }
    NeonCard(Modifier.fillMaxWidth()) {
        Text("🎮 دستگاه شانس", style = MaterialTheme.typography.titleLarge, color = p.primary)
        Text("LUCKY REELS // MECHANICAL LEVER", fontSize = 11.sp, color = Color(0xFF94A3B8))
        Spacer(Modifier.height(14.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
            reels.forEach { s ->
                Box(Modifier.size(88.dp).clip(RoundedCornerShape(18.dp)).background(Color(0xFF030712)).border(2.dp, p.secondary, RoundedCornerShape(18.dp)), contentAlignment = Alignment.Center) {
                    Text(s, fontSize = 44.sp)
                }
            }
        }
        Spacer(Modifier.height(12.dp))
        Text(status, color = Color(0xFFE2E8F0), textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
        Spacer(Modifier.height(12.dp))
        NeonButton(if (spinning) "در حال چرخش... 🎰" else "🎮 چرخاندن دستگاه شانس (${faNum(entry)} امتیاز)", Modifier.fillMaxWidth(), enabled = !spinning) {
            if (wallet.spend(entry)) spinning = true else status = "امتیاز کافی نداری!"
        }
        Spacer(Modifier.height(12.dp))
        Text("⭐⭐⭐ 25x • 💎💎💎 15x • 👑👑👑 10x • ⚡⚡⚡ 5x • 🍒🍒🍒 3x • هر ۲ نماد یکسان 1.5x", fontSize = 12.sp, color = Color(0xFF94A3B8), textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
    }
}

@Composable
fun WheelGame(wallet: Wallet, entry: Int) {
    val p = LocalPalette.current
    val segments = listOf(0f, 1.5f, 0.5f, 2f, 0f, 3f, 1f, 10f)
    val segColors = listOf(Color(0xFF334155), Color(0xFF0EA5E9), Color(0xFF6366F1), Color(0xFFEC4899), Color(0xFF334155), Color(0xFFF59E0B), Color(0xFF10B981), Color(0xFFFBBF24))
    var rotation by remember { mutableFloatStateOf(0f) }
    var spinning by remember { mutableStateOf(false) }
    var status by remember { mutableStateOf("گردونه را بچرخانید! 🎡") }
    val animRot by animateFloatAsState(rotation, tween(3200), label = "wheel")
    LaunchedEffect(spinning) {
        if (spinning) {
            delay(3300); spinning = false
            val normalized = ((360f - (rotation % 360f)) % 360f)
            val idx = ((normalized + 22.5f) / 45f).toInt() % 8
            val mult = segments[idx]
            val win = (entry * mult).toInt()
            if (win > 0) { wallet.add(win); status = "🎉 گردونه روی ${mult}x ایستاد؛ ${faNum(win)} امتیاز گرفتی!" }
            else status = "گردونه روی 0x ایستاد؛ این دور امتیازی نگرفتی."
        }
    }
    NeonCard(Modifier.fillMaxWidth()) {
        Text("🎡 گردونه امتیاز", style = MaterialTheme.typography.titleLarge, color = p.primary)
        Text("SCORE WHEEL // MAX 10x", fontSize = 11.sp, color = Color(0xFF94A3B8))
        Spacer(Modifier.height(10.dp))
        Text("▼", fontSize = 26.sp, color = p.secondary, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
        Box(Modifier.size(270.dp).align(Alignment.CenterHorizontally)) {
            Canvas(Modifier.fillMaxSize().rotate(animRot)) {
                val r = size.minDimension / 2
                segments.forEachIndexed { i, _ ->
                    drawArc(segColors[i], startAngle = -90f + i * 45f - 22.5f, sweepAngle = 44f, useCenter = true)
                }
                drawCircle(Color(0xFF02040A), r * .26f, center)
                drawCircle(p.primary, r * .26f, center, style = androidx.compose.ui.graphics.drawscope.Stroke(3f))
            }
            Text("🎡", fontSize = 34.sp, modifier = Modifier.align(Alignment.Center))
        }
        Spacer(Modifier.height(8.dp))
        Text(segments.joinToString(" • ") { "${it}x" }, fontSize = 12.sp, color = Color(0xFF94A3B8), textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
        Spacer(Modifier.height(10.dp))
        Text(status, color = Color(0xFFE2E8F0), textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
        Spacer(Modifier.height(12.dp))
        NeonButton(if (spinning) "در حال چرخش... 🎡" else "🎡 چرخاندن گردونه (${faNum(entry)} امتیاز)", Modifier.fillMaxWidth(), enabled = !spinning) {
            if (wallet.spend(entry)) { rotation += 1440f + Random.nextInt(360); spinning = true; status = "گردونه در حال چرخش است..." }
            else status = "امتیاز کافی نداری!"
        }
    }
}

@Composable
fun DiceGame(wallet: Wallet, entry: Int) {
    val p = LocalPalette.current
    var current by remember { mutableIntStateOf(6) }
    var status by remember { mutableStateOf("بالاتر یا پایین‌تر؟ عدد فعلی را ببین و پیش‌بینی کن 🎲") }
    var rolling by remember { mutableStateOf(false) }
    val lowerCount = current - 1
    val higherCount = 12 - current
    val lowerMult = if (lowerCount > 0) 0.97 * 11 / lowerCount else 0.0
    val higherMult = if (higherCount > 0) 0.97 * 11 / higherCount else 0.0
    fun guess(higher: Boolean) {
        if (rolling) return
        if (!wallet.spend(entry)) { status = "امتیاز کافی نداری!"; return }
        rolling = true
        val next = (1..12).filter { it != current }.random()
        val won = if (higher) next > current else next < current
        val mult = if (higher) higherMult else lowerMult
        if (won) {
            val win = (entry * mult).toInt(); wallet.add(win)
            status = "🎉 عدد بعدی ${faNum(next)} بود؛ درست حدس زدی و ${faNum(win)} امتیاز گرفتی (ضریب ${String.format(Locale.US, "%.2f", mult)}x)"
        } else status = "عدد بعدی ${faNum(next)} بود؛ این دور نشد. دوباره تلاش کن!"
        current = next; rolling = false
    }
    NeonCard(Modifier.fillMaxWidth()) {
        Text("🎲 تاس و پیش‌بینی Hi-Lo", style = MaterialTheme.typography.titleLarge, color = p.primary)
        Text("CYBER DICE // PROBABILITY ENGINE — عدد از ۱ تا ۱۲", fontSize = 11.sp, color = Color(0xFF94A3B8))
        Spacer(Modifier.height(14.dp))
        Box(Modifier.size(130.dp).align(Alignment.CenterHorizontally).clip(RoundedCornerShape(24.dp)).background(Color(0xFF030712)).border(2.dp, p.primary, RoundedCornerShape(24.dp)), contentAlignment = Alignment.Center) {
            Text(faNum(current), fontSize = 58.sp, fontWeight = FontWeight.Bold, color = p.primary)
        }
        Spacer(Modifier.height(10.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
            StatBox("${faNum(lowerCount * 100 / 11)}٪", "احتمال پایین‌تر • ${String.format(Locale.US, "%.2f", lowerMult)}x")
            StatBox("${faNum(higherCount * 100 / 11)}٪", "احتمال بالاتر • ${String.format(Locale.US, "%.2f", higherMult)}x")
        }
        Spacer(Modifier.height(12.dp))
        Text(status, color = Color(0xFFE2E8F0), textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
        Spacer(Modifier.height(12.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            NeonButton("▼ پایین‌تر (${faNum(entry)})", Modifier.weight(1f), enabled = lowerCount > 0) { guess(false) }
            NeonButton("▲ بالاتر (${faNum(entry)})", Modifier.weight(1f), enabled = higherCount > 0) { guess(true) }
        }
    }
}
