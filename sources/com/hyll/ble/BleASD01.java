package com.hyll.ble;

import android.R;
import android.app.AlertDialog;
import android.content.DialogInterface;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.util.Log;
import android.widget.EditText;
import com.google.android.material.timepicker.TimeModel;
import com.hyll.Activity.MainActivity;
import com.hyll.Cmd.ActionBleSync;
import com.hyll.Cmd.CmdHelper;
import com.hyll.Cmd.CmdRequest;
import com.hyll.Cmd.SendTcpStatus;
import com.hyll.Controller.ConfigActivity;
import com.hyll.Utils.ErrorCode;
import com.hyll.Utils.Hex;
import com.hyll.Utils.Lang;
import com.hyll.Utils.MediaUtil;
import com.hyll.Utils.TreeNode;
import com.hyll.Utils.UtilsApp;
import com.hyll.Utils.UtilsBt;
import com.hyll.Utils.UtilsField;
import com.hyll.Utils.UtilsMsg;
import com.hyll.Utils.UtilsTips;
import com.hyll.ble.IBleCmd;
import com.hyll.export.UtilsDialog;
import com.tencent.connect.common.Constants;
import java.util.Locale;
import java.util.Timer;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;
import org.altbeacon.beacon.logging.LogManager;
import org.altbeacon.beacon.service.RangedBeacon;

/* loaded from: classes2.dex */
public class BleASD01 extends IBleCmd {
    static final int MODE_GET_RAND = 1;
    static final int MODE_SET_RAND = 2;
    static final int MODE_UNKNOWN = 0;
    static final int MODE_VALID = 3;
    static String _cmd = "";
    static int _crckey = 0;
    static String _new_paswd = "";
    static String _paswd = "";
    static int _spaswd = 0;
    static String _trcd = "";
    public static boolean btencode = true;
    static int btmode;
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
    String _lscmd = "";
    int _clrlock = 0;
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

    public String getCmd(String str, String str2, boolean z) {
        return "";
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
        if (treeNodeCurdev == null) {
            return -1;
        }
        String str = treeNodeCurdev.get("ble_paswd");
        _paswd = str;
        if (!str.isEmpty()) {
            return 0;
        }
        String string = UtilsBt.getString("paswd");
        _paswd = string;
        if (!string.isEmpty()) {
            return 0;
        }
        _paswd = "654321";
        return 0;
    }

    @Override // com.hyll.ble.IBleCmd
    public synchronized void sendCmd(CmdRequest cmdRequest) {
        checkThread();
        if (btmode == 3 && BluetoothControl.isConnected()) {
            this._req = cmdRequest;
            String cmd = getCmd(cmdRequest._trcd, cmdRequest._keys);
            if (cmd.equals("1")) {
                UtilsDialog.hideWaiting();
                this._req = null;
                return;
            }
            if (cmd.isEmpty()) {
                TreeNode treeNodeCurdev = UtilsField.curdev();
                if (treeNodeCurdev != null) {
                    if (treeNodeCurdev.get("dtype").startsWith("OF")) {
                        TreeNode treeNode = new TreeNode();
                        UtilsField.setRetCode(treeNode, ErrorCode.EX_BT_NOT_SUPPORT);
                        CmdHelper.sendMessage(cmdRequest._slot, 0, treeNode);
                    } else {
                        if (cmdRequest._hb != null) {
                            cmdRequest._hb.sendEmptyMessage(0);
                        } else {
                            TreeNode treeNode2 = new TreeNode();
                            UtilsField.setRetCode(treeNode2, ErrorCode.EX_BT_CONNECT);
                            CmdHelper.sendMessage(cmdRequest._slot, 0, treeNode2);
                        }
                        this._req = null;
                    }
                }
                return;
            }
            long jCurrentTimeMillis = System.currentTimeMillis();
            this._stime = jCurrentTimeMillis;
            this._thtime = jCurrentTimeMillis + RangedBeacon.DEFAULT_MAX_TRACKING_AGE;
            this._lscmd = cmd;
            BluetoothControl.sendCfgAscii(cmd);
            LogManager.i("send", cmd, new Object[0]);
            return;
        }
        if (cmdRequest._hb != null) {
            cmdRequest._hb.sendEmptyMessage(0);
        }
        this._req = null;
    }

    public String cmdValid(String str) {
        return getCmd("FF", str, btencode);
    }

    @Override // com.hyll.ble.IBleCmd
    public void sendValid() {
        if (btmode >= 3 || !BluetoothControl.isConnected()) {
            return;
        }
        BluetoothControl.sendCfgAscii("*HQ,S2,hand#");
    }

    String cmdSetPaswd(String str) {
        return getCmd("07", str, btencode);
    }

    void sendSetPaswd() {
        BluetoothControl.sendCfgAscii(cmdValid("654321"));
        SystemClock.sleep(300L);
        BluetoothControl.sendCfgAscii(cmdSetPaswd(_paswd));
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
        this.buf += Hex.hexStringToString(str);
        LogManager.i("send", Hex.hexStringToString(str), new Object[0]);
        while (this.buf.length() > 3) {
            if (this.buf.startsWith("*HQ")) {
                int iIndexOf = this.buf.indexOf("#");
                if (iIndexOf > 0) {
                    this.mlen = iIndexOf + 1;
                } else {
                    if (!this.buf.startsWith("*HQ,RS")) {
                        return true;
                    }
                    if (this.buf.length() >= 18) {
                        this.mlen = 18;
                    }
                }
            } else {
                this.buf = this.buf.substring(1);
            }
            if (this.mlen > 0) {
                if (this.buf.length() < this.mlen) {
                    return false;
                }
                onMessage();
                return true;
            }
        }
        return false;
    }

    public void parserStatus(IBleCmd.BtMsg btMsg) {
        TreeNode treeNodeCurdev = UtilsField.curdev();
        TreeNode treeNode = new TreeNode();
        Hex.hex2char(btMsg.msg);
        if (treeNodeCurdev == null || btMsg.msg.length() < 8) {
            return;
        }
        treeNode.copy(treeNodeCurdev.node("lloc"));
        int i = 1;
        String str = btMsg.msg.substring(0, 1) + btMsg.msg.substring(5, 6);
        treeNode.set("eng", "0");
        treeNode.set("acc", "0");
        if (str.equals("9D")) {
            treeNode.set("lockst", "0");
        } else if (str.equals("D7")) {
            treeNode.set("eng", "1");
            treeNode.set("acc", "1");
            i = 5;
        } else if (str.equals("BB")) {
            treeNode.set("eng", "1");
            treeNode.set("acc", "1");
            i = 3;
        } else {
            treeNode.set("lockst", "1");
            i = 2;
        }
        treeNode.set("carst", i + "");
        treeNode.set("tid", UtilsField.tid());
        SendTcpStatus.onStatusBt(treeNode);
    }

    public void sendGetPaswd() {
        ConfigActivity.topActivity().runOnUiThread(new Runnable() { // from class: com.hyll.ble.BleASD01.1
            @Override // java.lang.Runnable
            public void run() {
                final EditText editText = new EditText(MainActivity._mainAct);
                editText.setInputType(TreeNode.stringValue);
                AlertDialog.Builder builder = new AlertDialog.Builder(MainActivity._mainAct);
                builder.setTitle(Lang.get("lang.ble.conn.setmsg")).setIcon(R.drawable.ic_dialog_info).setView(editText).setNegativeButton(Lang.get("lang.common.keys.cancel"), new DialogInterface.OnClickListener() { // from class: com.hyll.ble.BleASD01.1.1
                    @Override // android.content.DialogInterface.OnClickListener
                    public void onClick(DialogInterface dialogInterface, int i) {
                        UtilsField.curdev();
                        BleASD01.this._clrlock = 0;
                    }
                });
                builder.setPositiveButton(Lang.get("lang.common.keys.ok"), new DialogInterface.OnClickListener() { // from class: com.hyll.ble.BleASD01.1.2
                    @Override // android.content.DialogInterface.OnClickListener
                    public void onClick(DialogInterface dialogInterface, int i) {
                        String string = editText.getText().toString();
                        if (string.length() < 6) {
                            UtilsDialog.showAlert("lang.ble.alert.paswd_les6", (Handler) null);
                        } else {
                            UtilsField.curdev().set("ble_paswd", string);
                            UtilsBt.setString("paswd", string);
                            UtilsField.saveDevs();
                            UtilsBt.setString(UtilsField.tid() + "_bp", string);
                            BleASD01._paswd = string;
                        }
                        BleASD01.this._clrlock = 0;
                    }
                });
                builder.show();
            }
        });
    }

    public void onMessage() {
        String str = "0";
        IBleCmd.BtMsg btMsg = new IBleCmd.BtMsg();
        TreeNode treeNode = new TreeNode();
        CmdRequest cmdRequest = this._req;
        TreeNode treeNodeCurdev = UtilsField.curdev();
        if (!getResponse(btMsg) || btMsg.trcd == null || btMsg.type == null) {
            return;
        }
        if (btMsg.trcd.equals("RR")) {
            if (btmode != 3) {
                getkey();
                if (btMsg.msg.length() == 6 && _paswd.length() == 6) {
                    String str2 = "*HQR";
                    for (int i = 0; i < 6; i++) {
                        char cCharAt = btMsg.msg.charAt(i);
                        str2 = str2 + String.format(Locale.getDefault(), TimeModel.ZERO_LEADING_NUMBER_FORMAT, Integer.valueOf(((char) ((cCharAt >= 'A' ? (cCharAt - 'A') + 10 : cCharAt - '0') + ((_paswd.charAt(5 - i) - '0') * 2))) & 255));
                    }
                    BluetoothControl.sendCfgAscii(str2 + "#");
                    return;
                }
                if (this._clrlock == 0) {
                    this._clrlock = 1;
                    sendGetPaswd();
                    return;
                }
                return;
            }
            return;
        }
        if (btMsg.type.equals("V1")) {
            parserStatus(btMsg);
            return;
        }
        if (btMsg.trcd.equals("RP")) {
            if (btMsg.msg.equalsIgnoreCase("OK")) {
                btmode = 3;
                UtilsField.setBtOnline(UtilsField.tid(), true);
                return;
            } else {
                if (btMsg.msg.equalsIgnoreCase("ERR") && this._clrlock == 0) {
                    this._clrlock = 1;
                    sendGetPaswd();
                    return;
                }
                return;
            }
        }
        if (btMsg.type.equals("S2")) {
            if (cmdRequest != null) {
                try {
                    UtilsField.setRetCode(treeNode, ErrorCode.SUCCESS);
                    MediaUtil.onCommand(cmdRequest._trcd);
                    ActionBleSync.addResponse(cmdRequest._trcd);
                    CmdHelper.sendMessage(cmdRequest._slot, 0, treeNode);
                    this._req = null;
                } catch (NullPointerException unused) {
                }
                UtilsDialog.hideWaiting();
                return;
            }
            return;
        }
        if (btMsg.type.equals("SB")) {
            if (cmdRequest == null || !cmdRequest._trcd.equals("303461")) {
                return;
            }
            treeNode.set("req_rsp", "1");
            UtilsField.setRetCode(treeNode, ErrorCode.SUCCESS);
            CmdHelper.sendMessage(cmdRequest._slot, 0, treeNode);
            ActionBleSync.addResponse(cmdRequest._trcd, btMsg.msg);
            this._req = null;
            return;
        }
        if (btMsg.type.equals("RS")) {
            String[] strArrSplit = btMsg.msg.split(",");
            if (strArrSplit.length >= 4) {
                try {
                    UtilsApp.gsIbeacon().setHostRssi(Integer.parseInt(strArrSplit[0]));
                    this._req = null;
                    treeNode.set("body.btpke", strArrSplit[1].substring(1).equals("0") ? "0" : "1");
                    treeNode.set("body.rssi_unlock", Integer.parseInt(strArrSplit[2]) + "");
                    treeNode.set("body.rssi_lock", Integer.parseInt(strArrSplit[3].substring(1)) + "");
                    if (treeNodeCurdev != null) {
                        if (!strArrSplit[1].substring(1).equals("0")) {
                            str = "1";
                        }
                        treeNodeCurdev.set("btpke", str);
                        treeNodeCurdev.set("rssi", Integer.parseInt(strArrSplit[0]));
                        treeNodeCurdev.set("rssi_get", Integer.parseInt(strArrSplit[0]));
                        treeNodeCurdev.set("rssi_unlock", Integer.parseInt(strArrSplit[2]));
                        treeNodeCurdev.set("rssi_lock", Integer.parseInt(strArrSplit[3].substring(1)));
                    }
                } catch (Exception unused2) {
                }
            }
            if (cmdRequest != null) {
                if (cmdRequest._trcd.equals("303461")) {
                    treeNode.set("req_rsp", "1");
                    UtilsField.setRetCode(treeNode, ErrorCode.SUCCESS);
                    CmdHelper.sendMessage(cmdRequest._slot, 0, treeNode);
                    ActionBleSync.addResponse(cmdRequest._trcd, btMsg.msg);
                    this._req = null;
                    return;
                }
                if (cmdRequest._trcd.equals("303463")) {
                    UtilsDialog.hideWaiting();
                    this._req = null;
                    return;
                }
                return;
            }
            return;
        }
        if (!btMsg.type.equals("V6") || cmdRequest == null) {
            return;
        }
        if (btMsg.msg.startsWith("mm0")) {
            UtilsField.setRetCode(treeNode, ErrorCode.SUCCESS);
            CmdHelper.sendMessage(cmdRequest._slot, 0, treeNode);
            ActionBleSync.addResponse(cmdRequest._trcd, btMsg.msg);
            this._req = null;
            if (treeNodeCurdev != null) {
                String str3 = _new_paswd;
                _paswd = str3;
                treeNodeCurdev.set("ble_paswd", str3);
                UtilsBt.setString("paswd", _new_paswd);
                UtilsField.saveDevs();
                return;
            }
            return;
        }
        UtilsField.setRetCode(treeNode, "EC0142");
        CmdHelper.sendMessage(cmdRequest._slot, 0, treeNode);
        ActionBleSync.addResponse(cmdRequest._trcd, btMsg.msg);
        this._req = null;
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
        if (str.endsWith("#")) {
            str = str.substring(0, str.length() - 1);
        }
        if (chkRsp(str)) {
            if (str.startsWith("*HQR,")) {
                btMsg.type = "RP";
                btMsg.trcd = "RP";
                btMsg.msg = str.substring(5);
            } else if (str.startsWith("*HQR")) {
                btMsg.trcd = "RR";
                btMsg.msg = str.substring(4);
                btMsg.type = "RR";
            } else if (str.startsWith("*HQ,S2")) {
                String[] strArrSplit = str.split(",");
                btMsg.msg = strArrSplit[3];
                String str2 = strArrSplit[1];
                btMsg.type = str2;
                btMsg.trcd = str2;
            } else {
                if (str.startsWith("*HQ,V1")) {
                    String[] strArrSplit2 = str.split(",");
                    btMsg.msg = strArrSplit2[2];
                    String str3 = strArrSplit2[1];
                    btMsg.type = str3;
                    btMsg.trcd = str3;
                    return true;
                }
                if (str.startsWith("*HQ,V6")) {
                    String[] strArrSplit3 = str.split(",");
                    btMsg.msg = strArrSplit3[2];
                    String str4 = strArrSplit3[1];
                    btMsg.type = str4;
                    btMsg.trcd = str4;
                    return true;
                }
                if (str.startsWith("*HQ,RS")) {
                    String[] strArrSplit4 = str.split(",");
                    btMsg.msg = str.substring(7);
                    String str5 = strArrSplit4[1];
                    btMsg.type = str5;
                    btMsg.trcd = str5;
                    return true;
                }
                if (str.startsWith("*HQ,SB")) {
                    String[] strArrSplit5 = str.split(",");
                    btMsg.msg = strArrSplit5[2];
                    String str6 = strArrSplit5[1];
                    btMsg.type = str6;
                    btMsg.trcd = str6;
                } else {
                    Log.e("lzhADS01", "invalid response:" + str);
                    return false;
                }
            }
        }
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
    public synchronized void checkThread() {
        runThread();
    }

    public void runThread() {
        this._validseq++;
        this._stimer = System.currentTimeMillis();
        if (BluetoothControl.isConnected()) {
            if (btmode < 3 && this._validseq % 6 == 0) {
                sendValid();
            }
            if (this._validseq % 2 == 0) {
                BluetoothControl.onReadRemoteRssi();
            }
            int i = this._validseq % 12;
        }
        try {
            if (this._req != null) {
                if (this._stimer - this._stime > 600 && !this._lscmd.isEmpty()) {
                    this._lscmd = "";
                }
                long j = this._stimer;
                if (j > this._thtime) {
                    if (this._req._hb != null) {
                        this._req._hb.sendEmptyMessage(0);
                    } else {
                        UtilsMsg.response(this._req._slot, this._req._mode, ErrorCode.EX_BT_SYNC_KEY);
                    }
                    this._req = null;
                    return;
                }
                if (j > this._req._expire - 3) {
                    UtilsDialog.hideWaiting();
                    UtilsMsg.response(this._req._slot, this._req._mode, ErrorCode.EX_BT_READ_TIMEOUT);
                    this._req = null;
                }
            }
        } catch (Exception unused) {
            UtilsDialog.hideWaiting();
        }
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
        UtilsField.curdev();
        String str2 = "*HQ,RS,15,cx#";
        if (str.equals("303130")) {
            str2 = "*HQ,S2,15,tr#";
        } else if (str.equals("303101")) {
            str2 = "*HQ,S2,15,xc#";
        } else if (str.equals("303125")) {
            str2 = "*HQ,S2,15,xh#";
        } else if (str.equals("303103")) {
            str2 = "*HQ,S2,15,xx#";
        } else if (str.equals("303110")) {
            str2 = "*HQ,S2,15,GS#";
        } else if (str.equals("303115")) {
            str2 = "*HQ,S2,15,KS#";
        } else if (str.equals("303111")) {
            str2 = "*HQ,S2,15,gl#";
        } else if (str.equals("303116")) {
            str2 = "*HQ,S2,15,kl#";
        } else if (str.equals("303102")) {
            str2 = "*HQ,S2,15,xl#";
        } else if (str.equals("303131")) {
            str2 = "*HQ,S2,15,tl#";
        } else if (str.equals("303330")) {
            if (!_paswd.equals(treeNode.get("paswd"))) {
                TreeNode treeNode2 = new TreeNode();
                UtilsField.setRetCode(treeNode2, "EC0140");
                CmdHelper.sendMessage(this._req._slot, 0, treeNode2);
                return "-";
            }
            String str3 = treeNode.get("new_pwd");
            _new_paswd = str3;
            if (str3.length() != 6) {
                TreeNode treeNode3 = new TreeNode();
                UtilsField.setRetCode(treeNode3, "EC0141");
                CmdHelper.sendMessage(this._req._slot, 0, treeNode3);
                return "-";
            }
            str2 = "*HQM" + String.format("%s%s#", _paswd, _new_paswd);
        } else if (str.equals("303457")) {
            UtilsApp.gsBtCtrl();
            if (BluetoothControl.isBound(UtilsField.tid())) {
                str2 = "";
            } else {
                new Handler(Looper.getMainLooper()).postDelayed(new Runnable() { // from class: com.hyll.ble.BleASD01.2
                    @Override // java.lang.Runnable
                    public void run() {
                        try {
                            UtilsApp.gsBtCtrl().createBond();
                        } catch (RuntimeException unused) {
                        }
                    }
                }, 500L);
                str2 = "*HQ,SA,15,aa#";
            }
            UtilsDialog.hideWaiting();
        } else if (!str.equals("303463")) {
            if (str.equals("303461")) {
                if (treeNode.get("operator").equals("1")) {
                    if (treeNode.get("rssi_get").isEmpty()) {
                        UtilsDialog.hideWaiting();
                        UtilsTips.showTips("请先查询当前位置信号强度!");
                        return "1";
                    }
                    str2 = String.format(Locale.getDefault(), "*HQ,SB,P%d,%d,S%d#", Integer.valueOf(treeNode.getInt("btpke")), Integer.valueOf(treeNode.getInt("rssi_get")), Integer.valueOf(treeNode.getInt("rssi_lock")));
                }
            } else {
                if (!str.equals("303132")) {
                    str.equals("303133");
                }
                str2 = "";
            }
        }
        if (!str2.isEmpty()) {
            ActionBleSync.addCtrl(this._req);
        }
        return str2;
    }
}
