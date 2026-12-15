package com.video.user.service.impl;

import com.video.core.result.Result;
import com.video.user.service.UserService;
import org.springframework.stereotype.Service;

@Service
public class UserServiceImpl implements UserService {
    @Override
    public Result<String> health() {
        return Result.success("user-service OK");
    }
}
