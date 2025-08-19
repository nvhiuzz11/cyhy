package com.github.gzuliyujiang.calendarpicker.core;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

/* loaded from: classes.dex */
public class DayEntity implements Serializable {
    private static final List<DayEntity> pools = new ArrayList();
    private String desc;
    private int descStatus;
    private String note;
    private int status;
    private int value;
    private int valueStatus;

    private DayEntity() {
    }

    public int status() {
        return this.status;
    }

    public DayEntity status(int status) {
        this.status = status;
        return this;
    }

    public DayEntity value(int value) {
        this.value = value;
        return this;
    }

    public String value() {
        int i = this.value;
        return (i < 0 || i > MonthEntity.MAX_DAYS_OF_MONTH) ? "" : String.valueOf(this.value + 1);
    }

    public int intValue() {
        return this.value;
    }

    public int valueStatus() {
        return this.valueStatus;
    }

    public DayEntity valueStatus(int valueStatus) {
        this.valueStatus = valueStatus;
        return this;
    }

    public String desc() {
        String str = this.desc;
        return str == null ? "" : str;
    }

    public DayEntity desc(String desc) {
        this.desc = desc;
        return this;
    }

    public int descStatus() {
        return this.descStatus;
    }

    public DayEntity descStatus(int descStatus) {
        this.descStatus = descStatus;
        return this;
    }

    public String note() {
        String str = this.note;
        return str == null ? "" : str;
    }

    public DayEntity note(String note) {
        this.note = note;
        return this;
    }

    public void recycle() {
        List<DayEntity> list = pools;
        if (list.contains(this)) {
            return;
        }
        this.status = 0;
        this.value = -1;
        this.valueStatus = 0;
        this.descStatus = 0;
        this.desc = "";
        list.add(this);
    }

    public static DayEntity obtain(int status, int value, String desc) {
        List<DayEntity> list = pools;
        DayEntity dayEntity = list.size() == 0 ? new DayEntity() : list.remove(0);
        dayEntity.status = status;
        dayEntity.value = value;
        dayEntity.valueStatus = status;
        dayEntity.descStatus = status;
        dayEntity.desc = desc;
        return dayEntity;
    }
}
