package com.panharoth.springbootratelimiterwithredis.controller;

import com.panharoth.springbootratelimiterwithredis.common.ApiResponse;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1")
public class RateLimitController {

    @GetMapping("/hello")
    public ApiResponse<String> getHello() {
        return ApiResponse.ok("Hello");
    }
}
