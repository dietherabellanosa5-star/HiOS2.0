package com.hios.launcher

import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.drawable.Drawable
import android.os.Bundle
import android.view.View
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Widgets
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import android.widget.ImageView
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val Night = Color(0xFF090D16)
private val Panel = Color(0xFF171F2E)
private val PanelSoft = Color(0xCC202B3D)
private val White = Color(0xFFF5F7FB)
private val Secondary = Color(0xFFA7B2C4)
private val Blue = Color(0xFF8AB4FF)
private val Pink = Color(0xFFE7A8D8)
private val Green = Color(0xFF9ADBC1)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = android.graphics.Color.TRANSPARENT
        window.navigationBarColor = android.graphics.Color.TRANSPARENT
        window.decorView.systemUiVisibility =
            View.SYSTEM_UI_FLAG_LAYOUT_STABLE or
            View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN or
            View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
        window.addFlags(WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS)

        val prefs = getSharedPreferences("hios_preferences", MODE_PRIVATE)
        val apps = loadApps()
        setContent {
            HiOSRoot(
                apps = apps,
                prefs = prefs,
                onLaunch = { packageName ->
                    packageManager.getLaunchIntentForPackage(packageName)?.let { startActivity(it) }
                },
                onOpenAndroidSettings = {
                    startActivity(Intent(android.provider.Settings.ACTION_HOME_SETTINGS))
                }
            )
        }
    }

    private fun loadApps(): List<AppEntry> {
        val intent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
        return packageManager.queryIntentActivities(intent, PackageManager.MATCH_ALL)
            .mapNotNull { info ->
                val activity = info.activityInfo ?: return@mapNotNull null
                if (activity.packageName == packageName) return@mapNotNull null
                AppEntry(
                    name = info.loadLabel(packageManager).toString(),
                    packageName = activity.packageName,
                    icon = info.loadIcon(packageManager)
                )
            }
            .distinctBy { it.packageName }
            .sortedBy { it.name.lowercase(Locale.getDefault()) }
    }
}

data class AppEntry(val name: String, val packageName: String, val icon: Drawable)

@Composable
private fun HiOSRoot(
    apps: List<AppEntry>,
    prefs: android.content.SharedPreferences,
    onLaunch: (String) -> Unit,
    onOpenAndroidSettings: () -> Unit
) {
    var page by remember { mutableStateOf("home") }
    var query by remember { mutableStateOf("") }
    var accentIndex by remember { mutableIntStateOf(prefs.getInt("accent", 0)) }
    var showLabels by remember { mutableStateOf(prefs.getBoolean("labels", true)) }
    var compactIcons by remember { mutableStateOf(prefs.getBoolean("compact_icons", false)) }
    var showGreeting by remember { mutableStateOf(prefs.getBoolean("greeting", true)) }

    val accents = listOf(Blue, Pink, Green, Color(0xFFFFC982))
    val accent = accents[accentIndex.coerceIn(accents.indices)]
    val filtered = remember(apps, query) {
        apps.filter { it.name.contains(query, ignoreCase = true) }
    }

    MaterialTheme(colorScheme = darkColorScheme(primary = accent, background = Night, surface = Panel)) {
        Box(
            Modifier.fillMaxSize().background(
                Brush.verticalGradient(
                    listOf(Color(0xFF1A2940), Color(0xFF101827), Night)
                )
            )
        ) {
            when (page) {
                "drawer" -> AppDrawer(
                    apps = filtered,
                    query = query,
                    onQuery = { query = it },
                    accent = accent,
                    compactIcons = compactIcons,
                    showLabels = showLabels,
                    onBack = { page = "home" },
                    onLaunch = onLaunch
                )
                "settings" -> SettingsScreen(
                    accentIndex = accentIndex,
                    accents = accents,
                    showLabels = showLabels,
                    compactIcons = compactIcons,
                    showGreeting = showGreeting,
                    onAccent = {
                        accentIndex = it
                        prefs.edit().putInt("accent", it).apply()
                    },
                    onLabels = {
                        showLabels = it
                        prefs.edit().putBoolean("labels", it).apply()
                    },
                    onCompact = {
                        compactIcons = it
                        prefs.edit().putBoolean("compact_icons", it).apply()
                    },
                    onGreeting = {
                        showGreeting = it
                        prefs.edit().putBoolean("greeting", it).apply()
                    },
                    onBack = { page = "home" },
                    onSystemSettings = onOpenAndroidSettings
                )
                else -> HomeScreen(
                    apps = apps,
                    accent = accent,
                    showLabels = showLabels,
                    compactIcons = compactIcons,
                    showGreeting = showGreeting,
                    onOpenDrawer = { query = ""; page = "drawer" },
                    onOpenSettings = { page = "settings" },
                    onLaunch = onLaunch
                )
            }
        }
    }
}

@Composable
private fun HomeScreen(
    apps: List<AppEntry>,
    accent: Color,
    showLabels: Boolean,
    compactIcons: Boolean,
    showGreeting: Boolean,
    onOpenDrawer: () -> Unit,
    onOpenSettings: () -> Unit,
    onLaunch: (String) -> Unit
) {
    var clock by remember { mutableStateOf(Date()) }
    LaunchedEffect(Unit) {
        while (true) {
            clock = Date()
            delay(15_000)
        }
    }
    val time = SimpleDateFormat("h:mm", Locale.getDefault()).format(clock)
    val date = SimpleDateFormat("EEEE, d MMMM", Locale.getDefault()).format(clock)
    val day = SimpleDateFormat("d", Locale.getDefault()).format(clock)
    val month = SimpleDateFormat("MMM", Locale.getDefault()).format(clock).uppercase(Locale.getDefault())
    val favorites = remember(apps) {
        val preferred = listOf("phone", "camera", "message", "chrome", "browser", "gallery", "photos", "youtube")
        preferred.mapNotNull { key -> apps.firstOrNull { it.name.contains(key, true) } }
            .distinctBy { it.packageName }.take(5)
    }
    val dockApps = remember(apps) {
        val preferred = listOf("phone", "message", "chrome", "camera")
        preferred.mapNotNull { key -> apps.firstOrNull { it.name.contains(key, true) } }
            .distinctBy { it.packageName }.take(4)
    }

    Column(
        Modifier.fillMaxSize()
            .background(Brush.verticalGradient(listOf(Color(0xFF15243B), Color(0xFF0B1220), Night)))
            .statusBarsPadding().navigationBarsPadding()
            .padding(horizontal = 20.dp, vertical = 10.dp)
    ) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier.size(42.dp).clip(RoundedCornerShape(15.dp))
                    .background(Brush.linearGradient(listOf(accent, Color(0xFF365B91)))),
                contentAlignment = Alignment.Center
            ) {
                Text("H", color = Color(0xFF07111F), fontSize = 25.sp, fontWeight = FontWeight.Black)
            }
            Spacer(Modifier.width(11.dp))
            Column(Modifier.weight(1f)) {
                Text("HiOS", color = White, fontSize = 20.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.2.sp)
                Text("A SPACE THAT FEELS YOURS", color = Secondary, fontSize = 8.sp, letterSpacing = 1.15.sp)
            }
            Surface(
                color = Color(0xFF202D42),
                shape = CircleShape,
                modifier = Modifier.size(42.dp).clickable { onOpenSettings() }
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(Icons.Default.Settings, contentDescription = "Settings", tint = White, modifier = Modifier.size(20.dp))
                }
            }
        }

        Spacer(Modifier.height(22.dp))
        Surface(
            color = Color(0xFF1B2A40),
            shape = RoundedCornerShape(28.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Box {
                Box(
                    Modifier.align(Alignment.TopEnd).size(150.dp)
                        .offset(x = 40.dp, y = (-48).dp)
                        .clip(CircleShape).background(accent.copy(alpha = 0.10f))
                )
                Column(Modifier.padding(start = 22.dp, end = 20.dp, top = 19.dp, bottom = 21.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(if (showGreeting) greetingForTime().uppercase(Locale.getDefault()) else "YOUR DAY AT A GLANCE",
                            color = accent, fontSize = 9.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.8.sp)
                        Spacer(Modifier.weight(1f))
                        Surface(color = Color(0xFF2B3B53), shape = RoundedCornerShape(20.dp)) {
                            Text("LIVE", color = Color(0xFF9FE0C2), fontSize = 8.sp, fontWeight = FontWeight.Bold,
                                letterSpacing = 1.sp, modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp))
                        }
                    }
                    Spacer(Modifier.height(3.dp))
                    Text(time, color = White, fontSize = 66.sp, fontWeight = FontWeight.Light, letterSpacing = (-3).sp)
                    Text(date, color = Color(0xFFB5C1D2), fontSize = 13.sp)
                    Spacer(Modifier.height(18.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(Modifier.width(28.dp).height(2.dp).clip(CircleShape).background(accent))
                        Spacer(Modifier.width(8.dp))
                        Text("MAKE TODAY COUNT", color = Color(0xFF9BAAC0), fontSize = 8.sp,
                            letterSpacing = 1.35.sp, fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }

        Spacer(Modifier.height(12.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Surface(
                color = Color(0xFF18263A), shape = RoundedCornerShape(20.dp),
                modifier = Modifier.weight(1f)
            ) {
                Row(Modifier.padding(horizontal = 14.dp, vertical = 13.dp), verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("DATE", color = Secondary, fontSize = 8.sp, letterSpacing = 1.3.sp, fontWeight = FontWeight.Bold)
                        Text(day, color = White, fontSize = 25.sp, fontWeight = FontWeight.SemiBold)
                        Text(month, color = accent, fontSize = 9.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.2.sp)
                    }
                    Icon(Icons.Default.Widgets, contentDescription = null, tint = accent.copy(alpha = 0.8f), modifier = Modifier.size(24.dp))
                }
            }
            Surface(
                color = Color(0xFF18263A), shape = RoundedCornerShape(20.dp),
                modifier = Modifier.weight(1f).clickable { onOpenDrawer() }
            ) {
                Row(Modifier.padding(horizontal = 14.dp, vertical = 13.dp), verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("YOUR LIBRARY", color = Secondary, fontSize = 8.sp, letterSpacing = 1.1.sp, fontWeight = FontWeight.Bold)
                        Text(apps.size.toString(), color = White, fontSize = 25.sp, fontWeight = FontWeight.SemiBold)
                        Text("INSTALLED APPS", color = accent, fontSize = 8.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                    }
                    Icon(Icons.Default.Apps, contentDescription = null, tint = accent.copy(alpha = 0.8f), modifier = Modifier.size(24.dp))
                }
            }
        }

        Spacer(Modifier.height(19.dp))
        Surface(
            color = Color(0xFF202E43), shape = RoundedCornerShape(18.dp),
            modifier = Modifier.fillMaxWidth().clickable { onOpenDrawer() }
        ) {
            Row(Modifier.padding(horizontal = 15.dp, vertical = 14.dp), verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Search, contentDescription = null, tint = accent, modifier = Modifier.size(20.dp))
                Spacer(Modifier.width(11.dp))
                Text("Search apps", color = Color(0xFFB3C0D1), fontSize = 13.sp, modifier = Modifier.weight(1f))
                Text("⌕", color = accent, fontSize = 20.sp)
            }
        }

        Spacer(Modifier.height(19.dp))
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("Quick access", color = White, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
                Text("The apps you reach for most", color = Secondary, fontSize = 10.sp)
            }
            Text("VIEW ALL  ›", color = accent, fontSize = 9.sp, fontWeight = FontWeight.Bold,
                letterSpacing = 1.sp, modifier = Modifier.clickable { onOpenDrawer() }.padding(5.dp))
        }
        Spacer(Modifier.height(13.dp))

        if (favorites.isNotEmpty()) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(9.dp)) {
                favorites.forEach { app ->
                    Column(
                        Modifier.weight(1f).clickable { onLaunch(app.packageName) },
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        AppIcon(app, accent, if (compactIcons) 48 else 54)
                        if (showLabels) {
                            Spacer(Modifier.height(6.dp))
                            Text(app.name, color = White, fontSize = 9.sp, maxLines = 1,
                                overflow = TextOverflow.Ellipsis, textAlign = TextAlign.Center)
                        }
                    }
                }
            }
        } else {
            Surface(color = Color(0xFF1B2A40), shape = RoundedCornerShape(18.dp), modifier = Modifier.fillMaxWidth()) {
                Text("Your installed apps will appear here.", color = Secondary, fontSize = 12.sp,
                    modifier = Modifier.padding(18.dp))
            }
        }

        Spacer(Modifier.weight(1f))
        Surface(
            color = Color(0xE61B293D), shape = RoundedCornerShape(25.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceEvenly, verticalAlignment = Alignment.CenterVertically) {
                dockApps.forEach { app ->
                    Column(Modifier.weight(1f).clickable { onLaunch(app.packageName) },
                        horizontalAlignment = Alignment.CenterHorizontally) {
                        AppIcon(app, accent, 42)
                        if (showLabels) {
                            Spacer(Modifier.height(4.dp))
                            Text(app.name, color = Color(0xFFD9E1EC), fontSize = 8.sp,
                                maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                    }
                }
                Column(Modifier.weight(1f).clickable { onOpenDrawer() }, horizontalAlignment = Alignment.CenterHorizontally) {
                    Box(Modifier.size(42.dp).clip(RoundedCornerShape(14.dp))
                        .background(accent.copy(alpha = 0.18f)), contentAlignment = Alignment.Center) {
                        Icon(Icons.Default.Apps, contentDescription = "All apps", tint = accent)
                    }
                    if (showLabels) {
                        Spacer(Modifier.height(4.dp))
                        Text("Explore", color = Color(0xFFD9E1EC), fontSize = 8.sp)
                    }
                }
            }
        }
        Spacer(Modifier.height(8.dp))
        Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
            Text("HIOS 2.0   •   YOUR SPACE, REIMAGINED", color = Color(0xFF71839C),
                fontSize = 7.sp, letterSpacing = 1.1.sp)
        }
    }
}

private fun greetingForTime(): String {
    val hour = java.util.Calendar.getInstance().get(java.util.Calendar.HOUR_OF_DAY)
    return when {
        hour < 12 -> "Good morning"
        hour < 18 -> "Good afternoon"
        else -> "Good evening"
    }
}

@Composable
private fun AppIcon(app: AppEntry, accent: Color, size: Int) {
    Surface(
        color = Color(0xFF29364A),
        shape = RoundedCornerShape(if (size > 50) 18.dp else 14.dp),
        modifier = Modifier.size(size.dp)
    ) {
        AndroidView(
            factory = { context ->
                ImageView(context).apply {
                    scaleType = ImageView.ScaleType.FIT_CENTER
                    setPadding((size * 0.14f).toInt(), (size * 0.14f).toInt(), (size * 0.14f).toInt(), (size * 0.14f).toInt())
                    setImageDrawable(app.icon)
                }
            },
            update = { it.setImageDrawable(app.icon) },
            modifier = Modifier.fillMaxSize().padding(5.dp)
        )
    }
}

@Composable
private fun AppDrawer(
    apps: List<AppEntry>,
    query: String,
    onQuery: (String) -> Unit,
    accent: Color,
    compactIcons: Boolean,
    showLabels: Boolean,
    onBack: () -> Unit,
    onLaunch: (String) -> Unit
) {
    Column(Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding().padding(horizontal = 20.dp, vertical = 12.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) {
                Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = White)
            }
            Column(Modifier.weight(1f)) {
                Text("All apps", color = White, fontSize = 25.sp, fontWeight = FontWeight.SemiBold)
                Text(apps.size.toString() + " applications", color = Secondary, fontSize = 11.sp)
            }
        }
        Spacer(Modifier.height(17.dp))
        Surface(color = PanelSoft, shape = RoundedCornerShape(20.dp), modifier = Modifier.fillMaxWidth()) {
            Row(Modifier.padding(horizontal = 15.dp, vertical = 14.dp), verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Search, contentDescription = null, tint = accent)
                Spacer(Modifier.width(10.dp))
                Box(Modifier.weight(1f)) {
                    if (query.isEmpty()) Text("Find an application", color = Secondary, fontSize = 14.sp)
                    BasicTextField(
                        value = query,
                        onValueChange = onQuery,
                        singleLine = true,
                        textStyle = androidx.compose.ui.text.TextStyle(color = White, fontSize = 14.sp),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                if (query.isNotEmpty()) {
                    Text("CLEAR", color = accent, fontSize = 9.sp, modifier = Modifier.clickable { onQuery("") }.padding(start = 8.dp))
                }
            }
        }
        Spacer(Modifier.height(17.dp))
        if (apps.isEmpty()) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("No apps found", color = Secondary, fontSize = 14.sp)
            }
        } else {
            LazyVerticalGrid(
                columns = GridCells.Fixed(if (compactIcons) 5 else 4),
                verticalArrangement = Arrangement.spacedBy(19.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = PaddingValues(bottom = 24.dp)
            ) {
                items(apps, key = { it.packageName }) { app ->
                    Column(
                        Modifier.fillMaxWidth().clickable { onLaunch(app.packageName) },
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        AppIcon(app, accent, if (compactIcons) 48 else 56)
                        if (showLabels) {
                            Spacer(Modifier.height(6.dp))
                            Text(app.name, color = White, fontSize = 10.sp, maxLines = 1, overflow = TextOverflow.Ellipsis, textAlign = TextAlign.Center)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SettingsScreen(
    accentIndex: Int,
    accents: List<Color>,
    showLabels: Boolean,
    compactIcons: Boolean,
    showGreeting: Boolean,
    onAccent: (Int) -> Unit,
    onLabels: (Boolean) -> Unit,
    onCompact: (Boolean) -> Unit,
    onGreeting: (Boolean) -> Unit,
    onBack: () -> Unit,
    onSystemSettings: () -> Unit
) {
    Column(Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding().padding(horizontal = 21.dp, vertical = 12.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) {
                Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = White)
            }
            Text("Settings", color = White, fontSize = 25.sp, fontWeight = FontWeight.SemiBold)
        }
        Spacer(Modifier.height(18.dp))
        androidx.compose.foundation.lazy.LazyColumn(verticalArrangement = Arrangement.spacedBy(13.dp)) {
            item {
                SettingsGroup(title = "PERSONALIZATION") {
                    Text("Accent colour", color = White, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                    Text("Choose your HiOS highlight colour.", color = Secondary, fontSize = 11.sp)
                    Spacer(Modifier.height(14.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(15.dp)) {
                        accents.forEachIndexed { index, color ->
                            Box(
                                Modifier.size(38.dp).clip(CircleShape).background(color)
                                    .clickable { onAccent(index) },
                                contentAlignment = Alignment.Center
                            ) {
                                if (accentIndex == index) Text("✓", color = Night, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
            item {
                SettingsGroup(title = "HOME SCREEN") {
                    SettingSwitch("Show app names", "Display labels below app icons", showLabels, onLabels)
                    HorizontalDivider(color = Color(0x223F4D61))
                    SettingSwitch("Compact icons", "Fit more apps in the app drawer", compactIcons, onCompact)
                    HorizontalDivider(color = Color(0x223F4D61))
                    SettingSwitch("Greeting", "Show a time-based greeting", showGreeting, onGreeting)
                }
            }
            item {
                SettingsGroup(title = "SYSTEM") {
                    Row(Modifier.fillMaxWidth().clickable { onSystemSettings() }.padding(vertical = 5.dp), verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text("Default home app", color = White, fontSize = 14.sp, fontWeight = FontWeight.Medium)
                            Text("Choose HiOS as your Android launcher", color = Secondary, fontSize = 11.sp)
                        }
                        Text("OPEN", color = Blue, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
            item {
                SettingsGroup(title = "ABOUT") {
                    Text("HiOS Launcher", color = White, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                    Text("Version 2.0 • Designed for Android phones", color = Secondary, fontSize = 11.sp)
                    Spacer(Modifier.height(5.dp))
                    Text("HiOS is a launcher app. Android system panels and the lock screen remain controlled by the device software.", color = Secondary, fontSize = 11.sp, lineHeight = 16.sp)
                }
            }
        }
    }
}

@Composable
private fun SettingsGroup(title: String, content: @Composable ColumnScope.() -> Unit) {
    Surface(color = PanelSoft, shape = RoundedCornerShape(22.dp), modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(17.dp), content = content)
    }
    Text(title, color = Blue, fontSize = 9.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.5.sp,
        modifier = Modifier.padding(start = 5.dp, top = 2.dp))
}

@Composable
private fun SettingSwitch(title: String, subtitle: String, checked: Boolean, onChecked: (Boolean) -> Unit) {
    Row(Modifier.fillMaxWidth().padding(vertical = 9.dp), verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) {
            Text(title, color = White, fontSize = 14.sp, fontWeight = FontWeight.Medium)
            Text(subtitle, color = Secondary, fontSize = 11.sp)
        }
        Switch(checked = checked, onCheckedChange = onChecked)
    }
}
