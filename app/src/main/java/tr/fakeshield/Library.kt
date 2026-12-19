package tr.fakeshield

data class Case(val title: String, val message: String, val risky: Boolean, val why: String)
val cases = listOf(
    Case("Kargo", "Son uyarı! Kargonuz için hemen ödeme yapın http://192.0.2.1/teslim", true,
        "Ödeme baskısı ve sayısal adres bir arada. Siparişi mağazanın uygulamasından kontrol et."),
    Case("Hesap", "Doğrulama kodunuzu kimseyle paylaşmayın.", false,
        "Kod talep edilmiyor. Girişi sen başlatmadıysan hesap etkinliğini incele."),
    Case("Çekiliş", "Ödül kazandınız! Hemen kart bilgilerinizi girin https://hediye.test", true,
        "Ödül için kart bilgisi istenmesi güçlü bir uyarıdır."),
    Case("Destek", "Teknik destek için AnyDesk kurun ve erişim izni verin.", true,
        "Beklenmedik bir uzaktan kontrol talebini reddet."),
    Case("Ders", "Proje sunumu yarın saat 14.00’te B salonunda.", false,
        "Doğrudan para veya bilgi talebi yok. Duyuruyu ders sayfasından doğrulayabilirsin."),
    Case("Banka", "Hesabınız bloke edildi. SMS kodunu hemen gönder.", true,
        "Bankalar senden mesajla tek kullanımlık kod istemez."),
    Case("Arkadaş", "Numaram değişti. Acil para gönder, sonra ararım.", true,
        "Eski numarayı arayarak kimliği doğrula. Tanıdık bir isim tek başına yeterli değil."),
    Case("Kütüphane", "Kitabının iade süresi cuma günü dolacak.", false,
        "Bu yalnızca bir hatırlatma. Şüphedeysen kütüphane hesabını kendin aç.")
)

val actions = listOf(
    "Mesajı yeni aldım" to "Yanıt verme. Bağlantıyı açmadan göndereni resmi uygulamadan veya önceden bildiğin numaradan doğrula. Mesajı platformda bildir.",
    "Bağlantıyı açtım" to "Sayfayı kapat. Dosya indirme ve izin verme. Tarayıcının indirmelerini ve site izinlerini kontrol et. Yalnızca sayfayı açmak hesabının ele geçirildiğini göstermez.",
    "Şifremi veya kodumu verdim" to "Güvendiğin bir cihazdan resmi uygulamayı aç. Şifreni ve tekrar kullandığın şifreleri değiştir. Açık oturumları kapat ve iki adımlı doğrulamayı etkinleştir.",
    "Kart bilgisi verdim veya para gönderdim" to "Hemen kartın arkasındaki numaradan bankanı ara. Kartı kapatma ve işlem itirazı seçeneklerini sor. Mesaj ve dekontları sakla, gerekirse kolluk birimlerine başvur.",
    "Uygulama kurdum" to "Şüpheli cihazın ağ bağlantısını kes. Başka bir cihazdan bankana ve ilgili hesapların desteğine ulaş. Uzaktan erişim izinlerinin kaldırılması için güvenilir teknik destek al."
)
