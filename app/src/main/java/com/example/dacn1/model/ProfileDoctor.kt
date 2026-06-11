package com.example.dacn1.model

data class ProfileDoctor(
    var id: String? = null,
    var name: String? = null,
    var phone: String? = null,
    var date: String? = null,
    var gender: String? = null,
    var cccd: String? = null,
    var address: String? = null,
    var street: String? = null,
    var ethnicity: String? = null,
    var nationality: String? = null,
    var specialty: String? = null,
    var experience: String? = null,
    var workplace: String? = null,
    var avatar: String? = null,


    var avgStar: Float = 0f,
    var totalAppointments: Int = 0
)