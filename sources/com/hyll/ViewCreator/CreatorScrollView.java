package com.hyll.ViewCreator;

import android.graphics.Rect;
import android.widget.ImageView;
import android.widget.RelativeLayout;
import com.hyll.Utils.ImageLoader;
import com.hyll.Utils.TreeNode;
import com.hyll.View.MyRelativeLayout;

/* loaded from: classes2.dex */
public class CreatorScrollView extends IViewCreator {
    ImageView _image;
    int _input;
    TreeNode _node;

    @Override // com.hyll.ViewCreator.IViewCreator
    public String getLabel() {
        return null;
    }

    @Override // com.hyll.ViewCreator.IViewCreator
    public boolean setField(TreeNode treeNode) {
        return true;
    }

    @Override // com.hyll.ViewCreator.IViewCreator
    public boolean updateField(TreeNode treeNode) {
        return true;
    }

    @Override // com.hyll.ViewCreator.IViewCreator
    public boolean verify() {
        return false;
    }

    @Override // com.hyll.ViewCreator.IViewCreator
    public int create(int i, MyRelativeLayout myRelativeLayout, TreeNode treeNode, Rect rect, float f) {
        float fWidth;
        float fWidth2;
        float f2 = treeNode.getFloat("scale");
        this._node = treeNode;
        this._image = new ImageView(myRelativeLayout.getContext());
        if (f2 < 0.01d) {
            f2 = 0.5f;
        }
        if (f2 > 0.01d) {
            fWidth2 = rect.width() * f2;
            fWidth = rect.width() * f2;
            if (rect.height() < fWidth) {
                fWidth = fWidth2;
            }
        } else {
            float f3 = treeNode.getFloat("scalex");
            fWidth = treeNode.getFloat("scaley") * rect.height();
            fWidth2 = f3 * rect.width();
        }
        RelativeLayout.LayoutParams layoutParams = new RelativeLayout.LayoutParams(-1, -1);
        layoutParams.leftMargin = (int) ((rect.left + (rect.width() / 2)) - (fWidth2 / 2.0f));
        layoutParams.topMargin = (int) ((rect.top + (rect.width() / 2)) - (fWidth / 2.0f));
        layoutParams.width = (int) fWidth2;
        int i2 = (int) fWidth;
        layoutParams.height = i2;
        this._image.setImageBitmap(ImageLoader.getBitmap(myRelativeLayout.getContext(), treeNode.get("path")));
        myRelativeLayout.addView(this._image, layoutParams);
        return i2;
    }
}
