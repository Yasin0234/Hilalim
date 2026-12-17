package com.korkutsoftware.hilalim;

import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.activity.OnBackPressedCallback;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import com.korkutsoftware.hilalim.util.ShareCardHelper;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.Executors;

public class DualarActivity extends BaseActivity {

    private final List<DuaItem> allDuas = new ArrayList<>();
    private final List<DuaItem> filteredDuas = new ArrayList<>();
    private final List<CategorySummary> allCategories = new ArrayList<>();
    private final List<CategorySummary> filteredCategories = new ArrayList<>();

    private RecyclerView rvCategories;
    private RecyclerView rvDualar;
    private TextView txtHeaderTitle;
    private CategoryAdapter categoryAdapter;
    private DuaAdapter adapter;

    private String selectedCategory = "";
    private String searchQuery = "";
    private boolean showingCategories = true;
    private final Locale trLocale = new Locale("tr");

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_dualar);
        applySystemBarInsets(findViewById(android.R.id.content));

        txtHeaderTitle = findViewById(R.id.txt_header_title);
        rvCategories = findViewById(R.id.rv_categories);
        rvDualar = findViewById(R.id.rv_dualar);

        findViewById(R.id.btn_back).setOnClickListener(v -> handleBackNavigation());
        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                handleBackNavigation();
            }
        });

        selectedCategory = getString(R.string.dualar_all);

        rvCategories.setLayoutManager(new GridLayoutManager(this, 2));
        categoryAdapter = new CategoryAdapter(filteredCategories, cat -> openCategory(cat.name));
        rvCategories.setAdapter(categoryAdapter);

        rvDualar.setLayoutManager(new LinearLayoutManager(this));
        adapter = new DuaAdapter(filteredDuas);
        rvDualar.setAdapter(adapter);

        EditText etSearch = findViewById(R.id.et_search_dua);
        etSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                searchQuery = s != null ? s.toString().toLowerCase(trLocale).trim() : "";
                applyFilter();
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });

        loadDuasAsync();
    }

    private void loadDuasAsync() {
        Handler mainHandler = new Handler(Looper.getMainLooper());
        Executors.newSingleThreadExecutor().execute(() -> {
            List<DuaItem> loaded = readDuasFromAssets(this);
            mainHandler.post(() -> {
                if (isFinishing() || isDestroyed() || loaded == null) return;
                allDuas.clear();
                allDuas.addAll(loaded);
                buildCategories();
                showCategoriesView();
            });
        });
    }

    public static List<DuaItem> readDuasFromAssets(Context context) {
        try (InputStream is = context.getAssets().open("dualar.json")) {
            int size = is.available();
            byte[] buffer = new byte[size];
            int offset = 0;
            while (offset < size) {
                int read = is.read(buffer, offset, size - offset);
                if (read == -1) break;
                offset += read;
            }
            String json = new String(buffer, 0, offset, StandardCharsets.UTF_8);
            List<DuaItem> list = new Gson().fromJson(json, new TypeToken<List<DuaItem>>() {}.getType());
            return list != null ? list : new ArrayList<>();
        } catch (IOException e) {
            e.printStackTrace();
            return new ArrayList<>();
        }
    }

    private void buildCategories() {
        Map<String, Integer> counts = new LinkedHashMap<>();
        for (DuaItem item : allDuas) {
            if (item.category != null && !item.category.trim().isEmpty()) {
                Integer current = counts.get(item.category);
                counts.put(item.category, current == null ? 1 : current + 1);
            }
        }
        allCategories.clear();
        for (Map.Entry<String, Integer> e : counts.entrySet()) {
            allCategories.add(new CategorySummary(e.getKey(), e.getValue(), resolveCategoryIcon(e.getKey())));
        }
        filteredCategories.clear();
        filteredCategories.addAll(allCategories);
        categoryAdapter.notifyDataSetChanged();
    }

    private void openCategory(String categoryName) {
        selectedCategory = categoryName;
        showingCategories = false;
        txtHeaderTitle.setText(categoryName);
        rvCategories.setVisibility(View.GONE);
        rvDualar.setVisibility(View.VISIBLE);
        applyFilter();
        rvDualar.scrollToPosition(0);
    }

    private void showCategoriesView() {
        selectedCategory = getString(R.string.dualar_all);
        showingCategories = true;
        txtHeaderTitle.setText(R.string.dualar_title);
        rvDualar.setVisibility(View.GONE);
        rvCategories.setVisibility(View.VISIBLE);
        applyFilter();
    }

    private void handleBackNavigation() {
        if (!showingCategories) {
            showCategoriesView();
        } else {
            finish();
        }
    }

    private int resolveCategoryIcon(String category) {
        String lower = category.toLowerCase(trLocale);
        if (lower.contains("kur'an") || lower.contains("kur’an") || lower.contains("hatim") || lower.contains("sure")) {
            return R.drawable.ic_cat_kuran;
        } else if (lower.contains("hac ") || lower.contains("umre") || lower.contains("yolculuk")) {
            return R.drawable.ic_cat_hac;
        } else if (lower.contains("namaz") || lower.contains("ibadet") || lower.contains("teheccüd")) {
            return R.drawable.ic_cat_namaz;
        } else if (lower.contains("anne") || lower.contains("baba") || lower.contains("evlilik")
                || lower.contains("aile") || lower.contains("çocuk") || lower.contains("evlat")) {
            return R.drawable.ic_cat_aile;
        } else if (lower.contains("af ") || lower.contains("tövbe") || lower.contains("şükür") || lower.contains("hamd")) {
            return R.drawable.ic_cat_tovbe;
        } else if (lower.contains("rızık") || lower.contains("bereket") || lower.contains("yağmur") || lower.contains("ticaret")) {
            return R.drawable.ic_cat_rizik;
        } else if (lower.contains("şifa") || lower.contains("sağlık") || lower.contains("korunma") || lower.contains("nazar")) {
            return R.drawable.ic_cat_sifa;
        } else if (lower.contains("ramazan") || lower.contains("kadir") || lower.contains("berat")
                || lower.contains("regaip") || lower.contains("mevlid") || lower.contains("miraç")
                || lower.contains("cuma") || lower.contains("bayram") || lower.contains("aşure")) {
            return R.drawable.ic_cat_kandil;
        } else if (lower.contains("yemek")) {
            return R.drawable.ic_cat_yemek;
        } else if (lower.contains("vefat") || lower.contains("kabir")) {
            return R.drawable.ic_cat_kabir;
        } else if (lower.contains("günlük") || lower.contains("uyku")) {
            return R.drawable.ic_cat_gunluk;
        } else if (lower.contains("huzur") || lower.contains("hidayet") || lower.contains("karar") || lower.contains("sıkıntı")) {
            return R.drawable.ic_cat_huzur;
        }
        return R.drawable.ic_dua_hands;
    }

    private void applyFilter() {
        if (showingCategories) {
            filteredCategories.clear();
            for (CategorySummary cat : allCategories) {
                if (searchQuery.isEmpty() || cat.name.toLowerCase(trLocale).contains(searchQuery)) {
                    filteredCategories.add(cat);
                }
            }
            categoryAdapter.notifyDataSetChanged();
            return;
        }

        String allLabel = getString(R.string.dualar_all);
        filteredDuas.clear();
        for (DuaItem item : allDuas) {
            boolean matchesCat = selectedCategory.equals(allLabel) || selectedCategory.equals(item.category);
            if (!matchesCat) continue;

            if (searchQuery.isEmpty()) {
                filteredDuas.add(item);
            } else {
                String haystack = ((item.title != null ? item.title : "") + " "
                        + (item.category != null ? item.category : "") + " "
                        + (item.okunus != null ? item.okunus : "") + " "
                        + (item.anlam != null ? item.anlam : "")).toLowerCase(trLocale);
                if (haystack.contains(searchQuery)) {
                    filteredDuas.add(item);
                }
            }
        }
        adapter.notifyDataSetChanged();
    }

    public static class DuaItem {
        public int id;
        public String category;
        public String title;
        public String arabic;
        public String okunus;
        public String anlam;
        public String kaynak;
        @com.google.gson.annotations.SerializedName("not")
        public String note;
    }

    private static class CategorySummary {
        final String name;
        final int count;
        final int iconRes;

        CategorySummary(String name, int count, int iconRes) {
            this.name = name;
            this.count = count;
            this.iconRes = iconRes;
        }
    }

    private interface OnCategoryClickListener {
        void onCategoryClick(CategorySummary category);
    }

    private static class CategoryAdapter extends RecyclerView.Adapter<CategoryAdapter.ViewHolder> {
        private final List<CategorySummary> items;
        private final OnCategoryClickListener listener;

        CategoryAdapter(List<CategorySummary> items, OnCategoryClickListener listener) {
            this.items = items;
            this.listener = listener;
        }

        @NonNull
        @Override
        public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_dua_category, parent, false);
            return new ViewHolder(v);
        }

        @Override
        public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
            CategorySummary cat = items.get(position);
            holder.txtName.setText(cat.name);
            holder.txtCount.setText(cat.count + " dua");
            holder.imgIcon.setImageResource(cat.iconRes);
            holder.itemView.setOnClickListener(v -> listener.onCategoryClick(cat));
        }

        @Override
        public int getItemCount() {
            return items.size();
        }

        static class ViewHolder extends RecyclerView.ViewHolder {
            ImageView imgIcon;
            TextView txtName, txtCount;

            ViewHolder(View v) {
                super(v);
                imgIcon = v.findViewById(R.id.img_cat_icon);
                txtName = v.findViewById(R.id.txt_cat_name);
                txtCount = v.findViewById(R.id.txt_cat_count);
            }
        }
    }

    private class DuaAdapter extends RecyclerView.Adapter<DuaAdapter.ViewHolder> {
        private final List<DuaItem> items;

        DuaAdapter(List<DuaItem> items) {
            this.items = items;
        }

        @NonNull
        @Override
        public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_dua, parent, false);
            return new ViewHolder(v);
        }

        @Override
        public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
            DuaItem item = items.get(position);
            holder.txtCategory.setText(item.category);
            holder.txtTitle.setText(item.title);

            if (item.arabic != null && !item.arabic.trim().isEmpty()) {
                holder.txtArabic.setVisibility(View.VISIBLE);
                holder.txtArabic.setText(item.arabic);
            } else {
                holder.txtArabic.setVisibility(View.GONE);
            }

            if (item.okunus != null && !item.okunus.trim().isEmpty()) {
                holder.txtOkunus.setVisibility(View.VISIBLE);
                holder.txtOkunus.setText(getString(R.string.dua_reading_label) + " " + item.okunus);
            } else {
                holder.txtOkunus.setVisibility(View.GONE);
            }

            holder.txtAnlam.setText(getString(R.string.dua_meaning_label) + " " + item.anlam);

            if (item.kaynak != null && !item.kaynak.trim().isEmpty()) {
                holder.txtKaynak.setVisibility(View.VISIBLE);
                holder.txtKaynak.setText(item.kaynak);
            } else {
                holder.txtKaynak.setVisibility(View.GONE);
            }

            if (item.note != null && !item.note.trim().isEmpty()) {
                holder.txtNot.setVisibility(View.VISIBLE);
                holder.txtNot.setText(item.note);
            } else {
                holder.txtNot.setVisibility(View.GONE);
            }

            if (holder.btnShare != null) {
                holder.btnShare.setOnClickListener(v -> ShareCardHelper.showShareOptionsDialog(
                        DualarActivity.this,
                        item.title,
                        item.arabic,
                        item.anlam,
                        item.kaynak
                ));
            }

            holder.btnCopy.setOnClickListener(v -> {
                String fullText = item.title + "\n\n" + item.arabic + "\n\n" + item.okunus + "\n\n" + item.anlam
                        + (item.kaynak != null && !item.kaynak.trim().isEmpty() ? "\n(" + item.kaynak + ")" : "");
                ClipboardManager clipboard = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
                if (clipboard != null) {
                    clipboard.setPrimaryClip(ClipData.newPlainText(item.title, fullText));
                    Toast.makeText(DualarActivity.this, R.string.dua_copied, Toast.LENGTH_SHORT).show();
                }
            });
        }

        @Override
        public int getItemCount() {
            return items.size();
        }

        class ViewHolder extends RecyclerView.ViewHolder {
            TextView txtCategory, txtTitle, txtArabic, txtOkunus, txtAnlam, txtNot, txtKaynak;
            ImageView btnCopy, btnShare;

            ViewHolder(View v) {
                super(v);
                txtCategory = v.findViewById(R.id.txt_dua_category);
                txtTitle = v.findViewById(R.id.txt_dua_title);
                txtArabic = v.findViewById(R.id.txt_dua_arabic);
                txtOkunus = v.findViewById(R.id.txt_dua_okunus);
                txtAnlam = v.findViewById(R.id.txt_dua_anlam);
                txtNot = v.findViewById(R.id.txt_dua_not);
                txtKaynak = v.findViewById(R.id.txt_dua_kaynak);
                btnShare = v.findViewById(R.id.btn_share_dua);
                btnCopy = v.findViewById(R.id.btn_copy_dua);
            }
        }
    }
}
