package com.seek.sample;

import android.app.Application;

import com.seek.sample.greendao.DaoMaster;
import com.seek.sample.greendao.DaoSession;

import org.greenrobot.greendao.database.Database;

public class App extends Application {
    private static App instance;
    private DaoSession daoSession;

    @Override
    public void onCreate() {
        super.onCreate();
        instance = this;
        
        // 初始化GreenDAO
        DaoMaster.DevOpenHelper helper = new DaoMaster.DevOpenHelper(this, "image-db");
        Database db = helper.getWritableDb();
        daoSession = new DaoMaster(db).newSession();
    }

    public static App getInstance() {
        return instance;
    }

    public DaoSession getDaoSession() {
        return daoSession;
    }
}