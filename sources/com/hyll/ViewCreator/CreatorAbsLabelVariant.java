package com.hyll.ViewCreator;

import android.R;
import android.graphics.Rect;
import android.graphics.Typeface;
import android.widget.ImageView;
import android.widget.RelativeLayout;
import com.hyll.Controller.ConfigActivity;
import com.hyll.Formatter.FormatterHelper;
import com.hyll.Utils.DensityUtil;
import com.hyll.Utils.FontUtil;
import com.hyll.Utils.ImageLoader;
import com.hyll.Utils.Lang;
import com.hyll.Utils.TreeNode;
import com.hyll.Utils.UtilsField;
import com.hyll.View.AutoFitTextView;
import com.hyll.View.MyRelativeLayout;

/* loaded from: classes2.dex */
public class CreatorAbsLabelVariant extends IViewCreator {
    String _hidden_field;
    ImageView _img;
    AutoFitTextView _label;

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
        if (!Lang.get(this._node, "field").isEmpty()) {
            String str = this._node.get(this._node.get("field"));
            if (!str.isEmpty()) {
                this._label.setText(str);
                return;
            } else {
                this._label.setText(Lang.get(this._node, "label"));
                return;
            }
        }
        this._label.setText(Lang.get(this._node, "label"));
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
        Typeface font;
        super.create(i, myRelativeLayout, treeNode, rect, f);
        this._label = new AutoFitTextView(myRelativeLayout.getContext());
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
        this._label.setGravity(UtilsField.getTextAlignment(this._node.node("style.label")));
        this._label.setTextSize(DensityUtil.px2dip(myRelativeLayout.getContext(), this.ih));
        if (!Lang.get(treeNode, "field").isEmpty()) {
            String str = treeNode.get(treeNode.get("field"));
            if (!str.isEmpty()) {
                this._label.setText(str);
            } else {
                this._label.setText(Lang.get(treeNode, "label"));
            }
        } else {
            this._label.setText(Lang.get(treeNode, "label"));
        }
        if (!this._node.get("style.label.size").isEmpty()) {
            this._label.setTextSize((float) (DensityUtil.px2dip(myRelativeLayout.getContext(), rect.height()) * this._node.getDouble("style.label.size")));
        } else {
            this._label.setTextSize((float) (DensityUtil.px2dip(myRelativeLayout.getContext(), rect.height()) * 0.7d));
        }
        if (this._node.has("style.label")) {
            String str2 = this._node.get("style.label.color");
            if (!str2.isEmpty()) {
                this._label.setTextColor(DensityUtil.getRgb(str2));
            } else {
                this._label.setTextColor(myRelativeLayout.getContext().getResources().getColor(R.color.black));
            }
        } else {
            this._label.setTextColor(myRelativeLayout.getContext().getResources().getColor(R.color.black));
        }
        String str3 = this._node.get("style.label.font");
        if (!str3.isEmpty() && (font = FontUtil.getFont(myRelativeLayout.getContext(), str3)) != null) {
            this._label.setTypeface(font);
        }
        if (!treeNode.get("visibile.default").equals("1")) {
            this._label.setVisibility(8);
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
        String str5 = this._node.get("icon");
        if (!str5.isEmpty()) {
            RelativeLayout.LayoutParams layoutParams2 = new RelativeLayout.LayoutParams(-1, -1);
            layoutParams2.topMargin = (int) (layoutParams.topMargin + (rect.height() * 0.0f));
            layoutParams2.width = (int) (rect.height() * 0.6d);
            layoutParams2.height = (int) (rect.height() * 0.6f);
            layoutParams2.leftMargin = (int) (layoutParams.leftMargin + (rect.height() * 0.1d));
            layoutParams.leftMargin = (int) (layoutParams.leftMargin + (rect.height() * 0.7d));
            ImageView imageView = new ImageView(myRelativeLayout.getContext());
            this._img = imageView;
            imageView.setBackground(ImageLoader.getDrawable(ConfigActivity.topActivity(), str5));
            myRelativeLayout.addView(this._img, layoutParams2);
        }
        myRelativeLayout.addView(this._label, layoutParams);
        if (this._node.has("hasspace")) {
            return layoutParams.height;
        }
        return 0;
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
                    AutoFitTextView autoFitTextView = this._label;
                    autoFitTextView.setTextColor(autoFitTextView.getContext().getResources().getColor(R.color.black));
                }
            } else {
                AutoFitTextView autoFitTextView2 = this._label;
                autoFitTextView2.setTextColor(autoFitTextView2.getContext().getResources().getColor(R.color.black));
            }
            String str3 = treeNodeNode.get("label.font");
            if (!str3.isEmpty() && (font = FontUtil.getFont(this._label.getContext(), str3)) != null) {
                this._label.setTypeface(font);
            }
            String str4 = treeNodeNode.get("label.background");
            if (!str4.isEmpty()) {
                AutoFitTextView autoFitTextView3 = this._label;
                autoFitTextView3.setBackground(ImageLoader.getDrawable(autoFitTextView3.getContext(), str4));
            } else if (treeNodeNode.has("label.layer")) {
                this._label.setBackground(DensityUtil.getLayer(treeNodeNode.node("label.layer")));
            }
        }
    }

    @Override // com.hyll.ViewCreator.IViewCreator
    public boolean updateField(TreeNode treeNode) {
        TreeNode treeNodeNode = this._node.node("visibile");
        String str = this._node.get("varfield");
        if (treeNode == null) {
            return true;
        }
        String str2 = treeNode.get(str);
        if (!this._hidden_field.isEmpty()) {
            String str3 = treeNode.get(this._hidden_field);
            if (str3.isEmpty()) {
                str3 = !treeNodeNode.get("empty").isEmpty() ? "empty" : "default";
            }
            String str4 = treeNodeNode.get(str3);
            if (str4.isEmpty()) {
                str4 = treeNodeNode.get("default");
            }
            if (str4.equals("1") || str4.equals("true")) {
                if (this._label.getVisibility() == 8) {
                    this._label.setVisibility(0);
                }
            } else if (this._label.getVisibility() == 0) {
                this._label.setVisibility(8);
            }
        }
        if (!str2.isEmpty() && this._label != null) {
            if (ViewHelper.hasBind(this._node)) {
                treeNode.set(this._node.get("field"), ViewHelper.getBind(this._node));
                this._label.setText((Lang.get(this._node, "field_prefix") + FormatterHelper.get(this._node, treeNode)) + Lang.get(this._node, "field_subfix"));
            } else {
                this._node.set("field", this._node.get("var." + str2 + ".field"));
                this._node.set("field_prefix", this._node.get("var." + str2 + ".field_prefix"));
                this._node.set("field_subfix", this._node.get("var." + str2 + ".field_subfix"));
                this._label.setText((Lang.get(this._node, "field_prefix") + FormatterHelper.get(this._node, treeNode)) + Lang.get(this._node, "field_subfix"));
            }
            if (!this._node.get("stylefield").isEmpty() && !treeNode.get(this._node.get("stylefield")).isEmpty()) {
                updateStyle(treeNode.get(this._node.get("stylefield")));
            }
        }
        return true;
    }
}
