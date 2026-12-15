package com.video.video.feign;

import com.video.core.result.Result;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;

/**
 * upload-service Feign 客户端 (Seata participant)
 * 视频上传验证 - 使用 OpenFeign 传递 XID
 */
@FeignClient(name = "upload", path = "/Upload", fallbackFactory = UploadClientFallback.class)
public interface UploadClient {

    /**
     * 验证视频文件 (MinIO 完整性 + 大小 + 格式)
     */
    @PostMapping("/verify")
    Result<UploadVerifyResp> verifyVideo(@RequestBody UploadVerifyReq req,
                                         @RequestHeader(value = "X-User-Id", required = false) String userId);

    /**
     * 确认上传完成 (标记 MinIO 文件为有效)
     */
    @PostMapping("/confirm")
    Result<Void> confirmUpload(@RequestBody UploadConfirmReq req);

    // DTO 内部类
    class UploadVerifyReq {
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
    class UploadVerifyResp {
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
    class UploadConfirmReq {
        private Long uploadId;
        private String objectKey;
        public Long getUploadId() { return uploadId; }
        public void setUploadId(Long v) { uploadId = v; }
        public String getObjectKey() { return objectKey; }
        public void setObjectKey(String v) { objectKey = v; }
    }
}
