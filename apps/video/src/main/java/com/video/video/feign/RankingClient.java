package com.video.video.feign;

import com.video.core.result.Result;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@FeignClient(name = "ranking", path = "/Ranking", fallbackFactory = RankingClientFallback.class)
public interface RankingClient {

    /**
     * 初始化排名种子 (发布视频时调用, Seata participant)
     */
    @PostMapping("/seed")
    Result<RankingSeedResp> seedRanking(@RequestBody RankingSeedReq req);

    /**
     * 更新排名分数
     */
    @PostMapping("/{id}/update")
    Result<Void> updateRank(@PathVariable Long id, @RequestBody RankUpdateReq req);

    class RankingSeedReq {
        private Long videoId;
        private String shipinmingcheng;
        private String leixing;
        private String fabuzhe;
        private String fengmian;
        private String shipinjianjie;
        private String bofangshizhang;
        public Long getVideoId() { return videoId; }
        public void setVideoId(Long v) { videoId = v; }
        public String getShipinmingcheng() { return shipinmingcheng; }
        public void setShipinmingcheng(String v) { shipinmingcheng = v; }
        public String getLeixing() { return leixing; }
        public void setLeixing(String v) { leixing = v; }
        public String getFabuzhe() { return fabuzhe; }
        public void setFabuzhe(String v) { fabuzhe = v; }
        public String getFengmian() { return fengmian; }
        public void setFengmian(String v) { fengmian = v; }
        public String getShipinjianjie() { return shipinjianjie; }
        public void setShipinjianjie(String v) { shipinjianjie = v; }
        public String getBofangshizhang() { return bofangshizhang; }
        public void setBofangshizhang(String v) { bofangshizhang = v; }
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
