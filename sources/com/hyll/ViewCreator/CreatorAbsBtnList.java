package com.hyll.ViewCreator;

import android.graphics.Rect;
import android.widget.RelativeLayout;
import com.hyll.Utils.ImageLoader;
import com.hyll.Utils.TreeNode;
import com.hyll.View.ButtonListView;
import com.hyll.View.MyRelativeLayout;

/* loaded from: classes2.dex */
public class CreatorAbsBtnList extends IViewCreator {
    int _input;
    String _simg;
    ButtonListView _view;

    @Override // com.hyll.ViewCreator.IViewCreator
    public String getLabel() {
        return null;
    }

    @Override // com.hyll.ViewCreator.IViewCreator
    public boolean setField(TreeNode treeNode) {
        return true;
    }

    @Override // com.hyll.ViewCreator.IViewCreator
    public boolean verify() {
        return false;
    }

    @Override // com.hyll.ViewCreator.IViewCreator
    public void changeLang(TreeNode treeNode) {
        ButtonListView buttonListView = this._view;
        if (buttonListView != null) {
            buttonListView.changeLang(treeNode);
        }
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
    public void setTrans(String str) {
        this._trans = str;
        ButtonListView buttonListView = this._view;
        if (buttonListView != null) {
            buttonListView._trans = str;
        }
    }

    @Override // com.hyll.ViewCreator.IViewCreator
    public int create(int i, MyRelativeLayout myRelativeLayout, TreeNode treeNode, Rect rect, float f) {
        Rect rect2 = new Rect();
        super.create(i, myRelativeLayout, treeNode, rect, f);
        this._view = new ButtonListView(i, myRelativeLayout, this._widget);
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
        this._view.initView(this._node, rect2);
        myRelativeLayout.addView(this._view, layoutParams);
        if (treeNode.get("hasspace").equals("1")) {
            return (int) this.ih;
        }
        return 0;
    }

    @Override // com.hyll.ViewCreator.IViewCreator
    public boolean updateField(TreeNode treeNode) {
        boolean z;
        TreeNode treeNodeNode = this._node.node("visibile");
        String str = this._node.get("field");
        if (str.isEmpty()) {
            z = false;
        } else {
            String str2 = treeNode.get(str);
            if (str2.isEmpty()) {
                str2 = "default";
            }
            String str3 = treeNodeNode.get(str2);
            if (str3.isEmpty()) {
                str3 = treeNodeNode.get("default");
            }
            if (str3.equals("1") || str3.equalsIgnoreCase("true")) {
                if (this._view.getVisibility() != 0) {
                    this._view.setVisibility(0);
                }
                z = true;
            } else {
                if (this._view.getVisibility() != 8) {
                    this._view.setVisibility(8);
                }
                z = false;
            }
        }
        if (!z) {
            return true;
        }
        TreeNode treeNodeNode2 = this._node.node("image");
        String str4 = this._node.get("field");
        String str5 = "";
        int i = 0;
        while (true) {
            String str6 = treeNode.get(str4);
            str5 = str5 + str6;
            i++;
            String str7 = this._node.get("field" + i);
            if (str6.isEmpty()) {
                break;
            }
            str4 = str7;
        }
        if (str5.isEmpty()) {
            str5 = "default";
        }
        String str8 = treeNodeNode2.get(str5);
        if (str8.isEmpty()) {
            str8 = treeNodeNode2.get("default");
        }
        if (!str8.isEmpty()) {
            if (!str8.equals(this._simg)) {
                this._simg = str8;
                ButtonListView buttonListView = this._view;
                buttonListView.setBackground(ImageLoader.getDrawable(buttonListView.getContext(), str8));
            }
        } else {
            this._view.setBackgroundResource(0);
        }
        return true;
    }
}
