package com.example.dacn1

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ExitToApp
import androidx.compose.material.icons.filled.FilterAlt
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Send
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.navigation.compose.currentBackStackEntryAsState
import coil.compose.AsyncImage
import com.example.dacn1.model.DoctorFilter
import com.example.dacn1.viewmodel.SessionManager
import com.example.dacn1.viewmodel.client_viewmodel.ForumCVM
import com.example.dacn1.viewmodel.doctor_viewmodel.ForumDoctorVM


// Topbar booking
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MyTopAppBar(
    searchQuery: String,
    onSearchQueryChange: (String) -> Unit,
    onMenuClick: () -> Unit,
    onApplyFilter: (DoctorFilter) -> Unit
) {

    var showFilter by remember { mutableStateOf(false) }

    var selectedSpecialty by remember { mutableStateOf<String?>(null) }
    var selectedGender by remember { mutableStateOf<String?>(null) }
    var sortOrder by remember { mutableStateOf<String?>(null) }
    var selectedRating by remember { mutableStateOf<Int?>(null) }

    val sheetState = rememberModalBottomSheetState()

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color.White)
    ) {
        TopAppBar(
            title = {
                SearchBox(
                    placeholder = "Tìm bác sĩ, địa điểm, chuyên khoa ...",
                    searchQuery = searchQuery,
                    onSearchQueryChange = onSearchQueryChange,
                    modifier = Modifier.padding(end = 4.dp)
                )
            },
            navigationIcon = {
                IconButton(onClick = onMenuClick) {
                    Icon(Icons.Default.ArrowBack, contentDescription = "Quay lại")
                }
            },
            actions = {
                IconButton(onClick = { showFilter = true }) {
                    Icon(
                        imageVector = Icons.Default.FilterAlt,
                        contentDescription = "Bộ lọc",
                        tint = if (selectedSpecialty != null || selectedGender != null || sortOrder != null || selectedRating != null)
                            Color(0xFF1E88E5) 
                        else
                            Color.Black
                    )
                }
            },
            colors = TopAppBarDefaults.topAppBarColors(
                containerColor = Color.White,
                titleContentColor = Color.Black,
                navigationIconContentColor = Color.Black,
                actionIconContentColor = Color.Black
            )
        )
        if (showFilter) {
            ModalBottomSheet(
                onDismissRequest = { showFilter = false },
                sheetState = sheetState
            ) {
                Column(Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Lọc kết quả", style = TitleText, fontWeight = FontWeight.Bold)
                        TextButton(
                            onClick = {
                                selectedSpecialty = null
                                selectedGender = null
                                sortOrder = null
                                selectedRating = null
                            }
                        ) {
                            Text("Xóa lọc", style = TitleText, color = Color.Red)
                        }
                    }

                    Spacer(Modifier.height(10.dp))

                    Text("Chuyên khoa", style = NormalText, fontWeight = FontWeight.Bold)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        val isTongquat = selectedSpecialty == "Tổng quát"
                        Button(
                            onClick = { selectedSpecialty = if (isTongquat) null else "Tổng quát" },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (isTongquat) Color(0xFF1E88E5) else Color(0xFFF0F0F0),
                                contentColor = if (isTongquat) Color.White else Color.Black
                            )
                        ) {
                            Text("Tổng quát", style = NormalText)
                        }

                        val isThamMy = selectedSpecialty == "Thẩm mỹ"
                        Button(
                            onClick = { selectedSpecialty = if (isThamMy) null else "Thẩm mỹ" },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (isThamMy) Color(0xFF1E88E5) else Color(0xFFF0F0F0),
                                contentColor = if (isThamMy) Color.White else Color.Black
                            )
                        ) {
                            Text("Thẩm mỹ", style = NormalText)
                        }

                        val isBenhLy = selectedSpecialty == "Bệnh lý"
                        Button(
                            onClick = { selectedSpecialty = if (isBenhLy) null else "Bệnh lý" },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (isBenhLy) Color(0xFF1E88E5) else Color(0xFFF0F0F0),
                                contentColor = if (isBenhLy) Color.White else Color.Black
                            )
                        ) {
                            Text("Bệnh lý", style = NormalText)
                        }
                    }

                    Spacer(Modifier.height(10.dp))

                    Text("Giới tính",style = NormalText, fontWeight = FontWeight.Bold)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        val isNam = selectedGender == "Nam"
                        Button(
                            onClick = { selectedGender = if (isNam) null else "Nam" },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (isNam) Color(0xFF1E88E5) else Color(0xFFF0F0F0),
                                contentColor = if (isNam) Color.White else Color.Black
                            )
                        ) {
                            Text("Nam", style = NormalText)
                        }

                        val isNu = selectedGender == "Nữ"
                        Button(
                            onClick = { selectedGender = if (isNu) null else "Nữ" },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (isNu) Color(0xFF1E88E5) else Color(0xFFF0F0F0),
                                contentColor = if (isNu) Color.White else Color.Black
                            )
                        ) {
                            Text("Nữ", style = NormalText)
                        }
                    }

                    Spacer(Modifier.height(10.dp))

                    Text("Sắp xếp đặt khám", style = NormalText, fontWeight = FontWeight.Bold)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        val isAsc = sortOrder == "asc"
                        Button(
                            onClick = { sortOrder = if (isAsc) null else "asc" },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (isAsc) Color(0xFF1E88E5) else Color(0xFFF0F0F0),
                                contentColor = if (isAsc) Color.White else Color.Black
                            )
                        ) {
                            Text("Tăng dần", style = NormalText)
                        }

                        val isDesc = sortOrder == "desc"
                        Button(
                            onClick = { sortOrder = if (isDesc) null else "desc" },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (isDesc) Color(0xFF1E88E5) else Color(0xFFF0F0F0),
                                contentColor = if (isDesc) Color.White else Color.Black
                            )
                        ) {
                            Text("Giảm dần", style = NormalText)
                        }
                    }

                    Spacer(Modifier.height(10.dp))

                    Text("Đánh giá tối thiểu", style = NormalText, fontWeight = FontWeight.Bold)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        (1..5).forEach { star ->
                            val isSelected = selectedRating == star
                            Button(
                                onClick = { selectedRating = if (isSelected) null else star },
                                modifier = Modifier.weight(1f), // Chia đều kích thước cho 5 ngôi sao
                                contentPadding = PaddingValues(0.dp), // Thu gọn padding để vừa màn hình
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (isSelected) Color(0xFFFFB300) else Color(0xFFF0F0F0), // Màu vàng cho sao
                                    contentColor = if (isSelected) Color.White else Color.Black
                                )
                            ) {
                                Text("$star⭐", style = NormalText)
                            }
                        }
                    }

                    Spacer(Modifier.height(20.dp))

                    Button(
                        onClick = {
                            onApplyFilter(
                                DoctorFilter(
                                    specialty = selectedSpecialty,
                                    gender = selectedGender,
                                    sortByAppointments = sortOrder,
                                    minRating = selectedRating
                                )
                            )
                            showFilter = false
                        },
                        modifier = Modifier.fillMaxWidth().height(50.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF42A5F5))
                    ) {
                        Text("Áp dụng bộ lọc",  style = NormalText,fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    }

                    Spacer(Modifier.height(20.dp))
                }
            }
        }
    }
}
// bottom bar home client
@Composable
fun BottomNavigationBarClient(navController: NavController) {
    val items = listOf(
        Screen.HOME,
        Screen.FORUM,
        Screen.BOOKINGHISTORY,
        Screen.PROFILE
    )

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .height(107.dp), //  Giảm chiều cao thanh bottom nav tại đây
        color = Color.White,
        contentColor = Color.Black,
        shadowElevation = 4.dp
    ) {
        val navBackStackEntry by navController.currentBackStackEntryAsState()
        val currentRoute = navBackStackEntry?.destination?.route

        NavigationBar(
            modifier = Modifier.fillMaxSize(),
            containerColor = Color.Transparent,
            contentColor = Color.Black,
            tonalElevation = 0.dp
        ) {
            items.forEach { item ->
                NavigationBarItem(
                    icon = {
                        when (val icon = item.icon) {
                            is ImageVector -> Icon(imageVector = icon, contentDescription = item.label)
                            is Int -> Image(painter = painterResource(id = icon),
                                contentDescription = item.label,
                                modifier = Modifier.size(25.dp))
                            else -> {} // Nếu không có icon, để trống
                        }
                    }
                    ,
                    label = {
                        item.label?.let {
                            Text(
                                text = it,
                                fontSize = 10.sp, // Giảm size chữ
                                maxLines = 1
                            )
                        }
                    },
                    selected = currentRoute == item.route,
                    onClick = {
                        navController.navigate(item.route) {
                            popUpTo(Screen.HOME.route) { inclusive = true }
                            launchSingleTop = true
                            restoreState = true
                        }
                    },
                    alwaysShowLabel = true // hoặc false nếu muốn chỉ hiện label khi được chọn
                )
            }
        }
    }
}

// top bar forum
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TopAppBarForum(
    forumCVM: ForumCVM,
    sessionManager: SessionManager,
    searchQuery: String,
    onSearchQueryChange: (String) -> Unit,
    onMenuClick: () -> Unit,
    onApplyFilter: (String?) -> Unit
) {
    var showFilter by remember { mutableStateOf(false) }
    val sheetState = rememberModalBottomSheetState()
    var selectedSpecialty by remember { mutableStateOf<String?>(null) }

    val tabs = listOf("Tất cả", "Câu hỏi của bạn")
    val my by sessionManager.currentUser.collectAsState()
    val currentUserId = my?.id ?: "" // 🔥 Lấy ID để dùng cho logic Like

    Column(
        modifier = Modifier.fillMaxWidth().background(Color.White)
    ) {
        TopAppBar(
            title = { Text("Cộng đồng hỏi đáp", style = TitleText) },
            navigationIcon = {
                IconButton(onClick = onMenuClick) {
                    Icon(Icons.Default.ArrowBack, contentDescription = "back")
                }
            },
            colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent)
        )

        TabRow(selectedTabIndex = tabs.indexOf(forumCVM.stateForum)) {
            tabs.forEach { title ->
                Tab(
                    selected = forumCVM.stateForum == title,
                    onClick = {
                        forumCVM.onStateChange(title)
                        if (title == "Tất cả") {
                            // 🔥 Truyền currentUserId vào để nó hiện đúng tim đỏ/đen
                            forumCVM.getAllQuestions(currentUserId)
                        } else {
                            my?.id?.let { forumCVM.getQuestionsByUser(it) }
                        }
                    },
                    text = { Text(title, style = NormalText) }
                )
            }
        }

        Spacer(Modifier.height(5.dp))

        Row(
            modifier = Modifier.fillMaxWidth().padding(start = 20.dp, end = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            SearchBox(
                placeholder = "Tìm kiếm câu hỏi....",
                searchQuery = searchQuery,
                onSearchQueryChange = onSearchQueryChange,
                modifier = Modifier.weight(1f)
            )
            Spacer(Modifier.width(8.dp))
            Card(
                onClick = { showFilter = true },
                shape = RoundedCornerShape(10.dp),
                colors = CardDefaults.cardColors(
                    containerColor = if (selectedSpecialty != null) Color(0xFFE3F2FD) else Color.White
                ),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
                border = BorderStroke(1.dp, if (selectedSpecialty != null) Color(0xFF42A5F5) else Color.LightGray)
            ) {
                Box(modifier = Modifier.padding(8.dp), contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Default.FilterAlt,
                        contentDescription = "filter",
                        tint = if (selectedSpecialty != null) Color(0xFF1E88E5) else Color.Black,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }

    // --- BOTTOM SHEET LỌC CHUYÊN KHOA ---
    if (showFilter) {
        ModalBottomSheet(onDismissRequest = { showFilter = false }, sheetState = sheetState) {
            Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 10.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("Lọc chủ đề", style = TitleText, fontWeight = FontWeight.Bold)
                    TextButton(onClick = {
                        selectedSpecialty = null
                        onApplyFilter(null)
                        showFilter = false
                    }) {
                        Text("Xóa lọc", style = TitleText, color = Color.Red)
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))
                Text(text = "Chuyên khoa", style = NormalText, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(10.dp))

                // Các nút lọc của Tài (Giữ nguyên giao diện)
                FilterButton("BS.Chuyên khoa", selectedSpecialty == "Chuyên khoa") { selectedSpecialty = it }
                FilterButton("BS.Da liễu Bệnh lý", selectedSpecialty == "Bệnh lý") { selectedSpecialty = it }
                FilterButton("BS.Da liễu Thẩm mỹ", selectedSpecialty == "Thẩm mỹ") { selectedSpecialty = it }

                Spacer(Modifier.height(20.dp))
                Button(
                    onClick = {
                        onApplyFilter(selectedSpecialty)
                        showFilter = false
                    },
                    modifier = Modifier.fillMaxWidth().height(50.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF42A5F5))
                ) {
                    Text("Áp dụng bộ lọc", style = NormalText, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                }
                Spacer(Modifier.height(20.dp))
            }
        }
    }
}

@Composable
fun FilterButton(label: String, isSelected: Boolean, onClick: (String?) -> Unit) {
    Button(
        onClick = { onClick(if (isSelected) null else label.replace("BS.Da liễu ", "").replace("BS.", "")) },
        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
        shape = RoundedCornerShape(10.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = if (isSelected) Color(0xFF1E88E5) else Color(0xFFF0F0F0),
            contentColor = if (isSelected) Color.White else Color.Black
        )
    ) {
        Text(label, style = NormalText)
    }
}



@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TopAppBarForumDoctor(
    forumDoctorVM: ForumDoctorVM,
    sessionManager: SessionManager,
    searchQuery: String,
    onSearchQueryChange: (String) -> Unit,
    onMenuClick: () -> Unit,
    onApplyFilter: (String?) -> Unit
) {
    var showFilter by remember { mutableStateOf(false) }
    val sheetState = rememberModalBottomSheetState()

    // State lưu tạm giá trị chuyên khoa chọn trong sheet
    var selectedSpecialty by remember { mutableStateOf<String?>(null) }

    val tabs = listOf("Tất cả", "Câu trả lời có bạn")
    val my by sessionManager.currentUser.collectAsState()

    // 🔥 Lấy ID bác sĩ để truyền vào hàm check Like
    val currentDoctorId = my?.id ?: ""

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color.White)
    ) {
        TopAppBar(
            title = {
                Text("Cộng đồng bác sĩ", style = TitleText)
            },
            navigationIcon = {
                IconButton(onClick = onMenuClick) {
                    Icon(Icons.Default.Menu, contentDescription = "Menu")
                }
            },
            colors = TopAppBarDefaults.topAppBarColors(
                containerColor = Color.Transparent
            )
        )
        TabRow(
            selectedTabIndex = tabs.indexOf(forumDoctorVM.stateForum)
        ) {
            tabs.forEach { title ->
                Tab(
                    selected = forumDoctorVM.stateForum == title,
                    onClick = {
                        forumDoctorVM.onStateChange(title)

                        if (title == "Tất cả") {
                            // 🔥 Truyền thêm ID vào để load danh sách kèm trạng thái Like
                            forumDoctorVM.getAllQuestions(currentDoctorId)
                        } else {
                            // Tab này đã có logic lấy theo ID bác sĩ rồi
                            my?.id?.let { forumDoctorVM.getQuestionsByDoctor(it) }
                        }
                    },
                    text = { Text(title, style = NormalText) }
                )
            }
        }
        Spacer(Modifier.height(5.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 20.dp, end = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            SearchBox(
                placeholder = "Tìm câu hỏi bệnh nhân....",
                searchQuery = searchQuery,
                onSearchQueryChange = onSearchQueryChange,
                modifier = Modifier.weight(1f)
            )
            Spacer(Modifier.width(8.dp))
            Card(
                onClick = { showFilter = true },
                shape = RoundedCornerShape(10.dp),
                colors = CardDefaults.cardColors(
                    containerColor = if (selectedSpecialty != null) Color(0xFFE3F2FD) else Color.White
                ),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
                border = BorderStroke(1.dp, if (selectedSpecialty != null) Color(0xFF42A5F5) else Color.LightGray)
            ) {
                Box(
                    modifier = Modifier.padding(8.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.FilterAlt,
                        contentDescription = "filter",
                        tint = if (selectedSpecialty != null) Color(0xFF1E88E5) else Color.Black,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }

    // --- MODAL BOTTOM SHEET (Lọc chuyên khoa) ---
    if (showFilter) {
        ModalBottomSheet(
            onDismissRequest = { showFilter = false },
            sheetState = sheetState
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Lọc chuyên khoa", style = TitleText, fontWeight = FontWeight.Bold)
                    TextButton(
                        onClick = {
                            selectedSpecialty = null
                            onApplyFilter(null)
                            showFilter = false
                        }
                    ) {
                        Text("Xóa lọc", style = TitleText, color = Color.Red)
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))
                Text("Chuyên khoa", style = NormalText, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(10.dp))

                // Các nút lọc
                SpecialtyFilterButton("BS.Chuyên khoa", selectedSpecialty == "Chuyên khoa") {
                    selectedSpecialty = if (it) null else "Chuyên khoa"
                }

                SpecialtyFilterButton("BS.Da liễu Bệnh lý", selectedSpecialty == "Bệnh lý") {
                    selectedSpecialty = if (it) null else "Bệnh lý"
                }

                SpecialtyFilterButton("BS.Da liễu Thẩm mỹ", selectedSpecialty == "Thẩm mỹ") {
                    selectedSpecialty = if (it) null else "Thẩm mỹ"
                }

                Spacer(Modifier.height(20.dp))

                Button(
                    onClick = {
                        onApplyFilter(selectedSpecialty)
                        showFilter = false
                    },
                    modifier = Modifier.fillMaxWidth().height(50.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF42A5F5))
                ) {
                    Text("Áp dụng", style = NormalText, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                }
                Spacer(Modifier.height(20.dp))
            }
        }
    }
}

// Hàm bổ trợ vẽ Button cho gọn code
@Composable
fun SpecialtyFilterButton(text: String, isSelected: Boolean, onClick: (Boolean) -> Unit) {
    Button(
        onClick = { onClick(isSelected) },
        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
        shape = RoundedCornerShape(10.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = if (isSelected) Color(0xFF1E88E5) else Color(0xFFF0F0F0),
            contentColor = if (isSelected) Color.White else Color.Black
        )
    ) {
        Text(text, style = NormalText)
    }
}

// top bar home client
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TopBarHome() {
    TopAppBar(
        title = {
            Column ( horizontalAlignment = Alignment.CenterHorizontally){
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.logo2),
                        contentDescription = null,
                        modifier = Modifier.size(40.dp),
                        contentScale = ContentScale.Crop
                    )
                    Spacer(Modifier.width(5.dp))
                    Text(text = "Skiles Booking",
                        style = TitleText)
                }
                Spacer(Modifier.height(5.dp))
                Text("Ứng dụng chăm sóc sức khỏe trực tuyến 247",
                    style = NormalText,
                    fontWeight = FontWeight.Bold)

            }
        },
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = Color.White,
            titleContentColor = Color.Black
        )
    )
}


// Top bar question
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TopBarQuestion(
    tile:String,
    onMenuClick: () -> Unit
){
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color.White) // Đặt màu nền giống TopAppBar để nhìn liền thành 1 khối
    ) {
        TopAppBar(
            title = {
                Text(
                    tile,
                    style = TitleText
                )
            },
            navigationIcon = {
                IconButton(onClick = onMenuClick) {
                    Icon(Icons.Default.ArrowBack, contentDescription = "back")
                }
            },
            colors = TopAppBarDefaults.topAppBarColors(
                containerColor = Color.Transparent // Sửa thành Transparent vì Column ở ngoài đã màu trắng
            )
        )
    }
}

// Bottom bar of Ask question
@Composable
fun BottomBarAskQuestion(
    title: String,
    symptomDescription: String,
    forumCVM: ForumCVM,
    onSendClick: () -> Unit
) {
    var selectedImageUri by remember { mutableStateOf<Uri?>(null) }

    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        selectedImageUri = uri
        uri?.let { forumCVM.onImageChange(it) }
    }
    Surface(
        modifier = Modifier
            .fillMaxWidth()
//            .height(120.dp)
            .navigationBarsPadding(),
        color = Color.White,
        shadowElevation = 4.dp
    ) {
        Column(Modifier.padding(10.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.Image,
                    contentDescription = "Ảnh",
                    modifier = Modifier.clickable {
                        launcher.launch("image/*")
                    }
                )

                Spacer(Modifier.width(6.dp))

                Text(
                    "Thêm ảnh liên quan",
                    style = NormalText, fontWeight = FontWeight.Bold,
                    modifier = Modifier.clickable {
                        launcher.launch("image/*")
                    }
                )
            }

            selectedImageUri?.let { uri ->
                Spacer(Modifier.height(8.dp))
                AsyncImage(
                    model = uri,
                    contentDescription = null,
                    modifier = Modifier.size(60.dp)
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                IconButton(
                    onClick = { onSendClick() },
                    enabled = title.isNotBlank() && symptomDescription.isNotBlank()
                ) {
                    Icon(
                        imageVector = Icons.Default.Send,
                        contentDescription = "Gửi",
                        // Bạn có thể tùy chỉnh màu sắc khi nút bị disable hoặc enable
                        tint = if (title.isNotBlank() && symptomDescription.isNotBlank())
                            Color(0xFF2196F3) else Color.Gray
                    )
                }
            }
        }
    }
}

@Composable
fun BottombarAST(navController: NavController,nameButon: String, condition: Boolean,
                 onMenuClick: () -> Unit){
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .height(107.dp)
            .navigationBarsPadding(),
        color = Color.White,
        contentColor = Color.Black,
        shadowElevation = 4.dp
    ) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Button(
                onClick = {onMenuClick()},
                enabled = condition,
                modifier = Modifier
                    .width(200.dp)
                    .height(45.dp),
            ) {
                Text(nameButon, style = NormalText, fontWeight = FontWeight.Bold)
            }
        }
    }
}


//menu doctor
@Composable
fun Menu(navController: NavController,checkMenu: Boolean) {
    if (checkMenu) {
        Card(
            modifier = Modifier.width(290.dp).safeDrawingPadding().fillMaxHeight(),
            colors = CardDefaults.cardColors(containerColor = Color.White)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(15.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Image(
                    modifier = Modifier.size(60.dp),
                    painter = painterResource(id = R.drawable.logo_skiles),
                    contentDescription = null,
                    contentScale = ContentScale.Crop // Cắt ảnh để vừa với màn hình mà không bị méo
                )
                Spacer(Modifier.width(15.dp))
                Text("TIPLANE", modifier = Modifier.weight(1f), fontWeight = FontWeight.Bold)
                Icon(Icons.Default.Close, contentDescription = "Menu")

            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable {  }
                    .padding(horizontal = 26.dp, vertical = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(Icons.Default.Home, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Trang chủ", fontSize = 16.sp, fontWeight = FontWeight.Bold)
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { }
                    .padding(horizontal = 26.dp, vertical = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(Icons.Default.Add, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Thêm chuyến bay", fontSize = 16.sp, fontWeight = FontWeight.Bold)
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { }
                    .padding(horizontal = 26.dp, vertical = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Image(
                    modifier = Modifier.size(27.dp),
                    painter = painterResource(id = R.drawable.icon_history),
                    contentDescription = null,
                    contentScale = ContentScale.Crop // Cắt ảnh để vừa với màn hình mà không bị méo
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text("Lịch sử đặt vé", fontSize = 16.sp, fontWeight = FontWeight.Bold)
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { }
                    .padding(horizontal = 26.dp, vertical = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Image(
                    modifier = Modifier.size(27.dp),
                    painter = painterResource(id = R.drawable.cancelschedule),
                    contentDescription = null,
                    contentScale = ContentScale.Crop // Cắt ảnh để vừa với màn hình mà không bị méo
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text("Các vé đã hủy", fontSize = 16.sp, fontWeight = FontWeight.Bold)
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { }
                    .padding(horizontal = 26.dp, vertical = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(Icons.Default.Settings, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Cài đặt", fontSize = 16.sp, fontWeight = FontWeight.Bold)
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable {
                        navController.navigate(Screen.LOGIN.route) {
                            popUpTo(0) { inclusive = true } // Xóa toàn bộ back stack
                            launchSingleTop = true // Tránh tạo nhiều instance của LOGIN
                        }
                    }
                    .padding(horizontal = 26.dp, vertical = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(Icons.Default.ExitToApp, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Đăng xuất", fontSize = 16.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}


