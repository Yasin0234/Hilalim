package com.korkutsoftware.hilalim;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.hardware.GeomagneticField;
import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import android.location.Address;
import android.location.Geocoder;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.VibrationEffect;
import android.os.Vibrator;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;

import com.google.android.material.button.MaterialButtonToggleGroup;
import com.google.android.material.card.MaterialCardView;
import com.korkutsoftware.hilalim.util.AppCalculators;

import org.osmdroid.config.Configuration;
import org.osmdroid.tileprovider.tilesource.TileSourceFactory;
import org.osmdroid.util.GeoPoint;
import org.osmdroid.views.MapView;
import org.osmdroid.views.overlay.Marker;
import org.osmdroid.views.overlay.Polyline;

import java.io.File;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.Executors;

public class KibleFragment extends Fragment implements SensorEventListener {

    private View compassView, qiblaIndicator, compassCard, mapCard;
    private TextView txtDegree, txtLocationInfo, txtQiblaStatus, txtCalibrationTitle, txtCalibrationDesc;
    private MaterialCardView calibrationCard;
    private MapView qiblaMap;

    private SensorManager sensorManager;
    private Sensor accelerometer, magnetometer;

    private float[] gravity = new float[3];
    private float[] geomagnetic = new float[3];
    private boolean hasGravity = false;
    private boolean hasGeomagnetic = false;

    private float qiblaDegree = 0f;
    private float magneticDeclination = 0f;
    private boolean wasAligned = false;
    private boolean mapMode = false;
    private double resolvedLat = 0.0;
    private double resolvedLng = 0.0;
    private static final float ALPHA = 0.15f;

    public KibleFragment() {
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        Context ctx = requireContext().getApplicationContext();
        File osmBase = new File(ctx.getCacheDir(), "osmdroid");
        Configuration.getInstance().setOsmdroidBasePath(osmBase);
        Configuration.getInstance().setOsmdroidTileCache(new File(osmBase, "tiles"));
        Configuration.getInstance().setUserAgentValue(ctx.getPackageName());
        return inflater.inflate(R.layout.fragment_kible, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        compassCard = view.findViewById(R.id.compass_card);
        mapCard = view.findViewById(R.id.map_card);
        compassView = view.findViewById(R.id.compass_area);
        qiblaIndicator = view.findViewById(R.id.qibla_indicator);
        txtDegree = view.findViewById(R.id.degree_label);
        txtLocationInfo = view.findViewById(R.id.qibla_subtitle);
        txtQiblaStatus = view.findViewById(R.id.txt_qibla_status);
        calibrationCard = view.findViewById(R.id.calibration_card);
        txtCalibrationTitle = view.findViewById(R.id.txt_calibration_title);
        txtCalibrationDesc = view.findViewById(R.id.txt_calibration_desc);
        qiblaMap = view.findViewById(R.id.qibla_map);

        setupMapView();

        MaterialButtonToggleGroup toggleGroup = view.findViewById(R.id.toggle_qibla_mode);
        if (toggleGroup != null) {
            toggleGroup.addOnButtonCheckedListener((group, checkedId, isChecked) -> {
                if (!isChecked) return;
                switchMode(checkedId == R.id.btn_mode_map);
            });
        }

        View fabRecenter = view.findViewById(R.id.fab_recenter_map);
        if (fabRecenter != null) {
            fabRecenter.setOnClickListener(v -> recenterMap());
        }

        view.findViewById(R.id.btn_location).setOnClickListener(v ->
                startActivity(new Intent(getActivity(), LocationActivity.class)));

        sensorManager = (SensorManager) requireActivity().getSystemService(Context.SENSOR_SERVICE);
        if (sensorManager != null) {
            accelerometer = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER);
            magnetometer = sensorManager.getDefaultSensor(Sensor.TYPE_MAGNETIC_FIELD);
        }

        if (accelerometer == null || magnetometer == null) {
            if (txtLocationInfo != null) {
                txtLocationInfo.setText(R.string.qibla_no_sensor);
            }
        }
    }

    private void setupMapView() {
        if (qiblaMap == null) return;
        qiblaMap.setTileSource(TileSourceFactory.MAPNIK);
        qiblaMap.setMultiTouchControls(true);
    }

    private void switchMode(boolean toMap) {
        mapMode = toMap;
        if (compassCard != null) compassCard.setVisibility(toMap ? View.GONE : View.VISIBLE);
        if (calibrationCard != null) calibrationCard.setVisibility(toMap ? View.GONE : View.VISIBLE);
        if (mapCard != null) mapCard.setVisibility(toMap ? View.VISIBLE : View.GONE);

        if (toMap) {
            unregisterCompassSensors();
            if (qiblaMap != null) {
                qiblaMap.onResume();
                drawQiblaOnMap();
            }
        } else {
            if (qiblaMap != null) qiblaMap.onPause();
            registerCompassSensors();
        }
    }

    private void drawQiblaOnMap() {
        if (qiblaMap == null || (resolvedLat == 0.0 && resolvedLng == 0.0)) return;
        qiblaMap.getOverlays().clear();

        GeoPoint userPoint = new GeoPoint(resolvedLat, resolvedLng);
        GeoPoint kaabaPoint = new GeoPoint(AppCalculators.MEKKA_LAT, AppCalculators.MEKKA_LNG);

        Polyline qiblaLine = new Polyline(qiblaMap);
        qiblaLine.setPoints(Arrays.asList(userPoint, kaabaPoint));
        qiblaLine.getOutlinePaint().setColor(Color.parseColor("#D4AF37"));
        qiblaLine.getOutlinePaint().setStrokeWidth(9f);
        qiblaLine.setGeodesic(true);
        qiblaMap.getOverlays().add(qiblaLine);

        Marker userMarker = new Marker(qiblaMap);
        userMarker.setPosition(userPoint);
        userMarker.setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM);
        userMarker.setTitle(getString(R.string.qibla_user_marker));
        qiblaMap.getOverlays().add(userMarker);

        Marker kaabaMarker = new Marker(qiblaMap);
        kaabaMarker.setPosition(kaabaPoint);
        kaabaMarker.setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM);
        kaabaMarker.setTitle(getString(R.string.qibla_kaaba_marker));
        qiblaMap.getOverlays().add(kaabaMarker);

        recenterMap();
        qiblaMap.invalidate();
    }

    private void recenterMap() {
        if (qiblaMap == null || (resolvedLat == 0.0 && resolvedLng == 0.0)) return;
        qiblaMap.getController().setZoom(18.0);
        qiblaMap.getController().animateTo(new GeoPoint(resolvedLat, resolvedLng));
    }

    private void calculateQibla() {
        if (getActivity() == null) return;
        SharedPreferences prefs = requireActivity().getSharedPreferences("hilalim_prefs", Context.MODE_PRIVATE);
        float userLat = prefs.getFloat("last_lat", 0);
        float userLng = prefs.getFloat("last_lng", 0);
        String manualCity = prefs.getString("last_city", null);
        String manualDistrict = prefs.getString("last_district", null);

        if (userLat != 0 && userLng != 0) {
            calculateQiblaForCoords(userLat, userLng);
        } else if (manualCity != null && manualDistrict != null) {
            resolveManualLocationForQibla(manualCity, manualDistrict);
        } else {
            showLocationRequired();
        }
    }

    private void calculateQiblaForCoords(double userLat, double userLng) {
        resolvedLat = userLat;
        resolvedLng = userLng;
        qiblaDegree = AppCalculators.calculateQiblaBearing(userLat, userLng);
        GeomagneticField geoField = new GeomagneticField(
                (float) userLat, (float) userLng, 0f, System.currentTimeMillis());
        magneticDeclination = geoField.getDeclination();

        if (txtLocationInfo != null) {
            txtLocationInfo.setOnClickListener(null);
            txtLocationInfo.setText(getString(R.string.qibla_direction_format, qiblaDegree));
        }

        if (qiblaIndicator != null) {
            qiblaIndicator.setRotation(qiblaDegree);
        }

        if (mapMode) {
            drawQiblaOnMap();
        }
    }

    private void resolveManualLocationForQibla(String city, String district) {
        Context appContext = requireContext().getApplicationContext();
        Executors.newSingleThreadExecutor().execute(() -> {
            try {
                Geocoder geocoder = new Geocoder(appContext, Locale.getDefault());
                List<Address> addresses = geocoder.getFromLocationName(district + ", " + city + ", Turkey", 1);
                if (addresses != null && !addresses.isEmpty()) {
                    double lat = addresses.get(0).getLatitude();
                    double lng = addresses.get(0).getLongitude();
                    appContext.getSharedPreferences("hilalim_prefs", Context.MODE_PRIVATE)
                            .edit()
                            .putFloat("last_lat", (float) lat)
                            .putFloat("last_lng", (float) lng)
                            .apply();
                    new Handler(Looper.getMainLooper()).post(() -> {
                        if (isAdded()) {
                            calculateQiblaForCoords(lat, lng);
                        }
                    });
                    return;
                }
            } catch (Exception ignored) {
            }
            new Handler(Looper.getMainLooper()).post(() -> {
                if (isAdded()) {
                    showLocationRequired();
                }
            });
        });
    }

    private void showLocationRequired() {
        if (txtLocationInfo != null) {
            txtLocationInfo.setText(R.string.qibla_location_required);
            txtLocationInfo.setOnClickListener(v ->
                    startActivity(new Intent(getActivity(), LocationActivity.class)));
        }
    }

    private void registerCompassSensors() {
        if (sensorManager != null) {
            if (accelerometer != null) sensorManager.registerListener(this, accelerometer, SensorManager.SENSOR_DELAY_GAME);
            if (magnetometer != null) sensorManager.registerListener(this, magnetometer, SensorManager.SENSOR_DELAY_GAME);
        }
    }

    private void unregisterCompassSensors() {
        if (sensorManager != null) {
            sensorManager.unregisterListener(this);
        }
    }

    @Override
    public void onResume() {
        super.onResume();
        calculateQibla();
        if (mapMode) {
            if (qiblaMap != null) qiblaMap.onResume();
        } else {
            registerCompassSensors();
        }
    }

    @Override
    public void onPause() {
        super.onPause();
        unregisterCompassSensors();
        if (qiblaMap != null) qiblaMap.onPause();
    }

    @Override
    public void onDestroyView() {
        if (qiblaMap != null) {
            qiblaMap.onDetach();
            qiblaMap = null;
        }
        super.onDestroyView();
    }

    @Override
    public void onSensorChanged(SensorEvent event) {
        if (event.sensor.getType() == Sensor.TYPE_ACCELEROMETER) {
            gravity = lowPass(event.values, gravity);
            hasGravity = true;
        }
        if (event.sensor.getType() == Sensor.TYPE_MAGNETIC_FIELD) {
            geomagnetic = lowPass(event.values, geomagnetic);
            hasGeomagnetic = true;
        }

        if (hasGravity && hasGeomagnetic) {
            float[] rotationMatrix = new float[9];
            float[] inclinationMatrix = new float[9];
            if (SensorManager.getRotationMatrix(rotationMatrix, inclinationMatrix, gravity, geomagnetic)) {
                float[] orientation = new float[3];
                SensorManager.getOrientation(rotationMatrix, orientation);
                float magneticAzimuth = (float) Math.toDegrees(orientation[0]);
                float azimuth = AppCalculators.applyMagneticDeclination(magneticAzimuth, magneticDeclination);

                if (compassView != null) {
                    compassView.setRotation(-azimuth);
                }
                if (txtDegree != null) {
                    txtDegree.setText(String.format(Locale.getDefault(), "%.0f°", azimuth));
                }

                if (txtQiblaStatus != null && getContext() != null && qiblaDegree > 0f) {
                    float diff = Math.abs(((azimuth - qiblaDegree + 540f) % 360f) - 180f);
                    if (diff <= 4f) {
                        txtQiblaStatus.setText(R.string.qibla_aligned);
                        txtQiblaStatus.setTextColor(ContextCompat.getColor(requireContext(), R.color.secondary));
                        if (!wasAligned) {
                            wasAligned = true;
                            vibrateAligned();
                        }
                    } else {
                        if (diff > 6f) wasAligned = false;
                        txtQiblaStatus.setText(R.string.qibla_turn_hint);
                        txtQiblaStatus.setTextColor(ContextCompat.getColor(requireContext(), R.color.text_muted));
                    }
                }
            }
        }
    }

    private void vibrateAligned() {
        Context ctx = getContext();
        if (ctx == null) return;
        Vibrator vibrator = (Vibrator) ctx.getSystemService(Context.VIBRATOR_SERVICE);
        if (vibrator != null && vibrator.hasVibrator()) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                vibrator.vibrate(VibrationEffect.createOneShot(25, VibrationEffect.DEFAULT_AMPLITUDE));
            } else {
                vibrator.vibrate(25);
            }
        }
    }

    private float[] lowPass(float[] input, float[] output) {
        if (output == null || output.length != input.length) return input.clone();
        for (int i = 0; i < input.length; i++) {
            output[i] = output[i] + ALPHA * (input[i] - output[i]);
        }
        return output;
    }

    @Override
    public void onAccuracyChanged(Sensor sensor, int accuracy) {
        if (!isAdded() || getContext() == null || sensor == null) return;
        if (sensor.getType() != Sensor.TYPE_MAGNETIC_FIELD) return;

        boolean lowAccuracy = accuracy == SensorManager.SENSOR_STATUS_UNRELIABLE
                || accuracy == SensorManager.SENSOR_STATUS_ACCURACY_LOW;
        if (calibrationCard != null) {
            int strokeColor = ContextCompat.getColor(
                    requireContext(),
                    lowAccuracy ? R.color.md_theme_light_error : R.color.card_stroke
            );
            float density = getResources().getDisplayMetrics().density;
            calibrationCard.setStrokeColor(strokeColor);
            calibrationCard.setStrokeWidth((int) ((lowAccuracy ? 2f : 1f) * density));
        }
        if (txtCalibrationTitle != null) {
            txtCalibrationTitle.setText(lowAccuracy ? R.string.qibla_calibration_needed_title : R.string.calibration_title);
        }
        if (txtCalibrationDesc != null) {
            txtCalibrationDesc.setText(lowAccuracy ? R.string.qibla_calibration_needed_desc : R.string.calibration_desc);
        }
    }
}