package com.hyll.Controller;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.RelativeLayout;
import com.baidu.speech.asr.SpeechConstant;
import com.hyll.Activity.MainActivity;
import com.hyll.Cmd.ActionMngInput;
import com.hyll.Utils.DensityUtil;
import com.hyll.Utils.TreeNode;
import com.hyll.Utils.UtilsApp;
import com.hyll.Utils.UtilsField;
import com.hyll.View.MyRelativeLayout;
import com.hyll.ViewCreator.ViewHelper;
import com.hyll.cyhy2.R;
import com.hyll.export.UtilsDialog;

/* loaded from: classes2.dex */
public class PushController extends ConfigController {
    protected void checkView() {
    }

    @Override // com.hyll.Controller.ConfigController
    protected void findView() {
    }

    protected void release() {
    }

    protected void showView() {
    }

    @Override // com.hyll.Controller.ConfigController
    public void viewDidLoad() {
    }

    public PushController(Context context) {
        super(context);
        this._context = context;
    }

    @Override // com.hyll.Controller.ConfigController
    public String getName() {
        return getClass().getSimpleName();
    }

    public void createView(TreeNode treeNode, int i) {
        boolean z;
        treeNode.get("info");
        String str = treeNode.get("widget");
        TreeNode treeNodeNode = UtilsApp.gsAppCfg().node(str);
        UtilsApp.loadFileWidget(treeNodeNode, str);
        if (!treeNodeNode.has(str)) {
            this._vcfg = UtilsApp.gsAppCfg().node(str);
        } else {
            this._vcfg = treeNodeNode.node(str);
        }
        UtilsField.config().set("shownext", "");
        View viewInflate = LayoutInflater.from(ConfigActivity.topActivity()).inflate(R.layout.dialog_empty, (ViewGroup) null);
        this._root = (RelativeLayout) viewInflate.findViewById(R.id.dialog_view);
        RelativeLayout relativeLayout = (RelativeLayout) viewInflate.findViewById(R.id.context_layout);
        if (this._vid == -1 || treeNode.get("newvid").equals("1")) {
            this._vid = ViewHelper.initVid();
            z = true;
        } else {
            z = false;
        }
        MyRelativeLayout myRelativeLayout = new MyRelativeLayout(MainActivity.topActivity());
        ViewHelper.createView(treeNodeNode, myRelativeLayout, this._vcfg, this._vid);
        relativeLayout.addView(myRelativeLayout);
        if (!treeNode.get("session_trans").isEmpty()) {
            TreeNode treeNodeNode2 = UtilsApp.gsTrans.node(treeNode.get("session_trans"));
            if (treeNodeNode2.size() > 0) {
                ViewHelper.updateField(this._vid, treeNodeNode2);
            }
        } else {
            TreeNode treeNodeCurdev = UtilsField.curdev();
            if (treeNodeCurdev != null) {
                ViewHelper.updateField(this._vid, treeNodeCurdev);
            }
        }
        this._root.setGravity(17);
        this._root.setClickable(true);
        if (treeNode.get("cancelable").equals("1")) {
            this._root.setOnClickListener(new View.OnClickListener() { // from class: com.hyll.Controller.PushController.1
                @Override // android.view.View.OnClickListener
                public void onClick(View view) {
                    ActionMngInput.closeWnd();
                }
            });
        }
        if (!this._vcfg.get("background.image").isEmpty()) {
            this._root.setBackgroundColor(DensityUtil.getArgb(this._vcfg.get("background.image")));
        } else if (!treeNode.get("background").isEmpty()) {
            this._root.setBackgroundColor(DensityUtil.getArgb(treeNode.get("background")));
        } else {
            this._root.setBackgroundColor(DensityUtil.getArgb("80000000"));
        }
        this._root.setTag(Integer.valueOf(this._vid));
        if (z) {
            ViewHelper.viewDidAppear(this._vid);
        }
        UtilsDialog.hideWaiting();
        String str2 = treeNode.get("animation");
        str2.hashCode();
        if (str2.equals("popup")) {
            this._root.setAnimation(ConfigActivity.getPopUpAnimation());
        }
    }

    @Override // com.hyll.Controller.ConfigController
    public void viewDidAppear() {
        ((ViewGroup) MainActivity.topActivity().getWindow().getDecorView().findViewById(android.R.id.content)).addView(this._root);
        UtilsField.regUpdate(this);
    }

    @Override // com.hyll.Controller.ConfigController
    public void viewDidDisappear() {
        ((ViewGroup) MainActivity.topActivity().getWindow().getDecorView().findViewById(android.R.id.content)).removeView(this._root);
        UtilsField.unregUpdate(this);
    }

    @Override // com.hyll.Controller.ConfigController
    public void refreshData(int i, TreeNode treeNode) {
        if (!this._vcfg.get("bind").equals(SpeechConstant.DEV) || UtilsField.curdev() == null || this._title == null) {
            return;
        }
        ConfigActivity.topActivity().runOnUiThread(new Runnable() { // from class: com.hyll.Controller.PushController.2
            @Override // java.lang.Runnable
            public void run() {
                ViewHelper.updateField(PushController.this._vid, UtilsField.curdev());
            }
        });
    }
}
