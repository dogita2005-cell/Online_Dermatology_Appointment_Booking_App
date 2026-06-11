package com.example.dacn1.model

data class AppointmentReview(
    val appointmentId: String? = null,
    val doctorId: String? = null,
    val userId: String? = null,
    val userName: String? = null,
    val star: Int? = null,
    val comment: String? = null,
    val createdAt: Long? = null
)