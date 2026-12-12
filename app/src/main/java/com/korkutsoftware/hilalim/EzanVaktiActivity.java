package com.korkutsoftware.hilalim;

import android.content.BroadcastReceiver;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.SharedPreferences;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.view.WindowManager;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;

import com.google.android.material.button.MaterialButton;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import com.korkutsoftware.hilalim.data.db.AppDatabase;
import com.korkutsoftware.hilalim.data.db.QuranDao;
import com.korkutsoftware.hilalim.data.db.QuranVerseEntity;
import com.korkutsoftware.hilalim.util.QuranImportHelper;
import com.korkutsoftware.hilalim.util.ShareCardHelper;

import java.io.InputStream;
import java.lang.reflect.Type;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class EzanVaktiActivity extends BaseActivity {

    private static final int[] CURATED_SURAH_IDS = {1, 93, 94, 95, 97, 103, 108, 109, 110, 112, 113, 114};

    private TextView txtPrayerTitle, txtMeta, txtStatus;
    private TextView txtSurahHeaderName, txtSurahArabic, txtSurahTranslation, txtSurahInfo;
    private TextView txtHadithTopic, txtHadithText, txtHadithSource;
    private MaterialButton btnToggleEzan;

    private String prayerKey = "dhuhr";
    private String prayerName = "";
    private String prayerTime = "";

    private int currentSurahId = 1;
    private String currentSurahRawName = "";
    private String currentSurahTitle = "";
    private String currentSurahArabic = "";
    private String currentSurahTranslation = "";

    private final List<HadithItem> hadithPool = new ArrayList<>();
    private HadithItem currentHadith;
    private final Random random = new Random();
    private final ExecutorService executor = Executors.newSingleThreadExecutor();
    private final Handler mainHandler = new Handler(Looper.getMainLooper());

    public static class HadithItem {
        public int id;
        public String konu;
        public String text;
        public String source;
    }

    private static class SurahMeta {
        int id;
        String name;
        String name_ar;
        String desc;
    }

    private final BroadcastReceiver ezanStateReceiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            if (intent != null && EzanPlayerService.ACTION_EZAN_STATE_CHANGED.equals(intent.getAction())) {
                updateEzanButtonState();
            }
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        enableLockScreenDisplay();
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_ezan_vakti);
        applySystemBarInsets(findViewById(android.R.id.content));

        initViews();
        readIntentExtras(getIntent());
        bindHeaderInfo();
        updateEzanButtonState();

        currentSurahId = pickInitialSurahForPrayer(prayerKey);
        loadSurahContent(currentSurahId);
        loadHadithsFromAssets();
    }

    @Override
    protected void onNewIntent(@NonNull Intent intent) {
        super.onNewIntent(intent);
        setIntent(intent);
        readIntentExtras(intent);
        bindHeaderInfo();
        updateEzanButtonState();
    }

    @SuppressWarnings("deprecation")
    private void enableLockScreenDisplay() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O_MR1) {
            setShowWhenLocked(true);
            setTurnScreenOn(true);
        } else {
            getWindow().addFlags(
                    WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED
                            | WindowManager.LayoutParams.FLAG_TURN_SCREEN_ON
            );
        }
    }

    private void initViews() {
        txtPrayerTitle = findViewById(R.id.txt_ezan_prayer_title);
        txtMeta = findViewById(R.id.txt_ezan_meta);
        txtStatus = findViewById(R.id.txt_ezan_status);
        btnToggleEzan = findViewById(R.id.btn_toggle_ezan);

        txtSurahHeaderName = findViewById(R.id.txt_surah_header_name);
        txtSurahArabic = findViewById(R.id.txt_surah_arabic);
        txtSurahTranslation = findViewById(R.id.txt_surah_translation);
        txtSurahInfo = findViewById(R.id.txt_surah_info);

        txtHadithTopic = findViewById(R.id.txt_hadith_topic);
        txtHadithText = findViewById(R.id.txt_hadith_text);
        txtHadithSource = findViewById(R.id.txt_hadith_source);

        btnToggleEzan.setOnClickListener(v -> toggleEzanPlayback());
        findViewById(R.id.btn_close_ezan_screen).setOnClickListener(v -> openDashboardAndFinish());
        findViewById(R.id.btn_go_dashboard).setOnClickListener(v -> openDashboardAndFinish());

        findViewById(R.id.btn_refresh_surah).setOnClickListener(v -> {
            int nextIdx = random.nextInt(CURATED_SURAH_IDS.length);
            if (CURATED_SURAH_IDS.length > 1 && CURATED_SURAH_IDS[nextIdx] == currentSurahId) {
                nextIdx = (nextIdx + 1) % CURATED_SURAH_IDS.length;
            }
            currentSurahId = CURATED_SURAH_IDS[nextIdx];
            loadSurahContent(currentSurahId);
        });

        findViewById(R.id.btn_share_surah).setOnClickListener(v -> {
            if (currentSurahTranslation.isEmpty()) return;
            ShareCardHelper.showShareOptionsDialog(
                    this,
                    currentSurahTitle,
                    currentSurahArabic,
                    currentSurahTranslation,
                    getString(R.string.ezan_vakti_surah_title)
            );
        });

        findViewById(R.id.btn_open_surah_detail).setOnClickListener(v -> {
            Intent intent = new Intent(this, SurahDetailActivity.class);
            intent.putExtra("surah_id", currentSurahId);
            intent.putExtra("surah_name", currentSurahRawName.isEmpty() ? currentSurahTitle : currentSurahRawName);
            startActivity(intent);
        });

        findViewById(R.id.btn_refresh_hadith).setOnClickListener(v -> showRandomHadith());
        findViewById(R.id.btn_copy_hadith).setOnClickListener(v -> copyHadith());
        findViewById(R.id.btn_share_hadith).setOnClickListener(v -> shareHadith());
    }

    private void readIntentExtras(Intent intent) {
        String k = intent != null ? intent.getStringExtra(EzanPlayerService.EXTRA_PRAYER_KEY) : null;
        String n = intent != null ? intent.getStringExtra(EzanPlayerService.EXTRA_PRAYER_NAME) : null;
        String t = intent != null ? intent.getStringExtra(EzanPlayerService.EXTRA_PRAYER_TIME) : null;

        if (k != null && !k.isEmpty()) {
            prayerKey = k;
        } else if (EzanPlayerService.isPlaying()) {
            prayerKey = EzanPlayerService.getCurrentPrayerKey();
        }

        if (n != null && !n.isEmpty()) {
            prayerName = n;
        } else if (EzanPlayerService.isPlaying() && !EzanPlayerService.getCurrentPrayerName().isEmpty()) {
            prayerName = EzanPlayerService.getCurrentPrayerName();
        } else {
            prayerName = resolvePrayerNameFromKey(prayerKey);
        }

        if (t != null && !t.isEmpty()) {
            prayerTime = t;
        } else if (EzanPlayerService.isPlaying()) {
            prayerTime = EzanPlayerService.getCurrentPrayerTime();
        }
    }

    private String resolvePrayerNameFromKey(String key) {
        switch (key) {
            case "fajr": return getString(R.string.imsak);
            case "sunrise": return getString(R.string.gunes);
            case "asr": return getString(R.string.ikindi);
            case "maghrib": return getString(R.string.aksam);
            case "isha": return getString(R.string.yatsi);
            default: return getString(R.string.ogle);
        }
    }

    private void bindHeaderInfo() {
        txtPrayerTitle.setText(getString(R.string.ezan_vakti_title_format, prayerName));
        SharedPreferences prefs = getSharedPreferences("hilalim_prefs", MODE_PRIVATE);
        String city = prefs.getString("last_city", null);
        String district = prefs.getString("last_district", null);
        String loc = (city != null && district != null) ? city + ", " + district : getString(R.string.app_name);

        String meta = prayerTime.isEmpty() ? loc : (prayerTime + " • " + loc);
        txtMeta.setText(meta);
    }

    private void toggleEzanPlayback() {
        if (EzanPlayerService.isPlaying()) {
            Intent stopIntent = new Intent(this, EzanPlayerService.class);
            stopIntent.setAction(EzanPlayerService.ACTION_STOP_EZAN);
            startService(stopIntent);
        } else {
            Intent playIntent = new Intent(this, EzanPlayerService.class);
            playIntent.setAction(EzanPlayerService.ACTION_PLAY_EZAN);
            playIntent.putExtra(EzanPlayerService.EXTRA_PRAYER_KEY, prayerKey);
            playIntent.putExtra(EzanPlayerService.EXTRA_PRAYER_NAME, prayerName);
            playIntent.putExtra(EzanPlayerService.EXTRA_PRAYER_TIME, prayerTime);
            ContextCompat.startForegroundService(this, playIntent);
        }
        btnToggleEzan.postDelayed(this::updateEzanButtonState, 150);
    }

    private void updateEzanButtonState() {
        if ("sunrise".equals(prayerKey) && !EzanPlayerService.isPlaying()) {
            txtStatus.setVisibility(View.GONE);
            btnToggleEzan.setVisibility(View.GONE);
            return;
        }
        txtStatus.setVisibility(View.VISIBLE);
        btnToggleEzan.setVisibility(View.VISIBLE);

        boolean playing = EzanPlayerService.isPlaying();
        if (playing) {
            txtStatus.setText(R.string.ezan_vakti_status_playing);
            btnToggleEzan.setText(R.string.ezan_stop_btn);
            btnToggleEzan.setIconResource(R.drawable.ic_stop);
            btnToggleEzan.setBackgroundTintList(ContextCompat.getColorStateList(this, R.color.md_theme_light_error));
            btnToggleEzan.setTextColor(ContextCompat.getColor(this, R.color.white));
            btnToggleEzan.setIconTintResource(R.color.white);
        } else {
            txtStatus.setText(R.string.ezan_vakti_status_stopped);
            btnToggleEzan.setText(R.string.ezan_replay_btn);
            btnToggleEzan.setIconResource(R.drawable.ic_volume_up);
            btnToggleEzan.setBackgroundTintList(ContextCompat.getColorStateList(this, R.color.gold));
            btnToggleEzan.setTextColor(ContextCompat.getColor(this, R.color.deep_charcoal));
            btnToggleEzan.setIconTintResource(R.color.deep_charcoal);
        }
    }

    private int pickInitialSurahForPrayer(String key) {
        switch (key) {
            case "fajr": return 1;
            case "dhuhr": return 94;
            case "asr": return 103;
            case "maghrib": return 97;
            case "isha": return 112;
            default: return 1;
        }
    }

    private void loadSurahContent(int surahId) {
        Context appCtx = getApplicationContext();
        executor.execute(() -> {
            SurahMeta selectedMeta = null;
            try (InputStream is = appCtx.getAssets().open("surahs.json")) {
                byte[] buffer = new byte[is.available()];
                int offset = 0;
                while (offset < buffer.length) {
                    int read = is.read(buffer, offset, buffer.length - offset);
                    if (read == -1) break;
                    offset += read;
                }
                String json = new String(buffer, 0, offset, StandardCharsets.UTF_8);
                Type listType = new TypeToken<List<SurahMeta>>() {}.getType();
                List<SurahMeta> metas = new Gson().fromJson(json, listType);
                if (metas != null) {
                    for (SurahMeta m : metas) {
                        if (m.id == surahId) {
                            selectedMeta = m;
                            break;
                        }
                    }
                }
            } catch (Exception ignored) {
            }

            QuranImportHelper.importBlocking(appCtx);
            QuranDao dao = AppDatabase.getInstance(appCtx).quranDao();
            List<QuranVerseEntity> verses = dao.getVersesBySurah(surahId);

            StringBuilder arBuilder = new StringBuilder();
            StringBuilder trBuilder = new StringBuilder();
            int limit = Math.min(verses != null ? verses.size() : 0, 5);
            for (int i = 0; i < limit; i++) {
                QuranVerseEntity v = verses.get(i);
                if (i > 0) {
                    arBuilder.append("  ۝  ");
                    trBuilder.append("\n");
                }
                arBuilder.append(v.arText);
                trBuilder.append(v.verseId).append(". ").append(v.trText);
            }

            SurahMeta finalMeta = selectedMeta;
            mainHandler.post(() -> {
                if (isFinishing() || isDestroyed()) return;
                currentSurahRawName = finalMeta != null ? finalMeta.name : "";
                currentSurahTitle = finalMeta != null
                        ? getString(R.string.ezan_vakti_surah_suffix, finalMeta.name)
                        : ("Sure #" + surahId);
                currentSurahArabic = arBuilder.toString();
                currentSurahTranslation = trBuilder.toString();

                txtSurahHeaderName.setText(currentSurahTitle);
                txtSurahArabic.setText(currentSurahArabic);
                txtSurahTranslation.setText(currentSurahTranslation);
                if (finalMeta != null) {
                    txtSurahInfo.setText(finalMeta.name_ar + " • " + finalMeta.desc);
                } else {
                    txtSurahInfo.setText("");
                }
            });
        });
    }

    private void loadHadithsFromAssets() {
        Context appCtx = getApplicationContext();
        executor.execute(() -> {
            List<HadithItem> loaded = new ArrayList<>();
            try (InputStream is = appCtx.getAssets().open("hadisler.json")) {
                byte[] buffer = new byte[is.available()];
                int offset = 0;
                while (offset < buffer.length) {
                    int read = is.read(buffer, offset, buffer.length - offset);
                    if (read == -1) break;
                    offset += read;
                }
                String json = new String(buffer, 0, offset, StandardCharsets.UTF_8);
                Type listType = new TypeToken<List<HadithItem>>() {}.getType();
                List<HadithItem> parsed = new Gson().fromJson(json, listType);
                if (parsed != null) loaded.addAll(parsed);
            } catch (Exception ignored) {
            }

            mainHandler.post(() -> {
                if (isFinishing() || isDestroyed() || loaded.isEmpty()) return;
                hadithPool.clear();
                hadithPool.addAll(loaded);
                showRandomHadith();
            });
        });
    }

    private void showRandomHadith() {
        if (hadithPool.isEmpty()) return;
        int nextIdx = random.nextInt(hadithPool.size());
        if (hadithPool.size() > 1 && currentHadith != null && hadithPool.get(nextIdx).id == currentHadith.id) {
            nextIdx = (nextIdx + 1) % hadithPool.size();
        }
        currentHadith = hadithPool.get(nextIdx);
        txtHadithTopic.setText(currentHadith.konu);
        txtHadithText.setText(currentHadith.text);
        txtHadithSource.setText(currentHadith.source);
    }

    private void copyHadith() {
        if (currentHadith == null) return;
        ClipboardManager cb = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
        if (cb == null) return;
        String text = currentHadith.text + "\n(" + currentHadith.source + ")";
        cb.setPrimaryClip(ClipData.newPlainText(getString(R.string.ezan_vakti_hadith_title), text));
        Toast.makeText(this, R.string.ezan_vakti_hadith_copied, Toast.LENGTH_SHORT).show();
    }

    private void shareHadith() {
        if (currentHadith == null) return;
        ShareCardHelper.showShareOptionsDialog(
                this,
                getString(R.string.ezan_vakti_hadith_title) + " • " + currentHadith.konu,
                null,
                currentHadith.text,
                currentHadith.source
        );
    }

    private void openDashboardAndFinish() {
        Intent intent = new Intent(this, Dashboard.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
        startActivity(intent);
        finish();
    }

    @Override
    protected void onStart() {
        super.onStart();
        IntentFilter filter = new IntentFilter(EzanPlayerService.ACTION_EZAN_STATE_CHANGED);
        ContextCompat.registerReceiver(this, ezanStateReceiver, filter, ContextCompat.RECEIVER_NOT_EXPORTED);
        updateEzanButtonState();
    }

    @Override
    protected void onStop() {
        super.onStop();
        try {
            unregisterReceiver(ezanStateReceiver);
        } catch (IllegalArgumentException ignored) {
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        executor.shutdownNow();
    }
}
