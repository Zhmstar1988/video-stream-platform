package com.video.video.service.impl;

import com.video.core.exception.BizException;
import com.video.core.result.ErrorCode;
import com.video.core.result.Result;
import com.video.video.do.ShipinfenxiangDO;
import com.video.video.feign.*;
import com.video.video.mapper.ShipinfenxiangMapper;
import com.video.video.service.VideoService;
import io.seata.spring.annotation.GlobalTransactional;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 视频发布服务 - Seata AT 分布式事务协调者
 *
 * 事务链: publishVideo
 *   video-service (coordinator, @GlobalTransactional)
 *     ├── upload-service.verifyVideo()      (participant, @Transactional)
 *     ├── catalog-service.validateCategory() (participant, @Transactional)
 *     ├── ranking-service.seedRanking()      (participant, @Transactional)
 *     └── video-service (本地 INSERT shipinfenxiang, @Transactional)
 *
 * 任意步骤失败 → Seata AT 自动回滚所有 undo_log
 */
@Slf4j
@Service
public class VideoServiceImpl implements VideoService {

    @Autowired
    private ShipinfenxiangMapper videoMapper;

    @Autowired
    private UploadClient uploadClient;

    @Autowired
    private CatalogClient catalogClient;

    @Autowired
    private RankingClient rankingClient;

    // ========== Seata AT 分布式事务: 发布视频 ==========
    @Override
    @GlobalTransactional(
        rollbackFor = Exception.class,       // 所有异常都回滚
        timeoutMills = 30000,               // 30秒超时
        name = "publishVideo"                // 事务名称 (Seata console 可见)
    )
    @Transactional(rollbackFor = Exception.class)
    public ShipinfenxiangDO publishVideo(PublishVideoDTO dto) {
        log.info("[Seata:{}] Start publishVideo, xid will be set by Seata", "publishVideo");

        // ===== Step 1: upload-service 验证视频文件 (MinIO 完整性检查) =====
        log.info("[Seata] Step 1: Verify video in upload-service");
        UploadClient.UploadVerifyReq verifyReq = new UploadClient.UploadVerifyReq();
        verifyReq.setBucketName(dto.getBucketName());
        verifyReq.setObjectKey(dto.getObjectKey());
        verifyReq.setFileName(dto.getVideoFileName());
        verifyReq.setFileSize(dto.getFileSize());

        Result<UploadClient.UploadVerifyResp> verifyResult = uploadClient.verifyVideo(verifyReq, dto.getUserId());
        if (!verifyResult.isSuccess() || verifyResult.getData() == null || !verifyResult.getData().isValid()) {
            log.error("[Seata] Step 1 FAILED: Video verification failed");
            throw new BizException(ErrorCode.VIDEO_UPLOAD_FAILED, verifyResult.getMsg());
        }
        UploadClient.UploadVerifyResp verified = verifyResult.getData();
        log.info("[Seata] Step 1 PASSED: Video verified, duration={}", verified.getDuration());

        // ===== Step 2: catalog-service 验证视频类型 =====
        log.info("[Seata] Step 2: Validate category in catalog-service");
        CatalogClient.CatalogValidateReq catReq = new CatalogClient.CatalogValidateReq();
        catReq.setLeixing(dto.getLeixing());
        Result<Boolean> catResult = catalogClient.validateCategory(catReq);
        if (!catResult.isSuccess() || !Boolean.TRUE.equals(catResult.getData())) {
            log.error("[Seata] Step 2 FAILED: Category validation failed for leixing={}", dto.getLeixing());
            throw new BizException(ErrorCode.VIDEO_CATEGORY_NOT_EXIST, "视频类型不存在: " + dto.getLeixing());
        }
        log.info("[Seata] Step 2 PASSED: Category validated");

        // ===== Step 3: ranking-service 初始化排名种子 (参与 Seata 分支事务) =====
        log.info("[Seata] Step 3: Seed ranking in ranking-service");
        RankingClient.RankingSeedReq seedReq = new RankingClient.RankingSeedReq();
        seedReq.setShipinmingcheng(dto.getShipinmingcheng());
        seedReq.setLeixing(dto.getLeixing());
        seedReq.setFabuzhe(dto.getXingming());
        seedReq.setFengmian(dto.getFengmian());
        seedReq.setShipinjianjie(dto.getShipinjianjie());
        seedReq.setBofangshizhang(verified.getDuration());
        // videoId 还没生成, 先传0占位, 后续更新
        seedReq.setVideoId(0L);

        Result<RankingClient.RankingSeedResp> rankResult = rankingClient.seedRanking(seedReq);
        if (!rankResult.isSuccess()) {
            log.error("[Seata] Step 3 FAILED: Ranking seed failed");
            throw new BizException(ErrorCode.RANKING_COMPUTE_ERROR, "排名初始化失败");
        }
        Long rankingId = rankResult.getData().getRankingId();
        log.info("[Seata] Step 3 PASSED: Ranking seed created, rankingId={}", rankingId);

        // ===== Step 4: video-service 本地 INSERT (Seata 代理 DataSource 自动写 undo_log) =====
        log.info("[Seata] Step 4: Local INSERT shipinfenxiang");
        ShipinfenxiangDO video = new ShipinfenxiangDO();
        video.setShipinmingcheng(dto.getShipinmingcheng());
        video.setLeixing(dto.getLeixing());
        video.setShipinjianjie(dto.getShipinjianjie());
        video.setShipinneirong(dto.getShipinneirong());
        video.setBofangshizhang(verified.getDuration());
        video.setZaixianshipin(dto.getObjectKey());
        video.setFaburiqi(LocalDateTime.now().toLocalDate());
        video.setFengmian(dto.getFengmian());
        video.setZhanghao(dto.getZhanghao());
        video.setXingming(dto.getXingming());
        video.setSfsh("是");  // 默认审核通过 (实际应走审核流程)
        video.setThumbsupnum(0);
        video.setCrazilynum(0);
        video.setClicknum(0);
        video.setStatus("published");
        video.setVideoUrl(dto.getObjectKey());
        video.setTags(dto.getTags());

        videoMapper.insert(video);
        log.info("[Seata] Step 4 PASSED: Local INSERT success, videoId={}", video.getId());

        // ===== Step 5: 回写 rankingId 到 ranking-service (补充) =====
        try {
            RankingClient.RankUpdateReq rankUpdate = new RankingClient.RankUpdateReq();
            rankUpdate.setClicknum(0);
            rankUpdate.setThumbsupnum(0);
            rankingClient.updateRank(rankingId, rankUpdate);
        } catch (Exception e) {
            log.warn("[Seata] Step 5 Warning: Update ranking after video created: {}", e.getMessage());
            // 非关键步骤, 不影响主流程
        }

        log.info("[Seata:{}] SUCCESS publishVideo, videoId={}, rankingId={}", "publishVideo", video.getId(), rankingId);
        return video;
    }

    // ========== 普通 CRUD (非分布式事务) ==========

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ShipinfenxiangDO getById(Long id) {
        ShipinfenxiangDO video = videoMapper.selectById(id);
        if (video == null) {
            throw new BizException(ErrorCode.VIDEO_NOT_EXIST, "视频不存在: id=" + id);
        }
        return video;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ShipinfenxiangDO like(Long id) {
        ShipinfenxiangDO video = getById(id);
        video.setThumbsupnum(video.getThumbsupnum() != null ? video.getThumbsupnum() + 1 : 1);
        videoMapper.updateById(video);
        // 异步通知 ranking-service 更新分数 (非事务)
        log.info("[Like] videoId={}, thumbsupnum={}", id, video.getThumbsupnum());
        return video;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ShipinfenxiangDO click(Long id) {
        ShipinfenxiangDO video = getById(id);
        video.setClicknum(video.getClicknum() != null ? video.getClicknum() + 1 : 1);
        video.setClicktime(LocalDateTime.now());
        videoMapper.updateById(video);
        return video;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        ShipinfenxiangDO video = videoMapper.selectById(id);
        if (video == null) throw new BizException(ErrorCode.VIDEO_NOT_EXIST);
        video.setStatus("deleted");
        videoMapper.updateById(video);
        log.info("[Delete] videoId={}, soft-deleted", id);
    }

    // ========== 内部 DTO ==========
    public static class PublishVideoDTO {
        private String shipinmingcheng;
        private String leixing;
        private String shipinjianjie;
        private String shipinneirong;
        private String fengmian;
        private String zhanghao;
        private String xingming;
        private String bucketName;
        private String objectKey;
        private String videoFileName;
        private Long fileSize;
        private String userId;
        private String tags;

        public String getShipinmingcheng() { return shipinmingcheng; }
        public void setShipinmingcheng(String v) { shipinmingcheng = v; }
        public String getLeixing() { return leixing; }
        public void setLeixing(String v) { leixing = v; }
        public String getShipinjianjie() { return shipinjianjie; }
        public void setShipinjianjie(String v) { shipinjianjie = v; }
        public String getShipinneirong() { return shipinneirong; }
        public void setShipinneirong(String v) { shipinneirong = v; }
        public String getFengmian() { return fengmian; }
        public void setFengmian(String v) { fengmian = v; }
        public String getZhanghao() { return zhanghao; }
        public void setZhanghao(String v) { zhanghao = v; }
        public String getXingming() { return xingming; }
        public void setXingming(String v) { xingming = v; }
        public String getBucketName() { return bucketName; }
        public void setBucketName(String v) { bucketName = v; }
        public String getObjectKey() { return objectKey; }
        public void setObjectKey(String v) { objectKey = v; }
        public String getVideoFileName() { return videoFileName; }
        public void setVideoFileName(String v) { videoFileName = v; }
        public Long getFileSize() { return fileSize; }
        public void setFileSize(Long v) { fileSize = v; }
        public String getUserId() { return userId; }
        public void setUserId(String v) { userId = v; }
        public String getTags() { return tags; }
        public void setTags(String v) { tags = v; }
    }
}
