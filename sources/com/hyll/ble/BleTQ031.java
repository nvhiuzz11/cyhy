package com.hyll.ble;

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
import com.hyll.Utils.ToastUtil;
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
public class BleTQ031 extends IBleCmd {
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
        char[] charArray = UtilsField.btkey().toCharArray();
        _paswd = "";
        int i = 0;
        for (int i2 = 0; i < 6 && i2 < charArray.length; i2++) {
            char c = charArray[i2];
            if (c >= '0' && c <= '9') {
                _paswd += "" + charArray[i2];
                i++;
            }
        }
        String str = _paswd + "1212121212";
        _paswd = str;
        _paswd = str.substring(0, 6);
        _spaswd = 255;
        _crckey = 23205;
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
        return getCmd("1", str, btencode);
    }

    @Override // com.hyll.ble.IBleCmd
    public void sendValid() {
        if (btmode < 3 && BluetoothControl.isConnected()) {
            if (_spaswd == 0) {
                sendSetPaswd();
            } else {
                BluetoothControl.sendCfg(cmdValid(_paswd));
            }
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
            sendValid();
            UtilsField.updateBtSt();
        }
    }

    @Override // com.hyll.ble.IBleCmd
    public synchronized boolean onRecvice(String str) {
        this.buf += str;
        while (this.buf.length() >= 6) {
            while (true) {
                if (this.buf.length() < 6) {
                    break;
                }
                if (this.buf.substring(0, 2).equals(Constants.VIA_ACT_TYPE_TWENTY_EIGHT)) {
                    if (this.buf.substring(2, 4).equals("39")) {
                        this.mlen = 26;
                    } else {
                        this.mlen = 18;
                    }
                } else {
                    this.buf = this.buf.substring(2);
                }
            }
            if (this.mlen > 0) {
                if (this.buf.length() < this.mlen) {
                    return false;
                }
                onMessage();
                this.mlen = 0;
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
            treeNode.set("acc", "0");
            treeNode.set("eng", "0");
        } else {
            treeNode.set("acc", "1");
            treeNode.set("eng", "1");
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
            ToastUtil.makeText("temp" + btMsg.msg.substring(8), 48);
        }
        treeNode.set("fmvolt", UtilsField.getStVoltStr(treeNode));
        treeNode.set("fmtmp", UtilsField.getStTempStr(treeNode));
        SendTcpStatus.onStatusBt(treeNode);
    }

    public void onMessage() {
        IBleCmd.BtMsg btMsg = new IBleCmd.BtMsg();
        if (!getResponse(btMsg) || btMsg.trcd == null || btMsg.type == null) {
            return;
        }
        if (btMsg.type.equals("31")) {
            if (btMsg.msg.equals("31")) {
                btmode = 3;
                UtilsField.setBtOnline(UtilsField.tid(), true);
                return;
            } else {
                _spaswd = 0;
                sendValid();
                return;
            }
        }
        if (btMsg.type.equals("39")) {
            parserStatus69(btMsg);
            return;
        }
        if (btMsg.type.equals("32") || this._req == null) {
            return;
        }
        try {
            TreeNode treeNode = new TreeNode();
            treeNode.clear();
            UtilsField.setRetCode(treeNode, ErrorCode.SUCCESS);
            CmdHelper.sendMessage(this._req._slot, 0, treeNode);
            parserStatus(btMsg);
            this._req = null;
        } catch (NullPointerException unused) {
        }
        UtilsDialog.hideWaiting();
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
        if (str.length() < 18) {
            return false;
        }
        if (chkRsp(str)) {
            btMsg.type = str.substring(2, 4);
            btMsg.trsq = str.substring(6, 12);
            btMsg.msg = str.substring(14, str.length() - 2);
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
        CmdRequest cmdRequest = this._req;
        if (cmdRequest != null) {
            cmdRequest._seq = String.format("%03d", Integer.valueOf(gsSequence));
        }
        return Hex.printHexString(String.format("(%s,%03d,%s)", str, Integer.valueOf(gsSequence), str2).getBytes());
    }

    public String cmdLock(String str) {
        return getCmd("3", "5", btencode);
    }

    public String cmdUnLock(String str) {
        return getCmd("3", Constants.VIA_TO_TYPE_QZONE, btencode);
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
        return cmdUnLock(Constants.VIA_TO_TYPE_QZONE);
    }

    @Override // com.hyll.ble.IBleCmd
    public String getCmd(String str, TreeNode treeNode) {
        String cmd;
        if (str.equals("303130") || str.equals("303131")) {
            cmd = getCmd("3", Constants.VIA_SHARE_TYPE_INFO, btencode);
        } else if (str.equals("303101")) {
            cmd = getCmd("3", "3", btencode);
        } else if (str.equals("303124") || str.equals("303125") || str.equals("303126") || str.equals("303127")) {
            cmd = getCmd("3", "2", btencode);
        } else if (str.equals("303120") || str.equals("303121") || str.equals("303122")) {
            cmd = getCmd("3", "1", btencode);
        } else if (str.equals("303103")) {
            cmd = getCmd("3", "D", btencode);
        } else if (str.equals("303110") || str.equals("303111")) {
            cmd = getCmd("3", "5", btencode);
        } else if (str.equals("303115") || str.equals("303116")) {
            cmd = getCmd("3", Constants.VIA_TO_TYPE_QZONE, btencode);
        } else if (str.equals("303132")) {
            cmd = getCmd("3", ExifInterface.GPS_MEASUREMENT_IN_PROGRESS, btencode);
        } else {
            cmd = str.equals("303133") ? getCmd("3", "B", btencode) : "";
        }
        cmd.isEmpty();
        return cmd;
    }
}
