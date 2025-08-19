package com.hyll.Controller;

import android.content.Context;
import android.graphics.Rect;
import android.os.Handler;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.ImageButton;
import android.widget.ListAdapter;
import android.widget.ListView;
import android.widget.RelativeLayout;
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
import com.hyll.Utils.UtilsField;
import com.hyll.View.ActionSheetDialog;
import com.hyll.View.MyRelativeLayout;
import com.hyll.ViewCreator.IViewCreator;
import com.hyll.ViewCreator.ViewHelper;
import com.hyll.cyhy2.R;
import com.hyll.export.UtilsDialog;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Set;

/* loaded from: classes2.dex */
public class ModelListController extends ConfigController {
    private MyListAdapter _adapter;
    public long _init;
    private List<String> _list;
    protected TreeNode _models;
    private String _modtrans;
    protected RelativeLayout _root;
    protected TreeNode _rows;
    private String _tid;
    private ImageButton mAdd;
    private View mBaseView;
    private ListView mListView;
    public long queryTime;

    public interface onHisListCallback {
        void playHistory();
    }

    @Override // com.hyll.Controller.ConfigController
    public void refreshData(int i, TreeNode treeNode) {
    }

    public ModelListController(Context context) {
        super(context);
        this._models = new TreeNode();
        this._rows = null;
        this._list = new ArrayList();
        this.queryTime = 0L;
        this._init = 0L;
        this._context = context;
        this._modtrans = "modules";
    }

    @Override // com.hyll.Controller.ConfigController
    public String getName() {
        return getClass().getSimpleName();
    }

    @Override // com.hyll.Controller.ConfigController
    public void viewDidLoad() {
        this._modtrans = "modules";
        TreeNode treeNodeNode = UtilsApp.gsTrans().node(this._modtrans);
        this._rows = treeNodeNode;
        treeNodeNode.clear();
        findView();
        initView();
        initTitleView();
        setBackground(c.c);
        ControllerHelper.regNotify(this);
        this._loaded = 0;
        this._tid = UtilsField.tid();
        if (!this._trans.isEmpty()) {
            TreeNode treeNodeNode2 = UtilsApp.gsTrans().node(this._trans);
            if (!treeNodeNode2.get("term_id").isEmpty()) {
                this._tid = treeNodeNode2.get("term_id");
            }
        }
        setData(UtilsField.modules(this._tid));
    }

    @Override // com.hyll.Controller.ConfigController
    protected void findView() {
        super.findView();
        this._root = this;
    }

    protected void initTitleView() {
        ImageButton imageButton;
        this._titleView.setBtnLeftOnclickListener(new View.OnClickListener() { // from class: com.hyll.Controller.ModelListController.1
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                ControllerHelper.unregNotify(ModelListController.this);
                ControllerHelper.popControler(false);
            }
        });
        if (ViewHelper.checkMenuRole("mod_list_add") || (imageButton = this.mAdd) == null) {
            return;
        }
        imageButton.setVisibility(8);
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
                this._adapter = new MyListAdapter(this._context);
                this.mListView.setDividerHeight(0);
                this.mListView.setAdapter((ListAdapter) this._adapter);
            }
        }
        IViewCreator creator2 = ViewHelper.getCreator(this._vid, "add");
        if (creator2 != null) {
            ImageButton imageButton = (ImageButton) creator2.getView();
            this.mAdd = imageButton;
            imageButton.setOnClickListener(new View.OnClickListener() { // from class: com.hyll.Controller.ModelListController.2
                @Override // android.view.View.OnClickListener
                public void onClick(View view) {
                    int i;
                    String str;
                    ActionSheetDialog canceledOnTouchOutside = new ActionSheetDialog(MainActivity.topActivity()).builder().setCancelable(true).setCanceledOnTouchOutside(true);
                    if (ViewHelper.checkUserRole("mod_11")) {
                        canceledOnTouchOutside.addSheetItem(Lang.get("lang.module.menu.add_tpms"), ActionSheetDialog.SheetItemColor.Blue, new ActionSheetDialog.OnSheetItemClickListener() { // from class: com.hyll.Controller.ModelListController.2.1
                            @Override // com.hyll.View.ActionSheetDialog.OnSheetItemClickListener
                            public void onClick(int i2) {
                                CmdHelper.ctrlAction(ModelListController.this._widget, "actions.module.add_tpms", ModelListController.this._vid, ModelListController.this._cfg.get("session_modtrans"));
                            }
                        });
                        str = "actions.module.add_tpms";
                        i = 1;
                    } else {
                        i = 0;
                        str = "";
                    }
                    if (ViewHelper.checkUserRole("mod_13")) {
                        canceledOnTouchOutside.addSheetItem(Lang.get("lang.module.menu.add_video"), ActionSheetDialog.SheetItemColor.Blue, new ActionSheetDialog.OnSheetItemClickListener() { // from class: com.hyll.Controller.ModelListController.2.2
                            @Override // com.hyll.View.ActionSheetDialog.OnSheetItemClickListener
                            public void onClick(int i2) {
                                CmdHelper.ctrlAction(ModelListController.this._widget, "actions.module.add_video", ModelListController.this._vid, ModelListController.this._cfg.get("session_modtrans"));
                            }
                        });
                        i++;
                        str = "actions.module.add_video";
                    }
                    if (ViewHelper.checkUserRole("mod_15")) {
                        canceledOnTouchOutside.addSheetItem(Lang.get("lang.module.menu.add_lcdkey"), ActionSheetDialog.SheetItemColor.Blue, new ActionSheetDialog.OnSheetItemClickListener() { // from class: com.hyll.Controller.ModelListController.2.3
                            @Override // com.hyll.View.ActionSheetDialog.OnSheetItemClickListener
                            public void onClick(int i2) {
                                CmdHelper.ctrlAction(ModelListController.this._widget, "actions.module.add_lcdkey", ModelListController.this._vid, ModelListController.this._cfg.get("session_modtrans"));
                            }
                        });
                        i++;
                        str = "actions.module.add_lcdkey";
                    }
                    if (i <= 0) {
                        UtilsDialog.showAlert("lang.common.alert.not_open", (Handler) null);
                    } else if (i == 1) {
                        CmdHelper.ctrlAction(ModelListController.this._widget, str, ModelListController.this._vid, ModelListController.this._cfg.get("session_modtrans"));
                    } else {
                        canceledOnTouchOutside.show();
                    }
                }
            });
        }
    }

    public void setData(TreeNode treeNode) {
        this._list.clear();
        this._rows.clear();
        Set<String> setEnumerator = treeNode.enumerator(-1);
        setEnumerator.iterator();
        UtilsField.modules();
        if (UtilsField.curdev() == null) {
            MainActivity.runUiThread(new Runnable() { // from class: com.hyll.Controller.ModelListController.3
                @Override // java.lang.Runnable
                public void run() {
                    ModelListController.this._adapter.notifyDataSetChanged();
                }
            });
            return;
        }
        Iterator<String> it = setEnumerator.iterator();
        while (it.hasNext()) {
            TreeNode treeNodeNode = treeNode.node(it.next());
            String str = treeNodeNode.get("serial");
            if (!str.isEmpty()) {
                this._list.add(str);
                this._rows.node(str).copy(treeNodeNode);
            }
        }
        MainActivity.runUiThread(new Runnable() { // from class: com.hyll.Controller.ModelListController.4
            @Override // java.lang.Runnable
            public void run() {
                ModelListController.this._adapter.notifyDataSetChanged();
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
            if (ModelListController.this._list == null) {
                return 0;
            }
            return ModelListController.this._list.size();
        }

        @Override // android.widget.Adapter
        public View getView(int i, View view, ViewGroup viewGroup) {
            ViewHolder viewHolder;
            TreeNode treeNodeNode;
            new Rect();
            TreeNode treeNodeNode2 = ModelListController.this._rows.node((String) ModelListController.this._list.get(i));
            if (view != null) {
                viewHolder = (ViewHolder) view.getTag();
                if (viewHolder.vid == -1) {
                    ViewHelper.release(viewHolder.vid);
                }
                viewHolder.layout.removeAllViews();
            } else {
                view = this.mInflater.inflate(R.layout.fragment_table_panel, (ViewGroup) null);
                viewHolder = new ViewHolder();
                viewHolder.layout = (MyRelativeLayout) view.findViewById(R.id.layout);
                viewHolder.layout._iw = ConfigActivity._width;
            }
            String str = ModelListController.this._vcfg.get("cell_widget");
            if (treeNodeNode2.get("bind").equals("1")) {
                treeNodeNode = ModelListController.this._widget.node(str);
                viewHolder.layout._ih = (treeNodeNode.getInt("height") * ConfigActivity._width) / treeNodeNode.getInt("width");
                viewHolder.layout._vw = treeNodeNode.getInt("width");
                viewHolder.layout._vh = treeNodeNode.getInt("height");
            } else {
                treeNodeNode = ModelListController.this._widget.node(str);
                if (treeNodeNode2.getInt("height") > 0) {
                    viewHolder.layout._ih = (treeNodeNode2.getInt("height") * ConfigActivity._width) / treeNodeNode.getInt("width");
                    viewHolder.layout._vw = treeNodeNode.getInt("width");
                    viewHolder.layout._vh = treeNodeNode2.getInt("height");
                } else {
                    viewHolder.layout._ih = (treeNodeNode.getInt("height") * ConfigActivity._width) / treeNodeNode.getInt("width");
                    viewHolder.layout._vw = treeNodeNode.getInt("width");
                    viewHolder.layout._vh = treeNodeNode.getInt("height");
                }
            }
            if (str.isEmpty()) {
                return null;
            }
            viewHolder.vid = ViewHelper.create(ModelListController.this._widget, treeNodeNode, viewHolder.layout, new Rect(0, 0, (int) viewHolder.layout._vw, (int) viewHolder.layout._vh));
            view.setTag(viewHolder);
            String str2 = treeNodeNode.get("background.image");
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
            try {
                RelativeLayout.LayoutParams layoutParams = new RelativeLayout.LayoutParams(-1, -1);
                layoutParams.leftMargin = 0;
                layoutParams.topMargin = 0;
                layoutParams.width = viewHolder.layout._iw;
                layoutParams.height = viewHolder.layout._ih;
                viewHolder.layout.setLayoutParams(layoutParams);
            } catch (Exception unused) {
            }
            ViewHelper.setTrans(viewHolder.vid, ModelListController.this._modtrans + FileUtils.FILE_EXTENSION_SEPARATOR + ((String) ModelListController.this._list.get(i)));
            ViewHelper.updateField(viewHolder.vid, treeNodeNode2);
            IViewCreator creator = ViewHelper.getCreator(viewHolder.vid, "delete");
            if (creator != null) {
                View view2 = creator.getView();
                view2.setClickable(true);
                view2.setOnClickListener(new ConfigController.ListDeleteOnClickListener(viewHolder.vid, i, creator._node, ModelListController.this._modtrans + FileUtils.FILE_EXTENSION_SEPARATOR + ((String) ModelListController.this._list.get(i))));
            }
            return view;
        }
    }

    @Override // com.hyll.Controller.ConfigController
    public void viewDidAppear() {
        super.viewDidAppear();
        if (this._vcfg == null || this._loaded != 0) {
            return;
        }
        UtilsApp.gsSwap().set("module.module_id", this._vcfg.get("module_id"));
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
    public void onNotify(TreeNode treeNode, TreeNode treeNode2) {
        TreeNode treeNodeNode = treeNode2.node("body");
        String str = treeNode2.get("sys_head.code");
        if (str.isEmpty()) {
            return;
        }
        if (str.equals(this._vcfg.get("txncode"))) {
            this._loaded = 1;
            setData(treeNodeNode.node("rows"));
            UtilsField.updateModules(this._tid, this._rows);
            return;
        }
        if (str.equals(this._vcfg.get("addcode")) || str.equals(this._vcfg.get("addcode1"))) {
            String str2 = treeNodeNode.get("serial");
            if (str2.isEmpty() || treeNodeNode.get("term_id").isEmpty()) {
                return;
            }
            UtilsField.addModules(treeNodeNode);
            this._list.add(str2);
            TreeNode treeNodeNode2 = this._rows.node(str2);
            treeNodeNode.erase("rows");
            treeNodeNode2.copy(treeNodeNode);
            this._adapter.notifyDataSetChanged();
            return;
        }
        if (str.equals(this._vcfg.get("updcode"))) {
            String str3 = treeNodeNode.get("serial");
            if (str3.isEmpty() || treeNodeNode.get("term_id").isEmpty() || !this._rows.has(str3)) {
                return;
            }
            TreeNode treeNodeNode3 = this._rows.node(str3);
            treeNodeNode.erase("rows");
            treeNodeNode3.copy(treeNodeNode);
            this._adapter.notifyDataSetChanged();
            return;
        }
        if (!str.equals(this._vcfg.get("delcode")) || this._delrow >= this._list.size()) {
            return;
        }
        UtilsField.removeModules(this._rows.node(this._list.get(this._delrow)));
        this._rows.erase(this._list.get(this._delrow));
        this._list.remove(this._delrow);
        this._delrow = this._list.size();
        this._adapter.notifyDataSetChanged();
    }
}
