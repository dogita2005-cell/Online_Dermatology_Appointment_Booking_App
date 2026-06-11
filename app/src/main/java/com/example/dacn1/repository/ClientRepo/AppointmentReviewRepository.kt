package com.example.dacn1.repository.ClientRepo

import com.example.dacn1.model.AppointmentReview
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import kotlinx.coroutines.tasks.await

class AppointmentReviewRepository {

    private val db = FirebaseFirestore.getInstance()
    private val auth = FirebaseAuth.getInstance()

    private val reviewRef = db.collection("appointment_reviews")
    private val userRef = db.collection("Users")

    suspend fun addOrUpdateReview(
        appointmentId: String,
        doctorId: String,
        star: Int,
        comment: String
    ): Boolean {
        return try {
            val userId = auth.currentUser?.uid ?: return false

            val userDoc = userRef.document(userId).get().await()
            val userName = userDoc.getString("name") ?: "Unknown"

            val review = AppointmentReview(
                appointmentId = appointmentId,
                doctorId = doctorId,
                userId = userId,
                userName = userName,
                star = star,
                comment = comment,
                createdAt = System.currentTimeMillis()
            )

            reviewRef
                .document(appointmentId)
                .set(review)
                .await()

            true
        } catch (e: Exception) {
            false
        }
    }

    suspend fun getReviewsByDoctor(doctorId: String): List<AppointmentReview> {
        return try {
            val result = reviewRef
                .whereEqualTo("doctorId", doctorId)
                .get()
                .await()

            result.toObjects(AppointmentReview::class.java)
        } catch (e: Exception) {
            emptyList()
        }
    }
}