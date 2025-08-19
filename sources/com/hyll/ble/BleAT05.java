package com.hyll.ble;

import android.os.Handler;
import android.os.Looper;
import android.os.Message;
import com.hyll.Cmd.ActionBleSync;
import com.hyll.Cmd.CmdHelper;
import com.hyll.Cmd.CmdRequest;
import com.hyll.Data.DataHelper;
import com.hyll.Utils.ErrorCode;
import com.hyll.Utils.Hex;
import com.hyll.Utils.MediaUtil;
import com.hyll.Utils.MyApplication;
import com.hyll.Utils.Server;
import com.hyll.Utils.SpUtil;
import com.hyll.Utils.TreeNode;
import com.hyll.Utils.UtilsApp;
import com.hyll.Utils.UtilsBt;
import com.hyll.Utils.UtilsField;
import com.hyll.ble.IBleCmd;
import com.hyll.export.UtilsDialog;
import java.security.InvalidKeyException;
import java.security.NoSuchAlgorithmException;
import java.util.Timer;
import javax.crypto.BadPaddingException;
import javax.crypto.IllegalBlockSizeException;
import javax.crypto.NoSuchPaddingException;
import org.altbeacon.beacon.service.RangedBeacon;

/* loaded from: classes2.dex */
public class BleAT05 extends BleAT {
    private long _stimer;
    private Timer _timer;
    private String _lastst = "";
    private int _setinit = 0;
    private int _setsend = 0;
    private int _validseq = 0;
    String lscmd = "";

    @Override // com.hyll.ble.BleAT, com.hyll.ble.IBleCmd
    public int bleLock() {
        return 0;
    }

    @Override // com.hyll.ble.BleAT, com.hyll.ble.IBleCmd
    public int bleUnLock() {
        return 0;
    }

    @Override // com.hyll.ble.BleAT
    public boolean chkRsp(String str) {
        return true;
    }

    @Override // com.hyll.ble.BleAT, com.hyll.ble.IBleCmd
    public void sendCmd(CmdRequest cmdRequest) {
        checkThread();
        if (this.btmode != 7 || !BluetoothControl.isConnected()) {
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
        cmdRequest._seq = "";
        ActionBleSync.addCtrl(cmdRequest);
        this._req = cmdRequest;
        String cmd = getCmd(cmdRequest._trcd, cmdRequest._keys);
        this._stime = System.currentTimeMillis();
        this._thtime = this._stime + RangedBeacon.DEFAULT_MAX_TRACKING_AGE;
        if (cmd.isEmpty()) {
            return;
        }
        BluetoothControl.sendCfg(cmd);
    }

    @Override // com.hyll.ble.BleAT
    public boolean onDataRecvice(String str) {
        CmdRequest cmdRequest = this._req;
        if (str.equals("2B4F4B") && cmdRequest != null) {
            TreeNode treeNode = new TreeNode();
            cmdRequest._bleparm = "suc";
            treeNode.clear();
            UtilsField.setRetCode(treeNode, ErrorCode.SUCCESS);
            CmdHelper.sendMessage(cmdRequest._slot, 0, treeNode);
            MediaUtil.onCommand(cmdRequest._trcd);
            this._req = null;
            UtilsDialog.hideWaiting();
            return true;
        }
        this.buf += str;
        while (this.buf.length() >= 4) {
            if (this.buf.contains("E7A1")) {
                this.mlen = 18;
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
        new TreeNode();
        Hex.hex2char(btMsg.msg);
        if (treeNodeCurdev != null) {
            btMsg.msg.length();
        }
    }

    @Override // com.hyll.ble.BleAT
    public void onMessage() {
        IBleCmd.BtMsg btMsg = new IBleCmd.BtMsg();
        TreeNode treeNode = new TreeNode();
        CmdRequest cmdRequest = this._req;
        if (!getResponse(btMsg) || btMsg.trcd == null || btMsg.type == null) {
            return;
        }
        if (btMsg.type.equals("A1")) {
            if (btMsg.msg.length() == 14) {
                this._lastst = btMsg.msg;
            }
            if (cmdRequest != null) {
                String str = cmdRequest._trcd;
                if (cmdRequest._hbs != null) {
                    cmdRequest._hbs.sendEmptyMessage(0);
                }
                if (str.equals("303110") && btMsg.msg.substring(6, 8).equals("00")) {
                    cmdRequest._bleparm = "suc";
                    treeNode.clear();
                    UtilsField.setRetCode(treeNode, ErrorCode.SUCCESS);
                    CmdHelper.sendMessage(cmdRequest._slot, 0, treeNode);
                    MediaUtil.onCommand(cmdRequest._trcd);
                    this._req = null;
                    UtilsDialog.hideWaiting();
                    return;
                }
                if (str.equals("303115") && btMsg.msg.substring(8, 10).equals("00")) {
                    cmdRequest._bleparm = "suc";
                    treeNode.clear();
                    UtilsField.setRetCode(treeNode, ErrorCode.SUCCESS);
                    CmdHelper.sendMessage(cmdRequest._slot, 0, treeNode);
                    MediaUtil.onCommand(cmdRequest._trcd);
                    this._req = null;
                    return;
                }
                if (str.equals("303130") && btMsg.msg.substring(2, 4).equals("00")) {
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
        if (btMsg.type.equals("33")) {
            if (btMsg.msg.substring(0, 2).equals("01")) {
                UtilsBt.setPaswd("");
                this._paswd = "";
                this.btmode = 2;
            } else {
                btrand = btMsg.trsq + btMsg.msg;
                this.btmode = 7;
                UtilsField.updateBtSt();
                this._recheck = 0;
            }
        }
    }

    @Override // com.hyll.ble.BleAT, com.hyll.ble.IBleCmd
    public boolean getResponse(IBleCmd.BtMsg btMsg) {
        if (this.buf.length() < this.mlen) {
            return false;
        }
        String strSubstring = this.buf.substring(0, this.mlen);
        this.buf = this.buf.substring(this.mlen);
        this.mlen = 0;
        return parseMsg(strSubstring, btMsg);
    }

    @Override // com.hyll.ble.BleAT
    public boolean parseMsg(String str, IBleCmd.BtMsg btMsg) {
        if (str.length() < 4 || !chkRsp(str)) {
            return false;
        }
        try {
            btMsg.pack = str;
            btMsg.type = str.substring(2, 4);
            btMsg.trsq = str.substring(0, 2);
            btMsg.trcd = btMsg.type;
            btMsg.msg = str.substring(4);
            return true;
        } catch (NumberFormatException e) {
            e.printStackTrace();
            return true;
        } catch (StringIndexOutOfBoundsException e2) {
            e2.printStackTrace();
            return true;
        }
    }

    @Override // com.hyll.ble.BleAT, com.hyll.ble.IBleCmd
    public void clear() {
        Timer timer = this._timer;
        if (timer != null) {
            timer.cancel();
            this._timer = null;
        }
    }

    public void initSend() {
        int i = this._setinit;
        switch (i) {
            case 0:
                BluetoothControl.sendCtrl("EECB00500101F901FFFF");
                this._setinit++;
                break;
            case 1:
                BluetoothControl.sendCtrl("EECC00500101F900FFFF");
                this._setinit++;
                break;
            case 2:
                int i2 = DataHelper.getcfgInt("config.devcfg.key_303115", 0);
                if (i2 < 1) {
                    i2 = 1;
                }
                BluetoothControl.sendCtrl(String.format("EECA00050101F901%04X", Integer.valueOf(i2 + 30)));
                this._setinit++;
                break;
            case 3:
                int i3 = DataHelper.getcfgInt("config.devcfg.key_303115", 0);
                if (i3 < 1) {
                    i3 = 1;
                }
                BluetoothControl.sendCtrl(String.format("EECA000A0201FB01%04X", Integer.valueOf(i3)));
                this._setinit++;
                break;
            case 4:
                this._setinit = i + 1;
                break;
            case 5:
                int i4 = DataHelper.getcfgInt("config.devcfg.key_303110", 0);
                if (i4 < 1) {
                    i4 = 1;
                }
                BluetoothControl.sendCtrl(String.format("EEC9001E0101F901%04X", Integer.valueOf(i4 + 30)));
                this._setinit++;
                break;
            case 6:
                int i5 = DataHelper.getcfgInt("config.devcfg.key_303110", 0);
                if (i5 < 1) {
                    i5 = 1;
                }
                BluetoothControl.sendCtrl(String.format("EEC900230201F801%04X", Integer.valueOf(i5)));
                this._setinit++;
                break;
            case 7:
                this._setinit = i + 1;
                break;
            default:
                UtilsBt.setString(UtilsField.tid() + "_init", "1");
                this._setsend = 0;
                break;
        }
    }

    @Override // com.hyll.ble.BleAT, com.hyll.ble.IBleCmd
    public void checkThread() {
        runThread();
    }

    /* JADX WARN: Unsupported multi-entry loop pattern (BACK_EDGE: B:30:0x007f -> B:32:0x0085). Please report as a decompilation issue!!! */
    private void runThread() {
        if (BluetoothControl.isConnected()) {
            this._validseq++;
            this._stimer = System.currentTimeMillis();
            if (this.btmode < 7 && this._validseq % 4 == 0) {
                sendValid();
            }
            if (this.btmode == 7) {
                if (this._validseq % 2 == 0) {
                    BluetoothControl.onReadRemoteRssi();
                }
                if (this._setsend > 0 || !UtilsBt.getString(UtilsField.tid() + "_init").equals("1")) {
                    initSend();
                }
                try {
                    if (this._req != null && (this._stimer > this._thtime || this._stimer > this._req._expire - 3)) {
                        UtilsDialog.hideWaiting();
                        this._req = null;
                    }
                } catch (Exception e) {
                    UtilsDialog.hideWaiting();
                    e.printStackTrace();
                }
            }
        }
    }

    public String getCmd(String str, String str2, boolean z) throws BadPaddingException, NoSuchPaddingException, IllegalBlockSizeException, NoSuchAlgorithmException, InvalidKeyException {
        String str3;
        String str4;
        String mask;
        UtilsField.btkey(null);
        gsSequence++;
        if (gsSequence > 255) {
            gsSequence = 0;
        }
        String strSubstring = (str2 + "0000000000000000000000000000").substring(0, 30);
        if (this._req != null && this._req._seq.isEmpty()) {
            this._req._seq = String.format("%02X", Integer.valueOf(gsSequence));
        }
        if (z) {
            str3 = this.btmode < 7 ? String.format("FF11%s%02X%s", str, Integer.valueOf(gsSequence), strSubstring) : String.format("FF12%s%02X%s", str, Integer.valueOf(gsSequence), strSubstring);
        } else {
            str3 = String.format("FF00%s%02X%s", str, Integer.valueOf(gsSequence), strSubstring);
        }
        int i = 0;
        for (char c : Hex.hex2char(str3)) {
            i += c;
        }
        int i2 = i % 256;
        if (z) {
            String str5 = String.format("%02X%s", Integer.valueOf(gsSequence), strSubstring);
            if (this.btmode < 7) {
                mask = BluetoothControl.getMask();
            } else {
                mask = btrand;
            }
            SpUtil.getInstance().setBtKey(mask);
            String strBleenc = BleHelper.bleenc(str5);
            if (this.btmode < 7) {
                str4 = String.format("FF11%s%s", str, strBleenc);
            } else {
                str4 = String.format("FF12%s%s", str, strBleenc);
            }
        } else {
            str4 = String.format("FF00%s%02X%s", str, Integer.valueOf(gsSequence), strSubstring);
        }
        return String.format("%s%02X", str4, Integer.valueOf(i2));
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

    @Override // com.hyll.ble.BleAT, com.hyll.ble.IBleCmd
    public boolean isValid() {
        return this.btmode == 7;
    }

    @Override // com.hyll.ble.BleAT
    public boolean isConnect() {
        return this.btmode != 0;
    }

    @Override // com.hyll.ble.BleAT, com.hyll.ble.IBleCmd
    public String getValid() {
        return cmdValid();
    }

    public int sendLock(String str, final String str2, final String str3, float f, float f2) {
        int i = DataHelper.getcfgInt("config.devcfg.key_powdey", 0);
        if (i == 0) {
            i = 1;
        }
        BluetoothControl.sendCtrl(str);
        new Handler(Looper.getMainLooper()).postDelayed(new Runnable() { // from class: com.hyll.ble.BleAT05.1
            @Override // java.lang.Runnable
            public void run() {
                BluetoothControl.sendCtrl(str3);
            }
        }, i * 100);
        new Handler(Looper.getMainLooper()).postDelayed(new Runnable() { // from class: com.hyll.ble.BleAT05.2
            @Override // java.lang.Runnable
            public void run() {
                BluetoothControl.sendCtrl(str2);
                UtilsDialog.hideWaiting();
            }
        }, (int) ((f * 1000.0f) + r9 + 500.0f));
        return 0;
    }

    public int sendOne(String str, final String str2, final String str3, float f, float f2) {
        int i = DataHelper.getcfgInt("config.devcfg.key_powdey", 0);
        if (i == 0) {
            i = 1;
        }
        BluetoothControl.sendCtrl(str);
        new Handler(Looper.getMainLooper()).postDelayed(new Runnable() { // from class: com.hyll.ble.BleAT05.3
            @Override // java.lang.Runnable
            public void run() {
                BluetoothControl.sendCtrl(str3);
                String str4 = str2;
                if (str4 == null || str4.isEmpty()) {
                    return;
                }
                UtilsDialog.hideWaiting();
            }
        }, i * 100);
        if (str2 != null && !str2.isEmpty()) {
            new Handler(Looper.getMainLooper()).postDelayed(new Runnable() { // from class: com.hyll.ble.BleAT05.4
                @Override // java.lang.Runnable
                public void run() {
                    BluetoothControl.sendCtrl(str2);
                    UtilsDialog.hideWaiting();
                }
            }, (int) ((r9 * 2) + (f * 1000.0f) + 300.0f));
        }
        return 0;
    }

    public int sendTwo(String str, final String str2, final String str3, float f, float f2) {
        int i = DataHelper.getcfgInt("config.devcfg.key_powdey", 0);
        if (i == 0) {
            i = 1;
        }
        BluetoothControl.sendCtrl(str);
        new Handler(Looper.getMainLooper()).postDelayed(new Runnable() { // from class: com.hyll.ble.BleAT05.5
            @Override // java.lang.Runnable
            public void run() {
                BluetoothControl.sendCtrl(str3);
            }
        }, i * 100);
        float f3 = (f + f2) * 1000.0f;
        new Handler(Looper.getMainLooper()).postDelayed(new Runnable() { // from class: com.hyll.ble.BleAT05.6
            @Override // java.lang.Runnable
            public void run() {
                BluetoothControl.sendCtrl(str3);
                String str4 = str2;
                if (str4 == null || str4.isEmpty()) {
                    return;
                }
                UtilsDialog.hideWaiting();
            }
        }, (int) (r0 + f3));
        if (str2 != null && !str2.isEmpty()) {
            new Handler(Looper.getMainLooper()).postDelayed(new Runnable() { // from class: com.hyll.ble.BleAT05.7
                @Override // java.lang.Runnable
                public void run() {
                    BluetoothControl.sendCtrl(str2);
                    UtilsDialog.hideWaiting();
                }
            }, (int) (f3 + (r0 * 2) + 300.0f));
        }
        return 0;
    }

    @Override // com.hyll.ble.BleAT
    public void setValid() {
        this._setinit = 0;
    }

    public int send(String str, String str2, String str3, int i) {
        int i2 = DataHelper.getcfgInt("config.devcfg." + str3, 0);
        float f = DataHelper.getcfgInt("config.devcfg.303000", 0);
        if (i2 >= 0.001d) {
            i = i2;
        }
        float f2 = f / 10.0f;
        if (f2 < 0.001d) {
            f2 = 0.3f;
        }
        float f3 = f2;
        if (i > 128) {
            int i3 = i - 128;
            return sendTwo(str, "", String.format("EED201%s01%04X", str2, Integer.valueOf(i3)), i3 / 10.0f, f3);
        }
        String str4 = String.format("EED201%s01%04X", str2, Integer.valueOf(i));
        float f4 = i / 10.0f;
        if (str3.equals("key_303110")) {
            return sendLock(str, "EED201F9000000", str4, f4, f3);
        }
        return sendOne(str, "", str4, f4, f3);
    }

    public int send(String str, String str2, String str3, String str4, int i) {
        int i2 = DataHelper.getcfgInt("config.devcfg." + str4, 0);
        float f = DataHelper.getcfgInt("config.devcfg.303000", 0);
        if (i2 >= 0.001d) {
            i = i2;
        }
        float f2 = f / 10.0f;
        if (f2 < 0.001d) {
            f2 = 0.3f;
        }
        float f3 = f2;
        if (i > 128) {
            int i3 = i - 128;
            return sendTwo(str, str2, String.format("E7%s00%04X", str3, Integer.valueOf(i3)), i3 / 10.0f, f3);
        }
        String str5 = String.format("E7%s00%04X", str3, Integer.valueOf(i));
        float f4 = i / 10.0f;
        if (str4.equals("key_303110")) {
            return sendLock(str, "EED201F9000000", str5, f4, f3);
        }
        return sendOne(str, str2, str5, f4, f3);
    }

    @Override // com.hyll.ble.BleAT, com.hyll.ble.IBleCmd
    public String getCmd(String str, TreeNode treeNode) {
        UtilsField.curdev();
        if (str.equals("303130")) {
            if (this._lastst.length() != 14 || this._lastst.substring(0, 2).equals("01")) {
                send("EED201F9010000", "FA", "key_303130", 80);
            } else {
                send("EED201F9010000", "EED201F9000000", "F2", "key_303130", 80);
            }
            return "";
        }
        if (str.equals("303110") || str.equals("303112") || str.equals("303113")) {
            if (DataHelper.getcfg("config.setting.rev1", "0").equals("1")) {
                send("EED201F9010000", "F8", "key_303132", 80);
            } else {
                send("EED201F9010000", "F8", "key_303110", 5);
            }
            new Handler(Looper.getMainLooper()).postDelayed(new Runnable() { // from class: com.hyll.ble.BleAT05.8
                @Override // java.lang.Runnable
                public void run() {
                    BluetoothControl.sendCtrl("EED301");
                }
            }, 200L);
            return "";
        }
        if (str.equals("303115") || str.equals("303117") || str.equals("303118")) {
            if (str.equals("303117")) {
                BLESend._tmunlock = System.currentTimeMillis();
                send("EED201F9010000", "FB", "key_303115", 5);
            } else {
                send("EED201F9010000", "FB", "key_303115", 5);
            }
            new Handler(Looper.getMainLooper()).postDelayed(new Runnable() { // from class: com.hyll.ble.BleAT05.9
                @Override // java.lang.Runnable
                public void run() {
                    BluetoothControl.sendCtrl("EED300");
                }
            }, 200L);
            return "";
        }
        if (str.equals("303132")) {
            send("EED201F9010000", "F8", "key_303132", 80);
            return "";
        }
        if (str.equals("303133")) {
            send("EED201F9010000", "FB", "key_303133", 80);
            return "";
        }
        if (str.equals("303461")) {
            BluetoothControl.sendCtrl("EED1" + treeNode.get("flag"));
            this._setsend = 1;
            return "";
        }
        if (str.equals("303409")) {
            BluetoothControl.sendCtrl("EED201F9010000");
            new Handler(Looper.getMainLooper()).postDelayed(new Runnable() { // from class: com.hyll.ble.BleAT05.10
                @Override // java.lang.Runnable
                public void run() {
                    BluetoothControl.sendCtrl(String.format("E7%s00%04X", "F5", 12));
                }
            }, 50L);
            new Handler(Looper.getMainLooper()).postDelayed(new Runnable() { // from class: com.hyll.ble.BleAT05.11
                @Override // java.lang.Runnable
                public void run() {
                    BluetoothControl.sendCtrl(String.format("E7%s00%04X", "F4", 12));
                }
            }, 100L);
            UtilsDialog.hideWaiting();
            if (this._req != null) {
                TreeNode treeNode2 = new TreeNode();
                treeNode2.clear();
                UtilsField.setRetCode(treeNode2, ErrorCode.SUCCESS);
                CmdHelper.sendMessage(this._req._slot, 0, treeNode2);
            }
            return "";
        }
        if (str.equals("303335")) {
            BluetoothControl.sendCtrl("C333" + Hex.bytesToHex(treeNode.get("name").getBytes()));
            return "";
        }
        if (!str.equals("303330")) {
            return "";
        }
        String str2 = UtilsApp.gsAppCfg().get("application.btble.OF.mode");
        if (!UtilsBt.getBlePaswd().equals(UtilsBt.getPaswd(treeNode.get("paswd")))) {
            UtilsDialog.hideWaiting();
            CmdHelper.callAction("actions.device.303323_opwd", -1, "");
            return "";
        }
        this._setpaswd = UtilsBt.getPaswd(treeNode.get("new_pwd"));
        return getCmd("30", str2 + this._setpaswd, btencode);
    }

    @Override // com.hyll.ble.BleAT, com.hyll.ble.IBleCmd
    public int bleShake() {
        TreeNode treeNodeCurdev = UtilsField.curdev();
        if (!isValid() || treeNodeCurdev == null) {
            return 0;
        }
        CmdRequest cmdRequest = new CmdRequest();
        cmdRequest._keys = new TreeNode();
        cmdRequest._ip = Server.getIp();
        cmdRequest._domain = Server.getDomain();
        cmdRequest._domain2 = Server.getDomain2();
        cmdRequest._domain3 = Server.getDomain3();
        cmdRequest._port = Server.getPortCmd();
        cmdRequest._timeout = Server.getTimeout();
        cmdRequest._expire = System.currentTimeMillis() + cmdRequest._timeout;
        cmdRequest._tmsend = System.currentTimeMillis();
        cmdRequest._slot = -1;
        cmdRequest._mode = 1;
        if (treeNodeCurdev.get("lloc.lockst").equals("1")) {
            cmdRequest._trcd = "303118";
            treeNodeCurdev.set("lloc.lockst", "0");
        } else {
            cmdRequest._trcd = "303113";
            treeNodeCurdev.set("lloc.lockst", "1");
        }
        sendCmd(cmdRequest);
        MediaUtil.onMP("shake", MyApplication.getInstance(), 1);
        return 1;
    }
}
