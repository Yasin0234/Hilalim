package com.korkutsoftware.hilalim.util;

import android.content.Context;
import android.util.Log;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import java.io.InputStream;
import java.lang.reflect.Type;
import java.nio.charset.StandardCharsets;
import java.util.Collections;
import java.util.List;

/**
 * Standart 604 sayfalık Medine Mushafı sayfa başlangıç (sure, ayet) indeksini yönetir.
 */
public class MushafPageHelper {

    public static final int TOTAL_PAGES = 604;
    private static final String TAG = "MushafPageHelper";
    private static List<PageStart> cachedPages;

    public static class PageStart {
        public int page;
        public int surah;
        public int ayah;
    }

    public static synchronized List<PageStart> getPages(Context context) {
        if (cachedPages != null) {
            return cachedPages;
        }
        if (context == null) {
            return Collections.emptyList();
        }
        try (InputStream is = context.getApplicationContext().getAssets().open("mushaf_pages.json")) {
            byte[] buffer = new byte[is.available()];
            int offset = 0;
            while (offset < buffer.length) {
                int read = is.read(buffer, offset, buffer.length - offset);
                if (read == -1) break;
                offset += read;
            }
            String json = new String(buffer, 0, offset, StandardCharsets.UTF_8);
            Type type = new TypeToken<List<PageStart>>() {}.getType();
            List<PageStart> parsed = new Gson().fromJson(json, type);
            if (parsed != null && !parsed.isEmpty()) {
                cachedPages = parsed;
                return cachedPages;
            }
        } catch (Exception e) {
            Log.e(TAG, "mushaf_pages.json okunamadı", e);
        }
        return Collections.emptyList();
    }

    public static int getPageForVerse(Context context, int surahId, int verseId) {
        List<PageStart> pages = getPages(context);
        if (pages.isEmpty()) {
            return 1;
        }
        int low = 0;
        int high = pages.size() - 1;
        int bestPage = 1;
        while (low <= high) {
            int mid = (low + high) >>> 1;
            PageStart p = pages.get(mid);
            int cmp = compareSurahAyah(p.surah, p.ayah, surahId, verseId);
            if (cmp <= 0) {
                bestPage = p.page;
                low = mid + 1;
            } else {
                high = mid - 1;
            }
        }
        return Math.max(1, Math.min(TOTAL_PAGES, bestPage));
    }

    public static PageStart getPageStart(Context context, int page) {
        List<PageStart> pages = getPages(context);
        if (pages.isEmpty()) {
            PageStart fallback = new PageStart();
            fallback.page = 1;
            fallback.surah = 1;
            fallback.ayah = 1;
            return fallback;
        }
        int idx = Math.max(0, Math.min(pages.size() - 1, page - 1));
        return pages.get(idx);
    }

    private static int compareSurahAyah(int s1, int a1, int s2, int a2) {
        if (s1 != s2) {
            return Integer.compare(s1, s2);
        }
        return Integer.compare(a1, a2);
    }
}
