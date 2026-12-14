package com.nadim.social

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.content.Intent
import android.media.Ringtone
import android.media.RingtoneManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.view.WindowManager
import android.app.Activity
import android.util.Base64
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.result.PickVisualMediaRequest
import androidx.fragment.app.FragmentActivity
import androidx.biometric.BiometricManager
import androidx.biometric.BiometricPrompt
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Photo
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Send
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.NotificationsActive
import androidx.compose.material.icons.outlined.People
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.lightColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.Switch
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import coil.compose.AsyncImage
import kotlinx.coroutines.launch
import java.io.IOException
import java.security.GeneralSecurityException
import java.security.MessageDigest
import java.security.SecureRandom
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec
import androidx.core.content.ContextCompat
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.coroutines.flow.flowOf

private val Teal = Color(0xFF14919B)
private val TealSecondary = Color(0xFF2DD4BF)
private val TealContainer = Color(0xFFCCFBF1)
private val Page = Color(0xFFF7FCFC)
private val CardTint = Color(0xFFF0FDFA)
private val Border = Color(0xFFD6ECEC)
private val Ink = Color(0xFF0F292A)
private val Muted = Color(0xFF4B6B6D)
private const val CHANNEL_ID = "nadim_activity"
private const val PREFS = "nadim_settings"

private val LightColors = lightColorScheme(
    primary = Teal, onPrimary = Color.White, secondary = TealSecondary, onSecondary = Ink,
    primaryContainer = TealContainer, onPrimaryContainer = Ink, background = Page, onBackground = Ink,
    surface = Color.White, onSurface = Ink, surfaceVariant = CardTint, onSurfaceVariant = Muted, outline = Border
)
private val DarkColors = darkColorScheme(
    primary = Color(0xFF67D5D5), onPrimary = Color(0xFF003638), secondary = Color(0xFF5BE4D0),
    background = Color(0xFF0D1D1E), surface = Color(0xFF162728), onSurface = Color(0xFFE4F2F1),
    onBackground = Color(0xFFE4F2F1), surfaceVariant = Color(0xFF203738), outline = Color(0xFF385354)
)

private enum class Tab(val title: String) {
    HOME("الرئيسية"), FRIENDS("الأصدقاء"), NOTIFICATIONS("الإشعارات"),
    GROUPS("المجموعات"), PROFILE("الملف الشخصي")
}

class MainActivity : FragmentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        createNotificationChannel()
        setContent {
            androidx.compose.runtime.CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                NadimApp()
            }
        }
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID, getString(R.string.notification_channel_name), NotificationManager.IMPORTANCE_DEFAULT
            ).apply { description = getString(R.string.notification_channel_description) }
            getSystemService(NotificationManager::class.java).createNotificationChannel(channel)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun NadimApp(vm: NadimViewModel = viewModel()) {
    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences(PREFS, Context.MODE_PRIVATE) }
    var themeMode by remember { mutableStateOf(prefs.getString("theme", "System") ?: "System") }
    var textScale by remember { mutableStateOf(prefs.getFloat("text_scale", 1f)) }
    var loggedIn by rememberSaveable { mutableStateOf(prefs.getBoolean("logged_in", false)) }
    var currentTab by rememberSaveable { mutableStateOf(Tab.HOME) }
    var chatPeer by rememberSaveable { mutableStateOf<String?>(null) }
    var vaultOpen by rememberSaveable { mutableStateOf(false) }
    var selectedImage by rememberSaveable { mutableStateOf(prefs.getString("draft_image", null)) }
    var pendingExportPassword by remember { mutableStateOf<String?>(null) }
    var pendingImportContent by remember { mutableStateOf<String?>(null) }
    var showExportPasswordDialog by rememberSaveable { mutableStateOf(false) }
    var showImportPasswordDialog by rememberSaveable { mutableStateOf(false) }
    var showLegacyBackupDialog by rememberSaveable { mutableStateOf(false) }
    val activity = context as? Activity
    val lifecycleOwner = LocalLifecycleOwner.current

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_STOP) vaultOpen = false
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    DisposableEffect(activity, vaultOpen) {
        val window = activity?.window
        val wasSecure = window?.let {
            it.attributes.flags and WindowManager.LayoutParams.FLAG_SECURE != 0
        } ?: false
        if (vaultOpen) window?.addFlags(WindowManager.LayoutParams.FLAG_SECURE)
        onDispose {
            if (!wasSecure) window?.clearFlags(WindowManager.LayoutParams.FLAG_SECURE)
        }
    }

    val notices by vm.notifications.collectAsState(initial = emptyList())
    val snackbar = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val requestNotifications = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        if (!granted) scope.launch { snackbar.showSnackbar("لم يتم منح إذن الإشعارات.") }
    }
    val imagePicker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        selectedImage = uri?.toString()
        prefs.edit().putString("draft_image", selectedImage).apply()
    }
    val backupExport = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        val password = pendingExportPassword
        pendingExportPassword = null
        if (uri != null && password != null) scope.launch {
            try {
                context.contentResolver.openOutputStream(uri)?.bufferedWriter()?.use {
                    it.write(vm.exportEncryptedBackup(password))
                }
                    ?: throw IOException("تعذر فتح ملف النسخة الاحتياطية للكتابة.")
                snackbar.showSnackbar("تم تصدير النسخة الاحتياطية.")
            } catch (e: Exception) {
                snackbar.showSnackbar("فشل التصدير: ${e.localizedMessage ?: "خطأ غير معروف"}")
            }
        } else if (uri != null) {
            scope.launch { snackbar.showSnackbar("انتهت جلسة التصدير؛ أعد المحاولة.") }
        }
    }
    val backupImport = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) scope.launch {
            try {
                val content = context.contentResolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() }
                    ?: throw IOException("تعذر فتح ملف النسخة الاحتياطية.")
                val metadata = org.json.JSONObject(content)
                pendingImportContent = content
                when {
                    metadata.optString("format") == "nadim-encrypted-backup" -> showImportPasswordDialog = true
                    metadata.optInt("formatVersion") == 1 -> showLegacyBackupDialog = true
                    else -> throw IllegalArgumentException("صيغة النسخة الاحتياطية غير مدعومة.")
                }
            } catch (e: Exception) {
                pendingImportContent = null
                snackbar.showSnackbar("فشل فتح النسخة: ${e.localizedMessage ?: "ملف غير صالح"}")
            }
        }
    }
    val light = themeMode == "Light" || (themeMode == "System" &&
        (context.resources.configuration.uiMode and android.content.res.Configuration.UI_MODE_NIGHT_MASK) !=
        android.content.res.Configuration.UI_MODE_NIGHT_YES)

    val baseDensity = LocalDensity.current
    MaterialTheme(colorScheme = if (light) LightColors else DarkColors) {
        androidx.compose.runtime.CompositionLocalProvider(
            LocalDensity provides Density(baseDensity.density, baseDensity.fontScale * textScale)
        ) {
        Scaffold(
            containerColor = MaterialTheme.colorScheme.background,
            snackbarHost = { SnackbarHost(snackbar) },
            topBar = {
                if (loggedIn && chatPeer == null && !vaultOpen) {
                    TopAppBar(
                        title = { BrandHeader() },
                        colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface),
                        actions = {
                            IconButton(onClick = { chatPeer = "الرسائل" }) {
                                Icon(Icons.Filled.Chat, "الرسائل", tint = Teal)
                            }
                            IconButton(onClick = { playRingtone(context, prefs) }) {
                                Icon(Icons.Outlined.NotificationsActive, "اختبار صوت الإشعار", tint = Teal)
                            }
                            IconButton(onClick = { vaultOpen = true }) {
                                Icon(Icons.Filled.Lock, "الخزنة الخاصة", tint = Teal)
                            }
                        }
                    )
                }
            },
            bottomBar = {
                if (loggedIn && chatPeer == null && !vaultOpen) {
                    NavigationBar(containerColor = MaterialTheme.colorScheme.surface) {
                        Tab.entries.forEach { tab ->
                            val icon = when (tab) {
                                Tab.HOME -> Icons.Filled.Home
                                Tab.FRIENDS -> Icons.Outlined.People
                                Tab.NOTIFICATIONS -> Icons.Filled.Notifications
                                Tab.GROUPS -> Icons.Filled.Groups
                                Tab.PROFILE -> Icons.Filled.Person
                            }
                            NavigationBarItem(
                                selected = currentTab == tab,
                                onClick = { currentTab = tab },
                                icon = {
                                    if (tab == Tab.NOTIFICATIONS && notices.any { !it.read }) {
                                        BadgedBox(badge = { Badge { Text(notices.count { !it.read }.toString()) } }) {
                                            Icon(icon, tab.title)
                                        }
                                    } else Icon(icon, tab.title)
                                },
                                label = { Text(tab.title, fontSize = 10.sp, maxLines = 1) }
                            )
                        }
                    }
                }
            }
        ) { padding ->
            Box(Modifier.fillMaxSize().padding(padding)) {
                when {
                    !loggedIn -> LoginScreen(onContinue = {
                        prefs.edit().putBoolean("logged_in", true).apply()
                        loggedIn = true
                    })
                    vaultOpen -> VaultScreen(
                        vm = vm, prefs = prefs,
                        onClose = { vaultOpen = false },
                        onMessage = { scope.launch { snackbar.showSnackbar(it) } }
                    )
                    chatPeer != null -> ChatScreen(
                        peer = chatPeer!!, vm = vm, prefs = prefs,
                        onBack = { chatPeer = null },
                        onMessage = { scope.launch { snackbar.showSnackbar(it) } }
                    )
                    else -> when (currentTab) {
                        Tab.HOME -> FeedScreen(
                            vm, prefs, selectedImage,
                            onImageSelected = {
                                selectedImage = it
                                prefs.edit().putString("draft_image", it).apply()
                            },
                            onMessage = { scope.launch { snackbar.showSnackbar(it) } },
                            onPhoto = {
                                imagePicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                            }
                        )
                        Tab.FRIENDS -> FriendsScreen(vm, onChat = { chatPeer = it })
                        Tab.NOTIFICATIONS -> NotificationScreen(vm, notices, onTest = { playRingtone(context, prefs) },
                            onAskPermission = {
                                if (Build.VERSION.SDK_INT >= 33) requestNotifications.launch(Manifest.permission.POST_NOTIFICATIONS)
                            })
                        Tab.GROUPS -> GroupsScreen(vm)
                        Tab.PROFILE -> ProfileScreen(
                            vm, prefs, themeMode,
                            onTheme = { themeMode = it; prefs.edit().putString("theme", it).apply() },
                            onTextScale = { textScale = it; prefs.edit().putFloat("text_scale", it).apply() },
                            onExport = { showExportPasswordDialog = true },
                            onImport = { backupImport.launch(arrayOf("application/json", "text/*")) },
                            onLogout = {
                                prefs.edit().putBoolean("logged_in", false).apply()
                                loggedIn = false
                            },
                            onMessage = { scope.launch { snackbar.showSnackbar(it) } }
                        )
                    }
                    }
                }
            }
        }
        if (showExportPasswordDialog) {
            BackupPasswordDialog(
                title = "حماية النسخة الاحتياطية",
                confirmPassword = true,
                onDismiss = { showExportPasswordDialog = false },
                onSubmit = { password ->
                    pendingExportPassword = password
                    showExportPasswordDialog = false
                    backupExport.launch("nadim-backup.json")
                }
            )
        }
        if (showImportPasswordDialog) {
            BackupPasswordDialog(
                title = "فتح النسخة الاحتياطية",
                confirmPassword = false,
                onDismiss = {
                    showImportPasswordDialog = false
                    pendingImportContent = null
                },
                onSubmit = { password ->
                    val content = pendingImportContent
                    pendingImportContent = null
                    showImportPasswordDialog = false
                    if (content != null) scope.launch {
                        try {
                            vm.restoreEncryptedBackup(content, password)
                            snackbar.showSnackbar("تم استيراد النسخة الاحتياطية.")
                        } catch (e: Exception) {
                            snackbar.showSnackbar("فشل الاستيراد: ${e.localizedMessage ?: "ملف غير صالح"}")
                        }
                    }
                }
            )
        }
        if (showLegacyBackupDialog) {
            AlertDialog(
                onDismissRequest = {
                    showLegacyBackupDialog = false
                    pendingImportContent = null
                },
                title = { Text("نسخة قديمة غير مشفرة") },
                text = { Text("هذا الملف غير مشفر. استيراده سيحوّل ملاحظات الخزنة إلى تشفير محلي، لكن احذف الملف القديم أو خزّنه في مكان آمن.") },
                confirmButton = {
                    TextButton(onClick = {
                        val content = pendingImportContent
                        pendingImportContent = null
                        showLegacyBackupDialog = false
                        if (content != null) scope.launch {
                            try {
                                vm.restoreLegacyBackup(content)
                                snackbar.showSnackbar("تم استيراد النسخة القديمة. أنشئ نسخة جديدة محمية بكلمة مرور.")
                            } catch (e: Exception) {
                                snackbar.showSnackbar("فشل الاستيراد: ${e.localizedMessage ?: "ملف غير صالح"}")
                            }
                        }
                    }) { Text("استيراد رغم ذلك") }
                },
                dismissButton = {
                    TextButton(onClick = {
                        showLegacyBackupDialog = false
                        pendingImportContent = null
                    }) { Text("إلغاء") }
                }
            )
        }
    }
}

@Composable
private fun BackupPasswordDialog(
    title: String,
    confirmPassword: Boolean,
    onDismiss: () -> Unit,
    onSubmit: (String) -> Unit
) {
    var password by remember { mutableStateOf("") }
    var confirmation by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(if (confirmPassword) "استخدم كلمة مرور من 8 أحرف على الأقل. ستحتاج إليها لاستعادة الملف." else "أدخل كلمة المرور المستخدمة عند إنشاء الملف.")
                OutlinedTextField(
                    value = password,
                    onValueChange = { password = it; error = null },
                    label = { Text("كلمة المرور") },
                    singleLine = true,
                    visualTransformation = PasswordVisualTransformation()
                )
                if (confirmPassword) {
                    OutlinedTextField(
                        value = confirmation,
                        onValueChange = { confirmation = it; error = null },
                        label = { Text("تأكيد كلمة المرور") },
                        singleLine = true,
                        visualTransformation = PasswordVisualTransformation()
                    )
                }
                error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
            }
        },
        confirmButton = {
            TextButton(onClick = {
                when {
                    password.length < 8 -> error = "يجب ألا تقل كلمة المرور عن 8 أحرف."
                    confirmPassword && password != confirmation -> error = "كلمتا المرور غير متطابقتين."
                    else -> onSubmit(password)
                }
            }) { Text(if (confirmPassword) "اختيار الملف" else "استعادة") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("إلغاء") } }
    )
}

@Composable
private fun BrandHeader() {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Image(painterResource(R.drawable.ic_nadim_logo), "شعار نديم", Modifier.size(38.dp).clip(CircleShape), contentScale = ContentScale.Crop)
        Spacer(Modifier.width(9.dp))
        Column {
            Text("نديم", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface, fontSize = 18.sp)
            Text("Nadim", color = Teal, fontSize = 11.sp)
        }
    }
}

@Composable
private fun LoginScreen(onContinue: () -> Unit) {
    var contact by rememberSaveable { mutableStateOf("") }
    var password by rememberSaveable { mutableStateOf("") }
    var signUp by rememberSaveable { mutableStateOf(false) }
    Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        Column(
            Modifier.fillMaxSize().padding(horizontal = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Image(painterResource(R.drawable.ic_nadim_logo), "شعار نديم", Modifier.size(112.dp).clip(CircleShape), contentScale = ContentScale.Crop)
            Spacer(Modifier.height(14.dp))
            Text("نديم", fontSize = 30.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onBackground)
            Text("مرحباً بك في مجتمعك الهادئ", color = Muted)
            Spacer(Modifier.height(26.dp))
            OutlinedTextField(contact, { contact = it }, Modifier.fillMaxWidth(), label = { Text("البريد الإلكتروني أو رقم الهاتف") }, singleLine = true)
            Spacer(Modifier.height(10.dp))
            OutlinedTextField(password, { password = it }, Modifier.fillMaxWidth(), label = { Text("كلمة المرور") }, singleLine = true, visualTransformation = PasswordVisualTransformation())
            Spacer(Modifier.height(16.dp))
            Button(onClick = onContinue, Modifier.fillMaxWidth(), enabled = contact.isNotBlank() && password.isNotBlank()) {
                Text(if (signUp) "إنشاء حساب" else "تسجيل الدخول")
            }
            TextButton(onClick = { signUp = !signUp }) { Text(if (signUp) "لديك حساب؟ تسجيل الدخول" else "إنشاء حساب جديد") }
            OutlinedButton(onClick = onContinue, Modifier.fillMaxWidth()) { Text("دخول مباشر للتجربة") }
        }
    }
}

@Composable
private fun FeedScreen(
    vm: NadimViewModel,
    prefs: android.content.SharedPreferences,
    selectedImage: String?,
    onImageSelected: (String?) -> Unit,
    onMessage: (String) -> Unit,
    onPhoto: () -> Unit
) {
    val posts by vm.posts.collectAsState(initial = emptyList())
    var query by rememberSaveable { mutableStateOf("") }
    val searchResults by vm.search(query).collectAsState(initial = posts)
    var draft by rememberSaveable { mutableStateOf("") }
    var privacy by rememberSaveable { mutableStateOf(prefs.getString("privacy", "عام") ?: "عام") }
    var privacyExpanded by remember { mutableStateOf(false) }
    var editing by remember { mutableStateOf<Post?>(null) }
    LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(14.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item {
            OutlinedTextField(query, { query = it }, Modifier.fillMaxWidth(), leadingIcon = { Icon(Icons.Filled.Search, null) }, placeholder = { Text("ابحث في المنشورات") }, singleLine = true)
        }
        item {
            Card(colors = CardDefaults.cardColors(containerColor = CardTint), border = BorderStroke(1.dp, Border), shape = RoundedCornerShape(18.dp)) {
                Column(Modifier.fillMaxWidth().padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(draft, { draft = it }, Modifier.fillMaxWidth(), placeholder = { Text("بمَ تفكر يا نديم؟...") }, minLines = 2)
                    selectedImage?.let { AsyncImage(model = it, contentDescription = "الصورة المرفقة", modifier = Modifier.fillMaxWidth().height(170.dp), contentScale = ContentScale.Crop) }
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(onClick = onPhoto) { Icon(Icons.Filled.Photo, "إرفاق صورة", tint = Teal) }
                            Box {
                                TextButton(onClick = { privacyExpanded = true }) { Text(privacy) }
                                DropdownMenu(privacyExpanded, { privacyExpanded = false }) {
                                    listOf("عام", "الأصدقاء", "خاص بي فقط").forEach { value ->
                                        DropdownMenuItem(text = { Text(value) }, onClick = {
                                            privacy = value
                                            prefs.edit().putString("privacy", value).apply()
                                            privacyExpanded = false
                                        })
                                    }
                                }
                            }
                        }
                        Button(onClick = {
                            if (draft.isNotBlank()) {
                                vm.publish(draft.trim(), privacy, selectedImage)
                                draft = ""
                                onImageSelected(null)
                                prefs.edit().remove("draft_image").apply()
                                onMessage("تم نشر منشورك.")
                            }
                        }) {
                            Icon(Icons.Filled.Send, null, Modifier.size(16.dp)); Spacer(Modifier.width(5.dp)); Text("نشر")
                        }
                    }
                }
            }
        }
        items(if (query.isBlank()) posts else searchResults, key = { it.id }) { post ->
            val comments by vm.comments(post.id).collectAsState(initial = emptyList())
            PostCard(post, comments, onLike = { vm.toggleLike(post) }, onSave = { vm.toggleSaved(post) },
                onComment = { body -> vm.comment(post, body) },
                onEdit = { editing = post }, onDelete = { vm.deletePost(post) })
        }
    }
    editing?.let { post ->
        var text by remember(post.id) { mutableStateOf(post.content) }
        AlertDialog(onDismissRequest = { editing = null }, title = { Text("تعديل المنشور") },
            text = { OutlinedTextField(text, { text = it }, minLines = 3) },
            confirmButton = { TextButton(onClick = { vm.publish(text, post.privacy, post.imageUri, post.id); editing = null }) { Text("حفظ") } },
            dismissButton = { TextButton(onClick = { editing = null }) { Text("إلغاء") } })
    }
}

@Composable
private fun PostCard(
    post: Post,
    comments: List<PostComment>,
    onLike: () -> Unit,
    onSave: () -> Unit,
    onComment: (String) -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    var commentDialog by remember { mutableStateOf(false) }
    var comment by remember { mutableStateOf("") }
    var actionsExpanded by remember { mutableStateOf(false) }
    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface), border = BorderStroke(1.dp, Border), shape = RoundedCornerShape(18.dp)) {
        Column(Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(38.dp).clip(CircleShape).background(TealContainer), contentAlignment = Alignment.Center) {
                    Text(post.author.take(1), color = Teal, fontWeight = FontWeight.Bold)
                }
                Spacer(Modifier.width(9.dp))
                Column(Modifier.weight(1f)) {
                    Text(post.author, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                    Text("${post.privacy} · ${android.text.format.DateUtils.getRelativeTimeSpanString(post.createdAt)}", fontSize = 11.sp, color = Muted)
                }
                Box {
                    TextButton(onClick = { actionsExpanded = true }) { Text("⋮") }
                    DropdownMenu(actionsExpanded, { actionsExpanded = false }) {
                        DropdownMenuItem(text = { Text(if (post.saved) "إزالة من المحفوظات" else "حفظ المنشور") }, onClick = { onSave(); actionsExpanded = false })
                        if (post.author == "أنت") {
                            DropdownMenuItem(text = { Text("تعديل") }, onClick = { onEdit(); actionsExpanded = false })
                            DropdownMenuItem(text = { Text("حذف") }, onClick = { onDelete(); actionsExpanded = false })
                        }
                    }
                }
            }
            Text(post.content, color = MaterialTheme.colorScheme.onSurface, lineHeight = 22.sp)
            post.imageUri?.let { AsyncImage(model = it, contentDescription = "صورة المنشور", Modifier.fillMaxWidth().height(190.dp).clip(RoundedCornerShape(12.dp)), contentScale = ContentScale.Crop) }
            HorizontalDivider(color = Border)
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                TextButton(onClick = onLike) {
                    Icon(if (post.liked) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder, "إعجاب", tint = Teal)
                    Spacer(Modifier.width(4.dp)); Text(post.likes.toString())
                }
                TextButton(onClick = { commentDialog = true }) {
                    Icon(Icons.Outlined.ChatBubbleOutline, "تعليقات", tint = Muted)
                    Spacer(Modifier.width(4.dp)); Text(post.comments.toString())
                }
                IconButton(onClick = onSave) { Icon(Icons.Outlined.BookmarkBorder, "حفظ", tint = if (post.saved) Teal else Muted) }
            }
        }
    }
    if (commentDialog) AlertDialog(
        onDismissRequest = { commentDialog = false }, title = { Text("إضافة تعليق") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                comments.forEach { entry ->
                    Text("${entry.author}: ${entry.content}", color = MaterialTheme.colorScheme.onSurface)
                }
                OutlinedTextField(comment, { comment = it }, placeholder = { Text("اكتب تعليقك") })
            }
        },
        confirmButton = { TextButton(onClick = { if (comment.isNotBlank()) onComment(comment); commentDialog = false }) { Text("إرسال") } },
        dismissButton = { TextButton(onClick = { commentDialog = false }) { Text("إغلاق") } }
    )
}

@Composable
private fun FriendsScreen(vm: NadimViewModel, onChat: (String) -> Unit) {
    val friends by vm.friends.collectAsState(initial = emptyList())
    var section by rememberSaveable { mutableStateOf("الأصدقاء") }
    val visible = when (section) {
        "طلبات الصداقة" -> friends.filter { it.status == "request" }
        "اقتراحات" -> friends.filter { it.status == "suggestion" }
        else -> friends.filter { it.status == "friend" }
    }
    Column(Modifier.fillMaxSize()) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
            listOf("أصدقائي", "طلبات الصداقة", "اقتراحات").forEach { label ->
                TextButton(onClick = { section = label }) {
                    Text(label, color = if ((section == "الأصدقاء" && label == "أصدقائي") || section == label) Teal else Muted)
                }
            }
        }
        if (section == "الأصدقاء") {
            Text("أصدقائي", Modifier.padding(horizontal = 16.dp), fontWeight = FontWeight.Bold, color = Teal)
        } else Text(section, Modifier.padding(horizontal = 16.dp), fontWeight = FontWeight.Bold, color = Teal)
        LazyColumn(contentPadding = PaddingValues(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(visible, key = { it.name }) { friend ->
                Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface), border = BorderStroke(1.dp, Border)) {
                    Row(Modifier.fillMaxWidth().padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                        Box(Modifier.size(42.dp).clip(CircleShape).background(TealContainer), contentAlignment = Alignment.Center) {
                            Text(friend.name.take(1), color = Teal, fontWeight = FontWeight.Bold)
                        }
                        Column(Modifier.weight(1f).padding(horizontal = 10.dp)) {
                            Text(friend.name, fontWeight = FontWeight.SemiBold)
                            Text(friend.detail, color = Muted, fontSize = 12.sp)
                        }
                        when (friend.status) {
                            "request" -> {
                                TextButton(onClick = { vm.acceptRequest(friend) }) { Text("قبول") }
                                TextButton(onClick = { vm.declineRequest(friend) }) { Text("رفض") }
                            }
                            "suggestion" -> Button(onClick = { vm.addFriend(friend) }) { Text("إضافة") }
                            else -> IconButton(onClick = { onChat(friend.name) }) { Icon(Icons.Filled.Chat, "محادثة", tint = Teal) }
                        }
                    }
                }
            }
            if (section == "الأصدقاء") item {
                OutlinedButton(onClick = { onChat("الرسائل") }, Modifier.fillMaxWidth()) { Text("فتح الرسائل") }
            }
        }
    }
}

@Composable
private fun ChatScreen(
    peer: String,
    vm: NadimViewModel,
    prefs: android.content.SharedPreferences,
    onBack: () -> Unit,
    onMessage: (String) -> Unit
) {
    val context = LocalContext.current
    val friends by vm.friends.collectAsState(initial = emptyList())
    var selectedPeer by rememberSaveable(peer) {
        mutableStateOf(if (peer == "الرسائل") friends.firstOrNull { it.status == "friend" }?.name else peer)
    }
    LaunchedEffect(peer, friends) {
        if (peer == "الرسائل" && selectedPeer == null) {
            selectedPeer = friends.firstOrNull { it.status == "friend" }?.name
        }
    }
    var draft by rememberSaveable { mutableStateOf("") }
    val messages by (selectedPeer?.let(vm::chat) ?: vm.chat("")).collectAsState(initial = emptyList())
    Column(Modifier.fillMaxSize()) {
        Row(Modifier.fillMaxWidth().padding(8.dp), verticalAlignment = Alignment.CenterVertically) {
            TextButton(onClick = onBack) { Text("رجوع") }
            Text(if (selectedPeer == null) "رسائلي" else "محادثة $selectedPeer", fontWeight = FontWeight.Bold)
        }
        if (selectedPeer == null) {
            Text("أضف أصدقاء لبدء محادثة.", Modifier.padding(16.dp), color = Muted)
            friends.filter { it.status == "friend" }.forEach { friend ->
                TextButton(onClick = { selectedPeer = friend.name }) { Text(friend.name) }
            }
        } else {
            LazyColumn(Modifier.weight(1f).fillMaxWidth(), contentPadding = PaddingValues(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(messages, key = { it.id }) { message ->
                    Card(
                        modifier = Modifier.fillMaxWidth(0.82f),
                        colors = CardDefaults.cardColors(containerColor = if (message.author == "أنت") TealContainer else MaterialTheme.colorScheme.surface)
                    ) {
                        Column(Modifier.padding(10.dp)) {
                            Text(message.author, fontWeight = FontWeight.Bold, fontSize = 12.sp, color = Teal)
                            Text(message.body)
                        }
                    }
                }
            }
            Row(Modifier.fillMaxWidth().padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
                OutlinedTextField(draft, { draft = it }, Modifier.weight(1f), placeholder = { Text("اكتب رسالة") }, singleLine = true)
                IconButton(onClick = {
                    if (draft.isNotBlank()) {
                        vm.sendMessage(selectedPeer!!, draft.trim())
                        if (prefs.getBoolean("message_sound", true)) playRingtone(context, prefs)
                        draft = ""
                        onMessage("تم إرسال الرسالة.")
                    }
                }) { Icon(Icons.Filled.Send, "إرسال", tint = Teal) }
            }
        }
    }
}

@Composable
private fun NotificationScreen(
    vm: NadimViewModel,
    notifications: List<ActivityNotification>,
    onTest: () -> Unit,
    onAskPermission: () -> Unit
) {
    Column(Modifier.fillMaxSize()) {
        Row(Modifier.fillMaxWidth().padding(horizontal = 12.dp), horizontalArrangement = Arrangement.SpaceBetween) {
            Text("الإشعارات", Modifier.align(Alignment.CenterVertically), fontWeight = FontWeight.Bold, color = Teal)
            TextButton(onClick = vm::markAllRead) { Text("تحديد الكل كمقروء") }
        }
        Row(Modifier.fillMaxWidth().padding(horizontal = 12.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(onClick = onTest) { Text("اختبار الصوت") }
            OutlinedButton(onClick = onAskPermission) { Text("إذن الإشعارات") }
        }
        LazyColumn(contentPadding = PaddingValues(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(notifications, key = { it.id }) { item ->
                Card(colors = CardDefaults.cardColors(containerColor = if (item.read) MaterialTheme.colorScheme.surface else CardTint), border = BorderStroke(1.dp, Border)) {
                    Column(Modifier.fillMaxWidth().padding(14.dp)) {
                        Text(item.title, fontWeight = FontWeight.Bold)
                        Text(item.body, color = Muted)
                        Text(android.text.format.DateUtils.getRelativeTimeSpanString(item.createdAt).toString(), color = Muted, fontSize = 11.sp)
                    }
                }
            }
        }
    }
}

@Composable
private fun GroupsScreen(vm: NadimViewModel) {
    val groups by vm.groups.collectAsState(initial = emptyList())
    var createOpen by remember { mutableStateOf(false) }
    var selected by remember { mutableStateOf<SocialGroup?>(null) }
    Column(Modifier.fillMaxSize()) {
        Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text("المجموعات", fontWeight = FontWeight.Bold, color = Teal)
            Button(onClick = { createOpen = true }) { Icon(Icons.Filled.Add, null); Text("إنشاء") }
        }
        LazyColumn(contentPadding = PaddingValues(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(groups, key = { it.id }) { group ->
                Card(border = BorderStroke(1.dp, Border), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                    Row(Modifier.fillMaxWidth().clickable { selected = group }.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text(group.name, fontWeight = FontWeight.Bold)
                            Text(group.description, color = Muted)
                            Text("${group.members} أعضاء", color = Muted, fontSize = 12.sp)
                        }
                        TextButton(onClick = { vm.joinGroup(group) }) { Text(if (group.joined) "مغادرة" else "انضمام") }
                    }
                }
            }
        }
    }
    if (createOpen) {
        var name by remember { mutableStateOf("") }
        var description by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { createOpen = false }, title = { Text("إنشاء مجموعة") },
            text = { Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(name, { name = it }, label = { Text("اسم المجموعة") })
                OutlinedTextField(description, { description = it }, label = { Text("الوصف") })
            } },
            confirmButton = { TextButton(onClick = { if (name.isNotBlank()) vm.createGroup(name.trim(), description.trim()); createOpen = false }) { Text("إنشاء") } },
            dismissButton = { TextButton(onClick = { createOpen = false }) { Text("إلغاء") } }
        )
    }
    selected?.let { group -> GroupDetail(group, vm, onClose = { selected = null }) }
}

@Composable
private fun GroupDetail(group: SocialGroup, vm: NadimViewModel, onClose: () -> Unit) {
    val posts by vm.groupPosts(group.id).collectAsState(initial = emptyList())
    val members by vm.groupMembers(group.id).collectAsState(initial = emptyList())
    var draft by remember { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onClose,
        title = { Text(group.name) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("${group.members} أعضاء · ${group.description}", color = Muted)
                Text("الأعضاء: ${members.joinToString { it.name }.ifBlank { "لا يوجد أعضاء بعد" }}", color = Muted)
                OutlinedTextField(draft, { draft = it }, placeholder = { Text("اكتب منشوراً للمجموعة") })
                Button(onClick = { if (group.joined && draft.isNotBlank()) { vm.publishGroupPost(group, draft.trim()); draft = "" } }, enabled = group.joined) {
                    Text("نشر للمجموعة")
                }
                LazyColumn(Modifier.height(220.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(posts, key = { it.id }) { post ->
                        Card(colors = CardDefaults.cardColors(containerColor = CardTint)) {
                            Column(Modifier.fillMaxWidth().padding(8.dp)) {
                                Text(post.author, fontWeight = FontWeight.Bold, color = Teal)
                                Text(post.content)
                            }
                        }
                    }
                }
            }
        },
        confirmButton = { TextButton(onClick = onClose) { Text("إغلاق") } }
    )
}

@Composable
private fun ProfileScreen(
    vm: NadimViewModel,
    prefs: android.content.SharedPreferences,
    themeMode: String,
    onTheme: (String) -> Unit,
    onTextScale: (Float) -> Unit,
    onExport: () -> Unit,
    onImport: () -> Unit,
    onLogout: () -> Unit,
    onMessage: (String) -> Unit
) {
    val saved by vm.savedPosts.collectAsState(initial = emptyList())
    var displayName by remember { mutableStateOf(prefs.getString("display_name", "نديم") ?: "نديم") }
    var bio by remember { mutableStateOf(prefs.getString("bio", "") ?: "") }
    var editingProfile by remember { mutableStateOf(false) }
    var privacy by remember { mutableStateOf(prefs.getString("privacy", "عام") ?: "عام") }
    var visibility by remember { mutableStateOf(prefs.getString("visibility", "الجميع") ?: "الجميع") }
    var blocked by remember { mutableStateOf(prefs.getString("blocked", "") ?: "") }
    var notificationsEnabled by remember { mutableStateOf(prefs.getBoolean("notifications_enabled", true)) }
    var messageSound by remember { mutableStateOf(prefs.getBoolean("message_sound", true)) }
    var textScale by remember { mutableStateOf(prefs.getFloat("text_scale", 1f)) }
    var selectedSection by rememberSaveable { mutableStateOf("الإعدادات") }
    val context = LocalContext.current
    val ringtonePicker = rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        if (result.resultCode == android.app.Activity.RESULT_OK) {
            val uri = result.data?.getParcelableExtra<Uri>(RingtoneManager.EXTRA_RINGTONE_PICKED_URI)
            prefs.edit().putString("ringtone_uri", uri?.toString()).apply()
            onMessage("تم حفظ نغمة الإشعار.")
        }
    }

    LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(14.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item {
            Card(colors = CardDefaults.cardColors(containerColor = CardTint), border = BorderStroke(1.dp, Border)) {
                Column(Modifier.fillMaxWidth().padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Box(Modifier.size(70.dp).clip(CircleShape).background(TealContainer), contentAlignment = Alignment.Center) {
                        Text(displayName.take(1), fontSize = 26.sp, color = Teal, fontWeight = FontWeight.Bold)
                    }
                    Text(displayName, fontWeight = FontWeight.Bold, fontSize = 20.sp)
                    if (bio.isNotBlank()) Text(bio, color = Muted)
                    TextButton(onClick = { editingProfile = true }) { Text("تعديل الملف الشخصي") }
                }
            }
        }
        item {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                listOf("الإعدادات", "المحفوظات").forEach { label ->
                    TextButton(onClick = { selectedSection = label }) {
                        Text(label, color = if (selectedSection == label) Teal else Muted)
                    }
                }
            }
        }
        if (selectedSection == "المحفوظات") {
            if (saved.isEmpty()) item { Text("لا توجد منشورات محفوظة بعد.", color = Muted) }
            items(saved, key = { it.id }) { post ->
                val comments by vm.comments(post.id).collectAsState(initial = emptyList())
                PostCard(post, comments, onLike = { vm.toggleLike(post) }, onSave = { vm.toggleSaved(post) },
                    onComment = { vm.comment(post, it) }, onEdit = {}, onDelete = {})
            }
        } else {
            item {
                SettingsCard("الحساب والخصوصية") {
                    SettingRow("خصوصية المنشورات الافتراضية") {
                        SettingDropdown(privacy, listOf("عام", "الأصدقاء", "خاص بي فقط")) {
                            privacy = it
                            prefs.edit().putString("privacy", it).apply()
                        }
                    }
                    SettingRow("ظهور الملف الشخصي") {
                        SettingDropdown(visibility, listOf("الجميع", "الأصدقاء", "خاص")) {
                            visibility = it
                            prefs.edit().putString("visibility", it).apply()
                        }
                    }
                    SettingRow("المستخدمون المحظورون") {
                        var open by remember { mutableStateOf(false) }
                        TextButton(onClick = { open = true }) { Text("إدارة") }
                        if (open) {
                            var value by remember { mutableStateOf(blocked) }
                            AlertDialog(
                                onDismissRequest = { open = false }, title = { Text("المستخدمون المحظورون") },
                                text = { OutlinedTextField(value, { value = it }, label = { Text("أسماء مفصولة بفواصل") }) },
                                confirmButton = { TextButton(onClick = {
                                    blocked = value
                                    prefs.edit().putString("blocked", value).apply()
                                    open = false
                                }) { Text("حفظ") } },
                                dismissButton = { TextButton(onClick = { open = false }) { Text("إلغاء") } }
                            )
                        }
                    }
                }
            }
            item {
                SettingsCard("المظهر والعرض") {
                    SettingRow("السمة") { SettingDropdown(themeMode, listOf("Light", "Dark", "System"), onTheme) }
                    SettingRow("حجم النص") {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            TextButton(onClick = {
                                textScale = (textScale - 0.1f).coerceAtLeast(0.8f)
                                prefs.edit().putFloat("text_scale", textScale).apply()
                                onTextScale(textScale)
                            }) { Text("أ−") }
                            Text("${(textScale * 100).toInt()}%")
                            TextButton(onClick = {
                                textScale = (textScale + 0.1f).coerceAtMost(1.4f)
                                prefs.edit().putFloat("text_scale", textScale).apply()
                                onTextScale(textScale)
                            }) { Text("أ+") }
                        }
                    }
                }
            }
            item {
                SettingsCard("الإشعارات والأصوات") {
                    SettingRow("الإشعارات") {
                        Switch(notificationsEnabled, {
                            notificationsEnabled = it
                            prefs.edit().putBoolean("notifications_enabled", it).apply()
                        })
                    }
                    SettingRow("صوت الرسائل") {
                        Switch(messageSound, {
                            messageSound = it
                            prefs.edit().putBoolean("message_sound", it).apply()
                        })
                    }
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("نغمة الإشعار", Modifier.align(Alignment.CenterVertically))
                        Row {
                            TextButton(onClick = {
                                val intent = Intent(RingtoneManager.ACTION_RINGTONE_PICKER).apply {
                                    putExtra(RingtoneManager.EXTRA_RINGTONE_TYPE, RingtoneManager.TYPE_NOTIFICATION)
                                    putExtra(RingtoneManager.EXTRA_RINGTONE_TITLE, "اختر نغمة")
                                    putExtra(RingtoneManager.EXTRA_RINGTONE_SHOW_SILENT, true)
                                    putExtra(RingtoneManager.EXTRA_RINGTONE_EXISTING_URI, prefs.getString("ringtone_uri", null)?.let(Uri::parse))
                                }
                                ringtonePicker.launch(intent)
                            }) { Text("اختيار") }
                            TextButton(onClick = { playRingtone(context, prefs) }) { Text("اختبار") }
                        }
                    }
                }
            }
            item {
                SettingsCard("الأمان والخزنة الخاصة") {
                    Text("تعيين رمز PIN من شاشة الخزنة الخاصة. يمكن استخدام بصمة أو قفل الجهاز عند دعمها.", color = Muted)
                    OutlinedButton(onClick = { onMessage("افتح رمز القفل من أيقونة الخزنة في الشريط العلوي.") }) { Text("إعداد الخزنة") }
                }
            }
            item {
                SettingsCard("البيانات والنسخ الاحتياطي") {
                    Text("النسخ الاحتياطية مشفرة بكلمة مرور تختارها. احتفظ بها؛ لا يمكن استعادة الملف بدونها.", color = Muted)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(onClick = onExport) { Text("تصدير JSON") }
                        OutlinedButton(onClick = onImport) { Text("استعادة") }
                    }
                }
            }
            item {
                OutlinedButton(onClick = onLogout, Modifier.fillMaxWidth()) { Text("تسجيل الخروج") }
            }
        }
    }
    if (editingProfile) {
        var name by remember { mutableStateOf(displayName) }
        var about by remember { mutableStateOf(bio) }
        AlertDialog(
            onDismissRequest = { editingProfile = false }, title = { Text("تعديل الملف الشخصي") },
            text = { Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(name, { name = it }, label = { Text("الاسم") })
                OutlinedTextField(about, { about = it }, label = { Text("نبذة") })
            } },
            confirmButton = { TextButton(onClick = {
                displayName = name.ifBlank { "نديم" }
                bio = about
                prefs.edit().putString("display_name", displayName).putString("bio", bio).apply()
                editingProfile = false
            }) { Text("حفظ") } },
            dismissButton = { TextButton(onClick = { editingProfile = false }) { Text("إلغاء") } }
        )
    }
}

@Composable
private fun SettingsCard(title: String, content: @Composable ColumnScope.() -> Unit) {
    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface), border = BorderStroke(1.dp, Border)) {
        Column(Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(title, fontWeight = FontWeight.Bold, color = Teal)
            content()
        }
    }
}

@Composable
private fun SettingRow(label: String, control: @Composable () -> Unit) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, Modifier.weight(1f))
        control()
    }
}

@Composable
private fun SettingDropdown(value: String, choices: List<String>, onSelected: (String) -> Unit) {
    var expanded by remember { mutableStateOf(false) }
    Box {
        TextButton(onClick = { expanded = true }) { Text(value) }
        DropdownMenu(expanded, { expanded = false }) {
            choices.forEach { choice ->
                DropdownMenuItem(text = { Text(choice) }, onClick = {
                    onSelected(choice)
                    expanded = false
                })
            }
        }
    }
}

@Composable
private fun VaultScreen(
    vm: NadimViewModel,
    prefs: android.content.SharedPreferences,
    onClose: () -> Unit,
    onMessage: (String) -> Unit
) {
    val context = LocalContext.current
    val activity = context as? FragmentActivity
    val savedHash = prefs.getString("vault_pin_hash", null)
    var unlocked by remember { mutableStateOf(false) }
    var pin by remember { mutableStateOf("") }
    var noteText by remember { mutableStateOf("") }
    var checkingPin by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    val notesFlow = remember(unlocked, vm) { if (unlocked) vm.privateNotes else flowOf(emptyList()) }
    val notes by notesFlow.collectAsState(initial = emptyList())
    Column(Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text("الخزنة الخاصة", fontWeight = FontWeight.Bold, fontSize = 20.sp, color = Teal)
            TextButton(onClick = { unlocked = false; onClose() }) { Text("إغلاق") }
        }
        if (!unlocked) {
            Text(if (savedHash == null) "أنشئ رمز PIN لحماية ملاحظاتك الخاصة." else "أدخل رمز PIN لفتح ملاحظاتك.", color = Muted)
            OutlinedTextField(pin, { pin = it }, label = { Text("رمز PIN") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword), visualTransformation = PasswordVisualTransformation())
            Button(
                enabled = !checkingPin,
                onClick = {
                    if (pin.length < 4) {
                        onMessage("استخدم أربعة أرقام على الأقل.")
                    } else {
                        checkingPin = true
                        scope.launch {
                            try {
                                if (savedHash == null) {
                                    val encodedHash = withContext(Dispatchers.Default) { hashPin(pin) }
                                    prefs.edit().putString("vault_pin_hash", encodedHash).apply()
                                    pin = ""
                                    unlocked = true
                                } else {
                                    val result = withContext(Dispatchers.Default) { verifyPin(pin, savedHash) }
                                    if (result.valid) {
                                        result.upgradedHash?.let { prefs.edit().putString("vault_pin_hash", it).apply() }
                                        pin = ""
                                        unlocked = true
                                    } else {
                                        onMessage("رمز PIN غير صحيح.")
                                    }
                                }
                            } catch (e: GeneralSecurityException) {
                                onMessage("تعذر التحقق من رمز PIN: ${e.localizedMessage ?: "خطأ أمني"}")
                            } finally {
                                checkingPin = false
                            }
                        }
                    }
                }
            ) { Text(if (checkingPin) "جارٍ التحقق..." else if (savedHash == null) "إنشاء PIN وفتح الخزنة" else "فتح الخزنة") }
            if (savedHash != null) {
                OutlinedButton(onClick = {
                    val biometric = BiometricManager.from(context)
                    val authenticators = BiometricManager.Authenticators.BIOMETRIC_STRONG or BiometricManager.Authenticators.DEVICE_CREDENTIAL
                    if (activity == null || biometric.canAuthenticate(authenticators) != BiometricManager.BIOMETRIC_SUCCESS) {
                        onMessage("المصادقة الحيوية أو قفل الجهاز غير متاح.")
                    } else {
                        val prompt = BiometricPrompt(activity, ContextCompat.getMainExecutor(context),
                            object : BiometricPrompt.AuthenticationCallback() {
                                override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) { unlocked = true }
                                override fun onAuthenticationError(errorCode: Int, errString: CharSequence) { onMessage("تعذر التحقق: $errString") }
                            })
                        val info = BiometricPrompt.PromptInfo.Builder().setTitle("فتح خزنة نديم")
                            .setSubtitle("استخدم بصمتك أو قفل الشاشة")
                            .setAllowedAuthenticators(authenticators).build()
                        prompt.authenticate(info)
                    }
                }) { Text("فتح بالبصمة أو قفل الجهاز") }
            }
        } else {
            Row(verticalAlignment = Alignment.CenterVertically) {
                OutlinedTextField(noteText, { noteText = it }, Modifier.weight(1f), placeholder = { Text("ملاحظة خاصة") })
                IconButton(onClick = {
                    if (noteText.isNotBlank()) {
                        vm.addPrivateNote(noteText.trim())
                        noteText = ""
                        onMessage("حُفظت الملاحظة في هذا الجهاز.")
                    }
                }) { Icon(Icons.Filled.Add, "حفظ", tint = Teal) }
            }
            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(notes, key = { it.id }) { note ->
                    Card(colors = CardDefaults.cardColors(containerColor = CardTint), border = BorderStroke(1.dp, Border)) {
                        Row(Modifier.fillMaxWidth().padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                            Text(note.body, Modifier.weight(1f))
                            TextButton(onClick = { vm.deletePrivateNote(note.id) }) { Text("حذف") }
                        }
                    }
                }
            }
            TextButton(onClick = { unlocked = false }) { Text("قفل الخزنة") }
        }
    }
}

private data class PinVerification(val valid: Boolean, val upgradedHash: String? = null)

private const val PIN_HASH_ITERATIONS = 600_000

private fun hashPin(pin: String): String {
    val salt = ByteArray(16).also(SecureRandom()::nextBytes)
    val hash = derivePinHash(pin, salt, PIN_HASH_ITERATIONS)
    return listOf(
        "pbkdf2_sha256",
        PIN_HASH_ITERATIONS.toString(),
        Base64.encodeToString(salt, Base64.NO_WRAP),
        Base64.encodeToString(hash, Base64.NO_WRAP)
    ).joinToString(":")
}

private fun verifyPin(pin: String, encoded: String): PinVerification {
    if (!encoded.startsWith("pbkdf2_sha256:")) {
        val legacyHash = MessageDigest.getInstance("SHA-256")
            .digest(pin.toByteArray(Charsets.UTF_8))
            .joinToString("") { "%02x".format(it) }
        val valid = MessageDigest.isEqual(
            legacyHash.toByteArray(Charsets.US_ASCII),
            encoded.toByteArray(Charsets.US_ASCII)
        )
        return PinVerification(valid, if (valid) hashPin(pin) else null)
    }

    val parts = encoded.split(':')
    if (parts.size != 4 || parts[0] != "pbkdf2_sha256" ||
        parts[1].toIntOrNull() != PIN_HASH_ITERATIONS
    ) return PinVerification(false)

    return try {
        val salt = Base64.decode(parts[2], Base64.NO_WRAP)
        val expected = Base64.decode(parts[3], Base64.NO_WRAP)
        if (salt.size != 16 || expected.size != 32) return PinVerification(false)
        val actual = derivePinHash(pin, salt, PIN_HASH_ITERATIONS)
        PinVerification(MessageDigest.isEqual(actual, expected))
    } catch (e: IllegalArgumentException) {
        PinVerification(false)
    }
}

@Throws(GeneralSecurityException::class)
private fun derivePinHash(pin: String, salt: ByteArray, iterations: Int): ByteArray {
    val spec = PBEKeySpec(pin.toCharArray(), salt, iterations, 256)
    return try {
        SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).encoded
    } finally {
        spec.clearPassword()
    }
}

private fun playRingtone(context: Context, prefs: android.content.SharedPreferences) {
    val selected = prefs.getString("ringtone_uri", null)?.let(Uri::parse)
    val uri = selected ?: RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)
    val ringtone: Ringtone? = RingtoneManager.getRingtone(context, uri)
    ringtone?.play()
}
