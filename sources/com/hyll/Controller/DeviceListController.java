package com.hyll.Controller;

import android.content.Context;
import android.graphics.Rect;
import android.os.Handler;
import android.os.Looper;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.RelativeLayout;
import androidx.recyclerview.widget.RecyclerView;
import com.alipay.sdk.m.k.b;
import com.alipay.sdk.m.l.c;
import com.alipay.sdk.m.x.d;
import com.hyll.Activity.MainActivity;
import com.hyll.Cmd.CmdHelper;
import com.hyll.Utils.DensityUtil;
import com.hyll.Utils.FileUtils;
import com.hyll.Utils.ImageLoader;
import com.hyll.Utils.Lang;
import com.hyll.Utils.MyApplication;
import com.hyll.Utils.ResUtil;
import com.hyll.Utils.TreeNode;
import com.hyll.Utils.UtilsApp;
import com.hyll.Utils.UtilsField;
import com.hyll.View.ActionSheetDialog;
import com.hyll.View.LImageButton;
import com.hyll.View.MyRelativeLayout;
import com.hyll.ViewCreator.IViewCreator;
import com.hyll.ViewCreator.ViewHelper;
import com.hyll.cyhy2.R;
import com.hyll.export.UtilsDialog;
import com.tencent.connect.common.Constants;
import com.wuxiaolong.pullloadmorerecyclerview.PullLoadMoreRecyclerView;
import java.util.ArrayList;
import java.util.List;
import org.altbeacon.beacon.service.RangedBeacon;

/* loaded from: classes2.dex */
public class DeviceListController extends ConfigController {
    public static OnVeclChange mChange;
    protected RecyclerViewAdapter _adapter;
    protected LImageButton _all;
    private MyApplication _app;
    protected LImageButton _auth;
    private View _baseView;
    protected Context _context;
    protected LImageButton _cur;
    protected ImageView _img;
    private List<String> _lauth;
    private List<String> _list;
    protected PullLoadMoreRecyclerView _listView;
    private List<String> _llcur;
    private List<String> _llcur2;
    private List<String> _lofl;
    private List<String> _lonl;
    private List<String> _lpri;
    private List<String> _lqry;
    String _lsqry;
    private List<String> _lstart;
    long _lsupd;
    int _nall;
    int _nauth;
    int _neng;
    int _nofl;
    int _nonl;
    int _npri;
    protected LImageButton _ofl;
    protected LImageButton _onl;
    protected LImageButton _privacy;
    protected Button _qbtn;
    protected EditText _query;
    private TreeNode _rows;
    protected LImageButton _start;
    long _tqry;
    TreeNode fields;
    private View mAdd;
    View.OnClickListener onRightClick;
    long ut;

    public interface OnVeclChange {
        void onChange();
    }

    public DeviceListController(Context context) {
        super(context);
        this._rows = null;
        this._list = new ArrayList();
        this._lstart = new ArrayList();
        this._lonl = new ArrayList();
        this._lofl = new ArrayList();
        this._lpri = new ArrayList();
        this._lauth = new ArrayList();
        this._lqry = new ArrayList();
        this._llcur = this._list;
        this.fields = new TreeNode();
        this._lsqry = "";
        this._lsupd = 0L;
        this._tqry = 0L;
        this.onRightClick = new View.OnClickListener() { // from class: com.hyll.Controller.DeviceListController.11
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                String str;
                int i;
                ActionSheetDialog canceledOnTouchOutside = new ActionSheetDialog(ConfigActivity.topActivity()).builder().setCancelable(true).setCanceledOnTouchOutside(true);
                if (ViewHelper.checkMenuRole("dev_list_add") || UtilsField.devices().size() == 0) {
                    canceledOnTouchOutside.addSheetItem(Lang.get("lang.device.menu.device_add"), ActionSheetDialog.SheetItemColor.Blue, new ActionSheetDialog.OnSheetItemClickListener() { // from class: com.hyll.Controller.DeviceListController.11.1
                        @Override // com.hyll.View.ActionSheetDialog.OnSheetItemClickListener
                        public void onClick(int i2) {
                            CmdHelper.ctrlAction(DeviceListController.this._widget, "actions.device.device_add", DeviceListController.this._vid, DeviceListController.this._cfg.get("session_trans"));
                        }
                    });
                    str = "actions.device.device_add";
                    i = 1;
                } else {
                    i = 0;
                    str = "";
                }
                if (ViewHelper.checkMenuRole("dev_list_add_lcdble")) {
                    canceledOnTouchOutside.addSheetItem(Lang.get("lang.device.menu.device_add_lcdble"), ActionSheetDialog.SheetItemColor.Blue, new ActionSheetDialog.OnSheetItemClickListener() { // from class: com.hyll.Controller.DeviceListController.11.2
                        @Override // com.hyll.View.ActionSheetDialog.OnSheetItemClickListener
                        public void onClick(int i2) {
                            CmdHelper.ctrlAction(DeviceListController.this._widget, "actions.device.device_add_lcdble", DeviceListController.this._vid, DeviceListController.this._cfg.get("session_trans"));
                        }
                    });
                    i++;
                    str = "actions.device.device_add_lcdble";
                }
                if (i <= 0) {
                    UtilsDialog.showAlert("lang.common.alert.not_open", (Handler) null);
                } else if (i == 1) {
                    CmdHelper.ctrlAction(DeviceListController.this._widget, str, DeviceListController.this._vid, DeviceListController.this._cfg.get("session_trans"));
                } else {
                    canceledOnTouchOutside.show();
                }
            }
        };
        this.ut = 0L;
        this._context = context;
    }

    @Override // com.hyll.Controller.ConfigController
    public void viewDidLoad() {
        this._trans = "sys_devs";
        this._rows = UtilsApp.gsTrans().node(this._trans);
        ControllerHelper.regNotify(this);
        findView();
        initView();
        initTitleView();
        setBackground(c.c);
        setTouchBack(this._listView, false);
        this._loaded = 0;
    }

    @Override // com.hyll.Controller.ConfigController
    public void viewDidAppear() {
        super.viewDidAppear();
        String str = this._vcfg.get("didAppear");
        if (!str.isEmpty() && this._loaded == 0 && System.currentTimeMillis() - this._tqry > RangedBeacon.DEFAULT_MAX_TRACKING_AGE) {
            this._tqry = System.currentTimeMillis();
            CmdHelper.ctrlAction(this._widget, str, this._vid, this._trans);
        }
        Log.e("devrows g", UtilsField.devices().size() + "");
        if (this._nall == 0) {
            showList();
        }
        refreshData(0, null);
    }

    @Override // com.hyll.Controller.ConfigController
    protected void findView() {
        super.findView();
        this._root = this;
    }

    protected void initTitleView() {
        if (this._vcfg.get("titlebar.hide").equals("1")) {
            return;
        }
        this._titleView.setBtnLeftOnclickListener(new View.OnClickListener() { // from class: com.hyll.Controller.DeviceListController.1
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                ControllerHelper.unregNotify(DeviceListController.this);
                ControllerHelper.popControler(false);
            }
        });
        this._titleView.setBtnRightOnclickListener(new View.OnClickListener() { // from class: com.hyll.Controller.DeviceListController.2
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                String str;
                int i;
                ActionSheetDialog canceledOnTouchOutside = new ActionSheetDialog(ConfigActivity.topActivity()).builder().setCancelable(true).setCanceledOnTouchOutside(true);
                if (ViewHelper.checkMenuRole("dev_list_add") || UtilsField.devices().size() == 0) {
                    canceledOnTouchOutside.addSheetItem(Lang.get("lang.device.menu.device_add"), ActionSheetDialog.SheetItemColor.Blue, new ActionSheetDialog.OnSheetItemClickListener() { // from class: com.hyll.Controller.DeviceListController.2.1
                        @Override // com.hyll.View.ActionSheetDialog.OnSheetItemClickListener
                        public void onClick(int i2) {
                            CmdHelper.ctrlAction(DeviceListController.this._widget, "actions.device.device_add", DeviceListController.this._vid, DeviceListController.this._cfg.get("session_trans"));
                        }
                    });
                    str = "actions.device.device_add";
                    i = 1;
                } else {
                    i = 0;
                    str = "";
                }
                if (ViewHelper.checkMenuRole("dev_list_add_lcdble")) {
                    canceledOnTouchOutside.addSheetItem(Lang.get("lang.device.menu.device_add_lcdble"), ActionSheetDialog.SheetItemColor.Blue, new ActionSheetDialog.OnSheetItemClickListener() { // from class: com.hyll.Controller.DeviceListController.2.2
                        @Override // com.hyll.View.ActionSheetDialog.OnSheetItemClickListener
                        public void onClick(int i2) {
                            CmdHelper.ctrlAction(DeviceListController.this._widget, "actions.device.device_add_lcdble", DeviceListController.this._vid, DeviceListController.this._cfg.get("session_trans"));
                        }
                    });
                    i++;
                    str = "actions.device.device_add_lcdble";
                }
                if (i <= 0) {
                    UtilsDialog.showAlert("lang.common.alert.not_open", (Handler) null);
                } else if (i == 1) {
                    CmdHelper.ctrlAction(DeviceListController.this._widget, str, DeviceListController.this._vid, DeviceListController.this._cfg.get("session_trans"));
                } else {
                    canceledOnTouchOutside.show();
                }
            }
        });
    }

    private void initView() {
        if (loadView(0) != 0) {
            return;
        }
        IViewCreator creator = ViewHelper.getCreator(this._vid, "listview");
        if (creator != null) {
            PullLoadMoreRecyclerView pullLoadMoreRecyclerView = (PullLoadMoreRecyclerView) creator.getView();
            this._listView = pullLoadMoreRecyclerView;
            if (pullLoadMoreRecyclerView != null) {
                RecyclerViewAdapter recyclerViewAdapter = new RecyclerViewAdapter(this._context);
                this._adapter = recyclerViewAdapter;
                this._listView.setAdapter(recyclerViewAdapter);
                this._listView.setPullRefreshEnable(true);
                this._listView.setPushRefreshEnable(false);
                this._listView.setOnPullLoadMoreListener(new PullLoadMoreRecyclerView.PullLoadMoreListener() { // from class: com.hyll.Controller.DeviceListController.3
                    @Override // com.wuxiaolong.pullloadmorerecyclerview.PullLoadMoreRecyclerView.PullLoadMoreListener
                    public void onRefresh() {
                        Log.e("adapter2", d.p);
                        CmdHelper.viewAction(DeviceListController.this._vid, DeviceListController.this._widget, DeviceListController.this._vcfg, null, DeviceListController.this._trans);
                        new Handler(Looper.getMainLooper()).postDelayed(new Runnable() { // from class: com.hyll.Controller.DeviceListController.3.1
                            @Override // java.lang.Runnable
                            public void run() {
                                DeviceListController.this._listView.setPullLoadMoreCompleted();
                            }
                        }, 2000L);
                    }

                    @Override // com.wuxiaolong.pullloadmorerecyclerview.PullLoadMoreRecyclerView.PullLoadMoreListener
                    public void onLoadMore() {
                        Log.e("adapter2", "onLoadMore");
                    }
                });
            }
        }
        IViewCreator creator2 = ViewHelper.getCreator(this._vid, "add");
        if (creator2 != null) {
            View view = creator2.getView();
            this.mAdd = view;
            view.setOnClickListener(this.onRightClick);
        } else if (this._titleView._btnRight != null) {
            this._titleView._btnRight.setOnClickListener(this.onRightClick);
        }
        IViewCreator creator3 = ViewHelper.getCreator(this._vid, "query");
        if (creator3 != null) {
            EditText editText = (EditText) creator3.getView();
            this._query = editText;
            if (editText != null) {
                editText.setPadding(DensityUtil.dip2px(getContext(), 36.0f), 0, 0, 0);
                this._query.addTextChangedListener(new TextWatcher() { // from class: com.hyll.Controller.DeviceListController.4
                    @Override // android.text.TextWatcher
                    public void afterTextChanged(Editable editable) {
                    }

                    @Override // android.text.TextWatcher
                    public void beforeTextChanged(CharSequence charSequence, int i, int i2, int i3) {
                    }

                    @Override // android.text.TextWatcher
                    public void onTextChanged(CharSequence charSequence, int i, int i2, int i3) {
                        final String string = charSequence.toString();
                        if (DeviceListController.this._lsqry.equals(string)) {
                            return;
                        }
                        DeviceListController.this._lsqry = string;
                        if (string.length() > 0) {
                            MyApplication.postRunable(new Runnable() { // from class: com.hyll.Controller.DeviceListController.4.1
                                @Override // java.lang.Runnable
                                public void run() {
                                    DeviceListController.this.initQuery(string);
                                    DeviceListController.this.updateData();
                                }
                            });
                            if (DeviceListController.this._llcur != DeviceListController.this._lqry) {
                                DeviceListController deviceListController = DeviceListController.this;
                                deviceListController._llcur2 = deviceListController._llcur;
                            }
                            DeviceListController deviceListController2 = DeviceListController.this;
                            deviceListController2._llcur = deviceListController2._lqry;
                        } else {
                            DeviceListController deviceListController3 = DeviceListController.this;
                            deviceListController3._llcur = deviceListController3._llcur2;
                            DeviceListController.this._llcur2 = null;
                        }
                        DeviceListController.this.updateData();
                    }
                });
            }
        }
        IViewCreator creator4 = ViewHelper.getCreator(this._vid, "all");
        if (creator4 != null) {
            LImageButton lImageButton = (LImageButton) creator4.getView();
            this._all = lImageButton;
            lImageButton.setOnClickListener(new View.OnClickListener() { // from class: com.hyll.Controller.DeviceListController.5
                @Override // android.view.View.OnClickListener
                public void onClick(View view2) {
                    DeviceListController.this.fields.set("cursel", "0");
                    DeviceListController deviceListController = DeviceListController.this;
                    deviceListController._cur = deviceListController._all;
                    DeviceListController deviceListController2 = DeviceListController.this;
                    deviceListController2._llcur = deviceListController2._list;
                    DeviceListController.this.updateData();
                }
            });
        }
        IViewCreator creator5 = ViewHelper.getCreator(this._vid, "eng2");
        if (creator5 != null) {
            LImageButton lImageButton2 = (LImageButton) creator5.getView();
            this._start = lImageButton2;
            lImageButton2.setOnClickListener(new View.OnClickListener() { // from class: com.hyll.Controller.DeviceListController.6
                @Override // android.view.View.OnClickListener
                public void onClick(View view2) {
                    DeviceListController.this.fields.set("cursel", "1");
                    DeviceListController deviceListController = DeviceListController.this;
                    deviceListController._cur = deviceListController._start;
                    DeviceListController deviceListController2 = DeviceListController.this;
                    deviceListController2._llcur = deviceListController2._lstart;
                    DeviceListController.this.updateData();
                }
            });
        }
        IViewCreator creator6 = ViewHelper.getCreator(this._vid, "eng1");
        if (creator6 != null) {
            LImageButton lImageButton3 = (LImageButton) creator6.getView();
            this._onl = lImageButton3;
            lImageButton3.setOnClickListener(new View.OnClickListener() { // from class: com.hyll.Controller.DeviceListController.7
                @Override // android.view.View.OnClickListener
                public void onClick(View view2) {
                    DeviceListController.this.fields.set("cursel", "2");
                    DeviceListController deviceListController = DeviceListController.this;
                    deviceListController._cur = deviceListController._onl;
                    DeviceListController deviceListController2 = DeviceListController.this;
                    deviceListController2._llcur = deviceListController2._lonl;
                    DeviceListController.this.updateData();
                }
            });
        }
        IViewCreator creator7 = ViewHelper.getCreator(this._vid, "ofl");
        if (creator7 != null) {
            LImageButton lImageButton4 = (LImageButton) creator7.getView();
            this._ofl = lImageButton4;
            lImageButton4.setOnClickListener(new View.OnClickListener() { // from class: com.hyll.Controller.DeviceListController.8
                @Override // android.view.View.OnClickListener
                public void onClick(View view2) {
                    DeviceListController.this.fields.set("cursel", "3");
                    DeviceListController deviceListController = DeviceListController.this;
                    deviceListController._cur = deviceListController._ofl;
                    DeviceListController deviceListController2 = DeviceListController.this;
                    deviceListController2._llcur = deviceListController2._lofl;
                    DeviceListController.this.updateData();
                }
            });
        }
        IViewCreator creator8 = ViewHelper.getCreator(this._vid, "privacy");
        if (creator8 != null) {
            LImageButton lImageButton5 = (LImageButton) creator8.getView();
            this._privacy = lImageButton5;
            lImageButton5.setOnClickListener(new View.OnClickListener() { // from class: com.hyll.Controller.DeviceListController.9
                @Override // android.view.View.OnClickListener
                public void onClick(View view2) {
                    DeviceListController.this.fields.set("cursel", Constants.VIA_TO_TYPE_QZONE);
                    DeviceListController deviceListController = DeviceListController.this;
                    deviceListController._cur = deviceListController._privacy;
                    DeviceListController deviceListController2 = DeviceListController.this;
                    deviceListController2._llcur = deviceListController2._lpri;
                    DeviceListController.this.updateData();
                }
            });
        }
        IViewCreator creator9 = ViewHelper.getCreator(this._vid, b.n);
        if (creator9 != null) {
            LImageButton lImageButton6 = (LImageButton) creator9.getView();
            this._privacy = lImageButton6;
            lImageButton6.setOnClickListener(new View.OnClickListener() { // from class: com.hyll.Controller.DeviceListController.10
                @Override // android.view.View.OnClickListener
                public void onClick(View view2) {
                    DeviceListController.this.fields.set("cursel", "5");
                    DeviceListController deviceListController = DeviceListController.this;
                    deviceListController._cur = deviceListController._auth;
                    DeviceListController deviceListController2 = DeviceListController.this;
                    deviceListController2._llcur = deviceListController2._lauth;
                    DeviceListController.this.updateData();
                }
            });
        }
        if (this._vcfg.get("query").equals("1")) {
            this._cur = this._all;
            this._llcur = this._lqry;
            this.fields.set("cursel", "0");
        } else {
            LImageButton lImageButton7 = this._all;
            if (lImageButton7 != null) {
                this._cur = lImageButton7;
                this._llcur = this._list;
                this.fields.set("cursel", "0");
            }
        }
        ViewHelper.updateField(this._vid, this.fields);
    }

    public void showList() {
        initList();
        updateData();
    }

    public void initQuery(String str) {
        TreeNode treeNodeDevices = UtilsField.devices();
        this._lqry.clear();
        for (String str2 : treeNodeDevices.enumerator(-1)) {
            TreeNode treeNodeNode = treeNodeDevices.node(str2);
            if (UtilsField.getTName(treeNodeNode).contains(str)) {
                this._lqry.add(str2);
            } else if (UtilsField.getTid(treeNodeNode).contains(str)) {
                this._lqry.add(str2);
            }
        }
    }

    public void initList() {
        long jCurrentTimeMillis = System.currentTimeMillis() / 1000;
        TreeNode treeNodeDevices = UtilsField.devices();
        this._rows = treeNodeDevices;
        this._list.clear();
        this._lofl.clear();
        this._lonl.clear();
        this._lstart.clear();
        this._lpri.clear();
        this._lauth.clear();
        this._nall = 0;
        this._neng = 0;
        this._nofl = 0;
        this._npri = 0;
        this._nonl = 0;
        this._nauth = 0;
        for (String str : treeNodeDevices.enumerator(-1)) {
            TreeNode treeNodeNode = this._rows.node(str);
            this._list.add(str);
            this._nall++;
            int i = treeNodeNode.getInt("lloc.devst");
            if (i == 1) {
                this._lonl.add(str);
                this._nonl++;
            } else if (i == 2) {
                this._lstart.add(str);
                this._neng++;
            } else {
                this._nofl++;
                this._lofl.add(str);
            }
            if (treeNodeNode.get("privacy").equals("1")) {
                this._lpri.add(str);
                this._npri++;
            }
            if (treeNodeNode.getLong("rent_end") > jCurrentTimeMillis) {
                treeNodeNode.set(b.n, "1");
                this._lauth.add(str);
                this._nauth++;
            } else {
                treeNodeNode.set("rent_auth", "0");
            }
        }
        this.fields.set("all", this._nall + "");
        this.fields.set("eng2", this._neng + "");
        this.fields.set("eng1", this._nonl + "");
        this.fields.set("ofl", this._nofl + "");
        this.fields.set("pri", this._npri + "");
        this.fields.set(b.n, this._nauth + "");
    }

    public void updateData() {
        MainActivity._mainAct.runOnUiThread(new Runnable() { // from class: com.hyll.Controller.DeviceListController.12
            @Override // java.lang.Runnable
            public void run() {
                ViewHelper.updateField(DeviceListController.this._vid, DeviceListController.this.fields);
                DeviceListController.this._adapter.addAllData(DeviceListController.this._llcur);
            }
        });
    }

    public class ViewHolder extends RecyclerView.ViewHolder {
        public MyRelativeLayout layout;
        public int vid;

        public ViewHolder(View view) {
            super(view);
            this.vid = -1;
        }
    }

    public class RecyclerViewAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {
        private List<String> dataList = new ArrayList();
        private Context mContext;
        private LayoutInflater mInflater;

        public void addAllData(List<String> list) {
            this.dataList.clear();
            this.dataList.addAll(list);
            notifyDataSetChanged();
            Log.e("rows devsupd", this.dataList.size() + "");
        }

        public void addData(List<String> list) {
            int size = this.dataList.size();
            this.dataList.addAll(list);
            Log.e("rows devsupd", this.dataList.size() + "");
            notifyItemRangeChanged(size, list.size());
        }

        public void clearData() {
            this.dataList.clear();
        }

        public RecyclerViewAdapter(Context context) {
            this.mContext = context;
            this.mInflater = LayoutInflater.from(context);
        }

        @Override // androidx.recyclerview.widget.RecyclerView.Adapter
        public int getItemViewType(int i) {
            if (i >= this.dataList.size()) {
                return -1;
            }
            TreeNode treeNodeNode = DeviceListController.this._rows.node(this.dataList.get(i));
            if (DeviceListController.this._vcfg.get("tbcell_field").isEmpty()) {
                return -1;
            }
            if (DeviceListController.this._vcfg.has("dict")) {
                Log.e("tbcell_field1", DeviceListController.this._vcfg.node("dict").getInt(treeNodeNode.get(DeviceListController.this._vcfg.get("tbcell_field"))) + "");
                return DeviceListController.this._vcfg.node("dict").getInt(treeNodeNode.get(DeviceListController.this._vcfg.get("tbcell_field")));
            }
            Log.e("tbcell_field", treeNodeNode.getInt(DeviceListController.this._vcfg.get("tbcell_field")) + "");
            return treeNodeNode.getInt(DeviceListController.this._vcfg.get("tbcell_field"));
        }

        @Override // androidx.recyclerview.widget.RecyclerView.Adapter
        public ViewHolder onCreateViewHolder(ViewGroup viewGroup, int i) {
            Rect rect = new Rect();
            Log.e("adapter2", "onCreateViewHolder" + this.dataList.size());
            String str = DeviceListController.this._vcfg.get("cell_widget");
            if (str.isEmpty()) {
                return null;
            }
            if (i >= 0) {
                str = str + i;
            }
            TreeNode treeNodeNode = DeviceListController.this._widget.node(str);
            MyRelativeLayout myRelativeLayout = new MyRelativeLayout(DeviceListController.this.getContext());
            ViewHolder viewHolder = DeviceListController.this.new ViewHolder(myRelativeLayout);
            viewHolder.layout = myRelativeLayout;
            viewHolder.layout._iw = MainActivity.width();
            viewHolder.layout._ih = (treeNodeNode.getInt("height") * viewHolder.layout._iw) / treeNodeNode.getInt("width");
            viewHolder.layout._vw = treeNodeNode.getInt("width");
            viewHolder.layout._vh = treeNodeNode.getInt("height");
            viewHolder.layout.setLayoutParams(new RelativeLayout.LayoutParams(viewHolder.layout._iw, viewHolder.layout._ih));
            viewHolder.vid = ViewHelper.create(DeviceListController.this._widget, treeNodeNode, viewHolder.layout, rect);
            String str2 = DeviceListController.this._vcfg.get("background.image");
            if (str2.equalsIgnoreCase("transparent")) {
                viewHolder.layout.setBackgroundResource(R.drawable.transparent);
            } else if (!str2.isEmpty()) {
                viewHolder.layout.setBackgroundResource(0);
                if (str2.charAt(0) == '@') {
                    int draw = ResUtil.getDraw(str2);
                    if (draw > 0) {
                        viewHolder.layout.setBackgroundResource(draw);
                    }
                } else {
                    viewHolder.layout.setBackground(ImageLoader.getDrawable(MainActivity.topActivity(), str2));
                }
            } else if (DeviceListController.this._vcfg.has("background.layer")) {
                IViewCreator creator = ViewHelper.getCreator(viewHolder.vid, "background");
                if (creator != null) {
                    creator.getView().setBackground(DensityUtil.getLayerPress(DeviceListController.this._vcfg.node("background.layer")));
                } else {
                    creator.getView().setBackground(DensityUtil.getLayerStatus(DeviceListController.this._vcfg.node("background.layer")));
                }
            }
            return viewHolder;
        }

        @Override // androidx.recyclerview.widget.RecyclerView.Adapter
        public void onBindViewHolder(RecyclerView.ViewHolder viewHolder, int i, List<Object> list) {
            Log.e("adapter2", "onBindViewHolder payloads" + this.dataList.size());
            super.onBindViewHolder(viewHolder, i, list);
        }

        @Override // androidx.recyclerview.widget.RecyclerView.Adapter
        public void onBindViewHolder(RecyclerView.ViewHolder viewHolder, int i) {
            Log.e("adapter2", "onBindViewHolder" + this.dataList.size());
            ViewHolder viewHolder2 = (ViewHolder) viewHolder;
            long jCurrentTimeMillis = System.currentTimeMillis() / 1000;
            if (this.dataList.size() <= i) {
                return;
            }
            ViewHelper.setTrans(viewHolder2.vid, DeviceListController.this._trans + FileUtils.FILE_EXTENSION_SEPARATOR + this.dataList.get(i));
            TreeNode treeNodeNode = DeviceListController.this._rows.node(this.dataList.get(i));
            if (treeNodeNode.getLong("eddt") < jCurrentTimeMillis) {
                treeNodeNode.set("order_lef_st", "0");
            } else {
                treeNodeNode.set("order_lef_st", "1");
            }
            if (treeNodeNode.get("tid").equals(UtilsField.tid())) {
                treeNodeNode.set("vecl_selflg", "1");
            } else {
                treeNodeNode.set("vecl_selflg", "0");
            }
            ViewHelper.updateField(viewHolder2.vid, treeNodeNode);
            IViewCreator creator = ViewHelper.getCreator(viewHolder2.vid, "delete");
            if (creator != null) {
                View view = creator.getView();
                view.setClickable(true);
                view.setOnClickListener(DeviceListController.this.new DeleteOnClickListener(viewHolder2.vid, i, creator._node, DeviceListController.this._trans + FileUtils.FILE_EXTENSION_SEPARATOR + ((String) DeviceListController.this._list.get(i))));
            }
            viewHolder2.layout.setOnClickListener(DeviceListController.this.new SelClickListener(viewHolder2.vid, i, creator._node, DeviceListController.this._trans + FileUtils.FILE_EXTENSION_SEPARATOR + ((String) DeviceListController.this._list.get(i))));
            treeNodeNode.set("row_idx", i + "");
        }

        @Override // androidx.recyclerview.widget.RecyclerView.Adapter
        public int getItemCount() {
            return this.dataList.size();
        }
    }

    class SelClickListener implements View.OnClickListener {
        public int _idx;
        protected TreeNode _node;
        protected String _trans;
        protected int _vid;

        SelClickListener(int i, int i2, TreeNode treeNode, String str) {
            this._idx = i2;
            this._vid = i;
            this._node = treeNode;
            this._trans = str;
        }

        @Override // android.view.View.OnClickListener
        public void onClick(View view) {
            TreeNode treeNodeNode = DeviceListController.this._rows.node((String) DeviceListController.this._list.get(this._idx));
            if (treeNodeNode.get("tid").isEmpty()) {
                return;
            }
            UtilsField.updateSelDev(treeNodeNode.get("tid"));
            TreeNode treeNodeCurdev = UtilsField.curdev();
            if (treeNodeCurdev == null || !UtilsField.getDevType(treeNodeCurdev).startsWith("ASD")) {
                if (UtilsField.bleMode()) {
                    UtilsField.updateSelDev(treeNodeNode.get("mac"));
                } else {
                    treeNodeNode.set("track_info", "1");
                    treeNodeNode.set("ontrack", "1");
                    UtilsField.updateSelDev(treeNodeNode.get("tid"));
                    UtilsField.save();
                    CmdHelper.runUpdateState();
                }
                DeviceListController.this._adapter.notifyDataSetChanged();
            }
        }
    }

    class DeleteOnClickListener implements View.OnClickListener {
        public int _idx;
        protected TreeNode _node;
        protected String _trans;
        protected int _vid;

        DeleteOnClickListener(int i, int i2, TreeNode treeNode, String str) {
            this._idx = i2;
            this._vid = i;
            this._node = treeNode;
            this._trans = str;
        }

        @Override // android.view.View.OnClickListener
        public void onClick(View view) {
            if (UtilsField.bleMode()) {
                UtilsField.removeDevs(UtilsField.getDevice(DeviceListController.this._rows.node((String) DeviceListController.this._list.get(this._idx)).get("tid")));
                DeviceListController.this._list.remove(this._idx);
                DeviceListController.this._adapter.notifyDataSetChanged();
            } else {
                DeviceListController.this._delrow = this._idx;
                CmdHelper.viewAction(this._vid, DeviceListController.this._widget, this._node, null, this._trans);
            }
        }
    }

    @Override // com.hyll.Controller.ConfigController
    public void refreshData(int i, TreeNode treeNode) {
        long jCurrentTimeMillis = System.currentTimeMillis();
        if (jCurrentTimeMillis - this.ut < 1500) {
            ViewHelper.updateField(this._vid, this.fields);
        } else {
            this.ut = jCurrentTimeMillis;
            updateData();
        }
    }

    @Override // com.hyll.Controller.ConfigController
    public void onNotify(TreeNode treeNode, TreeNode treeNode2) {
        TreeNode treeNodeNode = treeNode2.node("body");
        String str = treeNode2.get("sys_head.code");
        if (str.equals(this._vcfg.get("txncode")) || str.equals(this._vcfg.get("txncode2"))) {
            Log.e("rows devs", treeNodeNode.node("rows").size() + "");
            if (treeNodeNode.node("rows").size() > 0) {
                UtilsField.resetDevs(treeNodeNode.node("rows"));
            }
            showList();
            this._loaded = 1;
            return;
        }
        if (!str.equals(this._vcfg.get("delcode")) || this._delrow >= this._list.size()) {
            return;
        }
        UtilsField.removeDevs(this._rows.node(this._list.get(this._delrow)));
        this._rows.erase(this._list.get(this._delrow));
        this._list.remove(this._delrow);
        this._delrow = this._list.size();
        MainActivity.runUiThread(new Runnable() { // from class: com.hyll.Controller.DeviceListController.13
            @Override // java.lang.Runnable
            public void run() {
                DeviceListController.this._adapter.addAllData(DeviceListController.this._list);
            }
        });
    }
}
