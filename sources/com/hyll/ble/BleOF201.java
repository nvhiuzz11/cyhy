package com.hyll.ble;

import android.os.Handler;
import android.os.Looper;
import android.util.Log;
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
import com.hyll.Utils.SpUtil;
import com.hyll.Utils.TreeNode;
import com.hyll.Utils.UtilsApp;
import com.hyll.Utils.UtilsBt;
import com.hyll.Utils.UtilsField;
import com.hyll.Utils.UtilsMsg;
import com.hyll.Utils.UtilsUUID;
import com.hyll.ble.IBleCmd;
import com.hyll.export.UtilsDialog;
import com.lzy.okgo.OkGo;
import com.tencent.connect.common.Constants;
import java.security.InvalidKeyException;
import java.security.NoSuchAlgorithmException;
import java.util.Timer;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;
import javax.crypto.BadPaddingException;
import javax.crypto.IllegalBlockSizeException;
import javax.crypto.NoSuchPaddingException;
import org.altbeacon.beacon.BeaconManager;
import org.altbeacon.beacon.logging.LogManager;
import org.altbeacon.beacon.service.RangedBeacon;

/* loaded from: classes2.dex */
public class BleOF201 extends IBleCmd {
    static final int MODE_GET_RAND = 1;
    static final int MODE_SET_RAND = 2;
    static final int MODE_UNKNOWN = 0;
    static final int MODE_VALID = 3;
    static long _tcmdlock = 0;
    public static boolean btencode = true;
    static String btfirm = "";
    static int btmode = 0;
    static String btrand = "";
    static String btrandkey = "";
    static String enbtfirm = "";
    static String enbtrand = "";
    static int gsSequence;
    static int gsi;
    int _init;
    CmdRequest _req;
    String _setpaswd;
    char _spaswd;
    long _stime;
    private long _stimer;
    long _thtime;
    private Timer _timer;
    String buf;
    private Lock _cmdlock = new ReentrantLock();
    private Lock _seqlock = new ReentrantLock();
    final String gsFill = "00000000000000000000000000000000";
    int mlen = 0;
    String _lscmd = "";
    int _retry = 0;
    String _defpaswd = "";
    String _paswd = "";
    String _uuid = "";
    int _clrlock = 0;
    CmdRequest _qreq = new CmdRequest();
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

    @Override // com.hyll.ble.IBleCmd
    public void sendCmd(CmdRequest cmdRequest) {
        checkThread();
        if (btmode != 3 || !BluetoothControl.isConnected()) {
            if (cmdRequest._hb != null) {
                cmdRequest._hb.sendEmptyMessage(0);
            }
            this._req = null;
            return;
        }
        this._cmdlock.lock();
        this._req = cmdRequest;
        cmdRequest._seq = "";
        String cmd = getCmd(cmdRequest._trcd, cmdRequest._keys);
        long jCurrentTimeMillis = System.currentTimeMillis();
        this._stime = jCurrentTimeMillis;
        this._thtime = jCurrentTimeMillis + RangedBeacon.DEFAULT_MAX_TRACKING_AGE;
        this._retry = 0;
        if (cmd.equals("-")) {
            TreeNode treeNode = new TreeNode();
            treeNode.clear();
            UtilsField.setRetCode(treeNode, ErrorCode.EX_CONTROL_DELAY);
            CmdHelper.sendMessage(cmdRequest._slot, 0, treeNode);
        } else if (cmd.isEmpty()) {
            TreeNode treeNode2 = new TreeNode();
            treeNode2.clear();
            UtilsField.setRetCode(treeNode2, ErrorCode.EX_BT_NOT_SUPPORT);
            CmdHelper.sendMessage(cmdRequest._slot, 0, treeNode2);
        } else if (!cmd.equals("tcp")) {
            this._lscmd = cmd;
            BluetoothControl.sendCfg(cmd);
        }
        this._cmdlock.unlock();
    }

    int getkey() {
        String strBtkey = UtilsField.btkey(UtilsField.tid());
        if (strBtkey.isEmpty()) {
            strBtkey = UtilsBt.getPaswd(ErrorCode.SUCCESS);
        }
        this._uuid = UtilsUUID.getClientBtMac();
        BluetoothControl.bleCfg().get(UnLockController.MODE);
        this._paswd = "02" + strBtkey.substring(0, 28);
        return 0;
    }

    boolean setkeyDef() {
        String strBtkey = UtilsField.btkey(UtilsField.tid());
        String str = BluetoothControl.bleCfg().get(UnLockController.MODE);
        if (str.equals("01") && !UtilsBt.getBlePaswd().isEmpty()) {
            this._paswd = "";
        } else if (str.equals("02") && !strBtkey.isEmpty()) {
            String str2 = "02" + UtilsBt.getPaswd(ErrorCode.SUCCESS);
            this._paswd = str2;
            if (str2.equals("02")) {
                this._paswd = "";
            }
        } else if (str.equals("03") && !UtilsBt.getBlePaswd().isEmpty()) {
            this._paswd = "";
        }
        this._defpaswd = this._paswd;
        return true;
    }

    boolean checkPaswd() {
        String str = this._paswd;
        if (str == null) {
            return false;
        }
        if (!str.equals("02" + UtilsBt.getPaswd(ErrorCode.SUCCESS))) {
            return true;
        }
        getkey();
        if (this._paswd.equals("02" + UtilsBt.getPaswd(ErrorCode.SUCCESS))) {
            return true;
        }
        BluetoothControl.sendCfg(getCmd("30", this._paswd, btencode));
        return true;
    }

    @Override // com.hyll.ble.IBleCmd
    public void sendValid() {
        int i = btmode;
        if (i >= 3 || i == 0 || !this._lock.tryLock()) {
            return;
        }
        String str = this._paswd;
        if (str == null || str.isEmpty()) {
            getkey();
        }
        String str2 = this._paswd;
        if (str2 != null && !str2.isEmpty()) {
            LogManager.e("paswd", this._paswd, new Object[0]);
            BluetoothControl.sendCfg(getCmd("33", this._paswd, btencode));
        }
        this._lock.unlock();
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
            getkey();
            UtilsField.updateBtSt();
        }
    }

    @Override // com.hyll.ble.IBleCmd
    public boolean onRecvice(String str) {
        String str2 = this.buf + str;
        this.buf = str2;
        if (str2.length() > 2) {
            if (this.mlen == 0) {
                while (this.buf.length() >= 6 && !this.buf.substring(0, 4).equals("FF00") && !this.buf.substring(0, 4).equals("FF01") && !this.buf.substring(0, 4).equals("FF02") && !this.buf.substring(0, 4).equals("FF11") && !this.buf.substring(0, 4).equals("FF12")) {
                    this.buf = this.buf.substring(2);
                }
                if (this.buf.length() >= 6) {
                    this.mlen = 40;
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
            treeNode.set("vst", btMsg.msg.substring(2, 8) + btMsg.msg.substring(10, 12) + btMsg.msg.substring(8, 10) + str.substring(10));
            String str2 = treeNode.get("gpsol");
            UtilsField.parseVstStatus(treeNode);
            treeNode.set("gpsol", str2);
            if (!btMsg.msg.substring(12, 14).equals("FF")) {
                treeNode.set("volt", Integer.parseInt(btMsg.msg.substring(12, 14), 16) + "");
                treeNode.set("fmvolt", UtilsField.getStVoltStr(treeNode));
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
            if (!btMsg.msg.substring(26, 28).equals("FF")) {
                treeNode.set("temp", (Integer.parseInt(btMsg.msg.substring(26, 28), 16) - 40) + "");
                treeNode.set("fmtmp", UtilsField.getStTempStr(treeNode));
            }
            treeNode.set("tid", UtilsField.tid());
            String str3 = treeNode.get("eng");
            UtilsField.parseVstStatus(treeNode);
            long jCurrentTimeMillis = System.currentTimeMillis() / 1000;
            treeNode.set("key_in", "1");
            if (str3.equals("0") && treeNode.get("eng").equals("1") && jCurrentTimeMillis - treeNodeCurdev.getLong("s_303120") < 60 && treeNodeCurdev.getLong("rdt_sdt") < treeNodeCurdev.getLong("s_303120")) {
                treeNode.set("lstart", jCurrentTimeMillis + "");
                String str4 = (stopTime() * 60) + "";
                treeNode.set("dsdt", str4);
                treeNodeCurdev.set("lloc.dsdt", str4);
                treeNodeCurdev.set("rdt", str4);
                treeNodeCurdev.set("rdt_sdt", jCurrentTimeMillis + "");
            }
            if (!treeNode.get("eng").equals("1")) {
                treeNode.set("dsdt", "0");
            } else if (jCurrentTimeMillis - treeNodeCurdev.getLong("s_303120") < 60 && treeNodeCurdev.getLong("rdt_sdt") < treeNodeCurdev.getLong("s_303120")) {
                int iStopTime = stopTime() * 60;
                int i = iStopTime <= 0 ? 0 : iStopTime;
                treeNode.set("dsdt", i + "");
                treeNodeCurdev.set("lloc.dsdt", i + "");
                treeNodeCurdev.set("rdt", i + "");
                treeNodeCurdev.set("rdt_sdt", jCurrentTimeMillis + "");
            }
            SendTcpStatus.onStatusBt(treeNode);
        } catch (NullPointerException e) {
            e.printStackTrace();
        } catch (Exception e2) {
            e2.printStackTrace();
        }
    }

    public void onMessage() {
        int i;
        int i2;
        int i3;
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
        if (btMsg.type.equals("33")) {
            btrand = btMsg.trsq + btMsg.msg;
            btmode = 3;
            UtilsField.updateBtSt();
            checkPaswd();
            return;
        }
        if (btMsg.type.equals("30")) {
            String str = this._setpaswd;
            if (str != null) {
                UtilsBt.setPaswd(str);
            }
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
            this._cmdlock.unlock();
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
            UtilsDialog.hideWaiting();
            this._cmdlock.lock();
            BLESend._tmunlock = System.currentTimeMillis();
            BLESend._tmlock = System.currentTimeMillis();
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
            this._cmdlock.unlock();
            return;
        }
        if (btMsg.type.equals("3F")) {
            if (cmdRequest != null) {
                if (cmdRequest._hbs != null) {
                    cmdRequest._hbs.sendEmptyMessage(0);
                }
                cmdRequest._bleparm = "suc";
                treeNode.clear();
                UtilsField.setRetCode(treeNode, ErrorCode.SUCCESS);
                CmdHelper.sendMessage(cmdRequest._slot, 0, treeNode);
                UtilsDialog.hideWaiting();
                new Handler(Looper.getMainLooper()).postDelayed(new Runnable() { // from class: com.hyll.ble.BleOF201.1
                    @Override // java.lang.Runnable
                    public void run() {
                        try {
                            UtilsApp.gsBtCtrl().createBond();
                        } catch (RuntimeException unused) {
                        }
                    }
                }, 1000L);
                return;
            }
            return;
        }
        if (btMsg.type.equals(Constants.VIA_REPORT_TYPE_SHARE_TO_QQ)) {
            UtilsDialog.hideWaiting();
            this._cmdlock.lock();
            if (cmdRequest != null) {
                treeNode.clear();
                MediaUtil.onCommand(cmdRequest._trcd);
                UtilsField.setRetCode(treeNode, ErrorCode.SUCCESS);
                if (cmdRequest._trcd.equals("303320") && btMsg.msg.length() >= 12) {
                    treeNode.set("flag1", btMsg.msg.substring(4, 12));
                    Log.i("lzh", "FF0010-" + btMsg.msg.substring(4, 12));
                    CmdHelper.sendMessage(cmdRequest._slot, 0, treeNode);
                    this._req = null;
                } else if (cmdRequest._trcd.equals("303461") && btMsg.msg.length() >= 14) {
                    String strSubstring = btMsg.msg.substring(0, 2);
                    try {
                        if (strSubstring.equals("00")) {
                            treeNode.set("body.btpke", btMsg.msg.substring(2, 4).equals("00") ? "0" : "1");
                            treeNode.set("body.btpkerate", Integer.parseInt(btMsg.msg.substring(4, 6), 16) + "");
                            treeNode.set("body.rssi_unlock", Integer.parseInt(btMsg.msg.substring(6, 8), 16) + "");
                            treeNode.set("body.rssi_lock", Integer.parseInt(btMsg.msg.substring(8, 10), 16) + "");
                            treeNode.set("body.key_303130", Integer.parseInt(btMsg.msg.substring(10, 12), 16) + "");
                            treeNode.set("body.key_powdey", Integer.parseInt(btMsg.msg.substring(12, 14), 16) + "");
                        }
                        treeNode.set("req_rsp", "1");
                        UtilsField.setRetCode(treeNode, ErrorCode.SUCCESS);
                        CmdHelper.sendMessage(cmdRequest._slot, 0, treeNode);
                        ActionBleSync.addResponse(cmdRequest._trcd, strSubstring);
                        this._req = null;
                        return;
                    } catch (Exception unused) {
                    }
                }
                UtilsDialog.hideWaiting();
            }
            this._cmdlock.unlock();
            return;
        }
        if (btMsg.type.equals(Constants.VIA_REPORT_TYPE_SHARE_TO_QZONE)) {
            UtilsDialog.hideWaiting();
            this._cmdlock.lock();
            if (cmdRequest != null && cmdRequest._seq.equals(btMsg.trsq)) {
                if (cmdRequest._hbs != null) {
                    i3 = 0;
                    cmdRequest._hbs.sendEmptyMessage(0);
                } else {
                    i3 = 0;
                }
                cmdRequest._bleparm = "suc";
                treeNode.clear();
                MediaUtil.onCommand(cmdRequest._trcd);
                UtilsField.setRetCode(treeNode, ErrorCode.SUCCESS);
                CmdHelper.sendMessage(cmdRequest._slot, i3, treeNode);
                this._req = null;
                UtilsDialog.hideWaiting();
            }
            this._cmdlock.unlock();
            return;
        }
        if (btMsg.type.equals(Constants.VIA_REPORT_TYPE_MAKE_FRIEND)) {
            UtilsDialog.hideWaiting();
            this._cmdlock.lock();
            BLESend._tmunlock = System.currentTimeMillis();
            BLESend._tmlock = System.currentTimeMillis();
            if (cmdRequest != null && cmdRequest._seq.equals(btMsg.trsq)) {
                if (cmdRequest._hbs != null) {
                    cmdRequest._hbs.sendEmptyMessage(0);
                }
                if (cmdRequest._trcd.equals("303437")) {
                    DataHelper.setcfg("config.setting.rev2", cmdRequest._keys.get("303437"));
                }
                if (cmdRequest._trcd.equals("303409")) {
                    DataHelper.setcfg("config.setting.rev3", cmdRequest._keys.get("303409"));
                }
                cmdRequest._bleparm = "suc";
                cmdRequest._bleparm = "suc";
                treeNode.clear();
                MediaUtil.onCommand(cmdRequest._trcd);
                UtilsField.setRetCode(treeNode, ErrorCode.SUCCESS);
                CmdHelper.sendMessage(cmdRequest._slot, 0, treeNode);
                this._req = null;
                UtilsDialog.hideWaiting();
            }
            this._cmdlock.unlock();
            return;
        }
        if (btMsg.type.equals("35")) {
            this._cmdlock.lock();
            if (cmdRequest != null) {
                if (cmdRequest._seq == null && btMsg.trcd.equals("35")) {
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
                    this._req = null;
                    UtilsDialog.hideWaiting();
                } else if (cmdRequest._seq.equals(btMsg.trsq)) {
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
                    this._req = null;
                    UtilsDialog.hideWaiting();
                } else {
                    UtilsDialog.hideWaiting();
                }
            }
            this._cmdlock.unlock();
            return;
        }
        this._cmdlock.lock();
        if (this._req != null) {
            this._seqlock.lock();
            if (this._req._seq != null && btMsg.trcd.equals(Constants.VIA_REPORT_TYPE_SET_AVATAR)) {
                if (this._req._hbs != null) {
                    this._req._hbs.sendEmptyMessage(0);
                }
                this._req._bleparm = "suc";
                treeNode.clear();
                MediaUtil.onCommand(this._req._trcd);
                UtilsField.setRetCode(treeNode, ErrorCode.SUCCESS);
                CmdHelper.sendMessage(this._req._slot, 0, treeNode);
                this._req = null;
                UtilsDialog.hideWaiting();
            } else if (this._req._seq.equals(btMsg.trsq)) {
                if (this._req._hbs != null) {
                    this._req._hbs.sendEmptyMessage(0);
                }
                this._req._bleparm = "suc";
                treeNode.clear();
                MediaUtil.onCommand(this._req._trcd);
                UtilsField.setRetCode(treeNode, ErrorCode.SUCCESS);
                CmdHelper.sendMessage(this._req._slot, 0, treeNode);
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
            BluetoothControl.sendCfg(getCmdRs("38", "0400", btencode));
            return;
        }
        UtilsBt.setPaswd(ErrorCode.SUCCESS);
        setkeyDef();
        btmode = 2;
    }

    public boolean parseMsg(String str, IBleCmd.BtMsg btMsg) throws NoSuchPaddingException, NoSuchAlgorithmException, InvalidKeyException {
        if (str.length() < 6) {
            return false;
        }
        if (str.length() >= 20) {
            if (str.startsWith("FF010101010101010101")) {
                clearPaswd();
                return false;
            }
            if (str.startsWith("FF020202020202020202")) {
                clearPaswd();
                return false;
            }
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

    private void sendDis() {
        if (btmode == 3) {
            System.currentTimeMillis();
            BluetoothControl.sendCfg(cmdTimer());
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
        int i;
        this._stimer = System.currentTimeMillis();
        if (BluetoothControl.isConnected()) {
            this._validseq++;
            if (btmode < 3 || btrand.length() != 32) {
                if (this._validseq % 4 == 0) {
                    sendValid();
                }
            } else if (this._validseq % 8 == 0) {
                sendDis();
            }
            if (this._validseq % 2 == 0) {
                BluetoothControl.onReadRemoteRssi();
            }
        }
        try {
            CmdRequest cmdRequest = this._req;
            if (cmdRequest != null) {
                long j = this._stimer;
                if (j - this._stime > BeaconManager.DEFAULT_FOREGROUND_SCAN_PERIOD && (i = this._retry) == 0) {
                    this._retry = i + 1;
                    if (!this._lscmd.isEmpty()) {
                        LogManager.i("lzh send retry", this._lscmd, new Object[0]);
                        BluetoothControl.sendCfg(this._lscmd);
                    }
                } else if (j > this._thtime) {
                    UtilsDialog.hideWaiting();
                    UtilsMsg.response(this._req._slot, this._req._mode, ErrorCode.EX_BT_READ_TIMEOUT);
                    this._req = null;
                } else if (j > cmdRequest._expire - 3) {
                    UtilsDialog.hideWaiting();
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
        String mask;
        UtilsField.btkey(null);
        int i = gsSequence + 1;
        gsSequence = i;
        if (i > 255) {
            gsSequence = 0;
        }
        String strSubstring = (str2 + "00000000000000000000000000000000000").substring(0, 30);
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
        int i2 = 0;
        for (char c : Hex.hex2char(str3)) {
            i2 += c;
        }
        int i3 = i2 % 256;
        if (z) {
            String str5 = String.format("%02X%s", Integer.valueOf(gsSequence), strSubstring);
            if (btmode < 3) {
                mask = BluetoothControl.getMask();
                if (mask.length() >= 32) {
                    LogManager.i("enkey", mask.substring(mask.length() - 8), new Object[0]);
                }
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

    public String getCmdRs(String str, String str2, boolean z) {
        UtilsField.btkey(null);
        int i = gsSequence + 1;
        gsSequence = i;
        if (i > 255) {
            gsSequence = 0;
        }
        String strSubstring = (Hex.encodeHexStr((UtilsField.tid() + "1234567").getBytes()) + "0000000000000000000000000000").substring(0, 30);
        CmdRequest cmdRequest = this._req;
        if (cmdRequest != null && cmdRequest._seq.isEmpty()) {
            this._req._seq = String.format("%02X", Integer.valueOf(gsSequence));
        }
        int i2 = 0;
        for (char c : Hex.hex2char(String.format("FF66%s%02X%s", str, Integer.valueOf(gsSequence), strSubstring))) {
            i2 += c;
        }
        String str3 = String.format("%02X%s", Integer.valueOf(gsSequence), strSubstring);
        SpUtil.getInstance().setBtKey(Hex.bytesToHex((UtilsField.tid() + UtilsField.tid() + UtilsField.tid()).getBytes()).substring(0, 32));
        return String.format("%s%02X", String.format("FF66%s%s", str, BleHelper.bleenc(str3)), Integer.valueOf(i2 % 256));
    }

    public String cmdTimer() {
        return getCmd("34", String.format("%02X", Integer.valueOf(UtilsApp.gsIbeacon().getDis())), false);
    }

    public String cmdValid() {
        return getCmd("33", this._paswd, btencode);
    }

    public String cmdBeacon(String str) {
        return getCmd("39", str, btencode);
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
                try {
                    DataHelper.setcfg("config.devcfg.303413", treeNode.getInt("303413") + "");
                } catch (Exception unused) {
                    str2 = str4;
                    str3 = str2;
                    return getCmdMake("1A", str + str3, "303120", 50, btencode);
                }
            } else if (treeNodeCurdev != null) {
                String str5 = DataHelper.getcfg("config.devcfg.303413");
                try {
                    str4 = String.format("%02X", Integer.valueOf(Integer.parseInt(str5)));
                } catch (Exception unused2) {
                    str2 = str5;
                    str3 = str2;
                    return getCmdMake("1A", str + str3, "303120", 50, btencode);
                }
            } else {
                str4 = "1E";
            }
            str2 = str4.equals("00") ? "1E" : str4;
            if (treeNodeCurdev != null) {
                treeNodeCurdev.set("l_303413", str2);
            }
            str3 = str2 + String.format("%02X", Integer.valueOf(Integer.parseInt(DataHelper.getcfg("config.devcfg.303410"))));
        } catch (Exception unused3) {
        }
        return getCmdMake("1A", str + str3, "303120", 50, btencode);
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

    public String getCmdMake(String str, String str2, String str3, int i, boolean z) {
        int i2 = DataHelper.getcfgInt("config.devcfg.key_powdey", 0);
        int i3 = DataHelper.getcfgInt("config.devcfg.key_powoff", 0);
        int i4 = DataHelper.getcfgInt("config.devcfg.key_" + str3, 0);
        int i5 = DataHelper.getcfgInt("config.devcfg.key_303000", 0);
        long jCurrentTimeMillis = System.currentTimeMillis();
        if (i4 == 0) {
            i4 = i;
        }
        if (i5 == 0) {
            i5 = 5;
        }
        if (i2 == 0) {
            i2 = 10;
        }
        if (i3 == 0) {
            i3 = 10;
        }
        String str4 = str2.length() == 8 ? str2 + "00" + String.format("%02X%02X%02X%02X", Integer.valueOf(i4), Integer.valueOf(i2), Integer.valueOf(i5), Integer.valueOf(i3)) : str2 + String.format("%02X%02X%02X%02X", Integer.valueOf(i4), Integer.valueOf(i2), Integer.valueOf(i5), Integer.valueOf(i3));
        if (i4 > 128) {
            _tcmdlock = ((i4 - 128) * 2 * 100) + jCurrentTimeMillis;
        } else {
            _tcmdlock = ((i4 + i2 + i3 + i5) * 100) + jCurrentTimeMillis;
        }
        long j = jCurrentTimeMillis + 2000;
        if (_tcmdlock > j) {
            _tcmdlock = j;
        }
        if (str.equals("39")) {
            return getCmd("39", str4, btencode);
        }
        return getCmd("1A", str4, btencode);
    }

    @Override // com.hyll.ble.IBleCmd
    public String getCmd(String str, TreeNode treeNode) {
        long jCurrentTimeMillis = System.currentTimeMillis();
        if (str.startsWith("303") && jCurrentTimeMillis - _tcmdlock < 100) {
            return "-";
        }
        if (str.equals("303130")) {
            return getCmdMake(Constants.VIA_REPORT_TYPE_SET_AVATAR, "08000000", "303130", 30, btencode);
        }
        if (str.equals("303143")) {
            return getCmdMake(Constants.VIA_REPORT_TYPE_SET_AVATAR, "20000000", "303143", 30, btencode);
        }
        if (str.equals("303144")) {
            return getCmdMake(Constants.VIA_REPORT_TYPE_SET_AVATAR, "00200000", "303144", 30, btencode);
        }
        if (str.equals("303131")) {
            return getCmdMake(Constants.VIA_REPORT_TYPE_SET_AVATAR, "00080000", "303131", 30, btencode);
        }
        if (str.equals("303124")) {
            return getCmdMake(Constants.VIA_REPORT_TYPE_SET_AVATAR, "00002000", "303125", 50, btencode);
        }
        if (str.equals("303125")) {
            return getCmdMake(Constants.VIA_REPORT_TYPE_SET_AVATAR, "00020000", "303125", 50, btencode);
        }
        if (str.equals("303126")) {
            return getCmdMake(Constants.VIA_REPORT_TYPE_SET_AVATAR, "00030000", "303125", 50, btencode);
        }
        if (str.equals("303127")) {
            return getCmdMake(Constants.VIA_REPORT_TYPE_SET_AVATAR, "00070000", "303125", 50, btencode);
        }
        if (str.equals("303120")) {
            TreeNode treeNodeCurdev = UtilsField.curdev();
            if (treeNodeCurdev != null) {
                treeNodeCurdev.set("s_303120", (System.currentTimeMillis() / 1000) + "");
            }
            return cmdStart(treeNode, "020000");
        }
        if (str.equals("303121")) {
            return cmdStart(treeNode, "030000");
        }
        if (str.equals("303122")) {
            return cmdStart(treeNode, "070000");
        }
        if (str.equals("303101")) {
            return getCmdMake(Constants.VIA_REPORT_TYPE_SET_AVATAR, "00000100", "303101", 30, btencode);
        }
        if (str.equals("303103")) {
            return getCmdMake(Constants.VIA_REPORT_TYPE_SET_AVATAR, "00004000", "303103", 5, btencode);
        }
        if (str.equals("303110")) {
            if (treeNode.get(UnLockController.MODE).equals("1")) {
                return getCmdMake(Constants.VIA_REPORT_TYPE_SET_AVATAR, "00800000", "303110", 5, btencode);
            }
            if (DataHelper.getcfg("config.setting.rev1", "0").equals("1")) {
                return getCmdMake(Constants.VIA_REPORT_TYPE_SET_AVATAR, "00050000", "303132", 50, btencode);
            }
            return getCmdMake(Constants.VIA_REPORT_TYPE_SET_AVATAR, "00010000", "303110", 5, btencode);
        }
        if (str.equals("303111")) {
            return getCmdMake(Constants.VIA_REPORT_TYPE_SET_AVATAR, "00050000", "303132", 50, btencode);
        }
        if (str.equals("303115")) {
            if (treeNode.get(UnLockController.MODE).equals("1")) {
                return getCmdMake(Constants.VIA_REPORT_TYPE_SET_AVATAR, "80000000", "303115", 5, btencode);
            }
            return getCmdMake(Constants.VIA_REPORT_TYPE_SET_AVATAR, "01000000", "303115", 5, btencode);
        }
        if (str.equals("303116")) {
            return getCmdMake(Constants.VIA_REPORT_TYPE_SET_AVATAR, "05000000", "303133", 50, btencode);
        }
        if (str.equals("303132")) {
            return getCmdMake(Constants.VIA_REPORT_TYPE_SET_AVATAR, "00040000", "303132", 50, btencode);
        }
        if (str.equals("303133")) {
            return getCmdMake(Constants.VIA_REPORT_TYPE_SET_AVATAR, "04000000", "303133", 50, btencode);
        }
        if (str.equals("303112")) {
            if (DataHelper.getcfg("config.setting.rev1", "0").equals("1")) {
                return getCmdMake("39", "00050000", "303132", 50, btencode);
            }
            return getCmdMake("39", "00010000", "303110", 5, btencode);
        }
        if (str.equals("303113")) {
            if (DataHelper.getcfg("config.setting.rev1", "0").equals("1")) {
                return getCmdMake("39", "00050000", "303132", 50, btencode);
            }
            return getCmdMake("39", "00010000", "303110", 5, btencode);
        }
        if (str.equals("303117")) {
            return getCmdMake("39", "01000000", "303115", 5, btencode);
        }
        if (str.equals("303118")) {
            return getCmdMake("39", "01000000", "303115", 5, btencode);
        }
        if (str.equals("303330")) {
            String str2 = UtilsApp.gsAppCfg().get("application.btble.OF.mode");
            this._setpaswd = treeNode.get("paswd");
            return getCmd("30", str2 + this._setpaswd.substring(0, 14) + UtilsUUID.getClientBtMac(), btencode);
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
        if (str.equals("303339")) {
            return getCmdRs("38", "0400", btencode);
        }
        if (str.equals("303409")) {
            return getCmd(Constants.VIA_REPORT_TYPE_MAKE_FRIEND, "1003" + treeNode.get("operator"), btencode);
        }
        if (str.equals("303437")) {
            return getCmd(Constants.VIA_REPORT_TYPE_MAKE_FRIEND, "1004" + String.format("%02X", Integer.valueOf(treeNode.getInt("303437"))), btencode);
        }
        if (str.equals("303419")) {
            return getCmd(Constants.VIA_REPORT_TYPE_MAKE_FRIEND, "1005" + String.format("%02X", Integer.valueOf(treeNode.getInt("303419"))), btencode);
        }
        if (str.equals("303320")) {
            if (treeNode.get("operator").equals("1")) {
                return getCmd(Constants.VIA_REPORT_TYPE_SHARE_TO_QZONE, "0006" + treeNode.get("flag1"), btencode);
            }
            return getCmd(Constants.VIA_REPORT_TYPE_SHARE_TO_QQ, "000600", false);
        }
        if (str.equals("303420")) {
            if (treeNode.get("303420").equals("1")) {
                return getCmd(Constants.VIA_REPORT_TYPE_SHARE_TO_QZONE, "090108", btencode);
            }
            return getCmd(Constants.VIA_REPORT_TYPE_SHARE_TO_QZONE, "090100", btencode);
        }
        if (str.equals("303413")) {
            if (this._req._hb == null) {
                return "tcp";
            }
            this._req._hb.sendEmptyMessage(0);
            this._req = null;
            return "tcp";
        }
        if (str.equals("303457")) {
            try {
                return getCmd("3F", "010000", btencode);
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
            return getCmd("34", "FFFF", false);
        }
        if (!str.equals("303461")) {
            return "";
        }
        if (treeNode.get("operator").equals("1")) {
            return getCmd(Constants.VIA_REPORT_TYPE_SHARE_TO_QZONE, String.format("%02X%02X%02X%02X%02X%02X", Integer.valueOf(treeNode.getInt("btpke")), Integer.valueOf(treeNode.getInt("btpkerate")), Integer.valueOf(treeNode.getInt("rssi_unlock")), Integer.valueOf(treeNode.getInt("rssi_lock")), Integer.valueOf(treeNode.getInt("key_303130")), Integer.valueOf(treeNode.getInt("key_powdey"))), false);
        }
        return getCmd(Constants.VIA_REPORT_TYPE_SHARE_TO_QQ, "00", false);
    }
}
