package tr.fakeshield

import java.net.IDN
import java.net.URI
import java.text.Normalizer
import java.util.Locale

data class Signal(val label: String, val weight: Int, val advice: String)
data class Report(val signals: List<Signal>, val domains: List<String>) {
    val score = signals.sumOf { it.weight }.coerceAtMost(100)
    val level get() = when {
        score >= 60 -> "Yüksek risk"
        score >= 25 -> "Dikkat"
        else -> "Sınırlı bulgu"
    }
}

object Analyzer {
    private val invisible = Regex("[\\u200B-\\u200F\\u202A-\\u202E\\u2066-\\u2069\\uFEFF]")
    private val shorteners = setOf("bit.ly","t.co","tinyurl.com","is.gd","cutt.ly","rb.gy","lnkd.in")
    private val address = Regex("""(?i)https?://[^\s<>]+|(?<![\p{L}\d@.-])(?:[\p{L}\d-]{1,63}\.)+(?:[\p{L}]{2,24}|\d{1,3})(?:[/:?@#][^\s<>]*)?""")

    fun scan(input: String): Report {
        require(input.isNotBlank() && input.length <= 8000)
        val hits = linkedMapOf<String, Signal>()
        fun add(label: String, weight: Int, advice: String) {
            hits[label] = Signal(label, weight, advice)
        }
        if (invisible.containsMatchIn(input))
            add("Görünmeyen karakter", 15, "Metin yönü veya kelime sınırları değiştirilmiş olabilir.")
        val clean = input.replace(invisible, "").lowercase(Locale.ROOT)
        val text = Normalizer.normalize(clean, Normalizer.Form.NFD)
            .replace(Regex("\\p{M}+"), "").replace('ı','i').replace(Regex("\\s+"), " ")
        fun has(vararg words: String) = words.any { Regex("(?<![a-z])" + Regex.escape(it)).containsMatchIn(text) }
        if (has("hemen","son sans","son uyari","dakika icinde","derhal","urgent","immediately") || Regex("""\bacil(?:en)?\b""").containsMatchIn(text))
            add("Zaman baskısı", 15, "Acele etmeden göndereni başka bir kanaldan doğrula.")
        if (has("askiya al","bloke","kapatilacak","icra takibi","hesabiniz kilit","suspended"))
            add("Tehdit veya hesap kısıtlaması", 25, "Kurumun uygulamasından hesap durumunu kontrol et.")
        if (has("odul","kazandiniz","hediye ceki","bedava","cekilis","garantili kazanc","you won"))
            add("Ödül veya kazanç vaadi", 20, "Ödül almak için ödeme yapma.")
        if (has("iban","para gonder","havale","odeme yap","ucret ode","kart bilg","kargo ucreti","kapora","kripto para"))
            add("Finansal işlem", 25, "Alıcıyı bilinen numarasından ara. Ödeme talebini doğrula.")
        val secret = has("sifre","parola","dogrulama kod","sms kod","tek kullanimlik","cvv","password","otp kod")
        if (secret) {
            val request = Regex("""\b(?:gonder|ilet|paylas|soyle|gir|yaz|send|share)(?:in|iniz|yin|yiniz|un|unuz)?\b""").containsMatchIn(text)
            if (request) add("Gizli bilgi talebi", 65, "Parola, kart güvenlik kodu veya tek kullanımlık kod paylaşma.")
            else add("Hassas bilgi ifadesi", 10, "Bilgilendirme mesajları da bu ifadeleri içerebilir.")
        }
        if (has("anydesk","teamviewer","uzaktan erisim") || ".apk" in text)
            add("Yazılım veya uzaktan erişim", 60, "Tanımadığın kişiye ekran erişimi verme, dosya yükleme.")
        val domains = linkedSetOf<String>()
        for (match in address.findAll(clean)) {
            val raw = match.value.trimEnd('.',',',';',')',']','!','"','\'')
            val uri = runCatching { URI(if ("://" in raw) raw else "https://$raw") }.getOrNull()
            val authority = uri?.rawAuthority.orEmpty()
            if ('@' in authority) add("Yanıltıcı adres", 60, "Hedefi @ işaretinden sonraki alan adı belirler.")
            val host = authority.substringAfterLast('@').substringBefore(':').trimEnd('.')
            val ascii = runCatching { IDN.toASCII(host, IDN.USE_STD3_ASCII_RULES) }.getOrNull()
            if (ascii.isNullOrEmpty() || '.' !in ascii) {
                add("Adres çözümlenemedi", 25, "Eksik veya desteklenmeyen adresi bağımsız olarak kontrol et.")
                continue
            }
            domains += ascii
            if (raw.startsWith("http://")) add("Şifresiz HTTP", 25, "Bu bağlantıda kişisel bilgi girme.")
            if (ascii.split('.').any { it.startsWith("xn--") })
                add("Uluslararası alan adı", 25, "Benzer görünen harfleri kontrol et. Bu kullanım meşru da olabilir.")
            if (ascii.all { it.isDigit() || it == '.' })
                add("Sayısal adres", 35, "Hedefin hangi kuruma ait olduğu belirsiz.")
            if (ascii.removePrefix("www.") in shorteners)
                add("Kısaltılmış bağlantı", 30, "Son hedef gizli. Kurumun adresini kendin yaz.")
            if (ascii.count { it == '.' } >= 4)
                add("Çok katmanlı adres", 15, "Başta görünen marka adı alan adının sahibi olmayabilir.")
        }
        if (domains.isNotEmpty() && hits.isNotEmpty())
            add("Bağlantıyla birlikte uyarı işareti", 10, "Mesajdaki adres yerine kayıtlı resmi uygulamayı kullan.")
        return Report(hits.values.sortedByDescending { it.weight }, domains.toList())
    }
}
