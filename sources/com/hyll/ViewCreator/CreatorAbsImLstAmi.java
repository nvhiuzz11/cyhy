package com.hyll.ViewCreator;

import android.graphics.Rect;
import android.os.Handler;
import android.os.Looper;
import android.os.Message;
import android.widget.RelativeLayout;
import com.hyll.Controller.ConfigActivity;
import com.hyll.Controller.UnLockController;
import com.hyll.Utils.TreeNode;
import com.hyll.View.LImageView;
import com.hyll.View.MyRelativeLayout;
import java.util.ArrayList;
import java.util.Timer;
import java.util.TimerTask;

/* loaded from: classes2.dex */
public class CreatorAbsImLstAmi extends IViewCreator {
    int _delay;
    String _hidden_field;
    LImageView _image;
    ArrayList<String> _imgHi;
    ArrayList<String> _imglst;
    TreeNode _imgs;
    int _loop;
    int _pos;
    String _simg;
    boolean ost;
    Timer timer;
    boolean _run = false;
    int mode = 0;
    Handler h = new Handler(Looper.getMainLooper()) { // from class: com.hyll.ViewCreator.CreatorAbsImLstAmi.1
        @Override // android.os.Handler
        public void handleMessage(Message message) {
            CreatorAbsImLstAmi.this._pos++;
            if (CreatorAbsImLstAmi.this._pos >= CreatorAbsImLstAmi.this._imglst.size()) {
                CreatorAbsImLstAmi.this._pos = 0;
            }
            if (CreatorAbsImLstAmi.this._imglst.size() > 0) {
                CreatorAbsImLstAmi.this._image.setImage(CreatorAbsImLstAmi.this._imglst.get(CreatorAbsImLstAmi.this._pos));
            }
        }
    };
    int _ppos = 0;
    String _sbg = "";
    Handler hCall = new Handler(Looper.getMainLooper());

    @Override // com.hyll.ViewCreator.IViewCreator
    public String getLabel() {
        return null;
    }

    public void onTrigger(TreeNode treeNode) {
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
    public void onResize() {
        initSize();
        RelativeLayout.LayoutParams layoutParams = new RelativeLayout.LayoutParams(-1, -1);
        layoutParams.leftMargin = (int) this.il;
        layoutParams.topMargin = (int) this.it;
        layoutParams.width = (int) this.iw;
        layoutParams.height = (int) this.ih;
        this._image.setLayoutParams(layoutParams);
    }

    @Override // com.hyll.ViewCreator.IViewCreator
    public int create(int i, MyRelativeLayout myRelativeLayout, TreeNode treeNode, Rect rect, float f) {
        super.create(i, myRelativeLayout, treeNode, rect, f);
        this._image = new LImageView(myRelativeLayout.getContext());
        this._vidx = i;
        this._trans = myRelativeLayout.trans();
        this._prect = new Rect(rect);
        this._node = treeNode;
        this._parent = myRelativeLayout;
        initSize();
        RelativeLayout.LayoutParams layoutParams = new RelativeLayout.LayoutParams(-1, -1);
        layoutParams.leftMargin = (int) this.il;
        layoutParams.topMargin = (int) this.it;
        layoutParams.width = (int) this.iw;
        layoutParams.height = (int) this.ih;
        this._delay = treeNode.getInt("delay");
        String str = treeNode.get("image");
        this._simg = str;
        this._image.setImage(str);
        this._image.setVisibility(8);
        String str2 = treeNode.get("visibile.field");
        this._hidden_field = str2;
        if (str2.isEmpty()) {
            this._hidden_field = treeNode.get("field");
        }
        if (this._delay < 100) {
            this._delay = 100;
        }
        this._imglst = new ArrayList<>();
        this._imgHi = new ArrayList<>();
        if (!this._node.get(UnLockController.MODE).equals("lohi")) {
            int i2 = 0;
            while (true) {
                i2++;
                String str3 = this._node.get("image" + i2);
                if (str3.isEmpty()) {
                    break;
                }
                this._imglst.add(str3);
            }
        } else {
            int i3 = 0;
            while (true) {
                i3++;
                String str4 = this._node.get("lo.image" + i3);
                if (str4.isEmpty()) {
                    break;
                }
                this._imglst.add(str4);
            }
            int i4 = 0;
            while (true) {
                i4++;
                String str5 = this._node.get("hi.image" + i4);
                if (str5.isEmpty()) {
                    break;
                }
                this._imgHi.add(str5);
            }
        }
        this._image.setVisibility(8);
        startTimer();
        myRelativeLayout.addView(this._image, layoutParams);
        return 0;
    }

    /* JADX WARN: Removed duplicated region for block: B:27:0x0093  */
    @Override // com.hyll.ViewCreator.IViewCreator
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct code enable 'Show inconsistent code' option in preferences
    */
    public boolean updateField(com.hyll.Utils.TreeNode r11) {
        /*
            Method dump skipped, instructions count: 299
            To view this dump change 'Code comments level' option to 'DEBUG'
        */
        throw new UnsupportedOperationException("Method not decompiled: com.hyll.ViewCreator.CreatorAbsImLstAmi.updateField(com.hyll.Utils.TreeNode):boolean");
    }

    @Override // com.hyll.ViewCreator.IViewCreator
    public void flashing(int i, int i2) {
        if (this._image.getVisibility() == 0) {
            this.ost = true;
        } else {
            this._image.setVisibility(0);
            this.ost = false;
        }
        this._loop = i;
        this._delay = i2;
        stopTimer();
        startTimer();
    }

    @Override // com.hyll.ViewCreator.IViewCreator
    public void viewDidAppear() {
        startTimer();
    }

    @Override // com.hyll.ViewCreator.IViewCreator
    public void viewDidDisappear() {
        stopTimer();
    }

    public synchronized void startTimer() {
        if (this.timer == null && this._delay > 0) {
            Timer timer = new Timer();
            this.timer = timer;
            timer.schedule(new TimerTask() { // from class: com.hyll.ViewCreator.CreatorAbsImLstAmi.2
                @Override // java.util.TimerTask, java.lang.Runnable
                public void run() {
                    int i = CreatorAbsImLstAmi.this._ppos;
                    CreatorAbsImLstAmi.this._loop--;
                    CreatorAbsImLstAmi.this._ppos++;
                    if (CreatorAbsImLstAmi.this.mode == 1) {
                        if (CreatorAbsImLstAmi.this._ppos >= CreatorAbsImLstAmi.this._imgHi.size()) {
                            CreatorAbsImLstAmi.this._ppos = 0;
                        }
                        if (CreatorAbsImLstAmi.this._imgHi.isEmpty()) {
                            return;
                        }
                        ConfigActivity.topActivity().runOnUiThread(new Runnable() { // from class: com.hyll.ViewCreator.CreatorAbsImLstAmi.2.1
                            @Override // java.lang.Runnable
                            public void run() {
                                if (CreatorAbsImLstAmi.this._loop > 0 || CreatorAbsImLstAmi.this._run) {
                                    if (CreatorAbsImLstAmi.this.mode == 1) {
                                        CreatorAbsImLstAmi.this._image.setImage(CreatorAbsImLstAmi.this._imgHi.get(CreatorAbsImLstAmi.this._ppos));
                                        return;
                                    } else {
                                        CreatorAbsImLstAmi.this._image.setImage(CreatorAbsImLstAmi.this._imglst.get(CreatorAbsImLstAmi.this._ppos));
                                        return;
                                    }
                                }
                                if (CreatorAbsImLstAmi.this.ost) {
                                    CreatorAbsImLstAmi.this._image.setVisibility(0);
                                } else {
                                    if (CreatorAbsImLstAmi.this._node.node("visibile.default").equals("1")) {
                                        return;
                                    }
                                    CreatorAbsImLstAmi.this._image.setVisibility(8);
                                }
                            }
                        });
                        return;
                    }
                    if (CreatorAbsImLstAmi.this._ppos >= CreatorAbsImLstAmi.this._imglst.size()) {
                        CreatorAbsImLstAmi.this._ppos = 0;
                    }
                    if (CreatorAbsImLstAmi.this._imglst.isEmpty()) {
                        return;
                    }
                    ConfigActivity.topActivity().runOnUiThread(new Runnable() { // from class: com.hyll.ViewCreator.CreatorAbsImLstAmi.2.2
                        @Override // java.lang.Runnable
                        public void run() {
                            if (CreatorAbsImLstAmi.this._loop > 0 || CreatorAbsImLstAmi.this._run) {
                                if (CreatorAbsImLstAmi.this.mode == 1) {
                                    CreatorAbsImLstAmi.this._image.setImage(CreatorAbsImLstAmi.this._imgHi.get(CreatorAbsImLstAmi.this._ppos));
                                    return;
                                } else {
                                    CreatorAbsImLstAmi.this._image.setImage(CreatorAbsImLstAmi.this._imglst.get(CreatorAbsImLstAmi.this._ppos));
                                    return;
                                }
                            }
                            if (CreatorAbsImLstAmi.this.ost) {
                                CreatorAbsImLstAmi.this._image.setVisibility(0);
                            } else {
                                if (CreatorAbsImLstAmi.this._node.node("visibile.default").equals("1")) {
                                    return;
                                }
                                CreatorAbsImLstAmi.this._image.setVisibility(8);
                            }
                        }
                    });
                }
            }, this._delay);
        }
    }

    public synchronized void stopTimer() {
        Timer timer = this.timer;
        if (timer != null) {
            timer.cancel();
            this.timer = null;
        }
    }
}
