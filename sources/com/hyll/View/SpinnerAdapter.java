package com.hyll.View;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.ImageView;
import android.widget.TextView;
import com.hyll.Utils.TreeNode;
import com.hyll.cyhy2.R;
import java.util.List;

/* loaded from: classes2.dex */
public class SpinnerAdapter extends BaseAdapter {
    private float _fsize;
    private TreeNode _node;
    private Context mContext;
    private List<SpinnerAdapterItem> mList;

    @Override // android.widget.Adapter
    public long getItemId(int i) {
        return i;
    }

    public SpinnerAdapter(Context context, List<SpinnerAdapterItem> list) {
        this.mContext = context;
        this.mList = list;
    }

    public void setFontSize(float f) {
        this._fsize = f;
    }

    public String getValue(int i) {
        return i >= 0 ? this.mList.get(i).val : "";
    }

    public int getIndex(String str) {
        for (int i = 0; i < this.mList.size(); i++) {
            if (this.mList.get(i).val.compareTo(str) == 0) {
                return i;
            }
        }
        return 0;
    }

    @Override // android.widget.Adapter
    public int getCount() {
        return this.mList.size();
    }

    @Override // android.widget.Adapter
    public Object getItem(int i) {
        return this.mList.get(i);
    }

    @Override // android.widget.Adapter
    public View getView(int i, View view, ViewGroup viewGroup) {
        View viewInflate = LayoutInflater.from(this.mContext).inflate(R.layout.common_editor_spiner_item, (ViewGroup) null);
        if (viewInflate != null) {
            TextView textView = (TextView) viewInflate.findViewById(R.id.textView1);
            ImageView imageView = (ImageView) viewInflate.findViewById(R.id.imageView1);
            textView.setText(this.mList.get(i).key);
            textView.setTextSize(this._fsize);
            if (this.mList.get(i).img > 0) {
                imageView.setBackgroundResource(this.mList.get(i).img);
            }
        }
        return viewInflate;
    }
}
