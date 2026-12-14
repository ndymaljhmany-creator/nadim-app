package com.nadim.social

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import androidx.room.withTransaction
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.security.KeyStore
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec
import android.util.Base64
import java.security.GeneralSecurityException
import java.security.SecureRandom
import javax.crypto.AEADBadTagException
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec
import javax.crypto.spec.SecretKeySpec

class NadimViewModel(application: Application) : AndroidViewModel(application) {
    private val database = NadimDatabase.get(application)
    private val dao = database.dao()
    private val preferences = application.getSharedPreferences("nadim_settings", Application.MODE_PRIVATE)

    val posts = dao.observePosts()
    val savedPosts = dao.observeSavedPosts()
    val notifications = dao.observeNotifications()
    val friends = dao.observeFriends()
    val groups = dao.observeGroups()
    val privateNotes = dao.observePrivateNotes().map { list ->
        list.map { it.copy(body = VaultCrypto.decrypt(it.body)) }
    }

    init {
        viewModelScope.launch {
            if (dao.allPosts().isEmpty()) {
                dao.putPost(
                    Post(
                        author = "نديم",
                        content = "مرحباً بكم في نديم؛ مساحة تواصل هادئة تجمع الأصدقاء.",
                        likes = 3
                    )
                )
                dao.putNotification(
                    ActivityNotification(title = "أهلاً بك في نديم", body = "ابدأ رحلتك الهادئة وشارك أول منشور.")
                )
                dao.putFriend(FriendEntry("سارة", "request", "أرسلت إليك طلب صداقة"))
                dao.putFriend(FriendEntry("عمر", "suggestion", "لديكما أصدقاء مشتركون"))
                val groupId = dao.putGroup(SocialGroup(name = "مساحة القراءة", description = "نشارك الكتب والأفكار"))
                dao.putGroupMember(GroupMember(groupId, "أنت"))
            }
        }
    }

    fun search(query: String): Flow<List<Post>> = dao.searchPosts(query)
    fun chat(peer: String): Flow<List<ChatMessage>> = dao.observeChat(peer)
    fun groupPosts(groupId: Long): Flow<List<GroupPost>> = dao.observeGroupPosts(groupId)
    fun groupMembers(groupId: Long): Flow<List<GroupMember>> = dao.observeGroupMembers(groupId)

    fun publish(content: String, privacy: String, imageUri: String?, editId: Long? = null) {
        viewModelScope.launch {
            if (editId == null) {
                dao.putPost(Post(author = "أنت", content = content, privacy = privacy, imageUri = imageUri))
            } else {
                val old = dao.allPosts().firstOrNull { it.id == editId } ?: return@launch
                dao.putPost(old.copy(content = content, privacy = privacy, imageUri = imageUri))
            }
        }
    }

    fun deletePost(post: Post) {
        viewModelScope.launch { dao.deleteOwnPost(post.id, post.author) }
    }

    fun toggleLike(post: Post) {
        viewModelScope.launch {
            dao.putPost(post.copy(liked = !post.liked, likes = (post.likes + if (post.liked) -1 else 1).coerceAtLeast(0)))
        }
    }

    fun toggleSaved(post: Post) {
        viewModelScope.launch { dao.putPost(post.copy(saved = !post.saved)) }
    }

    fun comments(postId: Long): Flow<List<PostComment>> = dao.observeComments(postId)

    fun comment(post: Post, content: String) {
        viewModelScope.launch {
            dao.addComment(PostComment(postId = post.id, author = "أنت", content = content))
            dao.putPost(post.copy(comments = post.comments + 1))
        }
    }

    fun notify(title: String, body: String) {
        viewModelScope.launch { dao.putNotification(ActivityNotification(title = title, body = body)) }
    }

    fun acceptRequest(friend: FriendEntry) {
        viewModelScope.launch { dao.putFriend(friend.copy(status = "friend", detail = "صديق")) }
    }

    fun declineRequest(friend: FriendEntry) {
        viewModelScope.launch { dao.removeFriend(friend.name) }
    }

    fun addFriend(friend: FriendEntry) {
        viewModelScope.launch { dao.putFriend(friend.copy(status = "friend", detail = "صديق")) }
    }

    fun sendMessage(peer: String, text: String) {
        viewModelScope.launch {
            dao.addMessage(ChatMessage(peer = peer, author = "أنت", body = text))
            dao.putNotification(ActivityNotification(title = "رسالة جديدة", body = "أرسلت رسالة إلى $peer"))
        }
    }

    fun markAllRead() {
        viewModelScope.launch { dao.markAllRead() }
    }

    fun createGroup(name: String, description: String) {
        viewModelScope.launch {
            val id = dao.putGroup(SocialGroup(name = name, description = description))
            dao.putGroupMember(GroupMember(id, "أنت"))
        }
    }

    fun joinGroup(group: SocialGroup) {
        viewModelScope.launch {
            dao.putGroup(group.copy(joined = !group.joined, members = (group.members + if (group.joined) -1 else 1).coerceAtLeast(0)))
            if (group.joined) dao.removeGroupMember(group.id, "أنت")
            else dao.putGroupMember(GroupMember(group.id, "أنت"))
        }
    }

    fun publishGroupPost(group: SocialGroup, content: String) {
        viewModelScope.launch {
            dao.addGroupPost(GroupPost(groupId = group.id, author = "أنت", content = content))
        }
    }

    suspend fun privateNotes(): List<PrivateNote> = dao.allPrivateNotes().map { it.copy(body = VaultCrypto.decrypt(it.body)) }

    fun addPrivateNote(text: String) {
        viewModelScope.launch { dao.addPrivateNote(PrivateNote(body = VaultCrypto.encrypt(text))) }
    }

    fun deletePrivateNote(id: Long) {
        viewModelScope.launch { dao.deletePrivateNote(id) }
    }

    suspend fun exportEncryptedBackup(password: String): String {
        val json = org.json.JSONObject()
        json.put("formatVersion", 1)
        json.put("posts", org.json.JSONArray().also { array ->
            dao.allPosts().forEach { p ->
                array.put(org.json.JSONObject().put("id", p.id).put("author", p.author)
                    .put("content", p.content).put("privacy", p.privacy).put("imageUri", p.imageUri)
                    .put("createdAt", p.createdAt).put("likes", p.likes).put("liked", p.liked)
                    .put("saved", p.saved).put("comments", p.comments))
            }
        })
        json.put("comments", org.json.JSONArray().also { array ->
            dao.allComments().forEach { c ->
                array.put(org.json.JSONObject().put("postId", c.postId).put("author", c.author)
                    .put("content", c.content).put("createdAt", c.createdAt))
            }
        })
        json.put("notifications", org.json.JSONArray().also { array ->
            dao.allNotifications().forEach { n ->
                array.put(org.json.JSONObject().put("title", n.title).put("body", n.body)
                    .put("createdAt", n.createdAt).put("read", n.read))
            }
        })
        json.put("friends", org.json.JSONArray().also { array ->
            dao.allFriends().forEach { f ->
                array.put(org.json.JSONObject().put("name", f.name).put("status", f.status).put("detail", f.detail))
            }
        })
        json.put("messages", org.json.JSONArray().also { array ->
            dao.allMessages().forEach { m ->
                array.put(org.json.JSONObject().put("peer", m.peer).put("author", m.author)
                    .put("body", m.body).put("createdAt", m.createdAt))
            }
        })
        json.put("groups", org.json.JSONArray().also { array ->
            dao.allGroups().forEach { g ->
                array.put(org.json.JSONObject().put("id", g.id).put("name", g.name)
                    .put("description", g.description).put("members", g.members).put("joined", g.joined))
            }
        })
        json.put("groupMembers", org.json.JSONArray().also { array ->
            dao.allGroupMembers().forEach { member ->
                array.put(org.json.JSONObject().put("groupId", member.groupId).put("name", member.name))
            }
        })
        json.put("groupPosts", org.json.JSONArray().also { array ->
            dao.allGroupPosts().forEach { p ->
                array.put(org.json.JSONObject().put("id", p.id).put("groupId", p.groupId).put("author", p.author)
                    .put("content", p.content).put("createdAt", p.createdAt))
            }
        })
        json.put("privateNotes", org.json.JSONArray().also { array ->
            dao.allPrivateNotes().forEach { note ->
                array.put(org.json.JSONObject().put("body", VaultCrypto.decrypt(note.body)).put("createdAt", note.createdAt))
            }
        })
        json.put("settings", org.json.JSONObject().apply {
            listOf(
                "display_name", "bio", "privacy", "visibility", "blocked", "theme",
                "notifications_enabled", "message_sound", "text_scale", "ringtone_uri"
            ).forEach { key ->
                when (key) {
                    "notifications_enabled", "message_sound" -> put(key, preferences.getBoolean(key, true))
                    "text_scale" -> put(key, preferences.getFloat(key, 1f).toDouble())
                    else -> preferences.getString(key, null)?.let { put(key, it) }
                }
            }
        })
        return withContext(Dispatchers.Default) { BackupCrypto.encrypt(json.toString(2), password) }
    }

    suspend fun restoreEncryptedBackup(content: String, password: String) {
        val payload = withContext(Dispatchers.Default) {
            BackupCrypto.decrypt(content, password)
        }
        restoreBackupPayload(payload)
    }

    suspend fun restoreLegacyBackup(content: String) {
        val legacy = org.json.JSONObject(content)
        require(legacy.optInt("formatVersion") == 1 && legacy.optString("format").isEmpty()) {
            "صيغة النسخة القديمة غير مدعومة."
        }
        restoreBackupPayload(content)
    }

    private suspend fun restoreBackupPayload(content: String) {
        val root = org.json.JSONObject(content)
        require(root.optInt("formatVersion") == 1) { "إصدار ملف النسخة الاحتياطية غير مدعوم." }
        val posts = buildList {
            val array = root.getJSONArray("posts")
            for (i in 0 until array.length()) {
                val o = array.getJSONObject(i)
                add(
                    Post(
                        id = o.optLong("id"),
                        author = o.getString("author"),
                        content = o.getString("content"),
                        privacy = o.optString("privacy", "عام"),
                        imageUri = o.optString("imageUri").takeIf(String::isNotEmpty),
                        createdAt = o.optLong("createdAt"),
                        likes = o.optInt("likes"),
                        liked = o.optBoolean("liked"),
                        saved = o.optBoolean("saved"),
                        comments = o.optInt("comments")
                    )
                )
            }
        }
        val comments = buildList {
            val array = root.optJSONArray("comments") ?: org.json.JSONArray()
            for (i in 0 until array.length()) array.getJSONObject(i).let {
                add(
                    PostComment(
                        postId = it.optLong("postId"),
                        author = it.getString("author"),
                        content = it.getString("content"),
                        createdAt = it.optLong("createdAt")
                    )
                )
            }
        }
        val friends = buildList {
            val array = root.optJSONArray("friends") ?: org.json.JSONArray()
            for (i in 0 until array.length()) array.getJSONObject(i).let {
                add(FriendEntry(it.getString("name"), it.getString("status"), it.optString("detail")))
            }
        }
        val messages = buildList {
            val array = root.optJSONArray("messages") ?: org.json.JSONArray()
            for (i in 0 until array.length()) array.getJSONObject(i).let {
                add(ChatMessage(peer = it.getString("peer"), author = it.getString("author"),
                    body = it.getString("body"), createdAt = it.optLong("createdAt")))
            }
        }
        val groups = buildList {
            val array = root.optJSONArray("groups") ?: org.json.JSONArray()
            for (i in 0 until array.length()) array.getJSONObject(i).let {
                add(SocialGroup(id = it.optLong("id"), name = it.getString("name"), description = it.optString("description"),
                    members = it.optInt("members", 1), joined = it.optBoolean("joined", true)))
            }
        }
        val groupMembers = buildList {
            val array = root.optJSONArray("groupMembers") ?: org.json.JSONArray()
            for (i in 0 until array.length()) array.getJSONObject(i).let {
                add(GroupMember(groupId = it.optLong("groupId"), name = it.getString("name")))
            }
        }
        val groupPosts = buildList {
            val array = root.optJSONArray("groupPosts") ?: org.json.JSONArray()
            for (i in 0 until array.length()) array.getJSONObject(i).let {
                add(GroupPost(id = it.optLong("id"), groupId = it.optLong("groupId"), author = it.getString("author"),
                    content = it.getString("content"), createdAt = it.optLong("createdAt")))
            }
        }
        val privateNotes = buildList {
            val array = root.optJSONArray("privateNotes") ?: org.json.JSONArray()
            for (i in 0 until array.length()) array.getJSONObject(i).let {
                add(PrivateNote(body = VaultCrypto.encrypt(it.getString("body")), createdAt = it.optLong("createdAt")))
            }
        }
        val notes = buildList {
            val array = root.optJSONArray("notifications") ?: org.json.JSONArray()
            for (i in 0 until array.length()) array.getJSONObject(i).let {
                add(ActivityNotification(title = it.getString("title"), body = it.getString("body"),
                    createdAt = it.optLong("createdAt"), read = it.optBoolean("read")))
            }
        }
        val settings = root.optJSONObject("settings")
        database.withTransaction {
            dao.clearPosts()
            dao.clearComments()
            dao.clearFriends()
            dao.clearNotifications()
            dao.clearMessages()
            dao.clearGroups()
            dao.clearGroupPosts()
            dao.clearGroupMembers()
            dao.clearPrivateNotes()
            dao.insertPosts(posts)
            dao.insertComments(comments)
            dao.insertFriends(friends)
            dao.insertNotifications(notes)
            dao.insertMessages(messages)
            dao.insertGroups(groups)
            dao.insertGroupMembers(groupMembers)
            dao.insertGroupPosts(groupPosts)
            dao.insertPrivateNotes(privateNotes)
            settings?.let { values ->
                values.keys().forEach { key ->
                    when (key) {
                        "notifications_enabled", "message_sound" ->
                            preferences.edit().putBoolean(key, values.optBoolean(key)).apply()
                        "text_scale" ->
                            preferences.edit().putFloat(key, values.optDouble(key, 1.0).toFloat()).apply()
                        "vault_pin_hash" -> Unit
                        else -> values.optString(key).takeIf(String::isNotEmpty)?.let {
                            preferences.edit().putString(key, it).apply()
                        }
                    }
                }
            }
        }
    }
}

private object BackupCrypto {
    private const val FORMAT = "nadim-encrypted-backup"
    private const val VERSION = 1
    private const val ITERATIONS = 600_000
    private const val KEY_SIZE_BITS = 256
    private const val SALT_SIZE_BYTES = 16
    private const val IV_SIZE_BYTES = 12

    fun encrypt(plaintext: String, password: String): String {
        require(password.length >= 8) { "كلمة مرور النسخة يجب ألا تقل عن 8 أحرف." }
        val salt = ByteArray(SALT_SIZE_BYTES).also(SecureRandom()::nextBytes)
        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        cipher.init(Cipher.ENCRYPT_MODE, deriveKey(password, salt))
        val ciphertext = cipher.doFinal(plaintext.toByteArray(Charsets.UTF_8))
        return org.json.JSONObject()
            .put("format", FORMAT)
            .put("version", VERSION)
            .put("kdf", "PBKDF2WithHmacSHA256")
            .put("iterations", ITERATIONS)
            .put("salt", Base64.encodeToString(salt, Base64.NO_WRAP))
            .put("iv", Base64.encodeToString(cipher.iv, Base64.NO_WRAP))
            .put("ciphertext", Base64.encodeToString(ciphertext, Base64.NO_WRAP))
            .toString(2)
    }

    fun decrypt(envelopeJson: String, password: String): String {
        require(password.length >= 8) { "كلمة المرور غير صحيحة." }
        val envelope = org.json.JSONObject(envelopeJson)
        require(envelope.optString("format") == FORMAT && envelope.optInt("version") == VERSION) {
            "صيغة النسخة الاحتياطية غير مدعومة."
        }
        require(envelope.optString("kdf") == "PBKDF2WithHmacSHA256" &&
            envelope.optInt("iterations") == ITERATIONS
        ) { "إعدادات تشفير النسخة الاحتياطية غير مدعومة." }

        val salt = Base64.decode(envelope.getString("salt"), Base64.NO_WRAP)
        val iv = Base64.decode(envelope.getString("iv"), Base64.NO_WRAP)
        val ciphertext = Base64.decode(envelope.getString("ciphertext"), Base64.NO_WRAP)
        require(salt.size == SALT_SIZE_BYTES && iv.size == IV_SIZE_BYTES && ciphertext.size >= 16) {
            "ملف النسخة الاحتياطية تالف."
        }

        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        cipher.init(Cipher.DECRYPT_MODE, deriveKey(password, salt), javax.crypto.spec.GCMParameterSpec(128, iv))
        return try {
            cipher.doFinal(ciphertext).toString(Charsets.UTF_8)
        } catch (e: AEADBadTagException) {
            throw IllegalArgumentException("كلمة مرور النسخة غير صحيحة أو الملف تالف.", e)
        }
    }

    @Throws(GeneralSecurityException::class)
    private fun deriveKey(password: String, salt: ByteArray): SecretKeySpec {
        val spec = PBEKeySpec(password.toCharArray(), salt, ITERATIONS, KEY_SIZE_BITS)
        val keyBytes = try {
            SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).encoded
        } finally {
            spec.clearPassword()
        }
        return SecretKeySpec(keyBytes, "AES")
    }
}

private object VaultCrypto {
    private const val ALIAS = "nadim_private_vault"
    private fun key(): SecretKey {
        val store = KeyStore.getInstance("AndroidKeyStore").apply { load(null) }
        (store.getKey(ALIAS, null) as? SecretKey)?.let { return it }
        val generator = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, "AndroidKeyStore")
        generator.init(
            KeyGenParameterSpec.Builder(
                ALIAS,
                KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT
            ).setBlockModes(KeyProperties.BLOCK_MODE_GCM)
                .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
                .setRandomizedEncryptionRequired(true)
                .build()
        )
        return generator.generateKey()
    }

    fun encrypt(value: String): String {
        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        cipher.init(Cipher.ENCRYPT_MODE, key())
        val encrypted = cipher.doFinal(value.toByteArray(Charsets.UTF_8))
        return Base64.encodeToString(cipher.iv, Base64.NO_WRAP) + ":" +
            Base64.encodeToString(encrypted, Base64.NO_WRAP)
    }

    fun decrypt(value: String): String {
        val pieces = value.split(":", limit = 2)
        require(pieces.size == 2) { "ملاحظة الخزنة تالفة." }
        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        cipher.init(Cipher.DECRYPT_MODE, key(), GCMParameterSpec(128, Base64.decode(pieces[0], Base64.NO_WRAP)))
        return cipher.doFinal(Base64.decode(pieces[1], Base64.NO_WRAP)).toString(Charsets.UTF_8)
    }
}
