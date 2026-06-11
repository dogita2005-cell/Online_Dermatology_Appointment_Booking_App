package com.example.dacn1.repository.DoctorRepo

import com.example.dacn1.model.DoctorSchedule
import com.example.dacn1.model.DoctorSlot
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await
import java.time.LocalTime
import java.time.format.DateTimeFormatter

class ScheduleDoctorRepo {

    private val db = FirebaseFirestore.getInstance()
    private val scheduleRef = db.collection("Schedule_doctor")
    private val slotRef = db.collection("slots")

    // =========================
    // ADD SCHEDULE
    // =========================
    suspend fun addSchedule(schedule: DoctorSchedule): Boolean {
        return try {
            val idDoctor = schedule.idDoctor ?: return false
            val dayOfWeek = schedule.dayOfWeek ?: return false
            val startTime = schedule.startTime ?: return false
            val endTime = schedule.endTime ?: return false
            val cost = schedule.cost ?: return false

            val docRef = scheduleRef.document()

            val newSchedule = schedule.copy(
                idDoc = docRef.id,
                idDoctor = idDoctor,
                dayOfWeek = dayOfWeek,
                startTime = startTime,
                endTime = endTime,
                cost = cost
            )

            // 1. save schedule
            docRef.set(newSchedule).await()

            // 2. create slots
            val slots = generateSlots(newSchedule)

            // 3. save slots
            addSlots(slots)

            true

        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }

    // =========================
    // ADD SLOTS (SAFE BATCH)
    // =========================
    suspend fun addSlots(slots: List<DoctorSlot>) {
        slots.chunked(400).forEach { chunk ->
            val batch = db.batch()

            for (slot in chunk) {
                val docRef = slotRef.document()
                slot.idSlot = docRef.id
                batch.set(docRef, slot)
            }

            batch.commit().await()
        }
    }

    // =========================
    // GENERATE SLOTS
    // =========================
    fun generateSlots(schedule: DoctorSchedule): List<DoctorSlot> {

        val slots = mutableListOf<DoctorSlot>()
        val formatter = DateTimeFormatter.ofPattern("HH:mm")

        val start = schedule.startTime ?: return emptyList()
        val end = schedule.endTime ?: return emptyList()

        var current = LocalTime.parse(start, formatter)
        val endTime = LocalTime.parse(end, formatter)

        while (current.isBefore(endTime)) {

            val next = current.plusMinutes(15)
            if (next.isAfter(endTime)) break

            val slot = DoctorSlot(
                idSlot = null,
                idSchedule = schedule.idDoc,
                idDoctor = schedule.idDoctor,
                dayOfWeek = schedule.dayOfWeek,
                startTime = current.format(formatter),
                endTime = next.format(formatter),
                cost = schedule.cost,
                status = "AVAILABLE"
            )

            slots.add(slot)
            current = next
        }

        return slots
    }

    // =========================
    // GET SCHEDULE
    // =========================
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

    // =========================
    // GET SLOTS
    // =========================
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

    // =========================
    // DELETE SLOTS (SAFE)
    // =========================
    suspend fun deleteSlotsBySchedule(scheduleId: String) {
        try {
            val snapshot = slotRef
                .whereEqualTo("idSchedule", scheduleId)
                .get()
                .await()

            snapshot.documents.chunked(400).forEach { chunk ->
                val batch = db.batch()

                for (doc in chunk) {
                    batch.delete(doc.reference)
                }

                batch.commit().await()
            }

        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    // =========================
    // UPDATE SCHEDULE + SLOT
    // =========================
    suspend fun updateSchedule(schedule: DoctorSchedule): Boolean {
        return try {
            // update schedule
            scheduleRef.document(schedule.idDoc!!)
                .set(schedule)
                .await()

            // update slots
            updateSlotsBySchedule(schedule)

            true

        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }

    // =========================
    // UPDATE SLOTS (SMART SYNC)
    // =========================
    suspend fun updateSlotsBySchedule(schedule: DoctorSchedule) {
        try {
            val snapshot = slotRef
                .whereEqualTo("idSchedule", schedule.idDoc)
                .get()
                .await()

            val oldSlots = snapshot.toObjects(DoctorSlot::class.java)
            val oldMap = oldSlots.associateBy { it.startTime }

            val newSlots = generateSlots(schedule)
            val newStartTimes = newSlots.map { it.startTime }.toSet()

            val allOperations = mutableListOf<Pair<String, DoctorSlot?>>()

            // ADD + UPDATE
            for (newSlot in newSlots) {
                val old = oldMap[newSlot.startTime]

                if (old != null) {
                    newSlot.idSlot = old.idSlot
                    newSlot.status = old.status
                } else {
                    newSlot.idSlot = slotRef.document().id
                    newSlot.status = "AVAILABLE"
                }

                allOperations.add(Pair("SET", newSlot))
            }

            // DELETE (không xóa BOOKED)
            for (old in oldSlots) {
                if (!newStartTimes.contains(old.startTime)) {

                    if (old.status == "BOOKED") continue

                    allOperations.add(Pair("DELETE", old))
                }
            }

            // batch an toàn
            allOperations.chunked(400).forEach { chunk ->
                val batch = db.batch()

                for (op in chunk) {
                    if (op.first == "SET") {
                        val slot = op.second!!
                        val docRef = slotRef.document(slot.idSlot!!)
                        batch.set(docRef, slot)
                    } else {
                        val slot = op.second!!
                        val docRef = slotRef.document(slot.idSlot!!)
                        batch.delete(docRef)
                    }
                }

                batch.commit().await()
            }

        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    suspend fun deleteSchedule(scheduleId: String) {
        try {
            scheduleRef.document(scheduleId)
                .delete()
                .await()
        } catch (e: Exception) {
            e.printStackTrace()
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
}