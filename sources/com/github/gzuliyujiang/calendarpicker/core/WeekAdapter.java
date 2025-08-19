package com.github.gzuliyujiang.calendarpicker.core;

import android.graphics.Typeface;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.TextView;
import java.util.Locale;

/* loaded from: classes.dex */
public class WeekAdapter extends BaseAdapter {
    public static String[] DATA;
    private ColorScheme colorScheme = new ColorScheme();

    @Override // android.widget.Adapter
    public long getItemId(int position) {
        return position;
    }

    static {
        DATA = new String[]{"日", "一", "二", "三", "四", "五", "六"};
        if (Locale.getDefault().getDisplayLanguage().contains("中文")) {
            return;
        }
        DATA = new String[]{"Sun", "Mon", "Tue", "Wed", "Thur", "Fri", "Sat"};
    }

    public void setColorScheme(ColorScheme colorScheme) {
        if (colorScheme == null) {
            colorScheme = new ColorScheme();
        }
        this.colorScheme = colorScheme;
        notifyDataSetChanged();
    }

    @Override // android.widget.Adapter
    public int getCount() {
        return DATA.length;
    }

    @Override // android.widget.Adapter
    public Object getItem(int position) {
        return DATA[position];
    }

    @Override // android.widget.Adapter
    public View getView(int position, View convertView, ViewGroup parent) {
        TextView textView = new TextView(parent.getContext());
        textView.setGravity(17);
        textView.setTextSize(15.0f);
        textView.setTypeface(Typeface.defaultFromStyle(1));
        int i = (int) (parent.getResources().getDisplayMetrics().density * 10.0f);
        textView.setPadding(0, i, 0, i);
        textView.setText(DATA[position]);
        textView.setBackgroundColor(this.colorScheme.weekBackgroundColor());
        textView.setTextColor(this.colorScheme.weekTextColor());
        return textView;
    }
}
