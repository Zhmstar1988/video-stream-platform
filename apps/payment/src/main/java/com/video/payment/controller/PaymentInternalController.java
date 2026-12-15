package com.video.payment.controller;

import com.video.core.result.Result;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
@RequestMapping("/Payment")
public class PaymentInternalController {

    @GetMapping("/ping")
    public Result<String> ping() {
        return Result.success("pong from payment-service");
    }
}
