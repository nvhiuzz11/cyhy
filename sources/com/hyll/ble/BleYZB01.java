package com.hyll.ble;

import android.hardware.camera2.CameraAccessException;
import android.os.Message;
import com.alipay.sdk.m.p0.b;
import com.autonavi.base.amap.mapcore.tools.GLMapStaticValue;
import com.hyll.Cmd.ActionBleSync;
import com.hyll.Cmd.CmdHelper;
import com.hyll.Cmd.CmdRequest;
import com.hyll.Cmd.ConnTcp;
import com.hyll.Cmd.SendTcpStatus;
import com.hyll.Controller.ControllerHelper;
import com.hyll.Controller.UnLockController;
import com.hyll.Data.DataHelper;
import com.hyll.Utils.Base64Encoder;
import com.hyll.Utils.DateTime;
import com.hyll.Utils.ErrorCode;
import com.hyll.Utils.Hex;
import com.hyll.Utils.MediaUtil;
import com.hyll.Utils.Server;
import com.hyll.Utils.SpUtil;
import com.hyll.Utils.ToastUtil;
import com.hyll.Utils.TreeNode;
import com.hyll.Utils.UtilsApp;
import com.hyll.Utils.UtilsField;
import com.hyll.Utils.UtilsLight;
import com.hyll.Utils.UtilsMsg;
import com.hyll.ble.IBleCmd;
import com.hyll.export.UtilsDialog;
import com.tencent.connect.common.Constants;
import java.security.InvalidKeyException;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Timer;
import java.util.TreeMap;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;
import javax.crypto.BadPaddingException;
import javax.crypto.IllegalBlockSizeException;
import javax.crypto.NoSuchPaddingException;
import org.altbeacon.beacon.logging.LogManager;

/* loaded from: classes2.dex */
public class BleYZB01 extends IBleCmd {
    static final int MODE_GET_RAND = 1;
    static final int MODE_SET_RAND = 2;
    static final int MODE_UNKNOWN = 0;
    static final int MODE_VALID = 3;
    public static final char TST_AUTO_LEFT = ' ';
    public static final int TST_STATUS1 = 1;
    public static final int TST_STATUS2 = 2;
    public static final char TST_VCL_ENG = 16;
    public static final char TST_VCL_LOK = ' ';
    static int gsi;
    String _blelockcmd;
    String _bleshakecmd;
    String _bleunlockcmd;
    long _contime;
    String _paswd;
    CmdRequest _req;
    long _stime;
    private long _stimer;
    CmdRequest _swapreq;
    long _thtime;
    private Timer _timer;
    String buf;
    int btmode = 0;
    public boolean btencode = true;
    int gsSequence = 0;
    final String gsFill = "00000000000000000000000000000000";
    int mlen = 0;
    String btrand = "";
    String _lscode = "";
    List<String> _cmds = new ArrayList();
    Map<String, String> _cmdrsp = new TreeMap();
    long _packseq = 1;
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
    public synchronized void sendCmd(CmdRequest cmdRequest) {
        checkThread();
        if (this.btmode == 3 && BluetoothControl.isConnected()) {
            if (cmdRequest._trcd.equals("303420") || cmdRequest._trcd.equals("303402")) {
                this._cmds.clear();
                this._cmdrsp.clear();
                this._cmds = getCmdSwap(cmdRequest._trcd, cmdRequest._keys);
                this._swapreq = cmdRequest;
                String str = "";
                cmdRequest._expire = System.currentTimeMillis();
                for (int i = 0; i < this._cmds.size(); i++) {
                    this._swapreq._expire += 2500;
                    str = str + this._cmds.get(i);
                }
                BluetoothControl.sendCfg(str);
            } else {
                this._req = cmdRequest;
                cmdRequest._seq = "";
                String cmd = getCmd(cmdRequest._trcd, cmdRequest._keys);
                CmdRequest cmdRequest2 = this._req;
                if (cmdRequest2 != null) {
                    cmdRequest2._blecmd = cmd;
                }
                long jCurrentTimeMillis = System.currentTimeMillis();
                this._stime = jCurrentTimeMillis;
                this._thtime = jCurrentTimeMillis + 2000;
                if (cmd.isEmpty()) {
                    if (cmdRequest._hb != null) {
                        cmdRequest._hb.sendEmptyMessage(0);
                    }
                    this._req = null;
                } else if (!cmd.equals("-")) {
                    ControllerHelper.addLoadingText("lang.tips.command");
                    ControllerHelper.addLoadingText("lang.tips.conn_tcp");
                    ControllerHelper.addLoadingText("lang.tips.request");
                    ControllerHelper.addLoadingText("lang.tips.wait_srv");
                    BluetoothControl.sendCfg(cmd);
                    ControllerHelper.addLoadingText("lang.tips.response");
                    if (cmdRequest._trcd.equals("303433") || cmdRequest._trcd.equals("303432")) {
                        this._req = null;
                    }
                    ActionBleSync.addCtrl(cmdRequest);
                }
            }
            return;
        }
        if (cmdRequest._hb != null) {
            TreeNode treeNode = new TreeNode();
            treeNode.clear();
            UtilsField.setRetCode(treeNode, ErrorCode.EX_BT_CONNECT);
            Message message = new Message();
            message.what = 0;
            message.obj = treeNode.toJson();
            cmdRequest._hb.sendMessage(message);
            cmdRequest._hb.sendEmptyMessage(0);
        }
        this._req = null;
    }

    public List<String> getCmdSwap(String str, TreeNode treeNode) {
        String str2;
        String strSubstring;
        ArrayList arrayList = new ArrayList();
        if (str.equals("303420")) {
            String str3 = treeNode.get("addr") + treeNode.get(b.d);
            String str4 = treeNode.get("operator").equals("1") ? String.format("EF%02X57", Integer.valueOf((str3.length() / 2) + 1)) + str3 : String.format("EF%02X52", Integer.valueOf((treeNode.get("addr").length() / 2) + 1)) + treeNode.get("addr");
            int length = (str4.length() / 24) + (str4.length() % 24 > 0 ? 1 : 0);
            int i = 1;
            while (!str4.isEmpty()) {
                if (str4.length() > 24) {
                    String strSubstring2 = str4.substring(0, 24);
                    strSubstring = str4.substring(24);
                    str2 = strSubstring2;
                } else {
                    str2 = str4;
                    strSubstring = "";
                }
                arrayList.add(getCmds("E0", this._packseq, length, i, str2, false));
                i++;
                str4 = strSubstring;
            }
        } else if (str.equals("303402")) {
            arrayList.add(getCmds("E0", this._packseq, 1, 1, String.format("EF%02X3F", 1), false));
        }
        return arrayList;
    }

    private String getCmds(String str, long j, int i, int i2, String str2, boolean z) throws BadPaddingException, NoSuchPaddingException, IllegalBlockSizeException, NoSuchAlgorithmException, InvalidKeyException {
        String str3;
        UtilsField.btkey(null);
        String strSubstring = (String.format("%02X%02X%02X", Integer.valueOf(i), Integer.valueOf(i2), Integer.valueOf(str2.length() / 2)) + str2 + "0000000000000000000000000000").substring(0, 30);
        CmdRequest cmdRequest = this._swapreq;
        if (cmdRequest != null && (cmdRequest._seq == null || this._swapreq._seq.isEmpty())) {
            this._swapreq._seq = String.format("%02X", Long.valueOf(j));
        }
        String str4 = z ? String.format("FF12%s%02X%s", str, Long.valueOf(j), strSubstring) : String.format("FF00%s%02X%s", str, Long.valueOf(j), strSubstring);
        LogManager.i("EXTRA_DATA BLE Send", str4, new Object[0]);
        int i3 = 0;
        for (char c : Hex.hex2char(str4)) {
            i3 += c;
        }
        int i4 = i3 % 256;
        if (z) {
            String str5 = String.format("%02X%s", Long.valueOf(j), strSubstring);
            SpUtil.getInstance().setBtKey(this.btrand);
            String strBleenc = BleHelper.bleenc(str5);
            if (this.btmode < 3) {
                str3 = String.format("FF11%s%s", str, strBleenc);
            } else {
                str3 = String.format("FF12%s%s", str, strBleenc);
            }
        } else {
            str3 = String.format("FF00%s%02X%s", str, Long.valueOf(j), strSubstring);
        }
        return String.format("%s%02X", str3, Integer.valueOf(i4));
    }

    @Override // com.hyll.ble.IBleCmd
    public void sendValid() {
        int i = this.btmode;
        if (i < 3 && i != 0) {
            BluetoothControl.sendCfg(cmdValid());
            gsi++;
        } else {
            if (i == 3 || BluetoothControl.connState() != 2) {
                return;
            }
            this.btmode = 1;
            BluetoothControl.sendCfg(cmdValid());
            gsi++;
        }
    }

    @Override // com.hyll.ble.IBleCmd
    public void setConnect(boolean z) {
        if (!z) {
            this.btmode = 0;
            clear();
            UtilsField.updateBtSt();
        } else {
            this._contime = System.currentTimeMillis();
            this.btmode = 1;
            checkThread();
            UtilsField.updateBtSt();
        }
    }

    @Override // com.hyll.ble.IBleCmd
    public synchronized boolean onRecvice(String str) {
        this.buf += str;
        LogManager.i("EXTRA_DATA recv", str, new Object[0]);
        if (this.buf.length() <= 2) {
            return false;
        }
        if (this.mlen == 0) {
            while (this.buf.length() >= 6 && !this.buf.substring(0, 4).equals("FF00") && !this.buf.substring(0, 4).equals("FF11") && !this.buf.substring(0, 4).equals("FF12")) {
                this.buf = this.buf.substring(2);
            }
            if (this.buf.length() >= 6) {
                this.mlen = 40;
            }
        }
        if (this.mlen <= 0) {
            return false;
        }
        if (this.buf.length() < this.mlen) {
            return false;
        }
        onMessage();
        return true;
    }

    public void parserStatus69(IBleCmd.BtMsg btMsg) throws NumberFormatException {
        TreeNode treeNodeCurdev = UtilsField.curdev();
        TreeNode treeNode = new TreeNode();
        char[] cArrHex2char = Hex.hex2char(btMsg.msg);
        if (treeNodeCurdev == null || btMsg.msg.length() < 10) {
            return;
        }
        LogManager.i("EXTRA_DATA st69", btMsg.msg, new Object[0]);
        treeNode.copy(treeNodeCurdev.node("lloc"));
        try {
            char c = cArrHex2char[0];
            if ((c & 2) > 0) {
                String str = treeNode.get("vst");
                if (str.length() != 16 || str.equals("0000000000000000")) {
                    str = "0000001000000000";
                }
                treeNode.set("vst", btMsg.msg.substring(2, 8) + btMsg.msg.substring(10, 12) + btMsg.msg.substring(8, 10) + str.substring(10));
                if (!btMsg.msg.substring(12, 14).equals("FF") && !btMsg.msg.substring(12, 14).equals("00")) {
                    treeNode.set("volt", Integer.parseInt(btMsg.msg.substring(12, 14), 16) + "");
                    treeNode.set("fmvolt", UtilsField.getStVoltStr(treeNode));
                }
                if (!btMsg.msg.substring(14, 16).equals("FF")) {
                    treeNode.set("speed", Integer.parseInt(btMsg.msg.substring(14, 16), 16) + "");
                }
                String strSubstring = btMsg.msg.substring(16, 18);
                if (!strSubstring.equals("FF") && !strSubstring.equals("00")) {
                    treeNode.set("fuel", (Integer.parseInt(strSubstring, 16) * 10) + "");
                }
                String strSubstring2 = btMsg.msg.substring(18, 20);
                if (!strSubstring2.equals("FF") && !strSubstring2.equals("00")) {
                    treeNode.set("fuel_avg", Integer.parseInt(strSubstring2, 16) + "");
                }
                String strSubstring3 = btMsg.msg.substring(20, 26);
                if (!strSubstring3.equals("FFFFFF") && !strSubstring3.equals(ErrorCode.SUCCESS)) {
                    treeNode.set("mileage", Integer.parseInt(strSubstring3, 16) + "");
                }
                String strSubstring4 = btMsg.msg.substring(26, 28);
                if (!strSubstring4.equals("FF") && !strSubstring4.equals("00")) {
                    treeNode.set("temp", Integer.parseInt(strSubstring4, 16) + "");
                    treeNode.set("fmtmp", UtilsField.getStTempStr(treeNode));
                }
                String str2 = treeNode.get("eng");
                long jCurrentTimeMillis = System.currentTimeMillis() / 1000;
                UtilsField.parseVstStatus(treeNode);
                if (str2.equals("0") && treeNode.get("eng").equals("1") && jCurrentTimeMillis - treeNodeCurdev.getLong("s_303120") < 60 && treeNodeCurdev.getLong("rdt_sdt") < treeNodeCurdev.getLong("s_303120")) {
                    treeNode.set("lstart", jCurrentTimeMillis + "");
                    String str3 = (stopTime() * 60) + "";
                    treeNode.set("dsdt", str3);
                    treeNodeCurdev.set("lloc.dsdt", str3);
                    treeNodeCurdev.set("rdt", str3);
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
                return;
            }
            if ((c & '\b') <= 0 || !btMsg.msg.substring(2, 4).equals("82") || btMsg.msg.length() < 30) {
                return;
            }
            String strSubstring5 = btMsg.msg.substring(4, 30);
            treeNode.get("airclean");
            int i2 = Integer.parseInt(strSubstring5.substring(14, 17), 16);
            int i3 = Integer.parseInt(strSubstring5.substring(17, 20), 16);
            String str4 = String.format("%04X", Integer.valueOf(i2));
            String str5 = String.format("%04X", Integer.valueOf(i3));
            String str6 = strSubstring5.substring(0, 14) + str4.substring(2, 4) + str4.substring(0, 2) + str5.substring(2, 4) + str5.substring(0, 2) + strSubstring5.substring(20, 26);
            treeNode.set("temp", (Integer.parseInt(str6.substring(10, 12), 16) - 40) + "");
            treeNodeCurdev.set("fmtmp", UtilsField.getStTempStr(treeNodeCurdev));
            treeNode.set("airclean", Base64Encoder.encode(Hex.hexToBytes(str6)));
            SendTcpStatus.onStatusBt(treeNode);
        } catch (NullPointerException | Exception unused) {
        }
    }

    public void onMessage() throws NumberFormatException {
        int i;
        IBleCmd.BtMsg btMsg = new IBleCmd.BtMsg();
        TreeNode treeNode = new TreeNode();
        CmdRequest cmdRequest = this._req;
        if (!getResponse(btMsg) || btMsg.trcd == null || btMsg.type == null) {
            return;
        }
        if (btMsg.type.equals("69")) {
            parserStatus69(btMsg);
            return;
        }
        if (btMsg.type.equals("33")) {
            this.btrand = btMsg.trsq + btMsg.msg;
            this.btmode = 3;
            UtilsField.updateBtSt();
            return;
        }
        String str = "";
        if (btMsg.type.equals("34")) {
            if (cmdRequest == null || btMsg.msg.length() < 6 || !btMsg.msg.substring(0, 4).equals("FFFF")) {
                return;
            }
            TreeNode treeNodeCurdev = UtilsField.curdev();
            if (treeNodeCurdev != null) {
                treeNodeCurdev.set("rssi_get", Integer.parseInt(btMsg.msg.substring(4, 6), 16) + "");
            }
            UtilsApp.gsIbeacon().setHostRssi(Integer.parseInt(btMsg.msg.substring(4, 6), 16));
            UtilsDialog.hideWaiting();
            this._req = null;
            return;
        }
        if (btMsg.type.equals(Constants.VIA_REPORT_TYPE_SHARE_TO_QQ) || btMsg.type.equals(Constants.VIA_REPORT_TYPE_SHARE_TO_QZONE)) {
            UtilsDialog.hideWaiting();
            String strSubstring = btMsg.msg.substring(0, 2);
            try {
                if (strSubstring.equals("00") && btMsg.msg.length() >= 14) {
                    treeNode.set("body.btpke", btMsg.msg.substring(2, 4).equals("00") ? "0" : "1");
                    treeNode.set("body.btpkerate", Integer.parseInt(btMsg.msg.substring(4, 6), 16) + "");
                    treeNode.set("body.rssi_unlock", Integer.parseInt(btMsg.msg.substring(6, 8), 16) + "");
                    treeNode.set("body.rssi_lock", Integer.parseInt(btMsg.msg.substring(8, 10), 16) + "");
                    treeNode.set("body.key_303130", Integer.parseInt(btMsg.msg.substring(10, 12), 16) + "");
                    treeNode.set("body.key_powdey", Integer.parseInt(btMsg.msg.substring(12, 14), 16) + "");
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
        if (btMsg.type.equals(Constants.VIA_REPORT_TYPE_MAKE_FRIEND)) {
            if (cmdRequest != null) {
                if (cmdRequest._hbs != null) {
                    cmdRequest._hbs.sendEmptyMessage(0);
                }
                cmdRequest._bleparm = "suc";
                treeNode.clear();
                UtilsField.setRetCode(treeNode, ErrorCode.SUCCESS);
                CmdHelper.sendMessage(cmdRequest._slot, 0, treeNode);
                MediaUtil.onCommand(cmdRequest._trcd);
                if (cmdRequest._trcd.equals("303902")) {
                    if (cmdRequest._hb != null) {
                        cmdRequest._hb.sendEmptyMessage(0);
                    } else {
                        ConnTcp.putRequest(cmdRequest);
                    }
                }
                this._req = null;
                UtilsDialog.hideWaiting();
                return;
            }
            return;
        }
        if (btMsg.type.equals(Constants.VIA_REPORT_TYPE_WPA_STATE)) {
            if (cmdRequest == null || btMsg.msg.length() < 26) {
                return;
            }
            treeNode.clear();
            treeNode.set("body.key_powdey", Integer.parseInt(btMsg.msg.substring(4, 6), 16) + "");
            treeNode.set("body.key_powoff", Integer.parseInt(btMsg.msg.substring(6, 8), 16) + "");
            treeNode.set("body.key_303000", Integer.parseInt(btMsg.msg.substring(8, 10), 16) + "");
            treeNode.set("body.key_303110", Integer.parseInt(btMsg.msg.substring(10, 12), 16) + "");
            treeNode.set("body.key_303115", Integer.parseInt(btMsg.msg.substring(12, 14), 16) + "");
            treeNode.set("body.key_303130", Integer.parseInt(btMsg.msg.substring(14, 16), 16) + "");
            treeNode.set("body.key_303131", Integer.parseInt(btMsg.msg.substring(16, 18), 16) + "");
            treeNode.set("body.key_303132", Integer.parseInt(btMsg.msg.substring(18, 20), 16) + "");
            treeNode.set("body.key_303133", Integer.parseInt(btMsg.msg.substring(20, 22), 16) + "");
            treeNode.set("body.key_303120", Integer.parseInt(btMsg.msg.substring(22, 24), 16) + "");
            treeNode.set("body.key_303125", Integer.parseInt(btMsg.msg.substring(24, 26), 16) + "");
            treeNode.set("req_rsp", "1");
            MediaUtil.onCommand(cmdRequest._trcd);
            this._req = null;
            UtilsDialog.hideWaiting();
            if (cmdRequest._h != null) {
                UtilsField.setRetCode(treeNode, ErrorCode.SUCCESS);
                Message message = new Message();
                message.what = 0;
                message.arg1 = 0;
                message.arg2 = GLMapStaticValue.MAPRENDER_CAN_STOP_AND_FULLSCREEN_RENDEROVER;
                message.obj = cmdRequest;
                cmdRequest._rsp = treeNode.toJson();
                cmdRequest._h.sendMessage(message);
                return;
            }
            return;
        }
        if (btMsg.type.equals("3F")) {
            new TreeNode();
            TreeNode treeNodeCurdev2 = UtilsField.curdev();
            if (treeNodeCurdev2 != null) {
                try {
                    treeNodeCurdev2.node("lloc").set("aircond", Base64Encoder.encode(Hex.getBytes(Hex.decodeHex(btMsg.msg.toCharArray()))));
                    UtilsField.sendUpdate(0, null);
                    return;
                } catch (Exception e) {
                    e.printStackTrace();
                    return;
                }
            }
            return;
        }
        if (btMsg.type.equals("E0")) {
            if (this._swapreq == null) {
                return;
            }
            try {
                if (btMsg.msg.substring(2, 4).equals("01")) {
                    this._cmdrsp.put(btMsg.msg.substring(2, 4), btMsg.msg.substring(10, (Integer.parseInt(btMsg.msg.substring(4, 6), 16) * 2) + 6));
                    i = 2;
                } else {
                    i = 2;
                    this._cmdrsp.put(btMsg.msg.substring(2, 4), btMsg.msg.substring(6, (Integer.parseInt(btMsg.msg.substring(4, 6), 16) * 2) + 6));
                }
                if (this._cmdrsp.size() == Integer.parseInt(btMsg.msg.substring(0, i), 16)) {
                    Iterator<String> it = this._cmdrsp.keySet().iterator();
                    while (it.hasNext()) {
                        str = str + this._cmdrsp.get(it.next());
                    }
                    if (this._swapreq._trcd.equals("303420")) {
                        this._swapreq._keys.get(b.d);
                        treeNode.clear();
                        if (str.length() >= 38) {
                            treeNode.set("body.addr", str.substring(2, 6));
                            treeNode.set("body.value", str.substring(6));
                        } else {
                            ToastUtil.makeText("无效数据长度", 17);
                        }
                        if (this._swapreq._h != null) {
                            UtilsField.setRetCode(treeNode, ErrorCode.SUCCESS);
                            Message message2 = new Message();
                            message2.what = 0;
                            message2.arg1 = 0;
                            message2.arg2 = GLMapStaticValue.MAPRENDER_CAN_STOP_AND_FULLSCREEN_RENDEROVER;
                            message2.obj = this._swapreq;
                            this._swapreq._rsp = treeNode.toJson();
                            this._swapreq._h.sendMessage(message2);
                            this._swapreq = null;
                            this._cmds.clear();
                            this._cmdrsp.clear();
                            return;
                        }
                        UtilsField.setRetCode(treeNode, ErrorCode.EX_BT_FAILE);
                        Message message3 = new Message();
                        message3.what = 0;
                        message3.obj = treeNode.toJson();
                        this._swapreq._hb.sendMessage(message3);
                        this._swapreq = null;
                        this._cmds.clear();
                        this._cmdrsp.clear();
                        return;
                    }
                    if (this._swapreq._trcd.equals("303402")) {
                        if (str.length() >= 6 && str.substring(0, 2).equals("76")) {
                            treeNode.set("body.firmware", Hex.hexStringToString(str.substring(2)).toString());
                        } else {
                            ToastUtil.makeText("invalid ", 17);
                        }
                        if (this._swapreq._h != null) {
                            UtilsField.setRetCode(treeNode, ErrorCode.SUCCESS);
                            Message message4 = new Message();
                            message4.what = 0;
                            message4.arg1 = 0;
                            message4.obj = this._swapreq;
                            this._swapreq._rsp = treeNode.toJson();
                            this._swapreq._h.sendMessage(message4);
                            this._swapreq = null;
                            this._cmds.clear();
                            this._cmdrsp.clear();
                            return;
                        }
                        UtilsField.setRetCode(treeNode, ErrorCode.EX_BT_FAILE);
                        Message message5 = new Message();
                        message5.what = 0;
                        message5.obj = treeNode.toJson();
                        this._swapreq._hb.sendMessage(message5);
                        this._swapreq = null;
                        this._cmds.clear();
                        this._cmdrsp.clear();
                        return;
                    }
                    return;
                }
                return;
            } catch (Exception e2) {
                e2.printStackTrace();
                return;
            }
        }
        if (btMsg.type.equals("39")) {
            if (cmdRequest != null) {
                if (cmdRequest._trcd.equals("303117")) {
                    BLESend._tmunlock = System.currentTimeMillis();
                    this.pkecmd = "";
                    ActionBleSync.addResponse("303117");
                } else if (cmdRequest._trcd.equals("303112")) {
                    BLESend._tmlock = System.currentTimeMillis();
                    this.pkecmd = "";
                    ActionBleSync.addResponse("303112");
                } else if (cmdRequest._trcd.equals("303119")) {
                    this.pkecmd = "";
                    ActionBleSync.addResponse("303119");
                }
                this._req = null;
                return;
            }
            if (this.pkecmd.equals("303117")) {
                BLESend._tmunlock = System.currentTimeMillis();
                this.pkecmd = "";
                ActionBleSync.addResponse("303117");
                return;
            } else if (this.pkecmd.equals("303112")) {
                BLESend._tmlock = System.currentTimeMillis();
                this.pkecmd = "";
                ActionBleSync.addResponse("303112");
                return;
            } else {
                if (this.pkecmd.equals("303119")) {
                    this.pkecmd = "";
                    ActionBleSync.addResponse("303119");
                    return;
                }
                return;
            }
        }
        if (btMsg.type.equals("3A")) {
            if (cmdRequest != null) {
                if (cmdRequest._seq == null && btMsg.trcd.equals(Constants.VIA_REPORT_TYPE_SET_AVATAR)) {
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
                    return;
                }
                if (cmdRequest._seq.equals(btMsg.trsq)) {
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
                    return;
                }
                return;
            }
            return;
        }
        if (btMsg.type.equals("3C")) {
            if (cmdRequest == null || !cmdRequest._seq.equals(btMsg.trsq)) {
                return;
            }
            if (cmdRequest._hbs != null) {
                cmdRequest._hbs.sendEmptyMessage(0);
            }
            cmdRequest._bleparm = "suc";
            treeNode.clear();
            String strSubstring2 = btMsg.msg.substring(2, 4);
            String strSubstring3 = btMsg.msg.substring(4, 6);
            treeNode.set("sys_head.code", cmdRequest._trcd);
            if (strSubstring2.equals("01")) {
                if (strSubstring3.equals("FF")) {
                    treeNode.set("body.idx", strSubstring3);
                    UtilsField.setRetCode(treeNode, ErrorCode.SE_NFC_LEARN_FAILED);
                    CmdHelper.sendMessage(cmdRequest._slot, 0, treeNode);
                    MediaUtil.onCommand(cmdRequest._trcd);
                } else {
                    treeNode.set("body.idx", strSubstring3);
                    UtilsField.setRetCode(treeNode, ErrorCode.SUCCESS);
                    CmdHelper.sendMessage(cmdRequest._slot, 0, treeNode);
                    MediaUtil.onCommand(cmdRequest._trcd);
                }
                ControllerHelper.onNotify(treeNode, treeNode);
            } else if (strSubstring2.equals("FF")) {
                UtilsField.setRetCode(treeNode, ErrorCode.SE_NFC_LUARN_TIMEOUT);
                CmdHelper.sendMessage(cmdRequest._slot, 0, treeNode);
                MediaUtil.onCommand(cmdRequest._trcd);
                ControllerHelper.onNotify(treeNode, treeNode);
            } else if (strSubstring2.equals("02")) {
                treeNode.set("body.idx", strSubstring3);
                UtilsField.setRetCode(treeNode, ErrorCode.SUCCESS);
                CmdHelper.sendMessage(cmdRequest._slot, 0, treeNode);
                MediaUtil.onCommand(cmdRequest._trcd);
                ControllerHelper.onNotify(treeNode, treeNode);
            } else if (strSubstring2.equals("F2")) {
                treeNode.set("body.idx", strSubstring3);
                UtilsField.setRetCode(treeNode, ErrorCode.SE_NFC_DELETE_FAILED);
                CmdHelper.sendMessage(cmdRequest._slot, 0, treeNode);
                MediaUtil.onCommand(cmdRequest._trcd);
                ControllerHelper.onNotify(treeNode, treeNode);
            } else if (strSubstring2.equals("04")) {
                treeNode.set("body.st", strSubstring3);
                UtilsField.setRetCode(treeNode, ErrorCode.SE_NFC_DELETE_FAILED);
                CmdHelper.sendMessage(cmdRequest._slot, 0, treeNode);
                MediaUtil.onCommand(cmdRequest._trcd);
                ControllerHelper.onNotify(treeNode, treeNode);
            }
            this._req = null;
            UtilsDialog.hideWaiting();
            return;
        }
        if (btMsg.type.equals("3B")) {
            if (cmdRequest == null || !cmdRequest._bleparm.contains("3032")) {
                return;
            }
            if (cmdRequest._hbs != null) {
                cmdRequest._hbs.sendEmptyMessage(0);
            }
            cmdRequest._bleparm = "suc";
            treeNode.clear();
            UtilsField.setRetCode(treeNode, ErrorCode.SUCCESS);
            CmdHelper.sendMessage(cmdRequest._slot, 0, treeNode);
            UtilsDialog.hideWaiting();
            this._req = null;
            return;
        }
        if (cmdRequest != null) {
            if (cmdRequest._seq == null && btMsg.trcd.equals(Constants.VIA_REPORT_TYPE_SET_AVATAR)) {
                if (cmdRequest._hbs != null) {
                    cmdRequest._hbs.sendEmptyMessage(0);
                }
                cmdRequest._bleparm = "suc";
                treeNode.clear();
                UtilsField.setRetCode(treeNode, ErrorCode.SUCCESS);
                CmdHelper.sendMessage(cmdRequest._slot, 0, treeNode);
                this._req = null;
                UtilsDialog.hideWaiting();
                return;
            }
            if (cmdRequest._seq.equals(btMsg.trsq)) {
                if (cmdRequest._hbs != null) {
                    cmdRequest._hbs.sendEmptyMessage(0);
                }
                cmdRequest._bleparm = "suc";
                treeNode.clear();
                UtilsField.setRetCode(treeNode, ErrorCode.SUCCESS);
                CmdHelper.sendMessage(cmdRequest._slot, 0, treeNode);
                this._req = null;
                UtilsDialog.hideWaiting();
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
        if (str.length() < 6) {
            return false;
        }
        if (str.substring(0, 8).equals("FF050200")) {
            this.btmode = 2;
            return false;
        }
        if (!chkRsp(str)) {
            return false;
        }
        try {
            btMsg.pack = str;
            if (this.btencode) {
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
                    SpUtil.getInstance().setBtKey(this.btrand);
                    str = str.substring(0, 6) + BleHelper.decrypt(strSubstring3) + str.substring(str.length() - 2);
                }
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
        CmdRequest cmdRequest = this._req;
        this._validseq++;
        this._stimer = System.currentTimeMillis();
        if (BluetoothControl.isConnected()) {
            if ((this.btmode < 3 || this.btrand.length() != 32) && this._validseq % 4 == 0) {
                sendValid();
            }
            if (this._validseq % 2 == 0) {
                BluetoothControl.onReadRemoteRssi();
            }
        }
        if (this._stimer - BluetoothControl.tmsend > 8000) {
            sendDis();
        }
        try {
            CmdRequest cmdRequest2 = this._swapreq;
            if (cmdRequest2 != null && this._stimer - cmdRequest2._expire > 0) {
                Message message = new Message();
                message.what = 0;
                message.arg1 = 0;
                message.arg2 = -999;
                message.obj = this._swapreq;
                this._swapreq._h.sendMessage(message);
                this._swapreq = null;
                this._cmds.clear();
                this._cmdrsp.clear();
            }
            if (cmdRequest != null) {
                if (cmdRequest._trcd == null || !(cmdRequest._trcd.equals("303119") || cmdRequest._trcd.equals("303112") || cmdRequest._trcd.equals("303117"))) {
                    long j = this._stimer;
                    if (j > this._thtime) {
                        if (cmdRequest._hb != null) {
                            cmdRequest._hb.sendEmptyMessage(0);
                        }
                        this._req = null;
                    } else if (j > cmdRequest._expire - 3) {
                        UtilsDialog.hideWaiting();
                        UtilsMsg.response(cmdRequest._slot, cmdRequest._mode, ErrorCode.EX_BT_READ_TIMEOUT);
                        this._req = null;
                    }
                } else if (this._stimer - cmdRequest._tmsend > 2000) {
                    BluetoothControl.sendCfg(cmdRequest._blecmd);
                    this._req = null;
                } else if (this._stimer - cmdRequest._tmsend > 1000 && cmdRequest._ret != 11) {
                    cmdRequest._ret = 11;
                    BluetoothControl.sendCfg(cmdRequest._blecmd);
                }
            }
        } catch (Exception unused) {
            UtilsDialog.hideWaiting();
        }
    }

    private void sendDis() {
        if (this.btmode == 3) {
            BluetoothControl.sendCfg(cmdTimer());
        }
    }

    public String getCmd(String str, String str2, boolean z) throws BadPaddingException, NoSuchPaddingException, IllegalBlockSizeException, NoSuchAlgorithmException, InvalidKeyException {
        String str3;
        String str4;
        String strBtkey;
        UtilsField.btkey(null);
        int i = this.gsSequence + 1;
        this.gsSequence = i;
        if (i > 255) {
            this.gsSequence = 0;
        }
        String strSubstring = (str2 + "0000000000000000000000000000").substring(0, 30);
        CmdRequest cmdRequest = this._req;
        if (cmdRequest != null && cmdRequest._seq.isEmpty()) {
            this._req._seq = String.format("%02X", Integer.valueOf(this.gsSequence));
        }
        if (z) {
            str3 = this.btmode < 3 ? String.format("FF11%s%02X%s", str, Integer.valueOf(this.gsSequence), strSubstring) : String.format("FF12%s%02X%s", str, Integer.valueOf(this.gsSequence), strSubstring);
        } else {
            str3 = String.format("FF00%s%02X%s", str, Integer.valueOf(this.gsSequence), strSubstring);
        }
        LogManager.i("Send", str3, new Object[0]);
        int i2 = 0;
        for (char c : Hex.hex2char(str3)) {
            i2 += c;
        }
        int i3 = i2 % 256;
        if (z) {
            String str5 = String.format("%02X%s", Integer.valueOf(this.gsSequence), strSubstring);
            if (this.btmode < 3) {
                strBtkey = UtilsField.btkey(null);
            } else {
                strBtkey = this.btrand;
            }
            SpUtil.getInstance().setBtKey(strBtkey);
            String strBleenc = BleHelper.bleenc(str5);
            if (this.btmode < 3) {
                str4 = String.format("FF11%s%s", str, strBleenc);
            } else {
                str4 = String.format("FF12%s%s", str, strBleenc);
            }
        } else {
            str4 = String.format("FF00%s%02X%s", str, Integer.valueOf(this.gsSequence), strSubstring);
        }
        return String.format("%s%02X", str4, Integer.valueOf(i3));
    }

    public String cmdTimer() {
        return getCmd("34", String.format("%02X", Integer.valueOf(UtilsApp.gsIbeacon().getDis())), false);
    }

    public String cmdValid() {
        this._paswd = "303030303030";
        return getCmd("33", "303030303030", this.btencode);
    }

    public String cmdBeacon(String str) {
        return getCmd("39", str, this.btencode);
    }

    public String cmdMake(String str) {
        String str2 = ("AA55" + String.format("%02X", Integer.valueOf((str.length() / 2) + 2))) + str;
        char[] cArrHex2char = Hex.hex2char(str2);
        int length = cArrHex2char.length;
        int i = 0;
        for (int i2 = 2; i2 < length; i2++) {
            i += cArrHex2char[i2];
        }
        return getCmd("35", str2 + String.format("%02X", Integer.valueOf(i % 256)), this.btencode);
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
                    return getCmd("3A", str + str3, this.btencode);
                }
            } else if (treeNodeCurdev != null) {
                String str5 = DataHelper.getcfg("config.devcfg.303413");
                try {
                    str4 = String.format("%02X", Integer.valueOf(Integer.parseInt(str5)));
                } catch (Exception unused2) {
                    str2 = str5;
                    str3 = str2;
                    return getCmd("3A", str + str3, this.btencode);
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
        return getCmd("3A", str + str3, this.btencode);
    }

    public String cmdLock(String str) {
        return getCmd("3A", str, this.btencode);
    }

    public String cmdStop(String str) {
        return getCmd("3A", str, this.btencode);
    }

    public String cmdPainc() {
        return getCmd("3A", "00000100", this.btencode);
    }

    public String cmdAirclean(String str) {
        return getCmd("3B", "82" + str, this.btencode);
    }

    @Override // com.hyll.ble.IBleCmd
    public boolean isValid() {
        return this.btmode == 3;
    }

    public boolean isConnect() {
        return this.btmode != 0;
    }

    @Override // com.hyll.ble.IBleCmd
    public String getValid() {
        return cmdValid();
    }

    @Override // com.hyll.ble.IBleCmd
    public String getCmd(String str, TreeNode treeNode) throws CameraAccessException {
        long jCurrentTimeMillis = System.currentTimeMillis() / 1000;
        this._lscode = "";
        if (str.equals("303130")) {
            return cmdLock("08000000");
        }
        if (str.equals("303131")) {
            return cmdLock("00080000");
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
            return cmdPainc();
        }
        if (str.equals("303103")) {
            return cmdLock("00004000");
        }
        if (str.equals("303110")) {
            if (treeNode.get(UnLockController.MODE).equals("1")) {
                return cmdLock("00800000");
            }
            return cmdLock("00010000");
        }
        if (str.equals("303111")) {
            return cmdLock("00050000");
        }
        if (str.equals("303115")) {
            if (treeNode.get(UnLockController.MODE).equals("1")) {
                return cmdLock("80000000");
            }
            return cmdLock("01000000");
        }
        if (str.equals("303116")) {
            return cmdLock("05000000");
        }
        if (str.equals("303119")) {
            UtilsLight.send(cmdLock("05000000"), 100);
            this._req = null;
            return "-";
        }
        if (str.equals("303132")) {
            return cmdLock("00040000");
        }
        if (str.equals("303133")) {
            return cmdLock("04000000");
        }
        if (str.equals("303432")) {
            this._req._bleparm = "303432";
            return getCmd("3E", "02" + treeNode.get("data0") + treeNode.get("data1"), this.btencode);
        }
        if (str.equals("303433")) {
            this._req._bleparm = "303433";
            return getCmd("3E", "01", this.btencode);
        }
        if (str.equals("303112") || str.equals("303113")) {
            this._blelockcmd = cmdBeacon("00010000");
            this.pkecmd = "303112";
            return this._blelockcmd;
        }
        if (str.equals("303117") || str.equals("303118")) {
            this._bleunlockcmd = cmdBeacon("01000000");
            this.pkecmd = "303117";
            return this._bleunlockcmd;
        }
        if (str.equals("303119")) {
            this._bleshakecmd = cmdBeacon("80000000");
            this.pkecmd = "303119";
            return this._bleshakecmd;
        }
        if (str.equals("303167")) {
            this._req._bleparm = "303167";
            return getCmd("3C", "9301" + String.format("%02X", Integer.valueOf(treeNode.getInt("idx"))), this.btencode);
        }
        if (str.equals("303168")) {
            this._req._bleparm = "303168";
            return getCmd("3C", "9302" + String.format("%02X", Integer.valueOf(treeNode.getInt("idx"))), this.btencode);
        }
        if (str.equals("303210")) {
            this._req._bleparm = "303210";
            return cmdAirclean("01" + String.format("%04X", Integer.valueOf(treeNode.getInt("delay"))) + "00000000" + DateTime.format(jCurrentTimeMillis, "ymdhis", 0));
        }
        if (str.equals("303211")) {
            this._req._bleparm = "303211";
            return cmdAirclean("09000000000000" + DateTime.format(jCurrentTimeMillis, "ymdhis", 0));
        }
        if (str.equals("303212")) {
            this._req._bleparm = "303212";
            return cmdAirclean("02000000000000" + DateTime.format(jCurrentTimeMillis, "ymdhis", 0));
        }
        if (str.equals("303213")) {
            this._req._bleparm = "303213";
            return cmdAirclean("0A000000000000" + DateTime.format(jCurrentTimeMillis, "ymdhis", 0));
        }
        if (str.equals("303214")) {
            this._req._bleparm = "303214";
            return cmdAirclean("03000000000000" + DateTime.format(jCurrentTimeMillis, "ymdhis", 0));
        }
        if (str.equals("303215")) {
            this._req._bleparm = "303215";
            return cmdAirclean("0B000000000000" + DateTime.format(jCurrentTimeMillis, "ymdhis", 0));
        }
        if (str.equals("303220")) {
            this._req._bleparm = "303220";
            return cmdAirclean("010F0100000000" + DateTime.format(jCurrentTimeMillis, "ymdhis", 0));
        }
        if (str.equals("303222")) {
            this._req._bleparm = "303222";
            return cmdAirclean("04000000000000" + DateTime.format(jCurrentTimeMillis, "ymdhis", 0));
        }
        if (str.equals("303223")) {
            this._req._bleparm = "303223";
            String str2 = treeNode.get(UnLockController.MODE);
            if (str2.equals("09")) {
                return cmdAirclean("08000000000000" + DateTime.format(jCurrentTimeMillis, "ymdhis", 0));
            }
            if (str2.equals("08")) {
                return cmdAirclean("07000000000000" + DateTime.format(jCurrentTimeMillis, "ymdhis", 0));
            }
            if (str2.equals("07")) {
                return cmdAirclean("06000000000000" + DateTime.format(jCurrentTimeMillis, "ymdhis", 0));
            }
            return cmdAirclean("05000000000000" + DateTime.format(jCurrentTimeMillis, "ymdhis", 0));
        }
        if (str.equals("303337")) {
            if (treeNode.get("operator").equals("1")) {
                return getCmd(Constants.VIA_REPORT_TYPE_MAKE_FRIEND, Constants.DEFAULT_UIN + String.format("%02X%02X%02X%02X%02X%02X%02X%02X%02X%02X%02X", Integer.valueOf(treeNode.getInt("key_powdey")), Integer.valueOf(treeNode.getInt("key_powoff")), Integer.valueOf(treeNode.getInt("key_303000")), Integer.valueOf(treeNode.getInt("key_303110")), Integer.valueOf(treeNode.getInt("key_303115")), Integer.valueOf(treeNode.getInt("key_303130")), Integer.valueOf(treeNode.getInt("key_303131")), Integer.valueOf(treeNode.getInt("key_303132")), Integer.valueOf(treeNode.getInt("key_303133")), Integer.valueOf(treeNode.getInt("key_303120")), Integer.valueOf(treeNode.getInt("key_303125"))), false);
            }
            return getCmd(Constants.VIA_REPORT_TYPE_WPA_STATE, Constants.DEFAULT_UIN, false);
        }
        if (str.equals("303399")) {
            this._req._bleparm = "303399";
            return "";
        }
        if (str.equals("303221")) {
            this._req._bleparm = "303221";
            return cmdAirclean("100000" + String.format("%04X%04X", Integer.valueOf(treeNode.getInt("upload1")), Integer.valueOf(treeNode.getInt("upload2"))) + DateTime.format(jCurrentTimeMillis, "ymdhis", 0));
        }
        if (str.equals("303457")) {
            try {
                return getCmd("3F", "010000", this.btencode);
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
            return str.equals("303902") ? getCmd(Constants.VIA_REPORT_TYPE_MAKE_FRIEND, Constants.DEFAULT_UIN + String.format("%02X%02X%02X%02X%02X%02X%02X%02X%02X%02X%02X", Integer.valueOf(treeNode.getInt("key_powdey")), Integer.valueOf(treeNode.getInt("key_powoff")), Integer.valueOf(treeNode.getInt("key_303000")), Integer.valueOf(treeNode.getInt("key_303110")), Integer.valueOf(treeNode.getInt("key_303115")), Integer.valueOf(treeNode.getInt("key_303130")), Integer.valueOf(treeNode.getInt("key_303131")), Integer.valueOf(treeNode.getInt("key_303132")), Integer.valueOf(treeNode.getInt("key_303133")), Integer.valueOf(treeNode.getInt("key_303120")), Integer.valueOf(treeNode.getInt("key_303125"))), false) : "";
        }
        if (treeNode.get("operator").equals("1")) {
            return getCmd(Constants.VIA_REPORT_TYPE_SHARE_TO_QZONE, String.format("%02X%02X%02X%02X%02X%02X", Integer.valueOf(treeNode.getInt("btpke")), Integer.valueOf(treeNode.getInt("btpkerate")), Integer.valueOf(treeNode.getInt("rssi_unlock")), Integer.valueOf(treeNode.getInt("rssi_lock")), Integer.valueOf(treeNode.getInt("key_303130")), Integer.valueOf(treeNode.getInt("key_powdey"))), false);
        }
        return getCmd(Constants.VIA_REPORT_TYPE_SHARE_TO_QQ, "00", false);
    }

    @Override // com.hyll.ble.IBleCmd
    public int sendBleLockSet() {
        if (!UtilsField.isBlePke() || BLESend._unlocked <= BLESend._locked || BLESend._timeunlock <= 0 || System.currentTimeMillis() - BLESend._timeunlock <= 4000) {
            return -1;
        }
        BLESend._locked = BLESend._unlocked;
        long jCurrentTimeMillis = System.currentTimeMillis();
        BLESend._timelock = jCurrentTimeMillis;
        BLESend._tmlock = jCurrentTimeMillis;
        return 0;
    }

    @Override // com.hyll.ble.IBleCmd
    public int sendBleLock() {
        if (!UtilsField.isBlePke() || !isValid() || ((BLESend._unlocked != BLESend._locked || BLESend._tmlock != 0) && BLESend._unlocked <= BLESend._locked)) {
            return -1;
        }
        if ((BLESend._unlocked > BLESend._locked || (BLESend._tmlock == 0 && System.currentTimeMillis() - BLESend._timelock >= 900)) && BLESend._timeunlock > 0 && System.currentTimeMillis() - BLESend._timeunlock > 4000) {
            CmdRequest cmdRequest = new CmdRequest();
            cmdRequest._keys = new TreeNode();
            cmdRequest._ip = "";
            cmdRequest._domain = "";
            cmdRequest._domain2 = "";
            cmdRequest._domain3 = "";
            cmdRequest._port = Server.getPortCmd();
            cmdRequest._timeout = Server.getTimeout();
            cmdRequest._expire = System.currentTimeMillis() + cmdRequest._timeout;
            cmdRequest._slot = -1;
            cmdRequest._mode = 1;
            cmdRequest._trcd = "303112";
            sendCmd(cmdRequest);
            BLESend._locked = BLESend._unlocked;
            BLESend._tmlock = 0L;
            BLESend._timelock = System.currentTimeMillis();
            return 0;
        }
        return -1;
    }

    @Override // com.hyll.ble.IBleCmd
    public int sendBleUnlock() {
        if (!UtilsField.isBlePke() || !isValid()) {
            return -1;
        }
        if (BLESend._unlocked != BLESend._locked) {
            if (BLESend._tmunlock != 0 || System.currentTimeMillis() - BLESend._timeunlock < 2200) {
                return -1;
            }
            if (System.currentTimeMillis() - BLESend._timeunlock > 4000) {
                BLESend._tmunlock = System.currentTimeMillis();
                return -1;
            }
        } else if (BLESend._unlocked > 0) {
            return -1;
        }
        CmdRequest cmdRequest = new CmdRequest();
        cmdRequest._keys = new TreeNode();
        cmdRequest._ip = "";
        cmdRequest._domain = "";
        cmdRequest._domain2 = "";
        cmdRequest._domain3 = "";
        cmdRequest._port = Server.getPortCmd();
        cmdRequest._timeout = Server.getTimeout();
        cmdRequest._expire = System.currentTimeMillis() + cmdRequest._timeout;
        cmdRequest._slot = -1;
        cmdRequest._mode = 1;
        cmdRequest._trcd = "303117";
        sendCmd(cmdRequest);
        BLESend._unlocked = BLESend._locked + 1;
        BLESend._tmunlock = 0L;
        BLESend._timeunlock = System.currentTimeMillis();
        return 0;
    }
}
