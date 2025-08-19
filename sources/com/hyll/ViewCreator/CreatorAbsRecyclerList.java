package com.hyll.ViewCreator;

import android.content.Context;
import android.graphics.Rect;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import androidx.recyclerview.widget.RecyclerView;
import com.alipay.sdk.m.x.d;
import com.hyll.Activity.MainActivity;
import com.hyll.Cmd.CmdHelper;
import com.hyll.Utils.DensityUtil;
import com.hyll.Utils.FileUtils;
import com.hyll.Utils.ImageLoader;
import com.hyll.Utils.ResUtil;
import com.hyll.Utils.TreeNode;
import com.hyll.Utils.UtilsApp;
import com.hyll.Utils.UtilsField;
import com.hyll.View.MyRelativeLayout;
import com.hyll.cyhy2.R;
import com.tencent.open.SocialConstants;
import com.wuxiaolong.pullloadmorerecyclerview.PullLoadMoreRecyclerView;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Set;

/* loaded from: classes2.dex */
public class CreatorAbsRecyclerList extends IViewCreator {
    RecyclerViewAdapter _adapter;
    private boolean _onloaddata;
    PullLoadMoreRecyclerView _view;
    protected TreeNode _rows = new TreeNode();
    private List<String> _list = new ArrayList();
    int _rowidx = 0;

    @Override // com.hyll.ViewCreator.IViewCreator
    public String getLabel() {
        return null;
    }

    @Override // com.hyll.ViewCreator.IViewCreator
    public boolean verify() {
        return false;
    }

    @Override // com.hyll.ViewCreator.IViewCreator
    public void onResize() {
        initSize();
        RelativeLayout.LayoutParams layoutParams = new RelativeLayout.LayoutParams(-1, -1);
        layoutParams.leftMargin = (int) this.il;
        layoutParams.topMargin = (int) this.it;
        layoutParams.width = (int) this.iw;
        layoutParams.height = (int) this.ih;
        this._view.setLayoutParams(layoutParams);
    }

    @Override // com.hyll.ViewCreator.IViewCreator
    public int create(int i, MyRelativeLayout myRelativeLayout, TreeNode treeNode, Rect rect, float f) {
        super.create(i, myRelativeLayout, treeNode, rect, f);
        this._vidx = i;
        PullLoadMoreRecyclerView pullLoadMoreRecyclerView = new PullLoadMoreRecyclerView(myRelativeLayout.getContext());
        this._view = pullLoadMoreRecyclerView;
        this._gv = pullLoadMoreRecyclerView;
        this._trans = myRelativeLayout.trans();
        this._prect = new Rect(rect);
        this._node = treeNode;
        this._parent = myRelativeLayout;
        initSize();
        LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(-1, -1);
        layoutParams.leftMargin = (int) this.il;
        layoutParams.topMargin = (int) this.it;
        layoutParams.width = (int) this.iw;
        layoutParams.height = (int) this.ih;
        TreeNode treeNodeGsTrans = UtilsApp.gsTrans();
        if (this._node.get(SocialConstants.PARAM_SOURCE).isEmpty()) {
            this._trans = "sys_trans." + this._vidx;
            this._rows = treeNodeGsTrans.node(this._vidx + "");
        } else {
            this._trans = this._node.get(SocialConstants.PARAM_SOURCE);
        }
        if (!treeNode.get("visibile.default").equals("1")) {
            this._view.setVisibility(8);
        }
        styleListBackground(this._view, null);
        this._view.setPadding(5, 5, 5, 5);
        myRelativeLayout.addView(this._view, layoutParams);
        this._view.setLinearLayout();
        this._view.setPullRefreshEnable(true);
        this._view.setPushRefreshEnable(true);
        this._view.setOnPullLoadMoreListener(new PullLoadMoreRecyclerView.PullLoadMoreListener() { // from class: com.hyll.ViewCreator.CreatorAbsRecyclerList.1
            @Override // com.wuxiaolong.pullloadmorerecyclerview.PullLoadMoreRecyclerView.PullLoadMoreListener
            public void onRefresh() {
                Log.e("adapter2", d.p);
                CreatorAbsRecyclerList.this._onloaddata = false;
                CmdHelper.viewAction(CreatorAbsRecyclerList.this._vidx, CreatorAbsRecyclerList.this._widget, CreatorAbsRecyclerList.this._node, null, CreatorAbsRecyclerList.this._trans);
                new Handler(Looper.getMainLooper()).postDelayed(new Runnable() { // from class: com.hyll.ViewCreator.CreatorAbsRecyclerList.1.1
                    @Override // java.lang.Runnable
                    public void run() {
                        CreatorAbsRecyclerList.this._view.setPullLoadMoreCompleted();
                    }
                }, 2000L);
            }

            @Override // com.wuxiaolong.pullloadmorerecyclerview.PullLoadMoreRecyclerView.PullLoadMoreListener
            public void onLoadMore() {
                Log.e("adapter2", "onLoadMore");
                CreatorAbsRecyclerList.this._onloaddata = true;
                CmdHelper.viewAction(CreatorAbsRecyclerList.this._vidx, CreatorAbsRecyclerList.this._widget, CreatorAbsRecyclerList.this._node, null, CreatorAbsRecyclerList.this._trans);
                new Handler(Looper.getMainLooper()).postDelayed(new Runnable() { // from class: com.hyll.ViewCreator.CreatorAbsRecyclerList.1.2
                    @Override // java.lang.Runnable
                    public void run() {
                        CreatorAbsRecyclerList.this._view.setPullLoadMoreCompleted();
                    }
                }, 2000L);
            }
        });
        RecyclerViewAdapter recyclerViewAdapter = new RecyclerViewAdapter(this._parent.getContext());
        this._adapter = recyclerViewAdapter;
        this._view.setAdapter(recyclerViewAdapter);
        return 0;
    }

    @Override // com.hyll.ViewCreator.IViewCreator
    public boolean setField(TreeNode treeNode) {
        if (this._onloaddata) {
            String str = this._node.get("field_pos");
            if (this._adapter.dataList.size() > 0 && !str.isEmpty()) {
                treeNode.set("pos", this._rows.node((String) this._adapter.dataList.get(this._adapter.dataList.size() - 1)).get(str));
                treeNode.set("suffix", "_next");
            }
        }
        if (this._node.getInt("page_size") > 0) {
            treeNode.set("page_size", this._node.get("page_size"));
        } else {
            treeNode.set("page_size", "20");
        }
        return true;
    }

    @Override // com.hyll.ViewCreator.IViewCreator
    public boolean updateField(TreeNode treeNode) {
        String str = this._node.get(SocialConstants.PARAM_SOURCE);
        if (!str.isEmpty()) {
            if (str.equals("devices")) {
                setData(UtilsField.devices());
            } else {
                if (str.charAt(0) == '$') {
                    str = treeNode.get(str.substring(1));
                }
                if (!str.isEmpty()) {
                    TreeNode treeNodeNode = treeNode.node(str);
                    if (str.startsWith("sys_trans")) {
                        this._rows = treeNodeNode;
                        setData2(treeNodeNode);
                    } else {
                        setData(treeNodeNode);
                    }
                } else {
                    setData(UtilsApp.gsSwap().node("null"));
                }
            }
        } else if (treeNode.has("rows")) {
            setData(treeNode.node("rows"));
        }
        return true;
    }

    public void setData2(TreeNode treeNode) {
        this._list.clear();
        Iterator<String> it = this._rows.enumerator(-1).iterator();
        while (it.hasNext()) {
            this._list.add(it.next());
        }
        MainActivity.topActivity().runOnUiThread(new Runnable() { // from class: com.hyll.ViewCreator.CreatorAbsRecyclerList.2
            @Override // java.lang.Runnable
            public void run() {
                CreatorAbsRecyclerList.this._adapter.addAllData(CreatorAbsRecyclerList.this._list);
                CreatorAbsRecyclerList.this._view.setPullLoadMoreCompleted();
            }
        });
    }

    public void setData(TreeNode treeNode) {
        this._list.clear();
        if (!this._onloaddata) {
            this._rows.clear();
        }
        this._rowidx = this._rows.size();
        Set<String> setEnumerator = treeNode.enumerator(-1);
        Iterator<String> it = setEnumerator.iterator();
        Log.e("SendJson datalist", System.currentTimeMillis() + "  " + setEnumerator.size());
        while (it.hasNext()) {
            TreeNode treeNodeNode = treeNode.node(it.next());
            int i = this._rowidx;
            this._rowidx = i + 1;
            String str = String.format("[%08X]", Integer.valueOf(i));
            this._rows.node(str).copy(treeNodeNode);
            this._list.add(str);
        }
        MainActivity.topActivity().runOnUiThread(new Runnable() { // from class: com.hyll.ViewCreator.CreatorAbsRecyclerList.3
            @Override // java.lang.Runnable
            public void run() {
                if (!CreatorAbsRecyclerList.this._onloaddata) {
                    CreatorAbsRecyclerList.this._adapter.addAllData(CreatorAbsRecyclerList.this._list);
                } else {
                    CreatorAbsRecyclerList.this._adapter.addData(CreatorAbsRecyclerList.this._list);
                }
                CreatorAbsRecyclerList.this._view.setPullLoadMoreCompleted();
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
        }

        public void addData(List<String> list) {
            int size = this.dataList.size();
            this.dataList.addAll(list);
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
            if (CreatorAbsRecyclerList.this._node.get("tbcell_field").isEmpty() || i >= this.dataList.size()) {
                return -1;
            }
            TreeNode treeNodeNode = CreatorAbsRecyclerList.this._rows.node(this.dataList.get(i));
            if (CreatorAbsRecyclerList.this._node.has("dict")) {
                return CreatorAbsRecyclerList.this._node.node("dict").getInt(treeNodeNode.get(CreatorAbsRecyclerList.this._node.get("tbcell_field")));
            }
            return treeNodeNode.getInt(CreatorAbsRecyclerList.this._node.get("tbcell_field"));
        }

        @Override // androidx.recyclerview.widget.RecyclerView.Adapter
        public ViewHolder onCreateViewHolder(ViewGroup viewGroup, int i) {
            Rect rect = new Rect();
            Log.e("adapter2", "onCreateViewHolder" + this.dataList.size());
            String str = CreatorAbsRecyclerList.this._node.get("tbcell");
            if (str.isEmpty()) {
                return null;
            }
            if (i >= 0) {
                str = str + i;
            }
            TreeNode treeNodeNode = CreatorAbsRecyclerList.this._widget.node(str);
            MyRelativeLayout myRelativeLayout = new MyRelativeLayout(CreatorAbsRecyclerList.this._parent.getContext());
            ViewHolder viewHolder = CreatorAbsRecyclerList.this.new ViewHolder(myRelativeLayout);
            viewHolder.layout = myRelativeLayout;
            viewHolder.layout._iw = (int) (treeNodeNode.getInt("width") * CreatorAbsRecyclerList.this._parent._sx);
            viewHolder.layout._ih = (int) (treeNodeNode.getInt("height") * CreatorAbsRecyclerList.this._parent._sx);
            viewHolder.layout._vw = treeNodeNode.getInt("width");
            viewHolder.layout._vh = treeNodeNode.getInt("height");
            viewHolder.layout.setLayoutParams(new RelativeLayout.LayoutParams(viewHolder.layout._iw, viewHolder.layout._ih));
            viewHolder.vid = ViewHelper.create(CreatorAbsRecyclerList.this._widget, treeNodeNode, viewHolder.layout, rect);
            String str2 = CreatorAbsRecyclerList.this._node.get("background.image");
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
            } else if (CreatorAbsRecyclerList.this._node.has("background.layer")) {
                IViewCreator creator = ViewHelper.getCreator(viewHolder.vid, "background");
                if (creator != null) {
                    creator.getView().setBackground(DensityUtil.getLayerPress(CreatorAbsRecyclerList.this._node.node("background.layer")));
                } else {
                    creator.getView().setBackground(DensityUtil.getLayerStatus(CreatorAbsRecyclerList.this._node.node("background.layer")));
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
            if (this.dataList.size() <= i) {
                return;
            }
            ViewHelper.setTrans(viewHolder2.vid, CreatorAbsRecyclerList.this._trans + FileUtils.FILE_EXTENSION_SEPARATOR + this.dataList.get(i));
            TreeNode treeNodeNode = CreatorAbsRecyclerList.this._rows.node(this.dataList.get(i));
            ViewHelper.updateField(viewHolder2.vid, treeNodeNode);
            treeNodeNode.set("row_idx", i + "");
        }

        @Override // androidx.recyclerview.widget.RecyclerView.Adapter
        public int getItemCount() {
            return this.dataList.size();
        }
    }
}
