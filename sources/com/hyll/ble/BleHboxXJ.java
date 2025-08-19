package com.hyll.ble;

import android.os.Handler;
import android.os.Looper;
import com.hyll.Cmd.ActionBleSync;
import com.hyll.Cmd.CmdHelper;
import com.hyll.Cmd.CmdRequest;
import com.hyll.Cmd.SendTcpStatus;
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
public class BleHboxXJ extends IBleHBox {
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
        return "33";
    }

    @Override // com.hyll.ble.IBleHBox
    public void setConnect(boolean z) {
    }

    public BleHboxXJ() {
        this._baud = "33";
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
        while (this.buf.length() >= 6) {
            if (this.buf.substring(0, 4).equals("AA55")) {
                this.mlen = (Integer.parseInt(this.buf.substring(4, 6), 16) * 2) + 4;
            } else {
                this.buf = this.buf.substring(2);
            }
            if (this.mlen > 0) {
                if (this.buf.length() < this.mlen) {
                    break;
                }
                onMessage();
            }
        }
        return false;
    }

    public void parserStatus(IBleCmd.BtMsg btMsg) {
        TreeNode treeNodeCurdev = UtilsField.curdev();
        TreeNode treeNode = new TreeNode();
        TreeNode treeNode2 = new TreeNode();
        CmdRequest cmdRequest = this._req;
        char[] cArrHex2char = Hex.hex2char(btMsg.msg);
        if (treeNodeCurdev == null || btMsg.msg.length() < 2) {
            return;
        }
        treeNode2.copy(treeNodeCurdev.node("lloc"));
        if (btMsg.trcd.equals(Constants.VIA_ACT_TYPE_TWENTY_EIGHT)) {
            if ((cArrHex2char[0] & 16) > 0) {
                treeNode2.set("eng", "1");
                treeNode2.set("acc", "1");
                if (cmdRequest != null && cmdRequest._trcd.equals("303120")) {
                    treeNode.clear();
                    UtilsField.setRetCode(treeNode, ErrorCode.SUCCESS);
                    CmdHelper.sendMessage(cmdRequest._slot, 0, treeNode);
                    MediaUtil.onCommand(cmdRequest._trcd);
                    this._req = null;
                    UtilsDialog.hideWaiting();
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
                }
            }
            if ((cArrHex2char[0] & '@') > 0) {
                treeNode2.set("lockst", "1");
                if (cmdRequest != null && cmdRequest._trcd.equals("303110")) {
                    treeNode.clear();
                    UtilsField.setRetCode(treeNode, ErrorCode.SUCCESS);
                    CmdHelper.sendMessage(cmdRequest._slot, 0, treeNode);
                    MediaUtil.onCommand(cmdRequest._trcd);
                    this._req = null;
                    UtilsDialog.hideWaiting();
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
                }
            }
            if ((cArrHex2char[0] & 1) > 0) {
                if (cmdRequest != null && cmdRequest._trcd.equals("303130")) {
                    treeNode.clear();
                    UtilsField.setRetCode(treeNode, ErrorCode.SUCCESS);
                    CmdHelper.sendMessage(cmdRequest._slot, 0, treeNode);
                    MediaUtil.onCommand(cmdRequest._trcd);
                    this._req = null;
                    UtilsDialog.hideWaiting();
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
                }
                treeNode2.set("trunk", "0");
            }
            treeNode2.set("dor_rb", (cArrHex2char[0] & ' ') > 0 ? "1" : "0");
            treeNode2.set("dor_lb", (cArrHex2char[0] & ' ') > 0 ? "1" : "0");
            treeNode2.set("dor_rf", (cArrHex2char[0] & ' ') > 0 ? "1" : "0");
            treeNode2.set("dor_lf", (cArrHex2char[0] & ' ') > 0 ? "1" : "0");
            treeNode2.set("wnd_rb", (cArrHex2char[0] & 4) > 0 ? "1" : "0");
            treeNode2.set("wnd_lb", (cArrHex2char[0] & 4) > 0 ? "1" : "0");
            treeNode2.set("wnd_rf", (cArrHex2char[0] & 4) > 0 ? "1" : "0");
            treeNode2.set("wnd_lf", (cArrHex2char[0] & 4) <= 0 ? "0" : "1");
            SendTcpStatus.onStatusBt(treeNode2);
        }
    }

    public void onMessage() {
        IBleCmd.BtMsg btMsg = new IBleCmd.BtMsg();
        CmdRequest cmdRequest = this._req;
        if (!getResponse(btMsg) || btMsg.trcd == null || btMsg.type == null) {
            return;
        }
        if (btMsg.type.equals(Constants.VIA_ACT_TYPE_TWENTY_EIGHT)) {
            parserStatus(btMsg);
            return;
        }
        if (btMsg.type.equals("2A")) {
            parserStatus(btMsg);
            return;
        }
        if (btMsg.type.equals("29")) {
            parserStatus(btMsg);
            return;
        }
        if (btMsg.type.equals("2B") || btMsg.type.equals("21")) {
            return;
        }
        if ((btMsg.type.equals(Constants.VIA_REPORT_TYPE_SHARE_TO_TROOPBAR) || btMsg.type.equals("20") || btMsg.type.equals("27") || btMsg.type.equals(Constants.VIA_REPORT_TYPE_CHAT_VIDEO)) && cmdRequest != null) {
            TreeNode treeNode = new TreeNode();
            treeNode.clear();
            UtilsField.setRetCode(treeNode, ErrorCode.SUCCESS);
            CmdHelper.sendMessage(cmdRequest._slot, 0, treeNode);
            MediaUtil.onCommand(cmdRequest._trcd);
            this._req = null;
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
            btMsg.type = str.substring(6, 8);
            btMsg.trcd = btMsg.type;
            btMsg.msg = str.substring(8, str.length() - 2);
            return true;
        } catch (StringIndexOutOfBoundsException e) {
            e.printStackTrace();
            return true;
        } catch (Exception e2) {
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
        String str3 = String.format("%02X%s%s", Integer.valueOf(((str.length() + str2.length()) / 2) + 2), str, str2);
        int i = 0;
        for (char c : Hex.hex2char(str3)) {
            i += c;
        }
        String str4 = String.format("AA55%s%02X", str3, Integer.valueOf(i % 256));
        LogManager.i("send", str4, new Object[0]);
        return str4;
    }

    public void sendCmd(String str, final boolean z) {
        final CmdRequest cmdRequest = this._req;
        this._lscmd = str;
        BluetoothControl.sendCfg(str);
        if (z) {
            try {
                new Handler(Looper.getMainLooper()).postDelayed(new Runnable() { // from class: com.hyll.ble.BleHboxXJ.1
                    @Override // java.lang.Runnable
                    public void run() {
                        if (!z || BleHboxXJ.this._req == null) {
                            return;
                        }
                        TreeNode treeNode = new TreeNode();
                        treeNode.clear();
                        UtilsField.setRetCode(treeNode, ErrorCode.SUCCESS);
                        CmdHelper.sendMessage(cmdRequest._slot, 0, treeNode);
                        MediaUtil.onCommand(cmdRequest._trcd);
                        ActionBleSync.addResponse(cmdRequest._trcd);
                        BleHboxXJ.this._req = null;
                        UtilsDialog.hideWaiting();
                    }
                }, 600L);
            } catch (Exception unused) {
            }
        }
    }

    public String getCmd(String str, TreeNode treeNode) {
        String cmd;
        UtilsField.curdev();
        CmdRequest cmdRequest = this._req;
        this._trcd = str;
        this._t_ctl = System.currentTimeMillis();
        String cmd2 = "";
        if (str.equals("303101")) {
            cmd2 = getCmd("20", "01", false);
            sendCmd(cmd2, false);
        } else if (str.equals("303110")) {
            cmd2 = getCmd(Constants.VIA_REPORT_TYPE_SHARE_TO_TROOPBAR, "01", false);
            sendCmd(cmd2, false);
        } else if (str.equals("303112")) {
            cmd2 = getCmd(Constants.VIA_REPORT_TYPE_SHARE_TO_TROOPBAR, "01", false);
            sendCmd(cmd2, false);
        } else if (str.equals("303113")) {
            cmd2 = getCmd(Constants.VIA_REPORT_TYPE_SHARE_TO_TROOPBAR, "01", false);
            sendCmd(cmd2, false);
        } else if (str.equals("303115")) {
            cmd2 = getCmd(Constants.VIA_REPORT_TYPE_SHARE_TO_TROOPBAR, "02", false);
            sendCmd(cmd2, false);
        } else if (str.equals("303117")) {
            cmd2 = getCmd(Constants.VIA_REPORT_TYPE_SHARE_TO_TROOPBAR, "02", false);
            sendCmd(cmd2, false);
        } else if (str.equals("303118")) {
            cmd2 = getCmd(Constants.VIA_REPORT_TYPE_SHARE_TO_TROOPBAR, "02", false);
            sendCmd(cmd2, false);
        } else {
            if (str.equals("303120")) {
                cmd = getCmd(Constants.VIA_REPORT_TYPE_CHAT_VIDEO, "01", false);
                sendCmd(cmd, false);
                this._lscmd = "";
            } else if (str.equals("303125")) {
                cmd = getCmd(Constants.VIA_REPORT_TYPE_CHAT_VIDEO, "02", false);
                sendCmd(cmd, false);
                this._lscmd = "";
            } else if (str.equals("303130")) {
                cmd2 = getCmd("27", "01", false);
                sendCmd(cmd2, false);
            } else if (str.equals("303131")) {
                cmd2 = getCmd("27", "01", false);
                sendCmd(cmd2, false);
            }
            cmd2 = cmd;
        }
        if (!cmd2.isEmpty() && cmdRequest != null) {
            ActionBleSync.addCtrl(cmdRequest);
        }
        return cmd2;
    }
}
