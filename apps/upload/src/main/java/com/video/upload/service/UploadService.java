package com.video.upload.service;

import com.video.core.result.Result;

/**
 * upload-service: MinIO 对象存储 + 视频元数据 + Seata AT
 */
public interface UploadService {

    // Seata AT: 验证视频文件 (MinIO + 文件头)
    Result<VerifyResp> verifyVideo(VerifyReq req);

    // Seata AT: 确认上传
    Result<Void> confirmUpload(ConfirmReq req);

    // MinIO 上传
    Result<UploadResp> upload(java.io.InputStream stream, String fileName, long size, String contentType);

    class VerifyReq {
        private String bucketName;
        private String objectKey;
        private String fileName;
        private Long fileSize;
        public String getBucketName() { return bucketName; }
        public void setBucketName(String v) { bucketName = v; }
        public String getObjectKey() { return objectKey; }
        public void setObjectKey(String v) { objectKey = v; }
        public String getFileName() { return fileName; }
        public void setFileName(String v) { fileName = v; }
        public Long getFileSize() { return fileSize; }
        public void setFileSize(Long v) { fileSize = v; }
    }
    class VerifyResp {
        private boolean valid;
        private String message;
        private String duration;
        private Integer width;
        private Integer height;
        public boolean isValid() { return valid; }
        public void setValid(boolean v) { valid = v; }
        public String getMessage() { return message; }
        public void setMessage(String v) { message = v; }
        public String getDuration() { return duration; }
        public void setDuration(String v) { duration = v; }
        public Integer getWidth() { return width; }
        public void setWidth(Integer v) { width = v; }
        public Integer getHeight() { return height; }
        public void setHeight(Integer v) { height = v; }
    }
    class ConfirmReq {
        private Long uploadId;
        private String objectKey;
        public Long getUploadId() { return uploadId; }
        public void setUploadId(Long v) { uploadId = v; }
        public String getObjectKey() { return objectKey; }
        public void setObjectKey(String v) { objectKey = v; }
    }
    class UploadResp {
        private Long uploadId;
        private String objectKey;
        private String url;
        public Long getUploadId() { return uploadId; }
        public void setUploadId(Long v) { uploadId = v; }
        public String getObjectKey() { return objectKey; }
        public void setObjectKey(String v) { objectKey = v; }
        public String getUrl() { return url; }
        public void setUrl(String v) { url = v; }
    }
}
