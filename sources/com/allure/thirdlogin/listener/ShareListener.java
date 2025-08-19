package com.allure.thirdlogin.listener;

import com.allure.thirdlogin.PlatformType;

/* loaded from: classes.dex */
public interface ShareListener {
    void onCancel(PlatformType platformType);

    void onComplete(PlatformType platformType);

    void onError(PlatformType platformType, String str);
}
