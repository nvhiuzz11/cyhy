package com.hyll.View;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.Rect;
import android.os.SystemClock;
import android.util.AttributeSet;
import android.view.MotionEvent;
import android.view.View;
import com.hyll.Utils.DensityUtil;
import com.hyll.Utils.ImageLoader;
import com.hyll.Utils.UtilsApp;
import com.hyll.core.R;
import java.lang.reflect.Array;
import java.util.ArrayList;
import java.util.List;

/* loaded from: classes2.dex */
public class LockPatternView extends View {
    private static final int ASPECT_LOCK_HEIGHT = 2;
    private static final int ASPECT_LOCK_WIDTH = 1;
    private static final int ASPECT_SQUARE = 0;
    private static final int MILLIS_PER_CIRCLE_ANIMATING = 700;
    private static final boolean PROFILE_DRAWING = false;
    static final int STATUS_BAR_HEIGHT = 25;
    private long mAnimatingPeriodStart;
    private final Matrix mArrowMatrix;
    private int mAspect;
    private Bitmap mBitmapArrowGreenUp;
    private Bitmap mBitmapArrowRedUp;
    private Bitmap mBitmapBtnDefault;
    private Bitmap mBitmapBtnTouched;
    private Bitmap mBitmapCircleDefault;
    private Bitmap mBitmapCircleGreen;
    private Bitmap mBitmapCircleRed;
    private int mBitmapHeight;
    private int mBitmapWidth;
    private final Matrix mCircleMatrix;
    private final Path mCurrentPath;
    private float mDiameterFactor;
    private boolean mDrawingProfilingStarted;
    private boolean mEnableHapticFeedback;
    private float mHitFactor;
    private float mInProgressX;
    private float mInProgressY;
    private boolean mInStealthMode;
    private boolean mInputEnabled;
    private final Rect mInvalidate;
    private OnPatternListener mOnPatternListener;
    private Paint mPaint;
    private Paint mPathPaint;
    private ArrayList<Cell> mPattern;
    private DisplayMode mPatternDisplayMode;
    private boolean[][] mPatternDrawLookup;
    private boolean mPatternInProgress;
    private float mSquareHeight;
    private float mSquareWidth;
    private final int mStrokeAlpha;

    public enum DisplayMode {
        Correct,
        Animate,
        Wrong
    }

    public interface OnPatternListener {
        void onPatternCellAdded(List<Cell> list);

        void onPatternCleared();

        void onPatternDetected(List<Cell> list);

        void onPatternStart();
    }

    public static class Cell {
        static Cell[][] sCells = (Cell[][]) Array.newInstance((Class<?>) Cell.class, 3, 3);
        int column;
        int row;

        static {
            for (int i = 0; i < 3; i++) {
                for (int i2 = 0; i2 < 3; i2++) {
                    sCells[i][i2] = new Cell(i, i2);
                }
            }
        }

        private Cell(int i, int i2) {
            checkRange(i, i2);
            this.row = i;
            this.column = i2;
        }

        public int getRow() {
            return this.row;
        }

        public int getColumn() {
            return this.column;
        }

        public static synchronized Cell of(int i, int i2) {
            checkRange(i, i2);
            return sCells[i][i2];
        }

        private static void checkRange(int i, int i2) {
            if (i < 0 || i > 2) {
                throw new IllegalArgumentException("row must be in range 0-2");
            }
            if (i2 < 0 || i2 > 2) {
                throw new IllegalArgumentException("column must be in range 0-2");
            }
        }

        public String toString() {
            return "(row=" + this.row + ",clmn=" + this.column + ")";
        }
    }

    public LockPatternView(Context context) {
        this(context, null);
    }

    public LockPatternView(Context context, AttributeSet attributeSet) {
        super(context, attributeSet);
        this.mDrawingProfilingStarted = false;
        this.mPaint = new Paint();
        this.mPathPaint = new Paint();
        this.mPattern = new ArrayList<>(9);
        this.mPatternDrawLookup = (boolean[][]) Array.newInstance((Class<?>) Boolean.TYPE, 3, 3);
        this.mInProgressX = -1.0f;
        this.mInProgressY = -1.0f;
        this.mPatternDisplayMode = DisplayMode.Correct;
        this.mInputEnabled = true;
        this.mInStealthMode = false;
        this.mEnableHapticFeedback = true;
        this.mPatternInProgress = false;
        this.mDiameterFactor = 0.3f;
        this.mStrokeAlpha = 128;
        this.mHitFactor = 0.6f;
        this.mCurrentPath = new Path();
        this.mInvalidate = new Rect();
        this.mArrowMatrix = new Matrix();
        this.mCircleMatrix = new Matrix();
        String string = context.obtainStyledAttributes(attributeSet, R.styleable.LockPatternView).getString(0);
        if ("square".equals(string)) {
            this.mAspect = 0;
        } else if ("lock_width".equals(string)) {
            this.mAspect = 1;
        } else if ("lock_height".equals(string)) {
            this.mAspect = 2;
        } else {
            this.mAspect = 0;
        }
        setClickable(true);
        this.mPathPaint.setAntiAlias(true);
        this.mPathPaint.setDither(true);
        this.mPathPaint.setAlpha(128);
        this.mPathPaint.setStyle(Paint.Style.STROKE);
        this.mPathPaint.setStrokeJoin(Paint.Join.ROUND);
        this.mPathPaint.setStrokeCap(Paint.Cap.ROUND);
        if (!UtilsApp.gsAppCfg().get("widget.draw.color").isEmpty()) {
            this.mPathPaint.setColor(DensityUtil.getRgb(UtilsApp.gsAppCfg().get("widget.draw.color")));
        } else {
            this.mPathPaint.setColor(-1);
        }
        if (!UtilsApp.gsAppCfg().get("widget.draw.default").isEmpty()) {
            this.mBitmapBtnDefault = getBitmapForFile(UtilsApp.gsAppCfg().get("widget.draw.default"));
            this.mBitmapBtnTouched = getBitmapForFile(UtilsApp.gsAppCfg().get("widget.draw.default"));
            this.mBitmapCircleDefault = getBitmapForFile(UtilsApp.gsAppCfg().get("widget.draw.default"));
        } else {
            this.mBitmapBtnDefault = getBitmapFor(com.hyll.cyhy2.R.drawable.indicator_code_lock_point_area_default_holo);
            this.mBitmapBtnTouched = getBitmapFor(com.hyll.cyhy2.R.drawable.indicator_code_lock_point_area_default_holo);
            this.mBitmapCircleDefault = getBitmapFor(com.hyll.cyhy2.R.drawable.indicator_code_lock_point_area_default_holo);
        }
        if (!UtilsApp.gsAppCfg().get("widget.draw.green").isEmpty()) {
            this.mBitmapCircleGreen = getBitmapForFile(UtilsApp.gsAppCfg().get("widget.draw.green"));
        } else {
            this.mBitmapCircleGreen = getBitmapFor(com.hyll.cyhy2.R.drawable.indicator_code_lock_point_area_green_holo);
        }
        if (!UtilsApp.gsAppCfg().get("widget.draw.red").isEmpty()) {
            this.mBitmapCircleRed = getBitmapForFile(UtilsApp.gsAppCfg().get("widget.draw.red"));
        } else {
            this.mBitmapCircleRed = getBitmapFor(com.hyll.cyhy2.R.drawable.indicator_code_lock_point_area_red_holo);
        }
        if (!UtilsApp.gsAppCfg().get("widget.draw.arrowgreen").isEmpty()) {
            this.mBitmapArrowGreenUp = getBitmapForFile(UtilsApp.gsAppCfg().get("widget.draw.arrowgreen"));
        } else {
            this.mBitmapArrowGreenUp = getBitmapFor(com.hyll.cyhy2.R.drawable.indicator_code_lock_drag_direction_green_up_holo);
        }
        if (!UtilsApp.gsAppCfg().get("widget.draw.arrowred").isEmpty()) {
            this.mBitmapArrowRedUp = getBitmapForFile(UtilsApp.gsAppCfg().get("widget.draw.arrowred"));
        } else {
            this.mBitmapArrowRedUp = getBitmapFor(com.hyll.cyhy2.R.drawable.indicator_code_lock_drag_direction_red_up_holo);
        }
        Bitmap[] bitmapArr = {this.mBitmapBtnDefault, this.mBitmapBtnTouched, this.mBitmapCircleDefault, this.mBitmapCircleGreen, this.mBitmapCircleRed};
        for (int i = 0; i < 5; i++) {
            Bitmap bitmap = bitmapArr[i];
            this.mBitmapWidth = Math.max(this.mBitmapWidth, bitmap.getWidth());
            this.mBitmapHeight = Math.max(this.mBitmapHeight, bitmap.getHeight());
        }
    }

    private Bitmap getBitmapForFile(String str) {
        return ImageLoader.getBitmap(getContext(), str);
    }

    private Bitmap getBitmapFor(int i) {
        return BitmapFactory.decodeResource(getContext().getResources(), i);
    }

    public boolean isInStealthMode() {
        return this.mInStealthMode;
    }

    public boolean isTactileFeedbackEnabled() {
        return this.mEnableHapticFeedback;
    }

    public void setInStealthMode(boolean z) {
        this.mInStealthMode = z;
    }

    public void setTactileFeedbackEnabled(boolean z) {
        this.mEnableHapticFeedback = z;
    }

    public void setOnPatternListener(OnPatternListener onPatternListener) {
        this.mOnPatternListener = onPatternListener;
    }

    public void setPattern(DisplayMode displayMode, List<Cell> list) {
        this.mPattern.clear();
        this.mPattern.addAll(list);
        clearPatternDrawLookup();
        for (Cell cell : list) {
            this.mPatternDrawLookup[cell.getRow()][cell.getColumn()] = true;
        }
        setDisplayMode(displayMode);
    }

    public void setDisplayMode(DisplayMode displayMode) {
        this.mPatternDisplayMode = displayMode;
        if (displayMode == DisplayMode.Animate) {
            if (this.mPattern.size() == 0) {
                throw new IllegalStateException("you must have a pattern to animate if you want to set the display mode to animate");
            }
            this.mAnimatingPeriodStart = SystemClock.elapsedRealtime();
            Cell cell = this.mPattern.get(0);
            this.mInProgressX = getCenterXForColumn(cell.getColumn());
            this.mInProgressY = getCenterYForRow(cell.getRow());
            clearPatternDrawLookup();
        }
        invalidate();
    }

    private void notifyCellAdded() {
        OnPatternListener onPatternListener = this.mOnPatternListener;
        if (onPatternListener != null) {
            onPatternListener.onPatternCellAdded(this.mPattern);
        }
    }

    private void notifyPatternStarted() {
        OnPatternListener onPatternListener = this.mOnPatternListener;
        if (onPatternListener != null) {
            onPatternListener.onPatternStart();
        }
    }

    private void notifyPatternDetected() {
        OnPatternListener onPatternListener = this.mOnPatternListener;
        if (onPatternListener != null) {
            onPatternListener.onPatternDetected(this.mPattern);
        }
    }

    private void notifyPatternCleared() {
        OnPatternListener onPatternListener = this.mOnPatternListener;
        if (onPatternListener != null) {
            onPatternListener.onPatternCleared();
        }
    }

    public void clearPattern() {
        resetPattern();
    }

    private void resetPattern() {
        this.mPattern.clear();
        clearPatternDrawLookup();
        this.mPatternDisplayMode = DisplayMode.Correct;
        invalidate();
    }

    private void clearPatternDrawLookup() {
        for (int i = 0; i < 3; i++) {
            for (int i2 = 0; i2 < 3; i2++) {
                this.mPatternDrawLookup[i][i2] = false;
            }
        }
    }

    public void disableInput() {
        this.mInputEnabled = false;
    }

    public void enableInput() {
        this.mInputEnabled = true;
    }

    @Override // android.view.View
    protected void onSizeChanged(int i, int i2, int i3, int i4) {
        this.mSquareWidth = ((i - getPaddingLeft()) - getPaddingRight()) / 3.0f;
        this.mSquareHeight = ((i2 - getPaddingTop()) - getPaddingBottom()) / 3.0f;
    }

    private int resolveMeasured(int i, int i2) {
        int size = View.MeasureSpec.getSize(i);
        int mode = View.MeasureSpec.getMode(i);
        if (mode != Integer.MIN_VALUE) {
            return mode != 0 ? size : i2;
        }
        return Math.min(size, i2);
    }

    @Override // android.view.View
    protected int getSuggestedMinimumWidth() {
        return this.mBitmapWidth * 3;
    }

    @Override // android.view.View
    protected int getSuggestedMinimumHeight() {
        return this.mBitmapHeight * 3;
    }

    @Override // android.view.View
    protected void onMeasure(int i, int i2) {
        int suggestedMinimumWidth = getSuggestedMinimumWidth();
        int suggestedMinimumHeight = getSuggestedMinimumHeight();
        int iResolveMeasured = resolveMeasured(i, suggestedMinimumWidth);
        int iResolveMeasured2 = resolveMeasured(i2, suggestedMinimumHeight);
        int i3 = this.mAspect;
        if (i3 == 0) {
            iResolveMeasured = Math.min(iResolveMeasured, iResolveMeasured2);
            iResolveMeasured2 = iResolveMeasured;
        } else if (i3 == 1) {
            iResolveMeasured2 = Math.min(iResolveMeasured, iResolveMeasured2);
        } else if (i3 == 2) {
            iResolveMeasured = Math.min(iResolveMeasured, iResolveMeasured2);
        }
        setMeasuredDimension(iResolveMeasured, iResolveMeasured2);
    }

    private Cell detectAndAddHit(float f, float f2) {
        Cell cellCheckForNewHit = checkForNewHit(f, f2);
        Cell cellOf = null;
        if (cellCheckForNewHit == null) {
            return null;
        }
        ArrayList<Cell> arrayList = this.mPattern;
        if (!arrayList.isEmpty()) {
            Cell cell = arrayList.get(arrayList.size() - 1);
            int i = cellCheckForNewHit.row - cell.row;
            int i2 = cellCheckForNewHit.column - cell.column;
            int i3 = cell.row;
            int i4 = cell.column;
            if (Math.abs(i) == 2 && Math.abs(i2) != 1) {
                i3 = cell.row + (i > 0 ? 1 : -1);
            }
            if (Math.abs(i2) == 2 && Math.abs(i) != 1) {
                i4 = cell.column + (i2 > 0 ? 1 : -1);
            }
            cellOf = Cell.of(i3, i4);
        }
        if (cellOf != null && !this.mPatternDrawLookup[cellOf.row][cellOf.column]) {
            addCellToPattern(cellOf);
        }
        addCellToPattern(cellCheckForNewHit);
        if (this.mEnableHapticFeedback) {
            try {
                performHapticFeedback(1, 3);
            } catch (NullPointerException unused) {
            }
        }
        return cellCheckForNewHit;
    }

    private void addCellToPattern(Cell cell) {
        this.mPatternDrawLookup[cell.getRow()][cell.getColumn()] = true;
        this.mPattern.add(cell);
        notifyCellAdded();
    }

    private Cell checkForNewHit(float f, float f2) {
        int columnHit;
        int rowHit = getRowHit(f2);
        if (rowHit >= 0 && (columnHit = getColumnHit(f)) >= 0 && !this.mPatternDrawLookup[rowHit][columnHit]) {
            return Cell.of(rowHit, columnHit);
        }
        return null;
    }

    private int getRowHit(float f) {
        float f2 = this.mSquareHeight;
        float f3 = this.mHitFactor * f2;
        float paddingTop = getPaddingTop() + ((f2 - f3) / 2.0f);
        for (int i = 0; i < 3; i++) {
            float f4 = (i * f2) + paddingTop;
            if (f >= f4 && f <= f4 + f3) {
                return i;
            }
        }
        return -1;
    }

    private int getColumnHit(float f) {
        float f2 = this.mSquareWidth;
        float f3 = this.mHitFactor * f2;
        float paddingLeft = getPaddingLeft() + ((f2 - f3) / 2.0f);
        for (int i = 0; i < 3; i++) {
            float f4 = (i * f2) + paddingLeft;
            if (f >= f4 && f <= f4 + f3) {
                return i;
            }
        }
        return -1;
    }

    @Override // android.view.View
    public boolean onTouchEvent(MotionEvent motionEvent) {
        if (!this.mInputEnabled || !isEnabled()) {
            return false;
        }
        int action = motionEvent.getAction();
        if (action == 0) {
            handleActionDown(motionEvent);
            return true;
        }
        if (action == 1) {
            handleActionUp(motionEvent);
            return true;
        }
        if (action == 2) {
            handleActionMove(motionEvent);
            return true;
        }
        if (action != 3) {
            return false;
        }
        resetPattern();
        this.mPatternInProgress = false;
        notifyPatternCleared();
        return true;
    }

    private void handleActionMove(MotionEvent motionEvent) {
        int i;
        int i2;
        float f;
        float f2;
        float centerXForColumn;
        float centerYForRow;
        MotionEvent motionEvent2 = motionEvent;
        int historySize = motionEvent.getHistorySize();
        int i3 = 0;
        while (i3 < historySize + 1) {
            float historicalX = i3 < historySize ? motionEvent2.getHistoricalX(i3) : motionEvent.getX();
            float historicalY = i3 < historySize ? motionEvent2.getHistoricalY(i3) : motionEvent.getY();
            int size = this.mPattern.size();
            Cell cellDetectAndAddHit = detectAndAddHit(historicalX, historicalY);
            int size2 = this.mPattern.size();
            if (cellDetectAndAddHit != null && size2 == 1) {
                this.mPatternInProgress = true;
                notifyPatternStarted();
            }
            float fAbs = Math.abs(historicalX - this.mInProgressX) + Math.abs(historicalY - this.mInProgressY);
            float f3 = this.mSquareWidth;
            if (fAbs > 0.01f * f3) {
                float f4 = this.mInProgressX;
                float f5 = this.mInProgressY;
                this.mInProgressX = historicalX;
                this.mInProgressY = historicalY;
                if (this.mPatternInProgress && size2 > 0) {
                    ArrayList<Cell> arrayList = this.mPattern;
                    float f6 = f3 * this.mDiameterFactor * 0.5f;
                    int i4 = size2 - 1;
                    Cell cell = arrayList.get(i4);
                    float centerXForColumn2 = getCenterXForColumn(cell.column);
                    float centerYForRow2 = getCenterYForRow(cell.row);
                    Rect rect = this.mInvalidate;
                    if (centerXForColumn2 < historicalX) {
                        f = historicalX;
                        historicalX = centerXForColumn2;
                    } else {
                        f = centerXForColumn2;
                    }
                    if (centerYForRow2 < historicalY) {
                        f2 = historicalY;
                        historicalY = centerYForRow2;
                    } else {
                        f2 = centerYForRow2;
                    }
                    i = historySize;
                    int i5 = (int) (f + f6);
                    i2 = i3;
                    rect.set((int) (historicalX - f6), (int) (historicalY - f6), i5, (int) (f2 + f6));
                    if (centerXForColumn2 < f4) {
                        centerXForColumn2 = f4;
                        f4 = centerXForColumn2;
                    }
                    if (centerYForRow2 < f5) {
                        centerYForRow2 = f5;
                        f5 = centerYForRow2;
                    }
                    rect.union((int) (f4 - f6), (int) (f5 - f6), (int) (centerXForColumn2 + f6), (int) (centerYForRow2 + f6));
                    if (cellDetectAndAddHit != null) {
                        float centerXForColumn3 = getCenterXForColumn(cellDetectAndAddHit.column);
                        float centerYForRow3 = getCenterYForRow(cellDetectAndAddHit.row);
                        if (size2 >= 2) {
                            Cell cell2 = arrayList.get(i4 - (size2 - size));
                            centerXForColumn = getCenterXForColumn(cell2.column);
                            centerYForRow = getCenterYForRow(cell2.row);
                            if (centerXForColumn3 >= centerXForColumn) {
                                centerXForColumn = centerXForColumn3;
                                centerXForColumn3 = centerXForColumn;
                            }
                            if (centerYForRow3 >= centerYForRow) {
                                centerYForRow = centerYForRow3;
                                centerYForRow3 = centerYForRow;
                            }
                        } else {
                            centerXForColumn = centerXForColumn3;
                            centerYForRow = centerYForRow3;
                        }
                        float f7 = this.mSquareWidth / 2.0f;
                        float f8 = this.mSquareHeight / 2.0f;
                        rect.set((int) (centerXForColumn3 - f7), (int) (centerYForRow3 - f8), (int) (centerXForColumn + f7), (int) (centerYForRow + f8));
                    }
                    invalidate(rect);
                } else {
                    i = historySize;
                    i2 = i3;
                    invalidate();
                }
            } else {
                i = historySize;
                i2 = i3;
            }
            i3 = i2 + 1;
            motionEvent2 = motionEvent;
            historySize = i;
        }
    }

    private void sendAccessEvent(int i) {
        setContentDescription(getContext().getString(i));
        sendAccessibilityEvent(4);
        setContentDescription(null);
    }

    private void handleActionUp(MotionEvent motionEvent) {
        if (this.mPattern.isEmpty()) {
            return;
        }
        this.mPatternInProgress = false;
        notifyPatternDetected();
        invalidate();
    }

    private void handleActionDown(MotionEvent motionEvent) {
        resetPattern();
        float x = motionEvent.getX();
        float y = motionEvent.getY();
        Cell cellDetectAndAddHit = detectAndAddHit(x, y);
        if (cellDetectAndAddHit != null) {
            this.mPatternInProgress = true;
            this.mPatternDisplayMode = DisplayMode.Correct;
            notifyPatternStarted();
        } else {
            this.mPatternInProgress = false;
            notifyPatternCleared();
        }
        if (cellDetectAndAddHit != null) {
            float centerXForColumn = getCenterXForColumn(cellDetectAndAddHit.column);
            float centerYForRow = getCenterYForRow(cellDetectAndAddHit.row);
            float f = this.mSquareWidth / 2.0f;
            float f2 = this.mSquareHeight / 2.0f;
            invalidate((int) (centerXForColumn - f), (int) (centerYForRow - f2), (int) (centerXForColumn + f), (int) (centerYForRow + f2));
        }
        this.mInProgressX = x;
        this.mInProgressY = y;
    }

    private float getCenterXForColumn(int i) {
        float paddingLeft = getPaddingLeft();
        float f = this.mSquareWidth;
        return paddingLeft + (i * f) + (f / 2.0f);
    }

    private float getCenterYForRow(int i) {
        float paddingTop = getPaddingTop();
        float f = this.mSquareHeight;
        return paddingTop + (i * f) + (f / 2.0f);
    }

    @Override // android.view.View
    protected void onDraw(Canvas canvas) {
        boolean z;
        ArrayList<Cell> arrayList = this.mPattern;
        int size = arrayList.size();
        boolean[][] zArr = this.mPatternDrawLookup;
        if (this.mPatternDisplayMode == DisplayMode.Animate) {
            int iElapsedRealtime = (((int) (SystemClock.elapsedRealtime() - this.mAnimatingPeriodStart)) % ((size + 1) * 700)) / 700;
            clearPatternDrawLookup();
            for (int i = 0; i < iElapsedRealtime; i++) {
                Cell cell = arrayList.get(i);
                zArr[cell.getRow()][cell.getColumn()] = true;
            }
            if (iElapsedRealtime > 0 && iElapsedRealtime < size) {
                float f = (r1 % 700) / 700.0f;
                Cell cell2 = arrayList.get(iElapsedRealtime - 1);
                float centerXForColumn = getCenterXForColumn(cell2.column);
                float centerYForRow = getCenterYForRow(cell2.row);
                Cell cell3 = arrayList.get(iElapsedRealtime);
                float centerXForColumn2 = (getCenterXForColumn(cell3.column) - centerXForColumn) * f;
                float centerYForRow2 = f * (getCenterYForRow(cell3.row) - centerYForRow);
                this.mInProgressX = centerXForColumn + centerXForColumn2;
                this.mInProgressY = centerYForRow + centerYForRow2;
            }
            invalidate();
        }
        float f2 = this.mSquareWidth;
        float f3 = this.mSquareHeight;
        float f4 = this.mDiameterFactor * f2 * 0.5f;
        if (!UtilsApp.gsAppCfg().get("widget.draw.pathwidth").isEmpty()) {
            this.mPathPaint.setStrokeWidth(DensityUtil.dip2px(getContext(), UtilsApp.gsAppCfg().getFloat("widget.draw.pathwidth")));
        } else {
            this.mPathPaint.setStrokeWidth(f4);
        }
        Path path = this.mCurrentPath;
        path.rewind();
        int paddingTop = getPaddingTop();
        int paddingLeft = getPaddingLeft();
        boolean z2 = !this.mInStealthMode || this.mPatternDisplayMode == DisplayMode.Wrong;
        boolean z3 = (this.mPaint.getFlags() & 2) != 0;
        this.mPaint.setFilterBitmap(true);
        if (z2) {
            int i2 = 0;
            boolean z4 = false;
            while (true) {
                if (i2 >= size) {
                    z = z3;
                    break;
                }
                Cell cell4 = arrayList.get(i2);
                z = z3;
                if (!zArr[cell4.row][cell4.column]) {
                    break;
                }
                float centerXForColumn3 = getCenterXForColumn(cell4.column);
                float centerYForRow3 = getCenterYForRow(cell4.row);
                if (i2 == 0) {
                    path.moveTo(centerXForColumn3, centerYForRow3);
                } else {
                    path.lineTo(centerXForColumn3, centerYForRow3);
                }
                i2++;
                z3 = z;
                z4 = true;
            }
            if ((this.mPatternInProgress || this.mPatternDisplayMode == DisplayMode.Animate) && z4) {
                path.lineTo(this.mInProgressX, this.mInProgressY);
            }
            canvas.drawPath(path, this.mPathPaint);
        } else {
            z = z3;
        }
        int i3 = 0;
        while (true) {
            if (i3 >= 3) {
                break;
            }
            float f5 = paddingTop + (i3 * f3);
            int i4 = 0;
            for (int i5 = 3; i4 < i5; i5 = 3) {
                drawCircle(canvas, (int) (paddingLeft + (i4 * f2)), (int) f5, zArr[i3][i4]);
                i4++;
            }
            i3++;
        }
        if (z2) {
            int i6 = 0;
            while (i6 < size - 1) {
                Cell cell5 = arrayList.get(i6);
                int i7 = i6 + 1;
                Cell cell6 = arrayList.get(i7);
                if (!zArr[cell6.row][cell6.column]) {
                    break;
                }
                drawArrow(canvas, paddingLeft + (cell5.column * f2), paddingTop + (cell5.row * f3), cell5, cell6);
                i6 = i7;
                z = z;
            }
        }
        this.mPaint.setFilterBitmap(z);
    }

    private void drawArrow(Canvas canvas, float f, float f2, Cell cell, Cell cell2) {
        boolean z = this.mPatternDisplayMode != DisplayMode.Wrong;
        int i = cell2.row;
        int i2 = cell.row;
        int i3 = cell2.column;
        int i4 = cell.column;
        int i5 = (((int) this.mSquareWidth) - this.mBitmapWidth) / 2;
        int i6 = (((int) this.mSquareHeight) - this.mBitmapHeight) / 2;
        if (this.mBitmapArrowGreenUp == null) {
            if (!UtilsApp.gsAppCfg().get("widget.draw.arrowgreen").isEmpty()) {
                this.mBitmapArrowGreenUp = getBitmapForFile(UtilsApp.gsAppCfg().get("widget.draw.arrowgreen"));
            } else {
                this.mBitmapArrowGreenUp = getBitmapFor(com.hyll.cyhy2.R.drawable.indicator_code_lock_drag_direction_green_up_holo);
            }
        }
        if (this.mBitmapArrowRedUp == null) {
            if (!UtilsApp.gsAppCfg().get("widget.draw.arrowred").isEmpty()) {
                this.mBitmapArrowRedUp = getBitmapForFile(UtilsApp.gsAppCfg().get("widget.draw.arrowred"));
            } else {
                this.mBitmapArrowRedUp = getBitmapFor(com.hyll.cyhy2.R.drawable.indicator_code_lock_drag_direction_red_up_holo);
            }
        }
        Bitmap bitmap = z ? this.mBitmapArrowGreenUp : this.mBitmapArrowRedUp;
        int i7 = this.mBitmapWidth;
        int i8 = this.mBitmapHeight;
        float degrees = ((float) Math.toDegrees((float) Math.atan2(i - i2, i3 - i4))) + 90.0f;
        float fMin = Math.min(this.mSquareWidth / this.mBitmapWidth, 1.0f);
        float fMin2 = Math.min(this.mSquareHeight / this.mBitmapHeight, 1.0f);
        this.mArrowMatrix.setTranslate(f + i5, f2 + i6);
        this.mArrowMatrix.preTranslate(this.mBitmapWidth / 2, this.mBitmapHeight / 2);
        this.mArrowMatrix.preScale(fMin, fMin2);
        this.mArrowMatrix.preTranslate((-this.mBitmapWidth) / 2, (-this.mBitmapHeight) / 2);
        this.mArrowMatrix.preRotate(degrees, i7 / 2.0f, i8 / 2.0f);
        this.mArrowMatrix.preTranslate((i7 - bitmap.getWidth()) / 2.0f, 0.0f);
        canvas.drawBitmap(bitmap, this.mArrowMatrix, this.mPaint);
    }

    private void drawCircle(Canvas canvas, int i, int i2, boolean z) {
        Bitmap bitmap;
        Bitmap bitmap2;
        if (!z || (this.mInStealthMode && this.mPatternDisplayMode != DisplayMode.Wrong)) {
            bitmap = this.mBitmapCircleDefault;
            bitmap2 = this.mBitmapBtnDefault;
        } else if (this.mPatternInProgress) {
            bitmap = this.mBitmapBtnTouched;
            bitmap2 = this.mBitmapCircleGreen;
        } else if (this.mPatternDisplayMode == DisplayMode.Wrong) {
            bitmap = this.mBitmapBtnDefault;
            bitmap2 = this.mBitmapCircleRed;
        } else if (this.mPatternDisplayMode == DisplayMode.Correct || this.mPatternDisplayMode == DisplayMode.Animate) {
            bitmap = this.mBitmapBtnDefault;
            bitmap2 = this.mBitmapCircleGreen;
        } else {
            throw new IllegalStateException("unknown display mode " + this.mPatternDisplayMode);
        }
        int i3 = this.mBitmapWidth;
        int i4 = this.mBitmapHeight;
        float f = this.mSquareWidth;
        int i5 = (int) ((f - i3) / 2.0f);
        int i6 = (int) ((this.mSquareHeight - i4) / 2.0f);
        float fMin = Math.min(f / i3, 1.0f);
        float fMin2 = Math.min(this.mSquareHeight / this.mBitmapHeight, 1.0f);
        this.mCircleMatrix.setTranslate(i + i5, i2 + i6);
        this.mCircleMatrix.preTranslate(this.mBitmapWidth / 2, this.mBitmapHeight / 2);
        this.mCircleMatrix.preScale(fMin, fMin2);
        this.mCircleMatrix.preTranslate((-this.mBitmapWidth) / 2, (-this.mBitmapHeight) / 2);
        canvas.drawBitmap(bitmap, this.mCircleMatrix, this.mPaint);
        canvas.drawBitmap(bitmap2, this.mCircleMatrix, this.mPaint);
    }
}
