package tr.fakeshield

import android.content.Intent
import android.view.View
import android.view.ViewGroup
import android.widget.*
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk=[34])
class ScreenTest {
    private fun View.walk(): Sequence<View> = sequence {
        yield(this@walk)
        if(this@walk is ViewGroup) for(i in 0 until childCount) yieldAll(getChildAt(i).walk())
    }
    private fun MainActivity.texts() = window.decorView.walk().filterIsInstance<TextView>()
    private fun MainActivity.tap(s:String) {
        assertTrue(texts().first { it.text.toString()==s }.performClick())
    }
    @Test fun exampleAndResult() {
        Robolectric.buildActivity(MainActivity::class.java).setup().get().apply {
            tap("Kargo")
            tap("Analiz et")
            assertTrue(texts().any { it.text=="Yüksek risk" })
            tap("Yeni tarama")
            assertTrue(texts().filterIsInstance<EditText>().first().text.isEmpty())
        }
    }
    @Test fun trainingFlow() {
        Robolectric.buildActivity(MainActivity::class.java).setup().get().apply {
            tap("Eğitim")
            for ((i,c) in cases.withIndex()) {
                tap(if(c.risky) "Şüpheli" else "Belirgin işaret yok")
                tap(if(i==cases.lastIndex) "Sonucu gör" else "Sonraki vaka")
            }
            assertTrue(texts().any { it.text=="8 / 8 doğru" })
        }
    }
    @Test fun sharedTextAndPrivacy() {
        val intent=Intent(Intent.ACTION_SEND).putExtra(Intent.EXTRA_TEXT,"Hemen para gönder gizli.test")
        Robolectric.buildActivity(MainActivity::class.java,intent).setup().get().apply {
            val h=History(getSharedPreferences("local",0))
            tap("Analiz et")
            assertEquals(0,h.rows().length())
            tap("Geçmiş")
            tap("Özet kaydını aç")
            tap("Tara")
            tap("Metni düzenle")
            tap("Analiz et")
            assertEquals(1,h.rows().length())
            assertFalse(h.rows().toString().contains("gizli.test"))
            h.clear()
            assertEquals(0,h.rows().length())
        }
    }
}
