package com.example.dacn1

import android.app.Application
import android.util.Log
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.navigation.NavController
import com.example.dacn1.viewmodel.SessionManager
import com.zegocloud.uikit.ZegoUIKit
import com.zegocloud.uikit.prebuilt.call.config.ZegoHangUpConfirmDialogInfo
import com.zegocloud.uikit.prebuilt.call.invite.ZegoUIKitPrebuiltCallInvitationConfig
import com.zegocloud.uikit.prebuilt.call.invite.ZegoUIKitPrebuiltCallInvitationService
import com.zegocloud.uikit.prebuilt.call.invite.internal.ZegoUIKitPrebuiltCallConfigProvider
import kotlinx.coroutines.delay


@Composable
fun Home(navController: NavController, sessionManager: SessionManager) {
    val context = LocalContext.current
    val user by sessionManager.currentUser.collectAsState()

    LaunchedEffect(user?.id) {
        user?.let { currentUser ->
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


    Scaffold(
        topBar = { TopBarHome() },
        bottomBar = { BottomNavigationBarClient(navController) },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.White)
                .padding(innerPadding)
                .padding(0.dp, 15.dp, 0.dp, 0.dp)
                .verticalScroll(rememberScrollState())
        ) {
            IntroImageSlider()

            Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 26.dp)) {
                Text("Tiện ích", fontWeight = FontWeight.Bold)
            }

            Card(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 10.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
            ) {
                Row(modifier = Modifier.fillMaxWidth()) {
                    Button(
                        modifier = Modifier.weight(1f),
                        onClick = { navController.navigate(Screen.BOOKING.route) },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color.Transparent,
                            contentColor = Color.Black
                        ),
                        elevation = ButtonDefaults.buttonElevation(0.dp)
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Image(
                                painter = painterResource(id = R.drawable.schedule),
                                contentDescription = "Icon booking",
                                modifier = Modifier.size(24.dp)
                            )
                            Text("Đặt lịch", fontSize = 10.sp)
                        }
                    }
                    Button(
                        modifier = Modifier.weight(1f),
                        onClick = { navController.navigate(Screen.DIAGNOISIS.route) },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color.Transparent,
                            contentColor = Color.Black
                        ),
                        elevation = ButtonDefaults.buttonElevation(0.dp)
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Image(
                                painter = painterResource(id = R.drawable.diagnosis),
                                contentDescription = "Icon chuẩn đoán",
                                modifier = Modifier.size(24.dp)
                            )
                            Text("Chuẩn đoán", fontSize = 10.sp)
                        }
                    }

                    Button(
                        modifier = Modifier.weight(1f),
                        onClick = { navController.navigate(Screen.FORUM.route) },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color.Transparent,
                            contentColor = Color.Black
                        ),
                        elevation = ButtonDefaults.buttonElevation(0.dp)
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Image(
                                painter = painterResource(id = R.drawable.community),
                                contentDescription = "Icon community",
                                modifier = Modifier.size(24.dp)
                            )
                            Text("Cộng đồng", fontSize = 10.sp)
                        }
                    }
                }
            }

            Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 26.dp)) {
                Text("Giới thiệu nhanh", fontWeight = FontWeight.Bold)
            }

            Card(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 10.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
            ) {
                Column(modifier = Modifier.fillMaxWidth().padding(15.dp)) {
                    Text(
                        text = "Skiles Booking là ứng dụng đặt khám da liễu trực tuyến. Được kết nối với các bác sĩ da liễu đang công tác tại các bệnh viện trong nước, như:",
                        modifier = Modifier.fillMaxWidth(),
                        fontSize = 12.sp,
                        lineHeight = 18.sp,
                    )
                    Spacer(Modifier.height(13.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(6.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Column(
                            modifier = Modifier.weight(1f),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Image(
                                painter = painterResource(R.drawable.dl_thaibinh),
                                contentDescription = "Da liễu Thái Bình",
                                modifier = Modifier
                                    .size(55.dp)
                                    .clip(RoundedCornerShape(16.dp))
                            )
                            Text(
                                text = "BVDL Thái Bình",
                                fontSize = 10.sp,
                                textAlign = TextAlign.Center,
                                lineHeight = 18.sp
                            )
                        }

                        Column(
                            modifier = Modifier.weight(1f),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Image(
                                painter = painterResource(R.drawable.dl_hanoi),
                                contentDescription = "da liễu Hà Nội",
                                modifier = Modifier
                                    .size(55.dp)
                                    .clip(RoundedCornerShape(16.dp))
                            )
                            Text(
                                text = "BVDL Hà Nội",
                                fontSize = 10.sp,
                                textAlign = TextAlign.Center,
                                lineHeight = 18.sp
                            )
                        }

                        Column(
                            modifier = Modifier.weight(1f),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Image(
                                painter = painterResource(R.drawable.dl_tphue),
                                contentDescription = "Thành phố Huế",
                                modifier = Modifier
                                    .size(55.dp)
                                    .clip(RoundedCornerShape(16.dp))
                            )
                            Text(
                                text = "BVDL TP.Huế",
                                fontSize = 10.sp,
                                textAlign = TextAlign.Center,
                                lineHeight = 18.sp
                            )
                        }
                    }
                }
            }

            Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 26.dp)) {
                Text("Thanh toán", fontWeight = FontWeight.Bold)
            }

            Card(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 10.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
            ) {
                Column(modifier = Modifier.fillMaxWidth().padding(15.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        Image(
                            painter = painterResource(R.drawable.logo_zalopay),
                            contentDescription = "ZaloPay Logo",
                            modifier = Modifier
                                .size(65.dp)
                                .clip(RoundedCornerShape(16.dp))
                        )
                        Spacer(Modifier.width(8.dp))
                        // 🔥 Đã sửa lại text cho phù hợp với app khám bệnh
                        Text(
                            text = "Thanh toán viện phí và dịch vụ khám chữa bệnh dễ dàng, an toàn và nhanh chóng qua ví ZaloPay!",
                            fontSize = 12.sp,
                            textAlign = TextAlign.Start, // Căn trái text sẽ đẹp hơn khi đứng cạnh logo
                            lineHeight = 18.sp
                        )
                    }
                }
            }

            // Thêm Spacer nhỏ ở cuối để màn hình scroll mượt hơn không bị dính vào mép dưới
            Spacer(Modifier.height(20.dp))
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun IntroImageSlider() {
    val imageList = listOf(
        R.drawable.banner1,
        R.drawable.banner2,
        R.drawable.banner3
    )

    val pagerState = rememberPagerState(pageCount = { imageList.size })

    // Tự động chuyển trang mỗi 3 giây
    LaunchedEffect(Unit) {
        while (true) {
            delay(3000L) // chờ 3 giây
            val nextPage = (pagerState.currentPage + 1) % imageList.size
            pagerState.animateScrollToPage(nextPage)
        }
    }

    Column(
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        HorizontalPager(
            state = pagerState,
            modifier = Modifier
                .fillMaxWidth()
                .height(200.dp)
        ) { page ->
            Image(
                painter = painterResource(id = imageList[page]),
                contentDescription = "Intro Image $page",
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 15.dp)
                    .clip(RoundedCornerShape(16.dp))
            )
        }

        // Indicator (chấm tròn)
        Row(
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 12.dp)
        ) {
            repeat(imageList.size) { index ->
                val isSelected = pagerState.currentPage == index
                Box(
                    modifier = Modifier
                        .padding(4.dp)
                        .size(if (isSelected) 8.dp else 6.dp)
                        .background(
                            if (isSelected) Color.Black else Color.Gray,
                            shape = CircleShape
                        )
                )
            }
        }
    }
}