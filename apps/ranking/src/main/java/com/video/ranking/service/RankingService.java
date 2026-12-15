package com.video.ranking.service;

import com.video.core.result.Result;
import java.math.BigDecimal;

/**
 * ranking-service Service
 * 核心能力: Redis 实时热度滑动窗口 + ClickHouse 排名计算 + RocketMQ CDC
 */
public interface RankingService {

    // Seata AT Participant
    Result<RankingSeedResp> seedRanking(RankingSeedReq req);
    Result<Void> updateRank(Long id, RankUpdateReq req);

    // Redis 实时热度 (滑动窗口 QPS 60秒)
    Result<Object> getHotVideos(String category, int limit);

    // DTO 内部类
    class RankingSeedReq {
        private Long videoId;
        private String shipinmingcheng;
        private String leixing;
        private String shipinjianjie;
        private String bofangshizhang;
        private String fabuzhe;
        private String fengmian;
        public Long getVideoId() { return videoId; }
        public void setVideoId(Long v) { videoId = v; }
        public String getShipinmingcheng() { return shipinmingcheng; }
        public void setShipinmingcheng(String v) { shipinmingcheng = v; }
        public String getLeixing() { return leixing; }
        public void setLeixing(String v) { leixing = v; }
        public String getShipinjianjie() { return shipinjianjie; }
        public void setShipinjianjie(String v) { shipinjianjie = v; }
        public String getBofangshizhang() { return bofangshizhang; }
        public void setBofangshizhang(String v) { bofangshizhang = v; }
        public String getFabuzhe() { return fabuzhe; }
        public void setFabuzhe(String v) { fabuzhe = v; }
        public String getFengmian() { return fengmian; }
        public void setFengmian(String v) { fengmian = v; }
    }
    class RankingSeedResp {
        private Long rankingId;
        private Double rankScore;
        public Long getRankingId() { return rankingId; }
        public void setRankingId(Long v) { rankingId = v; }
        public Double getRankScore() { return rankScore; }
        public void setRankScore(Double v) { rankScore = v; }
    }
    class RankUpdateReq {
        private Integer thumbsupnum;
        private Integer clicknum;
        public Integer getThumbsupnum() { return thumbsupnum; }
        public void setThumbsupnum(Integer v) { thumbsupnum = v; }
        public Integer getClicknum() { return clicknum; }
        public void setClicknum(Integer v) { clicknum = v; }
    }
}
