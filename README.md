# Vocab Web

Ücretsiz statik barındırma için hazırlanmış, Chrome'dan ana ekrana eklenebilen Vocab sürümü.

- Telefonda tek sütunlu mobil yerleşim; PC'de tam genişlik ve uygun çoklu kart sütunları.
- Kullanıcı kaydı ve sunucuda veri depolama yok. Veriler tarayıcıda kalır.
- .vocab dosyalarını menüdeki “Set ve not ekle” ile içe aktarın.
- Mevcut “Set ve not paylaş”, yedekleme ve geri yükleme işlevleri korunur.
- Dosya paylaşımı desteklenen telefonda sistem paylaşım menüsü açılır. Desteklenmiyorsa aynı .vocab dosyası indirilir; dosya yöneticisinden paylaşılabilir.
- Chrome menüsünden veya uygulamanın menüsünden ana ekrana ekleme.
- İlk başarılı yüklemenin ve servis çalışanı kurulumunun ardından çevrimdışı açılma.
- Seslendirme, tarayıcının ve cihazın sunduğu sesleri kullanır. iOS'taki Swift ses motoru bu web sürümünde kullanılmaz.
- Fotoğraftan metin tanıma bu web sürümüne eklenmemiştir.

## Yayın

Bu kaynak paketi henüz canlı bir site değildir.

Netlify'da ücretsiz planla Bu paketin index.html dosyasının bulunduğu kök dizini yayınlayın. netlify.toml bu ayarı içerir. Alan adı satın almak gerekmez. Site adına “vocab” ekleyin; kişisel ad veya “ates” eklemeyin. İstenen adın müsaitliği yayın sırasında kontrol edilir.

Chrome kurulumu ve çevrimdışı çalışma için HTTPS gerekir. Netlify'nın verdiği .netlify.app adresi HTTPS kullanır.

## Güncelleme ve veri

Yeni sürüm otomatik sayfa yenilemesi yapmaz; açık formdaki yazı korunur. Yeni dosyalar sonraki açılışta gelir. Önbellek yalnızca uygulama dosyalarını içerir; kelimeler ve notlar yerel depolamada saklanır. Tarayıcı verilerini silmeden önce uygulamadan yedek alın.

Yüklü uygulama ile aynı Chrome profilindeki site aynı yerel veriyi kullanır. Farklı cihazlar arasında eşitleme yapılmaz.

## Doğrulama sınırı

Kaynak ve servis çalışanı denetimleri yapılabilir; bu oturumda çalışma ortamı başlamadığı için gerçek Chrome / Android kurulum testi çalıştırılamadı.
