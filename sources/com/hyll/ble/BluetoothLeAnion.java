package com.hyll.ble;

import android.bluetooth.BluetoothAdapter;
import android.bluetooth.BluetoothDevice;
import android.bluetooth.BluetoothGatt;
import android.bluetooth.BluetoothGattCallback;
import android.bluetooth.BluetoothGattCharacteristic;
import android.bluetooth.BluetoothGattDescriptor;
import android.bluetooth.BluetoothGattService;
import android.bluetooth.BluetoothManager;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.os.Message;
import android.util.ArrayMap;
import android.util.Log;
import com.alipay.sdk.m.u.b;
import com.alipay.sdk.m.x.d;
import com.hyll.Utils.Hex;
import com.hyll.Utils.MyApplication;
import com.hyll.Utils.TreeNode;
import com.hyll.Utils.UtilsField;
import com.hyll.export.UtilsVar;
import com.lzy.okgo.OkGo;
import com.lzy.okgo.model.HttpHeaders;
import java.lang.reflect.Method;
import java.util.ConcurrentModificationException;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.altbeacon.beacon.logging.LogManager;
import org.altbeacon.beacon.service.RangedBeacon;

/* loaded from: classes2.dex */
public class BluetoothLeAnion {
    public static String ACTION_DATA_AVAILABLE = "com.example.blue4ftooth.le.ACTION_DATA_AVAILABLE";
    public static String ACTION_GATT_CONNECTED = "com.example.bluetooth.le.ACTION_GATT_CONNECTED";
    public static String ACTION_GATT_DISCONNECTED = "com.example.bluetooth.le.ACTION_GATT_DISCONNECTED";
    public static String ACTION_GATT_SERVICES_DISCOVERED = "com.example.bluetooth.le.ACTION_GATT_SERVICES_DISCOVERED";
    public static String ACTION_ShakeUtils_LOCK = "com.example.bluetooth.le.ACTION_ShakeUtils_LOCK";
    public static String ACTION_ShakeUtils_UNLOCK = "com.example.bluetooth.le.ACTION_ShakeUtils_UNLLOCK";
    public static String EXTRA_DATA = "com.example.bluetooth.le.EXTRA_DATA";
    public static String MY_SERVICE_UUID_KEY = "";
    public static String MY_SERVICE_UUID_NOTI = "";
    public static String MY_SERVICE_UUID_READ = "0000FFE1-0000-1000-8000-00805F9B34FB";
    public static String MY_SERVICE_UUID_SERVICE = "0000FFE0-0000-1000-8000-00805F9B34FB";
    public static String MY_SERVICE_UUID_WRITE = "0000FFE1-0000-1000-8000-00805F9B34FB";
    private static final String TAG = "BluetoothLeAnion";
    public static UUID UUID_SERVICE;
    public static UUID UUID_WRITE;
    public static BluetoothLeAnion _me;
    static int i;
    public BluetoothDevice _device;
    long _discount;
    public Context _srv;
    private long _tmcon;
    private long _tmdis;
    public long _tmrefcache;
    public BleOFAN_MOD bleobd;
    public long commtime;
    public long conntime;
    Handler hServiceWait;
    public String mAddr;
    private BluetoothAdapter mBluetoothAdapter;
    private BluetoothGatt mBluetoothGatt;
    private BluetoothManager mBluetoothManager;
    protected final Handler mCheck;
    private boolean mConnected;
    private int mConnectionState;
    public boolean mCrash;
    private final BluetoothGattCallback mGattCallback;
    public BluetoothGattCharacteristic mGattCharacteristicNoti;
    public BluetoothGattCharacteristic mGattCharacteristicRead;
    public BluetoothGattCharacteristic mGattCharacteristicWrite;
    public BroadcastReceiver mGattUpdateReceiver;
    protected final Handler mHandler;
    public int mRunFlag;
    public String mTid;
    public Map<String, Integer> retryList;
    long tmchk1;
    long tmchk2;

    public BluetoothLeAnion() {
        this.mConnectionState = 0;
        this.mRunFlag = 0;
        this._tmdis = 0L;
        this._tmcon = 0L;
        this.mCrash = false;
        this.mConnected = false;
        this.mAddr = "";
        this.bleobd = new BleOFAN_MOD(this);
        this.hServiceWait = new Handler(new Handler.Callback() { // from class: com.hyll.ble.BluetoothLeAnion.1
            @Override // android.os.Handler.Callback
            public boolean handleMessage(Message message) {
                return false;
            }
        });
        this.tmchk2 = 0L;
        this.tmchk1 = 0L;
        this._discount = 0L;
        this.mGattCallback = new BluetoothGattCallback() { // from class: com.hyll.ble.BluetoothLeAnion.4
            @Override // android.bluetooth.BluetoothGattCallback
            public void onReadRemoteRssi(BluetoothGatt bluetoothGatt, int i2, int i3) {
            }

            @Override // android.bluetooth.BluetoothGattCallback
            public void onConnectionStateChange(BluetoothGatt bluetoothGatt, int i2, int i3) {
                synchronized (BluetoothLeAnion.this) {
                    long jCurrentTimeMillis = System.currentTimeMillis();
                    if (i3 == 2) {
                        bluetoothGatt.getDevice();
                        BluetoothLeAnion.this.mConnectionState = 2;
                        LogManager.i(BluetoothLeAnion.TAG, "Connected to GATT server.", new Object[0]);
                        BluetoothLeAnion.this.mBluetoothGatt = bluetoothGatt;
                        Log.i(BluetoothLeAnion.TAG, "Attempting to start service discovery:" + BluetoothLeAnion.this.mBluetoothGatt.discoverServices());
                        BluetoothLeAnion.this.waitService();
                        MyApplication.getInstance().checkThread();
                        BluetoothLeAnion.this.commtime = 0L;
                        BluetoothLeAnion.this.conntime = 0L;
                        BluetoothLeAnion.this._tmcon = jCurrentTimeMillis;
                        BluetoothLeAnion.this._discount = 0L;
                        BLESend.setBleAnion(BluetoothLeAnion.this.bleobd);
                    } else if (i3 == 0) {
                        BluetoothLeAnion.i++;
                        if (BluetoothLeAnion.this.mBluetoothGatt != null) {
                            if (!BluetoothLeAnion.this.mBluetoothGatt.equals(bluetoothGatt)) {
                                BluetoothLeAnion.this.mBluetoothGatt.disconnect();
                                BluetoothLeAnion.this.mBluetoothGatt.close();
                                BluetoothLeAnion.this.mBluetoothGatt = null;
                            }
                        } else {
                            BluetoothLeAnion.this.mBluetoothGatt = null;
                        }
                        bluetoothGatt.close();
                        BluetoothLeAnion.this._tmdis = jCurrentTimeMillis;
                        BluetoothLeAnion.this.conntime = 0L;
                        BluetoothLeAnion.this.mConnectionState = 0;
                    } else if (i3 == 3) {
                        BluetoothLeAnion.this.mConnectionState = 3;
                    } else if (i3 == 1) {
                        BluetoothLeAnion.this.mConnectionState = 1;
                    }
                }
            }

            @Override // android.bluetooth.BluetoothGattCallback
            public void onServicesDiscovered(BluetoothGatt bluetoothGatt, int i2) {
                if (i2 != 0) {
                    Log.w(BluetoothLeAnion.TAG, "onServicesDiscovered received: " + i2);
                } else {
                    BluetoothLeAnion.this.displayGattServices(bluetoothGatt.getServices());
                }
            }

            @Override // android.bluetooth.BluetoothGattCallback
            public void onCharacteristicRead(BluetoothGatt bluetoothGatt, BluetoothGattCharacteristic bluetoothGattCharacteristic, int i2) {
                if (i2 == 0) {
                    BluetoothLeAnion.this.broadcastUpdate(BluetoothLeAnion.ACTION_DATA_AVAILABLE, bluetoothGattCharacteristic);
                }
            }

            @Override // android.bluetooth.BluetoothGattCallback
            public void onCharacteristicWrite(BluetoothGatt bluetoothGatt, BluetoothGattCharacteristic bluetoothGattCharacteristic, int i2) {
                String string;
                byte[] value = bluetoothGattCharacteristic.getValue();
                if (value == null || value.length <= 0) {
                    string = "";
                } else {
                    StringBuilder sb = new StringBuilder(value.length);
                    for (byte b : value) {
                        sb.append(String.format("%02X", Byte.valueOf(b)));
                    }
                    string = sb.toString();
                }
                if (i2 == 0) {
                    return;
                }
                int iIntValue = BluetoothLeAnion.this.retryList.containsKey(string) ? BluetoothLeAnion.this.retryList.get(string).intValue() : 0;
                if (iIntValue > 0) {
                    BluetoothLeAnion.this.writeCharacteristic(bluetoothGattCharacteristic, string, iIntValue - 1);
                    LogManager.e("BLE notify", "resend failed " + i2 + string, new Object[0]);
                } else {
                    LogManager.e("BLE notify", "Send failed" + i2 + string, new Object[0]);
                }
            }

            @Override // android.bluetooth.BluetoothGattCallback
            public void onCharacteristicChanged(BluetoothGatt bluetoothGatt, BluetoothGattCharacteristic bluetoothGattCharacteristic) {
                BluetoothLeAnion.this.broadcastUpdate(BluetoothLeAnion.ACTION_DATA_AVAILABLE, bluetoothGattCharacteristic);
            }
        };
        this._tmrefcache = 0L;
        this.commtime = 0L;
        this.conntime = 0L;
        this.retryList = new ArrayMap();
        this.mHandler = new Handler(Looper.myLooper());
        this.mCheck = new Handler(Looper.myLooper());
    }

    public int connState() {
        return this.mConnectionState;
    }

    public void onTimer() {
        BleOFAN_MOD bleOFAN_MOD = this.bleobd;
        if (bleOFAN_MOD != null) {
            bleOFAN_MOD.checkThread();
        }
    }

    public boolean isConnected() {
        return this.mBluetoothGatt != null;
    }

    public boolean checkCharatis() {
        return this.mGattCharacteristicWrite != null;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void checkService() {
        this.tmchk2 = System.currentTimeMillis();
        this.hServiceWait.postDelayed(new Runnable() { // from class: com.hyll.ble.BluetoothLeAnion.2
            @Override // java.lang.Runnable
            public void run() {
                long jCurrentTimeMillis = System.currentTimeMillis();
                if (BluetoothLeAnion.this.checkCharatis() || jCurrentTimeMillis - BluetoothLeAnion.this.tmchk2 <= 1300 || jCurrentTimeMillis - BluetoothLeAnion.this.tmchk1 <= 2000) {
                    return;
                }
                BluetoothLeAnion.this.tmchk2 = System.currentTimeMillis();
                LogManager.i(BluetoothLeAnion.TAG, "Connected checkReceiver 2. disconnect", new Object[0]);
                try {
                    if (BluetoothLeAnion.this.mBluetoothGatt != null) {
                        BluetoothLeAnion bluetoothLeAnion = BluetoothLeAnion.this;
                        bluetoothLeAnion.displayGattServices(bluetoothLeAnion.mBluetoothGatt.getServices());
                        if (BluetoothLeAnion.this.mGattCharacteristicNoti != null) {
                            return;
                        }
                        BluetoothLeAnion.this.disconnect();
                    }
                } catch (NullPointerException | Exception unused) {
                }
            }
        }, RangedBeacon.DEFAULT_MAX_TRACKING_AGE);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void waitService() {
        this.tmchk1 = System.currentTimeMillis();
        this.hServiceWait.postDelayed(new Runnable() { // from class: com.hyll.ble.BluetoothLeAnion.3
            @Override // java.lang.Runnable
            public void run() {
                if (BluetoothLeAnion.this.mBluetoothGatt == null || BluetoothLeAnion.this.checkCharatis() || System.currentTimeMillis() - BluetoothLeAnion.this.tmchk1 <= 1300) {
                    return;
                }
                BluetoothLeAnion.this.tmchk1 = System.currentTimeMillis();
                LogManager.i(BluetoothLeAnion.TAG, "Connected checkReceiver 1.", new Object[0]);
                try {
                    BluetoothLeAnion bluetoothLeAnion = BluetoothLeAnion.this;
                    bluetoothLeAnion.displayGattServices(bluetoothLeAnion.mBluetoothGatt.getServices());
                } catch (NullPointerException | Exception unused) {
                }
                if (BluetoothLeAnion.this.mGattCharacteristicNoti != null) {
                    return;
                }
                BluetoothLeAnion.this.mBluetoothGatt.discoverServices();
                BluetoothLeAnion.this.checkService();
            }
        }, b.a);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void broadcastUpdate(String str, BluetoothGattCharacteristic bluetoothGattCharacteristic) {
        StringBuilder sb;
        boolean z;
        byte[] value;
        Intent intent = new Intent(str);
        if (!bluetoothGattCharacteristic.getUuid().toString().contains(MY_SERVICE_UUID_WRITE) || (value = bluetoothGattCharacteristic.getValue()) == null || value.length <= 0) {
            sb = null;
            z = false;
        } else {
            sb = new StringBuilder(value.length);
            for (byte b : value) {
                sb.append(String.format("%02X", Byte.valueOf(b)));
            }
            intent.putExtra(EXTRA_DATA, sb.toString());
            z = true;
        }
        if (bluetoothGattCharacteristic.getUuid().toString().contains(MY_SERVICE_UUID_READ)) {
            byte[] value2 = bluetoothGattCharacteristic.getValue();
            if (value2 != null && value2.length > 0) {
                StringBuilder sb2 = new StringBuilder(value2.length);
                for (byte b2 : value2) {
                    sb2.append(String.format("%02X", Byte.valueOf(b2)));
                }
                intent.putExtra(EXTRA_DATA, sb2.toString());
                sb = sb2;
                z = true;
            }
        } else {
            byte[] value3 = bluetoothGattCharacteristic.getValue();
            if (value3 != null && value3.length > 0) {
                sb = new StringBuilder(value3.length);
                for (byte b3 : value3) {
                    sb.append(String.format("%02X", Byte.valueOf(b3)));
                }
                intent.putExtra(EXTRA_DATA, sb.toString());
                z = true;
            }
        }
        if (!z || sb == null) {
            return;
        }
        try {
            this.bleobd.onRecvice(sb.toString());
        } catch (Exception e) {
            e.printStackTrace();
            LogManager.e("Broadcast", e.toString(), new Object[0]);
        }
    }

    public BluetoothLeAnion(Context context) {
        this.mConnectionState = 0;
        this.mRunFlag = 0;
        this._tmdis = 0L;
        this._tmcon = 0L;
        this.mCrash = false;
        this.mConnected = false;
        this.mAddr = "";
        this.bleobd = new BleOFAN_MOD(this);
        this.hServiceWait = new Handler(new Handler.Callback() { // from class: com.hyll.ble.BluetoothLeAnion.1
            @Override // android.os.Handler.Callback
            public boolean handleMessage(Message message) {
                return false;
            }
        });
        this.tmchk2 = 0L;
        this.tmchk1 = 0L;
        this._discount = 0L;
        this.mGattCallback = new BluetoothGattCallback() { // from class: com.hyll.ble.BluetoothLeAnion.4
            @Override // android.bluetooth.BluetoothGattCallback
            public void onReadRemoteRssi(BluetoothGatt bluetoothGatt, int i2, int i3) {
            }

            @Override // android.bluetooth.BluetoothGattCallback
            public void onConnectionStateChange(BluetoothGatt bluetoothGatt, int i2, int i3) {
                synchronized (BluetoothLeAnion.this) {
                    long jCurrentTimeMillis = System.currentTimeMillis();
                    if (i3 == 2) {
                        bluetoothGatt.getDevice();
                        BluetoothLeAnion.this.mConnectionState = 2;
                        LogManager.i(BluetoothLeAnion.TAG, "Connected to GATT server.", new Object[0]);
                        BluetoothLeAnion.this.mBluetoothGatt = bluetoothGatt;
                        Log.i(BluetoothLeAnion.TAG, "Attempting to start service discovery:" + BluetoothLeAnion.this.mBluetoothGatt.discoverServices());
                        BluetoothLeAnion.this.waitService();
                        MyApplication.getInstance().checkThread();
                        BluetoothLeAnion.this.commtime = 0L;
                        BluetoothLeAnion.this.conntime = 0L;
                        BluetoothLeAnion.this._tmcon = jCurrentTimeMillis;
                        BluetoothLeAnion.this._discount = 0L;
                        BLESend.setBleAnion(BluetoothLeAnion.this.bleobd);
                    } else if (i3 == 0) {
                        BluetoothLeAnion.i++;
                        if (BluetoothLeAnion.this.mBluetoothGatt != null) {
                            if (!BluetoothLeAnion.this.mBluetoothGatt.equals(bluetoothGatt)) {
                                BluetoothLeAnion.this.mBluetoothGatt.disconnect();
                                BluetoothLeAnion.this.mBluetoothGatt.close();
                                BluetoothLeAnion.this.mBluetoothGatt = null;
                            }
                        } else {
                            BluetoothLeAnion.this.mBluetoothGatt = null;
                        }
                        bluetoothGatt.close();
                        BluetoothLeAnion.this._tmdis = jCurrentTimeMillis;
                        BluetoothLeAnion.this.conntime = 0L;
                        BluetoothLeAnion.this.mConnectionState = 0;
                    } else if (i3 == 3) {
                        BluetoothLeAnion.this.mConnectionState = 3;
                    } else if (i3 == 1) {
                        BluetoothLeAnion.this.mConnectionState = 1;
                    }
                }
            }

            @Override // android.bluetooth.BluetoothGattCallback
            public void onServicesDiscovered(BluetoothGatt bluetoothGatt, int i2) {
                if (i2 != 0) {
                    Log.w(BluetoothLeAnion.TAG, "onServicesDiscovered received: " + i2);
                } else {
                    BluetoothLeAnion.this.displayGattServices(bluetoothGatt.getServices());
                }
            }

            @Override // android.bluetooth.BluetoothGattCallback
            public void onCharacteristicRead(BluetoothGatt bluetoothGatt, BluetoothGattCharacteristic bluetoothGattCharacteristic, int i2) {
                if (i2 == 0) {
                    BluetoothLeAnion.this.broadcastUpdate(BluetoothLeAnion.ACTION_DATA_AVAILABLE, bluetoothGattCharacteristic);
                }
            }

            @Override // android.bluetooth.BluetoothGattCallback
            public void onCharacteristicWrite(BluetoothGatt bluetoothGatt, BluetoothGattCharacteristic bluetoothGattCharacteristic, int i2) {
                String string;
                byte[] value = bluetoothGattCharacteristic.getValue();
                if (value == null || value.length <= 0) {
                    string = "";
                } else {
                    StringBuilder sb = new StringBuilder(value.length);
                    for (byte b : value) {
                        sb.append(String.format("%02X", Byte.valueOf(b)));
                    }
                    string = sb.toString();
                }
                if (i2 == 0) {
                    return;
                }
                int iIntValue = BluetoothLeAnion.this.retryList.containsKey(string) ? BluetoothLeAnion.this.retryList.get(string).intValue() : 0;
                if (iIntValue > 0) {
                    BluetoothLeAnion.this.writeCharacteristic(bluetoothGattCharacteristic, string, iIntValue - 1);
                    LogManager.e("BLE notify", "resend failed " + i2 + string, new Object[0]);
                } else {
                    LogManager.e("BLE notify", "Send failed" + i2 + string, new Object[0]);
                }
            }

            @Override // android.bluetooth.BluetoothGattCallback
            public void onCharacteristicChanged(BluetoothGatt bluetoothGatt, BluetoothGattCharacteristic bluetoothGattCharacteristic) {
                BluetoothLeAnion.this.broadcastUpdate(BluetoothLeAnion.ACTION_DATA_AVAILABLE, bluetoothGattCharacteristic);
            }
        };
        this._tmrefcache = 0L;
        this.commtime = 0L;
        this.conntime = 0L;
        this.retryList = new ArrayMap();
        this.mHandler = new Handler(Looper.myLooper());
        this.mCheck = new Handler(Looper.myLooper());
        Log.i("lzhBluetoothLeService", "onCreate");
        this._srv = context;
        this.mCrash = false;
        initialize();
        this.mRunFlag++;
        _me = this;
    }

    public void onDestroy() {
        _me = null;
    }

    public boolean initialize() {
        BluetoothManager bluetoothManager = (BluetoothManager) this._srv.getSystemService("bluetooth");
        this.mBluetoothManager = bluetoothManager;
        if (bluetoothManager == null) {
            LogManager.e(TAG, "Unable to initialize BluetoothManager.", new Object[0]);
            return false;
        }
        BluetoothAdapter adapter = bluetoothManager.getAdapter();
        this.mBluetoothAdapter = adapter;
        if (adapter != null) {
            return true;
        }
        LogManager.e(TAG, "Unable to obtain a BluetoothAdapter.", new Object[0]);
        return false;
    }

    public synchronized void refreshDeviceCache() {
        BluetoothGatt bluetoothGatt;
        long jCurrentTimeMillis = System.currentTimeMillis();
        long j = this._tmrefcache;
        if (jCurrentTimeMillis - j >= OkGo.DEFAULT_MILLISECONDS || j <= 0) {
            try {
                Method method = BluetoothGatt.class.getMethod(d.w, new Class[0]);
                if (method != null && (bluetoothGatt = this.mBluetoothGatt) != null) {
                    LogManager.i("blesrv", "refreshDeviceCache, is success:  " + ((Boolean) method.invoke(bluetoothGatt, new Object[0])).booleanValue(), new Object[0]);
                    this._tmrefcache = jCurrentTimeMillis;
                }
            } catch (Exception e) {
                LogManager.i("blesrv", "exception occur while refreshing device: " + e.getMessage(), new Object[0]);
                e.printStackTrace();
            }
        }
    }

    public void delayConnect() {
        this.mHandler.postDelayed(new Runnable() { // from class: com.hyll.ble.BluetoothLeAnion.5
            @Override // java.lang.Runnable
            public void run() {
                synchronized (BluetoothLeAnion.this) {
                    if (BluetoothLeAnion.this.mBluetoothGatt != null) {
                        return;
                    }
                    String bTMac = UtilsVar.getBTMac(UtilsField.tid());
                    if (!bTMac.isEmpty()) {
                        LogManager.i("action", "do async connect" + bTMac, new Object[0]);
                        BluetoothLeAnion bluetoothLeAnion = BluetoothLeAnion.this;
                        bluetoothLeAnion._device = bluetoothLeAnion.mBluetoothAdapter.getRemoteDevice(bTMac);
                        BluetoothLeAnion.this.commtime = System.currentTimeMillis();
                        BluetoothLeAnion.this.mConnectionState = 1;
                        if (Build.VERSION.SDK_INT >= 23) {
                            BluetoothLeAnion bluetoothLeAnion2 = BluetoothLeAnion.this;
                            bluetoothLeAnion2.mBluetoothGatt = bluetoothLeAnion2._device.connectGatt(BluetoothLeAnion.this._srv, false, BluetoothLeAnion.this.mGattCallback, 2);
                        } else {
                            BluetoothLeAnion bluetoothLeAnion3 = BluetoothLeAnion.this;
                            bluetoothLeAnion3.mBluetoothGatt = bluetoothLeAnion3._device.connectGatt(BluetoothLeAnion.this._srv, false, BluetoothLeAnion.this.mGattCallback);
                        }
                    }
                }
            }
        }, 500L);
    }

    public synchronized boolean connect(String str) {
        initialize();
        long jCurrentTimeMillis = System.currentTimeMillis();
        if (this.mBluetoothAdapter != null && str != null && !str.isEmpty()) {
            if (this.mConnectionState == 2) {
                return false;
            }
            if (this.mBluetoothGatt != null) {
                if (jCurrentTimeMillis - this.conntime > 4500) {
                    this.conntime = jCurrentTimeMillis;
                    disconnect();
                    return true;
                }
                LogManager.i("action", "skip connect" + str, new Object[0]);
                return false;
            }
            if (jCurrentTimeMillis > 0 && jCurrentTimeMillis - this.conntime < 1500) {
                return false;
            }
            this.conntime = jCurrentTimeMillis;
            this.mConnectionState = 1;
            LogManager.i("action", "do connect to:" + str, new Object[0]);
            this._device = this.mBluetoothAdapter.getRemoteDevice(str);
            if (Build.VERSION.SDK_INT >= 23) {
                this.mBluetoothGatt = this._device.connectGatt(this._srv, false, this.mGattCallback, 2);
            } else {
                this.mBluetoothGatt = this._device.connectGatt(this._srv, false, this.mGattCallback);
            }
            this.commtime = jCurrentTimeMillis;
            this.mAddr = str;
            this.mTid = str;
            return true;
        }
        LogManager.w(TAG, "connect not initialized or unspecified address.", new Object[0]);
        return false;
    }

    public void checkAutoConnect() {
        if (this.mBluetoothGatt != null || UtilsVar.getBTMac(UtilsField.tid()).isEmpty()) {
            return;
        }
        if (UtilsField.btpke() || UtilsField.btShake()) {
            delayConnect();
        }
    }

    public synchronized void disconnect() {
        initialize();
        if (this.mBluetoothAdapter != null && this.mBluetoothGatt != null) {
            this.mConnectionState = 3;
            LogManager.i("action", "disconnect", new Object[0]);
            BluetoothGatt bluetoothGatt = this.mBluetoothGatt;
            if (bluetoothGatt != null) {
                bluetoothGatt.disconnect();
                this.mConnected = false;
            }
            this.mBluetoothGatt = null;
            return;
        }
        LogManager.w("action", "disconnect not initialized", new Object[0]);
        this.mConnectionState = 0;
    }

    public synchronized void close() {
        this.commtime = System.currentTimeMillis() - 56000;
        this.mConnectionState = 0;
        if (this.mBluetoothGatt == null) {
            LogManager.i("action", HttpHeaders.HEAD_VALUE_CONNECTION_CLOSE, new Object[0]);
            return;
        }
        LogManager.i("action", HttpHeaders.HEAD_VALUE_CONNECTION_CLOSE, new Object[0]);
        this.mBluetoothGatt.close();
        this.mBluetoothGatt = null;
        this.mConnected = false;
    }

    public synchronized void readCharacteristic(BluetoothGattCharacteristic bluetoothGattCharacteristic) {
        BluetoothGatt bluetoothGatt;
        if (this.mBluetoothAdapter != null && (bluetoothGatt = this.mBluetoothGatt) != null && bluetoothGattCharacteristic != null) {
            if (bluetoothGatt.readCharacteristic(bluetoothGattCharacteristic)) {
                broadcastUpdate(ACTION_DATA_AVAILABLE, bluetoothGattCharacteristic);
            }
            return;
        }
        Log.w(TAG, "readCharacteristic not initialized" + this.mBluetoothAdapter + this.mBluetoothGatt + bluetoothGattCharacteristic);
    }

    public boolean writeCharacteristic(String str, int i2) {
        if (this.mBluetoothAdapter != null && this.mBluetoothGatt != null) {
            boolean z = this._device == null;
            BluetoothGattCharacteristic bluetoothGattCharacteristic = this.mGattCharacteristicWrite;
            if (!(z | (bluetoothGattCharacteristic == null))) {
                return writeCharacteristic(bluetoothGattCharacteristic, str, i2);
            }
        }
        Log.w(TAG, "writeCharacteristic not initialized" + this.mBluetoothAdapter + this.mBluetoothGatt);
        return false;
    }

    public synchronized boolean writeCharacteristic(BluetoothGattCharacteristic bluetoothGattCharacteristic, String str, int i2) {
        UUID uuid;
        BluetoothGattService service;
        BluetoothGattCharacteristic characteristic;
        if (this.mBluetoothAdapter != null && this.mBluetoothGatt != null && this._device != null) {
            this.retryList.remove(str);
            try {
                if (this.mConnectionState == 2 && (uuid = UUID_SERVICE) != null && (service = this.mBluetoothGatt.getService(uuid)) != null && (characteristic = service.getCharacteristic(UUID_WRITE)) != null) {
                    characteristic.setValue(Hex.getBytes(Hex.decodeHex(str.toCharArray())));
                    if (!this.mBluetoothGatt.writeCharacteristic(characteristic)) {
                        return true;
                    }
                    if (i2 > 0) {
                        this.retryList.put(str, Integer.valueOf(i2));
                    }
                    return false;
                }
            } catch (RuntimeException e) {
                LogManager.i("write", e.getLocalizedMessage(), new Object[0]);
                disconnect();
                e.printStackTrace();
            }
            return false;
        }
        Log.w(TAG, "writeCharacteristic not initialized" + this.mBluetoothAdapter + this.mBluetoothGatt + bluetoothGattCharacteristic);
        return false;
    }

    public synchronized void setCharacteristicNotification(BluetoothGattCharacteristic bluetoothGattCharacteristic, boolean z) {
        BluetoothGatt bluetoothGatt;
        List<BluetoothGattDescriptor> descriptors;
        List<BluetoothGattDescriptor> descriptors2;
        initialize();
        if (this.mBluetoothAdapter != null && (bluetoothGatt = this.mBluetoothGatt) != null) {
            boolean characteristicNotification = bluetoothGatt.setCharacteristicNotification(bluetoothGattCharacteristic, z);
            TreeNode treeNodeBleCfg = BluetoothControl.bleCfg();
            if (treeNodeBleCfg != null && treeNodeBleCfg.get("detail").equals("1")) {
                if (z) {
                    if (characteristicNotification && (descriptors2 = bluetoothGattCharacteristic.getDescriptors()) != null && descriptors2.size() > 0) {
                        for (BluetoothGattDescriptor bluetoothGattDescriptor : descriptors2) {
                            LogManager.e("BLE desc perm", String.format("%X", Integer.valueOf(bluetoothGattDescriptor.getPermissions())), new Object[0]);
                            bluetoothGattDescriptor.setValue(BluetoothGattDescriptor.ENABLE_NOTIFICATION_VALUE);
                            this.mBluetoothGatt.writeDescriptor(bluetoothGattDescriptor);
                        }
                    }
                } else if (characteristicNotification && (descriptors = bluetoothGattCharacteristic.getDescriptors()) != null && descriptors.size() > 0) {
                    for (BluetoothGattDescriptor bluetoothGattDescriptor2 : descriptors) {
                        bluetoothGattDescriptor2.setValue(BluetoothGattDescriptor.DISABLE_NOTIFICATION_VALUE);
                        this.mBluetoothGatt.writeDescriptor(bluetoothGattDescriptor2);
                    }
                }
            }
            return;
        }
        LogManager.w(TAG, "setCharacteristicNotification not initialized", new Object[0]);
    }

    public void displayGattServices(List<BluetoothGattService> list) {
        if (list == null) {
            return;
        }
        for (BluetoothGattService bluetoothGattService : list) {
            bluetoothGattService.getType();
            try {
                for (BluetoothGattCharacteristic bluetoothGattCharacteristic : bluetoothGattService.getCharacteristics()) {
                    if (bluetoothGattCharacteristic.getUuid().toString().toUpperCase().contains(MY_SERVICE_UUID_READ)) {
                        String str = TAG;
                        LogManager.e(str, "---->char uuid:" + bluetoothGattCharacteristic.getUuid(), new Object[0]);
                        LogManager.e(str, "---->ble bind :" + MY_SERVICE_UUID_READ, new Object[0]);
                        bluetoothGattCharacteristic.getDescriptors();
                        this.mGattCharacteristicRead = bluetoothGattCharacteristic;
                        this.mGattCharacteristicNoti = bluetoothGattCharacteristic;
                        setCharacteristicNotification(bluetoothGattCharacteristic, true);
                    }
                    if (bluetoothGattCharacteristic.getUuid().toString().toUpperCase().contains(MY_SERVICE_UUID_WRITE)) {
                        String str2 = TAG;
                        LogManager.e(str2, "---->char uuid:" + bluetoothGattCharacteristic.getUuid(), new Object[0]);
                        LogManager.e(str2, "---->ble bind :" + MY_SERVICE_UUID_WRITE, new Object[0]);
                        bluetoothGattCharacteristic.getDescriptors();
                        this.mGattCharacteristicWrite = bluetoothGattCharacteristic;
                    }
                }
            } catch (ConcurrentModificationException e) {
                e.printStackTrace();
            }
        }
    }
}
