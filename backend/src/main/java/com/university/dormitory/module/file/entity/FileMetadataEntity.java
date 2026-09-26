package com.university.dormitory.module.file.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.university.dormitory.common.persistence.BaseEntity;

@TableName("file_metadata")
public class FileMetadataEntity extends BaseEntity {
    private Long ownerUserId;
    private String resourceType;
    private Long resourceId;
    private String originalName;
    private String storedName;
    private String relativePath;
    private String mimeType;
    private Long sizeBytes;
    private String sha256;
    private String status;

    public Long getOwnerUserId() { return ownerUserId; }
    public void setOwnerUserId(Long value) { ownerUserId = value; }
    public String getResourceType() { return resourceType; }
    public void setResourceType(String value) { resourceType = value; }
    public Long getResourceId() { return resourceId; }
    public void setResourceId(Long value) { resourceId = value; }
    public String getOriginalName() { return originalName; }
    public void setOriginalName(String value) { originalName = value; }
    public String getStoredName() { return storedName; }
    public void setStoredName(String value) { storedName = value; }
    public String getRelativePath() { return relativePath; }
    public void setRelativePath(String value) { relativePath = value; }
    public String getMimeType() { return mimeType; }
    public void setMimeType(String value) { mimeType = value; }
    public Long getSizeBytes() { return sizeBytes; }
    public void setSizeBytes(Long value) { sizeBytes = value; }
    public String getSha256() { return sha256; }
    public void setSha256(String value) { sha256 = value; }
    public String getStatus() { return status; }
    public void setStatus(String value) { status = value; }
}
