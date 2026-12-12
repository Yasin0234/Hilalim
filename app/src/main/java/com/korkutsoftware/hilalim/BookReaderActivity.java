package com.korkutsoftware.hilalim;

import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.TypedValue;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AlertDialog;
import androidx.core.widget.NestedScrollView;

import com.google.android.material.card.MaterialCardView;
import com.korkutsoftware.hilalim.util.LibraryRepository;
import com.korkutsoftware.hilalim.util.QuranPrefsHelper;

import java.util.List;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Bediüzzaman Said Nursi'nin Diyanet tashihli asıl nüsha eserlerini bölüm bazlı
 * okuma, tema/yazı boyutu ayarlama ve kaldığı bölümü kaydetme ekranı.
 */
public class BookReaderActivity extends BaseActivity {

    public static final String EXTRA_BOOK_ID = "extra_book_id";
    public static final String EXTRA_CHAPTER_IDX = "extra_chapter_idx";

    private final ExecutorService executor = Executors.newSingleThreadExecutor();
    private final Handler mainHandler = new Handler(Looper.getMainLooper());

    private LibraryRepository.RisaleBook book;
    private int currentChapterIdx = 0;
    private int paperMode = 0;
    private int fontLevel = 1;

    private View rootView, errorLayout, btnPrev, btnNext;
    private NestedScrollView scrollView;
    private MaterialCardView cardPage;
    private ProgressBar progressBar;
    private TextView txtChapterSubtitle, txtBody, txtIndicator;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_book_reader);
        rootView = findViewById(R.id.book_root);
        applySystemBarInsets(rootView);

        paperMode = QuranPrefsHelper.getMushafPaperMode(this);
        fontLevel = QuranPrefsHelper.getMushafFontLevel(this);

        String bookId = getIntent().getStringExtra(EXTRA_BOOK_ID);
        book = LibraryRepository.findBookById(this, bookId);
        if (book == null) {
            List<LibraryRepository.RisaleBook> all = LibraryRepository.getRisaleCatalog(this);
            if (!all.isEmpty()) {
                book = all.get(0);
            }
        }
        if (book == null || book.chapters == null || book.chapters.isEmpty()) {
            finish();
            return;
        }

        int requestedChapter = getIntent().getIntExtra(EXTRA_CHAPTER_IDX, -1);
        currentChapterIdx = requestedChapter >= 0
                ? Math.min(book.chapters.size() - 1, requestedChapter)
                : Math.min(book.chapters.size() - 1, QuranPrefsHelper.getBookLastChapter(this, book.id));

        scrollView = findViewById(R.id.scroll_book);
        cardPage = findViewById(R.id.card_book_page);
        progressBar = findViewById(R.id.progress_book);
        errorLayout = findViewById(R.id.layout_book_error);
        TextView txtBookTitle = findViewById(R.id.txt_book_title);
        txtChapterSubtitle = findViewById(R.id.txt_chapter_subtitle);
        txtBody = findViewById(R.id.txt_book_body);
        txtIndicator = findViewById(R.id.txt_chapter_indicator);
        btnPrev = findViewById(R.id.btn_prev_chapter);
        btnNext = findViewById(R.id.btn_next_chapter);

        txtBookTitle.setText(book.title);

        findViewById(R.id.btn_back).setOnClickListener(v -> finish());
        findViewById(R.id.btn_book_chapters).setOnClickListener(v -> showChapterPicker());
        findViewById(R.id.btn_book_font).setOnClickListener(v -> showFontDialog());
        findViewById(R.id.btn_book_theme).setOnClickListener(v -> cycleTheme());
        findViewById(R.id.btn_book_share).setOnClickListener(v -> shareChapter());
        findViewById(R.id.btn_book_retry).setOnClickListener(v -> loadChapter(currentChapterIdx));

        btnPrev.setOnClickListener(v -> {
            if (currentChapterIdx > 0) {
                loadChapter(currentChapterIdx - 1);
            }
        });
        btnNext.setOnClickListener(v -> {
            if (currentChapterIdx < book.chapters.size() - 1) {
                loadChapter(currentChapterIdx + 1);
            }
        });

        applyThemeAndFont();
        loadChapter(currentChapterIdx);
    }

    @Override
    protected void onDestroy() {
        executor.shutdown();
        super.onDestroy();
    }

    private void loadChapter(int idx) {
        currentChapterIdx = Math.max(0, Math.min(book.chapters.size() - 1, idx));
        LibraryRepository.RisaleChapter chapter = book.chapters.get(currentChapterIdx);
        String cleanTitle = formatChapterTitle(chapter.title);
        QuranPrefsHelper.saveLastBookRead(this, book.id, book.title, currentChapterIdx, cleanTitle);

        txtChapterSubtitle.setText(cleanTitle + " ▾");
        txtIndicator.setText(String.format(Locale.getDefault(), "%d / %d", currentChapterIdx + 1, book.chapters.size()));

        btnPrev.setEnabled(currentChapterIdx > 0);
        btnPrev.setAlpha(currentChapterIdx > 0 ? 1f : 0.35f);
        btnNext.setEnabled(currentChapterIdx < book.chapters.size() - 1);
        btnNext.setAlpha(currentChapterIdx < book.chapters.size() - 1 ? 1f : 0.35f);

        progressBar.setVisibility(View.VISIBLE);
        errorLayout.setVisibility(View.GONE);
        txtBody.setVisibility(View.GONE);
        scrollView.scrollTo(0, 0);

        final int targetIdx = currentChapterIdx;
        executor.execute(() -> {
            String content = LibraryRepository.loadRisaleChapterBlocking(getApplicationContext(), book, targetIdx);
            mainHandler.post(() -> {
                if (isFinishing() || isDestroyed() || targetIdx != currentChapterIdx) {
                    return;
                }
                progressBar.setVisibility(View.GONE);
                if (content != null && !content.isEmpty()) {
                    txtBody.setText(content);
                    txtBody.setVisibility(View.VISIBLE);
                    errorLayout.setVisibility(View.GONE);
                } else {
                    txtBody.setVisibility(View.GONE);
                    errorLayout.setVisibility(View.VISIBLE);
                }
            });
        });
    }

    private String formatChapterTitle(String raw) {
        if (raw == null) return "";
        int dash = raw.indexOf('-');
        if (dash >= 0 && dash + 1 < raw.length()) {
            String rest = raw.substring(dash + 1);
            int dash2 = rest.indexOf('-');
            if (dash2 >= 0 && dash2 + 1 < rest.length()) {
                return rest.substring(dash2 + 1).trim();
            }
            return rest.trim();
        }
        return raw.trim();
    }

    private void showChapterPicker() {
        String[] items = new String[book.chapters.size()];
        for (int i = 0; i < book.chapters.size(); i++) {
            items[i] = (i + 1) + ". " + formatChapterTitle(book.chapters.get(i).title);
        }
        new AlertDialog.Builder(this)
                .setTitle(book.title)
                .setSingleChoiceItems(items, currentChapterIdx, (dialog, which) -> {
                    loadChapter(which);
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

    private void shareChapter() {
        String chapterTitle = formatChapterTitle(book.chapters.get(currentChapterIdx).title);
        String body = txtBody.getText() != null ? txtBody.getText().toString() : "";
        if (body.length() > 800) {
            body = body.substring(0, 800) + "…";
        }
        String shareText = book.title + " — " + chapterTitle + "\n\n" + body + "\n\n— Hilalim";
        Intent intent = new Intent(Intent.ACTION_SEND);
        intent.setType("text/plain");
        intent.putExtra(Intent.EXTRA_TEXT, shareText);
        startActivity(Intent.createChooser(intent, getString(R.string.share_title)));
    }
}
