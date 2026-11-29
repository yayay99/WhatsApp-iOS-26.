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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.Link
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Timeline
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val Green = Color(0xFF20C875)
private val Ink = Color(0xFF101820)
private val Muted = Color(0xFF8B929B)
private val Page = Color(0xFFF4F6F8)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme(
                colorScheme = lightColorScheme(primary = Green, background = Page, surface = Color.White)
            ) {
                WhatsAppHome(
                    openWhatsApp = {
                        val launch = packageManager.getLaunchIntentForPackage("com.whatsapp")
                        if (launch != null) startActivity(launch)
                        else startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://www.whatsapp.com/android")))
                    }
                )
            }
        }
    }
}

@Composable
private fun WhatsAppHome(openWhatsApp: () -> Unit) {
    var tab by remember { mutableStateOf("Chats") }
    var showInfo by remember { mutableStateOf(false) }
    val names = listOf("WhatsApp resmi", "Panduan perangkat tertaut", "Privasi & keamanan")
    Scaffold(
        containerColor = Page,
        bottomBar = {
            NavigationBar(containerColor = Color.White) {
                listOf(
                    Triple("Chats", Icons.Default.Chat, "Chats"),
                    Triple("Status", Icons.Default.Timeline, "Status"),
                    Triple("Calls", Icons.Default.Call, "Calls"),
                    Triple("Settings", Icons.Default.Settings, "Settings")
                ).forEach { (label, icon, value) ->
                    NavigationBarItem(
                        selected = tab == value,
                        onClick = { tab = value },
                        icon = { Icon(icon, contentDescription = label) },
                        label = { Text(label, fontSize = 11.sp) }
                    )
                }
            }
        }
    ) { padding ->
        Column(Modifier.fillMaxSize().padding(padding)) {
            Row(
                Modifier.fillMaxWidth().padding(horizontal = 22.dp, vertical = 18.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("WhatsApp", color = Ink, fontSize = 28.sp, fontWeight = FontWeight.Bold)
                    Text("iOS 26 • Companion UI", color = Muted, fontSize = 12.sp)
                }
                Box(Modifier.size(42.dp).background(Green, CircleShape), contentAlignment = Alignment.Center) {
                    Text("W", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 22.sp)
                }
            }
            when (tab) {
                "Chats" -> {
                    Text("Selamat datang", Modifier.padding(horizontal = 22.dp), color = Ink, fontSize = 21.sp, fontWeight = FontWeight.SemiBold)
                    Text("Tampilan pendamping bergaya iPhone.", Modifier.padding(start = 22.dp, top = 4.dp, bottom = 18.dp), color = Muted, fontSize = 13.sp)
                    Card(
                        Modifier.fillMaxWidth().padding(horizontal = 18.dp),
                        shape = RoundedCornerShape(24.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White)
                    ) {
                        Column(Modifier.padding(18.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Link, contentDescription = null, tint = Green)
                                Spacer(Modifier.width(8.dp))
                                Text("Hubungkan dengan aman", color = Ink, fontWeight = FontWeight.Bold, fontSize = 17.sp)
                            }
                            Spacer(Modifier.height(8.dp))
                            Text("Penautan akun dilakukan langsung di aplikasi WhatsApp resmi. Aplikasi ini tidak meminta OTP atau kata sandi.", color = Muted, fontSize = 13.sp, lineHeight = 19.sp)
                            Spacer(Modifier.height(14.dp))
                            Button(onClick = openWhatsApp, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(14.dp)) {
                                Text("Buka WhatsApp resmi")
                            }
                            TextButton(onClick = { showInfo = true }, modifier = Modifier.align(Alignment.CenterHorizontally)) {
                                Text("Cara menautkan perangkat")
                            }
                        }
                    }
                    Spacer(Modifier.height(20.dp))
                    Text("FITUR", Modifier.padding(horizontal = 22.dp), color = Muted, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.2.sp)
                    LazyColumn(contentPadding = PaddingValues(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(names) { item ->
                            Card(colors = CardDefaults.cardColors(containerColor = Color.White), shape = RoundedCornerShape(18.dp)) {
                                Row(Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                                    Text(item, color = Ink, fontWeight = FontWeight.Medium)
                                    Spacer(Modifier.weight(1f))
                                    Text("›", color = Muted, fontSize = 24.sp)
                                }
                            }
                        }
                    }
                }
                "Status" -> EmptyTab("Status", "Status akan tetap dibuka melalui WhatsApp resmi.")
                "Calls" -> EmptyTab("Panggilan", "Panggilan WhatsApp dikelola oleh aplikasi resmi.")
                else -> EmptyTab("Pengaturan", "Antarmuka pendamping. Pengaturan akun dilakukan di WhatsApp resmi.")
            }
        }
    }
    if (showInfo) {
        AlertDialog(
            onDismissRequest = { showInfo = false },
            title = { Text("Tautkan perangkat") },
            text = {
                Text("1. Buka WhatsApp resmi di ponsel utama.\n2. Masuk ke menu Perangkat tertaut.\n3. Pilih Tautkan perangkat dan ikuti petunjuk resmi WhatsApp.\n\nJangan bagikan kode OTP atau PIN kepada siapa pun. Aplikasi ini belum melakukan pemindaian QR atau autentikasi WhatsApp sendiri.")
            },
            confirmButton = { TextButton(onClick = { showInfo = false }) { Text("Mengerti") } }
        )
    }
}

@Composable
private fun EmptyTab(title: String, message: String) {
    Column(Modifier.fillMaxSize().padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
        Text(title, fontSize = 22.sp, fontWeight = FontWeight.Bold, color = Ink)
        Spacer(Modifier.height(8.dp))
        Text(message, color = Muted, fontSize = 14.sp)
    }
}
