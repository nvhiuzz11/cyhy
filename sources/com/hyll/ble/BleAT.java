package com.hyll.ble;

import com.hyll.Cmd.ActionBleCmdOff;
import com.hyll.Cmd.CmdRequest;
import com.hyll.Data.DataHelper;
import com.hyll.Utils.Hex;
import com.hyll.Utils.TreeNode;
import com.hyll.Utils.UtilsApp;
import com.hyll.Utils.UtilsBt;
import com.hyll.Utils.UtilsField;
import com.hyll.Utils.UtilsUUID;
import com.hyll.ble.IBleCmd;
import java.util.Timer;
import org.altbeacon.beacon.logging.LogManager;

/* loaded from: classes2.dex */
public class BleAT extends IBleCmd {
    static String _bt_mod_name = "";
    public static boolean btencode = true;
    static String btrand = "";
    static int gsSequence;
    char _cncc;
    IBleHBox _hbox;
    String _hcode;
    CmdRequest _lsreq;
    String _paswd;
    CmdRequest _qreq;
    CmdRequest _req;
    String _setpaswd;
    long _stime;
    private long _stimer;
    long _thtime;
    private Timer _timer;
    String _uuid;
    int btmode = 0;
    final String gsFill = "00000000000000000000000000000000";
    String buf = "";
    int mlen = 0;
    int _recheck = 0;
    char[] _mac = new char[6];
    String _baud = "34";
    String _trcd = "";
    long _t_ctl = 0;
    String _lscmd = "";
    int _retry = 0;
    private int _validseq = 0;

    public boolean chkRsp(String str) {
        return true;
    }

    @Override // com.hyll.ble.IBleCmd
    public String getCmd(String str, TreeNode treeNode) {
        return null;
    }

    @Override // com.hyll.ble.IBleCmd
    public String getValid() {
        return null;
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

    public void setValid() {
    }

    public BleAT() {
        setHBox(DataHelper.getcfg("config.devcfg.hcode", "0000"));
    }

    public void setHBox(String str) {
        TreeNode treeNodeCurdev = UtilsField.curdev();
        String str2 = treeNodeCurdev != null ? treeNodeCurdev.get("rtype") : "";
        if (str2.equals("AT107")) {
            LogManager.i("host", str2 + "BleHboxZX", new Object[0]);
            this._hbox = new BleHboxZX();
        } else if (str2.equals("AT106") || str.equals("0800")) {
            this._hbox = new BleHboxAod();
            LogManager.i("host", str2 + "BleHboxAod", new Object[0]);
        } else if (str2.equals("AT108") || str.equals("1800")) {
            this._hbox = new BleHboxXJ();
            LogManager.i("host", str2 + "BleHboxXJ", new Object[0]);
        } else if (str2.equals("AT101") || str.equals("1600")) {
            this._hbox = new BleHboxKL();
            LogManager.i("host", str2 + "BleHboxKL", new Object[0]);
        } else if (str2.equals("AT109") || str.equals("0600")) {
            this._hbox = new BleHboxAW();
            LogManager.i("host", str2 + "BleHboxAW", new Object[0]);
        } else if (str2.equals("AT102") || str.equals("0900")) {
            this._hbox = new BleHboxCardot();
            LogManager.i("host", str2 + "BleHboxCardot", new Object[0]);
        } else if (str2.equals("AT103")) {
            this._hbox = new BleHboxDS();
            LogManager.i("host", str2 + "BleHboxDS", new Object[0]);
        } else {
            this._hbox = new BleHboxDS();
            LogManager.i("host", str2 + "BleHboxDS", new Object[0]);
        }
        this._hcode = str;
        this._baud = this._hbox.getBaud();
    }

    int getkey() {
        String strBtkey = UtilsField.btkey();
        TreeNode treeNodeCurdev = UtilsField.curdev();
        this._uuid = UtilsUUID.getClientBtMac();
        this._paswd = "";
        String str = UtilsApp.gsAppCfg().get("application.btble.OF.mode");
        if (!str.equals("01") || UtilsBt.getBlePaswd().isEmpty()) {
            if (str.equals("02") && !strBtkey.isEmpty()) {
                this._paswd = "02" + strBtkey.substring(0, 28);
            } else if (str.equals("03") && !UtilsBt.getBlePaswd().isEmpty()) {
                this._paswd = "03" + UtilsBt.getBlePaswd().substring(0, 14) + UtilsUUID.getClientBtMac();
            }
        } else if (treeNodeCurdev != null) {
            String str2 = "01" + treeNodeCurdev.get("paswd");
            this._paswd = str2;
            if (str2.equals("01")) {
                this._paswd = "";
            }
        }
        this._paswd = "888888";
        return 0;
    }

    char app_get_cnt_mac(char[] cArr, int i, char[] cArr2) {
        byte[] bArr = BLESend.scanRecord;
        getkey();
        if (i != 3) {
            return (char) 0;
        }
        char c = (char) (cArr[0] ^ 'Y');
        this._cncc = c;
        return c;
    }

    void app_send_pss(char[] cArr, char c) {
        char[] cArr2 = new char[8];
        if (this._paswd.length() < 6) {
            getkey();
        }
        char[] charArray = this._paswd.toCharArray();
        this._mac = charArray;
        try {
            cArr2[0] = 239;
            cArr2[1] = 196;
            char c2 = charArray[0];
            char c3 = this._cncc;
            cArr2[2] = (char) (c2 ^ c3);
            cArr2[3] = (char) (charArray[1] ^ c3);
            cArr2[4] = (char) (charArray[2] ^ c3);
            cArr2[5] = (char) (charArray[3] ^ c3);
            cArr2[6] = (char) (charArray[4] ^ c3);
            cArr2[7] = (char) (charArray[5] ^ c3);
            BluetoothControl.sendCtrl(Hex.char2hex(cArr2));
        } catch (ArrayIndexOutOfBoundsException e) {
            e.printStackTrace();
        }
    }

    void app_send_reset(String str) {
        char[] cArrHex2char = Hex.hex2char(str);
        char c = cArrHex2char[0];
        char c2 = this._cncc;
        BluetoothControl.sendCtrl(Hex.char2hex(new char[]{239, 202, (char) (c ^ c2), (char) (cArrHex2char[1] ^ c2), (char) (cArrHex2char[2] ^ c2), (char) (cArrHex2char[3] ^ c2), (char) (cArrHex2char[4] ^ c2), (char) (cArrHex2char[5] ^ c2), 193, 194, 1, 161}));
    }

    void app_send_pssmod(char[] cArr) {
        char[] charArray = "999999".toCharArray();
        char[] cArr2 = this._mac;
        char c = cArr2[0];
        char c2 = this._cncc;
        BluetoothControl.sendCtrl(Hex.char2hex(new char[]{238, 197, (char) (c ^ c2), (char) (cArr2[1] ^ c2), (char) (cArr2[2] ^ c2), (char) (cArr2[3] ^ c2), (char) (cArr2[4] ^ c2), (char) (cArr2[5] ^ c2), (char) (charArray[0] ^ c2), (char) (charArray[1] ^ c2), (char) (charArray[2] ^ c2), (char) (charArray[3] ^ c2), (char) (charArray[4] ^ c2), (char) (charArray[5] ^ c2)}));
    }

    void app_send_baud_set(String str) {
        this.btmode = 5;
        BluetoothControl.sendCtrl(Hex.char2hex(new char[]{238, 198}) + str);
    }

    void app_send_baud_get() {
        this.btmode = 4;
        BluetoothControl.sendCtrl(Hex.char2hex(new char[]{238, 199}));
    }

    @Override // com.hyll.ble.IBleCmd
    public synchronized void sendValid() {
        int i = this.btmode;
        if (i < 7 && i != 0) {
            if (i == 1) {
                BluetoothControl.sendCtrl("EEC3");
            } else if (i == 2) {
                if (this._paswd == null) {
                    getkey();
                }
                String str = this._paswd;
                if (str != null) {
                    app_send_pss(Hex.hex2char(str), this._cncc);
                }
            } else if (i == 4) {
                app_send_baud_get();
            } else if (i == 5) {
                app_send_baud_set(this._baud);
            } else {
                BluetoothControl.disconnect();
            }
        }
        checkThread();
    }

    @Override // com.hyll.ble.IBleCmd
    public void setConnect(boolean z) {
        if (!z) {
            this.btmode = 0;
            clear();
            UtilsField.updateBtSt();
            return;
        }
        this._paswd = null;
        this.btmode = 1;
        checkThread();
        sendValid();
        int i = this._recheck + 1;
        this._recheck = i;
        if (i > 2) {
            UtilsBt.setPaswd("");
            this._paswd = "";
        }
        String str = DataHelper.getcfg("config.devcfg.hcode", "0000");
        if (!this._hcode.equals(str)) {
            setHBox(str);
        }
        UtilsField.updateBtSt();
    }

    public boolean onDataRecvice(String str) {
        IBleHBox iBleHBox = this._hbox;
        if (iBleHBox != null) {
            return iBleHBox.onDataRecvice(str);
        }
        return false;
    }

    @Override // com.hyll.ble.IBleCmd
    public boolean onRecvice(String str) {
        if (this.btmode < 7) {
            this.buf += str;
            while (this.buf.length() > 4) {
                if (this.buf.contains("EEC3")) {
                    if (this.buf.length() >= 6) {
                        this.btmode = 2;
                        String strSubstring = this.buf.substring(this.buf.lastIndexOf("EEC3"));
                        this.buf = strSubstring;
                        app_get_cnt_mac(Hex.hex2char(strSubstring.substring(4, 6)), 3, null);
                        sendValid();
                        this.buf = "";
                        UtilsField.updateBtSt();
                        return true;
                    }
                } else {
                    int i = this.btmode;
                    if (i == 2) {
                        if (str.contains("4F4B")) {
                            this.btmode = 4;
                            app_send_baud_get();
                            this.buf = "";
                            return true;
                        }
                        if (str.contains("4552")) {
                            this._paswd = null;
                            this.btmode = 1;
                            sendValid();
                            this.buf = "";
                            return true;
                        }
                    } else if (i == 4) {
                        if (this.buf.contains("EEC7")) {
                            String str2 = this.buf;
                            String strSubstring2 = str2.substring(str2.indexOf("EEC7"));
                            this.buf = strSubstring2;
                            if (strSubstring2.length() >= 6) {
                                if (!this.buf.substring(4, 6).equals(this._baud)) {
                                    this.btmode = 5;
                                    app_send_baud_set(this._baud);
                                } else {
                                    this.btmode = 7;
                                    setValid();
                                    UtilsField.updateBtSt();
                                    ActionBleCmdOff.get();
                                }
                                this.buf = "";
                                return true;
                            }
                        } else {
                            continue;
                        }
                    } else if (i == 5 && this.buf.contains("4F4B")) {
                        this.btmode = 6;
                        BluetoothControl.sendCtrl("EEC8C9");
                        this.buf = "";
                        return true;
                    }
                }
                this.buf = this.buf.substring(2);
            }
            return false;
        }
        onDataRecvice(str);
        return false;
    }

    public void onMessage() {
        IBleCmd.BtMsg btMsg = new IBleCmd.BtMsg();
        new TreeNode();
        if (!getResponse(btMsg) || btMsg.trcd == null || btMsg.type == null || !btMsg.type.equals("C3")) {
            return;
        }
        app_get_cnt_mac(Hex.hex2char(btMsg.pack.substring(4)), 3, null);
        sendValid();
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

    @Override // com.hyll.ble.IBleCmd
    public void sendCmd(CmdRequest cmdRequest) {
        checkThread();
        this._hbox.sendCmd(cmdRequest);
    }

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

    @Override // com.hyll.ble.IBleCmd
    public void clear() {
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
        if (BluetoothControl.isConnected()) {
            if (this.btmode < 7) {
                if (this._validseq % 4 == 0) {
                    sendValid();
                }
            } else {
                this._hbox.onTimer();
            }
            if (this._validseq % 2 == 0) {
                BluetoothControl.onReadRemoteRssi();
            }
        }
    }

    @Override // com.hyll.ble.IBleCmd
    public boolean isValid() {
        return this.btmode == 7;
    }

    public boolean isConnect() {
        return this.btmode != 0;
    }

    @Override // com.hyll.ble.IBleCmd
    public int bleShake() {
        return this._hbox.bleShake();
    }

    @Override // com.hyll.ble.IBleCmd
    public int bleLock() {
        return this._hbox.blePKELock();
    }

    @Override // com.hyll.ble.IBleCmd
    public int bleUnLock() {
        return this._hbox.blePKEUnLock();
    }
}
