package com.example.dacn1.repository.ClientRepo

import com.example.dacn1.model.DoctorSchedule
import com.example.dacn1.model.DoctorSlot
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import kotlin.collections.get

class GetScheduleDoctorRepo {
    private val db = FirebaseFirestore.getInstance()
    private val scheduleRef = db.collection("Schedule_doctor")
    private val slotRef = db.collection("slots")

    suspend fun getSchedulesByDoctor(doctorId: String): List<DoctorSchedule> {
        return try {
            val snapshot = scheduleRef
                .whereEqualTo("idDoctor", doctorId)
                .get()
                .await()

            val orderMap = mapOf(
                "T2" to 1,
                "T3" to 2,
                "T4" to 3,
                "T5" to 4,
                "T6" to 5,
                "T7" to 6,
                "CN" to 7
            )

            snapshot.toObjects(DoctorSchedule::class.java)
                .sortedBy { orderMap[it.dayOfWeek] ?: 99 }

        } catch (e: Exception) {
            e.printStackTrace()
            emptyList()
        }
    }

    suspend fun getSlotsBySchedule(scheduleId: String): List<DoctorSlot> {
        return try {
            val snapshot = slotRef
                .whereEqualTo("idSchedule", scheduleId)
                .get()
                .await()

            val formatter = DateTimeFormatter.ofPattern("HH:mm")

            snapshot.toObjects(DoctorSlot::class.java)
                .sortedBy {
                    try {
                        LocalTime.parse(it.startTime, formatter)
                    } catch (e: Exception) {
                        LocalTime.MIN
                    }
                }

        } catch (e: Exception) {
            e.printStackTrace()
            emptyList()
        }
    }

    suspend fun updateSlotStatus(
        slotId: String,
        newStatus: String
    ): Boolean {
        return try {

            slotRef.document(slotId)
                .update("status", newStatus)
                .await()

            true

        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }

    suspend fun getSlotById(slotId: String): DoctorSlot? {
        return try {
            val doc = slotRef.document(slotId).get().await()

            if (doc.exists()) {
                doc.toObject(DoctorSlot::class.java)?.apply {
                    idSlot = doc.id
                }
            } else {
                null
            }

        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }


}