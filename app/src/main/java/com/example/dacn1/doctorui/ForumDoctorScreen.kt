package com.example.dacn1.doctorui

import android.widget.Toast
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Comment
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import coil.compose.AsyncImage
import com.example.dacn1.MenuDoctor
import com.example.dacn1.NormalText
import com.example.dacn1.R
import com.example.dacn1.Screen
import com.example.dacn1.TitleText
import com.example.dacn1.TopAppBarForum
import com.example.dacn1.TopAppBarForumDoctor
import com.example.dacn1.formatDate
import com.example.dacn1.model.CommentModel
import com.example.dacn1.viewmodel.CommentViewModel
import com.example.dacn1.viewmodel.SessionManager
import com.example.dacn1.viewmodel.doctor_viewmodel.ForumDoctorVM
import com.example.dacn1.viewmodel.doctor_viewmodel.ProfileDoctorVM

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ForumDoctorScreen(
    navController: NavController,
    forumDoctorVM: ForumDoctorVM,
    sessionManager: SessionManager,
    commentViewModel: CommentViewModel,
    profileDoctorVM: ProfileDoctorVM
) {
    var search by remember { mutableStateOf("") }
    var specialtyFilter by remember { mutableStateOf<String?>(null) }

    val questionList by forumDoctorVM.questions.collectAsState()
    val loadingQuestions by forumDoctorVM.isLoading.collectAsState()
    var checkMenu by remember { mutableStateOf(false) }

    val my by sessionManager.currentUser.collectAsState()
    val currentDoctorId = my?.id ?: "" // 🔥 Lấy ID bác sĩ để dùng cho logic Like

    var showDialog by remember { mutableStateOf(false) }
    var selectedQuestionId by remember { mutableStateOf<String?>(null) }
    var answerText by remember { mutableStateOf("") }
    val checkAnswer by forumDoctorVM.checkAnswer.collectAsState()
    val context = LocalContext.current

    LaunchedEffect(Unit) {
        profileDoctorVM.loadProfile()
    }

    // 🔥 Cập nhật tìm kiếm: Truyền currentDoctorId để check trạng thái tim đỏ
    LaunchedEffect(search) {
        kotlinx.coroutines.delay(400)
        if (search.isNotBlank()) {
            forumDoctorVM.searchQuestions(search, currentDoctorId)
        } else {
            forumDoctorVM.getAllQuestions(currentDoctorId)
        }
    }

    val finalList = questionList.filter { question ->
        specialtyFilter?.let { filter ->
            question.specialty?.contains(filter, ignoreCase = true) == true
        } ?: true
    }

    LaunchedEffect(checkAnswer) {
        if (checkAnswer == true) {
            Toast.makeText(context, "Trả lời thành công", Toast.LENGTH_SHORT).show()
            answerText = ""
            showDialog = false
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Scaffold(
            topBar = {
                TopAppBarForumDoctor(
                    forumDoctorVM = forumDoctorVM,
                    sessionManager = sessionManager,
                    searchQuery = search,
                    onSearchQueryChange = { search = it },
                    onMenuClick = { checkMenu = true },
                    onApplyFilter = { specialtyFilter = it }
                )
            },
        ) { innerPadding ->
            LazyColumn (
                modifier = Modifier.fillMaxSize().background(Color.White).padding(innerPadding),
            ) {
                if (loadingQuestions == true) {
                    item {
                        Box(modifier = Modifier.fillMaxWidth().padding(20.dp), contentAlignment = Alignment.Center) {
                            CircularProgressIndicator()
                        }
                    }
                }

                items(finalList) { question ->
                    Card(
                        modifier = Modifier.fillMaxWidth().padding(start = 18.dp, end = 18.dp, top = 15.dp)
                            .clickable{
                                question.id?.let { forumDoctorVM.getQuestionById(it, currentDoctorId) }
                                navController.navigate(Screen.QUESTIONDOCTORSCREEN.route)
                            },
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
                    ) {
                        Column(
                            modifier = Modifier.fillMaxWidth().padding(top=20.dp, start = 20.dp, end = 20.dp, bottom = 12.dp),
                            verticalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            // User Info Row (Giữ nguyên giao diện của bạn)
                            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically){
                                Icon(Icons.Default.AccountCircle, null, modifier = Modifier.size(40.dp).clip(CircleShape))
                                Spacer(Modifier.width(5.dp))
                                Column{
                                    Text(text = "${question.gender}, ${question.age}", style = NormalText, fontWeight = FontWeight.Bold)
                                    Text(formatDate(question.createdAt ?: 0), style = NormalText, color = Color.LightGray)
                                }
                            }

                            // Description
                            Text(text = question.description ?: "", style = NormalText, maxLines = 2, overflow = TextOverflow.Ellipsis)

                            // Bác sĩ đã trả lời (Nếu có)
                            if(question.doctorId != null) {
                                Card(
                                    modifier = Modifier.fillMaxWidth().padding(top = 10.dp),
                                    colors = CardDefaults.cardColors(containerColor = Color(0xFFCCE5FF))
                                ) {
                                    Row(modifier = Modifier.padding(15.dp, 10.dp), verticalAlignment = Alignment.CenterVertically) {
                                        AsyncImage(
                                            model = question.doctorAvatar ?: R.drawable.profiledoctor,
                                            contentDescription = null,
                                            contentScale = ContentScale.Crop,
                                            modifier = Modifier.size(36.dp).clip(CircleShape).border(0.5.dp, Color.White, CircleShape)
                                        )
                                        Spacer(Modifier.width(10.dp))
                                        Column {
                                            Text(text = "Đã được trả lời bởi", style = NormalText)
                                            Text(question.doctorName ?: "", style = NormalText, fontWeight = FontWeight.Bold)
                                        }
                                    }
                                }
                            }

                            // 🔥 STATS ROW: HIỂN THỊ TIM & COMMENT ĐỘNG
                            Row (modifier = Modifier.fillMaxWidth().padding(top = 15.dp), verticalAlignment = Alignment.CenterVertically){
                                Text(
                                    text = question.specialty ?: "Chưa có",
                                    style = NormalText, fontSize = 12.sp, color = Color(0xFF6A9CFD),
                                    modifier = Modifier.background(Color(0xFFCCE5FF), shape = RoundedCornerShape(8.dp)).padding(horizontal = 8.dp, vertical = 4.dp)
                                )

                                Row (modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End, verticalAlignment = Alignment.CenterVertically){
                                    Icon(Icons.Default.Comment, null, modifier = Modifier.size(17.dp))
                                    // 🔥 Số comment thực tế
                                    Text(" ${question.countComment}", style = NormalText)

                                    Spacer(Modifier.width(10.dp))

                                    Icon(
                                        imageVector = Icons.Default.Favorite,
                                        contentDescription = "Like",
                                        modifier = Modifier.size(17.dp).clickable {
                                            // 🔥 Logic Like dành cho bác sĩ
                                            forumDoctorVM.toggleLike(question.id!!, currentDoctorId)
                                        },
                                        // 🔥 Tim đỏ nếu bác sĩ đã like
                                        tint = if (question.isLikedByMe) Color.Red else Color.Black
                                    )
                                    // 🔥 Số like thực tế
                                    Text(" ${question.countLike}", style = NormalText)
                                }
                            }

                            // Nút trả lời (Nếu chưa ai trả lời)
                            if(question.doctorId == null){
                                Row(modifier = Modifier.fillMaxWidth().padding(top = 10.dp)) {
                                    Button(
                                        onClick = { selectedQuestionId = question.id; showDialog = true },
                                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2196F3)),
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier.height(40.dp).fillMaxWidth()
                                    ) {
                                        Icon(Icons.Default.Comment, null)
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("Trả lời", style = NormalText, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Dialog Trả lời
            if (showDialog) {
                androidx.compose.material3.AlertDialog(
                    onDismissRequest = { showDialog = false },
                    title = { Text("Trả lời câu hỏi", style = TitleText) },
                    text = {
                        OutlinedTextField(
                            value = answerText,
                            onValueChange = { answerText = it },
                            placeholder = { Text("Nhập câu trả lời...") },
                            modifier = Modifier.fillMaxWidth()
                        )
                    },
                    confirmButton = {
                        Button(
                            onClick = {
                                val doctor = my ?: return@Button
                                val qId = selectedQuestionId ?: return@Button
                                commentViewModel.addComment(qId, CommentModel(userId = null, doctorId = doctor.id, content = answerText))
                                forumDoctorVM.updateCommentCount(qId, 1)
                                // 3. Đánh dấu câu hỏi đã được trả lời
                                profileDoctorVM.avatarUrl?.let {
                                    forumDoctorVM.answerQuestion(qId, doctor.id!!, doctor.name!!, it)
                                }
                            }
                        ) { Text("Gửi") }
                    },
                    dismissButton = {
                        Button(onClick = { showDialog = false }) { Text("Huỷ") }
                    }
                )
            }
        }
        if (checkMenu) {
            MenuDoctor(checkMenu = checkMenu, navController) { checkMenu = false }
        }
    }
}