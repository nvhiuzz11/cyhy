package com.hyll.ViewCreator;

import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Rect;
import android.os.Handler;
import android.view.View;
import android.widget.RelativeLayout;
import com.alipay.sdk.m.u.b;
import com.hyll.Cmd.CmdHelper;
import com.hyll.Controller.ConfigActivity;
import com.hyll.Utils.Distribute;
import com.hyll.Utils.FileLoader;
import com.hyll.Utils.ImageLoader;
import com.hyll.Utils.TreeNode;
import com.hyll.Utils.Utils;
import com.hyll.Utils.UtilsField;
import com.hyll.View.CircleImageView;
import com.hyll.View.MyRelativeLayout;
import java.io.FileNotFoundException;
import java.net.URL;
import javax.net.ssl.SSLHandshakeException;

/* loaded from: classes2.dex */
public class CreatorAbsAvatar extends IViewCreator {
    TreeNode _act;
    int _idx;
    int _input;
    String _sbg;
    String _simg;
    String _uid;
    CircleImageView _view;
    int _inited = 0;
    long _load = System.currentTimeMillis();
    Handler handler = new Handler();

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
        private String uid;

        public LoadImage(String str, String str2) {
            this.uid = str2;
            this.httpUrl = str;
        }

        @Override // java.lang.Thread, java.lang.Runnable
        public void run() {
            try {
                final Bitmap bitmapDecodeStream = BitmapFactory.decodeStream(new URL(this.httpUrl).openStream());
                CreatorAbsAvatar.this._load = 0L;
                CreatorAbsAvatar.this._uid = this.uid;
                ConfigActivity.topActivity().runOnUiThread(new Runnable() { // from class: com.hyll.ViewCreator.CreatorAbsAvatar.LoadImage.1
                    @Override // java.lang.Runnable
                    public void run() {
                        CreatorAbsAvatar.this._load = 1L;
                        CreatorAbsAvatar.this._view.setImageBitmap(bitmapDecodeStream);
                    }
                });
            } catch (FileNotFoundException unused) {
                CreatorAbsAvatar.this._load = 0L;
                CreatorAbsAvatar.this._uid = this.uid;
            } catch (SSLHandshakeException unused2) {
                CreatorAbsAvatar.this._load = 0L;
                CreatorAbsAvatar.this._uid = this.uid;
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    @Override // com.hyll.ViewCreator.IViewCreator
    public int create(int i, MyRelativeLayout myRelativeLayout, TreeNode treeNode, Rect rect, float f) {
        super.create(i, myRelativeLayout, treeNode, rect, f);
        this._uid = UtilsField.uid();
        this._view = new CircleImageView(myRelativeLayout.getContext());
        this._node = treeNode;
        this._parent = myRelativeLayout;
        initSize();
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
        if (!FileLoader.check("avatar.png")) {
            String str2 = treeNode.get("image.default");
            this._simg = str2;
            if (!str2.isEmpty()) {
                this._view.setImageBitmap(ImageLoader.getBitmap(myRelativeLayout.getContext(), this._simg));
            }
            loadImg();
        }
        if (this._node.has("style.alhpa")) {
            this._view.setAlpha(this._node.getFloat("style.alpha"));
        }
        if (this._node.getFloat("alpha") >= 0.1d) {
            this._view.setAlpha(this._node.getFloat("alpha"));
        }
        this._view.setOnClickListener(new View.OnClickListener() { // from class: com.hyll.ViewCreator.CreatorAbsAvatar.1
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                if (Utils.canCamera(true)) {
                    CreatorAbsAvatar.this._load = System.currentTimeMillis();
                    CmdHelper.viewAction(CreatorAbsAvatar.this._idx, CreatorAbsAvatar.this._widget, CreatorAbsAvatar.this._node, null, CreatorAbsAvatar.this._trans);
                }
            }
        });
        myRelativeLayout.addView(this._view, layoutParams);
        if (treeNode.get("hasspace").equals("1")) {
            return (int) this.ih;
        }
        return 0;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void loadImg() {
        new LoadImage(Distribute.getUrl() + "/avatar/" + UtilsField.uid() + ".png", UtilsField.uid()).start();
    }

    @Override // com.hyll.ViewCreator.IViewCreator
    public void viewDidAppear() {
        this.handler.postDelayed(new Runnable() { // from class: com.hyll.ViewCreator.CreatorAbsAvatar.2
            @Override // java.lang.Runnable
            public void run() {
                CreatorAbsAvatar.this.loadImg();
            }
        }, 1500L);
    }

    @Override // com.hyll.ViewCreator.IViewCreator
    public boolean updateField(TreeNode treeNode) {
        this._node.node("visibile");
        this._node.get("field");
        if (!UtilsField.uid().equals(this._uid)) {
            this._load = 1L;
            CircleImageView circleImageView = this._view;
            circleImageView.setImageBitmap(ImageLoader.getBitmap(circleImageView.getContext(), this._simg));
        }
        long jCurrentTimeMillis = System.currentTimeMillis();
        long j = this._load;
        if (jCurrentTimeMillis - j <= b.a || j <= 0) {
            return true;
        }
        loadImg();
        return true;
    }
}
