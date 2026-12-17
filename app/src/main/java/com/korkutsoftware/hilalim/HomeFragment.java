package com.korkutsoftware.hilalim;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.SharedPreferences;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.location.Address;
import android.location.Geocoder;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.gson.Gson;
import com.google.android.material.snackbar.Snackbar;
import com.korkutsoftware.hilalim.api.MonthlyPrayerResponse;
import com.korkutsoftware.hilalim.api.PrayerApiService;
import com.korkutsoftware.hilalim.api.PrayerResponse;
import com.korkutsoftware.hilalim.api.RetrofitClient;
import com.korkutsoftware.hilalim.util.AlarmHelper;
import com.korkutsoftware.hilalim.util.AppCalculators;
import com.korkutsoftware.hilalim.util.LibraryRepository;
import com.korkutsoftware.hilalim.util.LocaleHelper;
import com.korkutsoftware.hilalim.util.MushafPageHelper;
import com.korkutsoftware.hilalim.util.OngoingPrayerNotificationHelper;
import com.korkutsoftware.hilalim.util.PrayerCacheHelper;
import com.korkutsoftware.hilalim.util.QuranPrefsHelper;
import com.korkutsoftware.hilalim.util.QuranReciterHelper;
import com.korkutsoftware.hilalim.util.ShareCardHelper;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.Random;
import java.util.concurrent.Executors;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class HomeFragment extends Fragment implements QuranAudioService.AudioStateListener {

    private TextView txtLocation, txtHijri, txtNextPrayerName, txtNextPrayerTime;
    private TextView txtImsak, txtGunes, txtOgle, txtIkindi, txtAksam, txtYatsi;
    private View cardImsak, cardGunes, cardOgle, cardIkindi, cardAksam, cardYatsi;
    private View cardEzanPlayingBanner;
    private TextView txtHomeEzanBanner;
    private View cardQuranPlayingBanner;
    private TextView txtHomeQuranBanner;
    private ImageView btnHomeQuranPlayPause;
    private ProgressBar prayerProgressBar;

    private TextView txtHomeContinueSurah, txtHomeContinuePageVerse, txtHomeContinueBook;
    private ProgressBar progressHomeMushaf;
    private View layoutHomeContinueBook;
    private HomeLibraryAdapter homeLibraryAdapter;

    private final BroadcastReceiver ezanStateReceiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            if (intent != null && EzanPlayerService.ACTION_EZAN_STATE_CHANGED.equals(intent.getAction())) {
                updateEzanBanner();
            }
        }
    };
    
    private Handler timerHandler = new Handler(Looper.getMainLooper());
    private Runnable timerRunnable;
    private PrayerResponse.Timings currentTimings;

    public HomeFragment() {
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_home, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        initViews(view);
        loadCachedData();
        loadFreshData();
        checkAlarmPermission();
    }

    @Override
    public void onStart() {
        super.onStart();
        if (getContext() != null) {
            IntentFilter filter = new IntentFilter(EzanPlayerService.ACTION_EZAN_STATE_CHANGED);
            androidx.core.content.ContextCompat.registerReceiver(
                    requireContext(),
                    ezanStateReceiver,
                    filter,
                    androidx.core.content.ContextCompat.RECEIVER_NOT_EXPORTED
            );
        }
        updateEzanBanner();
        QuranAudioService.addListener(this);
        syncQuranBannerInitial();
    }

    @Override
    public void onStop() {
        super.onStop();
        QuranAudioService.removeListener(this);
        if (getContext() != null) {
            try {
                requireContext().unregisterReceiver(ezanStateReceiver);
            } catch (IllegalArgumentException ignored) {
            }
        }
    }

    @Override
    public void onResume() {
        super.onResume();
        loadFreshData();
        updateEzanBanner();
        refreshHomeContinueAndLibrary();
    }

    private void checkAlarmPermission() {
        Context context = getContext();
        if (context != null && !AlarmHelper.hasExactAlarmPermission(context)) {
            Snackbar snackbar = Snackbar.make(requireView(), R.string.exact_alarm_permission_required, Snackbar.LENGTH_INDEFINITE)
                    .setAction(R.string.allow, v -> AlarmHelper.openAlarmSettings(context));
            View anchor = getActivity() != null ? getActivity().findViewById(R.id.bottom_navigation_container) : null;
            if (anchor != null) {
                snackbar.setAnchorView(anchor);
            }
            snackbar.show();
        }
    }

    private void initViews(View v) {
        txtLocation = v.findViewById(R.id.txt_location_display);
        txtHijri = v.findViewById(R.id.txt_hijri_date);
        txtNextPrayerName = v.findViewById(R.id.txt_next_prayer_name);
        txtNextPrayerTime = v.findViewById(R.id.txt_next_prayer_countdown);
        
        txtImsak = v.findViewById(R.id.txt_imsak_time);
        txtGunes = v.findViewById(R.id.txt_gunes_time);
        txtOgle = v.findViewById(R.id.txt_ogle_time);
        txtIkindi = v.findViewById(R.id.txt_ikindi_time);
        txtAksam = v.findViewById(R.id.txt_aksam_time);
        txtYatsi = v.findViewById(R.id.txt_yatsi_time);

        cardImsak = v.findViewById(R.id.card_imsak);
        cardGunes = v.findViewById(R.id.card_gunes);
        cardOgle = v.findViewById(R.id.card_ogle);
        cardIkindi = v.findViewById(R.id.card_ikindi);
        cardAksam = v.findViewById(R.id.card_aksam);
        cardYatsi = v.findViewById(R.id.card_yatsi);
        
        prayerProgressBar = v.findViewById(R.id.prayer_progress);
        cardEzanPlayingBanner = v.findViewById(R.id.card_ezan_playing_banner);
        txtHomeEzanBanner = v.findViewById(R.id.txt_home_ezan_banner);
        View btnHomeStopEzan = v.findViewById(R.id.btn_home_stop_ezan);

        if (cardEzanPlayingBanner != null) {
            cardEzanPlayingBanner.setOnClickListener(view -> {
                if (getActivity() == null) return;
                Intent intent = new Intent(getActivity(), EzanVaktiActivity.class);
                intent.putExtra(EzanPlayerService.EXTRA_PRAYER_KEY, EzanPlayerService.getCurrentPrayerKey());
                intent.putExtra(EzanPlayerService.EXTRA_PRAYER_NAME, EzanPlayerService.getCurrentPrayerName());
                intent.putExtra(EzanPlayerService.EXTRA_PRAYER_TIME, EzanPlayerService.getCurrentPrayerTime());
                startActivity(intent);
            });
        }
        if (btnHomeStopEzan != null) {
            btnHomeStopEzan.setOnClickListener(view -> {
                if (getContext() == null) return;
                Intent stopIntent = new Intent(getContext(), EzanPlayerService.class);
                stopIntent.setAction(EzanPlayerService.ACTION_STOP_EZAN);
                getContext().startService(stopIntent);
                view.postDelayed(this::updateEzanBanner, 150);
            });
        }

        View dateCard = v.findViewById(R.id.date_card);
        if (dateCard != null) {
            dateCard.setOnClickListener(view -> {
                if (getActivity() != null) {
                    startActivity(new Intent(getActivity(), LocationActivity.class));
                }
            });
        }

        View btnMonthlyTimes = v.findViewById(R.id.btn_home_monthly_times);
        if (btnMonthlyTimes != null) {
            btnMonthlyTimes.setOnClickListener(view -> {
                if (getActivity() != null) {
                    startActivity(new Intent(getActivity(), AylikVakitlerActivity.class));
                }
            });
        }

        View btnCopyVerse = v.findViewById(R.id.btn_copy_home_verse);
        if (btnCopyVerse != null) {
            btnCopyVerse.setOnClickListener(view -> copyDailyVerse(v));
        }

        View btnShareVerse = v.findViewById(R.id.btn_share_home_verse);
        if (btnShareVerse != null) {
            btnShareVerse.setOnClickListener(view -> shareDailyVerse(v));
        }

        View fabMosque = v.findViewById(R.id.fab_mosque);
        if (fabMosque != null) {
            fabMosque.setOnClickListener(view -> openNearestMosquesOnMap());
        }

        updateDailyVerse(v);
        setupHomeContinueCard(v);
        setupRandomDuaCard(v);
        setupHomeLibrary(v);
        refreshHomeContinueAndLibrary();
    }

    private final List<DualarActivity.DuaItem> homeDuaPool = new java.util.ArrayList<>();
    private final Random duaRandom = new Random();
    private DualarActivity.DuaItem currentHomeDua = null;

    private void setupRandomDuaCard(View root) {
        View cardDua = root.findViewById(R.id.card_daily_dua);
        View btnRefresh = root.findViewById(R.id.btn_refresh_dua);
        View btnShareDua = root.findViewById(R.id.btn_share_home_dua);
        if (cardDua != null) {
            cardDua.setOnClickListener(view -> {
                if (getActivity() != null) {
                    startActivity(new Intent(getActivity(), DualarActivity.class));
                }
            });
        }
        if (btnRefresh != null) {
            btnRefresh.setOnClickListener(view -> showRandomDua(root));
        }
        if (btnShareDua != null) {
            btnShareDua.setOnClickListener(view -> shareDailyDua(root));
        }

        Context ctx = getContext();
        if (ctx == null) return;
        Context appContext = ctx.getApplicationContext();
        Executors.newSingleThreadExecutor().execute(() -> {
            List<DualarActivity.DuaItem> loaded = DualarActivity.readDuasFromAssets(appContext);
            new Handler(Looper.getMainLooper()).post(() -> {
                if (!isAdded() || loaded == null || loaded.isEmpty()) return;
                homeDuaPool.clear();
                homeDuaPool.addAll(loaded);
                showRandomDua(root);
            });
        });
    }

    private void showRandomDua(View root) {
        if (homeDuaPool.isEmpty()) return;
        DualarActivity.DuaItem dua = homeDuaPool.get(duaRandom.nextInt(homeDuaPool.size()));
        currentHomeDua = dua;
        TextView txtTitle = root.findViewById(R.id.txt_home_dua_title);
        TextView txtArabic = root.findViewById(R.id.txt_home_dua_arabic);
        TextView txtOkunus = root.findViewById(R.id.txt_home_dua_okunus);
        TextView txtAnlam = root.findViewById(R.id.txt_home_dua_anlam);
        TextView txtKaynak = root.findViewById(R.id.txt_home_dua_kaynak);
        if (txtTitle != null) txtTitle.setText(dua.title);
        if (txtArabic != null) txtArabic.setText(dua.arabic);
        if (txtOkunus != null) txtOkunus.setText(dua.okunus);
        if (txtAnlam != null) txtAnlam.setText(dua.anlam);
        if (txtKaynak != null) txtKaynak.setText(dua.kaynak);
    }

    private void shareDailyDua(View root) {
        if (getContext() == null) return;
        if (currentHomeDua != null) {
            ShareCardHelper.showShareOptionsDialog(
                    getContext(),
                    currentHomeDua.title,
                    currentHomeDua.arabic,
                    currentHomeDua.anlam,
                    currentHomeDua.kaynak
            );
            return;
        }
        TextView txtArabic = root.findViewById(R.id.txt_home_dua_arabic);
        TextView txtAnlam = root.findViewById(R.id.txt_home_dua_anlam);
        ShareCardHelper.showShareOptionsDialog(
                getContext(),
                getString(R.string.gunun_duasi_title),
                txtArabic != null ? txtArabic.getText().toString() : "",
                txtAnlam != null ? txtAnlam.getText().toString() : "",
                ""
        );
    }

    private void updateDailyVerse(View root) {
        TextView txtContent = root.findViewById(R.id.txt_verse_content);
        TextView txtRef = root.findViewById(R.id.txt_verse_ref);
        if (txtContent == null || txtRef == null) return;

        String[] texts = getResources().getStringArray(R.array.daily_verses_text);
        String[] refs = getResources().getStringArray(R.array.daily_verses_ref);
        if (texts.length == 0 || texts.length != refs.length) return;
        int dayOfYear = Calendar.getInstance().get(Calendar.DAY_OF_YEAR);
        int idx = dayOfYear % texts.length;
        txtContent.setText(texts[idx]);
        txtRef.setText(refs[idx]);
    }

    private void shareDailyVerse(View root) {
        if (getContext() == null) return;
        TextView txtContent = root.findViewById(R.id.txt_verse_content);
        TextView txtRef = root.findViewById(R.id.txt_verse_ref);
        if (txtContent == null || txtRef == null) return;
        ShareCardHelper.showShareOptionsDialog(
                getContext(),
                getString(R.string.gunun_ayeti_title),
                null,
                txtContent.getText().toString(),
                txtRef.getText().toString()
        );
    }

    private void copyDailyVerse(View root) {
        if (getContext() == null) return;
        TextView txtContent = root.findViewById(R.id.txt_verse_content);
        TextView txtRef = root.findViewById(R.id.txt_verse_ref);
        if (txtContent == null || txtRef == null) return;
        android.content.ClipboardManager clipboard =
                (android.content.ClipboardManager) getContext().getSystemService(Context.CLIPBOARD_SERVICE);
        if (clipboard == null) return;
        String text = txtContent.getText() + "\n" + txtRef.getText();
        clipboard.setPrimaryClip(android.content.ClipData.newPlainText(getString(R.string.gunun_ayeti_title), text));
        android.widget.Toast.makeText(getContext(), R.string.quran_verse_copied, android.widget.Toast.LENGTH_SHORT).show();
    }

    private void openNearestMosquesOnMap() {
        if (getActivity() == null) return;
        startActivity(new Intent(getActivity(), YakinCamilerActivity.class));
    }

    private void loadCachedData() {
        if (getActivity() == null) return;
        PrayerResponse.Data data = PrayerCacheHelper.getTodayData(getActivity());
        if (data != null) {
            updateUI(data, false);
        }
    }

    private void loadFreshData() {
        if (getActivity() == null) return;
        SharedPreferences prefs = getActivity().getSharedPreferences("hilalim_prefs", Context.MODE_PRIVATE);
        float lat = prefs.getFloat("last_lat", 0);
        float lng = prefs.getFloat("last_lng", 0);
        String manualCity = prefs.getString("last_city", null);
        String manualDistrict = prefs.getString("last_district", null);

        String locationKey;
        if (manualCity != null && manualDistrict != null) {
            txtLocation.setText(String.format("%s, %s", manualCity, manualDistrict));
            locationKey = "manual:" + manualCity + "," + manualDistrict;
        } else if (lat != 0 && lng != 0) {
            updateCityName(lat, lng);
            locationKey = "coords:" + lat + "," + lng;
        } else {
            txtLocation.setText(R.string.select_location);
            locationKey = "default:Istanbul,Fatih";
        }

        String todayStr = new SimpleDateFormat("yyyy-MM-dd", Locale.US).format(new Date());
        String lastFetchedDate = prefs.getString("last_fetched_date", "");
        String lastFetchedLoc = prefs.getString("last_fetched_location", "");
        prefetchMonthlyCacheIfNeeded(locationKey);
        if (currentTimings != null && todayStr.equals(lastFetchedDate) && locationKey.equals(lastFetchedLoc)) {
            return;
        }

        if (manualCity != null && manualDistrict != null) {
            if (lat != 0 && lng != 0) {
                fetchPrayerTimings(lat, lng, locationKey);
            } else {
                fetchPrayerTimingsByCity(manualCity, manualDistrict, locationKey);
            }
        } else if (lat != 0 && lng != 0) {
            fetchPrayerTimings(lat, lng, locationKey);
        } else {
            fetchPrayerTimingsByCity("İstanbul", "Fatih", locationKey);
        }
    }

    private void updateCityName(double lat, double lng) {
        if (getContext() == null) return;
        Context appContext = getContext().getApplicationContext();
        Executors.newSingleThreadExecutor().execute(() -> {
            Geocoder geocoder = new Geocoder(appContext, Locale.getDefault());
            try {
                List<Address> addresses = geocoder.getFromLocation(lat, lng, 1);
                if (addresses != null && !addresses.isEmpty()) {
                    String city = addresses.get(0).getAdminArea();
                    String country = addresses.get(0).getCountryName();
                    String locationDisplay = String.format("%s, %s", 
                            city != null ? city : "...", 
                            country != null ? country : "");
                    new Handler(Looper.getMainLooper()).post(() -> {
                        if (isAdded() && txtLocation != null) {
                            txtLocation.setText(locationDisplay);
                        }
                    });
                }
            } catch (Exception e) {
                Log.e("HomeFragment", "Geocoder Error", e);
            }
        });
    }

    private void fetchPrayerTimings(double lat, double lng, String locationKey) {
        PrayerApiService apiService = RetrofitClient.getApiService();
        apiService.getTimings(lat, lng, 13).enqueue(new Callback<PrayerResponse>() {
            @Override
            public void onResponse(@NonNull Call<PrayerResponse> call, @NonNull Response<PrayerResponse> response) {
                if (isAdded() && response.isSuccessful() && response.body() != null) {
                    cacheData(response.body().data, locationKey);
                    updateUI(response.body().data, true);
                }
            }

            @Override
            public void onFailure(@NonNull Call<PrayerResponse> call, @NonNull Throwable t) {
                showNetworkErrorIfEmpty();
            }
        });
    }

    private void fetchPrayerTimingsByCity(String city, String district, String locationKey) {
        PrayerApiService apiService = RetrofitClient.getApiService();
        String address = district + "," + city + ",Turkey";
        apiService.getTimingsByAddress(address, 13).enqueue(new Callback<PrayerResponse>() {
            @Override
            public void onResponse(@NonNull Call<PrayerResponse> call, @NonNull Response<PrayerResponse> response) {
                if (isAdded() && response.isSuccessful() && response.body() != null) {
                    PrayerResponse.Data data = response.body().data;
                    saveMetaCoordinatesIfNeeded(data);
                    cacheData(data, locationKey);
                    updateUI(data, true);
                }
            }

            @Override
            public void onFailure(@NonNull Call<PrayerResponse> call, @NonNull Throwable t) {
                showNetworkErrorIfEmpty();
            }
        });
    }

    private void prefetchMonthlyCacheIfNeeded(String locationKey) {
        Context ctx = getContext();
        if (ctx == null) return;
        Calendar cal = Calendar.getInstance();
        int month = cal.get(Calendar.MONTH) + 1;
        int year = cal.get(Calendar.YEAR);
        if (PrayerCacheHelper.hasMonthlyCacheFor(ctx, locationKey, month, year)) {
            return;
        }
        Context appContext = ctx.getApplicationContext();
        PrayerCacheHelper.LocationSpec spec = PrayerCacheHelper.getCurrentLocationSpec(appContext);
        PrayerCacheHelper.createMonthlyCall(spec, month, year).enqueue(new Callback<MonthlyPrayerResponse>() {
            @Override
            public void onResponse(@NonNull Call<MonthlyPrayerResponse> call, @NonNull Response<MonthlyPrayerResponse> response) {
                if (response.isSuccessful() && response.body() != null && response.body().data != null) {
                    PrayerCacheHelper.saveMonthlyCalendar(appContext, response.body().data, locationKey, month, year);
                    if (isAdded() && currentTimings != null) {
                        AlarmHelper.setAlarms(appContext, currentTimings);
                    }
                }
            }

            @Override
            public void onFailure(@NonNull Call<MonthlyPrayerResponse> call, @NonNull Throwable t) {
            }
        });
    }

    private void showNetworkErrorIfEmpty() {
        if (isAdded() && getView() != null && currentTimings == null) {
            Snackbar.make(getView(), R.string.error_prayer_times_load, Snackbar.LENGTH_LONG)
                    .setAction(R.string.retry, v -> loadFreshData())
                    .show();
        }
    }

    private void saveMetaCoordinatesIfNeeded(PrayerResponse.Data data) {
        if (getActivity() == null || data == null || data.meta == null) return;
        if (data.meta.latitude == 0 && data.meta.longitude == 0) return;
        SharedPreferences prefs = getActivity().getSharedPreferences("hilalim_prefs", Context.MODE_PRIVATE);
        if (prefs.getString("last_city", null) != null) {
            prefs.edit()
                    .putFloat("last_lat", (float) data.meta.latitude)
                    .putFloat("last_lng", (float) data.meta.longitude)
                    .apply();
        }
    }

    private void cacheData(PrayerResponse.Data data, String locationKey) {
        if (getActivity() == null) return;
        String json = new Gson().toJson(data);
        String todayStr = new SimpleDateFormat("yyyy-MM-dd", Locale.US).format(new Date());
        SharedPreferences prefs = getActivity().getSharedPreferences("hilalim_prefs", Context.MODE_PRIVATE);
        prefs.edit()
                .putString("cached_prayer_data", json)
                .putString("last_fetched_date", todayStr)
                .putString("last_fetched_location", locationKey)
                .apply();
    }

    private void updateUI(PrayerResponse.Data data, boolean setAlarms) {
        if (data == null || data.timings == null) return;
        currentTimings = data.timings;

        txtImsak.setText(cleanTime(data.timings.fajr));
        txtGunes.setText(cleanTime(data.timings.sunrise));
        txtOgle.setText(cleanTime(data.timings.dhuhr));
        txtIkindi.setText(cleanTime(data.timings.asr));
        txtAksam.setText(cleanTime(data.timings.maghrib));
        txtYatsi.setText(cleanTime(data.timings.isha));

        if (data.date != null && data.date.hijri != null && data.date.hijri.month != null) {
            String lang = getContext() != null ? LocaleHelper.getLanguage(getContext()) : "tr";
            String localizedMonth = AppCalculators.localizeHijriMonth(
                    data.date.hijri.month.number, data.date.hijri.month.en, lang);
            String hijriStr = String.format("%s %s %s",
                    data.date.hijri.day,
                    localizedMonth,
                    data.date.hijri.year);
            txtHijri.setText(hijriStr);
        }

        startTimer();
        if (getContext() != null) {
            PrayerWidgetProvider.updateAllWidgets(getContext());
            OngoingPrayerNotificationHelper.updateOrCancel(getContext());
            if (setAlarms) {
                AlarmHelper.setAlarms(getContext(), data.timings);
            }
        }
    }

    private void startTimer() {
        if (timerRunnable != null) timerHandler.removeCallbacks(timerRunnable);
        
        timerRunnable = new Runnable() {
            @Override
            public void run() {
                updateCountdown();
                timerHandler.postDelayed(this, 1000);
            }
        };
        timerHandler.post(timerRunnable);
    }

    private void updateCountdown() {
        if (currentTimings == null || getContext() == null) return;

        String[] names = {
                getString(R.string.imsak),
                getString(R.string.gunes),
                getString(R.string.ogle),
                getString(R.string.ikindi),
                getString(R.string.aksam),
                getString(R.string.yatsi)
        };
        String[] times = {
                cleanTime(currentTimings.fajr),
                cleanTime(currentTimings.sunrise),
                cleanTime(currentTimings.dhuhr),
                cleanTime(currentTimings.asr),
                cleanTime(currentTimings.maghrib),
                cleanTime(currentTimings.isha)
        };

        SimpleDateFormat sdf = new SimpleDateFormat("HH:mm", Locale.US);
        Calendar now = Calendar.getInstance();
        
        try {
            boolean found = false;
            for (int i = 0; i < times.length; i++) {
                if (times[i].isEmpty()) continue;
                Date pDate = sdf.parse(times[i]);
                if (pDate != null) {
                    Calendar pCal = Calendar.getInstance();
                    pCal.setTime(pDate);
                    pCal.set(now.get(Calendar.YEAR), now.get(Calendar.MONTH), now.get(Calendar.DAY_OF_MONTH));

                    if (pCal.after(now)) {
                        long diff = pCal.getTimeInMillis() - now.getTimeInMillis();
                        txtNextPrayerName.setText(names[i]);
                        txtNextPrayerTime.setText(formatTime(diff));
                        highlightPrayer(i);
                        
                        // Progress Bar Logic
                        int prevIndex = (i == 0) ? times.length - 1 : i - 1;
                        Date prevDate = times[prevIndex].isEmpty() ? null : sdf.parse(times[prevIndex]);
                        if (prevDate != null) {
                            Calendar prevCal = Calendar.getInstance();
                            prevCal.setTime(prevDate);
                            prevCal.set(now.get(Calendar.YEAR), now.get(Calendar.MONTH), now.get(Calendar.DAY_OF_MONTH));
                            
                            if (i == 0) { // If next is Imsak, previous was Yatsi yesterday
                                prevCal.add(Calendar.DAY_OF_MONTH, -1);
                            }

                            long totalInterval = pCal.getTimeInMillis() - prevCal.getTimeInMillis();
                            long elapsed = now.getTimeInMillis() - prevCal.getTimeInMillis();
                            if (totalInterval > 0 && prayerProgressBar != null) {
                                prayerProgressBar.setProgress(AppCalculators.computeProgressPercent(elapsed, totalInterval));
                            }
                        }
                        
                        found = true;
                        break;
                    }
                }
            }

            if (!found && !times[0].isEmpty()) {
                // After Yatsi, next is Imsak tomorrow
                Date imsakDate = sdf.parse(times[0]);
                if (imsakDate != null) {
                    Calendar imsakCal = Calendar.getInstance();
                    imsakCal.setTime(imsakDate);
                    imsakCal.set(now.get(Calendar.YEAR), now.get(Calendar.MONTH), now.get(Calendar.DAY_OF_MONTH));
                    imsakCal.add(Calendar.DAY_OF_MONTH, 1);

                    long diff = imsakCal.getTimeInMillis() - now.getTimeInMillis();
                    txtNextPrayerName.setText(names[0]);
                    txtNextPrayerTime.setText(formatTime(diff));
                    highlightPrayer(0);

                    // Progress Bar for Yatsi -> Imsak
                    Date yatsiDate = times[5].isEmpty() ? null : sdf.parse(times[5]);
                    if (yatsiDate != null) {
                        Calendar yatsiCal = Calendar.getInstance();
                        yatsiCal.setTime(yatsiDate);
                        yatsiCal.set(now.get(Calendar.YEAR), now.get(Calendar.MONTH), now.get(Calendar.DAY_OF_MONTH));
                        
                        long totalInterval = imsakCal.getTimeInMillis() - yatsiCal.getTimeInMillis();
                        long elapsed = now.getTimeInMillis() - yatsiCal.getTimeInMillis();
                        if (totalInterval > 0 && prayerProgressBar != null) {
                            prayerProgressBar.setProgress(AppCalculators.computeProgressPercent(elapsed, totalInterval));
                        }
                    }
                }
            }
        } catch (ParseException e) {
            e.printStackTrace();
        }
    }

    private String cleanTime(String timeStr) {
        return AppCalculators.cleanPrayerTime(timeStr);
    }

    private void highlightPrayer(int nextIndex) {
        if (!isAdded() || getView() == null) return;
        int currentIndex = (nextIndex == 0) ? 5 : nextIndex - 1;

        View[] cards = {cardImsak, cardGunes, cardOgle, cardIkindi, cardAksam, cardYatsi};
        View root = getView();
        View[] dots = {
                root.findViewById(R.id.dot_imsak),
                root.findViewById(R.id.dot_gunes),
                root.findViewById(R.id.dot_ogle),
                root.findViewById(R.id.dot_ikindi),
                root.findViewById(R.id.dot_aksam),
                root.findViewById(R.id.dot_yatsi)
        };

        int activeStrokeColor = androidx.core.content.ContextCompat.getColor(requireContext(), R.color.secondary);
        int defaultStrokeColor = androidx.core.content.ContextCompat.getColor(requireContext(), R.color.card_stroke);
        int surfaceContainerColor = com.google.android.material.color.MaterialColors.getColor(
                root, com.google.android.material.R.attr.colorSurfaceContainer);
        int activeOverlay = androidx.core.content.ContextCompat.getColor(requireContext(), R.color.prayer_active_bg);
        int activeBgColor = androidx.core.graphics.ColorUtils.compositeColors(activeOverlay, surfaceContainerColor);

        float density = getResources().getDisplayMetrics().density;
        int activeStrokePx = Math.max(2, (int) (2f * density));
        int defaultStrokePx = Math.max(1, (int) density);

        for (int i = 0; i < cards.length; i++) {
            if (cards[i] == null) continue;
            boolean isActive = (i == currentIndex);
            cards[i].setAlpha(isActive ? 1.0f : 0.92f);
            cards[i].setScaleX(1.0f);
            cards[i].setScaleY(1.0f);
            if (dots[i] != null) {
                dots[i].setVisibility(isActive ? View.VISIBLE : View.INVISIBLE);
            }
            if (cards[i] instanceof com.google.android.material.card.MaterialCardView) {
                com.google.android.material.card.MaterialCardView card =
                        (com.google.android.material.card.MaterialCardView) cards[i];
                card.setCardBackgroundColor(isActive ? activeBgColor : surfaceContainerColor);
                card.setStrokeColor(isActive ? activeStrokeColor : defaultStrokeColor);
                card.setStrokeWidth(isActive ? activeStrokePx : defaultStrokePx);
                card.setCardElevation(isActive ? 3f * density : density);
            }
        }
    }

    private String formatTime(long millis) {
        int seconds = (int) (millis / 1000) % 60;
        int minutes = (int) ((millis / (1000 * 60)) % 60);
        int hours = (int) ((millis / (1000 * 60 * 60)) % 24);
        return String.format(Locale.getDefault(), "%02d:%02d:%02d", hours, minutes, seconds);
    }

    private void updateEzanBanner() {
        if (!isAdded() || cardEzanPlayingBanner == null) return;
        boolean playing = EzanPlayerService.isPlaying();
        cardEzanPlayingBanner.setVisibility(playing ? View.VISIBLE : View.GONE);
        if (playing && txtHomeEzanBanner != null) {
            String pName = EzanPlayerService.getCurrentPrayerName();
            if (pName != null && !pName.isEmpty()) {
                txtHomeEzanBanner.setText(getString(R.string.ezan_playing_banner_format, pName));
            } else {
                txtHomeEzanBanner.setText(R.string.ezan_playing_title);
            }
        }
    }

    private void syncQuranBannerInitial() {
        if (!isAdded()) return;
        if (QuranAudioService.isActive()) {
            onAudioStateChanged(
                    true,
                    QuranAudioService.isPlayingNow(),
                    QuranAudioService.getCurrentSurahId(),
                    QuranAudioService.getCurrentVerseId(),
                    QuranAudioService.getCurrentSurahName(),
                    QuranAudioService.getCurrentPositionMs(),
                    QuranAudioService.getCurrentDurationMs(),
                    QuranPrefsHelper.getRepeatCount(requireContext())
            );
        } else {
            onAudioStateChanged(false, false, -1, -1, "", 0L, 0L, 1);
        }
    }

    @Override
    public void onAudioStateChanged(boolean active, boolean playing, int surahId, int verseId,
                                    String surahName, long positionMs, long durationMs, int repeatTarget) {
        if (getActivity() == null) return;
        getActivity().runOnUiThread(() -> {
            if (!isAdded() || getContext() == null || cardQuranPlayingBanner == null) return;
            if (!active) {
                cardQuranPlayingBanner.setVisibility(View.GONE);
                return;
            }
            cardQuranPlayingBanner.setVisibility(View.VISIBLE);
            if (txtHomeQuranBanner != null) {
                String reciter = QuranReciterHelper.getReciterName(getContext(), QuranPrefsHelper.getReciterIndex(getContext()));
                txtHomeQuranBanner.setText(getString(R.string.quran_live_banner_format, reciter, surahName, verseId));
            }
            if (btnHomeQuranPlayPause != null) {
                btnHomeQuranPlayPause.setImageResource(playing ? R.drawable.ic_pause : R.drawable.ic_play_arrow);
            }
            if (txtHomeContinueSurah != null && surahId > 0) {
                String surahTitle = getString(R.string.quran_surah_format, surahId) + " · " + surahName;
                txtHomeContinueSurah.setText(surahTitle);
            }
            if (txtHomeContinuePageVerse != null && surahId > 0) {
                int page = MushafPageHelper.getPageForVerse(getContext(), surahId, verseId);
                txtHomeContinuePageVerse.setText(getString(R.string.home_continue_page_verse_format, page, verseId));
                if (progressHomeMushaf != null) {
                    progressHomeMushaf.setProgress(page);
                }
            }
        });
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        if (timerRunnable != null) timerHandler.removeCallbacks(timerRunnable);
    }

    private void setupHomeContinueCard(View root) {
        cardQuranPlayingBanner = root.findViewById(R.id.card_quran_playing_banner);
        txtHomeQuranBanner = root.findViewById(R.id.txt_home_quran_banner);
        btnHomeQuranPlayPause = root.findViewById(R.id.btn_home_quran_play_pause);
        View btnHomeQuranStop = root.findViewById(R.id.btn_home_quran_stop);

        if (cardQuranPlayingBanner != null) {
            cardQuranPlayingBanner.setOnClickListener(v -> {
                if (getActivity() == null) return;
                if (QuranAudioService.isStartedFromMushaf()) {
                    Intent intent = new Intent(getActivity(), MushafReaderActivity.class);
                    int p = MushafPageHelper.getPageForVerse(
                            getActivity(),
                            QuranAudioService.getCurrentSurahId(),
                            QuranAudioService.getCurrentVerseId());
                    intent.putExtra(MushafReaderActivity.EXTRA_PAGE, p);
                    startActivity(intent);
                } else {
                    Intent intent = new Intent(getActivity(), SurahDetailActivity.class);
                    intent.putExtra("surah_id", QuranAudioService.getCurrentSurahId());
                    intent.putExtra("surah_name", QuranAudioService.getCurrentSurahName());
                    intent.putExtra("verse_id", QuranAudioService.getCurrentVerseId());
                    startActivity(intent);
                }
            });
        }
        if (btnHomeQuranPlayPause != null) {
            btnHomeQuranPlayPause.setOnClickListener(v -> {
                if (getContext() == null) return;
                Intent intent = new Intent(getContext(), QuranAudioService.class);
                intent.setAction(QuranAudioService.ACTION_TOGGLE_PLAY_PAUSE);
                getContext().startService(intent);
            });
        }
        if (btnHomeQuranStop != null) {
            btnHomeQuranStop.setOnClickListener(v -> {
                if (getContext() == null) return;
                Intent intent = new Intent(getContext(), QuranAudioService.class);
                intent.setAction(QuranAudioService.ACTION_STOP);
                getContext().startService(intent);
            });
        }

        txtHomeContinueSurah = root.findViewById(R.id.txt_home_continue_surah);
        txtHomeContinuePageVerse = root.findViewById(R.id.txt_home_continue_page_verse);
        txtHomeContinueBook = root.findViewById(R.id.txt_home_continue_book);
        progressHomeMushaf = root.findViewById(R.id.progress_home_mushaf);
        layoutHomeContinueBook = root.findViewById(R.id.layout_home_continue_book);

        View cardContinue = root.findViewById(R.id.card_home_continue_reading);
        View btnContinueMushaf = root.findViewById(R.id.btn_home_continue_mushaf);
        View btnContinueSurah = root.findViewById(R.id.btn_home_continue_surah);

        View.OnClickListener openMushafListener = v -> {
            if (getActivity() == null) return;
            Intent intent = new Intent(getActivity(), MushafReaderActivity.class);
            intent.putExtra(MushafReaderActivity.EXTRA_PAGE, QuranPrefsHelper.getLastMushafPage(getActivity()));
            startActivity(intent);
        };

        if (cardContinue != null) cardContinue.setOnClickListener(openMushafListener);
        if (btnContinueMushaf != null) btnContinueMushaf.setOnClickListener(openMushafListener);

        if (btnContinueSurah != null) {
            btnContinueSurah.setOnClickListener(v -> {
                if (getActivity() instanceof Dashboard) {
                    ((Dashboard) getActivity()).openQuranTab();
                } else if (getActivity() != null) {
                    Intent intent = new Intent(getActivity(), SurahDetailActivity.class);
                    intent.putExtra("surah_id", QuranPrefsHelper.getLastSurahId(getActivity()));
                    intent.putExtra("surah_name", QuranPrefsHelper.getLastSurahName(getActivity()));
                    intent.putExtra("verse_id", QuranPrefsHelper.getLastVerseId(getActivity()));
                    startActivity(intent);
                }
            });
        }

        if (layoutHomeContinueBook != null) {
            layoutHomeContinueBook.setOnClickListener(v -> {
                if (getActivity() == null) return;
                String lastBookId = QuranPrefsHelper.getLastBookId(getActivity());
                if (lastBookId == null) return;
                Intent intent = new Intent(getActivity(), BookReaderActivity.class);
                intent.putExtra(BookReaderActivity.EXTRA_BOOK_ID, lastBookId);
                intent.putExtra(BookReaderActivity.EXTRA_CHAPTER_IDX, QuranPrefsHelper.getLastBookChapterIdx(getActivity()));
                startActivity(intent);
            });
        }
    }

    private void setupHomeLibrary(View root) {
        RecyclerView rvLibrary = root.findViewById(R.id.rv_home_library);
        if (rvLibrary == null || getContext() == null) return;
        rvLibrary.setLayoutManager(new LinearLayoutManager(getContext(), LinearLayoutManager.HORIZONTAL, false));
        homeLibraryAdapter = new HomeLibraryAdapter(item -> {
            if (getActivity() == null) return;
            if (item.type == HomeLibraryItem.TYPE_MUSHAF) {
                Intent intent = new Intent(getActivity(), MushafReaderActivity.class);
                intent.putExtra(MushafReaderActivity.EXTRA_PAGE, QuranPrefsHelper.getLastMushafPage(getActivity()));
                startActivity(intent);
            } else if (item.type == HomeLibraryItem.TYPE_TEFSIR) {
                Intent intent = new Intent(getActivity(), TefsirActivity.class);
                intent.putExtra(TefsirActivity.EXTRA_SURAH_ID, QuranPrefsHelper.getLastTefsirSurah(getActivity()));
                startActivity(intent);
            } else {
                Intent intent = new Intent(getActivity(), BookReaderActivity.class);
                intent.putExtra(BookReaderActivity.EXTRA_BOOK_ID, item.bookId);
                intent.putExtra(BookReaderActivity.EXTRA_CHAPTER_IDX, QuranPrefsHelper.getBookLastChapter(getActivity(), item.bookId));
                startActivity(intent);
            }
        });
        rvLibrary.setAdapter(homeLibraryAdapter);
    }

    private void refreshHomeContinueAndLibrary() {
        Context ctx = getContext();
        if (ctx == null || !isAdded()) return;

        int lastSurahId = QuranPrefsHelper.getLastSurahId(ctx);
        String lastSurahName = QuranPrefsHelper.getLastSurahName(ctx);
        int lastVerseId = QuranPrefsHelper.getLastVerseId(ctx);
        int lastPage = QuranPrefsHelper.getLastMushafPage(ctx);

        if (txtHomeContinueSurah != null) {
            String surahTitle = getString(R.string.quran_surah_format, lastSurahId) + " · " + lastSurahName;
            txtHomeContinueSurah.setText(surahTitle);
        }
        if (txtHomeContinuePageVerse != null) {
            txtHomeContinuePageVerse.setText(getString(R.string.home_continue_page_verse_format, lastPage, lastVerseId));
        }
        if (progressHomeMushaf != null) {
            progressHomeMushaf.setProgress(lastPage);
        }

        String lastBookId = QuranPrefsHelper.getLastBookId(ctx);
        String lastBookTitle = QuranPrefsHelper.getLastBookTitle(ctx);
        String lastBookChTitle = QuranPrefsHelper.getLastBookChapterTitle(ctx);
        if (layoutHomeContinueBook != null && txtHomeContinueBook != null) {
            if (lastBookId != null && lastBookTitle != null && !lastBookTitle.isEmpty()) {
                layoutHomeContinueBook.setVisibility(View.VISIBLE);
                String chDisplay = lastBookChTitle != null ? lastBookChTitle : "";
                txtHomeContinueBook.setText(getString(R.string.home_continue_book_format, lastBookTitle, chDisplay));
            } else {
                layoutHomeContinueBook.setVisibility(View.GONE);
            }
        }

        if (homeLibraryAdapter != null) {
            List<HomeLibraryItem> items = new ArrayList<>();
            items.add(new HomeLibraryItem(
                    HomeLibraryItem.TYPE_MUSHAF,
                    null,
                    getString(R.string.mushaf_title),
                    getString(R.string.mushaf_short_badge),
                    "MUSHAF",
                    getString(R.string.mushaf_page_indicator_format, lastPage, 604),
                    0xFF143D32,
                    0xFF0A211B
            ));

            int lastTefsirSurah = QuranPrefsHelper.getLastTefsirSurah(ctx);
            items.add(new HomeLibraryItem(
                    HomeLibraryItem.TYPE_TEFSIR,
                    null,
                    getString(R.string.tefsir_title),
                    getString(R.string.tefsir_subtitle_elmalili),
                    "TEFSİR",
                    getString(R.string.quran_surah_format, lastTefsirSurah),
                    0xFF1E3A5F,
                    0xFF0F2038
            ));

            int[][] palette = {
                    {0xFF2E2344, 0xFF191226},
                    {0xFF3E2723, 0xFF201311},
                    {0xFF1B3B36, 0xFF0D201D},
                    {0xFF263238, 0xFF131A1D},
                    {0xFF3B2F18, 0xFF211A0C}
            };
            List<LibraryRepository.RisaleBook> catalog = LibraryRepository.getRisaleCatalog(ctx);
            for (int i = 0; i < catalog.size(); i++) {
                LibraryRepository.RisaleBook b = catalog.get(i);
                int chCount = b.chapters != null ? b.chapters.size() : 0;
                int savedCh = QuranPrefsHelper.getBookLastChapter(ctx, b.id);
                String progressLabel = savedCh > 0 && chCount > 0
                        ? (savedCh + 1) + " / " + chCount
                        : getString(R.string.book_chapters_format, chCount);
                int[] colors = palette[i % palette.length];
                items.add(new HomeLibraryItem(
                        HomeLibraryItem.TYPE_BOOK,
                        b.id,
                        b.title,
                        getString(R.string.said_nursi_author),
                        "KİTAP",
                        progressLabel,
                        colors[0],
                        colors[1]
                ));
            }
            homeLibraryAdapter.setItems(items);
        }
    }

    private static class HomeLibraryItem {
        static final int TYPE_MUSHAF = 0;
        static final int TYPE_TEFSIR = 1;
        static final int TYPE_BOOK = 2;

        final int type;
        final String bookId;
        final String title;
        final String author;
        final String badge;
        final String progress;
        final int colorTop;
        final int colorBottom;

        HomeLibraryItem(int type, String bookId, String title, String author, String badge,
                        String progress, int colorTop, int colorBottom) {
            this.type = type;
            this.bookId = bookId;
            this.title = title;
            this.author = author;
            this.badge = badge;
            this.progress = progress;
            this.colorTop = colorTop;
            this.colorBottom = colorBottom;
        }
    }

    private interface OnLibraryItemClickListener {
        void onItemClick(HomeLibraryItem item);
    }

    private static class HomeLibraryAdapter extends RecyclerView.Adapter<HomeLibraryAdapter.ViewHolder> {
        private final List<HomeLibraryItem> items = new ArrayList<>();
        private final OnLibraryItemClickListener listener;

        HomeLibraryAdapter(OnLibraryItemClickListener listener) {
            this.listener = listener;
        }

        void setItems(List<HomeLibraryItem> newItems) {
            items.clear();
            items.addAll(newItems);
            notifyDataSetChanged();
        }

        @NonNull
        @Override
        public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View view = LayoutInflater.from(parent.getContext())
                    .inflate(R.layout.item_home_library_card, parent, false);
            return new ViewHolder(view);
        }

        @Override
        public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
            HomeLibraryItem item = items.get(position);
            holder.txtBadge.setText(item.badge);
            holder.txtTitle.setText(item.title);
            holder.txtAuthor.setText(item.author);
            holder.txtProgress.setText(item.progress);

            GradientDrawable bg = new GradientDrawable(
                    GradientDrawable.Orientation.TOP_BOTTOM,
                    new int[]{item.colorTop, item.colorBottom});
            holder.viewBg.setBackground(bg);

            if (item.type == HomeLibraryItem.TYPE_MUSHAF) {
                holder.imgIcon.setImageResource(R.drawable.ic_lib_mushaf);
            } else if (item.type == HomeLibraryItem.TYPE_TEFSIR) {
                holder.imgIcon.setImageResource(R.drawable.ic_lib_tefsir);
            } else {
                int iconRes = (item.colorTop == 0xFF3E2723 || item.colorTop == 0xFF3B2F18)
                        ? R.drawable.ic_lib_kitap_kahve
                        : R.drawable.ic_lib_kitap_mor;
                holder.imgIcon.setImageResource(iconRes);
            }

            holder.itemView.setOnClickListener(v -> listener.onItemClick(item));
        }

        @Override
        public int getItemCount() {
            return items.size();
        }

        static class ViewHolder extends RecyclerView.ViewHolder {
            final View viewBg;
            final ImageView imgIcon;
            final TextView txtBadge;
            final TextView txtTitle;
            final TextView txtAuthor;
            final TextView txtProgress;

            ViewHolder(@NonNull View itemView) {
                super(itemView);
                viewBg = itemView.findViewById(R.id.view_library_bg);
                imgIcon = itemView.findViewById(R.id.img_library_icon);
                txtBadge = itemView.findViewById(R.id.txt_library_badge);
                txtTitle = itemView.findViewById(R.id.txt_library_title);
                txtAuthor = itemView.findViewById(R.id.txt_library_author);
                txtProgress = itemView.findViewById(R.id.txt_library_progress);
            }
        }
    }
}