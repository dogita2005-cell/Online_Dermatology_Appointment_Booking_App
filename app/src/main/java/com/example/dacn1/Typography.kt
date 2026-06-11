@file:OptIn(ExperimentalMaterial3Api::class)

package com.example.dacn1

import android.icu.text.NumberFormat
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ExitToApp
import androidx.compose.material.icons.filled.Home
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.dacn1.model.CommentModel
import com.example.dacn1.viewmodel.client_viewmodel.AppointmentViewModel
import com.example.dacn1.viewmodel.client_viewmodel.ForumCVM
import com.example.dacn1.viewmodel.doctor_viewmodel.AppointmentDoctorVM
import com.example.dacn1.viewmodel.doctor_viewmodel.ScheduleDoctorVM
import java.text.Normalizer
import java.text.SimpleDateFormat
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Date
import java.util.Locale

val TitleText = TextStyle(
    fontSize = 15.sp,
    fontWeight = FontWeight.Bold,
    fontFamily = FontFamily.Serif,
)

val NormalText = TextStyle(
    fontSize = 13.sp,
    fontFamily = FontFamily.Serif,
)

@Composable
fun SearchBox(
    placeholder: String,
    searchQuery: String,
    onSearchQueryChange: (String) -> Unit,
    modifier: Modifier
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(35.dp),
        contentAlignment = Alignment.CenterStart
    ) {
        // Khung viền
        Box(
            modifier = Modifier.fillMaxSize()
                .border(1.dp, Color.Gray, RoundedCornerShape(15.dp))
        )
        // Ô nhập chữ
        BasicTextField(
            value = searchQuery,
            onValueChange = onSearchQueryChange,
            modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp),
            textStyle = TextStyle(fontSize = 13.sp, color = Color.Black),
            singleLine = true
        )
        // Label "Tìm kiếm..."
        if (searchQuery.isEmpty()) {
            Text(
                placeholder,
                color = Color.Gray,
                fontSize = 13.sp,
                modifier = Modifier.padding(start = 12.dp),
                fontFamily = FontFamily.Serif
            )
        }
    }
}


// tab
@Composable
fun MyTabs(choice1: String, choice2: String) {
    var selectedTab by remember { mutableIntStateOf(0) }

    val tabs = listOf(choice1, choice2)

    Column {
        TabRow(
            selectedTabIndex = selectedTab
        ) {
            tabs.forEachIndexed { index, title ->
                Tab(
                    selected = selectedTab == index,
                    onClick = { selectedTab = index },
                    text = { Text(title) }
                )
            }
        }
//        // Nội dung theo tab
//        when (selectedTab) {
//            0 -> Text("Hiển thị tất cả")
//            1 -> Text("Hiển thị câu hỏi của bạn")
//        }
    }
}

@Composable
fun GenderTabs(forumCVM: ForumCVM) {

    val tabs = listOf("Nam", "Nữ")

    Row(
        modifier = Modifier
            .background(Color(0xFFF1F1F1), RoundedCornerShape(50))
            .padding(4.dp)
    ) {
        tabs.forEach { title ->

            val isSelected = forumCVM.gender == title

            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .background(
                        if (isSelected) Color.White else Color.Transparent
                    )
                    .clickable { forumCVM.onGenderChange(title) }
                    .padding(horizontal = 20.dp, vertical = 8.dp)
            ) {
                Text(
                    text = title,
                    color = if (isSelected) Color.Black else Color.Gray,
                    fontSize = 14.sp
                )
            }
        }
    }
}

//Thanh kéo tuổi
@Composable
fun AgeSlider(forumCVM: ForumCVM) {


    Column(
        modifier = Modifier
            .fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "${forumCVM.age} tuổi",
            style = NormalText,
            fontWeight = FontWeight.Bold
        )
        Slider(
            value = forumCVM.age.toFloat(),
            onValueChange = { forumCVM.onAgeChange(it.toInt()) },
            valueRange = 0f..100f,
            colors = SliderDefaults.colors(
                thumbColor = Color(0xFF4CAF50),
                activeTrackColor = Color(0xFF4CAF50)
            ),
            modifier = Modifier.scale(0.8f)
        )
    }
}

//step items
@Composable
fun StepItem(
    icon: ImageVector,
    label: String,
    isSelected: Boolean,
) {
    val color = if (isSelected) Color(0xFF4CAF50) else Color.Gray

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(
            modifier = Modifier
                .background(
                    if (isSelected) Color(0xFFE8F5E9) else Color.Transparent,
                    CircleShape
                )
                .padding(10.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = color,
                modifier = Modifier.size(24.dp)
            )
        }

        Text(
            text = label,
            color = color,
            fontSize = 12.sp
        )
    }
}

// dotline
@Composable
fun DottedLine(
    selected: Boolean,
    modifier: Modifier = Modifier
) {
    val color = if (selected) Color(0xFF4CAF50) else Color.LightGray

    Row(
        modifier = modifier.padding(horizontal = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        repeat(10) {
            Box(
                modifier = Modifier
                    .size(4.dp)
                    .background(color, CircleShape)
            )
        }
    }
}


// Nét đứt
@Composable
fun DashedDivider(
    color: Color = Color.Gray,
    thickness: Dp = 1.dp,
    dashLength: Dp = 10.dp,
    gapLength: Dp = 6.dp
) {
    val density = LocalDensity.current

    Canvas(
        modifier = Modifier
            .fillMaxWidth()
            .height(thickness)
    ) {
        drawLine(
            color = color,
            start = Offset(0f, 0f),
            end = Offset(size.width, 0f),
            strokeWidth = thickness.toPx(),
            pathEffect = PathEffect.dashPathEffect(
                floatArrayOf(
                    with(density) { dashLength.toPx() },
                    with(density) { gapLength.toPx() }
                ),
                0f
            )
        )
    }
}

// tab booking history
@Composable
fun TabHistory(appointmentVM: AppointmentViewModel) {
    var selectedTab by remember { mutableIntStateOf(0) }

    val tabs = listOf("Chờ duyệt", "Đã duyệt", "Hoàn thành", "Đã hủy")

    Column {
        ScrollableTabRow(
            selectedTabIndex = selectedTab,
            edgePadding = 0.dp
        ) {
            tabs.forEachIndexed { index, title ->
                Tab(
                    selected = selectedTab == index,
                    onClick = {
                        appointmentVM.resetList()
                        selectedTab = index
                        appointmentVM.onStatusChange(title)},
                    text = { Text(title) }
                )
            }
        }
    }
}

@Composable
fun TabHistoryDoctor(appointmentDoctorVM: AppointmentDoctorVM) {
    var selectedTab by remember { mutableIntStateOf(0) }

    val tabs = listOf("Chờ duyệt", "Đã duyệt", "Hoàn thành", "Đã hủy")

    Column {
        ScrollableTabRow(
            selectedTabIndex = selectedTab,
            edgePadding = 0.dp
        ) {
            tabs.forEachIndexed { index, title ->
                Tab(
                    selected = selectedTab == index,
                    onClick = {
                        appointmentDoctorVM.resetList()
                        selectedTab = index
                        appointmentDoctorVM.onStatusChange(title)},
                    text = { Text(title) }
                )
            }
        }
    }
}

//date time
@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun DateTimeRangePicker(
    scheduleDoctorVM: ScheduleDoctorVM
) {

    val times = listOf(
        "07:00","08:00", "09:00", "10:00",
        "11:00", "13:00", "14:00", "15:00","16:00","17:00","18:00","19:00","20:00","21:00"
    )

    val days = listOf(
        "T2","T3","T4","T5","T6","T7","CN"
    )

    Column(
        modifier = Modifier.fillMaxWidth().padding(top = 15.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text("Chọn ngày làm việc trong tuần", style = NormalText, fontWeight = FontWeight.Bold)

        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            days.forEach { daychoose->
                val isSelected = daychoose == scheduleDoctorVM.date

                Box(
                    modifier = Modifier
                        .width(70.dp)
                        .clip(RoundedCornerShape(20.dp))
                        .background(
                            if (isSelected) Color(0xFF4CAF50)
                            else Color.LightGray.copy(alpha = 0.3f)
                        )
                        .clickable { scheduleDoctorVM.onChangeDate(daychoose) }
                        .padding(vertical = 10.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = daychoose,
                        style = NormalText,
                        color = if (isSelected) Color.White else Color.Black
                    )
                }
            }
        }

        // ===== TỪ GIỜ =====
        Text("Từ giờ", style = NormalText, fontWeight = FontWeight.Bold)

        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            times.forEach { time ->
                val isSelected = time == scheduleDoctorVM.startTime

                Box(
                    modifier = Modifier
                        .width(70.dp)
                        .clip(RoundedCornerShape(20.dp))
                        .background(
                            if (isSelected) Color(0xFF4CAF50)
                            else Color.LightGray.copy(alpha = 0.3f)
                        )
                        .clickable { scheduleDoctorVM.onChangeStart( time )}
                        .padding(vertical = 10.dp), // bỏ horizontal để giữ width
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = time,
                        style = NormalText,
                        color = if (isSelected) Color.White else Color.Black
                    )
                }
            }
        }

        // ===== ĐẾN GIỜ =====
        Text("Đến giờ", style = NormalText, fontWeight = FontWeight.Bold)

        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            times.forEach { time ->
                val isSelected = time == scheduleDoctorVM.endTime

                Box(
                    modifier = Modifier
                        .width(70.dp)
                        .clip(RoundedCornerShape(20.dp))
                        .background(
                            if (isSelected) Color(0xFF2196F3)
                            else Color.LightGray.copy(alpha = 0.3f)
                        )
                        .clickable { scheduleDoctorVM.onChangeEnd(time) }
                        .padding(vertical = 10.dp), // bỏ horizontal để giữ width
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = time,
                        style = NormalText,
                        color = if (isSelected) Color.White else Color.Black
                    )
                }
            }
        }
    }
}


@Composable
fun MenuDoctor(checkMenu: Boolean,navController: NavController, onMenuClick: () -> Unit)
{
    Card(
        modifier = Modifier.width(290.dp).safeDrawingPadding().fillMaxHeight(),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(15.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Image(
                modifier = Modifier.size(50.dp),
                painter = painterResource(id = R.drawable.logo_skiles),
                contentDescription = null,
                contentScale = ContentScale.Crop // Cắt ảnh để vừa với màn hình mà không bị méo
            )
            Spacer(Modifier.width(15.dp))
            Text(
                "Skiles",
                modifier = Modifier.weight(1f),
                fontWeight = FontWeight.Bold
            )
            IconButton(onClick = { onMenuClick()}) {
                Icon(Icons.Default.Close, contentDescription = "Menu")
            }

        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { navController.navigate(Screen.DASHBOARD.route)}
                .padding(horizontal = 26.dp, vertical = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(Icons.Default.Home, contentDescription = null)
            Spacer(modifier = Modifier.width(8.dp))
            Text("Trang chủ", style = NormalText, fontWeight = FontWeight.Bold)
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { navController.navigate(Screen.ADDSHIFTSCREEN.route)}
                .padding(horizontal = 26.dp, vertical = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Image(
                modifier = Modifier.size(25.dp),
                painter = painterResource(id = R.drawable.scheduledoctor),
                contentDescription = null,
                contentScale = ContentScale.Crop // Cắt ảnh để vừa với màn hình mà không bị méo
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text("Lịch làm việc", style = NormalText, fontWeight = FontWeight.Bold)
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { navController.navigate(Screen.ASS.route)}
                .padding(horizontal = 26.dp, vertical = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Image(
                modifier = Modifier.size(25.dp),
                painter = painterResource(id = R.drawable.medical),
                contentDescription = null,
                contentScale = ContentScale.Crop // Cắt ảnh để vừa với màn hình mà không bị méo
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text("Các ca đã đặt", style = NormalText, fontWeight = FontWeight.Bold)
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { navController.navigate(Screen.FORUMDOCTOR.route)}
                .padding(horizontal = 26.dp, vertical = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Image(
                modifier = Modifier.size(25.dp),
                painter = painterResource(id = R.drawable.community),
                contentDescription = null,
                contentScale = ContentScale.Crop
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text("Câu hỏi cộng đồng", style = NormalText, fontWeight = FontWeight.Bold)
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable {navController.navigate(Screen.PROFILEDOCTORSCREEN.route)}
                .padding(horizontal = 26.dp, vertical = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Image(
                modifier = Modifier.size(25.dp),
                painter = painterResource(id = R.drawable.profiledoctor),
                contentDescription = null,
                contentScale = ContentScale.Crop // Cắt ảnh để vừa với màn hình mà không bị méo
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text("Thông tin bác sĩ", style = NormalText, fontWeight = FontWeight.Bold)
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable {
                    navController.navigate(Screen.LOGIN.route) {
                        popUpTo(0) { inclusive = true } // Xóa toàn bộ back stack
                        launchSingleTop = true // Tránh tạo nhiều instance của LOGIN
                    }
                }
                .padding(horizontal = 26.dp, vertical = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(Icons.Default.ExitToApp, contentDescription = null)
            Spacer(modifier = Modifier.width(8.dp))
            Text("Đăng xuất", style = NormalText, fontWeight = FontWeight.Bold)
        }
    }
}

// money
fun formatCurrencyVND(value: String): String {
    val number = value.toLongOrNull() ?: return ""
    val format = NumberFormat.getInstance(Locale("vi", "VN"))
    return format.format(number) + " đ"
}

fun getDateFromDay(dayVN: String): String {
    val today = LocalDate.now()

    val targetDay = when (dayVN) {
        "CN" -> DayOfWeek.SUNDAY
        "T2" -> DayOfWeek.MONDAY
        "T3" -> DayOfWeek.TUESDAY
        "T4" -> DayOfWeek.WEDNESDAY
        "T5" -> DayOfWeek.THURSDAY
        "T6" -> DayOfWeek.FRIDAY
        "T7" -> DayOfWeek.SATURDAY
        else -> return ""
    }

    var result = today

    // Nếu hôm nay đã qua ngày đó rồi → cộng thêm tuần
    while (result.dayOfWeek != targetDay) {
        result = result.plusDays(1)
    }

    val formatter = DateTimeFormatter.ofPattern("dd/MM")
    return result.format(formatter)
}


fun formatDate(timestamp: Long): String {
    val sdf = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
    return sdf.format(Date(timestamp))
}

@Composable
fun CommentInputBar(
    onSend: (String) -> Unit
) {
    var text by remember { mutableStateOf("") }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color.White)
            .padding(10.dp).navigationBarsPadding(),
        verticalAlignment = Alignment.CenterVertically
    ) {

        OutlinedTextField(
            value = text,
            onValueChange = { text = it },
            placeholder = { Text("Nhập bình luận...", style = NormalText) },
            textStyle = NormalText,
            modifier = Modifier.weight(1f),
            shape = RoundedCornerShape(20.dp),
            maxLines = 2
        )

        Spacer(modifier = Modifier.width(8.dp))

        Box(
            modifier = Modifier
                .size(45.dp) // Thêm size cố định để nút icon trông cân đối hơn
                .background(
                    if (text.isNotBlank()) Color(0xFF00CCCC) else Color.LightGray,
                    CircleShape
                )
                .clip(CircleShape) // Đảm bảo hiệu ứng gợn sóng (nếu có) không bị tràn ra ngoài
                .clickable(enabled = text.isNotBlank()) {
                    onSend(text)
                    text = ""
                },
            contentAlignment = Alignment.Center // Căn giữa icon vào giữa hình tròn
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.Send, // Dùng AutoMirrored để icon quay đúng hướng
                contentDescription = "Gửi",
                tint = Color.White,
                modifier = Modifier.size(20.dp) // Chỉnh kích thước icon vừa phải
            )
        }
    }
}

@Composable
fun CommentItem(
    comment: CommentModel,
    currentUserId: String?
) {
    val isMe = currentUserId != null &&
            (comment.userId == currentUserId || comment.doctorId == currentUserId)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 10.dp, vertical = 5.dp),
        // Nếu là mình thì đẩy sang phải (End), người khác thì bên trái (Start)
        horizontalArrangement = if (isMe) Arrangement.End else Arrangement.Start
    ) {
        Card(
            colors = CardDefaults.cardColors(
                containerColor = if (isMe) Color(0xFFDCF8C6) else Color(0xFFF1F1F1)
            ),
            modifier = Modifier.widthIn(max = 280.dp), // Tăng độ rộng lên xíu cho dễ đọc
            shape = RoundedCornerShape(
                topStart = 12.dp,
                topEnd = 12.dp,
                bottomStart = if (isMe) 12.dp else 0.dp,
                bottomEnd = if (isMe) 0.dp else 12.dp
            )
        ) {
            Column(modifier = Modifier.padding(10.dp)) {
                // Nếu là bác sĩ khác comment, có thể hiện thêm chữ "Bác sĩ" nhỏ ở trên
                if (comment.doctorId != null && !isMe) {
                    Text(
                        text = "Bác sĩ",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF2196F3),
                        modifier = Modifier.padding(bottom = 2.dp)
                    )
                }

                Text(
                    text = comment.content ?: "",
                    style = NormalText
                )
            }
        }
    }
}

