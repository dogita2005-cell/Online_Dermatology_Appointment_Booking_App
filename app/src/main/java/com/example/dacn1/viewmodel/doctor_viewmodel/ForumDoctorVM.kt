package com.example.dacn1.viewmodel.doctor_viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.dacn1.model.QuestionForumModel
import com.example.dacn1.repository.QuestionRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class ForumDoctorVM(
    private val repo: QuestionRepository
) : ViewModel() {
    private val _questions = MutableStateFlow<List<QuestionForumModel>>(emptyList())
    val questions: StateFlow<List<QuestionForumModel>> = _questions

    private val _question = MutableStateFlow<QuestionForumModel?>(null)
    val question: StateFlow<QuestionForumModel?> = _question

    private val _isLoading = MutableStateFlow<Boolean?>(null)
    val isLoading: StateFlow<Boolean?> = _isLoading

    private val _checkAnswer = MutableStateFlow<Boolean?>(null)
    val checkAnswer: StateFlow<Boolean?> = _checkAnswer

    // state forum
    var stateForum by mutableStateOf("Tất cả")
        private set

    /**
     * 🔥 Lấy tất cả câu hỏi và kiểm tra xem bác sĩ này đã Like chưa
     */
    fun getAllQuestions(currentDoctorId: String) {
        viewModelScope.launch {
            _isLoading.value = true
            val result = repo.getAll()
            // Duyệt danh sách để kiểm tra trạng thái Like của bác sĩ hiện tại
            result.forEach { it.isLikedByMe = repo.checkIsLiked(it.id!!, currentDoctorId) }
            _questions.value = result
            _isLoading.value = false
        }
    }

    /**
     * 🔥 Tìm kiếm câu hỏi kèm theo check trạng thái Like
     */
    fun searchQuestions(query: String, currentDoctorId: String) {
        viewModelScope.launch {
            _isLoading.value = true
            val result = repo.searchQuestions(query)
            result.forEach { it.isLikedByMe = repo.checkIsLiked(it.id!!, currentDoctorId) }
            _questions.value = result
            _isLoading.value = false
        }
    }

    fun getQuestionById(id: String, currentDoctorId: String) {
        viewModelScope.launch {
            _isLoading.value = true
            val result = repo.getById(id)
            // Check trạng thái like cho câu hỏi chi tiết
            result?.isLikedByMe = repo.checkIsLiked(id, currentDoctorId)
            _question.value = result
            _isLoading.value = false
        }
    }

    /**
     * 🔥 Logic Like dành cho bác sĩ (Optimistic UI)
     */
    fun toggleLike(questionId: String, currentDoctorId: String) {
        viewModelScope.launch {
            val currentList = _questions.value.toMutableList()
            val index = currentList.indexOfFirst { it.id == questionId }

            if (index != -1) {
                val item = currentList[index]
                val wasLiked = item.isLikedByMe

                // 1. Cập nhật UI ngay lập tức
                currentList[index] = item.copy(
                    isLikedByMe = !wasLiked,
                    countLike = if (wasLiked) item.countLike - 1 else item.countLike + 1
                )
                _questions.value = currentList

                // Nếu đang xem chi tiết, cập nhật luôn biến chi tiết
                if (_question.value?.id == questionId) {
                    _question.value = currentList[index]
                }

                // 2. Lưu vào Firestore (Transaction)
                repo.handleToggleLike(questionId, currentDoctorId)
            }
        }
    }

    fun answerQuestion(
        questionId: String,
        doctorId: String,
        doctorName: String,
        doctorAvatar: String
    ) {
        viewModelScope.launch {
            val success = repo.answerQuestion(
                questionId,
                doctorId,
                doctorName,
                doctorAvatar
            )
            _checkAnswer.value = success
            if (success) {
                // Sau khi trả lời thì load lại danh sách có check like
                getAllQuestions(doctorId)
            }
        }
    }

    fun getQuestionsByDoctor(doctorId: String) {
        viewModelScope.launch {
            _isLoading.value = true
            val result = repo.getByDoctor(doctorId)
            // Đối với danh sách bác sĩ đã trả lời, cũng check like luôn
            result.forEach { it.isLikedByMe = repo.checkIsLiked(it.id!!, doctorId) }
            _questions.value = result
            _isLoading.value = false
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

    // on change forum screen
    fun onStateChange(input: String) {
        stateForum = input
    }

    // Cập nhật số lượng bình luận nếu bác sĩ comment
    fun updateCommentCount(questionId: String, increment: Long = 1) {
        viewModelScope.launch {
            repo.updateCommentCount(questionId, increment)
        }
    }
}