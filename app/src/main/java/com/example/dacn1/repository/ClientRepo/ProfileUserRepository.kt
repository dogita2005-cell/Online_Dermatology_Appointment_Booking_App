package com.example.dacn1.repository.ClientRepo


import android.net.Uri
import com.cloudinary.android.MediaManager
import com.cloudinary.android.callback.UploadCallback
import com.example.dacn1.model.ProfileUser
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.tasks.await
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

class ProfileUserRepository {
    private val db = FirebaseFirestore.getInstance()
    private val auth = FirebaseAuth.getInstance()
    private val userCollection = db.collection("ProfileUser")

    suspend fun getProfile(): ProfileUser? {
        val uid = auth.currentUser?.uid ?: return null
        return try {
            val snapshot = userCollection.document(uid).get().await()
            snapshot.toObject(ProfileUser::class.java)
        } catch (e: Exception) { null }
    }

    suspend fun updateProfile(profile: ProfileUser): Boolean {
        val uid = auth.currentUser?.uid ?: return false
        return try {
            userCollection.document(uid).set(profile).await()
            true
        } catch (e: Exception) { false }
    }

    // 🔥 Hàm upload ảnh y hệt bên Doctor
    suspend fun uploadImage(uri: Uri): String = suspendCancellableCoroutine { continuation ->
        MediaManager.get().upload(uri)
            .callback(object : UploadCallback {
                override fun onStart(requestId: String?) {}
                override fun onProgress(requestId: String?, bytes: Long, totalBytes: Long) {}
                override fun onSuccess(requestId: String?, resultData: MutableMap<Any?, Any?>?) {
                    val url = resultData?.get("secure_url").toString()
                    continuation.resume(url)
                }
                override fun onError(requestId: String?, error: com.cloudinary.android.callback.ErrorInfo?) {
                    continuation.resumeWithException(Exception(error?.description ?: "Upload lỗi"))
                }
                override fun onReschedule(requestId: String?, error: com.cloudinary.android.callback.ErrorInfo?) {}
            })
            .dispatch()
    }
}