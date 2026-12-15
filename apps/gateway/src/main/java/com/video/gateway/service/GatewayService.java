package com.video.gateway.service;

import com.video.core.result.Result;

public interface GatewayService {
    Result<String> health();
}
