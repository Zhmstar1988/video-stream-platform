package com.video.catalog.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.video.core.result.Result;
import com.video.catalog.do.ShipinleixingDO;
import com.video.catalog.mapper.ShipinleixingMapper;
import com.video.catalog.service.CatalogService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

/**
 * catalog-service 真实业务
 * - Seata AT Participant
 * - Caffeine + Redis 热点缓存 (类型表数据量小, 全表缓存)
 */
@Slf4j
@Service
public class CatalogServiceImpl implements CatalogService {

    @Autowired
    private ShipinleixingMapper mapper;

    @Override
    @Cacheable(value = "video:catalog", key = "#id")
    public Result<CatalogResp> findById(Long id) {
        ShipinleixingDO cat = mapper.selectById(id);
        if (cat == null) return Result.error("类型不存在");
        return Result.success(toResp(cat));
    }

    @Override
    public Result<CatalogResp> findByName(String name) {
        LambdaQueryWrapper<ShipinleixingDO> w = new LambdaQueryWrapper<>();
        w.eq(ShipinleixingDO::getLeixing, name).last("LIMIT 1");
        ShipinleixingDO cat = mapper.selectOne(w);
        if (cat == null) return Result.error("类型不存在");
        return Result.success(toResp(cat));
    }

    /**
     * Seata AT Participant: 验证类型存在
     * 必须有 @Transactional 才能注册 Seata 分支事务
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result<Boolean> validateCategory(String leixing) {
        log.info("[Seata Branch] validateCategory: leixing={}", leixing);
        LambdaQueryWrapper<ShipinleixingDO> w = new LambdaQueryWrapper<>();
        w.eq(ShipinleixingDO::getLeixing, leixing);
        Long count = mapper.selectCount(w);
        boolean exists = count != null && count > 0;
        if (!exists) {
            log.warn("[Seata Branch] validateCategory FAILED: leixing={} not found", leixing);
        }
        return Result.success(exists);
    }

    private CatalogResp toResp(ShipinleixingDO cat) {
        CatalogResp r = new CatalogResp();
        r.setId(cat.getId());
        r.setLeixing(cat.getLeixing());
        return r;
    }
}
