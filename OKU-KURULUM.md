# Hesap Android — Hesap v529

Bu Android Studio projesi Hesap v529 prototipini yerel WebView içinde paketler. Arayüz uygulamanın kendi assets klasöründen açılır; uzaktaki siteye bağlı değildir.

## Açma ve deneme

1. ZIP'i açın. Android Studio'da bu klasörü **Open** ile seçin.
2. Gradle eşitlemesinin bitmesini bekleyin. JDK 17 veya 21, Android SDK 36 gerekir. Gradle Wrapper 8.13 ve Android Gradle Plugin 8.13.2 kullanılır.
3. Android 7.0/API 24 veya üstü bir telefonda **Run** ile başlatın. Güncel Android System WebView önerilir.
4. Paylaşılan test APK'sı yalnızca deneme içindir. Play Console için yayımlama anahtarınızla imzalanmış release AAB oluşturun: **Build > Generate Signed App Bundle / APK > Android App Bundle**.

`app/src/main/assets/` içindeki HTML güncel prototiptir. `android-bridge.js` Android bağlantısıdır. Yerel Kotlin kodu `app/src/main/java/` altındadır. `SOURCE.json` kaynak sürümünü ve dosya özetini kaydeder.

## Derleme

```sh
./gradlew :app:assembleDebug :app:bundleRelease :app:testDebugUnitTest :app:lintDebug
```

Windows'ta `gradlew.bat` kullanın. SDK yolunuzu Android Studio otomatik belirler; dağıtım paketinde makineye özel local.properties yoktur.

## Özellik ve kurallar

- Üç tema (Açık/beyaz, Krem, Koyu), güncel grafik üst sınırı ve para birimi kayıtları korunur.
- Piyasa verileri mevcut HTTPS kaynaklarından alınır. Veriler gecikebilir veya alınamayabilir.
- Bildirim izni Android 13 ve üstünde kullanıcı isteğiyle sorulur. Kesin alarm izni istenmez; Android güç tasarrufu hatırlatmaları geciktirebilir.
- Ana ekran harcama hedefi widget'ı seçili para birimine uyar.
- Aynı uygulama kimliği korunmuştur: com.ates.hesap. Eski test APK'sının üzerine kurulum için aynı imzalama anahtarı gerekir; silmeden önce uygulama içinden yedek alın.

- Uygulama verileri cihazda kalır. Android bulut yedeği kapalıdır; düzenli olarak uygulama içinden yedek alın.
- Gizli anahtar, üretim imzalama anahtarı ve kişisel yedek dosyası bu projeye dahil edilmez.

## Doğrulama sınırı

Derleme, birim testleri, Android Lint ve tarayıcıda Android köprüsü/arayüz kontrolleri yapılır. Bu ortamda fiziksel Android telefon veya Android emülatörü kullanılmamıştır. Yayına göndermeden önce kendi telefonunuzda klavye, geri tuşu, dosya seçme/kaydetme, tema ve uygulamaya özel ses/kamera/bildirim akışlarını deneyin.

## İlk yayında

Paket adı/applicationId, Play Console kaydıyla aynı olmalıdır. `versionCode` sonraki her yüklemede artmalıdır. İmzasız AAB doğrudan yayımlanamaz; kendi yükleme anahtarınızla imzalayın. Test anahtarını üretim anahtarı olarak kullanmayın.

## Android v530

Açılış logosundan sonra görünen boş ekran ve dönen yükleme göstergesi kaldırıldı. Android açılış ekranı ilk WebView karesi hazır olana kadar korunur. Sistem çubukları da bu sırada açılış renginde kalır. Ana ekran ölçüleri ve finans hesaplamaları değiştirilmedi. versionCode: 4.

## Android v531

Tam sayfa pencerelerin kenarlarında ana ekranın ve alt menünün görünmesi opak Android arka planıyla giderildi. Bildirim düğmesine dokununca yeni sayfanın üstünde beliren mavi WebView dokunma vurgusu kaldırıldı. Klavye odak çerçeveleri, sayfa ölçüleri ve finans hesaplamaları aynı kaldı. versionCode: 5.

## Android v532

Pencere açıkken arkadaki ana ekran, başlık ve alt menü çizilmez; yerleşim ölçüleri korunur. Android stilleri doğrudan sayfaya eklenir ve kaynak adresleri sürümle yenilenir. Bildirim listesi ancak içeriği değiştiğinde, tek işlemle güncellenir; zaten verilmiş izin ikinci çizimi tetiklemez. Gerçek izin değişiklikleri ve bildirim planlaması korunur. versionCode: 6.

## Android v533

Klavye açılınca alt menünün klavyenin üstüne yükselmesi, Android IME görünürlüğüyle giderildi. Klavye kapanınca menü geri gelir. HTML prototipi değişmedi. 1–13. sürüm yedeklerini içe aktarma düzeltmesi de dahildir. versionCode: 7.

## Android v534

Üstteki yuvarlak düğmelerde Android’in yerel basılma görünümü kapatıldı. Dokunma sırasında düğme ve SVG alt öğelerindeki vurgu şeffaflaştırıldı; dokunmayla oluşan odak çerçevesi kaldırıldı. Klavyeyle gezinmenin odak göstergesi korunur. HTML prototipi ve düğmelerin ölçüleri değiştirilmedi. versionCode: 8.

## Android v535

Aylık ödeme düzenlemesinde geçmiş veya içinde bulunulan aya ait başlangıçlar En Yakın Gün olarak açılır. Kaydetme sırasında tekrar kontrol edilerek eski ayın kayda geri yazılması önlenir. Gelecek başlangıçlar, bitiş ayları ve yıllık ödemeler korunur; kaydetmeden kapatma kaydı değiştirmez. versionCode: 9.
