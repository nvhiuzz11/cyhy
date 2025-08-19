package com.github.gzuliyujiang.calendarpicker.core;

import android.content.Context;
import android.util.AttributeSet;
import android.view.View;
import android.view.ViewGroup;

/* loaded from: classes.dex */
public class MonthView extends ViewGroup {
    private int childHeight;
    private int childWidth;
    private ColorScheme colorScheme;
    private final DayView[] dayViews;
    private int dividerHeight;
    private DividerLayoutControl dividerLayoutControl;
    private final View[] dividerViews;
    private int isTodayOfMonth;
    private MonthEntity monthEntity;
    private int offset;
    private OnDateClickListener onDayInMonthClickListener;
    private int position;

    public MonthView(Context context) {
        super(context);
        this.colorScheme = new ColorScheme();
        this.dayViews = new DayView[MonthEntity.MAX_DAYS_OF_MONTH];
        this.dividerViews = new View[MonthEntity.MAX_HORIZONTAL_LINES];
        this.isTodayOfMonth = -1;
        this.position = 0;
        this.offset = 0;
        this.childWidth = 0;
        this.childHeight = 0;
        initialize(context);
    }

    public MonthView(Context context, AttributeSet attrs) {
        super(context, attrs);
        this.colorScheme = new ColorScheme();
        this.dayViews = new DayView[MonthEntity.MAX_DAYS_OF_MONTH];
        this.dividerViews = new View[MonthEntity.MAX_HORIZONTAL_LINES];
        this.isTodayOfMonth = -1;
        this.position = 0;
        this.offset = 0;
        this.childWidth = 0;
        this.childHeight = 0;
        initialize(context);
    }

    public MonthView(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        this.colorScheme = new ColorScheme();
        this.dayViews = new DayView[MonthEntity.MAX_DAYS_OF_MONTH];
        this.dividerViews = new View[MonthEntity.MAX_HORIZONTAL_LINES];
        this.isTodayOfMonth = -1;
        this.position = 0;
        this.offset = 0;
        this.childWidth = 0;
        this.childHeight = 0;
        initialize(context);
    }

    public MonthView(Context context, AttributeSet attrs, int defStyleAttr, int defStyleRes) {
        super(context, attrs, defStyleAttr, defStyleRes);
        this.colorScheme = new ColorScheme();
        this.dayViews = new DayView[MonthEntity.MAX_DAYS_OF_MONTH];
        this.dividerViews = new View[MonthEntity.MAX_HORIZONTAL_LINES];
        this.isTodayOfMonth = -1;
        this.position = 0;
        this.offset = 0;
        this.childWidth = 0;
        this.childHeight = 0;
        initialize(context);
    }

    private void initialize(Context context) {
        int length = this.dayViews.length;
        for (int i = 0; i < length; i++) {
            this.dayViews[i] = new DayView(context);
            addView(this.dayViews[i]);
        }
        this.dividerHeight = (int) (getResources().getDisplayMetrics().density * 0.5f);
        int length2 = this.dividerViews.length;
        for (int i2 = 0; i2 < length2; i2++) {
            View view = new View(getContext());
            addView(view);
            this.dividerViews[i2] = view;
        }
        this.dividerLayoutControl = new DividerLayoutControl(this.dividerViews);
    }

    @Override // android.view.View
    protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
        if (getValue() == null) {
            return;
        }
        int size = View.MeasureSpec.getSize(widthMeasureSpec);
        this.dayViews[0].measure(widthMeasureSpec, heightMeasureSpec);
        int i = this.position + this.offset;
        int i2 = (i / MonthEntity.WEEK_DAYS) + (i % MonthEntity.WEEK_DAYS != 0 ? 1 : 0);
        setMeasuredDimension(size, (this.dayViews[0].getMeasuredHeight() * i2) + 0 + (i2 * this.dividerHeight));
        this.childWidth = size / MonthEntity.WEEK_DAYS;
        this.childHeight = this.dayViews[0].getMeasuredHeight();
        int iMakeMeasureSpec = View.MeasureSpec.makeMeasureSpec(this.childWidth, 1073741824);
        int iMakeMeasureSpec2 = View.MeasureSpec.makeMeasureSpec(this.childHeight, 1073741824);
        for (DayView dayView : this.dayViews) {
            dayView.measure(iMakeMeasureSpec, iMakeMeasureSpec2);
        }
        for (View view : this.dividerViews) {
            view.measure(widthMeasureSpec, View.MeasureSpec.makeMeasureSpec(this.dividerHeight, 1073741824));
        }
    }

    @Override // android.view.ViewGroup, android.view.View
    protected void onLayout(boolean b, int left, int top, int right, int bottom) {
        DayEntity dayEntityObtain;
        if (getValue() == null) {
            return;
        }
        int i = 0;
        for (int i2 = 0; i2 < this.position; i2++) {
            i += this.childWidth;
        }
        int i3 = this.childHeight + 0;
        NumInterval numIntervalDaysInterval = DateUtils.daysInterval(this.monthEntity.date(), this.monthEntity.valid());
        NumInterval numIntervalDaysInterval2 = this.monthEntity.select().bothNoNull() ? DateUtils.daysInterval(this.monthEntity.date(), this.monthEntity.select()) : null;
        int i4 = this.position + 1;
        int i5 = 0;
        int iLayout = 0;
        boolean z = false;
        while (i5 < this.dayViews.length) {
            boolean z2 = i4 % MonthEntity.WEEK_DAYS == 0;
            if (i5 < this.offset) {
                boolean z3 = i5 == this.isTodayOfMonth;
                dayEntityObtain = DayEntity.obtain(0, i5, z3 ? MonthEntity.STR_TODAY : toDayDesc(i5)).valueStatus((z || z2) ? 6 : 0).descStatus(z3 ? 6 : 0);
                if (numIntervalDaysInterval.contain(i5)) {
                    if (numIntervalDaysInterval2 != null && numIntervalDaysInterval2.contain(i5)) {
                        if (i5 == numIntervalDaysInterval2.lBound()) {
                            if (this.monthEntity.singleMode()) {
                                dayEntityObtain.status(4).note(this.monthEntity.note().left());
                            } else {
                                dayEntityObtain.status(3).note(this.monthEntity.note().left());
                            }
                        } else if (i5 == numIntervalDaysInterval2.rBound()) {
                            dayEntityObtain.status(5).note(this.monthEntity.note().right());
                        } else {
                            dayEntityObtain.status(2);
                            dayEntityObtain.valueStatus(2);
                            dayEntityObtain.descStatus(2);
                        }
                    }
                } else {
                    dayEntityObtain.status(1).valueStatus(1).descStatus(1);
                }
                this.dayViews[i5].setOnClickListener(new View.OnClickListener() { // from class: com.github.gzuliyujiang.calendarpicker.core.MonthView.1
                    @Override // android.view.View.OnClickListener
                    public void onClick(View v) {
                        if ((v instanceof DayView) && MonthView.this.onDayInMonthClickListener != null) {
                            try {
                                MonthView.this.onDayInMonthClickListener.onCalendarDayClick(DateUtils.specialDayInMonth(MonthView.this.monthEntity.date(), ((DayView) v).getValue().intValue()));
                            } catch (Exception e) {
                                e.printStackTrace();
                            }
                        }
                    }
                });
            } else {
                dayEntityObtain = DayEntity.obtain(1, -1, "");
                this.dayViews[i5].setOnClickListener(null);
            }
            this.dayViews[i5].setValue(dayEntityObtain, this.colorScheme);
            this.dayViews[i5].layout(i, iLayout, this.childWidth + i, i3);
            if (z2) {
                iLayout = this.dividerLayoutControl.layout(iLayout + this.childHeight);
                i3 = this.childHeight + iLayout;
                i = 0;
            } else {
                i += this.childWidth;
            }
            i5++;
            i4++;
            z = z2;
        }
        this.dividerLayoutControl.layout(iLayout + this.childHeight);
    }

    protected String toDayDesc(int index) {
        String strProvideText;
        FestivalProvider festivalProvider = this.monthEntity.festivalProvider();
        return (festivalProvider == null || (strProvideText = festivalProvider.provideText(DateUtils.specialDayInMonth(this.monthEntity.date(), index))) == null) ? "" : strProvideText;
    }

    public void setValue(MonthEntity entity, ColorScheme colorScheme) {
        MonthEntity monthEntity = this.monthEntity;
        if (monthEntity != null) {
            monthEntity.recycle();
        }
        this.monthEntity = entity;
        this.position = DateUtils.firstDayOfMonthIndex(entity.date());
        this.offset = DateUtils.maxDaysOfMonth(entity.date());
        this.isTodayOfMonth = DateUtils.isTodayOfMonth(entity.date());
        setBackgroundColor(colorScheme.monthBackgroundColor());
        for (View view : this.dividerViews) {
            view.setBackgroundColor(colorScheme.monthDividerColor());
        }
        this.colorScheme = colorScheme;
        requestLayout();
    }

    public MonthEntity getValue() {
        return this.monthEntity;
    }

    public void setOnDayInMonthClickListener(OnDateClickListener listener) {
        this.onDayInMonthClickListener = listener;
    }

    private static class DividerLayoutControl {
        private int count = 0;
        private final int height;
        private final View[] view;
        private final int width;

        DividerLayoutControl(View[] views) {
            this.view = views;
            this.width = views[0].getMeasuredWidth();
            this.height = views[0].getMeasuredHeight();
        }

        public int layout(int offsetY) {
            int i = this.count;
            View[] viewArr = this.view;
            if (i >= viewArr.length) {
                return offsetY;
            }
            int i2 = this.height + offsetY;
            viewArr[i].layout(0, offsetY, this.width, i2);
            this.count++;
            return i2;
        }
    }
}
