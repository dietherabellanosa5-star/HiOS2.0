package com.hios.launcher

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material.icons.filled.BatteryFull
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.CropSquare
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.Minimize
import androidx.compose.material.icons.filled.PowerSettingsNew
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.roundToInt

enum class AppState { Boot, Lock, Login, Desktop }

private data class DesktopWindow(
    val id: Int,
    val title: String,
    val x: Float = 30f,
    val y: Float = 50f,
    val width: Float = 340f,
    val height: Float = 390f,
    val minimized: Boolean = false,
    val maximized: Boolean = false
)

private val WinText = Color(0xFF202B3C)
private val WinMuted = Color(0xFF667386)
private val WinBlue = Color(0xFF0067C0)
private val Glass = Color(0xF2F5F7FA)

@Composable
fun WindowsExperience(
    apps: List<AppEntry>,
    prefs: android.content.SharedPreferences,
    onLaunch: (String) -> Unit,
    onOpenAndroidSettings: () -> Unit
) {
    var state by remember { mutableStateOf(AppState.Boot) }
    LaunchedEffect(state) {
        if (state == AppState.Boot) {
            delay(2000)
            state = AppState.Lock
        }
    }
    MaterialTheme(colorScheme = lightColorScheme(primary = WinBlue, surface = Color(0xFFF3F6FA))) {
        Surface(Modifier.fillMaxSize(), color = Color.Black) {
            AnimatedContent(
                targetState = state,
                transitionSpec = {
                    (fadeIn(tween(420, easing = FastOutSlowInEasing)) +
                        scaleIn(initialScale = 0.985f, animationSpec = tween(420))) togetherWith
                        (fadeOut(tween(220)) + scaleOut(targetScale = 1.015f, animationSpec = tween(220)))
                },
                label = "Windows session"
            ) { page ->
                when (page) {
                    AppState.Boot -> BootScreen()
                    AppState.Lock -> LockScreen(onUnlock = { state = AppState.Login })
                    AppState.Login -> LoginScreen(onSignIn = { state = AppState.Desktop })
                    AppState.Desktop -> Desktop(
                        apps = apps,
                        prefs = prefs,
                        onLaunch = onLaunch,
                        onSettings = onOpenAndroidSettings
                    )
                }
            }
        }
    }
}

@Composable
private fun BootScreen() {
    var angle by remember { mutableFloatStateOf(0f) }
    LaunchedEffect(Unit) {
        while (true) { angle = (angle + 9f) % 360f; delay(16) }
    }
    Box(Modifier.fillMaxSize().background(Color(0xFF050608)), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            WindowsLogo(72.dp)
            Spacer(Modifier.height(54.dp))
            CircularProgressIndicator(
                modifier = Modifier.size(22.dp),
                color = Color.White.copy(alpha = 0.9f),
                strokeWidth = 2.dp
            )
        }
    }
}

@Composable
private fun WindowsLogo(size: androidx.compose.ui.unit.Dp) {
    Canvas(Modifier.size(size)) {
        val gap = this.size.minDimension * 0.055f
        val paneW = (this.size.width - gap) / 2f
        val paneH = (this.size.height - gap) / 2f
        val blue = Color(0xFF00A4EF)
        drawRect(blue, Offset(0f, 0f), androidx.compose.ui.geometry.Size(paneW, paneH))
        drawRect(blue, Offset(paneW + gap, 0f), androidx.compose.ui.geometry.Size(paneW, paneH))
        drawRect(blue, Offset(0f, paneH + gap), androidx.compose.ui.geometry.Size(paneW, paneH))
        drawRect(blue, Offset(paneW + gap, paneH + gap), androidx.compose.ui.geometry.Size(paneW, paneH))
    }
}

/** Abstract Bloom-inspired wallpaper drawn locally; no network image is required. */
@Composable
private fun BloomWallpaper(modifier: Modifier = Modifier) {
    Box(modifier.background(Color(0xFF06152D))) {
        Canvas(Modifier.fillMaxSize()) {
            drawRect(Brush.linearGradient(listOf(Color(0xFF07152E), Color(0xFF0B3974), Color(0xFF07152D))))
            val w = size.width
            val h = size.height
            val glow = Offset(w * 0.53f, h * 0.47f)
            drawCircle(Brush.radialGradient(listOf(Color(0xFF7BD7FF).copy(alpha = .78f), Color(0xFF1676C8).copy(alpha = .25f), Color.Transparent), glow, size.minDimension * .8f), size.minDimension * .8f, glow)
            val petals = listOf(
                Triple(Offset(w * .52f, h * .49f), Offset(w * .17f, h * .17f), Color(0xFF4BB8F4)),
                Triple(Offset(w * .52f, h * .49f), Offset(w * .88f, h * .20f), Color(0xFFB6E8FF)),
                Triple(Offset(w * .52f, h * .49f), Offset(w * .92f, h * .80f), Color(0xFF2D80D0)),
                Triple(Offset(w * .52f, h * .49f), Offset(w * .12f, h * .83f), Color(0xFF174E9A))
            )
            petals.forEachIndexed { i, petal ->
                val p = Path().apply {
                    moveTo(glow.x, glow.y)
                    cubicTo(petal.second.x, glow.y - h * .34f, petal.second.x + w * .12f, petal.second.y, petal.second.x, petal.second.y)
                    cubicTo(petal.second.x - w * .12f, petal.second.y + h * .10f, glow.x - w * .13f, glow.y + h * .10f, glow.x, glow.y)
                    close()
                }
                drawPath(p, Brush.linearGradient(listOf(petal.third.copy(alpha = .95f), Color(0xFF06152D).copy(alpha = .22f)), start = glow, end = petal.second))
                drawPath(p, Color.White.copy(alpha = .15f), style = Stroke(width = 1.2.dp.toPx()))
            }
            drawCircle(Color.White.copy(alpha = .16f), radius = size.minDimension * .018f, center = glow)
        }
    }
}

@Composable
private fun LiveClock(big: Boolean, color: Color = Color.White) {
    var now by remember { mutableStateOf(Date()) }
    LaunchedEffect(Unit) { while (true) { now = Date(); delay(1000) } }
    val time = remember(now) { SimpleDateFormat(if (big) "h:mm" else "h:mm a", Locale.getDefault()).format(now) }
    val date = remember(now) { SimpleDateFormat("EEEE, MMMM d", Locale.getDefault()).format(now) }
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(time, color = color, fontSize = if (big) 72.sp else 11.sp, fontWeight = FontWeight.Light, letterSpacing = (-2).sp)
        if (big) Text(date, color = color.copy(alpha = .94f), fontSize = 16.sp)
    }
}

@Composable
private fun LockScreen(onUnlock: () -> Unit) {
    var dragDistance by remember { mutableFloatStateOf(0f) }
    Box(Modifier.fillMaxSize().pointerInput(Unit) {
        detectVerticalDragGestures(
            onVerticalDrag = { _, dy -> dragDistance += dy; if (dragDistance < -65f) { dragDistance = 0f; onUnlock() } },
            onDragEnd = { dragDistance = 0f }
        )
    }.clickable { onUnlock() }) {
        BloomWallpaper(Modifier.fillMaxSize())
        Box(Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Color.Black.copy(.08f), Color.Transparent, Color.Black.copy(.35f)))))
        Column(Modifier.align(Alignment.TopCenter).padding(top = 90.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            LiveClock(big = true)
        }
        Column(Modifier.align(Alignment.BottomCenter).padding(bottom = 38.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(Icons.Default.KeyboardArrowUp, null, tint = Color.White, modifier = Modifier.size(32.dp))
            Text("Swipe up or tap to unlock", color = Color.White, fontSize = 13.sp)
        }
    }
}

@Composable
private fun LoginScreen(onSignIn: () -> Unit) {
    var password by remember { mutableStateOf("") }
    Box(Modifier.fillMaxSize()) {
        BloomWallpaper(Modifier.fillMaxSize())
        Box(Modifier.fillMaxSize().background(Color(0x55030B18)))
        Surface(
            modifier = Modifier.align(Alignment.Center).fillMaxWidth(.88f).widthIn(max = 390.dp),
            shape = RoundedCornerShape(8.dp),
            color = Color(0xDDF4F7FC),
            shadowElevation = 26.dp
        ) {
            Column(Modifier.padding(horizontal = 30.dp, vertical = 28.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Surface(Modifier.size(82.dp), shape = CircleShape, color = Color(0xFFE2EAF4)) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(Icons.Default.AccountCircle, null, tint = Color(0xFF7891AD), modifier = Modifier.size(72.dp))
                    }
                }
                Spacer(Modifier.height(15.dp))
                Text("Enzo", color = WinText, fontSize = 23.sp, fontWeight = FontWeight.Medium)
                Text("Welcome", color = WinMuted, fontSize = 13.sp)
                Spacer(Modifier.height(24.dp))
                OutlinedTextField(
                    value = password,
                    onValueChange = { password = it },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    placeholder = { Text("Password") },
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions.Default,
                    shape = RoundedCornerShape(4.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = WinBlue,
                        unfocusedBorderColor = Color(0xFF9BAABD),
                        focusedContainerColor = Color.White,
                        unfocusedContainerColor = Color.White
                    )
                )
                Spacer(Modifier.height(12.dp))
                Button(onClick = onSignIn, modifier = Modifier.fillMaxWidth().height(44.dp), shape = RoundedCornerShape(4.dp)) {
                    Text("Sign in", fontWeight = FontWeight.SemiBold)
                }
                TextButton(onClick = onSignIn) { Text("Skip for testing", color = WinBlue, fontSize = 12.sp) }
            }
        }
    }
}

@Composable
private fun Desktop(apps: List<AppEntry>, prefs: android.content.SharedPreferences, onLaunch: (String) -> Unit, onSettings: () -> Unit) {
    val windows = remember { mutableStateListOf<DesktopWindow>() }
    var id by remember { mutableIntStateOf(0) }
    var startOpen by remember { mutableStateOf(false) }
    var searchOpen by remember { mutableStateOf(false) }
    var quickSettingsOpen by remember { mutableStateOf(false) }
    var desktopContext by remember { mutableStateOf<Offset?>(null) }
    var settingsSection by remember { mutableStateOf("System") }
    var desktopTheme by remember { mutableStateOf(prefs.getString("desktop_theme", "Light") ?: "Light") }
    var wallpaperChoice by remember { mutableStateOf(prefs.getString("desktop_wallpaper", "Bloom") ?: "Bloom") }
    var launcherScalePercent by remember { mutableIntStateOf(prefs.getInt("launcher_ui_scale_percent", 75).coerceIn(45, 120)) }
    val baseDensity = LocalDensity.current
    CompositionLocalProvider(LocalDensity provides Density(baseDensity.density * (launcherScalePercent / 100f), baseDensity.fontScale)) {
    fun openWindow(title: String) {
        windows.removeAll { it.title == title && title == "Settings" }
        windows.add(DesktopWindow(id = ++id, title = title))
        startOpen = false
        searchOpen = false
    }
    BoxWithConstraints(Modifier.fillMaxSize().pointerInput(Unit) {
        detectTapGestures(onLongPress = { desktopContext = it }, onTap = { if (desktopContext != null) desktopContext = null })
    }) {
        if (wallpaperChoice == "Bloom") BloomWallpaper(Modifier.fillMaxSize())
        else Box(Modifier.fillMaxSize().background(when (wallpaperChoice) { "Blue" -> Brush.linearGradient(listOf(Color(0xFF071C3D), Color(0xFF1768A8))); "Purple" -> Brush.linearGradient(listOf(Color(0xFF21133D), Color(0xFF7651A8))); else -> Brush.linearGradient(listOf(Color(0xFF17202D), Color(0xFF34465C))) }))
        Column(Modifier.align(Alignment.TopStart).padding(12.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
            DesktopIcon("This PC", "pc") { openWindow("File Explorer") }
            DesktopIcon("Recycle Bin", "bin") { openWindow("Recycle Bin") }
            DesktopIcon("Settings", "settings") { openWindow("Settings") }
        }
        windows.forEach { win ->
            if (!win.minimized) key(win.id) {
                AppWindow(
                    window = win, screenWidth = maxWidth, screenHeight = maxHeight,
                    onChange = { updated -> val i = windows.indexOfFirst { it.id == win.id }; if (i >= 0) windows[i] = updated },
                    onClose = { windows.removeAll { it.id == win.id } },
                    onMinimize = { val i = windows.indexOfFirst { it.id == win.id }; if (i >= 0) windows[i] = windows[i].copy(minimized = true) },
                    onMaximize = { val i = windows.indexOfFirst { it.id == win.id }; if (i >= 0) windows[i] = windows[i].copy(maximized = !win.maximized) },
                    onFocus = { val i = windows.indexOfFirst { it.id == win.id }; if (i >= 0 && i != windows.lastIndex) { val focused = windows.removeAt(i); windows.add(focused) } },
                    settingsSection = settingsSection,
                    onSettingsSection = { settingsSection = it },
                    desktopTheme = desktopTheme,
                    onDesktopTheme = { desktopTheme = it; prefs.edit().putString("desktop_theme", it).apply() },
                    wallpaperChoice = wallpaperChoice,
                    onWallpaperChoice = { wallpaperChoice = it; prefs.edit().putString("desktop_wallpaper", it).apply() },
                    launcherScalePercent = launcherScalePercent,
                    onLauncherScalePercent = { value -> launcherScalePercent = value.coerceIn(320, 600); prefs.edit().putInt("launcher_ui_scale_percent", launcherScalePercent).apply() }
                )
            }
        }
        if (searchOpen) SearchFlyout(apps, onLaunch = { onLaunch(it.packageName); searchOpen = false }, modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 66.dp))
        if (startOpen) StartMenu(
            apps = apps,
            onLaunch = { onLaunch(it.packageName); startOpen = false },
            onExplorer = { openWindow("File Explorer") },
            onSettings = { openWindow("Settings") },
            modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 66.dp),
            dark = desktopTheme == "Dark"
        )
        Taskbar(
            onStart = { startOpen = !startOpen; searchOpen = false },
            onSearch = { searchOpen = !searchOpen; startOpen = false },
            onExplorer = { openWindow("File Explorer") },
            onEdge = {
                val browser = apps.firstOrNull { it.name.contains("edge", true) || it.name.contains("chrome", true) || it.name.contains("browser", true) }
                if (browser != null) onLaunch(browser.packageName) else openWindow("Microsoft Edge")
            },
            onStore = { openWindow("Microsoft Store") },
            dark = desktopTheme == "Dark",
            onQuickSettings = { quickSettingsOpen = !quickSettingsOpen; startOpen = false; searchOpen = false }
        )
        if (quickSettingsOpen) QuickSettingsFlyout(
            dark = desktopTheme == "Dark",
            modifier = Modifier.align(Alignment.BottomEnd).padding(end = 10.dp, bottom = 62.dp),
            onClose = { quickSettingsOpen = false },
            onSettings = { quickSettingsOpen = false; openWindow("Settings") }
        )
        desktopContext?.let { point ->
            DesktopContextMenu(
                dark = desktopTheme == "Dark",
                modifier = Modifier.offset { IntOffset(point.x.roundToInt().coerceAtLeast(4), point.y.roundToInt().coerceAtLeast(4)) },
                onDismiss = { desktopContext = null },
                onExplorer = { desktopContext = null; openWindow("File Explorer") },
                onPersonalize = { desktopContext = null; settingsSection = "Personalization"; openWindow("Settings") }
            )
        }
        val minimized = windows.filter { it.minimized }
        if (minimized.isNotEmpty()) Row(Modifier.align(Alignment.BottomStart).padding(start = 8.dp, bottom = 62.dp)) {
            minimized.forEach { win -> TextButton(onClick = { val i = windows.indexOfFirst { it.id == win.id }; if (i >= 0) windows[i] = windows[i].copy(minimized = false) }) { Text(win.title, color = Color.White, fontSize = 10.sp) } }
        }
    }
    }
}

@Composable
private fun DesktopIcon(title: String, kind: String, onClick: () -> Unit) {
    Column(Modifier.width(76.dp).clip(RoundedCornerShape(5.dp)).clickable(onClick = onClick).padding(4.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        val icon = when (kind) { "settings" -> Icons.Default.Settings; "bin" -> Icons.Default.Delete; else -> Icons.Default.Folder }
        Icon(icon, title, tint = if (kind == "bin") Color(0xFFBCEBFF) else Color.White, modifier = Modifier.size(34.dp))
        Text(title, color = Color.White, fontSize = 10.sp, textAlign = TextAlign.Center, maxLines = 2)
    }
}

@Composable
private fun androidx.compose.foundation.layout.BoxScope.Taskbar(onStart: () -> Unit, onSearch: () -> Unit, onExplorer: () -> Unit, onEdge: () -> Unit, onStore: () -> Unit, dark: Boolean = false, onQuickSettings: () -> Unit) {
    Box(Modifier.fillMaxWidth().height(54.dp).align(Alignment.BottomCenter).background(if (dark) Color(0xE6262C35) else Color(0xEAF1F5FA))) {
        Row(Modifier.align(Alignment.Center), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(2.dp)) {
            TaskIcon(onStart, "Start") { WindowsLogo(22.dp) }
            TaskIcon(onSearch, "Search") { Icon(Icons.Default.Search, null, tint = if (dark) Color.White else WinText, modifier = Modifier.size(21.dp)) }
            TaskIcon(onExplorer, "File Explorer") { Icon(Icons.Default.Folder, null, tint = Color(0xFFE5B84B), modifier = Modifier.size(22.dp)) }
            TaskIcon(onEdge, "Microsoft Edge") { Icon(Icons.Default.Public, null, tint = Color(0xFF1AA6C7), modifier = Modifier.size(22.dp)) }
            TaskIcon(onStore, "Microsoft Store") { Icon(Icons.Default.ShoppingBag, null, tint = Color(0xFF2477C8), modifier = Modifier.size(21.dp)) }
        }
        Row(Modifier.align(Alignment.CenterEnd).clip(RoundedCornerShape(5.dp)).clickable(onClick = onQuickSettings).padding(horizontal = 7.dp, vertical = 5.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            Icon(Icons.Default.Wifi, "Network", tint = if (dark) Color.White else WinText, modifier = Modifier.size(15.dp))
            Icon(Icons.Default.BatteryFull, "Battery", tint = if (dark) Color.White else WinText, modifier = Modifier.size(16.dp))
            LiveClock(big = false, color = if (dark) Color.White else WinText)
        }
    }
}

@Composable
private fun TaskIcon(onClick: () -> Unit, description: String, content: @Composable () -> Unit) {
    Box(Modifier.size(42.dp).clip(RoundedCornerShape(5.dp)).clickable(onClick = onClick), contentAlignment = Alignment.Center) {
        content()
    }
}

@Composable
private fun StartMenu(apps: List<AppEntry>, onLaunch: (AppEntry) -> Unit, onExplorer: () -> Unit, onSettings: () -> Unit, modifier: Modifier = Modifier, dark: Boolean = false) {
    val textColor = if (dark) Color(0xFFF1F4F8) else WinText
    val mutedColor = if (dark) Color(0xFFB8C2D0) else WinMuted
    var query by remember { mutableStateOf("") }
    var showAllApps by remember { mutableStateOf(false) }
    val pinnedNames = listOf("Edge", "File Explorer", "Settings", "Store", "Photos", "Calculator", "Notepad", "Camera")
    val pinned = pinnedNames.mapNotNull { name -> apps.firstOrNull { it.name.contains(name, true) } }.distinctBy { it.packageName }.take(8)
    val filtered = apps.filter { it.name.contains(query, true) }.take(12)
    Surface(
        modifier = modifier.fillMaxWidth(.94f).widthIn(max = 560.dp).heightIn(max = 470.dp),
        shape = RoundedCornerShape(9.dp),
        color = if (dark) Color(0xF22B313B) else Color(0xF2F2F5F9),
        shadowElevation = 28.dp,
        border = androidx.compose.foundation.BorderStroke(1.dp, Color.White.copy(alpha = .8f))
    ) {
        Column(Modifier.padding(horizontal = 24.dp, vertical = 20.dp)) {
            Surface(color = if (dark) Color(0xFF3A424E) else Color.White, shape = RoundedCornerShape(5.dp), modifier = Modifier.fillMaxWidth().height(38.dp)) {
                Row(Modifier.padding(horizontal = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Search, null, tint = Color(0xFF53657A), modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(10.dp))
                    Box(Modifier.weight(1f)) {
                        if (query.isEmpty()) Text("Search for apps, settings, and documents", color = Color(0xFF7C8998), fontSize = 12.sp)
                        BasicTextField(value = query, onValueChange = { query = it }, singleLine = true, textStyle = androidx.compose.ui.text.TextStyle(color = textColor, fontSize = 12.sp), modifier = Modifier.fillMaxWidth())
                    }
                }
            }
            Spacer(Modifier.height(19.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(if (query.isEmpty()) "Pinned" else "Search results", color = textColor, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
                Text(if (showAllApps) "Pinned  ‹" else "All apps  ›", color = WinBlue, fontSize = 11.sp, modifier = Modifier.clip(RoundedCornerShape(4.dp)).clickable { showAllApps = !showAllApps }.padding(5.dp))
            }
            Spacer(Modifier.height(10.dp))
            val displayed = if (query.isNotEmpty()) filtered else if (showAllApps) apps.take(40) else pinned
            LazyVerticalGrid(columns = GridCells.Fixed(4), modifier = Modifier.heightIn(min = 118.dp, max = 170.dp), horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                items(displayed, key = { it.packageName }) { app ->
                    Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(5.dp)).clickable { onLaunch(app) }.padding(vertical = 8.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        AppIcon(app, 31)
                        Spacer(Modifier.height(5.dp))
                        Text(app.name, color = textColor, fontSize = 9.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                }
            }
            Spacer(Modifier.height(12.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Recommended", color = textColor, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
            }
            Spacer(Modifier.height(7.dp))
            Row(Modifier.fillMaxWidth().clickable(onClick = onExplorer).padding(vertical = 5.dp), verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Folder, null, tint = Color(0xFFE2B54B), modifier = Modifier.size(27.dp))
                Spacer(Modifier.width(10.dp))
                Column {
                    Text("File Explorer", color = WinText, fontSize = 11.sp)
                    Text("Recently opened", color = mutedColor, fontSize = 9.sp)
                }
            }
            Row(Modifier.fillMaxWidth().clickable(onClick = onSettings).padding(vertical = 5.dp), verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Settings, null, tint = Color(0xFF65758A), modifier = Modifier.size(27.dp))
                Spacer(Modifier.width(10.dp))
                Column {
                    Text("Settings", color = WinText, fontSize = 11.sp)
                    Text("System settings", color = mutedColor, fontSize = 9.sp)
                }
            }
            Spacer(Modifier.weight(1f, fill = false))
            HorizontalDivider(color = Color(0xFFDDE3EA))
            Row(Modifier.fillMaxWidth().padding(top = 9.dp), verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.AccountCircle, null, tint = Color(0xFF6E829A), modifier = Modifier.size(28.dp))
                Spacer(Modifier.width(8.dp))
                Text("Enzo", color = WinText, fontSize = 11.sp, modifier = Modifier.weight(1f))
                Icon(Icons.Default.PowerSettingsNew, "Power", tint = WinText, modifier = Modifier.size(19.dp))
            }
        }
    }
}

@Composable
private fun SearchFlyout(apps: List<AppEntry>, onLaunch: (AppEntry) -> Unit, modifier: Modifier = Modifier) {
    var query by remember { mutableStateOf("") }
    val results = apps.filter { it.name.contains(query, true) }.take(7)
    Surface(modifier.fillMaxWidth(.92f).widthIn(max = 520.dp), shape = RoundedCornerShape(9.dp), color = Color(0xF2F2F5F9), shadowElevation = 24.dp) {
        Column(Modifier.padding(16.dp)) {
            OutlinedTextField(value = query, onValueChange = { query = it }, modifier = Modifier.fillMaxWidth(), singleLine = true, placeholder = { Text("Search") }, leadingIcon = { Icon(Icons.Default.Search, null) })
            results.forEach { app -> Row(Modifier.fillMaxWidth().clickable { onLaunch(app) }.padding(7.dp), verticalAlignment = Alignment.CenterVertically) { AppIcon(app, 28); Spacer(Modifier.width(10.dp)); Text(app.name, color = WinText, fontSize = 12.sp) } }
        }
    }
}


@Composable
private fun DesktopContextMenu(
    dark: Boolean,
    modifier: Modifier = Modifier,
    onDismiss: () -> Unit,
    onExplorer: () -> Unit,
    onPersonalize: () -> Unit
) {
    val fg = if (dark) Color(0xFFF4F6F9) else WinText
    Surface(
        modifier = modifier.width(190.dp).shadow(18.dp, RoundedCornerShape(7.dp)),
        shape = RoundedCornerShape(7.dp),
        color = if (dark) Color(0xF22B313B) else Color(0xF7F8FAFC),
        border = androidx.compose.foundation.BorderStroke(1.dp, Color.White.copy(alpha = .55f))
    ) {
        Column(Modifier.padding(5.dp)) {
            listOf("View", "Sort by", "Refresh").forEach { label ->
                Text(label, color = fg, fontSize = 11.sp, modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(4.dp)).clickable { onDismiss() }.padding(horizontal = 10.dp, vertical = 8.dp))
            }
            HorizontalDivider(color = WinMuted.copy(alpha = .25f))
            Text("Open File Explorer", color = fg, fontSize = 11.sp, modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(4.dp)).clickable(onClick = onExplorer).padding(horizontal = 10.dp, vertical = 8.dp))
            Text("Personalize", color = fg, fontSize = 11.sp, modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(4.dp)).clickable(onClick = onPersonalize).padding(horizontal = 10.dp, vertical = 8.dp))
            Text("Display settings", color = fg, fontSize = 11.sp, modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(4.dp)).clickable(onClick = onPersonalize).padding(horizontal = 10.dp, vertical = 8.dp))
        }
    }
}

@Composable
private fun QuickSettingsFlyout(
    dark: Boolean,
    modifier: Modifier = Modifier,
    onClose: () -> Unit,
    onSettings: () -> Unit
) {
    val fg = if (dark) Color(0xFFF3F5F8) else WinText
    val panel = if (dark) Color(0xF22B313B) else Color(0xF7F4F7FB)
    var wifi by remember { mutableStateOf(true) }
    var bluetooth by remember { mutableStateOf(false) }
    var batterySaver by remember { mutableStateOf(false) }
    Surface(modifier.width(300.dp).shadow(22.dp, RoundedCornerShape(12.dp)), shape = RoundedCornerShape(12.dp), color = panel) {
        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                QuickTile("Wi-Fi", wifi, { wifi = !wifi }, fg)
                QuickTile("Bluetooth", bluetooth, { bluetooth = !bluetooth }, fg)
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                QuickTile("Battery saver", batterySaver, { batterySaver = !batterySaver }, fg)
                QuickTile("Airplane mode", false, {}, fg)
            }
            Text("Brightness", color = fg, fontSize = 11.sp)
            var brightness by remember { mutableFloatStateOf(.72f) }
            Slider(value = brightness, onValueChange = { brightness = it })
            Text("Volume", color = fg, fontSize = 11.sp)
            var volume by remember { mutableFloatStateOf(.65f) }
            Slider(value = volume, onValueChange = { volume = it })
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Accessibility  •  Settings", color = fg, fontSize = 10.sp, modifier = Modifier.weight(1f).clickable(onClick = onSettings))
                TextButton(onClick = onClose) { Text("Done") }
            }
        }
    }
}

@Composable
private fun QuickTile(label: String, enabled: Boolean, onClick: () -> Unit, fg: Color) {
    Surface(
        modifier = Modifier.width(132.dp).height(62.dp).clickable(onClick = onClick),
        shape = RoundedCornerShape(8.dp),
        color = if (enabled) Color(0xFF0067C0) else Color(0xFF8995A5).copy(alpha = .22f)
    ) {
        Box(Modifier.padding(9.dp), contentAlignment = Alignment.CenterStart) {
            Text(label, color = if (enabled) Color.White else fg, fontSize = 11.sp, fontWeight = FontWeight.Medium)
        }
    }
}

@Composable
private fun AppIcon(app: AppEntry, size: Int) {
    Surface(Modifier.size(size.dp), shape = RoundedCornerShape(7.dp), color = Color(0xFFE8EDF4)) {
        androidx.compose.ui.viewinterop.AndroidView(factory = { context -> android.widget.ImageView(context).apply { scaleType = android.widget.ImageView.ScaleType.FIT_CENTER; setPadding(4,4,4,4); setImageDrawable(app.icon) } }, update = { it.setImageDrawable(app.icon) }, modifier = Modifier.fillMaxSize())
    }
}

@Composable
private fun AppWindow(window: DesktopWindow, screenWidth: androidx.compose.ui.unit.Dp, screenHeight: androidx.compose.ui.unit.Dp, onChange: (DesktopWindow) -> Unit, onClose: () -> Unit, onMinimize: () -> Unit, onMaximize: () -> Unit, onFocus: () -> Unit, settingsSection: String, onSettingsSection: (String) -> Unit, desktopTheme: String, onDesktopTheme: (String) -> Unit, wallpaperChoice: String, onWallpaperChoice: (String) -> Unit, launcherScalePercent: Int, onLauncherScalePercent: (Int) -> Unit) {
    val density = LocalDensity.current
    val width = if (window.maximized) screenWidth else window.width.dp.coerceAtMost(screenWidth)
    val height = if (window.maximized) screenHeight - 54.dp else window.height.dp.coerceAtMost(screenHeight - 54.dp)
    val x = if (window.maximized) 0f else window.x
    val y = if (window.maximized) 0f else window.y
    Surface(Modifier.offset { IntOffset(with(density) { x.dp.roundToPx() }, with(density) { y.dp.roundToPx() }) }.width(width).height(height).shadow(24.dp, RoundedCornerShape(8.dp)).pointerInput(window.id) { androidx.compose.foundation.gestures.detectTapGestures(onTap = { onFocus() }) }, shape = RoundedCornerShape(8.dp), color = if (desktopTheme == "Dark") Color(0xFF20252D) else Color(0xFFF8FAFD)) {
        Box(Modifier.fillMaxSize()) {
        Column(Modifier.fillMaxSize()) {
            Row(Modifier.fillMaxWidth().height(42.dp).background(if (desktopTheme == "Dark") Color(0xFF303743) else Color(0xFFF0F3F8)).pointerInput(window.id) {
                var px = window.x; var py = window.y
                detectDragGestures { change, drag -> change.consume(); with(density) { px += drag.x.toDp().value; py += drag.y.toDp().value }; onChange(window.copy(x = px.coerceIn(0f, screenWidth.value - 100f), y = py.coerceIn(0f, screenHeight.value - 100f))) }
            }, verticalAlignment = Alignment.CenterVertically) {
                Spacer(Modifier.width(14.dp))
                Text(window.title, color = if (desktopTheme == "Dark") Color.White else WinText, fontSize = 12.sp, modifier = Modifier.weight(1f))
                IconButton(onClick = onMinimize, modifier = Modifier.size(38.dp)) { Icon(Icons.Default.Minimize, "Minimize", tint = if (desktopTheme == "Dark") Color.White else WinText, modifier = Modifier.size(16.dp)) }
                IconButton(onClick = onMaximize, modifier = Modifier.size(38.dp)) { Icon(Icons.Default.CropSquare, "Maximize", tint = if (desktopTheme == "Dark") Color.White else WinText, modifier = Modifier.size(15.dp)) }
                IconButton(onClick = onClose, modifier = Modifier.size(38.dp)) { Icon(Icons.Default.Close, "Close", tint = if (desktopTheme == "Dark") Color.White else WinText, modifier = Modifier.size(16.dp)) }
            }
            Column(Modifier.fillMaxSize().padding(18.dp)) {
                when (window.title) {
                    "Settings" -> WindowsSettingsApp(settingsSection, onSettingsSection, desktopTheme, onDesktopTheme, wallpaperChoice, onWallpaperChoice, launcherScalePercent, onLauncherScalePercent)
                    "File Explorer" -> {
                        Text("Home", color = WinText, fontSize = 21.sp, fontWeight = FontWeight.SemiBold)
                        Spacer(Modifier.height(15.dp))
                        listOf("Desktop", "Documents", "Downloads", "Pictures", "Music", "Videos").forEach { folder -> Row(Modifier.fillMaxWidth().padding(vertical = 7.dp), verticalAlignment = Alignment.CenterVertically) { Icon(Icons.Default.Folder, null, tint = Color(0xFFE1B34A)); Spacer(Modifier.width(12.dp)); Text(folder, color = WinText, fontSize = 13.sp) } }
                    }
                    else -> {
                        Text(window.title, color = WinText, fontSize = 21.sp, fontWeight = FontWeight.SemiBold)
                        Text("This is a launcher window. Android apps open in their own Android activity.", color = WinMuted, fontSize = 12.sp)
                    }
                }
            }
        }
        if (!window.maximized) {
            Box(Modifier.align(Alignment.BottomEnd).size(26.dp)
                .pointerInput(window.id) {
                    detectDragGestures { change, drag ->
                        change.consume()
                        with(density) {
                            onChange(window.copy(
                                width = (window.width + drag.x.toDp().value).coerceIn(240f, (screenWidth - x.dp).value),
                                height = (window.height + drag.y.toDp().value).coerceIn(220f, (screenHeight - y.dp - 54.dp).value)
                            ))
                        }
                    }
                }, contentAlignment = Alignment.Center) {
                Text("◢", color = WinMuted.copy(alpha = .75f), fontSize = 16.sp)
            }
        }
        }
    }
}


private val settingsSections = listOf(
    "System", "Bluetooth & devices", "Network & internet", "Personalization",
    "Apps", "Accounts", "Time & language", "Gaming", "Accessibility",
    "Privacy & security", "Windows Update"
)

@Composable
private fun WindowsSettingsApp(
    section: String,
    onSection: (String) -> Unit,
    theme: String,
    onTheme: (String) -> Unit,
    wallpaper: String,
    onWallpaper: (String) -> Unit,
    launcherScalePercent: Int,
    onLauncherScalePercent: (Int) -> Unit
) {
    val dark = theme == "Dark"
    val fg = if (dark) Color(0xFFF2F4F8) else Color(0xFF202B3C)
    val muted = if (dark) Color(0xFFB4BECC) else Color(0xFF657386)
    val panel = if (dark) Color(0xFF2B313B) else Color(0xFFFFFFFF)
    Row(Modifier.fillMaxSize().background(if (dark) Color(0xFF20252D) else Color(0xFFF3F6FA))) {
        Column(
            Modifier.width(112.dp).fillMaxHeight().background(if (dark) Color(0xFF252B34) else Color(0xFFE9EEF5)).padding(7.dp)
        ) {
            Text("Settings", color = fg, fontSize = 16.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(5.dp))
            Text("Find a setting", color = muted, fontSize = 9.sp, modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(5.dp)).background(panel).padding(7.dp))
            Spacer(Modifier.height(7.dp))
            androidx.compose.foundation.lazy.LazyColumn(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                items(settingsSections) { item ->
                    val selected = item == section || (item == "System" && section in listOf("Display", "Scale"))
                    Text(
                        item,
                        color = fg,
                        fontSize = 9.sp,
                        maxLines = 2,
                        modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(5.dp))
                            .background(if (selected) Color(0x223A8DE0) else Color.Transparent)
                            .clickable { onSection(item) }.padding(horizontal = 6.dp, vertical = 8.dp)
                    )
                }
            }
        }
        androidx.compose.foundation.lazy.LazyColumn(
            Modifier.weight(1f).fillMaxHeight().padding(horizontal = 10.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(9.dp)
        ) {
            item {
                Text(section, color = fg, fontSize = 20.sp, fontWeight = FontWeight.SemiBold)
                Text(when (section) {
                    "Personalization" -> "Background, colors, themes and taskbar"
                    "System" -> "Display, sound, notifications and power"
                    "Bluetooth & devices" -> "Devices, printers and connected hardware"
                    "Network & internet" -> "Wi-Fi, mobile hotspot and data usage"
                    "Apps" -> "Installed apps and default applications"
                    "Accounts" -> "Your account and sign-in options"
                    "Time & language" -> "Language, region and date"
                    "Gaming" -> "Game mode and capture preferences"
                    "Accessibility" -> "Text size, visual effects and interaction"
                    "Privacy & security" -> "App permissions and device security"
                    else -> "Keep your desktop experience up to date"
                }, color = muted, fontSize = 9.sp)
            }
            if (section == "System") {
                item {
                    Text("Display", color = fg, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                    Surface(color = panel, shape = RoundedCornerShape(8.dp), modifier = Modifier.fillMaxWidth().clickable { onSection("Display") }) {
                        Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                            Column(Modifier.weight(1f)) {
                                Text("Display", color = fg, fontSize = 11.sp, fontWeight = FontWeight.Medium)
                                Text("Scale, layout and launcher sizing", color = muted, fontSize = 9.sp)
                            }
                            Text("›", color = muted, fontSize = 20.sp)
                        }
                    }
                }
            } else if (section == "Display") {
                item {
                    Text("Scale & layout", color = fg, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                    Surface(color = panel, shape = RoundedCornerShape(8.dp), modifier = Modifier.fillMaxWidth().clickable { onSection("Scale") }) {
                        Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                            Column(Modifier.weight(1f)) {
                                Text("Scale", color = fg, fontSize = 11.sp, fontWeight = FontWeight.Medium)
                                Text("Change the size of text, interface and other launcher items", color = muted, fontSize = 9.sp)
                            }
                            Text("${launcherScalePercent} dp  ›", color = fg, fontSize = 10.sp)
                        }
                    }
                    Text("This changes the launcher interface only. Android's system display size remains unchanged.", color = muted, fontSize = 9.sp, lineHeight = 13.sp)
                }
            } else if (section == "Scale") {
                item {
                    Text("Interface scale", color = fg, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                    Text("Choose how large the Windows-style desktop appears. Smaller percentages make the whole launcher more compact.", color = muted, fontSize = 10.sp, lineHeight = 14.sp)
                    Spacer(Modifier.height(10.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("${launcherScalePercent}%", color = fg, fontSize = 22.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
                        Text("45%–120%", color = muted, fontSize = 9.sp)
                    }
                    Slider(value = launcherScalePercent.toFloat(), onValueChange = { onLauncherScalePercent(it.roundToInt()) }, valueRange = 45f..120f)
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Smaller", color = muted, fontSize = 9.sp)
                        Text("Larger", color = muted, fontSize = 9.sp)
                    }
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                        listOf(45, 60, 75, 90, 100, 120).forEach { preset ->
                            Surface(
                                modifier = Modifier.weight(1f).clickable { onLauncherScalePercent(preset) },
                                shape = RoundedCornerShape(6.dp),
                                color = if (launcherScalePercent == preset) WinBlue else panel
                            ) {
                                Text("${preset}%", color = if (launcherScalePercent == preset) Color.White else fg, fontSize = 8.sp, textAlign = TextAlign.Center, modifier = Modifier.padding(vertical = 8.dp))
                            }
                        }
                    }
                    Text("Changes apply immediately to the desktop, taskbar, Start menu and launcher windows. Your choice is saved on this device.", color = muted, fontSize = 9.sp, lineHeight = 13.sp)
                    TextButton(onClick = { onLauncherScalePercent(100) }) { Text("Reset to 100%") }
                }
            } else if (section == "Personalization") {
                item {
                    Text("Choose a theme", color = fg, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("Light", "Dark").forEach { option ->
                            Column(Modifier.weight(1f).clip(RoundedCornerShape(7.dp))
                                .border(if (theme == option) 2.dp else 1.dp, if (theme == option) WinBlue else Color(0xFF9BAABD), RoundedCornerShape(7.dp))
                                .background(if (option == "Dark") Color(0xFF252B34) else Color.White)
                                .clickable { onTheme(option) }.padding(7.dp)) {
                                Box(Modifier.fillMaxWidth().height(40.dp).background(if (option == "Dark") Color(0xFF424B58) else Color(0xFFE8EDF4)))
                                Text(option, color = if (option == "Dark") Color.White else WinText, fontSize = 10.sp, modifier = Modifier.padding(top = 5.dp))
                            }
                        }
                    }
                }
                item {
                    Text("Background", color = fg, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                    listOf("Bloom", "Blue", "Purple", "Slate").forEach { choice ->
                        Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(6.dp))
                            .background(panel).clickable { onWallpaper(choice) }.padding(7.dp),
                            verticalAlignment = Alignment.CenterVertically) {
                            Box(Modifier.size(34.dp).clip(RoundedCornerShape(5.dp)).background(when (choice) {
                                "Bloom" -> Brush.linearGradient(listOf(Color(0xFF0B3974), Color(0xFF62C8F0)))
                                "Blue" -> Brush.linearGradient(listOf(Color(0xFF071C3D), Color(0xFF1768A8)))
                                "Purple" -> Brush.linearGradient(listOf(Color(0xFF21133D), Color(0xFF7651A8)))
                                else -> Brush.linearGradient(listOf(Color(0xFF17202D), Color(0xFF718096)))
                            }))
                            Text(choice, color = fg, fontSize = 10.sp, modifier = Modifier.weight(1f).padding(start = 8.dp))
                            if (wallpaper == choice) Text("✓", color = WinBlue, fontSize = 13.sp)
                        }
                    }
                }
                item {
                    Text("Windows 11 themes", color = fg, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                    Text("Theme selection changes the desktop appearance. More theme packs can be added later.", color = muted, fontSize = 9.sp)
                }
            } else {
                item {
                    Surface(color = panel, shape = RoundedCornerShape(8.dp), modifier = Modifier.fillMaxWidth()) {
                        Column(Modifier.padding(10.dp)) {
                            Text(when (section) {
                                "System" -> "Display  •  Sound  •  Notifications  •  Power"
                                "Bluetooth & devices" -> "Bluetooth and connected device controls are managed by Android."
                                "Network & internet" -> "Network controls are provided by your Android device."
                                "Apps" -> "Open installed Android applications from Start or the desktop."
                                "Accounts" -> "The desktop profile is local to this launcher."
                                "Time & language" -> "The desktop clock follows your Android device's time and locale."
                                "Gaming" -> "Gaming preferences for this desktop shell."
                                "Accessibility" -> "Display and interaction options for this launcher."
                                "Privacy & security" -> "Android controls app permissions and device privacy."
                                else -> "You're running the latest launcher shell build."
                            }, color = fg, fontSize = 10.sp, fontWeight = FontWeight.Medium)
                            Spacer(Modifier.height(5.dp))
                            Text("Some device-level controls must open Android settings because Android owns hardware, permissions and connectivity.", color = muted, fontSize = 9.sp, lineHeight = 13.sp)
                        }
                    }
                }
            }
        }
    }
}
