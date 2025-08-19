package com.github.gzuliyujiang.calendarpicker.core;

import android.content.Context;
import android.graphics.Typeface;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.recyclerview.widget.RecyclerView;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;

/* loaded from: classes.dex */
public class CalendarAdapter extends RecyclerView.Adapter<VH> implements OnDateClickListener {
    public static String DATE_FORMAT = "yyyy年MM月";
    private FestivalProvider festivalProvider;
    private ItemViewProvider itemViewProvider;
    private OnDateSelectedListener onDateSelectedListener;
    private boolean notify = true;
    private ColorScheme colorScheme = new ColorScheme();
    private final List<Date> dates = new ArrayList();
    private final Interval<Date> valid = new Interval<>();
    private final Interval<Date> select = new Interval<>();
    private final Interval<String> selectNote = new Interval<>();
    private boolean singleMode = false;
    private Date lastClickDate = null;

    static {
        if (Locale.getDefault().getDisplayLanguage().contains("中文")) {
            return;
        }
        DATE_FORMAT = "MMM, yyyy";
    }

    public CalendarAdapter notify(boolean notify) {
        this.notify = notify;
        return this;
    }

    public CalendarAdapter colorScheme(ColorScheme colorScheme) {
        if (colorScheme == null) {
            colorScheme = new ColorScheme();
        }
        this.colorScheme = colorScheme;
        return this;
    }

    public CalendarAdapter single(boolean value) {
        this.singleMode = value;
        if (this.notify) {
            refresh();
        }
        return this;
    }

    public CalendarAdapter festivalProvider(FestivalProvider value) {
        this.festivalProvider = value;
        if (this.notify) {
            refresh();
        }
        return this;
    }

    public CalendarAdapter itemViewProvider(ItemViewProvider value) {
        this.itemViewProvider = value;
        if (this.notify) {
            refresh();
        }
        return this;
    }

    public CalendarAdapter valid(Date from, Date to) {
        this.valid.left(from);
        this.valid.right(to);
        if (this.notify) {
            refresh();
        }
        return this;
    }

    public CalendarAdapter intervalNotes(String noteFrom, String noteTo) {
        this.selectNote.left(noteFrom);
        this.selectNote.right(noteTo);
        if (this.notify) {
            refresh();
        }
        return this;
    }

    public CalendarAdapter select(long fromInMillis, long toInMillis) {
        return select(new Date(fromInMillis), new Date(toInMillis));
    }

    public CalendarAdapter select(Date from, Date to) {
        this.select.left(from);
        this.select.right(to);
        if (this.notify) {
            refresh();
        }
        return this;
    }

    public CalendarAdapter range(Date startDate, Date endDate) {
        return range(startDate, endDate, true);
    }

    public CalendarAdapter range(Date startDate, Date endDate, boolean clear) {
        return range(DateUtils.fillDates(startDate, endDate), clear);
    }

    public CalendarAdapter range(List<Date> list, boolean clear) {
        if (clear) {
            this.dates.clear();
        }
        if (list != null && list.size() > 0) {
            this.dates.addAll(list);
        }
        if (this.notify) {
            refresh();
        }
        return this;
    }

    @Deprecated
    public CalendarAdapter setRange(Date startDate, Date endDate, boolean clear, boolean notify) {
        List<Date> listFillDates = DateUtils.fillDates(startDate, endDate);
        this.notify = notify;
        return range(listFillDates, clear);
    }

    @Deprecated
    public CalendarAdapter setRange(List<Date> list, boolean clear, boolean notify) {
        this.notify = notify;
        return range(list, clear);
    }

    public void refresh() {
        notifyDataSetChanged();
    }

    public void setOnCalendarSelectedListener(OnDateSelectedListener onDateSelectedListener) {
        this.onDateSelectedListener = onDateSelectedListener;
    }

    @Override // androidx.recyclerview.widget.RecyclerView.Adapter
    public VH onCreateViewHolder(ViewGroup parent, int viewType) {
        Context context = parent.getContext();
        LinearLayout linearLayout = new LinearLayout(context);
        linearLayout.setOrientation(1);
        linearLayout.setLayoutParams(new ViewGroup.LayoutParams(-1, -2));
        ItemViewProvider itemViewProvider = this.itemViewProvider;
        TextView textViewProvideTitleView = itemViewProvider == null ? null : itemViewProvider.provideTitleView(context);
        if (textViewProvideTitleView == null) {
            textViewProvideTitleView = new TextView(context);
            textViewProvideTitleView.setGravity(17);
            textViewProvideTitleView.setTextSize(14.0f);
            textViewProvideTitleView.setTypeface(Typeface.defaultFromStyle(1));
            int i = (int) (parent.getResources().getDisplayMetrics().density * 10.0f);
            textViewProvideTitleView.setPadding(i, i, i, i);
        }
        linearLayout.addView(textViewProvideTitleView, new ViewGroup.LayoutParams(-1, -2));
        ItemViewProvider itemViewProvider2 = this.itemViewProvider;
        MonthView monthViewProvideMonthView = itemViewProvider2 != null ? itemViewProvider2.provideMonthView(context) : null;
        if (monthViewProvideMonthView == null) {
            monthViewProvideMonthView = new MonthView(context);
        }
        monthViewProvideMonthView.setLayoutParams(new ViewGroup.LayoutParams(-1, -2));
        linearLayout.addView(monthViewProvideMonthView);
        return new VH(linearLayout, textViewProvideTitleView, monthViewProvideMonthView);
    }

    @Override // androidx.recyclerview.widget.RecyclerView.Adapter
    public void onBindViewHolder(VH holder, int position) {
        holder.titleView.setBackgroundColor(this.colorScheme.monthTitleBackgroundColor());
        holder.titleView.setTextColor(this.colorScheme.monthTitleTextColor());
        holder.titleView.setText(TimeUtils.dateText(getDateValue(position).getTime(), DATE_FORMAT));
        holder.monthView.setOnDayInMonthClickListener(this);
        holder.monthView.setValue(MonthEntity.obtain(this.valid, this.select).date(this.dates.get(position)).singleMode(this.singleMode).festivalProvider(this.festivalProvider).note(this.selectNote), this.colorScheme);
    }

    @Override // androidx.recyclerview.widget.RecyclerView.Adapter
    public int getItemCount() {
        return this.dates.size();
    }

    public final int getDatePosition(Date date) {
        int size = this.dates.size();
        if (size <= 1 || date == null) {
            return 0;
        }
        long time = date.getTime();
        if (time <= this.dates.get(0).getTime()) {
            return 0;
        }
        int i = size - 1;
        if (time >= this.dates.get(i).getTime()) {
            return i;
        }
        for (int i2 = 0; i2 <= i; i2++) {
            Calendar calendar = DateUtils.calendar(this.dates.get(i2).getTime());
            calendar.set(5, 1);
            calendar.set(11, 0);
            calendar.set(12, 0);
            calendar.set(13, 0);
            calendar.set(14, 0);
            Calendar calendar2 = DateUtils.calendar(this.dates.get(i2).getTime());
            calendar2.set(5, DateUtils.maxDaysOfMonth(calendar2.getTime()));
            calendar2.set(11, 23);
            calendar2.set(12, 59);
            calendar2.set(13, 59);
            calendar2.set(14, 1000);
            if (time >= calendar.getTime().getTime() && time <= calendar2.getTime().getTime()) {
                return i2;
            }
        }
        return -1;
    }

    public Date getDateValue(int position) {
        if (position >= 0 && position < this.dates.size()) {
            return this.dates.get(position);
        }
        return new Date(0L);
    }

    @Override // com.github.gzuliyujiang.calendarpicker.core.OnDateClickListener
    public void onCalendarDayClick(Date date) {
        OnDateSelectedListener onDateSelectedListener;
        Date date2;
        if (date == null) {
            return;
        }
        if (this.singleMode || (date2 = this.lastClickDate) == null || date2.getTime() >= date.getTime()) {
            this.lastClickDate = date;
            select(date, date).refresh();
            OnDateSelectedListener onDateSelectedListener2 = this.onDateSelectedListener;
            if (onDateSelectedListener2 != null) {
                onDateSelectedListener2.onSingleSelected(date);
            }
            if (this.singleMode || (onDateSelectedListener = this.onDateSelectedListener) == null) {
                return;
            }
            onDateSelectedListener.onRangeSelected(date, date);
            return;
        }
        select(this.lastClickDate, date).refresh();
        OnDateSelectedListener onDateSelectedListener3 = this.onDateSelectedListener;
        if (onDateSelectedListener3 != null) {
            onDateSelectedListener3.onRangeSelected(this.lastClickDate, date);
        }
        this.lastClickDate = null;
    }

    static class VH extends RecyclerView.ViewHolder {
        MonthView monthView;
        TextView titleView;

        VH(View itemView, TextView titleView, MonthView monthView) {
            super(itemView);
            this.titleView = titleView;
            this.monthView = monthView;
        }
    }
}
