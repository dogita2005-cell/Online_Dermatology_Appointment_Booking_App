package com.example.dacn1.model

data class DoctorSlot(
    var idSlot: String? = null,
    var idSchedule: String? = null,
    var idDoctor: String? = null,
    var dayOfWeek: String? = null,
    var startTime: String? = null,
    var endTime: String? = null,
    var cost: Int? = null,
    var status: String = "AVAILABLE",
    val createdAt: Long = System.currentTimeMillis()
)
