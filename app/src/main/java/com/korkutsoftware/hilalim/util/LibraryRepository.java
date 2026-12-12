package com.korkutsoftware.hilalim.util;

import android.content.Context;
import android.net.Uri;
import android.util.Log;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.lang.reflect.Type;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.Collections;
import java.util.List;

/**
 * Tefsir (Elmalılı) ve Bediüzzaman Said Nursi (Risale-i Nur Külliyatı) metinlerini
 * yükler, cihazda önbellekler ve çevrimdışı okuma desteği sağlar.
 */
public class LibraryRepository {

    private static final String TAG = "LibraryRepository";
    private static final String ELMALILI_BASE =
            "https://raw.githubusercontent.com/kurancilar/json/main/tafseer/elmalili/";
    private static final String RISALE_BASE =
            "https://raw.githubusercontent.com/alitekdemir/Risale-i-Nur-Diyanet/master/txt/";

    private static List<RisaleBook> cachedCatalog;

    public static class RisaleChapter {
        public String file;
        public String title;
    }

    public static class RisaleBook {
        public String id;
        public String folder;
        public String title;
        public List<RisaleChapter> chapters;
    }

    public static class SurahMeta {
        public int id;
        public String name;
        public String name_ar;
        public String desc;
    }

    public static synchronized List<RisaleBook> getRisaleCatalog(Context context) {
        if (cachedCatalog != null) {
            return cachedCatalog;
        }
        if (context == null) {
            return Collections.emptyList();
        }
        try {
            String json = readAssetText(context.getApplicationContext(), "risale_catalog.json");
            Type type = new TypeToken<List<RisaleBook>>() {}.getType();
            List<RisaleBook> list = new Gson().fromJson(json, type);
            if (list != null) {
                cachedCatalog = list;
                return cachedCatalog;
            }
        } catch (Exception e) {
            Log.e(TAG, "risale_catalog.json okunamadı", e);
        }
        return Collections.emptyList();
    }

    public static RisaleBook findBookById(Context context, String bookId) {
        if (bookId == null) return null;
        for (RisaleBook book : getRisaleCatalog(context)) {
            if (bookId.equals(book.id)) {
                return book;
            }
        }
        return null;
    }

    public static List<SurahMeta> getSurahMetaList(Context context) {
        if (context == null) return Collections.emptyList();
        try {
            String json = readAssetText(context.getApplicationContext(), "surahs.json");
            Type type = new TypeToken<List<SurahMeta>>() {}.getType();
            List<SurahMeta> list = new Gson().fromJson(json, type);
            return list != null ? list : Collections.emptyList();
        } catch (Exception e) {
            Log.e(TAG, "surahs.json okunamadı", e);
            return Collections.emptyList();
        }
    }

    public static String loadTefsirBlocking(Context context, int surahId) {
        if (context == null) return null;
        Context appCtx = context.getApplicationContext();
        File dir = new File(appCtx.getFilesDir(), "tefsir_cache");
        if (!dir.exists()) {
            //noinspection ResultOfMethodCallIgnored
            dir.mkdirs();
        }
        File cacheFile = new File(dir, "elmalili_" + surahId + ".txt");
        if (cacheFile.exists() && cacheFile.length() > 0) {
            String cached = readFileText(cacheFile);
            if (cached != null && !cached.trim().isEmpty()) {
                return cached;
            }
        }

        String raw = downloadText(ELMALILI_BASE + surahId + ".md");
        if (raw == null || raw.trim().isEmpty()) {
            return null;
        }
        String cleaned = cleanTefsirMarkdown(raw);
        writeFileText(cacheFile, cleaned);
        return cleaned;
    }

    public static String loadRisaleChapterBlocking(Context context, RisaleBook book, int chapterIdx) {
        if (context == null || book == null || book.chapters == null
                || chapterIdx < 0 || chapterIdx >= book.chapters.size()) {
            return null;
        }
        Context appCtx = context.getApplicationContext();
        File dir = new File(appCtx.getFilesDir(), "risale_cache");
        if (!dir.exists()) {
            //noinspection ResultOfMethodCallIgnored
            dir.mkdirs();
        }
        File cacheFile = new File(dir, book.id + "_ch_" + chapterIdx + ".txt");
        if (cacheFile.exists() && cacheFile.length() > 0) {
            String cached = readFileText(cacheFile);
            if (cached != null && !cached.trim().isEmpty()) {
                return cached;
            }
        }

        RisaleChapter chapter = book.chapters.get(chapterIdx);
        String url = RISALE_BASE + Uri.encode(book.folder) + "/" + Uri.encode(chapter.file);
        String raw = downloadText(url);
        if (raw == null || raw.trim().isEmpty()) {
            return null;
        }
        String cleaned = cleanBookText(raw);
        writeFileText(cacheFile, cleaned);
        return cleaned;
    }

    private static String cleanTefsirMarkdown(String raw) {
        String text = raw.replace("\r\n", "\n").replace("\r", "\n");
        text = text.replace("\\'", "'").replace("\\\"", "\"");
        text = text.replaceAll("(?m)^-{4,}\\s*$", "");
        text = text.replaceAll("\\[\\[(.*?)\\]\\{\\.underline\\}\\]\\(.*?\\)", "$1");
        int footerIdx = text.indexOf("Herhangi bir yanlislik gördügünüz");
        if (footerIdx > 0) {
            text = text.substring(0, footerIdx);
        }
        text = text.replaceAll("\n{3,}", "\n\n");
        return text.trim();
    }

    private static String cleanBookText(String raw) {
        String text = raw.replace("\r\n", "\n").replace("\r", "\n");
        text = text.replaceAll("\n{3,}", "\n\n");
        return text.trim();
    }

    private static String downloadText(String urlStr) {
        HttpURLConnection conn = null;
        try {
            URL url = new URL(urlStr);
            conn = (HttpURLConnection) url.openConnection();
            conn.setConnectTimeout(12000);
            conn.setReadTimeout(15000);
            conn.setRequestProperty("Accept", "text/plain, text/markdown, */*");
            int code = conn.getResponseCode();
            if (code != HttpURLConnection.HTTP_OK) {
                return null;
            }
            try (BufferedReader reader = new BufferedReader(
                    new InputStreamReader(conn.getInputStream(), StandardCharsets.UTF_8))) {
                StringBuilder sb = new StringBuilder();
                String line;
                while ((line = reader.readLine()) != null) {
                    sb.append(line).append('\n');
                }
                return sb.toString();
            }
        } catch (Exception e) {
            Log.e(TAG, "İçerik indirilemedi: " + urlStr, e);
            return null;
        } finally {
            if (conn != null) {
                conn.disconnect();
            }
        }
    }

    private static String readAssetText(Context context, String assetName) throws Exception {
        try (InputStream is = context.getAssets().open(assetName)) {
            byte[] buffer = new byte[is.available()];
            int offset = 0;
            while (offset < buffer.length) {
                int read = is.read(buffer, offset, buffer.length - offset);
                if (read == -1) break;
                offset += read;
            }
            return new String(buffer, 0, offset, StandardCharsets.UTF_8);
        }
    }

    private static String readFileText(File file) {
        try (FileInputStream fis = new FileInputStream(file)) {
            byte[] data = new byte[(int) file.length()];
            int offset = 0;
            while (offset < data.length) {
                int read = fis.read(data, offset, data.length - offset);
                if (read == -1) break;
                offset += read;
            }
            return new String(data, 0, offset, StandardCharsets.UTF_8);
        } catch (Exception e) {
            return null;
        }
    }

    private static void writeFileText(File file, String content) {
        try (FileOutputStream fos = new FileOutputStream(file)) {
            fos.write(content.getBytes(StandardCharsets.UTF_8));
        } catch (Exception e) {
            Log.w(TAG, "Önbelleğe yazılamadı", e);
        }
    }
}
