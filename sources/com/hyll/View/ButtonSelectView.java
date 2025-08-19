package com.hyll.View;

import android.content.Context;
import android.graphics.Rect;
import android.util.AttributeSet;
import android.view.View;
import android.widget.RelativeLayout;
import com.alipay.sdk.m.p0.b;
import com.hyll.Utils.ImageLoader;
import com.hyll.Utils.TreeNode;
import com.tencent.open.SocialConstants;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.Map;

/* loaded from: classes2.dex */
public class ButtonSelectView extends RelativeLayout {
    TreeNode _cfg;
    int _close;
    MyRelativeLayout _cur;
    String _fld;
    TreeNode _items;
    private RelativeLayout _lastSel;
    Map<Integer, RelativeLayout> _lay;
    private TreeNode _lstImg;
    Map<Integer, TreeNode> _map;
    String _module_id;
    String _msg;
    TreeNode _node;
    TreeNode _pay;
    Rect _rect;
    String _trans;
    String _val;
    int _vid;
    ArrayList<MyRelativeLayout> _vrows;
    TreeNode _widget;
    private Context mContext;

    public void changeLang(TreeNode treeNode) {
    }

    public ButtonSelectView(Context context) {
        super(context);
        this._rect = new Rect();
        this._msg = "";
        this._module_id = "";
        this._pay = new TreeNode();
        this._vrows = new ArrayList<>();
        this._lastSel = null;
        this.mContext = context;
    }

    public ButtonSelectView(Context context, AttributeSet attributeSet) {
        super(context, attributeSet);
        this._rect = new Rect();
        this._msg = "";
        this._module_id = "";
        this._pay = new TreeNode();
        this._vrows = new ArrayList<>();
        this._lastSel = null;
        this.mContext = context;
    }

    public boolean setField(TreeNode treeNode) {
        if (!this._msg.isEmpty()) {
            treeNode.set("alert_msg", this._msg);
        }
        if (!this._module_id.isEmpty()) {
            return true;
        }
        treeNode.set("module_id", this._module_id);
        return true;
    }

    public String getValue() {
        MyRelativeLayout myRelativeLayout;
        String str = this._val;
        if ((str == null || str.isEmpty()) && (myRelativeLayout = this._cur) != null && myRelativeLayout._node != null) {
            if (this._fld.equals("_fld")) {
                this._val = this._cur._node.get("uuid");
            } else {
                this._val = this._cur._node.get(b.d);
            }
        }
        return this._val;
    }

    public String getMsg() {
        return this._msg;
    }

    /* JADX WARN: Removed duplicated region for block: B:19:0x0096 A[PHI: r8
      0x0096: PHI (r8v46 int) = (r8v43 int), (r8v44 int), (r8v47 int) binds: [B:29:0x00aa, B:24:0x00a1, B:17:0x0093] A[DONT_GENERATE, DONT_INLINE]] */
    /* JADX WARN: Removed duplicated region for block: B:35:0x00df  */
    /* JADX WARN: Removed duplicated region for block: B:36:0x00fc  */
    /* JADX WARN: Removed duplicated region for block: B:46:0x0137  */
    /* JADX WARN: Removed duplicated region for block: B:49:0x013c  */
    /* JADX WARN: Removed duplicated region for block: B:50:0x013e  */
    /* JADX WARN: Removed duplicated region for block: B:55:0x014d  */
    /* JADX WARN: Removed duplicated region for block: B:58:0x016d  */
    /* JADX WARN: Removed duplicated region for block: B:65:0x01be  */
    /* JADX WARN: Removed duplicated region for block: B:68:0x01d1  */
    /* JADX WARN: Removed duplicated region for block: B:72:0x01d9  */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct code enable 'Show inconsistent code' option in preferences
    */
    public int initView(com.hyll.Utils.TreeNode r27, com.hyll.View.MyRelativeLayout r28, com.hyll.Utils.TreeNode r29, android.graphics.Rect r30, int r31) {
        /*
            Method dump skipped, instructions count: 1309
            To view this dump change 'Code comments level' option to 'DEBUG'
        */
        throw new UnsupportedOperationException("Method not decompiled: com.hyll.View.ButtonSelectView.initView(com.hyll.Utils.TreeNode, com.hyll.View.MyRelativeLayout, com.hyll.Utils.TreeNode, android.graphics.Rect, int):int");
    }

    public void updateField(String str) {
        Iterator<MyRelativeLayout> it = this._vrows.iterator();
        while (it.hasNext()) {
            MyRelativeLayout next = it.next();
            if (next._node.get(b.d).equals(str) && next._cbclk != null) {
                next._cbclk.onClick(next);
            }
        }
    }

    class MyItemOnClickListener implements View.OnClickListener {
        int index;
        TreeNode node;

        MyItemOnClickListener(int i, TreeNode treeNode) {
            this.node = treeNode;
            this.index = i;
        }

        @Override // android.view.View.OnClickListener
        public void onClick(View view) {
            if (ButtonSelectView.this._cur != null) {
                ButtonSelectView.this._cur.setBackground(ImageLoader.getDrawable(ButtonSelectView.this.getContext(), ButtonSelectView.this._lstImg));
            }
            if (this.node.has(SocialConstants.PARAM_COMMENT)) {
                ButtonSelectView.this._val = this.node.get("uuid");
                ButtonSelectView.this._msg = this.node.get(SocialConstants.PARAM_COMMENT);
                ButtonSelectView.this._module_id = this.node.get("module_id");
            } else {
                if (ButtonSelectView.this._node.get("field").equals("uuid") && !ButtonSelectView.this._cfg.get("pay_" + this.index + "_value").isEmpty()) {
                    ButtonSelectView buttonSelectView = ButtonSelectView.this;
                    buttonSelectView._val = buttonSelectView._cfg.get("pay_" + this.index + "_value");
                } else {
                    ButtonSelectView.this._val = this.node.get(b.d);
                }
                if (ButtonSelectView.this._node.get("field").equals("uuid") && !ButtonSelectView.this._cfg.get("pay_" + this.index + "_msg").isEmpty()) {
                    ButtonSelectView buttonSelectView2 = ButtonSelectView.this;
                    buttonSelectView2._msg = buttonSelectView2._cfg.get("pay_" + this.index + "_msg");
                } else {
                    ButtonSelectView.this._msg = this.node.get("msg");
                }
            }
            ButtonSelectView.this._cur = (MyRelativeLayout) view;
            if (!this.node.get("background.normal").isEmpty()) {
                ButtonSelectView.this._lstImg = this.node.node("background.normal");
                ButtonSelectView.this._cur.setBackground(ImageLoader.getDrawable(ButtonSelectView.this.getContext(), this.node.get("background.selected")));
                return;
            }
            if (ButtonSelectView.this._node.has("background" + this.index + ".normal")) {
                ButtonSelectView buttonSelectView3 = ButtonSelectView.this;
                buttonSelectView3._lstImg = buttonSelectView3._node.node("background" + this.index + ".normal");
                ButtonSelectView.this._cur.setBackground(ImageLoader.getDrawable(ButtonSelectView.this.getContext(), ButtonSelectView.this._node.node("background" + this.index + ".selected")));
            } else {
                ButtonSelectView buttonSelectView4 = ButtonSelectView.this;
                buttonSelectView4._lstImg = buttonSelectView4._node.node("background.normal");
                ButtonSelectView.this._cur.setBackground(ImageLoader.getDrawable(ButtonSelectView.this.getContext(), ButtonSelectView.this._node.node("background.selected")));
            }
        }
    }
}
