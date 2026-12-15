# 视频网站系统 - 分布式微服务平台架构总览

## 原始单体 vs 微服务对比

| 维度 | 原始 Spring Boot 单体 | 分布式微服务平台 |
|------|----------------------|----------------|
| 架构 | 1 个 JAR 应用 | 12 个独立微服务 |
| 数据库 | 1 个 MySQL | MySQL 8 主从 + 4库16表 ShardingSphere + ES8 + ClickHouse |
| 存储 | 本地文件 | MinIO 分布式对象存储 |
| 搜索 | 无 | Elasticsearch 8.13 + IK 分词 + Completion Suggest |
| 缓存 | 无 | Redis 7 Cluster 6节点 + Caffeine 本地缓存 |
| 分布式事务 | 无 | Seata 2.0.0 AT 模式 |
| 网关 | 无 | Spring Cloud Gateway + JWT + Sentinel |
| 消息 | 无 | RocketMQ 5.2.0 + CDC + DLQ |
| 服务治理 | 无 | Nacos 2.3.2 + Sentinel 1.8.6 |
| 观测 | 无 | SkyWalking + Prometheus + Grafana + Loki |

## 技术栈

| 分类 | 技术 | 版本 |
|------|------|------|
| Java | Spring Boot | 3.2.5 |
| Java | Spring Cloud | 2023.0.1 |
| Java | Spring Cloud Alibaba | 2023.0.1.0 |
| Java | MyBatis-Plus | 3.5.5 |
| Java | JJWT (io.jsonwebtoken) | 0.12.6 |
| Java | Druid (Boot 3 starter) | 1.2.23 |
| 注册中心 | Nacos | 2.3.2 |
| 熔断限流 | Sentinel | 1.8.6 |
| 分布式事务 | Seata | 2.0.0 |
| 消息队列 | RocketMQ | 5.2.0 |
| 缓存 | Redis Cluster + Redisson | 7 + 3.27.2 |
| 数据库 | MySQL 8 主从 | 8.0 |
| 分片 | ShardingSphere | 5.5.1 |
| 搜索引擎 | Elasticsearch | 8.13.0 |
| 分析 | ClickHouse | 23.8 |
| 对象存储 | MinIO | 4 |
| 容器 | Docker | 24+ |
| 编排 | Kubernetes + Helm | 1.29+ |
| 网格 | Istio | 1.20+ |
| CICD | Jenkins + GitHub Actions + ArgoCD | - |
