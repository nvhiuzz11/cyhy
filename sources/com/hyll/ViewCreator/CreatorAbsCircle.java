package com.hyll.ViewCreator;

import android.graphics.Rect;
import android.widget.RelativeLayout;
import com.hyll.Utils.TreeNode;
import com.hyll.View.CircleView;
import com.hyll.View.MyRelativeLayout;
import com.hyll.cyhy2.R;

/* loaded from: classes2.dex */
public class CreatorAbsCircle extends IViewCreator {
    public static int[] ImgaeItems = {R.drawable.ios_thumb, R.drawable.ios_thumb_disable, R.drawable.ios_thumb_selector, R.drawable.ios_thumb, R.drawable.ios_thumb, R.drawable.ios_thumb, R.drawable.ios_thumb, R.drawable.ios_thumb};
    public static String[] TextItems = {"公鸡", "狐狸", "螃蟹", "考拉", "小马", "老虎", "小猪", "河马"};
    CircleView _circle;
    String _hidden_field;

    @Override // com.hyll.ViewCreator.IViewCreator
    public void changeLang(TreeNode treeNode) {
    }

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
    public void onResize() {
        initSize();
        RelativeLayout.LayoutParams layoutParams = new RelativeLayout.LayoutParams(-1, -1);
        layoutParams.leftMargin = (int) this.il;
        layoutParams.topMargin = (int) this.it;
        layoutParams.width = (int) this.iw;
        layoutParams.height = (int) this.ih;
        this._circle.setLayoutParams(layoutParams);
    }

    @Override // com.hyll.ViewCreator.IViewCreator
    public int create(int i, MyRelativeLayout myRelativeLayout, TreeNode treeNode, Rect rect, float f) {
        Rect rect2 = new Rect();
        super.create(i, myRelativeLayout, treeNode, rect, f);
        this._circle = new CircleView(myRelativeLayout.getContext(), this._widget);
        this._vidx = i;
        this._trans = myRelativeLayout.trans();
        this._prect = new Rect(rect);
        this._node = treeNode;
        this._parent = myRelativeLayout;
        initSize();
        RelativeLayout.LayoutParams layoutParams = new RelativeLayout.LayoutParams(-1, -1);
        layoutParams.leftMargin = (int) this.il;
        layoutParams.topMargin = (int) this.it;
        layoutParams.width = (int) this.iw;
        layoutParams.height = (int) this.ih;
        rect2.left = 0;
        rect2.top = 0;
        rect2.right = layoutParams.width;
        rect2.bottom = layoutParams.height;
        this._circle.init(treeNode, rect2);
        myRelativeLayout.addView(this._circle, layoutParams);
        return rect.height();
    }
}
