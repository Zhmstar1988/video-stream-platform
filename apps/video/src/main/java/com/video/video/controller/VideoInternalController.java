package com.video.video.controller;

import com.video.core.result.Result;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
@RequestMapping("/Video")
public class VideoInternalController {

    @GetMapping("/ping")
    public Result<String> ping() {
        return Result.success("pong from video-service");
    }
}
