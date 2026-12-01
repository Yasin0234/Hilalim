package com.korkutsoftware.hilalim.util;

import android.app.Activity;
import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import android.util.DisplayMetrics;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.google.android.gms.ads.AdError;
import com.google.android.gms.ads.AdListener;
import com.google.android.gms.ads.AdRequest;
import com.google.android.gms.ads.AdSize;
import com.google.android.gms.ads.AdView;
import com.google.android.gms.ads.FullScreenContentCallback;
import com.google.android.gms.ads.LoadAdError;
import com.google.android.gms.ads.MobileAds;
import com.google.android.gms.ads.RequestConfiguration;
import com.google.android.gms.ads.interstitial.InterstitialAd;
import com.google.android.gms.ads.interstitial.InterstitialAdLoadCallback;
import com.korkutsoftware.hilalim.BuildConfig;

import java.util.ArrayList;
import java.util.List;

public class AdManager {

    private static final long INTERSTITIAL_COOLDOWN_MS = 120_000L;
    private static boolean isInitializing = false;
    private static boolean isSdkInitialized = false;
    private static final List<Runnable> pendingInitCallbacks = new ArrayList<>();
    private static InterstitialAd interstitialAd = null;
    private static boolean isLoadingInterstitial = false;
    private static long lastInterstitialShownMs = 0L;

    public static void init(@NonNull Context context) {
        init(context, null);
    }

    private static void init(@NonNull Context context, @Nullable Runnable onReady) {
        if (isSdkInitialized) {
            if (onReady != null) {
                onReady.run();
            }
            return;
        }
        if (onReady != null) {
            pendingInitCallbacks.add(onReady);
        }
        if (isInitializing) return;
        isInitializing = true;
        if (lastInterstitialShownMs == 0L) {
            lastInterstitialShownMs = System.currentTimeMillis();
        }
        try {
            Context appContext = context.getApplicationContext();
            // Families Policy: configure child-directed treatment, under-age consent,
            // and G-rated ad content BEFORE initializing MobileAds or loading any ad.
            RequestConfiguration requestConfiguration = MobileAds.getRequestConfiguration()
                    .toBuilder()
                    .setTagForChildDirectedTreatment(RequestConfiguration.TAG_FOR_CHILD_DIRECTED_TREATMENT_TRUE)
                    .setTagForUnderAgeOfConsent(RequestConfiguration.TAG_FOR_UNDER_AGE_OF_CONSENT_TRUE)
                    .setMaxAdContentRating(RequestConfiguration.MAX_AD_CONTENT_RATING_G)
                    .build();
            MobileAds.setRequestConfiguration(requestConfiguration);

            MobileAds.initialize(appContext, initializationStatus ->
                    new Handler(Looper.getMainLooper()).post(() -> {
                        isSdkInitialized = true;
                        isInitializing = false;
                        List<Runnable> callbacks = new ArrayList<>(pendingInitCallbacks);
                        pendingInitCallbacks.clear();
                        for (Runnable callback : callbacks) {
                            callback.run();
                        }
                        preloadInterstitial(appContext);
                    })
            );
        } catch (Throwable ignored) {
            isInitializing = false;
            pendingInitCallbacks.clear();
        }
    }

    public static AdView loadBanner(@NonNull Activity activity, @NonNull FrameLayout container) {
        return loadBanner(activity, container, container);
    }

    public static AdView loadBanner(@NonNull Activity activity, @NonNull View visibilityTarget, @NonNull FrameLayout container) {
        try {
            AdView adView = new AdView(activity);
            adView.setAdUnitId(BuildConfig.ADMOB_BANNER_ID);
            adView.setAdSize(getAdaptiveBannerSize(activity));

            visibilityTarget.setVisibility(View.GONE);
            adView.setAdListener(new AdListener() {
                @Override
                public void onAdLoaded() {
                    if (!activity.isFinishing() && !activity.isDestroyed()) {
                        visibilityTarget.setVisibility(View.VISIBLE);
                    }
                }

                @Override
                public void onAdFailedToLoad(@NonNull LoadAdError loadAdError) {
                    visibilityTarget.setVisibility(View.GONE);
                }
            });

            container.removeAllViews();
            container.addView(adView, new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
            ));

            init(activity, () -> {
                if (!activity.isFinishing() && !activity.isDestroyed()) {
                    adView.loadAd(new AdRequest.Builder().build());
                }
            });
            return adView;
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static AdSize getAdaptiveBannerSize(@NonNull Activity activity) {
        DisplayMetrics outMetrics = activity.getResources().getDisplayMetrics();
        int adWidthPixels = outMetrics.widthPixels;
        int adWidth = (int) (adWidthPixels / outMetrics.density);
        return AdSize.getCurrentOrientationAnchoredAdaptiveBannerAdSize(activity, adWidth);
    }

    public static void preloadInterstitial(@NonNull Context context) {
        if (!isSdkInitialized || interstitialAd != null || isLoadingInterstitial) return;
        isLoadingInterstitial = true;

        try {
            Context appContext = context.getApplicationContext();
            InterstitialAd.load(
                    appContext,
                    BuildConfig.ADMOB_INTERSTITIAL_ID,
                    new AdRequest.Builder().build(),
                    new InterstitialAdLoadCallback() {
                        @Override
                        public void onAdLoaded(@NonNull InterstitialAd ad) {
                            interstitialAd = ad;
                            isLoadingInterstitial = false;
                        }

                        @Override
                        public void onAdFailedToLoad(@NonNull LoadAdError loadAdError) {
                            interstitialAd = null;
                            isLoadingInterstitial = false;
                        }
                    }
            );
        } catch (Throwable ignored) {
            isLoadingInterstitial = false;
        }
    }

    public static void showInterstitialIfReady(@NonNull Activity activity, @NonNull Runnable onProceed) {
        if (activity.isFinishing() || activity.isDestroyed()) {
            return;
        }
        long now = System.currentTimeMillis();
        if (!isSdkInitialized || interstitialAd == null || (now - lastInterstitialShownMs) < INTERSTITIAL_COOLDOWN_MS) {
            preloadInterstitial(activity);
            onProceed.run();
            return;
        }

        InterstitialAd adToShow = interstitialAd;
        interstitialAd = null;
        adToShow.setFullScreenContentCallback(new FullScreenContentCallback() {
            @Override
            public void onAdDismissedFullScreenContent() {
                lastInterstitialShownMs = System.currentTimeMillis();
                preloadInterstitial(activity);
                onProceed.run();
            }

            @Override
            public void onAdFailedToShowFullScreenContent(@NonNull AdError adError) {
                preloadInterstitial(activity);
                onProceed.run();
            }
        });
        adToShow.show(activity);
    }
}
