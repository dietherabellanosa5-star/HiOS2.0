package com.hios.launcher

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val Ink = Color(0xFF080D19)
private val Glass = Color(0xCC17243A)
private val Muted = Color(0xFF9EABC2)
private val Aqua = Color(0xFF77E4F5)
private val Lilac = Color(0xFFB6A2FF)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            HiOSApp(
                apps = loadApps(),
                showWelcome = !getSharedPreferences("hios_setup", MODE_PRIVATE).getBoolean("complete", false),
                onWelcomeComplete = {
                    getSharedPreferences("hios_setup", MODE_PRIVATE).edit().putBoolean("complete", true).apply()
                },
                onLaunch = { pkg -> packageManager.getLaunchIntentForPackage(pkg)?.let(::startActivity) }
            )
        }
    }

    private fun loadApps(): List<AppEntry> =
        packageManager.queryIntentActivities(
            Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER), 0
        ).mapNotNull { info ->
            val pkg = info.activityInfo?.packageName ?: return@mapNotNull null
            AppEntry(info.loadLabel(packageManager).toString(), pkg)
        }.distinctBy { it.packageName }.sortedBy { it.name.lowercase() }
}

data class AppEntry(val name: String, val packageName: String)

@Composable
private fun HiOSApp(
    apps: List<AppEntry>,
    showWelcome: Boolean,
    onWelcomeComplete: () -> Unit,
    onLaunch: (String) -> Unit
) {
    var page by remember { mutableStateOf(if (showWelcome) "Welcome" else "Home") }
    var search by remember { mutableStateOf("") }
    var accentChoice by remember { mutableIntStateOf(0) }
    val accent = if (accentChoice == 0) Aqua else Lilac
    val filtered = apps.filter { it.name.contains(search, ignoreCase = true) }

    MaterialTheme(colorScheme = darkColorScheme(primary = accent, background = Ink, surface = Glass)) {
        Box(
            Modifier.fillMaxSize().background(
                Brush.verticalGradient(listOf(Color(0xFF203657), Color(0xFF101A2D), Ink))
            )
        ) {
            when (page) {
                "Welcome" -> WelcomeScreen(accent) {
                    onWelcomeComplete()
                    page = "Home"
                }
                "Apps" -> AppDrawer(apps, search, { search = it }, filtered, accent, onLaunch, { page = "Home" })
                "Settings" -> SettingsPage(accentChoice, { accentChoice = it }, { page = "Home" })
                "Store" -> StorePage { page = "Home" }
                else -> HomeScreen(apps, accent, onLaunch, { page = it })
            }
        }
    }
}


@Composable
private fun WelcomeScreen(accent: Color, onContinue: () -> Unit) {
    Column(
        Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding()
            .padding(horizontal = 28.dp, vertical = 24.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Column {
            Text("HiOS", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold, letterSpacing = 3.sp)
            Spacer(Modifier.height(54.dp))
            Box(
                Modifier.size(104.dp).clip(RoundedCornerShape(34.dp))
                    .background(Brush.linearGradient(listOf(accent, Lilac))),
                contentAlignment = Alignment.Center
            ) {
                Text("H", color = Ink, fontSize = 56.sp, fontWeight = FontWeight.Black)
            }
            Spacer(Modifier.height(34.dp))
            Text("A fresh start.\nA space that's yours.", color = Color.White, fontSize = 37.sp,
                lineHeight = 43.sp, fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.height(16.dp))
            Text(
                "Welcome to HiOS. Make your home screen feel like you, keep your favourite apps close, and enjoy a calmer way to move around your phone.",
                color = Color(0xFFD0D9E8), fontSize = 15.sp, lineHeight = 24.sp
            )
            Spacer(Modifier.height(30.dp))
            Surface(color = Color(0x553B5271), shape = RoundedCornerShape(22.dp), modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    WelcomeFeature("⌂", "Your home", "A clean space for the apps you use most")
                    WelcomeFeature("▦", "Everything in one place", "Find installed apps with the app drawer")
                    WelcomeFeature("✦", "Make it yours", "Choose an accent colour in settings")
                }
            }
        }
        Column {
            Button(
                onClick = onContinue,
                modifier = Modifier.fillMaxWidth().height(58.dp),
                shape = RoundedCornerShape(20.dp),
                colors = ButtonDefaults.buttonColors(containerColor = accent, contentColor = Ink)
            ) {
                Text("Get started", fontSize = 16.sp, fontWeight = FontWeight.Bold)
            }
            Spacer(Modifier.height(12.dp))
            Text("You can change your launcher anytime in Android Settings.",
                color = Muted, fontSize = 11.sp, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
        }
    }
}

@Composable
private fun WelcomeFeature(symbol: String, title: String, subtitle: String) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
        Box(Modifier.size(42.dp).clip(RoundedCornerShape(14.dp)).background(Color(0x443D5978)),
            contentAlignment = Alignment.Center) {
            Text(symbol, color = Aqua, fontSize = 21.sp)
        }
        Column {
            Text(title, color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
            Text(subtitle, color = Muted, fontSize = 11.sp)
        }
    }
}

@Composable
private fun HomeScreen(
    apps: List<AppEntry>,
    accent: Color,
    onLaunch: (String) -> Unit,
    navigate: (String) -> Unit
) {
    val time = remember { SimpleDateFormat("h:mm", Locale.getDefault()).format(Date()) }
    val date = remember { SimpleDateFormat("EEEE, d MMMM", Locale.getDefault()).format(Date()) }
    val favorites = apps.filter { app ->
        val n = app.name.lowercase()
        n.contains("camera") || n.contains("phone") || n.contains("message") ||
            n.contains("chrome") || n.contains("youtube") || n.contains("gallery")
    }.take(4)

    Column(
        Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding()
            .padding(horizontal = 22.dp, vertical = 12.dp)
    ) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Column {
                Text("HiOS", color = Color.White, fontSize = 23.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.5.sp)
                Text("A calmer kind of smart.", color = accent, fontSize = 10.sp, letterSpacing = 1.sp)
            }
            Surface(color = Color(0x553B5273), shape = CircleShape, modifier = Modifier.size(42.dp).clickable { navigate("Settings") }) {
                Box(contentAlignment = Alignment.Center) { Text("⚙", color = Color.White, fontSize = 21.sp) }
            }
        }

        Spacer(Modifier.height(30.dp))
        Text(time, color = Color.White, fontSize = 66.sp, fontWeight = FontWeight.Light, letterSpacing = (-2).sp)
        Text(date, color = Color(0xFFD0D9E8), fontSize = 14.sp)
        Spacer(Modifier.height(22.dp))

        Surface(color = Color(0x553C5271), shape = RoundedCornerShape(28.dp), modifier = Modifier.fillMaxWidth()) {
            Row(Modifier.padding(horizontal = 18.dp, vertical = 15.dp), verticalAlignment = Alignment.CenterVertically) {
                Text("⌕", color = accent, fontSize = 24.sp)
                Spacer(Modifier.width(12.dp))
                Text("Search apps and more", color = Color(0xFFB8C4D7), fontSize = 14.sp)
                Spacer(Modifier.weight(1f))
                Text("MIC", color = Color(0xFFB8C4D7), fontSize = 9.sp, letterSpacing = 1.sp)
            }
        }

        Spacer(Modifier.height(18.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Surface(color = Color(0xAA243A59), shape = RoundedCornerShape(26.dp), modifier = Modifier.weight(1.2f).height(142.dp)) {
                Column(Modifier.padding(17.dp), verticalArrangement = Arrangement.SpaceBetween) {
                    Text("WEATHER", color = accent, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.4.sp)
                    Column {
                        Text("☀", color = Color(0xFFFFD58A), fontSize = 28.sp)
                        Text("Your day, at a glance", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Medium)
                        Text("Weather provider coming soon", color = Muted, fontSize = 9.sp)
                    }
                }
            }
            Surface(color = Color(0xAA29314F), shape = RoundedCornerShape(26.dp), modifier = Modifier.weight(0.8f).height(142.dp).clickable { navigate("Store") }) {
                Column(Modifier.padding(17.dp), verticalArrangement = Arrangement.SpaceBetween) {
                    Text("DISCOVER", color = Lilac, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.2.sp)
                    Column {
                        Text("✦", color = Lilac, fontSize = 30.sp)
                        Text("HiOS Store", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                        Text("Explore apps", color = Muted, fontSize = 10.sp)
                    }
                }
            }
        }

        Spacer(Modifier.height(25.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text("Favourites", color = Color.White, fontSize = 17.sp, fontWeight = FontWeight.SemiBold)
            Text("All apps  ↗", color = accent, fontSize = 12.sp, modifier = Modifier.clickable { navigate("Apps") })
        }
        Spacer(Modifier.height(14.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(14.dp)) {
            if (favorites.isEmpty()) {
                repeat(4) { index -> FavoriteIcon(listOf("Phone", "Messages", "Camera", "Browser")[index], accent, Modifier.weight(1f)) {} }
            } else {
                favorites.forEach { app -> FavoriteIcon(app.name, accent, Modifier.weight(1f)) { onLaunch(app.packageName) } }
            }
        }

        Spacer(Modifier.weight(1f))
        Surface(color = Color(0x773B4E6B), shape = RoundedCornerShape(30.dp), modifier = Modifier.fillMaxWidth()) {
            Row(Modifier.padding(horizontal = 10.dp, vertical = 10.dp), horizontalArrangement = Arrangement.SpaceEvenly, verticalAlignment = Alignment.CenterVertically) {
                DockShortcut("⌂", "Home", accent) {}
                DockShortcut("▦", "Apps", accent) { navigate("Apps") }
                DockShortcut("✦", "Store", accent) { navigate("Store") }
                DockShortcut("⚙", "Settings", accent) { navigate("Settings") }
            }
        }
        Spacer(Modifier.height(10.dp))
        Text("HIOS  •  YOUR SPACE, YOUR RULES", color = Color(0xFF71819B), fontSize = 9.sp, letterSpacing = 1.5.sp, modifier = Modifier.align(Alignment.CenterHorizontally))
    }
}

@Composable
private fun FavoriteIcon(name: String, accent: Color, modifier: Modifier = Modifier, action: () -> Unit) {
    Column(modifier.clickable(onClick = action), horizontalAlignment = Alignment.CenterHorizontally) {
        Surface(color = Color(0xAA263A57), shape = RoundedCornerShape(21.dp), modifier = Modifier.size(58.dp)) {
            Box(contentAlignment = Alignment.Center) {
                Text(name.take(1).uppercase(), color = accent, fontSize = 24.sp, fontWeight = FontWeight.SemiBold)
            }
        }
        Spacer(Modifier.height(7.dp))
        Text(name, color = Color.White, fontSize = 10.sp, maxLines = 1, textAlign = TextAlign.Center)
    }
}

@Composable
private fun DockShortcut(symbol: String, label: String, accent: Color, action: () -> Unit) {
    Column(Modifier.clickable(onClick = action).padding(horizontal = 12.dp, vertical = 3.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Text(symbol, color = accent, fontSize = 22.sp)
        Text(label, color = Color.White, fontSize = 9.sp)
    }
}

@Composable
private fun AppDrawer(
    apps: List<AppEntry>, search: String, onSearch: (String) -> Unit,
    filtered: List<AppEntry>, accent: Color, onLaunch: (String) -> Unit, onBack: () -> Unit
) {
    Column(Modifier.fillMaxSize().statusBarsPadding().padding(horizontal = 20.dp, vertical = 12.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("‹", color = Color.White, fontSize = 34.sp, modifier = Modifier.clickable { onBack() })
            Spacer(Modifier.width(12.dp))
            Column {
                Text("All apps", color = Color.White, fontSize = 26.sp, fontWeight = FontWeight.SemiBold)
                Text("${apps.size} apps installed", color = Muted, fontSize = 11.sp)
            }
        }
        Spacer(Modifier.height(18.dp))
        Surface(color = Color(0x553B5271), shape = RoundedCornerShape(22.dp), modifier = Modifier.fillMaxWidth()) {
            Row(Modifier.padding(horizontal = 16.dp, vertical = 13.dp), verticalAlignment = Alignment.CenterVertically) {
                Text("⌕", color = accent, fontSize = 22.sp)
                Spacer(Modifier.width(10.dp))
                BasicTextField(value = search, onValueChange = onSearch, singleLine = true, textStyle = androidx.compose.ui.text.TextStyle(color = Color.White, fontSize = 14.sp), decorationBox = { inner ->
                    if (search.isEmpty()) Text("Find an app", color = Muted, fontSize = 14.sp)
                    inner()
                }, modifier = Modifier.fillMaxWidth())
            }
        }
        Spacer(Modifier.height(16.dp))
        LazyVerticalGrid(columns = GridCells.Fixed(4), verticalArrangement = Arrangement.spacedBy(20.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(filtered) { app ->
                Column(Modifier.clickable { onLaunch(app.packageName) }, horizontalAlignment = Alignment.CenterHorizontally) {
                    Surface(color = Color(0xFF253954), shape = RoundedCornerShape(19.dp), modifier = Modifier.size(57.dp)) {
                        Box(contentAlignment = Alignment.Center) { Text(app.name.take(1).uppercase(), color = accent, fontSize = 24.sp, fontWeight = FontWeight.Bold) }
                    }
                    Spacer(Modifier.height(6.dp))
                    Text(app.name, color = Color.White, fontSize = 10.sp, maxLines = 1, textAlign = TextAlign.Center)
                }
            }
        }
    }
}

@Composable
private fun SettingsPage(accentChoice: Int, onAccent: (Int) -> Unit, onBack: () -> Unit) {
    Column(Modifier.fillMaxSize().statusBarsPadding().padding(22.dp)) {
        Text("‹  Settings", color = Color.White, fontSize = 27.sp, modifier = Modifier.clickable { onBack() })
        Spacer(Modifier.height(26.dp))
        Text("PERSONALIZATION", color = Aqua, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.5.sp)
        Spacer(Modifier.height(14.dp))
        Surface(color = Glass, shape = RoundedCornerShape(22.dp), modifier = Modifier.fillMaxWidth()) {
            Column(Modifier.padding(18.dp)) {
                Text("Accent colour", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
                Text("Choose the highlight colour used across HiOS.", color = Muted, fontSize = 12.sp)
                Spacer(Modifier.height(16.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    listOf(Aqua, Lilac).forEachIndexed { index, color ->
                        Surface(color = color, shape = CircleShape, modifier = Modifier.size(42.dp).clickable { onAccent(index) }) {
                            if (accentChoice == index) Box(contentAlignment = Alignment.Center) { Text("✓", color = Ink, fontWeight = FontWeight.Bold) }
                        }
                    }
                }
            }
        }
        Spacer(Modifier.height(14.dp))
        SettingCard("Home screen", "Icon layout and favourites")
        SettingCard("App drawer", "Search and app list")
        SettingCard("About HiOS", "Launcher release • 10.0.9")
        Spacer(Modifier.weight(1f))
        Text("HiOS is an Android launcher. It does not replace protected system panels or the lock screen.", color = Muted, fontSize = 11.sp, lineHeight = 16.sp)
    }
}

@Composable
private fun SettingCard(title: String, subtitle: String) {
    Surface(color = Glass, shape = RoundedCornerShape(18.dp), modifier = Modifier.fillMaxWidth().padding(bottom = 10.dp)) {
        Column(Modifier.padding(16.dp)) {
            Text(title, color = Color.White, fontWeight = FontWeight.SemiBold)
            Text(subtitle, color = Muted, fontSize = 12.sp)
        }
    }
}

@Composable
private fun StorePage(onBack: () -> Unit) {
    Column(Modifier.fillMaxSize().statusBarsPadding().padding(22.dp)) {
        Text("‹  HiOS Store", color = Color.White, fontSize = 27.sp, modifier = Modifier.clickable { onBack() })
        Spacer(Modifier.height(28.dp))
        Text("DISCOVER", color = Lilac, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.5.sp)
        Spacer(Modifier.height(8.dp))
        Text("A place for your next favourite app.", color = Color.White, fontSize = 25.sp, fontWeight = FontWeight.SemiBold)
        Spacer(Modifier.height(12.dp))
        Text("The catalogue is not connected yet. This preview does not download or install apps. Future listings will use trusted sources.", color = Muted, fontSize = 14.sp, lineHeight = 21.sp)
    }
}
