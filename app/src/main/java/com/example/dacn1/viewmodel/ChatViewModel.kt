package com.example.dacn1.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.dacn1.model.Conversation
import com.example.dacn1.model.Message
import com.example.dacn1.repository.ChatRepository
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class ChatViewModel(private val repo: ChatRepository) : ViewModel() {

    // ================= STATE =================

    private val _messages = MutableStateFlow<List<Message>>(emptyList())
    val messages: StateFlow<List<Message>> = _messages

    private val _conversations = MutableStateFlow<List<Conversation>>(emptyList())
    val conversations: StateFlow<List<Conversation>> = _conversations

    private val _loading = MutableStateFlow(false)
    val loading: StateFlow<Boolean> = _loading

    private val _selectedConversation = MutableStateFlow<Conversation?>(null)
    val selectedConversation: StateFlow<Conversation?> = _selectedConversation

    var currentConversationId: String = ""

    // ================= AUTH =================

    private fun getCurrentUserId(): String? {
        return FirebaseAuth.getInstance().currentUser?.uid
    }

    fun getMyId(): String {
        return getCurrentUserId() ?: ""
    }

    // ================= CREATE CHAT =================

    fun createOrGetConversation(
        patientId: String,
        patientName: String,
        doctorId: String,
        doctorName: String,
        isPatient: Boolean
    ) {
        viewModelScope.launch {

            val convo = repo.getOrCreateConversation(
                patientId,
                patientName,
                doctorId,
                doctorName
            )

            currentConversationId = convo.id!!

            // 🔥 set conversation
            _selectedConversation.value = convo

            // 🔥 load messages
            listenMessages(convo.id!!)

            // 🔥 clear unread
            markAsRead(isPatient)
        }
    }

    // ================= SEND =================

    fun sendMessage(
        receiverId: String,
        content: String,
        isPatient: Boolean
    ) {
        val senderId = getMyId()
        if (content.isBlank() || senderId.isBlank()) return

        viewModelScope.launch {
            repo.sendMessage(
                conversationId = currentConversationId,
                senderId = senderId,
                receiverId = receiverId,
                content = content,
                isPatientSender = isPatient
            )
        }
    }

    // ================= MESSAGE =================

    fun listenMessages(conversationId: String) {
        if (conversationId.isBlank()) return

        currentConversationId = conversationId

        repo.listenMessages(conversationId) {
            _messages.value = it
        }
    }

    fun clearMessages() {
        _messages.value = emptyList()
    }

    // ================= CONVERSATION =================

    fun listenConversations(isPatient: Boolean) {
        val userId = getCurrentUserId() ?: return

        repo.listenConversations(userId, isPatient) {
            _conversations.value = it.sortedByDescending { convo ->
                convo.lastTime
            }
        }
    }

    fun selectConversation(convo: Conversation?) {
        _selectedConversation.value = convo

        if (convo == null) {
            currentConversationId = ""
            return
        }

        val id = convo.id ?: return
        currentConversationId = id

        listenMessages(id)
    }

    fun clearSelectedConversation() {
        _selectedConversation.value = null
        clearMessages()
    }

    // ================= READ =================

    fun markAsRead(isPatient: Boolean) {
        val userId = getCurrentUserId() ?: return
        if (currentConversationId.isBlank()) return

        viewModelScope.launch {
            repo.markAsRead(
                conversationId = currentConversationId,
                userId = userId,
                isPatient = isPatient
            )
        }
    }
}