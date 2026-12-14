package com.nadim.social

import android.media.RingtoneManager
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch

// لوحة الألوان التركوازية الفيروزية الهادئة لتطبيق نديم
val NadimPrimary = Color(0xFF14919B)
val NadimPrimaryContainer = Color(0xFFCCFBF1)
val NadimOnPrimaryContainer = Color(0xFF064E54)
val NadimSecondary = Color(0xFF2DD4BF)
val NadimBackground = Color(0xFFF7FCFC)
val NadimSurface = Color(0xFFFFFFFF)
val NadimCardTint = Color(0xFFF0FDFA)
val NadimTextPrimary = Color(0xFF0F292A)
val NadimTextSecondary = Color(0xFF4B6B6D)
val NadimBorder = Color(0xFFD6ECEC)

private val NadimLightColorScheme = lightColorScheme(
    primary = NadimPrimary,
    onPrimary = Color.White,
    primaryContainer = NadimPrimaryContainer,
    onPrimaryContainer = NadimOnPrimaryContainer,
    secondary = NadimSecondary,
    onSecondary = NadimTextPrimary,
    background = NadimBackground,
    onBackground = NadimTextPrimary,
    surface = NadimSurface,
    onSurface = NadimTextPrimary,
    surfaceVariant = NadimCardTint,
    onSurfaceVariant = NadimTextSecondary,
    outline = NadimBorder
)

data class NadimPost(
    val id: Long,
    val author: String,
    val timeAgo: String,
    val privacy: String,
    val content: String,
    val likes: Int,
    val comments: Int,
    val isLiked: Boolean = false
)

enum class NadimTab(
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
) {
    HOME("الرئيسية", Icons.Filled.Home, Icons.Outlined.Home),
    FRIENDS("الأصدقاء", Icons.Filled.People, Icons.Outlined.PeopleOutline),
    NOTIFICATIONS("الإشعارات", Icons.Filled.Notifications, Icons.Outlined.NotificationsNone),
    GROUPS("المجموعات", Icons.Filled.Groups, Icons.Outlined.Groups),
    PROFILE("الملف الشخصي", Icons.Filled.Person, Icons.Outlined.PersonOutline)
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                MaterialTheme(colorScheme = NadimLightColorScheme) {
                    NadimRootFlow()
                }
            }
        }
    }
}

@Composable
fun NadimRootFlow() {
    var isLoggedIn by rememberSaveable { mutableStateOf(false) }

    if (!isLoggedIn) {
        NadimLoginScreen(
            onLoginSuccess = { isLoggedIn = true }
        )
    } else {
        NadimAppShell(
            onLogout = { isLoggedIn = false }
        )
    }
}

@Composable
private fun NadimLoginScreen(onLoginSuccess: () -> Unit) {
    var contactInput by rememberSaveable { mutableStateOf("") }
    var passwordInput by rememberSaveable { mutableStateOf("") }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = NadimBackground
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 24.dp, vertical = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier
                    .size(112.dp)
                    .clip(CircleShape)
                    .background(NadimPrimaryContainer),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = painterResource(id = R.drawable.ic_nadim_logo),
                    contentDescription = "شعار نديم",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(104.dp)
                        .clip(CircleShape)
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            Text(
                text = "نديم",
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                color = NadimTextPrimary
            )
            Text(
                text = "مرحباً بك في مجتمعك الهادئ",
                fontSize = 14.sp,
                color = NadimTextSecondary
            )

            Spacer(modifier = Modifier.height(24.dp))

            OutlinedTextField(
                value = contactInput,
                onValueChange = { contactInput = it },
                label = { Text("البريد الإلكتروني أو رقم الهاتف") },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth(),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = NadimSurface,
                    unfocusedContainerColor = NadimSurface,
                    focusedBorderColor = NadimPrimary,
                    unfocusedBorderColor = NadimBorder
                )
            )

            Spacer(modifier = Modifier.height(12.dp))

            OutlinedTextField(
                value = passwordInput,
                onValueChange = { passwordInput = it },
                label = { Text("كلمة المرور") },
                singleLine = true,
                visualTransformation = PasswordVisualTransformation(),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth(),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = NadimSurface,
                    unfocusedContainerColor = NadimSurface,
                    focusedBorderColor = NadimPrimary,
                    unfocusedBorderColor = NadimBorder
                )
            )

            Spacer(modifier = Modifier.height(20.dp))

            Button(
                onClick = onLoginSuccess,
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = NadimPrimary,
                    contentColor = Color.White
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
            ) {
                Text("تسجيل الدخول", fontWeight = FontWeight.Bold, fontSize = 16.sp)
            }

            Spacer(modifier = Modifier.height(10.dp))

            OutlinedButton(
                onClick = onLoginSuccess,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(46.dp)
            ) {
                Text("دخول مباشر للتجربة", color = NadimPrimary, fontWeight = FontWeight.SemiBold)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NadimAppShell(onLogout: () -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var selectedTab by rememberSaveable { mutableStateOf(NadimTab.HOME) }
    val snackbarHostState = remember { SnackbarHostState() }

    val posts = remember {
        mutableStateListOf(
            NadimPost(
                id = 1L,
                author = "نديم",
                timeAgo = "الآن",
                privacy = "عام",
                content = "مرحباً بكم في تطبيق نديم؛ مساحة تواصل هادئة بألوان تركوازية مريحة للعين.",
                likes = 12,
                comments = 2
            )
        )
    }

    fun playAlertSound(isMessage: Boolean = false) {
        try {
            val type = if (isMessage) {
                RingtoneManager.TYPE_NOTIFICATION
            } else {
                RingtoneManager.TYPE_NOTIFICATION
            }
            val uri = RingtoneManager.getDefaultUri(type)
            RingtoneManager.getRingtone(context, uri)?.play()
        } catch (_: Exception) {
        }
    }

    Scaffold(
        containerColor = NadimBackground,
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = NadimSurface,
                    titleContentColor = NadimTextPrimary
                ),
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Image(
                            painter = painterResource(id = R.drawable.ic_nadim_logo),
                            contentDescription = "نديم",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = "نديم",
                                fontWeight = FontWeight.Bold,
                                fontSize = 19.sp,
                                color = NadimTextPrimary
                            )
                            Text(
                                text = "Nadim",
                                fontSize = 11.sp,
                                color = NadimPrimary
                            )
                        }
                    }
                },
                actions = {
                    IconButton(onClick = {
                        playAlertSound(isMessage = true)
                        scope.launch { snackbarHostState.showSnackbar("صوت التنبيه جاهز ويعمل") }
                    }) {
                        Icon(
                            imageVector = Icons.Outlined.NotificationsActive,
                            contentDescription = "اختبار نغمة الإشعار",
                            tint = NadimPrimary
                        )
                    }
                    IconButton(onClick = {
                        scope.launch { snackbarHostState.showSnackbar("الخزنة الخاصة ستُفعّل في الخطوة القادمة") }
                    }) {
                        Icon(
                            imageVector = Icons.Outlined.Lock,
                            contentDescription = "البيانات الخاصة",
                            tint = NadimPrimary
                        )
                    }
                }
            )
        },
        bottomBar = {
            NavigationBar(
                containerColor = NadimSurface,
                tonalElevation = 2.dp
            ) {
                NadimTab.entries.forEach { tab ->
                    val isSelected = selectedTab == tab
                    NavigationBarItem(
                        selected = isSelected,
                        onClick = { selectedTab = tab },
                        icon = {
                            if (tab == NadimTab.NOTIFICATIONS) {
                                BadgedBox(badge = { Badge { Text("3") } }) {
                                    Icon(
                                        imageVector = if (isSelected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = tab.label
                                    )
                                }
                            } else {
                                Icon(
                                    imageVector = if (isSelected) tab.selectedIcon else tab.unselectedIcon,
                                    contentDescription = tab.label
                                )
                            }
                        },
                        label = {
                            Text(
                                text = tab.label,
                                fontSize = 11.sp,
                                maxLines = 1
                            )
                        },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = NadimPrimary,
                            selectedTextColor = NadimPrimary,
                            indicatorColor = NadimPrimaryContainer,
                            unselectedIconColor = NadimTextSecondary,
                            unselectedTextColor = NadimTextSecondary
                        )
                    )
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when (selectedTab) {
                NadimTab.HOME -> HomeFeedScreen(
                    posts = posts,
                    onPublishPost = { text, privacy ->
                        val cleaned = text.trim()
                        if (cleaned.isNotEmpty()) {
                            posts.add(
                                0,
                                NadimPost(
                                    id = System.currentTimeMillis(),
                                    author = "أنت (نديم)",
                                    timeAgo = "الآن",
                                    privacy = privacy,
                                    content = cleaned,
                                    likes = 0,
                                    comments = 0
                                )
                            )
                            scope.launch { snackbarHostState.showSnackbar("تم نشر منشورك بنجاح") }
                        }
                    },
                    onToggleLike = { postId ->
                        val index = posts.indexOfFirst { it.id == postId }
                        if (index != -1) {
                            val current = posts[index]
                            val nextLiked = !current.isLiked
                            posts[index] = current.copy(
                                isLiked = nextLiked,
                                likes = if (nextLiked) current.likes + 1 else (current.likes - 1).coerceAtLeast(0)
                            )
                        }
                    }
                )

                NadimTab.FRIENDS -> SimpleTabPlaceholder("الأصدقاء", "قائمة الأصدقاء وطلبات الصداقة والاقتراحات")
                NadimTab.NOTIFICATIONS -> NotificationsScreen(onTestSound = { playAlertSound(true) })
                NadimTab.GROUPS -> SimpleTabPlaceholder("المجموعات", "إنشاء المجموعات والانضمام إليها والنشر بداخلها")
                NadimTab.PROFILE -> ProfilePlaceholder(onLogout = onLogout)
            }
        }
    }
}

@Composable
private fun HomeFeedScreen(
    posts: List<NadimPost>,
    onPublishPost: (String, String) -> Unit,
    onToggleLike: (Long) -> Unit
) {
    var draftText by rememberSaveable { mutableStateOf("") }
    var privacy by rememberSaveable { mutableStateOf("عام") }
    var expandedPrivacy by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = NadimCardTint),
                border = androidx.compose.foundation.BorderStroke(1.dp, NadimBorder)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedTextField(
                        value = draftText,
                        onValueChange = { draftText = it },
                        modifier = Modifier.fillMaxWidth(),
                        placeholder = { Text("بمَ تفكر يا نديم؟...", color = NadimTextSecondary) },
                        minLines = 2,
                        maxLines = 5,
                        shape = RoundedCornerShape(14.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = NadimSurface,
                            unfocusedContainerColor = NadimSurface,
                            focusedBorderColor = NadimPrimary,
                            unfocusedBorderColor = NadimBorder
                        )
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box {
                            OutlinedButton(
                                onClick = { expandedPrivacy = true },
                                shape = RoundedCornerShape(20.dp),
                                colors = ButtonDefaults.outlinedButtonColors(
                                    containerColor = NadimSurface,
                                    contentColor = NadimTextPrimary
                                )
                            ) {
                                Text(text = "$privacy ▾", fontSize = 13.sp)
                            }
                            DropdownMenu(
                                expanded = expandedPrivacy,
                                onDismissRequest = { expandedPrivacy = false }
                            ) {
                                listOf("عام", "الأصدقاء", "خاص بي فقط").forEach { option ->
                                    DropdownMenuItem(
                                        text = { Text(option) },
                                        onClick = {
                                            privacy = option
                                            expandedPrivacy = false
                                        }
                                    )
                                }
                            }
                        }

                        Button(
                            onClick = {
                                if (draftText.isNotBlank()) {
                                    onPublishPost(draftText, privacy)
                                    draftText = ""
                                }
                            },
                            shape = RoundedCornerShape(20.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = NadimPrimary,
                                contentColor = Color.White
                            )
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Send,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("نشر", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        items(posts, key = { it.id }) { post ->
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = NadimSurface),
                border = androidx.compose.foundation.BorderStroke(1.dp, NadimBorder)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(NadimPrimaryContainer),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = post.author.take(1),
                                color = NadimPrimary,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = post.author,
                                fontWeight = FontWeight.Bold,
                                color = NadimTextPrimary,
                                fontSize = 15.sp
                            )
                            Text(
                                text = "${post.timeAgo} · ${post.privacy}",
                                color = NadimTextSecondary,
                                fontSize = 12.sp
                            )
                        }
                    }

                    Text(
                        text = post.content,
                        color = NadimTextPrimary,
                        fontSize = 14.sp,
                        lineHeight = 21.sp
                    )

                    HorizontalDivider(color = NadimBorder)

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        TextButton(onClick = { onToggleLike(post.id) }) {
                            Icon(
                                imageVector = if (post.isLiked) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                                contentDescription = "إعجاب",
                                tint = NadimPrimary,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "${post.likes}",
                                color = NadimTextPrimary
                            )
                        }

                        TextButton(onClick = { /* تعليقات */ }) {
                            Icon(
                                imageVector = Icons.Outlined.ChatBubbleOutline,
                                contentDescription = "تعليقات",
                                tint = NadimTextSecondary,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "${post.comments}",
                                color = NadimTextSecondary
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun NotificationsScreen(onTestSound: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Card(
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = NadimSurface),
            border = androidx.compose.foundation.BorderStroke(1.dp, NadimBorder)
        ) {
            Column(
                modifier = Modifier.padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "الإشعارات والنغمات",
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    color = NadimPrimary
                )
                Text(
                    text = "يمكنك اختبار نغمة التنبيهات والرسائل مباشرة من هنا.",
                    color = NadimTextSecondary,
                    fontSize = 14.sp
                )
                Button(
                    onClick = onTestSound,
                    colors = ButtonDefaults.buttonColors(containerColor = NadimPrimary)
                ) {
                    Text("تشغيل نغمة الإشعار")
                }
            }
        }
    }
}

@Composable
private fun ProfilePlaceholder(onLogout: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = NadimSurface),
            border = androidx.compose.foundation.BorderStroke(1.dp, NadimBorder)
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "الملف الشخصي والإعدادات",
                    fontWeight = FontWeight.Bold,
                    fontSize = 19.sp,
                    color = NadimPrimary
                )
                Text(
                    text = "البيانات الخاصة والنسخ الاحتياطي قيد الإضافة خطوة بخطوة.",
                    color = NadimTextSecondary,
                    fontSize = 14.sp
                )
                OutlinedButton(onClick = onLogout) {
                    Text("العودة لشاشة الدخول", color = NadimPrimary)
                }
            }
        }
    }
}

@Composable
private fun SimpleTabPlaceholder(title: String, subtitle: String) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = NadimSurface),
            border = androidx.compose.foundation.BorderStroke(1.dp, NadimBorder)
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = title,
                    fontWeight = FontWeight.Bold,
                    fontSize = 20.sp,
                    color = NadimPrimary
                )
                Text(
                    text = subtitle,
                    color = NadimTextSecondary,
                    fontSize = 14.sp
                )
            }
        }
    }
}
