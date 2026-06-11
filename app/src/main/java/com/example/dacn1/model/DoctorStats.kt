package com.example.dacn1.model

data class DoctorStats(
    val doctorId: String = "",
    val avgStar: Double = 0.0,
    val totalReviews: Int = 0,

    val totalAppointments: Int = 0,
    val totalCalls: Int = 0,
    val totalConsults: Int = 0

    // có thể thêm sau:
    // val updatedAt: Long = 0L
)