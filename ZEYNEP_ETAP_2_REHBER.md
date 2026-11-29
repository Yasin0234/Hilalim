# Zeynep — Etap 2 (v1.2.0) Eksiksiz Kodlu Geliştirme Rehberi

> **Geliştirici:** Zeynep  
> **Çalışma Dalı:** Her zaman doğrudan `main` (`git pull --rebase origin main` → geliştir → test → `git push origin main`)  
> **Mevcut Proje Teknolojisi:** Java 11, XML + Material 3, Edge-to-Edge (`BaseActivity`), Retrofit 2 + Gson, `hilalim_prefs` (`SharedPreferences`)

---

## İçindekiler
1. [Başlangıç & Git Çalışma Akışı (`main`)](#1-başlangıç--git-çalışma-akışı-main)
2. [Ortak Altyapı Güncellemeleri (`AppCalculators`, `AndroidManifest`, Gradle)](#2-ortak-altyapı-güncellemeleri)
3. [Görev 1: Haritada Kıble (`KibleFragment` — Pusula | Harita)](#3-görev-1-haritada-kıble)
4. [Görev 2: Uygulama İçi Yakın Camiler (`YakinCamilerActivity` + Overpass API)](#4-görev-2-uygulama-içi-yakın-camiler)
5. [Görev 3: Abdest, Gusül, Teyemmüm & Özel Namazlar Rehberi](#5-görev-3-abdest-gusül-teyemmüm--özel-namazlar)
6. [Görev 4: Gelişmiş Zekat, Fitre & Fidye Hesaplayıcı](#6-görev-4-gelişmiş-zekat-fitre--fidye-hesaplayıcı)
7. [Çoklu Dil Metinleri (`strings.xml` — 4 Dil)](#7-çoklu-dil-metinleri-4-dil)
8. [Birim Testleri (`AppCalculatorsTest.java`) & Teslim Kontrol Listesi](#8-birim-testleri--teslim-kontrol-listesi)

---

## 1. Başlangıç & Git Çalışma Akışı (`main`)

Ekip olarak **her zaman `main` ana dalında** çalışıyoruz. VS Code'da terminali açmak için **`Ctrl + ` `** (veya üst menüden `Terminal → New Terminal`) kullan.

### 1.1 Oturum Başlangıcı (Her Gün İlk İş)
```powershell
git checkout main
git pull --rebase origin main
git status
```

> **Not:** Her görev sonunda o etabın altındaki **"VS Code Terminal — Etap X Push"** komutlarını sırayla çalıştır. Böylece tüm işi tek dev commit'te biriktirmeden, etap etap güvenli şekilde `main` dalına göndermiş olursun.

### 1.2 Push Sırasında Çakışma (Conflict) Çıkarsa Ne Yapılır?
`git pull --rebase origin main` dediğinde başka bir arkadaşın aynı satıra dokunmuşsa VS Code dosyayı kırmızı gösterir:
1. VS Code'da çakışan dosyayı aç, üstteki **"Accept Both Changes"** (ikisini de koru) veya uygun seçeneğe tıkla ve kaydet (`Ctrl + S`).
2. Terminale sırayla yaz:
```powershell
git add .
git rebase --continue
git push origin main
```

### Zeynep'in Sorumlu Olduğu Dosyalar
- **Yeni Oluşturulacaklar:**
  - `app/src/main/java/com/korkutsoftware/hilalim/YakinCamilerActivity.java`
  - `app/src/main/java/com/korkutsoftware/hilalim/api/OverpassApiService.java`
  - `app/src/main/java/com/korkutsoftware/hilalim/api/OverpassResponse.java`
  - `app/src/main/res/layout/activity_yakin_camiler.xml`
  - `app/src/main/res/layout/item_mosque.xml`
  - `app/src/main/assets/abdest_rehberi.json`
- **Güncellenecekler:**
  - `gradle/libs.versions.toml` & `app/build.gradle` *(Yasin ortak hazırlıkta eklemediyse ilk sen ekle)*
  - `app/src/main/AndroidManifest.xml` (`ACCESS_NETWORK_STATE` + `YakinCamilerActivity`)
  - `app/src/main/java/com/korkutsoftware/hilalim/util/AppCalculators.java`
  - `app/src/main/java/com/korkutsoftware/hilalim/KibleFragment.java` & `fragment_kible.xml`
  - `app/src/main/java/com/korkutsoftware/hilalim/HomeFragment.java` & `AraclarFragment.java` *(En Yakın Cami yönlendirmesi)*
  - `app/src/main/java/com/korkutsoftware/hilalim/NamazRehberiActivity.java`, `NamazDetailActivity.java`, `activity_namaz_rehberi.xml`, `assets/namaz_rehberi.json`
  - `app/src/main/java/com/korkutsoftware/hilalim/ZekatCalculatorActivity.java` & `activity_zekat_calculator.xml`
  - `app/src/main/res/values*/strings.xml` (`tr`, `en`, `de`, `ar`) & `AppCalculatorsTest.java`

---

## 2. Ortak Altyapı Güncellemeleri

### 2.1 `gradle/libs.versions.toml`
`[versions]` ve `[libraries]` bölümlerine `osmdroid` ekle (ücretsiz OpenStreetMap harita kütüphanesi, API key gerektirmez):

```toml
[versions]
# mevcut sürümlerin altına ekle:
osmdroid = "6.1.20"

[libraries]
# mevcut kütüphanelerin altına ekle:
osmdroid = { group = "org.osmdroid", name = "osmdroid-android", version.ref = "osmdroid" }
```

### 2.2 `app/build.gradle`
`dependencies { ... }` bloğuna ekle:

```gradle
    implementation libs.osmdroid
```

### 2.3 `app/src/main/AndroidManifest.xml`
1) İzinler bölümüne (`INTERNET` yanına) `osmdroid` harita karo yükleme kontrolü için ekle:
```xml
    <uses-permission android:name="android.permission.ACCESS_NETWORK_STATE" />
```
2) `<application>` içine `YakinCamilerActivity` tanımını ekle:
```xml
        <activity
            android:name=".YakinCamilerActivity"
            android:exported="false"
            android:theme="@style/Theme.Hilalim" />
```

### 2.4 `AppCalculators.java` (Yeni Saf Hesaplama Metotları)
[AppCalculators.java](file:///d:/Hilalim/app/src/main/java/com/korkutsoftware/hilalim/util/AppCalculators.java) içine aşağıdaki sabitleri ve metotları ekle:

```java
    public static final double NISAP_SILVER_GRAMS = 595.0;
    public static final double EARTH_RADIUS_METERS = 6_371_000.0;

    public static class DetailedZekatResult {
        public final double grossWealth;
        public final double debts;
        public final double netWealth;
        public final double nisapThreshold;
        public final double zekatAmount;
        public final boolean isEligible;

        public DetailedZekatResult(double grossWealth, double debts, double netWealth,
                                   double nisapThreshold, double zekatAmount, boolean isEligible) {
            this.grossWealth = grossWealth;
            this.debts = debts;
            this.netWealth = netWealth;
            this.nisapThreshold = nisapThreshold;
            this.zekatAmount = zekatAmount;
            this.isEligible = isEligible;
        }
    }

    /**
     * Nakit, döviz, altın, gümüş ve ticari mallardan borçları düşerek zekat hesaplar.
     * Diyanet standardı: 80.18 gr altın nisabı (veya altın fiyatı yoksa gümüş nisabı).
     */
    public static DetailedZekatResult calculateDetailedZekat(
            double cash,
            double forexTl,
            double goldGrams,
            double goldPricePerGram,
            double silverGrams,
            double silverPricePerGram,
            double tradeGoods,
            double debts) {

        double gross = Math.max(0.0, cash)
                + Math.max(0.0, forexTl)
                + (Math.max(0.0, goldGrams) * Math.max(0.0, goldPricePerGram))
                + (Math.max(0.0, silverGrams) * Math.max(0.0, silverPricePerGram))
                + Math.max(0.0, tradeGoods);
        double cleanDebts = Math.max(0.0, debts);
        double net = Math.max(0.0, gross - cleanDebts);

        double nisapThreshold = goldPricePerGram > 0
                ? NISAP_GOLD_GRAMS * goldPricePerGram
                : NISAP_SILVER_GRAMS * Math.max(0.0, silverPricePerGram);

        boolean eligible = nisapThreshold > 0 && net >= nisapThreshold;
        double zekat = eligible ? net * ZEKAT_RATE : 0.0;
        return new DetailedZekatResult(gross, cleanDebts, net, nisapThreshold, zekat, eligible);
    }

    /**
     * Fitre veya Fidye tutarını (kişi x gün x birim tutar) hesaplar.
     */
    public static double calculateFitreFidye(int personCount, int days, double amountPerPerson) {
        if (personCount <= 0 || days <= 0 || amountPerPerson <= 0) return 0.0;
        return personCount * days * amountPerPerson;
    }

    /**
     * İki koordinat arasındaki kuş uçuşu mesafeyi metre cinsinden hesaplar (Haversine).
     */
    public static double calculateDistanceMeters(double lat1, double lng1, double lat2, double lng2) {
        double dLat = Math.toRadians(lat2 - lat1);
        double dLng = Math.toRadians(lng2 - lng1);
        double a = Math.sin(dLat / 2.0) * Math.sin(dLat / 2.0)
                + Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2))
                * Math.sin(dLng / 2.0) * Math.sin(dLng / 2.0);
        double c = 2.0 * Math.atan2(Math.sqrt(a), Math.sqrt(1.0 - a));
        return EARTH_RADIUS_METERS * c;
    }

    /**
     * Ortalama 80 m/dk yürüme hızına göre tahmini dakika döner (en az 1 dk).
     */
    public static int estimateWalkingMinutes(double distanceMeters) {
        if (distanceMeters <= 0) return 1;
        return Math.max(1, (int) Math.round(distanceMeters / 80.0));
    }
```

### 2.5 VS Code Terminal — Etap 0 Push (Ortak Altyapı & Hesaplayıcılar)
Altyapı ve `AppCalculators.java` düzenlemeleri bittikten sonra VS Code terminaline sırayla yapıştır:

```powershell
./gradlew.bat testDebugUnitTest assembleDebug --no-daemon
git pull --rebase origin main
git add gradle/libs.versions.toml app/build.gradle app/src/main/AndroidManifest.xml app/src/main/java/com/korkutsoftware/hilalim/util/AppCalculators.java
git commit -m "Etap 2 (Zeynep - Adım 0): osmdroid, izinler ve AppCalculators altyapısı eklendi"
git push origin main
```

---

## 3. Görev 1: Haritada Kıble

### 3.1 UI Yapısı (`app/src/main/res/layout/fragment_kible.xml`)
Üst konum kartının hemen altına **`Pusula | Harita`** geçişi (`MaterialButtonToggleGroup`) eklenir. Pusula seçiliyken mevcut `compass_card` ve `calibration_card` görünür; Harita seçiliyken `map_card` görünür ve harita üzerinde kullanıcının konumundan Mekke'ye altın çizgi (`#D4AF37`) çizilir.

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
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:layout_marginHorizontal="20dp"
        android:layout_marginTop="12dp"
        app:cardBackgroundColor="?attr/colorSurfaceContainer"
        app:cardCornerRadius="20dp"
        app:cardElevation="2dp"
        app:layout_constraintTop_toTopOf="parent"
        app:strokeColor="@color/card_stroke"
        app:strokeWidth="1dp">

        <LinearLayout
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:gravity="center_vertical"
            android:orientation="horizontal"
            android:paddingHorizontal="16dp"
            android:paddingVertical="14dp">

            <ImageView
                android:layout_width="36dp"
                android:layout_height="36dp"
                android:background="@drawable/bg_tool_icon"
                android:contentDescription="@null"
                android:padding="8dp"
                android:src="@drawable/ic_location_rounded"
                app:tint="?attr/colorSecondary" />

            <LinearLayout
                android:layout_width="0dp"
                android:layout_height="wrap_content"
                android:layout_marginHorizontal="12dp"
                android:layout_weight="1"
                android:orientation="vertical">

                <TextView
                    android:id="@+id/qibla_main_title"
                    android:layout_width="wrap_content"
                    android:layout_height="wrap_content"
                    android:text="@string/qibla_title"
                    android:textColor="?attr/colorPrimary"
                    android:textSize="17sp"
                    android:textStyle="bold" />

                <TextView
                    android:id="@+id/qibla_subtitle"
                    android:layout_width="wrap_content"
                    android:layout_height="wrap_content"
                    android:layout_marginTop="2dp"
                    android:text="@string/qibla_location_mock"
                    android:textColor="?attr/colorOnSurfaceVariant"
                    android:textSize="13sp" />
            </LinearLayout>

            <com.google.android.material.button.MaterialButton
                android:id="@+id/btn_location"
                style="@style/Widget.Material3.Button.TonalButton"
                android:layout_width="wrap_content"
                android:layout_height="40dp"
                android:minWidth="0dp"
                android:paddingHorizontal="12dp"
                android:text="@string/btn_set_location"
                android:textAllCaps="false"
                android:textSize="12sp"
                app:cornerRadius="12dp" />
        </LinearLayout>
    </com.google.android.material.card.MaterialCardView>

    <!-- Mode Switcher: Pusula | Harita -->
    <com.google.android.material.button.MaterialButtonToggleGroup
        android:id="@+id/toggle_qibla_mode"
        android:layout_width="wrap_content"
        android:layout_height="wrap_content"
        android:layout_marginTop="10dp"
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
            android:layout_height="40dp"
            android:text="@string/qibla_mode_compass"
            android:textAllCaps="false"
            app:icon="@drawable/ic_explore_24" />

        <com.google.android.material.button.MaterialButton
            android:id="@+id/btn_mode_map"
            style="@style/Widget.Material3.Button.OutlinedButton"
            android:layout_width="wrap_content"
            android:layout_height="40dp"
            android:text="@string/qibla_mode_map"
            android:textAllCaps="false"
            app:icon="@drawable/ic_location_rounded" />
    </com.google.android.material.button.MaterialButtonToggleGroup>

    <!-- Compass Visualization Card -->
    <com.google.android.material.card.MaterialCardView
        android:id="@+id/compass_card"
        android:layout_width="match_parent"
        android:layout_height="0dp"
        android:layout_marginHorizontal="20dp"
        android:layout_marginVertical="10dp"
        app:cardBackgroundColor="?attr/colorSurfaceContainer"
        app:cardCornerRadius="28dp"
        app:cardElevation="3dp"
        app:layout_constraintBottom_toTopOf="@id/calibration_card"
        app:layout_constraintTop_toBottomOf="@id/toggle_qibla_mode"
        app:strokeColor="@color/card_stroke"
        app:strokeWidth="1dp">

        <androidx.constraintlayout.widget.ConstraintLayout
            android:id="@+id/compass_container"
            android:layout_width="match_parent"
            android:layout_height="match_parent"
            android:padding="12dp">

            <View
                android:id="@+id/view_top_marker"
                android:layout_width="14dp"
                android:layout_height="14dp"
                android:layout_marginTop="6dp"
                android:background="@drawable/ic_compass_point"
                app:layout_constraintEnd_toEndOf="parent"
                app:layout_constraintStart_toStartOf="parent"
                app:layout_constraintTop_toTopOf="parent" />

            <androidx.constraintlayout.widget.ConstraintLayout
                android:id="@+id/compass_area"
                android:layout_width="260dp"
                android:layout_height="260dp"
                app:layout_constraintBottom_toTopOf="@id/status_container"
                app:layout_constraintEnd_toEndOf="parent"
                app:layout_constraintStart_toStartOf="parent"
                app:layout_constraintTop_toBottomOf="@id/view_top_marker">

                <View
                    android:id="@+id/outer_circle"
                    android:layout_width="240dp"
                    android:layout_height="240dp"
                    android:background="@drawable/bg_compass_circle"
                    app:layout_constraintBottom_toBottomOf="parent"
                    app:layout_constraintEnd_toEndOf="parent"
                    app:layout_constraintStart_toStartOf="parent"
                    app:layout_constraintTop_toTopOf="parent" />

                <View
                    android:id="@+id/inner_circle"
                    android:layout_width="168dp"
                    android:layout_height="168dp"
                    android:alpha="0.55"
                    android:background="@drawable/bg_compass_circle"
                    app:layout_constraintBottom_toBottomOf="parent"
                    app:layout_constraintEnd_toEndOf="parent"
                    app:layout_constraintStart_toStartOf="parent"
                    app:layout_constraintTop_toTopOf="parent" />

                <TextView
                    android:layout_width="wrap_content"
                    android:layout_height="wrap_content"
                    android:layout_marginTop="14dp"
                    android:text="N"
                    android:textColor="@color/secondary"
                    android:textSize="16sp"
                    android:textStyle="bold"
                    app:layout_constraintEnd_toEndOf="parent"
                    app:layout_constraintStart_toStartOf="parent"
                    app:layout_constraintTop_toTopOf="@id/outer_circle" />

                <TextView
                    android:layout_width="wrap_content"
                    android:layout_height="wrap_content"
                    android:layout_marginBottom="14dp"
                    android:text="S"
                    android:textColor="@color/text_muted"
                    android:textSize="13sp"
                    android:textStyle="bold"
                    app:layout_constraintBottom_toBottomOf="@id/outer_circle"
                    app:layout_constraintEnd_toEndOf="parent"
                    app:layout_constraintStart_toStartOf="parent" />

                <TextView
                    android:layout_width="wrap_content"
                    android:layout_height="wrap_content"
                    android:layout_marginEnd="16dp"
                    android:text="E"
                    android:textColor="@color/text_muted"
                    android:textSize="13sp"
                    android:textStyle="bold"
                    app:layout_constraintBottom_toBottomOf="parent"
                    app:layout_constraintEnd_toEndOf="@id/outer_circle"
                    app:layout_constraintTop_toTopOf="parent" />

                <TextView
                    android:layout_width="wrap_content"
                    android:layout_height="wrap_content"
                    android:layout_marginStart="16dp"
                    android:text="W"
                    android:textColor="@color/text_muted"
                    android:textSize="13sp"
                    android:textStyle="bold"
                    app:layout_constraintBottom_toBottomOf="parent"
                    app:layout_constraintStart_toStartOf="@id/outer_circle"
                    app:layout_constraintTop_toTopOf="parent" />

                <ImageView
                    android:id="@+id/qibla_indicator"
                    android:layout_width="112dp"
                    android:layout_height="112dp"
                    android:contentDescription="@string/qibla_title"
                    android:src="@drawable/ic_qibla_needle"
                    app:layout_constraintBottom_toBottomOf="parent"
                    app:layout_constraintEnd_toEndOf="parent"
                    app:layout_constraintStart_toStartOf="parent"
                    app:layout_constraintTop_toTopOf="parent" />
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
                    android:paddingHorizontal="20dp"
                    android:paddingVertical="6dp"
                    android:text="@string/qibla_degree_mock"
                    android:textColor="@color/white"
                    android:textSize="20sp"
                    android:textStyle="bold" />

                <TextView
                    android:id="@+id/txt_qibla_status"
                    android:layout_width="wrap_content"
                    android:layout_height="wrap_content"
                    android:layout_marginTop="6dp"
                    android:text="@string/qibla_turn_hint"
                    android:textColor="@color/text_muted"
                    android:textSize="12sp"
                    android:textStyle="bold" />
            </LinearLayout>
        </androidx.constraintlayout.widget.ConstraintLayout>
    </com.google.android.material.card.MaterialCardView>

    <!-- Map Qibla Card (Shown in Map Mode) -->
    <com.google.android.material.card.MaterialCardView
        android:id="@+id/map_card"
        android:layout_width="match_parent"
        android:layout_height="0dp"
        android:layout_marginHorizontal="20dp"
        android:layout_marginTop="10dp"
        android:layout_marginBottom="12dp"
        android:visibility="gone"
        app:cardBackgroundColor="?attr/colorSurfaceContainer"
        app:cardCornerRadius="28dp"
        app:cardElevation="3dp"
        app:layout_constraintBottom_toBottomOf="parent"
        app:layout_constraintTop_toBottomOf="@id/toggle_qibla_mode"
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
                android:layout_margin="14dp"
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
                android:padding="12dp"
                android:text="@string/qibla_map_hint"
                android:textColor="?attr/colorOnSurfaceVariant"
                android:textSize="12sp"
                app:layout_constraintBottom_toBottomOf="parent" />
        </androidx.constraintlayout.widget.ConstraintLayout>
    </com.google.android.material.card.MaterialCardView>

    <!-- Calibration Info Card -->
    <com.google.android.material.card.MaterialCardView
        android:id="@+id/calibration_card"
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:layout_marginHorizontal="20dp"
        android:layout_marginBottom="12dp"
        app:cardBackgroundColor="?attr/colorSurfaceContainer"
        app:cardCornerRadius="20dp"
        app:cardElevation="2dp"
        app:layout_constraintBottom_toBottomOf="parent"
        app:strokeColor="@color/card_stroke"
        app:strokeWidth="1dp">

        <LinearLayout
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:gravity="center_vertical"
            android:orientation="horizontal"
            android:padding="14dp">

            <ImageView
                android:layout_width="36dp"
                android:layout_height="36dp"
                android:background="@drawable/bg_calibration_icon"
                android:contentDescription="@null"
                android:padding="8dp"
                android:src="@drawable/ic_explore_24"
                app:tint="@color/secondary" />

            <LinearLayout
                android:layout_width="0dp"
                android:layout_height="wrap_content"
                android:layout_marginStart="12dp"
                android:layout_weight="1"
                android:orientation="vertical">

                <TextView
                    android:id="@+id/txt_calibration_title"
                    android:layout_width="wrap_content"
                    android:layout_height="wrap_content"
                    android:text="@string/calibration_title"
                    android:textColor="?attr/colorPrimary"
                    android:textSize="14sp"
                    android:textStyle="bold" />

                <TextView
                    android:id="@+id/txt_calibration_desc"
                    android:layout_width="wrap_content"
                    android:layout_height="wrap_content"
                    android:layout_marginTop="2dp"
                    android:text="@string/calibration_desc"
                    android:textColor="?attr/colorOnSurfaceVariant"
                    android:textSize="12sp" />
            </LinearLayout>
        </LinearLayout>
    </com.google.android.material.card.MaterialCardView>

</androidx.constraintlayout.widget.ConstraintLayout>
```

### 3.2 `KibleFragment.java` (Tam Kod)
Mevcut manyetik sapma (`GeomagneticField`), kalibrasyon uyarısı ve hizalama titreşimini koruyarak `Pusula | Harita` geçişini ekle:

```java
package com.korkutsoftware.hilalim;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.hardware.GeomagneticField;
import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import android.location.Address;
import android.location.Geocoder;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.VibrationEffect;
import android.os.Vibrator;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;

import com.google.android.material.button.MaterialButtonToggleGroup;
import com.google.android.material.card.MaterialCardView;
import com.korkutsoftware.hilalim.util.AppCalculators;

import org.osmdroid.config.Configuration;
import org.osmdroid.tileprovider.tilesource.TileSourceFactory;
import org.osmdroid.util.GeoPoint;
import org.osmdroid.views.MapView;
import org.osmdroid.views.overlay.Marker;
import org.osmdroid.views.overlay.Polyline;

import java.io.File;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.Executors;

public class KibleFragment extends Fragment implements SensorEventListener {

    private View compassView, qiblaIndicator, compassCard, mapCard;
    private TextView txtDegree, txtLocationInfo, txtQiblaStatus, txtCalibrationTitle, txtCalibrationDesc;
    private MaterialCardView calibrationCard;
    private MapView qiblaMap;

    private SensorManager sensorManager;
    private Sensor accelerometer, magnetometer;

    private float[] gravity = new float[3];
    private float[] geomagnetic = new float[3];
    private boolean hasGravity = false;
    private boolean hasGeomagnetic = false;

    private float qiblaDegree = 0f;
    private float magneticDeclination = 0f;
    private boolean wasAligned = false;
    private boolean mapMode = false;
    private double resolvedLat = 0.0;
    private double resolvedLng = 0.0;
    private static final float ALPHA = 0.15f;

    public KibleFragment() {
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        Context ctx = requireContext().getApplicationContext();
        File osmBase = new File(ctx.getCacheDir(), "osmdroid");
        Configuration.getInstance().setOsmdroidBasePath(osmBase);
        Configuration.getInstance().setOsmdroidTileCache(new File(osmBase, "tiles"));
        Configuration.getInstance().setUserAgentValue(ctx.getPackageName());
        return inflater.inflate(R.layout.fragment_kible, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        compassCard = view.findViewById(R.id.compass_card);
        mapCard = view.findViewById(R.id.map_card);
        compassView = view.findViewById(R.id.compass_area);
        qiblaIndicator = view.findViewById(R.id.qibla_indicator);
        txtDegree = view.findViewById(R.id.degree_label);
        txtLocationInfo = view.findViewById(R.id.qibla_subtitle);
        txtQiblaStatus = view.findViewById(R.id.txt_qibla_status);
        calibrationCard = view.findViewById(R.id.calibration_card);
        txtCalibrationTitle = view.findViewById(R.id.txt_calibration_title);
        txtCalibrationDesc = view.findViewById(R.id.txt_calibration_desc);
        qiblaMap = view.findViewById(R.id.qibla_map);

        setupMapView();

        MaterialButtonToggleGroup toggleGroup = view.findViewById(R.id.toggle_qibla_mode);
        if (toggleGroup != null) {
            toggleGroup.addOnButtonCheckedListener((group, checkedId, isChecked) -> {
                if (!isChecked) return;
                switchMode(checkedId == R.id.btn_mode_map);
            });
        }

        View fabRecenter = view.findViewById(R.id.fab_recenter_map);
        if (fabRecenter != null) {
            fabRecenter.setOnClickListener(v -> recenterMap());
        }

        view.findViewById(R.id.btn_location).setOnClickListener(v ->
                startActivity(new Intent(getActivity(), LocationActivity.class)));

        sensorManager = (SensorManager) requireActivity().getSystemService(Context.SENSOR_SERVICE);
        if (sensorManager != null) {
            accelerometer = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER);
            magnetometer = sensorManager.getDefaultSensor(Sensor.TYPE_MAGNETIC_FIELD);
        }

        if (accelerometer == null || magnetometer == null) {
            if (txtLocationInfo != null) {
                txtLocationInfo.setText(R.string.qibla_no_sensor);
            }
        }
    }

    private void setupMapView() {
        if (qiblaMap == null) return;
        qiblaMap.setTileSource(TileSourceFactory.MAPNIK);
        qiblaMap.setMultiTouchControls(true);
    }

    private void switchMode(boolean toMap) {
        mapMode = toMap;
        if (compassCard != null) compassCard.setVisibility(toMap ? View.GONE : View.VISIBLE);
        if (calibrationCard != null) calibrationCard.setVisibility(toMap ? View.GONE : View.VISIBLE);
        if (mapCard != null) mapCard.setVisibility(toMap ? View.VISIBLE : View.GONE);

        if (toMap) {
            unregisterCompassSensors();
            if (qiblaMap != null) {
                qiblaMap.onResume();
                drawQiblaOnMap();
            }
        } else {
            if (qiblaMap != null) qiblaMap.onPause();
            registerCompassSensors();
        }
    }

    private void drawQiblaOnMap() {
        if (qiblaMap == null || (resolvedLat == 0.0 && resolvedLng == 0.0)) return;
        qiblaMap.getOverlays().clear();

        GeoPoint userPoint = new GeoPoint(resolvedLat, resolvedLng);
        GeoPoint kaabaPoint = new GeoPoint(AppCalculators.MEKKA_LAT, AppCalculators.MEKKA_LNG);

        Polyline qiblaLine = new Polyline(qiblaMap);
        qiblaLine.setPoints(Arrays.asList(userPoint, kaabaPoint));
        qiblaLine.getOutlinePaint().setColor(Color.parseColor("#D4AF37"));
        qiblaLine.getOutlinePaint().setStrokeWidth(9f);
        qiblaLine.setGeodesic(true);
        qiblaMap.getOverlays().add(qiblaLine);

        Marker userMarker = new Marker(qiblaMap);
        userMarker.setPosition(userPoint);
        userMarker.setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM);
        userMarker.setTitle(getString(R.string.qibla_user_marker));
        qiblaMap.getOverlays().add(userMarker);

        Marker kaabaMarker = new Marker(qiblaMap);
        kaabaMarker.setPosition(kaabaPoint);
        kaabaMarker.setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM);
        kaabaMarker.setTitle(getString(R.string.qibla_kaaba_marker));
        qiblaMap.getOverlays().add(kaabaMarker);

        recenterMap();
        qiblaMap.invalidate();
    }

    private void recenterMap() {
        if (qiblaMap == null || (resolvedLat == 0.0 && resolvedLng == 0.0)) return;
        qiblaMap.getController().setZoom(18.0);
        qiblaMap.getController().animateTo(new GeoPoint(resolvedLat, resolvedLng));
    }

    private void calculateQibla() {
        if (getActivity() == null) return;
        SharedPreferences prefs = requireActivity().getSharedPreferences("hilalim_prefs", Context.MODE_PRIVATE);
        float userLat = prefs.getFloat("last_lat", 0);
        float userLng = prefs.getFloat("last_lng", 0);
        String manualCity = prefs.getString("last_city", null);
        String manualDistrict = prefs.getString("last_district", null);

        if (userLat != 0 && userLng != 0) {
            calculateQiblaForCoords(userLat, userLng);
        } else if (manualCity != null && manualDistrict != null) {
            resolveManualLocationForQibla(manualCity, manualDistrict);
        } else {
            showLocationRequired();
        }
    }

    private void calculateQiblaForCoords(double userLat, double userLng) {
        resolvedLat = userLat;
        resolvedLng = userLng;
        qiblaDegree = AppCalculators.calculateQiblaBearing(userLat, userLng);
        GeomagneticField geoField = new GeomagneticField(
                (float) userLat, (float) userLng, 0f, System.currentTimeMillis());
        magneticDeclination = geoField.getDeclination();

        if (txtLocationInfo != null) {
            txtLocationInfo.setOnClickListener(null);
            txtLocationInfo.setText(getString(R.string.qibla_direction_format, qiblaDegree));
        }

        if (qiblaIndicator != null) {
            qiblaIndicator.setRotation(qiblaDegree);
        }

        if (mapMode) {
            drawQiblaOnMap();
        }
    }

    private void resolveManualLocationForQibla(String city, String district) {
        Context appContext = requireContext().getApplicationContext();
        Executors.newSingleThreadExecutor().execute(() -> {
            try {
                Geocoder geocoder = new Geocoder(appContext, Locale.getDefault());
                List<Address> addresses = geocoder.getFromLocationName(district + ", " + city + ", Turkey", 1);
                if (addresses != null && !addresses.isEmpty()) {
                    double lat = addresses.get(0).getLatitude();
                    double lng = addresses.get(0).getLongitude();
                    appContext.getSharedPreferences("hilalim_prefs", Context.MODE_PRIVATE)
                            .edit()
                            .putFloat("last_lat", (float) lat)
                            .putFloat("last_lng", (float) lng)
                            .apply();
                    new Handler(Looper.getMainLooper()).post(() -> {
                        if (isAdded()) {
                            calculateQiblaForCoords(lat, lng);
                        }
                    });
                    return;
                }
            } catch (Exception ignored) {
            }
            new Handler(Looper.getMainLooper()).post(() -> {
                if (isAdded()) {
                    showLocationRequired();
                }
            });
        });
    }

    private void showLocationRequired() {
        if (txtLocationInfo != null) {
            txtLocationInfo.setText(R.string.qibla_location_required);
            txtLocationInfo.setOnClickListener(v ->
                    startActivity(new Intent(getActivity(), LocationActivity.class)));
        }
    }

    private void registerCompassSensors() {
        if (sensorManager != null) {
            if (accelerometer != null) sensorManager.registerListener(this, accelerometer, SensorManager.SENSOR_DELAY_GAME);
            if (magnetometer != null) sensorManager.registerListener(this, magnetometer, SensorManager.SENSOR_DELAY_GAME);
        }
    }

    private void unregisterCompassSensors() {
        if (sensorManager != null) {
            sensorManager.unregisterListener(this);
        }
    }

    @Override
    public void onResume() {
        super.onResume();
        calculateQibla();
        if (mapMode) {
            if (qiblaMap != null) qiblaMap.onResume();
        } else {
            registerCompassSensors();
        }
    }

    @Override
    public void onPause() {
        super.onPause();
        unregisterCompassSensors();
        if (qiblaMap != null) qiblaMap.onPause();
    }

    @Override
    public void onDestroyView() {
        if (qiblaMap != null) {
            qiblaMap.onDetach();
            qiblaMap = null;
        }
        super.onDestroyView();
    }

    @Override
    public void onSensorChanged(SensorEvent event) {
        if (event.sensor.getType() == Sensor.TYPE_ACCELEROMETER) {
            gravity = lowPass(event.values, gravity);
            hasGravity = true;
        }
        if (event.sensor.getType() == Sensor.TYPE_MAGNETIC_FIELD) {
            geomagnetic = lowPass(event.values, geomagnetic);
            hasGeomagnetic = true;
        }

        if (hasGravity && hasGeomagnetic) {
            float[] rotationMatrix = new float[9];
            float[] inclinationMatrix = new float[9];
            if (SensorManager.getRotationMatrix(rotationMatrix, inclinationMatrix, gravity, geomagnetic)) {
                float[] orientation = new float[3];
                SensorManager.getOrientation(rotationMatrix, orientation);
                float magneticAzimuth = (float) Math.toDegrees(orientation[0]);
                float azimuth = AppCalculators.applyMagneticDeclination(magneticAzimuth, magneticDeclination);

                if (compassView != null) {
                    compassView.setRotation(-azimuth);
                }
                if (txtDegree != null) {
                    txtDegree.setText(String.format(Locale.getDefault(), "%.0f°", azimuth));
                }

                if (txtQiblaStatus != null && getContext() != null && qiblaDegree > 0f) {
                    float diff = Math.abs(((azimuth - qiblaDegree + 540f) % 360f) - 180f);
                    if (diff <= 4f) {
                        txtQiblaStatus.setText(R.string.qibla_aligned);
                        txtQiblaStatus.setTextColor(ContextCompat.getColor(requireContext(), R.color.secondary));
                        if (!wasAligned) {
                            wasAligned = true;
                            vibrateAligned();
                        }
                    } else {
                        if (diff > 6f) wasAligned = false;
                        txtQiblaStatus.setText(R.string.qibla_turn_hint);
                        txtQiblaStatus.setTextColor(ContextCompat.getColor(requireContext(), R.color.text_muted));
                    }
                }
            }
        }
    }

    private void vibrateAligned() {
        Context ctx = getContext();
        if (ctx == null) return;
        Vibrator vibrator = (Vibrator) ctx.getSystemService(Context.VIBRATOR_SERVICE);
        if (vibrator != null && vibrator.hasVibrator()) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                vibrator.vibrate(VibrationEffect.createOneShot(25, VibrationEffect.DEFAULT_AMPLITUDE));
            } else {
                vibrator.vibrate(25);
            }
        }
    }

    private float[] lowPass(float[] input, float[] output) {
        if (output == null || output.length != input.length) return input.clone();
        for (int i = 0; i < input.length; i++) {
            output[i] = output[i] + ALPHA * (input[i] - output[i]);
        }
        return output;
    }

    @Override
    public void onAccuracyChanged(Sensor sensor, int accuracy) {
        if (!isAdded() || getContext() == null || sensor == null) return;
        if (sensor.getType() != Sensor.TYPE_MAGNETIC_FIELD) return;

        boolean lowAccuracy = accuracy == SensorManager.SENSOR_STATUS_UNRELIABLE
                || accuracy == SensorManager.SENSOR_STATUS_ACCURACY_LOW;
        if (calibrationCard != null) {
            int strokeColor = ContextCompat.getColor(
                    requireContext(),
                    lowAccuracy ? R.color.md_theme_light_error : R.color.card_stroke
            );
            float density = getResources().getDisplayMetrics().density;
            calibrationCard.setStrokeColor(strokeColor);
            calibrationCard.setStrokeWidth((int) ((lowAccuracy ? 2f : 1f) * density));
        }
        if (txtCalibrationTitle != null) {
            txtCalibrationTitle.setText(lowAccuracy ? R.string.qibla_calibration_needed_title : R.string.calibration_title);
        }
        if (txtCalibrationDesc != null) {
            txtCalibrationDesc.setText(lowAccuracy ? R.string.qibla_calibration_needed_desc : R.string.calibration_desc);
        }
    }
}
```

### 3.3 VS Code Terminal — Etap 1 Push (Haritada Kıble)
> **Hatırlatma:** Push öncesi Bölüm 7'deki `qibla_*` stringlerini 4 dil dosyasına (`values`, `values-en`, `values-de`, `values-ar`) eklediğinden emin ol.

```powershell
./gradlew.bat testDebugUnitTest assembleDebug --no-daemon
git pull --rebase origin main
git add app/src/main/res/layout/fragment_kible.xml app/src/main/java/com/korkutsoftware/hilalim/KibleFragment.java app/src/main/res/values/strings.xml app/src/main/res/values-en/strings.xml app/src/main/res/values-de/strings.xml app/src/main/res/values-ar/strings.xml
git commit -m "Etap 2 (Zeynep - Adım 1): Haritada Kıble (Pusula & OpenStreetMap) eklendi"
git push origin main
```

---

## 4. Görev 2: Uygulama İçi Yakın Camiler

### 4.1 API Modelleri (`app/src/main/java/com/korkutsoftware/hilalim/api/`)

**`OverpassResponse.java`:**
```java
package com.korkutsoftware.hilalim.api;

import com.google.gson.annotations.SerializedName;
import java.util.List;
import java.util.Map;

public class OverpassResponse {
    @SerializedName("elements")
    public List<Element> elements;

    public static class Element {
        @SerializedName("id")
        public long id;
        @SerializedName("lat")
        public Double lat;
        @SerializedName("lon")
        public Double lon;
        @SerializedName("center")
        public Center center;
        @SerializedName("tags")
        public Map<String, String> tags;

        public double resolveLat() {
            if (lat != null) return lat;
            return center != null ? center.lat : 0.0;
        }

        public double resolveLon() {
            if (lon != null) return lon;
            return center != null ? center.lon : 0.0;
        }
    }

    public static class Center {
        @SerializedName("lat")
        public double lat;
        @SerializedName("lon")
        public double lon;
    }
}
```

**`OverpassApiService.java`:**
```java
package com.korkutsoftware.hilalim.api;

import retrofit2.Call;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;
import retrofit2.http.Field;
import retrofit2.http.FormUrlEncoded;
import retrofit2.http.POST;

public interface OverpassApiService {
    @FormUrlEncoded
    @POST("interpreter")
    Call<OverpassResponse> searchMosques(@Field("data") String overpassQuery);

    static OverpassApiService create() {
        return new Retrofit.Builder()
                .baseUrl("https://overpass-api.de/api/")
                .addConverterFactory(GsonConverterFactory.create())
                .build()
                .create(OverpassApiService.class);
    }
}
```

### 4.2 Layoutlar

**`app/src/main/res/layout/activity_yakin_camiler.xml`:**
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
        android:layout_height="64dp"
        android:background="@color/header_bg"
        android:paddingHorizontal="16dp"
        app:layout_constraintTop_toTopOf="parent">

        <ImageView
            android:id="@+id/btn_back"
            android:layout_width="40dp"
            android:layout_height="40dp"
            android:contentDescription="@string/desc_back"
            android:padding="8dp"
            android:src="@drawable/ic_back_arrow"
            app:layout_constraintBottom_toBottomOf="parent"
            app:layout_constraintStart_toStartOf="parent"
            app:layout_constraintTop_toTopOf="parent"
            app:tint="@color/white" />

        <TextView
            android:layout_width="wrap_content"
            android:layout_height="wrap_content"
            android:text="@string/mosques_title"
            android:textColor="@color/white"
            android:textSize="18sp"
            android:textStyle="bold"
            app:layout_constraintBottom_toBottomOf="parent"
            app:layout_constraintEnd_toEndOf="parent"
            app:layout_constraintStart_toStartOf="parent"
            app:layout_constraintTop_toTopOf="parent" />

        <ImageView
            android:id="@+id/btn_open_external_maps"
            android:layout_width="40dp"
            android:layout_height="40dp"
            android:contentDescription="@string/mosques_open_all_maps"
            android:padding="8dp"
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
        android:paddingHorizontal="16dp"
        android:paddingVertical="10dp"
        android:text="@string/mosques_radius_info"
        android:textColor="?attr/colorOnSurfaceVariant"
        android:textSize="12sp"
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
        android:layout_marginHorizontal="28dp"
        android:gravity="center"
        android:text="@string/mosques_load_error"
        android:textColor="?attr/colorOnSurfaceVariant"
        android:textSize="14sp"
        android:visibility="gone"
        app:layout_constraintBottom_toTopOf="@id/btn_maps_fallback"
        app:layout_constraintEnd_toEndOf="parent"
        app:layout_constraintStart_toStartOf="parent"
        app:layout_constraintTop_toBottomOf="@id/txt_mosques_subtitle" />

    <androidx.recyclerview.widget.RecyclerView
        android:id="@+id/rv_mosques"
        android:layout_width="match_parent"
        android:layout_height="0dp"
        android:clipToPadding="false"
        android:padding="14dp"
        android:visibility="gone"
        app:layout_constraintBottom_toTopOf="@id/btn_maps_fallback"
        app:layout_constraintTop_toBottomOf="@id/txt_mosques_subtitle" />

    <com.google.android.material.button.MaterialButton
        android:id="@+id/btn_maps_fallback"
        style="@style/Widget.Material3.Button.TonalButton"
        android:layout_width="match_parent"
        android:layout_height="52dp"
        android:layout_marginHorizontal="16dp"
        android:layout_marginBottom="14dp"
        android:text="@string/mosques_open_all_maps"
        android:textAllCaps="false"
        app:cornerRadius="16dp"
        app:icon="@drawable/ic_explore_24"
        app:layout_constraintBottom_toBottomOf="parent" />

</androidx.constraintlayout.widget.ConstraintLayout>
```

**`app/src/main/res/layout/item_mosque.xml`:**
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
    app:cardCornerRadius="16dp"
    app:cardElevation="2dp"
    app:strokeColor="@color/card_stroke"
    app:strokeWidth="1dp">

    <LinearLayout
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:gravity="center_vertical"
        android:orientation="horizontal"
        android:padding="14dp">

        <ImageView
            android:layout_width="42dp"
            android:layout_height="42dp"
            android:background="@drawable/bg_tool_icon"
            android:contentDescription="@null"
            android:padding="9dp"
            android:src="@drawable/ic_mosque"
            app:tint="@color/secondary" />

        <LinearLayout
            android:layout_width="0dp"
            android:layout_height="wrap_content"
            android:layout_marginHorizontal="12dp"
            android:layout_weight="1"
            android:orientation="vertical">

            <TextView
                android:id="@+id/txt_mosque_name"
                android:layout_width="wrap_content"
                android:layout_height="wrap_content"
                android:textColor="?attr/colorPrimary"
                android:textSize="15sp"
                android:textStyle="bold" />

            <TextView
                android:id="@+id/txt_mosque_walk"
                android:layout_width="wrap_content"
                android:layout_height="wrap_content"
                android:layout_marginTop="2dp"
                android:textColor="?attr/colorOnSurfaceVariant"
                android:textSize="12sp" />
        </LinearLayout>

        <TextView
            android:id="@+id/txt_mosque_distance"
            android:layout_width="wrap_content"
            android:layout_height="wrap_content"
            android:layout_marginEnd="6dp"
            android:background="@drawable/bg_countdown_pill"
            android:paddingHorizontal="10dp"
            android:paddingVertical="4dp"
            android:textColor="?attr/colorPrimary"
            android:textSize="12sp"
            android:textStyle="bold" />

        <ImageView
            android:layout_width="20dp"
            android:layout_height="20dp"
            android:contentDescription="@null"
            android:src="@drawable/ic_forward_arrow"
            app:tint="@color/secondary" />
    </LinearLayout>
</com.google.android.material.card.MaterialCardView>
```

### 4.3 `YakinCamilerActivity.java` (Tam Kod)
```java
package com.korkutsoftware.hilalim;

import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.korkutsoftware.hilalim.api.OverpassApiService;
import com.korkutsoftware.hilalim.api.OverpassResponse;
import com.korkutsoftware.hilalim.util.AppCalculators;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class YakinCamilerActivity extends BaseActivity {

    private RecyclerView rvMosques;
    private ProgressBar progressBar;
    private TextView txtEmptyError;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_yakin_camiler);
        applySystemBarInsets(findViewById(android.R.id.content));

        findViewById(R.id.btn_back).setOnClickListener(v -> finish());
        findViewById(R.id.btn_open_external_maps).setOnClickListener(v -> openGoogleMapsSearch());
        findViewById(R.id.btn_maps_fallback).setOnClickListener(v -> openGoogleMapsSearch());

        rvMosques = findViewById(R.id.rv_mosques);
        progressBar = findViewById(R.id.progress_loading);
        txtEmptyError = findViewById(R.id.txt_empty_error);
        rvMosques.setLayoutManager(new LinearLayoutManager(this));

        loadNearbyMosques();
    }

    private void loadNearbyMosques() {
        SharedPreferences prefs = getSharedPreferences("hilalim_prefs", MODE_PRIVATE);
        double lat = prefs.getFloat("last_lat", 0f);
        double lng = prefs.getFloat("last_lng", 0f);
        if (lat == 0.0 && lng == 0.0) {
            // Varsayılan: İstanbul Fatih
            lat = 41.0186;
            lng = 28.9499;
        }

        final double userLat = lat;
        final double userLng = lng;
        String query = String.format(
                Locale.US,
                "[out:json][timeout:15];("
                        + "node[\"amenity\"=\"place_of_worship\"][\"religion\"=\"muslim\"](around:3000,%.6f,%.6f);"
                        + "way[\"amenity\"=\"place_of_worship\"][\"religion\"=\"muslim\"](around:3000,%.6f,%.6f);"
                        + ");out center;",
                userLat, userLng, userLat, userLng
        );

        OverpassApiService.create().searchMosques(query).enqueue(new Callback<OverpassResponse>() {
            @Override
            public void onResponse(@NonNull Call<OverpassResponse> call, @NonNull Response<OverpassResponse> response) {
                if (isFinishing() || isDestroyed()) return;
                progressBar.setVisibility(View.GONE);
                if (!response.isSuccessful() || response.body() == null || response.body().elements == null) {
                    showError(R.string.mosques_load_error);
                    return;
                }

                List<MosqueItem> list = new ArrayList<>();
                for (OverpassResponse.Element el : response.body().elements) {
                    double mLat = el.resolveLat();
                    double mLon = el.resolveLon();
                    if (mLat == 0.0 && mLon == 0.0) continue;

                    String name = (el.tags != null && !TextUtils.isEmpty(el.tags.get("name")))
                            ? el.tags.get("name")
                            : getString(R.string.mosque_default_name);
                    double dist = AppCalculators.calculateDistanceMeters(userLat, userLng, mLat, mLon);
                    list.add(new MosqueItem(name, mLat, mLon, dist));
                }

                if (list.isEmpty()) {
                    showError(R.string.mosques_empty);
                    return;
                }

                Collections.sort(list, Comparator.comparingDouble(o -> o.distanceMeters));
                txtEmptyError.setVisibility(View.GONE);
                rvMosques.setVisibility(View.VISIBLE);
                rvMosques.setAdapter(new MosqueAdapter(list));
            }

            @Override
            public void onFailure(@NonNull Call<OverpassResponse> call, @NonNull Throwable t) {
                if (isFinishing() || isDestroyed()) return;
                progressBar.setVisibility(View.GONE);
                showError(R.string.mosques_load_error);
            }
        });
    }

    private void showError(int msgRes) {
        rvMosques.setVisibility(View.GONE);
        txtEmptyError.setText(msgRes);
        txtEmptyError.setVisibility(View.VISIBLE);
    }

    private void openGoogleMapsSearch() {
        try {
            Intent mapIntent = new Intent(Intent.ACTION_VIEW, Uri.parse("geo:0,0?q=cami"));
            mapIntent.setPackage("com.google.android.apps.maps");
            if (mapIntent.resolveActivity(getPackageManager()) != null) {
                startActivity(mapIntent);
                return;
            }
        } catch (Exception ignored) {
        }
        startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse("https://www.google.com/maps/search/cami/")));
    }

    private void openNavigationToMosque(MosqueItem item) {
        String uriStr = String.format(Locale.US, "geo:%.6f,%.6f?q=%.6f,%.6f(%s)",
                item.lat, item.lng, item.lat, item.lng, Uri.encode(item.name));
        try {
            Intent mapIntent = new Intent(Intent.ACTION_VIEW, Uri.parse(uriStr));
            if (mapIntent.resolveActivity(getPackageManager()) != null) {
                startActivity(mapIntent);
                return;
            }
        } catch (Exception ignored) {
        }
        String webUrl = String.format(Locale.US, "https://www.google.com/maps/search/?api=1&query=%.6f,%.6f",
                item.lat, item.lng);
        startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(webUrl)));
    }

    private static class MosqueItem {
        final String name;
        final double lat, lng, distanceMeters;

        MosqueItem(String name, double lat, double lng, double distanceMeters) {
            this.name = name;
            this.lat = lat;
            this.lng = lng;
            this.distanceMeters = distanceMeters;
        }
    }

    private class MosqueAdapter extends RecyclerView.Adapter<MosqueAdapter.ViewHolder> {
        private final List<MosqueItem> items;

        MosqueAdapter(List<MosqueItem> items) {
            this.items = items;
        }

        @NonNull
        @Override
        public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_mosque, parent, false);
            return new ViewHolder(v);
        }

        @Override
        public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
            MosqueItem item = items.get(position);
            holder.txtName.setText(item.name);

            String distStr = item.distanceMeters >= 1000.0
                    ? String.format(Locale.getDefault(), "%.1f km", item.distanceMeters / 1000.0)
                    : String.format(Locale.getDefault(), "%.0f m", item.distanceMeters);
            holder.txtDistance.setText(distStr);

            int walkMins = AppCalculators.estimateWalkingMinutes(item.distanceMeters);
            holder.txtWalk.setText(getString(R.string.mosques_walk_format, walkMins));

            holder.itemView.setOnClickListener(v -> openNavigationToMosque(item));
        }

        @Override
        public int getItemCount() {
            return items.size();
        }

        class ViewHolder extends RecyclerView.ViewHolder {
            TextView txtName, txtWalk, txtDistance;

            ViewHolder(View v) {
                super(v);
                txtName = v.findViewById(R.id.txt_mosque_name);
                txtWalk = v.findViewById(R.id.txt_mosque_walk);
                txtDistance = v.findViewById(R.id.txt_mosque_distance);
            }
        }
    }
}
```

### 4.4 `HomeFragment.java` ve `AraclarFragment.java` Bağlantısı
Her iki dosyadaki `openNearestMosquesOnMap()` metodunu tek satırla değiştir:
```java
    private void openNearestMosquesOnMap() {
        if (getActivity() == null) return;
        startActivity(new Intent(getActivity(), YakinCamilerActivity.class));
    }
```

### 4.5 VS Code Terminal — Etap 2 Push (Uygulama İçi Yakın Camiler)
> **Hatırlatma:** Push öncesi Bölüm 7'deki `mosques_*` / `mosque_default_name` stringlerini 4 dil dosyasına eklediğinden emin ol.

```powershell
./gradlew.bat testDebugUnitTest assembleDebug --no-daemon
git pull --rebase origin main
git add app/src/main/java/com/korkutsoftware/hilalim/api/OverpassApiService.java app/src/main/java/com/korkutsoftware/hilalim/api/OverpassResponse.java app/src/main/java/com/korkutsoftware/hilalim/YakinCamilerActivity.java app/src/main/res/layout/activity_yakin_camiler.xml app/src/main/res/layout/item_mosque.xml app/src/main/java/com/korkutsoftware/hilalim/HomeFragment.java app/src/main/java/com/korkutsoftware/hilalim/AraclarFragment.java app/src/main/AndroidManifest.xml app/src/main/res/values/strings.xml app/src/main/res/values-en/strings.xml app/src/main/res/values-de/strings.xml app/src/main/res/values-ar/strings.xml
git commit -m "Etap 2 (Zeynep - Adım 2): Overpass API ile uygulama içi Yakın Camiler eklendi"
git push origin main
```

---

## 5. Görev 3: Abdest, Gusül, Teyemmüm & Özel Namazlar

### 5.1 Yeni JSON Dosyası (`app/src/main/assets/abdest_rehberi.json`)
`NamazDetailActivity` ile birebir uyumlu şema kullanır:

```json
[
  {
    "id": "abdest",
    "title": "Abdest Nasıl Alınır?",
    "subtitle": "Farzları, Sünnetleri ve 10 Adımda Alınışı",
    "icon": "info",
    "sections": [
      {
        "heading": "Abdestin Farzları (4 Farz)",
        "posture": "",
        "arabic": "",
        "body": "1. Yüzü bir kez yıkamak.\n2. Elleri dirseklerle beraber bir kez yıkamak.\n3. Başın en az dörtte birini mesh etmek.\n4. Ayakları topuk kemikleriyle beraber bir kez yıkamak."
      },
      {
        "heading": "Adım Adım Abdestin Alınışı",
        "posture": "",
        "arabic": "بِسْمِ اللّٰهِ الرَّحْمٰنِ الرَّحِيمِ",
        "body": "1. Niyet edilir ve Besmele çekilir.\n2. Eller bileklere kadar üç kez yıkanır, parmak araları hilallenir.\n3. Sağ avuç ile ağza üç kez su alınıp çalkalanır.\n4. Sağ avuç ile buruna üç kez su çekilip sol elle temizlenir.\n5. Yüz, alın saç bitiminden çene altına ve kulak yumuşaklarına kadar üç kez yıkanır.\n6. Önce sağ kol, sonra sol kol dirseklerle beraber üç kez yıkanır.\n7. Islak ellerle başın tamamı bir kez mesh edilir.\n8. Serçe parmaklarla kulak içi, başparmaklarla kulak arkası mesh edilir; ellerin dışıyla ense mesh edilir.\n9. Önce sağ ayak, sonra sol ayak topuklarla beraber üç kez yıkanır."
      },
      {
        "heading": "Abdesti Bozan Başlıca Durumlar",
        "posture": "",
        "arabic": "",
        "body": "• Tuvalet ihtiyacını gidermek veya yel çıkmak.\n• Vücudun herhangi bir yerinden kan, irin veya sarı su akması.\n• Ağız dolusu kusmak.\n• Uyumak (yan yatarak veya yaslanarak), bayılmak.\n• Namazda yanındakilerin duyacağı şekilde gülmek."
      }
    ]
  },
  {
    "id": "gusul",
    "title": "Gusül (Boy) Abdesti",
    "subtitle": "3 Farzı ve Sünnete Uygun Alınışı",
    "icon": "info",
    "sections": [
      {
        "heading": "Guslün Farzları (3 Farz)",
        "posture": "",
        "arabic": "",
        "body": "1. Ağza su verip boğaza kadar çalkalamak (Mazmaza).\n2. Buruna genize kadar su çekmek (İstinşak).\n3. Vücutta iğne ucu kadar kuru yer kalmayacak şekilde baştan ayağa yıkanmak."
      },
      {
        "heading": "Sünnete Uygun Gusül Sırası",
        "posture": "",
        "arabic": "",
        "body": "1. Besmele ve niyet: \"Niyet ettim Allah rızası için gusül abdesti almaya.\"\n2. Eller ve vücuttaki necaset (varsa) yıkanır.\n3. Normal namaz abdesti alınır (su birikiyorsa ayaklar en sona bırakılır).\n4. Önce başa, sonra sağ omuza, ardından sol omuza üçer kez su dökülüp bütün vücut ovularak yıkanır."
      }
    ]
  },
  {
    "id": "teyemmum",
    "title": "Teyemmüm Nasıl Alınır?",
    "subtitle": "Su Bulunmadığında veya Kullanılamadığında",
    "icon": "info",
    "sections": [
      {
        "heading": "Teyemmümün Farzları ve Alınışı",
        "posture": "",
        "arabic": "",
        "body": "Farzları: 1) Niyet etmek. 2) İki darbe ile yüzü ve kolları mesh etmek.\n\nAlınışı:\n1. Temiz toprak, taş, kum veya kireç cinsinden temiz bir yüzeye niyet ederek eller vurulur, fazla toz silkelenir ve yüz mesh edilir.\n2. Eller tekrar temiz toprağa vurulur, sol elin içiyle sağ kol dirsekle beraber, sağ elin içiyle sol kol dirsekle beraber mesh edilir."
      }
    ]
  }
]
```

### 5.2 Özel Namazları `namaz_rehberi.json` İçine Ekleme
Mevcut `app/src/main/assets/namaz_rehberi.json` dizisinin sonuna (kapanış `]` işaretinden önce) `"category": "special"` alanıyla **Cuma Namazı**, **Teravih Namazı**, **Bayram Namazı**, **Cenaze Namazı**, **Seferi (Yolcu) Namazı** ve **Teheccüd / Duha** kayıtlarını ekle:

```json
  ,{
    "id": "cuma",
    "category": "special",
    "title": "Cuma Namazı",
    "subtitle": "16 Rekât (4 İlk Sünnet + 2 Farz + 4 Son Sünnet + ...)",
    "icon": "ogle",
    "sections": [
      {
        "heading": "Cuma Namazının Yapısı",
        "posture": "kiyam",
        "arabic": "",
        "body": "• 4 rekât ilk sünnet (öğle sünneti gibi).\n• Hutbe dinlenir.\n• Cemaatle 2 rekât farz kılınır.\n• 4 rekât son sünnet kılınır."
      }
    ]
  },
  {
    "id": "teravih",
    "category": "special",
    "title": "Teravih Namazı",
    "subtitle": "20 Rekât • Ramazan Geceleri Sünneti",
    "icon": "yatsi",
    "sections": [
      {
        "heading": "Kılınışı",
        "posture": "kiyam",
        "arabic": "",
        "body": "Yatsı namazından sonra vitirden önce 2'şer veya 4'er rekâtlar halinde 20 rekât olarak kılınır. Her 4 rekâtta kısa tesbih veya salavat ile dinlenilir."
      }
    ]
  },
  {
    "id": "bayram",
    "category": "special",
    "title": "Bayram Namazı",
    "subtitle": "2 Rekât • Vacip (Zevaid Tekbirli)",
    "icon": "gunes",
    "sections": [
      {
        "heading": "Bayram Namazı Tekbirleri",
        "posture": "kiyam",
        "arabic": "اَللّٰهُ أَكْبَرُ",
        "body": "1. Rekât: İftitah tekbiri + Sübhaneke, ardından 3 zevaid tekbiri (ilk ikisinde eller yanlara bırakılır, üçüncüde bağlanır), sonra Fatiha + Sure.\n2. Rekât: Fatiha + Sure okunur, rükûya eğilmeden önce 3 zevaid tekbiri alınır ve 4. tekbirle rükûya gidilir."
      }
    ]
  },
  {
    "id": "cenaze",
    "category": "special",
    "title": "Cenaze Namazı",
    "subtitle": "Farz-ı Kifâye • Rükû ve Secdesiz 4 Tekbir",
    "icon": "info",
    "sections": [
      {
        "heading": "4 Tekbir Sırası",
        "posture": "kiyam",
        "arabic": "",
        "body": "1. Tekbir: Sübhaneke (\"ve celle senâük\" eklenerek) okunur.\n2. Tekbir: Allâhümme Salli ve Allâhümme Bârik okunur.\n3. Tekbir: Cenaze duası (bilmeyenler Rabbenâ âtinâ veya Fatiha'yı dua niyetiyle) okunur.\n4. Tekbir: Eller yanlara bırakılıp sağa ve sola selam verilir."
      }
    ]
  },
  {
    "id": "seferi",
    "category": "special",
    "title": "Seferi (Yolcu) Namazı",
    "subtitle": "90 km Üzeri Yolculukta Kasr Hükmü",
    "icon": "info",
    "sections": [
      {
        "heading": "Yolculukta Kısaltma",
        "posture": "kiyam",
        "arabic": "",
        "body": "90 km (yaklaşık 18 saatlik yürüyüş) mesafeye 15 günden az kalmak üzere yola çıkan kişi 4 rekâtlı farzları (Öğle, İkindi, Yatsı) 2 rekât olarak kılar. Sabah (2) ve Akşam (3) farzları ile Vitir (3) değişmez."
      }
    ]
  }
```

### 5.3 `activity_namaz_rehberi.xml`, `NamazRehberiActivity.java` ve `NamazDetailActivity.java` Güncellemeleri
1. `activity_namaz_rehberi.xml` içine, `NestedScrollView` içindeki ilk eleman olarak 3'lü `ChipGroup` ekle:
```xml
            <com.google.android.material.chip.ChipGroup
                android:id="@+id/chip_group_guide"
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:layout_marginHorizontal="16dp"
                android:layout_marginTop="14dp"
                app:selectionRequired="true"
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
```

2. **`NamazDetailActivity.java` Güncellemesi (Tam Kod):**
`extra_asset_file` parametresiyle hem `namaz_rehberi.json` hem `abdest_rehberi.json` okuyacak şekilde güncelle:

```java
package com.korkutsoftware.hilalim;

import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Executors;

public class NamazDetailActivity extends BaseActivity {

    public static final String EXTRA_ASSET_FILE = "extra_asset_file";
    private String assetFile = "namaz_rehberi.json";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_namaz_detail);
        applySystemBarInsets(findViewById(android.R.id.content));

        findViewById(R.id.btn_back).setOnClickListener(v -> finish());

        String categoryId = getIntent().getStringExtra("category_id");
        String title = getIntent().getStringExtra("category_title");
        String subtitle = getIntent().getStringExtra("category_subtitle");
        String extraFile = getIntent().getStringExtra(EXTRA_ASSET_FILE);
        if (extraFile != null && !extraFile.isEmpty()) {
            assetFile = extraFile;
        }

        TextView txtTitle = findViewById(R.id.txt_detail_title);
        TextView txtSubtitle = findViewById(R.id.txt_detail_subtitle);
        txtTitle.setText(title != null ? title : getString(R.string.namaz_rehberi_title));
        txtSubtitle.setText(subtitle != null ? subtitle : "");

        RecyclerView rv = findViewById(R.id.rv_detail_sections);
        rv.setLayoutManager(new LinearLayoutManager(this));
        DetailAdapter adapter = new DetailAdapter(new ArrayList<>());
        rv.setAdapter(adapter);

        Handler mainHandler = new Handler(Looper.getMainLooper());
        Executors.newSingleThreadExecutor().execute(() -> {
            List<Section> sections = loadSections(categoryId);
            mainHandler.post(() -> {
                if (!isFinishing() && !isDestroyed() && sections != null) {
                    adapter.setItems(sections);
                }
            });
        });
    }

    private List<Section> loadSections(String categoryId) {
        if (categoryId == null) return new ArrayList<>();
        try (InputStream is = getAssets().open(assetFile)) {
            int size = is.available();
            byte[] buffer = new byte[size];
            int offset = 0;
            while (offset < size) {
                int read = is.read(buffer, offset, size - offset);
                if (read == -1) break;
                offset += read;
            }
            String json = new String(buffer, 0, offset, StandardCharsets.UTF_8);
            List<Category> categories = new Gson().fromJson(json, new TypeToken<List<Category>>() {}.getType());
            if (categories != null) {
                for (Category c : categories) {
                    if (categoryId.equals(c.id) && c.sections != null) {
                        return c.sections;
                    }
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
        return new ArrayList<>();
    }

    private static class Category {
        String id;
        List<Section> sections;
    }

    private static class Section {
        String heading;
        String posture;
        String arabic;
        String body;
    }

    private static class DetailAdapter extends RecyclerView.Adapter<DetailAdapter.ViewHolder> {
        private final List<Section> items;

        DetailAdapter(List<Section> items) {
            this.items = items;
        }

        void setItems(List<Section> newItems) {
            items.clear();
            items.addAll(newItems);
            notifyDataSetChanged();
        }

        @NonNull
        @Override
        public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_namaz_detail_section, parent, false);
            return new ViewHolder(v);
        }

        @Override
        public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
            Section item = items.get(position);
            holder.txtHeading.setText(item.heading);
            holder.txtBody.setText(item.body);

            if (item.arabic != null && !item.arabic.trim().isEmpty()) {
                holder.cardArabic.setVisibility(View.VISIBLE);
                holder.txtArabic.setText(item.arabic);
            } else {
                holder.cardArabic.setVisibility(View.GONE);
            }

            int postureRes = resolvePostureDrawable(item.posture);
            if (postureRes != 0) {
                holder.cardPosture.setVisibility(View.VISIBLE);
                holder.imgPosture.setImageResource(postureRes);
            } else {
                holder.cardPosture.setVisibility(View.GONE);
            }
        }

        private int resolvePostureDrawable(String posture) {
            if (posture == null) return 0;
            switch (posture) {
                case "kiyam": return R.drawable.img_posture_kiyam;
                case "ruku": return R.drawable.img_posture_ruku;
                case "secde": return R.drawable.img_posture_secde;
                case "kade": return R.drawable.img_posture_kade;
                default: return 0;
            }
        }

        @Override
        public int getItemCount() {
            return items.size();
        }

        static class ViewHolder extends RecyclerView.ViewHolder {
            TextView txtHeading, txtArabic, txtBody;
            View cardPosture, cardArabic;
            ImageView imgPosture;

            ViewHolder(View v) {
                super(v);
                txtHeading = v.findViewById(R.id.txt_section_heading);
                txtArabic = v.findViewById(R.id.txt_section_arabic);
                txtBody = v.findViewById(R.id.txt_section_body);
                cardPosture = v.findViewById(R.id.card_posture_img);
                cardArabic = v.findViewById(R.id.card_arabic_box);
                imgPosture = v.findViewById(R.id.img_posture);
            }
        }
    }
}
```

3. **`NamazRehberiActivity.java` Güncellemesi (Tam Kod):**
```java
package com.korkutsoftware.hilalim;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.chip.Chip;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Executors;

public class NamazRehberiActivity extends BaseActivity {

    private final List<GuideCategory> allPrayerCategories = new ArrayList<>();
    private final List<GuideCategory> abdestCategories = new ArrayList<>();
    private CategoryAdapter adapter;
    private String currentAssetFile = "namaz_rehberi.json";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_namaz_rehberi);
        applySystemBarInsets(findViewById(android.R.id.content));

        findViewById(R.id.btn_back).setOnClickListener(v -> finish());
        setupPostureCards();

        RecyclerView rv = findViewById(R.id.rv_guide);
        rv.setLayoutManager(new LinearLayoutManager(this));
        adapter = new CategoryAdapter(new ArrayList<>());
        rv.setAdapter(adapter);

        Chip chipPrayers = findViewById(R.id.chip_guide_fard);
        Chip chipAbdest = findViewById(R.id.chip_guide_abdest);
        Chip chipSpecial = findViewById(R.id.chip_guide_special);

        if (chipPrayers != null) chipPrayers.setOnClickListener(v -> showTab("fard"));
        if (chipAbdest != null) chipAbdest.setOnClickListener(v -> showTab("abdest"));
        if (chipSpecial != null) chipSpecial.setOnClickListener(v -> showTab("special"));

        Handler mainHandler = new Handler(Looper.getMainLooper());
        Executors.newSingleThreadExecutor().execute(() -> {
            List<GuideCategory> prayers = loadCategoriesFrom("namaz_rehberi.json");
            List<GuideCategory> abdest = loadCategoriesFrom("abdest_rehberi.json");
            mainHandler.post(() -> {
                if (isFinishing() || isDestroyed()) return;
                if (prayers != null) allPrayerCategories.addAll(prayers);
                if (abdest != null) abdestCategories.addAll(abdest);
                showTab("fard");
            });
        });
    }

    private void showTab(String tab) {
        if ("abdest".equals(tab)) {
            currentAssetFile = "abdest_rehberi.json";
            adapter.setItems(abdestCategories);
            return;
        }
        currentAssetFile = "namaz_rehberi.json";
        List<GuideCategory> filtered = new ArrayList<>();
        for (GuideCategory c : allPrayerCategories) {
            boolean isSpecial = "special".equals(c.category);
            if ("special".equals(tab) && isSpecial) {
                filtered.add(c);
            } else if ("fard".equals(tab) && !isSpecial) {
                filtered.add(c);
            }
        }
        adapter.setItems(filtered);
    }

    private void setupPostureCards() {
        findViewById(R.id.card_posture_kiyam).setOnClickListener(v ->
                showPostureDialog(
                        getString(R.string.posture_kiyam),
                        "Kıbleye karşı ayaklar 4 parmak açık şekilde dik durulur. İftitah tekbirinde erkekler başparmakları kulak memesine, kadınlar omuz hizasına kaldırır; ardından erkekler göbek altında, kadınlar göğüs üstünde bağlar.",
                        R.drawable.img_posture_kiyam
                ));
        findViewById(R.id.card_posture_ruku).setOnClickListener(v ->
                showPostureDialog(
                        getString(R.string.posture_ruku),
                        "\"Allahü ekber\" diyerek eğilinir. Eller dizlere konur, sırt ve baş aynı hizada tutulur. En az bir tesbih süresi durulup 3 kez \"Sübhâne rabbiyel-azîm\" denir.",
                        R.drawable.img_posture_ruku
                ));
        findViewById(R.id.card_posture_secde).setOnClickListener(v ->
                showPostureDialog(
                        getString(R.string.posture_secde),
                        "Önce dizler, sonra eller, ardından alın ve burun yere konur. 3 kez \"Sübhâne rabbiyel-a'lâ\" denir. Erkekler dirsekleri yerden ve yanlardan uzak, kadınlar vücuda yakın tutar.",
                        R.drawable.img_posture_secde
                ));
        findViewById(R.id.card_posture_kade).setOnClickListener(v ->
                showPostureDialog(
                        getString(R.string.posture_kade),
                        "Erkekler sol ayağı yere yatırıp üstüne oturur, sağ ayak parmaklarını kıbleye diker. Kadınlar ayakları sağ tarafa çıkararak oturur. Ettehiyyâtü, Salli-Bârik ve Rabbenâ okunup selam verilir.",
                        R.drawable.img_posture_kade
                ));
    }

    private void showPostureDialog(String title, String description, int imageRes) {
        ImageView imageView = new ImageView(this);
        imageView.setImageResource(imageRes);
        imageView.setAdjustViewBounds(true);
        int pad = (int) (16 * getResources().getDisplayMetrics().density);
        imageView.setPadding(pad, pad, pad, 0);

        new AlertDialog.Builder(this)
                .setTitle(title)
                .setView(imageView)
                .setMessage(description)
                .setPositiveButton(android.R.string.ok, null)
                .show();
    }

    private List<GuideCategory> loadCategoriesFrom(String assetName) {
        try (InputStream is = getAssets().open(assetName)) {
            int size = is.available();
            byte[] buffer = new byte[size];
            int offset = 0;
            while (offset < size) {
                int read = is.read(buffer, offset, size - offset);
                if (read == -1) break;
                offset += read;
            }
            String json = new String(buffer, 0, offset, StandardCharsets.UTF_8);
            return new Gson().fromJson(json, new TypeToken<List<GuideCategory>>() {}.getType());
        } catch (IOException e) {
            e.printStackTrace();
            return new ArrayList<>();
        }
    }

    private static class GuideCategory {
        String id;
        String category;
        String title;
        String subtitle;
        String icon;
    }

    private class CategoryAdapter extends RecyclerView.Adapter<CategoryAdapter.ViewHolder> {
        private final List<GuideCategory> items;

        CategoryAdapter(List<GuideCategory> items) {
            this.items = items;
        }

        void setItems(List<GuideCategory> newItems) {
            items.clear();
            if (newItems != null) items.addAll(newItems);
            notifyDataSetChanged();
        }

        @NonNull
        @Override
        public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_namaz_category, parent, false);
            return new ViewHolder(v);
        }

        @Override
        public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
            GuideCategory item = items.get(position);
            holder.txtTitle.setText(item.title);
            holder.txtSubtitle.setText(item.subtitle);
            holder.imgIcon.setImageResource(resolveCategoryIcon(item.icon));
            holder.itemView.setOnClickListener(v -> {
                Intent intent = new Intent(NamazRehberiActivity.this, NamazDetailActivity.class);
                intent.putExtra("category_id", item.id);
                intent.putExtra("category_title", item.title);
                intent.putExtra("category_subtitle", item.subtitle);
                intent.putExtra(NamazDetailActivity.EXTRA_ASSET_FILE, currentAssetFile);
                startActivity(intent);
            });
        }

        private int resolveCategoryIcon(String iconKey) {
            if (iconKey == null) return R.drawable.ic_mosque;
            switch (iconKey) {
                case "imsak": return R.drawable.ic_imsak;
                case "ogle": return R.drawable.ic_ogle;
                case "ikindi": return R.drawable.ic_ikindi;
                case "aksam": return R.drawable.ic_aksam;
                case "yatsi": return R.drawable.ic_yatsi;
                case "quran": return R.drawable.ic_book;
                case "info": return R.drawable.ic_info_rounded;
                default: return R.drawable.ic_mosque;
            }
        }

        @Override
        public int getItemCount() {
            return items.size();
        }

        class ViewHolder extends RecyclerView.ViewHolder {
            ImageView imgIcon;
            TextView txtTitle, txtSubtitle;

            ViewHolder(View v) {
                super(v);
                imgIcon = v.findViewById(R.id.img_category_icon);
                txtTitle = v.findViewById(R.id.txt_category_title);
                txtSubtitle = v.findViewById(R.id.txt_category_subtitle);
            }
        }
    }
}
```

### 5.4 VS Code Terminal — Etap 3 Push (Abdest, Gusül, Teyemmüm & Özel Namazlar)
> **Hatırlatma:** Bölüm 7'deki `guide_tab_*` stringlerini 4 dil dosyasına eklediğinden emin ol.

```powershell
./gradlew.bat testDebugUnitTest assembleDebug --no-daemon
git pull --rebase origin main
git add app/src/main/assets/abdest_rehberi.json app/src/main/assets/namaz_rehberi.json app/src/main/res/layout/activity_namaz_rehberi.xml app/src/main/java/com/korkutsoftware/hilalim/NamazRehberiActivity.java app/src/main/java/com/korkutsoftware/hilalim/NamazDetailActivity.java app/src/main/res/values/strings.xml app/src/main/res/values-en/strings.xml app/src/main/res/values-de/strings.xml app/src/main/res/values-ar/strings.xml
git commit -m "Etap 2 (Zeynep - Adım 3): Abdest, Gusül, Teyemmüm ve Özel Namazlar rehberi eklendi"
git push origin main
```

---

## 6. Görev 4: Gelişmiş Zekat, Fitre & Fidye Hesaplayıcı

### 6.1 `app/src/main/res/layout/activity_zekat_calculator.xml` (Tam Kod)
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
        android:layout_height="64dp"
        android:background="@color/header_bg"
        android:paddingHorizontal="16dp"
        app:layout_constraintTop_toTopOf="parent">

        <ImageView
            android:id="@+id/btn_back"
            android:layout_width="40dp"
            android:layout_height="40dp"
            android:contentDescription="@string/desc_back"
            android:padding="8dp"
            android:src="@drawable/ic_back_arrow"
            app:layout_constraintBottom_toBottomOf="parent"
            app:layout_constraintStart_toStartOf="parent"
            app:layout_constraintTop_toTopOf="parent"
            app:tint="@color/white" />

        <TextView
            android:layout_width="wrap_content"
            android:layout_height="wrap_content"
            android:text="@string/zekat_title"
            android:textColor="@color/white"
            android:textSize="18sp"
            android:textStyle="bold"
            app:layout_constraintBottom_toBottomOf="parent"
            app:layout_constraintEnd_toEndOf="parent"
            app:layout_constraintStart_toStartOf="parent"
            app:layout_constraintTop_toTopOf="parent" />
    </androidx.constraintlayout.widget.ConstraintLayout>

    <androidx.core.widget.NestedScrollView
        android:layout_width="match_parent"
        android:layout_height="0dp"
        app:layout_constraintBottom_toBottomOf="parent"
        app:layout_constraintTop_toBottomOf="@id/zekat_header">

        <LinearLayout
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:orientation="vertical"
            android:padding="16dp">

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
                android:layout_marginTop="12dp"
                app:cardBackgroundColor="?attr/colorSurfaceContainer"
                app:cardCornerRadius="22dp"
                app:cardElevation="2dp"
                app:strokeColor="@color/card_stroke"
                app:strokeWidth="1dp">

                <LinearLayout
                    android:layout_width="match_parent"
                    android:layout_height="wrap_content"
                    android:orientation="vertical"
                    android:padding="18dp">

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
                        android:layout_marginTop="12dp"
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
                        android:layout_marginTop="12dp"
                        android:orientation="horizontal">

                        <com.google.android.material.textfield.TextInputLayout
                            style="@style/Widget.Material3.TextInputLayout.OutlinedBox"
                            android:layout_width="0dp"
                            android:layout_height="wrap_content"
                            android:layout_marginEnd="6dp"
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
                            android:layout_marginStart="6dp"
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
                        android:layout_marginTop="12dp"
                        android:orientation="horizontal">

                        <com.google.android.material.textfield.TextInputLayout
                            style="@style/Widget.Material3.TextInputLayout.OutlinedBox"
                            android:layout_width="0dp"
                            android:layout_height="wrap_content"
                            android:layout_marginEnd="6dp"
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
                            android:layout_marginStart="6dp"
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
                        android:layout_marginTop="12dp"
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
                        android:layout_marginTop="12dp"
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
                        android:layout_height="56dp"
                        android:layout_marginTop="18dp"
                        android:text="@string/zekat_calculate"
                        app:cornerRadius="16dp" />
                </LinearLayout>
            </com.google.android.material.card.MaterialCardView>

            <!-- Fitre & Fidye Paneli -->
            <com.google.android.material.card.MaterialCardView
                android:id="@+id/card_fitre_form"
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:layout_marginTop="12dp"
                android:visibility="gone"
                app:cardBackgroundColor="?attr/colorSurfaceContainer"
                app:cardCornerRadius="22dp"
                app:cardElevation="2dp"
                app:strokeColor="@color/card_stroke"
                app:strokeWidth="1dp">

                <LinearLayout
                    android:layout_width="match_parent"
                    android:layout_height="wrap_content"
                    android:orientation="vertical"
                    android:padding="18dp">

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
                        android:layout_marginTop="12dp"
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
                        android:layout_marginTop="12dp"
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
                        android:layout_height="56dp"
                        android:layout_marginTop="18dp"
                        android:text="@string/zekat_calculate"
                        app:cornerRadius="16dp" />
                </LinearLayout>
            </com.google.android.material.card.MaterialCardView>

            <!-- Sonuç Kartı -->
            <com.google.android.material.card.MaterialCardView
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:layout_marginTop="14dp"
                app:cardCornerRadius="20dp"
                app:cardElevation="3dp"
                app:strokeColor="@color/card_stroke"
                app:strokeWidth="1dp">

                <LinearLayout
                    android:layout_width="match_parent"
                    android:layout_height="wrap_content"
                    android:background="@drawable/bg_dark_gradient_card"
                    android:orientation="vertical"
                    android:padding="18dp">

                    <TextView
                        android:id="@+id/txt_result"
                        android:layout_width="match_parent"
                        android:layout_height="wrap_content"
                        android:gravity="center"
                        android:lineSpacingExtra="4dp"
                        android:text="@string/zekat_result_initial"
                        android:textColor="@color/gold"
                        android:textSize="16sp"
                        android:textStyle="bold" />
                </LinearLayout>
            </com.google.android.material.card.MaterialCardView>
        </LinearLayout>
    </androidx.core.widget.NestedScrollView>

</androidx.constraintlayout.widget.ConstraintLayout>
```

### 6.2 `ZekatCalculatorActivity.java` (Tam Kod)
```java
package com.korkutsoftware.hilalim;

import android.os.Bundle;
import android.view.View;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;

import com.google.android.material.chip.Chip;
import com.korkutsoftware.hilalim.util.AppCalculators;

import java.util.Locale;

public class ZekatCalculatorActivity extends BaseActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_zekat_calculator);
        applySystemBarInsets(findViewById(android.R.id.content));

        findViewById(R.id.btn_back).setOnClickListener(v -> finish());

        View cardZekat = findViewById(R.id.card_zekat_form);
        View cardFitre = findViewById(R.id.card_fitre_form);
        Chip chipZekat = findViewById(R.id.chip_mode_zekat);
        Chip chipFitre = findViewById(R.id.chip_mode_fitre);
        TextView txtResult = findViewById(R.id.txt_result);

        chipZekat.setOnClickListener(v -> {
            cardZekat.setVisibility(View.VISIBLE);
            cardFitre.setVisibility(View.GONE);
            txtResult.setText(R.string.zekat_result_initial);
        });
        chipFitre.setOnClickListener(v -> {
            cardZekat.setVisibility(View.GONE);
            cardFitre.setVisibility(View.VISIBLE);
            txtResult.setText(R.string.zekat_result_initial);
        });

        EditText etCash = findViewById(R.id.et_cash);
        EditText etForex = findViewById(R.id.et_forex);
        EditText etGold = findViewById(R.id.et_gold);
        EditText etGoldPrice = findViewById(R.id.et_gold_price);
        EditText etSilver = findViewById(R.id.et_silver);
        EditText etSilverPrice = findViewById(R.id.et_silver_price);
        EditText etTradeGoods = findViewById(R.id.et_trade_goods);
        EditText etDebts = findViewById(R.id.et_debts);

        findViewById(R.id.btn_calculate).setOnClickListener(v -> {
            Double cash = parseDoubleSafe(getText(etCash), 0.0);
            Double forex = parseDoubleSafe(getText(etForex), 0.0);
            Double gold = parseDoubleSafe(getText(etGold), 0.0);
            Double goldPrice = parseDoubleSafe(getText(etGoldPrice), 3000.0);
            Double silver = parseDoubleSafe(getText(etSilver), 0.0);
            Double silverPrice = parseDoubleSafe(getText(etSilverPrice), 38.0);
            Double trade = parseDoubleSafe(getText(etTradeGoods), 0.0);
            Double debts = parseDoubleSafe(getText(etDebts), 0.0);

            if (cash == null || forex == null || gold == null || goldPrice == null
                    || silver == null || silverPrice == null || trade == null || debts == null
                    || cash < 0 || forex < 0 || gold < 0 || goldPrice <= 0
                    || silver < 0 || silverPrice < 0 || trade < 0 || debts < 0) {
                Toast.makeText(this, R.string.zekat_invalid_input, Toast.LENGTH_SHORT).show();
                return;
            }

            AppCalculators.DetailedZekatResult res = AppCalculators.calculateDetailedZekat(
                    cash, forex, gold, goldPrice, silver, silverPrice, trade, debts);

            if (res.isEligible) {
                txtResult.setText(String.format(
                        Locale.getDefault(),
                        getString(R.string.zekat_detailed_result_eligible),
                        res.netWealth, res.nisapThreshold, res.zekatAmount
                ));
            } else {
                txtResult.setText(String.format(
                        Locale.getDefault(),
                        getString(R.string.zekat_detailed_result_below),
                        res.netWealth, res.nisapThreshold
                ));
            }
        });

        EditText etPersons = findViewById(R.id.et_fitre_persons);
        EditText etDays = findViewById(R.id.et_fitre_days);
        EditText etFitreAmount = findViewById(R.id.et_fitre_amount);

        findViewById(R.id.btn_calculate_fitre).setOnClickListener(v -> {
            Double p = parseDoubleSafe(getText(etPersons), 1.0);
            Double d = parseDoubleSafe(getText(etDays), 1.0);
            Double amt = parseDoubleSafe(getText(etFitreAmount), 180.0);
            if (p == null || d == null || amt == null || p < 1 || d < 1 || amt <= 0) {
                Toast.makeText(this, R.string.zekat_invalid_input, Toast.LENGTH_SHORT).show();
                return;
            }
            double total = AppCalculators.calculateFitreFidye(p.intValue(), d.intValue(), amt);
            txtResult.setText(String.format(Locale.getDefault(), getString(R.string.fitre_result_format), total));
        });
    }

    private String getText(EditText et) {
        return et != null && et.getText() != null ? et.getText().toString() : "";
    }

    private Double parseDoubleSafe(String raw, double defaultValue) {
        String trimmed = raw.trim().replace(',', '.');
        if (trimmed.isEmpty()) return defaultValue;
        try {
            return Double.parseDouble(trimmed);
        } catch (NumberFormatException e) {
            return null;
        }
    }
}
```

### 6.3 VS Code Terminal — Etap 4 Push (Gelişmiş Zekat, Fitre & Fidye Hesaplayıcı)
> **Hatırlatma:** Bölüm 7'deki `zekat_*`, `silver_price_per_gram`, `fitre_*` stringlerini 4 dil dosyasına eklediğinden emin ol.

```powershell
./gradlew.bat testDebugUnitTest assembleDebug --no-daemon
git pull --rebase origin main
git add app/src/main/res/layout/activity_zekat_calculator.xml app/src/main/java/com/korkutsoftware/hilalim/ZekatCalculatorActivity.java app/src/main/res/values/strings.xml app/src/main/res/values-en/strings.xml app/src/main/res/values-de/strings.xml app/src/main/res/values-ar/strings.xml
git commit -m "Etap 2 (Zeynep - Adım 4): Gelişmiş Zekat, Fitre ve Fidye hesaplayıcı eklendi"
git push origin main
```

---

## 7. Çoklu Dil Metinleri (4 Dil)

Her `strings.xml` dosyasının **en altına** (`</resources>` öncesi) `<!-- Zeynep Etap 2 -->` bloğu altında ekle:

### `values/strings.xml` (Türkçe)
```xml
    <!-- Zeynep Etap 2 -->
    <string name="qibla_mode_compass">Pusula</string>
    <string name="qibla_mode_map">Harita</string>
    <string name="qibla_recenter_map">Konumuma Odaklan</string>
    <string name="qibla_map_hint">Bulunduğunuz binayı yaklaştırıp altın kıble çizgisinin yönüne doğru dönün.</string>
    <string name="qibla_user_marker">Konumunuz</string>
    <string name="qibla_kaaba_marker">Kabe (Mekke)</string>
    <string name="mosques_title">Yakınımdaki Camiler</string>
    <string name="mosques_radius_info">3 km yarıçapındaki camiler mesafeye göre listelenir.</string>
    <string name="mosques_open_all_maps">Google Haritalar\'da Gör</string>
    <string name="mosques_load_error">Yakındaki camiler yüklenemedi. Google Haritalar\'ı kullanabilirsiniz.</string>
    <string name="mosques_empty">Yakında kayıtlı cami bulunamadı.</string>
    <string name="mosque_default_name">Cami</string>
    <string name="mosques_walk_format">Tahmini ~%d dk yürüme</string>
    <string name="guide_tab_prayers">Namaz Rehberi</string>
    <string name="guide_tab_abdest">Abdest &amp; Temizlik</string>
    <string name="guide_tab_special">Özel Namazlar</string>
    <string name="zekat_tab_zekat">Zekat</string>
    <string name="zekat_tab_fitre">Fitre &amp; Fidye</string>
    <string name="zekat_forex_hint">Döviz Karşılığı (TL)</string>
    <string name="zekat_silver_hint">Gümüş (Gram)</string>
    <string name="silver_price_per_gram">Gram Gümüş (TL)</string>
    <string name="zekat_trade_goods_hint">Ticari Mal / Hisse (TL)</string>
    <string name="zekat_debts_hint">Düşülecek Borçlar (TL)</string>
    <string name="zekat_result_initial">Hesaplamak için bilgileri girip butona dokunun.</string>
    <string name="zekat_detailed_result_eligible">Net Varlık: %.2f TL\nNisap Sınırı: %.2f TL\nVerilecek Zekat (%%2.5): %.2f TL</string>
    <string name="zekat_detailed_result_below">Net Varlık: %.2f TL\nVarlığınız Nisap sınırının (%.2f TL) altındadır. Zekat düşmez.</string>
    <string name="fitre_person_count_hint">Kişi Sayısı</string>
    <string name="fitre_days_hint">Gün Sayısı (Fitre için 1)</string>
    <string name="fitre_amount_hint">Kişi Başı Günlük Tutar (TL)</string>
    <string name="fitre_result_format">Toplam Fitre / Fidye: %.2f TL</string>
```

### `values-en/strings.xml` (İngilizce)
```xml
    <!-- Zeynep Etap 2 -->
    <string name="qibla_mode_compass">Compass</string>
    <string name="qibla_mode_map">Map</string>
    <string name="qibla_recenter_map">Center on Location</string>
    <string name="qibla_map_hint">Zoom into your building and face along the gold Qibla line.</string>
    <string name="qibla_user_marker">Your Location</string>
    <string name="qibla_kaaba_marker">Kaaba (Makkah)</string>
    <string name="mosques_title">Nearby Mosques</string>
    <string name="mosques_radius_info">Mosques within 3 km sorted by distance.</string>
    <string name="mosques_open_all_maps">View on Google Maps</string>
    <string name="mosques_load_error">Could not load nearby mosques. You can open Google Maps.</string>
    <string name="mosques_empty">No mosques found nearby.</string>
    <string name="mosque_default_name">Mosque</string>
    <string name="mosques_walk_format">Approx. ~%d min walk</string>
    <string name="guide_tab_prayers">Prayer Guide</string>
    <string name="guide_tab_abdest">Wudu &amp; Purity</string>
    <string name="guide_tab_special">Special Prayers</string>
    <string name="zekat_tab_zekat">Zakat</string>
    <string name="zekat_tab_fitre">Fitr &amp; Fidyah</string>
    <string name="zekat_forex_hint">Foreign Currency (TL)</string>
    <string name="zekat_silver_hint">Silver (Grams)</string>
    <string name="silver_price_per_gram">Silver Price/g (TL)</string>
    <string name="zekat_trade_goods_hint">Trade Goods / Stocks (TL)</string>
    <string name="zekat_debts_hint">Deductible Debts (TL)</string>
    <string name="zekat_result_initial">Enter your values and tap Calculate.</string>
    <string name="zekat_detailed_result_eligible">Net Wealth: %.2f TL\nNisab Threshold: %.2f TL\nZakat Due (2.5%%): %.2f TL</string>
    <string name="zekat_detailed_result_below">Net Wealth: %.2f TL\nYour net wealth is below Nisab (%.2f TL). No Zakat due.</string>
    <string name="fitre_person_count_hint">Number of People</string>
    <string name="fitre_days_hint">Number of Days (1 for Fitr)</string>
    <string name="fitre_amount_hint">Daily Amount per Person (TL)</string>
    <string name="fitre_result_format">Total Fitr / Fidyah: %.2f TL</string>
```

### `values-de/strings.xml` (Almanca)
```xml
    <!-- Zeynep Etap 2 -->
    <string name="qibla_mode_compass">Kompass</string>
    <string name="qibla_mode_map">Karte</string>
    <string name="qibla_recenter_map">Standort zentrieren</string>
    <string name="qibla_map_hint">Zoomen Sie auf Ihr Gebäude und richten Sie sich nach der goldenen Qibla-Linie aus.</string>
    <string name="qibla_user_marker">Ihr Standort</string>
    <string name="qibla_kaaba_marker">Kaaba (Mekka)</string>
    <string name="mosques_title">Moscheen in der Nähe</string>
    <string name="mosques_radius_info">Moscheen im Umkreis von 3 km nach Entfernung sortiert.</string>
    <string name="mosques_open_all_maps">Auf Google Maps ansehen</string>
    <string name="mosques_load_error">Moscheen konnten nicht geladen werden. Nutzen Sie Google Maps.</string>
    <string name="mosques_empty">Keine Moscheen in der Nähe gefunden.</string>
    <string name="mosque_default_name">Moschee</string>
    <string name="mosques_walk_format">Ca. ~%d Min. zu Fuß</string>
    <string name="guide_tab_prayers">Gebetsführer</string>
    <string name="guide_tab_abdest">Wudu &amp; Reinheit</string>
    <string name="guide_tab_special">Besondere Gebete</string>
    <string name="zekat_tab_zekat">Zakat</string>
    <string name="zekat_tab_fitre">Fitr &amp; Fidyah</string>
    <string name="zekat_forex_hint">Fremdwährung (TL)</string>
    <string name="zekat_silver_hint">Silber (Gramm)</string>
    <string name="silver_price_per_gram">Silberpreis/g (TL)</string>
    <string name="zekat_trade_goods_hint">Handelswaren / Aktien (TL)</string>
    <string name="zekat_debts_hint">Abzugsfähige Schulden (TL)</string>
    <string name="zekat_result_initial">Werte eingeben und auf Berechnen tippen.</string>
    <string name="zekat_detailed_result_eligible">Nettovermögen: %.2f TL\nNisab-Grenze: %.2f TL\nFällige Zakat (2,5%%): %.2f TL</string>
    <string name="zekat_detailed_result_below">Nettovermögen: %.2f TL\nIhr Vermögen liegt unter dem Nisab (%.2f TL). Keine Zakat fällig.</string>
    <string name="fitre_person_count_hint">Anzahl Personen</string>
    <string name="fitre_days_hint">Anzahl Tage (1 für Fitr)</string>
    <string name="fitre_amount_hint">Tagesbetrag pro Person (TL)</string>
    <string name="fitre_result_format">Gesamt Fitr / Fidyah: %.2f TL</string>
```

### `values-ar/strings.xml` (Arapça)
```xml
    <!-- Zeynep Etap 2 -->
    <string name="qibla_mode_compass">البوصلة</string>
    <string name="qibla_mode_map">الخريطة</string>
    <string name="qibla_recenter_map">توسيط الموقع</string>
    <string name="qibla_map_hint">كبّر الخريطة على مبناك واتجه نحو خط القبلة الذهبي.</string>
    <string name="qibla_user_marker">موقعك</string>
    <string name="qibla_kaaba_marker">الكعبة المشرفة (مكة)</string>
    <string name="mosques_title">المساجد القريبة</string>
    <string name="mosques_radius_info">المساجد ضمن نطاق ٣ كم مرتبة حسب المسافة.</string>
    <string name="mosques_open_all_maps">عرض على خرائط Google</string>
    <string name="mosques_load_error">تعذر تحميل المساجد القريبة. يمكنك فتح خرائط Google.</string>
    <string name="mosques_empty">لم يتم العثور على مساجد قريبة.</string>
    <string name="mosque_default_name">مسجد</string>
    <string name="mosques_walk_format">حوالي ~%d دقيقة مشياً</string>
    <string name="guide_tab_prayers">دليل الصلاة</string>
    <string name="guide_tab_abdest">الوضوء والطهارة</string>
    <string name="guide_tab_special">صلوات خاصة</string>
    <string name="zekat_tab_zekat">الزكاة</string>
    <string name="zekat_tab_fitre">زكاة الفطر والفدية</string>
    <string name="zekat_forex_hint">العملات الأجنبية (TL)</string>
    <string name="zekat_silver_hint">الفضة (غرام)</string>
    <string name="silver_price_per_gram">سعر غرام الفضة (TL)</string>
    <string name="zekat_trade_goods_hint">عروض التجارة / الأسهم (TL)</string>
    <string name="zekat_debts_hint">الديون المستحقة للخصم (TL)</string>
    <string name="zekat_result_initial">أدخل القيم ثم اضغط على احسب.</string>
    <string name="zekat_detailed_result_eligible">صافي الثروة: %.2f TL\nحد النصاب: %.2f TL\nالزكاة الواجبة (٢٫٥%%): %.2f TL</string>
    <string name="zekat_detailed_result_below">صافي الثروة: %.2f TL\nثروتك أقل من النصاب (%.2f TL). لا تجب الزكاة.</string>
    <string name="fitre_person_count_hint">عدد الأشخاص</string>
    <string name="fitre_days_hint">عدد الأيام (١ لزكاة الفطر)</string>
    <string name="fitre_amount_hint">المبلغ اليومي للشخص (TL)</string>
    <string name="fitre_result_format">إجمالي الفطر / الفدية: %.2f TL</string>
```

---

## 8. Birim Testleri & Teslim Kontrol Listesi

`app/src/test/java/com/korkutsoftware/hilalim/AppCalculatorsTest.java` içine ekle:

```java
    @Test
    public void detailedZekat_subtractsDebtsBeforeNisapCheck() {
        // Gross = 200,000 + 50*3000 (150,000) = 350,000; Debts = 120,000 -> Net = 230,000 < 240,540
        AppCalculators.DetailedZekatResult below = AppCalculators.calculateDetailedZekat(
                200000, 0, 50, 3000, 0, 38, 0, 120000);
        assertFalse(below.isEligible);
        assertEquals(0.0, below.zekatAmount, 0.01);

        // Net = 400,000 >= 240,540 -> Zekat = 10,000
        AppCalculators.DetailedZekatResult eligible = AppCalculators.calculateDetailedZekat(
                250000, 50000, 50, 3000, 0, 38, 50000, 100000);
        assertTrue(eligible.isEligible);
        assertEquals(400000.0, eligible.netWealth, 0.01);
        assertEquals(10000.0, eligible.zekatAmount, 0.01);
    }

    @Test
    public void fitreFidye_multipliesPersonsDaysAndAmount() {
        assertEquals(720.0, AppCalculators.calculateFitreFidye(4, 1, 180.0), 0.01);
        assertEquals(0.0, AppCalculators.calculateFitreFidye(0, 5, 180.0), 0.01);
    }

    @Test
    public void distanceMeters_andWalkingTime_areReasonable() {
        double dist = AppCalculators.calculateDistanceMeters(41.0082, 28.9784, 41.0160, 28.9640);
        assertTrue(dist > 1200.0 && dist < 1700.0);
        assertTrue(AppCalculators.estimateWalkingMinutes(400.0) == 5);
        assertTrue(AppCalculators.estimateWalkingMinutes(20.0) == 1);
    }
```

### 8.1 VS Code Terminal — Etap 5 (Birim Testleri & Final Push)
```powershell
./gradlew.bat testDebugUnitTest assembleDebug --no-daemon
git pull --rebase origin main
git add app/src/test/java/com/korkutsoftware/hilalim/AppCalculatorsTest.java
git commit -m "Etap 2 (Zeynep - Adım 5): Zekat, Fitre/Fidye ve mesafe birim testleri eklendi"
git push origin main
```

### Teslim Öncesi Kontrol Listesi
- [ ] `./gradlew.bat testDebugUnitTest assembleDebug --no-daemon` hatasız geçti.
- [ ] `KibleFragment` hem Pusula hem Harita modunda karanlık/aydınlık temada test edildi.
- [ ] `YakinCamilerActivity` internet yokken düzgün hata + Haritalar yedek butonunu gösterdi.
- [ ] `NamazRehberiActivity` içinde 3 sekme (`Namaz Rehberi`, `Abdest & Temizlik`, `Özel Namazlar`) açılıyor.
- [ ] `ZekatCalculatorActivity` borç düşme ve Fitre/Fidye hesabını doğru yapıyor.
- [ ] `git pull --rebase origin main` sonrası `git push origin main` temiz tamamlandı.
