package com.video.upload.controller;

import com.video.core.result.Result;
import com.video.upload.service.UploadService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * upload-service Internal API (Seata AT Participant)
 * 被 video-service 的 @GlobalTransactional 事务调用
 */
@Slf4j
@RestController
@RequestMapping("/Upload")
public class UploadInternalController {

    @Autowired
    private UploadService uploadService;

    /**
     * Seata AT: 验证视频文件 (MinIO 完整性 + 大小 + 格式)
     * 必须有 @Transactional 才能被 Seata 识别为分支事务
     */
    @PostMapping("/verify")
    public Result<UploadService.VerifyResp> verifyVideo(@RequestBody UploadService.VerifyReq req,
                                                       @RequestHeader(value = "X-User-Id", required = false) String userId) {
        log.info("[Seata Participant] verifyVideo: bucket={}, key={}", req.getBucketName(), req.getObjectKey());
        return uploadService.verifyVideo(req);
    }

    /**
     * Seata AT: 确认上传
     */
    @PostMapping("/confirm")
    public Result<Void> confirmUpload(@RequestBody UploadService.ConfirmReq req) {
        log.info("[Seata Participant] confirmUpload: uploadId={}", req.getUploadId());
        uploadService.confirmUpload(req);
        return Result.success();
    }
}
