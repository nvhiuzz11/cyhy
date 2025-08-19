package com.hyll.ble;

import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.util.Log;
import com.google.android.material.timepicker.TimeModel;
import com.hyll.Cmd.CmdHelper;
import com.hyll.Cmd.CmdRequest;
import com.hyll.Cmd.SendTcpStatus;
import com.hyll.Controller.ControllerHelper;
import com.hyll.Data.DataHelper;
import com.hyll.Utils.ErrorCode;
import com.hyll.Utils.Hex;
import com.hyll.Utils.TreeNode;
import com.hyll.Utils.UtilsApp;
import com.hyll.Utils.UtilsField;
import com.hyll.Utils.UtilsMsg;
import com.hyll.ble.IBleCmd;
import com.hyll.export.UtilsDialog;
import com.tencent.connect.common.Constants;
import java.util.Timer;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;

/* loaded from: classes2.dex */
public class BleTD02 extends IBleCmd {
    static final int MODE_GET_RAND = 1;
    static final int MODE_SET_RAND = 2;
    static final int MODE_UNKNOWN = 0;
    static final int MODE_VALID = 3;
    static String _cmd = "";
    static int _crckey = 0;
    static String _paswd = "";
    static int _spaswd = 0;
    static String _trcd = "";
    public static boolean btencode = true;
    static String btfirm = "";
    static int btmode = 0;
    static String btrand = "";
    static String btrandkey = "";
    static String enbtfirm = "";
    static String enbtrand = "";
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
        String str = _paswd + "121212";
        _paswd = str;
        String strSubstring = str.substring(0, 6);
        _paswd = strSubstring;
        _paswd = Hex.printHexString(strSubstring.getBytes());
        _spaswd = 255;
        _crckey = 23205;
        return 0;
    }

    @Override // com.hyll.ble.IBleCmd
    public synchronized void sendCmd(CmdRequest cmdRequest) {
        checkThread();
        if (btmode == 3 && BluetoothControl.isConnected()) {
            this._req = cmdRequest;
            String cmd = getCmd(cmdRequest._trcd, cmdRequest._keys);
            long jCurrentTimeMillis = System.currentTimeMillis();
            this._stime = jCurrentTimeMillis;
            this._thtime = jCurrentTimeMillis + 2000;
            ControllerHelper.addLoadingText("lang.tips.command");
            ControllerHelper.addLoadingText("lang.tips.conn_tcp");
            ControllerHelper.addLoadingText("lang.tips.request");
            ControllerHelper.addLoadingText("lang.tips.wait_srv");
            BluetoothControl.sendCfg(cmd);
            ControllerHelper.addLoadingText("lang.tips.response");
            return;
        }
        if (cmdRequest._hb != null) {
            cmdRequest._hb.sendEmptyMessage(0);
        }
        this._req = null;
    }

    public String cmdValid(String str) {
        return getCmd("30", str, btencode);
    }

    @Override // com.hyll.ble.IBleCmd
    public void sendValid() {
        int i = btmode;
        if (i < 3 && i != 0) {
            if (_spaswd == 0) {
                sendSetPaswd();
            } else {
                BluetoothControl.sendCfg(cmdValid(_paswd));
            }
            gsi++;
        }
        checkThread();
    }

    String cmdSetPaswd(String str) {
        return getCmd("31", str, btencode);
    }

    void sendSetPaswd() {
        BluetoothControl.sendCfg(cmdValid("313233343536"));
        SystemClock.sleep(100L);
        BluetoothControl.sendCfg(cmdSetPaswd(_paswd));
    }

    @Override // com.hyll.ble.IBleCmd
    public void setConnect(boolean z) {
        if (!z) {
            btmode = 0;
            UtilsField.updateBtSt();
            clear();
            return;
        }
        btmode = 1;
        getkey();
        checkThread();
        sendValid();
        UtilsField.curdev();
        UtilsApp.gsBtCtrl();
        if (!BluetoothControl.isBound(UtilsField.tid())) {
            BluetoothControl.sendCfg(getCmd("1A", ErrorCode.SUCCESS, btencode));
            new Handler(Looper.getMainLooper()).postDelayed(new Runnable() { // from class: com.hyll.ble.BleTD02.1
                @Override // java.lang.Runnable
                public void run() {
                    BluetoothControl.sendCfg(BleTD02.this.getCmd("1A", "010000", BleTD02.btencode));
                }
            }, 900L);
            new Handler(Looper.getMainLooper()).postDelayed(new Runnable() { // from class: com.hyll.ble.BleTD02.2
                @Override // java.lang.Runnable
                public void run() {
                    UtilsApp.gsBtCtrl().createBond();
                }
            }, 2000L);
            checkDelay(15);
        }
        UtilsField.updateBtSt();
    }

    public void checkDelay(final int i) {
        new Handler(Looper.getMainLooper()).postDelayed(new Runnable() { // from class: com.hyll.ble.BleTD02.3
            @Override // java.lang.Runnable
            public void run() {
                UtilsApp.gsBtCtrl();
                if (BluetoothControl.isBound(UtilsField.tid())) {
                    BluetoothControl.disconnect();
                    return;
                }
                int i2 = i;
                if (i2 - 1 > 0) {
                    BleTD02.this.checkDelay(i2 - 1);
                }
            }
        }, 1000L);
    }

    @Override // com.hyll.ble.IBleCmd
    public synchronized boolean onRecvice(String str) {
        if (this.mlen > 0) {
            this.buf += str;
        } else {
            this.buf += str;
            while (this.buf.length() >= 6 && (!this.buf.substring(0, 2).equals("FF") || !this.buf.substring(2, 4).equals("55"))) {
                this.buf = this.buf.substring(2);
            }
            if (this.buf.length() >= 6) {
                this.mlen = (Integer.parseInt(this.buf.substring(4, 6), 16) * 2) + 8;
            }
        }
        if (this.mlen <= 0) {
            return false;
        }
        if (this.buf.length() < this.mlen) {
            return false;
        }
        onMessage();
        return true;
    }

    public void parserStatusSt(IBleCmd.BtMsg btMsg) {
        TreeNode treeNodeCurdev = UtilsField.curdev();
        TreeNode treeNode = new TreeNode();
        if (treeNodeCurdev == null || btMsg.msg.length() < 12) {
            return;
        }
        treeNode.copy(treeNodeCurdev.node("lloc"));
        treeNode.set("st", btMsg.msg.substring(0, 8));
        treeNode.set("temp", Integer.parseInt(btMsg.msg.substring(8, 10), 16) + "");
        treeNode.set("volt", Integer.parseInt(btMsg.msg.substring(10, 12), 16) + "");
        treeNode.set("fmvolt", UtilsField.getStVoltStr(treeNode));
        UtilsField.parseTDStatus(treeNode);
        SendTcpStatus.onStatusBt(treeNode);
    }

    public void parserStatus60(IBleCmd.BtMsg btMsg) throws NumberFormatException {
        TreeNode treeNodeCurdev = UtilsField.curdev();
        TreeNode treeNode = new TreeNode();
        Hex.hex2char(btMsg.msg);
        if (treeNodeCurdev == null || btMsg.msg.length() < 4) {
            return;
        }
        treeNode.copy(treeNodeCurdev.node("lloc"));
        if (!btMsg.msg.substring(0, 4).equals("FFFF") && !btMsg.msg.substring(0, 4).equals("0000")) {
            treeNode.set("volt", Integer.parseInt(btMsg.msg.substring(2, 4) + btMsg.msg.substring(0, 2), 16) + "");
            treeNode.set("fmvolt", UtilsField.getStVoltStr(treeNode));
        }
        treeNode.set("st", btMsg.msg.substring(4, 12));
        UtilsField.parseTDStatus(treeNode);
        String str = treeNodeCurdev.get("lloc.dinfo");
        DataHelper.setcfg("config.devcfg.303538", Integer.parseInt(btMsg.msg.substring(12, 14), 16) + "");
        DataHelper.setcfg("config.devcfg.303530", Integer.parseInt(btMsg.msg.substring(14, 16), 16) + "");
        DataHelper.setcfg("config.devcfg.30341B", Integer.parseInt(btMsg.msg.substring(16, 18), 16) + "");
        try {
            int i = Integer.parseInt(btMsg.msg.substring(20, 22), 16);
            DataHelper.setcfg("config.devcfg.303539", Integer.parseInt(btMsg.msg.substring(18, 20), 16) + "");
            String str2 = "1";
            DataHelper.setcfg("config.devcfg.30341C", (i & 1) > 0 ? "1" : "0");
            if ((2 & i) <= 0) {
                str2 = "0";
            }
            DataHelper.setcfg("config.devcfg.303436", str2);
        } catch (RuntimeException unused) {
        }
        if (!str.equals(treeNodeCurdev.get("lloc.dinfo"))) {
            UtilsApp.gsSwap().set("device.dinfo", treeNodeCurdev.get("lloc.dinfo"));
            CmdHelper.callAction("actions.device.303902_slient_swap", -1, "");
        }
        Log.e("devcfgupd", "30341B:" + Integer.parseInt(btMsg.msg.substring(16, 18), 16) + "  303538 " + btMsg.msg.substring(12, 14));
        SendTcpStatus.onStatusBt(treeNode);
    }

    public void parserStatus(IBleCmd.BtMsg btMsg) {
        TreeNode treeNodeCurdev = UtilsField.curdev();
        TreeNode treeNode = new TreeNode();
        Hex.hex2char(btMsg.msg);
        if (treeNodeCurdev == null || btMsg.msg.length() < 4) {
            return;
        }
        treeNode.copy(treeNodeCurdev.node("lloc"));
        if (btMsg.type.equals("02")) {
            if (btMsg.msg.substring(0, 2).equals("00")) {
                treeNode.set("lockst", "1");
                treeNode.set("vcl_ant", "1");
            } else {
                treeNode.set("lockst", "0");
                treeNode.set("vcl_ant", "0");
            }
        } else if (btMsg.type.equals("06")) {
            if (btMsg.msg.substring(0, 2).equals("00")) {
                treeNode.set("acc", "0");
                treeNode.set("eng", "0");
            } else {
                treeNode.set("acc", "1");
                treeNode.set("eng", "1");
            }
        } else if (btMsg.type.equals(Constants.VIA_REPORT_TYPE_SHARE_TO_QQ)) {
            if (btMsg.msg.substring(0, 2).equals("00")) {
                treeNode.set("trunk", "0");
            } else {
                treeNode.set("trunk", "1");
            }
        }
        SendTcpStatus.onStatusBt(treeNode);
    }

    public void onMessage() throws NumberFormatException {
        IBleCmd.BtMsg btMsg = new IBleCmd.BtMsg();
        TreeNode treeNode = new TreeNode();
        CmdRequest cmdRequest = this._req;
        TreeNode treeNodeCurdev = UtilsField.curdev();
        if (!getResponse(btMsg) || btMsg.trcd == null || btMsg.type == null) {
            return;
        }
        if (btMsg.type.equals("1F")) {
            _spaswd = 0;
            btmode = 2;
            return;
        }
        if (btMsg.type.equals("30")) {
            btmode = 3;
            UtilsField.setBtOnline(UtilsField.tid(), true);
            return;
        }
        if (btMsg.type.equals("31")) {
            _spaswd = 1;
            sendValid();
            return;
        }
        if (btMsg.type.equals("8F")) {
            parserStatusSt(btMsg);
            return;
        }
        if (btMsg.type.equals("60")) {
            parserStatus60(btMsg);
            return;
        }
        if (btMsg.type.equals("50")) {
            if (cmdRequest != null) {
                try {
                    String[] strArrSplit = Hex.hexStringToString(btMsg.msg).split(",");
                    if (strArrSplit.length == 3) {
                        treeNode.set("body.apn", strArrSplit[0]);
                        treeNode.set("body.usr", strArrSplit[1]);
                        treeNode.set("body.pwd", strArrSplit[2]);
                    }
                    treeNode.set("req_rsp", "1");
                    UtilsField.setRetCode(treeNode, ErrorCode.SUCCESS);
                    CmdHelper.sendMessage(cmdRequest._slot, 0, treeNode);
                    this._req = null;
                } catch (NullPointerException unused) {
                }
                UtilsDialog.hideWaiting();
                return;
            }
            return;
        }
        if (btMsg.type.equals(Constants.VIA_REPORT_TYPE_START_GROUP)) {
            if (cmdRequest != null) {
                try {
                    UtilsField.setRetCode(treeNode, ErrorCode.SUCCESS);
                    CmdHelper.sendMessage(cmdRequest._slot, 0, treeNode);
                    this._req = null;
                    UtilsApp.getCfg().set("303538", cmdRequest._bleparm);
                    DataHelper.setcfg("config.devcfg.303538", cmdRequest._bleparm);
                    UtilsApp.gsSwap().set("device.dinfo", treeNodeCurdev.get("lloc.dinfo"));
                    CmdHelper.callAction("actions.device.303902_slient_swap", -1, "");
                } catch (NullPointerException unused2) {
                }
                UtilsDialog.hideWaiting();
                return;
            }
            return;
        }
        if (btMsg.type.equals("1C")) {
            if (cmdRequest != null) {
                try {
                    UtilsField.setRetCode(treeNode, ErrorCode.SUCCESS);
                    CmdHelper.sendMessage(cmdRequest._slot, 0, treeNode);
                    this._req = null;
                    UtilsApp.getCfg().set("303436", cmdRequest._bleparm);
                    DataHelper.setcfg("config.devcfg.303436", cmdRequest._bleparm);
                    UtilsApp.gsSwap().set("device.dinfo", treeNodeCurdev.get("lloc.dinfo"));
                    CmdHelper.callAction("actions.device.303902_slient_swap", -1, "");
                } catch (NullPointerException unused3) {
                }
                UtilsDialog.hideWaiting();
                return;
            }
            return;
        }
        if (btMsg.type.equals("18")) {
            if (cmdRequest != null) {
                try {
                    UtilsField.setRetCode(treeNode, ErrorCode.SUCCESS);
                    CmdHelper.sendMessage(cmdRequest._slot, 0, treeNode);
                    this._req = null;
                    UtilsApp.getCfg().set("303530", cmdRequest._bleparm);
                    DataHelper.setcfg("config.devcfg.303530", cmdRequest._bleparm);
                    UtilsApp.gsSwap().set("device.dinfo", treeNodeCurdev.get("lloc.dinfo"));
                    CmdHelper.callAction("actions.device.303902_slient_swap", -1, "");
                } catch (NullPointerException unused4) {
                }
                UtilsDialog.hideWaiting();
                return;
            }
            return;
        }
        if (btMsg.type.equals(Constants.VIA_ACT_TYPE_NINETEEN)) {
            if (cmdRequest != null) {
                try {
                    UtilsField.setRetCode(treeNode, ErrorCode.SUCCESS);
                    CmdHelper.sendMessage(cmdRequest._slot, 0, treeNode);
                    this._req = null;
                    UtilsApp.getCfg().set("30341B", cmdRequest._bleparm);
                    DataHelper.setcfg("config.devcfg.30341B", cmdRequest._bleparm);
                    UtilsApp.gsSwap().set("device.dinfo", treeNodeCurdev.get("lloc.dinfo"));
                    CmdHelper.callAction("actions.device.303902_slient_swap", -1, "");
                } catch (NullPointerException unused5) {
                }
                UtilsDialog.hideWaiting();
                return;
            }
            return;
        }
        if (!btMsg.type.equals("1B")) {
            if (cmdRequest != null) {
                try {
                    UtilsField.setRetCode(treeNode, ErrorCode.SUCCESS);
                    CmdHelper.sendMessage(cmdRequest._slot, 0, treeNode);
                    parserStatus(btMsg);
                    this._req = null;
                } catch (NullPointerException unused6) {
                }
                UtilsDialog.hideWaiting();
            }
            parserStatus(btMsg);
            return;
        }
        if (cmdRequest != null) {
            try {
                UtilsField.setRetCode(treeNode, ErrorCode.SUCCESS);
                CmdHelper.sendMessage(cmdRequest._slot, 0, treeNode);
                this._req = null;
                UtilsApp.getCfg().set("303539", cmdRequest._bleparm);
                DataHelper.setcfg("config.devcfg.303539", cmdRequest._bleparm);
                UtilsApp.gsSwap().set("device.dinfo", treeNodeCurdev.get("lloc.dinfo"));
                CmdHelper.callAction("actions.device.303902_slient_swap", -1, "");
            } catch (NullPointerException unused7) {
            }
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
        if (str.length() < 16) {
            return false;
        }
        if (chkRsp(str)) {
            btMsg.type = str.substring(6, 8);
            btMsg.msg = str.substring(8, str.length() - 6);
            btMsg.trcd = btMsg.type;
            if (btMsg.msg != null) {
                return true;
            }
            btMsg.msg = "";
            return true;
        }
        Log.e("lzhBLECY002", "invalid response:" + str);
        return false;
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

    public void sendQuery() {
        BluetoothControl.sendCfg(getCmd("60", ErrorCode.SUCCESS, btencode));
    }

    @Override // com.hyll.ble.IBleCmd
    public void checkThread() {
        runThread();
    }

    public synchronized void runThread() {
        this._validseq++;
        this._stimer = System.currentTimeMillis();
        if (BluetoothControl.isConnected()) {
            if (btmode < 3) {
                if (this._validseq % 4 == 0) {
                    sendValid();
                }
            } else if (this._validseq % 10 == 0) {
                sendQuery();
            }
            if (this._validseq % 2 == 0) {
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
                } else if (j > cmdRequest._expire - 3) {
                    UtilsDialog.hideWaiting();
                    UtilsMsg.response(this._req._slot, this._req._mode, ErrorCode.EX_BT_READ_TIMEOUT);
                    this._req = null;
                }
            }
        } catch (Exception unused) {
            UtilsDialog.hideWaiting();
        }
    }

    public String getCmd(String str, String str2, boolean z) {
        int length = str2.length() / 2;
        int i = gsSequence + 1;
        gsSequence = i;
        if (i > 255) {
            gsSequence = 0;
        }
        String str3 = String.format("FF55%02X%s%s", Integer.valueOf(length + 0 + 4), str, str2);
        try {
            String str4 = String.format("%04X", Integer.valueOf(do_crc_16(Hex.hex2char(str3), _crckey)));
            String str5 = str3 + str4.substring(2, 4) + str4.substring(0, 2);
            char[] cArrHex2char = Hex.hex2char(str5);
            int length2 = cArrHex2char.length;
            int i2 = 0;
            for (int i3 = 2; i3 < length2; i3++) {
                i2 += cArrHex2char[i3];
            }
            return String.format("%s%02X00", str5, Integer.valueOf(i2 % 256));
        } catch (Exception e) {
            e.printStackTrace();
            return "";
        }
    }

    public void sendUnlock() {
        cmdUnLock("");
    }

    public String cmdLock(String str) {
        return getCmd("01", ErrorCode.SUCCESS, btencode);
    }

    public String cmdUnLock(String str) {
        return getCmd("01", "010000", btencode);
    }

    public String cmdTrunkClose() {
        return getCmd(Constants.VIA_REPORT_TYPE_SET_AVATAR, "00080000", btencode);
    }

    public String cmdStart(String str) {
        String str2;
        TreeNode treeNodeCurdev = UtilsField.curdev();
        if (treeNodeCurdev != null) {
            treeNodeCurdev.get("stopdelay");
            str2 = String.format(TimeModel.ZERO_LEADING_NUMBER_FORMAT, Integer.valueOf(treeNodeCurdev.getInt("stopdelay")));
        } else {
            str2 = "30";
        }
        return getCmd("05", "01" + (str2.equals("00") ? "30" : str2) + "B0", btencode);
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
        return cmdUnLock("01000000");
    }

    @Override // com.hyll.ble.IBleCmd
    public String getCmd(String str, TreeNode treeNode) {
        String cmd;
        if (str.equals("303130")) {
            cmd = getCmd(Constants.VIA_REPORT_TYPE_SHARE_TO_QQ, ErrorCode.SUCCESS, btencode);
            CmdRequest cmdRequest = this._req;
            if (cmdRequest != null) {
                cmdRequest._seq = Constants.VIA_REPORT_TYPE_SHARE_TO_QQ;
            }
        } else if (str.equals("303131")) {
            cmd = getCmd(Constants.VIA_REPORT_TYPE_SHARE_TO_QQ, "010000", btencode);
            CmdRequest cmdRequest2 = this._req;
            if (cmdRequest2 != null) {
                cmdRequest2._seq = Constants.VIA_REPORT_TYPE_SHARE_TO_QQ;
            }
        } else if (str.equals("303101")) {
            cmd = getCmd(Constants.VIA_REPORT_TYPE_SHARE_TO_QZONE, ErrorCode.SUCCESS, btencode);
            CmdRequest cmdRequest3 = this._req;
            if (cmdRequest3 != null) {
                cmdRequest3._seq = Constants.VIA_REPORT_TYPE_SHARE_TO_QZONE;
            }
        } else if (str.equals("303124")) {
            cmd = getCmd("05", "0000B0", btencode);
            CmdRequest cmdRequest4 = this._req;
            if (cmdRequest4 != null) {
                cmdRequest4._seq = "06";
            }
        } else if (str.equals("303125")) {
            cmd = getCmd("05", "0000B0", btencode);
            CmdRequest cmdRequest5 = this._req;
            if (cmdRequest5 != null) {
                cmdRequest5._seq = "06";
            }
        } else if (str.equals("303126")) {
            cmd = getCmd("05", "0000B0", btencode);
            CmdRequest cmdRequest6 = this._req;
            if (cmdRequest6 != null) {
                cmdRequest6._seq = "06";
            }
        } else if (str.equals("303127")) {
            cmd = getCmd("05", "0000B0", btencode);
            CmdRequest cmdRequest7 = this._req;
            if (cmdRequest7 != null) {
                cmdRequest7._seq = "06";
            }
        } else if (str.equals("303120")) {
            cmd = cmdStart("020000");
            CmdRequest cmdRequest8 = this._req;
            if (cmdRequest8 != null) {
                cmdRequest8._seq = "06";
            }
        } else if (str.equals("303121")) {
            cmd = cmdStart("030000");
            CmdRequest cmdRequest9 = this._req;
            if (cmdRequest9 != null) {
                cmdRequest9._seq = "06";
            }
        } else if (str.equals("303122")) {
            cmd = cmdStart("070000");
            CmdRequest cmdRequest10 = this._req;
            if (cmdRequest10 != null) {
                cmdRequest10._seq = "06";
            }
        } else if (str.equals("303103")) {
            cmd = getCmd(Constants.VIA_REPORT_TYPE_START_WAP, ErrorCode.SUCCESS, btencode);
            CmdRequest cmdRequest11 = this._req;
            if (cmdRequest11 != null) {
                cmdRequest11._seq = "02";
            }
        } else if (str.equals("303110")) {
            cmd = getCmd("01", ErrorCode.SUCCESS, btencode);
            CmdRequest cmdRequest12 = this._req;
            if (cmdRequest12 != null) {
                cmdRequest12._seq = "02";
            }
        } else if (str.equals("303111")) {
            cmd = getCmd("01", ErrorCode.SUCCESS, btencode);
            CmdRequest cmdRequest13 = this._req;
            if (cmdRequest13 != null) {
                cmdRequest13._seq = "02";
            }
        } else if (str.equals("303115")) {
            cmd = getCmd("01", "010000", btencode);
            CmdRequest cmdRequest14 = this._req;
            if (cmdRequest14 != null) {
                cmdRequest14._seq = "02";
            }
        } else if (str.equals("303116")) {
            cmd = getCmd("01", "010000", btencode);
            CmdRequest cmdRequest15 = this._req;
            if (cmdRequest15 != null) {
                cmdRequest15._seq = "02";
            }
        } else if (str.equals("303343")) {
            cmd = treeNode.get("operator").equals("1") ? getCmd("51", Hex.bytesToHexString((treeNode.get("apn") + "," + treeNode.get("usr") + "," + treeNode.get("pwd")).getBytes()), btencode) : getCmd("50", ErrorCode.SUCCESS, btencode);
        } else if (str.equals("303457")) {
            cmd = getCmd("1A", "010000", btencode);
        } else if (str.equals("303458")) {
            cmd = getCmd("1A", ErrorCode.SUCCESS, btencode);
        } else if (str.equals("303461")) {
            this._req._bleparm = treeNode.get("btpkerate");
            cmd = getCmd(Constants.VIA_ACT_TYPE_NINETEEN, String.format("%02X", Integer.valueOf(treeNode.getInt("btpkerate"))) + "0000", btencode);
        } else if (str.equals("30313C")) {
            cmd = getCmd(Constants.VIA_REPORT_TYPE_START_GROUP, ErrorCode.SUCCESS, btencode);
        } else if (str.equals("30313D")) {
            cmd = getCmd(Constants.VIA_REPORT_TYPE_START_GROUP, "050000", btencode);
        } else if (str.equals("303147")) {
            cmd = getCmd(Constants.VIA_REPORT_TYPE_WPA_STATE, "010000", btencode);
        } else if (str.equals("303148")) {
            cmd = getCmd(Constants.VIA_REPORT_TYPE_WPA_STATE, ErrorCode.SUCCESS, btencode);
        } else if (str.equals("303436")) {
            this._req._bleparm = treeNode.get("303436");
            cmd = getCmd("1C", String.format("%02X", Integer.valueOf(treeNode.getInt("303436"))) + "0000", btencode);
        } else if (str.equals("303530")) {
            this._req._bleparm = treeNode.get("303530");
            cmd = getCmd("18", String.format("%02X", Integer.valueOf(treeNode.getInt("303530"))) + "0000", btencode);
        } else if (str.equals("303538")) {
            this._req._bleparm = treeNode.get("303538");
            cmd = getCmd(Constants.VIA_REPORT_TYPE_START_GROUP, String.format("%02X", Integer.valueOf(treeNode.getInt("303538"))) + "0000", btencode);
        } else if (str.equals("303539")) {
            this._req._bleparm = treeNode.get("303539");
            cmd = getCmd("1B", String.format("%02X", Integer.valueOf(treeNode.getInt("303539"))) + "0000", btencode);
        } else {
            cmd = "";
        }
        cmd.isEmpty();
        return cmd;
    }
}
