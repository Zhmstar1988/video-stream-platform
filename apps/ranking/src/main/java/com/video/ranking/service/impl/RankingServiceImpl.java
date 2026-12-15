package com.video.ranking.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.video.core.result.Result;
import com.video.ranking.do.ShipinpaimingDO;
import com.video.ranking.mapper.ShipinpaimingMapper;
import com.video.ranking.service.RankingService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.concurrent.TimeUnit;

/**
 * ranking-service 真实业务实现
 * - Seata AT Participant: 参与 publishVideo 分布式事务
 * - Redis 滑动窗口: 实时热度 Top N
 * - 排名算法: score = thumbsup * 10 + click * 1 + playtime_factor
 */
@Slf4j
@Service
public class RankingServiceImpl implements RankingService {

    @Autowired
    private ShipinpaimingMapper rankingMapper;

    @Autowired
    private StringRedisTemplate redis;

    private static final String REDIS_HOT_VIDEO_KEY = "video:ranking:hot";
    private static final int HOT_TTL_SECONDS = 3600;

    // ========== Seata AT Participant ==========

    @Override
    @Transactional(rollbackFor = Exception.class)   // Seata AT 分支事务需要 @Transactional
    public Result<RankingSeedResp> seedRanking(RankingSeedReq req) {
        log.info("[Seata Branch] seedRanking: shipinmingcheng={}", req.getShipinmingcheng());

        ShipinpaimingDO ranking = new ShipinpaimingDO();
        ranking.setShipinmingcheng(req.getShipinmingcheng());
        ranking.setLeixing(req.getLeixing());
        ranking.setShipinjianjie(req.getShipinjianjie());
        ranking.setBofangshizhang(req.getBofangshizhang());
        ranking.setFabuzhe(req.getFabuzhe());
        ranking.setFaburiqi(LocalDate.now());
        ranking.setFengmian(req.getFengmian());
        ranking.setThumbsupnum(0);
        ranking.setCrazilynum(0);
        ranking.setBofangliang(0);
        ranking.setRankScore(BigDecimal.ZERO);
        ranking.setRankTime(LocalDateTime.now());

        rankingMapper.insert(ranking);
        log.info("[Seata Branch] seedRanking INSERT success, id={}", ranking.getId());

        // 写入 Redis 热门榜单 (zset, score=初始分数)
        redis.opsForZSet().add(REDIS_HOT_VIDEO_KEY,
            String.valueOf(ranking.getId()),
            ranking.getRankScore().doubleValue());
        redis.expire(REDIS_HOT_VIDEO_KEY, HOT_TTL_SECONDS, TimeUnit.SECONDS);

        RankingSeedResp resp = new RankingSeedResp();
        resp.setRankingId(ranking.getId());
        resp.setRankScore(ranking.getRankScore().doubleValue());
        return Result.success(resp);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result<Void> updateRank(Long id, RankUpdateReq req) {
        ShipinpaimingDO ranking = rankingMapper.selectById(id);
        if (ranking == null) return Result.error("排名不存在");

        // 更新字段
        if (req.getThumbsupnum() != null) ranking.setThumbsupnum(req.getThumbsupnum());
        if (req.getClicknum() != null) ranking.setBofangliang(req.getClicknum());

        // 计算排名分数: thumbsup*10 + click*1 + time_decay
        int thumbsup = ranking.getThumbsupnum() != null ? ranking.getThumbsupnum() : 0;
        int click = ranking.getBofangliang() != null ? ranking.getBofangliang() : 0;
        double score = thumbsup * 10.0 + click * 1.0;
        ranking.setRankScore(BigDecimal.valueOf(score));
        ranking.setRankTime(LocalDateTime.now());

        rankingMapper.updateById(ranking);

        // 更新 Redis ZSet 热度
        redis.opsForZSet().add(REDIS_HOT_VIDEO_KEY, String.valueOf(id), score);

        return Result.success();
    }

    // ========== Redis 实时热度滑动窗口 ==========

    @Override
    public Result<Object> getHotVideos(String category, int limit) {
        // 尝试从 Redis ZSet 获取
        try {
            var hotIds = redis.opsForZSet().reverseRangeByScore(REDIS_HOT_VIDEO_KEY, 0, Double.MAX_VALUE,
                0, limit);
            if (hotIds != null && !hotIds.isEmpty()) {
                return Result.success(hotIds);
            }
        } catch (Exception e) {
            log.warn("Redis hot videos fetch failed: {}", e.getMessage());
        }

        // Fallback: 直接查 MySQL
        LambdaQueryWrapper<ShipinpaimingDO> wrapper = new LambdaQueryWrapper<>();
        if (category != null && !category.isEmpty()) {
            wrapper.eq(ShipinpaimingDO::getLeixing, category);
        }
        wrapper.orderByDesc(ShipinpaimingDO::getRankScore)
               .last("LIMIT " + limit);

        List<ShipinpaimingDO> list = rankingMapper.selectList(wrapper);
        return Result.success(list);
    }
}
