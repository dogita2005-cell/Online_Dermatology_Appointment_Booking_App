package com.example.dacn1

import android.annotation.SuppressLint
import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.dacn1.model.User
import com.example.dacn1.until.Resource
import com.example.dacn1.viewmodel.RegisterVM
import kotlinx.coroutines.launch

@Composable
fun RegisterScreen(navController: NavController, registerVM: RegisterVM){
    RegisterCard(navController,registerVM)
}
@Composable
fun RegisterCard(navController: NavController, registerVM: RegisterVM) {
    val snackbarHostState= remember { SnackbarHostState() }// như toats là một trạng thái giúp hiển thị và kiểm soát Snackbar (thông báo bật lên).
    Scaffold (
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ){ paddingValues ->
        RegisterForm(navController,snackbarHostState,registerVM,paddingValues)
    }
}

@SuppressLint("SuspiciousIndentation")
@Composable
fun RegisterForm(navController: NavController,snackbarHostState: SnackbarHostState,registerVM: RegisterVM, paddingValues: PaddingValues) {
    var email by remember { mutableStateOf("") }
    var name by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var rePassword by remember { mutableStateOf("") }
    val coroutineScope = rememberCoroutineScope()//dùng để kích hoạt snackbarHost cái này là c=dùng chạy tác vụ song song không liên quan đến luồng chính
    val isRegisEnabled = email.isNotBlank() && password.isNotBlank() && rePassword.isNotBlank() && name.isNotBlank() && phone.isNotBlank() && phone.length==10

    val context= LocalContext.current
    val authState by registerVM.authState.observeAsState()
    LaunchedEffect(authState) {
        when (authState) {
            is Resource.Success -> {
                Toast.makeText(context, "Đăng ký thành công", Toast.LENGTH_SHORT).show()
                navController.navigate(Screen.LOGIN.route)
                registerVM.resetAuth() // Đặt lại authState để tránh bị xử lý lại
            }
            is Resource.Error -> {
                Toast.makeText(context, (authState as Resource.Error).message, Toast.LENGTH_SHORT).show()
                registerVM.resetAuth()
            }
            else -> {}
        }
    }
    Box(
        modifier = Modifier.fillMaxSize().background(Color.LightGray),
        contentAlignment = Alignment.Center
    ) {
        Card(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 32.dp)
                .padding(paddingValues),
            colors = CardDefaults.cardColors(containerColor = Color.White),//màu nền
            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)//hào quang
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(36.dp, 24.dp).verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Image(
                    painter = painterResource(id = R.drawable.bannerregister),
                    contentDescription = null,
                    contentScale = ContentScale.Fit // Cắt ảnh để vừa với màn hình mà không bị méo
                )
                Spacer(modifier = Modifier.height(20.dp))
                OutlinedTextField(
                    modifier = Modifier.fillMaxWidth(),
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Name") },
                )
                OutlinedTextField(
                    modifier = Modifier.fillMaxWidth(),
                    value = phone,
                    onValueChange = { phone = it },
                    label = { Text("Phone") },
                )
                OutlinedTextField(
                    modifier = Modifier.fillMaxWidth(),
                    value = email,
                    onValueChange = { email = it },
                    label = { Text("Email") },
                )
                OutlinedTextField(
                    modifier = Modifier.fillMaxWidth(),
                    value = password,
                    onValueChange = { password = it },
                    label = { Text("Mật khẩu") },
                    visualTransformation = PasswordVisualTransformation()
                )
                OutlinedTextField(
                    modifier = Modifier.fillMaxWidth(),
                    value = rePassword,
                    onValueChange = { rePassword = it },
                    label = { Text("Nhập lại mật khẩu") },
                    visualTransformation = PasswordVisualTransformation()
                )
                Spacer(modifier = Modifier.height(16.dp))
                Button(
                    onClick = {
                        if (password != rePassword) {
                            coroutineScope.launch {
                                snackbarHostState.showSnackbar(
                                    message = "mật khẩu không khớp",
                                    duration = SnackbarDuration.Short
                                )
                            }
                        }
                        else{
                            registerVM.Register(User(null,name,email,password,"Client",phone))
                        }
                    },
                    enabled = isRegisEnabled,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isRegisEnabled) Color.DarkGray else Color.LightGray,
                        contentColor = Color.White
                    ),
                    modifier = Modifier.fillMaxWidth().defaultMinSize(40.dp)
                ) {
                    Text("Đăng ký", fontWeight = FontWeight.Bold)
                }
                Button(
                    onClick = {
                        navController.navigate(Screen.LOGIN.route)
                    },
                    modifier = Modifier.fillMaxWidth().defaultMinSize(40.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color.DarkGray,
                        contentColor = Color.White
                    )
                )
                {
                    Text("Quay lại", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

