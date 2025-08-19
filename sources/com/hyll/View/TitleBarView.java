package com.hyll.View;

import android.content.Context;
import android.content.res.Resources;
import android.graphics.Rect;
import android.text.TextPaint;
import android.util.AttributeSet;
import android.view.MotionEvent;
import android.view.View;
import android.widget.ImageView;
import android.widget.RelativeLayout;
import android.widget.TextView;
import com.hyll.Cmd.CmdHelper;
import com.hyll.Cmd.SendAction;
import com.hyll.Controller.ConfigActivity;
import com.hyll.Controller.ConfigController;
import com.hyll.Controller.ControllerHelper;
import com.hyll.Controller.VeclListController;
import com.hyll.Utils.DensityUtil;
import com.hyll.Utils.ImageLoader;
import com.hyll.Utils.Lang;
import com.hyll.Utils.ScreenUtil;
import com.hyll.Utils.TreeNode;
import com.hyll.Utils.UtilsApp;
import com.hyll.Utils.UtilsField;
import com.hyll.ViewCreator.ViewHelper;
import com.hyll.ble.BLESend;
import com.hyll.ble.BluetoothControl;

/* loaded from: classes2.dex */
public class TitleBarView extends MyRelativeLayout {
    ImageView _bg;
    RelativeLayout _bgly;
    ImageView _btimg;
    TextView _btlab;
    public ImageView _btnLeft;
    public ImageView _btnRight;
    TreeNode _cfg;
    public ConfigController _ctrl;
    ImageView _gpsimg;
    TextView _gpslab;
    ImageView _gsmimg;
    TextView _gsmlab;
    TreeNode _lcfg;
    String _lfield;
    ImageView _logo;
    RelativeLayout.LayoutParams _pbtimg;
    RelativeLayout.LayoutParams _pgpsimg;
    RelativeLayout.LayoutParams _pgsmimg;
    RelativeLayout.LayoutParams _ptitle;
    TreeNode _rcfg;
    Rect _rect;
    ImageView _st;
    ImageView _stbg;
    String _stitle;
    ImageView _timg;
    TextView _title;
    float _topsp;
    public AutoFitTextView _txtLeft;
    public AutoFitTextView _txtRight;
    private VeclListController _vecllist;
    public TreeNode _widget;
    private Context mContext;

    public void reinitView(Rect rect) {
    }

    public TitleBarView(Context context) {
        super(context);
        this._lfield = "";
        this._stitle = "";
        this._topsp = 0.0f;
        this.mContext = context;
    }

    public TitleBarView(Context context, AttributeSet attributeSet) {
        super(context, attributeSet);
        this._lfield = "";
        this._stitle = "";
        this._topsp = 0.0f;
        this.mContext = context;
    }

    public void initView(Rect rect) {
        this._rect = new Rect(rect);
        if (this.mContext == null) {
            return;
        }
        RelativeLayout.LayoutParams layoutParams = new RelativeLayout.LayoutParams(-1, -1);
        if (ScreenUtil.showFullScreen()) {
            layoutParams.leftMargin = 0;
            layoutParams.topMargin = 0;
            layoutParams.width = rect.width();
            layoutParams.height = rect.height() + ConfigActivity._sttop;
            this._topsp = ConfigActivity._sttop;
        } else {
            layoutParams.leftMargin = 0;
            layoutParams.topMargin = 0;
            layoutParams.width = rect.width();
            layoutParams.height = rect.height();
        }
        ImageView imageView = new ImageView(getContext());
        this._bg = imageView;
        addView(imageView, layoutParams);
        if (ScreenUtil.showFullScreen()) {
            RelativeLayout.LayoutParams layoutParams2 = new RelativeLayout.LayoutParams(-1, -1);
            layoutParams2.leftMargin = 0;
            layoutParams2.topMargin = 0;
            layoutParams2.width = rect.width();
            layoutParams2.height = ConfigActivity._sttop;
            ImageView imageView2 = new ImageView(getContext());
            this._stbg = imageView2;
            addView(imageView2, layoutParams2);
        }
        RelativeLayout.LayoutParams layoutParams3 = new RelativeLayout.LayoutParams(-1, -1);
        if (ScreenUtil.showFullScreen()) {
            layoutParams3.leftMargin = 0;
            layoutParams3.topMargin = ConfigActivity._sttop;
            layoutParams3.width = rect.width();
            layoutParams3.height = rect.height();
        } else {
            layoutParams3.leftMargin = 0;
            layoutParams3.topMargin = 0;
            layoutParams3.width = rect.width();
            layoutParams3.height = rect.height();
        }
        RelativeLayout relativeLayout = new RelativeLayout(getContext());
        this._bgly = relativeLayout;
        addView(relativeLayout, layoutParams3);
        RelativeLayout.LayoutParams layoutParams4 = new RelativeLayout.LayoutParams(-1, -1);
        layoutParams4.leftMargin = 0;
        layoutParams4.topMargin = 0;
        layoutParams4.width = rect.width();
        layoutParams4.height = rect.height();
        this._st = new ImageView(getContext());
        RelativeLayout.LayoutParams layoutParams5 = new RelativeLayout.LayoutParams(-1, -1);
        this._ptitle = layoutParams5;
        int iHeight = (int) (rect.height() * 1.5f);
        layoutParams5.leftMargin = iHeight;
        int i = (int) 0.0f;
        this._ptitle.topMargin = i;
        this._ptitle.width = (int) (rect.width() - (rect.height() * 3.0f));
        int iHeight2 = (int) (rect.height() * 1.0f);
        this._ptitle.height = iHeight2;
        TextView textView = new TextView(getContext());
        this._title = textView;
        this._bgly.addView(textView, this._ptitle);
        this._title.setTextColor(DensityUtil.getRgb("ffa500"));
        this._title.setGravity(17);
        this._title.setTextSize(1, DensityUtil.px2dip(r6.getContext(), r7 * 0.42f));
        this._title.getPaint().setFlags(32);
        RelativeLayout.LayoutParams layoutParams6 = new RelativeLayout.LayoutParams(-1, -1);
        layoutParams6.leftMargin = iHeight;
        layoutParams6.topMargin = i;
        layoutParams6.width = iHeight2;
        layoutParams6.height = iHeight2;
        ImageView imageView3 = new ImageView(getContext());
        this._logo = imageView3;
        this._bgly.addView(imageView3, layoutParams6);
        this._logo.setVisibility(8);
        float fHeight = rect.height() * 0.05f;
        float fHeight2 = rect.height() * 0.9f;
        RelativeLayout.LayoutParams layoutParams7 = new RelativeLayout.LayoutParams(-1, -1);
        layoutParams7.leftMargin = (int) fHeight;
        layoutParams7.topMargin = (int) (rect.height() * 0.05f);
        layoutParams7.width = (int) fHeight2;
        layoutParams7.height = (int) (rect.height() * 0.9f);
        ImageView imageView4 = new ImageView(getContext());
        this._btnLeft = imageView4;
        this._bgly.addView(imageView4, layoutParams7);
        float f = fHeight + fHeight2;
        RelativeLayout.LayoutParams layoutParams8 = new RelativeLayout.LayoutParams(-1, -1);
        layoutParams8.leftMargin = (int) f;
        layoutParams8.topMargin = (int) (rect.height() * 0.1f);
        layoutParams8.width = (int) (rect.height() * 1.8f);
        layoutParams8.height = (int) (rect.height() * 0.8f);
        AutoFitTextView autoFitTextView = new AutoFitTextView(getContext());
        this._txtLeft = autoFitTextView;
        this._bgly.addView(autoFitTextView, layoutParams8);
        this._txtLeft.setGravity(19);
        float fWidth = rect.width() - rect.height();
        RelativeLayout.LayoutParams layoutParams9 = new RelativeLayout.LayoutParams(-1, -1);
        layoutParams9.leftMargin = (int) fWidth;
        layoutParams9.topMargin = (int) (rect.height() * 0.05f);
        layoutParams9.width = (int) (rect.height() * 0.9f);
        layoutParams9.height = (int) (rect.height() * 0.9f);
        ImageView imageView5 = new ImageView(getContext());
        this._btnRight = imageView5;
        this._bgly.addView(imageView5, layoutParams9);
        float fWidth2 = rect.width() - (rect.height() * 2);
        RelativeLayout.LayoutParams layoutParams10 = new RelativeLayout.LayoutParams(-1, -1);
        layoutParams10.leftMargin = (int) fWidth2;
        layoutParams10.topMargin = (int) (rect.height() * 0.2f);
        layoutParams10.width = (int) (rect.height() * 1.8f);
        layoutParams10.height = (int) (rect.height() * 0.6f);
        AutoFitTextView autoFitTextView2 = new AutoFitTextView(getContext());
        this._txtRight = autoFitTextView2;
        this._bgly.addView(autoFitTextView2, layoutParams10);
        this._txtRight.setGravity(21);
        RelativeLayout.LayoutParams layoutParams11 = new RelativeLayout.LayoutParams(-1, -1);
        layoutParams11.leftMargin = (int) (rect.width() * 0.6f);
        layoutParams11.topMargin = (int) (rect.height() * 0.05f);
        layoutParams11.width = (int) (rect.height() * 0.9f);
        layoutParams11.height = (int) (rect.height() * 0.9f);
        RelativeLayout.LayoutParams layoutParams12 = new RelativeLayout.LayoutParams(-1, -1);
        this._pgsmimg = layoutParams12;
        layoutParams12.leftMargin = (int) (rect.width() - (rect.height() * 0.6f));
        this._pgsmimg.topMargin = (int) (rect.height() * 0.2f);
        this._pgsmimg.width = (int) (rect.height() * 0.3f);
        this._pgsmimg.height = (int) (rect.height() * 0.3f);
        ImageView imageView6 = new ImageView(getContext());
        this._gsmimg = imageView6;
        this._bgly.addView(imageView6, this._pgsmimg);
        RelativeLayout.LayoutParams layoutParams13 = new RelativeLayout.LayoutParams(-1, -1);
        layoutParams13.leftMargin = (int) (rect.width() - (rect.height() * 0.9f));
        layoutParams13.topMargin = (int) (rect.height() * 0.5f);
        layoutParams13.width = (int) (rect.height() * 0.9f);
        layoutParams13.height = (int) (rect.height() * 0.4f);
        TextView textView2 = new TextView(getContext());
        this._gsmlab = textView2;
        this._bgly.addView(textView2, layoutParams13);
        this._gsmlab.setText("GSM");
        this._gsmlab.setTextColor(DensityUtil.getRgb("ffa500"));
        this._gsmlab.setGravity(17);
        this._gsmlab.setTextSize(1, DensityUtil.px2dip(this._title.getContext(), r14 * 0.5f));
        RelativeLayout.LayoutParams layoutParams14 = new RelativeLayout.LayoutParams(-1, -1);
        this._pgpsimg = layoutParams14;
        layoutParams14.leftMargin = (int) (rect.width() - (rect.height() * 1.2f));
        this._pgpsimg.topMargin = (int) (rect.height() * 0.2f);
        this._pgpsimg.width = (int) (rect.height() * 0.3f);
        this._pgpsimg.height = (int) (rect.height() * 0.3f);
        ImageView imageView7 = new ImageView(getContext());
        this._gpsimg = imageView7;
        this._bgly.addView(imageView7, this._pgpsimg);
        RelativeLayout.LayoutParams layoutParams15 = new RelativeLayout.LayoutParams(-1, -1);
        layoutParams15.leftMargin = (int) (rect.width() - (rect.height() * 1.5f));
        layoutParams15.topMargin = (int) (rect.height() * 0.5f);
        layoutParams15.width = (int) (rect.height() * 0.9f);
        layoutParams15.height = (int) (rect.height() * 0.4f);
        TextView textView3 = new TextView(getContext());
        this._gpslab = textView3;
        this._bgly.addView(textView3, layoutParams15);
        this._gpslab.setText("GPS");
        this._gpslab.setTextColor(DensityUtil.getRgb("ffa500"));
        this._gpslab.setTextSize(1, DensityUtil.px2dip(this._title.getContext(), r13 * 0.6f));
        this._gpslab.setGravity(17);
        RelativeLayout.LayoutParams layoutParams16 = new RelativeLayout.LayoutParams(-1, -1);
        this._pbtimg = layoutParams16;
        layoutParams16.leftMargin = (int) (rect.width() - (rect.height() * 1.8f));
        this._pbtimg.topMargin = (int) (rect.height() * 0.2f);
        this._pbtimg.width = (int) (rect.height() * 0.3f);
        this._pbtimg.height = (int) (rect.height() * 0.3f);
        ImageView imageView8 = new ImageView(getContext());
        this._btimg = imageView8;
        this._bgly.addView(imageView8, this._pbtimg);
        RelativeLayout.LayoutParams layoutParams17 = new RelativeLayout.LayoutParams(-1, -1);
        layoutParams17.leftMargin = (int) (rect.width() - (rect.height() * 2.1f));
        layoutParams17.topMargin = (int) (rect.height() * 0.5f);
        layoutParams17.width = (int) (rect.height() * 0.9f);
        layoutParams17.height = (int) (rect.height() * 0.4f);
        TextView textView4 = new TextView(getContext());
        this._btlab = textView4;
        this._bgly.addView(textView4, layoutParams17);
        this._btlab.setText("BT");
        this._btlab.setTextColor(DensityUtil.getRgb("ffa500"));
        this._btlab.setTextSize(1, DensityUtil.px2dip(this._title.getContext(), r2 * 0.5f));
        this._btlab.setGravity(17);
        this._bg.setVisibility(8);
        this._btnLeft.setVisibility(8);
        this._txtLeft.setVisibility(8);
        this._btnRight.setVisibility(8);
        this._txtRight.setVisibility(8);
        this._title.setVisibility(8);
        this._gpslab.setVisibility(8);
        this._gpsimg.setVisibility(8);
        this._gsmlab.setVisibility(8);
        this._gsmimg.setVisibility(8);
        this._btlab.setVisibility(8);
        this._btimg.setVisibility(8);
        setLeftImage("images/btn_left_white.png", "images/btn_left_blue.png");
    }

    public void setCommonTitle(int i, int i2, int i3, int i4) {
        this._btnLeft.setVisibility(i);
        this._btnRight.setVisibility(i4);
        this._title.setVisibility(i2);
    }

    public void setTitleText(String str) {
        this._title.setText(str);
        if (this._title.getVisibility() != 0) {
            this._title.setVisibility(0);
        }
        setLogoLayout();
    }

    public void setLogoLayout() {
        if (this._title.getText().toString().isEmpty()) {
            return;
        }
        TextPaint paint = this._title.getPaint();
        paint.setTextSize(this._title.getTextSize());
        float fMeasureText = paint.measureText(this._title.getText().toString());
        RelativeLayout.LayoutParams layoutParams = new RelativeLayout.LayoutParams(-1, -1);
        layoutParams.topMargin = this._ptitle.topMargin;
        layoutParams.width = this._ptitle.height;
        layoutParams.height = this._ptitle.height;
        layoutParams.leftMargin = ((int) (this._ptitle.leftMargin + ((this._ptitle.width - fMeasureText) / 2.0f))) - this._ptitle.height;
        this._logo.setLayoutParams(layoutParams);
    }

    public void setBtnLeftOnclickListener(View.OnClickListener onClickListener) {
        this._btnLeft.setOnClickListener(onClickListener);
        this._txtLeft.setOnClickListener(onClickListener);
    }

    public void setBtnRightOnclickListener(View.OnClickListener onClickListener) {
        this._btnRight.setOnClickListener(onClickListener);
        this._txtRight.setOnClickListener(onClickListener);
    }

    public void setConfig(ConfigController configController, TreeNode treeNode) {
        TreeNode treeNodeNode;
        String str;
        String str2;
        String str3;
        TreeNode treeNodeNode2 = treeNode.node("titlebar");
        this._cfg = treeNodeNode2;
        this._ctrl = configController;
        if (this._bg == null) {
            return;
        }
        if (treeNodeNode2.get("hidden").equals("1")) {
            setVisibility(8);
            return;
        }
        if (this._cfg.getFloat("offset") > 0.0f) {
            RelativeLayout.LayoutParams layoutParams = new RelativeLayout.LayoutParams(-1, -1);
            layoutParams.leftMargin = this._rect.left;
            layoutParams.topMargin = (int) (this._rect.height() * this._cfg.getFloat("offset"));
            layoutParams.width = this._rect.width();
            layoutParams.height = (int) (this._rect.height() * (1.0f - (this._cfg.getFloat("offset") * 2.0f)));
            this._rect.bottom = (int) (r9.height() * (1.0f - this._cfg.getFloat("offset")));
            this._bgly.setLayoutParams(layoutParams);
            reinitView(this._rect);
        }
        String str4 = this._cfg.get("background.title");
        if (!str4.isEmpty()) {
            this._bgly.setBackground(ImageLoader.getDrawable(ConfigActivity.topActivity(), str4));
        }
        if (this._cfg.get("bglink").isEmpty()) {
            String str5 = this._cfg.get("background.image");
            if (str5.isEmpty()) {
                str5 = UtilsApp.gsAppCfg().get("widget.style.titlebar.background.image");
            }
            if (!str5.isEmpty()) {
                this._bg.setVisibility(0);
                this._bg.setBackground(ImageLoader.getDrawable(ConfigActivity.topActivity(), str5));
            } else {
                String str6 = this._cfg.get("background.color");
                if (str6.equals("clear")) {
                    setBackgroundResource(0);
                } else if (!str6.isEmpty()) {
                    setBackgroundColor(DensityUtil.getRgb(str6));
                } else {
                    setBackgroundColor(DensityUtil.getRgb("33ccff"));
                }
            }
            String str7 = this._cfg.get("background.status");
            if (str7.isEmpty()) {
                str7 = UtilsApp.gsAppCfg().get("widget.style.titlebar.background.status");
            }
            if (!str7.isEmpty()) {
                this._stbg.setVisibility(0);
                this._stbg.setBackground(ImageLoader.getDrawable(ConfigActivity.topActivity(), str7));
            }
            String str8 = this._cfg.get("text.color");
            if (str8.isEmpty()) {
                str8 = UtilsApp.gsAppCfg().get("widget.style.titlebar.text.color");
            }
            if (!str8.isEmpty()) {
                this._title.setTextColor(DensityUtil.getRgb(str8));
            } else {
                this._title.setTextColor(DensityUtil.getRgb("282828"));
            }
            treeNodeNode = null;
        } else {
            treeNodeNode = UtilsApp.gsAppCfg().node(this._cfg.get("bglink"));
            String str9 = treeNodeNode.get("background.image");
            if (!str9.isEmpty()) {
                this._bg.setVisibility(0);
                this._bg.setBackground(ImageLoader.getDrawable(ConfigActivity.topActivity(), str9));
            } else {
                String str10 = treeNodeNode.get("background.color");
                if (str10.equals("clear")) {
                    setBackgroundResource(0);
                } else if (!str10.isEmpty()) {
                    setBackgroundColor(DensityUtil.getRgb(str10));
                } else {
                    setBackgroundColor(DensityUtil.getRgb("33ccff"));
                }
            }
            if (treeNodeNode.getFloat("text.size") > 0.001d) {
                this._title.setTextSize(1, DensityUtil.px2dip(r9.getContext(), r5 * this._rect.height() * 0.6f));
            }
            if (!treeNodeNode.get("logo").isEmpty()) {
                this._logo.setVisibility(0);
                this._logo.setBackground(ImageLoader.getDrawable(ConfigActivity.topActivity(), treeNodeNode.get("logo")));
            }
            String str11 = treeNodeNode.get("text.color");
            if (str11.isEmpty()) {
                str11 = UtilsApp.gsAppCfg().get("widget.style.titlebar.text.color");
            }
            if (!str11.isEmpty()) {
                this._title.setTextColor(DensityUtil.getRgb(str11));
            } else {
                this._title.setTextColor(DensityUtil.getRgb("FFFFFF"));
            }
        }
        this._cfg.get("text.font").isEmpty();
        String str12 = this._cfg.get("text.image");
        if (!str12.isEmpty()) {
            this._title.setBackground(ImageLoader.getDrawable(ConfigActivity.topActivity(), str12));
            this._title.setVisibility(0);
        }
        if (this._cfg.get("left.visibile").equals("1")) {
            this._btnLeft.setVisibility(0);
            TreeNode treeNodeNode3 = this._cfg.node("left");
            this._lcfg = treeNodeNode3;
            float f = treeNodeNode3.getFloat("width");
            float f2 = this._lcfg.getFloat("height");
            if (treeNodeNode != null && !treeNodeNode.get("icon").isEmpty()) {
                str2 = treeNodeNode.get("icon");
                str3 = treeNodeNode.get("icon_sel");
            } else {
                str2 = this._lcfg.get("icon");
                str3 = this._lcfg.get("icon_sel");
            }
            this._lfield = this._lcfg.get("field");
            if (treeNodeNode != null && !treeNodeNode.get("lefttext").isEmpty()) {
                float fHeight = this._rect.height() * 0.1f;
                float fHeight2 = this._rect.height() * 0.45f;
                RelativeLayout.LayoutParams layoutParams2 = new RelativeLayout.LayoutParams(-1, -1);
                layoutParams2.leftMargin = (int) fHeight;
                layoutParams2.topMargin = (int) (this._rect.height() * 0.05f);
                layoutParams2.width = (int) fHeight2;
                layoutParams2.height = (int) (this._rect.height() * 0.9f);
                this._btnLeft.setLayoutParams(layoutParams2);
                float f3 = fHeight + fHeight2;
                RelativeLayout.LayoutParams layoutParams3 = new RelativeLayout.LayoutParams(-1, -1);
                layoutParams3.leftMargin = (int) f3;
                layoutParams3.topMargin = (int) (this._rect.height() * 0.15f);
                layoutParams3.width = (int) (this._rect.height() * 1.8f);
                layoutParams3.height = (int) (this._rect.height() * 0.7f);
                this._txtLeft.setLayoutParams(layoutParams3);
                this._txtLeft.setText(Lang.get(treeNodeNode.get("lefttext")));
                this._txtLeft.setVisibility(0);
                setLeftImage(str2, str3);
                String str13 = treeNodeNode.get("leftcolor");
                if (!str13.isEmpty()) {
                    this._txtLeft.setTextColor(DensityUtil.getRgb(str13));
                }
            } else if (!str2.isEmpty()) {
                setLeftImage(str2, str3);
            } else {
                setLeftImage("images/btn_left_white.png", "images/btn_left_blue.png");
            }
            this._btnLeft.setOnClickListener(new View.OnClickListener() { // from class: com.hyll.View.TitleBarView.1
                @Override // android.view.View.OnClickListener
                public void onClick(View view) {
                    CmdHelper.viewAction(-1, TitleBarView.this._widget, TitleBarView.this._lcfg, null, TitleBarView.this._ctrl.getTrans());
                }
            });
            if (f > 0.01d && f2 > 0.01d) {
                RelativeLayout.LayoutParams layoutParams4 = new RelativeLayout.LayoutParams(-1, -1);
                layoutParams4.leftMargin = (int) (this._rect.height() * 0.05f);
                layoutParams4.topMargin = (int) (this._rect.height() * 0.0f);
                layoutParams4.width = (int) (this._rect.height() * f * 1.0f);
                layoutParams4.height = (int) (this._rect.height() * f2 * 1.0f);
                this._btnLeft.setLayoutParams(layoutParams4);
            }
        }
        if (this._cfg.get("right.visibile").equals("1")) {
            TreeNode treeNodeNode4 = this._cfg.node("right");
            this._rcfg = treeNodeNode4;
            String str14 = treeNodeNode4.get("text");
            if (str14.isEmpty()) {
                String str15 = this._rcfg.get("icon");
                String str16 = this._rcfg.get("icon_sel");
                if (!str15.isEmpty()) {
                    setRightImage(str15, str16);
                }
                this._btnRight.setVisibility(0);
                this._btnRight.setOnClickListener(new View.OnClickListener() { // from class: com.hyll.View.TitleBarView.2
                    @Override // android.view.View.OnClickListener
                    public void onClick(View view) {
                        CmdHelper.viewAction(0, TitleBarView.this._widget, TitleBarView.this._rcfg, null, TitleBarView.this._ctrl.getTrans());
                    }
                });
            } else {
                this._txtRight.setText(Lang.get(str14));
                this._txtRight.setVisibility(0);
                if (this._rcfg.has("stylelink_color")) {
                    str = UtilsApp.gsAppCfg().node(this._rcfg.get("stylelink_color")).get("style.label.color");
                } else {
                    str = this._rcfg.get("color");
                }
                if (!str.isEmpty()) {
                    this._txtRight.setTextColor(DensityUtil.getRgb(this._rcfg.get("color")));
                }
                this._txtRight.setOnClickListener(new View.OnClickListener() { // from class: com.hyll.View.TitleBarView.3
                    @Override // android.view.View.OnClickListener
                    public void onClick(View view) {
                        ControllerHelper.execute(TitleBarView.this._widget, TitleBarView.this._rcfg, TitleBarView.this._ctrl.getTrans());
                    }
                });
            }
        }
        if (!UtilsApp.gsTrans().get("controller_title").isEmpty()) {
            this._title.setVisibility(0);
            String str17 = UtilsApp.gsTrans().get("controller_title");
            this._stitle = str17;
            this._title.setText(str17);
            UtilsApp.gsTrans().set("controller_title", "");
            setLogoLayout();
        } else if (!this._stitle.isEmpty()) {
            this._title.setVisibility(0);
            this._title.setText(this._stitle);
            setLogoLayout();
        } else if (!treeNode.get("title").isEmpty()) {
            this._title.setVisibility(0);
            this._title.setText(Lang.get(treeNode, "title"));
            setLogoLayout();
        }
        if (this._cfg.get("showstate").equals("1")) {
            this._gpslab.setVisibility(0);
            this._gpsimg.setVisibility(0);
            this._gsmlab.setVisibility(0);
            this._gsmimg.setVisibility(0);
            if (UtilsField.supportBtBle()) {
                this._btlab.setVisibility(0);
                this._btimg.setVisibility(0);
            }
        } else if (this._cfg.get("showstate").equals("signal")) {
            this._gpslab.setVisibility(8);
            this._gsmlab.setVisibility(8);
            this._btlab.setVisibility(8);
            RelativeLayout.LayoutParams layoutParams5 = new RelativeLayout.LayoutParams(-1, -1);
            this._pgsmimg = layoutParams5;
            layoutParams5.leftMargin = (int) (this._rect.width() - (this._rect.height() * 1.5f));
            this._pgsmimg.topMargin = (int) (this._rect.height() * 0.15f);
            this._pgsmimg.width = (int) (this._rect.height() * 0.7f);
            this._pgsmimg.height = (int) (this._rect.height() * 0.7f);
            RelativeLayout.LayoutParams layoutParams6 = new RelativeLayout.LayoutParams(-1, -1);
            this._pgpsimg = layoutParams6;
            layoutParams6.leftMargin = (int) (this._rect.width() - (this._rect.height() * 0.75f));
            this._pgpsimg.topMargin = (int) (this._rect.height() * 0.15f);
            this._pgpsimg.width = (int) (this._rect.height() * 0.7f);
            this._pgpsimg.height = (int) (this._rect.height() * 0.7f);
            this._gpsimg.setVisibility(0);
            this._gsmimg.setVisibility(0);
            this._gpsimg.setLayoutParams(this._pgpsimg);
            this._gsmimg.setLayoutParams(this._pgsmimg);
            RelativeLayout.LayoutParams layoutParams7 = new RelativeLayout.LayoutParams(-1, -1);
            this._pbtimg = layoutParams7;
            layoutParams7.leftMargin = (int) (this._rect.width() - (this._rect.height() * 2.1f));
            this._pbtimg.topMargin = (int) (this._rect.height() * 0.15f);
            this._pbtimg.width = (int) (this._rect.height() * 0.7f);
            this._pbtimg.height = (int) (this._rect.height() * 0.7f);
            this._btimg.setLayoutParams(this._pbtimg);
            if (UtilsField.supportBtBle()) {
                this._btimg.setVisibility(0);
                this._btlab.setVisibility(8);
            } else {
                this._btimg.setVisibility(8);
                this._btlab.setVisibility(8);
            }
        } else if (this._cfg.get("showstate").equals("left")) {
            this._gpslab.setVisibility(8);
            this._gsmlab.setVisibility(8);
            this._btlab.setVisibility(8);
            float fHeight3 = this._rect.height() * 0.05f;
            RelativeLayout.LayoutParams layoutParams8 = new RelativeLayout.LayoutParams(-1, -1);
            this._pgsmimg = layoutParams8;
            layoutParams8.leftMargin = (int) fHeight3;
            this._pgsmimg.topMargin = (int) (this._rect.height() * 0.05f);
            this._pgsmimg.width = (int) (this._rect.height() * 0.9f);
            this._pgsmimg.height = (int) (this._rect.height() * 0.9f);
            float fHeight4 = fHeight3 + (this._rect.height() * 0.75f);
            RelativeLayout.LayoutParams layoutParams9 = new RelativeLayout.LayoutParams(-1, -1);
            this._pgpsimg = layoutParams9;
            layoutParams9.leftMargin = (int) fHeight4;
            this._pgpsimg.topMargin = (int) (this._rect.height() * 0.05f);
            this._pgpsimg.width = (int) (this._rect.height() * 0.9f);
            this._pgpsimg.height = (int) (this._rect.height() * 0.9f);
            this._gpsimg.setVisibility(0);
            this._gsmimg.setVisibility(0);
            this._gpsimg.setLayoutParams(this._pgpsimg);
            this._gsmimg.setLayoutParams(this._pgsmimg);
            RelativeLayout.LayoutParams layoutParams10 = new RelativeLayout.LayoutParams(-1, -1);
            this._pbtimg = layoutParams10;
            layoutParams10.leftMargin = (int) (fHeight4 + (this._rect.height() * 0.75f));
            this._pbtimg.topMargin = (int) (this._rect.height() * 0.05f);
            this._pbtimg.width = (int) (this._rect.height() * 0.9f);
            this._pbtimg.height = (int) (this._rect.height() * 0.9f);
            this._btimg.setLayoutParams(this._pbtimg);
            if (UtilsField.supportBtBle()) {
                this._btimg.setVisibility(0);
                this._btlab.setVisibility(8);
            } else {
                this._btimg.setVisibility(8);
                this._btlab.setVisibility(8);
            }
        }
        if ((this._cfg.get("showdevname").equals("1") || this._cfg.get("showdevlist").equals("1")) && this._stitle.isEmpty()) {
            this._btnRight.setVisibility(0);
            this._title.setVisibility(0);
            if (this._cfg.get("showdevlist").equals("0")) {
                return;
            }
            this._title.setOnClickListener(new View.OnClickListener() { // from class: com.hyll.View.TitleBarView.4
                @Override // android.view.View.OnClickListener
                public void onClick(View view) throws Resources.NotFoundException {
                    if (UtilsField.curdev() == null) {
                        if (UtilsField.bleMode()) {
                            SendAction.bleOflScan();
                            return;
                        } else {
                            SendAction.bindDevice();
                            return;
                        }
                    }
                    TitleBarView.this._vecllist = new VeclListController(TitleBarView.this.getContext());
                    TitleBarView.this._vecllist.viewDidLoad();
                    TitleBarView.this._vecllist.setTitle("VeclListController");
                    ConfigActivity.topActivity().addWidget(TitleBarView.this._vecllist, true);
                }
            });
        }
    }

    public void updateTitle() {
        if (this._cfg.get("showdevname").equals("1")) {
            this._title.setText(ViewHelper.hasBind(this._cfg) ? ViewHelper.getBind(this._cfg) : "");
        }
    }

    public void setRightImage(final String str, final String str2) {
        this._btnRight.setBackground(ImageLoader.getDrawable(getContext(), str));
        this._btnRight.setOnTouchListener(new View.OnTouchListener() { // from class: com.hyll.View.TitleBarView.5
            @Override // android.view.View.OnTouchListener
            public boolean onTouch(View view, MotionEvent motionEvent) {
                if (motionEvent.getAction() == 0) {
                    TitleBarView.this._btnRight.setBackground(ImageLoader.getDrawable(TitleBarView.this.getContext(), str2));
                    return false;
                }
                TitleBarView.this._btnRight.setBackground(ImageLoader.getDrawable(TitleBarView.this.getContext(), str));
                return false;
            }
        });
    }

    public void setLeftImage(final String str, final String str2) {
        this._btnLeft.setBackground(ImageLoader.getDrawable(getContext(), str));
        this._btnLeft.setOnTouchListener(new View.OnTouchListener() { // from class: com.hyll.View.TitleBarView.6
            @Override // android.view.View.OnTouchListener
            public boolean onTouch(View view, MotionEvent motionEvent) {
                if (motionEvent.getAction() == 0) {
                    TitleBarView.this._btnLeft.setBackground(ImageLoader.getDrawable(TitleBarView.this.getContext(), str2));
                    return false;
                }
                TitleBarView.this._btnLeft.setBackground(ImageLoader.getDrawable(TitleBarView.this.getContext(), str));
                return false;
            }
        });
    }

    public void refreshData(TreeNode treeNode) {
        TreeNode treeNode2;
        String str;
        String str2;
        String str3;
        String str4;
        String str5;
        String tName;
        String str6 = "images/car_state_gsm_con0.png";
        TreeNode treeNodeCurdev = UtilsField.curdev();
        if (treeNodeCurdev == null || (treeNode2 = this._cfg) == null) {
            return;
        }
        if (treeNode2.get("hidden").equals("1")) {
            setVisibility(8);
            return;
        }
        TreeNode treeNodeNode = treeNodeCurdev.node("lloc");
        if (this._cfg.get("left.bind").equals("gsmol")) {
            if (treeNodeNode.get("gsmol").equals("1")) {
                this._btnLeft.setVisibility(0);
            } else {
                this._btnLeft.setVisibility(8);
            }
        }
        if (this._cfg.get("right.visibile").equals("1") && ViewHelper.hasBind(this._cfg.node("right"))) {
            String str7 = this._cfg.get("right.icon" + ViewHelper.getBind(this._cfg.node("right")));
            String str8 = this._cfg.get("right.icon_sel");
            if (str7.isEmpty()) {
                str7 = this._cfg.get("right.icon");
            }
            setRightImage(str7, str8);
        }
        if (this._cfg.get("showstate").equals("1")) {
            String str9 = "images/main_dev_state_online.png";
            String str10 = UtilsField.getStGpsOnline(treeNodeNode) > 0 ? "images/main_dev_state_online.png" : "images/main_dev_state_offline.png";
            this._gsmimg.setBackground(ImageLoader.getDrawable(getContext(), UtilsField.getStGsmOnline(treeNodeNode) > 0 ? "images/main_dev_state_online.png" : "images/main_dev_state_offline.png"));
            this._gpsimg.setBackground(ImageLoader.getDrawable(getContext(), str10));
            if (UtilsField.supportBtBle()) {
                if (!BluetoothControl.isConnected()) {
                    str9 = "images/main_dev_state_offline.png";
                } else if (!BLESend.isValid()) {
                    str9 = "images/main_dev_state_check.png";
                }
                this._btimg.setBackground(ImageLoader.getDrawable(getContext(), str9));
                if (this._btimg.getVisibility() == 8) {
                    this._btimg.setVisibility(0);
                    this._btlab.setVisibility(0);
                }
            } else {
                this._btimg.setVisibility(8);
                this._btlab.setVisibility(8);
            }
        } else if (this._cfg.get("showstate").equals("signal")) {
            if (UtilsField.getStGpsOnline(treeNodeNode) > 0) {
                str4 = UtilsApp.gsAppCfg().get("widget.root.status.icon.gpsol");
                if (str4.isEmpty()) {
                    str4 = "images/car_state_gps_con.png";
                }
            } else {
                str4 = UtilsApp.gsAppCfg().get("widget.root.status.icon.gpsof");
                if (str4.isEmpty()) {
                    str4 = "images/car_state_gps_dis.png";
                }
            }
            try {
                if (UtilsField.getStGsmOnline(treeNodeNode) > 0) {
                    String str11 = UtilsApp.gsAppCfg().get("widget.root.status.icon.gsmol");
                    if (str11.isEmpty()) {
                        str6 = "images/car_state_gsm_con" + Integer.parseInt(treeNodeNode.get("gsmst").isEmpty() ? "00" : treeNodeNode.get("gsmst")) + ".png";
                    } else {
                        str6 = str11;
                    }
                } else {
                    String str12 = UtilsApp.gsAppCfg().get("widget.root.status.icon.gsmof");
                    str6 = str12.isEmpty() ? "images/car_state_gsm_dis.png" : str12;
                }
            } catch (NumberFormatException | Exception unused) {
            }
            this._gsmimg.setBackground(ImageLoader.getDrawable(getContext(), str6));
            this._gpsimg.setBackground(ImageLoader.getDrawable(getContext(), str4));
            if (UtilsField.supportBtBle()) {
                if (BluetoothControl.isConnected()) {
                    if (BLESend.isValid()) {
                        str5 = UtilsApp.gsAppCfg().get("widget.root.status.icon.btol");
                        if (str5.isEmpty()) {
                            str5 = "images/car_state_bt_on.png";
                        }
                    } else {
                        str5 = UtilsApp.gsAppCfg().get("widget.root.status.icon.btcn");
                        if (str5.isEmpty()) {
                            str5 = "images/car_state_bt_valid.png";
                        }
                    }
                } else {
                    str5 = UtilsApp.gsAppCfg().get("widget.root.status.icon.btof");
                    if (str5.isEmpty()) {
                        str5 = "images/car_state_bt_off.png";
                    }
                }
                this._btimg.setBackground(ImageLoader.getDrawable(getContext(), str5));
                if (this._btimg.getVisibility() == 8) {
                    this._btimg.setVisibility(0);
                    this._btlab.setVisibility(8);
                }
            } else {
                this._btimg.setVisibility(8);
                this._btlab.setVisibility(8);
            }
        } else if (this._cfg.get("showstate").equals("left")) {
            if (UtilsField.getStGpsOnline(treeNodeNode) > 0) {
                str = UtilsApp.gsAppCfg().get("widget.root.status.icon.gpsol");
            } else {
                str = UtilsApp.gsAppCfg().get("widget.root.status.icon.gpsof");
            }
            if (UtilsField.getStGsmOnline(treeNodeNode) > 0) {
                if (UtilsApp.gsAppCfg().get("widget.root.status.icon.gsmol1").isEmpty() && treeNodeNode.get("gsmst").isEmpty()) {
                    str2 = UtilsApp.gsAppCfg().get("widget.root.status.icon.gsmol");
                } else {
                    str2 = UtilsApp.gsAppCfg().get("widget.root.status.icon.gsmol" + treeNodeNode.get("gsmst"));
                }
            } else {
                str2 = UtilsApp.gsAppCfg().get("widget.root.status.icon.gsmof");
            }
            this._gsmimg.setBackground(ImageLoader.getDrawable(getContext(), str2));
            this._gpsimg.setBackground(ImageLoader.getDrawable(getContext(), str));
            if (UtilsField.supportBtBle()) {
                if (BluetoothControl.isConnected()) {
                    if (BLESend.isValid()) {
                        str3 = UtilsApp.gsAppCfg().get("widget.root.status.icon.btol");
                    } else {
                        str3 = UtilsApp.gsAppCfg().get("widget.root.status.icon.btcn");
                    }
                } else {
                    str3 = UtilsApp.gsAppCfg().get("widget.root.status.icon.btof");
                }
                this._btimg.setBackground(ImageLoader.getDrawable(getContext(), str3));
                if (this._btimg.getVisibility() == 8) {
                    this._btimg.setVisibility(0);
                    this._btlab.setVisibility(8);
                }
            } else {
                this._btimg.setVisibility(8);
                this._btlab.setVisibility(8);
            }
        }
        if (this._cfg.get("showdevname").equals("1") && this._stitle.isEmpty()) {
            if (ViewHelper.hasBind(this._cfg)) {
                tName = ViewHelper.getBind(this._cfg);
            } else {
                tName = UtilsField.getTName(treeNodeCurdev);
            }
            this._title.setText(tName);
        }
        if (this._lfield.isEmpty()) {
            return;
        }
        if (treeNodeCurdev.get(this._lfield).equals("1")) {
            if (this._btnLeft.getVisibility() == 8) {
                this._btnLeft.setVisibility(0);
            }
        } else if (this._btnLeft.getVisibility() == 0) {
            this._btnLeft.setVisibility(8);
        }
    }
}
