package com.hyll.View;

import android.content.Context;
import android.util.AttributeSet;
import android.view.GestureDetector;
import android.view.MotionEvent;
import android.widget.RelativeLayout;
import com.hyll.Activity.MainActivity;

/* loaded from: classes2.dex */
public class TabRelativeLayout extends RelativeLayout implements GestureDetector.OnGestureListener {
    private static final int FLING_MIN_DISTANCE = 3000;
    private static final int FLING_MIN_VELOCITY = 4000;
    private MainActivity _active;
    private float mCurPosX;
    private float mCurPosY;
    GestureDetector mDetector;
    private float mPosX;
    private float mPosY;
    boolean skip;

    @Override // android.view.GestureDetector.OnGestureListener
    public boolean onDown(MotionEvent motionEvent) {
        return true;
    }

    @Override // android.view.GestureDetector.OnGestureListener
    public void onLongPress(MotionEvent motionEvent) {
    }

    @Override // android.view.GestureDetector.OnGestureListener
    public boolean onScroll(MotionEvent motionEvent, MotionEvent motionEvent2, float f, float f2) {
        return false;
    }

    @Override // android.view.GestureDetector.OnGestureListener
    public void onShowPress(MotionEvent motionEvent) {
    }

    @Override // android.view.GestureDetector.OnGestureListener
    public boolean onSingleTapUp(MotionEvent motionEvent) {
        return false;
    }

    public TabRelativeLayout(Context context) {
        super(context);
        this.skip = false;
        this._active = null;
        initDetector();
    }

    public TabRelativeLayout(Context context, AttributeSet attributeSet, int i) {
        super(context, attributeSet, i);
        this.skip = false;
        this._active = null;
        initDetector();
    }

    public TabRelativeLayout(Context context, AttributeSet attributeSet) {
        super(context, attributeSet);
        this.skip = false;
        this._active = null;
        initDetector();
    }

    public void setSkip(boolean z) {
        this.skip = z;
    }

    public void initDetector() {
        if (this.mDetector == null) {
            this.mDetector = new GestureDetector(this);
        }
    }

    @Override // android.view.View
    public boolean onTouchEvent(MotionEvent motionEvent) {
        if (this.skip) {
            return super.onTouchEvent(motionEvent);
        }
        initDetector();
        return this.mDetector.onTouchEvent(motionEvent);
    }

    public void setActivite(MainActivity mainActivity) {
        this._active = mainActivity;
    }

    @Override // android.view.GestureDetector.OnGestureListener
    public boolean onFling(MotionEvent motionEvent, MotionEvent motionEvent2, float f, float f2) {
        MainActivity mainActivity;
        if (f > 4000.0f) {
            MainActivity mainActivity2 = this._active;
            if (mainActivity2 == null) {
                return false;
            }
            mainActivity2.onFling(1);
            return false;
        }
        if (f >= -4000.0f || (mainActivity = this._active) == null) {
            return false;
        }
        mainActivity.onFling(2);
        return false;
    }
}
