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
import com.korkutsoftware.hilalim.util.ShareCardHelper;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * 604 sayfalık standart Medine Mushafı düzeninde, canlı metin tabanlı,
 * sağdan sola sayfa çevirmeli ve ayet etkileşimli Kur'an-ı Kerim okuyucusu.
 */
public class MushafReaderActivity extends BaseActivity {

    public static final String EXTRA_PAGE = "extra_mushaf_page";

    private ViewPager2 vpPages;
    private MushafPagerAdapter adapter;
    private SeekBar seekPage;
    private TextView txtSurahHeader, txtMetaHeader, txtPageIndicator;
    private View rootView;

    private final SparseArray<LibraryRepository.SurahMeta> surahMap = new SparseArray<>();
    private final List<LibraryRepository.SurahMeta> surahList = new ArrayList<>();
    private final ExecutorService executor = Executors.newSingleThreadExecutor();
    private final Handler mainHandler = new Handler(Looper.getMainLooper());

    private int currentPage = 1;
    private int paperMode = 0; // 0: Krem, 1: Sepya, 2: Gece
    private int fontLevel = 1; // 0..3
    private boolean userSeeking = false;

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
        findViewById(R.id.btn_mushaf_tefsir).setOnClickListener(v -> openCurrentSurahTefsir());
        findViewById(R.id.btn_mushaf_font).setOnClickListener(v -> showFontDialog());
        findViewById(R.id.btn_mushaf_theme).setOnClickListener(v -> cyclePaperTheme());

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
            executor.execute(() -> {
                int maxVerses = AppDatabase.getInstance(getApplicationContext()).quranDao()
                        .getVersesBySurah(verse.surahId).size();
                mainHandler.post(() -> {
                    Intent intent = new Intent(this, QuranAudioService.class);
                    intent.setAction(QuranAudioService.ACTION_PLAY_VERSE);
                    intent.putExtra(QuranAudioService.EXTRA_SURAH_ID, verse.surahId);
                    intent.putExtra(QuranAudioService.EXTRA_SURAH_NAME, surahName);
                    intent.putExtra(QuranAudioService.EXTRA_VERSE_ID, verse.verseId);
                    intent.putExtra(QuranAudioService.EXTRA_MAX_VERSES, Math.max(1, maxVerses));
                    ContextCompat.startForegroundService(this, intent);
                    dialog.dismiss();
                });
            });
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
            applyPaperPalette(holder);
            holder.txtFooter.setText(toArabicIndicDigits(page) + "  •  " + page);
            holder.layoutBlocks.removeAllViews();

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

            List<QuranVerseEntity> currentRun = new ArrayList<>();
            int runSurahId = -1;

            for (QuranVerseEntity v : verses) {
                if (v.verseId == 1) {
                    if (!currentRun.isEmpty()) {
                        addVerseParagraph(holder.layoutBlocks, currentRun, textColor, markerColor);
                        currentRun = new ArrayList<>();
                    }
                    addSurahBanner(holder.layoutBlocks, v.surahId, textColor, markerColor);
                } else if (runSurahId != -1 && runSurahId != v.surahId && !currentRun.isEmpty()) {
                    addVerseParagraph(holder.layoutBlocks, currentRun, textColor, markerColor);
                    currentRun = new ArrayList<>();
                }
                runSurahId = v.surahId;
                currentRun.add(v);
            }

            if (!currentRun.isEmpty()) {
                addVerseParagraph(holder.layoutBlocks, currentRun, textColor, markerColor);
            }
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
            tvAr.setText(titleAr + "  •  " + titleTr);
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

        private void addVerseParagraph(LinearLayout container, List<QuranVerseEntity> verses, int textColor, int markerColor) {
            SpannableStringBuilder ssb = new SpannableStringBuilder();
            for (int i = 0; i < verses.size(); i++) {
                QuranVerseEntity verse = verses.get(i);
                int start = ssb.length();
                ssb.append(verse.arText);
                ssb.append(" ");
                int markerStart = ssb.length();
                ssb.append("﴿").append(toArabicIndicDigits(verse.verseId)).append("﴾");
                int markerEnd = ssb.length();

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
            container.addView(tv);
        }

        class PageHolder extends RecyclerView.ViewHolder {
            final MaterialCardView cardPage;
            final TextView txtSurahTop, txtJuzTop, txtFooter;
            final LinearLayout layoutBlocks;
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
}
