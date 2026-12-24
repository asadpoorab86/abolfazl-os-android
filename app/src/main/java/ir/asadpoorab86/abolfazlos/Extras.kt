package ir.asadpoorab86.abolfazlos

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.media.AudioManager
import android.media.ToneGenerator
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

object Feedback {
    fun play(context: Context) {
        if (Prefs.getBool("sound", true)) {
            try {
                val tg = ToneGenerator(AudioManager.STREAM_NOTIFICATION, 70)
                tg.startTone(ToneGenerator.TONE_PROP_BEEP, 160)
            } catch (_: Exception) {}
        }
        if (Prefs.getBool("vibrate", true)) {
            try {
                val vibrator = if (Build.VERSION.SDK_INT >= 31) {
                    (context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as VibratorManager).defaultVibrator
                } else {
                    @Suppress("DEPRECATION") context.getSystemService(Context.VIBRATOR_SERVICE) as Vibrator
                }
                vibrator.vibrate(VibrationEffect.createOneShot(90, VibrationEffect.DEFAULT_AMPLITUDE))
            } catch (_: Exception) {}
        }
    }
}

object Notifications {
    private const val CHANNEL = "abolfazlos_messages"
    fun show(context: Context, title: String, text: String) {
        if (!Prefs.getBool("notifications", true)) return
        try {
            val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            if (Build.VERSION.SDK_INT >= 26) {
                nm.createNotificationChannel(
                    NotificationChannel(CHANNEL, "پیام‌های Abolfazl.os", NotificationManager.IMPORTANCE_HIGH)
                )
            }
            val intent = Intent(context, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            }
            val pending = PendingIntent.getActivity(
                context, 0, intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            val notif = NotificationCompat.Builder(context, CHANNEL)
                .setSmallIcon(R.drawable.ic_launcher_foreground)
                .setContentTitle(title)
                .setContentText(text)
                .setStyle(NotificationCompat.BigTextStyle().bigText(text))
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setAutoCancel(true)
                .setContentIntent(pending)
                .build()
            NotificationManagerCompat.from(context).notify((System.currentTimeMillis() % 100000).toInt(), notif)
        } catch (_: Exception) {}
    }
}

fun shareText(context: Context, text: String) {
    val intent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_TEXT, text)
    }
    context.startActivity(Intent.createChooser(intent, "اشتراک‌گذاری").apply {
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    })
}

suspend fun checkForUpdate(): String = withContext(Dispatchers.IO) {
    try {
        val url = URL("https://api.github.com/repos/asadpoorab86/abolfazl-os-android/releases/latest")
        val conn = url.openConnection() as HttpURLConnection
        conn.connectTimeout = 8000; conn.readTimeout = 8000
        conn.setRequestProperty("Accept", "application/vnd.github+json")
        if (conn.responseCode == 404) return@withContext "هنوز نسخه منتشرشده‌ای در گیت‌هاب نیست؛ همین نسخه ۱.۰ آخرین است ✅"
        if (conn.responseCode != 200) return@withContext "بررسی آپدیت ناموفق بود (کد ${conn.responseCode})"
        val json = JSONObject(conn.inputStream.bufferedReader().readText())
        val tag = json.optString("tag_name", "")
        val name = json.optString("name", tag)
        if (tag.contains("1.0")) "همین نسخه ۱.۰ آخرین نسخه است ✅"
        else "نسخه جدید $name منتشر شده! از گیت‌هاب دانلودش کن: github.com/asadpoorab86/abolfazl-os-android/releases"
    } catch (e: Exception) {
        "بررسی آپدیت ناموفق بود؛ اینترنت را بررسی کن"
    }
}

@Composable
fun CommandPalette(onClose: () -> Unit, onNavigate: (Screen) -> Unit) {
    val p = LocalPalette.current
    var query by remember { mutableStateOf("") }
    val commands = listOf(
        Triple("خانه و گالری", "HOME", Screen.HOME), Triple("ترمینال تعاملی", "CLI", Screen.TERMINAL),
        Triple("مهارت‌های فنی", "SKILLS", Screen.SKILLS), Triple("پروژه‌های منتخب", "PROJECTS", Screen.PROJECTS),
        Triple("رادار موقعیت و نقشه", "MAP", Screen.MAP), Triple("مینی‌گیم مار سایبری", "GAME", Screen.SNAKE),
        Triple("جعبه‌ابزار دانشجویی و پومودورو", "TOOLS", Screen.TOOLS), Triple("فرم اطلاعات دانشجو", "FORM", Screen.FORM),
        Triple("گیم‌روم سایبری", "GAMEROOM", Screen.GAMEROOM), Triple("پیام‌رسان P2P", "CHAT", Screen.CHAT),
        Triple("حالت دسکتاپ", "DESKTOP", Screen.DESKTOP), Triple("دستیار هوشمند", "ASSISTANT", Screen.ASSISTANT),
        Triple("تم‌ها و تنظیمات", "SETTINGS", Screen.SETTINGS), Triple("منوی سیستم", "MENU", Screen.MENU)
    )
    val filtered = commands.filter { query.isBlank() || it.first.contains(query) || it.second.contains(query.uppercase()) }
    AlertDialog(
        onDismissRequest = onClose, containerColor = p.card,
        title = { Text("⌘ جستجوی سریع (Ctrl+K)", color = p.primary, fontWeight = FontWeight.Bold) },
        text = {
            Column {
                OutlinedTextField(query, { query = it }, placeholder = { Text("بخش موردنظر را جستجو کن...") },
                    singleLine = true, modifier = Modifier.fillMaxWidth())
                Spacer(Modifier.height(10.dp))
                LazyColumn(Modifier.heightIn(max = 380.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(filtered) { (label, tag, screen) ->
                        NeonCard(Modifier.fillMaxWidth(), onClick = { onNavigate(screen); onClose() }) {
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text(label, fontWeight = FontWeight.Bold)
                                Text(tag, color = p.secondary, style = MaterialTheme.typography.bodySmall)
                            }
                        }
                    }
                    if (filtered.isEmpty()) item { Text("بخشی پیدا نشد 🤔", color = Color(0xFF94A3B8)) }
                }
            }
        },
        confirmButton = { TextButton(onClick = onClose) { Text("بستن") } }
    )
}

@Composable
fun BiometricGate(onUnlocked: () -> Unit) {
    val p = LocalPalette.current
    val context = androidx.compose.ui.platform.LocalContext.current
    var error by remember { mutableStateOf("") }
    fun prompt() {
        val activity = context as? androidx.fragment.app.FragmentActivity
        if (activity == null) { onUnlocked(); return }
        val executor = androidx.core.content.ContextCompat.getMainExecutor(context)
        val bp = androidx.biometric.BiometricPrompt(activity, executor,
            object : androidx.biometric.BiometricPrompt.AuthenticationCallback() {
                override fun onAuthenticationSucceeded(result: androidx.biometric.BiometricPrompt.AuthenticationResult) { onUnlocked() }
                override fun onAuthenticationError(code: Int, msg: CharSequence) { error = msg.toString() }
            })
        val info = androidx.biometric.BiometricPrompt.PromptInfo.Builder()
            .setTitle("قفل Abolfazl.os 🔐")
            .setSubtitle("برای ورود، اثرانگشت یا رمز گوشی را تأیید کن")
            .setAllowedAuthenticators(
                androidx.biometric.BiometricManager.Authenticators.BIOMETRIC_WEAK or
                androidx.biometric.BiometricManager.Authenticators.DEVICE_CREDENTIAL
            )
            .build()
        try { bp.authenticate(info) } catch (e: Exception) { error = e.message ?: "خطا" }
    }
    LaunchedEffect(Unit) { prompt() }
    Column(
        Modifier.fillMaxSize().padding(24.dp),
        horizontalAlignment = androidx.compose.ui.Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text("🔐", style = MaterialTheme.typography.headlineLarge)
        Text("Abolfazl.os قفل است", style = MaterialTheme.typography.titleLarge, color = p.primary)
        if (error.isNotEmpty()) Text(error, color = Color(0xFFF87171))
        Spacer(Modifier.height(16.dp))
        NeonButton("باز کردن قفل با اثرانگشت / رمز گوشی", Modifier.fillMaxWidth()) { prompt() }
    }
}
