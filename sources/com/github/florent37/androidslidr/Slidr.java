package com.github.florent37.androidslidr;

import android.animation.ValueAnimator;
import android.app.Activity;
import android.content.Context;
import android.content.res.TypedArray;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Rect;
import android.graphics.drawable.ColorDrawable;
import android.text.Editable;
import android.text.InputFilter;
import android.text.Layout;
import android.text.StaticLayout;
import android.text.TextPaint;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.util.AttributeSet;
import android.view.GestureDetector;
import android.view.KeyEvent;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;
import android.view.animation.AccelerateInterpolator;
import android.view.inputmethod.InputMethodManager;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ScrollView;
import androidx.appcompat.widget.AppCompatEditText;
import androidx.core.view.GestureDetectorCompat;
import androidx.core.view.ViewCompat;
import androidx.core.widget.NestedScrollView;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.timepicker.TimeModel;
import com.hyll.core.R;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;

/* loaded from: classes.dex */
public class Slidr extends FrameLayout {
    private static final float BUBBLE_ARROW_HEIGHT = 20.0f;
    private static final float BUBBLE_ARROW_WIDTH = 40.0f;
    private static final float BUBBLE_PADDING_HORIZONTAL = 35.0f;
    private static final float BUBBLE_PADDING_VERTICAL = 20.0f;
    private static final float DISTANCE_TEXT_BAR = 20.0f;
    private float barCenterY;
    private float barWidth;
    private float barY;
    private Bubble bubble;
    private int calculatedHieght;
    private float currentValue;
    private GestureDetectorCompat detector;
    private String dict;
    private EditListener editListener;
    private EditText editText;
    private int indicatorRadius;
    private float indicatorX;
    private boolean isEditing;
    private Listener listener;
    private float max;
    private float min;
    boolean moving;
    private float oldValue;
    private RegionTextFormatter regionTextFormatter;
    private ViewGroup scrollParent;
    private Settings settings;
    private List<Step> steps;
    private String textEditing;
    private TextFormatter textFormatter;
    private String textMax;
    private String textMin;
    private TouchView touchView;

    public interface EditListener {
        void onEditEnd(EditText editText);

        void onEditStarted(EditText editText);
    }

    public interface Listener {
        void bubbleClicked(Slidr slidr);

        void valueChanged(Slidr slidr, float f);

        void valueFinishChanged(Slidr slidr, float f);
    }

    public interface RegionTextFormatter {
        String format(int i, float f);
    }

    public interface TextFormatter {
        String format(float f);
    }

    private void drawBubblePath(Canvas canvas, float f, float f2, float f3) {
    }

    void actionUp() {
    }

    public Slidr(Context context) {
        this(context, null);
    }

    public Slidr(Context context, AttributeSet attributeSet) {
        this(context, attributeSet, 0);
    }

    public Slidr(Context context, AttributeSet attributeSet, int i) {
        super(context, attributeSet, i);
        this.moving = false;
        this.max = 1000.0f;
        this.min = 0.0f;
        this.currentValue = 0.0f;
        this.oldValue = Float.MIN_VALUE;
        this.steps = new ArrayList();
        this.bubble = new Bubble();
        this.textFormatter = new EurosTextFormatter();
        this.regionTextFormatter = null;
        this.textMax = "";
        this.textMin = "";
        this.calculatedHieght = 0;
        this.isEditing = false;
        this.textEditing = "";
        this.dict = "lang.dict.shake";
        init(context, attributeSet);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void onClick(MotionEvent motionEvent) {
        if (this.bubble.clicked(motionEvent)) {
            onBubbleClicked();
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void closeEditText() throws NumberFormatException {
        Float fValueOf;
        this.editText.clearFocus();
        ((InputMethodManager) getContext().getSystemService("input_method")).hideSoftInputFromWindow(this.editText.getWindowToken(), 2);
        ((ViewGroup) this.touchView.getParent()).removeView(this.touchView);
        removeView(this.editText);
        this.isEditing = false;
        if (TextUtils.isEmpty(this.textEditing)) {
            this.textEditing = String.valueOf(this.currentValue);
        }
        try {
            fValueOf = Float.valueOf(this.textEditing);
        } catch (Exception e) {
            e.printStackTrace();
            fValueOf = Float.valueOf(this.min);
        }
        ValueAnimator valueAnimatorOfFloat = ValueAnimator.ofFloat(this.currentValue, Float.valueOf(Math.max(Float.valueOf(Math.min(fValueOf.floatValue(), this.max)).floatValue(), this.min)).floatValue());
        valueAnimatorOfFloat.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() { // from class: com.github.florent37.androidslidr.Slidr.1
            @Override // android.animation.ValueAnimator.AnimatorUpdateListener
            public void onAnimationUpdate(ValueAnimator valueAnimator) {
                Slidr.this.setCurrentValue(((Float) valueAnimator.getAnimatedValue()).floatValue());
                Slidr.this.postInvalidate();
            }
        });
        valueAnimatorOfFloat.setInterpolator(new AccelerateInterpolator());
        valueAnimatorOfFloat.start();
        this.editText = null;
        this.touchView = null;
        postInvalidate();
    }

    private ViewGroup getActivityDecorView() {
        return (ViewGroup) ((Activity) getContext()).getWindow().getDecorView();
    }

    private ViewGroup findScrollParent() {
        View view;
        Object parent = getParent();
        while (true) {
            view = (View) parent;
            if (view.getParent() == null || !(view.getParent() instanceof ViewGroup)) {
                return null;
            }
            if ((view instanceof ScrollView) || (view instanceof NestedScrollView) || (view instanceof RecyclerView)) {
                break;
            }
            parent = view.getParent();
        }
        return (ViewGroup) view;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void editBubbleEditPosition() {
        if (this.isEditing) {
            this.editText.setX(Math.min(this.bubble.getX(), getWidth() - this.editText.getWidth()));
            this.editText.setY(this.bubble.getY());
            ViewGroup.LayoutParams layoutParams = this.editText.getLayoutParams();
            layoutParams.width = (int) this.bubble.width;
            layoutParams.height = (int) this.bubble.getHeight();
            this.editText.setLayoutParams(layoutParams);
            this.editText.animate().alpha(1.0f);
        }
    }

    private void onBubbleClicked() {
        if (this.settings.editOnBubbleClick) {
            this.isEditing = true;
            AppCompatEditText appCompatEditText = new AppCompatEditText(getContext()) { // from class: com.github.florent37.androidslidr.Slidr.2
                @Override // android.widget.TextView, android.view.View
                public boolean onKeyPreIme(int i, KeyEvent keyEvent) throws NumberFormatException {
                    if (keyEvent.getKeyCode() == 4) {
                        dispatchKeyEvent(keyEvent);
                        Slidr.this.closeEditText();
                        return false;
                    }
                    return super.onKeyPreIme(i, keyEvent);
                }
            };
            this.editText = appCompatEditText;
            appCompatEditText.setFilters(new InputFilter[]{new InputFilter.LengthFilter(9)});
            this.editText.setFocusable(true);
            this.editText.setFocusableInTouchMode(true);
            this.editText.setSelectAllOnFocus(true);
            this.editText.setSingleLine(true);
            this.editText.setGravity(17);
            this.editText.setInputType(2);
            this.editText.setTextColor(this.settings.paintIndicator.getColor());
            this.editText.setBackgroundDrawable(new ColorDrawable(0));
            this.editText.setPadding(0, 0, 0, 0);
            this.editText.setTextSize(0, dpToPx(this.settings.textSizeBubbleCurrent));
            String strValueOf = String.valueOf((int) this.currentValue);
            this.textEditing = strValueOf;
            this.editText.setText(strValueOf);
            ViewGroup.LayoutParams layoutParams = new ViewGroup.LayoutParams(-2, -2);
            layoutParams.width = (int) this.bubble.width;
            layoutParams.height = (int) this.bubble.getHeight();
            this.editText.setLayoutParams(layoutParams);
            Rect rect = new Rect();
            getGlobalVisibleRect(rect);
            this.touchView = new TouchView(getContext(), rect);
            getActivityDecorView().addView(this.touchView);
            this.editText.postDelayed(new Runnable() { // from class: com.github.florent37.androidslidr.Slidr.3
                @Override // java.lang.Runnable
                public void run() {
                    ((InputMethodManager) Slidr.this.getContext().getSystemService("input_method")).showSoftInput(Slidr.this.editText, 1);
                    Slidr.this.touchView.setCallback(new TouchView.Callback() { // from class: com.github.florent37.androidslidr.Slidr.3.1
                        @Override // com.github.florent37.androidslidr.Slidr.TouchView.Callback
                        public void onClicked() throws NumberFormatException {
                            Slidr.this.closeEditText();
                        }
                    });
                }
            }, 300L);
            addView(this.editText);
            this.editText.getViewTreeObserver().addOnPreDrawListener(new ViewTreeObserver.OnPreDrawListener() { // from class: com.github.florent37.androidslidr.Slidr.4
                @Override // android.view.ViewTreeObserver.OnPreDrawListener
                public boolean onPreDraw() {
                    Slidr.this.editBubbleEditPosition();
                    Slidr.this.editText.getViewTreeObserver().removeOnPreDrawListener(this);
                    return false;
                }
            });
            this.editText.requestFocus();
            this.editText.requestFocusFromTouch();
            editBubbleEditPosition();
            EditListener editListener = this.editListener;
            if (editListener != null) {
                editListener.onEditStarted(this.editText);
            }
            this.editText.setOnKeyListener(new View.OnKeyListener() { // from class: com.github.florent37.androidslidr.Slidr.5
                @Override // android.view.View.OnKeyListener
                public boolean onKey(View view, int i, KeyEvent keyEvent) throws NumberFormatException {
                    if (keyEvent.getAction() != 0 || i != 66) {
                        return false;
                    }
                    Slidr.this.closeEditText();
                    return true;
                }
            });
            this.editText.addTextChangedListener(new TextWatcher() { // from class: com.github.florent37.androidslidr.Slidr.6
                @Override // android.text.TextWatcher
                public void afterTextChanged(Editable editable) {
                }

                @Override // android.text.TextWatcher
                public void beforeTextChanged(CharSequence charSequence, int i, int i2, int i3) {
                }

                @Override // android.text.TextWatcher
                public void onTextChanged(CharSequence charSequence, int i, int i2, int i3) {
                    Slidr slidr = Slidr.this;
                    slidr.textEditing = slidr.editText.getText().toString();
                    Slidr.this.updateBubbleWidth();
                    Slidr.this.invalidate();
                    Slidr.this.editBubbleEditPosition();
                }
            });
            postInvalidate();
        }
        Listener listener = this.listener;
        if (listener != null) {
            listener.bubbleClicked(this);
        }
    }

    @Override // android.view.View
    public boolean onKeyPreIme(int i, KeyEvent keyEvent) throws NumberFormatException {
        if (keyEvent.getKeyCode() == 4) {
            dispatchKeyEvent(keyEvent);
            closeEditText();
            return false;
        }
        return super.onKeyPreIme(i, keyEvent);
    }

    private void init(Context context, AttributeSet attributeSet) {
        setWillNotDraw(false);
        this.detector = new GestureDetectorCompat(context, new GestureDetector.SimpleOnGestureListener() { // from class: com.github.florent37.androidslidr.Slidr.7
            @Override // android.view.GestureDetector.SimpleOnGestureListener, android.view.GestureDetector.OnDoubleTapListener
            public boolean onSingleTapConfirmed(MotionEvent motionEvent) {
                Slidr.this.onClick(motionEvent);
                return super.onSingleTapConfirmed(motionEvent);
            }

            @Override // android.view.GestureDetector.SimpleOnGestureListener, android.view.GestureDetector.OnContextClickListener
            public boolean onContextClick(MotionEvent motionEvent) {
                return super.onContextClick(motionEvent);
            }
        });
        Settings settings = new Settings(this);
        this.settings = settings;
        settings.init(context, attributeSet);
    }

    public void setListener(Listener listener) {
        this.listener = listener;
    }

    private float dpToPx(int i) {
        return i * getResources().getDisplayMetrics().density;
    }

    private float pxToDp(int i) {
        return i / getResources().getDisplayMetrics().density;
    }

    public float getMax() {
        return this.max;
    }

    public void setMax(float f) {
        this.max = f;
        updateValues();
        update();
    }

    public void setMin(float f) {
        this.min = f;
        updateValues();
        update();
    }

    public float getCurrentValue() {
        return this.currentValue;
    }

    public void setCurrentValue(float f) {
        float f2 = this.max;
        if (f > f2) {
            f = f2;
        }
        float f3 = this.min;
        if (f < f3) {
            f = f3;
        }
        this.currentValue = f;
        updateValues();
        update();
    }

    public void setEditListener(EditListener editListener) {
        this.editListener = editListener;
    }

    public void addStep(List<Step> list) {
        this.steps.addAll(list);
        Collections.sort(list);
        update();
    }

    public void addStep(Step step) {
        this.steps.add(step);
        Collections.sort(this.steps);
        update();
    }

    public void clearSteps() {
        this.steps.clear();
        update();
    }

    @Override // android.view.View
    public boolean onTouchEvent(MotionEvent motionEvent) {
        return handleTouch(motionEvent);
    }

    /* JADX WARN: Removed duplicated region for block: B:18:0x0028  */
    /* JADX WARN: Removed duplicated region for block: B:35:0x005d  */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct code enable 'Show inconsistent code' option in preferences
    */
    boolean handleTouch(android.view.MotionEvent r5) {
        /*
            r4 = this;
            boolean r0 = r4.isEditing
            r1 = 0
            if (r0 == 0) goto L6
            return r1
        L6:
            android.view.ViewGroup r0 = r4.scrollParent
            if (r0 != 0) goto L10
            android.view.ViewGroup r0 = r4.findScrollParent()
            r4.scrollParent = r0
        L10:
            androidx.core.view.GestureDetectorCompat r0 = r4.detector
            boolean r0 = r0.onTouchEvent(r5)
            r2 = 1
            if (r0 != 0) goto L7b
            int r0 = androidx.core.view.MotionEventCompat.getActionMasked(r5)
            if (r0 == 0) goto L3e
            if (r0 == r2) goto L28
            r3 = 2
            if (r0 == r3) goto L59
            r5 = 3
            if (r0 == r5) goto L28
            goto L7b
        L28:
            android.view.ViewGroup r5 = r4.scrollParent
            if (r5 == 0) goto L2f
            r5.requestDisallowInterceptTouchEvent(r1)
        L2f:
            r4.actionUp()
            r4.moving = r1
            com.github.florent37.androidslidr.Slidr$Listener r5 = r4.listener
            if (r5 == 0) goto L7b
            float r0 = r4.currentValue
            r5.valueFinishChanged(r4, r0)
            goto L7b
        L3e:
            android.view.ViewGroup r0 = r4.scrollParent
            if (r0 == 0) goto L45
            r0.requestDisallowInterceptTouchEvent(r2)
        L45:
            float r0 = r5.getY()
            float r1 = r4.barY
            int r3 = (r0 > r1 ? 1 : (r0 == r1 ? 0 : -1))
            if (r3 <= 0) goto L7b
            float r3 = r4.barWidth
            float r1 = r1 + r3
            int r0 = (r0 > r1 ? 1 : (r0 == r1 ? 0 : -1))
            if (r0 < 0) goto L57
            goto L7b
        L57:
            r4.moving = r2
        L59:
            boolean r0 = r4.moving
            if (r0 == 0) goto L7b
            float r5 = r5.getX()
            com.github.florent37.androidslidr.Slidr$Settings r0 = r4.settings
            float r0 = com.github.florent37.androidslidr.Slidr.Settings.access$1300(r0)
            float r5 = r5 - r0
            r0 = 0
            int r1 = (r5 > r0 ? 1 : (r5 == r0 ? 0 : -1))
            if (r1 >= 0) goto L6e
            r5 = r0
        L6e:
            float r0 = r4.barWidth
            int r1 = (r5 > r0 ? 1 : (r5 == r0 ? 0 : -1))
            if (r1 <= 0) goto L75
            r5 = r0
        L75:
            r4.indicatorX = r5
            r4.update()
        L7b:
            return r2
        */
        throw new UnsupportedOperationException("Method not decompiled: com.github.florent37.androidslidr.Slidr.handleTouch(android.view.MotionEvent):boolean");
    }

    public void update() {
        float f = this.barWidth;
        if (f > 0.0f) {
            float f2 = this.indicatorX / f;
            float f3 = this.max;
            float f4 = this.min;
            float f5 = (f2 * (f3 - f4)) + f4;
            this.currentValue = f5;
            Listener listener = this.listener;
            if (listener != null && this.oldValue != f5) {
                this.oldValue = f5;
                listener.valueChanged(this, f5);
            }
            updateBubbleWidth();
            editBubbleEditPosition();
        }
        postInvalidate();
    }

    @Override // android.view.View
    protected void onSizeChanged(int i, int i2, int i3, int i4) {
        super.onSizeChanged(i, i2, i3, i4);
        updateValues();
    }

    @Override // android.widget.FrameLayout, android.view.View
    protected void onMeasure(int i, int i2) {
        updateValues();
        super.onMeasure(i, View.MeasureSpec.makeMeasureSpec(this.calculatedHieght, 1073741824));
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void updateBubbleWidth() {
        this.bubble.width = calculateBubbleTextWidth() + 70.0f;
        Bubble bubble = this.bubble;
        bubble.width = Math.max(150.0f, bubble.width);
    }

    private boolean isRegions() {
        return this.settings.modeRegion || this.steps.isEmpty();
    }

    private void updateValues() {
        float f = this.currentValue;
        float f2 = this.min;
        if (f < f2) {
            this.currentValue = f2;
        }
        Settings settings = this.settings;
        settings.paddingCorners = settings.barHeight;
        this.barWidth = getWidth() - (this.settings.paddingCorners * 2.0f);
        if (this.settings.drawBubble) {
            updateBubbleWidth();
        } else {
            this.bubble.height = 0.0f;
        }
        this.barY = 0.0f;
        if (this.settings.drawTextOnTop) {
            this.barY += 20.0f;
            if (isRegions()) {
                this.barY += Math.max(Math.max(0.0f, calculateTextMultilineHeight(formatRegionValue(0, 0.0f), this.settings.paintTextTop)), calculateTextMultilineHeight(formatRegionValue(1, 0.0f), this.settings.paintTextTop)) + 3.0f;
            } else {
                Iterator<Step> it = this.steps.iterator();
                float fMax = 0.0f;
                while (it.hasNext()) {
                    fMax = Math.max(fMax, calculateTextMultilineHeight(formatValue(it.next().value), this.settings.paintTextBottom));
                }
                this.barY += fMax;
            }
        } else if (this.settings.drawBubble) {
            this.barY -= 13.333333f;
        }
        float f3 = this.barY + this.bubble.height;
        this.barY = f3;
        this.barCenterY = f3 + (this.settings.barHeight / 2.0f);
        if (this.settings.indicatorInside) {
            this.indicatorRadius = (int) (this.settings.barHeight * 0.5f);
        } else {
            this.indicatorRadius = (int) (this.settings.barHeight * 0.9f);
        }
        for (Step step : this.steps) {
            step.xStart = (step.value / (this.max - this.min)) * this.barWidth;
        }
        float f4 = this.currentValue;
        float f5 = this.min;
        this.indicatorX = ((f4 - f5) / (this.max - f5)) * this.barWidth;
        this.calculatedHieght = (int) (this.barCenterY + this.indicatorRadius);
        float fMax2 = TextUtils.isEmpty(this.textMax) ? 0.0f : Math.max(calculateTextMultilineHeight(this.textMax, this.settings.paintTextBottom), calculateTextMultilineHeight(this.textMin, this.settings.paintTextBottom));
        Iterator<Step> it2 = this.steps.iterator();
        while (it2.hasNext()) {
            fMax2 = Math.max(fMax2, calculateTextMultilineHeight(it2.next().name, this.settings.paintTextBottom));
        }
        this.calculatedHieght = ((int) (this.calculatedHieght + fMax2)) + 10;
    }

    private Step findStepBeforeCustor() {
        int size = this.steps.size() - 1;
        if (size < 0) {
            return null;
        }
        Step step = this.steps.get(size);
        if (this.currentValue - this.min >= step.value) {
            return step;
        }
        return null;
    }

    private Step findStepOfCustor() {
        if (this.steps.size() <= 0) {
            return null;
        }
        Step step = this.steps.get(0);
        if (this.currentValue - this.min <= step.value) {
            return step;
        }
        return null;
    }

    public void setTextMax(String str) {
        this.textMax = str;
        postInvalidate();
    }

    public void setTextMin(String str) {
        this.textMin = str;
        postInvalidate();
    }

    @Override // android.view.View
    protected void onDraw(Canvas canvas) {
        float f;
        super.onDraw(canvas);
        canvas.save();
        float f2 = this.settings.paddingCorners;
        float f3 = this.settings.paddingCorners;
        if (isRegions()) {
            if (this.steps.isEmpty()) {
                this.settings.paintIndicator.setColor(this.settings.regionColorLeft);
                this.settings.paintBubble.setColor(this.settings.regionColorLeft);
            } else {
                this.settings.paintIndicator.setColor(this.settings.regionColorRight);
                this.settings.paintBubble.setColor(this.settings.regionColorRight);
            }
        } else {
            Step stepFindStepOfCustor = findStepOfCustor();
            if (stepFindStepOfCustor != null) {
                this.settings.paintIndicator.setColor(stepFindStepOfCustor.colorBefore);
                this.settings.paintBubble.setColor(stepFindStepOfCustor.colorBefore);
            } else if (this.settings.step_colorizeAfterLast) {
                Step stepFindStepBeforeCustor = findStepBeforeCustor();
                if (stepFindStepBeforeCustor != null) {
                    this.settings.paintIndicator.setColor(stepFindStepBeforeCustor.colorAfter);
                    this.settings.paintBubble.setColor(stepFindStepBeforeCustor.colorAfter);
                }
            } else {
                this.settings.paintIndicator.setColor(this.settings.colorBackground);
                this.settings.paintBubble.setColor(this.settings.colorBackground);
            }
        }
        float f4 = this.settings.barHeight / 2.0f;
        float f5 = this.indicatorX + f2;
        float width = getWidth() - f3;
        if (!isRegions() || this.steps.isEmpty()) {
            this.settings.paintBar.setColor(this.settings.colorBackground);
        } else {
            this.settings.paintBar.setColor(this.settings.regionColorRight);
        }
        int color = this.settings.paintIndicator.getColor();
        float f6 = f4 * 2.0f;
        canvas.drawCircle(f2, this.barCenterY, f6, this.settings.paintBar);
        canvas.drawCircle(width, this.barCenterY, f6, this.settings.paintBar);
        float f7 = this.barY;
        canvas.drawRect(f2, f7, width, f7 + this.settings.barHeight, this.settings.paintBar);
        if (!isRegions()) {
            float f8 = f2;
            boolean z = true;
            for (Step step : this.steps) {
                this.settings.paintBar.setColor(step.colorBefore);
                if (z) {
                    canvas.drawCircle(f2, this.barCenterY, f4, this.settings.paintBar);
                }
                float f9 = step.xStart + f2;
                if (!this.settings.step_colorizeOnlyBeforeIndicator) {
                    float f10 = this.barY;
                    f = f9;
                    canvas.drawRect(f8, f10, f9, f10 + this.settings.barHeight, this.settings.paintBar);
                } else {
                    f = f9;
                    canvas.drawRect(f8, this.barY, Math.min(f, f5), this.settings.barHeight + this.barY, this.settings.paintBar);
                }
                z = false;
                f8 = f;
            }
            if (this.settings.step_colorizeAfterLast) {
                int size = this.steps.size() - 1;
                while (true) {
                    if (size < 0) {
                        break;
                    }
                    Step step2 = this.steps.get(size);
                    if (this.currentValue - this.min > step2.value) {
                        this.settings.paintBar.setColor(step2.colorAfter);
                        float f11 = step2.xStart + f2;
                        float f12 = this.barY;
                        canvas.drawRect(f11, f12, f5, f12 + this.settings.barHeight, this.settings.paintBar);
                        break;
                    }
                    size--;
                }
            }
        } else {
            this.settings.paintBar.setColor(this.settings.regionColorLeft);
            canvas.drawCircle(f2, this.barCenterY, f4, this.settings.paintBar);
            float f13 = this.barY;
            canvas.drawRect(f2, f13, f5, f13 + this.settings.barHeight, this.settings.paintBar);
        }
        this.settings.paintIndicator.setColor(-1);
        float f14 = f4 * 1.5f;
        canvas.drawCircle(f2, this.barCenterY, f14, this.settings.paintIndicator);
        canvas.drawCircle(width, this.barCenterY, f14, this.settings.paintIndicator);
        this.settings.paintIndicator.setColor(color);
        if (this.settings.drawTextOnTop && isRegions()) {
            boolean unused = this.settings.regions_centerText;
            if (this.settings.regions_textFollowRegionColor) {
                this.settings.paintTextTop.setColor(this.settings.regionColorLeft);
            }
            boolean unused2 = this.settings.regions_centerText;
        }
        int color2 = this.settings.paintIndicator.getColor();
        canvas.drawCircle(f5, this.barCenterY, this.indicatorRadius, this.settings.paintIndicator);
        this.settings.paintIndicator.setColor(-1);
        canvas.drawCircle(f5, this.barCenterY, this.indicatorRadius * 0.85f, this.settings.paintIndicator);
        this.settings.paintIndicator.setColor(color2);
        if (this.settings.drawBubble) {
            Bubble bubble = this.bubble;
            bubble.x = f5 - (bubble.width / 2.0f);
            this.bubble.y = 0.0f;
            float width2 = f5 > ((float) canvas.getWidth()) - (this.bubble.width / 2.0f) ? canvas.getWidth() - (this.bubble.width / 2.0f) : f5 - (this.bubble.width / 2.0f) < 0.0f ? this.bubble.width / 2.0f : f5;
            drawBubble(canvas, width2, (f5 + width2) / 2.0f, 0.0f);
        }
        canvas.restore();
    }

    private String formatValue(float f) {
        return this.textFormatter.format(f);
    }

    private String formatRegionValue(int i, float f) {
        RegionTextFormatter regionTextFormatter = this.regionTextFormatter;
        if (regionTextFormatter != null) {
            return regionTextFormatter.format(i, f);
        }
        return formatValue(f);
    }

    private void drawText(Canvas canvas, String str, float f, float f2, TextPaint textPaint, Layout.Alignment alignment) {
        canvas.save();
        canvas.translate(f, f2);
        new StaticLayout(str, textPaint, (int) textPaint.measureText(str), alignment, 1.0f, 0.0f, false).draw(canvas);
        canvas.restore();
    }

    private void drawMultilineText(Canvas canvas, String str, float f, float f2, TextPaint textPaint, Layout.Alignment alignment) {
        float textSize = textPaint.getTextSize();
        float f3 = f2;
        for (String str2 : str.split("\n")) {
            canvas.save();
            float fMeasureText = (int) textPaint.measureText(str2.toString());
            float width = alignment == Layout.Alignment.ALIGN_CENTER ? f - (fMeasureText / 2.0f) : f;
            if (width < 0.0f) {
                width = 0.0f;
            }
            if (width + fMeasureText > canvas.getWidth()) {
                width = (canvas.getWidth() - fMeasureText) - this.settings.paddingCorners;
            }
            canvas.translate(width, f3);
            new StaticLayout(str2, textPaint, (int) fMeasureText, alignment, 1.0f, 0.0f, false).draw(canvas);
            f3 += textSize;
            canvas.restore();
        }
    }

    /* JADX WARN: Removed duplicated region for block: B:13:0x003b  */
    /* JADX WARN: Removed duplicated region for block: B:16:0x0047  */
    /* JADX WARN: Removed duplicated region for block: B:17:0x004f  */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct code enable 'Show inconsistent code' option in preferences
    */
    private void drawIndicatorsTextAbove(android.graphics.Canvas r9, java.lang.String r10, android.text.TextPaint r11, float r12, float r13, android.text.Layout.Alignment r14) {
        /*
            r8 = this;
            float r0 = r8.calculateTextMultilineHeight(r10, r11)
            float r5 = r13 - r0
            float r13 = r11.measureText(r10)
            int r13 = (int) r13
            int r0 = r8.getWidth()
            float r0 = (float) r0
            com.github.florent37.androidslidr.Slidr$Settings r1 = r8.settings
            float r1 = com.github.florent37.androidslidr.Slidr.Settings.access$1300(r1)
            float r0 = r0 - r1
            int r0 = (r12 > r0 ? 1 : (r12 == r0 ? 0 : -1))
            r1 = 1073741824(0x40000000, float:2.0)
            r2 = 0
            if (r0 < 0) goto L2d
            int r12 = r8.getWidth()
            int r12 = r12 - r13
            float r12 = (float) r12
            com.github.florent37.androidslidr.Slidr$Settings r0 = r8.settings
            float r0 = com.github.florent37.androidslidr.Slidr.Settings.access$1300(r0)
        L2a:
            float r0 = r0 / r1
            float r12 = r12 - r0
            goto L36
        L2d:
            int r0 = (r12 > r2 ? 1 : (r12 == r2 ? 0 : -1))
            if (r0 > 0) goto L34
            float r12 = (float) r13
            float r12 = r12 / r1
            goto L36
        L34:
            float r0 = (float) r13
            goto L2a
        L36:
            int r0 = (r12 > r2 ? 1 : (r12 == r2 ? 0 : -1))
            if (r0 >= 0) goto L3b
            goto L3c
        L3b:
            r2 = r12
        L3c:
            float r12 = (float) r13
            float r12 = r12 + r2
            int r0 = r8.getWidth()
            float r0 = (float) r0
            int r12 = (r12 > r0 ? 1 : (r12 == r0 ? 0 : -1))
            if (r12 <= 0) goto L4f
            int r12 = r8.getWidth()
            int r12 = r12 - r13
            float r12 = (float) r12
            r4 = r12
            goto L50
        L4f:
            r4 = r2
        L50:
            r1 = r8
            r2 = r9
            r3 = r10
            r6 = r11
            r7 = r14
            r1.drawText(r2, r3, r4, r5, r6, r7)
            return
        */
        throw new UnsupportedOperationException("Method not decompiled: com.github.florent37.androidslidr.Slidr.drawIndicatorsTextAbove(android.graphics.Canvas, java.lang.String, android.text.TextPaint, float, float, android.text.Layout$Alignment):void");
    }

    private float calculateTextMultilineHeight(String str, TextPaint textPaint) {
        return str.split("\n").length * textPaint.getTextSize();
    }

    private float calculateBubbleTextWidth() {
        String value = formatValue(getCurrentValue());
        if (this.isEditing) {
            value = this.textEditing;
        }
        return this.settings.paintBubbleTextCurrent.measureText(value);
    }

    private void drawBubble(Canvas canvas, float f, float f2, float f3) {
        float unused = this.bubble.width;
        float f4 = this.bubble.height;
        canvas.save();
        if (!this.isEditing) {
            canvas.translate(f, f4 / 2.0f);
            drawText(canvas, formatValue(getCurrentValue()), (-calculateBubbleTextWidth()) / 2.0f, this.settings.barHeight / 2.0f, this.settings.paintBubbleTextCurrent, Layout.Alignment.ALIGN_CENTER);
        }
        canvas.restore();
    }

    public void setTextFormatter(TextFormatter textFormatter) {
        this.textFormatter = textFormatter;
        update();
    }

    public void setRegionTextFormatter(RegionTextFormatter regionTextFormatter) {
        this.regionTextFormatter = regionTextFormatter;
        update();
    }

    public static class Step implements Comparable<Step> {
        private int colorAfter;
        private int colorBefore;
        private String name;
        private float value;
        private float xStart;

        public Step(String str, float f, int i) {
            this.colorAfter = Color.parseColor("#ed5564");
            this.name = str;
            this.value = f;
            this.colorBefore = i;
        }

        public Step(String str, float f, int i, int i2) {
            this(str, f, i);
            this.colorAfter = i2;
        }

        @Override // java.lang.Comparable
        public int compareTo(Step step) {
            return Float.compare(this.value, step.value);
        }
    }

    public static class Settings {
        private float paddingCorners;
        private Paint paintBar;
        private Paint paintBubble;
        private TextPaint paintBubbleTextCurrent;
        private Paint paintIndicator;
        private Paint paintStep;
        private TextPaint paintTextBottom;
        private TextPaint paintTextTop;
        private Slidr slidr;
        private int colorBackground = Color.parseColor("#2e333d");
        private int colorStoppover = ViewCompat.MEASURED_STATE_MASK;
        private int textColor = Color.parseColor("#ffa500");
        private int textTopSize = 28;
        private int textBottomSize = 30;
        private int textSizeBubbleCurrent = 28;
        private float barHeight = 80.0f;
        private boolean step_colorizeAfterLast = false;
        private boolean step_drawLines = true;
        private boolean step_colorizeOnlyBeforeIndicator = true;
        private boolean drawTextOnTop = true;
        private boolean drawTextOnBottom = true;
        private boolean drawBubble = true;
        private boolean modeRegion = false;
        private boolean indicatorInside = false;
        private boolean regions_textFollowRegionColor = false;
        private boolean regions_centerText = true;
        private int regionColorLeft = Color.parseColor("#447ad1");
        private int regionColorRight = Color.parseColor("#2e333d");
        private boolean editOnBubbleClick = true;
        private int bubbleColorEditing = Color.parseColor("#c2c2ca");

        public Settings(Slidr slidr) {
            this.slidr = slidr;
            Paint paint = new Paint();
            this.paintIndicator = paint;
            paint.setAntiAlias(true);
            this.paintIndicator.setStrokeWidth(2.0f);
            Paint paint2 = new Paint();
            this.paintBar = paint2;
            paint2.setAntiAlias(true);
            this.paintBar.setStrokeWidth(2.0f);
            this.paintBar.setColor(this.colorBackground);
            Paint paint3 = new Paint();
            this.paintStep = paint3;
            paint3.setAntiAlias(true);
            this.paintStep.setStrokeWidth(5.0f);
            this.paintStep.setColor(this.colorStoppover);
            TextPaint textPaint = new TextPaint();
            this.paintTextTop = textPaint;
            textPaint.setAntiAlias(true);
            this.paintTextTop.setStyle(Paint.Style.FILL);
            this.paintTextTop.setColor(this.textColor);
            this.paintTextTop.setTextSize(this.textTopSize);
            TextPaint textPaint2 = new TextPaint();
            this.paintTextBottom = textPaint2;
            textPaint2.setAntiAlias(true);
            this.paintTextBottom.setStyle(Paint.Style.FILL);
            this.paintTextBottom.setColor(this.textColor);
            this.paintTextBottom.setTextSize(this.textBottomSize);
            TextPaint textPaint3 = new TextPaint();
            this.paintBubbleTextCurrent = textPaint3;
            textPaint3.setAntiAlias(true);
            this.paintBubbleTextCurrent.setStyle(Paint.Style.FILL);
            this.paintBubbleTextCurrent.setColor(Color.parseColor("#447ad1"));
            this.paintBubbleTextCurrent.setStrokeWidth(2.0f);
            this.paintBubbleTextCurrent.setTextSize(dpToPx(this.textSizeBubbleCurrent));
            Paint paint4 = new Paint();
            this.paintBubble = paint4;
            paint4.setAntiAlias(true);
            this.paintBubble.setStrokeWidth(3.0f);
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void init(Context context, AttributeSet attributeSet) {
            if (attributeSet != null) {
                TypedArray typedArrayObtainStyledAttributes = context.obtainStyledAttributes(attributeSet, R.styleable.Slidr);
                setColorBackground(typedArrayObtainStyledAttributes.getColor(0, this.colorBackground));
                this.step_colorizeAfterLast = typedArrayObtainStyledAttributes.getBoolean(10, this.step_colorizeAfterLast);
                this.step_drawLines = typedArrayObtainStyledAttributes.getBoolean(12, this.step_drawLines);
                this.step_colorizeOnlyBeforeIndicator = typedArrayObtainStyledAttributes.getBoolean(11, this.step_colorizeOnlyBeforeIndicator);
                this.drawTextOnTop = typedArrayObtainStyledAttributes.getBoolean(16, this.drawTextOnTop);
                setTextTopSize(typedArrayObtainStyledAttributes.getDimensionPixelSize(15, (int) dpToPx(this.textTopSize)));
                this.drawTextOnBottom = typedArrayObtainStyledAttributes.getBoolean(14, this.drawTextOnBottom);
                setTextBottomSize(typedArrayObtainStyledAttributes.getDimensionPixelSize(13, (int) dpToPx(this.textBottomSize)));
                this.barHeight = typedArrayObtainStyledAttributes.getDimensionPixelOffset(1, (int) this.barHeight);
                this.drawBubble = typedArrayObtainStyledAttributes.getBoolean(2, this.drawBubble);
                this.modeRegion = typedArrayObtainStyledAttributes.getBoolean(7, this.modeRegion);
                this.regionColorLeft = typedArrayObtainStyledAttributes.getColor(5, this.regionColorLeft);
                this.regionColorRight = typedArrayObtainStyledAttributes.getColor(6, this.regionColorRight);
                this.indicatorInside = typedArrayObtainStyledAttributes.getBoolean(4, this.indicatorInside);
                this.regions_textFollowRegionColor = typedArrayObtainStyledAttributes.getBoolean(9, this.regions_textFollowRegionColor);
                this.regions_centerText = typedArrayObtainStyledAttributes.getBoolean(8, this.regions_centerText);
                this.editOnBubbleClick = typedArrayObtainStyledAttributes.getBoolean(3, this.editOnBubbleClick);
                typedArrayObtainStyledAttributes.recycle();
            }
        }

        public void setStep_colorizeAfterLast(boolean z) {
            this.step_colorizeAfterLast = z;
            this.slidr.update();
        }

        public void setDrawTextOnTop(boolean z) {
            this.drawTextOnTop = z;
            this.slidr.update();
        }

        public void setDrawTextOnBottom(boolean z) {
            this.drawTextOnBottom = z;
            this.slidr.update();
        }

        public void setDrawBubble(boolean z) {
            this.drawBubble = z;
            this.slidr.update();
        }

        public void setModeRegion(boolean z) {
            this.modeRegion = z;
            this.slidr.update();
        }

        public void setRegionColorLeft(int i) {
            this.regionColorLeft = i;
            this.slidr.update();
        }

        public void setRegionColorRight(int i) {
            this.regionColorRight = i;
            this.slidr.update();
        }

        public void setColorBackground(int i) {
            this.colorBackground = i;
            this.slidr.update();
        }

        public void setTextTopSize(int i) {
            this.textTopSize = i;
            this.paintTextTop.setTextSize(i);
            this.slidr.update();
        }

        public void setTextBottomSize(int i) {
            this.textBottomSize = i;
            this.paintTextBottom.setTextSize(i);
            this.slidr.update();
        }

        private float dpToPx(int i) {
            return i * this.slidr.getResources().getDisplayMetrics().density;
        }
    }

    private static class TouchView extends FrameLayout {
        private Callback callback;
        private final Rect viewRect;

        public interface Callback {
            void onClicked();
        }

        public TouchView(Context context, Rect rect) {
            super(context);
            this.viewRect = rect;
            setBackgroundColor(0);
        }

        public void setCallback(Callback callback) {
            this.callback = callback;
        }

        @Override // android.view.View
        public boolean onTouchEvent(MotionEvent motionEvent) {
            Callback callback;
            float x = motionEvent.getX();
            float y = motionEvent.getY();
            if (x >= this.viewRect.left && x <= this.viewRect.right && y >= this.viewRect.top && y <= this.viewRect.bottom) {
                return false;
            }
            if (motionEvent.getAction() == 1 && (callback = this.callback) != null) {
                callback.onClicked();
            }
            return true;
        }
    }

    private class Bubble {
        private float height;
        private float width;
        private float x;
        private float y;

        private Bubble() {
        }

        public boolean clicked(MotionEvent motionEvent) {
            return motionEvent.getX() >= this.x && motionEvent.getX() <= this.x + this.width && motionEvent.getY() >= this.y && motionEvent.getY() < this.y + this.height;
        }

        public float getHeight() {
            return this.height - 20.0f;
        }

        public float getX() {
            return Math.max(this.x, 0.0f);
        }

        public float getY() {
            return Math.max(this.y, 0.0f);
        }
    }

    public class EurosTextFormatter implements TextFormatter {
        public EurosTextFormatter() {
        }

        @Override // com.github.florent37.androidslidr.Slidr.TextFormatter
        public String format(float f) {
            return String.format(TimeModel.NUMBER_FORMAT, Integer.valueOf((int) f));
        }
    }
}
