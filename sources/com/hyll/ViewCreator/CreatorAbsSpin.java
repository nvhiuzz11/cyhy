package com.hyll.ViewCreator;

import android.graphics.Rect;
import android.view.View;
import android.widget.RelativeLayout;
import androidx.core.app.NotificationCompat;
import androidx.core.view.ViewCompat;
import com.bigkoo.pickerview.adapter.ArrayWheelAdapter;
import com.bigkoo.pickerview.lib.WheelView;
import com.hyll.Cmd.CmdHelper;
import com.hyll.Utils.TreeNode;
import com.hyll.Utils.UtilsApp;
import com.hyll.Utils.UtilsField;
import com.hyll.View.MyRelativeLayout;
import com.tencent.connect.common.Constants;
import java.util.ArrayList;

/* loaded from: classes2.dex */
public class CreatorAbsSpin extends IViewCreator {
    WheelView _view;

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
        this._view.setLayoutParams(layoutParams);
    }

    @Override // com.hyll.ViewCreator.IViewCreator
    public int create(int i, MyRelativeLayout myRelativeLayout, TreeNode treeNode, Rect rect, float f) {
        super.create(i, myRelativeLayout, treeNode, rect, f);
        this._vidx = i;
        WheelView wheelView = new WheelView(myRelativeLayout.getContext());
        this._view = wheelView;
        this._gv = wheelView;
        this._prect = new Rect(rect);
        this._node = treeNode;
        this._parent = myRelativeLayout;
        initSize();
        RelativeLayout.LayoutParams layoutParams = new RelativeLayout.LayoutParams(-1, -1);
        layoutParams.leftMargin = (int) this.il;
        layoutParams.topMargin = (int) this.it;
        layoutParams.width = (int) this.iw;
        layoutParams.height = (int) this.ih;
        ArrayList arrayList = new ArrayList();
        arrayList.add(Constants.VIA_REPORT_TYPE_SHARE_TO_QZONE);
        arrayList.add(Constants.VIA_REPORT_TYPE_DATALINE);
        this._view.setAdapter(new ArrayWheelAdapter(arrayList, arrayList.size()));
        this._view.setCurrentItem(0);
        this._view.setIsOptions(true);
        this._view.setTextColorOut(ViewCompat.MEASURED_STATE_MASK);
        this._view.setItemsVisible(5);
        this._hidden_field = treeNode.get("visibile.field");
        if (this._hidden_field.isEmpty()) {
            this._hidden_field = treeNode.get("field");
        }
        if (this._node.has("action")) {
            this._view.setOnClickListener(new View.OnClickListener() { // from class: com.hyll.ViewCreator.CreatorAbsSpin.1
                @Override // android.view.View.OnClickListener
                public void onClick(View view) {
                    CmdHelper.viewAction(CreatorAbsSpin.this._vidx, CreatorAbsSpin.this._widget, CreatorAbsSpin.this._node, null, CreatorAbsSpin.this._trans + CreatorAbsSpin.this._node.get("trans_subfix"));
                }
            });
        }
        changeLang(null);
        myRelativeLayout.addView(this._view, layoutParams);
        if (this._node.get(NotificationCompat.CATEGORY_SERVICE).equals("1") && UtilsApp.gsAppCfg().get("application.service.call").isEmpty() && UtilsField.runtime().get("service_call").isEmpty()) {
            this._view.setVisibility(8);
        }
        return 0;
    }

    @Override // com.hyll.ViewCreator.IViewCreator
    public boolean updateField(TreeNode treeNode) {
        TreeNode treeNodeNode = this._node.node("visibile");
        this._node.get("field");
        if (treeNode == null) {
            return true;
        }
        if (ViewHelper.checkRole(this._node)) {
            if (!this._node.has("field")) {
                if (this._view.getVisibility() == 8) {
                    this._view.setVisibility(0);
                }
                return true;
            }
            if (!this._hidden_field.isEmpty()) {
                if (this._hidden_field.equals("sysrun.lphone")) {
                    this._hidden_field = "sysrun.lphone";
                }
                String str = treeNode.get(this._hidden_field);
                if (str.isEmpty()) {
                    str = !treeNodeNode.get("empty").isEmpty() ? "empty" : "default";
                }
                String str2 = treeNodeNode.get(str);
                if (str2.isEmpty()) {
                    str2 = treeNodeNode.get("default");
                }
                if (str2.equals("1") || str2.equals("true")) {
                    if (this._view.getVisibility() == 8) {
                        this._view.setVisibility(0);
                    }
                } else {
                    if (this._view.getVisibility() == 0) {
                        this._view.setVisibility(8);
                    }
                    return true;
                }
            }
            return true;
        }
        if (this._view.getVisibility() == 0) {
            this._view.setVisibility(8);
        }
        return true;
    }
}
