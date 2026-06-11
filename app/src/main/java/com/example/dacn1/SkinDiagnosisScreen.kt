package com.example.dacn1

import android.Manifest
import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.util.Log
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import androidx.navigation.NavController
import coil.compose.AsyncImage
import kotlinx.coroutines.launch
import java.io.File


// Hàm gợi ý cách chữa trị - THÊM VÀO ĐỂ TĂNG ĐIỂM ĐỒ ÁN
fun getAcneAdvice(acneType: String): String {
    return when {
        acneType.contains("nang") || acneType.contains("bọc") -> "Mức độ nặng: Không nặn. Nên gặp bác sĩ da liễu để kê đơn thuốc đặc trị."
        acneType.contains("mủ") -> "Mức độ trung bình: Vệ sinh da nhẹ nhàng, dùng miếng dán mụn. Tránh chạm tay."
        else -> "Mức độ nhẹ: Duy trì làm sạch da 2 lần/ngày, dùng BHA/AHA để sạch lỗ chân lông."
    }
}

fun uriToBitmap(context: Context, uri: Uri): Bitmap? {
    return try {
        context.contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it) }
    } catch (e: Exception) { null }
}

@Composable
fun SkinDiagnosisScreen(navController: NavController) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val classifier = remember { AcneClassifier(context) }

    var imageUri by remember { mutableStateOf<Uri?>(null) }
    var scanResults by remember { mutableStateOf<List<Pair<String, Float>>?>(null) }
    var isLoading by remember { mutableStateOf(false) }
    var isCameraOpen by remember { mutableStateOf(false) }

    // Launcher chọn ảnh từ thư viện
    val galleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        if (uri != null) {
            imageUri = uri
            scanResults = null
        }
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted: Boolean ->
        if (isGranted) isCameraOpen = true
        else Toast.makeText(context, "Bạn chưa cấp quyền camera", Toast.LENGTH_SHORT).show()
    }

    if (isCameraOpen) {
        CameraFocusScreen(context, { newFile ->
            imageUri = FileProvider.getUriForFile(context, "${context.packageName}.provider", newFile)
            isCameraOpen = false
        }, { isCameraOpen = false })
    } else {
        Scaffold(
            topBar = { TopBarQuestion("Chẩn đoán tình trạng da") { navController.navigate(Screen.HOME.route) } }
        ) { innerPadding ->
            Column(modifier = Modifier.fillMaxSize().background(Color.White).padding(innerPadding).verticalScroll(rememberScrollState())) {
                Column(modifier = Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Box(modifier = Modifier.fillMaxWidth().background(color = Color(0xFFCCE5FF))) {
                        Row(modifier = Modifier.padding(20.dp)) {
                            Icon(Icons.Default.VolumeUp, contentDescription = null)
                            Spacer(Modifier.width(5.dp))
                            Column {
                                Text("Quan trọng!!!", fontWeight = FontWeight.Bold)
                                Text("Mọi chẩn đoán chỉ để tham khảo, không thay thế bác sĩ", fontSize = 14.sp)
                            }
                        }
                    }

                    Text("Hình ảnh của bạn", fontSize = 18.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 10.dp))

                    if (imageUri != null) AsyncImage(model = imageUri, contentDescription = null, modifier = Modifier.height(250.dp).padding(10.dp))
                    else Text("Chưa có ảnh", color = Color.Gray, modifier = Modifier.padding(vertical = 50.dp))

                    Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                        Button(onClick = { galleryLauncher.launch("image/*") }) { Text("Chọn ảnh", style = NormalText) }
                        Button(onClick = { permissionLauncher.launch(Manifest.permission.CAMERA) }) { Text("Chụp ảnh", style = NormalText) }
                    }

                    Button(
                        onClick = {
                            imageUri?.let { uri ->
                                scope.launch {
                                    isLoading = true
                                    val bitmap = uriToBitmap(context, uri)
                                    if (bitmap != null) scanResults = classifier.classify(bitmap)
                                    isLoading = false
                                }
                            } ?: Toast.makeText(context, "Chưa chọn ảnh", Toast.LENGTH_SHORT).show()
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0056B3)),
                        modifier = Modifier.padding(top = 10.dp)
                    ) { Text("Chẩn đoán AI", style = NormalText, color = Color.White) }
                }

                if (scanResults != null && !isLoading) {
                    Card(modifier = Modifier.fillMaxWidth().padding(18.dp)) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text("Kết quả (Top 3):", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                            scanResults?.forEach { res ->
                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text(res.first)
                                    Text("${String.format("%.1f", res.second)}%")
                                }
                            }
                            Spacer(Modifier.height(10.dp))
                            Text("Lời khuyên chữa trị:", fontWeight = FontWeight.Bold)
                            Text(getAcneAdvice(scanResults?.first()?.first ?: ""))
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun CameraFocusScreen(
    context: Context,
    onImageCaptured: (File) -> Unit,
    onCancel: () -> Unit
) {
    val lifecycleOwner = LocalLifecycleOwner.current
    val imageCapture = remember { ImageCapture.Builder().build() }

    Box(modifier = Modifier.fillMaxSize().background(Color.Black)) {

        AndroidView(
            factory = { ctx ->
                val previewView = PreviewView(ctx)
                val cameraProviderFuture = ProcessCameraProvider.getInstance(ctx)

                cameraProviderFuture.addListener({
                    val cameraProvider = cameraProviderFuture.get()
                    val preview = Preview.Builder().build().also {
                        it.setSurfaceProvider(previewView.surfaceProvider)
                    }

                    try {
                        cameraProvider.unbindAll()
                        cameraProvider.bindToLifecycle(
                            lifecycleOwner, CameraSelector.DEFAULT_BACK_CAMERA, preview, imageCapture
                        )
                    } catch (exc: Exception) {
                        Log.e("Camera", "Lỗi mở camera", exc)
                    }
                }, ContextCompat.getMainExecutor(ctx))
                previewView
            },
            modifier = Modifier.fillMaxSize()
        )

        Canvas(modifier = Modifier.fillMaxSize()) {
            val canvasWidth = size.width
            val canvasHeight = size.height

            // Thu nhỏ khung vuông xuống 200.dp để ép người dùng chụp cận cảnh, giúp AI đoán chuẩn vùng mụn
            val squareSize = 200.dp.toPx()

            val left = (canvasWidth - squareSize) / 2
            val top = (canvasHeight - squareSize) / 2

            with(drawContext.canvas.nativeCanvas) {
                val checkPoint = saveLayer(null, null)
                drawRect(Color.Black.copy(alpha = 0.6f))
                drawRoundRect(
                    color = Color.Transparent,
                    topLeft = Offset(left, top),
                    size = Size(squareSize, squareSize),
                    cornerRadius = CornerRadius(16.dp.toPx()),
                    blendMode = BlendMode.Clear
                )
                restoreToCount(checkPoint)
            }

            drawRoundRect(
                color = Color.White,
                topLeft = Offset(left, top), size = Size(squareSize, squareSize),
                cornerRadius = CornerRadius(16.dp.toPx()),
                style = androidx.compose.ui.graphics.drawscope.Stroke(width = 3.dp.toPx())
            )
        }

        Text(
            text = "Đưa nốt mụn hoặc vùng mụn cần khám vào giữa khung ngắm",
            color = Color.White,
            fontWeight = FontWeight.Bold,
            fontSize = 14.sp,
            modifier = Modifier.align(Alignment.Center).offset(y = (-140).dp).padding(horizontal = 20.dp)
        )

        IconButton(
            onClick = onCancel,
            modifier = Modifier.align(Alignment.TopStart).padding(30.dp)
        ) {
            Icon(Icons.Default.Close, contentDescription = "Đóng", tint = Color.White, modifier = Modifier.size(36.dp))
        }

        Button(
            onClick = {
                val newFile = File(context.cacheDir, "camera_scan_${System.currentTimeMillis()}.jpg")
                val outputOptions = ImageCapture.OutputFileOptions.Builder(newFile).build()

                imageCapture.takePicture(
                    outputOptions,
                    ContextCompat.getMainExecutor(context),
                    object : ImageCapture.OnImageSavedCallback {
                        override fun onImageSaved(output: ImageCapture.OutputFileResults) {
                            onImageCaptured(newFile)
                        }
                        override fun onError(exc: ImageCaptureException) {
                            Toast.makeText(context, "Lỗi chụp: ${exc.message}", Toast.LENGTH_SHORT).show()
                        }
                    }
                )
            },
            modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 50.dp).size(80.dp),
            shape = CircleShape,
            colors = ButtonDefaults.buttonColors(containerColor = Color.White)
        ) {
            Box(modifier = Modifier.fillMaxSize().border(3.dp, Color.Black, CircleShape))
        }
    }
}