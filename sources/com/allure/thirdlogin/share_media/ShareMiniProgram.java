package com.allure.thirdlogin.share_media;

import android.graphics.Bitmap;

/* loaded from: classes.dex */
public class ShareMiniProgram implements IShareMedia {
    private String mDescription;
    private Bitmap mThumb;
    private String mTitle;
    private String mWebPageUrl;
    private String mParam = "";
    private String mAppid = "";

    public String getWebPageUrl() {
        return this.mWebPageUrl;
    }

    public void setWebPageUrl(String str) {
        this.mWebPageUrl = str;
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

    public void setAppid(String str) {
        this.mAppid = str;
    }

    public void setParam(String str) {
        this.mParam = str;
    }

    public String getAppid() {
        return this.mAppid;
    }

    public String getParam() {
        return this.mParam;
    }
}
