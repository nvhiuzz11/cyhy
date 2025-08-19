package com.touchid.fingerprint;

/* loaded from: classes2.dex */
public interface FingerprintCallback {
    void onCancel();

    void onFailed();

    void onHwUnavailable();

    void onNoneEnrolled();

    void onSucceeded();

    void onUsepwd();
}
