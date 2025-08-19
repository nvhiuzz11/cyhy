package com.github.gzuliyujiang.calendarpicker.core;

import java.util.Date;

/* loaded from: classes.dex */
public interface OnDateSelectedListener {
    void onRangeSelected(Date start, Date end);

    void onSingleSelected(Date date);
}
