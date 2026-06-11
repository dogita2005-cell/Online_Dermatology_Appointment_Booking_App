package com.example.dacn1

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.dacn1.viewmodel.client_viewmodel.GetProfiledoctorVM
import com.example.dacn1.viewmodel.client_viewmodel.GetScheduleDoctorVM

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AppointmentTimeScreen(
    navController: NavController,
    getScheduleDoctorVM: GetScheduleDoctorVM,
    profileDoctorVMGet: GetProfiledoctorVM
){
    val profileDoctor by profileDoctorVMGet.selectedDoctor.collectAsState()
    val scheduleDoctor by getScheduleDoctorVM.schedules.collectAsState()
    val selectedSchedule by getScheduleDoctorVM.selectedSchedule.collectAsState()
    val slots by getScheduleDoctorVM.slots.collectAsState()
    val selectSlot by getScheduleDoctorVM.selectedSlot.collectAsState()

    val isLoadingSchedule by getScheduleDoctorVM.isLoading.collectAsState()
    val isLoadingProfile by profileDoctorVMGet.isLoading.collectAsState()


    Scaffold(
        topBar = { TopBarQuestion("Chọn thời gian khám") {navController.popBackStack()}},
        bottomBar = {BottombarAST(navController,"Xác nhận",selectSlot != null,
            onMenuClick = {
                navController.navigate(Screen.ATSV.route)
            })}
    ) { innerPadding ->

        if (isLoadingProfile!= false && isLoadingSchedule != false) {
            Box(
                modifier = Modifier.fillMaxWidth().padding(20.dp),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
        }
        else{
            Column(
                modifier = Modifier.fillMaxSize().background(Color.White).padding(innerPadding)
                    .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                profileDoctor?.name?.let {
                    Text(it,
                        style = TitleText)
                }
                Text("Lịch tư vấn trực tuyến",
                    style = NormalText)

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 10.dp),
                    horizontalArrangement = Arrangement.Center,
                ) {
                    scheduleDoctor.forEach { day ->
                        Box(
                            modifier = Modifier
                                .padding(5.dp)
                                .shadow(6.dp, RoundedCornerShape(12.dp))
                                .background(
                                    if (selectedSchedule?.dayOfWeek == day.dayOfWeek) Color(0xFF00CCCC) else Color.LightGray,
                                    RoundedCornerShape(12.dp)).
                                clickable{
                                    getScheduleDoctorVM.selectSlot(null)
                                    getScheduleDoctorVM.selectSchedule(day)
                                }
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

                Card  (
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFCCE5FF)),//cho màu nền này
                    elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)//đổ bóng á
                ) {
                    Column (modifier = Modifier.fillMaxWidth().padding(10.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)){
                        Text("Tư vấn "+profileDoctor?.specialty,
                            style = NormalText,
                            fontWeight = FontWeight.Bold)

                        Text("- Tư vấn trực tuyến chuyên ${profileDoctor?.specialty} tổng hợp",
                            style = NormalText)

                        Text("Tư vấn trực tuyến với bác sĩ "+profileDoctor?.name,
                            style = NormalText,
                            fontWeight = FontWeight.Bold)

                        if (slots.isNotEmpty()) {
                            Text(
                                "Giá: ${formatCurrencyVND(slots[0].cost.toString())}",
                                style = NormalText,
                                color = Color.Red,
                                fontWeight = FontWeight.Bold
                            )
                        } else {
                            Text(
                                "Chưa có lịch",
                                style = NormalText,
                                color = Color.Gray
                            )
                        }

                        Text("Thời gian",
                            style = NormalText,
                            fontWeight = FontWeight.Bold)

                        FlowRow(
                            modifier = Modifier.padding(
                                bottom = 10.dp,
                                start = 20.dp,
                                top = 0.dp,
                                end = 10.dp
                            ),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalArrangement = Arrangement.spacedBy(5.dp),
                            maxItemsInEachRow = 5
                        ) {
                            slots.forEach { slot ->
                                Box(
                                    modifier = Modifier
                                        .shadow(6.dp, RoundedCornerShape(10.dp))
                                        .background(
                                            when {
                                                slot.idSlot == selectSlot?.idSlot -> Color(0xFF00CCCC)
                                                slot.status == "AVAILABLE" -> Color.White
                                                slot.status == "BOOKED" -> Color(0xFFC0C0C0)
                                                slot.status == "CANCEL" -> Color(0xFFFFFF66)
                                                else -> Color.Gray
                                            },
                                            RoundedCornerShape(10.dp)
                                        )
                                        .clickable {
                                            if (slot.status == "AVAILABLE") {
                                                getScheduleDoctorVM.selectSlot(slot)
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
                    }
                }
            }
        }
    }
}