package com.example.dacn1.model


data class DoctorSchedule(
    var idDoc: String?=null,
    var idDoctor:String? = null,
    var dayOfWeek: String? = null,
    var startTime: String? = null,
    var endTime: String? = null,
    var cost:Int? =null,
)
