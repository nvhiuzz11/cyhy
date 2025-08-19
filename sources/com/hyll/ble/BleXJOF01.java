package com.hyll.ble;

import android.os.Handler;
import android.os.Looper;
import android.os.Message;
import android.util.Log;
import com.alipay.sdk.m.p0.b;
import com.autonavi.base.amap.mapcore.tools.GLMapStaticValue;
import com.google.android.material.timepicker.TimeModel;
import com.hyll.Cmd.ActionBleSync;
import com.hyll.Cmd.CmdHelper;
import com.hyll.Cmd.CmdRequest;
import com.hyll.Cmd.SendTcpStatus;
import com.hyll.Controller.UnLockController;
import com.hyll.Data.DataHelper;
import com.hyll.Utils.ErrorCode;
import com.hyll.Utils.Hex;
import com.hyll.Utils.MediaUtil;
import com.hyll.Utils.MyApplication;
import com.hyll.Utils.Password;
import com.hyll.Utils.SpUtil;
import com.hyll.Utils.ToastUtil;
import com.hyll.Utils.TreeNode;
import com.hyll.Utils.UtilsApp;
import com.hyll.Utils.UtilsBt;
import com.hyll.Utils.UtilsField;
import com.hyll.Utils.UtilsMsg;
import com.hyll.ble.IBleCmd;
import com.hyll.export.UtilsDialog;
import com.lzy.okgo.OkGo;
import com.tencent.connect.common.Constants;
import java.security.InvalidKeyException;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Timer;
import java.util.TreeMap;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;
import javax.crypto.BadPaddingException;
import javax.crypto.IllegalBlockSizeException;
import javax.crypto.NoSuchPaddingException;
import org.altbeacon.beacon.logging.LogManager;
import org.altbeacon.beacon.service.RangedBeacon;

/* loaded from: classes2.dex */
public class BleXJOF01 extends IBleCmd {
    static final int MODE_GET_RAND = 1;
    static final int MODE_SET_RAND = 2;
    static final int MODE_UNKNOWN = 0;
    static final int MODE_VALID = 3;
    static String _bt_mod_name = "";
    public static boolean btencode = true;
    static int btmode = 0;
    static String btrand = "";
    static int gsSequence;
    static int gsi;
    long _contime;
    int _init;
    CmdRequest _req;
    String _setpaswd;
    char _spaswd;
    long _stime;
    private long _stimer;
    CmdRequest _swapreq;
    long _thtime;
    private Timer _timer;
    String _uuid;
    String buf;
    private Lock _cmdlock = new ReentrantLock();
    private Lock _seqlock = new ReentrantLock();
    final String gsFill = "00000000000000000000000000000000";
    int mlen = 0;
    String _paswd = "";
    int _clrlock = 0;
    int _recheck = 0;
    List<String> _cmds = new ArrayList();
    Map<String, String> _cmdrsp = new TreeMap();
    long _packseq = 1;
    String _defpaswd = "";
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

    @Override // com.hyll.ble.IBleCmd
    public void sendCmd(CmdRequest cmdRequest) {
        checkThread();
        if (btmode != 3 || !BluetoothControl.isConnected()) {
            if (cmdRequest._hb != null) {
                TreeNode treeNode = new TreeNode();
                treeNode.clear();
                UtilsField.setRetCode(treeNode, ErrorCode.EX_BT_CONNECT);
                Message message = new Message();
                message.what = 0;
                message.obj = treeNode.toJson();
                cmdRequest._hb.sendMessage(message);
            }
            this._req = null;
            return;
        }
        String str = "";
        if (cmdRequest._trcd.equals("303420") || cmdRequest._trcd.equals("303402")) {
            this._cmds.clear();
            this._cmdrsp.clear();
            this._cmds = getCmdSwap(cmdRequest._trcd, cmdRequest._keys);
            this._swapreq = cmdRequest;
            cmdRequest._expire = System.currentTimeMillis();
            for (int i = 0; i < this._cmds.size(); i++) {
                this._swapreq._expire += 2500;
                str = str + this._cmds.get(i);
            }
            BluetoothControl.sendCfg(str);
            return;
        }
        this._cmdlock.lock();
        long jCurrentTimeMillis = System.currentTimeMillis();
        this._stime = jCurrentTimeMillis;
        this._thtime = jCurrentTimeMillis + RangedBeacon.DEFAULT_MAX_TRACKING_AGE;
        this._req = cmdRequest;
        cmdRequest._seq = "";
        String cmd = getCmd(cmdRequest._trcd, cmdRequest._keys);
        if (cmd.isEmpty()) {
            if (!cmdRequest._trcd.equals("303330")) {
                TreeNode treeNode2 = new TreeNode();
                UtilsField.setRetCode(treeNode2, ErrorCode.EX_BT_NOT_SUPPORT);
                CmdHelper.sendMessage(cmdRequest._slot, 0, treeNode2);
            }
            this._req = null;
            return;
        }
        if (!cmd.equals("-")) {
            BluetoothControl.sendCfg(cmd);
        }
        this._cmdlock.unlock();
    }

    public List<String> getCmdSwap(String str, TreeNode treeNode) {
        String str2;
        String strSubstring;
        ArrayList arrayList = new ArrayList();
        if (str.equals("303420")) {
            String str3 = treeNode.get("addr") + treeNode.get(b.d);
            String str4 = treeNode.get("operator").equals("1") ? String.format("EF%02X57", Integer.valueOf((str3.length() / 2) + 1)) + str3 : String.format("EF%02X52", Integer.valueOf((treeNode.get("addr").length() / 2) + 1)) + treeNode.get("addr");
            int length = (str4.length() / 24) + (str4.length() % 24 > 0 ? 1 : 0);
            int i = 1;
            while (!str4.isEmpty()) {
                if (str4.length() > 24) {
                    String strSubstring2 = str4.substring(0, 24);
                    strSubstring = str4.substring(24);
                    str2 = strSubstring2;
                } else {
                    str2 = str4;
                    strSubstring = "";
                }
                arrayList.add(getCmds("E0", this._packseq, length, i, str2, false));
                i++;
                str4 = strSubstring;
            }
        } else if (str.equals("303402")) {
            arrayList.add(getCmds("E0", this._packseq, 1, 1, String.format("EF%02X3F", 1), false));
        }
        return arrayList;
    }

    private String getCmds(String str, long j, int i, int i2, String str2, boolean z) throws BadPaddingException, NoSuchPaddingException, IllegalBlockSizeException, NoSuchAlgorithmException, InvalidKeyException {
        String str3;
        UtilsField.btkey(null);
        String strSubstring = (String.format("%02X%02X%02X", Integer.valueOf(i), Integer.valueOf(i2), Integer.valueOf(str2.length() / 2)) + str2 + "0000000000000000000000000000").substring(0, 30);
        CmdRequest cmdRequest = this._swapreq;
        if (cmdRequest != null && (cmdRequest._seq == null || this._swapreq._seq.isEmpty())) {
            this._swapreq._seq = String.format("%02X", Long.valueOf(j));
        }
        String str4 = z ? String.format("FF12%s%02X%s", str, Long.valueOf(j), strSubstring) : String.format("FF00%s%02X%s", str, Long.valueOf(j), strSubstring);
        LogManager.i("EXTRA_DATA BLE Send", str4, new Object[0]);
        int i3 = 0;
        for (char c : Hex.hex2char(str4)) {
            i3 += c;
        }
        int i4 = i3 % 256;
        if (z) {
            String str5 = String.format("%02X%s", Long.valueOf(j), strSubstring);
            SpUtil.getInstance().setBtKey(btrand);
            String strBleenc = BleHelper.bleenc(str5);
            if (btmode < 3) {
                str3 = String.format("FF11%s%s", str, strBleenc);
            } else {
                str3 = String.format("FF12%s%s", str, strBleenc);
            }
        } else {
            str3 = String.format("FF00%s%02X%s", str, Long.valueOf(j), strSubstring);
        }
        return String.format("%s%02X", str3, Integer.valueOf(i4));
    }

    int getkey() {
        String strBtkey = UtilsField.btkey(UtilsField.tid());
        String str = "01" + UtilsBt.getPaswd(ErrorCode.SUCCESS);
        this._defpaswd = str;
        int i = this._recheck;
        if (i == 0 || i % 2 == 0) {
            this._paswd = "01" + strBtkey.substring(0, 28);
        } else {
            this._paswd = str;
        }
        return 0;
    }

    @Override // com.hyll.ble.IBleCmd
    public synchronized void sendValid() {
        int i = btmode;
        if (i < 3 && i != 0) {
            String str = this._paswd;
            if (str == null || str.isEmpty()) {
                getkey();
            }
            String str2 = this._paswd;
            if (str2 != null && !str2.isEmpty()) {
                BluetoothControl.sendCfg(getCmd("33", this._paswd, btencode));
            }
        }
    }

    public void sendDis() {
        BluetoothControl.sendCfg(getCmd("34", "0041", false));
    }

    @Override // com.hyll.ble.IBleCmd
    public void setConnect(boolean z) {
        if (!z) {
            btmode = 0;
            clear();
            UtilsField.updateBtSt();
        } else {
            btmode = 1;
            getkey();
            this._validseq = 0;
            sendValid();
            this._recheck++;
            UtilsField.updateBtSt();
        }
    }

    @Override // com.hyll.ble.IBleCmd
    public boolean onRecvice(String str) {
        this.buf += str;
        while (this.buf.length() >= 6) {
            if (this.mlen > 0 && ((this.buf.substring(0, 2).equals("FF") && (this.buf.substring(2, 4).equals("00") || this.buf.substring(2, 4).equals("01") || this.buf.substring(2, 4).equals("02") || this.buf.substring(2, 4).equals(Constants.VIA_REPORT_TYPE_SHARE_TO_QZONE) || this.buf.substring(2, 4).equals(Constants.VIA_REPORT_TYPE_SET_AVATAR))) || this.buf.substring(0, 4).equals("EE66"))) {
                if (this.buf.length() >= this.mlen) {
                    break;
                    break;
                }
                break;
            }
            while (this.buf.length() >= 6 && ((!this.buf.substring(0, 2).equals("FF") || (!this.buf.substring(2, 4).equals("00") && !this.buf.substring(2, 4).equals("01") && !this.buf.substring(2, 4).equals("02") && !this.buf.substring(2, 4).equals(Constants.VIA_REPORT_TYPE_SHARE_TO_QZONE) && !this.buf.substring(2, 4).equals(Constants.VIA_REPORT_TYPE_SET_AVATAR))) && !this.buf.substring(0, 4).equals("EE66"))) {
                this.buf = this.buf.substring(2);
            }
            if (this.buf.length() >= 6) {
                if (this.buf.startsWith("EE66")) {
                    this.mlen = (Integer.parseInt(this.buf.substring(4, 6), 16) * 2) + 6;
                } else {
                    this.mlen = 40;
                }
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
        char[] cArrHex2char = Hex.hex2char(btMsg.msg);
        if (treeNodeCurdev == null || btMsg.msg.length() < 10) {
            return;
        }
        treeNode.copy(treeNodeCurdev.node("lloc"));
        try {
            try {
                char c = cArrHex2char[0];
                String str = treeNode.get("vst");
                if (str.length() != 16 || str.equals("0000000000000000")) {
                    str = "0000001000000000";
                }
                treeNode.set("vst", btMsg.msg.substring(2, 8) + btMsg.msg.substring(10, 12) + btMsg.msg.substring(8, 10) + str.substring(10));
                String str2 = treeNode.get("gpsol");
                UtilsField.parseVstStatus(treeNode);
                treeNode.set("gpsol", str2);
                try {
                    if (!btMsg.msg.substring(12, 14).equals("FF")) {
                        treeNode.set("volt", Integer.parseInt(btMsg.msg.substring(12, 14), 16) + "");
                    }
                    if (!btMsg.msg.substring(14, 16).equals("FF")) {
                        treeNode.set("speed", Integer.parseInt(btMsg.msg.substring(14, 16), 16) + "");
                    }
                    if (!btMsg.msg.substring(16, 18).equals("FF")) {
                        treeNode.set("fuel", Integer.parseInt(btMsg.msg.substring(16, 18), 16) + "");
                    }
                    if (!btMsg.msg.substring(18, 24).equals("FFFFFF")) {
                        treeNode.set("mileage", Integer.parseInt(btMsg.msg.substring(18, 24), 16) + "");
                    }
                    if (!btMsg.msg.substring(26, 28).equals("FF")) {
                        treeNode.set("temp", (Integer.parseInt(btMsg.msg.substring(26, 28), 16) - 40) + "");
                        treeNode.set("fmtmp", UtilsField.getStTempStr(treeNode));
                    }
                } catch (Exception unused) {
                }
                treeNode.set("tid", UtilsField.tid());
                UtilsField.parseVstStatus(treeNode);
                SendTcpStatus.onStatusBt(treeNode);
            } catch (NullPointerException e) {
                e.printStackTrace();
            }
        } catch (Exception e2) {
            e2.printStackTrace();
        }
    }

    public void onMessage() {
        int i;
        int i2;
        int i3;
        int i4;
        int i5;
        int i6;
        int i7;
        int i8;
        int i9;
        int i10;
        IBleCmd.BtMsg btMsg = new IBleCmd.BtMsg();
        TreeNode treeNode = new TreeNode();
        TreeNode treeNodeCurdev = UtilsField.curdev();
        CmdRequest cmdRequest = this._req;
        if (!getResponse(btMsg) || btMsg.trcd == null || btMsg.type == null) {
            return;
        }
        if (btMsg.type.equals("69")) {
            parserStatus(btMsg);
            return;
        }
        String str = "";
        if (btMsg.type.equals("30")) {
            UtilsDialog.hideWaiting();
            this._cmdlock.lock();
            if (cmdRequest != null) {
                if (cmdRequest._hbs != null) {
                    cmdRequest._hbs.sendEmptyMessage(0);
                }
                cmdRequest._bleparm = "suc";
                treeNode.clear();
                UtilsField.setRetCode(treeNode, ErrorCode.SUCCESS);
                CmdHelper.sendMessage(cmdRequest._slot, 0, treeNode);
                this._req = null;
            }
            treeNodeCurdev.set("paswd", "");
            UtilsField.saveDevs();
            this._cmdlock.unlock();
            return;
        }
        if (btMsg.type.equals("33")) {
            if (btMsg.msg.substring(0, 2).equals("01")) {
                UtilsBt.setPaswd("");
                this._paswd = "";
                btmode = 2;
                return;
            }
            btrand = btMsg.trsq + btMsg.msg;
            btmode = 3;
            UtilsField.updateBtSt();
            if (this._paswd.equals(this._defpaswd)) {
                String strBtkey = UtilsField.btkey(UtilsField.tid());
                if (strBtkey.length() >= 28) {
                    String str2 = "01" + strBtkey.substring(0, 28);
                    this._paswd = str2;
                    BluetoothControl.sendCfg(getCmd("30", str2, btencode));
                }
            }
            this._recheck = 0;
            return;
        }
        if (btMsg.type.equals("37")) {
            UtilsDialog.hideWaiting();
            this._cmdlock.lock();
            if (cmdRequest != null) {
                if (cmdRequest._trcd.equals("303335")) {
                    treeNodeCurdev.set("tname", _bt_mod_name);
                    treeNodeCurdev.set("tid", _bt_mod_name);
                    UtilsField.saveDevs(null);
                }
                if (cmdRequest._hbs != null) {
                    cmdRequest._hbs.sendEmptyMessage(0);
                }
                cmdRequest._bleparm = "suc";
                treeNode.clear();
                UtilsField.setRetCode(treeNode, ErrorCode.SUCCESS);
                CmdHelper.sendMessage(cmdRequest._slot, 0, treeNode);
                this._req = null;
            }
            this._cmdlock.unlock();
            return;
        }
        if (btMsg.type.equals("39")) {
            BLESend._tmunlock = System.currentTimeMillis();
            if (cmdRequest != null) {
                if (cmdRequest._trcd.equals("303117")) {
                    BLESend._tmunlock = System.currentTimeMillis();
                    this.pkecmd = "";
                    return;
                } else if (cmdRequest._trcd.equals("303112")) {
                    BLESend._tmlock = System.currentTimeMillis();
                    this.pkecmd = "";
                    return;
                } else {
                    if (cmdRequest._trcd.equals("303119")) {
                        this.pkecmd = "";
                        return;
                    }
                    return;
                }
            }
            return;
        }
        if (btMsg.type.equals("38")) {
            UtilsDialog.hideWaiting();
            this._cmdlock.lock();
            if (cmdRequest != null) {
                if (cmdRequest._trcd.equals("303331")) {
                    MyApplication.getInstance().setBtIdle(System.currentTimeMillis() + OkGo.DEFAULT_MILLISECONDS);
                }
                if (cmdRequest._hbs != null) {
                    i10 = 0;
                    cmdRequest._hbs.sendEmptyMessage(0);
                } else {
                    i10 = 0;
                }
                cmdRequest._bleparm = "suc";
                treeNode.clear();
                UtilsField.setRetCode(treeNode, ErrorCode.SUCCESS);
                CmdHelper.sendMessage(cmdRequest._slot, i10, treeNode);
                this._req = null;
            }
            this._cmdlock.unlock();
            return;
        }
        if (btMsg.type.equals(Constants.VIA_REPORT_TYPE_SHARE_TO_QQ) || btMsg.type.equals(Constants.VIA_REPORT_TYPE_SHARE_TO_QZONE)) {
            UtilsDialog.hideWaiting();
            String strSubstring = btMsg.msg.substring(0, 2);
            try {
                if (strSubstring.equals("00") && btMsg.msg.length() >= 14) {
                    treeNode.set("body.btpke", btMsg.msg.substring(2, 4).equals("00") ? "0" : "1");
                    treeNode.set("body.btpkerate", Integer.parseInt(btMsg.msg.substring(4, 6), 16) + "");
                    treeNode.set("body.rssi_unlock", Integer.parseInt(btMsg.msg.substring(6, 8), 16) + "");
                    treeNode.set("body.rssi_lock", Integer.parseInt(btMsg.msg.substring(8, 10), 16) + "");
                    treeNode.set("body.key_303130", Integer.parseInt(btMsg.msg.substring(10, 12), 16) + "");
                    treeNode.set("body.key_powdey", Integer.parseInt(btMsg.msg.substring(12, 14), 16) + "");
                }
            } catch (Exception unused) {
            }
            if (cmdRequest != null) {
                treeNode.set("req_rsp", "1");
                UtilsField.setRetCode(treeNode, ErrorCode.SUCCESS);
                CmdHelper.sendMessage(cmdRequest._slot, 0, treeNode);
                ActionBleSync.addResponse(cmdRequest._trcd, strSubstring);
                this._req = null;
                return;
            }
            return;
        }
        if (btMsg.type.equals("3F")) {
            if (cmdRequest != null) {
                if (cmdRequest._hbs != null) {
                    i9 = 0;
                    cmdRequest._hbs.sendEmptyMessage(0);
                } else {
                    i9 = 0;
                }
                cmdRequest._bleparm = "suc";
                treeNode.clear();
                UtilsField.setRetCode(treeNode, ErrorCode.SUCCESS);
                CmdHelper.sendMessage(cmdRequest._slot, i9, treeNode);
                UtilsDialog.hideWaiting();
                new Handler(Looper.getMainLooper()).postDelayed(new Runnable() { // from class: com.hyll.ble.BleXJOF01.1
                    @Override // java.lang.Runnable
                    public void run() {
                        try {
                            UtilsApp.gsBtCtrl().createBond();
                        } catch (RuntimeException unused2) {
                        }
                    }
                }, 1000L);
                return;
            }
            return;
        }
        if (btMsg.type.equals("35")) {
            this._cmdlock.lock();
            if (cmdRequest != null) {
                if (cmdRequest._seq == null && btMsg.trcd.equals("35")) {
                    if (cmdRequest._hbs != null) {
                        i8 = 0;
                        cmdRequest._hbs.sendEmptyMessage(0);
                    } else {
                        i8 = 0;
                    }
                    cmdRequest._bleparm = "suc";
                    treeNode.clear();
                    UtilsField.setRetCode(treeNode, ErrorCode.SUCCESS);
                    CmdHelper.sendMessage(cmdRequest._slot, i8, treeNode);
                    this._req = null;
                    UtilsDialog.hideWaiting();
                } else if (cmdRequest != null && cmdRequest._seq.equals(btMsg.trsq)) {
                    if (cmdRequest._hbs != null) {
                        i7 = 0;
                        cmdRequest._hbs.sendEmptyMessage(0);
                    } else {
                        i7 = 0;
                    }
                    cmdRequest._bleparm = "suc";
                    treeNode.clear();
                    UtilsField.setRetCode(treeNode, ErrorCode.SUCCESS);
                    CmdHelper.sendMessage(cmdRequest._slot, i7, treeNode);
                    this._req = null;
                    UtilsDialog.hideWaiting();
                } else {
                    UtilsDialog.hideWaiting();
                }
            }
            this._cmdlock.unlock();
            return;
        }
        if (btMsg.type.equals("34")) {
            if (cmdRequest == null || btMsg.msg.length() < 6 || !btMsg.msg.substring(0, 4).equals("FFFF")) {
                return;
            }
            UtilsApp.gsIbeacon().setHostRssi(Integer.parseInt(btMsg.msg.substring(4, 6), 16));
            UtilsDialog.hideWaiting();
            this._req = null;
            return;
        }
        if (btMsg.type.equals("3C")) {
            if (cmdRequest == null || !cmdRequest._trcd.startsWith("30316")) {
                return;
            }
            treeNode.clear();
            String strSubstring2 = btMsg.msg.substring(2, 4);
            String strSubstring3 = btMsg.msg.substring(4, 6);
            if (strSubstring2.equals("01")) {
                if (strSubstring3.equals("FF")) {
                    treeNode.set("body.idx", strSubstring3);
                    UtilsField.setRetCode(treeNode, ErrorCode.SE_NFC_LEARN_FAILED);
                    MediaUtil.onCommand(cmdRequest._trcd);
                } else {
                    treeNode.set("body.idx", strSubstring3);
                    UtilsField.setRetCode(treeNode, ErrorCode.SUCCESS);
                    MediaUtil.onCommand(cmdRequest._trcd);
                }
            } else if (strSubstring2.equals("FF")) {
                UtilsField.setRetCode(treeNode, ErrorCode.SE_NFC_LUARN_TIMEOUT);
                MediaUtil.onCommand(cmdRequest._trcd);
            } else if (strSubstring2.equals("02")) {
                treeNode.set("body.idx", strSubstring3);
                UtilsField.setRetCode(treeNode, ErrorCode.SUCCESS);
                MediaUtil.onCommand(cmdRequest._trcd);
            } else if (strSubstring2.equals("F2")) {
                treeNode.set("body.idx", strSubstring3);
                UtilsField.setRetCode(treeNode, ErrorCode.SE_NFC_DELETE_FAILED);
                MediaUtil.onCommand(cmdRequest._trcd);
            } else if (strSubstring2.equals("04")) {
                treeNode.set("body.st", strSubstring3);
                treeNode.set("sys_head.code", cmdRequest._trcd);
                UtilsField.setRetCode(treeNode, ErrorCode.SUCCESS);
                MediaUtil.onCommand(cmdRequest._trcd);
            } else {
                treeNode.set("body.idx", strSubstring3);
                UtilsField.setRetCode(treeNode, ErrorCode.SUCCESS);
                i6 = 0;
                CmdHelper.sendMessage(cmdRequest._slot, 0, treeNode);
                MediaUtil.onCommand(cmdRequest._trcd);
                Message message = new Message();
                message.what = i6;
                message.arg1 = i6;
                message.arg2 = GLMapStaticValue.MAPRENDER_CAN_STOP_AND_FULLSCREEN_RENDEROVER;
                message.obj = cmdRequest;
                cmdRequest._rsp = treeNode.toJson();
                cmdRequest._h.sendMessage(message);
                this._req = null;
                UtilsDialog.hideWaiting();
                return;
            }
            i6 = 0;
            Message message2 = new Message();
            message2.what = i6;
            message2.arg1 = i6;
            message2.arg2 = GLMapStaticValue.MAPRENDER_CAN_STOP_AND_FULLSCREEN_RENDEROVER;
            message2.obj = cmdRequest;
            cmdRequest._rsp = treeNode.toJson();
            cmdRequest._h.sendMessage(message2);
            this._req = null;
            UtilsDialog.hideWaiting();
            return;
        }
        if (btMsg.type.equals("E0")) {
            if (this._swapreq == null) {
                return;
            }
            try {
                if (btMsg.msg.substring(2, 4).equals("01")) {
                    this._cmdrsp.put(btMsg.msg.substring(2, 4), btMsg.msg.substring(10, (Integer.parseInt(btMsg.msg.substring(4, 6), 16) * 2) + 6));
                    i5 = 2;
                } else {
                    i5 = 2;
                    this._cmdrsp.put(btMsg.msg.substring(2, 4), btMsg.msg.substring(6, (Integer.parseInt(btMsg.msg.substring(4, 6), 16) * 2) + 6));
                }
                if (this._cmdrsp.size() == Integer.parseInt(btMsg.msg.substring(0, i5), 16)) {
                    Iterator<String> it = this._cmdrsp.keySet().iterator();
                    while (it.hasNext()) {
                        str = str + this._cmdrsp.get(it.next());
                    }
                    if (this._swapreq._trcd.equals("303420")) {
                        this._swapreq._keys.get(b.d);
                        treeNode.clear();
                        if (str.length() >= 38) {
                            treeNode.set("body.addr", str.substring(2, 6));
                            treeNode.set("body.value", str.substring(6));
                        } else {
                            ToastUtil.makeText("invalid ", 17);
                        }
                        if (this._swapreq._h != null) {
                            UtilsField.setRetCode(treeNode, ErrorCode.SUCCESS);
                            Message message3 = new Message();
                            message3.what = 0;
                            message3.arg1 = 0;
                            message3.arg2 = GLMapStaticValue.MAPRENDER_CAN_STOP_AND_FULLSCREEN_RENDEROVER;
                            message3.obj = this._swapreq;
                            this._swapreq._rsp = treeNode.toJson();
                            this._swapreq._h.sendMessage(message3);
                            this._swapreq = null;
                            this._cmds.clear();
                            this._cmdrsp.clear();
                            return;
                        }
                        UtilsField.setRetCode(treeNode, ErrorCode.EX_BT_FAILE);
                        Message message4 = new Message();
                        message4.what = 0;
                        message4.obj = treeNode.toJson();
                        this._swapreq._hb.sendMessage(message4);
                        this._swapreq = null;
                        this._cmds.clear();
                        this._cmdrsp.clear();
                        return;
                    }
                    if (this._swapreq._trcd.equals("303402")) {
                        if (str.length() >= 6 && str.substring(0, 2).equals("76")) {
                            treeNode.set("body.firmware", Hex.hexStringToString(str.substring(2)).toString());
                        } else {
                            ToastUtil.makeText("invalid ", 17);
                        }
                        if (this._swapreq._h != null) {
                            UtilsField.setRetCode(treeNode, ErrorCode.SUCCESS);
                            Message message5 = new Message();
                            message5.what = 0;
                            message5.arg1 = 0;
                            message5.obj = this._swapreq;
                            this._swapreq._rsp = treeNode.toJson();
                            this._swapreq._h.sendMessage(message5);
                            this._swapreq = null;
                            this._cmds.clear();
                            this._cmdrsp.clear();
                            return;
                        }
                        UtilsField.setRetCode(treeNode, ErrorCode.EX_BT_FAILE);
                        Message message6 = new Message();
                        message6.what = 0;
                        message6.obj = treeNode.toJson();
                        this._swapreq._hb.sendMessage(message6);
                        this._swapreq = null;
                        this._cmds.clear();
                        this._cmdrsp.clear();
                        return;
                    }
                    return;
                }
                return;
            } catch (Exception e) {
                e.printStackTrace();
                return;
            }
        }
        if (btMsg.type.equals("sms")) {
            try {
                String[] strArrSplit = Hex.hexStringToString(btMsg.msg).split(",");
                if (strArrSplit.length >= 10) {
                    treeNodeCurdev.set("version", strArrSplit[1]);
                    DataHelper.setcfg("role.devrole.301601", strArrSplit[3].equals("ON") ? "1" : "0");
                    DataHelper.setcfg("config.devcfg.303530", strArrSplit[4]);
                    DataHelper.setcfg("config.devcfg.GS401_30343A", strArrSplit[5]);
                    DataHelper.setcfg("role.devrole.303421", strArrSplit[6].equals("ON") ? "1" : "0");
                    DataHelper.setcfg("role.devrole.303427", strArrSplit[9].equals("ON") ? "1" : "0");
                    Log.e("lsss", strArrSplit[9].equals("ON") ? "1" : "0");
                    UtilsApp.gsSwap().set("device.dinfo", treeNodeCurdev.get("lloc.dinfo"));
                    CmdHelper.callAction("actions.device.303902_slient_swap", -1, "");
                    UtilsField.save();
                }
            } catch (Exception e2) {
                e2.printStackTrace();
            }
            if (cmdRequest != null) {
                if (cmdRequest._hbs != null) {
                    i = 0;
                    cmdRequest._hbs.sendEmptyMessage(0);
                } else {
                    i = 0;
                }
                cmdRequest._bleparm = "suc";
                treeNode.clear();
                UtilsField.setRetCode(treeNode, ErrorCode.SUCCESS);
                CmdHelper.sendMessage(cmdRequest._slot, i, treeNode);
                MediaUtil.onCommand(cmdRequest._trcd);
                this._req = null;
                UtilsDialog.hideWaiting();
                return;
            }
            return;
        }
        this._cmdlock.lock();
        if (cmdRequest != null) {
            this._seqlock.lock();
            if (cmdRequest._trcd.equals("303117")) {
                BLESend._tmunlock = System.currentTimeMillis();
                this.pkecmd = "";
            } else if (cmdRequest._trcd.equals("303112")) {
                BLESend._tmlock = System.currentTimeMillis();
                this.pkecmd = "";
            } else if (cmdRequest._trcd.equals("303119")) {
                this.pkecmd = "";
            }
            if (cmdRequest._seq == null && btMsg.trcd.equals(Constants.VIA_REPORT_TYPE_SET_AVATAR)) {
                if (cmdRequest._hbs != null) {
                    i4 = 0;
                    cmdRequest._hbs.sendEmptyMessage(0);
                } else {
                    i4 = 0;
                }
                cmdRequest._bleparm = "suc";
                treeNode.clear();
                UtilsField.setRetCode(treeNode, ErrorCode.SUCCESS);
                CmdHelper.sendMessage(cmdRequest._slot, i4, treeNode);
                MediaUtil.onCommand(cmdRequest._trcd);
                this._req = null;
                UtilsDialog.hideWaiting();
            } else if (cmdRequest._seq.equals(btMsg.trsq)) {
                if (cmdRequest._hbs != null) {
                    i3 = 0;
                    cmdRequest._hbs.sendEmptyMessage(0);
                } else {
                    i3 = 0;
                }
                cmdRequest._bleparm = "suc";
                treeNode.clear();
                UtilsField.setRetCode(treeNode, ErrorCode.SUCCESS);
                CmdHelper.sendMessage(cmdRequest._slot, i3, treeNode);
                MediaUtil.onCommand(cmdRequest._trcd);
                this._req = null;
                UtilsDialog.hideWaiting();
            } else if (btMsg.trcd.equals(Constants.VIA_REPORT_TYPE_SET_AVATAR)) {
                if (cmdRequest._hbs != null) {
                    i2 = 0;
                    cmdRequest._hbs.sendEmptyMessage(0);
                } else {
                    i2 = 0;
                }
                cmdRequest._bleparm = "suc";
                treeNode.clear();
                UtilsField.setRetCode(treeNode, ErrorCode.SUCCESS);
                CmdHelper.sendMessage(cmdRequest._slot, i2, treeNode);
                MediaUtil.onCommand(cmdRequest._trcd);
                this._req = null;
                UtilsDialog.hideWaiting();
            }
            this._seqlock.unlock();
        }
        this._cmdlock.unlock();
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

    public void clearPaswd() {
        if (!this._defpaswd.isEmpty() && this._defpaswd.equals(this._paswd)) {
            this._recheck = 0;
            getkey();
            btmode = 2;
            sendValid();
            return;
        }
        this._paswd = this._defpaswd;
        btmode = 2;
        sendValid();
    }

    public boolean parseMsg(String str, IBleCmd.BtMsg btMsg) throws NoSuchPaddingException, NoSuchAlgorithmException, InvalidKeyException {
        if (str.length() < 10) {
            return false;
        }
        if (str.startsWith("FF01010101") && btmode != 3) {
            clearPaswd();
            return false;
        }
        if (!chkRsp(str)) {
            return false;
        }
        try {
            btMsg.pack = str;
            if (str.startsWith("EE66")) {
                btMsg.trcd = "sms";
                btMsg.type = "sms";
                btMsg.msg = str.substring(6, str.length() - 4);
                return true;
            }
            if (btencode) {
                String strSubstring = str.substring(2, 4);
                if (strSubstring.equals(Constants.VIA_REPORT_TYPE_SHARE_TO_QZONE)) {
                    String strSubstring2 = str.substring(6, str.length() - 2);
                    if (strSubstring2.length() % 32 != 0) {
                        return false;
                    }
                    SpUtil.getInstance().setBtKey(BluetoothControl.getMask());
                    str = str.substring(0, 6) + BleHelper.decrypt(strSubstring2) + str.substring(str.length() - 2);
                } else if (strSubstring.equals(Constants.VIA_REPORT_TYPE_SET_AVATAR)) {
                    String strSubstring3 = str.substring(6, str.length() - 2);
                    if (strSubstring3.length() % 32 != 0) {
                        return false;
                    }
                    SpUtil.getInstance().setBtKey(btrand);
                    str = str.substring(0, 6) + BleHelper.decrypt(strSubstring3) + str.substring(str.length() - 2);
                }
                LogManager.i("lzhEXTRA_DATA decode", str, new Object[0]);
            }
            btMsg.type = str.substring(4, 6);
            btMsg.trsq = str.substring(6, 8);
            btMsg.msg = str.substring(8, str.length() - 2);
            btMsg.trcd = btMsg.type;
            return true;
        } catch (NumberFormatException e) {
            e.printStackTrace();
            return true;
        } catch (StringIndexOutOfBoundsException e2) {
            e2.printStackTrace();
            return true;
        }
    }

    @Override // com.hyll.ble.IBleCmd
    public synchronized void clear() {
        Timer timer = this._timer;
        if (timer != null) {
            timer.cancel();
            this._timer = null;
        }
    }

    @Override // com.hyll.ble.IBleCmd
    public void checkThread() {
        runThread();
    }

    private void runThread() {
        this._validseq++;
        this._stimer = System.currentTimeMillis();
        if (BluetoothControl.isConnected()) {
            if ((btmode < 3 || btrand.length() != 32) && this._validseq % 4 == 0) {
                if (btmode == 0) {
                    btmode = 1;
                    UtilsField.updateBtSt();
                }
                sendValid();
            }
            BluetoothControl.onReadRemoteRssi();
        }
        try {
            CmdRequest cmdRequest = this._swapreq;
            if (cmdRequest != null && this._stimer - cmdRequest._expire > 0) {
                Message message = new Message();
                message.what = 0;
                message.arg1 = 0;
                message.arg2 = -999;
                message.obj = this._swapreq;
                this._swapreq._h.sendMessage(message);
                this._swapreq = null;
                this._cmds.clear();
                this._cmdrsp.clear();
            }
            CmdRequest cmdRequest2 = this._req;
            if (cmdRequest2 != null) {
                long j = this._stimer;
                if (j > this._thtime) {
                    UtilsDialog.hideWaiting();
                    UtilsMsg.response(this._req._slot, this._req._mode, ErrorCode.EX_BT_READ_TIMEOUT);
                    this._req = null;
                } else if (j > cmdRequest2._expire - 5) {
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

    public String getCmdLen(String str, boolean z) {
        return String.format("EE66%02X%s", Integer.valueOf(str.length()), Hex.stringToHexString(str));
    }

    public String getCmd(String str, String str2, boolean z) throws BadPaddingException, NoSuchPaddingException, IllegalBlockSizeException, NoSuchAlgorithmException, InvalidKeyException {
        String str3;
        String str4;
        String mask;
        UtilsField.btkey(null);
        int i = gsSequence + 1;
        gsSequence = i;
        if (i > 255) {
            gsSequence = 0;
        }
        String strSubstring = (str2 + "00000000000000000000000000000000000000").substring(0, 30);
        CmdRequest cmdRequest = this._req;
        if (cmdRequest != null && cmdRequest._seq.isEmpty()) {
            this._req._seq = String.format("%02X", Integer.valueOf(gsSequence));
        }
        if (z) {
            str3 = btmode < 3 ? String.format("FF11%s%02X%s", str, Integer.valueOf(gsSequence), strSubstring) : String.format("FF12%s%02X%s", str, Integer.valueOf(gsSequence), strSubstring);
        } else {
            str3 = String.format("FF00%s%02X%s", str, Integer.valueOf(gsSequence), strSubstring);
        }
        LogManager.i("lzn send ", str3, new Object[0]);
        int i2 = 0;
        for (char c : Hex.hex2char(str3)) {
            i2 += c;
        }
        int i3 = i2 % 256;
        if (z) {
            String str5 = String.format("%02X%s", Integer.valueOf(gsSequence), strSubstring);
            if (btmode < 3) {
                mask = BluetoothControl.getMask();
                LogManager.i("enkey", mask, new Object[0]);
            } else {
                mask = btrand;
            }
            SpUtil.getInstance().setBtKey(mask);
            String strBleenc = BleHelper.bleenc(str5);
            if (btmode < 3) {
                str4 = String.format("FF11%s%s", str, strBleenc);
            } else {
                str4 = String.format("FF12%s%s", str, strBleenc);
            }
        } else {
            str4 = String.format("FF00%s%02X%s", str, Integer.valueOf(gsSequence), strSubstring);
        }
        return String.format("%s%02X", str4, Integer.valueOf(i3));
    }

    public String cmdTimer() {
        return getCmd("34", "", btencode);
    }

    public String cmdValid() {
        return getCmd("33", this._paswd, btencode);
    }

    public String cmdBeacon(String str) {
        return getCmd("39", str, btencode);
    }

    public String cmdLock(String str) {
        return getCmd(Constants.VIA_REPORT_TYPE_SET_AVATAR, str, btencode);
    }

    public String cmdUnLock(String str) {
        return getCmd(Constants.VIA_REPORT_TYPE_SET_AVATAR, str, btencode);
    }

    public String cmdTrunkOpen() {
        return getCmd(Constants.VIA_REPORT_TYPE_SET_AVATAR, "08000000", btencode);
    }

    public String cmdTrunkClose() {
        return getCmd(Constants.VIA_REPORT_TYPE_SET_AVATAR, "00080000", btencode);
    }

    public String cmdStart(String str) {
        String str2;
        TreeNode treeNodeCurdev = UtilsField.curdev();
        if (treeNodeCurdev != null) {
            treeNodeCurdev.get("stopdelay");
            str2 = String.format("%02X", Integer.valueOf(treeNodeCurdev.getInt("stopdelay")));
        } else {
            str2 = "1E";
        }
        return getCmd(Constants.VIA_REPORT_TYPE_SET_AVATAR, str + (str2.equals("00") ? "1E" : str2), btencode);
    }

    public String cmdStop(String str) {
        return getCmd(Constants.VIA_REPORT_TYPE_SET_AVATAR, str, btencode);
    }

    public String cmdPainc() {
        return getCmd(Constants.VIA_REPORT_TYPE_SET_AVATAR, "00000100", btencode);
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
        return cmdValid();
    }

    @Override // com.hyll.ble.IBleCmd
    public String getCmd(String str, TreeNode treeNode) {
        String str2;
        String str3;
        String str4;
        String str5;
        UtilsField.curdev();
        if (str.equals("303130")) {
            return cmdTrunkOpen();
        }
        if (str.equals("303131")) {
            return cmdTrunkClose();
        }
        if (str.equals("303124")) {
            return cmdStop("00002000");
        }
        if (str.equals("303125")) {
            return cmdStop("00020000");
        }
        if (str.equals("303126")) {
            return cmdStop("00030000");
        }
        if (str.equals("303127")) {
            return cmdStop("00070000");
        }
        if (str.equals("303120")) {
            return cmdStart("020000");
        }
        if (str.equals("303121")) {
            return cmdStart("030000");
        }
        if (str.equals("303128")) {
            return cmdStart("020000");
        }
        if (str.equals("303129")) {
            return cmdStart("030000");
        }
        if (str.equals("303122")) {
            return cmdStart("070000");
        }
        if (str.equals("303101")) {
            return cmdPainc();
        }
        if (str.equals("303103")) {
            return cmdStart("00004000");
        }
        if (str.equals("303110")) {
            if (treeNode.get(UnLockController.MODE).equals("1")) {
                return cmdLock("00800000");
            }
            return cmdLock("00010000");
        }
        if (str.equals("303111")) {
            return cmdLock("00050000");
        }
        if (str.equals("303115")) {
            if (treeNode.get(UnLockController.MODE).equals("1")) {
                return cmdUnLock("80000000");
            }
            return cmdUnLock("01000000");
        }
        if (str.equals("303116")) {
            return cmdUnLock("05000000");
        }
        if (str.equals("303132")) {
            return cmdStart("00040000");
        }
        if (str.equals("303133")) {
            return cmdStart("04000000");
        }
        if (str.equals("303143")) {
            return cmdStart("20000000");
        }
        if (str.equals("303144")) {
            return cmdStart("00200000");
        }
        if (str.equals("303112")) {
            return cmdBeacon("00010000000A");
        }
        if (str.equals("303117")) {
            return cmdBeacon("01000000000B");
        }
        if (str.equals("303167")) {
            this._req._bleparm = "303167";
            return getCmd("3C", "9301" + String.format("%02X", Integer.valueOf(treeNode.getInt("idx"))), false);
        }
        if (str.equals("303168")) {
            this._req._bleparm = "303168";
            return getCmd("3C", "9302" + String.format("%02X", Integer.valueOf(treeNode.getInt("idx"))), false);
        }
        if (str.equals("303169")) {
            this._req._bleparm = "303169";
            return getCmd("3C", "9304", false);
        }
        if (str.equals("303330")) {
            String str6 = UtilsApp.gsAppCfg().get("application.sys.ble_mode");
            String blePaswd = UtilsBt.getBlePaswd();
            String paswd = UtilsBt.getPaswd(treeNode.get("paswd"));
            if ((!blePaswd.equals("3030303030303030303030303030") || !paswd.equals("C984AED014AEC7623A54F0591DA0")) && !blePaswd.equals(paswd)) {
                UtilsDialog.hideWaiting();
                CmdHelper.callAction("actions.device.303323_opwd", -1, "");
                return "";
            }
            String paswd2 = UtilsBt.getPaswd(treeNode.get("new_pwd"));
            this._setpaswd = paswd2;
            if (paswd2.equals("C984AED014AEC7623A54F0591DA0")) {
                this._setpaswd = "3030303030303030303030303030";
            }
            return getCmd("30", str6 + this._setpaswd, btencode);
        }
        if (str.equals("303331")) {
            return getCmd("38", (("01" + String.format(TimeModel.ZERO_LEADING_NUMBER_FORMAT, Integer.valueOf(treeNode.getInt("idx")))) + Hex.bytesToHexString((treeNode.get("pname") + ErrorCode.SUCCESS).getBytes()).substring(0, 6)) + treeNode.get("paswd").substring(0, 14), btencode);
        }
        if (str.equals("303332")) {
            return getCmd("38", "02" + String.format(TimeModel.ZERO_LEADING_NUMBER_FORMAT, Integer.valueOf(treeNode.get("idx").length())), btencode);
        }
        if (str.equals("303333")) {
            return getCmd("38", "0300", btencode);
        }
        if (str.equals("303334")) {
            return getCmd("38", "0400" + Password.encode(treeNode.get("paswd")).substring(0, 13), btencode);
        }
        if (str.equals("303335")) {
            String strSubstring = treeNode.get("name");
            if (strSubstring.length() > 13) {
                strSubstring = strSubstring.substring(0, 13);
            }
            _bt_mod_name = strSubstring;
            return getCmd("37", "01" + Hex.bytesToHexString(strSubstring.getBytes()), btencode);
        }
        if (str.equals("303457")) {
            UtilsApp.gsBtCtrl();
            if (!BluetoothControl.isBound(UtilsField.tid())) {
                return getCmd("3F", "010000", btencode);
            }
            TreeNode treeNode2 = new TreeNode();
            treeNode2.clear();
            UtilsField.setRetCode(treeNode2, ErrorCode.SUCCESS);
            CmdHelper.sendMessage(this._req._slot, 0, treeNode2);
            MediaUtil.onCommand(this._req._trcd);
            this._req = null;
            UtilsDialog.hideWaiting();
            return "-";
        }
        if (str.equals("303463")) {
            return getCmd("34", "FFFF", false);
        }
        if (str.equals("303461")) {
            if (treeNode.get("operator").equals("1")) {
                return getCmd(Constants.VIA_REPORT_TYPE_SHARE_TO_QZONE, String.format("%02X%02X%02X%02X%02X%02X", Integer.valueOf(treeNode.getInt("btpke")), Integer.valueOf(treeNode.getInt("btpkerate")), Integer.valueOf(treeNode.getInt("rssi_unlock")), Integer.valueOf(treeNode.getInt("rssi_lock")), Integer.valueOf(treeNode.getInt("key_303130")), Integer.valueOf(treeNode.getInt("key_powdey"))), false);
            }
            return getCmd(Constants.VIA_REPORT_TYPE_SHARE_TO_QQ, "00", false);
        }
        if (str.equals("303528")) {
            if (treeNode.get("303528").length() != 2) {
                return "";
            }
            if (treeNode.get("303528").charAt(0) == '1') {
                str4 = "RELAYUNLOCK,ON";
            } else {
                str4 = "RELAYUNLOCK,OFF";
            }
            if (treeNode.get("303528").charAt(1) == '1') {
                str5 = str4 + ",ON";
            } else {
                str5 = str4 + ",OFF";
            }
            return getCmdLen(str5 + "#", false);
        }
        if (str.equals("303528")) {
            if (treeNode.get("303528").length() != 2) {
                return "";
            }
            if (treeNode.get("303528").charAt(0) == '1') {
                str2 = "RELAYUNLOCK,ON";
            } else {
                str2 = "RELAYUNLOCK,OFF";
            }
            if (treeNode.get("303528").charAt(1) == '1') {
                str3 = str2 + ",ON";
            } else {
                str3 = str2 + ",OFF";
            }
            return getCmdLen(str3 + "#", false);
        }
        if (str.equals("303458")) {
            return getCmdLen("PARAM,?#", false);
        }
        if (str.equals("30343A")) {
            return getCmdLen("RELAYPWD," + treeNode.get("30343A") + "#", false);
        }
        if (str.equals("301601")) {
            if (treeNode.get("301601").equals("1")) {
                return getCmdLen("GSENSOR,1#", false);
            }
            return getCmdLen("GSENSOR,0#", false);
        }
        if (str.equals("303429")) {
            if (treeNode.get("303429").equals("1")) {
                return getCmdLen("OEPKE,1#", false);
            }
            return getCmdLen("OEPKE,0#", false);
        }
        if (str.equals("303428")) {
            return getCmdLen("PARAM#", false);
        }
        if (str.equals("303421")) {
            if (treeNode.get("303421").equals("1")) {
                return getCmdLen("OE,ON#", false);
            }
            return getCmdLen("OE,OFF#", false);
        }
        if (str.equals("303530")) {
            return getCmdLen("GSENSORLVL," + treeNode.get("303530") + "#", false);
        }
        if (str.equals("301603")) {
            return getCmdLen("GSENSORLVL," + treeNode.get("301603") + "#", false);
        }
        if (str.equals("301532")) {
            return getCmdLen("GSENSORLVL," + treeNode.get("301603") + "#", false);
        }
        return str.equals("301623") ? getCmdLen("GSENSORLVL," + treeNode.get("301603") + "#", false) : "";
    }
}
