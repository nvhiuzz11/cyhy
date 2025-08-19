package com.warkiz.tickseekbar;

import android.animation.ValueAnimator;
import android.content.Context;
import android.content.res.ColorStateList;
import android.content.res.TypedArray;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.StateListDrawable;
import android.os.Build;
import android.os.Bundle;
import android.os.Parcelable;
import android.text.TextPaint;
import android.util.AttributeSet;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewParent;
import com.hyll.core.R;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.math.BigDecimal;

/* loaded from: classes2.dex */
public class TickSeekBar extends View {
    private static final int THUMB_MAX_WIDTH = 64;
    private float lastProgress;
    private boolean mAdjustAuto;
    private RectF mBackgroundTrack;
    private int mBackgroundTrackColor;
    private int mBackgroundTrackSize;
    private boolean mClearPadding;
    private Context mContext;
    private float mCustomDrawableMaxHeight;
    private boolean mCustomTrackSectionColorResult;
    private int mDefaultTickTextsHeight;
    private float mFaultTolerance;
    private int mHoveredTextColor;
    private boolean mIsFloatProgress;
    private boolean mIsTouching;
    private float mMax;
    private int mMeasuredWidth;
    private float mMin;
    private boolean mOnlyThumbDraggable;
    private int mPaddingLeft;
    private int mPaddingRight;
    private int mPaddingTop;
    private Bitmap mPressedThumbBitmap;
    private int mPressedThumbColor;
    private float mProgress;
    private float[] mProgressArr;
    private RectF mProgressTrack;
    private int mProgressTrackColor;
    private int mProgressTrackSize;
    private boolean mR2L;
    private Rect mRect;
    private int mScale;
    private int[] mSectionTrackColorArray;
    private float mSeekBlockLength;
    private OnSeekChangeListener mSeekChangeListener;
    private float mSeekLength;
    private SeekParams mSeekParams;
    private boolean mSeekSmoothly;
    private Bitmap mSelectTickMarksBitmap;
    private int mSelectedTextsColor;
    private int mSelectedTickMarksColor;
    private int mShowTickMarksType;
    private Paint mStockPaint;
    private float[] mTextCenterX;
    private TextPaint mTextPaint;
    private Typeface mTextsTypeface;
    private Bitmap mThumbBitmap;
    private int mThumbColor;
    private Drawable mThumbDrawable;
    private float mThumbRadius;
    private int mThumbSize;
    private int mThumbTextColor;
    private int mThumbTextShowPos;
    private float mThumbTextY;
    private float mThumbTouchRadius;
    private Drawable mTickMarksDrawable;
    private boolean mTickMarksEndsHide;
    private int mTickMarksSize;
    private boolean mTickMarksSweptHide;
    private float[] mTickMarksX;
    private float mTickRadius;
    private float mTickTextY;
    private String[] mTickTextsArr;
    private CharSequence[] mTickTextsCustomArray;
    private int mTickTextsHeight;
    private int mTickTextsPosition;
    private int mTickTextsSize;
    private float[] mTickTextsWidth;
    private int mTicksCount;
    private boolean mTrackRoundedCorners;
    private int mUnSelectedTickMarksColor;
    private int mUnselectedTextsColor;
    private Bitmap mUnselectedTickMarksBitmap;
    private boolean mUserSeekable;

    public TickSeekBar(Context context) {
        this(context, null);
    }

    public TickSeekBar(Context context, AttributeSet attributeSet) {
        this(context, attributeSet, 0);
    }

    public TickSeekBar(Context context, AttributeSet attributeSet, int i) {
        super(context, attributeSet, i);
        this.mFaultTolerance = -1.0f;
        this.mScale = 1;
        this.mContext = context;
        initAttrs(context, attributeSet);
        initParams();
    }

    public TickSeekBar(Builder builder) {
        super(builder.context);
        this.mFaultTolerance = -1.0f;
        this.mScale = 1;
        Context context = builder.context;
        this.mContext = context;
        int iDp2px = SizeUtils.dp2px(context, 16.0f);
        setPadding(iDp2px, getPaddingTop(), iDp2px, getPaddingBottom());
        apply(builder);
        initParams();
    }

    private void initAttrs(Context context, AttributeSet attributeSet) {
        Builder builder = new Builder(context);
        if (attributeSet == null) {
            apply(builder);
            return;
        }
        TypedArray typedArrayObtainStyledAttributes = context.obtainStyledAttributes(attributeSet, R.styleable.TickSeekBar);
        this.mMax = typedArrayObtainStyledAttributes.getFloat(1, builder.max);
        this.mMin = typedArrayObtainStyledAttributes.getFloat(2, builder.min);
        this.mProgress = typedArrayObtainStyledAttributes.getFloat(4, builder.progress);
        this.mIsFloatProgress = typedArrayObtainStyledAttributes.getBoolean(5, builder.progressValueFloat);
        this.mUserSeekable = typedArrayObtainStyledAttributes.getBoolean(31, builder.userSeekable);
        this.mClearPadding = typedArrayObtainStyledAttributes.getBoolean(0, builder.clearPadding);
        this.mOnlyThumbDraggable = typedArrayObtainStyledAttributes.getBoolean(3, builder.onlyThumbDraggable);
        this.mSeekSmoothly = typedArrayObtainStyledAttributes.getBoolean(7, builder.seekSmoothly);
        this.mR2L = typedArrayObtainStyledAttributes.getBoolean(6, builder.r2l);
        this.mBackgroundTrackSize = typedArrayObtainStyledAttributes.getDimensionPixelSize(27, builder.trackBackgroundSize);
        this.mProgressTrackSize = typedArrayObtainStyledAttributes.getDimensionPixelSize(29, builder.trackProgressSize);
        this.mBackgroundTrackColor = typedArrayObtainStyledAttributes.getColor(26, builder.trackBackgroundColor);
        this.mProgressTrackColor = typedArrayObtainStyledAttributes.getColor(28, builder.trackProgressColor);
        this.mTrackRoundedCorners = typedArrayObtainStyledAttributes.getBoolean(30, builder.trackRoundedCorners);
        this.mThumbSize = typedArrayObtainStyledAttributes.getDimensionPixelSize(14, builder.thumbSize);
        this.mThumbDrawable = typedArrayObtainStyledAttributes.getDrawable(13);
        initThumbColor(typedArrayObtainStyledAttributes.getColorStateList(12), builder.thumbColor);
        this.mAdjustAuto = typedArrayObtainStyledAttributes.getBoolean(11, builder.thumbAutoAdjust);
        this.mThumbTextShowPos = typedArrayObtainStyledAttributes.getInt(8, builder.thumbTextShow);
        this.mThumbTextColor = typedArrayObtainStyledAttributes.getColor(15, builder.thumbTextColor);
        this.mTicksCount = typedArrayObtainStyledAttributes.getInt(25, builder.tickCount);
        this.mShowTickMarksType = typedArrayObtainStyledAttributes.getInt(9, builder.showTickMarksType);
        this.mTickMarksSize = typedArrayObtainStyledAttributes.getDimensionPixelSize(19, builder.tickMarksSize);
        initTickMarksColor(typedArrayObtainStyledAttributes.getColorStateList(16), builder.tickMarksColor);
        this.mTickMarksDrawable = typedArrayObtainStyledAttributes.getDrawable(17);
        this.mTickMarksSweptHide = typedArrayObtainStyledAttributes.getBoolean(20, builder.tickMarksSweptHide);
        this.mTickMarksEndsHide = typedArrayObtainStyledAttributes.getBoolean(18, builder.tickMarksEndsHide);
        this.mTickTextsPosition = typedArrayObtainStyledAttributes.getInt(10, 0);
        this.mTickTextsSize = typedArrayObtainStyledAttributes.getDimensionPixelSize(23, builder.tickTextsSize);
        initTickTextsColor(typedArrayObtainStyledAttributes.getColorStateList(22), builder.tickTextsColor);
        this.mTickTextsCustomArray = typedArrayObtainStyledAttributes.getTextArray(21);
        initTextsTypeface(typedArrayObtainStyledAttributes.getInt(24, -1), builder.tickTextsTypeFace);
        typedArrayObtainStyledAttributes.recycle();
    }

    private void initParams() {
        int i = this.mTicksCount;
        if (i < 0 || i > 50) {
            throw new IllegalArgumentException("the Argument: TICK COUNT must be limited between 0-50, Now is " + this.mTicksCount);
        }
        initProgressRangeValue();
        int i2 = this.mBackgroundTrackSize;
        int i3 = this.mProgressTrackSize;
        if (i2 > i3) {
            this.mBackgroundTrackSize = i3;
        }
        if (this.mThumbDrawable == null) {
            float f = this.mThumbSize / 2.0f;
            this.mThumbRadius = f;
            this.mThumbTouchRadius = f * 1.2f;
        } else {
            float fMin = Math.min(SizeUtils.dp2px(this.mContext, 64.0f), this.mThumbSize) / 2.0f;
            this.mThumbRadius = fMin;
            this.mThumbTouchRadius = fMin;
        }
        if (this.mTickMarksDrawable == null) {
            this.mTickRadius = this.mTickMarksSize / 2.0f;
        } else {
            this.mTickRadius = Math.min(SizeUtils.dp2px(this.mContext, 64.0f), this.mTickMarksSize) / 2.0f;
        }
        this.mCustomDrawableMaxHeight = Math.max(this.mThumbTouchRadius, this.mTickRadius) * 2.0f;
        initStrokePaint();
        measureTickTextsBonds();
        this.lastProgress = this.mProgress;
        collectTicksInfo();
        this.mProgressTrack = new RectF();
        this.mBackgroundTrack = new RectF();
        initDefaultPadding();
    }

    private void collectTicksInfo() {
        int i = this.mTicksCount;
        if (i < 0 || i > 50) {
            throw new IllegalArgumentException("the Argument: TICK COUNT must be limited between (0-50), Now is " + this.mTicksCount);
        }
        if (i == 0) {
            return;
        }
        this.mTickMarksX = new float[i];
        if (this.mTickTextsPosition != 0) {
            this.mTextCenterX = new float[i];
            this.mTickTextsWidth = new float[i];
        }
        this.mProgressArr = new float[i];
        int i2 = 0;
        while (true) {
            float[] fArr = this.mProgressArr;
            if (i2 >= fArr.length) {
                return;
            }
            float f = this.mMin;
            fArr[i2] = f + ((i2 * (this.mMax - f)) / (this.mTicksCount + (-1) > 0 ? r4 - 1 : 1));
            i2++;
        }
    }

    private void initDefaultPadding() {
        if (this.mClearPadding) {
            return;
        }
        int iDp2px = SizeUtils.dp2px(this.mContext, 16.0f);
        if (getPaddingLeft() == 0) {
            setPadding(iDp2px, getPaddingTop(), getPaddingRight(), getPaddingBottom());
        }
        if (getPaddingRight() == 0) {
            setPadding(getPaddingLeft(), getPaddingTop(), iDp2px, getPaddingBottom());
        }
    }

    private void initProgressRangeValue() {
        float f = this.mMax;
        float f2 = this.mMin;
        if (f < f2) {
            throw new IllegalArgumentException("the Argument: MAX's value must be larger than MIN's.");
        }
        if (this.mProgress < f2) {
            this.mProgress = f2;
        }
        if (this.mProgress > f) {
            this.mProgress = f;
        }
    }

    private void initStrokePaint() {
        if (this.mStockPaint == null) {
            this.mStockPaint = new Paint();
        }
        if (this.mTrackRoundedCorners) {
            this.mStockPaint.setStrokeCap(Paint.Cap.ROUND);
        }
        this.mStockPaint.setAntiAlias(true);
        int i = this.mBackgroundTrackSize;
        if (i > this.mProgressTrackSize) {
            this.mProgressTrackSize = i;
        }
    }

    @Override // android.view.View
    protected void onMeasure(int i, int i2) {
        super.onMeasure(i, i2);
        int iRound = Math.round(this.mCustomDrawableMaxHeight + getPaddingTop() + getPaddingBottom());
        if (isAboveBelowText()) {
            setMeasuredDimension(resolveSize(SizeUtils.dp2px(this.mContext, 170.0f), i), iRound + (this.mTickTextsHeight * 2));
        } else {
            setMeasuredDimension(resolveSize(SizeUtils.dp2px(this.mContext, 170.0f), i), iRound + this.mTickTextsHeight);
        }
        initSeekBarInfo();
        refreshSeekBarLocation();
    }

    private void initSeekBarInfo() {
        this.mMeasuredWidth = getMeasuredWidth();
        if (Build.VERSION.SDK_INT < 17) {
            this.mPaddingLeft = getPaddingLeft();
            this.mPaddingRight = getPaddingRight();
        } else {
            this.mPaddingLeft = getPaddingStart();
            this.mPaddingRight = getPaddingEnd();
        }
        this.mPaddingTop = getPaddingTop();
        float f = (this.mMeasuredWidth - this.mPaddingLeft) - this.mPaddingRight;
        this.mSeekLength = f;
        this.mSeekBlockLength = f / (this.mTicksCount + (-1) > 0 ? r1 - 1 : 1);
    }

    private void refreshSeekBarLocation() {
        initTrackLocation();
        initTickTextsYLocation();
        if (this.mTickMarksX == null) {
            return;
        }
        initTextsArray();
        if (this.mTicksCount > 2) {
            float f = this.mProgressArr[getClosestIndex()];
            this.mProgress = f;
            this.lastProgress = f;
        }
        refreshThumbCenterXByProgress(this.mProgress);
    }

    private void initTextsArray() {
        if (this.mTickMarksX == null) {
            return;
        }
        if (this.mTickTextsPosition != 0) {
            this.mTickTextsArr = new String[this.mTicksCount];
        }
        for (int i = 0; i < this.mTickMarksX.length; i++) {
            if (this.mTickTextsPosition != 0) {
                this.mTickTextsArr[i] = getTickTextByPosition(i);
                TextPaint textPaint = this.mTextPaint;
                String str = this.mTickTextsArr[i];
                textPaint.getTextBounds(str, 0, str.length(), this.mRect);
                this.mTickTextsWidth[i] = this.mRect.width();
                this.mTextCenterX[i] = this.mPaddingLeft + (this.mSeekBlockLength * i);
            }
            this.mTickMarksX[i] = this.mPaddingLeft + (this.mSeekBlockLength * i);
        }
    }

    private void initTrackLocation() {
        if (this.mR2L) {
            this.mBackgroundTrack.left = this.mPaddingLeft;
            if (hasAboveText()) {
                this.mBackgroundTrack.top = this.mPaddingTop + this.mThumbTouchRadius + this.mDefaultTickTextsHeight + SizeUtils.dp2px(this.mContext, 3.0f);
            } else {
                this.mBackgroundTrack.top = this.mPaddingTop + this.mThumbTouchRadius;
            }
            RectF rectF = this.mBackgroundTrack;
            float f = this.mPaddingLeft;
            float f2 = this.mSeekLength;
            float f3 = this.mProgress;
            float f4 = this.mMin;
            rectF.right = f + (f2 * (1.0f - ((f3 - f4) / (this.mMax - f4))));
            RectF rectF2 = this.mBackgroundTrack;
            rectF2.bottom = rectF2.top;
            this.mProgressTrack.left = this.mBackgroundTrack.right;
            this.mProgressTrack.top = this.mBackgroundTrack.top;
            this.mProgressTrack.right = this.mMeasuredWidth - this.mPaddingRight;
            this.mProgressTrack.bottom = this.mBackgroundTrack.bottom;
            return;
        }
        this.mProgressTrack.left = this.mPaddingLeft;
        if (hasAboveText()) {
            this.mProgressTrack.top = this.mPaddingTop + this.mThumbTouchRadius + this.mDefaultTickTextsHeight + SizeUtils.dp2px(this.mContext, 3.0f);
        } else {
            this.mProgressTrack.top = this.mPaddingTop + this.mThumbTouchRadius;
        }
        RectF rectF3 = this.mProgressTrack;
        float f5 = this.mProgress;
        float f6 = this.mMin;
        rectF3.right = (((f5 - f6) * this.mSeekLength) / (this.mMax - f6)) + this.mPaddingLeft;
        RectF rectF4 = this.mProgressTrack;
        rectF4.bottom = rectF4.top;
        this.mBackgroundTrack.left = this.mProgressTrack.right;
        this.mBackgroundTrack.top = this.mProgressTrack.bottom;
        this.mBackgroundTrack.right = this.mMeasuredWidth - this.mPaddingRight;
        this.mBackgroundTrack.bottom = this.mProgressTrack.bottom;
    }

    private String getTickTextByPosition(int i) {
        CharSequence[] charSequenceArr = this.mTickTextsCustomArray;
        if (charSequenceArr == null) {
            return getProgressString(this.mProgressArr[i]);
        }
        return i < charSequenceArr.length ? String.valueOf(charSequenceArr[i]) : "";
    }

    void refreshThumbCenterXByProgress(float f) {
        if (this.mR2L) {
            RectF rectF = this.mBackgroundTrack;
            float f2 = this.mPaddingLeft;
            float f3 = this.mSeekLength;
            float f4 = this.mMin;
            rectF.right = f2 + (f3 * (1.0f - ((f - f4) / (this.mMax - f4))));
            this.mProgressTrack.left = this.mBackgroundTrack.right;
            return;
        }
        RectF rectF2 = this.mProgressTrack;
        float f5 = this.mMin;
        rectF2.right = (((f - f5) * this.mSeekLength) / (this.mMax - f5)) + this.mPaddingLeft;
        this.mBackgroundTrack.left = this.mProgressTrack.right;
    }

    @Override // android.view.View
    protected synchronized void onDraw(Canvas canvas) {
        drawTrack(canvas);
        drawTickMarks(canvas);
        drawTickTexts(canvas);
        drawThumb(canvas);
        drawThumbText(canvas);
    }

    /* JADX WARN: Removed duplicated region for block: B:19:0x007a  */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct code enable 'Show inconsistent code' option in preferences
    */
    private void drawTrack(android.graphics.Canvas r13) {
        /*
            Method dump skipped, instructions count: 248
            To view this dump change 'Code comments level' option to 'DEBUG'
        */
        throw new UnsupportedOperationException("Method not decompiled: com.warkiz.tickseekbar.TickSeekBar.drawTrack(android.graphics.Canvas):void");
    }

    private void drawTickMarks(Canvas canvas) throws NoSuchMethodException, SecurityException {
        int rightSideTrackSize;
        Bitmap bitmap;
        if (this.mTicksCount != 0) {
            if (this.mShowTickMarksType == 0 && this.mTickMarksDrawable == null) {
                return;
            }
            float thumbCenterX = getThumbCenterX();
            for (int i = 0; i < this.mTickMarksX.length; i++) {
                float thumbPosOnTickFloat = getThumbPosOnTickFloat();
                if ((!this.mTickMarksSweptHide || thumbCenterX < this.mTickMarksX[i]) && ((!this.mTickMarksEndsHide || (i != 0 && i != this.mTickMarksX.length - 1)) && (i != getThumbPosOnTick() || this.mTicksCount <= 2 || this.mSeekSmoothly))) {
                    float f = i;
                    if (f <= thumbPosOnTickFloat) {
                        this.mStockPaint.setColor(getLeftSideTickColor());
                    } else {
                        this.mStockPaint.setColor(getRightSideTickColor());
                    }
                    if (this.mTickMarksDrawable != null) {
                        if (this.mSelectTickMarksBitmap == null || this.mUnselectedTickMarksBitmap == null) {
                            initTickMarksBitmap();
                        }
                        Bitmap bitmap2 = this.mSelectTickMarksBitmap;
                        if (bitmap2 == null || (bitmap = this.mUnselectedTickMarksBitmap) == null) {
                            throw new IllegalArgumentException("the format of the selector TickMarks drawable is wrong!");
                        }
                        if (f <= thumbPosOnTickFloat) {
                            canvas.drawBitmap(bitmap2, this.mTickMarksX[i] - (bitmap.getWidth() / 2.0f), this.mProgressTrack.top - (this.mUnselectedTickMarksBitmap.getHeight() / 2.0f), this.mStockPaint);
                        } else {
                            canvas.drawBitmap(bitmap, this.mTickMarksX[i] - (bitmap.getWidth() / 2.0f), this.mProgressTrack.top - (this.mUnselectedTickMarksBitmap.getHeight() / 2.0f), this.mStockPaint);
                        }
                    } else {
                        int i2 = this.mShowTickMarksType;
                        if (i2 == 1) {
                            canvas.drawCircle(this.mTickMarksX[i], this.mProgressTrack.top, this.mTickRadius, this.mStockPaint);
                        } else if (i2 == 3) {
                            int iDp2px = SizeUtils.dp2px(this.mContext, 1.0f);
                            if (thumbCenterX >= this.mTickMarksX[i]) {
                                rightSideTrackSize = getLeftSideTrackSize();
                            } else {
                                rightSideTrackSize = getRightSideTrackSize();
                            }
                            float f2 = iDp2px;
                            float f3 = rightSideTrackSize / 2.0f;
                            canvas.drawRect(this.mTickMarksX[i] - f2, this.mProgressTrack.top - f3, this.mTickMarksX[i] + f2, this.mProgressTrack.top + f3, this.mStockPaint);
                        } else if (i2 == 2) {
                            float f4 = this.mTickMarksX[i] - (this.mTickMarksSize / 2.0f);
                            float f5 = this.mProgressTrack.top;
                            int i3 = this.mTickMarksSize;
                            canvas.drawRect(f4, f5 - (i3 / 2.0f), this.mTickMarksX[i] + (i3 / 2.0f), this.mProgressTrack.top + (this.mTickMarksSize / 2.0f), this.mStockPaint);
                        }
                    }
                }
            }
        }
    }

    private void drawTickTexts(Canvas canvas) {
        if (this.mTickTextsArr == null) {
            return;
        }
        float thumbPosOnTickFloat = getThumbPosOnTickFloat();
        for (int i = 0; i < this.mTickTextsArr.length; i++) {
            if (i == getThumbPosOnTick()) {
                this.mTextPaint.setColor(this.mHoveredTextColor);
            } else if (i < thumbPosOnTickFloat) {
                this.mTextPaint.setColor(getLeftSideTickTextsColor());
            } else {
                this.mTextPaint.setColor(getRightSideTickTextsColor());
            }
            int length = this.mR2L ? (this.mTickTextsArr.length - 1) - i : i;
            if (i == 0) {
                canvas.drawText(this.mTickTextsArr[length], this.mTextCenterX[i] + (this.mTickTextsWidth[length] / 2.0f), this.mTickTextY, this.mTextPaint);
            } else {
                String[] strArr = this.mTickTextsArr;
                if (i == strArr.length - 1) {
                    canvas.drawText(strArr[length], this.mTextCenterX[i] - (this.mTickTextsWidth[length] / 2.0f), this.mTickTextY, this.mTextPaint);
                } else {
                    canvas.drawText(strArr[length], this.mTextCenterX[i], this.mTickTextY, this.mTextPaint);
                }
            }
        }
    }

    private void drawThumb(Canvas canvas) throws NoSuchMethodException, SecurityException {
        float thumbCenterX = getThumbCenterX();
        if (this.mThumbDrawable != null) {
            if (this.mThumbBitmap == null || this.mPressedThumbBitmap == null) {
                initThumbBitmap();
            }
            if (this.mThumbBitmap == null || this.mPressedThumbBitmap == null) {
                throw new IllegalArgumentException("the format of the selector thumb drawable is wrong!");
            }
            this.mStockPaint.setAlpha(255);
            if (this.mIsTouching) {
                canvas.drawBitmap(this.mPressedThumbBitmap, thumbCenterX - (r1.getWidth() / 2.0f), this.mProgressTrack.top - (this.mPressedThumbBitmap.getHeight() / 2.0f), this.mStockPaint);
                return;
            } else {
                canvas.drawBitmap(this.mThumbBitmap, thumbCenterX - (r1.getWidth() / 2.0f), this.mProgressTrack.top - (this.mThumbBitmap.getHeight() / 2.0f), this.mStockPaint);
                return;
            }
        }
        if (this.mIsTouching) {
            this.mStockPaint.setColor(this.mPressedThumbColor);
        } else {
            this.mStockPaint.setColor(this.mThumbColor);
        }
        canvas.drawCircle(thumbCenterX, this.mProgressTrack.top, this.mIsTouching ? this.mThumbTouchRadius : this.mThumbRadius, this.mStockPaint);
    }

    private void drawThumbText(Canvas canvas) {
        int i = this.mThumbTextShowPos;
        if (i == 0 || this.mTickTextsPosition == i) {
            return;
        }
        this.mTextPaint.setColor(this.mThumbTextColor);
        canvas.drawText(getProgressString(this.mProgress), getThumbCenterX(), this.mThumbTextY, this.mTextPaint);
    }

    private int getRightSideTrackSize() {
        if (this.mR2L) {
            return this.mProgressTrackSize;
        }
        return this.mBackgroundTrackSize;
    }

    private int getLeftSideTickColor() {
        if (this.mR2L) {
            return this.mUnSelectedTickMarksColor;
        }
        return this.mSelectedTickMarksColor;
    }

    private int getRightSideTickColor() {
        if (this.mR2L) {
            return this.mSelectedTickMarksColor;
        }
        return this.mUnSelectedTickMarksColor;
    }

    private int getLeftSideTrackSize() {
        if (this.mR2L) {
            return this.mBackgroundTrackSize;
        }
        return this.mProgressTrackSize;
    }

    private int getThumbPosOnTick() {
        if (this.mTicksCount != 0) {
            return Math.round((getThumbCenterX() - this.mPaddingLeft) / this.mSeekBlockLength);
        }
        return 0;
    }

    private float getThumbPosOnTickFloat() {
        if (this.mTicksCount != 0) {
            return (getThumbCenterX() - this.mPaddingLeft) / this.mSeekBlockLength;
        }
        return 0.0f;
    }

    private Bitmap getDrawBitmap(Drawable drawable, boolean z) {
        int intrinsicHeight;
        int i;
        if (drawable == null) {
            return null;
        }
        int iDp2px = SizeUtils.dp2px(this.mContext, 64.0f);
        if (drawable.getIntrinsicWidth() > iDp2px) {
            if (z) {
                i = this.mThumbSize;
            } else {
                i = this.mTickMarksSize;
            }
            intrinsicHeight = getHeightByRatio(drawable, i);
            if (i > iDp2px) {
                intrinsicHeight = getHeightByRatio(drawable, iDp2px);
            } else {
                iDp2px = i;
            }
        } else {
            iDp2px = drawable.getIntrinsicWidth();
            intrinsicHeight = drawable.getIntrinsicHeight();
        }
        Bitmap bitmapCreateBitmap = Bitmap.createBitmap(iDp2px, intrinsicHeight, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(bitmapCreateBitmap);
        drawable.setBounds(0, 0, canvas.getWidth(), canvas.getHeight());
        drawable.draw(canvas);
        return bitmapCreateBitmap;
    }

    private int getHeightByRatio(Drawable drawable, int i) {
        return Math.round(((i * 1.0f) * drawable.getIntrinsicHeight()) / drawable.getIntrinsicWidth());
    }

    private void initThumbColor(ColorStateList colorStateList, int i) {
        if (colorStateList == null) {
            this.mThumbColor = i;
            this.mPressedThumbColor = i;
            return;
        }
        try {
            int[][] iArr = null;
            int[] iArr2 = null;
            for (Field field : colorStateList.getClass().getDeclaredFields()) {
                field.setAccessible(true);
                if ("mStateSpecs".equals(field.getName())) {
                    iArr = (int[][]) field.get(colorStateList);
                }
                if ("mColors".equals(field.getName())) {
                    iArr2 = (int[]) field.get(colorStateList);
                }
            }
            if (iArr == null || iArr2 == null) {
                return;
            }
            if (iArr.length == 1) {
                int i2 = iArr2[0];
                this.mThumbColor = i2;
                this.mPressedThumbColor = i2;
            } else {
                if (iArr.length == 2) {
                    for (int i3 = 0; i3 < iArr.length; i3++) {
                        int[] iArr3 = iArr[i3];
                        if (iArr3.length == 0) {
                            this.mPressedThumbColor = iArr2[i3];
                        } else if (iArr3[0] == 16842919) {
                            this.mThumbColor = iArr2[i3];
                        } else {
                            throw new IllegalArgumentException("the selector color file you set for the argument: isb_thumb_color is in wrong format.");
                        }
                    }
                    return;
                }
                throw new IllegalArgumentException("the selector color file you set for the argument: isb_thumb_color is in wrong format.");
            }
        } catch (Exception unused) {
            throw new RuntimeException("Something wrong happened when parseing thumb selector color.");
        }
    }

    private void initTickMarksColor(ColorStateList colorStateList, int i) {
        if (colorStateList == null) {
            this.mSelectedTickMarksColor = i;
            this.mUnSelectedTickMarksColor = i;
            return;
        }
        try {
            int[][] iArr = null;
            int[] iArr2 = null;
            for (Field field : colorStateList.getClass().getDeclaredFields()) {
                field.setAccessible(true);
                if ("mStateSpecs".equals(field.getName())) {
                    iArr = (int[][]) field.get(colorStateList);
                }
                if ("mColors".equals(field.getName())) {
                    iArr2 = (int[]) field.get(colorStateList);
                }
            }
            if (iArr == null || iArr2 == null) {
                return;
            }
            if (iArr.length == 1) {
                int i2 = iArr2[0];
                this.mSelectedTickMarksColor = i2;
                this.mUnSelectedTickMarksColor = i2;
            } else {
                if (iArr.length == 2) {
                    for (int i3 = 0; i3 < iArr.length; i3++) {
                        int[] iArr3 = iArr[i3];
                        if (iArr3.length == 0) {
                            this.mUnSelectedTickMarksColor = iArr2[i3];
                        } else if (iArr3[0] == 16842913) {
                            this.mSelectedTickMarksColor = iArr2[i3];
                        } else {
                            throw new IllegalArgumentException("the selector color file you set for the argument: isb_tick_marks_color is in wrong format.");
                        }
                    }
                    return;
                }
                throw new IllegalArgumentException("the selector color file you set for the argument: isb_tick_marks_color is in wrong format.");
            }
        } catch (Exception e) {
            throw new RuntimeException("Something wrong happened when parsing thumb selector color." + e.getMessage());
        }
    }

    private void initTickTextsColor(ColorStateList colorStateList, int i) {
        if (colorStateList == null) {
            this.mUnselectedTextsColor = i;
            this.mSelectedTextsColor = i;
            this.mHoveredTextColor = i;
            return;
        }
        try {
            int[][] iArr = null;
            int[] iArr2 = null;
            for (Field field : colorStateList.getClass().getDeclaredFields()) {
                field.setAccessible(true);
                if ("mStateSpecs".equals(field.getName())) {
                    iArr = (int[][]) field.get(colorStateList);
                }
                if ("mColors".equals(field.getName())) {
                    iArr2 = (int[]) field.get(colorStateList);
                }
            }
            if (iArr == null || iArr2 == null) {
                return;
            }
            if (iArr.length == 1) {
                int i2 = iArr2[0];
                this.mUnselectedTextsColor = i2;
                this.mSelectedTextsColor = i2;
                this.mHoveredTextColor = i2;
                return;
            }
            if (iArr.length == 3) {
                for (int i3 = 0; i3 < iArr.length; i3++) {
                    int[] iArr3 = iArr[i3];
                    if (iArr3.length == 0) {
                        this.mUnselectedTextsColor = iArr2[i3];
                    } else {
                        int i4 = iArr3[0];
                        if (i4 == 16842913) {
                            this.mSelectedTextsColor = iArr2[i3];
                        } else if (i4 == 16843623) {
                            this.mHoveredTextColor = iArr2[i3];
                        } else {
                            throw new IllegalArgumentException("the selector color file you set for the argument: isb_tick_texts_color is in wrong format.");
                        }
                    }
                }
                return;
            }
            throw new IllegalArgumentException("the selector color file you set for the argument: isb_tick_texts_color is in wrong format.");
        } catch (Exception unused) {
            throw new RuntimeException("Something wrong happened when parseing thumb selector color.");
        }
    }

    private void initTextsTypeface(int i, Typeface typeface) {
        if (i == 0) {
            this.mTextsTypeface = Typeface.DEFAULT;
            return;
        }
        if (i == 1) {
            this.mTextsTypeface = Typeface.MONOSPACE;
            return;
        }
        if (i == 2) {
            this.mTextsTypeface = Typeface.SANS_SERIF;
            return;
        }
        if (i == 3) {
            this.mTextsTypeface = Typeface.SERIF;
        } else if (typeface == null) {
            this.mTextsTypeface = Typeface.DEFAULT;
        } else {
            this.mTextsTypeface = typeface;
        }
    }

    private void initThumbBitmap() throws NoSuchMethodException, SecurityException {
        Drawable drawable = this.mThumbDrawable;
        if (drawable == null) {
            return;
        }
        if (drawable instanceof StateListDrawable) {
            try {
                StateListDrawable stateListDrawable = (StateListDrawable) drawable;
                Class<?> cls = stateListDrawable.getClass();
                int iIntValue = ((Integer) cls.getMethod("getStateCount", new Class[0]).invoke(stateListDrawable, new Object[0])).intValue();
                if (iIntValue != 2) {
                    throw new IllegalArgumentException("the format of the selector thumb drawable is wrong!");
                }
                Method method = cls.getMethod("getStateSet", Integer.TYPE);
                Method method2 = cls.getMethod("getStateDrawable", Integer.TYPE);
                for (int i = 0; i < iIntValue; i++) {
                    int[] iArr = (int[]) method.invoke(stateListDrawable, Integer.valueOf(i));
                    if (iArr.length > 0) {
                        if (iArr[0] == 16842919) {
                            this.mPressedThumbBitmap = getDrawBitmap((Drawable) method2.invoke(stateListDrawable, Integer.valueOf(i)), true);
                        } else {
                            throw new IllegalArgumentException("the state of the selector thumb drawable is wrong!");
                        }
                    } else {
                        this.mThumbBitmap = getDrawBitmap((Drawable) method2.invoke(stateListDrawable, Integer.valueOf(i)), true);
                    }
                }
                return;
            } catch (Exception unused) {
                Bitmap drawBitmap = getDrawBitmap(this.mThumbDrawable, true);
                this.mThumbBitmap = drawBitmap;
                this.mPressedThumbBitmap = drawBitmap;
                return;
            }
        }
        Bitmap drawBitmap2 = getDrawBitmap(drawable, true);
        this.mThumbBitmap = drawBitmap2;
        this.mPressedThumbBitmap = drawBitmap2;
    }

    private void initTickMarksBitmap() throws NoSuchMethodException, SecurityException {
        Drawable drawable = this.mTickMarksDrawable;
        if (drawable instanceof StateListDrawable) {
            StateListDrawable stateListDrawable = (StateListDrawable) drawable;
            try {
                Class<?> cls = stateListDrawable.getClass();
                int iIntValue = ((Integer) cls.getMethod("getStateCount", new Class[0]).invoke(stateListDrawable, new Object[0])).intValue();
                if (iIntValue != 2) {
                    throw new IllegalArgumentException("the format of the selector TickMarks drawable is wrong!");
                }
                Method method = cls.getMethod("getStateSet", Integer.TYPE);
                Method method2 = cls.getMethod("getStateDrawable", Integer.TYPE);
                for (int i = 0; i < iIntValue; i++) {
                    int[] iArr = (int[]) method.invoke(stateListDrawable, Integer.valueOf(i));
                    if (iArr.length > 0) {
                        if (iArr[0] == 16842913) {
                            this.mSelectTickMarksBitmap = getDrawBitmap((Drawable) method2.invoke(stateListDrawable, Integer.valueOf(i)), false);
                        } else {
                            throw new IllegalArgumentException("the state of the selector TickMarks drawable is wrong!");
                        }
                    } else {
                        this.mUnselectedTickMarksBitmap = getDrawBitmap((Drawable) method2.invoke(stateListDrawable, Integer.valueOf(i)), false);
                    }
                }
                return;
            } catch (Exception unused) {
                Bitmap drawBitmap = getDrawBitmap(this.mTickMarksDrawable, false);
                this.mUnselectedTickMarksBitmap = drawBitmap;
                this.mSelectTickMarksBitmap = drawBitmap;
                return;
            }
        }
        Bitmap drawBitmap2 = getDrawBitmap(drawable, false);
        this.mUnselectedTickMarksBitmap = drawBitmap2;
        this.mSelectTickMarksBitmap = drawBitmap2;
    }

    private void measureTickTextsBonds() {
        if (needDrawText()) {
            initTextPaint();
            this.mTextPaint.setTypeface(this.mTextsTypeface);
            this.mTextPaint.getTextBounds("j", 0, 1, this.mRect);
            this.mTickTextsHeight = this.mRect.height() + SizeUtils.dp2px(this.mContext, 3.0f);
        }
    }

    private boolean needDrawText() {
        return ((this.mTickTextsPosition == 0 || this.mTicksCount == 0) && this.mThumbTextShowPos == 0) ? false : true;
    }

    private void initTextPaint() {
        if (this.mTextPaint == null) {
            TextPaint textPaint = new TextPaint();
            this.mTextPaint = textPaint;
            textPaint.setAntiAlias(true);
            this.mTextPaint.setTextAlign(Paint.Align.CENTER);
            this.mTextPaint.setTextSize(this.mTickTextsSize);
        }
        if (this.mRect == null) {
            this.mRect = new Rect();
        }
    }

    @Override // android.view.View
    public void setPadding(int i, int i2, int i3, int i4) {
        super.setPadding(i, i2, i3, i4);
    }

    private void initTickTextsYLocation() {
        if (needDrawText()) {
            this.mTextPaint.getTextBounds("j", 0, 1, this.mRect);
            this.mDefaultTickTextsHeight = this.mRect.height();
            if (isAboveBelowText()) {
                if (this.mTickTextsPosition == 1) {
                    this.mThumbTextY = this.mPaddingTop + Math.round(this.mDefaultTickTextsHeight - this.mTextPaint.descent()) + SizeUtils.dp2px(this.mContext, 3.0f);
                    this.mTickTextY = this.mTickTextsHeight + this.mPaddingTop + this.mCustomDrawableMaxHeight + Math.round(this.mDefaultTickTextsHeight - this.mTextPaint.descent()) + SizeUtils.dp2px(this.mContext, 3.0f);
                    return;
                } else {
                    this.mTickTextY = this.mPaddingTop + Math.round(this.mDefaultTickTextsHeight - this.mTextPaint.descent()) + SizeUtils.dp2px(this.mContext, 3.0f);
                    this.mThumbTextY = this.mTickTextsHeight + this.mPaddingTop + this.mCustomDrawableMaxHeight + Math.round(this.mDefaultTickTextsHeight - this.mTextPaint.descent()) + SizeUtils.dp2px(this.mContext, 3.0f);
                    return;
                }
            }
            if (hasBelowText()) {
                this.mTickTextY = this.mPaddingTop + this.mCustomDrawableMaxHeight + Math.round(this.mDefaultTickTextsHeight - this.mTextPaint.descent()) + SizeUtils.dp2px(this.mContext, 3.0f);
            } else if (hasAboveText()) {
                this.mTickTextY = this.mPaddingTop + Math.round(this.mDefaultTickTextsHeight - this.mTextPaint.descent()) + SizeUtils.dp2px(this.mContext, 3.0f);
            }
            this.mThumbTextY = this.mTickTextY;
        }
    }

    private boolean hasBelowText() {
        return (this.mTicksCount != 0 && this.mTickTextsPosition == 1) || this.mThumbTextShowPos == 1;
    }

    private boolean hasAboveText() {
        return (this.mTicksCount != 0 && this.mTickTextsPosition == 2) || this.mThumbTextShowPos == 2;
    }

    private boolean isAboveBelowText() {
        int i = this.mTicksCount;
        if (i != 0 && this.mTickTextsPosition == 2 && this.mThumbTextShowPos == 1) {
            return true;
        }
        return i != 0 && this.mTickTextsPosition == 1 && this.mThumbTextShowPos == 2;
    }

    private float getThumbCenterX() {
        if (this.mR2L) {
            return this.mBackgroundTrack.right;
        }
        return this.mProgressTrack.right;
    }

    private int getLeftSideTickTextsColor() {
        if (this.mR2L) {
            return this.mUnselectedTextsColor;
        }
        return this.mSelectedTextsColor;
    }

    private int getRightSideTickTextsColor() {
        if (this.mR2L) {
            return this.mUnselectedTextsColor;
        }
        return this.mUnselectedTextsColor;
    }

    /* JADX WARN: Removed duplicated region for block: B:16:0x0020  */
    @Override // android.view.View
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct code enable 'Show inconsistent code' option in preferences
    */
    public boolean onTouchEvent(android.view.MotionEvent r5) {
        /*
            r4 = this;
            boolean r0 = r4.mUserSeekable
            r1 = 0
            if (r0 == 0) goto L61
            boolean r0 = r4.isEnabled()
            if (r0 != 0) goto Lc
            goto L61
        Lc:
            int r0 = r5.getAction()
            r2 = 1
            if (r0 == 0) goto L33
            if (r0 == r2) goto L20
            r2 = 2
            if (r0 == r2) goto L1c
            r2 = 3
            if (r0 == r2) goto L20
            goto L5c
        L1c:
            r4.refreshSeekBar(r5)
            goto L5c
        L20:
            com.warkiz.tickseekbar.OnSeekChangeListener r0 = r4.mSeekChangeListener
            if (r0 == 0) goto L27
            r0.onStopTrackingTouch(r4)
        L27:
            r4.mIsTouching = r1
            boolean r0 = r4.autoAdjustThumb()
            if (r0 != 0) goto L5c
            r4.invalidate()
            goto L5c
        L33:
            r4.performClick()
            float r0 = r5.getX()
            float r3 = r5.getY()
            boolean r3 = r4.isTouchSeekBar(r0, r3)
            if (r3 == 0) goto L5c
            boolean r3 = r4.mOnlyThumbDraggable
            if (r3 == 0) goto L4f
            boolean r0 = r4.isTouchThumb(r0)
            if (r0 != 0) goto L4f
            return r1
        L4f:
            com.warkiz.tickseekbar.OnSeekChangeListener r0 = r4.mSeekChangeListener
            if (r0 == 0) goto L56
            r0.onStartTrackingTouch(r4)
        L56:
            r4.mIsTouching = r2
            r4.refreshSeekBar(r5)
            return r2
        L5c:
            boolean r5 = super.onTouchEvent(r5)
            return r5
        L61:
            return r1
        */
        throw new UnsupportedOperationException("Method not decompiled: com.warkiz.tickseekbar.TickSeekBar.onTouchEvent(android.view.MotionEvent):boolean");
    }

    private void refreshSeekBar(MotionEvent motionEvent) {
        refreshThumbCenterXByProgress(calculateProgress(calculateTouchX(adjustTouchX(motionEvent))));
        setSeekListener(true);
        invalidate();
    }

    private boolean autoAdjustThumb() {
        if (this.mTicksCount < 3 || !this.mSeekSmoothly || !this.mAdjustAuto) {
            return false;
        }
        final int closestIndex = getClosestIndex();
        final float f = this.mProgress;
        ValueAnimator valueAnimatorOfFloat = ValueAnimator.ofFloat(0.0f, Math.abs(f - this.mProgressArr[closestIndex]));
        valueAnimatorOfFloat.start();
        valueAnimatorOfFloat.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() { // from class: com.warkiz.tickseekbar.TickSeekBar.1
            @Override // android.animation.ValueAnimator.AnimatorUpdateListener
            public void onAnimationUpdate(ValueAnimator valueAnimator) {
                TickSeekBar tickSeekBar = TickSeekBar.this;
                tickSeekBar.lastProgress = tickSeekBar.mProgress;
                if (f - TickSeekBar.this.mProgressArr[closestIndex] > 0.0f) {
                    TickSeekBar.this.mProgress = f - ((Float) valueAnimator.getAnimatedValue()).floatValue();
                } else {
                    TickSeekBar.this.mProgress = f + ((Float) valueAnimator.getAnimatedValue()).floatValue();
                }
                TickSeekBar tickSeekBar2 = TickSeekBar.this;
                tickSeekBar2.refreshThumbCenterXByProgress(tickSeekBar2.mProgress);
                TickSeekBar.this.setSeekListener(false);
                TickSeekBar.this.invalidate();
            }
        });
        return true;
    }

    private int getClosestIndex() {
        float fAbs = Math.abs(this.mMax - this.mMin);
        int i = 0;
        int i2 = 0;
        while (true) {
            float[] fArr = this.mProgressArr;
            if (i >= fArr.length) {
                return i2;
            }
            float fAbs2 = Math.abs(fArr[i] - this.mProgress);
            if (fAbs2 <= fAbs) {
                i2 = i;
                fAbs = fAbs2;
            }
            i++;
        }
    }

    @Override // android.view.View
    public boolean performClick() {
        return super.performClick();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void setSeekListener(boolean z) {
        if (this.mSeekChangeListener != null && progressChange()) {
            this.mSeekChangeListener.onSeeking(collectParams(z));
        }
    }

    private boolean progressChange() {
        return this.mIsFloatProgress ? this.lastProgress != this.mProgress : Math.round(this.lastProgress) != Math.round(this.mProgress);
    }

    private SeekParams collectParams(boolean z) {
        String[] strArr;
        if (this.mSeekParams == null) {
            this.mSeekParams = new SeekParams(this);
        }
        this.mSeekParams.progress = getProgress();
        this.mSeekParams.progressFloat = getProgressFloat();
        this.mSeekParams.fromUser = z;
        if (this.mTicksCount > 2) {
            int thumbPosOnTick = getThumbPosOnTick();
            if (this.mTickTextsPosition != 0 && (strArr = this.mTickTextsArr) != null) {
                this.mSeekParams.tickText = strArr[thumbPosOnTick];
            }
            if (this.mR2L) {
                this.mSeekParams.thumbPosition = (this.mTicksCount - thumbPosOnTick) - 1;
            } else {
                this.mSeekParams.thumbPosition = thumbPosOnTick;
            }
        }
        return this.mSeekParams;
    }

    @Override // android.view.View
    public boolean dispatchTouchEvent(MotionEvent motionEvent) {
        ViewParent parent = getParent();
        if (parent == null) {
            return super.dispatchTouchEvent(motionEvent);
        }
        int action = motionEvent.getAction();
        if (action == 0) {
            parent.requestDisallowInterceptTouchEvent(true);
        } else if (action == 1 || action == 3) {
            parent.requestDisallowInterceptTouchEvent(false);
        }
        return super.dispatchTouchEvent(motionEvent);
    }

    @Override // android.view.View
    protected Parcelable onSaveInstanceState() {
        Bundle bundle = new Bundle();
        bundle.putParcelable("tsb_instance_state", super.onSaveInstanceState());
        bundle.putFloat("tsb_progress", this.mProgress);
        return bundle;
    }

    @Override // android.view.View
    protected void onRestoreInstanceState(Parcelable parcelable) {
        if (parcelable instanceof Bundle) {
            Bundle bundle = (Bundle) parcelable;
            float f = bundle.getFloat("tsb_progress");
            this.mProgress = f;
            setProgress(f);
            super.onRestoreInstanceState(bundle.getParcelable("tsb_instance_state"));
            return;
        }
        super.onRestoreInstanceState(parcelable);
    }

    @Override // android.view.View
    public void setEnabled(boolean z) {
        if (z == isEnabled()) {
            return;
        }
        super.setEnabled(z);
        if (isEnabled()) {
            setAlpha(1.0f);
        } else {
            setAlpha(0.3f);
        }
    }

    @Override // android.view.View
    protected void onSizeChanged(int i, int i2, int i3, int i4) {
        super.onSizeChanged(i, i2, i3, i4);
        post(new Runnable() { // from class: com.warkiz.tickseekbar.TickSeekBar.2
            @Override // java.lang.Runnable
            public void run() {
                TickSeekBar.this.requestLayout();
            }
        });
    }

    private float adjustTouchX(MotionEvent motionEvent) {
        float x = motionEvent.getX();
        int i = this.mPaddingLeft;
        if (x >= i) {
            float x2 = motionEvent.getX();
            int i2 = this.mMeasuredWidth;
            int i3 = this.mPaddingRight;
            if (x2 <= i2 - i3) {
                return motionEvent.getX();
            }
            i = i2 - i3;
        }
        return i;
    }

    private float calculateProgress(float f) {
        this.lastProgress = this.mProgress;
        float f2 = this.mMin;
        float f3 = f2 + (((this.mMax - f2) * (f - this.mPaddingLeft)) / this.mSeekLength);
        this.mProgress = f3;
        return f3;
    }

    private float calculateTouchX(float f) {
        if (this.mTicksCount > 2 && !this.mSeekSmoothly) {
            f = this.mPaddingLeft + (this.mSeekBlockLength * Math.round((f - this.mPaddingLeft) / this.mSeekBlockLength));
        }
        return this.mR2L ? (this.mSeekLength - f) + (this.mPaddingLeft * 2) : f;
    }

    private boolean isTouchSeekBar(float f, float f2) {
        if (this.mFaultTolerance == -1.0f) {
            this.mFaultTolerance = SizeUtils.dp2px(this.mContext, 5.0f);
        }
        float f3 = this.mPaddingLeft;
        float f4 = this.mFaultTolerance;
        return ((f > (f3 - (f4 * 2.0f)) ? 1 : (f == (f3 - (f4 * 2.0f)) ? 0 : -1)) >= 0 && (f > (((float) (this.mMeasuredWidth - this.mPaddingRight)) + (f4 * 2.0f)) ? 1 : (f == (((float) (this.mMeasuredWidth - this.mPaddingRight)) + (f4 * 2.0f)) ? 0 : -1)) <= 0) && ((f2 > ((this.mProgressTrack.top - this.mThumbTouchRadius) - this.mFaultTolerance) ? 1 : (f2 == ((this.mProgressTrack.top - this.mThumbTouchRadius) - this.mFaultTolerance) ? 0 : -1)) >= 0 && (f2 > ((this.mProgressTrack.top + this.mThumbTouchRadius) + this.mFaultTolerance) ? 1 : (f2 == ((this.mProgressTrack.top + this.mThumbTouchRadius) + this.mFaultTolerance) ? 0 : -1)) <= 0);
    }

    private String getProgressString(float f) {
        if (this.mIsFloatProgress) {
            return FormatUtils.fastFormat(f, this.mScale);
        }
        return String.valueOf(Math.round(f));
    }

    private boolean isTouchThumb(float f) {
        float touchX = getTouchX();
        int i = this.mThumbSize;
        return touchX - (((float) i) / 2.0f) <= f && f <= touchX + (((float) i) / 2.0f);
    }

    synchronized float getTouchX() {
        refreshThumbCenterXByProgress(this.mProgress);
        if (this.mR2L) {
            return this.mBackgroundTrack.right;
        }
        return this.mProgressTrack.right;
    }

    private void apply(Builder builder) {
        this.mMax = builder.max;
        this.mMin = builder.min;
        this.mProgress = builder.progress;
        this.mIsFloatProgress = builder.progressValueFloat;
        this.mSeekSmoothly = builder.seekSmoothly;
        this.mR2L = builder.r2l;
        this.mUserSeekable = builder.userSeekable;
        this.mClearPadding = builder.clearPadding;
        this.mOnlyThumbDraggable = builder.onlyThumbDraggable;
        this.mBackgroundTrackSize = builder.trackBackgroundSize;
        this.mBackgroundTrackColor = builder.trackBackgroundColor;
        this.mProgressTrackSize = builder.trackProgressSize;
        this.mProgressTrackColor = builder.trackProgressColor;
        this.mTrackRoundedCorners = builder.trackRoundedCorners;
        this.mThumbSize = builder.thumbSize;
        this.mThumbDrawable = builder.thumbDrawable;
        this.mThumbTextColor = builder.thumbTextColor;
        initThumbColor(builder.thumbColorStateList, builder.thumbColor);
        this.mThumbTextShowPos = builder.thumbTextShow;
        this.mTicksCount = builder.tickCount;
        this.mShowTickMarksType = builder.showTickMarksType;
        this.mTickMarksSize = builder.tickMarksSize;
        this.mTickMarksDrawable = builder.tickMarksDrawable;
        this.mTickMarksEndsHide = builder.tickMarksEndsHide;
        this.mTickMarksSweptHide = builder.tickMarksSweptHide;
        initTickMarksColor(builder.tickMarksColorStateList, builder.tickMarksColor);
        this.mTickTextsPosition = builder.tickTextsShow;
        this.mTickTextsSize = builder.tickTextsSize;
        this.mTickTextsCustomArray = builder.tickTextsCustomArray;
        this.mTextsTypeface = builder.tickTextsTypeFace;
        initTickTextsColor(builder.tickTextsColorStateList, builder.tickTextsColor);
    }

    public static Builder with(Context context) {
        return new Builder(context);
    }

    public int getTickCount() {
        return this.mTicksCount;
    }

    public synchronized float getProgressFloat() {
        return BigDecimal.valueOf(this.mProgress).setScale(this.mScale, 4).floatValue();
    }

    public int getProgress() {
        return Math.round(this.mProgress);
    }

    public float getMax() {
        return this.mMax;
    }

    public float getMin() {
        return this.mMin;
    }

    public OnSeekChangeListener getOnSeekChangeListener() {
        return this.mSeekChangeListener;
    }

    /* JADX WARN: Removed duplicated region for block: B:11:0x001b A[Catch: all -> 0x0033, TryCatch #0 {, blocks: (B:3:0x0001, B:9:0x0014, B:11:0x001b, B:12:0x0025, B:6:0x000d), top: B:18:0x0001 }] */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct code enable 'Show inconsistent code' option in preferences
    */
    public synchronized void setProgress(float r3) {
        /*
            r2 = this;
            monitor-enter(r2)
            float r0 = r2.mProgress     // Catch: java.lang.Throwable -> L33
            r2.lastProgress = r0     // Catch: java.lang.Throwable -> L33
            float r0 = r2.mMin     // Catch: java.lang.Throwable -> L33
            int r1 = (r3 > r0 ? 1 : (r3 == r0 ? 0 : -1))
            if (r1 >= 0) goto Ld
        Lb:
            r3 = r0
            goto L14
        Ld:
            float r0 = r2.mMax     // Catch: java.lang.Throwable -> L33
            int r1 = (r3 > r0 ? 1 : (r3 == r0 ? 0 : -1))
            if (r1 <= 0) goto L14
            goto Lb
        L14:
            r2.mProgress = r3     // Catch: java.lang.Throwable -> L33
            int r3 = r2.mTicksCount     // Catch: java.lang.Throwable -> L33
            r0 = 2
            if (r3 <= r0) goto L25
            float[] r3 = r2.mProgressArr     // Catch: java.lang.Throwable -> L33
            int r0 = r2.getClosestIndex()     // Catch: java.lang.Throwable -> L33
            r3 = r3[r0]     // Catch: java.lang.Throwable -> L33
            r2.mProgress = r3     // Catch: java.lang.Throwable -> L33
        L25:
            r3 = 0
            r2.setSeekListener(r3)     // Catch: java.lang.Throwable -> L33
            float r3 = r2.mProgress     // Catch: java.lang.Throwable -> L33
            r2.refreshThumbCenterXByProgress(r3)     // Catch: java.lang.Throwable -> L33
            r2.postInvalidate()     // Catch: java.lang.Throwable -> L33
            monitor-exit(r2)
            return
        L33:
            r3 = move-exception
            monitor-exit(r2)
            throw r3
        */
        throw new UnsupportedOperationException("Method not decompiled: com.warkiz.tickseekbar.TickSeekBar.setProgress(float):void");
    }

    public synchronized void setMax(float f) {
        this.mMax = Math.max(this.mMin, f);
        initProgressRangeValue();
        refreshSeekBarLocation();
        invalidate();
    }

    public synchronized void setMin(float f) {
        this.mMin = Math.min(this.mMax, f);
        initProgressRangeValue();
        refreshSeekBarLocation();
        invalidate();
    }

    public void setR2L(boolean z) {
        this.mR2L = z;
        requestLayout();
        invalidate();
    }

    public void setThumbDrawable(Drawable drawable) throws NoSuchMethodException, SecurityException {
        this.mThumbDrawable = drawable;
        float fMin = Math.min(SizeUtils.dp2px(this.mContext, 64.0f), this.mThumbSize) / 2.0f;
        this.mThumbRadius = fMin;
        this.mThumbTouchRadius = fMin;
        this.mCustomDrawableMaxHeight = Math.max(fMin, this.mTickRadius) * 2.0f;
        initThumbBitmap();
        requestLayout();
        invalidate();
    }

    public void thumbColor(int i) {
        this.mThumbColor = i;
        this.mPressedThumbColor = i;
        invalidate();
    }

    public void thumbColorStateList(ColorStateList colorStateList) {
        initThumbColor(colorStateList, this.mThumbColor);
        invalidate();
    }

    public void setTickMarksDrawable(Drawable drawable) throws NoSuchMethodException, SecurityException {
        this.mTickMarksDrawable = drawable;
        float fMin = Math.min(SizeUtils.dp2px(this.mContext, 64.0f), this.mTickMarksSize) / 2.0f;
        this.mTickRadius = fMin;
        this.mCustomDrawableMaxHeight = Math.max(this.mThumbTouchRadius, fMin) * 2.0f;
        initTickMarksBitmap();
        invalidate();
    }

    public void tickMarksColor(int i) {
        this.mSelectedTickMarksColor = i;
        this.mUnSelectedTickMarksColor = i;
        invalidate();
    }

    public void tickMarksColor(ColorStateList colorStateList) {
        initTickMarksColor(colorStateList, this.mSelectedTickMarksColor);
        invalidate();
    }

    public void tickTextsColor(int i) {
        this.mUnselectedTextsColor = i;
        this.mHoveredTextColor = i;
        invalidate();
    }

    public void tickTextsColorStateList(ColorStateList colorStateList) {
        initTickTextsColor(colorStateList, this.mSelectedTextsColor);
        invalidate();
    }

    public void setDecimalScale(int i) {
        this.mScale = i;
    }

    public void customSectionTrackColor(ColorCollector colorCollector) {
        int i = this.mTicksCount;
        int i2 = i + (-1) > 0 ? i - 1 : 1;
        int[] iArr = new int[i2];
        for (int i3 = 0; i3 < i2; i3++) {
            iArr[i3] = this.mBackgroundTrackColor;
        }
        this.mCustomTrackSectionColorResult = colorCollector.collectSectionTrackColor(iArr);
        this.mSectionTrackColorArray = iArr;
        invalidate();
    }

    public void customTickTexts(String[] strArr) {
        this.mTickTextsCustomArray = strArr;
        if (this.mTickTextsArr != null) {
            int i = 0;
            while (i < this.mTickTextsArr.length) {
                String strValueOf = i < strArr.length ? String.valueOf(strArr[i]) : "";
                int i2 = this.mR2L ? (this.mTicksCount - 1) - i : i;
                this.mTickTextsArr[i2] = strValueOf;
                TextPaint textPaint = this.mTextPaint;
                if (textPaint != null && this.mRect != null) {
                    textPaint.getTextBounds(strValueOf, 0, strValueOf.length(), this.mRect);
                    this.mTickTextsWidth[i2] = this.mRect.width();
                }
                i++;
            }
            invalidate();
        }
    }

    public void customTickTextsTypeface(Typeface typeface) {
        this.mTextsTypeface = typeface;
        measureTickTextsBonds();
        requestLayout();
        invalidate();
    }

    public void setOnSeekChangeListener(OnSeekChangeListener onSeekChangeListener) {
        this.mSeekChangeListener = onSeekChangeListener;
    }

    public synchronized void setTickCount(int i) {
        int i2 = this.mTicksCount;
        if (i2 < 0 || i2 > 50) {
            throw new IllegalArgumentException("the Argument: TICK COUNT must be limited between (0-50), Now is " + this.mTicksCount);
        }
        this.mTicksCount = i;
        collectTicksInfo();
        initTextsArray();
        initSeekBarInfo();
        refreshSeekBarLocation();
        invalidate();
    }

    public void setThumbAdjustAuto(boolean z) {
        this.mAdjustAuto = z;
    }
}
