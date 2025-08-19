package com.hyll.Controller;

import android.content.Context;
import android.graphics.Rect;
import android.os.Handler;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.BaseAdapter;
import android.widget.ListAdapter;
import android.widget.ListView;
import android.widget.RelativeLayout;
import com.alipay.sdk.m.k.b;
import com.alipay.sdk.m.l.c;
import com.hyll.Activity.MainActivity;
import com.hyll.Cmd.CmdHelper;
import com.hyll.Controller.ConfigController;
import com.hyll.Utils.FileUtils;
import com.hyll.Utils.ImageLoader;
import com.hyll.Utils.Lang;
import com.hyll.Utils.ResUtil;
import com.hyll.Utils.TreeNode;
import com.hyll.Utils.UtilsApp;
import com.hyll.View.ActionSheetDialog;
import com.hyll.View.MyRelativeLayout;
import com.hyll.ViewCreator.IViewCreator;
import com.hyll.ViewCreator.ViewHelper;
import com.hyll.cyhy2.R;
import com.hyll.export.UtilsDialog;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

/* loaded from: classes2.dex */
public class AuthController extends ConfigController {
    private MyListAdapter _adapter;
    private List<String> _list;
    protected RelativeLayout _root;
    protected TreeNode _rows;
    private View mAdd;
    private ListView mListView;

    @Override // com.hyll.Controller.ConfigController
    public void refreshData(int i, TreeNode treeNode) {
    }

    public AuthController(Context context) {
        super(context);
        this._list = new ArrayList();
        this._context = context;
        this._trans = b.n;
        this._loaded = 0;
    }

    @Override // com.hyll.Controller.ConfigController
    public String getName() {
        return getClass().getSimpleName();
    }

    @Override // com.hyll.Controller.ConfigController
    public void viewDidLoad() {
        ControllerHelper.regNotify(this);
        this._trans = b.n;
        TreeNode treeNodeNode = UtilsApp.gsTrans().node(b.n);
        this._rows = treeNodeNode;
        treeNodeNode.clear();
        findView();
        initView();
        initTitleView();
        setBackground(c.c);
        this._loaded = 0;
        setTouchBack(this.mListView, false);
    }

    @Override // com.hyll.Controller.ConfigController
    protected void findView() {
        super.findView();
        this._root = this;
    }

    protected void initTitleView() {
        View view;
        if (!this._vcfg.get("titlebar.hide").equals("1")) {
            this._titleView.setBtnLeftOnclickListener(new View.OnClickListener() { // from class: com.hyll.Controller.AuthController.1
                @Override // android.view.View.OnClickListener
                public void onClick(View view2) {
                    ControllerHelper.popControler(true);
                }
            });
        }
        if (!ViewHelper.checkMenuRole("auth_add") && (view = this.mAdd) != null) {
            view.setVisibility(8);
        }
        this._titleView.setBtnRightOnclickListener(new View.OnClickListener() { // from class: com.hyll.Controller.AuthController.2
            @Override // android.view.View.OnClickListener
            public void onClick(View view2) {
                AuthController.this.onAddClick();
            }
        });
    }

    private void initView() {
        if (loadView(0) != 0) {
            return;
        }
        IViewCreator creator = ViewHelper.getCreator(this._vid, "listview");
        if (creator != null) {
            ListView listView = (ListView) creator.getView();
            this.mListView = listView;
            if (listView != null) {
                MyListAdapter myListAdapter = new MyListAdapter(this._context);
                this._adapter = myListAdapter;
                this.mListView.setAdapter((ListAdapter) myListAdapter);
                this.mListView.setDivider(null);
                this.mListView.setOnItemClickListener(new AdapterView.OnItemClickListener() { // from class: com.hyll.Controller.AuthController.3
                    @Override // android.widget.AdapterView.OnItemClickListener
                    public void onItemClick(AdapterView<?> adapterView, View view, int i, long j) {
                        AuthController.this.onItemClickHis(i);
                    }
                });
            }
        }
        IViewCreator creator2 = ViewHelper.getCreator(this._vid, "add");
        if (creator2 != null) {
            try {
                View view = creator2.getView();
                this.mAdd = view;
                view.setOnClickListener(new View.OnClickListener() { // from class: com.hyll.Controller.AuthController.4
                    @Override // android.view.View.OnClickListener
                    public void onClick(View view2) {
                        AuthController.this.onAddClick();
                    }
                });
            } catch (Exception unused) {
            }
        }
    }

    protected void onAddClick() {
        int i = 1;
        ActionSheetDialog canceledOnTouchOutside = new ActionSheetDialog(ConfigActivity.topActivity()).builder().setCancelable(true).setCanceledOnTouchOutside(true);
        if (ViewHelper.checkMenuRole("auth_tempusr")) {
            canceledOnTouchOutside.addSheetItem(Lang.get("lang.auth.menu.auth_add_phone"), ActionSheetDialog.SheetItemColor.Blue, new ActionSheetDialog.OnSheetItemClickListener() { // from class: com.hyll.Controller.AuthController.5
                @Override // com.hyll.View.ActionSheetDialog.OnSheetItemClickListener
                public void onClick(int i2) {
                    CmdHelper.ctrlAction(AuthController.this._widget, "actions.auth.phone", AuthController.this._vid, AuthController.this._cfg.get("session_trans"));
                }
            });
        } else {
            i = 0;
        }
        if (ViewHelper.checkMenuRole("auth_share")) {
            canceledOnTouchOutside.addSheetItem(Lang.get("lang.auth.menu.auth_add_share"), ActionSheetDialog.SheetItemColor.Blue, new ActionSheetDialog.OnSheetItemClickListener() { // from class: com.hyll.Controller.AuthController.6
                @Override // com.hyll.View.ActionSheetDialog.OnSheetItemClickListener
                public void onClick(int i2) {
                    CmdHelper.ctrlAction(AuthController.this._widget, "actions.auth.share", AuthController.this._vid, AuthController.this._cfg.get("session_trans"));
                }
            });
            i++;
        }
        if (ViewHelper.checkMenuRole("auth_watch")) {
            canceledOnTouchOutside.addSheetItem(Lang.get("lang.auth.menu.auth_add_watch"), ActionSheetDialog.SheetItemColor.Blue, new ActionSheetDialog.OnSheetItemClickListener() { // from class: com.hyll.Controller.AuthController.7
                @Override // com.hyll.View.ActionSheetDialog.OnSheetItemClickListener
                public void onClick(int i2) {
                    CmdHelper.ctrlAction(AuthController.this._widget, "actions.auth.watch", AuthController.this._vid, AuthController.this._cfg.get("session_trans"));
                }
            });
            i++;
        }
        if (i > 0) {
            canceledOnTouchOutside.show();
        } else {
            UtilsDialog.showAlert("lang.common.alert.not_open", (Handler) null);
        }
    }

    protected void onItemClickHis(int i) {
        TreeNode treeNodeNode = this._rows.node(this._list.get(i));
        UtilsApp.gsSwap().clear();
        UtilsApp.gsSwap().copy(treeNodeNode);
        CmdHelper.execute(this._widget, this._vcfg.node("table.sections"), true, this._trans);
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
            if (AuthController.this._list == null) {
                return 0;
            }
            return AuthController.this._list.size();
        }

        @Override // android.widget.Adapter
        public View getView(int i, View view, ViewGroup viewGroup) {
            ViewHolder viewHolder;
            Rect rect = new Rect();
            if (view == null) {
                String str = AuthController.this._vcfg.get("cell_widget");
                if (str.isEmpty()) {
                    return null;
                }
                TreeNode treeNodeNode = AuthController.this._widget.node(str);
                viewHolder = new ViewHolder();
                View viewInflate = this.mInflater.inflate(R.layout.fragment_table_panel, (ViewGroup) null);
                viewHolder.layout = (MyRelativeLayout) viewInflate.findViewById(R.id.layout);
                viewHolder.layout._iw = ConfigActivity._width;
                Rect rectPushRect = MainActivity._mainAct.pushRect();
                if (rectPushRect.width() > 0) {
                    viewHolder.layout._iw = rectPushRect.width();
                }
                viewHolder.layout._ih = (treeNodeNode.getInt("height") * viewHolder.layout._iw) / treeNodeNode.getInt("width");
                viewHolder.layout._vw = treeNodeNode.getInt("width");
                viewHolder.layout._vh = treeNodeNode.getInt("height");
                viewHolder.vid = ViewHelper.create(AuthController.this._widget, treeNodeNode, viewHolder.layout, rect);
                viewInflate.setTag(viewHolder);
                String str2 = AuthController.this._cfg.get("background.image");
                if (!str2.isEmpty()) {
                    viewHolder.layout.setBackgroundResource(0);
                    if (str2.charAt(0) == '@') {
                        int draw = ResUtil.getDraw(str2);
                        if (draw > 0) {
                            viewHolder.layout.setBackgroundResource(draw);
                        }
                    } else {
                        viewHolder.layout.setBackground(ImageLoader.getDrawable(ConfigActivity.topActivity(), str2));
                    }
                } else {
                    viewHolder.layout.setBackgroundResource(R.drawable.transparent);
                }
                view = viewInflate;
            } else {
                viewHolder = (ViewHolder) view.getTag();
                if (viewHolder.vid == -1) {
                    ViewHelper.release(viewHolder.vid);
                }
            }
            ViewHelper.setTrans(viewHolder.vid, "auth." + ((String) AuthController.this._list.get(i)));
            ViewHelper.updateField(viewHolder.vid, AuthController.this._rows.node((String) AuthController.this._list.get(i)));
            IViewCreator creator = ViewHelper.getCreator(viewHolder.vid, "delete");
            if (creator != null) {
                View view2 = creator.getView();
                view2.setClickable(true);
                view2.setOnClickListener(new ConfigController.ListDeleteOnClickListener(viewHolder.vid, i, creator._node, AuthController.this._trans + FileUtils.FILE_EXTENSION_SEPARATOR + ((String) AuthController.this._list.get(i))));
            }
            return view;
        }
    }

    @Override // com.hyll.Controller.ConfigController
    public void viewDidAppear() {
        super.viewDidAppear();
        ControllerHelper.regNotify(this);
        if (this._vcfg == null || this._loaded == 1) {
            return;
        }
        String str = this._vcfg.get("didAppear");
        if (str.isEmpty()) {
            return;
        }
        CmdHelper.ctrlAction(this._widget, str, this._vid, this._trans);
    }

    @Override // com.hyll.Controller.ConfigController
    public void viewDidDisappear() {
        super.viewDidDisappear();
    }

    @Override // com.hyll.Controller.ConfigController
    public void onNotify(TreeNode treeNode, TreeNode treeNode2) throws NumberFormatException {
        int i;
        int i2;
        TreeNode treeNodeNode = treeNode2.node("body");
        String str = treeNode2.get("sys_head.code");
        if (str.equals(this._vcfg.get("txncode"))) {
            this._loaded = 1;
            this._rows.clear();
            this._rows.copy(treeNode2.node("body.rows"));
            setData();
            return;
        }
        if (str.equals(this._vcfg.get("addcode"))) {
            int size = this._list.size();
            TreeNode treeNodeNode2 = null;
            String str2 = treeNodeNode.get("auth_lname");
            if (str2.isEmpty()) {
                return;
            }
            if (size > 0) {
                int i3 = 0;
                while (true) {
                    if (i3 >= size) {
                        break;
                    }
                    TreeNode treeNodeNode3 = this._rows.node(this._list.get(i3));
                    if (treeNodeNode3.get("auth_lname").equals(str2)) {
                        treeNodeNode2 = treeNodeNode3;
                        break;
                    }
                    i3++;
                }
                if (treeNodeNode2 == null) {
                    try {
                        int i4 = size - 1;
                        if (this._list.get(i4).charAt(0) == '[') {
                            String str3 = this._list.get(i4);
                            i2 = Integer.parseInt(str3.substring(1, str3.length() - 1));
                        } else {
                            i2 = Integer.parseInt(this._list.get(i4));
                        }
                        i = i2 + 1;
                    } catch (Exception e) {
                        int size2 = this._list.size() + 1000;
                        e.printStackTrace();
                        i = size2;
                    }
                    String str4 = String.format("[%04X]", Integer.valueOf(i));
                    this._list.add(str4);
                    treeNodeNode2 = this._rows.node(str4);
                }
            } else {
                String str5 = String.format("[%04X]", 0);
                this._list.add(str5);
                treeNodeNode2 = this._rows.node(str5);
            }
            treeNodeNode2.copy(treeNodeNode);
            setData();
            return;
        }
        if (!str.equals(this._vcfg.get("delcode")) || this._delrow >= this._list.size()) {
            return;
        }
        this._rows.erase(this._list.get(this._delrow));
        this._list.remove(this._delrow);
        this._delrow = this._list.size();
        MainActivity.runUiThread(new Runnable() { // from class: com.hyll.Controller.AuthController.8
            @Override // java.lang.Runnable
            public void run() {
                AuthController.this._adapter.notifyDataSetChanged();
            }
        });
    }

    public void setData() {
        UtilsDialog.hideWaiting();
        CmdHelper.delSlot(this._slot);
        this._list.clear();
        Iterator<String> it = this._rows.enumerator(-1).iterator();
        while (it.hasNext()) {
            this._list.add(it.next());
        }
        MainActivity.runUiThread(new Runnable() { // from class: com.hyll.Controller.AuthController.9
            @Override // java.lang.Runnable
            public void run() {
                AuthController.this._adapter.notifyDataSetChanged();
            }
        });
    }
}
