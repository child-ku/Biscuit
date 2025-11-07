package com.seek.sample;

import org.greenrobot.greendao.generator.DaoGenerator;
import org.greenrobot.greendao.generator.Entity;
import org.greenrobot.greendao.generator.Schema;

import java.io.IOException;

public class DaoGenerator {
    public static void main(String[] args) throws Exception {
        // 生成数据库版本号和默认包名
        Schema schema = new Schema(1, "com.seek.sample.greendao");

        // 添加Image实体
        addImage(schema);

        // 生成Dao文件
        new DaoGenerator().generateAll(schema, "g:\\child\\trae\\Biscuit\\app\\src\\main\\java");
    }

    private static void addImage(Schema schema) {
        Entity image = schema.addEntity("Image");
        image.addIdProperty().autoincrement();
        image.addStringProperty("originalPath");
        image.addStringProperty("compressedPath");
        image.addDateProperty("createTime");
        image.addLongProperty("fileSize");
    }
}