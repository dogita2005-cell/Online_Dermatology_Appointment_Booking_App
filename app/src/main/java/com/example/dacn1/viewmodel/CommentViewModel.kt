package com.example.dacn1.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.dacn1.model.CommentModel
import com.example.dacn1.repository.CommentRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class CommentViewModel(
    private val repo: CommentRepository
) : ViewModel() {

    private val _comments = MutableStateFlow<List<CommentModel>>(emptyList())
    val comments: StateFlow<List<CommentModel>> = _comments

    private val _isLoading = MutableStateFlow<Boolean?>(null)
    val isLoading: StateFlow<Boolean?> = _isLoading

    private val _actionSuccess = MutableStateFlow<Boolean?>(null)
    val actionSuccess: StateFlow<Boolean?> = _actionSuccess

    fun getComments(questionId: String) {
        viewModelScope.launch {
            _isLoading.value = true

            val result = repo.getComments(questionId)
            _comments.value = result

            _isLoading.value = false
        }
    }

    fun addComment(questionId: String, comment: CommentModel) {
        viewModelScope.launch {
            val success = repo.addComment(questionId, comment)
            _actionSuccess.value = success

            if (success) {
                getComments(questionId) // reload lại list
            }
        }
    }

    fun deleteComment(questionId: String, commentId: String) {
        viewModelScope.launch {
            val success = repo.deleteComment(questionId, commentId)
            _actionSuccess.value = success

            if (success) {
                getComments(questionId)
            }
        }
    }

    fun updateComment(questionId: String, commentId: String, content: String) {
        viewModelScope.launch {
            val success = repo.updateComment(questionId, commentId, content)
            _actionSuccess.value = success

            if (success) {
                getComments(questionId)
            }
        }
    }

    fun resetAction() {
        _actionSuccess.value = null
    }
}