package com.hyll.ble;

import android.util.Log;
import com.alipay.sdk.m.u.b;
import com.google.android.material.timepicker.TimeModel;
import com.hyll.Cmd.CmdHelper;
import com.hyll.Cmd.CmdRequest;
import com.hyll.Cmd.SendTcpStatus;
import com.hyll.Controller.ControllerHelper;
import com.hyll.Data.DataHelper;
import com.hyll.Utils.ErrorCode;
import com.hyll.Utils.Hex;
import com.hyll.Utils.MediaUtil;
import com.hyll.Utils.MyApplication;
import com.hyll.Utils.SpUtil;
import com.hyll.Utils.TreeNode;
import com.hyll.Utils.UtilsField;
import com.hyll.Utils.UtilsMsg;
import com.hyll.ble.IBleCmd;
import com.hyll.export.UtilsDialog;
import com.tencent.connect.common.Constants;
import java.security.InvalidKeyException;
import java.security.NoSuchAlgorithmException;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;
import javax.crypto.BadPaddingException;
import javax.crypto.IllegalBlockSizeException;
import javax.crypto.NoSuchPaddingException;
import org.altbeacon.beacon.logging.LogManager;

/* loaded from: classes2.dex */
public class BleBt03 extends IBleCmd {
    static final int MODE_GET_RAND = 1;
    static final int MODE_SET_RAND = 2;
    static final int MODE_UNKNOWN = 0;
    static final int MODE_VALID = 3;
    static String _cmd = "";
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
    private Thread _timer;
    String buf;
    private Lock _cmdlock = new ReentrantLock();
    private Lock _seqlock = new ReentrantLock();
    final String gsFill = "00000000000000000000000000000000";
    int mlen = 0;
    private Lock _lock = new ReentrantLock();
    private long _validseq = 0;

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
        String cmd;
        checkThread();
        if (btmode == 3 && BluetoothControl.isConnected()) {
            if (cmdRequest._trcd.equals("303112") || cmdRequest._trcd.equals("303117") || cmdRequest._trcd.equals("303119")) {
                cmd = getCmd(cmdRequest._trcd, cmdRequest._keys);
            } else {
                this._req = cmdRequest;
                cmdRequest._seq = "";
                cmd = getCmd(cmdRequest._trcd, cmdRequest._keys);
                long jCurrentTimeMillis = System.currentTimeMillis();
                this._stime = jCurrentTimeMillis;
                this._thtime = jCurrentTimeMillis + b.a;
            }
            if (!cmd.isEmpty()) {
                BluetoothControl.sendCfg(cmd);
            } else {
                if (cmdRequest._hb != null) {
                    cmdRequest._hb.sendEmptyMessage(0);
                } else {
                    UtilsDialog.hideWaiting();
                }
                this._req = null;
            }
            return;
        }
        if (cmdRequest._hb != null) {
            cmdRequest._hb.sendEmptyMessage(0);
        } else {
            UtilsDialog.hideWaiting();
        }
        this._req = null;
    }

    @Override // com.hyll.ble.IBleCmd
    public void sendValid() {
        int i = btmode;
        if (i < 3 && i != 0) {
            BluetoothControl.sendCfg(cmdValid());
            gsi++;
        } else {
            if (i == 3 || BluetoothControl.connState() != 2) {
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
            UtilsField.updateBtSt();
            clear();
            return;
        }
        if (btencode) {
            gsi = 0;
            btmode = 1;
        } else {
            btmode = 3;
        }
        checkThread();
        String strBtkey = UtilsField.btkey(null);
        if (strBtkey.length() > 10) {
            LogManager.e("btkey", strBtkey.substring(strBtkey.length() - 8), new Object[0]);
        }
        UtilsField.updateBtSt();
    }

    @Override // com.hyll.ble.IBleCmd
    public boolean onRecvice(String str) {
        String str2 = this.buf + str;
        this.buf = str2;
        if (str2.length() > 2) {
            if (this.mlen == 0) {
                while (this.buf.length() >= 6 && (!this.buf.substring(0, 2).equals("FF") || !this.buf.substring(2, 4).equals("55"))) {
                    this.buf = this.buf.substring(2);
                }
                if (this.buf.length() >= 6) {
                    this.mlen = (Integer.parseInt(this.buf.substring(4, 6), 16) * 2) + 6;
                }
            }
            if (this.mlen > 0 && this.buf.length() >= this.mlen) {
                onMessage();
                return true;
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
            char c = cArrHex2char[0];
            String str = treeNode.get("vst");
            if (str.length() != 16 || str.equals("0000000000000000")) {
                str = "0000001000000000";
            }
            String str2 = btMsg.msg.substring(2, 8) + btMsg.msg.substring(10, 12) + btMsg.msg.substring(8, 10) + str.substring(10);
            treeNode.set("vst", str2);
            Log.e("lzhvst", str2);
            if (!btMsg.msg.substring(12, 14).equals("FF")) {
                treeNode.set("volt", Integer.parseInt(btMsg.msg.substring(12, 14), 16) + "");
            }
            if (!btMsg.msg.substring(14, 16).equals("FF")) {
                treeNode.set("speed", Integer.parseInt(btMsg.msg.substring(14, 16), 16) + "");
            }
            if (!btMsg.msg.substring(16, 18).equals("FF")) {
                treeNode.set("fuel", Integer.parseInt(btMsg.msg.substring(16, 18), 16) + "");
            }
            if (!btMsg.msg.substring(18, 26).equals("FFFFFFFF")) {
                treeNode.set("mileage", Integer.parseInt(btMsg.msg.substring(18, 26), 16) + "");
            }
            UtilsField.parseVstStatus(treeNode);
            SendTcpStatus.onStatusBt(treeNode);
        } catch (NullPointerException | Exception unused) {
        }
    }

    public synchronized void onMessage() {
        IBleCmd.BtMsg btMsg = new IBleCmd.BtMsg();
        TreeNode treeNode = new TreeNode();
        CmdRequest cmdRequest = this._req;
        if (getResponse(btMsg)) {
            if (btMsg.trcd != null && btMsg.type != null) {
                if (btMsg.type.equals("69")) {
                    parserStatus(btMsg);
                } else if (btMsg.type.equals("31")) {
                    btmode = 3;
                    UtilsField.updateBtSt();
                } else if (cmdRequest != null) {
                    if (cmdRequest._seq == null && btMsg.trcd.equals(Constants.VIA_REPORT_TYPE_SET_AVATAR)) {
                        UtilsDialog.hideWaiting();
                        cmdRequest._bleparm = "suc";
                        if (cmdRequest._hbs != null) {
                            cmdRequest._hbs.sendEmptyMessage(0);
                        }
                        treeNode.clear();
                        UtilsField.setRetCode(treeNode, ErrorCode.SUCCESS);
                        CmdHelper.sendMessage(cmdRequest._slot, 0, treeNode);
                        this._req = null;
                    } else if (cmdRequest._seq.equals(btMsg.trsq)) {
                        UtilsDialog.hideWaiting();
                        cmdRequest._bleparm = "suc";
                        if (cmdRequest._hbs != null) {
                            cmdRequest._hbs.sendEmptyMessage(0);
                        }
                        treeNode.clear();
                        UtilsField.setRetCode(treeNode, ErrorCode.SUCCESS);
                        CmdHelper.sendMessage(cmdRequest._slot, 0, treeNode);
                        this._req = null;
                    } else if (btMsg.trcd.equals(Constants.VIA_REPORT_TYPE_SET_AVATAR)) {
                        cmdRequest._bleparm = "suc";
                        if (cmdRequest._hbs != null) {
                            cmdRequest._hbs.sendEmptyMessage(0);
                        }
                        this._req = null;
                        UtilsDialog.hideWaiting();
                    }
                } else if (btMsg.trcd.equals(Constants.VIA_REPORT_TYPE_SET_AVATAR)) {
                    UtilsDialog.hideWaiting();
                }
            }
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

    public boolean parseMsg(String str, IBleCmd.BtMsg btMsg) throws NoSuchPaddingException, NoSuchAlgorithmException, InvalidKeyException {
        if (str.length() < 14) {
            return false;
        }
        if (chkRsp(str)) {
            try {
                btMsg.pack = str;
                if (btencode && !str.substring(10, 12).equals("00")) {
                    String strSubstring = str.substring(12, str.length() - 2);
                    if (strSubstring.length() % 32 == 0) {
                        SpUtil.getInstance().setBtKey(btrand);
                        str = str.substring(0, 12) + BleHelper.decrypt(strSubstring) + str.substring(str.length() - 2);
                    } else {
                        Log.e("lzhble invalid response", str);
                        return false;
                    }
                }
            } catch (NumberFormatException e) {
                e.printStackTrace();
            } catch (StringIndexOutOfBoundsException e2) {
                e2.printStackTrace();
            }
            if (str.substring(12, 14).equals("00")) {
                btmode = 1;
                if (!_trcd.equals("31")) {
                    String str2 = _cmd;
                    sendValid();
                    BluetoothControl.sendCfg(str2);
                    _trcd = "";
                } else {
                    sendValid();
                }
                return false;
            }
            btMsg.type = str.substring(12, 14);
            btMsg.trsq = str.substring(14, 16);
            btMsg.msg = str.substring(16, str.length() - 2);
            btMsg.trcd = btMsg.type;
            if (btMsg.msg == null) {
                btMsg.msg = "";
            }
            return true;
        }
        Log.e("lzhBLECY002", "invalid response:" + str);
        return false;
    }

    @Override // com.hyll.ble.IBleCmd
    public void clear() {
        this._lock.lock();
        if (this._timer != null) {
            this._timer = null;
        }
        this._lock.unlock();
    }

    @Override // com.hyll.ble.IBleCmd
    public void checkThread() {
        runThread();
    }

    private synchronized void runThread() {
        this._stimer = System.currentTimeMillis();
        this._validseq++;
        if (BluetoothControl.isConnected()) {
            if ((btmode < 3 || btrand.length() != 32) && this._validseq % 4 == 0) {
                sendValid();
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
                        UtilsDialog.hideWaiting();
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

    public String getCmd(String str, String str2, boolean z) throws BadPaddingException, NoSuchPaddingException, IllegalBlockSizeException, NoSuchAlgorithmException, InvalidKeyException {
        String str3;
        String strBtkey;
        UtilsField.btkey(null);
        int i = gsSequence + 1;
        gsSequence = i;
        if (i > 255) {
            gsSequence = 0;
        }
        String strSubstring = (str2 + "0000000000000000000000000000").substring(0, 28);
        CmdRequest cmdRequest = this._req;
        if (cmdRequest != null && (cmdRequest._seq == null || this._req._seq.isEmpty())) {
            this._req._seq = String.format("%02X", Integer.valueOf(gsSequence));
        }
        String str4 = btmode < 3 ? String.format("FF55%02X010311%s%02X%s", 20, str, Integer.valueOf(gsSequence), strSubstring) : String.format("FF55%02X010312%s%02X%s", 20, str, Integer.valueOf(gsSequence), strSubstring);
        LogManager.i("send", str4, new Object[0]);
        int i2 = 0;
        for (char c : Hex.hex2char(str4)) {
            i2 += c;
        }
        int i3 = i2 % 256;
        if (z) {
            String str5 = String.format("%s%02X%s", str, Integer.valueOf(gsSequence), strSubstring);
            if (btmode < 3) {
                strBtkey = UtilsField.btkey(null);
            } else {
                strBtkey = btrand;
            }
            SpUtil.getInstance().setBtKey(strBtkey);
            String strBleenc = BleHelper.bleenc(str5);
            str3 = btmode < 3 ? String.format("FF55%02X010311%s", 20, strBleenc) : String.format("FF55%02X010312%s", 20, strBleenc);
        } else {
            str3 = String.format("FF55%02X010100%s%02X%s", Integer.valueOf((strSubstring.length() / 2) + 0 + 6), str, Integer.valueOf(gsSequence), strSubstring);
        }
        String str6 = String.format("%s%02X", str3, Integer.valueOf(i3));
        if (!str.equals("31")) {
            _trcd = str;
            _cmd = str6;
        }
        return str6;
    }

    public String cmdTimer() {
        return getCmd("34", "", btencode);
    }

    public String cmdValid() {
        if (btrand.length() != 32) {
            btrandkey = "" + System.currentTimeMillis() + ((int) (System.currentTimeMillis() / 123456)) + ((int) (System.currentTimeMillis() / 1234567)) + ((int) (System.currentTimeMillis() / 12345678));
            String str = btrandkey + "00000000000000000000000000000000";
            btrandkey = str;
            btrandkey = str.substring(0, 28);
            btrand = btrandkey + "FFFF";
        }
        return getCmd("31", btrandkey, btencode);
    }

    public String cmdLock(String str) {
        return getCmd(Constants.VIA_REPORT_TYPE_SET_AVATAR, str, btencode);
    }

    public String cmdBeacon(String str) {
        return getCmd("36", str, btencode);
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
        if (str.equals("303124")) {
            return cmdStop("00002000");
        }
        if (str.equals("303125")) {
            return cmdStop("00020000");
        }
        if (str.equals("303126")) {
            return cmdStop("00020000");
        }
        if (str.equals("303127")) {
            return cmdStop("00020000");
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
            return cmdBeacon("01000000");
        }
        if (str.equals("303117")) {
            return cmdBeacon("00010000");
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
        return str.equals("303323") ? getCmd("39", ("02" + String.format(TimeModel.ZERO_LEADING_NUMBER_FORMAT, Integer.valueOf(treeNode.get("ctlphone2").length()))) + Hex.bytesToHexString(treeNode.get("ctlphone2").getBytes()), btencode) : "";
    }

    @Override // com.hyll.ble.IBleCmd
    public int bleShake() {
        TreeNode treeNodeCurdev = UtilsField.curdev();
        if (treeNodeCurdev != null && BLESend.isValid()) {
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
