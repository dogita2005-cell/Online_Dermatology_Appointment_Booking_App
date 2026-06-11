package com.example.dacn1.doctorui

import android.app.Application
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.dacn1.MenuDoctor
import com.example.dacn1.NormalText
import com.example.dacn1.R
import com.example.dacn1.TitleText
import com.example.dacn1.formatCurrencyVND
import com.example.dacn1.getDateFromDay
import com.example.dacn1.viewmodel.SessionManager
import com.example.dacn1.viewmodel.doctor_viewmodel.DashboardVM
import com.himanshoe.charty.pie.PieChart
import com.himanshoe.charty.pie.config.PieData
import com.patrykandpatrick.vico.compose.axis.horizontal.bottomAxis
import com.patrykandpatrick.vico.compose.axis.vertical.startAxis
import com.patrykandpatrick.vico.compose.chart.Chart
import com.patrykandpatrick.vico.compose.chart.column.columnChart
import com.patrykandpatrick.vico.compose.chart.line.lineChart
import com.patrykandpatrick.vico.core.component.shape.LineComponent
import com.patrykandpatrick.vico.core.component.shape.Shapes
import com.patrykandpatrick.vico.core.entry.ChartEntryModelProducer
import com.patrykandpatrick.vico.core.entry.FloatEntry
import com.patrykandpatrick.vico.core.entry.entriesOf
import com.zegocloud.uikit.prebuilt.call.invite.ZegoUIKitPrebuiltCallInvitationConfig
import com.zegocloud.uikit.prebuilt.call.invite.ZegoUIKitPrebuiltCallInvitationService

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(
    navController: NavController,
    sessionManager: SessionManager,
    dashboardVM: DashboardVM
) {
    var checkMenu by remember { mutableStateOf(false) }
    val context = LocalContext.current
    val user by sessionManager.currentUser.collectAsState()

    val uiState by dashboardVM.uiState.collectAsState()
    val isLoading by dashboardVM.isLoading.collectAsState()

    LaunchedEffect(user?.id) {
        user?.let { currentUser ->
            currentUser.id?.let { dashboardVM.loadData(it) }

            val application = context.applicationContext as Application
            val config = ZegoUIKitPrebuiltCallInvitationConfig()
            ZegoUIKitPrebuiltCallInvitationService.init(
                application,
                984986738,
                "528b63815f2e067c53f79898d1d151c97216261f7fd156883dd2cd92c75e620e",
                currentUser.id,
                currentUser.name,
                config
            )
        }
    }

    Box(modifier = Modifier.fillMaxSize().background(color = Color.White)) {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = { Text("Bảng tổng quan", style = TitleText, fontSize = 17.sp) },
                    navigationIcon = {
                        IconButton(onClick = { checkMenu = true }) {
                            Icon(Icons.Default.Menu, contentDescription = "Menu")
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent)
                )
            }
        ) { innerPadding ->
            if (isLoading) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = Color(0xFF2196F3))
                }
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                        .padding(horizontal = 15.dp)
                        .verticalScroll(rememberScrollState())
                ) {
                    // --- DỮ LIỆU THẬT CHO CARD THÔNG SỐ ---
                    DashboardCard(
                        title = "Doanh thu ngày",
                        icon = R.drawable.icon_money2,
                        // Hiển thị doanh thu đã tính từ Repo (Hoàn thành + Đã duyệt)
                        value = formatCurrencyVND(uiState.dailyRevenue.toString())
                    )
                    DashboardCard(
                        title = "Ca đặt khám hôm nay",
                        icon = R.drawable.calendarcolor,
                        value = "${uiState.todayAppointments}"
                    )
                    DashboardCard(
                        title = "Tổng bệnh nhân",
                        icon = R.drawable.patientcolor,
                        value = "${uiState.totalPatients}"
                    )

                    Spacer(Modifier.height(20.dp))
                    Text("Lịch khám mới nhất", style = TitleText)
                    Spacer(Modifier.height(15.dp))

                    // --- BẢNG DANH SÁCH CA KHÁM MỚI NHẤT ---
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        elevation = CardDefaults.cardElevation(4.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White)
                    ) {
                        Column {
                            Row(Modifier.fillMaxWidth().padding(16.dp)) {
                                Text("Mã khám", Modifier.weight(0.8f), fontWeight = FontWeight.Bold, style = NormalText)
                                Text("Bệnh nhân", Modifier.weight(1.2f), fontWeight = FontWeight.Bold, style = NormalText)
                                Text("Trạng thái", Modifier.weight(1f), fontWeight = FontWeight.Bold, style = NormalText)
                            }
                            Divider(color = Color(0xFFF0F0F0))

                            if (uiState.recentAppointments.isEmpty()) {
                                Text(
                                    "Chưa có lịch khám",
                                    modifier = Modifier.padding(16.dp).align(Alignment.CenterHorizontally),
                                    style = NormalText, color = Color.Gray
                                )
                            } else {
                                uiState.recentAppointments.forEach { item ->
                                    Row(
                                        Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(item.id?.takeLast(5) ?: "", Modifier.weight(0.8f), style = NormalText)

                                        Column(Modifier.weight(1.2f)) {
                                            Text(item.patientName ?: "N/A", style = NormalText, fontWeight = FontWeight.SemiBold)
                                            val dateStr = getDateFromDay(item.dayOfWeek ?: "")
                                            Text("${item.dayOfWeek} ($dateStr)", fontSize = 11.sp, color = Color.Gray)
                                        }

                                        // 🔥 MÀU XANH LÁ CHO "ĐÃ DUYỆT" VÀ "HOÀN THÀNH"
                                        Text(
                                            text = item.status ?: "",
                                            Modifier.weight(1f),
                                            style = NormalText,
                                            color = when(item.status) {
                                                "Chờ duyệt" -> Color(0xFFFFA500) // Màu Cam
                                                "Đã duyệt", "Hoàn thành" -> Color(0xFF4CAF50) // Màu Xanh lá (Đẹp)
                                                "Đã hủy" -> Color.Red
                                                else -> Color.Black
                                            },
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                    Divider(color = Color(0xFFF8F8F8))
                                }
                            }
                        }
                    }

                    Spacer(Modifier.height(25.dp))
                    Text("Bảng thống kê", style = TitleText)
                    Spacer(Modifier.height(15.dp))

                    // 🔥 CẬP NHẬT TIÊU ĐỀ BIỂU ĐỒ THEO LOGIC 7 NGÀY
                    ComposeLineChartReal(uiState.weeklyRevenue)
                    BarChartExampleReal(uiState.weeklyPatients)
                    TicketTypePieChartReal(uiState.pieRatio)

                    Spacer(Modifier.height(30.dp))
                }
            }
        }

        if (checkMenu) {
            MenuDoctor(checkMenu = checkMenu, navController = navController) {
                checkMenu = false
            }
        }
    }
}

// ================= THÀNH PHẦN CARD THỐNG KÊ =================

@Composable
fun DashboardCard(title: String, icon: Int, value: String) {
    Card(
        modifier = Modifier.fillMaxWidth().padding(vertical = 5.dp),
        elevation = CardDefaults.cardElevation(2.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
    ) {
        Row(
            Modifier.fillMaxWidth().padding(20.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Image(painterResource(icon), null, modifier = Modifier.size(45.dp))
            Spacer(Modifier.width(20.dp))
            Column {
                Text(title, style = NormalText, fontSize = 14.sp, color = Color.Gray)
                Text(value, fontWeight = FontWeight.Bold, style = NormalText, fontSize = 18.sp)
            }
        }
    }
}

// ================= CÁC BIỂU ĐỒ (DỮ LIỆU ĐỘNG) =================

@Composable
fun ComposeLineChartReal(data: List<Float>) {
    if (data.isEmpty()) return
    val entries = data.mapIndexed { index, value -> index.toFloat() to value }.let { entriesOf(*it.toTypedArray()) }
    val chartEntryModelProducer = ChartEntryModelProducer(entries)

    Card(
        modifier = Modifier.fillMaxWidth().padding(bottom = 15.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(4.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            // 🔥 Đổi Title cho đúng logic 7 ngày gần nhất
            Text(text = "Biến động doanh thu 7 ngày qua", style = NormalText, fontSize = 15.sp, fontWeight = FontWeight.Bold)
            Chart(
                chart = lineChart(),
                chartModelProducer = chartEntryModelProducer,
                startAxis = startAxis(),
                bottomAxis = bottomAxis(),
                modifier = Modifier.fillMaxWidth().height(200.dp).padding(top = 15.dp)
            )
        }
    }
}

@Composable
fun BarChartExampleReal(dataList: List<Float>) {
    if (dataList.isEmpty()) return
    val data = dataList.mapIndexed { index, value -> FloatEntry(index.toFloat(), value) }
    val chartEntryModelProducer = ChartEntryModelProducer(data)
    val days = listOf("T2", "T3", "T4", "T5", "T6", "T7", "CN")

    Card(
        modifier = Modifier.fillMaxWidth().padding(bottom = 15.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(4.dp)
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(vertical = 15.dp)) {
            Text(text = "Tần suất bệnh nhân theo tuần", style = NormalText, fontSize = 15.sp, fontWeight = FontWeight.Bold)
            Chart(
                chart = columnChart(
                    columns = listOf(
                        LineComponent(
                            color = Color(0xFF2196F3).toArgb(),
                            thicknessDp = 24f,
                            shape = Shapes.roundedCornerShape(4, 4, 0, 0)
                        )
                    )
                ),
                chartModelProducer = chartEntryModelProducer,
                startAxis = startAxis(valueFormatter = { value, _ -> value.toInt().toString() }),
                bottomAxis = bottomAxis(valueFormatter = { value, _ ->
                    days.getOrNull(value.toInt()) ?: ""
                }),
                modifier = Modifier.fillMaxWidth().height(200.dp).padding(top = 15.dp, start = 15.dp, end = 15.dp),
            )
        }
    }
}

@Composable
fun TicketTypePieChartReal(ratio: Pair<Float, Float>) {
    val total = ratio.first + ratio.second
    val finalRatio = if (total == 0f) Pair(1f, 1f) else ratio

    val data = listOf(
        PieData(finalRatio.first, Color(0xFF2196F3)),
        PieData(finalRatio.second, Color(0xFFFF5252))
    )

    Card(
        modifier = Modifier.fillMaxWidth().padding(bottom = 15.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(4.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(text = "Tỉ lệ Khám mới (Xanh) / Tái khám (Đỏ)", style = NormalText, fontSize = 15.sp, fontWeight = FontWeight.Bold)
            PieChart(
                pieData = data,
                modifier = Modifier.size(240.dp).padding(15.dp)
            )
        }
    }
}