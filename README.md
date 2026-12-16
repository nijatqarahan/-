# Vakit Kontrol (ۋاقىت كونترول)

Tamamen çevrimdışı çalışan zaman yönetimi uygulaması. Kotlin + Jetpack Compose. **INTERNET izni yoktur.**

## Özellikler
- **Bugün:** etkinlik sayacı (başlat / duraklat / bitir), günün kayıtları, elle kayıt, seri gün.
- **Program:** günlük zaman dilimleri (ör. 08:00–10:00 kitap okuma). Her dilim gerçek bir sistem alarmıdır; uygulama kapalıyken ve telefon kilitliyken de çalar.
- **Odak (Ürük):** Pomodoro, süre sonunda alarm.
- **Plan:** *Eisenhower Matrisi* ve takvim.
  - Görevler **önem işareti** ve **son tarih**e göre otomatik 4 kutuya ayrılır:
    1. Hemen yap (önemli + acil) 2. Planla (önemli) 3. Hızla bitir / devret (acil) 4. Sonraya bırak / sil.
  - "Acil" = son tarihi bugünden en fazla N gün sonra olan veya geçmiş görev (N Ayarlar'dan değişir, varsayılan 2).
  - Son tarih yaklaştıkça görev kutusunu kendisi değiştirir. Kutu kaydedilmez, her açılışta hesaplanır.
  - Son tarihte hatırlatma bildirimi; "Hemen yap" görevleri Bugün ekranında görünür.
- **İstatistik:** hedefler, 7/30 günlük grafik, CSV dışa aktarma.
- **Ayarlar:** Uygurca (RTL) / Türkçe, açık-koyu-AMOLED tema, serbest renk (ton + doygunluk), yedek al / geri yükle.

## Derleme
1. Android Studio (Ladybug veya yenisi) ile klasörü aç. Gradle wrapper yoksa Studio kurar;
   terminalden: `gradle wrapper --gradle-version 8.11.1`.
2. Debug: `./gradlew assembleDebug`
3. Play Store için imzalı paket (AAB): `./gradlew bundleRelease` (Studio: Build > Generate Signed Bundle).

## Play Store öncesi kontrol listesi
- `applicationId` (`app/build.gradle.kts`) kendi benzersiz kimliğinle değiştirilmeli.
- `targetSdk`: Play Console'un o günkü asgari hedef sürümüne yükselt.
- **Tam ekran bildirim** (`USE_FULL_SCREEN_INTENT`) ve **tam zamanlı alarm** (`SCHEDULE_EXACT_ALARM`) izinleri için
  Play Console'daki "Uygulama içeriği" formlarını doldur (çekirdek işlev: alarm/program).
  Tam zamanlı alarm izni verilmezse uygulama yaklaşık zamanlı alarma düşer ve kullanıcıya izin kartı gösterir.
- Veri güvenliği formu: veri toplanmıyor, paylaşılmıyor, internet yok.
- UKIJ yazı tiplerinin (`res/font`: Basma, Esliye, Esliye Bold, Elipbe, Bom, Chiwer Kesme, Diwani Yantu) uygulamada dağıtım lisansını doğrula. Ayarlar ekranından yazı tipi ve boyutu seçilir (`ui/Theme.kt` içindeki `FontOptions`). Yeni font eklemek için `.ttf` dosyasını `res/font` içine koyup `FontOptions` listesine bir satır ekle.
- Gizlilik politikası URL'si Play'de yine de istenebilir (bildirim izni kullanıldığı için).
- Mağaza görselleri için `store/` klasörü ayrıldı.

## Kod haritası
`data/` model, JSON, depo (SharedPreferences) · `alarm/` AlarmManager, bildirim, tam ekran alarm ·
`ui/` Compose ekranları (`MatrixScreen.kt` = Eisenhower) · `i18n/Str.kt` Uygurca/Türkçe metinler.
