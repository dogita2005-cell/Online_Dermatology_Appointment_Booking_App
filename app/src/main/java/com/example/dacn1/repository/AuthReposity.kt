package com.example.dacn1.repository

import com.example.dacn1.model.User
import com.example.dacn1.until.Resource
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.firestore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.tasks.await


class AuthReposity {
    private val auth = FirebaseAuth.getInstance()
    private val db = FirebaseFirestore.getInstance()

    private val collection = db.collection("Users")

    fun Register(input: User): Flow<Resource<FirebaseUser>> = flow {
        emit(Resource.Loading)
        try {
            val result= auth.createUserWithEmailAndPassword(input.email!!,input.password!!).await()
            val user = result.user!!

            val userData = hashMapOf(
                "name" to input.name,
                "email" to input.email,
                "role" to "Client",
                "phone" to input.phone,
            )
            collection.document(user.uid).set(userData).await()
            emit(Resource.Success(user))
        }
        catch (e: Exception){
            emit(Resource.Error("Đăng ký thất bại: ${e.message}"))
        }

    }

    fun Login(email:String, password: String,role: String): Flow<Resource<FirebaseUser>> = flow{
        emit(Resource.Loading)
        try {
            val result = auth.signInWithEmailAndPassword(email, password).await()
            val user = result.user ?: throw Exception("Không lấy được thông tin người dùng")

            val snapshot = Firebase.firestore.collection("Users")
                .document(user.uid)
                .get()
                .await()
            val userRole = snapshot.getString("role") ?: throw Exception("Không tìm thấy role cho user")

            // So sánh role
            if (userRole == role) {
                emit(Resource.Success(user)) // Đúng role → thành công
            } else {
                auth.signOut() // nếu không đúng role thì signOut
                emit(Resource.Error("kiểm tra lại thông tin"))
            }
        }
        catch (e : Exception){
            emit(Resource.Error("Đăng nhập thất bại: ${e.message}"))
        }
    }


    suspend fun getUser(uid: String): User? {
        return try {
            val snapshot = collection.document(uid).get().await()

            val user = snapshot.toObject(User::class.java)
            user?.id = snapshot.id

            user
        } catch (e: Exception) {
            null
        }
    }

    fun getUserId(): String? {
        return auth.currentUser?.uid
    }

}