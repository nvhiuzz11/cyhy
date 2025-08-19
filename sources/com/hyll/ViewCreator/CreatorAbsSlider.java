package com.hyll.ViewCreator;

import android.graphics.Rect;
import android.graphics.drawable.Drawable;
import android.view.ViewGroup;
import android.widget.RelativeLayout;
import android.widget.SeekBar;
import android.widget.TextView;
import androidx.core.view.ViewCompat;
import com.hyll.Cmd.CmdHelper;
import com.hyll.Cmd.IAction;
import com.hyll.Controller.ConfigActivity;
import com.hyll.Formatter.FormatterHelper;
import com.hyll.Utils.DensityUtil;
import com.hyll.Utils.ImageLoader;
import com.hyll.Utils.Lang;
import com.hyll.Utils.TreeNode;
import com.hyll.Utils.UtilsField;
import com.hyll.View.LImageView;
import com.hyll.View.MyRelativeLayout;
import com.hyll.cyhy2.R;

/* loaded from: classes2.dex */
public class CreatorAbsSlider extends IViewCreator implements IAction.Delegate {
    String _bind;
    LImageView _fg;
    MyRelativeLayout _layout;
    int _min;
    int _oval;
    SeekBar _slider;
    long _t;
    TextView _text;
    int _val;
    LImageView _bg = null;
    long _stime = 0;
    SeekBar.OnSeekBarChangeListener listener = new SeekBar.OnSeekBarChangeListener() { // from class: com.hyll.ViewCreator.CreatorAbsSlider.1
        @Override // android.widget.SeekBar.OnSeekBarChangeListener
        public void onProgressChanged(SeekBar seekBar, int i, boolean z) {
            if (CreatorAbsSlider.this._bind.isEmpty()) {
                CreatorAbsSlider.this._text.setText((CreatorAbsSlider.this._min + i) + "");
            } else {
                IViewCreator creator = ViewHelper.getCreator(CreatorAbsSlider.this._vidx, CreatorAbsSlider.this._bind);
                if (creator != null && creator.getTextView() != null) {
                    creator.getTextView().setText((CreatorAbsSlider.this._min + i) + "");
                }
            }
            CreatorAbsSlider creatorAbsSlider = CreatorAbsSlider.this;
            creatorAbsSlider._val = i + creatorAbsSlider._min;
            CreatorAbsSlider.this._stime = System.currentTimeMillis();
            CreatorAbsSlider.this.updateImgs();
        }

        @Override // android.widget.SeekBar.OnSeekBarChangeListener
        public void onStartTrackingTouch(SeekBar seekBar) {
            if (CreatorAbsSlider.this._bind.isEmpty() && CreatorAbsSlider.this._bg == null) {
                CreatorAbsSlider.this._text.setVisibility(0);
            }
        }

        @Override // android.widget.SeekBar.OnSeekBarChangeListener
        public void onStopTrackingTouch(SeekBar seekBar) {
            if (CreatorAbsSlider.this._bind.isEmpty() && CreatorAbsSlider.this._bg == null) {
                CreatorAbsSlider.this._text.setVisibility(8);
            }
            if (CreatorAbsSlider.this._node.get("sync").equals("0")) {
                if (ViewHelper.hasBind(CreatorAbsSlider.this._node)) {
                    ViewHelper.setBind(CreatorAbsSlider.this._vidx, CreatorAbsSlider.this._node, CreatorAbsSlider.this._val + "");
                    UtilsField.save();
                    return;
                }
                return;
            }
            int i = CreatorAbsSlider.this._vidx;
            TreeNode treeNode = CreatorAbsSlider.this._widget;
            TreeNode treeNode2 = CreatorAbsSlider.this._node;
            CreatorAbsSlider creatorAbsSlider = CreatorAbsSlider.this;
            CmdHelper.viewAction(i, treeNode, treeNode2, creatorAbsSlider, creatorAbsSlider._trans);
        }
    };

    @Override // com.hyll.Cmd.IAction.Delegate
    public void beginExecute(int i, TreeNode treeNode) {
    }

    @Override // com.hyll.ViewCreator.IViewCreator
    public void changeLang(TreeNode treeNode) {
    }

    @Override // com.hyll.Cmd.IAction.Delegate
    public void endExecute(int i, TreeNode treeNode) {
    }

    @Override // com.hyll.Cmd.IAction.Delegate
    public void finishExecute(int i, TreeNode treeNode) {
    }

    @Override // com.hyll.ViewCreator.IViewCreator
    public String getLabel() {
        return null;
    }

    @Override // com.hyll.ViewCreator.IViewCreator
    public boolean verify() {
        return false;
    }

    @Override // com.hyll.ViewCreator.IViewCreator
    public int create(int i, MyRelativeLayout myRelativeLayout, TreeNode treeNode, Rect rect, float f) throws NumberFormatException {
        super.create(i, myRelativeLayout, treeNode, rect, f);
        this._layout = new MyRelativeLayout(myRelativeLayout.getContext());
        this._slider = (SeekBar) ConfigActivity.topActivity().getLayoutInflater().inflate(R.layout.widget_slider, (ViewGroup) null);
        this._text = new TextView(myRelativeLayout.getContext());
        this._gv = this._slider;
        this._vidx = i;
        this._trans = myRelativeLayout.trans();
        this._prect = new Rect(rect);
        this._node = treeNode;
        this._parent = myRelativeLayout;
        initSize();
        this._bind = this._node.get("bind");
        if (this.ih < DensityUtil.dip2px(myRelativeLayout.getContext(), 40.0f)) {
            this.it -= (DensityUtil.dip2px(myRelativeLayout.getContext(), 40.0f) - this.ih) / 2.0f;
            this.ih = DensityUtil.dip2px(myRelativeLayout.getContext(), 40.0f);
        }
        RelativeLayout.LayoutParams layoutParams = new RelativeLayout.LayoutParams(-1, -1);
        layoutParams.leftMargin = (int) this.il;
        layoutParams.topMargin = (int) (this.it - 10.0f);
        layoutParams.width = (int) this.iw;
        layoutParams.height = (int) this.ih;
        RelativeLayout.LayoutParams layoutParams2 = new RelativeLayout.LayoutParams(-1, -1);
        layoutParams2.leftMargin = (int) this.il;
        layoutParams2.topMargin = 0;
        layoutParams2.width = (int) this.iw;
        layoutParams2.height = (int) this.ih;
        this._min = this._node.getInt("min");
        this._slider.setMax(this._node.getInt("max") - this._min);
        this._text.setGravity(17);
        this._text.setTextSize(this.ih * 0.7f * 0.3f);
        this._text.setVisibility(8);
        styleLabel(this._text);
        if (!treeNode.get("visibile.default").equals("1")) {
            this._slider.setVisibility(8);
        }
        if (ViewHelper.hasBind(treeNode)) {
            new TreeNode();
            String bind = ViewHelper.getBind(treeNode);
            if (bind.isEmpty() && !this._node.get("default").isEmpty()) {
                bind = this._node.get("default");
            }
            try {
                int i2 = Integer.parseInt(bind);
                this._val = i2;
                int i3 = this._min;
                if (i2 >= i3) {
                    this._slider.setProgress(i2 - i3);
                }
            } catch (NumberFormatException e) {
                e.printStackTrace();
            }
            this._node.get("field");
            this._node.get("default");
            if (ViewHelper.getBind(this._node).isEmpty() && this._node.get("update").equals("1") && this._node.get("action_query").isEmpty()) {
                this._t = System.currentTimeMillis();
                if (this._node.get("sync").equals("1")) {
                    CmdHelper.viewAction(this._vidx, this._widget, this._node.node("action_query"), this, this._trans);
                }
            }
        }
        this._slider.setOnSeekBarChangeListener(this.listener);
        RelativeLayout.LayoutParams layoutParams3 = new RelativeLayout.LayoutParams(-1, -1);
        layoutParams3.leftMargin = 0;
        layoutParams3.topMargin = 0;
        layoutParams3.width = (int) this.iw;
        layoutParams3.height = (int) this.ih;
        myRelativeLayout.addView(this._layout, layoutParams);
        if (!this._node.get("slider.background").isEmpty()) {
            this._bg = new LImageView(myRelativeLayout.getContext());
            this._fg = new LImageView(myRelativeLayout.getContext());
            layoutParams2.leftMargin = (int) this.il;
            layoutParams2.topMargin = 0;
            layoutParams2.width = (int) this.iw;
            layoutParams2.height = (int) this.ih;
            this._slider.setThumb(ImageLoader.getDrawable(this._parent.getContext(), this._node.get("slider.thumb")));
            Drawable drawable = ImageLoader.getDrawable(this._parent.getContext(), "images/transparent.png");
            this._slider.setProgressDrawable(drawable);
            this._slider.setForeground(drawable);
            this._bg.setImage(this._node.get("slider.background"));
            this._fg.setImage(this._node.get("slider.foreground"));
            this._layout.addView(this._bg, layoutParams3);
            this._layout.addView(this._fg, layoutParams3);
            this._layout.addView(this._slider, layoutParams3);
            this._layout.addView(this._text, layoutParams2);
        } else {
            this._layout.addView(this._slider, layoutParams3);
            this._layout.addView(this._text, layoutParams2);
        }
        if (this._bind.isEmpty()) {
            this._text.setVisibility(8);
        }
        return rect.height();
    }

    @Override // com.hyll.ViewCreator.IViewCreator
    public boolean setField(TreeNode treeNode) {
        treeNode.set(this._node.get("field"), this._val + "");
        return true;
    }

    public void updateImgs() {
        if (this._bg != null) {
            RelativeLayout.LayoutParams layoutParams = new RelativeLayout.LayoutParams(-1, -1);
            layoutParams.leftMargin = 0;
            layoutParams.topMargin = 0;
            layoutParams.width = (int) (this.iw * (this._slider.getProgress() / this._slider.getMax()));
            layoutParams.height = (int) this.ih;
            this._fg.setLayoutParams(layoutParams);
            if (layoutParams.width < this.iw * 0.2d) {
                layoutParams = new RelativeLayout.LayoutParams(-1, -1);
                layoutParams.leftMargin = (int) (this.iw * (this._slider.getProgress() / this._slider.getMax()));
                layoutParams.topMargin = 0;
                layoutParams.width = (int) (this.iw * 0.5d);
                layoutParams.height = (int) this.ih;
                this._text.setTextAlignment(3);
                this._text.setTextColor(DensityUtil.getArgb(this._node.get("style.label.color")) ^ ViewCompat.MEASURED_SIZE_MASK);
            } else {
                this._text.setTextAlignment(5);
                this._text.setTextColor(DensityUtil.getArgb(this._node.get("style.label.color")));
            }
            this._text.setLayoutParams(layoutParams);
            if (this._text.getVisibility() != 0) {
                this._text.setVisibility(0);
            }
            this._text.setText((this._min + this._slider.getProgress()) + Lang.get(this._node.get("subfix")));
        }
    }

    @Override // com.hyll.ViewCreator.IViewCreator
    public boolean updateField(final TreeNode treeNode) {
        if (System.currentTimeMillis() - this._stime >= 8000 && this._slider != null && !this._node.get("field").isEmpty()) {
            ConfigActivity.topActivity().runOnUiThread(new Runnable() { // from class: com.hyll.ViewCreator.CreatorAbsSlider.2
                @Override // java.lang.Runnable
                public void run() {
                    try {
                        if (ViewHelper.hasBind(CreatorAbsSlider.this._node)) {
                            if (ViewHelper.getBind(CreatorAbsSlider.this._node).isEmpty() && CreatorAbsSlider.this._node.get("update").equals("1")) {
                                long jCurrentTimeMillis = System.currentTimeMillis();
                                if (!CreatorAbsSlider.this._node.get("action_query").isEmpty() || jCurrentTimeMillis - CreatorAbsSlider.this._t <= 10000) {
                                    return;
                                }
                                CreatorAbsSlider.this._t = jCurrentTimeMillis;
                                if (CreatorAbsSlider.this._node.get("sync").equals("0")) {
                                    if (CreatorAbsSlider.this._val - CreatorAbsSlider.this._min >= 0) {
                                        CreatorAbsSlider.this._slider.setOnSeekBarChangeListener(null);
                                        CreatorAbsSlider.this._slider.setProgress(CreatorAbsSlider.this._val - CreatorAbsSlider.this._min);
                                        CreatorAbsSlider.this._slider.setOnSeekBarChangeListener(CreatorAbsSlider.this.listener);
                                        CreatorAbsSlider.this.updateImgs();
                                        return;
                                    }
                                    return;
                                }
                                TreeNode treeNodeNode = CreatorAbsSlider.this._node.node("action_query");
                                int i = CreatorAbsSlider.this._vidx;
                                TreeNode treeNode2 = CreatorAbsSlider.this._widget;
                                CreatorAbsSlider creatorAbsSlider = CreatorAbsSlider.this;
                                CmdHelper.viewAction(i, treeNode2, treeNodeNode, creatorAbsSlider, creatorAbsSlider._trans);
                                return;
                            }
                            CreatorAbsSlider creatorAbsSlider2 = CreatorAbsSlider.this;
                            creatorAbsSlider2._val = Integer.parseInt(ViewHelper.getBind(creatorAbsSlider2._node));
                            CreatorAbsSlider.this._slider.setOnSeekBarChangeListener(null);
                            CreatorAbsSlider.this._slider.setProgress(CreatorAbsSlider.this._val - CreatorAbsSlider.this._min);
                            CreatorAbsSlider.this._slider.setOnSeekBarChangeListener(CreatorAbsSlider.this.listener);
                            CreatorAbsSlider.this.updateImgs();
                            return;
                        }
                        CreatorAbsSlider.this._node.get("field");
                        int i2 = 0;
                        try {
                            i2 = (int) Float.parseFloat(FormatterHelper.get(CreatorAbsSlider.this._node, treeNode));
                        } catch (Exception unused) {
                        }
                        CreatorAbsSlider.this._oval = i2;
                        CreatorAbsSlider.this._val = i2;
                        CreatorAbsSlider.this._slider.setOnSeekBarChangeListener(null);
                        CreatorAbsSlider.this._slider.setProgress(CreatorAbsSlider.this._val - CreatorAbsSlider.this._min);
                        CreatorAbsSlider.this._slider.setOnSeekBarChangeListener(CreatorAbsSlider.this.listener);
                        CreatorAbsSlider.this.updateImgs();
                    } catch (NumberFormatException unused2) {
                    }
                }
            });
        }
        return true;
    }

    @Override // com.hyll.Cmd.IAction.Delegate
    public void exceptinExecute(int i, TreeNode treeNode) {
        this._val = this._oval;
        ConfigActivity.topActivity().runOnUiThread(new Runnable() { // from class: com.hyll.ViewCreator.CreatorAbsSlider.3
            @Override // java.lang.Runnable
            public void run() {
                CreatorAbsSlider.this._slider.setProgress(CreatorAbsSlider.this._val - CreatorAbsSlider.this._min);
            }
        });
    }
}
