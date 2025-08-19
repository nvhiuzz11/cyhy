package com.hyll.ble;

import android.os.Handler;
import android.os.Looper;
import com.hyll.Cmd.ActionBleSync;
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
import org.altbeacon.beacon.logging.LogManager;

/* loaded from: classes2.dex */
public class BleHboxAW extends IBleHBox {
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

    public BleHboxAW() {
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
        CmdRequest cmdRequest = this._req;
        if (treeNodeCurdev == null || btMsg.msg.length() < 2) {
            return;
        }
        treeNode2.copy(treeNodeCurdev.node("lloc"));
        if (btMsg.trcd.equals("21")) {
            if ((cArrHex2char[0] & 4) > 0) {
                treeNode2.set("eng", "1");
                treeNode2.set("acc", "1");
                if (cmdRequest != null && cmdRequest._trcd.equals("303120")) {
                    treeNode.clear();
                    UtilsField.setRetCode(treeNode, ErrorCode.SUCCESS);
                    CmdHelper.sendMessage(cmdRequest._slot, 0, treeNode);
                    MediaUtil.onCommand(cmdRequest._trcd);
                    this._req = null;
                    UtilsDialog.hideWaiting();
                    ActionBleSync.addStatus(cmdRequest._trcd);
                }
            } else {
                treeNode2.set("eng", "0");
                treeNode2.set("acc", "0");
                if (cmdRequest != null && cmdRequest._trcd.equals("303125")) {
                    treeNode.clear();
                    UtilsField.setRetCode(treeNode, ErrorCode.SUCCESS);
                    CmdHelper.sendMessage(cmdRequest._slot, 0, treeNode);
                    MediaUtil.onCommand(cmdRequest._trcd);
                    this._req = null;
                    UtilsDialog.hideWaiting();
                    ActionBleSync.addStatus(cmdRequest._trcd);
                }
            }
            treeNode2.set("dor_rb", (cArrHex2char[0] & 16) > 0 ? "1" : "0");
            treeNode2.set("dor_lb", (cArrHex2char[0] & ' ') > 0 ? "1" : "0");
            treeNode2.set("dor_rf", (cArrHex2char[0] & '@') > 0 ? "1" : "0");
            treeNode2.set("dor_lf", (cArrHex2char[0] & 128) > 0 ? "1" : "0");
            treeNode2.set("wnd_rb", "0");
            treeNode2.set("wnd_lb", "0");
            treeNode2.set("wnd_rf", "0");
            treeNode2.set("wnd_lf", "0");
            treeNode2.set("brk_fot", (cArrHex2char[0] & '\b') > 0 ? "1" : "0");
            treeNode2.set("brk_han", (cArrHex2char[1] & '\b') > 0 ? "1" : "0");
            char c = cArrHex2char[1];
            if ((c & 2) > 0 || (c & '@') > 0) {
                treeNode2.set("lockst", "1");
                if (cmdRequest != null && cmdRequest._trcd.equals("303110")) {
                    treeNode.clear();
                    UtilsField.setRetCode(treeNode, ErrorCode.SUCCESS);
                    CmdHelper.sendMessage(cmdRequest._slot, 0, treeNode);
                    MediaUtil.onCommand(cmdRequest._trcd);
                    this._req = null;
                    UtilsDialog.hideWaiting();
                    ActionBleSync.addStatus(cmdRequest._trcd);
                }
            } else {
                treeNode2.set("lockst", "0");
                if (cmdRequest != null && cmdRequest._trcd.equals("303115")) {
                    treeNode.clear();
                    UtilsField.setRetCode(treeNode, ErrorCode.SUCCESS);
                    CmdHelper.sendMessage(cmdRequest._slot, 0, treeNode);
                    MediaUtil.onCommand(cmdRequest._trcd);
                    this._req = null;
                    UtilsDialog.hideWaiting();
                    ActionBleSync.addStatus(cmdRequest._trcd);
                }
            }
            if ((cArrHex2char[1] & ' ') > 0) {
                if (cmdRequest != null && cmdRequest._trcd.equals("303130")) {
                    treeNode.clear();
                    UtilsField.setRetCode(treeNode, ErrorCode.SUCCESS);
                    CmdHelper.sendMessage(cmdRequest._slot, 0, treeNode);
                    MediaUtil.onCommand(cmdRequest._trcd);
                    this._req = null;
                    UtilsDialog.hideWaiting();
                    ActionBleSync.addStatus(cmdRequest._trcd);
                }
                treeNode2.set("trunk", "1");
            } else {
                if (cmdRequest != null && cmdRequest._trcd.equals("303131")) {
                    treeNode.clear();
                    UtilsField.setRetCode(treeNode, ErrorCode.SUCCESS);
                    CmdHelper.sendMessage(cmdRequest._slot, 0, treeNode);
                    MediaUtil.onCommand(cmdRequest._trcd);
                    this._req = null;
                    UtilsDialog.hideWaiting();
                    ActionBleSync.addStatus(cmdRequest._trcd);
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

    public String getCmd(String str, String str2, boolean z) {
        UtilsField.btkey(null);
        gsSequence++;
        if (gsSequence > 255) {
            gsSequence = 0;
        }
        if (this._req != null) {
            this._req._seq = String.format("%02X", Integer.valueOf(gsSequence));
        }
        String str3 = String.format("%s%02X%s", str, Integer.valueOf(str2.length() / 2), str2);
        int i = 0;
        for (char c : Hex.hex2char(str3)) {
            i += c;
        }
        String str4 = String.format("%s%02X", str3, Integer.valueOf((i % 256) ^ 255));
        LogManager.i("send", str4, new Object[0]);
        return str4;
    }

    public void sendCmd(final String str, final boolean z) {
        BluetoothControl.sendCfg("AA02550AF4");
        final CmdRequest cmdRequest = this._req;
        try {
            new Handler(Looper.getMainLooper()).postDelayed(new Runnable() { // from class: com.hyll.ble.BleHboxAW.1
                @Override // java.lang.Runnable
                public void run() {
                    BleHboxAW.this._stime = System.currentTimeMillis();
                    BleHboxAW.this._lscmd = str;
                    BluetoothControl.sendCfg(str);
                    if (z) {
                        if (BleHboxAW.this._req != null) {
                            TreeNode treeNode = new TreeNode();
                            treeNode.clear();
                            UtilsField.setRetCode(treeNode, ErrorCode.SUCCESS);
                            CmdHelper.sendMessage(cmdRequest._slot, 0, treeNode);
                            MediaUtil.onCommand(cmdRequest._trcd);
                            BleHboxAW.this._req = null;
                        }
                        UtilsDialog.hideWaiting();
                    }
                }
            }, 600L);
        } catch (Exception unused) {
        }
    }

    public void sendCmd2(final String str) {
        BluetoothControl.sendCfg("AA02550AF4");
        new Handler(Looper.getMainLooper()).postDelayed(new Runnable() { // from class: com.hyll.ble.BleHboxAW.2
            @Override // java.lang.Runnable
            public void run() throws NumberFormatException {
                int i;
                try {
                    i = Integer.parseInt(DataHelper.getcfg("config.devcfg.303413", Constants.VIA_REPORT_TYPE_WPA_STATE));
                } catch (Exception unused) {
                    i = 15;
                }
                if (i < 5) {
                    i = 5;
                }
                BluetoothControl.sendCfg(String.format("E102%02X00AC", Integer.valueOf((((i / 5) - 1) << 5) | 16)));
            }
        }, 800L);
        new Handler(Looper.getMainLooper()).postDelayed(new Runnable() { // from class: com.hyll.ble.BleHboxAW.3
            @Override // java.lang.Runnable
            public void run() {
                BluetoothControl.sendCfg(str);
            }
        }, 1600L);
    }

    public String getCmd(String str, TreeNode treeNode) {
        String cmd;
        UtilsField.curdev();
        CmdRequest cmdRequest = this._req;
        this._trcd = str;
        this._t_ctl = System.currentTimeMillis();
        if (str.equals("303130")) {
            cmd = getCmd("82", "0080", false);
            sendCmd(cmd, true);
        } else if (str.equals("303131")) {
            cmd = getCmd("82", "0080", false);
            sendCmd(cmd, true);
        } else if (str.equals("303125")) {
            cmd = getCmd("82", "0010", false);
            sendCmd(cmd, false);
        } else if (str.equals("303120")) {
            cmd = getCmd("82", "0010", false);
            sendCmd2(cmd);
        } else if (str.equals("303101")) {
            cmd = getCmd("82", "0100", false);
            sendCmd(cmd, true);
        } else if (str.equals("303110")) {
            cmd = getCmd("82", "4000", false);
            sendCmd(cmd, true);
        } else if (str.equals("303115")) {
            cmd = getCmd("82", "0800", false);
            sendCmd(cmd, true);
        } else if (str.equals("303112")) {
            cmd = getCmd("82", "4000", false);
            sendCmd(cmd, false);
        } else if (str.equals("303117")) {
            cmd = getCmd("82", "0800", false);
            sendCmd(cmd, false);
        } else if (str.equals("303132")) {
            cmd = getCmd("82", "8000", false);
            sendCmd(cmd, false);
        } else if (str.equals("303103")) {
            cmd = getCmd("82", "0008", false);
            sendCmd(cmd, true);
        } else {
            cmd = "";
        }
        if (!cmd.isEmpty() && cmdRequest != null) {
            ActionBleSync.addCtrl(cmdRequest);
        }
        return cmd;
    }
}
