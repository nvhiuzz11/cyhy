package com.allure.thirdlogin.share_media;

import android.graphics.Bitmap;

/* loaded from: classes.dex */
public class ShareTextImageMedia implements IShareMedia {
    private Bitmap mImage;
    private String mText;

    public Bitmap getImage() {
        return this.mImage;
    }

    public void setImage(Bitmap bitmap) {
        this.mImage = bitmap;
    }

    public String getText() {
        return this.mText;
    }

    public void setText(String str) {
        this.mText = str;
    }
}
