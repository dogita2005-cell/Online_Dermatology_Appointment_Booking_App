package com.example.dacn1.doctorui

import android.app.DatePickerDialog
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import coil.compose.AsyncImage
import com.example.dacn1.BottombarAST
import com.example.dacn1.MenuDoctor
import com.example.dacn1.NormalText
import com.example.dacn1.R
import com.example.dacn1.TitleText
import com.example.dacn1.model.ProfileDoctor
import com.example.dacn1.viewmodel.doctor_viewmodel.ProfileDoctorVM
import java.util.Calendar

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileDoctor(navController: NavHostController, profileDoctorVM: ProfileDoctorVM){
    var checkMenu by remember { mutableStateOf(false) }
    val context = LocalContext.current
    val calendar = Calendar.getInstance()
    val year = calendar.get(Calendar.YEAR)
    val month = calendar.get(Calendar.MONTH)
    val day = calendar.get(Calendar.DAY_OF_MONTH)

    var selectedImageUri by remember { mutableStateOf<Uri?>(null) }

    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        selectedImageUri = uri
        profileDoctorVM.setAvatar(uri)
    }
    //get profile
    LaunchedEffect(Unit) {
        profileDoctorVM.loadProfile()
    }

    //Update
    val checkUpdate by profileDoctorVM.checkUpdate.observeAsState()
    LaunchedEffect(checkUpdate) {
        if (checkUpdate == false) {
            Toast.makeText(context, "Kiểm tra lại thông tin", Toast.LENGTH_SHORT).show()
        } else if (checkUpdate == true ) {
            Toast.makeText(context, "đã cập nhật thành công", Toast.LENGTH_SHORT).show()
        }
        profileDoctorVM.resetUpdate()
    }


    val datePickerDialog = DatePickerDialog(
        context,
        { _, y, m, d ->
            profileDoctorVM.onBirthdayChange("$d/${m + 1}/$y")
        },
        year, month, day
    )
    Box(modifier = Modifier.fillMaxSize().background(color = Color.White)) {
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
                                "Thông tin bác sĩ",
                                style = TitleText,
                                fontSize = 17.sp
                            )
                        },
                        navigationIcon = {
                            IconButton(onClick = { checkMenu = true }) {
                                Icon(Icons.Default.Menu, contentDescription = "Menu")
                            }
                        },
                        colors = TopAppBarDefaults.topAppBarColors(
                            containerColor = Color.Transparent
                        )
                    )
                }
            },
            bottomBar = { BottombarAST(navController,"Cập nhật",profileDoctorVM.isFormValid())
                            {
                                profileDoctorVM.updateProfileDoctor()
                            }
                        },
        ) { innerPadding ->
            Column(
                modifier = Modifier.fillMaxSize().background(Color.White).padding(innerPadding).padding(horizontal = 10.dp)
                    .verticalScroll(rememberScrollState())
            )
            {
                Column(modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp))
                {
                    Card(
                        shape = CircleShape,
                        modifier = Modifier
                            .size(90.dp)
                            .clickable {
                                launcher.launch("image/*")
                            }
                    ) {
                        when {
                            selectedImageUri != null -> {
                                AsyncImage(
                                    model = selectedImageUri,
                                    contentDescription = null,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize()
                                )
                            }

                            profileDoctorVM.avatarUrl != null &&
                                    profileDoctorVM.avatarUrl!!.isNotBlank() -> {
                                AsyncImage(
                                    model = profileDoctorVM.avatarUrl,
                                    contentDescription = null,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize()
                                )
                            }

                            else -> {
                                Image(
                                    painter = painterResource(id = R.drawable.profiledoctor),
                                    contentDescription = null,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize()
                                )
                            }
                        }
                    }
                }
                Column (modifier = Modifier.fillMaxWidth().padding(10.dp),
                    verticalArrangement = Arrangement.spacedBy(5.dp)){
                    Text("Họ và tên", style = NormalText, fontWeight = FontWeight.Bold)
                    OutlinedTextField(
                        value = profileDoctorVM.name ,
                        textStyle = NormalText,
                        onValueChange = {profileDoctorVM.onNameChange(it)},
                        placeholder = {Text("Họ và tên", style = NormalText)},
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(Modifier.height(7.dp))
                    Text("Số điện thoại", style = NormalText, fontWeight = FontWeight.Bold)
                    OutlinedTextField(
                        value = profileDoctorVM.phone ,
                        onValueChange = {
                            if (it.length <= 10 && it.all { char -> char.isDigit() }) {
                                profileDoctorVM.onPhoneChange(it)
                            }
                        },
                        placeholder = {Text("Số điện thoại", style = NormalText)},
                        shape = RoundedCornerShape(16.dp),
                        textStyle = NormalText,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(Modifier.height(7.dp))
                    Text(
                        "Ngày sinh",
                        style = NormalText,
                        fontWeight = FontWeight.Bold
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {

                        OutlinedButton(
                            onClick = { datePickerDialog.show() },
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, Color.Black.copy(alpha = 0.5f)),
                            modifier = Modifier.weight(1f)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(), // Đảm bảo Row chiếm toàn bộ chiều rộng của button
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Start // Căn toàn bộ nội dung sang phải
                            ) {
                                Image(
                                    modifier = Modifier
                                        .size(35.dp)
                                        .padding(end = 10.dp), // Dùng padding(end) thay vì start để căn phải
                                    painter = painterResource(id = R.drawable.calendar),
                                    contentDescription = null,
                                    contentScale = ContentScale.Fit
                                )
                                Text(
                                    "Ngày sinh: ${profileDoctorVM.birthday}",
                                    color = Color.Black,
                                    style = NormalText,
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(8.dp))

                        // Gender
                        Row(
                            modifier = Modifier.weight(1f),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceEvenly
                        ) {

                            // Nam
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                RadioButton(
                                    selected = profileDoctorVM.gender == "Nam",
                                    onClick = { profileDoctorVM.onGenderChange("Nam") }
                                )
                                Text("Nam", style = NormalText)
                            }

                            // Nữ
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                RadioButton(
                                    selected = profileDoctorVM.gender == "Nữ",
                                    onClick = { profileDoctorVM.onGenderChange("Nữ") }
                                )
                                Text("Nữ", style = NormalText)
                            }
                        }
                    }

                    Spacer(Modifier.height(7.dp))
                    Text("Số Căn cước/ CMTND", style = NormalText, fontWeight = FontWeight.Bold)
                    OutlinedTextField(
                        value = profileDoctorVM.cmnd,
                        onValueChange = {profileDoctorVM.onCmndChange(it)},
                        placeholder = {Text("Nhập số căn cước/ CMTND", style = NormalText)},
                        shape = RoundedCornerShape(16.dp),
                        textStyle = NormalText,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(Modifier.height(7.dp))
                    Text("Địa chỉ", style = NormalText, fontWeight = FontWeight.Bold)
                    OutlinedTextField(
                        value = profileDoctorVM.address ,
                        onValueChange = {profileDoctorVM.onAddressChange(it)},
                        placeholder = {Text("Nhập địa chỉ", style = NormalText)},
                        shape = RoundedCornerShape(16.dp),
                        textStyle = NormalText,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = profileDoctorVM.street ,
                        onValueChange = {profileDoctorVM.onStreetChange(it)},
                        placeholder = {Text("Nhập tên đường", style = NormalText)},
                        shape = RoundedCornerShape(16.dp),
                        textStyle = NormalText,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(Modifier.height(7.dp))
                    Row (modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)){
                        Column (modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(5.dp)){
                            Text("Dân tộc", style = NormalText, fontWeight = FontWeight.Bold)
                            OutlinedTextField(
                                value = profileDoctorVM.ethnicity ,
                                onValueChange = {profileDoctorVM.onEthnicityChange(it)},
                                placeholder = {Text("Chọn dân tộc", style = NormalText)},
                                shape = RoundedCornerShape(16.dp),
                                textStyle = NormalText,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                        Column (modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(5.dp)){
                            Text("Quốc tịch", style = NormalText, fontWeight = FontWeight.Bold)
                            OutlinedTextField(
                                value = profileDoctorVM.nationality ,
                                onValueChange = {profileDoctorVM.onNationalityChange(it)},
                                placeholder = {Text("Chọn quốc tịch", style = NormalText)},
                                shape = RoundedCornerShape(16.dp),
                                textStyle = NormalText,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }

                    Spacer(Modifier.height(7.dp))
                    Text("Chuyên khoa", style = NormalText, fontWeight = FontWeight.Bold)
                    Row(horizontalArrangement = Arrangement.Center, modifier = Modifier.fillMaxWidth()) {
                        listOf("Tổng quát", "Thẩm mỹ", "Bệnh lý").forEach { specialty ->
                            val selected = profileDoctorVM.specialty == specialty
                            Button(
                                onClick = {
                                    profileDoctorVM.onSpecialtyChange(specialty)},
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (selected) Color(0xFF4CAF50) else Color.LightGray
                                )
                            ) {
                                Text(specialty, color = Color.White, style = NormalText)
                            }
                            Spacer(Modifier.width(8.dp))
                        }
                    }
                    Spacer(Modifier.height(7.dp))
                    Text("Kinh nghiệm", style = NormalText, fontWeight = FontWeight.Bold)
                    OutlinedTextField(
                        value = profileDoctorVM.experience ,
                        onValueChange = {profileDoctorVM.onChangeExperience(it)},
                        placeholder = {Text("Nhập thông tin về kinh niệm của bản thân", style = NormalText)},
                        shape = RoundedCornerShape(16.dp),
                        textStyle = NormalText,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(Modifier.height(7.dp))
                    Text("Nơi hiện tại công tác", style = NormalText, fontWeight = FontWeight.Bold)
                    OutlinedTextField(
                        value = profileDoctorVM.workplace ,
                        onValueChange = {profileDoctorVM.onWorkplaceChange(it)},
                        placeholder = {Text("Nhập thông tin nơi hiện tại công tác", style = NormalText)},
                        shape = RoundedCornerShape(16.dp),
                        textStyle = NormalText,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(Modifier.height(15.dp))
                }
            }
        }
        if (checkMenu) {
            MenuDoctor(checkMenu=checkMenu,navController) {checkMenu = false }
        }
    }
  }