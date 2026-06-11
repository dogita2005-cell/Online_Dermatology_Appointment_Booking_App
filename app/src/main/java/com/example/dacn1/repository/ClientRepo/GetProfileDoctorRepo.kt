package com.example.dacn1.repository.ClientRepo

import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.example.dacn1.model.DoctorFilter
import com.example.dacn1.model.DoctorStats
import com.example.dacn1.model.ProfileDoctor
import com.google.firebase.Firebase
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.firestore
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import java.text.Normalizer

class GetProfileDoctorRepo {
    private val db = Firebase.firestore
    private val PDcollection = db.collection("Profile_doctor")

    suspend fun getAllDoctors(): List<ProfileDoctor> {
        return try {
            val doctorSnapshot = PDcollection.get().await()

            val statsSnapshot = FirebaseFirestore.getInstance()
                .collection("doctor_stats")
                .get()
                .await()

            val statsMap = statsSnapshot.documents.associate { doc ->
                val stats = doc.toObject(DoctorStats::class.java)
                doc.id to stats
            }

            doctorSnapshot.documents.mapNotNull { doc ->
                val doctor = doc.toObject(ProfileDoctor::class.java)?.apply {
                    id = doc.id
                }

                doctor?.let {
                    val stats = statsMap[it.id]
                    it.avgStar = stats?.avgStar?.toFloat() ?: 0f
                    it.totalAppointments = stats?.totalAppointments ?: 0
                }
                doctor
            }

        } catch (e: Exception) {
            emptyList()
        }
    }

    // Hàm hỗ trợ loại bỏ dấu tiếng Việt
    private fun String.removeVietnameseAccents(): String {
        val temp = Normalizer.normalize(this, Normalizer.Form.NFD)
        return temp.replace("\\p{InCombiningDiacriticalMarks}+".toRegex(), "")
    }

    // 🔥 HÀM MỚI: Tích hợp cả Tìm kiếm và Lọc (thay thế cho searchDoctorsRealtime cũ)
    fun searchAndFilterRealtime(query: String, filter: DoctorFilter): LiveData<List<ProfileDoctor>> {
        val liveData = MutableLiveData<List<ProfileDoctor>>()

        // 1. Lọc trên Server (Firebase) những trường chính xác
        var firestoreQuery: Query = PDcollection

        if (!filter.specialty.isNullOrBlank()) {
            firestoreQuery = firestoreQuery.whereEqualTo("specialty", filter.specialty)
        }

        if (!filter.gender.isNullOrBlank()) {
            firestoreQuery = firestoreQuery.whereEqualTo("gender", filter.gender)
        }

        // 2. Lắng nghe thay đổi dữ liệu
        firestoreQuery.addSnapshotListener { snapshot, error ->
            if (error != null || snapshot == null || snapshot.isEmpty) {
                liveData.postValue(emptyList())
                return@addSnapshotListener
            }

            // Mở Coroutine để fetch thêm bảng doctor_stats ghép vào
            CoroutineScope(Dispatchers.IO).launch {
                try {
                    // Fetch bảng stats
                    val statsSnapshot = FirebaseFirestore.getInstance()
                        .collection("doctor_stats")
                        .get()
                        .await()

                    val statsMap = statsSnapshot.documents.associate { doc ->
                        doc.id to doc.toObject(DoctorStats::class.java)
                    }

                    val normalizedQuery = query.lowercase().removeVietnameseAccents()

                    // 3. Mapping và Lọc dưới Client (Search chuỗi & Rating)
                    val resultList = snapshot.documents.mapNotNull { doc ->
                        val doctor = doc.toObject(ProfileDoctor::class.java)?.apply {
                            id = doc.id
                            // Đắp dữ liệu stats vào
                            val stats = statsMap[doc.id]
                            avgStar = stats?.avgStar?.toFloat() ?: 0f
                            totalAppointments = stats?.totalAppointments ?: 0
                        }
                        doctor
                    }.filter { doctor ->

                        // -- Lọc theo số sao --
                        val matchRating = filter.minRating?.let {
                            doctor.avgStar >= it
                        } ?: true

                        // -- Lọc theo từ khóa tìm kiếm --
                        val matchSearch = if (normalizedQuery.isNotBlank()) {
                            val name = doctor.name.orEmpty().lowercase().removeVietnameseAccents()
                            val specialty = doctor.specialty.orEmpty().lowercase().removeVietnameseAccents()
                            val address = doctor.address.orEmpty().lowercase().removeVietnameseAccents()
                            val workplace = doctor.workplace.orEmpty().lowercase().removeVietnameseAccents()

                            name.contains(normalizedQuery) ||
                                    specialty.contains(normalizedQuery) ||
                                    address.contains(normalizedQuery) ||
                                    workplace.contains(normalizedQuery)
                        } else {
                            true
                        }

                        matchRating && matchSearch
                    }.let { filteredList ->
                        // -- Sắp xếp kết quả --
                        when (filter.sortByAppointments) {
                            "asc" -> filteredList.sortedBy { it.totalAppointments }
                            "desc" -> filteredList.sortedByDescending { it.totalAppointments }
                            else -> filteredList
                        }
                    }

                    // Đẩy kết quả cuối cùng lên giao diện
                    liveData.postValue(resultList)

                } catch (e: Exception) {
                    Log.e("GetProfileDoctorRepo", "Lỗi fetch dữ liệu: ${e.message}")
                    liveData.postValue(emptyList())
                }
            }
        }

        return liveData
    }

    suspend fun getDoctorById(id: String): ProfileDoctor? {
        return try {
            val doc = PDcollection.document(id).get().await()

            if (doc.exists()) {
                doc.toObject(ProfileDoctor::class.java)?.apply {
                    this.id = doc.id
                }
            } else {
                null
            }

        } catch (e: Exception) {
            null
        }
    }
}