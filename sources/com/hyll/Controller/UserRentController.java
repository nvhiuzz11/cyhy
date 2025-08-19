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
import com.alipay.sdk.m.l.c;
import com.alipay.sdk.m.u.b;
import com.alipay.sdk.m.x.d;
import com.hyll.Activity.MainActivity;
import com.hyll.Cmd.CmdHelper;
import com.hyll.Cmd.IAction;
import com.hyll.Utils.DateTime;
import com.hyll.Utils.DensityUtil;
import com.hyll.Utils.FileUtils;
import com.hyll.Utils.ImageLoader;
import com.hyll.Utils.MyApplication;
import com.hyll.Utils.ResUtil;
import com.hyll.Utils.TreeNode;
import com.hyll.Utils.UtilsApp;
import com.hyll.View.LImageButton;
import com.hyll.View.MyRelativeLayout;
import com.hyll.ViewCreator.IViewCreator;
import com.hyll.ViewCreator.ViewHelper;
import com.hyll.cyhy2.R;
import com.hyll.export.UtilsDialog;
import com.tencent.connect.common.Constants;
import com.wuxiaolong.pullloadmorerecyclerview.PullLoadMoreRecyclerView;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

/* loaded from: classes2.dex */
public class UserRentController extends ConfigController {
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
    IAction.Delegate hLoadmore;
    IAction.Delegate hRefresh;
    long ut;

    public interface OnVeclChange {
        void onChange();
    }

    public UserRentController(Context context) {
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
        this.ut = 0L;
        this.hRefresh = new IAction.Delegate() { // from class: com.hyll.Controller.UserRentController.11
            @Override // com.hyll.Cmd.IAction.Delegate
            public void beginExecute(int i, TreeNode treeNode) {
            }

            @Override // com.hyll.Cmd.IAction.Delegate
            public void endExecute(int i, TreeNode treeNode) {
            }

            @Override // com.hyll.Cmd.IAction.Delegate
            public void finishExecute(int i, TreeNode treeNode) {
                UtilsDialog.hideWaiting();
                CmdHelper.delSlot(UserRentController.this._slot);
            }

            @Override // com.hyll.Cmd.IAction.Delegate
            public void exceptinExecute(int i, TreeNode treeNode) {
                UtilsDialog.hideWaiting();
            }
        };
        this.hLoadmore = new IAction.Delegate() { // from class: com.hyll.Controller.UserRentController.12
            @Override // com.hyll.Cmd.IAction.Delegate
            public void beginExecute(int i, TreeNode treeNode) {
            }

            @Override // com.hyll.Cmd.IAction.Delegate
            public void endExecute(int i, TreeNode treeNode) {
            }

            @Override // com.hyll.Cmd.IAction.Delegate
            public void finishExecute(int i, TreeNode treeNode) {
                UtilsDialog.hideWaiting();
                CmdHelper.delSlot(UserRentController.this._slot);
            }

            @Override // com.hyll.Cmd.IAction.Delegate
            public void exceptinExecute(int i, TreeNode treeNode) {
                UtilsDialog.hideWaiting();
            }
        };
        this._context = context;
    }

    @Override // com.hyll.Controller.ConfigController
    public void viewDidLoad() {
        this._trans = "mng_rent";
        TreeNode treeNodeNode = UtilsApp.gsTrans().node(this._trans);
        this._rows = treeNodeNode;
        treeNodeNode.clear();
        ControllerHelper.regNotify(this);
        setDevQuery(1);
        findView();
        initView();
        initTitleView();
        setBackground(c.c);
        setTouchBack(this._listView, false);
        this._loaded = 0;
    }

    @Override // com.hyll.Controller.ConfigController
    public synchronized void devQruery() {
        String str = this._vcfg.get("didAppear");
        if (!str.isEmpty() && System.currentTimeMillis() - this._tqry > 10000) {
            this._tqry = System.currentTimeMillis();
            CmdHelper.ctrlAction(this._widget, str, this._vid, this._trans);
        }
    }

    @Override // com.hyll.Controller.ConfigController
    public void viewDidAppear() {
        super.viewDidAppear();
        String str = this._vcfg.get("action");
        if (str.isEmpty()) {
            return;
        }
        if (this._loaded == 0) {
            if (System.currentTimeMillis() - this._tqry > b.a) {
                this._tqry = System.currentTimeMillis();
                CmdHelper.ctrlAction(this._widget, str, this._vid, this._trans);
                return;
            }
            return;
        }
        if (System.currentTimeMillis() - this._tqry > 50000) {
            this._tqry = System.currentTimeMillis();
            CmdHelper.ctrlAction(this._widget, str, this._vid, this._trans);
        }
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
        this._titleView.setBtnLeftOnclickListener(new View.OnClickListener() { // from class: com.hyll.Controller.UserRentController.1
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                ControllerHelper.unregNotify(UserRentController.this);
                ControllerHelper.popControler(false);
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
                this._listView.setOnPullLoadMoreListener(new PullLoadMoreRecyclerView.PullLoadMoreListener() { // from class: com.hyll.Controller.UserRentController.2
                    @Override // com.wuxiaolong.pullloadmorerecyclerview.PullLoadMoreRecyclerView.PullLoadMoreListener
                    public void onRefresh() {
                        Log.e("adapter2", d.p);
                        CmdHelper.viewAction(UserRentController.this._vid, UserRentController.this._widget, UserRentController.this._vcfg, null, UserRentController.this._trans);
                        new Handler(Looper.getMainLooper()).postDelayed(new Runnable() { // from class: com.hyll.Controller.UserRentController.2.1
                            @Override // java.lang.Runnable
                            public void run() {
                                UserRentController.this._listView.setPullLoadMoreCompleted();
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
        IViewCreator creator2 = ViewHelper.getCreator(this._vid, "query");
        if (creator2 != null) {
            EditText editText = (EditText) creator2.getView();
            this._query = editText;
            if (editText != null) {
                editText.setPadding(DensityUtil.dip2px(getContext(), 36.0f), 0, 0, 0);
                this._query.addTextChangedListener(new TextWatcher() { // from class: com.hyll.Controller.UserRentController.3
                    @Override // android.text.TextWatcher
                    public void afterTextChanged(Editable editable) {
                    }

                    @Override // android.text.TextWatcher
                    public void beforeTextChanged(CharSequence charSequence, int i, int i2, int i3) {
                    }

                    @Override // android.text.TextWatcher
                    public void onTextChanged(CharSequence charSequence, int i, int i2, int i3) {
                        String string = charSequence.toString();
                        if (UserRentController.this._lsqry.equals(string)) {
                            return;
                        }
                        UserRentController.this._lsqry = string;
                        if (string.length() > 0) {
                            UserRentController.this.initQuery(string);
                            if (UserRentController.this._llcur != UserRentController.this._lqry) {
                                UserRentController userRentController = UserRentController.this;
                                userRentController._llcur2 = userRentController._llcur;
                            }
                            UserRentController userRentController2 = UserRentController.this;
                            userRentController2._llcur = userRentController2._lqry;
                        } else {
                            UserRentController userRentController3 = UserRentController.this;
                            userRentController3._llcur = userRentController3._llcur2;
                            UserRentController.this._llcur2 = null;
                        }
                        UserRentController.this.updateData();
                    }
                });
            }
        }
        IViewCreator creator3 = ViewHelper.getCreator(this._vid, "all");
        if (creator3 != null) {
            LImageButton lImageButton = (LImageButton) creator3.getView();
            this._all = lImageButton;
            lImageButton.setOnClickListener(new View.OnClickListener() { // from class: com.hyll.Controller.UserRentController.4
                @Override // android.view.View.OnClickListener
                public void onClick(View view) {
                    UserRentController.this.fields.set("cursel", "0");
                    UserRentController userRentController = UserRentController.this;
                    userRentController._cur = userRentController._all;
                    UserRentController userRentController2 = UserRentController.this;
                    userRentController2._llcur = userRentController2._list;
                    UserRentController.this.updateData();
                }
            });
        }
        IViewCreator creator4 = ViewHelper.getCreator(this._vid, "eng2");
        if (creator4 != null) {
            LImageButton lImageButton2 = (LImageButton) creator4.getView();
            this._start = lImageButton2;
            lImageButton2.setOnClickListener(new View.OnClickListener() { // from class: com.hyll.Controller.UserRentController.5
                @Override // android.view.View.OnClickListener
                public void onClick(View view) {
                    UserRentController.this.fields.set("cursel", "1");
                    UserRentController userRentController = UserRentController.this;
                    userRentController._cur = userRentController._start;
                    UserRentController userRentController2 = UserRentController.this;
                    userRentController2._llcur = userRentController2._lstart;
                    UserRentController.this.updateData();
                }
            });
        }
        IViewCreator creator5 = ViewHelper.getCreator(this._vid, "eng1");
        if (creator5 != null) {
            LImageButton lImageButton3 = (LImageButton) creator5.getView();
            this._onl = lImageButton3;
            lImageButton3.setOnClickListener(new View.OnClickListener() { // from class: com.hyll.Controller.UserRentController.6
                @Override // android.view.View.OnClickListener
                public void onClick(View view) {
                    UserRentController.this.fields.set("cursel", "2");
                    UserRentController userRentController = UserRentController.this;
                    userRentController._cur = userRentController._onl;
                    UserRentController userRentController2 = UserRentController.this;
                    userRentController2._llcur = userRentController2._lonl;
                    UserRentController.this.updateData();
                }
            });
        }
        IViewCreator creator6 = ViewHelper.getCreator(this._vid, "ofl");
        if (creator6 != null) {
            LImageButton lImageButton4 = (LImageButton) creator6.getView();
            this._ofl = lImageButton4;
            lImageButton4.setOnClickListener(new View.OnClickListener() { // from class: com.hyll.Controller.UserRentController.7
                @Override // android.view.View.OnClickListener
                public void onClick(View view) {
                    UserRentController.this.fields.set("cursel", "3");
                    UserRentController userRentController = UserRentController.this;
                    userRentController._cur = userRentController._ofl;
                    UserRentController userRentController2 = UserRentController.this;
                    userRentController2._llcur = userRentController2._lofl;
                    UserRentController.this.updateData();
                }
            });
        }
        IViewCreator creator7 = ViewHelper.getCreator(this._vid, "privacy");
        if (creator7 != null) {
            LImageButton lImageButton5 = (LImageButton) creator7.getView();
            this._privacy = lImageButton5;
            lImageButton5.setOnClickListener(new View.OnClickListener() { // from class: com.hyll.Controller.UserRentController.8
                @Override // android.view.View.OnClickListener
                public void onClick(View view) {
                    UserRentController.this.fields.set("cursel", Constants.VIA_TO_TYPE_QZONE);
                    UserRentController userRentController = UserRentController.this;
                    userRentController._cur = userRentController._privacy;
                    UserRentController userRentController2 = UserRentController.this;
                    userRentController2._llcur = userRentController2._lpri;
                    UserRentController.this.updateData();
                }
            });
        }
        IViewCreator creator8 = ViewHelper.getCreator(this._vid, com.alipay.sdk.m.k.b.n);
        if (creator8 != null) {
            LImageButton lImageButton6 = (LImageButton) creator8.getView();
            this._privacy = lImageButton6;
            lImageButton6.setOnClickListener(new View.OnClickListener() { // from class: com.hyll.Controller.UserRentController.9
                @Override // android.view.View.OnClickListener
                public void onClick(View view) {
                    UserRentController.this.fields.set("cursel", "5");
                    UserRentController userRentController = UserRentController.this;
                    userRentController._cur = userRentController._auth;
                    UserRentController userRentController2 = UserRentController.this;
                    userRentController2._llcur = userRentController2._lauth;
                    UserRentController.this.updateData();
                }
            });
        }
        LImageButton lImageButton7 = this._all;
        if (lImageButton7 != null) {
            this._cur = lImageButton7;
            this._llcur = this._list;
            this.fields.set("cursel", "0");
        }
    }

    public void showList(TreeNode treeNode) {
        initList(treeNode);
        updateData();
    }

    public void initQuery(String str) {
        this._lqry.clear();
        for (String str2 : this._rows.enumerator(-1)) {
            TreeNode treeNodeNode = this._rows.node(str2);
            if (treeNodeNode.get("term_name").contains(str)) {
                this._lqry.add(str2);
            }
            if (treeNodeNode.get("prodid").contains(str)) {
                this._lqry.add(str2);
            } else if (treeNodeNode.get("ordersn").contains(str)) {
                this._lqry.add(str2);
            } else if (treeNodeNode.get("creator").contains(str)) {
                this._lqry.add(str2);
            } else if (treeNodeNode.get("term_name").contains(str)) {
                this._lqry.add(str2);
            } else if (treeNodeNode.get("lname").contains(str)) {
                this._lqry.add(str2);
            } else if (treeNodeNode.get("term_id").contains(str)) {
                this._lqry.add(str2);
            }
        }
    }

    public void initList(TreeNode treeNode) {
        DateTime.format(System.currentTimeMillis() / 1000, "YMd", 0);
        this._rows.clear();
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
        Iterator<String> it = treeNode.enumerator(-1).iterator();
        while (it.hasNext()) {
            TreeNode treeNodeNode = treeNode.node(it.next());
            if (!treeNodeNode.get("id").isEmpty()) {
                String str = treeNodeNode.get("id");
                TreeNode treeNodeNode2 = this._rows.node(str);
                treeNodeNode2.replace(treeNodeNode);
                this._list.add(str);
                this._nall++;
                int i = treeNodeNode2.getInt("status");
                if (i == 0) {
                    this._lstart.add(str);
                    this._neng++;
                } else if (i == 2) {
                    this._lonl.add(str);
                    this._nonl++;
                } else if (i == 3) {
                    this._nofl++;
                    this._lofl.add(str);
                } else if (i == 4) {
                    this._nauth++;
                    this._lauth.add(str);
                }
            }
        }
        this.fields.set("all", this._nall + "");
        this.fields.set("eng2", this._neng + "");
        this.fields.set("eng1", this._nonl + "");
        this.fields.set("ofl", this._nofl + "");
        this.fields.set("pri", this._npri + "");
        this.fields.set(com.alipay.sdk.m.k.b.n, this._nauth + "");
    }

    public void updateList() {
        Iterator<String> it = this._rows.enumerator(-1).iterator();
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
        while (it.hasNext()) {
            TreeNode treeNodeNode = this._rows.node(it.next());
            if (!treeNodeNode.get("id").isEmpty()) {
                String str = treeNodeNode.get("id");
                TreeNode treeNodeNode2 = this._rows.node(str);
                treeNodeNode2.replace(treeNodeNode);
                this._list.add(str);
                this._nall++;
                int i = treeNodeNode2.getInt("status");
                if (i == 0) {
                    this._lstart.add(str);
                    this._neng++;
                } else if (i == 2) {
                    this._lonl.add(str);
                    this._nonl++;
                } else if (i == 3) {
                    this._nofl++;
                    this._lofl.add(str);
                } else if (i == 4) {
                    this._nauth++;
                    this._lauth.add(str);
                }
            }
        }
        this.fields.set("all", this._nall + "");
        this.fields.set("eng2", this._neng + "");
        this.fields.set("eng1", this._nonl + "");
        this.fields.set("ofl", this._nofl + "");
        this.fields.set("pri", this._npri + "");
        this.fields.set(com.alipay.sdk.m.k.b.n, this._nauth + "");
    }

    public void updateData() {
        MainActivity._mainAct.runOnUiThread(new Runnable() { // from class: com.hyll.Controller.UserRentController.10
            @Override // java.lang.Runnable
            public void run() {
                ViewHelper.updateField(UserRentController.this._vid, UserRentController.this.fields);
                UserRentController.this._adapter.addAllData(UserRentController.this._llcur);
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
            Log.e("rows ls", this.dataList.size() + "");
            notifyDataSetChanged();
        }

        public void addData(List<String> list) {
            int size = this.dataList.size();
            this.dataList.addAll(list);
            Log.e("rows ls", this.dataList.size() + "");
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
            TreeNode treeNodeNode = UserRentController.this._rows.node(this.dataList.get(i));
            if (UserRentController.this._vcfg.get("tbcell_field").isEmpty()) {
                return -1;
            }
            if (UserRentController.this._vcfg.has("dict")) {
                return UserRentController.this._vcfg.node("dict").getInt(treeNodeNode.get(UserRentController.this._vcfg.get("tbcell_field")));
            }
            return treeNodeNode.getInt(UserRentController.this._vcfg.get("tbcell_field"));
        }

        @Override // androidx.recyclerview.widget.RecyclerView.Adapter
        public ViewHolder onCreateViewHolder(ViewGroup viewGroup, int i) {
            Rect rect = new Rect();
            Log.e("adapter2", "onCreateViewHolder" + this.dataList.size());
            String str = UserRentController.this._vcfg.get("cell_widget");
            if (str.isEmpty()) {
                return null;
            }
            if (i >= 0) {
                str = str + i;
            }
            TreeNode treeNodeNode = UserRentController.this._widget.node(str);
            MyRelativeLayout myRelativeLayout = new MyRelativeLayout(UserRentController.this.getContext());
            ViewHolder viewHolder = UserRentController.this.new ViewHolder(myRelativeLayout);
            viewHolder.layout = myRelativeLayout;
            viewHolder.layout._iw = MainActivity.width();
            viewHolder.layout._ih = (treeNodeNode.getInt("height") * viewHolder.layout._iw) / treeNodeNode.getInt("width");
            viewHolder.layout._vw = treeNodeNode.getInt("width");
            viewHolder.layout._vh = treeNodeNode.getInt("height");
            viewHolder.layout.setLayoutParams(new RelativeLayout.LayoutParams(viewHolder.layout._iw, viewHolder.layout._ih));
            viewHolder.vid = ViewHelper.create(UserRentController.this._widget, treeNodeNode, viewHolder.layout, rect);
            String str2 = UserRentController.this._vcfg.get("background.image");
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
            } else if (UserRentController.this._vcfg.has("background.layer")) {
                IViewCreator creator = ViewHelper.getCreator(viewHolder.vid, "background");
                if (creator != null) {
                    creator.getView().setBackground(DensityUtil.getLayerPress(UserRentController.this._vcfg.node("background.layer")));
                } else {
                    creator.getView().setBackground(DensityUtil.getLayerStatus(UserRentController.this._vcfg.node("background.layer")));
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
            ViewHelper.setTrans(viewHolder2.vid, UserRentController.this._trans + FileUtils.FILE_EXTENSION_SEPARATOR + this.dataList.get(i));
            TreeNode treeNodeNode = UserRentController.this._rows.node(this.dataList.get(i));
            if (treeNodeNode.getLong("eddt") < jCurrentTimeMillis) {
                treeNodeNode.set("order_lef_st", "0");
            } else {
                treeNodeNode.set("order_lef_st", "1");
            }
            ViewHelper.updateField(viewHolder2.vid, treeNodeNode);
            treeNodeNode.set("row_idx", i + "");
        }

        @Override // androidx.recyclerview.widget.RecyclerView.Adapter
        public int getItemCount() {
            return this.dataList.size();
        }
    }

    @Override // com.hyll.Controller.ConfigController
    public void refreshData(int i, TreeNode treeNode) {
        long jCurrentTimeMillis = System.currentTimeMillis();
        if (jCurrentTimeMillis - this.ut < 15000) {
            return;
        }
        this.ut = jCurrentTimeMillis;
    }

    @Override // com.hyll.Controller.ConfigController
    public void onNotify(TreeNode treeNode, TreeNode treeNode2) {
        TreeNode treeNodeNode = treeNode2.node("body");
        String str = treeNode2.get("sys_head.code");
        if (str.equals(this._vcfg.get("txncode"))) {
            Log.e("rows", treeNodeNode.node("rows").size() + "");
            showList(treeNodeNode.node("rows"));
            this._loaded = 1;
            return;
        }
        if (str.equals("602119")) {
            String str2 = treeNodeNode.get("prodid");
            if (str2.isEmpty() || !this._rows.has(str2)) {
                return;
            }
            this._rows.node(str2).set("prodid", str2);
            updateList();
            return;
        }
        if (str.equals("602117")) {
            String str3 = treeNodeNode.get("id");
            if (str3.isEmpty()) {
                return;
            }
            this._rows.erase(str3);
            updateList();
        }
    }
}
