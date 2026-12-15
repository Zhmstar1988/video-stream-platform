# Seata AT 分布式事务设计

## 架构决策

| 维度 | 选择 | 原因 |
|------|------|------|
| 模式 | AT (Automatic Transaction) | 对业务代码零侵入, 自动生成 undo_log |
| Coordinator | video-service | 核心编排: upload → catalog → ranking → INSERT |
| 传输 | Feign + Seata HTTP Interceptor | 自动传递 XID |
| 隔离 | 默认 Read Committed | Seata AT 全局锁保证 |

## 事务链: publishVideo

`
Client → Gateway → video-service (@GlobalTransactional "publishVideo")
                        │
                        ├─ Feign → upload-service.verifyVideo()       [@Transactional]
                        │                └─ MinIO 文件完整性检查
                        │
                        ├─ Feign → catalog-service.validateCategory()  [@Transactional]
                        │                └─ 类型存在性验证
                        │
                        ├─ Feign → ranking-service.seedRanking()      [@Transactional]
                        │                └─ INSERT shipinpaiming + Redis ZSet
                        │
                        └─ Local: INSERT shipinfenxiang                [@Transactional]
                           (Seata DataSourceProxy 自动写 undo_log)
`

## 失败处理矩阵

| 失败点 | 影响 | Seata 行为 |
|--------|------|-----------|
| upload verify 失败 | 分支事务回滚 | Coordinator 全局回滚, 所有 undo_log 执行 |
| catalog 验证失败 | 分支事务回滚 | 同上 |
| ranking INSERT 失败 | 分支事务回滚 | 同上 |
| 本地 INSERT 失败 | 本地回滚 | 触发全局回滚 |
| Feign 超时 | Seata 重试 + 最终回滚 | timeoutMills=30000 |

## 全局配置 (Nacos shared-configs/seata.yml)

`yaml
seata:
  tx-service-group: video_tx_group
  data-source-proxy.enabled: true   # MUST for AT mode
  client.tm.default-global-transaction-timeout: 60000
  client.rm.report-retry-count: 5
`
"@ | Out-File -Encoding utf8 "docs\architecture\08-distributed-transaction.md"

# 11-high-concurrency.md (高并发设计)
@"
# 10 万 QPS 5 层优化方案

## 第1层: 接入层

| 优化 | 技术 | 预期效果 |
|------|------|---------|
| DNS 轮询 + CDN | 阿里云 CDN + 阿里 DNS | 静态资源 100% 缓存 |
| WAF | Sentinel 网关规则 | 过滤恶意流量 |
| 连接优化 | Netty pooled + HTTP keepalive | 减少握手开销 |

## 第2层: 网关层

| 优化 | 技术 | 预期效果 |
|------|------|---------|
| Sentinel 全局限流 | QPS=1000 集群 | 防止流量打穿 |
| JWT Reactive | jjwt 0.12.x verifyWith | 响应式非阻塞 |
| 路由缓存 | Nacos 本地缓存 | 减少配置请求 |

## 第3层: 应用层

| 优化 | 技术 | 预期效果 |
|------|------|---------|
| Caffeine 本地缓存 | 热点配置/类型 | 微秒级命中 |
| Redis Cluster | 6节点集群 | 10万+ QPS |
| 异步处理 | RocketMQ + CompletableFuture | 主线程立即返回 |
| 熔断器 | Sentinel + Resilience4j | 自动降级 |
| 线程池隔离 | HikariCP + 自定义线程池 | 防止雪崩 |

## 第4层: 数据层

| 优化 | 技术 | 预期效果 |
|------|------|---------|
| ShardingSphere 4库16表 | shipinfenxiang by leixing | 单表 500 万限制 |
| MySQL 主从 | ReadWriteSplitting | 读扩展 2x |
| ES 8.13 | IK + Completion | 搜索 < 50ms |
| ClickHouse | MergeTree | 聚合 < 100ms |
| Redis 滑动窗口 | ZSet + EXPIRE | 实时热度 Top N |

## 第5层: 基础设施层

| 优化 | 技术 | 预期效果 |
|------|------|---------|
| HPA 自动扩缩 | 70% CPU 阈值 | 弹性伸缩 |
| Istio 连接池 | maxConnections: 100 | 减少 TCP 开销 |
| Pod Disruption Budget | minAvailable=50% | 滚动不宕机 |
| Multi-AZ | AZ-A/B/C 部署 | 跨可用区容灾 |
| Prometheus + Grafana | 实时监控 | 秒级告警 |
