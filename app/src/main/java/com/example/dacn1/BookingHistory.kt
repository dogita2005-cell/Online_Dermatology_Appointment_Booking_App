package com.example.dacn1

import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import coil.compose.AsyncImage
import com.example.dacn1.viewmodel.ChatViewModel
import com.example.dacn1.viewmodel.client_viewmodel.AppointmentReviewViewModel
import com.example.dacn1.viewmodel.client_viewmodel.AppointmentViewModel
import com.example.dacn1.viewmodel.client_viewmodel.DoctorStatsViewModel
import com.example.dacn1.viewmodel.client_viewmodel.GetScheduleDoctorVM

@Composable
fun BookingHistory(
    navController: NavController,
    appointmentVM: AppointmentViewModel,
    getScheduleDoctorVM: GetScheduleDoctorVM,
    appointmentReviewViewModel: AppointmentReviewViewModel,
    doctorStatsViewModel: DoctorStatsViewModel,
    chatViewModel: ChatViewModel
) {

    var showFeedback by remember { mutableStateOf(false) }
    var rating by remember { mutableIntStateOf(0) }
    var comment by remember { mutableStateOf("") }


    val context = LocalContext.current


    var appointmentId by remember {mutableStateOf("") }
    var doctorId by remember { mutableStateOf("") }

    val list by appointmentVM.appointments.collectAsState()
    val isLoading by appointmentVM.loading.collectAsState()

    LaunchedEffect(Unit) {
        appointmentVM.resetList()
        appointmentVM.onStatusChange("Chờ duyệt")
        appointmentVM.loadAppointments()
    }

    LaunchedEffect(appointmentVM.status) {
        appointmentVM.loadAppointments()
    }

    LaunchedEffect(appointmentReviewViewModel.isSubmitSuccess) {
        if (appointmentReviewViewModel.isSubmitSuccess == false) {
            Toast.makeText(context, "Thêm đánh giá thất bại", Toast.LENGTH_SHORT).show()
        } else if (appointmentReviewViewModel.isSubmitSuccess == true) {
            Toast.makeText(context, "Thêm đánh giá thành công", Toast.LENGTH_SHORT).show()
            doctorStatsViewModel.updateRating(doctorId,rating)
            showFeedback = false
        }
        appointmentReviewViewModel.resetSubmitState()

    }


    Scaffold(
        topBar = {
            Column {
                TopBarQuestion("Lịch sử đặt khám") { navController.navigate(Screen.HOME.route) }
                TabHistory(appointmentVM)
            }
        },
        bottomBar = { BottomNavigationBarClient(navController) },
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().background(Color.White).padding(innerPadding),
            horizontalAlignment = Alignment.CenterHorizontally,
        )
        {
            item{
                if (isLoading) {
                    Box(
                        modifier = Modifier.fillMaxWidth().padding(20.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator()
                    }
                }
            }
            items(list) { value ->
                Card(
                    modifier = Modifier.fillMaxWidth()
                        .padding(start = 18.dp, end = 18.dp, top = 15.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),//cho màu nền này
                    elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
                )
                {
                    Row(modifier = Modifier.fillMaxWidth().padding(15.dp)) {
                        Card(
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.size(80.dp)
                        ) {
                            if (!value.avatar.isNullOrBlank()) {
                                AsyncImage(
                                    model = value.avatar,
                                    contentDescription = null,
                                    contentScale = ContentScale.Fit,
                                    modifier = Modifier.fillMaxSize()
                                )
                            } else {
                                Image(
                                    painter = painterResource(id = R.drawable.profiledoctor),
                                    contentDescription = null,
                                    contentScale = ContentScale.Fit,
                                    modifier = Modifier.fillMaxSize()
                                )
                            }
                        }
                        Spacer(Modifier.width(10.dp))
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text("Tên bác sĩ: ${value.nameDoctor}", style = NormalText)
                            Text("Ngày hẹn khám: " + value.dayOfWeek?.let { getDateFromDay(it) }, style = NormalText)
                            Text("Giờ hẹn khám: " + value.time , style = NormalText)
                            Text("Giá khám: ${formatCurrencyVND(value.cost.toString())}", style = NormalText)
                        }
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(bottom = 15.dp),
                        horizontalArrangement = Arrangement.Center
                    ) {
                        if(appointmentVM.status == "Chờ duyệt"|| appointmentVM.status == "Đã duyệt"){
                            Button(
                                onClick = { value.slotId?.let {
                                    value.id?.let { id -> appointmentVM.updateStatus(id,"Đã hủy") }
                                    getScheduleDoctorVM.updateSlotStatus(it,"AVAILABLE")
                                    value.doctorId?.let { it1 -> doctorStatsViewModel.updateAppointment(it1,-1) }
                                    value.doctorId?.let { it1 -> doctorStatsViewModel.updateCall(it1,-1) }
                                } },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = Color(0xFFFF6666),
                                    contentColor = Color.White
                                ),
                                modifier = Modifier
                                    .width(180.dp)
                                    .height(35.dp),
                            ) {
                                Text("Hủy", style = NormalText, fontWeight = FontWeight.Bold)
                            }
                        }
                        else if(appointmentVM.status == "Hoàn thành")
                        {
                            Button(
                                onClick = {
                                    appointmentId = value.id.toString()
                                    doctorId = value.doctorId.toString()
                                    showFeedback = true},
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = Color(0xFF66B2FF),
                                    contentColor = Color.White
                                ),
                                modifier = Modifier
                                    .width(180.dp)
                                    .height(35.dp),
                            ) {
                                Text("Đánh giá", style = NormalText, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }
        if (showFeedback) {
            AlertDialog(
                onDismissRequest = { showFeedback = false },//bấm ngoài màn hình
                dismissButton = {
                    Button(
                        onClick = {
                            showFeedback = false
                        }
                    ) { Text("Hủy", style = NormalText) }
                },
                confirmButton = {
                    if(comment.isNotBlank()&& rating> 0){
                        Button(
                            onClick = {
                                appointmentReviewViewModel.submitReview(appointmentId,doctorId,rating,comment)
                            }
                        ) { Text("Đánh giá", style = NormalText) }
                    }
                },
                title = {
                    Text(
                        text = "Thêm đánh giá về bác sĩ",
                        style = TitleText,
                        modifier = Modifier.padding(5.dp)
                    )
                },
                text = {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(7.dp),
                    ) {

                        Row(
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            for (i in 1..5) {
                                Icon(
                                    imageVector = Icons.Default.Star,
                                    contentDescription = "Star $i",
                                    tint = if (i <= rating) Color(0xFFFFC107) else Color.Gray,
                                    modifier = Modifier
                                        .size(30.dp)
                                        .clickable { rating = i }
                                )
                            }
                        }

                        OutlinedTextField(
                            value = comment,
                            onValueChange = {comment=it},
                            label = {
                                Text(
                                    "Nhận xét về buổi khám",
                                    style = NormalText,
                                    color = Color.Gray
                                )
                            },
                            shape = RoundedCornerShape(16.dp),
                        )
                    }
                }
            )
        }
    }
    DraggableChatButton(chatViewModel,true)
}