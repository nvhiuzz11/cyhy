package com.hyll.Controller;

import android.content.Context;
import android.util.Log;
import com.alipay.sdk.m.x.d;
import com.hyll.Activity.MainActivity;
import com.hyll.Cmd.CmdHelper;
import com.hyll.Cmd.SendAction;
import com.hyll.Data.DataHelper;
import com.hyll.Utils.DateTime;
import com.hyll.Utils.TreeNode;
import com.hyll.Utils.Utils;
import com.hyll.Utils.UtilsApp;
import com.hyll.Utils.UtilsField;
import com.hyll.ViewCreator.ViewHelper;
import com.hyll.map.MapUtils;
import com.lzy.okgo.OkGo;
import org.altbeacon.beacon.logging.LogManager;

/* loaded from: classes2.dex */
public class TabItemController extends ConfigController {
    static int checkairclean;
    boolean _bleauth;
    String _lsupdstr;
    long lsqryaddr;

    public TabItemController(Context context) {
        super(context);
        this._bleauth = false;
        this.lsqryaddr = 0L;
        this._lsupdstr = "";
    }

    @Override // com.hyll.Controller.ConfigController
    public String getName() {
        return getClass().getSimpleName();
    }

    @Override // com.hyll.Controller.ConfigController
    public boolean setConfig(TreeNode treeNode) {
        super.setConfig(treeNode);
        this._cfg = treeNode;
        this._vcfg = this._widget.node(this._cfg.get("widget"));
        return true;
    }

    @Override // com.hyll.Controller.ConfigController
    public void onResize() {
        onResizeView(0);
        if (!this._vcfg.get("fulltabs").equals("1")) {
            onResizeView((int) UtilsField.mainTabHeight(getContext(), null));
        }
        ViewHelper.onResize(this._vid);
    }

    @Override // com.hyll.Controller.ConfigController
    public void viewDidLoad() {
        this._drole = UtilsField.roleid();
        this._dtype = UtilsField.getDevType(null);
        this._ssk = UtilsField.ssk();
        ControllerHelper.regUpdate(this);
        TreeNode treeNodeCurdev = UtilsField.curdev();
        if (treeNodeCurdev != null) {
            String devType = UtilsField.getDevType(treeNodeCurdev);
            if (!this._dtype.equals(devType)) {
                this._dtype = devType;
            }
            UtilsField.config().set("show_automode", "0");
            UtilsField.config().set("show_picker", "0");
        }
        findView();
        checkSkinColor();
        if (this._vcfg.get("fulltabs").equals("1")) {
            Log.i("lzhreinitSize tabitem fulltabs", " width=" + MainActivity._width + "  height=" + MainActivity._app_height + " s" + MainActivity._screen_height);
            loadView(0);
        } else {
            Log.i("lzhreinitSize tabitem", " width=" + MainActivity._width + "  height=" + MainActivity._app_height + " s" + MainActivity._screen_height);
            loadView((int) UtilsField.mainTabHeight(getContext(), null));
        }
        setBackground("tab");
        if (UtilsField.curdev() != null) {
            UtilsField.curdev().set("lloc.trip.qryflag", "");
        }
        UtilsField.runtime().set("acct_qryflag", "0");
    }

    @Override // com.hyll.Controller.ConfigController
    public void viewDidAppear() {
        LogManager.i("tab", "didappear", new Object[0]);
        if (this._cfg.get("bleauth").equals("1") && !this._bleauth && UtilsField.login() > 0) {
            this._bleauth = true;
            Utils.canBle(true);
        }
        if (MainActivity._mainAct.reshowMain() != 0) {
            return;
        }
        if (this._skin.compareToIgnoreCase(_loadskin) != 0) {
            viewDidLoad();
        }
        if (!checkSkin() && checkSkinColor()) {
            viewDidLoad();
        }
        this._updsdt = 0L;
        this._lsupdstr = "";
        if (!UtilsField.uid().isEmpty()) {
            Utils.canBle(false);
        }
        ViewHelper.viewDidAppear(this._vid);
        refreshData(0, null);
        if (!this._vcfg.get("qryaction").isEmpty()) {
            setDevQuery(1);
        }
        if (this._vcfg.get(d.w).equals("1")) {
            setDevQuery(1);
        }
        if (this._vcfg.get("instinfo").equals("1")) {
            setDevQuery(4);
        }
        String str = this._vcfg.get("didAppear");
        if (!str.isEmpty()) {
            CmdHelper.ctrlAction(this._widget, str, this._vid, this._trans);
        }
        if (UtilsField.curdev() != null) {
            UtilsField.curdev().set("lloc.trip.qryflag", "");
        }
        UtilsField.runtime().set("acct_qryflag", "0");
        super.viewDidAppear();
        if (UtilsField.login() > 0 && checkairclean == 0 && this._vcfg.get("airclean_expire").equals("1")) {
            checkairclean = 1;
            if (DataHelper.getcfg("module.airclean.strainer_left").equals("0")) {
                CmdHelper.ctrlAction(this._widget, "actions.module.pay_strainer_expire", -1, "");
            }
        }
        TreeNode treeNodeCurdev = UtilsField.curdev();
        if (treeNodeCurdev != null) {
            String devType = UtilsField.getDevType(treeNodeCurdev);
            if (!this._dtype.equals(devType)) {
                this._dtype = devType;
                MainActivity._mainAct.reshowMain();
            }
        }
        String str2 = this._vcfg.get("local_background");
        if (this._vcfg == null || str2.isEmpty()) {
            return;
        }
        Log.e("saveimgf", "tab chk" + str2);
        if (this._local > MainActivity.getLocalImg()) {
            return;
        }
        setBackground("tab");
    }

    @Override // com.hyll.Controller.ConfigController
    public void viewDidDisappear() {
        super.viewDidDisappear();
        ViewHelper.viewDidDisappear(this._vid);
        LogManager.i("tab", "disappear", new Object[0]);
    }

    @Override // com.hyll.Controller.ConfigController
    public synchronized void devQruery() {
        long jCurrentTimeMillis = System.currentTimeMillis();
        TreeNode treeNodeCurdev = UtilsField.curdev();
        if (!UtilsField.uid().isEmpty() && this._vcfg != null) {
            if (!this._vcfg.get("qryaction").isEmpty()) {
                CmdHelper.ctrlAction(this._widget, this._vcfg.get("qryaction"), this._vid, this._trans);
            }
            if (this._vcfg.get(d.w).equals("1")) {
                super.devQruery();
            }
            if (treeNodeCurdev != null) {
                if (this._vcfg.get("weather").equals("1") && !treeNodeCurdev.get("lloc.weather.txndate").equals(DateTime.format("Ymd"))) {
                    SendAction.queryWeather();
                }
                if (this._vcfg.get("qrytrip").equals("1") && !treeNodeCurdev.get("lloc.trip.qryflag").equals("1") && jCurrentTimeMillis - treeNodeCurdev.getLong("lloc.trip.qry") > 10000) {
                    treeNodeCurdev.set("lloc.trip.qry", jCurrentTimeMillis + "");
                    SendAction.queryTrip();
                }
                if (this._vcfg.get("qryacct").equals("1") && !UtilsField.runtime().get("acct_qryflag").equals("1") && jCurrentTimeMillis - UtilsField.runtime().getLong("qry.acct.qry") > OkGo.DEFAULT_MILLISECONDS) {
                    UtilsField.runtime().set("qry.acct.qry", jCurrentTimeMillis + "");
                    SendAction.queryAcct();
                }
                if (this._vcfg.get("qryaddr").equals("1")) {
                    MapUtils.getLocalAddress(UtilsField.tid());
                }
            }
        }
    }

    @Override // com.hyll.Controller.ConfigController
    public void refreshData(int i, TreeNode treeNode) {
        TreeNode treeNodeCurdev = UtilsField.curdev();
        long jCurrentTimeMillis = System.currentTimeMillis();
        if (UtilsField.uid().isEmpty()) {
            return;
        }
        if (treeNodeCurdev == null) {
            treeNodeCurdev = new TreeNode();
        }
        if (this._vcfg.get("qryaddr").equals("1")) {
            MapUtils.getLocalAddress(UtilsField.tid());
        }
        UtilsField.setBTSt(treeNodeCurdev);
        if (treeNodeCurdev.getLong("lloc.sdt") > this._updsdt) {
            this._updsdt = treeNodeCurdev.getLong("lloc.sdt");
            if (this._updsdt > 9000000000L) {
                this._updsdt /= 1000;
            }
        } else if (jCurrentTimeMillis - this._updtime < 1000) {
            String str = treeNodeCurdev.toJson() + treeNodeCurdev.node("lloc").toJson();
            if (str.equals(this._lsupdstr)) {
                Log.e("lf_fan2", "skip");
                return;
            }
            this._lsupdstr = str;
        }
        this._updtime = jCurrentTimeMillis;
        this._activity.runOnUiThread(new Runnable() { // from class: com.hyll.Controller.TabItemController.1
            @Override // java.lang.Runnable
            public void run() {
                TreeNode treeNodeCurdev2 = UtilsField.curdev();
                if (treeNodeCurdev2 == null) {
                    treeNodeCurdev2 = UtilsApp.gsSwap().node("null");
                }
                ViewHelper.updateField(TabItemController.this._vid, treeNodeCurdev2);
                if (TabItemController.this._titleView != null) {
                    TabItemController.this._titleView.refreshData(treeNodeCurdev2);
                }
            }
        });
    }
}
