package com.video.gateway.controller;

import com.video.core.result.Result;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
@RequestMapping("/Gateway")
public class GatewayInternalController {

    @GetMapping("/ping")
    public Result<String> ping() {
        return Result.success("pong from gateway-service");
    }
}
