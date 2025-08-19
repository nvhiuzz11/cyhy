package com.touchid.fingerprint;

import android.app.Activity;
import android.content.Context;

/* loaded from: classes2.dex */
public interface IFingerprint {
    void authenticate(Activity activity, FingerprintCallback fingerprintCallback);

    int canAuthenticate(Context context);
}
