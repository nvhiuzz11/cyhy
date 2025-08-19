package com.hyll.ble;

import android.os.Message;
import com.hyll.Cmd.CmdHelper;
import com.hyll.Cmd.CmdRequest;
import com.hyll.Cmd.SendTcpStatus;
import com.hyll.Utils.ErrorCode;
import com.hyll.Utils.Hex;
import com.hyll.Utils.MediaUtil;
import com.hyll.Utils.MyApplication;
import com.hyll.Utils.TreeNode;
import com.hyll.Utils.UtilsField;
import com.hyll.ble.IBleCmd;
import com.hyll.export.UtilsDialog;
import com.tencent.connect.common.Constants;
import java.util.Timer;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;
import kotlinx.coroutines.DebugKt;
import org.altbeacon.beacon.service.RangedBeacon;

/* loaded from: classes2.dex */
public class BleOFAN_MOD extends IBleCmd {
    static final int MODE_GET_RAND = 1;
    static final int MODE_SET_RAND = 2;
    static final int MODE_UNKNOWN = 0;
    static final int MODE_VALID = 3;
    public static boolean btencode = true;
    static int btmode = 0;
    static int gsSequence = 0;
    static String lscmd = "";
    BluetoothLeAnion _ble;
    private Lock _cmdlock;
    String _paswd;
    CmdRequest _req;
    private Lock _seqlock;
    long _stime;
    private long _stimer;
    long _thtime;
    private Timer _timer;
    private int _validseq;
    String buf;
    int mlen;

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

    public BleOFAN_MOD() {
        this._cmdlock = new ReentrantLock();
        this._seqlock = new ReentrantLock();
        this.mlen = 0;
        this._paswd = null;
        this._validseq = 0;
        this._ble = MyApplication.bleAnion();
    }

    public BleOFAN_MOD(BluetoothLeAnion bluetoothLeAnion) {
        this._cmdlock = new ReentrantLock();
        this._seqlock = new ReentrantLock();
        this.mlen = 0;
        this._paswd = null;
        this._validseq = 0;
        this._ble = bluetoothLeAnion;
    }

    @Override // com.hyll.ble.IBleCmd
    public void sendCmd(CmdRequest cmdRequest) {
        checkThread();
        if (btmode != 3 || !this._ble.isConnected()) {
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
        this._cmdlock.lock();
        long jCurrentTimeMillis = System.currentTimeMillis();
        this._stime = jCurrentTimeMillis;
        this._thtime = jCurrentTimeMillis + RangedBeacon.DEFAULT_MAX_TRACKING_AGE;
        this._req = cmdRequest;
        cmdRequest._seq = "";
        String cmd = getCmd(cmdRequest._trcd, cmdRequest._keys);
        if (cmd.isEmpty()) {
            TreeNode treeNode2 = new TreeNode();
            UtilsField.setRetCode(treeNode2, ErrorCode.EX_BT_NOT_SUPPORT);
            CmdHelper.sendMessage(cmdRequest._slot, 0, treeNode2);
            this._req = null;
            return;
        }
        if (!cmd.equals("-")) {
            lscmd = cmd;
            this._ble.writeCharacteristic(cmd, 1);
        }
        this._cmdlock.unlock();
    }

    @Override // com.hyll.ble.IBleCmd
    public synchronized void sendValid() {
    }

    @Override // com.hyll.ble.IBleCmd
    public void setConnect(boolean z) {
        TreeNode treeNodeCurdev = UtilsField.curdev();
        if (!z) {
            btmode = 0;
            clear();
            if (treeNodeCurdev != null) {
                treeNodeCurdev.set("anion_ol", "0");
            }
            UtilsField.updateBtSt();
            return;
        }
        btmode = 3;
        if (treeNodeCurdev != null) {
            treeNodeCurdev.set("anion_ol", "1");
        }
        UtilsField.updateBtSt();
    }

    @Override // com.hyll.ble.IBleCmd
    public boolean onRecvice(String str) {
        this.buf += str;
        while (this.buf.length() >= 6) {
            if (this.mlen > 0 && this.buf.substring(0, 2).equals("A5")) {
                if (this.buf.length() >= this.mlen) {
                    break;
                    break;
                }
                break;
            }
            while (this.buf.length() >= 4 && !this.buf.substring(0, 2).equals("A5")) {
                this.buf = this.buf.substring(2);
            }
            if (this.buf.length() >= 4) {
                this.mlen = (Integer.parseInt(this.buf.substring(4, 6), 16) * 2) + 8;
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
        if (treeNodeCurdev == null || btMsg.msg.length() < 8) {
            return;
        }
        treeNode.copy(treeNodeCurdev.node("lloc"));
        try {
            treeNode.set("fs", (cArrHex2char[0] & 1) == 0 ? "0" : "1");
            char c = cArrHex2char[0];
            if ((c & 2) > 0) {
                treeNode.set("st_lev", Constants.VIA_TO_TYPE_QZONE);
            } else if ((c & 4) > 0) {
                treeNode.set("st_lev", "3");
            } else if ((c & '\b') > 0) {
                treeNode.set("st_lev", "2");
            } else if ((c & 16) > 0) {
                treeNode.set("st_lev", "1");
            } else {
                treeNode.set("st_lev", "0");
            }
            treeNode.set("flz", (cArrHex2char[0] & ' ') == 0 ? "0" : "1");
            treeNode.set(DebugKt.DEBUG_PROPERTY_VALUE_AUTO, ((cArrHex2char[0] & '@') == 0 ? "0" : "1") + ((cArrHex2char[0] & 128) == 0 ? "0" : "1"));
            char c2 = cArrHex2char[1];
            if ((c2 & 1) > 0) {
                treeNode.set("st_lef", Constants.VIA_TO_TYPE_QZONE);
            } else if ((c2 & 2) > 0) {
                treeNode.set("st_lef", "3");
            } else if ((c2 & 4) > 0) {
                treeNode.set("st_lef", "2");
            } else if ((c2 & '\b') > 0) {
                treeNode.set("st_lef", "1");
            } else {
                treeNode.set("st_lef", "0");
            }
            treeNode.set("st_elec", (cArrHex2char[1] & ' ') == 0 ? "0" : "1");
            treeNode.set("summer", (cArrHex2char[1] & '@') == 0 ? "1" : "0");
            treeNode.set("opt_idle", String.format("%c", Character.valueOf(cArrHex2char[2])));
            treeNode.set("opt_work", String.format("%c", Character.valueOf(cArrHex2char[3])));
            if (btMsg.msg.length() >= 10) {
                treeNode.set("ctrl_bg", btMsg.msg.substring(8, 10));
            } else {
                treeNode.set("ctrl_bg", "00");
            }
            treeNode.set("tid", UtilsField.tid());
            UtilsField.parseVstStatus(treeNode);
            SendTcpStatus.onStatusBt(treeNode);
        } catch (NullPointerException e) {
            e.printStackTrace();
        } catch (Exception e2) {
            e2.printStackTrace();
        }
    }

    public void onMessage() {
        IBleCmd.BtMsg btMsg = new IBleCmd.BtMsg();
        TreeNode treeNode = new TreeNode();
        CmdRequest cmdRequest = this._req;
        if (!getResponse(btMsg) || btMsg.trcd == null || btMsg.type == null) {
            return;
        }
        if (btMsg.type.equals("60")) {
            parserStatus(btMsg);
        } else if (btMsg.type.equals("70") && btMsg.msg.length() >= 4 && btMsg.msg.substring(0, 4).equals("FFFF")) {
            this._ble.writeCharacteristic(lscmd, 1);
        }
        if (cmdRequest != null) {
            if (cmdRequest._hbs != null) {
                cmdRequest._hbs.sendEmptyMessage(0);
            }
            cmdRequest._bleparm = "suc";
            treeNode.clear();
            UtilsField.setRetCode(treeNode, ErrorCode.SUCCESS);
            CmdHelper.sendMessage(cmdRequest._slot, 0, treeNode);
            MediaUtil.onCommand(cmdRequest._trcd);
            this._req = null;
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
        if (str.length() < 6 || !chkRsp(str)) {
            return false;
        }
        try {
            btMsg.pack = str;
            btMsg.type = str.substring(6, 8);
            btMsg.trsq = str.substring(2, 4);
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
        this._ble.isConnected();
        try {
            CmdRequest cmdRequest = this._req;
            if (cmdRequest != null) {
                long j = this._stimer;
                if (j > this._thtime || j > cmdRequest._expire - 3) {
                    UtilsDialog.hideWaiting();
                    this._req = null;
                }
            }
        } catch (Exception e) {
            UtilsDialog.hideWaiting();
            e.printStackTrace();
        }
    }

    public String getCmd(String str, String str2, boolean z) {
        int i;
        int i2;
        String str3;
        int i3 = gsSequence + 1;
        gsSequence = i3;
        if (i3 > 255) {
            gsSequence = 0;
        }
        TreeNode treeNodeCurdev = UtilsField.curdev();
        if (str2.length() == 6) {
            str3 = String.format("A5%02X%02X%s", Integer.valueOf(gsSequence), 4, str + str2);
        } else {
            if (treeNodeCurdev != null) {
                i = treeNodeCurdev.getInt("lloc.opt_idle");
                i2 = treeNodeCurdev.getInt("lloc.opt_work");
            } else {
                i = 180;
                i2 = 20;
            }
            if (i < 1) {
                i = 1;
            }
            if (i2 < 1) {
                i2 = 1;
            }
            str3 = String.format("A5%02X%02X%s%02X%02X", Integer.valueOf(gsSequence), 4, str + str2, Integer.valueOf(i), Integer.valueOf(i2));
        }
        char[] cArrHex2char = Hex.hex2char(str3);
        int length = cArrHex2char.length;
        int i4 = 0;
        for (int i5 = 1; i5 < length; i5++) {
            i4 += cArrHex2char[i5];
        }
        String str4 = String.format("%s%02X", str3, Integer.valueOf(i4 % 256));
        lscmd = str4;
        return str4;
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
        UtilsField.curdev();
        if (str.equals("303212")) {
            return getCmd("60", "08", btencode);
        }
        if (str.equals("303213")) {
            return getCmd("60", "09", btencode);
        }
        if (str.equals("303216")) {
            return getCmd("60", "02", btencode);
        }
        if (str.equals("303217")) {
            return getCmd("60", "03", btencode);
        }
        if (str.equals("303218")) {
            return getCmd("60", "0E", btencode);
        }
        if (str.equals("303219")) {
            return getCmd("60", "0B", btencode);
        }
        if (str.equals("303220")) {
            return getCmd("60", "0A", btencode);
        }
        if (str.equals("303221")) {
            return getCmd("60", String.format("10%02X%02X", Integer.valueOf(treeNode.getInt("opt_idle")), Integer.valueOf(treeNode.getInt("opt_work"))), btencode);
        }
        if (str.equals("303222")) {
            return getCmd("60", Constants.VIA_REPORT_TYPE_SET_AVATAR, btencode);
        }
        if (str.equals("303223")) {
            return getCmd("60", Constants.VIA_REPORT_TYPE_SHARE_TO_QZONE, btencode);
        }
        if (str.equals("303291")) {
            return getCmd("60", "07", btencode);
        }
        if (str.equals("303292")) {
            return getCmd("60", "06", btencode);
        }
        if (str.equals("303293")) {
            return getCmd("60", "05", btencode);
        }
        if (str.equals("303294")) {
            return getCmd("60", "04", btencode);
        }
        if (str.equals("303295")) {
            return getCmd("60", "0C", btencode);
        }
        if (str.equals("303296")) {
            return getCmd("60", "0D", btencode);
        }
        return str.equals("303297") ? getCmd("60", "0F", btencode) : "";
    }
}
