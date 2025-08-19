package com.hyll.ble;

import com.hyll.Cmd.CmdHelper;
import com.hyll.Cmd.CmdRequest;
import com.hyll.Controller.ControllerHelper;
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

/* loaded from: classes2.dex */
public class BleTf01 extends IBleCmd {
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
    int _init;
    String _paswd;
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
        this._thtime = jCurrentTimeMillis + 2000;
        ControllerHelper.addLoadingText("lang.tips.command");
        ControllerHelper.addLoadingText("lang.tips.conn_tcp");
        ControllerHelper.addLoadingText("lang.tips.request");
        ControllerHelper.addLoadingText("lang.tips.wait_srv");
        BluetoothControl.sendCfg(cmd);
        ControllerHelper.addLoadingText("lang.tips.response");
        this._cmdlock.unlock();
    }

    int getkey() {
        this._paswd = UtilsField.btkey().substring(0, 30);
        return 0;
    }

    @Override // com.hyll.ble.IBleCmd
    public void sendValid() {
        int i = btmode;
        if (i < 3 && i != 0) {
            BluetoothControl.sendCfg(cmdValid());
        }
        checkThread();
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
        if (this.mlen > 0) {
            this.buf += str;
        } else {
            this.buf += str;
            while (this.buf.length() >= 6 && !this.buf.substring(0, 2).equals("FF")) {
                this.buf = this.buf.substring(2);
            }
            if (this.buf.length() >= 2) {
                this.mlen = 40;
            }
        }
        if (this.mlen <= 0 || this.buf.length() < this.mlen) {
            return false;
        }
        onMessage();
        return true;
    }

    public void parserStatus(IBleCmd.BtMsg btMsg) {
        TreeNode treeNodeCurdev = UtilsField.curdev();
        char[] cArrHex2char = Hex.hex2char(btMsg.msg);
        if (treeNodeCurdev == null || btMsg.msg.length() < 10) {
            return;
        }
        TreeNode treeNodeNode = treeNodeCurdev.node("lloc");
        try {
            char c = cArrHex2char[0];
            if (btMsg.trsq.equals("35")) {
                if (btMsg.trcd.equals("01")) {
                    treeNodeNode.set("lockst", "1");
                } else {
                    treeNodeNode.set("lockst", "0");
                }
            } else if (btMsg.trsq.equals(Constants.VIA_REPORT_TYPE_CHAT_AIO)) {
                treeNodeNode.set("acc", "0");
                treeNodeNode.set("eng", "0");
            } else if (btMsg.trsq.equals(Constants.VIA_REPORT_TYPE_CHAT_VIDEO)) {
                treeNodeNode.set("acc", "1");
                treeNodeNode.set("eng", "1");
            } else if (btMsg.trsq.equals("27")) {
                if (btMsg.trcd.equals("01")) {
                    treeNodeNode.set("trunk", "1");
                } else {
                    treeNodeNode.set("trunk", "0");
                }
            }
            UtilsField.parseVstStatus(treeNodeNode);
            UtilsField.sendUpdate(0, null);
            UtilsField.parseStatus(treeNodeNode);
            UtilsField.updateDevStatus(treeNodeNode);
        } catch (NullPointerException | Exception unused) {
        }
    }

    public void onMessage() {
        IBleCmd.BtMsg btMsg = new IBleCmd.BtMsg();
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
            BLESend.Unlock();
            return;
        }
        if (btMsg.type.equals("35")) {
            this._cmdlock.lock();
            if (this._req != null) {
                this._seqlock.lock();
                TreeNode treeNode = new TreeNode();
                if (this._req._seq == null && btMsg.trcd.equals("35")) {
                    if (this._req._hbs != null) {
                        this._req._hbs.sendEmptyMessage(0);
                    }
                    this._req._bleparm = "suc";
                    UtilsField.setRetCode(treeNode, ErrorCode.SUCCESS);
                    CmdHelper.sendMessage(this._req._slot, 0, treeNode);
                    this._req = null;
                    UtilsDialog.hideWaiting();
                } else if (this._req._seq.equals(btMsg.trsq)) {
                    if (this._req._hbs != null) {
                        this._req._hbs.sendEmptyMessage(0);
                    }
                    this._req._bleparm = "suc";
                    UtilsField.setRetCode(treeNode, ErrorCode.SUCCESS);
                    CmdHelper.sendMessage(this._req._slot, 0, treeNode);
                    this._req = null;
                    UtilsDialog.hideWaiting();
                }
                this._seqlock.unlock();
            }
            this._cmdlock.unlock();
            return;
        }
        this._cmdlock.lock();
        if (this._req != null) {
            this._seqlock.lock();
            TreeNode treeNode2 = new TreeNode();
            if (this._req._seq == null && btMsg.trcd.equals(Constants.VIA_REPORT_TYPE_SET_AVATAR)) {
                if (this._req._hbs != null) {
                    this._req._hbs.sendEmptyMessage(0);
                }
                this._req._bleparm = "suc";
                UtilsField.setRetCode(treeNode2, ErrorCode.SUCCESS);
                CmdHelper.sendMessage(this._req._slot, 0, treeNode2);
                this._req = null;
                UtilsDialog.hideWaiting();
            } else if (this._req._seq.equals(btMsg.trsq)) {
                if (this._req._hbs != null) {
                    this._req._hbs.sendEmptyMessage(0);
                }
                this._req._bleparm = "suc";
                UtilsField.setRetCode(treeNode2, ErrorCode.SUCCESS);
                CmdHelper.sendMessage(this._req._slot, 0, treeNode2);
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

    public boolean parseMsg(String str, IBleCmd.BtMsg btMsg) throws NoSuchPaddingException, NoSuchAlgorithmException, InvalidKeyException {
        if (str.length() < 6) {
            return false;
        }
        if (str.substring(0, 8).equals("FF050200")) {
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
                    UtilsField.btkey(null);
                    SpUtil.getInstance().setBtKey("00000000000000000000000000000000");
                    str = str.substring(0, 6) + BleHelper.decrypt(strSubstring2) + str.substring(str.length() - 2);
                } else if (strSubstring.equals(Constants.VIA_REPORT_TYPE_SET_AVATAR)) {
                    String strSubstring3 = str.substring(6, str.length() - 2);
                    if (strSubstring3.length() % 32 != 0) {
                        return false;
                    }
                    SpUtil.getInstance().setBtKey(btrand);
                    str = str.substring(0, 6) + BleHelper.decrypt(strSubstring3) + str.substring(str.length() - 2);
                }
            }
            btMsg.type = str.substring(4, 6);
            btMsg.trsq = str.substring(6, 8);
            btMsg.msg = str.substring(8, str.length() - 2);
            btMsg.trcd = btMsg.type;
            if (btMsg.msg != null) {
                return true;
            }
            btMsg.msg = "";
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

    private void runThread() {
        this._stimer = System.currentTimeMillis();
        if (BluetoothControl.isConnected()) {
            if (btmode < 3 || btrand.length() != 32) {
                int i = this._validseq + 1;
                this._validseq = i;
                if (i % 4 == 0) {
                    sendValid();
                }
            } else {
                BluetoothControl.onReadRemoteRssi();
            }
        }
        CmdRequest cmdRequest = this._req;
        if (cmdRequest != null) {
            long j = this._stimer;
            if (j <= this._thtime) {
                if (j > cmdRequest._expire - 3) {
                    this._req = null;
                }
            } else {
                if (cmdRequest._hb != null) {
                    this._req._hb.sendEmptyMessage(0);
                } else {
                    UtilsMsg.response(this._req._slot, this._req._mode, ErrorCode.EX_BT_SYNC_KEY);
                }
                this._req = null;
            }
        }
    }

    public String getCmd(String str, String str2, boolean z) throws BadPaddingException, NoSuchPaddingException, IllegalBlockSizeException, NoSuchAlgorithmException, InvalidKeyException {
        String str3;
        String str4;
        String str5;
        UtilsField.btkey(null);
        int i = gsSequence + 1;
        gsSequence = i;
        if (i > 255) {
            gsSequence = 0;
        }
        String strSubstring = (str2 + "0000000000000000000000000000").substring(0, 30);
        CmdRequest cmdRequest = this._req;
        if (cmdRequest != null && cmdRequest._seq.isEmpty()) {
            this._req._seq = String.format("%02X", Integer.valueOf(gsSequence));
        }
        if (z) {
            str3 = btmode < 3 ? String.format("FF11%s%02X%s", str, Integer.valueOf(gsSequence), strSubstring) : String.format("FF12%s%02X%s", str, Integer.valueOf(gsSequence), strSubstring);
        } else {
            str3 = String.format("FF00%s%02X%s", str, Integer.valueOf(gsSequence), strSubstring);
        }
        int i2 = 0;
        for (char c : Hex.hex2char(str3)) {
            i2 += c;
        }
        int i3 = i2 % 256;
        if (z) {
            String str6 = String.format("%02X%s", Integer.valueOf(gsSequence), strSubstring);
            if (btmode < 3) {
                UtilsField.btkey(null);
                str5 = "00000000000000000000000000000000";
            } else {
                str5 = btrand;
            }
            SpUtil.getInstance().setBtKey(str5);
            String strBleenc = BleHelper.bleenc(str6);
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
        this._paswd = "000000000000000000000000000000";
        return getCmd("33", "000000000000000000000000000000", btencode);
    }

    public String cmdBeacon(String str) {
        return getCmd("36", str, btencode);
    }

    public String cmdMake(String str) {
        return getCmd("35", str, btencode);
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
        if (str.equals("303130")) {
            return cmdMake("08000000");
        }
        if (str.equals("303131")) {
            return cmdMake("00080000");
        }
        if (str.equals("303124")) {
            return cmdMake("00002000");
        }
        if (str.equals("303125")) {
            return cmdMake("00020000");
        }
        if (str.equals("303126")) {
            return cmdMake("00030000");
        }
        if (str.equals("303127")) {
            return cmdMake("00070000");
        }
        if (str.equals("303120")) {
            return cmdMake("020000");
        }
        if (str.equals("303121")) {
            return cmdMake("030000");
        }
        if (str.equals("303122")) {
            return cmdMake("070000");
        }
        if (str.equals("303101")) {
            return cmdPainc();
        }
        if (str.equals("303103")) {
            return cmdMake("00004000");
        }
        if (str.equals("303110")) {
            return cmdMake("00010000");
        }
        if (str.equals("303111")) {
            return cmdMake("00050000");
        }
        if (str.equals("303115")) {
            return cmdMake("01000000");
        }
        if (str.equals("303116")) {
            return cmdMake("05000000");
        }
        if (str.equals("303112")) {
            return cmdMake("01000000");
        }
        if (str.equals("303117")) {
            return cmdMake("00000000");
        }
        if (str.equals("303132")) {
            return cmdMake("00040000");
        }
        return str.equals("303133") ? cmdMake("04000000") : "";
    }
}
