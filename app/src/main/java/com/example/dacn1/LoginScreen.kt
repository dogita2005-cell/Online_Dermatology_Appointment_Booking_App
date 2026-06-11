package com.example.dacn1
import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.dacn1.until.Resource
import com.example.dacn1.viewmodel.LoginVM
import com.example.dacn1.viewmodel.SessionManager

@Composable
fun LoginScreen(
    navController: NavController,
    loginVM: LoginVM,
    sessionManager: SessionManager,
){
    LoginCard(navController,loginVM,sessionManager)
}

@Composable
fun LoginCard(
    navController: NavController,
    loginVM: LoginVM,
    sessionManager: SessionManager,
) {
    val snackbarHostState = remember { SnackbarHostState() }
    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { paddingValues ->
        LoginForm( navController,loginVM,paddingValues,sessionManager)
    }
}


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LoginForm(
    navController: NavController,
    loginVM: LoginVM,
    paddingValues: PaddingValues,
    sessionManager: SessionManager,
)
{
    val email by loginVM.email.observeAsState()
    val password by loginVM.password.observeAsState()
    val role by loginVM.role.observeAsState()


    var expanded by remember { mutableStateOf(false) }
    val roles = listOf("Client", "Doctor")

    val isInputValid = !email.isNullOrBlank() && !password.isNullOrBlank()
    val authState by loginVM.authState.observeAsState()

    val context = LocalContext.current

    LaunchedEffect (authState){
        when (authState) {
            is Resource.Success -> {
                sessionManager.loadCurrentUser()
                if(role == "Client") {
                    loginVM.setEmail(email?:"")
                    navController.navigate(Screen.HOME.route) {
                        popUpTo(Screen.LOGIN.route) { inclusive = true } // xoá Login khỏi back stack
                    }

                } else if(role=="Doctor"){
                    navController.navigate(Screen.DASHBOARD.route) {
                        popUpTo(Screen.LOGIN.route) { inclusive = true }
                    }
                }
                Toast.makeText(context,"Đăng nhập thành công", Toast.LENGTH_SHORT).show()
                loginVM.resetAuth()
            }
            is Resource.Error -> {
                val error = (authState as Resource.Error).message
                Toast.makeText(context,error, Toast.LENGTH_SHORT).show()
            }
            else->{}
        }
    }

    //giao diện nek
    Box(
        modifier = Modifier.fillMaxSize().background(Color.LightGray),
        contentAlignment = Alignment.Center,
    ){
        Card(//giống VBOX ... bên javafx
            modifier = Modifier.fillMaxWidth().padding(horizontal = 32.dp)//horizontal = padding trái & phải đều là 32.dp.
                .padding(paddingValues),
            colors = CardDefaults.cardColors(containerColor = Color.White),//cho màu nền này
            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)//đổ bóng á

        )
        {
            Column (
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(36.dp, 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,//ngang
                verticalArrangement = Arrangement.Center//dọc
            )
            {
                Image(
                    painter = painterResource(id = R.drawable.bannerlogin),
                    contentDescription = null,
                    contentScale = ContentScale.Fit // Cắt ảnh để vừa với màn hình mà không bị méo
                )
                Spacer(modifier = Modifier.height(20.dp))
                ExposedDropdownMenuBox(
                    expanded = expanded,
                    onExpandedChange = { expanded = !expanded },
                    modifier = Modifier
                        .fillMaxWidth()
                ) {
                    OutlinedTextField(
                        value = role ?: "",
                        onValueChange = {}, // không cho nhập tay
                        readOnly = true,
                        trailingIcon = {
                            ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded)
                        },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = Color.Gray,
                            unfocusedBorderColor = Color.LightGray,
                            focusedContainerColor = Color.White,
                            unfocusedContainerColor = Color.White
                        ),
                        modifier = Modifier
                            .menuAnchor()
                            .fillMaxWidth() // tùy chỉnh chiều rộng dropdown
                    )

                    DropdownMenu(
                        expanded = expanded,
                        onDismissRequest = { expanded = false },
                        modifier = Modifier.width(220.dp).background(Color.White),
                    ) {
                        roles.forEach { role ->
                            DropdownMenuItem(
                                text = {  Row(
                                    modifier = Modifier
                                        .fillMaxWidth(),
                                    horizontalArrangement = Arrangement.Center
                                ) {
                                    Text(role)
                                } },
                                onClick = {
                                    loginVM.setRole(role)
                                    expanded = false
                                }
                            )
                        }
                    }
                }

                UsernameField(
                    phone = email?:"",
                    onUsernameChange = { loginVM.setEmail(it) }
                )

                PasswordField(
                    password = password?:"",
                    onPasswordChange = { loginVM.setPassword(it)}
                )
//               RememberMeSwitch(rememberMe) { isChecked -> rememberMe = isChecked }
                Spacer(modifier = Modifier.height(16.dp))
                LoginButton(
                    isInputValid
                ) {
                    loginVM.login(email!!,password!!,role!!)
                }

                RegiButton {
                    navController.navigate(Screen.REGISTER.route){
                        popUpTo(Screen.LOGIN.route) { inclusive = true }
                    }
                }
            }
        }
    }
}
@Composable
fun UsernameField(phone:String, onUsernameChange:(String)->Unit)
{
    OutlinedTextField(
        modifier = Modifier.fillMaxWidth(),
        value = phone,
        onValueChange = onUsernameChange,
        label ={
            Text("Email")
        },
    )
}
@Composable
fun PasswordField(password: String, onPasswordChange: (String) -> Unit) {
    OutlinedTextField(
        modifier = Modifier.fillMaxWidth(),
        value = password,
        onValueChange = onPasswordChange,
        label = { Text("Mật khẩu") },
        visualTransformation = PasswordVisualTransformation()
    )
}

@Composable
fun LoginButton(isEnabled: Boolean, onLoginClick: () -> Unit) {
    Button(
        onClick = onLoginClick,
        enabled = isEnabled,
        colors = ButtonDefaults.buttonColors(
            containerColor = if (isEnabled) Color.DarkGray else Color.LightGray,
            contentColor = Color.White
        ),
        modifier = Modifier.fillMaxWidth().defaultMinSize(40.dp)
    ) {
        Text("Đăng nhập", fontWeight = FontWeight.Bold)
    }
}
@Composable
fun RegiButton(regiClick: () -> Unit){
    Button(
        onClick = regiClick,
        colors = ButtonDefaults.buttonColors(
            containerColor = Color.DarkGray,
            contentColor = Color.White
        ),
        modifier = Modifier.fillMaxWidth().defaultMinSize(40.dp)
    ) {
        Text("Đăng ký")
    }
}