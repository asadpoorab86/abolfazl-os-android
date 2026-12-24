package ir.asadpoorab86.abolfazlos

import android.os.Bundle
import androidx.fragment.app.FragmentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp

enum class Screen { LOGIN, HOME, MENU, TERMINAL, SKILLS, PROJECTS, MAP, SNAKE, TOOLS, FORM, GAMEROOM, CHAT, DESKTOP, ASSISTANT, SETTINGS }

class MainActivity : FragmentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Prefs.init(this)
        if (android.os.Build.VERSION.SDK_INT >= 33) {
            requestPermissions(arrayOf(android.Manifest.permission.POST_NOTIFICATIONS), 7)
        }
        setContent { App() }
    }
}

@Composable
fun App() {
    var themeIdx by remember { mutableIntStateOf(Prefs.getInt("theme", 0).coerceIn(0, Palettes.lastIndex)) }
    var screen by remember { mutableStateOf(Screen.LOGIN) }
    var tourOpen by remember { mutableStateOf(false) }
    var paletteOpen by remember { mutableStateOf(false) }
    var bioUnlocked by remember { mutableStateOf(!Prefs.getBool("biometric_lock", false)) }
    val palette = Palettes[themeIdx]
    AbolfazlTheme(palette) {
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
            Surface(Modifier.fillMaxSize(), color = palette.bg) {
                if (!bioUnlocked) {
                    BiometricGate { bioUnlocked = true }
                } else if (screen == Screen.LOGIN) {
                    LoginScreen { screen = it }
                } else {
                    Scaffold(
                        containerColor = palette.bg,
                        topBar = { TopBar(screen, onTour = { tourOpen = true }, onSearch = { paletteOpen = true }, onAssistant = { screen = Screen.ASSISTANT }, onLock = { Prefs.putString("session", ""); screen = Screen.LOGIN }) },
                        bottomBar = { BottomNav(screen) { screen = it } }
                    ) { pad ->
                        Box(Modifier.padding(pad).fillMaxSize().background(palette.bg)) {
                            when (screen) {
                                Screen.HOME -> HomeScreen { screen = it }
                                Screen.MENU -> MenuScreen { screen = it }
                                Screen.TERMINAL -> TerminalScreen { screen = it }
                                Screen.SKILLS -> SkillsScreen()
                                Screen.PROJECTS -> ProjectsScreen()
                                Screen.MAP -> MapScreen()
                                Screen.SNAKE -> SnakeScreen()
                                Screen.TOOLS -> ToolsScreen()
                                Screen.FORM -> FormScreen()
                                Screen.GAMEROOM -> GameRoomScreen()
                                Screen.CHAT -> ChatScreen()
                                Screen.DESKTOP -> DesktopScreen { screen = it }
                                Screen.ASSISTANT -> AssistantScreen(onNavigate = { screen = it }, onTheme = { themeIdx = it; Prefs.putInt("theme", it) })
                                Screen.SETTINGS -> SettingsScreen(themeIdx) { themeIdx = it; Prefs.putInt("theme", it) }
                                Screen.LOGIN -> {}
                            }
                        }
                    }
                    if (tourOpen) TourDialog(onClose = { tourOpen = false }, onNavigate = { screen = it; tourOpen = false })
                    if (paletteOpen) CommandPalette(onClose = { paletteOpen = false }, onNavigate = { screen = it })
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TopBar(screen: Screen, onTour: () -> Unit, onSearch: () -> Unit, onAssistant: () -> Unit, onLock: () -> Unit) {
    val p = LocalPalette.current
    val titles = mapOf(Screen.HOME to "خانه", Screen.MENU to "منوی سیستم", Screen.TERMINAL to "ترمینال", Screen.SKILLS to "مهارت‌ها",
        Screen.PROJECTS to "پروژه‌ها", Screen.MAP to "رادار موقعیت", Screen.SNAKE to "مینی‌گیم مار", Screen.TOOLS to "جعبه‌ابزار دانشجویی",
        Screen.FORM to "فرم اطلاعات دانشجو", Screen.GAMEROOM to "گیم‌روم سایبری", Screen.CHAT to "پیام‌رسان",
        Screen.DESKTOP to "حالت دسکتاپ", Screen.ASSISTANT to "دستیار هوشمند", Screen.SETTINGS to "تنظیمات و تم‌ها")
    TopAppBar(
        title = { Column { Text("Abolfazl.os", style = MaterialTheme.typography.titleMedium, color = p.primary); Text(titles[screen] ?: "", style = MaterialTheme.typography.bodySmall, color = androidx.compose.ui.graphics.Color(0xFF94A3B8)) } },
        actions = {
            TextButton(onClick = onSearch) { Text("🔍") }
            TextButton(onClick = onTour) { Text("🎓 تور") }
            TextButton(onClick = onAssistant) { Text("🤖") }
            TextButton(onClick = onLock) { Text("🔒") }
        },
        colors = TopAppBarDefaults.topAppBarColors(containerColor = p.card)
    )
}

@Composable
fun BottomNav(screen: Screen, onSelect: (Screen) -> Unit) {
    val p = LocalPalette.current
    val items = listOf(
        Triple(Screen.HOME, "🏠", "خانه"), Triple(Screen.SKILLS, "⚡", "مهارت‌ها"),
        Triple(Screen.GAMEROOM, "🎮", "گیم‌روم"), Triple(Screen.CHAT, "💬", "پیام‌رسان"),
        Triple(Screen.MENU, "☰", "منو")
    )
    NavigationBar(containerColor = p.card) {
        items.forEach { (s, icon, label) ->
            NavigationBarItem(selected = screen == s, onClick = { onSelect(s) },
                icon = { Text(icon) }, label = { Text(label) },
                colors = NavigationBarItemDefaults.colors(selectedIconColor = p.primary, selectedTextColor = p.primary, indicatorColor = p.primary.copy(alpha = .18f)))
        }
    }
}
