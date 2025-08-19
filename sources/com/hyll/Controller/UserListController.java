package com.hyll.Controller;

import android.content.Context;
import android.graphics.Rect;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.Message;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.RelativeLayout;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.RecyclerView;
import com.alipay.sdk.m.l.c;
import com.hyll.Activity.MainActivity;
import com.hyll.Cmd.CmdHelper;
import com.hyll.Utils.Lang;
import com.hyll.Utils.TreeNode;
import com.hyll.Utils.UtilsApp;
import com.hyll.Utils.UtilsField;
import com.hyll.View.ActionSheetDialog;
import com.hyll.View.MyRelativeLayout;
import com.hyll.ViewCreator.IViewCreator;
import com.hyll.ViewCreator.ViewHelper;
import com.hyll.export.UtilsDialog;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Set;

/* loaded from: classes2.dex */
public class UserListController extends ConfigController {
    static int clrseq;
    private TreeViewAdapter _adapter;
    protected RelativeLayout _root;
    private RecyclerView _treeview;
    private View mAdd;
    private View mBaseView;
    View.OnClickListener onRightClick;
    public long queryTime;

    public interface OnTreeNodeListener {
        boolean onClick(TreeNode treeNode, RecyclerView.ViewHolder viewHolder);

        void onToggle(boolean z, RecyclerView.ViewHolder viewHolder);
    }

    protected void onItemClickHis(int i) {
    }

    @Override // com.hyll.Controller.ConfigController
    public void refreshData(int i, TreeNode treeNode) {
    }

    public UserListController(Context context) {
        super(context);
        this.onRightClick = new View.OnClickListener() { // from class: com.hyll.Controller.UserListController.3
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                String str;
                int i;
                ActionSheetDialog canceledOnTouchOutside = new ActionSheetDialog(ConfigActivity.topActivity()).builder().setCancelable(true).setCanceledOnTouchOutside(true);
                if (ViewHelper.checkMenuRole("dev_list_add") || UtilsField.devices().size() == 0) {
                    canceledOnTouchOutside.addSheetItem(Lang.get("lang.device.menu.device_add"), ActionSheetDialog.SheetItemColor.Blue, new ActionSheetDialog.OnSheetItemClickListener() { // from class: com.hyll.Controller.UserListController.3.1
                        @Override // com.hyll.View.ActionSheetDialog.OnSheetItemClickListener
                        public void onClick(int i2) {
                            CmdHelper.ctrlAction(UserListController.this._widget, "actions.device.device_add", UserListController.this._vid, UserListController.this._cfg.get("session_trans"));
                        }
                    });
                    str = "actions.device.device_add";
                    i = 1;
                } else {
                    i = 0;
                    str = "";
                }
                if (ViewHelper.checkMenuRole("dev_list_add_lcdble")) {
                    canceledOnTouchOutside.addSheetItem(Lang.get("lang.device.menu.device_add_lcdble"), ActionSheetDialog.SheetItemColor.Blue, new ActionSheetDialog.OnSheetItemClickListener() { // from class: com.hyll.Controller.UserListController.3.2
                        @Override // com.hyll.View.ActionSheetDialog.OnSheetItemClickListener
                        public void onClick(int i2) {
                            CmdHelper.ctrlAction(UserListController.this._widget, "actions.device.device_add_lcdble", UserListController.this._vid, UserListController.this._cfg.get("session_trans"));
                        }
                    });
                    i++;
                    str = "actions.device.device_add_lcdble";
                }
                if (i <= 0) {
                    UtilsDialog.showAlert("lang.common.alert.not_open", (Handler) null);
                } else if (i == 1) {
                    CmdHelper.ctrlAction(UserListController.this._widget, str, UserListController.this._vid, UserListController.this._cfg.get("session_trans"));
                } else {
                    canceledOnTouchOutside.show();
                }
            }
        };
        this.queryTime = 0L;
        this._context = context;
        this._trans = "device_list";
    }

    @Override // com.hyll.Controller.ConfigController
    public String getName() {
        return getClass().getSimpleName();
    }

    @Override // com.hyll.Controller.ConfigController
    public void viewDidLoad() {
        this._trans = "device_list";
        ControllerHelper.regNotify(this);
        findView();
        initView();
        initTitleView();
        setBackground(c.c);
        setTouchBack(this._treeview, false);
        this._loaded = 0;
    }

    @Override // com.hyll.Controller.ConfigController
    protected void findView() {
        super.findView();
        this._root = this;
    }

    protected void initTitleView() {
        if (!this._vcfg.get("titlebar.hide").equals("1")) {
            this._titleView.setBtnLeftOnclickListener(new View.OnClickListener() { // from class: com.hyll.Controller.UserListController.1
                @Override // android.view.View.OnClickListener
                public void onClick(View view) {
                    ControllerHelper.unregNotify(UserListController.this);
                    ControllerHelper.popControler(false);
                }
            });
        }
        if (ViewHelper.checkMenuRole("dev_list_add") || ViewHelper.checkMenuRole("dev_list_add_lcdble") || this.mAdd == null || UtilsField.devices().size() <= 0) {
            return;
        }
        this.mAdd.setVisibility(8);
    }

    private void initView() {
        if (loadView(0) != 0) {
            return;
        }
        IViewCreator creator = ViewHelper.getCreator(this._vid, "treeview");
        if (creator != null) {
            RecyclerView recyclerView = (RecyclerView) creator.getView();
            this._treeview = recyclerView;
            if (recyclerView != null) {
                TreeViewAdapter treeViewAdapter = new TreeViewAdapter(UtilsField.curdev());
                this._adapter = treeViewAdapter;
                treeViewAdapter.setOnTreeNodeListener(new OnTreeNodeListener() { // from class: com.hyll.Controller.UserListController.2
                    @Override // com.hyll.Controller.UserListController.OnTreeNodeListener
                    public boolean onClick(TreeNode treeNode, RecyclerView.ViewHolder viewHolder) {
                        return false;
                    }

                    @Override // com.hyll.Controller.UserListController.OnTreeNodeListener
                    public void onToggle(boolean z, RecyclerView.ViewHolder viewHolder) {
                    }
                });
                this._adapter.displayNodes.clear();
                this._treeview.setAdapter(this._adapter);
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
    }

    public void setData(TreeNode treeNode) {
        final TreeNode treeNodeNode = UtilsApp.getAcct().node("usr");
        treeNodeNode.clear();
        Iterator<String> it = treeNode.enumerator(-1).iterator();
        String strIid = UtilsField.iid();
        while (true) {
            if (!it.hasNext()) {
                break;
            }
            TreeNode treeNodeNode2 = treeNode.node(it.next());
            if (treeNodeNode2.get("iid").equals(strIid)) {
                treeNodeNode.copy(treeNodeNode2);
                UtilsField.setUsrChild(treeNodeNode, treeNode, 1);
                break;
            }
        }
        MainActivity._mainAct.runOnUiThread(new Runnable() { // from class: com.hyll.Controller.UserListController.4
            @Override // java.lang.Runnable
            public void run() {
                UserListController.this._adapter.displayNodes.clear();
                UserListController.this._adapter.findDisplayNodes(treeNodeNode);
                UserListController.this._adapter.notifyItemRangeChanged(0, UserListController.this._adapter.getItemCount());
            }
        });
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        public TreeNode data;
        public MyRelativeLayout layout;
        public int vid;

        public ViewHolder(View view) {
            super(view);
            this.vid = -1;
        }
    }

    class TreeViewAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {
        private static final String KEY_is_expend = "is_expend";
        private List<TreeNode> displayNodes;
        private LayoutInflater mInflater;
        private OnTreeNodeListener onTreeNodeListener;
        private int padding;
        TreeNode root;
        private boolean toCollapseChild;

        /* JADX INFO: Access modifiers changed from: private */
        public boolean areContentsTheSame(TreeNode treeNode, TreeNode treeNode2) {
            return false;
        }

        @Override // androidx.recyclerview.widget.RecyclerView.Adapter
        public int getItemViewType(int i) {
            return 0;
        }

        public TreeViewAdapter(UserListController userListController) {
            this(null);
            this.mInflater = LayoutInflater.from(userListController._context);
        }

        public TreeViewAdapter(TreeNode treeNode) {
            this.padding = 50;
            ArrayList arrayList = new ArrayList();
            this.displayNodes = arrayList;
            if (treeNode != null) {
                arrayList.clear();
                findDisplayNodes(treeNode);
            }
            this.mInflater = LayoutInflater.from(UserListController.this._context);
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void findDisplayNodes(TreeNode treeNode) {
            if (treeNode.get("uid").isEmpty()) {
                return;
            }
            this.displayNodes.add(treeNode);
            if (!treeNode.has("items")) {
                treeNode.erase(KEY_is_expend);
                return;
            }
            if (treeNode.get(KEY_is_expend).equals("1")) {
                TreeNode treeNodeNode = treeNode.node("items");
                Iterator<String> it = treeNodeNode.enumerator(-1).iterator();
                while (it.hasNext()) {
                    findDisplayNodes(treeNodeNode.node(it.next()));
                }
                this.root = treeNode;
            }
        }

        @Override // androidx.recyclerview.widget.RecyclerView.Adapter
        public RecyclerView.ViewHolder onCreateViewHolder(ViewGroup viewGroup, int i) {
            Rect rect = new Rect();
            MyRelativeLayout myRelativeLayout = new MyRelativeLayout(viewGroup.getContext());
            String str = UserListController.this._vcfg.get("tbcell");
            if (str.isEmpty()) {
                str = UserListController.this._vcfg.get("cell_widget");
            }
            TreeNode treeNodeNode = UserListController.this._widget.node(str);
            Rect rectPushRect = MainActivity._mainAct.pushRect();
            myRelativeLayout._iw = rectPushRect.width();
            myRelativeLayout._ih = (treeNodeNode.getInt("height") * rectPushRect.width()) / treeNodeNode.getInt("width");
            myRelativeLayout._vw = treeNodeNode.getInt("width");
            myRelativeLayout._vh = treeNodeNode.getInt("height");
            ViewHolder viewHolder = new ViewHolder(myRelativeLayout);
            viewHolder.layout = myRelativeLayout;
            viewHolder.vid = ViewHelper.create(UserListController.this._widget, treeNodeNode, viewHolder.layout, rect);
            myRelativeLayout.setClickable(true);
            return viewHolder;
        }

        @Override // androidx.recyclerview.widget.RecyclerView.Adapter
        public void onBindViewHolder(RecyclerView.ViewHolder viewHolder, int i, List<Object> list) {
            OnTreeNodeListener onTreeNodeListener;
            if (list != null && !list.isEmpty()) {
                Bundle bundle = (Bundle) list.get(0);
                for (String str : bundle.keySet()) {
                    str.hashCode();
                    if (str.equals(KEY_is_expend) && (onTreeNodeListener = this.onTreeNodeListener) != null) {
                        onTreeNodeListener.onToggle(bundle.getBoolean(str), viewHolder);
                    }
                }
            }
            super.onBindViewHolder(viewHolder, i, list);
        }

        @Override // androidx.recyclerview.widget.RecyclerView.Adapter
        public void onBindViewHolder(final RecyclerView.ViewHolder viewHolder, int i) {
            ViewHolder viewHolder2 = (ViewHolder) viewHolder;
            if (this.displayNodes.size() <= i) {
                return;
            }
            TreeNode treeNode = this.displayNodes.get(i);
            ViewHelper.updateField(viewHolder2.vid, treeNode);
            viewHolder2.data = treeNode;
            viewHolder.itemView.setPaddingRelative(treeNode.getInt("deep") * this.padding, 3, 3, 3);
            IViewCreator creator = ViewHelper.getCreator(viewHolder2.vid, KEY_is_expend);
            if (creator != null) {
                creator.getView().setOnClickListener(new View.OnClickListener() { // from class: com.hyll.Controller.UserListController.TreeViewAdapter.1
                    @Override // android.view.View.OnClickListener
                    public void onClick(View view) {
                        TreeNode treeNode2 = (TreeNode) TreeViewAdapter.this.displayNodes.get(viewHolder.getLayoutPosition());
                        RecyclerView.ViewHolder viewHolder3 = viewHolder;
                        ViewHolder viewHolder4 = (ViewHolder) viewHolder3;
                        try {
                            if (System.currentTimeMillis() - ((Long) viewHolder3.itemView.getTag()).longValue() < 500) {
                                return;
                            }
                        } catch (Exception unused) {
                        }
                        viewHolder.itemView.setTag(Long.valueOf(System.currentTimeMillis()));
                        if ((TreeViewAdapter.this.onTreeNodeListener == null || !TreeViewAdapter.this.onTreeNodeListener.onClick(treeNode2, viewHolder)) && treeNode2.has("items") && !treeNode2.get("is_locked").equals("1")) {
                            boolean zEquals = treeNode2.get(TreeViewAdapter.KEY_is_expend).equals("1");
                            int iIndexOf = TreeViewAdapter.this.displayNodes.indexOf(treeNode2) + 1;
                            if (!zEquals) {
                                TreeViewAdapter treeViewAdapter = TreeViewAdapter.this;
                                treeViewAdapter.notifyItemRangeInserted(iIndexOf, treeViewAdapter.addChildNodes(treeNode2, iIndexOf));
                            } else {
                                TreeViewAdapter treeViewAdapter2 = TreeViewAdapter.this;
                                treeViewAdapter2.notifyItemRangeRemoved(iIndexOf, treeViewAdapter2.removeChildNodes(treeNode2, true));
                            }
                            ViewHelper.updateField(viewHolder4.vid, treeNode2);
                        }
                    }
                });
            }
            IViewCreator creator2 = ViewHelper.getCreator(viewHolder2.vid, "uinfo");
            if (creator2 != null) {
                creator2.getView().setOnClickListener(new View.OnClickListener() { // from class: com.hyll.Controller.UserListController.TreeViewAdapter.2
                    @Override // android.view.View.OnClickListener
                    public void onClick(View view) {
                        final TreeNode treeNode2 = (TreeNode) TreeViewAdapter.this.displayNodes.get(viewHolder.getLayoutPosition());
                        UtilsDialog.showConfirm(null, Lang.get("lang.usr.alert.usr_select.title"), Lang.get("lang.usr.alert.usr_select.message") + treeNode2.get("iname"), Lang.get("lang.usr.alert.usr_select.button1"), Lang.get("lang.usr.alert.usr_select.button2"), new Handler(Looper.getMainLooper()) { // from class: com.hyll.Controller.UserListController.TreeViewAdapter.2.1
                            @Override // android.os.Handler
                            public void handleMessage(Message message) {
                                ViewHolder viewHolder3 = (ViewHolder) viewHolder;
                                UtilsField.config().set("curiid", treeNode2.get("iid"));
                                UtilsField.config().set("curuid", treeNode2.get("uid"));
                                UtilsField.config().set("curiname", treeNode2.get("uinfo"));
                                UtilsField.saveConfig();
                                CmdHelper.viewAction(viewHolder3.vid, UserListController.this._widget, UserListController.this._vcfg, null, UserListController.this._trans);
                            }
                        }, null);
                    }
                });
            }
        }

        /* JADX INFO: Access modifiers changed from: private */
        public int addChildNodes(TreeNode treeNode, int i) {
            TreeNode treeNodeNode = treeNode.node("items");
            Iterator<String> it = treeNodeNode.enumerator(-1).iterator();
            int i2 = 0;
            while (it.hasNext()) {
                TreeNode treeNodeNode2 = treeNodeNode.node(it.next());
                int iAddChildNodes = i2 + 1;
                this.displayNodes.add(i2 + i, treeNodeNode2);
                if (treeNodeNode2.get(KEY_is_expend).equals("1")) {
                    iAddChildNodes += addChildNodes(treeNodeNode2, i + iAddChildNodes);
                }
                i2 = iAddChildNodes;
            }
            if (!treeNode.get(KEY_is_expend).equals("1")) {
                treeNode.set(KEY_is_expend, "1");
            }
            return i2;
        }

        private int removeChildNodes(TreeNode treeNode) {
            return removeChildNodes(treeNode, true);
        }

        /* JADX INFO: Access modifiers changed from: private */
        public int removeChildNodes(TreeNode treeNode, boolean z) {
            if (!treeNode.has("items")) {
                return 0;
            }
            TreeNode treeNodeNode = treeNode.node("items");
            new ArrayList();
            Set<String> setEnumerator = treeNodeNode.enumerator(-1);
            Iterator<String> it = setEnumerator.iterator();
            int size = setEnumerator.size();
            while (true) {
                if (!it.hasNext()) {
                    break;
                }
                TreeNode treeNodeNode2 = treeNodeNode.node(it.next());
                this.displayNodes.remove(treeNodeNode2);
                if (treeNodeNode2.get(KEY_is_expend).equals("1")) {
                    treeNodeNode2.set(KEY_is_expend, "0");
                    size += removeChildNodes(treeNodeNode2, false);
                }
            }
            if (z) {
                treeNode.set(KEY_is_expend, treeNode.get(KEY_is_expend).equals("1") ? "0" : "1");
            }
            return size;
        }

        @Override // androidx.recyclerview.widget.RecyclerView.Adapter
        public int getItemCount() {
            List<TreeNode> list = this.displayNodes;
            if (list == null) {
                return 0;
            }
            return list.size();
        }

        public void setPadding(int i) {
            this.padding = i;
        }

        public void ifCollapseChildWhileCollapseParent(boolean z) {
            this.toCollapseChild = z;
        }

        public void setOnTreeNodeListener(OnTreeNodeListener onTreeNodeListener) {
            this.onTreeNodeListener = onTreeNodeListener;
        }

        public void refresh(TreeNode treeNode) {
            this.displayNodes.clear();
            findDisplayNodes(treeNode);
            notifyDataSetChanged();
        }

        public Iterator<TreeNode> getDisplayNodesIterator() {
            return this.displayNodes.iterator();
        }

        private void notifyDiff(final List<TreeNode> list) {
            DiffUtil.calculateDiff(new DiffUtil.Callback() { // from class: com.hyll.Controller.UserListController.TreeViewAdapter.3
                @Override // androidx.recyclerview.widget.DiffUtil.Callback
                public int getOldListSize() {
                    return list.size();
                }

                @Override // androidx.recyclerview.widget.DiffUtil.Callback
                public int getNewListSize() {
                    return TreeViewAdapter.this.displayNodes.size();
                }

                @Override // androidx.recyclerview.widget.DiffUtil.Callback
                public boolean areItemsTheSame(int i, int i2) {
                    return TreeViewAdapter.this.areItemsTheSame((TreeNode) list.get(i), (TreeNode) TreeViewAdapter.this.displayNodes.get(i2));
                }

                @Override // androidx.recyclerview.widget.DiffUtil.Callback
                public boolean areContentsTheSame(int i, int i2) {
                    return TreeViewAdapter.this.areContentsTheSame((TreeNode) list.get(i), (TreeNode) TreeViewAdapter.this.displayNodes.get(i2));
                }

                @Override // androidx.recyclerview.widget.DiffUtil.Callback
                public Object getChangePayload(int i, int i2) {
                    return TreeViewAdapter.this.getChangePayload((TreeNode) list.get(i), (TreeNode) TreeViewAdapter.this.displayNodes.get(i2));
                }
            }).dispatchUpdatesTo(this);
        }

        /* JADX INFO: Access modifiers changed from: private */
        public Object getChangePayload(TreeNode treeNode, TreeNode treeNode2) {
            Bundle bundle = new Bundle();
            if (!treeNode2.get(KEY_is_expend).equals(treeNode.get(KEY_is_expend))) {
                bundle.putBoolean(KEY_is_expend, treeNode2.get(KEY_is_expend).equals("1"));
            }
            if (bundle.size() == 0) {
                return null;
            }
            return bundle;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public boolean areItemsTheSame(TreeNode treeNode, TreeNode treeNode2) {
            Set<String> setEnumerator = treeNode.enumerator(-1);
            Set<String> setEnumerator2 = treeNode2.enumerator(-1);
            Iterator<String> it = setEnumerator.iterator();
            Iterator<String> it2 = setEnumerator2.iterator();
            while (it.hasNext() && it2.hasNext()) {
                if (!treeNode.node(it.next()).get("iid").equals(treeNode2.node(it2.next()).get("iid"))) {
                    return false;
                }
            }
            if (!it.hasNext()) {
                it2.hasNext();
            }
            return false;
        }
    }

    @Override // com.hyll.Controller.ConfigController
    public void viewDidAppear() {
        super.viewDidAppear();
        if (this._vcfg == null || System.currentTimeMillis() - this.queryTime <= 1000) {
            return;
        }
        this.queryTime = System.currentTimeMillis();
        CmdHelper.ctrlAction(this._widget, this._vcfg.get("didAppear"), this._vid, this._trans);
    }

    @Override // com.hyll.Controller.ConfigController
    public void viewDidDisappear() {
        super.viewDidDisappear();
        ControllerHelper.unregNotify(this);
    }

    @Override // com.hyll.Controller.ConfigController
    public void onNotify(TreeNode treeNode, TreeNode treeNode2) {
        TreeNode treeNodeNode = treeNode2.node("body");
        if (treeNode2.get("sys_head.code").equals(this._vcfg.get("txncode"))) {
            setData(treeNodeNode.node("rows"));
        }
    }
}
