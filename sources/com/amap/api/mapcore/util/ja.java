package com.amap.api.mapcore.util;

import android.text.TextUtils;

/* compiled from: MapLocFilter.java */
/* loaded from: classes.dex */
public final class ja {
    private static ja b;
    private je c = null;
    private long d = 0;
    private long e = 0;
    long a = 0;

    private ja() {
    }

    public static synchronized ja a() {
        if (b == null) {
            b = new ja();
        }
        return b;
    }

    public final je a(je jeVar) {
        if (ix.b() - this.a > 30000) {
            this.c = jeVar;
            this.a = ix.b();
            return this.c;
        }
        this.a = ix.b();
        if (!ji.a(this.c) || !ji.a(jeVar)) {
            this.d = ix.b();
            this.c = jeVar;
            return jeVar;
        }
        if (jeVar.getTime() == this.c.getTime() && jeVar.getAccuracy() < 300.0f) {
            return jeVar;
        }
        if (jeVar.getProvider().equalsIgnoreCase("gps")) {
            this.d = ix.b();
            this.c = jeVar;
            return jeVar;
        }
        if (jeVar.c() != this.c.c()) {
            this.d = ix.b();
            this.c = jeVar;
            return jeVar;
        }
        if (!jeVar.getBuildingId().equals(this.c.getBuildingId()) && !TextUtils.isEmpty(jeVar.getBuildingId())) {
            this.d = ix.b();
            this.c = jeVar;
            return jeVar;
        }
        float fA = ix.a(new double[]{jeVar.getLatitude(), jeVar.getLongitude(), this.c.getLatitude(), this.c.getLongitude()});
        float accuracy = this.c.getAccuracy();
        float accuracy2 = jeVar.getAccuracy();
        float f = accuracy2 - accuracy;
        long jB = ix.b();
        long j = jB - this.d;
        if ((accuracy < 101.0f && accuracy2 > 299.0f) || (accuracy > 299.0f && accuracy2 > 299.0f)) {
            long j2 = this.e;
            if (j2 == 0) {
                this.e = jB;
            } else if (jB - j2 > 30000) {
                this.d = jB;
                this.c = jeVar;
                this.e = 0L;
                return jeVar;
            }
            return this.c;
        }
        if (accuracy2 < 101.0f && accuracy > 299.0f) {
            this.d = jB;
            this.c = jeVar;
            this.e = 0L;
            return jeVar;
        }
        if (accuracy2 <= 299.0f) {
            this.e = 0L;
        }
        if (fA < 10.0f && fA > 0.1d && accuracy2 > 5.0f) {
            if (f < -300.0f && accuracy / accuracy2 >= 2.0f) {
                this.d = jB;
                this.c = jeVar;
                return jeVar;
            }
            return this.c;
        }
        if (f < 300.0f) {
            this.d = ix.b();
            this.c = jeVar;
            return jeVar;
        }
        if (j < 30000) {
            return this.c;
        }
        this.d = ix.b();
        this.c = jeVar;
        return jeVar;
    }
}
