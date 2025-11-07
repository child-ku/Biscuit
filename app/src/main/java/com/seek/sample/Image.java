package com.seek.sample;

import org.greenrobot.greendao.annotation.Entity;
import org.greenrobot.greendao.annotation.Generated;
import org.greenrobot.greendao.annotation.Id;
import org.greenrobot.greendao.annotation.Property;

import java.util.Date;

@Entity
public class Image {
    @Id(autoincrement = true)
    private Long id;
    
    @Property(nameInDb = "ORIGINAL_PATH")
    private String originalPath;
    
    @Property(nameInDb = "COMPRESSED_PATH")
    private String compressedPath;
    
    @Property(nameInDb = "CREATE_TIME")
    private Date createTime;
    
    @Property(nameInDb = "FILE_SIZE")
    private long fileSize;

    @Generated(hash = 1608584591)
    public Image(Long id, String originalPath, String compressedPath, Date createTime, long fileSize) {
        this.id = id;
        this.originalPath = originalPath;
        this.compressedPath = compressedPath;
        this.createTime = createTime;
        this.fileSize = fileSize;
    }

    @Generated(hash = 1556870518)
    public Image() {
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getOriginalPath() {
        return originalPath;
    }

    public void setOriginalPath(String originalPath) {
        this.originalPath = originalPath;
    }

    public String getCompressedPath() {
        return compressedPath;
    }

    public void setCompressedPath(String compressedPath) {
        this.compressedPath = compressedPath;
    }

    public Date getCreateTime() {
        return createTime;
    }

    public void setCreateTime(Date createTime) {
        this.createTime = createTime;
    }

    public long getFileSize() {
        return fileSize;
    }

    public void setFileSize(long fileSize) {
        this.fileSize = fileSize;
    }
}