package com.yayay99.whatsappios26

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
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

    val chats = listOf(
        ChatItem("Nadia", "Oke, nanti aku kabari ya", "09.41", "N", 2, Color(0xFFE7B8AC)),
        ChatItem("Keluarga ❤️", "Ibu: Jangan lupa makan", "09.18", "K", 1, Color(0xFFB6C9E7)),
        ChatItem("Rizky", "Foto", "Kemarin", "R", 0, Color(0xFFCABCE8)),
        ChatItem("Tim kerja", "Kamu: Siap, terima kasih", "Kemarin", "T", 0, Color(0xFFB8D9C5)),
        ChatItem("Dina Putri", "Makasih banyak 🙏", "Senin", "D", 0, Color(0xFFE7D0A9)),
        ChatItem("Futsal Minggu", "Andi: Gas jam 8?", "Minggu", "F", 0, Color(0xFFB8D8DF)),
        ChatItem("Arman", "Panggilan suara", "Sabtu", "A", 0, Color(0xFFD8C2B7))
    )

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
                    Header(title = "Chats", leading = "Edit", trailingIcon = Icons.Default.Edit, onLeading = { notice = "Edit daftar chat" }, onTrailing = { notice = "Buat pesan baru" })
                    SearchField(search, { search = it })
                    Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("All", "Unread", "Favorites", "Groups").forEach { item ->
                            val selected = (item == "All" && search.isEmpty()) || search == item
                            FilterChip(selected = selected, onClick = { search = if (selected) "" else item }, label = { Text(item, fontSize = 13.sp) })
                        }
                    }
                    LazyColumn(Modifier.weight(1f), contentPadding = PaddingValues(bottom = 10.dp)) {
                        items(chats.filter { chat ->
                            search.isBlank() || search in listOf("Unread", "Favorites", "Groups") && (search != "Unread" || chat.unread > 0) ||
                                chat.name.contains(search, true) || chat.message.contains(search, true)
                        }) { chat ->
                            Row(
                                Modifier.fillMaxWidth().clickable { query = chat.name; page = "Chat Preview" }
                                    .padding(start = 16.dp, end = 18.dp, top = 9.dp, bottom = 9.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Avatar(chat.initial, chat.tint, 54)
                                Spacer(Modifier.width(12.dp))
                                Column(Modifier.weight(1f)) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(chat.name, fontSize = 16.sp, fontWeight = FontWeight.SemiBold, color = Ink, modifier = Modifier.weight(1f), maxLines = 1)
                                        Text(chat.time, fontSize = 11.sp, color = Secondary)
                                    }
                                    Spacer(Modifier.height(4.dp))
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(chat.message, fontSize = 13.sp, color = Secondary, modifier = Modifier.weight(1f), maxLines = 1, overflow = TextOverflow.Ellipsis)
                                        if (chat.unread > 0) Box(Modifier.size(19.dp).clip(CircleShape).background(Accent), contentAlignment = Alignment.Center) {
                                            Text(chat.unread.toString(), color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                        }
                                    }
                                }
                            }
                            HorizontalDivider(color = Line, thickness = 0.6.dp, modifier = Modifier.padding(start = 82.dp))
                        }
                    }
                    Text("Pratinjau antarmuka • pesan di layar adalah contoh", color = Secondary, fontSize = 10.sp, modifier = Modifier.align(Alignment.CenterHorizontally).padding(bottom = 5.dp))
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
    Row(Modifier.fillMaxWidth().padding(start = 18.dp, end = 20.dp, top = 12.dp, bottom = 12.dp), verticalAlignment = Alignment.CenterVertically) {
        if (leading != null) Text(leading, color = Accent, fontSize = 16.sp, modifier = Modifier.clickable { onLeading() })
        Spacer(Modifier.weight(1f))
        Text(title, color = Ink, fontSize = 22.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.weight(1f))
        if (trailingIcon != null) Icon(trailingIcon, null, tint = Accent, modifier = Modifier.size(22.dp).clickable { onTrailing() })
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
    Column(Modifier.fillMaxSize()) {
        Text("Updates", color = Ink, fontSize = 27.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 20.dp, vertical = 18.dp))
        Text("Status", color = Ink, fontSize = 19.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 20.dp))
        Row(Modifier.fillMaxWidth().clickable { }.padding(18.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(58.dp).clip(CircleShape).background(Color(0xFFE2E5E8)), contentAlignment = Alignment.Center) { Icon(Icons.Default.Add, null, tint = Accent, modifier = Modifier.size(28.dp)) }
            Spacer(Modifier.width(13.dp))
            Column { Text("My status", color = Ink, fontWeight = FontWeight.SemiBold); Text("Tap to add status", color = Secondary, fontSize = 13.sp) }
        }
        HorizontalDivider(color = Line)
        Text("Channels", color = Ink, fontSize = 19.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(20.dp))
        Text("Follow channels to get updates from people and organizations you care about.", color = Secondary, fontSize = 14.sp, modifier = Modifier.padding(horizontal = 20.dp))
    }
}

@Composable
private fun CallsPage(onNotice: (String) -> Unit) {
    Column(Modifier.fillMaxSize()) {
        Text("Calls", color = Ink, fontSize = 27.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(20.dp))
        Row(Modifier.fillMaxWidth().clickable { onNotice("Fitur panggilan sungguhan harus digunakan melalui WhatsApp resmi.") }.padding(20.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(52.dp).clip(CircleShape).background(Color(0xFFE3F4EA)), contentAlignment = Alignment.Center) { Icon(Icons.Default.Link, null, tint = Accent) }
            Spacer(Modifier.width(14.dp))
            Column(Modifier.weight(1f)) { Text("Start a new call", color = Ink, fontWeight = FontWeight.SemiBold); Text("Voice or video call", color = Secondary, fontSize = 13.sp) }
            Icon(Icons.Default.Call, null, tint = Accent)
        }
    }
}

@Composable
private fun SettingsPage(onOpen: (String) -> Unit, onNotice: (String) -> Unit) {
    Column(Modifier.fillMaxSize()) {
        Text("Settings", color = Ink, fontSize = 27.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 20.dp, vertical = 18.dp))
        Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 7.dp).clip(RoundedCornerShape(18.dp)).background(Color.White).clickable { onNotice("Profil contoh. Untuk mengubah profil akun, gunakan WhatsApp resmi.") }.padding(15.dp), verticalAlignment = Alignment.CenterVertically) {
            Avatar("U", Color(0xFFD3E5D8), 54)
            Spacer(Modifier.width(13.dp))
            Column(Modifier.weight(1f)) { Text("Your profile", color = Ink, fontSize = 17.sp, fontWeight = FontWeight.SemiBold); Text("Hey there! I am using WhatsApp.", color = Secondary, fontSize = 12.sp) }
            Icon(Icons.Default.QrCode, null, tint = Secondary)
        }
        Spacer(Modifier.height(10.dp))
        val rows = listOf(
            Triple(Icons.Default.Devices, "Linked Devices", "Link a device"),
            Triple(Icons.Default.Key, "Account", "Security notifications, change number"),
            Triple(Icons.Default.Lock, "Privacy", "Block contacts, disappearing messages"),
            Triple(Icons.Default.ChatBubbleOutline, "Chat Settings", "Theme, wallpaper, chat history"),
            Triple(Icons.Default.Notifications, "Notifications", "Message, group and call tones"),
            Triple(Icons.Default.Storage, "Storage and Data", "Network usage, auto-download"),
            Triple(Icons.Default.HelpOutline, "Help", "Help center, contact us")
        )
        rows.forEach { (icon, title, subtitle) ->
            Row(Modifier.fillMaxWidth().clickable { onOpen(title) }.padding(horizontal = 22.dp, vertical = 13.dp), verticalAlignment = Alignment.CenterVertically) {
                Icon(icon, null, tint = Accent, modifier = Modifier.size(23.dp))
                Spacer(Modifier.width(16.dp))
                Column(Modifier.weight(1f)) { Text(title, color = Ink, fontSize = 15.sp); Text(subtitle, color = Secondary, fontSize = 11.sp) }
                Icon(Icons.Default.ChevronRight, null, tint = Secondary, modifier = Modifier.size(19.dp))
            }
            HorizontalDivider(color = Line, modifier = Modifier.padding(start = 60.dp))
        }
    }
}

@Composable
private fun LinkedDevicesPage(onBack: () -> Unit, onNotice: (String) -> Unit) {
    var code by remember { mutableStateOf("") }
    Column(Modifier.fillMaxSize().background(Canvas).padding(horizontal = 18.dp, vertical = 10.dp)) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            TextButton(onClick = onBack, contentPadding = PaddingValues(0.dp)) { Icon(Icons.Default.ChevronLeft, null); Text("Settings") }
            Spacer(Modifier.weight(1f))
            Text("Linked Devices", color = Ink, fontSize = 18.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.width(58.dp))
        }
        Spacer(Modifier.height(22.dp))
        Text("Link a device", color = Ink, fontSize = 27.sp, fontWeight = FontWeight.Bold)
        Text("Connect another device to your account", color = Secondary, fontSize = 14.sp, modifier = Modifier.padding(top = 6.dp, bottom = 20.dp))
        Card(Modifier.fillMaxWidth(), shape = RoundedCornerShape(22.dp), colors = CardDefaults.cardColors(containerColor = Color.White)) {
            Column(Modifier.fillMaxWidth().padding(18.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Box(Modifier.size(190.dp).clip(RoundedCornerShape(18.dp)).background(Color(0xFFF1F2F6)), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(Icons.Default.QrCodeScanner, null, tint = Accent, modifier = Modifier.size(62.dp))
                        Spacer(Modifier.height(9.dp))
                        Text("Scan QR code", color = Ink, fontWeight = FontWeight.SemiBold)
                        Text("Camera scanner preview", color = Secondary, fontSize = 11.sp)
                    }
                }
                Spacer(Modifier.height(14.dp))
                Button(onClick = { onNotice("Pemindai kamera belum diaktifkan. Halaman ini adalah rancangan antarmuka; tautkan perangkat melalui fitur resmi WhatsApp.") }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp)) {
                    Icon(Icons.Default.QrCodeScanner, null); Spacer(Modifier.width(8.dp)); Text("Scan QR code")
                }
            }
        }
        Row(Modifier.fillMaxWidth().padding(vertical = 18.dp), verticalAlignment = Alignment.CenterVertically) {
            HorizontalDivider(Modifier.weight(1f), color = Line); Text("  OR  ", color = Secondary, fontSize = 11.sp); HorizontalDivider(Modifier.weight(1f), color = Line)
        }
        Card(Modifier.fillMaxWidth(), shape = RoundedCornerShape(22.dp), colors = CardDefaults.cardColors(containerColor = Color.White)) {
            Column(Modifier.padding(18.dp)) {
                Text("Link with phone number", color = Ink, fontSize = 17.sp, fontWeight = FontWeight.SemiBold)
                Text("Enter the linking code provided by the official WhatsApp flow.", color = Secondary, fontSize = 12.sp, modifier = Modifier.padding(top = 6.dp, bottom = 12.dp))
                OutlinedTextField(value = code, onValueChange = { code = it.filter { c -> c.isLetterOrDigit() || c == '-' }.take(12) }, modifier = Modifier.fillMaxWidth(), singleLine = true, label = { Text("Linking code") }, placeholder = { Text("Enter code") })
                Spacer(Modifier.height(12.dp))
                Button(onClick = { onNotice("Kolom kode ini masih berupa pratinjau. Kode tidak dikirim atau diverifikasi. Untuk keamanan akun, selesaikan penautan di aplikasi WhatsApp resmi.") }, enabled = code.isNotBlank(), modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp)) { Text("Continue") }
            }
        }
        Spacer(Modifier.height(14.dp))
        Text("Demo interface only. This app does not read QR codes, verify linking codes, or connect WhatsApp accounts.", color = Secondary, fontSize = 11.sp)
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
