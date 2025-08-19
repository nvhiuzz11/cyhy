package com.hyll.ViewCreator;

import android.app.Dialog;
import android.content.DialogInterface;
import android.content.res.Resources;
import android.graphics.Rect;
import android.text.Html;
import android.text.Spannable;
import android.text.SpannableStringBuilder;
import android.text.TextPaint;
import android.text.method.LinkMovementMethod;
import android.text.style.ClickableSpan;
import android.text.style.URLSpan;
import android.view.KeyEvent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.CompoundButton;
import android.widget.ImageView;
import android.widget.RelativeLayout;
import androidx.core.app.NotificationCompat;
import androidx.core.internal.view.SupportMenu;
import com.hyll.Activity.MainActivity;
import com.hyll.Cmd.CmdHelper;
import com.hyll.Controller.ConfigActivity;
import com.hyll.Utils.DensityUtil;
import com.hyll.Utils.Lang;
import com.hyll.Utils.TreeNode;
import com.hyll.Utils.UtilsApp;
import com.hyll.View.MyRelativeLayout;
import com.hyll.cyhy2.R;
import com.hyll.export.UtilsVar;
import com.tencent.open.SocialConstants;
import java.util.Timer;
import java.util.TimerTask;

/* loaded from: classes2.dex */
public class CreatorListCheck extends IViewCreator {
    static String _agreement = "";
    public ImageView _arrow;
    CheckBox _check;
    String _hidden_field;
    RelativeLayout _layout;
    String _mode = "";
    private View.OnClickListener onClick = new View.OnClickListener() { // from class: com.hyll.ViewCreator.CreatorListCheck.2
        @Override // android.view.View.OnClickListener
        public void onClick(View view) throws Resources.NotFoundException {
            ConfigActivity.topActivity().removeWidget();
            CmdHelper.viewAction(CreatorListCheck.this._vidx, CreatorListCheck.this._widget, CreatorListCheck.this._node, null, CreatorListCheck.this._trans);
        }
    };
    DialogInterface.OnKeyListener dlbBack = new DialogInterface.OnKeyListener() { // from class: com.hyll.ViewCreator.CreatorListCheck.7
        @Override // android.content.DialogInterface.OnKeyListener
        public boolean onKey(DialogInterface dialogInterface, int i, KeyEvent keyEvent) {
            CreatorListCheck.this.loadingDialog.dismiss();
            return true;
        }
    };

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
        this._check.setText(Lang.get(this._node, "label"));
    }

    @Override // com.hyll.ViewCreator.IViewCreator
    public int create(int i, MyRelativeLayout myRelativeLayout, TreeNode treeNode, Rect rect, float f) {
        treeNode.getFloat("offset");
        this._vidx = i;
        this._trans = myRelativeLayout.trans();
        this._node = treeNode;
        this._parent = myRelativeLayout;
        this._prect = new Rect(rect);
        this._check = new CheckBox(myRelativeLayout.getContext());
        this._layout = new RelativeLayout(myRelativeLayout.getContext());
        this._check.setButtonDrawable(R.drawable.check_box);
        initSizeFlat();
        String str = treeNode.get("visibile.field");
        this._hidden_field = str;
        if (str.isEmpty()) {
            this._hidden_field = treeNode.get("field");
        }
        if (f < 0.1d) {
            f = 0.33f;
        }
        styleCheck(this._check);
        styleListBackground(this._layout, rect);
        styleSeparator(this._layout, rect);
        addListIcon(this._layout, rect);
        addListArrow(this._layout, rect);
        setListCheckLayoutParams(this._layout, this._check, rect, f);
        this._check.setPadding((int) (this.ih * 0.3f), 0, 0, 0);
        if (!this._node.get("style.check").isEmpty()) {
            this._check.setButtonDrawable(DensityUtil.getLayerCheck(this._node));
        }
        boolean z = true;
        this._layout.setClickable(true);
        if (this._node.get("field").equals("agreement")) {
            this._check.setChecked(false);
            if (Lang.get(treeNode, "html").isEmpty()) {
                String str2 = Lang.get(this._node, "field_prefix");
                if (Lang.get(this._node, NotificationCompat.CATEGORY_SERVICE).isEmpty()) {
                    z = false;
                } else {
                    str2 = str2 + "<big> <a href='service'>" + Lang.get(this._node, NotificationCompat.CATEGORY_SERVICE) + "</a> </big>";
                }
                if (!Lang.get(this._node, "privacy").isEmpty()) {
                    if (z) {
                        str2 = str2 + Lang.get(this._node, "quota");
                    }
                    str2 = str2 + "<big> <a href='privacy'>" + Lang.get(this._node, "privacy") + "</a> </big>";
                }
                if (!Lang.get(this._node, "pay").isEmpty()) {
                    if (z) {
                        str2 = str2 + Lang.get(this._node, "quota");
                    }
                    str2 = str2 + "<big> <a href='pay'>" + Lang.get(this._node, "pay") + "</a> </big>";
                }
                if (!Lang.get(this._node, "other").isEmpty()) {
                    if (z) {
                        str2 = str2 + Lang.get(this._node, "other");
                    }
                    str2 = str2 + "<big> <a href='other'>" + Lang.get(this._node, "other") + "</a> </big>";
                }
                this._check.setText(Html.fromHtml(str2));
            } else {
                this._check.setText(Html.fromHtml(Lang.get(treeNode, "html")));
            }
            this._check.setMovementMethod(LinkMovementMethod.getInstance());
            CharSequence text = this._check.getText();
            if (text instanceof Spannable) {
                int length = text.length();
                Spannable spannable = (Spannable) this._check.getText();
                URLSpan[] uRLSpanArr = (URLSpan[]) spannable.getSpans(0, length, URLSpan.class);
                SpannableStringBuilder spannableStringBuilder = new SpannableStringBuilder(text);
                spannableStringBuilder.clearSpans();
                for (URLSpan uRLSpan : uRLSpanArr) {
                    spannableStringBuilder.setSpan(new MyClickSpan(uRLSpan.getURL()), spannable.getSpanStart(uRLSpan), spannable.getSpanEnd(uRLSpan), 33);
                }
                this._check.setText(spannableStringBuilder);
            }
        } else {
            this._check.setText(Lang.get(treeNode, "label"));
        }
        RelativeLayout.LayoutParams layoutParams = new RelativeLayout.LayoutParams(-1, -1);
        layoutParams.leftMargin = rect.left;
        layoutParams.topMargin = rect.top;
        layoutParams.width = rect.width();
        layoutParams.height = rect.height();
        String str3 = this._node.get("text");
        if (str3.isEmpty()) {
            str3 = this._node.get(SocialConstants.PARAM_APP_DESC);
        }
        if (str3.isEmpty() && this._node.get("field").isEmpty()) {
            str3 = " ";
        }
        if (str3.isEmpty() && ViewHelper.hasBind(treeNode)) {
            ViewHelper.getBind(treeNode);
        }
        if (!treeNode.get("initload").isEmpty()) {
            this._check.setChecked(UtilsVar.getString("field." + treeNode.get("initload")).equals("1"));
        }
        myRelativeLayout.addView(this._layout, layoutParams);
        this._check.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() { // from class: com.hyll.ViewCreator.CreatorListCheck.1
            @Override // android.widget.CompoundButton.OnCheckedChangeListener
            public void onCheckedChanged(CompoundButton compoundButton, boolean z2) {
                if (z2 && CreatorListCheck.this._node.get("field").equals("agreement") && CreatorListCheck.this._node.get("force").equals("1")) {
                    CreatorListCheck.this.checkCheck();
                }
            }
        });
        return rect.height();
    }

    private class MyClickSpan extends ClickableSpan {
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
            CreatorListCheck.this._mode = this._url;
            CreatorListCheck.this.createLoadingDialog();
            CreatorListCheck.this._check.setChecked(false);
        }
    }

    @Override // com.hyll.ViewCreator.IViewCreator
    public boolean setField(TreeNode treeNode) {
        String str = this._node.get("field");
        if (treeNode == null || str.isEmpty()) {
            return true;
        }
        if (this._check != null) {
            treeNode.set(this._node.get("field"), this._check.isChecked() ? "1" : "0");
        }
        if (!this._node.get("initsave").isEmpty()) {
            UtilsVar.setString("field." + this._node.get("initsave"), this._check.isChecked() ? "1" : "0");
        }
        return true;
    }

    @Override // com.hyll.ViewCreator.IViewCreator
    public boolean updateField(TreeNode treeNode) {
        String str = this._node.get("field");
        TreeNode treeNodeNode = this._node.node("visibile");
        if (treeNode != null && !str.isEmpty() && !this._hidden_field.isEmpty()) {
            if (this._hidden_field.equals("sysrun.lphone")) {
                this._hidden_field = "sysrun.lphone";
            }
            String str2 = treeNode.get(this._hidden_field);
            if (str2.isEmpty()) {
                str2 = !treeNodeNode.get("empty").isEmpty() ? "empty" : "default";
            }
            String str3 = treeNodeNode.get(str2);
            if (str3.isEmpty()) {
                str3 = treeNodeNode.get("default");
            }
            if (str3.equals("1") || str3.equals("true")) {
                if (this._layout.getVisibility() == 8) {
                    this._layout.setVisibility(0);
                }
            } else {
                if (!str3.isEmpty() && this._layout.getVisibility() == 0) {
                    this._layout.setVisibility(8);
                }
                return true;
            }
        }
        return true;
    }

    public Dialog createLoadingDialog() {
        View viewInflate = LayoutInflater.from(ConfigActivity.topActivity()).inflate(R.layout.dialog_privacy, (ViewGroup) null);
        RelativeLayout relativeLayout = (RelativeLayout) viewInflate.findViewById(R.id.dialog_view);
        Button button = (Button) viewInflate.findViewById(R.id.ok);
        Button button2 = (Button) viewInflate.findViewById(R.id.cancel);
        WebView webView = (WebView) viewInflate.findViewById(R.id.webview);
        ViewGroup.LayoutParams layoutParams = webView.getLayoutParams();
        layoutParams.height = (int) (MainActivity._app_height * 0.7f);
        layoutParams.width = -1;
        webView.setLayoutParams(layoutParams);
        String str = UtilsApp.gsAppCfg().get("widget.agreement." + this._mode);
        if (str.isEmpty()) {
            str = "http://d.zxy268.com/app/common/" + Lang.get("lang.sys.language.code") + "/" + this._mode + ".html";
        }
        webView.loadUrl(str);
        this._delay = this._node.getInt("locktime");
        if (this._delay < 6) {
            this._delay = 6;
        }
        button.setText(Lang.get("lang.web.privacy.ok") + "(" + this._delay + ")");
        button2.setText(Lang.get("lang.web.privacy.cancel"));
        button.setEnabled(false);
        webView.setWebViewClient(new AnonymousClass3(button));
        this.loadingDialog = new Dialog(ConfigActivity.topActivity(), R.style.loading_dialog);
        this.loadingDialog.setCancelable(false);
        this.loadingDialog.setCanceledOnTouchOutside(false);
        this.loadingDialog.setContentView(relativeLayout, new RelativeLayout.LayoutParams(-1, -1));
        Window window = this.loadingDialog.getWindow();
        WindowManager.LayoutParams attributes = window.getAttributes();
        attributes.width = -1;
        attributes.height = -2;
        window.setGravity(17);
        window.setAttributes(attributes);
        window.setWindowAnimations(R.style.PopWindowAnimStyle);
        button.setOnClickListener(new View.OnClickListener() { // from class: com.hyll.ViewCreator.CreatorListCheck.4
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                CreatorListCheck.this.loadingDialog.dismiss();
                if (!CreatorListCheck._agreement.contains(CreatorListCheck.this._mode)) {
                    CreatorListCheck._agreement += "," + CreatorListCheck.this._mode;
                }
                CreatorListCheck.this.checkCheck();
            }
        });
        button2.setOnClickListener(new View.OnClickListener() { // from class: com.hyll.ViewCreator.CreatorListCheck.5
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                CreatorListCheck.this.loadingDialog.dismiss();
                CreatorListCheck.this._check.setChecked(false);
            }
        });
        this.loadingDialog.setOnKeyListener(this.dlbBack);
        ConfigActivity.topActivity().runOnUiThread(new Runnable() { // from class: com.hyll.ViewCreator.CreatorListCheck.6
            @Override // java.lang.Runnable
            public void run() {
                CreatorListCheck.this.loadingDialog.show();
            }
        });
        return this.loadingDialog;
    }

    /* renamed from: com.hyll.ViewCreator.CreatorListCheck$3, reason: invalid class name */
    class AnonymousClass3 extends WebViewClient {
        final /* synthetic */ Button val$ok;

        AnonymousClass3(Button button) {
            this.val$ok = button;
        }

        @Override // android.webkit.WebViewClient
        public void onPageFinished(WebView webView, String str) {
            super.onPageFinished(webView, str);
            final Timer timer = new Timer();
            timer.schedule(new TimerTask() { // from class: com.hyll.ViewCreator.CreatorListCheck.3.1
                @Override // java.util.TimerTask, java.lang.Runnable
                public void run() {
                    CreatorListCheck creatorListCheck = CreatorListCheck.this;
                    creatorListCheck._delay--;
                    if (CreatorListCheck.this._delay > 0) {
                        MainActivity._mainAct.runOnUiThread(new Runnable() { // from class: com.hyll.ViewCreator.CreatorListCheck.3.1.1
                            @Override // java.lang.Runnable
                            public void run() {
                                AnonymousClass3.this.val$ok.setText(Lang.get("lang.web.privacy.ok") + "(" + CreatorListCheck.this._delay + ")");
                            }
                        });
                    } else {
                        MainActivity._mainAct.runOnUiThread(new Runnable() { // from class: com.hyll.ViewCreator.CreatorListCheck.3.1.2
                            @Override // java.lang.Runnable
                            public void run() {
                                AnonymousClass3.this.val$ok.setText(Lang.get("lang.web.privacy.ok"));
                                AnonymousClass3.this.val$ok.setEnabled(true);
                                AnonymousClass3.this.val$ok.setTextColor(SupportMenu.CATEGORY_MASK);
                            }
                        });
                        timer.cancel();
                    }
                }
            }, 1000L, 1000L);
        }
    }

    public void checkCheck() {
        if (!this._node.get(NotificationCompat.CATEGORY_SERVICE).isEmpty() && !_agreement.contains(NotificationCompat.CATEGORY_SERVICE)) {
            this._check.setChecked(false);
        } else if (!this._node.get("privacy").isEmpty() && !_agreement.contains("privacy")) {
            this._check.setChecked(false);
        } else {
            this._check.setChecked(true);
        }
    }
}
