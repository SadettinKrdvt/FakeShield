package tr.fakeshield

import android.content.ContentResolver
import android.graphics.BitmapFactory
import android.net.Uri
import com.google.zxing.BinaryBitmap
import com.google.zxing.DecodeHintType
import com.google.zxing.RGBLuminanceSource
import com.google.zxing.common.HybridBinarizer
import com.google.zxing.qrcode.QRCodeReader

object QrReader {
    fun read(resolver: ContentResolver, uri: Uri): String {
        require(uri.scheme == "content")
        val options = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        resolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, options) }
        require(options.outWidth in 1..32768 && options.outHeight in 1..32768)
        while (maxOf(options.outWidth, options.outHeight) / options.inSampleSize.coerceAtLeast(1) > 1600) {
            options.inSampleSize = options.inSampleSize.coerceAtLeast(1) * 2
        }
        options.inJustDecodeBounds = false
        val image = requireNotNull(resolver.openInputStream(uri)?.use {
            BitmapFactory.decodeStream(it, null, options)
        })
        val w = image.width
        val h = image.height
        require(w.toLong() * h <= 3_000_000)
        val pixels = IntArray(w * h)
        try {
            image.getPixels(pixels, 0, w, 0, 0, w, h)
        } finally {
            image.recycle()
        }
        return decode(w, h, pixels)
    }

    fun decode(w: Int, h: Int, pixels: IntArray): String {
        val source = RGBLuminanceSource(w, h, pixels)
        val bitmap = BinaryBitmap(HybridBinarizer(source))
        val text = QRCodeReader().decode(bitmap, mapOf(DecodeHintType.TRY_HARDER to true)).text
        require(text.isNotBlank() && text.length <= 8000)
        return text
    }
}
