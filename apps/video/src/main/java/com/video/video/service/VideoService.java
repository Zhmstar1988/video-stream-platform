package com.video.video.service;

import com.video.video.do.ShipinfenxiangDO;
import com.video.video.service.impl.VideoServiceImpl;

public interface VideoService {
    // Seata AT 分布式事务
    ShipinfenxiangDO publishVideo(VideoServiceImpl.PublishVideoDTO dto);

    // 普通 CRUD
    ShipinfenxiangDO getById(Long id);
    ShipinfenxiangDO like(Long id);
    ShipinfenxiangDO click(Long id);
    void delete(Long id);
}
