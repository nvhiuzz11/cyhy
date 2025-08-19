package com.hyll.ble;

import android.R;
import android.app.AlertDialog;
import android.content.DialogInterface;
import android.util.Log;
import android.widget.EditText;
import com.alipay.sdk.m.u.b;
import com.hyll.Cmd.ActionBleSync;
import com.hyll.Cmd.CmdHelper;
import com.hyll.Cmd.CmdRequest;
import com.hyll.Cmd.SendTcpStatus;
import com.hyll.Controller.ConfigActivity;
import com.hyll.Controller.ControllerHelper;
import com.hyll.Data.DataHelper;
import com.hyll.Utils.Base64Encoder;
import com.hyll.Utils.ErrorCode;
import com.hyll.Utils.Hex;
import com.hyll.Utils.SpUtil;
import com.hyll.Utils.TreeNode;
import com.hyll.Utils.UtilsApp;
import com.hyll.Utils.UtilsBt;
import com.hyll.Utils.UtilsField;
import com.hyll.Utils.UtilsMsg;
import com.hyll.Utils.UtilsUUID;
import com.hyll.ble.IBleCmd;
import com.hyll.export.UtilsDialog;
import com.hyll.export.UtilsVar;
import com.tencent.connect.common.Constants;
import java.security.InvalidKeyException;
import java.security.NoSuchAlgorithmException;
import java.util.Timer;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;
import javax.crypto.NoSuchPaddingException;
import org.altbeacon.beacon.logging.LogManager;
import org.altbeacon.beacon.service.RangedBeacon;

/* loaded from: classes2.dex */
public class BleOFCY2 extends IBleCmd {
    static final int FIRM_FIRM_CHECK = 18;
    static final int FIRM_FIRM_RESULT = 19;
    static final int FIRM_GET_RAND = 13;
    static final int FIRM_GET_VER = 12;
    static final int FIRM_PACKET_FIN = 17;
    static final int FIRM_PACKET_GET = 16;
    static final int FIRM_PACKET_SET = 15;
    static final int FIRM_SET_RAND = 14;
    static final int FIRM_UNKNOWN = 11;
    static final int MODE_GET_RAND = 1;
    static final int MODE_SET_RAND = 2;
    static final int MODE_UNKNOWN = 0;
    static final int MODE_VALID = 3;
    public static boolean btencode = true;
    static String btfirm = "";
    static int btfmode = 11;
    static int btmode = 0;
    static String btrand = "";
    static String enbtfirm = "";
    static String enbtrand = "";
    static int gsSequence;
    static int gsi;
    public IBleCmd.OnBleMsg _call;
    String _paswd;
    CmdRequest _req;
    String _setpaswd;
    long _stime;
    private long _stimer;
    long _thtime;
    private Timer _timer;
    String _uuid;
    String buf;
    final String gsFill = "00000000000000000000000000000000";
    int mlen = 0;
    String _def_paswd = "011F82C942BEFDA29B6ED487A51DA1";
    public int _clrlock = 0;
    private Lock _lock = new ReentrantLock();
    private int _validseq = 0;
    public long s_time = 0;
    public int n_retry = 0;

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
    public void sendCmd(CmdRequest cmdRequest) {
        String cmd = getCmd(cmdRequest._trcd, cmdRequest._keys);
        if (btmode != 3) {
            return;
        }
        if (BluetoothControl.isConnected()) {
            this._req = cmdRequest;
            long jCurrentTimeMillis = System.currentTimeMillis();
            this._stime = jCurrentTimeMillis;
            this._thtime = jCurrentTimeMillis + RangedBeacon.DEFAULT_MAX_TRACKING_AGE;
            ControllerHelper.addLoadingText("lang.tips.loading");
            ControllerHelper.addLoadingText("lang.tips.command");
            ControllerHelper.addLoadingText("lang.tips.conn_tcp");
            ControllerHelper.addLoadingText("lang.tips.request");
            ControllerHelper.addLoadingText("lang.tips.wait_srv");
            BluetoothControl.sendCfg(cmd);
            ControllerHelper.addLoadingText("lang.tips.response");
            return;
        }
        this._req = null;
    }

    int getkey() {
        String strBtkey = UtilsField.btkey();
        Hex.bytesToHexString(BLESend.scanRecord);
        this._uuid = BluetoothControl.MY_SERVICE_UUID_KEY;
        this._paswd = "";
        String str = BluetoothControl.MY_SERVICE_UUID_MODE;
        if (str.equals("01") && !UtilsBt.getBlePaswd().isEmpty()) {
            String str2 = "01" + UtilsBt.getBlePaswd();
            this._paswd = str2;
            if (str2.equals("01")) {
                this._paswd = "";
            }
        } else if (str.equals("03") && !UtilsBt.getBlePaswd().isEmpty()) {
            String str3 = "03" + UtilsBt.getBlePaswd().substring(0, 14) + UtilsUUID.getClientBtMac();
            this._paswd = str3;
            if (str3.equals("03")) {
                this._paswd = "";
            }
        } else {
            String str4 = "01" + strBtkey.substring(0, 28);
            this._paswd = str4;
            if (str4.equals("01")) {
                this._paswd = "";
            }
        }
        return 0;
    }

    @Override // com.hyll.ble.IBleCmd
    public void sendValid() {
        int i = btmode;
        if (i < 2) {
            sendGetBtRand();
        } else if (i == 2) {
            BluetoothControl.sendCfg(cmdSetBtRand());
        }
    }

    @Override // com.hyll.ble.IBleCmd
    public void setConnect(boolean z) {
        if (!z) {
            btmode = 0;
        }
        btmode = 0;
        checkThread();
        getkey();
    }

    @Override // com.hyll.ble.IBleCmd
    public boolean onRecvice(String str) {
        CmdRequest cmdRequest = this._req;
        this.buf += str;
        while (this.buf.length() > 6) {
            if (this.mlen == 0) {
                while (this.buf.length() >= 6 && !this.buf.substring(0, 4).equals("FF55") && !this.buf.substring(0, 6).equals("525353")) {
                    if (this.buf.startsWith("504B45534554")) {
                        if (this.buf.indexOf(Constants.VIA_REPORT_TYPE_SHARE_TO_TROOPBAR) > 0) {
                            if (cmdRequest != null) {
                                String str2 = this.buf;
                                String[] strArrSplit = Hex.hexStringToString(str2.substring(0, str2.indexOf(Constants.VIA_REPORT_TYPE_SHARE_TO_TROOPBAR))).substring(7).split(",");
                                TreeNode treeNode = new TreeNode();
                                if (strArrSplit.length >= 3) {
                                    treeNode.set("body.btpke", strArrSplit[0]);
                                    treeNode.set("body.rssi_unlock", strArrSplit[1]);
                                    treeNode.set("body.rssi_lock", strArrSplit[2]);
                                }
                                treeNode.set("req_rsp", "1");
                                UtilsField.setRetCode(treeNode, ErrorCode.SUCCESS);
                                CmdHelper.sendMessage(cmdRequest._slot, 0, treeNode);
                                ActionBleSync.addResponse(cmdRequest._trcd, this.buf);
                                this._req = null;
                            }
                            this.buf = this.buf.substring(6);
                        } else {
                            if (this.buf.length() <= 30) {
                                return true;
                            }
                            this.buf = this.buf.substring(6);
                        }
                    } else {
                        this.buf = this.buf.substring(2);
                    }
                }
                if (this.buf.length() >= 6) {
                    if (this.buf.substring(0, 6).equals("525353")) {
                        this.mlen = 14;
                    } else {
                        this.mlen = (Integer.parseInt(this.buf.substring(4, 6), 16) + 4) * 2;
                    }
                }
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
        char[] cArrHex2char = Hex.hex2char(btMsg.msg);
        if (treeNodeCurdev == null || btMsg.msg.length() < 44) {
            return;
        }
        TreeNode treeNodeNode = treeNodeCurdev.node("lloc");
        try {
            String str = treeNodeNode.get("vst");
            if (str.isEmpty() || str.equals("0000000000000000")) {
                str = "0000001000000000";
            }
            treeNodeNode.set("vst", btMsg.msg.substring(0, 4) + btMsg.msg.substring(6, 8) + str.substring(6, 8) + btMsg.msg.substring(4, 6) + str.substring(10));
            treeNodeNode.set("volt", (cArrHex2char[6] * '\n') + "");
            treeNodeNode.set("mileage", Integer.parseInt(btMsg.msg.substring(12, 20), 16) + "");
            treeNodeNode.set("speed", Integer.parseInt(btMsg.msg.substring(28, 30), 16) + "");
            UtilsField.parseVstStatusCy(treeNodeNode);
            SendTcpStatus.onStatusBt(treeNodeNode);
            UtilsField.sendUpdate(0, null);
        } catch (NullPointerException e) {
            e.printStackTrace();
        } catch (Exception e2) {
            e2.printStackTrace();
        }
    }

    public void parserStatus03(IBleCmd.BtMsg btMsg) {
        TreeNode treeNodeCurdev = UtilsField.curdev();
        TreeNode treeNode = new TreeNode();
        char[] cArrHex2char = Hex.hex2char(btMsg.msg);
        if (treeNodeCurdev == null || btMsg.msg.length() < 44) {
            return;
        }
        treeNode.copy(treeNodeCurdev.node("lloc"));
        try {
            String str = treeNode.get("vst");
            if (str.isEmpty() || str.equals("0000000000000000")) {
                str = "0000001000000000";
            }
            treeNode.set("vst", btMsg.msg.substring(0, 4) + btMsg.msg.substring(6, 8) + str.substring(6, 8) + btMsg.msg.substring(4, 6) + str.substring(10));
            treeNode.set("volt", (cArrHex2char[6] * '\n') + "");
            treeNode.set("mileage", Integer.parseInt(btMsg.msg.substring(12, 20), 16) + "");
            treeNode.set("speed", Integer.parseInt(btMsg.msg.substring(28, 30), 16) + "");
            if (btMsg.msg.length() > 64) {
                String strEncode = Base64Encoder.encode(Hex.hexToBytes(btMsg.msg.substring(50, 64) + "0000000000000000"));
                treeNode.set("aircond", strEncode);
                LogManager.i("aircond", strEncode, new Object[0]);
            }
            UtilsField.parseVstStatusCy(treeNode);
            SendTcpStatus.onStatusBt(treeNode);
            UtilsField.sendUpdate(0, null);
        } catch (NullPointerException | Exception unused) {
        }
    }

    public void parserStatus15(IBleCmd.BtMsg btMsg) {
        CmdRequest cmdRequest;
        TreeNode treeNode = new TreeNode();
        if (btMsg.msg.length() < 20 || (cmdRequest = this._req) == null) {
            return;
        }
        int i = cmdRequest._slot;
        UtilsField.setRetCode(treeNode, ErrorCode.SUCCESS);
        TreeNode treeNodeNode = treeNode.node("body");
        treeNode.set("req_rsp", "1");
        try {
            treeNodeNode.set("flag1", btMsg.msg.substring(2, 4));
            treeNodeNode.set("flag2", btMsg.msg.substring(4, 6));
            treeNodeNode.set("flag3", btMsg.msg.substring(6, 8));
            treeNodeNode.set("flag4", btMsg.msg.substring(8, 10));
            treeNodeNode.set("stop1", Integer.parseInt(btMsg.msg.substring(10, 12), 16) + "");
            treeNodeNode.set("stop2", Integer.parseInt(btMsg.msg.substring(12, 14), 16) + "");
            treeNodeNode.set("stop3", Integer.parseInt(btMsg.msg.substring(14, 16), 16) + "");
            treeNodeNode.set("wnducent", Integer.parseInt(btMsg.msg.substring(16, 18), 16) + "");
            treeNodeNode.set("oilon", Integer.parseInt(btMsg.msg.substring(18, 20), 16) + "");
            CmdHelper.sendMessage(i, 0, treeNode);
        } catch (Exception e) {
            LogManager.i("st15", btMsg.msg + e.getLocalizedMessage(), new Object[0]);
        }
    }

    public void parserStatus16(IBleCmd.BtMsg btMsg) {
        CmdRequest cmdRequest;
        TreeNode treeNode = new TreeNode();
        if (btMsg.msg.length() < 26 || (cmdRequest = this._req) == null) {
            return;
        }
        int i = cmdRequest._slot;
        UtilsField.setRetCode(treeNode, ErrorCode.SUCCESS);
        TreeNode treeNodeNode = treeNode.node("body");
        treeNode.set("req_rsp", "1");
        try {
            treeNodeNode.set("stime", Integer.parseInt(btMsg.msg.substring(2, 4), 16) + "");
            treeNodeNode.set("rstime1", Integer.parseInt(btMsg.msg.substring(4, 6), 16) + "");
            treeNodeNode.set("rstime2", Integer.parseInt(btMsg.msg.substring(6, 8), 16) + "");
            treeNodeNode.set("rstime3", Integer.parseInt(btMsg.msg.substring(8, 10), 16) + "");
            treeNodeNode.set("wndup", Integer.parseInt(btMsg.msg.substring(10, 12), 16) + "");
            treeNodeNode.set("wnddown", Integer.parseInt(btMsg.msg.substring(12, 14), 16) + "");
            treeNodeNode.set("door", Integer.parseInt(btMsg.msg.substring(14, 16), 16) + "");
            treeNodeNode.set("trunk", Integer.parseInt(btMsg.msg.substring(16, 18), 16) + "");
            treeNodeNode.set("lock", Integer.parseInt(btMsg.msg.substring(18, 20), 16) + "");
            treeNodeNode.set("unlock", Integer.parseInt(btMsg.msg.substring(20, 22), 16) + "");
            treeNodeNode.set("hand", Integer.parseInt(btMsg.msg.substring(22, 24), 16) + "");
            treeNodeNode.set("horn", Integer.parseInt(btMsg.msg.substring(24, 26), 16) + "");
            CmdHelper.sendMessage(i, 0, treeNode);
        } catch (Exception e) {
            LogManager.i("st16", btMsg.msg + e.getLocalizedMessage(), new Object[0]);
        }
    }

    public void onMessage() {
        IBleCmd.BtMsg btMsg = new IBleCmd.BtMsg();
        CmdRequest cmdRequest = this._req;
        if (!getResponse(btMsg) || btMsg.trcd == null || btMsg.type == null || btMsg.id == null) {
            return;
        }
        if (btMsg.type.equals("62")) {
            if (btMsg.id.equals("01")) {
                parserStatus(btMsg);
                return;
            }
            if (btMsg.id.equals("03")) {
                parserStatus03(btMsg);
                return;
            }
            if (btMsg.id.equals(Constants.VIA_REPORT_TYPE_WPA_STATE)) {
                parserStatus15(btMsg);
                this._req = null;
                UtilsDialog.hideWaiting();
                return;
            } else {
                if (btMsg.id.equals(Constants.VIA_REPORT_TYPE_START_WAP)) {
                    parserStatus16(btMsg);
                    this._req = null;
                    UtilsDialog.hideWaiting();
                    return;
                }
                if (cmdRequest != null) {
                    CmdHelper.sendMessage(cmdRequest._slot, 0, null);
                    this._req = null;
                    UtilsDialog.hideWaiting();
                }
                if (btfmode != 11) {
                    onFirmRsp(btMsg);
                    return;
                }
                return;
            }
        }
        if (btMsg.type.equals("6E")) {
            if (btMsg.id.equals("05")) {
                if (cmdRequest != null) {
                    CmdHelper.sendMessage(cmdRequest._slot, 0, null);
                    this._req = null;
                    UtilsDialog.hideWaiting();
                }
            } else if (btMsg.id.equals("06") && cmdRequest != null) {
                CmdHelper.sendMessage(cmdRequest._slot, 0, null);
                this._req = null;
                UtilsDialog.hideWaiting();
            }
        }
        if (btmode == 3) {
            if (btMsg.trcd.equals("6730") && btMsg.msg.length() >= 2) {
                if (btMsg.msg.substring(0, 2).equals("01")) {
                    UtilsBt.setPaswd(this._setpaswd);
                    getkey();
                    if (cmdRequest != null) {
                        CmdHelper.sendMessage(cmdRequest._slot, 0, null);
                        this._req = null;
                        return;
                    }
                    return;
                }
                UtilsDialog.hideWaiting();
                return;
            }
            if (cmdRequest != null) {
                CmdHelper.sendMessage(cmdRequest._slot, 0, null);
                this._req = null;
            }
            if (btfmode != 11) {
                onFirmRsp(btMsg);
                return;
            }
            return;
        }
        if (btMsg.trcd.equals("6702") && btMsg.msg.length() >= 2) {
            if (btMsg.msg.substring(0, 2).equals("01")) {
                btmode = 3;
                UtilsField.sendUpdate(0, null);
                if (this._paswd.equals(this._def_paswd)) {
                    modiPaswd();
                }
                Log.w("BLECY002", "btget key valid success " + btMsg.pack);
                return;
            }
            btmode = 1;
            sendValid();
            Log.e("lzhBLECY002", "btget key valid failed " + btMsg.pack);
            return;
        }
        if (!btMsg.trcd.equals("6701") || btMsg.msg.length() < 2) {
            return;
        }
        if (btMsg.msg.substring(0, 2).equals("01")) {
            btmode = 2;
            btrand = btMsg.msg.substring(6);
            SpUtil.getInstance().setBtKey(BluetoothControl.getMask());
            enbtrand = BleHelper.bleenc(btrand);
            UtilsVar.setBTRand(btrand);
            sendValid();
            Log.w("BLECY002", btrand + "]  btget key success [" + btMsg.pack);
            return;
        }
        if (btMsg.msg.length() >= 4 && btMsg.msg.substring(0, 4).compareToIgnoreCase("7F59") == 0) {
            UtilsBt.setPaswd("");
            this._paswd = this._def_paswd;
            sendValid();
        } else {
            UtilsBt.setPaswd("");
            this._paswd = this._def_paswd;
            sendValid();
            Log.e("lzhBLECY002", "btget key failed " + btMsg.pack);
        }
    }

    public void modiPaswd() {
        getkey();
        String str = this._paswd;
        this._setpaswd = str;
        BluetoothControl.sendCfg(getCmd("27", "30", str, btencode));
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
        if (str.length() < 13) {
            return false;
        }
        if (chkRsp(str)) {
            try {
                btMsg.pack = str;
                if (btencode) {
                    String strSubstring = str.substring(8, 9);
                    if (strSubstring.equals("2")) {
                        String strSubstring2 = str.substring(10, str.length() - 4);
                        if (strSubstring2.length() % 32 == 0) {
                            SpUtil.getInstance().setBtKey(btfirm);
                            str = str.substring(0, 10) + BleHelper.decrypt(strSubstring2) + str.substring(str.length() - 4);
                        } else {
                            Log.e("lzhble invalid response", str);
                            return false;
                        }
                    } else if (strSubstring.equals("3")) {
                        String strSubstring3 = str.substring(10, str.length() - 4);
                        if (strSubstring3.length() % 32 == 0) {
                            SpUtil.getInstance().setBtKey(btrand);
                            str = str.substring(0, 10) + BleHelper.decrypt(strSubstring3) + str.substring(str.length() - 4);
                        } else {
                            Log.e("lzhble invalid response", str);
                            return false;
                        }
                    } else if (strSubstring.equals("1") || strSubstring.equals(Constants.VIA_TO_TYPE_QZONE)) {
                        String strSubstring4 = str.substring(10, str.length() - 4);
                        if (strSubstring4.length() % 32 == 0) {
                            SpUtil.getInstance().setBtKey(BluetoothControl.getMask());
                            str = str.substring(0, 10) + BleHelper.decrypt(strSubstring4) + str.substring(str.length() - 4);
                        } else {
                            Log.e("lzhble invalid response", str);
                            return false;
                        }
                    }
                }
                btMsg.rsp = str;
                btMsg.type = str.substring(10, 12);
                btMsg.id = str.substring(12, 14);
                btMsg.flen = Integer.parseInt(str.substring(18, 20), 16);
                if ((str.length() - 6) - (btMsg.flen * 2) > 20) {
                    btMsg.msg = str.substring(20, (str.length() - 6) - (btMsg.flen * 2));
                } else {
                    btMsg.msg = str.substring(20, str.length() - 6);
                }
                btMsg.trcd = btMsg.type + btMsg.id;
                return true;
            } catch (NumberFormatException e) {
                e.printStackTrace();
                return true;
            } catch (StringIndexOutOfBoundsException e2) {
                e2.printStackTrace();
                return true;
            }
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
            }
            if (this._validseq % 2 == 0) {
                BluetoothControl.onReadRemoteRssi();
            }
        }
        CmdRequest cmdRequest = this._req;
        if (cmdRequest != null) {
            long j = this._stimer;
            if (j > this._thtime) {
                UtilsMsg.response(cmdRequest._slot, this._req._mode, ErrorCode.EX_BT_READ_TIMEOUT);
                this._req = null;
                UtilsDialog.hideWaiting();
            } else if (j > cmdRequest._expire - 3) {
                UtilsMsg.response(this._req._slot, this._req._mode, ErrorCode.EX_BT_READ_TIMEOUT);
                this._req = null;
                UtilsDialog.hideWaiting();
            }
        }
        checkFirm();
    }

    public String getCmd(String str, String str2, String str3, boolean z) {
        int i;
        int i2;
        String str4;
        int i3;
        String str5;
        String str6 = str3;
        UtilsField.btkey(null);
        int length = str3.length() / 2;
        int i4 = gsSequence + 1;
        gsSequence = i4;
        if (i4 > 255) {
            gsSequence = 0;
        }
        if (z) {
            i3 = (length + 6) % 16;
            if (i3 > 0) {
                i3 = 16 - i3;
                str6 = str6 + "00000000000000000000000000000000".substring(0, i3 * 2);
            }
            i = length + i3 + 1;
            i2 = i + 8;
            if (btfmode > 14) {
                str4 = String.format("20%s%s%02X%02X%02X%s", str, str2, Integer.valueOf(gsSequence), Integer.valueOf(i), Integer.valueOf(i3), str6);
            } else {
                str4 = btmode < 3 ? String.format("40%s%s%02X%02X%02X%s", str, str2, Integer.valueOf(gsSequence), Integer.valueOf(i), Integer.valueOf(i3), str6) : String.format("30%s%s%02X%02X%02X%s", str, str2, Integer.valueOf(gsSequence), Integer.valueOf(i), Integer.valueOf(i3), str6);
            }
        } else {
            i = length + 0 + 1;
            i2 = i + 8;
            str4 = String.format("01%s%s%02X%02X%02X%s", str, str2, Integer.valueOf(gsSequence), Integer.valueOf(i), 0, str6);
            i3 = 0;
        }
        int i5 = 0;
        for (char c : Hex.hex2char(str4)) {
            i5 += c;
        }
        String str7 = String.format("%s%s%02X%02X%02X%s%02X", str, str2, Integer.valueOf(gsSequence), Integer.valueOf(i), Integer.valueOf(i3), str6, Integer.valueOf(i5 % 256));
        LogManager.i("send", str7, new Object[0]);
        if (!z) {
            str5 = String.format("%02X3001%s", Integer.valueOf(i2), str7);
        } else if (btfmode > 14) {
            SpUtil.getInstance().setBtKey(btfirm);
            str5 = String.format("%02X3020%s", Integer.valueOf(i2), BleHelper.bleenc(str7));
        } else if (btmode < 3) {
            SpUtil.getInstance().setBtKey(BluetoothControl.getMask());
            str5 = String.format("%02X3040%s", Integer.valueOf(i2), BleHelper.bleenc(str7));
        } else {
            SpUtil.getInstance().setBtKey(btrand);
            str5 = String.format("%02X3030%s", Integer.valueOf(i2), BleHelper.bleenc(str7));
        }
        int i6 = 0;
        for (char c2 : Hex.hex2char(str5)) {
            i6 += c2;
        }
        int i7 = i6 % 256;
        return z ? String.format("FF55%s%02X00", str5, Integer.valueOf(i7)) : String.format("FF55%s%02X00", str5, Integer.valueOf(i7));
    }

    public String getCmd2(String str, String str2, String str3, String str4, boolean z) {
        int i;
        int i2;
        String str5;
        int i3;
        String str6;
        String str7 = str3;
        UtilsField.btkey(null);
        int length = str3.length() / 2;
        int i4 = gsSequence + 1;
        gsSequence = i4;
        if (i4 > 255) {
            gsSequence = 0;
        }
        if (z) {
            i3 = (length + 6) % 16;
            if (i3 > 0) {
                i3 = 16 - i3;
                str7 = str7 + "00000000000000000000000000000000".substring(0, i3 * 2);
            }
            i = length + i3 + 1;
            i2 = i + 8;
            if (btfmode > 14) {
                str5 = String.format("20%s%s%02X%02X%02X%s", str, str2, Integer.valueOf(gsSequence), Integer.valueOf(i), Integer.valueOf(i3), str7);
            } else {
                str5 = btmode < 3 ? String.format("10%s%s%02X%02X%02X%s", str, str2, Integer.valueOf(gsSequence), Integer.valueOf(i), Integer.valueOf(i3), str7) : String.format("30%s%s%02X%02X%02X%s", str, str2, Integer.valueOf(gsSequence), Integer.valueOf(i), Integer.valueOf(i3), str7);
            }
        } else {
            i = length + 0 + 1;
            i2 = i + 8;
            str5 = String.format("01%s%s%02X%02X%02X%s", str, str2, Integer.valueOf(gsSequence), Integer.valueOf(i), 0, str7);
            i3 = 0;
        }
        int i5 = 0;
        for (char c : Hex.hex2char(str5)) {
            i5 += c;
        }
        String str8 = String.format("%s%s%02X%02X%02X%s%02X", str, str2, Integer.valueOf(gsSequence), Integer.valueOf(i), Integer.valueOf(i3), str7, Integer.valueOf(i5 % 256));
        LogManager.i("cy02 send", str8, new Object[0]);
        if (!z) {
            str6 = String.format("%02X3001%s", Integer.valueOf(i2), str8);
        } else if (btfmode > 14) {
            SpUtil.getInstance().setBtKey(btfirm);
            str6 = String.format("%02X3020%s", Integer.valueOf(i2), BleHelper.bleenc(str8));
        } else if (btmode < 3) {
            SpUtil.getInstance().setBtKey(BluetoothControl.getMask());
            str6 = String.format("%02X3010%s", Integer.valueOf(i2), BleHelper.bleenc(str8));
        } else {
            SpUtil.getInstance().setBtKey(btrand);
            str6 = String.format("%02X30%s%s", Integer.valueOf(i2), str4, BleHelper.bleenc(str8));
        }
        int i6 = 0;
        for (char c2 : Hex.hex2char(str6)) {
            i6 += c2;
        }
        int i7 = i6 % 256;
        return z ? String.format("FF55%s%02X00", str6, Integer.valueOf(i7)) : String.format("FF55%s%02X00", str6, Integer.valueOf(i7));
    }

    public String cmdLock(String str) {
        return getCmd("2F", str, "", btencode);
    }

    public String cmdUnLock(String str) {
        return getCmd("2F", str, "", btencode);
    }

    public String cmdTrunkOpen() {
        return getCmd("2F", "05", "", btencode);
    }

    public String cmdTrunkClose() {
        return getCmd("2F", "06", "", btencode);
    }

    public String cmdStart(String str) {
        String str2;
        String str3;
        String str4;
        str2 = "1E";
        if (UtilsField.curdev() != null) {
            try {
                str3 = DataHelper.getcfg("config.devcfg.303413");
                try {
                    str3 = String.format("%02X", Integer.valueOf(Integer.parseInt(str3)));
                } catch (Exception unused) {
                    str2 = str3;
                    str4 = str2;
                    return getCmd("2F", str, str4, btencode);
                }
            } catch (Exception unused2) {
                str4 = str2;
                return getCmd("2F", str, str4, btencode);
            }
        } else {
            str3 = "1E";
        }
        str2 = str3.equals("00") ? "1E" : str3;
        str4 = str2 + String.format("%02X", Integer.valueOf(Integer.parseInt(DataHelper.getcfg("config.devcfg.303410"))));
        return getCmd("2F", str, str4, btencode);
    }

    public String cmdStop(String str) {
        return getCmd("2F", str, "", btencode);
    }

    public String cmdPainc() {
        return getCmd("2F", "07", "", btencode);
    }

    public void sendGetBtRand() {
        if (this._lock.tryLock()) {
            if (this._paswd == null) {
                getkey();
            }
            String str = this._paswd;
            if (str != null && !str.isEmpty()) {
                BluetoothControl.sendCfg(getCmd("27", "01", "020F" + this._paswd, btencode));
            } else if (this._clrlock == 0) {
                this._clrlock = 1;
                sendGetPaswd();
            }
            this._lock.unlock();
        }
    }

    public void sendGetPaswd() {
        ConfigActivity.topActivity().runOnUiThread(new Runnable() { // from class: com.hyll.ble.BleOFCY2.1
            @Override // java.lang.Runnable
            public void run() {
                final EditText editText = new EditText(ConfigActivity.topActivity());
                editText.setInputType(TreeNode.stringValue);
                AlertDialog.Builder builder = new AlertDialog.Builder(ConfigActivity.topActivity());
                builder.setTitle("密码错误,请重新输入连接密码").setIcon(R.drawable.ic_dialog_info).setView(editText).setNegativeButton("取消", new DialogInterface.OnClickListener() { // from class: com.hyll.ble.BleOFCY2.1.1
                    @Override // android.content.DialogInterface.OnClickListener
                    public void onClick(DialogInterface dialogInterface, int i) {
                        BluetoothControl.disconnect();
                        UtilsBt.setPaswd("");
                        BleOFCY2.this._paswd = "";
                        BleOFCY2.this._clrlock = 0;
                    }
                });
                builder.setPositiveButton("连接", new DialogInterface.OnClickListener() { // from class: com.hyll.ble.BleOFCY2.1.2
                    @Override // android.content.DialogInterface.OnClickListener
                    public void onClick(DialogInterface dialogInterface, int i) {
                        String string = editText.getText().toString();
                        if (string.length() < 4) {
                            UtilsDialog.showAlert("输入错误", "密码至少4位", "确定", null);
                        } else {
                            UtilsBt.setPaswd(string);
                            BleOFCY2.this.getkey();
                            BluetoothControl.sendCfg(BleOFCY2.this.getCmd("27", "01", "020F" + BleOFCY2.this._paswd, BleOFCY2.btencode));
                        }
                        BleOFCY2.this._clrlock = 0;
                    }
                });
                builder.setCancelable(false);
                builder.show();
            }
        });
    }

    public String cmdSetBtRand() {
        return getCmd("27", "02", "0210" + enbtrand, btencode);
    }

    @Override // com.hyll.ble.IBleCmd
    public boolean isValid() {
        return btmode == 3;
    }

    public boolean isConnect() {
        return btmode != 0;
    }

    public String cmdCommand(String str, String str2) {
        return getCmd("2F", str, str2, btencode);
    }

    @Override // com.hyll.ble.IBleCmd
    public String getValid() {
        return cmdUnLock("04");
    }

    @Override // com.hyll.ble.IBleCmd
    public String getCmd(String str, TreeNode treeNode) {
        if (str.equals("303130")) {
            return cmdTrunkOpen();
        }
        if (str.equals("303131")) {
            return cmdTrunkClose();
        }
        if (str.equals("303125")) {
            return cmdStart("02");
        }
        if (str.equals("303126")) {
            return cmdStart(Constants.VIA_REPORT_TYPE_MAKE_FRIEND);
        }
        if (str.equals("303127")) {
            return cmdStart(Constants.VIA_REPORT_TYPE_WPA_STATE);
        }
        if (str.equals("303120")) {
            return cmdStart("01");
        }
        if (str.equals("303121")) {
            return cmdStart(Constants.VIA_REPORT_TYPE_SET_AVATAR);
        }
        if (str.equals("303122")) {
            return cmdStart(Constants.VIA_REPORT_TYPE_JOININ_GROUP);
        }
        if (str.equals("303123")) {
            return cmdStart("18");
        }
        if (str.equals("303101")) {
            return cmdPainc();
        }
        if (str.equals("303106")) {
            return getCmd("2F", Constants.VIA_REPORT_TYPE_DATALINE, "01", btencode);
        }
        if (str.equals("303107")) {
            return getCmd("2F", Constants.VIA_REPORT_TYPE_DATALINE, "00", btencode);
        }
        if (str.equals("303108")) {
            return getCmd("2F", "21", "0000", btencode);
        }
        if (str.equals("303110")) {
            return cmdStart("03");
        }
        if (str.equals("303111")) {
            return cmdLock(Constants.VIA_REPORT_TYPE_SHARE_TO_QQ);
        }
        if (str.equals("303115")) {
            return cmdStart("04");
        }
        if (str.equals("303116")) {
            return cmdUnLock(Constants.VIA_REPORT_TYPE_SHARE_TO_QZONE);
        }
        if (str.equals("303104")) {
            return cmdUnLock("21");
        }
        if (str.equals("303105")) {
            return cmdUnLock(Constants.VIA_REPORT_TYPE_DATALINE);
        }
        if (str.equals("303132")) {
            return cmdCommand("08", "02");
        }
        if (str.equals("303133")) {
            return cmdCommand("09", "02");
        }
        if (str.equals("303136")) {
            return cmdCommand("20", "01");
        }
        if (str.equals("303137")) {
            return cmdCommand("20", "02");
        }
        if (str.equals("303143")) {
            return cmdUnLock("0E");
        }
        if (str.equals("303144")) {
            return cmdUnLock("0F");
        }
        if (str.equals("303180")) {
            if (treeNode.get("operator").equals("1")) {
                return getCmd("2F", Constants.VIA_REPORT_TYPE_SHARE_TO_TROOPBAR, "00", btencode);
            }
            return getCmd("2F", Constants.VIA_REPORT_TYPE_CHAT_AIO, "00", btencode);
        }
        if (str.equals("303181")) {
            if (treeNode.get("operator").equals("1")) {
                return getCmd("2F", Constants.VIA_REPORT_TYPE_SHARE_TO_TROOPBAR, "00", btencode);
            }
            return getCmd("2F", Constants.VIA_REPORT_TYPE_CHAT_AIO, "00", btencode);
        }
        if (!str.equals("303184") && !str.equals("303186")) {
            if (str.equals("303187")) {
                return cmdCommand(Constants.VIA_REPORT_TYPE_CHAT_AUDIO, "01");
            }
            if (str.equals("303188")) {
                return cmdCommand(Constants.VIA_REPORT_TYPE_CHAT_AUDIO, "00");
            }
            if (str.equals("303330")) {
                String str2 = UtilsApp.gsAppCfg().get("application.btble.OF.mode");
                this._setpaswd = treeNode.get("paswd");
                if (str2.equals("01") && !UtilsBt.getBlePaswd().isEmpty()) {
                    str2 = "01" + this._setpaswd.substring(0, 28);
                } else if (str2.equals("03") && !UtilsBt.getBlePaswd().isEmpty()) {
                    str2 = "03" + this._setpaswd.substring(0, 14) + UtilsUUID.getClientBtMac();
                }
                return getCmd("27", "30", str2, btencode);
            }
            if (str.equals("303400")) {
                return getCmd2("2E", "09", "", "32", btencode);
            }
            if (str.equals("303425")) {
                if (treeNode.get("operator").equals("1")) {
                    return getCmd2("2E", "06", (String.format("%02X%02X%02X%02X", Integer.valueOf(treeNode.getInt("stime")), Integer.valueOf(treeNode.getInt("rstime1")), Integer.valueOf(treeNode.getInt("rstime2")), Integer.valueOf(treeNode.getInt("rstime3"))) + String.format("%02X%02X%02X%02X", Integer.valueOf(treeNode.getInt("wndup")), Integer.valueOf(treeNode.getInt("wnddown")), Integer.valueOf(treeNode.getInt("door")), Integer.valueOf(treeNode.getInt("trunk")))) + String.format("%02X%02X%02X%02X", Integer.valueOf(treeNode.getInt("lock")), Integer.valueOf(treeNode.getInt("unlock")), Integer.valueOf(treeNode.getInt("hand")), Integer.valueOf(treeNode.getInt("horn"))), "32", btencode);
                }
                return getCmd2(Constants.VIA_REPORT_TYPE_DATALINE, Constants.VIA_REPORT_TYPE_START_WAP, "", "32", btencode);
            }
            if (str.equals("303426")) {
                if (treeNode.get("operator").equals("1")) {
                    return getCmd2("2E", "05", (treeNode.get("flag1") + treeNode.get("flag2") + treeNode.get("flag3") + treeNode.get("flag4")) + String.format("%02X%02X%02X%02X%02X", Integer.valueOf(treeNode.getInt("stop1")), Integer.valueOf(treeNode.getInt("stop2")), Integer.valueOf(treeNode.getInt("stop3")), Integer.valueOf(treeNode.getInt("wnducent")), Integer.valueOf(treeNode.getInt("oilon"))), "32", btencode);
                }
                return getCmd2(Constants.VIA_REPORT_TYPE_DATALINE, Constants.VIA_REPORT_TYPE_WPA_STATE, "", "32", btencode);
            }
            if (str.equals("303457")) {
                String strBtkey = UtilsField.btkey(null);
                String strBytesToHex = Hex.bytesToHex((strBtkey.length() > 8 ? String.format("CHKPWD,%s", strBtkey.substring(0, 8)) : String.format("CHKPWD,00000000", new Object[0])).getBytes());
                LogManager.i("send", strBytesToHex, new Object[0]);
                return strBytesToHex;
            }
            if (str.equals("303461")) {
                if (treeNode.get("operator").equals("1")) {
                    String strBytesToHex2 = Hex.bytesToHex(String.format("PKESET,%d,%d,%d", Integer.valueOf(treeNode.getInt("btpke")), Integer.valueOf(treeNode.getInt("rssi_unlock")), Integer.valueOf(treeNode.getInt("rssi_lock"))).getBytes());
                    LogManager.i("send", strBytesToHex2, new Object[0]);
                    return strBytesToHex2;
                }
                String strBytesToHex3 = Hex.bytesToHex("PKEGET".getBytes());
                LogManager.i("send", strBytesToHex3, new Object[0]);
                return strBytesToHex3;
            }
            if (!str.equals("303463")) {
                return "";
            }
            String strBytesToHex4 = Hex.bytesToHex(String.format("CHKRSSI", new Object[0]).getBytes());
            LogManager.i("send", strBytesToHex4, new Object[0]);
            return strBytesToHex4;
        }
        return cmdCommand("21", String.format("%02X%02X", Integer.valueOf(treeNode.getInt("air_lf_temp")), Integer.valueOf(treeNode.getInt("air_fanlevel"))));
    }

    public void checkFirm() {
        switch (btfmode) {
            case 12:
                getVersion();
                break;
            case 13:
                cmdGetFireRand();
                break;
            case 14:
                cmdSetFirmRand();
                break;
            case 15:
                if (System.currentTimeMillis() - this.s_time >= b.a) {
                    int i = this.n_retry;
                    this.n_retry = i + 1;
                    if (i > 5) {
                        if (this._call != null) {
                            IBleCmd.BtMsg btMsg = new IBleCmd.BtMsg();
                            btMsg.trcd = "0000";
                            this._call.onBleMsg(btMsg);
                        }
                        btfmode = 11;
                        break;
                    } else if (this._call != null) {
                        IBleCmd.BtMsg btMsg2 = new IBleCmd.BtMsg();
                        btMsg2.trcd = "3401";
                        this._call.onBleMsg(btMsg2);
                        break;
                    }
                }
                break;
            case 16:
                if (System.currentTimeMillis() - this.s_time >= 2000) {
                    int i2 = this.n_retry;
                    this.n_retry = i2 + 1;
                    if (i2 > 5) {
                        if (this._call != null) {
                            IBleCmd.BtMsg btMsg3 = new IBleCmd.BtMsg();
                            btMsg3.trcd = "0000";
                            this._call.onBleMsg(btMsg3);
                        }
                        btfmode = 11;
                        break;
                    } else if (this._call != null) {
                        IBleCmd.BtMsg btMsg4 = new IBleCmd.BtMsg();
                        btMsg4.trcd = "3601";
                        this._call.onBleMsg(btMsg4);
                        break;
                    }
                }
                break;
            case 18:
                if (System.currentTimeMillis() - this.s_time >= 2000) {
                    if (this._call != null) {
                        IBleCmd.BtMsg btMsg5 = new IBleCmd.BtMsg();
                        btMsg5.trcd = "3701";
                        this._call.onBleMsg(btMsg5);
                    }
                    sendFirmCheckSend();
                    break;
                }
                break;
            case 19:
                if (this._call != null) {
                    IBleCmd.BtMsg btMsg6 = new IBleCmd.BtMsg();
                    btMsg6.trcd = "3721";
                    this._call.onBleMsg(btMsg6);
                }
                sendFirmUpdateSend();
                break;
        }
    }

    public void onFirmRsp(IBleCmd.BtMsg btMsg) {
        IBleCmd.OnBleMsg onBleMsg;
        if (btMsg.msg == null || btMsg.msg.length() < 2 || this._call == null) {
            return;
        }
        boolean z = false;
        if (btMsg.trcd.equals("6205") && btMsg.msg.length() > 6) {
            if (btMsg.msg.substring(0, 2).equals("01")) {
                btMsg.value = btMsg.msg.substring(6);
                Log.w("BLECY002", "btget version valid success " + btMsg.pack);
                btfmode = 11;
                z = true;
            } else {
                Log.e("lzhBLECY002", "btget version valid failed " + btMsg.pack);
            }
        } else if (btMsg.trcd.equals("6703") && btMsg.msg.length() >= 2) {
            if (btMsg.msg.substring(0, 2).equals("01")) {
                btfmode = 14;
                btfirm = btMsg.msg.substring(6);
                SpUtil.getInstance().setBtKey(UtilsField.btkey());
                enbtfirm = BleHelper.bleenc(btfirm);
                cmdSetFirmRand();
                Log.w("BLECY002", "btget version valid success " + btMsg.pack);
                z = true;
            } else {
                Log.e("lzhBLECY002", "btget version valid failed " + btMsg.pack);
            }
        } else if (btMsg.trcd.equals("6704") && btMsg.msg.length() >= 2) {
            if (btMsg.msg.substring(0, 2).equals("01")) {
                btfmode = 15;
                z = true;
            } else {
                Log.e("lzhBLECY002", "btget version valid failed " + btMsg.pack);
            }
        } else if (btMsg.trcd.equals("7401") && btMsg.msg.length() >= 2) {
            if (btMsg.msg.substring(0, 2).equals("01")) {
                btfmode = 16;
                z = true;
            } else {
                Log.e("lzhBLECY002", "btget version valid failed " + btMsg.pack);
            }
        } else {
            if (btMsg.trcd.equals("7401") && btMsg.msg.length() >= 2) {
                if (!btMsg.msg.substring(0, 2).equals("01")) {
                    Log.e("lzhBLECY002", "btget version valid failed " + btMsg.pack);
                }
            } else if (btMsg.trcd.equals("7601") && btMsg.msg.length() >= 2) {
                if (!btMsg.msg.substring(0, 2).equals("01")) {
                    Log.e("lzhBLECY002", "btget version valid failed " + btMsg.pack);
                }
            } else if (btMsg.trcd.equals("7701") && btMsg.msg.length() >= 2) {
                if (btMsg.msg.substring(0, 2).equals("01")) {
                    sendFirmUpdate("");
                } else {
                    Log.e("lzhBLECY002", "btget version valid failed " + btMsg.pack);
                }
            } else if (btMsg.trcd.equals("7721") && btMsg.msg.length() >= 2) {
                btfmode = 11;
                if (!btMsg.msg.substring(0, 2).equals("01")) {
                    Log.e("lzhBLECY002", "btget version valid failed " + btMsg.pack);
                }
            }
            z = true;
        }
        if (!z || (onBleMsg = this._call) == null) {
            return;
        }
        onBleMsg.onBleMsg(btMsg);
    }

    public void sendCmd(String str, String str2, String str3) {
        BluetoothControl.sendCfg(getCmd("27", "03", "0110", btencode));
    }

    public String cmdGetFireRand() {
        String cmd = getCmd("27", "03", "0110", btencode);
        BluetoothControl.sendCfg(cmd);
        return cmd;
    }

    public String cmdSetFirmRand() {
        String cmd = getCmd("27", "04", "0110" + enbtfirm, btencode);
        BluetoothControl.sendCfg(cmd);
        return cmd;
    }

    public void getVersion() {
        String cmd = getCmd(Constants.VIA_REPORT_TYPE_DATALINE, "05", "01FF", btencode);
        this.s_time = System.currentTimeMillis();
        BluetoothControl.sendCfg(cmd);
    }

    @Override // com.hyll.ble.IBleCmd
    public void sendFirmInfo(String str) {
        String cmd = getCmd("34", "01", String.format("01%02X%s", Integer.valueOf(str.length() / 2), str), btencode);
        this.s_time = System.currentTimeMillis();
        BluetoothControl.sendCfg(cmd);
    }

    @Override // com.hyll.ble.IBleCmd
    public void sendFirm(String str) {
        String cmd = getCmd("36", "01", str, btencode);
        this.s_time = System.currentTimeMillis();
        BluetoothControl.sendCfg(cmd);
    }

    @Override // com.hyll.ble.IBleCmd
    public void sendFirmCheck(String str) {
        btfmode = 18;
    }

    public void sendFirmCheckSend() {
        String cmd = getCmd("37", "01", "", btencode);
        this.s_time = System.currentTimeMillis();
        BluetoothControl.sendCfg(cmd);
    }

    @Override // com.hyll.ble.IBleCmd
    public void sendFirmUpdate(String str) {
        btfmode = 19;
    }

    public void sendFirmUpdateSend() {
        String cmd = getCmd("37", "21", "", btencode);
        this.s_time = System.currentTimeMillis();
        BluetoothControl.sendCfg(cmd);
    }

    @Override // com.hyll.ble.IBleCmd
    public void initFrimUpdate(IBleCmd.OnBleMsg onBleMsg, int i) {
        if (onBleMsg == null) {
            this._call = onBleMsg;
            btfmode = 11;
            return;
        }
        this._call = onBleMsg;
        if (i == 0) {
            btfmode = 12;
            getVersion();
        } else if (i == 1) {
            btfmode = 13;
            cmdGetFireRand();
        }
    }

    public void sendFirmGetRand() {
        String cmd = getCmd("27", "03", "0110", btencode);
        this.s_time = System.currentTimeMillis();
        BluetoothControl.sendCfg(cmd);
    }

    public void sendFirmSetRand() {
        String cmd = getCmd("27", "04", "0110" + enbtfirm, btencode);
        this.s_time = System.currentTimeMillis();
        BluetoothControl.sendCfg(cmd);
    }
}
