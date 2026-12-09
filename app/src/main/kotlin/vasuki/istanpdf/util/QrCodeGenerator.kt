package vasuki.istanpdf.util

import android.graphics.Bitmap
import android.graphics.Color
import com.google.zxing.BarcodeFormat
import com.google.zxing.EncodeHintType
import com.google.zxing.qrcode.QRCodeWriter
import com.google.zxing.qrcode.decoder.ErrorCorrectionLevel
import java.net.URLEncoder
import java.nio.charset.StandardCharsets

object QrCodeGenerator {
    fun buildUpiUri(upiId: String, payeeName: String): String {
        val encodedPayee = URLEncoder.encode(payeeName, StandardCharsets.UTF_8.name()).replace("+", "%20")
        return "upi://pay?pa=$upiId&pn=$encodedPayee&cu=INR"
    }

    fun createQrBitmap(
        content: String,
        targetSizePx: Int,
        darkColor: Int = Color.parseColor("#09090B"),
        lightColor: Int = Color.WHITE
    ): Bitmap {
        val hints = mapOf(
            EncodeHintType.ERROR_CORRECTION to ErrorCorrectionLevel.M,
            EncodeHintType.MARGIN to 1,
            EncodeHintType.CHARACTER_SET to StandardCharsets.UTF_8.name()
        )
        val matrix = QRCodeWriter().encode(content, BarcodeFormat.QR_CODE, 0, 0, hints)
        val moduleCount = matrix.width
        val scale = maxOf(1, targetSizePx / moduleCount)
        val outputSize = moduleCount * scale
        val pixels = IntArray(outputSize * outputSize)
        for (my in 0 until moduleCount) {
            val rowBase = my * scale
            for (mx in 0 until moduleCount) {
                val pixelColor = if (matrix.get(mx, my)) darkColor else lightColor
                val colBase = mx * scale
                for (dy in 0 until scale) {
                    val rowOffset = (rowBase + dy) * outputSize + colBase
                    for (dx in 0 until scale) {
                        pixels[rowOffset + dx] = pixelColor
                    }
                }
            }
        }
        return Bitmap.createBitmap(pixels, outputSize, outputSize, Bitmap.Config.ARGB_8888)
    }
}
