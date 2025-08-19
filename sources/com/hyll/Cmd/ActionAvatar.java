package com.hyll.Cmd;

import android.content.Intent;
import android.net.Uri;
import android.os.Build;
import android.os.Environment;
import android.provider.MediaStore;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.PopupWindow;
import android.widget.TextView;
import androidx.core.content.FileProvider;
import com.hyll.Controller.ConfigActivity;
import com.hyll.Controller.UnLockController;
import com.hyll.Utils.Lang;
import com.hyll.Utils.MyApplication;
import com.hyll.Utils.TreeNode;
import com.hyll.Utils.Utils;
import com.hyll.cyhy2.R;
import evan.wang.util.FileUtil;
import java.io.File;

/* loaded from: classes2.dex */
public class ActionAvatar implements IAction {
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
        treeNode2.get(UnLockController.MODE);
        uploadHeadImage();
        CmdHelper.sendMessage(this._slot, 0, null, true);
        return 0;
    }

    private void uploadHeadImage() {
        ConfigActivity configActivity = ConfigActivity.topActivity();
        View viewInflate = LayoutInflater.from(configActivity).inflate(R.layout.layout_popupwindow, (ViewGroup) null);
        TextView textView = (TextView) viewInflate.findViewById(R.id.btn_camera);
        TextView textView2 = (TextView) viewInflate.findViewById(R.id.btn_photo);
        TextView textView3 = (TextView) viewInflate.findViewById(R.id.btn_cancel);
        final PopupWindow popupWindow = new PopupWindow(viewInflate, -1, -2);
        popupWindow.setBackgroundDrawable(configActivity.getResources().getDrawable(android.R.color.transparent));
        popupWindow.setOutsideTouchable(true);
        popupWindow.showAtLocation(configActivity.getWindow().getDecorView(), 80, 0, 0);
        configActivity.getWindow().getAttributes();
        popupWindow.setOnDismissListener(new PopupWindow.OnDismissListener() { // from class: com.hyll.Cmd.ActionAvatar.1
            @Override // android.widget.PopupWindow.OnDismissListener
            public void onDismiss() {
            }
        });
        textView.setText(Lang.get("lang.common.camera.capture"));
        textView2.setText(Lang.get("lang.common.camera.photo"));
        textView3.setText(Lang.get("lang.common.keys.cancel"));
        textView.setOnClickListener(new View.OnClickListener() { // from class: com.hyll.Cmd.ActionAvatar.2
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                if (Utils.canCamera(true)) {
                    ActionAvatar.this.gotoCamera();
                }
                popupWindow.dismiss();
            }
        });
        textView2.setOnClickListener(new View.OnClickListener() { // from class: com.hyll.Cmd.ActionAvatar.3
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                ActionAvatar.this.gotoPhoto();
                popupWindow.dismiss();
            }
        });
        textView3.setOnClickListener(new View.OnClickListener() { // from class: com.hyll.Cmd.ActionAvatar.4
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                popupWindow.dismiss();
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void gotoPhoto() {
        Log.d("evan", "*****************打开图库********************");
        ConfigActivity._mainAct.startActivityForResult(Intent.createChooser(new Intent("android.intent.action.PICK", MediaStore.Images.Media.EXTERNAL_CONTENT_URI), "请选择图片"), ConfigActivity.REQUEST_PICK);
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
            ConfigActivity._mainAct.startActivityForResult(intent, 200);
        } catch (SecurityException unused) {
            Utils.canCamera(true);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
