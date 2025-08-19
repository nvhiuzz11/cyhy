package com.hyll.ble;

import android.os.Handler;
import android.os.Looper;
import com.hyll.Cmd.ActionBleSync;
import com.hyll.Cmd.CmdHelper;
import com.hyll.Cmd.CmdRequest;
import com.hyll.Cmd.SendTcpStatus;
import com.hyll.Utils.ErrorCode;
import com.hyll.Utils.Hex;
import com.hyll.Utils.Lang;
import com.hyll.Utils.MediaUtil;
import com.hyll.Utils.TreeNode;
import com.hyll.Utils.UtilsField;
import com.hyll.Utils.UtilsMsg;
import com.hyll.Utils.UtilsTips;
import com.hyll.ble.IBleCmd;
import com.hyll.export.UtilsDialog;
import com.tencent.connect.common.Constants;
import org.altbeacon.beacon.logging.LogManager;

/* loaded from: classes2.dex */
public class BleHboxCardot extends IBleHBox {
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
        return "34";
    }

    @Override // com.hyll.ble.IBleHBox
    public void setConnect(boolean z) {
    }

    public BleHboxCardot() {
        this._baud = "34";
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
        while (this.buf.length() >= 4) {
            if (this.buf.substring(0, 2).equals(Constants.VIA_ACT_TYPE_TWENTY_EIGHT)) {
                this.mlen = (Integer.parseInt(this.buf.substring(2, 4), 16) * 2) + 8;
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
        if (treeNodeCurdev == null || btMsg.msg.length() < 1) {
            return;
        }
        char[] cArrHex2char = Hex.hex2char(btMsg.msg);
        treeNode.copy(treeNodeCurdev.node("lloc"));
        if (btMsg.type.equals("C1")) {
            if ((cArrHex2char[0] & 4) > 0) {
                treeNode.set("acc", "1");
                treeNode.set("eng", "1");
            } else {
                treeNode.set("acc", "0");
                treeNode.set("eng", "0");
            }
            if ((cArrHex2char[0] & '\b') > 0) {
                treeNode.set("lockst", "1");
            } else {
                treeNode.set("lockst", "0");
            }
            SendTcpStatus.onStatusBt(treeNode);
            UtilsField.updateBtSt();
            return;
        }
        if (btMsg.type.equals("C2")) {
            if ((cArrHex2char[0] & 1) > 0) {
                UtilsTips.showTips("", Lang.get("lang.device.tooltip.301601"), "images/icon_warn.png");
            }
            if ((cArrHex2char[0] & 2) > 0) {
                UtilsTips.showTips("", Lang.get("lang.device.tooltip.301601"), "images/icon_warn.png");
            }
            if ((cArrHex2char[0] & 4) > 0) {
                UtilsTips.showTips("", Lang.get("lang.device.tooltip.301609"), "images/icon_warn.png");
            }
            if ((cArrHex2char[0] & '\b') > 0) {
                UtilsTips.showTips("", Lang.get("lang.device.tooltip.30160X"), "images/icon_warn.png");
            }
            if ((cArrHex2char[0] & 16) > 0) {
                UtilsTips.showTips("", Lang.get("lang.device.tooltip.301603"), "images/icon_warn.png");
            }
            if ((cArrHex2char[0] & ' ') > 0) {
                UtilsTips.showTips("", Lang.get("lang.device.tooltip.301511"), "images/icon_warn.png");
                return;
            }
            return;
        }
        btMsg.type.equals("C3");
    }

    public void onMessage() {
        CmdRequest cmdRequest = this._req;
        IBleCmd.BtMsg btMsg = new IBleCmd.BtMsg();
        TreeNode treeNode = new TreeNode();
        if (!getResponse(btMsg) || btMsg.trcd == null || btMsg.type == null) {
            return;
        }
        if (btMsg.type.equals("C1") && btMsg.trsq.equals(Constants.VIA_ACT_TYPE_TWENTY_EIGHT)) {
            parserStatus(btMsg);
            return;
        }
        if (btMsg.type.equals("C2") && btMsg.trsq.equals(Constants.VIA_ACT_TYPE_TWENTY_EIGHT)) {
            parserStatus(btMsg);
            return;
        }
        if (btMsg.type.equals("C3") && btMsg.trsq.equals(Constants.VIA_ACT_TYPE_TWENTY_EIGHT)) {
            parserStatus(btMsg);
            return;
        }
        if (cmdRequest != null) {
            if (cmdRequest._trcd.equals("303117")) {
                BLESend._tmunlock = System.currentTimeMillis();
                this.pkecmd = "";
            } else if (cmdRequest._trcd.equals("303112")) {
                BLESend._tmlock = System.currentTimeMillis();
                this.pkecmd = "";
            }
            treeNode.clear();
            UtilsField.setRetCode(treeNode, ErrorCode.SUCCESS);
            CmdHelper.sendMessage(cmdRequest._slot, 0, treeNode);
            MediaUtil.onCommand(cmdRequest._trcd);
            this._req = null;
            UtilsDialog.hideWaiting();
            timerQuery();
            ActionBleSync.addResponse(cmdRequest._trcd);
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
            btMsg.type = str.substring(2, 4);
            btMsg.trsq = str.substring(0, 2);
            if (btMsg.trsq.equals(Constants.VIA_ACT_TYPE_TWENTY_EIGHT)) {
                btMsg.type = str.substring(4, 6);
                btMsg.trcd = btMsg.type;
                btMsg.msg = str.substring(6, str.length() - 6);
            } else {
                btMsg.trcd = btMsg.type;
                btMsg.msg = str.substring(4);
            }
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
        this._timerseq++;
        this._stimer = System.currentTimeMillis();
        String str = this._lscmd;
        try {
            if (this._req != null) {
                if (this._stimer - this._stime > 900 && !this._lscmd.isEmpty()) {
                    this._lscmd = "";
                    BluetoothControl.sendCfg(str);
                }
                if (this._stimer > this._thtime || this._stimer > this._req._expire - 12) {
                    UtilsDialog.hideWaiting();
                    UtilsMsg.response(this._req._slot, this._req._mode, ErrorCode.EX_BT_READ_TIMEOUT);
                    this._req = null;
                }
                if (this._stimer - this._stime > 1200) {
                    timerQuery();
                    return;
                }
                return;
            }
            if (this._timerseq % 5 == 0) {
                timerQuery();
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
        String str3 = String.format("28%02X%s%s%02X", Integer.valueOf((str2.length() / 2) + 2), str, str2, Integer.valueOf(gsSequence));
        int i = 0;
        for (char c : Hex.hex2char(str3)) {
            i ^= c;
        }
        String str4 = String.format("%s%02X29", str3, Integer.valueOf(i % 256));
        LogManager.i("send", str4, new Object[0]);
        this._lscmd = str4;
        this._retry = 0;
        return str4;
    }

    public void sendCmd(String str, boolean z) {
        final CmdRequest cmdRequest = this._req;
        this._stime = System.currentTimeMillis();
        this._lscmd = str;
        BluetoothControl.sendCfg(str);
        if (z) {
            try {
                new Handler(Looper.getMainLooper()).postDelayed(new Runnable() { // from class: com.hyll.ble.BleHboxCardot.1
                    @Override // java.lang.Runnable
                    public void run() {
                        if (BleHboxCardot.this._req != null) {
                            TreeNode treeNode = new TreeNode();
                            treeNode.clear();
                            UtilsField.setRetCode(treeNode, ErrorCode.SUCCESS);
                            CmdHelper.sendMessage(cmdRequest._slot, 0, treeNode);
                            MediaUtil.onCommand(cmdRequest._trcd);
                            BleHboxCardot.this._req = null;
                        }
                        UtilsDialog.hideWaiting();
                    }
                }, 600L);
            } catch (Exception unused) {
            }
        }
    }

    public void timerQuery() {
        BluetoothControl.sendCfgCheck(getCmd("31", "01", false));
    }

    public String getCmd(String str, TreeNode treeNode) {
        String cmd;
        UtilsField.curdev();
        CmdRequest cmdRequest = this._req;
        this._trcd = str;
        this._t_ctl = System.currentTimeMillis();
        if (str.equals("303130") || str.equals("303131")) {
            cmd = getCmd("31", "20", false);
        } else if (str.equals("303125")) {
            cmd = getCmd("31", "04", false);
        } else if (str.equals("303120")) {
            cmd = getCmd("31", "08", false);
        } else if (str.equals("303101")) {
            cmd = getCmd("31", Constants.VIA_REPORT_TYPE_SHARE_TO_QQ, false);
        } else if (str.equals("303110")) {
            cmd = getCmd("31", "80", false);
        } else if (str.equals("303115")) {
            cmd = getCmd("31", "40", false);
        } else if (str.equals("303112")) {
            cmd = getCmd("31", "80", false);
        } else {
            cmd = str.equals("303117") ? getCmd("31", "40", false) : "";
        }
        if (!cmd.isEmpty() && cmdRequest != null) {
            ActionBleSync.addCtrl(cmdRequest);
        }
        return cmd;
    }
}
