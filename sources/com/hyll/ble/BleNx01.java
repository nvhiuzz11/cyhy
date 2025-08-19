package com.hyll.ble;

import com.hyll.Cmd.CmdHelper;
import com.hyll.Cmd.CmdRequest;
import com.hyll.Cmd.ConnTcp;
import com.hyll.Cmd.SendTcpStatus;
import com.hyll.Utils.ErrorCode;
import com.hyll.Utils.Hex;
import com.hyll.Utils.TreeNode;
import com.hyll.Utils.UtilsField;
import com.hyll.Utils.UtilsMsg;
import com.hyll.ble.IBleCmd;
import com.hyll.export.UtilsDialog;
import com.tencent.connect.common.Constants;
import java.util.Timer;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;

/* loaded from: classes2.dex */
public class BleNx01 extends IBleCmd {
    static final int MODE_GET_RAND = 1;
    static final int MODE_SET_RAND = 2;
    static final int MODE_UNKNOWN = 0;
    static final int MODE_VALID = 3;
    public static boolean btencode = false;
    static int btmode;
    static int gsi;
    CmdRequest _req;
    long _stime;
    private long _stimer;
    long _thtime;
    private Timer _timer;
    String buf;
    int gsSequence = 0;
    String _lsseq = "kk";
    String _lstrcd = "00";
    final String gsFill = "00000000000000000000000000000000";
    int mlen = 0;
    String btrand = "";
    String btrandkey = "";
    String enbtrand = "";
    String _paswd = "0000000000000000";
    Ntx ntx = new Ntx();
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

    public String cmdPainc() {
        return "";
    }

    public String cmdStart(String str) {
        return "";
    }

    public String cmdStop(String str) {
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

    @Override // com.hyll.ble.IBleCmd
    public synchronized void sendCmd(CmdRequest cmdRequest) {
        checkThread();
        if (btmode == 3 && BluetoothControl.isConnected()) {
            this._req = cmdRequest;
            String cmd = getCmd(cmdRequest._trcd, cmdRequest._keys);
            long jCurrentTimeMillis = System.currentTimeMillis();
            this._stime = jCurrentTimeMillis;
            this._thtime = jCurrentTimeMillis + 10000;
            if (cmd.isEmpty()) {
                CmdRequest cmdRequest2 = this._req;
                if (cmdRequest2 != null) {
                    ConnTcp.putRequest(cmdRequest2);
                }
            } else {
                BluetoothControl.sendCfg(cmd);
            }
            return;
        }
        if (cmdRequest._hb != null) {
            cmdRequest._hb.sendEmptyMessage(0);
        } else {
            UtilsMsg.response(this._req._slot, this._req._mode, ErrorCode.EX_BT_SYNC_KEY);
        }
        this._req = null;
    }

    @Override // com.hyll.ble.IBleCmd
    public void sendValid() {
        if (btmode >= 3 || BluetoothControl.connState() != 2) {
            return;
        }
        if (btmode == 2) {
            BluetoothControl.sendCfg(cmdGetRand());
            checkThread();
        } else {
            BluetoothControl.sendCfg(cmdValid());
            checkThread();
        }
    }

    @Override // com.hyll.ble.IBleCmd
    public void setConnect(boolean z) {
        if (!z) {
            btmode = 0;
            clear();
            UtilsField.updateBtSt();
        } else {
            btmode = 1;
            checkThread();
            UtilsField.updateBtSt();
        }
    }

    @Override // com.hyll.ble.IBleCmd
    public synchronized boolean onRecvice(String str) {
        if (this.mlen > 0) {
            this.buf += str;
        } else if (str.substring(0, 2).equals("FF")) {
            this.mlen = Integer.parseInt(str.substring(2, 4), 16) * 2;
            this.buf = str;
        }
        if (this.mlen <= 0) {
            return false;
        }
        if (this.buf.length() < this.mlen) {
            return false;
        }
        onMessage();
        this.mlen = 0;
        return false;
    }

    public void parserStatus01(IBleCmd.BtMsg btMsg) {
        TreeNode treeNodeCurdev = UtilsField.curdev();
        TreeNode treeNode = new TreeNode();
        Hex.hex2char(btMsg.msg);
        if (treeNodeCurdev == null || btMsg.msg.length() < 10) {
            return;
        }
        treeNode.copy(treeNodeCurdev.node("lloc"));
        try {
            if (btMsg.trcd.equals("01")) {
                String str = treeNode.get("vst");
                if (str.length() != 16 || str.equals("0000000000000000")) {
                    str = "0000001000000000";
                }
                treeNode.set("vst", btMsg.msg.substring(0, 6) + btMsg.msg.substring(8, 10) + btMsg.msg.substring(6, 8) + str.substring(10));
                UtilsField.parseVstStatus(treeNode);
                SendTcpStatus.onStatusBt(treeNode);
                return;
            }
            if (btMsg.trcd.equals("02")) {
                if (!btMsg.msg.substring(0, 4).equals("FFFF")) {
                    treeNode.set("volt", Integer.parseInt(btMsg.msg.substring(0, 4), 16) + "");
                }
                if (!btMsg.msg.substring(4, 6).equals("FF")) {
                    treeNode.set("speed", Integer.parseInt(btMsg.msg.substring(4, 6), 16) + "");
                }
                if (!btMsg.msg.substring(6, 8).equals("FF")) {
                    treeNode.set("fuel", Integer.parseInt(btMsg.msg.substring(6, 8), 16) + "");
                }
                if (btMsg.msg.substring(8, 14).equals("FF")) {
                    return;
                }
                treeNode.set("mileage", Integer.parseInt(btMsg.msg.substring(8, 14), 16) + "");
                return;
            }
            if (btMsg.trcd.equals("03")) {
                return;
            }
            if (btMsg.trcd.equals("04")) {
                if (!btMsg.msg.substring(0, 2).equals("FF")) {
                    treeNode.set("temp", Integer.parseInt(btMsg.msg.substring(0, 2), 16) + "");
                }
                if (!btMsg.msg.substring(4, 6).equals("FF")) {
                    treeNode.set("speed", Integer.parseInt(btMsg.msg.substring(4, 6), 16) + "");
                }
                if (!btMsg.msg.substring(6, 8).equals("FF")) {
                    treeNode.set("fuel", Integer.parseInt(btMsg.msg.substring(6, 8), 16) + "");
                }
                if (btMsg.msg.substring(8, 14).equals("FF")) {
                    return;
                }
                treeNode.set("mileage", Integer.parseInt(btMsg.msg.substring(8, 14), 16) + "");
                return;
            }
            if (btMsg.trcd.equals("09") || btMsg.trcd.equals("0A") || btMsg.trcd.equals("0B") || btMsg.trcd.equals("21")) {
                return;
            }
            btMsg.trcd.equals(Constants.VIA_REPORT_TYPE_DATALINE);
        } catch (NullPointerException | Exception unused) {
        }
    }

    public void parserStatus02(IBleCmd.BtMsg btMsg) {
        TreeNode treeNodeCurdev = UtilsField.curdev();
        Hex.hex2char(btMsg.msg);
        if (treeNodeCurdev == null || btMsg.msg.length() < 10) {
            return;
        }
        TreeNode treeNodeNode = treeNodeCurdev.node("lloc");
        try {
            if (btMsg.trcd.equals("01")) {
                String str = treeNodeNode.get("vst");
                if (str.isEmpty() || str.length() != 16 || str.equals("0000000000000000")) {
                    str = "0000001000000000";
                }
                treeNodeNode.set("vst", btMsg.msg.substring(0, 6) + btMsg.msg.substring(8, 10) + btMsg.msg.substring(6, 8) + str.substring(10));
                UtilsField.parseVstStatus(treeNodeNode);
                UtilsField.sendUpdate(0, null);
                UtilsField.parseStatus(treeNodeNode);
                UtilsField.updateDevStatus(treeNodeNode);
                return;
            }
            if (btMsg.trcd.equals("02")) {
                if (!btMsg.msg.substring(0, 4).equals("FFFF")) {
                    treeNodeNode.set("volt", Integer.parseInt(btMsg.msg.substring(0, 4), 16) + "");
                }
                if (!btMsg.msg.substring(4, 6).equals("FF")) {
                    treeNodeNode.set("speed", Integer.parseInt(btMsg.msg.substring(4, 6), 16) + "");
                }
                if (!btMsg.msg.substring(6, 8).equals("FF")) {
                    treeNodeNode.set("fuel", Integer.parseInt(btMsg.msg.substring(6, 8), 16) + "");
                }
                if (btMsg.msg.substring(8, 14).equals("FF")) {
                    return;
                }
                treeNodeNode.set("mileage", Integer.parseInt(btMsg.msg.substring(8, 14), 16) + "");
                return;
            }
            if (btMsg.trcd.equals("03")) {
                return;
            }
            if (btMsg.trcd.equals("04")) {
                if (!btMsg.msg.substring(0, 2).equals("FF")) {
                    treeNodeNode.set("temp", Integer.parseInt(btMsg.msg.substring(0, 2), 16) + "");
                }
                if (!btMsg.msg.substring(4, 6).equals("FF")) {
                    treeNodeNode.set("speed", Integer.parseInt(btMsg.msg.substring(4, 6), 16) + "");
                }
                if (!btMsg.msg.substring(6, 8).equals("FF")) {
                    treeNodeNode.set("fuel", Integer.parseInt(btMsg.msg.substring(6, 8), 16) + "");
                }
                if (btMsg.msg.substring(8, 14).equals("FF")) {
                    return;
                }
                treeNodeNode.set("mileage", Integer.parseInt(btMsg.msg.substring(8, 14), 16) + "");
                return;
            }
            if (btMsg.trcd.equals("09") || btMsg.trcd.equals("0A") || btMsg.trcd.equals("0B")) {
                return;
            }
            if (btMsg.trcd.equals("21")) {
                if (!btMsg.msg.substring(0, 4).equals("FFFF")) {
                    treeNodeNode.set("volt", Integer.parseInt(btMsg.msg.substring(0, 4), 16) + "");
                }
                if (!btMsg.msg.substring(4, 6).equals("FF")) {
                    treeNodeNode.set("speed", Integer.parseInt(btMsg.msg.substring(4, 6), 16) + "");
                }
                if (!btMsg.msg.substring(6, 8).equals("FF")) {
                    treeNodeNode.set("fuel", Integer.parseInt(btMsg.msg.substring(6, 8), 16) + "");
                }
                if (btMsg.msg.substring(8, 14).equals("FF")) {
                    return;
                }
                treeNodeNode.set("mileage", Integer.parseInt(btMsg.msg.substring(8, 14), 16) + "");
                return;
            }
            btMsg.trcd.equals(Constants.VIA_REPORT_TYPE_DATALINE);
        } catch (NullPointerException | Exception unused) {
        }
    }

    public void onMessage() {
        IBleCmd.BtMsg btMsg = new IBleCmd.BtMsg();
        TreeNode treeNode = new TreeNode();
        if (!getResponse(btMsg) || btMsg.trcd == null || btMsg.type == null) {
            return;
        }
        if (btMsg.type.equals("B0")) {
            btmode = 2;
            sendValid();
            return;
        }
        if (btMsg.type.equals("B2")) {
            btmode = 3;
            UtilsField.setBtOnline(UtilsField.tid(), true);
            return;
        }
        if (btMsg.type.equals("B1")) {
            if (btMsg.trcd.equals("B0")) {
                btmode = 2;
                sendValid();
                return;
            }
            if (btMsg.trcd.equals("B2")) {
                btmode = 3;
                UtilsField.setBtOnline(UtilsField.tid(), true);
                return;
            }
            if (btMsg.trcd.equals("07") || btMsg.trcd.equals("20") || btMsg.trcd.equals("21") || btMsg.trcd.equals(Constants.VIA_ACT_TYPE_TWENTY_EIGHT) || btMsg.trcd.equals(Constants.VIA_REPORT_TYPE_DATALINE)) {
                CmdRequest cmdRequest = this._req;
                if (cmdRequest != null && cmdRequest._seq != null && this._req._seq.equals(btMsg.trsq)) {
                    if (btMsg.msg.substring(0, 2).equals("59")) {
                        if (this._req._hbs != null) {
                            this._req._hbs.sendEmptyMessage(0);
                        }
                        this._req._bleparm = "suc";
                        treeNode.clear();
                        UtilsField.setRetCode(treeNode, ErrorCode.SUCCESS);
                        CmdHelper.sendMessage(this._req._slot, 0, treeNode);
                        this._req = null;
                    } else {
                        this._req._bleparm = "suc";
                        treeNode.clear();
                        UtilsField.setRetCode(treeNode, ErrorCode.EX_CONTROL_FAILED);
                        CmdHelper.sendMessage(this._req._slot, 0, treeNode);
                    }
                }
                this._req = null;
                UtilsDialog.hideWaiting();
                return;
            }
            return;
        }
        if (btMsg.mode.equals("01")) {
            parserStatus01(btMsg);
            return;
        }
        if (btMsg.mode.equals("02")) {
            if (btMsg.trcd.equals("01") || btMsg.trcd.equals("20") || btMsg.trcd.equals("21") || btMsg.trcd.equals("30")) {
                return;
            }
            btMsg.trcd.equals("31");
            return;
        }
        if (!btMsg.mode.equals("02") || btMsg.trcd.equals("01") || btMsg.trcd.equals("02") || btMsg.trcd.equals("03") || btMsg.trcd.equals("04") || btMsg.trcd.equals("05") || btMsg.trcd.equals("21")) {
            return;
        }
        btMsg.trcd.equals(Constants.VIA_REPORT_TYPE_DATALINE);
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
        if (str.length() < 40 || !chkRsp(str)) {
            return false;
        }
        btMsg.pack = str;
        btMsg.trsq = str.substring(8, 10);
        btMsg.mode = str.substring(10, 12);
        btMsg.id = str.substring(12, 20);
        btMsg.type = str.substring(20, 22);
        btMsg.msg = str.substring(22, 38);
        btMsg.trcd = btMsg.type;
        if (btMsg.msg == null) {
            btMsg.msg = "";
        }
        if (btMsg.type.equals("B1")) {
            btMsg.trcd = str.substring(22, 24);
        }
        if (str.length() <= 24) {
            return true;
        }
        btMsg.msg = str.substring(24, str.length() - 2);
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

    private void runThread() {
        this._stimer = System.currentTimeMillis();
        if (BluetoothControl.isConnected()) {
            if (btmode < 3) {
                int i = this._validseq + 1;
                this._validseq = i;
                if (i % 4 == 0) {
                    sendValid();
                }
            }
            if (this._validseq % 4 == 0) {
                BluetoothControl.onReadRemoteRssi();
            }
        }
        try {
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
        } catch (Exception unused) {
            UtilsDialog.hideWaiting();
        }
    }

    public String getCmd(String str, String str2, String str3, String str4, boolean z) {
        String str5;
        String str6;
        CmdRequest cmdRequest = null;
        UtilsField.btkey(null);
        TreeNode treeNodeCurdev = UtilsField.curdev();
        int i = this.gsSequence + 1;
        this.gsSequence = i;
        if (i > 255) {
            this.gsSequence = 0;
        }
        this._lsseq = String.format("%02X", Integer.valueOf(this.gsSequence));
        this._lstrcd = str;
        CmdRequest cmdRequest2 = this._req;
        if (cmdRequest2 != null && (cmdRequest2._seq == null || this._req._seq.isEmpty())) {
            this._req._seq = String.format("%02X", Integer.valueOf(this.gsSequence));
        }
        if (treeNodeCurdev == null) {
            return "";
        }
        if (str2.equals("00")) {
            str5 = "0000000000";
        } else {
            str5 = treeNodeCurdev.get("module.01.serial");
            if (str5.isEmpty()) {
                this._req = null;
                CmdHelper.callAction("actions.device.buymod01", -1, cmdRequest._cfg.get("session_trans"));
                UtilsDialog.hideWaiting();
                return "";
            }
        }
        if (!z || str2.equals("00")) {
            str6 = String.format("FF%02X%s00%02X%s%s%s%s", 20, str3, Integer.valueOf(this.gsSequence), "", str5, str, str4);
        } else {
            String str7 = treeNodeCurdev.get("module." + str2 + ".C6");
            if (!str7.isEmpty()) {
                str6 = String.format("FF%02X%s11%02X%s%s%s%s", 20, str3, Integer.valueOf(this.gsSequence), "", str5, str, this.ntx.NtxEncode(str7, str4));
            } else {
                CmdRequest cmdRequest3 = null;
                this._req = null;
                CmdHelper.callAction("actions.device.buymod01", -1, cmdRequest3._cfg.get("session_trans"));
                UtilsDialog.hideWaiting();
                return "";
            }
        }
        int i2 = 0;
        for (char c : Hex.hex2char(str6)) {
            i2 += c;
        }
        return String.format("%s%02X", str6, Integer.valueOf(i2 % 256));
    }

    public String cmdGetRand() {
        return getCmd("B2", "00", "03", "0000000000000000", btencode);
    }

    public String cmdValid() {
        return getCmd("B0", "00", "03", this._paswd, btencode);
    }

    public String cmdLock(String str) {
        return getCmd("21", "01", "03", "214E000000000000", true);
    }

    public String cmdUnLock(String str) {
        return getCmd("21", "01", "03", "2159000000000000", true);
    }

    public String cmdTrunkOpen() {
        return getCmd("21", "01", "03", "2100590000000000", true);
    }

    public String cmdTrunkClose() {
        return getCmd("21", "01", "03", "21004E0000000000", true);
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
        return cmdUnLock("");
    }

    @Override // com.hyll.ble.IBleCmd
    public String getCmd(String str, TreeNode treeNode) {
        if (str.equals("303130")) {
            return getCmd("21", "01", "03", "2100590000000000", true);
        }
        if (str.equals("303131")) {
            return getCmd("21", "01", "03", "21004E0000000000", true);
        }
        if (str.equals("303101")) {
            return getCmd("21", "01", "03", "2100005900000000", true);
        }
        if (str.equals("303103")) {
            return getCmd("21", "01", "03", "2100000059000000", true);
        }
        if (str.equals("303110")) {
            return getCmd("21", "01", "03", "214E000000000000", true);
        }
        if (str.equals("303111")) {
            return getCmd("21", "01", "03", "214E000000000000", true);
        }
        if (str.equals("303115")) {
            return getCmd("21", "01", "03", "2159000000000000", true);
        }
        if (str.equals("303116")) {
            return getCmd("21", "01", "03", "2159000000000000", true);
        }
        if (str.equals("303120")) {
            return getCmd(Constants.VIA_ACT_TYPE_TWENTY_EIGHT, "05", "03", "2850640500000000", true);
        }
        if (str.equals("303121")) {
            return getCmd(Constants.VIA_ACT_TYPE_TWENTY_EIGHT, "05", "03", "2850640500000000", true);
        }
        if (str.equals("303122")) {
            return getCmd(Constants.VIA_ACT_TYPE_TWENTY_EIGHT, "05", "03", "2850640500000000", true);
        }
        if (str.equals("303124")) {
            return getCmd(Constants.VIA_REPORT_TYPE_DATALINE, "05", "03", "2853640500000000", true);
        }
        if (str.equals("303125")) {
            return getCmd(Constants.VIA_REPORT_TYPE_DATALINE, "05", "03", "2853640500000000", true);
        }
        if (str.equals("303126")) {
            return getCmd(Constants.VIA_REPORT_TYPE_DATALINE, "05", "03", "2853640500000000", true);
        }
        if (str.equals("303127")) {
            return getCmd(Constants.VIA_REPORT_TYPE_DATALINE, "05", "03", "2853640500000000", true);
        }
        if (str.equals("303132")) {
            return getCmd("21", "08", "03", "2159000000000000", true);
        }
        if (str.equals("303133")) {
            return getCmd("21", "08", "03", "214E000000000000", true);
        }
        if (str.equals("303150")) {
            return getCmd("21", "03", "03", "2159000000000000", true);
        }
        if (str.equals("303151")) {
            return getCmd("21", "03", "03", "214E000000000000", true);
        }
        if (str.equals("303152")) {
            return getCmd("21", "02", "03", "2159000000000000", true);
        }
        if (str.equals("303153")) {
            return getCmd("21", "02", "03", "214E000000000000", true);
        }
        if (str.equals("303154")) {
            return getCmd("21", "04", "03", "2159000000000000", true);
        }
        if (str.equals("303155")) {
            return getCmd("21", "04", "03", "214E000000000000", true);
        }
        if (str.equals("303156")) {
            return getCmd("21", "04", "03", "2100005900000000", true);
        }
        if (str.equals("303157")) {
            return getCmd("21", "04", "03", "2100004E00000000", true);
        }
        if (str.equals("303158")) {
            return getCmd("21", "04", "03", "2100590000000000", true);
        }
        return str.equals("303159") ? getCmd("21", "04", "03", "21004E0000000000", true) : "";
    }
}
