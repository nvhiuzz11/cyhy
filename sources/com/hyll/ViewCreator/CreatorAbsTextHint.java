package com.hyll.ViewCreator;

import android.graphics.Rect;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.RelativeLayout;
import com.hyll.Controller.ConfigActivity;
import com.hyll.Utils.DensityUtil;
import com.hyll.Utils.ImageLoader;
import com.hyll.Utils.Lang;
import com.hyll.Utils.Password;
import com.hyll.Utils.TreeNode;
import com.hyll.View.MyRelativeLayout;
import com.hyll.export.UtilsVar;
import com.hyll.speech.Constant;

/* loaded from: classes2.dex */
public class CreatorAbsTextHint extends IViewCreator {
    String _field;
    ImageView _img;
    int _input;
    EditText _text;

    @Override // com.hyll.ViewCreator.IViewCreator
    public boolean verify() {
        return false;
    }

    @Override // com.hyll.ViewCreator.IViewCreator
    public void changeLang(TreeNode treeNode) {
        this._text.setHint(Lang.get(this._node, "hint"));
    }

    @Override // com.hyll.ViewCreator.IViewCreator
    public int create(int i, MyRelativeLayout myRelativeLayout, TreeNode treeNode, Rect rect, float f) {
        RelativeLayout.LayoutParams layoutParams;
        float f2;
        DensityUtil.dip2px(myRelativeLayout.getContext(), treeNode.getInt("style.text.ems"));
        this._node = treeNode;
        EditText editText = new EditText(myRelativeLayout.getContext());
        this._text = editText;
        this._gv = editText;
        super.create(i, myRelativeLayout, treeNode, rect, f);
        this._vidx = i;
        this._trans = myRelativeLayout.trans();
        this._prect = new Rect(rect);
        this._node = treeNode;
        this._parent = myRelativeLayout;
        initSize();
        RelativeLayout.LayoutParams layoutParams2 = new RelativeLayout.LayoutParams(-1, -1);
        layoutParams2.leftMargin = (int) this.il;
        layoutParams2.topMargin = (int) this.it;
        layoutParams2.width = (int) this.iw;
        layoutParams2.height = (int) this.ih;
        this._text.setGravity(19);
        this._field = treeNode.get("field");
        if (treeNode.get(Constant.VAD_INPUT).compareToIgnoreCase("password") == 0) {
            this._input = 128;
            this._text.setInputType(TreeNode.stringValue);
        } else {
            this._text.setInputType(1);
        }
        this._text.setHint(Lang.get(treeNode, "hint"));
        String str = this._node.get("icon");
        if (str.isEmpty()) {
            layoutParams = null;
        } else {
            layoutParams = new RelativeLayout.LayoutParams(-1, -1);
            layoutParams.topMargin = (int) (layoutParams2.topMargin + (this.ih * 0.1f));
            layoutParams.width = (int) (this.ih * 0.7d);
            layoutParams.height = (int) (this.ih * 0.7f);
            layoutParams.leftMargin = (int) (layoutParams2.leftMargin + (this.ih * 0.15d));
            ImageView imageView = new ImageView(myRelativeLayout.getContext());
            this._img = imageView;
            imageView.setBackground(ImageLoader.getDrawable(ConfigActivity.topActivity(), str));
        }
        styleText(this._text);
        if (!this._node.get("fontheight").isEmpty()) {
            this._text.setLines(this._node.getInt("lines"));
            this._text.setMaxLines(10);
            float f3 = treeNode.getFloat("fontheight");
            if (f3 < 1.0f) {
                f2 = this.ih * f3;
            } else {
                f2 = myRelativeLayout._sx * f3;
            }
            this._text.setTextSize(0, f2);
        }
        if (!treeNode.get("initload").isEmpty()) {
            this._text.setText(UtilsVar.getString("field." + treeNode.get("initload")));
        }
        myRelativeLayout.addView(this._text, layoutParams2);
        View view = this._img;
        if (view != null && layoutParams != null) {
            myRelativeLayout.addView(view, layoutParams);
        }
        return rect.height();
    }

    @Override // com.hyll.ViewCreator.IViewCreator
    public boolean setField(TreeNode treeNode) {
        if (this._text == null || this._field.isEmpty() || treeNode == null) {
            return false;
        }
        String string = this._text.getText().toString();
        if (this._input != 128 || this._text.getText().length() < 6) {
            treeNode.set(this._field, string);
        } else {
            treeNode.set(this._field, Password.encode(string));
        }
        if (this._node.get("initsave").isEmpty()) {
            return true;
        }
        UtilsVar.setString("field." + this._node.get("initsave"), string);
        return true;
    }

    @Override // com.hyll.ViewCreator.IViewCreator
    public boolean updateField(TreeNode treeNode) {
        if (this._text == null) {
            return false;
        }
        String str = this._node.get("field");
        if (!str.isEmpty() && treeNode.has(str)) {
            String string = treeNode.get(str);
            if (string.isEmpty() && !this._node.get("initload").isEmpty()) {
                string = UtilsVar.getString("field." + this._node.get("initload"));
            }
            if (this._input != 128) {
                this._text.setText(string);
            } else {
                this._text.setText("");
            }
        }
        return true;
    }

    @Override // com.hyll.ViewCreator.IViewCreator
    public String getLabel() {
        return this._node.get("field");
    }
}
