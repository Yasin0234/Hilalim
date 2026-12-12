package com.korkutsoftware.hilalim.ui;

import android.content.Context;
import android.graphics.Canvas;
import android.util.AttributeSet;
import android.view.View;
import android.view.ViewTreeObserver;
import android.widget.FrameLayout;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import java.lang.ref.WeakReference;

/**
 * Container that notifies an attached glass backdrop view whenever its visible
 * content redraws or scrolls, without triggering recursive capture loops.
 */
public class BlurSourceFrameLayout extends FrameLayout {

    private WeakReference<View> blurTargetRef;
    private boolean isCapturing = false;
    private boolean listenersAttached = false;

    private final ViewTreeObserver.OnScrollChangedListener scrollListener = this::notifyBlurTarget;
    private final ViewTreeObserver.OnGlobalLayoutListener layoutListener = this::notifyBlurTarget;

    public BlurSourceFrameLayout(@NonNull Context context) {
        super(context);
    }

    public BlurSourceFrameLayout(@NonNull Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
    }

    public BlurSourceFrameLayout(@NonNull Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
    }

    public void setBlurTarget(@Nullable View target) {
        blurTargetRef = target != null ? new WeakReference<>(target) : null;
        attachObserverListenersIfNeeded();
        notifyBlurTarget();
    }

    public void drawInsideCapture(@NonNull Canvas canvas) {
        if (isCapturing) {
            return;
        }
        isCapturing = true;
        try {
            draw(canvas);
        } finally {
            isCapturing = false;
        }
    }

    private void notifyBlurTarget() {
        if (isCapturing || blurTargetRef == null) {
            return;
        }
        View target = blurTargetRef.get();
        if (target != null && target.isShown()) {
            target.postInvalidateOnAnimation();
        }
    }

    @Override
    protected void dispatchDraw(@NonNull Canvas canvas) {
        super.dispatchDraw(canvas);
        if (!isCapturing) {
            notifyBlurTarget();
        }
    }

    @Override
    protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        attachObserverListenersIfNeeded();
    }

    @Override
    protected void onDetachedFromWindow() {
        detachObserverListeners();
        super.onDetachedFromWindow();
    }

    private void attachObserverListenersIfNeeded() {
        if (listenersAttached || !isAttachedToWindow()) {
            return;
        }
        ViewTreeObserver vto = getViewTreeObserver();
        if (vto.isAlive()) {
            vto.addOnScrollChangedListener(scrollListener);
            vto.addOnGlobalLayoutListener(layoutListener);
            listenersAttached = true;
        }
    }

    private void detachObserverListeners() {
        if (!listenersAttached) {
            return;
        }
        ViewTreeObserver vto = getViewTreeObserver();
        if (vto.isAlive()) {
            vto.removeOnScrollChangedListener(scrollListener);
            vto.removeOnGlobalLayoutListener(layoutListener);
        }
        listenersAttached = false;
    }
}
