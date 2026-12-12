package com.korkutsoftware.hilalim;

import android.Manifest;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.Drawable;
import android.location.Address;
import android.location.Geocoder;
import android.location.Location;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.drawable.DrawableCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.gms.tasks.CancellationTokenSource;
import com.google.android.material.button.MaterialButtonToggleGroup;
import com.google.android.material.card.MaterialCardView;
import com.korkutsoftware.hilalim.api.OverpassApiService;
import com.korkutsoftware.hilalim.api.OverpassResponse;
import com.korkutsoftware.hilalim.util.AppCalculators;
import com.korkutsoftware.hilalim.util.LocationHelper;

import org.osmdroid.config.Configuration;
import org.osmdroid.tileprovider.tilesource.TileSourceFactory;
import org.osmdroid.util.BoundingBox;
import org.osmdroid.util.GeoPoint;
import org.osmdroid.views.MapView;
import org.osmdroid.views.overlay.Marker;
import org.osmdroid.views.overlay.Polygon;

import java.io.File;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class YakinCamilerActivity extends BaseActivity {

    private static final int MODE_SPLIT = 0;
    private static final int MODE_MAP = 1;
    private static final int MODE_LIST = 2;

    private RecyclerView rvMosques;
    private ProgressBar progressBar;
    private View layoutEmptyError;
    private TextView txtEmptyError, txtSubtitle, txtMosquesCount;
    private MaterialCardView cardOsmMap, cardSelectedMosque;
    private TextView txtSelectedMosqueName, txtSelectedMosqueMeta;
    private MapView osmMap;

    private final List<MosqueItem> mosqueItems = new ArrayList<>();
    private final List<Marker> mosqueMarkers = new ArrayList<>();
    private MosqueAdapter adapter;

    private int currentMode = MODE_SPLIT;
    private int selectedIndex = -1;
    private double userLat = 41.0186;
    private double userLng = 28.9499;
    private String lastLocationKey = "";

    private Drawable iconMosqueNormal;
    private Drawable iconMosqueSelected;
    private Drawable iconUserPin;

    private Call<OverpassResponse> activeCall;
    private CancellationTokenSource gpsCancelSource;
    private final ExecutorService executor = Executors.newSingleThreadExecutor();
    private final Handler mainHandler = new Handler(Looper.getMainLooper());

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        Context appCtx = getApplicationContext();
        File osmBase = new File(appCtx.getCacheDir(), "osmdroid");
        Configuration.getInstance().setOsmdroidBasePath(osmBase);
        Configuration.getInstance().setOsmdroidTileCache(new File(osmBase, "tiles"));
        Configuration.getInstance().setUserAgentValue(appCtx.getPackageName());

        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_yakin_camiler);
        applySystemBarInsets(findViewById(android.R.id.content));

        initMarkerIcons();
        initViews();
        resolveAndLoadMosques(false);
    }

    private void initViews() {
        findViewById(R.id.btn_back).setOnClickListener(v -> finish());
        findViewById(R.id.btn_open_external_maps).setOnClickListener(v -> openGoogleMapsSearch());
        findViewById(R.id.btn_maps_fallback).setOnClickListener(v -> openGoogleMapsSearch());
        findViewById(R.id.btn_retry_mosques).setOnClickListener(v -> resolveAndLoadMosques(false));
        findViewById(R.id.btn_refresh_gps).setOnClickListener(v -> refreshGpsOrOpenPicker());
        findViewById(R.id.fab_recenter_mosques).setOnClickListener(v -> recenterMapToUser());
        findViewById(R.id.btn_selected_mosque_go).setOnClickListener(v -> {
            if (selectedIndex >= 0 && selectedIndex < mosqueItems.size()) {
                openNavigationToMosque(mosqueItems.get(selectedIndex));
            }
        });

        rvMosques = findViewById(R.id.rv_mosques);
        progressBar = findViewById(R.id.progress_loading);
        layoutEmptyError = findViewById(R.id.layout_empty_error);
        txtEmptyError = findViewById(R.id.txt_empty_error);
        txtSubtitle = findViewById(R.id.txt_mosques_subtitle);
        txtMosquesCount = findViewById(R.id.txt_mosques_count);
        cardOsmMap = findViewById(R.id.card_osm_map);
        cardSelectedMosque = findViewById(R.id.card_selected_mosque);
        txtSelectedMosqueName = findViewById(R.id.txt_selected_mosque_name);
        txtSelectedMosqueMeta = findViewById(R.id.txt_selected_mosque_meta);
        osmMap = findViewById(R.id.osm_mosques_map);

        if (osmMap != null) {
            osmMap.setTileSource(TileSourceFactory.MAPNIK);
            osmMap.setMultiTouchControls(true);
        }

        rvMosques.setLayoutManager(new LinearLayoutManager(this));
        adapter = new MosqueAdapter(mosqueItems);
        rvMosques.setAdapter(adapter);

        MaterialButtonToggleGroup toggleGroup = findViewById(R.id.toggle_mosques_mode);
        if (toggleGroup != null) {
            toggleGroup.addOnButtonCheckedListener((group, checkedId, isChecked) -> {
                if (!isChecked) return;
                if (checkedId == R.id.btn_mode_map) {
                    applyViewMode(MODE_MAP);
                } else if (checkedId == R.id.btn_mode_list) {
                    applyViewMode(MODE_LIST);
                } else {
                    applyViewMode(MODE_SPLIT);
                }
            });
        }
    }

    private void applyViewMode(int mode) {
        currentMode = mode;
        ConstraintLayout.LayoutParams mapLp = (ConstraintLayout.LayoutParams) cardOsmMap.getLayoutParams();
        float density = getResources().getDisplayMetrics().density;

        if (mode == MODE_MAP) {
            cardOsmMap.setVisibility(View.VISIBLE);
            mapLp.height = 0;
            mapLp.bottomToTop = R.id.btn_maps_fallback;
            mapLp.bottomMargin = Math.round(8 * density);
            cardOsmMap.setLayoutParams(mapLp);

            rvMosques.setVisibility(View.GONE);
            updateSelectedMosqueOverlay();
            if (osmMap != null) osmMap.onResume();
        } else if (mode == MODE_LIST) {
            cardOsmMap.setVisibility(View.GONE);
            cardSelectedMosque.setVisibility(View.GONE);
            if (osmMap != null) osmMap.onPause();
            if (!mosqueItems.isEmpty()) {
                rvMosques.setVisibility(View.VISIBLE);
            }
        } else {
            cardOsmMap.setVisibility(View.VISIBLE);
            mapLp.height = Math.round(220 * density);
            mapLp.bottomToTop = ConstraintLayout.LayoutParams.UNSET;
            mapLp.bottomMargin = 0;
            cardOsmMap.setLayoutParams(mapLp);

            cardSelectedMosque.setVisibility(View.GONE);
            if (!mosqueItems.isEmpty()) {
                rvMosques.setVisibility(View.VISIBLE);
            }
            if (osmMap != null) osmMap.onResume();
        }
    }

    private void refreshGpsOrOpenPicker() {
        boolean hasPerm = ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED
                || ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED;
        if (!hasPerm || !LocationHelper.isLocationEnabled(this)) {
            startActivity(new Intent(this, LocationActivity.class));
            return;
        }

        if (gpsCancelSource != null) {
            gpsCancelSource.cancel();
        }
        gpsCancelSource = new CancellationTokenSource();
        showLoadingState();

        LocationHelper.fetchCurrentLocation(this, gpsCancelSource, new LocationHelper.LocationResultCallback() {
            @Override
            public void onLocationFound(Location location) {
                if (isFinishing() || isDestroyed()) return;
                resolveAndLoadMosques(true);
            }

            @Override
            public void onLocationFailed() {
                if (isFinishing() || isDestroyed()) return;
                resolveAndLoadMosques(false);
            }
        });
    }

    private void resolveAndLoadMosques(boolean forceReload) {
        SharedPreferences prefs = getSharedPreferences("hilalim_prefs", MODE_PRIVATE);
        float lat = prefs.getFloat("last_lat", 0f);
        float lng = prefs.getFloat("last_lng", 0f);
        String city = prefs.getString("last_city", null);
        String district = prefs.getString("last_district", null);

        String locKey = lat + "," + lng + "|" + city + "|" + district;
        if (!forceReload && locKey.equals(lastLocationKey) && !mosqueItems.isEmpty()) {
            return;
        }
        lastLocationKey = locKey;

        showLoadingState();

        if (lat != 0f && lng != 0f) {
            userLat = lat;
            userLng = lng;
            String label = (city != null && district != null) ? (district + ", " + city) : null;
            updateLocationHeader(label);
            renderBaseMap();
            fetchMosquesFromOverpass(0);
            return;
        }

        if (city != null && district != null) {
            updateLocationHeader(district + ", " + city);
            Context appCtx = getApplicationContext();
            executor.execute(() -> {
                double resolvedLat = 41.0186;
                double resolvedLng = 28.9499;
                try {
                    Geocoder geocoder = new Geocoder(appCtx, Locale.getDefault());
                    List<Address> addresses = geocoder.getFromLocationName(district + ", " + city + ", Turkey", 1);
                    if (addresses != null && !addresses.isEmpty()) {
                        resolvedLat = addresses.get(0).getLatitude();
                        resolvedLng = addresses.get(0).getLongitude();
                    }
                } catch (Exception ignored) {
                }
                final double fLat = resolvedLat;
                final double fLng = resolvedLng;
                mainHandler.post(() -> {
                    if (isFinishing() || isDestroyed()) return;
                    userLat = fLat;
                    userLng = fLng;
                    renderBaseMap();
                    fetchMosquesFromOverpass(0);
                });
            });
            return;
        }

        userLat = 41.0186;
        userLng = 28.9499;
        updateLocationHeader(null);
        renderBaseMap();
        fetchMosquesFromOverpass(0);
    }

    private void updateLocationHeader(String label) {
        if (txtSubtitle == null) return;
        if (label != null && !label.isEmpty()) {
            txtSubtitle.setText(getString(R.string.mosques_radius_info) + " (" + label + ")");
        } else {
            txtSubtitle.setText(R.string.mosques_radius_info);
        }
    }

    private void showLoadingState() {
        progressBar.setVisibility(View.VISIBLE);
        layoutEmptyError.setVisibility(View.GONE);
        rvMosques.setVisibility(View.GONE);
        txtMosquesCount.setVisibility(View.GONE);
        cardSelectedMosque.setVisibility(View.GONE);
    }

    private void fetchMosquesFromOverpass(int mirrorIndex) {
        if (mirrorIndex >= OverpassApiService.MIRRORS.length) {
            progressBar.setVisibility(View.GONE);
            showError(R.string.mosques_load_error);
            return;
        }

        if (activeCall != null) {
            activeCall.cancel();
        }

        String query = String.format(
                Locale.US,
                "[out:json][timeout:15];nwr[\"amenity\"=\"place_of_worship\"][\"religion\"=\"muslim\"](around:3000,%.6f,%.6f);out center;",
                userLat, userLng
        );

        String baseUrl = OverpassApiService.MIRRORS[mirrorIndex];
        activeCall = OverpassApiService.create(baseUrl).searchMosques(query);
        activeCall.enqueue(new Callback<OverpassResponse>() {
            @Override
            public void onResponse(@NonNull Call<OverpassResponse> call, @NonNull Response<OverpassResponse> response) {
                if (isFinishing() || isDestroyed()) return;
                if (!response.isSuccessful() || response.body() == null || response.body().elements == null) {
                    fetchMosquesFromOverpass(mirrorIndex + 1);
                    return;
                }

                List<MosqueItem> parsed = parseAndDeduplicate(response.body().elements);
                progressBar.setVisibility(View.GONE);

                if (parsed.isEmpty()) {
                    mosqueItems.clear();
                    adapter.notifyDataSetChanged();
                    showError(R.string.mosques_empty);
                    return;
                }

                Collections.sort(parsed, Comparator.comparingDouble(o -> o.distanceMeters));
                mosqueItems.clear();
                mosqueItems.addAll(parsed);
                selectedIndex = 0;

                txtMosquesCount.setText(getString(R.string.mosques_count_format, mosqueItems.size()));
                txtMosquesCount.setVisibility(View.VISIBLE);
                layoutEmptyError.setVisibility(View.GONE);
                if (currentMode != MODE_MAP) {
                    rvMosques.setVisibility(View.VISIBLE);
                }
                adapter.notifyDataSetChanged();

                renderMosquesOnMap();
                updateSelectedMosqueOverlay();
            }

            @Override
            public void onFailure(@NonNull Call<OverpassResponse> call, @NonNull Throwable t) {
                if (call.isCanceled() || isFinishing() || isDestroyed()) return;
                fetchMosquesFromOverpass(mirrorIndex + 1);
            }
        });
    }

    private List<MosqueItem> parseAndDeduplicate(List<OverpassResponse.Element> elements) {
        List<MosqueItem> list = new ArrayList<>();
        for (OverpassResponse.Element el : elements) {
            double mLat = el.resolveLat();
            double mLon = el.resolveLon();
            if (mLat == 0.0 && mLon == 0.0) continue;

            String rawName = el.tags != null ? el.tags.get("name") : null;
            String name = !TextUtils.isEmpty(rawName)
                    ? rawName.trim()
                    : getString(R.string.mosque_default_name);

            if (isDuplicate(list, name, mLat, mLon)) {
                continue;
            }

            String address = extractAddress(el.tags);
            double dist = AppCalculators.calculateDistanceMeters(userLat, userLng, mLat, mLon);
            list.add(new MosqueItem(name, address, mLat, mLon, dist));
        }
        return list;
    }

    private boolean isDuplicate(List<MosqueItem> existing, String name, double lat, double lng) {
        for (MosqueItem item : existing) {
            double gap = AppCalculators.calculateDistanceMeters(item.lat, item.lng, lat, lng);
            if (gap < 35.0 && item.name.equalsIgnoreCase(name)) {
                return true;
            }
        }
        return false;
    }

    private String extractAddress(Map<String, String> tags) {
        if (tags == null) return "";
        String street = tags.get("addr:street");
        String suburb = tags.get("addr:suburb");
        if (TextUtils.isEmpty(suburb)) suburb = tags.get("addr:neighbourhood");
        String district = tags.get("addr:district");

        List<String> parts = new ArrayList<>();
        if (!TextUtils.isEmpty(street)) parts.add(street);
        if (!TextUtils.isEmpty(suburb)) parts.add(suburb);
        else if (!TextUtils.isEmpty(district)) parts.add(district);
        return TextUtils.join(", ", parts);
    }

    private void renderBaseMap() {
        if (osmMap == null) return;
        osmMap.getOverlays().clear();
        mosqueMarkers.clear();

        GeoPoint userPoint = new GeoPoint(userLat, userLng);

        Polygon radiusCircle = new Polygon(osmMap);
        radiusCircle.setPoints(Polygon.pointsAsCircle(userPoint, 3000.0));
        radiusCircle.getFillPaint().setColor(Color.parseColor("#14D4AF37"));
        radiusCircle.getOutlinePaint().setColor(Color.parseColor("#66D4AF37"));
        radiusCircle.getOutlinePaint().setStrokeWidth(3f);
        osmMap.getOverlays().add(radiusCircle);

        Marker userMarker = new Marker(osmMap);
        userMarker.setPosition(userPoint);
        userMarker.setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_CENTER);
        userMarker.setIcon(iconUserPin);
        userMarker.setTitle(getString(R.string.qibla_user_marker));
        osmMap.getOverlays().add(userMarker);

        osmMap.getController().setZoom(15.0);
        osmMap.getController().setCenter(userPoint);
        osmMap.invalidate();
    }

    private void renderMosquesOnMap() {
        if (osmMap == null) return;
        renderBaseMap();

        List<GeoPoint> pointsForBounds = new ArrayList<>();
        pointsForBounds.add(new GeoPoint(userLat, userLng));

        for (int i = 0; i < mosqueItems.size(); i++) {
            MosqueItem item = mosqueItems.get(i);
            GeoPoint point = new GeoPoint(item.lat, item.lng);
            if (i < 5) {
                pointsForBounds.add(point);
            }

            Marker marker = new Marker(osmMap);
            marker.setPosition(point);
            marker.setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_CENTER);
            marker.setIcon(i == selectedIndex ? iconMosqueSelected : iconMosqueNormal);
            marker.setTitle(item.name);
            marker.setSnippet(formatDistance(item.distanceMeters));

            final int index = i;
            marker.setOnMarkerClickListener((m, mapView) -> {
                selectMosque(index, true, true);
                return true;
            });

            mosqueMarkers.add(marker);
            osmMap.getOverlays().add(marker);
        }

        if (pointsForBounds.size() > 1) {
            osmMap.post(() -> {
                if (osmMap == null || isFinishing() || isDestroyed()) return;
                try {
                    BoundingBox box = BoundingBox.fromGeoPoints(pointsForBounds);
                    osmMap.zoomToBoundingBox(box, true, 72);
                } catch (Exception ignored) {
                    recenterMapToUser();
                }
            });
        }
        osmMap.invalidate();
    }

    private void selectMosque(int index, boolean animateMap, boolean scrollList) {
        if (index < 0 || index >= mosqueItems.size()) return;
        int prev = selectedIndex;
        selectedIndex = index;

        if (prev >= 0 && prev < mosqueMarkers.size()) {
            mosqueMarkers.get(prev).setIcon(iconMosqueNormal);
        }
        if (selectedIndex < mosqueMarkers.size()) {
            Marker current = mosqueMarkers.get(selectedIndex);
            current.setIcon(iconMosqueSelected);
            current.showInfoWindow();
        }

        if (animateMap && osmMap != null) {
            MosqueItem item = mosqueItems.get(selectedIndex);
            osmMap.getController().animateTo(new GeoPoint(item.lat, item.lng), 16.5, 450L);
            osmMap.invalidate();
        }

        if (prev >= 0) adapter.notifyItemChanged(prev);
        adapter.notifyItemChanged(selectedIndex);

        if (scrollList && currentMode != MODE_MAP) {
            rvMosques.smoothScrollToPosition(selectedIndex);
        }
        updateSelectedMosqueOverlay();
    }

    private void updateSelectedMosqueOverlay() {
        if (currentMode != MODE_MAP || selectedIndex < 0 || selectedIndex >= mosqueItems.size()) {
            cardSelectedMosque.setVisibility(View.GONE);
            return;
        }
        MosqueItem item = mosqueItems.get(selectedIndex);
        txtSelectedMosqueName.setText(item.name);
        int walkMins = AppCalculators.estimateWalkingMinutes(item.distanceMeters);
        txtSelectedMosqueMeta.setText(formatDistance(item.distanceMeters) + " • " + getString(R.string.mosques_walk_format, walkMins));
        cardSelectedMosque.setVisibility(View.VISIBLE);
    }

    private void recenterMapToUser() {
        if (osmMap == null) return;
        osmMap.getController().animateTo(new GeoPoint(userLat, userLng), 15.5, 450L);
    }

    private void initMarkerIcons() {
        iconMosqueNormal = createMosqueMarkerDrawable(
                Color.parseColor("#0F2922"),
                Color.parseColor("#D4AF37"),
                Color.WHITE,
                36
        );
        iconMosqueSelected = createMosqueMarkerDrawable(
                Color.parseColor("#D4AF37"),
                Color.WHITE,
                Color.parseColor("#1D2021"),
                42
        );
        iconUserPin = createUserDotDrawable();
    }

    private Drawable createMosqueMarkerDrawable(int bgColor, int strokeColor, int iconTint, int sizeDp) {
        float density = getResources().getDisplayMetrics().density;
        int sizePx = Math.round(sizeDp * density);
        Bitmap bmp = Bitmap.createBitmap(sizePx, sizePx, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(bmp);

        float cx = sizePx / 2f;
        float cy = sizePx / 2f;
        float radius = (sizePx / 2f) - (2f * density);

        Paint fillPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        fillPaint.setColor(bgColor);
        canvas.drawCircle(cx, cy, radius, fillPaint);

        Paint strokePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        strokePaint.setStyle(Paint.Style.STROKE);
        strokePaint.setStrokeWidth(2.2f * density);
        strokePaint.setColor(strokeColor);
        canvas.drawCircle(cx, cy, radius, strokePaint);

        Drawable mosque = ContextCompat.getDrawable(this, R.drawable.ic_mosque);
        if (mosque != null) {
            Drawable wrapped = DrawableCompat.wrap(mosque.mutate());
            DrawableCompat.setTint(wrapped, iconTint);
            int pad = Math.round(sizePx * 0.24f);
            wrapped.setBounds(pad, pad, sizePx - pad, sizePx - pad);
            wrapped.draw(canvas);
        }
        return new BitmapDrawable(getResources(), bmp);
    }

    private Drawable createUserDotDrawable() {
        float density = getResources().getDisplayMetrics().density;
        int sizePx = Math.round(22 * density);
        Bitmap bmp = Bitmap.createBitmap(sizePx, sizePx, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(bmp);

        float cx = sizePx / 2f;
        float cy = sizePx / 2f;

        Paint outer = new Paint(Paint.ANTI_ALIAS_FLAG);
        outer.setColor(Color.WHITE);
        canvas.drawCircle(cx, cy, sizePx / 2f - density, outer);

        Paint inner = new Paint(Paint.ANTI_ALIAS_FLAG);
        inner.setColor(Color.parseColor("#1A73E8"));
        canvas.drawCircle(cx, cy, sizePx / 2f - (3.5f * density), inner);

        return new BitmapDrawable(getResources(), bmp);
    }

    private void showError(int msgRes) {
        if (currentMode == MODE_MAP) {
            MaterialButtonToggleGroup toggleGroup = findViewById(R.id.toggle_mosques_mode);
            if (toggleGroup != null) {
                toggleGroup.check(R.id.btn_mode_split);
            } else {
                applyViewMode(MODE_SPLIT);
            }
        }
        rvMosques.setVisibility(View.GONE);
        txtEmptyError.setText(msgRes);
        layoutEmptyError.setVisibility(View.VISIBLE);
    }

    private String formatDistance(double distanceMeters) {
        return distanceMeters >= 1000.0
                ? String.format(Locale.getDefault(), "%.1f km", distanceMeters / 1000.0)
                : String.format(Locale.getDefault(), "%.0f m", distanceMeters);
    }

    private void openGoogleMapsSearch() {
        String geoUri = String.format(Locale.US, "geo:%.6f,%.6f?q=cami", userLat, userLng);
        try {
            Intent mapIntent = new Intent(Intent.ACTION_VIEW, Uri.parse(geoUri));
            mapIntent.setPackage("com.google.android.apps.maps");
            if (mapIntent.resolveActivity(getPackageManager()) != null) {
                startActivity(mapIntent);
                return;
            }
        } catch (Exception ignored) {
        }
        String webUrl = String.format(Locale.US, "https://www.google.com/maps/search/cami/@%.6f,%.6f,15z", userLat, userLng);
        startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(webUrl)));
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

    @Override
    protected void onResume() {
        super.onResume();
        if (osmMap != null && currentMode != MODE_LIST) {
            osmMap.onResume();
        }
        resolveAndLoadMosques(false);
    }

    @Override
    protected void onPause() {
        super.onPause();
        if (osmMap != null) {
            osmMap.onPause();
        }
    }

    @Override
    protected void onDestroy() {
        if (activeCall != null) {
            activeCall.cancel();
        }
        if (gpsCancelSource != null) {
            gpsCancelSource.cancel();
        }
        if (osmMap != null) {
            osmMap.onDetach();
            osmMap = null;
        }
        executor.shutdownNow();
        super.onDestroy();
    }

    private static class MosqueItem {
        final String name;
        final String address;
        final double lat, lng, distanceMeters;

        MosqueItem(String name, String address, double lat, double lng, double distanceMeters) {
            this.name = name;
            this.address = address;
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
            holder.badgeNearest.setVisibility(position == 0 ? View.VISIBLE : View.GONE);

            if (!TextUtils.isEmpty(item.address)) {
                holder.txtAddress.setText(item.address);
                holder.txtAddress.setVisibility(View.VISIBLE);
            } else {
                holder.txtAddress.setVisibility(View.GONE);
            }

            holder.txtDistance.setText(formatDistance(item.distanceMeters));
            int walkMins = AppCalculators.estimateWalkingMinutes(item.distanceMeters);
            holder.txtWalk.setText(getString(R.string.mosques_walk_format, walkMins));

            boolean isSelected = (position == selectedIndex);
            float density = getResources().getDisplayMetrics().density;
            holder.card.setStrokeColor(ContextCompat.getColor(
                    YakinCamilerActivity.this,
                    isSelected ? R.color.gold : R.color.card_stroke
            ));
            holder.card.setStrokeWidth(Math.round((isSelected ? 2f : 1f) * density));

            holder.itemView.setOnClickListener(v -> selectMosque(holder.getBindingAdapterPosition(), true, false));
            holder.btnDirections.setOnClickListener(v -> openNavigationToMosque(item));
        }

        @Override
        public int getItemCount() {
            return items.size();
        }

        class ViewHolder extends RecyclerView.ViewHolder {
            final MaterialCardView card;
            final TextView txtName, badgeNearest, txtAddress, txtWalk, txtDistance, btnDirections;

            ViewHolder(View v) {
                super(v);
                card = v.findViewById(R.id.card_mosque_item);
                txtName = v.findViewById(R.id.txt_mosque_name);
                badgeNearest = v.findViewById(R.id.badge_nearest);
                txtAddress = v.findViewById(R.id.txt_mosque_address);
                txtWalk = v.findViewById(R.id.txt_mosque_walk);
                txtDistance = v.findViewById(R.id.txt_mosque_distance);
                btnDirections = v.findViewById(R.id.btn_mosque_directions);
            }
        }
    }
}
