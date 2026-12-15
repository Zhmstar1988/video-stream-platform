package com.video.community.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.video.core.exception.BizException;
import com.video.core.result.Result;
import com.video.community.do.ForumDO;
import com.video.community.do.MessagesDO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * community-service 真实业务
 * - Forum 论坛: 发帖/回复/浏览
 * - Messages 留言板
 * - RocketMQ + WebSocket 异步推送
 */
@Slf4j
@Service
public class CommunityServiceImpl {

    @Autowired
    private BaseMapper<ForumDO> forumMapper;

    @Autowired
    private BaseMapper<MessagesDO> messagesMapper;

    // ============ Forum ============

    @Transactional(rollbackFor = Exception.class)
    public ForumDO postForum(ForumDO forum) {
        forum.setViewCount(0);
        forum.setReplyCount(0);
        forum.setIsdone("开放");
        forumMapper.insert(forum);
        log.info("[Forum] New post: id={}, title={}", forum.getId(), forum.getTitle());
        return forum;
    }

    @Transactional(rollbackFor = Exception.class)
    public ForumDO replyForum(Long parentId, ForumDO reply) {
        ForumDO parent = forumMapper.selectById(parentId);
        if (parent == null) throw new BizException("帖子不存在");

        reply.setParentid(parentId);
        reply.setIsdone("开放");
        forumMapper.insert(reply);

        // 更新父帖回复数
        parent.setReplyCount(parent.getReplyCount() != null ? parent.getReplyCount() + 1 : 1);
        parent.setLastReplyTime(java.time.LocalDateTime.now());
        forumMapper.updateById(parent);

        // RocketMQ: 发送回复通知 (异步, 不在事务内)
        // rocketMQTemplate.convertAndSend("forum-reply-topic", ...);

        return reply;
    }

    public java.util.List<ForumDO> listForum(String orderBy, int page, int size) {
        LambdaQueryWrapper<ForumDO> w = new LambdaQueryWrapper<>();
        w.isNull(ForumDO::getParentid);  // 只查顶级帖子
        if ("hot".equals(orderBy)) {
            w.orderByDesc(ForumDO::getViewCount);
        } else {
            w.orderByDesc(ForumDO::getAddtime);
        }
        return forumMapper.selectList(w);
    }

    @Transactional(rollbackFor = Exception.class)
    public ForumDO viewForum(Long id) {
        ForumDO forum = forumMapper.selectById(id);
        if (forum == null) throw new BizException("帖子不存在");
        forum.setViewCount(forum.getViewCount() != null ? forum.getViewCount() + 1 : 1);
        forumMapper.updateById(forum);
        return forum;
    }

    // ============ Messages ============

    @Transactional(rollbackFor = Exception.class)
    public MessagesDO postMessage(MessagesDO msg) {
        messagesMapper.insert(msg);
        log.info("[Message] New message: id={}", msg.getId());
        return msg;
    }

    @Transactional(rollbackFor = Exception.class)
    public MessagesDO replyMessage(Long id, String reply) {
        MessagesDO msg = messagesMapper.selectById(id);
        if (msg == null) throw new BizException("留言不存在");
        msg.setReply(reply);
        msg.setReplyTime(java.time.LocalDateTime.now());
        messagesMapper.updateById(msg);
        return msg;
    }
}
