package com.panharoth.springbootratelimiterwithredis.common;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.jspecify.annotations.NonNull;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import java.util.List;
import java.util.concurrent.TimeUnit;

@Component
@RequiredArgsConstructor
public class RateLimitInterceptor implements HandlerInterceptor {
    private final StringRedisTemplate redisTemplate;
    private static final int LIMIT = 50;
    private static final int WINDOW_SEC = 60;

    @Override
    public boolean preHandle(
            HttpServletRequest request,
            @NonNull HttpServletResponse response,
            @NonNull Object handler
    ) throws Exception {
        String clientIp = request.getRemoteAddr();
        String key = "rl:" + clientIp + ":" + (System.currentTimeMillis() / 1000 / WINDOW_SEC);

        Long count = redisTemplate.execute(
                RateLimitScript.SCRIPT,
                List.of(key),
                String.valueOf(LIMIT),
                String.valueOf(WINDOW_SEC)
        );

        if (count == null || count > LIMIT) {
            response.setStatus(429);
            response.getWriter().write("{\"error\":\"Rate limit exceeded\"}");
            return false;
        }

        long ttl = redisTemplate.getExpire(key, TimeUnit.SECONDS);
        response.setHeader("X-RateLimit-Limit", String.valueOf(LIMIT));
        response.setHeader("X-RateLimit-Remaining", String.valueOf(Math.max(0, LIMIT - count)));
        response.setHeader("X-RateLimit-Reset", String.valueOf(System.currentTimeMillis() / 1000 + ttl));
        return true;
    }
}
