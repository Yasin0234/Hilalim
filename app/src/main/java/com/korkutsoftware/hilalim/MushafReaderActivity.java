package com.korkutsoftware.hilalim;

import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.Typeface;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.SpannableStringBuilder;
import android.text.Spanned;
import android.text.TextPaint;
import android.text.method.LinkMovementMethod;
import android.text.style.BackgroundColorSpan;
import android.text.style.ClickableSpan;
import android.text.style.ForegroundColorSpan;
import android.util.SparseArray;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.SeekBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;
import androidx.viewpager2.widget.ViewPager2;

import com.google.android.material.bottomsheet.BottomSheetDialog;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;
import com.korkutsoftware.hilalim.data.db.AppDatabase;
import com.korkutsoftware.hilalim.data.db.QuranDao;
import com.korkutsoftware.hilalim.data.db.QuranVerseEntity;
import com.korkutsoftware.hilalim.util.LibraryRepository;
import com.korkutsoftware.hilalim.util.MushafPageHelper;
import com.korkutsoftware.hilalim.util.QuranImportHelper;
import com.korkutsoftware.hilalim.util.QuranPrefsHelper;
import com.korkutsoftware.hilalim.util.QuranReciterHelper;
import com.korkutsoftware.hilalim.util.ShareCardHelper;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * 604 sayfalık standart Medine Mushafı düzeninde, canlı metin tabanlı,
 * sağdan sola sayfa çevirmeli ve canlı ses takipli Kur'an-ı Kerim okuyucusu.
 */
public class MushafReaderActivity extends BaseActivity implements QuranAudioService.AudioStateListener {

    public static final String EXTRA_PAGE = "extra_mushaf_page";

    private ViewPager2 vpPages;
    private MushafPagerAdapter adapter;
    private SeekBar seekPage;
    private TextView txtSurahHeader, txtMetaHeader, txtPageIndicator;
    private View rootView;

    private ImageView btnMushafAudio, btnMiniPlayPause;
    private View mushafMiniPlayer;
    private TextView txtMiniTitle, txtMiniReciter, txtMiniRepeat, txtMiniTime;
    private SeekBar seekMiniAudio;

    private final SparseArray<LibraryRepository.SurahMeta> surahMap = new SparseArray<>();
    private final List<LibraryRepository.SurahMeta> surahList = new ArrayList<>();
    private final ExecutorService executor = Executors.newSingleThreadExecutor();
    private final Handler mainHandler = new Handler(Looper.getMainLooper());

    private int currentPage = 1;
    private int paperMode = 0; // 0: Krem, 1: Sepya, 2: Gece
    private int fontLevel = 1; // 0..3
    private boolean userSeeking = false;
    private boolean userSeekingAudio = false;
    private int playingSurahId = -1;
    private int playingVerseId = -1;
    private String lastFollowedAudioKey = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_mushaf_reader);
        rootView = findViewById(R.id.mushaf_root);
        applySystemBarInsets(rootView);

        paperMode = QuranPrefsHelper.getMushafPaperMode(this);
        fontLevel = QuranPrefsHelper.getMushafFontLevel(this);

        int requestedPage = getIntent().getIntExtra(EXTRA_PAGE, -1);
        if (requestedPage > 0) {
            currentPage = Math.min(MushafPageHelper.TOTAL_PAGES, requestedPage);
        } else {
            currentPage = QuranPrefsHelper.getLastMushafPage(this);
        }

        loadSurahMetadata();

        txtSurahHeader = findViewById(R.id.txt_mushaf_surah);
        txtMetaHeader = findViewById(R.id.txt_mushaf_meta);
        txtPageIndicator = findViewById(R.id.txt_page_indicator);
        seekPage = findViewById(R.id.seek_mushaf_page);
        vpPages = findViewById(R.id.vp_mushaf_pages);

        findViewById(R.id.btn_back).setOnClickListener(v -> finish());
        findViewById(R.id.btn_mushaf_jump).setOnClickListener(v -> showJumpDialog());
        btnMushafAudio = findViewById(R.id.btn_mushaf_audio);
        if (btnMushafAudio != null) {
            btnMushafAudio.setOnClickListener(v -> onHeaderAudioClicked());
        }
        findViewById(R.id.btn_mushaf_tefsir).setOnClickListener(v -> openCurrentSurahTefsir());
        findViewById(R.id.btn_mushaf_font).setOnClickListener(v -> showFontDialog());
        findViewById(R.id.btn_mushaf_theme).setOnClickListener(v -> cyclePaperTheme());

        setupMushafMiniPlayer();

        findViewById(R.id.btn_prev_page).setOnClickListener(v -> {
            if (currentPage > 1) {
                vpPages.setCurrentItem(currentPage - 2, true);
            }
        });
        findViewById(R.id.btn_next_page).setOnClickListener(v -> {
            if (currentPage < MushafPageHelper.TOTAL_PAGES) {
                vpPages.setCurrentItem(currentPage, true);
            }
        });

        adapter = new MushafPagerAdapter();
        vpPages.setAdapter(adapter);
        vpPages.setOffscreenPageLimit(1);
        vpPages.setPageTransformer((page, position) -> {
            float absPos = Math.abs(position);
            page.setAlpha(1f - Math.min(0.28f, absPos * 0.28f));
            float scale = 1f - Math.min(0.04f, absPos * 0.04f);
            page.setScaleX(scale);
            page.setScaleY(scale);
        });

        vpPages.registerOnPageChangeCallback(new ViewPager2.OnPageChangeCallback() {
            @Override
            public void onPageSelected(int position) {
                super.onPageSelected(position);
                onPageChanged(position + 1);
            }
        });

        seekPage.setMax(MushafPageHelper.TOTAL_PAGES - 1);
        seekPage.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                if (fromUser) {
                    int target = progress + 1;
                    txtPageIndicator.setText(getString(R.string.mushaf_page_indicator_format, target, MushafPageHelper.TOTAL_PAGES));
                }
            }

            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {
                userSeeking = true;
            }

            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {
                userSeeking = false;
                vpPages.setCurrentItem(seekBar.getProgress(), false);
            }
        });

        applyRootPaperSurface();
        vpPages.setCurrentItem(currentPage - 1, false);
        onPageChanged(currentPage);
    }

    @Override
    protected void onNewIntent(@NonNull Intent intent) {
        super.onNewIntent(intent);
        setIntent(intent);
        int requestedPage = intent.getIntExtra(EXTRA_PAGE, -1);
        if (requestedPage > 0 && vpPages != null) {
            int clamped = Math.min(MushafPageHelper.TOTAL_PAGES, requestedPage);
            vpPages.setCurrentItem(clamped - 1, true);
        }
    }

    @Override
    protected void onStart() {
        super.onStart();
        QuranAudioService.addListener(this);
        syncAudioInitialState();
    }

    @Override
    protected void onStop() {
        super.onStop();
        QuranAudioService.removeListener(this);
    }

    @Override
    protected void onDestroy() {
        executor.shutdown();
        super.onDestroy();
    }

    private void loadSurahMetadata() {
        List<LibraryRepository.SurahMeta> list = LibraryRepository.getSurahMetaList(this);
        surahList.clear();
        surahList.addAll(list);
        surahMap.clear();
        for (LibraryRepository.SurahMeta meta : list) {
            surahMap.put(meta.id, meta);
        }
    }

    private void onPageChanged(int page) {
        currentPage = Math.max(1, Math.min(MushafPageHelper.TOTAL_PAGES, page));
        QuranPrefsHelper.saveLastMushafPage(this, currentPage);

        if (!userSeeking && seekPage != null) {
            seekPage.setProgress(currentPage - 1);
        }
        if (txtPageIndicator != null) {
            txtPageIndicator.setText(getString(R.string.mushaf_page_indicator_format, currentPage, MushafPageHelper.TOTAL_PAGES));
        }

        MushafPageHelper.PageStart start = MushafPageHelper.getPageStart(this, currentPage);
        LibraryRepository.SurahMeta meta = surahMap.get(start.surah);
        String surahName = meta != null ? meta.name : getString(R.string.quran_main_title);
        int juz = com.korkutsoftware.hilalim.util.JuzHelper.getJuzForVerse(start.surah, start.ayah);

        QuranPrefsHelper.saveLastRead(this, start.surah, surahName, start.ayah);

        if (txtSurahHeader != null) {
            txtSurahHeader.setText(surahName);
        }
        if (txtMetaHeader != null) {
            txtMetaHeader.setText(getString(R.string.mushaf_header_meta_format, juz, currentPage));
        }
    }

    private void cyclePaperTheme() {
        paperMode = (paperMode + 1) % 3;
        QuranPrefsHelper.setMushafPaperMode(this, paperMode);
        applyRootPaperSurface();
        adapter.notifyDataSetChanged();

        int msgRes;
        if (paperMode == 1) {
            msgRes = R.string.mushaf_theme_sepia;
        } else if (paperMode == 2) {
            msgRes = R.string.mushaf_theme_night;
        } else {
            msgRes = R.string.mushaf_theme_cream;
        }
        Toast.makeText(this, msgRes, Toast.LENGTH_SHORT).show();
    }

    private void applyRootPaperSurface() {
        if (rootView == null) return;
        if (paperMode == 1) {
            rootView.setBackgroundColor(Color.parseColor("#EAE0C8"));
        } else if (paperMode == 2) {
            rootView.setBackgroundColor(Color.parseColor("#0D1013"));
        } else {
            rootView.setBackgroundColor(Color.parseColor("#F5F2EA"));
        }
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
                    adapter.notifyDataSetChanged();
                    dialog.dismiss();
                })
                .setNegativeButton(R.string.cancel, null)
                .show();
    }

    private void showJumpDialog() {
        if (surahList.isEmpty()) return;
        String[] items = new String[surahList.size()];
        MushafPageHelper.PageStart currentStart = MushafPageHelper.getPageStart(this, currentPage);
        int selectedIdx = 0;
        for (int i = 0; i < surahList.size(); i++) {
            LibraryRepository.SurahMeta m = surahList.get(i);
            int startPage = MushafPageHelper.getPageForVerse(this, m.id, 1);
            items[i] = String.format(Locale.getDefault(), "%d. %s  (s.%d)", m.id, m.name, startPage);
            if (m.id == currentStart.surah) {
                selectedIdx = i;
            }
        }
        new AlertDialog.Builder(this)
                .setTitle(R.string.mushaf_select_surah)
                .setSingleChoiceItems(items, selectedIdx, (dialog, which) -> {
                    LibraryRepository.SurahMeta chosen = surahList.get(which);
                    int targetPage = MushafPageHelper.getPageForVerse(this, chosen.id, 1);
                    vpPages.setCurrentItem(targetPage - 1, false);
                    dialog.dismiss();
                })
                .setNegativeButton(R.string.cancel, null)
                .show();
    }

    private void openCurrentSurahTefsir() {
        MushafPageHelper.PageStart start = MushafPageHelper.getPageStart(this, currentPage);
        Intent intent = new Intent(this, TefsirActivity.class);
        intent.putExtra(TefsirActivity.EXTRA_SURAH_ID, start.surah);
        startActivity(intent);
    }

    private void showVerseSheet(@NonNull QuranVerseEntity verse) {
        BottomSheetDialog dialog = new BottomSheetDialog(this);
        View sheetView = LayoutInflater.from(this).inflate(R.layout.bottom_sheet_mushaf_verse, null, false);
        dialog.setContentView(sheetView);

        LibraryRepository.SurahMeta meta = surahMap.get(verse.surahId);
        String surahName = meta != null ? meta.name : ("Sure " + verse.surahId);

        TextView txtRef = sheetView.findViewById(R.id.txt_sheet_ref);
        TextView txtAr = sheetView.findViewById(R.id.txt_sheet_ar);
        TextView txtTr = sheetView.findViewById(R.id.txt_sheet_tr);
        ImageView btnBookmark = sheetView.findViewById(R.id.btn_sheet_bookmark);
        ImageView btnShare = sheetView.findViewById(R.id.btn_sheet_share);
        ImageView btnCopy = sheetView.findViewById(R.id.btn_sheet_copy);
        MaterialButton btnListen = sheetView.findViewById(R.id.btn_sheet_listen);
        MaterialButton btnTefsir = sheetView.findViewById(R.id.btn_sheet_tefsir);

        txtRef.setText(getString(R.string.mushaf_verse_ref_format, surahName, verse.verseId));
        txtAr.setText(verse.arText);
        txtTr.setText(verse.trText);

        boolean bookmarked = QuranPrefsHelper.isBookmarked(this, verse.surahId, verse.verseId);
        updateBookmarkTint(btnBookmark, bookmarked);
        btnBookmark.setOnClickListener(v -> {
            boolean nowSaved = QuranPrefsHelper.toggleBookmark(
                    this,
                    new QuranPrefsHelper.Bookmark(verse.surahId, surahName, verse.verseId, verse.arText, verse.trText)
            );
            updateBookmarkTint(btnBookmark, nowSaved);
            Toast.makeText(
                    this,
                    nowSaved ? R.string.quran_bookmark_added : R.string.quran_bookmark_removed,
                    Toast.LENGTH_SHORT
            ).show();
        });

        btnShare.setOnClickListener(v -> ShareCardHelper.showShareOptionsDialog(
                this,
                getString(R.string.quran_main_title),
                verse.arText,
                verse.trText,
                surahName + " (" + verse.surahId + ":" + verse.verseId + ")"
        ));

        btnCopy.setOnClickListener(v -> {
            ClipboardManager cm = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
            if (cm != null) {
                String text = surahName + " (" + verse.surahId + ":" + verse.verseId + ")\n\n"
                        + verse.arText + "\n\n" + verse.trText;
                cm.setPrimaryClip(ClipData.newPlainText(surahName, text));
                Toast.makeText(this, R.string.quran_verse_copied, Toast.LENGTH_SHORT).show();
            }
        });

        boolean isPlayingThis = QuranAudioService.isActive()
                && QuranAudioService.isPlayingNow()
                && QuranAudioService.getCurrentSurahId() == verse.surahId
                && QuranAudioService.getCurrentVerseId() == verse.verseId;
        if (isPlayingThis) {
            btnListen.setText(R.string.mushaf_pause_verse);
            btnListen.setIconResource(R.drawable.ic_pause);
        }

        btnListen.setOnClickListener(v -> {
            if (QuranAudioService.isActive()
                    && QuranAudioService.getCurrentSurahId() == verse.surahId
                    && QuranAudioService.getCurrentVerseId() == verse.verseId) {
                sendAudioAction(QuranAudioService.ACTION_TOGGLE_PLAY_PAUSE);
                dialog.dismiss();
                return;
            }
            playVerseFromMushaf(verse.surahId, verse.verseId);
            dialog.dismiss();
        });

        btnTefsir.setOnClickListener(v -> {
            dialog.dismiss();
            Intent intent = new Intent(this, TefsirActivity.class);
            intent.putExtra(TefsirActivity.EXTRA_SURAH_ID, verse.surahId);
            startActivity(intent);
        });

        dialog.show();
    }

    private void updateBookmarkTint(ImageView icon, boolean active) {
        int color = ContextCompat.getColor(this, active ? R.color.secondary : R.color.text_muted);
        icon.setColorFilter(color);
    }

    private float getMushafArabicSizeSp() {
        switch (fontLevel) {
            case 0: return 20f;
            case 2: return 27f;
            case 3: return 31f;
            default: return 23.5f;
        }
    }

    private static String toArabicIndicDigits(int number) {
        String s = String.valueOf(number);
        StringBuilder sb = new StringBuilder(s.length());
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if (c >= '0' && c <= '9') {
                sb.append((char) ('\u0660' + (c - '0')));
            } else {
                sb.append(c);
            }
        }
        return sb.toString();
    }

    private class MushafPagerAdapter extends RecyclerView.Adapter<MushafPagerAdapter.PageHolder> {

        private final SparseArray<PageHolder> boundHolders = new SparseArray<>();

        @NonNull
        @Override
        public PageHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_mushaf_page, parent, false);
            return new PageHolder(v);
        }

        @Override
        public void onBindViewHolder(@NonNull PageHolder holder, int position) {
            int page = position + 1;
            holder.boundPage = page;
            boundHolders.put(page, holder);
            applyPaperPalette(holder);
            String footerLabel = toArabicIndicDigits(page) + "  •  " + page;
            holder.txtFooter.setText(footerLabel);
            holder.layoutBlocks.removeAllViews();
            holder.textBlocks.clear();

            MushafPageHelper.PageStart start = MushafPageHelper.getPageStart(MushafReaderActivity.this, page);
            LibraryRepository.SurahMeta startMeta = surahMap.get(start.surah);
            holder.txtSurahTop.setText(startMeta != null ? startMeta.name : "");
            int juz = com.korkutsoftware.hilalim.util.JuzHelper.getJuzForVerse(start.surah, start.ayah);
            holder.txtJuzTop.setText(getString(R.string.quran_juz_format, juz));

            executor.execute(() -> {
                Context appCtx = getApplicationContext();
                QuranDao dao = AppDatabase.getInstance(appCtx).quranDao();
                List<QuranVerseEntity> verses = dao.getVersesByPage(page);
                if (verses == null || verses.isEmpty()) {
                    if (dao.getPagedVerseCount() < 6000) {
                        QuranImportHelper.importBlocking(appCtx);
                        verses = dao.getVersesByPage(page);
                    }
                }
                List<QuranVerseEntity> finalVerses = verses != null ? verses : new ArrayList<>();
                mainHandler.post(() -> {
                    if (holder.boundPage != page || isFinishing() || isDestroyed()) {
                        return;
                    }
                    renderPageVerses(holder, finalVerses);
                });
            });
        }

        @Override
        public void onViewRecycled(@NonNull PageHolder holder) {
            if (holder.boundPage > 0 && boundHolders.get(holder.boundPage) == holder) {
                boundHolders.remove(holder.boundPage);
            }
            holder.boundPage = -1;
            holder.textBlocks.clear();
            super.onViewRecycled(holder);
        }

        void refreshHighlights() {
            for (int i = 0; i < boundHolders.size(); i++) {
                PageHolder holder = boundHolders.valueAt(i);
                if (holder != null) {
                    applyLiveAudioHighlight(holder);
                }
            }
        }

        @Override
        public int getItemCount() {
            return MushafPageHelper.TOTAL_PAGES;
        }

        private void applyPaperPalette(PageHolder holder) {
            int bgColor;
            int strokeColor;
            int accentColor;
            if (paperMode == 1) {
                bgColor = Color.parseColor("#F5ECD8");
                strokeColor = Color.parseColor("#77B58D3D");
                accentColor = Color.parseColor("#8A6D1B");
            } else if (paperMode == 2) {
                bgColor = Color.parseColor("#161A1E");
                strokeColor = Color.parseColor("#55D4AF37");
                accentColor = Color.parseColor("#E9C349");
            } else {
                bgColor = Color.parseColor("#FCF8EE");
                strokeColor = Color.parseColor("#66D4AF37");
                accentColor = Color.parseColor("#8A6D1B");
            }
            holder.cardPage.setCardBackgroundColor(bgColor);
            holder.cardPage.setStrokeColor(strokeColor);
            holder.txtSurahTop.setTextColor(accentColor);
            holder.txtJuzTop.setTextColor(accentColor);
            holder.txtFooter.setTextColor(accentColor);
        }

        private void renderPageVerses(PageHolder holder, List<QuranVerseEntity> verses) {
            holder.layoutBlocks.removeAllViews();
            holder.textBlocks.clear();
            if (verses.isEmpty()) {
                return;
            }

            int textColor;
            int markerColor;
            if (paperMode == 2) {
                textColor = Color.parseColor("#EFECE4");
                markerColor = Color.parseColor("#E9C349");
            } else {
                textColor = Color.parseColor("#1A1D1F");
                markerColor = Color.parseColor("#8A6D1B");
            }
            holder.highlightAccentColor = markerColor;

            List<QuranVerseEntity> currentRun = new ArrayList<>();
            int runSurahId = -1;

            for (QuranVerseEntity v : verses) {
                if (v.verseId == 1) {
                    if (!currentRun.isEmpty()) {
                        addVerseParagraph(holder, currentRun, textColor, markerColor);
                        currentRun = new ArrayList<>();
                    }
                    addSurahBanner(holder.layoutBlocks, v.surahId, textColor, markerColor);
                } else if (runSurahId != -1 && runSurahId != v.surahId && !currentRun.isEmpty()) {
                    addVerseParagraph(holder, currentRun, textColor, markerColor);
                    currentRun = new ArrayList<>();
                }
                runSurahId = v.surahId;
                currentRun.add(v);
            }

            if (!currentRun.isEmpty()) {
                addVerseParagraph(holder, currentRun, textColor, markerColor);
            }
            applyLiveAudioHighlight(holder);
        }

        private void addSurahBanner(LinearLayout container, int surahId, int textColor, int accentColor) {
            LibraryRepository.SurahMeta meta = surahMap.get(surahId);
            String titleAr = meta != null && meta.name_ar != null ? ("سورة " + meta.name_ar) : "";
            String titleTr = meta != null ? meta.name : ("Sure " + surahId);

            LinearLayout banner = new LinearLayout(MushafReaderActivity.this);
            banner.setOrientation(LinearLayout.VERTICAL);
            banner.setGravity(Gravity.CENTER);
            banner.setBackgroundResource(R.drawable.bg_surah_banner);
            float density = getResources().getDisplayMetrics().density;
            int padV = Math.round(10 * density);
            int padH = Math.round(12 * density);
            banner.setPadding(padH, padV, padH, padV);

            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            lp.topMargin = Math.round(8 * density);
            lp.bottomMargin = Math.round(8 * density);
            banner.setLayoutParams(lp);

            TextView tvAr = new TextView(MushafReaderActivity.this);
            String fullTitle = titleAr + "  •  " + titleTr;
            tvAr.setText(fullTitle);
            tvAr.setTextColor(accentColor);
            tvAr.setTypeface(Typeface.SERIF, Typeface.BOLD);
            tvAr.setTextSize(TypedValue.COMPLEX_UNIT_SP, 17f);
            tvAr.setGravity(Gravity.CENTER);
            banner.addView(tvAr);

            container.addView(banner);

            if (surahId != 1 && surahId != 9) {
                TextView tvBismillah = new TextView(MushafReaderActivity.this);
                tvBismillah.setText("بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ");
                tvBismillah.setTextColor(textColor);
                tvBismillah.setTypeface(Typeface.SERIF, Typeface.BOLD);
                tvBismillah.setTextSize(TypedValue.COMPLEX_UNIT_SP, Math.max(18f, getMushafArabicSizeSp() - 2f));
                tvBismillah.setGravity(Gravity.CENTER);
                LinearLayout.LayoutParams bLp = new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                bLp.bottomMargin = Math.round(8 * density);
                tvBismillah.setLayoutParams(bLp);
                container.addView(tvBismillah);
            }
        }

        private void addVerseParagraph(PageHolder holder, List<QuranVerseEntity> verses, int textColor, int markerColor) {
            SpannableStringBuilder ssb = new SpannableStringBuilder();
            List<VerseSpanEntry> entries = new ArrayList<>(verses.size());

            for (int i = 0; i < verses.size(); i++) {
                QuranVerseEntity verse = verses.get(i);
                int start = ssb.length();
                ssb.append(verse.arText);
                ssb.append(" ");
                int markerStart = ssb.length();
                ssb.append("﴿").append(toArabicIndicDigits(verse.verseId)).append("﴾");
                int markerEnd = ssb.length();

                entries.add(new VerseSpanEntry(verse.surahId, verse.verseId, start, markerEnd));

                ssb.setSpan(new ForegroundColorSpan(markerColor), markerStart, markerEnd, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
                ssb.setSpan(new ClickableSpan() {
                    @Override
                    public void onClick(@NonNull View widget) {
                        showVerseSheet(verse);
                    }

                    @Override
                    public void updateDrawState(@NonNull TextPaint ds) {
                        ds.setUnderlineText(false);
                    }
                }, start, markerEnd, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);

                if (i < verses.size() - 1) {
                    ssb.append("  ");
                }
            }

            TextView tv = new TextView(MushafReaderActivity.this);
            tv.setText(ssb);
            tv.setTextColor(textColor);
            tv.setTypeface(Typeface.SERIF);
            tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, getMushafArabicSizeSp());
            tv.setLineSpacing(0f, 1.55f);
            tv.setGravity(Gravity.CENTER_HORIZONTAL);
            tv.setTextDirection(View.TEXT_DIRECTION_RTL);
            tv.setMovementMethod(LinkMovementMethod.getInstance());
            tv.setHighlightColor(Color.parseColor("#33D4AF37"));

            float density = getResources().getDisplayMetrics().density;
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            lp.bottomMargin = Math.round(6 * density);
            tv.setLayoutParams(lp);

            holder.textBlocks.add(new TextBlockHolder(tv, ssb, entries));
            holder.layoutBlocks.addView(tv);
        }

        private void applyLiveAudioHighlight(PageHolder holder) {
            for (TextBlockHolder block : holder.textBlocks) {
                boolean changed = false;
                if (block.activeBg != null) {
                    block.builder.removeSpan(block.activeBg);
                    block.activeBg = null;
                    changed = true;
                }
                if (block.activeFg != null) {
                    block.builder.removeSpan(block.activeFg);
                    block.activeFg = null;
                    changed = true;
                }
                if (playingSurahId > 0 && playingVerseId > 0) {
                    for (VerseSpanEntry entry : block.entries) {
                        if (entry.surahId == playingSurahId && entry.verseId == playingVerseId) {
                            block.activeBg = new BackgroundColorSpan(Color.parseColor("#3CD4AF37"));
                            block.activeFg = new ForegroundColorSpan(holder.highlightAccentColor);
                            block.builder.setSpan(block.activeBg, entry.start, entry.end, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
                            block.builder.setSpan(block.activeFg, entry.start, entry.end, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
                            changed = true;
                            break;
                        }
                    }
                }
                if (changed) {
                    block.textView.setText(block.builder);
                }
            }
        }

        class PageHolder extends RecyclerView.ViewHolder {
            final MaterialCardView cardPage;
            final TextView txtSurahTop, txtJuzTop, txtFooter;
            final LinearLayout layoutBlocks;
            final List<TextBlockHolder> textBlocks = new ArrayList<>();
            int highlightAccentColor;
            int boundPage = -1;

            PageHolder(@NonNull View itemView) {
                super(itemView);
                cardPage = itemView.findViewById(R.id.card_mushaf_page);
                txtSurahTop = itemView.findViewById(R.id.txt_page_surah_top);
                txtJuzTop = itemView.findViewById(R.id.txt_page_juz_top);
                txtFooter = itemView.findViewById(R.id.txt_page_number_footer);
                layoutBlocks = itemView.findViewById(R.id.layout_page_blocks);
            }
        }
    }

    private static class VerseSpanEntry {
        final int surahId;
        final int verseId;
        final int start;
        final int end;

        VerseSpanEntry(int surahId, int verseId, int start, int end) {
            this.surahId = surahId;
            this.verseId = verseId;
            this.start = start;
            this.end = end;
        }
    }

    private static class TextBlockHolder {
        final TextView textView;
        final SpannableStringBuilder builder;
        final List<VerseSpanEntry> entries;
        BackgroundColorSpan activeBg;
        ForegroundColorSpan activeFg;

        TextBlockHolder(TextView textView, SpannableStringBuilder builder, List<VerseSpanEntry> entries) {
            this.textView = textView;
            this.builder = builder;
            this.entries = entries;
        }
    }

    private void setupMushafMiniPlayer() {
        mushafMiniPlayer = findViewById(R.id.mushaf_mini_player);
        btnMiniPlayPause = findViewById(R.id.btn_mushaf_mini_play_pause);
        txtMiniTitle = findViewById(R.id.txt_mushaf_mini_title);
        txtMiniReciter = findViewById(R.id.txt_mushaf_mini_reciter);
        txtMiniRepeat = findViewById(R.id.btn_mushaf_mini_repeat);
        txtMiniTime = findViewById(R.id.txt_mushaf_mini_time);
        seekMiniAudio = findViewById(R.id.seek_mushaf_audio);

        if (btnMiniPlayPause != null) {
            btnMiniPlayPause.setOnClickListener(v -> sendAudioAction(QuranAudioService.ACTION_TOGGLE_PLAY_PAUSE));
        }
        View btnReciter = findViewById(R.id.btn_mushaf_mini_reciter);
        if (btnReciter != null) {
            btnReciter.setOnClickListener(v -> showReciterDialog());
        }
        View btnPrev = findViewById(R.id.btn_mushaf_mini_prev);
        if (btnPrev != null) {
            btnPrev.setOnClickListener(v -> sendAudioAction(QuranAudioService.ACTION_PREV_VERSE));
        }
        View btnNext = findViewById(R.id.btn_mushaf_mini_next);
        if (btnNext != null) {
            btnNext.setOnClickListener(v -> sendAudioAction(QuranAudioService.ACTION_NEXT_VERSE));
        }
        View btnClose = findViewById(R.id.btn_mushaf_mini_close);
        if (btnClose != null) {
            btnClose.setOnClickListener(v -> sendAudioAction(QuranAudioService.ACTION_STOP));
        }
        if (txtMiniRepeat != null) {
            txtMiniRepeat.setOnClickListener(v -> {
                int current = QuranPrefsHelper.getRepeatCount(this);
                int next = current == 1 ? 3 : (current == 3 ? 5 : 1);
                QuranPrefsHelper.setRepeatCount(this, next);
                txtMiniRepeat.setText(getString(R.string.quran_repeat_format, next));
            });
        }
        if (seekMiniAudio != null) {
            seekMiniAudio.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
                @Override
                public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {}

                @Override
                public void onStartTrackingTouch(SeekBar seekBar) {
                    userSeekingAudio = true;
                }

                @Override
                public void onStopTrackingTouch(SeekBar seekBar) {
                    userSeekingAudio = false;
                    Intent intent = new Intent(MushafReaderActivity.this, QuranAudioService.class);
                    intent.setAction(QuranAudioService.ACTION_SEEK_TO);
                    intent.putExtra(QuranAudioService.EXTRA_SEEK_POS_MS, (long) seekBar.getProgress());
                    startService(intent);
                }
            });
        }
    }

    private void onHeaderAudioClicked() {
        if (QuranAudioService.isActive()) {
            sendAudioAction(QuranAudioService.ACTION_TOGGLE_PLAY_PAUSE);
            return;
        }
        MushafPageHelper.PageStart start = MushafPageHelper.getPageStart(this, currentPage);
        playVerseFromMushaf(start.surah, start.ayah);
    }

    private void playVerseFromMushaf(int surahId, int verseId) {
        LibraryRepository.SurahMeta meta = surahMap.get(surahId);
        String surahName = meta != null ? meta.name : getString(R.string.quran_surah_format, surahId);
        executor.execute(() -> {
            int maxVerses = AppDatabase.getInstance(getApplicationContext()).quranDao()
                    .getVersesBySurah(surahId).size();
            mainHandler.post(() -> {
                if (isFinishing() || isDestroyed()) return;
                Intent intent = new Intent(this, QuranAudioService.class);
                intent.setAction(QuranAudioService.ACTION_PLAY_VERSE);
                intent.putExtra(QuranAudioService.EXTRA_SURAH_ID, surahId);
                intent.putExtra(QuranAudioService.EXTRA_SURAH_NAME, surahName);
                intent.putExtra(QuranAudioService.EXTRA_VERSE_ID, verseId);
                intent.putExtra(QuranAudioService.EXTRA_MAX_VERSES, Math.max(1, maxVerses));
                intent.putExtra(QuranAudioService.EXTRA_OPEN_MUSHAF, true);
                ContextCompat.startForegroundService(this, intent);
            });
        });
    }

    private void showReciterDialog() {
        int currentIdx = QuranPrefsHelper.getReciterIndex(this);
        String[] reciters = QuranReciterHelper.getReciterNames(this);
        new AlertDialog.Builder(this)
                .setTitle(R.string.quran_reciter_select)
                .setSingleChoiceItems(reciters, currentIdx, (dialog, which) -> {
                    QuranPrefsHelper.setReciterIndex(this, which);
                    if (QuranAudioService.isActive()) {
                        sendAudioAction(QuranAudioService.ACTION_RELOAD_SETTINGS);
                    }
                    dialog.dismiss();
                })
                .setNegativeButton(R.string.cancel, null)
                .show();
    }

    private void sendAudioAction(String action) {
        Intent intent = new Intent(this, QuranAudioService.class);
        intent.setAction(action);
        startService(intent);
    }

    private void syncAudioInitialState() {
        if (QuranAudioService.isActive()) {
            onAudioStateChanged(
                    true,
                    QuranAudioService.isPlayingNow(),
                    QuranAudioService.getCurrentSurahId(),
                    QuranAudioService.getCurrentVerseId(),
                    QuranAudioService.getCurrentSurahName(),
                    QuranAudioService.getCurrentPositionMs(),
                    QuranAudioService.getCurrentDurationMs(),
                    QuranPrefsHelper.getRepeatCount(this)
            );
        } else {
            onAudioStateChanged(false, false, -1, -1, "", 0L, 0L, QuranPrefsHelper.getRepeatCount(this));
        }
    }

    @Override
    public void onAudioStateChanged(boolean active, boolean playing, int surahId, int verseId,
                                    String surahName, long positionMs, long durationMs, int repeatTarget) {
        mainHandler.post(() -> {
            if (isFinishing() || isDestroyed()) return;

            if (btnMushafAudio != null) {
                btnMushafAudio.setImageResource((active && playing) ? R.drawable.ic_pause : R.drawable.ic_play_arrow);
            }

            if (!active) {
                if (mushafMiniPlayer != null) mushafMiniPlayer.setVisibility(View.GONE);
                lastFollowedAudioKey = "";
                if (playingSurahId != -1 || playingVerseId != -1) {
                    playingSurahId = -1;
                    playingVerseId = -1;
                    if (adapter != null) adapter.refreshHighlights();
                }
                return;
            }

            if (mushafMiniPlayer != null) mushafMiniPlayer.setVisibility(View.VISIBLE);
            if (btnMiniPlayPause != null) {
                btnMiniPlayPause.setImageResource(playing ? R.drawable.ic_pause : R.drawable.ic_play_arrow);
            }
            if (txtMiniTitle != null) {
                String title = surahName + " • " + getString(R.string.quran_verse_format, verseId);
                txtMiniTitle.setText(title);
            }
            if (txtMiniReciter != null) {
                String reciterInfo = QuranReciterHelper.getReciterName(this, QuranPrefsHelper.getReciterIndex(this))
                        + " · " + getString(R.string.quran_live_reading_badge);
                txtMiniReciter.setText(reciterInfo);
            }
            if (txtMiniRepeat != null) {
                txtMiniRepeat.setText(getString(R.string.quran_repeat_format, repeatTarget));
            }
            if (seekMiniAudio != null && !userSeekingAudio) {
                int max = durationMs > 0 ? (int) durationMs : 100;
                seekMiniAudio.setMax(max);
                seekMiniAudio.setProgress(durationMs > 0 ? (int) Math.min(positionMs, durationMs) : 0);
            }
            if (txtMiniTime != null) {
                txtMiniTime.setText(durationMs > 0
                        ? formatMs(positionMs) + " / " + formatMs(durationMs)
                        : getString(R.string.quran_audio_loading));
            }

            boolean verseChanged = (playingSurahId != surahId || playingVerseId != verseId);
            if (verseChanged) {
                playingSurahId = surahId;
                playingVerseId = verseId;
                if (adapter != null) adapter.refreshHighlights();
            }

            String key = surahId + ":" + verseId;
            if (playing && !key.equals(lastFollowedAudioKey)) {
                lastFollowedAudioKey = key;
                int targetPage = MushafPageHelper.getPageForVerse(this, surahId, verseId);
                if (targetPage != currentPage && !userSeeking && vpPages != null) {
                    vpPages.setCurrentItem(targetPage - 1, true);
                }
            }
        });
    }

    private String formatMs(long ms) {
        long totalSec = Math.max(0L, ms / 1000L);
        long min = totalSec / 60L;
        long sec = totalSec % 60L;
        return String.format(Locale.US, "%02d:%02d", min, sec);
    }
}
