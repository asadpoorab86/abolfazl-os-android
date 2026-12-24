package ir.asadpoorab86.abolfazlos

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay

@Composable
fun LoginScreen(onEnter: (Screen) -> Unit) {
    val p = LocalPalette.current
    var code by remember { mutableStateOf("") }
    var show by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf("") }
    var bootStep by remember { mutableIntStateOf(0) }
    var shake by remember { mutableIntStateOf(0) }
    val bootLines = listOf("Initializing Neural UI Engine...", "DECRYPTING WORKSPACE...", "ARCHITECTED BY ABOLFAZL CHARKHTAB", "ABOLFAZL.OS // SECURE NODE v8.0")
    LaunchedEffect(Unit) { while (bootStep < bootLines.size) { delay(420); bootStep++ } }
    val shakeAnim = remember { Animatable(0f) }
    LaunchedEffect(shake) {
        if (shake > 0) { repeat(3) { shakeAnim.animateTo(10f, tween(45)); shakeAnim.animateTo(-10f, tween(45)) }; shakeAnim.animateTo(0f, tween(45)) }
    }
    val pulse = rememberInfiniteTransition(label = "pulse")
    val scale by pulse.animateFloat(1f, 1.06f, infiniteRepeatable(tween(1100), RepeatMode.Reverse), label = "s")

    fun submit() {
        when (code.trim()) {
            "1234" -> { Prefs.putString("session", "main"); onEnter(Screen.HOME) }
            "5678" -> { Prefs.putString("session", "gameroom"); onEnter(Screen.GAMEROOM) }
            "0000" -> { Prefs.putString("session", "chat"); onEnter(Screen.CHAT) }
            else -> { error = "کلید دسترسی اشتباه است! دوباره تلاش کنید."; shake++ }
        }
    }
    Column(
        Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(p.bg, p.card.copy(alpha = .55f), p.bg)))
            .verticalScroll(rememberScrollState()).padding(22.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(Modifier.height(26.dp))
        Box(Modifier.scale(scale).size(112.dp).clip(CircleShape).border(2.dp, p.primary, CircleShape)) {
            androidx.compose.foundation.Image(painterResource(R.drawable.profile), null, Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
        }
        Spacer(Modifier.height(14.dp))
        Text("Abolfazl.os", fontSize = 34.sp, fontWeight = FontWeight.Bold, color = p.primary)
        Text("ABOLFAZL.OS // SECURE NODE v8.0", fontSize = 12.sp, color = Color(0xFF94A3B8))
        Spacer(Modifier.height(10.dp))
        bootLines.take(bootStep).forEach { Text(it, fontSize = 11.sp, color = p.secondary) }
        Spacer(Modifier.height(22.dp))
        NeonCard(Modifier.fillMaxWidth().offset(x = shakeAnim.value.dp)) {
            Text("🔐 احراز هویت سیستم", style = MaterialTheme.typography.titleLarge, color = p.primary)
            Text("برای رمزگشایی و ورود به پورتفولیو، کلید دسترسی را وارد کنید.", color = Color(0xFF94A3B8), fontSize = 13.sp)
            Spacer(Modifier.height(14.dp))
            OutlinedTextField(
                value = code, onValueChange = { code = it; error = "" },
                label = { Text("کلید دسترسی") }, singleLine = true,
                visualTransformation = if (show) VisualTransformation.None else PasswordVisualTransformation(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                trailingIcon = { TextButton(onClick = { show = !show }) { Text(if (show) "پنهان" else "نمایش", color = p.primary) } },
                modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(14.dp)
            )
            if (error.isNotEmpty()) Text(error, color = Color(0xFFF87171), fontSize = 13.sp, modifier = Modifier.padding(top = 6.dp))
            Spacer(Modifier.height(12.dp))
            NeonButton("رمزگشایی و ورود 🚀", Modifier.fillMaxWidth()) { submit() }
            Spacer(Modifier.height(16.dp))
            Text("🔑 کلیدهای دسترسی آزمایشی (برای ورود، روی هرکدام کلیک کنید)", fontSize = 12.sp, color = Color(0xFF94A3B8), textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
            Spacer(Modifier.height(10.dp))
            listOf(Triple("🏠 سایت اصلی", "1234", Screen.HOME), Triple("🎮 گیم‌روم سایبری", "5678", Screen.GAMEROOM), Triple("💬 پیام‌رسان", "0000", Screen.CHAT)).forEach { (label, c, _) ->
                Row(
                    Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).background(p.bg.copy(alpha = .6f))
                        .border(1.dp, p.primary.copy(alpha = .45f), RoundedCornerShape(12.dp))
                        .clickable { code = c; error = "" }.padding(horizontal = 14.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(label, fontWeight = FontWeight.Bold)
                    Text(faDigits(c), color = p.primary, fontWeight = FontWeight.Bold, fontSize = 17.sp)
                }
                Spacer(Modifier.height(8.dp))
            }
        }
        Spacer(Modifier.height(16.dp))
        Text("ابوالفضل چرخ‌تاب اسدپور • دانشجوی کاردانی کامپیوتر • موسسه آموزش عالی حکیم طوس", fontSize = 12.sp, color = Color(0xFF64748B), textAlign = TextAlign.Center)
    }
}
