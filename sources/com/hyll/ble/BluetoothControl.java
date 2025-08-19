package com.hyll.ble;

import android.bluetooth.BluetoothAdapter;
import android.bluetooth.BluetoothDevice;
import android.bluetooth.BluetoothGattCharacteristic;
import android.bluetooth.BluetoothGattService;
import android.bluetooth.BluetoothManager;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.os.Message;
import android.os.SystemClock;
import android.util.Log;
import android.widget.Toast;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import com.hyll.Controller.ConfigActivity;
import com.hyll.Data.DataHelper;
import com.hyll.Utils.FileUtils;
import com.hyll.Utils.Hex;
import com.hyll.Utils.Lang;
import com.hyll.Utils.MediaUtil;
import com.hyll.Utils.MyApplication;
import com.hyll.Utils.Shake;
import com.hyll.Utils.SystemMethod;
import com.hyll.Utils.TreeNode;
import com.hyll.Utils.UtilsApp;
import com.hyll.Utils.UtilsField;
import com.hyll.export.UtilsVar;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.ConcurrentModificationException;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import org.altbeacon.beacon.logging.LogManager;

/* loaded from: classes2.dex */
public class BluetoothControl {
    static final int CMD_FIND_BEGIN = 6;
    static final int CMD_FIND_END = 7;
    static final int CMD_GET_PASWD = 3;
    static final int CMD_LOGIN = 2;
    static final int CMD_SET_NAME = 5;
    static final int CMD_SET_PASWD = 4;
    static final int CMD_UNKNOWN = 0;
    static final int CMD_WAIT = 1;
    public static final String EXTRAS_DEVICE_ADDRESS = "DEVICE_ADDRESS";
    public static final String EXTRAS_DEVICE_NAME = "DEVICE_NAME";
    public static String MY_SERVICE_UUID_CTRL = "0000FFE2-0000-1000-8000-00805F9B34FB";
    public static String MY_SERVICE_UUID_KEY = "";
    public static String MY_SERVICE_UUID_MODE = "";
    public static String MY_SERVICE_UUID_NOTI = "";
    public static String MY_SERVICE_UUID_READ = "0000FFE1-0000-1000-8000-00805F9B34FB";
    public static String MY_SERVICE_UUID_SERVICE = "0000FFE0-0000-1000-8000-00805F9B34FB";
    public static String MY_SERVICE_UUID_WRITE = "0000FFE1-0000-1000-8000-00805F9B34FB";
    public static final String TAG = "BluetoothControl";
    public static UUID UUID_CTRL;
    public static UUID UUID_SERVICE;
    public static UUID UUID_WRITE;
    static TreeNode _blecfg;
    static String _bletype;
    private static HashMap<Integer, String> serviceTypes;
    public BluetoothAdapter mBluetoothAdapter;
    public BluetoothLeService mBluetoothLeService;
    public BluetoothGattCharacteristic mGattCharacteristicCtrl;
    public BluetoothGattCharacteristic mGattCharacteristicNoti;
    public BluetoothGattCharacteristic mGattCharacteristicRead;
    public BluetoothGattCharacteristic mGattCharacteristicWrite;
    public static ArrayList<Handler> _listen = new ArrayList<>();
    public static double _imin = 0.01d;
    public static double _imax = 1.9d;
    public static double _omin = 2.0d;
    public static double _omax = 4.99d;
    public static final BroadcastReceiver mGattUpdateReceiver = new BroadcastReceiver() { // from class: com.hyll.ble.BluetoothControl.1
        @Override // android.content.BroadcastReceiver
        public void onReceive(Context context, Intent intent) {
            String action = intent.getAction();
            if (BluetoothLeService.ACTION_GATT_CONNECTED.equals(action)) {
                MyApplication.getInstance().onConnected();
                UtilsApp.gsBtCtrl().mShake.checkShake();
                if (DataHelper.getcfg("config.setting.btvirbate", "1").equals("1")) {
                    MediaUtil.onVibrate();
                }
                UtilsField.setBtOnline(UtilsApp.gsBtCtrl().mTid, true);
                LogManager.i(BluetoothControl.TAG, "ACTION_GATT_CONNECTED", new Object[0]);
                return;
            }
            if (BluetoothLeService.ACTION_GATT_DISCONNECTED.equals(action)) {
                MyApplication.getInstance().onDisconnect();
                UtilsApp.gsBtCtrl().mShake.releaseShake();
                BluetoothControl.setDisconnect();
                LogManager.i(BluetoothControl.TAG, "ACTION_GATT_DISCONNECTED", new Object[0]);
                return;
            }
            if (BluetoothLeService.ACTION_GATT_SERVICES_DISCOVERED.equals(action)) {
                Log.i(BluetoothControl.TAG, "ACTION_GATT_SERVICES_DISCOVERED");
                if (UtilsApp.gsBtCtrl().mBluetoothLeService != null) {
                    BluetoothControl.displayGattServices(UtilsApp.gsBtCtrl().mBluetoothLeService.getSupportedGattServices());
                    return;
                }
                return;
            }
            if (BluetoothLeService.ACTION_DATA_AVAILABLE.equals(action)) {
                if (intent.getStringExtra(BluetoothLeService.EXTRA_DATA) == null) {
                    return;
                }
                intent.getStringExtra(BluetoothLeService.EXTRA_DATA);
                BluetoothControl.onMessage(intent.getStringExtra(BluetoothLeService.EXTRA_DATA));
                return;
            }
            if (BluetoothLeService.ACTION_ShakeUtils_LOCK.equals(action) || BluetoothLeService.ACTION_ShakeUtils_UNLOCK.equals(action)) {
                BLESend.Shake();
                LogManager.i("ShakeUtils", "ACTION_ShakeUtils Unlock", new Object[0]);
            } else {
                Log.i(BluetoothControl.TAG, intent.getStringExtra(BluetoothLeService.EXTRA_DATA));
            }
        }
    };
    static boolean chkinit = false;
    static Handler mHandlerAutConn = null;
    static long _tautoretry = 0;
    static int _lstcmd = 0;
    static long tlsendcmd = 0;
    public static long _retryseq = 0;
    private static long tmsfbg = 0;
    private static long tmsflst = 0;
    private static int tmsfcnt = 0;
    public static long tmsend = 0;
    protected static final Handler mHandler = new Handler(Looper.getMainLooper());
    public String mTid = "";
    public Shake mShake = new Shake();
    long shaketm = 0;

    static {
        HashMap<Integer, String> map = new HashMap<>();
        serviceTypes = map;
        map.put(0, "PRIMARY");
        serviceTypes.put(1, "SECONDARY");
    }

    public static TreeNode bleCfg(TreeNode treeNode) {
        if (treeNode == null) {
            return null;
        }
        String str = treeNode.get("dtype");
        if (str.length() < 5) {
            if (UtilsField.bleMode()) {
                UtilsApp.gsAppCfg().get("application.sys.ble_dtype").length();
            }
            return null;
        }
        if (str.equals("BLEBI")) {
            str = "ASD01";
        }
        if (_blecfg != null && str.equals(_bletype) && _blecfg.size() > 0) {
            return _blecfg;
        }
        String strSubstring = str.substring(0, 2);
        if (!treeNode.get("ble.blecode").isEmpty() && treeNode.has("ble.uuid")) {
            _bletype = str;
            _blecfg = treeNode.node("ble");
        } else if (UtilsField.bleMode()) {
            String strSubstring2 = str.substring(2, 5);
            if (strSubstring.equals("OF")) {
                _bletype = str;
                _blecfg = UtilsApp.loadBLE().node("application.btble." + strSubstring + FileUtils.FILE_EXTENSION_SEPARATOR + strSubstring2);
            } else {
                String strSubstring3 = str.substring(2, 3);
                _bletype = str;
                _blecfg = UtilsApp.loadBLE().node("application.btble." + strSubstring + FileUtils.FILE_EXTENSION_SEPARATOR + strSubstring3);
            }
        } else {
            String strSubstring4 = str.substring(2, 3);
            if (str.substring(0, 2).equals("CY")) {
                _bletype = str;
                _blecfg = UtilsApp.loadBLE().node("application.btble.CY");
            } else if (str.substring(0, 2).equals("OF")) {
                if (strSubstring4.charAt(0) < '0' || strSubstring4.charAt(0) > '9') {
                    strSubstring4 = str.substring(2, 4);
                }
                _bletype = str;
                _blecfg = UtilsApp.loadBLE().node("application.btble.OF." + strSubstring4);
            } else {
                _bletype = str;
                _blecfg = UtilsApp.loadBLE().node("application.btble." + strSubstring + FileUtils.FILE_EXTENSION_SEPARATOR + strSubstring4);
            }
        }
        LogManager.e("ble" + str, _blecfg.toJson(), new Object[0]);
        return _blecfg;
    }

    public static TreeNode bleCfg() {
        return bleCfg(UtilsField.curdev());
    }

    public static void init() {
        TreeNode treeNodeBleCfg = bleCfg();
        if (treeNodeBleCfg != null && !treeNodeBleCfg.get("uuid.ctrl").isEmpty() && !treeNodeBleCfg.get("uuid.service").isEmpty()) {
            MY_SERVICE_UUID_SERVICE = treeNodeBleCfg.get("uuid.service");
            MY_SERVICE_UUID_WRITE = treeNodeBleCfg.get("uuid.cfg");
            MY_SERVICE_UUID_CTRL = treeNodeBleCfg.get("uuid.ctrl");
            MY_SERVICE_UUID_NOTI = treeNodeBleCfg.get("uuid.noti");
            MY_SERVICE_UUID_KEY = treeNodeBleCfg.get("uuid.mask");
            MY_SERVICE_UUID_MODE = treeNodeBleCfg.get("uuid.mode");
            updateDisList();
            return;
        }
        MY_SERVICE_UUID_WRITE = "FFE1";
        MY_SERVICE_UUID_CTRL = "FFE1";
    }

    public static void checkShake() {
        if (UtilsApp.gsBtCtrl().mShake == null || !isConnected()) {
            return;
        }
        long jCurrentTimeMillis = System.currentTimeMillis();
        if (jCurrentTimeMillis - UtilsApp.gsBtCtrl().shaketm > 1000) {
            UtilsApp.gsBtCtrl().shaketm = jCurrentTimeMillis;
            UtilsApp.gsBtCtrl().mShake.checkShake();
        }
    }

    public static void updateShake() {
        if (UtilsApp.gsBtCtrl().mShake != null) {
            UtilsApp.gsBtCtrl().mShake.initShakeParm();
        }
    }

    public static void initShake() {
        if (UtilsApp.gsBtCtrl().mShake != null) {
            UtilsApp.gsBtCtrl().mShake.checkScreen();
        }
    }

    public static void updateDisList() {
        UtilsApp.gsIbeacon().updateDisList();
    }

    public static String getMask() {
        return MY_SERVICE_UUID_KEY;
    }

    public static void setDisconnect() {
        BLESend.setConnect(false);
        BLESend.setDisConnect();
        UtilsField.sendUpdate(0, null);
        UtilsField.setBtOnline(UtilsApp.gsBtCtrl().mTid, false);
        if (UtilsApp.gsBtCtrl().mGattCharacteristicRead != null) {
            UtilsApp.gsBtCtrl().mGattCharacteristicRead = null;
        }
        UtilsApp.gsBtCtrl().mGattCharacteristicRead = null;
        UtilsApp.gsBtCtrl().mGattCharacteristicWrite = null;
        UtilsApp.gsBtCtrl().mGattCharacteristicNoti = null;
    }

    public static void checkBlePermission() {
        if (UtilsField.supportBtBle()) {
            chkinit = true;
            if (ConfigActivity.topActivity() == null || Build.VERSION.SDK_INT < 21 || ContextCompat.checkSelfPermission(ConfigActivity.topActivity(), "android.permission.ACCESS_COARSE_LOCATION") == 0 || ActivityCompat.shouldShowRequestPermissionRationale(ConfigActivity.topActivity(), "android.permission.ACCESS_COARSE_LOCATION")) {
                return;
            }
            ActivityCompat.requestPermissions(ConfigActivity.topActivity(), new String[]{"android.permission.ACCESS_COARSE_LOCATION"}, 0);
        }
    }

    public static void reqBlePermission() {
        if (UtilsField.supportBtBle()) {
            chkinit = true;
            if (ConfigActivity.topActivity() == null || Build.VERSION.SDK_INT < 21 || ContextCompat.checkSelfPermission(ConfigActivity.topActivity(), "android.permission.ACCESS_COARSE_LOCATION") == 0) {
                return;
            }
            ActivityCompat.requestPermissions(ConfigActivity.topActivity(), new String[]{"android.permission.ACCESS_COARSE_LOCATION"}, 0);
        }
    }

    public static boolean hasBlePermission() {
        if (ConfigActivity.topActivity() == null) {
            return false;
        }
        if (Build.VERSION.SDK_INT > 30) {
            if (ContextCompat.checkSelfPermission(ConfigActivity.topActivity(), "android.permission.BLUETOOTH_SCAN") == 0 && ContextCompat.checkSelfPermission(ConfigActivity.topActivity(), "android.permission.BLUETOOTH_CONNECT") == 0 && ContextCompat.checkSelfPermission(ConfigActivity.topActivity(), "android.permission.ACCESS_FINE_LOCATION") == 0) {
                return true;
            }
        } else if (ContextCompat.checkSelfPermission(ConfigActivity.topActivity(), "android.permission.BLUETOOTH_ADMIN") == 0) {
            return true;
        }
        return false;
    }

    public static boolean hasPermission() {
        return ConfigActivity.topActivity() != null && Build.VERSION.SDK_INT >= 21 && ContextCompat.checkSelfPermission(ConfigActivity.topActivity(), "android.permission.ACCESS_COARSE_LOCATION") == 0;
    }

    public static int isBLEOK(Context context) {
        BluetoothAdapter defaultAdapter = BluetoothAdapter.getDefaultAdapter();
        if (defaultAdapter != null && context.getPackageManager().hasSystemFeature("android.hardware.bluetooth_le")) {
            return !defaultAdapter.isEnabled() ? 1 : 0;
        }
        return -1;
    }

    public static int cmdCheckBLE(Context context) {
        BluetoothAdapter defaultAdapter = BluetoothAdapter.getDefaultAdapter();
        if (defaultAdapter != null && context.getPackageManager().hasSystemFeature("android.hardware.bluetooth_le")) {
            return !defaultAdapter.isEnabled() ? 1 : 0;
        }
        return -1;
    }

    public static int enableBLE(Context context) {
        BluetoothAdapter defaultAdapter = BluetoothAdapter.getDefaultAdapter();
        if (defaultAdapter == null || !context.getPackageManager().hasSystemFeature("android.hardware.bluetooth_le")) {
            return -1;
        }
        if (defaultAdapter.isEnabled()) {
            return 0;
        }
        defaultAdapter.enable();
        return 1;
    }

    public static void checkBLE(Context context) {
        if (!context.getPackageManager().hasSystemFeature("android.hardware.bluetooth_le")) {
            Toast.makeText(context, Lang.get("lang.ble.not_support"), 0).show();
            return;
        }
        BluetoothManager bluetoothManager = (BluetoothManager) context.getSystemService("bluetooth");
        UtilsApp.gsBtCtrl().mBluetoothAdapter = bluetoothManager.getAdapter();
        if (UtilsApp.gsBtCtrl().mBluetoothAdapter == null) {
            Toast.makeText(context, Lang.get("lang.ble.not_support"), 0).show();
        }
    }

    public static void registerReceiver(Context context) {
        BluetoothLeService.checkReceiver();
        if (Build.VERSION.SDK_INT >= 33) {
            context.registerReceiver(mGattUpdateReceiver, makeGattUpdateIntentFilter(), 2);
        } else {
            context.registerReceiver(mGattUpdateReceiver, makeGattUpdateIntentFilter());
        }
        UtilsApp.gsBtCtrl().mShake.initScreen(context);
    }

    public static void unregisterReceiver(Context context) {
        context.unregisterReceiver(mGattUpdateReceiver);
    }

    public static void addListen(Handler handler) {
        _listen.add(handler);
    }

    public static void removeListen(Handler handler) {
        _listen.remove(handler);
    }

    public static void notifyUpdate(int i, int i2, Object obj) {
        Iterator<Handler> it = _listen.iterator();
        while (it.hasNext()) {
            Handler next = it.next();
            Message message = new Message();
            message.arg1 = i;
            message.arg2 = i2;
            message.obj = obj;
            next.sendMessage(message);
        }
    }

    public static boolean checkDevice(String str, String str2) {
        TreeNode treeNodeCurdev = UtilsField.curdev();
        String strReplace = str.replace(":", "");
        if (treeNodeCurdev == null) {
            return false;
        }
        try {
            if (UtilsField.bleMode()) {
                return (str.equals(treeNodeCurdev.get("mac")) || str.equals(treeNodeCurdev.get("ble_mac"))) && UtilsField.bleEnable();
            }
            String strBtname = UtilsField.btname();
            String strTrim = str2.trim();
            if (UtilsField.bleEnable() && !strTrim.isEmpty() && !strBtname.isEmpty() && !str.isEmpty()) {
                if (!strTrim.contains(strBtname) && ((!treeNodeCurdev.get("ble_mac").equals(str) || treeNodeCurdev.get("ble_mac").isEmpty()) && ((!treeNodeCurdev.get("bt_name").equals(strTrim) || treeNodeCurdev.get("bt_name").isEmpty()) && !strReplace.equals(strBtname)))) {
                    if (UtilsApp.gsAppCfg().get("application.ble.prefix").equals("1") && strBtname.startsWith(strTrim)) {
                        return true;
                    }
                    if (UtilsApp.gsAppCfg().get("application.ble.subfix").equals("1") && strBtname.endsWith(strTrim)) {
                        return true;
                    }
                    return strTrim.contains("LCBH") && strBtname.length() > 4 && strTrim.contains(strBtname.substring(strBtname.length() - 4));
                }
                return true;
            }
            return false;
        } catch (NullPointerException e) {
            e.printStackTrace();
            return false;
        }
    }

    public static boolean checkDevice(BluetoothDevice bluetoothDevice) {
        String name = bluetoothDevice.getName();
        String address = bluetoothDevice.getAddress();
        if (name == null) {
            name = "";
        }
        if (address == null) {
            address = "";
        }
        if (UtilsField.bleMode() || !(UtilsField.uid().isEmpty() || UtilsField.ssk().isEmpty())) {
            return checkDevice(address, name);
        }
        return false;
    }

    public static int connState() {
        if (UtilsApp.gsBtCtrl().mBluetoothLeService == null && BluetoothLeService._me != null) {
            UtilsApp.gsBtCtrl().mBluetoothLeService = BluetoothLeService._me;
        }
        if (UtilsApp.gsBtCtrl().mBluetoothLeService != null) {
            return UtilsApp.gsBtCtrl().mBluetoothLeService.connState();
        }
        return 0;
    }

    public static synchronized void checkAutoConnect() {
        if (!UtilsField.ssk().isEmpty() && !UtilsField.uid().isEmpty()) {
            if (UtilsField.bleEnable()) {
                if (mHandlerAutConn != null) {
                    return;
                }
                Handler handler = new Handler(Looper.getMainLooper());
                mHandlerAutConn = handler;
                handler.postDelayed(new Runnable() { // from class: com.hyll.ble.BluetoothControl.2
                    @Override // java.lang.Runnable
                    public void run() {
                        if (BluetoothControl.isBLEOK(MyApplication.getInstance()) < 0) {
                            return;
                        }
                        if (UtilsApp.gsBtCtrl().mBluetoothLeService == null && BluetoothLeService._me != null) {
                            UtilsApp.gsBtCtrl().mBluetoothLeService = BluetoothLeService._me;
                        }
                        String bTMac = UtilsVar.getBTMac(UtilsField.tid());
                        BluetoothLeService bluetoothLeService = UtilsApp.gsBtCtrl().mBluetoothLeService;
                        if (bluetoothLeService != null && !bTMac.isEmpty()) {
                            long jCurrentTimeMillis = System.currentTimeMillis();
                            UtilsApp.gsBtCtrl().mTid = UtilsField.tid();
                            UtilsApp.gsBtCtrl().mBluetoothLeService.conntime = jCurrentTimeMillis - 50000;
                            boolean zConnect = UtilsApp.gsBtCtrl().mBluetoothLeService.connect(bTMac);
                            UtilsApp.gsBtCtrl().mBluetoothLeService.conntime = jCurrentTimeMillis - 1500;
                            UtilsApp.gsBtCtrl().mBluetoothLeService._isautoconn = jCurrentTimeMillis;
                            LogManager.d(BluetoothControl.TAG, "auto connect result=" + zConnect, new Object[0]);
                            MyApplication.getInstance().setBleConn(jCurrentTimeMillis - 10);
                            bluetoothLeService.setBleFind(System.currentTimeMillis());
                        }
                        BluetoothControl.mHandlerAutConn = null;
                    }
                }, 500L);
            }
        }
    }

    public static void checkAutoConnect2() {
        long jCurrentTimeMillis = System.currentTimeMillis();
        if (jCurrentTimeMillis - _tautoretry < 1000) {
            return;
        }
        _tautoretry = jCurrentTimeMillis;
        checkAutoConnect();
    }

    public static void connect() {
        if (UtilsApp.gsBtCtrl().mBluetoothLeService == null && BluetoothLeService._me != null) {
            UtilsApp.gsBtCtrl().mBluetoothLeService = BluetoothLeService._me;
        }
        String bTMac = UtilsVar.getBTMac(UtilsField.tid());
        BluetoothLeService bluetoothLeService = UtilsApp.gsBtCtrl().mBluetoothLeService;
        if (bluetoothLeService != null && !bTMac.isEmpty()) {
            UtilsApp.gsBtCtrl().mTid = UtilsField.tid();
            LogManager.d(TAG, "Connect request result=" + UtilsApp.gsBtCtrl().mBluetoothLeService.connect(bTMac), new Object[0]);
        } else {
            LogManager.d(TAG, "Connect request mBluetoothLeService", new Object[0]);
        }
        bluetoothLeService.setBleFind(System.currentTimeMillis());
    }

    public static void connect(BluetoothDevice bluetoothDevice) {
        if (UtilsApp.gsBtCtrl().mBluetoothLeService == null && BluetoothLeService._me != null) {
            UtilsApp.gsBtCtrl().mBluetoothLeService = BluetoothLeService._me;
        }
        if (UtilsApp.gsBtCtrl().mBluetoothLeService != null) {
            UtilsApp.gsBtCtrl().mTid = UtilsField.tid();
            LogManager.d(TAG, "Connect request result=" + UtilsApp.gsBtCtrl().mBluetoothLeService.connect(bluetoothDevice), new Object[0]);
            return;
        }
        LogManager.d(TAG, "Connect request mBluetoothLeService", new Object[0]);
    }

    public static void connect(String str) {
        if (UtilsApp.gsBtCtrl().mBluetoothLeService == null && BluetoothLeService._me != null) {
            UtilsApp.gsBtCtrl().mBluetoothLeService = BluetoothLeService._me;
        }
        if (UtilsApp.gsBtCtrl().mBluetoothLeService != null) {
            UtilsApp.gsBtCtrl().mTid = UtilsField.tid();
            LogManager.d(TAG, "Connect request result=" + UtilsApp.gsBtCtrl().mBluetoothLeService.connect(str), new Object[0]);
            return;
        }
        LogManager.d(TAG, "Connect request mBluetoothLeService", new Object[0]);
    }

    public static void disconnect() {
        if (UtilsApp.gsBtCtrl().mBluetoothLeService != null) {
            UtilsApp.gsBtCtrl().mBluetoothLeService.disconnect();
        }
        UtilsVar.setBTMac(UtilsField.tid(), "");
        BLESend.setConnect(false);
        MyApplication.getInstance().bleDisConnThird(UtilsField.getDevType(null));
    }

    public static void forceDisconnect() {
        LogManager.d(TAG, "Connect request forceDisconnect", new Object[0]);
        if (UtilsApp.gsBtCtrl().mBluetoothLeService != null) {
            UtilsApp.gsBtCtrl().mBluetoothLeService.disconnect();
            UtilsField.setBtOnline(UtilsField.tid(), false);
        }
    }

    public static void close() {
        if (UtilsApp.gsBtCtrl().mBluetoothLeService != null) {
            UtilsApp.gsBtCtrl().mBluetoothLeService.close();
        }
    }

    public static IntentFilter makeGattUpdateIntentFilter() {
        BluetoothLeService.checkReceiver();
        IntentFilter intentFilter = new IntentFilter();
        intentFilter.addAction(BluetoothLeService.ACTION_ShakeUtils_LOCK);
        intentFilter.addAction(BluetoothLeService.ACTION_ShakeUtils_UNLOCK);
        intentFilter.addAction(BluetoothLeService.ACTION_GATT_CONNECTED);
        intentFilter.addAction(BluetoothLeService.ACTION_GATT_DISCONNECTED);
        intentFilter.addAction(BluetoothLeService.ACTION_GATT_SERVICES_DISCOVERED);
        intentFilter.addAction(BluetoothLeService.ACTION_DATA_AVAILABLE);
        return intentFilter;
    }

    public static String getCmd(String str, String str2) {
        return str + Hex.encodeHexStr(new byte[]{(byte) str2.length()}) + Hex.encodeHexStr(str2.getBytes());
    }

    public static boolean isConnected() {
        if (UtilsApp.gsBtCtrl().mBluetoothLeService == null) {
            UtilsApp.gsBtCtrl().mBluetoothLeService = BluetoothLeService._me;
        }
        return UtilsApp.gsBtCtrl().mBluetoothLeService != null && UtilsApp.gsBtCtrl().mBluetoothLeService.connState() == 2;
    }

    public static void sendValid() {
        BLESend.sendValid();
    }

    public static void setConnDelay(int i) {
        if (UtilsApp.gsBtCtrl().mBluetoothLeService == null) {
            return;
        }
        UtilsApp.gsBtCtrl().mBluetoothLeService._tcondelay = System.currentTimeMillis() + i;
    }

    public static void onReadRemoteRssi() {
        if (UtilsApp.gsBtCtrl().mBluetoothLeService == null) {
            return;
        }
        UtilsApp.gsBtCtrl().mBluetoothLeService.onReadRemoteRssi();
    }

    public static boolean sendCtrl(String str) {
        if (!isConnected() || UtilsApp.gsBtCtrl().mBluetoothLeService == null) {
            return false;
        }
        UUID uuid = UUID_SERVICE;
        if (uuid == null) {
            displayGattServices(UtilsApp.gsBtCtrl().mBluetoothLeService.getSupportedGattServices());
            return false;
        }
        if (uuid == null) {
            return false;
        }
        long jCurrentTimeMillis = System.currentTimeMillis();
        LogManager.i("bt send", str, new Object[0]);
        if (!UtilsApp.gsBtCtrl().mBluetoothLeService.writeCtrl(UtilsApp.gsBtCtrl().mGattCharacteristicCtrl, str, 0)) {
            LogManager.e("bt send failed", str, new Object[0]);
            return false;
        }
        tmsfcnt = 0;
        tmsend = jCurrentTimeMillis;
        return true;
    }

    public static boolean sendCfg(String str, int i) {
        if (UtilsApp.gsBtCtrl().mBluetoothLeService == null) {
            return false;
        }
        if (MY_SERVICE_UUID_NOTI.isEmpty()) {
            if (UtilsApp.gsBtCtrl().mGattCharacteristicWrite == null) {
                return false;
            }
        } else {
            if (UtilsApp.gsBtCtrl().mGattCharacteristicWrite != null && UtilsApp.gsBtCtrl().mGattCharacteristicNoti != null) {
            }
            return false;
        }
        while (str.length() > 40) {
            try {
                String strSubstring = str.substring(0, 40);
                str = str.substring(40);
                sendCfgDo(strSubstring, i);
                SystemClock.sleep(55L);
            } catch (NullPointerException e) {
                e.printStackTrace();
            } catch (Exception unused) {
            }
        }
        if (str.length() <= 0) {
            return true;
        }
        sendCfgDo(str, i);
        return true;
    }

    public static synchronized boolean sendCfgCheck(String str) {
        long jCurrentTimeMillis = System.currentTimeMillis();
        if (jCurrentTimeMillis - tlsendcmd < 80) {
            return false;
        }
        tlsendcmd = jCurrentTimeMillis;
        sendCfgDo(str, 0);
        return true;
    }

    public static synchronized boolean sendCfgAscii(String str) {
        return sendCfg(Hex.char2hex(str.toCharArray()));
    }

    public static synchronized boolean sendCfg(final String str) {
        if (UtilsApp.gsBtCtrl().mBluetoothLeService == null) {
            return false;
        }
        long jCurrentTimeMillis = System.currentTimeMillis();
        if (jCurrentTimeMillis - tlsendcmd < 60) {
            new Handler(Looper.getMainLooper()).postDelayed(new Runnable() { // from class: com.hyll.ble.BluetoothControl.3
                @Override // java.lang.Runnable
                public void run() {
                    try {
                        String strSubstring = str;
                        while (strSubstring.length() > 40) {
                            String strSubstring2 = strSubstring.substring(0, 40);
                            strSubstring = strSubstring.substring(40);
                            BluetoothControl.sendCfgDo(strSubstring2, 0);
                            SystemClock.sleep(50L);
                        }
                        if (strSubstring.length() > 0) {
                            BluetoothControl.sendCfgDo(strSubstring, 0);
                        }
                    } catch (NullPointerException e) {
                        e.printStackTrace();
                    } catch (Exception unused) {
                    }
                }
            }, (tlsendcmd - jCurrentTimeMillis) + 60);
            tlsendcmd = jCurrentTimeMillis + ((str.length() / 40) * 50);
            return true;
        }
        tlsendcmd = jCurrentTimeMillis + ((str.length() / 40) * 50);
        while (str.length() > 40) {
            try {
                String strSubstring = str.substring(0, 40);
                str = str.substring(40);
                if (!sendCfgDo(strSubstring, 0)) {
                    return false;
                }
                SystemClock.sleep(50L);
            } catch (NullPointerException e) {
                e.printStackTrace();
                return false;
            } catch (Exception unused) {
                return false;
            }
        }
        if (str.length() > 0) {
            if (sendCfgDo(str, 0)) {
                return false;
            }
        }
        return true;
    }

    public static void cleanRetry() {
        _retryseq++;
    }

    public static boolean sendCfg_3(final String str) {
        if (UtilsApp.gsBtCtrl().mBluetoothLeService == null) {
            return false;
        }
        if (MY_SERVICE_UUID_NOTI.isEmpty()) {
            if (UtilsApp.gsBtCtrl().mGattCharacteristicWrite == null) {
                return false;
            }
        } else {
            if (UtilsApp.gsBtCtrl().mGattCharacteristicWrite != null && UtilsApp.gsBtCtrl().mGattCharacteristicNoti != null) {
            }
            return false;
        }
        final long j = _retryseq + 1;
        _retryseq = j;
        int length = ((str.length() / 40) + (str.length() % 40 > 0 ? 1 : 0)) * 50;
        sendCfg(str);
        new Handler(Looper.getMainLooper()).postDelayed(new Runnable() { // from class: com.hyll.ble.BluetoothControl.4
            @Override // java.lang.Runnable
            public void run() {
                if (j == BluetoothControl._retryseq) {
                    BluetoothControl.sendCfg(str);
                }
            }
        }, length);
        new Handler(Looper.getMainLooper()).postDelayed(new Runnable() { // from class: com.hyll.ble.BluetoothControl.5
            @Override // java.lang.Runnable
            public void run() {
                if (j == BluetoothControl._retryseq) {
                    BluetoothControl.sendCfg(str);
                }
            }
        }, length * 2);
        return false;
    }

    public static boolean sendCfgDo(String str, int i) {
        if (!isConnected() || UtilsApp.gsBtCtrl().mBluetoothLeService == null) {
            return false;
        }
        UUID uuid = UUID_SERVICE;
        if (uuid == null) {
            displayGattServices(UtilsApp.gsBtCtrl().mBluetoothLeService.getSupportedGattServices());
            return false;
        }
        if (uuid == null) {
            return false;
        }
        long jCurrentTimeMillis = System.currentTimeMillis();
        LogManager.i("bt send", str, new Object[0]);
        if (!UtilsApp.gsBtCtrl().mBluetoothLeService.writeCharacteristic(UtilsApp.gsBtCtrl().mGattCharacteristicWrite, str, i)) {
            LogManager.e("bt send failed", str, new Object[0]);
            if (jCurrentTimeMillis - tmsflst > 1500) {
                tmsfcnt++;
            }
            tmsflst = jCurrentTimeMillis;
            return false;
        }
        tmsfcnt = 0;
        tmsend = jCurrentTimeMillis;
        return true;
    }

    public static boolean sendCfg(byte[] bArr) {
        if (!isConnected() || UtilsApp.gsBtCtrl().mBluetoothLeService == null) {
            return false;
        }
        if (UUID_SERVICE == null) {
            displayGattServices(UtilsApp.gsBtCtrl().mBluetoothLeService.getSupportedGattServices());
        }
        if (UUID_SERVICE == null) {
            return false;
        }
        long jCurrentTimeMillis = System.currentTimeMillis();
        if (!UtilsApp.gsBtCtrl().mBluetoothLeService.writeCharacteristic(UtilsApp.gsBtCtrl().mGattCharacteristicWrite, bArr)) {
            return false;
        }
        tmsfcnt = 0;
        tmsend = jCurrentTimeMillis;
        return true;
    }

    public static void readCtrlCharacteristic() {
        UtilsApp.gsBtCtrl().mBluetoothLeService.readCharacteristic(UtilsApp.gsBtCtrl().mGattCharacteristicRead);
    }

    public static void readCfgCharacteristic() {
        UtilsApp.gsBtCtrl().mBluetoothLeService.readCharacteristic(UtilsApp.gsBtCtrl().mGattCharacteristicWrite);
    }

    public static void onMessage(final String str) {
        mHandler.post(new Runnable() { // from class: com.hyll.ble.BluetoothControl.6
            @Override // java.lang.Runnable
            public void run() {
                BLESend.onRecvice(str);
            }
        });
    }

    public static String getServiceType(int i) {
        return serviceTypes.get(Integer.valueOf(i));
    }

    public static void displayGattServices(List<BluetoothGattService> list) {
        if (list == null) {
            return;
        }
        init();
        if (MY_SERVICE_UUID_WRITE.isEmpty() || MY_SERVICE_UUID_READ.isEmpty()) {
            return;
        }
        for (BluetoothGattService bluetoothGattService : list) {
            int type = bluetoothGattService.getType();
            String str = TAG;
            Log.e(str, "-->service type:" + getServiceType(type));
            Log.e(str, "-->includedServices size:" + bluetoothGattService.getIncludedServices().size());
            Log.e(str, "-->service uuid:" + bluetoothGattService.getUuid());
            try {
                for (BluetoothGattCharacteristic bluetoothGattCharacteristic : bluetoothGattService.getCharacteristics()) {
                    bluetoothGattCharacteristic.getUuid().toString().toUpperCase();
                    if (MY_SERVICE_UUID_WRITE.equals(MY_SERVICE_UUID_CTRL)) {
                        if (bluetoothGattCharacteristic.getUuid().toString().toUpperCase().indexOf(MY_SERVICE_UUID_CTRL) >= 0) {
                            LogManager.e(TAG, "---->binduuid ctrl:" + bluetoothGattCharacteristic.getUuid(), new Object[0]);
                            bluetoothGattCharacteristic.getDescriptors();
                            UtilsApp.gsBtCtrl().mGattCharacteristicCtrl = bluetoothGattCharacteristic;
                            UtilsApp.gsBtCtrl().mGattCharacteristicWrite = bluetoothGattCharacteristic;
                            UUID_SERVICE = bluetoothGattService.getUuid();
                            UUID_WRITE = bluetoothGattCharacteristic.getUuid();
                            if (MY_SERVICE_UUID_NOTI.isEmpty()) {
                                UtilsApp.gsBtCtrl().mBluetoothLeService.setCharacteristicNotification(bluetoothGattCharacteristic, true);
                                sendValid();
                            } else if (UtilsApp.gsBtCtrl().mGattCharacteristicNoti != null) {
                                sendValid();
                            }
                        }
                    } else {
                        if (bluetoothGattCharacteristic.getUuid().toString().toUpperCase().contains(MY_SERVICE_UUID_CTRL)) {
                            LogManager.e(TAG, "---->binduuid ctrl:" + bluetoothGattCharacteristic.getUuid(), new Object[0]);
                            UtilsApp.gsBtCtrl().mGattCharacteristicCtrl = bluetoothGattCharacteristic;
                            UUID_CTRL = bluetoothGattCharacteristic.getUuid();
                            UtilsApp.gsBtCtrl().mBluetoothLeService.setCharacteristicNotification(bluetoothGattCharacteristic, true);
                        }
                        if (bluetoothGattCharacteristic.getUuid().toString().toUpperCase().contains(MY_SERVICE_UUID_WRITE)) {
                            LogManager.e(TAG, "---->binduuid write:" + bluetoothGattCharacteristic.getUuid(), new Object[0]);
                            UtilsApp.gsBtCtrl().mGattCharacteristicWrite = bluetoothGattCharacteristic;
                            UUID_WRITE = bluetoothGattCharacteristic.getUuid();
                            UUID_SERVICE = bluetoothGattService.getUuid();
                            sendValid();
                        }
                    }
                    if (!MY_SERVICE_UUID_NOTI.isEmpty() && bluetoothGattCharacteristic.getUuid().toString().toUpperCase().contains(MY_SERVICE_UUID_NOTI)) {
                        LogManager.e(TAG, "---->binduuid noti :" + MY_SERVICE_UUID_NOTI, new Object[0]);
                        UtilsApp.gsBtCtrl().mGattCharacteristicNoti = bluetoothGattCharacteristic;
                        UtilsApp.gsBtCtrl().mBluetoothLeService.setCharacteristicNotification(bluetoothGattCharacteristic, true);
                        if (UtilsApp.gsBtCtrl().mGattCharacteristicWrite != null) {
                            sendValid();
                        }
                    }
                }
            } catch (ConcurrentModificationException e) {
                e.printStackTrace();
            }
        }
    }

    public static boolean checkCharatis() {
        return UtilsApp.gsBtCtrl().mGattCharacteristicWrite != null;
    }

    public static boolean isBound(String str) {
        for (BluetoothDevice bluetoothDevice : BluetoothAdapter.getDefaultAdapter().getBondedDevices()) {
            if (bluetoothDevice.getName() != null && (bluetoothDevice.getName().contains(str) || bluetoothDevice.getAddress().contains(str))) {
                return true;
            }
        }
        return false;
    }

    public void unBond(String str) throws IllegalAccessException, IllegalArgumentException, InvocationTargetException {
        if (this.mBluetoothLeService == null || str.isEmpty()) {
            return;
        }
        this.mBluetoothLeService.unBond(str);
    }

    public void createBond() {
        BluetoothLeService bluetoothLeService = this.mBluetoothLeService;
        if (bluetoothLeService != null) {
            bluetoothLeService.createBond();
        }
    }

    public void reBond() throws IllegalAccessException, NoSuchMethodException, SecurityException, IllegalArgumentException, InvocationTargetException {
        BluetoothLeService bluetoothLeService = this.mBluetoothLeService;
        if (bluetoothLeService != null) {
            bluetoothLeService.reBond();
        }
    }

    public static BluetoothDevice isConnectClassicBT(TreeNode treeNode) throws NoSuchMethodException, SecurityException {
        if (treeNode == null) {
            return null;
        }
        String tid = UtilsField.getTid(treeNode);
        String str = treeNode.get("bt_name");
        String strFmtMac = tid.length() == 12 ? SystemMethod.fmtMac(tid) : "";
        BluetoothAdapter defaultAdapter = BluetoothAdapter.getDefaultAdapter();
        try {
            Method declaredMethod = BluetoothAdapter.class.getDeclaredMethod("getConnectionState", null);
            declaredMethod.setAccessible(true);
            if (((Integer) declaredMethod.invoke(defaultAdapter, null)).intValue() == 2) {
                Log.d("test", "BluetoothAdapter.STATE_CONNECTED");
                Set<BluetoothDevice> bondedDevices = defaultAdapter.getBondedDevices();
                Log.d("test", "devices:" + bondedDevices.size());
                for (BluetoothDevice bluetoothDevice : bondedDevices) {
                    if (bluetoothDevice.getName() != null) {
                        Method declaredMethod2 = BluetoothDevice.class.getDeclaredMethod("isConnected", null);
                        declaredMethod.setAccessible(true);
                        if (((Boolean) declaredMethod2.invoke(bluetoothDevice, null)).booleanValue()) {
                            if (!bluetoothDevice.getName().contains(tid) && ((str.isEmpty() || !bluetoothDevice.getName().contains(str)) && !bluetoothDevice.getAddress().equals(strFmtMac) && !bluetoothDevice.getAddress().equals(tid))) {
                            }
                            return bluetoothDevice;
                        }
                        Log.d("test", bluetoothDevice.getName() + " connect false(" + bluetoothDevice.getAddress() + ")");
                    }
                }
            }
            return null;
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }
}
