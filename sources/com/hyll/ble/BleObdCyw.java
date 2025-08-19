package com.hyll.ble;

import android.util.Log;
import androidx.exifinterface.media.ExifInterface;
import com.alipay.sdk.m.s.a;
import com.hyll.Cmd.CmdHelper;
import com.hyll.Cmd.CmdRequest;
import com.hyll.Controller.ControllerHelper;
import com.hyll.Utils.ErrorCode;
import com.hyll.Utils.Hex;
import com.hyll.Utils.MediaUtil;
import com.hyll.Utils.MyApplication;
import com.hyll.Utils.TreeNode;
import com.hyll.Utils.UtilsField;
import com.hyll.ble.IBleCmd;
import com.tencent.connect.common.Constants;
import java.util.Timer;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;
import org.altbeacon.beacon.logging.LogManager;

/* loaded from: classes2.dex */
public class BleObdCyw extends IBleCmd {
    static final int MODE_GET_RAND = 1;
    static final int MODE_SET_RAND = 2;
    static final int MODE_UNKNOWN = 0;
    static final int MODE_VALID = 3;
    public static boolean btencode = true;
    static String btfirm = "";
    static int btmode = 0;
    static String btrand = "";
    static String btrandkey = "";
    static String enbtfirm = "";
    static String enbtrand = "";
    static int gsSequence;
    static int gsi;
    static int i;
    static long tfault;
    BluetoothLeOBD_Ble _ble;
    long _bleunlocked;
    private Lock _cmdlock;
    long _expsave;
    private Lock _lock;
    long _nQBD;
    CmdRequest _req;
    long _rtime;
    long _stime;
    private long _stimer;
    long _thtime;
    private Timer _timer;
    long _tsave;
    private int _validseq;
    String buf;
    final String gsFill;
    int mlen;

    @Override // com.hyll.ble.IBleCmd
    public int bleLock() {
        return 0;
    }

    @Override // com.hyll.ble.IBleCmd
    public int bleUnLock() {
        return 0;
    }

    public boolean chkRsp(String str) {
        return true;
    }

    @Override // com.hyll.ble.IBleCmd
    public String getValid() {
        return "";
    }

    @Override // com.hyll.ble.IBleCmd
    public void initFrimUpdate(IBleCmd.OnBleMsg onBleMsg, int i2) {
    }

    @Override // com.hyll.ble.IBleCmd
    public void sendFirm(String str) {
    }

    @Override // com.hyll.ble.IBleCmd
    public void sendFirmCheck(String str) {
    }

    @Override // com.hyll.ble.IBleCmd
    public void sendFirmInfo(String str) {
    }

    @Override // com.hyll.ble.IBleCmd
    public void sendFirmUpdate(String str) {
    }

    @Override // com.hyll.ble.IBleCmd
    public void sendValid() {
    }

    public BleObdCyw() {
        this._cmdlock = new ReentrantLock();
        this.gsFill = "00000000000000000000000000000000";
        this.mlen = 0;
        this._nQBD = 61L;
        this._rtime = 0L;
        this._tsave = 0L;
        this._expsave = 0L;
        this._bleunlocked = 0L;
        this._lock = new ReentrantLock();
        this._validseq = 0;
        this._ble = MyApplication.getObdble4();
    }

    public BleObdCyw(BluetoothLeOBD_Ble bluetoothLeOBD_Ble) {
        this._cmdlock = new ReentrantLock();
        this.gsFill = "00000000000000000000000000000000";
        this.mlen = 0;
        this._nQBD = 61L;
        this._rtime = 0L;
        this._tsave = 0L;
        this._expsave = 0L;
        this._bleunlocked = 0L;
        this._lock = new ReentrantLock();
        this._validseq = 0;
        this._ble = bluetoothLeOBD_Ble;
    }

    @Override // com.hyll.ble.IBleCmd
    public synchronized void sendCmd(CmdRequest cmdRequest) {
        checkThread();
        if (!this._ble.isConnected()) {
            if (cmdRequest._hb != null) {
                cmdRequest._hb.sendEmptyMessage(0);
            }
            return;
        }
        this._cmdlock.lock();
        this._req = cmdRequest;
        cmdRequest._seq = "";
        String cmd = getCmd(cmdRequest._trcd, cmdRequest._keys);
        if (cmd.isEmpty()) {
            if (cmdRequest._hb != null) {
                cmdRequest._hb.sendEmptyMessage(0);
            }
        } else {
            long jCurrentTimeMillis = System.currentTimeMillis();
            this._stime = jCurrentTimeMillis;
            this._thtime = jCurrentTimeMillis + 3500;
            this._ble.writeCharacteristic(cmd, 1);
        }
        this._cmdlock.unlock();
    }

    @Override // com.hyll.ble.IBleCmd
    public void setConnect(boolean z) {
        this._rtime = 0L;
        if (!z) {
            btmode = 0;
            clear();
            UtilsField.updateBtSt();
        } else {
            btmode = 3;
            this._bleunlocked = 0L;
            checkThread();
            UtilsField.updateBtSt();
        }
    }

    @Override // com.hyll.ble.IBleCmd
    public synchronized boolean onRecvice(String str) {
        this.buf += str;
        this._expsave = System.currentTimeMillis();
        if (this.buf.length() <= 2) {
            return false;
        }
        if (this.mlen == 0) {
            while (this.buf.length() >= 6 && (!this.buf.substring(0, 2).equals("55") || (!this.buf.substring(2, 4).equals("AA") && !this.buf.substring(2, 4).equals("aa")))) {
                this.buf = this.buf.substring(2);
            }
            if (this.buf.length() >= 8) {
                this.mlen = (Integer.parseInt(this.buf.substring(5, 8), 16) * 2) + 8;
            }
        }
        if (this.mlen <= 0) {
            return false;
        }
        if (this.buf.length() < this.mlen) {
            return false;
        }
        onMessage();
        return true;
    }

    public void parserStatusFault(IBleCmd.BtMsg btMsg) throws NumberFormatException {
        System.currentTimeMillis();
        TreeNode treeNodeCurdev = UtilsField.curdev();
        if (treeNodeCurdev == null) {
            return;
        }
        treeNodeCurdev.set("obdble", "1");
        TreeNode treeNodeNode = treeNodeCurdev.node("lloc");
        String[] strArrSplit = btMsg.pack.substring(0, btMsg.pack.length() - 2).split(":");
        if (strArrSplit.length > 1) {
            String[] strArrSplit2 = strArrSplit[1].split(",");
            if (strArrSplit2.length > 1) {
                treeNodeNode.set("obd.fault", "");
                treeNodeNode.set("obd.fcount", "0");
                if (strArrSplit2[0].isEmpty()) {
                    return;
                }
                try {
                    int i2 = Integer.parseInt(strArrSplit2[0]);
                    if (i2 > 0) {
                        String[] strArrSplit3 = strArrSplit2[1].split(a.n);
                        treeNodeNode.set("obd.fault", "");
                        treeNodeNode.set("obd.fcount", i2 + "");
                        for (String str : strArrSplit3) {
                            treeNodeNode.set("obd.fault." + str, "");
                        }
                        return;
                    }
                    return;
                } catch (Exception unused) {
                    return;
                }
            }
            treeNodeNode.set("obd.fault", "");
            treeNodeNode.set("obd.fcount", "0");
        }
    }

    public void parserStatus0102(IBleCmd.BtMsg btMsg) {
        long jCurrentTimeMillis = System.currentTimeMillis() / 1000;
        TreeNode treeNodeCurdev = UtilsField.curdev();
        if (treeNodeCurdev == null) {
            return;
        }
        treeNodeCurdev.set("obdble", "1");
        TreeNode treeNodeNode = treeNodeCurdev.node("lloc");
        if (btMsg.msg.length() == 48) {
            treeNodeNode.set("o_sdt", jCurrentTimeMillis + "");
            try {
                treeNodeNode.set("mileage", (Integer.parseInt(btMsg.msg.substring(0, 8), 16) / 1000) + "");
            } catch (Exception unused) {
            }
            treeNodeNode.set("o_fuse", (Integer.parseInt(btMsg.msg.substring(8, 16), 16) / 1000) + "");
            treeNodeNode.set("o_xh", (Integer.parseInt(btMsg.msg.substring(16, 24), 16) / 1000) + "");
            treeNodeNode.set("volt", (Integer.parseInt(btMsg.msg.substring(24, 28), 16) / 100) + "");
            treeNodeNode.set("o_rpm", Integer.parseInt(btMsg.msg.substring(28, 32), 16) + "");
            treeNodeNode.set("speed", Integer.parseInt(btMsg.msg.substring(32, 34), 16) + "");
            treeNodeNode.set("o_air_flow", Integer.parseInt(btMsg.msg.substring(34, 36), 16) + "");
            treeNodeNode.set("o_air_pre", Integer.parseInt(btMsg.msg.substring(36, 38), 16) + "");
            treeNodeNode.set("o_ect", (Integer.parseInt(btMsg.msg.substring(38, 40), 16) - 40) + "");
            treeNodeNode.set("o_air_temp", (Integer.parseInt(btMsg.msg.substring(40, 42), 16) - 40) + "");
            treeNodeNode.set("o_lod", Integer.parseInt(btMsg.msg.substring(42, 44), 16) + "");
            treeNodeNode.set("o_tp", Integer.parseInt(btMsg.msg.substring(44, 46), 16) + "");
            treeNodeNode.set("o_fuel", "35%");
        }
        treeNodeNode.set("vst", "000020A000000000");
        treeNodeNode.set("lockst", "1");
        UtilsField.sendUpdate(0, null);
        if (jCurrentTimeMillis - this._tsave > 30) {
            this._tsave = jCurrentTimeMillis;
            UtilsField.save();
        }
    }

    private void parserStatus0106(IBleCmd.BtMsg btMsg) {
        long jCurrentTimeMillis = System.currentTimeMillis() / 1000;
        TreeNode treeNodeCurdev = UtilsField.curdev();
        if (treeNodeCurdev == null) {
            return;
        }
        treeNodeCurdev.set("obdble", "1");
        TreeNode treeNodeNode = treeNodeCurdev.node("lloc");
        if (btMsg.msg.length() >= 4) {
            if (btMsg.msg.substring(0, 2).equals("00")) {
                treeNodeNode.set("obd.fault", "");
                treeNodeNode.set("obd.fcount", "0");
            } else {
                cmdGetFault();
            }
        }
        UtilsField.sendUpdate(0, null);
        if (jCurrentTimeMillis - this._tsave > 30) {
            this._tsave = jCurrentTimeMillis;
            UtilsField.save();
        }
    }

    private void parserStatus0104(IBleCmd.BtMsg btMsg) {
        long jCurrentTimeMillis = System.currentTimeMillis() / 1000;
        TreeNode treeNodeCurdev = UtilsField.curdev();
        if (treeNodeCurdev == null) {
            return;
        }
        treeNodeCurdev.set("obdble", "1");
        TreeNode treeNodeNode = treeNodeCurdev.node("lloc");
        int length = (btMsg.msg.length() - 2) / 6;
        int i2 = 0;
        if (length > 0 && (btMsg.msg.length() - 2) % 6 == 0) {
            String strSubstring = btMsg.msg.substring(2);
            TreeNode treeNodeNode2 = treeNodeNode.node("obd.fault");
            int i3 = 0;
            while (i3 < length) {
                int i4 = i3 * 2;
                String strSubstring2 = strSubstring.substring(i4, i4 + 6);
                String strSubstring3 = strSubstring2.substring(i2, 1);
                if (strSubstring3.equals("0") || strSubstring3.equals("1") || strSubstring3.equals("2") || strSubstring3.equals("3")) {
                    strSubstring2 = "P" + strSubstring2.substring(0, 4);
                } else if (strSubstring3.equals(Constants.VIA_TO_TYPE_QZONE)) {
                    strSubstring2 = "C0" + strSubstring2.substring(1, 4);
                } else if (strSubstring3.equals("5")) {
                    strSubstring2 = "C1" + strSubstring2.substring(1, 4);
                } else if (strSubstring3.equals(Constants.VIA_SHARE_TYPE_INFO)) {
                    strSubstring2 = "C2" + strSubstring2.substring(1, 4);
                } else if (strSubstring3.equals("7")) {
                    strSubstring2 = "C3" + strSubstring2.substring(1, 4);
                } else if (strSubstring3.equals(Constants.VIA_SHARE_TYPE_PUBLISHVIDEO)) {
                    strSubstring2 = "B0" + strSubstring2.substring(1, 4);
                } else if (strSubstring3.equals(Constants.VIA_SHARE_TYPE_MINI_PROGRAM)) {
                    strSubstring2 = "B1" + strSubstring2.substring(1, 4);
                } else if (strSubstring3.equals(ExifInterface.GPS_MEASUREMENT_IN_PROGRESS)) {
                    strSubstring2 = "B2" + strSubstring2.substring(1, 4);
                } else if (strSubstring3.equals("B")) {
                    strSubstring2 = "B3" + strSubstring2.substring(1, 4);
                } else if (strSubstring3.equals("C")) {
                    strSubstring2 = "U0" + strSubstring2.substring(1, 4);
                } else if (strSubstring3.equals("D")) {
                    strSubstring2 = "U1" + strSubstring2.substring(1, 4);
                } else if (strSubstring3.equals(ExifInterface.LONGITUDE_EAST)) {
                    strSubstring2 = "U2" + strSubstring2.substring(1, 4);
                } else if (strSubstring3.equals("F")) {
                    strSubstring2 = "U3" + strSubstring2.substring(1, 4);
                }
                treeNodeNode2.set(strSubstring2, "1");
                i3++;
                i2 = 0;
            }
            treeNodeNode.set("obd.fcount", length + "");
        } else {
            treeNodeNode.set("obd.fault", "");
            treeNodeNode.set("obd.fcount", "0");
        }
        UtilsField.sendUpdate(0, null);
        if (jCurrentTimeMillis - this._tsave > 30) {
            this._tsave = jCurrentTimeMillis;
            UtilsField.save();
        }
    }

    public void onMessage() throws NumberFormatException {
        IBleCmd.BtMsg btMsg = new IBleCmd.BtMsg();
        TreeNode treeNode = new TreeNode();
        if (getResponse(btMsg)) {
            if (btMsg.type.equals("4101")) {
                parserStatusFault(btMsg);
                return;
            }
            if (btMsg.type.equals("4102")) {
                parserStatus0102(btMsg);
                btmode = 3;
                return;
            }
            if (btMsg.type.equals("4106")) {
                parserStatus0106(btMsg);
                return;
            }
            if (btMsg.type.equals("4103")) {
                parserStatus0104(btMsg);
                return;
            }
            if (btMsg.type.equals("4501")) {
                CmdRequest cmdRequest = this._req;
                if (cmdRequest != null) {
                    if (cmdRequest._hbs != null) {
                        this._req._hbs.sendEmptyMessage(0);
                    }
                    this._req._bleparm = "suc";
                    treeNode.clear();
                    if (this._req._msg.equals("01")) {
                        UtilsField.setRetCode(treeNode, ErrorCode.SUCCESS);
                        CmdHelper.sendMessage(this._req._slot, 0, treeNode);
                    } else {
                        UtilsField.setRetCode(treeNode, ErrorCode.EX_BT_FAILE);
                        CmdHelper.sendMessage(this._req._slot, 0, treeNode);
                    }
                    this._req = null;
                }
                this._req = null;
                return;
            }
            if (btMsg.type.equals("4405")) {
                CmdRequest cmdRequest2 = this._req;
                if (cmdRequest2 != null) {
                    if (cmdRequest2._hbs != null) {
                        this._req._hbs.sendEmptyMessage(0);
                    }
                    this._req._bleparm = "suc";
                    treeNode.clear();
                    UtilsField.setRetCode(treeNode, ErrorCode.SUCCESS);
                    treeNode.set("brand", btMsg.msg);
                    CmdHelper.sendMessage(this._req._slot, 0, treeNode);
                    this._req = null;
                }
                this._req = null;
                return;
            }
            if (btMsg.type.equals("4505")) {
                CmdRequest cmdRequest3 = this._req;
                if (cmdRequest3 != null) {
                    if (cmdRequest3._hbs != null) {
                        this._req._hbs.sendEmptyMessage(0);
                    }
                    this._req._bleparm = "suc";
                    treeNode.clear();
                    UtilsField.setRetCode(treeNode, ErrorCode.SUCCESS);
                    CmdHelper.sendMessage(this._req._slot, 0, treeNode);
                    this._req = null;
                }
                this._req = null;
            }
        }
    }

    @Override // com.hyll.ble.IBleCmd
    public boolean getResponse(IBleCmd.BtMsg btMsg) {
        int length = this.buf.length();
        int i2 = this.mlen;
        if (length < i2) {
            return false;
        }
        String strSubstring = this.buf.substring(0, i2);
        this.buf = this.buf.substring(this.mlen);
        this.mlen = 0;
        return parseMsg(strSubstring, btMsg);
    }

    public boolean parseMsg(String str, IBleCmd.BtMsg btMsg) {
        btMsg.pack = str;
        Log.e("obdble", btMsg.pack);
        if (str.length() < 14) {
            return false;
        }
        btMsg.type = str.substring(8, 12);
        if (str.length() > 14) {
            btMsg.msg = str.substring(12, str.length() - 2);
        }
        btMsg.trcd = btMsg.type;
        if (btMsg.msg != null) {
            return true;
        }
        btMsg.msg = "";
        return true;
    }

    @Override // com.hyll.ble.IBleCmd
    public void clear() {
        this._lock.lock();
        Timer timer = this._timer;
        if (timer != null) {
            timer.cancel();
            this._timer = null;
        }
        this._lock.unlock();
    }

    @Override // com.hyll.ble.IBleCmd
    public void checkThread() {
        runThread();
    }

    private synchronized void runThread() {
        this._validseq++;
        long jCurrentTimeMillis = System.currentTimeMillis();
        if (jCurrentTimeMillis - this._rtime > 8000) {
            cmdGetFault();
            this._rtime = jCurrentTimeMillis;
        }
    }

    public void cmdGetFault() {
        this._ble.writeCharacteristic(getCmd("0103", "", false), 0);
    }

    public void cmdClearFault() {
        this._ble.writeCharacteristic(getCmd("0104", "", false), 0);
    }

    public String getCmd(String str, String str2, boolean z) {
        UtilsField.btkey(null);
        int i2 = gsSequence + 1;
        gsSequence = i2;
        if (i2 > 15) {
            gsSequence = 1;
        }
        CmdRequest cmdRequest = this._req;
        if (cmdRequest != null && cmdRequest._seq.isEmpty()) {
            this._req._seq = String.format("%02X", Integer.valueOf(gsSequence));
        }
        int length = (str2.length() / 2) + 3;
        gsSequence = 0;
        String str3 = String.format("55AA%01X%03X%s%s", 0, Integer.valueOf(length), str, str2);
        char[] cArrHex2char = Hex.hex2char(str3);
        int length2 = cArrHex2char.length;
        int i3 = 0;
        for (int i4 = 2; i4 < length2; i4++) {
            i3 ^= cArrHex2char[i4];
        }
        String str4 = String.format("%s%02X0D0A", str3, Integer.valueOf(i3 % 256));
        LogManager.i("EXTRA_DATA BLE Send", str4, new Object[0]);
        return str4;
    }

    public String cmdTimer() {
        return getCmd("34", "", btencode);
    }

    public String cmdValid() {
        if (btrand.length() != 32) {
            btrandkey = "" + System.currentTimeMillis() + ((int) (System.currentTimeMillis() / 123456)) + ((int) (System.currentTimeMillis() / 1234567)) + ((int) (System.currentTimeMillis() / 12345678));
            String str = btrandkey + "00000000000000000000000000000000";
            btrandkey = str;
            btrandkey = str.substring(0, 28);
            btrand = btrandkey + "FFFF";
        }
        return getCmd("31", btrandkey, btencode);
    }

    @Override // com.hyll.ble.IBleCmd
    public boolean isValid() {
        return this._ble.isConnected();
    }

    public boolean isConnect() {
        return btmode != 0;
    }

    @Override // com.hyll.ble.IBleCmd
    public String getCmd(String str, TreeNode treeNode) {
        String str2;
        if (str.equals("303414")) {
            try {
                str2 = String.format("%08X", Integer.valueOf(treeNode.getInt("mileage")));
            } catch (Exception unused) {
                str2 = "00000000";
            }
            return getCmd("0501", str2, false);
        }
        if (!str.equals("303424")) {
            return "";
        }
        if (treeNode.get("operator").equals("0")) {
            return getCmd("0405", "", false);
        }
        return getCmd("0505", treeNode.get("brand"), false);
    }

    @Override // com.hyll.ble.IBleCmd
    public int bleShake() {
        TreeNode treeNodeCurdev = UtilsField.curdev();
        if (treeNodeCurdev != null && BLESend.isValid() && UtilsField.isShake()) {
            if (treeNodeCurdev.getInt("lloc.lockst") > 0) {
                treeNodeCurdev.set("lloc.lockst", "0");
                BLESend.Unlock();
                MediaUtil.onMP("shake", MyApplication.getInstance(), 1);
                ControllerHelper.sendUpdate(0, null);
            } else {
                BLESend.Lock();
                treeNodeCurdev.set("lloc.lockst", "1");
                MediaUtil.onMP("shake", MyApplication.getInstance(), 1);
                ControllerHelper.sendUpdate(0, null);
            }
        }
        return 1;
    }
}
