package com.example.dacn1.model
import com.google.firebase.firestore.Exclude

data class QuestionForumModel(
    var id: String? = null,
    var userId: String? = null,
    var doctorId: String? = null,
    var gender: String? = null,
    var age: Int? = null,
    var specialty: String? = null,
    var title: String? = null,
    var description: String? = null,
    var image: String? = null,
    var createdAt: Long? = null,

    var doctorName: String? = null,
    var doctorAvatar: String? = null,

    // 🔥 Chỉ lưu con số để hiển thị nhanh trên UI
    var countComment: Int = 0,
    var countLike: Int = 0,

    // 🔥 Trường này dùng để check màu icon tim trên UI (không lưu lên Firebase)
    @get:Exclude
    var isLikedByMe: Boolean = false
)