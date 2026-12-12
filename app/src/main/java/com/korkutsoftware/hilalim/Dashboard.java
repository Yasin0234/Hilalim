package com.korkutsoftware.hilalim;

import android.content.Intent;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.TextView;
import com.korkutsoftware.hilalim.ui.BlurSourceFrameLayout;
import com.korkutsoftware.hilalim.ui.GlassBottomNavBar;
import com.korkutsoftware.hilalim.util.QuranImportHelper;
import androidx.activity.EdgeToEdge;
import androidx.activity.OnBackPressedCallback;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.appcompat.widget.Toolbar;
import androidx.core.graphics.Insets;
import androidx.core.view.GravityCompat;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.core.widget.NestedScrollView;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.gms.ads.AdView;
import com.google.android.material.navigation.NavigationView;
import com.korkutsoftware.hilalim.util.AdManager;
import com.korkutsoftware.hilalim.util.LocaleHelper;

import java.util.Arrays;

public class Dashboard extends BaseActivity implements NavigationView.OnNavigationItemSelectedListener {

    private DrawerLayout drawerLayout;
    private GlassBottomNavBar bottomNav;
    private View mainContent;
    private View adBannerWrapper;
    private NavigationView navigationView;
    private String currentLang;
    private AdView bannerAdView;

    private final FragmentManager.FragmentLifecycleCallbacks clearanceCallbacks =
            new FragmentManager.FragmentLifecycleCallbacks() {
                @Override
                public void onFragmentViewCreated(@NonNull FragmentManager fm, @NonNull Fragment f,
                                                  @NonNull View v, @Nullable Bundle savedInstanceState) {
                    if (f.getId() == R.id.fragment_container) {
                        v.post(Dashboard.this::applyFragmentBottomClearance);
                    }
                }
            };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        currentLang = LocaleHelper.getLanguage(this);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_dashboard);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayShowTitleEnabled(false);
        }

        drawerLayout = findViewById(R.id.drawer_layout);
        View drawerContainer = findViewById(R.id.drawer_container);
        if (drawerContainer != null) {
            float drawerRadius = 26f * getResources().getDisplayMetrics().density;
            drawerContainer.setClipToOutline(true);
            drawerContainer.setOutlineProvider(new android.view.ViewOutlineProvider() {
                @Override
                public void getOutline(View view, android.graphics.Outline outline) {
                    int w = view.getWidth();
                    int h = view.getHeight();
                    if (w <= 0 || h <= 0) return;
                    boolean isRtl = view.getLayoutDirection() == View.LAYOUT_DIRECTION_RTL;
                    int r = Math.round(drawerRadius);
                    if (isRtl) {
                        outline.setRoundRect(0, 0, w + r, h, drawerRadius);
                    } else {
                        outline.setRoundRect(-r, 0, w, h, drawerRadius);
                    }
                }
            });
        }
        navigationView = findViewById(R.id.nav_view);
        navigationView.setNavigationItemSelectedListener(this);

        ActionBarDrawerToggle toggle = new ActionBarDrawerToggle(
                this, drawerLayout, toolbar, R.string.drawer_open, R.string.drawer_close);
        toggle.setDrawerIndicatorEnabled(false);
        toggle.setHomeAsUpIndicator(R.drawable.ic_menu);
        toggle.setToolbarNavigationClickListener(v -> {
            if (drawerLayout.isDrawerOpen(GravityCompat.START)) {
                drawerLayout.closeDrawer(GravityCompat.START);
            } else {
                drawerLayout.openDrawer(GravityCompat.START);
            }
        });
        drawerLayout.addDrawerListener(toggle);
        toggle.syncState();
        toolbar.setNavigationIcon(R.drawable.ic_menu);

        TextView txtDrawerVersion = findViewById(R.id.txt_drawer_version);
        if (txtDrawerVersion != null) {
            txtDrawerVersion.setText(getString(R.string.app_version_format, getAppVersionName()));
        }

        BlurSourceFrameLayout fragmentContainer = findViewById(R.id.fragment_container);
        bottomNav = findViewById(R.id.bottom_navigation_container);
        bottomNav.bindBlurSource(fragmentContainer);
        bottomNav.setTabs(Arrays.asList(
                new GlassBottomNavBar.TabItem(R.id.nav_home, R.drawable.ic_glass_nav_home, R.string.nav_home),
                new GlassBottomNavBar.TabItem(R.id.nav_quran, R.drawable.ic_glass_nav_quran, R.string.nav_quran),
                new GlassBottomNavBar.TabItem(R.id.nav_qibla, R.drawable.ic_glass_nav_qibla, R.string.nav_qibla),
                new GlassBottomNavBar.TabItem(R.id.nav_tools, R.drawable.ic_glass_nav_tools, R.string.nav_tools)
        ));

        getSupportFragmentManager().registerFragmentLifecycleCallbacks(clearanceCallbacks, false);

        bottomNav.setOnItemSelectedListener(itemId -> {
            Fragment current = getSupportFragmentManager().findFragmentById(R.id.fragment_container);
            if (bottomNav.getSelectedItemId() == itemId && current != null) {
                return true;
            }

            Fragment selectedFragment = null;
            if (itemId == R.id.nav_home) {
                selectedFragment = new HomeFragment();
            } else if (itemId == R.id.nav_quran) {
                selectedFragment = new QuranFragment();
            } else if (itemId == R.id.nav_qibla) {
                selectedFragment = new KibleFragment();
            } else if (itemId == R.id.nav_tools) {
                selectedFragment = new AraclarFragment();
            }

            if (selectedFragment != null) {
                getSupportFragmentManager().beginTransaction()
                        .replace(R.id.fragment_container, selectedFragment)
                        .commit();
                navigationView.setCheckedItem(itemId);
            }
            return true;
        });

        if (savedInstanceState == null) {
            getSupportFragmentManager().beginTransaction()
                    .replace(R.id.fragment_container, new HomeFragment())
                    .commit();
            QuranImportHelper.importIfNeededAsync(this);
            bottomNav.setSelectedItemId(R.id.nav_home, false);
            navigationView.setCheckedItem(R.id.nav_home);
        }

        adBannerWrapper = findViewById(R.id.ad_banner_wrapper);
        FrameLayout adContainer = findViewById(R.id.ad_banner_container);
        if (adContainer != null) {
            bannerAdView = AdManager.loadBanner(this, adBannerWrapper != null ? adBannerWrapper : adContainer, adContainer);
        }

        mainContent = findViewById(R.id.main_content);
        View drawerFooter = findViewById(R.id.drawer_footer);
        View navHeader = navigationView.getHeaderCount() > 0 ? navigationView.getHeaderView(0) : null;
        int navHeaderTopBase = navHeader != null ? navHeader.getPaddingTop() : 0;
        int footerBottomBase = drawerFooter != null ? drawerFooter.getPaddingBottom() : 0;
        int bottomNavBaseMarginB = ((ViewGroup.MarginLayoutParams) bottomNav.getLayoutParams()).bottomMargin;

        View.OnLayoutChangeListener clearanceLayoutListener =
                (v, l, t, r, b, ol, ot, or, ob) -> applyFragmentBottomClearance();
        if (mainContent != null) {
            mainContent.addOnLayoutChangeListener(clearanceLayoutListener);
        }
        bottomNav.addOnLayoutChangeListener(clearanceLayoutListener);
        if (adBannerWrapper != null) {
            adBannerWrapper.addOnLayoutChangeListener(clearanceLayoutListener);
        }

        ViewCompat.setOnApplyWindowInsetsListener(drawerLayout, (v, insets) -> {
            Insets bars = insets.getInsets(
                    WindowInsetsCompat.Type.systemBars() | WindowInsetsCompat.Type.displayCutout());
            if (mainContent != null) {
                mainContent.setPadding(bars.left, bars.top, bars.right, 0);
            }
            if (bottomNav != null) {
                ViewGroup.MarginLayoutParams lp = (ViewGroup.MarginLayoutParams) bottomNav.getLayoutParams();
                int targetBottomMargin = bottomNavBaseMarginB + bars.bottom;
                if (lp.bottomMargin != targetBottomMargin) {
                    lp.bottomMargin = targetBottomMargin;
                    bottomNav.setLayoutParams(lp);
                }
            }
            if (navHeader != null) {
                navHeader.setPadding(
                        navHeader.getPaddingLeft(),
                        navHeaderTopBase + bars.top,
                        navHeader.getPaddingRight(),
                        navHeader.getPaddingBottom());
            }
            if (drawerFooter != null) {
                drawerFooter.setPadding(
                        drawerFooter.getPaddingLeft(),
                        drawerFooter.getPaddingTop(),
                        drawerFooter.getPaddingRight(),
                        footerBottomBase + bars.bottom);
            }
            return insets;
        });

        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                if (drawerLayout != null && drawerLayout.isDrawerOpen(GravityCompat.START)) {
                    drawerLayout.closeDrawer(GravityCompat.START);
                } else {
                    setEnabled(false);
                    getOnBackPressedDispatcher().onBackPressed();
                }
            }
        });
    }

    @Override
    protected void onRestoreInstanceState(@NonNull Bundle savedInstanceState) {
        super.onRestoreInstanceState(savedInstanceState);
        if (bottomNav != null && navigationView != null && bottomNav.getSelectedItemId() != View.NO_ID) {
            navigationView.setCheckedItem(bottomNav.getSelectedItemId());
        }
    }

    private void applyFragmentBottomClearance() {
        if (mainContent == null || bottomNav == null) {
            return;
        }
        Fragment active = getSupportFragmentManager().findFragmentById(R.id.fragment_container);
        if (active == null || active.getView() == null) {
            return;
        }
        int obstructionTop = (adBannerWrapper != null && adBannerWrapper.getVisibility() == View.VISIBLE)
                ? adBannerWrapper.getTop()
                : bottomNav.getTop();
        if (obstructionTop <= 0 || mainContent.getHeight() <= 0) {
            return;
        }

        int clearance = Math.max(0, mainContent.getHeight() - obstructionTop);
        View fragmentRoot = active.getView();
        View scrollTarget = findScrollableTarget(fragmentRoot);
        if (scrollTarget != null) {
            applyBottomPaddingWithBase(scrollTarget, clearance, true);
        } else {
            applyBottomPaddingWithBase(fragmentRoot, clearance, false);
        }
    }

    @Nullable
    private View findScrollableTarget(@Nullable View view) {
        if (view == null) {
            return null;
        }
        if (view instanceof NestedScrollView || view instanceof RecyclerView) {
            return view;
        }
        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int i = 0; i < group.getChildCount(); i++) {
                View match = findScrollableTarget(group.getChildAt(i));
                if (match != null) {
                    return match;
                }
            }
        }
        return null;
    }

    private void applyBottomPaddingWithBase(@NonNull View target, int clearance, boolean disableClipToPadding) {
        Object tag = target.getTag(R.id.tag_base_bottom_padding);
        int baseBottomPadding;
        if (tag instanceof Integer) {
            baseBottomPadding = (Integer) tag;
        } else {
            baseBottomPadding = target.getPaddingBottom();
            target.setTag(R.id.tag_base_bottom_padding, baseBottomPadding);
        }
        if (disableClipToPadding && target instanceof ViewGroup) {
            ((ViewGroup) target).setClipToPadding(false);
        }
        int desiredBottom = baseBottomPadding + clearance;
        if (target.getPaddingBottom() != desiredBottom) {
            target.setPadding(
                    target.getPaddingLeft(),
                    target.getPaddingTop(),
                    target.getPaddingRight(),
                    desiredBottom);
        }
    }

    private String getAppVersionName() {
        try {
            PackageInfo pInfo = getPackageManager().getPackageInfo(getPackageName(), 0);
            if (pInfo != null && pInfo.versionName != null) {
                return pInfo.versionName;
            }
        } catch (PackageManager.NameNotFoundException ignored) {
        }
        return BuildConfig.VERSION_NAME;
    }

    @Override
    public boolean onNavigationItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();
        boolean checkableDestination = true;

        if (id == R.id.nav_home) {
            bottomNav.setSelectedItemId(R.id.nav_home);
        } else if (id == R.id.nav_quran) {
            bottomNav.setSelectedItemId(R.id.nav_quran);
        } else if (id == R.id.nav_qibla) {
            bottomNav.setSelectedItemId(R.id.nav_qibla);
        } else if (id == R.id.nav_tools) {
            bottomNav.setSelectedItemId(R.id.nav_tools);
        } else if (id == R.id.nav_notifications) {
            checkableDestination = false;
            startActivity(new Intent(this, NotificationSettingsActivity.class));
        } else if (id == R.id.nav_location) {
            checkableDestination = false;
            startActivity(new Intent(this, LocationActivity.class));
        } else if (id == R.id.nav_language) {
            checkableDestination = false;
            Intent intent = new Intent(this, WelcomeActivity.class);
            intent.putExtra("language_only", true);
            startActivity(intent);
        } else if (id == R.id.nav_about) {
            checkableDestination = false;
            startActivity(new Intent(this, AboutActivity.class));
        }

        drawerLayout.closeDrawer(GravityCompat.START);
        return checkableDestination;
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (bannerAdView != null) {
            bannerAdView.resume();
        }
        if (currentLang != null && !currentLang.equals(LocaleHelper.getLanguage(this))) {
            recreate();
        }
    }

    @Override
    protected void onPause() {
        if (bannerAdView != null) {
            bannerAdView.pause();
        }
        super.onPause();
    }

    @Override
    protected void onDestroy() {
        getSupportFragmentManager().unregisterFragmentLifecycleCallbacks(clearanceCallbacks);
        if (bottomNav != null) {
            bottomNav.bindBlurSource(null);
        }
        if (bannerAdView != null) {
            bannerAdView.destroy();
        }
        super.onDestroy();
    }

    public void openQuranTab() {
        getSupportFragmentManager().beginTransaction()
                .replace(R.id.fragment_container, new QuranFragment())
                .commit();
        if (bottomNav != null) {
            bottomNav.setSelectedItemId(R.id.nav_quran, false);
        }
        if (navigationView != null) {
            navigationView.setCheckedItem(R.id.nav_quran);
        }
    }
}
