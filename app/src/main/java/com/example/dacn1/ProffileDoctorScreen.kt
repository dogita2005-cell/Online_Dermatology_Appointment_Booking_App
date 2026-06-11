package com.example.dacn1

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Divider
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import coil.compose.AsyncImage
import com.example.dacn1.viewmodel.client_viewmodel.AppointmentReviewViewModel
import com.example.dacn1.viewmodel.client_viewmodel.DoctorStatsViewModel
import com.example.dacn1.viewmodel.client_viewmodel.GetProfiledoctorVM
import com.example.dacn1.viewmodel.client_viewmodel.GetScheduleDoctorVM

@Composable
fun ProfileDoctorScreen(
    navController: NavController,
    profileDoctorVMGet: GetProfiledoctorVM,
    getScheduleDoctorVM: GetScheduleDoctorVM,
    appointmentReviewViewModel: AppointmentReviewViewModel,
    doctorStatsViewModel: DoctorStatsViewModel,
    idDoctor: String
){
    // Xem thêm thông tin bác sĩ
    var expanded by remember { mutableStateOf(false) }
    var expandedCommnet by remember { mutableStateOf(false) }
    var expandedAST by remember { mutableStateOf(false) }


    LaunchedEffect(Unit) {
        profileDoctorVMGet.getDoctorById(idDoctor)
        getScheduleDoctorVM.getSchedules(idDoctor)
        appointmentReviewViewModel.loadReviews(idDoctor)
        doctorStatsViewModel.loadStats(idDoctor)
    }

    val profileDoctor by profileDoctorVMGet.selectedDoctor.collectAsState()
    val scheduleDoctor by getScheduleDoctorVM.schedules.collectAsState()
    val selectedSchedule by getScheduleDoctorVM.selectedSchedule.collectAsState()
    val slots by getScheduleDoctorVM.slots.collectAsState()
    val isLoading by getScheduleDoctorVM.isLoading.collectAsState()



    Scaffold(
        topBar = { TopBarQuestion("Thông tin bác sĩ") {navController.navigate(Screen.BOOKING.route)}},
    ) { innerPadding ->
        if (profileDoctor==null && doctorStatsViewModel.isLoading) {
            Box(
                modifier = Modifier.fillMaxWidth().padding(20.dp),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
        }
        else{
            Column(
                modifier = Modifier.fillMaxSize().background(Color.White).padding(innerPadding).verticalScroll(rememberScrollState())
            ) {
                Column(modifier = Modifier.fillMaxWidth().shadow(
                    elevation = 8.dp,
                    shape = RoundedCornerShape(12.dp),
                    clip = false
                ).background(Color.White, shape = RoundedCornerShape(12.dp)))
                {
                    Row (modifier = Modifier.fillMaxWidth().padding(10.dp)){
                        Card(
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.size(height = 80.dp, width = 120.dp).padding(start = 15.dp)
                        ) {
                            if (!profileDoctor?.avatar.isNullOrBlank()) {
                                AsyncImage(
                                    model = profileDoctor?.avatar,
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
                        Spacer(Modifier.width(15.dp))
                        Column (verticalArrangement = Arrangement.spacedBy(5.dp)){
                            Text(
                                text = "Bác sĩ ${profileDoctor?.name ?: ""}",
                                style = NormalText,
                                fontWeight = FontWeight.Bold
                            )

                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    text = " ${doctorStatsViewModel.stats?.avgStar}",
                                    style = NormalText,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp
                                )
                                Spacer(modifier = Modifier.width(4.dp))

                                Icon(
                                    imageVector = Icons.Default.Star,
                                    contentDescription = "star",
                                    modifier = Modifier.size(14.dp) // nhỏ hơn cho cân đối
                                )

                                Spacer(modifier = Modifier.width(4.dp))

                                Text("( ${doctorStatsViewModel.stats?.totalReviews} lượt đánh giá )",
                                    style = NormalText,
                                    color = Color.LightGray)
                            }
                            profileDoctor?.specialty?.let {
                                Text(
                                    text = it,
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

                            Text(
                                text = "Giá khám: ${formatCurrencyVND(selectedSchedule?.cost.toString())}",
                                style = NormalText,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 10.dp)
                    ) {
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text("Lượt hẹn khám",
                                style = NormalText,
                                color = Color.LightGray)

                            Text(" ${doctorStatsViewModel.stats?.totalAppointments}",
                                style = NormalText,
                                fontWeight = FontWeight.Bold)
                        }

                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text("Lượt gọi khám",
                                style = NormalText,
                                color = Color.LightGray)

                            Text(" ${doctorStatsViewModel.stats?.totalCalls}",
                                style = NormalText,
                                fontWeight = FontWeight.Bold)
                        }

                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text("Lượt tư vấn",
                                style = NormalText,
                                color = Color.LightGray)

                            Text(" ${doctorStatsViewModel.stats?.totalConsults}",
                                style = NormalText,
                                fontWeight = FontWeight.Bold)
                        }
                    }
                }

                Spacer(Modifier.height(10.dp))
                Column (
                    modifier = Modifier.fillMaxWidth()
                        .shadow(
                            elevation = 8.dp,
                            shape = RoundedCornerShape(12.dp),
                            clip = false
                        )
                        .background(Color.White, shape = RoundedCornerShape(12.dp))
                ) {
                    Column(modifier = Modifier.fillMaxWidth().padding(15.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp))
                    {
                        Text("Thông tin bác sĩ",
                            style = NormalText,
                            fontWeight = FontWeight.Bold,)

                        Column(modifier = Modifier.padding(start = 10.dp)) {
                            profileDoctor?.experience?.let {
                                Text(
                                    text = it,
                                    style = NormalText,
                                    maxLines = if (expanded) Int.MAX_VALUE else 2,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }

                            Text(
                                text = if (expanded) "Thu gọn" else "Xem thêm",
                                style = NormalText,
                                color = Color(0xFF6A9CFD),
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp,
                                modifier = Modifier
                                    .padding(top = 4.dp)
                                    .clickable {
                                        expanded = !expanded
                                    }
                            )
                        }
                    }
                }


                Spacer(Modifier.height(10.dp))
                Column (
                    modifier = Modifier.fillMaxWidth()
                        .shadow(
                            elevation = 8.dp,
                            shape = RoundedCornerShape(12.dp),
                            clip = false
                        )
                        .background(Color.White, shape = RoundedCornerShape(12.dp))
                ) {
                    Text("Địa điểm công tác",
                        style = NormalText,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.fillMaxWidth().padding(top = 15.dp, bottom = 0.dp, start = 15.dp))

                    Card  (
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 10.dp),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFFCCE5FF)),//cho màu nền này
                        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)//đổ bóng á
                    ) {
                        Column(
                            modifier = Modifier.fillMaxWidth().padding(10.dp),
                            verticalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Text(
                                "Phòng khám Skiles",
                                style = NormalText,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                "Địa điểm công tác chính "+ profileDoctor?.workplace+
                                        ", thành phố "+profileDoctor?.address +", đường "+ profileDoctor?.street,
                                style = NormalText
                            )
                        }
                    }
                    Row(modifier = Modifier.fillMaxWidth().padding(start = 15.dp, top = 10.dp)){
                        Text("Tư vấn trực tuyến",
                            style = NormalText,
                            fontWeight = FontWeight.Bold)
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 15.dp),
                    ) {
                        scheduleDoctor.forEach { day ->
                            Box(
                                modifier = Modifier
                                    .padding(5.dp).clickable{getScheduleDoctorVM.selectSchedule(day)}
                                    .shadow(6.dp, RoundedCornerShape(12.dp))
                                    .background(
                                        if (selectedSchedule?.dayOfWeek == day.dayOfWeek) Color(0xFF00CCCC) else Color.LightGray,
                                        RoundedCornerShape(12.dp)).clickable{getScheduleDoctorVM.selectSchedule(day)}
                            ) {
                                Column(modifier = Modifier.padding(10.dp)) {

                                    Text(
                                        day.dayOfWeek!!,
                                        style = NormalText,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White
                                    )

                                    Spacer(Modifier.height(5.dp))

                                    Text(
                                        getDateFromDay(day.dayOfWeek!!),
                                        style = NormalText,
                                        color = Color.White
                                    )
                                }
                            }
                        }
                    }
                    Row(
                        modifier = Modifier
                            .padding(horizontal = 20.dp, vertical = 10.dp)
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        slots.forEach { slot ->
                            Box(
                                modifier = Modifier
                                    .shadow(6.dp, RoundedCornerShape(10.dp))
                                    .background(
                                        when {
                                            slot.status == "AVAILABLE" -> Color.White
                                            slot.status == "BOOKED" -> Color(0xFFC0C0C0)
                                            slot.status == "CANCEL" -> Color(0xFFFFFF66)
                                            else -> Color.Gray
                                        },
                                        RoundedCornerShape(10.dp)
                                    )
                                    .clickable {
                                        if (slot.status == "AVAILABLE")
                                        {
                                            getScheduleDoctorVM.selectSlot(slot)
                                            navController.navigate(Screen.ATSV.route)
                                        }

                                    }
                            ){
                                Text(
                                    text = slot.startTime ?: "",
                                    modifier = Modifier.padding(10.dp),
                                    style = NormalText,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                    Row (modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center){
                        Text(
                            text = "Xem tất cả lịch",
                            style = NormalText,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF6A9CFD),
                            modifier = Modifier
                                .padding(bottom = 20.dp)
                                .clickable {
                                    getScheduleDoctorVM.selectSlot(null)
                                    navController.navigate(Screen.ATS.route)
                                }
                        )
                    }
                }
                Spacer(Modifier.height(10.dp))
                Column(
                    modifier = Modifier.fillMaxWidth()
                        .shadow(
                            elevation = 8.dp,
                            shape = RoundedCornerShape(12.dp),
                            clip = false
                        )
                        .background(Color.White, shape = RoundedCornerShape(12.dp,12.dp,0.dp,0.dp))
                ) {
                    Text(
                        "Đánh giá từ người khám",
                        style = NormalText,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 15.dp, start = 15.dp)
                    )

                    val visibleReviews =
                        if (expandedCommnet)
                            appointmentReviewViewModel.reviews
                        else
                            appointmentReviewViewModel.reviews.take(3)

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 10.dp, bottom = 10.dp),
                        verticalArrangement = Arrangement.spacedBy(7.dp)
                    ) {

                        visibleReviews.forEach { review ->

                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(10.dp)
                            ) {

                                Divider(
                                    color = Color.LightGray,
                                    thickness = 1.dp
                                )

                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(start = 20.dp),
                                    verticalArrangement = Arrangement.spacedBy(5.dp)
                                ) {

                                    review.userName?.let {
                                        Text(
                                            text = it,
                                            style = NormalText,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.padding(top = 7.dp)
                                        )
                                    }

                                    Row {
                                        review.star?.let {
                                            repeat(it) {
                                                Icon(
                                                    imageVector = Icons.Default.Star,
                                                    contentDescription = "star",
                                                    tint = Color(0xFFFFC107),
                                                    modifier = Modifier.size(14.dp)
                                                )
                                            }
                                        }
                                    }

                                    review.comment?.let {
                                        Text(
                                            text = it,
                                            style = NormalText
                                        )
                                    }

                                    review.createdAt?.let {
                                        Text(
                                            text = formatDate(it),
                                            style = NormalText,
                                            color = Color.LightGray
                                        )
                                    }
                                }
                            }
                        }

                        // footer
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Text(
                                text = if (expandedCommnet) "Thu nhỏ" else "Xem tất cả đánh giá",
                                style = NormalText,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF6A9CFD),
                                modifier = Modifier
                                    .padding(10.dp)
                                    .clickable {
                                        expandedCommnet = !expandedCommnet
                                    }
                            )
                        }
                    }
                }
            }
        }
    }
}
