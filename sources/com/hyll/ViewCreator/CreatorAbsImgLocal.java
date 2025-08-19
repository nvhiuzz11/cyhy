package com.hyll.ViewCreator;

import android.graphics.Rect;
import android.util.Log;
import android.view.View;
import android.widget.RelativeLayout;
import com.hyll.Cmd.CmdHelper;
import com.hyll.Formatter.FormatterHelper;
import com.hyll.Utils.TreeNode;
import com.hyll.View.LImageView;
import com.hyll.View.MyRelativeLayout;

/* loaded from: classes2.dex */
public class CreatorAbsImgLocal extends IViewCreator {
    TreeNode _act;
    String _fld;
    int _idx;
    int _input;
    String _sbg;
    String _simg;
    LImageView _view;

    @Override // com.hyll.ViewCreator.IViewCreator
    public String getLabel() {
        return null;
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
        this._view.setLayoutParams(layoutParams);
    }

    @Override // com.hyll.ViewCreator.IViewCreator
    public int create(int i, MyRelativeLayout myRelativeLayout, TreeNode treeNode, Rect rect, float f) {
        super.create(i, myRelativeLayout, treeNode, rect, f);
        LImageView lImageView = new LImageView(myRelativeLayout.getContext());
        this._view = lImageView;
        this._gv = lImageView;
        this._view._node = treeNode;
        this._prect = new Rect(rect);
        this._node = treeNode;
        this._parent = myRelativeLayout;
        initSize();
        this._idx = i;
        this._act = this._node.node("actions");
        this._delay = this._node.getInt("delay");
        RelativeLayout.LayoutParams layoutParams = new RelativeLayout.LayoutParams(-1, -1);
        layoutParams.leftMargin = (int) this.il;
        layoutParams.topMargin = (int) this.it;
        layoutParams.width = (int) this.iw;
        layoutParams.height = (int) this.ih;
        String str = treeNode.get("visibile.default");
        this._simg = str;
        if (!str.equals("1")) {
            this._view.setVisibility(8);
        }
        this._sbg = treeNode.get("image.flush");
        String str2 = treeNode.get("image.default");
        this._simg = str2;
        if (!str2.isEmpty()) {
            this._view.setImage(this._simg);
        } else if (this._node.has("field")) {
            this._fld = this._node.get("field");
        }
        if (this._node.has("style.alhpa")) {
            this._view.setAlpha(this._node.getFloat("style.alpha"));
        }
        if (this._node.getFloat("alpha") >= 0.1d) {
            this._view.setAlpha(this._node.getFloat("alpha"));
        }
        if (this._node.get("longclick").equals("1") || this._node.getInt("tkeep") > 2) {
            this._view.setLongClickable(true);
            this._view.setOnLongClickListener(new View.OnLongClickListener() { // from class: com.hyll.ViewCreator.CreatorAbsImgLocal.1
                @Override // android.view.View.OnLongClickListener
                public boolean onLongClick(View view) {
                    CmdHelper.viewAction(CreatorAbsImgLocal.this._idx, CreatorAbsImgLocal.this._widget, CreatorAbsImgLocal.this._node, null, CreatorAbsImgLocal.this._trans);
                    return false;
                }
            });
        }
        if (this._node.get("click").equals("1") || this._node.get("clickable").equals("1")) {
            this._view.setOnClickListener(new View.OnClickListener() { // from class: com.hyll.ViewCreator.CreatorAbsImgLocal.2
                @Override // android.view.View.OnClickListener
                public void onClick(View view) {
                    CmdHelper.viewAction(CreatorAbsImgLocal.this._idx, CreatorAbsImgLocal.this._widget, CreatorAbsImgLocal.this._node, null, CreatorAbsImgLocal.this._trans + CreatorAbsImgLocal.this._node.get("trans_subfix"));
                }
            });
        }
        myRelativeLayout.addView(this._view, layoutParams);
        if (treeNode.get("hasspace").equals("1")) {
            return (int) this.ih;
        }
        return 0;
    }

    @Override // com.hyll.ViewCreator.IViewCreator
    public boolean setField(TreeNode treeNode) {
        String str = this._node.get("field");
        String str2 = FormatterHelper.get(this._node, treeNode);
        if (str2.isEmpty() || str.isEmpty()) {
            return true;
        }
        treeNode.set(str, str2);
        Log.e(str, str2);
        return true;
    }

    @Override // com.hyll.ViewCreator.IViewCreator
    public boolean updateField(TreeNode treeNode) {
        boolean z;
        String str;
        TreeNode treeNodeNode = this._node.node("visibile");
        String str2 = this._node.get("field");
        if (treeNode == null) {
            return false;
        }
        if (str2.isEmpty()) {
            z = false;
        } else {
            String str3 = FormatterHelper.get(this._node, treeNode);
            String str4 = this._node.get("field1");
            int i = 1;
            while (!treeNode.get(str4).isEmpty()) {
                str3 = str3 + treeNode.get(str4);
                i++;
                str4 = this._node.get("field" + i);
                if (str4.isEmpty()) {
                    break;
                }
            }
            if (str3.isEmpty()) {
                str3 = !treeNodeNode.get("empty").isEmpty() ? "empty" : "default";
            }
            String str5 = treeNodeNode.get(str3);
            if (str5.isEmpty()) {
                str5 = treeNodeNode.get("default");
            }
            if (str5.equals("1") || str5.equalsIgnoreCase("true")) {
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
        String str6 = this._node.get("field");
        String str7 = "";
        int i2 = 0;
        do {
            if (i2 == 0) {
                str = FormatterHelper.get(this._node, treeNode);
            } else {
                str = str7 + treeNode.get(str6);
            }
            str7 = str;
            i2++;
            str6 = this._node.get("field" + i2);
        } while (!treeNode.get(str6).isEmpty());
        if (str7.isEmpty()) {
            str7 = "default";
        }
        String str8 = treeNodeNode2.get(str7);
        if (str8.isEmpty()) {
            str8 = treeNodeNode2.get("default");
        }
        if (!str8.isEmpty()) {
            this._simg = str8;
            this._view.setImage(str8);
            str8.equals(this._simg);
        } else {
            this._view.setBackgroundResource(0);
        }
        return true;
    }
}
