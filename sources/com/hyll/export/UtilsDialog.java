package com.hyll.export;

import android.app.AlertDialog;
import android.app.Dialog;
import android.content.DialogInterface;
import android.os.Handler;
import android.os.Looper;
import android.os.Message;
import android.util.Log;
import android.view.KeyEvent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.RelativeLayout;
import android.widget.SeekBar;
import android.widget.TextView;
import com.hyll.Activity.MainActivity;
import com.hyll.Controller.ConfigActivity;
import com.hyll.Utils.DensityUtil;
import com.hyll.Utils.ImageLoader;
import com.hyll.Utils.Lang;
import com.hyll.Utils.ToastUtil;
import com.hyll.Utils.TreeNode;
import com.hyll.Utils.UtilsApp;
import com.hyll.Utils.UtilsField;
import com.hyll.Utils.UtilsTips;
import com.hyll.ViewCreator.IViewCreator;
import com.hyll.cyhy2.R;

/* loaded from: classes2.dex */
public class UtilsDialog {
    public static AlertDialog _cldialog;
    private static RelativeLayout _root;
    private static TextView _text;
    private static long currentTime;
    private static Dialog dlgAlert;
    private static Dialog dlgConfirm;
    static Handler hag = new Handler(Looper.getMainLooper()) { // from class: com.hyll.export.UtilsDialog.4
        @Override // android.os.Handler
        public void handleMessage(Message message) {
            UtilsVar.setString("lience", "1");
        }
    };
    static DialogInterface.OnKeyListener dlbBack = new DialogInterface.OnKeyListener() { // from class: com.hyll.export.UtilsDialog.27
        @Override // android.content.DialogInterface.OnKeyListener
        public boolean onKey(DialogInterface dialogInterface, int i, KeyEvent keyEvent) {
            long jCurrentTimeMillis = System.currentTimeMillis();
            Log.i("lzhOnKeyListener", jCurrentTimeMillis + "");
            if (jCurrentTimeMillis - UtilsDialog.currentTime < 2000 && jCurrentTimeMillis - UtilsDialog.currentTime > 150) {
                System.exit(0);
                return false;
            }
            ToastUtil.makeText(ConfigActivity.topActivity(), Lang.get("lang.device.tooltip.exit"), 0, -1);
            long unused = UtilsDialog.currentTime = jCurrentTimeMillis;
            return true;
        }
    };

    public static void showLience() {
    }

    public static void showWaiting() {
        if (ConfigActivity.topActivity() == null) {
            return;
        }
        ConfigActivity.topActivity().showWaiting();
    }

    public static void hideWaiting() {
        if (ConfigActivity.topActivity() == null) {
            return;
        }
        ConfigActivity.topActivity().hideWaiting();
    }

    public static void showResponse(TreeNode treeNode, Handler handler) {
        showAlert(UtilsField.getRetCode(treeNode), UtilsField.getRetMsg(treeNode), Lang.get("lang.common.keys.ok"), handler);
    }

    public static void showAlertConfig(TreeNode treeNode, Handler handler) {
        showAlert(treeNode.get("info"), handler);
    }

    public static void showAlertCode(String str, Handler handler) {
        showAlert(str, Lang.getMsg(str), Lang.get("lang.common.keys.ok"), handler);
    }

    public static void showAlert(String str, Handler handler) {
        showAlert(Lang.node(str), handler);
    }

    public static void showAlert(TreeNode treeNode, Handler handler) {
        if (!treeNode.get("info").isEmpty()) {
            showAlert(Lang.node(treeNode.get("info")), handler);
        } else {
            showAlert(treeNode.get("title"), treeNode.get("message"), Lang.get("lang.common.keys.ok"), handler);
        }
    }

    public static void showAlert(final String str, final String str2, final String str3, final Handler handler) {
        MainActivity._mainAct.runOnUiThread(new Runnable() { // from class: com.hyll.export.UtilsDialog.1
            @Override // java.lang.Runnable
            public void run() {
                UtilsDialog.doshowAlert(str, str2, str3, handler);
            }
        });
    }

    public static void doshowAlert(String str, String str2, String str3, final Handler handler) {
        UtilsTips.hideTips();
        if (str.isEmpty() || str2.isEmpty()) {
            if (handler != null) {
                handler.sendEmptyMessage(0);
                return;
            }
            return;
        }
        if (str2.indexOf("\\n") > 0) {
            str2 = str2.replace("\\n", "\n");
        }
        UtilsTips.hideTips();
        View viewInflate = LayoutInflater.from(ConfigActivity.topActivity()).inflate(R.layout.dialog_alert, (ViewGroup) null);
        RelativeLayout relativeLayout = (RelativeLayout) viewInflate.findViewById(R.id.dialog_view);
        TextView textView = (TextView) viewInflate.findViewById(R.id.title);
        TextView textView2 = (TextView) viewInflate.findViewById(R.id.msg);
        Button button = (Button) viewInflate.findViewById(R.id.ok);
        textView.setText(str);
        textView2.setText(str2);
        button.setText(str3);
        RelativeLayout relativeLayout2 = (RelativeLayout) viewInflate.findViewById(R.id.title_layout);
        TreeNode treeNodeNode = UtilsApp.gsAppCfg.node("widget.root.dialog");
        if (treeNodeNode.has("style")) {
            relativeLayout.setAlpha(1.0f);
            IViewCreator.styleBackground(treeNodeNode, relativeLayout2);
            if (treeNodeNode.has("style.text.color")) {
                textView2.setTextColor(DensityUtil.getRgb(treeNodeNode.get("style.text.color")));
            }
            if (treeNodeNode.has("style.title.color")) {
                textView.setTextColor(DensityUtil.getRgb(treeNodeNode.get("style.title.color")));
            }
            button.setBackground(DensityUtil.getLayerStatus(UtilsApp.gsAppCfg().node("widget.root.dialog.button.layer")));
        }
        if (UtilsApp.gsAppCfg().get("application.system.dialog").equals("style")) {
            textView.setTextColor(DensityUtil.getRgb(UtilsApp.gsAppCfg().get("widget.root.dialog.title.color")));
            textView.setTextSize(DensityUtil.dip2px(textView.getContext(), UtilsApp.gsAppCfg().getInt("widget.root.dialog.title.size")));
            textView2.setTextColor(DensityUtil.getRgb(UtilsApp.gsAppCfg().get("widget.root.dialog.message.color")));
            textView2.setTextSize(DensityUtil.dip2px(textView2.getContext(), UtilsApp.gsAppCfg().getInt("widget.root.dialog.message.size")));
            relativeLayout.setAlpha(1.0f);
            relativeLayout.setBackground(DensityUtil.getLayer(UtilsApp.gsAppCfg().node("widget.root.dialog.layer")));
            ((RelativeLayout) viewInflate.findViewById(R.id.title_layout)).setBackgroundResource(0);
            viewInflate.findViewById(R.id.LinearLayoutx_line).setBackgroundResource(0);
        }
        final Dialog dialog = new Dialog(ConfigActivity.topActivity(), R.style.loading_dialog);
        button.setOnClickListener(new View.OnClickListener() { // from class: com.hyll.export.UtilsDialog.2
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                ConfigActivity.topActivity().hideDialog();
                Handler handler2 = handler;
                if (handler2 != null) {
                    handler2.sendEmptyMessage(0);
                }
            }
        });
        dialog.setCancelable(false);
        dialog.setContentView(relativeLayout, new RelativeLayout.LayoutParams(-1, -1));
        dialog.setOnKeyListener(dlbBack);
        ConfigActivity.topActivity().runOnUiThread(new Runnable() { // from class: com.hyll.export.UtilsDialog.3
            @Override // java.lang.Runnable
            public void run() {
                try {
                    ConfigActivity.topActivity().showDialog(dialog);
                } catch (WindowManager.BadTokenException | Exception unused) {
                }
            }
        });
    }

    public static void showConfirmConfig(TreeNode treeNode, Handler handler, Handler handler2) {
        showConfirm(treeNode.get("info"), handler, handler2);
    }

    public static void showConfirm(String str, Handler handler, Handler handler2) {
        showConfirm(Lang.node(str), handler, handler2);
    }

    public static void showConfirm(TreeNode treeNode, Handler handler, Handler handler2) {
        showConfirm(treeNode, treeNode.get("title"), treeNode.get("message"), treeNode.get("button1"), treeNode.get("button2"), handler, handler2);
    }

    public static void setOption(View view, final TreeNode treeNode) {
        int i = treeNode.getInt("count");
        final String str = treeNode.get("field");
        RelativeLayout relativeLayout = (RelativeLayout) view.findViewById(R.id.info);
        UtilsApp.gsAppCfg();
        if (relativeLayout == null || i == 0) {
            return;
        }
        float fDip2px = MainActivity._width - (DensityUtil.dip2px(MainActivity.topActivity(), 36.0f) * 2);
        float f = fDip2px / i;
        int i2 = relativeLayout.getLayoutParams().width;
        SeekBar seekBar = (SeekBar) ConfigActivity.topActivity().getLayoutInflater().inflate(R.layout.widget_slider, (ViewGroup) null);
        seekBar.setMax(i - 1);
        seekBar.setProgress(i / 2);
        TreeNode treeNodeCurdev = UtilsField.curdev();
        String str2 = treeNodeCurdev != null ? treeNodeCurdev.get(str) : "";
        if (str2.isEmpty()) {
            str2 = treeNode.get("def");
        }
        int i3 = 0;
        while (i3 < i) {
            TextView textView = new TextView(ConfigActivity.topActivity());
            RelativeLayout.LayoutParams layoutParams = new RelativeLayout.LayoutParams(-1, -1);
            layoutParams.leftMargin = (int) (i3 * f);
            layoutParams.topMargin = DensityUtil.dip2px(MainActivity.topActivity(), 5.0f);
            layoutParams.width = (int) f;
            layoutParams.height = DensityUtil.dip2px(MainActivity.topActivity(), 25.0f);
            int i4 = i3 + 1;
            String str3 = "val" + i4;
            textView.setText(treeNode.get(str3) + Lang.get("lang.common.unit.minute"));
            textView.setGravity(1);
            relativeLayout.addView(textView, layoutParams);
            if (treeNode.get(str3).equals(str2)) {
                seekBar.setProgress(i3);
            }
            i3 = i4;
        }
        UtilsApp.gsSwap().set(str, str2);
        RelativeLayout.LayoutParams layoutParams2 = new RelativeLayout.LayoutParams(-1, -1);
        layoutParams2.leftMargin = DensityUtil.dip2px(MainActivity.topActivity(), 10.0f);
        layoutParams2.topMargin = DensityUtil.dip2px(MainActivity.topActivity(), 30.0f);
        layoutParams2.width = ((int) fDip2px) - (DensityUtil.dip2px(MainActivity.topActivity(), 10.0f) * 2);
        layoutParams2.height = DensityUtil.dip2px(MainActivity.topActivity(), 30.0f);
        relativeLayout.addView(seekBar, layoutParams2);
        seekBar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() { // from class: com.hyll.export.UtilsDialog.5
            @Override // android.widget.SeekBar.OnSeekBarChangeListener
            public void onStartTrackingTouch(SeekBar seekBar2) {
            }

            @Override // android.widget.SeekBar.OnSeekBarChangeListener
            public void onStopTrackingTouch(SeekBar seekBar2) {
            }

            @Override // android.widget.SeekBar.OnSeekBarChangeListener
            public void onProgressChanged(SeekBar seekBar2, int i5, boolean z) {
                UtilsApp.gsSwap().set(str, treeNode.get("val" + (i5 + 1)));
            }
        });
    }

    public static void showConfirm(final TreeNode treeNode, final String str, final String str2, final String str3, final String str4, final Handler handler, final Handler handler2) {
        MainActivity.runUiThread(new Runnable() { // from class: com.hyll.export.UtilsDialog.6
            @Override // java.lang.Runnable
            public void run() {
                UtilsDialog.doshowConfirm(treeNode, str, str2, str3, str4, handler, handler2);
            }
        });
    }

    public static void doshowConfirm(TreeNode treeNode, String str, String str2, String str3, String str4, Handler handler, Handler handler2) {
        String str5;
        String str6;
        final Handler handler3;
        final Handler handler4;
        String strReplace = str2;
        View viewInflate = LayoutInflater.from(ConfigActivity.topActivity()).inflate(R.layout.dialog_confirm, (ViewGroup) null);
        RelativeLayout relativeLayout = (RelativeLayout) viewInflate.findViewById(R.id.dialog_view);
        RelativeLayout relativeLayout2 = (RelativeLayout) viewInflate.findViewById(R.id.title_layout);
        if (UtilsField.buttonSwap()) {
            str6 = str3;
            str5 = str4;
            handler4 = handler;
            handler3 = handler2;
        } else {
            str5 = str3;
            str6 = str4;
            handler3 = handler;
            handler4 = handler2;
        }
        UtilsTips.hideTips();
        if (treeNode != null && UtilsApp.gsAppCfg().get("application.select." + treeNode.get("txncode") + ".option").equals("1")) {
            setOption(viewInflate, UtilsApp.gsAppCfg().node("application.select." + treeNode.get("txncode")));
        }
        final Dialog dialog = new Dialog(ConfigActivity.topActivity(), R.style.loading_dialog);
        TextView textView = (TextView) viewInflate.findViewById(R.id.title);
        TextView textView2 = (TextView) viewInflate.findViewById(R.id.msg);
        Button button = (Button) viewInflate.findViewById(R.id.ok);
        Button button2 = (Button) viewInflate.findViewById(R.id.cancel);
        textView.setText(str);
        if (strReplace.indexOf("\\n") > 0) {
            strReplace = strReplace.replace("\\n", "\n");
        }
        textView2.setText(strReplace);
        button.setText(str5);
        TreeNode treeNodeNode = UtilsApp.gsAppCfg.node("widget.root.dialog");
        if (treeNodeNode.has("style")) {
            relativeLayout.setAlpha(1.0f);
            IViewCreator.styleBackground(treeNodeNode, relativeLayout2);
            if (treeNodeNode.has("style.text.color")) {
                textView2.setTextColor(DensityUtil.getRgb(treeNodeNode.get("style.text.color")));
            }
            if (treeNodeNode.has("style.text.size")) {
                textView2.setTextSize(DensityUtil.dip2px(textView.getContext(), treeNodeNode.getInt("style.text.size")));
            }
            if (treeNodeNode.has("style.title.color")) {
                textView.setTextColor(DensityUtil.getRgb(treeNodeNode.get("style.title.color")));
            }
            if (treeNodeNode.has("style.title.size")) {
                textView.setTextSize(DensityUtil.dip2px(textView.getContext(), treeNodeNode.getInt("style.title.size")));
            }
            relativeLayout2.setBackgroundResource(0);
            IViewCreator.styleBackground(treeNodeNode, relativeLayout2);
            IViewCreator.styleButton2(treeNodeNode.node("button.ok"), button);
            IViewCreator.styleButton2(treeNodeNode.node("button.ok"), button2);
        }
        button.setOnClickListener(new View.OnClickListener() { // from class: com.hyll.export.UtilsDialog.7
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                ConfigActivity.topActivity().hideDialog();
                Handler handler5 = handler3;
                if (handler5 != null) {
                    handler5.sendEmptyMessage(0);
                }
            }
        });
        button2.setText(str6);
        button2.setOnClickListener(new View.OnClickListener() { // from class: com.hyll.export.UtilsDialog.8
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                ConfigActivity.topActivity().hideDialog();
                Handler handler5 = handler4;
                if (handler5 != null) {
                    handler5.sendEmptyMessage(0);
                }
            }
        });
        dialog.setCancelable(false);
        dialog.setContentView(relativeLayout, new RelativeLayout.LayoutParams(-1, -1));
        dialog.setOnKeyListener(dlbBack);
        ConfigActivity.topActivity().runOnUiThread(new Runnable() { // from class: com.hyll.export.UtilsDialog.9
            @Override // java.lang.Runnable
            public void run() {
                try {
                    ConfigActivity.topActivity().showDialog(dialog);
                } catch (WindowManager.BadTokenException | Exception unused) {
                }
            }
        });
    }

    public static void showConfirmAlertConfig(TreeNode treeNode, Handler handler, Handler handler2, Handler handler3, Handler handler4) {
        showConfirmAlert(treeNode.get("info"), handler, handler2, handler3, handler4);
    }

    public static void showConfirmAlert(String str, Handler handler, Handler handler2, Handler handler3, Handler handler4) {
        showConfirmAlert(Lang.node(str), handler, handler2, handler3, handler4);
    }

    public static void showConfirmAlert(TreeNode treeNode, Handler handler, Handler handler2, Handler handler3, Handler handler4) {
        showConfirmAlert(treeNode, treeNode.get("title"), treeNode.get("message"), treeNode.get("button1"), treeNode.get("button2"), treeNode.get("button3"), treeNode.get("button4"), handler, handler2, handler3, handler4);
    }

    public static void showConfirmAlert(final TreeNode treeNode, final String str, final String str2, final String str3, final String str4, final String str5, final String str6, final Handler handler, final Handler handler2, final Handler handler3, final Handler handler4) {
        MainActivity.runUiThread(new Runnable() { // from class: com.hyll.export.UtilsDialog.10
            @Override // java.lang.Runnable
            public void run() {
                UtilsDialog.doshowConfirmAlert(treeNode, str, str2, str3, str4, str5, str6, handler, handler2, handler3, handler4);
            }
        });
    }

    public static void doshowConfirmAlert(TreeNode treeNode, String str, String str2, String str3, String str4, String str5, String str6, Handler handler, Handler handler2, final Handler handler3, final Handler handler4) {
        View viewInflate;
        String str7;
        String str8;
        final Handler handler5;
        Handler handler6;
        final Handler handler7;
        String strReplace = str2;
        LayoutInflater layoutInflaterFrom = LayoutInflater.from(ConfigActivity.topActivity());
        UtilsTips.hideTips();
        if (!str6.isEmpty()) {
            viewInflate = layoutInflaterFrom.inflate(R.layout.dialog_confirm3, (ViewGroup) null);
        } else if (!str5.isEmpty()) {
            viewInflate = layoutInflaterFrom.inflate(R.layout.dialog_confirm2, (ViewGroup) null);
        } else {
            viewInflate = layoutInflaterFrom.inflate(R.layout.dialog_confirm, (ViewGroup) null);
        }
        if (UtilsField.buttonSwap() && str5.isEmpty() && !str4.isEmpty()) {
            str8 = str3;
            str7 = str4;
            handler6 = handler;
            handler5 = handler2;
        } else {
            str7 = str3;
            str8 = str4;
            handler5 = handler;
            handler6 = handler2;
        }
        if (treeNode != null && UtilsApp.gsAppCfg().get("application.select." + treeNode.get("txncode") + ".option").equals("1")) {
            setOption(viewInflate, UtilsApp.gsAppCfg().node("application.select." + treeNode.get("txncode")));
        }
        RelativeLayout relativeLayout = (RelativeLayout) viewInflate.findViewById(R.id.dialog_view);
        RelativeLayout relativeLayout2 = (RelativeLayout) viewInflate.findViewById(R.id.title_layout);
        final Dialog dialog = new Dialog(ConfigActivity.topActivity(), R.style.loading_dialog);
        TextView textView = (TextView) viewInflate.findViewById(R.id.title);
        TextView textView2 = (TextView) viewInflate.findViewById(R.id.msg);
        int i = R.id.btn1;
        if (((Button) viewInflate.findViewById(R.id.btn1)) == null) {
            i = R.id.ok;
        }
        Button button = (Button) viewInflate.findViewById(i);
        final Button button2 = (Button) viewInflate.findViewById(R.id.btn2);
        final Button button3 = (Button) viewInflate.findViewById(R.id.btn3);
        Button button4 = (Button) viewInflate.findViewById(R.id.cancel);
        Handler handler8 = handler6;
        textView.setTextColor(ConfigActivity.topActivity().getResources().getColor(R.color.red));
        textView.setText(str);
        if (strReplace.indexOf("\\n") > 0) {
            strReplace = strReplace.replace("\\n", "\n");
        }
        textView2.setText(strReplace);
        TreeNode treeNodeNode = UtilsApp.gsAppCfg().node("widget.root.dialog.button.layer");
        if (!str6.isEmpty()) {
            button4.setText(str6);
            button.setBackground(DensityUtil.getLayerStatus(treeNodeNode));
            button2.setBackground(DensityUtil.getLayerStatus(treeNodeNode));
            button3.setBackground(DensityUtil.getLayerStatus(treeNodeNode));
            button4.setBackground(DensityUtil.getLayerStatus(treeNodeNode));
            button4.setBackground(DensityUtil.getLayer(UtilsApp.gsAppCfg().node("widget.root.dialog.button.cancel.layer")));
        } else if (!str5.isEmpty()) {
            button4.setText(str5);
            button.setBackground(DensityUtil.getLayerStatus(treeNodeNode));
            button2.setBackground(DensityUtil.getLayerStatus(treeNodeNode));
            button4.setBackground(DensityUtil.getLayerStatus(treeNodeNode));
        } else {
            button4.setText(str8);
            button.setBackground(DensityUtil.getLayerStatus(treeNodeNode));
            button4.setBackground(DensityUtil.getLayerStatus(treeNodeNode));
        }
        TreeNode treeNodeNode2 = UtilsApp.gsAppCfg.node("widget.root.dialog");
        if (treeNodeNode2.has("style")) {
            View viewFindViewById = viewInflate.findViewById(R.id.LinearLayoutx_line);
            View viewFindViewById2 = viewInflate.findViewById(R.id.LinearLayoutx_line2);
            if (!treeNodeNode2.get("separator").isEmpty()) {
                viewFindViewById.setBackgroundColor(DensityUtil.getRgb(treeNodeNode2.get("separator")));
                viewFindViewById2.setBackgroundColor(DensityUtil.getRgb(treeNodeNode2.get("separator")));
            }
            relativeLayout.setAlpha(1.0f);
            relativeLayout2.setBackgroundResource(0);
            IViewCreator.styleBackground(treeNodeNode2, relativeLayout2);
            if (treeNodeNode2.has("style.text.color")) {
                textView2.setTextColor(DensityUtil.getRgb(treeNodeNode2.get("style.text.color")));
            }
            if (treeNodeNode2.has("style.text.size")) {
                textView2.setTextSize(DensityUtil.dip2px(textView.getContext(), treeNodeNode2.getInt("style.text.size")));
            }
            if (treeNodeNode2.has("style.title.color")) {
                textView.setTextColor(DensityUtil.getRgb(treeNodeNode2.get("style.title.color")));
            }
            if (treeNodeNode2.has("style.title.size")) {
                textView.setTextSize(DensityUtil.dip2px(textView.getContext(), treeNodeNode2.getInt("style.title.size")));
            }
            IViewCreator.styleButton2(treeNodeNode2.node("button.ok"), button);
            IViewCreator.styleButton2(treeNodeNode2.node("button.cancel"), button4);
        }
        if (button != null) {
            button.setText(str7);
            button.setOnClickListener(new View.OnClickListener() { // from class: com.hyll.export.UtilsDialog.11
                @Override // android.view.View.OnClickListener
                public void onClick(View view) {
                    ConfigActivity.topActivity().hideDialog();
                    Handler handler9 = handler5;
                    if (handler9 != null) {
                        handler9.sendEmptyMessage(0);
                    }
                }
            });
        }
        if (button2 != null) {
            button2.setText(str8);
            handler7 = handler8;
            button2.setOnClickListener(new View.OnClickListener() { // from class: com.hyll.export.UtilsDialog.12
                @Override // android.view.View.OnClickListener
                public void onClick(View view) {
                    ConfigActivity.topActivity().hideDialog();
                    Handler handler9 = handler7;
                    if (handler9 != null) {
                        handler9.sendEmptyMessage(0);
                    }
                }
            });
        } else {
            handler7 = handler8;
        }
        if (button3 != null) {
            button3.setText(str5);
            button3.setOnClickListener(new View.OnClickListener() { // from class: com.hyll.export.UtilsDialog.13
                @Override // android.view.View.OnClickListener
                public void onClick(View view) {
                    ConfigActivity.topActivity().hideDialog();
                    Handler handler9 = handler3;
                    if (handler9 != null) {
                        handler9.sendEmptyMessage(0);
                    }
                }
            });
        }
        final Handler handler9 = handler7;
        button4.setOnClickListener(new View.OnClickListener() { // from class: com.hyll.export.UtilsDialog.14
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                ConfigActivity.topActivity().hideDialog();
                if (button3 != null) {
                    handler4.sendEmptyMessage(0);
                } else if (button2 != null) {
                    handler3.sendEmptyMessage(0);
                } else {
                    handler9.sendEmptyMessage(0);
                }
            }
        });
        dialog.setCancelable(false);
        dialog.setContentView(relativeLayout, new RelativeLayout.LayoutParams(-1, -1));
        dialog.setOnKeyListener(dlbBack);
        ConfigActivity.topActivity().runOnUiThread(new Runnable() { // from class: com.hyll.export.UtilsDialog.15
            @Override // java.lang.Runnable
            public void run() {
                try {
                    ConfigActivity.topActivity().showDialog(dialog);
                } catch (WindowManager.BadTokenException | Exception unused) {
                }
            }
        });
    }

    public static void showConfirm2Config(TreeNode treeNode, Handler handler, Handler handler2, Handler handler3, Handler handler4) {
        showConfirm2(treeNode, treeNode.get("info"), handler, handler2, handler3, handler4);
    }

    public static void showConfirm2(TreeNode treeNode, String str, Handler handler, Handler handler2, Handler handler3, Handler handler4) {
        showConfirm2(treeNode, Lang.node(str), handler, handler2, handler3, handler4);
    }

    public static void showConfirm2(TreeNode treeNode, TreeNode treeNode2, Handler handler, Handler handler2, Handler handler3, Handler handler4) {
        showConfirm2(treeNode, treeNode2.get("title"), treeNode2.get("message"), treeNode2.get("button1"), treeNode2.get("button2"), treeNode2.get("button3"), treeNode2.get("button4"), handler, handler2, handler3, handler4);
    }

    public static void showConfirm2(final TreeNode treeNode, final String str, final String str2, final String str3, final String str4, final String str5, final String str6, final Handler handler, final Handler handler2, final Handler handler3, final Handler handler4) {
        MainActivity._mainAct.runOnUiThread(new Runnable() { // from class: com.hyll.export.UtilsDialog.16
            @Override // java.lang.Runnable
            public void run() {
                UtilsDialog.doshowConfirm2(treeNode, str, str2, str3, str4, str5, str6, handler, handler2, handler3, handler4);
            }
        });
    }

    public static void doshowConfirm2(TreeNode treeNode, String str, String str2, String str3, String str4, final String str5, final String str6, Handler handler, Handler handler2, final Handler handler3, final Handler handler4) {
        View viewInflate;
        String str7;
        String str8;
        final Handler handler5;
        final Handler handler6;
        Button button;
        Button button2;
        String strReplace = str2;
        LayoutInflater layoutInflaterFrom = LayoutInflater.from(ConfigActivity.topActivity());
        UtilsTips.hideTips();
        Button button3 = null;
        if (!str6.isEmpty()) {
            viewInflate = layoutInflaterFrom.inflate(R.layout.dialog_confirm3, (ViewGroup) null);
        } else if (!str5.isEmpty()) {
            viewInflate = layoutInflaterFrom.inflate(R.layout.dialog_confirm2, (ViewGroup) null);
        } else {
            viewInflate = layoutInflaterFrom.inflate(R.layout.dialog_confirm, (ViewGroup) null);
        }
        if (UtilsField.buttonSwap() && !str4.isEmpty() && str5.isEmpty()) {
            str8 = str3;
            str7 = str4;
            handler6 = handler;
            handler5 = handler2;
        } else {
            str7 = str3;
            str8 = str4;
            handler5 = handler;
            handler6 = handler2;
        }
        RelativeLayout relativeLayout = (RelativeLayout) viewInflate.findViewById(R.id.dialog_view);
        final Dialog dialog = new Dialog(ConfigActivity.topActivity(), R.style.loading_dialog);
        TextView textView = (TextView) viewInflate.findViewById(R.id.title);
        TextView textView2 = (TextView) viewInflate.findViewById(R.id.msg);
        Button button4 = (Button) viewInflate.findViewById(R.id.cancel);
        textView.setText(str);
        if (strReplace.indexOf("\\n") > 0) {
            strReplace = strReplace.replace("\\n", "\n");
        }
        textView2.setText(strReplace);
        if (!str6.isEmpty()) {
            button = (Button) viewInflate.findViewById(R.id.btn1);
            button3 = (Button) viewInflate.findViewById(R.id.btn2);
            button2 = (Button) viewInflate.findViewById(R.id.btn3);
            button4.setText(str6);
        } else if (!str5.isEmpty()) {
            button = (Button) viewInflate.findViewById(R.id.btn1);
            Button button5 = (Button) viewInflate.findViewById(R.id.btn2);
            button4.setText(str5);
            button3 = button5;
            button2 = null;
        } else {
            button = (Button) viewInflate.findViewById(R.id.ok);
            button4.setText(str8);
            button2 = null;
        }
        if (button != null) {
            button.setText(str7);
            button.setOnClickListener(new View.OnClickListener() { // from class: com.hyll.export.UtilsDialog.17
                @Override // android.view.View.OnClickListener
                public void onClick(View view) {
                    ConfigActivity.topActivity().hideDialog();
                    Handler handler7 = handler5;
                    if (handler7 != null) {
                        handler7.sendEmptyMessage(0);
                    }
                }
            });
        }
        if (button3 != null) {
            button3.setText(str8);
            button3.setOnClickListener(new View.OnClickListener() { // from class: com.hyll.export.UtilsDialog.18
                @Override // android.view.View.OnClickListener
                public void onClick(View view) {
                    ConfigActivity.topActivity().hideDialog();
                    Handler handler7 = handler6;
                    if (handler7 != null) {
                        handler7.sendEmptyMessage(0);
                    }
                }
            });
        }
        if (button2 != null) {
            button2.setText(str5);
            button2.setOnClickListener(new View.OnClickListener() { // from class: com.hyll.export.UtilsDialog.19
                @Override // android.view.View.OnClickListener
                public void onClick(View view) {
                    ConfigActivity.topActivity().hideDialog();
                    Handler handler7 = handler3;
                    if (handler7 != null) {
                        handler7.sendEmptyMessage(0);
                    }
                }
            });
        }
        final String str9 = str8;
        final Handler handler7 = handler6;
        button4.setOnClickListener(new View.OnClickListener() { // from class: com.hyll.export.UtilsDialog.20
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                Handler handler8;
                Handler handler9;
                Handler handler10;
                ConfigActivity.topActivity().hideDialog();
                if (!str6.isEmpty() && (handler10 = handler4) != null) {
                    handler10.sendEmptyMessage(0);
                    return;
                }
                if (!str5.isEmpty() && (handler9 = handler3) != null) {
                    handler9.sendEmptyMessage(0);
                } else {
                    if (str9.isEmpty() || (handler8 = handler7) == null) {
                        return;
                    }
                    handler8.sendEmptyMessage(0);
                }
            }
        });
        dialog.setCancelable(false);
        dialog.setContentView(relativeLayout, new RelativeLayout.LayoutParams(-1, -1));
        dialog.setOnKeyListener(dlbBack);
        ConfigActivity.topActivity().runOnUiThread(new Runnable() { // from class: com.hyll.export.UtilsDialog.21
            @Override // java.lang.Runnable
            public void run() {
                try {
                    ConfigActivity.topActivity().showDialog(dialog);
                } catch (WindowManager.BadTokenException | Exception unused) {
                }
            }
        });
    }

    public static void showConfirm2AlertConfig(TreeNode treeNode, Handler handler, Handler handler2, Handler handler3) {
        showConfirm2Alert(treeNode.get("info"), handler, handler2, handler3);
    }

    public static void showConfirm2Alert(String str, Handler handler, Handler handler2, Handler handler3) {
        showConfirm2Alert(Lang.node(str), handler, handler2, handler3);
    }

    public static void showConfirm2Alert(TreeNode treeNode, Handler handler, Handler handler2, Handler handler3) {
        showConfirm2Alert(treeNode.get("title"), treeNode.get("message"), treeNode.get("button1"), treeNode.get("button2"), treeNode.get("button3"), handler, handler2, handler3);
    }

    public static void showConfirm2Alert(final String str, final String str2, final String str3, final String str4, final String str5, final Handler handler, final Handler handler2, final Handler handler3) {
        MainActivity._mainAct.runOnUiThread(new Runnable() { // from class: com.hyll.export.UtilsDialog.22
            @Override // java.lang.Runnable
            public void run() {
                UtilsDialog.doshowConfirm2Alert(str, str2, str3, str4, str5, handler, handler2, handler3);
            }
        });
    }

    public static void doshowConfirm2Alert(String str, String str2, String str3, String str4, String str5, final Handler handler, final Handler handler2, final Handler handler3) {
        String strReplace = str2;
        View viewInflate = LayoutInflater.from(ConfigActivity.topActivity()).inflate(R.layout.dialog_confirm2, (ViewGroup) null);
        RelativeLayout relativeLayout = (RelativeLayout) viewInflate.findViewById(R.id.dialog_view);
        final Dialog dialog = new Dialog(ConfigActivity.topActivity(), R.style.loading_dialog);
        UtilsTips.hideTips();
        TextView textView = (TextView) viewInflate.findViewById(R.id.title);
        TextView textView2 = (TextView) viewInflate.findViewById(R.id.msg);
        Button button = (Button) viewInflate.findViewById(R.id.btn1);
        Button button2 = (Button) viewInflate.findViewById(R.id.btn2);
        Button button3 = (Button) viewInflate.findViewById(R.id.cancel);
        textView.setText(str);
        if (str2.indexOf("\\n") > 0) {
            strReplace = str2.replace("\\n", "\n");
        }
        textView2.setText(strReplace);
        button.setText(str3);
        textView.setTextColor(ConfigActivity.topActivity().getResources().getColor(R.color.red));
        if (UtilsApp.gsAppCfg().get("application.system.dialog").equals("style")) {
            textView.setTextColor(DensityUtil.getRgb(UtilsApp.gsAppCfg().get("widget.root.dialog.title.color")));
            textView.setTextSize(DensityUtil.dip2px(textView.getContext(), UtilsApp.gsAppCfg().getInt("widget.root.dialog.title.size")));
            textView2.setTextColor(DensityUtil.getRgb(UtilsApp.gsAppCfg().get("widget.root.dialog.message.color")));
            textView2.setTextSize(DensityUtil.dip2px(textView2.getContext(), UtilsApp.gsAppCfg().getInt("widget.root.dialog.message.size")));
            relativeLayout.setAlpha(1.0f);
            relativeLayout.setBackground(DensityUtil.getLayer(UtilsApp.gsAppCfg().node("widget.root.dialog.layer")));
            ((RelativeLayout) viewInflate.findViewById(R.id.title_layout)).setBackgroundResource(0);
            if (button2 != null) {
                button2.setBackground(ImageLoader.getDrawable(relativeLayout.getContext(), UtilsApp.gsAppCfg().node("widget.root.dialog.button.ok.image")));
            }
            button.setBackground(ImageLoader.getDrawable(relativeLayout.getContext(), UtilsApp.gsAppCfg().node("widget.root.dialog.button.ok.image")));
            button3.setBackground(ImageLoader.getDrawable(relativeLayout.getContext(), UtilsApp.gsAppCfg().node("widget.root.dialog.button.cancel.image")));
        }
        button.setOnClickListener(new View.OnClickListener() { // from class: com.hyll.export.UtilsDialog.23
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                ConfigActivity.topActivity().hideDialog();
                Handler handler4 = handler;
                if (handler4 != null) {
                    handler4.sendEmptyMessage(0);
                }
            }
        });
        button2.setText(str4);
        button2.setOnClickListener(new View.OnClickListener() { // from class: com.hyll.export.UtilsDialog.24
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                ConfigActivity.topActivity().hideDialog();
                Handler handler4 = handler2;
                if (handler4 != null) {
                    handler4.sendEmptyMessage(0);
                }
            }
        });
        button3.setText(str5);
        button3.setOnClickListener(new View.OnClickListener() { // from class: com.hyll.export.UtilsDialog.25
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                ConfigActivity.topActivity().hideDialog();
                Handler handler4 = handler3;
                if (handler4 != null) {
                    handler4.sendEmptyMessage(0);
                }
            }
        });
        dialog.setCancelable(false);
        dialog.setContentView(relativeLayout, new RelativeLayout.LayoutParams(-1, -1));
        dialog.setOnKeyListener(dlbBack);
        ConfigActivity.topActivity().runOnUiThread(new Runnable() { // from class: com.hyll.export.UtilsDialog.26
            @Override // java.lang.Runnable
            public void run() {
                try {
                    ConfigActivity.topActivity().showDialog(dialog);
                } catch (WindowManager.BadTokenException | Exception unused) {
                }
            }
        });
    }
}
