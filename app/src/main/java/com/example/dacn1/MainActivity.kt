package com.example.dacn1

import android.annotation.SuppressLint
import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Scaffold
import androidx.compose.ui.Modifier
import com.cloudinary.android.MediaManager
import com.example.dacn1.ui.theme.DACN1Theme
import vn.zalopay.sdk.ZaloPaySDK

class MainActivity : ComponentActivity() {

    private val requestPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        val cameraGranted = permissions[android.Manifest.permission.CAMERA] ?: false
        val audioGranted = permissions[android.Manifest.permission.RECORD_AUDIO] ?: false

        if (!cameraGranted || !audioGranted) {
            Toast.makeText(this, "Bạn cần cấp quyền Camera và Micro để gọi video!", Toast.LENGTH_LONG).show()
        }
    }

    @SuppressLint("UnusedMaterial3ScaffoldPaddingParameter")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        try {
            val config = mapOf(
                "cloud_name" to "dqe6c6atz",
                "api_key" to "555727595347122",
                "api_secret" to "Iv5i-vFWA_Npzsmw3iPsds0c94U"
            )
            MediaManager.init(this, config)
        } catch (e: Exception) {
            // Tránh lỗi init nhiều lần nếu activity bị restart
        }

        requestPermissionLauncher.launch(
            arrayOf(
                android.Manifest.permission.CAMERA,
                android.Manifest.permission.RECORD_AUDIO
            )
        )

        enableEdgeToEdge()
        setContent {
            DACN1Theme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    ScreenNavigation()
                }
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        Log.d("ZaloPay", " onNewIntent được gọi với intent: ${intent.data}")

        // 1. Giao Intent cho ZaloPay xử lý trước
        if (intent.data != null) {
            ZaloPaySDK.getInstance().onResult(intent)
        }
        // Xóa data của intent đi để Jetpack Compose không đọc được đường dẫn demozpdk://app
        intent.data = null
        setIntent(intent)
    }
}