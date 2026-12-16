package com.shengeng.wanxiangqi.capture

import android.graphics.Bitmap
import android.graphics.Rect
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.chinese.ChineseTextRecognizerOptions
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

/**
 * 界面读取：对截屏的指定区域做中文 OCR。
 * 区域坐标用比例表示（见 assets/layout_2400x1080.json），需按设备校准。
 */
class ScreenReader {

    private val recognizer = TextRecognition.getClient(
        ChineseTextRecognizerOptions.Builder().build()
    )

    data class RatioRect(val x: Float, val y: Float, val w: Float, val h: Float)

    private fun crop(bitmap: Bitmap, r: RatioRect): Bitmap {
        val left = (bitmap.width * r.x).toInt().coerceIn(0, bitmap.width - 1)
        val top = (bitmap.height * r.y).toInt().coerceIn(0, bitmap.height - 1)
        val width = (bitmap.width * r.w).toInt().coerceIn(1, bitmap.width - left)
        val height = (bitmap.height * r.h).toInt().coerceIn(1, bitmap.height - top)
        return Bitmap.createBitmap(bitmap, left, top, width, height)
    }

    suspend fun readText(bitmap: Bitmap, region: RatioRect): String {
        val image = InputImage.fromBitmap(crop(bitmap, region), 0)
        return suspendCancellableCoroutine { cont ->
            recognizer.process(image)
                .addOnSuccessListener { cont.resume(it.text.trim()) }
                .addOnFailureListener { cont.resumeWithException(it) }
        }
    }

    /** 从 OCR 文本里提取第一个整数（金币/等级/血量），识别不到返回 null。 */
    suspend fun readInt(bitmap: Bitmap, region: RatioRect): Int? =
        Regex("\\d+").find(readText(bitmap, region))?.value?.toIntOrNull()

    fun close() = recognizer.close()
}
