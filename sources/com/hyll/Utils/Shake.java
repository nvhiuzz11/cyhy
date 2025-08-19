package com.hyll.Utils;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.hardware.SensorManager;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.os.PowerManager;
import android.util.Log;
import com.alipay.sdk.m.u.b;
import com.hyll.Data.DataHelper;
import com.hyll.Utils.ShakeUtils;
import com.hyll.ble.BLESend;
import com.hyll.ble.BluetoothControl;
import com.hyll.ble.BluetoothLeService;
import org.altbeacon.beacon.logging.LogManager;

/* loaded from: classes2.dex */
public class Shake implements ShakeUtils.Listener {
    private static long _lslock;
    private static long _lsshake;
    private static int _scount;
    static Shake gsShake;
    Context context;
    private ShakeUtils mShakeUtils;
    public boolean scroonon = false;
    private BroadcastReceiver mScreenOReceiver = new BroadcastReceiver() { // from class: com.hyll.Utils.Shake.1
        @Override // android.content.BroadcastReceiver
        public void onReceive(Context context, Intent intent) {
            String action = intent.getAction();
            if (action.equals("android.intent.action.SCREEN_ON")) {
                Shake.this.scroonon = true;
                Shake.this.initShake();
                LogManager.e("ShakeUtils service", "SCREEN_ON", new Object[0]);
            } else {
                if (action.equals("android.intent.action.SCREEN_OFF")) {
                    Shake.this.scroonon = false;
                    Shake.this.releaseShake();
                    LogManager.e("ShakeUtils service", "SCREEN_OFF", new Object[0]);
                    UtilsField.setLogin(0);
                    return;
                }
                if (action.equals("android.intent.action.FLAG_RECEIVER_REGISTERED_ONLY")) {
                    LogManager.e("ShakeUtils service", "FLAG_RECEIVER_REGISTERED_ONLY", new Object[0]);
                }
            }
        }
    };
    Handler _hp2 = null;
    Runnable _hpr = null;

    public void initScreen(Context context) {
        this.context = context;
        gsShake = this;
        IntentFilter intentFilter = new IntentFilter("android.intent.action.SCREEN_ON");
        intentFilter.addAction("android.intent.action.FLAG_RECEIVER_REGISTERED_ONLY");
        IntentFilter intentFilter2 = new IntentFilter("android.intent.action.SCREEN_OFF");
        intentFilter.addAction("android.intent.action.FLAG_RECEIVER_REGISTERED_ONLY");
        IntentFilter intentFilter3 = new IntentFilter("android.intent.action.FLAG_RECEIVER_REGISTERED_ONLY");
        if (Build.VERSION.SDK_INT >= 33) {
            this.context.registerReceiver(this.mScreenOReceiver, intentFilter, 2);
            this.context.registerReceiver(this.mScreenOReceiver, intentFilter2, 2);
            this.context.registerReceiver(this.mScreenOReceiver, intentFilter3, 2);
        } else {
            this.context.registerReceiver(this.mScreenOReceiver, intentFilter);
            this.context.registerReceiver(this.mScreenOReceiver, intentFilter2);
            this.context.registerReceiver(this.mScreenOReceiver, intentFilter3);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public synchronized void initShake() {
        if (BluetoothControl.isConnected() && this.scroonon && UtilsField.btShake()) {
            if (this.mShakeUtils == null) {
                SensorManager sensorManager = (SensorManager) MyApplication.getInstance().getSystemService("sensor");
                this.mShakeUtils = new ShakeUtils(this);
                initShakeParm();
                if (!this.mShakeUtils.start(sensorManager)) {
                    this.mShakeUtils = null;
                }
                LogManager.e("ShakeUtils", "start" + this.mShakeUtils, new Object[0]);
            } else {
                LogManager.e("ShakeUtils", "Running" + this.mShakeUtils, new Object[0]);
            }
        } else {
            LogManager.e("ShakeUtils", BluetoothControl.isConnected() + "skip" + UtilsField.btShake(), new Object[0]);
        }
    }

    public synchronized void checkShake() {
        boolean zIsScreenOn = isScreenOn();
        if (BluetoothControl.isConnected() && zIsScreenOn && UtilsField.btShake()) {
            if (this.mShakeUtils == null) {
                SensorManager sensorManager = (SensorManager) MyApplication.getInstance().getSystemService("sensor");
                this.mShakeUtils = new ShakeUtils(this);
                initShakeParm();
                if (!this.mShakeUtils.start(sensorManager)) {
                    this.mShakeUtils = null;
                }
                LogManager.e("ShakeUtils", "start" + this.mShakeUtils, new Object[0]);
            } else {
                LogManager.e("ShakeUtils", "Running" + this.mShakeUtils, new Object[0]);
            }
        } else {
            LogManager.e("ShakeUtils", BluetoothControl.isConnected() + "skip" + UtilsField.btShake() + " on" + zIsScreenOn, new Object[0]);
        }
    }

    public void initShakeParm() {
        if (this.mShakeUtils == null) {
            return;
        }
        TreeNode treeNodeGsRuntime = UtilsApp.gsRuntime();
        if (treeNodeGsRuntime.getInt("config.bleshakerate") > 0) {
            float f = treeNodeGsRuntime.getFloat("config.btpkerate") / 100.0f;
            if (f < 0.3d) {
                f = 1.0f;
            }
            this.mShakeUtils.setSensitivity(f * 13.0f);
        }
    }

    public synchronized void checkScreen() {
        try {
            this.scroonon = ((PowerManager) this.context.getSystemService("power")).isScreenOn();
        } catch (Exception unused) {
        }
    }

    public static boolean isScreenOn() {
        return MyApplication.isScreenOn();
    }

    public synchronized void releaseShake() {
        ShakeUtils shakeUtils = this.mShakeUtils;
        if (shakeUtils != null) {
            shakeUtils.stop();
            this.mShakeUtils = null;
            LogManager.e("ShakeUtils", "stope", new Object[0]);
        } else {
            LogManager.e("ShakeUtils", "stoped", new Object[0]);
        }
    }

    public void postCheck() {
        synchronized (this) {
            if (this._hp2 == null) {
                this._hp2 = new Handler(Looper.getMainLooper());
                Runnable runnable = new Runnable() { // from class: com.hyll.Utils.Shake.2
                    @Override // java.lang.Runnable
                    public void run() {
                        if (Shake._scount == 3) {
                            int unused = Shake._scount = 0;
                            Shake.this.sendShareUnlock();
                        } else if (Shake._scount >= 4) {
                            int unused2 = Shake._scount = 0;
                            Shake.this.sendShareLock();
                        }
                        Shake.this._hp2 = null;
                        Shake.this._hpr = null;
                    }
                };
                this._hpr = runnable;
                this._hp2.postDelayed(runnable, 900L);
            }
        }
    }

    @Override // com.hyll.Utils.ShakeUtils.Listener
    public void hearShake() {
        synchronized (this) {
            long jCurrentTimeMillis = System.currentTimeMillis();
            int i = UtilsApp.gsAppCfg().getInt("application.config.shakecount");
            Log.e("lzhShakeUtils service", "摇一摇");
            long j = _lsshake;
            if (jCurrentTimeMillis - j > 1200 && jCurrentTimeMillis - _lslock > b.a) {
                _lsshake = jCurrentTimeMillis;
                _scount = 1;
            } else {
                int i2 = _scount;
                if (i2 > 0 && jCurrentTimeMillis - j < 1000) {
                    _lsshake = jCurrentTimeMillis;
                    int i3 = i2 + 1;
                    _scount = i3;
                    if (i > 0) {
                        if (i3 == i) {
                            sendShare();
                            _scount = 0;
                            _lslock = jCurrentTimeMillis - 1500;
                        }
                    } else if (i3 == 2) {
                        sendShare();
                        _scount = 0;
                        _lslock = jCurrentTimeMillis - 1500;
                    }
                }
            }
        }
    }

    public void sendShareLock() {
        if (UtilsApp.gsRuntime().get("config.shakelock").equals("1")) {
            BluetoothLeService.checkReceiver();
            this.context.sendBroadcast(new Intent(BluetoothLeService.ACTION_ShakeUtils_LOCK));
            MediaUtil.onMP("shake", this.context, 1);
        }
    }

    public void sendShareUnlock() {
        if (DataHelper.getcfg("config.setting.shakeunlock", "1").equals("1")) {
            BluetoothLeService.checkReceiver();
            this.context.sendBroadcast(new Intent(BluetoothLeService.ACTION_ShakeUtils_UNLOCK));
            MediaUtil.onMP("shake", this.context, 1);
        }
    }

    public void sendShare() {
        if (UtilsField.curdev() == null || !BLESend.isValid()) {
            return;
        }
        BluetoothLeService.checkReceiver();
        BluetoothControl.mGattUpdateReceiver.onReceive(this.context, new Intent(BluetoothLeService.ACTION_ShakeUtils_UNLOCK));
    }
}
