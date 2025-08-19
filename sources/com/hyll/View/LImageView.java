package com.hyll.View;

import android.content.Context;
import android.graphics.drawable.Drawable;
import android.util.AttributeSet;
import androidx.appcompat.widget.AppCompatImageView;
import com.hyll.Utils.ImageLoader;
import com.hyll.Utils.TreeNode;

/* loaded from: classes2.dex */
public class LImageView extends AppCompatImageView {
    public long _local;
    public TreeNode _node;
    public String _simg;

    public LImageView(Context context) {
        super(context);
        this._simg = "";
        this._local = -1L;
    }

    public LImageView(Context context, AttributeSet attributeSet) {
        super(context, attributeSet);
        this._simg = "";
        this._local = -1L;
    }

    public LImageView(Context context, AttributeSet attributeSet, int i) {
        super(context, attributeSet, i);
        this._simg = "";
        this._local = -1L;
    }

    public void setImage(String str) {
        Drawable localFile;
        TreeNode treeNode = this._node;
        if (treeNode != null && !treeNode.get("localimg").isEmpty() && (localFile = ImageLoader.getLocalFile(this._node.get("localimg"))) != null) {
            setBackground(localFile);
            this._local = System.currentTimeMillis();
            this._simg = "";
        } else {
            String str2 = this._simg;
            if (str2 == null || !str2.equals(str)) {
                this._simg = str;
                setBackground(ImageLoader.getDrawable(getContext(), this._simg));
            }
        }
    }

    @Override // androidx.appcompat.widget.AppCompatImageView, android.view.View
    public void setBackgroundResource(int i) {
        super.setBackgroundResource(i);
        if (i == 0) {
            this._simg = "";
        }
    }
}
