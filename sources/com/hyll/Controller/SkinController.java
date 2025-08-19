package com.hyll.Controller;

import android.content.Context;
import android.graphics.Rect;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.BaseAdapter;
import android.widget.ListAdapter;
import android.widget.ListView;
import android.widget.RelativeLayout;
import com.alipay.sdk.m.l.c;
import com.alipay.sdk.m.p0.b;
import com.hyll.Activity.MainActivity;
import com.hyll.Cmd.CmdHelper;
import com.hyll.Data.DataHelper;
import com.hyll.Utils.ImageLoader;
import com.hyll.Utils.Lang;
import com.hyll.Utils.ResUtil;
import com.hyll.Utils.ToastUtil;
import com.hyll.Utils.TreeNode;
import com.hyll.Utils.UtilsApp;
import com.hyll.Utils.UtilsField;
import com.hyll.View.MyRelativeLayout;
import com.hyll.ViewCreator.IViewCreator;
import com.hyll.ViewCreator.ViewHelper;
import com.hyll.cyhy2.R;
import java.util.ArrayList;
import java.util.List;

/* loaded from: classes2.dex */
public class SkinController extends ConfigController {
    private MyListAdapter _adapter;
    private List<String> _list;
    protected RelativeLayout _root;
    protected TreeNode _rows;
    String cursel;
    private View mAdd;
    private View mBaseView;
    private ListView mListView;
    private String mode;
    public long queryTime;

    @Override // com.hyll.Controller.ConfigController
    public void refreshData(int i, TreeNode treeNode) {
    }

    public SkinController(Context context) {
        super(context);
        this.mode = "";
        this._list = new ArrayList();
        this.cursel = "";
        this.queryTime = 0L;
        this._context = context;
    }

    @Override // com.hyll.Controller.ConfigController
    public String getName() {
        return getClass().getSimpleName();
    }

    @Override // com.hyll.Controller.ConfigController
    public void viewDidLoad() {
        TreeNode treeNodeNode = UtilsApp.gsTrans().node("skin");
        this._rows = treeNodeNode;
        treeNodeNode.clear();
        findView();
        initView();
        initTitleView();
        setBackground(c.c);
        setTouchBack(this.mListView, false);
        this._loaded = 0;
        this.mode = this._vcfg.get(UnLockController.MODE);
    }

    @Override // com.hyll.Controller.ConfigController
    protected void findView() {
        super.findView();
        this._root = this;
    }

    protected void initTitleView() {
        this._titleView.setBtnLeftOnclickListener(new View.OnClickListener() { // from class: com.hyll.Controller.SkinController.1
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                ControllerHelper.popControler(false);
            }
        });
    }

    private void initView() {
        IViewCreator creator;
        if (loadView(0) == 0 && (creator = ViewHelper.getCreator(this._vid, "listview")) != null) {
            ListView listView = (ListView) creator.getView();
            this.mListView = listView;
            if (listView != null) {
                MyListAdapter myListAdapter = new MyListAdapter(this._context);
                this._adapter = myListAdapter;
                this.mListView.setAdapter((ListAdapter) myListAdapter);
                this.mListView.setOnItemClickListener(new AdapterView.OnItemClickListener() { // from class: com.hyll.Controller.SkinController.2
                    @Override // android.widget.AdapterView.OnItemClickListener
                    public void onItemClick(AdapterView<?> adapterView, View view, int i, long j) {
                        SkinController.this.onItemClickHis(i);
                    }
                });
            }
        }
    }

    protected void onItemClickHis(int i) {
        if (i >= this._list.size()) {
            return;
        }
        TreeNode treeNodeNode = this._rows.node(this._list.get(i));
        if (treeNodeNode != null) {
            if (!this.cursel.isEmpty()) {
                this._rows.node(this.cursel).set("selflg", "0");
            }
            String str = treeNodeNode.get(b.d);
            if (!str.isEmpty()) {
                DataHelper.setcfg("config.setting.skincolor", str);
                treeNodeNode.set("selflg", "1");
                UtilsField.saveLogin();
            }
            this.cursel = this._list.get(i);
        }
        MainActivity.runUiThread(new Runnable() { // from class: com.hyll.Controller.SkinController.3
            @Override // java.lang.Runnable
            public void run() {
                SkinController.this._adapter.notifyDataSetChanged();
            }
        });
    }

    public void setData(TreeNode treeNode) {
        this._list.clear();
        this._rows.clear();
        this._rows.copy(treeNode);
        String str = DataHelper.getcfg("config.setting.skincolor");
        for (String str2 : this._rows.enumerator(-1)) {
            TreeNode treeNodeNode = this._rows.node(str2);
            if (treeNodeNode.get(b.d).equals(str)) {
                treeNodeNode.set("selflg", "1");
                this.cursel = str2;
            }
            this._list.add(str2);
        }
        MainActivity.runUiThread(new Runnable() { // from class: com.hyll.Controller.SkinController.4
            @Override // java.lang.Runnable
            public void run() {
                SkinController.this._adapter.notifyDataSetChanged();
            }
        });
    }

    static class ViewHolder {
        public MyRelativeLayout layout;
        public int vid = -1;

        ViewHolder() {
        }
    }

    public class MyListAdapter extends BaseAdapter {
        private LayoutInflater mInflater;

        @Override // android.widget.Adapter
        public Object getItem(int i) {
            return null;
        }

        @Override // android.widget.Adapter
        public long getItemId(int i) {
            return 0L;
        }

        public MyListAdapter(Context context) {
            this.mInflater = LayoutInflater.from(context);
        }

        @Override // android.widget.Adapter
        public int getCount() {
            if (SkinController.this._list == null) {
                return 0;
            }
            return SkinController.this._list.size();
        }

        @Override // android.widget.Adapter
        public View getView(int i, View view, ViewGroup viewGroup) {
            ViewHolder viewHolder;
            Rect rect = new Rect();
            if (view == null) {
                String str = SkinController.this._vcfg.get("cell_widget");
                if (str.isEmpty()) {
                    return this.mInflater.inflate(R.layout.fragment_table_panel, (ViewGroup) null);
                }
                TreeNode treeNodeNode = SkinController.this._widget.node(str);
                viewHolder = new ViewHolder();
                View viewInflate = this.mInflater.inflate(R.layout.fragment_table_panel, (ViewGroup) null);
                viewHolder.layout = (MyRelativeLayout) viewInflate.findViewById(R.id.layout);
                viewHolder.layout._iw = ConfigActivity._width;
                viewHolder.layout._ih = (treeNodeNode.getInt("height") * ConfigActivity._width) / treeNodeNode.getInt("width");
                viewHolder.layout._vw = treeNodeNode.getInt("width");
                viewHolder.layout._vh = treeNodeNode.getInt("height");
                viewHolder.vid = ViewHelper.create(SkinController.this._widget, treeNodeNode, viewHolder.layout, rect);
                viewInflate.setTag(viewHolder);
                String str2 = SkinController.this._cfg.get("background.image");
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
                        viewHolder.layout.setBackground(ImageLoader.getDrawable(ConfigActivity.topActivity(), str2));
                    }
                }
                view = viewInflate;
            } else {
                viewHolder = (ViewHolder) view.getTag();
                if (viewHolder.vid == -1) {
                    ViewHelper.release(viewHolder.vid);
                }
            }
            TreeNode treeNodeNode2 = SkinController.this._rows.node((String) SkinController.this._list.get(i));
            ViewHelper.setTrans(viewHolder.vid, "skin." + ((String) SkinController.this._list.get(i)));
            ViewHelper.updateField(viewHolder.vid, treeNodeNode2);
            return view;
        }
    }

    @Override // com.hyll.Controller.ConfigController
    public void viewDidAppear() {
        super.viewDidAppear();
        ControllerHelper.regNotify(this);
        if (this._vcfg != null) {
            String str = this._vcfg.get("tips");
            if (!str.isEmpty()) {
                ToastUtil.makeText(Lang.get(str), 17);
            }
        }
        if (this.mode.equals("color")) {
            setData(UtilsApp.gsAppCfg().node("widget.skin.colors"));
        } else if (System.currentTimeMillis() - this.queryTime > 1000) {
            this.queryTime = System.currentTimeMillis();
            CmdHelper.ctrlAction(this._widget, this._vcfg.get("didAppear"), this._vid, this._trans);
        }
    }

    @Override // com.hyll.Controller.ConfigController
    public void viewDidDisappear() {
        super.viewDidDisappear();
        ControllerHelper.unregNotify(this);
    }

    @Override // com.hyll.Controller.ConfigController
    public void onNotify(TreeNode treeNode, TreeNode treeNode2) {
        treeNode2.node("body");
        String str = treeNode2.get("sys_head.code");
        if (str.equals(this._vcfg.get("txncode"))) {
            setData(treeNode2.node("body.rows"));
        } else if (str.equals(this._vcfg.get("delcode"))) {
            setData(treeNode2.node("body.rows"));
        }
    }
}
