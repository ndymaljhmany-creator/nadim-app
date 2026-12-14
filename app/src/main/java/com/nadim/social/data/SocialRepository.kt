package com.nadim.social.data

import kotlinx.coroutines.flow.Flow

class SocialRepository(private val dao: PostDao) {
    val posts: Flow<List<PostEntity>> = dao.observePosts()

    suspend fun addPost(
        text: String,
        audience: String,
        imageUri: String?,
        author: String = "نديم"
    ): PostEntity =
        PostEntity(id = System.currentTimeMillis(), author = author, text = text, audience = audience, imageUri = imageUri)
            .also { dao.upsert(it) }

    suspend fun toggleLike(post: PostEntity) {
        dao.upsert(post.copy(liked = !post.liked, likes = post.likes + if (post.liked) -1 else 1))
    }

    suspend fun toggleSave(post: PostEntity) {
        dao.upsert(post.copy(saved = !post.saved))
    }

    suspend fun seedIfEmpty() {
        if (dao.postCount() == 0) {
            dao.upsertAll(
                listOf(
                    PostEntity(1, "ليان أحمد", "صباح الخير يا أصدقاء ☀️ يوم جميل يبدأ بفنجان قهوة وابتسامة.", 24),
                    PostEntity(2, "عمر خالد", "استمتعوا بأجمل لحظات عطلة نهاية الأسبوع 🌿", 18),
                    PostEntity(3, "سارة محمد", "قرأت اليوم اقتباسًا جميلًا: الأشياء البسيطة تصنع أجمل الذكريات.", 32)
                )
            )
        }
    }

    suspend fun restorePosts(restored: List<PostEntity>) {
        dao.deleteAll()
        dao.upsertAll(restored)
    }
}
