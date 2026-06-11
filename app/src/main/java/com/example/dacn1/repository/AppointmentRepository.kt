package com.example.dacn1.repository

import com.example.dacn1.model.AppointmentModel
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await
import java.text.SimpleDateFormat
import java.util.*

class AppointmentRepository {
    private val db = FirebaseFirestore.getInstance()
    private val collection = db.collection("appointments")

    // 🔥 Hàm hỗ trợ lấy ngày hiện tại dd/MM/yyyy
    private fun getCurrentDateDisplay(): String {
        val sdf = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
        return sdf.format(Date())
    }

    suspend fun createAppointment(appointment: AppointmentModel): Boolean {
        return try {
            val uid = FirebaseAuth.getInstance().currentUser?.uid ?: return false

            val docRef = collection.document()

            // 🔥 TỰ ĐỘNG CẬP NHẬT: Gán ID, UserId, Status, Timestamp và DateDisplay
            val newAppointment = appointment.copy(
                id = docRef.id,
                userId = uid,
                status = "Chờ duyệt",
                timestamp = System.currentTimeMillis(), // Lưu để sắp xếp ca mới nhất
                dateDisplay = getCurrentDateDisplay()   // Lưu để lọc doanh thu theo ngày: "08/05/2026"
            )

            docRef.set(newAppointment).await()
            true
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }

    suspend fun updateStatus(id: String, status: String): Boolean {
        return try {
            collection.document(id)
                .update("status", status)
                .await()
            true
        } catch (e: Exception) {
            false
        }
    }

    suspend fun getAppointmentsByDoctorAndStatus(
        status: String
    ): List<AppointmentModel> {
        val uid = FirebaseAuth.getInstance().currentUser?.uid ?: return emptyList()
        return try {
            val snapshot = collection
                .whereEqualTo("doctorId", uid)
                .whereEqualTo("status", status)
                .get()
                .await()

            // Chuyển sang object và sắp xếp theo thời gian mới nhất
            snapshot.toObjects(AppointmentModel::class.java)
                .sortedByDescending { it.timestamp }
        } catch (e: Exception) {
            emptyList()
        }
    }

    suspend fun getAppointmentsByUserAndStatus(status: String): List<AppointmentModel> {
        return try {
            val uid = FirebaseAuth.getInstance().currentUser?.uid ?: return emptyList()

            val snapshot = collection
                .whereEqualTo("userId", uid)
                .whereEqualTo("status", status)
                .get()
                .await()

            snapshot.toObjects(AppointmentModel::class.java)
                .sortedByDescending { it.timestamp }
        } catch (e: Exception) {
            emptyList()
        }
    }
}