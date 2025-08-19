package com.hyll.ViewCreator;

import android.graphics.Rect;
import android.view.View;
import android.widget.HorizontalScrollView;
import android.widget.RelativeLayout;
import android.widget.ScrollView;
import com.hyll.Cmd.CmdHelper;
import com.hyll.Formatter.FormatterHelper;
import com.hyll.Utils.DensityUtil;
import com.hyll.Utils.TreeNode;
import com.hyll.Utils.UtilsApp;
import com.hyll.View.MyRelativeLayout;

/* loaded from: classes2.dex */
public class CreatorAbsScaleView extends IViewCreator {
    protected HorizontalScrollView _hscroll;
    MyRelativeLayout _layout;
    Rect _rect;
    protected ScrollView _scroll;
    RelativeLayout.LayoutParams params;
    TreeNode updswap = new TreeNode();

    @Override // com.hyll.ViewCreator.IViewCreator
    public void changeLang(TreeNode treeNode) {
    }

    @Override // com.hyll.ViewCreator.IViewCreator
    public String getLabel() {
        return "";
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
    public void onResize() {
        MyRelativeLayout myRelativeLayout = this._parent;
        initSize();
        if (this._node.has("style.layer")) {
            this._layout.setBackground(DensityUtil.getLayer(this._node.node("style.layer")));
        }
        RelativeLayout.LayoutParams layoutParams = new RelativeLayout.LayoutParams(-1, -1);
        layoutParams.leftMargin = (int) this.il;
        layoutParams.topMargin = (int) this.it;
        layoutParams.width = (int) this.iw;
        layoutParams.height = (int) this.ih;
        this._layout._iw = (int) this.iw;
        this._layout._ih = (int) this.ih;
        this._layout.setLayoutParams(layoutParams);
    }

    @Override // com.hyll.ViewCreator.IViewCreator
    public int create(int i, MyRelativeLayout myRelativeLayout, TreeNode treeNode, Rect rect, float f) {
        this._rect = new Rect();
        super.create(i, myRelativeLayout, treeNode, rect, f);
        this._vidx = i;
        MyRelativeLayout myRelativeLayout2 = new MyRelativeLayout(myRelativeLayout.getContext());
        this._layout = myRelativeLayout2;
        myRelativeLayout2._title_height = myRelativeLayout._title_height;
        this._layout.setClipToPadding(false);
        this._layout.setClipChildren(false);
        this._trans = myRelativeLayout.trans();
        this._prect = new Rect(rect);
        this._node = treeNode;
        this._parent = myRelativeLayout;
        initSize();
        this._layout.setClipChildren(true);
        RelativeLayout.LayoutParams layoutParams = new RelativeLayout.LayoutParams(-2, -2);
        this.params = layoutParams;
        layoutParams.leftMargin = (int) this.il;
        this.params.topMargin = (int) this.it;
        this.params.width = (int) this.iw;
        this.params.height = (int) this.ih;
        this._layout._iw = (int) this.iw;
        this._layout._ih = (int) this.ih;
        this._layout._vw = this._node.getInt("logic_width") > 0 ? this._node.getInt("logic_width") : this.w;
        this._layout._vh = this._node.getInt("logic_height") > 0 ? this._node.getInt("logic_height") : this.h;
        this._layout._ctrl = myRelativeLayout._ctrl;
        this._rect.left = 0;
        this._rect.top = 0;
        this._rect.right = (int) this.iw;
        this._rect.bottom = (int) this.ih;
        styleBackground(this._layout);
        if (this._node.get("clickable").equals("1")) {
            this._layout.setClickable(true);
            this._layout.setOnClickListener(new View.OnClickListener() { // from class: com.hyll.ViewCreator.CreatorAbsScaleView.1
                @Override // android.view.View.OnClickListener
                public void onClick(View view) {
                    if (CreatorAbsScaleView.this._node.has("action")) {
                        if (CreatorAbsScaleView.this._node.get("saveswap").equals("1")) {
                            UtilsApp.gsSwap().node("cmd").copy(CreatorAbsScaleView.this.updswap);
                        }
                        CmdHelper.viewAction(CreatorAbsScaleView.this._vidx, CreatorAbsScaleView.this._widget, CreatorAbsScaleView.this._node, null, CreatorAbsScaleView.this._trans);
                    }
                }
            });
        }
        if (this._node.get("longclick").equals("1")) {
            this._layout.setClickable(true);
            this._layout.setOnLongClickListener(new View.OnLongClickListener() { // from class: com.hyll.ViewCreator.CreatorAbsScaleView.2
                @Override // android.view.View.OnLongClickListener
                public boolean onLongClick(View view) {
                    if (!CreatorAbsScaleView.this._node.has("longaction")) {
                        return false;
                    }
                    CmdHelper.viewAction(CreatorAbsScaleView.this._vidx, CreatorAbsScaleView.this._widget, CreatorAbsScaleView.this._node.node("longaction"), null, CreatorAbsScaleView.this._trans);
                    return false;
                }
            });
        }
        myRelativeLayout.addView(this._layout, this.params);
        this._gv = this._layout;
        return 0;
    }

    @Override // com.hyll.ViewCreator.IViewCreator
    public boolean updateField(TreeNode treeNode) throws NumberFormatException {
        String bind;
        float f;
        TreeNode treeNodeNode = this._node.node("visibile");
        String str = this._node.get("field");
        if (this._layout == null) {
            return true;
        }
        if (ViewHelper.checkRole(this._node)) {
            if (!this._node.has("field")) {
                if (this._layout.getVisibility() == 8) {
                    this._layout.setVisibility(0);
                }
                return true;
            }
            if (!str.isEmpty()) {
                bind = treeNode.get(str);
            } else {
                bind = ViewHelper.hasBind(this._node) ? ViewHelper.getBind(this._node) : null;
            }
            if (bind != null) {
                if (bind.isEmpty()) {
                    bind = !treeNodeNode.get("empty").isEmpty() ? "empty" : "default";
                }
                String str2 = treeNodeNode.get(bind);
                if (str2.isEmpty()) {
                    str2 = treeNodeNode.get("default");
                }
                if (str2.equals("1") || str2.equalsIgnoreCase("true")) {
                    if (this._layout.getVisibility() != 0) {
                        onShowLayout(this._layout, true);
                        this._layout.setVisibility(0);
                    }
                } else {
                    this._layout.setVisibility(8);
                }
            }
            String str3 = FormatterHelper.get(this._node, treeNode);
            if (str3.isEmpty()) {
                str3 = "0";
            }
            float f2 = this._node.getFloat("max");
            try {
                f = Float.parseFloat(str3);
            } catch (Exception e) {
                e.printStackTrace();
                f = 0.0f;
            }
            if (f2 > 0.0f) {
                if (f > f2) {
                    f = f2;
                }
                this.params.width = (int) ((this.iw * f) / f2);
                this._layout.setLayoutParams(this.params);
            }
            if (!this._node.get("stylefield").isEmpty() && !treeNode.get(this._node.get("stylefield")).isEmpty()) {
                updateStyle(treeNode.get(this._node.get("stylefield")));
            }
            return true;
        }
        if (this._layout.getVisibility() == 0) {
            this._layout.setVisibility(8);
        }
        return true;
    }

    public void updateStyle(String str) {
        TreeNode treeNodeNode;
        if (this._node.has("style" + str)) {
            treeNodeNode = this._node.node("style" + str);
        } else {
            treeNodeNode = this._node.node("style");
        }
        if (!treeNodeNode.get("background.color").isEmpty()) {
            this._layout.setBackgroundColor(DensityUtil.getArgb(treeNodeNode.get("background.color")));
        } else if (treeNodeNode.has("layer")) {
            this._layout.setBackground(DensityUtil.getLayer(treeNodeNode.node("layer")));
        }
        if (treeNodeNode.has("alpha")) {
            this._layout.setAlpha(treeNodeNode.getFloat("alpha"));
        }
    }

    @Override // com.hyll.ViewCreator.IViewCreator
    public View getView() {
        return this._layout;
    }
}
