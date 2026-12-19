# FakeShield • Beş dakikalık jüri demosu

## 0–1 dakika | Problem ve amaç

Bir kullanıcıya kargo ücreti isteyen bir SMS geliyor. Mesaj gerçek mi? FakeShield bu soruya kesin hüküm vermeden kullanıcının kontrol edebileceği bulguları gösterir. SMS okuma izni gerekmez. Uygulamayı uçak modunda açarak bunu göster.

## 1–2 dakika | Analiz

Tara ekranında Kargo örneğini seç. Analiz et düğmesine bas. 100 puanı oluşturan beş işareti göster. Sayısal adresin yalnızca metin olarak görüntülendiğini anlat. Metni düzenle ve “Doğrulama kodunu kimseyle paylaşma” yaz. Aynı cümlede “paylaşma” yerine “paylaş” kullan. Puanın 10’dan 65’e geçişini ve bağlamın etkisini açıkla.

## 2–3 dakika | Mahremiyet

Geçmiş sayfasında özet kaydını aç. Yeni bir örnek tara. Zaman, puan ve işaretlerin kaydedildiğini göster. Geçmişi sil. Sonuç ekranında özet paylaşım penceresini göster ve göndermeden kapat.

## 3–4 dakika | Öğrenme

Eğitimde kargo sorusunu yanıtla. Gerekçeyi göster. Yardım bölümünde kart bilgisi paylaşmış bir kullanıcının hangi adımları izlemesi gerektiğini anlat.

## 4–5 dakika | Sınırlar ve ölçüm tasarımı

HTTPS ile başlayan yanıltıcı bir mesajın da risk taşıyabileceğini açıkla. Puan ağırlıkları sezgiseldir. Birim testleri kural uygulamasını sınar. Gerçek dünyada başarımı ayrıca ölçmek gerekir.

## Araştırma sorusu

Açıklamalı bulguların gösterilmesi, yalnızca puan gösterilmesine göre kullanıcının riskli mesajı tanımasını kolaylaştırıyor mu?

İleride yapılacak bir değerlendirmede katılımcı onayı ve kurumun gerekli izinleri alınır. Gerçek kişisel bilgiler içermeyen, eğitim örneklerinden ayrı mesajlar kullanılır. İki gruba aynı zorlukta farklı mesaj setleri verilir. Doğru karar oranı ve karar süresi karşılaştırılır.

Motoru ayrıca test etmek için iki bağımsız değerlendiricinin etiketlediği mesajlar üzerinde 25 ve 60 eşiklerini ayrı ayrı incele. Gerçek pozitif, yanlış pozitif, gerçek negatif ve yanlış negatif sayılarını raporla. Kesinliği TP / (TP + FP), duyarlılığı TP / (TP + FN) ile hesapla. Sıfır paydalı sonuçları tanımsız olarak belirt. Bu çalışma henüz yapılmadı.

## Cihazda son kontrol

- Android 8 ve 15 üzerinde alt gezinme, büyük yazı, klavye ve ekran döndürme.
- Başka uygulamadan metin paylaşımı, boş metin ve uzun metin hatası.
- Uçak modunda analiz, uygulamayı kapatıp açınca geçmiş ve silme onayı.
- Özet paylaşımında özgün mesajın ve URL’nin bulunmaması.
