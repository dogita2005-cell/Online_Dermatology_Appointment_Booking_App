package com.example.dacn1.repository

import com.example.dacn1.model.CommentModel
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await

class CommentRepository {

    private val db = FirebaseFirestore.getInstance()

    suspend fun getComments(questionId: String): List<CommentModel> {
        return try {
            val snapshot = db.collection("questions")
                .document(questionId)
                .collection("Comments")
                .orderBy("createdAt")
                .get()
                .await()

            snapshot.toObjects(CommentModel::class.java)

        } catch (e: Exception) {
            emptyList()
        }
    }

    // 🔥 Thêm comment
    suspend fun addComment(questionId: String, comment: CommentModel): Boolean {
        return try {
            val commentRef = db.collection("questions")
                .document(questionId)
                .collection("Comments")
                .document()

            comment.id = commentRef.id
            comment.questionId = questionId
            comment.createdAt = System.currentTimeMillis()

            commentRef.set(comment).await()

            true
        } catch (e: Exception) {
            false
        }
    }

    // 🔥 Xoá comment
    suspend fun deleteComment(questionId: String, commentId: String): Boolean {
        return try {
            db.collection("questions")
                .document(questionId)
                .collection("Comments")
                .document(commentId)
                .delete()
                .await()

            true
        } catch (e: Exception) {
            false
        }
    }

    suspend fun updateComment(
        questionId: String,
        commentId: String,
        newContent: String
    ): Boolean {
        return try {
            db.collection("questions")
                .document(questionId)
                .collection("Comments")
                .document(commentId)
                .update("content", newContent)
                .await()

            true
        } catch (e: Exception) {
            false
        }
    }
}