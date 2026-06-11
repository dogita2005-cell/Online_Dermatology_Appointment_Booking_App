package com.example.dacn1.model

data class ProfileUser(
    var id: String? = null,
    val name: String = "",
    val phone: String = "",
    val dob: String = "",
    val gender: String = "Nam",
    val idCard: String = "",
    val address: String = "",
    val street: String = "",
    val ethnic: String = "",
    val nationality: String = "",
    val job: String = "",
    val avatar: String =""
)