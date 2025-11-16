package com.omnitrace.processor.service;

import com.omnitrace.common.dto.EnrichedUserActivityEvent;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;

@Service
public class RedisService {

    private final RedisTemplate<String, Object> redisTemplate;

    public RedisService(RedisTemplate<String, Object> redisTemplate) {
        this.redisTemplate = redisTemplate;
    }

    public void updateCounters(EnrichedUserActivityEvent event) {
        try {
            String hourKey = "events:hour:" + java.time.LocalDateTime.now().format(
                    java.time.format.DateTimeFormatter.ofPattern("yyyy-MM-dd:HH"));

            // Increment total events counter
            redisTemplate.opsForValue().increment("events:total");

            // Increment hourly counter
            redisTemplate.opsForValue().increment(hourKey);
            redisTemplate.expire(hourKey, Duration.ofHours(2));

            // Increment event type counter
            redisTemplate.opsForValue().increment("events:type:" + event.getEventType());

            // Update unique users set for the day
            String dailyUsersKey = "users:unique:" + java.time.LocalDate.now().toString();
            redisTemplate.opsForSet().add(dailyUsersKey, event.getUserId());
            redisTemplate.expire(dailyUsersKey, Duration.ofDays(1));

        } catch (Exception e) {
            throw new RuntimeException("Redis operation failed", e);
        }
    }
}