# 12 微服务边界划分

## Bounded Context → Service Mapping

| # | Service | Port | 原始 Entity | 核心能力 |
|---|---------|------|------------|---------|
| 1 | gateway | 8080 | - | Spring Cloud Gateway + JWT + Sentinel |
| 2 | auth | 8081 | token, users | JWT 双Token + 风控 5次锁30min |
| 3 | user | 8082 | yonghu | 用户中心 + 等级积分 + Caffeine+Redis |
| 4 | upload | 8083 | (扩展) | MinIO 对象存储 + 视频验证 + Seata AT |
| 5 | catalog | 8084 | shipinleixing | 视频类型 CRUD + Seata AT |
| 6 | ranking | 8085 | shipinpaiming | 实时热度滑动窗口 + Redis + ClickHouse |
| 7 | video | 8086 | shipinfenxiang | Seata Coordinator + 状态机 + 4库16表 |
| 8 | payment | 8087 | (新增) | Alipay/Wechat Mock + Seata AT + T+1对账 |
| 9 | search | 8088 | (派生) | ES8 + IK 分词 + Completion Suggest + CDC |
| 10 | community | 8089 | forum, messages | 论坛 + 消息 + RocketMQ + WebSocket |
| 11 | content | 8090 | pingtaigonggao | 平台公告 + MinIO 图片 + Redis 热门榜单 |
| 12 | ops | 8091 | (新增) | 健康检查 + 紧急停服 + 回滚 |

## 统一语言 (Bilingual Glossary)

| 中文 | 拼音 (DB) | English | Service |
|------|----------|---------|---------|
| 用户 | yonghu | User | user-service |
| 视频分享 | shipinfenxiang | Video | video-service |
| 视频类型 | shipinleixing | Category | catalog-service |
| 视频排名 | shipinpaiming | Ranking | ranking-service |
| 论坛 | forum | Forum | community-service |
| 留言 | messages | Message | community-service |
| 公告 | pingtaigonggao | Notice | content-service |
| 收藏 | storeup | Favorite | video-service |
| 评论 | discussshipinfenxiang | Comment | video-service |
| 审核 | sfsh | Approval | video-service |
| 点赞 | thumbsupnum | Like | video-service |
| 点击 | clicknum | Click | video-service |
