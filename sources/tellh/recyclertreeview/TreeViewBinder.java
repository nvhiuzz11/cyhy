package tellh.recyclertreeview;

import android.view.View;
import androidx.recyclerview.widget.RecyclerView;
import androidx.recyclerview.widget.RecyclerView.ViewHolder;

/* loaded from: classes2.dex */
public abstract class TreeViewBinder<VH extends RecyclerView.ViewHolder> implements LayoutItemType {
    public abstract void bindView(VH vh, int i, TreeNodeData treeNodeData);

    public abstract VH provideViewHolder(View view);

    public static class ViewHolder extends RecyclerView.ViewHolder {
        public ViewHolder(View view) {
            super(view);
        }

        protected <T extends View> T findViewById(int i) {
            return (T) this.itemView.findViewById(i);
        }
    }
}
