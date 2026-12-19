package tr.fakeshield

import android.app.AlertDialog
import android.content.Intent
import android.os.Bundle
import android.view.*
import android.view.inputmethod.InputMethodManager
import android.widget.*
import java.text.DateFormat
import java.util.Date

class MainActivity : Dashboard() {
    private val history by lazy { History(getSharedPreferences("local", MODE_PRIVATE)) }
    private var page = 0
    private var draft = ""
    private var editor: EditText? = null
    private var report: Report? = null
    private var index = 0
    private var correct = 0
    private var answer = -1

    override fun onCreate(state: Bundle?) {
        super.onCreate(state)
        window.addFlags(WindowManager.LayoutParams.FLAG_SECURE)
        if (state != null) {
            page = state.getInt("page")
            index = state.getInt("index")
            correct = state.getInt("correct")
            answer = state.getInt("answer")
            draft = lastNonConfigurationInstance as? String ?: ""
            if (state.getBoolean("result") && draft.isNotBlank()) report = Analyzer.scan(draft)
        } else if (intent.action == Intent.ACTION_SEND) {
            draft = intent.getCharSequenceExtra(Intent.EXTRA_TEXT)?.toString().orEmpty()
            if (draft.length > 8000) {
                draft = ""
                Toast.makeText(this,"Paylaşılan metin 8000 karakteri aşıyor.",Toast.LENGTH_LONG).show()
            }
        }
        intent = Intent()
        render()
    }

    override fun onRetainNonConfigurationInstance() = editor?.text?.toString() ?: draft
    override fun onSaveInstanceState(out:Bundle) {
        super.onSaveInstanceState(out)
        out.putInt("page",page)
        out.putInt("index",index)
        out.putInt("correct",correct)
        out.putInt("answer",answer)
        out.putBoolean("result",report != null)
    }

    @Deprecated("Legacy Android navigation")
    override fun onBackPressed() {
        if (page != 0) navigate(0)
        else if (report != null) { report=null; render() }
        else finish()
    }

    private fun navigate(next:Int) {
        draft = editor?.text?.toString() ?: draft
        page = next
        render()
    }

    private fun render() {
        currentFocus?.let { getSystemService(InputMethodManager::class.java).hideSoftInputFromWindow(it.windowToken,0) }
        editor = null
        val root = column().apply {
            setBackgroundColor(night)
            setOnApplyWindowInsetsListener { v, ins ->
                v.setPadding(ins.systemWindowInsetLeft,ins.systemWindowInsetTop,
                    ins.systemWindowInsetRight,ins.systemWindowInsetBottom)
                ins
            }
        }
        val body = column().apply {
            setPadding(dp(19),dp(18),dp(19),dp(25))
            label("FakeShield    /    ÇEVRİMDIŞI",14,sea,true).apply {
                setCompoundDrawablesWithIntrinsicBounds(R.drawable.shield,0,0,0)
                compoundDrawablePadding=dp(9)
            }
            when(page) {
                0 -> report?.let { result(it) } ?: entry()
                1 -> logPage()
                2 -> training()
                else -> guide()
            }
        }
        val scroll = ScrollView(this)
        scroll.addView(body)
        root.addView(scroll,LinearLayout.LayoutParams(-1,0,1f))
        root.row {
            setPadding(dp(8),0,dp(8),dp(10))
            listOf("Tara","Geçmiş","Eğitim","Yardım").forEachIndexed { i, title ->
                button(title,page==i) { navigate(i) }
            }
        }
        setContentView(root)
        root.requestApplyInsets()
    }

    private var reading = false

    @Deprecated("Framework document picker")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode != 41 || resultCode != RESULT_OK || reading) return
        val uri = data?.data ?: return
        reading = true
        Toast.makeText(this, "QR kodu okunuyor…", Toast.LENGTH_SHORT).show()
        kotlin.concurrent.thread {
            val content = try {
                QrReader.read(contentResolver, uri)
            } catch (_: Exception) {
                null
            }
            runOnUiThread {
                reading = false
                if (isDestroyed || isFinishing) return@runOnUiThread
                if (content == null) {
                    Toast.makeText(this, "QR okunamadı. Tek kod içeren net bir görsel seç.", Toast.LENGTH_LONG).show()
                } else {
                    AlertDialog.Builder(this)
                        .setTitle("QR içeriği bulundu")
                        .setMessage("Bağlantı açılmadı. Mevcut metin yerine QR içeriği tarama alanına aktarılsın mı?")
                        .setNegativeButton("Vazgeç", null)
                        .setPositiveButton("Aktar") { _, _ ->
                            draft = content
                            page = 0
                            report = null
                            render()
                        }.show()
                }
            }
        }
    }

    private fun LinearLayout.entry() {
        label("Bu mesaj şüpheli mi?",26,white,true)
        label("Mesajı veya bağlantıyı yapıştır. Adresi açmadan risk işaretlerini incele.")
        card {
            label("MESAJ VEYA BAĞLANTI",12,sea,true)
            val input = EditText(this@MainActivity).apply {
                setText(draft)
                setTextColor(white)
                setHintTextColor(muted)
                hint="Buraya yaz veya yapıştır…"
                gravity=Gravity.TOP
                minLines=4
                maxLines=7
                isSaveEnabled=false
                importantForAutofill=View.IMPORTANT_FOR_AUTOFILL_NO
                inputType=android.text.InputType.TYPE_CLASS_TEXT or
                    android.text.InputType.TYPE_TEXT_FLAG_MULTI_LINE or android.text.InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS
                imeOptions=android.view.inputmethod.EditorInfo.IME_FLAG_NO_PERSONALIZED_LEARNING
            }
            editor=input
            addView(input,-1,-2)
            button("Görselden QR kodu oku") {
                if (!reading) {
                    val pick = Intent(Intent.ACTION_OPEN_DOCUMENT).apply {
                        type = "image/*"
                        addCategory(Intent.CATEGORY_OPENABLE)
                    }
                    try {
                        startActivityForResult(pick, 41)
                    } catch (_: android.content.ActivityNotFoundException) {
                        Toast.makeText(this@MainActivity, "Dosya seçici bulunamadı.", Toast.LENGTH_LONG).show()
                    }
                }
            }
            row {
                button("Temizle") { input.setText("") }
                button("Analiz et",true) {
                    val value=input.text.toString()
                    if(value.isBlank() || value.length>8000) input.error="1–8000 karakter gir."
                    else {
                        draft=value
                        report=Analyzer.scan(value).also { history.save(it) }
                        render()
                    }
                }
            }
        }
        card {
            label("Örnekle dene",18,white,true)
            row {
                listOf(0,2,5).forEach { n ->
                    button(cases[n].title) { editor?.setText(cases[n].message) }
                }
            }
        }
        label("Başka uygulamalarda Paylaş → FakeShield seçeneğini de kullanabilirsin.",14)
        label("SMS kutuna erişilmez. Gerçek şifreni veya doğrulama kodunu girme.",14,sea)
    }

    private fun LinearLayout.result(r:Report) {
        val tone=when { r.score>=60 -> red; r.score>=25 -> amber; else -> sea }
        card {
            label(r.level,22,tone,true)
            label("${r.score} / 100",34,white,true)
            meter(r.score,tone)
            label("Puan bir olasılık değildir. Düşük puan güvenlik garantisi vermez.")
            button("Ne yapmalıyım?",true) { navigate(3) }
        }
        row {
            button("Metni düzenle") { report=null; render() }
            button("Yeni tarama") { draft=""; report=null; render() }
        }
        if(r.domains.isNotEmpty()) card {
            label("Algılanan alan adları",18,white,true)
            r.domains.take(12).forEach { label(it,16,sea) }
            if(r.domains.size>12) label("İlk 12 adres gösteriliyor.")
            label("Site içeriği ve yönlendirmeler kontrol edilmedi.",13)
        }
        if(r.signals.isEmpty()) card { label("Bilinen kurallarla eşleşme yok. Gönderenin kimliğini bağımsız olarak doğrula.") }
        r.signals.forEach { signal ->
            card {
                label("+${signal.weight}   ${signal.label}",17,white,true)
                label(signal.advice)
            }
        }
        button("Özeti paylaş") {
            val summary="FakeShield • ${r.level} (${r.score}/100)\n"+
                r.signals.joinToString("\n") { it.label }+"\nKural tabanlı ön değerlendirmedir."
            startActivity(Intent.createChooser(Intent(Intent.ACTION_SEND).apply {
                type="text/plain"
                putExtra(Intent.EXTRA_TEXT,summary)
            },"İçeriksiz rapor paylaş"))
        }
    }

    private fun LinearLayout.logPage() {
        label("Tarama geçmişi",26,white,true)
        val rows=history.rows()
        card {
            val high=(0 until rows.length()).count { rows.getJSONObject(it).getInt("score")>=60 }
            label("${rows.length()} tarama  •  $high yüksek risk",18,sea,true)
            label("Son 50 özet bu cihazda saklanır. Mesaj ve adresler kaydedilmez. Kaydı kapatmak eski özetleri silmez.")
            button(if(history.enabled) "Kaydı kapat" else "Özet kaydını aç",!history.enabled) {
                history.enabled=!history.enabled
                render()
            }
            if(rows.length()>0) button("Geçmişi sil") {
                AlertDialog.Builder(this@MainActivity).setTitle("Tüm özetler silinsin mi?")
                    .setNegativeButton("Vazgeç",null)
                    .setPositiveButton("Sil") { _,_ -> history.clear(); render() }.show()
            }
        }
        repeat(rows.length()) { i ->
            val item=rows.getJSONObject(i)
            card {
                label(DateFormat.getDateTimeInstance().format(Date(item.getLong("time"))),13)
                label("${item.getString("level")}  •  ${item.getInt("score")}/100",18,white,true)
                label(item.getString("labels").ifBlank { "Eşleşme yok" })
            }
        }
    }

    private fun LinearLayout.training() {
        label("Sahteyi tanı",26,white,true)
        if(index==cases.size) {
            card {
                label("$correct / ${cases.size} doğru",26,sea,true)
                label("Bir mesajda risk işareti görmesen bile göndereni doğrula.")
                button("Yeniden başla",true) { index=0; correct=0; answer=-1; render() }
            }
            return
        }
        val c=cases[index]
        label("Vaka ${index+1} / ${cases.size}    •    $correct doğru")
        meter((index+1)*100/cases.size,sea)
        card {
            label(c.title,15,sea,true)
            label(c.message,20,white,true)
            if(answer<0) {
                listOf("Şüpheli","Belirgin işaret yok").forEachIndexed { i,s ->
                    button(s) {
                        answer=i
                        if((i==0)==c.risky) correct++
                        render()
                    }
                }
            } else {
                val ok=(answer==0)==c.risky
                label(if(ok) "Doğru" else "Tekrar düşün",18,if(ok) sea else amber,true)
                label(c.why)
                button(if(index==cases.lastIndex) "Sonucu gör" else "Sonraki vaka",true) {
                    index++; answer=-1; render()
                }
            }
        }
    }

    private fun LinearLayout.guide() {
        label("Ne yapmalıyım?",26,white,true)
        actions.forEach { (title,detail) -> card {
            label(title,18,white,true)
            label(detail)
        } }
        card {
            label("Puan nasıl hesaplanır?",18,sea,true)
            label("Her kural bir kez sayılır. Toplam 100 ile sınırlıdır. 0–24 sınırlı bulgu, 25–59 dikkat, 60 ve üzeri yüksek risk anlamına gelir.")
            label("FakeShield gönderenin kimliğini doğrulamaz. Yeni veya farklı yazılmış dolandırıcılık mesajlarını kaçırabilir ve meşru metinleri işaretleyebilir.")
        }
    }
}
