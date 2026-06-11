package com.example.dacn1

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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
// Thêm import này để đọc LiveData
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import coil.compose.AsyncImage
import com.example.dacn1.model.DoctorFilter
import com.example.dacn1.viewmodel.client_viewmodel.DoctorStatsViewModel
import com.example.dacn1.viewmodel.client_viewmodel.GetProfiledoctorVM
import com.example.dacn1.viewmodel.client_viewmodel.GetScheduleDoctorVM

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BookingScreen(
    navController: NavController,
    profileDoctorVMGet: GetProfiledoctorVM,
    doctorStatsViewModel: DoctorStatsViewModel,
    getScheduleDoctorVM: GetScheduleDoctorVM
) {

    // Các state lưu trữ
    var search by remember { mutableStateOf("") }
    var filter by remember { mutableStateOf(DoctorFilter()) }

    // Đọc data từ ViewModel
    val listDoctor by profileDoctorVMGet.doctorList.observeAsState(initial = emptyList())
    val checkLoading by profileDoctorVMGet.isLoading.collectAsState()

    // Tự động gọi ViewModel mỗi khi người dùng gõ tìm kiếm HOẶC bấm áp dụng bộ lọc
    LaunchedEffect(search, filter) {
        // Nghỉ 400ms (Debounce) để chống spam khi người dùng đang gõ phím nhanh
        kotlinx.coroutines.delay(400)

        // Gửi cả Từ khóa và Bộ lọc xuống ViewModel
        profileDoctorVMGet.searchAndFilterDoctors(search, filter)
    }

    Scaffold(
        topBar = {
            MyTopAppBar(
                onMenuClick = { navController.navigate(Screen.HOME.route) },
                searchQuery = search,
                onSearchQueryChange = {
                    search = it
                },
                onApplyFilter = {
                    filter = it
                }
            )
        },
    ) { innerPadding ->

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.White)
                .padding(innerPadding),
        ) {
            item {
                if (checkLoading != false) {
                    Box(
                        modifier = Modifier.fillMaxWidth().padding(20.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator()
                    }
                }
            }

            // Dùng trực tiếp listDoctor từ ViewModel, không cần finalList nữa
            items(listDoctor) { doctor ->
                Card(
                    modifier = Modifier.fillMaxWidth().padding(start = 18.dp, end = 18.dp, top = 15.dp)
                        .clickable { navController.navigate("${Screen.PROFILEDOCTORC.route}/${doctor.id}") },
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Card(
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.size(80.dp)
                            ) {
                                if (!doctor.avatar.isNullOrBlank()) {
                                    AsyncImage(
                                        model = doctor.avatar,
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
                            Spacer(modifier = Modifier.width(15.dp))
                            Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                                Text(
                                    text = doctor.name ?: "",
                                    style = NormalText,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "Đang công tác tại " + doctor.workplace,
                                    style = NormalText,
                                    color = Color.Gray
                                )
                                Text(
                                    text = ("Địa điểm " + doctor.address),
                                    style = NormalText,
                                    color = Color(0xFF3399FF)
                                )
                                Text(
                                    text = ("Chuyên khoa " + doctor.specialty),
                                    style = NormalText,
                                    color = Color(0xFF3399FF)
                                )
                            }
                        }
                        Spacer(Modifier.height(5.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Row(
                                modifier = Modifier
                                    .weight(1f)
                                    .background(Color(0xFFE0E0E0), RoundedCornerShape(8.dp))
                                    .padding(horizontal = 4.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Default.DateRange,
                                    contentDescription = "calendar",
                                    modifier = Modifier.size(14.dp)
                                )

                                Spacer(modifier = Modifier.width(4.dp))

                                Text(
                                    text = "${doctor.totalAppointments} lượt đặt khám",
                                    style = NormalText,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp
                                )
                            }
                            Spacer(Modifier.width(5.dp))
                            Row(
                                modifier = Modifier
                                    .weight(1f)
                                    .background(Color(0xFFE0E0E0), RoundedCornerShape(8.dp))
                                    .padding(horizontal = 4.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center
                            ) {
                                Text(
                                    text = "${doctor.avgStar}",
                                    style = NormalText,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp
                                )

                                Spacer(modifier = Modifier.width(4.dp))

                                Icon(
                                    imageVector = Icons.Default.Star,
                                    contentDescription = "star",
                                    modifier = Modifier.size(14.dp)
                                )
                            }
                        }
                        Spacer(Modifier.height(2.dp))
                        Row(modifier = Modifier.fillMaxWidth()) {
                            Button(
                                onClick = { navController.navigate("${Screen.PROFILEDOCTORC.route}/${doctor.id}") },
                                modifier = Modifier.size(35.dp).weight(1f),
                                shape = RoundedCornerShape(10.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = Color(0xFF42A5F5)
                                )
                            ) {
                                Text(
                                    text = "Xem hồ sơ",
                                    style = NormalText,
                                    fontWeight = FontWeight.Bold,
                                    textAlign = TextAlign.Center,
                                )
                            }
                            Spacer(Modifier.width(5.dp))
                            Button(
                                onClick = {
                                    doctor.id?.let { getScheduleDoctorVM.getSchedules(it) }
                                    doctor.id?.let { profileDoctorVMGet.getDoctorById(it) }
                                    navController.navigate(Screen.ATS.route)
                                },
                                modifier = Modifier.size(35.dp).weight(1f),
                                shape = RoundedCornerShape(10.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = Color(0xFF33FF99),
                                )
                            ) {
                                Text(
                                    text = "Đặt lịch",
                                    style = NormalText,
                                    fontWeight = FontWeight.Bold,
                                    textAlign = TextAlign.Center,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}