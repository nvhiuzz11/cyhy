package com.hyll.ble;

import android.os.Message;
import com.hyll.Cmd.ActionBleSync;
import com.hyll.Cmd.CmdHelper;
import com.hyll.Cmd.CmdRequest;
import com.hyll.Cmd.SendTcpStatus;
import com.hyll.Controller.UnLockController;
import com.hyll.Utils.ErrorCode;
import com.hyll.Utils.Hex;
import com.hyll.Utils.TreeNode;
import com.hyll.Utils.UtilsField;
import com.hyll.Utils.UtilsMsg;
import com.hyll.ble.IBleCmd;
import com.hyll.export.UtilsDialog;
import com.tencent.connect.common.Constants;
import java.util.Timer;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;
import org.altbeacon.beacon.service.RangedBeacon;

/* loaded from: classes2.dex */
public class BleOFANASD extends IBleCmd {
    private static long _qrytimer = 0;
    public static boolean btencode = true;
    static int btmode = 0;
    static int gsSequence = 0;
    static String lscmd = "";
    static String lsrecv = "";
    CmdRequest _req;
    long _stime;
    private long _stimer;
    long _thtime;
    private Timer _timer;
    String buf;
    private Lock _cmdlock = new ReentrantLock();
    int mlen = 0;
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

    public String cmdBeacon(String str) {
        return "";
    }

    public String cmdTimer() {
        return "";
    }

    public String cmdValid() {
        return "";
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
        if (btmode != 7 || !BluetoothControl.isConnected()) {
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
            if (!cmdRequest._trcd.equals("303330")) {
                TreeNode treeNode2 = new TreeNode();
                UtilsField.setRetCode(treeNode2, ErrorCode.EX_BT_NOT_SUPPORT);
                CmdHelper.sendMessage(cmdRequest._slot, 0, treeNode2);
            }
            this._req = null;
            return;
        }
        if (!cmd.equals("-")) {
            lscmd = cmd;
            BluetoothControl.sendCfg(cmd);
        }
        this._cmdlock.unlock();
    }

    @Override // com.hyll.ble.IBleCmd
    public synchronized void sendValid() {
    }

    @Override // com.hyll.ble.IBleCmd
    public void setConnect(boolean z) {
        if (!z) {
            btmode = 0;
            clear();
            UtilsField.updateBtSt();
        } else {
            btmode = 7;
            sendQuery();
            _qrytimer = System.currentTimeMillis() - 23000;
            UtilsField.updateBtSt();
        }
    }

    @Override // com.hyll.ble.IBleCmd
    public boolean onRecvice(String str) {
        this.buf += str;
        while (this.buf.length() >= 24) {
            if (this.buf.substring(0, 2).equals(Constants.VIA_REPORT_TYPE_SHARE_TO_TROOPBAR) && this.buf.substring(22, 24).equals(Constants.VIA_REPORT_TYPE_CHAT_AIO)) {
                this.mlen = 24;
            } else {
                this.buf = this.buf.substring(2);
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
        long jCurrentTimeMillis = System.currentTimeMillis() / 1000;
        if (treeNodeCurdev == null || btMsg.msg.length() < 8) {
            return;
        }
        treeNode.copy(treeNodeCurdev.node("lloc"));
        try {
            treeNode.set("sdt", jCurrentTimeMillis + "");
            String str = "0";
            treeNode.set("fs", (cArrHex2char[0] & '\b') == 0 ? "0" : "1");
            treeNode.set("flz", (cArrHex2char[0] & 4) == 0 ? "0" : "1");
            treeNode.set("dlz_stop", (cArrHex2char[0] & 2) == 0 ? "0" : "1");
            treeNode.set("dlz_voice", (cArrHex2char[0] & 1) == 0 ? "0" : "1");
            treeNode.set("fs_sw", (cArrHex2char[0] & 128) == 0 ? "0" : "1");
            if ((cArrHex2char[0] & '@') != 0) {
                str = "1";
            }
            treeNode.set("flz_sw", str);
            treeNode.set(UnLockController.MODE, btMsg.msg.substring(2, 4));
            char c = cArrHex2char[2];
            if (c == 1) {
                treeNode.set("st_lev", "1");
            } else if (c == 2) {
                treeNode.set("st_lev", "2");
            } else if (c == 3) {
                treeNode.set("st_lev", "3");
            } else {
                treeNode.set("st_lev", "1");
            }
            String strSubstring = btMsg.msg.substring(6, 8);
            if (strSubstring.equals("30") || strSubstring.equals("60") || strSubstring.equals("90")) {
                treeNode.set("fs_work", strSubstring);
            } else {
                treeNode.set("fs_work", "AA");
            }
            treeNode.set("fs_work", Integer.parseInt(treeNode.get("fs_work"), 16) + "");
            treeNode.set("fs_run", Integer.parseInt(btMsg.msg.substring(8, 10), 16) + "");
            treeNode.set("fs_idle", Integer.parseInt(btMsg.msg.substring(10, 12), 16) + "");
            treeNode.set("flz_run", Integer.parseInt(btMsg.msg.substring(12, 14), 16) + "");
            if ((cArrHex2char[6] & 15) == 1) {
                treeNode.set("dlz_mode", "1");
            } else {
                treeNode.set("dlz_mode", "2");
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
        if (getResponse(btMsg)) {
            parserStatus(btMsg);
            if (cmdRequest != null) {
                treeNode.set("req_rsp", "1");
                UtilsField.setRetCode(treeNode, ErrorCode.SUCCESS);
                CmdHelper.sendMessage(cmdRequest._slot, 0, treeNode);
                ActionBleSync.addResponse(cmdRequest._trcd, btMsg.msg);
                this._req = null;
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
        if (str.length() < 24 || !chkRsp(str)) {
            return false;
        }
        try {
            btMsg.pack = str;
            btMsg.type = str.substring(16, 18);
            btMsg.trsq = str.substring(0, 2);
            btMsg.msg = str.substring(2, str.length() - 4);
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

    public void sendQuery() {
        TreeNode treeNodeCurdev = UtilsField.curdev();
        if (treeNodeCurdev != null) {
            BluetoothControl.sendCfg(getCmd("50000000000000A500", treeNodeCurdev.node("lloc"), btencode));
        }
    }

    @Override // com.hyll.ble.IBleCmd
    public void checkThread() {
        runThread();
    }

    private void runThread() {
        this._validseq++;
        this._stimer = System.currentTimeMillis();
        BluetoothControl.isConnected();
        if (btmode == 7 && this._validseq % 2 == 0) {
            BluetoothControl.onReadRemoteRssi();
        }
        long j = this._stimer;
        if (j - _qrytimer > 25000) {
            _qrytimer = j;
            sendQuery();
        }
        try {
            CmdRequest cmdRequest = this._req;
            if (cmdRequest != null) {
                long j2 = this._stimer;
                if (j2 > this._thtime) {
                    UtilsDialog.hideWaiting();
                    UtilsMsg.response(this._req._slot, this._req._mode, ErrorCode.EX_BT_READ_TIMEOUT);
                    this._req = null;
                } else if (j2 > cmdRequest._expire - 3) {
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

    public String getCmd(String str, TreeNode treeNode, boolean z) {
        int i = gsSequence + 1;
        gsSequence = i;
        if (i > 255) {
            gsSequence = 0;
        }
        if (str.isEmpty()) {
            str = String.format("00%02X%02X%02X%02X%02X%02X%s00", Integer.valueOf(treeNode.getInt(UnLockController.MODE)), Integer.valueOf(treeNode.getInt("st_lev")), Integer.valueOf(treeNode.getInt("fs_work")), Integer.valueOf(treeNode.getInt("fs_run")), Integer.valueOf(treeNode.getInt("fs_idle")), Integer.valueOf(treeNode.getInt("flz_run")), treeNode.get("save_flag"));
        }
        int i2 = 0;
        for (char c : Hex.hex2char(str)) {
            i2 += c;
        }
        String str2 = String.format("23%s%02X24", str, Integer.valueOf(i2 % 256));
        lscmd = str2;
        return str2;
    }

    @Override // com.hyll.ble.IBleCmd
    public boolean isValid() {
        return btmode == 7;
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
        BleOFANASD bleOFANASD;
        String cmd;
        String cmd2;
        TreeNode treeNodeCurdev = UtilsField.curdev();
        TreeNode treeNode2 = new TreeNode();
        treeNode2.copy(treeNodeCurdev.node("lloc"));
        if (str.equals("303212")) {
            cmd2 = getCmd("500000000000000500", treeNode2, btencode);
            lsrecv = "235440800000000005000024";
        } else if (str.equals("303213")) {
            cmd2 = getCmd("A00000000000000500", treeNode2, btencode);
            lsrecv = "235000200000000005000024";
        } else if (str.equals("303216")) {
            cmd2 = getCmd("050000000000000500", treeNode2, btencode);
            lsrecv = "238820100000000005000024";
        } else if (str.equals("303217")) {
            cmd2 = getCmd("0A0000000000000500", treeNode2, btencode);
            lsrecv = "235000000000000005000024";
        } else if (str.equals("303218")) {
            treeNode2.set(UnLockController.MODE, "02");
            treeNode2.set("save_flag", Constants.VIA_REPORT_TYPE_SHARE_TO_QZONE);
            cmd2 = getCmd("", treeNode2, btencode);
            lsrecv = "235002000000000005000024";
        } else if (str.equals("303219")) {
            treeNode2.set(UnLockController.MODE, "04");
            treeNode2.set("save_flag", Constants.VIA_REPORT_TYPE_SHARE_TO_QZONE);
            cmd2 = getCmd("", treeNode2, btencode);
            lsrecv = "235004000000000005000024";
        } else if (str.equals("303220")) {
            treeNode2.set(UnLockController.MODE, "01");
            treeNode2.set("save_flag", Constants.VIA_REPORT_TYPE_SHARE_TO_QZONE);
            cmd2 = getCmd("", treeNode2, btencode);
            lsrecv = "235001000000000005000024";
        } else if (str.equals("303221")) {
            treeNode2.set(UnLockController.MODE, "08");
            treeNode2.set("save_flag", Constants.VIA_REPORT_TYPE_SHARE_TO_QZONE);
            cmd2 = getCmd("", treeNode2, btencode);
            lsrecv = "235001000000000005000024";
        } else {
            if (str.equals("303251")) {
                treeNode2.set("fs_work", treeNode.get("lloc.fs_work"));
                treeNode2.set("fs_run", treeNode.get("lloc.fs_run"));
                treeNode2.set("flz_run", treeNode.get("lloc.flz_run"));
                treeNode2.set("fs_idle", treeNode.get("lloc.fs_idle"));
                treeNode2.set("dlz_mode", treeNode.get("lloc.dlz_mode"));
                treeNode2.set("dlz_stop", treeNode.get("lloc.dlz_stop"));
                treeNode2.set("dlz_voice", treeNode.get("lloc.dlz_voice"));
                treeNode2.set("sf_power", treeNode.get("lloc.sf_power"));
                treeNode2.set("fs_sw", treeNode.get("lloc.fs_sw"));
                treeNode2.set("flz_sw", treeNode.get("lloc.flz_sw"));
                treeNode2.set("save_flag", Constants.VIA_REPORT_TYPE_JOININ_GROUP);
                bleOFANASD = this;
                cmd = bleOFANASD.getCmd("", treeNode2, btencode);
            } else if (str.equals("303252")) {
                treeNode2.set("fs_work", treeNode.get("lloc.fs_work"));
                treeNode2.set("fs_run", treeNode.get("lloc.fs_run"));
                treeNode2.set("flz_run", treeNode.get("lloc.flz_run"));
                treeNode2.set("fs_idle", treeNode.get("lloc.fs_idle"));
                treeNode2.set("dlz_mode", treeNode.get("lloc.dlz_mode"));
                treeNode2.set("dlz_stop", treeNode.get("lloc.dlz_stop"));
                treeNode2.set("dlz_voice", treeNode.get("lloc.dlz_voice"));
                treeNode2.set("sf_power", treeNode.get("lloc.sf_power"));
                treeNode2.set("fs_sw", treeNode.get("lloc.fs_sw"));
                treeNode2.set("flz_sw", treeNode.get("lloc.flz_sw"));
                treeNode2.set("save_flag", Constants.VIA_REPORT_TYPE_MAKE_FRIEND);
                bleOFANASD = this;
                cmd = bleOFANASD.getCmd("", treeNode2, btencode);
            } else if (str.equals("303253")) {
                treeNode2.set("fs_work", treeNode.get("lloc.fs_work"));
                treeNode2.set("fs_run", treeNode.get("lloc.fs_run"));
                treeNode2.set("flz_run", treeNode.get("lloc.flz_run"));
                treeNode2.set("fs_idle", treeNode.get("lloc.fs_idle"));
                treeNode2.set("dlz_mode", treeNode.get("lloc.dlz_mode"));
                treeNode2.set("dlz_stop", treeNode.get("lloc.dlz_stop"));
                treeNode2.set("dlz_voice", treeNode.get("lloc.dlz_voice"));
                treeNode2.set("sf_power", treeNode.get("lloc.sf_power"));
                treeNode2.set("fs_sw", treeNode.get("lloc.fs_sw"));
                treeNode2.set("flz_sw", treeNode.get("lloc.flz_sw"));
                treeNode2.set("save_flag", Constants.VIA_REPORT_TYPE_WPA_STATE);
                bleOFANASD = this;
                cmd = bleOFANASD.getCmd("", treeNode2, btencode);
            } else {
                if (str.equals("303254")) {
                    treeNode2.set("fs_work", treeNode.get("lloc.fs_work"));
                    treeNode2.set("fs_run", treeNode.get("lloc.fs_run"));
                    treeNode2.set("flz_run", treeNode.get("lloc.flz_run"));
                    treeNode2.set("fs_idle", treeNode.get("lloc.fs_idle"));
                    treeNode2.set("dlz_mode", treeNode.get("lloc.dlz_mode"));
                    treeNode2.set("dlz_stop", treeNode.get("lloc.dlz_stop"));
                    treeNode2.set("dlz_voice", treeNode.get("lloc.dlz_voice"));
                    treeNode2.set("sf_power", treeNode.get("lloc.sf_power"));
                    treeNode2.set("fs_sw", treeNode.get("lloc.fs_sw"));
                    treeNode2.set("flz_sw", treeNode.get("lloc.flz_sw"));
                    treeNode2.set("save_flag", Constants.VIA_REPORT_TYPE_START_WAP);
                    return getCmd("", treeNode2, btencode);
                }
                if (str.equals("303280")) {
                    return getCmd("110000000000000500", treeNode2, btencode);
                }
                if (str.equals("303281")) {
                    return getCmd("220000000000000500", treeNode2, btencode);
                }
                if (str.equals("303282")) {
                    return getCmd("030000000000000500", treeNode2, btencode);
                }
                if (str.equals("303283")) {
                    return getCmd("060000000000000500", treeNode2, btencode);
                }
                if (str.equals("303284")) {
                    return getCmd("300000000000000500", treeNode2, btencode);
                }
                if (str.equals("303285")) {
                    return getCmd("600000000000000500", treeNode2, btencode);
                }
                if (str.equals("303286")) {
                    return getCmd("550000000000000500", treeNode2, btencode);
                }
                if (str.equals("303287")) {
                    return getCmd("660000000000000500", treeNode2, btencode);
                }
                if (str.equals("303290")) {
                    treeNode2.set("save_flag", Constants.VIA_REPORT_TYPE_SET_AVATAR);
                    treeNode2.set("st_lev", treeNode.get("lloc.st_lev"));
                    String cmd3 = getCmd("", treeNode2, btencode);
                    lsrecv = "235001000000000005000024";
                    return cmd3;
                }
                if (str.equals("303291")) {
                    treeNode2.set("save_flag", Constants.VIA_REPORT_TYPE_SET_AVATAR);
                    treeNode2.set("st_lev", treeNode.get("03"));
                    String cmd4 = getCmd("", treeNode2, btencode);
                    lsrecv = "235001000000000005000024";
                    return cmd4;
                }
                if (str.equals("303292")) {
                    treeNode2.set("save_flag", Constants.VIA_REPORT_TYPE_SET_AVATAR);
                    treeNode2.set("st_lev", treeNode.get("02"));
                    return getCmd("", treeNode2, btencode);
                }
                if (str.equals("303293")) {
                    treeNode2.set("save_flag", Constants.VIA_REPORT_TYPE_SET_AVATAR);
                    treeNode2.set("st_lev", treeNode.get("01"));
                    return getCmd("", treeNode2, btencode);
                }
                if (str.equals("303294")) {
                    return getCmd("60", treeNodeCurdev, btencode);
                }
                if (str.equals("303295")) {
                    return getCmd("60", treeNodeCurdev, btencode);
                }
                if (str.equals("303296")) {
                    return getCmd("60", treeNodeCurdev, btencode);
                }
                return str.equals("303297") ? getCmd("60", treeNodeCurdev, btencode) : "";
            }
            return cmd;
        }
        return cmd2;
    }
}
