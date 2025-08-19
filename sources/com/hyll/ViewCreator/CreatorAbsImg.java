package com.hyll.ViewCreator;

import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Rect;
import android.graphics.drawable.BitmapDrawable;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.view.View;
import android.widget.RelativeLayout;
import com.hyll.Cmd.CmdHelper;
import com.hyll.Controller.ConfigActivity;
import com.hyll.Formatter.FormatterHelper;
import com.hyll.Utils.DensityUtil;
import com.hyll.Utils.Distribute;
import com.hyll.Utils.ImageLoader;
import com.hyll.Utils.TreeNode;
import com.hyll.Utils.UtilsApp;
import com.hyll.Utils.UtilsField;
import com.hyll.View.LImageView;
import com.hyll.View.MyRelativeLayout;
import com.hyll.scancode.QRCode;
import java.net.URL;
import java.util.ArrayList;
import java.util.Timer;
import java.util.TimerTask;

/* loaded from: classes2.dex */
public class CreatorAbsImg extends IViewCreator {
    TreeNode _act;
    int _delay;
    String _fld;
    int _idx;
    int _input;
    int _loop;
    String _sbg;
    String _simg;
    LImageView _view;
    boolean ost;
    Timer timer;
    ArrayList<String> _imglst = new ArrayList<>();
    int _ppos = 0;
    int _runseq = 0;
    Handler hCall = new Handler(Looper.getMainLooper());
    Runnable runnable = new Runnable() { // from class: com.hyll.ViewCreator.CreatorAbsImg.4
        @Override // java.lang.Runnable
        public void run() {
            CreatorAbsImg creatorAbsImg = CreatorAbsImg.this;
            creatorAbsImg._loop--;
            if (CreatorAbsImg.this._sbg.isEmpty()) {
                if (CreatorAbsImg.this._loop % 2 > 0) {
                    CreatorAbsImg.this._view.setVisibility(8);
                } else {
                    CreatorAbsImg.this._view.setVisibility(0);
                }
            } else if (CreatorAbsImg.this._loop % 2 > 0) {
                CreatorAbsImg.this._view.setBackground(ImageLoader.getDrawable(CreatorAbsImg.this._view.getContext(), CreatorAbsImg.this._sbg));
            } else {
                CreatorAbsImg.this._view.setBackground(ImageLoader.getDrawable(CreatorAbsImg.this._view.getContext(), CreatorAbsImg.this._simg));
            }
            if (CreatorAbsImg.this._loop > 0) {
                CreatorAbsImg.this.hCall.postDelayed(this, CreatorAbsImg.this._delay);
            } else if (CreatorAbsImg.this.ost) {
                CreatorAbsImg.this._view.setVisibility(0);
            } else {
                CreatorAbsImg.this._view.setVisibility(8);
            }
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
    public void onResize() {
        initSize();
        RelativeLayout.LayoutParams layoutParams = new RelativeLayout.LayoutParams(-1, -1);
        layoutParams.leftMargin = (int) this.il;
        layoutParams.topMargin = (int) this.it;
        layoutParams.width = (int) this.iw;
        layoutParams.height = (int) this.ih;
        this._view.setLayoutParams(layoutParams);
    }

    public class LoadImage extends Thread {
        public static final int ERROR = 404;
        public static final int SUCCESS = 200;
        private Handler handler;
        private String httpUrl;
        private int mWhat;
        private String result = "";

        public LoadImage(String str) {
            this.httpUrl = str;
        }

        @Override // java.lang.Thread, java.lang.Runnable
        public void run() {
            try {
                final Bitmap bitmapDecodeStream = BitmapFactory.decodeStream(new URL(this.httpUrl).openStream());
                ConfigActivity.topActivity().runOnUiThread(new Runnable() { // from class: com.hyll.ViewCreator.CreatorAbsImg.LoadImage.1
                    @Override // java.lang.Runnable
                    public void run() {
                        CreatorAbsImg.this._view.setImageBitmap(bitmapDecodeStream);
                    }
                });
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    @Override // com.hyll.ViewCreator.IViewCreator
    public int create(int i, MyRelativeLayout myRelativeLayout, TreeNode treeNode, Rect rect, float f) {
        super.create(i, myRelativeLayout, treeNode, rect, f);
        LImageView lImageView = new LImageView(myRelativeLayout.getContext());
        this._view = lImageView;
        this._gv = lImageView;
        this._view._node = treeNode;
        this._prect = new Rect(rect);
        this._node = treeNode;
        this._parent = myRelativeLayout;
        initSize();
        this._idx = i;
        this._act = this._node.node("actions");
        this._delay = this._node.getInt("delay");
        RelativeLayout.LayoutParams layoutParams = new RelativeLayout.LayoutParams(-1, -1);
        layoutParams.leftMargin = (int) this.il;
        layoutParams.topMargin = (int) this.it;
        layoutParams.width = (int) this.iw;
        layoutParams.height = (int) this.ih;
        String str = treeNode.get("visibile.default");
        this._simg = str;
        if (!str.equals("1")) {
            this._view.setVisibility(8);
        }
        this._sbg = treeNode.get("image.flush");
        this._simg = treeNode.get("image.default");
        if (this._node.get("imie").equals("1")) {
            this._view.setBackground(new BitmapDrawable(QRCode.createQRCodeBitmap("module:awatch:" + UtilsField.imie(), (int) this.iw, (int) this.ih, "UTF-8", "L", "", DensityUtil.getRgb(this._node.get("black")), DensityUtil.getRgb(this._node.get("white")))));
        } else if (this._node.get("about").equals("1")) {
            String str2 = Distribute.distribute() + "/about.png";
            this._simg = str2;
            this._view.setImage(str2);
        } else if (!this._node.get("style.dimage.mode").isEmpty()) {
            if (this._node.get("style.dimage.mode").equals("swap")) {
                String str3 = UtilsApp.gsSwap().get("dicon");
                this._simg = str3;
                if (str3.isEmpty() || this._simg.equals("0")) {
                    this._simg = "9999";
                }
                if (this._simg.equals("0000") || this._simg.equals("9999")) {
                    this._simg = Distribute.distribute() + "/logo.png";
                } else {
                    this._simg = this._node.get("style.dimage.prefix") + this._simg + ".png";
                }
            } else if (this._node.get("style.dimage.mode").equals("logo")) {
                this._simg = Distribute.distribute() + "/logo.png";
            } else if (this._node.get("style.dimage.mode").equals("module") || this._node.get("style.dimage.mode").equals("field")) {
                this._simg = "def";
                this._simg = this._node.get("style.dimage.prefix") + this._simg + ".png";
            } else if (!this._node.get("style.dimage.mode").equals("icon")) {
                if (UtilsField.curdev() != null) {
                    this._simg = UtilsField.curdev().get("dicon");
                }
                if (this._simg.isEmpty() || this._simg.equals("0")) {
                    this._simg = "9999";
                }
                if (this._simg.equals("0000")) {
                    this._simg = "images/transparent.png";
                    this._simg = Distribute.distribute() + "/logo.png";
                } else if (this._simg.equals("9999")) {
                    if (this._node.get("image.default").isEmpty()) {
                        this._simg = Distribute.distribute() + "/logo.png";
                    } else {
                        this._simg = this._node.get("image.default");
                    }
                } else {
                    this._simg = this._node.get("style.dimage.prefix") + this._simg + ".png";
                }
            }
            this._view.setImage(this._simg);
        } else if (!this._simg.isEmpty()) {
            this._view.setImage(this._simg);
        } else if (treeNode.has("image.url")) {
            String str4 = treeNode.get("image.url");
            if (!str4.isEmpty()) {
                if (str4.equals("instlogo")) {
                    str4 = Distribute.getImageUrl() + "/logo/" + UtilsField.iid() + ".png";
                } else if (str4.charAt(0) == '/') {
                    str4 = Distribute.getImageUrl() + str4;
                }
                new LoadImage(str4).start();
            }
        } else if (this._node.has("style.layer")) {
            this._view.setBackground(DensityUtil.getLayer(this._node.node("style.layer")));
        } else if (this._node.has("field")) {
            this._fld = this._node.get("field");
        }
        if (this._node.has("style.alhpa")) {
            this._view.setAlpha(this._node.getFloat("style.alpha"));
        }
        if (this._node.getFloat("alpha") >= 0.1d) {
            this._view.setAlpha(this._node.getFloat("alpha"));
        }
        if (this._node.get("longclick").equals("1") || this._node.getInt("tkeep") > 2) {
            this._view.setLongClickable(true);
            this._view.setOnLongClickListener(new View.OnLongClickListener() { // from class: com.hyll.ViewCreator.CreatorAbsImg.1
                @Override // android.view.View.OnLongClickListener
                public boolean onLongClick(View view) {
                    CmdHelper.viewAction(CreatorAbsImg.this._idx, CreatorAbsImg.this._widget, CreatorAbsImg.this._node, null, CreatorAbsImg.this._trans);
                    return false;
                }
            });
        }
        if (this._node.get("click").equals("1") || this._node.get("clickable").equals("1")) {
            this._view.setOnClickListener(new View.OnClickListener() { // from class: com.hyll.ViewCreator.CreatorAbsImg.2
                @Override // android.view.View.OnClickListener
                public void onClick(View view) {
                    CmdHelper.viewAction(CreatorAbsImg.this._idx, CreatorAbsImg.this._widget, CreatorAbsImg.this._node, null, CreatorAbsImg.this._trans + CreatorAbsImg.this._node.get("trans_subfix"));
                }
            });
        }
        myRelativeLayout.addView(this._view, layoutParams);
        if (treeNode.get("hasspace").equals("1")) {
            return (int) this.ih;
        }
        return 0;
    }

    @Override // com.hyll.ViewCreator.IViewCreator
    public boolean setField(TreeNode treeNode) {
        String str = this._node.get("field");
        String str2 = FormatterHelper.get(this._node, treeNode);
        if (str2.isEmpty() || str.isEmpty()) {
            return true;
        }
        treeNode.set(str, str2);
        Log.e(str, str2);
        return true;
    }

    /* JADX WARN: Removed duplicated region for block: B:55:0x0167 A[RETURN] */
    /* JADX WARN: Removed duplicated region for block: B:56:0x0168  */
    @Override // com.hyll.ViewCreator.IViewCreator
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct code enable 'Show inconsistent code' option in preferences
    */
    public boolean updateField(com.hyll.Utils.TreeNode r17) {
        /*
            Method dump skipped, instructions count: 1338
            To view this dump change 'Code comments level' option to 'DEBUG'
        */
        throw new UnsupportedOperationException("Method not decompiled: com.hyll.ViewCreator.CreatorAbsImg.updateField(com.hyll.Utils.TreeNode):boolean");
    }

    public synchronized void startTimer() {
        Timer timer = this.timer;
        if (timer != null) {
            timer.cancel();
            this.timer = null;
        }
        if (this._imglst.size() > 0) {
            try {
                this._view.setImage(this._imglst.get(0));
            } catch (IndexOutOfBoundsException | Exception unused) {
            }
        }
        this._ppos = 0;
        if (this.timer == null && this._delay > 0) {
            Timer timer2 = new Timer();
            this.timer = timer2;
            TimerTask timerTask = new TimerTask() { // from class: com.hyll.ViewCreator.CreatorAbsImg.3
                @Override // java.util.TimerTask, java.lang.Runnable
                public void run() {
                    CreatorAbsImg.this._ppos++;
                    if (CreatorAbsImg.this._ppos >= CreatorAbsImg.this._imglst.size()) {
                        if (CreatorAbsImg.this.timer != null) {
                            CreatorAbsImg.this.timer.cancel();
                            CreatorAbsImg.this.timer = null;
                        }
                        if (CreatorAbsImg.this._simg == null || CreatorAbsImg.this._simg.isEmpty()) {
                            return;
                        }
                        ConfigActivity.topActivity().runOnUiThread(new Runnable() { // from class: com.hyll.ViewCreator.CreatorAbsImg.3.1
                            @Override // java.lang.Runnable
                            public void run() {
                                CreatorAbsImg.this._view.setImage(CreatorAbsImg.this._simg);
                            }
                        });
                        return;
                    }
                    if (CreatorAbsImg.this._imglst.isEmpty()) {
                        return;
                    }
                    ConfigActivity.topActivity().runOnUiThread(new Runnable() { // from class: com.hyll.ViewCreator.CreatorAbsImg.3.2
                        @Override // java.lang.Runnable
                        public void run() {
                            try {
                                if (CreatorAbsImg.this._ppos <= CreatorAbsImg.this._imglst.size()) {
                                    CreatorAbsImg.this._view.setImage(CreatorAbsImg.this._imglst.get(CreatorAbsImg.this._ppos));
                                }
                            } catch (IndexOutOfBoundsException | Exception unused2) {
                            }
                        }
                    });
                }
            };
            int i = this._delay;
            timer2.schedule(timerTask, i, i);
        }
    }

    @Override // com.hyll.ViewCreator.IViewCreator
    public void flashing(int i, int i2) {
        if (this._view.getVisibility() == 0) {
            if (this._sbg.isEmpty()) {
                this._view.setVisibility(8);
            } else {
                LImageView lImageView = this._view;
                lImageView.setBackground(ImageLoader.getDrawable(lImageView.getContext(), this._sbg));
            }
            this.ost = true;
        } else {
            this._view.setVisibility(0);
            this.ost = false;
        }
        this._loop = i;
        this._delay = i2;
        this.hCall.postDelayed(this.runnable, i2);
    }
}
