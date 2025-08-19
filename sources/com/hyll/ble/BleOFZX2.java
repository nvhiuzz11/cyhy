package com.hyll.ble;

import android.os.Message;
import com.hyll.Cmd.CmdHelper;
import com.hyll.Cmd.CmdRequest;
import com.hyll.Controller.ControllerHelper;
import com.hyll.Utils.ErrorCode;
import com.hyll.Utils.Hex;
import com.hyll.Utils.TreeNode;
import com.hyll.Utils.UtilsField;
import com.hyll.Utils.UtilsMsg;
import com.hyll.ble.IBleCmd;
import com.hyll.export.UtilsDialog;
import com.tencent.connect.common.Constants;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Timer;
import java.util.TreeMap;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;
import org.altbeacon.beacon.service.RangedBeacon;

/* loaded from: classes2.dex */
public class BleOFZX2 extends IBleCmd {
    static final int MODE_GET_RAND = 1;
    static final int MODE_SET_RAND = 2;
    static final int MODE_UNKNOWN = 0;
    static final int MODE_VALID = 3;
    static String _bt_mod_name = "";
    public static boolean btencode = true;
    static int btmode = 0;
    static String btrand = "";
    static int gsSequence;
    static int gsi;
    int _init;
    CmdRequest _req;
    String _setpaswd;
    char _spaswd;
    long _stime;
    private long _stimer;
    long _thtime;
    private Timer _timer;
    String _uuid;
    String buf;
    private Lock _cmdlock = new ReentrantLock();
    private Lock _seqlock = new ReentrantLock();
    final String gsFill = "00000000000000000000000000000000";
    int mlen = 0;
    String _paswd = null;
    int _clrlock = 0;
    int _recheck = 0;
    List<String> _cmds = new ArrayList();
    Map<String, String> _cmdrsp = new TreeMap();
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

    @Override // com.hyll.ble.IBleCmd
    public void sendCmd(CmdRequest cmdRequest) {
        checkThread();
        if (!BluetoothControl.isConnected()) {
            if (cmdRequest._hb != null) {
                TreeNode treeNode = new TreeNode();
                treeNode.clear();
                UtilsField.setRetCode(treeNode, ErrorCode.EX_BT_CONNECT);
                Message message = new Message();
                message.what = 0;
                message.obj = treeNode.toJson();
                cmdRequest._hb.sendMessage(message);
            } else {
                UtilsMsg.response(cmdRequest._slot, cmdRequest._mode, ErrorCode.EX_BT_CONNECT);
            }
            this._req = null;
            return;
        }
        this._cmdlock.lock();
        long jCurrentTimeMillis = System.currentTimeMillis();
        this._stime = jCurrentTimeMillis;
        this._thtime = jCurrentTimeMillis + RangedBeacon.DEFAULT_MAX_TRACKING_AGE;
        this._req = cmdRequest;
        cmdRequest._seq = "";
        String cmd = getCmd(cmdRequest._trcd, cmdRequest._keys);
        if (cmd.isEmpty()) {
            TreeNode treeNode2 = new TreeNode();
            UtilsField.setRetCode(treeNode2, ErrorCode.EX_BT_NOT_SUPPORT);
            CmdHelper.sendMessage(cmdRequest._slot, 0, treeNode2);
            this._req = null;
            return;
        }
        if (!cmd.equals("-")) {
            BluetoothControl.sendCfg(cmd);
        }
        this._cmdlock.unlock();
    }

    @Override // com.hyll.ble.IBleCmd
    public synchronized void sendValid() {
    }

    @Override // com.hyll.ble.IBleCmd
    public void setConnect(boolean z) {
        if (!z) {
            btmode = 0;
            clear();
            UtilsField.updateBtSt();
        } else {
            btmode = 3;
            this._validseq = 0;
            UtilsField.updateBtSt();
        }
    }

    @Override // com.hyll.ble.IBleCmd
    public boolean onRecvice(String str) {
        this.buf += str;
        while (this.buf.length() >= 6) {
            if (this.mlen > 0 && this.buf.substring(0, 2).equals("2A")) {
                if (this.buf.length() >= this.mlen) {
                    break;
                    break;
                }
                break;
            }
            while (this.buf.length() >= 6 && !this.buf.substring(0, 2).equals("2A")) {
                this.buf = this.buf.substring(2);
            }
            if (this.buf.length() >= 6) {
                int i = (Integer.parseInt(this.buf.substring(4, 6), 16) * 2) + 8;
                this.mlen = i;
                if (i > 100) {
                    this.mlen = 0;
                }
            }
            if (this.mlen > 0) {
                if (this.buf.length() >= this.mlen) {
                    onMessage();
                } else {
                    int length = this.buf.length();
                    int i2 = this.mlen;
                    if (length < i2 - 6 || !this.buf.substring(i2 - 8, i2 - 6).equals(Constants.VIA_REPORT_TYPE_SHARE_TO_TROOPBAR)) {
                        break;
                    }
                    this.mlen -= 6;
                    onMessage();
                }
            }
        }
        return false;
    }

    public void onMessage() {
        IBleCmd.BtMsg btMsg = new IBleCmd.BtMsg();
        TreeNode treeNode = new TreeNode();
        CmdRequest cmdRequest = this._req;
        TreeNode treeNodeCurdev = UtilsField.curdev();
        if (!getResponse(btMsg) || btMsg.trcd == null || btMsg.type == null) {
            return;
        }
        if (btMsg.type.equals("0F")) {
            if (treeNodeCurdev != null) {
                treeNodeCurdev.set("blename", Hex.hexStringToString(btMsg.msg));
                ControllerHelper.sendUpdate(0, null);
            }
        } else if (btMsg.type.equals("01")) {
            if (treeNodeCurdev != null) {
                treeNodeCurdev.set("server", Hex.hexStringToString(btMsg.msg));
                ControllerHelper.sendUpdate(0, null);
            }
        } else if (btMsg.type.equals("02")) {
            if (treeNodeCurdev != null) {
                treeNodeCurdev.set("port", Hex.hexStringToString(btMsg.msg));
                ControllerHelper.sendUpdate(0, null);
            }
        } else if (btMsg.type.equals("03")) {
            if (treeNodeCurdev != null) {
                treeNodeCurdev.set("apn", Hex.hexStringToString(btMsg.msg));
                ControllerHelper.sendUpdate(0, null);
            }
        } else if (btMsg.type.equals("04")) {
            if (treeNodeCurdev != null) {
                treeNodeCurdev.set("apn_usr", Hex.hexStringToString(btMsg.msg));
                ControllerHelper.sendUpdate(0, null);
            }
        } else if (btMsg.type.equals("05") && treeNodeCurdev != null) {
            treeNodeCurdev.set("apn_paswd", Hex.hexStringToString(btMsg.msg));
            ControllerHelper.sendUpdate(0, null);
        }
        if (cmdRequest != null) {
            if (cmdRequest._hbs != null) {
                cmdRequest._hbs.sendEmptyMessage(0);
            }
            cmdRequest._bleparm = "suc";
            UtilsField.setRetCode(treeNode, ErrorCode.SUCCESS);
            CmdHelper.sendMessage(cmdRequest._slot, 0, treeNode);
            this._req = null;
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
        if (str.length() < 6 || !chkRsp(str)) {
            return false;
        }
        try {
            btMsg.pack = str;
            btMsg.type = str.substring(2, 4);
            btMsg.trsq = str.substring(2, 4);
            btMsg.msg = str.substring(6, str.length() - 2);
            btMsg.trcd = btMsg.type;
            return true;
        } catch (NumberFormatException e) {
            e.printStackTrace();
            return true;
        } catch (StringIndexOutOfBoundsException e2) {
            e2.printStackTrace();
            return true;
        }
    }

    @Override // com.hyll.ble.IBleCmd
    public synchronized void clear() {
        Timer timer = this._timer;
        if (timer != null) {
            timer.cancel();
            this._timer = null;
        }
    }

    @Override // com.hyll.ble.IBleCmd
    public void checkThread() {
        runThread();
    }

    private void runThread() {
        this._validseq++;
        this._stimer = System.currentTimeMillis();
        if (BluetoothControl.isConnected()) {
            if ((btmode < 3 || btrand.length() != 32) && this._validseq % 4 == 0) {
                if (btmode == 0) {
                    btmode = 1;
                    UtilsField.updateBtSt();
                }
                sendValid();
            }
            BluetoothControl.onReadRemoteRssi();
        }
        try {
            CmdRequest cmdRequest = this._req;
            if (cmdRequest != null) {
                long j = this._stimer;
                if (j > this._thtime) {
                    UtilsDialog.hideWaiting();
                    UtilsMsg.response(this._req._slot, this._req._mode, ErrorCode.EX_BT_READ_TIMEOUT);
                    this._req = null;
                } else if (j > cmdRequest._expire - 5) {
                    UtilsDialog.hideWaiting();
                    UtilsMsg.response(this._req._slot, this._req._mode, ErrorCode.EX_BT_READ_TIMEOUT);
                    this._req = null;
                }
            }
        } catch (Exception e) {
            UtilsDialog.hideWaiting();
            e.printStackTrace();
        }
    }

    public String getCmd(String str, String str2, boolean z) {
        return String.format(Locale.getDefault(), "2A%s%02X%s23", str, Integer.valueOf(str2.length()), Hex.bytesToHexString(str2.getBytes()));
    }

    public String cmdTimer() {
        return getCmd("34", "", btencode);
    }

    public String cmdValid() {
        return getCmd("33", this._paswd, btencode);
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
        return cmdValid();
    }

    @Override // com.hyll.ble.IBleCmd
    public String getCmd(String str, TreeNode treeNode) {
        UtilsField.curdev();
        if (str.equals("303130")) {
            return "";
        }
        if (str.equals("303335")) {
            String strSubstring = treeNode.get("303335");
            if (strSubstring.length() > 13) {
                strSubstring = strSubstring.substring(0, 13);
            }
            _bt_mod_name = strSubstring;
            return getCmd("0F", "", btencode);
        }
        if (str.equals("303341")) {
            return getCmd("01", treeNode.get("303341"), btencode);
        }
        if (str.equals("303342")) {
            return getCmd("02", treeNode.get("303342"), btencode);
        }
        if (str.equals("303343")) {
            return getCmd("03", treeNode.get("303343"), btencode);
        }
        if (str.equals("303344")) {
            return getCmd("04", treeNode.get("303344"), btencode);
        }
        if (str.equals("303345")) {
            return getCmd("05", treeNode.get("303345"), btencode);
        }
        if (str.equals("303349")) {
            return getCmd("F1", "", btencode);
        }
        if (str.equals("30334A")) {
            return getCmd("F2", "", btencode);
        }
        if (str.equals("303463")) {
            return getCmd("02", "FFFF", false);
        }
        if (!str.equals("303461")) {
            return "";
        }
        if (treeNode.get("operator").equals("1")) {
            return getCmd(Constants.VIA_REPORT_TYPE_SHARE_TO_QZONE, String.format("%02X%02X%02X%02X%02X%02X", Integer.valueOf(treeNode.getInt("btpke")), Integer.valueOf(treeNode.getInt("btpkerate")), Integer.valueOf(treeNode.getInt("rssi_unlock")), Integer.valueOf(treeNode.getInt("rssi_lock")), Integer.valueOf(treeNode.getInt("key_303130")), Integer.valueOf(treeNode.getInt("key_powdey"))), false);
        }
        return getCmd(Constants.VIA_REPORT_TYPE_SHARE_TO_QQ, "00", false);
    }
}
