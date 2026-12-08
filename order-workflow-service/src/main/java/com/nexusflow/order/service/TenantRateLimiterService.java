package com.nexusflow.order.service;

import com.nexusflow.order.config.OrderServiceConfig.RateLimitExceededException;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.Instant;

@Service
@RequiredArgsConstructor
public class TenantRateLimiterService {

    private final StringRedisTemplate redisTemplate;

    public void checkRateLimit(String tenantId, int maxRequestsPerMinute) {
        long currentMinuteBucket = Instant.now().getEpochSecond() / 60;
        String key = "rate_limit:" + tenantId + ":" + currentMinuteBucket;

        Long currentCount = redisTemplate.opsForValue().increment(key);
        if (currentCount != null && currentCount == 1L) {
            redisTemplate.expire(key, Duration.ofSeconds(65));
        }

        if (currentCount != null && currentCount > maxRequestsPerMinute) {
            throw new RateLimitExceededException(
                    "Tenant '" + tenantId + "' exceeded quota of " + maxRequestsPerMinute + " orders/minute");
        }
    }
}