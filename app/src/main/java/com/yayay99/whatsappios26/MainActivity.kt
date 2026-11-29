package com.yayay99.whatsappios26

import android.content.Intent
import android.net.Uri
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

private val Green = Color(0xFF20C875)
private val Ink = Color(0xFF111318)
private val Muted = Color(0xFF8A8D93)
private val Page = Color(0xFFF7F7F9)
private val Hairline = Color(0xFFE8E8EC)

private data class DemoChat(val name: String, val message: String, val time: String, val initials: String, val unread: Int = 0, val color: Color)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme(colorScheme = lightColorScheme(primary = Green, background = Page, surface = Color.White)) {
                WhatsAppHome {
                    val launch = packageManager.getLaunchIntentForPackage("com.whatsapp")
                    if (launch != null) startActivity(launch)
                    else startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://www.whatsapp.com/android")))
                }
            }
        }
    }
}

@Composable
private fun WhatsAppHome(openWhatsApp: () -> Unit) {
    var tab by remember { mutableStateOf("Chats") }
    var search by remember { mutableStateOf("") }
    var showInfo by remember { mutableStateOf(false) }
    val chats = listOf(
        DemoChat("Nadia", "Oke, nanti aku kabari ya", "09.41", "N", 2, Color(0xFFE9B5A9)),
        DemoChat("Keluarga ❤️", "Ibu: Jangan lupa makan", "09.18", "K", 1, Color(0xFFB5C7E8)),
        DemoChat("Rizky", "Foto", "Kemarin", "R", 0, Color(0xFFC7B5E8)),
        DemoChat("Tim kerja", "Kamu: Siap, terima kasih", "Kemarin", "T", 0, Color(0xFFB5D8C4)),
        DemoChat("Dina Putri", "Makasih banyak 🙏", "Senin", "D", 0, Color(0xFFE8D0A8)),
        DemoChat("Futsal Minggu", "Andi: Gas jam 8?", "Minggu", "F", 0, Color(0xFFB7D8DE)),
        DemoChat("Arman", "Panggilan suara", "Sabtu", "A", 0, Color(0xFFD7C0B4))
    )
    Scaffold(
        containerColor = Page,
        bottomBar = {
            NavigationBar(containerColor = Color(0xFFF9F9FB), tonalElevation = 0.dp, modifier = Modifier.height(76.dp)) {
                val items = listOf(Triple("Updates", Icons.Default.Autorenew, "Updates"), Triple("Calls", Icons.Default.Call, "Calls"), Triple("Communities", Icons.Default.Groups, "Communities"), Triple("Chats", Icons.Default.Chat, "Chats"), Triple("Settings", Icons.Default.Settings, "Settings"))
                items.forEach { (label, icon, value) ->
                    NavigationBarItem(
                        selected = tab == value,
                        onClick = { tab = value },
                        icon = { Icon(icon, null, modifier = Modifier.size(23.dp)) },
                        label = { Text(label, fontSize = 10.sp, maxLines = 1) },
                        colors = NavigationBarItemDefaults.colors(selectedIconColor = Green, selectedTextColor = Green, indicatorColor = Color(0xFFE6F7EE), unselectedIconColor = Color(0xFF777B82), unselectedTextColor = Color(0xFF777B82))
                    )
                }
            }
        }
    ) { padding ->
        Column(Modifier.fillMaxSize().padding(padding).background(Page)) {
            when (tab) {
                "Chats" -> {
                    Row(Modifier.fillMaxWidth().padding(start = 20.dp, end = 18.dp, top = 12.dp, bottom = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text("Edit", color = Green, fontSize = 16.sp)
                        Spacer(Modifier.weight(1f))
                        Text("Chats", color = Ink, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.weight(1f))
                        Icon(Icons.Default.EditSquare, null, tint = Green, modifier = Modifier.size(22.dp).clickable { showInfo = true })
                    }
                    Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp).clip(RoundedCornerShape(12.dp)).background(Color(0xFFE9E9ED)).padding(horizontal = 10.dp, vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Search, null, tint = Muted, modifier = Modifier.size(19.dp))
                        Spacer(Modifier.width(7.dp))
                        BasicTextField(value = search, onValueChange = { search = it }, singleLine = true, textStyle = androidx.compose.ui.text.TextStyle(fontSize = 15.sp, color = Ink), modifier = Modifier.weight(1f), decorationBox = { inner -> if (search.isEmpty()) Text("Search", color = Muted, fontSize = 15.sp); inner() })
                        if (search.isNotEmpty()) Icon(Icons.Default.Close, null, tint = Muted, modifier = Modifier.clickable { search = "" })
                    }
                    Row(Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 15.dp), horizontalArrangement = Arrangement.spacedBy(9.dp), verticalAlignment = Alignment.CenterVertically) {
                        FilterChip(selected = true, onClick = { search = "" }, label = { Text("All") }, colors = FilterChipDefaults.filterChipColors(selectedContainerColor = Color(0xFFE2F5EA), selectedLabelColor = Color(0xFF16864D)))
                        FilterChip(selected = false, onClick = { search = "Unread" }, label = { Text("Unread") })
                        FilterChip(selected = false, onClick = { search = "Favorites" }, label = { Text("Favorites") })
                        FilterChip(selected = false, onClick = { search = "Groups" }, label = { Text("Groups") })
                    }
                    LazyColumn(Modifier.weight(1f), contentPadding = PaddingValues(bottom = 12.dp)) {
                        items(chats.filter { it.name.contains(search, true) || it.message.contains(search, true) || search.isEmpty() }) { chat ->
                            Row(Modifier.fillMaxWidth().clickable { openWhatsApp() }.padding(start = 18.dp, end = 18.dp, top = 9.dp, bottom = 9.dp), verticalAlignment = Alignment.CenterVertically) {
                                Box(Modifier.size(54.dp).clip(CircleShape).background(chat.color), contentAlignment = Alignment.Center) {
                                    Text(chat.initials, color = Color.White, fontSize = 21.sp, fontWeight = FontWeight.SemiBold)
                                }
                                Spacer(Modifier.width(12.dp))
                                Column(Modifier.weight(1f)) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(chat.name, color = Ink, fontSize = 16.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f), maxLines = 1, overflow = TextOverflow.Ellipsis)
                                        Text(chat.time, color = Muted, fontSize = 11.sp)
                                    }
                                    Spacer(Modifier.height(4.dp))
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(chat.message, color = Muted, fontSize = 13.sp, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f))
                                        if (chat.unread > 0) {
                                            Box(Modifier.size(20.dp).clip(CircleShape).background(Green), contentAlignment = Alignment.Center) { Text(chat.unread.toString(), color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold) }
                                        }
                                    }
                                }
                            }
                            HorizontalDivider(color = Hairline, thickness = 0.6.dp, modifier = Modifier.padding(start = 84.dp))
                        }
                    }
                    Text("Contoh tampilan • buka WhatsApp resmi untuk chat sungguhan", color = Muted, fontSize = 10.sp, modifier = Modifier.align(Alignment.CenterHorizontally).padding(bottom = 5.dp))
                }
                "Updates" -> UpdatesScreen()
                "Calls" -> CallsScreen(openWhatsApp)
                "Communities" -> SimpleScreen("Communities", "Tetap terhubung dengan komunitas dan grup.", Icons.Default.Groups, openWhatsApp)
                else -> SettingsScreen(openWhatsApp, { showInfo = true })
            }
        }
    }
    if (showInfo) AlertDialog(onDismissRequest = { showInfo = false }, title = { Text("WhatsApp iOS 26 style") }, text = { Text("Ini adalah antarmuka pendamping bergaya iPhone. Chat, status, panggilan, dan akun tetap dijalankan dengan aman melalui aplikasi WhatsApp resmi. Contoh nama dan pesan di layar hanya data contoh.") }, confirmButton = { TextButton(onClick = { showInfo = false }) { Text("Mengerti") } })
}

@Composable
private fun UpdatesScreen() {
    Column(Modifier.fillMaxSize()) {
        Text("Updates", color = Ink, fontSize = 26.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 20.dp, vertical = 18.dp))
        Text("Status", color = Ink, fontSize = 19.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 20.dp))
        Row(Modifier.fillMaxWidth().padding(18.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(58.dp).clip(CircleShape).background(Color(0xFFE4E7EA)), contentAlignment = Alignment.Center) { Icon(Icons.Default.Add, null, tint = Green, modifier = Modifier.size(28.dp)) }
            Spacer(Modifier.width(13.dp))
            Column { Text("My status", color = Ink, fontWeight = FontWeight.SemiBold); Text("Tap to add status", color = Muted, fontSize = 13.sp) }
        }
        HorizontalDivider(color = Hairline)
        Text("Channels", color = Ink, fontSize = 19.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(20.dp))
        Text("Follow channels to get updates from people and organizations you care about.", color = Muted, fontSize = 14.sp, modifier = Modifier.padding(horizontal = 20.dp))
    }
}

@Composable
private fun CallsScreen(openWhatsApp: () -> Unit) {
    Column(Modifier.fillMaxSize()) {
        Text("Calls", color = Ink, fontSize = 26.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(20.dp))
        Row(Modifier.fillMaxWidth().clickable { openWhatsApp() }.padding(20.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(52.dp).background(Color(0xFFE3F4EA), CircleShape), contentAlignment = Alignment.Center) { Icon(Icons.Default.Link, null, tint = Green) }
            Spacer(Modifier.width(14.dp))
            Column(Modifier.weight(1f)) { Text("Make a call with WhatsApp", color = Ink, fontWeight = FontWeight.SemiBold); Text("Open the official app to call", color = Muted, fontSize = 13.sp) }
            Icon(Icons.Default.Call, null, tint = Green)
        }
    }
}

@Composable
private fun SettingsScreen(openWhatsApp: () -> Unit, showInfo: () -> Unit) {
    Column(Modifier.fillMaxSize()) {
        Text("Settings", color = Ink, fontSize = 26.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(20.dp))
        Row(Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 12.dp).clip(RoundedCornerShape(18.dp)).background(Color.White).clickable { openWhatsApp() }.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(54.dp).background(Color(0xFFD8E7DC), CircleShape), contentAlignment = Alignment.Center) { Icon(Icons.Default.Person, null, tint = Green, modifier = Modifier.size(30.dp)) }
            Spacer(Modifier.width(14.dp))
            Column(Modifier.weight(1f)) { Text("Your profile", color = Ink, fontSize = 17.sp, fontWeight = FontWeight.SemiBold); Text("Manage profile in WhatsApp", color = Muted, fontSize = 12.sp) }
            Icon(Icons.Default.ChevronRight, null, tint = Muted)
        }
        listOf(Triple(Icons.Default.Key, "Account", "Privacy, security, change number"), Triple(Icons.Default.Lock, "Privacy", "Blocked contacts, disappearing messages"), Triple(Icons.Default.ChatBubbleOutline, "Chats", "Theme, wallpaper, chat history"), Triple(Icons.Default.Notifications, "Notifications", "Message, group and call tones"), Triple(Icons.Default.Storage, "Storage and data", "Network usage, auto-download"), Triple(Icons.Default.HelpOutline, "Help", "Help center, contact us"))
            .forEach { (icon, title, subtitle) ->
                Row(Modifier.fillMaxWidth().clickable { if (title == "Help") showInfo() else openWhatsApp() }.padding(horizontal = 22.dp, vertical = 13.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(icon, null, tint = Green, modifier = Modifier.size(23.dp))
                    Spacer(Modifier.width(16.dp))
                    Column(Modifier.weight(1f)) { Text(title, color = Ink, fontSize = 15.sp); Text(subtitle, color = Muted, fontSize = 11.sp) }
                    Icon(Icons.Default.ChevronRight, null, tint = Muted, modifier = Modifier.size(19.dp))
                }
                HorizontalDivider(color = Hairline, modifier = Modifier.padding(start = 60.dp))
            }
    }
}

@Composable
private fun SimpleScreen(title: String, subtitle: String, icon: androidx.compose.ui.graphics.vector.ImageVector, openWhatsApp: () -> Unit) {
    Column(Modifier.fillMaxSize().padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
        Box(Modifier.size(76.dp).background(Color(0xFFE3F4EA), CircleShape), contentAlignment = Alignment.Center) { Icon(icon, null, tint = Green, modifier = Modifier.size(38.dp)) }
        Spacer(Modifier.height(18.dp))
        Text(title, color = Ink, fontSize = 24.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(8.dp))
        Text(subtitle, color = Muted, fontSize = 14.sp)
        Spacer(Modifier.height(18.dp))
        Button(onClick = openWhatsApp) { Text("Open WhatsApp") }
    }
}
