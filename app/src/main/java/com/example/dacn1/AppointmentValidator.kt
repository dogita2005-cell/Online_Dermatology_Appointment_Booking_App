package com.example.dacn1

import android.app.Activity
import android.util.Log
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.LocalHospital
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.dacn1.Api.CreateOrder
import com.example.dacn1.model.AppointmentModel
import com.example.dacn1.viewmodel.ChatViewModel
import com.example.dacn1.viewmodel.SessionManager
import com.example.dacn1.viewmodel.client_viewmodel.AppointmentViewModel
import com.example.dacn1.viewmodel.client_viewmodel.DoctorStatsViewModel
import com.example.dacn1.viewmodel.client_viewmodel.GetProfiledoctorVM
import com.example.dacn1.viewmodel.client_viewmodel.GetScheduleDoctorVM
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import vn.zalopay.sdk.Environment
import vn.zalopay.sdk.ZaloPayError
import vn.zalopay.sdk.ZaloPaySDK
import vn.zalopay.sdk.listeners.PayOrderListener

@Composable
fun AppointmentValidator(
    navController: NavController,
    getScheduleDoctorVM: GetScheduleDoctorVM,
    profileDoctorVMGet: GetProfiledoctorVM,
    appointmentViewModel: AppointmentViewModel,
    doctorStatsViewModel: DoctorStatsViewModel,
    chatViewModel: ChatViewModel,
    sessionManager: SessionManager,
){
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    val doctor by profileDoctorVMGet.selectedDoctor.collectAsState()
    val slot by getScheduleDoctorVM.selectedSlot.collectAsState()

    val checkBooking by appointmentViewModel.checkAdd.collectAsState()
    val sessionManager by sessionManager.currentUser.collectAsState()

    val activity = context as? Activity
    if (activity == null) {
        Log.e("ZaloPay", "Context không phải Activity")
    } else {
        ZaloPaySDK.init(2553, Environment.SANDBOX)
    }

    // Lắng nghe khi lưu DB thành công
    LaunchedEffect(checkBooking) {
        if (checkBooking == false) {
            Toast.makeText(context, "Lỗi Server, không thể lưu lịch!", Toast.LENGTH_SHORT).show()
        } else if (checkBooking == true) {
            slot?.idSlot?.let { getScheduleDoctorVM.updateSlotStatus(it,"BOOKED") }
            Toast.makeText(context, "Thanh toán & Đặt lịch thành công!", Toast.LENGTH_SHORT).show()
            doctor?.id?.let { doctorStatsViewModel.updateAppointment(it,1) }
            doctor?.id?.let { doctorStatsViewModel.updateCall(it,1) }

            chatViewModel.createOrGetConversation(
                patientId = sessionManager!!.id!!,
                patientName = sessionManager!!.name!!,
                doctorId = doctor!!.id!!,
                doctorName = doctor!!.name!!,
                isPatient = true
            )
            navController.navigate(Screen.HOME.route)
        }
        appointmentViewModel.resetCheckAdd()
    }

    var symptom by remember { mutableStateOf("") }
    var isProcessing by remember { mutableStateOf(false) } // Biến khóa nút bấm

    Scaffold(
        topBar = { TopBarQuestion("Đặt lịch khám") {
            getScheduleDoctorVM.selectSlot(null)
            navController.popBackStack()
        }},
        bottomBar = {
            BottombarAST(
                navController = navController,
                 "Xác nhận",
                true,
                onMenuClick = {
                    if (isProcessing) return@BottombarAST
                    isProcessing = true

                    Toast.makeText(context, "Đang kết nối ZaloPay...", Toast.LENGTH_SHORT).show()

                    scope.launch(Dispatchers.IO) {
                        try {
                            val orderApi = CreateOrder()

                            // Xử lý giá tiền: Lỡ cost là "100000.0" thì ép về "100000"
                            val costDouble = slot?.cost?.toDouble() ?: 0.0
                            val amountStr = costDouble.toInt().toString()

                            val data = orderApi.createOrder(amountStr)
                            val code = data.getString("return_code")

                            if (code == "1") {
                                val token: String = data.getString("zp_trans_token")

                                // 👉 MỞ ZALOPAY TRÊN LUỒNG CHÍNH
                                withContext(Dispatchers.Main) {
                                    isProcessing = false
                                    activity?.let { act ->
                                        ZaloPaySDK.getInstance().payOrder(
                                            act,
                                            token,
                                            "demozpdk://app",
                                            object : PayOrderListener {
                                                override fun onPaymentSucceeded(p0: String?, p1: String?, p2: String?) {
                                                    // Thanh toán OK -> Bắt đầu tạo lịch vào DB
                                                    appointmentViewModel.createAppointment(
                                                        AppointmentModel(null,null,doctor?.id,slot?.idSlot,doctor?.name,sessionManager?.name,slot?.cost,slot?.startTime,slot?.dayOfWeek,symptom,null, avatar = doctor?.avatar)
                                                    )
                                                }

                                                override fun onPaymentCanceled(transToken: String?, p1: String?) {
                                                    Toast.makeText(context, "Đã hủy thanh toán ZaloPay", Toast.LENGTH_SHORT).show()
                                                }

                                                override fun onPaymentError(p0: ZaloPayError?, message: String?, p2: String?) {
                                                    Toast.makeText(context, "Lỗi ZaloPay: $message", Toast.LENGTH_SHORT).show()
                                                }
                                            })
                                    }
                                }
                            } else {
                                withContext(Dispatchers.Main) {
                                    isProcessing = false
                                    Toast.makeText(context, "Lỗi tạo mã ZaloPay", Toast.LENGTH_SHORT).show()
                                }
                            }
                        } catch (e: Exception) {
                            e.printStackTrace()
                            withContext(Dispatchers.Main) {
                                isProcessing = false
                                Toast.makeText(context, "Lỗi kết nối mạng", Toast.LENGTH_SHORT).show()
                            }
                        }
                    }
                }
            )
        }
    ) {
            innerPadding ->
        Column(
            modifier = Modifier.fillMaxSize().background(Color.White).padding(innerPadding)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text("Thông tin đặt hẹn",
                style = NormalText,
                color = Color(0xFF00CCCC),
                fontWeight = FontWeight.Bold,
                modifier = Modifier.fillMaxWidth().padding(start = 30.dp, bottom = 10.dp))

            Row (modifier = Modifier.fillMaxWidth().padding(start = 15.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically)
            {
                Icon(
                    imageVector = Icons.Default.LocalHospital,
                    modifier = Modifier.size(30.dp),
                    contentDescription = "Hospital",
                    tint = Color(0xFFFF99CC)
                )

                Column (verticalArrangement = Arrangement.spacedBy(5.dp)){
                    Text("Cơ sở y tế",
                        style = NormalText,
                        color = Color.LightGray)

                    Text("Skiles Booking - Khám trực tuyến",
                        style = NormalText,
                        fontWeight = FontWeight.Bold)
                }
            }
            DashedDivider(
                color = Color.LightGray,
                thickness = 1.dp,
                dashLength = 12.dp,
                gapLength = 4.dp
            )

            Row (modifier = Modifier.fillMaxWidth().padding(start = 15.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically)
            {
                Icon(
                    imageVector = Icons.Default.LocalHospital,
                    modifier = Modifier.size(30.dp),
                    contentDescription = "Hospital",
                    tint = Color(0xFFFF99CC)
                )

                Column (verticalArrangement = Arrangement.spacedBy(5.dp)){
                    Text("Chuyên khoa khám",
                        style = NormalText,
                        color = Color.LightGray)

                    Text("Chuyên khoa "+ doctor?.specialty,
                        style = NormalText,
                        fontWeight = FontWeight.Bold)
                }
            }
            DashedDivider(
                color = Color.LightGray,
                thickness = 1.dp,
                dashLength = 12.dp,
                gapLength = 4.dp
            )

            Row (modifier = Modifier.fillMaxWidth().padding(start = 15.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically)
            {
                Icon(
                    imageVector = Icons.Default.Person,
                    modifier = Modifier.size(30.dp),
                    contentDescription = "Hospital",
                    tint = Color(0xFFFF99CC)
                )

                Column (verticalArrangement = Arrangement.spacedBy(5.dp)){
                    Text("Bác sĩ/ dịch vụ",
                        style = NormalText,
                        color = Color.LightGray)

                    Text("Bác sĩ "+ doctor?.name,
                        style = NormalText,
                        fontWeight = FontWeight.Bold)

                    Text("Giá: "+ formatCurrencyVND(slot?.cost.toString()),
                        style = NormalText,
                        color = Color(0xFF6A9CFD),
                        fontWeight = FontWeight.Bold)
                }
            }
            DashedDivider(
                color = Color.LightGray,
                thickness = 1.dp,
                dashLength = 12.dp,
                gapLength = 4.dp
            )

            Row (modifier = Modifier.fillMaxWidth().padding(start = 15.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically)
            {
                Icon(
                    imageVector = Icons.Default.DateRange,
                    contentDescription = "Ngày",
                    modifier = Modifier.size(30.dp),
                    tint = Color(0xFFFF99CC)
                )
                Text("Giờ hẹn:",
                    style = NormalText,
                    color = Color.LightGray)
                slot?.startTime?.let {
                    Text(
                        text = it,
                        style = NormalText,
                        fontSize = 12.sp,
                        color = Color(0xFF6A9CFD),
                        modifier = Modifier
                            .background(Color(0xFFCCE5FF),
                                shape = RoundedCornerShape(8.dp))
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }

                slot?.dayOfWeek?.let { day ->
                    val date = getDateFromDay(day)

                    Text(
                        text = date,
                        style = NormalText,
                        fontSize = 12.sp,
                        color = Color(0xFF6A9CFD),
                        modifier = Modifier
                            .background(
                                Color(0xFFCCE5FF),
                                shape = RoundedCornerShape(8.dp)
                            )
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }

            DashedDivider(
                color = Color.LightGray,
                thickness = 1.dp,
                dashLength = 12.dp,
                gapLength = 4.dp
            )

            Text("Triệu chứng",
                style = NormalText,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF00CCCC),
                modifier = Modifier.padding(start = 30.dp, top = 10.dp))
            OutlinedTextField(
                value = symptom,
                onValueChange = { symptom = it },
                placeholder = { Text("Nhập triệu chứng", fontSize = 13.sp, style = NormalText) },
                shape = RoundedCornerShape(12.dp),
                textStyle = NormalText,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 30.dp)
                    .heightIn(min = 130.dp)
            )
        }
    }
}