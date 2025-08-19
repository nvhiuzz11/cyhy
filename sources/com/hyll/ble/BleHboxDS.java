package com.hyll.ble;

import android.os.Handler;
import android.os.Looper;
import android.os.Message;
import com.autonavi.base.amap.mapcore.tools.GLMapStaticValue;
import com.hyll.Cmd.ActionBleSync;
import com.hyll.Cmd.CmdHelper;
import com.hyll.Cmd.CmdRequest;
import com.hyll.Cmd.SendTcpStatus;
import com.hyll.Data.DataHelper;
import com.hyll.Utils.ErrorCode;
import com.hyll.Utils.Hex;
import com.hyll.Utils.MediaUtil;
import com.hyll.Utils.TreeNode;
import com.hyll.Utils.UtilsApp;
import com.hyll.Utils.UtilsField;
import com.hyll.Utils.UtilsMsg;
import com.hyll.ble.IBleCmd;
import com.hyll.export.UtilsDialog;
import com.tencent.connect.common.Constants;
import kotlinx.coroutines.DebugKt;
import org.altbeacon.beacon.logging.LogManager;

/* loaded from: classes2.dex */
public class BleHboxDS extends IBleHBox {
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

    public BleHboxDS() {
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
                } else if (this.buf.substring(0, 2).equals("FF")) {
                    this.mlen = Integer.parseInt(this.buf.substring(2, 4), 16) * 2;
                    if (this.mlen == 0) {
                        this.buf = this.buf.substring(4);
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
        CmdRequest cmdRequest = this._req;
        if (treeNodeCurdev == null || btMsg.msg.length() < 2) {
            return;
        }
        try {
            char[] cArrHex2char = Hex.hex2char(btMsg.msg);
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
                treeNode2.set("brk_fot", (cArrHex2char[0] & '\b') > 0 ? "1" : "0");
                treeNode2.set("brk_han", (cArrHex2char[1] & '\b') > 0 ? "1" : "0");
                treeNode2.set("wnd_rb", "0");
                treeNode2.set("wnd_lb", "0");
                treeNode2.set("wnd_rf", "0");
                treeNode2.set("wnd_lf", "0");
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
        } catch (RuntimeException e) {
            e.printStackTrace();
        } catch (Exception e2) {
            e2.printStackTrace();
        }
    }

    public void parserFF(IBleCmd.BtMsg btMsg) {
        String str;
        CmdRequest cmdRequest = this._req;
        TreeNode treeNode = new TreeNode();
        if (btMsg.msg.length() < 2) {
            return;
        }
        if (cmdRequest == null) {
            if (this._qreq == null) {
                return;
            } else {
                str = this._qreq._trcd;
            }
        } else {
            str = cmdRequest._trcd;
        }
        try {
            String strSubstring = btMsg.msg.substring(0, 2);
            if (!strSubstring.equals("84")) {
                strSubstring.equals("85");
            }
            if (strSubstring.equals("81")) {
                String strHexStringToString = Hex.hexStringToString(btMsg.msg.substring(2));
                treeNode.set("body.firmware", strHexStringToString);
                if (this._qreq != null) {
                    ActionBleSync.addResponse(str, strHexStringToString);
                    this._qreq = null;
                }
            } else if (strSubstring.equals("82")) {
                String strSubstring2 = btMsg.msg.substring(2, 4);
                treeNode.set("body.brand", strSubstring2);
                if (this._qreq != null) {
                    ActionBleSync.addResponse(str, strSubstring2);
                    this._qreq = null;
                }
            } else if (strSubstring.equals("83")) {
                String strSubstring3 = btMsg.msg.substring(2, 16);
                treeNode.set("body.field1", strSubstring3);
                if (this._qreq != null) {
                    ActionBleSync.addResponse(str, strSubstring3);
                    this._qreq = null;
                }
            } else {
                if (strSubstring.equals("8F")) {
                    treeNode.set("body.303407", "1");
                    if (this._qreq != null) {
                        ActionBleSync.addResponse(str, "1");
                        this._qreq = null;
                    }
                } else if (strSubstring.equals("86")) {
                    String strHexStringToString2 = Hex.hexStringToString(btMsg.msg.substring(2, 4));
                    treeNode.set("body.303408", strHexStringToString2);
                    if (this._qreq != null) {
                        ActionBleSync.addResponse(str, strHexStringToString2);
                        this._qreq = null;
                    }
                } else if (strSubstring.equals(Constants.VIA_REPORT_TYPE_SHARE_TO_QZONE)) {
                    String strSubstring4 = btMsg.msg.substring(2, 4);
                    try {
                        if (strSubstring4.equals("00") && btMsg.msg.length() >= 16) {
                            treeNode.set("body.btpke", btMsg.msg.substring(4, 6).equals("00") ? "0" : "1");
                            treeNode.set("body.btpkerate", Integer.parseInt(btMsg.msg.substring(6, 8), 16) + "");
                            treeNode.set("body.key_303110", Integer.parseInt(btMsg.msg.substring(8, 10), 16) + "");
                            treeNode.set("body.key_303115", Integer.parseInt(btMsg.msg.substring(10, 12), 16) + "");
                            treeNode.set("body.key_303130", Integer.parseInt(btMsg.msg.substring(12, 14), 16) + "");
                            treeNode.set("body.key_powdey", Integer.parseInt(btMsg.msg.substring(14, 16), 16) + "");
                        } else if (strSubstring4.equals("00") && btMsg.msg.length() >= 8) {
                            treeNode.set("body.btpke", btMsg.msg.substring(4, 6).equals("00") ? "0" : "1");
                            treeNode.set("body.btpkerate", Integer.parseInt(btMsg.msg.substring(6, 8), 16) + "");
                        }
                    } catch (Exception unused) {
                    }
                    if (this._qreq != null) {
                        ActionBleSync.addResponse(str, strSubstring4);
                        this._qreq = null;
                    }
                } else if (btMsg.msg.length() == 4) {
                    if (btMsg.msg.substring(2).equals("00")) {
                        if (cmdRequest != null) {
                            if (cmdRequest._h != null) {
                                UtilsField.setRetCode(treeNode, ErrorCode.SUCCESS);
                                Message message = new Message();
                                message.what = 0;
                                message.arg1 = 0;
                                message.arg2 = GLMapStaticValue.MAPRENDER_CAN_STOP_AND_FULLSCREEN_RENDEROVER;
                                message.obj = cmdRequest;
                                cmdRequest._rsp = treeNode.toJson();
                                cmdRequest._h.sendMessage(message);
                                return;
                            }
                            UtilsField.setRetCode(treeNode, ErrorCode.EX_BT_FAILE);
                            Message message2 = new Message();
                            message2.what = 0;
                            message2.obj = treeNode.toJson();
                            cmdRequest._hb.sendMessage(message2);
                            return;
                        }
                        UtilsField.setRetCode(treeNode, ErrorCode.EX_CONTROL_FAILED);
                        Message message3 = new Message();
                        message3.what = 0;
                        message3.arg1 = 0;
                        message3.arg2 = GLMapStaticValue.MAPRENDER_CAN_STOP_AND_FULLSCREEN_RENDEROVER;
                        message3.obj = cmdRequest;
                        cmdRequest._rsp = treeNode.toJson();
                        cmdRequest._h.sendMessage(message3);
                        return;
                    }
                    return;
                }
            }
            if (cmdRequest != null) {
                if (cmdRequest._h != null) {
                    UtilsField.setRetCode(treeNode, ErrorCode.SUCCESS);
                    Message message4 = new Message();
                    message4.what = 0;
                    message4.arg1 = 0;
                    message4.arg2 = GLMapStaticValue.MAPRENDER_CAN_STOP_AND_FULLSCREEN_RENDEROVER;
                    message4.obj = cmdRequest;
                    cmdRequest._rsp = treeNode.toJson();
                    cmdRequest._h.sendMessage(message4);
                    return;
                }
                UtilsField.setRetCode(treeNode, ErrorCode.EX_BT_FAILE);
                Message message5 = new Message();
                message5.what = 0;
                message5.obj = treeNode.toJson();
                cmdRequest._hb.sendMessage(message5);
            }
        } catch (Exception unused2) {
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
            return;
        }
        if (btMsg.type.equals(Constants.VIA_REPORT_TYPE_DATALINE)) {
            parserStatus(btMsg);
        } else if (btMsg.type.equals(Constants.VIA_REPORT_TYPE_SHARE_TO_TROOPBAR)) {
            parserStatus(btMsg);
        } else if (btMsg.type.equals("FF")) {
            parserFF(btMsg);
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

    public String getCmd2(String str, String str2, boolean z) {
        gsSequence++;
        if (gsSequence > 255) {
            gsSequence = 0;
        }
        if (this._req != null) {
            this._req._seq = String.format("%02X", Integer.valueOf(gsSequence));
        }
        String str3 = String.format("FA%02X%s%s", Integer.valueOf((str2.length() / 2) + 3), str, str2);
        int i = 0;
        for (char c : Hex.hex2char(str3)) {
            i ^= c;
        }
        String str4 = String.format("%s%02X0A%02X", str3, Integer.valueOf(i % 256), Integer.valueOf(gsSequence));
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
                new Handler(Looper.getMainLooper()).postDelayed(new Runnable() { // from class: com.hyll.ble.BleHboxDS.1
                    @Override // java.lang.Runnable
                    public void run() {
                        if (cmdRequest != null) {
                            TreeNode treeNode = new TreeNode();
                            treeNode.clear();
                            UtilsField.setRetCode(treeNode, ErrorCode.SUCCESS);
                            CmdHelper.sendMessage(cmdRequest._slot, 0, treeNode);
                            MediaUtil.onCommand(cmdRequest._trcd);
                            BleHboxDS.this._req = null;
                        }
                        UtilsDialog.hideWaiting();
                    }
                }, 600L);
            } catch (Exception unused) {
            }
        }
    }

    public void sendCmd2(final String str) {
        BluetoothControl.sendCfg("AA02550AF4");
        new Handler(Looper.getMainLooper()).postDelayed(new Runnable() { // from class: com.hyll.ble.BleHboxDS.2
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
                BluetoothControl.sendCfg(String.format("E102%02X00AC", Integer.valueOf(((i / 5) - 1) << 5)));
            }
        }, 800L);
        new Handler(Looper.getMainLooper()).postDelayed(new Runnable() { // from class: com.hyll.ble.BleHboxDS.3
            @Override // java.lang.Runnable
            public void run() {
                BluetoothControl.sendCfg(str);
            }
        }, 1600L);
    }

    public String getCmd(String str, TreeNode treeNode) {
        String cmd2;
        String cmd22;
        String cmd23;
        UtilsField.curdev();
        CmdRequest cmdRequest = this._req;
        this._trcd = str;
        this._t_ctl = System.currentTimeMillis();
        String cmd24 = "";
        if (cmdRequest == null) {
            return "";
        }
        if (str.equals("303130")) {
            cmd24 = getCmd("82", "0080", false);
            sendCmd(cmd24, true);
        } else if (str.equals("303131")) {
            cmd24 = getCmd("82", "0080", false);
            sendCmd(cmd24, true);
        } else if (str.equals("303125")) {
            cmd24 = getCmd("82", "0010", false);
            sendCmd(cmd24, false);
        } else if (str.equals("303120")) {
            cmd24 = getCmd("82", "0010", false);
            sendCmd2(cmd24);
        } else if (str.equals("303101")) {
            cmd24 = getCmd("82", "0100", false);
            sendCmd(cmd24, true);
        } else if (str.equals("303110")) {
            cmd24 = getCmd("82", "4000", false);
            sendCmd(cmd24, true);
        } else if (str.equals("303115")) {
            cmd24 = getCmd("82", "0800", false);
            sendCmd(cmd24, true);
        } else if (str.equals("303112")) {
            cmd24 = getCmd("82", "4000", false);
            sendCmd(cmd24, false);
        } else if (str.equals("303117")) {
            cmd24 = getCmd("82", "0800", false);
            sendCmd(cmd24, false);
            BLESend._tmunlock = System.currentTimeMillis();
        } else if (str.equals("303132")) {
            cmd24 = getCmd("82", "8000", false);
            sendCmd(cmd24, false);
        } else if (str.equals("303103")) {
            cmd24 = getCmd("82", "0008", false);
            sendCmd(cmd24, true);
        } else if (str.equals("303402")) {
            cmd24 = getCmd2("01", "", false);
            sendCmd(cmd24, false);
        } else if (str.equals("303407")) {
            cmd24 = getCmd2("1F", treeNode.get("fileid") + treeNode.get("pos") + treeNode.get(DebugKt.DEBUG_PROPERTY_VALUE_OFF) + treeNode.get("val"), false);
            sendCmd(cmd24, false);
        } else if (str.equals("303408")) {
            cmd24 = getCmd2("06", "", false);
            sendCmd(cmd24, false);
        } else if (str.equals("303420")) {
            if (treeNode.get("operator").equals("1")) {
                cmd23 = getCmd2("05", treeNode.get("field1"), false);
            } else {
                cmd23 = getCmd2("03", "", false);
            }
            cmd24 = cmd23;
            sendCmd(cmd24, false);
        } else if (str.equals("303424")) {
            if (treeNode.get("operator").equals("1")) {
                cmd22 = getCmd2("04", treeNode.get("brand"), false);
            } else {
                cmd22 = getCmd2("02", "", false);
            }
            cmd24 = cmd22;
            sendCmd(cmd24, false);
        } else if (str.equals("303461")) {
            if (treeNode.get("operator").equals("1")) {
                cmd2 = getCmd2(Constants.VIA_REPORT_TYPE_SHARE_TO_QZONE, "01" + String.format("%02X%02X%02X%02X%02X%02X", Integer.valueOf(treeNode.getInt("btpke")), Integer.valueOf(treeNode.getInt("btpkerate")), Integer.valueOf(treeNode.getInt("key_303110")), Integer.valueOf(treeNode.getInt("key_303115")), Integer.valueOf(treeNode.getInt("key_303130")), Integer.valueOf(treeNode.getInt("key_powdey"))), false);
            } else {
                cmd2 = getCmd2(Constants.VIA_REPORT_TYPE_SHARE_TO_QZONE, "00", false);
            }
            cmd24 = cmd2;
            sendCmd(cmd24, false);
        } else if (str.equals("303457")) {
            UtilsApp.gsBtCtrl();
            if (!BluetoothControl.isBound(UtilsField.tid())) {
                cmd24 = getCmd2("41", "01", false);
                BluetoothControl.sendCtrl(cmd24);
                new Handler(Looper.getMainLooper()).postDelayed(new Runnable() { // from class: com.hyll.ble.BleHboxDS.4
                    @Override // java.lang.Runnable
                    public void run() {
                        try {
                            UtilsApp.gsBtCtrl().createBond();
                        } catch (RuntimeException unused) {
                        }
                    }
                }, 500L);
            }
            TreeNode treeNode2 = new TreeNode();
            treeNode2.clear();
            UtilsField.setRetCode(treeNode2, ErrorCode.SUCCESS);
            CmdHelper.sendMessage(this._req._slot, 0, treeNode2);
            MediaUtil.onCommand(this._req._trcd);
            this._req = null;
            UtilsDialog.hideWaiting();
        }
        if (!cmd24.isEmpty() && cmdRequest != null) {
            ActionBleSync.addCtrl(cmdRequest);
        }
        return cmd24;
    }
}
