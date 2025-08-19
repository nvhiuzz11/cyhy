package com.hyll.ble;

import android.R;
import android.app.AlertDialog;
import android.content.DialogInterface;
import android.os.Message;
import android.util.Log;
import android.widget.EditText;
import com.google.android.material.timepicker.TimeModel;
import com.hyll.Cmd.ActionBleSync;
import com.hyll.Cmd.CmdHelper;
import com.hyll.Cmd.CmdRequest;
import com.hyll.Cmd.ConnTcp;
import com.hyll.Cmd.SendTcpStatus;
import com.hyll.Controller.ConfigActivity;
import com.hyll.Controller.ControllerHelper;
import com.hyll.Controller.UnLockController;
import com.hyll.Data.DataHelper;
import com.hyll.Utils.ErrorCode;
import com.hyll.Utils.Hex;
import com.hyll.Utils.MediaUtil;
import com.hyll.Utils.MyApplication;
import com.hyll.Utils.Password;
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
import org.altbeacon.beacon.logging.LogManager;
import org.altbeacon.beacon.service.RangedBeacon;

/* loaded from: classes2.dex */
public class BleOFBT3 extends IBleCmd {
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
    String _defpaswd = "";
    String _paswd = "";
    String _uuid = "";
    int _clrlock = 0;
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
        if (cmd.isEmpty()) {
            TreeNode treeNode = new TreeNode();
            treeNode.clear();
            UtilsField.setRetCode(treeNode, ErrorCode.EX_BT_NOT_SUPPORT);
            CmdHelper.sendMessage(cmdRequest._slot, 0, treeNode);
        } else {
            BluetoothControl.sendCfg(cmd);
        }
        this._cmdlock.unlock();
    }

    int getkey() {
        String strBtkey = UtilsField.btkey(UtilsField.tid());
        if (strBtkey.isEmpty()) {
            strBtkey = "02" + UtilsBt.getPaswd(ErrorCode.SUCCESS);
        }
        this._uuid = UtilsUUID.getClientBtMac();
        String str = BluetoothControl.bleCfg().get(UnLockController.MODE);
        if (str.equals("01") && !UtilsBt.getBlePaswd().isEmpty()) {
            String str2 = "01" + UtilsBt.getBlePaswd();
            this._paswd = str2;
            if (str2.equals("01")) {
                this._paswd = "";
            }
        } else if (str.equals("02")) {
            this._paswd = "02" + strBtkey.substring(0, 28);
        } else if (str.equals("03") && !UtilsBt.getBlePaswd().isEmpty()) {
            this._paswd = "03" + UtilsBt.getBlePaswd().substring(0, 14) + UtilsUUID.getClientBtMac();
        }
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
        if (i < 3 && i != 0 && this._lock.tryLock()) {
            String str = this._paswd;
            if (str == null || str.isEmpty()) {
                getkey();
            }
            String str2 = this._paswd;
            if (str2 != null && !str2.isEmpty()) {
                BluetoothControl.sendCfg(getCmd("33", this._paswd, btencode));
            } else if (this._clrlock == 0) {
                this._clrlock = 1;
                sendGetPaswd();
            }
            this._lock.unlock();
        }
        checkThread();
    }

    public void sendGetPaswd() {
        ConfigActivity.topActivity().runOnUiThread(new Runnable() { // from class: com.hyll.ble.BleOFBT3.1
            @Override // java.lang.Runnable
            public void run() {
                final EditText editText = new EditText(ConfigActivity.topActivity());
                editText.setInputType(TreeNode.stringValue);
                AlertDialog.Builder builder = new AlertDialog.Builder(ConfigActivity.topActivity());
                builder.setTitle("密码错误,请重新输入连接密码").setIcon(R.drawable.ic_dialog_info).setView(editText).setNegativeButton("取消", new DialogInterface.OnClickListener() { // from class: com.hyll.ble.BleOFBT3.1.1
                    @Override // android.content.DialogInterface.OnClickListener
                    public void onClick(DialogInterface dialogInterface, int i) {
                        BluetoothControl.disconnect();
                        UtilsBt.setPaswd("");
                        BleOFBT3.this._paswd = "";
                        BleOFBT3.this._clrlock = 0;
                    }
                });
                builder.setPositiveButton("连接", new DialogInterface.OnClickListener() { // from class: com.hyll.ble.BleOFBT3.1.2
                    @Override // android.content.DialogInterface.OnClickListener
                    public void onClick(DialogInterface dialogInterface, int i) {
                        String string = editText.getText().toString();
                        if (string.length() < 4) {
                            UtilsDialog.showAlert("输入错误", "密码至少4位", "确定", null);
                        } else {
                            UtilsBt.setPaswd(string);
                            BleOFBT3.this.getkey();
                            BluetoothControl.sendCfg(BleOFBT3.this.getCmd("33", BleOFBT3.this._paswd, BleOFBT3.btencode));
                        }
                        BleOFBT3.this._clrlock = 0;
                    }
                });
                builder.setCancelable(false);
                builder.show();
            }
        });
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
        if (this.mlen > 0 && this.buf.substring(0, 2).equals("FF") && (this.buf.substring(2, 4).equals("00") || this.buf.substring(2, 4).equals("01") || this.buf.substring(2, 4).equals("02") || this.buf.substring(2, 4).equals(Constants.VIA_REPORT_TYPE_SHARE_TO_QZONE) || this.buf.substring(2, 4).equals(Constants.VIA_REPORT_TYPE_SET_AVATAR))) {
            this.buf += str;
        } else {
            this.buf += str;
            while (this.buf.length() >= 6 && (!this.buf.substring(0, 2).equals("FF") || (!this.buf.substring(2, 4).equals("00") && !this.buf.substring(2, 4).equals("01") && !this.buf.substring(2, 4).equals("02") && !this.buf.substring(2, 4).equals(Constants.VIA_REPORT_TYPE_SHARE_TO_QZONE) && !this.buf.substring(2, 4).equals(Constants.VIA_REPORT_TYPE_SET_AVATAR)))) {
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
            String str2 = treeNode.get("gsmol");
            String str3 = treeNode.get("gsmst");
            String str4 = treeNode.get("gpsol");
            UtilsField.parseVstStatus(treeNode);
            treeNode.set("gsmol", str2);
            treeNode.set("gpsol", str4);
            treeNode.set("gsmst", str3);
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
        int i;
        int i2;
        int i3;
        int i4;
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
            }
            this._cmdlock.unlock();
            return;
        }
        if (btMsg.type.equals("35")) {
            this._cmdlock.lock();
            if (cmdRequest != null) {
                if (cmdRequest._seq == null && btMsg.trcd.equals("35")) {
                    if (cmdRequest._hbs != null) {
                        cmdRequest._hbs.sendEmptyMessage(0);
                    }
                    cmdRequest._bleparm = "suc";
                    treeNode.clear();
                    UtilsField.setRetCode(treeNode, ErrorCode.SUCCESS);
                    CmdHelper.sendMessage(cmdRequest._slot, 0, treeNode);
                    UtilsDialog.hideWaiting();
                } else if (cmdRequest._seq.equals(btMsg.trsq)) {
                    if (cmdRequest._hbs != null) {
                        cmdRequest._hbs.sendEmptyMessage(0);
                    }
                    cmdRequest._bleparm = "suc";
                    treeNode.clear();
                    UtilsField.setRetCode(treeNode, ErrorCode.SUCCESS);
                    CmdHelper.sendMessage(cmdRequest._slot, 0, treeNode);
                    UtilsDialog.hideWaiting();
                } else {
                    UtilsDialog.hideWaiting();
                }
            }
            this._cmdlock.unlock();
            return;
        }
        if (btMsg.type.equals(Constants.VIA_REPORT_TYPE_SHARE_TO_QZONE)) {
            TreeNode treeNodeCurdev = UtilsField.curdev();
            if (cmdRequest != null && treeNodeCurdev != null) {
                String strSubstring = btMsg.msg.substring(0, 2);
                String strSubstring2 = btMsg.msg.substring(2, 4);
                this._req = null;
                Log.e("nfcsst", strSubstring + "-" + strSubstring2);
                UtilsDialog.hideWaiting();
                ActionBleSync.addResponse(cmdRequest._trcd);
                if (cmdRequest._trcd.equals("303457")) {
                    return;
                }
                if (cmdRequest._trcd.equals("303167") || cmdRequest._trcd.equals("303168") || cmdRequest._trcd.equals("303169") || (strSubstring.equals("A3") && strSubstring2.equals(Constants.VIA_REPORT_TYPE_SHARE_TO_QZONE))) {
                    String strSubstring3 = btMsg.msg.substring(6, 8);
                    TreeNode treeNodeNode = treeNode.node("body.nfcs");
                    byte[] bArrHex2byte = Hex.hex2byte(strSubstring3);
                    for (int i5 = 0; i5 < 7; i5++) {
                        treeNodeNode.set("[" + String.format("%04X", Integer.valueOf(i5)) + "].status", (bArrHex2byte[0] & (1 << i5)) > 0 ? "1" : "0");
                    }
                    treeNode.set("body.st", btMsg.msg.substring(6, 8));
                    Log.e("nfcsst", strSubstring3);
                    treeNode.set("sys_head.code", "303169");
                    treeNode.set("code", "303169");
                    if (cmdRequest._hbs != null) {
                        i3 = 0;
                        cmdRequest._hbs.sendEmptyMessage(0);
                    } else {
                        i3 = 0;
                    }
                    cmdRequest._bleparm = "suc";
                    UtilsField.setRetCode(treeNode, ErrorCode.SUCCESS);
                    CmdHelper.sendMessage(cmdRequest._slot, i3, treeNode);
                    ControllerHelper.onNotify(treeNode, treeNode);
                    return;
                }
                if (cmdRequest._trcd.equals("303430")) {
                    DataHelper.setcfg("config.devcfg.303430", cmdRequest._bleparm);
                    UtilsApp.gsSwap().set("device.dinfo", treeNodeCurdev.get("lloc.dinfo"));
                    CmdHelper.callAction("actions.device.303902_slient_swap", -1, "");
                    UtilsField.save();
                } else if (cmdRequest._trcd.equals("303431")) {
                    DataHelper.setcfg("config.devcfg.303431", cmdRequest._bleparm);
                    UtilsApp.gsSwap().set("device.dinfo", treeNodeCurdev.get("lloc.dinfo"));
                    CmdHelper.callAction("actions.device.303902_slient_swap", -1, "");
                    UtilsField.save();
                } else if (cmdRequest._trcd.equals("30342A")) {
                    DataHelper.setcfg("config.devcfg.30342A", cmdRequest._bleparm);
                    UtilsApp.gsSwap().set("device.dinfo", treeNodeCurdev.get("lloc.dinfo"));
                    CmdHelper.callAction("actions.device.303902_slient_swap", -1, "");
                    UtilsField.save();
                } else if (cmdRequest._trcd.equals("30342B")) {
                    DataHelper.setcfg("config.devcfg.30342B", cmdRequest._bleparm);
                    UtilsApp.gsSwap().set("device.dinfo", treeNodeCurdev.get("lloc.dinfo"));
                    CmdHelper.callAction("actions.device.303902_slient_swap", -1, "");
                    UtilsField.save();
                } else if (cmdRequest._trcd.equals("30342C")) {
                    DataHelper.setcfg("config.devcfg.30342C", cmdRequest._bleparm);
                    UtilsApp.gsSwap().set("device.dinfo", treeNodeCurdev.get("lloc.dinfo"));
                    CmdHelper.callAction("actions.device.303902_slient_swap", -1, "");
                    UtilsField.save();
                } else if (cmdRequest._trcd.equals("30342E")) {
                    DataHelper.setcfg("config.devcfg.30342E", cmdRequest._bleparm);
                    UtilsApp.gsSwap().set("device.dinfo", treeNodeCurdev.get("lloc.dinfo"));
                    CmdHelper.callAction("actions.device.303902_slient_swap", -1, "");
                    UtilsField.save();
                } else if (cmdRequest._trcd.equals("303539")) {
                    DataHelper.setcfg("config.devcfg.303539", cmdRequest._bleparm);
                    UtilsApp.gsSwap().set("device.dinfo", treeNodeCurdev.get("lloc.dinfo"));
                    CmdHelper.callAction("actions.device.303902_slient_swap", -1, "");
                    UtilsField.save();
                } else if (cmdRequest._trcd.equals("303438")) {
                    treeNodeCurdev.get("lloc.gearbox", cmdRequest._bleparm);
                    treeNodeCurdev.set("lloc.bdt", System.currentTimeMillis() + "");
                    LogManager.i("upd", "lloc.st", new Object[0]);
                    ControllerHelper.sendUpdate(0, null);
                } else if (cmdRequest._trcd.equals("301506")) {
                    DataHelper.setcfg("config.devcfg.301506", cmdRequest._bleparm);
                    UtilsApp.gsSwap().set("device.dinfo", treeNodeCurdev.get("lloc.dinfo"));
                    CmdHelper.callAction("actions.device.303902_slient_swap", -1, "");
                    UtilsField.save();
                } else if (cmdRequest._trcd.equals("30342D")) {
                    DataHelper.setcfg("config.devcfg.30342D", cmdRequest._bleparm);
                    UtilsApp.gsSwap().set("device.dinfo", treeNodeCurdev.get("lloc.dinfo"));
                    CmdHelper.callAction("actions.device.303902_slient_swap", -1, "");
                    UtilsField.save();
                } else if (cmdRequest._trcd.equals("30341C")) {
                    DataHelper.setcfg("config.devcfg.30341C", cmdRequest._bleparm);
                    UtilsApp.gsSwap().set("device.dinfo", treeNodeCurdev.get("lloc.dinfo"));
                    CmdHelper.callAction("actions.device.303902_slient_swap", -1, "");
                    UtilsField.save();
                } else if (cmdRequest._trcd.equals("303538")) {
                    DataHelper.setcfg("config.devcfg.303538", cmdRequest._bleparm);
                    UtilsApp.gsSwap().set("device.dinfo", treeNodeCurdev.get("lloc.dinfo"));
                    CmdHelper.callAction("actions.device.303902_slient_swap", -1, "");
                    UtilsField.save();
                } else if (cmdRequest._trcd.equals("303461")) {
                    DataHelper.setcfg("config.devcfg.303461", cmdRequest._bleparm);
                    UtilsApp.gsSwap().set("device.dinfo", treeNodeCurdev.get("lloc.dinfo"));
                    CmdHelper.callAction("actions.device.303902_slient_swap", -1, "");
                    UtilsField.save();
                } else if (cmdRequest._trcd.equals("303462")) {
                    DataHelper.setcfg("config.devcfg.303462", cmdRequest._bleparm);
                    UtilsApp.gsSwap().set("device.dinfo", treeNodeCurdev.get("lloc.dinfo"));
                    CmdHelper.callAction("actions.device.303902_slient_swap", -1, "");
                    UtilsField.save();
                } else if (cmdRequest._trcd.equals("303402") && strSubstring2.equals("00")) {
                    treeNode.set("body.firmware", Hex.hexStringToString(btMsg.msg.substring(4)).toString());
                    if (cmdRequest._h != null) {
                        UtilsField.setRetCode(treeNode, ErrorCode.SUCCESS);
                        Message message = new Message();
                        message.what = 0;
                        message.arg1 = 0;
                        message.obj = cmdRequest;
                        cmdRequest._rsp = treeNode.toJson();
                        cmdRequest._h.sendMessage(message);
                        return;
                    }
                    return;
                }
                if (cmdRequest._hbs != null) {
                    i4 = 0;
                    cmdRequest._hbs.sendEmptyMessage(0);
                } else {
                    i4 = 0;
                }
                cmdRequest._bleparm = "suc";
                UtilsField.setRetCode(treeNode, ErrorCode.SUCCESS);
                CmdHelper.sendMessage(cmdRequest._slot, i4, treeNode);
                ConnTcp.putRequest(cmdRequest);
                return;
            }
            String strSubstring4 = btMsg.msg.substring(0, 2);
            String strSubstring5 = btMsg.msg.substring(2, 4);
            if (strSubstring4.equals("A3") && strSubstring5.equals(Constants.VIA_REPORT_TYPE_SHARE_TO_QZONE)) {
                String strSubstring6 = btMsg.msg.substring(6, 8);
                TreeNode treeNodeNode2 = treeNode.node("body.nfcs");
                byte[] bArrHex2byte2 = Hex.hex2byte(strSubstring6);
                for (int i6 = 0; i6 < 7; i6++) {
                    treeNodeNode2.set("[" + String.format("%04X", Integer.valueOf(i6)) + "].status", (bArrHex2byte2[0] & (1 << i6)) > 0 ? "1" : "0");
                }
                treeNode.set("body.st", btMsg.msg.substring(6, 8));
                Log.e("nfcsst", strSubstring6);
                treeNode.set("sys_head.code", "303169");
                treeNode.set("code", "303169");
                ControllerHelper.onNotify(treeNode, treeNode);
                return;
            }
            return;
        }
        this._cmdlock.lock();
        if (cmdRequest != null) {
            this._seqlock.lock();
            if (cmdRequest._seq != null && btMsg.trcd.equals(Constants.VIA_REPORT_TYPE_SET_AVATAR)) {
                if (cmdRequest._hbs != null) {
                    i2 = 0;
                    cmdRequest._hbs.sendEmptyMessage(0);
                } else {
                    i2 = 0;
                }
                cmdRequest._bleparm = "suc";
                treeNode.clear();
                MediaUtil.onCommand(cmdRequest._trcd);
                UtilsField.setRetCode(treeNode, ErrorCode.SUCCESS);
                CmdHelper.sendMessage(cmdRequest._slot, i2, treeNode);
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
                MediaUtil.onCommand(cmdRequest._trcd);
                UtilsField.setRetCode(treeNode, ErrorCode.SUCCESS);
                CmdHelper.sendMessage(cmdRequest._slot, i, treeNode);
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
        try {
            CmdRequest cmdRequest = this._req;
            if (cmdRequest != null) {
                long j = this._stimer;
                if (j > this._thtime) {
                    UtilsDialog.hideWaiting();
                    UtilsMsg.response(this._req._slot, this._req._mode, ErrorCode.EX_BT_READ_TIMEOUT);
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
        String mask;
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
        return cmdValid();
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
            return cmdStop("00030000");
        }
        if (str.equals("303127")) {
            return cmdStop("00070000");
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
            if (DataHelper.getcfg("config.setting.rev1", "0").equals("1")) {
                return cmdLock("00050000");
            }
            return cmdLock("00010000");
        }
        if (str.equals("303111")) {
            return cmdLock("00050000");
        }
        if (str.equals("303115")) {
            if (DataHelper.getcfg("config.setting.rev1", "0").equals("1")) {
                return cmdLock("05000000");
            }
            return cmdUnLock("01000000");
        }
        if (str.equals("303116")) {
            return cmdUnLock("05000000");
        }
        if (str.equals("303132")) {
            return cmdLock("00040000");
        }
        if (str.equals("303133")) {
            return cmdLock("04000000");
        }
        if (str.equals("303112")) {
            return cmdBeacon("00010000");
        }
        if (str.equals("303113")) {
            return cmdLock("00010000");
        }
        if (str.equals("303117")) {
            return cmdBeacon("01000000");
        }
        if (str.equals("303118")) {
            return cmdUnLock("01000000");
        }
        if (str.equals("303143")) {
            return cmdLock("200000");
        }
        if (str.equals("303144")) {
            return cmdLock("002000");
        }
        if (str.equals("303167")) {
            this._req._bleparm = "303167";
            return getCmd(Constants.VIA_REPORT_TYPE_SHARE_TO_QZONE, "1110" + String.format("%02X", Integer.valueOf(treeNode.getInt("idx"))), btencode);
        }
        if (str.equals("303168")) {
            this._req._bleparm = "303168";
            return getCmd(Constants.VIA_REPORT_TYPE_SHARE_TO_QZONE, "1111" + String.format("%02X", Integer.valueOf(treeNode.getInt("idx"))), btencode);
        }
        if (str.equals("303311")) {
            return getCmd(Constants.VIA_REPORT_TYPE_SHARE_TO_QZONE, "1101", btencode);
        }
        if (str.equals("303457")) {
            UtilsApp.gsBtCtrl();
            if (!BluetoothControl.isBound(UtilsField.tid())) {
                return getCmd("3F", "010000", btencode);
            }
            TreeNode treeNode2 = new TreeNode();
            treeNode2.clear();
            UtilsField.setRetCode(treeNode2, ErrorCode.SUCCESS);
            CmdHelper.sendMessage(this._req._slot, 0, treeNode2);
            MediaUtil.onCommand(this._req._trcd);
            this._req = null;
            UtilsDialog.hideWaiting();
            return "-";
        }
        if (str.equals("303458")) {
            UtilsApp.gsBtCtrl();
            if (!BluetoothControl.isBound(UtilsField.tid())) {
                return getCmd("39", "01", btencode);
            }
            TreeNode treeNode3 = new TreeNode();
            treeNode3.clear();
            UtilsField.setRetCode(treeNode3, ErrorCode.SUCCESS);
            CmdHelper.sendMessage(this._req._slot, 0, treeNode3);
            MediaUtil.onCommand(this._req._trcd);
            this._req = null;
            UtilsDialog.hideWaiting();
            return "-";
        }
        if (str.equals("303436")) {
            return getCmd(Constants.VIA_REPORT_TYPE_SHARE_TO_QZONE, String.format("1103%02X%02X%02X", Integer.valueOf(treeNode.getInt("303461")), Integer.valueOf(DataHelper.getcfgInt("config.devcfg.303462", 0)), Integer.valueOf(DataHelper.getcfgInt("config.devcfg.303436", 0))), false);
        }
        if (str.equals("303461")) {
            if (treeNode.get("operator").equals("1")) {
                return getCmd(Constants.VIA_REPORT_TYPE_SHARE_TO_QZONE, String.format("1103%02X%02X%02X", Integer.valueOf(treeNode.getInt("303461")), Integer.valueOf(treeNode.getInt("303462")), Integer.valueOf(treeNode.getInt("303436"))), false);
            }
            return getCmd("39", "0101", false);
        }
        if (str.equals("303462")) {
            if (treeNode.get("operator").equals("1")) {
                return getCmd("38", String.format("%02X%02X", Integer.valueOf(treeNode.getInt("btpke")), Integer.valueOf(treeNode.getInt("btpkerate"))), false);
            }
            return getCmd("39", "0101", false);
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
        if (str.equals("303333")) {
            return getCmd("38", "0400" + Password.encode(treeNode.get("paswd")).substring(0, 13), btencode);
        }
        if (str.equals("303339")) {
            return getCmdRs("38", "0400", btencode);
        }
        if (str.equals("303409")) {
            return getCmd(Constants.VIA_REPORT_TYPE_MAKE_FRIEND, "1003" + treeNode.get("operator"), btencode);
        }
        if (str.equals("303430")) {
            this._req._bleparm = treeNode.get("303430");
            return getCmd(Constants.VIA_REPORT_TYPE_SHARE_TO_QZONE, "A224" + String.format("%02X", Integer.valueOf(treeNode.getInt("303430"))), true);
        }
        if (str.equals("303431")) {
            this._req._bleparm = treeNode.get("303431");
            return getCmd(Constants.VIA_REPORT_TYPE_SHARE_TO_QZONE, "A225" + String.format("%02X", Integer.valueOf(treeNode.getInt("303431"))), true);
        }
        if (str.equals("30342A")) {
            this._req._bleparm = treeNode.get("30342A");
            return getCmd(Constants.VIA_REPORT_TYPE_SHARE_TO_QZONE, "A226" + String.format("%02X", Integer.valueOf(treeNode.getInt("30342A"))), true);
        }
        if (str.equals("30342B")) {
            this._req._bleparm = treeNode.get("30342B");
            return getCmd(Constants.VIA_REPORT_TYPE_SHARE_TO_QZONE, "A227" + treeNode.get("30342B"), true);
        }
        if (str.equals("30342C")) {
            this._req._bleparm = treeNode.get("30342C");
            return getCmd(Constants.VIA_REPORT_TYPE_SHARE_TO_QZONE, "A228" + treeNode.get("30342C"), true);
        }
        if (str.equals("30342E")) {
            this._req._bleparm = treeNode.get("30342E");
            return getCmd(Constants.VIA_REPORT_TYPE_SHARE_TO_QZONE, "A229" + treeNode.get("30342E"), true);
        }
        if (str.equals("301506")) {
            this._req._bleparm = treeNode.get("301506");
            return getCmd(Constants.VIA_REPORT_TYPE_SHARE_TO_QZONE, "A22E" + treeNode.get("301506"), true);
        }
        if (str.equals("303539")) {
            this._req._bleparm = treeNode.get("303539");
            return getCmd(Constants.VIA_REPORT_TYPE_SHARE_TO_QZONE, "A22D" + String.format("%02x", Integer.valueOf(treeNode.getInt("303539"))), true);
        }
        if (str.equals("303438")) {
            this._req._bleparm = treeNode.get("gearbox");
            return getCmd("D6", "A101" + String.format("%02x", Integer.valueOf(treeNode.getInt("gearbox"))), true);
        }
        if (str.equals("30342D")) {
            this._req._bleparm = treeNode.get("30342D");
            return getCmd(Constants.VIA_REPORT_TYPE_SHARE_TO_QZONE, "A22A" + treeNode.get("30342D"), true);
        }
        if (str.equals("30341C")) {
            this._req._bleparm = treeNode.get("30341C");
            return getCmd(Constants.VIA_REPORT_TYPE_SHARE_TO_QZONE, "A22B" + treeNode.get("30341C"), true);
        }
        if (!str.equals("303538")) {
            return "";
        }
        this._req._bleparm = treeNode.get("303538");
        return getCmd(Constants.VIA_REPORT_TYPE_SHARE_TO_QZONE, "A22C" + treeNode.get("303538"), true);
    }
}
