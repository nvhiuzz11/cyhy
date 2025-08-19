package com.hyll.ViewCreator;

import android.graphics.Rect;
import android.view.View;
import android.widget.HorizontalScrollView;
import android.widget.ScrollView;
import com.hyll.Utils.DensityUtil;
import com.hyll.Utils.TreeNode;
import com.hyll.View.MyRelativeLayout;
import java.util.Iterator;
import java.util.List;

/* loaded from: classes2.dex */
public class CreatorContainer extends IViewCreator {
    protected HorizontalScrollView _hscroll;
    int _idx;
    MyRelativeLayout _layout;
    Rect _rect;
    protected ScrollView _scroll;
    TreeNode updswap = new TreeNode();

    @Override // com.hyll.ViewCreator.IViewCreator
    public void changeLang(TreeNode treeNode) {
    }

    @Override // com.hyll.ViewCreator.IViewCreator
    public String getLabel() {
        return "";
    }

    @Override // com.hyll.ViewCreator.IViewCreator
    public void onResize() {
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
        this._rect = new Rect();
        super.create(i, myRelativeLayout, treeNode, rect, f);
        this._idx = i;
        this._layout = myRelativeLayout;
        this._trans = myRelativeLayout.trans();
        this._prect = new Rect(rect);
        this._node = treeNode;
        this._parent = myRelativeLayout;
        createChild(treeNode);
        return 0;
    }

    protected void createChild(TreeNode treeNode) {
        int iDip2px;
        float f;
        Rect rect = new Rect();
        TreeNode treeNodeNode = treeNode.node("items");
        float f2 = treeNode.getFloat("rate");
        float f3 = treeNode.getFloat("linespace");
        float f4 = treeNode.getFloat("lineheight");
        if (treeNode.getFloat("lineheight_px") > 10.0f) {
            f = (treeNode.getFloat("lineheight_px") / this.h) * this.ih;
        } else {
            if (f4 < 0.1d) {
                iDip2px = DensityUtil.dip2px(this._parent.getContext(), 45.0f);
            } else {
                iDip2px = DensityUtil.dip2px(this._parent.getContext(), f4);
            }
            f = iDip2px;
        }
        float f5 = f;
        List<IViewCreator> viewList = ViewHelper.getViewList(this._idx);
        Iterator<String> it = treeNodeNode.enumerator(-14).iterator();
        float fDip2px = 0.0f;
        while (it.hasNext()) {
            TreeNode treeNodeNode2 = treeNodeNode.node(it.next());
            IViewCreator iViewCreatorNewViewCreator = ViewHelper.newViewCreator(treeNodeNode2.get("type"), this._widget);
            if (iViewCreatorNewViewCreator != null) {
                float f6 = (treeNodeNode2.getFloat("height") * this._layout._ih) / this._layout._vh;
                iViewCreatorNewViewCreator.setId(treeNodeNode2.get("id"));
                if (treeNodeNode2.get("height").equals("match")) {
                    f6 = this._rect.bottom - this._rect.top;
                } else if (f6 < 0.01d) {
                    f6 = f5;
                }
                rect.set(0, 0, this._layout._iw, (int) (f6 + fDip2px));
                viewList.add(iViewCreatorNewViewCreator);
                int iCreate = iViewCreatorNewViewCreator.create(this._idx, this._layout, treeNodeNode2, rect, f2);
                if (iCreate >= 0) {
                    fDip2px += iCreate + f3 + DensityUtil.dip2px(this._layout.getContext(), treeNodeNode2.getFloat("space"));
                }
            }
        }
    }

    @Override // com.hyll.ViewCreator.IViewCreator
    public View getView() {
        return this._layout;
    }
}
