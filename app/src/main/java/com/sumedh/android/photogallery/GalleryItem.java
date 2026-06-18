package com.sumedh.android.photogallery;

import androidx.annotation.NonNull;

public class GalleryItem {
    private String mCaption;
    private String mID;
    private String mURL;

    @NonNull
    @Override
    public String toString() {
        return mCaption;
    }

    public void setmCaption(String mCaption) {
        this.mCaption = mCaption;
    }

    public String getmID() {
        return mID;
    }

    public void setmID(String mID) {
        this.mID = mID;
    }

    public String getmURL() {
        return mURL;
    }

    public void setmURL(String mURL) {
        this.mURL = mURL;
    }
}
