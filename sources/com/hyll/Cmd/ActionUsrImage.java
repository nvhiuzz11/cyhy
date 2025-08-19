package com.hyll.Cmd;

import android.content.Intent;
import android.net.Uri;
import android.os.Build;
import android.os.Environment;
import android.os.Handler;
import android.provider.MediaStore;
import android.util.Log;
import androidx.core.content.FileProvider;
import com.hyll.Activity.MainActivity;
import com.hyll.Controller.ConfigActivity;
import com.hyll.Controller.UnLockController;
import com.hyll.Utils.MyApplication;
import com.hyll.Utils.TreeNode;
import com.hyll.Utils.Utils;
import com.hyll.Utils.UtilsApp;
import com.hyll.Utils.UtilsField;
import com.hyll.View.ActionSheetDialog;
import com.hyll.ViewCreator.ViewHelper;
import com.hyll.export.UtilsDialog;
import evan.wang.util.FileUtil;
import java.io.File;

/* loaded from: classes2.dex */
public class ActionUsrImage implements IAction {
    protected TreeNode _cfg;
    protected int _slot;

    @Override // com.hyll.Cmd.IAction
    public void finish(TreeNode treeNode, TreeNode treeNode2) {
    }

    @Override // com.hyll.Cmd.IAction
    public String type() {
        return "fldcmp";
    }

    @Override // com.hyll.Cmd.IAction
    public int execute(TreeNode treeNode, TreeNode treeNode2, TreeNode treeNode3, int i, int i2) {
        TreeNode treeNodeNode = UtilsApp.gsAppCfg().node("widget.clipimage." + treeNode2.get(UnLockController.MODE));
        if (treeNodeNode.getInt("width") > 0 && treeNodeNode.getInt("height") > 0) {
            UtilsApp.gsSwap().set("clip.width", treeNodeNode.get("width"));
            UtilsApp.gsSwap().set("clip.height", treeNodeNode.get("height"));
            UtilsApp.gsSwap().set("clip.name", treeNodeNode.get("name"));
        }
        uploadHeadImage(treeNode, treeNode2, treeNode3, i, i2);
        CmdHelper.sendMessage(this._slot, 0, null, true);
        return 0;
    }

    private void uploadHeadImage(TreeNode treeNode, TreeNode treeNode2, final TreeNode treeNode3, int i, final int i2) {
        ActionSheetDialog canceledOnTouchOutside = new ActionSheetDialog(ConfigActivity.topActivity()).builder().setCancelable(true).setCanceledOnTouchOutside(true);
        canceledOnTouchOutside.addSheetItem("拍照", null, new ActionSheetDialog.OnSheetItemClickListener() { // from class: com.hyll.Cmd.ActionUsrImage.1
            @Override // com.hyll.View.ActionSheetDialog.OnSheetItemClickListener
            public void onClick(int i3) {
                if (Utils.canCamera(true)) {
                    ActionUsrImage.this.gotoCamera();
                }
            }
        });
        canceledOnTouchOutside.addSheetItem("从相册选择", null, new ActionSheetDialog.OnSheetItemClickListener() { // from class: com.hyll.Cmd.ActionUsrImage.2
            @Override // com.hyll.View.ActionSheetDialog.OnSheetItemClickListener
            public void onClick(int i3) {
                if (!Utils.canWrite()) {
                    Utils.requestWrite();
                }
                ActionUsrImage.this.gotoPhoto();
            }
        });
        canceledOnTouchOutside.addSheetItem("删除", null, new ActionSheetDialog.OnSheetItemClickListener() { // from class: com.hyll.Cmd.ActionUsrImage.3
            @Override // com.hyll.View.ActionSheetDialog.OnSheetItemClickListener
            public void onClick(int i3) {
                File file = new File(MainActivity._mainAct.getFilesDir(), "/" + UtilsApp.gsSwap().get("clip.name") + ".png");
                try {
                    if (file.exists()) {
                        file.delete();
                        MainActivity.setLocalImg();
                    }
                    UtilsDialog.showAlert("lang.common.alert.operator_success", (Handler) null);
                    UtilsField.curdev();
                    ViewHelper.updateField(i2, treeNode3);
                } catch (Exception unused) {
                }
            }
        });
        canceledOnTouchOutside.show();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void gotoPhoto() {
        Log.d("evan", "*****************打开图库********************");
        ConfigActivity._mainAct.startActivityForResult(Intent.createChooser(new Intent("android.intent.action.PICK", MediaStore.Images.Media.EXTERNAL_CONTENT_URI), "请选择图片"), ConfigActivity.REQUEST_IMG_PICK);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void gotoCamera() {
        Log.d("evan", "*****************打开相机********************");
        ConfigActivity._avatarPath = new File(FileUtil.checkDirPath(Environment.getExternalStorageDirectory().getPath() + "/image/"), System.currentTimeMillis() + ".jpg");
        Intent intent = new Intent("android.media.action.IMAGE_CAPTURE");
        if (Build.VERSION.SDK_INT >= 24) {
            intent.setFlags(2);
            intent.putExtra("output", FileProvider.getUriForFile(ConfigActivity._mainAct, MyApplication.getInstance().getPackageName() + ".fileProvider", ConfigActivity._avatarPath));
        } else {
            intent.putExtra("output", Uri.fromFile(ConfigActivity._avatarPath));
        }
        try {
            ConfigActivity._mainAct.startActivityForResult(intent, 300);
        } catch (SecurityException unused) {
            Utils.canCamera(true);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
