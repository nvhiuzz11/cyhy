package com.hyll.ble;

import android.util.Log;
import com.alipay.sdk.m.s.a;
import com.google.android.material.timepicker.TimeModel;
import com.hyll.Cmd.CmdRequest;
import com.hyll.Controller.ControllerHelper;
import com.hyll.Controller.UnLockController;
import com.hyll.Utils.Hex;
import com.hyll.Utils.MediaUtil;
import com.hyll.Utils.MyApplication;
import com.hyll.Utils.Password;
import com.hyll.Utils.Shake;
import com.hyll.Utils.SpUtil;
import com.hyll.Utils.TreeNode;
import com.hyll.Utils.UtilsField;
import com.hyll.Utils.UtilsUUID;
import com.hyll.ble.IBleCmd;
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

/* loaded from: classes2.dex */
public class BleObdXya extends IBleCmd {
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
    static int i;
    static long tfault;
    CmdRequest _req;
    long _stime;
    private long _stimer;
    long _thtime;
    private Timer _timer;
    String buf;
    private Lock _cmdlock = new ReentrantLock();
    private Lock _seqlock = new ReentrantLock();
    final String gsFill = "00000000000000000000000000000000";
    int mlen = 0;
    long _nQBD = 61;
    long _rtime = 0;
    long _tsave = 0;
    long _bleunlocked = 0;
    private Lock _lock = new ReentrantLock();
    private int _validseq = 0;
    public long _lstime = 0;

    @Override // com.hyll.ble.IBleCmd
    public int bleLock() {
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
    public void initFrimUpdate(IBleCmd.OnBleMsg onBleMsg, int i2) {
    }

    public void parserStatus66(IBleCmd.BtMsg btMsg) {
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
    public void setScreen(boolean z) {
    }

    @Override // com.hyll.ble.IBleCmd
    public synchronized void sendCmd(CmdRequest cmdRequest) {
        checkThread();
        if (btmode == 3 && BluetoothControl.isConnected()) {
            this._cmdlock.lock();
            this._req = cmdRequest;
            cmdRequest._seq = "";
            String cmd = getCmd(cmdRequest._trcd, cmdRequest._keys);
            long jCurrentTimeMillis = System.currentTimeMillis();
            this._stime = jCurrentTimeMillis;
            this._thtime = jCurrentTimeMillis + 2000;
            BluetoothControl.sendCfg(cmd);
            this._cmdlock.unlock();
            return;
        }
        if (cmdRequest._hb != null) {
            cmdRequest._hb.sendEmptyMessage(0);
        }
    }

    @Override // com.hyll.ble.IBleCmd
    public void sendValid() {
        int i2 = btmode;
        if (i2 < 3 && i2 != 0) {
            BluetoothControl.sendCfg(cmdValid());
            gsi++;
        } else if (BluetoothControl.connState() == 2) {
            btmode = 1;
            BluetoothControl.sendCfg(cmdValid());
            gsi++;
        }
    }

    @Override // com.hyll.ble.IBleCmd
    public void setConnect(boolean z) {
        this._rtime = 0L;
        if (!z) {
            btmode = 0;
            clear();
            UtilsField.updateBtSt();
        } else {
            btmode = 3;
            this._bleunlocked = 0L;
            checkThread();
            UtilsField.updateBtSt();
        }
    }

    @Override // com.hyll.ble.IBleCmd
    public synchronized boolean onRecvice(String str) {
        this.buf += str;
        Log.e("obd", str);
        this._rtime = System.currentTimeMillis();
        if (this._nQBD == 61 && this.buf.indexOf("ATPOWERO") >= 0) {
            this._nQBD = 66L;
        }
        TreeNode treeNodeCurdev = UtilsField.curdev();
        if (treeNodeCurdev != null) {
            treeNodeCurdev.set("obdble", "1");
        }
        while (this.buf.length() > 2) {
            if (this.mlen == 0) {
                while (this.buf.length() >= 6 && !this.buf.substring(0, 3).equals("BD$") && !this.buf.substring(0, 3).equals("#AT")) {
                    this.buf = this.buf.substring(2);
                }
                if (this.buf.length() < 6) {
                    return false;
                }
                this.mlen = 190;
            }
            if (this.mlen > 0) {
                int iIndexOf = this.buf.indexOf("\r\n");
                if (iIndexOf <= 0) {
                    return false;
                }
                this.mlen = iIndexOf + 2;
                onMessage();
                this.mlen = 0;
            }
        }
        return false;
    }

    public void parserStatusFault(IBleCmd.BtMsg btMsg) throws NumberFormatException {
        System.currentTimeMillis();
        TreeNode treeNodeCurdev = UtilsField.curdev();
        if (treeNodeCurdev == null) {
            return;
        }
        treeNodeCurdev.set("obdble", "1");
        TreeNode treeNodeNode = treeNodeCurdev.node("lloc");
        String[] strArrSplit = btMsg.pack.substring(0, btMsg.pack.length() - 2).split(":");
        if (strArrSplit.length > 1) {
            String[] strArrSplit2 = strArrSplit[1].split(",");
            if (strArrSplit2.length > 1) {
                treeNodeNode.set("obd.fault", "");
                treeNodeNode.set("obd.fcount", "0");
                if (strArrSplit2[0].isEmpty()) {
                    return;
                }
                try {
                    int i2 = Integer.parseInt(strArrSplit2[0]);
                    if (i2 > 0) {
                        String[] strArrSplit3 = strArrSplit2[1].split(a.n);
                        treeNodeNode.set("obd.fault", "");
                        treeNodeNode.set("obd.fcount", i2 + "");
                        for (String str : strArrSplit3) {
                            treeNodeNode.set("obd.fault." + str, "");
                        }
                        return;
                    }
                    return;
                } catch (Exception unused) {
                    return;
                }
            }
            treeNodeNode.set("obd.fault", "");
            treeNodeNode.set("obd.fcount", "0");
        }
    }

    /*  JADX ERROR: JadxRuntimeException in pass: RegionMakerVisitor
        jadx.core.utils.exceptions.JadxRuntimeException: Failed to find switch 'out' block (already processed)
        	at jadx.core.dex.visitors.regions.maker.SwitchRegionMaker.calcSwitchOut(SwitchRegionMaker.java:200)
        	at jadx.core.dex.visitors.regions.maker.SwitchRegionMaker.process(SwitchRegionMaker.java:61)
        	at jadx.core.dex.visitors.regions.maker.RegionMaker.traverse(RegionMaker.java:112)
        	at jadx.core.dex.visitors.regions.maker.RegionMaker.makeRegion(RegionMaker.java:66)
        	at jadx.core.dex.visitors.regions.maker.IfRegionMaker.process(IfRegionMaker.java:95)
        	at jadx.core.dex.visitors.regions.maker.RegionMaker.traverse(RegionMaker.java:106)
        	at jadx.core.dex.visitors.regions.maker.RegionMaker.makeRegion(RegionMaker.java:66)
        	at jadx.core.dex.visitors.regions.maker.IfRegionMaker.process(IfRegionMaker.java:101)
        	at jadx.core.dex.visitors.regions.maker.RegionMaker.traverse(RegionMaker.java:106)
        	at jadx.core.dex.visitors.regions.maker.RegionMaker.makeRegion(RegionMaker.java:66)
        	at jadx.core.dex.visitors.regions.maker.IfRegionMaker.process(IfRegionMaker.java:95)
        	at jadx.core.dex.visitors.regions.maker.RegionMaker.traverse(RegionMaker.java:106)
        	at jadx.core.dex.visitors.regions.maker.RegionMaker.makeRegion(RegionMaker.java:66)
        	at jadx.core.dex.visitors.regions.maker.IfRegionMaker.process(IfRegionMaker.java:95)
        	at jadx.core.dex.visitors.regions.maker.RegionMaker.traverse(RegionMaker.java:106)
        	at jadx.core.dex.visitors.regions.maker.RegionMaker.makeRegion(RegionMaker.java:66)
        	at jadx.core.dex.visitors.regions.maker.IfRegionMaker.process(IfRegionMaker.java:95)
        	at jadx.core.dex.visitors.regions.maker.RegionMaker.traverse(RegionMaker.java:106)
        	at jadx.core.dex.visitors.regions.maker.RegionMaker.makeRegion(RegionMaker.java:66)
        	at jadx.core.dex.visitors.regions.maker.IfRegionMaker.process(IfRegionMaker.java:95)
        	at jadx.core.dex.visitors.regions.maker.RegionMaker.traverse(RegionMaker.java:106)
        	at jadx.core.dex.visitors.regions.maker.RegionMaker.makeRegion(RegionMaker.java:66)
        	at jadx.core.dex.visitors.regions.maker.IfRegionMaker.process(IfRegionMaker.java:95)
        	at jadx.core.dex.visitors.regions.maker.RegionMaker.traverse(RegionMaker.java:106)
        	at jadx.core.dex.visitors.regions.maker.RegionMaker.makeRegion(RegionMaker.java:66)
        	at jadx.core.dex.visitors.regions.maker.IfRegionMaker.process(IfRegionMaker.java:95)
        	at jadx.core.dex.visitors.regions.maker.RegionMaker.traverse(RegionMaker.java:106)
        	at jadx.core.dex.visitors.regions.maker.RegionMaker.makeRegion(RegionMaker.java:66)
        	at jadx.core.dex.visitors.regions.maker.IfRegionMaker.process(IfRegionMaker.java:95)
        	at jadx.core.dex.visitors.regions.maker.RegionMaker.traverse(RegionMaker.java:106)
        	at jadx.core.dex.visitors.regions.maker.RegionMaker.makeRegion(RegionMaker.java:66)
        	at jadx.core.dex.visitors.regions.maker.IfRegionMaker.process(IfRegionMaker.java:95)
        	at jadx.core.dex.visitors.regions.maker.RegionMaker.traverse(RegionMaker.java:106)
        	at jadx.core.dex.visitors.regions.maker.RegionMaker.makeRegion(RegionMaker.java:66)
        	at jadx.core.dex.visitors.regions.maker.IfRegionMaker.process(IfRegionMaker.java:95)
        	at jadx.core.dex.visitors.regions.maker.RegionMaker.traverse(RegionMaker.java:106)
        	at jadx.core.dex.visitors.regions.maker.RegionMaker.makeRegion(RegionMaker.java:66)
        	at jadx.core.dex.visitors.regions.maker.LoopRegionMaker.process(LoopRegionMaker.java:124)
        	at jadx.core.dex.visitors.regions.maker.RegionMaker.traverse(RegionMaker.java:89)
        	at jadx.core.dex.visitors.regions.maker.RegionMaker.makeRegion(RegionMaker.java:66)
        	at jadx.core.dex.visitors.regions.maker.IfRegionMaker.process(IfRegionMaker.java:101)
        	at jadx.core.dex.visitors.regions.maker.RegionMaker.traverse(RegionMaker.java:106)
        	at jadx.core.dex.visitors.regions.maker.RegionMaker.makeRegion(RegionMaker.java:66)
        	at jadx.core.dex.visitors.regions.maker.IfRegionMaker.process(IfRegionMaker.java:95)
        	at jadx.core.dex.visitors.regions.maker.RegionMaker.traverse(RegionMaker.java:106)
        	at jadx.core.dex.visitors.regions.maker.RegionMaker.makeRegion(RegionMaker.java:66)
        	at jadx.core.dex.visitors.regions.maker.IfRegionMaker.process(IfRegionMaker.java:95)
        	at jadx.core.dex.visitors.regions.maker.RegionMaker.traverse(RegionMaker.java:106)
        	at jadx.core.dex.visitors.regions.maker.RegionMaker.makeRegion(RegionMaker.java:66)
        	at jadx.core.dex.visitors.regions.maker.IfRegionMaker.process(IfRegionMaker.java:101)
        	at jadx.core.dex.visitors.regions.maker.RegionMaker.traverse(RegionMaker.java:106)
        	at jadx.core.dex.visitors.regions.maker.RegionMaker.makeRegion(RegionMaker.java:66)
        	at jadx.core.dex.visitors.regions.maker.RegionMaker.makeMthRegion(RegionMaker.java:48)
        	at jadx.core.dex.visitors.regions.RegionMakerVisitor.visit(RegionMakerVisitor.java:25)
        */
    public void parserStatus61(com.hyll.ble.IBleCmd.BtMsg r21) throws java.lang.NumberFormatException {
        /*
            Method dump skipped, instructions count: 1022
            To view this dump change 'Code comments level' option to 'DEBUG'
        */
        throw new UnsupportedOperationException("Method not decompiled: com.hyll.ble.BleObdXya.parserStatus61(com.hyll.ble.IBleCmd$BtMsg):void");
    }

    public void onMessage() throws NumberFormatException {
        IBleCmd.BtMsg btMsg = new IBleCmd.BtMsg();
        if (getResponse(btMsg)) {
            Log.e("obd", btMsg.pack);
            if (btMsg.pack.length() < 10) {
                return;
            }
            if (btMsg.pack.substring(0, 6).equals("#ATDTC")) {
                parserStatusFault(btMsg);
            } else {
                parserStatus61(btMsg);
            }
        }
    }

    @Override // com.hyll.ble.IBleCmd
    public boolean getResponse(IBleCmd.BtMsg btMsg) {
        int length = this.buf.length();
        int i2 = this.mlen;
        if (length < i2) {
            return false;
        }
        String strSubstring = this.buf.substring(0, i2);
        this.buf = this.buf.substring(this.mlen);
        this.mlen = 0;
        return parseMsg(strSubstring, btMsg);
    }

    public boolean parseMsg(String str, IBleCmd.BtMsg btMsg) {
        btMsg.pack = str;
        Log.e("obdble", btMsg.pack);
        return true;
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
        this._validseq++;
        System.currentTimeMillis();
    }

    public String getCmd(String str, String str2, boolean z) throws BadPaddingException, NoSuchPaddingException, IllegalBlockSizeException, NoSuchAlgorithmException, InvalidKeyException {
        String str3;
        String str4;
        String strBtkey;
        UtilsField.btkey(null);
        int i2 = gsSequence + 1;
        gsSequence = i2;
        if (i2 > 255) {
            gsSequence = 0;
        }
        String strSubstring = (str2 + "0000000000000000000000000000").substring(0, 28);
        CmdRequest cmdRequest = this._req;
        if (cmdRequest != null && cmdRequest._seq.isEmpty()) {
            this._req._seq = String.format("%02X", Integer.valueOf(gsSequence));
        }
        if (z) {
            str3 = btmode < 3 ? String.format("FF%02X11%s%02X%s", 18, str, Integer.valueOf(gsSequence), strSubstring) : String.format("FF%02X12%s%02X%s", 18, str, Integer.valueOf(gsSequence), strSubstring);
        } else {
            str3 = String.format("FF%02X00%s%02X%s", 18, str, Integer.valueOf(gsSequence), strSubstring);
        }
        LogManager.i("EXTRA_DATA BLE Send", str3, new Object[0]);
        int i3 = 0;
        for (char c : Hex.hex2char(str3)) {
            i3 += c;
        }
        int i4 = i3 % 256;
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
        return String.format("%s%02X", str4, Integer.valueOf(i4));
    }

    public String cmdTimer() {
        return getCmd("34", "", btencode);
    }

    public void sendTimer() {
        BluetoothControl.sendCfg(cmdTimer());
    }

    public String cmdValid() {
        if (btrand.length() != 32) {
            btrandkey = "" + System.currentTimeMillis() + ((int) (System.currentTimeMillis() / 123456)) + ((int) (System.currentTimeMillis() / 1234567)) + ((int) (System.currentTimeMillis() / 12345678));
            String str = btrandkey + "00000000000000000000000000000000";
            btrandkey = str;
            btrandkey = str.substring(0, 28);
            btrand = btrandkey + "FFFF";
        }
        return getCmd("31", btrandkey, btencode);
    }

    public String cmdBeacon(String str) {
        return getCmd("36", str, btencode);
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
        return cmdUnLock("01000000");
    }

    @Override // com.hyll.ble.IBleCmd
    public String getCmd(String str, TreeNode treeNode) {
        if (str.equals("303130")) {
            return cmdTrunkOpen();
        }
        if (str.equals("303131")) {
            return cmdTrunkClose();
        }
        if (str.equals("303096")) {
            if (treeNode.get(UnLockController.MODE).equals("1")) {
                return getCmd(Constants.VIA_REPORT_TYPE_SET_AVATAR, "02000000", btencode);
            }
            return getCmd(Constants.VIA_REPORT_TYPE_SET_AVATAR, "00020000", btencode);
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
            return cmdStart("020000");
        }
        if (str.equals("303121")) {
            return cmdStart("030000");
        }
        if (str.equals("303122")) {
            return cmdStart("070000");
        }
        if (str.equals("303101")) {
            return cmdPainc();
        }
        if (str.equals("303103")) {
            return cmdStart("00004000");
        }
        if (str.equals("303098")) {
            if (treeNode.get(UnLockController.MODE).equals("1")) {
                return cmdLock("00010000");
            }
            return cmdUnLock("01000000");
        }
        if (str.equals("303110")) {
            return cmdLock("00010000");
        }
        if (str.equals("303111")) {
            return cmdLock("00050000");
        }
        if (str.equals("303115")) {
            return cmdUnLock("01000000");
        }
        if (str.equals("303116")) {
            return cmdUnLock("05000000");
        }
        if (str.equals("303112")) {
            return cmdBeacon("00010000");
        }
        if (str.equals("303117")) {
            return cmdBeacon("01000000");
        }
        if (str.equals("303132")) {
            return cmdStart("00040000");
        }
        if (str.equals("303133")) {
            return cmdStart("04000000");
        }
        if (str.equals("303310")) {
            return UtilsField.curdev() == null ? "" : getCmd("38", String.format("%04X", Integer.valueOf(Integer.parseInt("" + treeNode.getBoolStr("vibrate_enable") + treeNode.getBoolStr("vibrate_call") + treeNode.getBoolStr("vibrate_sms") + treeNode.getBoolStr("dooropen_enable") + treeNode.getBoolStr("dooropen_call") + treeNode.getBoolStr("dooropen_sms") + "00" + treeNode.getBoolStr("start_enable") + treeNode.getBoolStr("start_call") + treeNode.getBoolStr("start_sms") + treeNode.getBoolStr("") + treeNode.getBoolStr("telectrl") + treeNode.getBoolStr("slience") + treeNode.getBoolStr("voltlow") + treeNode.getBoolStr("taskstart"), 2))), btencode);
        }
        if (str.equals("303311")) {
            return getCmd("3A", String.format("%04X", Integer.valueOf(Integer.parseInt("" + treeNode.getBoolStr("start") + treeNode.getBoolStr("stop") + treeNode.getBoolStr("lock") + treeNode.getBoolStr("unlock") + treeNode.getBoolStr("notifylock") + treeNode.getBoolStr("notifydoor") + "0000000000", 2))), btencode);
        }
        if (str.equals("303301")) {
            return getCmd("39", ("03" + String.format(TimeModel.ZERO_LEADING_NUMBER_FORMAT, Integer.valueOf(treeNode.get("passwd").length()))) + Hex.bytesToHexString(treeNode.get("passwd").getBytes()), btencode);
        }
        if (str.equals("303321")) {
            return getCmd("39", ("01" + String.format(TimeModel.ZERO_LEADING_NUMBER_FORMAT, Integer.valueOf(treeNode.get("drv_phone").length()))) + Hex.bytesToHexString(treeNode.get("drv_phone").getBytes()), btencode);
        }
        if (str.equals("303322")) {
            return getCmd("39", ("01" + String.format(TimeModel.ZERO_LEADING_NUMBER_FORMAT, Integer.valueOf(treeNode.get("ctlphone1").length()))) + Hex.bytesToHexString(treeNode.get("ctlphone1").getBytes()), btencode);
        }
        if (str.equals("303323")) {
            return getCmd("39", ("02" + String.format(TimeModel.ZERO_LEADING_NUMBER_FORMAT, Integer.valueOf(treeNode.get("ctlphone2").length()))) + Hex.bytesToHexString(treeNode.get("ctlphone2").getBytes()), btencode);
        }
        if (str.equals("303331")) {
            return getCmd("38", (("01" + String.format(TimeModel.ZERO_LEADING_NUMBER_FORMAT, Integer.valueOf(treeNode.get("idx").length()))) + Hex.bytesToHexString((treeNode.get("pname") + "000").getBytes()).substring(0, 6)) + Password.encode(treeNode.get("paswd")).substring(0, 8), btencode);
        }
        if (str.equals("303332")) {
            return getCmd("38", "02" + String.format(TimeModel.ZERO_LEADING_NUMBER_FORMAT, Integer.valueOf(treeNode.get("idx").length())), btencode);
        }
        if (str.equals("303333")) {
            return getCmd("38", "0300" + Password.encode(UtilsUUID.getClientSSN()).substring(0, 7), btencode);
        }
        return str.equals("303333") ? getCmd("38", "0400" + Password.encode(treeNode.get("paswd")).substring(0, 13), btencode) : "";
    }

    @Override // com.hyll.ble.IBleCmd
    public int sendBleUnlock() {
        if (!UtilsField.isBlePke()) {
            return 0;
        }
        long jCurrentTimeMillis = System.currentTimeMillis();
        if (!Shake.isScreenOn() || this._bleunlocked != 0 || jCurrentTimeMillis - this._lstime <= 900) {
            return -1;
        }
        this._lstime = jCurrentTimeMillis;
        BLESend.BleForceUnlock();
        this._bleunlocked = 1L;
        return 0;
    }

    @Override // com.hyll.ble.IBleCmd
    public int bleShake() {
        TreeNode treeNodeCurdev = UtilsField.curdev();
        if (treeNodeCurdev != null && BLESend.isValid() && UtilsField.isShake()) {
            if (treeNodeCurdev.getInt("lloc.lockst") > 0) {
                treeNodeCurdev.set("lloc.lockst", "0");
                BLESend.Unlock();
                MediaUtil.onMP("shake", MyApplication.getInstance(), 1);
                ControllerHelper.sendUpdate(0, null);
            } else {
                BLESend.Lock();
                treeNodeCurdev.set("lloc.lockst", "1");
                MediaUtil.onMP("shake", MyApplication.getInstance(), 1);
                ControllerHelper.sendUpdate(0, null);
            }
        }
        return 1;
    }
}
