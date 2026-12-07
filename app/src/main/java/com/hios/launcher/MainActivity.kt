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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val Night = Color(0xFF080D1B)
private val Panel = Color(0xFF151E33)
private val Cyan = Color(0xFF55D9FF)
private val Violet = Color(0xFF9878FF)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            HiOSApp(
                apps = loadApps(),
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
private fun HiOSApp(apps: List<AppEntry>, onLaunch: (String) -> Unit) {
    var page by remember { mutableStateOf("Home") }
    var search by remember { mutableStateOf("") }
    var showApps by remember { mutableStateOf(false) }
    var accent by remember { mutableIntStateOf(0) }
    val filtered = apps.filter { it.name.contains(search, ignoreCase = true) }
    val primary = if (accent == 0) Cyan else Violet

    MaterialTheme(colorScheme = darkColorScheme(background = Night, surface = Panel, primary = primary)) {
        Box(
            Modifier.fillMaxSize().background(
                Brush.verticalGradient(listOf(Color(0xFF17264A), Night, Color(0xFF090B15)))
            )
        ) {
            when (page) {
                "Settings" -> SettingsPage(
                    onBack = { page = "Home" },
                    accent = accent,
                    onAccent = { accent = it }
                )
                "Store" -> StorePage(onBack = { page = "Home" })
                else -> {
                    Column(Modifier.fillMaxSize().padding(horizontal = 22.dp, vertical = 28.dp)) {
                        Row(
                            Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text("HiOS", color = Color.White, fontSize = 28.sp, fontWeight = FontWeight.Bold)
                                Text("THREE ECOSYSTEMS. ONE EXPERIENCE.", color = primary, fontSize = 9.sp, letterSpacing = 1.2.sp)
                            }
                            Text("⚙", color = Color.White, fontSize = 25.sp, modifier = Modifier.clickable { page = "Settings" })
                        }
                        Spacer(Modifier.height(48.dp))
                        Text("Good day.", color = Color.White, fontSize = 36.sp, fontWeight = FontWeight.Light)
                        Text("Your space. Your rules.", color = Color.LightGray, fontSize = 14.sp)
                        Spacer(Modifier.height(22.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            InfoTile("WEATHER", "Weather widget coming soon", Modifier.weight(1f))
                            InfoTile("QUICK NOTE", "Your notes, at a glance", Modifier.weight(1f))
                        }
                        Spacer(Modifier.weight(1f))
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                            DockItem("Apps") { showApps = true }
                            DockItem("Store") { page = "Store" }
                            DockItem("Settings") { page = "Settings" }
                        }
                        Spacer(Modifier.height(12.dp))
                        Text("HiOS Launcher • Preview 0.1.0", color = Color.Gray, fontSize = 11.sp, modifier = Modifier.align(Alignment.CenterHorizontally))
                    }
                    if (showApps) {
                        Column(Modifier.fillMaxSize().background(Night).padding(20.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text("‹", color = Color.White, fontSize = 30.sp, modifier = Modifier.clickable { showApps = false })
                                Spacer(Modifier.width(12.dp))
                                Text("All apps", color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.SemiBold)
                            }
                            Spacer(Modifier.height(14.dp))
                            OutlinedTextField(
                                value = search,
                                onValueChange = { search = it },
                                label = { Text("Search apps") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                            Spacer(Modifier.height(12.dp))
                            LazyVerticalGrid(
                                columns = GridCells.Fixed(4),
                                verticalArrangement = Arrangement.spacedBy(18.dp),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                items(filtered) { app ->
                                    Column(
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        modifier = Modifier.clickable { onLaunch(app.packageName) }.padding(4.dp)
                                    ) {
                                        Surface(shape = RoundedCornerShape(18.dp), color = Panel, modifier = Modifier.size(54.dp)) {
                                            Box(contentAlignment = Alignment.Center) {
                                                Text(app.name.take(1).uppercase(), color = primary, fontSize = 23.sp, fontWeight = FontWeight.Bold)
                                            }
                                        }
                                        Spacer(Modifier.height(5.dp))
                                        Text(app.name, color = Color.White, fontSize = 10.sp, maxLines = 1)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun InfoTile(title: String, body: String, modifier: Modifier) {
    Surface(modifier = modifier.height(112.dp), shape = RoundedCornerShape(22.dp), color = Color(0xAA1A2945)) {
        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.SpaceBetween) {
            Text(title, color = Cyan, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
            Text(body, color = Color.White, fontSize = 13.sp)
        }
    }
}

@Composable
private fun DockItem(label: String, action: () -> Unit) {
    Surface(shape = RoundedCornerShape(18.dp), color = Color(0xAA253452), modifier = Modifier.clickable(onClick = action)) {
        Text(label, color = Color.White, modifier = Modifier.padding(horizontal = 20.dp, vertical = 13.dp), fontSize = 12.sp)
    }
}

@Composable
private fun SettingsPage(onBack: () -> Unit, accent: Int, onAccent: (Int) -> Unit) {
    Column(Modifier.fillMaxSize().padding(22.dp)) {
        Text("‹  HiOS Settings", color = Color.White, fontSize = 25.sp, modifier = Modifier.clickable { onBack() })
        Spacer(Modifier.height(22.dp))
        Text("Personalization", color = Cyan, fontWeight = FontWeight.Bold)
        Text("Accent color", color = Color.White, modifier = Modifier.padding(top = 14.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.padding(vertical = 12.dp)) {
            listOf(Cyan, Violet, Color(0xFFFF8A65), Color(0xFF75D69C)).forEachIndexed { index, color ->
                Surface(
                    shape = RoundedCornerShape(50),
                    color = color,
                    modifier = Modifier.size(42.dp).clickable { onAccent(index % 2) }
                ) {}
            }
        }
        HorizontalDivider(color = Color.DarkGray)
        SettingLine("Home screen", "Grid, labels and icon layout")
        SettingLine("Widgets", "Glanceable information")
        SettingLine("Animations", "Motion and transition preferences")
        SettingLine("Privacy", "Android app permissions shortcut")
        SettingLine("About HiOS", "Version 0.1.0 • Android launcher")
        Spacer(Modifier.weight(1f))
        Text("HiOS is a launcher, not replacement Android firmware.", color = Color.Gray, fontSize = 11.sp)
    }
}

@Composable
private fun SettingLine(title: String, subtitle: String) {
    Column(Modifier.fillMaxWidth().padding(vertical = 13.dp)) {
        Text(title, color = Color.White, fontWeight = FontWeight.SemiBold)
        Text(subtitle, color = Color.LightGray, fontSize = 12.sp)
    }
}

@Composable
private fun StorePage(onBack: () -> Unit) {
    Column(Modifier.fillMaxSize().padding(22.dp)) {
        Text("‹  HiOS Store", color = Color.White, fontSize = 25.sp, modifier = Modifier.clickable { onBack() })
        Spacer(Modifier.height(20.dp))
        Text("Discover", color = Cyan, fontSize = 13.sp, fontWeight = FontWeight.Bold)
        Text("Your apps, all in one place.", color = Color.White, fontSize = 23.sp)
        Spacer(Modifier.height(14.dp))
        Text(
            "The store catalogue is being prepared. This preview does not download or install apps. Future releases will use trusted sources and verified package information.",
            color = Color.LightGray, fontSize = 14.sp, lineHeight = 21.sp
        )
    }
}
