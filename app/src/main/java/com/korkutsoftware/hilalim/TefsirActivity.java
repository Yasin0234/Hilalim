package com.korkutsoftware.hilalim;

import android.content.Intent;
import android.graphics.Color;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.TypedValue;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AlertDialog;
import androidx.core.widget.NestedScrollView;

import com.google.android.material.card.MaterialCardView;
import com.korkutsoftware.hilalim.util.LibraryRepository;
import com.korkutsoftware.hilalim.util.QuranPrefsHelper;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * 114 Sure için Elmalılı Hamdi Yazır Tefsirini çevrimdışı önbellek desteğiyle sunan
 * ve Diyanet Kur'an Yolu kaynağına hızlı geçiş sağlayan tefsir okuyucu ekranı.
 */
public class TefsirActivity extends BaseActivity {

    public static final String EXTRA_SURAH_ID = "extra_tefsir_surah_id";

    private final List<LibraryRepository.SurahMeta> surahs = new ArrayList<>();
    private final ExecutorService executor = Executors.newSingleThreadExecutor();
    private final Handler mainHandler = new Handler(Looper.getMainLooper());

    private View rootView, errorLayout;
    private NestedScrollView scrollView;
    private MaterialCardView cardPage;
    private ProgressBar progressBar;
    private TextView txtSurah, txtBody, txtIndicator;
    private View btnPrev, btnNext;

    private int currentSurahId = 1;
    private int paperMode = 0;
    private int fontLevel = 1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_tefsir);
        rootView = findViewById(R.id.tefsir_root);
        applySystemBarInsets(rootView);

        paperMode = QuranPrefsHelper.getMushafPaperMode(this);
        fontLevel = QuranPrefsHelper.getMushafFontLevel(this);

        int extraSurah = getIntent().getIntExtra(EXTRA_SURAH_ID, -1);
        currentSurahId = extraSurah > 0
                ? Math.min(114, extraSurah)
                : QuranPrefsHelper.getLastTefsirSurah(this);

        surahs.addAll(LibraryRepository.getSurahMetaList(this));

        scrollView = findViewById(R.id.scroll_tefsir);
        cardPage = findViewById(R.id.card_tefsir_page);
        progressBar = findViewById(R.id.progress_tefsir);
        errorLayout = findViewById(R.id.layout_tefsir_error);
        txtSurah = findViewById(R.id.txt_tefsir_surah);
        txtBody = findViewById(R.id.txt_tefsir_body);
        txtIndicator = findViewById(R.id.txt_tefsir_indicator);
        btnPrev = findViewById(R.id.btn_prev_surah);
        btnNext = findViewById(R.id.btn_next_surah);

        findViewById(R.id.btn_back).setOnClickListener(v -> finish());
        findViewById(R.id.btn_tefsir_surah_select).setOnClickListener(v -> showSurahPicker());
        findViewById(R.id.btn_tefsir_font).setOnClickListener(v -> showFontDialog());
        findViewById(R.id.btn_tefsir_theme).setOnClickListener(v -> cycleTheme());
        findViewById(R.id.btn_tefsir_diyanet).setOnClickListener(v -> openOnDiyanet());
        findViewById(R.id.btn_tefsir_retry).setOnClickListener(v -> loadSurahTefsir(currentSurahId));

        btnPrev.setOnClickListener(v -> {
            if (currentSurahId > 1) {
                loadSurahTefsir(currentSurahId - 1);
            }
        });
        btnNext.setOnClickListener(v -> {
            if (currentSurahId < 114) {
                loadSurahTefsir(currentSurahId + 1);
            }
        });

        applyThemeAndFont();
        loadSurahTefsir(currentSurahId);
    }

    @Override
    protected void onDestroy() {
        executor.shutdown();
        super.onDestroy();
    }

    private void loadSurahTefsir(int surahId) {
        currentSurahId = Math.max(1, Math.min(114, surahId));
        QuranPrefsHelper.saveLastTefsirSurah(this, currentSurahId);

        String surahName = getSurahName(currentSurahId);
        txtSurah.setText(surahName);
        txtIndicator.setText(String.format(Locale.getDefault(), "%s  •  %d / 114", surahName, currentSurahId));
        btnPrev.setEnabled(currentSurahId > 1);
        btnPrev.setAlpha(currentSurahId > 1 ? 1f : 0.35f);
        btnNext.setEnabled(currentSurahId < 114);
        btnNext.setAlpha(currentSurahId < 114 ? 1f : 0.35f);

        progressBar.setVisibility(View.VISIBLE);
        errorLayout.setVisibility(View.GONE);
        txtBody.setVisibility(View.GONE);
        scrollView.scrollTo(0, 0);

        final int targetId = currentSurahId;
        executor.execute(() -> {
            String text = LibraryRepository.loadTefsirBlocking(getApplicationContext(), targetId);
            mainHandler.post(() -> {
                if (isFinishing() || isDestroyed() || targetId != currentSurahId) {
                    return;
                }
                progressBar.setVisibility(View.GONE);
                if (text != null && !text.isEmpty()) {
                    txtBody.setText(text);
                    txtBody.setVisibility(View.VISIBLE);
                    errorLayout.setVisibility(View.GONE);
                } else {
                    txtBody.setVisibility(View.GONE);
                    errorLayout.setVisibility(View.VISIBLE);
                }
            });
        });
    }

    private String getSurahName(int id) {
        for (LibraryRepository.SurahMeta m : surahs) {
            if (m.id == id) {
                return m.name;
            }
        }
        return getString(R.string.tefsir_title);
    }

    private void showSurahPicker() {
        if (surahs.isEmpty()) return;
        String[] items = new String[surahs.size()];
        int selected = 0;
        for (int i = 0; i < surahs.size(); i++) {
            LibraryRepository.SurahMeta m = surahs.get(i);
            items[i] = m.id + ". " + m.name;
            if (m.id == currentSurahId) {
                selected = i;
            }
        }
        new AlertDialog.Builder(this)
                .setTitle(R.string.mushaf_select_surah)
                .setSingleChoiceItems(items, selected, (dialog, which) -> {
                    loadSurahTefsir(surahs.get(which).id);
                    dialog.dismiss();
                })
                .setNegativeButton(R.string.cancel, null)
                .show();
    }

    private void showFontDialog() {
        String[] labels = {
                getString(R.string.quran_font_small),
                getString(R.string.quran_font_medium),
                getString(R.string.quran_font_large),
                getString(R.string.quran_font_xlarge)
        };
        new AlertDialog.Builder(this)
                .setTitle(R.string.quran_text_settings)
                .setSingleChoiceItems(labels, fontLevel, (dialog, which) -> {
                    fontLevel = which;
                    QuranPrefsHelper.setMushafFontLevel(this, fontLevel);
                    applyThemeAndFont();
                    dialog.dismiss();
                })
                .setNegativeButton(R.string.cancel, null)
                .show();
    }

    private void cycleTheme() {
        paperMode = (paperMode + 1) % 3;
        QuranPrefsHelper.setMushafPaperMode(this, paperMode);
        applyThemeAndFont();
    }

    private void applyThemeAndFont() {
        float sizeSp;
        switch (fontLevel) {
            case 0: sizeSp = 14f; break;
            case 2: sizeSp = 18.5f; break;
            case 3: sizeSp = 21f; break;
            default: sizeSp = 16f; break;
        }
        txtBody.setTextSize(TypedValue.COMPLEX_UNIT_SP, sizeSp);

        if (paperMode == 1) {
            rootView.setBackgroundColor(Color.parseColor("#EAE0C8"));
            cardPage.setCardBackgroundColor(Color.parseColor("#F5ECD8"));
            txtBody.setTextColor(Color.parseColor("#2B2418"));
        } else if (paperMode == 2) {
            rootView.setBackgroundColor(Color.parseColor("#0D1013"));
            cardPage.setCardBackgroundColor(Color.parseColor("#161A1E"));
            txtBody.setTextColor(Color.parseColor("#E6E3DB"));
        } else {
            rootView.setBackgroundColor(Color.parseColor("#F6F7F9"));
            cardPage.setCardBackgroundColor(Color.parseColor("#FFFFFF"));
            txtBody.setTextColor(Color.parseColor("#1C1F21"));
        }
    }

    private void openOnDiyanet() {
        try {
            Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse("https://kuran.diyanet.gov.tr/tefsir"));
            startActivity(intent);
        } catch (Exception e) {
            Toast.makeText(this, R.string.library_load_error, Toast.LENGTH_SHORT).show();
        }
    }
}
