package com.example.dacn1.repository

import com.example.dacn1.model.Conversation
import com.example.dacn1.model.Message
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await

class ChatRepository {

    private val db = FirebaseFirestore.getInstance()

    private val conversationRef = db.collection("conversations")
    private val messageRef = db.collection("messages")

    suspend fun getOrCreateConversation(
        patientId: String,
        patientName: String,
        doctorId: String,
        doctorName: String
    ): Conversation {

        val query = conversationRef
            .whereEqualTo("patientId", patientId)
            .whereEqualTo("doctorId", doctorId)
            .get()
            .await()

        if (!query.isEmpty) {
            return query.documents[0].toObject(Conversation::class.java)!!
        }

        val doc = conversationRef.document()

        val conversation = Conversation(
            id = doc.id,
            patientId = patientId,
            patientName = patientName,
            doctorId = doctorId,
            doctorName = doctorName,
            lastMessage = "",
            lastTime = System.currentTimeMillis(),
            unreadByPatient = false,
            unreadByDoctor = false
        )

        doc.set(conversation).await()

        return conversation
    }

    suspend fun sendMessage(
        conversationId: String,
        senderId: String,
        receiverId: String,
        content: String,
        isPatientSender: Boolean
    ): Boolean {
        return try {
            val msgDoc = messageRef
                .document(conversationId)
                .collection("chat")
                .document()

            val message = Message(
                id = msgDoc.id,
                conversationId = conversationId,
                senderId = senderId,
                receiverId = receiverId,
                content = content,
                timestamp = System.currentTimeMillis(),
                isRead = false
            )

            msgDoc.set(message).await()

            val updateMap = hashMapOf<String, Any>(
                "lastMessage" to content,
                "lastTime" to System.currentTimeMillis()
            )

            if (isPatientSender) {
                updateMap["unreadByDoctor"] = true
            } else {
                updateMap["unreadByPatient"] = true
            }

            conversationRef.document(conversationId)
                .update(updateMap)
                .await()

            true
        } catch (e: Exception) {
            false
        }
    }

    fun listenMessages(
        conversationId: String,
        onResult: (List<Message>) -> Unit
    ) {
        messageRef
            .document(conversationId)
            .collection("chat")
            .orderBy("timestamp")
            .addSnapshotListener { value, _ ->

                val list = value?.documents?.mapNotNull {
                    it.toObject(Message::class.java)
                } ?: emptyList()

                onResult(list)
            }
    }

    suspend fun markAsRead(
        conversationId: String,
        userId: String,
        isPatient: Boolean
    ) {
        try {
            val updates = if (isPatient) {
                mapOf("unreadByPatient" to false)
            } else {
                mapOf("unreadByDoctor" to false)
            }

            conversationRef.document(conversationId)
                .update(updates)
                .await()

            val messages = messageRef
                .document(conversationId)
                .collection("chat")
                .whereEqualTo("receiverId", userId)
                .whereEqualTo("isRead", false)
                .get()
                .await()

            for (doc in messages.documents) {
                doc.reference.update("isRead", true)
            }

        } catch (_: Exception) {}
    }

    fun listenConversations(
        userId: String,
        isPatient: Boolean,
        onResult: (List<Conversation>) -> Unit
    ) {

        val query = if (isPatient) {
            conversationRef.whereEqualTo("patientId", userId)
        } else {
            conversationRef.whereEqualTo("doctorId", userId)
        }

        query.addSnapshotListener { value, _ ->

            val list = value?.documents?.mapNotNull {
                it.toObject(Conversation::class.java)
            } ?: emptyList()

            onResult(list)
        }
    }
}