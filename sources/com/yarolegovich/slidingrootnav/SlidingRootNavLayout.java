package com.yarolegovich.slidingrootnav;

import android.content.Context;
import android.graphics.Rect;
import android.os.Bundle;
import android.os.Parcelable;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewConfiguration;
import android.widget.FrameLayout;
import androidx.core.view.ViewCompat;
import androidx.customview.widget.ViewDragHelper;
import com.yarolegovich.slidingrootnav.SlideGravity;
import com.yarolegovich.slidingrootnav.callback.DragListener;
import com.yarolegovich.slidingrootnav.callback.DragStateListener;
import com.yarolegovich.slidingrootnav.transform.RootTransformation;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

/* loaded from: classes2.dex */
public class SlidingRootNavLayout extends FrameLayout implements SlidingRootNav {
    private static final String EXTRA_IS_OPENED = "extra_is_opened";
    private static final String EXTRA_SHOULD_BLOCK_CLICK = "extra_should_block_click";
    private static final String EXTRA_SUPER = "extra_super";
    private static final Rect tempRect = new Rect();
    private final float FLING_MIN_VELOCITY;
    private ViewDragHelper dragHelper;
    private List<DragListener> dragListeners;
    private float dragProgress;
    private int dragState;
    private List<DragStateListener> dragStateListeners;
    private boolean isContentClickableWhenMenuOpened;
    private boolean isMenuHidden;
    private boolean isMenuLocked;
    private int maxDragDistance;
    private SlideGravity.Helper positionHelper;
    private RootTransformation rootTransformation;
    private View rootView;

    @Override // com.yarolegovich.slidingrootnav.SlidingRootNav
    public SlidingRootNavLayout getLayout() {
        return this;
    }

    public SlidingRootNavLayout(Context context) {
        super(context);
        this.dragListeners = new ArrayList();
        this.dragStateListeners = new ArrayList();
        this.FLING_MIN_VELOCITY = ViewConfiguration.get(context).getScaledMinimumFlingVelocity();
        this.dragHelper = ViewDragHelper.create(this, new ViewDragCallback());
        this.dragProgress = 0.0f;
        this.isMenuHidden = true;
    }

    @Override // android.view.ViewGroup
    public boolean onInterceptTouchEvent(MotionEvent motionEvent) {
        return (!this.isMenuLocked && this.dragHelper.shouldInterceptTouchEvent(motionEvent)) || shouldBlockClick(motionEvent);
    }

    @Override // android.view.View
    public boolean onTouchEvent(MotionEvent motionEvent) {
        this.dragHelper.processTouchEvent(motionEvent);
        return true;
    }

    @Override // android.widget.FrameLayout, android.view.ViewGroup, android.view.View
    protected void onLayout(boolean z, int i, int i2, int i3, int i4) {
        for (int i5 = 0; i5 < getChildCount(); i5++) {
            View childAt = getChildAt(i5);
            if (childAt == this.rootView) {
                int rootLeft = this.positionHelper.getRootLeft(this.dragProgress, this.maxDragDistance);
                childAt.layout(rootLeft, i2, (i3 - i) + rootLeft, i4);
            } else {
                childAt.layout(i, i2, i3, i4);
            }
        }
    }

    @Override // android.view.View
    public void computeScroll() {
        if (this.dragHelper.continueSettling(true)) {
            ViewCompat.postInvalidateOnAnimation(this);
        }
    }

    private void changeMenuVisibility(boolean z, float f) {
        this.isMenuHidden = calculateIsMenuHidden();
        if (z) {
            int leftToSettle = this.positionHelper.getLeftToSettle(f, this.maxDragDistance);
            ViewDragHelper viewDragHelper = this.dragHelper;
            View view = this.rootView;
            if (viewDragHelper.smoothSlideViewTo(view, leftToSettle, view.getTop())) {
                ViewCompat.postInvalidateOnAnimation(this);
                return;
            }
            return;
        }
        this.dragProgress = f;
        this.rootTransformation.transform(f, this.rootView);
        requestLayout();
    }

    @Override // com.yarolegovich.slidingrootnav.SlidingRootNav
    public boolean isMenuClosed() {
        return this.isMenuHidden;
    }

    @Override // com.yarolegovich.slidingrootnav.SlidingRootNav
    public boolean isMenuOpened() {
        return !this.isMenuHidden;
    }

    @Override // com.yarolegovich.slidingrootnav.SlidingRootNav
    public boolean isMenuLocked() {
        return this.isMenuLocked;
    }

    @Override // com.yarolegovich.slidingrootnav.SlidingRootNav
    public void closeMenu() {
        closeMenu(true);
    }

    @Override // com.yarolegovich.slidingrootnav.SlidingRootNav
    public void closeMenu(boolean z) {
        changeMenuVisibility(z, 0.0f);
    }

    @Override // com.yarolegovich.slidingrootnav.SlidingRootNav
    public void openMenu() {
        openMenu(true);
    }

    @Override // com.yarolegovich.slidingrootnav.SlidingRootNav
    public void openMenu(boolean z) {
        changeMenuVisibility(z, 1.0f);
    }

    @Override // com.yarolegovich.slidingrootnav.SlidingRootNav
    public void setMenuLocked(boolean z) {
        this.isMenuLocked = z;
    }

    public void setRootView(View view) {
        this.rootView = view;
    }

    public void setContentClickableWhenMenuOpened(boolean z) {
        this.isContentClickableWhenMenuOpened = z;
    }

    public void setRootTransformation(RootTransformation rootTransformation) {
        this.rootTransformation = rootTransformation;
    }

    public void setMaxDragDistance(int i) {
        this.maxDragDistance = i;
    }

    public void setGravity(SlideGravity slideGravity) {
        SlideGravity.Helper helperCreateHelper = slideGravity.createHelper();
        this.positionHelper = helperCreateHelper;
        helperCreateHelper.enableEdgeTrackingOn(this.dragHelper);
    }

    public void addDragListener(DragListener dragListener) {
        this.dragListeners.add(dragListener);
    }

    public void addDragStateListener(DragStateListener dragStateListener) {
        this.dragStateListeners.add(dragStateListener);
    }

    public void removeDragListener(DragListener dragListener) {
        this.dragListeners.remove(dragListener);
    }

    public void removeDragStateListener(DragStateListener dragStateListener) {
        this.dragStateListeners.remove(dragStateListener);
    }

    public float getDragProgress() {
        return this.dragProgress;
    }

    private boolean shouldBlockClick(MotionEvent motionEvent) {
        if (!this.isContentClickableWhenMenuOpened && this.rootView != null && isMenuOpened()) {
            View view = this.rootView;
            Rect rect = tempRect;
            view.getHitRect(rect);
            if (rect.contains((int) motionEvent.getX(), (int) motionEvent.getY())) {
                return true;
            }
        }
        return false;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void notifyDrag() {
        Iterator<DragListener> it = this.dragListeners.iterator();
        while (it.hasNext()) {
            it.next().onDrag(this.dragProgress);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void notifyDragStart() {
        Iterator<DragStateListener> it = this.dragStateListeners.iterator();
        while (it.hasNext()) {
            it.next().onDragStart();
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void notifyDragEnd(boolean z) {
        Iterator<DragStateListener> it = this.dragStateListeners.iterator();
        while (it.hasNext()) {
            it.next().onDragEnd(z);
        }
    }

    @Override // android.view.View
    protected Parcelable onSaveInstanceState() {
        Bundle bundle = new Bundle();
        bundle.putParcelable(EXTRA_SUPER, super.onSaveInstanceState());
        bundle.putInt(EXTRA_IS_OPENED, ((double) this.dragProgress) > 0.5d ? 1 : 0);
        bundle.putBoolean(EXTRA_SHOULD_BLOCK_CLICK, this.isContentClickableWhenMenuOpened);
        return bundle;
    }

    @Override // android.view.View
    protected void onRestoreInstanceState(Parcelable parcelable) {
        Bundle bundle = (Bundle) parcelable;
        super.onRestoreInstanceState(bundle.getParcelable(EXTRA_SUPER));
        changeMenuVisibility(false, bundle.getInt(EXTRA_IS_OPENED, 0));
        this.isMenuHidden = calculateIsMenuHidden();
        this.isContentClickableWhenMenuOpened = bundle.getBoolean(EXTRA_SHOULD_BLOCK_CLICK);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public boolean calculateIsMenuHidden() {
        return this.dragProgress == 0.0f;
    }

    private class ViewDragCallback extends ViewDragHelper.Callback {
        private boolean edgeTouched;

        private ViewDragCallback() {
        }

        @Override // androidx.customview.widget.ViewDragHelper.Callback
        public boolean tryCaptureView(View view, int i) {
            if (!SlidingRootNavLayout.this.isMenuLocked) {
                boolean z = this.edgeTouched;
                this.edgeTouched = false;
                if (SlidingRootNavLayout.this.isMenuClosed()) {
                    return view == SlidingRootNavLayout.this.rootView && z;
                }
                if (view != SlidingRootNavLayout.this.rootView) {
                    SlidingRootNavLayout.this.dragHelper.captureChildView(SlidingRootNavLayout.this.rootView, i);
                    return false;
                }
            }
            return true;
        }

        @Override // androidx.customview.widget.ViewDragHelper.Callback
        public void onViewPositionChanged(View view, int i, int i2, int i3, int i4) {
            if (SlidingRootNavLayout.this.isMenuLocked) {
                return;
            }
            SlidingRootNavLayout slidingRootNavLayout = SlidingRootNavLayout.this;
            slidingRootNavLayout.dragProgress = slidingRootNavLayout.positionHelper.getDragProgress(i, SlidingRootNavLayout.this.maxDragDistance);
            SlidingRootNavLayout.this.rootTransformation.transform(SlidingRootNavLayout.this.dragProgress, SlidingRootNavLayout.this.rootView);
            SlidingRootNavLayout.this.notifyDrag();
            SlidingRootNavLayout.this.invalidate();
        }

        @Override // androidx.customview.widget.ViewDragHelper.Callback
        public void onViewReleased(View view, float f, float f2) {
            if (SlidingRootNavLayout.this.isMenuLocked) {
                return;
            }
            SlidingRootNavLayout.this.dragHelper.settleCapturedViewAt(Math.abs(f) < SlidingRootNavLayout.this.FLING_MIN_VELOCITY ? SlidingRootNavLayout.this.positionHelper.getLeftToSettle(SlidingRootNavLayout.this.dragProgress, SlidingRootNavLayout.this.maxDragDistance) : SlidingRootNavLayout.this.positionHelper.getLeftAfterFling(f, SlidingRootNavLayout.this.maxDragDistance), SlidingRootNavLayout.this.rootView.getTop());
            SlidingRootNavLayout.this.invalidate();
        }

        @Override // androidx.customview.widget.ViewDragHelper.Callback
        public void onViewDragStateChanged(int i) {
            if (!SlidingRootNavLayout.this.isMenuLocked) {
                if (SlidingRootNavLayout.this.dragState != 0 || i == 0) {
                    if (SlidingRootNavLayout.this.dragState != 0 && i == 0) {
                        SlidingRootNavLayout slidingRootNavLayout = SlidingRootNavLayout.this;
                        slidingRootNavLayout.isMenuHidden = slidingRootNavLayout.calculateIsMenuHidden();
                        SlidingRootNavLayout slidingRootNavLayout2 = SlidingRootNavLayout.this;
                        slidingRootNavLayout2.notifyDragEnd(slidingRootNavLayout2.isMenuOpened());
                    }
                } else {
                    SlidingRootNavLayout.this.notifyDragStart();
                }
            } else if (SlidingRootNavLayout.this.dragState != 0 || i == 0) {
                if (SlidingRootNavLayout.this.dragState != 0 && i == 0) {
                    SlidingRootNavLayout slidingRootNavLayout3 = SlidingRootNavLayout.this;
                    slidingRootNavLayout3.notifyDragEnd(slidingRootNavLayout3.isMenuOpened());
                }
            } else {
                SlidingRootNavLayout.this.notifyDragStart();
            }
            SlidingRootNavLayout.this.dragState = i;
        }

        @Override // androidx.customview.widget.ViewDragHelper.Callback
        public void onEdgeTouched(int i, int i2) {
            this.edgeTouched = true;
        }

        @Override // androidx.customview.widget.ViewDragHelper.Callback
        public int getViewHorizontalDragRange(View view) {
            if (SlidingRootNavLayout.this.isMenuLocked || view != SlidingRootNavLayout.this.rootView) {
                return 0;
            }
            return SlidingRootNavLayout.this.maxDragDistance;
        }

        @Override // androidx.customview.widget.ViewDragHelper.Callback
        public int clampViewPositionHorizontal(View view, int i, int i2) {
            if (SlidingRootNavLayout.this.isMenuLocked) {
                return 0;
            }
            return SlidingRootNavLayout.this.positionHelper.clampViewPosition(i, SlidingRootNavLayout.this.maxDragDistance);
        }
    }
}
