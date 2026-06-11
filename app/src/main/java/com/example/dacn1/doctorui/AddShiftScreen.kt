package com.example.dacn1.doctorui

import android.util.Log
import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.dacn1.BottombarAST
import com.example.dacn1.DateTimeRangePicker
import com.example.dacn1.MenuDoctor
import com.example.dacn1.NormalText
import com.example.dacn1.R
import com.example.dacn1.Screen
import com.example.dacn1.TitleText
import com.example.dacn1.formatCurrencyVND
import com.example.dacn1.getDateFromDay
import com.example.dacn1.viewmodel.doctor_viewmodel.ProfileDoctorVM
import com.example.dacn1.viewmodel.doctor_viewmodel.ScheduleDoctorVM

@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
@Composable
fun AddShiftScreen(
    navController: NavController,
    scheduleDoctorVM: ScheduleDoctorVM,
    profileDoctorVM: ProfileDoctorVM
) {
    var checkMenu by remember { mutableStateOf(false) }
    var showAddSchedule by remember { mutableStateOf(false) }
    var showDeleteSchedule by remember { mutableStateOf(false) }
    var showUpdateSchedule by remember { mutableStateOf(false) }
    var selectedSlotId by remember { mutableStateOf<String?>(null) }

    var chekOnTime by remember { mutableStateOf("") }
    var statusTime by remember { mutableStateOf("") }
    val context = LocalContext.current
    LaunchedEffect(Unit) {
        profileDoctorVM.loadProfile()
    }

    val schedules by scheduleDoctorVM.schedules.collectAsState(emptyList())
    val slots by scheduleDoctorVM.slots.collectAsState(emptyList())

    val selectedSchedule by scheduleDoctorVM.selectedSchedule.collectAsState()

// ======================
// 1. LOAD SCHEDULES (chỉ 1 lần)
// ======================

    LaunchedEffect(Unit) {
        scheduleDoctorVM.getSchedules()
    }


// ======================
// ADD RESULT
// ======================
    val checkAddSchedule by scheduleDoctorVM.checkAdd.collectAsState()

    LaunchedEffect(checkAddSchedule) {
        when (checkAddSchedule) {
            false -> Toast.makeText(context, "Kiểm tra lại thông tin", Toast.LENGTH_SHORT).show()
            true -> {
                Toast.makeText(context, "đã thêm thành công", Toast.LENGTH_SHORT).show()
                showAddSchedule = false
            }
            else -> {}
        }
        scheduleDoctorVM.resetAddState()
    }

// ======================
// UPDATE RESULT
// ======================
    val updateState by scheduleDoctorVM.updateState.collectAsState()

    LaunchedEffect(updateState) {
        when (updateState) {
            true -> {
                Toast.makeText(context, "Cập nhật thành công", Toast.LENGTH_SHORT).show()
                showUpdateSchedule = false
            }
            false -> Toast.makeText(context, "Cập nhật thất bại", Toast.LENGTH_SHORT).show()
            else -> {}
        }
        scheduleDoctorVM.resetUpdateState()
    }

// ======================
// DELETE RESULT
// ======================
    val deleteState by scheduleDoctorVM.deleteState.collectAsState()

    LaunchedEffect(deleteState) {
        when (deleteState) {
            true -> {
                Toast.makeText(context, "Xóa thành công", Toast.LENGTH_SHORT).show()
                showDeleteSchedule = false
            }

            false -> Toast.makeText(context, "Xóa thất bại, kiểm tra lại thông tin trùng ngày không?", Toast.LENGTH_SHORT).show()
            else -> {}
        }

        scheduleDoctorVM.resetDeleteState()
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Scaffold(
            topBar = {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color.White) // Đặt màu nền giống TopAppBar để nhìn liền thành 1 khối
                ) {
                    TopAppBar(
                        title = {
                            Text(
                                "Lịch làm việc",
                                style = TitleText
                            )
                        },
                        navigationIcon = {
                            IconButton(onClick = { checkMenu = true }) {
                                Icon(Icons.Default.Menu, contentDescription = "back")
                            }
                        },
                        colors = TopAppBarDefaults.topAppBarColors(
                            containerColor = Color.Transparent
                        )
                    )
                }
            },
            bottomBar = {
                BottombarAST(
                    navController,
                    if(!statusTime.isNotBlank()) "Cập nhật trạng thái" else statusTime,
                    chekOnTime.isNotBlank(),
                    onMenuClick = { scheduleDoctorVM.updateSlotStatus(chekOnTime, statusTime)
                    chekOnTime=""
                    selectedSlotId=null})
            },
            floatingActionButton = {
                FloatingActionButton(
                    onClick = { showAddSchedule = true },
                    containerColor = Color.White, // Màu nền trắng
                    shape = CircleShape
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.addschedule),
                        contentDescription = null,
                        modifier = Modifier.size(60.dp).padding(10.dp)
                    )
                }
            }
        ) { innerPadding ->
            Column(
                modifier = Modifier.fillMaxSize().background(Color.White).padding(innerPadding)
                    .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    profileDoctorVM.name,
                    style = TitleText
                )
                Text(
                    "Lịch tư vấn trực tuyến",
                    style = NormalText
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 10.dp),
                    horizontalArrangement = Arrangement.Center,
                ) {
                    schedules.forEach { day ->
                        Box(
                            modifier = Modifier
                                .padding(5.dp)
                                .shadow(6.dp, RoundedCornerShape(12.dp))
                                .background(
                                    if (selectedSchedule?.dayOfWeek == day.dayOfWeek) Color(0xFF00CCCC) else Color.LightGray,
                                    RoundedCornerShape(12.dp)).clickable{scheduleDoctorVM.selectSchedule(day)}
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

                if (slots.isNotEmpty() && selectedSchedule!!.idDoc != null){
                    Card(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFFCCE5FF)),//cho màu nền này
                        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)//đổ bóng á
                    ) {
                        Column(
                            modifier = Modifier.fillMaxWidth().padding(10.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                "Tư vấn "+profileDoctorVM.specialty,
                                style = NormalText,
                                fontWeight = FontWeight.Bold
                            )

                            Text(
                                "- Tư vấn trực tuyến chuyên "+profileDoctorVM.specialty+ " tổng hợp",
                                style = NormalText
                            )

                            Text(
                                "Tư vấn trực tuyến với bác sĩ "+profileDoctorVM.name,
                                style = NormalText,
                                fontWeight = FontWeight.Bold
                            )

                            Text(
                                formatCurrencyVND(slots[0].cost.toString()),
                                style = NormalText,
                                color = Color.Red,
                                fontWeight = FontWeight.Bold
                            )

                            Text(
                                "Thời gian",
                                style = NormalText,
                                fontWeight = FontWeight.Bold
                            )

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
                                                    slot.idSlot == selectedSlotId -> Color(0xFF00CCCC)
                                                    slot.status == "AVAILABLE" -> Color.White
                                                    slot.status == "CANCEL" -> Color(0xFFFFFF66)
                                                    else -> Color.Gray
                                                },
                                                RoundedCornerShape(10.dp)
                                            )
                                            .clickable {
                                                if (slot.status == "AVAILABLE") {
                                                    selectedSlotId = slot.idSlot
                                                    chekOnTime = slot.idSlot.toString()
                                                    statusTime = "CANCEL"
                                                }

                                                if (slot.status == "CANCEL") {
                                                    selectedSlotId = slot.idSlot
                                                    chekOnTime = slot.idSlot.toString()
                                                    statusTime = "AVAILABLE"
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
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.Center
                            ) {

                                Button(
                                        onClick = {
                                            selectedSchedule?.let {
                                                scheduleDoctorVM.setEditSchedule(it)
                                                showUpdateSchedule = true
                                            }
                                    },
                                    colors = androidx.compose.material3.ButtonDefaults.buttonColors(
                                        containerColor = Color(0xFF66FF66)
                                    ),
                                    modifier = Modifier.height(35.dp)
                                ) {
                                    Text("Sửa", style = NormalText, fontWeight = FontWeight.Bold)
                                }
                                Spacer(Modifier.width(10.dp))
                                Button(
                                    onClick = {
                                        showDeleteSchedule = true
                                    },
                                    colors = androidx.compose.material3.ButtonDefaults.buttonColors(
                                        containerColor = Color(0xFFFF6666)
                                    ),
                                    modifier = Modifier.height(35.dp)
                                ) {
                                    Text("Xóa", style = NormalText, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                    Spacer(Modifier.height(20.dp))
                }
            }

            //Alert Dialog
            if (showAddSchedule) {
                AlertDialog(
                    onDismissRequest = { showAddSchedule = false },//bấm ngoài màn hình
                    dismissButton = {
                        Button(
                            onClick = {
                                showAddSchedule = false
                            }
                        ) { Text("Hủy", style = NormalText) }
                    },//bấm vào nút cancel
                    confirmButton = {
                        if(scheduleDoctorVM.isValid())
                        {
                            Button(
                                onClick = {
                                    scheduleDoctorVM.addSchedule()
                                }
                            ) { Text("Tạo", style = NormalText) }
                        }

                    },
                    title = {
                        Text(
                            text = "Thêm thời gian làm việc",
                            style = TitleText,
                            modifier = Modifier.padding(5.dp)
                        )
                    },
                    text = {
                        Column(
                            modifier = Modifier.fillMaxWidth()
                                .verticalScroll(rememberScrollState()),
                            verticalArrangement = Arrangement.spacedBy(7.dp),
                        ) {
                            OutlinedTextField(
                                value = formatCurrencyVND(scheduleDoctorVM.price),
                                onValueChange = { input ->

                                    // chỉ giữ lại số
                                    val digitsOnly = input.filter { it.isDigit() }

                                    scheduleDoctorVM.onPriceChange(digitsOnly)
                                },
                                label = {
                                    Text(
                                        "Giá 1 ca tư vấn",
                                        style = NormalText,
                                        color = Color.Gray
                                    )
                                },
                                keyboardOptions = KeyboardOptions(
                                    keyboardType = KeyboardType.Number
                                ),
                                shape = RoundedCornerShape(16.dp),
                            )
                            DateTimeRangePicker(scheduleDoctorVM)


                        }
                    }
                )
            }

            // show alert update
            if (showUpdateSchedule) {
                AlertDialog(
                    onDismissRequest = { showUpdateSchedule = false },//bấm ngoài màn hình
                    dismissButton = {
                        Button(
                            onClick = {
                                showUpdateSchedule = false
                            }
                        ) { Text("Hủy", style = NormalText) }
                    },//bấm vào nút cancel
                    confirmButton = {
                        if(scheduleDoctorVM.isValid())
                        {
                            Button(
                                onClick = {
                                    scheduleDoctorVM.updateSchedule()
                                }
                            ) { Text("Cập nhật", style = NormalText) }
                        }

                    },
                    title = {
                        Text(
                            text = "Cập nhật lịch làm việc",
                            style = TitleText,
                            modifier = Modifier.padding(5.dp)
                        )
                    },
                    text = {
                        Column(
                            modifier = Modifier.fillMaxWidth()
                                .verticalScroll(rememberScrollState()),
                            verticalArrangement = Arrangement.spacedBy(7.dp),
                        ) {
                            OutlinedTextField(
                                value = formatCurrencyVND(
                                    scheduleDoctorVM.price),
                                onValueChange = { input ->

                                    // chỉ giữ lại số
                                    val digitsOnly = input.filter { it.isDigit() }

                                    scheduleDoctorVM.onPriceChange(digitsOnly)
                                },
                                label = {
                                    Text(
                                        "Giá 1 ca tư vấn",
                                        style = NormalText,
                                        color = Color.Gray
                                    )
                                },
                                keyboardOptions = KeyboardOptions(
                                    keyboardType = KeyboardType.Number
                                ),
                                shape = RoundedCornerShape(16.dp),
                            )
                            DateTimeRangePicker(scheduleDoctorVM)
                        }
                    }
                )
            }


            //Show alert question delete
            if(showDeleteSchedule){
                AlertDialog(
                    onDismissRequest = {showDeleteSchedule=false},
                    dismissButton ={
                        Button(
                            onClick = {
                                showDeleteSchedule=false
                            }
                        ) {
                            Text("Hủy", style = NormalText)
                        }
                    },
                    confirmButton ={
                        Button(
                            onClick = {
                                selectedSchedule!!.idDoc?.let { scheduleDoctorVM.deleteSchedule(it) }
                            }
                        ) { Text("Xóa", style = NormalText) }
                    },
                    title ={
                        Text(  text = "Xóa lịch làm việc",
                            style = TitleText)
                    },
                    text = {
                        Text(
                            text = "Bạn có chắc chắn xóa lịch làm việc này chứ?",
                            style = NormalText
                        )
                    }
                )
            }
        }
        if (checkMenu) {
            MenuDoctor(checkMenu=checkMenu,navController) {checkMenu=false }
        }
    }
}