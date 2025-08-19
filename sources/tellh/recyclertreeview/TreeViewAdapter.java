package tellh.recyclertreeview;

import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.RecyclerView;
import com.hyll.Utils.TreeNode;
import com.hyll.View.MyRelativeLayout;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Set;

/* loaded from: classes2.dex */
public class TreeViewAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {
    private static final String KEY_IS_EXPAND = "IS_EXPAND";
    private List<TreeNode> displayNodes;
    private OnTreeNodeListener onTreeNodeListener;
    private int padding;
    TreeNode root;
    private boolean toCollapseChild;

    public interface OnTreeNodeListener {
        boolean onClick(TreeNode treeNode, RecyclerView.ViewHolder viewHolder);

        void onToggle(boolean z, RecyclerView.ViewHolder viewHolder);
    }

    public TreeViewAdapter() {
        this(null);
    }

    public TreeViewAdapter(TreeNode treeNode) {
        this.padding = 30;
        this.displayNodes = new ArrayList();
        if (treeNode != null) {
            findDisplayNodes(treeNode);
        }
    }

    private void findDisplayNodes(TreeNode treeNode) {
        Iterator<String> it = treeNode.enumerator(-1).iterator();
        while (it.hasNext()) {
            TreeNode treeNodeNode = treeNode.node(it.next());
            this.displayNodes.add(treeNodeNode);
            if (treeNodeNode.size() >= 0 && treeNodeNode.get("is_expend").equals("1")) {
                findDisplayNodes(treeNodeNode);
            }
        }
        this.root = treeNode;
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        public MyRelativeLayout layout;
        public int vid;

        public ViewHolder(View view) {
            super(view);
            this.vid = -1;
        }
    }

    @Override // androidx.recyclerview.widget.RecyclerView.Adapter
    public RecyclerView.ViewHolder onCreateViewHolder(ViewGroup viewGroup, int i) {
        return new ViewHolder(viewGroup);
    }

    @Override // androidx.recyclerview.widget.RecyclerView.Adapter
    public void onBindViewHolder(RecyclerView.ViewHolder viewHolder, int i, List<Object> list) {
        OnTreeNodeListener onTreeNodeListener;
        if (list != null && !list.isEmpty()) {
            Bundle bundle = (Bundle) list.get(0);
            for (String str : bundle.keySet()) {
                str.hashCode();
                if (str.equals(KEY_IS_EXPAND) && (onTreeNodeListener = this.onTreeNodeListener) != null) {
                    onTreeNodeListener.onToggle(bundle.getBoolean(str), viewHolder);
                }
            }
        }
        super.onBindViewHolder(viewHolder, i, list);
    }

    @Override // androidx.recyclerview.widget.RecyclerView.Adapter
    public void onBindViewHolder(final RecyclerView.ViewHolder viewHolder, int i) {
        viewHolder.itemView.setOnClickListener(new View.OnClickListener() { // from class: tellh.recyclertreeview.TreeViewAdapter.1
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                TreeNode treeNode = (TreeNode) TreeViewAdapter.this.displayNodes.get(viewHolder.getLayoutPosition());
                try {
                    if (System.currentTimeMillis() - ((Long) viewHolder.itemView.getTag()).longValue() < 500) {
                        return;
                    }
                } catch (Exception unused) {
                    viewHolder.itemView.setTag(Long.valueOf(System.currentTimeMillis()));
                }
                viewHolder.itemView.setTag(Long.valueOf(System.currentTimeMillis()));
                if ((TreeViewAdapter.this.onTreeNodeListener != null && TreeViewAdapter.this.onTreeNodeListener.onClick(treeNode, viewHolder)) || treeNode.size() == 0 || treeNode.get("is_locked").equals("1")) {
                    return;
                }
                boolean zEquals = treeNode.get("is_expand").equals("1");
                int iIndexOf = TreeViewAdapter.this.displayNodes.indexOf(treeNode) + 1;
                if (!zEquals) {
                    TreeViewAdapter treeViewAdapter = TreeViewAdapter.this;
                    treeViewAdapter.notifyItemRangeInserted(iIndexOf, treeViewAdapter.addChildNodes(treeNode, iIndexOf));
                } else {
                    TreeViewAdapter treeViewAdapter2 = TreeViewAdapter.this;
                    treeViewAdapter2.notifyItemRangeRemoved(iIndexOf, treeViewAdapter2.removeChildNodes(treeNode, true));
                }
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public int addChildNodes(TreeNode treeNode, int i) {
        Iterator<String> it = treeNode.enumerator(-1).iterator();
        int i2 = 0;
        while (it.hasNext()) {
            TreeNode treeNodeNode = treeNode.node(it.next());
            int iAddChildNodes = i2 + 1;
            this.displayNodes.add(i2 + i, treeNodeNode);
            if (treeNodeNode.get("is_expand").equals("1")) {
                iAddChildNodes += addChildNodes(treeNodeNode, i + iAddChildNodes);
            }
            i2 = iAddChildNodes;
        }
        if (!treeNode.get("is_expand").equals("1")) {
            treeNode.set("is_expand", "1");
        }
        return i2;
    }

    private int removeChildNodes(TreeNode treeNode) {
        return removeChildNodes(treeNode, true);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public int removeChildNodes(TreeNode treeNode, boolean z) {
        if (treeNode.get("is_leaf").equals("1") || treeNode.get("is_leaf").equals("1")) {
            return 0;
        }
        new ArrayList();
        Set<String> setEnumerator = treeNode.enumerator(-1);
        Iterator<String> it = setEnumerator.iterator();
        int size = setEnumerator.size();
        while (it.hasNext()) {
            TreeNode treeNodeNode = treeNode.node(it.next());
            this.displayNodes.remove(treeNodeNode);
            if (treeNodeNode.get("is_expand").equals("1")) {
                treeNodeNode.set("is_expand", "0");
                size += removeChildNodes(treeNodeNode, false);
            }
        }
        if (z) {
            treeNode.set("is_expand", treeNode.get("is_expand").equals("1") ? "0" : "1");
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
        DiffUtil.calculateDiff(new DiffUtil.Callback() { // from class: tellh.recyclertreeview.TreeViewAdapter.2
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
        if (!treeNode2.get("is_expand").equals(treeNode.get("is_expand"))) {
            bundle.putBoolean(KEY_IS_EXPAND, treeNode2.get("is_expand").equals("1"));
        }
        if (bundle.size() == 0) {
            return null;
        }
        return bundle;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public boolean areContentsTheSame(TreeNode treeNode, TreeNode treeNode2) {
        return treeNode.get("is_expand").equals(treeNode2.get("is_expand"));
    }

    /* JADX INFO: Access modifiers changed from: private */
    public boolean areItemsTheSame(TreeNode treeNode, TreeNode treeNode2) {
        return treeNode.enumerator(-1).equals(treeNode2.enumerator(-1));
    }
}
