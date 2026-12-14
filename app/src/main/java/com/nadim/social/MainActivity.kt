package com.nadim.social

import android.os.Bundle
import android.content.Intent
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.nadim.social.data.PostEntity
import com.nadim.social.ui.AppTab
import com.nadim.social.ui.AppViewModel
import com.nadim.social.ui.ThemeChoice
import com.nadim.social.ui.theme.NadimTheme
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject

class MainActivity : ComponentActivity() {
    private val appViewModel by viewModels<AppViewModel>()
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { NadimApp(appViewModel) }
    }
}

@Composable
private fun NadimApp(vm: AppViewModel) {
    val dark = when (vm.themeChoice) {
        ThemeChoice.System -> androidx.compose.foundation.isSystemInDarkTheme()
        ThemeChoice.Light -> false
        ThemeChoice.Dark -> true
    }
    var audienceDialog by remember { mutableStateOf(false) }
    var audience by remember { mutableStateOf("الأصدقاء") }
    var commentPost by remember { mutableStateOf<PostEntity?>(null) }
    var commentDraft by remember { mutableStateOf("") }
    val posts by vm.posts.collectAsState()
    val density = androidx.compose.ui.platform.LocalDensity.current

    BackHandler(enabled = vm.activeChat != null || audienceDialog || commentPost != null || vm.selectedTab != AppTab.Home) {
        when {
            commentPost != null -> commentPost = null
            audienceDialog -> audienceDialog = false
            vm.activeChat != null -> vm.closeChat()
            vm.selectedTab != AppTab.Home -> vm.selectTab(AppTab.Home)
        }
    }

    NadimTheme(dark) {
        CompositionLocalProvider(
            androidx.compose.ui.platform.LocalLayoutDirection provides androidx.compose.ui.unit.LayoutDirection.Rtl,
            androidx.compose.ui.platform.LocalDensity provides androidx.compose.ui.unit.Density(
                density = density.density,
                fontScale = density.fontScale * vm.textScale
            )
        ) {
            Surface(color = MaterialTheme.colorScheme.background) {
                Column(Modifier.fillMaxSize()) {
                    if (vm.activeChat != null) {
                        ChatScreen(vm.activeChat!!, vm, onBack = vm::closeChat, modifier = Modifier.weight(1f))
                    } else {
                        Box(Modifier.weight(1f).fillMaxWidth()) {
                            when (vm.selectedTab) {
                                AppTab.Home -> HomeScreen(vm, posts, audience, { audienceDialog = true }, { commentPost = it })
                                AppTab.Friends -> FriendsScreen(vm)
                                AppTab.Notifications -> NotificationsScreen(vm)
                                AppTab.Groups -> GroupsScreen(vm)
                                AppTab.Profile -> ProfileScreen(vm)
                            }
                        }
                        BottomBar(vm.selectedTab, vm::selectTab)
                    }
                }
            }
            if (audienceDialog) {
                AlertDialog(
                    onDismissRequest = { audienceDialog = false },
                    title = { Text("من يمكنه رؤية منشورك؟") },
                    text = {
                        Column {
                            listOf("الأصدقاء", "عام", "أنا فقط").forEach { option ->
                                Row(Modifier.fillMaxWidth().clickable { audience = option; audienceDialog = false }.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                                    RadioButton(selected = audience == option, onClick = { audience = option; audienceDialog = false })
                                    Text(option, Modifier.padding(start = 8.dp))
                                }
                            }
                        }
                    },
                    confirmButton = {}
                )
            }
            if (commentPost != null) {
                val post = commentPost!!
                AlertDialog(
                    onDismissRequest = { commentPost = null },
                    title = { Text("التعليقات") },
                    text = {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text("التعليقات على منشور ${post.author}")
                            vm.comments[post.id].orEmpty().forEach { Text(it) }
                            OutlinedTextField(
                                value = commentDraft,
                                onValueChange = { commentDraft = it },
                                placeholder = { Text("اكتب تعليقًا...") },
                                singleLine = true
                            )
                        }
                    },
                    confirmButton = {
                        TextButton(onClick = {
                            vm.addComment(post.id, commentDraft)
                            commentDraft = ""
                            commentPost = null
                        }, enabled = commentDraft.isNotBlank()) { Text("إرسال") }
                    },
                    dismissButton = { TextButton(onClick = { commentPost = null }) { Text("إغلاق") } }
                )
            }
        }
    }
}

@Composable
private fun HomeScreen(vm: AppViewModel, posts: List<PostEntity>, audience: String, chooseAudience: () -> Unit, onComment: (PostEntity) -> Unit) {
    var draft by remember { mutableStateOf("") }
    var search by remember { mutableStateOf("") }
    var imageUri by remember { mutableStateOf<android.net.Uri?>(null) }
    val context = LocalContext.current
    val picker = androidx.activity.compose.rememberLauncherForActivityResult(androidx.activity.result.contract.ActivityResultContracts.OpenDocument()) {
        if (it != null) {
            context.contentResolver.takePersistableUriPermission(it, Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        imageUri = it
    }
    Column {
        TopBar("نديم", Icons.Default.Search)
        LazyColumn(contentPadding = PaddingValues(bottom = 12.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            item {
                OutlinedTextField(
                    value = search, onValueChange = { search = it },
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp),
                    placeholder = { Text("ابحث عن الأصدقاء والمنشورات") },
                    leadingIcon = { Icon(Icons.Default.Search, null) },
                    singleLine = true,
                    shape = RoundedCornerShape(18.dp)
                )
            }
            item {
                StoriesStrip()
                Card(Modifier.fillMaxWidth().padding(horizontal = 14.dp), shape = RoundedCornerShape(20.dp)) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Avatar("ن")
                            TextField(
                                value = draft, onValueChange = { draft = it },
                                placeholder = { Text("بم تفكر يا نديم؟") },
                                modifier = Modifier.weight(1f).padding(start = 8.dp),
                                shape = RoundedCornerShape(16.dp),
                                colors = TextFieldDefaults.colors(
                                    unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = .45f),
                                    focusedContainerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = .45f),
                                    unfocusedIndicatorColor = Color.Transparent, focusedIndicatorColor = Color.Transparent
                                )
                            )
                        }
                        imageUri?.let { AsyncImage(model = it, contentDescription = "الصورة المختارة", modifier = Modifier.fillMaxWidth().height(170.dp).clip(RoundedCornerShape(16.dp)), contentScale = ContentScale.Crop) }
                        HorizontalDivider()
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            TextButton(onClick = chooseAudience) { Icon(Icons.Default.People, null); Spacer(Modifier.width(5.dp)); Text(audience) }
                            TextButton(onClick = { picker.launch(arrayOf("image/*")) }) { Icon(Icons.Default.Image, null); Spacer(Modifier.width(5.dp)); Text("صورة") }
                            Spacer(Modifier.weight(1f))
                            Button(onClick = { vm.addPost(draft, audience, imageUri?.toString()); draft = ""; imageUri = null }, enabled = draft.isNotBlank() || imageUri != null) { Text("نشر") }
                        }
                    }
                }
            }
            items(posts.filter { search.isBlank() || it.text.contains(search, ignoreCase = true) || it.author.contains(search, ignoreCase = true) }, key = { it.id }) { post ->
                PostCard(post, vm, { onComment(post) })
            }
        }
    }
}

@Composable
private fun StoriesStrip() {
    val people = listOf("قصتك" to "＋", "ليان" to "ل", "عمر" to "ع", "سارة" to "س", "مازن" to "م", "نور" to "ن")
    Column(Modifier.padding(top = 8.dp, bottom = 2.dp)) {
        Text("القصص النشطة", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 18.dp, vertical = 7.dp))
        Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(horizontal = 12.dp), horizontalArrangement = Arrangement.spacedBy(14.dp)) {
            people.forEach { (name, initial) ->
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Box(Modifier.padding(3.dp).size(58.dp).clip(CircleShape).background(MaterialTheme.colorScheme.primaryContainer).clickable { }) {
                        Box(Modifier.align(Alignment.Center)) { Text(initial, color = MaterialTheme.colorScheme.onPrimaryContainer, fontSize = 23.sp, fontWeight = FontWeight.Bold) }
                    }
                    Text(name, style = MaterialTheme.typography.labelSmall)
                }
            }
        }
    }
}

@Composable
private fun PostCard(post: PostEntity, vm: AppViewModel, onComment: () -> Unit) {
    Card(Modifier.fillMaxWidth().padding(horizontal = 14.dp), shape = RoundedCornerShape(20.dp)) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Avatar(post.author.take(1))
                Column(Modifier.weight(1f).padding(start = 10.dp)) {
                    Text(post.author, fontWeight = FontWeight.Bold)
                    Text("منذ قليل · ${post.audience}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                IconButton(onClick = {}) { Icon(Icons.Default.MoreHoriz, "المزيد") }
            }
            Text(post.text, style = MaterialTheme.typography.bodyLarge)
            post.imageUri?.let { uri ->
                AsyncImage(
                    model = uri,
                    contentDescription = "صورة مرفقة",
                    modifier = Modifier.fillMaxWidth().height(220.dp).clip(RoundedCornerShape(16.dp)),
                    contentScale = ContentScale.Crop
                )
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Favorite, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(17.dp))
                Text(" ${post.likes}", style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(1f))
                Text("تعليق", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            HorizontalDivider()
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                TextButton(onClick = { vm.toggleLike(post) }) { Icon(if (post.liked) Icons.Default.Favorite else Icons.Default.FavoriteBorder, null); Text("إعجاب") }
                TextButton(onClick = onComment) { Icon(Icons.Default.ChatBubbleOutline, null); Text("تعليق") }
                TextButton(onClick = { vm.toggleSave(post) }) { Icon(if (post.saved) Icons.Default.Bookmark else Icons.Default.BookmarkBorder, null); Text("حفظ") }
            }
        }
    }
}

@Composable
private fun FriendsScreen(vm: AppViewModel) {
    val friends = listOf("ليان أحمد", "عمر خالد", "سارة محمد", "مازن علي", "نور حسن")
    var acceptedRequests by remember { mutableStateOf(emptySet<String>()) }
    Column {
        TopBar("الأصدقاء والرسائل", Icons.Default.PersonAdd)
        LazyColumn(contentPadding = PaddingValues(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            item {
                SectionTitle("طلبات الصداقة · ${2 - acceptedRequests.size}")
                if ("ريم عبدالله" !in acceptedRequests) {
                    FriendRow("ريم عبدالله", "لديك صديق مشترك", "قبول", actionClick = { acceptedRequests = acceptedRequests + "ريم عبدالله" })
                }
            }
            if ("خالد سعيد" !in acceptedRequests) {
                item { FriendRow("خالد سعيد", "أرسل إليك طلب صداقة", "قبول", actionClick = { acceptedRequests = acceptedRequests + "خالد سعيد" }) }
            }
            item { SectionTitle("الأصدقاء") }
            items(friends) { FriendRow(it, "متصل الآن", "مراسلة", online = true, onClick = { vm.openChat(it) }) }
            item { SectionTitle("المحادثات الأخيرة") }
            items(friends.take(3)) { FriendRow(it, "آخر رسالة · منذ قليل", "فتح المحادثة", onClick = { vm.openChat(it) }) }
        }
    }
}

@Composable
private fun FriendRow(name: String, subtitle: String, action: String, online: Boolean = false, onClick: () -> Unit = {}, actionClick: (() -> Unit)? = null) {
    Card(shape = RoundedCornerShape(18.dp), modifier = Modifier.fillMaxWidth().clickable(onClick = onClick)) {
        Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            Box { Avatar(name.take(1)); if (online) Box(Modifier.align(Alignment.BottomEnd).size(12.dp).clip(CircleShape).background(Color(0xFF2E9D68))) }
            Column(Modifier.weight(1f).padding(horizontal = 12.dp)) { Text(name, fontWeight = FontWeight.SemiBold); Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant) }
            TextButton(onClick = actionClick ?: onClick) { Text(action) }
        }
    }
}

@Composable
private fun ChatScreen(name: String, vm: AppViewModel, onBack: () -> Unit, modifier: Modifier = Modifier) {
    var draft by remember { mutableStateOf("") }
    Column(modifier.fillMaxSize()) {
        Surface(tonalElevation = 2.dp) {
            Row(Modifier.fillMaxWidth().height(68.dp).padding(horizontal = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, "رجوع") }
                Avatar(name.take(1), 42)
                Column(Modifier.weight(1f).padding(horizontal = 10.dp)) {
                    Text(name, fontWeight = FontWeight.Bold)
                    Text("متصل الآن", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                }
                IconButton(onClick = {}) { Icon(Icons.Default.Call, "اتصال") }
            }
        }
        Column(Modifier.weight(1f).fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.Bottom) {
            vm.messages.forEachIndexed { index, message ->
                Row(Modifier.fillMaxWidth(), horizontalArrangement = if (index % 2 == 0) Arrangement.Start else Arrangement.End) {
                    Surface(
                        color = if (index % 2 == 0) MaterialTheme.colorScheme.surfaceVariant else MaterialTheme.colorScheme.primaryContainer,
                        shape = RoundedCornerShape(18.dp), modifier = Modifier.padding(vertical = 4.dp)
                    ) { Text(message, Modifier.padding(horizontal = 14.dp, vertical = 10.dp), color = if (index % 2 == 0) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onPrimaryContainer) }
                }
            }
        }
        Row(Modifier.fillMaxWidth().navigationBarsPadding().imePadding().padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
            TextField(
                value = draft, onValueChange = { draft = it }, modifier = Modifier.weight(1f),
                placeholder = { Text("اكتب رسالة...") }, shape = RoundedCornerShape(26.dp),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                colors = TextFieldDefaults.colors(unfocusedIndicatorColor = Color.Transparent, focusedIndicatorColor = Color.Transparent)
            )
            IconButton(onClick = { vm.addMessage(draft); draft = "" }, enabled = draft.isNotBlank()) { Icon(Icons.Default.Send, "إرسال", tint = MaterialTheme.colorScheme.primary) }
        }
    }
}

@Composable
private fun NotificationsScreen(vm: AppViewModel) {
    val notices = listOf("أعجب عمر خالد بمنشورك", "أرسلت ليان أحمد طلب صداقة", "تمت دعوتك إلى مجموعة محبو القراءة", "علّقت سارة محمد على منشورك")
    Column {
        TopBar("الإشعارات", Icons.Default.DoneAll, actionLabel = "قراءة الكل", action = vm::markAllRead)
        LazyColumn(contentPadding = PaddingValues(14.dp), verticalArrangement = Arrangement.spacedBy(9.dp)) {
            items(notices) { notice ->
                Card(shape = RoundedCornerShape(18.dp), colors = CardDefaults.cardColors(containerColor = if (!vm.readNotifications) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.surface)) {
                    Row(Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Notifications, null, tint = MaterialTheme.colorScheme.primary)
                        Text(notice, Modifier.weight(1f).padding(horizontal = 12.dp))
                        if (!vm.readNotifications) Box(Modifier.size(9.dp).clip(CircleShape).background(MaterialTheme.colorScheme.primary))
                    }
                }
            }
        }
    }
}

@Composable
private fun GroupsScreen(vm: AppViewModel) {
    val groups = listOf("محبو القراءة", "رحلات ومغامرات", "وصفات من مطبخنا", "التقنية للجميع")
    Column {
        TopBar("المجموعات", Icons.Default.Add)
        LazyColumn(contentPadding = PaddingValues(14.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            items(groups) { group ->
                Card(shape = RoundedCornerShape(20.dp), modifier = Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Avatar(group.take(1), 48)
                            Column(Modifier.weight(1f).padding(horizontal = 12.dp)) { Text(group, fontWeight = FontWeight.Bold); Text("مجموعة نشطة · منشورات جديدة", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant) }
                            FilledTonalButton(onClick = { vm.toggleGroup(group) }) { Text(if (group in vm.joinedGroups) "مغادرة" else "انضمام") }
                        }
                        if (group in vm.joinedGroups) {
                            HorizontalDivider()
                            Text("أحدث المنشورات", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                            Text("شارك أعضاء المجموعة أفكارًا جديدة اليوم. انضم إلى الحوار وشاركنا اهتماماتك.")
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ProfileScreen(vm: AppViewModel) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val snackbar = remember { SnackbarHostState() }
    val posts by vm.posts.collectAsState()
    var editDialog by remember { mutableStateOf(false) }
    var privacyDialog by remember { mutableStateOf(false) }
    var editedName by remember(vm.profileName) { mutableStateOf(vm.profileName) }
    val backupPicker = androidx.activity.compose.rememberLauncherForActivityResult(
        androidx.activity.result.contract.ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        if (uri != null) scope.launch {
            runCatching {
                val json = JSONArray().apply {
                    posts.forEach { post ->
                        put(JSONObject().apply {
                            put("id", post.id); put("author", post.author); put("text", post.text)
                            put("likes", post.likes); put("liked", post.liked); put("saved", post.saved)
                            put("audience", post.audience); put("imageUri", post.imageUri)
                            put("createdAt", post.createdAt)
                        })
                    }
                }.toString()
                withContext(Dispatchers.IO) {
                    context.contentResolver.openOutputStream(uri)?.use { it.write(json.toByteArray()) }
                        ?: error("تعذر فتح ملف النسخة الاحتياطية")
                }
            }.onSuccess { snackbar.showSnackbar("تم حفظ النسخة الاحتياطية") }
                .onFailure { snackbar.showSnackbar("تعذر حفظ النسخة الاحتياطية: ${it.localizedMessage}") }
        }
    }
    val restorePicker = androidx.activity.compose.rememberLauncherForActivityResult(
        androidx.activity.result.contract.ActivityResultContracts.GetContent()
    ) { uri ->
        if (uri != null) scope.launch {
            runCatching {
                val json = withContext(Dispatchers.IO) {
                    context.contentResolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() }
                        ?: error("تعذر قراءة ملف النسخة الاحتياطية")
                }
                val array = JSONArray(json)
                List(array.length()) { index ->
                    val item = array.getJSONObject(index)
                    PostEntity(
                        id = item.getLong("id"), author = item.getString("author"),
                        text = item.getString("text"), likes = item.optInt("likes"),
                        liked = item.optBoolean("liked"), saved = item.optBoolean("saved"),
                        audience = item.optString("audience", "الأصدقاء"),
                        imageUri = item.optString("imageUri").takeIf { it.isNotBlank() && it != "null" },
                        createdAt = item.optLong("createdAt")
                    )
                }
            }.onSuccess { restored ->
                vm.restorePosts(restored)
                snackbar.showSnackbar("تمت استعادة ${restored.size} منشور")
            }.onFailure { snackbar.showSnackbar("تعذرت استعادة النسخة: ${it.localizedMessage}") }
        }
    }
    Column {
        TopBar("الملف الشخصي", Icons.Default.Settings)
        LazyColumn(contentPadding = PaddingValues(14.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            item {
                Card(shape = RoundedCornerShape(22.dp), modifier = Modifier.fillMaxWidth()) {
                    Column(Modifier.fillMaxWidth().padding(22.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Avatar("ن", 76)
                        Text(vm.profileName, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                        Text("أحب مشاركة اللحظات الجميلة مع الأصدقاء", color = MaterialTheme.colorScheme.onSurfaceVariant)
                        OutlinedButton(onClick = { editedName = vm.profileName; editDialog = true }) { Icon(Icons.Default.Edit, null); Text("تعديل الملف الشخصي", Modifier.padding(start = 6.dp)) }
                    }
                }
            }
            item { SectionTitle("الإعدادات والخصوصية") }
            item {
                Card(shape = RoundedCornerShape(18.dp)) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                        Text("المظهر", fontWeight = FontWeight.SemiBold)
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            ThemeChoice.entries.forEach { choice ->
                                FilterChip(selected = vm.themeChoice == choice, onClick = { vm.setTheme(choice) }, label = { Text(when (choice) { ThemeChoice.System -> "النظام"; ThemeChoice.Light -> "فاتح"; ThemeChoice.Dark -> "داكن" }) })
                            }
                        }
                        Text("حجم النص · ${(vm.textScale * 100).toInt()}%", fontWeight = FontWeight.SemiBold)
                        Slider(value = vm.textScale, onValueChange = vm::updateTextScale, valueRange = .85f..1.25f)
                        HorizontalDivider()
                        SettingRow(Icons.Default.Lock, "الخصوصية", if (vm.friendsOnly) "منشوراتك للأصدقاء" else "منشوراتك عامة") { privacyDialog = true }
                        SettingRow(Icons.Default.Backup, "إنشاء نسخة احتياطية", "حفظ منشوراتك كملف JSON") { backupPicker.launch("nadim-backup.json") }
                        SettingRow(Icons.Default.SettingsBackupRestore, "استعادة نسخة احتياطية", "استعادة المنشورات من ملف JSON") { restorePicker.launch("application/json") }
                    }
                }
            }
        }
        SnackbarHost(snackbar)
    }
    if (editDialog) {
        AlertDialog(
            onDismissRequest = { editDialog = false },
            title = { Text("تعديل الملف الشخصي") },
            text = { OutlinedTextField(value = editedName, onValueChange = { editedName = it }, label = { Text("الاسم") }, singleLine = true) },
            confirmButton = { TextButton(onClick = { vm.updateProfileName(editedName.trim().ifBlank { vm.profileName }); editDialog = false }) { Text("حفظ") } },
            dismissButton = { TextButton(onClick = { editDialog = false }) { Text("إلغاء") } }
        )
    }
    if (privacyDialog) {
        AlertDialog(
            onDismissRequest = { privacyDialog = false },
            title = { Text("الخصوصية") },
            text = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("منشوراتي للأصدقاء فقط", fontWeight = FontWeight.Medium)
                        Text("تحكم بمن يمكنه رؤية منشوراتك", style = MaterialTheme.typography.bodySmall)
                    }
                    Switch(checked = vm.friendsOnly, onCheckedChange = vm::updateFriendsOnly)
                }
            },
            confirmButton = { TextButton(onClick = { privacyDialog = false }) { Text("تم") } }
        )
    }
}

@Composable
private fun BottomBar(selected: AppTab, onSelect: (AppTab) -> Unit) {
    NavigationBar(containerColor = MaterialTheme.colorScheme.surface) {
        val icons = listOf(Icons.Default.Home, Icons.Default.People, Icons.Default.Notifications, Icons.Default.Groups, Icons.Default.Person)
        AppTab.entries.forEachIndexed { index, tab ->
            NavigationBarItem(
                selected = selected == tab, onClick = { onSelect(tab) },
                icon = { Icon(icons[index], contentDescription = tab.title) },
                label = { Text(tab.title, fontSize = 9.sp, maxLines = 1) }
            )
        }
    }
}

@Composable
private fun TopBar(title: String, actionIcon: androidx.compose.ui.graphics.vector.ImageVector, actionLabel: String? = null, action: () -> Unit = {}) {
    Row(Modifier.fillMaxWidth().height(60.dp).padding(horizontal = 16.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(title, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
        if (actionLabel != null) TextButton(onClick = action) { Text(actionLabel) }
        else IconButton(onClick = action) { Icon(actionIcon, "إجراء") }
    }
}

@Composable
private fun Avatar(initial: String, size: Int = 48) {
    Box(Modifier.size(size.dp).clip(CircleShape).background(MaterialTheme.colorScheme.primaryContainer), contentAlignment = Alignment.Center) {
        Text(initial, color = MaterialTheme.colorScheme.onPrimaryContainer, fontWeight = FontWeight.Bold, fontSize = (size / 2.4f).sp)
    }
}

@Composable
private fun SectionTitle(title: String) {
    Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 8.dp, bottom = 2.dp))
}

@Composable
private fun SettingRow(icon: androidx.compose.ui.graphics.vector.ImageVector, title: String, subtitle: String, onClick: () -> Unit) {
    Row(Modifier.fillMaxWidth().clickable(onClick = onClick).padding(vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
        Icon(icon, null, tint = MaterialTheme.colorScheme.primary)
        Column(Modifier.padding(horizontal = 12.dp)) {
            Text(title, fontWeight = FontWeight.Medium)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}
