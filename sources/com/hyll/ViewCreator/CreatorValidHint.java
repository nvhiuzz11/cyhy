package com.hyll.ViewCreator;

import android.graphics.Rect;
import android.graphics.Typeface;
import android.os.Handler;
import android.os.Looper;
import android.text.InputFilter;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.RelativeLayout;
import com.hyll.Cmd.CmdHelper;
import com.hyll.Cmd.IAction;
import com.hyll.Controller.ConfigActivity;
import com.hyll.Utils.DensityUtil;
import com.hyll.Utils.FontUtil;
import com.hyll.Utils.ImageLoader;
import com.hyll.Utils.Lang;
import com.hyll.Utils.ResUtil;
import com.hyll.Utils.TreeNode;
import com.hyll.View.MyRelativeLayout;
import com.hyll.cyhy2.R;
import com.lzy.okgo.OkGo;

/* loaded from: classes2.dex */
public class CreatorValidHint extends IViewCreator {
    Button _button;
    int _idx;
    ImageView _img;
    int _input;
    TreeNode _node;
    EditText _text;
    long _flag = 0;
    long _timer = 0;
    private View.OnClickListener btnClick = new View.OnClickListener() { // from class: com.hyll.ViewCreator.CreatorValidHint.1
        @Override // android.view.View.OnClickListener
        public void onClick(View view) {
            long jCurrentTimeMillis = System.currentTimeMillis() - CreatorValidHint.this._timer;
            if (CreatorValidHint.this._flag <= 0 || jCurrentTimeMillis >= OkGo.DEFAULT_MILLISECONDS) {
                CmdHelper.viewAction(CreatorValidHint.this._idx, CreatorValidHint.this._widget, CreatorValidHint.this._node, CreatorValidHint.this.hSend, CreatorValidHint.this._trans);
            }
        }
    };
    protected Handler handler = new Handler(Looper.getMainLooper());
    protected Runnable runnable = new Runnable() { // from class: com.hyll.ViewCreator.CreatorValidHint.2
        @Override // java.lang.Runnable
        public void run() {
            long jCurrentTimeMillis = System.currentTimeMillis() - CreatorValidHint.this._timer;
            if (CreatorValidHint.this._flag > 0 && jCurrentTimeMillis < OkGo.DEFAULT_MILLISECONDS) {
                CreatorValidHint.this._button.setText(((int) (60 - (jCurrentTimeMillis / 1000))) + "");
                CreatorValidHint.this.handler.postDelayed(this, 1000L);
            } else {
                CreatorValidHint.this._flag = 0L;
                CreatorValidHint.this._button.setText(Lang.get(CreatorValidHint.this._node, "valid"));
            }
        }
    };
    IAction.Delegate hSend = new IAction.Delegate() { // from class: com.hyll.ViewCreator.CreatorValidHint.3
        @Override // com.hyll.Cmd.IAction.Delegate
        public void beginExecute(int i, TreeNode treeNode) {
        }

        @Override // com.hyll.Cmd.IAction.Delegate
        public void endExecute(int i, TreeNode treeNode) {
        }

        @Override // com.hyll.Cmd.IAction.Delegate
        public void finishExecute(int i, TreeNode treeNode) {
            if (i == 0) {
                CreatorValidHint.this.onStart();
            } else {
                CreatorValidHint.this._flag = 0L;
                CreatorValidHint.this._timer = 0L;
            }
        }

        @Override // com.hyll.Cmd.IAction.Delegate
        public void exceptinExecute(int i, TreeNode treeNode) {
            CreatorValidHint.this._flag = 0L;
            CreatorValidHint.this._timer = 0L;
        }
    };

    @Override // com.hyll.ViewCreator.IViewCreator
    public boolean updateField(TreeNode treeNode) {
        return true;
    }

    @Override // com.hyll.ViewCreator.IViewCreator
    public boolean verify() {
        return false;
    }

    @Override // com.hyll.ViewCreator.IViewCreator
    public int create(int i, MyRelativeLayout myRelativeLayout, TreeNode treeNode, Rect rect, float f) {
        RelativeLayout.LayoutParams layoutParams;
        Typeface font;
        float f2 = treeNode.getFloat("scale");
        this._node = treeNode;
        float fDip2px = DensityUtil.dip2px(myRelativeLayout.getContext(), this._node.getInt("style.text.ems"));
        this._idx = i;
        float f3 = ((double) f2) < 0.01d ? 0.0f : (1.0f - f2) / 2.0f;
        RelativeLayout.LayoutParams layoutParams2 = new RelativeLayout.LayoutParams(-1, -1);
        layoutParams2.leftMargin = (int) (rect.left + (rect.width() * f3));
        layoutParams2.topMargin = (int) (rect.top + (rect.height() * 0.05f));
        layoutParams2.width = (int) (rect.width() - ((rect.width() * f3) * 2.0f));
        layoutParams2.height = (int) (rect.height() * 0.9f);
        RelativeLayout.LayoutParams layoutParams3 = new RelativeLayout.LayoutParams(-1, -1);
        layoutParams3.width = layoutParams2.height * 2;
        layoutParams3.leftMargin = (layoutParams2.leftMargin + layoutParams2.width) - layoutParams3.width;
        layoutParams3.topMargin = (int) (rect.top + (rect.height() * 0.05d));
        layoutParams3.height = (int) (rect.height() * 0.8d);
        layoutParams3.width = layoutParams2.height * 2;
        EditText editText = new EditText(myRelativeLayout.getContext());
        this._text = editText;
        editText.setHint(Lang.get(treeNode, "hint"));
        this._text.setTextSize((float) (DensityUtil.px2dip(myRelativeLayout.getContext(), rect.height()) * 0.35d));
        this._text.setGravity(19);
        this._text.setInputType(2);
        Button button = new Button(myRelativeLayout.getContext());
        this._button = button;
        button.setText(Lang.get(treeNode, "valid"));
        this._button.setTextSize((float) (DensityUtil.px2dip(myRelativeLayout.getContext(), rect.height()) * 0.35d));
        this._button.setGravity(17);
        this._button.setBackgroundResource(R.drawable.transparent);
        this._button.setTextColor(DensityUtil.getRgb("8fc3e4"));
        String str = this._node.get("icon");
        if (str.isEmpty()) {
            layoutParams = null;
        } else {
            layoutParams = new RelativeLayout.LayoutParams(-1, -1);
            layoutParams.topMargin = (int) (layoutParams2.topMargin + (rect.height() * 0.1f));
            layoutParams.width = (int) (rect.height() * 0.7d);
            layoutParams.height = (int) (rect.height() * 0.7f);
            layoutParams.leftMargin = (int) (layoutParams2.leftMargin + (fDip2px * 0.15d));
            ImageView imageView = new ImageView(myRelativeLayout.getContext());
            this._img = imageView;
            imageView.setBackground(ImageLoader.getDrawable(ConfigActivity.topActivity(), str));
        }
        if (this._node.has("style.text")) {
            String str2 = this._node.get("style.text.length");
            if (!str2.isEmpty()) {
                this._text.setFilters(new InputFilter[]{new InputFilter.LengthFilter(Integer.parseInt(str2))});
            }
            String str3 = this._node.get("style.text.color");
            if (!str3.isEmpty()) {
                this._text.setTextColor(DensityUtil.getRgb(str3));
            }
            String str4 = this._node.get("style.text.background");
            if (str4.equalsIgnoreCase("transparent")) {
                this._text.setBackgroundResource(R.drawable.transparent);
            } else if (!str4.isEmpty()) {
                if (str4.charAt(0) == '@') {
                    int draw = ResUtil.getDraw(str4);
                    if (draw > 0) {
                        this._text.setBackgroundResource(draw);
                    }
                } else {
                    this._text.setBackground(ImageLoader.getDrawable(ConfigActivity.topActivity(), str4));
                }
            }
            String str5 = this._node.get("style.text.font");
            if (!str5.isEmpty() && (font = FontUtil.getFont(myRelativeLayout.getContext(), str5)) != null) {
                this._text.setTypeface(font);
            }
            if (!this._node.get("style.text.ems").isEmpty()) {
                this._text.setPadding(DensityUtil.dip2px(myRelativeLayout.getContext(), this._node.getInt("style.text.ems")), 0, 0, 0);
            }
        }
        if (this._node.has("style.button")) {
            float f4 = this._node.getFloat("style.text.scale");
            if (f4 > 0.01d) {
                this._button.setTextSize(DensityUtil.px2dip(myRelativeLayout.getContext(), rect.height()) * f4);
            }
            String str6 = this._node.get("style.button.color");
            if (!str6.isEmpty()) {
                this._button.setTextColor(DensityUtil.getRgb(str6));
            }
            String str7 = this._node.get("style.button.background");
            if (str7.equalsIgnoreCase("transparent")) {
                this._button.setBackgroundResource(R.drawable.transparent);
            } else if (!str7.isEmpty()) {
                if (str7.charAt(0) == '@') {
                    int draw2 = ResUtil.getDraw(str7);
                    if (draw2 > 0) {
                        this._button.setBackgroundResource(draw2);
                    }
                } else {
                    this._button.setBackground(ImageLoader.getDrawable(ConfigActivity.topActivity(), str7));
                }
            }
        }
        myRelativeLayout.addView(this._text, layoutParams2);
        myRelativeLayout.addView(this._button, layoutParams3);
        View view = this._img;
        if (view != null && layoutParams != null) {
            myRelativeLayout.addView(view, layoutParams);
        }
        this._button.setOnClickListener(this.btnClick);
        if (treeNode.get("separator.enable").compareTo("1") == 0) {
            View view2 = new View(myRelativeLayout.getContext());
            view2.setBackgroundColor(myRelativeLayout.getResources().getColor(R.color.devide_line));
            RelativeLayout.LayoutParams layoutParams4 = new RelativeLayout.LayoutParams(-1, -1);
            layoutParams4.leftMargin = rect.left;
            layoutParams4.topMargin = (rect.top + rect.height()) - 1;
            layoutParams4.width = rect.width();
            layoutParams4.height = 1;
            myRelativeLayout.addView(view2, layoutParams4);
        }
        return rect.height();
    }

    @Override // com.hyll.ViewCreator.IViewCreator
    public boolean setField(TreeNode treeNode) {
        if (this._text == null || treeNode == null) {
            return false;
        }
        treeNode.set(this._node.get("field"), this._text.getText().toString());
        return true;
    }

    @Override // com.hyll.ViewCreator.IViewCreator
    public String getLabel() {
        return this._node.get("field");
    }

    void onStart() {
        this._timer = System.currentTimeMillis();
        this._flag = 1L;
        this._button.setText("60");
        this.handler.postDelayed(this.runnable, 1000L);
    }
}
