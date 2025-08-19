package com.hyll.Cmd;

import android.database.Cursor;
import android.os.Handler;
import android.os.Looper;
import android.os.Message;
import androidx.exifinterface.media.ExifInterface;
import com.autonavi.base.amap.mapcore.tools.GLMapStaticValue;
import com.hyll.Cmd.IAction;
import com.hyll.Utils.DbUtil;
import com.hyll.Utils.Distribute;
import com.hyll.Utils.ErrorCode;
import com.hyll.Utils.MyDatabaseHelper;
import com.hyll.Utils.Server;
import com.hyll.Utils.TreeJson;
import com.hyll.Utils.TreeNode;
import com.hyll.Utils.UtilsApp;
import com.hyll.Utils.UtilsField;
import com.hyll.ViewCreator.IViewCreator;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;

/* loaded from: classes2.dex */
public class ActionTrackSync implements IAction, IAction.Delegate, ICommand {
    protected static String[] _cmds;
    static float _dir;
    static double _lat;
    static double _lng;
    static int _retry;
    static int _spos;
    static long _tdt;
    protected TreeNode _cfg;
    protected IViewCreator _proc;
    protected int _slot;
    protected int _vid;
    protected TreeNode recv;
    static TreeNode _lcmd = new TreeNode();
    static int _seq = 1;
    static int _step = 0;
    private static Lock _lock = new ReentrantLock();
    static long _t = 0;
    CmdRequest _req = new CmdRequest();
    public Handler hCall = new Handler(Looper.getMainLooper()) { // from class: com.hyll.Cmd.ActionTrackSync.1
        @Override // android.os.Handler
        public void handleMessage(Message message) {
            if (ActionTrackSync.this.recv == null) {
                ActionTrackSync.this.recv = new TreeNode();
            } else {
                ActionTrackSync.this.recv.clear();
            }
            boolean z = false;
            try {
                if (message.arg1 == 0) {
                    CmdRequest cmdRequest = (CmdRequest) message.obj;
                    ActionTrackSync.this._req = cmdRequest;
                    ActionTrackSync.this._req._trecv = ActionTrackSync.this.recv;
                    if (cmdRequest._rsp.length() > 0 && TreeJson.parse(ActionTrackSync.this.recv, cmdRequest._rsp) && (ActionTrackSync.this.recv.get("sys_head.ret_code").equals(ErrorCode.SUCCESS) || ActionTrackSync.this.recv.get("sys_head.status").equals(ExifInterface.LATITUDE_SOUTH))) {
                        TreeNode treeNodeNode = ActionTrackSync.this.recv.node("body");
                        if (!treeNodeNode.get("skey").isEmpty()) {
                            if (DbUtil.getInstance().delGpsLog(treeNodeNode.get("skey")) > 0) {
                                z = true;
                            }
                        }
                    }
                }
            } catch (Exception e) {
                e.printStackTrace();
                CmdHelper.sendMessage(ActionTrackSync.this._slot, -1, null);
            }
            if (z) {
                ActionTrackSync.this.interSend();
            }
        }
    };

    @Override // com.hyll.Cmd.IAction.Delegate
    public void beginExecute(int i, TreeNode treeNode) {
    }

    @Override // com.hyll.Cmd.IAction.Delegate
    public void endExecute(int i, TreeNode treeNode) {
    }

    @Override // com.hyll.Cmd.IAction
    public void finish(TreeNode treeNode, TreeNode treeNode2) {
    }

    @Override // com.hyll.Cmd.ICommand
    public void onRequestCompleted(int i, String str) {
    }

    @Override // com.hyll.Cmd.ICommand
    public int send(String str, TreeNode treeNode, TreeNode treeNode2, int i, int i2, int i3) {
        return 0;
    }

    @Override // com.hyll.Cmd.ICommand
    public void setDelegate(IAction.Delegate delegate) {
    }

    @Override // com.hyll.Cmd.IAction
    public String type() {
        return "fldcmp";
    }

    public static void addPoint(double d, double d2, int i) {
        long jCurrentTimeMillis = System.currentTimeMillis() / 1000;
        if (UtilsApp.getAcct().get("work_order").equals("0")) {
            return;
        }
        if (jCurrentTimeMillis - _tdt >= 15 || Math.abs(i - _dir) >= 12.0f) {
            if (Math.abs(d - _lat) >= 1.0E-6d || Math.abs(d2 - _lng) >= 1.0E-6d) {
                _lat = d;
                _lng = d2;
                _dir = i;
                TreeNode treeNode = new TreeNode();
                treeNode.set("uid", UtilsField.uid());
                treeNode.set("lng", d2 + "");
                treeNode.set("lat", d + "");
                treeNode.set("dir", i + "");
                treeNode.set("tdt", jCurrentTimeMillis + "");
                treeNode.set("trcd", "311101");
                treeNode.set("distribute", Distribute.distribute());
                if (DbUtil.getInstance().addGpsLog(jCurrentTimeMillis + "", treeNode.toJson()) > 0) {
                    send();
                }
            }
        }
    }

    static int send() {
        long jCurrentTimeMillis = System.currentTimeMillis() / 1000;
        if (!_lock.tryLock() && jCurrentTimeMillis - _t < 60) {
            return -1;
        }
        _t = jCurrentTimeMillis;
        new ActionTrackSync().interSend();
        return 0;
    }

    void interSend() {
        try {
            Cursor cursorQuery = DbUtil.getDatabase().query(MyDatabaseHelper.TABLE_GPSLOG, new String[]{"skey", "val"}, null, null, null, null, "skey asc", "1");
            while (cursorQuery.moveToNext()) {
                String string = cursorQuery.getString(cursorQuery.getColumnIndex("val"));
                String string2 = cursorQuery.getString(cursorQuery.getColumnIndex("skey"));
                CmdRequest cmdRequest = new CmdRequest();
                cmdRequest._keys = new TreeNode();
                cmdRequest._keys.set("skey", string2);
                cmdRequest._cfg = null;
                cmdRequest._trcd = "311101";
                cmdRequest._slot = 0;
                cmdRequest._ret = GLMapStaticValue.MAPRENDER_CAN_STOP_AND_FULLSCREEN_RENDEROVER;
                cmdRequest._ip = Server.getIp();
                cmdRequest._domain = Server.getDomain();
                cmdRequest._domain2 = Server.getDomain2();
                cmdRequest._domain3 = Server.getDomain3();
                cmdRequest._port = Server.getPortTrack();
                cmdRequest._timeout = Server.getTimeout();
                cmdRequest._expire = System.currentTimeMillis() + cmdRequest._timeout;
                cmdRequest._mode = 0;
                cmdRequest._h = this.hCall;
                cmdRequest._req = string;
                if (cmdRequest._req.isEmpty()) {
                    _lock.unlock();
                    return;
                } else {
                    ConnTcpTrack.putRequest(cmdRequest, null);
                    this._req = cmdRequest;
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        if (_lock.tryLock()) {
            return;
        }
        try {
            _lock.unlock();
        } catch (Exception unused) {
        }
    }

    @Override // com.hyll.Cmd.IAction
    public int execute(TreeNode treeNode, TreeNode treeNode2, TreeNode treeNode3, int i, int i2) {
        interSend();
        return 0;
    }

    @Override // com.hyll.Cmd.IAction.Delegate
    public void finishExecute(int i, TreeNode treeNode) {
        CmdHelper.sendMessage(this._slot, i, treeNode);
        CmdHelper.delSlot(this._slot);
    }

    @Override // com.hyll.Cmd.IAction.Delegate
    public void exceptinExecute(int i, TreeNode treeNode) {
        CmdHelper.sendMessage(this._slot, i, treeNode);
        CmdHelper.delSlot(this._slot);
    }
}
