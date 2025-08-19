package com.hyll.Cmd;

import android.R;
import android.os.Handler;
import android.os.Looper;
import android.os.Message;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.RelativeLayout;
import androidx.exifinterface.media.ExifInterface;
import com.autonavi.base.amap.mapcore.tools.GLMapStaticValue;
import com.hyll.Activity.MainActivity;
import com.hyll.Cmd.IAction;
import com.hyll.Controller.ConfigActivity;
import com.hyll.Controller.ControllerHelper;
import com.hyll.Controller.UnLockController;
import com.hyll.Utils.DensityUtil;
import com.hyll.Utils.ErrorCode;
import com.hyll.Utils.Lang;
import com.hyll.Utils.MyApplication;
import com.hyll.Utils.Server;
import com.hyll.Utils.TreeJson;
import com.hyll.Utils.TreeNode;
import com.hyll.Utils.UtilsApp;
import com.hyll.Utils.UtilsField;
import com.hyll.View.MyRelativeLayout;
import com.hyll.ViewCreator.ViewHelper;
import com.hyll.export.UtilsDialog;
import com.hyll.export.UtilsVar;
import com.lzy.okgo.OkGo;
import com.lzy.okgo.model.HttpHeaders;

/* loaded from: classes2.dex */
public class ActionPayResult implements IAction, IAction.Delegate, MyApplication.OnDelay {
    protected static RelativeLayout _root;
    private static long gsquery;
    protected TreeNode _cfg;
    protected TreeNode _map;
    protected int _slot;
    protected int _vid;
    TreeNode _widget;
    CmdRequest _req = new CmdRequest();
    protected TreeNode recv = new TreeNode();
    long st = 0;
    String ssn = "";
    Handler h1 = new Handler(Looper.getMainLooper()) { // from class: com.hyll.Cmd.ActionPayResult.1
        @Override // android.os.Handler
        public void handleMessage(Message message) {
            if (message.arg1 == -1) {
                CmdHelper.sendMessage(ActionPayResult.this._slot, -1, null);
            } else {
                ControllerHelper.popControler(true);
            }
        }
    };
    Handler h2 = new Handler(Looper.getMainLooper()) { // from class: com.hyll.Cmd.ActionPayResult.2
        @Override // android.os.Handler
        public void handleMessage(Message message) {
            if (message.arg1 == -1) {
                CmdHelper.sendMessage(ActionPayResult.this._slot, -1, null);
            }
        }
    };
    public Handler hCall = new Handler(Looper.getMainLooper()) { // from class: com.hyll.Cmd.ActionPayResult.3
        @Override // android.os.Handler
        public void handleMessage(Message message) {
            TreeNode device;
            try {
                if (message.arg1 == 0) {
                    CmdRequest cmdRequest = (CmdRequest) message.obj;
                    ActionPayResult.this._req = cmdRequest;
                    ActionPayResult.this._req._trecv = ActionPayResult.this.recv;
                    if (cmdRequest._rsp.length() <= 0 || !TreeJson.parse(ActionPayResult.this.recv, cmdRequest._rsp)) {
                        return;
                    }
                    if (ActionPayResult.this.recv.get("sys_head.ret_code").equals(ErrorCode.SUCCESS) || ActionPayResult.this.recv.get("sys_head.status").equals(ExifInterface.LATITUDE_SOUTH)) {
                        TreeNode treeNodeNode = ActionPayResult.this.recv.node("body");
                        if (treeNodeNode.get("pay_flg").equals(ExifInterface.LATITUDE_SOUTH)) {
                            String str = treeNodeNode.get("tid");
                            String str2 = treeNodeNode.get("expire_date");
                            if (str.isEmpty() || str2.isEmpty() || (device = UtilsField.getDevice(str)) == null) {
                                return;
                            }
                            device.set("expire_date", str2);
                            ActionPayResult.this.showAlert();
                        }
                    }
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    };

    @Override // com.hyll.Cmd.IAction.Delegate
    public void beginExecute(int i, TreeNode treeNode) {
    }

    @Override // com.hyll.Cmd.IAction.Delegate
    public void endExecute(int i, TreeNode treeNode) {
    }

    @Override // com.hyll.Cmd.IAction.Delegate
    public void exceptinExecute(int i, TreeNode treeNode) {
    }

    @Override // com.hyll.Cmd.IAction
    public void finish(TreeNode treeNode, TreeNode treeNode2) {
    }

    @Override // com.hyll.Cmd.IAction.Delegate
    public void finishExecute(int i, TreeNode treeNode) {
    }

    @Override // com.hyll.Cmd.IAction
    public String type() {
        return "fldcmp";
    }

    public static RelativeLayout getRoot() {
        return _root;
    }

    public static void closeWnd() {
        RelativeLayout relativeLayout = _root;
        if (relativeLayout != null) {
            Object tag = relativeLayout.getTag();
            if (tag != null) {
                try {
                    Integer num = (Integer) tag;
                    if (num.intValue() > 0) {
                        ViewHelper.viewDidDisappear(num.intValue());
                    }
                } catch (Exception unused) {
                }
            }
            ((ViewGroup) MainActivity.topActivity().getWindow().getDecorView().findViewById(R.id.content)).removeView(_root);
            _root = null;
        }
    }

    @Override // com.hyll.Cmd.IAction
    public int execute(TreeNode treeNode, TreeNode treeNode2, TreeNode treeNode3, int i, int i2) {
        String str = treeNode2.get(UnLockController.MODE);
        this._cfg = treeNode2;
        this._slot = i;
        this._map = treeNode3;
        this._widget = treeNode;
        MyApplication.getInstance().addTimer(this);
        this.st = System.currentTimeMillis();
        this.ssn = treeNode3.get("sys_ssn");
        closeWnd();
        if (str.equals(HttpHeaders.HEAD_VALUE_CONNECTION_CLOSE)) {
            CmdHelper.sendMessage(this._slot, 0, null);
        } else {
            TreeNode treeNodeNode = Lang.node(treeNode2.get("info"));
            UtilsDialog.showConfirm(treeNodeNode, treeNodeNode.get("title"), treeNodeNode.get("message"), treeNodeNode.get("button1"), treeNodeNode.get("button2"), this.h1, this.h2);
            CmdHelper.sendMessage(this._slot, 0, null);
        }
        return 0;
    }

    public int createLoadingDialog2(TreeNode treeNode, int i) {
        TreeNode treeNodeNode;
        boolean z;
        treeNode.get("info");
        String str = treeNode.get("widget");
        TreeNode treeNodeNode2 = UtilsApp.gsAppCfg().node(str);
        UtilsApp.loadFileWidget(treeNodeNode2, str);
        if (!treeNodeNode2.has(str)) {
            treeNodeNode = UtilsApp.gsAppCfg().node(str);
        } else {
            treeNodeNode = treeNodeNode2.node(str);
        }
        View viewInflate = LayoutInflater.from(ConfigActivity.topActivity()).inflate(com.hyll.cyhy2.R.layout.dialog_empty, (ViewGroup) null);
        _root = (RelativeLayout) viewInflate.findViewById(com.hyll.cyhy2.R.id.dialog_view);
        RelativeLayout relativeLayout = (RelativeLayout) viewInflate.findViewById(com.hyll.cyhy2.R.id.context_layout);
        ViewGroup viewGroup = (ViewGroup) MainActivity.topActivity().getWindow().getDecorView().findViewById(R.id.content);
        if (i == -1 || treeNode.get("newvid").equals("1")) {
            i = ViewHelper.initVid();
            z = true;
        } else {
            z = false;
        }
        MyRelativeLayout myRelativeLayout = new MyRelativeLayout(MainActivity.topActivity());
        ViewHelper.createView(treeNodeNode2, myRelativeLayout, treeNodeNode, i);
        relativeLayout.addView(myRelativeLayout);
        TreeNode treeNodeCurdev = UtilsField.curdev();
        if (treeNodeCurdev != null) {
            ViewHelper.updateField(i, treeNodeCurdev);
        }
        _root.setGravity(17);
        _root.setClickable(true);
        _root.setBackgroundColor(DensityUtil.getArgb("80000000"));
        _root.setTag(Integer.valueOf(i));
        if (z) {
            ViewHelper.viewDidAppear(i);
        }
        viewGroup.addView(_root);
        UtilsDialog.hideWaiting();
        return i;
    }

    void showAlert() {
        MyApplication.getInstance().delTimer(this);
    }

    void interSend() {
        String strPaySsn;
        if (this.ssn.isEmpty()) {
            strPaySsn = UtilsVar.paySsn();
        } else {
            strPaySsn = this.ssn;
        }
        if (strPaySsn.isEmpty()) {
            MyApplication.getInstance().delTimer(this);
            return;
        }
        try {
            CmdRequest cmdRequest = new CmdRequest();
            cmdRequest._keys = new TreeNode();
            cmdRequest._cfg = null;
            cmdRequest._trcd = "303990";
            cmdRequest._slot = 0;
            cmdRequest._ret = GLMapStaticValue.MAPRENDER_CAN_STOP_AND_FULLSCREEN_RENDEROVER;
            cmdRequest._keys.set("sys_ssn", strPaySsn);
            cmdRequest._ip = Server.getIp();
            cmdRequest._domain = Server.getDomain();
            cmdRequest._domain2 = Server.getDomain2();
            cmdRequest._domain3 = Server.getDomain3();
            cmdRequest._port = Server.getPortCmd();
            cmdRequest._timeout = Server.getTimeout();
            cmdRequest._expire = System.currentTimeMillis() + cmdRequest._timeout;
            cmdRequest._mode = 0;
            cmdRequest._h = this.hCall;
            cmdRequest._req = CmdBuilder.getTcp("601101", cmdRequest._keys);
            if (cmdRequest._req.isEmpty()) {
                return;
            }
            ConnTcp.putRequest(cmdRequest);
            this._req = cmdRequest;
        } catch (Exception unused) {
        }
    }

    @Override // com.hyll.Utils.MyApplication.OnDelay
    public void onTimer() {
        long jCurrentTimeMillis = System.currentTimeMillis();
        if (jCurrentTimeMillis - gsquery > 3800) {
            gsquery = jCurrentTimeMillis;
            interSend();
        }
        if (jCurrentTimeMillis - this.st > OkGo.DEFAULT_MILLISECONDS) {
            MyApplication.getInstance().delTimer(this);
        }
    }
}
