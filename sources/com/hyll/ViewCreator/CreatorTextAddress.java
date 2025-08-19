package com.hyll.ViewCreator;

import android.graphics.Rect;
import android.widget.RelativeLayout;
import android.widget.TextView;
import com.hyll.Cmd.CmdHelper;
import com.hyll.Cmd.IAction;
import com.hyll.Utils.Lang;
import com.hyll.Utils.TreeNode;
import com.hyll.View.AutoFitTextView;
import com.hyll.View.MyRelativeLayout;

/* loaded from: classes2.dex */
public class CreatorTextAddress extends IViewCreator {
    int _input;
    AutoFitTextView _label;
    RelativeLayout _layout;
    TextView _text;
    String _lastval = null;
    TreeNode _addr = new TreeNode();

    @Override // com.hyll.ViewCreator.IViewCreator
    public void changeLang(TreeNode treeNode) {
        this._label.setText(Lang.get(this._node, "label"));
        this._label.setHint(Lang.get(this._node, "hint"));
        if (this._node.get("hint").isEmpty()) {
            return;
        }
        this._text.setHint(Lang.get(this._node.get("hint")));
    }

    @Override // com.hyll.ViewCreator.IViewCreator
    public int create(int i, MyRelativeLayout myRelativeLayout, TreeNode treeNode, Rect rect, float f) {
        this._vidx = i;
        this._trans = myRelativeLayout.trans();
        this._prect = new Rect(rect);
        this._node = treeNode;
        this._parent = myRelativeLayout;
        initSizeFlat();
        if (treeNode.has("rate")) {
            f = treeNode.getFloat("rate");
        }
        this._layout = new RelativeLayout(myRelativeLayout.getContext());
        this._label = new AutoFitTextView(myRelativeLayout.getContext());
        TextView textView = new TextView(myRelativeLayout.getContext());
        this._text = textView;
        textView.setPadding(5, 0, 0, 0);
        this._label.setText(Lang.get(treeNode, "label"));
        this._text.setHint(Lang.get(treeNode, "hint"));
        if (this._node.get("disable").equals("1")) {
            this._text.setEnabled(false);
        }
        styleLabel(this._label);
        styleFieldLabel(this._text);
        styleListBackground(this._layout, rect);
        styleSeparator(this._layout, rect);
        addListIcon(this._layout, rect);
        addListArrow(this._layout, rect);
        setListLabelLayoutParams(this._layout, this._label, rect, f);
        setListTextLayoutParams(this._layout, this._text, rect, f);
        if (f < 0.01d) {
            this._label.setVisibility(8);
        }
        this._label.setSingleLine();
        this._text.setGravity(19);
        if (this._node.has("actiondef")) {
            CmdHelper.viewAction(this._vidx, this._widget, this._node.node("actiondef"), new IAction.Delegate() { // from class: com.hyll.ViewCreator.CreatorTextAddress.1
                @Override // com.hyll.Cmd.IAction.Delegate
                public void beginExecute(int i2, TreeNode treeNode2) {
                }

                @Override // com.hyll.Cmd.IAction.Delegate
                public void endExecute(int i2, TreeNode treeNode2) {
                }

                @Override // com.hyll.Cmd.IAction.Delegate
                public void exceptinExecute(int i2, TreeNode treeNode2) {
                }

                @Override // com.hyll.Cmd.IAction.Delegate
                public void finishExecute(int i2, TreeNode treeNode2) {
                    CreatorTextAddress.this._addr.copy(treeNode2.node("body"));
                    CreatorTextAddress.this._addr.set("addressid", CreatorTextAddress.this._addr.getInt("id"));
                    CreatorTextAddress.this._addr.erase("id");
                    CreatorTextAddress.this._text.setText(CreatorTextAddress.this._addr.get("province") + CreatorTextAddress.this._addr.get("city") + CreatorTextAddress.this._addr.get("district") + CreatorTextAddress.this._addr.get("addr"));
                }
            }, this._trans);
        }
        RelativeLayout.LayoutParams layoutParams = new RelativeLayout.LayoutParams(-1, -1);
        layoutParams.leftMargin = rect.left;
        layoutParams.topMargin = rect.top;
        layoutParams.width = rect.width();
        layoutParams.height = rect.height();
        myRelativeLayout.addView(this._layout, layoutParams);
        return rect.height();
    }

    @Override // com.hyll.ViewCreator.IViewCreator
    public boolean setField(TreeNode treeNode) {
        treeNode.copy(this._addr);
        return false;
    }

    @Override // com.hyll.ViewCreator.IViewCreator
    public void saveField() {
        if (ViewHelper.hasBind(this._node)) {
            ViewHelper.setBind(this._vidx, this._node, this._text.getText().toString());
        }
    }

    @Override // com.hyll.ViewCreator.IViewCreator
    public boolean updateField(TreeNode treeNode) {
        return (this._text == null || treeNode == null) ? false : true;
    }

    @Override // com.hyll.ViewCreator.IViewCreator
    public String getLabel() {
        return this._node.get("field");
    }
}
