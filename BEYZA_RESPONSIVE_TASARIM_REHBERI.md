# Hilalim — Beyza İçin Tüm Ekranlara Uyumlu (Responsive) Tasarım & Kod Rehberi

> **Hazırlanan Kişi:** Beyza Karakaş  
> **Amaç:** Hilalim uygulamasındaki tüm sayfaları, üst/alt barları (`Toolbar`, `BottomNavigationView`, `DrawerLayout`), liste öğelerini ve widget'ları **küçük ekranlı telefonlardan (320dp–359dp)** **standart telefonlara (360dp–410dp)**, **büyük ekranlı telefonlara (411dp+)** ve **tablet/katlanabilir cihazlara (600dp+)** kadar her cihazda taşma, kesilme veya orantısız büyüme olmadan uyumlu hale getirmek.  
> **Kapsam:** 4 `dimens.xml` token dosyası + **23 ekran layout'u** (19 Activity + 4 Fragment) + **13 liste kartı (`item_*`)** + **1 Drawer Header** + **3 Widget** + **ilgili Java güncellemeleri** = **Tüm UI katmanı eksiksiz kodlarıyla**.

---

## İçindekiler
1. [Neden Boyut Sorunu Oluyor & Responsive Mimari](#1-neden-boyut-sorunu-oluyor--responsive-mimari)
2. [Adım 1: 4 Farklı Ekran Boyutu İçin `dimens.xml` Dosyaları](#2-adım-1-4-farklı-ekran-boyutu-i̇çin-dimensxml-dosyaları)
3. [Adım 2: Ana Kabuk, Barlar, Splash & Karşılama Sayfaları](#3-adım-2-ana-kabuk-barlar-splash--karşılama-sayfaları)
4. [Adım 3: 4 Ana Sekme (Home, Kur'an, Kıble, Araçlar)](#4-adım-3-4-ana-sekme-home-kuran-kıble-araçlar)
5. [Adım 4: İkincil Sayfalar — Grup A (Tilavet, Zikirmatik, Takip, Rehberler)](#5-adım-4-i̇kincil-sayfalar--grup-a)
6. [Adım 5: İkincil Sayfalar — Grup B (Vakitler, Camiler, Zekat, Ayarlar, Hakkında)](#6-adım-5-i̇kincil-sayfalar--grup-b)
7. [Adım 6: Tüm Liste Öğeleri (`item_*`) ve Widget'lar](#7-adım-6-tüm-liste-öğeleri-item_-ve-widgetlar)
8. [Adım 7: Java Güncellemeleri, Test Matrisi & Git Push](#8-adım-7-java-güncellemeleri-test-matrisi--git-push)

---

## 1. Neden Boyut Sorunu Oluyor & Responsive Mimari

### Mevcut Sorunların Özeti
1. **Tek sabit `dp`/`sp` kullanımı:** Projede hiç `dimens.xml` yoktu. Örneğin `fragment_kible.xml` içinde pusula `260dp × 260dp`, `activity_zikirmatik.xml` içinde sayaç `210dp × 210dp`, `activity_dashboard.xml` içinde çekmece menü `304dp`, `fragment_araclar.xml` içinde kartlar `128dp`, `fragment_home.xml` içinde vakit satırları `58dp` sabit verilmişti.
2. **Küçük ekranlarda taşma/kesilme:** 320dp–359dp genişliğindeki veya kısa boylu (<640dp yükseklik) telefonlarda, altta AdMob banner + BottomNavigationView açıkken pusula ve zikirmatik ekranları dikey olarak taşıyor, `activity_welcome.xml` içindeki `120dp` üst boşluk + `44sp` başlık `btn_start` ile çakışıyordu.
3. **Büyük ekranlarda/tabletlerde orantısızlık:** Büyük telefonlarda aynı kartlar ve yazılar küçük kalıyor, tabletlerde kartlar tüm ekrana yayılıp çirkin uzuyordu.
4. **Sistem yazı boyutu (Font Scale):** Sabit `layout_height="58dp"` veya `128dp` verilen kartlar, kullanıcı Android Ayarları'ndan yazı boyutunu büyüttüğünde metni alttan kesiyordu.

### Android `sw<N>dp` Kuralı (Çok Önemli!)
Android kaynak seçici (`Smallest Width`), cihazın en kısa kenarına eşit veya ondan küçük olan **en büyük** `sw<N>dp` klasörünü seçer:

| Klasör | Hedef Cihazlar | Rolü |
| :--- | :--- | :--- |
| `app/src/main/res/values/dimens.xml` | **Küçük Telefonlar (`< 360dp`)** (320dp–359dp, kompakt/eski cihazlar) | Varsayılan temel (kompakt) ölçüler |
| `app/src/main/res/values-sw360dp/dimens.xml` | **Standart Telefonlar (`360dp–410dp`)** (Pixel, Galaxy S standart) | Dengeli orta ölçüler |
| `app/src/main/res/values-sw411dp/dimens.xml` | **Büyük Telefonlar (`411dp–599dp`)** (Pro Max, Ultra, Plus) | Ferah, büyük ekran ölçüleri |
| `app/src/main/res/values-sw600dp/dimens.xml` | **Katlanabilir (açık) & Tabletler (`600dp+`)** | Geniş ekran + `content_max_width` sınırlaması |

> **Altın Kural:** Android'de küçük ekran değerleri **her zaman `values/dimens.xml` içine** konur (`values-sw320dp` açılmaz, yoksa `sw360dp` override etmediği her değerde 320dp'yi ezebilir). Ayrıca sabit `height` yerine `android:minHeight` + `wrap_content`, uzun formlar için `NestedScrollView`, dairesel öğeler (Pusula, Zikirmatik) için `ConstraintLayout` yüzde/oran kısıtlamaları kullanılır.

---

## 2. Adım 1: 4 Farklı Ekran Boyutu İçin `dimens.xml` Dosyaları

Aşağıdaki 4 dosyayı birebir oluştur. Tüm sayfalar bu token'lara bağlanacaktır.

### 2.1 `app/src/main/res/values/dimens.xml` (Küçük Ekranlar `< 360dp`)
```xml
<?xml version="1.0" encoding="utf-8"?>
<resources>
    <!-- Ekran ve Kart Boşlukları -->
    <dimen name="screen_padding_h">12dp</dimen>
    <dimen name="screen_padding_v">10dp</dimen>
    <dimen name="screen_bottom_pad">18dp</dimen>
    <dimen name="content_max_width">520dp</dimen>
    <dimen name="card_margin_h">12dp</dimen>
    <dimen name="card_margin_v">6dp</dimen>
    <dimen name="card_padding">14dp</dimen>
    <dimen name="card_padding_compact">10dp</dimen>
    <dimen name="card_radius_lg">18dp</dimen>
    <dimen name="card_radius_md">14dp</dimen>
    <dimen name="card_radius_sm">12dp</dimen>

    <!-- Üst Header Bar, Alt Navigasyon Barı & Drawer -->
    <dimen name="header_height">56dp</dimen>
    <dimen name="header_min_height">56dp</dimen>
    <dimen name="header_padding_h">12dp</dimen>
    <dimen name="header_btn_size">44dp</dimen>
    <dimen name="header_btn_padding">10dp</dimen>
    <dimen name="header_action_btn_size">34dp</dimen>
    <dimen name="header_action_btn_pad">7dp</dimen>

    <dimen name="bottom_nav_margin_h">10dp</dimen>
    <dimen name="bottom_nav_margin_b">8dp</dimen>
    <dimen name="bottom_nav_radius">20dp</dimen>
    <dimen name="bottom_nav_icon_size">20dp</dimen>
    <dimen name="bottom_nav_min_height">58dp</dimen>

    <dimen name="drawer_width">264dp</dimen>
    <dimen name="drawer_logo_size">56dp</dimen>
    <dimen name="drawer_item_h_pad">14dp</dimen>
    <dimen name="drawer_item_icon_pad">12dp</dimen>

    <!-- İkon Kutuları & Butonlar -->
    <dimen name="icon_box_lg">44dp</dimen>
    <dimen name="icon_box_md">36dp</dimen>
    <dimen name="icon_box_sm">32dp</dimen>
    <dimen name="icon_box_xs">28dp</dimen>
    <dimen name="action_btn_size">34dp</dimen>
    <dimen name="action_btn_pad">6dp</dimen>

    <dimen name="btn_height_lg">52dp</dimen>
    <dimen name="btn_height_md">46dp</dimen>
    <dimen name="btn_height_sm">38dp</dimen>
    <dimen name="input_height">54dp</dimen>

    <!-- Sayfaya Özel Boyutlar -->
    <dimen name="splash_logo_size">120dp</dimen>
    <dimen name="splash_logo_pad">20dp</dimen>
    <dimen name="welcome_logo_size">104dp</dimen>
    <dimen name="welcome_logo_pad">18dp</dimen>
    <dimen name="welcome_logo_margin_top">24dp</dimen>
    <dimen name="welcome_card_min_height">58dp</dimen>

    <dimen name="home_watermark_size">84dp</dimen>
    <dimen name="prayer_row_min_height">50dp</dimen>
    <dimen name="tool_card_min_height">106dp</dimen>
    <dimen name="tool_card_icon_size">42dp</dimen>
    <dimen name="tool_card_icon_pad">10dp</dimen>

    <dimen name="qibla_compass_max_size">210dp</dimen>
    <dimen name="zikir_circle_max_size">168dp</dimen>
    <dimen name="zikir_header_bg_min_height">210dp</dimen>

    <dimen name="posture_card_width">100dp</dimen>
    <dimen name="posture_img_size">80dp</dimen>
    <dimen name="namaz_detail_img_size">112dp</dimen>

    <dimen name="about_logo_size">64dp</dimen>
    <dimen name="about_partner_height">88dp</dimen>
    <dimen name="surah_badge_size">38dp</dimen>
    <dimen name="esma_badge_size">36dp</dimen>

    <!-- Tipografi (sp) -->
    <dimen name="text_display_xl">32sp</dimen>
    <dimen name="text_display_lg">26sp</dimen>
    <dimen name="text_zikir_counter">52sp</dimen>
    <dimen name="text_prayer_hero">22sp</dimen>
    <dimen name="text_countdown">16sp</dimen>
    <dimen name="text_toolbar_title">17sp</dimen>
    <dimen name="text_header_title">16sp</dimen>
    <dimen name="text_title_lg">16sp</dimen>
    <dimen name="text_title_md">14sp</dimen>
    <dimen name="text_body_md">13sp</dimen>
    <dimen name="text_body_sm">12sp</dimen>
    <dimen name="text_caption">11sp</dimen>
    <dimen name="text_micro">10sp</dimen>
    <dimen name="text_arabic_lg">19sp</dimen>
    <dimen name="text_arabic_md">17sp</dimen>
</resources>
```

### 2.2 `app/src/main/res/values-sw360dp/dimens.xml` (Standart Telefonlar `360dp–410dp`)
```xml
<?xml version="1.0" encoding="utf-8"?>
<resources>
    <dimen name="screen_padding_h">16dp</dimen>
    <dimen name="screen_padding_v">12dp</dimen>
    <dimen name="screen_bottom_pad">24dp</dimen>
    <dimen name="content_max_width">540dp</dimen>
    <dimen name="card_margin_h">16dp</dimen>
    <dimen name="card_margin_v">8dp</dimen>
    <dimen name="card_padding">18dp</dimen>
    <dimen name="card_padding_compact">14dp</dimen>
    <dimen name="card_radius_lg">22dp</dimen>
    <dimen name="card_radius_md">18dp</dimen>
    <dimen name="card_radius_sm">14dp</dimen>

    <dimen name="header_height">60dp</dimen>
    <dimen name="header_min_height">64dp</dimen>
    <dimen name="header_padding_h">16dp</dimen>
    <dimen name="header_btn_size">48dp</dimen>
    <dimen name="header_btn_padding">12dp</dimen>
    <dimen name="header_action_btn_size">36dp</dimen>
    <dimen name="header_action_btn_pad">8dp</dimen>

    <dimen name="bottom_nav_margin_h">14dp</dimen>
    <dimen name="bottom_nav_margin_b">10dp</dimen>
    <dimen name="bottom_nav_radius">24dp</dimen>
    <dimen name="bottom_nav_icon_size">22dp</dimen>
    <dimen name="bottom_nav_min_height">64dp</dimen>

    <dimen name="drawer_width">296dp</dimen>
    <dimen name="drawer_logo_size">64dp</dimen>
    <dimen name="drawer_item_h_pad">16dp</dimen>
    <dimen name="drawer_item_icon_pad">14dp</dimen>

    <dimen name="icon_box_lg">50dp</dimen>
    <dimen name="icon_box_md">40dp</dimen>
    <dimen name="icon_box_sm">36dp</dimen>
    <dimen name="icon_box_xs">32dp</dimen>
    <dimen name="action_btn_size">36dp</dimen>
    <dimen name="action_btn_pad">7dp</dimen>

    <dimen name="btn_height_lg">60dp</dimen>
    <dimen name="btn_height_md">52dp</dimen>
    <dimen name="btn_height_sm">40dp</dimen>
    <dimen name="input_height">60dp</dimen>

    <dimen name="splash_logo_size">148dp</dimen>
    <dimen name="splash_logo_pad">24dp</dimen>
    <dimen name="welcome_logo_size">128dp</dimen>
    <dimen name="welcome_logo_pad">22dp</dimen>
    <dimen name="welcome_logo_margin_top">64dp</dimen>
    <dimen name="welcome_card_min_height">66dp</dimen>

    <dimen name="home_watermark_size">104dp</dimen>
    <dimen name="prayer_row_min_height">56dp</dimen>
    <dimen name="tool_card_min_height">122dp</dimen>
    <dimen name="tool_card_icon_size">50dp</dimen>
    <dimen name="tool_card_icon_pad">12dp</dimen>

    <dimen name="qibla_compass_max_size">250dp</dimen>
    <dimen name="zikir_circle_max_size">204dp</dimen>
    <dimen name="zikir_header_bg_min_height">240dp</dimen>

    <dimen name="posture_card_width">114dp</dimen>
    <dimen name="posture_img_size">92dp</dimen>
    <dimen name="namaz_detail_img_size">130dp</dimen>

    <dimen name="about_logo_size">72dp</dimen>
    <dimen name="about_partner_height">102dp</dimen>
    <dimen name="surah_badge_size">42dp</dimen>
    <dimen name="esma_badge_size">40dp</dimen>

    <dimen name="text_display_xl">38sp</dimen>
    <dimen name="text_display_lg">30sp</dimen>
    <dimen name="text_zikir_counter">68sp</dimen>
    <dimen name="text_prayer_hero">26sp</dimen>
    <dimen name="text_countdown">19sp</dimen>
    <dimen name="text_toolbar_title">19sp</dimen>
    <dimen name="text_header_title">18sp</dimen>
    <dimen name="text_title_lg">18sp</dimen>
    <dimen name="text_title_md">15sp</dimen>
    <dimen name="text_body_md">14sp</dimen>
    <dimen name="text_body_sm">13sp</dimen>
    <dimen name="text_caption">12sp</dimen>
    <dimen name="text_micro">11sp</dimen>
    <dimen name="text_arabic_lg">22sp</dimen>
    <dimen name="text_arabic_md">19sp</dimen>
</resources>
```

### 2.3 `app/src/main/res/values-sw411dp/dimens.xml` (Büyük Telefonlar `411dp–599dp`)
```xml
<?xml version="1.0" encoding="utf-8"?>
<resources>
    <dimen name="screen_padding_h">20dp</dimen>
    <dimen name="screen_padding_v">14dp</dimen>
    <dimen name="screen_bottom_pad">28dp</dimen>
    <dimen name="content_max_width">560dp</dimen>
    <dimen name="card_margin_h">20dp</dimen>
    <dimen name="card_margin_v">10dp</dimen>
    <dimen name="card_padding">20dp</dimen>
    <dimen name="card_padding_compact">16dp</dimen>
    <dimen name="card_radius_lg">24dp</dimen>
    <dimen name="card_radius_md">20dp</dimen>
    <dimen name="card_radius_sm">16dp</dimen>

    <dimen name="header_height">64dp</dimen>
    <dimen name="header_min_height">68dp</dimen>
    <dimen name="header_padding_h">18dp</dimen>
    <dimen name="header_btn_size">48dp</dimen>
    <dimen name="header_btn_padding">12dp</dimen>
    <dimen name="header_action_btn_size">40dp</dimen>
    <dimen name="header_action_btn_pad">8dp</dimen>

    <dimen name="bottom_nav_margin_h">16dp</dimen>
    <dimen name="bottom_nav_margin_b">12dp</dimen>
    <dimen name="bottom_nav_radius">24dp</dimen>
    <dimen name="bottom_nav_icon_size">24dp</dimen>
    <dimen name="bottom_nav_min_height">68dp</dimen>

    <dimen name="drawer_width">312dp</dimen>
    <dimen name="drawer_logo_size">68dp</dimen>
    <dimen name="drawer_item_h_pad">18dp</dimen>
    <dimen name="drawer_item_icon_pad">14dp</dimen>

    <dimen name="icon_box_lg">54dp</dimen>
    <dimen name="icon_box_md">44dp</dimen>
    <dimen name="icon_box_sm">38dp</dimen>
    <dimen name="icon_box_xs">34dp</dimen>
    <dimen name="action_btn_size">38dp</dimen>
    <dimen name="action_btn_pad">8dp</dimen>

    <dimen name="btn_height_lg">64dp</dimen>
    <dimen name="btn_height_md">54dp</dimen>
    <dimen name="btn_height_sm">42dp</dimen>
    <dimen name="input_height">64dp</dimen>

    <dimen name="splash_logo_size">164dp</dimen>
    <dimen name="splash_logo_pad">28dp</dimen>
    <dimen name="welcome_logo_size">144dp</dimen>
    <dimen name="welcome_logo_pad">24dp</dimen>
    <dimen name="welcome_logo_margin_top">96dp</dimen>
    <dimen name="welcome_card_min_height">72dp</dimen>

    <dimen name="home_watermark_size">116dp</dimen>
    <dimen name="prayer_row_min_height">60dp</dimen>
    <dimen name="tool_card_min_height">132dp</dimen>
    <dimen name="tool_card_icon_size">54dp</dimen>
    <dimen name="tool_card_icon_pad">13dp</dimen>

    <dimen name="qibla_compass_max_size">280dp</dimen>
    <dimen name="zikir_circle_max_size">224dp</dimen>
    <dimen name="zikir_header_bg_min_height">260dp</dimen>

    <dimen name="posture_card_width">124dp</dimen>
    <dimen name="posture_img_size">100dp</dimen>
    <dimen name="namaz_detail_img_size">140dp</dimen>

    <dimen name="about_logo_size">78dp</dimen>
    <dimen name="about_partner_height">110dp</dimen>
    <dimen name="surah_badge_size">46dp</dimen>
    <dimen name="esma_badge_size">42dp</dimen>

    <dimen name="text_display_xl">44sp</dimen>
    <dimen name="text_display_lg">34sp</dimen>
    <dimen name="text_zikir_counter">74sp</dimen>
    <dimen name="text_prayer_hero">28sp</dimen>
    <dimen name="text_countdown">20sp</dimen>
    <dimen name="text_toolbar_title">20sp</dimen>
    <dimen name="text_header_title">19sp</dimen>
    <dimen name="text_title_lg">19sp</dimen>
    <dimen name="text_title_md">16sp</dimen>
    <dimen name="text_body_md">15sp</dimen>
    <dimen name="text_body_sm">13sp</dimen>
    <dimen name="text_caption">12sp</dimen>
    <dimen name="text_micro">11sp</dimen>
    <dimen name="text_arabic_lg">24sp</dimen>
    <dimen name="text_arabic_md">21sp</dimen>
</resources>
```

### 2.4 `app/src/main/res/values-sw600dp/dimens.xml` (Tablet & Katlanabilir `600dp+`)
```xml
<?xml version="1.0" encoding="utf-8"?>
<resources>
    <dimen name="screen_padding_h">28dp</dimen>
    <dimen name="screen_padding_v">18dp</dimen>
    <dimen name="screen_bottom_pad">32dp</dimen>
    <dimen name="content_max_width">640dp</dimen>
    <dimen name="card_margin_h">24dp</dimen>
    <dimen name="card_margin_v">12dp</dimen>
    <dimen name="card_padding">24dp</dimen>
    <dimen name="card_padding_compact">18dp</dimen>
    <dimen name="card_radius_lg">26dp</dimen>
    <dimen name="card_radius_md">22dp</dimen>
    <dimen name="card_radius_sm">18dp</dimen>

    <dimen name="header_height">68dp</dimen>
    <dimen name="header_min_height">72dp</dimen>
    <dimen name="header_padding_h">24dp</dimen>
    <dimen name="header_btn_size">48dp</dimen>
    <dimen name="header_btn_padding">12dp</dimen>
    <dimen name="header_action_btn_size">44dp</dimen>
    <dimen name="header_action_btn_pad">10dp</dimen>

    <dimen name="bottom_nav_margin_h">48dp</dimen>
    <dimen name="bottom_nav_margin_b">16dp</dimen>
    <dimen name="bottom_nav_radius">28dp</dimen>
    <dimen name="bottom_nav_icon_size">26dp</dimen>
    <dimen name="bottom_nav_min_height">74dp</dimen>

    <dimen name="drawer_width">340dp</dimen>
    <dimen name="drawer_logo_size">76dp</dimen>
    <dimen name="drawer_item_h_pad">20dp</dimen>
    <dimen name="drawer_item_icon_pad">16dp</dimen>

    <dimen name="icon_box_lg">60dp</dimen>
    <dimen name="icon_box_md">48dp</dimen>
    <dimen name="icon_box_sm">42dp</dimen>
    <dimen name="icon_box_xs">36dp</dimen>
    <dimen name="action_btn_size">42dp</dimen>
    <dimen name="action_btn_pad">9dp</dimen>

    <dimen name="btn_height_lg">68dp</dimen>
    <dimen name="btn_height_md">58dp</dimen>
    <dimen name="btn_height_sm">46dp</dimen>
    <dimen name="input_height">68dp</dimen>

    <dimen name="splash_logo_size">196dp</dimen>
    <dimen name="splash_logo_pad">32dp</dimen>
    <dimen name="welcome_logo_size">168dp</dimen>
    <dimen name="welcome_logo_pad">28dp</dimen>
    <dimen name="welcome_logo_margin_top">112dp</dimen>
    <dimen name="welcome_card_min_height">76dp</dimen>

    <dimen name="home_watermark_size">136dp</dimen>
    <dimen name="prayer_row_min_height">66dp</dimen>
    <dimen name="tool_card_min_height">148dp</dimen>
    <dimen name="tool_card_icon_size">60dp</dimen>
    <dimen name="tool_card_icon_pad">14dp</dimen>

    <dimen name="qibla_compass_max_size">340dp</dimen>
    <dimen name="zikir_circle_max_size">264dp</dimen>
    <dimen name="zikir_header_bg_min_height">300dp</dimen>

    <dimen name="posture_card_width">140dp</dimen>
    <dimen name="posture_img_size">116dp</dimen>
    <dimen name="namaz_detail_img_size">160dp</dimen>

    <dimen name="about_logo_size">92dp</dimen>
    <dimen name="about_partner_height">132dp</dimen>
    <dimen name="surah_badge_size">50dp</dimen>
    <dimen name="esma_badge_size">46dp</dimen>

    <dimen name="text_display_xl">48sp</dimen>
    <dimen name="text_display_lg">38sp</dimen>
    <dimen name="text_zikir_counter">84sp</dimen>
    <dimen name="text_prayer_hero">32sp</dimen>
    <dimen name="text_countdown">24sp</dimen>
    <dimen name="text_toolbar_title">22sp</dimen>
    <dimen name="text_header_title">21sp</dimen>
    <dimen name="text_title_lg">21sp</dimen>
    <dimen name="text_title_md">17sp</dimen>
    <dimen name="text_body_md">16sp</dimen>
    <dimen name="text_body_sm">14sp</dimen>
    <dimen name="text_caption">13sp</dimen>
    <dimen name="text_micro">12sp</dimen>
    <dimen name="text_arabic_lg">26sp</dimen>
    <dimen name="text_arabic_md">23sp</dimen>
</resources>
```

---

## 3. Adım 2: Ana Kabuk, Barlar, Splash & Karşılama Sayfaları

### 3.1 `app/src/main/res/layout/activity_dashboard.xml`
> **Yapılan İyileştirmeler:**  
> - Üst `toolbar` ve alt `bottom_navigation_container` artık ekran boyutuna göre ölçekleniyor (`@dimen/bottom_nav_*`).  
> - Tabletlerde (`sw600dp`) alt bar çok uzamaması için `app:layout_constraintWidth_max="@dimen/content_max_width"` eklendi.  
> - Yan çekmece (`drawer_container`) genişliği sabit `304dp` yerine `@dimen/drawer_width` (`264dp` → `340dp`) yapıldı; böylece küçük telefonlarda ekranın tamamını kapatmaz.

```xml
<?xml version="1.0" encoding="utf-8"?>
<androidx.drawerlayout.widget.DrawerLayout xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:app="http://schemas.android.com/apk/res-auto"
    xmlns:tools="http://schemas.android.com/tools"
    android:id="@+id/drawer_layout"
    android:layout_width="match_parent"
    android:layout_height="match_parent"
    android:fitsSystemWindows="true"
    tools:context=".Dashboard">

    <androidx.constraintlayout.widget.ConstraintLayout
        android:id="@+id/main_content"
        android:layout_width="match_parent"
        android:layout_height="match_parent"
        android:background="?attr/colorSurface">

        <com.google.android.material.appbar.AppBarLayout
            android:id="@+id/app_bar"
            android:layout_width="0dp"
            android:layout_height="wrap_content"
            android:background="@android:color/transparent"
            android:visibility="visible"
            app:elevation="0dp"
            app:layout_constraintEnd_toEndOf="parent"
            app:layout_constraintStart_toStartOf="parent"
            app:layout_constraintTop_toTopOf="parent">

            <com.google.android.material.appbar.MaterialToolbar
                android:id="@+id/toolbar"
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:minHeight="?attr/actionBarSize"
                app:navigationIcon="@drawable/ic_menu"
                app:navigationIconTint="?attr/colorPrimary">

                <LinearLayout
                    android:layout_width="wrap_content"
                    android:layout_height="wrap_content"
                    android:layout_gravity="center"
                    android:orientation="horizontal">

                    <TextView
                        android:layout_width="wrap_content"
                        android:layout_height="wrap_content"
                        android:text="@string/app_name_part1"
                        android:textColor="?attr/colorPrimary"
                        android:textSize="@dimen/text_toolbar_title"
                        android:textStyle="bold" />

                    <TextView
                        android:layout_width="wrap_content"
                        android:layout_height="wrap_content"
                        android:text="@string/app_name_part2"
                        android:textColor="@color/secondary"
                        android:textSize="@dimen/text_toolbar_title"
                        android:textStyle="bold" />
                </LinearLayout>
            </com.google.android.material.appbar.MaterialToolbar>
        </com.google.android.material.appbar.AppBarLayout>

        <!-- Main Content Area -->
        <FrameLayout
            android:id="@+id/fragment_container"
            android:layout_width="0dp"
            android:layout_height="0dp"
            app:layout_constraintBottom_toTopOf="@id/ad_banner_wrapper"
            app:layout_constraintEnd_toEndOf="parent"
            app:layout_constraintStart_toStartOf="parent"
            app:layout_constraintTop_toBottomOf="@id/app_bar" />

        <!-- Clearly Separated & Labeled Banner Ad Container (Families Policy) -->
        <LinearLayout
            android:id="@+id/ad_banner_wrapper"
            android:layout_width="0dp"
            android:layout_height="wrap_content"
            android:layout_marginTop="4dp"
            android:layout_marginBottom="4dp"
            android:background="?attr/colorSurfaceContainer"
            android:orientation="vertical"
            android:visibility="gone"
            app:layout_constraintBottom_toTopOf="@id/bottom_navigation_container"
            app:layout_constraintEnd_toEndOf="parent"
            app:layout_constraintStart_toStartOf="parent">

            <View
                android:layout_width="match_parent"
                android:layout_height="1dp"
                android:background="@color/card_stroke" />

            <TextView
                android:id="@+id/txt_ad_label"
                android:layout_width="wrap_content"
                android:layout_height="wrap_content"
                android:layout_gravity="center_horizontal"
                android:paddingTop="3dp"
                android:paddingBottom="2dp"
                android:text="@string/ad_label"
                android:textAllCaps="true"
                android:textColor="?attr/colorOnSurfaceVariant"
                android:textSize="@dimen/text_micro"
                android:textStyle="bold" />

            <FrameLayout
                android:id="@+id/ad_banner_container"
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:paddingBottom="4dp" />

            <View
                android:layout_width="match_parent"
                android:layout_height="1dp"
                android:background="@color/card_stroke" />
        </LinearLayout>

        <!-- Bottom Navigation with rounded card style -->
        <com.google.android.material.card.MaterialCardView
            android:id="@+id/bottom_navigation_container"
            android:layout_width="0dp"
            android:layout_height="wrap_content"
            android:layout_marginHorizontal="@dimen/bottom_nav_margin_h"
            android:layout_marginTop="4dp"
            android:layout_marginBottom="@dimen/bottom_nav_margin_b"
            app:cardBackgroundColor="?attr/colorSurfaceContainer"
            app:cardCornerRadius="@dimen/bottom_nav_radius"
            app:cardElevation="6dp"
            app:layout_constraintBottom_toBottomOf="parent"
            app:layout_constraintEnd_toEndOf="parent"
            app:layout_constraintStart_toStartOf="parent"
            app:layout_constraintWidth_max="@dimen/content_max_width"
            app:strokeColor="@color/card_stroke"
            app:strokeWidth="1dp">

            <com.google.android.material.bottomnavigation.BottomNavigationView
                android:id="@+id/bottom_navigation"
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:minHeight="@dimen/bottom_nav_min_height"
                android:background="@android:color/transparent"
                app:elevation="0dp"
                app:itemActiveIndicatorStyle="@style/HilalimNavActiveIndicator"
                app:itemIconSize="@dimen/bottom_nav_icon_size"
                app:itemIconTint="@color/bottom_nav_selector"
                app:itemRippleColor="@color/selected_lang_bg"
                app:itemTextColor="@color/bottom_nav_selector"
                app:labelVisibilityMode="labeled"
                app:menu="@menu/bottom_nav_menu" />
        </com.google.android.material.card.MaterialCardView>

    </androidx.constraintlayout.widget.ConstraintLayout>

    <!-- Side Navigation Drawer with Pinned Footer -->
    <LinearLayout
        android:id="@+id/drawer_container"
        android:layout_width="@dimen/drawer_width"
        android:layout_height="match_parent"
        android:layout_gravity="start"
        android:background="?attr/colorSurface"
        android:orientation="vertical">

        <com.google.android.material.navigation.NavigationView
            android:id="@+id/nav_view"
            android:layout_width="match_parent"
            android:layout_height="0dp"
            android:layout_weight="1"
            android:background="@android:color/transparent"
            app:elevation="0dp"
            app:headerLayout="@layout/nav_header_dashboard"
            app:itemBackground="@drawable/bg_drawer_item"
            app:itemHorizontalPadding="@dimen/drawer_item_h_pad"
            app:itemIconPadding="@dimen/drawer_item_icon_pad"
            app:itemIconTint="@color/bottom_nav_selector"
            app:itemTextColor="@color/bottom_nav_selector"
            app:menu="@menu/drawer_menu" />

        <View
            android:layout_width="match_parent"
            android:layout_height="1dp"
            android:background="@color/card_stroke" />

        <LinearLayout
            android:id="@+id/drawer_footer"
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:gravity="center"
            android:orientation="vertical"
            android:paddingHorizontal="@dimen/screen_padding_h"
            android:paddingVertical="@dimen/card_padding_compact">

            <TextView
                android:id="@+id/txt_drawer_copyright"
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:gravity="center"
                android:lineSpacingExtra="2dp"
                android:text="@string/drawer_copyright"
                android:textColor="?attr/colorOnSurfaceVariant"
                android:textSize="@dimen/text_micro" />

            <TextView
                android:id="@+id/txt_drawer_version"
                android:layout_width="wrap_content"
                android:layout_height="wrap_content"
                android:layout_marginTop="4dp"
                android:textColor="@color/secondary"
                android:textSize="@dimen/text_micro"
                android:textStyle="bold" />
        </LinearLayout>
    </LinearLayout>

</androidx.drawerlayout.widget.DrawerLayout>
```

### 3.2 `app/src/main/res/layout/nav_header_dashboard.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<LinearLayout xmlns:android="http://schemas.android.com/apk/res/android"
    android:layout_width="match_parent"
    android:layout_height="wrap_content"
    android:background="@drawable/bg_drawer_header"
    android:gravity="bottom"
    android:orientation="vertical"
    android:paddingHorizontal="@dimen/card_padding"
    android:paddingTop="@dimen/card_padding"
    android:paddingBottom="@dimen/card_padding"
    android:theme="@style/ThemeOverlay.AppCompat.Dark">

    <ImageView
        android:id="@+id/imageView"
        android:layout_width="@dimen/drawer_logo_size"
        android:layout_height="@dimen/drawer_logo_size"
        android:background="@drawable/bg_hero_icon"
        android:contentDescription="@string/logo_desc"
        android:padding="@dimen/card_padding_compact"
        android:src="@drawable/ic_logo" />

    <TextView
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:layout_marginTop="12dp"
        android:text="@string/app_name"
        android:textColor="@color/white"
        android:textSize="@dimen/text_title_lg"
        android:textStyle="bold" />

    <TextView
        android:id="@+id/textView"
        android:layout_width="wrap_content"
        android:layout_height="wrap_content"
        android:layout_marginTop="3dp"
        android:letterSpacing="0.06"
        android:text="@string/slogan"
        android:textColor="@color/gold"
        android:textSize="@dimen/text_micro"
        android:textStyle="bold" />

</LinearLayout>
```

### 3.3 `app/src/main/res/layout/activity_main.xml` (Splash Ekranı)
```xml
<?xml version="1.0" encoding="utf-8"?>
<androidx.constraintlayout.widget.ConstraintLayout xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:app="http://schemas.android.com/apk/res-auto"
    xmlns:tools="http://schemas.android.com/tools"
    android:id="@+id/main"
    android:layout_width="match_parent"
    android:layout_height="match_parent"
    android:background="?attr/colorSurface"
    android:paddingHorizontal="@dimen/screen_padding_h"
    tools:context=".MainActivity">

    <com.google.android.material.card.MaterialCardView
        android:id="@+id/logo_card"
        android:layout_width="@dimen/splash_logo_size"
        android:layout_height="@dimen/splash_logo_size"
        app:cardBackgroundColor="?attr/colorSurfaceContainer"
        app:cardCornerRadius="@dimen/card_radius_lg"
        app:cardElevation="12dp"
        app:layout_constraintBottom_toTopOf="@id/splash_title"
        app:layout_constraintEnd_toEndOf="parent"
        app:layout_constraintStart_toStartOf="parent"
        app:layout_constraintTop_toTopOf="parent"
        app:layout_constraintVertical_chainStyle="packed"
        app:strokeWidth="0dp">

        <ImageView
            android:id="@+id/logo"
            android:layout_width="match_parent"
            android:layout_height="match_parent"
            android:contentDescription="@string/logo_desc"
            android:padding="@dimen/splash_logo_pad"
            android:src="@drawable/ic_logo" />
    </com.google.android.material.card.MaterialCardView>

    <TextView
        android:id="@+id/splash_title"
        android:layout_width="wrap_content"
        android:layout_height="wrap_content"
        android:layout_marginTop="24dp"
        android:fontFamily="serif"
        android:gravity="center"
        android:text="@string/splash_title"
        android:textColor="?attr/colorPrimary"
        android:textSize="@dimen/text_display_lg"
        android:textStyle="bold"
        app:layout_constraintBottom_toTopOf="@id/loading_progress"
        app:layout_constraintEnd_toEndOf="parent"
        app:layout_constraintStart_toStartOf="parent"
        app:layout_constraintTop_toBottomOf="@id/logo_card" />

    <ProgressBar
        android:id="@+id/loading_progress"
        style="?android:attr/progressBarStyle"
        android:layout_width="@dimen/icon_box_lg"
        android:layout_height="@dimen/icon_box_lg"
        android:layout_marginTop="20dp"
        android:indeterminateTint="?attr/colorSecondary"
        app:layout_constraintBottom_toTopOf="@id/copyright"
        app:layout_constraintEnd_toEndOf="parent"
        app:layout_constraintStart_toStartOf="parent"
        app:layout_constraintTop_toBottomOf="@id/splash_title" />

    <TextView
        android:id="@+id/copyright"
        android:layout_width="wrap_content"
        android:layout_height="wrap_content"
        android:layout_marginBottom="@dimen/screen_bottom_pad"
        android:alpha="0.6"
        android:gravity="center"
        android:letterSpacing="0.05"
        android:text="@string/copyright_text"
        android:textColor="?attr/colorOnSurfaceVariant"
        android:textSize="@dimen/text_micro"
        android:textStyle="bold"
        app:layout_constraintBottom_toBottomOf="parent"
        app:layout_constraintEnd_toEndOf="parent"
        app:layout_constraintStart_toStartOf="parent" />

</androidx.constraintlayout.widget.ConstraintLayout>
```

### 3.4 `app/src/main/res/layout/activity_welcome.xml` (+ `WelcomeActivity.java` Güncellemesi)
> **Kritik Düzeltme:** `step_greeting` artık `NestedScrollView` (`fillViewport="true"`) içinde; böylece kısa ekranlı telefonlarda logo ve `btn_start` asla üst üste binmez. Tabletlerde ise içerik `content_max_width` ile ortalanır.

```xml
<?xml version="1.0" encoding="utf-8"?>
<androidx.constraintlayout.widget.ConstraintLayout xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:app="http://schemas.android.com/apk/res-auto"
    xmlns:tools="http://schemas.android.com/tools"
    android:id="@+id/main"
    android:layout_width="match_parent"
    android:layout_height="match_parent"
    android:background="?attr/colorSurface">

    <!-- Step 1: Greeting / Landing Screen (Scrollable on small devices) -->
    <androidx.core.widget.NestedScrollView
        android:id="@+id/step_greeting"
        android:layout_width="match_parent"
        android:layout_height="match_parent"
        android:fillViewport="true"
        android:visibility="visible">

        <androidx.constraintlayout.widget.ConstraintLayout
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:paddingHorizontal="@dimen/screen_padding_h"
            android:paddingBottom="@dimen/screen_bottom_pad">

            <com.google.android.material.card.MaterialCardView
                android:id="@+id/logo_card"
                android:layout_width="@dimen/welcome_logo_size"
                android:layout_height="@dimen/welcome_logo_size"
                android:layout_marginTop="@dimen/welcome_logo_margin_top"
                app:cardBackgroundColor="?attr/colorSurfaceContainer"
                app:cardCornerRadius="@dimen/card_radius_lg"
                app:cardElevation="12dp"
                app:layout_constraintEnd_toEndOf="parent"
                app:layout_constraintStart_toStartOf="parent"
                app:layout_constraintTop_toTopOf="parent"
                app:strokeWidth="0dp">

                <ImageView
                    android:id="@+id/welcome_logo"
                    android:layout_width="match_parent"
                    android:layout_height="match_parent"
                    android:contentDescription="@string/logo_desc"
                    android:padding="@dimen/welcome_logo_pad"
                    android:src="@drawable/ic_logo" />
            </com.google.android.material.card.MaterialCardView>

            <TextView
                android:id="@+id/tv_greeting_animated"
                android:layout_width="0dp"
                android:layout_height="wrap_content"
                android:layout_marginTop="24dp"
                android:fontFamily="serif"
                android:gravity="center"
                android:lineSpacingExtra="4dp"
                android:text="@string/welcome_greeting"
                android:textColor="?attr/colorPrimary"
                android:textSize="@dimen/text_display_xl"
                android:textStyle="bold"
                app:layout_constraintEnd_toEndOf="parent"
                app:layout_constraintStart_toStartOf="parent"
                app:layout_constraintTop_toBottomOf="@id/logo_card"
                app:layout_constraintWidth_max="@dimen/content_max_width" />

            <TextView
                android:id="@+id/tv_subtitle"
                android:layout_width="0dp"
                android:layout_height="wrap_content"
                android:layout_marginTop="12dp"
                android:layout_marginBottom="24dp"
                android:alpha="0.7"
                android:gravity="center"
                android:text="@string/welcome_subtitle"
                android:textColor="?attr/colorOnSurfaceVariant"
                android:textSize="@dimen/text_title_lg"
                app:layout_constraintBottom_toTopOf="@id/btn_start"
                app:layout_constraintEnd_toEndOf="parent"
                app:layout_constraintStart_toStartOf="parent"
                app:layout_constraintTop_toBottomOf="@id/tv_greeting_animated"
                app:layout_constraintVertical_bias="0.0"
                app:layout_constraintWidth_max="@dimen/content_max_width" />

            <com.google.android.material.button.MaterialButton
                android:id="@+id/btn_start"
                android:layout_width="0dp"
                android:layout_height="wrap_content"
                android:layout_marginHorizontal="@dimen/card_margin_h"
                android:layout_marginBottom="16dp"
                android:backgroundTint="?attr/colorPrimaryContainer"
                android:minHeight="@dimen/btn_height_lg"
                android:text="@string/btn_start"
                android:textAllCaps="false"
                android:textColor="?attr/colorOnPrimaryContainer"
                android:textSize="@dimen/text_title_lg"
                android:textStyle="bold"
                app:cornerRadius="36dp"
                app:icon="@drawable/ic_next"
                app:iconGravity="textEnd"
                app:iconPadding="12dp"
                app:layout_constraintBottom_toBottomOf="parent"
                app:layout_constraintEnd_toEndOf="parent"
                app:layout_constraintStart_toStartOf="parent"
                app:layout_constraintWidth_max="@dimen/content_max_width" />

        </androidx.constraintlayout.widget.ConstraintLayout>
    </androidx.core.widget.NestedScrollView>

    <!-- Step 2 & 3: Language & Location Selection inside ScrollView -->
    <androidx.core.widget.NestedScrollView
        android:id="@+id/onboarding_scroll"
        android:layout_width="match_parent"
        android:layout_height="match_parent"
        android:fillViewport="true"
        android:visibility="gone">

        <FrameLayout
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:padding="@dimen/card_padding">

            <!-- Step 2: Language Selection -->
            <LinearLayout
                android:id="@+id/step_language"
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:layout_gravity="center_horizontal"
                android:layout_marginTop="16dp"
                android:gravity="center"
                android:orientation="vertical"
                android:visibility="gone">

                <TextView
                    android:layout_width="wrap_content"
                    android:layout_height="wrap_content"
                    android:fontFamily="serif"
                    android:gravity="center"
                    android:text="@string/select_language"
                    android:textColor="?attr/colorPrimary"
                    android:textSize="@dimen/text_display_lg"
                    android:textStyle="bold" />

                <TextView
                    android:layout_width="wrap_content"
                    android:layout_height="wrap_content"
                    android:layout_marginTop="4dp"
                    android:gravity="center"
                    android:text="@string/select_language_en"
                    android:textColor="?attr/colorOnSurface"
                    android:textSize="@dimen/text_title_lg" />

                <TextView
                    android:layout_width="wrap_content"
                    android:layout_height="wrap_content"
                    android:layout_marginHorizontal="@dimen/screen_padding_h"
                    android:layout_marginTop="12dp"
                    android:gravity="center"
                    android:text="@string/select_language_desc"
                    android:textColor="?attr/colorOnSurfaceVariant"
                    android:textSize="@dimen/text_body_md" />

                <LinearLayout
                    android:layout_width="match_parent"
                    android:layout_height="wrap_content"
                    android:layout_marginTop="24dp"
                    android:orientation="vertical">

                    <!-- TR -->
                    <com.google.android.material.card.MaterialCardView
                        android:id="@+id/card_tr"
                        android:layout_width="match_parent"
                        android:layout_height="wrap_content"
                        android:layout_marginBottom="10dp"
                        android:minHeight="@dimen/welcome_card_min_height"
                        app:cardCornerRadius="@dimen/card_radius_md"
                        app:cardElevation="0dp"
                        app:strokeColor="?attr/colorOutlineVariant"
                        app:strokeWidth="1dp">
                        <RelativeLayout
                            android:layout_width="match_parent"
                            android:layout_height="wrap_content"
                            android:minHeight="@dimen/welcome_card_min_height"
                            android:paddingHorizontal="@dimen/card_padding">
                            <TextView
                                android:layout_width="wrap_content"
                                android:layout_height="wrap_content"
                                android:layout_alignParentStart="true"
                                android:layout_centerVertical="true"
                                android:layout_toStartOf="@id/radio_tr"
                                android:text="@string/lang_tr"
                                android:textColor="?attr/colorOnSurface"
                                android:textSize="@dimen/text_title_md" />
                            <RadioButton
                                android:id="@+id/radio_tr"
                                android:layout_width="wrap_content"
                                android:layout_height="wrap_content"
                                android:layout_alignParentEnd="true"
                                android:layout_centerVertical="true"
                                android:clickable="false" />
                        </RelativeLayout>
                    </com.google.android.material.card.MaterialCardView>

                    <!-- EN -->
                    <com.google.android.material.card.MaterialCardView
                        android:id="@+id/card_en"
                        android:layout_width="match_parent"
                        android:layout_height="wrap_content"
                        android:layout_marginBottom="10dp"
                        android:minHeight="@dimen/welcome_card_min_height"
                        app:cardCornerRadius="@dimen/card_radius_md"
                        app:cardElevation="0dp"
                        app:strokeColor="?attr/colorOutlineVariant"
                        app:strokeWidth="1dp">
                        <RelativeLayout
                            android:layout_width="match_parent"
                            android:layout_height="wrap_content"
                            android:minHeight="@dimen/welcome_card_min_height"
                            android:paddingHorizontal="@dimen/card_padding">
                            <TextView
                                android:layout_width="wrap_content"
                                android:layout_height="wrap_content"
                                android:layout_alignParentStart="true"
                                android:layout_centerVertical="true"
                                android:layout_toStartOf="@id/radio_en"
                                android:text="@string/lang_en"
                                android:textColor="?attr/colorOnSurface"
                                android:textSize="@dimen/text_title_md" />
                            <RadioButton
                                android:id="@+id/radio_en"
                                android:layout_width="wrap_content"
                                android:layout_height="wrap_content"
                                android:layout_alignParentEnd="true"
                                android:layout_centerVertical="true"
                                android:clickable="false" />
                        </RelativeLayout>
                    </com.google.android.material.card.MaterialCardView>

                    <!-- DE -->
                    <com.google.android.material.card.MaterialCardView
                        android:id="@+id/card_de"
                        android:layout_width="match_parent"
                        android:layout_height="wrap_content"
                        android:layout_marginBottom="10dp"
                        android:minHeight="@dimen/welcome_card_min_height"
                        app:cardCornerRadius="@dimen/card_radius_md"
                        app:cardElevation="0dp"
                        app:strokeColor="?attr/colorOutlineVariant"
                        app:strokeWidth="1dp">
                        <RelativeLayout
                            android:layout_width="match_parent"
                            android:layout_height="wrap_content"
                            android:minHeight="@dimen/welcome_card_min_height"
                            android:paddingHorizontal="@dimen/card_padding">
                            <TextView
                                android:layout_width="wrap_content"
                                android:layout_height="wrap_content"
                                android:layout_alignParentStart="true"
                                android:layout_centerVertical="true"
                                android:layout_toStartOf="@id/radio_de"
                                android:text="@string/lang_de"
                                android:textColor="?attr/colorOnSurface"
                                android:textSize="@dimen/text_title_md" />
                            <RadioButton
                                android:id="@+id/radio_de"
                                android:layout_width="wrap_content"
                                android:layout_height="wrap_content"
                                android:layout_alignParentEnd="true"
                                android:layout_centerVertical="true"
                                android:clickable="false" />
                        </RelativeLayout>
                    </com.google.android.material.card.MaterialCardView>

                    <!-- AR -->
                    <com.google.android.material.card.MaterialCardView
                        android:id="@+id/card_ar"
                        android:layout_width="match_parent"
                        android:layout_height="wrap_content"
                        android:layout_marginBottom="10dp"
                        android:minHeight="@dimen/welcome_card_min_height"
                        app:cardCornerRadius="@dimen/card_radius_md"
                        app:cardElevation="0dp"
                        app:strokeColor="?attr/colorOutlineVariant"
                        app:strokeWidth="1dp">
                        <RelativeLayout
                            android:layout_width="match_parent"
                            android:layout_height="wrap_content"
                            android:minHeight="@dimen/welcome_card_min_height"
                            android:paddingHorizontal="@dimen/card_padding">
                            <TextView
                                android:layout_width="wrap_content"
                                android:layout_height="wrap_content"
                                android:layout_alignParentEnd="true"
                                android:layout_centerVertical="true"
                                android:layout_toEndOf="@id/radio_ar"
                                android:gravity="end"
                                android:text="@string/lang_ar"
                                android:textColor="?attr/colorOnSurface"
                                android:textSize="@dimen/text_title_md" />
                            <RadioButton
                                android:id="@+id/radio_ar"
                                android:layout_width="wrap_content"
                                android:layout_height="wrap_content"
                                android:layout_alignParentStart="true"
                                android:layout_centerVertical="true"
                                android:clickable="false" />
                        </RelativeLayout>
                    </com.google.android.material.card.MaterialCardView>

                </LinearLayout>

                <com.google.android.material.button.MaterialButton
                    android:id="@+id/btn_lang_continue"
                    android:layout_width="match_parent"
                    android:layout_height="wrap_content"
                    android:layout_marginTop="20dp"
                    android:backgroundTint="?attr/colorPrimary"
                    android:minHeight="@dimen/btn_height_lg"
                    android:text="@string/btn_continue"
                    android:textAllCaps="false"
                    android:textColor="?attr/colorOnPrimary"
                    android:textStyle="bold"
                    app:cornerRadius="@dimen/card_radius_md"
                    app:icon="@drawable/ic_next"
                    app:iconGravity="textEnd" />

            </LinearLayout>

            <!-- Step 3: Location Selection -->
            <LinearLayout
                android:id="@+id/step_location"
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:layout_marginTop="16dp"
                android:gravity="center"
                android:orientation="vertical"
                android:visibility="gone">

                <TextView
                    android:layout_width="wrap_content"
                    android:layout_height="wrap_content"
                    android:fontFamily="serif"
                    android:gravity="center"
                    android:text="@string/select_location"
                    android:textColor="?attr/colorPrimary"
                    android:textSize="@dimen/text_display_lg"
                    android:textStyle="bold" />

                <TextView
                    android:layout_width="wrap_content"
                    android:layout_height="wrap_content"
                    android:layout_marginHorizontal="@dimen/screen_padding_h"
                    android:layout_marginTop="10dp"
                    android:gravity="center"
                    android:text="@string/welcome_desc"
                    android:textColor="?attr/colorOnSurfaceVariant"
                    android:textSize="@dimen/text_body_md" />

                <com.google.android.material.button.MaterialButton
                    android:id="@+id/btn_auto_location"
                    style="@style/Widget.Material3.Button.OutlinedButton"
                    android:layout_width="match_parent"
                    android:layout_height="wrap_content"
                    android:layout_marginTop="24dp"
                    android:minHeight="@dimen/btn_height_lg"
                    android:text="@string/auto_location"
                    android:textAllCaps="false"
                    android:textColor="?attr/colorSecondary"
                    app:cornerRadius="@dimen/card_radius_md"
                    app:icon="@drawable/ic_explore_24"
                    app:iconGravity="textStart"
                    app:iconTint="?attr/colorSecondary"
                    app:strokeColor="?attr/colorSecondary"
                    app:strokeWidth="1dp" />

                <LinearLayout
                    android:layout_width="match_parent"
                    android:layout_height="wrap_content"
                    android:layout_marginVertical="18dp"
                    android:gravity="center"
                    android:orientation="horizontal">

                    <com.google.android.material.divider.MaterialDivider
                        android:layout_width="0dp"
                        android:layout_height="wrap_content"
                        android:layout_weight="1"
                        app:dividerColor="?attr/colorOutlineVariant" />

                    <TextView
                        android:layout_width="wrap_content"
                        android:layout_height="wrap_content"
                        android:layout_marginHorizontal="14dp"
                        android:text="@string/or"
                        android:textAllCaps="true"
                        android:textColor="?attr/colorOutline"
                        android:textSize="@dimen/text_micro"
                        android:textStyle="bold" />

                    <com.google.android.material.divider.MaterialDivider
                        android:layout_width="0dp"
                        android:layout_height="wrap_content"
                        android:layout_weight="1"
                        app:dividerColor="?attr/colorOutlineVariant" />
                </LinearLayout>

                <com.google.android.material.textfield.TextInputLayout
                    style="@style/Widget.Material3.TextInputLayout.OutlinedBox.ExposedDropdownMenu"
                    android:layout_width="match_parent"
                    android:layout_height="wrap_content"
                    app:boxCornerRadiusBottomEnd="@dimen/card_radius_md"
                    app:boxCornerRadiusBottomStart="@dimen/card_radius_md"
                    app:boxCornerRadiusTopEnd="@dimen/card_radius_md"
                    app:boxCornerRadiusTopStart="@dimen/card_radius_md"
                    app:boxStrokeColor="?attr/colorOutlineVariant"
                    app:endIconTint="?attr/colorSecondary"
                    app:hintEnabled="false"
                    app:startIconDrawable="@drawable/ic_search_rounded"
                    app:startIconTint="?attr/colorSecondary">

                    <AutoCompleteTextView
                        android:id="@+id/spinner_city"
                        android:layout_width="match_parent"
                        android:layout_height="wrap_content"
                        android:hint="@string/search_city"
                        android:inputType="none"
                        android:minHeight="@dimen/input_height"
                        android:paddingVertical="14dp" />
                </com.google.android.material.textfield.TextInputLayout>

                <com.google.android.material.textfield.TextInputLayout
                    android:id="@+id/input_district_container"
                    style="@style/Widget.Material3.TextInputLayout.OutlinedBox.ExposedDropdownMenu"
                    android:layout_width="match_parent"
                    android:layout_height="wrap_content"
                    android:layout_marginTop="12dp"
                    android:visibility="gone"
                    app:boxCornerRadiusBottomEnd="@dimen/card_radius_md"
                    app:boxCornerRadiusBottomStart="@dimen/card_radius_md"
                    app:boxCornerRadiusTopEnd="@dimen/card_radius_md"
                    app:boxCornerRadiusTopStart="@dimen/card_radius_md">

                    <AutoCompleteTextView
                        android:id="@+id/spinner_district"
                        android:layout_width="match_parent"
                        android:layout_height="wrap_content"
                        android:hint="@string/select_district"
                        android:inputType="none"
                        android:minHeight="@dimen/input_height" />
                </com.google.android.material.textfield.TextInputLayout>

                <LinearLayout
                    android:layout_width="match_parent"
                    android:layout_height="wrap_content"
                    android:layout_marginHorizontal="@dimen/screen_padding_h"
                    android:layout_marginTop="28dp"
                    android:gravity="center"
                    android:orientation="horizontal">

                    <ImageView
                        android:layout_width="16dp"
                        android:layout_height="16dp"
                        android:contentDescription="@null"
                        android:src="@drawable/ic_info_rounded"
                        app:tint="?attr/colorSecondary" />

                    <TextView
                        android:layout_width="wrap_content"
                        android:layout_height="wrap_content"
                        android:layout_marginStart="8dp"
                        android:text="@string/location_info"
                        android:textColor="?attr/colorOnSurfaceVariant"
                        android:textSize="@dimen/text_micro" />
                </LinearLayout>

                <com.google.android.material.button.MaterialButton
                    android:id="@+id/btn_finish"
                    android:layout_width="match_parent"
                    android:layout_height="wrap_content"
                    android:layout_marginTop="18dp"
                    android:backgroundTint="?attr/colorSecondary"
                    android:minHeight="@dimen/btn_height_lg"
                    android:text="@string/btn_complete"
                    android:textAllCaps="false"
                    android:textColor="?attr/colorOnSecondary"
                    android:textStyle="bold"
                    app:cornerRadius="32dp" />

            </LinearLayout>

        </FrameLayout>
    </androidx.core.widget.NestedScrollView>

</androidx.constraintlayout.widget.ConstraintLayout>
```

**`WelcomeActivity.java` (128-130. satırlar güncellemesi):**
Sabit `120 * density` yerine `R.dimen.welcome_logo_margin_top` okunur:
```java
            View logoCard = findViewById(R.id.logo_card);
            if (logoCard != null) {
                ConstraintLayout.LayoutParams lp = (ConstraintLayout.LayoutParams) logoCard.getLayoutParams();
                lp.topMargin = systemBars.top + getResources().getDimensionPixelSize(R.dimen.welcome_logo_margin_top);
                logoCard.setLayoutParams(lp);
            }
```

---
## 4. Adım 3: 4 Ana Sekme (`Home`, `Kur'an`, `Kıble`, `Araçlar`)

### 4.1 `app/src/main/res/layout/fragment_home.xml`
> **Yapılan İyileştirmeler:**  
> - Tüm kartlar `@dimen/card_margin_h` ve `@dimen/content_max_width` ile hem 320dp küçük telefonda kenarlara yapışmaz hem de tablette aşırı yayılmaz.  
> - 6 namaz vakti satırı (`card_imsak`..`card_yatsi`) sabit `58dp` yerine `layout_height="wrap_content"` + `minHeight="@dimen/prayer_row_min_height"` kullanır; sistem yazı boyutu büyüyünce metin kesilmez.  
> - `txt_next_prayer_name` için `app:autoSizeTextType="uniform"` eklendi; uzun vakit isimleri (ör. Almanca/Arapça) sayaç rozetini sıkıştırmaz.

```xml
<?xml version="1.0" encoding="utf-8"?>
<androidx.coordinatorlayout.widget.CoordinatorLayout xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:app="http://schemas.android.com/apk/res-auto"
    android:layout_width="match_parent"
    android:layout_height="match_parent"
    android:background="?attr/colorSurface">

    <androidx.core.widget.NestedScrollView
        android:layout_width="match_parent"
        android:layout_height="match_parent"
        android:fillViewport="true">

        <androidx.constraintlayout.widget.ConstraintLayout
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:paddingHorizontal="@dimen/card_margin_h"
            android:paddingBottom="@dimen/screen_bottom_pad">

            <!-- Date/Location Hero Card -->
            <com.google.android.material.card.MaterialCardView
                android:id="@+id/date_card"
                android:layout_width="0dp"
                android:layout_height="wrap_content"
                android:layout_marginTop="@dimen/screen_padding_v"
                android:clickable="true"
                android:focusable="true"
                app:cardCornerRadius="@dimen/card_radius_lg"
                app:cardElevation="4dp"
                app:layout_constraintEnd_toEndOf="parent"
                app:layout_constraintStart_toStartOf="parent"
                app:layout_constraintTop_toTopOf="parent"
                app:layout_constraintWidth_max="@dimen/content_max_width"
                app:strokeColor="@color/card_stroke"
                app:strokeWidth="1dp">

                <androidx.constraintlayout.widget.ConstraintLayout
                    android:layout_width="match_parent"
                    android:layout_height="wrap_content"
                    android:background="@drawable/bg_dark_gradient_card"
                    android:padding="@dimen/card_padding">

                    <ImageView
                        android:layout_width="@dimen/home_watermark_size"
                        android:layout_height="@dimen/home_watermark_size"
                        android:layout_marginEnd="-10dp"
                        android:alpha="0.22"
                        android:contentDescription="@null"
                        android:src="@drawable/ic_logo"
                        app:layout_constraintBottom_toBottomOf="parent"
                        app:layout_constraintEnd_toEndOf="parent"
                        app:layout_constraintTop_toTopOf="parent" />

                    <LinearLayout
                        android:layout_width="0dp"
                        android:layout_height="wrap_content"
                        android:orientation="vertical"
                        app:layout_constraintBottom_toBottomOf="parent"
                        app:layout_constraintEnd_toEndOf="parent"
                        app:layout_constraintStart_toStartOf="parent"
                        app:layout_constraintTop_toTopOf="parent">

                        <LinearLayout
                            android:layout_width="match_parent"
                            android:layout_height="wrap_content"
                            android:gravity="center_vertical"
                            android:orientation="horizontal">

                            <ImageView
                                android:layout_width="@dimen/icon_box_sm"
                                android:layout_height="@dimen/icon_box_sm"
                                android:background="@drawable/bg_hero_icon"
                                android:contentDescription="@null"
                                android:padding="7dp"
                                android:src="@drawable/ic_calendar_rounded"
                                app:tint="@color/gold" />

                            <TextView
                                android:id="@+id/txt_hijri_date"
                                android:layout_width="0dp"
                                android:layout_height="wrap_content"
                                android:layout_marginStart="10dp"
                                android:layout_weight="1"
                                android:ellipsize="end"
                                android:maxLines="2"
                                android:text="@string/hijri_date_mock"
                                android:textColor="@color/gold"
                                android:textSize="@dimen/text_title_md"
                                android:textStyle="bold" />
                        </LinearLayout>

                        <LinearLayout
                            android:id="@+id/layout_location_pill"
                            android:layout_width="match_parent"
                            android:layout_height="wrap_content"
                            android:layout_marginTop="10dp"
                            android:gravity="center_vertical"
                            android:orientation="horizontal">

                            <ImageView
                                android:layout_width="@dimen/icon_box_sm"
                                android:layout_height="@dimen/icon_box_sm"
                                android:background="@drawable/bg_hero_icon"
                                android:contentDescription="@string/select_location"
                                android:padding="7dp"
                                android:src="@drawable/ic_location_rounded"
                                app:tint="@color/gold" />

                            <TextView
                                android:id="@+id/txt_location_display"
                                android:layout_width="0dp"
                                android:layout_height="wrap_content"
                                android:layout_marginStart="10dp"
                                android:layout_weight="1"
                                android:ellipsize="end"
                                android:maxLines="2"
                                android:text="@string/location_mock"
                                android:textColor="@color/white"
                                android:textSize="@dimen/text_title_lg"
                                android:textStyle="bold" />

                            <ImageView
                                android:layout_width="16dp"
                                android:layout_height="16dp"
                                android:layout_marginStart="6dp"
                                android:alpha="0.85"
                                android:contentDescription="@null"
                                android:src="@drawable/ic_forward_arrow"
                                app:tint="@color/gold" />
                        </LinearLayout>
                    </LinearLayout>
                </androidx.constraintlayout.widget.ConstraintLayout>
            </com.google.android.material.card.MaterialCardView>

            <!-- Next Prayer Card -->
            <com.google.android.material.card.MaterialCardView
                android:id="@+id/countdown_card"
                android:layout_width="0dp"
                android:layout_height="wrap_content"
                android:layout_marginTop="@dimen/card_margin_v"
                app:cardBackgroundColor="?attr/colorSurfaceContainer"
                app:cardCornerRadius="@dimen/card_radius_lg"
                app:cardElevation="3dp"
                app:layout_constraintEnd_toEndOf="parent"
                app:layout_constraintStart_toStartOf="parent"
                app:layout_constraintTop_toBottomOf="@id/date_card"
                app:layout_constraintWidth_max="@dimen/content_max_width"
                app:strokeColor="@color/card_stroke"
                app:strokeWidth="1dp">

                <androidx.constraintlayout.widget.ConstraintLayout
                    android:layout_width="match_parent"
                    android:layout_height="wrap_content"
                    android:padding="@dimen/card_padding">

                    <TextView
                        android:id="@+id/lbl_next"
                        android:layout_width="0dp"
                        android:layout_height="wrap_content"
                        android:letterSpacing="0.08"
                        android:text="@string/next_prayer_label"
                        android:textColor="?attr/colorOnSurfaceVariant"
                        android:textSize="@dimen/text_micro"
                        android:textStyle="bold"
                        app:layout_constraintBottom_toBottomOf="@id/btn_home_monthly_times"
                        app:layout_constraintEnd_toStartOf="@id/btn_home_monthly_times"
                        app:layout_constraintStart_toStartOf="parent"
                        app:layout_constraintTop_toTopOf="@id/btn_home_monthly_times" />

                    <ImageView
                        android:id="@+id/btn_home_monthly_times"
                        android:layout_width="@dimen/action_btn_size"
                        android:layout_height="@dimen/action_btn_size"
                        android:background="@drawable/bg_tool_icon"
                        android:clickable="true"
                        android:contentDescription="@string/tool_aylik_vakitler"
                        android:focusable="true"
                        android:foreground="?attr/selectableItemBackgroundBorderless"
                        android:padding="@dimen/action_btn_pad"
                        android:src="@drawable/ic_aylik_vakitler"
                        app:layout_constraintEnd_toEndOf="parent"
                        app:layout_constraintTop_toTopOf="parent"
                        app:tint="@color/secondary" />

                    <TextView
                        android:id="@+id/txt_next_prayer_name"
                        android:layout_width="0dp"
                        android:layout_height="wrap_content"
                        android:layout_marginTop="10dp"
                        android:layout_marginEnd="10dp"
                        android:maxLines="1"
                        android:text="@string/next_prayer_name_mock"
                        android:textColor="?attr/colorPrimary"
                        android:textSize="@dimen/text_prayer_hero"
                        android:textStyle="bold"
                        app:autoSizeMaxTextSize="@dimen/text_prayer_hero"
                        app:autoSizeMinTextSize="16sp"
                        app:autoSizeTextType="uniform"
                        app:layout_constraintEnd_toStartOf="@id/txt_next_prayer_countdown"
                        app:layout_constraintStart_toStartOf="parent"
                        app:layout_constraintTop_toBottomOf="@id/btn_home_monthly_times" />

                    <TextView
                        android:id="@+id/txt_next_prayer_countdown"
                        android:layout_width="wrap_content"
                        android:layout_height="wrap_content"
                        android:background="@drawable/bg_countdown_pill"
                        android:paddingHorizontal="12dp"
                        android:paddingVertical="7dp"
                        android:text="@string/next_prayer_time_mock"
                        android:textColor="?attr/colorPrimary"
                        android:textSize="@dimen/text_countdown"
                        android:textStyle="bold"
                        app:layout_constraintBottom_toBottomOf="@id/txt_next_prayer_name"
                        app:layout_constraintEnd_toEndOf="parent"
                        app:layout_constraintTop_toTopOf="@id/txt_next_prayer_name" />

                    <ProgressBar
                        android:id="@+id/prayer_progress"
                        style="@android:style/Widget.ProgressBar.Horizontal"
                        android:layout_width="match_parent"
                        android:layout_height="8dp"
                        android:layout_marginTop="16dp"
                        android:progress="65"
                        android:progressDrawable="@drawable/progress_rounded"
                        app:layout_constraintTop_toBottomOf="@id/txt_next_prayer_name" />
                </androidx.constraintlayout.widget.ConstraintLayout>
            </com.google.android.material.card.MaterialCardView>

            <!-- Prayer Times List -->
            <LinearLayout
                android:id="@+id/prayer_list"
                android:layout_width="0dp"
                android:layout_height="wrap_content"
                android:layout_marginTop="@dimen/card_margin_v"
                android:orientation="vertical"
                app:layout_constraintEnd_toEndOf="parent"
                app:layout_constraintStart_toStartOf="parent"
                app:layout_constraintTop_toBottomOf="@id/countdown_card"
                app:layout_constraintWidth_max="@dimen/content_max_width">

                <!-- Imsak -->
                <com.google.android.material.card.MaterialCardView
                    android:id="@+id/card_imsak"
                    android:layout_width="match_parent"
                    android:layout_height="wrap_content"
                    android:layout_marginBottom="8dp"
                    app:cardBackgroundColor="?attr/colorSurfaceContainer"
                    app:cardCornerRadius="@dimen/card_radius_md"
                    app:cardElevation="1dp"
                    app:strokeColor="@color/card_stroke"
                    app:strokeWidth="1dp">
                    <LinearLayout
                        android:layout_width="match_parent"
                        android:layout_height="wrap_content"
                        android:gravity="center_vertical"
                        android:minHeight="@dimen/prayer_row_min_height"
                        android:orientation="horizontal"
                        android:paddingHorizontal="@dimen/card_padding_compact"
                        android:paddingVertical="8dp">
                        <ImageView
                            android:id="@+id/ic_imsak"
                            android:layout_width="@dimen/icon_box_sm"
                            android:layout_height="@dimen/icon_box_sm"
                            android:background="@drawable/bg_tool_icon"
                            android:contentDescription="@null"
                            android:padding="8dp"
                            android:src="@drawable/ic_imsak"
                            app:tint="@color/secondary" />
                        <TextView
                            android:layout_width="0dp"
                            android:layout_height="wrap_content"
                            android:layout_marginStart="12dp"
                            android:layout_weight="1"
                            android:text="@string/imsak"
                            android:textColor="?attr/colorOnSurface"
                            android:textSize="@dimen/text_title_md"
                            android:textStyle="bold" />
                        <TextView
                            android:id="@+id/txt_imsak_time"
                            android:layout_width="wrap_content"
                            android:layout_height="wrap_content"
                            android:text="@string/imsak_time_mock"
                            android:textColor="?attr/colorPrimary"
                            android:textSize="@dimen/text_title_md"
                            android:textStyle="bold" />
                    </LinearLayout>
                </com.google.android.material.card.MaterialCardView>

                <!-- Gunes -->
                <com.google.android.material.card.MaterialCardView
                    android:id="@+id/card_gunes"
                    android:layout_width="match_parent"
                    android:layout_height="wrap_content"
                    android:layout_marginBottom="8dp"
                    app:cardBackgroundColor="?attr/colorSurfaceContainer"
                    app:cardCornerRadius="@dimen/card_radius_md"
                    app:cardElevation="1dp"
                    app:strokeColor="@color/card_stroke"
                    app:strokeWidth="1dp">
                    <LinearLayout
                        android:layout_width="match_parent"
                        android:layout_height="wrap_content"
                        android:gravity="center_vertical"
                        android:minHeight="@dimen/prayer_row_min_height"
                        android:orientation="horizontal"
                        android:paddingHorizontal="@dimen/card_padding_compact"
                        android:paddingVertical="8dp">
                        <ImageView
                            android:id="@+id/ic_gunes"
                            android:layout_width="@dimen/icon_box_sm"
                            android:layout_height="@dimen/icon_box_sm"
                            android:background="@drawable/bg_tool_icon"
                            android:contentDescription="@null"
                            android:padding="8dp"
                            android:src="@drawable/ic_gunes"
                            app:tint="@color/secondary" />
                        <TextView
                            android:layout_width="0dp"
                            android:layout_height="wrap_content"
                            android:layout_marginStart="12dp"
                            android:layout_weight="1"
                            android:text="@string/gunes"
                            android:textColor="?attr/colorOnSurface"
                            android:textSize="@dimen/text_title_md"
                            android:textStyle="bold" />
                        <TextView
                            android:id="@+id/txt_gunes_time"
                            android:layout_width="wrap_content"
                            android:layout_height="wrap_content"
                            android:text="@string/gunes_time_mock"
                            android:textColor="?attr/colorPrimary"
                            android:textSize="@dimen/text_title_md"
                            android:textStyle="bold" />
                    </LinearLayout>
                </com.google.android.material.card.MaterialCardView>

                <!-- Ogle -->
                <com.google.android.material.card.MaterialCardView
                    android:id="@+id/card_ogle"
                    android:layout_width="match_parent"
                    android:layout_height="wrap_content"
                    android:layout_marginBottom="8dp"
                    app:cardBackgroundColor="?attr/colorSurfaceContainer"
                    app:cardCornerRadius="@dimen/card_radius_md"
                    app:cardElevation="1dp"
                    app:strokeColor="@color/card_stroke"
                    app:strokeWidth="1dp">
                    <LinearLayout
                        android:layout_width="match_parent"
                        android:layout_height="wrap_content"
                        android:gravity="center_vertical"
                        android:minHeight="@dimen/prayer_row_min_height"
                        android:orientation="horizontal"
                        android:paddingHorizontal="@dimen/card_padding_compact"
                        android:paddingVertical="8dp">
                        <ImageView
                            android:id="@+id/ic_ogle"
                            android:layout_width="@dimen/icon_box_sm"
                            android:layout_height="@dimen/icon_box_sm"
                            android:background="@drawable/bg_tool_icon"
                            android:contentDescription="@null"
                            android:padding="8dp"
                            android:src="@drawable/ic_ogle"
                            app:tint="@color/secondary" />
                        <TextView
                            android:layout_width="0dp"
                            android:layout_height="wrap_content"
                            android:layout_marginStart="12dp"
                            android:layout_weight="1"
                            android:text="@string/ogle"
                            android:textColor="?attr/colorOnSurface"
                            android:textSize="@dimen/text_title_md"
                            android:textStyle="bold" />
                        <TextView
                            android:id="@+id/txt_ogle_time"
                            android:layout_width="wrap_content"
                            android:layout_height="wrap_content"
                            android:text="@string/ogle_time_mock"
                            android:textColor="?attr/colorPrimary"
                            android:textSize="@dimen/text_title_md"
                            android:textStyle="bold" />
                    </LinearLayout>
                </com.google.android.material.card.MaterialCardView>

                <!-- Ikindi -->
                <com.google.android.material.card.MaterialCardView
                    android:id="@+id/card_ikindi"
                    android:layout_width="match_parent"
                    android:layout_height="wrap_content"
                    android:layout_marginBottom="8dp"
                    app:cardBackgroundColor="?attr/colorSurfaceContainer"
                    app:cardCornerRadius="@dimen/card_radius_md"
                    app:cardElevation="1dp"
                    app:strokeColor="@color/card_stroke"
                    app:strokeWidth="1dp">
                    <LinearLayout
                        android:layout_width="match_parent"
                        android:layout_height="wrap_content"
                        android:gravity="center_vertical"
                        android:minHeight="@dimen/prayer_row_min_height"
                        android:orientation="horizontal"
                        android:paddingHorizontal="@dimen/card_padding_compact"
                        android:paddingVertical="8dp">
                        <ImageView
                            android:id="@+id/ic_ikindi"
                            android:layout_width="@dimen/icon_box_sm"
                            android:layout_height="@dimen/icon_box_sm"
                            android:background="@drawable/bg_tool_icon"
                            android:contentDescription="@null"
                            android:padding="8dp"
                            android:src="@drawable/ic_ikindi"
                            app:tint="@color/secondary" />
                        <TextView
                            android:layout_width="0dp"
                            android:layout_height="wrap_content"
                            android:layout_marginStart="12dp"
                            android:layout_weight="1"
                            android:text="@string/ikindi"
                            android:textColor="?attr/colorOnSurface"
                            android:textSize="@dimen/text_title_md"
                            android:textStyle="bold" />
                        <TextView
                            android:id="@+id/txt_ikindi_time"
                            android:layout_width="wrap_content"
                            android:layout_height="wrap_content"
                            android:text="@string/ikindi_time_mock"
                            android:textColor="?attr/colorPrimary"
                            android:textSize="@dimen/text_title_md"
                            android:textStyle="bold" />
                    </LinearLayout>
                </com.google.android.material.card.MaterialCardView>

                <!-- Aksam -->
                <com.google.android.material.card.MaterialCardView
                    android:id="@+id/card_aksam"
                    android:layout_width="match_parent"
                    android:layout_height="wrap_content"
                    android:layout_marginBottom="8dp"
                    app:cardBackgroundColor="?attr/colorSurfaceContainer"
                    app:cardCornerRadius="@dimen/card_radius_md"
                    app:cardElevation="1dp"
                    app:strokeColor="@color/card_stroke"
                    app:strokeWidth="1dp">
                    <LinearLayout
                        android:layout_width="match_parent"
                        android:layout_height="wrap_content"
                        android:gravity="center_vertical"
                        android:minHeight="@dimen/prayer_row_min_height"
                        android:orientation="horizontal"
                        android:paddingHorizontal="@dimen/card_padding_compact"
                        android:paddingVertical="8dp">
                        <ImageView
                            android:id="@+id/ic_aksam"
                            android:layout_width="@dimen/icon_box_sm"
                            android:layout_height="@dimen/icon_box_sm"
                            android:background="@drawable/bg_tool_icon"
                            android:contentDescription="@null"
                            android:padding="8dp"
                            android:src="@drawable/ic_aksam"
                            app:tint="@color/secondary" />
                        <TextView
                            android:layout_width="0dp"
                            android:layout_height="wrap_content"
                            android:layout_marginStart="12dp"
                            android:layout_weight="1"
                            android:text="@string/aksam"
                            android:textColor="?attr/colorOnSurface"
                            android:textSize="@dimen/text_title_md"
                            android:textStyle="bold" />
                        <TextView
                            android:id="@+id/txt_aksam_time"
                            android:layout_width="wrap_content"
                            android:layout_height="wrap_content"
                            android:text="@string/aksam_time_mock"
                            android:textColor="?attr/colorPrimary"
                            android:textSize="@dimen/text_title_md"
                            android:textStyle="bold" />
                    </LinearLayout>
                </com.google.android.material.card.MaterialCardView>

                <!-- Yatsi -->
                <com.google.android.material.card.MaterialCardView
                    android:id="@+id/card_yatsi"
                    android:layout_width="match_parent"
                    android:layout_height="wrap_content"
                    android:layout_marginBottom="8dp"
                    app:cardBackgroundColor="?attr/colorSurfaceContainer"
                    app:cardCornerRadius="@dimen/card_radius_md"
                    app:cardElevation="1dp"
                    app:strokeColor="@color/card_stroke"
                    app:strokeWidth="1dp">
                    <LinearLayout
                        android:layout_width="match_parent"
                        android:layout_height="wrap_content"
                        android:gravity="center_vertical"
                        android:minHeight="@dimen/prayer_row_min_height"
                        android:orientation="horizontal"
                        android:paddingHorizontal="@dimen/card_padding_compact"
                        android:paddingVertical="8dp">
                        <ImageView
                            android:id="@+id/ic_yatsi"
                            android:layout_width="@dimen/icon_box_sm"
                            android:layout_height="@dimen/icon_box_sm"
                            android:background="@drawable/bg_tool_icon"
                            android:contentDescription="@null"
                            android:padding="8dp"
                            android:src="@drawable/ic_yatsi"
                            app:tint="@color/secondary" />
                        <TextView
                            android:layout_width="0dp"
                            android:layout_height="wrap_content"
                            android:layout_marginStart="12dp"
                            android:layout_weight="1"
                            android:text="@string/yatsi"
                            android:textColor="?attr/colorOnSurface"
                            android:textSize="@dimen/text_title_md"
                            android:textStyle="bold" />
                        <TextView
                            android:id="@+id/txt_yatsi_time"
                            android:layout_width="wrap_content"
                            android:layout_height="wrap_content"
                            android:text="@string/yatsi_time_mock"
                            android:textColor="?attr/colorPrimary"
                            android:textSize="@dimen/text_title_md"
                            android:textStyle="bold" />
                    </LinearLayout>
                </com.google.android.material.card.MaterialCardView>
            </LinearLayout>

            <!-- Verse of the Day Card -->
            <com.google.android.material.card.MaterialCardView
                android:id="@+id/verse_card"
                android:layout_width="0dp"
                android:layout_height="wrap_content"
                android:layout_marginTop="6dp"
                app:cardCornerRadius="@dimen/card_radius_lg"
                app:cardElevation="4dp"
                app:layout_constraintEnd_toEndOf="parent"
                app:layout_constraintStart_toStartOf="parent"
                app:layout_constraintTop_toBottomOf="@id/prayer_list"
                app:layout_constraintWidth_max="@dimen/content_max_width"
                app:strokeColor="@color/card_stroke"
                app:strokeWidth="1dp">

                <LinearLayout
                    android:layout_width="match_parent"
                    android:layout_height="wrap_content"
                    android:background="@drawable/bg_gold_gradient"
                    android:orientation="vertical"
                    android:padding="@dimen/card_padding">

                    <LinearLayout
                        android:layout_width="match_parent"
                        android:layout_height="wrap_content"
                        android:gravity="center_vertical"
                        android:orientation="horizontal">

                        <ImageView
                            android:layout_width="@dimen/icon_box_xs"
                            android:layout_height="@dimen/icon_box_xs"
                            android:contentDescription="@null"
                            android:src="@drawable/ic_book"
                            app:tint="@color/deep_charcoal" />

                        <TextView
                            android:layout_width="0dp"
                            android:layout_height="wrap_content"
                            android:layout_marginStart="10dp"
                            android:layout_weight="1"
                            android:letterSpacing="0.06"
                            android:text="@string/gunun_ayeti_title"
                            android:textColor="@color/deep_charcoal"
                            android:textSize="@dimen/text_body_md"
                            android:textStyle="bold" />

                        <ImageView
                            android:id="@+id/btn_share_home_verse"
                            android:layout_width="@dimen/action_btn_size"
                            android:layout_height="@dimen/action_btn_size"
                            android:layout_marginEnd="4dp"
                            android:background="?attr/selectableItemBackgroundBorderless"
                            android:clickable="true"
                            android:contentDescription="@string/share_title"
                            android:focusable="true"
                            android:padding="@dimen/action_btn_pad"
                            android:src="@drawable/ic_share"
                            app:tint="@color/deep_charcoal" />

                        <ImageView
                            android:id="@+id/btn_copy_home_verse"
                            android:layout_width="@dimen/action_btn_size"
                            android:layout_height="@dimen/action_btn_size"
                            android:background="?attr/selectableItemBackgroundBorderless"
                            android:clickable="true"
                            android:contentDescription="@string/quran_verse_copied"
                            android:focusable="true"
                            android:padding="@dimen/action_btn_pad"
                            android:src="@drawable/ic_copy"
                            app:tint="@color/deep_charcoal" />
                    </LinearLayout>

                    <TextView
                        android:id="@+id/txt_verse_content"
                        android:layout_width="match_parent"
                        android:layout_height="wrap_content"
                        android:layout_marginTop="14dp"
                        android:gravity="center"
                        android:lineSpacingExtra="5dp"
                        android:text="@string/gunun_ayeti_content_mock"
                        android:textColor="@color/deep_charcoal"
                        android:textSize="@dimen/text_title_md"
                        android:textStyle="bold" />

                    <TextView
                        android:id="@+id/txt_verse_ref"
                        android:layout_width="match_parent"
                        android:layout_height="wrap_content"
                        android:layout_marginTop="12dp"
                        android:alpha="0.85"
                        android:gravity="center"
                        android:text="@string/gunun_ayeti_ref_mock"
                        android:textColor="@color/deep_charcoal"
                        android:textSize="@dimen/text_body_sm" />
                </LinearLayout>
            </com.google.android.material.card.MaterialCardView>

            <!-- Random Dua of the Day Card -->
            <com.google.android.material.card.MaterialCardView
                android:id="@+id/card_daily_dua"
                android:layout_width="0dp"
                android:layout_height="wrap_content"
                android:layout_marginTop="@dimen/card_margin_v"
                android:clickable="true"
                android:focusable="true"
                app:cardCornerRadius="@dimen/card_radius_lg"
                app:cardElevation="4dp"
                app:layout_constraintEnd_toEndOf="parent"
                app:layout_constraintStart_toStartOf="parent"
                app:layout_constraintTop_toBottomOf="@id/verse_card"
                app:layout_constraintWidth_max="@dimen/content_max_width"
                app:strokeColor="@color/card_stroke"
                app:strokeWidth="1dp">

                <LinearLayout
                    android:layout_width="match_parent"
                    android:layout_height="wrap_content"
                    android:background="@drawable/bg_dark_gradient_card"
                    android:orientation="vertical"
                    android:padding="@dimen/card_padding">

                    <LinearLayout
                        android:layout_width="match_parent"
                        android:layout_height="wrap_content"
                        android:gravity="center_vertical"
                        android:orientation="horizontal">

                        <ImageView
                            android:layout_width="@dimen/icon_box_sm"
                            android:layout_height="@dimen/icon_box_sm"
                            android:background="@drawable/bg_hero_icon"
                            android:contentDescription="@null"
                            android:padding="7dp"
                            android:src="@drawable/ic_dua_hands"
                            app:tint="@color/gold" />

                        <TextView
                            android:layout_width="0dp"
                            android:layout_height="wrap_content"
                            android:layout_marginStart="10dp"
                            android:layout_weight="1"
                            android:letterSpacing="0.06"
                            android:text="@string/gunun_duasi_title"
                            android:textColor="@color/white"
                            android:textSize="@dimen/text_title_md"
                            android:textStyle="bold" />

                        <ImageView
                            android:id="@+id/btn_share_home_dua"
                            android:layout_width="@dimen/action_btn_size"
                            android:layout_height="@dimen/action_btn_size"
                            android:layout_marginEnd="4dp"
                            android:background="?attr/selectableItemBackgroundBorderless"
                            android:clickable="true"
                            android:contentDescription="@string/share_title"
                            android:focusable="true"
                            android:padding="@dimen/action_btn_pad"
                            android:src="@drawable/ic_share"
                            app:tint="@color/gold" />

                        <ImageView
                            android:id="@+id/btn_refresh_dua"
                            android:layout_width="@dimen/action_btn_size"
                            android:layout_height="@dimen/action_btn_size"
                            android:background="?attr/selectableItemBackgroundBorderless"
                            android:clickable="true"
                            android:contentDescription="@string/gunun_duasi_title"
                            android:focusable="true"
                            android:padding="@dimen/action_btn_pad"
                            android:src="@drawable/ic_refresh"
                            app:tint="@color/gold" />
                    </LinearLayout>

                    <TextView
                        android:id="@+id/txt_home_dua_title"
                        android:layout_width="wrap_content"
                        android:layout_height="wrap_content"
                        android:layout_marginTop="10dp"
                        android:textColor="@color/gold"
                        android:textSize="@dimen/text_body_md"
                        android:textStyle="bold" />

                    <TextView
                        android:id="@+id/txt_home_dua_arabic"
                        android:layout_width="match_parent"
                        android:layout_height="wrap_content"
                        android:layout_marginTop="10dp"
                        android:gravity="center"
                        android:lineSpacingExtra="6dp"
                        android:text="@string/gunun_duasi_arabic"
                        android:textColor="@color/gold"
                        android:textSize="@dimen/text_arabic_md"
                        android:textStyle="bold" />

                    <TextView
                        android:id="@+id/txt_home_dua_okunus"
                        android:layout_width="match_parent"
                        android:layout_height="wrap_content"
                        android:layout_marginTop="10dp"
                        android:gravity="center"
                        android:lineSpacingExtra="4dp"
                        android:textColor="@color/white"
                        android:textSize="@dimen/text_body_sm"
                        android:textStyle="italic" />

                    <TextView
                        android:id="@+id/txt_home_dua_anlam"
                        android:layout_width="match_parent"
                        android:layout_height="wrap_content"
                        android:layout_marginTop="8dp"
                        android:alpha="0.88"
                        android:gravity="center"
                        android:lineSpacingExtra="4dp"
                        android:text="@string/gunun_duasi_turkish"
                        android:textColor="@color/white"
                        android:textSize="@dimen/text_body_sm" />

                    <TextView
                        android:id="@+id/txt_home_dua_kaynak"
                        android:layout_width="match_parent"
                        android:layout_height="wrap_content"
                        android:layout_marginTop="8dp"
                        android:alpha="0.75"
                        android:gravity="end"
                        android:textColor="@color/gold"
                        android:textSize="@dimen/text_micro" />
                </LinearLayout>
            </com.google.android.material.card.MaterialCardView>

            <!-- Nearest Mosque Button -->
            <com.google.android.material.button.MaterialButton
                android:id="@+id/fab_mosque"
                android:layout_width="0dp"
                android:layout_height="wrap_content"
                android:layout_marginTop="@dimen/card_margin_v"
                android:backgroundTint="@color/gold"
                android:minHeight="@dimen/btn_height_md"
                android:text="@string/fab_nearest_mosque"
                android:textAllCaps="false"
                android:textColor="@color/deep_charcoal"
                android:textSize="@dimen/text_title_md"
                android:textStyle="bold"
                app:cornerRadius="@dimen/card_radius_md"
                app:icon="@drawable/ic_mosque"
                app:iconGravity="textStart"
                app:iconTint="@color/deep_charcoal"
                app:layout_constraintEnd_toEndOf="parent"
                app:layout_constraintStart_toStartOf="parent"
                app:layout_constraintTop_toBottomOf="@id/card_daily_dua"
                app:layout_constraintWidth_max="@dimen/content_max_width" />

        </androidx.constraintlayout.widget.ConstraintLayout>
    </androidx.core.widget.NestedScrollView>

</androidx.coordinatorlayout.widget.CoordinatorLayout>
```

### 4.2 `app/src/main/res/layout/fragment_quran.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<androidx.constraintlayout.widget.ConstraintLayout xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:app="http://schemas.android.com/apk/res-auto"
    android:layout_width="match_parent"
    android:layout_height="match_parent"
    android:background="?attr/colorSurface">

    <!-- Header Card -->
    <com.google.android.material.card.MaterialCardView
        android:id="@+id/card_quran_header"
        android:layout_width="0dp"
        android:layout_height="wrap_content"
        android:layout_marginHorizontal="@dimen/card_margin_h"
        android:layout_marginTop="@dimen/screen_padding_v"
        app:cardBackgroundColor="?attr/colorSurfaceContainer"
        app:cardCornerRadius="@dimen/card_radius_md"
        app:cardElevation="2dp"
        app:layout_constraintEnd_toEndOf="parent"
        app:layout_constraintStart_toStartOf="parent"
        app:layout_constraintTop_toTopOf="parent"
        app:layout_constraintWidth_max="@dimen/content_max_width"
        app:strokeColor="@color/card_stroke"
        app:strokeWidth="1dp">

        <LinearLayout
            android:id="@+id/header_layout"
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:gravity="center_vertical"
            android:orientation="horizontal"
            android:paddingHorizontal="@dimen/card_padding_compact"
            android:paddingVertical="12dp">

            <ImageView
                android:layout_width="@dimen/icon_box_md"
                android:layout_height="@dimen/icon_box_md"
                android:background="@drawable/bg_tool_icon"
                android:contentDescription="@null"
                android:padding="9dp"
                android:src="@drawable/ic_quran_rounded"
                app:tint="?attr/colorSecondary" />

            <LinearLayout
                android:layout_width="0dp"
                android:layout_height="wrap_content"
                android:layout_marginStart="12dp"
                android:layout_weight="1"
                android:orientation="vertical">

                <TextView
                    android:id="@+id/tv_title"
                    android:layout_width="wrap_content"
                    android:layout_height="wrap_content"
                    android:text="@string/quran_main_title"
                    android:textColor="?attr/colorPrimary"
                    android:textSize="@dimen/text_title_lg"
                    android:textStyle="bold" />

                <TextView
                    android:id="@+id/tv_subtitle"
                    android:layout_width="wrap_content"
                    android:layout_height="wrap_content"
                    android:layout_marginTop="2dp"
                    android:text="@string/quran_subtitle"
                    android:textColor="?attr/colorOnSurfaceVariant"
                    android:textSize="@dimen/text_caption" />
            </LinearLayout>
        </LinearLayout>
    </com.google.android.material.card.MaterialCardView>

    <!-- Search Card -->
    <com.google.android.material.card.MaterialCardView
        android:id="@+id/search_container"
        android:layout_width="0dp"
        android:layout_height="wrap_content"
        android:layout_marginHorizontal="@dimen/card_margin_h"
        android:layout_marginTop="10dp"
        app:cardBackgroundColor="?attr/colorSurfaceContainer"
        app:cardCornerRadius="@dimen/card_radius_md"
        app:cardElevation="2dp"
        app:layout_constraintEnd_toEndOf="parent"
        app:layout_constraintStart_toStartOf="parent"
        app:layout_constraintTop_toBottomOf="@id/card_quran_header"
        app:layout_constraintWidth_max="@dimen/content_max_width"
        app:strokeColor="@color/card_stroke"
        app:strokeWidth="1dp">

        <LinearLayout
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:gravity="center_vertical"
            android:minHeight="@dimen/btn_height_md"
            android:orientation="horizontal"
            android:paddingHorizontal="@dimen/card_padding_compact">

            <ImageView
                android:layout_width="20dp"
                android:layout_height="20dp"
                android:contentDescription="@string/sure_ara"
                android:src="@drawable/ic_search_rounded"
                app:tint="?attr/colorSecondary" />

            <EditText
                android:id="@+id/et_search"
                android:layout_width="0dp"
                android:layout_height="wrap_content"
                android:layout_marginStart="10dp"
                android:layout_weight="1"
                android:background="@android:color/transparent"
                android:hint="@string/sure_ara"
                android:imeOptions="actionSearch"
                android:importantForAutofill="no"
                android:inputType="text"
                android:minHeight="@dimen/btn_height_md"
                android:singleLine="true"
                android:textColor="?attr/colorOnSurface"
                android:textColorHint="?attr/colorOnSurfaceVariant"
                android:textSize="@dimen/text_title_md" />

            <ImageView
                android:id="@+id/btn_clear_search"
                android:layout_width="@dimen/action_btn_size"
                android:layout_height="@dimen/action_btn_size"
                android:background="?attr/selectableItemBackgroundBorderless"
                android:clickable="true"
                android:contentDescription="@string/quran_clear_search"
                android:focusable="true"
                android:padding="@dimen/action_btn_pad"
                android:src="@drawable/ic_close"
                android:visibility="gone"
                app:tint="?attr/colorOnSurfaceVariant" />
        </LinearLayout>
    </com.google.android.material.card.MaterialCardView>

    <!-- Mode Filter Chips -->
    <HorizontalScrollView
        android:id="@+id/chip_group_scroll"
        android:layout_width="0dp"
        android:layout_height="wrap_content"
        android:layout_marginTop="8dp"
        android:clipToPadding="false"
        android:paddingHorizontal="@dimen/card_margin_h"
        android:scrollbars="none"
        app:layout_constraintEnd_toEndOf="parent"
        app:layout_constraintStart_toStartOf="parent"
        app:layout_constraintTop_toBottomOf="@id/search_container"
        app:layout_constraintWidth_max="@dimen/content_max_width">

        <com.google.android.material.chip.ChipGroup
            android:id="@+id/chip_group_quran_mode"
            android:layout_width="wrap_content"
            android:layout_height="wrap_content"
            app:selectionRequired="true"
            app:singleLine="true"
            app:singleSelection="true">

            <com.google.android.material.chip.Chip
                android:id="@+id/chip_quran_surahs"
                style="@style/Widget.Material3.Chip.Filter"
                android:layout_width="wrap_content"
                android:layout_height="wrap_content"
                android:checked="true"
                android:text="@string/quran_tab_surahs" />

            <com.google.android.material.chip.Chip
                android:id="@+id/chip_quran_search_verses"
                style="@style/Widget.Material3.Chip.Filter"
                android:layout_width="wrap_content"
                android:layout_height="wrap_content"
                android:text="@string/quran_tab_search_verses" />

            <com.google.android.material.chip.Chip
                android:id="@+id/chip_quran_juz"
                style="@style/Widget.Material3.Chip.Filter"
                android:layout_width="wrap_content"
                android:layout_height="wrap_content"
                android:text="@string/quran_tab_juz" />

            <com.google.android.material.chip.Chip
                android:id="@+id/chip_quran_bookmarks"
                style="@style/Widget.Material3.Chip.Filter"
                android:layout_width="wrap_content"
                android:layout_height="wrap_content"
                android:text="@string/quran_tab_bookmarks" />
        </com.google.android.material.chip.ChipGroup>
    </HorizontalScrollView>

    <!-- Continue Reading Hero Card -->
    <com.google.android.material.card.MaterialCardView
        android:id="@+id/card_continue_reading"
        android:layout_width="0dp"
        android:layout_height="wrap_content"
        android:layout_marginHorizontal="@dimen/card_margin_h"
        android:layout_marginTop="8dp"
        android:clickable="true"
        android:focusable="true"
        app:cardCornerRadius="@dimen/card_radius_lg"
        app:cardElevation="4dp"
        app:layout_constraintEnd_toEndOf="parent"
        app:layout_constraintStart_toStartOf="parent"
        app:layout_constraintTop_toBottomOf="@id/chip_group_scroll"
        app:layout_constraintWidth_max="@dimen/content_max_width"
        app:strokeColor="@color/card_stroke"
        app:strokeWidth="1dp">

        <LinearLayout
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:background="@drawable/bg_dark_gradient_card"
            android:gravity="center_vertical"
            android:orientation="horizontal"
            android:paddingHorizontal="@dimen/card_padding"
            android:paddingVertical="14dp">

            <ImageView
                android:layout_width="@dimen/icon_box_lg"
                android:layout_height="@dimen/icon_box_lg"
                android:background="@drawable/bg_hero_icon"
                android:contentDescription="@null"
                android:padding="10dp"
                android:src="@drawable/ic_quran_rounded"
                app:tint="@color/gold" />

            <LinearLayout
                android:layout_width="0dp"
                android:layout_height="wrap_content"
                android:layout_marginHorizontal="12dp"
                android:layout_weight="1"
                android:orientation="vertical">

                <TextView
                    android:layout_width="wrap_content"
                    android:layout_height="wrap_content"
                    android:letterSpacing="0.04"
                    android:text="@string/quran_continue_reading"
                    android:textColor="@color/gold"
                    android:textSize="@dimen/text_micro"
                    android:textStyle="bold" />

                <TextView
                    android:id="@+id/txt_last_surah_name"
                    android:layout_width="wrap_content"
                    android:layout_height="wrap_content"
                    android:layout_marginTop="2dp"
                    android:ellipsize="end"
                    android:maxLines="1"
                    android:text="Fatiha"
                    android:textColor="@color/white"
                    android:textSize="@dimen/text_title_lg"
                    android:textStyle="bold" />

                <TextView
                    android:id="@+id/txt_last_surah_bismillah"
                    android:layout_width="wrap_content"
                    android:layout_height="wrap_content"
                    android:layout_marginTop="2dp"
                    android:alpha="0.82"
                    android:ellipsize="end"
                    android:maxLines="1"
                    android:text="بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ"
                    android:textColor="@color/white"
                    android:textSize="@dimen/text_body_sm" />
            </LinearLayout>

            <ImageView
                android:layout_width="@dimen/icon_box_sm"
                android:layout_height="@dimen/icon_box_sm"
                android:background="@drawable/bg_hero_icon"
                android:contentDescription="@null"
                android:padding="8dp"
                android:src="@drawable/ic_forward_arrow"
                app:tint="@color/gold" />
        </LinearLayout>
    </com.google.android.material.card.MaterialCardView>

    <TextView
        android:id="@+id/txt_bookmarks_empty"
        android:layout_width="0dp"
        android:layout_height="wrap_content"
        android:layout_marginHorizontal="28dp"
        android:gravity="center"
        android:text="@string/quran_bookmarks_empty"
        android:textColor="?attr/colorOnSurfaceVariant"
        android:textSize="@dimen/text_body_md"
        android:visibility="gone"
        app:layout_constraintBottom_toBottomOf="parent"
        app:layout_constraintEnd_toEndOf="parent"
        app:layout_constraintStart_toStartOf="parent"
        app:layout_constraintTop_toBottomOf="@id/card_continue_reading" />

    <androidx.recyclerview.widget.RecyclerView
        android:id="@+id/rv_surah"
        android:layout_width="0dp"
        android:layout_height="0dp"
        android:layout_marginTop="6dp"
        android:clipToPadding="false"
        android:paddingTop="4dp"
        android:paddingBottom="@dimen/screen_bottom_pad"
        app:layout_constraintBottom_toBottomOf="parent"
        app:layout_constraintEnd_toEndOf="parent"
        app:layout_constraintStart_toStartOf="parent"
        app:layout_constraintTop_toBottomOf="@id/card_continue_reading"
        app:layout_constraintWidth_max="@dimen/content_max_width" />

</androidx.constraintlayout.widget.ConstraintLayout>
```

### 4.3 `app/src/main/res/layout/fragment_kible.xml`
> **Kritik İyileştirme (Küçük Ekranlarda Taşmayı Bitiren Çözüm):**  
> Eski kodda `compass_area` sabit `260dp × 260dp` idi. Şimdi `0dp × 0dp` + `layout_constraintDimensionRatio="1:1"` + `layout_constraintWidth_max="@dimen/qibla_compass_max_size"` ve içindeki `outer_circle` (`0.92`), `inner_circle` (`0.65`), `qibla_indicator` (`0.44`) **yüzde oranlarıyla** çalışıyor. Yani telefon 320dp veya kısa boylu (Banner reklam açık) olsa bile pusula otomatik küçülerek kusursuz daire kalır ve alttaki derece/kalibrasyon kartıyla çakışmaz.

```xml
<?xml version="1.0" encoding="utf-8"?>
<androidx.constraintlayout.widget.ConstraintLayout xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:app="http://schemas.android.com/apk/res-auto"
    xmlns:tools="http://schemas.android.com/tools"
    android:layout_width="match_parent"
    android:layout_height="match_parent"
    android:background="?attr/colorSurface"
    tools:context=".KibleFragment">

    <!-- Top Location & Direction Card -->
    <com.google.android.material.card.MaterialCardView
        android:id="@+id/card_qibla_location"
        android:layout_width="0dp"
        android:layout_height="wrap_content"
        android:layout_marginHorizontal="@dimen/card_margin_h"
        android:layout_marginTop="@dimen/screen_padding_v"
        app:cardBackgroundColor="?attr/colorSurfaceContainer"
        app:cardCornerRadius="@dimen/card_radius_md"
        app:cardElevation="2dp"
        app:layout_constraintEnd_toEndOf="parent"
        app:layout_constraintStart_toStartOf="parent"
        app:layout_constraintTop_toTopOf="parent"
        app:layout_constraintWidth_max="@dimen/content_max_width"
        app:strokeColor="@color/card_stroke"
        app:strokeWidth="1dp">

        <LinearLayout
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:gravity="center_vertical"
            android:orientation="horizontal"
            android:paddingHorizontal="@dimen/card_padding_compact"
            android:paddingVertical="10dp">

            <ImageView
                android:layout_width="@dimen/icon_box_sm"
                android:layout_height="@dimen/icon_box_sm"
                android:background="@drawable/bg_tool_icon"
                android:contentDescription="@null"
                android:padding="7dp"
                android:src="@drawable/ic_location_rounded"
                app:tint="?attr/colorSecondary" />

            <LinearLayout
                android:layout_width="0dp"
                android:layout_height="wrap_content"
                android:layout_marginHorizontal="10dp"
                android:layout_weight="1"
                android:orientation="vertical">

                <TextView
                    android:id="@+id/qibla_main_title"
                    android:layout_width="wrap_content"
                    android:layout_height="wrap_content"
                    android:ellipsize="end"
                    android:maxLines="1"
                    android:text="@string/qibla_title"
                    android:textColor="?attr/colorPrimary"
                    android:textSize="@dimen/text_title_md"
                    android:textStyle="bold" />

                <TextView
                    android:id="@+id/qibla_subtitle"
                    android:layout_width="wrap_content"
                    android:layout_height="wrap_content"
                    android:layout_marginTop="2dp"
                    android:ellipsize="end"
                    android:maxLines="2"
                    android:text="@string/qibla_location_mock"
                    android:textColor="?attr/colorOnSurfaceVariant"
                    android:textSize="@dimen/text_caption" />
            </LinearLayout>

            <com.google.android.material.button.MaterialButton
                android:id="@+id/btn_location"
                style="@style/Widget.Material3.Button.TonalButton"
                android:layout_width="wrap_content"
                android:layout_height="wrap_content"
                android:minWidth="0dp"
                android:minHeight="@dimen/btn_height_sm"
                android:paddingHorizontal="12dp"
                android:text="@string/btn_set_location"
                android:textAllCaps="false"
                android:textSize="@dimen/text_caption"
                app:cornerRadius="12dp" />
        </LinearLayout>
    </com.google.android.material.card.MaterialCardView>

    <!-- Mode Switcher: Pusula | Harita -->
    <com.google.android.material.button.MaterialButtonToggleGroup
        android:id="@+id/toggle_qibla_mode"
        android:layout_width="wrap_content"
        android:layout_height="wrap_content"
        android:layout_marginTop="8dp"
        app:checkedButton="@id/btn_mode_compass"
        app:layout_constraintEnd_toEndOf="parent"
        app:layout_constraintStart_toStartOf="parent"
        app:layout_constraintTop_toBottomOf="@id/card_qibla_location"
        app:selectionRequired="true"
        app:singleSelection="true">

        <com.google.android.material.button.MaterialButton
            android:id="@+id/btn_mode_compass"
            style="@style/Widget.Material3.Button.OutlinedButton"
            android:layout_width="wrap_content"
            android:layout_height="wrap_content"
            android:minHeight="@dimen/btn_height_sm"
            android:text="@string/qibla_mode_compass"
            android:textAllCaps="false"
            android:textSize="@dimen/text_body_sm"
            app:icon="@drawable/ic_explore_24" />

        <com.google.android.material.button.MaterialButton
            android:id="@+id/btn_mode_map"
            style="@style/Widget.Material3.Button.OutlinedButton"
            android:layout_width="wrap_content"
            android:layout_height="wrap_content"
            android:minHeight="@dimen/btn_height_sm"
            android:text="@string/qibla_mode_map"
            android:textAllCaps="false"
            android:textSize="@dimen/text_body_sm"
            app:icon="@drawable/ic_location_rounded" />
    </com.google.android.material.button.MaterialButtonToggleGroup>

    <!-- Compass Visualization Card (Responsive Scaling) -->
    <com.google.android.material.card.MaterialCardView
        android:id="@+id/compass_card"
        android:layout_width="0dp"
        android:layout_height="0dp"
        android:layout_marginHorizontal="@dimen/card_margin_h"
        android:layout_marginVertical="8dp"
        app:cardBackgroundColor="?attr/colorSurfaceContainer"
        app:cardCornerRadius="@dimen/card_radius_lg"
        app:cardElevation="3dp"
        app:layout_constraintBottom_toTopOf="@id/calibration_card"
        app:layout_constraintEnd_toEndOf="parent"
        app:layout_constraintStart_toStartOf="parent"
        app:layout_constraintTop_toBottomOf="@id/toggle_qibla_mode"
        app:layout_constraintWidth_max="@dimen/content_max_width"
        app:strokeColor="@color/card_stroke"
        app:strokeWidth="1dp">

        <androidx.constraintlayout.widget.ConstraintLayout
            android:id="@+id/compass_container"
            android:layout_width="match_parent"
            android:layout_height="match_parent"
            android:padding="@dimen/card_padding_compact">

            <View
                android:id="@+id/view_top_marker"
                android:layout_width="14dp"
                android:layout_height="14dp"
                android:layout_marginTop="2dp"
                android:background="@drawable/ic_compass_point"
                app:layout_constraintEnd_toEndOf="parent"
                app:layout_constraintStart_toStartOf="parent"
                app:layout_constraintTop_toTopOf="parent" />

            <!-- Responsive 1:1 Square Compass Area -->
            <androidx.constraintlayout.widget.ConstraintLayout
                android:id="@+id/compass_area"
                android:layout_width="0dp"
                android:layout_height="0dp"
                android:layout_marginVertical="4dp"
                app:layout_constraintBottom_toTopOf="@id/status_container"
                app:layout_constraintDimensionRatio="1:1"
                app:layout_constraintEnd_toEndOf="parent"
                app:layout_constraintHeight_max="@dimen/qibla_compass_max_size"
                app:layout_constraintStart_toStartOf="parent"
                app:layout_constraintTop_toBottomOf="@id/view_top_marker"
                app:layout_constraintWidth_max="@dimen/qibla_compass_max_size">

                <View
                    android:id="@+id/outer_circle"
                    android:layout_width="0dp"
                    android:layout_height="0dp"
                    android:background="@drawable/bg_compass_circle"
                    app:layout_constraintBottom_toBottomOf="parent"
                    app:layout_constraintEnd_toEndOf="parent"
                    app:layout_constraintHeight_percent="0.92"
                    app:layout_constraintStart_toStartOf="parent"
                    app:layout_constraintTop_toTopOf="parent"
                    app:layout_constraintWidth_percent="0.92" />

                <View
                    android:id="@+id/inner_circle"
                    android:layout_width="0dp"
                    android:layout_height="0dp"
                    android:alpha="0.55"
                    android:background="@drawable/bg_compass_circle"
                    app:layout_constraintBottom_toBottomOf="parent"
                    app:layout_constraintEnd_toEndOf="parent"
                    app:layout_constraintHeight_percent="0.65"
                    app:layout_constraintStart_toStartOf="parent"
                    app:layout_constraintTop_toTopOf="parent"
                    app:layout_constraintWidth_percent="0.65" />

                <TextView
                    android:layout_width="wrap_content"
                    android:layout_height="wrap_content"
                    android:layout_marginTop="10dp"
                    android:text="N"
                    android:textColor="@color/secondary"
                    android:textSize="@dimen/text_title_md"
                    android:textStyle="bold"
                    app:layout_constraintEnd_toEndOf="@id/outer_circle"
                    app:layout_constraintStart_toStartOf="@id/outer_circle"
                    app:layout_constraintTop_toTopOf="@id/outer_circle" />

                <TextView
                    android:layout_width="wrap_content"
                    android:layout_height="wrap_content"
                    android:layout_marginBottom="10dp"
                    android:text="S"
                    android:textColor="@color/text_muted"
                    android:textSize="@dimen/text_body_sm"
                    android:textStyle="bold"
                    app:layout_constraintBottom_toBottomOf="@id/outer_circle"
                    app:layout_constraintEnd_toEndOf="@id/outer_circle"
                    app:layout_constraintStart_toStartOf="@id/outer_circle" />

                <TextView
                    android:layout_width="wrap_content"
                    android:layout_height="wrap_content"
                    android:layout_marginEnd="12dp"
                    android:text="E"
                    android:textColor="@color/text_muted"
                    android:textSize="@dimen/text_body_sm"
                    android:textStyle="bold"
                    app:layout_constraintBottom_toBottomOf="@id/outer_circle"
                    app:layout_constraintEnd_toEndOf="@id/outer_circle"
                    app:layout_constraintTop_toTopOf="@id/outer_circle" />

                <TextView
                    android:layout_width="wrap_content"
                    android:layout_height="wrap_content"
                    android:layout_marginStart="12dp"
                    android:text="W"
                    android:textColor="@color/text_muted"
                    android:textSize="@dimen/text_body_sm"
                    android:textStyle="bold"
                    app:layout_constraintBottom_toBottomOf="@id/outer_circle"
                    app:layout_constraintStart_toStartOf="@id/outer_circle"
                    app:layout_constraintTop_toTopOf="@id/outer_circle" />

                <ImageView
                    android:id="@+id/qibla_indicator"
                    android:layout_width="0dp"
                    android:layout_height="0dp"
                    android:contentDescription="@string/qibla_title"
                    android:src="@drawable/ic_qibla_needle"
                    app:layout_constraintBottom_toBottomOf="parent"
                    app:layout_constraintEnd_toEndOf="parent"
                    app:layout_constraintHeight_percent="0.44"
                    app:layout_constraintStart_toStartOf="parent"
                    app:layout_constraintTop_toTopOf="parent"
                    app:layout_constraintWidth_percent="0.44" />
            </androidx.constraintlayout.widget.ConstraintLayout>

            <LinearLayout
                android:id="@+id/status_container"
                android:layout_width="wrap_content"
                android:layout_height="wrap_content"
                android:gravity="center"
                android:orientation="vertical"
                app:layout_constraintBottom_toBottomOf="parent"
                app:layout_constraintEnd_toEndOf="parent"
                app:layout_constraintStart_toStartOf="parent">

                <TextView
                    android:id="@+id/degree_label"
                    android:layout_width="wrap_content"
                    android:layout_height="wrap_content"
                    android:background="@drawable/bg_degree_label"
                    android:paddingHorizontal="18dp"
                    android:paddingVertical="5dp"
                    android:text="@string/qibla_degree_mock"
                    android:textColor="@color/white"
                    android:textSize="@dimen/text_countdown"
                    android:textStyle="bold" />

                <TextView
                    android:id="@+id/txt_qibla_status"
                    android:layout_width="wrap_content"
                    android:layout_height="wrap_content"
                    android:layout_marginTop="4dp"
                    android:gravity="center"
                    android:text="@string/qibla_turn_hint"
                    android:textColor="@color/text_muted"
                    android:textSize="@dimen/text_caption"
                    android:textStyle="bold" />
            </LinearLayout>
        </androidx.constraintlayout.widget.ConstraintLayout>
    </com.google.android.material.card.MaterialCardView>

    <!-- Map Qibla Card (Shown in Map Mode) -->
    <com.google.android.material.card.MaterialCardView
        android:id="@+id/map_card"
        android:layout_width="0dp"
        android:layout_height="0dp"
        android:layout_marginHorizontal="@dimen/card_margin_h"
        android:layout_marginTop="8dp"
        android:layout_marginBottom="10dp"
        android:visibility="gone"
        app:cardBackgroundColor="?attr/colorSurfaceContainer"
        app:cardCornerRadius="@dimen/card_radius_lg"
        app:cardElevation="3dp"
        app:layout_constraintBottom_toBottomOf="parent"
        app:layout_constraintEnd_toEndOf="parent"
        app:layout_constraintStart_toStartOf="parent"
        app:layout_constraintTop_toBottomOf="@id/toggle_qibla_mode"
        app:layout_constraintWidth_max="@dimen/content_max_width"
        app:strokeColor="@color/card_stroke"
        app:strokeWidth="1dp">

        <androidx.constraintlayout.widget.ConstraintLayout
            android:layout_width="match_parent"
            android:layout_height="match_parent">

            <org.osmdroid.views.MapView
                android:id="@+id/qibla_map"
                android:layout_width="match_parent"
                android:layout_height="0dp"
                app:layout_constraintBottom_toTopOf="@id/txt_map_hint"
                app:layout_constraintTop_toTopOf="parent" />

            <com.google.android.material.floatingactionbutton.FloatingActionButton
                android:id="@+id/fab_recenter_map"
                android:layout_width="wrap_content"
                android:layout_height="wrap_content"
                android:layout_margin="12dp"
                android:contentDescription="@string/qibla_recenter_map"
                android:src="@drawable/ic_location_rounded"
                app:backgroundTint="@color/gold"
                app:fabSize="mini"
                app:layout_constraintBottom_toBottomOf="@id/qibla_map"
                app:layout_constraintEnd_toEndOf="parent"
                app:tint="@color/deep_charcoal" />

            <TextView
                android:id="@+id/txt_map_hint"
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:background="?attr/colorSurfaceContainer"
                android:gravity="center"
                android:padding="10dp"
                android:text="@string/qibla_map_hint"
                android:textColor="?attr/colorOnSurfaceVariant"
                android:textSize="@dimen/text_caption"
                app:layout_constraintBottom_toBottomOf="parent" />
        </androidx.constraintlayout.widget.ConstraintLayout>
    </com.google.android.material.card.MaterialCardView>

    <!-- Calibration Info Card -->
    <com.google.android.material.card.MaterialCardView
        android:id="@+id/calibration_card"
        android:layout_width="0dp"
        android:layout_height="wrap_content"
        android:layout_marginHorizontal="@dimen/card_margin_h"
        android:layout_marginBottom="10dp"
        app:cardBackgroundColor="?attr/colorSurfaceContainer"
        app:cardCornerRadius="@dimen/card_radius_md"
        app:cardElevation="2dp"
        app:layout_constraintBottom_toBottomOf="parent"
        app:layout_constraintEnd_toEndOf="parent"
        app:layout_constraintStart_toStartOf="parent"
        app:layout_constraintWidth_max="@dimen/content_max_width"
        app:strokeColor="@color/card_stroke"
        app:strokeWidth="1dp">

        <LinearLayout
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:gravity="center_vertical"
            android:orientation="horizontal"
            android:padding="@dimen/card_padding_compact">

            <ImageView
                android:layout_width="@dimen/icon_box_sm"
                android:layout_height="@dimen/icon_box_sm"
                android:background="@drawable/bg_calibration_icon"
                android:contentDescription="@null"
                android:padding="7dp"
                android:src="@drawable/ic_explore_24"
                app:tint="@color/secondary" />

            <LinearLayout
                android:layout_width="0dp"
                android:layout_height="wrap_content"
                android:layout_marginStart="10dp"
                android:layout_weight="1"
                android:orientation="vertical">

                <TextView
                    android:id="@+id/txt_calibration_title"
                    android:layout_width="wrap_content"
                    android:layout_height="wrap_content"
                    android:text="@string/calibration_title"
                    android:textColor="?attr/colorPrimary"
                    android:textSize="@dimen/text_body_md"
                    android:textStyle="bold" />

                <TextView
                    android:id="@+id/txt_calibration_desc"
                    android:layout_width="wrap_content"
                    android:layout_height="wrap_content"
                    android:layout_marginTop="2dp"
                    android:text="@string/calibration_desc"
                    android:textColor="?attr/colorOnSurfaceVariant"
                    android:textSize="@dimen/text_caption" />
            </LinearLayout>
        </LinearLayout>
    </com.google.android.material.card.MaterialCardView>

</androidx.constraintlayout.widget.ConstraintLayout>
```

### 4.4 `app/src/main/res/layout/fragment_araclar.xml`
> **Yapılan İyileştirmeler:** Sabit `128dp` kart yükseklikleri kaldırıldı; yerine `wrap_content` + `minHeight="@dimen/tool_card_min_height"` ve başlıklar için `autoSizeTextType="uniform"` (`11sp..14sp`) konuldu. Küçük ekranlarda veya uzun Almanca/İngilizce başlıklarda yazı asla kesilmez.

```xml
<?xml version="1.0" encoding="utf-8"?>
<androidx.core.widget.NestedScrollView xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:app="http://schemas.android.com/apk/res-auto"
    xmlns:tools="http://schemas.android.com/tools"
    android:layout_width="match_parent"
    android:layout_height="match_parent"
    android:background="?attr/colorSurface"
    tools:context=".AraclarFragment">

    <androidx.constraintlayout.widget.ConstraintLayout
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:paddingHorizontal="@dimen/card_margin_h"
        android:paddingBottom="@dimen/screen_bottom_pad">

        <!-- Header Card -->
        <com.google.android.material.card.MaterialCardView
            android:id="@+id/card_tools_header"
            android:layout_width="0dp"
            android:layout_height="wrap_content"
            android:layout_marginTop="@dimen/screen_padding_v"
            app:cardBackgroundColor="?attr/colorSurfaceContainer"
            app:cardCornerRadius="@dimen/card_radius_md"
            app:cardElevation="2dp"
            app:layout_constraintEnd_toEndOf="parent"
            app:layout_constraintStart_toStartOf="parent"
            app:layout_constraintTop_toTopOf="parent"
            app:layout_constraintWidth_max="@dimen/content_max_width"
            app:strokeColor="@color/card_stroke"
            app:strokeWidth="1dp">

            <LinearLayout
                android:id="@+id/header_layout"
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:gravity="center_vertical"
                android:orientation="horizontal"
                android:paddingHorizontal="@dimen/card_padding_compact"
                android:paddingVertical="10dp">

                <ImageView
                    android:id="@+id/btn_location"
                    android:layout_width="@dimen/icon_box_md"
                    android:layout_height="@dimen/icon_box_md"
                    android:background="@drawable/bg_tool_icon"
                    android:clickable="true"
                    android:contentDescription="@string/select_location"
                    android:focusable="true"
                    android:foreground="?attr/selectableItemBackgroundBorderless"
                    android:padding="9dp"
                    android:src="@drawable/ic_location_rounded"
                    app:tint="?attr/colorSecondary" />

                <LinearLayout
                    android:layout_width="0dp"
                    android:layout_height="wrap_content"
                    android:layout_marginHorizontal="10dp"
                    android:layout_weight="1"
                    android:gravity="center"
                    android:orientation="vertical">

                    <TextView
                        android:id="@+id/tools_title"
                        android:layout_width="wrap_content"
                        android:layout_height="wrap_content"
                        android:gravity="center"
                        android:text="@string/tools_main_title"
                        android:textColor="?attr/colorPrimary"
                        android:textSize="@dimen/text_title_lg"
                        android:textStyle="bold" />

                    <TextView
                        android:id="@+id/tools_subtitle"
                        android:layout_width="wrap_content"
                        android:layout_height="wrap_content"
                        android:layout_marginTop="2dp"
                        android:gravity="center"
                        android:text="@string/tools_subtitle"
                        android:textColor="?attr/colorOnSurfaceVariant"
                        android:textSize="@dimen/text_caption" />
                </LinearLayout>

                <ImageView
                    android:id="@+id/btn_settings"
                    android:layout_width="@dimen/icon_box_md"
                    android:layout_height="@dimen/icon_box_md"
                    android:background="@drawable/bg_tool_icon"
                    android:clickable="true"
                    android:contentDescription="@string/nav_change_language"
                    android:focusable="true"
                    android:foreground="?attr/selectableItemBackgroundBorderless"
                    android:padding="9dp"
                    android:src="@drawable/ic_settings_rounded"
                    app:tint="?attr/colorSecondary" />
            </LinearLayout>
        </com.google.android.material.card.MaterialCardView>

        <!-- Hero Feature Card: En Yakın Cami -->
        <com.google.android.material.card.MaterialCardView
            android:id="@+id/card_nearest_mosque"
            android:layout_width="0dp"
            android:layout_height="wrap_content"
            android:layout_marginTop="@dimen/card_margin_v"
            android:clickable="true"
            android:focusable="true"
            app:cardCornerRadius="@dimen/card_radius_lg"
            app:cardElevation="4dp"
            app:layout_constraintEnd_toEndOf="parent"
            app:layout_constraintStart_toStartOf="parent"
            app:layout_constraintTop_toBottomOf="@id/card_tools_header"
            app:layout_constraintWidth_max="@dimen/content_max_width"
            app:strokeColor="@color/card_stroke"
            app:strokeWidth="1dp">

            <androidx.constraintlayout.widget.ConstraintLayout
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:background="@drawable/bg_dark_gradient_card"
                android:padding="@dimen/card_padding">

                <ImageView
                    android:id="@+id/img_mosque_hero"
                    android:layout_width="@dimen/icon_box_lg"
                    android:layout_height="@dimen/icon_box_lg"
                    android:background="@drawable/bg_hero_icon"
                    android:contentDescription="@null"
                    android:padding="11dp"
                    android:src="@drawable/ic_mosque"
                    app:layout_constraintStart_toStartOf="parent"
                    app:layout_constraintTop_toTopOf="parent"
                    app:tint="@color/gold" />

                <TextView
                    android:id="@+id/txt_mosque_title"
                    android:layout_width="0dp"
                    android:layout_height="wrap_content"
                    android:layout_marginStart="14dp"
                    android:text="@string/tool_nearest_mosque"
                    android:textColor="@color/white"
                    android:textSize="@dimen/text_title_lg"
                    android:textStyle="bold"
                    app:layout_constraintEnd_toEndOf="parent"
                    app:layout_constraintStart_toEndOf="@id/img_mosque_hero"
                    app:layout_constraintTop_toTopOf="@id/img_mosque_hero" />

                <TextView
                    android:id="@+id/txt_mosque_desc"
                    android:layout_width="0dp"
                    android:layout_height="wrap_content"
                    android:layout_marginStart="14dp"
                    android:layout_marginTop="4dp"
                    android:alpha="0.82"
                    android:text="@string/tool_nearest_mosque_desc"
                    android:textColor="@color/white"
                    android:textSize="@dimen/text_body_sm"
                    app:layout_constraintEnd_toEndOf="parent"
                    app:layout_constraintStart_toEndOf="@id/img_mosque_hero"
                    app:layout_constraintTop_toBottomOf="@id/txt_mosque_title" />

                <com.google.android.material.button.MaterialButton
                    android:id="@+id/btn_open_maps"
                    android:layout_width="wrap_content"
                    android:layout_height="wrap_content"
                    android:layout_marginTop="12dp"
                    android:backgroundTint="@color/gold"
                    android:minHeight="@dimen/btn_height_sm"
                    android:text="@string/fab_nearest_mosque"
                    android:textColor="@color/deep_charcoal"
                    android:textSize="@dimen/text_body_sm"
                    app:cornerRadius="@dimen/card_radius_sm"
                    app:icon="@drawable/ic_explore_24"
                    app:iconTint="@color/deep_charcoal"
                    app:layout_constraintStart_toStartOf="@id/txt_mosque_desc"
                    app:layout_constraintTop_toBottomOf="@id/txt_mosque_desc" />

            </androidx.constraintlayout.widget.ConstraintLayout>
        </com.google.android.material.card.MaterialCardView>

        <!-- Tools Grid (2 Columns, Flexible Height) -->
        <LinearLayout
            android:id="@+id/tools_grid_container"
            android:layout_width="0dp"
            android:layout_height="wrap_content"
            android:layout_marginTop="8dp"
            android:orientation="vertical"
            app:layout_constraintEnd_toEndOf="parent"
            app:layout_constraintStart_toStartOf="parent"
            app:layout_constraintTop_toBottomOf="@id/card_nearest_mosque"
            app:layout_constraintWidth_max="@dimen/content_max_width">

            <!-- Row 1 -->
            <LinearLayout
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:baselineAligned="false"
                android:orientation="horizontal">

                <com.google.android.material.card.MaterialCardView
                    android:id="@+id/card_esma"
                    android:layout_width="0dp"
                    android:layout_height="wrap_content"
                    android:layout_marginEnd="5dp"
                    android:layout_marginVertical="5dp"
                    android:layout_weight="1"
                    android:clickable="true"
                    android:focusable="true"
                    app:cardBackgroundColor="?attr/colorSurfaceContainer"
                    app:cardCornerRadius="@dimen/card_radius_md"
                    app:cardElevation="2dp"
                    app:strokeColor="@color/card_stroke"
                    app:strokeWidth="1dp">

                    <LinearLayout
                        android:layout_width="match_parent"
                        android:layout_height="wrap_content"
                        android:gravity="center"
                        android:minHeight="@dimen/tool_card_min_height"
                        android:orientation="vertical"
                        android:paddingHorizontal="10dp"
                        android:paddingVertical="12dp">

                        <ImageView
                            android:layout_width="@dimen/tool_card_icon_size"
                            android:layout_height="@dimen/tool_card_icon_size"
                            android:background="@drawable/bg_tool_icon"
                            android:contentDescription="@null"
                            android:padding="@dimen/tool_card_icon_pad"
                            android:src="@drawable/ic_diamond"
                            app:tint="?attr/colorSecondary" />

                        <TextView
                            android:layout_width="match_parent"
                            android:layout_height="wrap_content"
                            android:layout_marginTop="8dp"
                            android:ellipsize="end"
                            android:gravity="center"
                            android:maxLines="2"
                            android:text="@string/tool_esma"
                            android:textColor="?attr/colorPrimary"
                            android:textSize="@dimen/text_body_md"
                            android:textStyle="bold"
                            app:autoSizeMaxTextSize="@dimen/text_body_md"
                            app:autoSizeMinTextSize="11sp"
                            app:autoSizeTextType="uniform" />
                    </LinearLayout>
                </com.google.android.material.card.MaterialCardView>

                <com.google.android.material.card.MaterialCardView
                    android:id="@+id/card_namaz_rehberi"
                    android:layout_width="0dp"
                    android:layout_height="wrap_content"
                    android:layout_marginStart="5dp"
                    android:layout_marginVertical="5dp"
                    android:layout_weight="1"
                    android:clickable="true"
                    android:focusable="true"
                    app:cardBackgroundColor="?attr/colorSurfaceContainer"
                    app:cardCornerRadius="@dimen/card_radius_md"
                    app:cardElevation="2dp"
                    app:strokeColor="@color/card_stroke"
                    app:strokeWidth="1dp">

                    <LinearLayout
                        android:layout_width="match_parent"
                        android:layout_height="wrap_content"
                        android:gravity="center"
                        android:minHeight="@dimen/tool_card_min_height"
                        android:orientation="vertical"
                        android:paddingHorizontal="10dp"
                        android:paddingVertical="12dp">

                        <ImageView
                            android:layout_width="@dimen/tool_card_icon_size"
                            android:layout_height="@dimen/tool_card_icon_size"
                            android:background="@drawable/bg_tool_icon"
                            android:contentDescription="@null"
                            android:padding="@dimen/tool_card_icon_pad"
                            android:src="@drawable/ic_pray"
                            app:tint="?attr/colorSecondary" />

                        <TextView
                            android:layout_width="match_parent"
                            android:layout_height="wrap_content"
                            android:layout_marginTop="8dp"
                            android:ellipsize="end"
                            android:gravity="center"
                            android:maxLines="2"
                            android:text="@string/tool_namaz_rehberi"
                            android:textColor="?attr/colorPrimary"
                            android:textSize="@dimen/text_body_md"
                            android:textStyle="bold"
                            app:autoSizeMaxTextSize="@dimen/text_body_md"
                            app:autoSizeMinTextSize="11sp"
                            app:autoSizeTextType="uniform" />
                    </LinearLayout>
                </com.google.android.material.card.MaterialCardView>
            </LinearLayout>

            <!-- Row 2 -->
            <LinearLayout
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:baselineAligned="false"
                android:orientation="horizontal">

                <com.google.android.material.card.MaterialCardView
                    android:id="@+id/card_zikirmatik"
                    android:layout_width="0dp"
                    android:layout_height="wrap_content"
                    android:layout_marginEnd="5dp"
                    android:layout_marginVertical="5dp"
                    android:layout_weight="1"
                    android:clickable="true"
                    android:focusable="true"
                    app:cardBackgroundColor="?attr/colorSurfaceContainer"
                    app:cardCornerRadius="@dimen/card_radius_md"
                    app:cardElevation="2dp"
                    app:strokeColor="@color/card_stroke"
                    app:strokeWidth="1dp">

                    <LinearLayout
                        android:layout_width="match_parent"
                        android:layout_height="wrap_content"
                        android:gravity="center"
                        android:minHeight="@dimen/tool_card_min_height"
                        android:orientation="vertical"
                        android:paddingHorizontal="10dp"
                        android:paddingVertical="12dp">

                        <ImageView
                            android:layout_width="@dimen/tool_card_icon_size"
                            android:layout_height="@dimen/tool_card_icon_size"
                            android:background="@drawable/bg_tool_icon"
                            android:contentDescription="@null"
                            android:padding="@dimen/tool_card_icon_pad"
                            android:src="@drawable/ic_touch"
                            app:tint="?attr/colorSecondary" />

                        <TextView
                            android:layout_width="match_parent"
                            android:layout_height="wrap_content"
                            android:layout_marginTop="8dp"
                            android:ellipsize="end"
                            android:gravity="center"
                            android:maxLines="2"
                            android:text="@string/tool_zikirmatik"
                            android:textColor="?attr/colorPrimary"
                            android:textSize="@dimen/text_body_md"
                            android:textStyle="bold"
                            app:autoSizeMaxTextSize="@dimen/text_body_md"
                            app:autoSizeMinTextSize="11sp"
                            app:autoSizeTextType="uniform" />
                    </LinearLayout>
                </com.google.android.material.card.MaterialCardView>

                <com.google.android.material.card.MaterialCardView
                    android:id="@+id/card_dini_gunler"
                    android:layout_width="0dp"
                    android:layout_height="wrap_content"
                    android:layout_marginStart="5dp"
                    android:layout_marginVertical="5dp"
                    android:layout_weight="1"
                    android:clickable="true"
                    android:focusable="true"
                    app:cardBackgroundColor="?attr/colorSurfaceContainer"
                    app:cardCornerRadius="@dimen/card_radius_md"
                    app:cardElevation="2dp"
                    app:strokeColor="@color/card_stroke"
                    app:strokeWidth="1dp">

                    <LinearLayout
                        android:layout_width="match_parent"
                        android:layout_height="wrap_content"
                        android:gravity="center"
                        android:minHeight="@dimen/tool_card_min_height"
                        android:orientation="vertical"
                        android:paddingHorizontal="10dp"
                        android:paddingVertical="12dp">

                        <ImageView
                            android:layout_width="@dimen/tool_card_icon_size"
                            android:layout_height="@dimen/tool_card_icon_size"
                            android:background="@drawable/bg_tool_icon"
                            android:contentDescription="@null"
                            android:padding="@dimen/tool_card_icon_pad"
                            android:src="@drawable/ic_dini_gunler"
                            app:tint="?attr/colorSecondary" />

                        <TextView
                            android:layout_width="match_parent"
                            android:layout_height="wrap_content"
                            android:layout_marginTop="8dp"
                            android:ellipsize="end"
                            android:gravity="center"
                            android:maxLines="2"
                            android:text="@string/tool_dini_gunler"
                            android:textColor="?attr/colorPrimary"
                            android:textSize="@dimen/text_body_md"
                            android:textStyle="bold"
                            app:autoSizeMaxTextSize="@dimen/text_body_md"
                            app:autoSizeMinTextSize="11sp"
                            app:autoSizeTextType="uniform" />
                    </LinearLayout>
                </com.google.android.material.card.MaterialCardView>
            </LinearLayout>

            <!-- Row 3 -->
            <LinearLayout
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:baselineAligned="false"
                android:orientation="horizontal">

                <com.google.android.material.card.MaterialCardView
                    android:id="@+id/card_aylik_vakitler"
                    android:layout_width="0dp"
                    android:layout_height="wrap_content"
                    android:layout_marginEnd="5dp"
                    android:layout_marginVertical="5dp"
                    android:layout_weight="1"
                    android:clickable="true"
                    android:focusable="true"
                    app:cardBackgroundColor="?attr/colorSurfaceContainer"
                    app:cardCornerRadius="@dimen/card_radius_md"
                    app:cardElevation="2dp"
                    app:strokeColor="@color/card_stroke"
                    app:strokeWidth="1dp">

                    <LinearLayout
                        android:layout_width="match_parent"
                        android:layout_height="wrap_content"
                        android:gravity="center"
                        android:minHeight="@dimen/tool_card_min_height"
                        android:orientation="vertical"
                        android:paddingHorizontal="10dp"
                        android:paddingVertical="12dp">

                        <ImageView
                            android:layout_width="@dimen/tool_card_icon_size"
                            android:layout_height="@dimen/tool_card_icon_size"
                            android:background="@drawable/bg_tool_icon"
                            android:contentDescription="@null"
                            android:padding="@dimen/tool_card_icon_pad"
                            android:src="@drawable/ic_aylik_vakitler"
                            app:tint="?attr/colorSecondary" />

                        <TextView
                            android:layout_width="match_parent"
                            android:layout_height="wrap_content"
                            android:layout_marginTop="8dp"
                            android:ellipsize="end"
                            android:gravity="center"
                            android:maxLines="2"
                            android:text="@string/tool_aylik_vakitler"
                            android:textColor="?attr/colorPrimary"
                            android:textSize="@dimen/text_body_md"
                            android:textStyle="bold"
                            app:autoSizeMaxTextSize="@dimen/text_body_md"
                            app:autoSizeMinTextSize="11sp"
                            app:autoSizeTextType="uniform" />
                    </LinearLayout>
                </com.google.android.material.card.MaterialCardView>

                <com.google.android.material.card.MaterialCardView
                    android:id="@+id/card_zekat"
                    android:layout_width="0dp"
                    android:layout_height="wrap_content"
                    android:layout_marginStart="5dp"
                    android:layout_marginVertical="5dp"
                    android:layout_weight="1"
                    android:clickable="true"
                    android:focusable="true"
                    app:cardBackgroundColor="?attr/colorSurfaceContainer"
                    app:cardCornerRadius="@dimen/card_radius_md"
                    app:cardElevation="2dp"
                    app:strokeColor="@color/card_stroke"
                    app:strokeWidth="1dp">

                    <LinearLayout
                        android:layout_width="match_parent"
                        android:layout_height="wrap_content"
                        android:gravity="center"
                        android:minHeight="@dimen/tool_card_min_height"
                        android:orientation="vertical"
                        android:paddingHorizontal="10dp"
                        android:paddingVertical="12dp">

                        <ImageView
                            android:layout_width="@dimen/tool_card_icon_size"
                            android:layout_height="@dimen/tool_card_icon_size"
                            android:background="@drawable/bg_tool_icon"
                            android:contentDescription="@null"
                            android:padding="@dimen/tool_card_icon_pad"
                            android:src="@drawable/ic_calculator"
                            app:tint="?attr/colorSecondary" />

                        <TextView
                            android:layout_width="match_parent"
                            android:layout_height="wrap_content"
                            android:layout_marginTop="8dp"
                            android:ellipsize="end"
                            android:gravity="center"
                            android:maxLines="2"
                            android:text="@string/tool_zekat"
                            android:textColor="?attr/colorPrimary"
                            android:textSize="@dimen/text_body_md"
                            android:textStyle="bold"
                            app:autoSizeMaxTextSize="@dimen/text_body_md"
                            app:autoSizeMinTextSize="11sp"
                            app:autoSizeTextType="uniform" />
                    </LinearLayout>
                </com.google.android.material.card.MaterialCardView>
            </LinearLayout>

            <!-- Row 4 -->
            <LinearLayout
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:baselineAligned="false"
                android:orientation="horizontal">

                <com.google.android.material.card.MaterialCardView
                    android:id="@+id/card_dualar"
                    android:layout_width="0dp"
                    android:layout_height="wrap_content"
                    android:layout_marginEnd="5dp"
                    android:layout_marginVertical="5dp"
                    android:layout_weight="1"
                    android:clickable="true"
                    android:focusable="true"
                    app:cardBackgroundColor="?attr/colorSurfaceContainer"
                    app:cardCornerRadius="@dimen/card_radius_md"
                    app:cardElevation="2dp"
                    app:strokeColor="@color/card_stroke"
                    app:strokeWidth="1dp">

                    <LinearLayout
                        android:layout_width="match_parent"
                        android:layout_height="wrap_content"
                        android:gravity="center"
                        android:minHeight="@dimen/tool_card_min_height"
                        android:orientation="vertical"
                        android:paddingHorizontal="10dp"
                        android:paddingVertical="12dp">

                        <ImageView
                            android:layout_width="@dimen/tool_card_icon_size"
                            android:layout_height="@dimen/tool_card_icon_size"
                            android:background="@drawable/bg_tool_icon"
                            android:contentDescription="@null"
                            android:padding="@dimen/tool_card_icon_pad"
                            android:src="@drawable/ic_dua_hands"
                            app:tint="?attr/colorSecondary" />

                        <TextView
                            android:layout_width="match_parent"
                            android:layout_height="wrap_content"
                            android:layout_marginTop="8dp"
                            android:ellipsize="end"
                            android:gravity="center"
                            android:maxLines="2"
                            android:text="@string/tool_dualar"
                            android:textColor="?attr/colorPrimary"
                            android:textSize="@dimen/text_body_md"
                            android:textStyle="bold"
                            app:autoSizeMaxTextSize="@dimen/text_body_md"
                            app:autoSizeMinTextSize="11sp"
                            app:autoSizeTextType="uniform" />
                    </LinearLayout>
                </com.google.android.material.card.MaterialCardView>

                <com.google.android.material.card.MaterialCardView
                    android:id="@+id/card_notifications"
                    android:layout_width="0dp"
                    android:layout_height="wrap_content"
                    android:layout_marginStart="5dp"
                    android:layout_marginVertical="5dp"
                    android:layout_weight="1"
                    android:clickable="true"
                    android:focusable="true"
                    app:cardBackgroundColor="?attr/colorSurfaceContainer"
                    app:cardCornerRadius="@dimen/card_radius_md"
                    app:cardElevation="2dp"
                    app:strokeColor="@color/card_stroke"
                    app:strokeWidth="1dp">

                    <LinearLayout
                        android:layout_width="match_parent"
                        android:layout_height="wrap_content"
                        android:gravity="center"
                        android:minHeight="@dimen/tool_card_min_height"
                        android:orientation="vertical"
                        android:paddingHorizontal="10dp"
                        android:paddingVertical="12dp">

                        <ImageView
                            android:layout_width="@dimen/tool_card_icon_size"
                            android:layout_height="@dimen/tool_card_icon_size"
                            android:background="@drawable/bg_tool_icon"
                            android:contentDescription="@null"
                            android:padding="@dimen/tool_card_icon_pad"
                            android:src="@drawable/ic_notifications"
                            app:tint="?attr/colorSecondary" />

                        <TextView
                            android:layout_width="match_parent"
                            android:layout_height="wrap_content"
                            android:layout_marginTop="8dp"
                            android:ellipsize="end"
                            android:gravity="center"
                            android:maxLines="2"
                            android:text="@string/nav_notifications"
                            android:textColor="?attr/colorPrimary"
                            android:textSize="@dimen/text_body_md"
                            android:textStyle="bold"
                            app:autoSizeMaxTextSize="@dimen/text_body_md"
                            app:autoSizeMinTextSize="11sp"
                            app:autoSizeTextType="uniform" />
                    </LinearLayout>
                </com.google.android.material.card.MaterialCardView>
            </LinearLayout>

            <!-- Row 5 -->
            <LinearLayout
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:baselineAligned="false"
                android:orientation="horizontal">

                <com.google.android.material.card.MaterialCardView
                    android:id="@+id/card_namaz_takip"
                    android:layout_width="0dp"
                    android:layout_height="wrap_content"
                    android:layout_marginEnd="5dp"
                    android:layout_marginVertical="5dp"
                    android:layout_weight="1"
                    android:clickable="true"
                    android:focusable="true"
                    app:cardBackgroundColor="?attr/colorSurfaceContainer"
                    app:cardCornerRadius="@dimen/card_radius_md"
                    app:cardElevation="2dp"
                    app:strokeColor="@color/card_stroke"
                    app:strokeWidth="1dp">

                    <LinearLayout
                        android:layout_width="match_parent"
                        android:layout_height="wrap_content"
                        android:gravity="center"
                        android:minHeight="@dimen/tool_card_min_height"
                        android:orientation="vertical"
                        android:paddingHorizontal="10dp"
                        android:paddingVertical="12dp">

                        <ImageView
                            android:layout_width="@dimen/tool_card_icon_size"
                            android:layout_height="@dimen/tool_card_icon_size"
                            android:background="@drawable/bg_tool_icon"
                            android:contentDescription="@null"
                            android:padding="@dimen/tool_card_icon_pad"
                            android:src="@drawable/ic_pray"
                            app:tint="?attr/colorSecondary" />

                        <TextView
                            android:layout_width="match_parent"
                            android:layout_height="wrap_content"
                            android:layout_marginTop="8dp"
                            android:ellipsize="end"
                            android:gravity="center"
                            android:maxLines="2"
                            android:text="@string/tool_namaz_takip"
                            android:textColor="?attr/colorPrimary"
                            android:textSize="@dimen/text_body_md"
                            android:textStyle="bold"
                            app:autoSizeMaxTextSize="@dimen/text_body_md"
                            app:autoSizeMinTextSize="11sp"
                            app:autoSizeTextType="uniform" />
                    </LinearLayout>
                </com.google.android.material.card.MaterialCardView>

                <com.google.android.material.card.MaterialCardView
                    android:id="@+id/card_kaza_takip"
                    android:layout_width="0dp"
                    android:layout_height="wrap_content"
                    android:layout_marginStart="5dp"
                    android:layout_marginVertical="5dp"
                    android:layout_weight="1"
                    android:clickable="true"
                    android:focusable="true"
                    app:cardBackgroundColor="?attr/colorSurfaceContainer"
                    app:cardCornerRadius="@dimen/card_radius_md"
                    app:cardElevation="2dp"
                    app:strokeColor="@color/card_stroke"
                    app:strokeWidth="1dp">

                    <LinearLayout
                        android:layout_width="match_parent"
                        android:layout_height="wrap_content"
                        android:gravity="center"
                        android:minHeight="@dimen/tool_card_min_height"
                        android:orientation="vertical"
                        android:paddingHorizontal="10dp"
                        android:paddingVertical="12dp">

                        <ImageView
                            android:layout_width="@dimen/tool_card_icon_size"
                            android:layout_height="@dimen/tool_card_icon_size"
                            android:background="@drawable/bg_tool_icon"
                            android:contentDescription="@null"
                            android:padding="@dimen/tool_card_icon_pad"
                            android:src="@drawable/ic_calendar_event"
                            app:tint="?attr/colorSecondary" />

                        <TextView
                            android:layout_width="match_parent"
                            android:layout_height="wrap_content"
                            android:layout_marginTop="8dp"
                            android:ellipsize="end"
                            android:gravity="center"
                            android:maxLines="2"
                            android:text="@string/tool_kaza_takip"
                            android:textColor="?attr/colorPrimary"
                            android:textSize="@dimen/text_body_md"
                            android:textStyle="bold"
                            app:autoSizeMaxTextSize="@dimen/text_body_md"
                            app:autoSizeMinTextSize="11sp"
                            app:autoSizeTextType="uniform" />
                    </LinearLayout>
                </com.google.android.material.card.MaterialCardView>
            </LinearLayout>
        </LinearLayout>

        <!-- Günün Duası Card -->
        <com.google.android.material.card.MaterialCardView
            android:id="@+id/card_araclar_daily_dua"
            android:layout_width="0dp"
            android:layout_height="wrap_content"
            android:layout_marginTop="@dimen/card_margin_v"
            android:clickable="true"
            android:focusable="true"
            app:cardCornerRadius="@dimen/card_radius_lg"
            app:cardElevation="4dp"
            app:layout_constraintEnd_toEndOf="parent"
            app:layout_constraintStart_toStartOf="parent"
            app:layout_constraintTop_toBottomOf="@id/tools_grid_container"
            app:layout_constraintWidth_max="@dimen/content_max_width"
            app:strokeColor="@color/card_stroke"
            app:strokeWidth="1dp">

            <LinearLayout
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:background="@drawable/bg_dark_gradient_card"
                android:orientation="vertical"
                android:padding="@dimen/card_padding">

                <LinearLayout
                    android:layout_width="match_parent"
                    android:layout_height="wrap_content"
                    android:gravity="center_vertical"
                    android:orientation="horizontal">

                    <ImageView
                        android:layout_width="@dimen/icon_box_sm"
                        android:layout_height="@dimen/icon_box_sm"
                        android:background="@drawable/bg_hero_icon"
                        android:contentDescription="@null"
                        android:padding="7dp"
                        android:src="@drawable/ic_dua_hands"
                        app:tint="@color/gold" />

                    <TextView
                        android:id="@+id/dua_title"
                        android:layout_width="0dp"
                        android:layout_height="wrap_content"
                        android:layout_marginStart="10dp"
                        android:layout_weight="1"
                        android:text="@string/gunun_duasi_title"
                        android:textColor="@color/white"
                        android:textSize="@dimen/text_title_lg"
                        android:textStyle="bold" />

                    <ImageView
                        android:id="@+id/btn_araclar_refresh_dua"
                        android:layout_width="@dimen/action_btn_size"
                        android:layout_height="@dimen/action_btn_size"
                        android:background="?attr/selectableItemBackgroundBorderless"
                        android:clickable="true"
                        android:contentDescription="@string/gunun_duasi_title"
                        android:focusable="true"
                        android:padding="@dimen/action_btn_pad"
                        android:src="@drawable/ic_refresh"
                        app:tint="@color/gold" />
                </LinearLayout>

                <TextView
                    android:id="@+id/dua_arabic"
                    android:layout_width="match_parent"
                    android:layout_height="wrap_content"
                    android:layout_marginTop="14dp"
                    android:gravity="center"
                    android:lineSpacingExtra="6dp"
                    android:text="@string/gunun_duasi_arabic"
                    android:textColor="@color/gold"
                    android:textSize="@dimen/text_arabic_lg" />

                <TextView
                    android:id="@+id/dua_turkish"
                    android:layout_width="match_parent"
                    android:layout_height="wrap_content"
                    android:layout_marginTop="10dp"
                    android:alpha="0.88"
                    android:gravity="center"
                    android:lineSpacingExtra="3dp"
                    android:text="@string/gunun_duasi_turkish"
                    android:textColor="@color/white"
                    android:textSize="@dimen/text_body_md"
                    android:textStyle="italic" />

                <TextView
                    android:id="@+id/txt_araclar_dua_source"
                    android:layout_width="match_parent"
                    android:layout_height="wrap_content"
                    android:layout_marginTop="8dp"
                    android:alpha="0.85"
                    android:gravity="center"
                    android:textColor="@color/gold"
                    android:textSize="@dimen/text_caption"
                    android:visibility="gone" />
            </LinearLayout>
        </com.google.android.material.card.MaterialCardView>

    </androidx.constraintlayout.widget.ConstraintLayout>
</androidx.core.widget.NestedScrollView>
```

---
## 5. Adım 4: İkincil Sayfalar — Grup A

### 5.1 `app/src/main/res/layout/activity_surah_detail.xml`
> **Yapılan İyileştirmeler:** Üst karttaki 5 ikon (`btn_back`, `btn_reciter`, `btn_text_settings`, `btn_prev_surah`, `btn_next_surah`) dar ekranlarda `@dimen/header_action_btn_size` ile küçülerek sure başlığına yer açar. Mini oynatıcı (`mini_player_card`) da aynı şekilde dar ekranlarda taşmaz.

```xml
<?xml version="1.0" encoding="utf-8"?>
<androidx.constraintlayout.widget.ConstraintLayout xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:app="http://schemas.android.com/apk/res-auto"
    android:layout_width="match_parent"
    android:layout_height="match_parent"
    android:background="?attr/colorSurface">

    <com.google.android.material.card.MaterialCardView
        android:id="@+id/surah_header"
        android:layout_width="0dp"
        android:layout_height="wrap_content"
        android:layout_marginHorizontal="@dimen/card_margin_h"
        android:layout_marginTop="@dimen/screen_padding_v"
        app:cardCornerRadius="@dimen/card_radius_lg"
        app:cardElevation="4dp"
        app:layout_constraintEnd_toEndOf="parent"
        app:layout_constraintStart_toStartOf="parent"
        app:layout_constraintTop_toTopOf="parent"
        app:layout_constraintWidth_max="@dimen/content_max_width"
        app:strokeColor="@color/card_stroke"
        app:strokeWidth="1dp">

        <LinearLayout
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:background="@drawable/bg_dark_gradient_card"
            android:gravity="center_vertical"
            android:orientation="horizontal"
            android:paddingHorizontal="10dp"
            android:paddingVertical="10dp">

            <ImageView
                android:id="@+id/btn_back"
                android:layout_width="@dimen/header_action_btn_size"
                android:layout_height="@dimen/header_action_btn_size"
                android:background="@drawable/bg_hero_icon"
                android:clickable="true"
                android:contentDescription="@string/desc_back"
                android:focusable="true"
                android:foreground="?attr/selectableItemBackgroundBorderless"
                android:padding="@dimen/header_action_btn_pad"
                android:src="@drawable/ic_back_arrow"
                app:tint="@color/gold" />

            <LinearLayout
                android:id="@+id/surah_title_container"
                android:layout_width="0dp"
                android:layout_height="wrap_content"
                android:layout_marginHorizontal="8dp"
                android:layout_weight="1"
                android:gravity="center"
                android:orientation="vertical">

                <TextView
                    android:id="@+id/txt_surah_name_main"
                    android:layout_width="match_parent"
                    android:layout_height="wrap_content"
                    android:ellipsize="end"
                    android:gravity="center"
                    android:maxLines="1"
                    android:text="@string/surah_detail_title"
                    android:textColor="@color/white"
                    android:textSize="@dimen/text_header_title"
                    android:textStyle="bold"
                    app:autoSizeMaxTextSize="@dimen/text_header_title"
                    app:autoSizeMinTextSize="13sp"
                    app:autoSizeTextType="uniform" />

                <TextView
                    android:id="@+id/txt_surah_subtitle"
                    android:layout_width="match_parent"
                    android:layout_height="wrap_content"
                    android:layout_marginTop="2dp"
                    android:ellipsize="end"
                    android:gravity="center"
                    android:maxLines="1"
                    android:textColor="@color/gold"
                    android:textSize="@dimen/text_caption"
                    android:visibility="gone" />
            </LinearLayout>

            <ImageView
                android:id="@+id/btn_reciter"
                android:layout_width="@dimen/header_action_btn_size"
                android:layout_height="@dimen/header_action_btn_size"
                android:layout_marginEnd="4dp"
                android:background="@drawable/bg_hero_icon"
                android:clickable="true"
                android:contentDescription="@string/quran_reciter_select"
                android:focusable="true"
                android:foreground="?attr/selectableItemBackgroundBorderless"
                android:padding="@dimen/header_action_btn_pad"
                android:src="@drawable/ic_volume_up"
                app:tint="@color/gold" />

            <TextView
                android:id="@+id/btn_text_settings"
                android:layout_width="@dimen/header_action_btn_size"
                android:layout_height="@dimen/header_action_btn_size"
                android:layout_marginEnd="4dp"
                android:background="@drawable/bg_hero_icon"
                android:clickable="true"
                android:contentDescription="@string/quran_text_settings"
                android:focusable="true"
                android:foreground="?attr/selectableItemBackgroundBorderless"
                android:gravity="center"
                android:text="@string/placeholder_aa"
                android:textColor="@color/gold"
                android:textSize="@dimen/text_body_sm"
                android:textStyle="bold" />

            <ImageView
                android:id="@+id/btn_prev_surah"
                android:layout_width="@dimen/header_action_btn_size"
                android:layout_height="@dimen/header_action_btn_size"
                android:layout_marginEnd="4dp"
                android:background="@drawable/bg_hero_icon"
                android:clickable="true"
                android:contentDescription="@string/desc_prev_surah"
                android:focusable="true"
                android:foreground="?attr/selectableItemBackgroundBorderless"
                android:padding="@dimen/header_action_btn_pad"
                android:src="@drawable/ic_back_arrow"
                app:tint="@color/gold" />

            <ImageView
                android:id="@+id/btn_next_surah"
                android:layout_width="@dimen/header_action_btn_size"
                android:layout_height="@dimen/header_action_btn_size"
                android:background="@drawable/bg_hero_icon"
                android:clickable="true"
                android:contentDescription="@string/desc_next_surah"
                android:focusable="true"
                android:foreground="?attr/selectableItemBackgroundBorderless"
                android:padding="@dimen/header_action_btn_pad"
                android:src="@drawable/ic_forward_arrow"
                app:tint="@color/gold" />
        </LinearLayout>
    </com.google.android.material.card.MaterialCardView>

    <androidx.recyclerview.widget.RecyclerView
        android:id="@+id/rv_verses"
        android:layout_width="0dp"
        android:layout_height="0dp"
        android:clipToPadding="false"
        android:paddingHorizontal="@dimen/screen_padding_h"
        android:paddingTop="8dp"
        android:paddingBottom="@dimen/screen_bottom_pad"
        android:visibility="gone"
        app:layout_constraintBottom_toTopOf="@id/mini_player_card"
        app:layout_constraintEnd_toEndOf="parent"
        app:layout_constraintStart_toStartOf="parent"
        app:layout_constraintTop_toBottomOf="@id/surah_header"
        app:layout_constraintWidth_max="@dimen/content_max_width" />

    <ProgressBar
        android:id="@+id/progress_loading"
        android:layout_width="wrap_content"
        android:layout_height="wrap_content"
        android:indeterminateTint="?attr/colorSecondary"
        app:layout_constraintBottom_toBottomOf="parent"
        app:layout_constraintEnd_toEndOf="parent"
        app:layout_constraintStart_toStartOf="parent"
        app:layout_constraintTop_toBottomOf="@id/surah_header" />

    <TextView
        android:id="@+id/txt_no_content"
        android:layout_width="0dp"
        android:layout_height="wrap_content"
        android:layout_marginHorizontal="28dp"
        android:gravity="center"
        android:text="@string/surah_no_content"
        android:textColor="?attr/colorOnSurfaceVariant"
        android:textSize="@dimen/text_body_md"
        android:visibility="gone"
        app:layout_constraintBottom_toBottomOf="parent"
        app:layout_constraintEnd_toEndOf="parent"
        app:layout_constraintStart_toStartOf="parent"
        app:layout_constraintTop_toBottomOf="@id/surah_header" />

    <!-- Sabit Mini Audio Player Bar -->
    <com.google.android.material.card.MaterialCardView
        android:id="@+id/mini_player_card"
        android:layout_width="0dp"
        android:layout_height="wrap_content"
        android:layout_marginHorizontal="@dimen/card_margin_h"
        android:layout_marginBottom="@dimen/bottom_nav_margin_b"
        android:visibility="gone"
        app:cardCornerRadius="@dimen/card_radius_md"
        app:cardElevation="8dp"
        app:layout_constraintBottom_toBottomOf="parent"
        app:layout_constraintEnd_toEndOf="parent"
        app:layout_constraintStart_toStartOf="parent"
        app:layout_constraintWidth_max="@dimen/content_max_width"
        app:strokeColor="@color/gold"
        app:strokeWidth="1dp">

        <LinearLayout
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:background="@drawable/bg_dark_gradient_card"
            android:orientation="vertical"
            android:paddingHorizontal="@dimen/card_padding_compact"
            android:paddingTop="10dp"
            android:paddingBottom="8dp">

            <LinearLayout
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:gravity="center_vertical"
                android:orientation="horizontal">

                <ImageView
                    android:id="@+id/btn_mini_play_pause"
                    android:layout_width="@dimen/header_action_btn_size"
                    android:layout_height="@dimen/header_action_btn_size"
                    android:background="@drawable/bg_hero_icon"
                    android:clickable="true"
                    android:contentDescription="@string/quran_play_verse_desc"
                    android:focusable="true"
                    android:padding="@dimen/header_action_btn_pad"
                    android:src="@drawable/ic_pause"
                    app:tint="@color/gold" />

                <LinearLayout
                    android:layout_width="0dp"
                    android:layout_height="wrap_content"
                    android:layout_marginHorizontal="8dp"
                    android:layout_weight="1"
                    android:orientation="vertical">

                    <TextView
                        android:id="@+id/txt_mini_title"
                        android:layout_width="wrap_content"
                        android:layout_height="wrap_content"
                        android:ellipsize="end"
                        android:maxLines="1"
                        android:textColor="@color/white"
                        android:textSize="@dimen/text_body_sm"
                        android:textStyle="bold" />

                    <TextView
                        android:id="@+id/txt_mini_reciter"
                        android:layout_width="wrap_content"
                        android:layout_height="wrap_content"
                        android:ellipsize="end"
                        android:maxLines="1"
                        android:textColor="@color/gold"
                        android:textSize="@dimen/text_micro" />
                </LinearLayout>

                <TextView
                    android:id="@+id/btn_mini_repeat"
                    android:layout_width="wrap_content"
                    android:layout_height="@dimen/icon_box_sm"
                    android:layout_marginEnd="4dp"
                    android:background="@drawable/bg_hero_icon"
                    android:clickable="true"
                    android:focusable="true"
                    android:gravity="center"
                    android:minWidth="@dimen/icon_box_sm"
                    android:paddingHorizontal="7dp"
                    android:text="@string/quran_repeat_format"
                    android:textColor="@color/gold"
                    android:textSize="@dimen/text_caption"
                    android:textStyle="bold" />

                <ImageView
                    android:id="@+id/btn_mini_prev"
                    android:layout_width="@dimen/icon_box_sm"
                    android:layout_height="@dimen/icon_box_sm"
                    android:background="?attr/selectableItemBackgroundBorderless"
                    android:clickable="true"
                    android:contentDescription="@string/desc_prev_surah"
                    android:focusable="true"
                    android:padding="5dp"
                    android:src="@drawable/ic_skip_previous"
                    app:tint="@color/white" />

                <ImageView
                    android:id="@+id/btn_mini_next"
                    android:layout_width="@dimen/icon_box_sm"
                    android:layout_height="@dimen/icon_box_sm"
                    android:background="?attr/selectableItemBackgroundBorderless"
                    android:clickable="true"
                    android:contentDescription="@string/desc_next_surah"
                    android:focusable="true"
                    android:padding="5dp"
                    android:src="@drawable/ic_skip_next"
                    app:tint="@color/white" />

                <ImageView
                    android:id="@+id/btn_mini_close"
                    android:layout_width="@dimen/icon_box_sm"
                    android:layout_height="@dimen/icon_box_sm"
                    android:background="?attr/selectableItemBackgroundBorderless"
                    android:clickable="true"
                    android:contentDescription="@string/ezan_stop_action"
                    android:focusable="true"
                    android:padding="6dp"
                    android:src="@drawable/ic_close"
                    app:tint="@color/gold" />
            </LinearLayout>

            <LinearLayout
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:layout_marginTop="4dp"
                android:gravity="center_vertical"
                android:orientation="horizontal">

                <SeekBar
                    android:id="@+id/seek_mini_audio"
                    android:layout_width="0dp"
                    android:layout_height="wrap_content"
                    android:layout_weight="1"
                    android:progressTint="@color/gold"
                    android:thumbTint="@color/gold" />

                <TextView
                    android:id="@+id/txt_mini_time"
                    android:layout_width="wrap_content"
                    android:layout_height="wrap_content"
                    android:layout_marginStart="6dp"
                    android:text="00:00 / 00:00"
                    android:textColor="@color/white"
                    android:textSize="@dimen/text_micro" />
            </LinearLayout>
        </LinearLayout>
    </com.google.android.material.card.MaterialCardView>

</androidx.constraintlayout.widget.ConstraintLayout>
```

### 5.2 `app/src/main/res/layout/activity_zikirmatik.xml`
> **Kritik İyileştirmeler:**  
> - Tüm ekran `NestedScrollView` (`fillViewport="true"`) içine alındı.  
> - Sayaç dairesi (`counter_card`) `layout_width="0dp"` + `dimensionRatio="1:1"` + `layout_constraintWidth_max="@dimen/zikir_circle_max_size"` olarak ayarlandı.  
> - `target_container` artık `match_parent` genişliğinde ve 4 buton eşit `layout_weight="1"` + `autoSizeTextType="uniform"` alıyor; dar ekranlarda asla sağdan taşmaz.  
> - `btn_reset` artık `target_container` altında düzenli konumlanır; kısa ekranlarda butonlarla üst üste binmez.

```xml
<?xml version="1.0" encoding="utf-8"?>
<androidx.core.widget.NestedScrollView xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:app="http://schemas.android.com/apk/res-auto"
    xmlns:tools="http://schemas.android.com/tools"
    android:layout_width="match_parent"
    android:layout_height="match_parent"
    android:background="@color/neutral_bg"
    android:fillViewport="true">

    <androidx.constraintlayout.widget.ConstraintLayout
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:paddingBottom="@dimen/screen_bottom_pad">

        <View
            android:id="@+id/zikir_bg_top"
            android:layout_width="0dp"
            android:layout_height="0dp"
            android:background="@drawable/bg_dark_gradient_card"
            app:layout_constraintBottom_toBottomOf="@id/card_select_zikir"
            app:layout_constraintEnd_toEndOf="parent"
            app:layout_constraintStart_toStartOf="parent"
            app:layout_constraintTop_toTopOf="parent"
            android:layout_marginBottom="-44dp" />

        <ImageView
            android:id="@+id/btn_back"
            android:layout_width="@dimen/header_btn_size"
            android:layout_height="@dimen/header_btn_size"
            android:layout_marginStart="@dimen/screen_padding_h"
            android:layout_marginTop="@dimen/screen_padding_v"
            android:background="?attr/selectableItemBackgroundBorderless"
            android:contentDescription="@string/desc_back"
            android:padding="@dimen/header_btn_padding"
            android:src="@drawable/ic_back_arrow"
            app:layout_constraintStart_toStartOf="parent"
            app:layout_constraintTop_toTopOf="parent"
            app:tint="@color/white" />

        <com.google.android.material.button.MaterialButton
            android:id="@+id/btn_tesbihat_mode"
            style="@style/Widget.Material3.Button.OutlinedButton"
            android:layout_width="wrap_content"
            android:layout_height="wrap_content"
            android:layout_marginTop="@dimen/screen_padding_v"
            android:layout_marginEnd="@dimen/screen_padding_h"
            android:minHeight="@dimen/btn_height_sm"
            android:paddingHorizontal="12dp"
            android:text="@string/tesbihat_mode_label"
            android:textAllCaps="false"
            android:textColor="@color/gold"
            android:textSize="@dimen/text_caption"
            app:cornerRadius="14dp"
            app:layout_constraintBottom_toBottomOf="@id/btn_back"
            app:layout_constraintEnd_toEndOf="parent"
            app:layout_constraintTop_toTopOf="@id/btn_back"
            app:strokeColor="@color/gold" />

        <TextView
            android:id="@+id/zikirmatik_title"
            android:layout_width="0dp"
            android:layout_height="wrap_content"
            android:layout_marginHorizontal="@dimen/screen_padding_h"
            android:layout_marginTop="8dp"
            android:gravity="center"
            android:text="@string/tool_zikirmatik"
            android:textColor="@color/secondary"
            android:textSize="@dimen/text_display_lg"
            android:textStyle="bold"
            app:layout_constraintEnd_toEndOf="parent"
            app:layout_constraintStart_toStartOf="parent"
            app:layout_constraintTop_toBottomOf="@id/btn_back"
            app:layout_constraintWidth_max="@dimen/content_max_width" />

        <!-- Target & Daily Stats -->
        <TextView
            android:id="@+id/txt_target"
            android:layout_width="wrap_content"
            android:layout_height="wrap_content"
            android:layout_marginTop="4dp"
            android:text="Hedef: 33"
            android:textColor="@color/white"
            android:textSize="@dimen/text_title_md"
            app:layout_constraintEnd_toEndOf="parent"
            app:layout_constraintStart_toStartOf="parent"
            app:layout_constraintTop_toBottomOf="@id/zikirmatik_title" />

        <TextView
            android:id="@+id/txt_zikir_stats"
            android:layout_width="0dp"
            android:layout_height="wrap_content"
            android:layout_marginHorizontal="@dimen/screen_padding_h"
            android:layout_marginTop="2dp"
            android:gravity="center"
            android:textColor="@color/gold"
            android:textSize="@dimen/text_caption"
            app:layout_constraintEnd_toEndOf="parent"
            app:layout_constraintStart_toStartOf="parent"
            app:layout_constraintTop_toBottomOf="@id/txt_target"
            app:layout_constraintWidth_max="@dimen/content_max_width" />

        <!-- Selected Zikir Card -->
        <com.google.android.material.card.MaterialCardView
            android:id="@+id/card_select_zikir"
            android:layout_width="0dp"
            android:layout_height="wrap_content"
            android:layout_marginHorizontal="@dimen/card_margin_h"
            android:layout_marginTop="12dp"
            android:clickable="true"
            android:focusable="true"
            app:cardBackgroundColor="@color/card_bg"
            app:cardCornerRadius="@dimen/card_radius_md"
            app:cardElevation="4dp"
            app:layout_constraintEnd_toEndOf="parent"
            app:layout_constraintStart_toStartOf="parent"
            app:layout_constraintTop_toBottomOf="@id/txt_zikir_stats"
            app:layout_constraintWidth_max="@dimen/content_max_width"
            app:strokeColor="@color/card_stroke"
            app:strokeWidth="1dp">

            <LinearLayout
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:gravity="center"
                android:orientation="vertical"
                android:paddingHorizontal="@dimen/card_padding_compact"
                android:paddingVertical="10dp">

                <TextView
                    android:id="@+id/txt_zikir_ar"
                    android:layout_width="match_parent"
                    android:layout_height="wrap_content"
                    android:gravity="center"
                    android:text="سُبْحَانَ اللّٰهِ"
                    android:textColor="@color/secondary"
                    android:textSize="@dimen/text_arabic_lg"
                    android:textStyle="bold" />

                <TextView
                    android:id="@+id/txt_zikir_tr"
                    android:layout_width="match_parent"
                    android:layout_height="wrap_content"
                    android:layout_marginTop="4dp"
                    android:gravity="center"
                    android:text="Subhanallah"
                    android:textColor="@color/text_primary"
                    android:textSize="@dimen/text_body_md"
                    android:textStyle="bold" />

                <TextView
                    android:layout_width="wrap_content"
                    android:layout_height="wrap_content"
                    android:layout_marginTop="3dp"
                    android:text="@string/select_zikir_title"
                    android:textColor="@color/text_muted"
                    android:textSize="@dimen/text_micro" />
            </LinearLayout>
        </com.google.android.material.card.MaterialCardView>

        <!-- Responsive Circle Tap Area -->
        <com.google.android.material.card.MaterialCardView
            android:id="@+id/counter_card"
            android:layout_width="0dp"
            android:layout_height="0dp"
            android:layout_marginTop="20dp"
            app:cardCornerRadius="200dp"
            app:cardElevation="10dp"
            app:layout_constraintDimensionRatio="1:1"
            app:layout_constraintEnd_toEndOf="parent"
            app:layout_constraintStart_toStartOf="parent"
            app:layout_constraintTop_toBottomOf="@id/card_select_zikir"
            app:layout_constraintWidth_max="@dimen/zikir_circle_max_size"
            app:layout_constraintWidth_percent="0.56"
            app:strokeWidth="0dp">

            <androidx.constraintlayout.widget.ConstraintLayout
                android:id="@+id/btn_count"
                android:layout_width="match_parent"
                android:layout_height="match_parent"
                android:background="@color/card_bg"
                android:clickable="true"
                android:focusable="true"
                android:foreground="?attr/selectableItemBackground">

                <TextView
                    android:id="@+id/txt_count"
                    android:layout_width="wrap_content"
                    android:layout_height="wrap_content"
                    android:text="0"
                    android:textColor="@color/primary"
                    android:textSize="@dimen/text_zikir_counter"
                    android:textStyle="bold"
                    app:layout_constraintBottom_toBottomOf="parent"
                    app:layout_constraintEnd_toEndOf="parent"
                    app:layout_constraintStart_toStartOf="parent"
                    app:layout_constraintTop_toTopOf="parent"
                    app:layout_constraintVertical_bias="0.44" />

                <TextView
                    android:layout_width="wrap_content"
                    android:layout_height="wrap_content"
                    android:layout_marginTop="4dp"
                    android:letterSpacing="0.2"
                    android:text="@string/zikirmatik_tap"
                    android:textColor="@color/text_muted"
                    android:textSize="@dimen/text_body_sm"
                    app:layout_constraintEnd_toEndOf="parent"
                    app:layout_constraintStart_toStartOf="parent"
                    app:layout_constraintTop_toBottomOf="@id/txt_count" />

            </androidx.constraintlayout.widget.ConstraintLayout>
        </com.google.android.material.card.MaterialCardView>

        <!-- Target Selection Buttons (Never overflows on narrow screens) -->
        <LinearLayout
            android:id="@+id/target_container"
            android:layout_width="0dp"
            android:layout_height="wrap_content"
            android:layout_marginHorizontal="@dimen/card_margin_h"
            android:layout_marginTop="20dp"
            android:orientation="horizontal"
            app:layout_constraintEnd_toEndOf="parent"
            app:layout_constraintStart_toStartOf="parent"
            app:layout_constraintTop_toBottomOf="@id/counter_card"
            app:layout_constraintWidth_max="@dimen/content_max_width">

            <com.google.android.material.button.MaterialButton
                android:id="@+id/btn_target_33"
                style="@style/Widget.Material3.Button.OutlinedButton"
                android:layout_width="0dp"
                android:layout_height="wrap_content"
                android:layout_marginEnd="4dp"
                android:layout_weight="1"
                android:maxLines="1"
                android:minWidth="0dp"
                android:minHeight="@dimen/btn_height_sm"
                android:paddingHorizontal="6dp"
                android:text="33"
                android:textSize="@dimen/text_body_sm" />

            <com.google.android.material.button.MaterialButton
                android:id="@+id/btn_target_99"
                style="@style/Widget.Material3.Button.OutlinedButton"
                android:layout_width="0dp"
                android:layout_height="wrap_content"
                android:layout_marginHorizontal="4dp"
                android:layout_weight="1"
                android:maxLines="1"
                android:minWidth="0dp"
                android:minHeight="@dimen/btn_height_sm"
                android:paddingHorizontal="6dp"
                android:text="99"
                android:textSize="@dimen/text_body_sm" />

            <com.google.android.material.button.MaterialButton
                android:id="@+id/btn_target_100"
                style="@style/Widget.Material3.Button.OutlinedButton"
                android:layout_width="0dp"
                android:layout_height="wrap_content"
                android:layout_marginHorizontal="4dp"
                android:layout_weight="1"
                android:maxLines="1"
                android:minWidth="0dp"
                android:minHeight="@dimen/btn_height_sm"
                android:paddingHorizontal="6dp"
                android:text="100"
                android:textSize="@dimen/text_body_sm" />

            <com.google.android.material.button.MaterialButton
                android:id="@+id/btn_target_free"
                style="@style/Widget.Material3.Button.OutlinedButton"
                android:layout_width="0dp"
                android:layout_height="wrap_content"
                android:layout_marginStart="4dp"
                android:layout_weight="1.2"
                android:maxLines="1"
                android:minWidth="0dp"
                android:minHeight="@dimen/btn_height_sm"
                android:paddingHorizontal="6dp"
                android:text="@string/target_free"
                android:textSize="@dimen/text_body_sm"
                app:autoSizeMaxTextSize="@dimen/text_body_sm"
                app:autoSizeMinTextSize="10sp"
                app:autoSizeTextType="uniform" />
        </LinearLayout>

        <com.google.android.material.floatingactionbutton.FloatingActionButton
            android:id="@+id/btn_reset"
            android:layout_width="wrap_content"
            android:layout_height="wrap_content"
            android:layout_marginTop="16dp"
            android:layout_marginEnd="@dimen/card_margin_h"
            android:contentDescription="@string/dialog_kaza_reset"
            android:src="@drawable/ic_refresh"
            app:backgroundTint="@color/secondary"
            app:layout_constraintBottom_toBottomOf="parent"
            app:layout_constraintEnd_toEndOf="parent"
            app:layout_constraintTop_toBottomOf="@id/target_container"
            app:layout_constraintVertical_bias="1.0"
            app:tint="@color/primary" />

    </androidx.constraintlayout.widget.ConstraintLayout>
</androidx.core.widget.NestedScrollView>
```

### 5.3 `app/src/main/res/layout/activity_namaz_takip.xml`
> **Yapılan İyileştirmeler:**  
> - Üst barda `@color/header_bg` üzerinde görünmeyen `?attr/colorOnSurface` yerine `@color/white` / `@color/gold` düzeltmesi yapıldı.  
> - Kartlar ve tarih çubuğu `@dimen/...` token'larına ve `@dimen/content_max_width` genişlik sınırına bağlandı.

```xml
<?xml version="1.0" encoding="utf-8"?>
<androidx.coordinatorlayout.widget.CoordinatorLayout xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:app="http://schemas.android.com/apk/res-auto"
    xmlns:tools="http://schemas.android.com/tools"
    android:layout_width="match_parent"
    android:layout_height="match_parent"
    android:background="?attr/colorSurface">

    <LinearLayout
        android:layout_width="match_parent"
        android:layout_height="match_parent"
        android:orientation="vertical">

        <!-- Top Header Bar -->
        <FrameLayout
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:background="@color/header_bg"
            android:minHeight="@dimen/header_height"
            android:paddingHorizontal="8dp">

            <ImageView
                android:id="@+id/btn_back"
                android:layout_width="@dimen/header_btn_size"
                android:layout_height="@dimen/header_btn_size"
                android:layout_gravity="center_vertical|start"
                android:background="?attr/selectableItemBackgroundBorderless"
                android:contentDescription="@string/desc_back"
                android:padding="@dimen/header_btn_padding"
                android:src="@drawable/ic_back_arrow"
                app:tint="@color/white" />

            <TextView
                android:id="@+id/txt_header_title"
                android:layout_width="wrap_content"
                android:layout_height="wrap_content"
                android:layout_gravity="center"
                android:layout_marginHorizontal="52dp"
                android:ellipsize="end"
                android:maxLines="1"
                android:text="@string/namaz_takibim"
                android:textColor="@color/white"
                android:textSize="@dimen/text_header_title"
                android:textStyle="bold" />

            <ImageView
                android:id="@+id/btn_today"
                android:layout_width="@dimen/header_btn_size"
                android:layout_height="@dimen/header_btn_size"
                android:layout_gravity="center_vertical|end"
                android:background="?attr/selectableItemBackgroundBorderless"
                android:contentDescription="@null"
                android:padding="@dimen/header_btn_padding"
                android:src="@drawable/ic_calendar_rounded"
                app:tint="@color/gold" />
        </FrameLayout>

        <androidx.core.widget.NestedScrollView
            android:layout_width="match_parent"
            android:layout_height="0dp"
            android:layout_weight="1"
            android:clipToPadding="false"
            android:paddingBottom="@dimen/screen_bottom_pad">

            <androidx.constraintlayout.widget.ConstraintLayout
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:paddingHorizontal="@dimen/screen_padding_h"
                android:paddingTop="@dimen/screen_padding_v">

                <LinearLayout
                    android:layout_width="0dp"
                    android:layout_height="wrap_content"
                    android:orientation="vertical"
                    app:layout_constraintEnd_toEndOf="parent"
                    app:layout_constraintStart_toStartOf="parent"
                    app:layout_constraintTop_toTopOf="parent"
                    app:layout_constraintWidth_max="@dimen/content_max_width">

                    <!-- Hero Card: Streak & Monthly Summary -->
                    <com.google.android.material.card.MaterialCardView
                        android:id="@+id/card_hero_stats"
                        android:layout_width="match_parent"
                        android:layout_height="wrap_content"
                        android:layout_marginBottom="@dimen/card_margin_v"
                        app:cardCornerRadius="@dimen/card_radius_lg"
                        app:cardElevation="3dp"
                        app:strokeColor="@color/card_stroke"
                        app:strokeWidth="1dp">

                        <LinearLayout
                            android:layout_width="match_parent"
                            android:layout_height="wrap_content"
                            android:background="@drawable/bg_dark_gradient_card"
                            android:orientation="vertical"
                            android:padding="@dimen/card_padding">

                            <LinearLayout
                                android:layout_width="match_parent"
                                android:layout_height="wrap_content"
                                android:gravity="center_vertical"
                                android:orientation="horizontal">

                                <TextView
                                    android:id="@+id/txt_streak_count"
                                    android:layout_width="0dp"
                                    android:layout_height="wrap_content"
                                    android:layout_marginEnd="8dp"
                                    android:layout_weight="1"
                                    android:text="🔥 0 Günlük Seri"
                                    android:textColor="@color/gold"
                                    android:textSize="@dimen/text_title_lg"
                                    android:textStyle="bold" />

                                <TextView
                                    android:id="@+id/txt_monthly_rate"
                                    android:layout_width="wrap_content"
                                    android:layout_height="wrap_content"
                                    android:background="@drawable/bg_countdown_pill"
                                    android:paddingHorizontal="10dp"
                                    android:paddingVertical="4dp"
                                    android:text="%0 Bu Ay"
                                    android:textColor="@color/white"
                                    android:textSize="@dimen/text_body_sm"
                                    android:textStyle="bold" />
                            </LinearLayout>

                            <TextView
                                android:layout_width="wrap_content"
                                android:layout_height="wrap_content"
                                android:layout_marginTop="6dp"
                                android:text="@string/tool_namaz_takip_desc"
                                android:textColor="#B0BEC5"
                                android:textSize="@dimen/text_caption" />

                            <!-- 7 Days Mini Indicator Bar -->
                            <LinearLayout
                                android:id="@+id/layout_weekly_indicator"
                                android:layout_width="match_parent"
                                android:layout_height="wrap_content"
                                android:layout_marginTop="14dp"
                                android:gravity="center"
                                android:orientation="horizontal" />
                        </LinearLayout>
                    </com.google.android.material.card.MaterialCardView>

                    <!-- Date Switcher Bar -->
                    <com.google.android.material.card.MaterialCardView
                        android:layout_width="match_parent"
                        android:layout_height="wrap_content"
                        android:layout_marginBottom="@dimen/card_margin_v"
                        app:cardBackgroundColor="?attr/colorSurfaceContainer"
                        app:cardCornerRadius="@dimen/card_radius_md"
                        app:cardElevation="1dp"
                        app:strokeColor="@color/card_stroke"
                        app:strokeWidth="1dp">

                        <LinearLayout
                            android:layout_width="match_parent"
                            android:layout_height="wrap_content"
                            android:gravity="center_vertical"
                            android:minHeight="@dimen/btn_height_md"
                            android:orientation="horizontal"
                            android:paddingHorizontal="6dp"
                            android:paddingVertical="4dp">

                            <ImageView
                                android:id="@+id/btn_prev_day"
                                android:layout_width="@dimen/header_btn_size"
                                android:layout_height="@dimen/header_btn_size"
                                android:background="?attr/selectableItemBackgroundBorderless"
                                android:contentDescription="@null"
                                android:padding="@dimen/header_btn_padding"
                                android:src="@drawable/ic_back_arrow"
                                app:tint="?attr/colorPrimary" />

                            <TextView
                                android:id="@+id/txt_selected_date"
                                android:layout_width="0dp"
                                android:layout_height="wrap_content"
                                android:layout_weight="1"
                                android:gravity="center"
                                android:textColor="?attr/colorOnSurface"
                                android:textSize="@dimen/text_title_md"
                                android:textStyle="bold"
                                tools:text="26 Kasım 2026 (Bugün)" />

                            <ImageView
                                android:id="@+id/btn_next_day"
                                android:layout_width="@dimen/header_btn_size"
                                android:layout_height="@dimen/header_btn_size"
                                android:background="?attr/selectableItemBackgroundBorderless"
                                android:contentDescription="@null"
                                android:padding="@dimen/header_btn_padding"
                                android:src="@drawable/ic_next"
                                app:tint="?attr/colorPrimary" />
                        </LinearLayout>
                    </com.google.android.material.card.MaterialCardView>

                    <!-- 6 Prayer Cards Container -->
                    <LinearLayout
                        android:id="@+id/layout_prayer_cards_container"
                        android:layout_width="match_parent"
                        android:layout_height="wrap_content"
                        android:orientation="vertical" />

                </LinearLayout>
            </androidx.constraintlayout.widget.ConstraintLayout>
        </androidx.core.widget.NestedScrollView>
    </LinearLayout>

</androidx.coordinatorlayout.widget.CoordinatorLayout>
```

### 5.4 `app/src/main/res/layout/activity_kaza_takip.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<androidx.coordinatorlayout.widget.CoordinatorLayout xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:app="http://schemas.android.com/apk/res-auto"
    xmlns:tools="http://schemas.android.com/tools"
    android:id="@+id/coordinator_kaza"
    android:layout_width="match_parent"
    android:layout_height="match_parent"
    android:background="?attr/colorSurface">

    <LinearLayout
        android:layout_width="match_parent"
        android:layout_height="match_parent"
        android:orientation="vertical">

        <!-- Top Header Bar -->
        <FrameLayout
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:background="@color/header_bg"
            android:minHeight="@dimen/header_height"
            android:paddingHorizontal="8dp">

            <ImageView
                android:id="@+id/btn_back"
                android:layout_width="@dimen/header_btn_size"
                android:layout_height="@dimen/header_btn_size"
                android:layout_gravity="center_vertical|start"
                android:background="?attr/selectableItemBackgroundBorderless"
                android:contentDescription="@string/desc_back"
                android:padding="@dimen/header_btn_padding"
                android:src="@drawable/ic_back_arrow"
                app:tint="@color/white" />

            <TextView
                android:layout_width="wrap_content"
                android:layout_height="wrap_content"
                android:layout_gravity="center"
                android:layout_marginHorizontal="52dp"
                android:ellipsize="end"
                android:maxLines="1"
                android:text="@string/kaza_takip_title"
                android:textColor="@color/white"
                android:textSize="@dimen/text_header_title"
                android:textStyle="bold" />
        </FrameLayout>

        <!-- Segmented Tab Group (Namaz / Oruç) -->
        <com.google.android.material.button.MaterialButtonToggleGroup
            android:id="@+id/toggle_kaza_tabs"
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:layout_marginHorizontal="@dimen/screen_padding_h"
            android:layout_marginTop="10dp"
            android:layout_marginBottom="6dp"
            app:checkedButton="@id/btn_tab_namaz"
            app:selectionRequired="true"
            app:singleSelection="true">

            <com.google.android.material.button.MaterialButton
                android:id="@+id/btn_tab_namaz"
                style="@style/Widget.Material3.Button.OutlinedButton"
                android:layout_width="0dp"
                android:layout_height="wrap_content"
                android:layout_weight="1"
                android:insetTop="0dp"
                android:insetBottom="0dp"
                android:minHeight="@dimen/btn_height_sm"
                android:text="@string/tab_kaza_namaz"
                android:textSize="@dimen/text_body_sm"
                android:textStyle="bold"
                app:strokeColor="@color/card_stroke" />

            <com.google.android.material.button.MaterialButton
                android:id="@+id/btn_tab_oruc"
                style="@style/Widget.Material3.Button.OutlinedButton"
                android:layout_width="0dp"
                android:layout_height="wrap_content"
                android:layout_weight="1"
                android:insetTop="0dp"
                android:insetBottom="0dp"
                android:minHeight="@dimen/btn_height_sm"
                android:text="@string/tab_kaza_oruc"
                android:textSize="@dimen/text_body_sm"
                android:textStyle="bold"
                app:strokeColor="@color/card_stroke" />
        </com.google.android.material.button.MaterialButtonToggleGroup>

        <androidx.core.widget.NestedScrollView
            android:layout_width="match_parent"
            android:layout_height="0dp"
            android:layout_weight="1"
            android:clipToPadding="false"
            android:paddingBottom="@dimen/screen_bottom_pad">

            <androidx.constraintlayout.widget.ConstraintLayout
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:paddingHorizontal="@dimen/screen_padding_h"
                android:paddingTop="6dp">

                <LinearLayout
                    android:layout_width="0dp"
                    android:layout_height="wrap_content"
                    android:orientation="vertical"
                    app:layout_constraintEnd_toEndOf="parent"
                    app:layout_constraintStart_toStartOf="parent"
                    app:layout_constraintTop_toTopOf="parent"
                    app:layout_constraintWidth_max="@dimen/content_max_width">

                    <!-- Summary Card -->
                    <com.google.android.material.card.MaterialCardView
                        android:id="@+id/card_kaza_summary"
                        android:layout_width="match_parent"
                        android:layout_height="wrap_content"
                        android:layout_marginBottom="@dimen/card_margin_v"
                        app:cardCornerRadius="@dimen/card_radius_lg"
                        app:cardElevation="3dp"
                        app:strokeColor="@color/card_stroke"
                        app:strokeWidth="1dp">

                        <LinearLayout
                            android:layout_width="match_parent"
                            android:layout_height="wrap_content"
                            android:background="@drawable/bg_dark_gradient_card"
                            android:orientation="vertical"
                            android:padding="@dimen/card_padding">

                            <TextView
                                android:id="@+id/txt_kaza_total_summary"
                                android:layout_width="wrap_content"
                                android:layout_height="wrap_content"
                                android:textColor="@color/gold"
                                android:textSize="@dimen/text_title_lg"
                                android:textStyle="bold"
                                tools:text="Toplam Kalan Borç: 1.825 Vakit" />

                            <ProgressBar
                                android:id="@+id/progress_kaza_bar"
                                style="?android:attr/progressBarStyleHorizontal"
                                android:layout_width="match_parent"
                                android:layout_height="10dp"
                                android:layout_marginTop="12dp"
                                android:max="100"
                                android:progress="34"
                                android:progressDrawable="@drawable/progress_rounded" />

                            <LinearLayout
                                android:layout_width="match_parent"
                                android:layout_height="wrap_content"
                                android:layout_marginTop="10dp"
                                android:gravity="center_vertical"
                                android:orientation="horizontal">

                                <TextView
                                    android:id="@+id/txt_kaza_progress_label"
                                    android:layout_width="0dp"
                                    android:layout_height="wrap_content"
                                    android:layout_marginEnd="8dp"
                                    android:layout_weight="1"
                                    android:textColor="#CFD8DC"
                                    android:textSize="@dimen/text_body_sm"
                                    tools:text="%34 Tamamlandı" />

                                <com.google.android.material.button.MaterialButton
                                    android:id="@+id/btn_kaza_calc_action"
                                    style="@style/Widget.Material3.Button.TonalButton"
                                    android:layout_width="wrap_content"
                                    android:layout_height="wrap_content"
                                    android:backgroundTint="@color/selected_lang_bg"
                                    android:insetTop="0dp"
                                    android:insetBottom="0dp"
                                    android:minHeight="@dimen/btn_height_sm"
                                    android:paddingHorizontal="12dp"
                                    android:text="@string/btn_kaza_calculate_debt"
                                    android:textColor="@color/secondary"
                                    android:textSize="@dimen/text_caption"
                                    android:textStyle="bold"
                                    app:cornerRadius="12dp"
                                    app:strokeColor="@color/card_stroke"
                                    app:strokeWidth="1dp" />
                            </LinearLayout>
                        </LinearLayout>
                    </com.google.android.material.card.MaterialCardView>

                    <!-- SECTION: NAMAZ TAKİBİ -->
                    <LinearLayout
                        android:id="@+id/layout_section_namaz"
                        android:layout_width="match_parent"
                        android:layout_height="wrap_content"
                        android:orientation="vertical">

                        <LinearLayout
                            android:layout_width="match_parent"
                            android:layout_height="wrap_content"
                            android:baselineAligned="false"
                            android:orientation="horizontal">

                            <include
                                android:id="@+id/card_counter_fajr"
                                layout="@layout/item_kaza_counter_card"
                                android:layout_width="0dp"
                                android:layout_height="wrap_content"
                                android:layout_weight="1" />

                            <include
                                android:id="@+id/card_counter_dhuhr"
                                layout="@layout/item_kaza_counter_card"
                                android:layout_width="0dp"
                                android:layout_height="wrap_content"
                                android:layout_weight="1" />
                        </LinearLayout>

                        <LinearLayout
                            android:layout_width="match_parent"
                            android:layout_height="wrap_content"
                            android:baselineAligned="false"
                            android:orientation="horizontal">

                            <include
                                android:id="@+id/card_counter_asr"
                                layout="@layout/item_kaza_counter_card"
                                android:layout_width="0dp"
                                android:layout_height="wrap_content"
                                android:layout_weight="1" />

                            <include
                                android:id="@+id/card_counter_maghrib"
                                layout="@layout/item_kaza_counter_card"
                                android:layout_width="0dp"
                                android:layout_height="wrap_content"
                                android:layout_weight="1" />
                        </LinearLayout>

                        <LinearLayout
                            android:layout_width="match_parent"
                            android:layout_height="wrap_content"
                            android:baselineAligned="false"
                            android:orientation="horizontal">

                            <include
                                android:id="@+id/card_counter_isha"
                                layout="@layout/item_kaza_counter_card"
                                android:layout_width="0dp"
                                android:layout_height="wrap_content"
                                android:layout_weight="1" />

                            <include
                                android:id="@+id/card_counter_witr"
                                layout="@layout/item_kaza_counter_card"
                                android:layout_width="0dp"
                                android:layout_height="wrap_content"
                                android:layout_weight="1" />
                        </LinearLayout>

                        <!-- Quick Action: -6 -->
                        <com.google.android.material.button.MaterialButton
                            android:id="@+id/btn_quick_drop_day"
                            android:layout_width="match_parent"
                            android:layout_height="wrap_content"
                            android:layout_marginTop="10dp"
                            android:backgroundTint="@color/secondary"
                            android:minHeight="@dimen/btn_height_md"
                            android:text="@string/btn_kaza_quick_drop_day"
                            android:textColor="@color/deep_charcoal"
                            android:textSize="@dimen/text_body_md"
                            android:textStyle="bold"
                            app:cornerRadius="@dimen/card_radius_md" />
                    </LinearLayout>

                    <!-- SECTION: ORUÇ TAKİBİ -->
                    <LinearLayout
                        android:id="@+id/layout_section_oruc"
                        android:layout_width="match_parent"
                        android:layout_height="wrap_content"
                        android:orientation="vertical"
                        android:visibility="gone">

                        <com.google.android.material.card.MaterialCardView
                            android:layout_width="match_parent"
                            android:layout_height="wrap_content"
                            app:cardBackgroundColor="?attr/colorSurfaceContainer"
                            app:cardCornerRadius="@dimen/card_radius_md"
                            app:cardElevation="2dp"
                            app:strokeColor="@color/card_stroke"
                            app:strokeWidth="1dp">

                            <LinearLayout
                                android:layout_width="match_parent"
                                android:layout_height="wrap_content"
                                android:gravity="center"
                                android:orientation="vertical"
                                android:padding="@dimen/card_padding">

                                <TextView
                                    android:layout_width="wrap_content"
                                    android:layout_height="wrap_content"
                                    android:text="@string/tab_kaza_oruc"
                                    android:textColor="?attr/colorOnSurface"
                                    android:textSize="@dimen/text_title_lg"
                                    android:textStyle="bold" />

                                <TextView
                                    android:id="@+id/txt_fasting_count"
                                    android:layout_width="wrap_content"
                                    android:layout_height="wrap_content"
                                    android:layout_marginVertical="14dp"
                                    android:textColor="?attr/colorPrimary"
                                    android:textSize="@dimen/text_display_xl"
                                    android:textStyle="bold"
                                    tools:text="30" />

                                <LinearLayout
                                    android:layout_width="match_parent"
                                    android:layout_height="wrap_content"
                                    android:gravity="center"
                                    android:orientation="horizontal">

                                    <com.google.android.material.button.MaterialButton
                                        android:id="@+id/btn_fasting_decrement"
                                        style="@style/Widget.Material3.Button.OutlinedButton"
                                        android:layout_width="0dp"
                                        android:layout_height="wrap_content"
                                        android:layout_marginEnd="6dp"
                                        android:layout_weight="1"
                                        android:minHeight="@dimen/btn_height_md"
                                        android:text="-1 (Tutuldu)"
                                        android:textColor="?attr/colorOnSurface"
                                        android:textSize="@dimen/text_body_md"
                                        android:textStyle="bold"
                                        app:cornerRadius="@dimen/card_radius_sm"
                                        app:strokeColor="@color/card_stroke" />

                                    <com.google.android.material.button.MaterialButton
                                        android:id="@+id/btn_fasting_increment"
                                        style="@style/Widget.Material3.Button.TonalButton"
                                        android:layout_width="0dp"
                                        android:layout_height="wrap_content"
                                        android:layout_marginStart="6dp"
                                        android:layout_weight="1"
                                        android:backgroundTint="@color/selected_lang_bg"
                                        android:minHeight="@dimen/btn_height_md"
                                        android:text="+1 (Ekle)"
                                        android:textColor="@color/secondary"
                                        android:textSize="@dimen/text_body_md"
                                        android:textStyle="bold"
                                        app:cornerRadius="@dimen/card_radius_sm"
                                        app:strokeColor="@color/card_stroke"
                                        app:strokeWidth="1dp" />
                                </LinearLayout>

                                <com.google.android.material.button.MaterialButton
                                    android:id="@+id/btn_fasting_add_month"
                                    style="@style/Widget.Material3.Button.OutlinedButton"
                                    android:layout_width="match_parent"
                                    android:layout_height="wrap_content"
                                    android:layout_marginTop="10dp"
                                    android:minHeight="@dimen/btn_height_sm"
                                    android:text="@string/kaza_fasting_add_month"
                                    android:textColor="?attr/colorPrimary"
                                    android:textSize="@dimen/text_body_sm"
                                    android:textStyle="bold"
                                    app:cornerRadius="@dimen/card_radius_sm"
                                    app:strokeColor="@color/card_stroke" />

                                <com.google.android.material.button.MaterialButton
                                    android:id="@+id/btn_fasting_reset"
                                    style="@style/Widget.Material3.Button.TextButton"
                                    android:layout_width="wrap_content"
                                    android:layout_height="wrap_content"
                                    android:layout_marginTop="6dp"
                                    android:text="@string/dialog_kaza_reset"
                                    android:textColor="?attr/colorError"
                                    android:textSize="@dimen/text_caption" />
                            </LinearLayout>
                        </com.google.android.material.card.MaterialCardView>
                    </LinearLayout>

                </LinearLayout>
            </androidx.constraintlayout.widget.ConstraintLayout>
        </androidx.core.widget.NestedScrollView>
    </LinearLayout>

</androidx.coordinatorlayout.widget.CoordinatorLayout>
```

### 5.5 `app/src/main/res/layout/activity_namaz_rehberi.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<androidx.constraintlayout.widget.ConstraintLayout xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:app="http://schemas.android.com/apk/res-auto"
    android:layout_width="match_parent"
    android:layout_height="match_parent"
    android:background="?attr/colorSurface">

    <androidx.constraintlayout.widget.ConstraintLayout
        android:id="@+id/header"
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:background="@color/header_bg"
        android:minHeight="@dimen/header_height"
        android:paddingHorizontal="@dimen/header_padding_h"
        app:layout_constraintTop_toTopOf="parent">

        <ImageView
            android:id="@+id/btn_back"
            android:layout_width="@dimen/header_btn_size"
            android:layout_height="@dimen/header_btn_size"
            android:background="?attr/selectableItemBackgroundBorderless"
            android:contentDescription="@string/desc_back"
            android:padding="@dimen/header_btn_padding"
            android:src="@drawable/ic_back_arrow"
            app:layout_constraintBottom_toBottomOf="parent"
            app:layout_constraintStart_toStartOf="parent"
            app:layout_constraintTop_toTopOf="parent"
            app:tint="@color/white" />

        <TextView
            android:layout_width="0dp"
            android:layout_height="wrap_content"
            android:layout_marginHorizontal="8dp"
            android:ellipsize="end"
            android:gravity="center"
            android:maxLines="1"
            android:text="@string/namaz_rehberi_title"
            android:textColor="@color/white"
            android:textSize="@dimen/text_header_title"
            android:textStyle="bold"
            app:layout_constraintBottom_toBottomOf="parent"
            app:layout_constraintEnd_toEndOf="parent"
            app:layout_constraintStart_toEndOf="@id/btn_back"
            app:layout_constraintTop_toTopOf="parent" />
    </androidx.constraintlayout.widget.ConstraintLayout>

    <androidx.core.widget.NestedScrollView
        android:layout_width="0dp"
        android:layout_height="0dp"
        app:layout_constraintBottom_toBottomOf="parent"
        app:layout_constraintEnd_toEndOf="parent"
        app:layout_constraintStart_toStartOf="parent"
        app:layout_constraintTop_toBottomOf="@id/header"
        app:layout_constraintWidth_max="@dimen/content_max_width">

        <LinearLayout
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:orientation="vertical"
            android:paddingBottom="@dimen/screen_bottom_pad">

            <HorizontalScrollView
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:layout_marginTop="@dimen/screen_padding_v"
                android:clipToPadding="false"
                android:paddingHorizontal="@dimen/screen_padding_h"
                android:scrollbars="none">

                <com.google.android.material.chip.ChipGroup
                    android:id="@+id/chip_group_guide"
                    android:layout_width="wrap_content"
                    android:layout_height="wrap_content"
                    app:selectionRequired="true"
                    app:singleLine="true"
                    app:singleSelection="true">

                    <com.google.android.material.chip.Chip
                        android:id="@+id/chip_guide_fard"
                        style="@style/Widget.Material3.Chip.Filter"
                        android:layout_width="wrap_content"
                        android:layout_height="wrap_content"
                        android:checked="true"
                        android:text="@string/guide_tab_prayers" />

                    <com.google.android.material.chip.Chip
                        android:id="@+id/chip_guide_abdest"
                        style="@style/Widget.Material3.Chip.Filter"
                        android:layout_width="wrap_content"
                        android:layout_height="wrap_content"
                        android:text="@string/guide_tab_abdest" />

                    <com.google.android.material.chip.Chip
                        android:id="@+id/chip_guide_special"
                        style="@style/Widget.Material3.Chip.Filter"
                        android:layout_width="wrap_content"
                        android:layout_height="wrap_content"
                        android:text="@string/guide_tab_special" />
                </com.google.android.material.chip.ChipGroup>
            </HorizontalScrollView>

            <TextView
                android:layout_width="wrap_content"
                android:layout_height="wrap_content"
                android:layout_marginHorizontal="@dimen/screen_padding_h"
                android:layout_marginTop="14dp"
                android:layout_marginBottom="8dp"
                android:text="@string/namaz_postures_title"
                android:textColor="?attr/colorPrimary"
                android:textSize="@dimen/text_title_md"
                android:textStyle="bold" />

            <HorizontalScrollView
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:clipToPadding="false"
                android:paddingHorizontal="@dimen/screen_padding_h"
                android:scrollbars="none">

                <LinearLayout
                    android:layout_width="wrap_content"
                    android:layout_height="wrap_content"
                    android:orientation="horizontal">

                    <!-- Kiyam -->
                    <com.google.android.material.card.MaterialCardView
                        android:id="@+id/card_posture_kiyam"
                        android:layout_width="@dimen/posture_card_width"
                        android:layout_height="wrap_content"
                        android:layout_marginEnd="10dp"
                        android:clickable="true"
                        android:focusable="true"
                        app:cardBackgroundColor="?attr/colorSurfaceContainer"
                        app:cardCornerRadius="@dimen/card_radius_md"
                        app:cardElevation="2dp"
                        app:strokeColor="@color/card_stroke"
                        app:strokeWidth="1dp">

                        <LinearLayout
                            android:layout_width="match_parent"
                            android:layout_height="wrap_content"
                            android:gravity="center"
                            android:orientation="vertical"
                            android:padding="8dp">

                            <ImageView
                                android:layout_width="@dimen/posture_img_size"
                                android:layout_height="@dimen/posture_img_size"
                                android:contentDescription="@string/posture_kiyam"
                                android:scaleType="centerCrop"
                                android:src="@drawable/img_posture_kiyam" />

                            <TextView
                                android:layout_width="wrap_content"
                                android:layout_height="wrap_content"
                                android:layout_marginTop="6dp"
                                android:gravity="center"
                                android:text="@string/posture_kiyam"
                                android:textColor="?attr/colorPrimary"
                                android:textSize="@dimen/text_caption"
                                android:textStyle="bold" />
                        </LinearLayout>
                    </com.google.android.material.card.MaterialCardView>

                    <!-- Ruku -->
                    <com.google.android.material.card.MaterialCardView
                        android:id="@+id/card_posture_ruku"
                        android:layout_width="@dimen/posture_card_width"
                        android:layout_height="wrap_content"
                        android:layout_marginEnd="10dp"
                        android:clickable="true"
                        android:focusable="true"
                        app:cardBackgroundColor="?attr/colorSurfaceContainer"
                        app:cardCornerRadius="@dimen/card_radius_md"
                        app:cardElevation="2dp"
                        app:strokeColor="@color/card_stroke"
                        app:strokeWidth="1dp">

                        <LinearLayout
                            android:layout_width="match_parent"
                            android:layout_height="wrap_content"
                            android:gravity="center"
                            android:orientation="vertical"
                            android:padding="8dp">

                            <ImageView
                                android:layout_width="@dimen/posture_img_size"
                                android:layout_height="@dimen/posture_img_size"
                                android:contentDescription="@string/posture_ruku"
                                android:scaleType="centerCrop"
                                android:src="@drawable/img_posture_ruku" />

                            <TextView
                                android:layout_width="wrap_content"
                                android:layout_height="wrap_content"
                                android:layout_marginTop="6dp"
                                android:gravity="center"
                                android:text="@string/posture_ruku"
                                android:textColor="?attr/colorPrimary"
                                android:textSize="@dimen/text_caption"
                                android:textStyle="bold" />
                        </LinearLayout>
                    </com.google.android.material.card.MaterialCardView>

                    <!-- Secde -->
                    <com.google.android.material.card.MaterialCardView
                        android:id="@+id/card_posture_secde"
                        android:layout_width="@dimen/posture_card_width"
                        android:layout_height="wrap_content"
                        android:layout_marginEnd="10dp"
                        android:clickable="true"
                        android:focusable="true"
                        app:cardBackgroundColor="?attr/colorSurfaceContainer"
                        app:cardCornerRadius="@dimen/card_radius_md"
                        app:cardElevation="2dp"
                        app:strokeColor="@color/card_stroke"
                        app:strokeWidth="1dp">

                        <LinearLayout
                            android:layout_width="match_parent"
                            android:layout_height="wrap_content"
                            android:gravity="center"
                            android:orientation="vertical"
                            android:padding="8dp">

                            <ImageView
                                android:layout_width="@dimen/posture_img_size"
                                android:layout_height="@dimen/posture_img_size"
                                android:contentDescription="@string/posture_secde"
                                android:scaleType="centerCrop"
                                android:src="@drawable/img_posture_secde" />

                            <TextView
                                android:layout_width="wrap_content"
                                android:layout_height="wrap_content"
                                android:layout_marginTop="6dp"
                                android:gravity="center"
                                android:text="@string/posture_secde"
                                android:textColor="?attr/colorPrimary"
                                android:textSize="@dimen/text_caption"
                                android:textStyle="bold" />
                        </LinearLayout>
                    </com.google.android.material.card.MaterialCardView>

                    <!-- Kade -->
                    <com.google.android.material.card.MaterialCardView
                        android:id="@+id/card_posture_kade"
                        android:layout_width="@dimen/posture_card_width"
                        android:layout_height="wrap_content"
                        android:clickable="true"
                        android:focusable="true"
                        app:cardBackgroundColor="?attr/colorSurfaceContainer"
                        app:cardCornerRadius="@dimen/card_radius_md"
                        app:cardElevation="2dp"
                        app:strokeColor="@color/card_stroke"
                        app:strokeWidth="1dp">

                        <LinearLayout
                            android:layout_width="match_parent"
                            android:layout_height="wrap_content"
                            android:gravity="center"
                            android:orientation="vertical"
                            android:padding="8dp">

                            <ImageView
                                android:layout_width="@dimen/posture_img_size"
                                android:layout_height="@dimen/posture_img_size"
                                android:contentDescription="@string/posture_kade"
                                android:scaleType="centerCrop"
                                android:src="@drawable/img_posture_kade" />

                            <TextView
                                android:layout_width="wrap_content"
                                android:layout_height="wrap_content"
                                android:layout_marginTop="6dp"
                                android:gravity="center"
                                android:text="@string/posture_kade"
                                android:textColor="?attr/colorPrimary"
                                android:textSize="@dimen/text_caption"
                                android:textStyle="bold" />
                        </LinearLayout>
                    </com.google.android.material.card.MaterialCardView>
                </LinearLayout>
            </HorizontalScrollView>

            <TextView
                android:layout_width="wrap_content"
                android:layout_height="wrap_content"
                android:layout_marginHorizontal="@dimen/screen_padding_h"
                android:layout_marginTop="16dp"
                android:layout_marginBottom="8dp"
                android:text="@string/namaz_categories_title"
                android:textColor="?attr/colorPrimary"
                android:textSize="@dimen/text_title_md"
                android:textStyle="bold" />

            <androidx.recyclerview.widget.RecyclerView
                android:id="@+id/rv_guide"
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:nestedScrollingEnabled="false"
                android:paddingHorizontal="@dimen/screen_padding_h" />
        </LinearLayout>
    </androidx.core.widget.NestedScrollView>

</androidx.constraintlayout.widget.ConstraintLayout>
```

### 5.6 `app/src/main/res/layout/activity_namaz_detail.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<androidx.constraintlayout.widget.ConstraintLayout xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:app="http://schemas.android.com/apk/res-auto"
    android:layout_width="match_parent"
    android:layout_height="match_parent"
    android:background="?attr/colorSurface">

    <androidx.constraintlayout.widget.ConstraintLayout
        android:id="@+id/header"
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:background="@color/header_bg"
        android:minHeight="@dimen/header_min_height"
        android:paddingHorizontal="@dimen/header_padding_h"
        android:paddingVertical="10dp"
        app:layout_constraintTop_toTopOf="parent">

        <ImageView
            android:id="@+id/btn_back"
            android:layout_width="@dimen/header_btn_size"
            android:layout_height="@dimen/header_btn_size"
            android:background="?attr/selectableItemBackgroundBorderless"
            android:contentDescription="@string/desc_back"
            android:padding="@dimen/header_btn_padding"
            android:src="@drawable/ic_back_arrow"
            app:layout_constraintBottom_toBottomOf="parent"
            app:layout_constraintStart_toStartOf="parent"
            app:layout_constraintTop_toTopOf="parent"
            app:tint="@color/white" />

        <LinearLayout
            android:layout_width="0dp"
            android:layout_height="wrap_content"
            android:layout_marginHorizontal="10dp"
            android:gravity="center"
            android:orientation="vertical"
            app:layout_constraintBottom_toBottomOf="parent"
            app:layout_constraintEnd_toEndOf="parent"
            app:layout_constraintStart_toEndOf="@id/btn_back"
            app:layout_constraintTop_toTopOf="parent">

            <TextView
                android:id="@+id/txt_detail_title"
                android:layout_width="wrap_content"
                android:layout_height="wrap_content"
                android:gravity="center"
                android:textColor="@color/white"
                android:textSize="@dimen/text_header_title"
                android:textStyle="bold" />

            <TextView
                android:id="@+id/txt_detail_subtitle"
                android:layout_width="wrap_content"
                android:layout_height="wrap_content"
                android:layout_marginTop="2dp"
                android:gravity="center"
                android:textColor="@color/secondary"
                android:textSize="@dimen/text_caption"
                android:textStyle="bold" />
        </LinearLayout>
    </androidx.constraintlayout.widget.ConstraintLayout>

    <androidx.recyclerview.widget.RecyclerView
        android:id="@+id/rv_detail_sections"
        android:layout_width="0dp"
        android:layout_height="0dp"
        android:clipToPadding="false"
        android:padding="@dimen/screen_padding_h"
        app:layout_constraintBottom_toBottomOf="parent"
        app:layout_constraintEnd_toEndOf="parent"
        app:layout_constraintStart_toStartOf="parent"
        app:layout_constraintTop_toBottomOf="@id/header"
        app:layout_constraintWidth_max="@dimen/content_max_width" />

</androidx.constraintlayout.widget.ConstraintLayout>
```

### 5.7 `app/src/main/res/layout/activity_dualar.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<androidx.constraintlayout.widget.ConstraintLayout xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:app="http://schemas.android.com/apk/res-auto"
    android:layout_width="match_parent"
    android:layout_height="match_parent"
    android:background="?attr/colorSurface">

    <androidx.constraintlayout.widget.ConstraintLayout
        android:id="@+id/header"
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:background="@color/header_bg"
        android:minHeight="@dimen/header_height"
        android:paddingHorizontal="@dimen/header_padding_h"
        app:layout_constraintTop_toTopOf="parent">

        <ImageView
            android:id="@+id/btn_back"
            android:layout_width="@dimen/header_btn_size"
            android:layout_height="@dimen/header_btn_size"
            android:background="?attr/selectableItemBackgroundBorderless"
            android:contentDescription="@string/desc_back"
            android:padding="@dimen/header_btn_padding"
            android:src="@drawable/ic_back_arrow"
            app:layout_constraintBottom_toBottomOf="parent"
            app:layout_constraintStart_toStartOf="parent"
            app:layout_constraintTop_toTopOf="parent"
            app:tint="@color/white" />

        <TextView
            android:layout_width="0dp"
            android:layout_height="wrap_content"
            android:layout_marginHorizontal="8dp"
            android:ellipsize="end"
            android:gravity="center"
            android:maxLines="1"
            android:text="@string/dualar_title"
            android:textColor="@color/white"
            android:textSize="@dimen/text_header_title"
            android:textStyle="bold"
            app:layout_constraintBottom_toBottomOf="parent"
            app:layout_constraintEnd_toEndOf="parent"
            app:layout_constraintStart_toEndOf="@id/btn_back"
            app:layout_constraintTop_toTopOf="parent" />
    </androidx.constraintlayout.widget.ConstraintLayout>

    <!-- Search Bar -->
    <LinearLayout
        android:id="@+id/search_container"
        android:layout_width="0dp"
        android:layout_height="wrap_content"
        android:layout_marginHorizontal="@dimen/screen_padding_h"
        android:layout_marginTop="10dp"
        android:background="@drawable/bg_search_rounded"
        android:gravity="center_vertical"
        android:minHeight="@dimen/btn_height_md"
        android:orientation="horizontal"
        android:paddingHorizontal="@dimen/card_padding_compact"
        app:layout_constraintEnd_toEndOf="parent"
        app:layout_constraintStart_toStartOf="parent"
        app:layout_constraintTop_toBottomOf="@id/header"
        app:layout_constraintWidth_max="@dimen/content_max_width">

        <ImageView
            android:layout_width="20dp"
            android:layout_height="20dp"
            android:contentDescription="@null"
            android:src="@drawable/ic_search_rounded"
            app:tint="?attr/colorOnSurfaceVariant" />

        <EditText
            android:id="@+id/et_search_dua"
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:layout_marginStart="10dp"
            android:background="@null"
            android:hint="@string/dualar_search_hint"
            android:imeOptions="actionSearch"
            android:importantForAutofill="no"
            android:inputType="text"
            android:maxLines="1"
            android:minHeight="@dimen/btn_height_md"
            android:textColor="?attr/colorOnSurface"
            android:textColorHint="?attr/colorOnSurfaceVariant"
            android:textSize="@dimen/text_body_md" />
    </LinearLayout>

    <!-- Category Chips -->
    <HorizontalScrollView
        android:id="@+id/chips_scroll"
        android:layout_width="0dp"
        android:layout_height="wrap_content"
        android:layout_marginTop="8dp"
        android:clipToPadding="false"
        android:paddingHorizontal="@dimen/screen_padding_h"
        android:scrollbars="none"
        app:layout_constraintEnd_toEndOf="parent"
        app:layout_constraintStart_toStartOf="parent"
        app:layout_constraintTop_toBottomOf="@id/search_container"
        app:layout_constraintWidth_max="@dimen/content_max_width">

        <com.google.android.material.chip.ChipGroup
            android:id="@+id/chip_group_categories"
            android:layout_width="wrap_content"
            android:layout_height="wrap_content"
            app:selectionRequired="true"
            app:singleLine="true"
            app:singleSelection="true" />
    </HorizontalScrollView>

    <androidx.recyclerview.widget.RecyclerView
        android:id="@+id/rv_dualar"
        android:layout_width="0dp"
        android:layout_height="0dp"
        android:layout_marginTop="4dp"
        android:clipToPadding="false"
        android:padding="@dimen/screen_padding_h"
        app:layout_constraintBottom_toBottomOf="parent"
        app:layout_constraintEnd_toEndOf="parent"
        app:layout_constraintStart_toStartOf="parent"
        app:layout_constraintTop_toBottomOf="@id/chips_scroll"
        app:layout_constraintWidth_max="@dimen/content_max_width" />

</androidx.constraintlayout.widget.ConstraintLayout>
```

### 5.8 `app/src/main/res/layout/activity_esma_husna.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<androidx.constraintlayout.widget.ConstraintLayout xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:app="http://schemas.android.com/apk/res-auto"
    android:layout_width="match_parent"
    android:layout_height="match_parent"
    android:background="@color/neutral_bg">

    <androidx.constraintlayout.widget.ConstraintLayout
        android:id="@+id/header"
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:background="@color/header_bg"
        android:minHeight="@dimen/header_height"
        android:paddingHorizontal="@dimen/header_padding_h"
        app:layout_constraintTop_toTopOf="parent">

        <ImageView
            android:id="@+id/btn_back"
            android:layout_width="@dimen/header_btn_size"
            android:layout_height="@dimen/header_btn_size"
            android:background="?attr/selectableItemBackgroundBorderless"
            android:contentDescription="@string/desc_back"
            android:padding="@dimen/header_btn_padding"
            android:src="@drawable/ic_back_arrow"
            app:layout_constraintBottom_toBottomOf="parent"
            app:layout_constraintStart_toStartOf="parent"
            app:layout_constraintTop_toTopOf="parent"
            app:tint="@color/white" />

        <TextView
            android:layout_width="0dp"
            android:layout_height="wrap_content"
            android:layout_marginHorizontal="8dp"
            android:ellipsize="end"
            android:gravity="center"
            android:maxLines="1"
            android:text="@string/esma_title"
            android:textColor="@color/white"
            android:textSize="@dimen/text_header_title"
            android:textStyle="bold"
            app:layout_constraintBottom_toBottomOf="parent"
            app:layout_constraintEnd_toEndOf="parent"
            app:layout_constraintStart_toEndOf="@id/btn_back"
            app:layout_constraintTop_toTopOf="parent" />
    </androidx.constraintlayout.widget.ConstraintLayout>

    <com.google.android.material.card.MaterialCardView
        android:id="@+id/search_esma_card"
        android:layout_width="0dp"
        android:layout_height="wrap_content"
        android:layout_marginHorizontal="@dimen/screen_padding_h"
        android:layout_marginTop="10dp"
        app:cardBackgroundColor="?attr/colorSurfaceContainer"
        app:cardCornerRadius="@dimen/card_radius_md"
        app:cardElevation="2dp"
        app:layout_constraintEnd_toEndOf="parent"
        app:layout_constraintStart_toStartOf="parent"
        app:layout_constraintTop_toBottomOf="@id/header"
        app:layout_constraintWidth_max="@dimen/content_max_width"
        app:strokeColor="@color/card_stroke"
        app:strokeWidth="1dp">

        <LinearLayout
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:gravity="center_vertical"
            android:minHeight="@dimen/btn_height_md"
            android:orientation="horizontal"
            android:paddingHorizontal="12dp">

            <ImageView
                android:layout_width="20dp"
                android:layout_height="20dp"
                android:contentDescription="@null"
                android:src="@drawable/ic_search_rounded"
                app:tint="?attr/colorSecondary" />

            <EditText
                android:id="@+id/et_search_esma"
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:layout_marginStart="8dp"
                android:background="@android:color/transparent"
                android:hint="@string/esma_search_hint"
                android:importantForAutofill="no"
                android:inputType="text"
                android:minHeight="@dimen/btn_height_md"
                android:singleLine="true"
                android:textColor="?attr/colorOnSurface"
                android:textColorHint="?attr/colorOnSurfaceVariant"
                android:textSize="@dimen/text_body_md" />
        </LinearLayout>
    </com.google.android.material.card.MaterialCardView>

    <androidx.recyclerview.widget.RecyclerView
        android:id="@+id/rv_esma"
        android:layout_width="0dp"
        android:layout_height="0dp"
        android:layout_marginTop="4dp"
        android:clipToPadding="false"
        android:padding="@dimen/screen_padding_h"
        app:layout_constraintBottom_toBottomOf="parent"
        app:layout_constraintEnd_toEndOf="parent"
        app:layout_constraintStart_toStartOf="parent"
        app:layout_constraintTop_toBottomOf="@id/search_esma_card"
        app:layout_constraintWidth_max="@dimen/content_max_width" />

</androidx.constraintlayout.widget.ConstraintLayout>
```

---
## 6. Adım 5: İkincil Sayfalar — Grup B

### 6.1 `app/src/main/res/layout/activity_aylik_vakitler.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<androidx.constraintlayout.widget.ConstraintLayout xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:app="http://schemas.android.com/apk/res-auto"
    android:layout_width="match_parent"
    android:layout_height="match_parent"
    android:background="@color/neutral_bg">

    <!-- Header -->
    <androidx.constraintlayout.widget.ConstraintLayout
        android:id="@+id/header"
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:background="@color/header_bg"
        android:minHeight="@dimen/header_height"
        android:paddingHorizontal="@dimen/header_padding_h"
        app:layout_constraintTop_toTopOf="parent">

        <ImageView
            android:id="@+id/btn_back"
            android:layout_width="@dimen/header_btn_size"
            android:layout_height="@dimen/header_btn_size"
            android:background="?attr/selectableItemBackgroundBorderless"
            android:contentDescription="@string/desc_back"
            android:padding="@dimen/header_btn_padding"
            android:src="@drawable/ic_back_arrow"
            app:layout_constraintBottom_toBottomOf="parent"
            app:layout_constraintStart_toStartOf="parent"
            app:layout_constraintTop_toTopOf="parent"
            app:tint="@color/white" />

        <TextView
            android:layout_width="0dp"
            android:layout_height="wrap_content"
            android:layout_marginHorizontal="8dp"
            android:ellipsize="end"
            android:gravity="center"
            android:maxLines="1"
            android:text="@string/aylik_vakitler_title"
            android:textColor="@color/white"
            android:textSize="@dimen/text_header_title"
            android:textStyle="bold"
            app:layout_constraintBottom_toBottomOf="parent"
            app:layout_constraintEnd_toStartOf="@id/btn_share_imsakiye"
            app:layout_constraintStart_toEndOf="@id/btn_back"
            app:layout_constraintTop_toTopOf="parent" />

        <ImageView
            android:id="@+id/btn_share_imsakiye"
            android:layout_width="@dimen/header_btn_size"
            android:layout_height="@dimen/header_btn_size"
            android:background="?attr/selectableItemBackgroundBorderless"
            android:contentDescription="@string/share_imsakiye"
            android:padding="@dimen/header_btn_padding"
            android:src="@drawable/ic_share"
            app:layout_constraintBottom_toBottomOf="parent"
            app:layout_constraintEnd_toEndOf="parent"
            app:layout_constraintTop_toTopOf="parent"
            app:tint="@color/white" />
    </androidx.constraintlayout.widget.ConstraintLayout>

    <!-- Month Selector Bar -->
    <com.google.android.material.card.MaterialCardView
        android:id="@+id/month_bar"
        android:layout_width="0dp"
        android:layout_height="wrap_content"
        android:layout_marginHorizontal="@dimen/screen_padding_h"
        android:layout_marginTop="10dp"
        app:cardBackgroundColor="?attr/colorSurfaceContainer"
        app:cardCornerRadius="@dimen/card_radius_md"
        app:cardElevation="2dp"
        app:layout_constraintEnd_toEndOf="parent"
        app:layout_constraintStart_toStartOf="parent"
        app:layout_constraintTop_toBottomOf="@id/header"
        app:layout_constraintWidth_max="@dimen/content_max_width"
        app:strokeColor="@color/card_stroke"
        app:strokeWidth="1dp">

        <LinearLayout
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:gravity="center_vertical"
            android:orientation="horizontal"
            android:paddingHorizontal="6dp"
            android:paddingVertical="4dp">

            <ImageView
                android:id="@+id/btn_prev_month"
                android:layout_width="@dimen/header_btn_size"
                android:layout_height="@dimen/header_btn_size"
                android:background="?attr/selectableItemBackgroundBorderless"
                android:clickable="true"
                android:contentDescription="@string/prev_month"
                android:focusable="true"
                android:padding="@dimen/header_btn_padding"
                android:src="@drawable/ic_back_arrow"
                app:tint="?attr/colorSecondary" />

            <TextView
                android:id="@+id/txt_month_year"
                android:layout_width="0dp"
                android:layout_height="wrap_content"
                android:layout_weight="1"
                android:gravity="center"
                android:textColor="?attr/colorPrimary"
                android:textSize="@dimen/text_title_md"
                android:textStyle="bold" />

            <ImageView
                android:id="@+id/btn_next_month"
                android:layout_width="@dimen/header_btn_size"
                android:layout_height="@dimen/header_btn_size"
                android:background="?attr/selectableItemBackgroundBorderless"
                android:clickable="true"
                android:contentDescription="@string/next_month"
                android:focusable="true"
                android:padding="@dimen/header_btn_padding"
                android:src="@drawable/ic_forward_arrow"
                app:tint="?attr/colorSecondary" />
        </LinearLayout>
    </com.google.android.material.card.MaterialCardView>

    <!-- View Mode Selector Toggle (Normal / Imsakiye) -->
    <com.google.android.material.button.MaterialButtonToggleGroup
        android:id="@+id/toggle_view_mode"
        android:layout_width="0dp"
        android:layout_height="wrap_content"
        android:layout_marginHorizontal="@dimen/screen_padding_h"
        android:layout_marginTop="8dp"
        app:checkedButton="@id/btn_mode_normal"
        app:layout_constraintEnd_toEndOf="parent"
        app:layout_constraintStart_toStartOf="parent"
        app:layout_constraintTop_toBottomOf="@id/month_bar"
        app:layout_constraintWidth_max="@dimen/content_max_width"
        app:selectionRequired="true"
        app:singleSelection="true">

        <com.google.android.material.button.MaterialButton
            android:id="@+id/btn_mode_normal"
            style="@style/Widget.Material3.Button.OutlinedButton"
            android:layout_width="0dp"
            android:layout_height="wrap_content"
            android:layout_weight="1"
            android:insetTop="0dp"
            android:insetBottom="0dp"
            android:minHeight="@dimen/btn_height_sm"
            android:text="@string/mode_normal"
            android:textSize="@dimen/text_body_sm"
            android:textStyle="bold"
            app:strokeColor="@color/card_stroke" />

        <com.google.android.material.button.MaterialButton
            android:id="@+id/btn_mode_imsakiye"
            style="@style/Widget.Material3.Button.OutlinedButton"
            android:layout_width="0dp"
            android:layout_height="wrap_content"
            android:layout_weight="1"
            android:insetTop="0dp"
            android:insetBottom="0dp"
            android:minHeight="@dimen/btn_height_sm"
            android:text="@string/mode_imsakiye"
            android:textSize="@dimen/text_body_sm"
            android:textStyle="bold"
            app:strokeColor="@color/card_stroke" />
    </com.google.android.material.button.MaterialButtonToggleGroup>

    <!-- Imsakiye Live Countdown Card -->
    <com.google.android.material.card.MaterialCardView
        android:id="@+id/card_imsakiye_live_info"
        android:layout_width="0dp"
        android:layout_height="wrap_content"
        android:layout_marginHorizontal="@dimen/screen_padding_h"
        android:layout_marginTop="8dp"
        android:visibility="gone"
        app:cardCornerRadius="@dimen/card_radius_md"
        app:cardElevation="2dp"
        app:layout_constraintEnd_toEndOf="parent"
        app:layout_constraintStart_toStartOf="parent"
        app:layout_constraintTop_toBottomOf="@id/toggle_view_mode"
        app:layout_constraintWidth_max="@dimen/content_max_width"
        app:strokeColor="@color/card_stroke"
        app:strokeWidth="1dp">

        <LinearLayout
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:background="@drawable/bg_dark_gradient_card"
            android:gravity="center"
            android:orientation="vertical"
            android:padding="@dimen/card_padding_compact">

            <TextView
                android:id="@+id/txt_imsakiye_target_label"
                android:layout_width="wrap_content"
                android:layout_height="wrap_content"
                android:text="@string/iftar_countdown_label"
                android:textColor="@color/gold"
                android:textSize="@dimen/text_body_md"
                android:textStyle="bold" />

            <Chronometer
                android:id="@+id/chrono_imsakiye_countdown"
                android:layout_width="wrap_content"
                android:layout_height="wrap_content"
                android:layout_marginTop="4dp"
                android:textColor="@color/white"
                android:textSize="@dimen/text_prayer_hero"
                android:textStyle="bold" />
        </LinearLayout>
    </com.google.android.material.card.MaterialCardView>

    <ProgressBar
        android:id="@+id/progress_loading"
        android:layout_width="wrap_content"
        android:layout_height="wrap_content"
        android:indeterminateTint="@color/secondary"
        app:layout_constraintBottom_toBottomOf="parent"
        app:layout_constraintEnd_toEndOf="parent"
        app:layout_constraintStart_toStartOf="parent"
        app:layout_constraintTop_toBottomOf="@id/card_imsakiye_live_info" />

    <TextView
        android:id="@+id/txt_error"
        android:layout_width="0dp"
        android:layout_height="wrap_content"
        android:layout_marginHorizontal="28dp"
        android:gravity="center"
        android:text="@string/aylik_vakitler_error"
        android:textColor="@color/text_muted"
        android:textSize="@dimen/text_body_md"
        android:visibility="gone"
        app:layout_constraintBottom_toBottomOf="parent"
        app:layout_constraintEnd_toEndOf="parent"
        app:layout_constraintStart_toStartOf="parent"
        app:layout_constraintTop_toBottomOf="@id/card_imsakiye_live_info" />

    <androidx.recyclerview.widget.RecyclerView
        android:id="@+id/rv_monthly"
        android:layout_width="0dp"
        android:layout_height="0dp"
        android:clipToPadding="false"
        android:padding="@dimen/screen_padding_h"
        android:visibility="gone"
        app:layout_constraintBottom_toBottomOf="parent"
        app:layout_constraintEnd_toEndOf="parent"
        app:layout_constraintStart_toStartOf="parent"
        app:layout_constraintTop_toBottomOf="@id/card_imsakiye_live_info"
        app:layout_constraintWidth_max="@dimen/content_max_width" />

</androidx.constraintlayout.widget.ConstraintLayout>
```

### 6.2 `app/src/main/res/layout/activity_dini_gunler.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<androidx.constraintlayout.widget.ConstraintLayout xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:app="http://schemas.android.com/apk/res-auto"
    android:layout_width="match_parent"
    android:layout_height="match_parent"
    android:background="@color/neutral_bg">

    <androidx.constraintlayout.widget.ConstraintLayout
        android:id="@+id/dini_header"
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:background="@color/header_bg"
        android:minHeight="@dimen/header_height"
        android:paddingHorizontal="@dimen/header_padding_h"
        app:layout_constraintTop_toTopOf="parent">

        <ImageView
            android:id="@+id/btn_back"
            android:layout_width="@dimen/header_btn_size"
            android:layout_height="@dimen/header_btn_size"
            android:background="?attr/selectableItemBackgroundBorderless"
            android:contentDescription="@string/desc_back"
            android:padding="@dimen/header_btn_padding"
            android:src="@drawable/ic_back_arrow"
            app:layout_constraintBottom_toBottomOf="parent"
            app:layout_constraintStart_toStartOf="parent"
            app:layout_constraintTop_toTopOf="parent"
            app:tint="@color/white" />

        <TextView
            android:layout_width="0dp"
            android:layout_height="wrap_content"
            android:layout_marginHorizontal="8dp"
            android:ellipsize="end"
            android:gravity="center"
            android:maxLines="1"
            android:text="@string/tool_dini_gunler"
            android:textColor="@color/white"
            android:textSize="@dimen/text_header_title"
            android:textStyle="bold"
            app:layout_constraintBottom_toBottomOf="parent"
            app:layout_constraintEnd_toEndOf="parent"
            app:layout_constraintStart_toEndOf="@id/btn_back"
            app:layout_constraintTop_toTopOf="parent" />
    </androidx.constraintlayout.widget.ConstraintLayout>

    <androidx.recyclerview.widget.RecyclerView
        android:id="@+id/rv_days"
        android:layout_width="0dp"
        android:layout_height="0dp"
        android:clipToPadding="false"
        android:padding="@dimen/screen_padding_h"
        app:layout_constraintBottom_toBottomOf="parent"
        app:layout_constraintEnd_toEndOf="parent"
        app:layout_constraintStart_toStartOf="parent"
        app:layout_constraintTop_toBottomOf="@id/dini_header"
        app:layout_constraintWidth_max="@dimen/content_max_width" />

</androidx.constraintlayout.widget.ConstraintLayout>
```

### 6.3 `app/src/main/res/layout/activity_dini_gun_detail.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<androidx.constraintlayout.widget.ConstraintLayout xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:app="http://schemas.android.com/apk/res-auto"
    android:layout_width="match_parent"
    android:layout_height="match_parent"
    android:background="?attr/colorSurface">

    <androidx.constraintlayout.widget.ConstraintLayout
        android:id="@+id/header"
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:background="@color/header_bg"
        android:minHeight="@dimen/header_min_height"
        android:paddingHorizontal="@dimen/header_padding_h"
        android:paddingVertical="10dp"
        app:layout_constraintTop_toTopOf="parent">

        <ImageView
            android:id="@+id/btn_back"
            android:layout_width="@dimen/header_btn_size"
            android:layout_height="@dimen/header_btn_size"
            android:background="?attr/selectableItemBackgroundBorderless"
            android:contentDescription="@string/desc_back"
            android:padding="@dimen/header_btn_padding"
            android:src="@drawable/ic_back_arrow"
            app:layout_constraintBottom_toBottomOf="parent"
            app:layout_constraintStart_toStartOf="parent"
            app:layout_constraintTop_toTopOf="parent"
            app:tint="@color/white" />

        <LinearLayout
            android:layout_width="0dp"
            android:layout_height="wrap_content"
            android:layout_marginHorizontal="10dp"
            android:gravity="center"
            android:orientation="vertical"
            app:layout_constraintBottom_toBottomOf="parent"
            app:layout_constraintEnd_toEndOf="parent"
            app:layout_constraintStart_toEndOf="@id/btn_back"
            app:layout_constraintTop_toTopOf="parent">

            <TextView
                android:id="@+id/txt_detail_title"
                android:layout_width="wrap_content"
                android:layout_height="wrap_content"
                android:gravity="center"
                android:textColor="@color/white"
                android:textSize="@dimen/text_header_title"
                android:textStyle="bold" />

            <TextView
                android:id="@+id/txt_detail_date"
                android:layout_width="wrap_content"
                android:layout_height="wrap_content"
                android:layout_marginTop="2dp"
                android:textColor="@color/secondary"
                android:textSize="@dimen/text_body_sm"
                android:textStyle="bold" />
        </LinearLayout>
    </androidx.constraintlayout.widget.ConstraintLayout>

    <androidx.recyclerview.widget.RecyclerView
        android:id="@+id/rv_sections"
        android:layout_width="0dp"
        android:layout_height="0dp"
        android:clipToPadding="false"
        android:padding="@dimen/screen_padding_h"
        app:layout_constraintBottom_toBottomOf="parent"
        app:layout_constraintEnd_toEndOf="parent"
        app:layout_constraintStart_toStartOf="parent"
        app:layout_constraintTop_toBottomOf="@id/header"
        app:layout_constraintWidth_max="@dimen/content_max_width" />

</androidx.constraintlayout.widget.ConstraintLayout>
```

### 6.4 `app/src/main/res/layout/activity_yakin_camiler.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<androidx.constraintlayout.widget.ConstraintLayout xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:app="http://schemas.android.com/apk/res-auto"
    android:layout_width="match_parent"
    android:layout_height="match_parent"
    android:background="?attr/colorSurface">

    <androidx.constraintlayout.widget.ConstraintLayout
        android:id="@+id/header"
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:background="@color/header_bg"
        android:minHeight="@dimen/header_height"
        android:paddingHorizontal="@dimen/header_padding_h"
        app:layout_constraintTop_toTopOf="parent">

        <ImageView
            android:id="@+id/btn_back"
            android:layout_width="@dimen/header_btn_size"
            android:layout_height="@dimen/header_btn_size"
            android:background="?attr/selectableItemBackgroundBorderless"
            android:contentDescription="@string/desc_back"
            android:padding="@dimen/header_btn_padding"
            android:src="@drawable/ic_back_arrow"
            app:layout_constraintBottom_toBottomOf="parent"
            app:layout_constraintStart_toStartOf="parent"
            app:layout_constraintTop_toTopOf="parent"
            app:tint="@color/white" />

        <TextView
            android:layout_width="0dp"
            android:layout_height="wrap_content"
            android:layout_marginHorizontal="8dp"
            android:ellipsize="end"
            android:gravity="center"
            android:maxLines="1"
            android:text="@string/mosques_title"
            android:textColor="@color/white"
            android:textSize="@dimen/text_header_title"
            android:textStyle="bold"
            app:layout_constraintBottom_toBottomOf="parent"
            app:layout_constraintEnd_toStartOf="@id/btn_open_external_maps"
            app:layout_constraintStart_toEndOf="@id/btn_back"
            app:layout_constraintTop_toTopOf="parent" />

        <ImageView
            android:id="@+id/btn_open_external_maps"
            android:layout_width="@dimen/header_btn_size"
            android:layout_height="@dimen/header_btn_size"
            android:background="?attr/selectableItemBackgroundBorderless"
            android:contentDescription="@string/mosques_open_all_maps"
            android:padding="@dimen/header_btn_padding"
            android:src="@drawable/ic_explore_24"
            app:layout_constraintBottom_toBottomOf="parent"
            app:layout_constraintEnd_toEndOf="parent"
            app:layout_constraintTop_toTopOf="parent"
            app:tint="@color/gold" />
    </androidx.constraintlayout.widget.ConstraintLayout>

    <TextView
        android:id="@+id/txt_mosques_subtitle"
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:background="?attr/colorSurfaceContainer"
        android:paddingHorizontal="@dimen/screen_padding_h"
        android:paddingVertical="10dp"
        android:text="@string/mosques_radius_info"
        android:textColor="?attr/colorOnSurfaceVariant"
        android:textSize="@dimen/text_caption"
        app:layout_constraintTop_toBottomOf="@id/header" />

    <ProgressBar
        android:id="@+id/progress_loading"
        android:layout_width="wrap_content"
        android:layout_height="wrap_content"
        android:indeterminateTint="@color/secondary"
        app:layout_constraintBottom_toTopOf="@id/btn_maps_fallback"
        app:layout_constraintEnd_toEndOf="parent"
        app:layout_constraintStart_toStartOf="parent"
        app:layout_constraintTop_toBottomOf="@id/txt_mosques_subtitle" />

    <TextView
        android:id="@+id/txt_empty_error"
        android:layout_width="0dp"
        android:layout_height="wrap_content"
        android:layout_marginHorizontal="24dp"
        android:gravity="center"
        android:text="@string/mosques_load_error"
        android:textColor="?attr/colorOnSurfaceVariant"
        android:textSize="@dimen/text_body_md"
        android:visibility="gone"
        app:layout_constraintBottom_toTopOf="@id/btn_maps_fallback"
        app:layout_constraintEnd_toEndOf="parent"
        app:layout_constraintStart_toStartOf="parent"
        app:layout_constraintTop_toBottomOf="@id/txt_mosques_subtitle" />

    <androidx.recyclerview.widget.RecyclerView
        android:id="@+id/rv_mosques"
        android:layout_width="0dp"
        android:layout_height="0dp"
        android:clipToPadding="false"
        android:padding="@dimen/screen_padding_h"
        android:visibility="gone"
        app:layout_constraintBottom_toTopOf="@id/btn_maps_fallback"
        app:layout_constraintEnd_toEndOf="parent"
        app:layout_constraintStart_toStartOf="parent"
        app:layout_constraintTop_toBottomOf="@id/txt_mosques_subtitle"
        app:layout_constraintWidth_max="@dimen/content_max_width" />

    <com.google.android.material.button.MaterialButton
        android:id="@+id/btn_maps_fallback"
        style="@style/Widget.Material3.Button.TonalButton"
        android:layout_width="0dp"
        android:layout_height="wrap_content"
        android:layout_marginHorizontal="@dimen/screen_padding_h"
        android:layout_marginBottom="@dimen/bottom_nav_margin_b"
        android:minHeight="@dimen/btn_height_md"
        android:text="@string/mosques_open_all_maps"
        android:textAllCaps="false"
        android:textSize="@dimen/text_body_md"
        app:cornerRadius="@dimen/card_radius_md"
        app:icon="@drawable/ic_explore_24"
        app:layout_constraintBottom_toBottomOf="parent"
        app:layout_constraintEnd_toEndOf="parent"
        app:layout_constraintStart_toStartOf="parent"
        app:layout_constraintWidth_max="@dimen/content_max_width" />

</androidx.constraintlayout.widget.ConstraintLayout>
```

### 6.5 `app/src/main/res/layout/activity_zekat_calculator.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<androidx.constraintlayout.widget.ConstraintLayout xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:app="http://schemas.android.com/apk/res-auto"
    android:layout_width="match_parent"
    android:layout_height="match_parent"
    android:background="?attr/colorSurface">

    <androidx.constraintlayout.widget.ConstraintLayout
        android:id="@+id/zekat_header"
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:background="@color/header_bg"
        android:minHeight="@dimen/header_height"
        android:paddingHorizontal="@dimen/header_padding_h"
        app:layout_constraintTop_toTopOf="parent">

        <ImageView
            android:id="@+id/btn_back"
            android:layout_width="@dimen/header_btn_size"
            android:layout_height="@dimen/header_btn_size"
            android:background="?attr/selectableItemBackgroundBorderless"
            android:contentDescription="@string/desc_back"
            android:padding="@dimen/header_btn_padding"
            android:src="@drawable/ic_back_arrow"
            app:layout_constraintBottom_toBottomOf="parent"
            app:layout_constraintStart_toStartOf="parent"
            app:layout_constraintTop_toTopOf="parent"
            app:tint="@color/white" />

        <TextView
            android:layout_width="0dp"
            android:layout_height="wrap_content"
            android:layout_marginHorizontal="8dp"
            android:ellipsize="end"
            android:gravity="center"
            android:maxLines="1"
            android:text="@string/zekat_title"
            android:textColor="@color/white"
            android:textSize="@dimen/text_header_title"
            android:textStyle="bold"
            app:layout_constraintBottom_toBottomOf="parent"
            app:layout_constraintEnd_toEndOf="parent"
            app:layout_constraintStart_toEndOf="@id/btn_back"
            app:layout_constraintTop_toTopOf="parent" />
    </androidx.constraintlayout.widget.ConstraintLayout>

    <androidx.core.widget.NestedScrollView
        android:layout_width="0dp"
        android:layout_height="0dp"
        app:layout_constraintBottom_toBottomOf="parent"
        app:layout_constraintEnd_toEndOf="parent"
        app:layout_constraintStart_toStartOf="parent"
        app:layout_constraintTop_toBottomOf="@id/zekat_header"
        app:layout_constraintWidth_max="@dimen/content_max_width">

        <LinearLayout
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:orientation="vertical"
            android:padding="@dimen/screen_padding_h"
            android:paddingBottom="@dimen/screen_bottom_pad">

            <com.google.android.material.chip.ChipGroup
                android:id="@+id/chip_group_zekat_mode"
                android:layout_width="wrap_content"
                android:layout_height="wrap_content"
                android:layout_gravity="center_horizontal"
                app:selectionRequired="true"
                app:singleSelection="true">

                <com.google.android.material.chip.Chip
                    android:id="@+id/chip_mode_zekat"
                    style="@style/Widget.Material3.Chip.Filter"
                    android:layout_width="wrap_content"
                    android:layout_height="wrap_content"
                    android:checked="true"
                    android:text="@string/zekat_tab_zekat" />

                <com.google.android.material.chip.Chip
                    android:id="@+id/chip_mode_fitre"
                    style="@style/Widget.Material3.Chip.Filter"
                    android:layout_width="wrap_content"
                    android:layout_height="wrap_content"
                    android:text="@string/zekat_tab_fitre" />
            </com.google.android.material.chip.ChipGroup>

            <!-- Zekat Paneli -->
            <com.google.android.material.card.MaterialCardView
                android:id="@+id/card_zekat_form"
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:layout_marginTop="10dp"
                app:cardBackgroundColor="?attr/colorSurfaceContainer"
                app:cardCornerRadius="@dimen/card_radius_lg"
                app:cardElevation="2dp"
                app:strokeColor="@color/card_stroke"
                app:strokeWidth="1dp">

                <LinearLayout
                    android:layout_width="match_parent"
                    android:layout_height="wrap_content"
                    android:orientation="vertical"
                    android:padding="@dimen/card_padding">

                    <com.google.android.material.textfield.TextInputLayout
                        style="@style/Widget.Material3.TextInputLayout.OutlinedBox"
                        android:layout_width="match_parent"
                        android:layout_height="wrap_content"
                        android:hint="@string/zekat_cash_hint">
                        <com.google.android.material.textfield.TextInputEditText
                            android:id="@+id/et_cash"
                            android:layout_width="match_parent"
                            android:layout_height="wrap_content"
                            android:inputType="numberDecimal" />
                    </com.google.android.material.textfield.TextInputLayout>

                    <com.google.android.material.textfield.TextInputLayout
                        style="@style/Widget.Material3.TextInputLayout.OutlinedBox"
                        android:layout_width="match_parent"
                        android:layout_height="wrap_content"
                        android:layout_marginTop="10dp"
                        android:hint="@string/zekat_forex_hint">
                        <com.google.android.material.textfield.TextInputEditText
                            android:id="@+id/et_forex"
                            android:layout_width="match_parent"
                            android:layout_height="wrap_content"
                            android:inputType="numberDecimal" />
                    </com.google.android.material.textfield.TextInputLayout>

                    <LinearLayout
                        android:layout_width="match_parent"
                        android:layout_height="wrap_content"
                        android:layout_marginTop="10dp"
                        android:baselineAligned="false"
                        android:orientation="horizontal">

                        <com.google.android.material.textfield.TextInputLayout
                            style="@style/Widget.Material3.TextInputLayout.OutlinedBox"
                            android:layout_width="0dp"
                            android:layout_height="wrap_content"
                            android:layout_marginEnd="5dp"
                            android:layout_weight="1"
                            android:hint="@string/zekat_gold_hint">
                            <com.google.android.material.textfield.TextInputEditText
                                android:id="@+id/et_gold"
                                android:layout_width="match_parent"
                                android:layout_height="wrap_content"
                                android:inputType="numberDecimal" />
                        </com.google.android.material.textfield.TextInputLayout>

                        <com.google.android.material.textfield.TextInputLayout
                            style="@style/Widget.Material3.TextInputLayout.OutlinedBox"
                            android:layout_width="0dp"
                            android:layout_height="wrap_content"
                            android:layout_marginStart="5dp"
                            android:layout_weight="1"
                            android:hint="@string/gold_price_per_gram">
                            <com.google.android.material.textfield.TextInputEditText
                                android:id="@+id/et_gold_price"
                                android:layout_width="match_parent"
                                android:layout_height="wrap_content"
                                android:inputType="numberDecimal"
                                android:text="3000" />
                        </com.google.android.material.textfield.TextInputLayout>
                    </LinearLayout>

                    <LinearLayout
                        android:layout_width="match_parent"
                        android:layout_height="wrap_content"
                        android:layout_marginTop="10dp"
                        android:baselineAligned="false"
                        android:orientation="horizontal">

                        <com.google.android.material.textfield.TextInputLayout
                            style="@style/Widget.Material3.TextInputLayout.OutlinedBox"
                            android:layout_width="0dp"
                            android:layout_height="wrap_content"
                            android:layout_marginEnd="5dp"
                            android:layout_weight="1"
                            android:hint="@string/zekat_silver_hint">
                            <com.google.android.material.textfield.TextInputEditText
                                android:id="@+id/et_silver"
                                android:layout_width="match_parent"
                                android:layout_height="wrap_content"
                                android:inputType="numberDecimal" />
                        </com.google.android.material.textfield.TextInputLayout>

                        <com.google.android.material.textfield.TextInputLayout
                            style="@style/Widget.Material3.TextInputLayout.OutlinedBox"
                            android:layout_width="0dp"
                            android:layout_height="wrap_content"
                            android:layout_marginStart="5dp"
                            android:layout_weight="1"
                            android:hint="@string/silver_price_per_gram">
                            <com.google.android.material.textfield.TextInputEditText
                                android:id="@+id/et_silver_price"
                                android:layout_width="match_parent"
                                android:layout_height="wrap_content"
                                android:inputType="numberDecimal"
                                android:text="38" />
                        </com.google.android.material.textfield.TextInputLayout>
                    </LinearLayout>

                    <com.google.android.material.textfield.TextInputLayout
                        style="@style/Widget.Material3.TextInputLayout.OutlinedBox"
                        android:layout_width="match_parent"
                        android:layout_height="wrap_content"
                        android:layout_marginTop="10dp"
                        android:hint="@string/zekat_trade_goods_hint">
                        <com.google.android.material.textfield.TextInputEditText
                            android:id="@+id/et_trade_goods"
                            android:layout_width="match_parent"
                            android:layout_height="wrap_content"
                            android:inputType="numberDecimal" />
                    </com.google.android.material.textfield.TextInputLayout>

                    <com.google.android.material.textfield.TextInputLayout
                        style="@style/Widget.Material3.TextInputLayout.OutlinedBox"
                        android:layout_width="match_parent"
                        android:layout_height="wrap_content"
                        android:layout_marginTop="10dp"
                        android:hint="@string/zekat_debts_hint">
                        <com.google.android.material.textfield.TextInputEditText
                            android:id="@+id/et_debts"
                            android:layout_width="match_parent"
                            android:layout_height="wrap_content"
                            android:inputType="numberDecimal" />
                    </com.google.android.material.textfield.TextInputLayout>

                    <com.google.android.material.button.MaterialButton
                        android:id="@+id/btn_calculate"
                        android:layout_width="match_parent"
                        android:layout_height="wrap_content"
                        android:layout_marginTop="16dp"
                        android:minHeight="@dimen/btn_height_md"
                        android:text="@string/zekat_calculate"
                        android:textSize="@dimen/text_title_md"
                        app:cornerRadius="@dimen/card_radius_md" />
                </LinearLayout>
            </com.google.android.material.card.MaterialCardView>

            <!-- Fitre & Fidye Paneli -->
            <com.google.android.material.card.MaterialCardView
                android:id="@+id/card_fitre_form"
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:layout_marginTop="10dp"
                android:visibility="gone"
                app:cardBackgroundColor="?attr/colorSurfaceContainer"
                app:cardCornerRadius="@dimen/card_radius_lg"
                app:cardElevation="2dp"
                app:strokeColor="@color/card_stroke"
                app:strokeWidth="1dp">

                <LinearLayout
                    android:layout_width="match_parent"
                    android:layout_height="wrap_content"
                    android:orientation="vertical"
                    android:padding="@dimen/card_padding">

                    <com.google.android.material.textfield.TextInputLayout
                        style="@style/Widget.Material3.TextInputLayout.OutlinedBox"
                        android:layout_width="match_parent"
                        android:layout_height="wrap_content"
                        android:hint="@string/fitre_person_count_hint">
                        <com.google.android.material.textfield.TextInputEditText
                            android:id="@+id/et_fitre_persons"
                            android:layout_width="match_parent"
                            android:layout_height="wrap_content"
                            android:inputType="number"
                            android:text="1" />
                    </com.google.android.material.textfield.TextInputLayout>

                    <com.google.android.material.textfield.TextInputLayout
                        style="@style/Widget.Material3.TextInputLayout.OutlinedBox"
                        android:layout_width="match_parent"
                        android:layout_height="wrap_content"
                        android:layout_marginTop="10dp"
                        android:hint="@string/fitre_days_hint">
                        <com.google.android.material.textfield.TextInputEditText
                            android:id="@+id/et_fitre_days"
                            android:layout_width="match_parent"
                            android:layout_height="wrap_content"
                            android:inputType="number"
                            android:text="1" />
                    </com.google.android.material.textfield.TextInputLayout>

                    <com.google.android.material.textfield.TextInputLayout
                        style="@style/Widget.Material3.TextInputLayout.OutlinedBox"
                        android:layout_width="match_parent"
                        android:layout_height="wrap_content"
                        android:layout_marginTop="10dp"
                        android:hint="@string/fitre_amount_hint">
                        <com.google.android.material.textfield.TextInputEditText
                            android:id="@+id/et_fitre_amount"
                            android:layout_width="match_parent"
                            android:layout_height="wrap_content"
                            android:inputType="numberDecimal"
                            android:text="180" />
                    </com.google.android.material.textfield.TextInputLayout>

                    <com.google.android.material.button.MaterialButton
                        android:id="@+id/btn_calculate_fitre"
                        android:layout_width="match_parent"
                        android:layout_height="wrap_content"
                        android:layout_marginTop="16dp"
                        android:minHeight="@dimen/btn_height_md"
                        android:text="@string/zekat_calculate"
                        android:textSize="@dimen/text_title_md"
                        app:cornerRadius="@dimen/card_radius_md" />
                </LinearLayout>
            </com.google.android.material.card.MaterialCardView>

            <!-- Sonuç Kartı -->
            <com.google.android.material.card.MaterialCardView
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:layout_marginTop="@dimen/card_margin_v"
                app:cardCornerRadius="@dimen/card_radius_md"
                app:cardElevation="3dp"
                app:strokeColor="@color/card_stroke"
                app:strokeWidth="1dp">

                <LinearLayout
                    android:layout_width="match_parent"
                    android:layout_height="wrap_content"
                    android:background="@drawable/bg_dark_gradient_card"
                    android:orientation="vertical"
                    android:padding="@dimen/card_padding">

                    <TextView
                        android:id="@+id/txt_result"
                        android:layout_width="match_parent"
                        android:layout_height="wrap_content"
                        android:gravity="center"
                        android:lineSpacingExtra="4dp"
                        android:text="@string/zekat_result_initial"
                        android:textColor="@color/gold"
                        android:textSize="@dimen/text_title_md"
                        android:textStyle="bold" />
                </LinearLayout>
            </com.google.android.material.card.MaterialCardView>
        </LinearLayout>
    </androidx.core.widget.NestedScrollView>

</androidx.constraintlayout.widget.ConstraintLayout>
```

### 6.6 `app/src/main/res/layout/activity_notification_settings.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<androidx.constraintlayout.widget.ConstraintLayout xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:app="http://schemas.android.com/apk/res-auto"
    android:layout_width="match_parent"
    android:layout_height="match_parent"
    android:background="?attr/colorSurface">

    <androidx.constraintlayout.widget.ConstraintLayout
        android:id="@+id/header"
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:background="@color/header_bg"
        android:minHeight="@dimen/header_height"
        android:paddingHorizontal="@dimen/header_padding_h"
        app:layout_constraintTop_toTopOf="parent">

        <ImageView
            android:id="@+id/btn_back"
            android:layout_width="@dimen/header_btn_size"
            android:layout_height="@dimen/header_btn_size"
            android:background="?attr/selectableItemBackgroundBorderless"
            android:contentDescription="@string/desc_back"
            android:padding="@dimen/header_btn_padding"
            android:src="@drawable/ic_back_arrow"
            app:layout_constraintBottom_toBottomOf="parent"
            app:layout_constraintStart_toStartOf="parent"
            app:layout_constraintTop_toTopOf="parent"
            app:tint="@color/white" />

        <TextView
            android:layout_width="0dp"
            android:layout_height="wrap_content"
            android:layout_marginHorizontal="8dp"
            android:ellipsize="end"
            android:gravity="center"
            android:maxLines="1"
            android:text="@string/notif_settings_title"
            android:textColor="@color/white"
            android:textSize="@dimen/text_header_title"
            android:textStyle="bold"
            app:layout_constraintBottom_toBottomOf="parent"
            app:layout_constraintEnd_toEndOf="parent"
            app:layout_constraintStart_toEndOf="@id/btn_back"
            app:layout_constraintTop_toTopOf="parent" />
    </androidx.constraintlayout.widget.ConstraintLayout>

    <androidx.core.widget.NestedScrollView
        android:layout_width="0dp"
        android:layout_height="0dp"
        app:layout_constraintBottom_toBottomOf="parent"
        app:layout_constraintEnd_toEndOf="parent"
        app:layout_constraintStart_toStartOf="parent"
        app:layout_constraintTop_toBottomOf="@id/header"
        app:layout_constraintWidth_max="@dimen/content_max_width">

        <LinearLayout
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:orientation="vertical"
            android:padding="@dimen/screen_padding_h"
            android:paddingBottom="@dimen/screen_bottom_pad">

            <!-- General Settings Section -->
            <TextView
                android:layout_width="wrap_content"
                android:layout_height="wrap_content"
                android:layout_marginStart="4dp"
                android:layout_marginBottom="8dp"
                android:text="@string/notif_general_section"
                android:textColor="?attr/colorPrimary"
                android:textSize="@dimen/text_body_md"
                android:textStyle="bold" />

            <com.google.android.material.card.MaterialCardView
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                app:cardBackgroundColor="?attr/colorSurfaceContainer"
                app:cardCornerRadius="@dimen/card_radius_md"
                app:cardElevation="2dp"
                app:strokeWidth="0dp">

                <LinearLayout
                    android:layout_width="match_parent"
                    android:layout_height="wrap_content"
                    android:orientation="vertical"
                    android:padding="@dimen/card_padding_compact">

                    <!-- Master Toggle -->
                    <LinearLayout
                        android:layout_width="match_parent"
                        android:layout_height="wrap_content"
                        android:gravity="center_vertical"
                        android:orientation="horizontal"
                        android:paddingVertical="6dp">

                        <ImageView
                            android:layout_width="24dp"
                            android:layout_height="24dp"
                            android:contentDescription="@null"
                            android:src="@drawable/ic_notifications"
                            app:tint="?attr/colorSecondary" />

                        <LinearLayout
                            android:layout_width="0dp"
                            android:layout_height="wrap_content"
                            android:layout_marginHorizontal="12dp"
                            android:layout_weight="1"
                            android:orientation="vertical">

                            <TextView
                                android:layout_width="wrap_content"
                                android:layout_height="wrap_content"
                                android:text="@string/notif_master_toggle"
                                android:textColor="?attr/colorOnSurface"
                                android:textSize="@dimen/text_title_md"
                                android:textStyle="bold" />

                            <TextView
                                android:layout_width="wrap_content"
                                android:layout_height="wrap_content"
                                android:text="@string/notif_master_desc"
                                android:textColor="?attr/colorOnSurfaceVariant"
                                android:textSize="@dimen/text_caption" />
                        </LinearLayout>

                        <com.google.android.material.materialswitch.MaterialSwitch
                            android:id="@+id/switch_master"
                            android:layout_width="wrap_content"
                            android:layout_height="wrap_content" />
                    </LinearLayout>

                    <com.google.android.material.divider.MaterialDivider
                        android:layout_width="match_parent"
                        android:layout_height="wrap_content"
                        android:layout_marginVertical="6dp" />

                    <!-- Ongoing Persistent Notification Bar Toggle -->
                    <LinearLayout
                        android:layout_width="match_parent"
                        android:layout_height="wrap_content"
                        android:gravity="center_vertical"
                        android:orientation="horizontal"
                        android:paddingVertical="6dp">

                        <ImageView
                            android:layout_width="24dp"
                            android:layout_height="24dp"
                            android:contentDescription="@null"
                            android:src="@drawable/ic_mosque"
                            app:tint="?attr/colorSecondary" />

                        <LinearLayout
                            android:layout_width="0dp"
                            android:layout_height="wrap_content"
                            android:layout_marginHorizontal="12dp"
                            android:layout_weight="1"
                            android:orientation="vertical">

                            <TextView
                                android:layout_width="wrap_content"
                                android:layout_height="wrap_content"
                                android:text="@string/notif_ongoing_toggle"
                                android:textColor="?attr/colorOnSurface"
                                android:textSize="@dimen/text_title_md"
                                android:textStyle="bold" />

                            <TextView
                                android:layout_width="wrap_content"
                                android:layout_height="wrap_content"
                                android:text="@string/notif_ongoing_desc"
                                android:textColor="?attr/colorOnSurfaceVariant"
                                android:textSize="@dimen/text_caption" />
                        </LinearLayout>

                        <com.google.android.material.materialswitch.MaterialSwitch
                            android:id="@+id/switch_ongoing_notif"
                            android:layout_width="wrap_content"
                            android:layout_height="wrap_content" />
                    </LinearLayout>

                    <com.google.android.material.divider.MaterialDivider
                        android:layout_width="match_parent"
                        android:layout_height="wrap_content"
                        android:layout_marginVertical="6dp" />

                    <!-- Ezan Toggle -->
                    <LinearLayout
                        android:layout_width="match_parent"
                        android:layout_height="wrap_content"
                        android:gravity="center_vertical"
                        android:orientation="horizontal"
                        android:paddingVertical="6dp">

                        <ImageView
                            android:layout_width="24dp"
                            android:layout_height="24dp"
                            android:contentDescription="@null"
                            android:src="@drawable/ic_volume_up"
                            app:tint="?attr/colorSecondary" />

                        <LinearLayout
                            android:layout_width="0dp"
                            android:layout_height="wrap_content"
                            android:layout_marginHorizontal="12dp"
                            android:layout_weight="1"
                            android:orientation="vertical">

                            <TextView
                                android:layout_width="wrap_content"
                                android:layout_height="wrap_content"
                                android:text="@string/notif_ezan_toggle"
                                android:textColor="?attr/colorOnSurface"
                                android:textSize="@dimen/text_title_md"
                                android:textStyle="bold" />

                            <TextView
                                android:layout_width="wrap_content"
                                android:layout_height="wrap_content"
                                android:text="@string/notif_ezan_desc"
                                android:textColor="?attr/colorOnSurfaceVariant"
                                android:textSize="@dimen/text_caption" />
                        </LinearLayout>

                        <com.google.android.material.materialswitch.MaterialSwitch
                            android:id="@+id/switch_ezan"
                            android:layout_width="wrap_content"
                            android:layout_height="wrap_content" />
                    </LinearLayout>

                    <com.google.android.material.divider.MaterialDivider
                        android:layout_width="match_parent"
                        android:layout_height="wrap_content"
                        android:layout_marginVertical="6dp" />

                    <!-- Ezan Sound / Maqam Picker -->
                    <LinearLayout
                        android:id="@+id/row_ezan_sound"
                        android:layout_width="match_parent"
                        android:layout_height="wrap_content"
                        android:background="?attr/selectableItemBackground"
                        android:clickable="true"
                        android:focusable="true"
                        android:gravity="center_vertical"
                        android:orientation="horizontal"
                        android:paddingVertical="8dp">

                        <ImageView
                            android:layout_width="24dp"
                            android:layout_height="24dp"
                            android:contentDescription="@null"
                            android:src="@drawable/ic_mosque"
                            app:tint="?attr/colorSecondary" />

                        <LinearLayout
                            android:layout_width="0dp"
                            android:layout_height="wrap_content"
                            android:layout_marginHorizontal="12dp"
                            android:layout_weight="1"
                            android:orientation="vertical">

                            <TextView
                                android:layout_width="wrap_content"
                                android:layout_height="wrap_content"
                                android:text="@string/notif_ezan_sound_title"
                                android:textColor="?attr/colorOnSurface"
                                android:textSize="@dimen/text_title_md"
                                android:textStyle="bold" />

                            <TextView
                                android:id="@+id/txt_ezan_sound_value"
                                android:layout_width="wrap_content"
                                android:layout_height="wrap_content"
                                android:text="@string/ezan_sound_classic"
                                android:textColor="?attr/colorSecondary"
                                android:textSize="@dimen/text_caption" />
                        </LinearLayout>

                        <ImageView
                            android:layout_width="20dp"
                            android:layout_height="20dp"
                            android:contentDescription="@null"
                            android:src="@drawable/ic_forward_arrow"
                            app:tint="?attr/colorOnSurfaceVariant" />
                    </LinearLayout>

                    <com.google.android.material.divider.MaterialDivider
                        android:layout_width="match_parent"
                        android:layout_height="wrap_content"
                        android:layout_marginVertical="6dp" />

                    <!-- Pre Custom Toggle -->
                    <LinearLayout
                        android:layout_width="match_parent"
                        android:layout_height="wrap_content"
                        android:gravity="center_vertical"
                        android:orientation="horizontal"
                        android:paddingVertical="6dp">

                        <ImageView
                            android:layout_width="24dp"
                            android:layout_height="24dp"
                            android:contentDescription="@null"
                            android:src="@drawable/ic_alarm"
                            app:tint="?attr/colorSecondary" />

                        <TextView
                            android:id="@+id/txt_pre_custom_label"
                            android:layout_width="0dp"
                            android:layout_height="wrap_content"
                            android:layout_marginHorizontal="12dp"
                            android:layout_weight="1"
                            android:text="@string/notif_pre_45_toggle"
                            android:textColor="?attr/colorOnSurface"
                            android:textSize="@dimen/text_title_md" />

                        <com.google.android.material.materialswitch.MaterialSwitch
                            android:id="@+id/switch_pre_45"
                            android:layout_width="wrap_content"
                            android:layout_height="wrap_content" />
                    </LinearLayout>

                    <com.google.android.material.divider.MaterialDivider
                        android:layout_width="match_parent"
                        android:layout_height="wrap_content"
                        android:layout_marginVertical="6dp" />

                    <!-- Erken Uyarı Süresi Seçici -->
                    <LinearLayout
                        android:id="@+id/row_pre_minutes"
                        android:layout_width="match_parent"
                        android:layout_height="wrap_content"
                        android:background="?attr/selectableItemBackground"
                        android:clickable="true"
                        android:focusable="true"
                        android:gravity="center_vertical"
                        android:orientation="horizontal"
                        android:paddingVertical="8dp">

                        <ImageView
                            android:layout_width="24dp"
                            android:layout_height="24dp"
                            android:contentDescription="@null"
                            android:src="@drawable/ic_alarm"
                            app:tint="?attr/colorSecondary" />

                        <LinearLayout
                            android:layout_width="0dp"
                            android:layout_height="wrap_content"
                            android:layout_marginHorizontal="12dp"
                            android:layout_weight="1"
                            android:orientation="vertical">

                            <TextView
                                android:layout_width="wrap_content"
                                android:layout_height="wrap_content"
                                android:text="@string/notif_pre_minutes_title"
                                android:textColor="?attr/colorOnSurface"
                                android:textSize="@dimen/text_title_md"
                                android:textStyle="bold" />

                            <TextView
                                android:id="@+id/txt_pre_minutes_value"
                                android:layout_width="wrap_content"
                                android:layout_height="wrap_content"
                                android:textColor="?attr/colorSecondary"
                                android:textSize="@dimen/text_caption" />
                        </LinearLayout>

                        <ImageView
                            android:layout_width="20dp"
                            android:layout_height="20dp"
                            android:contentDescription="@null"
                            android:src="@drawable/ic_forward_arrow"
                            app:tint="?attr/colorOnSurfaceVariant" />
                    </LinearLayout>

                    <com.google.android.material.divider.MaterialDivider
                        android:layout_width="match_parent"
                        android:layout_height="wrap_content"
                        android:layout_marginVertical="6dp" />

                    <!-- DND -->
                    <LinearLayout
                        android:layout_width="match_parent"
                        android:layout_height="wrap_content"
                        android:gravity="center_vertical"
                        android:orientation="horizontal"
                        android:paddingVertical="6dp">

                        <ImageView
                            android:layout_width="24dp"
                            android:layout_height="24dp"
                            android:contentDescription="@null"
                            android:src="@drawable/ic_dnd"
                            app:tint="?attr/colorSecondary" />

                        <LinearLayout
                            android:layout_width="0dp"
                            android:layout_height="wrap_content"
                            android:layout_marginHorizontal="12dp"
                            android:layout_weight="1"
                            android:orientation="vertical">

                            <TextView
                                android:layout_width="wrap_content"
                                android:layout_height="wrap_content"
                                android:text="@string/notif_dnd_title"
                                android:textColor="?attr/colorOnSurface"
                                android:textSize="@dimen/text_title_md"
                                android:textStyle="bold" />

                            <TextView
                                android:layout_width="wrap_content"
                                android:layout_height="wrap_content"
                                android:text="@string/notif_dnd_desc"
                                android:textColor="?attr/colorOnSurfaceVariant"
                                android:textSize="@dimen/text_caption" />
                        </LinearLayout>

                        <com.google.android.material.materialswitch.MaterialSwitch
                            android:id="@+id/switch_dnd"
                            android:layout_width="wrap_content"
                            android:layout_height="wrap_content" />
                    </LinearLayout>

                    <com.google.android.material.divider.MaterialDivider
                        android:layout_width="match_parent"
                        android:layout_height="wrap_content"
                        android:layout_marginVertical="6dp" />

                    <!-- Pre 15 Toggle -->
                    <LinearLayout
                        android:layout_width="match_parent"
                        android:layout_height="wrap_content"
                        android:gravity="center_vertical"
                        android:orientation="horizontal"
                        android:paddingVertical="6dp">

                        <ImageView
                            android:layout_width="24dp"
                            android:layout_height="24dp"
                            android:contentDescription="@null"
                            android:src="@drawable/ic_alarm"
                            app:tint="?attr/colorSecondary" />

                        <TextView
                            android:layout_width="0dp"
                            android:layout_height="wrap_content"
                            android:layout_marginHorizontal="12dp"
                            android:layout_weight="1"
                            android:text="@string/notif_pre_15_toggle"
                            android:textColor="?attr/colorOnSurface"
                            android:textSize="@dimen/text_title_md" />

                        <com.google.android.material.materialswitch.MaterialSwitch
                            android:id="@+id/switch_pre_15"
                            android:layout_width="wrap_content"
                            android:layout_height="wrap_content" />
                    </LinearLayout>

                    <com.google.android.material.button.MaterialButton
                        android:id="@+id/btn_test_ezan"
                        style="@style/Widget.Material3.Button.OutlinedButton"
                        android:layout_width="match_parent"
                        android:layout_height="wrap_content"
                        android:layout_marginTop="12dp"
                        android:minHeight="@dimen/btn_height_md"
                        android:text="@string/ezan_test_play"
                        android:textAllCaps="false"
                        android:textColor="?attr/colorSecondary"
                        app:cornerRadius="@dimen/card_radius_sm"
                        app:icon="@drawable/ic_volume_up"
                        app:iconGravity="textStart"
                        app:iconTint="?attr/colorSecondary"
                        app:strokeColor="?attr/colorSecondary" />

                    <TextView
                        android:layout_width="match_parent"
                        android:layout_height="wrap_content"
                        android:layout_marginTop="8dp"
                        android:text="@string/ezan_custom_file_note"
                        android:textColor="?attr/colorOnSurfaceVariant"
                        android:textSize="@dimen/text_micro" />
                </LinearLayout>
            </com.google.android.material.card.MaterialCardView>

            <!-- Per-Prayer Section -->
            <TextView
                android:layout_width="wrap_content"
                android:layout_height="wrap_content"
                android:layout_marginStart="4dp"
                android:layout_marginTop="18dp"
                android:layout_marginBottom="8dp"
                android:text="@string/notif_prayers_section"
                android:textColor="?attr/colorPrimary"
                android:textSize="@dimen/text_body_md"
                android:textStyle="bold" />

            <com.google.android.material.card.MaterialCardView
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                app:cardBackgroundColor="?attr/colorSurfaceContainer"
                app:cardCornerRadius="@dimen/card_radius_md"
                app:cardElevation="2dp"
                app:strokeWidth="0dp">

                <LinearLayout
                    android:layout_width="match_parent"
                    android:layout_height="wrap_content"
                    android:orientation="vertical"
                    android:padding="@dimen/card_padding_compact">

                    <!-- Imsak -->
                    <LinearLayout
                        android:layout_width="match_parent"
                        android:layout_height="wrap_content"
                        android:gravity="center_vertical"
                        android:orientation="horizontal"
                        android:paddingVertical="4dp">
                        <ImageView android:layout_width="@dimen/icon_box_sm" android:layout_height="@dimen/icon_box_sm" android:background="@drawable/bg_tool_icon" android:padding="7dp" android:contentDescription="@null" android:src="@drawable/ic_imsak" app:tint="@color/secondary" />
                        <TextView android:layout_width="0dp" android:layout_height="wrap_content" android:layout_marginHorizontal="12dp" android:layout_weight="1" android:text="@string/imsak" android:textColor="?attr/colorOnSurface" android:textSize="@dimen/text_title_md" />
                        <com.google.android.material.materialswitch.MaterialSwitch android:id="@+id/switch_fajr" android:layout_width="wrap_content" android:layout_height="wrap_content" />
                    </LinearLayout>

                    <com.google.android.material.divider.MaterialDivider android:layout_width="match_parent" android:layout_height="wrap_content" android:layout_marginVertical="4dp" />

                    <!-- Gunes -->
                    <LinearLayout
                        android:layout_width="match_parent"
                        android:layout_height="wrap_content"
                        android:gravity="center_vertical"
                        android:orientation="horizontal"
                        android:paddingVertical="4dp">
                        <ImageView android:layout_width="@dimen/icon_box_sm" android:layout_height="@dimen/icon_box_sm" android:background="@drawable/bg_tool_icon" android:padding="7dp" android:contentDescription="@null" android:src="@drawable/ic_gunes" app:tint="@color/secondary" />
                        <TextView android:layout_width="0dp" android:layout_height="wrap_content" android:layout_marginHorizontal="12dp" android:layout_weight="1" android:text="@string/gunes" android:textColor="?attr/colorOnSurface" android:textSize="@dimen/text_title_md" />
                        <com.google.android.material.materialswitch.MaterialSwitch android:id="@+id/switch_sunrise" android:layout_width="wrap_content" android:layout_height="wrap_content" />
                    </LinearLayout>

                    <com.google.android.material.divider.MaterialDivider android:layout_width="match_parent" android:layout_height="wrap_content" android:layout_marginVertical="4dp" />

                    <!-- Ogle -->
                    <LinearLayout
                        android:layout_width="match_parent"
                        android:layout_height="wrap_content"
                        android:gravity="center_vertical"
                        android:orientation="horizontal"
                        android:paddingVertical="4dp">
                        <ImageView android:layout_width="@dimen/icon_box_sm" android:layout_height="@dimen/icon_box_sm" android:background="@drawable/bg_tool_icon" android:padding="7dp" android:contentDescription="@null" android:src="@drawable/ic_ogle" app:tint="@color/secondary" />
                        <TextView android:layout_width="0dp" android:layout_height="wrap_content" android:layout_marginHorizontal="12dp" android:layout_weight="1" android:text="@string/ogle" android:textColor="?attr/colorOnSurface" android:textSize="@dimen/text_title_md" />
                        <com.google.android.material.materialswitch.MaterialSwitch android:id="@+id/switch_dhuhr" android:layout_width="wrap_content" android:layout_height="wrap_content" />
                    </LinearLayout>

                    <com.google.android.material.divider.MaterialDivider android:layout_width="match_parent" android:layout_height="wrap_content" android:layout_marginVertical="4dp" />

                    <!-- Ikindi -->
                    <LinearLayout
                        android:layout_width="match_parent"
                        android:layout_height="wrap_content"
                        android:gravity="center_vertical"
                        android:orientation="horizontal"
                        android:paddingVertical="4dp">
                        <ImageView android:layout_width="@dimen/icon_box_sm" android:layout_height="@dimen/icon_box_sm" android:background="@drawable/bg_tool_icon" android:padding="7dp" android:contentDescription="@null" android:src="@drawable/ic_ikindi" app:tint="@color/secondary" />
                        <TextView android:layout_width="0dp" android:layout_height="wrap_content" android:layout_marginHorizontal="12dp" android:layout_weight="1" android:text="@string/ikindi" android:textColor="?attr/colorOnSurface" android:textSize="@dimen/text_title_md" />
                        <com.google.android.material.materialswitch.MaterialSwitch android:id="@+id/switch_asr" android:layout_width="wrap_content" android:layout_height="wrap_content" />
                    </LinearLayout>

                    <com.google.android.material.divider.MaterialDivider android:layout_width="match_parent" android:layout_height="wrap_content" android:layout_marginVertical="4dp" />

                    <!-- Aksam -->
                    <LinearLayout
                        android:layout_width="match_parent"
                        android:layout_height="wrap_content"
                        android:gravity="center_vertical"
                        android:orientation="horizontal"
                        android:paddingVertical="4dp">
                        <ImageView android:layout_width="@dimen/icon_box_sm" android:layout_height="@dimen/icon_box_sm" android:background="@drawable/bg_tool_icon" android:padding="7dp" android:contentDescription="@null" android:src="@drawable/ic_aksam" app:tint="@color/secondary" />
                        <TextView android:layout_width="0dp" android:layout_height="wrap_content" android:layout_marginHorizontal="12dp" android:layout_weight="1" android:text="@string/aksam" android:textColor="?attr/colorOnSurface" android:textSize="@dimen/text_title_md" />
                        <com.google.android.material.materialswitch.MaterialSwitch android:id="@+id/switch_maghrib" android:layout_width="wrap_content" android:layout_height="wrap_content" />
                    </LinearLayout>

                    <com.google.android.material.divider.MaterialDivider android:layout_width="match_parent" android:layout_height="wrap_content" android:layout_marginVertical="4dp" />

                    <!-- Yatsi -->
                    <LinearLayout
                        android:layout_width="match_parent"
                        android:layout_height="wrap_content"
                        android:gravity="center_vertical"
                        android:orientation="horizontal"
                        android:paddingVertical="4dp">
                        <ImageView android:layout_width="@dimen/icon_box_sm" android:layout_height="@dimen/icon_box_sm" android:background="@drawable/bg_tool_icon" android:padding="7dp" android:contentDescription="@null" android:src="@drawable/ic_yatsi" app:tint="@color/secondary" />
                        <TextView android:layout_width="0dp" android:layout_height="wrap_content" android:layout_marginHorizontal="12dp" android:layout_weight="1" android:text="@string/yatsi" android:textColor="?attr/colorOnSurface" android:textSize="@dimen/text_title_md" />
                        <com.google.android.material.materialswitch.MaterialSwitch android:id="@+id/switch_isha" android:layout_width="wrap_content" android:layout_height="wrap_content" />
                    </LinearLayout>
                </LinearLayout>
            </com.google.android.material.card.MaterialCardView>
        </LinearLayout>
    </androidx.core.widget.NestedScrollView>

</androidx.constraintlayout.widget.ConstraintLayout>
```

### 6.7 `app/src/main/res/layout/activity_location.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<androidx.constraintlayout.widget.ConstraintLayout xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:app="http://schemas.android.com/apk/res-auto"
    android:layout_width="match_parent"
    android:layout_height="match_parent"
    android:background="?attr/colorSurface">

    <com.google.android.material.appbar.MaterialToolbar
        android:id="@+id/toolbar"
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:minHeight="?attr/actionBarSize"
        app:layout_constraintTop_toTopOf="parent"
        app:navigationIcon="@drawable/ic_back_arrow"
        app:title="@string/select_location" />

    <androidx.core.widget.NestedScrollView
        android:layout_width="0dp"
        android:layout_height="0dp"
        android:fillViewport="true"
        app:layout_constraintBottom_toBottomOf="parent"
        app:layout_constraintEnd_toEndOf="parent"
        app:layout_constraintStart_toStartOf="parent"
        app:layout_constraintTop_toBottomOf="@id/toolbar"
        app:layout_constraintWidth_max="@dimen/content_max_width">

        <LinearLayout
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:gravity="center"
            android:orientation="vertical"
            android:padding="@dimen/card_padding">

            <TextView
                android:layout_width="wrap_content"
                android:layout_height="wrap_content"
                android:fontFamily="serif"
                android:gravity="center"
                android:text="@string/select_location"
                android:textColor="?attr/colorPrimary"
                android:textSize="@dimen/text_display_lg"
                android:textStyle="bold" />

            <TextView
                android:layout_width="wrap_content"
                android:layout_height="wrap_content"
                android:layout_marginHorizontal="@dimen/screen_padding_h"
                android:layout_marginTop="10dp"
                android:gravity="center"
                android:text="@string/welcome_desc"
                android:textColor="?attr/colorOnSurfaceVariant"
                android:textSize="@dimen/text_body_md" />

            <com.google.android.material.button.MaterialButton
                android:id="@+id/btn_auto_location"
                style="@style/Widget.Material3.Button.OutlinedButton"
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:layout_marginTop="24dp"
                android:minHeight="@dimen/btn_height_lg"
                android:text="@string/auto_location"
                android:textAllCaps="false"
                android:textColor="?attr/colorSecondary"
                app:cornerRadius="@dimen/card_radius_md"
                app:icon="@drawable/ic_explore_24"
                app:iconGravity="textStart"
                app:iconTint="?attr/colorSecondary"
                app:strokeColor="?attr/colorSecondary"
                app:strokeWidth="1dp" />

            <LinearLayout
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:layout_marginVertical="18dp"
                android:gravity="center"
                android:orientation="horizontal">

                <com.google.android.material.divider.MaterialDivider
                    android:layout_width="0dp"
                    android:layout_height="wrap_content"
                    android:layout_weight="1"
                    app:dividerColor="?attr/colorOutlineVariant" />

                <TextView
                    android:layout_width="wrap_content"
                    android:layout_height="wrap_content"
                    android:layout_marginHorizontal="14dp"
                    android:text="@string/or"
                    android:textAllCaps="true"
                    android:textColor="?attr/colorOutline"
                    android:textSize="@dimen/text_micro"
                    android:textStyle="bold" />

                <com.google.android.material.divider.MaterialDivider
                    android:layout_width="0dp"
                    android:layout_height="wrap_content"
                    android:layout_weight="1"
                    app:dividerColor="?attr/colorOutlineVariant" />
            </LinearLayout>

            <com.google.android.material.textfield.TextInputLayout
                style="@style/Widget.Material3.TextInputLayout.OutlinedBox.ExposedDropdownMenu"
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                app:boxCornerRadiusBottomEnd="@dimen/card_radius_md"
                app:boxCornerRadiusBottomStart="@dimen/card_radius_md"
                app:boxCornerRadiusTopEnd="@dimen/card_radius_md"
                app:boxCornerRadiusTopStart="@dimen/card_radius_md"
                app:boxStrokeColor="?attr/colorOutlineVariant"
                app:endIconTint="?attr/colorSecondary"
                app:hintEnabled="false"
                app:startIconDrawable="@drawable/ic_search_rounded"
                app:startIconTint="?attr/colorSecondary">

                <AutoCompleteTextView
                    android:id="@+id/spinner_city"
                    android:layout_width="match_parent"
                    android:layout_height="wrap_content"
                    android:hint="@string/search_city"
                    android:inputType="none"
                    android:minHeight="@dimen/input_height"
                    android:paddingVertical="14dp" />
            </com.google.android.material.textfield.TextInputLayout>

            <com.google.android.material.textfield.TextInputLayout
                android:id="@+id/input_district_container"
                style="@style/Widget.Material3.TextInputLayout.OutlinedBox.ExposedDropdownMenu"
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:layout_marginTop="12dp"
                android:visibility="gone"
                app:boxCornerRadiusBottomEnd="@dimen/card_radius_md"
                app:boxCornerRadiusBottomStart="@dimen/card_radius_md"
                app:boxCornerRadiusTopEnd="@dimen/card_radius_md"
                app:boxCornerRadiusTopStart="@dimen/card_radius_md">

                <AutoCompleteTextView
                    android:id="@+id/spinner_district"
                    android:layout_width="match_parent"
                    android:layout_height="wrap_content"
                    android:hint="@string/select_district"
                    android:inputType="none"
                    android:minHeight="@dimen/input_height" />
            </com.google.android.material.textfield.TextInputLayout>

            <com.google.android.material.button.MaterialButton
                android:id="@+id/btn_save"
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:layout_marginTop="24dp"
                android:backgroundTint="?attr/colorSecondary"
                android:minHeight="@dimen/btn_height_lg"
                android:text="@string/btn_save"
                android:textAllCaps="false"
                android:textColor="?attr/colorOnSecondary"
                android:textStyle="bold"
                app:cornerRadius="32dp" />

        </LinearLayout>
    </androidx.core.widget.NestedScrollView>

</androidx.constraintlayout.widget.ConstraintLayout>
```

### 6.8 `app/src/main/res/layout/activity_about.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<androidx.core.widget.NestedScrollView xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:app="http://schemas.android.com/apk/res-auto"
    xmlns:tools="http://schemas.android.com/tools"
    android:layout_width="match_parent"
    android:layout_height="match_parent"
    android:background="?attr/colorSurface"
    tools:context=".AboutActivity">

    <androidx.constraintlayout.widget.ConstraintLayout
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:paddingHorizontal="@dimen/card_margin_h"
        android:paddingTop="@dimen/screen_padding_v"
        android:paddingBottom="@dimen/screen_bottom_pad">

        <LinearLayout
            android:layout_width="0dp"
            android:layout_height="wrap_content"
            android:orientation="vertical"
            app:layout_constraintEnd_toEndOf="parent"
            app:layout_constraintStart_toStartOf="parent"
            app:layout_constraintTop_toTopOf="parent"
            app:layout_constraintWidth_max="@dimen/content_max_width">

            <!-- Hero Card -->
            <com.google.android.material.card.MaterialCardView
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                app:cardCornerRadius="@dimen/card_radius_lg"
                app:cardElevation="4dp"
                app:strokeColor="@color/card_stroke"
                app:strokeWidth="1dp">

                <LinearLayout
                    android:layout_width="match_parent"
                    android:layout_height="wrap_content"
                    android:background="@drawable/bg_dark_gradient_card"
                    android:gravity="center_horizontal"
                    android:orientation="vertical"
                    android:padding="@dimen/card_padding">

                    <LinearLayout
                        android:layout_width="match_parent"
                        android:layout_height="wrap_content"
                        android:gravity="center_vertical"
                        android:orientation="horizontal">

                        <ImageView
                            android:id="@+id/btn_back"
                            android:layout_width="@dimen/action_btn_size"
                            android:layout_height="@dimen/action_btn_size"
                            android:background="@drawable/bg_hero_icon"
                            android:clickable="true"
                            android:contentDescription="@string/desc_back"
                            android:focusable="true"
                            android:foreground="?attr/selectableItemBackgroundBorderless"
                            android:padding="9dp"
                            android:src="@drawable/ic_back_arrow"
                            app:tint="@color/gold" />

                        <TextView
                            android:layout_width="0dp"
                            android:layout_height="wrap_content"
                            android:layout_marginEnd="@dimen/action_btn_size"
                            android:layout_weight="1"
                            android:gravity="center"
                            android:text="@string/nav_about"
                            android:textColor="@color/white"
                            android:textSize="@dimen/text_header_title"
                            android:textStyle="bold" />
                    </LinearLayout>

                    <ImageView
                        android:layout_width="@dimen/about_logo_size"
                        android:layout_height="@dimen/about_logo_size"
                        android:layout_marginTop="14dp"
                        android:background="@drawable/bg_hero_icon"
                        android:contentDescription="@string/logo_desc"
                        android:padding="12dp"
                        android:src="@drawable/ic_logo" />

                    <TextView
                        android:layout_width="wrap_content"
                        android:layout_height="wrap_content"
                        android:layout_marginTop="10dp"
                        android:text="@string/app_name"
                        android:textColor="@color/white"
                        android:textSize="@dimen/text_title_lg"
                        android:textStyle="bold" />

                    <TextView
                        android:layout_width="wrap_content"
                        android:layout_height="wrap_content"
                        android:layout_marginTop="4dp"
                        android:gravity="center"
                        android:letterSpacing="0.08"
                        android:text="@string/slogan"
                        android:textColor="@color/gold"
                        android:textSize="@dimen/text_micro"
                        android:textStyle="bold" />

                    <TextView
                        android:id="@+id/txt_about_hero_version"
                        android:layout_width="wrap_content"
                        android:layout_height="wrap_content"
                        android:layout_marginTop="10dp"
                        android:background="@drawable/bg_hero_icon"
                        android:paddingHorizontal="14dp"
                        android:paddingVertical="5dp"
                        android:textColor="@color/gold"
                        android:textSize="@dimen/text_caption"
                        android:textStyle="bold" />
                </LinearLayout>
            </com.google.android.material.card.MaterialCardView>

            <!-- Short Info Card -->
            <com.google.android.material.card.MaterialCardView
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:layout_marginTop="@dimen/card_margin_v"
                app:cardBackgroundColor="?attr/colorSurfaceContainer"
                app:cardCornerRadius="@dimen/card_radius_md"
                app:cardElevation="2dp"
                app:strokeColor="@color/card_stroke"
                app:strokeWidth="1dp">

                <LinearLayout
                    android:layout_width="match_parent"
                    android:layout_height="wrap_content"
                    android:orientation="vertical"
                    android:padding="@dimen/card_padding">

                    <LinearLayout
                        android:layout_width="match_parent"
                        android:layout_height="wrap_content"
                        android:gravity="center_vertical"
                        android:orientation="horizontal">

                        <ImageView
                            android:layout_width="@dimen/icon_box_sm"
                            android:layout_height="@dimen/icon_box_sm"
                            android:background="@drawable/bg_tool_icon"
                            android:contentDescription="@null"
                            android:padding="8dp"
                            android:src="@drawable/ic_about"
                            app:tint="@color/secondary" />

                        <TextView
                            android:layout_width="wrap_content"
                            android:layout_height="wrap_content"
                            android:layout_marginStart="10dp"
                            android:text="@string/nav_about"
                            android:textColor="?attr/colorPrimary"
                            android:textSize="@dimen/text_title_md"
                            android:textStyle="bold" />
                    </LinearLayout>

                    <TextView
                        android:layout_width="match_parent"
                        android:layout_height="wrap_content"
                        android:layout_marginTop="10dp"
                        android:lineSpacingExtra="5dp"
                        android:text="@string/about_description"
                        android:textColor="?attr/colorOnSurface"
                        android:textSize="@dimen/text_body_md" />
                </LinearLayout>
            </com.google.android.material.card.MaterialCardView>

            <!-- Producers Card -->
            <com.google.android.material.card.MaterialCardView
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:layout_marginTop="@dimen/card_margin_v"
                app:cardBackgroundColor="?attr/colorSurfaceContainer"
                app:cardCornerRadius="@dimen/card_radius_md"
                app:cardElevation="2dp"
                app:strokeColor="@color/card_stroke"
                app:strokeWidth="1dp">

                <LinearLayout
                    android:layout_width="match_parent"
                    android:layout_height="wrap_content"
                    android:orientation="vertical"
                    android:padding="@dimen/card_padding">

                    <LinearLayout
                        android:layout_width="match_parent"
                        android:layout_height="wrap_content"
                        android:gravity="center_vertical"
                        android:orientation="horizontal">

                        <ImageView
                            android:layout_width="@dimen/icon_box_sm"
                            android:layout_height="@dimen/icon_box_sm"
                            android:background="@drawable/bg_tool_icon"
                            android:contentDescription="@null"
                            android:padding="8dp"
                            android:src="@drawable/ic_person_rounded"
                            app:tint="@color/secondary" />

                        <TextView
                            android:layout_width="wrap_content"
                            android:layout_height="wrap_content"
                            android:layout_marginStart="10dp"
                            android:text="@string/about_producers_title"
                            android:textColor="?attr/colorPrimary"
                            android:textSize="@dimen/text_title_md"
                            android:textStyle="bold" />
                    </LinearLayout>

                    <!-- Producer 1 -->
                    <LinearLayout
                        android:layout_width="match_parent"
                        android:layout_height="wrap_content"
                        android:layout_marginTop="12dp"
                        android:gravity="center_vertical"
                        android:orientation="horizontal">

                        <TextView
                            android:layout_width="0dp"
                            android:layout_height="wrap_content"
                            android:layout_marginEnd="8dp"
                            android:layout_weight="1"
                            android:text="Mehmet Savaş"
                            android:textColor="?attr/colorOnSurface"
                            android:textSize="@dimen/text_title_md"
                            android:textStyle="bold" />

                        <TextView
                            android:layout_width="wrap_content"
                            android:layout_height="wrap_content"
                            android:background="@drawable/bg_countdown_pill"
                            android:paddingHorizontal="10dp"
                            android:paddingVertical="4dp"
                            android:text="@string/about_producer_role"
                            android:textColor="?attr/colorPrimary"
                            android:textSize="@dimen/text_micro"
                            android:textStyle="bold" />
                    </LinearLayout>

                    <View
                        android:layout_width="match_parent"
                        android:layout_height="1dp"
                        android:layout_marginVertical="10dp"
                        android:background="@color/card_stroke" />

                    <!-- Producer 2 -->
                    <LinearLayout
                        android:layout_width="match_parent"
                        android:layout_height="wrap_content"
                        android:gravity="center_vertical"
                        android:orientation="horizontal">

                        <TextView
                            android:layout_width="0dp"
                            android:layout_height="wrap_content"
                            android:layout_marginEnd="8dp"
                            android:layout_weight="1"
                            android:text="Muhammed Yasin Korkut"
                            android:textColor="?attr/colorOnSurface"
                            android:textSize="@dimen/text_title_md"
                            android:textStyle="bold" />

                        <TextView
                            android:layout_width="wrap_content"
                            android:layout_height="wrap_content"
                            android:background="@drawable/bg_countdown_pill"
                            android:paddingHorizontal="10dp"
                            android:paddingVertical="4dp"
                            android:text="@string/about_producer_role"
                            android:textColor="?attr/colorPrimary"
                            android:textSize="@dimen/text_micro"
                            android:textStyle="bold" />
                    </LinearLayout>
                </LinearLayout>
            </com.google.android.material.card.MaterialCardView>

            <!-- Software Developers Card -->
            <com.google.android.material.card.MaterialCardView
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:layout_marginTop="@dimen/card_margin_v"
                app:cardBackgroundColor="?attr/colorSurfaceContainer"
                app:cardCornerRadius="@dimen/card_radius_md"
                app:cardElevation="2dp"
                app:strokeColor="@color/card_stroke"
                app:strokeWidth="1dp">

                <LinearLayout
                    android:layout_width="match_parent"
                    android:layout_height="wrap_content"
                    android:orientation="vertical"
                    android:padding="@dimen/card_padding">

                    <LinearLayout
                        android:layout_width="match_parent"
                        android:layout_height="wrap_content"
                        android:gravity="center_vertical"
                        android:orientation="horizontal">

                        <ImageView
                            android:layout_width="@dimen/icon_box_sm"
                            android:layout_height="@dimen/icon_box_sm"
                            android:background="@drawable/bg_tool_icon"
                            android:contentDescription="@null"
                            android:padding="8dp"
                            android:src="@drawable/ic_code"
                            app:tint="@color/secondary" />

                        <TextView
                            android:layout_width="wrap_content"
                            android:layout_height="wrap_content"
                            android:layout_marginStart="10dp"
                            android:text="@string/about_developers_title"
                            android:textColor="?attr/colorPrimary"
                            android:textSize="@dimen/text_title_md"
                            android:textStyle="bold" />
                    </LinearLayout>

                    <!-- Developer 1 -->
                    <LinearLayout
                        android:layout_width="match_parent"
                        android:layout_height="wrap_content"
                        android:layout_marginTop="12dp"
                        android:gravity="center_vertical"
                        android:orientation="horizontal">

                        <TextView
                            android:layout_width="0dp"
                            android:layout_height="wrap_content"
                            android:layout_marginEnd="8dp"
                            android:layout_weight="1"
                            android:text="Beyza Karakaş"
                            android:textColor="?attr/colorOnSurface"
                            android:textSize="@dimen/text_title_md"
                            android:textStyle="bold" />

                        <TextView
                            android:layout_width="wrap_content"
                            android:layout_height="wrap_content"
                            android:background="@drawable/bg_countdown_pill"
                            android:paddingHorizontal="10dp"
                            android:paddingVertical="4dp"
                            android:text="@string/about_developer_role"
                            android:textColor="?attr/colorPrimary"
                            android:textSize="@dimen/text_micro"
                            android:textStyle="bold" />
                    </LinearLayout>

                    <View
                        android:layout_width="match_parent"
                        android:layout_height="1dp"
                        android:layout_marginVertical="10dp"
                        android:background="@color/card_stroke" />

                    <!-- Developer 2 -->
                    <LinearLayout
                        android:layout_width="match_parent"
                        android:layout_height="wrap_content"
                        android:gravity="center_vertical"
                        android:orientation="horizontal">

                        <TextView
                            android:layout_width="0dp"
                            android:layout_height="wrap_content"
                            android:layout_marginEnd="8dp"
                            android:layout_weight="1"
                            android:text="Muhammed Yasin Korkut"
                            android:textColor="?attr/colorOnSurface"
                            android:textSize="@dimen/text_title_md"
                            android:textStyle="bold" />

                        <TextView
                            android:layout_width="wrap_content"
                            android:layout_height="wrap_content"
                            android:background="@drawable/bg_countdown_pill"
                            android:paddingHorizontal="10dp"
                            android:paddingVertical="4dp"
                            android:text="@string/about_developer_role"
                            android:textColor="?attr/colorPrimary"
                            android:textSize="@dimen/text_micro"
                            android:textStyle="bold" />
                    </LinearLayout>

                    <View
                        android:layout_width="match_parent"
                        android:layout_height="1dp"
                        android:layout_marginVertical="10dp"
                        android:background="@color/card_stroke" />

                    <!-- Developer 3 -->
                    <LinearLayout
                        android:layout_width="match_parent"
                        android:layout_height="wrap_content"
                        android:gravity="center_vertical"
                        android:orientation="horizontal">

                        <TextView
                            android:layout_width="0dp"
                            android:layout_height="wrap_content"
                            android:layout_marginEnd="8dp"
                            android:layout_weight="1"
                            android:text="Ömer Faruk Demiral"
                            android:textColor="?attr/colorOnSurface"
                            android:textSize="@dimen/text_title_md"
                            android:textStyle="bold" />

                        <TextView
                            android:layout_width="wrap_content"
                            android:layout_height="wrap_content"
                            android:background="@drawable/bg_countdown_pill"
                            android:paddingHorizontal="10dp"
                            android:paddingVertical="4dp"
                            android:text="@string/about_developer_role"
                            android:textColor="?attr/colorPrimary"
                            android:textSize="@dimen/text_micro"
                            android:textStyle="bold" />
                    </LinearLayout>
                </LinearLayout>
            </com.google.android.material.card.MaterialCardView>

            <!-- Partner Logos & Footer Card -->
            <com.google.android.material.card.MaterialCardView
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:layout_marginTop="@dimen/card_margin_v"
                app:cardBackgroundColor="?attr/colorSurfaceContainer"
                app:cardCornerRadius="@dimen/card_radius_md"
                app:cardElevation="2dp"
                app:strokeColor="@color/card_stroke"
                app:strokeWidth="1dp">

                <LinearLayout
                    android:layout_width="match_parent"
                    android:layout_height="wrap_content"
                    android:gravity="center_horizontal"
                    android:orientation="vertical"
                    android:padding="@dimen/card_padding">

                    <TextView
                        android:layout_width="wrap_content"
                        android:layout_height="wrap_content"
                        android:letterSpacing="0.04"
                        android:text="@string/about_companies_title"
                        android:textColor="?attr/colorPrimary"
                        android:textSize="@dimen/text_body_md"
                        android:textStyle="bold" />

                    <LinearLayout
                        android:layout_width="match_parent"
                        android:layout_height="wrap_content"
                        android:layout_marginTop="12dp"
                        android:baselineAligned="false"
                        android:orientation="horizontal">

                        <!-- Korkut Yazılım Logo Column -->
                        <LinearLayout
                            android:layout_width="0dp"
                            android:layout_height="wrap_content"
                            android:layout_marginEnd="6dp"
                            android:layout_weight="1"
                            android:gravity="center_horizontal"
                            android:orientation="vertical">

                            <com.google.android.material.card.MaterialCardView
                                android:layout_width="match_parent"
                                android:layout_height="@dimen/about_partner_height"
                                app:cardBackgroundColor="@color/white"
                                app:cardCornerRadius="@dimen/card_radius_md"
                                app:cardElevation="1dp"
                                app:strokeColor="@color/card_stroke"
                                app:strokeWidth="1dp">

                                <ImageView
                                    android:layout_width="match_parent"
                                    android:layout_height="match_parent"
                                    android:contentDescription="@string/company_korkut"
                                    android:padding="10dp"
                                    android:scaleType="fitCenter"
                                    android:src="@drawable/logo_korkut" />
                            </com.google.android.material.card.MaterialCardView>

                            <TextView
                                android:layout_width="match_parent"
                                android:layout_height="wrap_content"
                                android:layout_marginTop="8dp"
                                android:gravity="center"
                                android:text="@string/company_korkut"
                                android:textColor="?attr/colorOnSurfaceVariant"
                                android:textSize="@dimen/text_micro"
                                android:textStyle="bold" />
                        </LinearLayout>

                        <!-- Demiral Medya Logo Column -->
                        <LinearLayout
                            android:layout_width="0dp"
                            android:layout_height="wrap_content"
                            android:layout_marginStart="6dp"
                            android:layout_weight="1"
                            android:gravity="center_horizontal"
                            android:orientation="vertical">

                            <com.google.android.material.card.MaterialCardView
                                android:layout_width="match_parent"
                                android:layout_height="@dimen/about_partner_height"
                                app:cardBackgroundColor="@color/white"
                                app:cardCornerRadius="@dimen/card_radius_md"
                                app:cardElevation="1dp"
                                app:strokeColor="@color/card_stroke"
                                app:strokeWidth="1dp">

                                <ImageView
                                    android:layout_width="match_parent"
                                    android:layout_height="match_parent"
                                    android:contentDescription="@string/company_demiral"
                                    android:padding="12dp"
                                    android:scaleType="fitCenter"
                                    android:src="@drawable/logo_demiral_medya" />
                            </com.google.android.material.card.MaterialCardView>

                            <TextView
                                android:layout_width="match_parent"
                                android:layout_height="wrap_content"
                                android:layout_marginTop="8dp"
                                android:gravity="center"
                                android:text="@string/company_demiral"
                                android:textColor="?attr/colorOnSurfaceVariant"
                                android:textSize="@dimen/text_micro"
                                android:textStyle="bold" />
                        </LinearLayout>
                    </LinearLayout>

                    <View
                        android:layout_width="match_parent"
                        android:layout_height="1dp"
                        android:layout_marginVertical="14dp"
                        android:background="@color/card_stroke" />

                    <TextView
                        android:layout_width="match_parent"
                        android:layout_height="wrap_content"
                        android:gravity="center"
                        android:lineSpacingExtra="3dp"
                        android:text="@string/drawer_copyright"
                        android:textColor="?attr/colorOnSurface"
                        android:textSize="@dimen/text_caption"
                        android:textStyle="bold" />

                    <TextView
                        android:id="@+id/txt_about_footer_version"
                        android:layout_width="wrap_content"
                        android:layout_height="wrap_content"
                        android:layout_marginTop="6dp"
                        android:textColor="@color/secondary"
                        android:textSize="@dimen/text_caption"
                        android:textStyle="bold" />
                </LinearLayout>
            </com.google.android.material.card.MaterialCardView>

        </LinearLayout>
    </androidx.core.widget.ConstraintLayout>
</androidx.core.widget.NestedScrollView>
```

---
## 7. Adım 6: Tüm Liste Öğeleri (`item_*`) ve Widget'lar

### 7.1 `app/src/main/res/layout/item_aylik_vakit.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<com.google.android.material.card.MaterialCardView xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:app="http://schemas.android.com/apk/res-auto"
    xmlns:tools="http://schemas.android.com/tools"
    android:id="@+id/card_monthly_day"
    android:layout_width="match_parent"
    android:layout_height="wrap_content"
    android:layout_marginBottom="8dp"
    app:cardBackgroundColor="?attr/colorSurfaceContainer"
    app:cardCornerRadius="@dimen/card_radius_sm"
    app:cardElevation="2dp"
    app:strokeColor="@color/card_stroke"
    app:strokeWidth="1dp">

    <LinearLayout
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:orientation="vertical"
        android:padding="@dimen/card_padding_compact">

        <LinearLayout
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:gravity="center_vertical"
            android:orientation="horizontal">

            <TextView
                android:id="@+id/txt_day_date"
                android:layout_width="0dp"
                android:layout_height="wrap_content"
                android:layout_marginEnd="6dp"
                android:layout_weight="1"
                android:textColor="?attr/colorPrimary"
                android:textSize="@dimen/text_body_md"
                android:textStyle="bold"
                tools:text="26 Kasım 2026 (16 Cemaziyelevvel)" />

            <TextView
                android:id="@+id/txt_today_badge"
                android:layout_width="wrap_content"
                android:layout_height="wrap_content"
                android:background="@drawable/bg_countdown_pill"
                android:paddingHorizontal="8dp"
                android:paddingVertical="2dp"
                android:text="@string/today_badge"
                android:textColor="?attr/colorPrimary"
                android:textSize="@dimen/text_micro"
                android:textStyle="bold"
                android:visibility="gone" />
        </LinearLayout>

        <!-- Normal Mode: 6 Columns (Dar ekranda tek satırda sığar) -->
        <LinearLayout
            android:id="@+id/layout_normal_timings"
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:layout_marginTop="8dp"
            android:orientation="horizontal">

            <TextView
                android:id="@+id/txt_imsak"
                android:layout_width="0dp"
                android:layout_height="wrap_content"
                android:layout_weight="1"
                android:gravity="center"
                android:maxLines="2"
                android:textSize="@dimen/text_caption"
                app:autoSizeMaxTextSize="@dimen/text_caption"
                app:autoSizeMinTextSize="9sp"
                app:autoSizeTextType="uniform" />

            <TextView
                android:id="@+id/txt_gunes"
                android:layout_width="0dp"
                android:layout_height="wrap_content"
                android:layout_weight="1"
                android:gravity="center"
                android:maxLines="2"
                android:textSize="@dimen/text_caption"
                app:autoSizeMaxTextSize="@dimen/text_caption"
                app:autoSizeMinTextSize="9sp"
                app:autoSizeTextType="uniform" />

            <TextView
                android:id="@+id/txt_ogle"
                android:layout_width="0dp"
                android:layout_height="wrap_content"
                android:layout_weight="1"
                android:gravity="center"
                android:maxLines="2"
                android:textSize="@dimen/text_caption"
                app:autoSizeMaxTextSize="@dimen/text_caption"
                app:autoSizeMinTextSize="9sp"
                app:autoSizeTextType="uniform" />

            <TextView
                android:id="@+id/txt_ikindi"
                android:layout_width="0dp"
                android:layout_height="wrap_content"
                android:layout_weight="1"
                android:gravity="center"
                android:maxLines="2"
                android:textSize="@dimen/text_caption"
                app:autoSizeMaxTextSize="@dimen/text_caption"
                app:autoSizeMinTextSize="9sp"
                app:autoSizeTextType="uniform" />

            <TextView
                android:id="@+id/txt_aksam"
                android:layout_width="0dp"
                android:layout_height="wrap_content"
                android:layout_weight="1"
                android:gravity="center"
                android:maxLines="2"
                android:textSize="@dimen/text_caption"
                app:autoSizeMaxTextSize="@dimen/text_caption"
                app:autoSizeMinTextSize="9sp"
                app:autoSizeTextType="uniform" />

            <TextView
                android:id="@+id/txt_yatsi"
                android:layout_width="0dp"
                android:layout_height="wrap_content"
                android:layout_weight="1"
                android:gravity="center"
                android:maxLines="2"
                android:textSize="@dimen/text_caption"
                app:autoSizeMaxTextSize="@dimen/text_caption"
                app:autoSizeMinTextSize="9sp"
                app:autoSizeTextType="uniform" />
        </LinearLayout>

        <!-- Imsakiye Mode: 2 Prominent Columns (Sahur & Iftar) -->
        <LinearLayout
            android:id="@+id/layout_imsakiye_timings"
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:layout_marginTop="10dp"
            android:baselineAligned="false"
            android:gravity="center_vertical"
            android:orientation="horizontal"
            android:visibility="gone">

            <LinearLayout
                android:layout_width="0dp"
                android:layout_height="wrap_content"
                android:layout_marginEnd="5dp"
                android:layout_weight="1"
                android:background="@drawable/bg_dark_gradient_card"
                android:gravity="center"
                android:orientation="vertical"
                android:paddingVertical="10dp">

                <TextView
                    android:id="@+id/lbl_imsakiye_sahur"
                    android:layout_width="wrap_content"
                    android:layout_height="wrap_content"
                    android:text="@string/sahur"
                    android:textColor="@color/white"
                    android:textSize="@dimen/text_body_sm"
                    android:textStyle="bold" />

                <TextView
                    android:id="@+id/txt_imsakiye_sahur_time"
                    android:layout_width="wrap_content"
                    android:layout_height="wrap_content"
                    android:layout_marginTop="4dp"
                    android:textColor="@color/gold"
                    android:textSize="@dimen/text_countdown"
                    android:textStyle="bold"
                    tools:text="05:42" />
            </LinearLayout>

            <LinearLayout
                android:layout_width="0dp"
                android:layout_height="wrap_content"
                android:layout_marginStart="5dp"
                android:layout_weight="1"
                android:background="@drawable/bg_dark_gradient_card"
                android:gravity="center"
                android:orientation="vertical"
                android:paddingVertical="10dp">

                <TextView
                    android:id="@+id/lbl_imsakiye_iftar"
                    android:layout_width="wrap_content"
                    android:layout_height="wrap_content"
                    android:text="@string/iftar"
                    android:textColor="@color/white"
                    android:textSize="@dimen/text_body_sm"
                    android:textStyle="bold" />

                <TextView
                    android:id="@+id/txt_imsakiye_iftar_time"
                    android:layout_width="wrap_content"
                    android:layout_height="wrap_content"
                    android:layout_marginTop="4dp"
                    android:textColor="@color/gold"
                    android:textSize="@dimen/text_countdown"
                    android:textStyle="bold"
                    tools:text="18:15" />
            </LinearLayout>
        </LinearLayout>

    </LinearLayout>
</com.google.android.material.card.MaterialCardView>
```

### 7.2 `app/src/main/res/layout/item_dini_gun.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<com.google.android.material.card.MaterialCardView xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:app="http://schemas.android.com/apk/res-auto"
    android:id="@+id/card_dini_gun"
    android:layout_width="match_parent"
    android:layout_height="wrap_content"
    android:layout_marginVertical="6dp"
    app:cardCornerRadius="@dimen/card_radius_md"
    app:cardElevation="1dp"
    app:strokeColor="@color/card_stroke"
    app:strokeWidth="1dp">

    <RelativeLayout
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:padding="@dimen/card_padding_compact">

        <TextView
            android:id="@+id/txt_day_name"
            android:layout_width="wrap_content"
            android:layout_height="wrap_content"
            android:layout_alignParentStart="true"
            android:layout_marginEnd="8dp"
            android:layout_toStartOf="@id/txt_days_left"
            android:text="Ramazan Başlangıcı"
            android:textColor="@color/primary"
            android:textSize="@dimen/text_title_md"
            android:textStyle="bold" />

        <TextView
            android:id="@+id/txt_day_date"
            android:layout_width="wrap_content"
            android:layout_height="wrap_content"
            android:layout_below="@id/txt_day_name"
            android:layout_alignParentStart="true"
            android:layout_marginTop="4dp"
            android:layout_marginEnd="8dp"
            android:layout_toStartOf="@id/txt_days_left"
            android:text="20 Mart 2026"
            android:textColor="@color/secondary"
            android:textSize="@dimen/text_body_sm" />

        <TextView
            android:id="@+id/txt_days_left"
            android:layout_width="wrap_content"
            android:layout_height="wrap_content"
            android:layout_centerVertical="true"
            android:layout_marginEnd="6dp"
            android:layout_toStartOf="@id/img_arrow"
            android:background="@drawable/bg_countdown_pill"
            android:paddingHorizontal="9dp"
            android:paddingVertical="4dp"
            android:textColor="@color/primary"
            android:textSize="@dimen/text_micro"
            android:textStyle="bold"
            android:visibility="gone" />

        <ImageView
            android:id="@+id/img_arrow"
            android:layout_width="20dp"
            android:layout_height="20dp"
            android:layout_alignParentEnd="true"
            android:layout_centerVertical="true"
            android:contentDescription="@null"
            android:src="@drawable/ic_forward_arrow"
            app:tint="@color/secondary" />

    </RelativeLayout>
</com.google.android.material.card.MaterialCardView>
```

### 7.3 `app/src/main/res/layout/item_dini_gun_section.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<com.google.android.material.card.MaterialCardView xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:app="http://schemas.android.com/apk/res-auto"
    android:layout_width="match_parent"
    android:layout_height="wrap_content"
    android:layout_marginBottom="@dimen/card_margin_v"
    app:cardBackgroundColor="?attr/colorSurfaceContainer"
    app:cardCornerRadius="@dimen/card_radius_md"
    app:cardElevation="2dp"
    app:strokeColor="@color/card_stroke"
    app:strokeWidth="1dp">

    <LinearLayout
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:orientation="vertical"
        android:padding="@dimen/card_padding">

        <LinearLayout
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:gravity="center_vertical"
            android:orientation="horizontal">

            <ImageView
                android:id="@+id/img_section_icon"
                android:layout_width="22dp"
                android:layout_height="22dp"
                android:contentDescription="@null"
                android:src="@drawable/ic_info_rounded"
                app:tint="?attr/colorSecondary" />

            <TextView
                android:id="@+id/txt_section_heading"
                android:layout_width="0dp"
                android:layout_height="wrap_content"
                android:layout_marginStart="10dp"
                android:layout_weight="1"
                android:textColor="?attr/colorPrimary"
                android:textSize="@dimen/text_title_md"
                android:textStyle="bold" />
        </LinearLayout>

        <TextView
            android:id="@+id/txt_section_body"
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:layout_marginTop="10dp"
            android:lineSpacingExtra="5dp"
            android:textColor="?attr/colorOnSurfaceVariant"
            android:textSize="@dimen/text_body_md" />
    </LinearLayout>
</com.google.android.material.card.MaterialCardView>
```

### 7.4 `app/src/main/res/layout/item_dua.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<com.google.android.material.card.MaterialCardView xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:app="http://schemas.android.com/apk/res-auto"
    android:layout_width="match_parent"
    android:layout_height="wrap_content"
    android:layout_marginBottom="@dimen/card_margin_v"
    app:cardBackgroundColor="?attr/colorSurfaceContainer"
    app:cardCornerRadius="@dimen/card_radius_md"
    app:cardElevation="2dp"
    app:strokeColor="@color/card_stroke"
    app:strokeWidth="1dp">

    <LinearLayout
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:orientation="vertical"
        android:padding="@dimen/card_padding">

        <LinearLayout
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:gravity="center_vertical"
            android:orientation="horizontal">

            <TextView
                android:id="@+id/txt_dua_category"
                android:layout_width="wrap_content"
                android:layout_height="wrap_content"
                android:background="@drawable/bg_degree_label"
                android:paddingHorizontal="9dp"
                android:paddingVertical="3dp"
                android:textColor="@color/white"
                android:textSize="@dimen/text_micro"
                android:textStyle="bold" />

            <TextView
                android:id="@+id/txt_dua_title"
                android:layout_width="0dp"
                android:layout_height="wrap_content"
                android:layout_marginHorizontal="8dp"
                android:layout_weight="1"
                android:textColor="?attr/colorPrimary"
                android:textSize="@dimen/text_title_md"
                android:textStyle="bold" />

            <ImageView
                android:id="@+id/btn_share_dua"
                android:layout_width="@dimen/action_btn_size"
                android:layout_height="@dimen/action_btn_size"
                android:layout_marginEnd="2dp"
                android:background="?attr/selectableItemBackgroundBorderless"
                android:contentDescription="@string/share_title"
                android:padding="@dimen/action_btn_pad"
                android:src="@drawable/ic_share"
                app:tint="?attr/colorSecondary" />

            <ImageView
                android:id="@+id/btn_copy_dua"
                android:layout_width="@dimen/action_btn_size"
                android:layout_height="@dimen/action_btn_size"
                android:background="?attr/selectableItemBackgroundBorderless"
                android:contentDescription="@string/dua_copied"
                android:padding="@dimen/action_btn_pad"
                android:src="@drawable/ic_copy"
                app:tint="?attr/colorSecondary" />
        </LinearLayout>

        <com.google.android.material.card.MaterialCardView
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:layout_marginTop="10dp"
            app:cardBackgroundColor="@color/selected_lang_bg"
            app:cardCornerRadius="@dimen/card_radius_sm"
            app:cardElevation="0dp"
            app:strokeColor="@color/card_stroke"
            app:strokeWidth="1dp">

            <TextView
                android:id="@+id/txt_dua_arabic"
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:gravity="center"
                android:lineSpacingExtra="6dp"
                android:padding="@dimen/card_padding_compact"
                android:textColor="@color/secondary"
                android:textSize="@dimen/text_arabic_md"
                android:textStyle="bold" />
        </com.google.android.material.card.MaterialCardView>

        <TextView
            android:id="@+id/txt_dua_okunus"
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:layout_marginTop="10dp"
            android:lineSpacingExtra="4dp"
            android:textColor="?attr/colorOnSurface"
            android:textSize="@dimen/text_body_md"
            android:textStyle="italic" />

        <TextView
            android:id="@+id/txt_dua_anlam"
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:layout_marginTop="6dp"
            android:lineSpacingExtra="4dp"
            android:textColor="?attr/colorOnSurfaceVariant"
            android:textSize="@dimen/text_body_md" />

        <TextView
            android:id="@+id/txt_dua_not"
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:layout_marginTop="6dp"
            android:textColor="?attr/colorSecondary"
            android:textSize="@dimen/text_caption"
            android:visibility="gone" />

        <TextView
            android:id="@+id/txt_dua_kaynak"
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:layout_marginTop="8dp"
            android:gravity="end"
            android:textColor="@color/text_muted"
            android:textSize="@dimen/text_micro"
            android:textStyle="bold" />
    </LinearLayout>
</com.google.android.material.card.MaterialCardView>
```

### 7.5 `app/src/main/res/layout/item_esma.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<com.google.android.material.card.MaterialCardView xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:app="http://schemas.android.com/apk/res-auto"
    android:layout_width="match_parent"
    android:layout_height="wrap_content"
    android:layout_marginVertical="5dp"
    app:cardCornerRadius="@dimen/card_radius_md"
    app:cardElevation="2dp"
    app:strokeWidth="0dp">

    <LinearLayout
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:orientation="horizontal"
        android:padding="@dimen/card_padding_compact">

        <TextView
            android:id="@+id/txt_id"
            android:layout_width="@dimen/esma_badge_size"
            android:layout_height="@dimen/esma_badge_size"
            android:background="@drawable/bg_tool_icon"
            android:gravity="center"
            android:text="1"
            android:textColor="@color/primary"
            android:textSize="@dimen/text_body_sm"
            android:textStyle="bold" />

        <LinearLayout
            android:layout_width="0dp"
            android:layout_height="wrap_content"
            android:layout_marginStart="12dp"
            android:layout_weight="1"
            android:orientation="vertical">

            <TextView
                android:id="@+id/txt_arabic"
                android:layout_width="wrap_content"
                android:layout_height="wrap_content"
                android:text="الله"
                android:textColor="@color/primary"
                android:textSize="@dimen/text_arabic_md"
                android:textStyle="bold" />

            <TextView
                android:id="@+id/txt_turkish"
                android:layout_width="wrap_content"
                android:layout_height="wrap_content"
                android:layout_marginTop="4dp"
                android:text="Allah"
                android:textColor="@color/secondary"
                android:textSize="@dimen/text_title_md"
                android:textStyle="bold" />

            <TextView
                android:id="@+id/txt_meaning"
                android:layout_width="wrap_content"
                android:layout_height="wrap_content"
                android:layout_marginTop="4dp"
                android:text="Eşi benzeri olmayan, tek ilah."
                android:textColor="@color/text_muted"
                android:textSize="@dimen/text_body_sm" />
        </LinearLayout>
    </LinearLayout>
</com.google.android.material.card.MaterialCardView>
```

### 7.6 `app/src/main/res/layout/item_kaza_counter_card.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<com.google.android.material.card.MaterialCardView xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:app="http://schemas.android.com/apk/res-auto"
    xmlns:tools="http://schemas.android.com/tools"
    android:layout_width="match_parent"
    android:layout_height="wrap_content"
    android:layout_margin="4dp"
    app:cardBackgroundColor="?attr/colorSurfaceContainer"
    app:cardCornerRadius="@dimen/card_radius_md"
    app:cardElevation="2dp"
    app:strokeColor="@color/card_stroke"
    app:strokeWidth="1dp">

    <LinearLayout
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:gravity="center"
        android:orientation="vertical"
        android:padding="@dimen/card_padding_compact">

        <TextView
            android:id="@+id/txt_kaza_name"
            android:layout_width="wrap_content"
            android:layout_height="wrap_content"
            android:gravity="center"
            android:maxLines="1"
            android:textColor="?attr/colorOnSurface"
            android:textSize="@dimen/text_title_md"
            android:textStyle="bold"
            tools:text="Sabah" />

        <TextView
            android:id="@+id/txt_kaza_count"
            android:layout_width="wrap_content"
            android:layout_height="wrap_content"
            android:layout_marginVertical="8dp"
            android:textColor="?attr/colorPrimary"
            android:textSize="@dimen/text_prayer_hero"
            android:textStyle="bold"
            tools:text="365" />

        <LinearLayout
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:gravity="center"
            android:orientation="horizontal">

            <com.google.android.material.button.MaterialButton
                android:id="@+id/btn_kaza_decrement"
                style="@style/Widget.Material3.Button.OutlinedButton"
                android:layout_width="0dp"
                android:layout_height="wrap_content"
                android:layout_marginEnd="4dp"
                android:layout_weight="1"
                android:insetTop="0dp"
                android:insetBottom="0dp"
                android:minWidth="0dp"
                android:minHeight="@dimen/btn_height_sm"
                android:paddingHorizontal="4dp"
                android:text="-1"
                android:textColor="?attr/colorOnSurface"
                android:textSize="@dimen/text_body_md"
                android:textStyle="bold"
                app:cornerRadius="12dp"
                app:strokeColor="@color/card_stroke" />

            <com.google.android.material.button.MaterialButton
                android:id="@+id/btn_kaza_increment"
                style="@style/Widget.Material3.Button.TonalButton"
                android:layout_width="0dp"
                android:layout_height="wrap_content"
                android:layout_marginStart="4dp"
                android:layout_weight="1"
                android:backgroundTint="@color/selected_lang_bg"
                android:insetTop="0dp"
                android:insetBottom="0dp"
                android:minWidth="0dp"
                android:minHeight="@dimen/btn_height_sm"
                android:paddingHorizontal="4dp"
                android:text="+1"
                android:textColor="@color/secondary"
                android:textSize="@dimen/text_body_md"
                android:textStyle="bold"
                app:cornerRadius="12dp"
                app:strokeColor="@color/card_stroke"
                app:strokeWidth="1dp" />
        </LinearLayout>
    </LinearLayout>

</com.google.android.material.card.MaterialCardView>
```

### 7.7 `app/src/main/res/layout/item_mosque.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<com.google.android.material.card.MaterialCardView xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:app="http://schemas.android.com/apk/res-auto"
    android:layout_width="match_parent"
    android:layout_height="wrap_content"
    android:layout_marginBottom="8dp"
    android:clickable="true"
    android:focusable="true"
    app:cardBackgroundColor="?attr/colorSurfaceContainer"
    app:cardCornerRadius="@dimen/card_radius_md"
    app:cardElevation="2dp"
    app:strokeColor="@color/card_stroke"
    app:strokeWidth="1dp">

    <LinearLayout
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:gravity="center_vertical"
        android:orientation="horizontal"
        android:padding="@dimen/card_padding_compact">

        <ImageView
            android:layout_width="@dimen/icon_box_md"
            android:layout_height="@dimen/icon_box_md"
            android:background="@drawable/bg_tool_icon"
            android:contentDescription="@null"
            android:padding="9dp"
            android:src="@drawable/ic_mosque"
            app:tint="@color/secondary" />

        <LinearLayout
            android:layout_width="0dp"
            android:layout_height="wrap_content"
            android:layout_marginHorizontal="10dp"
            android:layout_weight="1"
            android:orientation="vertical">

            <TextView
                android:id="@+id/txt_mosque_name"
                android:layout_width="wrap_content"
                android:layout_height="wrap_content"
                android:ellipsize="end"
                android:maxLines="2"
                android:textColor="?attr/colorPrimary"
                android:textSize="@dimen/text_title_md"
                android:textStyle="bold" />

            <TextView
                android:id="@+id/txt_mosque_walk"
                android:layout_width="wrap_content"
                android:layout_height="wrap_content"
                android:layout_marginTop="2dp"
                android:textColor="?attr/colorOnSurfaceVariant"
                android:textSize="@dimen/text_caption" />
        </LinearLayout>

        <TextView
            android:id="@+id/txt_mosque_distance"
            android:layout_width="wrap_content"
            android:layout_height="wrap_content"
            android:layout_marginEnd="6dp"
            android:background="@drawable/bg_countdown_pill"
            android:paddingHorizontal="9dp"
            android:paddingVertical="4dp"
            android:textColor="?attr/colorPrimary"
            android:textSize="@dimen/text_caption"
            android:textStyle="bold" />

        <ImageView
            android:layout_width="18dp"
            android:layout_height="18dp"
            android:contentDescription="@null"
            android:src="@drawable/ic_forward_arrow"
            app:tint="@color/secondary" />
    </LinearLayout>
</com.google.android.material.card.MaterialCardView>
```

### 7.8 `app/src/main/res/layout/item_namaz_category.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<com.google.android.material.card.MaterialCardView xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:app="http://schemas.android.com/apk/res-auto"
    android:layout_width="match_parent"
    android:layout_height="wrap_content"
    android:layout_marginBottom="10dp"
    android:clickable="true"
    android:focusable="true"
    app:cardBackgroundColor="?attr/colorSurfaceContainer"
    app:cardCornerRadius="@dimen/card_radius_md"
    app:cardElevation="2dp"
    app:strokeColor="@color/card_stroke"
    app:strokeWidth="1dp">

    <LinearLayout
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:gravity="center_vertical"
        android:orientation="horizontal"
        android:padding="@dimen/card_padding_compact">

        <ImageView
            android:id="@+id/img_category_icon"
            android:layout_width="@dimen/icon_box_md"
            android:layout_height="@dimen/icon_box_md"
            android:background="@drawable/bg_tool_icon"
            android:contentDescription="@null"
            android:padding="9dp"
            android:src="@drawable/ic_imsak"
            app:tint="@color/secondary" />

        <LinearLayout
            android:layout_width="0dp"
            android:layout_height="wrap_content"
            android:layout_marginHorizontal="12dp"
            android:layout_weight="1"
            android:orientation="vertical">

            <TextView
                android:id="@+id/txt_category_title"
                android:layout_width="wrap_content"
                android:layout_height="wrap_content"
                android:textColor="?attr/colorPrimary"
                android:textSize="@dimen/text_title_md"
                android:textStyle="bold" />

            <TextView
                android:id="@+id/txt_category_subtitle"
                android:layout_width="wrap_content"
                android:layout_height="wrap_content"
                android:layout_marginTop="2dp"
                android:textColor="?attr/colorOnSurfaceVariant"
                android:textSize="@dimen/text_caption" />
        </LinearLayout>

        <ImageView
            android:layout_width="18dp"
            android:layout_height="18dp"
            android:contentDescription="@null"
            android:src="@drawable/ic_forward_arrow"
            app:tint="?attr/colorSecondary" />
    </LinearLayout>
</com.google.android.material.card.MaterialCardView>
```

### 7.9 `app/src/main/res/layout/item_namaz_detail_section.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<com.google.android.material.card.MaterialCardView xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:app="http://schemas.android.com/apk/res-auto"
    android:layout_width="match_parent"
    android:layout_height="wrap_content"
    android:layout_marginBottom="@dimen/card_margin_v"
    app:cardBackgroundColor="?attr/colorSurfaceContainer"
    app:cardCornerRadius="@dimen/card_radius_md"
    app:cardElevation="2dp"
    app:strokeColor="@color/card_stroke"
    app:strokeWidth="1dp">

    <LinearLayout
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:orientation="vertical"
        android:padding="@dimen/card_padding">

        <TextView
            android:id="@+id/txt_section_heading"
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:textColor="?attr/colorPrimary"
            android:textSize="@dimen/text_title_md"
            android:textStyle="bold" />

        <com.google.android.material.card.MaterialCardView
            android:id="@+id/card_posture_img"
            android:layout_width="@dimen/namaz_detail_img_size"
            android:layout_height="@dimen/namaz_detail_img_size"
            android:layout_gravity="center_horizontal"
            android:layout_marginTop="12dp"
            android:visibility="gone"
            app:cardCornerRadius="@dimen/card_radius_sm"
            app:cardElevation="0dp"
            app:strokeColor="@color/card_stroke"
            app:strokeWidth="1dp">

            <ImageView
                android:id="@+id/img_posture"
                android:layout_width="match_parent"
                android:layout_height="match_parent"
                android:contentDescription="@null"
                android:scaleType="centerCrop" />
        </com.google.android.material.card.MaterialCardView>

        <com.google.android.material.card.MaterialCardView
            android:id="@+id/card_arabic_box"
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:layout_marginTop="12dp"
            android:visibility="gone"
            app:cardBackgroundColor="@color/selected_lang_bg"
            app:cardCornerRadius="@dimen/card_radius_sm"
            app:cardElevation="0dp"
            app:strokeColor="@color/card_stroke"
            app:strokeWidth="1dp">

            <TextView
                android:id="@+id/txt_section_arabic"
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:gravity="center"
                android:lineSpacingExtra="6dp"
                android:padding="@dimen/card_padding_compact"
                android:textColor="@color/secondary"
                android:textSize="@dimen/text_arabic_md"
                android:textStyle="bold" />
        </com.google.android.material.card.MaterialCardView>

        <TextView
            android:id="@+id/txt_section_body"
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:layout_marginTop="10dp"
            android:lineSpacingExtra="5dp"
            android:textColor="?attr/colorOnSurfaceVariant"
            android:textSize="@dimen/text_body_md" />
    </LinearLayout>
</com.google.android.material.card.MaterialCardView>
```

### 7.10 `app/src/main/res/layout/item_namaz_rehber.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<com.google.android.material.card.MaterialCardView xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:app="http://schemas.android.com/apk/res-auto"
    android:layout_width="match_parent"
    android:layout_height="wrap_content"
    android:layout_marginBottom="10dp"
    app:cardBackgroundColor="?attr/colorSurfaceContainer"
    app:cardCornerRadius="@dimen/card_radius_md"
    app:cardElevation="2dp"
    app:strokeWidth="0dp">

    <LinearLayout
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:orientation="vertical"
        android:padding="@dimen/card_padding">

        <TextView
            android:id="@+id/txt_guide_title"
            android:layout_width="wrap_content"
            android:layout_height="wrap_content"
            android:textColor="?attr/colorPrimary"
            android:textSize="@dimen/text_title_md"
            android:textStyle="bold" />

        <TextView
            android:id="@+id/txt_guide_body"
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:layout_marginTop="8dp"
            android:lineSpacingExtra="4dp"
            android:textColor="?attr/colorOnSurfaceVariant"
            android:textSize="@dimen/text_body_md" />
    </LinearLayout>
</com.google.android.material.card.MaterialCardView>
```

### 7.11 `app/src/main/res/layout/item_prayer_track.xml`
> **Yapılan İyileştirme:** Alttaki 3 aksiyon butonu (`Kılındı`, `Cemaatle`, `Kaza`) dar telefonlarda (`<360dp`) veya İngilizce/Almanca dillerde sığması için `autoSizeTextType="uniform"` (`9sp..12sp`) + `maxLines="1"` + `minHeight="@dimen/btn_height_sm"` aldı.

```xml
<?xml version="1.0" encoding="utf-8"?>
<com.google.android.material.card.MaterialCardView xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:app="http://schemas.android.com/apk/res-auto"
    xmlns:tools="http://schemas.android.com/tools"
    android:layout_width="match_parent"
    android:layout_height="wrap_content"
    android:layout_marginBottom="10dp"
    app:cardBackgroundColor="?attr/colorSurfaceContainer"
    app:cardCornerRadius="@dimen/card_radius_md"
    app:cardElevation="1dp"
    app:strokeColor="@color/card_stroke"
    app:strokeWidth="1dp">

    <LinearLayout
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:orientation="vertical"
        android:padding="@dimen/card_padding_compact">

        <!-- Header: Icon, Name and Status Badge -->
        <LinearLayout
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:gravity="center_vertical"
            android:orientation="horizontal">

            <ImageView
                android:id="@+id/img_prayer_icon"
                android:layout_width="@dimen/icon_box_md"
                android:layout_height="@dimen/icon_box_md"
                android:background="@drawable/bg_tool_icon"
                android:contentDescription="@null"
                android:padding="9dp"
                android:src="@drawable/ic_imsak"
                app:tint="?attr/colorSecondary" />

            <TextView
                android:id="@+id/txt_prayer_title"
                android:layout_width="0dp"
                android:layout_height="wrap_content"
                android:layout_marginStart="10dp"
                android:layout_weight="1"
                android:textColor="?attr/colorOnSurface"
                android:textSize="@dimen/text_title_md"
                android:textStyle="bold"
                tools:text="Sabah" />

            <TextView
                android:id="@+id/txt_status_badge"
                android:layout_width="wrap_content"
                android:layout_height="wrap_content"
                android:background="@drawable/bg_countdown_pill"
                android:paddingHorizontal="9dp"
                android:paddingVertical="4dp"
                android:text="@string/status_waiting"
                android:textColor="@color/white"
                android:textSize="@dimen/text_caption"
                android:textStyle="bold" />
        </LinearLayout>

        <!-- Status Action Buttons -->
        <LinearLayout
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:layout_marginTop="10dp"
            android:orientation="horizontal">

            <com.google.android.material.button.MaterialButton
                android:id="@+id/btn_action_prayed"
                style="@style/Widget.Material3.Button.OutlinedButton"
                android:layout_width="0dp"
                android:layout_height="wrap_content"
                android:layout_marginEnd="4dp"
                android:layout_weight="1"
                android:insetTop="0dp"
                android:insetBottom="0dp"
                android:maxLines="1"
                android:minWidth="0dp"
                android:minHeight="@dimen/btn_height_sm"
                android:paddingHorizontal="4dp"
                android:text="@string/status_prayed"
                android:textSize="@dimen/text_caption"
                android:textStyle="bold"
                app:autoSizeMaxTextSize="@dimen/text_caption"
                app:autoSizeMinTextSize="9sp"
                app:autoSizeTextType="uniform"
                app:cornerRadius="12dp"
                app:strokeColor="@color/card_stroke" />

            <com.google.android.material.button.MaterialButton
                android:id="@+id/btn_action_congregation"
                style="@style/Widget.Material3.Button.OutlinedButton"
                android:layout_width="0dp"
                android:layout_height="wrap_content"
                android:layout_marginHorizontal="4dp"
                android:layout_weight="1"
                android:insetTop="0dp"
                android:insetBottom="0dp"
                android:maxLines="1"
                android:minWidth="0dp"
                android:minHeight="@dimen/btn_height_sm"
                android:paddingHorizontal="4dp"
                android:text="@string/status_congregation"
                android:textSize="@dimen/text_caption"
                android:textStyle="bold"
                app:autoSizeMaxTextSize="@dimen/text_caption"
                app:autoSizeMinTextSize="9sp"
                app:autoSizeTextType="uniform"
                app:cornerRadius="12dp"
                app:strokeColor="@color/card_stroke" />

            <com.google.android.material.button.MaterialButton
                android:id="@+id/btn_action_kaza"
                style="@style/Widget.Material3.Button.OutlinedButton"
                android:layout_width="0dp"
                android:layout_height="wrap_content"
                android:layout_marginStart="4dp"
                android:layout_weight="1"
                android:insetTop="0dp"
                android:insetBottom="0dp"
                android:maxLines="1"
                android:minWidth="0dp"
                android:minHeight="@dimen/btn_height_sm"
                android:paddingHorizontal="4dp"
                android:text="@string/status_kaza"
                android:textSize="@dimen/text_caption"
                android:textStyle="bold"
                app:autoSizeMaxTextSize="@dimen/text_caption"
                app:autoSizeMinTextSize="9sp"
                app:autoSizeTextType="uniform"
                app:cornerRadius="12dp"
                app:strokeColor="@color/card_stroke" />
        </LinearLayout>

    </LinearLayout>

</com.google.android.material.card.MaterialCardView>
```

### 7.12 `app/src/main/res/layout/item_surah.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<com.google.android.material.card.MaterialCardView xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:app="http://schemas.android.com/apk/res-auto"
    android:layout_width="match_parent"
    android:layout_height="wrap_content"
    android:layout_marginHorizontal="@dimen/card_margin_h"
    android:layout_marginVertical="4dp"
    android:clickable="true"
    android:focusable="true"
    app:cardBackgroundColor="?attr/colorSurfaceContainer"
    app:cardCornerRadius="@dimen/card_radius_md"
    app:cardElevation="2dp"
    app:strokeColor="@color/card_stroke"
    app:strokeWidth="1dp">

    <LinearLayout
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:gravity="center_vertical"
        android:orientation="horizontal"
        android:paddingHorizontal="@dimen/card_padding_compact"
        android:paddingVertical="12dp">

        <FrameLayout
            android:layout_width="@dimen/surah_badge_size"
            android:layout_height="@dimen/surah_badge_size">

            <ImageView
                android:layout_width="match_parent"
                android:layout_height="match_parent"
                android:alpha="0.22"
                android:contentDescription="@null"
                android:src="@drawable/ic_diamond"
                app:tint="?attr/colorSecondary" />

            <TextView
                android:id="@+id/surah_id"
                android:layout_width="match_parent"
                android:layout_height="match_parent"
                android:gravity="center"
                android:text="1"
                android:textColor="?attr/colorPrimary"
                android:textSize="@dimen/text_body_sm"
                android:textStyle="bold" />
        </FrameLayout>

        <LinearLayout
            android:layout_width="0dp"
            android:layout_height="wrap_content"
            android:layout_marginHorizontal="12dp"
            android:layout_weight="1"
            android:orientation="vertical">

            <TextView
                android:id="@+id/surah_name_tr"
                android:layout_width="wrap_content"
                android:layout_height="wrap_content"
                android:ellipsize="end"
                android:maxLines="1"
                android:text="Fatiha"
                android:textColor="?attr/colorPrimary"
                android:textSize="@dimen/text_title_md"
                android:textStyle="bold" />

            <TextView
                android:id="@+id/surah_desc"
                android:layout_width="wrap_content"
                android:layout_height="wrap_content"
                android:layout_marginTop="2dp"
                android:ellipsize="end"
                android:maxLines="1"
                android:text="Mekke - 7 Ayet"
                android:textColor="?attr/colorOnSurfaceVariant"
                android:textSize="@dimen/text_caption" />
        </LinearLayout>

        <TextView
            android:id="@+id/surah_name_ar"
            android:layout_width="wrap_content"
            android:layout_height="wrap_content"
            android:text="الفاتحة"
            android:textColor="?attr/colorSecondary"
            android:textSize="@dimen/text_arabic_lg"
            android:textStyle="bold" />
    </LinearLayout>
</com.google.android.material.card.MaterialCardView>
```

### 7.13 `app/src/main/res/layout/item_verse.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<com.google.android.material.card.MaterialCardView xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:app="http://schemas.android.com/apk/res-auto"
    android:id="@+id/card_verse"
    android:layout_width="match_parent"
    android:layout_height="wrap_content"
    android:layout_marginHorizontal="4dp"
    android:layout_marginVertical="5dp"
    app:cardBackgroundColor="?attr/colorSurfaceContainer"
    app:cardCornerRadius="@dimen/card_radius_md"
    app:cardElevation="2dp"
    app:strokeColor="@color/card_stroke"
    app:strokeWidth="1dp">

    <LinearLayout
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:orientation="vertical"
        android:padding="@dimen/card_padding">

        <LinearLayout
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:gravity="center_vertical"
            android:orientation="horizontal">

            <FrameLayout
                android:layout_width="@dimen/icon_box_sm"
                android:layout_height="@dimen/icon_box_sm">

                <ImageView
                    android:layout_width="match_parent"
                    android:layout_height="match_parent"
                    android:alpha="0.24"
                    android:contentDescription="@null"
                    android:src="@drawable/ic_diamond"
                    app:tint="?attr/colorSecondary" />

                <TextView
                    android:id="@+id/txt_verse_id"
                    android:layout_width="match_parent"
                    android:layout_height="match_parent"
                    android:gravity="center"
                    android:text="1"
                    android:textColor="?attr/colorPrimary"
                    android:textSize="@dimen/text_caption"
                    android:textStyle="bold" />
            </FrameLayout>

            <View
                android:layout_width="0dp"
                android:layout_height="0dp"
                android:layout_weight="1" />

            <ImageView
                android:id="@+id/btn_play_verse"
                android:layout_width="@dimen/action_btn_size"
                android:layout_height="@dimen/action_btn_size"
                android:layout_marginEnd="2dp"
                android:background="?attr/selectableItemBackgroundBorderless"
                android:clickable="true"
                android:contentDescription="@string/quran_play_verse_desc"
                android:focusable="true"
                android:padding="@dimen/action_btn_pad"
                android:src="@drawable/ic_play_arrow"
                app:tint="?attr/colorSecondary" />

            <ImageView
                android:id="@+id/btn_bookmark_verse"
                android:layout_width="@dimen/action_btn_size"
                android:layout_height="@dimen/action_btn_size"
                android:layout_marginEnd="2dp"
                android:background="?attr/selectableItemBackgroundBorderless"
                android:clickable="true"
                android:contentDescription="@string/quran_bookmark_toggle"
                android:focusable="true"
                android:padding="@dimen/action_btn_pad"
                android:src="@drawable/ic_heart"
                app:tint="?attr/colorOnSurfaceVariant" />

            <ImageView
                android:id="@+id/btn_share_verse"
                android:layout_width="@dimen/action_btn_size"
                android:layout_height="@dimen/action_btn_size"
                android:layout_marginEnd="2dp"
                android:background="?attr/selectableItemBackgroundBorderless"
                android:clickable="true"
                android:contentDescription="@string/share_title"
                android:focusable="true"
                android:padding="@dimen/action_btn_pad"
                android:src="@drawable/ic_share"
                app:tint="?attr/colorSecondary" />

            <ImageView
                android:id="@+id/btn_copy_verse"
                android:layout_width="@dimen/action_btn_size"
                android:layout_height="@dimen/action_btn_size"
                android:background="?attr/selectableItemBackgroundBorderless"
                android:clickable="true"
                android:contentDescription="@string/quran_verse_copied"
                android:focusable="true"
                android:padding="@dimen/action_btn_pad"
                android:src="@drawable/ic_copy"
                app:tint="?attr/colorSecondary" />
        </LinearLayout>

        <TextView
            android:id="@+id/txt_verse_ar"
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:layout_marginTop="10dp"
            android:gravity="end"
            android:lineSpacingExtra="8dp"
            android:text="بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ"
            android:textColor="?attr/colorPrimary"
            android:textSize="@dimen/text_arabic_lg"
            android:textStyle="bold" />

        <View
            android:id="@+id/divider_verse"
            android:layout_width="match_parent"
            android:layout_height="1dp"
            android:layout_marginVertical="10dp"
            android:background="@color/card_stroke" />

        <TextView
            android:id="@+id/txt_verse_tr"
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:lineSpacingExtra="4dp"
            android:text="Rahmân ve Rahîm olan Allah'ın adıyla."
            android:textColor="?attr/colorOnSurface"
            android:textSize="@dimen/text_title_md" />

    </LinearLayout>
</com.google.android.material.card.MaterialCardView>
```

### 7.14 `app/src/main/res/layout/widget_compact_prayer.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<LinearLayout xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:tools="http://schemas.android.com/tools"
    android:id="@+id/widget_compact_root"
    android:layout_width="match_parent"
    android:layout_height="match_parent"
    android:background="@drawable/widget_bg"
    android:gravity="center_vertical"
    android:orientation="horizontal"
    android:paddingHorizontal="@dimen/card_padding_compact"
    android:paddingVertical="6dp">

    <LinearLayout
        android:layout_width="0dp"
        android:layout_height="wrap_content"
        android:layout_weight="1.2"
        android:orientation="vertical">

        <TextView
            android:id="@+id/widget_compact_location"
            android:layout_width="wrap_content"
            android:layout_height="wrap_content"
            android:ellipsize="end"
            android:maxLines="1"
            android:textColor="@color/text_muted"
            android:textSize="@dimen/text_micro"
            tools:text="İstanbul, Fatih" />

        <LinearLayout
            android:layout_width="wrap_content"
            android:layout_height="wrap_content"
            android:layout_marginTop="2dp"
            android:gravity="center_vertical"
            android:orientation="horizontal">

            <TextView
                android:id="@+id/widget_compact_next_name"
                android:layout_width="wrap_content"
                android:layout_height="wrap_content"
                android:ellipsize="end"
                android:maxLines="1"
                android:textColor="@color/secondary"
                android:textSize="@dimen/text_body_md"
                android:textStyle="bold"
                tools:text="Öğle" />

            <TextView
                android:id="@+id/widget_compact_next_time"
                android:layout_width="wrap_content"
                android:layout_height="wrap_content"
                android:layout_marginStart="5dp"
                android:textColor="@color/text_primary"
                android:textSize="@dimen/text_body_sm"
                tools:text="13:05" />
        </LinearLayout>

        <Chronometer
            android:id="@+id/widget_compact_countdown"
            android:layout_width="wrap_content"
            android:layout_height="wrap_content"
            android:layout_marginTop="1dp"
            android:format="-%s"
            android:textColor="@color/text_muted"
            android:textSize="@dimen/text_micro" />
    </LinearLayout>

    <LinearLayout
        android:layout_width="0dp"
        android:layout_height="wrap_content"
        android:layout_weight="1.3"
        android:gravity="end|center_vertical"
        android:orientation="horizontal">

        <LinearLayout
            android:layout_width="0dp"
            android:layout_height="wrap_content"
            android:layout_weight="1"
            android:gravity="center"
            android:orientation="vertical"
            android:paddingHorizontal="2dp">

            <TextView
                android:layout_width="wrap_content"
                android:layout_height="wrap_content"
                android:maxLines="1"
                android:text="@string/imsak"
                android:textColor="@color/text_muted"
                android:textSize="@dimen/text_micro" />

            <TextView
                android:id="@+id/widget_compact_time_imsak"
                android:layout_width="wrap_content"
                android:layout_height="wrap_content"
                android:layout_marginTop="1dp"
                android:textColor="@color/text_primary"
                android:textSize="@dimen/text_caption"
                android:textStyle="bold"
                tools:text="05:42" />
        </LinearLayout>

        <LinearLayout
            android:layout_width="0dp"
            android:layout_height="wrap_content"
            android:layout_weight="1"
            android:gravity="center"
            android:orientation="vertical"
            android:paddingHorizontal="2dp">

            <TextView
                android:layout_width="wrap_content"
                android:layout_height="wrap_content"
                android:maxLines="1"
                android:text="@string/ogle"
                android:textColor="@color/text_muted"
                android:textSize="@dimen/text_micro" />

            <TextView
                android:id="@+id/widget_compact_time_dhuhr"
                android:layout_width="wrap_content"
                android:layout_height="wrap_content"
                android:layout_marginTop="1dp"
                android:textColor="@color/text_primary"
                android:textSize="@dimen/text_caption"
                android:textStyle="bold"
                tools:text="13:05" />
        </LinearLayout>

        <LinearLayout
            android:layout_width="0dp"
            android:layout_height="wrap_content"
            android:layout_weight="1"
            android:gravity="center"
            android:orientation="vertical"
            android:paddingHorizontal="2dp">

            <TextView
                android:layout_width="wrap_content"
                android:layout_height="wrap_content"
                android:maxLines="1"
                android:text="@string/aksam"
                android:textColor="@color/text_muted"
                android:textSize="@dimen/text_micro" />

            <TextView
                android:id="@+id/widget_compact_time_maghrib"
                android:layout_width="wrap_content"
                android:layout_height="wrap_content"
                android:layout_marginTop="1dp"
                android:textColor="@color/text_primary"
                android:textSize="@dimen/text_caption"
                android:textStyle="bold"
                tools:text="18:15" />
        </LinearLayout>
    </LinearLayout>

</LinearLayout>
```

### 7.15 `app/src/main/res/layout/widget_countdown_square.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<LinearLayout xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:tools="http://schemas.android.com/tools"
    android:id="@+id/widget_square_root"
    android:layout_width="match_parent"
    android:layout_height="match_parent"
    android:background="@drawable/bg_dark_gradient_card"
    android:gravity="center"
    android:orientation="vertical"
    android:padding="@dimen/card_padding_compact">

    <TextView
        android:id="@+id/widget_square_location"
        android:layout_width="wrap_content"
        android:layout_height="wrap_content"
        android:ellipsize="end"
        android:maxLines="1"
        android:textColor="#B0BEC5"
        android:textSize="@dimen/text_micro"
        tools:text="İstanbul, Fatih" />

    <TextView
        android:id="@+id/widget_square_hijri"
        android:layout_width="wrap_content"
        android:layout_height="wrap_content"
        android:layout_marginTop="1dp"
        android:ellipsize="end"
        android:maxLines="1"
        android:textColor="#90A4AE"
        android:textSize="@dimen/text_micro"
        tools:text="16 Cemaziyelevvel 1448" />

    <TextView
        android:id="@+id/widget_square_prayer_name"
        android:layout_width="wrap_content"
        android:layout_height="wrap_content"
        android:layout_marginTop="6dp"
        android:ellipsize="end"
        android:maxLines="1"
        android:textColor="@color/gold"
        android:textSize="@dimen/text_title_lg"
        android:textStyle="bold"
        tools:text="İkindi" />

    <Chronometer
        android:id="@+id/widget_square_countdown"
        android:layout_width="wrap_content"
        android:layout_height="wrap_content"
        android:layout_marginTop="2dp"
        android:format="%s"
        android:textColor="@color/white"
        android:textSize="@dimen/text_prayer_hero"
        android:textStyle="bold" />

    <TextView
        android:id="@+id/widget_square_target_time"
        android:layout_width="wrap_content"
        android:layout_height="wrap_content"
        android:layout_marginTop="4dp"
        android:background="@drawable/bg_countdown_pill"
        android:paddingHorizontal="10dp"
        android:paddingVertical="3dp"
        android:textColor="@color/gold"
        android:textSize="@dimen/text_caption"
        android:textStyle="bold"
        tools:text="15:42" />

</LinearLayout>
```

### 7.16 `app/src/main/res/layout/widget_prayer_times.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<LinearLayout xmlns:android="http://schemas.android.com/apk/res/android"
    android:id="@+id/widget_root"
    android:layout_width="match_parent"
    android:layout_height="match_parent"
    android:background="@drawable/widget_bg"
    android:orientation="vertical"
    android:padding="@dimen/card_padding_compact">

    <!-- Top Row: Location + Next Prayer + Live Countdown -->
    <LinearLayout
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:gravity="center_vertical"
        android:orientation="horizontal">

        <ImageView
            android:layout_width="20dp"
            android:layout_height="20dp"
            android:contentDescription="@string/logo_desc"
            android:src="@drawable/ic_mosque_gold" />

        <LinearLayout
            android:layout_width="0dp"
            android:layout_height="wrap_content"
            android:layout_marginStart="8dp"
            android:layout_weight="1"
            android:orientation="vertical">

            <TextView
                android:id="@+id/widget_location"
                android:layout_width="wrap_content"
                android:layout_height="wrap_content"
                android:ellipsize="end"
                android:maxLines="1"
                android:text="@string/app_name"
                android:textColor="@color/text_muted"
                android:textSize="@dimen/text_micro" />

            <TextView
                android:id="@+id/widget_next_prayer"
                android:layout_width="wrap_content"
                android:layout_height="wrap_content"
                android:ellipsize="end"
                android:maxLines="1"
                android:text="@string/imsak"
                android:textColor="@color/primary"
                android:textSize="@dimen/text_title_md"
                android:textStyle="bold" />
        </LinearLayout>

        <Chronometer
            android:id="@+id/widget_countdown"
            android:layout_width="wrap_content"
            android:layout_height="wrap_content"
            android:countDown="true"
            android:textColor="@color/secondary"
            android:textSize="@dimen/text_countdown"
            android:textStyle="bold" />
    </LinearLayout>

    <FrameLayout
        android:layout_width="match_parent"
        android:layout_height="1dp"
        android:layout_marginVertical="8dp"
        android:background="@color/card_stroke" />

    <!-- Bottom Row: 6 Prayer Times -->
    <LinearLayout
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:orientation="horizontal">

        <LinearLayout
            android:layout_width="0dp"
            android:layout_height="wrap_content"
            android:layout_weight="1"
            android:gravity="center"
            android:orientation="vertical">
            <TextView
                android:id="@+id/widget_lbl_fajr"
                android:layout_width="wrap_content"
                android:layout_height="wrap_content"
                android:maxLines="1"
                android:text="@string/imsak"
                android:textColor="@color/text_muted"
                android:textSize="@dimen/text_micro" />
            <TextView
                android:id="@+id/widget_time_fajr"
                android:layout_width="wrap_content"
                android:layout_height="wrap_content"
                android:layout_marginTop="2dp"
                android:text="--:--"
                android:textColor="@color/text_primary"
                android:textSize="@dimen/text_caption"
                android:textStyle="bold" />
        </LinearLayout>

        <LinearLayout
            android:layout_width="0dp"
            android:layout_height="wrap_content"
            android:layout_weight="1"
            android:gravity="center"
            android:orientation="vertical">
            <TextView
                android:id="@+id/widget_lbl_sunrise"
                android:layout_width="wrap_content"
                android:layout_height="wrap_content"
                android:maxLines="1"
                android:text="@string/gunes"
                android:textColor="@color/text_muted"
                android:textSize="@dimen/text_micro" />
            <TextView
                android:id="@+id/widget_time_sunrise"
                android:layout_width="wrap_content"
                android:layout_height="wrap_content"
                android:layout_marginTop="2dp"
                android:text="--:--"
                android:textColor="@color/text_primary"
                android:textSize="@dimen/text_caption"
                android:textStyle="bold" />
        </LinearLayout>

        <LinearLayout
            android:layout_width="0dp"
            android:layout_height="wrap_content"
            android:layout_weight="1"
            android:gravity="center"
            android:orientation="vertical">
            <TextView
                android:id="@+id/widget_lbl_dhuhr"
                android:layout_width="wrap_content"
                android:layout_height="wrap_content"
                android:maxLines="1"
                android:text="@string/ogle"
                android:textColor="@color/text_muted"
                android:textSize="@dimen/text_micro" />
            <TextView
                android:id="@+id/widget_time_dhuhr"
                android:layout_width="wrap_content"
                android:layout_height="wrap_content"
                android:layout_marginTop="2dp"
                android:text="--:--"
                android:textColor="@color/text_primary"
                android:textSize="@dimen/text_caption"
                android:textStyle="bold" />
        </LinearLayout>

        <LinearLayout
            android:layout_width="0dp"
            android:layout_height="wrap_content"
            android:layout_weight="1"
            android:gravity="center"
            android:orientation="vertical">
            <TextView
                android:id="@+id/widget_lbl_asr"
                android:layout_width="wrap_content"
                android:layout_height="wrap_content"
                android:maxLines="1"
                android:text="@string/ikindi"
                android:textColor="@color/text_muted"
                android:textSize="@dimen/text_micro" />
            <TextView
                android:id="@+id/widget_time_asr"
                android:layout_width="wrap_content"
                android:layout_height="wrap_content"
                android:layout_marginTop="2dp"
                android:text="--:--"
                android:textColor="@color/text_primary"
                android:textSize="@dimen/text_caption"
                android:textStyle="bold" />
        </LinearLayout>

        <LinearLayout
            android:layout_width="0dp"
            android:layout_height="wrap_content"
            android:layout_weight="1"
            android:gravity="center"
            android:orientation="vertical">
            <TextView
                android:id="@+id/widget_lbl_maghrib"
                android:layout_width="wrap_content"
                android:layout_height="wrap_content"
                android:maxLines="1"
                android:text="@string/aksam"
                android:textColor="@color/text_muted"
                android:textSize="@dimen/text_micro" />
            <TextView
                android:id="@+id/widget_time_maghrib"
                android:layout_width="wrap_content"
                android:layout_height="wrap_content"
                android:layout_marginTop="2dp"
                android:text="--:--"
                android:textColor="@color/text_primary"
                android:textSize="@dimen/text_caption"
                android:textStyle="bold" />
        </LinearLayout>

        <LinearLayout
            android:layout_width="0dp"
            android:layout_height="wrap_content"
            android:layout_weight="1"
            android:gravity="center"
            android:orientation="vertical">
            <TextView
                android:id="@+id/widget_lbl_isha"
                android:layout_width="wrap_content"
                android:layout_height="wrap_content"
                android:maxLines="1"
                android:text="@string/yatsi"
                android:textColor="@color/text_muted"
                android:textSize="@dimen/text_micro" />
            <TextView
                android:id="@+id/widget_time_isha"
                android:layout_width="wrap_content"
                android:layout_height="wrap_content"
                android:layout_marginTop="2dp"
                android:text="--:--"
                android:textColor="@color/text_primary"
                android:textSize="@dimen/text_caption"
                android:textStyle="bold" />
        </LinearLayout>
    </LinearLayout>
</LinearLayout>
```

---

## 8. Adım 7: Java Güncellemeleri, Test Matrisi & Git Push

### 8.1 Java Dosyalarındaki Küçük Responsive Düzenlemeler
XML dışında Java içinde sabit `dp` veya `sp` yazan 4 yeri de `@dimen` ile bağla:

1. **`WelcomeActivity.java` (126-131. satırlar):**
```java
            View logoCard = findViewById(R.id.logo_card);
            if (logoCard != null) {
                ConstraintLayout.LayoutParams lp = (ConstraintLayout.LayoutParams) logoCard.getLayoutParams();
                lp.topMargin = systemBars.top + getResources().getDimensionPixelSize(R.dimen.welcome_logo_margin_top);
                logoCard.setLayoutParams(lp);
            }
```
2. **`NamazTakipActivity.java` (289-306. satırlar — haftalık mini nokta çubuğu):**
```java
            txtDay.setTextSize(TypedValue.COMPLEX_UNIT_PX, getResources().getDimension(R.dimen.text_micro));
            ...
            txtDot.setTextSize(TypedValue.COMPLEX_UNIT_PX, getResources().getDimension(R.dimen.text_title_lg));
```
*(Üste `import android.util.TypedValue;` eklemeyi unutma.)*
3. **`KazaTakipActivity.java` (240. satır) & `ZikirmatikActivity.java` (279. satır) & `NamazRehberiActivity.java` (123. satır):**
Dialog padding'lerini `getResources().getDimensionPixelSize(R.dimen.card_padding)` olarak güncelleyebilirsin.

---

### 8.2 Beyza İçin Zorunlu Emülatör Test Matrisi
Değişiklikleri `main` dalına pushlamadan önce Android Studio **Device Manager** veya **Layout Validation** sekmesinde aşağıdaki 4 profilde tüm sayfaları kontrol et:

| Test Profili | Ekran Genişliği | Kontrol Edilecek Kritik Noktalar |
| :--- | :--- | :--- |
| **1. Küçük Telefon** (örn. *Small Phone* / 320×533dp veya *Nexus 4*) | `< 360dp` | `activity_welcome.xml` (buton altta kesilmiyor mu?), `fragment_kible.xml` (pusula dairesi tam sığıyor mu?), `activity_zikirmatik.xml` (4 hedef butonu taşmıyor mu?), `activity_surah_detail.xml` (başlık okunuyor mu?), `activity_dashboard.xml` (alt bar & çekmece genişliği) |
| **2. Standart Telefon** (örn. *Pixel 4 / Pixel 6a*) | `360dp – 410dp` | Ana sayfa vakit kartları, Kur'an listesi, Namaz & Kaza takip ekranları |
| **3. Büyük Telefon** (örn. *Pixel 7 Pro / Pixel 9 Pro XL*) | `411dp+` | Yazıların ve ikonların orantılı büyümesi, alt bar boşlukları |
| **4. Tablet / Katlanır Açık** (örn. *Medium Tablet* / *Pixel Fold*) | `600dp+` | Kartların ekranın ortasında `@dimen/content_max_width` (`640dp`) ile dengeli hizalanması |
| **5. Erişilebilirlik (Font Scale = 1.3x)** | Ayarlar → Yazı Boyutu En Büyük | `fragment_home.xml` ve `fragment_araclar.xml` kartlarında hiçbir yazının alttan kesilmediği |

---

### 8.3 Derleme & Git Push Komutları
Tüm dosyalar tamamlandıktan sonra PowerShell / Android Studio Terminal üzerinden sırayla çalıştır:

```powershell
git checkout main
git pull --rebase origin main
./gradlew.bat testDebugUnitTest assembleDebug
```

Derleme ve test hatasız geçerse pushla:
```powershell
git add .
git commit -m "feat(ui): make all screens, bars, items and widgets responsive across all phone sizes"
git push origin main
```
