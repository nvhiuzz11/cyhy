package com.hyll.Activity;

import android.app.Activity;
import android.app.Application;
import android.os.Bundle;
import android.util.Log;
import com.hyll.Cmd.SendTcpStatus;
import com.hyll.Controller.ConfigActivity;
import com.hyll.Utils.UtilsApp;
import com.hyll.Utils.UtilsField;

/* loaded from: classes2.dex */
public class AppForeBackStatusCallback implements Application.ActivityLifecycleCallbacks {
    private static final long MAX_UNLOCK_DURATION = 300000;
    static final String Tag = "AppForeBackStatus";
    private int activityCount = 0;
    private long lastTime;
    private Activity lastVisibleActivity;

    private boolean otherCondition() {
        return true;
    }

    @Override // android.app.Application.ActivityLifecycleCallbacks
    public void onActivityCreated(Activity activity, Bundle bundle) {
    }

    @Override // android.app.Application.ActivityLifecycleCallbacks
    public void onActivityDestroyed(Activity activity) {
    }

    @Override // android.app.Application.ActivityLifecycleCallbacks
    public void onActivityPaused(Activity activity) {
    }

    @Override // android.app.Application.ActivityLifecycleCallbacks
    public void onActivitySaveInstanceState(Activity activity, Bundle bundle) {
    }

    public boolean isBackground() {
        return this.activityCount == 0;
    }

    public synchronized void setForceground() {
        if (this.activityCount == 0) {
            this.activityCount = 1;
        }
    }

    @Override // android.app.Application.ActivityLifecycleCallbacks
    public synchronized void onActivityStarted(Activity activity) {
        this.activityCount++;
        SendTcpStatus.checkConnect(System.currentTimeMillis());
    }

    @Override // android.app.Application.ActivityLifecycleCallbacks
    public void onActivityResumed(Activity activity) {
        if (this.lastVisibleActivity == activity && this.activityCount == 1) {
            startLockScreen(activity);
        }
        Log.e("UtilsApp.checkWnd ", "AppForeBackStatusCallback ");
        this.lastVisibleActivity = activity;
    }

    private void startLockScreen(Activity activity) {
        if (lockScreen(activity)) {
            if (!UtilsApp.gsAppCfg().get("application.sys.lockapp").equals("0")) {
                UtilsField.setLogin2(0);
            }
            ConfigActivity.topActivity().checkLogin(true);
        }
    }

    private boolean lockScreen(Activity activity) {
        if (!unlockTimeout()) {
            return false;
        }
        UtilsField.setLogin(1);
        return otherCondition();
    }

    private boolean unlockTimeout() {
        long jCurrentTimeMillis = System.currentTimeMillis();
        long j = this.lastTime;
        return j != 0 && jCurrentTimeMillis - j > 300000;
    }

    @Override // android.app.Application.ActivityLifecycleCallbacks
    public synchronized void onActivityStopped(Activity activity) {
        this.activityCount--;
        this.lastTime = System.currentTimeMillis();
        Log.e(Tag, "onActivityResumed" + this.activityCount);
    }
}
