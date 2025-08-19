package com.hyll.Controller;

import android.content.Context;
import android.graphics.Rect;
import android.os.Handler;
import android.os.Looper;
import android.os.Message;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.BaseAdapter;
import android.widget.ListAdapter;
import android.widget.ListView;
import android.widget.RelativeLayout;
import com.alipay.sdk.m.l.c;
import com.hyll.Cmd.CmdHelper;
import com.hyll.Cmd.IAction;
import com.hyll.Utils.ImageLoader;
import com.hyll.Utils.Lang;
import com.hyll.Utils.ResUtil;
import com.hyll.Utils.ToastUtil;
import com.hyll.Utils.TreeNode;
import com.hyll.Utils.UtilsField;
import com.hyll.View.MyRelativeLayout;
import com.hyll.ViewCreator.IViewCreator;
import com.hyll.ViewCreator.ViewHelper;
import com.hyll.ble.BluetoothControl;
import com.hyll.cyhy2.R;
import com.hyll.export.UtilsDialog;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

/* loaded from: classes2.dex */
public class MaintainController extends ConfigController {
    private MyListAdapter _adapter;
    private List<String> _list;
    protected RelativeLayout _root;
    protected TreeNode _rows;
    IAction.Delegate hQry;
    private Handler handler;
    private View mAdd;
    private View mBaseView;
    Handler mDel;
    private ListView mListView;
    public long queryTime;

    @Override // com.hyll.Controller.ConfigController
    public void refreshData(int i, TreeNode treeNode) {
    }

    public MaintainController(Context context) {
        super(context);
        this._list = new ArrayList();
        this.hQry = new IAction.Delegate() { // from class: com.hyll.Controller.MaintainController.4
            @Override // com.hyll.Cmd.IAction.Delegate
            public void beginExecute(int i, TreeNode treeNode) {
            }

            @Override // com.hyll.Cmd.IAction.Delegate
            public void endExecute(int i, TreeNode treeNode) {
            }

            @Override // com.hyll.Cmd.IAction.Delegate
            public void finishExecute(int i, TreeNode treeNode) {
                UtilsDialog.hideWaiting();
                CmdHelper.delSlot(MaintainController.this._slot);
                MaintainController.this._list.clear();
                MaintainController.this._loaded = 1;
                if (i != 0) {
                    MaintainController.this._adapter.notifyDataSetChanged();
                } else {
                    MaintainController.this.setData(treeNode.node("body.rows"));
                }
            }

            @Override // com.hyll.Cmd.IAction.Delegate
            public void exceptinExecute(int i, TreeNode treeNode) {
                UtilsDialog.hideWaiting();
            }
        };
        this.handler = new Handler();
        this.mDel = new Handler(Looper.getMainLooper()) { // from class: com.hyll.Controller.MaintainController.5
            @Override // android.os.Handler
            public void handleMessage(Message message) {
                UtilsDialog.showWaiting();
            }
        };
        this.queryTime = 0L;
        this._context = context;
    }

    @Override // com.hyll.Controller.ConfigController
    public String getName() {
        return getClass().getSimpleName();
    }

    @Override // com.hyll.Controller.ConfigController
    public void viewDidLoad() {
        TreeNode treeNodeDevices = UtilsField.devices();
        this._rows = treeNodeDevices;
        treeNodeDevices.clear();
        findView();
        initView();
        initTitleView();
        setBackground(c.c);
        setTouchBack(this.mListView, false);
        this._loaded = 0;
    }

    @Override // com.hyll.Controller.ConfigController
    protected void findView() {
        super.findView();
        this._root = this;
    }

    protected void initTitleView() {
        View view;
        this._titleView.setBtnLeftOnclickListener(new View.OnClickListener() { // from class: com.hyll.Controller.MaintainController.1
            @Override // android.view.View.OnClickListener
            public void onClick(View view2) {
                ControllerHelper.popControler(false);
            }
        });
        if (ViewHelper.checkMenuRole("maintain_add") || (view = this.mAdd) == null) {
            return;
        }
        view.setVisibility(8);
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
                this.mListView.setOnItemClickListener(new AdapterView.OnItemClickListener() { // from class: com.hyll.Controller.MaintainController.2
                    @Override // android.widget.AdapterView.OnItemClickListener
                    public void onItemClick(AdapterView<?> adapterView, View view, int i, long j) {
                        MaintainController.this.onItemClickHis(i);
                    }
                });
            }
        }
        IViewCreator creator2 = ViewHelper.getCreator(this._vid, "add");
        if (creator2 != null) {
            View view = creator2.getView();
            this.mAdd = view;
            view.setOnClickListener(new View.OnClickListener() { // from class: com.hyll.Controller.MaintainController.3
                @Override // android.view.View.OnClickListener
                public void onClick(View view2) {
                    CmdHelper.ctrlAction(MaintainController.this._widget, "actions.device.module_add", MaintainController.this._vid, MaintainController.this._cfg.get("session_trans"));
                }
            });
        }
    }

    protected void onItemClickHis(int i) {
        if (UtilsField.curdev() != null) {
            UtilsField.curdev().set("track_info", "0");
        }
        if (i >= this._list.size()) {
            return;
        }
        TreeNode treeNodeNode = this._rows.node(this._list.get(i));
        if (treeNodeNode != null) {
            treeNodeNode.set("track_info", "1");
            treeNodeNode.set("ontrack", "1");
            UtilsField.updateSelDev(treeNodeNode);
            UtilsField.save();
            CmdHelper.runUpdateState();
        }
        this._adapter.notifyDataSetChanged();
    }

    public void setData(TreeNode treeNode) {
        this._list.clear();
        this._rows.clear();
        UtilsField.copyDevs(this._rows, treeNode);
        Iterator<String> it = this._rows.enumerator(-1).iterator();
        while (it != null && it.hasNext()) {
            String next = it.next();
            this._list.add(next);
            TreeNode treeNodeNode = this._rows.node(next);
            if (treeNodeNode.get("auth_end").isEmpty()) {
                treeNodeNode.set("vecl_own", Lang.get("lang.device.info.carOwner"));
                treeNodeNode.set("vecl_author", "0");
            } else {
                treeNodeNode.set("vecl_own", Lang.get("lang.device.info.carAuthor"));
                treeNodeNode.set("vecl_author", "1");
            }
            if (treeNodeNode.get("expire_date").isEmpty()) {
                treeNodeNode.set("expire_date", "0");
            }
            if (BluetoothControl.bleCfg(treeNodeNode) == null) {
                treeNodeNode.set("blesup", "0");
            } else {
                treeNodeNode.set("blesup", "1");
            }
        }
        UtilsField.updateDevs(treeNode);
        this._adapter.notifyDataSetChanged();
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
            if (MaintainController.this._list == null) {
                return 0;
            }
            return MaintainController.this._list.size();
        }

        @Override // android.widget.Adapter
        public View getView(int i, View view, ViewGroup viewGroup) {
            ViewHolder viewHolder;
            Rect rect = new Rect();
            if (view == null) {
                String str = MaintainController.this._vcfg.get("cell_widget");
                if (str.isEmpty()) {
                    return this.mInflater.inflate(R.layout.fragment_table_panel, (ViewGroup) null);
                }
                TreeNode treeNodeNode = MaintainController.this._widget.node(str);
                viewHolder = new ViewHolder();
                View viewInflate = this.mInflater.inflate(R.layout.fragment_table_panel, (ViewGroup) null);
                viewHolder.layout = (MyRelativeLayout) viewInflate.findViewById(R.id.layout);
                viewHolder.layout._iw = ConfigActivity._width;
                viewHolder.layout._ih = (treeNodeNode.getInt("height") * ConfigActivity._width) / treeNodeNode.getInt("width");
                viewHolder.layout._vw = treeNodeNode.getInt("width");
                viewHolder.layout._vh = treeNodeNode.getInt("height");
                viewHolder.vid = ViewHelper.create(MaintainController.this._widget, treeNodeNode, viewHolder.layout, rect);
                viewInflate.setTag(viewHolder);
                String str2 = MaintainController.this._cfg.get("background.image");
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
            TreeNode treeNodeNode2 = MaintainController.this._rows.node((String) MaintainController.this._list.get(i));
            if (treeNodeNode2.get("tid").equals(UtilsField.tid())) {
                treeNodeNode2.set("vecl_selflg", "1");
            } else {
                treeNodeNode2.set("vecl_selflg", "0");
            }
            ViewHelper.setTrans(viewHolder.vid, "device." + ((String) MaintainController.this._list.get(i)));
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
            if (System.currentTimeMillis() - this.queryTime > 1000) {
                this.queryTime = System.currentTimeMillis();
                CmdHelper.ctrlAction(this._widget, this._vcfg.get("didAppear"), this._vid, this._trans);
            }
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
