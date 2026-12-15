package com.video.gateway.service.impl;

import com.video.core.result.Result;
import com.video.gateway.service.GatewayService;
import org.springframework.stereotype.Service;

@Service
public class GatewayServiceImpl implements GatewayService {
    @Override
    public Result<String> health() {
        return Result.success("gateway-service OK");
    }
}
