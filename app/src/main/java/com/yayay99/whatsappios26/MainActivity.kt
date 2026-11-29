package com.yayay99.whatsappios26

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val Accent = Color(0xFF16A765)
private val Ink = Color(0xFF101114)
private val Secondary = Color(0xFF8A8D93)
private val Canvas = Color(0xFFF2F2F7)
private val Line = Color(0xFFE5E5EA)

private data class ChatItem(val name: String, val message: String, val time: String, val initial: String, val unread: Int, val tint: Color)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = android.graphics.Color.rgb(242, 242, 247)
        window.navigationBarColor = android.graphics.Color.rgb(249, 249, 251)
        window.decorView.systemUiVisibility = android.view.View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR or android.view.View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR
        setContent {
            MaterialTheme(colorScheme = lightColorScheme(primary = Accent, background = Canvas, surface = Color.White)) {
                WhatsAppStyleApp()
            }
        }
    }
}

@Composable
private fun WhatsAppStyleApp() {
    var tab by remember { mutableStateOf("Chats") }
    var page by remember { mutableStateOf<String?>(null) }
    var search by remember { mutableStateOf("") }
    var query by remember { mutableStateOf("") }
    var notice by remember { mutableStateOf<String?>(null) }

    Scaffold(
        containerColor = Canvas,
        bottomBar = {
            if (page == null) NavigationBar(
                modifier = Modifier.height(78.dp),
                containerColor = Color(0xFFF9F9FB),
                tonalElevation = 0.dp
            ) {
                val nav = listOf(
                    Triple("Updates", Icons.Default.Autorenew, "Updates"),
                    Triple("Calls", Icons.Default.Call, "Calls"),
                    Triple("Communities", Icons.Default.Groups, "Communities"),
                    Triple("Chats", Icons.Default.ChatBubble, "Chats"),
                    Triple("Settings", Icons.Default.Settings, "Settings")
                )
                nav.forEach { (label, icon, key) ->
                    NavigationBarItem(
                        selected = tab == key,
                        onClick = { tab = key },
                        icon = { Icon(icon, null, modifier = Modifier.size(23.dp)) },
                        label = { Text(label, fontSize = 10.sp, maxLines = 1) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = Accent,
                            selectedTextColor = Accent,
                            indicatorColor = Color(0xFFE3F4EA),
                            unselectedIconColor = Color(0xFF777A80),
                            unselectedTextColor = Color(0xFF777A80)
                        )
                    )
                }
            }
        }
    ) { padding ->
        Column(Modifier.fillMaxSize().padding(padding).background(Canvas)) {
            if (page != null) {
                when (page) {
                    "Linked Devices" -> LinkedDevicesPage(onBack = { page = "Settings" }, onNotice = { notice = it })
                    "Account", "Privacy", "Chat Settings", "Notifications", "Storage and Data", "Help" ->
                        DetailPage(title = page!!, onBack = { page = "Settings" }, onNotice = { notice = it })
                    "Chat Preview" -> DetailPage(title = query, onBack = { page = null }, onNotice = { notice = it })
                    else -> page = null
                }
            } else when (tab) {
                "Chats" -> {
                    Header(title = "Chats", leading = "Edit", trailingIcon = Icons.Default.Edit, onLeading = { notice = "Belum ada chat untuk diedit." }, onTrailing = { notice = "Chat baru akan tersedia setelah akun terhubung melalui cara resmi." })
                    SearchField(search, { search = it })
                    Column(
                        Modifier.fillMaxSize().weight(1f).padding(horizontal = 28.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Box(Modifier.size(86.dp).clip(CircleShape).background(Color(0xFFE3F4EA)), contentAlignment = Alignment.Center) {
                            Icon(Icons.Default.ChatBubbleOutline, null, tint = Accent, modifier = Modifier.size(42.dp))
                        }
                        Spacer(Modifier.height(18.dp))
                        Text(if (search.isBlank()) "Belum ada chat" else "Tidak ada hasil", color = Ink, fontSize = 21.sp, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.height(8.dp))
                        Text(
                            if (search.isBlank()) "Daftar chat masih kosong. Chat hanya akan ditampilkan jika akun benar-benar terhubung dan data chat tersedia." else "Tidak ada chat yang cocok dengan pencarian ini.",
                            color = Secondary, fontSize = 13.sp, lineHeight = 19.sp,
                            textAlign = androidx.compose.ui.text.style.TextAlign.Center
                        )
                        Spacer(Modifier.height(18.dp))
                        OutlinedButton(onClick = { page = "Linked Devices" }, shape = RoundedCornerShape(12.dp)) {
                            Icon(Icons.Default.Devices, null); Spacer(Modifier.width(8.dp)); Text("Linked Devices")
                        }
                    }
                }
                "Updates" -> UpdatesPage()
                "Calls" -> CallsPage(onNotice = { notice = it })
                "Communities" -> PlaceholderPage("Communities", "Tetap terhubung dengan komunitas dan grup.", Icons.Default.Groups, onNotice = { notice = "Halaman Communities adalah pratinjau antarmuka." })
                "Settings" -> SettingsPage(
                    onOpen = { page = it },
                    onNotice = { notice = it }
                )
            }
        }
    }
    notice?.let { message ->
        AlertDialog(
            onDismissRequest = { notice = null },
            title = { Text("WhatsApp iOS 26 style") },
            text = { Text(message) },
            confirmButton = { TextButton(onClick = { notice = null }) { Text("OK") } }
        )
    }
}

@Composable
private fun Header(title: String, leading: String? = null, trailingIcon: androidx.compose.ui.graphics.vector.ImageVector? = null, onLeading: () -> Unit = {}, onTrailing: () -> Unit = {}) {
    Column(Modifier.fillMaxWidth().padding(start = 18.dp, end = 20.dp, top = 8.dp, bottom = 10.dp)) {
        Row(Modifier.fillMaxWidth().height(30.dp), verticalAlignment = Alignment.CenterVertically) {
            if (leading != null) Text(leading, color = Accent, fontSize = 16.sp, modifier = Modifier.clickable { onLeading() })
            Spacer(Modifier.weight(1f))
            if (trailingIcon != null) Icon(trailingIcon, null, tint = Accent, modifier = Modifier.size(23.dp).clickable { onTrailing() })
        }
        Spacer(Modifier.height(3.dp))
        Text(title, color = Ink, fontSize = 34.sp, lineHeight = 39.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun SearchField(value: String, onValue: (String) -> Unit) {
    Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp).clip(RoundedCornerShape(12.dp)).background(Color(0xFFE5E5EA)).padding(horizontal = 11.dp, vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
        Icon(Icons.Default.Search, null, tint = Secondary, modifier = Modifier.size(18.dp))
        Spacer(Modifier.width(7.dp))
        BasicTextField(value = value, onValueChange = onValue, singleLine = true, textStyle = androidx.compose.ui.text.TextStyle(fontSize = 15.sp, color = Ink), modifier = Modifier.weight(1f), decorationBox = { inner -> if (value.isEmpty()) Text("Search", color = Secondary, fontSize = 15.sp); inner() })
        if (value.isNotEmpty()) Icon(Icons.Default.Close, null, tint = Secondary, modifier = Modifier.clickable { onValue("") })
    }
}

@Composable
private fun Avatar(initial: String, tint: Color, size: Int) {
    Box(Modifier.size(size.dp).clip(CircleShape).background(tint), contentAlignment = Alignment.Center) {
        Text(initial, color = Color.White, fontSize = (size / 2.5).sp, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
private fun UpdatesPage() {
    Column(Modifier.fillMaxSize().background(Canvas)) {
        Text("Updates", color = Ink, fontSize = 34.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 20.dp, vertical = 18.dp))
        Text("Status", color = Ink, fontSize = 20.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 20.dp))
        Row(Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 15.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(62.dp).clip(CircleShape).background(Color(0xFFE3F4EA)), contentAlignment = Alignment.Center) {
                Box(Modifier.size(54.dp).clip(CircleShape).background(Color.White), contentAlignment = Alignment.Center) {
                    Icon(Icons.Default.Add, null, tint = Accent, modifier = Modifier.size(30.dp))
                }
            }
            Spacer(Modifier.width(13.dp))
            Column(Modifier.weight(1f)) {
                Text("My status", color = Ink, fontWeight = FontWeight.SemiBold, fontSize = 15.sp)
                Text("Tap to add status", color = Secondary, fontSize = 13.sp)
            }
            Text("Share", color = Accent, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
        }
        HorizontalDivider(color = Line)
        Row(Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 16.dp), verticalAlignment = Alignment.CenterVertically) {
            Text("Channels", color = Ink, fontSize = 20.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.weight(1f))
            Text("Explore", color = Accent, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
        }
        Text("Get updates from people and organizations you care about.", color = Secondary, fontSize = 13.sp, modifier = Modifier.padding(horizontal = 20.dp))
        Spacer(Modifier.height(22.dp))
        Column(Modifier.fillMaxWidth().padding(horizontal = 20.dp).clip(RoundedCornerShape(18.dp)).background(Color.White).padding(18.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(Icons.Default.Campaign, null, tint = Accent, modifier = Modifier.size(36.dp))
            Spacer(Modifier.height(9.dp))
            Text("Discover channels", color = Ink, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
            Text("Channel updates will appear here when connected through WhatsApp.", color = Secondary, fontSize = 12.sp, lineHeight = 17.sp, textAlign = androidx.compose.ui.text.style.TextAlign.Center, modifier = Modifier.padding(top = 5.dp))
        }
    }
}

@Composable
private fun CallsPage(onNotice: (String) -> Unit) {
    Column(Modifier.fillMaxSize().background(Canvas).verticalScroll(rememberScrollState())) {
        Row(Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 18.dp), verticalAlignment = Alignment.CenterVertically) {
            Text("Calls", color = Ink, fontSize = 34.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.weight(1f))
            Icon(Icons.Default.AddIcCall, null, tint = Accent, modifier = Modifier.size(24.dp).clickable {
                onNotice("Panggilan WhatsApp sungguhan hanya tersedia melalui aplikasi WhatsApp resmi.")
            })
        }
        Column(Modifier.fillMaxWidth().padding(horizontal = 16.dp).clip(RoundedCornerShape(18.dp)).background(Color.White).padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(48.dp).clip(CircleShape).background(Color(0xFFE3F4EA)), contentAlignment = Alignment.Center) {
                    Icon(Icons.Default.Link, null, tint = Accent, modifier = Modifier.size(24.dp))
                }
                Spacer(Modifier.width(13.dp))
                Column(Modifier.weight(1f)) {
                    Text("Create call link", color = Ink, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                    Text("Share a link for your WhatsApp call", color = Secondary, fontSize = 12.sp)
                }
                Icon(Icons.Default.ChevronRight, null, tint = Secondary)
            }
            HorizontalDivider(color = Line, modifier = Modifier.padding(vertical = 14.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(48.dp).clip(CircleShape).background(Color(0xFFE3F4EA)), contentAlignment = Alignment.Center) {
                    Icon(Icons.Default.Call, null, tint = Accent, modifier = Modifier.size(23.dp))
                }
                Spacer(Modifier.width(13.dp))
                Column(Modifier.weight(1f)) {
                    Text("Start a new call", color = Ink, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                    Text("Voice or video call", color = Secondary, fontSize = 12.sp)
                }
                Icon(Icons.Default.ChevronRight, null, tint = Secondary)
            }
        }
        Text("Recent", color = Ink, fontSize = 20.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(start = 20.dp, top = 25.dp, bottom = 12.dp))
        Column(Modifier.fillMaxWidth().padding(horizontal = 16.dp).clip(RoundedCornerShape(18.dp)).background(Color.White).padding(horizontal = 20.dp, vertical = 28.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(Icons.Default.Call, null, tint = Secondary, modifier = Modifier.size(34.dp))
            Spacer(Modifier.height(10.dp))
            Text("No recent calls", color = Ink, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
            Text("Your call history will appear here.", color = Secondary, fontSize = 12.sp, modifier = Modifier.padding(top = 5.dp))
        }
        Spacer(Modifier.height(20.dp))
        Text("This is a visual preview. Calls and call history are handled by the official WhatsApp app.", color = Secondary, fontSize = 11.sp, lineHeight = 16.sp, modifier = Modifier.padding(horizontal = 20.dp))
    }
}

@Composable
private fun SettingsPage(onOpen: (String) -> Unit, onNotice: (String) -> Unit) {
    Column(Modifier.fillMaxSize().background(Canvas).verticalScroll(rememberScrollState())) {
        Text("Settings", color = Ink, fontSize = 34.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 20.dp, vertical = 18.dp))
        Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 7.dp).clip(RoundedCornerShape(18.dp)).background(Color.White).clickable { onNotice("Profil contoh. Untuk mengubah profil akun, gunakan WhatsApp resmi.") }.padding(15.dp), verticalAlignment = Alignment.CenterVertically) {
            Avatar("U", Color(0xFFD3E5D8), 54)
            Spacer(Modifier.width(13.dp))
            Column(Modifier.weight(1f)) {
                Text("Your profile", color = Ink, fontSize = 17.sp, fontWeight = FontWeight.SemiBold)
                Text("Hey there! I am using WhatsApp.", color = Secondary, fontSize = 12.sp)
            }
            Icon(Icons.Default.QrCode, null, tint = Secondary)
        }
        Spacer(Modifier.height(18.dp))
        val groups = listOf(
            listOf(
                Triple(Icons.Default.Star, "Starred", "Your favorite messages"),
                Triple(Icons.Default.Devices, "Linked Devices", "Link a device")
            ),
            listOf(
                Triple(Icons.Default.Key, "Account", "Security notifications, change number"),
                Triple(Icons.Default.Lock, "Privacy", "Block contacts, disappearing messages"),
                Triple(Icons.Default.Face, "Avatar", "Create your avatar")
            ),
            listOf(
                Triple(Icons.Default.ChatBubbleOutline, "Chat Settings", "Theme, wallpaper, chat history"),
                Triple(Icons.Default.Notifications, "Notifications", "Message, group and call tones"),
                Triple(Icons.Default.Storage, "Storage and Data", "Network usage, auto-download")
            ),
            listOf(
                Triple(Icons.Default.HelpOutline, "Help", "Help center, contact us")
            )
        )
        groups.forEach { group ->
            Column(Modifier.fillMaxWidth().padding(horizontal = 16.dp).clip(RoundedCornerShape(17.dp)).background(Color.White)) {
                group.forEachIndexed { index, item ->
                    val (icon, title, subtitle) = item
                    Row(Modifier.fillMaxWidth().clickable {
                        if (title == "Starred" || title == "Avatar") onNotice("$title adalah pratinjau. Kelola fitur ini di WhatsApp resmi.")
                        else onOpen(title)
                    }.padding(horizontal = 15.dp, vertical = 14.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(icon, null, tint = Accent, modifier = Modifier.size(22.dp))
                        Spacer(Modifier.width(15.dp))
                        Column(Modifier.weight(1f)) {
                            Text(title, color = Ink, fontSize = 15.sp)
                            Text(subtitle, color = Secondary, fontSize = 11.sp)
                        }
                        Icon(Icons.Default.ChevronRight, null, tint = Secondary, modifier = Modifier.size(19.dp))
                    }
                    if (index != group.lastIndex) HorizontalDivider(color = Line, modifier = Modifier.padding(start = 52.dp))
                }
            }
            Spacer(Modifier.height(12.dp))
        }
        Text("WhatsApp iOS 26 style • Independent interface preview", color = Secondary, fontSize = 11.sp, modifier = Modifier.align(Alignment.CenterHorizontally).padding(top = 4.dp, bottom = 18.dp))
    }
}

@Composable
private fun LinkedDevicesPage(onBack: () -> Unit, onNotice: (String) -> Unit) {
    val context = LocalContext.current
    Column(Modifier.fillMaxSize().background(Canvas).padding(horizontal = 18.dp, vertical = 10.dp)) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            TextButton(onClick = onBack, contentPadding = PaddingValues(0.dp)) { Icon(Icons.Default.ChevronLeft, null); Text("Settings") }
            Spacer(Modifier.weight(1f))
            Text("Linked Devices", color = Ink, fontSize = 18.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.width(58.dp))
        }
        Spacer(Modifier.height(24.dp))
        Text("Tautkan perangkat", color = Ink, fontSize = 27.sp, fontWeight = FontWeight.Bold)
        Text("Gunakan proses penautan resmi dari WhatsApp agar akun dan pesan tetap aman.", color = Secondary, fontSize = 14.sp, modifier = Modifier.padding(top = 7.dp, bottom = 20.dp))
        Card(Modifier.fillMaxWidth(), shape = RoundedCornerShape(22.dp), colors = CardDefaults.cardColors(containerColor = Color.White)) {
            Column(Modifier.fillMaxWidth().padding(20.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Box(Modifier.size(116.dp).clip(RoundedCornerShape(26.dp)).background(Color(0xFFE3F4EA)), contentAlignment = Alignment.Center) {
                    Icon(Icons.Default.Devices, null, tint = Accent, modifier = Modifier.size(58.dp))
                }
                Spacer(Modifier.height(16.dp))
                Text("Buka WhatsApp resmi", color = Ink, fontSize = 19.sp, fontWeight = FontWeight.Bold)
                Text("Di WhatsApp, buka Setelan > Perangkat tertaut > Tautkan perangkat. Ikuti instruksi di aplikasi resmi untuk memindai QR atau memakai kode.", color = Secondary, fontSize = 13.sp, lineHeight = 19.sp, textAlign = androidx.compose.ui.text.style.TextAlign.Center, modifier = Modifier.padding(top = 8.dp, bottom = 18.dp))
                Button(
                    onClick = {
                        val launchIntent = context.packageManager.getLaunchIntentForPackage("com.whatsapp")
                            ?: context.packageManager.getLaunchIntentForPackage("com.whatsapp.w4b")
                        if (launchIntent != null) {
                            context.startActivity(launchIntent)
                        } else {
                            onNotice("WhatsApp resmi belum ditemukan di perangkat ini. Instal atau perbarui WhatsApp dari Play Store, lalu coba lagi.")
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(Icons.Default.OpenInNew, null); Spacer(Modifier.width(8.dp)); Text("Buka WhatsApp resmi")
                }
            }
        }
        Spacer(Modifier.height(18.dp))
        Card(Modifier.fillMaxWidth(), shape = RoundedCornerShape(18.dp), colors = CardDefaults.cardColors(containerColor = Color.White)) {
            Column(Modifier.padding(18.dp)) {
                Text("Langkah penautan", color = Ink, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.height(12.dp))
                Text("1. Buka WhatsApp resmi di ponsel ini.", color = Ink, fontSize = 13.sp)
                Spacer(Modifier.height(8.dp))
                Text("2. Masuk ke Setelan lalu pilih Perangkat tertaut.", color = Ink, fontSize = 13.sp)
                Spacer(Modifier.height(8.dp))
                Text("3. Ikuti proses resmi WhatsApp pada perangkat yang ingin ditautkan.", color = Ink, fontSize = 13.sp)
            }
        }
        Spacer(Modifier.height(14.dp))
        Text("Aplikasi ini tidak meminta OTP/PIN, tidak membaca QR, dan tidak mengambil sesi WhatsApp. Tombol di atas hanya membuka aplikasi resmi.", color = Secondary, fontSize = 11.sp, lineHeight = 16.sp)
    }
}

@Composable
private fun DetailPage(title: String, onBack: () -> Unit, onNotice: (String) -> Unit) {
    Column(Modifier.fillMaxSize()) {
        Row(Modifier.fillMaxWidth().padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            TextButton(onClick = onBack) { Icon(Icons.Default.ChevronLeft, null); Text("Settings") }
            Spacer(Modifier.weight(1f)); Text(title, color = Ink, fontWeight = FontWeight.Bold, fontSize = 18.sp); Spacer(Modifier.width(70.dp))
        }
        Text(title, color = Ink, fontSize = 27.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(22.dp))
        Text("Pengaturan ini merupakan pratinjau tampilan. Untuk mengubah pengaturan akun sungguhan, gunakan aplikasi WhatsApp resmi.", color = Secondary, fontSize = 14.sp, modifier = Modifier.padding(horizontal = 22.dp))
        Spacer(Modifier.height(20.dp))
        TextButton(onClick = { onNotice("Pengaturan akun tidak diubah dari aplikasi pratinjau ini.") }, modifier = Modifier.padding(horizontal = 16.dp)) { Text("Learn more") }
    }
}

@Composable
private fun PlaceholderPage(title: String, subtitle: String, icon: androidx.compose.ui.graphics.vector.ImageVector, onNotice: () -> Unit) {
    Column(Modifier.fillMaxSize().padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
        Box(Modifier.size(78.dp).clip(CircleShape).background(Color(0xFFE3F4EA)), contentAlignment = Alignment.Center) { Icon(icon, null, tint = Accent, modifier = Modifier.size(38.dp)) }
        Spacer(Modifier.height(18.dp)); Text(title, color = Ink, fontSize = 25.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(8.dp)); Text(subtitle, color = Secondary, fontSize = 14.sp)
        Spacer(Modifier.height(18.dp)); Button(onClick = onNotice) { Text("About this feature") }
    }
}
