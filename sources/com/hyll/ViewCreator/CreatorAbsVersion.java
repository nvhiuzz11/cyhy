package com.hyll.ViewCreator;

import android.graphics.Rect;
import android.view.View;
import android.widget.RelativeLayout;
import android.widget.TextView;
import androidx.exifinterface.media.ExifInterface;
import com.hyll.Cmd.CmdHelper;
import com.hyll.Controller.ConfigActivity;
import com.hyll.Utils.DensityUtil;
import com.hyll.Utils.Distribute;
import com.hyll.Utils.ImageLoader;
import com.hyll.Utils.TreeNode;
import com.hyll.View.MyRelativeLayout;
import com.hyll.cyhy2.R;

/* loaded from: classes2.dex */
public class CreatorAbsVersion extends IViewCreator {
    TextView _view;

    @Override // com.hyll.ViewCreator.IViewCreator
    public String getLabel() {
        return null;
    }

    @Override // com.hyll.ViewCreator.IViewCreator
    public boolean setField(TreeNode treeNode) {
        return true;
    }

    @Override // com.hyll.ViewCreator.IViewCreator
    public boolean updateField(TreeNode treeNode) {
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

    @Override // com.hyll.ViewCreator.IViewCreator
    public int create(int i, MyRelativeLayout myRelativeLayout, TreeNode treeNode, Rect rect, float f) {
        super.create(i, myRelativeLayout, treeNode, rect, f);
        this._view = new TextView(myRelativeLayout.getContext());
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
        if (!treeNode.get("visibile.default").equals("1")) {
            this._view.setVisibility(8);
        }
        this._view.setText(ExifInterface.GPS_MEASUREMENT_INTERRUPTED + Distribute.getAppVersion());
        this._view.setTextSize((float) (DensityUtil.px2dip(myRelativeLayout.getContext(), rect.height()) * 0.4d));
        this._view.setGravity(19);
        if (this._node.has("style.label")) {
            float f2 = this._node.getFloat("style.label.scale");
            if (f2 > 0.01d) {
                this._view.setTextSize(DensityUtil.px2dip(myRelativeLayout.getContext(), this.ih) * f2);
            }
            String str = this._node.get("style.label.color");
            if (!str.isEmpty()) {
                this._view.setTextColor(DensityUtil.getRgb(str));
            }
            String str2 = this._node.get("style.label.background");
            if (str2.equalsIgnoreCase("transparent")) {
                this._view.setBackgroundResource(R.drawable.transparent);
            } else if (!str2.isEmpty()) {
                this._view.setBackground(ImageLoader.getDrawable(ConfigActivity.topActivity(), str2));
            }
        } else {
            this._view.setTextColor(DensityUtil.getRgb("ffa500"));
        }
        if (this._node.has("longclick")) {
            this._view.setLongClickable(true);
            this._view.setOnLongClickListener(new View.OnLongClickListener() { // from class: com.hyll.ViewCreator.CreatorAbsVersion.1
                @Override // android.view.View.OnLongClickListener
                public boolean onLongClick(View view) {
                    CmdHelper.viewAction(CreatorAbsVersion.this._vidx, CreatorAbsVersion.this._widget, CreatorAbsVersion.this._node.node("longclick"), null, CreatorAbsVersion.this._trans);
                    return false;
                }
            });
        }
        myRelativeLayout.addView(this._view, layoutParams);
        return 0;
    }
}
