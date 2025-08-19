package com.hyll.export;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.util.Log;

/* loaded from: classes2.dex */
public class MyBroadcastReceiver extends BroadcastReceiver {
    @Override // android.content.BroadcastReceiver
    public void onReceive(Context context, Intent intent) {
        Log.i("[BroadcastReceiver]", "MyReceiver");
        if (intent.getAction().equals("android.intent.action.USER_PRESENT")) {
            Log.i("[BroadcastReceiver]", "Screen ON");
        } else if (intent.getAction().equals("android.intent.action.BATTERY_CHANGED")) {
            Log.i("[BroadcastReceiver]", "Screen OFF");
        }
    }
}
