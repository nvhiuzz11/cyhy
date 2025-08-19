package com.hyll.ble;

import android.util.Log;
import com.hyll.Cmd.CmdHelper;
import com.hyll.Cmd.CmdRequest;
import com.hyll.Cmd.IAction;
import com.hyll.Cmd.SendTcpStatus;
import com.hyll.Utils.ErrorCode;
import com.hyll.Utils.Hex;
import com.hyll.Utils.TreeNode;
import com.hyll.Utils.UtilsApp;
import com.hyll.Utils.UtilsField;
import com.hyll.Utils.UtilsMsg;
import com.hyll.ble.IBleCmd;
import com.hyll.export.UtilsDialog;
import com.tencent.connect.common.Constants;
import java.lang.reflect.InvocationTargetException;
import java.util.Timer;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;
import org.altbeacon.beacon.service.RangedBeacon;

/* loaded from: classes2.dex */
public class BleKD01 extends IBleCmd implements IAction.Delegate {
    static final int MODE_GET_RAND = 1;
    static final int MODE_SET_RAND = 2;
    static final int MODE_UNKNOWN = 0;
    static final int MODE_VALID = 3;
    private static String _defpaswd;
    private static String _paswd;
    static long _tconn;
    static int btmode;
    CmdRequest _req;
    long _stime;
    private long _stimer;
    long _thtime;
    private Timer _timer;
    boolean _lockconn = false;
    String _randkey = "";
    long _ltidxqry = 0;
    private Lock _lock = new ReentrantLock();
    private int _validseq = 0;
    String buf = "";
    int mlen = 0;
    boolean _getlockunlock = false;
    boolean _getrssi = false;
    long _trssi = 0;
    boolean _bconnlst = false;
    boolean _bpkeon = false;

    @Override // com.hyll.Cmd.IAction.Delegate
    public void beginExecute(int i, TreeNode treeNode) {
    }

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

    @Override // com.hyll.Cmd.IAction.Delegate
    public void endExecute(int i, TreeNode treeNode) {
    }

    @Override // com.hyll.Cmd.IAction.Delegate
    public void exceptinExecute(int i, TreeNode treeNode) {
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

    @Override // com.hyll.Cmd.IAction.Delegate
    public void finishExecute(int i, TreeNode treeNode) {
        TreeNode treeNodeCurdev = UtilsField.curdev();
        if (treeNode == null || treeNodeCurdev == null) {
            return;
        }
        if (treeNode.get("sys_head.code").equals("20108011")) {
            treeNodeCurdev.copy(treeNode.node("body"));
            this._bconnlst = true;
        }
        treeNode.get("sys_head.code").equals("10003510");
    }

    public void getAuthList() {
        long jCurrentTimeMillis = System.currentTimeMillis();
        if (jCurrentTimeMillis - this._ltidxqry > RangedBeacon.DEFAULT_MAX_TRACKING_AGE) {
            CmdHelper.ctrlAction(UtilsApp.gsSwap().node("nil"), "actions.auth.20108011", this, 0, "");
        }
        this._ltidxqry = jCurrentTimeMillis - 1000;
    }

    public void chkAuthList() {
        TreeNode treeNodeCurdev = UtilsField.curdev();
        if (treeNodeCurdev == null) {
            return;
        }
        treeNodeCurdev.getLong("pke_sdt");
        System.currentTimeMillis();
        if (treeNodeCurdev.get("auth_role").isEmpty()) {
            if (treeNodeCurdev.get("pke_idx").isEmpty()) {
                return;
            }
            UtilsApp.gsSwap().set("auth_role", treeNodeCurdev.get("pke_idx"));
            CmdHelper.ctrlAction(UtilsApp.gsSwap().node("nil"), "actions.auth.10003510", this, 0, "");
            return;
        }
        if (treeNodeCurdev.get("pke_idx").equals(treeNodeCurdev.get("auth_role"))) {
            return;
        }
        BluetoothControl.sendCfgDo(getCmd(Constants.VIA_REPORT_TYPE_SHARE_TO_QQ, "2C", treeNodeCurdev.get("auth_role")), 0);
        UtilsApp.gsSwap().set("auth_role", treeNodeCurdev.get("pke_idx"));
        CmdHelper.ctrlAction(UtilsApp.gsSwap().node("nil"), "actions.auth.10003510", this, 0, "");
    }

    @Override // com.hyll.ble.IBleCmd
    public synchronized void sendCmd(CmdRequest cmdRequest) {
        if (btmode != 3) {
            UtilsMsg.response(cmdRequest._slot, cmdRequest._mode, ErrorCode.EX_BT_SYNC_KEY);
            return;
        }
        this._req = cmdRequest;
        long jCurrentTimeMillis = System.currentTimeMillis();
        this._stime = jCurrentTimeMillis;
        this._thtime = jCurrentTimeMillis + 2000;
        getCmd(cmdRequest._trcd, cmdRequest._keys);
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
        if (_paswd.length() < 6) {
            _paswd = ErrorCode.SUCCESS;
        }
        _paswd = _paswd.substring(0, 6);
        _defpaswd = ErrorCode.SUCCESS;
        return 0;
    }

    @Override // com.hyll.ble.IBleCmd
    public void sendValid() {
        String str = _paswd;
        if (str == null) {
            getkey();
        } else if (str.isEmpty()) {
            return;
        }
        BluetoothControl.sendCfg(getValid());
    }

    @Override // com.hyll.ble.IBleCmd
    public void setConnect(boolean z) {
        if (!z) {
            btmode = 0;
            UtilsField.updateBtSt();
            return;
        }
        Log.e("lzh", "setConnect");
        btmode = 2;
        getkey();
        this._randkey = "";
        this._bpkeon = true;
        sendValid();
        checkThread();
        UtilsField.updateBtSt();
        getAuthList();
    }

    public void parserStatus(IBleCmd.BtMsg btMsg) {
        TreeNode treeNodeCurdev = UtilsField.curdev();
        TreeNode treeNode = new TreeNode();
        Hex.hex2char(btMsg.msg);
        if (treeNodeCurdev == null || btMsg.msg.length() < 2) {
            return;
        }
        treeNode.copy(treeNodeCurdev.node("lloc"));
        if (btMsg.msg.substring(0, 2).equals("02")) {
            treeNode.set("lockst", "1");
            treeNode.set("vcl_ant", "1");
            treeNode.set("trunk", "0");
        } else if (btMsg.msg.substring(0, 2).equals("01")) {
            treeNode.set("lockst", "0");
            treeNode.set("vcl_ant", "0");
        } else if (btMsg.msg.substring(0, 2).equals("04")) {
            treeNode.set("trunk", treeNode.get("trunk").equals("1") ? "0" : "1");
        }
        UtilsField.save();
        SendTcpStatus.onStatusBt(treeNode);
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

    private void runThread() {
        this._validseq++;
        this._stimer = System.currentTimeMillis();
        if (BluetoothControl.isConnected()) {
            if (btmode < 3) {
                if (this._validseq % 4 == 0) {
                    sendValid();
                }
            } else if (this._validseq % 2 == 0) {
                if (this._getrssi && this._stimer - this._trssi > 1000) {
                    getRssiSettingValue(true, this._rssiListener);
                } else if (this._bconnlst) {
                    getConnList();
                } else if (this._bpkeon) {
                    getPkeSt();
                }
            }
        }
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
        if (_paswd == null) {
            getkey();
        }
        String str = String.format("55AA2E%02X%04X%02X02%s", 16, 5, 4, _paswd);
        byte[] bArrHexStringToBytes = Hex.hexStringToBytes(str);
        return String.format("%s%02X", str, Byte.valueOf(CRC8.calcCrc8(bArrHexStringToBytes, 3, bArrHexStringToBytes.length - 3)));
    }

    public String getCmdV(String str, String str2, String str3) {
        String str4 = String.format("55AA2E%s%04X%s02%s", str, Integer.valueOf((str3.length() / 2) + 2), str2, str3);
        byte[] bArrHexStringToBytes = Hex.hexStringToBytes(str4);
        return String.format("%s%02X", str4, Byte.valueOf(CRC8.calcCrc8(bArrHexStringToBytes, 3, bArrHexStringToBytes.length - 3)));
    }

    public String getCmd(String str, String str2, String str3) {
        UtilsField.btkey(null);
        String str4 = String.format("55AA2E%s%04X%s%s", str, Integer.valueOf((this._randkey.length() / 2) + (str3.length() / 2) + 2), str2, String.format("02%s%s", this._randkey, str3));
        byte[] bArrHexStringToBytes = Hex.hexStringToBytes(str4);
        return String.format("%s%02X", str4, Byte.valueOf(CRC8.calcCrc8(bArrHexStringToBytes, 3, bArrHexStringToBytes.length - 3)));
    }

    /* JADX WARN: Removed duplicated region for block: B:48:0x00dc  */
    /* JADX WARN: Removed duplicated region for block: B:79:0x023a  */
    /* JADX WARN: Removed duplicated region for block: B:81:0x0251  */
    @Override // com.hyll.ble.IBleCmd
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct code enable 'Show inconsistent code' option in preferences
    */
    public java.lang.String getCmd(java.lang.String r18, com.hyll.Utils.TreeNode r19) {
        /*
            Method dump skipped, instructions count: 621
            To view this dump change 'Code comments level' option to 'DEBUG'
        */
        throw new UnsupportedOperationException("Method not decompiled: com.hyll.ble.BleKD01.getCmd(java.lang.String, com.hyll.Utils.TreeNode):java.lang.String");
    }

    @Override // com.hyll.ble.IBleCmd
    public boolean onRecvice(String str) {
        this.buf += str;
        while (true) {
            if (this.buf.length() <= 2) {
                break;
            }
            while (this.buf.length() >= 6 && (!this.buf.substring(0, 2).equals("55") || !this.buf.substring(2, 4).equals("AA"))) {
                this.buf = this.buf.substring(2);
            }
            if (this.buf.length() >= 12) {
                this.mlen = (Integer.parseInt(this.buf.substring(8, 12), 16) * 2) + 14;
            }
            if (this.mlen > 0) {
                if (this.buf.length() >= this.mlen) {
                    onMessage();
                    return true;
                }
            }
        }
        return false;
    }

    /* JADX WARN: Removed duplicated region for block: B:103:0x037e  */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct code enable 'Show inconsistent code' option in preferences
    */
    public synchronized void onMessage() {
        /*
            Method dump skipped, instructions count: 1433
            To view this dump change 'Code comments level' option to 'DEBUG'
        */
        throw new UnsupportedOperationException("Method not decompiled: com.hyll.ble.BleKD01.onMessage():void");
    }

    private void sendUpdatePaswd() {
        getkey();
        BluetoothControl.sendCfgDo(getCmdV(Constants.VIA_REPORT_TYPE_SHARE_TO_QQ, "05", _defpaswd + _paswd), 0);
    }

    private void sendGetParams() {
        BluetoothControl.sendCfgDo(getCmd(Constants.VIA_REPORT_TYPE_SHARE_TO_QQ, "36", ""), 0);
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
        if (str.length() < 16) {
            return false;
        }
        if (chkRsp(str)) {
            btMsg.type = str.substring(6, 8);
            btMsg.trsq = str.substring(4, 6);
            btMsg.trcd = str.substring(12, 14);
            btMsg.mode = str.substring(14, 16);
            if (str.length() > 16) {
                btMsg.msg = str.substring(16, str.length() - 2);
            }
            if (btMsg.msg == null) {
                btMsg.msg = "";
            }
            btMsg.rsp = str;
            return true;
        }
        Log.e("lzhBleKd01", "invalid response:" + str);
        return false;
    }

    @Override // com.hyll.ble.IBleCmd
    public void getRssiSettingValue(boolean z, IBleCmd.BleRssiListener bleRssiListener) {
        String cmd;
        this._getrssi = z;
        if (z) {
            this._trssi = 0L;
            this._getlockunlock = true;
            this._rssiListener = bleRssiListener;
            cmd = getCmd(Constants.VIA_REPORT_TYPE_SHARE_TO_QQ, Constants.VIA_REPORT_TYPE_CHAT_AUDIO, "01");
        } else {
            this._rssiListener = null;
            cmd = getCmd(Constants.VIA_REPORT_TYPE_SHARE_TO_QQ, Constants.VIA_REPORT_TYPE_CHAT_AUDIO, "00");
        }
        BluetoothControl.sendCfgDo(cmd, 0);
    }

    @Override // com.hyll.ble.IBleCmd
    public void setRssiSettingValue(int i, int i2) {
        BluetoothControl.sendCfgDo(getCmd(Constants.VIA_REPORT_TYPE_SHARE_TO_QQ, "2B", String.format("%02X%02X", Integer.valueOf(i), Integer.valueOf(i2))), 0);
    }

    public void checkBound() {
        TreeNode treeNodeCurdev = UtilsField.curdev();
        if (treeNodeCurdev != null && treeNodeCurdev.get("auth_end").isEmpty() && treeNodeCurdev.get("rent_end").isEmpty()) {
            UtilsApp.gsBtCtrl().createBond();
        }
    }

    public void rebound() throws IllegalAccessException, NoSuchMethodException, SecurityException, IllegalArgumentException, InvocationTargetException {
        TreeNode treeNodeCurdev = UtilsField.curdev();
        if (treeNodeCurdev != null && treeNodeCurdev.get("auth_end").isEmpty() && treeNodeCurdev.get("rent_end").isEmpty()) {
            BluetoothControl.sendCfgDo(getCmd(Constants.VIA_REPORT_TYPE_SHARE_TO_QQ, Constants.VIA_REPORT_TYPE_CHAT_VIDEO, "01"), 0);
            UtilsApp.gsBtCtrl().reBond();
        }
    }

    public void getConnList() {
        BluetoothControl.sendCfgDo(getCmd(Constants.VIA_REPORT_TYPE_SHARE_TO_QQ, "2A", ""), 0);
    }

    public void getPkeSt() {
        BluetoothControl.sendCfgDo(getCmd(Constants.VIA_REPORT_TYPE_SHARE_TO_QQ, "09", "0000"), 0);
    }
}
