package com.video.user.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.video.core.exception.BizException;
import com.video.user.do.YonghuDO;
import com.video.user.mapper.YonghuMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * user-service 真实业务
 * - yonghu 用户中心 (原始表名 from legacy db.sql)
 * - Caffeine + Redis 热点缓存
 * - 等级积分系统
 */
@Slf4j
@Service
public class YonghuServiceImpl {

    @Autowired
    private YonghuMapper mapper;

    private static final String CACHE_KEY = "video:user:";

    @Cacheable(value = "video:user", key = "'zhanghao:' + #zhanghao")
    public YonghuDO findByZhanghao(String zhanghao) {
        LambdaQueryWrapper<YonghuDO> w = new LambdaQueryWrapper<>();
        w.eq(YonghuDO::getZhanghao, zhanghao).last("LIMIT 1");
        return mapper.selectOne(w);
    }

    @Cacheable(value = "video:user", key = "'id:' + #id")
    public YonghuDO findById(Long id) {
        return mapper.selectById(id);
    }

    @Transactional(rollbackFor = Exception.class)
    @CacheEvict(value = "video:user", allEntries = true)
    public YonghuDO register(YonghuDO user) {
        // 检查账号唯一性 (表有 UNIQUE KEY uk_zhanghao)
        YonghuDO exist = findByZhanghao(user.getZhanghao());
        if (exist != null) throw new BizException("账号已存在: " + user.getZhanghao());

        user.setLevel(1);
        user.setPoints(0);
        user.setStatus("normal");
        mapper.insert(user);
        log.info("[User] Registered: zhanghao={}", user.getZhanghao());
        return user;
    }

    @Transactional(rollbackFor = Exception.class)
    @CacheEvict(value = "video:user", allEntries = true)
    public YonghuDO updateProfile(Long id, YonghuDO update) {
        YonghuDO exist = mapper.selectById(id);
        if (exist == null) throw new BizException("用户不存在");
        update.setId(id);
        mapper.updateById(update);
        return mapper.selectById(id);
    }

    @Transactional(rollbackFor = Exception.class)
    @CacheEvict(value = "video:user", allEntries = true)
    public void addPoints(Long id, int points) {
        YonghuDO user = mapper.selectById(id);
        if (user == null) throw new BizException("用户不存在");
        user.setPoints(user.getPoints() != null ? user.getPoints() + points : points);
        // 等级计算 (每100积分升1级)
        user.setLevel(Math.max(1, user.getPoints() / 100 + 1));
        mapper.updateById(user);
        log.info("[User] Points added: id={}, +{}, total={}, level={}", id, points, user.getPoints(), user.getLevel());
    }
}
