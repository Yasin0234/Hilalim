package com.korkutsoftware.hilalim.ui;

import android.animation.ArgbEvaluator;
import android.animation.ValueAnimator;
import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Canvas;
import android.graphics.LinearGradient;
import android.graphics.Outline;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.RenderEffect;
import android.graphics.Shader;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.os.Parcel;
import android.os.Parcelable;
import android.util.AttributeSet;
import android.view.Gravity;
import android.view.HapticFeedbackConstants;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewOutlineProvider;
import android.view.animation.PathInterpolator;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;

import androidx.annotation.DrawableRes;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.annotation.StringRes;
import androidx.appcompat.widget.TooltipCompat;
import androidx.core.content.ContextCompat;

import com.korkutsoftware.hilalim.R;

import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.List;

/**
 * Floating pill-shaped frosted glass bottom navigation bar with live backdrop blur
 * on Android 12+ (API 31+), smooth sliding capsule active indicator, and responsive
 * sizing across all phone and tablet screens.
 */
public class GlassBottomNavBar extends FrameLayout {

    public interface OnItemSelectedListener {
        boolean onItemSelected(int itemId);
    }

    public static final class TabItem {
        public final int id;
        @DrawableRes
        public final int iconRes;
        @StringRes
        public final int titleRes;

        public TabItem(int id, @DrawableRes int iconRes, @StringRes int titleRes) {
            this.id = id;
            this.iconRes = iconRes;
            this.titleRes = titleRes;
        }
    }

    private static final long INDICATOR_ANIM_MS = 260L;
    private static final PathInterpolator SPRING_EASE_OUT = new PathInterpolator(0.22f, 1f, 0.36f, 1f);

    private final List<TabItem> tabs = new ArrayList<>();
    private final List<FrameLayout> tabContainers = new ArrayList<>();
    private final List<ImageView> tabIcons = new ArrayList<>();

    private BackdropBlurView backdropBlurView;
    private View indicatorView;
    private GradientDrawable indicatorDrawable;
    private LinearLayout tabsContainer;

    private int selectedItemId = View.NO_ID;
    private int selectedIndex = -1;
    private OnItemSelectedListener listener;

    private int activeIconColor;
    private int inactiveIconColor;
    private int iconSizePx;
    private int indicatorInsetHPx;
    private int indicatorInsetVPx;

    public GlassBottomNavBar(@NonNull Context context) {
        super(context);
        init(context);
    }

    public GlassBottomNavBar(@NonNull Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        init(context);
    }

    public GlassBottomNavBar(@NonNull Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init(context);
    }

    private void init(@NonNull Context context) {
        setClipChildren(false);
        setClipToOutline(true);
        setOutlineProvider(new ViewOutlineProvider() {
            @Override
            public void getOutline(View view, Outline outline) {
                int w = view.getWidth();
                int h = view.getHeight();
                if (w > 0 && h > 0) {
                    outline.setRoundRect(0, 0, w, h, Math.min(w, h) / 2f);
                }
            }
        });

        float density = context.getResources().getDisplayMetrics().density;
        setElevation(10f * density);

        activeIconColor = ContextCompat.getColor(context, R.color.glass_nav_icon_active);
        inactiveIconColor = ContextCompat.getColor(context, R.color.glass_nav_icon_inactive);
        iconSizePx = context.getResources().getDimensionPixelSize(R.dimen.bottom_nav_icon_size);
        indicatorInsetHPx = context.getResources().getDimensionPixelSize(R.dimen.bottom_nav_indicator_inset_h);
        indicatorInsetVPx = context.getResources().getDimensionPixelSize(R.dimen.bottom_nav_indicator_inset_v);

        int bleedPx = Math.round(14f * density);
        backdropBlurView = new BackdropBlurView(context);
        LayoutParams backdropParams = new LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
        );
        backdropParams.setMargins(-bleedPx, -bleedPx, -bleedPx, -bleedPx);
        addView(backdropBlurView, backdropParams);

        GlassOverlayView glassOverlayView = new GlassOverlayView(context, Build.VERSION.SDK_INT >= Build.VERSION_CODES.S);
        addView(glassOverlayView, new LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
        ));

        indicatorDrawable = new GradientDrawable();
        indicatorDrawable.setShape(GradientDrawable.RECTANGLE);
        indicatorDrawable.setColor(ContextCompat.getColor(context, R.color.glass_nav_indicator));

        indicatorView = new View(context);
        indicatorView.setBackground(indicatorDrawable);
        indicatorView.setVisibility(INVISIBLE);
        addView(indicatorView, new LayoutParams(0, 0));

        tabsContainer = new LinearLayout(context);
        tabsContainer.setOrientation(LinearLayout.HORIZONTAL);
        tabsContainer.setGravity(Gravity.CENTER_VERTICAL);
        tabsContainer.setPadding(indicatorInsetHPx, 0, indicatorInsetHPx, 0);
        addView(tabsContainer, new LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
        ));

        addOnLayoutChangeListener((v, left, top, right, bottom, oldLeft, oldTop, oldRight, oldBottom) -> {
            if ((right - left) != (oldRight - oldLeft) || (bottom - top) != (oldBottom - oldTop)) {
                invalidateOutline();
                if (selectedIndex >= 0) {
                    post(() -> positionIndicator(selectedIndex, false));
                }
            }
        });
    }

    public void bindBlurSource(@Nullable BlurSourceFrameLayout source) {
        if (source != null) {
            backdropBlurView.setBlurSource(source);
            source.setBlurTarget(backdropBlurView);
        } else {
            backdropBlurView.setBlurSource(null);
        }
    }

    public void setOnItemSelectedListener(@Nullable OnItemSelectedListener listener) {
        this.listener = listener;
    }

    public void setTabs(@NonNull List<TabItem> items) {
        tabs.clear();
        tabs.addAll(items);
        tabsContainer.removeAllViews();
        tabContainers.clear();
        tabIcons.clear();

        Context context = getContext();
        for (int i = 0; i < tabs.size(); i++) {
            final int index = i;
            final TabItem item = tabs.get(i);

            FrameLayout slot = new FrameLayout(context);
            LinearLayout.LayoutParams slotParams = new LinearLayout.LayoutParams(
                    0, ViewGroup.LayoutParams.MATCH_PARENT, 1f);
            slot.setLayoutParams(slotParams);
            slot.setClickable(true);
            slot.setFocusable(true);

            String title = context.getString(item.titleRes);
            slot.setContentDescription(title);
            TooltipCompat.setTooltipText(slot, title);

            ImageView icon = new ImageView(context);
            LayoutParams iconParams = new LayoutParams(iconSizePx, iconSizePx, Gravity.CENTER);
            icon.setLayoutParams(iconParams);
            icon.setScaleType(ImageView.ScaleType.FIT_CENTER);
            icon.setImageResource(item.iconRes);
            icon.setImageTintList(ColorStateList.valueOf(inactiveIconColor));
            icon.setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);

            slot.addView(icon);
            slot.setOnClickListener(v -> {
                v.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY);
                selectTabInternal(index, true, true);
            });

            tabsContainer.addView(slot);
            tabContainers.add(slot);
            tabIcons.add(icon);
        }

        if (selectedItemId != View.NO_ID) {
            setSelectedItemId(selectedItemId, false);
        } else if (!tabs.isEmpty()) {
            selectTabInternal(0, false, false);
        }
    }

    public void setSelectedItemId(int itemId) {
        setSelectedItemId(itemId, true);
    }

    public void setSelectedItemId(int itemId, boolean notifyListener) {
        for (int i = 0; i < tabs.size(); i++) {
            if (tabs.get(i).id == itemId) {
                boolean animate = selectedIndex >= 0 && isLaidOut();
                selectTabInternal(i, animate, notifyListener);
                return;
            }
        }
        selectedItemId = itemId;
    }

    public int getSelectedItemId() {
        return selectedItemId;
    }

    private void selectTabInternal(int index, boolean animate, boolean notifyListener) {
        if (index < 0 || index >= tabs.size()) {
            return;
        }
        TabItem target = tabs.get(index);
        if (notifyListener && listener != null) {
            boolean accepted = listener.onItemSelected(target.id);
            if (!accepted) {
                return;
            }
        }

        int previousIndex = selectedIndex;
        selectedIndex = index;
        selectedItemId = target.id;

        for (int i = 0; i < tabContainers.size(); i++) {
            boolean isSelected = (i == index);
            tabContainers.get(i).setSelected(isSelected);
            ImageView icon = tabIcons.get(i);
            float targetScale = isSelected ? 1.07f : 1.0f;
            int targetTint = isSelected ? activeIconColor : inactiveIconColor;

            if (animate && (i == index || i == previousIndex)) {
                icon.animate()
                        .scaleX(targetScale)
                        .scaleY(targetScale)
                        .setDuration(INDICATOR_ANIM_MS)
                        .setInterpolator(SPRING_EASE_OUT)
                        .start();
                animateIconTint(icon, isSelected ? inactiveIconColor : activeIconColor, targetTint);
            } else {
                icon.animate().cancel();
                icon.setScaleX(targetScale);
                icon.setScaleY(targetScale);
                icon.setImageTintList(ColorStateList.valueOf(targetTint));
            }
        }

        positionIndicator(index, animate && previousIndex >= 0);
    }

    private void animateIconTint(@NonNull ImageView icon, int fromColor, int toColor) {
        ValueAnimator animator = ValueAnimator.ofObject(new ArgbEvaluator(), fromColor, toColor);
        animator.setDuration(INDICATOR_ANIM_MS);
        animator.addUpdateListener(anim ->
                icon.setImageTintList(ColorStateList.valueOf((int) anim.getAnimatedValue())));
        animator.start();
    }

    private void positionIndicator(int index, boolean animate) {
        if (index < 0 || index >= tabContainers.size()) {
            return;
        }
        FrameLayout slot = tabContainers.get(index);
        int barHeight = getHeight();
        int slotWidth = slot.getWidth();
        if (barHeight <= 0 || slotWidth <= 0) {
            post(() -> positionIndicator(index, false));
            return;
        }

        int indicatorHeight = Math.max(1, barHeight - (2 * indicatorInsetVPx));
        int indicatorWidth = Math.max(indicatorHeight, slotWidth - indicatorInsetHPx);
        float targetX = tabsContainer.getLeft() + slot.getLeft() + (slotWidth - indicatorWidth) / 2f;
        float targetY = indicatorInsetVPx;

        indicatorDrawable.setCornerRadius(indicatorHeight / 2f);

        ViewGroup.LayoutParams lp = indicatorView.getLayoutParams();
        if (lp.width != indicatorWidth || lp.height != indicatorHeight) {
            lp.width = indicatorWidth;
            lp.height = indicatorHeight;
            indicatorView.setLayoutParams(lp);
        }

        indicatorView.setY(targetY);
        if (indicatorView.getVisibility() != VISIBLE || !animate) {
            indicatorView.animate().cancel();
            indicatorView.setX(targetX);
            indicatorView.setVisibility(VISIBLE);
        } else {
            indicatorView.animate()
                    .x(targetX)
                    .setDuration(INDICATOR_ANIM_MS)
                    .setInterpolator(SPRING_EASE_OUT)
                    .start();
        }
    }

    @Nullable
    @Override
    protected Parcelable onSaveInstanceState() {
        Parcelable superState = super.onSaveInstanceState();
        SavedState state = new SavedState(superState);
        state.selectedItemId = selectedItemId;
        return state;
    }

    @Override
    protected void onRestoreInstanceState(Parcelable state) {
        if (!(state instanceof SavedState)) {
            super.onRestoreInstanceState(state);
            return;
        }
        SavedState savedState = (SavedState) state;
        super.onRestoreInstanceState(savedState.getSuperState());
        setSelectedItemId(savedState.selectedItemId, false);
    }

    private static final class SavedState extends BaseSavedState {
        int selectedItemId;

        SavedState(Parcelable superState) {
            super(superState);
        }

        private SavedState(Parcel in) {
            super(in);
            selectedItemId = in.readInt();
        }

        @Override
        public void writeToParcel(Parcel out, int flags) {
            super.writeToParcel(out, flags);
            out.writeInt(selectedItemId);
        }

        public static final Creator<SavedState> CREATOR = new Creator<>() {
            @Override
            public SavedState createFromParcel(Parcel in) {
                return new SavedState(in);
            }

            @Override
            public SavedState[] newArray(int size) {
                return new SavedState[size];
            }
        };
    }

    /**
     * Captures the region of BlurSourceFrameLayout behind this pill bar and applies
     * GPU-accelerated RenderEffect blur on Android 12+ (API 31+).
     */
    private static final class BackdropBlurView extends View {
        private WeakReference<BlurSourceFrameLayout> blurSourceRef;
        private final int[] sourceLoc = new int[2];
        private final int[] selfLoc = new int[2];

        BackdropBlurView(@NonNull Context context) {
            super(context);
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                float radiusPx = 22f * context.getResources().getDisplayMetrics().density;
                setRenderEffect(RenderEffect.createBlurEffect(radiusPx, radiusPx, Shader.TileMode.CLAMP));
            }
        }

        void setBlurSource(@Nullable BlurSourceFrameLayout source) {
            blurSourceRef = source != null ? new WeakReference<>(source) : null;
            invalidate();
        }

        @Override
        protected void onDraw(@NonNull Canvas canvas) {
            if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S || !canvas.isHardwareAccelerated()) {
                return;
            }
            BlurSourceFrameLayout source = blurSourceRef != null ? blurSourceRef.get() : null;
            if (source == null || !source.isAttachedToWindow() || getWidth() <= 0 || getHeight() <= 0) {
                return;
            }

            source.getLocationInWindow(sourceLoc);
            getLocationInWindow(selfLoc);

            float dx = sourceLoc[0] - selfLoc[0];
            float dy = sourceLoc[1] - selfLoc[1];

            int saveCount = canvas.save();
            try {
                canvas.clipRect(0, 0, getWidth(), getHeight());
                canvas.translate(dx, dy);
                source.drawInsideCapture(canvas);
            } catch (Throwable ignored) {
                // Fall back gracefully to translucent glass surface if capture fails on any device
            } finally {
                canvas.restoreToCount(saveCount);
            }
        }
    }

    /**
     * Draws the frosted translucent glass gradient sheen and crisp specular rim border.
     */
    private static final class GlassOverlayView extends View {
        private final Paint fillPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint outerHairlinePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint borderPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final RectF bounds = new RectF();
        private final float borderWidthPx;
        private final float hairlineWidthPx;
        private final int topColor;
        private final int midColor;
        private final int bottomColor;

        GlassOverlayView(@NonNull Context context, boolean hasLiveBlur) {
            super(context);
            float density = context.getResources().getDisplayMetrics().density;
            borderWidthPx = 1.25f * density;
            hairlineWidthPx = 0.75f * density;

            if (hasLiveBlur) {
                topColor = ContextCompat.getColor(context, R.color.glass_nav_tint_top);
                midColor = ContextCompat.getColor(context, R.color.glass_nav_tint_mid);
                bottomColor = ContextCompat.getColor(context, R.color.glass_nav_tint_bottom);
            } else {
                topColor = ContextCompat.getColor(context, R.color.glass_nav_fallback_top);
                midColor = ContextCompat.getColor(context, R.color.glass_nav_fallback_top);
                bottomColor = ContextCompat.getColor(context, R.color.glass_nav_fallback_bottom);
            }

            fillPaint.setStyle(Paint.Style.FILL);

            outerHairlinePaint.setStyle(Paint.Style.STROKE);
            outerHairlinePaint.setStrokeWidth(hairlineWidthPx);
            outerHairlinePaint.setColor(ContextCompat.getColor(context, R.color.glass_nav_outer_hairline));

            borderPaint.setStyle(Paint.Style.STROKE);
            borderPaint.setStrokeWidth(borderWidthPx);
            borderPaint.setColor(ContextCompat.getColor(context, R.color.glass_nav_border));
        }

        @Override
        protected void onSizeChanged(int w, int h, int oldw, int oldh) {
            super.onSizeChanged(w, h, oldw, oldh);
            if (h > 0) {
                fillPaint.setShader(new LinearGradient(
                        0f, 0f, 0f, h,
                        new int[]{topColor, midColor, bottomColor},
                        new float[]{0f, 0.5f, 1f},
                        Shader.TileMode.CLAMP
                ));
            }
        }

        @Override
        protected void onDraw(@NonNull Canvas canvas) {
            int w = getWidth();
            int h = getHeight();
            if (w <= 0 || h <= 0) {
                return;
            }

            float radius = Math.min(w, h) / 2f;
            bounds.set(0f, 0f, w, h);
            canvas.drawRoundRect(bounds, radius, radius, fillPaint);

            float outerInset = hairlineWidthPx / 2f;
            bounds.set(outerInset, outerInset, w - outerInset, h - outerInset);
            canvas.drawRoundRect(bounds, Math.max(0f, radius - outerInset), Math.max(0f, radius - outerInset), outerHairlinePaint);

            float borderInset = hairlineWidthPx + (borderWidthPx / 2f);
            bounds.set(borderInset, borderInset, w - borderInset, h - borderInset);
            canvas.drawRoundRect(bounds, Math.max(0f, radius - borderInset), Math.max(0f, radius - borderInset), borderPaint);
        }
    }
}
