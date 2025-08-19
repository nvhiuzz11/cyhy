package com.hyll.ble;

import android.os.Handler;
import android.os.Looper;
import com.hyll.Cmd.CmdHelper;
import com.hyll.Cmd.CmdRequest;
import com.hyll.Cmd.SendTcpStatus;
import com.hyll.Data.DataHelper;
import com.hyll.Utils.ErrorCode;
import com.hyll.Utils.Hex;
import com.hyll.Utils.MediaUtil;
import com.hyll.Utils.TreeNode;
import com.hyll.Utils.UtilsField;
import com.hyll.Utils.UtilsMsg;
import com.hyll.ble.IBleCmd;
import com.hyll.export.UtilsDialog;
import com.tencent.connect.common.Constants;

/* loaded from: classes2.dex */
public class BleHboxKL extends IBleHBox {
    private String _lastst = "";
    String _setpaswd;
    private long _stimer;

    @Override // com.hyll.ble.IBleHBox
    public int blePKELock() {
        return 0;
    }

    @Override // com.hyll.ble.IBleHBox
    public int blePKEUnLock() {
        return 0;
    }

    public boolean chkRsp(String str) {
        return true;
    }

    @Override // com.hyll.ble.IBleHBox
    public String getBaud() {
        return "32";
    }

    @Override // com.hyll.ble.IBleHBox
    public void setConnect(boolean z) {
    }

    public BleHboxKL() {
        this._baud = "32";
    }

    @Override // com.hyll.ble.IBleHBox
    public synchronized int sendCmd(CmdRequest cmdRequest) {
        if (this._req != null) {
            TreeNode treeNode = new TreeNode();
            MediaUtil.onError("TE2081");
            UtilsField.setRetCode(treeNode, "TE2081");
            CmdHelper.sendMessage(cmdRequest._slot, 0, treeNode);
            return -1;
        }
        this._req = cmdRequest;
        cmdRequest._seq = "";
        String cmd = getCmd(cmdRequest._trcd, cmdRequest._keys);
        this._stime = System.currentTimeMillis();
        this._thtime = this._stime + 12000;
        return cmd.isEmpty() ? -1 : 0;
    }

    @Override // com.hyll.ble.IBleHBox
    public boolean onDataRecvice(String str) {
        this.buf += str;
        while (true) {
            if (this.buf.length() >= 4) {
                if (this.buf.substring(0, 2).equals("21") || this.buf.substring(0, 2).equals(Constants.VIA_REPORT_TYPE_DATALINE) || this.buf.substring(0, 2).equals(Constants.VIA_REPORT_TYPE_SHARE_TO_TROOPBAR)) {
                    this.mlen = Integer.parseInt(this.buf.substring(2, 4), 16) + 8;
                    if (this.mlen > 24) {
                        this.mlen = 0;
                        break;
                    }
                } else {
                    this.buf = this.buf.substring(2);
                }
                if (this.mlen > 0) {
                    if (this.buf.length() < this.mlen) {
                        break;
                    }
                    onMessage();
                }
            } else {
                break;
            }
        }
        return false;
    }

    public void parserStatus(IBleCmd.BtMsg btMsg) {
        TreeNode treeNodeCurdev = UtilsField.curdev();
        TreeNode treeNode = new TreeNode();
        TreeNode treeNode2 = new TreeNode();
        char[] cArrHex2char = Hex.hex2char(btMsg.msg);
        if (treeNodeCurdev == null || btMsg.msg.length() < 2) {
            return;
        }
        treeNode2.copy(treeNodeCurdev.node("lloc"));
        if (btMsg.trcd.equals("21")) {
            if ((cArrHex2char[0] & 4) > 0) {
                treeNode2.set("eng", "1");
                treeNode2.set("acc", "1");
                if (this._req != null && this._req._trcd.equals("303120")) {
                    treeNode.clear();
                    UtilsField.setRetCode(treeNode, ErrorCode.SUCCESS);
                    CmdHelper.sendMessage(this._req._slot, 0, treeNode);
                    MediaUtil.onCommand(this._req._trcd);
                    this._req = null;
                    UtilsDialog.hideWaiting();
                }
            } else {
                treeNode2.set("eng", "0");
                treeNode2.set("acc", "0");
                if (this._req != null && this._req._trcd.equals("303125")) {
                    treeNode.clear();
                    UtilsField.setRetCode(treeNode, ErrorCode.SUCCESS);
                    CmdHelper.sendMessage(this._req._slot, 0, treeNode);
                    MediaUtil.onCommand(this._req._trcd);
                    this._req = null;
                    UtilsDialog.hideWaiting();
                }
            }
            treeNode2.set("dor_rb", (cArrHex2char[0] & 16) > 0 ? "1" : "0");
            treeNode2.set("dor_lb", (cArrHex2char[0] & ' ') > 0 ? "1" : "0");
            treeNode2.set("dor_rf", (cArrHex2char[0] & '@') > 0 ? "1" : "0");
            treeNode2.set("dor_lf", (cArrHex2char[0] & 128) > 0 ? "1" : "0");
            treeNode2.set("brk_fot", (cArrHex2char[0] & '\b') > 0 ? "1" : "0");
            treeNode2.set("brk_han", (cArrHex2char[1] & '\b') > 0 ? "1" : "0");
            char c = cArrHex2char[1];
            if ((c & 2) > 0 || (c & '@') > 0) {
                treeNode2.set("lockst", "1");
                if (this._req != null && this._req._trcd.equals("303110")) {
                    treeNode.clear();
                    UtilsField.setRetCode(treeNode, ErrorCode.SUCCESS);
                    CmdHelper.sendMessage(this._req._slot, 0, treeNode);
                    MediaUtil.onCommand(this._req._trcd);
                    this._req = null;
                    UtilsDialog.hideWaiting();
                }
            } else {
                treeNode2.set("lockst", "0");
                if (this._req != null && this._req._trcd.equals("303115")) {
                    treeNode.clear();
                    UtilsField.setRetCode(treeNode, ErrorCode.SUCCESS);
                    CmdHelper.sendMessage(this._req._slot, 0, treeNode);
                    MediaUtil.onCommand(this._req._trcd);
                    this._req = null;
                    UtilsDialog.hideWaiting();
                }
            }
            if ((cArrHex2char[1] & ' ') > 0) {
                if (this._req != null && this._req._trcd.equals("303130")) {
                    treeNode.clear();
                    UtilsField.setRetCode(treeNode, ErrorCode.SUCCESS);
                    CmdHelper.sendMessage(this._req._slot, 0, treeNode);
                    MediaUtil.onCommand(this._req._trcd);
                    this._req = null;
                    UtilsDialog.hideWaiting();
                }
                treeNode2.set("trunk", "1");
            } else {
                if (this._req != null && this._req._trcd.equals("303131")) {
                    treeNode.clear();
                    UtilsField.setRetCode(treeNode, ErrorCode.SUCCESS);
                    CmdHelper.sendMessage(this._req._slot, 0, treeNode);
                    MediaUtil.onCommand(this._req._trcd);
                    this._req = null;
                    UtilsDialog.hideWaiting();
                }
                treeNode2.set("trunk", "0");
            }
            treeNode2.set("dor_frn", (cArrHex2char[0] & 16) <= 0 ? "0" : "1");
            SendTcpStatus.onStatusBt(treeNode2);
            return;
        }
        if (btMsg.trcd.equals(Constants.VIA_REPORT_TYPE_DATALINE)) {
            if (btMsg.msg.length() == 16) {
                TreeNode treeNodeNode = treeNodeCurdev.node("lloc");
                treeNodeNode.set("volt", Integer.parseInt(btMsg.msg.substring(6, 8), 16) + "");
                treeNodeNode.set("fmvolt", UtilsField.getStVoltStr(treeNodeCurdev));
                UtilsField.sendUpdate(0, null);
                return;
            }
            return;
        }
        if (btMsg.trcd.equals(Constants.VIA_REPORT_TYPE_SHARE_TO_TROOPBAR)) {
            TreeNode treeNodeNode2 = treeNodeCurdev.node("lloc");
            treeNodeNode2.set("temp", ((((Integer.parseInt(btMsg.msg.substring(0, 2), 16) * 256) + Integer.parseInt(btMsg.msg.substring(2, 4), 16)) - 1000) / 10) + "");
            treeNodeNode2.set("fmtmp", UtilsField.getStTempStr(treeNodeCurdev));
            UtilsField.sendUpdate(0, null);
        }
    }

    public void onMessage() {
        IBleCmd.BtMsg btMsg = new IBleCmd.BtMsg();
        CmdRequest cmdRequest = this._req;
        if (!getResponse(btMsg) || btMsg.trcd == null || btMsg.type == null) {
            return;
        }
        if (btMsg.type.equals("21")) {
            parserStatus(btMsg);
        } else if (btMsg.type.equals(Constants.VIA_REPORT_TYPE_DATALINE)) {
            parserStatus(btMsg);
        } else if (btMsg.type.equals(Constants.VIA_REPORT_TYPE_SHARE_TO_TROOPBAR)) {
            parserStatus(btMsg);
        }
    }

    public boolean getResponse(IBleCmd.BtMsg btMsg) {
        if (this.buf.length() < this.mlen) {
            return false;
        }
        String strSubstring = this.buf.substring(0, this.mlen);
        this.buf = this.buf.substring(this.mlen);
        this.mlen = 0;
        return parseMsg(strSubstring, btMsg);
    }

    public boolean parseMsg(String str, IBleCmd.BtMsg btMsg) {
        if (str.length() < 10 || !chkRsp(str)) {
            return false;
        }
        try {
            btMsg.pack = str;
            btMsg.type = str.substring(0, 2);
            btMsg.trsq = str.substring(2, 4);
            btMsg.trcd = btMsg.type;
            btMsg.msg = str.substring(4);
            return true;
        } catch (NumberFormatException e) {
            e.printStackTrace();
            return true;
        } catch (StringIndexOutOfBoundsException e2) {
            e2.printStackTrace();
            return true;
        }
    }

    @Override // com.hyll.ble.IBleHBox
    public void onTimer() {
        this._stimer = System.currentTimeMillis();
        String str = this._lscmd;
        try {
            if (this._req != null) {
                if (this._stimer - this._stime > 900 && !this._lscmd.isEmpty()) {
                    this._lscmd = "";
                    BluetoothControl.sendCfg(str);
                }
                if (this._stimer > this._thtime) {
                    UtilsDialog.hideWaiting();
                    UtilsMsg.response(this._req._slot, this._req._mode, ErrorCode.EX_BT_READ_TIMEOUT);
                    this._req = null;
                } else if (this._stimer > this._req._expire - 12) {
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

    public int sendLock(String str, final String str2, final String str3, float f, float f2) {
        int i = DataHelper.getcfgInt("config.devcfg.key_powdey", 0);
        if (i == 0) {
            i = 1;
        }
        BluetoothControl.sendCtrl(str);
        new Handler(Looper.getMainLooper()).postDelayed(new Runnable() { // from class: com.hyll.ble.BleHboxKL.1
            @Override // java.lang.Runnable
            public void run() {
                BluetoothControl.sendCtrl(str3);
            }
        }, i * 100);
        new Handler(Looper.getMainLooper()).postDelayed(new Runnable() { // from class: com.hyll.ble.BleHboxKL.2
            @Override // java.lang.Runnable
            public void run() {
                BluetoothControl.sendCtrl(str2);
                UtilsDialog.hideWaiting();
            }
        }, (int) ((f * 1000.0f) + r9 + 500.0f));
        return 0;
    }

    public int sendOne(String str, final String str2, final String str3, float f, float f2) {
        int i = DataHelper.getcfgInt("config.devcfg.key_powdey", 0);
        if (i == 0) {
            i = 1;
        }
        BluetoothControl.sendCtrl(str);
        new Handler(Looper.getMainLooper()).postDelayed(new Runnable() { // from class: com.hyll.ble.BleHboxKL.3
            @Override // java.lang.Runnable
            public void run() {
                BluetoothControl.sendCtrl(str3);
                String str4 = str2;
                if (str4 == null || str4.isEmpty()) {
                    return;
                }
                UtilsDialog.hideWaiting();
            }
        }, i * 100);
        if (str2 != null && !str2.isEmpty()) {
            new Handler(Looper.getMainLooper()).postDelayed(new Runnable() { // from class: com.hyll.ble.BleHboxKL.4
                @Override // java.lang.Runnable
                public void run() {
                    BluetoothControl.sendCtrl(str2);
                    UtilsDialog.hideWaiting();
                }
            }, (int) ((r9 * 2) + (f * 1000.0f) + 300.0f));
        }
        return 0;
    }

    public int sendTwo(String str, final String str2, final String str3, float f, float f2) {
        int i = DataHelper.getcfgInt("config.devcfg.key_powdey", 0);
        if (i == 0) {
            i = 1;
        }
        BluetoothControl.sendCtrl(str);
        new Handler(Looper.getMainLooper()).postDelayed(new Runnable() { // from class: com.hyll.ble.BleHboxKL.5
            @Override // java.lang.Runnable
            public void run() {
                BluetoothControl.sendCtrl(str3);
            }
        }, i * 100);
        float f3 = (f + f2) * 1000.0f;
        new Handler(Looper.getMainLooper()).postDelayed(new Runnable() { // from class: com.hyll.ble.BleHboxKL.6
            @Override // java.lang.Runnable
            public void run() {
                BluetoothControl.sendCtrl(str3);
                String str4 = str2;
                if (str4 == null || str4.isEmpty()) {
                    return;
                }
                UtilsDialog.hideWaiting();
            }
        }, (int) (r0 + f3));
        if (str2 != null && !str2.isEmpty()) {
            new Handler(Looper.getMainLooper()).postDelayed(new Runnable() { // from class: com.hyll.ble.BleHboxKL.7
                @Override // java.lang.Runnable
                public void run() {
                    BluetoothControl.sendCtrl(str2);
                    UtilsDialog.hideWaiting();
                }
            }, (int) (f3 + (r0 * 2) + 300.0f));
        }
        return 0;
    }

    public void setValid() {
        if (DataHelper.getcfgInt("config.setting.blediscon", 0) > 0) {
            BluetoothControl.sendCtrl("EEC901F101000004B0");
        } else {
            BluetoothControl.sendCtrl("EEC901F30000000000");
        }
    }

    public int send(String str, String str2, String str3, int i) {
        int i2 = DataHelper.getcfgInt("config.devcfg." + str3, 0);
        float f = DataHelper.getcfgInt("config.devcfg.303000", 0);
        if (i2 >= 0.001d) {
            i = i2;
        }
        float f2 = f / 10.0f;
        if (f2 < 0.001d) {
            f2 = 0.3f;
        }
        float f3 = f2;
        if (i > 128) {
            int i3 = i - 128;
            return sendTwo(str, "", String.format("E7%s00%04X", str2, Integer.valueOf(i3)), i3 / 10.0f, f3);
        }
        String str4 = String.format("E7%s00%04X", str2, Integer.valueOf(i));
        float f4 = i / 10.0f;
        if (str3.equals("key_303110")) {
            return sendLock(str, "E7F1000000", str4, f4, f3);
        }
        return sendOne(str, "", str4, f4, f3);
    }

    public int send(String str, String str2, String str3, String str4, int i) {
        int i2 = DataHelper.getcfgInt("config.devcfg." + str4, 0);
        float f = DataHelper.getcfgInt("config.devcfg.303000", 0);
        if (i2 >= 0.001d) {
            i = i2;
        }
        float f2 = f / 10.0f;
        if (f2 < 0.001d) {
            f2 = 0.3f;
        }
        float f3 = f2;
        if (i > 128) {
            int i3 = i - 128;
            return sendTwo(str, str2, String.format("E7%s00%04X", str3, Integer.valueOf(i3)), i3 / 10.0f, f3);
        }
        String str5 = String.format("E7%s00%04X", str3, Integer.valueOf(i));
        float f4 = i / 10.0f;
        if (str4.equals("key_303110")) {
            return sendLock(str, "E7F1000000", str5, f4, f3);
        }
        return sendOne(str, str2, str5, f4, f3);
    }

    public String getCmd(String str, TreeNode treeNode) {
        UtilsField.curdev();
        if (str.equals("303130")) {
            if (this._lastst.length() != 14 || this._lastst.substring(0, 2).equals("01")) {
                send("E7F1010000", "F2", "key_303130", 80);
            } else {
                send("E7F1010000", "E7F1000000", "F2", "key_303130", 80);
            }
            return "";
        }
        if (str.equals("303110") || str.equals("303112") || str.equals("303113")) {
            if (DataHelper.getcfg("config.setting.rev1", "0").equals("1")) {
                send("E7F1010000", "F4", "key_303132", 80);
            } else {
                send("E7F1010000", "F4", "key_303110", 5);
            }
            return "";
        }
        if (str.equals("303115") || str.equals("303117") || str.equals("303118")) {
            if (str.equals("303117")) {
                BLESend._tmunlock = System.currentTimeMillis();
                send("E7F1010000", "F5", "key_303115", 5);
            } else {
                send("E7F1010000", "F5", "key_303115", 5);
            }
            return "";
        }
        if (str.equals("303132")) {
            send("E7F1010000", "F4", "key_303132", 80);
            return "";
        }
        if (str.equals("303133")) {
            send("E7F1010000", "F5", "key_303133", 80);
            return "";
        }
        if (str.equals("303409")) {
            BluetoothControl.sendCtrl("E7F1010000");
            new Handler(Looper.getMainLooper()).postDelayed(new Runnable() { // from class: com.hyll.ble.BleHboxKL.8
                @Override // java.lang.Runnable
                public void run() {
                    BluetoothControl.sendCtrl(String.format("E7%s00%04X", "F5", 12));
                }
            }, 50L);
            new Handler(Looper.getMainLooper()).postDelayed(new Runnable() { // from class: com.hyll.ble.BleHboxKL.9
                @Override // java.lang.Runnable
                public void run() {
                    BluetoothControl.sendCtrl(String.format("E7%s00%04X", "F4", 12));
                }
            }, 30L);
            UtilsDialog.hideWaiting();
            if (this._req != null) {
                TreeNode treeNode2 = new TreeNode();
                treeNode2.clear();
                UtilsField.setRetCode(treeNode2, ErrorCode.SUCCESS);
                CmdHelper.sendMessage(this._req._slot, 0, treeNode2);
            }
        }
        return "";
    }
}
