package com.hyll.Cmd;

import android.os.Handler;
import com.hyll.Controller.ConfigActivity;
import com.hyll.Utils.Lang;
import com.hyll.Utils.TreeNode;
import com.hyll.Utils.UtilsField;
import com.hyll.View.ActionSheetDialog;
import com.hyll.export.UtilsDialog;
import com.tencent.connect.common.Constants;
import java.util.Iterator;

/* loaded from: classes2.dex */
public class ActionSheet implements IAction {
    protected TreeNode _cfg;
    protected TreeNode _map = new TreeNode();
    protected int _slot;
    protected int _vid;
    TreeNode _widget;

    @Override // com.hyll.Cmd.IAction
    public void finish(TreeNode treeNode, TreeNode treeNode2) {
    }

    @Override // com.hyll.Cmd.IAction
    public String type() {
        return "fldcmp";
    }

    @Override // com.hyll.Cmd.IAction
    public int execute(TreeNode treeNode, TreeNode treeNode2, TreeNode treeNode3, int i, int i2) {
        ActionSheetDialog.SheetItemColor sheetItemColor;
        this._slot = i;
        this._cfg = treeNode2;
        this._vid = i2;
        this._map.copy(treeNode3);
        this._widget = treeNode;
        TreeNode treeNodeCurdev = UtilsField.curdev();
        long jCurrentTimeMillis = System.currentTimeMillis() / 1000;
        TreeNode treeNodeNode = treeNode2.node("option");
        Iterator<String> it = treeNodeNode.enumerator(-14).iterator();
        ActionSheetDialog canceledOnTouchOutside = new ActionSheetDialog(ConfigActivity.topActivity()).builder().setCancelable(true).setCanceledOnTouchOutside(true);
        if (!this._cfg.get("title").isEmpty()) {
            canceledOnTouchOutside.setTitle(Lang.get(this._cfg, "label"));
        }
        int i3 = 0;
        TreeNode treeNodeNode2 = null;
        while (it.hasNext()) {
            treeNodeNode2 = treeNodeNode.node(it.next());
            long j = treeNodeNode2.getLong("expire_beyond");
            if (treeNodeCurdev == null || treeNodeCurdev.getLong("expire_date") <= 0 || treeNodeCurdev.getLong("expire_date") - jCurrentTimeMillis >= j) {
                if (treeNodeNode2.get(Constants.PARAM_PLATFORM).isEmpty() || treeNodeNode2.get(Constants.PARAM_PLATFORM).contains("ads")) {
                    if (treeNodeNode2.get("color").equals("red")) {
                        sheetItemColor = ActionSheetDialog.SheetItemColor.Red;
                    } else {
                        sheetItemColor = ActionSheetDialog.SheetItemColor.Blue;
                    }
                    canceledOnTouchOutside.addSheetItem(Lang.get(treeNodeNode2, "label"), sheetItemColor, new MySheetItemClickListener(treeNodeNode2));
                    i3++;
                }
            }
        }
        if (i3 == 1) {
            CmdHelper.viewAction(this._vid, this._widget, treeNodeNode2, null, this._cfg.get("session_trans"));
        } else if (i3 > 1) {
            canceledOnTouchOutside.show();
        } else {
            UtilsDialog.showAlert("lang.common.alert.not_open", (Handler) null);
        }
        return 0;
    }

    class MySheetItemClickListener implements ActionSheetDialog.OnSheetItemClickListener {
        TreeNode item;

        MySheetItemClickListener(TreeNode treeNode) {
            this.item = treeNode;
        }

        @Override // com.hyll.View.ActionSheetDialog.OnSheetItemClickListener
        public void onClick(int i) {
            CmdHelper.viewAction(ActionSheet.this._vid, ActionSheet.this._widget, this.item, null, ActionSheet.this._cfg.get("session_trans"));
        }
    }
}
