package com.github.gzuliyujiang.calendarpicker.core;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

/* loaded from: classes.dex */
public class MonthEntity implements Serializable {
    public static int MAX_DAYS_OF_MONTH = 31;
    public static int MAX_HORIZONTAL_LINES = 6;
    public static String STR_TODAY = "今天";
    public static int WEEK_DAYS = 7;
    private static final List<MonthEntity> pools = new ArrayList();
    private Date date;
    private FestivalProvider festivalProvider;
    private Interval<String> note;
    private Interval<Date> select;
    private boolean singleMode = false;
    private Interval<Date> valid;

    static {
        if (Locale.getDefault().getDisplayLanguage().contains("中文")) {
            return;
        }
        STR_TODAY = "Today";
    }

    public static MonthEntity obtain(Interval<Date> valid, Interval<Date> select) {
        List<MonthEntity> list = pools;
        MonthEntity monthEntity = list.size() == 0 ? new MonthEntity() : list.remove(0);
        monthEntity.valid = valid;
        monthEntity.select = select;
        return monthEntity;
    }

    private MonthEntity() {
    }

    public Date date() {
        return this.date;
    }

    public MonthEntity date(Date date) {
        this.date = date;
        return this;
    }

    public Interval<Date> valid() {
        return this.valid;
    }

    public MonthEntity valid(Interval<Date> valid) {
        this.valid = valid;
        return this;
    }

    public Interval<Date> select() {
        return this.select;
    }

    public MonthEntity select(Interval<Date> select) {
        this.select = select;
        return this;
    }

    public MonthEntity singleMode(boolean singleMode) {
        this.singleMode = singleMode;
        return this;
    }

    public boolean singleMode() {
        return this.singleMode;
    }

    public MonthEntity festivalProvider(FestivalProvider festivalProvider) {
        this.festivalProvider = festivalProvider;
        return this;
    }

    public FestivalProvider festivalProvider() {
        return this.festivalProvider;
    }

    public Interval<String> note() {
        return this.note;
    }

    public MonthEntity note(Interval<String> note) {
        this.note = note;
        return this;
    }

    public void recycle() {
        List<MonthEntity> list = pools;
        if (list.contains(this)) {
            return;
        }
        this.date = null;
        this.valid = null;
        this.select = null;
        this.note = null;
        list.add(this);
    }
}
