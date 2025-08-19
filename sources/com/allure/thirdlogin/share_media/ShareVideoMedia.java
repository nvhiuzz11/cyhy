package com.allure.thirdlogin.share_media;

import android.graphics.Bitmap;

/* loaded from: classes.dex */
public class ShareVideoMedia implements IShareMedia {
    private String mDescription;
    private Bitmap mThumb;
    private String mTitle;
    private String mVideoUrl;

    public String getVideoUrl() {
        return this.mVideoUrl;
    }

    public void setVideoUrl(String str) {
        this.mVideoUrl = str;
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
