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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Comment
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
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
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import coil.compose.AsyncImage
import com.example.dacn1.viewmodel.SessionManager
import com.example.dacn1.viewmodel.client_viewmodel.ForumCVM

@Composable
fun ForumScreen(
    navController: NavController,
    forumCVM: ForumCVM,
    sessionManager: SessionManager
) {
    var search by remember { mutableStateOf("") }
    var specialtyFilter by remember { mutableStateOf<String?>(null) }

    val questionList by forumCVM.questions.collectAsState()
    val loadingQuestions by forumCVM.isLoading.collectAsState()

    // 🔥 Lấy thông tin user hiện tại để thực hiện Like
    val my by sessionManager.currentUser.collectAsState()

    LaunchedEffect(search) {
        kotlinx.coroutines.delay(400)
        // 🔥 Truyền thêm ID để check trạng thái Like của mình
        if (search.isNotBlank()) {
            forumCVM.searchQuestions(search, my?.id ?: "")
        } else {
            forumCVM.getAllQuestions(my?.id ?: "")
        }
    }

    val finalList = questionList.filter { question ->
        specialtyFilter?.let { filter ->
            question.specialty?.contains(filter, ignoreCase = true) == true
        } ?: true
    }

    Scaffold(
        topBar = {
            TopAppBarForum(
                forumCVM = forumCVM,
                sessionManager = sessionManager,
                onMenuClick = { navController.navigate(Screen.HOME.route) },
                searchQuery = search,
                onSearchQueryChange = { search = it },
                onApplyFilter = { specialtyFilter = it }
            )
        },
        bottomBar = { BottomNavigationBarClient(navController) },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { navController.navigate(Screen.ASKQUESTION.route) },
                modifier = Modifier.size(50.dp)
            ) {
                Icon(imageVector = Icons.Default.Edit, contentDescription = "Đặt câu hỏi")
            }
        }
    ) { innerPadding ->
        LazyColumn (
            modifier = Modifier.fillMaxSize().background(Color.White).padding(innerPadding),
        ) {
            item {
                if (loadingQuestions == true) {
                    Box(modifier = Modifier.fillMaxWidth().padding(20.dp), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator()
                    }
                }
            }

            items(finalList) { question ->
                Card(
                    modifier = Modifier.fillMaxWidth().padding(start = 18.dp, end = 18.dp, top = 15.dp)
                        .clickable {
                            // 🔥 Truyền ID để load chi tiết kèm trạng thái Like
                            question.id?.let { forumCVM.getQuestionById(it, my?.id ?: "") }
                            navController.navigate(Screen.QUESTION.route)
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
                            Icon(imageVector = Icons.Default.AccountCircle, contentDescription = null, modifier = Modifier.size(40.dp).clip(CircleShape))
                            Spacer(Modifier.width(5.dp))
                            Column{
                                Text(text = "${question.gender}, ${question.age}", style = NormalText, fontWeight = FontWeight.Bold)
                                question.createdAt?.let { Text(formatDate(it), style = NormalText, color = Color.LightGray) }
                            }
                        }

                        // Description
                        Text(text = question.description ?: "", style = NormalText, maxLines = 2, overflow = TextOverflow.Ellipsis, modifier = Modifier.padding(start = 10.dp, top = 5.dp))

                        // Doctor Answer Card (Nếu có)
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
                                        Text("Đã được trả lời bởi", style = NormalText)
                                        Text(question.doctorName ?: "", style = NormalText, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }

                        // Bottom Row: Specialty & Stats (Like/Comment)
                        Row (modifier = Modifier.fillMaxWidth().padding(top = 15.dp), verticalAlignment = Alignment.CenterVertically){
                            Text(
                                text = question.specialty ?: "Chưa có",
                                style = NormalText, fontSize = 12.sp, color = Color(0xFF6A9CFD),
                                modifier = Modifier.background(Color(0xFFCCE5FF), shape = RoundedCornerShape(8.dp)).padding(horizontal = 8.dp, vertical = 4.dp)
                            )

                            Row (modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End, verticalAlignment = Alignment.CenterVertically){
                                Icon(imageVector = Icons.Default.Comment, contentDescription = null, modifier = Modifier.size(17.dp))
                                // 🔥 LẤY SỐ COMMENT THỰC
                                Text(" ${question.countComment}", style = NormalText)

                                Spacer(Modifier.width(12.dp))

                                Icon(
                                    imageVector = Icons.Default.Favorite,
                                    contentDescription = "Like",
                                    modifier = Modifier
                                        .size(17.dp)
                                        .clickable {
                                            // 🔥 LOGIC LIKE
                                            question.id?.let { forumCVM.toggleLike(it, my?.id ?: "") }
                                        },
                                    // 🔥 ĐỔI MÀU TIM ĐỎ NẾU ĐÃ LIKE
                                    tint = if (question.isLikedByMe) Color.Red else Color.Black
                                )
                                // 🔥 LẤY SỐ LIKE THỰC
                                Text(" ${question.countLike}", style = NormalText)
                            }
                        }
                    }
                }
            }
        }
    }
}