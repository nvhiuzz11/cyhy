package com.hyll.ble;

import android.os.SystemClock;
import android.util.Log;
import com.alipay.sdk.m.u.b;
import com.hyll.Cmd.CmdHelper;
import com.hyll.Cmd.CmdRequest;
import com.hyll.Cmd.SendTcpStatus;
import com.hyll.Controller.ControllerHelper;
import com.hyll.Data.DataHelper;
import com.hyll.Utils.ErrorCode;
import com.hyll.Utils.Hex;
import com.hyll.Utils.TreeNode;
import com.hyll.Utils.UtilsField;
import com.hyll.ble.IBleCmd;
import com.hyll.export.UtilsDialog;
import java.util.Timer;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;

/* loaded from: classes2.dex */
public class BleZD01 extends IBleCmd {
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

    public int do_crc_16(char[] cArr, int i) {
        for (char c : cArr) {
            int i2 = (c << '\b') & 65535;
            for (int i3 = 0; i3 < 8; i3++) {
                i = ((((short) i) ^ ((short) i2)) < 0 ? (i << 1) ^ 4129 : i << 1) & 65535;
                i2 = (i2 << 1) & 65535;
            }
        }
        return i & 65535;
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
        String str = _paswd + "121212";
        _paswd = str;
        String strSubstring = str.substring(0, 6);
        _paswd = strSubstring;
        _paswd = Hex.printHexString(strSubstring.getBytes());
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
        return getCmd("0A", str, btencode);
    }

    @Override // com.hyll.ble.IBleCmd
    public void sendValid() {
        if (btmode < 3 && BluetoothControl.connState() == 2) {
            if (_spaswd == 0) {
                sendSetPaswd();
            } else {
                BluetoothControl.sendCfg(cmdValid("01" + _paswd));
            }
            gsi++;
        }
        checkThread();
    }

    String cmdSetPaswd(String str) {
        return getCmd("0B", "303030303030" + str, btencode);
    }

    void sendSetPaswd() {
        String strCmdValid = cmdValid("01303030303030");
        BluetoothControl.sendCfg("CD0A0130303030303000");
        SystemClock.sleep(100L);
        BluetoothControl.sendCfg(strCmdValid);
        SystemClock.sleep(100L);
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
        this.buf = str;
        int length = str.length();
        this.mlen = length;
        if (length <= 0) {
            return false;
        }
        if (this.buf.length() < this.mlen) {
            return false;
        }
        onMessage();
        return true;
    }

    public void parserStatus(IBleCmd.BtMsg btMsg) {
        TreeNode treeNodeCurdev = UtilsField.curdev();
        TreeNode treeNode = new TreeNode();
        if (treeNodeCurdev == null) {
            return;
        }
        treeNode.copy(treeNodeCurdev.node("lloc"));
        String str = treeNode.get("eng");
        if (btMsg != null) {
            Hex.hex2char(btMsg.msg);
            if (btMsg.msg.length() < 2) {
                return;
            }
            String strSubstring = btMsg.msg.substring(0, 2);
            if (btMsg.type.equals("0D")) {
                if (strSubstring.equals("C1")) {
                    treeNode.set("lockst", "1");
                    treeNode.set("vcl_ant", "1");
                } else if (strSubstring.equals("C2")) {
                    treeNode.set("lockst", "0");
                    treeNode.set("vcl_ant", "0");
                } else if (strSubstring.equals("C5")) {
                    treeNode.set("acc", "1");
                    treeNode.set("eng", "1");
                } else if (strSubstring.equals("C6")) {
                    treeNode.set("acc", "0");
                    treeNode.set("eng", "0");
                }
            } else if (btMsg.type.equals("A1")) {
                if (strSubstring.equals("00")) {
                    treeNode.set("acc", "1");
                    treeNode.set("eng", "1");
                } else if (strSubstring.equals("01")) {
                    treeNode.set("acc", "0");
                    treeNode.set("eng", "0");
                }
            }
            long jCurrentTimeMillis = System.currentTimeMillis() / 1000;
            treeNode.set("key_in", "1");
            if (str.equals("0") && treeNode.get("eng").equals("1") && jCurrentTimeMillis - treeNodeCurdev.getLong("s_303120") < 60 && treeNodeCurdev.getLong("rdt_sdt") < treeNodeCurdev.getLong("s_303120")) {
                treeNode.set("lstart", jCurrentTimeMillis + "");
                String str2 = (stopTime() * 60) + "";
                treeNode.set("dsdt", str2);
                treeNodeCurdev.set("lloc.dsdt", str2);
                treeNodeCurdev.set("rdt", str2);
                treeNodeCurdev.set("rdt_sdt", jCurrentTimeMillis + "");
            }
            if (!treeNode.get("eng").equals("1")) {
                treeNode.set("dsdt", "0");
            } else if (jCurrentTimeMillis - treeNodeCurdev.getLong("s_303120") < 60 && treeNodeCurdev.getLong("rdt_sdt") < treeNodeCurdev.getLong("s_303120")) {
                int iStopTime = stopTime() * 60;
                if (iStopTime <= 0) {
                    iStopTime = 0;
                }
                treeNode.set("dsdt", iStopTime + "");
                treeNodeCurdev.set("lloc.dsdt", iStopTime + "");
                treeNodeCurdev.set("rdt", iStopTime + "");
                treeNodeCurdev.set("rdt_sdt", jCurrentTimeMillis + "");
            }
            SendTcpStatus.onStatusBt(treeNode);
        }
    }

    public void onMessage() {
        IBleCmd.BtMsg btMsg = new IBleCmd.BtMsg();
        TreeNode treeNode = new TreeNode();
        if (!getResponse(btMsg) || btMsg.trcd == null || btMsg.type == null) {
            return;
        }
        if (btMsg.type.equals("1F")) {
            _spaswd = 0;
            btmode = 2;
            return;
        }
        if (btMsg.type.equals("0A")) {
            if (btMsg.msg.length() == 4 && btMsg.msg.substring(0, 2).equals("00")) {
                btmode = 3;
                UtilsField.setBtOnline(UtilsField.tid(), true);
                return;
            } else {
                _spaswd = 0;
                sendValid();
                return;
            }
        }
        if (btMsg.type.equals("0B")) {
            _spaswd = 1;
            sendValid();
            return;
        }
        if (btMsg.type.equals("A1")) {
            parserStatus(btMsg);
            return;
        }
        if (btMsg.type.equals("0D")) {
            if (this._req != null) {
                try {
                    if (btMsg.msg.length() == 4 && btMsg.msg.substring(2, 4).equals("00")) {
                        treeNode.clear();
                        UtilsField.setRetCode(treeNode, ErrorCode.SUCCESS);
                        CmdHelper.sendMessage(this._req._slot, 0, treeNode);
                        this._req = null;
                    } else {
                        treeNode.clear();
                        UtilsField.setRetCode(treeNode, ErrorCode.EX_CONTROL_FAILED);
                        CmdHelper.sendMessage(this._req._slot, 0, treeNode);
                        this._req = null;
                    }
                } catch (NullPointerException unused) {
                }
                UtilsDialog.hideWaiting();
            }
            parserStatus(btMsg);
            return;
        }
        CmdRequest cmdRequest = this._req;
        if (cmdRequest != null) {
            try {
                if (cmdRequest._seq.equals(btMsg.type)) {
                    treeNode.clear();
                    UtilsField.setRetCode(treeNode, ErrorCode.SUCCESS);
                    CmdHelper.sendMessage(this._req._slot, 0, treeNode);
                    parserStatus(btMsg);
                    this._req = null;
                }
            } catch (NullPointerException unused2) {
            }
            UtilsDialog.hideWaiting();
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
        if (str.length() < 8) {
            return false;
        }
        if (chkRsp(str)) {
            btMsg.type = str.substring(2, 4);
            btMsg.msg = str.substring(4, str.length() - 2);
            btMsg.trcd = btMsg.type;
            if (btMsg.msg != null) {
                return true;
            }
            btMsg.msg = "";
            return true;
        }
        Log.e("lzhBLEZD001", "invalid response:" + str);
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
        TreeNode treeNode = new TreeNode();
        this._validseq++;
        this._stimer = System.currentTimeMillis();
        if (BluetoothControl.isConnected() && btmode < 3 && this._validseq % 4 == 0) {
            sendValid();
        }
        try {
            CmdRequest cmdRequest = this._req;
            if (cmdRequest != null) {
                long j = this._stimer;
                if (j > this._thtime) {
                    UtilsDialog.hideWaiting();
                    treeNode.clear();
                    UtilsField.setRetCode(treeNode, ErrorCode.SUCCESS);
                    CmdHelper.sendMessage(this._req._slot, 0, treeNode);
                    parserStatus(null);
                    this._req = null;
                    return;
                }
                if (j > cmdRequest._expire - 3) {
                    UtilsDialog.hideWaiting();
                    treeNode.clear();
                    UtilsField.setRetCode(treeNode, ErrorCode.SUCCESS);
                    CmdHelper.sendMessage(this._req._slot, 0, treeNode);
                    parserStatus(null);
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
            cmdRequest._bleparm = str2;
        }
        String str3 = String.format("CD%s%s", str, str2);
        int i2 = 0;
        for (char c : Hex.hex2char(str3)) {
            i2 += c;
        }
        return String.format("%s%02X", str3, Integer.valueOf(i2 % 256));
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
        return getCmd("01", "c2", btencode);
    }

    @Override // com.hyll.ble.IBleCmd
    public String getCmd(String str, TreeNode treeNode) {
        String str2;
        String cmd = "";
        if (str.equals("303130") || str.equals("303131")) {
            cmd = getCmd("0d", "C3", btencode);
            this._req._seq = "0d";
        } else if (str.equals("303101")) {
            cmd = getCmd("0d", "C4", btencode);
            this._req._seq = "0d";
        } else if (str.equals("303124") || str.equals("303125") || str.equals("303126") || str.equals("303127")) {
            cmd = getCmd("0d", "C6", btencode);
            this._req._seq = "0d";
        } else if (str.equals("303120")) {
            TreeNode treeNodeCurdev = UtilsField.curdev();
            if (treeNodeCurdev != null) {
                treeNodeCurdev.set("s_303120", (System.currentTimeMillis() / 1000) + "");
                if (treeNode.getInt("303413") > 0) {
                    str2 = String.format("%02X", Integer.valueOf(treeNode.getInt("303413")));
                    DataHelper.setcfg("config.devcfg.303413", treeNode.getInt("303413") + "");
                } else {
                    str2 = treeNodeCurdev != null ? String.format("%02X", Integer.valueOf(Integer.parseInt(DataHelper.getcfg("config.devcfg.303413")))) : "1E";
                }
                treeNodeCurdev.set("l_303413", str2.equals("00") ? "1E" : str2);
            }
            cmd = getCmd("0d", "C5", btencode);
        } else if (str.equals("303121") || str.equals("303122")) {
            cmd = getCmd("0d", "C5", btencode);
        } else if (!str.equals("303103")) {
            if (str.equals("303110") || str.equals("303111")) {
                cmd = getCmd("0d", "C1", btencode);
                this._req._seq = "0d";
            } else if (str.equals("303115") || str.equals("303116")) {
                cmd = getCmd("0d", "C2", btencode);
                this._req._seq = "0d";
            }
        }
        cmd.isEmpty();
        return cmd;
    }
}
