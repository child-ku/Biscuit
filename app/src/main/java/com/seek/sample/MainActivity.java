package com.seek.sample;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.os.Environment;
import android.support.v4.app.ActivityCompat;
import android.support.v4.content.ContextCompat;
import android.support.v7.app.AppCompatActivity;
import android.support.v7.widget.GridLayoutManager;
import android.support.v7.widget.RecyclerView;
import android.util.Log;
import android.view.View;
import android.widget.Toast;

import com.seek.biscuit.Biscuit;
import com.seek.biscuit.CompressException;
import com.seek.biscuit.CompressListener;
import com.seek.biscuit.CompressResult;
import com.seek.biscuit.OnCompressCompletedListener;
import com.seek.sample.greendao.ImageDao;
import com.yhao.floatwindow.FloatWindow;
import com.yhao.floatwindow.MoveType;
import com.yhao.floatwindow.PermissionListener;
import com.yhao.floatwindow.Screen;

import java.io.File;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import me.iwf.photopicker.PhotoPicker;

public class MainActivity extends AppCompatActivity {
    private static final String TAG = "MainActivity";
    private static final int REQUEST_PERMISSIONS = 100;
    private static final int REQUEST_CAMERA = 101;

    private RecyclerView recyclerView;
    private ImageAdapter imageAdapter;
    private List<Image> imageList;
    private ImageDao imageDao;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // 初始化数据库
        imageDao = App.getInstance().getDaoSession().getImageDao();

        // 检查权限
        checkPermissions();

        // 初始化RecyclerView
        recyclerView = findViewById(R.id.recycler_view);
        recyclerView.setLayoutManager(new GridLayoutManager(this, 2));
        imageList = new ArrayList<>();
        imageAdapter = new ImageAdapter(this, imageList);
        recyclerView.setAdapter(imageAdapter);

        // 设置适配器点击事件
        imageAdapter.setOnDeleteClickListener(this::deleteImage);

        // 加载图片列表
        loadImages();

        // 创建悬浮拍照按钮
        createFloatCameraButton();
    }

    private void checkPermissions() {
        String[] permissions = {
                Manifest.permission.READ_EXTERNAL_STORAGE,
                Manifest.permission.WRITE_EXTERNAL_STORAGE,
                Manifest.permission.CAMERA
        };

        List<String> needPermissions = new ArrayList<>();
        for (String permission : permissions) {
            if (ContextCompat.checkSelfPermission(this, permission) != PackageManager.PERMISSION_GRANTED) {
                needPermissions.add(permission);
            }
        }

        if (!needPermissions.isEmpty()) {
            ActivityCompat.requestPermissions(this, needPermissions.toArray(new String[0]), REQUEST_PERMISSIONS);
        }
    }

    private void createFloatCameraButton() {
        View floatView = getLayoutInflater().inflate(R.layout.float_camera_button, null);
        floatView.findViewById(R.id.btn_camera).setOnClickListener(v -> {
            // 点击悬浮按钮拍照
            PhotoPicker.builder()
                    .setPhotoCount(1)
                    .setShowCamera(true)
                    .setShowGif(false)
                    .setPreviewEnabled(false)
                    .start(MainActivity.this, REQUEST_CAMERA);
        });

        FloatWindow.with(getApplicationContext())
                .setView(floatView)
                .setWidth(Screen.width, 0.2f)
                .setHeight(Screen.width, 0.2f)
                .setX(Screen.width, 0.8f)
                .setY(Screen.height, 0.3f)
                .setMoveType(MoveType.slide)
                .setMoveStyle(500, null)
                .setPermissionListener(new PermissionListener() {
                    @Override
                    public void onSuccess() {
                        Log.d(TAG, "Float window permission granted");
                    }

                    @Override
                    public void onFail() {
                        Log.d(TAG, "Float window permission denied");
                    }
                })
                .build();
    }

    private void loadImages() {
        imageList.clear();
        imageList.addAll(imageDao.queryBuilder().orderDesc(ImageDao.Properties.CreateTime).list());
        imageAdapter.notifyDataSetChanged();
    }

    private void deleteImage(Image image) {
        // 删除数据库记录
        imageDao.delete(image);
        // 删除文件
        new File(image.getOriginalPath()).delete();
        new File(image.getCompressedPath()).delete();
        // 刷新列表
        loadImages();
        Toast.makeText(this, "图片已删除", Toast.LENGTH_SHORT).show();
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (resultCode == RESULT_OK && requestCode == REQUEST_CAMERA) {
            if (data != null) {
                ArrayList<String> photos = data.getStringArrayListExtra(PhotoPicker.KEY_SELECTED_PHOTOS);
                if (photos != null && !photos.isEmpty()) {
                    String photoPath = photos.get(0);
                    compressAndSaveImage(photoPath);
                }
            }
        }
    }

    private void compressAndSaveImage(String originalPath) {
        Biscuit.with(this)
                .path(originalPath)
                .loggingEnabled(true)
                .listener(new CompressListener() {
                    @Override
                    public void onSuccess(String compressedPath) {
                        Log.d(TAG, "Compress success: " + compressedPath);
                        saveImageToDatabase(originalPath, compressedPath);
                    }

                    @Override
                    public void onError(CompressException e) {
                        Log.e(TAG, "Compress error: " + e.getMessage(), e);
                        Toast.makeText(MainActivity.this, "图片压缩失败", Toast.LENGTH_SHORT).show();
                    }
                })
                .targetDir(FileUtils.getImageDir())
                .ignoreLessThan(100)
                .build()
                .asyncCompress();
    }

    private void saveImageToDatabase(String originalPath, String compressedPath) {
        File compressedFile = new File(compressedPath);
        long fileSize = compressedFile.length();

        Image image = new Image();
        image.setOriginalPath(originalPath);
        image.setCompressedPath(compressedPath);
        image.setCreateTime(new Date());
        image.setFileSize(fileSize);

        // 保存到数据库
        imageDao.insert(image);
        
        // 刷新列表
        loadImages();
        Toast.makeText(this, "图片已保存", Toast.LENGTH_SHORT).show();
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == REQUEST_PERMISSIONS) {
            for (int grantResult : grantResults) {
                if (grantResult != PackageManager.PERMISSION_GRANTED) {
                    Toast.makeText(this, "需要权限才能正常使用", Toast.LENGTH_SHORT).show();
                    return;
                }
            }
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        // 销毁悬浮窗
        FloatWindow.destroy();
    }
}