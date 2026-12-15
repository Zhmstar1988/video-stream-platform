package com.video.video.feign;

import com.video.core.result.Result;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cloud.openfeign.FallbackFactory;
import org.springframework.stereotype.Component;

/**
 * upload-service Feign Fallback - 熔断降级
 * Seata AT 会补偿最终一致性, 这里只做日志和错误返回
 */
@Slf4j
@Component
public class UploadClientFallback implements FallbackFactory<UploadClient> {
    @Override
    public UploadClient create(Throwable cause) {
        log.error("[UploadClient] Fallback triggered: {}", cause.getMessage());
        return new UploadClient() {
            @Override
            public Result<UploadVerifyResp> verifyVideo(UploadVerifyReq req, String userId) {
                return Result.error("upload-service unavailable: " + cause.getMessage());
            }
            @Override
            public Result<Void> confirmUpload(UploadConfirmReq req) {
                return Result.error("upload-service unavailable");
            }
        };
    }
}
