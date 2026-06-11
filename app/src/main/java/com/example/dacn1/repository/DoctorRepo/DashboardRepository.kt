package com.example.dacn1.repository.DoctorRepo

import com.example.dacn1.model.AppointmentModel
import com.example.dacn1.model.DashboardStats
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await
import java.text.SimpleDateFormat
import java.time.DayOfWeek
import java.time.LocalDate
import java.util.*

class DashboardRepository {
    private val db = FirebaseFirestore.getInstance()
    private val appointmentsRef = db.collection("appointments")

    // Hàm lấy chuỗi ngày định dạng dd/MM/yyyy
    private fun formatDate(date: Date): String {
        return SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(date)
    }

    suspend fun getStats(doctorId: String): DashboardStats {
        return try {
            val snapshot = appointmentsRef
                .whereEqualTo("doctorId", doctorId)
                .get()
                .await()

            val allList = snapshot.toObjects(AppointmentModel::class.java)

            // 1. Lấy ngày hôm nay thực tế
            val todayStr = formatDate(Date())

            // --- TÍNH TOÁN CÁC CON SỐ TRÊN CARD ---

            val todayApps = allList.filter { it.dateDisplay == todayStr }

            // Doanh thu ngày: Tính tổng tiền các ca "Hoàn thành" HOẶC "Đã duyệt"
            val dailyRevenue = todayApps
                .filter { it.status == "Hoàn thành" || it.status == "Đã duyệt" }
                .sumOf { it.cost ?: 0 }

            val totalPatientsCount = allList.mapNotNull { it.userId }.distinct().size

            // --- XỬ LÝ DỮ LIỆU BIỂU ĐỒ (CHARTS) ---

            // 1. Bar Chart: Tần suất bệnh nhân theo Thứ (T2 -> CN)
            val dayLabels = listOf("T2", "T3", "T4", "T5", "T6", "T7", "CN")
            val patientsByDay = dayLabels.map { label ->
                allList.count { it.dayOfWeek == label }.toFloat()
            }

            // 🔥 2. Line Chart: TỔNG DOANH THU THEO 7 NGÀY GẦN NHẤT
            val revenueTrend = mutableListOf<Float>()
            val calendar = Calendar.getInstance()
            val sdf = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())

            // Chạy vòng lặp ngược 7 ngày từ hôm nay
            for (i in 0 until 7) {
                val dateToCheck = sdf.format(calendar.time)

                // Tính tổng doanh thu của đúng ngày dateToCheck
                val totalOfThatDay = allList.filter {
                    it.dateDisplay == dateToCheck && (it.status == "Hoàn thành" || it.status == "Đã duyệt")
                }.sumOf { it.cost ?: 0 }.toFloat()

                revenueTrend.add(totalOfThatDay)
                calendar.add(Calendar.DAY_OF_YEAR, -1) // Lùi lại 1 ngày
            }
            // Đảo ngược list để vẽ từ "6 ngày trước" đến "Hôm nay" (Trái -> Phải)
            revenueTrend.reverse()

            // 3. Pie Chart: Khám mới vs Tái khám
            val totalAppointments = allList.size
            val uniqueUsersCount = totalPatientsCount
            val newVisitCount = uniqueUsersCount.toFloat()
            val reVisitCount = (totalAppointments - uniqueUsersCount).coerceAtLeast(0).toFloat()

            // --- TRẢ VỀ KẾT QUẢ ---
            DashboardStats(
                dailyRevenue = dailyRevenue,
                todayAppointments = todayApps.size,
                totalPatients = totalPatientsCount,
                // Xếp ca mới nhất lên đầu dựa vào timestamp
                recentAppointments = allList.sortedByDescending { it.timestamp }.take(5),
                weeklyRevenue = revenueTrend, // List 7 con số doanh thu thực tế
                weeklyPatients = patientsByDay,
                pieRatio = if (allList.isEmpty()) Pair(0f, 0f) else Pair(newVisitCount, reVisitCount)
            )

        } catch (e: Exception) {
            e.printStackTrace()
            DashboardStats()
        }
    }
}