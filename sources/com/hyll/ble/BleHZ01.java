package com.hyll.ble;

import android.os.SystemClock;
import android.util.Log;
import com.hyll.Cmd.CmdHelper;
import com.hyll.Cmd.CmdRequest;
import com.hyll.Cmd.SendTcpStatus;
import com.hyll.Utils.ErrorCode;
import com.hyll.Utils.Hex;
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
import org.altbeacon.beacon.service.RangedBeacon;

/* loaded from: classes2.dex */
public class BleHZ01 extends IBleCmd {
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
        String str = _paswd + "1212121212";
        _paswd = str;
        _paswd = str.substring(0, 6);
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
            this._thtime = jCurrentTimeMillis + RangedBeacon.DEFAULT_MAX_TRACKING_AGE;
            BluetoothControl.sendCfg(cmd);
            return;
        }
        if (cmdRequest._hb != null) {
            cmdRequest._hb.sendEmptyMessage(0);
        }
        this._req = null;
    }

    public String cmdValid(String str) {
        return getCmd("FF", str, btencode);
    }

    @Override // com.hyll.ble.IBleCmd
    public void sendValid() {
        if (btmode < 3 && BluetoothControl.isConnected()) {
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
        return getCmd("07", str, btencode);
    }

    void sendSetPaswd() {
        BluetoothControl.sendCfg(cmdValid("123456"));
        SystemClock.sleep(300L);
        BluetoothControl.sendCfg(cmdSetPaswd(_paswd));
    }

    @Override // com.hyll.ble.IBleCmd
    public void setConnect(boolean z) {
        if (!z) {
            btmode = 0;
            UtilsField.updateBtSt();
            clear();
        } else {
            btmode = 3;
            checkThread();
            UtilsField.updateBtSt();
        }
    }

    @Override // com.hyll.ble.IBleCmd
    public synchronized boolean onRecvice(String str) {
        if (this.mlen > 0) {
            this.buf += str;
        } else {
            this.buf += str;
            while (true) {
                if (this.buf.length() < 6) {
                    break;
                }
                if (this.buf.substring(0, 2).equals("2A")) {
                    this.mlen = 20;
                    break;
                }
                if (this.buf.substring(0, 2).equals(Constants.VIA_ACT_TYPE_TWENTY_EIGHT)) {
                    this.mlen = 20;
                    break;
                }
                this.buf = this.buf.substring(2);
            }
        }
        if (this.mlen <= 0) {
            return false;
        }
        if (this.buf.length() < this.mlen) {
            return false;
        }
        if (this.buf.substring(18, 20).equals(Constants.VIA_REPORT_TYPE_SHARE_TO_TROOPBAR)) {
            onMessage();
            return true;
        }
        if (this.buf.substring(18, 20).equals("29")) {
            onMessage();
            return true;
        }
        this.buf = this.buf.substring(2);
        return false;
    }

    public void parserStatus(IBleCmd.BtMsg btMsg) {
        TreeNode treeNodeCurdev = UtilsField.curdev();
        TreeNode treeNode = new TreeNode();
        char[] cArrHex2char = Hex.hex2char(btMsg.msg);
        if (treeNodeCurdev == null || btMsg.msg.length() < 4) {
            return;
        }
        treeNode.copy(treeNodeCurdev.node("lloc"));
        treeNode.set("wnd_lf", "0");
        treeNode.set("wnd_lb", "0");
        treeNode.set("wnd_rf", "0");
        treeNode.set("wnd_rb", "0");
        if ((cArrHex2char[0] & 1) > 0) {
            treeNode.set("acc", "1");
            treeNode.set("eng", "1");
        } else {
            treeNode.set("acc", "0");
            treeNode.set("eng", "0");
        }
        treeNode.set("dorst", "0");
        if ((cArrHex2char[0] & 2) > 0) {
            treeNode.set("dor_lf", "0");
        } else {
            treeNode.set("dor_lf", "1");
            treeNode.set("dorst", "1");
        }
        if ((4 & cArrHex2char[0]) > 0) {
            treeNode.set("dor_lb", "0");
        } else {
            treeNode.set("dor_lb", "1");
            treeNode.set("dorst", "1");
        }
        if ((cArrHex2char[0] & '\b') > 0) {
            treeNode.set("dor_rf", "0");
        } else {
            treeNode.set("dor_rf", "1");
            treeNode.set("dorst", "1");
        }
        if ((cArrHex2char[0] & 16) > 0) {
            treeNode.set("dor_rb", "0");
        } else {
            treeNode.set("dor_rb", "1");
            treeNode.set("dorst", "1");
        }
        if ((cArrHex2char[0] & ' ') > 0) {
            treeNode.set("lockst", "0");
            treeNode.set("vcl_ant", "0");
        } else {
            treeNode.set("lockst", "1");
            treeNode.set("vcl_ant", "1");
        }
        if ((cArrHex2char[0] & '@') > 0) {
            treeNode.set("trunk", "0");
        } else {
            treeNode.set("trunk", "1");
        }
        SendTcpStatus.onStatusBt(treeNode);
    }

    public void onMessage() {
        IBleCmd.BtMsg btMsg = new IBleCmd.BtMsg();
        TreeNode treeNode = new TreeNode();
        CmdRequest cmdRequest = this._req;
        if (!getResponse(btMsg) || btMsg.trcd == null || btMsg.type == null) {
            return;
        }
        if (btMsg.trcd.equals("FF")) {
            if (btMsg.msg.equals("01")) {
                btmode = 3;
                UtilsField.setBtOnline(UtilsField.tid(), true);
                return;
            } else {
                _spaswd = 0;
                sendValid();
                return;
            }
        }
        if (btMsg.trcd.equals("07")) {
            return;
        }
        if (btMsg.type.equals("2A")) {
            if (cmdRequest != null) {
                try {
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
        if (btMsg.type.equals("RS")) {
            if (cmdRequest != null) {
                try {
                    UtilsField.setRetCode(treeNode, ErrorCode.SUCCESS);
                    CmdHelper.sendMessage(cmdRequest._slot, 0, treeNode);
                    this._req = null;
                } catch (NullPointerException unused2) {
                }
                UtilsDialog.hideWaiting();
            }
            try {
                parserStatus(btMsg);
            } catch (Exception unused3) {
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

    public boolean parseMsg(String str, IBleCmd.BtMsg btMsg) {
        if (str.length() != 20) {
            return false;
        }
        if (chkRsp(str)) {
            if (str.substring(0, 2).equals("2A")) {
                btMsg.trcd = str.substring(12, 14);
                btMsg.trsq = str.substring(16, 18);
                btMsg.msg = str.substring(14, 16);
                btMsg.type = "2A";
                if (btMsg.msg != null) {
                    return true;
                }
                btMsg.msg = "";
                return true;
            }
            if (!str.substring(0, 2).equals(Constants.VIA_ACT_TYPE_TWENTY_EIGHT)) {
                return true;
            }
            btMsg.msg = str.substring(12, 18);
            btMsg.type = "RS";
            btMsg.trcd = "RS";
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

    @Override // com.hyll.ble.IBleCmd
    public synchronized void checkThread() {
        runThread();
    }

    public void runThread() {
        this._validseq++;
        this._stimer = System.currentTimeMillis();
        if (BluetoothControl.isConnected()) {
            if (btmode < 3 && this._validseq % 4 == 0) {
                sendValid();
            }
            if (this._validseq % 2 == 0) {
                BluetoothControl.onReadRemoteRssi();
            }
            if (this._validseq % 6 == 0) {
                BluetoothControl.sendCfg(getCmd("00", "00", btencode));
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

    public String getCmd(String str, String str2, boolean z) throws BadPaddingException, NoSuchPaddingException, IllegalBlockSizeException, NoSuchAlgorithmException, InvalidKeyException {
        String str3;
        String str4;
        String strBtkey;
        UtilsField.btkey(null);
        int i = gsSequence + 1;
        gsSequence = i;
        if (i > 255) {
            gsSequence = 0;
        }
        String strSubstring = (str2 + "0000000000000000000000000000").substring(0, 28);
        CmdRequest cmdRequest = this._req;
        if (cmdRequest != null && cmdRequest._seq.isEmpty()) {
            this._req._seq = String.format("%08X", Integer.valueOf(gsSequence));
        }
        if (z) {
            str3 = btmode < 3 ? String.format("FF%02X11%s%02X%s", 18, str, Integer.valueOf(gsSequence), strSubstring) : String.format("FF%02X12%s%02X%s", 18, str, Integer.valueOf(gsSequence), strSubstring);
        } else {
            str3 = String.format("FF%02X00%s%02X%s", 18, str, Integer.valueOf(gsSequence), strSubstring);
        }
        LogManager.i("EXTRA_DATA BLE Send", str3, new Object[0]);
        int i2 = 0;
        for (char c : Hex.hex2char(str3)) {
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
            str4 = btmode < 3 ? String.format("FF%02X11%s", 18, strBleenc) : String.format("FF%02X12%s", 18, strBleenc);
        } else {
            str4 = String.format("FF%02X00%s%02X%s", 18, str, Integer.valueOf(gsSequence), strSubstring);
        }
        return String.format("%s%02X", str4, Integer.valueOf(i3));
    }

    public String cmdLock(String str) {
        return getCmd("3", "5", btencode);
    }

    public String cmdUnLock(String str) {
        return getCmd("3", Constants.VIA_TO_TYPE_QZONE, btencode);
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
        return cmdUnLock(Constants.VIA_TO_TYPE_QZONE);
    }

    @Override // com.hyll.ble.IBleCmd
    public String getCmd(String str, TreeNode treeNode) throws BadPaddingException, NoSuchPaddingException, IllegalBlockSizeException, NoSuchAlgorithmException, InvalidKeyException {
        String cmd = "";
        if (str.equals("303130") || str.equals("303131")) {
            cmd = getCmd("05", "00", btencode);
        } else if (str.equals("303101")) {
            cmd = getCmd("06", "00", btencode);
        } else if (str.equals("303124") || str.equals("303125") || str.equals("303126") || str.equals("303127")) {
            cmd = getCmd("04", "00", btencode);
        } else if (str.equals("303120") || str.equals("303121") || str.equals("303122")) {
            cmd = getCmd("03", "00", btencode);
        } else if (!str.equals("303103")) {
            if (str.equals("303110") || str.equals("303111")) {
                cmd = getCmd("02", "00", btencode);
            } else if (str.equals("303115") || str.equals("303116")) {
                cmd = getCmd("01", "00", btencode);
            } else if (str.equals("303145")) {
                cmd = getCmd("03", "00", btencode);
            } else if (str.equals("303146")) {
                cmd = getCmd("04", "00", btencode);
            } else if (str.equals("303147")) {
                cmd = getCmd("01", "00", btencode);
            } else if (str.equals("303148")) {
                cmd = getCmd("02", "00", btencode);
            } else if (!str.equals("303132")) {
                str.equals("303133");
            }
        }
        cmd.isEmpty();
        return cmd;
    }
}
