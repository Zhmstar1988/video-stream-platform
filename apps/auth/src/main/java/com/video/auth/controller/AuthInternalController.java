package com.video.auth.controller;

import com.video.core.result.Result;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
@RequestMapping("/Auth")
public class AuthInternalController {

    @GetMapping("/ping")
    public Result<String> ping() {
        return Result.success("pong from auth-service");
    }
}
