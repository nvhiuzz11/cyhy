package com.hyll.ViewCreator;

import android.R;
import android.graphics.Rect;
import android.graphics.Typeface;
import android.widget.RelativeLayout;
import android.widget.TextView;
import com.hyll.Formatter.FormatterHelper;
import com.hyll.Utils.DensityUtil;
import com.hyll.Utils.FontUtil;
import com.hyll.Utils.ImageLoader;
import com.hyll.Utils.Lang;
import com.hyll.Utils.TreeNode;
import com.hyll.Utils.UtilsApp;
import com.hyll.Utils.UtilsField;
import com.hyll.View.MyRelativeLayout;

/* loaded from: classes2.dex */
public class CreatorAbsMulLabel extends IViewCreator {
    String _hidden_field;
    TextView _label;
    RelativeLayout.LayoutParams params;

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
        this._label.setLayoutParams(layoutParams);
    }

    @Override // com.hyll.ViewCreator.IViewCreator
    public int create(int i, MyRelativeLayout myRelativeLayout, TreeNode treeNode, Rect rect, float f) {
        float f2;
        Typeface font;
        super.create(i, myRelativeLayout, treeNode, rect, f);
        this._label = new TextView(myRelativeLayout.getContext());
        this._vidx = i;
        this._trans = myRelativeLayout.trans();
        this._prect = new Rect(rect);
        this._node = treeNode;
        this._parent = myRelativeLayout;
        initSize();
        RelativeLayout.LayoutParams layoutParams = new RelativeLayout.LayoutParams(-1, -1);
        this.params = layoutParams;
        layoutParams.leftMargin = (int) this.il;
        this.params.topMargin = (int) (this.it - 10.0f);
        this.params.width = (int) this.iw;
        if (this._node.get("height").equals("match")) {
            this.params.bottomMargin = 0;
        } else {
            this.params.height = ((int) this.ih) + 20;
        }
        float f3 = treeNode.getFloat("fontheight");
        if (f3 < 1.0f) {
            f2 = this.ih * f3;
        } else {
            f2 = myRelativeLayout._sx * f3;
        }
        this._label.setTextColor(myRelativeLayout.getContext().getResources().getColor(R.color.black));
        this._label.setText(Lang.get(treeNode, "label"));
        this._label.setGravity(UtilsField.getTextAlignment(this._node.node("style.label")));
        if (this._node.has("style.label")) {
            String str = this._node.get("style.label.color");
            if (!str.isEmpty()) {
                this._label.setTextColor(DensityUtil.getRgb(str));
            }
        }
        String str2 = this._node.get("style.label.font");
        if (!str2.isEmpty() && (font = FontUtil.getFont(myRelativeLayout.getContext(), str2)) != null) {
            this._label.setTypeface(font);
        }
        if (this._node.get("style.label.size").isEmpty()) {
            this._label.setTextSize(0, f2);
        } else if (this._node.getDouble("style.label.size") < 1.0d) {
            this._label.setTextSize((float) (DensityUtil.px2dip(myRelativeLayout.getContext(), rect.height()) * this._node.getDouble("style.label.size")));
        } else {
            this._label.setTextSize(1, (float) this._node.getDouble("style.label.size"));
        }
        if (!treeNode.get("visibile.default").equals("1")) {
            this._label.setVisibility(8);
        }
        if (!this._node.get("stylelink_color").isEmpty()) {
            String str3 = UtilsApp.gsAppCfg().node(this._node.get("stylelink_color")).get("style.label.color");
            if (!str3.isEmpty()) {
                this._label.setTextColor(DensityUtil.getRgb(str3));
            }
        }
        String str4 = treeNode.get("visibile.field");
        this._hidden_field = str4;
        if (str4.isEmpty()) {
            this._hidden_field = treeNode.get("field");
        }
        if (ViewHelper.hasBind(treeNode)) {
            TreeNode treeNode2 = new TreeNode();
            treeNode2.set(this._node.get("field"), ViewHelper.getBind(treeNode));
            updateField(treeNode2);
        }
        myRelativeLayout.addView(this._label, this.params);
        if (this._node.has("hasspace")) {
            return this.params.height;
        }
        return 0;
    }

    @Override // com.hyll.ViewCreator.IViewCreator
    public boolean updateField(TreeNode treeNode) {
        TreeNode treeNodeNode = this._node.node("visibile");
        String str = this._node.get("field");
        if (!this._hidden_field.isEmpty()) {
            String str2 = treeNode.get(this._hidden_field);
            if (str2.isEmpty()) {
                str2 = !treeNodeNode.get("empty").isEmpty() ? "empty" : "default";
            }
            String str3 = treeNodeNode.get(str2);
            if (str3.isEmpty()) {
                str3 = treeNodeNode.get("default");
            }
            if (str3.equals("1") || str3.equals("true")) {
                if (this._label.getVisibility() == 8) {
                    this._label.setVisibility(0);
                }
            } else if (this._label.getVisibility() == 0) {
                this._label.setVisibility(8);
            }
        }
        if (!str.isEmpty() && this._label != null) {
            if (ViewHelper.hasBind(this._node)) {
                treeNode.set(this._node.get("field"), ViewHelper.getBind(this._node));
                this._label.setText((Lang.get(this._node, "field_prefix") + FormatterHelper.get(this._node, treeNode)) + Lang.get(this._node, "field_subfix"), TextView.BufferType.NORMAL);
                this._label.setLayoutParams(this.params);
            } else {
                String str4 = (Lang.get(this._node, "field_prefix") + FormatterHelper.get(this._node, treeNode)) + Lang.get(this._node, "field_subfix");
                if (!str4.isEmpty()) {
                    this._label.setText(str4, TextView.BufferType.NORMAL);
                    this._label.setLayoutParams(this.params);
                }
            }
            this._node.get("stylefield");
            treeNode.get(this._node.get("stylefield"));
            if (!this._node.get("stylefield").isEmpty() && !treeNode.get(this._node.get("stylefield")).isEmpty()) {
                updateStyle(treeNode.get(this._node.get("stylefield")));
            }
        }
        return true;
    }

    public void updateStyle(String str) {
        Typeface font;
        if (this._node.has("style" + str)) {
            TreeNode treeNodeNode = this._node.node("style" + str);
            if (treeNodeNode.has("label")) {
                String str2 = treeNodeNode.get("label.color");
                if (!str2.isEmpty()) {
                    this._label.setTextColor(DensityUtil.getRgb(str2));
                } else {
                    TextView textView = this._label;
                    textView.setTextColor(textView.getContext().getResources().getColor(R.color.black));
                }
            } else {
                TextView textView2 = this._label;
                textView2.setTextColor(textView2.getContext().getResources().getColor(R.color.black));
            }
            String str3 = treeNodeNode.get("label.font");
            if (!str3.isEmpty() && (font = FontUtil.getFont(this._label.getContext(), str3)) != null) {
                this._label.setTypeface(font);
            }
            String str4 = treeNodeNode.get("label.background");
            if (!str4.isEmpty()) {
                TextView textView3 = this._label;
                textView3.setBackground(ImageLoader.getDrawable(textView3.getContext(), str4));
            } else if (treeNodeNode.has("label.layer")) {
                this._label.setBackground(DensityUtil.getLayer(treeNodeNode.node("label.layer")));
            }
        }
    }
}
