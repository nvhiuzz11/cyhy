package com.allure.thirdlogin.share_media;

import android.graphics.Bitmap;

/* loaded from: classes.dex */
public class ShareImageMedia implements IShareMedia {
    private Bitmap mImage;

    public Bitmap getImage() {
        return this.mImage;
    }

    public void setImage(Bitmap bitmap) {
        this.mImage = bitmap;
    }
}
