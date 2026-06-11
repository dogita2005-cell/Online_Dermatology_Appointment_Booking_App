package com.example.dacn1

import android.app.DatePickerDialog
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import coil.compose.AsyncImage
import com.example.dacn1.viewmodel.client_viewmodel.ProfileUserVM
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UpdateProfileScreen(navController: NavController, profileUserVM: ProfileUserVM) {
    val context = LocalContext.current
    val isLoading by profileUserVM.isLoading.collectAsState()
    val updateSuccess by profileUserVM.updateSuccess.collectAsState()

    // BƯỚC QUAN TRỌNG: Lấy dữ liệu profile (bao gồm cả avatar) khi mở màn hình
    LaunchedEffect(Unit) {
        profileUserVM.fetchProfile()
    }

    // Biến lưu Uri ảnh tạm thời để hiển thị khi người dùng vừa chọn từ máy
    var localImageUri by remember { mutableStateOf<Uri?>(null) }
    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        localImageUri = uri
        profileUserVM.setAvatarUri(uri)
    }

    // Kiểm tra form (đủ thông tin mới cho nhấn Cập nhật)
    val isFormValid = profileUserVM.name.isNotBlank() &&
            profileUserVM.phone.isNotBlank() &&
            profileUserVM.dob.isNotBlank() &&
            profileUserVM.idCard.isNotBlank() &&
            profileUserVM.address.isNotBlank() &&
            profileUserVM.street.isNotBlank() &&
            profileUserVM.ethnic.isNotBlank() &&
            profileUserVM.nationality.isNotBlank() &&
            profileUserVM.job.isNotBlank()

    val calendar = Calendar.getInstance()
    val datePickerDialog = DatePickerDialog(
        context,
        { _, year, month, dayOfMonth ->
            profileUserVM.dob = "$dayOfMonth/${month + 1}/$year"
        },
        calendar.get(Calendar.YEAR), calendar.get(Calendar.MONTH), calendar.get(Calendar.DAY_OF_MONTH)
    )

    LaunchedEffect(updateSuccess) {
        if (updateSuccess == true) {
            Toast.makeText(context, "Cập nhật thành công!", Toast.LENGTH_SHORT).show()
            profileUserVM.resetUpdateStatus()
            navController.navigate(Screen.PROFILE.route) {
                popUpTo(Screen.UPDATEPROFILE.route) { inclusive = true }
            }
        } else if (updateSuccess == false) {
            Toast.makeText(context, "Lỗi cập nhật!", Toast.LENGTH_SHORT).show()
            profileUserVM.resetUpdateStatus()
        }
    }

    Scaffold(
        topBar = { TopBarQuestion("Thông tin cá nhân") { navController.popBackStack() } },
        bottomBar = {
            BottombarAST(navController, "Cập nhật", isFormValid) {
                profileUserVM.saveProfile()
            }
        }
    ) { innerPadding ->
        Box(modifier = Modifier.fillMaxSize()) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.White)
                    .padding(innerPadding)
                    .verticalScroll(rememberScrollState())
            ) {
                // PHẦN AVATAR: Đã tích hợp lấy ảnh từ server và chọn ảnh mới
                Column(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 15.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier
                            .size(90.dp)
                            .clip(CircleShape)
                            .background(Color(0xFFF0F0F0)) // Màu nền nhẹ khi chưa có ảnh
                            .clickable { launcher.launch("image/*") }
                    ) {
                        when {
                            // 1. Ưu tiên hiển thị ảnh vừa chọn từ máy
                            localImageUri != null -> {
                                AsyncImage(
                                    model = localImageUri,
                                    contentDescription = null,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize()
                                )
                            }
                            // 2. Nếu không chọn mới, hiển thị ảnh đã lưu trên server (lấy từ VM)
                            profileUserVM.avatarUrl.isNotBlank() -> {
                                AsyncImage(
                                    model = profileUserVM.avatarUrl,
                                    contentDescription = null,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize()
                                )
                            }
                            // 3. Nếu chưa có ảnh nào hết, dùng ảnh mặc định
                            else -> {
                                Image(
                                    painter = painterResource(id = R.drawable.usercolor),
                                    contentDescription = null,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize()
                                )
                            }
                        }
                    }
                    Spacer(Modifier.height(5.dp))
                    Text("Chạm để đổi ảnh", style = NormalText, fontSize = 12.sp, color = Color.Gray)
                }

                // Input Section (Toàn bộ dùng NormalText như bạn yêu cầu)
                Column(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 15.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    ProfileInputField("Họ và tên", profileUserVM.name) { profileUserVM.name = it }
                    ProfileInputField("Số điện thoại", profileUserVM.phone) {
                        if (it.all { c -> c.isDigit() } && it.length <= 10) profileUserVM.phone = it
                    }

                    Text("Ngày sinh", style = NormalText, fontWeight = FontWeight.Bold)
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(modifier = Modifier.weight(1f)) {
                            OutlinedTextField(
                                value = profileUserVM.dob,
                                onValueChange = {},
                                readOnly = true,
                                textStyle = NormalText,
                                label = { Text("Chọn ngày sinh", style = NormalText) },
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.fillMaxWidth(),
                                trailingIcon = {
                                    Icon(
                                        painter = painterResource(id = R.drawable.calendar),
                                        contentDescription = null,
                                        modifier = Modifier.size(24.dp).clickable { datePickerDialog.show() }
                                    )
                                }
                            )
                            Box(Modifier.matchParentSize().clickable { datePickerDialog.show() })
                        }
                        Spacer(Modifier.width(8.dp))
                        Row(Modifier.weight(1f), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceEvenly) {
                            GenderOption("Nam", profileUserVM.gender) { profileUserVM.gender = "Nam" }
                            GenderOption("Nữ", profileUserVM.gender) { profileUserVM.gender = "Nữ" }
                        }
                    }

                    ProfileInputField("Số Căn cước/ CMTND", profileUserVM.idCard) { profileUserVM.idCard = it }
                    ProfileInputField("Địa chỉ", profileUserVM.address) { profileUserVM.address = it }
                    ProfileInputField("Tên đường", profileUserVM.street) { profileUserVM.street = it }

                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Column(Modifier.weight(1f)) { ProfileInputField("Dân tộc", profileUserVM.ethnic) { profileUserVM.ethnic = it } }
                        Column(Modifier.weight(1f)) { ProfileInputField("Quốc tịch", profileUserVM.nationality) { profileUserVM.nationality = it } }
                    }

                    ProfileInputField("Nghề nghiệp", profileUserVM.job) { profileUserVM.job = it }
                    Spacer(Modifier.height(20.dp))
                }
            }

            // Màn hình chờ khi đang xử lý
            if (isLoading) {
                Box(
                    modifier = Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.3f)),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = Color(0xFF00CCCC))
                }
            }
        }
    }
}
// --- Component hỗ trợ đã bổ sung style đầy đủ ---

@Composable
fun ProfileInputField(label: String, value: String, onValueChange: (String) -> Unit) {
    Text(label, style = NormalText, fontWeight = FontWeight.Bold)
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        textStyle = NormalText, // Font chữ người dùng gõ
        label = { Text(label, style = NormalText) },
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier.fillMaxWidth()
    )
    Spacer(Modifier.height(7.dp))
}

@Composable
fun GenderOption(label: String, selectedGender: String, onSelect: () -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        RadioButton(
            selected = selectedGender == label,
            onClick = onSelect
        )
        Text(label, style = NormalText) // Font chữ label giới tính
    }
}