package tr.fakeshield

import com.google.zxing.BarcodeFormat
import com.google.zxing.NotFoundException
import com.google.zxing.qrcode.QRCodeWriter
import org.junit.Assert.*
import org.junit.Test

class QrReaderTest {
    @Test fun readsWithoutOpening() {
        val text = "http://192.0.2.1/test"
        val grid = QRCodeWriter().encode(text, BarcodeFormat.QR_CODE, 256, 256)
        val pixels = IntArray(256*256) { if (grid[it % 256, it / 256]) 0 else 0xffffff }
        val decoded = QrReader.decode(256, 256, pixels)
        assertEquals(text, decoded)
        assertTrue(Analyzer.scan(decoded).score >= 60)
    }

    @Test(expected = NotFoundException::class)
    fun noCode() { QrReader.decode(128, 128, IntArray(128*128)) }
}
