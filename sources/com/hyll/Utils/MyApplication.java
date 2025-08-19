package com.hyll.Utils;

import android.app.Activity;
import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.bluetooth.BluetoothDevice;
import android.content.Intent;
import android.content.res.Configuration;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.HandlerThread;
import android.os.Looper;
import android.os.Message;
import android.os.PowerManager;
import android.os.Process;
import android.os.RemoteException;
import android.util.Log;
import androidx.multidex.MultiDexApplication;
import com.alipay.sdk.m.p.e;
import com.alipay.sdk.m.u.b;
import com.allure.thirdlogin.PlatformConfig;
import com.allure.thirdlogin.SocialApi;
import com.allure.thirdpay.weixin.WXPay;
import com.autonavi.amap.mapcore.AMapEngineUtils;
import com.hyll.Activity.AppForeBackStatusCallback;
import com.hyll.Activity.MainActivity;
import com.hyll.Cmd.CmdBuilder;
import com.hyll.Cmd.CmdRequest;
import com.hyll.Cmd.SendAction;
import com.hyll.Cmd.SendTcpStatus;
import com.hyll.Controller.ConfigActivity;
import com.hyll.Controller.ControllerHelper;
import com.hyll.Data.IData;
import com.hyll.Formatter.IFormatter;
import com.hyll.ViewCreator.ViewHelper;
import com.hyll.ble.BLESend;
import com.hyll.ble.BluetoothControl;
import com.hyll.ble.BluetoothLeAnion;
import com.hyll.ble.BluetoothLeOBD_Ble;
import com.hyll.ble.BluetoothLeService;
import com.hyll.export.UtilsDialog;
import com.hyll.export.UtilsVar;
import com.hyll.push.PushUtils;
import com.hyll.speech.SpeechRecognizer;
import com.tencent.bugly.crashreport.CrashReport;
import java.util.ConcurrentModificationException;
import java.util.HashSet;
import java.util.Iterator;
import java.util.Map;
import java.util.Set;
import java.util.Timer;
import java.util.TreeMap;
import org.altbeacon.beacon.BeaconConsumer;
import org.altbeacon.beacon.BeaconManager;
import org.altbeacon.beacon.BeaconParser;
import org.altbeacon.beacon.Region;
import org.altbeacon.beacon.logging.LogManager;
import org.altbeacon.beacon.powersave.BackgroundPowerSaver;
import org.altbeacon.beacon.service.RangedBeacon;
import org.altbeacon.beacon.service.RunningAverageRssiFilter;
import org.altbeacon.beacon.service.scanner.NonBeaconLeScanCallback;
import org.altbeacon.beacon.startup.BootstrapNotifier;
import org.altbeacon.beacon.startup.RegionBootstrap;

/* loaded from: classes2.dex */
public class MyApplication extends MultiDexApplication implements BootstrapNotifier, NonBeaconLeScanCallback, BeaconConsumer {
    public static final int MSG_checkDefaultTid = 4097;
    public static int appStatus = -1;
    public static boolean gsActive = false;
    public static boolean initbugly = false;
    protected static MyApplication mInstance;
    private BluetoothLeService _bleSrv;
    protected BleCallback _blecb;
    protected String _bleprfix;
    private AppForeBackStatusCallback _forcebackground;
    protected BluetoothLeAnion anionble;
    private BackgroundPowerSaver backgroundPowerSaver;
    private BeaconManager beaconManager;
    CmdBuilder cmdbuild;
    private Looper hWorkLooper;
    private Thread mCheckThread;
    private SocialApi mSocialApi;
    private Handler mUpdateHandler;
    private HandlerThread mUpdateThread;
    private Handler mWorkHandler;
    private HandlerThread mWorkThread;
    MediaUtil mutils;
    protected BluetoothLeOBD_Ble obdble;
    private Region region;
    private RegionBootstrap regionBootstrap;
    private long mLastTime = 0;
    Timer mTimer = null;
    int _locked = 0;
    private boolean _initble = false;
    protected long lastime = 0;
    protected String ble_tid = "";
    protected int retry = 1;
    private int delay = 1000;
    private int _init = 1;
    private long _stimer = 0;
    private long _updimer = 0;
    private long _sseq = 0;
    private long _lseq = 0;
    private long _ldisconn = 0;
    private Set<OnDelay> _otimer = new HashSet();
    protected boolean _bleauto = true;
    long _tblescan = 0;
    protected long tunsup = 0;
    protected long tlogtn = 0;

    public interface BleCallback {
        void addBle(String str, String str2, int i);
    }

    public interface OnDelay {
        void onTimer();
    }

    public static void initData(Map<String, IData> map) {
    }

    public static void initFormatter(Map<String, IFormatter> map) {
    }

    public void bleConnThird(String str, BluetoothDevice bluetoothDevice) {
    }

    public void bleDisConnThird(String str) {
    }

    public String distribute() {
        return "";
    }

    public void initAction(TreeMap<String, Class> treeMap) {
    }

    public void initController(TreeMap<String, ControllerHelper.CfgCreator> treeMap) {
    }

    public void initSpeech(TreeMap<String, SpeechRecognizer.speechCreator> treeMap) {
    }

    public void initViewCreateor(Map<String, Class> map) {
    }

    public boolean lockBle() {
        return false;
    }

    @Override // org.altbeacon.beacon.BeaconConsumer
    public void onBeaconServiceConnect() {
    }

    public void onConnected() {
    }

    public void onConnecting() {
    }

    public void onSacnStart() {
    }

    public void reStartApp() {
    }

    public void setConnected() {
    }

    public void setDisconnect() {
    }

    public String wxappid() {
        return "";
    }

    static /* synthetic */ long access$308(MyApplication myApplication) {
        long j = myApplication._lseq;
        myApplication._lseq = 1 + j;
        return j;
    }

    public class AppStatus {
        public static final int STATUS_NORMAL = 1;
        public static final int STATUS_RECYCLE = -1;

        public AppStatus() {
        }
    }

    public MyApplication() {
        mInstance = this;
    }

    public void setBleConn(long j) {
        this.lastime = j;
    }

    public Class getMainClass() {
        return MainActivity.class;
    }

    public boolean getAppRestart() {
        return appStatus == -1;
    }

    public void setAppStatus(int i) {
        appStatus = i;
    }

    public void addTimer(OnDelay onDelay) {
        this._otimer.add(onDelay);
    }

    public void delTimer(OnDelay onDelay) {
        this._otimer.remove(onDelay);
    }

    public void checkThread() {
        String processName;
        if (mInstance == null || (processName = Utils.getProcessName(this, Process.myPid())) == null || !processName.equals(packName())) {
            return;
        }
        synchronized (mInstance) {
            long jCurrentTimeMillis = System.currentTimeMillis();
            if (this.mCheckThread == null || jCurrentTimeMillis - this._stimer >= 1500) {
                if (jCurrentTimeMillis - this._stimer > 2000) {
                    this._sseq++;
                    this._stimer = jCurrentTimeMillis;
                    Thread thread = new Thread() { // from class: com.hyll.Utils.MyApplication.1
                        public long seq;

                        {
                            this.seq = MyApplication.this._sseq;
                        }

                        @Override // java.lang.Thread, java.lang.Runnable
                        public void run() throws InterruptedException {
                            TreeNode treeNodeCurdev;
                            BluetoothDevice bluetoothDeviceIsConnectClassicBT;
                            while (true) {
                                if (this.seq != MyApplication.this._sseq && MyApplication.this._sseq != 0) {
                                    return;
                                }
                                MyApplication.this._stimer = System.currentTimeMillis();
                                ControllerHelper.checkWakeUp();
                                if (MyApplication.this.obdble != null) {
                                    MyApplication.this.obdble.onTimer();
                                }
                                BLESend.checkThread();
                                if (MyApplication.this._stimer - MyApplication.this._updimer > b.a) {
                                    MyApplication myApplication = MyApplication.this;
                                    myApplication._updimer = myApplication._stimer;
                                    SendTcpStatus.checkConnect(MyApplication.this._stimer);
                                    if (!UtilsField.background()) {
                                        ViewHelper.updateField(0, null);
                                    } else {
                                        LogManager.e("ontimer", "" + MyApplication.isBackground(), new Object[0]);
                                    }
                                }
                                MyApplication.access$308(MyApplication.this);
                                if (MyApplication.this._lseq % 2 == 0) {
                                    try {
                                        HashSet hashSet = new HashSet();
                                        hashSet.addAll(MyApplication.this._otimer);
                                        Iterator it = hashSet.iterator();
                                        while (it.hasNext()) {
                                            ((OnDelay) it.next()).onTimer();
                                        }
                                    } catch (ConcurrentModificationException e) {
                                        e.printStackTrace();
                                    } catch (Exception e2) {
                                        e2.printStackTrace();
                                    }
                                }
                                if (MyApplication.this._lseq % 4 == 0) {
                                    if (UtilsField.login() > 0 && (treeNodeCurdev = UtilsField.curdev()) != null && (bluetoothDeviceIsConnectClassicBT = BluetoothControl.isConnectClassicBT(treeNodeCurdev)) != null) {
                                        BluetoothControl.connect(bluetoothDeviceIsConnectClassicBT);
                                    }
                                    if (UtilsVar.getLong("203100") < UtilsVar.getLong("203100_get")) {
                                        SendAction.queryDevSt();
                                    }
                                }
                                if (MyApplication.this._lseq > 99999) {
                                    MyApplication.this._lseq = 0L;
                                }
                                try {
                                    Thread.sleep(500L);
                                } catch (InterruptedException e3) {
                                    e3.printStackTrace();
                                }
                            }
                        }
                    };
                    this.mCheckThread = thread;
                    thread.start();
                }
                if (this.mWorkThread == null) {
                    HandlerThread handlerThread = new HandlerThread(getPackageName(), 5);
                    this.mWorkThread = handlerThread;
                    handlerThread.start();
                    this.hWorkLooper = this.mWorkThread.getLooper();
                    this.mWorkHandler = new Handler(this.hWorkLooper) { // from class: com.hyll.Utils.MyApplication.2
                        @Override // android.os.Handler
                        public void handleMessage(Message message) {
                            if (message.arg2 == 4097) {
                                UtilsApp.getCfg().set("tid", "");
                                UtilsApp.getCfg().set("tname", "");
                                UtilsField.setDefaultTid();
                                return;
                            }
                            if (message.arg1 == 0) {
                                CmdRequest cmdRequest = (CmdRequest) message.obj;
                                if (cmdRequest != null) {
                                    if (cmdRequest.sj != null) {
                                        cmdRequest.sj.onResponse(cmdRequest);
                                        return;
                                    }
                                    if (cmdRequest._h != null) {
                                        Message message2 = new Message();
                                        message2.obj = cmdRequest;
                                        message2.arg1 = message.arg1;
                                        cmdRequest._h.sendMessage(message2);
                                        return;
                                    }
                                    Log.e("lzhmsg", cmdRequest._trcd + " invalid");
                                    return;
                                }
                                return;
                            }
                            CmdRequest cmdRequest2 = (CmdRequest) message.obj;
                            if (cmdRequest2 != null) {
                                if (cmdRequest2.sj != null) {
                                    cmdRequest2.sj.onResponse(cmdRequest2);
                                    return;
                                }
                                if (cmdRequest2._h != null) {
                                    Message message3 = new Message();
                                    message3.obj = cmdRequest2;
                                    message3.arg1 = message.arg1;
                                    cmdRequest2._h.sendMessage(message3);
                                    return;
                                }
                                Log.e("lzhmsg", cmdRequest2._trcd + " invalid");
                            }
                        }
                    };
                }
                if (this.mUpdateThread == null) {
                    HandlerThread handlerThread2 = new HandlerThread(getPackageName(), 10);
                    this.mUpdateThread = handlerThread2;
                    handlerThread2.start();
                    this.mUpdateHandler = new Handler(this.mUpdateThread.getLooper()) { // from class: com.hyll.Utils.MyApplication.3
                        @Override // android.os.Handler
                        public void handleMessage(Message message) {
                            if (message.arg2 == 4097) {
                                UtilsApp.getCfg().set("tid", "");
                                UtilsApp.getCfg().set("tname", "");
                                UtilsField.setDefaultTid();
                                return;
                            }
                            if (message.arg1 == 0) {
                                CmdRequest cmdRequest = (CmdRequest) message.obj;
                                if (cmdRequest != null) {
                                    if (cmdRequest.sj != null) {
                                        cmdRequest.sj.onResponse(cmdRequest);
                                        return;
                                    }
                                    if (cmdRequest._h != null) {
                                        Message message2 = new Message();
                                        message2.obj = cmdRequest;
                                        message2.arg1 = message.arg1;
                                        cmdRequest._h.sendMessage(message2);
                                        return;
                                    }
                                    Log.e("lzhmsg", cmdRequest._trcd + " invalid");
                                    return;
                                }
                                return;
                            }
                            CmdRequest cmdRequest2 = (CmdRequest) message.obj;
                            if (cmdRequest2 != null) {
                                if (cmdRequest2.sj != null) {
                                    cmdRequest2.sj.onResponse(cmdRequest2);
                                    return;
                                }
                                if (cmdRequest2._h != null) {
                                    Message message3 = new Message();
                                    message3.obj = cmdRequest2;
                                    message3.arg1 = message.arg1;
                                    cmdRequest2._h.sendMessage(message3);
                                    return;
                                }
                                Log.e("lzhmsg", cmdRequest2._trcd + " invalid");
                            }
                        }
                    };
                }
            }
        }
    }

    public static void postMessage(Message message) {
        if (getInstance() == null) {
            getInstance().checkThread();
        }
        if (getInstance().mWorkHandler != null) {
            getInstance().mWorkHandler.sendMessage(message);
        }
    }

    public static Looper workLooper() {
        if (getInstance() == null) {
            getInstance().checkThread();
        }
        return getInstance().hWorkLooper;
    }

    public static void postRunable(Runnable runnable) {
        if (getInstance() == null) {
            getInstance().checkThread();
        }
        if (getInstance().mWorkHandler != null) {
            getInstance().mWorkHandler.post(runnable);
        }
    }

    public static void postUpdate(Runnable runnable) {
        if (getInstance() == null) {
            getInstance().checkThread();
        }
        if (getInstance().mUpdateHandler != null) {
            getInstance().mUpdateHandler.post(runnable);
        } else {
            Log.e("Myapplicaion", "postUpdate");
        }
    }

    @Override // android.app.Application
    public void onCreate() {
        super.onCreate();
        Log.e("lzhtime1", System.currentTimeMillis() + "");
        this.anionble = new BluetoothLeAnion(this);
        String processName = Utils.getProcessName(this, Process.myPid());
        if (processName != null) {
            Log.e("processName", processName);
            if (processName.equals(packName())) {
                UtilsApp.checkAppStatus();
                Server.checkDomain();
                checkThread();
                mInstance = this;
                this.mutils = new MediaUtil(this);
                SpUtil.getInstance().init(this);
                DbUtil.getInstance();
                this.cmdbuild = new CmdBuilder(this);
                AppForeBackStatusCallback appForeBackStatusCallback = new AppForeBackStatusCallback();
                this._forcebackground = appForeBackStatusCallback;
                registerActivityLifecycleCallbacks(appForeBackStatusCallback);
                PushUtils.initApplication(this);
                new Handler(Looper.getMainLooper()).postDelayed(new Runnable() { // from class: com.hyll.Utils.MyApplication.4
                    @Override // java.lang.Runnable
                    public void run() {
                        try {
                            MyApplication.this.initBle();
                        } catch (Exception e) {
                            e.printStackTrace();
                            MyApplication.this._initble = false;
                        }
                    }
                }, b.a);
            }
        }
        Log.e("lzhtime2", System.currentTimeMillis() + "");
    }

    @Override // android.app.Application, android.content.ComponentCallbacks
    public void onLowMemory() {
        super.onLowMemory();
        LogManager.e("memory", "onLowMemory", new Object[0]);
        appStatus = -1;
    }

    @Override // android.app.Application, android.content.ComponentCallbacks2
    public void onTrimMemory(int i) {
        super.onTrimMemory(i);
        if (i == 60 || i == 80) {
            appStatus = -1;
            LogManager.e("tmemory" + i, "onTrimMemory", new Object[0]);
        }
    }

    public static MyApplication getInstance() {
        return mInstance;
    }

    @Override // android.app.Application
    public void onTerminate() {
        super.onTerminate();
        BluetoothControl.unregisterReceiver(this);
        unregisterReceiver(BluetoothControl.mGattUpdateReceiver);
        DbUtil.getInstance().clear();
    }

    @Override // android.app.Application, android.content.ComponentCallbacks
    public void onConfigurationChanged(Configuration configuration) {
        super.onConfigurationChanged(configuration);
    }

    public static BluetoothLeAnion bleAnion() {
        return getInstance().anionble;
    }

    public static BluetoothLeOBD_Ble getObdble4() {
        return getInstance().obdble;
    }

    public static boolean isBackground() {
        if (getInstance()._forcebackground != null) {
            return getInstance()._forcebackground.isBackground();
        }
        return true;
    }

    public static void setForceground() {
        if (getInstance()._forcebackground != null) {
            getInstance()._forcebackground.setForceground();
        }
    }

    public void loadThird(Activity activity) {
        try {
            initThird(activity);
            initBugly();
        } catch (Exception e) {
            e.printStackTrace();
            UtilsDialog.showAlert("微信支付加载失败", e.getMessage(), "确定", null);
        }
    }

    public void onSaveInstanceState(Bundle bundle) {
        ImageLoader.clear();
        UtilsApp.onSaveInstanceState();
        UtilsField.onSaveInstanceState();
    }

    public void onRestoreInstanceState(Bundle bundle) {
        onRestoreInstanceState();
    }

    public void onRestoreInstanceState() {
        UtilsField.onRestoreInstanceState();
        UtilsApp.onRestoreInstanceState();
    }

    public synchronized void initBle() {
        if (this._initble) {
            return;
        }
        if (UtilsApp.gsAppCfg().get("application.sys.bleauto").equals("0")) {
            this._bleauto = false;
        }
        initAltBle();
        this._bleprfix = UtilsApp.gsAppCfg().get("application.sys.ble_prefix");
        if (UtilsField.isBlePke() || UtilsField.isShake()) {
            BluetoothControl.checkAutoConnect();
        }
    }

    private void initAltBle() {
        BeaconManager beaconManager = this.beaconManager;
        if (beaconManager != null) {
            beaconManager.removeAllRangeNotifiers();
            this.beaconManager.removeAllMonitorNotifiers();
            try {
                try {
                    this.region = new Region("com.hyll." + Distribute.getDistribute(), null, null, null);
                    try {
                        this.beaconManager.bind(mInstance);
                        this.beaconManager.setNonBeaconLeScanCallback(mInstance);
                        this.beaconManager.startMonitoringBeaconsInRegion(this.region);
                        return;
                    } catch (Exception e) {
                        e.printStackTrace();
                        return;
                    }
                } catch (IllegalArgumentException e2) {
                    e2.printStackTrace();
                    return;
                } catch (IllegalStateException e3) {
                    e3.printStackTrace();
                    return;
                }
            } catch (Exception e4) {
                e4.printStackTrace();
                return;
            }
        }
        this._initble = true;
        UtilsField.updateBtSt();
        this._bleSrv = new BluetoothLeService();
        BluetoothControl.init();
        BluetoothControl.checkBLE(mInstance);
        BluetoothControl.registerReceiver(mInstance);
        BeaconManager instanceForApplication = BeaconManager.getInstanceForApplication(mInstance);
        this.beaconManager = instanceForApplication;
        instanceForApplication.setEnableScheduledScanJobs(false);
        this.beaconManager.setBackgroundMode(false);
        if (!UtilsField.ibeaconLayout().isEmpty()) {
            Log.e("lzhibeaon", UtilsField.ibeaconLayout());
            this.beaconManager.getBeaconParsers().clear();
            this.beaconManager.getBeaconParsers().add(new BeaconParser().setBeaconLayout(UtilsField.ibeaconLayout()));
            BeaconManager.setRssiFilterImplClass(RunningAverageRssiFilter.class);
            RunningAverageRssiFilter.setSampleExpirationMilliseconds(2000L);
        }
        try {
            this.region = new Region("com.hyll." + Distribute.getDistribute(), null, null, null);
            this.beaconManager.setBackgroundBetweenScanPeriod(b.a);
            this.beaconManager.setBackgroundScanPeriod(RangedBeacon.DEFAULT_MAX_TRACKING_AGE);
            this.beaconManager.setForegroundBetweenScanPeriod(b.a);
            this.beaconManager.setForegroundScanPeriod(7000L);
            this.beaconManager.bind(mInstance);
            this.beaconManager.setNonBeaconLeScanCallback(mInstance);
            this.beaconManager.disableForegroundServiceScanning();
            this.beaconManager.startMonitoringBeaconsInRegion(this.region);
            setBleBgForce();
        } catch (IllegalArgumentException e5) {
            e5.printStackTrace();
        } catch (IllegalStateException e6) {
            e6.printStackTrace();
        } catch (Exception e7) {
            e7.printStackTrace();
        }
        LogManager.setVerboseLoggingEnabled(true);
    }

    public void restartBleScan() {
        long jCurrentTimeMillis = System.currentTimeMillis();
        if (jCurrentTimeMillis - this._tblescan < 2000) {
            return;
        }
        BeaconManager beaconManager = this.beaconManager;
        if (beaconManager == null) {
            initBle();
            return;
        }
        this._tblescan = jCurrentTimeMillis;
        try {
            beaconManager.stopMonitoringBeaconsInRegion(this.region);
            new Handler(Looper.getMainLooper()).postDelayed(new Runnable() { // from class: com.hyll.Utils.MyApplication.5
                @Override // java.lang.Runnable
                public void run() {
                    try {
                        MyApplication.this.beaconManager.startMonitoringBeaconsInRegion(MyApplication.this.region);
                    } catch (RemoteException e) {
                        e.printStackTrace();
                    }
                }
            }, 200L);
        } catch (Exception unused) {
        }
    }

    public void stopBleScan() {
        Region region;
        BeaconManager beaconManager = this.beaconManager;
        if (beaconManager == null || (region = this.region) == null) {
            initBle();
        } else {
            try {
                beaconManager.stopMonitoringBeaconsInRegion(region);
            } catch (Exception unused) {
            }
        }
    }

    public void startBleScan() {
        Region region;
        BeaconManager beaconManager = this.beaconManager;
        if (beaconManager == null || (region = this.region) == null) {
            initBle();
        } else {
            try {
                beaconManager.startMonitoringBeaconsInRegion(region);
            } catch (Exception unused) {
            }
        }
    }

    public static void startBleBgForce() throws IllegalStateException {
        getInstance().setBleBgForce();
    }

    public void setBleBgForce() throws IllegalStateException {
        if (ConfigActivity._mainAct == null || this.beaconManager == null) {
            return;
        }
        if (UtilsField.bleForeground() && UtilsField.btpke()) {
            setForcegroundService();
        } else {
            this.beaconManager.disableForegroundServiceScanning();
        }
    }

    public static void startForcegroundService() {
        getInstance().setForcegroundService();
    }

    public void setForcegroundService() {
        if (!UtilsField.bleForeground() || this.beaconManager == null || ConfigActivity._mainAct == null) {
            return;
        }
        try {
            if (Build.VERSION.SDK_INT >= 26) {
                Notification.Builder builder = new Notification.Builder(getInstance());
                builder.setSmallIcon(ConfigActivity._mainAct.getIcon());
                builder.setContentTitle(Lang.get("lang.tips.blefore"));
                ((NotificationManager) getInstance().getSystemService("notification")).createNotificationChannel(new NotificationChannel("1", "com.hyll." + Distribute.getDistribute(), 4));
                builder.setChannelId("1");
                builder.setContentIntent(PendingIntent.getActivity(getInstance(), 0, new Intent(getInstance(), (Class<?>) ConfigActivity._mainAct.getMainClass()), AMapEngineUtils.HALF_MAX_P20_WIDTH));
                this.beaconManager.enableForegroundServiceScanning(builder.build(), 6366038);
            } else {
                Notification.Builder builder2 = new Notification.Builder(getInstance());
                builder2.setSmallIcon(ConfigActivity._mainAct.getIcon());
                builder2.setContentIntent(PendingIntent.getActivity(getInstance(), 0, new Intent(getInstance(), (Class<?>) ConfigActivity._mainAct.getMainClass()), AMapEngineUtils.HALF_MAX_P20_WIDTH));
                this.beaconManager.enableForegroundServiceScanning(builder2.build(), 6366038);
            }
        } catch (NullPointerException e) {
            e.printStackTrace();
        } catch (Exception e2) {
            e2.printStackTrace();
        }
    }

    public void reinitBle() {
        if (this.beaconManager == null) {
            return;
        }
        this.lastime = System.currentTimeMillis() - 500;
    }

    public void onDisconnect() {
        this.retry = 0;
        this.ble_tid = "";
    }

    @Override // org.altbeacon.beacon.MonitorNotifier
    public void didEnterRegion(Region region) {
        Log.e("lzhIBeacon", "didEnterRegion");
    }

    @Override // org.altbeacon.beacon.MonitorNotifier
    public void didExitRegion(Region region) {
        Log.e("lzhIBeacon", "didExitRegion");
    }

    @Override // org.altbeacon.beacon.MonitorNotifier
    public void didDetermineStateForRegion(int i, Region region) {
        Log.e("lzhIBeacon", "didDetermineStateForRegion");
    }

    public void setBleCallback(BleCallback bleCallback) {
        this._blecb = bleCallback;
        startBleScan();
    }

    public void setBtIdle(long j) {
        BluetoothControl.disconnect();
    }

    @Override // org.altbeacon.beacon.service.scanner.NonBeaconLeScanCallback
    public void onNonBeaconLeScan(BluetoothDevice bluetoothDevice, int i, byte[] bArr) {
        long jCurrentTimeMillis = System.currentTimeMillis();
        if (this._bleauto) {
            checkThread();
            if (bluetoothDevice != null) {
                BleCallback bleCallback = this._blecb;
                if (bleCallback != null) {
                    bleCallback.addBle(bluetoothDevice.getName(), bluetoothDevice.getAddress(), i);
                    return;
                }
                String name = bluetoothDevice.getName();
                if (this._bleprfix.isEmpty() || name == null || name.startsWith(this._bleprfix)) {
                    if (!BluetoothControl.isConnected()) {
                        if (BluetoothControl.checkDevice(bluetoothDevice)) {
                            LogManager.e("find ble", bluetoothDevice.getAddress() + "=" + bluetoothDevice.getName(), new Object[0]);
                            if (UtilsField.supportBtBle()) {
                                if (jCurrentTimeMillis - this.lastime > 1300) {
                                    if (!this.ble_tid.equals(name)) {
                                        this.ble_tid = name;
                                        return;
                                    }
                                    this.retry++;
                                    this.lastime = jCurrentTimeMillis;
                                    LogManager.e(e.p, "connect to" + bluetoothDevice.getAddress() + "=" + bluetoothDevice.getName(), new Object[0]);
                                    BLESend.scanRecord = bArr;
                                    UtilsVar.setBTMac(UtilsField.tid(), bluetoothDevice.getAddress());
                                    setConnected();
                                    BluetoothControl.connect();
                                }
                            } else if (jCurrentTimeMillis - this.tunsup > b.a) {
                                this.tunsup = jCurrentTimeMillis;
                                LogManager.e("not support ble", bluetoothDevice.getAddress() + "=" + bluetoothDevice.getName(), new Object[0]);
                            }
                        } else if (name != null) {
                            if (!name.contains("HUHANG OBD") && !name.contains("CARSTON") && name.contains("OBDIICLOUD")) {
                                if (this.obdble == null) {
                                    this.obdble = new BluetoothLeOBD_Ble(this);
                                }
                                this.obdble.connect(bluetoothDevice.getAddress());
                            }
                        } else if (jCurrentTimeMillis - this.tunsup > b.a) {
                            this.tunsup = jCurrentTimeMillis;
                        }
                    }
                    if (BluetoothControl.isConnected() || !BluetoothControl.checkDevice(bluetoothDevice) || jCurrentTimeMillis - this.tlogtn <= b.a) {
                        return;
                    }
                    this.tlogtn = jCurrentTimeMillis;
                    Log.i("lzhdevice", bluetoothDevice.getAddress() + "=" + bluetoothDevice.getName());
                }
            }
        }
    }

    public SocialApi getSocialApi() {
        return this.mSocialApi;
    }

    public void initThird(Activity activity) {
        String str = UtilsApp.gsAppCfg().get("application.third.qq.appid");
        if (!str.isEmpty()) {
            PlatformConfig.setQQ(str);
        }
        if (!UtilsApp.gsAppCfg().get("application.third.weixin.appid").isEmpty()) {
            String str2 = UtilsApp.gsAppCfg().get("application.third.weixin.appid");
            PlatformConfig.setWeixin(str2);
            WXPay.init(activity, str2);
        }
        this.mSocialApi = SocialApi.get(getApplicationContext());
    }

    public void initBugly() {
        String str = UtilsApp.gsAppCfg().get("application.third.bugly.android");
        if (initbugly) {
            return;
        }
        initbugly = true;
        if (str.isEmpty()) {
            return;
        }
        CrashReport.UserStrategy userStrategy = new CrashReport.UserStrategy(getApplicationContext());
        userStrategy.setAppChannel(Distribute.getDistribute());
        userStrategy.setAppPackageName(getPackageName());
        try {
            CrashReport.initCrashReport(getApplicationContext(), str, false, userStrategy);
        } catch (Exception unused) {
        }
    }

    public static boolean isActivie() {
        return gsActive;
    }

    public static boolean isScreenOn() {
        PowerManager powerManager = (PowerManager) mInstance.getSystemService("power");
        if (powerManager == null) {
            return false;
        }
        if (Build.VERSION.SDK_INT < 21) {
            return powerManager.isScreenOn();
        }
        return powerManager.isInteractive();
    }

    public String packName() {
        return "com.hyll." + distribute();
    }
}
