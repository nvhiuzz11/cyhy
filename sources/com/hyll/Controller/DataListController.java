package com.hyll.Controller;

import android.content.Context;
import android.graphics.Rect;
import android.graphics.drawable.ColorDrawable;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.ListAdapter;
import android.widget.ListView;
import com.alipay.sdk.m.l.c;
import com.alipay.sdk.m.u.b;
import com.hyll.Activity.MainActivity;
import com.hyll.Cmd.CmdHelper;
import com.hyll.Utils.FileUtils;
import com.hyll.Utils.ImageLoader;
import com.hyll.Utils.ResUtil;
import com.hyll.Utils.TreeNode;
import com.hyll.Utils.UtilsApp;
import com.hyll.Utils.UtilsField;
import com.hyll.View.MyRelativeLayout;
import com.hyll.ViewCreator.IViewCreator;
import com.hyll.ViewCreator.ViewHelper;
import com.hyll.cyhy2.R;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

/* loaded from: classes2.dex */
public class DataListController extends ConfigController {
    private MyListAdapter _adapter;
    private List<String> _list;
    protected TreeNode _rows;
    private ListView mListView;
    public long queryTime;

    @Override // com.hyll.Controller.ConfigController
    public void refreshData(int i, TreeNode treeNode) {
    }

    public DataListController(Context context) {
        super(context);
        this._list = new ArrayList();
        this.queryTime = 0L;
        this._context = context;
    }

    @Override // com.hyll.Controller.ConfigController
    public String getName() {
        return getClass().getSimpleName();
    }

    @Override // com.hyll.Controller.ConfigController
    public void onResize() {
        onResizeView(0);
        setBackground(c.c);
        ViewHelper.onResize(this._vid);
    }

    @Override // com.hyll.Controller.ConfigController
    public void viewDidLoad() {
        if (this._vcfg.get("trans").isEmpty()) {
            this._trans = "datalist";
        } else {
            this._trans = this._vcfg.get("trans");
        }
        TreeNode treeNodeNode = UtilsApp.gsTrans().node(this._trans);
        this._rows = treeNodeNode;
        treeNodeNode.clear();
        findView();
        initView();
        initFormTitleView();
        setBackground(c.c);
        ControllerHelper.regNotify(this);
        setTouchBack(this.mListView, false);
    }

    private void initView() {
        loadView(0);
        IViewCreator creator = ViewHelper.getCreator(this._vid, "listview");
        if (creator != null) {
            this.mListView = (ListView) creator.getView();
            MyListAdapter myListAdapter = new MyListAdapter(this._context);
            this._adapter = myListAdapter;
            this.mListView.setAdapter((ListAdapter) myListAdapter);
            this.mListView.setDivider(new ColorDrawable(0));
        }
    }

    public final class ViewHolder {
        public MyRelativeLayout layout;
        public int vid = -1;

        public ViewHolder() {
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
            if (DataListController.this._list == null) {
                return 0;
            }
            return DataListController.this._list.size();
        }

        @Override // android.widget.Adapter
        public View getView(int i, View view, ViewGroup viewGroup) {
            ViewHolder viewHolder;
            Rect rect = new Rect();
            if (view == null) {
                String str = DataListController.this._vcfg.get("tbcell");
                if (str.isEmpty()) {
                    str = DataListController.this._vcfg.get("cell_widget");
                }
                if (str.isEmpty()) {
                    return null;
                }
                TreeNode treeNodeNode = DataListController.this._widget.node(str);
                viewHolder = DataListController.this.new ViewHolder();
                View viewInflate = this.mInflater.inflate(R.layout.fragment_table_panel, (ViewGroup) null);
                viewHolder.layout = (MyRelativeLayout) viewInflate.findViewById(R.id.layout);
                Rect rectPushRect = MainActivity._mainAct.pushRect();
                viewHolder.layout._iw = rectPushRect.width();
                viewHolder.layout._ih = (treeNodeNode.getInt("height") * rectPushRect.width()) / treeNodeNode.getInt("width");
                viewHolder.layout._vw = treeNodeNode.getInt("width");
                viewHolder.layout._vh = treeNodeNode.getInt("height");
                viewHolder.vid = ViewHelper.create(DataListController.this._widget, treeNodeNode, viewHolder.layout, rect);
                viewInflate.setTag(viewHolder);
                String str2 = DataListController.this._cfg.get("background.image");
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
            TreeNode treeNodeNode2 = DataListController.this._rows.node((String) DataListController.this._list.get(i));
            treeNodeNode2.set("idx", i + "");
            ViewHelper.setTrans(viewHolder.vid, DataListController.this._trans + FileUtils.FILE_EXTENSION_SEPARATOR + ((String) DataListController.this._list.get(i)));
            ViewHelper.updateField(viewHolder.vid, treeNodeNode2);
            return view;
        }
    }

    @Override // com.hyll.Controller.ConfigController
    public void viewDidAppear() {
        if (this._vcfg != null && !UtilsField.bleMode() && System.currentTimeMillis() - this.queryTime > b.a) {
            this.queryTime = System.currentTimeMillis();
            String str = this._vcfg.get("didAppear");
            if (!str.isEmpty()) {
                CmdHelper.ctrlAction(this._widget, str, this._vid, this._trans);
            }
        }
        super.viewDidAppear();
    }

    @Override // com.hyll.Controller.ConfigController
    public void viewDidDisappear() {
        super.viewDidDisappear();
    }

    @Override // com.hyll.Controller.ConfigController
    public void onNotify(TreeNode treeNode, final TreeNode treeNode2) {
        int i;
        int i2;
        treeNode2.node("body");
        String str = treeNode2.get("sys_head.code");
        if (str.equals(this._vcfg.get("txncode"))) {
            setData(treeNode2.node("body.rows"));
            return;
        }
        if (str.equals(this._vcfg.get("updcode")) || str.equals(this._vcfg.get("updcode2")) || str.equals(this._vcfg.get("updcode3"))) {
            if (treeNode2.get("body.idx").isEmpty() || this._list.size() <= (i = treeNode2.getInt("body.idx"))) {
                return;
            }
            this._rows.node(this._list.get(i)).copy(treeNode2.node("body"));
            MainActivity.topActivity().runOnUiThread(new Runnable() { // from class: com.hyll.Controller.DataListController.1
                @Override // java.lang.Runnable
                public void run() {
                    DataListController.this._adapter.notifyDataSetChanged();
                }
            });
            return;
        }
        if (str.equals(this._vcfg.get("addcode"))) {
            MainActivity.topActivity().runOnUiThread(new Runnable() { // from class: com.hyll.Controller.DataListController.2
                @Override // java.lang.Runnable
                public void run() {
                    int size = DataListController.this._list.size() + 1;
                    int i3 = size + 1;
                    String str2 = String.format("[%04X]", Integer.valueOf(size));
                    while (DataListController.this._rows.has(str2)) {
                        str2 = String.format("[%04X]", Integer.valueOf(i3));
                        i3++;
                    }
                    DataListController.this._list.add(str2);
                    DataListController.this._rows.node(str2).copy(treeNode2.node("body"));
                    DataListController.this._adapter.notifyDataSetChanged();
                }
            });
            return;
        }
        if (!str.equals(this._vcfg.get("delcode")) || treeNode2.get("body.idx").isEmpty() || this._list.size() <= (i2 = treeNode2.getInt("body.idx"))) {
            return;
        }
        this._rows.erase(this._list.get(i2));
        this._list.remove(i2);
        MainActivity.topActivity().runOnUiThread(new Runnable() { // from class: com.hyll.Controller.DataListController.3
            @Override // java.lang.Runnable
            public void run() {
                DataListController.this._adapter.notifyDataSetChanged();
            }
        });
    }

    public void setData(TreeNode treeNode) {
        this._list.clear();
        this._rows.clear();
        this._rows.copy(treeNode);
        Iterator<String> it = this._rows.enumerator(-1).iterator();
        while (it.hasNext()) {
            this._list.add(it.next());
        }
        MainActivity.topActivity().runOnUiThread(new Runnable() { // from class: com.hyll.Controller.DataListController.4
            @Override // java.lang.Runnable
            public void run() {
                DataListController.this._adapter.notifyDataSetChanged();
            }
        });
    }
}
