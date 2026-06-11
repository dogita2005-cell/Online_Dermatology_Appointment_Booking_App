package com.example.dacn1.viewmodel.client_viewmodel

import android.net.Uri
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.dacn1.model.QuestionForumModel
import com.example.dacn1.repository.QuestionRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class ForumCVM(
    private val repo: QuestionRepository
) : ViewModel() {

    private val _questions = MutableStateFlow<List<QuestionForumModel>>(emptyList())
    val questions: StateFlow<List<QuestionForumModel>> = _questions

    private val _question = MutableStateFlow<QuestionForumModel?>(null)
    val question: StateFlow<QuestionForumModel?> = _question

    private val _isLoading = MutableStateFlow<Boolean?>(null)
    val isLoading: StateFlow<Boolean?> = _isLoading

    private val _createSuccess = MutableStateFlow<Boolean?>(null)
    val createSuccess: StateFlow<Boolean?> = _createSuccess

    // --- Thông tin form tạo câu hỏi ---
    var gender by mutableStateOf("")
        private set
    var age by mutableIntStateOf(0)
        private set
    var title by mutableStateOf("")
        private set
    var description by mutableStateOf("")
        private set
    var specialty by mutableStateOf("Chưa có")
        private set
    var imageUri by mutableStateOf<Uri?>(null)
        private set

    fun onImageChange(uri: Uri?) { imageUri = uri }

    // State màn hình diễn đàn
    var stateForum by mutableStateOf("Tất cả")
        private set

    // --- CÁC HÀM XỬ LÝ DỮ LIỆU CỦA TÀI ---

    fun createQuestion(userId: String) {
        viewModelScope.launch {
            _isLoading.value = true
            if (imageUri != null) {
                repo.uploadImageToCloudinary(
                    uri = imageUri!!,
                    onSuccess = { imageUrl ->
                        viewModelScope.launch {
                            val q = QuestionForumModel(
                                userId = userId, gender = gender, age = age,
                                specialty = specialty, title = title,
                                description = description, image = imageUrl,
                                countComment = 0, countLike = 0
                            )
                            _createSuccess.value = repo.create(q)
                            _isLoading.value = false
                        }
                    },
                    onError = {
                        _isLoading.value = false
                        _createSuccess.value = false
                    }
                )
            } else {
                val q = QuestionForumModel(
                    userId = userId, gender = gender, age = age,
                    specialty = specialty, title = title,
                    description = description, image = "",
                    countComment = 0, countLike = 0
                )
                _createSuccess.value = repo.create(q)
                _isLoading.value = false
            }
        }
    }

    // Lấy tất cả và check xem mình đã like chưa
    fun getAllQuestions(currentUserId: String) {
        viewModelScope.launch {
            _isLoading.value = true
            val result = repo.getAll()
            // Duyệt danh sách để kiểm tra trạng thái Like của user hiện tại
            result.forEach { it.isLikedByMe = repo.checkIsLiked(it.id!!, currentUserId) }
            _questions.value = result
            _isLoading.value = false
        }
    }

    fun searchQuestions(query: String, currentUserId: String) {
        viewModelScope.launch {
            _isLoading.value = true
            val result = repo.searchQuestions(query)
            result.forEach { it.isLikedByMe = repo.checkIsLiked(it.id!!, currentUserId) }
            _questions.value = result
            _isLoading.value = false
        }
    }

    fun getQuestionById(id: String, currentUserId: String) {
        viewModelScope.launch {
            val result = repo.getById(id)
            result?.isLikedByMe = repo.checkIsLiked(id, currentUserId)
            _question.value = result
        }
    }

    fun getQuestionsByUser(userId: String) {
        viewModelScope.launch {
            _isLoading.value = true
            val result = repo.getByUser(userId)
            _questions.value = result
            _isLoading.value = false
        }
    }

    fun getQuestionsByDoctor(doctorId: String) {
        viewModelScope.launch {
            _isLoading.value = true
            val result = repo.getByDoctor(doctorId)
            _questions.value = result
            _isLoading.value = false
        }
    }

    // --- HỆ THỐNG LIKE & COMMENT NÂNG CẤP (1 NGƯỜI 1 LIKE) ---

    fun toggleLike(questionId: String, currentUserId: String) {
        viewModelScope.launch {
            val currentList = _questions.value.toMutableList()
            val index = currentList.indexOfFirst { it.id == questionId }

            if (index != -1) {
                val item = currentList[index]
                val wasLiked = item.isLikedByMe

                // 🔥 1. Cập nhật UI ngay lập tức (Optimistic UI)
                currentList[index] = item.copy(
                    isLikedByMe = !wasLiked,
                    countLike = if (wasLiked) item.countLike - 1 else item.countLike + 1
                )
                _questions.value = currentList

                // Nếu đang ở màn hình chi tiết, cập nhật luôn biến đơn
                if (_question.value?.id == questionId) {
                    _question.value = currentList[index]
                }

                // 🔥 2. Gọi Repo xử lý Transaction trên Firebase
                repo.handleToggleLike(questionId, currentUserId)
            }
        }
    }

    // Cập nhật số lượng bình luận
    fun updateCommentCount(questionId: String, increment: Long = 1) {
        viewModelScope.launch {
            repo.updateCommentCount(questionId, increment)
            // Sau khi update Firebase, fetch lại hoặc update local tùy ý Tài nhé
        }
    }

    // --- CÁC HÀM SETTER GIỮ NGUYÊN ---
    fun resetCreateState() { _createSuccess.value = null }
    fun onGenderChange(value: String) { gender = value }
    fun onAgeChange(value: Int) { age = value }
    fun onTitleChange(value: String) { title = value }
    fun onDescriptionChange(value: String) { description = value }
    fun onSpecialtyChange(input:String){ specialty = input }
    fun onStateChange(input:String){ stateForum = input }

    fun resetForm(){
        gender=""
        age = 0
        title=""
        description =""
        imageUri = null
        specialty = "Chưa có"
    }
}