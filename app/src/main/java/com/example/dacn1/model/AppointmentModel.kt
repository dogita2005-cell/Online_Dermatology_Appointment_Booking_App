package com.example.dacn1.model

data class AppointmentModel(
    val id: String? = null,
    val userId: String? = null,
    val doctorId: String? = null,
    val slotId: String? = null,
    val nameDoctor: String? = null,
    val patientName: String? = null,
    val cost: Int? = null,
    val time: String? = null,
    val dayOfWeek: String? = null,
    val symptom: String? = null,
    val status: String? = null,
    val avatar: String? = null,
    // 🔥 Thêm 2 trường này
    val timestamp: Long? = System.currentTimeMillis(), // Tự động lấy giờ hiện tại
    val dateDisplay: String? = null // Định dạng "dd/MM/yyyy"
)
