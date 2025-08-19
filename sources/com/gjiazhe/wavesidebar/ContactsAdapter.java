package com.gjiazhe.wavesidebar;

import android.graphics.Rect;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import androidx.recyclerview.widget.RecyclerView;
import com.hyll.Controller.ConfigActivity;
import com.hyll.Utils.DensityUtil;
import com.hyll.Utils.TreeNode;
import com.hyll.View.MyRelativeLayout;
import com.hyll.ViewCreator.ViewHelper;
import com.hyll.cyhy2.R;
import java.util.ArrayList;
import java.util.List;

/* loaded from: classes.dex */
public class ContactsAdapter extends RecyclerView.Adapter<ContactsViewHolder> {
    private List<String> _list = new ArrayList();
    private TreeNode _rows = new TreeNode();
    private String _scfg;
    private TreeNode _vcfg;
    AdapterView.OnItemClickListener mOnItemClickListener;

    public ContactsAdapter(TreeNode treeNode, String str) {
        this._scfg = str;
        this._vcfg = treeNode.node(str);
    }

    public TreeNode getData() {
        return this._rows;
    }

    public void setData(TreeNode treeNode) {
        this._list.clear();
        this._rows.clear();
        this._rows.copy(treeNode);
        for (String str : this._rows.enumerator(-1)) {
            this._list.add(str);
            TreeNode treeNodeNode = this._rows.node(str);
            if (treeNodeNode.get("idx").isEmpty() && !treeNodeNode.get("text").isEmpty()) {
                treeNodeNode.set("idx", PinyinUtil.getPinyin(treeNodeNode.get("text")).substring(0, 1));
            }
        }
        notifyDataSetChanged();
    }

    @Override // androidx.recyclerview.widget.RecyclerView.Adapter
    public ContactsViewHolder onCreateViewHolder(ViewGroup viewGroup, int i) {
        return new ContactsViewHolder(LayoutInflater.from(viewGroup.getContext()).inflate(R.layout.fragment_table_panel, (ViewGroup) null));
    }

    @Override // androidx.recyclerview.widget.RecyclerView.Adapter
    public void onBindViewHolder(ContactsViewHolder contactsViewHolder, int i) {
        if (i < this._list.size()) {
            TreeNode treeNodeNode = this._rows.node(this._list.get(i));
            contactsViewHolder.position = i;
            ViewHelper.updateField(contactsViewHolder.vid, treeNodeNode);
        }
    }

    @Override // androidx.recyclerview.widget.RecyclerView.Adapter
    public int getItemCount() {
        return this._list.size();
    }

    public void setOnItemClickListener(AdapterView.OnItemClickListener onItemClickListener) {
        this.mOnItemClickListener = onItemClickListener;
    }

    public String getItemText(int i) {
        return i < this._list.size() ? this._rows.node(this._list.get(i)).get("text") : "";
    }

    class ContactsViewHolder extends RecyclerView.ViewHolder {
        public MyRelativeLayout layout;
        public int position;
        public int vid;

        public ContactsViewHolder(View view) {
            super(view);
            this.vid = -1;
            this.position = 0;
            Rect rect = new Rect();
            int i = ContactsAdapter.this._vcfg.getInt("width");
            i = i <= 0 ? 750 : i;
            MyRelativeLayout myRelativeLayout = (MyRelativeLayout) view.findViewById(R.id.layout);
            this.layout = myRelativeLayout;
            myRelativeLayout._iw = ConfigActivity._width;
            this.layout._ih = (ContactsAdapter.this._vcfg.getInt("height") * ConfigActivity._width) / i;
            this.layout._vw = ContactsAdapter.this._vcfg.getInt("width");
            this.layout._vh = ContactsAdapter.this._vcfg.getInt("height");
            this.vid = ViewHelper.create(ContactsAdapter.this._vcfg, ContactsAdapter.this._vcfg, this.layout, rect);
            this.layout.setOnClickListener(new View.OnClickListener() { // from class: com.gjiazhe.wavesidebar.ContactsAdapter.ContactsViewHolder.1
                @Override // android.view.View.OnClickListener
                public void onClick(View view2) {
                    ContactsAdapter.this.mOnItemClickListener.onItemClick(null, ContactsViewHolder.this.layout, ContactsViewHolder.this.position, 0L);
                }
            });
            if (ContactsAdapter.this._vcfg.has("layer")) {
                this.layout.setBackgroundDrawable(DensityUtil.getLayerStatus(ContactsAdapter.this._vcfg.node("layer")));
            }
        }
    }
}
