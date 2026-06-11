package com.example.dacn1.repository

import android.net.Uri
import com.cloudinary.android.MediaManager
import com.cloudinary.android.callback.UploadCallback
import com.example.dacn1.model.QuestionForumModel
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import kotlinx.coroutines.tasks.await
import java.text.Normalizer

class QuestionRepository {

    private val db = FirebaseFirestore.getInstance()
    private val collection = db.collection("questions")

    // --- CÁC HÀM CƠ BẢN CỦA TÀI ---

    suspend fun create(question: QuestionForumModel): Boolean {
        return try {
            val docRef = collection.document()
            question.id = docRef.id
            question.createdAt = System.currentTimeMillis()

            docRef.set(question).await()
            true
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }

    suspend fun getAll(): List<QuestionForumModel> {
        return try {
            val snapshot = collection
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .get()
                .await()

            snapshot.toObjects(QuestionForumModel::class.java)
        } catch (e: Exception) {
            e.printStackTrace()
            emptyList()
        }
    }

    suspend fun getById(id: String): QuestionForumModel? {
        return try {
            val snapshot = collection
                .document(id)
                .get()
                .await()

            snapshot.toObject(QuestionForumModel::class.java)
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    suspend fun getByUser(userId: String): List<QuestionForumModel> {
        return try {
            val snapshot = collection
                .whereEqualTo("userId", userId)
                .get()
                .await()

            snapshot.toObjects(QuestionForumModel::class.java)
        } catch (e: Exception) {
            emptyList()
        }
    }

    suspend fun getByDoctor(doctorId: String): List<QuestionForumModel> {
        return try {
            val snapshot = collection
                .whereEqualTo("doctorId", doctorId)
                .get()
                .await()

            snapshot.toObjects(QuestionForumModel::class.java)
        } catch (e: Exception) {
            emptyList()
        }
    }

    suspend fun answerQuestion(
        questionId: String,
        doctorId: String,
        doctorName: String,
        doctorAvatar: String
    ): Boolean {
        return try {
            collection
                .document(questionId)
                .update(
                    mapOf(
                        "doctorId" to doctorId,
                        "doctorName" to doctorName,
                        "doctorAvatar" to doctorAvatar
                    )
                )
                .await()

            true
        } catch (e: Exception) {
            false
        }
    }

    fun uploadImageToCloudinary(
        uri: Uri,
        onSuccess: (String) -> Unit,
        onError: (String) -> Unit
    ) {
        MediaManager.get().upload(uri)
            .callback(object : UploadCallback {
                override fun onStart(requestId: String?) {}
                override fun onProgress(requestId: String?, bytes: Long, totalBytes: Long) {}

                override fun onSuccess(requestId: String?, resultData: MutableMap<Any?, Any?>?) {
                    val url = resultData?.get("secure_url").toString()
                    onSuccess(url)
                }

                override fun onError(requestId: String?, error: com.cloudinary.android.callback.ErrorInfo?) {
                    onError(error?.description ?: "Upload lỗi")
                }

                override fun onReschedule(requestId: String?, error: com.cloudinary.android.callback.ErrorInfo?) {}
            })
            .dispatch()
    }

    private fun String.removeVietnameseAccents(): String {
        val temp = Normalizer.normalize(this, Normalizer.Form.NFD)
        return temp.replace("\\p{InCombiningDiacriticalMarks}+".toRegex(), "")
    }

    suspend fun searchQuestions(query: String): List<QuestionForumModel> {
        return try {
            val snapshot = collection
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .get()
                .await()

            val allQuestions = snapshot.toObjects(QuestionForumModel::class.java)

            if (query.isBlank()) return allQuestions

            val normalizedQuery = query.lowercase().removeVietnameseAccents()

            allQuestions.filter { question ->
                val title = question.title.orEmpty().lowercase().removeVietnameseAccents()
                val content = question.description.orEmpty().lowercase().removeVietnameseAccents()
                val doctorName = question.doctorName.orEmpty().lowercase().removeVietnameseAccents()

                title.contains(normalizedQuery) ||
                        content.contains(normalizedQuery) ||
                        doctorName.contains(normalizedQuery)
            }
        } catch (e: Exception) {
            e.printStackTrace()
            emptyList()
        }
    }

    // --- HỆ THỐNG LIKE & COMMENT NÂNG CẤP (KHÔNG LAG) ---


    suspend fun handleToggleLike(questionId: String, userId: String): Boolean {
        val questionRef = collection.document(questionId)
        val likeDocRef = questionRef.collection("Likes").document(userId)

        return try {
            db.runTransaction { transaction ->
                val likeSnapshot = transaction.get(likeDocRef)

                if (likeSnapshot.exists()) {
                    // 1. Nếu đã tồn tại -> Bỏ like
                    transaction.delete(likeDocRef)
                    // 2. Giảm counter ở document chính
                    transaction.update(questionRef, "countLike", FieldValue.increment(-1))
                } else {
                    // 1. Nếu chưa tồn tại -> Like
                    transaction.set(likeDocRef, mapOf("timestamp" to System.currentTimeMillis()))
                    // 2. Tăng counter ở document chính
                    transaction.update(questionRef, "countLike", FieldValue.increment(1))
                }
            }.await()
            true
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }


    suspend fun checkIsLiked(questionId: String, userId: String): Boolean {
        return try {
            collection.document(questionId)
                .collection("Likes").document(userId)
                .get()
                .await()
                .exists()
        } catch (e: Exception) {
            false
        }
    }

    suspend fun updateCommentCount(questionId: String, increment: Long = 1): Boolean {
        return try {
            collection.document(questionId)
                .update("countComment", FieldValue.increment(increment))
                .await()
            true
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }
}