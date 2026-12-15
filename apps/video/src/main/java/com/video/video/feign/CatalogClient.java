package com.video.video.feign;

import com.video.core.result.Result;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@FeignClient(name = "catalog", path = "/Catalog", fallbackFactory = CatalogClientFallback.class)
public interface CatalogClient {

    @GetMapping("/{id}")
    Result<CatalogResp> findById(@PathVariable Long id);

    @GetMapping("/name/{name}")
    Result<CatalogResp> findByName(@PathVariable String name);

    /**
     * 验证类型存在 (参与 Seata AT 事务)
     */
    @PostMapping("/validate")
    Result<Boolean> validateCategory(@RequestBody CatalogValidateReq req);

    class CatalogResp {
        private Long id;
        private String leixing;
        public Long getId() { return id; }
        public void setId(Long v) { id = v; }
        public String getLeixing() { return leixing; }
        public void setLeixing(String v) { leixing = v; }
    }
    class CatalogValidateReq {
        private String leixing;
        public String getLeixing() { return leixing; }
        public void setLeixing(String v) { leixing = v; }
    }
}
