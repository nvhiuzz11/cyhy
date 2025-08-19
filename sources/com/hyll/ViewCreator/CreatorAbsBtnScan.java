package com.hyll.ViewCreator;

import android.content.Intent;
import android.graphics.Rect;
import android.view.View;
import android.widget.Button;
import android.widget.RelativeLayout;
import androidx.core.app.NotificationCompat;
import androidx.exifinterface.media.ExifInterface;
import com.hyll.Cmd.CmdHelper;
import com.hyll.Controller.ConfigActivity;
import com.hyll.Utils.Distribute;
import com.hyll.Utils.FileUtils;
import com.hyll.Utils.Lang;
import com.hyll.Utils.TreeNode;
import com.hyll.Utils.Utils;
import com.hyll.Utils.UtilsApp;
import com.hyll.Utils.UtilsField;
import com.hyll.View.MyRelativeLayout;
import com.karics.library.zxing.android.CaptureActivity;

/* loaded from: classes2.dex */
public class CreatorAbsBtnScan extends IViewCreator {
    private static final int REQUEST_CODE_SCAN = 0;
    String _val;
    Button _view;

    @Override // com.hyll.ViewCreator.IViewCreator
    public String getLabel() {
        return null;
    }

    @Override // com.hyll.ViewCreator.IViewCreator
    public boolean verify() {
        return false;
    }

    @Override // com.hyll.ViewCreator.IViewCreator
    public void changeLang(TreeNode treeNode) {
        if (this._node.get("version").equals("1")) {
            this._view.setText(ExifInterface.GPS_MEASUREMENT_INTERRUPTED + Distribute.getAppVersion());
            return;
        }
        String str = Lang.get(this._node, "label");
        if (str.isEmpty()) {
            str = Lang.get(this._node, "text");
        }
        this._view.setText(Lang.get(this._node, "label_prefix") + str);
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
        Button button = new Button(myRelativeLayout.getContext());
        this._view = button;
        this._gv = button;
        this._prect = new Rect(rect);
        this._node = treeNode;
        this._parent = myRelativeLayout;
        initSize();
        RelativeLayout.LayoutParams layoutParams = new RelativeLayout.LayoutParams(-1, -1);
        layoutParams.leftMargin = (int) this.il;
        layoutParams.topMargin = (int) this.it;
        layoutParams.width = (int) this.iw;
        layoutParams.height = (int) this.ih;
        if (!treeNode.get("visibile.default").equals("1")) {
            this._view.setVisibility(8);
        }
        this._view.setPadding(5, 5, 5, 5);
        if (this._node.get("label").isEmpty()) {
            this._view.setText(this._node.get("text"));
        } else {
            this._view.setText(this._node.get("label"));
        }
        styleButton(this._view);
        this._hidden_field = treeNode.get("visibile.field");
        if (this._hidden_field.isEmpty()) {
            this._hidden_field = treeNode.get("field");
        }
        if (this._node.has("action")) {
            this._view.setOnClickListener(new View.OnClickListener() { // from class: com.hyll.ViewCreator.CreatorAbsBtnScan.1
                @Override // android.view.View.OnClickListener
                public void onClick(View view) {
                    if (Utils.canCamera(true)) {
                        Intent intent = new Intent(ConfigActivity.topActivity(), (Class<?>) CaptureActivity.class);
                        ConfigActivity.topActivity().setCallView(CreatorAbsBtnScan.this);
                        ConfigActivity.topActivity().startActivityForResult(intent, 0);
                    }
                }
            });
        }
        changeLang(null);
        myRelativeLayout.addView(this._view, layoutParams);
        if (!this._node.get(NotificationCompat.CATEGORY_SERVICE).equals("1") || !UtilsApp.gsAppCfg().get("application.service.call").isEmpty() || !UtilsField.runtime().get("service_call").isEmpty()) {
            return 0;
        }
        this._view.setVisibility(8);
        return 0;
    }

    @Override // com.hyll.ViewCreator.IViewCreator
    public void setField(String str) {
        IViewCreator creator;
        String str2 = this._node.get("field");
        if (str2.isEmpty()) {
            return;
        }
        TreeNode treeNodeGsSwap = UtilsApp.gsSwap();
        String strReplace = str.replace(FileUtils.FILE_EXTENSION_SEPARATOR, "_");
        treeNodeGsSwap.set(str2, strReplace);
        if (this._node.has("action")) {
            CmdHelper.viewAction(this._vidx, this._widget, this._node, null, this._trans);
        }
        if (this._node.get("bind_id").isEmpty() || (creator = ViewHelper.getCreator(this._vidx, this._node.get("bind_id"))) == null) {
            return;
        }
        TreeNode treeNodeNode = treeNodeGsSwap.node("temp");
        treeNodeNode.set(this._node.get("bind_id"), strReplace);
        creator.updateField(treeNodeNode);
    }

    @Override // com.hyll.ViewCreator.IViewCreator
    public boolean setField(TreeNode treeNode) {
        String str = this._node.get("field");
        if (str.isEmpty()) {
            return false;
        }
        if (str.startsWith("swap")) {
            return true;
        }
        treeNode.set(str, this._val);
        return true;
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
