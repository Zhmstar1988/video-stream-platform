package com.video.video.feign;

import com.video.core.result.Result;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cloud.openfeign.FallbackFactory;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class CatalogClientFallback implements FallbackFactory<CatalogClient> {
    @Override
    public CatalogClient create(Throwable cause) {
        log.error("[CatalogClient] Fallback: {}", cause.getMessage());
        return new CatalogClient() {
            @Override
            public Result<CatalogResp> findById(Long id) { return Result.error("catalog unavailable"); }
            @Override
            public Result<CatalogResp> findByName(String name) { return Result.error("catalog unavailable"); }
            @Override
            public Result<Boolean> validateCategory(CatalogValidateReq req) { return Result.error("catalog unavailable"); }
        };
    }
}
