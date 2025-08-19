package com.hyll.ble;

import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.util.Log;
import androidx.exifinterface.media.ExifInterface;
import com.alipay.sdk.m.u.b;
import com.hyll.Cmd.CmdHelper;
import com.hyll.Cmd.CmdRequest;
import com.hyll.Cmd.SendTcpStatus;
import com.hyll.Controller.ControllerHelper;
import com.hyll.Utils.ErrorCode;
import com.hyll.Utils.Hex;
import com.hyll.Utils.TreeNode;
import com.hyll.Utils.UtilsField;
import com.hyll.Utils.UtilsMsg;
import com.hyll.ble.IBleCmd;
import com.hyll.export.UtilsDialog;
import com.tencent.connect.common.Constants;
import java.util.Timer;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;

/* loaded from: classes2.dex */
public class BleOFCF1 extends IBleCmd {
    static final int MODE_GET_RAND = 1;
    static final int MODE_SET_RAND = 2;
    static final int MODE_UNKNOWN = 0;
    static final int MODE_VALID = 3;
    static String _cmd = "";
    static int _crckey = 0;
    static String _paswd = "";
    static int _spaswd = 0;
    static String _trcd = "";
    public static boolean btencode = true;
    static String btfirm = "";
    static int btmode = 0;
    static String btrand = "";
    static String btrandkey = "";
    static String enbtfirm = "";
    static String enbtrand = "";
    static int gsSequence;
    static int gsi;
    CmdRequest _req;
    private String _setpaswd;
    long _stime;
    private long _stimer;
    long _thtime;
    private Timer _timer;
    final String gsFill = "00000000000000000000000000000000";
    String buf = "";
    int mlen = 0;
    private Lock _lock = new ReentrantLock();
    private int _validseq = 0;

    @Override // com.hyll.ble.IBleCmd
    public int bleLock() {
        return 0;
    }

    @Override // com.hyll.ble.IBleCmd
    public int bleShake() {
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
    public void initFrimUpdate(IBleCmd.OnBleMsg onBleMsg, int i) {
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

    public static int getkey() {
        TreeNode treeNodeCurdev = UtilsField.curdev();
        if (treeNodeCurdev != null) {
            _paswd = treeNodeCurdev.get("ori_paswd");
        }
        if (_paswd.length() == 6) {
            _paswd = Hex.stringToHexString(_paswd);
        } else {
            _paswd = "3030303030303030";
            _paswd = "3030303030303030".substring(0, 12);
        }
        return 0;
    }

    @Override // com.hyll.ble.IBleCmd
    public synchronized void sendCmd(CmdRequest cmdRequest) {
        checkThread();
        if (btmode == 3 && BluetoothControl.isConnected()) {
            this._req = cmdRequest;
            String cmd = getCmd(cmdRequest._trcd, cmdRequest._keys);
            long jCurrentTimeMillis = System.currentTimeMillis();
            this._stime = jCurrentTimeMillis;
            this._thtime = jCurrentTimeMillis + b.a;
            ControllerHelper.addLoadingText("lang.tips.command");
            ControllerHelper.addLoadingText("lang.tips.conn_tcp");
            ControllerHelper.addLoadingText("lang.tips.request");
            ControllerHelper.addLoadingText("lang.tips.wait_srv");
            BluetoothControl.sendCfg(cmd);
            ControllerHelper.addLoadingText("lang.tips.response");
            return;
        }
        if (cmdRequest._hb != null) {
            cmdRequest._hb.sendEmptyMessage(0);
        }
        this._req = null;
    }

    public String cmdValid(String str) {
        return getCmd("B1", str, btencode);
    }

    @Override // com.hyll.ble.IBleCmd
    public void sendValid() {
        if (btmode < 3 && BluetoothControl.isConnected()) {
            BluetoothControl.sendCfg(cmdValid(_paswd));
            gsi++;
        }
        checkThread();
    }

    String cmdSetPaswd(String str) {
        return getCmd("2", str, btencode);
    }

    void sendSetPaswd() {
        BluetoothControl.sendCfg(cmdValid("123456"));
        SystemClock.sleep(300L);
        BluetoothControl.sendCfg(cmdSetPaswd(_paswd));
    }

    @Override // com.hyll.ble.IBleCmd
    public void setConnect(boolean z) {
        if (!z) {
            btmode = 0;
            UtilsField.updateBtSt();
            clear();
        } else {
            btmode = 1;
            getkey();
            checkThread();
            UtilsField.updateBtSt();
        }
    }

    @Override // com.hyll.ble.IBleCmd
    public synchronized boolean onRecvice(String str) {
        if (this.buf.length() % 2 > 0) {
            this.buf = "";
        }
        this.buf += str;
        while (this.buf.length() >= 6) {
            while (this.buf.length() >= 6) {
                if (!this.buf.substring(0, 4).equals("B101") && !this.buf.substring(0, 4).equals("B201") && !this.buf.substring(0, 4).equals("C101") && !this.buf.substring(0, 4).equals("A107") && !this.buf.substring(0, 4).equals("A201") && !this.buf.substring(0, 4).equals("A301") && !this.buf.substring(0, 4).equals("A401") && !this.buf.substring(0, 4).equals("A501") && !this.buf.substring(0, 4).equals("A601") && !this.buf.substring(0, 4).equals("A701") && !this.buf.substring(0, 4).equals("A801") && !this.buf.substring(0, 4).equals("A901")) {
                    this.buf = this.buf.substring(2);
                }
                this.mlen = (Integer.parseInt(this.buf.substring(2, 4), 16) * 2) + 6;
            }
            if (this.mlen > 0) {
                if (this.buf.length() < this.mlen) {
                    return false;
                }
                onMessage();
                this.mlen = 0;
                if (btmode != 3) {
                    btmode = 3;
                    UtilsField.updateBtSt();
                }
            }
        }
        return false;
    }

    public void parserStatus(IBleCmd.BtMsg btMsg) {
        TreeNode treeNodeCurdev = UtilsField.curdev();
        TreeNode treeNode = new TreeNode();
        Hex.hex2char(btMsg.msg);
        if (treeNodeCurdev == null || btMsg.msg.length() < 4) {
            return;
        }
        treeNode.copy(treeNodeCurdev.node("lloc"));
        if (btMsg.type.equals("02")) {
            if (btMsg.msg.substring(0, 2).equals("00")) {
                treeNode.set("lockst", "1");
                treeNode.set("vcl_ant", "1");
            } else {
                treeNode.set("lockst", "0");
                treeNode.set("vcl_ant", "0");
            }
        } else if (btMsg.type.equals("06")) {
            if (btMsg.msg.substring(0, 2).equals("00")) {
                treeNode.set("acc", "0");
                treeNode.set("eng", "0");
            } else {
                treeNode.set("acc", "1");
                treeNode.set("eng", "1");
            }
        } else if (btMsg.type.equals(Constants.VIA_REPORT_TYPE_SHARE_TO_QQ)) {
            if (btMsg.msg.substring(0, 2).equals("00")) {
                treeNode.set("trunk", "0");
            } else {
                treeNode.set("trunk", "1");
            }
        }
        SendTcpStatus.onStatusBt(treeNode);
    }

    public void parserStatus69(IBleCmd.BtMsg btMsg) {
        TreeNode treeNodeCurdev = UtilsField.curdev();
        TreeNode treeNode = new TreeNode();
        if (treeNodeCurdev == null || btMsg.msg.length() < 10) {
            return;
        }
        char[] cArrHex2char = Hex.hex2char(btMsg.msg);
        treeNode.copy(treeNodeCurdev.node("lloc"));
        treeNode.set("wnd_lf", "0");
        treeNode.set("wnd_lb", "0");
        treeNode.set("wnd_rf", "0");
        treeNode.set("wnd_rb", "0");
        if ((cArrHex2char[0] & 1) > 0) {
            treeNode.set("acc", "1");
            treeNode.set("eng", "1");
        } else {
            treeNode.set("acc", "0");
            treeNode.set("eng", "0");
        }
        treeNode.set("dorst", "0");
        if ((cArrHex2char[0] & 2) > 0) {
            treeNode.set("dor_lf", "0");
        } else {
            treeNode.set("dor_lf", "1");
            treeNode.set("dorst", "1");
        }
        if ((cArrHex2char[0] & 4) > 0) {
            treeNode.set("dor_lb", "0");
        } else {
            treeNode.set("dor_lb", "1");
            treeNode.set("dorst", "1");
        }
        if ((cArrHex2char[0] & '\b') > 0) {
            treeNode.set("dor_rf", "0");
        } else {
            treeNode.set("dor_rf", "1");
            treeNode.set("dorst", "1");
        }
        if ((cArrHex2char[0] & 16) > 0) {
            treeNode.set("dor_rb", "0");
        } else {
            treeNode.set("dor_rb", "1");
            treeNode.set("dorst", "1");
        }
        if ((cArrHex2char[0] & ' ') > 0) {
            treeNode.set("lockst", "0");
            treeNode.set("vcl_ant", "0");
        } else {
            treeNode.set("lockst", "1");
            treeNode.set("vcl_ant", "1");
        }
        if ((cArrHex2char[0] & '@') > 0) {
            treeNode.set("trunk", "0");
        } else {
            treeNode.set("trunk", "1");
        }
        treeNode.set("volt", Integer.parseInt(btMsg.msg.substring(4, 6), 16) + "");
        try {
            if (cArrHex2char[3] > 127) {
                treeNode.set("temp", "-" + Integer.parseInt(btMsg.msg.substring(8, 10), 16));
            } else {
                treeNode.set("temp", Integer.parseInt(btMsg.msg.substring(8, 10), 16) + "");
            }
        } catch (Exception unused) {
        }
        treeNode.set("fmvolt", UtilsField.getStVoltStr(treeNode));
        treeNode.set("fmtmp", UtilsField.getStTempStr(treeNode));
        SendTcpStatus.onStatusBt(treeNode);
    }

    public void onMessage() {
        IBleCmd.BtMsg btMsg = new IBleCmd.BtMsg();
        CmdRequest cmdRequest = this._req;
        TreeNode treeNodeCurdev = UtilsField.curdev();
        if (!getResponse(btMsg) || btMsg.trcd == null || btMsg.type == null) {
            return;
        }
        if (btMsg.type.equals("B1")) {
            btmode = 3;
            UtilsField.setBtOnline(UtilsField.tid(), true);
            return;
        }
        if (btMsg.type.equals("A7")) {
            if (btmode != 3) {
                btmode = 3;
                UtilsField.setBtOnline(UtilsField.tid(), true);
            }
            if (treeNodeCurdev != null) {
                treeNodeCurdev.set("blesq", Integer.parseInt(btMsg.msg.substring(0, 2), 16) + "");
            }
            ControllerHelper.sendUpdate(0, null);
            return;
        }
        if (btMsg.type.startsWith("B2")) {
            if (cmdRequest != null) {
                try {
                    TreeNode treeNode = new TreeNode();
                    treeNode.clear();
                    UtilsField.setRetCode(treeNode, ErrorCode.SUCCESS);
                    CmdHelper.sendMessage(cmdRequest._slot, 0, treeNode);
                    parserStatus(btMsg);
                    this._req = null;
                } catch (NullPointerException unused) {
                }
                UtilsDialog.hideWaiting();
                return;
            }
            return;
        }
        if (btMsg.type.startsWith(ExifInterface.GPS_MEASUREMENT_IN_PROGRESS)) {
            if (btMsg.type.equals("A1") && treeNodeCurdev != null) {
                treeNodeCurdev.set("303410", btMsg.msg.substring(0, 2));
                treeNodeCurdev.set("303461", "0" + (Integer.parseInt(btMsg.msg.substring(2, 4), 10) - 48));
                treeNodeCurdev.set("303435", btMsg.msg.substring(4, 6));
                treeNodeCurdev.set("303411", btMsg.msg.substring(6, 8));
                treeNodeCurdev.set("303431", btMsg.msg.substring(8, 10));
                Log.e("getvall 303401", btMsg.msg);
                Log.e("getvall 303410", treeNodeCurdev.get("303410"));
                Log.e("getvall 303461", treeNodeCurdev.get("303461"));
                Log.e("getvall 303435", treeNodeCurdev.get("303435"));
                Log.e("getvall 303411", treeNodeCurdev.get("303411"));
                Log.e("getvall 303431", treeNodeCurdev.get("303431"));
            }
            if (cmdRequest != null) {
                try {
                    TreeNode treeNode2 = new TreeNode();
                    treeNode2.clear();
                    UtilsField.setRetCode(treeNode2, ErrorCode.SUCCESS);
                    CmdHelper.sendMessage(cmdRequest._slot, 0, treeNode2);
                    parserStatus(btMsg);
                    this._req = null;
                } catch (NullPointerException unused2) {
                }
                UtilsDialog.hideWaiting();
            }
        }
    }

    @Override // com.hyll.ble.IBleCmd
    public boolean getResponse(IBleCmd.BtMsg btMsg) {
        int length = this.buf.length();
        int i = this.mlen;
        if (length < i) {
            return false;
        }
        String strSubstring = this.buf.substring(0, i);
        this.buf = this.buf.substring(this.mlen);
        this.mlen = 0;
        return parseMsg(strSubstring, btMsg);
    }

    public boolean parseMsg(String str, IBleCmd.BtMsg btMsg) {
        if (str.length() < 6) {
            return false;
        }
        if (chkRsp(str)) {
            btMsg.type = str.substring(0, 2);
            btMsg.trsq = str.substring(2, 4);
            btMsg.msg = str.substring(4, str.length() - 2);
            btMsg.trcd = btMsg.type;
            btMsg.pack = str;
            return true;
        }
        Log.e("lzhBLECY002", "invalid response:" + str);
        return false;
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
    public synchronized void checkThread() {
        runThread();
    }

    public void runThread() {
        this._validseq++;
        this._stimer = System.currentTimeMillis();
        if (BluetoothControl.isConnected()) {
            if (btmode < 3 && this._validseq % 4 == 0) {
                sendValid();
            }
            if (this._validseq % 2 == 0) {
                BluetoothControl.onReadRemoteRssi();
            }
        }
        try {
            CmdRequest cmdRequest = this._req;
            if (cmdRequest != null) {
                long j = this._stimer;
                if (j > this._thtime) {
                    if (cmdRequest._hb != null) {
                        this._req._hb.sendEmptyMessage(0);
                    } else {
                        UtilsMsg.response(this._req._slot, this._req._mode, ErrorCode.EX_BT_SYNC_KEY);
                    }
                    this._req = null;
                    return;
                }
                if (j > cmdRequest._expire - 3) {
                    UtilsDialog.hideWaiting();
                    UtilsMsg.response(this._req._slot, this._req._mode, ErrorCode.EX_BT_READ_TIMEOUT);
                    this._req = null;
                }
            }
        } catch (Exception unused) {
            UtilsDialog.hideWaiting();
        }
    }

    public String getCmd(String str, String str2, boolean z) {
        int length = str2.length() / 2;
        int i = gsSequence + 1;
        gsSequence = i;
        if (i > 255) {
            gsSequence = 0;
        }
        String str3 = String.format("%s%02X%s", str, Integer.valueOf(str2.length() / 2), str2);
        char[] cArrHex2char = Hex.hex2char(str3);
        int length2 = cArrHex2char.length;
        int i2 = 0;
        for (int i3 = 1; i3 < length2; i3++) {
            i2 += cArrHex2char[i3];
        }
        return String.format("%s%02X", str3, Integer.valueOf((~(i2 % 256)) & 255));
    }

    @Override // com.hyll.ble.IBleCmd
    public boolean isValid() {
        return btmode == 3;
    }

    public boolean isConnect() {
        return btmode != 0;
    }

    @Override // com.hyll.ble.IBleCmd
    public String getValid() {
        return cmdValid("");
    }

    @Override // com.hyll.ble.IBleCmd
    public String getCmd(String str, TreeNode treeNode) {
        if (str.equals("303130")) {
            String cmd = getCmd("A6", "03", btencode);
            new Handler(Looper.myLooper()).postDelayed(new Runnable() { // from class: com.hyll.ble.BleOFCF1.1
                @Override // java.lang.Runnable
                public void run() {
                    BluetoothControl.sendCfg(BleOFCF1.this.getCmd("A6", "03", BleOFCF1.btencode));
                }
            }, 100L);
            return cmd;
        }
        if (str.equals("303131")) {
            return getCmd("A6", "03", btencode);
        }
        if (str.equals("303101")) {
            return getCmd("A6", "04", btencode);
        }
        if (str.equals("303161")) {
            return getCmd("A6", "04", btencode);
        }
        if (str.equals("303125")) {
            return getCmd("A6", "06", btencode);
        }
        if (str.equals("303120")) {
            return getCmd("A6", "05", btencode);
        }
        if (str.equals("303110")) {
            return getCmd("A6", "02", btencode);
        }
        if (str.equals("303115")) {
            return getCmd("A6", "01", btencode);
        }
        if (str.equals("303143")) {
            return getCmd("A9", "01", btencode);
        }
        if (str.equals("303144")) {
            return getCmd("A9", "00", btencode);
        }
        if (str.equals("303401")) {
            return getCmd("A1", "", btencode);
        }
        if (str.equals("303410")) {
            return getCmd("A2", treeNode.get("303410"), btencode);
        }
        if (str.equals("303461")) {
            return getCmd("A3", treeNode.get("303461"), btencode);
        }
        if (str.equals("303411")) {
            return getCmd("A4", treeNode.get("303411"), btencode);
        }
        if (str.equals("303431")) {
            return getCmd("A5", treeNode.get("303431"), btencode);
        }
        if (str.equals("303435")) {
            return getCmd("A8", treeNode.get("303435"), btencode);
        }
        if (!str.equals("303330")) {
            return "";
        }
        String str2 = treeNode.get("new_pwd");
        treeNode.get("paswd");
        String strStringToHexString = Hex.stringToHexString(str2);
        this._setpaswd = strStringToHexString;
        return getCmd("B2", strStringToHexString, btencode);
    }
}
