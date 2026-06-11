package com.example.dacn1.model

data class CommentModel(
    var id: String? = null,
    var questionId: String? = null, // liên kết tới question
    var userId: String? = null,     // người comment
    var doctorId: String? = null,

    var content: String? = null,
    var createdAt: Long? = null,
)
