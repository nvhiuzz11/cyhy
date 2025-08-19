package com.allure.thirdlogin.listener;

import com.allure.thirdlogin.PlatformType;
import java.util.Map;

/* loaded from: classes.dex */
public interface AuthListener {
    void onCancel(PlatformType platformType);

    void onComplete(PlatformType platformType, Map<String, String> map);

    void onError(PlatformType platformType, String str);
}
