package com.hyll.ViewCreator;

import android.graphics.Rect;
import android.graphics.Typeface;
import android.text.InputFilter;
import android.widget.EditText;
import android.widget.RelativeLayout;
import android.widget.TextView;
import com.hyll.Controller.ConfigActivity;
import com.hyll.Controller.UnLockController;
import com.hyll.Utils.DensityUtil;
import com.hyll.Utils.FontUtil;
import com.hyll.Utils.ImageLoader;
import com.hyll.Utils.Lang;
import com.hyll.Utils.Password;
import com.hyll.Utils.ResUtil;
import com.hyll.Utils.TreeNode;
import com.hyll.Utils.UtilsApp;
import com.hyll.View.MyRelativeLayout;
import com.hyll.cyhy2.R;

/* loaded from: classes2.dex */
public class CreatorTextArea extends IViewCreator {
    int _input;
    TextView _label;
    EditText _text;

    @Override // com.hyll.ViewCreator.IViewCreator
    public boolean verify() {
        return false;
    }

    @Override // com.hyll.ViewCreator.IViewCreator
    public void changeLang(TreeNode treeNode) {
        this._label.setText(Lang.get(this._node, "label"));
    }

    @Override // com.hyll.ViewCreator.IViewCreator
    public int create(int i, MyRelativeLayout myRelativeLayout, TreeNode treeNode, Rect rect, float f) {
        TreeNode treeNodeNode;
        Typeface font;
        Typeface font2;
        treeNode.getFloat("scale");
        float f2 = treeNode.getFloat("labelheight") * myRelativeLayout._sx;
        this._node = treeNode;
        RelativeLayout.LayoutParams layoutParams = new RelativeLayout.LayoutParams(-1, -1);
        double d = f2;
        double d2 = 0.3d * d;
        layoutParams.leftMargin = (int) (rect.left + d2);
        layoutParams.topMargin = rect.top;
        double d3 = 0.6d * d;
        layoutParams.width = (int) (rect.width() - d3);
        layoutParams.height = (int) (0.7d * d);
        RelativeLayout.LayoutParams layoutParams2 = new RelativeLayout.LayoutParams(-1, -1);
        layoutParams2.leftMargin = (int) (rect.left + d2);
        layoutParams2.width = (int) (rect.width() - d3);
        layoutParams2.topMargin = (int) (rect.top + (0.8d * d));
        layoutParams2.height = (int) (rect.height() - (d * 1.3d));
        this._label = new TextView(myRelativeLayout.getContext());
        this._text = new EditText(myRelativeLayout.getContext());
        this._label.setTextColor(myRelativeLayout.getContext().getResources().getColor(R.color.black));
        this._label.setText(Lang.get(treeNode, "label"));
        this._label.setTextSize((float) (DensityUtil.px2dip(myRelativeLayout.getContext(), f2) * 0.32d));
        this._label.setGravity(19);
        this._text.setTextSize((float) (DensityUtil.px2dip(myRelativeLayout.getContext(), f2) * 0.32d));
        this._text.setGravity(51);
        this._text.setInputType(131072);
        this._text.setMinLines(3);
        this._text.setMaxLines(20);
        this._text.setSingleLine(false);
        this._text.setLines((int) (rect.height() / f2));
        if (this._node.get("stylelink").isEmpty()) {
            treeNodeNode = this._node;
        } else {
            treeNodeNode = UtilsApp.gsAppCfg().node(this._node.get("stylelink"));
        }
        if (treeNodeNode.has("style.label")) {
            String str = treeNodeNode.get("style.label.color");
            if (!str.isEmpty()) {
                this._label.setTextColor(DensityUtil.getRgb(str));
            }
            String str2 = treeNodeNode.get("style.label.font");
            if (!str2.isEmpty() && (font2 = FontUtil.getFont(myRelativeLayout.getContext(), str2)) != null) {
                this._label.setTypeface(font2);
            }
        }
        if (treeNodeNode.has("style.text")) {
            String str3 = treeNodeNode.get("style.text.length");
            if (!str3.isEmpty()) {
                this._text.setFilters(new InputFilter[]{new InputFilter.LengthFilter(Integer.parseInt(str3))});
            }
            String str4 = treeNodeNode.get("style.text.color");
            if (!str4.isEmpty()) {
                this._text.setTextColor(DensityUtil.getRgb(str4));
            }
            String str5 = treeNodeNode.get("style.text.background");
            if (treeNodeNode.get("style.layer.mode").equals("draw")) {
                this._text.setBackground(DensityUtil.getLayer(treeNodeNode.node("style.layer")));
            } else if (str5.equalsIgnoreCase("transparent")) {
                this._text.setBackgroundResource(R.drawable.transparent);
            } else if (!str5.isEmpty()) {
                if (str5.charAt(0) == '@') {
                    int draw = ResUtil.getDraw(str5);
                    if (draw > 0) {
                        this._text.setBackgroundResource(draw);
                    }
                } else {
                    this._text.setBackground(ImageLoader.getDrawable(ConfigActivity.topActivity(), str5));
                }
            }
            String str6 = treeNodeNode.get("style.text.font");
            if (!str6.isEmpty() && (font = FontUtil.getFont(myRelativeLayout.getContext(), str6)) != null) {
                this._text.setTypeface(font);
            }
        }
        if (ViewHelper.hasBind(treeNode)) {
            TreeNode treeNode2 = new TreeNode();
            treeNode2.set(this._node.get("field"), ViewHelper.getBind(treeNode));
            updateField(treeNode2);
        }
        myRelativeLayout.addView(this._label, layoutParams);
        myRelativeLayout.addView(this._text, layoutParams2);
        return rect.height();
    }

    @Override // com.hyll.ViewCreator.IViewCreator
    public boolean setField(TreeNode treeNode) {
        EditText editText = this._text;
        if (editText == null) {
            return false;
        }
        if (this._input == 128) {
            if (editText.getText().length() < 6) {
                treeNode.set(this._node.get("field"), this._text.getText().toString());
                return true;
            }
            treeNode.set(this._node.get("field"), Password.encode(this._text.getText().toString()));
            return true;
        }
        if (this._node.get(UnLockController.MODE).equals("tids")) {
            treeNode.set(this._node.get("field"), this._text.getText().toString().replace("，", ",").replace(" ", ","));
            return true;
        }
        treeNode.set(this._node.get("field"), this._text.getText().toString());
        return true;
    }

    @Override // com.hyll.ViewCreator.IViewCreator
    public void saveField() {
        if (ViewHelper.hasBind(this._node)) {
            ViewHelper.setBind(this._vidx, this._node, this._text.getText().toString());
        }
    }

    @Override // com.hyll.ViewCreator.IViewCreator
    public boolean updateField(TreeNode treeNode) {
        EditText editText = this._text;
        if (editText == null || treeNode == null) {
            return false;
        }
        if (this._input != 128) {
            editText.setText(treeNode.get(this._node.get("field")));
            return true;
        }
        editText.setText("");
        return true;
    }

    @Override // com.hyll.ViewCreator.IViewCreator
    public String getLabel() {
        return this._node.get("field");
    }
}
