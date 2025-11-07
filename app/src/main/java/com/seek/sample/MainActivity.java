package com.seek.sample;

import android.content.Intent;
import android.os.Bundle;
import android.support.v7.app.AppCompatActivity;
import android.support.v7.widget.GridLayoutManager;
import android.support.v7.widget.RecyclerView;
import android.util.Log;
import android.widget.Toast;

import com.seek.biscuit.Biscuit;
import com.seek.biscuit.CompressException;
import com.seek.biscuit.CompressListener;
import com.seek.biscuit.CompressResult;
import com.seek.biscuit.OnCompressCompletedListener;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

import me.iwf.photopicker.PhotoPicker;
import yhaolpz.floatwindow.FloatWindow;
import yhaolpz.floatwindow.MoveType;
import yhaolpz.floatwindow.PermissionListener;
import yhaolpz.floatwindow.Screen;

public class MainActivity extends AppCompatActivity implements ImageAdapter.OnImageClickListener {

    private RecyclerView mRecyclerView;
    private ImageAdapter mAdapter;
    private List<String> mImagePaths;
    private CompressListener mCompressListener;
    private Biscuit mBiscuit;
    private OnCompressCompletedListener mOnCompressCompletedListener;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // 初始化RecyclerView
        mRecyclerView = findViewById(R.id.recycler_view);
        mRecyclerView.setLayoutManager(new GridLayoutManager(this, 3));
        mImagePaths = new ArrayList<>();
        mAdapter = new ImageAdapter(this, mImagePaths, this);
        mRecyclerView.setAdapter(mAdapter);

        // 初始化压缩监听器
        mCompressListener = new CompressListener() {
            @Override
            public void onSuccess(String compressedPath) {
                Log.e(">>>>>", "compressed success\uff01 path: " + compressedPath);
                // 添加到图片列表
                mImagePaths.add(compressedPath);
                mAdapter.notifyItemInserted(mImagePaths.size() - 1);
            }

            @Override
            public void onError(CompressException e) {
                Log.e(">>>>>", "compress error: " + e.getMessage() + " original Path: " + e.originalPath);
                Toast.makeText(MainActivity.this, "图片压缩失败", Toast.LENGTH_SHORT).show();
            }
        };

        mOnCompressCompletedListener = new OnCompressCompletedListener() {
            @Override
            public void onCompressCompleted(CompressResult compressResult) {
                Log.e(">>>>>", "compress completed\uff01 success: " + compressResult.mSuccessPaths.size() + ", fail: " + compressResult.mExceptionPaths.size());
            }
        };

        // 加载已有的图片
        loadExistingImages();

        // 创建悬浮拍照按钮
        createFloatCameraButton();
    }

    private void createFloatCameraButton() {
        FloatWindow.with(getApplicationContext())
                .setView(R.layout.float_camera_button)
                .setWidth(Screen.width, 0.15f)
                .setHeight(Screen.width, 0.15f)
                .setX(Screen.width, 0.8f)
                .setY(Screen.height, 0.8f)
                .setMoveType(MoveType.slide)
                .setFilter(true, MainActivity.class)
                .setPermissionListener(new PermissionListener() {
                    @Override
                    public void onSuccess() {
                        Log.e(">>>>>", "Float window permission granted");
                    }

                    @Override
                    public void onFail() {
                        Log.e(">>>>>", "Float window permission denied");
                    }
                })
                .build();

        // 设置悬浮按钮点击事件
        android.view.View floatView = FloatWindow.getView();
        if (floatView != null) {
            floatView.findViewById(R.id.float_camera_btn).setOnClickListener(v -> {
                // 打开相机拍照
                PhotoPicker.builder()
                        .setPhotoCount(1)
                        .setShowCamera(true)
                        .setShowGif(false)
                        .setPreviewEnabled(false)
                        .start(MainActivity.this, PhotoPicker.REQUEST_CODE);
            });
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (resultCode == RESULT_OK && requestCode == PhotoPicker.REQUEST_CODE) {
            if (data != null) {
                ArrayList<String> photos = data.getStringArrayListExtra(PhotoPicker.KEY_SELECTED_PHOTOS);
                if (photos != null && !photos.isEmpty()) {
                    // 压缩图片
                    compressImages(photos);
                }
            }
        }
    }

    private void compressImages(ArrayList<String> photos) {
        if (mBiscuit == null) {
            mBiscuit = Biscuit.with(this)
                    .path(photos)
                    .loggingEnabled(true)
                    .listener(mCompressListener)
                    .listener(mOnCompressCompletedListener)
                    .targetDir(FileUtils.getImageDir())
                    .ignoreLessThan(100)
                    .build();
            mBiscuit.asyncCompress();
        } else {
            mBiscuit.addPaths(photos);
            mBiscuit.asyncCompress();
        }
    }

    private void loadExistingImages() {
        String imageDirPath = FileUtils.getImageDir();
        File imageDir = new File(imageDirPath);
        if (imageDir.exists() && imageDir.isDirectory()) {
            File[] imageFiles = imageDir.listFiles();
            if (imageFiles != null) {
                for (File imageFile : imageFiles) {
                    if (imageFile.isFile() && isImageFile(imageFile.getName())) {
                        mImagePaths.add(imageFile.getAbsolutePath());
                    }
                }
                mAdapter.notifyDataSetChanged();
            }
        }
    }

    private boolean isImageFile(String fileName) {
        String[] imageExtensions = {"jpg", "jpeg", "png", "gif"};
        for (String extension : imageExtensions) {
            if (fileName.toLowerCase().endsWith("." + extension)) {
                return true;
            }
        }
        return false;
    }

    @Override
    public void onImageClick(String path) {
        // 查看图片（可以扩展为大图预览）
        Toast.makeText(this, "查看图片: " + path, Toast.LENGTH_SHORT).show();
    }

    @Override
    public void onImageDelete(String path) {
        // 删除图片
        File imageFile = new File(path);
        if (imageFile.exists()) {
            if (imageFile.delete()) {
                mImagePaths.remove(path);
                mAdapter.notifyDataSetChanged();
                Toast.makeText(this, "图片已删除", Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(this, "图片删除失败", Toast.LENGTH_SHORT).show();
            }
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        // 销毁悬浮窗口
        FloatWindow.destroy();
    }
}