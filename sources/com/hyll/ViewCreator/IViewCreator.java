package com.hyll.ViewCreator;

import android.app.Dialog;
import android.graphics.Rect;
import android.graphics.Typeface;
import android.os.Bundle;
import android.text.InputFilter;
import android.text.TextPaint;
import android.text.style.ClickableSpan;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.view.inputmethod.InputMethodManager;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.RelativeLayout;
import android.widget.TextView;
import androidx.core.app.NotificationCompat;
import androidx.core.internal.view.SupportMenu;
import com.hyll.Activity.MainActivity;
import com.hyll.Cmd.CmdHelper;
import com.hyll.Controller.ConfigActivity;
import com.hyll.Controller.UnLockController;
import com.hyll.Utils.DensityUtil;
import com.hyll.Utils.FontUtil;
import com.hyll.Utils.ImageLoader;
import com.hyll.Utils.Lang;
import com.hyll.Utils.ResUtil;
import com.hyll.Utils.TreeNode;
import com.hyll.Utils.UtilsApp;
import com.hyll.Utils.UtilsField;
import com.hyll.View.MyRelativeLayout;
import com.hyll.cyhy2.R;
import java.util.ArrayList;
import java.util.Timer;
import java.util.TimerTask;

/* loaded from: classes2.dex */
public class IViewCreator {
    ImageView _arrow;
    public View _gv;
    String _hidden_field;
    public TreeNode _node;
    public MyRelativeLayout _parent;
    public Rect _prect;
    public TextView _text;
    public int _vidx;
    public TreeNode _widget;
    public float ch;
    public float chs;
    public float cvs;
    public float cw;
    public float h;
    public float ib;
    public float ih;
    public float il;
    public float is;
    public float it;
    public float iw;
    protected Dialog loadingDialog;
    protected int ncel;
    public float t;
    public float w;
    public String _id = "";
    public String _trans = "";
    public ArrayList<IViewCreator> _childs = new ArrayList<>();
    boolean _update = false;
    boolean _inited = false;
    public float imin = 0.0f;
    public float imax = 0.0f;
    protected int _delay = 0;

    public void changeLang(TreeNode treeNode) {
    }

    public void flashing(int i, int i2) {
    }

    public String getLabel() {
        return "";
    }

    public Object getObject() {
        return null;
    }

    public boolean getVisibility() {
        return true;
    }

    public void onCreate(Bundle bundle) {
    }

    public void onDestroy() {
    }

    public void onResize() {
    }

    public void onTrigger(int i, TreeNode treeNode) {
    }

    public void saveField() {
    }

    public void setField(String str) {
    }

    public boolean setField(TreeNode treeNode) {
        return true;
    }

    public boolean updateField(TreeNode treeNode) {
        return true;
    }

    public boolean verify() {
        return false;
    }

    public void viewDidAppear() {
    }

    public void viewDidDisappear() {
    }

    public void initSizeFlat() {
        this._parent._sx = r0._iw / this._parent._vw;
        this._parent._sy = r0._ih / this._parent._vh;
        this.il = (float) (this._prect.left + (this._prect.height() * 0.1d));
        this.it = (float) (this._prect.top + (this._prect.height() * 0.1d));
        this.iw = (float) (this._prect.width() - (this._prect.height() * 0.3d));
        this.ih = (float) (this._prect.height() * 0.8d);
    }

    /* JADX WARN: Can't fix incorrect switch cases order, some code will duplicate */
    public boolean onShowLayout(final MyRelativeLayout myRelativeLayout, boolean z) {
        String str;
        if (z) {
            str = this._node.get("showmode");
        } else {
            str = this._node.get("hidemode");
        }
        if (str.isEmpty()) {
            return false;
        }
        str.hashCode();
        switch (str) {
            case "popdown":
                if (myRelativeLayout.setAnimationEnd(new View.OnClickListener() { // from class: com.hyll.ViewCreator.IViewCreator.1
                    @Override // android.view.View.OnClickListener
                    public void onClick(View view) {
                        myRelativeLayout.setVisibility(8);
                    }
                })) {
                    myRelativeLayout.setAnimation(ConfigActivity.getPopDownAnimation());
                }
                return true;
            case "hide":
                myRelativeLayout.setAnimation(ConfigActivity.getHideAnimation());
                return true;
            case "show":
                myRelativeLayout.setAnimation(ConfigActivity.getShowAnimation());
                return false;
            case "popup":
                myRelativeLayout.setAnimation(ConfigActivity.getPopUpAnimation());
                return false;
            default:
                return false;
        }
    }

    public void initSize() {
        this._parent._sx = r0._iw / this._parent._vw;
        this._parent._sy = r0._ih / this._parent._vh;
        float f = this._node.getFloat("width");
        this.w = f;
        if (f < 0.001d) {
            this.w = this._node.getFloat("right") - this._node.getFloat("left");
        }
        this.iw = this._parent._sx * this.w;
        this.il = this._parent._sx * this._node.getFloat("left");
        if (this._node.has("ptop")) {
            if (this._node.get("ptop").equals("sttop")) {
                float f2 = ConfigActivity._sttop;
                this.t = f2;
                this.it = f2;
            } else if (this._node.get("ptop").equals("relative")) {
                float f3 = this._prect.top;
                this.t = f3;
                this.it = f3;
            } else if (this._node.get("ptop").equals("title")) {
                float f4 = this._parent._title_height;
                this.t = f4;
                this.it = f4;
            } else {
                this.t = this._node.getFloat("ptop");
                this.it = this._parent._sx * this.t;
            }
        } else {
            this.t = this._node.getFloat("top");
            this.it = this._parent._sy * this.t;
        }
        float f5 = this._node.getFloat("height");
        this.h = f5;
        if (f5 < 0.001d) {
            if (!this._node.get("hrate").isEmpty()) {
                this.h = this.w * this._node.getFloat("hrate");
                this.ih = this.iw * this._node.getFloat("hrate");
            } else if (this._node.has("bottom")) {
                float f6 = this._node.getFloat("bottom") - this.t;
                this.h = f6;
                this.ih = f6 * this._parent._sy;
            } else if (this._node.has("pbottom")) {
                this.h = (this._parent._vh - this._node.getFloat("pbottom")) - this.t;
                this.ih = (this._parent._ih - (this._node.getFloat("pbottom") * this._parent._sx)) - this.it;
            } else if (this._node.has("pheight")) {
                if (this._node.get("pheight").equals("sttop")) {
                    float f7 = this._prect.top;
                    this.h = f7;
                    this.ih = f7;
                } else if (this._node.get("pheight").equals("title")) {
                    float f8 = this._parent._title_height;
                    this.h = f8;
                    this.ih = f8;
                } else {
                    this.h = this._node.getFloat("pheight");
                    this.ih = this._parent._sx * this._node.getFloat("pheight");
                }
            } else {
                this.h = 0.0f;
                this.ih = 0.0f;
            }
        } else if (Math.abs(this.w - f5) < 0.01d) {
            this.ih = this.iw;
        } else {
            this.ih = this._parent._sy * this.h;
        }
        if (this._node.get("layout.mode").equals("topcenter")) {
            if (this._node.has("layout.psub")) {
                this.is = this._node.getFloat("layout.psub") * this._parent._sx;
            } else {
                this.is = this._node.getFloat("layout.sub") * this._parent._sy;
            }
            float f9 = this.ih;
            float f10 = this._parent._ih - this.is;
            float f11 = this.it;
            if (f9 > f10 - f11) {
                this.it = f11;
                float f12 = (this._parent._ih - this.is) - this.it;
                this.ih = f12;
                this.iw = (f12 * this.w) / this.h;
                this.il += (this._parent._iw - this.iw) / 2.0f;
            } else {
                this.it = f11 + ((((this._parent._ih - this.ih) - this.is) - this.it) / 2.0f);
            }
        } else if (this._node.get("layout.mode").equals("lefttop")) {
            if (this._node.has("layout.psub")) {
                this.is = this._node.getFloat("layout.psub") * this._parent._sx;
            } else {
                this.is = this._node.getFloat("layout.sub") * this._parent._sy;
            }
            float f13 = this.ih;
            float f14 = this._parent._ih - this.is;
            float f15 = this.it;
            if (f13 > f14 - f15) {
                this.it = f15;
                float f16 = (this._parent._ih - this.is) - this.it;
                this.ih = f16;
                this.iw = (f16 * this.w) / this.h;
            } else {
                this.it = f15 + ((((this._parent._ih - this.ih) - this.is) - this.it) / 2.0f);
            }
        } else if (this._node.get("layout.mode").equals("righttop")) {
            if (this._node.has("layout.psub")) {
                this.is = this._node.getFloat("layout.psub") * this._parent._sx;
            } else {
                this.is = this._node.getFloat("layout.sub") * this._parent._sy;
            }
            float f17 = this.ih;
            float f18 = this._parent._ih - this.is;
            float f19 = this.it;
            if (f17 > f18 - f19) {
                this.it = f19;
                float f20 = (this._parent._ih - this.is) - this.it;
                this.ih = f20;
                this.iw = (f20 * this.w) / this.h;
                this.il = this._parent._iw - this.iw;
            } else {
                this.it = f19 + ((((this._parent._ih - this.ih) - this.is) - this.it) / 2.0f);
            }
        } else if (this._node.get("layout.mode").equals("buttomcenter")) {
            if (this._node.has("layout.psub")) {
                this.is = this._node.getFloat("layout.psub") * this._parent._sx;
            } else {
                this.is = this._node.getFloat("layout.sub") * this._parent._sy;
            }
            float f21 = this.ih;
            float f22 = this._parent._ih;
            float f23 = this.is;
            float f24 = this.it;
            if (f21 > (f22 - f23) - f24) {
                this.it = f24 + f23;
                float f25 = (this._parent._ih - this.is) - this.it;
                this.ih = f25;
                this.iw = (f25 * this.w) / this.h;
                this.il += (this._parent._iw - this.iw) / 2.0f;
            } else {
                this.it = f24 + (((this._parent._ih - this.ih) - this.is) / 2.0f);
            }
        } else if (this._node.get("layout.mode").equals("top")) {
            if (this._node.has("layout.psub")) {
                this.is = this._node.getFloat("layout.psub") * this._parent._sx;
            } else {
                this.is = this._node.getFloat("layout.sub") * this._parent._sy;
            }
            float f26 = this.ih;
            float f27 = this._parent._ih - this.is;
            float f28 = this.it;
            if (f26 > f27 - f28) {
                this.ih = (this._parent._ih - this.is) - this.it;
            } else {
                this.it = f28 + (((this._parent._ih - this.ih) - this.is) / 2.0f);
            }
        } else if (this._node.get("layout.mode").equals("fixcenter")) {
            float f29 = this.ih;
            float f30 = this._parent._ih;
            float f31 = this.it;
            if (f29 > f30 - f31) {
                this.it = f31 + ((this._parent._ih - this.ih) / 2.0f);
            } else {
                this.it = f31 + ((this._parent._ih - this.ih) / 2.0f);
            }
        } else if (this._node.get("layout.mode").equals("fixbottom")) {
            float f32 = this.ih;
            float f33 = this._parent._ih;
            float f34 = this.it;
            if (f32 > f33 - f34) {
                this.it = f34 + (this._parent._ih - this.ih);
            } else {
                this.it = f34 + (this._parent._ih - this.ih);
            }
        } else if (this._node.get("layout.mode").equals("bottom")) {
            if (this._node.has("layout.psub")) {
                this.is = this._node.getFloat("layout.psub") * this._parent._sx;
            } else {
                this.is = this._node.getFloat("layout.sub") * this._parent._sy;
            }
            this.it = (this._parent._ih - this.is) - this.ih;
        } else if (this._node.get("layout.mode").equals("center")) {
            this.is = this._node.getFloat("layout.rate");
            this.it = (this._parent._ih / 2.0f) - (this.ih * this.is);
        } else if (this._node.get("layout.mode").equals("bottomcenter")) {
            if (this._node.has("layout.psub")) {
                this.is = this._node.getFloat("layout.psub") * this._parent._sx;
            } else {
                this.is = this._node.getFloat("layout.sub") * this._parent._sy;
            }
            float f35 = this.ih;
            float f36 = this._parent._ih - this.is;
            float f37 = this.it;
            if (f35 > f36 - f37) {
                this.it = f37;
                float f38 = (this._parent._ih - this.is) - this.it;
                this.ih = f38;
                this.iw = (f38 * this.w) / this.h;
                this.il += (this._parent._iw - this.iw) / 2.0f;
            } else {
                this.it = ((this._parent._ih - this.ih) - this.is) - this.it;
            }
        }
        int i = this._node.getInt("cell");
        this.ncel = i;
        if (i <= 0) {
            this.ncel = 1;
        }
        this.cw = this._parent.getX(this._node.getInt("iw"));
        this.ch = this._parent.getYofX(this._node.getInt("ih"));
        this.chs = (this.iw - (this.cw * this.ncel)) / (r3 + 1);
        if (this._node.getInt("vspace") > 0) {
            this.cvs = this._parent.getYofX(this._node.getInt("vspace"));
        } else {
            this.cvs = this.chs;
        }
        if (this._node.get("hasspace").equals("1")) {
            this.it += this._prect.top;
        }
    }

    public void styleLayout(View view) {
        TreeNode treeNodeNode;
        if (this._node.get("stylelink").isEmpty()) {
            treeNodeNode = this._node;
        } else {
            treeNodeNode = UtilsApp.gsAppCfg().node(this._node.get("stylelink"));
        }
        String str = treeNodeNode.get("style.background.image");
        String str2 = treeNodeNode.get("style.background.color");
        if (str.equalsIgnoreCase("transparent")) {
            view.setBackgroundResource(R.drawable.transparent);
            return;
        }
        if (!str.isEmpty()) {
            view.setBackground(ImageLoader.getDrawable(view.getContext(), str));
        } else if (!str2.isEmpty()) {
            view.setBackgroundColor(DensityUtil.getArgb(str2));
        } else if (treeNodeNode.has("style.layer")) {
            view.setBackground(DensityUtil.getLayerStatus(treeNodeNode.node("style.layer")));
        }
    }

    public void styleAbsLabel(TextView textView) {
        TreeNode treeNodeNode;
        Typeface font;
        if (this._node.get("stylelink").isEmpty()) {
            treeNodeNode = this._node;
        } else {
            treeNodeNode = UtilsApp.gsAppCfg().node(this._node.get("stylelink"));
        }
        styleLabel(textView);
        if (treeNodeNode.get("style.label.size").isEmpty()) {
            textView.setTextSize(1, DensityUtil.px2dip(this._parent.getContext(), this.ih) * 0.6f);
        } else if (treeNodeNode.getDouble("style.label.size") < 1.0d) {
            textView.setTextSize((float) (DensityUtil.px2dip(this._parent.getContext(), this.ih) * treeNodeNode.getDouble("style.label.size")));
        } else {
            textView.setTextSize(1, treeNodeNode.getFloat("style.label.size"));
        }
        String str = treeNodeNode.get("style.label.color");
        if (!str.isEmpty()) {
            textView.setTextColor(DensityUtil.getRgb(str));
        } else {
            textView.setTextColor(this._parent.getContext().getResources().getColor(android.R.color.black));
        }
        if (treeNodeNode.get("style.label.strike").equals("1")) {
            textView.getPaint().setFlags(16);
        }
        if (treeNodeNode.get("style.label.underline").equals("1")) {
            textView.getPaint().setFlags(8);
        }
        if (treeNodeNode.get("style.label.bold").equals("1")) {
            textView.getPaint().setFlags(32);
        }
        String str2 = treeNodeNode.get("style.label.font");
        if (!str2.isEmpty() && (font = FontUtil.getFont(this._parent.getContext(), str2)) != null) {
            textView.setTypeface(font);
        }
        String str3 = treeNodeNode.get("style.label.background");
        if (!str3.isEmpty()) {
            textView.setBackground(ImageLoader.getDrawable(textView.getContext(), str3));
        } else if (treeNodeNode.has("style.label.layer")) {
            textView.setBackground(DensityUtil.getLayer(treeNodeNode.node("style.label.layer")));
        }
        if (this._node.get("stylelink_color").isEmpty()) {
            return;
        }
        String str4 = UtilsApp.gsAppCfg().node(this._node.get("stylelink_color")).get("style.label.color");
        if (str4.isEmpty()) {
            return;
        }
        textView.setTextColor(DensityUtil.getRgb(str4));
    }

    public void styleLabel(TextView textView) {
        TreeNode treeNodeNode;
        Typeface font;
        if (this._node.get("stylelink").isEmpty()) {
            treeNodeNode = this._node;
        } else {
            treeNodeNode = UtilsApp.gsAppCfg().node(this._node.get("stylelink"));
        }
        textView.setGravity(UtilsField.getTextAlignment(treeNodeNode.node("style.label")));
        if (this.ih < 0.1d) {
            this.ih = (float) (this._prect.height() * 0.8d);
        }
        if (treeNodeNode.get("style.label.size").isEmpty()) {
            textView.setTextSize(1, DensityUtil.px2dip(this._parent.getContext(), this.ih) * 0.38f);
        } else if (treeNodeNode.getDouble("style.label.size") < 1.0d) {
            textView.setTextSize((float) (DensityUtil.px2dip(this._parent.getContext(), this.ih) * treeNodeNode.getDouble("style.label.size")));
        } else {
            textView.setTextSize(1, treeNodeNode.getFloat("style.label.size"));
        }
        String str = treeNodeNode.get("style.label.color");
        if (!str.isEmpty()) {
            textView.setTextColor(DensityUtil.getRgb(str));
        } else {
            textView.setTextColor(this._parent.getContext().getResources().getColor(android.R.color.black));
        }
        if (treeNodeNode.get("style.label.strike").equals("1")) {
            textView.getPaint().setFlags(16);
        }
        if (treeNodeNode.get("style.label.underline").equals("1")) {
            textView.getPaint().setFlags(8);
        }
        if (treeNodeNode.get("style.label.bold").equals("1")) {
            textView.getPaint().setFlags(32);
        }
        String str2 = treeNodeNode.get("style.label.font");
        if (!str2.isEmpty() && (font = FontUtil.getFont(this._parent.getContext(), str2)) != null) {
            textView.setTypeface(font);
        }
        String str3 = treeNodeNode.get("style.label.background");
        if (!str3.isEmpty()) {
            textView.setBackground(ImageLoader.getDrawable(textView.getContext(), str3));
        } else if (treeNodeNode.has("style.label.layer")) {
            textView.setBackground(DensityUtil.getLayer(treeNodeNode.node("style.label.layer")));
        }
    }

    public void styleCheck(CheckBox checkBox) {
        TreeNode treeNodeNode;
        Typeface font;
        if (this._node.get("stylelink").isEmpty()) {
            treeNodeNode = this._node;
        } else {
            treeNodeNode = UtilsApp.gsAppCfg().node(this._node.get("stylelink"));
        }
        checkBox.setGravity(UtilsField.getTextAlignment(treeNodeNode.node("style.label")));
        if (this.ih < 0.1d) {
            this.ih = (float) (this._prect.height() * 0.42667d);
        }
        if (treeNodeNode.get("style.label.size").isEmpty()) {
            checkBox.setTextSize(1, DensityUtil.px2dip(this._parent.getContext(), this.ih) * 0.3f);
        } else if (treeNodeNode.getDouble("style.label.size") < 1.0d) {
            checkBox.setTextSize((float) (DensityUtil.px2dip(this._parent.getContext(), this.ih) * treeNodeNode.getDouble("style.label.size")));
        } else {
            checkBox.setTextSize(1, treeNodeNode.getFloat("style.label.size"));
        }
        String str = treeNodeNode.get("style.label.color");
        if (!str.isEmpty()) {
            checkBox.setTextColor(DensityUtil.getRgb(str));
        } else {
            checkBox.setTextColor(this._parent.getContext().getResources().getColor(android.R.color.black));
        }
        if (treeNodeNode.get("style.label.strike").equals("1")) {
            checkBox.getPaint().setFlags(16);
        }
        if (treeNodeNode.get("style.label.underline").equals("1")) {
            checkBox.getPaint().setFlags(8);
        }
        if (treeNodeNode.get("style.label.bold").equals("1")) {
            checkBox.getPaint().setFlags(32);
        }
        String str2 = treeNodeNode.get("style.label.font");
        if (!str2.isEmpty() && (font = FontUtil.getFont(this._parent.getContext(), str2)) != null) {
            checkBox.setTypeface(font);
        }
        String str3 = treeNodeNode.get("style.label.background");
        if (!str3.isEmpty()) {
            checkBox.setBackground(ImageLoader.getDrawable(checkBox.getContext(), str3));
        } else if (treeNodeNode.has("style.label.layer")) {
            checkBox.setBackground(DensityUtil.getLayer(treeNodeNode.node("style.label.layer")));
        }
    }

    protected void setListLabelLayoutParams(RelativeLayout relativeLayout, TextView textView, Rect rect, float f) {
        TreeNode treeNodeNode;
        if (this._node.get("stylelink").isEmpty()) {
            treeNodeNode = this._node;
        } else {
            treeNodeNode = UtilsApp.gsAppCfg().node(this._node.get("stylelink"));
        }
        String str = this._node.get("icon");
        float f2 = treeNodeNode.has("style.label.margin_left") ? treeNodeNode.getFloat("style.label.margin_left") : 0.2f;
        float f3 = treeNodeNode.has("style.label.margin_right") ? treeNodeNode.getFloat("style.label.margin_right") : 0.1f;
        float f4 = UtilsApp.gsAppCfg.getFloat("widget.root.style.rate");
        if (f4 > 0.001d && f < f4) {
            f = f4;
        } else if (treeNodeNode.has("rate")) {
            f = treeNodeNode.getFloat("rate");
        }
        RelativeLayout.LayoutParams layoutParams = new RelativeLayout.LayoutParams(-1, -1);
        if (str.isEmpty()) {
            layoutParams.leftMargin = (int) (rect.height() * f2);
            layoutParams.topMargin = (int) (rect.height() * 0.1d);
            layoutParams.width = (int) (((rect.width() * f) - (rect.height() * f3)) - layoutParams.leftMargin);
            layoutParams.height = (int) (rect.height() * 0.8d);
        } else {
            layoutParams.leftMargin = (int) (rect.height() * 1.1d);
            layoutParams.topMargin = (int) (rect.height() * 0.1d);
            layoutParams.width = (int) (((rect.width() * f) - layoutParams.leftMargin) - (rect.height() * f3));
            layoutParams.height = (int) (rect.height() * 0.8d);
        }
        relativeLayout.addView(textView, layoutParams);
    }

    protected void setListCheckLayoutParams(RelativeLayout relativeLayout, TextView textView, Rect rect, float f) {
        TreeNode treeNodeNode;
        if (this._node.get("stylelink").isEmpty()) {
            treeNodeNode = this._node;
        } else {
            treeNodeNode = UtilsApp.gsAppCfg().node(this._node.get("stylelink"));
        }
        String str = this._node.get("icon");
        float f2 = this._node.getFloat("offset");
        float f3 = treeNodeNode.has("style.label.margin_left") ? treeNodeNode.getFloat("style.label.margin_left") : 0.0f;
        float f4 = treeNodeNode.has("style.label.margin_right") ? treeNodeNode.getFloat("style.label.margin_right") : 0.0f;
        float f5 = !treeNodeNode.get("label.align").equals("right") ? 1.0f : f;
        if (treeNodeNode.has("rate")) {
            f5 = treeNodeNode.getFloat("rate");
        }
        if (f2 > 0.001d) {
            f2 *= this._parent._iw;
        }
        RelativeLayout.LayoutParams layoutParams = new RelativeLayout.LayoutParams(-2, -2);
        if (str.isEmpty()) {
            layoutParams.leftMargin = (int) ((rect.height() * f3) + f2);
            layoutParams.topMargin = (int) (rect.height() * 0.05d);
            layoutParams.width = (int) (((rect.width() * f5) - layoutParams.leftMargin) - (rect.height() * f4));
            layoutParams.height = (int) (rect.height() * 0.9d);
        } else {
            layoutParams.leftMargin = (int) ((rect.height() * 1.1d) + f2);
            layoutParams.topMargin = (int) (rect.height() * 0.05d);
            layoutParams.width = (int) ((rect.width() * f5) - (rect.height() * 1.1f));
            layoutParams.height = (int) (rect.height() * 0.9d);
        }
        relativeLayout.addView(textView, layoutParams);
    }

    public void styleText(EditText editText) {
        TreeNode treeNodeNode;
        Typeface font;
        if (this._node.get("stylelink").isEmpty()) {
            treeNodeNode = this._node;
        } else {
            treeNodeNode = UtilsApp.gsAppCfg().node(this._node.get("stylelink"));
        }
        if (this.ih < 0.1d) {
            this.ih = (float) (this._prect.height() * 0.42667d);
        }
        if (treeNodeNode.get("style.text.enable").equals("0")) {
            editText.setEnabled(false);
        }
        String str = treeNodeNode.get("style.text.length");
        if (!str.isEmpty()) {
            editText.setFilters(new InputFilter[]{new InputFilter.LengthFilter(Integer.parseInt(str))});
        }
        String str2 = treeNodeNode.get("style.text.color");
        if (!str2.isEmpty()) {
            editText.setTextColor(DensityUtil.getRgb(str2));
        }
        if (treeNodeNode.get("style.text.strike").equals("1")) {
            editText.getPaint().setFlags(16);
        }
        if (treeNodeNode.get("style.text.underline").equals("1")) {
            editText.getPaint().setFlags(8);
        }
        if (treeNodeNode.get("style.text.bold").equals("1")) {
            editText.getPaint().setFlags(32);
        }
        if (!treeNodeNode.get("style.text.ems").isEmpty()) {
            editText.setPadding(DensityUtil.dip2px(editText.getContext(), treeNodeNode.getInt("style.text.ems")), 0, 0, 0);
        }
        String str3 = treeNodeNode.get("style.text.background");
        if (str3.equalsIgnoreCase("transparent")) {
            editText.setBackgroundResource(R.drawable.transparent);
        } else if (treeNodeNode.has("style.text.layer")) {
            editText.setBackground(DensityUtil.getLayerStatus(treeNodeNode.node("style.text.layer")));
        } else if (!str3.isEmpty()) {
            if (str3.charAt(0) == '@') {
                int draw = ResUtil.getDraw(str3);
                if (draw > 0) {
                    editText.setBackgroundResource(draw);
                }
            } else {
                editText.setBackground(ImageLoader.getDrawable(ConfigActivity.topActivity(), str3));
            }
        }
        String str4 = treeNodeNode.get("style.text.font");
        if (!str4.isEmpty() && (font = FontUtil.getFont(this._parent.getContext(), str4)) != null) {
            editText.setTypeface(font);
        }
        if (!this._node.get("maxlen").isEmpty()) {
            editText.setFilters(new InputFilter[]{new InputFilter.LengthFilter(this._node.getInt("maxlen"))});
        }
        if (!this._node.get("hint").isEmpty()) {
            editText.setHint(Lang.get(this._node.get("hint")));
        }
        String str5 = treeNodeNode.get("style.text.hintcolor");
        if (str5.isEmpty()) {
            return;
        }
        editText.setHintTextColor(DensityUtil.getRgb(str5));
    }

    public void styleFieldLabel(TextView textView) {
        TreeNode treeNodeNode;
        Typeface font;
        if (this._node.get("stylelink").isEmpty()) {
            treeNodeNode = this._node;
        } else {
            treeNodeNode = UtilsApp.gsAppCfg().node(this._node.get("stylelink"));
        }
        textView.setGravity(UtilsField.getTextAlignment(treeNodeNode.node("style.text")));
        if (treeNodeNode.get("style.text.size").isEmpty()) {
            textView.setTextSize(1, DensityUtil.px2dip(this._parent.getContext(), this.ih) * 0.38f);
        } else if (treeNodeNode.getDouble("style.text.size") < 1.0d) {
            textView.setTextSize((float) (DensityUtil.px2dip(this._parent.getContext(), this.ih) * treeNodeNode.getDouble("style.text.size")));
        } else {
            textView.setTextSize(1, DensityUtil.px2dip(this._parent.getContext(), treeNodeNode.getFloat("style.text.size")));
        }
        String str = treeNodeNode.get("style.text.color");
        if (!str.isEmpty()) {
            textView.setTextColor(DensityUtil.getRgb(str));
        } else {
            textView.setTextColor(this._parent.getContext().getResources().getColor(android.R.color.black));
        }
        String str2 = treeNodeNode.get("style.text.hintcolor");
        if (!str2.isEmpty()) {
            textView.setHintTextColor(DensityUtil.getRgb(str2));
        } else {
            textView.setHintTextColor(DensityUtil.getRgb("BEBEBE"));
        }
        if (treeNodeNode.get("style.text.strike").equals("1")) {
            textView.getPaint().setFlags(16);
        }
        if (treeNodeNode.get("style.text.underline").equals("1")) {
            textView.getPaint().setFlags(8);
        }
        if (treeNodeNode.get("style.text.bold").equals("1")) {
            textView.getPaint().setFlags(32);
        }
        String str3 = treeNodeNode.get("style.text.font");
        if (!str3.isEmpty() && (font = FontUtil.getFont(this._parent.getContext(), str3)) != null) {
            textView.setTypeface(font);
        }
        String str4 = treeNodeNode.get("style.text.background");
        if (!str4.isEmpty()) {
            textView.setBackground(ImageLoader.getDrawable(textView.getContext(), str4));
        } else if (treeNodeNode.has("style.text.layer")) {
            textView.setBackground(DensityUtil.getLayer(treeNodeNode.node("style.text.layer")));
        }
        if (treeNodeNode.get("style.text.ems").isEmpty()) {
            return;
        }
        textView.setPadding(DensityUtil.dip2px(textView.getContext(), treeNodeNode.getInt("style.text.ems")), 0, 0, 0);
    }

    protected void setListTextLayoutParams(RelativeLayout relativeLayout, View view, Rect rect, float f) {
        TreeNode treeNodeNode;
        String str = this._node.get("icon");
        this._node.get("arrow");
        if (this._node.get("stylelink").isEmpty()) {
            treeNodeNode = this._node;
        } else {
            treeNodeNode = UtilsApp.gsAppCfg().node(this._node.get("stylelink"));
        }
        RelativeLayout.LayoutParams layoutParams = new RelativeLayout.LayoutParams(-2, -2);
        if (treeNodeNode.has("style.label.margin_left")) {
            treeNodeNode.getFloat("style.label.margin_left");
        }
        if (treeNodeNode.has("style.label.margin_right")) {
            treeNodeNode.getFloat("style.label.margin_right");
        }
        float f2 = UtilsApp.gsAppCfg.getFloat("widget.root.style.rate");
        if (f2 <= 0.001d || f >= f2) {
            if (treeNodeNode.has("rate")) {
                f = treeNodeNode.getFloat("rate");
            }
            f2 = ((double) f) < 0.01d ? (this.ih / this.iw) * 0.5f : f;
        }
        layoutParams.leftMargin = (int) (rect.width() * f2);
        layoutParams.topMargin = (int) (rect.height() * 0.1d);
        layoutParams.width = (int) ((rect.width() * (1.0f - f2)) - (rect.height() * 0.8d));
        layoutParams.height = (int) (rect.height() * 0.8d);
        if (!str.isEmpty()) {
            layoutParams.leftMargin = (int) (layoutParams.leftMargin + (rect.height() * 1.1d));
            layoutParams.width = (int) ((rect.width() - (rect.height() * 0.8d)) - layoutParams.leftMargin);
        }
        relativeLayout.addView(view, layoutParams);
    }

    public static void styleButton2(final TreeNode treeNode, final Button button) {
        if (treeNode.has("style.button")) {
            treeNode.getFloat("style.text.scale");
            String str = treeNode.get("style.button.color");
            if (!str.isEmpty()) {
                button.setTextColor(DensityUtil.getRgb(str));
            }
        }
        String str2 = treeNode.get("style.button.align");
        if (str2.equals("left")) {
            button.setTextAlignment(2);
        } else if (str2.equals("right")) {
            button.setTextAlignment(3);
        }
        String str3 = treeNode.get("style.button.background");
        if (str3.equalsIgnoreCase("transparent")) {
            button.setBackgroundResource(R.drawable.transparent);
            return;
        }
        if (!str3.isEmpty()) {
            if (str3.charAt(0) == '@') {
                int draw = ResUtil.getDraw(str3);
                if (draw > 0) {
                    button.setBackgroundResource(draw);
                    return;
                }
                return;
            }
            button.setBackground(ImageLoader.getDrawable(ConfigActivity.topActivity(), str3));
            return;
        }
        if (treeNode.has("style.button.layer")) {
            button.setBackground(DensityUtil.getLayerStatus(treeNode.node("style.button.layer")));
            return;
        }
        if (treeNode.has("style.layer")) {
            button.setBackground(DensityUtil.getLayerStatus(treeNode.node("style.layer")));
        } else {
            if (treeNode.get("status.normal").isEmpty()) {
                return;
            }
            button.setBackground(ImageLoader.getDrawable(button.getContext(), treeNode.get("status.normal")));
            button.setOnTouchListener(new View.OnTouchListener() { // from class: com.hyll.ViewCreator.IViewCreator.2
                @Override // android.view.View.OnTouchListener
                public boolean onTouch(View view, MotionEvent motionEvent) {
                    if (motionEvent.getAction() == 0 || motionEvent.getAction() == 11 || motionEvent.getAction() == 9 || motionEvent.getAction() == 2) {
                        if (treeNode.get("status.normal").isEmpty()) {
                            return false;
                        }
                        Button button2 = button;
                        button2.setBackground(ImageLoader.getDrawable(button2.getContext(), treeNode.get("status.selected")));
                        return false;
                    }
                    Button button3 = button;
                    button3.setBackground(ImageLoader.getDrawable(button3.getContext(), treeNode.get("status.normal")));
                    return false;
                }
            });
        }
    }

    public void styleButton(final Button button) {
        final TreeNode treeNodeNode;
        if (this._node.get("stylelink").isEmpty()) {
            treeNodeNode = this._node;
        } else {
            treeNodeNode = UtilsApp.gsAppCfg().node(this._node.get("stylelink"));
        }
        if (this.ih < 0.1d) {
            this.ih = this._prect.height();
        }
        button.setAllCaps(false);
        if (treeNodeNode.has("style.button")) {
            float f = treeNodeNode.getFloat("style.text.scale");
            if (f > 0.01d) {
                button.setTextSize(DensityUtil.px2dip(this._parent.getContext(), this.ih) * f);
            }
            String str = treeNodeNode.get("style.button.color");
            if (!str.isEmpty()) {
                button.setTextColor(DensityUtil.getRgb(str));
            }
        }
        if (treeNodeNode.getFloat("style.button.size") > 0.0f) {
            button.setTextSize(DensityUtil.px2dip(this._parent.getContext(), this.ih) * treeNodeNode.getFloat("style.button.size"));
        } else {
            button.setTextSize((float) (DensityUtil.px2dip(this._parent.getContext(), this.ih) * 0.32d));
        }
        String str2 = treeNodeNode.get("style.button.align");
        if (str2.equals("left")) {
            button.setTextAlignment(2);
        } else if (str2.equals("right")) {
            button.setTextAlignment(3);
        }
        if (treeNodeNode.get("style.button.strike").equals("1")) {
            button.getPaint().setFlags(16);
        }
        if (treeNodeNode.get("style.button.underline").equals("1")) {
            button.getPaint().setFlags(8);
        }
        if (treeNodeNode.get("style.button.bold").equals("1")) {
            button.getPaint().setFlags(32);
        }
        String str3 = treeNodeNode.get("style.button.background");
        if (str3.equalsIgnoreCase("transparent")) {
            button.setBackgroundResource(R.drawable.transparent);
        } else if (!str3.isEmpty()) {
            if (str3.charAt(0) == '@') {
                int draw = ResUtil.getDraw(str3);
                if (draw > 0) {
                    button.setBackgroundResource(draw);
                }
            } else {
                button.setBackground(ImageLoader.getDrawable(ConfigActivity.topActivity(), str3));
            }
        } else if (treeNodeNode.has("style.button.layer")) {
            button.setBackground(DensityUtil.getLayerStatus(treeNodeNode.node("style.button.layer")));
        } else if (treeNodeNode.has("style.layer")) {
            button.setBackground(DensityUtil.getLayerStatus(treeNodeNode.node("style.layer")));
        } else if (!treeNodeNode.get("status.normal").isEmpty()) {
            button.setBackground(ImageLoader.getDrawable(button.getContext(), treeNodeNode.get("status.normal")));
            button.setOnTouchListener(new View.OnTouchListener() { // from class: com.hyll.ViewCreator.IViewCreator.3
                @Override // android.view.View.OnTouchListener
                public boolean onTouch(View view, MotionEvent motionEvent) {
                    if (motionEvent.getAction() == 0 || motionEvent.getAction() == 11 || motionEvent.getAction() == 9 || motionEvent.getAction() == 2) {
                        if (treeNodeNode.get("status.normal").isEmpty()) {
                            return false;
                        }
                        Button button2 = button;
                        button2.setBackground(ImageLoader.getDrawable(button2.getContext(), treeNodeNode.get("status.selected")));
                        return false;
                    }
                    Button button3 = button;
                    button3.setBackground(ImageLoader.getDrawable(button3.getContext(), treeNodeNode.get("status.normal")));
                    return false;
                }
            });
        }
        button.setGravity(UtilsField.getTextAlignment(treeNodeNode.node("style.button"), 17));
    }

    public void styleSmallButton(final Button button) {
        final TreeNode treeNodeNode;
        if (this._node.get("stylelink").isEmpty()) {
            treeNodeNode = this._node;
        } else {
            treeNodeNode = UtilsApp.gsAppCfg().node(this._node.get("stylelink"));
        }
        if (this.ih < 0.1d) {
            this.ih = this._prect.height();
        }
        button.setAllCaps(false);
        float f = treeNodeNode.getFloat("style.button.scale");
        if (f > 0.01d) {
            button.setTextSize(DensityUtil.px2dip(this._parent.getContext(), this.ih) * f);
        }
        String str = treeNodeNode.get("style.button.color");
        if (!str.isEmpty()) {
            button.setTextColor(DensityUtil.getRgb(str));
        }
        if (treeNodeNode.getFloat("style.button.size") > 0.0f) {
            button.setTextSize(DensityUtil.px2dip(this._parent.getContext(), this.ih) * treeNodeNode.getFloat("style.button.size"));
        } else {
            button.setTextSize((float) (DensityUtil.px2dip(this._parent.getContext(), this.ih) * 0.28d));
        }
        String str2 = treeNodeNode.get("style.button.background");
        if (str2.equalsIgnoreCase("transparent")) {
            button.setBackgroundResource(R.drawable.transparent);
            return;
        }
        if (!str2.isEmpty()) {
            if (str2.charAt(0) == '@') {
                int draw = ResUtil.getDraw(str2);
                if (draw > 0) {
                    button.setBackgroundResource(draw);
                    return;
                }
                return;
            }
            button.setBackground(ImageLoader.getDrawable(ConfigActivity.topActivity(), str2));
            return;
        }
        if (treeNodeNode.has("style.button.layer")) {
            button.setBackground(DensityUtil.getLayerStatus(treeNodeNode.node("style.button.layer")));
            return;
        }
        if (!treeNodeNode.get("style.button.status.normal").isEmpty()) {
            button.setBackground(ImageLoader.getDrawable(button.getContext(), treeNodeNode.get("style.button.status.normal")));
            button.setOnTouchListener(new View.OnTouchListener() { // from class: com.hyll.ViewCreator.IViewCreator.4
                @Override // android.view.View.OnTouchListener
                public boolean onTouch(View view, MotionEvent motionEvent) {
                    if (motionEvent.getAction() == 0 || motionEvent.getAction() == 11 || motionEvent.getAction() == 9 || motionEvent.getAction() == 2) {
                        if (treeNodeNode.get("status.normal").isEmpty()) {
                            return false;
                        }
                        Button button2 = button;
                        button2.setBackground(ImageLoader.getDrawable(button2.getContext(), treeNodeNode.get("style.button.status.selected")));
                        return false;
                    }
                    Button button3 = button;
                    button3.setBackground(ImageLoader.getDrawable(button3.getContext(), treeNodeNode.get("style.button.status.normal")));
                    return false;
                }
            });
        } else if (this._node.get("type").indexOf("scan") >= 0) {
            button.setBackground(ImageLoader.getDrawable(ConfigActivity.topActivity(), "images/scan.png"));
        } else {
            button.setBackgroundResource(R.drawable.btn_blue_rect_selector);
        }
    }

    protected void setListTextBottomLayout(RelativeLayout relativeLayout, View view, Button button, Rect rect, float f) {
        TreeNode treeNodeNode;
        String str = this._node.get("icon");
        this._node.get("arrow");
        if (this._node.get("stylelink").isEmpty()) {
            treeNodeNode = this._node;
        } else {
            treeNodeNode = UtilsApp.gsAppCfg().node(this._node.get("stylelink"));
        }
        if (treeNodeNode.has("style.label.margin_left")) {
            treeNodeNode.getFloat("style.label.margin_left");
        }
        if (treeNodeNode.has("style.label.margin_right")) {
            treeNodeNode.getFloat("style.label.margin_right");
        }
        float f2 = UtilsApp.gsAppCfg.getFloat("widget.root.style.rate");
        if (f2 <= 0.001d || f >= f2) {
            float f3 = treeNodeNode.has("rate") ? treeNodeNode.getFloat("rate") : f;
            f2 = ((double) f3) < 0.01d ? 0.5f * (this.ih / this.iw) : f3;
        }
        RelativeLayout.LayoutParams layoutParams = new RelativeLayout.LayoutParams(-2, -2);
        layoutParams.leftMargin = (int) (rect.width() * f2);
        layoutParams.topMargin = (int) (rect.height() * 0.1d);
        layoutParams.width = (int) ((rect.width() * (1.0f - f2)) - rect.height());
        layoutParams.height = (int) (rect.height() * 0.8d);
        if (!str.isEmpty()) {
            layoutParams.leftMargin = (int) (layoutParams.leftMargin + (rect.height() * 1.1d));
            layoutParams.width = (int) ((rect.width() - (rect.height() * 0.8d)) - layoutParams.leftMargin);
        }
        RelativeLayout.LayoutParams layoutParams2 = new RelativeLayout.LayoutParams(-1, -1);
        layoutParams2.leftMargin = layoutParams.leftMargin + layoutParams.width + 1;
        layoutParams2.topMargin = (int) (rect.top + (rect.height() * 0.1d));
        int iHeight = (int) (rect.height() * 0.8d);
        layoutParams2.height = iHeight;
        layoutParams2.width = iHeight;
        relativeLayout.addView(view, layoutParams);
        relativeLayout.addView(button, layoutParams2);
    }

    protected void setListTextBottomLayout(RelativeLayout relativeLayout, View view, Button button, Rect rect, float f, float f2) {
        TreeNode treeNodeNode;
        String str = this._node.get("icon");
        this._node.get("arrow");
        if (this._node.get("stylelink").isEmpty()) {
            treeNodeNode = this._node;
        } else {
            treeNodeNode = UtilsApp.gsAppCfg().node(this._node.get("stylelink"));
        }
        RelativeLayout.LayoutParams layoutParams = new RelativeLayout.LayoutParams(-2, -2);
        if (treeNodeNode.has("style.label.margin_left")) {
            treeNodeNode.getFloat("style.label.margin_left");
        }
        if (treeNodeNode.has("style.label.margin_right")) {
            treeNodeNode.getFloat("style.label.margin_right");
        }
        float f3 = UtilsApp.gsAppCfg.getFloat("widget.root.style.rate");
        if (f3 <= 0.001d || f >= f3) {
            float f4 = treeNodeNode.has("rate") ? treeNodeNode.getFloat("rate") : f;
            f3 = ((double) f4) < 0.01d ? 0.5f * (this.ih / this.iw) : f4;
        }
        layoutParams.leftMargin = (int) (rect.width() * f3);
        layoutParams.topMargin = (int) (rect.height() * 0.1d);
        layoutParams.width = (int) (((rect.width() * (1.0f - f3)) - (rect.height() * 0.08d)) - (rect.height() * f2));
        layoutParams.height = (int) (rect.height() * 0.9d);
        if (!str.isEmpty()) {
            layoutParams.leftMargin = (int) (layoutParams.leftMargin + (rect.height() * 1.1d));
            layoutParams.width = (int) (((rect.width() - (rect.height() * 0.08d)) - layoutParams.leftMargin) - (rect.height() * f2));
        }
        RelativeLayout.LayoutParams layoutParams2 = new RelativeLayout.LayoutParams(-1, -1);
        layoutParams2.leftMargin = layoutParams.leftMargin + layoutParams.width + 1;
        layoutParams2.topMargin = (int) (rect.height() * 0.1d);
        layoutParams2.height = (int) (rect.height() * 0.9f);
        layoutParams2.width = (int) (rect.height() * (f2 - 0.1d));
        relativeLayout.addView(view, layoutParams);
        relativeLayout.addView(button, layoutParams2);
    }

    public void styleSeparator(RelativeLayout relativeLayout, Rect rect) {
        TreeNode treeNodeNode;
        if (this._node.get("stylelink").isEmpty()) {
            treeNodeNode = this._node;
        } else {
            treeNodeNode = UtilsApp.gsAppCfg().node(this._node.get("stylelink"));
        }
        String str = this._node.get("icon");
        float f = treeNodeNode.has("style.label.margin_left") ? treeNodeNode.getFloat("style.label.margin_left") : 0.2f;
        if (treeNodeNode.has("style.label.margin_right")) {
            treeNodeNode.getFloat("style.label.margin_right");
        }
        if (treeNodeNode.get("separator.enable").compareTo("1") == 0) {
            View view = new View(this._parent.getContext());
            String str2 = treeNodeNode.get("separator.color");
            if (!str2.isEmpty()) {
                view.setBackgroundColor(DensityUtil.getRgb(str2));
            } else {
                view.setBackgroundColor(this._parent.getResources().getColor(R.color.devide_line));
            }
            RelativeLayout.LayoutParams layoutParams = new RelativeLayout.LayoutParams(-2, -2);
            if (str.isEmpty()) {
                if (treeNodeNode.get("separator.full").equals("1")) {
                    layoutParams.leftMargin = 0;
                } else {
                    layoutParams.leftMargin = (int) (rect.height() * f);
                }
            } else {
                layoutParams.leftMargin = (int) (rect.height() * 1.1d);
            }
            layoutParams.topMargin = rect.height() - 2;
            layoutParams.width = rect.width() - layoutParams.leftMargin;
            layoutParams.height = 2;
            relativeLayout.addView(view, layoutParams);
        }
    }

    public static void styleBackground(TreeNode treeNode, View view) {
        if (!treeNode.get("stylelink").isEmpty()) {
            treeNode = UtilsApp.gsAppCfg().node(treeNode.get("stylelink"));
        }
        String str = treeNode.get("style.background.image");
        if (str.equalsIgnoreCase("transparent")) {
            view.setBackgroundResource(R.drawable.transparent);
            return;
        }
        if (!str.isEmpty()) {
            if (str.charAt(0) == '@') {
                int draw = ResUtil.getDraw(str);
                if (draw > 0) {
                    view.setBackgroundResource(draw);
                    return;
                }
                return;
            }
            view.setBackground(ImageLoader.getDrawable(ConfigActivity.topActivity(), str));
            return;
        }
        if (treeNode.has("style.background.color")) {
            view.setBackgroundColor(DensityUtil.getRgb(treeNode.get("style.background.color")));
        } else if (treeNode.has("style.layer")) {
            view.setBackground(DensityUtil.getLayerStatus(treeNode.node("style.layer")));
        }
    }

    public void styleBackground(View view) {
        TreeNode treeNodeNode;
        if (this._node.get("stylelink").isEmpty()) {
            treeNodeNode = this._node;
        } else {
            treeNodeNode = UtilsApp.gsAppCfg().node(this._node.get("stylelink"));
        }
        String str = treeNodeNode.get("style.background.image");
        if (str.equalsIgnoreCase("transparent")) {
            view.setBackgroundResource(R.drawable.transparent);
            return;
        }
        if (!str.isEmpty()) {
            if (str.charAt(0) == '@') {
                int draw = ResUtil.getDraw(str);
                if (draw > 0) {
                    view.setBackgroundResource(draw);
                    return;
                }
                return;
            }
            view.setBackground(ImageLoader.getDrawable(ConfigActivity.topActivity(), str));
            return;
        }
        if (treeNodeNode.has("style.background.color")) {
            view.setBackgroundColor(DensityUtil.getRgb(treeNodeNode.get("style.background.color")));
            view.setBackground(DensityUtil.getLayerStatus(treeNodeNode.node("style.layer")));
        } else if (treeNodeNode.has("style.layer")) {
            view.setBackground(DensityUtil.getLayerStatus(treeNodeNode.node("style.layer")));
        }
    }

    public void styleListBackground(View view, Rect rect) {
        TreeNode treeNodeNode;
        if (this._node.get("stylelink").isEmpty()) {
            treeNodeNode = this._node;
        } else {
            treeNodeNode = UtilsApp.gsAppCfg().node(this._node.get("stylelink"));
        }
        String str = treeNodeNode.get("style.background.image");
        if (str.equalsIgnoreCase("transparent")) {
            view.setBackgroundResource(R.drawable.transparent);
            return;
        }
        if (!str.isEmpty()) {
            if (str.charAt(0) == '@') {
                int draw = ResUtil.getDraw(str);
                if (draw > 0) {
                    view.setBackgroundResource(draw);
                    return;
                }
                return;
            }
            view.setBackground(ImageLoader.getDrawable(ConfigActivity.topActivity(), str));
            return;
        }
        if (treeNodeNode.has("style.background.color")) {
            view.setBackgroundColor(DensityUtil.getRgb(treeNodeNode.get("style.background.color")));
            view.setBackground(DensityUtil.getLayerStatus(treeNodeNode.node("style.layer")));
        } else if (treeNodeNode.has("style.layer")) {
            view.setBackground(DensityUtil.getLayerStatus(treeNodeNode.node("style.layer")));
        }
    }

    public void addListIcon(RelativeLayout relativeLayout, Rect rect) {
        TreeNode treeNodeNode;
        if (this._node.get("stylelink").isEmpty()) {
            treeNodeNode = this._node;
        } else {
            treeNodeNode = UtilsApp.gsAppCfg().node(this._node.get("stylelink"));
        }
        String str = this._node.get("icon");
        int iWidth = treeNodeNode.getFloat("offset") > 0.0f ? (int) (rect.width() * treeNodeNode.getFloat("offset")) : 0;
        if (str.isEmpty()) {
            return;
        }
        ImageView imageView = new ImageView(this._parent.getContext());
        RelativeLayout.LayoutParams layoutParams = new RelativeLayout.LayoutParams(-2, -2);
        layoutParams.leftMargin = ((int) (rect.height() * 0.2d)) + iWidth;
        layoutParams.topMargin = (int) (rect.height() * 0.1f);
        layoutParams.width = (int) (rect.height() * 0.8f);
        layoutParams.height = (int) (rect.height() * 0.8f);
        imageView.setImageBitmap(ImageLoader.getBitmap(this._parent.getContext(), str));
        relativeLayout.addView(imageView, layoutParams);
    }

    public void addListArrow(RelativeLayout relativeLayout, Rect rect) {
        TreeNode treeNodeNode;
        if (this._node.get("stylelink").isEmpty()) {
            treeNodeNode = this._node;
        } else {
            treeNodeNode = UtilsApp.gsAppCfg().node(this._node.get("stylelink"));
        }
        String str = treeNodeNode.get("arrow");
        double d = (treeNodeNode.get("style.label.size").isEmpty() || treeNodeNode.getDouble("style.label.size") >= 1.0d) ? 0.5d : treeNodeNode.getDouble("style.label.size");
        if (str.isEmpty()) {
            return;
        }
        this._arrow = new ImageView(this._parent.getContext());
        RelativeLayout.LayoutParams layoutParams = new RelativeLayout.LayoutParams(-2, -2);
        layoutParams.leftMargin = (int) (rect.width() - (rect.height() * 0.7d));
        layoutParams.topMargin = (int) ((rect.height() * (1.0d - d)) / 2.0d);
        layoutParams.width = (int) (rect.height() * d);
        layoutParams.height = (int) (rect.height() * d);
        this._arrow.setImageBitmap(ImageLoader.getBitmap(this._parent.getContext(), str));
        relativeLayout.addView(this._arrow, layoutParams);
    }

    protected void resetRect(Button button, TreeNode treeNode, MyRelativeLayout myRelativeLayout, Rect rect, RelativeLayout.LayoutParams layoutParams) {
        int iDip2px;
        int i = myRelativeLayout._ih;
        int i2 = myRelativeLayout._iw;
        float fWidth = treeNode.getFloat("offset");
        TreeNode treeNodeNode = treeNode.node("align");
        String str = treeNodeNode.get(UnLockController.MODE);
        double d = fWidth;
        if (d <= 0.97d) {
            if (d < 0.001d) {
                fWidth = rect.width() * 0.15f;
            } else {
                fWidth *= rect.width();
            }
        }
        if (str.isEmpty()) {
            layoutParams.leftMargin = (int) (rect.left + fWidth);
            layoutParams.topMargin = rect.top;
            layoutParams.width = (int) (rect.width() - (fWidth * 2.0f));
            layoutParams.height = (int) (rect.height() * 0.99f);
            return;
        }
        if (str.equals("left")) {
            if (treeNodeNode.getFloat("height") < 0.1d) {
                int i3 = rect.bottom;
            }
            float f = treeNodeNode.getFloat("scale");
            treeNodeNode.getFloat("marginTop");
            layoutParams.leftMargin = (int) treeNodeNode.getFloat("marginLeft");
            layoutParams.rightMargin = treeNodeNode.getInt("marginRight");
            layoutParams.topMargin = rect.top;
            layoutParams.width = (int) (rect.width() * f);
            layoutParams.height = rect.height();
            return;
        }
        if (str.equals("right")) {
            if (treeNodeNode.getFloat("height") < 0.1d) {
                int i4 = rect.bottom;
            }
            float f2 = treeNodeNode.getFloat("scale");
            treeNodeNode.getFloat("marginTop");
            layoutParams.leftMargin = (int) ((i2 - treeNodeNode.getFloat("marginRight")) - (rect.width() * f2));
            layoutParams.rightMargin = treeNodeNode.getInt("marginRight");
            layoutParams.topMargin = rect.top;
            layoutParams.width = (int) (rect.right * f2);
            layoutParams.height = rect.height();
            return;
        }
        if (str.equals("leftBottom")) {
            if (treeNodeNode.getFloat("height") < 0.1d) {
                int i5 = rect.bottom;
            }
            float f3 = treeNodeNode.getFloat("scale");
            float f4 = (i - treeNodeNode.getFloat("marginBottom")) - rect.height();
            layoutParams.leftMargin = (int) treeNodeNode.getFloat("marginLeft");
            layoutParams.rightMargin = treeNodeNode.getInt("marginRight");
            layoutParams.topMargin = (int) f4;
            layoutParams.width = (int) (rect.width() * f3);
            layoutParams.height = rect.height();
            return;
        }
        if (str.equals("rightBotton") || str.equals("rightBottom")) {
            float fDip2px = DensityUtil.dip2px(myRelativeLayout.getContext(), treeNodeNode.getFloat("height"));
            if (fDip2px < 0.1d) {
                fDip2px = rect.bottom;
            }
            float f5 = treeNodeNode.getFloat("scale");
            float f6 = (i - treeNodeNode.getFloat("marginBottom")) - fDip2px;
            layoutParams.leftMargin = (int) ((i2 - treeNodeNode.getFloat("marginRight")) - (rect.width() * f5));
            layoutParams.rightMargin = treeNodeNode.getInt("marginRight");
            layoutParams.topMargin = (int) f6;
            layoutParams.width = (int) (rect.width() * f5);
            layoutParams.height = (int) fDip2px;
            button.setTextAlignment(6);
            return;
        }
        if (str.equals("centerBotton")) {
            float f7 = treeNodeNode.getFloat("height");
            if (f7 < 0.1d) {
                iDip2px = rect.height();
            } else {
                iDip2px = DensityUtil.dip2px(myRelativeLayout.getContext(), f7);
            }
            float f8 = iDip2px;
            float f9 = treeNodeNode.getFloat("scale");
            float f10 = (i - treeNodeNode.getFloat("marginBottom")) - f8;
            layoutParams.leftMargin = (int) ((i2 - (rect.width() * f9)) / 2.0f);
            layoutParams.topMargin = (int) f10;
            layoutParams.width = (int) (rect.width() * f9);
            layoutParams.height = (int) f8;
        }
    }

    public int create(int i, MyRelativeLayout myRelativeLayout, TreeNode treeNode, Rect rect, float f) {
        this._parent = myRelativeLayout;
        this._vidx = i;
        return -1;
    }

    public void setId(String str) {
        this._id = str;
    }

    public String getId() {
        return this._id;
    }

    public void setTrans(String str) {
        if (str.isEmpty()) {
            return;
        }
        this._trans = str;
    }

    public String getTrans() {
        return this._trans;
    }

    public View getView() {
        return this._gv;
    }

    public TextView getTextView() {
        return this._text;
    }

    public static void showKeyBoard(final EditText editText) {
        if (editText != null) {
            editText.setFocusable(true);
            editText.setFocusableInTouchMode(true);
            editText.requestFocus();
            new Timer().schedule(new TimerTask() { // from class: com.hyll.ViewCreator.IViewCreator.5
                @Override // java.util.TimerTask, java.lang.Runnable
                public void run() {
                    try {
                        ((InputMethodManager) editText.getContext().getSystemService("input_method")).showSoftInput(editText, 0);
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                }
            }, 300L);
        }
    }

    public void setActions(View view) {
        if (this._node.get("clickable").equals("1")) {
            view.setClickable(true);
            view.setOnClickListener(new View.OnClickListener() { // from class: com.hyll.ViewCreator.IViewCreator.6
                @Override // android.view.View.OnClickListener
                public void onClick(View view2) {
                    CmdHelper.viewAction(IViewCreator.this._vidx, IViewCreator.this._widget, IViewCreator.this._node, null, IViewCreator.this._trans + IViewCreator.this._node.get("trans_subfix"));
                }
            });
        }
        if (this._node.has("longclick")) {
            view.setLongClickable(true);
            view.setOnLongClickListener(new View.OnLongClickListener() { // from class: com.hyll.ViewCreator.IViewCreator.7
                @Override // android.view.View.OnLongClickListener
                public boolean onLongClick(View view2) {
                    CmdHelper.viewAction(IViewCreator.this._vidx, IViewCreator.this._widget, IViewCreator.this._node.node("longclick"), null, IViewCreator.this._trans + IViewCreator.this._node.get("trans_subfix"));
                    return false;
                }
            });
        }
    }

    protected class MyClickSpan extends ClickableSpan {
        String _url;

        public MyClickSpan(String str) {
            this._url = str;
        }

        @Override // android.text.style.ClickableSpan, android.text.style.CharacterStyle
        public void updateDrawState(TextPaint textPaint) {
            textPaint.setUnderlineText(false);
            super.updateDrawState(textPaint);
        }

        @Override // android.text.style.ClickableSpan
        public void onClick(View view) {
            IViewCreator.this.createLoadingDialog(this._url);
        }
    }

    public Dialog createLoadingDialog(String str) {
        View viewInflate = LayoutInflater.from(ConfigActivity.topActivity()).inflate(R.layout.dialog_privacy, (ViewGroup) null);
        RelativeLayout relativeLayout = (RelativeLayout) viewInflate.findViewById(R.id.dialog_view);
        Button button = (Button) viewInflate.findViewById(R.id.ok);
        Button button2 = (Button) viewInflate.findViewById(R.id.cancel);
        WebView webView = (WebView) viewInflate.findViewById(R.id.webview);
        ViewGroup.LayoutParams layoutParams = webView.getLayoutParams();
        layoutParams.height = (int) (MainActivity._app_height * 0.7f);
        layoutParams.width = -1;
        webView.setLayoutParams(layoutParams);
        if (str.equals(NotificationCompat.CATEGORY_SERVICE)) {
            String str2 = UtilsApp.gsAppCfg().get("widget.agreement.service");
            if (str2.isEmpty()) {
                str2 = "http://d.zxy268.com/app/common/" + Lang.get("lang.sys.language.code") + "/service.html";
            }
            webView.loadUrl(str2);
        } else if (str.equals("other")) {
            webView.loadUrl(this._node.get("other_url"));
        } else {
            String str3 = UtilsApp.gsAppCfg().get("widget.agreement.privacy");
            if (str3.isEmpty()) {
                str3 = "http://d.zxy268.com/app/common/" + Lang.get("lang.sys.language.code") + "/privacy.html";
            }
            webView.loadUrl(str3);
        }
        int i = this._node.getInt("locktime");
        this._delay = i;
        if (i < 6) {
            this._delay = 6;
        }
        button2.setText(Lang.get("lang.web.privacy.cancel"));
        if (this._node.get("agreement").equals("1")) {
            button.setText(Lang.get("lang.web.privacy.ok"));
            button2.setEnabled(false);
            button2.setVisibility(8);
            button.setTextColor(SupportMenu.CATEGORY_MASK);
        } else {
            button.setText(Lang.get("lang.web.privacy.ok") + "(" + this._delay + ")");
            button.setEnabled(false);
            webView.setWebViewClient(new AnonymousClass8(button));
        }
        Dialog dialog = new Dialog(ConfigActivity.topActivity(), R.style.loading_dialog);
        this.loadingDialog = dialog;
        dialog.setCancelable(false);
        this.loadingDialog.setCanceledOnTouchOutside(false);
        this.loadingDialog.setContentView(relativeLayout, new RelativeLayout.LayoutParams(-1, -1));
        Window window = this.loadingDialog.getWindow();
        WindowManager.LayoutParams attributes = window.getAttributes();
        attributes.width = -1;
        attributes.height = -2;
        window.setGravity(17);
        window.setAttributes(attributes);
        window.setWindowAnimations(R.style.PopWindowAnimStyle);
        button.setOnClickListener(new View.OnClickListener() { // from class: com.hyll.ViewCreator.IViewCreator.9
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                IViewCreator.this.loadingDialog.dismiss();
            }
        });
        button2.setOnClickListener(new View.OnClickListener() { // from class: com.hyll.ViewCreator.IViewCreator.10
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                IViewCreator.this.loadingDialog.dismiss();
            }
        });
        ConfigActivity.topActivity().runOnUiThread(new Runnable() { // from class: com.hyll.ViewCreator.IViewCreator.11
            @Override // java.lang.Runnable
            public void run() {
                IViewCreator.this.loadingDialog.show();
            }
        });
        return this.loadingDialog;
    }

    /* renamed from: com.hyll.ViewCreator.IViewCreator$8, reason: invalid class name */
    class AnonymousClass8 extends WebViewClient {
        final /* synthetic */ Button val$ok;

        AnonymousClass8(Button button) {
            this.val$ok = button;
        }

        @Override // android.webkit.WebViewClient
        public void onPageFinished(WebView webView, String str) {
            super.onPageFinished(webView, str);
            final Timer timer = new Timer();
            timer.schedule(new TimerTask() { // from class: com.hyll.ViewCreator.IViewCreator.8.1
                @Override // java.util.TimerTask, java.lang.Runnable
                public void run() {
                    IViewCreator iViewCreator = IViewCreator.this;
                    iViewCreator._delay--;
                    if (IViewCreator.this._delay > 0) {
                        MainActivity._mainAct.runOnUiThread(new Runnable() { // from class: com.hyll.ViewCreator.IViewCreator.8.1.1
                            @Override // java.lang.Runnable
                            public void run() {
                                AnonymousClass8.this.val$ok.setText(Lang.get("lang.web.privacy.ok") + "(" + IViewCreator.this._delay + ")");
                            }
                        });
                    } else {
                        MainActivity._mainAct.runOnUiThread(new Runnable() { // from class: com.hyll.ViewCreator.IViewCreator.8.1.2
                            @Override // java.lang.Runnable
                            public void run() {
                                AnonymousClass8.this.val$ok.setText(Lang.get("lang.web.privacy.ok"));
                                AnonymousClass8.this.val$ok.setEnabled(true);
                                AnonymousClass8.this.val$ok.setTextColor(SupportMenu.CATEGORY_MASK);
                            }
                        });
                        timer.cancel();
                    }
                }
            }, 1000L, 1000L);
        }
    }
}
