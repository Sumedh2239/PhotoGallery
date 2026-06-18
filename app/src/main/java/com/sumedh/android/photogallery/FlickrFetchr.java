package com.sumedh.android.photogallery;

import android.util.Log;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;

public class FlickrFetchr {
    private static final String TAG = "FlickrFetchr";
//    private static final String
    public byte[] getURLBytes(String urlSpec) throws IOException{
        URL url = new URL(urlSpec);
        HttpURLConnection connection = (HttpURLConnection) url.openConnection();

        try{
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            InputStream in =  connection.getInputStream();

            if(connection.getResponseCode() != HttpURLConnection.HTTP_OK){
                throw new IOException(connection.getResponseMessage()+": with "+ urlSpec);

            }
            int bytesRead=0;
            byte[] buffer = new byte[1024];
            while((bytesRead = in.read(buffer))>0){
                out.write(buffer,0,bytesRead);
            }
            out.close();
            return out.toByteArray();

        }finally {
            connection.disconnect();
        }
    }
    public String getUrlString(String urlSpec) throws IOException{
        return new String(getURLBytes(urlSpec));
    }

    public List<GalleryItem> fetchItems(){
        List<GalleryItem> items = new ArrayList<>();
        try
        {
            String url = "https://jsonplaceholder.typicode.com/photos";
            String jsonString = getUrlString(url);
            Log.i(TAG,"Recieved Json"+jsonString);
            JSONArray jsonArray = new JSONArray(jsonString);
            parseItems(items,jsonArray);


        }catch (IOException ioe){
            Log.e(TAG,"Failed to fetch items",ioe);


        } catch (JSONException e) {
            throw new RuntimeException(e);
        }
        return items;
    }

    private void parseItems(List<GalleryItem> items, JSONArray photosArray) throws  IOException, JSONException{
        for(int i =0;i<photosArray.length();i++){
            JSONObject photoJsonObject = photosArray.getJSONObject(i);
            GalleryItem item = new GalleryItem();
            item.setmCaption(photoJsonObject.getString("title"));
            item.setmURL(photoJsonObject.getString("thumbnailUrl"));
            item.setmID(photoJsonObject.getString("id"));

            items.add(item);

            if(items.size() >= 100){
                break;
            }
        }
    }


}
