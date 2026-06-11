package com.example.dacn1.model

data class DashboardStats(
    val dailyRevenue: Int = 0,
    val todayAppointments: Int = 0,
    val totalPatients: Int = 0,
    val recentAppointments: List<AppointmentModel> = emptyList(),
    val weeklyRevenue: List<Float> = emptyList(),
    val weeklyPatients: List<Float> = emptyList(),
    val pieRatio: Pair<Float, Float> = Pair(0f, 0f) // (Khám mới, Tái khám)
)