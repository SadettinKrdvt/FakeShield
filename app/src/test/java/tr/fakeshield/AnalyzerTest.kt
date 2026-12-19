package tr.fakeshield

import org.junit.Test
import org.junit.Assert.*

class AnalyzerTest {
    private fun scan(s:String) = Analyzer.scan(s)
    @Test fun ordinary() = assertEquals(0, scan("Yarın kütüphanede buluşalım.").score)
    @Test fun apkDownload() = assertTrue(scan("https://ornek.test/uygulama.apk").score >= 60)
    @Test fun embeddedWords() = assertEquals(0, scan("Bankacılık modülü açılış toplantısı.").score)
    @Test fun capitalLetters() = assertTrue(scan("ŞİFRENİZİ GİRİN").score >= 60)
    @Test fun warning() = assertTrue(scan("Doğrulama kodunu kimseyle paylaşma.").score < 25)
    @Test fun request() = assertTrue(scan("SMS kodunu bana gönder").score >= 60)
    @Test fun repeated() = assertEquals(15, scan("ACİL acil hemen").score)
    @Test fun capped() = assertEquals(100, scan("Hemen SMS kodunu gönder, ödül kazandınız").score)
    @Test fun domain() = assertEquals(listOf("ornek.test"), scan("https://ornek.test/?q=1").domains)
    @Test fun target() = assertEquals(listOf("hedef.test"), scan("https://banka.test@hedef.test/").domains)
    @Test fun short() = assertTrue(scan("bit.ly/deneme").score >= 25)
    @Test fun lookalike() = assertTrue(scan("https://örnек.test").domains.first().startsWith("xn--"))
    @Test fun ip() = assertTrue(scan("http://192.0.2.1").score >= 60)
    @Test fun malformed() = assertTrue(scan("https://%zz").score >= 25)
    @Test fun invisible() = assertTrue(scan("Şifreni gö\u200Bnder").score >= 60)
    @Test fun multiple() = assertEquals(2, scan("a.test b.test a.test").domains.size)
    @Test(expected=IllegalArgumentException::class) fun blank() { scan(" ") }
    @Test(expected=IllegalArgumentException::class) fun longInput() { scan("x".repeat(8001)) }
}
