package com.github.gzuliyujiang.calendarpicker.core;

import android.content.Context;
import android.util.AttributeSet;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.core.graphics.ColorUtils;

/* loaded from: classes.dex */
public final class DayView extends LinearLayout {
    private DayEntity entity;
    private TextView tvDay;
    private TextView tvDesc;

    public DayView(Context context) {
        super(context);
        initialize(context);
    }

    public DayView(Context context, AttributeSet attrs) {
        super(context, attrs);
        initialize(context);
    }

    public DayView(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        initialize(context);
    }

    public DayView(Context context, AttributeSet attrs, int defStyleAttr, int defStyleRes) {
        super(context, attrs, defStyleAttr, defStyleRes);
        initialize(context);
    }

    private void initialize(Context context) {
        setOrientation(1);
        setLayoutParams(new ViewGroup.LayoutParams(-1, -2));
        int i = (int) (getResources().getDisplayMetrics().density * 3.0f);
        setPadding(0, i, 0, i);
        TextView textView = new TextView(context);
        this.tvDay = textView;
        textView.setGravity(17);
        this.tvDay.setTextSize(15.0f);
        addView(this.tvDay, new ViewGroup.LayoutParams(-1, -2));
        TextView textView2 = new TextView(context);
        this.tvDesc = textView2;
        textView2.setGravity(17);
        this.tvDesc.setTextSize(12.0f);
        addView(this.tvDesc, new ViewGroup.LayoutParams(-1, -2));
    }

    public void setValue(DayEntity entity, ColorScheme scheme) {
        if (getValue() != null) {
            getValue().recycle();
        }
        this.entity = entity;
        this.tvDay.setText(entity.value());
        setTextStatusColor(this.tvDay, entity.valueStatus(), scheme);
        this.tvDesc.setText(entity.desc());
        setTextStatusColor(this.tvDesc, entity.descStatus(), scheme);
        setBackgroundStatus(entity, scheme);
    }

    public DayEntity getValue() {
        return this.entity;
    }

    private void setTextStatusColor(TextView tv, int status, ColorScheme scheme) {
        switch (status) {
            case 0:
                tv.setTextColor(scheme.dayNormalTextColor());
                break;
            case 1:
                tv.setTextColor(scheme.dayInvalidTextColor());
                break;
            case 2:
            case 3:
            case 4:
            case 5:
                tv.setTextColor(scheme.daySelectTextColor());
                break;
            case 6:
                tv.setTextColor(scheme.dayStressTextColor());
                break;
        }
    }

    private void setBackgroundStatus(DayEntity entity, ColorScheme scheme) {
        switch (entity.status()) {
            case 0:
            case 6:
                setBackgroundColor(scheme.dayNormalBackgroundColor());
                setEnabled(true);
                break;
            case 1:
                this.tvDay.setTextColor(scheme.dayInvalidTextColor());
                setBackgroundColor(scheme.dayInvalidBackgroundColor());
                setEnabled(false);
                break;
            case 2:
                setBackgroundColor(ColorUtils.setAlphaComponent(scheme.daySelectBackgroundColor(), 200));
                setEnabled(true);
                break;
            case 3:
            case 4:
            case 5:
                this.tvDay.setTextColor(scheme.daySelectTextColor());
                this.tvDesc.setTextColor(scheme.daySelectTextColor());
                this.tvDesc.setText(entity.note());
                setBackgroundColor(scheme.daySelectBackgroundColor());
                break;
        }
    }
}
