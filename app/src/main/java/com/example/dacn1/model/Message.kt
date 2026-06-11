package com.example.dacn1.model

data class Message(
    var id: String = "",

    var conversationId: String = "",

    var senderId: String = "",
    var receiverId: String = "",

    var content: String = "",

    var timestamp: Long = System.currentTimeMillis(),

    var isRead: Boolean = false
)