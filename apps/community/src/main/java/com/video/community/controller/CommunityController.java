package com.video.community.controller;

import com.video.core.result.Result;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
@RequestMapping("/api/community")
public class CommunityController {

    @GetMapping("/health")
    public Result<String> health() {
        return Result.success("OK");
    }
}
