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
