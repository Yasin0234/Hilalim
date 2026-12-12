# Hilalim Ezan Vakti - Gizlilik Politikası

**Son Güncelleme Tarihi:** 2 Aralık 2026  
**Geliştirici / Şirket:** Korkut Yazılım A.Ş. / Demiral Medya  
**Uygulama:** Hilalim Ezan Vakti (`com.korkutsoftware.hilalim`)

**Korkut Yazılım A.Ş.** ("Şirket", "Biz") olarak, **Hilalim Ezan Vakti** ("Uygulama") kullanıcılarımızın ("Kullanıcı", "Siz") gizliliğine ve kişisel verilerinin korunmasına büyük önem veriyoruz. İşbu Gizlilik Politikası; Uygulamamızı kullandığınızda işlenen verileri, istenen cihaz izinlerini, kullanılan üçüncü taraf servislerini ve haklarınızı açıklamak amacıyla hazırlanmıştır.

---

## 1. Toplanan / İşlenen Veriler ve Kullanım Amaçları

Hilalim Ezan Vakti **üyelik veya hesap oluşturma gerektirmez**. Uygulama, yalnızca temel ibadet ve rehber işlevlerini yerine getirebilmek için sınırlı teknik verileri kullanır:

### a. Konum Verisi (`Location Data`)
- **İşlenen Veri:** Hassas Konum (`ACCESS_FINE_LOCATION`), Yaklaşık Konum (`ACCESS_COARSE_LOCATION`) veya kullanıcının manuel olarak seçtiği şehir/bölge bilgisi.
- **Kullanım Amacı:**
  - Bulunduğunuz konuma göre doğru ezan/namaz vakitlerini ve Hicri takvimi hesaplamak,
  - Kıble pusulası ve Haritada Kıble ekranında Kabe yönünü ve manyetik sapmayı hesaplamak,
  - Yakınımdaki Camiler ekranında 3 km yarıçapındaki camileri mesafeye göre sıralamak.
- **Saklama ve Paylaşım:** Konum bilginiz geliştirici sunucularımızda saklanmaz ve kullanıcı profili oluşturmak veya reklam takibi yapmak amacıyla kullanılmaz. Anlık vakit ve cami sorgularında koordinat veya şehir bilgisi yalnızca ilgili sorguyu yanıtlayan servislere (AlAdhan API ve Overpass API) iletilir.

### b. Cihaz İçi Yerel Depolama Verileri (`Local Storage`)
- **İşlenen Veri:**
  - Seçilen şehir/konum, dil ve tema tercihleri,
  - Bildirim, ezan makamı, erken uyarı süresi ve namaz vaktinde sessize alma (DND) tercihleri,
  - Zikirmatik sayaçları, Kaza namazı/orucu sayaçları ve Günlük Namaz Takibi kayıtları (`Room` yerel veritabanı),
  - Kur'an-ı Kerim okuma konumu, ayet yer imleri, yazı boyutu ve hafız seçimi tercihleri,
  - Çevrimdışı kullanım için 30 günlük namaz vakti ve harita karo (`osmdroid`) önbellekleri.
- **Saklama ve Paylaşım:** Bu verilerin tamamı yalnızca cihazınızın yerel depolama alanında (`SharedPreferences`, yerel `Room` SQLite veritabanı ve uygulama önbellek klasörü) saklanır. Şirketimize veya uzak sunuculara gönderilmez.

### c. Ağ İstekleri ve Medya Akışı (`Network & Streaming`)
- **İşlenen Veri:** Dış API ve medya sunucularına yapılan HTTPS isteklerinde standart teknik bağlantı bilgileri (IP adresi, cihaz/ağ isteği üstbilgileri).
- **Kullanım Amacı:** Güncel namaz vakitlerini almak, yakındaki camileri sorgulamak, harita karolarını yüklemek ve Kur'an-ı Kerim sesli tilavet dosyalarını oynatmak.

---

## 2. Uygulama Tarafından İstenen İzinler ve Nedenleri

| İzin Adı | Kullanım Amacı |
| :--- | :--- |
| **`ACCESS_FINE_LOCATION` & `ACCESS_COARSE_LOCATION`** | Konuma göre ezan vakitlerini, Kıble açısını, Haritada Kıble konumunu ve yakındaki camileri belirlemek. |
| **`INTERNET` & `ACCESS_NETWORK_STATE`** | Namaz vakitlerini indirmek, yakındaki camileri ve harita karolarını yüklemek, sesli Kur'an tilavetini oynatmak ve reklamları yüklemek. |
| **`POST_NOTIFICATIONS`** | Ezan vakitlerinde, erken uyarılarda ve kalıcı vakit çubuğunda bildirim göstermek. |
| **`SCHEDULE_EXACT_ALARM`** | Ezan vakitlerinde ve vakit öncesi hatırlatmalarda tam zamanında alarm çalabilmek. |
| **`RECEIVE_BOOT_COMPLETED`** | Cihaz yeniden başlatıldığında planlanmış ezan vakti alarmlarını otomatik olarak yeniden kurmak. |
| **`FOREGROUND_SERVICE` & `FOREGROUND_SERVICE_MEDIA_PLAYBACK`** | Ezan sesinin ve Kur'an-ı Kerim sesli tilavetinin arka planda kesintisiz oynatılabilmesini sağlamak. |
| **`ACCESS_NOTIFICATION_POLICY`** | Kullanıcı açıkça etkinleştirdiğinde namaz vaktinde telefonu geçici olarak Rahatsız Etmeyin / sessiz moda alabilmek. |
| **`VIBRATE`** | Zikirmatik kullanımı, Kıble hizalanması ve bildirimlerde dokunsal titreşim geri bildirimi vermek. |

> **Reklam Kimliği (`AD_ID`) Politikası:** Uygulamamızda Android Reklam Kimliği (`com.google.android.gms.permission.AD_ID`) ve Privacy Sandbox reklam izinleri (`ACCESS_ADSERVICES_AD_ID`, `ACCESS_ADSERVICES_ATTRIBUTION`, `ACCESS_ADSERVICES_TOPICS`) manifest düzeyinde devre dışı bırakılmıştır ve kullanılmamaktadır.

---

## 3. Üçüncü Taraf Servisleri ve Reklamlar

Hilalim Ezan Vakti, kişisel verilerinizi hiçbir koşulda satmaz, kiralamaz veya pazarlama amacıyla üçüncü taraflarla paylaşmaz. Uygulama yalnızca aşağıdaki teknik altyapı ve servisleri kullanır:

- **Google Play Hizmetleri (`Location API`):** Cihaz konumunu güvenli ve hızlı şekilde almak için kullanılır. ([Google Gizlilik Politikası](https://policies.google.com/privacy))
- **Google AdMob (`Google Mobile Ads SDK`):** Uygulama içinde Google Play **Aileler İçin İçerik Üretici Onaylı Reklam SDK'sı** kapsamındaki Google Mobile Ads SDK kullanılır. Tüm reklam istekleri;
  - Çocuklara yönelik muamele (`TAG_FOR_CHILD_DIRECTED_TREATMENT_TRUE`),
  - Reşit olmayan kullanıcı koruması (`TAG_FOR_UNDER_AGE_OF_CONSENT_TRUE`),
  - Genel izleyici içerik derecelendirmesi (`MAX_AD_CONTENT_RATING_G`)
  ayarlarıyla gönderilir. Reklam Kimliği (`AD_ID`) toplanmaz ve kişiselleştirilmiş/ilgi alanına dayalı reklamcılık yapılmaz.
- **AlAdhan API (`api.aladhan.com`):** Konum/şehir bilgisine göre namaz vakitlerini ve Hicri takvim verilerini almak için kullanılır.
- **OpenStreetMap & Overpass API (`overpass-api.de` / `osmdroid`):** Haritada Kıble görünümü ve yakındaki camilerin listelenmesi için kullanılır. ([OpenStreetMap Gizlilik Politikası](https://wiki.osmfoundation.org/wiki/Privacy_Policy))
- **EveryAyah (`everyayah.com`):** Kur'an-ı Kerim ayetlerinin sesli tilavet kayıtlarını oynatmak için kullanılır.
- **Google Haritalar (Harici Yönlendirme):** Kullanıcı bir cami için yol tarifi butonuna dokunduğunda cihazdaki harita uygulamasına veya Google Haritalar web sayfasına yönlendirme yapılır.

---

## 4. Veri Güvenliği

Verilerinizin güvenliği bizim için esastır. Tüm ağ iletişimi şifreli `HTTPS` (SSL/TLS) bağlantısı üzerinden gerçekleştirilir. Uygulama içinde oluşturduğunuz tüm ibadet takibi, kaza, zikir ve ayar verileri yalnızca cihazınızın korumalı uygulama depolama alanında tutulur.

---

## 5. Çocukların Gizliliği (`Children's Privacy` / Aile Politikası)

Hilalim Ezan Vakti, çocuklar dahil her yaştan kullanıcıya uygun olarak tasarlanmıştır ve Google Play Aile Politikası kurallarına uyar:
- 13 yaşın altındaki çocuklardan bilerek veya isteyerek herhangi bir kişisel veri toplamıyoruz.
- Uygulamada kullanıcı hesabı, sohbet, konum paylaşımı veya kişiselleştirilmiş reklam takibi bulunmaz.
- Gösterilen reklamlar yalnızca çocuklara ve genel izleyiciye uygun (`G` dereceli), kişiselleştirilmemiş ve reklam kimliği kullanmayan reklamlardır.

---

## 6. KVKK ve GDPR Kapsamındaki Haklarınız

6698 sayılı Kişisel Verilerin Korunması Kanunu (KVKK) ve Avrupa Genel Veri Koruma Tüzüğü (GDPR) kapsamında:
- Hakkınızda geliştirici sunucularımızda tutulan bir kişisel veri bulunup bulunmadığını öğrenme ve bilgi talep etme,
- Cihazınızda yerel olarak tutulan tüm verileri dilediğiniz zaman **Ayarlar > Uygulamalar > Hilalim > Depolama > Verileri Temizle** adımlarından veya uygulamayı kaldırarak tamamen silme,
- Konum, bildirim, alarm ve Rahatsız Etmeyin (`ACCESS_NOTIFICATION_POLICY`) izinlerini cihaz ayarlarından dilediğiniz zaman iptal etme hakkına sahipsiniz.

---

## 7. Gizlilik Politikasındaki Değişiklikler

İşbu Gizlilik Politikası, uygulamadaki yeni özellikler veya yasal düzenlemeler doğrultusunda güncellenebilir. Güncel sürüm her zaman bu belgede ve geliştirici web sitesinde yayınlanır.

---

## 8. İletişim

Gizlilik Politikamız veya veri güvenliği uygulamalarımız hakkında her türlü soru, görüş ve talebiniz için bizimle iletişime geçebilirsiniz:

- **Şirket Unvanı:** Korkut Yazılım A.Ş. / Demiral Medya
- **Uygulama Adı:** Hilalim Ezan Vakti
- **E-posta:** `info@korkutsoftware.com`
- **Web Sitesi:** https://www.korkutsoftware.com
