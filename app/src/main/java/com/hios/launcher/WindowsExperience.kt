package com.hios.launcher

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material.icons.filled.BatteryFull
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.CropSquare
import androidx.compose.material.icons.filled.Description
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private enum class WindowsPhase { Boot, LockScreen, LoginScreen, Desktop }

private data class ShellWindow(
    val id: Int,
    val title: String,
    val x: Float = 24f,
    val y: Float = 34f,
    val width: Float = 320f,
    val height: Float = 390f,
    val minimized: Boolean = false,
    val maximized: Boolean = false
)

@Composable
fun WindowsExperience(
    apps: List<AppEntry>,
    prefs: android.content.SharedPreferences,
    onLaunch: (String) -> Unit,
    onOpenAndroidSettings: () -> Unit
) {
    var phase by remember { mutableStateOf(WindowsPhase.Boot) }

    LaunchedEffect(phase) {
        if (phase == WindowsPhase.Boot) {
            delay(1600)
            phase = WindowsPhase.LockScreen
        }
    }

    MaterialTheme(
        colorScheme = darkColorScheme(
            primary = Color(0xFF60A5FA),
            background = Color(0xFF07152B),
            surface = Color(0xFF202D40)
        )
    ) {
        Surface(Modifier.fillMaxSize(), color = Color.Black) {
            AnimatedContent(
                targetState = phase,
                transitionSpec = {
                    fadeIn(tween(500, easing = FastOutSlowInEasing)) togetherWith
                        fadeOut(tween(300))
                },
                label = "Windows session transition"
            ) { screen ->
                when (screen) {
                    WindowsPhase.Boot -> WindowsBootScreen()
                    WindowsPhase.LockScreen -> WindowsLockScreen {
                        phase = WindowsPhase.LoginScreen
                    }
                    WindowsPhase.LoginScreen -> WindowsLoginScreen {
                        phase = WindowsPhase.Desktop
                    }
                    WindowsPhase.Desktop -> WindowsDesktop(
                        apps = apps,
                        onLaunch = onLaunch,
                        onOpenAndroidSettings = onOpenAndroidSettings
                    )
                }
            }
        }
    }
}

@Composable
private fun WindowsBootScreen() {
    var rotation by remember { mutableFloatStateOf(0f) }
    LaunchedEffect(Unit) {
        while (true) {
            rotation = (rotation + 12f) % 360f
            delay(30)
        }
    }
    Column(
        Modifier.fillMaxSize().background(Color(0xFF05070B)),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        WindowsMark(58.dp, Modifier.rotate(rotation))
        Spacer(Modifier.height(30.dp))
        CircularProgressIndicator(
            modifier = Modifier.size(22.dp),
            color = Color.White.copy(alpha = 0.9f),
            strokeWidth = 2.dp
        )
    }
}

@Composable
private fun WindowsMark(size: androidx.compose.ui.unit.Dp, modifier: Modifier = Modifier) {
    Canvas(Modifier.size(size).then(modifier)) {
        val gap = 2.dp.toPx()
        val w = (this.size.width - gap) / 2f
        val h = (this.size.height - gap) / 2f
        val blue = Color(0xFF48A7F2)
        drawRect(blue, Offset(0f, 0f), androidx.compose.ui.geometry.Size(w, h))
        drawRect(blue, Offset(w + gap, 0f), androidx.compose.ui.geometry.Size(w, h))
        drawRect(blue, Offset(0f, h + gap), androidx.compose.ui.geometry.Size(w, h))
        drawRect(blue, Offset(w + gap, h + gap), androidx.compose.ui.geometry.Size(w, h))
    }
}

@Composable
private fun WindowsWallpaper(modifier: Modifier = Modifier, lock: Boolean = false) {
    Box(
        modifier.background(
            Brush.linearGradient(
                if (lock) listOf(
                    Color(0xFF061329), Color(0xFF123D70),
                    Color(0xFF102A55), Color(0xFF050B19)
                ) else listOf(
                    Color(0xFF06132E), Color(0xFF07549A),
                    Color(0xFF163C82), Color(0xFF070D29)
                )
            )
        )
    ) {
        Canvas(Modifier.fillMaxSize()) {
            val center = Offset(size.width * 0.62f, size.height * 0.43f)
            drawCircle(
                Brush.radialGradient(
                    listOf(Color(0xFF62C4FF).copy(alpha = 0.65f), Color(0xFF236BB5).copy(alpha = 0.18f), Color.Transparent),
                    center = center,
                    radius = size.minDimension * 0.78f
                ),
                radius = size.minDimension * 0.78f,
                center = center
            )
            drawOval(
                color = Color(0xFF9BD8FF).copy(alpha = 0.10f),
                topLeft = Offset(size.width * 0.06f, size.height * 0.38f),
                size = androidx.compose.ui.geometry.Size(size.width * 1.05f, size.height * 0.22f)
            )
        }
    }
}

@Composable
private fun WindowsDateTime(large: Boolean) {
    var now by remember { mutableStateOf(Date()) }
    LaunchedEffect(Unit) {
        while (true) {
            now = Date()
            delay(1000)
        }
    }
    val time = remember(now) { SimpleDateFormat("HH:mm", Locale.getDefault()).format(now) }
    val date = remember(now) { SimpleDateFormat("EEEE, d MMMM yyyy", Locale.getDefault()).format(now) }
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(time, color = Color.White, fontSize = if (large) 68.sp else 11.sp, fontWeight = FontWeight.Light)
        if (large) Text(date, color = Color.White, fontSize = 16.sp)
    }
}

@Composable
private fun WindowsLockScreen(onUnlock: () -> Unit) {
    var drag by remember { mutableFloatStateOf(0f) }
    Box(
        Modifier.fillMaxSize()
            .pointerInput(Unit) {
                detectVerticalDragGestures(
                    onVerticalDrag = { _, amount ->
                        drag += amount
                        if (drag < -75f) {
                            onUnlock()
                            drag = 0f
                        }
                    },
                    onDragEnd = { drag = 0f }
                )
            }
            .clickable { onUnlock() }
    ) {
        WindowsWallpaper(Modifier.fillMaxSize(), lock = true)
        Column(
            Modifier.align(Alignment.TopCenter).padding(top = 100.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            WindowsDateTime(large = true)
        }
        Column(
            Modifier.align(Alignment.BottomCenter).padding(bottom = 38.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(Icons.Default.KeyboardArrowUp, null, tint = Color.White, modifier = Modifier.size(34.dp))
            Text("Swipe up to unlock", color = Color.White, fontSize = 13.sp)
        }
    }
}

@Composable
private fun WindowsLoginScreen(onSignIn: () -> Unit) {
    Box(Modifier.fillMaxSize()) {
        WindowsWallpaper(Modifier.fillMaxSize(), lock = true)
        Column(
            Modifier.align(Alignment.Center).padding(horizontal = 34.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Surface(
                modifier = Modifier.size(104.dp),
                shape = CircleShape,
                color = Color.White.copy(alpha = 0.14f)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(Icons.Default.AccountCircle, null, tint = Color.White, modifier = Modifier.size(88.dp))
                }
            }
            Spacer(Modifier.height(18.dp))
            Text("Enzo", color = Color.White, fontSize = 25.sp, fontWeight = FontWeight.Medium)
            Spacer(Modifier.height(5.dp))
            Text("Welcome back", color = Color.White.copy(alpha = 0.78f), fontSize = 13.sp)
            Spacer(Modifier.height(28.dp))
            Button(
                onClick = onSignIn,
                modifier = Modifier.fillMaxWidth().height(48.dp),
                shape = RoundedCornerShape(7.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1674C8))
            ) {
                Text("Continue", fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
            }
            Spacer(Modifier.height(12.dp))
            Text(
                "Personal desktop session",
                color = Color.White.copy(alpha = 0.64f),
                fontSize = 11.sp
            )
        }
    }
}

@Composable
private fun WindowsDesktop(
    apps: List<AppEntry>,
    onLaunch: (String) -> Unit,
    onOpenAndroidSettings: () -> Unit
) {
    val windows = remember { mutableStateListOf<ShellWindow>() }
    var nextId by remember { mutableIntStateOf(1) }
    var startOpen by remember { mutableStateOf(false) }
    var searchOpen by remember { mutableStateOf(false) }

    fun openWindow(title: String) {
        windows.add(ShellWindow(id = nextId++, title = title))
        startOpen = false
        searchOpen = false
    }

    BoxWithConstraints(Modifier.fillMaxSize()) {
        WindowsWallpaper(Modifier.fillMaxSize())

        Column(
            Modifier.align(Alignment.TopStart).padding(start = 13.dp, top = 18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            DesktopShortcut(
                title = "This PC",
                icon = Icons.Default.Folder,
                onClick = { openWindow("File Explorer") }
            )
            DesktopShortcut(
                title = "Settings",
                icon = Icons.Default.Settings,
                onClick = onOpenAndroidSettings
            )
            DesktopShortcut(
                title = "Apps",
                icon = Icons.Default.Apps,
                onClick = { startOpen = true; searchOpen = false }
            )
        }

        windows.forEach { win ->
            if (!win.minimized) {
                key(win.id) {
                    WindowsAppWindow(
                        window = win,
                        screenWidth = maxWidth,
                        screenHeight = maxHeight,
                        onChange = { changed ->
                            val index = windows.indexOfFirst { it.id == win.id }
                            if (index >= 0) windows[index] = changed
                        },
                        onClose = { windows.removeAll { it.id == win.id } },
                        onMinimize = {
                            val i = windows.indexOfFirst { it.id == win.id }
                            if (i >= 0) windows[i] = windows[i].copy(minimized = true)
                        },
                        onMaximize = {
                            val i = windows.indexOfFirst { it.id == win.id }
                            if (i >= 0) windows[i] = windows[i].copy(maximized = !win.maximized)
                        }
                    )
                }
            }
        }

        if (searchOpen) {
            WindowsSearchPanel(
                apps = apps,
                onLaunch = { onLaunch(it.packageName); searchOpen = false },
                onClose = { searchOpen = false },
                modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 66.dp)
            )
        }

        if (startOpen) {
            WindowsStartMenu(
                apps = apps,
                onLaunch = { onLaunch(it.packageName); startOpen = false },
                onOpenShell = ::openWindow,
                onSettings = { onOpenAndroidSettings(); startOpen = false },
                modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 66.dp)
            )
        }

        WindowsTaskbar(
            onStart = { startOpen = !startOpen; searchOpen = false },
            onSearch = { searchOpen = !searchOpen; startOpen = false },
            onExplorer = { openWindow("File Explorer") },
            onBrowser = {
                val browser = apps.firstOrNull {
                    it.name.contains("chrome", true) || it.name.contains("browser", true)
                }
                if (browser != null) onLaunch(browser.packageName) else openWindow("Browser")
            },
            onSettings = onOpenAndroidSettings
        )

        val minimized = windows.filter { it.minimized }
        if (minimized.isNotEmpty()) {
            Row(
                Modifier.align(Alignment.BottomStart).padding(start = 8.dp, bottom = 64.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                minimized.forEach { item ->
                    TextButton(onClick = {
                        val i = windows.indexOfFirst { it.id == item.id }
                        if (i >= 0) windows[i] = windows[i].copy(minimized = false)
                    }) {
                        Text(item.title, color = Color.White, fontSize = 10.sp)
                    }
                }
            }
        }
    }
}

@Composable
private fun DesktopShortcut(
    title: String,
    icon: ImageVector,
    onClick: () -> Unit
) {
    Column(
        modifier = Modifier.width(66.dp).clip(RoundedCornerShape(9.dp))
            .clickable(onClick = onClick).padding(vertical = 5.dp, horizontal = 3.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(
            imageVector = icon,
            contentDescription = title,
            tint = if (title == "This PC") Color(0xFFFFD36A) else Color.White,
            modifier = Modifier.size(31.dp)
        )
        Spacer(Modifier.height(4.dp))
        Text(
            title,
            color = Color.White,
            fontSize = 10.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun androidx.compose.foundation.layout.BoxScope.WindowsTaskbar(
    onStart: () -> Unit,
    onSearch: () -> Unit,
    onExplorer: () -> Unit,
    onBrowser: () -> Unit,
    onSettings: () -> Unit
) {
    Box(
        Modifier.fillMaxWidth().height(56.dp).align(Alignment.BottomCenter)
            .background(Color(0xE6222E40))
    ) {
        Row(
            Modifier.align(Alignment.Center),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            IconButton(onClick = onStart) { WindowsMark(24.dp) }
            IconButton(onClick = onSearch) {
                Icon(Icons.Default.Search, "Search", tint = Color.White)
            }
            IconButton(onClick = onExplorer) {
                Icon(Icons.Default.Folder, "File Explorer", tint = Color(0xFFFFD36A))
            }
            IconButton(onClick = onBrowser) {
                Icon(Icons.Default.Public, "Browser", tint = Color(0xFF63C7EA))
            }
            IconButton(onClick = onSettings) {
                Icon(Icons.Default.Settings, "Settings", tint = Color.White)
            }
        }
        Row(
            Modifier.align(Alignment.CenterEnd).padding(end = 7.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Icon(Icons.Default.Wifi, "Wi-Fi", tint = Color.White, modifier = Modifier.size(15.dp))
            Icon(Icons.Default.BatteryFull, "Battery", tint = Color.White, modifier = Modifier.size(16.dp))
            WindowsDateTime(large = false)
        }
    }
}

@Composable
private fun WindowsStartMenu(
    apps: List<AppEntry>,
    onLaunch: (AppEntry) -> Unit,
    onOpenShell: (String) -> Unit,
    onSettings: () -> Unit,
    modifier: Modifier = Modifier
) {
    var query by remember { mutableStateOf("") }
    val visible = remember(apps, query) {
        apps.filter { it.name.contains(query, ignoreCase = true) }.take(16)
    }
    Surface(
        modifier = modifier.fillMaxWidth(0.90f).heightIn(max = 500.dp),
        shape = RoundedCornerShape(16.dp),
        color = Color(0xF0263347),
        shadowElevation = 22.dp
    ) {
        Column(Modifier.padding(16.dp)) {
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                placeholder = { Text("Search apps") },
                leadingIcon = { Icon(Icons.Default.Search, null) },
                shape = RoundedCornerShape(9.dp)
            )
            Spacer(Modifier.height(17.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Pinned", color = Color.White, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
                Text("All apps", color = Color(0xFF8CC7FF), fontSize = 11.sp)
            }
            Spacer(Modifier.height(9.dp))
            LazyVerticalGrid(
                columns = GridCells.Fixed(4),
                modifier = Modifier.heightIn(max = 190.dp),
                horizontalArrangement = Arrangement.spacedBy(5.dp),
                verticalArrangement = Arrangement.spacedBy(7.dp)
            ) {
                items(visible, key = { it.packageName }) { app ->
                    Column(
                        Modifier.fillMaxWidth().clip(RoundedCornerShape(9.dp))
                            .clickable { onLaunch(app) }.padding(vertical = 7.dp, horizontal = 2.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        AppIcon(app, 31)
                        Spacer(Modifier.height(5.dp))
                        Text(app.name, color = Color.White, fontSize = 9.sp, maxLines = 2,
                            overflow = TextOverflow.Ellipsis)
                    }
                }
            }
            Spacer(Modifier.height(13.dp))
            Text("Recommended", color = Color.White, fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.height(7.dp))
            Row(
                Modifier.fillMaxWidth().clickable { onOpenShell("File Explorer") }.padding(vertical = 7.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Default.Folder, null, tint = Color(0xFFFFD36A))
                Spacer(Modifier.width(10.dp))
                Column {
                    Text("File Explorer", color = Color.White, fontSize = 12.sp)
                    Text("Open this PC", color = Color.LightGray, fontSize = 10.sp)
                }
            }
            Row(
                Modifier.fillMaxWidth().clickable(onClick = onSettings).padding(vertical = 7.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Default.Settings, null, tint = Color.White)
                Spacer(Modifier.width(10.dp))
                Text("Settings", color = Color.White, fontSize = 12.sp)
            }
            HorizontalDivider(color = Color.White.copy(alpha = 0.15f))
            Row(
                Modifier.fillMaxWidth().padding(top = 7.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Default.AccountCircle, null, tint = Color.White, modifier = Modifier.size(28.dp))
                Spacer(Modifier.width(9.dp))
                Text("Enzo", color = Color.White, modifier = Modifier.weight(1f), fontSize = 12.sp)
                IconButton(onClick = onSettings) {
                    Icon(Icons.Default.PowerSettingsNew, "Power options", tint = Color.White)
                }
            }
        }
    }
}

@Composable
private fun WindowsSearchPanel(
    apps: List<AppEntry>,
    onLaunch: (AppEntry) -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier
) {
    var query by remember { mutableStateOf("") }
    val visible = remember(apps, query) {
        apps.filter { it.name.contains(query, ignoreCase = true) }.take(8)
    }
    Surface(
        modifier = modifier.fillMaxWidth(0.9f).heightIn(max = 400.dp),
        shape = RoundedCornerShape(14.dp),
        color = Color(0xF0263347),
        shadowElevation = 20.dp
    ) {
        Column(Modifier.padding(15.dp)) {
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                placeholder = { Text("Type to search") },
                leadingIcon = { Icon(Icons.Default.Search, null) }
            )
            Spacer(Modifier.height(10.dp))
            visible.forEach { app ->
                Row(
                    Modifier.fillMaxWidth().clickable { onLaunch(app) }.padding(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    AppIcon(app, 28)
                    Spacer(Modifier.width(10.dp))
                    Text(app.name, color = Color.White, fontSize = 12.sp)
                }
            }
            TextButton(onClick = onClose) { Text("Close") }
        }
    }
}

@Composable
private fun AppIcon(app: AppEntry, size: Int) {
    Surface(
        modifier = Modifier.size(size.dp),
        shape = RoundedCornerShape(9.dp),
        color = Color(0xFF34445C)
    ) {
        androidx.compose.ui.viewinterop.AndroidView(
            factory = { context ->
                android.widget.ImageView(context).apply {
                    scaleType = android.widget.ImageView.ScaleType.FIT_CENTER
                    setPadding(5, 5, 5, 5)
                    setImageDrawable(app.icon)
                }
            },
            update = { it.setImageDrawable(app.icon) },
            modifier = Modifier.fillMaxSize()
        )
    }
}

@Composable
private fun WindowsAppWindow(
    window: ShellWindow,
    screenWidth: androidx.compose.ui.unit.Dp,
    screenHeight: androidx.compose.ui.unit.Dp,
    onChange: (ShellWindow) -> Unit,
    onClose: () -> Unit,
    onMinimize: () -> Unit,
    onMaximize: () -> Unit
) {
    val density = LocalDensity.current
    val width = if (window.maximized) screenWidth else window.width.dp.coerceAtMost(screenWidth)
    val height = if (window.maximized) (screenHeight - 56.dp) else window.height.dp.coerceAtMost(screenHeight - 56.dp)
    val x = if (window.maximized) 0f else window.x
    val y = if (window.maximized) 0f else window.y

    Surface(
        modifier = Modifier.offset {
            IntOffset(
                with(density) { x.dp.roundToPx() },
                with(density) { y.dp.roundToPx() }
            )
        }.width(width).height(height),
        shape = RoundedCornerShape(12.dp),
        color = Color(0xFFF2F5FA),
        shadowElevation = 18.dp
    ) {
        Box(Modifier.fillMaxSize()) {
            Column(Modifier.fillMaxSize()) {
                Row(
                    Modifier.fillMaxWidth().height(42.dp).background(Color(0xFFE4EAF2))
                        .pointerInput(window.id) {
                            var dragX = window.x
                            var dragY = window.y
                            detectDragGestures(
                                onDragEnd = {
                                    val next = when {
                                        dragX < 18f -> window.copy(x = 0f, y = 0f, width = screenWidth.value / 2f, height = screenHeight.value - 56f)
                                        dragX + window.width > screenWidth.value - 18f -> window.copy(x = screenWidth.value / 2f, y = 0f, width = screenWidth.value / 2f, height = screenHeight.value - 56f)
                                        else -> window.copy(x = dragX, y = dragY)
                                    }
                                    onChange(next)
                                }
                            ) { change, drag ->
                                change.consume()
                                with(density) {
                                    dragX = (dragX + drag.x.toDp().value).coerceIn(0f, screenWidth.value - 80f)
                                    dragY = (dragY + drag.y.toDp().value).coerceIn(0f, screenHeight.value - 100f)
                                    onChange(window.copy(x = dragX, y = dragY))
                                }
                            }
                        },
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Spacer(Modifier.width(12.dp))
                    Text(window.title, color = Color(0xFF253348), fontSize = 12.sp, modifier = Modifier.weight(1f))
                    IconButton(onClick = onMinimize, modifier = Modifier.size(36.dp)) {
                        Icon(Icons.Default.Minimize, "Minimize", tint = Color.DarkGray, modifier = Modifier.size(17.dp))
                    }
                    IconButton(onClick = onMaximize, modifier = Modifier.size(36.dp)) {
                        Icon(Icons.Default.CropSquare, "Maximize", tint = Color.DarkGray, modifier = Modifier.size(15.dp))
                    }
                    IconButton(onClick = onClose, modifier = Modifier.size(36.dp)) {
                        Icon(Icons.Default.Close, "Close", tint = Color.DarkGray, modifier = Modifier.size(17.dp))
                    }
                }
                Column(Modifier.fillMaxSize().padding(16.dp)) {
                    when (window.title) {
                        "File Explorer" -> {
                            Text("This PC", color = Color(0xFF17243A), fontSize = 21.sp, fontWeight = FontWeight.SemiBold)
                            Spacer(Modifier.height(15.dp))
                            listOf("Desktop", "Documents", "Downloads", "Pictures", "Music", "Videos").forEach {
                                Row(Modifier.fillMaxWidth().padding(vertical = 7.dp), verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.Folder, null, tint = Color(0xFFD6A63D))
                                    Spacer(Modifier.width(10.dp))
                                    Text(it, color = Color(0xFF26364D), fontSize = 13.sp)
                                }
                            }
                        }
                        "Browser" -> {
                            Text("Browser", color = Color(0xFF17243A), fontSize = 21.sp, fontWeight = FontWeight.SemiBold)
                            Text("Choose Microsoft Edge or Chrome from your installed apps in Start.", color = Color.Gray, fontSize = 12.sp)
                        }
                        else -> {
                            Text(window.title, color = Color(0xFF17243A), fontSize = 21.sp, fontWeight = FontWeight.SemiBold)
                            Text("Windows-style app window prototype.", color = Color.Gray, fontSize = 12.sp)
                        }
                    }
                }
            }
            Box(
                Modifier.align(Alignment.BottomEnd).size(24.dp)
                    .pointerInput(window.id) {
                        var resizeWidth = window.width
                        var resizeHeight = window.height
                        detectDragGestures { change, drag ->
                            change.consume()
                            with(density) {
                                resizeWidth = (resizeWidth + drag.x.toDp().value).coerceIn(230f, screenWidth.value)
                                resizeHeight = (resizeHeight + drag.y.toDp().value).coerceIn(180f, screenHeight.value - 56f)
                                onChange(window.copy(width = resizeWidth, height = resizeHeight))
                            }
                        }
                    },
                contentAlignment = Alignment.Center
            ) {
                Text("◢", color = Color.Gray, fontSize = 13.sp)
            }
        }
    }
}
