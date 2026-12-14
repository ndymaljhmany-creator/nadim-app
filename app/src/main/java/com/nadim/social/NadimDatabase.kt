package com.nadim.social

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "posts")
data class Post(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val author: String,
    val content: String,
    val privacy: String = "عام",
    val imageUri: String? = null,
    val createdAt: Long = System.currentTimeMillis(),
    val likes: Int = 0,
    val liked: Boolean = false,
    val saved: Boolean = false,
    val comments: Int = 0
)

@Entity(tableName = "comments")
data class PostComment(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val postId: Long,
    val author: String,
    val content: String,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "activity_notifications")
data class ActivityNotification(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val body: String,
    val createdAt: Long = System.currentTimeMillis(),
    val read: Boolean = false
)

@Entity(tableName = "friends")
data class FriendEntry(
    @PrimaryKey val name: String,
    val status: String,
    val detail: String = ""
)

@Entity(tableName = "chat_messages")
data class ChatMessage(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val peer: String,
    val author: String,
    val body: String,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "social_groups")
data class SocialGroup(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val description: String,
    val members: Int = 1,
    val joined: Boolean = true
)

@Entity(tableName = "group_members", primaryKeys = ["groupId", "name"])
data class GroupMember(val groupId: Long, val name: String)

@Entity(tableName = "group_posts")
data class GroupPost(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val groupId: Long,
    val author: String,
    val content: String,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "private_notes")
data class PrivateNote(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val body: String,
    val createdAt: Long = System.currentTimeMillis()
)

@Dao
interface NadimDao {
    @Query("SELECT * FROM posts ORDER BY createdAt DESC")
    fun observePosts(): Flow<List<Post>>

    @Query("SELECT * FROM posts WHERE saved = 1 ORDER BY createdAt DESC")
    fun observeSavedPosts(): Flow<List<Post>>

    @Query("SELECT * FROM posts WHERE content LIKE '%' || :query || '%' ORDER BY createdAt DESC")
    fun searchPosts(query: String): Flow<List<Post>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun putPost(post: Post): Long

    @Query("DELETE FROM posts WHERE id = :id AND author = :author")
    suspend fun deleteOwnPost(id: Long, author: String)

    @Query("SELECT * FROM comments WHERE postId = :postId ORDER BY createdAt")
    fun observeComments(postId: Long): Flow<List<PostComment>>

    @Query("SELECT * FROM comments ORDER BY createdAt")
    suspend fun allComments(): List<PostComment>

    @Insert
    suspend fun addComment(comment: PostComment)

    @Query("SELECT * FROM activity_notifications ORDER BY createdAt DESC")
    fun observeNotifications(): Flow<List<ActivityNotification>>

    @Query("UPDATE activity_notifications SET `read` = 1")
    suspend fun markAllRead()

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun putNotification(notification: ActivityNotification)

    @Query("SELECT * FROM friends ORDER BY status, name")
    fun observeFriends(): Flow<List<FriendEntry>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun putFriend(friend: FriendEntry)

    @Query("DELETE FROM friends WHERE name = :name")
    suspend fun removeFriend(name: String)

    @Query("SELECT * FROM chat_messages WHERE peer = :peer ORDER BY createdAt")
    fun observeChat(peer: String): Flow<List<ChatMessage>>

    @Insert
    suspend fun addMessage(message: ChatMessage)

    @Query("SELECT * FROM social_groups ORDER BY name")
    fun observeGroups(): Flow<List<SocialGroup>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun putGroup(group: SocialGroup): Long

    @Query("SELECT * FROM group_members WHERE groupId = :groupId ORDER BY name")
    fun observeGroupMembers(groupId: Long): Flow<List<GroupMember>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun putGroupMember(member: GroupMember)

    @Query("DELETE FROM group_members WHERE groupId = :groupId AND name = :name")
    suspend fun removeGroupMember(groupId: Long, name: String)

    @Query("SELECT * FROM group_posts WHERE groupId = :groupId ORDER BY createdAt DESC")
    fun observeGroupPosts(groupId: Long): Flow<List<GroupPost>>

    @Insert
    suspend fun addGroupPost(post: GroupPost)

    @Query("SELECT * FROM private_notes ORDER BY createdAt DESC")
    suspend fun allPrivateNotes(): List<PrivateNote>

    @Query("SELECT * FROM private_notes ORDER BY createdAt DESC")
    fun observePrivateNotes(): Flow<List<PrivateNote>>

    @Insert
    suspend fun addPrivateNote(note: PrivateNote)

    @Query("DELETE FROM private_notes WHERE id = :id")
    suspend fun deletePrivateNote(id: Long)

    @Query("DELETE FROM private_notes")
    suspend fun clearPrivateNotes()

    @Insert
    suspend fun insertPrivateNotes(items: List<PrivateNote>)

    @Query("SELECT * FROM posts ORDER BY createdAt DESC")
    suspend fun allPosts(): List<Post>

    @Query("SELECT * FROM activity_notifications ORDER BY createdAt DESC")
    suspend fun allNotifications(): List<ActivityNotification>

    @Query("SELECT * FROM friends ORDER BY name")
    suspend fun allFriends(): List<FriendEntry>

    @Query("SELECT * FROM chat_messages ORDER BY createdAt")
    suspend fun allMessages(): List<ChatMessage>

    @Query("SELECT * FROM social_groups ORDER BY id")
    suspend fun allGroups(): List<SocialGroup>

    @Query("SELECT * FROM group_posts ORDER BY id")
    suspend fun allGroupPosts(): List<GroupPost>

    @Query("SELECT * FROM group_members ORDER BY groupId, name")
    suspend fun allGroupMembers(): List<GroupMember>

    @Query("DELETE FROM posts")
    suspend fun clearPosts()

    @Query("DELETE FROM comments")
    suspend fun clearComments()

    @Query("DELETE FROM activity_notifications")
    suspend fun clearNotifications()

    @Query("DELETE FROM friends")
    suspend fun clearFriends()

    @Query("DELETE FROM chat_messages")
    suspend fun clearMessages()

    @Query("DELETE FROM social_groups")
    suspend fun clearGroups()

    @Query("DELETE FROM group_posts")
    suspend fun clearGroupPosts()

    @Query("DELETE FROM group_members")
    suspend fun clearGroupMembers()

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPosts(items: List<Post>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertComments(items: List<PostComment>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNotifications(items: List<ActivityNotification>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFriends(items: List<FriendEntry>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMessages(items: List<ChatMessage>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertGroups(items: List<SocialGroup>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertGroupMembers(items: List<GroupMember>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertGroupPosts(items: List<GroupPost>)
}

@Database(
    entities = [
        Post::class, PostComment::class, ActivityNotification::class, FriendEntry::class,
        ChatMessage::class, SocialGroup::class, GroupMember::class, GroupPost::class, PrivateNote::class
    ],
    version = 1,
    exportSchema = false
)
abstract class NadimDatabase : RoomDatabase() {
    abstract fun dao(): NadimDao

    companion object {
        @Volatile private var instance: NadimDatabase? = null

        fun get(context: Context): NadimDatabase = instance ?: synchronized(this) {
            instance ?: Room.databaseBuilder(
                context.applicationContext,
                NadimDatabase::class.java,
                "nadim.db"
            ).build().also { instance = it }
        }
    }
}
