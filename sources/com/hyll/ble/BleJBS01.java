package com.hyll.ble;

import android.os.Handler;
import android.os.Looper;
import android.os.Message;
import android.util.Log;
import com.alipay.sdk.m.u.b;
import com.hyll.Cmd.ActionBleSync;
import com.hyll.Cmd.CmdHelper;
import com.hyll.Cmd.CmdRequest;
import com.hyll.Cmd.ConnTcp;
import com.hyll.Cmd.SendTcpStatus;
import com.hyll.Controller.ControllerHelper;
import com.hyll.Data.DataHelper;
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
import org.altbeacon.beacon.logging.LogManager;

/* loaded from: classes2.dex */
public class BleJBS01 extends IBleCmd {
    static final int MODE_GET_RAND = 1;
    static final int MODE_SET_RAND = 2;
    static final int MODE_UNKNOWN = 0;
    static final int MODE_VALID = 3;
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
    String _defpaswd = "A30601020304050608090A0B0C0D0E0F";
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
            this._thtime = jCurrentTimeMillis + b.a;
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
        this._paswd = ("A306" + strBtkey).substring(0, 32);
        return 0;
    }

    @Override // com.hyll.ble.IBleCmd
    public void sendValid() {
        int i2 = btmode;
        if (i2 <= 1) {
            BluetoothControl.sendCfg("BE11D1A10102030405060708090A0B0C0D0E0FB9");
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
            BluetoothControl.sendCfg("BE11D1A10102030405060708090A0B0C0D0E0FB9");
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
                onMessage();
            }
            this.mlen = 0;
        }
        return true;
    }

    public void parserStatus(IBleCmd.BtMsg btMsg) {
        CmdRequest cmdRequest = this._req;
        TreeNode treeNodeCurdev = UtilsField.curdev();
        TreeNode treeNode = new TreeNode();
        TreeNode treeNode2 = new TreeNode();
        char[] cArrHex2char = Hex.hex2char(btMsg.msg);
        if (treeNodeCurdev == null || btMsg.msg.length() < 10) {
            return;
        }
        treeNode.copy(treeNodeCurdev.node("lloc"));
        String str = treeNode.get("lockst");
        String str2 = treeNode.get("eng");
        treeNode.set("tid", treeNodeCurdev.get("tid"));
        try {
            if ((cArrHex2char[4] & 2) > 0) {
                treeNode.set("eng", "1");
                treeNode.set("acc", "1");
                if (!treeNode.get("eng").equals(str2) && !str2.isEmpty()) {
                    if (this.init_st || (cmdRequest != null && cmdRequest._trcd.equals("303120"))) {
                        MediaUtil.onSuccess("303120");
                        this.init_st = false;
                    } else {
                        this.init_st = false;
                    }
                }
                if (cmdRequest != null && cmdRequest._trcd.equals("303120")) {
                    treeNode2.clear();
                    UtilsField.setRetCode(treeNode2, ErrorCode.SUCCESS);
                    CmdHelper.sendMessage(cmdRequest._slot, 0, treeNode2);
                    this._req = null;
                    UtilsDialog.hideWaiting();
                    ActionBleSync.addStatus(cmdRequest._trcd);
                }
            } else {
                treeNode.set("eng", "0");
                treeNode.set("acc", "0");
                if (!treeNode.get("eng").equals(str2) && !str2.isEmpty()) {
                    if (this.init_st || (cmdRequest != null && cmdRequest._trcd.equals("303125"))) {
                        MediaUtil.onSuccess("303125");
                        this.init_st = false;
                    } else {
                        this.init_st = false;
                    }
                }
                if (cmdRequest != null && cmdRequest._trcd.equals("303125")) {
                    treeNode2.clear();
                    UtilsField.setRetCode(treeNode2, ErrorCode.SUCCESS);
                    CmdHelper.sendMessage(cmdRequest._slot, 0, treeNode2);
                    this._req = null;
                    UtilsDialog.hideWaiting();
                    ActionBleSync.addStatus(cmdRequest._trcd);
                }
            }
            if ((cArrHex2char[5] & 1) == 0) {
                treeNode.set("lockst", "0");
                if (!treeNode.get("lockst").equals(str) && !str.isEmpty()) {
                    if (this.init_st || (cmdRequest != null && cmdRequest._trcd.equals("303115"))) {
                        MediaUtil.onSuccess("303115");
                        this.init_st = false;
                    } else {
                        this.init_st = false;
                    }
                }
                if (cmdRequest != null && cmdRequest._trcd.equals("303115")) {
                    treeNode2.clear();
                    UtilsField.setRetCode(treeNode2, ErrorCode.SUCCESS);
                    CmdHelper.sendMessage(cmdRequest._slot, 0, treeNode2);
                    this._req = null;
                    UtilsDialog.hideWaiting();
                    ActionBleSync.addStatus(cmdRequest._trcd);
                }
            } else {
                treeNode.set("lockst", "1");
                if (!treeNode.get("lockst").equals(str) && !str.isEmpty()) {
                    if (this.init_st || (cmdRequest != null && cmdRequest._trcd.equals("303110"))) {
                        MediaUtil.onSuccess("303110");
                        this.init_st = false;
                    } else {
                        this.init_st = false;
                    }
                }
                if (cmdRequest != null && cmdRequest._trcd.equals("303110")) {
                    treeNode2.clear();
                    UtilsField.setRetCode(treeNode2, ErrorCode.SUCCESS);
                    CmdHelper.sendMessage(cmdRequest._slot, 0, treeNode2);
                    this._req = null;
                    UtilsDialog.hideWaiting();
                    ActionBleSync.addStatus(cmdRequest._trcd);
                }
            }
            if (!btMsg.msg.substring(12, 14).equals("FF") && !btMsg.msg.substring(12, 14).equals("00")) {
                treeNode.set("volt", Integer.parseInt(btMsg.msg.substring(12, 14), 16) + "");
                treeNode.set("fmvolt", UtilsField.getStVoltStr(treeNode));
            }
            treeNode.set("sdt", System.currentTimeMillis() + "");
            LogManager.i("upd", "lloc.st", new Object[0]);
            SendTcpStatus.onStatusBt(treeNode);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void onMessage() {
        int i2;
        int i3;
        IBleCmd.BtMsg btMsg = new IBleCmd.BtMsg();
        TreeNode treeNode = new TreeNode();
        CmdRequest cmdRequest = this._req;
        if (!getResponse(btMsg) || btMsg.trcd == null || btMsg.type == null) {
            return;
        }
        if (btMsg.type.equals("D4")) {
            if (btMsg.msg.substring(0, 2).equals("A3")) {
                parserStatus(btMsg);
                return;
            }
            return;
        }
        if (btMsg.type.equals("D1")) {
            String strSubstring = btMsg.msg.substring(0, 2);
            String strSubstring2 = btMsg.msg.substring(2, 4);
            if (strSubstring.equals("A2")) {
                btmode = 2;
                btrand = btMsg.msg;
                HMAes.AES_Chang_Key2(Hex.hex2char(btMsg.msg));
                sendValid();
                UtilsField.updateBtSt();
                return;
            }
            if (strSubstring.equals("A5")) {
                if (strSubstring2.equals("01")) {
                    btmode = 3;
                    UtilsField.updateBtSt();
                    if (this._paswd.equals(this._defpaswd)) {
                        String strBtkey = UtilsField.btkey();
                        if (strBtkey.length() == 32) {
                            BluetoothControl.sendCfg(getCmd("D1", "A406" + strBtkey.substring(0, 28), true));
                            this._paswd = ("A306" + strBtkey).substring(0, 32);
                            return;
                        }
                        return;
                    }
                    return;
                }
                if (strSubstring2.equals("02")) {
                    this._paswd = this._defpaswd;
                    sendValid();
                    return;
                } else {
                    if (strSubstring2.equals("06")) {
                        ToastUtil.makeText("密码输入错误超5次,请断电后再上电重试", 17);
                        return;
                    }
                    return;
                }
            }
            return;
        }
        if (btMsg.type.equals("D2")) {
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
            String strSubstring3 = btMsg.msg.substring(0, 2);
            String strSubstring4 = btMsg.msg.substring(2, 4);
            TreeNode treeNodeCurdev = UtilsField.curdev();
            if (!strSubstring3.equals("A3") || treeNodeCurdev == null) {
                return;
            }
            TreeNode treeNodeNode = treeNodeCurdev.node("lloc");
            if (strSubstring4.equals("01")) {
                treeNodeNode.set("lockst", "0");
            } else {
                treeNodeNode.set("lockst", "1");
            }
            SendTcpStatus.onStatusBt(treeNodeNode);
            return;
        }
        if (btMsg.type.equals("D3")) {
            TreeNode treeNodeCurdev2 = UtilsField.curdev();
            if (cmdRequest != null && treeNodeCurdev2 != null) {
                String strSubstring5 = btMsg.msg.substring(0, 2);
                String strSubstring6 = btMsg.msg.substring(2, 4);
                this._req = null;
                Log.e("nfcsst", strSubstring5 + "-" + strSubstring6);
                UtilsDialog.hideWaiting();
                ActionBleSync.addResponse(cmdRequest._trcd);
                if (cmdRequest._trcd.equals("303457")) {
                    return;
                }
                if (cmdRequest._trcd.equals("303167") || cmdRequest._trcd.equals("303168") || cmdRequest._trcd.equals("303169") || (strSubstring5.equals("A3") && strSubstring6.equals(Constants.VIA_REPORT_TYPE_SHARE_TO_QZONE))) {
                    String strSubstring7 = btMsg.msg.substring(6, 8);
                    TreeNode treeNodeNode2 = treeNode.node("body.nfcs");
                    byte[] bArrHex2byte = Hex.hex2byte(strSubstring7);
                    for (int i4 = 0; i4 < 7; i4++) {
                        treeNodeNode2.set("[" + String.format("%04X", Integer.valueOf(i4)) + "].status", (bArrHex2byte[0] & (1 << i4)) > 0 ? "1" : "0");
                    }
                    treeNode.set("body.st", btMsg.msg.substring(6, 8));
                    Log.e("nfcsst", strSubstring7);
                    treeNode.set("sys_head.code", "303169");
                    treeNode.set("code", "303169");
                    if (cmdRequest._hbs != null) {
                        i2 = 0;
                        cmdRequest._hbs.sendEmptyMessage(0);
                    } else {
                        i2 = 0;
                    }
                    cmdRequest._bleparm = "suc";
                    UtilsField.setRetCode(treeNode, ErrorCode.SUCCESS);
                    CmdHelper.sendMessage(cmdRequest._slot, i2, treeNode);
                    ControllerHelper.onNotify(treeNode, treeNode);
                    return;
                }
                if (cmdRequest._trcd.equals("303430")) {
                    DataHelper.setcfg("config.devcfg.303430", cmdRequest._bleparm);
                    UtilsApp.gsSwap().set("device.dinfo", treeNodeCurdev2.get("lloc.dinfo"));
                    CmdHelper.callAction("actions.device.303902_slient_swap", -1, "");
                    UtilsField.save();
                } else if (cmdRequest._trcd.equals("303431")) {
                    DataHelper.setcfg("config.devcfg.303431", cmdRequest._bleparm);
                    UtilsApp.gsSwap().set("device.dinfo", treeNodeCurdev2.get("lloc.dinfo"));
                    CmdHelper.callAction("actions.device.303902_slient_swap", -1, "");
                    UtilsField.save();
                } else if (cmdRequest._trcd.equals("30342A")) {
                    DataHelper.setcfg("config.devcfg.30342A", cmdRequest._bleparm);
                    UtilsApp.gsSwap().set("device.dinfo", treeNodeCurdev2.get("lloc.dinfo"));
                    CmdHelper.callAction("actions.device.303902_slient_swap", -1, "");
                    UtilsField.save();
                } else if (cmdRequest._trcd.equals("30342B")) {
                    DataHelper.setcfg("config.devcfg.30342B", cmdRequest._bleparm);
                    UtilsApp.gsSwap().set("device.dinfo", treeNodeCurdev2.get("lloc.dinfo"));
                    CmdHelper.callAction("actions.device.303902_slient_swap", -1, "");
                    UtilsField.save();
                } else if (cmdRequest._trcd.equals("30342C")) {
                    DataHelper.setcfg("config.devcfg.30342C", cmdRequest._bleparm);
                    UtilsApp.gsSwap().set("device.dinfo", treeNodeCurdev2.get("lloc.dinfo"));
                    CmdHelper.callAction("actions.device.303902_slient_swap", -1, "");
                    UtilsField.save();
                } else if (cmdRequest._trcd.equals("30342E")) {
                    DataHelper.setcfg("config.devcfg.30342E", cmdRequest._bleparm);
                    UtilsApp.gsSwap().set("device.dinfo", treeNodeCurdev2.get("lloc.dinfo"));
                    CmdHelper.callAction("actions.device.303902_slient_swap", -1, "");
                    UtilsField.save();
                } else if (cmdRequest._trcd.equals("303539")) {
                    DataHelper.setcfg("config.devcfg.303539", cmdRequest._bleparm);
                    UtilsApp.gsSwap().set("device.dinfo", treeNodeCurdev2.get("lloc.dinfo"));
                    CmdHelper.callAction("actions.device.303902_slient_swap", -1, "");
                    UtilsField.save();
                } else if (cmdRequest._trcd.equals("303438")) {
                    treeNodeCurdev2.get("lloc.gearbox", cmdRequest._bleparm);
                    treeNodeCurdev2.set("lloc.bdt", System.currentTimeMillis() + "");
                    LogManager.i("upd", "lloc.st", new Object[0]);
                    ControllerHelper.sendUpdate(0, null);
                } else if (cmdRequest._trcd.equals("301506")) {
                    DataHelper.setcfg("config.devcfg.301506", cmdRequest._bleparm);
                    UtilsApp.gsSwap().set("device.dinfo", treeNodeCurdev2.get("lloc.dinfo"));
                    CmdHelper.callAction("actions.device.303902_slient_swap", -1, "");
                    UtilsField.save();
                } else if (cmdRequest._trcd.equals("30342D")) {
                    DataHelper.setcfg("config.devcfg.30342D", cmdRequest._bleparm);
                    UtilsApp.gsSwap().set("device.dinfo", treeNodeCurdev2.get("lloc.dinfo"));
                    CmdHelper.callAction("actions.device.303902_slient_swap", -1, "");
                    UtilsField.save();
                } else if (cmdRequest._trcd.equals("30341C")) {
                    DataHelper.setcfg("config.devcfg.30341C", cmdRequest._bleparm);
                    UtilsApp.gsSwap().set("device.dinfo", treeNodeCurdev2.get("lloc.dinfo"));
                    CmdHelper.callAction("actions.device.303902_slient_swap", -1, "");
                    UtilsField.save();
                } else if (cmdRequest._trcd.equals("303538")) {
                    DataHelper.setcfg("config.devcfg.303538", cmdRequest._bleparm);
                    UtilsApp.gsSwap().set("device.dinfo", treeNodeCurdev2.get("lloc.dinfo"));
                    CmdHelper.callAction("actions.device.303902_slient_swap", -1, "");
                    UtilsField.save();
                } else if (cmdRequest._trcd.equals("303461")) {
                    DataHelper.setcfg("config.devcfg.303461", cmdRequest._bleparm);
                    UtilsApp.gsSwap().set("device.dinfo", treeNodeCurdev2.get("lloc.dinfo"));
                    CmdHelper.callAction("actions.device.303902_slient_swap", -1, "");
                    UtilsField.save();
                } else if (cmdRequest._trcd.equals("303462")) {
                    DataHelper.setcfg("config.devcfg.303462", cmdRequest._bleparm);
                    UtilsApp.gsSwap().set("device.dinfo", treeNodeCurdev2.get("lloc.dinfo"));
                    CmdHelper.callAction("actions.device.303902_slient_swap", -1, "");
                    UtilsField.save();
                } else if (cmdRequest._trcd.equals("303402") && strSubstring6.equals("00")) {
                    treeNode.set("body.firmware", Hex.hexStringToString(btMsg.msg.substring(4)).toString());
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
                if (cmdRequest._hbs != null) {
                    i3 = 0;
                    cmdRequest._hbs.sendEmptyMessage(0);
                } else {
                    i3 = 0;
                }
                cmdRequest._bleparm = "suc";
                UtilsField.setRetCode(treeNode, ErrorCode.SUCCESS);
                CmdHelper.sendMessage(cmdRequest._slot, i3, treeNode);
                ConnTcp.putRequest(cmdRequest);
                return;
            }
            String strSubstring8 = btMsg.msg.substring(0, 2);
            String strSubstring9 = btMsg.msg.substring(2, 4);
            if (strSubstring8.equals("A3") && strSubstring9.equals(Constants.VIA_REPORT_TYPE_SHARE_TO_QZONE)) {
                String strSubstring10 = btMsg.msg.substring(6, 8);
                TreeNode treeNodeNode3 = treeNode.node("body.nfcs");
                byte[] bArrHex2byte2 = Hex.hex2byte(strSubstring10);
                for (int i5 = 0; i5 < 7; i5++) {
                    treeNodeNode3.set("[" + String.format("%04X", Integer.valueOf(i5)) + "].status", (bArrHex2byte2[0] & (1 << i5)) > 0 ? "1" : "0");
                }
                treeNode.set("body.st", btMsg.msg.substring(6, 8));
                Log.e("nfcsst", strSubstring10);
                treeNode.set("sys_head.code", "303169");
                treeNode.set("code", "303169");
                ControllerHelper.onNotify(treeNode, treeNode);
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
                str.substring(0, 6);
                int i2 = btmode;
                if (i2 <= 1) {
                    String strSubstring = str.substring(6, str.length() - 2);
                    LogManager.i("recve", strSubstring, new Object[0]);
                    str = str.substring(0, 6) + HMAes.AES_Key1_Decryption(Hex.hex2char(strSubstring), 16) + str.substring(str.length() - 2);
                    LogManager.i("recv", str, new Object[0]);
                } else if (i2 < 3) {
                    String strSubstring2 = str.substring(6, str.length() - 2);
                    LogManager.i("recv2e", strSubstring2, new Object[0]);
                    str = str.substring(0, 6) + HMAes.AES_Key1_Decryption(Hex.hex2char(strSubstring2), 16) + str.substring(str.length() - 2);
                    LogManager.i("recv2", str, new Object[0]);
                } else if (!str.substring(4, 6).equals("D2") && !str.substring(4, 8).equals("D1A5")) {
                    String strSubstring3 = str.substring(6, str.length() - 2);
                    LogManager.i("recv3e", strSubstring3, new Object[0]);
                    str = str.substring(0, 6) + HMAes.AES_Key2_Decryption(Hex.hex2char(strSubstring3), 16) + str.substring(str.length() - 2);
                    LogManager.i("recv3", str, new Object[0]);
                }
            }
            btMsg.type = str.substring(4, 6);
            btMsg.trsq = btMsg.type;
            btMsg.msg = str.substring(6, str.length() - 2);
            btMsg.trcd = btMsg.type;
        } catch (StringIndexOutOfBoundsException e) {
            e.printStackTrace();
        } catch (Exception e2) {
            e2.printStackTrace();
        }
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
    public void checkThread() {
        runThread();
    }

    private synchronized void runThread() {
        this._validseq++;
        this._stimer = System.currentTimeMillis();
        if (BluetoothControl.isConnected()) {
            if (btmode < 3 && this._validseq % 4 == 0) {
                sendValid();
            }
            if (this._validseq % 2 == 0) {
                BluetoothControl.onReadRemoteRssi();
            }
            if (btmode == 3 && this._validseq % 10 == 0) {
                sendTimer();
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
        String strAES_Key2_Encryption;
        int i2;
        int i3 = gsSequence + 1;
        gsSequence = i3;
        if (i3 > 255) {
            gsSequence = 0;
        }
        String strSubstring = (str2 + "000000000000000000000000000000000000").substring(0, 32);
        CmdRequest cmdRequest = this._req;
        if (cmdRequest != null && cmdRequest._seq.isEmpty()) {
            this._req._seq = String.format("%02X", Integer.valueOf(gsSequence));
        }
        String str3 = (!z || (i2 = btmode) <= 1 || i2 >= 3 || UtilsField.roleid().equals("R02501")) ? String.format("BE%02X%s%s", 17, str, strSubstring) : String.format("BE%02X%s%s", 17, str, strSubstring);
        int i4 = 0;
        for (char c : Hex.hex2char(str3)) {
            i4 += c;
        }
        int i5 = i4 % 256;
        if (z) {
            LogManager.i("send", str3, new Object[0]);
            int i6 = btmode;
            if (i6 <= 1) {
                strAES_Key2_Encryption = HMAes.AES_Key1_Encryption(Hex.hex2char(str3.substring(6)), 16);
            } else if (i6 < 3) {
                strAES_Key2_Encryption = HMAes.AES_Key2_Encryption(Hex.hex2char(str3.substring(6)), 16);
            } else {
                strAES_Key2_Encryption = HMAes.AES_Key2_Encryption(Hex.hex2char(str3.substring(6)), 16);
            }
            str3 = str3.substring(0, 6) + strAES_Key2_Encryption;
            LogManager.i("send en", str3, new Object[0]);
        }
        return String.format("%s%02X", str3, Integer.valueOf(i5));
    }

    public String cmdTimer() {
        return getCmd("D4", "A1", btencode);
    }

    public void sendTimer() {
        BluetoothControl.sendCfg(cmdTimer());
    }

    public String cmdValid() {
        if (UtilsField.tid().length() == 11) {
            return getCmd("D1", this._paswd, btencode);
        }
        return getCmd("D1", this._paswd, btencode);
    }

    public String cmdLock(String str) {
        return getCmd(Constants.VIA_REPORT_TYPE_SET_AVATAR, str, btencode);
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
        return cmdLock("01000000");
    }

    @Override // com.hyll.ble.IBleCmd
    public String getCmd(String str, TreeNode treeNode) {
        if (str.equals("303130")) {
            return getCmd("D2", "A102", true);
        }
        if (str.equals("303131")) {
            return getCmd("D2", "A102", true);
        }
        if (str.equals("303101")) {
            return getCmd("D2", "A103", true);
        }
        if (str.equals("303110")) {
            return getCmd("D2", "A100", true);
        }
        if (str.equals("303115")) {
            return getCmd("D2", "A101", true);
        }
        if (str.equals("303402")) {
            return getCmd("D3", "A100", btencode);
        }
        if (str.equals("303424")) {
            return getCmd("D3", "A102" + String.format("%02X", Integer.valueOf(treeNode.getInt("brand"))), btencode);
        }
        if (str.equals("303169")) {
            this._req._bleparm = "303169";
            return getCmd("D3", "A11100", btencode);
        }
        if (str.equals("303167")) {
            this._req._bleparm = "303167";
            return getCmd("D3", "A21101" + String.format("%02X", Integer.valueOf(treeNode.getInt("idx"))), btencode);
        }
        if (str.equals("303168")) {
            this._req._bleparm = "303168";
            return getCmd("D3", "A21102" + String.format("%02X", Integer.valueOf(treeNode.getInt("idx"))), btencode);
        }
        if (str.equals("303143")) {
            return getCmd("D3", "A21401", true);
        }
        if (str.equals("303144")) {
            return getCmd("D3", "A21400", true);
        }
        if (str.equals("303457")) {
            String cmd = getCmd("D3", "A22001", btencode);
            UtilsApp.gsBtCtrl();
            if (!BluetoothControl.isBound(UtilsField.tid())) {
                new Handler(Looper.getMainLooper()).postDelayed(new Runnable() { // from class: com.hyll.ble.BleJBS01.1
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
            this._req._bleparm = treeNode.get("btpke");
            return getCmd("D3", "A221" + String.format("%02X", Integer.valueOf(treeNode.getInt("btpke"))), true);
        }
        if (str.equals("303462")) {
            this._req._bleparm = treeNode.get("btpkerate");
            return getCmd("D3", "A222" + String.format("%02X", Integer.valueOf(treeNode.getInt("btpkerate"))), true);
        }
        if (str.equals("303430")) {
            this._req._bleparm = treeNode.get("303430");
            return getCmd("D3", "A224" + String.format("%02X", Integer.valueOf(treeNode.getInt("303430"))), true);
        }
        if (str.equals("303431")) {
            this._req._bleparm = treeNode.get("303431");
            return getCmd("D3", "A225" + String.format("%02X", Integer.valueOf(treeNode.getInt("303431"))), true);
        }
        if (str.equals("30342A")) {
            this._req._bleparm = treeNode.get("30342A");
            return getCmd("D3", "A226" + String.format("%02X", Integer.valueOf(treeNode.getInt("30342A"))), true);
        }
        if (str.equals("30342B")) {
            this._req._bleparm = treeNode.get("30342B");
            return getCmd("D3", "A227" + treeNode.get("30342B"), true);
        }
        if (str.equals("30342C")) {
            this._req._bleparm = treeNode.get("30342C");
            return getCmd("D3", "A228" + treeNode.get("30342C"), true);
        }
        if (str.equals("30342E")) {
            this._req._bleparm = treeNode.get("30342E");
            return getCmd("D3", "A229" + treeNode.get("30342E"), true);
        }
        if (str.equals("301506")) {
            this._req._bleparm = treeNode.get("301506");
            return getCmd("D3", "A22E" + treeNode.get("301506"), true);
        }
        if (str.equals("303539")) {
            this._req._bleparm = treeNode.get("303539");
            return getCmd("D3", "A22D" + String.format("%02x", Integer.valueOf(treeNode.getInt("303539"))), true);
        }
        if (str.equals("303438")) {
            this._req._bleparm = treeNode.get("gearbox");
            return getCmd("D6", "A101" + String.format("%02x", Integer.valueOf(treeNode.getInt("gearbox"))), true);
        }
        if (str.equals("30342D")) {
            this._req._bleparm = treeNode.get("30342D");
            return getCmd("D3", "A22A" + treeNode.get("30342D"), true);
        }
        if (str.equals("30341C")) {
            this._req._bleparm = treeNode.get("30341C");
            return getCmd("D3", "A22B" + treeNode.get("30341C"), true);
        }
        if (!str.equals("303538")) {
            return "";
        }
        this._req._bleparm = treeNode.get("303538");
        return getCmd("D3", "A22C" + treeNode.get("303538"), true);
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
