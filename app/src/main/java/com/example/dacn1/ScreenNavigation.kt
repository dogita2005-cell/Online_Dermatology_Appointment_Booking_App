package com.example.dacn1

import android.annotation.SuppressLint
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Home
import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.dacn1.doctorui.AddShiftScreen
import com.example.dacn1.doctorui.AppointmentStatusScreen
import com.example.dacn1.doctorui.DashboardScreen
import com.example.dacn1.doctorui.ForumDoctorScreen
import com.example.dacn1.doctorui.ProfileDoctor
import com.example.dacn1.doctorui.QuestionDoctorScreen
import com.example.dacn1.repository.AuthReposity
import com.example.dacn1.repository.AppointmentRepository
import com.example.dacn1.repository.ChatRepository
import com.example.dacn1.repository.ClientRepo.AppointmentReviewRepository
import com.example.dacn1.repository.ClientRepo.GetProfileDoctorRepo
import com.example.dacn1.repository.ClientRepo.GetScheduleDoctorRepo
import com.example.dacn1.repository.ClientRepo.ProfileUserRepository
import com.example.dacn1.repository.CommentRepository
import com.example.dacn1.repository.DoctorRepo.DashboardRepository
import com.example.dacn1.repository.DoctorRepo.ProfileDoctorRepo
import com.example.dacn1.repository.DoctorRepo.ScheduleDoctorRepo
import com.example.dacn1.repository.DoctorStatsRepository
import com.example.dacn1.repository.QuestionRepository
import com.example.dacn1.viewmodel.ChatViewModel
import com.example.dacn1.viewmodel.CommentViewModel
import com.example.dacn1.viewmodel.LoginVM
import com.example.dacn1.viewmodel.RegisterVM
import com.example.dacn1.viewmodel.SessionManager
import com.example.dacn1.viewmodel.client_viewmodel.AppointmentReviewViewModel
import com.example.dacn1.viewmodel.client_viewmodel.AppointmentViewModel
import com.example.dacn1.viewmodel.client_viewmodel.DoctorStatsViewModel
import com.example.dacn1.viewmodel.client_viewmodel.GetProfiledoctorVM
import com.example.dacn1.viewmodel.client_viewmodel.GetScheduleDoctorVM
import com.example.dacn1.viewmodel.client_viewmodel.ForumCVM
import com.example.dacn1.viewmodel.client_viewmodel.ProfileUserVM
import com.example.dacn1.viewmodel.doctor_viewmodel.AppointmentDoctorVM
import com.example.dacn1.viewmodel.doctor_viewmodel.DashboardVM
import com.example.dacn1.viewmodel.doctor_viewmodel.ForumDoctorVM
import com.example.dacn1.viewmodel.doctor_viewmodel.ProfileDoctorVM
import com.example.dacn1.viewmodel.doctor_viewmodel.ScheduleDoctorVM

enum class Screen(val route: String,val icon: Any? = null, val label: String? = null) {
    // Client screen
    LOGIN("Login"),
    REGISTER("Register"),
    BOOKING("Booking"),
    //Bottom bar
    HOME("Home",Icons.Default.Home,"Trang chủ"),
    BOOKINGHISTORY("BookingHistory", Icons.Default.History,"Lịch sử"),
    PROFILEDOCTORC("ProfileDoctorScreen"),
    ATS("AppointmentTimeScreen"),
    ATSV("AppointmentValidator"),
    FORUM("Forum",Icons.Default.Groups, "Cộng đồng"),
    QUESTION("Question"),
    ASKQUESTION("AskQuestion"),
    PROFILE("ProfileUserScreen",Icons.Default.AccountCircle,"Cá nhân"),
    UPDATEPROFILE("UpdateProfileScreen"),
    DIAGNOISIS("SkinDiagnosisScreen"),

    //Doctor
    ADDSHIFTSCREEN("AddShiftScreen"),
    ASS("AppointmentStatusScreen"),
    DASHBOARD("DashboardSceen"),
    PROFILEDOCTORSCREEN("ProfileDoctor"),
    FORUMDOCTOR("ForumDoctorScreen"),
    QUESTIONDOCTORSCREEN("QuestionDoctorScreen"),

}
@SuppressLint("ViewModelConstructorInComposable")
@Composable
fun ScreenNavigation(){

    // repository
    val authReposity = AuthReposity();
    val doctorStatsRepo = DoctorStatsRepository()
    val chatRepository = ChatRepository()
    val questionRepository = QuestionRepository()
    val commentRepository = CommentRepository()

    //Doctor repository
    val profiledoctorRepo = ProfileDoctorRepo()
    val scheduleDoctorRepo = ScheduleDoctorRepo()
    val dashboardRepository  = DashboardRepository()

    //Client repository
    val profileDoctorCRepo = GetProfileDoctorRepo()
    val getScheduleDoctorRepo = GetScheduleDoctorRepo()
    val appointmentRepository = AppointmentRepository()
    val appointmentReviewRepository = AppointmentReviewRepository()
    val profileUserRepository = ProfileUserRepository()


    // View model
    val sessionManager = SessionManager(authReposity)
    val loginVM = LoginVM(authReposity)
    val registerVM = RegisterVM(authReposity)
    val doctorStatsViewModel = DoctorStatsViewModel(doctorStatsRepo)
    val chatViewModel = ChatViewModel(chatRepository)
    val forumCVM = ForumCVM(questionRepository)
    val commentViewModel = CommentViewModel(commentRepository)


    // Client viewmodel
    val profileDoctorVMGet = GetProfiledoctorVM(profileDoctorCRepo)
    val getScheduleDoctorVM = GetScheduleDoctorVM(getScheduleDoctorRepo)
    val appointmentReviewViewModel = AppointmentReviewViewModel(appointmentReviewRepository)
    val appointmentVM= AppointmentViewModel(appointmentRepository)
    val profileUserVM = ProfileUserVM(profileUserRepository)

    //Doctor viewmodel
    val profileDoctorVM = ProfileDoctorVM(profiledoctorRepo)
    val scheduleDoctorVM = ScheduleDoctorVM(scheduleDoctorRepo)
    val appointmentDoctorVM = AppointmentDoctorVM(appointmentRepository)
    val forumDoctorVM = ForumDoctorVM(questionRepository)
    val dashboardVM = DashboardVM(dashboardRepository)


    val navController= rememberNavController()
    NavHost(
        navController = navController,
        startDestination = Screen.LOGIN.route,
    ) {
        composable(Screen.LOGIN.route) {LoginScreen(navController,loginVM,sessionManager)}
        composable(Screen.REGISTER.route) {RegisterScreen(navController,registerVM)}
        composable(Screen.HOME.route){Home(navController,sessionManager)}
        composable(Screen.BOOKING.route){BookingScreen(navController,profileDoctorVMGet,doctorStatsViewModel,getScheduleDoctorVM)}
        composable(Screen.FORUM.route){ForumScreen(navController, forumCVM,sessionManager)}
        composable(Screen.QUESTION.route){QuestionScreen(navController,forumCVM,commentViewModel,sessionManager)}
        composable(Screen.ASKQUESTION.route){AskQuestionScreen(navController,forumCVM,sessionManager)}
        composable("${Screen.PROFILEDOCTORC.route}/{idDoctor}"){
            ProfileDoctorScreen(
            navController,
            profileDoctorVMGet,
            getScheduleDoctorVM,
            appointmentReviewViewModel,
            doctorStatsViewModel,
            idDoctor = it.arguments?.getString("idDoctor")!!)}
        composable(Screen.ATS.route){AppointmentTimeScreen(navController,getScheduleDoctorVM,profileDoctorVMGet)}
        composable(Screen.ATSV.route)
        {
            AppointmentValidator(navController,getScheduleDoctorVM,profileDoctorVMGet,appointmentVM,doctorStatsViewModel,chatViewModel,sessionManager)
        }
        composable(Screen.BOOKINGHISTORY.route){BookingHistory(navController,appointmentVM,getScheduleDoctorVM,appointmentReviewViewModel,doctorStatsViewModel,chatViewModel)}
        composable(Screen.PROFILE.route){ProfileUserScreen(navController,profileUserVM)}
        composable(Screen.UPDATEPROFILE.route){UpdateProfileScreen(navController,profileUserVM)}

        // Doctor
        composable(Screen.DIAGNOISIS.route){SkinDiagnosisScreen(navController)}
        composable(Screen.ADDSHIFTSCREEN.route){ AddShiftScreen(navController,scheduleDoctorVM,profileDoctorVM) }
        composable(Screen.ASS.route){ AppointmentStatusScreen(navController,appointmentDoctorVM,chatViewModel,scheduleDoctorVM,doctorStatsViewModel) }
        composable(Screen.DASHBOARD.route){ DashboardScreen(navController,sessionManager,dashboardVM) }
        composable(Screen.PROFILEDOCTORSCREEN.route){ ProfileDoctor(navController,profileDoctorVM) }
        composable(Screen.FORUMDOCTOR.route){ ForumDoctorScreen(navController,forumDoctorVM,sessionManager,commentViewModel,profileDoctorVM) }
        composable(Screen.QUESTIONDOCTORSCREEN.route){ QuestionDoctorScreen(navController,sessionManager,forumDoctorVM,commentViewModel) }
    }
}