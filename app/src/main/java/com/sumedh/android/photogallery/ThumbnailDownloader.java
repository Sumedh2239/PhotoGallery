package com.sumedh.android.photogallery;

import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.os.Handler;
import android.os.HandlerThread;
import android.os.Message;
import android.util.Log;

import androidx.annotation.NonNull;

import java.io.IOException;
import java.util.concurrent.ConcurrentHashMap;

public class ThumbnailDownloader<T> extends HandlerThread {

    private static final String TAG ="ThumbnailDownloader";
    private static final int MESSAGE_DOWNLOAD=0;

    private Handler mRequestHandler;
    private ConcurrentHashMap<T,String> mRequestMap = new ConcurrentHashMap<>();

    public ThumbnailDownloader() {
        super(TAG);
    }
    public void queueThumbnail(T target, String url){
        Log.i(TAG,"Got url: +url");

        if(url == null){
            mRequestMap.remove(target);

        }
        else{
            mRequestMap.put(target,url);
            mRequestHandler.obtainMessage(MESSAGE_DOWNLOAD,target).sendToTarget();
        }

    }

    @Override
    protected void onLooperPrepared() {
        mRequestHandler = new Handler(){
            @Override
            public void handleMessage(@NonNull Message msg) {
               if (msg.what== MESSAGE_DOWNLOAD){
                   T target = (T) msg.obj;
                   handleRequest(target);
               }
            }
        };
    }
    private void handleRequest(final T target){
        try {
            final String url = mRequestMap.get(target);

            if(url == null){
                return;

            }
            byte[] bitmapBytes = new FlickrFetchr().getURLBytes(url);
            final Bitmap bitmap= BitmapFactory.decodeByteArray(bitmapBytes,0,bitmapBytes.length);
            Log.i(TAG,"Bitmap created");
        }catch (IOException ioe){
            Log.e(TAG,"Error while downloading",ioe);
        }
    }
}
