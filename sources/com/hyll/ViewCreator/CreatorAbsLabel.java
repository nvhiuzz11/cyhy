package com.hyll.ViewCreator;

import android.R;
import android.graphics.Rect;
import android.graphics.Typeface;
import android.text.Html;
import android.text.Spannable;
import android.text.SpannableStringBuilder;
import android.text.method.LinkMovementMethod;
import android.text.style.URLSpan;
import android.widget.ImageView;
import android.widget.RelativeLayout;
import androidx.core.app.NotificationCompat;
import androidx.exifinterface.media.ExifInterface;
import com.hyll.Controller.ConfigActivity;
import com.hyll.Formatter.FormatterHelper;
import com.hyll.Utils.DateTime;
import com.hyll.Utils.DensityUtil;
import com.hyll.Utils.Distribute;
import com.hyll.Utils.FontUtil;
import com.hyll.Utils.ImageLoader;
import com.hyll.Utils.Lang;
import com.hyll.Utils.TreeNode;
import com.hyll.Utils.UtilsApp;
import com.hyll.View.AutoFitTextView;
import com.hyll.View.MyRelativeLayout;
import com.hyll.ViewCreator.IViewCreator;

/* loaded from: classes2.dex */
public class CreatorAbsLabel extends IViewCreator {
    String _hidden_field;
    ImageView _img;
    AutoFitTextView _label;
    String _sval = "";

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
        if (!this._node.get("icon").isEmpty()) {
            RelativeLayout.LayoutParams layoutParams2 = new RelativeLayout.LayoutParams(-1, -1);
            layoutParams2.topMargin = (int) (layoutParams.topMargin - (this._prect.height() * 0.1f));
            layoutParams2.width = (int) (this._prect.height() * 0.6d);
            layoutParams2.height = (int) (this._prect.height() * 0.6f);
            layoutParams2.leftMargin = (int) this.il;
            layoutParams.leftMargin = (int) (this.il + (this._prect.height() * 0.6d));
            this._img.setLayoutParams(layoutParams2);
        }
        this._label.setLayoutParams(layoutParams);
    }

    @Override // com.hyll.ViewCreator.IViewCreator
    public int create(int i, MyRelativeLayout myRelativeLayout, TreeNode treeNode, Rect rect, float f) {
        String str;
        String str2;
        super.create(i, myRelativeLayout, treeNode, rect, f);
        this._label = new AutoFitTextView(myRelativeLayout.getContext());
        this._vidx = i;
        this._gv = this._label;
        this._text = this._label;
        this._vidx = i;
        this._trans = myRelativeLayout.trans();
        this._prect = new Rect(rect);
        this._node = treeNode;
        this._parent = myRelativeLayout;
        initSize();
        this._label.setLines(1);
        if (treeNode.get("copyright").equals("1")) {
            String str3 = Lang.get(this._node, "field_prefix");
            if (UtilsApp.gsAppCfg().get("application.sys.copyright").isEmpty()) {
                str2 = str3 + Distribute.getAppName();
            } else {
                str2 = str3 + UtilsApp.gsAppCfg().get("application.sys.copyright");
            }
            this._label.setText((str2 + " " + DateTime.format("Y")) + Lang.get(this._node, "field_subfix"));
        } else if (treeNode.get("version").equals("1")) {
            String str4 = Lang.get(this._node, "field_prefix");
            if (str4.isEmpty()) {
                str = ExifInterface.GPS_MEASUREMENT_INTERRUPTED + Distribute.getAppVersion();
            } else {
                str = str4 + Distribute.getAppVersion();
            }
            if (this._node.get("language").equals("1")) {
                str = str + "-L" + Lang.get("lang.version");
            }
            this._label.setText(str);
        } else if (treeNode.get("agreement").equals("1")) {
            if (Lang.get(treeNode, "html").isEmpty()) {
                String str5 = ((Lang.get(this._node, "field_prefix") + "<big> <a href='service'>" + Lang.get(this._node, NotificationCompat.CATEGORY_SERVICE) + "</a> </big>") + Lang.get(this._node, "quota")) + "<big> <a href='privacy'>" + Lang.get(this._node, "privacy") + "</a> </big>";
                if (!Lang.get(this._node, "other").isEmpty()) {
                    str5 = str5 + "<big> <a href='other'>" + Lang.get(this._node, "other") + "</a> </big>";
                }
                this._label.setText(Html.fromHtml(str5));
            } else {
                this._label.setText(Html.fromHtml(Lang.get(treeNode, "html")));
            }
            this._label.setMovementMethod(LinkMovementMethod.getInstance());
            CharSequence text = this._label.getText();
            if (text instanceof Spannable) {
                int length = text.length();
                Spannable spannable = (Spannable) this._label.getText();
                URLSpan[] uRLSpanArr = (URLSpan[]) spannable.getSpans(0, length, URLSpan.class);
                SpannableStringBuilder spannableStringBuilder = new SpannableStringBuilder(text);
                spannableStringBuilder.clearSpans();
                for (URLSpan uRLSpan : uRLSpanArr) {
                    spannableStringBuilder.setSpan(new IViewCreator.MyClickSpan(uRLSpan.getURL()), spannable.getSpanStart(uRLSpan), spannable.getSpanEnd(uRLSpan), 33);
                }
                this._label.setText(spannableStringBuilder);
            }
        } else if (!Lang.get(treeNode, "field").isEmpty()) {
            if (treeNode.get(treeNode.get("field")).isEmpty()) {
                this._label.setText((((Lang.get(this._node, "field_prefix") + Lang.get(this._node, "quota")) + Lang.get(treeNode, "label")) + Lang.get(this._node, "split")) + Lang.get(this._node, "field_subfix"));
            }
        } else if (!this._node.get("label").isEmpty()) {
            this._label.setText((((Lang.get(this._node, "field_prefix") + Lang.get(this._node, "quota")) + Lang.get(treeNode, "label")) + Lang.get(this._node, "split")) + Lang.get(this._node, "field_subfix"));
        } else if (!this._node.get("html").isEmpty()) {
            this._label.setText(Html.fromHtml(this._node.get("html")));
        } else if (!this._node.get("deftext").isEmpty()) {
            this._label.setText(this._node.get("deftext"));
        }
        if (this._node.has("field") && this._sval.isEmpty()) {
            this._sval = this._node.get("defval");
        }
        styleListBackground(this._label, null);
        styleAbsLabel(this._label);
        if (!treeNode.get("visibile.default").equals("1")) {
            this._label.setVisibility(8);
        }
        if (!this._node.get("fit").equals("0")) {
            this._label.setSizeToFit(true);
            this._label.setMaxTextSize(1, DensityUtil.px2dip(this._parent.getContext(), this.ih) * 0.75f);
        }
        String str6 = treeNode.get("visibile.field");
        this._hidden_field = str6;
        if (str6.isEmpty()) {
            this._hidden_field = treeNode.get("field");
        } else if (this._hidden_field.equals("sysrun.showmore")) {
            this._hidden_field = "sysrun.showmore";
        }
        if (ViewHelper.hasBind(treeNode)) {
            TreeNode treeNode2 = new TreeNode();
            treeNode2.set(this._node.get("field"), ViewHelper.getBind(treeNode));
            updateField(treeNode2);
        }
        RelativeLayout.LayoutParams layoutParams = new RelativeLayout.LayoutParams(-1, -1);
        layoutParams.leftMargin = (int) this.il;
        layoutParams.topMargin = (int) this.it;
        layoutParams.width = (int) this.iw;
        layoutParams.height = (int) this.ih;
        String str7 = this._node.get("icon");
        if (!str7.isEmpty()) {
            RelativeLayout.LayoutParams layoutParams2 = new RelativeLayout.LayoutParams(-1, -1);
            layoutParams2.topMargin = (int) (layoutParams.topMargin - (rect.height() * 0.1f));
            layoutParams2.width = (int) (rect.height() * 0.6d);
            layoutParams2.height = (int) (rect.height() * 0.6f);
            layoutParams2.leftMargin = (int) this.il;
            layoutParams.leftMargin = (int) (this.il + (rect.height() * 0.6d));
            ImageView imageView = new ImageView(myRelativeLayout.getContext());
            this._img = imageView;
            imageView.setBackground(ImageLoader.getDrawable(ConfigActivity.topActivity(), str7));
            myRelativeLayout.addView(this._img, layoutParams2);
        }
        setActions(this._label);
        myRelativeLayout.addView(this._label, layoutParams);
        if (this._node.has("hasspace")) {
            return layoutParams.height;
        }
        return 0;
    }

    public void updateStyle(String str) {
        TreeNode treeNodeNode;
        Typeface font;
        if (this._node.has("style" + str)) {
            treeNodeNode = this._node.node("style" + str);
        } else {
            treeNodeNode = this._node.node("style");
        }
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
        if (this._node.get("stylelink_color").isEmpty()) {
            return;
        }
        String str5 = UtilsApp.gsAppCfg().node(this._node.get("stylelink_color")).get("style.label.color");
        if (str5.isEmpty()) {
            return;
        }
        this._label.setTextColor(DensityUtil.getRgb(str5));
    }

    @Override // com.hyll.ViewCreator.IViewCreator
    public boolean setField(TreeNode treeNode) {
        String str = this._node.get("field");
        if (this._node.get("field").isEmpty() || this._label == null) {
            return true;
        }
        if (!this._node.get("format.struct").isEmpty()) {
            String str2 = FormatterHelper.get(this._node, treeNode);
            if (str2.isEmpty() || str.isEmpty()) {
                return true;
            }
            treeNode.set(str, str2);
            return true;
        }
        treeNode.set(this._node.get("field"), this._sval);
        return true;
    }

    @Override // com.hyll.ViewCreator.IViewCreator
    public boolean updateField(TreeNode treeNode) {
        String str;
        String str2;
        String str3;
        TreeNode treeNodeNode = this._node.node("visibile");
        String str4 = this._node.get("field");
        if (this._hidden_field.equals("llcc.lockst")) {
            this._hidden_field = "llcc.lockst";
        }
        if (treeNode == null) {
            return true;
        }
        if (ViewHelper.checkRole(this._node)) {
            if (this._node.get("field").isEmpty()) {
                if (this._label.getVisibility() == 8) {
                    this._label.setVisibility(0);
                }
                return true;
            }
            if (!this._hidden_field.isEmpty()) {
                String str5 = treeNode.get(this._hidden_field);
                if (str5.isEmpty()) {
                    str5 = !treeNodeNode.get("empty").isEmpty() ? "empty" : "default";
                }
                String str6 = treeNodeNode.get(str5);
                if (str6.isEmpty()) {
                    str6 = treeNodeNode.get("default");
                }
                if (str6.equals("1") || str6.equals("true")) {
                    if (this._label.getVisibility() == 8) {
                        this._label.setVisibility(0);
                    }
                } else {
                    if (this._label.getVisibility() == 0) {
                        this._label.setVisibility(8);
                    }
                    return true;
                }
            }
            String str7 = this._node.get("stylefield");
            String str8 = treeNode.get(str7);
            String str9 = "volt.defclr";
            String str10 = "volt.gtclr";
            if ((str7.isEmpty() || str8.isEmpty()) && !this._node.get("styleset").equals("1")) {
                str = "temp.defclr";
                str3 = "volt.field";
                str2 = "volt.gt";
            } else {
                updateStyle(FormatterHelper.getStyle(this._node, treeNode));
                if (this._node.get("temp.enable").equals("1")) {
                    int i = treeNode.getInt("lloc.temp");
                    if (i > this._node.getInt("temp.gt")) {
                        String str11 = this._node.get("temp.gtclr");
                        if (!str11.isEmpty()) {
                            this._label.setTextColor(DensityUtil.getRgb(str11));
                        }
                        String str12 = this._node.get("temp.field");
                        if (!str12.isEmpty()) {
                            treeNode.set(str12, this._node.get("temp.gtlevel"));
                        }
                    } else if (i < this._node.getInt("temp.lt")) {
                        String str13 = this._node.get("temp.ltclr");
                        if (!str13.isEmpty()) {
                            this._label.setTextColor(DensityUtil.getRgb(str13));
                        }
                        String str14 = this._node.get("temp.field");
                        if (!str14.isEmpty()) {
                            treeNode.set(str14, this._node.get("temp.gtlevel"));
                        }
                    } else {
                        String str15 = this._node.get("temp.defclr");
                        if (!str15.isEmpty()) {
                            this._label.setTextColor(DensityUtil.getRgb(str15));
                        }
                        String str16 = this._node.get("temp.field");
                        if (!str16.isEmpty()) {
                            str = "temp.defclr";
                            treeNode.set(str16, this._node.get("temp.deflevel"));
                        }
                    }
                    str = "temp.defclr";
                } else {
                    str = "temp.defclr";
                    if (this._node.get("volt.enable").equals("1")) {
                        if (treeNode.getInt("lloc.volt") > this._node.getInt("volt.gt")) {
                            String str17 = this._node.get(str10);
                            if (!str17.isEmpty()) {
                                this._label.setTextColor(DensityUtil.getRgb(str17));
                            }
                            str3 = "volt.field";
                            String str18 = this._node.get(str3);
                            if (str18.isEmpty()) {
                                str10 = str10;
                            } else {
                                str10 = str10;
                                str2 = "volt.gt";
                                treeNode.set(str18, this._node.get("volt.gtlevel"));
                            }
                        } else {
                            str3 = "volt.field";
                            str2 = "volt.gt";
                            String str19 = this._node.get(str9);
                            if (!str19.isEmpty()) {
                                this._label.setTextColor(DensityUtil.getRgb(str19));
                            }
                            String str20 = this._node.get(str3);
                            if (str20.isEmpty()) {
                                str9 = str9;
                            } else {
                                str9 = str9;
                                treeNode.set(str20, this._node.get("volt.deflevel"));
                            }
                        }
                    }
                    str2 = "volt.gt";
                }
                str3 = "volt.field";
                str2 = "volt.gt";
            }
            if (str4.isEmpty() || this._label == null || this._node.get("version").equals("1")) {
                return true;
            }
            if (ViewHelper.hasBind(this._node)) {
                treeNode.set(this._node.get("field"), ViewHelper.getBind(this._node));
            }
            String str21 = FormatterHelper.get(this._node, treeNode);
            if (str21.isEmpty()) {
                str21 = this._node.get("defval");
            }
            if (str21.isEmpty()) {
                return true;
            }
            str4.equals("lf_temp");
            this._sval = FormatterHelper.getval(this._node, treeNode);
            if (this._node.get("html").isEmpty()) {
                String str22 = str3;
                String str23 = ((Lang.get(this._node, "field_prefix") + treeNode.get(this._node.get("field_prefix_var"))) + Lang.get(this._node, "quota")) + str21;
                if (!this._node.get("field1").isEmpty()) {
                    str23 = str23 + treeNode.get(this._node.get("field1"));
                }
                if (!this._node.get("field2").isEmpty()) {
                    str23 = str23 + treeNode.get(this._node.get("field2"));
                }
                if (!this._node.get("field3").isEmpty()) {
                    str23 = str23 + treeNode.get(this._node.get("field3"));
                }
                if (!this._node.get("field4").isEmpty()) {
                    str23 = str23 + treeNode.get(this._node.get("field4"));
                }
                this._label.setText((str23 + Lang.get(this._node, "field_subfix")) + treeNode.get(this._node.get("field_subvar")));
                if (this._node.get("temp.enable").equals("1")) {
                    int i2 = treeNode.getInt("lloc.temp");
                    if (i2 > this._node.getInt("temp.gt")) {
                        String str24 = this._node.get("temp.gtclr");
                        if (!str24.isEmpty()) {
                            this._label.setTextColor(DensityUtil.getRgb(str24));
                        }
                        String str25 = this._node.get("temp.field");
                        if (!str25.isEmpty()) {
                            treeNode.set(str25, this._node.get("temp.gtlevel"));
                        }
                    } else if (i2 < this._node.getInt("temp.lt")) {
                        String str26 = this._node.get("temp.ltclr");
                        if (!str26.isEmpty()) {
                            this._label.setTextColor(DensityUtil.getRgb(str26));
                        }
                        String str27 = this._node.get("temp.field");
                        if (!str27.isEmpty()) {
                            treeNode.set(str27, this._node.get("temp.gtlevel"));
                        }
                    } else {
                        String str28 = this._node.get(str);
                        if (!str28.isEmpty()) {
                            this._label.setTextColor(DensityUtil.getRgb(str28));
                        }
                        String str29 = this._node.get("temp.field");
                        if (!str29.isEmpty()) {
                            treeNode.set(str29, this._node.get("temp.deflevel"));
                        }
                    }
                } else if (this._node.get("volt.enable").equals("1")) {
                    if (treeNode.getInt("lloc.volt") > this._node.getInt(str2)) {
                        String str30 = this._node.get(str10);
                        if (!str30.isEmpty()) {
                            this._label.setTextColor(DensityUtil.getRgb(str30));
                        }
                        String str31 = this._node.get(str22);
                        if (!str31.isEmpty()) {
                            treeNode.set(str31, this._node.get("volt.gtlevel"));
                        }
                    } else {
                        String str32 = this._node.get(str9);
                        if (!str32.isEmpty()) {
                            this._label.setTextColor(DensityUtil.getRgb(str32));
                        }
                        String str33 = this._node.get(str22);
                        if (!str33.isEmpty()) {
                            treeNode.set(str33, this._node.get("volt.deflevel"));
                        }
                    }
                }
            } else {
                try {
                    this._label.setText(Html.fromHtml(String.format(this._node.get("html"), Lang.get(this._node, "field_prefix"), this._node.get("quota"), str21, Lang.get(this._node, "field_subfix"))));
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
            return true;
        }
        if (this._label.getVisibility() == 0) {
            this._label.setVisibility(8);
        }
        return true;
    }
}
