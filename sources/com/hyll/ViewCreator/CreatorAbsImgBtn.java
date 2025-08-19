package com.hyll.ViewCreator;

import android.graphics.Rect;
import android.os.Handler;
import android.os.Looper;
import android.os.Message;
import android.view.MotionEvent;
import android.view.View;
import android.widget.RelativeLayout;
import com.hyll.Cmd.CmdHelper;
import com.hyll.Utils.ImageLoader;
import com.hyll.Utils.MediaUtil;
import com.hyll.Utils.TreeNode;
import com.hyll.Utils.UtilsApp;
import com.hyll.View.LImageButton;
import com.hyll.View.MyRelativeLayout;

/* loaded from: classes2.dex */
public class CreatorAbsImgBtn extends IViewCreator {
    View _clickview;
    String _imgNor;
    String _imgSel;
    LImageButton _view;
    long _lsact = 0;
    int _count = 0;
    long _clkt = 0;
    boolean _cancelclick = false;
    Handler _h = new Handler(Looper.getMainLooper(), new Handler.Callback() { // from class: com.hyll.ViewCreator.CreatorAbsImgBtn.1
        @Override // android.os.Handler.Callback
        public boolean handleMessage(Message message) {
            long jCurrentTimeMillis = System.currentTimeMillis();
            if (jCurrentTimeMillis - CreatorAbsImgBtn.this._clkt > 700) {
                CmdHelper.viewAction(CreatorAbsImgBtn.this._vidx, CreatorAbsImgBtn.this._widget, CreatorAbsImgBtn.this._node, null, CreatorAbsImgBtn.this._trans);
                CreatorAbsImgBtn.this._count = 0;
                CreatorAbsImgBtn.this._lsact = jCurrentTimeMillis;
                UtilsApp.gsAppCfg().set("lock_field", "");
            }
            return false;
        }
    });

    @Override // com.hyll.ViewCreator.IViewCreator
    public String getLabel() {
        return null;
    }

    @Override // com.hyll.ViewCreator.IViewCreator
    public boolean verify() {
        return false;
    }

    @Override // com.hyll.ViewCreator.IViewCreator
    public void onResize() {
        initSize();
        RelativeLayout.LayoutParams layoutParams = new RelativeLayout.LayoutParams(-1, -1);
        layoutParams.leftMargin = (int) this.il;
        layoutParams.topMargin = (int) this.it;
        layoutParams.width = (int) this.iw;
        layoutParams.height = (int) this.ih;
        this._view.setLayoutParams(layoutParams);
    }

    @Override // com.hyll.ViewCreator.IViewCreator
    public int create(int i, MyRelativeLayout myRelativeLayout, TreeNode treeNode, Rect rect, float f) {
        super.create(i, myRelativeLayout, treeNode, rect, f);
        this._vidx = i;
        LImageButton lImageButton = new LImageButton(myRelativeLayout.getContext());
        this._view = lImageButton;
        this._gv = lImageButton;
        this._prect = new Rect(rect);
        this._node = treeNode;
        this._parent = myRelativeLayout;
        initSize();
        RelativeLayout.LayoutParams layoutParams = new RelativeLayout.LayoutParams(-1, -1);
        layoutParams.leftMargin = (int) this.il;
        layoutParams.topMargin = (int) this.it;
        layoutParams.width = (int) this.iw;
        layoutParams.height = (int) this.ih;
        this._imgNor = this._node.get("status.normal");
        this._imgSel = this._node.get("status.selected");
        float f2 = this._node.getFloat("status.alpha");
        if (!treeNode.get("visibile.default").equals("1")) {
            this._view.setVisibility(8);
        }
        LImageButton lImageButton2 = this._view;
        lImageButton2.setBackground(ImageLoader.getDrawable(lImageButton2.getContext(), this._imgNor));
        RelativeLayout.LayoutParams layoutParams2 = null;
        if (!this._imgNor.isEmpty() && this._imgNor.charAt(0) == '@') {
            this._view.setImage(this._imgNor);
        } else {
            this._clickview = this._view;
            if (this._node.has("event_bound")) {
                this._clickview = new View(myRelativeLayout.getContext());
                layoutParams2 = new RelativeLayout.LayoutParams(-1, -1);
                layoutParams2.leftMargin = (int) (this.il + (this._node.getFloat("event_bound.left") * myRelativeLayout._sx));
                layoutParams2.topMargin = (int) (this.it + (this._node.getFloat("event_bound.top") * myRelativeLayout._sx));
                layoutParams2.width = (int) (this._node.getFloat("event_bound.width") * myRelativeLayout._sx);
                layoutParams2.height = (int) (this._node.getFloat("event_bound.height") * myRelativeLayout._sx);
            }
            this._clickview.setOnTouchListener(new View.OnTouchListener() { // from class: com.hyll.ViewCreator.CreatorAbsImgBtn.2
                @Override // android.view.View.OnTouchListener
                public boolean onTouch(View view, MotionEvent motionEvent) {
                    if (CreatorAbsImgBtn.this._cancelclick) {
                        CreatorAbsImgBtn.this._cancelclick = false;
                        return true;
                    }
                    if (motionEvent.getAction() == 0 || motionEvent.getAction() == 11 || motionEvent.getAction() == 9 || motionEvent.getAction() == 2) {
                        if (!CreatorAbsImgBtn.this._imgSel.isEmpty()) {
                            CreatorAbsImgBtn.this._view.setBackground(ImageLoader.getDrawable(CreatorAbsImgBtn.this._view.getContext(), CreatorAbsImgBtn.this._imgSel));
                        }
                        if ((motionEvent.getAction() == 0 || motionEvent.getAction() == 11 || motionEvent.getAction() == 9) && !CreatorAbsImgBtn.this._node.get("audio").isEmpty()) {
                            MediaUtil.onMP(CreatorAbsImgBtn.this._node.get("audio"), CreatorAbsImgBtn.this._parent.getContext(), 0);
                        }
                    } else {
                        if (!CreatorAbsImgBtn.this._node.get("continue").isEmpty()) {
                            if (CreatorAbsImgBtn.this._node.has("lock_field")) {
                                UtilsApp.gsAppCfg().set("lock_field", CreatorAbsImgBtn.this._node.get("lock_field"));
                            }
                            CreatorAbsImgBtn.this._clkt = System.currentTimeMillis();
                            CreatorAbsImgBtn.this._count++;
                            CreatorAbsImgBtn.this._h.sendEmptyMessageDelayed(0, 750L);
                            CmdHelper.callAction(CreatorAbsImgBtn.this._node.get("continue"), CreatorAbsImgBtn.this._vidx, CreatorAbsImgBtn.this._trans);
                        }
                        CreatorAbsImgBtn.this._view.setBackground(ImageLoader.getDrawable(CreatorAbsImgBtn.this._view.getContext(), CreatorAbsImgBtn.this._imgNor));
                    }
                    return false;
                }
            });
        }
        this._clickview.setOnClickListener(new View.OnClickListener() { // from class: com.hyll.ViewCreator.CreatorAbsImgBtn.3
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                long jCurrentTimeMillis = System.currentTimeMillis();
                if (CreatorAbsImgBtn.this._node.get("continue").isEmpty()) {
                    if (jCurrentTimeMillis - CreatorAbsImgBtn.this._lsact >= 900 || CreatorAbsImgBtn.this._node.get("skipdelay").equals("1")) {
                        CreatorAbsImgBtn.this._lsact = jCurrentTimeMillis;
                        if (CreatorAbsImgBtn.this._node.has("action")) {
                            CmdHelper.viewAction(CreatorAbsImgBtn.this._vidx, CreatorAbsImgBtn.this._widget, CreatorAbsImgBtn.this._node, null, CreatorAbsImgBtn.this._trans);
                        }
                    }
                }
            }
        });
        if (this._node.has("longclick")) {
            this._clickview.setOnLongClickListener(new View.OnLongClickListener() { // from class: com.hyll.ViewCreator.CreatorAbsImgBtn.4
                @Override // android.view.View.OnLongClickListener
                public boolean onLongClick(View view) {
                    CreatorAbsImgBtn.this._cancelclick = true;
                    if (!CreatorAbsImgBtn.this._node.has("longclick")) {
                        return false;
                    }
                    CmdHelper.viewAction(CreatorAbsImgBtn.this._vidx, CreatorAbsImgBtn.this._widget, CreatorAbsImgBtn.this._node.node("longclick"), null, CreatorAbsImgBtn.this._trans);
                    return false;
                }
            });
        }
        if (f2 > 1.0E-4d) {
            this._view.setAlpha(f2);
        }
        myRelativeLayout.addView(this._view, layoutParams);
        if (layoutParams2 != null) {
            myRelativeLayout.addView(this._clickview, layoutParams2);
        }
        return 0;
    }

    @Override // com.hyll.ViewCreator.IViewCreator
    public boolean setField(TreeNode treeNode) {
        if (this._count <= 0 || this._node.get("field").isEmpty()) {
            return true;
        }
        treeNode.set(this._node.get("field"), this._count + "");
        return true;
    }

    @Override // com.hyll.ViewCreator.IViewCreator
    public boolean updateField(TreeNode treeNode) {
        TreeNode treeNodeNode = this._node.node("visibile");
        String str = this._node.get("field");
        this.t = System.currentTimeMillis();
        if (this._count <= 0 && this.t - this._lsact >= 100.0f && !str.isEmpty()) {
            String str2 = treeNode.get(str);
            if (str2.isEmpty()) {
                str2 = !treeNodeNode.get("empty").isEmpty() ? "empty" : "default";
            }
            String str3 = treeNodeNode.get(str2);
            if (str3.isEmpty()) {
                str3 = treeNodeNode.get("default");
            }
            if (str3.equals("1") || str3.equalsIgnoreCase("true")) {
                if (this._view.getVisibility() != 0) {
                    this._view.setVisibility(0);
                }
            } else if (this._view.getVisibility() != 8) {
                this._view.setVisibility(8);
            }
        }
        return true;
    }
}
