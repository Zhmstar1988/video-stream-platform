package com.video.video.feign;

import com.video.core.result.Result;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cloud.openfeign.FallbackFactory;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class RankingClientFallback implements FallbackFactory<RankingClient> {
    @Override
    public RankingClient create(Throwable cause) {
        log.error("[RankingClient] Fallback: {}", cause.getMessage());
        return new RankingClient() {
            @Override
            public Result<RankingSeedResp> seedRanking(RankingSeedReq req) { return Result.error("ranking unavailable"); }
            @Override
            public Result<Void> updateRank(Long id, RankUpdateReq req) { return Result.error("ranking unavailable"); }
        };
    }
}
