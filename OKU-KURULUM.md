# Vocab Android — v228 (Vocab v226 tabanlı)

Bu Android Studio projesi Vocab v226 prototipini yerel WebView içinde paketler. Arayüz uygulamanın kendi assets klasöründen açılır; uzaktaki siteye bağlı değildir.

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

- Menüde Hesap geçişi ve Diğer Platformlar bölümü yoktur; iOS kaynak dosyası değiştirilmemiştir.
- Yeni kurulumda sözlük boştur. Mevcut Android verileri güncellemede korunur.
- Kelime telaffuzu Android TextToSpeech ile yapılır; kullanılabilir sesler cihazdaki motor ve yüklü dillere bağlıdır.
- Fotoğraftan metin çıkarma, pakete dahil ML Kit Latin modeliyle cihazda yapılır. Altı dilin Latin alfabesi desteklenir.
- Fotoğraf sistem seçicisiyle, kamera cihazın kamera uygulamasıyla açılır. Geniş depolama veya medya okuma izni istenmez.
- .vocab set/not paylaşımı, JSON yedek kaydetme ve geri yükleme sistem dosya seçicilerini kullanır. iOS/web ile dosya biçimi aynıdır; otomatik eşitleme yoktur.
- Cihazda en az bir kamera uygulaması ve ses motoru bulunmalıdır.

- Uygulama verileri cihazda kalır. Android bulut yedeği kapalıdır; düzenli olarak uygulama içinden yedek alın.
- Gizli anahtar, üretim imzalama anahtarı ve kişisel yedek dosyası bu projeye dahil edilmez.

## Doğrulama sınırı

Derleme, birim testleri, Android Lint ve tarayıcıda Android köprüsü/arayüz kontrolleri yapılır. Bu ortamda fiziksel Android telefon veya Android emülatörü kullanılmamıştır. Yayına göndermeden önce kendi telefonunuzda klavye, geri tuşu, dosya seçme/kaydetme, tema ve uygulamaya özel ses/kamera/bildirim akışlarını deneyin.

## İlk yayında

Paket adı/applicationId, Play Console kaydıyla aynı olmalıdır. `versionCode` sonraki her yüklemede artmalıdır. İmzasız AAB doğrudan yayımlanamaz; kendi yükleme anahtarınızla imzalayın. Test anahtarını üretim anahtarı olarak kullanmayın.

## v227 düzeltmesi

Açılış simgesindeki inset kaldırıldı; pencere içeriğinin etrafında 24 dp boşluk oluşması düzeltildi. Açılışta kare bitmap yerine aynı harfin şeffaf beyaz vektörü kullanılır. Ana ekran ve alt menünün CSS ölçüleri değiştirilmedi. versionCode: 2.

## v228 düzeltmesi

Android ve HTML açılış ekranlarının art arda görünmesi kaldırıldı. Yalnızca Android açılış ekranı kullanılır; WebView ilk tam karesinin hazır olduğunu bildirene kadar ana pencerenin çizimi bekletilir. Üst ve alt sistem çubukları da bu sırada mavi kalır. Ek 600 ms bekleme ve ikinci logo ekranı kaldırıldı. Ana ekranın ve alt menünün ölçüleri değiştirilmedi. versionCode: 3.

Üst sağdaki dil bayrağı 20 px yerine 18 px gösterilir. Düğmenin çapı ve dokunma alanı aynı kalır.

## v229 düzeltmesi

Android geri tuşuyla klavye kapatıldığında alan odakta kaldığı için alt menünün gizli kalması düzeltildi. Klavye görünürlüğü yerel Android IME bilgisinden alınır; arama, kelime ve not ekranlarında menü ile kaydetme düğmeleri geri gelir. Yazılan metin ve odak korunur. HTML prototipi değiştirilmedi. versionCode: 4.

## v230 düzeltmesi

Kelime, set ve not sayaçları aynı yazım biçimine getirildi (ör. 20 kelime, 3 set, 5 not). Diğer dillerin tekil/çoğul ve yazım kuralları korunur. Önceki Android klavye düzeltmesi dahildir. versionCode: 5.
