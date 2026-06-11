package com.example.dacn1.model

data class Conversation(
    var id: String? = null,

    var patientId: String? = null,
    var patientName: String? = null,
//    var patientAvatar: String = "",

    var doctorId: String? = null,
    var doctorName: String? = null,
//    var doctorAvatar: String = "",

    var lastMessage: String? = null,
    var lastTime: Long = System.currentTimeMillis(),

    var unreadByPatient: Boolean = false,
    var unreadByDoctor: Boolean = false
)
