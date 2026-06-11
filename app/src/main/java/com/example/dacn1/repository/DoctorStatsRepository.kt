package com.example.dacn1.repository

import com.example.dacn1.model.DoctorStats
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await

class DoctorStatsRepository {

    private val db = FirebaseFirestore.getInstance()
    private val statsRef = db.collection("doctor_stats")

    suspend fun getStats(doctorId: String): DoctorStats? {
        return try {
            val doc = statsRef.document(doctorId).get().await()
            doc.toObject(DoctorStats::class.java)
        } catch (e: Exception) {
            null
        }
    }

    suspend fun createIfNotExists(doctorId: String) {
        val doc = statsRef.document(doctorId).get().await()

        if (!doc.exists()) {
            val newStats = DoctorStats(
                doctorId = doctorId
            )
            statsRef.document(doctorId).set(newStats).await()
        }
    }

    suspend fun updateRating(doctorId: String, newStar: Int) {
        val docRef = statsRef.document(doctorId)

        db.runTransaction { transaction ->

            val snapshot = transaction.get(docRef)

            val current = snapshot.toObject(DoctorStats::class.java)
                ?: DoctorStats(doctorId = doctorId)

            val totalReviews = current.totalReviews + 1

            val totalStar = (current.avgStar * current.totalReviews) + newStar

            val newAvg = totalStar / totalReviews

            val updated = current.copy(
                avgStar = newAvg,
                totalReviews = totalReviews
            )

            transaction.set(docRef, updated)

        }.await()
    }

    suspend fun updateField(
        doctorId: String,
        field: String,
        delta: Int
    ) {
        val docRef = statsRef.document(doctorId)

        db.runTransaction { transaction ->
            val snapshot = transaction.get(docRef)

            val current = snapshot.toObject(DoctorStats::class.java)
                ?: DoctorStats(doctorId = doctorId)

            val updated = when (field) {
                "appointment" -> current.copy(
                    totalAppointments = (current.totalAppointments + delta).coerceAtLeast(0)
                )
                "call" -> current.copy(
                    totalCalls = (current.totalCalls + delta).coerceAtLeast(0)
                )
                "consult" -> current.copy(
                    totalConsults = (current.totalConsults + delta).coerceAtLeast(0)
                )
                else -> current
            }

            transaction.set(docRef, updated)
        }.await()
    }
}