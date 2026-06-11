package com.example.dacn1.doctorui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Event
import androidx.compose.material.icons.filled.MedicalServices
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Payment
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.dacn1.DraggableChatButton
import com.example.dacn1.MenuDoctor
import com.example.dacn1.NormalText
import com.example.dacn1.TabHistoryDoctor
import com.example.dacn1.TitleText
import com.example.dacn1.formatCurrencyVND
import com.example.dacn1.getDateFromDay
import com.example.dacn1.viewmodel.ChatViewModel
import com.example.dacn1.viewmodel.client_viewmodel.DoctorStatsViewModel
import com.example.dacn1.viewmodel.doctor_viewmodel.AppointmentDoctorVM
import com.example.dacn1.viewmodel.doctor_viewmodel.ScheduleDoctorVM

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppointmentStatusScreen (
    navController: NavController,
    appointmentDoctorVM: AppointmentDoctorVM,
    chatViewModel: ChatViewModel,
    scheduleDoctorVM: ScheduleDoctorVM,
    doctorStatsViewModel: DoctorStatsViewModel
) {
    var checkMenu by remember { mutableStateOf(false) }
    var search by remember { mutableStateOf("") }

    val list by appointmentDoctorVM.appointments.collectAsState()

    LaunchedEffect(Unit) {
        appointmentDoctorVM.loadAppointments()
    }

    LaunchedEffect(appointmentDoctorVM.status) {
        appointmentDoctorVM.loadAppointments()
    }

    val isLoading by appointmentDoctorVM.loading.collectAsState()

    val filteredList = list.filter { appointment ->
        val patientName = appointment.patientName?.lowercase() ?: ""
        val symptom = appointment.symptom?.lowercase() ?: ""
        val query = search.lowercase().trim()

        patientName.contains(query) || symptom.contains(query)
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Scaffold(
            topBar = {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color.White)
                ) {
                    TopAppBar(
                        title = {
                            Text(
                                "Các ca đã đặt",
                                style = TitleText
                            )
                        },
                        navigationIcon = {
                            IconButton(onClick = { checkMenu = true }) {
                                Icon(Icons.Default.Menu, contentDescription = "Menu")
                            }
                        },
                        colors = TopAppBarDefaults.topAppBarColors(
                            containerColor = Color.Transparent
                        )
                    )
                    TabHistoryDoctor(appointmentDoctorVM)

                    Box(modifier = Modifier.padding(horizontal = 18.dp, vertical = 10.dp)) {
                        com.example.dacn1.SearchBox( // Gọi đúng Composable SearchBox của bạn
                            placeholder = "Tìm tên bệnh nhân, triệu chứng...",
                            searchQuery = search,
                            onSearchQueryChange = { search = it },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            },
        ) { innerPadding ->
            LazyColumn(
                modifier = Modifier.fillMaxSize().background(Color.White).padding(innerPadding),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {

                item {
                    if (isLoading) {
                        Box(
                            modifier = Modifier.fillMaxWidth().padding(20.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator()
                        }
                    }
                }

                items(filteredList) { value ->
                    Card(
                        modifier = Modifier.fillMaxWidth()
                            .padding(start = 18.dp, end = 18.dp, top = 15.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
                    )
                    {
                        Column(
                            modifier = Modifier.fillMaxWidth().padding(15.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        )
                        {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(5.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Default.AccountCircle,
                                    contentDescription = "User Avatar",
                                    tint = Color(0xFF1976D2)
                                )
                                Text(
                                    "Tên người khám:",
                                    style = NormalText,
                                    fontWeight = FontWeight.Bold
                                )
                                value.patientName?.let { Text(it, style = NormalText) }
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(5.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Event,
                                    contentDescription = "Date",
                                    tint = Color(0xFF1976D2)
                                )
                                Text("Ngày khám:", style = NormalText, fontWeight = FontWeight.Bold)
                                value.dayOfWeek?.let { Text(getDateFromDay(it), style = NormalText) }
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(5.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Default.AccessTime,
                                    contentDescription = "Time",
                                    tint = Color(0xFF1976D2)
                                )
                                Text("Giờ khám:", style = NormalText, fontWeight = FontWeight.Bold)
                                Text(value.time + " h", style = NormalText)
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(5.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Payment,
                                    contentDescription = "Money",
                                    tint = Color(0xFF1976D2)
                                )
                                Text("Giá khám:", style = NormalText, fontWeight = FontWeight.Bold)
                                Text(formatCurrencyVND(value.cost.toString()), style = NormalText)
                            }

                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.MedicalServices,
                                    contentDescription = "Medical",
                                    tint = Color(0xFF1976D2)
                                )
                                Text(
                                    "Triệu chứng: ",
                                    style = NormalText,
                                    fontWeight = FontWeight.Bold
                                )
                                value.symptom?.let {
                                    Text(
                                        text = it,
                                        style = NormalText,
                                    )
                                }
                            }
                            Column(
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                if(appointmentDoctorVM.status=="Chờ duyệt" || appointmentDoctorVM.status=="Đã duyệt"){
                                    Row(
                                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        if(appointmentDoctorVM.status=="Chờ duyệt"){
                                            Button(
                                                onClick = { value.id?.let { appointmentDoctorVM.updateStatus(it,"Đã duyệt") } },
                                                colors = ButtonDefaults.buttonColors(
                                                    containerColor = Color(0xFF4CAF50),
                                                    contentColor = Color.White
                                                ),
                                                shape = RoundedCornerShape(12.dp),
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .height(40.dp)
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Default.CheckCircle,
                                                    contentDescription = null
                                                )
                                                Spacer(modifier = Modifier.width(6.dp))
                                                Text(
                                                    "Duyệt",
                                                    style = NormalText,
                                                    fontWeight = FontWeight.Bold
                                                )
                                            }
                                        }

                                        if(appointmentDoctorVM.status=="Đã duyệt"){
                                            Button(
                                                onClick = { value.id?.let { appointmentDoctorVM.updateStatus(it,"Hoàn thành")}
                                                     value.slotId?.let { scheduleDoctorVM.updateSlotStatus(it,"AVAILABLE")}},
                                                colors = ButtonDefaults.buttonColors(
                                                    containerColor = Color(0xFF4CAF50),
                                                    contentColor = Color.White
                                                ),
                                                shape = RoundedCornerShape(12.dp),
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .height(40.dp)
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Default.CheckCircle,
                                                    contentDescription = null
                                                )
                                                Spacer(modifier = Modifier.width(6.dp))
                                                Text(
                                                    "Hoàn thành",
                                                    style = NormalText,
                                                    fontWeight = FontWeight.Bold
                                                )
                                            }
                                        }

                                        Button(
                                            onClick = { value.id?.let { appointmentDoctorVM.updateStatus(it,"Đã hủy") }
                                                value.slotId?.let { scheduleDoctorVM.updateSlotStatus(it,"AVAILABLE") }
                                                value.doctorId?.let { it1 -> doctorStatsViewModel.updateAppointment(it1,-1) }
                                                value.doctorId?.let { it1 -> doctorStatsViewModel.updateCall(it1,-1) }},
                                            colors = ButtonDefaults.buttonColors(
                                                containerColor = Color(0xFFE53935),
                                                contentColor = Color.White
                                            ),
                                            shape = RoundedCornerShape(12.dp),
                                            modifier = Modifier
                                                .weight(1f)
                                                .height(40.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Cancel,
                                                contentDescription = null
                                            )
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text(
                                                "Hủy",
                                                style = NormalText,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                    }
                                    Spacer(modifier = Modifier.height(10.dp))
                                }

                                Button(
                                    onClick = {
                                        val patientName = value.patientName ?: return@Button
                                        val doctorId = value.doctorId ?: return@Button
                                        val doctorName = value.nameDoctor ?: return@Button

                                        chatViewModel.createOrGetConversation(
                                            patientId = value.userId!!,
                                            patientName = patientName,
                                            doctorId = doctorId,
                                            doctorName = doctorName,
                                            isPatient = false
                                        )
                                    },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = Color(0xFF00ACC1),
                                        contentColor = Color.White
                                    ),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(40.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Chat,
                                        contentDescription = null
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        "Nhắn tin",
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
    if (checkMenu) {
        MenuDoctor(checkMenu = checkMenu, navController) { checkMenu = false }
    }
    DraggableChatButton(chatViewModel,false)
}