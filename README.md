# FakeShield

Şüpheli Türkçe mesajları ve web adreslerini cihazda inceleyen Kotlin uygulaması. İnternet, SMS veya rehber izni istemez. Taramayı kullanıcı başlatır. Amaç mesajı açmadan önce risk işaretlerini açıklamak ve doğru müdahaleyi öğretmektir.

## Android Studio ile çalıştırma

1. Arşivi çıkar. Android Studio Ladybug veya daha yeni bir sürümde settings.gradle dosyasının bulunduğu klasörü aç.
2. Gradle JDK olarak 17 seç. SDK Manager üzerinden Android SDK Platform 35 ve Build Tools 35.0.0 kur. İlk eşitleme ve ilk test için internet gerekir.
3. Gradle eşitlemesini tamamla. Android 8.0 veya üzeri bir telefon ya da emülatör seç ve app modülünü çalıştır.
4. Terminalden aşağıdaki komutu çalıştır. Windows için ./gradlew yerine gradlew.bat kullan.

```sh
./gradlew testDebugUnitTest lintDebug assembleDebug
```

Test raporu app/build/reports/tests/testDebugUnitTest/index.html konumundadır. Deneme APK dosyası app/build/outputs/apk/debug altında oluşur. Bu paket geliştirme anahtarıyla imzalanır. Mağaza sürümü için ayrı bir imzalama anahtarı gerekir.

## Mimari

- Analyzer saf Kotlin ile çalışan deterministik analiz motorudur. Android arayüzünden bağımsız olarak test edilir.
- MainActivity Android paylaşım girişini, ekran durumunu, gezinmeyi ve metin raporunu yönetir. Dashboard ortak Android Views bileşenlerini üretir.
- History isteğe bağlı yerel özetleri SharedPreferences içinde saklar. En yeni 50 kaydın zamanı, puanı, düzeyi ve kural adları tutulur. Özetler şifreli değildir. Kapatmak eski verileri silmez. Geçmiş ekranında silme onayı vardır.
- Library kurgusal eğitim vakalarını ve müdahale adımlarını içerir. Eğitim yanıtları motorun tahminlerinden bağımsızdır.

## Yöntem ve sınırlar

Metin en fazla 8000 UTF-16 birimi olabilir. Türkçe harfler karşılaştırma için sadeleştirilir. Görünmez karakterler işaretlenir. URL incelemesinde URI ve IDN ile adresin hedefi ayrıştırılır. Ağ isteği yapılmaz. Tekrarlanan işaretler tek kez sayılır.

Örneğin “Son uyarı! Kargonuz için hemen ödeme yapın http://192.0.2.1/teslim” mesajı zaman baskısından 15, finansal işlemden 25, HTTP kullanımından 25, sayısal adresten 35 ve bağlantı birlikteliğinden 10 puan alır. Toplam 100 ile sınırlanır.

| Puan | Yorum |
| --- | --- |
| 0–24 | Sınırlı bulgu. Göndereni ayrıca doğrula. |
| 25–59 | Dikkat. İşlemi durdurup bağımsız kaynaktan kontrol et. |
| 60–100 | Yüksek risk. Bilgi veya para gönderme. |

Ağırlıklar tasarım tercihidir. İstatistiksel olasılık veya ölçülmüş doğruluk oranı ifade etmez. Makine öğrenmesi kullanılmaz. Sistem site içeriğini, yönlendirme zincirini, alan adı itibarını ve gönderen kimliğini doğrulamaz. Maskelenmiş bağlantılar, farklı diller, olumsuz cümleler ve yazım hataları yanlış sonuç verebilir. Kısa URL ve uluslararası alan adları meşru olabilir.

## Gizlilik

Taranan metin bellekte ekranlar arasında tutulur. Yeni tarama ile temizlenir. Özet paylaşımı Android paylaşım ekranını açar. Seçilen uygulamaya yalnızca puan, düzey ve kural başlıkları gider. Ekran görüntüsü koruması açıktır. Sunumda fiziksel cihaz veya emülatör ekranını doğrudan göster. Klavye, pano ve kaynak uygulamanın veri politikaları FakeShield dışında kalır.

## Sunum

[Jüri demosu ve değerlendirme planı](SUNUM.md)

## Görselden QR taraması · 1.1

[Örnek QR görselini](docs/qr-demo.png) telefona kaydet. **Tara → Görselden QR kodu oku** yoluyla seç. **Aktar** ile kodun içeriğini incele, ardından **Analiz et** düğmesine dokun. Örnekteki 192.0.2.1 belgeleme için ayrılmış bir adrestir. Beklenen sonuç 100 puan ve yüksek risk uyarısıdır.

QR çözümleme ZXing Core 3.5.3 ile cihazda yapılır. Sistem dosya seçicisi yalnızca seçtiğin görsele erişim sağlar. Kamera izni gerekmez. Tek bir QR kodunun net göründüğü dosyalar kullan. Wi-Fi ayarları ve özel uygulama komutları gibi içerikler yalnızca metin olarak ele alınır. İçerik çalıştırılmaz.

## Deneme APK’sı

[Android derlemelerinden](https://github.com/SadettinKrdvt/FakeShield/actions/workflows/android.yml) başarılı bir çalıştırmayı aç. GitHub oturumu açıkken Artifacts bölümündeki FakeShield-debug arşivini indir ve içindeki APK’yı çıkar. Bu dosyalar süreli saklanır. Farklı derleme makinelerinin geliştirme anahtarları farklı olabilir. İmza uyuşmazlığı nedeniyle eski uygulamayı kaldırmak gerekirse cihazdaki kayıtlar da silinir.
