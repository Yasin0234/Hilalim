package com.korkutsoftware.hilalim.util;

import android.content.Context;
import android.content.SharedPreferences;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

/**
 * Shared preferences helper for Quran reading position, bookmarks, font scale, and translation visibility.
 */
public class QuranPrefsHelper {

    public static final String PREFS_QURAN = "hilalim_quran_prefs";
    public static final String KEY_LAST_SURAH_ID = "last_surah_id";
    public static final String KEY_LAST_SURAH_NAME = "last_surah_name";
    public static final String KEY_LAST_VERSE_ID = "last_verse_id";
    private static final String KEY_BOOKMARKS = "quran_bookmarks";
    private static final String KEY_FONT_LEVEL = "quran_font_level"; // 0: Small, 1: Medium, 2: Large, 3: XL
    private static final String KEY_SHOW_TRANSLATION = "quran_show_translation";

    private static final Gson GSON = new Gson();
    private static final String KEY_RECITER_INDEX = "quran_reciter_index";
    private static final String KEY_REPEAT_COUNT = "quran_repeat_count";
    private static final String KEY_LAST_MUSHAF_PAGE = "last_mushaf_page";
    private static final String KEY_MUSHAF_PAPER_MODE = "mushaf_paper_mode"; // 0: Cream, 1: Sepia, 2: Night
    private static final String KEY_MUSHAF_FONT_LEVEL = "mushaf_font_level"; // 0..3
    private static final String KEY_LAST_TEFSIR_SURAH = "last_tefsir_surah_id";
    private static final String KEY_LAST_BOOK_ID = "last_book_id";
    private static final String KEY_LAST_BOOK_TITLE = "last_book_title";
    private static final String KEY_LAST_BOOK_CHAPTER_IDX = "last_book_chapter_idx";
    private static final String KEY_LAST_BOOK_CHAPTER_TITLE = "last_book_chapter_title";

    public static class Bookmark {
        public int surahId;
        public String surahName;
        public int verseId;
        public String ar;
        public String tr;

        public Bookmark(int surahId, String surahName, int verseId, String ar, String tr) {
            this.surahId = surahId;
            this.surahName = surahName;
            this.verseId = verseId;
            this.ar = ar;
            this.tr = tr;
        }
    }

    public static void saveLastRead(Context context, int surahId, String surahName, int verseId) {
        if (context == null) return;
        SharedPreferences.Editor editor = context.getSharedPreferences(PREFS_QURAN, Context.MODE_PRIVATE).edit();
        editor.putInt(KEY_LAST_SURAH_ID, surahId);
        if (surahName != null && !surahName.isEmpty()) {
            editor.putString(KEY_LAST_SURAH_NAME, surahName);
        }
        if (verseId > 0) {
            editor.putInt(KEY_LAST_VERSE_ID, verseId);
        }
        int page = MushafPageHelper.getPageForVerse(context, surahId, Math.max(1, verseId));
        editor.putInt(KEY_LAST_MUSHAF_PAGE, page);
        editor.apply();
    }

    public static int getLastSurahId(Context context) {
        return context.getSharedPreferences(PREFS_QURAN, Context.MODE_PRIVATE).getInt(KEY_LAST_SURAH_ID, 1);
    }

    public static String getLastSurahName(Context context) {
        return context.getSharedPreferences(PREFS_QURAN, Context.MODE_PRIVATE).getString(KEY_LAST_SURAH_NAME, "Fâtiha");
    }

    public static int getLastVerseId(Context context) {
        return context.getSharedPreferences(PREFS_QURAN, Context.MODE_PRIVATE).getInt(KEY_LAST_VERSE_ID, 1);
    }

    public static void saveLastMushafPage(Context context, int page) {
        if (context == null) return;
        int clamped = Math.max(1, Math.min(MushafPageHelper.TOTAL_PAGES, page));
        context.getSharedPreferences(PREFS_QURAN, Context.MODE_PRIVATE).edit()
                .putInt(KEY_LAST_MUSHAF_PAGE, clamped)
                .apply();
    }

    public static int getLastMushafPage(Context context) {
        if (context == null) return 1;
        SharedPreferences prefs = context.getSharedPreferences(PREFS_QURAN, Context.MODE_PRIVATE);
        if (prefs.contains(KEY_LAST_MUSHAF_PAGE)) {
            return Math.max(1, Math.min(MushafPageHelper.TOTAL_PAGES, prefs.getInt(KEY_LAST_MUSHAF_PAGE, 1)));
        }
        return MushafPageHelper.getPageForVerse(context, getLastSurahId(context), getLastVerseId(context));
    }

    public static int getMushafPaperMode(Context context) {
        if (context == null) return 0;
        return context.getSharedPreferences(PREFS_QURAN, Context.MODE_PRIVATE).getInt(KEY_MUSHAF_PAPER_MODE, 0);
    }

    public static void setMushafPaperMode(Context context, int mode) {
        if (context == null) return;
        context.getSharedPreferences(PREFS_QURAN, Context.MODE_PRIVATE).edit()
                .putInt(KEY_MUSHAF_PAPER_MODE, Math.max(0, Math.min(2, mode)))
                .apply();
    }

    public static int getMushafFontLevel(Context context) {
        if (context == null) return 1;
        return context.getSharedPreferences(PREFS_QURAN, Context.MODE_PRIVATE).getInt(KEY_MUSHAF_FONT_LEVEL, 1);
    }

    public static void setMushafFontLevel(Context context, int level) {
        if (context == null) return;
        context.getSharedPreferences(PREFS_QURAN, Context.MODE_PRIVATE).edit()
                .putInt(KEY_MUSHAF_FONT_LEVEL, Math.max(0, Math.min(3, level)))
                .apply();
    }

    public static void saveLastTefsirSurah(Context context, int surahId) {
        if (context == null) return;
        context.getSharedPreferences(PREFS_QURAN, Context.MODE_PRIVATE).edit()
                .putInt(KEY_LAST_TEFSIR_SURAH, Math.max(1, Math.min(114, surahId)))
                .apply();
    }

    public static int getLastTefsirSurah(Context context) {
        if (context == null) return 1;
        return context.getSharedPreferences(PREFS_QURAN, Context.MODE_PRIVATE)
                .getInt(KEY_LAST_TEFSIR_SURAH, getLastSurahId(context));
    }

    public static void saveLastBookRead(Context context, String bookId, String bookTitle, int chapterIdx, String chapterTitle) {
        if (context == null || bookId == null) return;
        SharedPreferences.Editor editor = context.getSharedPreferences(PREFS_QURAN, Context.MODE_PRIVATE).edit();
        editor.putString(KEY_LAST_BOOK_ID, bookId);
        if (bookTitle != null) editor.putString(KEY_LAST_BOOK_TITLE, bookTitle);
        editor.putInt(KEY_LAST_BOOK_CHAPTER_IDX, Math.max(0, chapterIdx));
        if (chapterTitle != null) editor.putString(KEY_LAST_BOOK_CHAPTER_TITLE, chapterTitle);
        editor.putInt("book_chapter_" + bookId, Math.max(0, chapterIdx));
        editor.apply();
    }

    public static int getBookLastChapter(Context context, String bookId) {
        if (context == null || bookId == null) return 0;
        return context.getSharedPreferences(PREFS_QURAN, Context.MODE_PRIVATE)
                .getInt("book_chapter_" + bookId, 0);
    }

    public static String getLastBookId(Context context) {
        if (context == null) return "";
        return context.getSharedPreferences(PREFS_QURAN, Context.MODE_PRIVATE).getString(KEY_LAST_BOOK_ID, "");
    }

    public static String getLastBookTitle(Context context) {
        if (context == null) return "";
        return context.getSharedPreferences(PREFS_QURAN, Context.MODE_PRIVATE).getString(KEY_LAST_BOOK_TITLE, "");
    }

    public static int getLastBookChapterIdx(Context context) {
        if (context == null) return 0;
        return context.getSharedPreferences(PREFS_QURAN, Context.MODE_PRIVATE).getInt(KEY_LAST_BOOK_CHAPTER_IDX, 0);
    }

    public static String getLastBookChapterTitle(Context context) {
        if (context == null) return "";
        return context.getSharedPreferences(PREFS_QURAN, Context.MODE_PRIVATE).getString(KEY_LAST_BOOK_CHAPTER_TITLE, "");
    }

    public static int getFontLevel(Context context) {
        return context.getSharedPreferences(PREFS_QURAN, Context.MODE_PRIVATE).getInt(KEY_FONT_LEVEL, 1);
    }

    public static void setFontLevel(Context context, int level) {
        context.getSharedPreferences(PREFS_QURAN, Context.MODE_PRIVATE).edit()
                .putInt(KEY_FONT_LEVEL, Math.max(0, Math.min(3, level)))
                .apply();
    }

    public static float getArabicTextSizeSp(int level) {
        switch (level) {
            case 0: return 19f;
            case 2: return 27f;
            case 3: return 31f;
            default: return 23f;
        }
    }

    public static float getTranslationTextSizeSp(int level) {
        switch (level) {
            case 0: return 13f;
            case 2: return 17f;
            case 3: return 19f;
            default: return 15f;
        }
    }

    public static boolean isShowTranslation(Context context) {
        return context.getSharedPreferences(PREFS_QURAN, Context.MODE_PRIVATE).getBoolean(KEY_SHOW_TRANSLATION, true);
    }

    public static void setShowTranslation(Context context, boolean show) {
        context.getSharedPreferences(PREFS_QURAN, Context.MODE_PRIVATE).edit()
                .putBoolean(KEY_SHOW_TRANSLATION, show)
                .apply();
    }
    public static int getReciterIndex(Context context) {
        if (context == null) return 0;
        int val = context.getSharedPreferences(PREFS_QURAN, Context.MODE_PRIVATE).getInt(KEY_RECITER_INDEX, 0);
        return Math.max(0, Math.min(QuranReciterHelper.RECITER_FOLDERS.length - 1, val));
    }

    public static void setReciterIndex(Context context, int index) {
        if (context == null) return;
        int maxIdx = QuranReciterHelper.RECITER_FOLDERS.length - 1;
        context.getSharedPreferences(PREFS_QURAN, Context.MODE_PRIVATE).edit()
                .putInt(KEY_RECITER_INDEX, Math.max(0, Math.min(maxIdx, index)))
                .apply();
    }

    public static int getRepeatCount(Context context) {
        if (context == null) return 1;
        int val = context.getSharedPreferences(PREFS_QURAN, Context.MODE_PRIVATE).getInt(KEY_REPEAT_COUNT, 1);
        return (val == 3 || val == 5) ? val : 1;
    }

    public static void setRepeatCount(Context context, int count) {
        if (context == null) return;
        int safe = (count == 3 || count == 5) ? count : 1;
        context.getSharedPreferences(PREFS_QURAN, Context.MODE_PRIVATE).edit()
                .putInt(KEY_REPEAT_COUNT, safe)
                .apply();
    }
    public static List<Bookmark> getBookmarks(Context context) {
        if (context == null) return new ArrayList<>();
        String json = context.getSharedPreferences(PREFS_QURAN, Context.MODE_PRIVATE).getString(KEY_BOOKMARKS, null);
        if (json == null) return new ArrayList<>();
        try {
            Type type = new TypeToken<List<Bookmark>>() {}.getType();
            List<Bookmark> list = GSON.fromJson(json, type);
            return list != null ? list : new ArrayList<>();
        } catch (Exception e) {
            return new ArrayList<>();
        }
    }

    public static boolean isBookmarked(Context context, int surahId, int verseId) {
        for (Bookmark b : getBookmarks(context)) {
            if (b.surahId == surahId && b.verseId == verseId) return true;
        }
        return false;
    }

    /**
     * Toggles bookmark state for a verse and returns true if now bookmarked, false if removed.
     */
    public static boolean toggleBookmark(Context context, Bookmark bookmark) {
        List<Bookmark> list = getBookmarks(context);
        boolean removed = false;
        Iterator<Bookmark> it = list.iterator();
        while (it.hasNext()) {
            Bookmark existing = it.next();
            if (existing.surahId == bookmark.surahId && existing.verseId == bookmark.verseId) {
                it.remove();
                removed = true;
            }
        }
        if (!removed) {
            list.add(0, bookmark);
        }
        context.getSharedPreferences(PREFS_QURAN, Context.MODE_PRIVATE).edit()
                .putString(KEY_BOOKMARKS, GSON.toJson(list))
                .apply();
        return !removed;
    }
}
