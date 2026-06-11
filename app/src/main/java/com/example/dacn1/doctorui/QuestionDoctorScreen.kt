package com.example.dacn1.doctorui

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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Comment
import androidx.compose.material.icons.filled.Favorite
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
import com.example.dacn1.CommentInputBar
import com.example.dacn1.CommentItem
import com.example.dacn1.NormalText
import com.example.dacn1.R
import com.example.dacn1.TopBarQuestion
import com.example.dacn1.formatDate
import com.example.dacn1.model.CommentModel
import com.example.dacn1.viewmodel.CommentViewModel
import com.example.dacn1.viewmodel.SessionManager
import com.example.dacn1.viewmodel.doctor_viewmodel.ForumDoctorVM

@Composable
fun QuestionDoctorScreen(
    navController: NavController,
    sessionManager: SessionManager,
    forumDoctorVM: ForumDoctorVM,
    commentViewModel: CommentViewModel,
) {
    val question by forumDoctorVM.question.collectAsState()
    val my by sessionManager.currentUser.collectAsState()
    val loadingComment by commentViewModel.isLoading.collectAsState()
    val comments by commentViewModel.comments.collectAsState()

    // 🔥 Lấy ID bác sĩ hiện tại
    val currentDoctorId = my?.id ?: ""

    LaunchedEffect(question?.id) {
        question?.id?.let { id ->
            commentViewModel.getComments(id)
        }
    }

    Scaffold(
        topBar = { TopBarQuestion("Câu hỏi") { navController.popBackStack() } },
        bottomBar = {
            CommentInputBar(
                onSend = { content ->
                    val qId = question?.id ?: return@CommentInputBar
                    // 1. Thêm comment vào list chi tiết
                    commentViewModel.addComment(
                        questionId = qId,
                        CommentModel(null, qId, null, my?.id, content) // DoctorId là my.id
                    )
                    // 2. 🔥 Cập nhật con số hiển thị ở Document Question
                    forumDoctorVM.updateCommentCount(qId, 1)
                }
            )
        }
    ) { innerPadding ->
        if (question == null) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
        } else {
            Column(
                modifier = Modifier.fillMaxSize().background(Color.White).padding(innerPadding).padding(15.dp)
            ) {
                // Row User (Giữ nguyên)
                Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Icon(imageVector = Icons.Default.AccountCircle, contentDescription = null, modifier = Modifier.size(40.dp).clip(CircleShape))
                    Spacer(Modifier.width(5.dp))
                    Column {
                        Text(text = "${question!!.gender}, ${question!!.age}", style = NormalText, fontWeight = FontWeight.Bold)
                        Text(formatDate(question!!.createdAt ?: 0), style = NormalText, color = Color.LightGray)
                    }
                }

                // Nội dung câu hỏi
                Text(text = question!!.description ?: "", style = NormalText, modifier = Modifier.padding(top = 10.dp))

                // Ảnh bệnh nhân (Nếu có)
                if (!question!!.image.isNullOrBlank()) {
                    AsyncImage(model = question!!.image, contentDescription = null, modifier = Modifier.fillMaxWidth().height(200.dp).padding(vertical = 10.dp))
                }

                // Chuyên khoa
                Row(modifier = Modifier.fillMaxWidth().padding(top = 10.dp)) {
                    Text(
                        text = question!!.specialty ?: "",
                        style = NormalText, fontSize = 12.sp, color = Color(0xFF6A9CFD),
                        modifier = Modifier.background(Color(0xFFCCE5FF), shape = RoundedCornerShape(8.dp)).padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }

                // Card Bác sĩ đã trả lời (Nếu có)
                if (question!!.doctorId != null) {
                    Card(
                        modifier = Modifier.fillMaxWidth().padding(top = 10.dp),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFFCCE5FF)),
                        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
                    ) {
                        Row(modifier = Modifier.fillMaxWidth().padding(15.dp, 10.dp), verticalAlignment = Alignment.CenterVertically) {
                            AsyncImage(
                                model = question!!.doctorAvatar ?: R.drawable.profiledoctor,
                                contentDescription = null,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.size(36.dp).clip(CircleShape).border(0.5.dp, Color.White, CircleShape)
                            )
                            Spacer(Modifier.width(10.dp))
                            Column {
                                Text(text = "Đã được trả lời bởi", style = NormalText)
                                // 🔥 Hiển thị tên bác sĩ động từ Model
                                Text(text = question!!.doctorName ?: "Bác sĩ", style = NormalText, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }

                // 🔥 STATS ROW: LIKE & COMMENT ĐỘNG
                Row(modifier = Modifier.fillMaxWidth().padding(top = 15.dp, start = 10.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(imageVector = Icons.Default.Comment, contentDescription = null, modifier = Modifier.size(17.dp))
                    // 🔥 Hiển thị số comment thực
                    Text(" ${question!!.countComment}", style = NormalText)

                    Spacer(Modifier.width(15.dp))

                    Icon(
                        imageVector = Icons.Default.Favorite,
                        contentDescription = "Like",
                        modifier = Modifier.size(17.dp)
                            .clickable {
                                forumDoctorVM.toggleLike(question!!.id!!, currentDoctorId)
                            },
                        tint = if (question!!.isLikedByMe) Color.Red else Color.Black
                    )
                    Text(" ${question!!.countLike}", style = NormalText)
                }

                Divider(color = Color.LightGray, thickness = 0.5.dp, modifier = Modifier.padding(vertical = 10.dp))

                // Danh sách bình luận
                LazyColumn(modifier = Modifier.fillMaxWidth().weight(1f)) {
                    items(comments) { cmt ->
                        CommentItem(cmt, my?.id)
                    }
                    item { Spacer(Modifier.height(80.dp)) }
                }
            }
        }
    }
}