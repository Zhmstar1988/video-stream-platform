package com.video.ranking.controller;

import com.video.core.result.Result;
import com.video.ranking.service.RankingService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * ranking-service Internal API (Seata AT Participant)
 * 实现 Redis 实时热度滑动窗口 + ClickHouse 排名计算
 */
@Slf4j
@RestController
@RequestMapping("/Ranking")
public class RankingInternalController {

    @Autowired
    private RankingService rankingService;

    /**
     * Seata AT: 初始化排名种子
     * video-service 发布视频时调用, 参与分布式事务
     */
    @PostMapping("/seed")
    public Result<RankingService.RankingSeedResp> seedRanking(@RequestBody RankingService.RankingSeedReq req) {
        log.info("[Seata Participant] seedRanking: shipinmingcheng={}", req.getShipinmingcheng());
        return rankingService.seedRanking(req);
    }

    /**
     * 更新排名分数 (点赞+点击)
     * 使用 Redis 滑动窗口计算实时热度
     */
    @PostMapping("/{id}/update")
    public Result<Void> updateRank(@PathVariable Long id, @RequestBody RankingService.RankUpdateReq req) {
        log.info("[Ranking] updateRank: id={}", id);
        rankingService.updateRank(id, req);
        return Result.success();
    }
}
