package com.example.dacn1

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.LocalHospital
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.dacn1.model.QuestionForumModel
import com.example.dacn1.viewmodel.SessionManager
import com.example.dacn1.viewmodel.client_viewmodel.ForumCVM

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AskQuestionScreen(
    navController: NavController,
    forumCVM: ForumCVM,
    sessionManager: SessionManager
){
    var selectedStep by remember { mutableIntStateOf(0) }
    var checkSelectCK by remember { mutableStateOf(false) }
    var showCk by remember { mutableStateOf(false) }
    val sheetState = rememberModalBottomSheetState()

    val checkCreated by forumCVM.createSuccess.collectAsState()
    val context = LocalContext.current

    val sessionManager by sessionManager.currentUser.collectAsState()

    LaunchedEffect(checkCreated) {
        if (checkCreated == true) {
            Toast.makeText(context, "Gửi câu hỏi thành công", Toast.LENGTH_SHORT).show()
            forumCVM.resetCreateState()
            forumCVM.resetForm()
            navController.navigate(Screen.FORUM.route)
        } else if (checkCreated == false) {
            Toast.makeText(context, "Gửi câu hỏi thất bại", Toast.LENGTH_SHORT).show()
            forumCVM.resetCreateState()
        }
    }


    val checkForm = forumCVM.title.isNotBlank()&&forumCVM.description.isNotBlank()
    Scaffold(
        topBar = { TopBarQuestion("Đặt câu hỏi") {navController.navigate(Screen.FORUM.route)}},
        bottomBar = {
            BottomBarAskQuestion(forumCVM.title,forumCVM.description,forumCVM)
            { sessionManager!!.id?.let { forumCVM.createQuestion(it) } } }
    ) { innerPadding ->
        Column(
            modifier = Modifier.fillMaxSize().background(Color.White).padding(innerPadding).verticalScroll(rememberScrollState())
        ) {
            Column(modifier = Modifier.fillMaxWidth().padding(bottom = 10.dp).background(color = Color(0xFFF5F0E6)),
                horizontalAlignment = Alignment.CenterHorizontally,) {
                Text("* Câu hỏi của bạn sẽ được chia sẻ trên cộng đồng với chế độ ẩn danh.",
                    style = NormalText,
                    fontSize = 15.sp,
                    modifier = Modifier.fillMaxWidth().padding(20.dp),
                    textAlign = TextAlign.Center)
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth().padding(horizontal = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                StepItem(Icons.Default.Person, "Thông tin", selectedStep == 0)
                DottedLine(selected = checkSelectCK,
                    modifier = Modifier.weight(1f))

                StepItem(
                    Icons.Default.LocalHospital,
                    "Chuyên khoa",
                    checkSelectCK
                )

                DottedLine(selected = checkForm,
                    modifier = Modifier.weight(1f))

                StepItem(Icons.Default.Description, "Triệu chứng", checkForm)
            }
            Spacer(Modifier.height(5.dp))
            Column(modifier = Modifier.padding(10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)){
                Text("Giới tính",
                    style = NormalText,
                    fontWeight = FontWeight.Bold)
                Column(modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally) {
                    GenderTabs(forumCVM)
                }
                Text("Tuổi",
                    style = NormalText,
                    fontWeight = FontWeight.Bold)
                AgeSlider(forumCVM)
            }

                if(!checkSelectCK){
                    Card (
                        modifier = Modifier.fillMaxWidth().padding(vertical = 10.dp).clickable{showCk=true},
                        colors = CardDefaults.cardColors(containerColor = Color.White),//cho màu nền này
                        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)//đổ bóng á
                    ) {
                        Column(modifier = Modifier.fillMaxWidth().padding(15.dp)) {
                            Text(
                                "Vui lòng chọn chuyên khoa",
                                style = NormalText,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                "Chưa chọn chuyên khoa",
                                style = NormalText,
                                color = Color.Red
                            )
                        }
                    }
                }
                else{
                    Card (
                        modifier = Modifier.fillMaxWidth().padding(top= 10.dp, bottom = 5.dp).clickable{showCk=true},
                        colors = CardDefaults.cardColors(containerColor = Color.White),//cho màu nền này
                        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)//đổ bóng á
                    ) {
                        Column(modifier = Modifier.fillMaxWidth().padding(15.dp)) {
                            Text(
                                "Vui lòng chọn chuyên khoa",
                                style = NormalText,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                forumCVM.specialty,
                                style = NormalText,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                    OutlinedTextField(
                        value = forumCVM.title,
                        onValueChange = { forumCVM.onTitleChange( it) },
                        placeholder  = { Text("Nhập tiêu đề (Tóm tắt nội dung câu hỏi)", style = NormalText) },
                        shape = RoundedCornerShape(12.dp),
                        textStyle = TextStyle(fontSize = 13.sp),
                        modifier = Modifier.fillMaxWidth().padding(top = 15.dp, start = 10.dp, end = 10.dp)
                    )
                    Spacer(Modifier.height(5.dp))
                    OutlinedTextField(
                        value = forumCVM.description,
                        onValueChange = { forumCVM.onDescriptionChange( it) },
                        placeholder  = { Text("Nhập nội dung câu hỏi:\n" +
                                "(Vui lòng mô tả vấn đề bạn muốn báo cáo)\n" +
                                "- Bạn có triệu chứng gì, kéo dài bao lâu?\n" +
                                "- Bạn đã đi khám và dùng thuốc chưa?\n", style = NormalText)},
                        shape = RoundedCornerShape(12.dp),
                        textStyle = TextStyle(fontSize = 13.sp),
                        modifier = Modifier.fillMaxWidth().padding(10.dp).heightIn(min = 120.dp)
                    )
                }
            }


        if (showCk) {
            ModalBottomSheet(
                onDismissRequest = { showCk = false },
                sheetState = sheetState
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(10.dp)
                ) {
                    Text(
                        modifier = Modifier.fillMaxWidth(),
                        text = "Loại bệnh",
                        style = TitleText,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Column(modifier = Modifier.fillMaxWidth().padding(start = 10.dp)) {
                        Row {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth().weight(1f)
                            ) {
                                Card(
                                    modifier = Modifier
                                        .padding(8.dp)
                                        .fillMaxWidth().clickable{ forumCVM.onSpecialtyChange("Chuyên khoa")
                                        checkSelectCK = true
                                        showCk = false}
                                ) {
                                    Column(
                                        modifier = Modifier.padding(10.dp)
                                    ) {
                                        Text(
                                            text = "BS.Chuyên khoa",
                                            style = NormalText
                                        )
                                    }
                                }
                                Card(
                                    modifier = Modifier
                                        .padding(8.dp)
                                        .fillMaxWidth()
                                ) {
                                    Column(
                                        modifier = Modifier.padding(10.dp).clickable{forumCVM.onSpecialtyChange("Bệnh lý")
                                        checkSelectCK = true
                                        showCk = false}
                                    ) {
                                        Text(
                                            text = "BS.Da liễu Bệnh lý",
                                            style = NormalText
                                        )
                                    }
                                }
                            }
                            Card(
                                modifier = Modifier
                                    .padding(8.dp)
                                    .fillMaxWidth().weight(1f).clickable{ forumCVM.onSpecialtyChange("Thẩm mỹ")
                                    checkSelectCK = true
                                    showCk = false}
                            ) {
                                Column(
                                    modifier = Modifier.padding(10.dp)
                                ) {
                                    Text(
                                        text = "BS.Da liễu Thẩm mỹ",
                                        style = NormalText
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
