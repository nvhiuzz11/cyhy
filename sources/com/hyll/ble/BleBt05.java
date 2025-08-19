package com.hyll.ble;

import android.util.Log;
import com.alipay.sdk.m.n.a;
import com.google.android.material.timepicker.TimeModel;
import com.hyll.Cmd.CmdHelper;
import com.hyll.Cmd.CmdRequest;
import com.hyll.Cmd.SendTcpStatus;
import com.hyll.Controller.ControllerHelper;
import com.hyll.Controller.UnLockController;
import com.hyll.Data.DataHelper;
import com.hyll.Utils.ErrorCode;
import com.hyll.Utils.Hex;
import com.hyll.Utils.MediaUtil;
import com.hyll.Utils.MyApplication;
import com.hyll.Utils.Password;
import com.hyll.Utils.Shake;
import com.hyll.Utils.SpUtil;
import com.hyll.Utils.TreeNode;
import com.hyll.Utils.UtilsField;
import com.hyll.Utils.UtilsMsg;
import com.hyll.Utils.UtilsUUID;
import com.hyll.ble.IBleCmd;
import com.hyll.export.UtilsDialog;
import com.tencent.connect.common.Constants;
import java.security.InvalidKeyException;
import java.security.NoSuchAlgorithmException;
import java.util.Timer;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;
import javax.crypto.BadPaddingException;
import javax.crypto.IllegalBlockSizeException;
import javax.crypto.NoSuchPaddingException;
import org.altbeacon.beacon.logging.LogManager;

/* loaded from: classes2.dex */
public class BleBt05 extends IBleCmd {
    static final int MODE_GET_RAND = 1;
    static final int MODE_SET_RAND = 2;
    static final int MODE_UNKNOWN = 0;
    static final int MODE_VALID = 3;
    public static boolean btencode = true;
    static String btfirm = "";
    static int btmode = 0;
    static String btrand = "";
    static String btrandkey = "";
    static String enbtfirm = "";
    static String enbtrand = "";
    static int gsSequence;
    static int gsi;
    static int i;
    CmdRequest _req;
    long _stime;
    private long _stimer;
    long _thtime;
    private Timer _timer;
    String buf;
    private Lock _cmdlock = new ReentrantLock();
    private Lock _seqlock = new ReentrantLock();
    final String gsFill = "00000000000000000000000000000000";
    int mlen = 0;
    long _bleunlocked = 0;
    private Lock _lock = new ReentrantLock();
    private int _validseq = 0;
    public long _lstime = 0;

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
            this._thtime = jCurrentTimeMillis + 2000;
            if (cmd.equals("-")) {
                this._req = null;
                UtilsDialog.hideWaiting();
            } else if (!cmd.isEmpty()) {
                ControllerHelper.addLoadingText("lang.tips.command");
                ControllerHelper.addLoadingText("lang.tips.conn_tcp");
                ControllerHelper.addLoadingText("lang.tips.request");
                ControllerHelper.addLoadingText("lang.tips.wait_srv");
                BluetoothControl.sendCfg(cmd);
                ControllerHelper.addLoadingText("lang.tips.response");
                this._cmdlock.unlock();
            }
            return;
        }
        if (cmdRequest._hb != null) {
            cmdRequest._hb.sendEmptyMessage(0);
        }
    }

    @Override // com.hyll.ble.IBleCmd
    public void sendValid() {
        int i2 = btmode;
        if (i2 < 3 && i2 != 0) {
            BluetoothControl.sendCfg(cmdValid());
            gsi++;
        } else {
            if (i2 == 3 || BluetoothControl.connState() != 2) {
                return;
            }
            btmode = 1;
            BluetoothControl.sendCfg(cmdValid());
            gsi++;
        }
    }

    @Override // com.hyll.ble.IBleCmd
    public void setConnect(boolean z) {
        if (!z) {
            btmode = 0;
            clear();
            UtilsField.updateBtSt();
        } else {
            if (btencode) {
                btmode = 1;
            } else {
                btmode = 3;
            }
            this._bleunlocked = 0L;
            checkThread();
            UtilsField.updateBtSt();
        }
    }

    @Override // com.hyll.ble.IBleCmd
    public synchronized boolean onRecvice(String str) {
        this.buf += str;
        while (this.buf.length() > 2) {
            if (this.mlen == 0) {
                while (this.buf.length() >= 4 && !this.buf.substring(0, 4).equals("FF00") && !this.buf.substring(0, 4).equals("FF11") && !this.buf.substring(0, 4).equals("FF12")) {
                    this.buf = this.buf.substring(2);
                }
                if (this.buf.length() > 2) {
                    this.mlen = 40;
                }
            }
            if (this.mlen > 0) {
                if (this.buf.length() < this.mlen) {
                    return false;
                }
                onMessage();
            }
        }
        return false;
    }

    public void parserStatus(IBleCmd.BtMsg btMsg) throws NumberFormatException {
        TreeNode treeNodeCurdev = UtilsField.curdev();
        new TreeNode();
        TreeNode treeNode = new TreeNode();
        char[] cArrHex2char = Hex.hex2char(btMsg.msg);
        if (treeNodeCurdev == null || btMsg.msg.length() < 10) {
            return;
        }
        treeNode.copy(treeNodeCurdev.node("lloc"));
        try {
            char c = cArrHex2char[0];
            String str = treeNode.get("vst");
            if (str.length() != 16 || str.equals("0000000000000000")) {
                str = "0000001000000000";
            }
            treeNode.set("vst", btMsg.msg.substring(2, 8) + btMsg.msg.substring(10, 12) + btMsg.msg.substring(8, 10) + str.substring(10));
            if (!btMsg.msg.substring(12, 14).equals("FF")) {
                treeNode.set("volt", Integer.parseInt(btMsg.msg.substring(12, 14), 16) + "");
            }
            if (!btMsg.msg.substring(14, 16).equals("FF")) {
                treeNode.set("speed", Integer.parseInt(btMsg.msg.substring(14, 16), 16) + "");
            }
            if (!btMsg.msg.substring(16, 18).equals("FF")) {
                treeNode.set("fuel", Integer.parseInt(btMsg.msg.substring(16, 18), 16) + "");
            }
            if (!btMsg.msg.substring(18, 20).equals("FF")) {
                int i2 = Integer.parseInt(btMsg.msg.substring(18, 20), 16);
                if (i2 > 127) {
                    i2 += a.g;
                }
                treeNode.set("temp", i2 + "");
                treeNode.set("fmtmp", UtilsField.getStTempStr(treeNode));
            }
            if (!btMsg.msg.substring(20, 26).equals("FFFFFF")) {
                treeNode.set("mileage", Integer.parseInt(btMsg.msg.substring(20, 26), 16) + "");
            }
            UtilsField.parseVstStatus(treeNode);
            SendTcpStatus.onStatusBt(treeNode);
        } catch (NullPointerException | Exception unused) {
        }
    }

    public void parserStatus68(IBleCmd.BtMsg btMsg) {
        TreeNode treeNodeCurdev = UtilsField.curdev();
        new TreeNode();
        TreeNode treeNode = new TreeNode();
        char[] cArrHex2char = Hex.hex2char(btMsg.msg);
        if (treeNodeCurdev == null || btMsg.msg.length() < 10) {
            return;
        }
        treeNode.copy(treeNodeCurdev.node("lloc"));
        try {
            char c = cArrHex2char[0];
            String str = treeNode.get("vst");
            if (str.length() != 16 || str.equals("0000000000000000")) {
                str = "0000001000000000";
            }
            treeNode.set("vst", btMsg.msg.substring(2, 8) + btMsg.msg.substring(10, 12) + btMsg.msg.substring(8, 10) + str.substring(10));
            if (!btMsg.msg.substring(12, 14).equals("FF")) {
                treeNode.set("volt", Integer.parseInt(btMsg.msg.substring(12, 14), 16) + "");
            }
            if (!btMsg.msg.substring(14, 16).equals("FF")) {
                treeNode.set("speed", Integer.parseInt(btMsg.msg.substring(14, 16), 16) + "");
            }
            if (!btMsg.msg.substring(16, 18).equals("FF")) {
                treeNode.set("fuel", Integer.parseInt(btMsg.msg.substring(16, 18), 16) + "");
            }
            if (!btMsg.msg.substring(18, 20).equals("FF")) {
                treeNode.set("temp", (Integer.parseInt(btMsg.msg.substring(18, 20), 16) - 40.0f) + "");
                treeNode.set("fmtmp", UtilsField.getStTempStr(treeNode));
            }
            if (!btMsg.msg.substring(20, 26).equals("FFFFFF")) {
                treeNode.set("mileage", Integer.parseInt(btMsg.msg.substring(20, 26), 16) + "");
            }
            UtilsField.parseVstStatus(treeNode);
            SendTcpStatus.onStatusBt(treeNode);
        } catch (NullPointerException | Exception unused) {
        }
    }

    public void onMessage() throws NumberFormatException {
        IBleCmd.BtMsg btMsg = new IBleCmd.BtMsg();
        CmdRequest cmdRequest = this._req;
        if (!getResponse(btMsg) || btMsg.trcd == null || btMsg.type == null) {
            return;
        }
        if (btMsg.type.equals("69")) {
            parserStatus(btMsg);
            return;
        }
        if (btMsg.type.equals("31")) {
            btmode = 3;
            UtilsField.updateBtSt();
            if (UtilsField.btpke()) {
                sendBleUnlock();
                return;
            }
            return;
        }
        if (btMsg.type.equals("33")) {
            btrand = btMsg.trsq + btMsg.msg;
            btmode = 3;
            UtilsField.updateBtSt();
            return;
        }
        this._cmdlock.lock();
        TreeNode treeNode = new TreeNode();
        if (cmdRequest != null) {
            if (btMsg.trcd.equals(Constants.VIA_REPORT_TYPE_SET_AVATAR)) {
                if (cmdRequest._hbs != null) {
                    cmdRequest._hbs.sendEmptyMessage(0);
                }
                cmdRequest._bleparm = "suc";
                UtilsField.setRetCode(treeNode, ErrorCode.SUCCESS);
                CmdHelper.sendMessage(cmdRequest._slot, 0, treeNode);
                this._req = null;
                UtilsDialog.hideWaiting();
            } else if (cmdRequest._seq.equals(btMsg.trsq)) {
                if (cmdRequest._hbs != null) {
                    cmdRequest._hbs.sendEmptyMessage(0);
                }
                cmdRequest._bleparm = "suc";
                UtilsField.setRetCode(treeNode, ErrorCode.SUCCESS);
                CmdHelper.sendMessage(cmdRequest._slot, 0, treeNode);
                this._req = null;
                UtilsDialog.hideWaiting();
            }
        }
        this._cmdlock.unlock();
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

    public boolean parseMsg(String str, IBleCmd.BtMsg btMsg) throws NoSuchPaddingException, NoSuchAlgorithmException, InvalidKeyException {
        if (str.length() < 6) {
            return false;
        }
        if (str.equals("FF01010101010101010101010101010101010101")) {
            btmode = 2;
            return false;
        }
        if (str.equals("FF02020202020202020202020202020202020202")) {
            btmode = 2;
            return false;
        }
        if (!chkRsp(str)) {
            return false;
        }
        try {
            btMsg.pack = str;
            if (btencode) {
                String strSubstring = str.substring(2, 4);
                if (strSubstring.equals(Constants.VIA_REPORT_TYPE_SHARE_TO_QZONE)) {
                    String strSubstring2 = str.substring(6, str.length() - 2);
                    if (strSubstring2.length() % 32 != 0) {
                        return false;
                    }
                    SpUtil.getInstance().setBtKey(UtilsField.btkey(null));
                    str = str.substring(0, 6) + BleHelper.decrypt(strSubstring2) + str.substring(str.length() - 2);
                } else if (strSubstring.equals(Constants.VIA_REPORT_TYPE_SET_AVATAR)) {
                    String strSubstring3 = str.substring(6, str.length() - 2);
                    if (strSubstring3.length() % 32 != 0) {
                        return false;
                    }
                    SpUtil.getInstance().setBtKey(btrand);
                    str = str.substring(0, 6) + BleHelper.decrypt(strSubstring3) + str.substring(str.length() - 2);
                }
                Log.e("lzhEXTRA_DATA decode", str);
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
            if ((btmode < 3 || btrand.length() != 32) && this._validseq % 4 == 0) {
                sendValid();
            }
            if (btmode == 3 && this._validseq % 2 == 0) {
                BluetoothControl.onReadRemoteRssi();
            }
        }
        try {
            CmdRequest cmdRequest = this._req;
            if (cmdRequest != null) {
                if (cmdRequest._trcd.equals("303117") && System.currentTimeMillis() - this._req._tmsend > 1500) {
                    this._bleunlocked = 0L;
                    this._req = null;
                    return;
                }
                long j = this._stimer;
                if (j > this._thtime) {
                    if (this._req._hb != null) {
                        this._req._hb.sendEmptyMessage(0);
                    } else {
                        UtilsMsg.response(this._req._slot, this._req._mode, ErrorCode.EX_BT_SYNC_KEY);
                    }
                    this._req = null;
                } else if (j > this._req._expire - 3) {
                    UtilsDialog.hideWaiting();
                    UtilsMsg.response(this._req._slot, this._req._mode, ErrorCode.EX_BT_READ_TIMEOUT);
                    this._req = null;
                }
            }
        } catch (Exception unused) {
            UtilsDialog.hideWaiting();
        }
    }

    public String getCmd(String str, String str2, boolean z) throws BadPaddingException, NoSuchPaddingException, IllegalBlockSizeException, NoSuchAlgorithmException, InvalidKeyException {
        String str3;
        String str4;
        String strBtkey;
        UtilsField.btkey(null);
        int i2 = gsSequence + 1;
        gsSequence = i2;
        if (i2 > 255) {
            gsSequence = 0;
        }
        String strSubstring = (str2 + "00000000000000000000000000000000").substring(0, 30);
        CmdRequest cmdRequest = this._req;
        if (cmdRequest != null && cmdRequest._seq.isEmpty()) {
            this._req._seq = String.format("%02X", Integer.valueOf(gsSequence));
        }
        if (z) {
            str3 = btmode < 3 ? String.format("FF11%s%02X%s", str, Integer.valueOf(gsSequence), strSubstring) : String.format("FF12%s%02X%s", str, Integer.valueOf(gsSequence), strSubstring);
        } else {
            str3 = String.format("FF00%s%02X%s", str, Integer.valueOf(gsSequence), strSubstring);
        }
        LogManager.i("send", str3, new Object[0]);
        int i3 = 0;
        for (char c : Hex.hex2char(str3)) {
            i3 += c;
        }
        int i4 = i3 % 256;
        if (z) {
            String str5 = String.format("%02X%s", Integer.valueOf(gsSequence), strSubstring);
            if (btmode < 3) {
                strBtkey = UtilsField.btkey(null);
            } else {
                strBtkey = btrand;
            }
            SpUtil.getInstance().setBtKey(strBtkey);
            String strBleenc = BleHelper.bleenc(str5);
            if (btmode < 3) {
                str4 = String.format("FF11%s%s", str, strBleenc);
            } else {
                str4 = String.format("FF12%s%s", str, strBleenc);
            }
        } else {
            str4 = String.format("FF00%s%02X%s", str, Integer.valueOf(gsSequence), strSubstring);
        }
        return String.format("%s%02X", str4, Integer.valueOf(i4));
    }

    public String cmdTimer() {
        return getCmd("34", "", btencode);
    }

    public void sendTimer() {
        BluetoothControl.sendCfg(cmdTimer());
    }

    public String cmdValid() {
        return getCmd("33", btrandkey, btencode);
    }

    public String cmdBeacon(String str) {
        return getCmd("36", str, btencode);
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

    public String cmdStart(TreeNode treeNode, String str) {
        String str2;
        String str3;
        String str4;
        str2 = "1E";
        TreeNode treeNodeCurdev = UtilsField.curdev();
        try {
            if (treeNode.getInt("303413") > 0) {
                str4 = String.format("%02X", Integer.valueOf(treeNode.getInt("303413")));
            } else if (treeNodeCurdev != null) {
                str4 = DataHelper.getcfg("config.devcfg.303413");
                try {
                    str4 = String.format("%02X", Integer.valueOf(Integer.parseInt(str4)));
                } catch (Exception unused) {
                    str2 = str4;
                    str3 = str2;
                    return getCmd(Constants.VIA_REPORT_TYPE_SET_AVATAR, str + str3, btencode);
                }
            } else {
                str4 = "1E";
            }
            str2 = str4.equals("00") ? "1E" : str4;
            str3 = str2 + String.format("%02X", Integer.valueOf(Integer.parseInt(DataHelper.getcfg("config.devcfg.303410"))));
        } catch (Exception unused2) {
        }
        return getCmd(Constants.VIA_REPORT_TYPE_SET_AVATAR, str + str3, btencode);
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
        return cmdUnLock("01000000");
    }

    @Override // com.hyll.ble.IBleCmd
    public String getCmd(String str, TreeNode treeNode) {
        if (str.equals("303130")) {
            return cmdTrunkOpen();
        }
        if (str.equals("303131")) {
            return cmdTrunkClose();
        }
        if (str.equals("303096")) {
            if (treeNode.get(UnLockController.MODE).equals("1")) {
                return getCmd(Constants.VIA_REPORT_TYPE_SET_AVATAR, "02000000", btencode);
            }
            return getCmd(Constants.VIA_REPORT_TYPE_SET_AVATAR, "00020000", btencode);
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
            return cmdStart(treeNode, "020000");
        }
        if (str.equals("303121")) {
            return cmdStart(treeNode, "030000");
        }
        if (str.equals("303122")) {
            return cmdStart(treeNode, "070000");
        }
        if (str.equals("303101")) {
            return cmdPainc();
        }
        if (str.equals("303103")) {
            return cmdLock("00004000");
        }
        if (str.equals("303098")) {
            if (treeNode.get(UnLockController.MODE).equals("1")) {
                return cmdLock("00010000");
            }
            return cmdUnLock("01000000");
        }
        if (str.equals("303110")) {
            return cmdLock("00010000");
        }
        if (str.equals("303111")) {
            return cmdLock("00050000");
        }
        if (str.equals("303115")) {
            return cmdUnLock("01000000");
        }
        if (str.equals("303116")) {
            return cmdUnLock("05000000");
        }
        if (str.equals("303112")) {
            return cmdBeacon("00010000");
        }
        if (str.equals("303117")) {
            return cmdBeacon("01000000");
        }
        if (str.equals("303132")) {
            return cmdLock("00040000");
        }
        if (str.equals("303133")) {
            return cmdLock("04000000");
        }
        if (str.equals("303310")) {
            return UtilsField.curdev() == null ? "" : getCmd("38", String.format("%04X", Integer.valueOf(Integer.parseInt("" + treeNode.getBoolStr("vibrate_enable") + treeNode.getBoolStr("vibrate_call") + treeNode.getBoolStr("vibrate_sms") + treeNode.getBoolStr("dooropen_enable") + treeNode.getBoolStr("dooropen_call") + treeNode.getBoolStr("dooropen_sms") + "00" + treeNode.getBoolStr("start_enable") + treeNode.getBoolStr("start_call") + treeNode.getBoolStr("start_sms") + treeNode.getBoolStr("") + treeNode.getBoolStr("telectrl") + treeNode.getBoolStr("slience") + treeNode.getBoolStr("voltlow") + treeNode.getBoolStr("taskstart"), 2))), btencode);
        }
        if (str.equals("303311")) {
            return getCmd("3A", String.format("%04X", Integer.valueOf(Integer.parseInt("" + treeNode.getBoolStr("start") + treeNode.getBoolStr("stop") + treeNode.getBoolStr("lock") + treeNode.getBoolStr("unlock") + treeNode.getBoolStr("notifylock") + treeNode.getBoolStr("notifydoor") + "0000000000", 2))), btencode);
        }
        if (str.equals("303301")) {
            return getCmd("39", ("03" + String.format(TimeModel.ZERO_LEADING_NUMBER_FORMAT, Integer.valueOf(treeNode.get("passwd").length()))) + Hex.bytesToHexString(treeNode.get("passwd").getBytes()), btencode);
        }
        if (str.equals("303321")) {
            return getCmd("39", ("01" + String.format(TimeModel.ZERO_LEADING_NUMBER_FORMAT, Integer.valueOf(treeNode.get("drv_phone").length()))) + Hex.bytesToHexString(treeNode.get("drv_phone").getBytes()), btencode);
        }
        if (str.equals("303322")) {
            return getCmd("39", ("01" + String.format(TimeModel.ZERO_LEADING_NUMBER_FORMAT, Integer.valueOf(treeNode.get("ctlphone1").length()))) + Hex.bytesToHexString(treeNode.get("ctlphone1").getBytes()), btencode);
        }
        if (str.equals("303323")) {
            return getCmd("39", ("02" + String.format(TimeModel.ZERO_LEADING_NUMBER_FORMAT, Integer.valueOf(treeNode.get("ctlphone2").length()))) + Hex.bytesToHexString(treeNode.get("ctlphone2").getBytes()), btencode);
        }
        if (str.equals("303331")) {
            return getCmd("38", (("01" + String.format(TimeModel.ZERO_LEADING_NUMBER_FORMAT, Integer.valueOf(treeNode.get("idx").length()))) + Hex.bytesToHexString((treeNode.get("pname") + "000").getBytes()).substring(0, 6)) + Password.encode(treeNode.get("paswd")).substring(0, 8), btencode);
        }
        if (str.equals("303332")) {
            return getCmd("38", "02" + String.format(TimeModel.ZERO_LEADING_NUMBER_FORMAT, Integer.valueOf(treeNode.get("idx").length())), btencode);
        }
        if (str.equals("303333")) {
            return getCmd("38", "0300" + Password.encode(UtilsUUID.getClientSSN()).substring(0, 7), btencode);
        }
        return str.equals("303333") ? getCmd("38", "0400" + Password.encode(treeNode.get("paswd")).substring(0, 13), btencode) : "";
    }

    @Override // com.hyll.ble.IBleCmd
    public int sendBleUnlock() {
        if (!UtilsField.isBlePke()) {
            return 0;
        }
        long jCurrentTimeMillis = System.currentTimeMillis();
        if (!Shake.isScreenOn() || this._bleunlocked != 0 || jCurrentTimeMillis - this._lstime <= 900) {
            return -1;
        }
        this._lstime = jCurrentTimeMillis;
        BLESend.BleForceUnlock();
        this._bleunlocked = 1L;
        return 0;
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
