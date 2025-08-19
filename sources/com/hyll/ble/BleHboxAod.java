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
import java.util.Timer;
import org.altbeacon.beacon.logging.LogManager;

/* loaded from: classes2.dex */
public class BleHboxAod extends IBleHBox {
    static int _crckey;
    String _lscmd = "";
    int _retry = 0;
    private long _stimer;
    private Timer _timer;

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
        return "36";
    }

    @Override // com.hyll.ble.IBleHBox
    public void setConnect(boolean z) {
    }

    public BleHboxAod() {
        this._baud = "36";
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
        if (cmd.isEmpty()) {
            return -1;
        }
        BluetoothControl.sendCfg(cmd);
        return 0;
    }

    @Override // com.hyll.ble.IBleHBox
    public boolean onDataRecvice(String str) {
        this.buf += str;
        while (this.buf.length() >= 4) {
            if (this.buf.substring(0, 4).equals("C0AA")) {
                this.mlen = 20;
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
        Hex.hex2char(btMsg.msg);
        if (treeNodeCurdev == null || btMsg.msg.length() < 2) {
            return;
        }
        treeNode2.copy(treeNodeCurdev.node("lloc"));
        if (btMsg.trcd.equals("84")) {
            if (btMsg.type.equals("83")) {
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
            SendTcpStatus.onStatusBt(treeNode2);
            return;
        }
        if (btMsg.trcd.equals("82")) {
            if (btMsg.type.equals("80")) {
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
                treeNode2.set("dor_rb", "0");
                treeNode2.set("dor_lb", "0");
                treeNode2.set("dor_rf", "0");
                treeNode2.set("dor_lf", "0");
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
            SendTcpStatus.onStatusBt(treeNode2);
            return;
        }
        if (btMsg.trcd.equals("83")) {
            if (btMsg.type.equals("80")) {
                treeNode2.set("dor_rb", "0");
                treeNode2.set("dor_lb", "0");
                treeNode2.set("dor_rf", "0");
                treeNode2.set("dor_lf", "0");
            } else if (btMsg.type.equals("81")) {
                treeNode2.set("dor_rb", "1");
                treeNode2.set("dor_lb", "1");
                treeNode2.set("dor_rf", "1");
                treeNode2.set("dor_lf", "1");
            }
            SendTcpStatus.onStatusBt(treeNode2);
        }
    }

    public void onMessage() {
        IBleCmd.BtMsg btMsg = new IBleCmd.BtMsg();
        CmdRequest cmdRequest = this._req;
        if (!getResponse(btMsg) || btMsg.trcd == null || btMsg.type == null) {
            return;
        }
        if (btMsg.trcd.equals("82") || (btMsg.trcd.equals("83") | btMsg.trcd.equals("84"))) {
            parserStatus(btMsg);
            return;
        }
        if (!btMsg.trcd.equals("80") || cmdRequest == null) {
            return;
        }
        TreeNode treeNode = new TreeNode();
        treeNode.clear();
        UtilsField.setRetCode(treeNode, ErrorCode.SUCCESS);
        CmdHelper.sendMessage(cmdRequest._slot, 0, treeNode);
        MediaUtil.onCommand(cmdRequest._trcd);
        ActionBleSync.addResponse(cmdRequest._trcd);
        this._req = null;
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
            btMsg.trcd = str.substring(10, 12);
            btMsg.type = str.substring(12, 14);
            btMsg.msg = str.substring(14, 16);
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
        String str = this._lscmd;
        this._stimer = System.currentTimeMillis();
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

    public String getCmd(String str, String str2, boolean z) {
        gsSequence++;
        if (gsSequence > 15) {
            gsSequence = 0;
        }
        if (str2.equals("8000")) {
            gsSequence = 4;
        } else if (str2.equals("8100")) {
            gsSequence = 5;
        }
        if (this._req != null) {
            this._req._seq = String.format("%02X", Integer.valueOf(gsSequence));
        }
        String str3 = String.format("%02X0000%s%s", Integer.valueOf(gsSequence), str, str2);
        try {
            String str4 = String.format("C0AA%s%04X", str3, Integer.valueOf(do_crc_16(Hex.hex2char(str3), _crckey)));
            LogManager.i("send", str4, new Object[0]);
            return str4;
        } catch (Exception e) {
            e.printStackTrace();
            return "";
        }
    }

    public void sendCmd(String str, final boolean z) {
        final CmdRequest cmdRequest = this._req;
        BluetoothControl.sendCfg(str);
        this._lscmd = str;
        if (z) {
            try {
                new Handler(Looper.getMainLooper()).postDelayed(new Runnable() { // from class: com.hyll.ble.BleHboxAod.1
                    @Override // java.lang.Runnable
                    public void run() {
                        if (!z || BleHboxAod.this._req == null) {
                            return;
                        }
                        TreeNode treeNode = new TreeNode();
                        treeNode.clear();
                        UtilsField.setRetCode(treeNode, ErrorCode.SUCCESS);
                        CmdHelper.sendMessage(cmdRequest._slot, 0, treeNode);
                        MediaUtil.onCommand(cmdRequest._trcd);
                        ActionBleSync.addResponse(cmdRequest._trcd);
                        BleHboxAod.this._req = null;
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
        if (str.equals("303130")) {
            cmd = getCmd("83", "8200", false);
            sendCmd(cmd, true);
        } else if (str.equals("303131")) {
            cmd = getCmd("83", "8200", false);
            sendCmd(cmd, true);
        } else if (str.equals("303125")) {
            cmd = getCmd("84", "8000", false);
            sendCmd(cmd, false);
        } else if (str.equals("303120")) {
            cmd = getCmd("84", "8300", false);
            sendCmd(cmd, false);
        } else if (str.equals("303101")) {
            cmd = getCmd("82", "8200", false);
            sendCmd(cmd, true);
        } else if (str.equals("303110")) {
            cmd = getCmd("82", "8000", false);
            sendCmd(cmd, true);
        } else if (str.equals("303115")) {
            cmd = getCmd("82", "8100", false);
            sendCmd(cmd, true);
        } else if (str.equals("303112")) {
            cmd = getCmd("82", "8000", false);
            sendCmd(cmd, false);
        } else if (str.equals("303117")) {
            cmd = getCmd("82", "8100", false);
            sendCmd(cmd, false);
        } else {
            cmd = "";
        }
        if (!cmd.isEmpty() && cmdRequest != null) {
            ActionBleSync.addCtrl(cmdRequest);
        }
        return cmd;
    }
}
