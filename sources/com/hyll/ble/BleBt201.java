package com.hyll.ble;

import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import com.alipay.sdk.m.u.b;
import com.hyll.Cmd.ActionBleSync;
import com.hyll.Cmd.CmdHelper;
import com.hyll.Cmd.CmdRequest;
import com.hyll.Cmd.SendTcpStatus;
import com.hyll.Controller.ControllerHelper;
import com.hyll.Data.DataHelper;
import com.hyll.Utils.ErrorCode;
import com.hyll.Utils.Hex;
import com.hyll.Utils.MediaUtil;
import com.hyll.Utils.MyApplication;
import com.hyll.Utils.Shake;
import com.hyll.Utils.SpUtil;
import com.hyll.Utils.TreeNode;
import com.hyll.Utils.UtilsField;
import com.hyll.Utils.UtilsMsg;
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
public class BleBt201 extends IBleCmd {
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
            this._thtime = jCurrentTimeMillis + b.a;
            ControllerHelper.addLoadingText("lang.tips.command");
            ControllerHelper.addLoadingText("lang.tips.conn_tcp");
            ControllerHelper.addLoadingText("lang.tips.request");
            ControllerHelper.addLoadingText("lang.tips.wait_srv");
            BluetoothControl.sendCfg(cmd);
            ControllerHelper.addLoadingText("lang.tips.response");
            this._cmdlock.unlock();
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
            return;
        }
        if (btencode) {
            btmode = 1;
        } else {
            btmode = 3;
        }
        this._bleunlocked = 0L;
        checkThread();
        LogManager.i("conn", "BleBt201", new Object[0]);
        UtilsField.updateBtSt();
    }

    @Override // com.hyll.ble.IBleCmd
    public synchronized boolean onRecvice(String str) {
        this.buf += str;
        while (this.buf.length() > 2) {
            while (this.buf.length() >= 4 && (!this.buf.substring(0, 2).equals("FF") || (!this.buf.substring(2, 4).equals("00") && !this.buf.substring(2, 4).equals(Constants.VIA_REPORT_TYPE_SHARE_TO_QZONE) && !this.buf.substring(2, 4).equals("30") && !this.buf.substring(2, 4).equals(Constants.VIA_REPORT_TYPE_SET_AVATAR)))) {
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
            Log.e("vst", str2);
            if (!btMsg.msg.substring(14, 16).equals("FF") && !btMsg.msg.substring(14, 16).equals("00")) {
                treeNode.set("volt", Integer.parseInt(btMsg.msg.substring(14, 16), 16) + "");
            }
            if (!btMsg.msg.substring(16, 18).equals("FF")) {
                treeNode.set("speed", Integer.parseInt(btMsg.msg.substring(14, 16), 16) + "");
            }
            if (!btMsg.msg.substring(18, 20).equals("FF") && !btMsg.msg.substring(18, 20).equals("00")) {
                treeNode.set("fuel", Integer.parseInt(btMsg.msg.substring(18, 20), 16) + "");
            }
            if (!btMsg.msg.substring(20, 26).equals("FFFFFF") && !btMsg.msg.substring(20, 26).equals(ErrorCode.SUCCESS)) {
                treeNode.set("mileage", Integer.parseInt(btMsg.msg.substring(20, 26), 16) + "");
            }
            UtilsField.parseVstStatus(treeNode);
            SendTcpStatus.onStatusBt(treeNode);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void onMessage() throws NumberFormatException {
        String str;
        IBleCmd.BtMsg btMsg = new IBleCmd.BtMsg();
        TreeNode treeNode = new TreeNode();
        CmdRequest cmdRequest = this._req;
        if (!getResponse(btMsg) || btMsg.trcd == null || btMsg.type == null) {
            return;
        }
        if (btMsg.type.equals("69")) {
            parserStatus(btMsg);
            return;
        }
        if (btMsg.type.equals("31") || btMsg.type.equals("35") || btMsg.type.equals("33")) {
            btmode = 3;
            btrand = btMsg.trsq + btMsg.msg;
            UtilsField.updateBtSt();
            return;
        }
        if (btMsg.type.equals(Constants.VIA_REPORT_TYPE_SHARE_TO_QQ) || btMsg.type.equals(Constants.VIA_REPORT_TYPE_SHARE_TO_QZONE)) {
            UtilsDialog.hideWaiting();
            String strSubstring = btMsg.msg.substring(0, 2);
            try {
                if (strSubstring.equals("00") && btMsg.msg.length() >= 14) {
                    str = "0";
                    if (btMsg.msg.substring(2, 6).equals("0113")) {
                        int i2 = Integer.parseInt(btMsg.msg.substring(6, 8), 16);
                        treeNode.set("body.btpke", (i2 & 1) > 0 ? "1" : "0");
                        treeNode.set("body.pkeengon", (i2 & 2) > 0 ? "1" : "0");
                        treeNode.set("body.rssi_unlock", Integer.parseInt(btMsg.msg.substring(8, 10), 16) + "");
                        treeNode.set("body.rssi_lock", Integer.parseInt(btMsg.msg.substring(10, 12), 16) + "");
                    } else {
                        if (!btMsg.msg.substring(2, 6).equals("0111")) {
                            if (cmdRequest != null) {
                                UtilsField.setRetCode(treeNode, ErrorCode.SUCCESS);
                                CmdHelper.sendMessage(cmdRequest._slot, 0, treeNode);
                                return;
                            }
                            return;
                        }
                        if (!btMsg.msg.substring(6, 8).equals("00")) {
                            str = "1";
                        }
                        treeNode.set("body.btpke", str);
                        TreeNode treeNodeCurdev = UtilsField.curdev();
                        if (treeNodeCurdev != null) {
                            treeNodeCurdev.set("rssi_get", Integer.parseInt(btMsg.msg.substring(8, 10), 16) + "");
                        }
                        treeNode.set("body.rssi_get", Integer.parseInt(btMsg.msg.substring(8, 10), 16) + "");
                    }
                } else if (strSubstring.equals("01") && cmdRequest != null) {
                    UtilsField.setRetCode(treeNode, ErrorCode.EX_CONTROL_FAILED);
                    CmdHelper.sendMessage(cmdRequest._slot, 0, treeNode);
                    return;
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
        this._cmdlock.lock();
        if (cmdRequest != null) {
            if (btMsg.trcd.equals(Constants.VIA_REPORT_TYPE_SET_AVATAR)) {
                if (cmdRequest._trcd.equals("303117")) {
                    BLESend._tmunlock = System.currentTimeMillis();
                    this.pkecmd = "";
                    ActionBleSync.addResponse(cmdRequest._trcd);
                } else if (cmdRequest._trcd.equals("303118")) {
                    this.pkecmd = "";
                    ActionBleSync.addResponse(cmdRequest._trcd);
                } else if (cmdRequest._trcd.equals("303112")) {
                    BLESend._tmlock = System.currentTimeMillis();
                    this.pkecmd = "";
                    ActionBleSync.addResponse(cmdRequest._trcd);
                } else if (cmdRequest._trcd.equals("303113")) {
                    this.pkecmd = "";
                    ActionBleSync.addResponse(cmdRequest._trcd);
                } else {
                    if (cmdRequest._hbs != null) {
                        cmdRequest._hbs.sendEmptyMessage(0);
                    }
                    cmdRequest._bleparm = "suc";
                    UtilsField.setRetCode(treeNode, ErrorCode.SUCCESS);
                    CmdHelper.sendMessage(cmdRequest._slot, 0, treeNode);
                    this._req = null;
                    UtilsDialog.hideWaiting();
                }
            } else if (cmdRequest._seq.equals(btMsg.trsq)) {
                if (cmdRequest._trcd.equals("303117")) {
                    BLESend._tmunlock = System.currentTimeMillis();
                    this.pkecmd = "";
                } else {
                    if (cmdRequest._hbs != null) {
                        cmdRequest._hbs.sendEmptyMessage(0);
                    }
                    cmdRequest._bleparm = "suc";
                    UtilsField.setRetCode(treeNode, ErrorCode.SUCCESS);
                    CmdHelper.sendMessage(cmdRequest._slot, 0, treeNode);
                    this._req = null;
                    UtilsDialog.hideWaiting();
                }
                ActionBleSync.addResponse(cmdRequest._trcd);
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
        LogManager.i("parse", strSubstring, new Object[0]);
        return parseMsg(strSubstring, btMsg);
    }

    public boolean parseMsg(String str, IBleCmd.BtMsg btMsg) {
        if (str.length() < 6) {
            return false;
        }
        if (str.equals("FF00010101010101010101010101010101010101")) {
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
                String strSubstring = str.substring(2, 4);
                if (!strSubstring.equals("00")) {
                    LogManager.e("enkey", strSubstring, new Object[0]);
                }
                if (strSubstring.equals(Constants.VIA_REPORT_TYPE_SHARE_TO_QZONE)) {
                    String strSubstring2 = str.substring(6, str.length() - 2);
                    if (strSubstring2.length() % 32 != 0) {
                        return false;
                    }
                    SpUtil.getInstance().setBtKey(UtilsField.btkey(null));
                    String strDecrypt = BleHelper.decrypt(strSubstring2);
                    LogManager.e("11 enkey", strSubstring2 + " de:" + strDecrypt, new Object[0]);
                    str = str.substring(0, 6) + strDecrypt + str.substring(str.length() - 2);
                } else if (strSubstring.equals(Constants.VIA_REPORT_TYPE_SET_AVATAR)) {
                    String strSubstring3 = str.substring(6, str.length() - 2);
                    if (strSubstring3.length() % 32 != 0) {
                        return false;
                    }
                    SpUtil.getInstance().setBtKey(btrand);
                    String strDecrypt2 = BleHelper.decrypt(strSubstring3);
                    LogManager.e("12 enkey", strSubstring3 + " de:" + strDecrypt2, new Object[0]);
                    str = str.substring(0, 6) + strDecrypt2 + str.substring(str.length() - 2);
                } else if (strSubstring.equals("30")) {
                    String strSubstring4 = str.substring(6, str.length() - 2);
                    if (strSubstring4.length() % 32 != 0) {
                        return false;
                    }
                    SpUtil.getInstance().setBtKey(UtilsField.btkey(null).substring(0, 32));
                    String strDecrypt3 = BleHelper.decrypt(strSubstring4);
                    LogManager.e("30 enkey", strSubstring4 + " de:" + strDecrypt3, new Object[0]);
                    str = str.substring(0, 6) + strDecrypt3 + str.substring(str.length() - 2);
                }
            }
            btMsg.type = str.substring(4, 6);
            btMsg.trsq = str.substring(6, 8);
            btMsg.msg = str.substring(8, str.length() - 2);
            btMsg.trcd = btMsg.type;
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
                        UtilsMsg.response(this._req._slot, this._req._mode, ErrorCode.EX_BT_READ_TIMEOUT);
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
        String str4;
        String strBtkey;
        UtilsField.btkey(null);
        int i2 = gsSequence + 1;
        gsSequence = i2;
        if (i2 > 255) {
            gsSequence = 0;
        }
        String strSubstring = (str2 + "0000000000000000000000000000").substring(0, 30);
        CmdRequest cmdRequest = this._req;
        if (cmdRequest != null && cmdRequest._seq.isEmpty()) {
            this._req._seq = String.format("%02X", Integer.valueOf(gsSequence));
        }
        if (!z) {
            str3 = String.format("FF00%s%02X%s", str, Integer.valueOf(gsSequence), strSubstring);
        } else if (btmode < 3) {
            str3 = UtilsField.roleid().equals("R02501") ? String.format("FF30%s%02X%s", str, Integer.valueOf(gsSequence), strSubstring) : String.format("FF11%s%02X%s", str, Integer.valueOf(gsSequence), strSubstring);
        } else {
            str3 = String.format("FF12%s%02X%s", str, Integer.valueOf(gsSequence), strSubstring);
        }
        LogManager.i("EXTRA_DATA BLE Send", str3, new Object[0]);
        int i3 = 0;
        for (char c : Hex.hex2char(str3)) {
            i3 += c;
        }
        int i4 = i3 % 256;
        if (z) {
            String str5 = String.format("%02X%s", Integer.valueOf(gsSequence), strSubstring);
            if (btmode < 3) {
                if (UtilsField.roleid().equals("R02501")) {
                    strBtkey = UtilsField.btkey(null);
                    if (strBtkey.length() >= 32) {
                        strBtkey = strBtkey.substring(0, 32);
                    }
                    LogManager.i("cmd 30", strBtkey, new Object[0]);
                } else {
                    strBtkey = UtilsField.btkey(null);
                    LogManager.i("cmd 11", strBtkey, new Object[0]);
                }
            } else {
                strBtkey = btrand;
                LogManager.i("cmd 12", strBtkey, new Object[0]);
            }
            SpUtil.getInstance().setBtKey(strBtkey);
            String strBleenc = BleHelper.bleenc(str5);
            if (btmode < 3) {
                if (UtilsField.roleid().equals("R02501")) {
                    str4 = String.format("FF30%s%s", str, strBleenc);
                } else {
                    str4 = String.format("FF11%s%s", str, strBleenc);
                }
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
        if (UtilsField.roleid().equals("R02501")) {
            if (UtilsField.tid().length() == 11) {
                return getCmd("33", Constants.VIA_REPORT_TYPE_SET_AVATAR, btencode);
            }
            return getCmd("35", "01", btencode);
        }
        if (UtilsField.tid().length() == 11) {
            return getCmd("33", Constants.VIA_REPORT_TYPE_SET_AVATAR, btencode);
        }
        return getCmd("31", Constants.VIA_REPORT_TYPE_SET_AVATAR, btencode);
    }

    public String cmdLock(String str) {
        return getCmd(Constants.VIA_REPORT_TYPE_SET_AVATAR, str, btencode);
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
            String str5 = DataHelper.getcfg("config.devcfg.303410");
            str2 = str4.equals("00") ? "1E" : str4;
            if (str5.equals("0")) {
                str5 = Constants.VIA_SHARE_TYPE_PUBLISHVIDEO;
            }
            str3 = str2 + String.format("%02X", Integer.valueOf(Integer.parseInt(str5)));
        } catch (Exception unused2) {
        }
        return getCmd(Constants.VIA_REPORT_TYPE_SET_AVATAR, str + str3, btencode);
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
            return cmdLock("06");
        }
        if (str.equals("303131")) {
            return cmdLock("07");
        }
        if (str.equals("303124")) {
            return cmdLock(Constants.VIA_REPORT_TYPE_SHARE_TO_QQ);
        }
        if (str.equals("303125")) {
            return cmdLock("04");
        }
        if (str.equals("303126")) {
            return cmdLock("0E");
        }
        if (str.equals("303127")) {
            return cmdLock("0F");
        }
        if (str.equals("303120")) {
            return cmdStart(treeNode, "03");
        }
        if (str.equals("303121")) {
            return cmdStart(treeNode, "0C");
        }
        if (str.equals("303122")) {
            return cmdStart(treeNode, "0D");
        }
        if (str.equals("303101")) {
            return cmdLock("05");
        }
        if (str.equals("303103")) {
            return cmdLock("61");
        }
        if (str.equals("303110")) {
            return cmdLock("01");
        }
        if (str.equals("303111")) {
            return cmdLock("0A");
        }
        if (str.equals("303112")) {
            return cmdLock("51");
        }
        if (str.equals("303113")) {
            return cmdLock("51");
        }
        if (str.equals("303115")) {
            return cmdLock("02");
        }
        if (str.equals("303116")) {
            return cmdLock("0B");
        }
        if (str.equals("303117")) {
            return cmdLock("52");
        }
        if (str.equals("303118")) {
            return cmdLock("52");
        }
        if (str.equals("303132")) {
            return cmdLock("08");
        }
        if (str.equals("303133")) {
            return cmdLock("09");
        }
        if (str.equals("303136")) {
            return cmdLock(Constants.VIA_REPORT_TYPE_WPA_STATE);
        }
        if (str.equals("303137")) {
            return cmdLock(Constants.VIA_REPORT_TYPE_START_WAP);
        }
        if (str.equals("303457")) {
            try {
                String strCmdLock = cmdLock("53");
                UtilsDialog.showWaiting();
                BluetoothControl.setConnDelay(5900);
                new Handler(Looper.getMainLooper()).postDelayed(new Runnable() { // from class: com.hyll.ble.BleBt201.1
                    @Override // java.lang.Runnable
                    public void run() {
                        BluetoothControl.disconnect();
                        UtilsDialog.showWaiting();
                    }
                }, 200L);
                new Handler(Looper.getMainLooper()).postDelayed(new Runnable() { // from class: com.hyll.ble.BleBt201.2
                    @Override // java.lang.Runnable
                    public void run() {
                        UtilsDialog.hideWaiting();
                    }
                }, 7000L);
                return strCmdLock;
            } catch (Exception unused) {
                TreeNode treeNode2 = new TreeNode();
                treeNode2.clear();
                UtilsField.setRetCode(treeNode2, ErrorCode.SUCCESS);
                CmdHelper.sendMessage(this._req._slot, 0, treeNode2);
                MediaUtil.onCommand(this._req._trcd);
                this._req = null;
                UtilsDialog.hideWaiting();
                return "-";
            }
        }
        if (str.equals("303463")) {
            return getCmd(Constants.VIA_REPORT_TYPE_SHARE_TO_QQ, "0111", true);
        }
        if (!str.equals("303461")) {
            return "";
        }
        if (treeNode.get("operator").equals("1")) {
            return getCmd(Constants.VIA_REPORT_TYPE_SHARE_TO_QZONE, String.format("0113%02X%02X%02X", Integer.valueOf(treeNode.getInt("btpke") | (treeNode.getInt("pkeengon") << 1)), Integer.valueOf(treeNode.getInt("rssi_unlock")), Integer.valueOf(treeNode.getInt("rssi_lock"))), true);
        }
        return getCmd(Constants.VIA_REPORT_TYPE_SHARE_TO_QQ, "0113", true);
    }

    @Override // com.hyll.ble.IBleCmd
    public int sendBleUnlock() {
        if (!UtilsField.isBlePke()) {
            return 0;
        }
        long jCurrentTimeMillis = System.currentTimeMillis();
        if (!Shake.isScreenOn() || this._bleunlocked >= 3 || jCurrentTimeMillis - this._lstime <= 900) {
            return -1;
        }
        this._lstime = jCurrentTimeMillis;
        BLESend.BleForceUnlock();
        long j = this._bleunlocked + 1;
        this._bleunlocked = j;
        if (j >= 3) {
            BLESend._tmunlock = jCurrentTimeMillis;
        }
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
