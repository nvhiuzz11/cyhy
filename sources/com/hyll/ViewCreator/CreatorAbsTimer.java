package com.hyll.ViewCreator;

import android.R;
import android.graphics.Rect;
import android.graphics.Typeface;
import android.util.Log;
import android.widget.ImageView;
import android.widget.RelativeLayout;
import com.google.android.material.timepicker.TimeModel;
import com.hyll.Cmd.Command;
import com.hyll.Cmd.SendAction;
import com.hyll.Controller.ConfigActivity;
import com.hyll.Controller.ControllerHelper;
import com.hyll.Controller.UnLockController;
import com.hyll.Formatter.FormatterHelper;
import com.hyll.Utils.DateTime;
import com.hyll.Utils.DensityUtil;
import com.hyll.Utils.FontUtil;
import com.hyll.Utils.ImageLoader;
import com.hyll.Utils.Lang;
import com.hyll.Utils.MyApplication;
import com.hyll.Utils.TreeNode;
import com.hyll.Utils.UtilsField;
import com.hyll.View.AutoFitTextView;
import com.hyll.View.MyRelativeLayout;
import java.util.Locale;

/* loaded from: classes2.dex */
public class CreatorAbsTimer extends IViewCreator implements MyApplication.OnDelay {
    int _delay;
    String _hidden_field;
    ImageView _img;
    AutoFitTextView _label;
    private long _lst;
    String _mode;
    public int save = 0;
    public long stm = 0;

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
    public void changeLang(TreeNode treeNode) {
        if (!Lang.get(this._node, "field").isEmpty()) {
            String str = this._node.get(this._node.get("field"));
            if (!str.isEmpty()) {
                this._label.setText(str);
                return;
            } else {
                this._label.setText(Lang.get(this._node, "label"));
                return;
            }
        }
        this._label.setText(Lang.get(this._node, "label"));
    }

    @Override // com.hyll.ViewCreator.IViewCreator
    public void onResize() {
        initSize();
        RelativeLayout.LayoutParams layoutParams = new RelativeLayout.LayoutParams(-1, -2);
        layoutParams.leftMargin = (int) this.il;
        layoutParams.topMargin = (int) this.it;
        layoutParams.width = (int) this.iw;
        layoutParams.height = (int) this.ih;
        this._label.setLayoutParams(layoutParams);
    }

    @Override // com.hyll.ViewCreator.IViewCreator
    public int create(int i, MyRelativeLayout myRelativeLayout, TreeNode treeNode, Rect rect, float f) {
        AutoFitTextView autoFitTextView = new AutoFitTextView(myRelativeLayout.getContext());
        this._label = autoFitTextView;
        this._gv = autoFitTextView;
        this._vidx = i;
        this._trans = myRelativeLayout.trans();
        this._prect = new Rect(rect);
        this._node = treeNode;
        this._parent = myRelativeLayout;
        initSize();
        this._mode = treeNode.get(UnLockController.MODE);
        this._delay = treeNode.getInt("delay");
        RelativeLayout.LayoutParams layoutParams = new RelativeLayout.LayoutParams(-1, -1);
        layoutParams.leftMargin = (int) this.il;
        layoutParams.topMargin = (int) this.it;
        layoutParams.width = (int) this.iw;
        layoutParams.height = (int) this.ih;
        String str = treeNode.get("visibile.field");
        this._hidden_field = str;
        if (str.isEmpty()) {
            this._hidden_field = treeNode.get("field");
        }
        if (ViewHelper.hasBind(treeNode)) {
            TreeNode treeNode2 = new TreeNode();
            treeNode2.set(this._node.get("field"), ViewHelper.getBind(treeNode));
            updateField(treeNode2);
        }
        styleAbsLabel(this._label);
        if (!treeNode.get("visibile.default").equals("1")) {
            this._label.setVisibility(8);
        }
        viewDidAppear();
        String str2 = this._node.get("icon");
        if (!str2.isEmpty()) {
            RelativeLayout.LayoutParams layoutParams2 = new RelativeLayout.LayoutParams(-1, -1);
            layoutParams2.topMargin = (int) (layoutParams.topMargin + (rect.height() * 0.0f));
            layoutParams2.width = (int) (rect.height() * 0.6d);
            layoutParams2.height = (int) (rect.height() * 0.6f);
            layoutParams2.leftMargin = (int) (layoutParams.leftMargin + (rect.height() * 0.1d));
            layoutParams.leftMargin = (int) (layoutParams.leftMargin + (rect.height() * 0.7d));
            ImageView imageView = new ImageView(myRelativeLayout.getContext());
            this._img = imageView;
            imageView.setBackground(ImageLoader.getDrawable(ConfigActivity.topActivity(), str2));
            myRelativeLayout.addView(this._img, layoutParams2);
        }
        myRelativeLayout.addView(this._label, layoutParams);
        if (this._node.has("hasspace")) {
            return layoutParams.height;
        }
        return 0;
    }

    public void updateStyle(String str) {
        Typeface font;
        if (this._node.has("style" + str)) {
            TreeNode treeNodeNode = this._node.node("style" + str);
            if (treeNodeNode.has("label")) {
                String str2 = treeNodeNode.get("label.color");
                if (!str2.isEmpty()) {
                    this._label.setTextColor(DensityUtil.getRgb(str2));
                } else {
                    AutoFitTextView autoFitTextView = this._label;
                    autoFitTextView.setTextColor(autoFitTextView.getContext().getResources().getColor(R.color.black));
                }
            } else {
                AutoFitTextView autoFitTextView2 = this._label;
                autoFitTextView2.setTextColor(autoFitTextView2.getContext().getResources().getColor(R.color.black));
            }
            String str3 = treeNodeNode.get("label.font");
            if (!str3.isEmpty() && (font = FontUtil.getFont(this._label.getContext(), str3)) != null) {
                this._label.setTypeface(font);
            }
            String str4 = treeNodeNode.get("label.background");
            if (!str4.isEmpty()) {
                AutoFitTextView autoFitTextView3 = this._label;
                autoFitTextView3.setBackground(ImageLoader.getDrawable(autoFitTextView3.getContext(), str4));
            } else if (treeNodeNode.has("label.layer")) {
                this._label.setBackground(DensityUtil.getLayer(treeNodeNode.node("label.layer")));
            }
        }
    }

    @Override // com.hyll.ViewCreator.IViewCreator
    public boolean updateField(TreeNode treeNode) {
        TreeNode treeNodeNode = this._node.node("visibile");
        String str = this._node.get("field");
        if (treeNode == null) {
            return true;
        }
        TreeNode treeNodeCurdev = UtilsField.curdev();
        if (treeNodeCurdev != null && treeNodeCurdev.get("start_timeout").isEmpty()) {
            treeNodeCurdev.set("start_timeout", "0");
        }
        if (System.currentTimeMillis() - this._lst > 1500) {
            viewDidAppear();
        }
        if (!this._hidden_field.isEmpty()) {
            String str2 = FormatterHelper.get(this._node, treeNode);
            String str3 = treeNodeNode.get("field1");
            String str4 = treeNodeNode.get("field2");
            String str5 = treeNodeNode.get("field3");
            if (!str3.isEmpty()) {
                str2 = str2 + treeNode.get(str3);
            }
            if (!str4.isEmpty()) {
                str2 = str2 + treeNode.get(str4);
            }
            if (!str5.isEmpty()) {
                str2 = str2 + treeNode.get(str5);
            }
            if (str2.isEmpty()) {
                str2 = !treeNodeNode.get("empty").isEmpty() ? "empty" : "default";
            }
            String str6 = treeNodeNode.get(str2);
            if (str6.isEmpty()) {
                str6 = treeNodeNode.get("default");
            }
            Log.e("abstimer", str2);
            if (str6.equals("1") || str6.equals("true")) {
                if (this._label.getVisibility() == 8) {
                    onTimer();
                    this._label.setVisibility(0);
                    viewDidAppear();
                }
            } else if (this._label.getVisibility() == 0) {
                this._label.setVisibility(8);
            }
        }
        if (!str.isEmpty() && this._label != null && !this._node.get("stylefield").isEmpty() && !treeNode.get(this._node.get("stylefield")).isEmpty()) {
            updateStyle(treeNode.get(this._node.get("stylefield")));
        }
        return true;
    }

    @Override // com.hyll.ViewCreator.IViewCreator
    public void viewDidAppear() {
        MyApplication.getInstance().addTimer(this);
    }

    @Override // com.hyll.ViewCreator.IViewCreator
    public void viewDidDisappear() {
        MyApplication.getInstance().delTimer(this);
    }

    public void updateField(long j) {
        String str;
        TreeNode treeNodeCurdev = UtilsField.curdev();
        if (j > 7884000 || j > DateTime.secOfDay) {
            str = String.format(Locale.getDefault(), TimeModel.NUMBER_FORMAT + Lang.get("lang.common.unit.day") + "%.2f" + Lang.get("lang.common.unit.hour2"), Integer.valueOf((int) (j / DateTime.secOfDay)), Float.valueOf((j % DateTime.secOfDay) / 3600.0f));
        } else if (j > DateTime.secOfHour) {
            Locale locale = Locale.getDefault();
            long j2 = j % DateTime.secOfHour;
            str = String.format(locale, "%02d:%02d:%02d", Integer.valueOf((int) (j / DateTime.secOfHour)), Integer.valueOf((int) (j2 / 60)), Integer.valueOf((int) (j2 % 60)));
        } else {
            str = j > 0 ? String.format(Locale.getDefault(), "%02d:%02d", Integer.valueOf((int) (j / 60)), Integer.valueOf((int) (j % 60))) : "-";
        }
        String str2 = Lang.get(this._node.get("field_prefix"));
        if (treeNodeCurdev != null && this._node.has("format")) {
            str2 = str2 + FormatterHelper.get(this._node, treeNodeCurdev);
        }
        this._label.setText(str2 + this._node.get("quota") + str + Lang.get(this._node.get("field_subfix")));
    }

    @Override // com.hyll.Utils.MyApplication.OnDelay
    public void onTimer() {
        long j;
        final long j2;
        long j3;
        final int i;
        TreeNode treeNodeCurdev = UtilsField.curdev();
        long jCurrentTimeMillis = System.currentTimeMillis() / 1000;
        this._lst = jCurrentTimeMillis;
        if (this._label == null) {
            return;
        }
        if (this._mode.equals("starttimer") && treeNodeCurdev != null) {
            treeNodeCurdev.set("abstimer", jCurrentTimeMillis + "");
            TreeNode treeNodeNode = treeNodeCurdev.node("lloc");
            if (treeNodeNode.getInt("dsdt") > 0) {
                if (treeNodeNode.getInt("eng") == 1 && treeNodeNode.getLong("dsdt") > 0) {
                    if (treeNodeCurdev.getInt("rdt") == 0) {
                        treeNodeCurdev.set("rdt", treeNodeNode.get("dsdt"));
                        treeNodeCurdev.set("rdt_sdt", jCurrentTimeMillis + "");
                    }
                    final long j4 = (treeNodeCurdev.getInt("rdt") - jCurrentTimeMillis) + treeNodeCurdev.getLong("rdt_sdt");
                    Log.e("lzhvst", treeNodeCurdev.get("tid") + "timer timeout1" + j4);
                    if (j4 >= 0) {
                        if (!treeNodeCurdev.get("start_timeout").equals("1")) {
                            treeNodeCurdev.set("start_timeout", "1");
                            ControllerHelper.sendUpdate(0, null);
                        }
                        ConfigActivity.topActivity().runOnUiThread(new Runnable() { // from class: com.hyll.ViewCreator.CreatorAbsTimer.1
                            @Override // java.lang.Runnable
                            public void run() {
                                CreatorAbsTimer.this.updateField(j4);
                            }
                        });
                        return;
                    }
                    treeNodeCurdev.set("rdt", "0");
                    treeNodeCurdev.set("rdt_sdt", "");
                    if (treeNodeCurdev.get("start_timeout").equals("1")) {
                        treeNodeCurdev.set("start_timeout", "0");
                        ControllerHelper.sendUpdate(0, null);
                    }
                    ConfigActivity.topActivity().runOnUiThread(new Runnable() { // from class: com.hyll.ViewCreator.CreatorAbsTimer.2
                        @Override // java.lang.Runnable
                        public void run() {
                            CreatorAbsTimer.this.updateField(0L);
                        }
                    });
                    return;
                }
                treeNodeCurdev.set("rdt", "0");
                treeNodeCurdev.set("rdt_sdt", "");
                if (treeNodeCurdev.get("start_timeout").equals("1")) {
                    treeNodeCurdev.set("start_timeout", "0");
                    ControllerHelper.sendUpdate(0, null);
                }
                ConfigActivity.topActivity().runOnUiThread(new Runnable() { // from class: com.hyll.ViewCreator.CreatorAbsTimer.3
                    @Override // java.lang.Runnable
                    public void run() {
                        CreatorAbsTimer.this.updateField(0L);
                    }
                });
                return;
            }
            if (UtilsField.bleMode()) {
                if (treeNodeNode.getInt("eng") == 1) {
                    if (Command._sttime > 0) {
                        Command._sttime = 0L;
                        treeNodeCurdev.set("starttimer", jCurrentTimeMillis + "");
                    }
                    final int i2 = (int) (jCurrentTimeMillis - treeNodeCurdev.getLong("starttimer"));
                    if (i2 >= 0 && i2 <= this._delay) {
                        treeNodeCurdev.set("start_timeout", "1");
                        ConfigActivity.topActivity().runOnUiThread(new Runnable() { // from class: com.hyll.ViewCreator.CreatorAbsTimer.4
                            @Override // java.lang.Runnable
                            public void run() {
                                CreatorAbsTimer.this.updateField(CreatorAbsTimer.this._delay - i2);
                            }
                        });
                        return;
                    } else {
                        treeNodeCurdev.set("start_timeout", "0");
                        ConfigActivity.topActivity().runOnUiThread(new Runnable() { // from class: com.hyll.ViewCreator.CreatorAbsTimer.5
                            @Override // java.lang.Runnable
                            public void run() {
                                CreatorAbsTimer.this.updateField(0L);
                            }
                        });
                        return;
                    }
                }
                treeNodeCurdev.set("rdt", "0");
                ConfigActivity.topActivity().runOnUiThread(new Runnable() { // from class: com.hyll.ViewCreator.CreatorAbsTimer.6
                    @Override // java.lang.Runnable
                    public void run() {
                        CreatorAbsTimer.this.updateField(0L);
                    }
                });
                return;
            }
            treeNodeCurdev.set("rdt", "0");
            if (treeNodeCurdev.get("start_timeout").equals("1")) {
                treeNodeCurdev.set("start_timeout", "0");
                ControllerHelper.sendUpdate(0, null);
                return;
            }
            return;
        }
        if (this._mode.equals("runtimer") && treeNodeCurdev != null) {
            if (treeNodeCurdev.node("lloc").getInt("eng") == 1) {
                if (treeNodeCurdev.getLong("lloc.rdt") > 0) {
                    j3 = treeNodeCurdev.getLong("lloc.rdt");
                } else {
                    SendAction.queryDevSt();
                    if (treeNodeCurdev.getLong("rdt") == 0) {
                        treeNodeCurdev.set("rdt", jCurrentTimeMillis + "");
                        i = 0;
                        ConfigActivity.topActivity().runOnUiThread(new Runnable() { // from class: com.hyll.ViewCreator.CreatorAbsTimer.7
                            @Override // java.lang.Runnable
                            public void run() {
                                CreatorAbsTimer.this.updateField(i);
                            }
                        });
                        return;
                    }
                    j3 = treeNodeCurdev.getLong("rdt");
                }
                i = (int) (jCurrentTimeMillis - j3);
                ConfigActivity.topActivity().runOnUiThread(new Runnable() { // from class: com.hyll.ViewCreator.CreatorAbsTimer.7
                    @Override // java.lang.Runnable
                    public void run() {
                        CreatorAbsTimer.this.updateField(i);
                    }
                });
                return;
            }
            ConfigActivity.topActivity().runOnUiThread(new Runnable() { // from class: com.hyll.ViewCreator.CreatorAbsTimer.8
                @Override // java.lang.Runnable
                public void run() {
                    CreatorAbsTimer.this.updateField(0L);
                }
            });
            return;
        }
        if (this._mode.equals("idletimer") && treeNodeCurdev != null) {
            if (treeNodeCurdev.getInt("lloc.eng") == 1) {
                if (treeNodeCurdev.getLong("lloc.rdt") > 0) {
                    j = treeNodeCurdev.getLong("lloc.rdt");
                } else {
                    SendAction.queryDevSt();
                    if (treeNodeCurdev.getLong("rdt") == 0) {
                        treeNodeCurdev.set("rdt", jCurrentTimeMillis + "");
                        j2 = 0;
                        ConfigActivity.topActivity().runOnUiThread(new Runnable() { // from class: com.hyll.ViewCreator.CreatorAbsTimer.9
                            @Override // java.lang.Runnable
                            public void run() {
                                CreatorAbsTimer.this.updateField(j2);
                            }
                        });
                        return;
                    }
                    j = treeNodeCurdev.getLong("rdt");
                }
                j2 = (int) (jCurrentTimeMillis - j);
                ConfigActivity.topActivity().runOnUiThread(new Runnable() { // from class: com.hyll.ViewCreator.CreatorAbsTimer.9
                    @Override // java.lang.Runnable
                    public void run() {
                        CreatorAbsTimer.this.updateField(j2);
                    }
                });
                return;
            }
            if (treeNodeCurdev.getLong("lloc.idt") == 0) {
                treeNodeCurdev.set("lloc.idt", jCurrentTimeMillis + "");
            }
            final long j5 = (int) (jCurrentTimeMillis - treeNodeCurdev.getLong("lloc.idt"));
            if (treeNodeCurdev.getInt("lloc.eng") == 0 && j5 > 0 && j5 < DateTime.secOfYear) {
                ConfigActivity.topActivity().runOnUiThread(new Runnable() { // from class: com.hyll.ViewCreator.CreatorAbsTimer.10
                    @Override // java.lang.Runnable
                    public void run() {
                        CreatorAbsTimer.this.updateField(j5);
                    }
                });
                return;
            } else {
                ConfigActivity.topActivity().runOnUiThread(new Runnable() { // from class: com.hyll.ViewCreator.CreatorAbsTimer.11
                    @Override // java.lang.Runnable
                    public void run() {
                        CreatorAbsTimer.this.updateField(0L);
                    }
                });
                return;
            }
        }
        if (!this._mode.equals("activetime") || treeNodeCurdev == null) {
            return;
        }
        final long j6 = treeNodeCurdev.getInt("active_date");
        final long jCurrentTimeMillis2 = System.currentTimeMillis() / 1000;
        if (j6 > 0) {
            ConfigActivity.topActivity().runOnUiThread(new Runnable() { // from class: com.hyll.ViewCreator.CreatorAbsTimer.12
                @Override // java.lang.Runnable
                public void run() {
                    CreatorAbsTimer.this.updateField(jCurrentTimeMillis2 - j6);
                }
            });
        }
    }
}
