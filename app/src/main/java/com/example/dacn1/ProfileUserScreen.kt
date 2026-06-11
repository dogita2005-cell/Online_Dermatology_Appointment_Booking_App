package com.example.dacn1

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import coil.compose.AsyncImage
import com.example.dacn1.viewmodel.client_viewmodel.ProfileUserVM

@Composable
fun ProfileUserScreen(navController: NavController, profileUserVM: ProfileUserVM) {

    // 🔥 Gọi lấy dữ liệu mới nhất khi vào màn hình
    LaunchedEffect(Unit) {
        profileUserVM.fetchProfile()
    }

    Scaffold(
        topBar = { TopBarQuestion("Thông tin cá nhân") { navController.navigate(Screen.HOME.route) } },
        bottomBar = { BottomNavigationBarClient(navController) },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.White)
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(80.dp)
                        .clip(CircleShape)
                        .background(Color.LightGray)
                ) {
                    if (profileUserVM.avatarUrl.isNotBlank()) {
                        AsyncImage(
                            model = profileUserVM.avatarUrl,
                            contentDescription = "User Avatar",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    } else {
                        Image(
                            painter = painterResource(id = R.drawable.usercolor), // Ảnh mặc định
                            contentDescription = null,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                }

                Text(
                    text = if (profileUserVM.name.isNotBlank()) profileUserVM.name else "Người dùng IVIE",
                    style = TitleText,
                    fontWeight = FontWeight.Bold,
                )

                Button(
                    onClick = { navController.navigate(Screen.UPDATEPROFILE.route) },
                    modifier = Modifier
                        .width(180.dp)
                        .height(35.dp)
                ) {
                    Text("Cập nhật", style = NormalText, fontWeight = FontWeight.Bold, color = Color.White)
                }

                // --- PHẦN BANNER THÀNH VIÊN ---
                Box(modifier = Modifier.fillMaxWidth().background(color = Color(0xFFCCE5FF))) {
                    Row(
                        modifier = Modifier.padding(horizontal = 20.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.VolumeUp,
                            contentDescription = "Âm thanh",
                            tint = Color(0xFF1976D2)
                        )
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text("Đăng ký thẻ thành viên ngay", style = NormalText, fontWeight = FontWeight.Bold)
                            Text("Để tích điểm và nhận nhiều ưu đãi hấp dẫn!", style = NormalText, fontSize = 12.sp)
                        }
                    }
                }
//
//                // --- CÁC TIỆN ÍCH VÀ DỊCH VỤ (Giữ nguyên layout của bạn) ---
//                Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 15.dp, vertical = 10.dp)) {
//                    Text("Tiện ích", fontWeight = FontWeight.Bold, style = NormalText)
//                }
//                Card(
//                    modifier = Modifier.fillMaxWidth().padding(horizontal = 18.dp),
//                    colors = CardDefaults.cardColors(containerColor = Color.White),
//                    elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
//                ) {
//                    Row(modifier = Modifier.fillMaxWidth().padding(vertical = 10.dp)) {
//                        UtilityButton(R.drawable.calldoctor, "Gọi bác sĩ\nkhẩn cấp") {}
//                        UtilityButton(R.drawable.chatdoctor, "Hỏi riêng\nbác sĩ") {}
//                    }
//                }


                // --- CÀI ĐẶT ---
                Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 15.dp, vertical = 10.dp)) {
                    Text("Cài đặt", fontWeight = FontWeight.Bold, style = TitleText)
                }
                Card(
                    modifier = Modifier.fillMaxWidth().padding(start = 18.dp, bottom = 20.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
                ) {
                    Column(modifier = Modifier.fillMaxWidth().padding(vertical = 10.dp)) {
                        SettingItem(R.drawable.setting, "Thiết lập ứng dụng")
                        SettingItem(R.drawable.usercolor, "Tài khoản")
                        SettingItem(R.drawable.protect, "Chính sách và hỗ trợ")
                        SettingItem(R.drawable.logout, "Đăng xuất"){
                            navController.navigate(Screen.LOGIN.route)
                        }
                    }
                }
            }
        }
    }
}

// --- Các Component hỗ trợ để code gọn hơn ---

@Composable
fun UtilityButton(iconRes: Int, label: String, onClick: () -> Unit) {
    Button(
        onClick = onClick,
        colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent, contentColor = Color.Black),
        elevation = ButtonDefaults.buttonElevation(0.dp),
        modifier = Modifier.width(100.dp)
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Image(painter = painterResource(id = iconRes), contentDescription = null, modifier = Modifier.size(28.dp))
            Spacer(Modifier.height(5.dp))
            Text(label, fontSize = 10.sp, style = NormalText, fontWeight = FontWeight.Bold, lineHeight = 12.sp)
        }
    }
}

@Composable
fun SettingItem(
    iconRes: Int,
    label: String,
    onClick: () -> Unit = {}
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(horizontal = 20.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(15.dp)
    ) {
        Image(
            painter = painterResource(id = iconRes),
            contentDescription = null,
            modifier = Modifier.size(24.dp)
        )
        Text(
            label,
            fontSize = 11.sp,
            style = NormalText,
            fontWeight = FontWeight.Bold
        )
    }
}