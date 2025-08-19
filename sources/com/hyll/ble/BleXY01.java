package com.hyll.ble;

import android.os.Handler;
import android.os.Looper;
import android.os.Message;
import android.support.v4.media.session.PlaybackStateCompat;
import android.util.Base64;
import android.util.Log;
import com.hyll.Cmd.ActionBleSync;
import com.hyll.Cmd.CmdHelper;
import com.hyll.Cmd.CmdRequest;
import com.hyll.Cmd.ConnTcp;
import com.hyll.Cmd.SendTcpStatus;
import com.hyll.Controller.ControllerHelper;
import com.hyll.Data.DataHelper;
import com.hyll.Utils.Base64Encoder;
import com.hyll.Utils.ErrorCode;
import com.hyll.Utils.Hex;
import com.hyll.Utils.MediaUtil;
import com.hyll.Utils.MyApplication;
import com.hyll.Utils.ToastUtil;
import com.hyll.Utils.TreeNode;
import com.hyll.Utils.UtilsApp;
import com.hyll.Utils.UtilsField;
import com.hyll.Utils.UtilsMsg;
import com.hyll.ble.IBleCmd;
import com.hyll.ble.jbs.HMAes;
import com.hyll.export.UtilsDialog;
import com.tencent.connect.common.Constants;
import java.util.Timer;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;
import kotlin.jvm.internal.ByteCompanionObject;
import org.altbeacon.beacon.logging.LogManager;

/* loaded from: classes2.dex */
public class BleXY01 extends IBleCmd {
    static final int MODE_GET_RAND = 1;
    static final int MODE_SET_RAND = 2;
    static final int MODE_UNKNOWN = 0;
    static final int MODE_VALID = 3;
    static String _lrecv = null;
    public static boolean btencode = true;
    static int btmode = 0;
    static String btrand = "";
    static int gsSequence;
    static int gsi;
    static int i;
    private String _paswd;
    CmdRequest _req;
    long _stime;
    private long _stimer;
    long _thtime;
    private Timer _timer;
    private Lock _cmdlock = new ReentrantLock();
    final String gsFill = "00000000000000000000000000000000";
    String buf = "";
    int mlen = 0;
    boolean init_st = false;
    long _bleunlocked = 0;
    String _defpaswd = "0601020304050608090A0B0C0D0E0F";
    long _rs_recvt = 0;
    private Lock _lock = new ReentrantLock();
    private int _validseq = 0;

    @Override // com.hyll.ble.IBleCmd
    public int bleLock() {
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
    public void initFrimUpdate(IBleCmd.OnBleMsg onBleMsg, int i2) {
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
    public void setScreen(boolean z) {
    }

    @Override // com.hyll.ble.IBleCmd
    public synchronized void sendCmd(CmdRequest cmdRequest) {
        checkThread();
        if (btmode == 3 && BluetoothControl.isConnected()) {
            this._cmdlock.lock();
            this._req = cmdRequest;
            cmdRequest._seq = "";
            String cmd = getCmd(cmdRequest._trcd, cmdRequest._keys);
            long jCurrentTimeMillis = System.currentTimeMillis();
            this._stime = jCurrentTimeMillis;
            this._thtime = jCurrentTimeMillis + 3500;
            LogManager.i("cmd", cmdRequest._trcd, new Object[0]);
            BluetoothControl.sendCfg(cmd);
            this._cmdlock.unlock();
            return;
        }
        if (cmdRequest._hb != null) {
            cmdRequest._hb.sendEmptyMessage(0);
        }
    }

    int getkey() {
        String strBtkey = UtilsField.btkey();
        if (strBtkey.isEmpty()) {
            strBtkey = "01020304050608090A0B0C0D0E0F000102";
        }
        this._paswd = ("06" + strBtkey).substring(0, 30);
        return 0;
    }

    @Override // com.hyll.ble.IBleCmd
    public void sendValid() {
        int i2 = btmode;
        if (i2 <= 1) {
            BluetoothControl.sendCfg(getCmd("A1", "0102030405060708090A0B0C0D0E0F", false));
            return;
        }
        if (i2 < 3) {
            BluetoothControl.sendCfg(cmdValid());
            gsi++;
        } else {
            if (i2 == 3 || BluetoothControl.connState() != 2) {
                return;
            }
            btmode = 1;
            BluetoothControl.sendCfg(getCmd("A1", "0102030405060708090A0B0C0D0E0F", false));
            gsi++;
        }
    }

    @Override // com.hyll.ble.IBleCmd
    public void setConnect(boolean z) {
        if (!z) {
            btmode = 0;
            clear();
            UtilsField.updateBtSt();
            return;
        }
        btmode = 1;
        this.init_st = false;
        this._bleunlocked = 0L;
        this._rs_recvt = System.currentTimeMillis();
        getkey();
        checkThread();
        LogManager.i("conn", "BleMH01", new Object[0]);
        UtilsField.updateBtSt();
    }

    @Override // com.hyll.ble.IBleCmd
    public synchronized boolean onRecvice(String str) {
        this.buf += str;
        LogManager.i("recv", str, new Object[0]);
        while (this.buf.length() > 2) {
            while (this.buf.length() >= 4 && (!this.buf.substring(0, 2).equals("BE") || !this.buf.substring(2, 4).equals(Constants.VIA_REPORT_TYPE_SHARE_TO_QZONE))) {
                this.buf = this.buf.substring(2);
            }
            if (this.buf.length() > 2) {
                this.mlen = 40;
            }
            if (this.mlen <= 0) {
                break;
            }
            if (this.buf.length() >= this.mlen) {
                try {
                    onMessage();
                } catch (Exception e) {
                    LogManager.d("llexp", e.getMessage() + e.getLocalizedMessage(), new Object[0]);
                }
            }
            this.mlen = 0;
        }
        return true;
    }

    public void parserStatus(IBleCmd.BtMsg btMsg) {
        TreeNode treeNodeCurdev = UtilsField.curdev();
        TreeNode treeNode = new TreeNode();
        new TreeNode();
        char[] cArrHex2char = Hex.hex2char(btMsg.msg);
        if (treeNodeCurdev == null || btMsg.msg.length() < 10) {
            return;
        }
        treeNode.copy(treeNodeCurdev.node("lloc"));
        treeNode.get("lockst");
        treeNode.get("eng");
        treeNode.set("tid", treeNodeCurdev.get("tid"));
        try {
            char c = cArrHex2char[0];
            treeNode.set("dor_lf", (c & 1) > 0 ? "1" : "0");
            treeNode.set("dor_lb", (c & 2) > 0 ? "1" : "0");
            treeNode.set("dor_rf", (c & 4) > 0 ? "1" : "0");
            treeNode.set("dor_rb", (c & '\b') > 0 ? "1" : "0");
            treeNode.set("trunk", (c & 16) > 0 ? "1" : "0");
            treeNode.set("dor_frn", (c & ' ') > 0 ? "1" : "0");
            char c2 = cArrHex2char[1];
            treeNode.set("wnd_lf", (c2 & 1) > 0 ? "1" : "0");
            treeNode.set("wnd_lb", (c2 & 2) > 0 ? "1" : "0");
            treeNode.set("wnd_rf", (c2 & 4) > 0 ? "1" : "0");
            treeNode.set("wnd_rb", (c2 & '\b') > 0 ? "1" : "0");
            treeNode.set("wnd_top", (c2 & 16) > 0 ? "1" : "0");
            int i2 = 1 & cArrHex2char[2];
            treeNode.set("lig_big", i2 > 0 ? "1" : "0");
            treeNode.set("lig_sml", i2 > 0 ? "1" : "0");
            char c3 = cArrHex2char[3];
            treeNode.set("acc", (c3 & 1) > 0 ? "1" : "0");
            if ((2 & c3) > 0) {
                treeNode.set("eng", "1");
            } else {
                treeNode.set("eng", "0");
            }
            if ((cArrHex2char[0] & '@') > 0) {
                treeNode.set("vcl_ant", "1");
            } else {
                treeNode.set("vcl_ant", "0");
            }
            if ((cArrHex2char[4] & 3) > 0) {
                treeNode.set("lockst", "1");
            } else {
                treeNode.set("lockst", "0");
            }
            treeNode.set("sdt", System.currentTimeMillis() + "");
            LogManager.i("upd", "lloc.st", new Object[0]);
            SendTcpStatus.onStatusBt(treeNode);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void parserMileage(IBleCmd.BtMsg btMsg) {
        TreeNode treeNodeCurdev = UtilsField.curdev();
        TreeNode treeNode = new TreeNode();
        char[] cArrHex2char = Hex.hex2char(btMsg.msg);
        if (treeNodeCurdev == null || btMsg.msg.length() < 10) {
            return;
        }
        treeNode.copy(treeNodeCurdev.node("lloc"));
        treeNode.set("tid", treeNodeCurdev.get("tid"));
        try {
            treeNode.set("speed", Integer.parseInt(btMsg.msg.substring(4, 6), 16));
            treeNode.set("mileage", cArrHex2char[3] + (cArrHex2char[4] * 256) + (cArrHex2char[5] * PlaybackStateCompat.ACTION_PREPARE_FROM_SEARCH));
            treeNode.set("fuel_avg", ((cArrHex2char[6] + (cArrHex2char[7] * 256.0d)) / 10.0d) + "");
            treeNode.set("mil_srv", cArrHex2char[8] + (cArrHex2char[9] * 256));
            treeNode.set("fuel", ((cArrHex2char[10] + (cArrHex2char[11] * 256)) / 10.0d) + "");
            treeNode.set("power", cArrHex2char[12]);
            treeNode.set("volt", cArrHex2char[13] / 10);
            treeNode.set("gearbox", cArrHex2char[14] + "");
            treeNode.set("bdt", System.currentTimeMillis() + "");
            LogManager.i("upd", "lloc.st", new Object[0]);
            SendTcpStatus.onStatusBt(treeNode);
        } catch (Exception e) {
            e.printStackTrace();
            treeNode.set("sdt", System.currentTimeMillis() + "");
            LogManager.i("upd exc", "lloc.st", new Object[0]);
            SendTcpStatus.onStatusBt(treeNode);
        }
    }

    public void parserStatusAir(IBleCmd.BtMsg btMsg) {
        TreeNode treeNodeCurdev = UtilsField.curdev();
        char[] cArrHex2char = Hex.hex2char(btMsg.msg);
        if (treeNodeCurdev == null || btMsg.msg.length() < 10) {
            return;
        }
        TreeNode treeNodeNode = treeNodeCurdev.node("lloc");
        String strEncode = treeNodeNode.get("aircond");
        Log.e("aaa", "lzh aircond" + strEncode);
        try {
            byte[] bArrDecode = Base64.decode(strEncode, 2);
            bArrDecode[0] = 0;
            bArrDecode[5] = 0;
            bArrDecode[4] = 0;
            if ((cArrHex2char[0] & 2) > 0) {
                treeNodeNode.set("vcl_air", "1");
                bArrDecode[0] = (byte) (bArrDecode[0] | ByteCompanionObject.MIN_VALUE);
            } else {
                treeNodeNode.set("vcl_air", "0");
            }
            char c = cArrHex2char[0];
            if ((c & 4) > 0) {
                bArrDecode[0] = (byte) (bArrDecode[0] | 64);
            }
            if ((c & '\b') > 0) {
                bArrDecode[0] = (byte) (bArrDecode[0] | 32);
                Log.e("lzh", "lzh cyc 1");
            } else {
                Log.e("lzh", "lzh cyc 2");
            }
            if ((cArrHex2char[0] & 16) > 0) {
                bArrDecode[4] = (byte) (bArrDecode[4] | ByteCompanionObject.MIN_VALUE);
            }
            byte b = (byte) cArrHex2char[1];
            bArrDecode[3] = b;
            bArrDecode[2] = b;
            bArrDecode[1] = (byte) cArrHex2char[2];
            byte b2 = bArrDecode[5];
            char c2 = cArrHex2char[5];
            byte b3 = (byte) (b2 | ((c2 & 3) << 6));
            bArrDecode[5] = b3;
            byte b4 = (byte) (b3 | (c2 & '0'));
            bArrDecode[5] = b4;
            char c3 = cArrHex2char[6];
            byte b5 = (byte) (b4 | (c3 & 3));
            bArrDecode[5] = b5;
            bArrDecode[5] = (byte) (((c3 & '0') >> 2) | b5);
            try {
                strEncode = Base64Encoder.encode(bArrDecode);
            } catch (Exception unused) {
            }
            treeNodeNode.set("aircond", strEncode);
            treeNodeNode.set("sdt", System.currentTimeMillis() + "");
            SendTcpStatus.onStatusBt(treeNodeNode);
        } catch (Exception unused2) {
        }
    }

    public void initNfc(TreeNode treeNode, IBleCmd.BtMsg btMsg) {
        String strSubstring = btMsg.msg.substring(6, 8);
        TreeNode treeNodeNode = treeNode.node("body.nfcs");
        byte[] bArrHex2byte = Hex.hex2byte(strSubstring);
        for (int i2 = 0; i2 < 7; i2++) {
            treeNodeNode.set("[" + String.format("%04X", Integer.valueOf(i2)) + "].status", ((1 << i2) & bArrHex2byte[0]) > 0 ? "1" : "0");
        }
        treeNode.set("body.st", btMsg.msg.substring(6, 8));
        Log.e("nfcsst", strSubstring);
        treeNode.set("sys_head.code", "303169");
        treeNode.set("code", "303169");
        ControllerHelper.onNotify(treeNode, treeNode);
    }

    public void onMessage() {
        IBleCmd.BtMsg btMsg = new IBleCmd.BtMsg();
        TreeNode treeNode = new TreeNode();
        CmdRequest cmdRequest = this._req;
        if (!getResponse(btMsg) || btMsg.trcd == null || btMsg.type == null) {
            return;
        }
        Log.e("lzh", btMsg.type + ":f3" + btMsg.msg);
        if (btMsg.type.equals("D1")) {
            parserStatus(btMsg);
            return;
        }
        if (btMsg.type.equals("D2")) {
            parserMileage(btMsg);
            return;
        }
        if (btMsg.type.equals("A2")) {
            btmode = 2;
            btrand = "A2" + btMsg.msg;
            HMAes.AES_Chang_Key2(Hex.hex2char("A2" + btMsg.msg));
            sendValid();
            UtilsField.updateBtSt();
            return;
        }
        if (btMsg.type.equals("A5")) {
            String strSubstring = btMsg.msg.substring(0, 2);
            if (strSubstring.equals("01")) {
                btmode = 3;
                UtilsField.updateBtSt();
                if (this._paswd.equals(this._defpaswd)) {
                    String strBtkey = UtilsField.btkey();
                    if (strBtkey.length() == 32) {
                        BluetoothControl.sendCfg(getCmd("A4", "06" + strBtkey.substring(0, 28), true));
                        this._paswd = ("06" + strBtkey).substring(0, 32);
                        return;
                    }
                    return;
                }
                return;
            }
            if (strSubstring.equals("02")) {
                this._paswd = this._defpaswd;
                sendValid();
                return;
            } else {
                if (strSubstring.equals("06")) {
                    ToastUtil.makeText("蓝牙密码输入错误超5次,请断电后再上电重试", 17);
                    return;
                }
                return;
            }
        }
        if (btMsg.type.equals("01")) {
            String strSubstring2 = btMsg.msg.substring(0, 2);
            String strSubstring3 = btMsg.msg.substring(2, 4);
            if (strSubstring2.equals("A2")) {
                btmode = 2;
                btrand = btMsg.msg;
                HMAes.AES_Chang_Key2(Hex.hex2char(btMsg.msg));
                sendValid();
                UtilsField.updateBtSt();
                return;
            }
            if (strSubstring2.equals("A5")) {
                if (strSubstring3.equals("01")) {
                    btmode = 3;
                    UtilsField.updateBtSt();
                    if (this._paswd.equals(this._defpaswd)) {
                        String strBtkey2 = UtilsField.btkey();
                        if (strBtkey2.length() == 32) {
                            BluetoothControl.sendCfg(getCmd("D1", "A406" + strBtkey2.substring(0, 28), true));
                            this._paswd = ("A306" + strBtkey2).substring(0, 32);
                            return;
                        }
                        return;
                    }
                    return;
                }
                if (strSubstring3.equals("02")) {
                    this._paswd = this._defpaswd;
                    sendValid();
                    return;
                } else {
                    if (strSubstring3.equals("06")) {
                        ToastUtil.makeText("密码输入错误超5次,请断电后再上电重试", 17);
                        return;
                    }
                    return;
                }
            }
            return;
        }
        if (btMsg.type.equals("D5")) {
            if (cmdRequest != null) {
                MediaUtil.onCommand(cmdRequest._trcd);
                if (cmdRequest._hbs != null) {
                    cmdRequest._hbs.sendEmptyMessage(0);
                }
                cmdRequest._bleparm = "suc";
                UtilsField.setRetCode(treeNode, ErrorCode.SUCCESS);
                CmdHelper.sendMessage(cmdRequest._slot, 0, treeNode);
                this._req = null;
                UtilsDialog.hideWaiting();
                ActionBleSync.addResponse(cmdRequest._trcd);
                return;
            }
            return;
        }
        if (btMsg.type.equals("D3")) {
            parserStatusAir(btMsg);
            if (cmdRequest != null) {
                MediaUtil.onCommand(cmdRequest._trcd);
                if (cmdRequest._hbs != null) {
                    cmdRequest._hbs.sendEmptyMessage(0);
                }
                cmdRequest._bleparm = "suc";
                UtilsField.setRetCode(treeNode, ErrorCode.SUCCESS);
                CmdHelper.sendMessage(cmdRequest._slot, 0, treeNode);
                this._req = null;
                UtilsDialog.hideWaiting();
                ActionBleSync.addResponse(cmdRequest._trcd);
                return;
            }
            return;
        }
        if (btMsg.type.equals("D6")) {
            TreeNode treeNodeCurdev = UtilsField.curdev();
            String strSubstring4 = btMsg.msg.substring(0, 2);
            String strSubstring5 = btMsg.msg.substring(2, 4);
            Log.e("lzh", btMsg.type + ":f3" + cmdRequest + " f2:" + btMsg.msg);
            if (strSubstring4.equals(Constants.VIA_REPORT_TYPE_SHARE_TO_QZONE)) {
                initNfc(treeNode, btMsg);
            }
            if (cmdRequest != null && treeNodeCurdev != null) {
                if (cmdRequest._trcd.equals("303457")) {
                    return;
                }
                if (cmdRequest._trcd.equals("303167") || cmdRequest._trcd.equals("303168") || cmdRequest._trcd.equals("303169") || strSubstring4.equals(Constants.VIA_REPORT_TYPE_SHARE_TO_QZONE)) {
                    treeNode.set("sys_head.code", "303169");
                    treeNode.set("code", "303169");
                    if (cmdRequest._hbs != null) {
                        cmdRequest._hbs.sendEmptyMessage(0);
                    }
                    cmdRequest._bleparm = "suc";
                    UtilsField.setRetCode(treeNode, ErrorCode.SUCCESS);
                    CmdHelper.sendMessage(cmdRequest._slot, 0, treeNode);
                    ControllerHelper.onNotify(treeNode, treeNode);
                    return;
                }
                if (cmdRequest._trcd.equals("303430")) {
                    DataHelper.setcfg("config.devcfg.303430", cmdRequest._bleparm);
                    UtilsApp.gsSwap().set("device.dinfo", treeNodeCurdev.get("lloc.dinfo"));
                    CmdHelper.callAction("actions.device.303902_slient_swap", -1, "");
                    UtilsField.save();
                } else if (cmdRequest._trcd.equals("303431")) {
                    DataHelper.setcfg("config.devcfg.303431", cmdRequest._bleparm);
                    UtilsApp.gsSwap().set("device.dinfo", treeNodeCurdev.get("lloc.dinfo"));
                    CmdHelper.callAction("actions.device.303902_slient_swap", -1, "");
                    UtilsField.save();
                } else if (cmdRequest._trcd.equals("303539")) {
                    DataHelper.setcfg("config.devcfg.303539", cmdRequest._bleparm);
                    UtilsApp.gsSwap().set("device.dinfo", treeNodeCurdev.get("lloc.dinfo"));
                    CmdHelper.callAction("actions.device.303902_slient_swap", -1, "");
                    UtilsField.save();
                } else if (cmdRequest._trcd.equals("303438")) {
                    treeNodeCurdev.get("lloc.gearbox", cmdRequest._bleparm);
                    treeNodeCurdev.set("lloc.bdt", System.currentTimeMillis() + "");
                    LogManager.i("upd", "lloc.st", new Object[0]);
                    ControllerHelper.sendUpdate(0, null);
                } else if (cmdRequest._trcd.equals("30342A")) {
                    DataHelper.setcfg("config.devcfg.30342A", cmdRequest._bleparm);
                    UtilsApp.gsSwap().set("device.dinfo", treeNodeCurdev.get("lloc.dinfo"));
                    CmdHelper.callAction("actions.device.303902_slient_swap", -1, "");
                    UtilsField.save();
                } else if (cmdRequest._trcd.equals("30342B")) {
                    DataHelper.setcfg("config.devcfg.30342B", cmdRequest._bleparm);
                    UtilsApp.gsSwap().set("device.dinfo", treeNodeCurdev.get("lloc.dinfo"));
                    CmdHelper.callAction("actions.device.303902_slient_swap", -1, "");
                    UtilsField.save();
                } else if (cmdRequest._trcd.equals("30342C")) {
                    DataHelper.setcfg("config.devcfg.30342C", cmdRequest._bleparm);
                    UtilsApp.gsSwap().set("device.dinfo", treeNodeCurdev.get("lloc.dinfo"));
                    CmdHelper.callAction("actions.device.303902_slient_swap", -1, "");
                    UtilsField.save();
                } else if (cmdRequest._trcd.equals("30342E")) {
                    DataHelper.setcfg("config.devcfg.30342E", cmdRequest._bleparm);
                    UtilsApp.gsSwap().set("device.dinfo", treeNodeCurdev.get("lloc.dinfo"));
                    CmdHelper.callAction("actions.device.303902_slient_swap", -1, "");
                    UtilsField.save();
                } else if (cmdRequest._trcd.equals("30342D")) {
                    DataHelper.setcfg("config.devcfg.30342D", cmdRequest._bleparm);
                    UtilsApp.gsSwap().set("device.dinfo", treeNodeCurdev.get("lloc.dinfo"));
                    CmdHelper.callAction("actions.device.303902_slient_swap", -1, "");
                    UtilsField.save();
                } else if (cmdRequest._trcd.equals("30341C")) {
                    DataHelper.setcfg("config.devcfg.30341C", cmdRequest._bleparm);
                    UtilsApp.gsSwap().set("device.dinfo", treeNodeCurdev.get("lloc.dinfo"));
                    CmdHelper.callAction("actions.device.303902_slient_swap", -1, "");
                    UtilsField.save();
                } else if (cmdRequest._trcd.equals("303538")) {
                    DataHelper.setcfg("config.devcfg.303538", cmdRequest._bleparm);
                    UtilsApp.gsSwap().set("device.dinfo", treeNodeCurdev.get("lloc.dinfo"));
                    CmdHelper.callAction("actions.device.303902_slient_swap", -1, "");
                    UtilsField.save();
                } else {
                    if (cmdRequest._trcd.equals("303424")) {
                        treeNode.set("body.brand", btMsg.msg.substring(4, 6));
                        if (cmdRequest._h != null) {
                            UtilsField.setRetCode(treeNode, ErrorCode.SUCCESS);
                            Message message = new Message();
                            message.what = 0;
                            message.arg1 = 0;
                            message.obj = cmdRequest;
                            cmdRequest._rsp = treeNode.toJson();
                            cmdRequest._h.sendMessage(message);
                            return;
                        }
                        return;
                    }
                    if (cmdRequest._trcd.equals("303426")) {
                        treeNode.set("body.flag1", btMsg.msg.substring(4, 20));
                        if (cmdRequest._h != null) {
                            UtilsField.setRetCode(treeNode, ErrorCode.SUCCESS);
                            Message message2 = new Message();
                            message2.what = 0;
                            message2.arg1 = 0;
                            message2.obj = cmdRequest;
                            cmdRequest._rsp = treeNode.toJson();
                            cmdRequest._h.sendMessage(message2);
                            return;
                        }
                        return;
                    }
                    if (cmdRequest._trcd.equals("303402") && strSubstring4.equals("00")) {
                        String str = _lrecv + Hex.hexStringToString(btMsg.msg.substring(4)).toString();
                        _lrecv = str;
                        treeNode.set("body.firmware", str);
                        if (cmdRequest._h != null) {
                            UtilsField.setRetCode(treeNode, ErrorCode.SUCCESS);
                            Message message3 = new Message();
                            message3.what = 0;
                            message3.arg1 = 0;
                            message3.obj = cmdRequest;
                            cmdRequest._rsp = treeNode.toJson();
                            cmdRequest._h.sendMessage(message3);
                            return;
                        }
                        return;
                    }
                }
                if (cmdRequest._hbs != null) {
                    cmdRequest._hbs.sendEmptyMessage(0);
                }
                cmdRequest._bleparm = "suc";
                UtilsField.setRetCode(treeNode, ErrorCode.SUCCESS);
                CmdHelper.sendMessage(cmdRequest._slot, 0, treeNode);
                ConnTcp.putRequest(cmdRequest);
                UtilsDialog.hideWaiting();
                ActionBleSync.addResponse(cmdRequest._trcd);
                return;
            }
            if (strSubstring4.equals("A3") && strSubstring5.equals(Constants.VIA_REPORT_TYPE_SHARE_TO_QZONE)) {
                initNfc(treeNode, btMsg);
            }
        }
    }

    @Override // com.hyll.ble.IBleCmd
    public boolean getResponse(IBleCmd.BtMsg btMsg) {
        int length = this.buf.length();
        int i2 = this.mlen;
        if (length < i2) {
            return false;
        }
        String strSubstring = this.buf.substring(0, i2);
        this.buf = this.buf.substring(this.mlen);
        this.mlen = 0;
        return parseMsg(strSubstring, btMsg);
    }

    public boolean parseMsg(String str, IBleCmd.BtMsg btMsg) {
        if (str.length() < 6) {
            return false;
        }
        if (str.equals("BE00010101010101010101010101010101010101")) {
            String strBtkey = UtilsField.btkey(null);
            btmode = 2;
            LogManager.i("parsekey", strBtkey, new Object[0]);
            if (strBtkey.length() == 72) {
                BluetoothControl.sendCfg(strBtkey.substring(32));
            }
            return false;
        }
        if (!chkRsp(str)) {
            return false;
        }
        try {
            btMsg.pack = str;
            if (btencode) {
                String strSubstring = str.substring(4, 6);
                if (!strSubstring.equals("00")) {
                    if (strSubstring.equals("01")) {
                        str = str.substring(0, 6) + HMAes.AES_Key1_Decryption(Hex.hex2char(str.substring(6, str.length() - 2)), 16) + str.substring(str.length() - 2);
                    } else if (strSubstring.equals("02")) {
                        str = str.substring(0, 6) + HMAes.AES_Key2_Decryption(Hex.hex2char(str.substring(6, str.length() - 2)), 16) + str.substring(str.length() - 2);
                        if (btmode < 3 && str.startsWith("BE110200")) {
                            str = "BE1102A5" + str.substring(8);
                        }
                    }
                }
            }
            btMsg.type = str.substring(6, 8);
            btMsg.trsq = btMsg.type;
            btMsg.msg = str.substring(8, str.length() - 2);
            btMsg.trcd = btMsg.type;
            LogManager.i("lzh recv", btMsg.trsq + " pak: " + str, new Object[0]);
            return true;
        } catch (StringIndexOutOfBoundsException e) {
            e.printStackTrace();
            return true;
        } catch (Exception e2) {
            e2.printStackTrace();
            return true;
        }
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
    public void checkThread() {
        runThread();
    }

    private synchronized void runThread() {
        this._validseq++;
        this._stimer = System.currentTimeMillis();
        if (BluetoothControl.isConnected()) {
            if (btmode < 3) {
                if (this._stimer - this._rs_recvt > 8000) {
                    BluetoothControl.disconnect();
                    return;
                } else if (this._validseq % 4 == 0) {
                    sendValid();
                }
            }
            if (this._validseq % 2 == 0) {
                BluetoothControl.onReadRemoteRssi();
            }
            if (btmode == 3) {
                int i2 = this._validseq % 10;
            }
        }
        try {
            CmdRequest cmdRequest = this._req;
            if (cmdRequest != null) {
                long j = this._stimer;
                if (j > this._thtime) {
                    UtilsMsg.response(cmdRequest._slot, this._req._mode, ErrorCode.EX_BT_READ_TIMEOUT);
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
        String str3;
        String str4;
        String strAES_Key2_Encryption;
        int i2 = gsSequence + 1;
        gsSequence = i2;
        if (i2 > 255) {
            gsSequence = 0;
        }
        String strSubstring = (str2 + "000000000000000000000000000000000000").substring(0, 30);
        CmdRequest cmdRequest = this._req;
        if (cmdRequest != null && cmdRequest._seq.isEmpty()) {
            this._req._seq = String.format("%02X", Integer.valueOf(gsSequence));
        }
        if (z) {
            int i3 = btmode;
            if (i3 <= 1) {
                str3 = String.format("BE%02X01%s%s", 17, str, strSubstring);
            } else {
                str3 = (i3 >= 3 || UtilsField.roleid().equals("R02501")) ? String.format("BE%02X02%s%s", 17, str, strSubstring) : String.format("BE%02X02%s%s", 17, str, strSubstring);
            }
        } else {
            str3 = String.format("BE%02X00%s%s", 17, str, strSubstring);
        }
        if (z) {
            LogManager.i("send", str3, new Object[0]);
            int i4 = btmode;
            if (i4 <= 1) {
                strAES_Key2_Encryption = HMAes.AES_Key1_Encryption(Hex.hex2char(str3.substring(6)), 16);
            } else if (i4 < 3) {
                strAES_Key2_Encryption = HMAes.AES_Key2_Encryption(Hex.hex2char(str3.substring(6)), 16);
            } else {
                strAES_Key2_Encryption = HMAes.AES_Key2_Encryption(Hex.hex2char(str3.substring(6)), 16);
            }
            str4 = str3.substring(0, 6) + strAES_Key2_Encryption;
            LogManager.i("send en", str4, new Object[0]);
        } else {
            str4 = String.format("BE%02X00%s%s", 17, str, strSubstring);
        }
        int i5 = 0;
        for (char c : Hex.hex2char(str4)) {
            i5 += c;
        }
        return String.format("%s%02X", str4, Integer.valueOf(i5 % 256));
    }

    public String cmdTimer() {
        return getCmd("D4", "A1", btencode);
    }

    public void sendTimer() {
        BluetoothControl.sendCfg(cmdTimer());
    }

    public String cmdValid() {
        if (UtilsField.tid().length() == 11) {
            return getCmd("A3", this._paswd, btencode);
        }
        return getCmd("A3", this._paswd, btencode);
    }

    @Override // com.hyll.ble.IBleCmd
    public boolean isValid() {
        return btmode == 3;
    }

    public boolean isConnect() {
        return btmode != 0;
    }

    public String cmdStart(TreeNode treeNode, String str) {
        String str2;
        String str3;
        TreeNode treeNodeCurdev = UtilsField.curdev();
        try {
            String str4 = "1E";
            if (treeNode.getInt("303413") > 0) {
                str3 = String.format("%02X", Integer.valueOf(treeNode.getInt("303413")));
                DataHelper.setcfg("config.devcfg.303413", treeNode.getInt("303413") + "");
            } else {
                str3 = treeNodeCurdev != null ? String.format("%02X", Integer.valueOf(Integer.parseInt(DataHelper.getcfg("config.devcfg.303413")))) : "1E";
            }
            if (!str3.equals("00")) {
                str4 = str3;
            }
            int i2 = (Integer.parseInt(str4, 16) / 5) - 1;
            if (i2 < 0) {
                i2 = 0;
            }
            str2 = String.format("%02X", Integer.valueOf(i2));
        } catch (Exception unused) {
            str2 = "03";
        }
        return getCmd("D5", str + str2, btencode);
    }

    @Override // com.hyll.ble.IBleCmd
    public String getValid() {
        return getCmd("D5", "01000000", true);
    }

    @Override // com.hyll.ble.IBleCmd
    public String getCmd(String str, TreeNode treeNode) {
        if (str.equals("303130")) {
            return getCmd("D5", "02FF", true);
        }
        if (str.equals("303131")) {
            return getCmd("D5", "02FF", true);
        }
        if (str.equals("303125")) {
            return getCmd("D5", "05FF", true);
        }
        if (str.equals("303120")) {
            return cmdStart(treeNode, "04");
        }
        if (str.equals("303101")) {
            return getCmd("D5", "03FF", true);
        }
        if (str.equals("303103")) {
            return getCmd("D5", "0AFF", true);
        }
        if (str.equals("303110")) {
            return getCmd("D5", "00FF", true);
        }
        if (str.equals("303115")) {
            return getCmd("D5", "01FF", true);
        }
        if (str.equals("303132")) {
            return getCmd("D5", "07FF", true);
        }
        if (str.equals("303133")) {
            return getCmd("D5", "08FF", true);
        }
        if (str.equals("303136")) {
            return getCmd("D5", "0901", true);
        }
        if (str.equals("303137")) {
            return getCmd("D5", "0903", true);
        }
        if (str.equals("303106")) {
            this._req = null;
            UtilsDialog.hideWaiting();
            return getCmd("D3", "0101", btencode);
        }
        if (str.equals("303107")) {
            this._req = null;
            UtilsDialog.hideWaiting();
            return getCmd("D3", "0100", btencode);
        }
        if (str.equals("303188")) {
            this._req = null;
            UtilsDialog.hideWaiting();
            return getCmd("D3", "0401", btencode);
        }
        if (str.equals("303187")) {
            this._req = null;
            UtilsDialog.hideWaiting();
            return getCmd("D3", "0400", btencode);
        }
        if (str.equals("30318A")) {
            this._req = null;
            UtilsDialog.hideWaiting();
            return getCmd("D3", "0200", btencode);
        }
        if (str.equals("303184")) {
            this._req = null;
            UtilsDialog.hideWaiting();
            return getCmd("D3", "0201", btencode);
        }
        if (str.equals("303186")) {
            this._req = null;
            UtilsDialog.hideWaiting();
            return getCmd("D3", "0301", btencode);
        }
        if (str.equals("30318C")) {
            this._req = null;
            UtilsDialog.hideWaiting();
            return getCmd("D3", "0300", btencode);
        }
        if (str.equals("303189")) {
            this._req = null;
            UtilsDialog.hideWaiting();
            if (treeNode.get("operator").equals("0")) {
                return getCmd("D3", "0500", btencode);
            }
            return getCmd("D3", "0501", btencode);
        }
        if (str.equals("303402")) {
            return getCmd("D6", "00", btencode);
        }
        if (str.equals("303424")) {
            if (treeNode.get("operator").equals("0")) {
                return getCmd("D6", "0202", btencode);
            }
            return getCmd("D6", "0201" + treeNode.get("brand"), btencode);
        }
        if (str.equals("303426")) {
            return treeNode.get("operator").equals("0") ? getCmd("D6", "0302", btencode) : getCmd("D6", "0301" + String.format("%02X%s", Integer.valueOf(treeNode.getInt("idx")), treeNode.get("val")), btencode);
        }
        if (str.equals("303169") || str.equals("100140")) {
            this._req._bleparm = "303169";
            return getCmd("D6", "1100", btencode);
        }
        if (str.equals("303167")) {
            this._req._bleparm = "303167";
            return getCmd("D6", "110101" + String.format("%02X", Integer.valueOf(treeNode.getInt("idx"))), btencode);
        }
        if (str.equals("303168")) {
            this._req._bleparm = "303168";
            return getCmd("D6", "110102" + String.format("%02X", Integer.valueOf(treeNode.getInt("idx"))), btencode);
        }
        if (str.equals("303457")) {
            String cmd = getCmd("D6", "200101", btencode);
            UtilsApp.gsBtCtrl();
            if (!BluetoothControl.isBound(UtilsField.tid())) {
                new Handler(Looper.getMainLooper()).postDelayed(new Runnable() { // from class: com.hyll.ble.BleXY01.1
                    @Override // java.lang.Runnable
                    public void run() {
                        try {
                            UtilsApp.gsBtCtrl().createBond();
                        } catch (RuntimeException unused) {
                        }
                    }
                }, 1000L);
            }
            TreeNode treeNode2 = new TreeNode();
            treeNode2.clear();
            UtilsField.setRetCode(treeNode2, ErrorCode.SUCCESS);
            CmdHelper.sendMessage(this._req._slot, 0, treeNode2);
            MediaUtil.onCommand(this._req._trcd);
            this._req = null;
            UtilsDialog.hideWaiting();
            return cmd;
        }
        if (str.equals("303461")) {
            return getCmd("D6", "2101" + String.format("%02X", Integer.valueOf(treeNode.getInt("btpke"))), true);
        }
        if (str.equals("303462")) {
            this._req._bleparm = treeNode.get("btpkerate");
            return getCmd("D6", "2201" + String.format("%02X", Integer.valueOf(treeNode.getInt("btpkerate"))), true);
        }
        if (str.equals("303464")) {
            this._req._bleparm = treeNode.get("303464");
            return getCmd("D6", "3001" + String.format("%02X", Integer.valueOf(treeNode.getInt("303464"))), true);
        }
        if (str.equals("303465")) {
            this._req._bleparm = treeNode.get("303465");
            return getCmd("D6", "3101" + String.format("%02X", Integer.valueOf(treeNode.getInt("303465"))), true);
        }
        if (str.equals("303430")) {
            this._req._bleparm = treeNode.get("303430");
            return getCmd("D6", "2401" + String.format("%02X", Integer.valueOf(treeNode.getInt("303430"))), true);
        }
        if (str.equals("303431")) {
            this._req._bleparm = treeNode.get("303431");
            return getCmd("D6", "2501" + String.format("%02X", Integer.valueOf(treeNode.getInt("303431"))), true);
        }
        if (str.equals("303539")) {
            this._req._bleparm = treeNode.get("303539");
            return getCmd("D6", "A101" + String.format("%02x", Integer.valueOf(treeNode.getInt("303539"))), true);
        }
        if (str.equals("303438")) {
            this._req._bleparm = treeNode.get("gearbox");
            return getCmd("D6", "A101" + String.format("%02x", Integer.valueOf(treeNode.getInt("gearbox"))), true);
        }
        if (str.equals("30342A")) {
            this._req._bleparm = treeNode.get("30342A");
            return getCmd("D6", "2601" + String.format("%02X", Integer.valueOf(treeNode.getInt("30342A"))), true);
        }
        if (str.equals("30342B")) {
            this._req._bleparm = treeNode.get("30342B");
            return getCmd("D6", "2701" + treeNode.get("30342B"), true);
        }
        if (str.equals("30342C")) {
            this._req._bleparm = treeNode.get("30342C");
            return getCmd("D6", "2801" + treeNode.get("30342C"), true);
        }
        if (str.equals("30342E")) {
            this._req._bleparm = treeNode.get("30342E");
            return getCmd("D6", "2901" + treeNode.get("30342E"), true);
        }
        if (str.equals("30342D")) {
            this._req._bleparm = treeNode.get("30342D");
            return getCmd("D6", "2A01" + treeNode.get("30342D"), true);
        }
        if (str.equals("30341C")) {
            this._req._bleparm = treeNode.get("30341C");
            return getCmd("D6", "2B01" + treeNode.get("30341C"), true);
        }
        if (!str.equals("303538")) {
            return "";
        }
        this._req._bleparm = treeNode.get("303538");
        return getCmd("D6", "2C01" + treeNode.get("303538"), true);
    }

    @Override // com.hyll.ble.IBleCmd
    public int bleShake() {
        TreeNode treeNodeCurdev = UtilsField.curdev();
        if (treeNodeCurdev != null && BLESend.isValid() && UtilsField.isShake()) {
            if (treeNodeCurdev.getInt("lloc.lockst") > 0) {
                treeNodeCurdev.set("lloc.lockst", "0");
                BLESend.Unlock();
                MediaUtil.onMP("shake", MyApplication.getInstance(), 1);
                ControllerHelper.sendUpdate(0, null);
            } else {
                BLESend.Lock();
                treeNodeCurdev.set("lloc.lockst", "1");
                MediaUtil.onMP("shake", MyApplication.getInstance(), 1);
                ControllerHelper.sendUpdate(0, null);
            }
        }
        return 1;
    }
}
