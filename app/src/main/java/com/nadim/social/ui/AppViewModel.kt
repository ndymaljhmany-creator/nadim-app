package com.nadim.social.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.nadim.social.data.PostEntity
import com.nadim.social.data.SocialDatabase
import com.nadim.social.data.SocialRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class AppTab(val title: String) {
    Home("الرئيسية"), Friends("الأصدقاء"), Notifications("الإشعارات"),
    Groups("المجموعات"), Profile("الملف الشخصي")
}

enum class ThemeChoice { System, Light, Dark }

class AppViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = SocialRepository(SocialDatabase.get(application).postDao())

    val posts = repository.posts.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())
    var selectedTab by mutableStateOf(AppTab.Home)
        private set
    var activeChat by mutableStateOf<String?>(null)
        private set
    var themeChoice by mutableStateOf(ThemeChoice.System)
        private set
    var textScale by mutableStateOf(1f)
        private set
    var joinedGroups by mutableStateOf(setOf("محبو القراءة", "رحلات ومغامرات"))
        private set
    var readNotifications by mutableStateOf(false)
        private set
    var profileName by mutableStateOf("نديم")
        private set
    var friendsOnly by mutableStateOf(true)
        private set
    var messages by mutableStateOf(listOf("مرحبًا! كيف حالك؟", "أهلًا، أنا بخير الحمد لله 😊"))
        private set
    var comments by mutableStateOf<Map<Long, List<String>>>(emptyMap())
        private set

    init {
        viewModelScope.launch { repository.seedIfEmpty() }
    }

    fun selectTab(tab: AppTab) { selectedTab = tab }
    fun openChat(name: String) { activeChat = name }
    fun closeChat() { activeChat = null }
    fun setTheme(choice: ThemeChoice) { themeChoice = choice }
    fun updateTextScale(scale: Float) { textScale = scale }
    fun markAllRead() { readNotifications = true }
    fun updateProfileName(name: String) { profileName = name }
    fun updateFriendsOnly(value: Boolean) { friendsOnly = value }
    fun toggleGroup(name: String) {
        joinedGroups = if (name in joinedGroups) joinedGroups - name else joinedGroups + name
    }
    fun addMessage(text: String) { if (text.isNotBlank()) messages = messages + text }
    fun addComment(postId: Long, text: String) {
        if (text.isNotBlank()) comments = comments + (postId to (comments[postId].orEmpty() + text))
    }
    fun addPost(text: String, audience: String, imageUri: String?) {
        if (text.isNotBlank() || imageUri != null) {
            viewModelScope.launch { repository.addPost(text, audience, imageUri) }
        }
    }
    fun toggleLike(post: PostEntity) { viewModelScope.launch { repository.toggleLike(post) } }
    fun toggleSave(post: PostEntity) { viewModelScope.launch { repository.toggleSave(post) } }
    suspend fun restorePosts(restored: List<PostEntity>) = repository.restorePosts(restored)
}
