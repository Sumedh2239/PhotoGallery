package com.sumedh.android.photogallery;

import android.graphics.drawable.Drawable;
import android.media.Image;
import android.nfc.Tag;
import android.os.AsyncTask;
import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.loader.content.AsyncTaskLoader;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import org.w3c.dom.Text;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;


public class PhotoGalleryFragment extends Fragment {
    private static final String TAG = "PhotoGalleryFragment";
    private RecyclerView mPhotoRecyclerView;
    private List<GalleryItem> mItems = new ArrayList<>();
    private ThumbnailDownloader<PhotoAdapterViewHolder> mThumbnailDownloader;
    public static PhotoGalleryFragment newInstance() {
        PhotoGalleryFragment fragment = new PhotoGalleryFragment();
        Bundle args = new Bundle();
        fragment.setArguments(args);
        return fragment;
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setRetainInstance(true);
        new FetchItemsTask().execute();

        mThumbnailDownloader=new ThumbnailDownloader<>();
        mThumbnailDownloader.start();
        mThumbnailDownloader.getLooper();
        Log.i(TAG,"Background thread started");
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        View view =  inflater.inflate(R.layout.fragment_photo_gallery, container, false);
        mPhotoRecyclerView = (RecyclerView) view.findViewById(R.id.fragment_photo_gallery_recycler_view);
        mPhotoRecyclerView.setLayoutManager(new GridLayoutManager(getActivity(),3));
        setupAdapter();
        return view ;
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        mThumbnailDownloader.quit();
        Log.i(TAG,"Background thread destroyed");
    }

    public void setupAdapter(){
        if(isAdded()){
            mPhotoRecyclerView.setAdapter(new PhotoAdapter(mItems));
        }
    }



    private class PhotoAdapterViewHolder extends RecyclerView.ViewHolder{

        private ImageView mItemImageView;


        public PhotoAdapterViewHolder(@NonNull View itemView) {
            super(itemView);
//            mTitleTextView = (TextView) itemView;
            mItemImageView =(ImageView) itemView.findViewById(R.id.imageView);

        }
//        public void bindGalleryItem(GalleryItem galleryItem){
//           mTitleTextView.setText(galleryItem.toString());
//
//        }
        public void bindDrawable(Drawable drawable){
            mItemImageView.setImageDrawable(drawable);
        }
    }

    private class PhotoAdapter extends RecyclerView.Adapter<PhotoAdapterViewHolder>{

        private List<GalleryItem> mGallaryitems;

        public PhotoAdapter(List<GalleryItem> galleryItems){
            mGallaryitems = galleryItems;
        }


        @NonNull
        @Override
        public PhotoAdapterViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
//            TextView v = new TextView(getActivity());
//            return new PhotoAdapterViewHolder(v);
            LayoutInflater inflater = LayoutInflater.from(getActivity());
            View view = inflater.inflate(R.layout.gallery_item,parent,false);
            return new PhotoAdapterViewHolder(view);
        }

        @Override
        public void onBindViewHolder(@NonNull PhotoAdapterViewHolder holder, int position) {
            GalleryItem galleryItem = mGallaryitems.get(position);
            Drawable drawable = getResources().getDrawable(R.drawable.images);
            holder.bindDrawable(drawable);
            mThumbnailDownloader.queueThumbnail(holder,galleryItem.getmURL());
        }

        @Override
        public int getItemCount() {
//            return 0;
            return mGallaryitems.size();
        }

    }
    private class FetchItemsTask extends AsyncTask<Void,Void,List<GalleryItem>> {
        @Override
        protected  List<GalleryItem> doInBackground(Void... params){
//            try {
//                String result = new FlickrFetchr().getUrlString("https://www.google.com");
//                Log.i(TAG,"Fetched contents are as follows"+result);
//
//            }catch(IOException ioe){
//                Log.e(TAG,"Failed to fetch URL");
//            }
            return new FlickrFetchr().fetchItems();

        }

        @Override
        protected void onPostExecute(List<GalleryItem> galleryItems) {
            mItems =galleryItems;
            setupAdapter();
        }
    }






}


