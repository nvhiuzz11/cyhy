package org.altbeacon.beacon.logging;

/* loaded from: classes2.dex */
abstract class AbstractAndroidLogger implements Logger {
    AbstractAndroidLogger() {
    }

    protected String formatString(String str, Object... objArr) {
        return objArr.length == 0 ? str : String.format(str, objArr);
    }
}
