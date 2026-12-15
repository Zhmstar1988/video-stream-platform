package com.video.catalog.service;

import com.video.core.result.Result;

public interface CatalogService {
    Result<CatalogResp> findById(Long id);
    Result<CatalogResp> findByName(String name);
    Result<Boolean> validateCategory(String leixing);

    class CatalogResp {
        private Long id;
        private String leixing;
        public Long getId() { return id; }
        public void setId(Long v) { id = v; }
        public String getLeixing() { return leixing; }
        public void setLeixing(String v) { leixing = v; }
    }
    class ValidateReq {
        private String leixing;
        public String getLeixing() { return leixing; }
        public void setLeixing(String v) { leixing = v; }
    }
}
