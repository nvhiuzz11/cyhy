package com.hyll.ViewCreator;

import android.graphics.Rect;
import android.view.View;
import android.widget.ImageView;
import android.widget.RelativeLayout;
import android.widget.TextView;
import androidx.collection.ArrayMap;
import com.hyll.Formatter.FormatterHelper;
import com.hyll.Utils.Lang;
import com.hyll.Utils.TreeNode;
import com.hyll.View.LImageView;
import com.hyll.View.MyRelativeLayout;
import java.util.Iterator;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;

/* loaded from: classes2.dex */
public class CreatorAbsCheckMult extends IViewCreator {
    public ImageView _arrow;
    LImageView _img;
    TextView _label;
    RelativeLayout _layout;
    TreeNode _rows;
    TreeNode ptree;
    Map<String, LImageView> _list = new ArrayMap();
    Set<String> _vals = new TreeSet();

    @Override // com.hyll.ViewCreator.IViewCreator
    public void changeLang(TreeNode treeNode) {
    }

    @Override // com.hyll.ViewCreator.IViewCreator
    public String getLabel() {
        return null;
    }

    @Override // com.hyll.ViewCreator.IViewCreator
    public boolean verify() {
        return false;
    }

    @Override // com.hyll.ViewCreator.IViewCreator
    public int create(int i, MyRelativeLayout myRelativeLayout, TreeNode treeNode, Rect rect, float f) {
        this._vidx = i;
        this._trans = myRelativeLayout.trans();
        this._node = treeNode;
        this._parent = myRelativeLayout;
        this._prect = new Rect(rect);
        this._layout = new RelativeLayout(myRelativeLayout.getContext());
        this._label = new TextView(myRelativeLayout.getContext());
        initSizeFlat();
        this._label.setText(Lang.get(treeNode, "label"));
        setListLabelLayoutParams(this._layout, this._label, rect, 1.0f);
        styleListBackground(this._layout, rect);
        styleLabel(this._label);
        TreeNode treeNodeNode = this._node.node("rows");
        this._rows = treeNodeNode;
        int i2 = -1;
        Iterator<String> it = treeNodeNode.enumerator(-1).iterator();
        int i3 = this._node.getInt("cell");
        int i4 = (int) (this._node.getInt("iw") * this._parent._sx);
        int i5 = (int) (this._node.getInt("ih") * this._parent._sx);
        int i6 = 0;
        if (i3 <= 0) {
            i3 = 1;
        }
        int i7 = (int) ((this.iw - (i4 * i3)) / (i3 + 1));
        int i8 = (int) (this._node.getInt("vspace") * this._parent._sx);
        float f2 = i4 + i7;
        int i9 = i8 + i5;
        while (it.hasNext()) {
            String next = it.next();
            LImageView lImageView = new LImageView(myRelativeLayout.getContext());
            this._img = lImageView;
            this._list.put(next, lImageView);
            TreeNode treeNodeNode2 = this._rows.node(next);
            RelativeLayout.LayoutParams layoutParams = new RelativeLayout.LayoutParams(i2, i2);
            layoutParams.leftMargin = (int) (this.il + i7 + ((i6 % i3) * f2));
            layoutParams.topMargin = (int) (this.ih + i8 + ((i6 / i3) * i9));
            layoutParams.width = i4;
            layoutParams.height = i5;
            this._img.setLayoutParams(layoutParams);
            this._img.setClickable(true);
            this._img.setOnClickListener(new MyOnClickListener(this._img, next, treeNodeNode2));
            this._img.setImage(treeNodeNode2.get("image.normal"));
            this._layout.addView(this._img);
            i6++;
            it = it;
            i2 = -1;
        }
        RelativeLayout.LayoutParams layoutParams2 = new RelativeLayout.LayoutParams(-1, -1);
        layoutParams2.leftMargin = rect.left;
        layoutParams2.topMargin = rect.top;
        layoutParams2.width = rect.width();
        layoutParams2.height = (int) (this.ih + i9 + (((i6 - 1) / i3) * i9) + i8);
        myRelativeLayout.addView(this._layout, layoutParams2);
        return layoutParams2.height;
    }

    class MyOnClickListener implements View.OnClickListener {
        LImageView _img;
        String _val;
        TreeNode row;

        public MyOnClickListener(LImageView lImageView, String str, TreeNode treeNode) {
            this.row = treeNode;
            this._val = str;
            this._img = lImageView;
        }

        @Override // android.view.View.OnClickListener
        public void onClick(View view) {
            if (this._img._simg.equals(this.row.get("image.normal"))) {
                this._img.setImage(this.row.get("image.selected"));
                CreatorAbsCheckMult.this._vals.add(this._val);
            } else {
                this._img.setImage(this.row.get("image.normal"));
                CreatorAbsCheckMult.this._vals.remove(this._val);
            }
        }
    }

    @Override // com.hyll.ViewCreator.IViewCreator
    public boolean setField(TreeNode treeNode) {
        String str = this._node.get("field");
        if (treeNode != null && !str.isEmpty() && this._img != null) {
            Iterator<String> it = this._vals.iterator();
            String str2 = "";
            while (it.hasNext()) {
                if (str2.isEmpty()) {
                    str2 = str2 + it.next();
                } else {
                    str2 = str2 + "," + it.next();
                }
            }
            treeNode.set(this._node.get("field"), str2);
        }
        return true;
    }

    @Override // com.hyll.ViewCreator.IViewCreator
    public boolean updateField(TreeNode treeNode) {
        String bind;
        String str = this._node.get("field");
        if (treeNode != null && !str.isEmpty() && this._img != null) {
            if (ViewHelper.hasBind(this._node)) {
                bind = ViewHelper.getBind(this._node);
            } else {
                bind = FormatterHelper.get(this._node, treeNode);
            }
            String[] strArrSplit = bind.split(",");
            for (String str2 : this._list.keySet()) {
                if (this._list.get(str2) != null) {
                    this._list.get(str2).setImage(this._rows.node(str2).get("image.normal"));
                }
            }
            for (int i = 0; i < strArrSplit.length; i++) {
                String str3 = strArrSplit[i];
                if (this._list.get(str3) != null) {
                    this._vals.add(strArrSplit[i]);
                    this._list.get(str3).setImage(this._rows.node(str3).get("image.selected"));
                }
            }
        }
        return true;
    }
}
