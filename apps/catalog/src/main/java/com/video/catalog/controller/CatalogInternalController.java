package com.video.catalog.controller;

import com.video.core.result.Result;
import com.video.catalog.service.CatalogService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * catalog-service Internal API (Seata AT Participant)
 */
@Slf4j
@RestController
@RequestMapping("/Catalog")
public class CatalogInternalController {

    @Autowired
    private CatalogService catalogService;

    @GetMapping("/{id}")
    public Result<CatalogService.CatalogResp> findById(@PathVariable Long id) {
        return catalogService.findById(id);
    }

    @GetMapping("/name/{name}")
    public Result<CatalogService.CatalogResp> findByName(@PathVariable String name) {
        return catalogService.findByName(name);
    }

    /**
     * Seata AT: 验证类型存在
     * 参与分布式事务分支
     */
    @PostMapping("/validate")
    public Result<Boolean> validateCategory(@RequestBody CatalogService.ValidateReq req) {
        log.info("[Seata Participant] validateCategory: leixing={}", req.getLeixing());
        return catalogService.validateCategory(req.getLeixing());
    }
}
