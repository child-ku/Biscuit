package com.seek.sample;

import android.content.Context;
import android.support.v7.widget.RecyclerView;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import com.bumptech.glide.Glide;

import java.io.File;
import java.util.List;

public class ImageAdapter extends RecyclerView.Adapter<ImageAdapter.ImageViewHolder> {

    private Context mContext;
    private List<String> mImagePaths;
    private OnImageClickListener mListener;

    public interface OnImageClickListener {
        void onImageClick(String path);
        void onImageDelete(String path);
    }

    public ImageAdapter(Context context, List<String> imagePaths, OnImageClickListener listener) {
        mContext = context;
        mImagePaths = imagePaths;
        mListener = listener;
    }

    @Override
    public ImageViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(mContext).inflate(R.layout.item_image, parent, false);
        return new ImageViewHolder(view);
    }

    @Override
    public void onBindViewHolder(ImageViewHolder holder, int position) {
        String imagePath = mImagePaths.get(position);
        File imageFile = new File(imagePath);

        // 使用Glide加载图片
        Glide.with(mContext)
                .load(imageFile)
                .centerCrop()
                .into(holder.imageView);

        // 设置图片名称
        holder.textView.setText(imageFile.getName());

        // 设置点击事件
        holder.imageView.setOnClickListener(v -> mListener.onImageClick(imagePath));
        holder.deleteButton.setOnClickListener(v -> mListener.onImageDelete(imagePath));
    }

    @Override
    public int getItemCount() {
        return mImagePaths.size();
    }

    static class ImageViewHolder extends RecyclerView.ViewHolder {
        ImageView imageView;
        TextView textView;
        ImageView deleteButton;

        ImageViewHolder(View itemView) {
            super(itemView);
            imageView = itemView.findViewById(R.id.image_view);
            textView = itemView.findViewById(R.id.text_view);
            deleteButton = itemView.findViewById(R.id.delete_button);
        }
    }
}