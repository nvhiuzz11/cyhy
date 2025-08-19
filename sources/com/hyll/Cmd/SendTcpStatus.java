package com.hyll.Cmd;

import android.os.Handler;
import android.os.Looper;
import android.os.Message;
import android.util.Log;
import com.hyll.Activity.MainActivity;
import com.hyll.Cmd.IAction;
import com.hyll.Controller.ControllerHelper;
import com.hyll.Utils.ErrorCode;
import com.hyll.Utils.MediaUtil;
import com.hyll.Utils.MyApplication;
import com.hyll.Utils.SpUtil;
import com.hyll.Utils.TreeJson;
import com.hyll.Utils.TreeNode;
import com.hyll.Utils.UtilsApp;
import com.hyll.Utils.UtilsField;
import com.hyll.Utils.UtilsNotification;
import com.hyll.ble.BLESend;
import com.hyll.ble.BluetoothControl;
import java.util.Iterator;
import java.util.Map;
import java.util.TreeMap;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;

/* loaded from: classes2.dex */
public class SendTcpStatus implements ICommand {
    static String _carst;
    static String _dor;
    static String _eng;
    static String _lck;
    static Lock _lock;
    static String _trk;
    static String _wnd;
    protected IAction.Delegate _call;
    TreeNode _cfg;
    int _mode;
    int _slot;
    public Handler hCall = new Handler(Looper.getMainLooper()) { // from class: com.hyll.Cmd.SendTcpStatus.1
        @Override // android.os.Handler
        public void handleMessage(Message message) {
            SendTcpStatus._lock.lock();
            if (message.arg1 == 0) {
                CmdRequest cmdRequest = (CmdRequest) message.obj;
                if (cmdRequest._rsp.length() > 0) {
                    SendTcpStatus.onMsg(cmdRequest);
                }
            }
            SendTcpStatus._lock.unlock();
        }
    };
    static TreeNode tree = new TreeNode();
    static String _cact = "";
    static long _csdt = 0;
    static long _sdt = 0;
    static long _btvst = 0;
    static ConnTcpStatus _conn = new ConnTcpStatus();
    static SendTcpStatus _send = new SendTcpStatus();
    static String _tid = "";
    static String _ssk = "";
    static int _test = 0;
    private static Lock _msglock = new ReentrantLock();
    private static Map<String, CmdRequest> _stlst = new TreeMap();
    static Map<String, String> _lscmd = new TreeMap();
    static Map<String, Long> _lsnoti = new TreeMap();
    public static Handler hMsg = new Handler(Looper.getMainLooper()) { // from class: com.hyll.Cmd.SendTcpStatus.5
        @Override // android.os.Handler
        public void handleMessage(Message message) {
            if (message.arg1 == 0) {
                String str = (String) message.obj;
                SendTcpStatus._msglock.lock();
                CmdRequest cmdRequest = (CmdRequest) SendTcpStatus._stlst.get(str);
                SendTcpStatus._stlst.remove(str);
                SendTcpStatus._msglock.unlock();
                if (cmdRequest != null) {
                    SendTcpStatus.onStatus(cmdRequest._trecv);
                    Log.i("tcpstmsg", "upd " + str);
                } else {
                    Log.i("tcpstmsg", "del " + str);
                }
            }
        }
    };

    @Override // com.hyll.Cmd.ICommand
    public void setDelegate(IAction.Delegate delegate) {
    }

    @Override // com.hyll.Cmd.ICommand, com.hyll.Cmd.IAction
    public String type() {
        return "cmdtcp";
    }

    public static boolean isConnect() {
        if (UtilsField.bleMode()) {
            return true;
        }
        ConnTcpStatus connTcpStatus = _conn;
        if (connTcpStatus == null) {
            return false;
        }
        return connTcpStatus.checkConnect();
    }

    public static void checkConnect(long j) {
        ConnTcpStatus connTcpStatus;
        if (UtilsField.bleMode()) {
            return;
        }
        if (UtilsField.login() > 0) {
            if (!UtilsField.ssk().equals(_ssk) || (connTcpStatus = _conn) == null) {
                runUpdateStateDo();
                return;
            } else {
                if (connTcpStatus.checkConnect()) {
                    return;
                }
                runUpdateStateDo();
                return;
            }
        }
        _conn.close();
    }

    public static void runUpdateStateDo() {
        final TreeNode treeNode = new TreeNode();
        TreeNode treeNodeDevices = UtilsField.devices();
        if (UtilsField.bleMode() || treeNodeDevices == null) {
            return;
        }
        TreeNode treeNodeNode = treeNode.node("listen");
        Iterator<String> it = treeNodeDevices.enumerator(-1).iterator();
        boolean z = false;
        while (it.hasNext()) {
            TreeNode treeNodeNode2 = treeNodeDevices.node(it.next());
            if (!treeNodeNode2.get("tid").isEmpty()) {
                if (treeNodeNode2.get("lloc.sdt").isEmpty()) {
                    treeNodeNode.set(treeNodeNode2.get("tid"), "1");
                } else {
                    treeNodeNode.set(treeNodeNode2.get("tid"), "1");
                }
                z = true;
            }
        }
        if (z) {
            _ssk = UtilsField.ssk();
            final TreeNode treeNodeNode3 = UtilsApp.gsAppCfg().node("actions.device.devstpush");
            treeNodeNode3.set("code", "202110");
            if (MainActivity._mainAct != null) {
                try {
                    MainActivity._mainAct.runOnUiThread(new Runnable() { // from class: com.hyll.Cmd.SendTcpStatus.2
                        @Override // java.lang.Runnable
                        public void run() {
                            SendTcpStatus._send.send("202110", treeNodeNode3, treeNode, -1, -1, -1);
                        }
                    });
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        }
    }

    /* JADX WARN: Removed duplicated region for block: B:31:0x00e5  */
    @Override // com.hyll.Cmd.ICommand
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct code enable 'Show inconsistent code' option in preferences
    */
    public int send(java.lang.String r17, com.hyll.Utils.TreeNode r18, com.hyll.Utils.TreeNode r19, int r20, int r21, int r22) {
        /*
            Method dump skipped, instructions count: 386
            To view this dump change 'Code comments level' option to 'DEBUG'
        */
        throw new UnsupportedOperationException("Method not decompiled: com.hyll.Cmd.SendTcpStatus.send(java.lang.String, com.hyll.Utils.TreeNode, com.hyll.Utils.TreeNode, int, int, int):int");
    }

    @Override // com.hyll.Cmd.ICommand
    public void onRequestCompleted(int i, String str) {
        IAction.Delegate delegate = this._call;
        if (delegate != null) {
            delegate.finishExecute(i, tree);
        }
    }

    public static void addMsg(CmdRequest cmdRequest) {
        String str = "100140";
        try {
            CmdRequest cmdRequest2 = new CmdRequest();
            long jCurrentTimeMillis = System.currentTimeMillis();
            cmdRequest2._trecv = new TreeNode();
            if (TreeJson.parse(cmdRequest2._trecv, cmdRequest._rsp)) {
                cmdRequest2._trecv.set("req_rsp", "1");
                String str2 = cmdRequest2._trecv.get("sys_head.code");
                String str3 = cmdRequest2._trecv.get("sys_head.ret_code");
                TreeNode treeNodeNode = cmdRequest2._trecv.node("body");
                if (!str2.equals("100140")) {
                    str = str2;
                }
                String str4 = _lscmd.get(str3 + treeNodeNode.get("tid"));
                if (str4 != null && str4.equals(cmdRequest._rsp)) {
                    Log.e("lzhback", "skip msg");
                    return;
                }
                if (str3.equals(ErrorCode.SUCCESS)) {
                    if (!str.isEmpty() && !str.equals("203100") && !str.equals("202110")) {
                        if (str.equals("301000")) {
                            UtilsNotification.send(treeNodeNode);
                            return;
                        } else {
                            CmdTransfer.checkNotify(cmdRequest2._trecv);
                            ControllerHelper.onNotify(UtilsApp.gsSwap(), cmdRequest2._trecv);
                            return;
                        }
                    }
                    if (!treeNodeNode.get("noti_code").isEmpty()) {
                        Log.e("noti_code", treeNodeNode.get("noti_code"));
                        String str5 = treeNodeNode.get("noti_code");
                        if (_lsnoti.get(str5) != null) {
                            if (jCurrentTimeMillis - _lsnoti.get(str5).longValue() > 2500) {
                                if (str5.startsWith("TE")) {
                                    MediaUtil.onError(str5);
                                } else {
                                    MediaUtil.onSuccess(str5);
                                }
                            } else {
                                Log.e("lzhback", "skip noti");
                            }
                        } else if (str5.startsWith("TE")) {
                            MediaUtil.onError(str5);
                        } else {
                            MediaUtil.onSuccess(str5);
                        }
                        _lsnoti.put(str5, Long.valueOf(jCurrentTimeMillis));
                    }
                    if (!cmdRequest2._trecv.get("body.gsmol").isEmpty()) {
                        _msglock.lock();
                        _stlst.put(cmdRequest2._trecv.get("body.tid"), cmdRequest2);
                        _msglock.unlock();
                        Message message = new Message();
                        message.obj = cmdRequest2._trecv.get("body.tid");
                        message.arg1 = 0;
                        Log.i("tcpstmsg", "send " + cmdRequest2._trecv.get("body.tid"));
                        hMsg.sendMessageDelayed(message, 80L);
                    }
                    CmdTransfer.checkResp(cmdRequest2._trecv);
                    return;
                }
                String str6 = cmdRequest2._trecv.get("body.ssk");
                String strSsk = UtilsField.ssk();
                if (str6.isEmpty() || !str6.equals(strSsk)) {
                    return;
                }
                MainActivity._mainAct.runOnUiThread(new Runnable() { // from class: com.hyll.Cmd.SendTcpStatus.3
                    @Override // java.lang.Runnable
                    public void run() {
                        UtilsField.clear();
                        UtilsField.setLogin2(-1);
                        SpUtil.getInstance().setLogin(UtilsField.runtime());
                        BluetoothControl.disconnect();
                        SendAction.login();
                    }
                });
            }
        } catch (Exception unused) {
        }
    }

    public static void addMsg(String str) {
        try {
            CmdRequest cmdRequest = new CmdRequest();
            long jCurrentTimeMillis = System.currentTimeMillis();
            cmdRequest._trecv = new TreeNode();
            if (TreeJson.parse(cmdRequest._trecv, str)) {
                cmdRequest._trecv.set("req_rsp", "1");
                String str2 = cmdRequest._trecv.get("sys_head.code");
                String str3 = cmdRequest._trecv.get("sys_head.ret_code");
                TreeNode treeNodeNode = cmdRequest._trecv.node("body");
                String str4 = _lscmd.get(str3 + treeNodeNode.get("tid"));
                if (str4 != null && str4.equals(str)) {
                    Log.e("lzhback", "skip msg");
                    return;
                }
                _lscmd.put(str3, str);
                if (str3.equals(ErrorCode.SUCCESS)) {
                    if (!str2.isEmpty() && !str2.equals("203100") && !str2.equals("202110")) {
                        if (str2.equals("301000")) {
                            UtilsNotification.send(treeNodeNode);
                            return;
                        } else {
                            CmdTransfer.checkNotify(cmdRequest._trecv);
                            ControllerHelper.onNotify(UtilsApp.gsSwap(), cmdRequest._trecv);
                            return;
                        }
                    }
                    if (treeNodeNode.get("noti_code").isEmpty()) {
                        return;
                    }
                    Log.e("noti_code", treeNodeNode.get("noti_code"));
                    String str5 = treeNodeNode.get("noti_code");
                    if (_lsnoti.get(str5) != null) {
                        if (jCurrentTimeMillis - _lsnoti.get(str5).longValue() > 2500) {
                            if (str5.startsWith("TE")) {
                                MediaUtil.onError(str5);
                            } else {
                                MediaUtil.onSuccess(str5);
                            }
                        } else {
                            Log.e("lzhback", "skip noti");
                        }
                    } else if (str5.startsWith("TE")) {
                        MediaUtil.onError(str5);
                    } else {
                        MediaUtil.onSuccess(str5);
                    }
                    _lsnoti.put(str5, Long.valueOf(jCurrentTimeMillis));
                    return;
                }
                String str6 = cmdRequest._trecv.get("body.ssk");
                String strSsk = UtilsField.ssk();
                if (str6.isEmpty() || !str6.equals(strSsk)) {
                    return;
                }
                MainActivity._mainAct.runOnUiThread(new Runnable() { // from class: com.hyll.Cmd.SendTcpStatus.4
                    @Override // java.lang.Runnable
                    public void run() {
                        UtilsField.clear();
                        UtilsField.setLogin2(-1);
                        SpUtil.getInstance().setLogin(UtilsField.runtime());
                        BluetoothControl.disconnect();
                        SendAction.login();
                    }
                });
            }
        } catch (Exception unused) {
        }
    }

    public static void onMsg(CmdRequest cmdRequest) {
        if (cmdRequest._rsp.length() > 0) {
            Log.e("lzhlog", "SendTcpStatus");
            tree.clear();
            if (TreeJson.parse(tree, cmdRequest._rsp)) {
                tree.set("req_rsp", "1");
                String str = tree.get("sys_head.txncode");
                String str2 = tree.get("sys_head.ret_code");
                if (str.isEmpty() || str.equals("203100")) {
                    if (str2.compareTo(ErrorCode.SUCCESS) == 0 && !tree.get("body.gsmol").isEmpty()) {
                        onStatus(tree);
                        return;
                    }
                    String str3 = tree.get("body.ssk");
                    if (str3.isEmpty() || !str3.equals(UtilsField.ssk())) {
                        return;
                    }
                    MainActivity._mainAct.runOnUiThread(new Runnable() { // from class: com.hyll.Cmd.SendTcpStatus.6
                        @Override // java.lang.Runnable
                        public void run() {
                            UtilsField.clear();
                            UtilsField.setLogin2(-1);
                            SpUtil.getInstance().setLogin(UtilsField.runtime());
                            BluetoothControl.disconnect();
                            SendAction.login();
                        }
                    });
                    return;
                }
                if (str.equals("301000")) {
                    UtilsNotification.send(tree.node("body"));
                }
            }
        }
    }

    public static void onStatus(TreeNode treeNode) {
        if (UtilsField.curdev() == null || treeNode.get("body.tid").isEmpty()) {
            return;
        }
        onStatusRsp(treeNode.node("body"));
    }

    public static void onStatusRsp(TreeNode treeNode) {
        TreeNode device;
        TreeNode device2;
        String str = treeNode.get("tid");
        if (str.isEmpty() || (device = UtilsField.getDevice(str)) == null) {
            return;
        }
        String str2 = UtilsApp.gsAppCfg().get("lock_field");
        if (!str2.isEmpty()) {
            treeNode.erase(str2);
            Log.e("lock_field", str2);
        }
        String str3 = device.get("dtype");
        if (str3.length() < 5 || !str3.substring(0, 2).equals("OF")) {
            if (BLESend.isValid() && treeNode.get("tid").equals(UtilsField.tid()) && !str3.startsWith("WC")) {
                String str4 = device.get("lloc.vst");
                TreeNode treeNodeNode = device.node("lloc");
                if (str4.length() == 16 && treeNode.get("vst").length() == 16) {
                    treeNodeNode.set("vst", str4.substring(0, 4) + treeNode.get("vst").substring(4, 6) + str4.substring(6));
                }
                if (!UtilsApp.gsAppCfg().get("lock_field").isEmpty()) {
                    treeNode.erase(UtilsApp.gsAppCfg().get("lock_field"));
                }
                treeNodeNode.set("gsmol", "1");
                treeNodeNode.set("gpsol", treeNode.get("gpsol"));
                treeNodeNode.set("sdt", treeNode.get("sdt"));
                treeNodeNode.set("tdt", treeNode.get("tdt"));
                treeNodeNode.set("lat", treeNode.get("lat"));
                treeNodeNode.set("lng", treeNode.get("lng"));
                treeNodeNode.set("dir", treeNode.get("dir"));
                treeNodeNode.set("temp", treeNode.get("temp"));
                treeNodeNode.set("temp", treeNode.get("temp"));
                treeNodeNode.set("gpsol", treeNode.get("gpsol"));
                if (str3.startsWith("XY")) {
                    treeNode.set("speed", treeNodeNode.get("speed"));
                    treeNode.set("mileage", treeNodeNode.get("mileage"));
                    treeNode.set("volt", treeNodeNode.get("volt"));
                    treeNode.set("power", treeNodeNode.get("power"));
                } else {
                    treeNodeNode.set("speed", treeNode.get("speed"));
                    treeNodeNode.set("mileage", treeNode.get("mileage"));
                    treeNodeNode.set("volt", treeNode.get("volt"));
                    treeNodeNode.set("power", treeNode.get("power"));
                }
                if (!str3.startsWith("CY") && !treeNode.get("aircond").isEmpty()) {
                    treeNodeNode.set("aircond", treeNode.get("aircond"));
                }
                if (str3.contains("AS")) {
                    String str5 = treeNodeNode.get("carst");
                    treeNodeNode.set("vst", treeNode.get("vst"));
                    UtilsField.parseVstStatus(treeNodeNode);
                    treeNodeNode.set("carst", str5);
                }
                UtilsField.sendUpdate(0, null);
                return;
            }
            if (!BLESend.isObdConn()) {
                if (((device.getLong("lloc.bdt") / 1000) + 10) - treeNode.getLong("sdt") > 0) {
                    return;
                }
                UtilsField.parseStatus(treeNode);
                UtilsField.updateDevStatus(treeNode);
                if (UtilsApp.gsAppCfg().get("application.sys.skip_media").equals("1") || (device2 = UtilsField.getDevice(treeNode.get("tid"))) == null) {
                    return;
                }
                TreeNode treeNodeNode2 = device2.node("lloc");
                checkStatus(device2, treeNodeNode2);
                Log.i("lzhstatus rsp", UtilsField.getTid(treeNodeNode2) + " " + treeNodeNode2.get("vst"));
                return;
            }
            TreeNode treeNodeNode3 = device.node("lloc");
            for (String str6 : treeNodeNode3.enumerator(-1)) {
                if (str6.length() > 3) {
                    if (str6.substring(0, 2).equals("o_")) {
                        treeNode.set(str6, treeNodeNode3.get(str6));
                    }
                }
            }
            String str7 = device.get("lloc.vst");
            if (str7.length() == 16 && treeNode.get("vst").length() == 16) {
                treeNodeNode3.set("vst", str7.substring(0, 4) + "20" + str7.substring(6));
            }
            treeNode.set("speed", treeNodeNode3.get("speed"));
            treeNode.set("mileage", treeNodeNode3.get("mileage"));
            UtilsField.parseStatus(treeNode);
            UtilsField.updateDevStatus(treeNode);
            TreeNode device3 = UtilsField.getDevice(treeNode.get("tid"));
            TreeNode treeNodeNode4 = device3.node("lloc");
            checkStatus(device3, treeNodeNode4);
            Log.i("lzhstatus rsp", UtilsField.getTid(treeNodeNode4) + " " + treeNodeNode4.get("vst"));
        }
    }

    public static void onStatusBt(final TreeNode treeNode) {
        MyApplication.postRunable(new Runnable() { // from class: com.hyll.Cmd.SendTcpStatus.7
            @Override // java.lang.Runnable
            public void run() {
                SendTcpStatus.doStatusBt(treeNode);
            }
        });
    }

    public static void doStatusBt(TreeNode treeNode) {
        TreeNode treeNodeCurdev = UtilsField.curdev();
        if (treeNodeCurdev == null || treeNode == null) {
            return;
        }
        if (treeNode.get("tid").isEmpty()) {
            if (treeNodeCurdev.get("tid").isEmpty()) {
                return;
            } else {
                treeNode.set("tid", treeNodeCurdev.get("tid"));
            }
        }
        TreeNode treeNodeNode = treeNodeCurdev.node("lloc");
        _btvst = System.currentTimeMillis();
        treeNodeNode.copy(treeNode);
        TreeNode treeNodeNode2 = treeNodeCurdev.node("lloc");
        treeNodeNode.set("bdt", _btvst + "");
        treeNodeNode2.set("btst", "1");
        checkStatus(treeNodeCurdev, treeNodeNode2);
        ControllerHelper.sendUpdate(0, null);
        Log.i("lzhstatus bt", UtilsField.getTid(treeNodeNode2) + " " + treeNodeNode2.get("vst"));
    }

    /* JADX WARN: Removed duplicated region for block: B:204:0x062c  */
    /* JADX WARN: Removed duplicated region for block: B:212:? A[RETURN, SYNTHETIC] */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct code enable 'Show inconsistent code' option in preferences
    */
    public static void checkStatus(com.hyll.Utils.TreeNode r28, com.hyll.Utils.TreeNode r29) {
        /*
            Method dump skipped, instructions count: 1620
            To view this dump change 'Code comments level' option to 'DEBUG'
        */
        throw new UnsupportedOperationException("Method not decompiled: com.hyll.Cmd.SendTcpStatus.checkStatus(com.hyll.Utils.TreeNode, com.hyll.Utils.TreeNode):void");
    }
}
