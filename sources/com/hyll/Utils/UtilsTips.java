package com.hyll.Utils;

import android.app.Activity;
import android.app.Dialog;
import android.os.Handler;
import android.os.Looper;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;
import com.hyll.Activity.MainActivity;
import com.hyll.Controller.ConfigActivity;
import com.hyll.ViewCreator.IViewCreator;
import com.hyll.cyhy2.R;
import java.util.Timer;

/* loaded from: classes2.dex */
public class UtilsTips {
    static Handler _hp = new Handler(Looper.getMainLooper());
    static Handler _hp2 = new Handler(Looper.getMainLooper());
    private static ImageView _img;
    private static RelativeLayout _root;
    private static Timer _timer;
    private static TextView _tiptext;
    private static TextView _tiptitle;
    private static View _v;
    private static long currentTime;
    private static Dialog dlg;
    Activity _act;

    public UtilsTips(Activity activity) {
        this._act = activity;
    }

    public static void hideTips() {
        if (Utils.isInMainThread()) {
            hideTips2();
        } else {
            _hp2.post(new Runnable() { // from class: com.hyll.Utils.UtilsTips.1
                @Override // java.lang.Runnable
                public void run() {
                    UtilsTips.hideTips2();
                }
            });
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void hideTips2() {
        Dialog dialog = dlg;
        if (dialog != null) {
            try {
                dialog.hide();
                dlg = null;
            } catch (Exception unused) {
            }
        }
    }

    public static void showTips(String str) {
        if (Lang.has(str)) {
            TreeNode treeNodeNode = Lang.node(str);
            String str2 = treeNodeNode.get("image");
            if (str2.isEmpty()) {
                str2 = "images/cmd_suc.png";
            }
            showTips(treeNodeNode.get("title"), treeNodeNode.get("message"), str2);
            return;
        }
        showTips("", str, "images/cmd_info.png");
    }

    public static void showTips(final String str, final String str2, final String str3) {
        if (ConfigActivity.topActivity() == null) {
            return;
        }
        synchronized (_hp2) {
            if (Utils.isInMainThread()) {
                try {
                    try {
                        Dialog dialog = dlg;
                        if (dialog != null) {
                            dialog.dismiss();
                            dlg = null;
                        }
                        createLoadingDialog(str, str2, str3);
                    } catch (RuntimeException e) {
                        e.printStackTrace();
                    }
                } catch (Exception e2) {
                    try {
                        e2.printStackTrace();
                    } catch (Exception e3) {
                        e3.printStackTrace();
                    }
                }
            } else {
                ConfigActivity.topActivity().runOnUiThread(new Runnable() { // from class: com.hyll.Utils.UtilsTips.2
                    @Override // java.lang.Runnable
                    public void run() {
                        try {
                            try {
                                if (UtilsTips.dlg != null) {
                                    UtilsTips.dlg.dismiss();
                                    Dialog unused = UtilsTips.dlg = null;
                                }
                                UtilsTips.createLoadingDialog(str, str2, str3);
                            } catch (RuntimeException e4) {
                                e4.printStackTrace();
                            }
                        } catch (Exception e5) {
                            try {
                                e5.printStackTrace();
                            } catch (Exception e6) {
                                e6.printStackTrace();
                            }
                        }
                    }
                });
            }
        }
    }

    public static Dialog createLoadingDialog(String str, String str2, String str3) {
        View viewInflate = LayoutInflater.from(MainActivity.topActivity()).inflate(R.layout.dialog_tips, (ViewGroup) null);
        _v = viewInflate;
        _root = (RelativeLayout) viewInflate.findViewById(R.id.dialog_view);
        LinearLayout linearLayout = (LinearLayout) _v.findViewById(R.id.dialog_loading_view);
        LinearLayout linearLayout2 = (LinearLayout) _v.findViewById(R.id.dialog_loading);
        _img = (ImageView) _v.findViewById(R.id.img);
        _tiptext = (TextView) _v.findViewById(R.id.tipTextView);
        _tiptitle = (TextView) _v.findViewById(R.id.tipTitle);
        TreeNode treeNodeNode = UtilsApp.gsAppCfg.node("widget.root.dialog");
        if (treeNodeNode.has("style")) {
            linearLayout.setAlpha(1.0f);
            IViewCreator.styleBackground(treeNodeNode, linearLayout2);
            if (treeNodeNode.has("style.text.color")) {
                _tiptext.setTextColor(DensityUtil.getRgb(treeNodeNode.get("style.text.color")));
                _tiptitle.setTextColor(DensityUtil.getRgb(treeNodeNode.get("style.text.color")));
            }
        } else {
            linearLayout.setAlpha(0.7f);
        }
        if (str3.isEmpty()) {
            if (!treeNodeNode.get("icon.success").isEmpty()) {
                str3 = treeNodeNode.get("icon.success");
            }
            if (!str.isEmpty() && !str.equals(ErrorCode.SUCCESS) && str3.equals("images/icon_succ.png")) {
                str3 = "images/cmd_warn.png";
            }
        }
        _img.setImageDrawable(ImageLoader.getDrawable(ConfigActivity._mainAct, str3));
        _tiptext.setText(str2);
        if (UtilsApp.gsAppCfg().get("application.system.tips").equals("white")) {
            _tiptext.setTextColor(DensityUtil.getRgb(UtilsApp.gsAppCfg().get("widget.root.tips.text.color")));
            _tiptitle.setTextColor(DensityUtil.getRgb(UtilsApp.gsAppCfg().get("widget.root.tips.text.color")));
            linearLayout2.setAlpha(1.0f);
            linearLayout2.setBackground(DensityUtil.getLayer(UtilsApp.gsAppCfg().node("widget.root.tips.layer")));
        }
        _tiptitle.setVisibility(8);
        _img.setVisibility(0);
        LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams((LinearLayout.LayoutParams) linearLayout2.getLayoutParams());
        int i = (int) (MainActivity._width * 0.2f);
        layoutParams.leftMargin = i;
        layoutParams.rightMargin = i;
        linearLayout2.setLayoutParams(layoutParams);
        final Dialog dialog = new Dialog(MainActivity.topActivity(), R.style.MyDialogStyle);
        dialog.setCancelable(false);
        dialog.setCanceledOnTouchOutside(false);
        dialog.setContentView(_root, new RelativeLayout.LayoutParams(-1, -1));
        Window window = dialog.getWindow();
        WindowManager.LayoutParams attributes = window.getAttributes();
        attributes.width = -1;
        attributes.height = -2;
        window.setGravity(17);
        window.setAttributes(attributes);
        window.setWindowAnimations(R.style.PopWindowAnimStyle);
        Dialog dialog2 = dlg;
        if (dialog2 != null) {
            dialog2.dismiss();
            dlg = null;
        }
        dlg = dialog;
        _hp.post(new Runnable() { // from class: com.hyll.Utils.UtilsTips.3
            @Override // java.lang.Runnable
            public void run() {
                try {
                    dialog.show();
                    UtilsTips._hp.postDelayed(new Runnable() { // from class: com.hyll.Utils.UtilsTips.3.1
                        @Override // java.lang.Runnable
                        public void run() {
                            try {
                                dialog.dismiss();
                            } catch (WindowManager.BadTokenException | Exception unused) {
                            }
                        }
                    }, 2000L);
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        });
        return dialog;
    }
}
