package com.app.socialturquoise

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import com.google.firebase.auth.FirebaseAuth

val TurquoisePrimary = Color(0xFF008B8B)
val TurquoiseLight = Color(0xFF14B8A6)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            val auth = FirebaseAuth.getInstance()
            var isLoggedIn by remember { mutableStateOf(auth.currentUser != null) }

            MaterialTheme(
                colorScheme = lightColorScheme(
                    primary = TurquoisePrimary,
                    secondary = TurquoiseLight
                )
            ) {
                if (!isLoggedIn) {
                    AuthScreen(onLoginSuccess = { isLoggedIn = true })
                } else {
                    MainAppScaffold(onLogout = {
                        auth.signOut()
                        isLoggedIn = false
                    })
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainAppScaffold(onLogout: () -> Unit) {
    var selectedTab by remember { mutableStateOf(0) }
    var showNotifications by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("تواصل فيروزي", color = Color.White) },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = TurquoisePrimary),
                actions = {
                    IconButton(onClick = { showNotifications = !showNotifications }) {
                        BadgedBox(badge = { Badge { Text("3") } }) {
                            Icon(Icons.Default.Notifications, contentDescription = "الإشعارات", tint = Color.White)
                        }
                    }
                }
            )
        },
        bottomBar = {
            NavigationBar(containerColor = Color.White) {
                NavigationBarItem(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    icon = { Icon(Icons.Default.Explore, contentDescription = "Pinterest") },
                    label = { Text("استكشاف") }
                )
                NavigationBarItem(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    icon = { Icon(Icons.Default.Chat, contentDescription = "المحادثات") },
                    label = { Text("المحادثات") }
                )
                NavigationBarItem(
                    selected = selectedTab == 2,
                    onClick = { selectedTab = 2 },
                    icon = { Icon(Icons.Default.Person, contentDescription = "حسابي") },
                    label = { Text("حسابي") }
                )
                NavigationBarItem(
                    selected = selectedTab == 3,
                    onClick = { selectedTab = 3 },
                    icon = { Icon(Icons.Default.Settings, contentDescription = "الإعدادات") },
                    label = { Text("الإعدادات") }
                )
            }
        }
    ) { padding ->
        Box(modifier = Modifier.padding(padding).fillMaxSize()) {
            when (selectedTab) {
                0 -> PinterestScreen()
                1 -> ChatScreen()
                2 -> ProfileScreen()
                3 -> SettingsScreen(onLogout = onLogout)
            }

            if (showNotifications) {
                AlertDialog(
                    onDismissRequest = { showNotifications = false },
                    title = { Text("الإشعارات") },
                    text = {
                        Column {
                            Text("• رسالة جديدة من أحمد")
                            Text("• تم حفظ منشورك في لوحة Pinterest")
                            Text("• مكالمة فائتة")
                        }
                    },
                    confirmButton = {
                        TextButton(onClick = { showNotifications = false }) { Text("إغلاق") }
                    }
                )
            }
        }
    }
}
