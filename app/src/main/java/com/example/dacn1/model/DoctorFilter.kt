package com.example.dacn1.model

data class DoctorFilter(
    val specialty: String? = null,
    val gender: String? = null,
    val sortByAppointments: String? = null,
    val minRating: Int? = null
)