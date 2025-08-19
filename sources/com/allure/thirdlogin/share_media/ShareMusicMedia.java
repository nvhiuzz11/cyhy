package com.allure.thirdlogin.share_media;

import android.graphics.Bitmap;

/* loaded from: classes.dex */
public class ShareMusicMedia implements IShareMedia {
    private String mDescription;
    private String mMusicUrl;
    private Bitmap mThumb;
    private String mTitle;

    public String getMusicUrl() {
        return this.mMusicUrl;
    }

    public void setMusicUrl(String str) {
        this.mMusicUrl = str;
    }

    public String getTitle() {
        return this.mTitle;
    }

    public void setTitle(String str) {
        this.mTitle = str;
    }

    public String getDescription() {
        return this.mDescription;
    }

    public void setDescription(String str) {
        this.mDescription = str;
    }

    public Bitmap getThumb() {
        return this.mThumb;
    }

    public void setThumb(Bitmap bitmap) {
        this.mThumb = bitmap;
    }
}
