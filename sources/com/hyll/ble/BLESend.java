package com.hyll.ble;

import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import com.baidu.speech.utils.cuid.util.DeviceId;
import com.hyll.Cmd.CmdHelper;
import com.hyll.Cmd.CmdRequest;
import com.hyll.Cmd.ConnTcp;
import com.hyll.Cmd.SendAction;
import com.hyll.Data.DataHelper;
import com.hyll.Utils.ErrorCode;
import com.hyll.Utils.MediaUtil;
import com.hyll.Utils.MyApplication;
import com.hyll.Utils.Server;
import com.hyll.Utils.TreeNode;
import com.hyll.Utils.UtilsApp;
import com.hyll.Utils.UtilsField;
import com.hyll.Utils.UtilsMsg;
import com.hyll.ble.IBleCmd;
import com.hyll.export.UtilsDialog;
import com.hyll.export.UtilsVar;
import com.hyll.payment.PayUtils;
import com.tencent.connect.common.Constants;
import java.util.Map;
import java.util.TreeMap;
import org.altbeacon.beacon.logging.LogManager;

/* loaded from: classes2.dex */
public class BLESend {
    private static IBleCmd bleanion;
    private static IBleCmd bleobd;
    public static byte[] scanRecord;
    private IBleCmd _ble = new BleBt03();
    public String _bleins = "";
    private static Map<String, IBleCmd> _bles = new TreeMap();
    public static long _lastconn = 0;
    public static String _ltid = "";
    public static int _locked = 0;
    public static int _unlocked = 0;
    public static long _tmlock = 0;
    public static long _tmunlock = 0;
    public static long _timeunlock = 0;
    public static long _timelock = 0;
    public static long _timmlock = 0;

    private void init() {
        _bles.put("01", new BleAT());
        _bles.put("02", new BleG8101());
        _bles.put(Constants.VIA_REPORT_TYPE_JOININ_GROUP, new BleTQ03());
        _bles.put(Constants.VIA_REPORT_TYPE_WPA_STATE, new BleTQ05());
        _bles.put(Constants.VIA_REPORT_TYPE_MAKE_FRIEND, new BleTQ04());
        _bles.put(Constants.VIA_REPORT_TYPE_START_GROUP, new BleTQ07());
        _bles.put("21", new BleTD01());
        _bles.put(Constants.VIA_REPORT_TYPE_CHAT_AUDIO, new BleTD05());
        _bles.put("31", new BleBt01());
        _bles.put("32", new BleBt201());
        _bles.put("33", new BleBt03());
        _bles.put("35", new BleBt05());
        _bles.put("40", new BleCY02());
        _bles.put("41", new BleHM01());
        _bles.put("42", new BleYZ01());
        _bles.put("43", new BleZD01());
        _bles.put("44", new BleG801());
        _bles.put("46", new BleNx01());
        _bles.put("47", new BleObdCyw());
        _bles.put("48", new BleLK01());
        _bles.put("49", new BleWC01());
        _bles.put("A0", new BleBA01());
        _bles.put("A1", new BleAT01());
        _bles.put("A2", new BleAT02());
        _bles.put("A3", new BleAT03());
        _bles.put("A4", new BleAT04());
        _bles.put("A6", new BleAT06());
        _bles.put("A7", new BleAT07());
        _bles.put("B1", new BleOF201());
        _bles.put("B2", new BleOFCY2());
        _bles.put("B3", new BleOFBT3());
        _bles.put("B4", new BleOFTB1());
    }

    private synchronized boolean check() {
        TreeNode treeNodeCurdev = UtilsField.curdev();
        if (treeNodeCurdev == null) {
            UtilsApp.checkAppStatus();
            Log.e("UtilsApp.checkInit ", "BLESend ");
            treeNodeCurdev = UtilsField.curdev();
            if (treeNodeCurdev == null) {
                return false;
            }
        }
        String str = treeNodeCurdev.get("dtype");
        String str2 = treeNodeCurdev.get("ble.blecode");
        if (str.length() < 5) {
            UtilsField.load();
            str = UtilsField.curdev().get("dtype");
        } else if (str.length() != 5) {
            Log.e("zwm", "dtype" + str);
        }
        if (str.equals("BLEBI")) {
            str = "ASD01";
        }
        if (!this._bleins.equals(str) || this._ble == null) {
            if (!str2.isEmpty()) {
                init();
                if (_bles.get(str2) != null) {
                    IBleCmd iBleCmd = _bles.get(str2);
                    this._ble = iBleCmd;
                    this._bleins = str;
                    return iBleCmd != null;
                }
            }
            if (this._ble != null) {
                UtilsApp.gsBleSend()._ble.clear();
                this._ble = null;
            }
            if (UtilsField.bleMode()) {
                String str3 = UtilsApp.gsAppCfg().get("application.sys.ble_dtype");
                if (str3.length() >= 5) {
                    String strSubstring = str3.substring(0, 2);
                    if (str3.length() == 5) {
                        String strSubstring2 = str3.substring(2, 5);
                        String strSubstring3 = str3.substring(2, 4);
                        if (str3.equals("AT107")) {
                            this._ble = new BleAT07();
                            this._bleins = str3;
                        } else if (strSubstring2.equals("BT1")) {
                            this._ble = new BleOFBT1();
                            this._bleins = str3;
                        } else if (strSubstring2.substring(0, 2).equals("CY")) {
                            this._ble = new BleOFCY2();
                            this._bleins = str3;
                        } else if (strSubstring2.equals("ZX1") || strSubstring2.equals("CD1")) {
                            this._ble = new BleZX01();
                            this._bleins = str3;
                        } else if (strSubstring2.equals("WY1") || strSubstring2.equals("XJ1")) {
                            this._ble = new BleOFXJ1();
                            this._bleins = str3;
                        } else if (strSubstring2.equals("AN1")) {
                            this._ble = new BleOFAN1();
                            this._bleins = str3;
                        } else if (strSubstring2.equals("AA1")) {
                            this._ble = new BleOFANASD();
                            this._bleins = str3;
                        } else if (strSubstring2.equals("TB1")) {
                            this._ble = new BleOFTB1();
                            this._bleins = str3;
                        } else if (strSubstring2.equals("ZX2")) {
                            this._ble = new BleOFZX2();
                            this._bleins = str3;
                        } else if (strSubstring3.equals("AS")) {
                            this._ble = new BleASD01();
                            this._bleins = str3;
                        } else if (strSubstring3.equals("WY") || strSubstring3.equals("XJ")) {
                            this._ble = new BleOFXJ1();
                            this._bleins = str3;
                        } else if (strSubstring3.startsWith("CF")) {
                            this._ble = new BleOFCF1();
                            this._bleins = str3;
                        }
                    } else if (strSubstring.equals("AS")) {
                        this._ble = new BleASD01();
                        this._bleins = str3;
                    }
                }
            } else if (str.equals("GL103")) {
                this._ble = new BleYZGL1();
                this._bleins = str;
            } else if (str.length() >= 5) {
                String strSubstring4 = str.substring(2, 3);
                String strSubstring5 = str.substring(2, 5);
                String strSubstring6 = str.substring(0, 2);
                if (str.substring(0, 2).equals("CY")) {
                    this._ble = new BleCY02();
                    this._bleins = str;
                } else if (strSubstring6.equals("TF")) {
                    if (strSubstring4.equals("1")) {
                        this._ble = new BleTf01();
                        this._bleins = str;
                    } else {
                        strSubstring4.equals("2");
                    }
                } else if (strSubstring6.equals("AT")) {
                    if (strSubstring4.equals("1")) {
                        if (str.charAt(4) == '1') {
                            this._ble = new BleAT01();
                            this._bleins = str;
                        } else if (str.charAt(4) == '2') {
                            this._ble = new BleAT02();
                            this._bleins = str;
                        } else if (str.charAt(4) == '3') {
                            this._ble = new BleAT03();
                            this._bleins = str;
                        } else if (str.charAt(4) == '4') {
                            this._ble = new BleAT04();
                            this._bleins = str;
                        } else if (str.charAt(4) == '5') {
                            this._ble = new BleAT05();
                            this._bleins = str;
                        } else if (str.charAt(4) == '6') {
                            this._ble = new BleAT06();
                            this._bleins = str;
                        } else if (str.charAt(4) == '7') {
                            this._ble = new BleAT07();
                            this._bleins = str;
                        } else {
                            this._ble = new BleAT();
                            this._bleins = str;
                        }
                    }
                } else if (strSubstring6.equals("AS")) {
                    this._ble = new BleASD01();
                    this._bleins = str;
                } else if (strSubstring6.equals("XY")) {
                    this._ble = new BleXY01();
                    this._bleins = str;
                } else if (strSubstring6.equals("GL")) {
                    if (strSubstring4.equals("0") || strSubstring4.equals("1")) {
                        this._ble = new BleAT03();
                        this._bleins = str;
                    } else {
                        this._ble = new BleAT03();
                        this._bleins = str;
                    }
                } else if (strSubstring6.equals("BA")) {
                    if (strSubstring4.equals("1")) {
                        this._ble = new BleBA01();
                        this._bleins = str;
                    }
                } else if (strSubstring6.equals("YZ")) {
                    if (strSubstring4.equals("1")) {
                        this._ble = new BleYZ01();
                        this._bleins = str;
                    } else if (strSubstring4.equals("B")) {
                        this._ble = new BleYZB01();
                        this._bleins = str;
                    } else if (strSubstring4.equals("2")) {
                        this._ble = new BleYZ201();
                        this._bleins = str;
                    } else if (strSubstring4.equals("3")) {
                        this._ble = new BleYZ301();
                        this._bleins = str;
                    } else {
                        this._ble = new BleYZ01();
                        this._bleins = str;
                    }
                } else if (strSubstring6.equals("TD")) {
                    if (strSubstring4.equals("5")) {
                        this._ble = new BleTD05();
                        this._bleins = str;
                    } else if (strSubstring4.equals("2")) {
                        this._ble = new BleTD02();
                        this._bleins = str;
                    } else {
                        this._ble = new BleTD01();
                        this._bleins = str;
                    }
                } else if (strSubstring6.equals("G8")) {
                    if (strSubstring4.equals("0")) {
                        this._ble = new BleG801();
                        this._bleins = str;
                    } else if (strSubstring4.equals("1")) {
                        this._ble = new BleG8101();
                        this._bleins = str;
                    } else if (strSubstring4.equals("2")) {
                        if (str.equals("G8202")) {
                            Log.e("lzh ble", str);
                            this._ble = new BleYZ201();
                            this._bleins = str;
                        } else {
                            this._ble = new BleG802();
                            this._bleins = str;
                        }
                    }
                } else if (strSubstring6.equals("HM")) {
                    this._ble = new BleHM01();
                    this._bleins = str;
                } else if (strSubstring6.equals("MH")) {
                    this._ble = new BleJBS01();
                    this._bleins = str;
                } else if (strSubstring6.equals("BL")) {
                    if (str.substring(2, 4).equals("KD")) {
                        this._ble = new BleKD01();
                        this._bleins = str;
                    }
                } else if (strSubstring6.equals("BT")) {
                    if (strSubstring4.equals("0") || strSubstring4.equals("1")) {
                        this._ble = new BleBt01();
                        this._bleins = str;
                    } else if (strSubstring4.equals("3")) {
                        this._ble = new BleBt03();
                        this._bleins = str;
                    } else if (strSubstring4.equals(Constants.VIA_TO_TYPE_QZONE)) {
                        this._ble = new BleTD01();
                        this._bleins = str;
                    } else if (strSubstring4.equals("5")) {
                        this._ble = new BleBt05();
                        this._bleins = str;
                    } else if (strSubstring4.equals(DeviceId.CUIDInfo.I_FIXED)) {
                        this._ble = new BleNx01();
                        this._bleins = str;
                    } else if (strSubstring4.equals("2")) {
                        this._ble = new BleBt201();
                        this._bleins = str;
                    }
                } else if (strSubstring6.equals("TQ")) {
                    if (strSubstring4.equals("1")) {
                        this._ble = new BleNx01();
                        this._bleins = str;
                    } else if (strSubstring4.equals("2")) {
                        this._ble = new BleZD01();
                        this._bleins = str;
                    } else if (strSubstring4.equals("3")) {
                        if (strSubstring5.equals("311")) {
                            this._ble = new BleTQ031();
                            this._bleins = str;
                        } else {
                            this._ble = new BleTQ03();
                            this._bleins = str;
                        }
                    } else if (strSubstring4.equals(Constants.VIA_TO_TYPE_QZONE)) {
                        this._ble = new BleTQ04();
                        this._bleins = str;
                    } else if (strSubstring4.equals("5")) {
                        this._ble = new BleTQ05();
                        this._bleins = str;
                    } else if (strSubstring4.equals(Constants.VIA_SHARE_TYPE_INFO)) {
                        this._ble = new BleTQ04();
                        this._bleins = str;
                    } else if (strSubstring4.equals("7")) {
                        this._ble = new BleTQ07();
                        this._bleins = str;
                    } else if (strSubstring4.equals(Constants.VIA_SHARE_TYPE_MINI_PROGRAM)) {
                        this._ble = new BleTQ09();
                        this._bleins = str;
                    }
                } else if (strSubstring6.equals("NX")) {
                    this._ble = new BleNx01();
                    this._bleins = str;
                } else if (strSubstring6.equals("LK")) {
                    this._ble = new BleLK01();
                    this._bleins = str;
                } else if (strSubstring6.equals("YH")) {
                    if (strSubstring4.equals("1")) {
                        this._ble = new BleYH01();
                        this._bleins = str;
                    }
                } else if (strSubstring6.equals("WC")) {
                    this._ble = new BleWC01();
                    this._bleins = str;
                } else if (strSubstring6.equals("JS")) {
                    this._ble = new BleJS01();
                    this._bleins = str;
                } else if (strSubstring6.equals("OF")) {
                    if (strSubstring5.contains("YZ")) {
                        this._ble = new BleOFYZ1();
                        this._bleins = str;
                    } else if (strSubstring5.contains("CY")) {
                        this._ble = new BleOFCY2();
                        this._bleins = str;
                    } else if (strSubstring5.startsWith("AS")) {
                        this._ble = new BleASD01();
                        this._bleins = str;
                    } else if (strSubstring5.startsWith("XJ")) {
                        this._ble = new BleXJOF01();
                        this._bleins = str;
                    } else if (strSubstring5.startsWith("MH")) {
                        this._ble = new BleJBS01();
                        this._bleins = str;
                    } else if (strSubstring5.startsWith("CF")) {
                        this._ble = new BleOFCF1();
                        this._bleins = str;
                    } else if (strSubstring5.contains("BT")) {
                        if (str.substring(str.length() - 1).equals("2")) {
                            this._ble = new BleOFBT3();
                            this._bleins = str;
                        } else {
                            this._ble = new BleOFBT3();
                            this._bleins = str;
                        }
                    } else if (strSubstring4.contains("1")) {
                        this._ble = new BleOFBT3();
                        this._bleins = str;
                    } else if (strSubstring4.contains("2") || strSubstring4.contains(Constants.VIA_TO_TYPE_QZONE)) {
                        this._ble = new BleOF201();
                        this._bleins = str;
                    } else if (strSubstring4.contains("3")) {
                        this._ble = new BleOF301();
                        this._bleins = str;
                    }
                }
            }
        }
        return this._ble != null;
    }

    public static String getValid() {
        return UtilsApp.gsBleSend().check() ? UtilsApp.gsBleSend()._ble.getValid() : "";
    }

    public static void setBleAnion(IBleCmd iBleCmd) {
        bleanion = iBleCmd;
        iBleCmd.setConnect(true);
    }

    public static void sendAnion(CmdRequest cmdRequest) {
        IBleCmd iBleCmd = bleanion;
        if (iBleCmd != null) {
            iBleCmd.sendCmd(cmdRequest);
        }
    }

    public static void setBleObd(IBleCmd iBleCmd) {
        bleobd = iBleCmd;
    }

    public static boolean isObdConn() {
        IBleCmd iBleCmd = bleobd;
        if (iBleCmd == null) {
            return false;
        }
        return iBleCmd.isValid();
    }

    public static void checkThread() {
        IBleCmd iBleCmd = bleobd;
        if (iBleCmd != null) {
            iBleCmd.checkThread();
        }
        if (UtilsApp.gsBleSend().check()) {
            new Handler(Looper.getMainLooper()).postDelayed(new Runnable() { // from class: com.hyll.ble.BLESend.1
                @Override // java.lang.Runnable
                public void run() {
                    if (UtilsApp.gsBleSend()._ble != null) {
                        UtilsApp.gsBleSend()._ble.checkThread();
                    }
                }
            }, 0L);
        }
    }

    public static void sendCmd(CmdRequest cmdRequest) {
        TreeNode treeNodeCurdev = UtilsField.curdev();
        if (PayUtils.checkExpireForce(UtilsField.tid())) {
            if (treeNodeCurdev == null) {
                UtilsDialog.hideWaiting();
                return;
            }
            long jCurrentTimeMillis = System.currentTimeMillis() / 1000;
            long j = treeNodeCurdev.getLong("expire_date");
            if (j > 0 && jCurrentTimeMillis > j) {
                if (!DataHelper.getcfg("role.devrole.mod_0F").equals("1")) {
                    UtilsDialog.hideWaiting();
                    return;
                }
            } else {
                UtilsDialog.hideWaiting();
                return;
            }
        }
        if (UtilsApp.gsBleSend().check()) {
            IBleCmd iBleCmd = UtilsApp.gsBleSend()._ble;
            if (cmdRequest._trcd.startsWith("3039")) {
                if (treeNodeCurdev != null) {
                    if (UtilsField.getDevType(treeNodeCurdev).startsWith("YZB")) {
                        LogManager.i("cmds", UtilsApp.gsBleSend()._bleins + ":" + cmdRequest._trcd, new Object[0]);
                        iBleCmd.sendCmd(cmdRequest);
                        return;
                    } else if (cmdRequest._hb != null) {
                        cmdRequest._hb.sendEmptyMessage(0);
                        return;
                    } else {
                        ConnTcp.putRequest(cmdRequest);
                        return;
                    }
                }
                if (cmdRequest._hb != null) {
                    cmdRequest._hb.sendEmptyMessage(0);
                    return;
                } else {
                    ConnTcp.putRequest(cmdRequest);
                    return;
                }
            }
            if (iBleCmd.isValid()) {
                if (cmdRequest._trcd.startsWith("303") && !cmdRequest._trcd.equals("303330")) {
                    String str = cmdRequest._keys.get("paswd");
                    if (!str.isEmpty() && !str.equals("1F82C942BEFDA29B6ED487A51DA199F78FCE7F05") && !str.equals(UtilsVar.getString("llpwd"))) {
                        TreeNode treeNode = new TreeNode();
                        MediaUtil.onError("EC0143");
                        UtilsField.setRetCode(treeNode, "EC0143");
                        CmdHelper.sendMessage(cmdRequest._slot, 0, treeNode);
                        LogManager.i("cmds", cmdRequest._trcd + " ret:EC0143", new Object[0]);
                        return;
                    }
                }
                LogManager.i("cmds", UtilsApp.gsBleSend()._bleins + ":" + cmdRequest._trcd, new Object[0]);
                iBleCmd.sendCmd(cmdRequest);
                return;
            }
            if (cmdRequest._trcd.equals("303599")) {
                return;
            }
            if (BluetoothControl.isBLEOK(MyApplication.getInstance()) != 0) {
                BluetoothControl.enableBLE(MyApplication.getInstance());
                UtilsDialog.hideWaiting();
                return;
            } else {
                UtilsMsg.response(cmdRequest._slot, 1, ErrorCode.EX_BT_NOT_BIND);
                return;
            }
        }
        if (cmdRequest._hb != null) {
            cmdRequest._hb.sendEmptyMessage(0);
        } else {
            ConnTcp.putRequest(cmdRequest);
        }
    }

    public static boolean sendObd(CmdRequest cmdRequest) {
        IBleCmd iBleCmd = bleobd;
        if (iBleCmd == null || !iBleCmd.isValid()) {
            return false;
        }
        bleobd.sendCmd(cmdRequest);
        return true;
    }

    public static void sendValid() {
        if (UtilsApp.gsBleSend().check()) {
            UtilsApp.gsBleSend()._ble.sendValid();
        }
    }

    public static void getRssiSettingValue(boolean z, IBleCmd.BleRssiListener bleRssiListener) {
        if (UtilsApp.gsBleSend().check()) {
            UtilsApp.gsBleSend()._ble.getRssiSettingValue(z, bleRssiListener);
        }
    }

    public static void setRssiSettingValue(int i, int i2) {
        if (UtilsApp.gsBleSend().check()) {
            UtilsApp.gsBleSend()._ble.setRssiSettingValue(i, i2);
        }
    }

    public static void onRecvice(String str) {
        if (UtilsApp.gsBleSend().check()) {
            UtilsApp.gsBleSend()._ble.onRecvice(str);
        }
    }

    public static boolean isValid() {
        if (UtilsApp.gsBleSend().check()) {
            return UtilsApp.gsBleSend()._ble.isValid();
        }
        return false;
    }

    public static boolean isConnected() {
        return BluetoothControl.isConnected();
    }

    public static void setScreen(boolean z) {
        if (UtilsApp.gsBleSend().check()) {
            UtilsApp.gsBleSend()._ble.setScreen(z);
        }
    }

    public static void setConnect(boolean z) {
        String str;
        if (UtilsApp.gsBleSend().check()) {
            if (UtilsApp.gsBleSend()._ble.isValid() && !z) {
                SendAction.wakeUp();
            }
            UtilsApp.gsBleSend()._ble.setConnect(z);
            long jCurrentTimeMillis = System.currentTimeMillis();
            if (jCurrentTimeMillis - _lastconn > 4000 || (!((str = _ltid) == null || str.equals(UtilsField.tid())) || UtilsApp.gsIbeacon().getDistance() == 3)) {
                UtilsApp.gsIbeacon().init();
                _lastconn = jCurrentTimeMillis;
                _locked = 0;
                _unlocked = 0;
                _tmlock = 0L;
                _tmunlock = 0L;
                _timelock = 0L;
                _timeunlock = 0L;
            }
        }
    }

    public static void retsetConnect(boolean z) {
        if (UtilsApp.gsBleSend().check()) {
            UtilsApp.gsBleSend()._ble.setConnect(z);
        }
    }

    public static void setDisConnect() {
        long jCurrentTimeMillis = System.currentTimeMillis();
        _ltid = UtilsField.tid();
        _lastconn = jCurrentTimeMillis;
    }

    public static void sendFirmInfo(String str) {
        if (UtilsApp.gsBleSend().check()) {
            UtilsApp.gsBleSend()._ble.sendFirmInfo(str);
        }
    }

    public static void sendFirm(String str) {
        if (UtilsApp.gsBleSend().check()) {
            UtilsApp.gsBleSend()._ble.sendFirm(str);
        }
    }

    public static void sendFirmCheck(String str) {
        if (UtilsApp.gsBleSend().check()) {
            UtilsApp.gsBleSend()._ble.sendFirmCheck(str);
        }
    }

    public static void sendFirmUpdate(String str) {
        if (UtilsApp.gsBleSend().check()) {
            UtilsApp.gsBleSend()._ble.sendFirmUpdate(str);
        }
    }

    public static void initFrimUpdate(IBleCmd.OnBleMsg onBleMsg, int i) {
        if (UtilsApp.gsBleSend().check()) {
            UtilsApp.gsBleSend()._ble.initFrimUpdate(onBleMsg, i);
        }
    }

    public static int bleLockSet() {
        if (UtilsApp.gsBleSend().check() && UtilsApp.gsBleSend()._ble.isValid()) {
            return UtilsApp.gsBleSend()._ble.sendBleLockSet();
        }
        return -1;
    }

    public static int bleLock() {
        if (UtilsApp.gsBleSend().check() && UtilsApp.gsBleSend()._ble.isValid()) {
            return UtilsApp.gsBleSend()._ble.sendBleLock();
        }
        return -1;
    }

    public static int bleUnlock() {
        if (UtilsApp.gsBleSend().check() && UtilsApp.gsBleSend()._ble.isValid()) {
            return UtilsApp.gsBleSend()._ble.sendBleUnlock();
        }
        return -1;
    }

    public static void Shake() {
        if (UtilsApp.gsBleSend().check() && UtilsApp.gsBleSend()._ble.isValid()) {
            UtilsApp.gsBleSend()._ble.sendShake();
        }
    }

    public static void Lock() {
        if (UtilsApp.gsBleSend().check()) {
            if (UtilsField.isBlePke() || UtilsField.isShake()) {
                CmdRequest cmdRequest = new CmdRequest();
                cmdRequest._keys = new TreeNode();
                cmdRequest._ip = Server.getIp();
                cmdRequest._domain = Server.getDomain();
                cmdRequest._domain2 = Server.getDomain2();
                cmdRequest._domain3 = Server.getDomain3();
                cmdRequest._port = Server.getPortCmd();
                cmdRequest._timeout = Server.getTimeout();
                cmdRequest._expire = System.currentTimeMillis() + cmdRequest._timeout;
                cmdRequest._slot = -1;
                cmdRequest._mode = 1;
                cmdRequest._trcd = "303110";
                UtilsApp.gsBleSend()._ble.sendCmd(cmdRequest);
            }
        }
    }

    public static void Unlock() {
        if (UtilsApp.gsBleSend().check()) {
            if (UtilsField.isBlePke() || UtilsField.isShake()) {
                CmdRequest cmdRequest = new CmdRequest();
                cmdRequest._keys = new TreeNode();
                cmdRequest._ip = Server.getIp();
                cmdRequest._domain = Server.getDomain();
                cmdRequest._domain2 = Server.getDomain2();
                cmdRequest._domain3 = Server.getDomain3();
                cmdRequest._port = Server.getPortCmd();
                cmdRequest._timeout = Server.getTimeout();
                cmdRequest._expire = System.currentTimeMillis() + cmdRequest._timeout;
                cmdRequest._slot = -1;
                cmdRequest._mode = 1;
                cmdRequest._trcd = "303115";
                UtilsApp.gsBleSend()._ble.sendCmd(cmdRequest);
            }
        }
    }

    public static void BleForceUnlock() {
        if (UtilsApp.gsBleSend().check()) {
            CmdRequest cmdRequest = new CmdRequest();
            cmdRequest._keys = new TreeNode();
            cmdRequest._ip = Server.getIp();
            cmdRequest._domain = Server.getDomain();
            cmdRequest._domain2 = Server.getDomain2();
            cmdRequest._domain3 = Server.getDomain3();
            cmdRequest._port = Server.getPortCmd();
            cmdRequest._timeout = Server.getTimeout();
            cmdRequest._tmsend = System.currentTimeMillis();
            cmdRequest._expire = System.currentTimeMillis() + cmdRequest._timeout;
            cmdRequest._slot = -1;
            cmdRequest._mode = 1;
            cmdRequest._trcd = "303117";
            UtilsApp.gsBleSend()._ble.sendCmd(cmdRequest);
        }
    }

    public static void checkValid() {
        if (!UtilsApp.gsBleSend().check() || UtilsApp.gsBleSend()._ble.isValid()) {
            return;
        }
        UtilsApp.gsBleSend()._ble.setConnect(true);
    }
}
