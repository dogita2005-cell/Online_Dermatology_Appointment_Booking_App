package com.example.dacn1

import android.content.Context
import android.graphics.Bitmap
import org.tensorflow.lite.Interpreter
import java.io.FileInputStream
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.nio.channels.FileChannel

class AcneClassifier(context: Context) {

    private var interpreter: Interpreter? = null

    // Đổi tên file cho chuẩn với file EfficientNetV2-S fen tải về
    private val MODEL_FILE = "EfficientNetV2_S_Fixed.tflite"

    // Tăng lên kích thước 300 để khớp hoàn toàn cấu hình train Python
    private val IMG_SIZE = 300

    // Mảng 6 lớp mụn thực tế sắp xếp chuẩn theo Alphabet folder train
    val classNames = arrayOf(
        "Mụn đầu đen (Blackheads)",
        "Mụn nang (Cysts)",
        "Mụn bọc (Nodules)",
        "Mụn sẩn (Papules)",
        "Mụn mủ (Pustules)",
        "Mụn đầu trắng (Whiteheads)"
    )

    init {
        val assetManager = context.assets
        val fileDescriptor = assetManager.openFd(MODEL_FILE)
        val inputStream = FileInputStream(fileDescriptor.fileDescriptor)
        val fileChannel = inputStream.channel
        val startOffset = fileDescriptor.startOffset
        val declaredLength = fileDescriptor.declaredLength
        val tfliteModel = fileChannel.map(FileChannel.MapMode.READ_ONLY, startOffset, declaredLength)

        val options = Interpreter.Options()
        options.numThreads = 4

        // CHÍNH LÀ DÒNG NÀY: Ép TFLite bật XNNPACK để xử lý các toán tử mạng nơ-ron phức tạp bản 12
        options.setUseXNNPACK(true)

        interpreter = Interpreter(tfliteModel, options)
    }

    private fun preprocessImage(rawBitmap: Bitmap): ByteBuffer {
        val size = Math.min(rawBitmap.width, rawBitmap.height)
        val x = (rawBitmap.width - size) / 2
        val y = (rawBitmap.height - size) / 2
        val croppedBitmap = Bitmap.createBitmap(rawBitmap, x, y, size, size)

        // Đưa về đúng kích thước ma trận 300x300 mà bộ toán tử EfficientNetV2-S yêu cầu
        val scaledBitmap = Bitmap.createScaledBitmap(croppedBitmap, IMG_SIZE, IMG_SIZE, true)

        val imgData = ByteBuffer.allocateDirect(1 * IMG_SIZE * IMG_SIZE * 3 * 4)
        imgData.order(ByteOrder.nativeOrder())
        val intValues = IntArray(IMG_SIZE * IMG_SIZE)
        scaledBitmap.getPixels(intValues, 0, scaledBitmap.width, 0, 0, scaledBitmap.width, scaledBitmap.height)

        var pixel = 0
        for (i in 0 until IMG_SIZE) {
            for (j in 0 until IMG_SIZE) {
                val valIn = intValues[pixel++]

                // Đồng bộ chuẩn hóa chia 255.0f khớp hoàn toàn với hàm load dataset bên Python
                val r = ((valIn shr 16) and 0xFF) / 255.0f
                val g = ((valIn shr 8) and 0xFF) / 255.0f
                val b = (valIn and 0xFF) / 255.0f

                imgData.putFloat(r)
                imgData.putFloat(g)
                imgData.putFloat(b)
            }
        }
        return imgData
    }

    fun classify(bitmap: Bitmap): List<Pair<String, Float>> {
        val inputBuffer = preprocessImage(bitmap)

        // Khởi tạo mảng ra khớp 6 lớp mụn dữ liệu mới
        val outputBuffer = Array(1) { FloatArray(classNames.size) }

        interpreter?.run(inputBuffer, outputBuffer)

        val results = outputBuffer[0]

        val allResults = mutableListOf<Pair<String, Float>>()
        for (i in results.indices) {
            allResults.add(Pair(classNames[i], results[i] * 100))
        }

        // Sắp xếp giảm dần độ tin cậy để bốc ra Top 3 đưa lên màn hình
        return allResults.sortedByDescending { it.second }.take(3)
    }

    fun close() {
        interpreter?.close()
    }
}