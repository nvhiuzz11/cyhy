package com.monke.mprogressbar;

import android.content.Context;
import android.content.res.TypedArray;
import android.graphics.Bitmap;
import android.graphics.BitmapShader;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.StateListDrawable;
import android.os.Handler;
import android.os.Looper;
import android.util.AttributeSet;
import android.view.View;
import androidx.core.view.ViewCompat;

/* loaded from: classes2.dex */
public class MVerProgressBar extends View {
    private int bgBorderColor;
    private Paint bgBorderPaint;
    private int bgBorderWidth;
    private Drawable bgDrawable;
    private int bgDrawableType;
    private Paint bgPaint;
    private BitmapShader bgShader;
    private Boolean canTouch;
    private StateListDrawable cursorDrawable;
    private int cursorDrawableHeight;
    private int cursorDrawableWidth;
    private float durProgress;
    private float durProgressFinal;
    private Drawable fontDrawable;
    private int fontDrawableType;
    private Paint fontPaint;
    private BitmapShader fontShader;
    private Handler handler;
    private float maxProgress;
    private OnProgressListener progressListener;
    private int progressWidth;
    private int radius;
    private RectF rectFBg;
    private RectF rectFFont;
    private float speed;
    private int startbottom;

    public MVerProgressBar(Context context) {
        this(context, null);
    }

    public MVerProgressBar(Context context, AttributeSet attributeSet) {
        this(context, attributeSet, 0);
    }

    public MVerProgressBar(Context context, AttributeSet attributeSet, int i) {
        super(context, attributeSet, i);
        this.canTouch = true;
        this.speed = 1.0f;
        this.maxProgress = 100.0f;
        this.durProgress = 0.0f;
        this.durProgressFinal = 0.0f;
        this.fontDrawableType = 0;
        this.bgDrawableType = 0;
        this.bgBorderColor = ViewCompat.MEASURED_SIZE_MASK;
        this.bgBorderWidth = 0;
        this.radius = 0;
        this.startbottom = 0;
        this.progressWidth = -1;
        this.cursorDrawableWidth = dip2px(15.0f);
        this.cursorDrawableHeight = dip2px(15.0f);
        init(context, attributeSet, i);
        this.handler = new Handler(Looper.getMainLooper());
        Paint paint = new Paint();
        this.bgBorderPaint = paint;
        paint.setFilterBitmap(true);
        this.bgBorderPaint.setAntiAlias(true);
        Paint paint2 = new Paint();
        this.bgPaint = paint2;
        paint2.setFilterBitmap(true);
        this.bgPaint.setAntiAlias(true);
        this.bgPaint.setStyle(Paint.Style.FILL);
        this.bgPaint.setStrokeWidth(1.0f);
        Paint paint3 = new Paint();
        this.fontPaint = paint3;
        paint3.setFilterBitmap(true);
        this.fontPaint.setAntiAlias(true);
        this.fontPaint.setStyle(Paint.Style.FILL);
        this.fontPaint.setStrokeWidth(1.0f);
    }

    private void init(Context context, AttributeSet attributeSet, int i) {
        TypedArray typedArrayObtainStyledAttributes = context.obtainStyledAttributes(attributeSet, R.styleable.MProgressBar);
        this.canTouch = Boolean.valueOf(typedArrayObtainStyledAttributes.getBoolean(R.styleable.MProgressBar_cantouch, this.canTouch.booleanValue()));
        this.bgBorderColor = typedArrayObtainStyledAttributes.getColor(R.styleable.MProgressBar_bgbordercolor, this.bgBorderColor);
        this.bgBorderWidth = typedArrayObtainStyledAttributes.getDimensionPixelSize(R.styleable.MProgressBar_bgborderwidth, this.bgBorderWidth);
        Drawable drawable = typedArrayObtainStyledAttributes.getDrawable(R.styleable.MProgressBar_bgdrawable);
        this.bgDrawable = drawable;
        if (drawable == null) {
            this.bgDrawable = new ColorDrawable(-4079167);
        }
        this.bgDrawableType = typedArrayObtainStyledAttributes.getInt(R.styleable.MProgressBar_bgdrawable_type, this.bgDrawableType);
        Drawable drawable2 = typedArrayObtainStyledAttributes.getDrawable(R.styleable.MProgressBar_fontdrawable);
        this.fontDrawable = drawable2;
        if (drawable2 == null) {
            this.fontDrawable = new ColorDrawable(-16724737);
        }
        this.fontDrawableType = typedArrayObtainStyledAttributes.getInt(R.styleable.MProgressBar_fontdrawable_type, this.fontDrawableType);
        this.maxProgress = typedArrayObtainStyledAttributes.getFloat(R.styleable.MProgressBar_maxprogress, this.maxProgress);
        float f = typedArrayObtainStyledAttributes.getFloat(R.styleable.MProgressBar_durprogress, this.durProgress);
        this.durProgress = f;
        this.durProgressFinal = f;
        this.radius = typedArrayObtainStyledAttributes.getDimensionPixelSize(R.styleable.MProgressBar_radius, this.radius);
        this.startbottom = typedArrayObtainStyledAttributes.getInt(R.styleable.MProgressBar_startTopOrBottom, this.startbottom);
        this.progressWidth = typedArrayObtainStyledAttributes.getDimensionPixelSize(R.styleable.MProgressBar_progresswidth, this.progressWidth);
        try {
            if (typedArrayObtainStyledAttributes.getDrawable(R.styleable.MProgressBar_cursordrawable) != null) {
                if (typedArrayObtainStyledAttributes.getDrawable(R.styleable.MProgressBar_cursordrawable) instanceof StateListDrawable) {
                    this.cursorDrawable = (StateListDrawable) typedArrayObtainStyledAttributes.getDrawable(R.styleable.MProgressBar_cursordrawable);
                } else {
                    this.cursorDrawable = new StateListDrawable();
                    this.cursorDrawable.addState(new int[0], typedArrayObtainStyledAttributes.getDrawable(R.styleable.MProgressBar_cursordrawable));
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        this.cursorDrawableWidth = typedArrayObtainStyledAttributes.getDimensionPixelSize(R.styleable.MProgressBar_cursordrawable_width, this.cursorDrawableWidth);
        this.cursorDrawableHeight = typedArrayObtainStyledAttributes.getDimensionPixelSize(R.styleable.MProgressBar_cursordrawable_height, this.cursorDrawableHeight);
        typedArrayObtainStyledAttributes.recycle();
    }

    @Override // android.view.View
    protected void onMeasure(int i, int i2) {
        super.onMeasure(i, i2);
    }

    /* JADX WARN: Removed duplicated region for block: B:19:0x007a  */
    @Override // android.view.View
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct code enable 'Show inconsistent code' option in preferences
    */
    protected void onDraw(android.graphics.Canvas r14) {
        /*
            Method dump skipped, instructions count: 814
            To view this dump change 'Code comments level' option to 'DEBUG'
        */
        throw new UnsupportedOperationException("Method not decompiled: com.monke.mprogressbar.MVerProgressBar.onDraw(android.graphics.Canvas):void");
    }

    private void updateBgShader(RectF rectF) {
        this.bgShader = new BitmapShader(toBgBitmap(rectF), Shader.TileMode.CLAMP, Shader.TileMode.REPEAT);
    }

    private Bitmap toBgBitmap(RectF rectF) {
        Bitmap bitmapCreateBitmap;
        if (this.bgDrawable.getIntrinsicWidth() > 0 && this.bgDrawable.getIntrinsicHeight() > 0) {
            bitmapCreateBitmap = Bitmap.createBitmap(getMeasuredWidth(), (int) (rectF.width() * (this.bgDrawable.getIntrinsicHeight() / this.bgDrawable.getIntrinsicWidth())), Bitmap.Config.ARGB_8888);
        } else {
            bitmapCreateBitmap = Bitmap.createBitmap(getMeasuredWidth(), (int) rectF.width(), Bitmap.Config.ARGB_8888);
        }
        Canvas canvas = new Canvas(bitmapCreateBitmap);
        if (-1 == this.progressWidth) {
            this.bgDrawable.setBounds(this.bgBorderWidth, 0, bitmapCreateBitmap.getWidth() - this.bgBorderWidth, bitmapCreateBitmap.getHeight());
        } else {
            this.bgDrawable.setBounds(((bitmapCreateBitmap.getWidth() / 2) - (this.progressWidth / 2)) + this.bgBorderWidth, 0, ((bitmapCreateBitmap.getWidth() / 2) + (this.progressWidth / 2)) - this.bgBorderWidth, bitmapCreateBitmap.getHeight());
        }
        this.bgDrawable.draw(canvas);
        return bitmapCreateBitmap;
    }

    private Bitmap toBgBitmapNormal(RectF rectF) {
        Bitmap bitmapCreateBitmap;
        if (this.bgDrawable.getIntrinsicWidth() > 0 && this.bgDrawable.getIntrinsicHeight() > 0) {
            bitmapCreateBitmap = Bitmap.createBitmap((int) rectF.width(), (int) (((rectF.width() * 1.0f) * this.bgDrawable.getIntrinsicHeight()) / this.bgDrawable.getIntrinsicWidth()), Bitmap.Config.ARGB_8888);
        } else {
            bitmapCreateBitmap = Bitmap.createBitmap((int) rectF.width(), (int) rectF.width(), Bitmap.Config.ARGB_8888);
        }
        Canvas canvas = new Canvas(bitmapCreateBitmap);
        this.bgDrawable.setBounds(0, 0, bitmapCreateBitmap.getWidth(), bitmapCreateBitmap.getHeight());
        this.bgDrawable.draw(canvas);
        return bitmapCreateBitmap;
    }

    private void updateFontShader(RectF rectF) {
        this.fontShader = new BitmapShader(toFontBitmap(rectF), Shader.TileMode.CLAMP, Shader.TileMode.REPEAT);
    }

    private Bitmap toFontBitmap(RectF rectF) {
        Bitmap bitmapCreateBitmap;
        if (this.fontDrawable.getIntrinsicWidth() > 0 && this.fontDrawable.getIntrinsicHeight() > 0) {
            bitmapCreateBitmap = Bitmap.createBitmap(getMeasuredWidth(), (int) (((rectF.width() * 1.0f) * this.fontDrawable.getIntrinsicHeight()) / this.fontDrawable.getIntrinsicWidth()), Bitmap.Config.ARGB_8888);
        } else {
            bitmapCreateBitmap = Bitmap.createBitmap(getMeasuredWidth(), (int) rectF.width(), Bitmap.Config.ARGB_8888);
        }
        Canvas canvas = new Canvas(bitmapCreateBitmap);
        this.fontDrawable.setBounds(((bitmapCreateBitmap.getWidth() / 2) - (this.progressWidth / 2)) + this.bgBorderWidth, 0, ((bitmapCreateBitmap.getWidth() / 2) + (this.progressWidth / 2)) - this.bgBorderWidth, bitmapCreateBitmap.getHeight());
        this.fontDrawable.draw(canvas);
        return bitmapCreateBitmap;
    }

    private Bitmap toFontBitmapNormal(RectF rectF) {
        Bitmap bitmapCreateBitmap = Bitmap.createBitmap(getMeasuredWidth(), getMeasuredHeight(), Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(bitmapCreateBitmap);
        this.fontDrawable.setBounds((int) rectF.left, (int) rectF.top, (int) rectF.right, (int) rectF.bottom);
        this.fontDrawable.draw(canvas);
        return bitmapCreateBitmap;
    }

    private Bitmap toFontBitmapCover(RectF rectF) {
        Bitmap bitmapCreateBitmap;
        Rect rect;
        if (this.fontDrawable.getIntrinsicWidth() > 0 && this.fontDrawable.getIntrinsicHeight() > 0) {
            bitmapCreateBitmap = Bitmap.createBitmap(this.fontDrawable.getIntrinsicWidth(), this.fontDrawable.getIntrinsicHeight(), Bitmap.Config.ARGB_8888);
        } else {
            bitmapCreateBitmap = Bitmap.createBitmap((int) rectF.width(), (int) rectF.width(), Bitmap.Config.ARGB_8888);
        }
        Canvas canvas = new Canvas(bitmapCreateBitmap);
        this.fontDrawable.setBounds(0, 0, bitmapCreateBitmap.getWidth(), bitmapCreateBitmap.getHeight());
        this.fontDrawable.draw(canvas);
        Bitmap bitmapCreateBitmap2 = Bitmap.createBitmap(getMeasuredWidth(), getMeasuredHeight(), Bitmap.Config.ARGB_8888);
        Canvas canvas2 = new Canvas(bitmapCreateBitmap2);
        if (this.startbottom == 0) {
            float height = bitmapCreateBitmap.getHeight();
            float f = this.maxProgress;
            rect = new Rect(0, (int) ((height * (f - this.durProgress)) / f), bitmapCreateBitmap.getWidth(), bitmapCreateBitmap.getHeight());
        } else {
            rect = new Rect(0, 0, bitmapCreateBitmap.getWidth(), (int) ((bitmapCreateBitmap.getHeight() * this.durProgress) / this.maxProgress));
        }
        canvas2.drawBitmap(bitmapCreateBitmap, rect, rectF, new Paint());
        return bitmapCreateBitmap2;
    }

    private void refreshDurProgress(float f) {
        this.durProgress = f;
        if (Looper.myLooper() == Looper.getMainLooper()) {
            invalidate();
        } else {
            postInvalidate();
        }
    }

    /* JADX WARN: Removed duplicated region for block: B:14:0x0030 A[PHI: r4
      0x0030: PHI (r4v8 float) = (r4v5 float), (r4v6 float) binds: [B:13:0x002e, B:16:0x0035] A[DONT_GENERATE, DONT_INLINE]] */
    @Override // android.view.View
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct code enable 'Show inconsistent code' option in preferences
    */
    public boolean onTouchEvent(android.view.MotionEvent r7) {
        /*
            Method dump skipped, instructions count: 195
            To view this dump change 'Code comments level' option to 'DEBUG'
        */
        throw new UnsupportedOperationException("Method not decompiled: com.monke.mprogressbar.MVerProgressBar.onTouchEvent(android.view.MotionEvent):boolean");
    }

    private int dip2px(float f) {
        return (int) ((f * getContext().getResources().getDisplayMetrics().density) + 0.5f);
    }

    public void setProgressListener(OnProgressListener onProgressListener) {
        this.progressListener = onProgressListener;
    }

    public float getMaxProgress() {
        return this.maxProgress;
    }

    public void setMaxProgress(float f) {
        this.maxProgress = f;
        if (Looper.myLooper() == Looper.getMainLooper()) {
            invalidate();
        } else {
            postInvalidate();
        }
    }

    public float getDurProgress() {
        return this.durProgress;
    }

    /* JADX WARN: Removed duplicated region for block: B:4:0x0005 A[PHI: r0
      0x0005: PHI (r0v4 float) = (r0v0 float), (r0v1 float) binds: [B:3:0x0003, B:6:0x000b] A[DONT_GENERATE, DONT_INLINE]] */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct code enable 'Show inconsistent code' option in preferences
    */
    public void setDurProgress(final float r3) {
        /*
            r2 = this;
            r0 = 0
            int r1 = (r3 > r0 ? 1 : (r3 == r0 ? 0 : -1))
            if (r1 >= 0) goto L7
        L5:
            r3 = r0
            goto Le
        L7:
            float r0 = r2.maxProgress
            int r1 = (r3 > r0 ? 1 : (r3 == r0 ? 0 : -1))
            if (r1 <= 0) goto Le
            goto L5
        Le:
            r2.durProgressFinal = r3
            r2.durProgress = r3
            r2.refreshDurProgress(r3)
            com.monke.mprogressbar.OnProgressListener r0 = r2.progressListener
            if (r0 == 0) goto L23
            android.os.Handler r0 = r2.handler
            com.monke.mprogressbar.MVerProgressBar$1 r1 = new com.monke.mprogressbar.MVerProgressBar$1
            r1.<init>()
            r0.post(r1)
        L23:
            return
        */
        throw new UnsupportedOperationException("Method not decompiled: com.monke.mprogressbar.MVerProgressBar.setDurProgress(float):void");
    }

    /* JADX WARN: Removed duplicated region for block: B:4:0x0005 A[PHI: r0
      0x0005: PHI (r0v5 float) = (r0v0 float), (r0v1 float) binds: [B:3:0x0003, B:6:0x000b] A[DONT_GENERATE, DONT_INLINE]] */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct code enable 'Show inconsistent code' option in preferences
    */
    public void setDurProgressWithAnim(final float r3) {
        /*
            r2 = this;
            r0 = 0
            int r1 = (r3 > r0 ? 1 : (r3 == r0 ? 0 : -1))
            if (r1 >= 0) goto L7
        L5:
            r3 = r0
            goto Le
        L7:
            float r0 = r2.maxProgress
            int r1 = (r3 > r0 ? 1 : (r3 == r0 ? 0 : -1))
            if (r1 <= 0) goto Le
            goto L5
        Le:
            r2.durProgressFinal = r3
            float r0 = r2.durProgress
            r2.refreshDurProgress(r0)
            com.monke.mprogressbar.OnProgressListener r0 = r2.progressListener
            if (r0 == 0) goto L23
            android.os.Handler r0 = r2.handler
            com.monke.mprogressbar.MVerProgressBar$2 r1 = new com.monke.mprogressbar.MVerProgressBar$2
            r1.<init>()
            r0.post(r1)
        L23:
            return
        */
        throw new UnsupportedOperationException("Method not decompiled: com.monke.mprogressbar.MVerProgressBar.setDurProgressWithAnim(float):void");
    }

    public float getSpeed() {
        return this.speed;
    }

    public void setSpeed(float f) {
        if (f > 0.0f) {
            this.speed = f;
            return;
        }
        throw new RuntimeException("speed must > 0");
    }

    public void setCanTouch(Boolean bool) {
        this.canTouch = bool;
    }

    public void setFontDrawable(Drawable drawable) {
        this.fontDrawable = drawable;
        this.fontShader = null;
        if (Looper.myLooper() == Looper.getMainLooper()) {
            invalidate();
        } else {
            postInvalidate();
        }
    }

    public void setFontDrawableType(int i) {
        this.fontDrawableType = i;
        this.fontShader = null;
        if (Looper.myLooper() == Looper.getMainLooper()) {
            invalidate();
        } else {
            postInvalidate();
        }
    }

    public void setBgDrawable(Drawable drawable) {
        this.bgDrawable = drawable;
        this.bgShader = null;
        if (Looper.myLooper() == Looper.getMainLooper()) {
            invalidate();
        } else {
            postInvalidate();
        }
    }

    public void setBgDrawableType(int i) {
        this.bgDrawableType = i;
        this.bgShader = null;
        if (Looper.myLooper() == Looper.getMainLooper()) {
            invalidate();
        } else {
            postInvalidate();
        }
    }

    public void setBgBorderColor(int i) {
        this.bgBorderColor = i;
        if (Looper.myLooper() == Looper.getMainLooper()) {
            invalidate();
        } else {
            postInvalidate();
        }
    }

    public void setBgBorderWidth(int i) {
        this.bgBorderWidth = i;
        if (Looper.myLooper() == Looper.getMainLooper()) {
            invalidate();
        } else {
            postInvalidate();
        }
    }

    public void setRadius(int i) {
        this.radius = i;
        if (Looper.myLooper() == Looper.getMainLooper()) {
            invalidate();
        } else {
            postInvalidate();
        }
    }

    public void setStartbottom(int i) {
        this.startbottom = i;
        if (Looper.myLooper() == Looper.getMainLooper()) {
            invalidate();
        } else {
            postInvalidate();
        }
    }

    public void setProgressWidth(int i) {
        this.progressWidth = i;
        if (Looper.myLooper() == Looper.getMainLooper()) {
            invalidate();
        } else {
            postInvalidate();
        }
    }

    public void setCursorDrawable(StateListDrawable stateListDrawable) {
        this.cursorDrawable = stateListDrawable;
        if (Looper.myLooper() == Looper.getMainLooper()) {
            invalidate();
        } else {
            postInvalidate();
        }
    }

    public void setCursorDrawableWidth(int i) {
        this.cursorDrawableWidth = i;
        if (Looper.myLooper() == Looper.getMainLooper()) {
            invalidate();
        } else {
            postInvalidate();
        }
    }

    public void setCursorDrawableHeight(int i) {
        this.cursorDrawableHeight = i;
        if (Looper.myLooper() == Looper.getMainLooper()) {
            invalidate();
        } else {
            postInvalidate();
        }
    }

    public Boolean getCanTouch() {
        return this.canTouch;
    }

    public float getDurProgressFinal() {
        return this.durProgressFinal;
    }

    public Drawable getFontDrawable() {
        return this.fontDrawable;
    }

    public Drawable getBgDrawable() {
        return this.bgDrawable;
    }

    public int getBgBorderColor() {
        return this.bgBorderColor;
    }

    public int getBgBorderWidth() {
        return this.bgBorderWidth;
    }

    public int getRadius() {
        return this.radius;
    }

    public int getStartbottom() {
        return this.startbottom;
    }

    public int getProgressWidth() {
        return this.progressWidth;
    }

    public StateListDrawable getCursorDrawable() {
        return this.cursorDrawable;
    }

    public int getCursorDrawableWidth() {
        return this.cursorDrawableWidth;
    }

    public int getCursorDrawableHeight() {
        return this.cursorDrawableHeight;
    }

    public int getRealProgressWidth() {
        return (int) this.rectFBg.height();
    }
}
