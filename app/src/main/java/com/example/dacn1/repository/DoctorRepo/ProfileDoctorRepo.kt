package com.example.dacn1.repository.DoctorRepo

import android.net.Uri
import com.cloudinary.android.MediaManager
import com.cloudinary.android.callback.UploadCallback
import com.example.dacn1.model.ProfileDoctor
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.ListenerRegistration
import com.google.firebase.firestore.firestore
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.tasks.await
import java.text.Normalizer
import kotlin.coroutines.resumeWithException

class ProfileDoctorRepo {
    private val db = Firebase.firestore
    private val PDcollection = db.collection("Profile_doctor")


    suspend fun getProfile(): ProfileDoctor? {
        return try {
            val uid = FirebaseAuth.getInstance().currentUser?.uid
                ?: return null

            val snapshot = PDcollection
                .document(uid)
                .get()
                .await()

            snapshot.toObject(ProfileDoctor::class.java)

        } catch (e: Exception) {
            null
        }
    }


    suspend fun Update(profileDoctor: ProfileDoctor): Boolean {
        return try {
            val uid = FirebaseAuth.getInstance().currentUser?.uid
                ?: return false

            val doctorMap = hashMapOf(
                "id" to uid,
                "name" to profileDoctor.name,
                "phone" to profileDoctor.phone,
                "date" to profileDoctor.date,
                "gender" to profileDoctor.gender,
                "cccd" to profileDoctor.cccd,
                "address" to profileDoctor.address,
                "street" to profileDoctor.street,
                "ethnicity" to profileDoctor.ethnicity,
                "nationality" to profileDoctor.nationality,
                "specialty" to profileDoctor.specialty,
                "experience" to profileDoctor.experience,
                "workplace" to profileDoctor.workplace,

                "avatar" to profileDoctor.avatar,

                "avgStar" to profileDoctor.avgStar,
                "totalAppointments" to profileDoctor.totalAppointments
            )

            PDcollection
                .document(uid)
                .set(doctorMap, com.google.firebase.firestore.SetOptions.merge())
                .await()

            true

        } catch (e: Exception) {
            false
        }
    }
    suspend fun uploadImage(uri: Uri): String =
        suspendCancellableCoroutine { continuation ->

            MediaManager.get().upload(uri)
                .callback(object : UploadCallback {

                    override fun onStart(requestId: String?) {}

                    override fun onProgress(requestId: String?, bytes: Long, totalBytes: Long) {}

                    override fun onSuccess(
                        requestId: String?,
                        resultData: MutableMap<Any?, Any?>?
                    ) {
                        val url = resultData?.get("secure_url").toString()
                        continuation.resume(url, null)
                    }

                    override fun onError(
                        requestId: String?,
                        error: com.cloudinary.android.callback.ErrorInfo?
                    ) {
                        continuation.resumeWithException(
                            Exception(error?.description ?: "Upload lỗi")
                        )
                    }

                    override fun onReschedule(
                        requestId: String?,
                        error: com.cloudinary.android.callback.ErrorInfo?
                    ) {}
                })
                .dispatch()
        }


}