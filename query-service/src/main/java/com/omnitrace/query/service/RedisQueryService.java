package com.omnitrace.query.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.ValueOperations;
import org.springframework.data.redis.core.SetOperations;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.TimeUnit;

@Service
public class RedisQueryService {

    private static final Logger log = LoggerFactory.getLogger(RedisQueryService.class);
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    private final RedisTemplate<String, Object> redisTemplate;
    private final ValueOperations<String, Object> valueOps;
    private final SetOperations<String, Object> setOps;

    public RedisQueryService(RedisTemplate<String, Object> redisTemplate) {
        this.redisTemplate = redisTemplate;
        this.valueOps = redisTemplate.opsForValue();
        this.setOps = redisTemplate.opsForSet();
    }

    public Map<String, Object> getRealTimeMetrics() {
        Map<String, Object> metrics = new HashMap<>();

        try {
            // Total events count
            Object totalEvents = valueOps.get("events:total");
            metrics.put("totalEvents", totalEvents != null ? totalEvents : 0);

            // Current hour events
            String currentHourKey = "events:hour:" +
                    LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd:HH"));
            Object hourEvents = valueOps.get(currentHourKey);
            metrics.put("currentHourEvents", hourEvents != null ? hourEvents : 0);

            // Unique users today
            Long uniqueUsersToday = getUniqueUsersToday();
            metrics.put("uniqueUsersToday", uniqueUsersToday);

            // System uptime (simulated)
            metrics.put("systemUptime", "Running");
            metrics.put("lastUpdated", java.time.LocalDateTime.now().toString());

            log.debug("Retrieved real-time metrics: {}", metrics);

        } catch (Exception e) {
            log.error("Error retrieving real-time metrics from Redis", e);
            // Return default values in case of error
            metrics.put("totalEvents", 0);
            metrics.put("currentHourEvents", 0);
            metrics.put("uniqueUsersToday", 0);
            metrics.put("systemUptime", "Unknown");
            metrics.put("lastUpdated", java.time.LocalDateTime.now().toString());
            metrics.put("error", "Failed to retrieve some metrics");
        }

        return metrics;
    }

    public Map<String, Long> getEventTypeCounts() {
        Map<String, Long> eventCounts = new HashMap<>();

        try {
            // Get all keys matching event type pattern
            Set<String> eventTypeKeys = redisTemplate.keys("events:type:*");

            if (eventTypeKeys != null) {
                for (String key : eventTypeKeys) {
                    String eventType = key.replace("events:type:", "");
                    Object count = valueOps.get(key);
                    if (count != null) {
                        eventCounts.put(eventType, Long.parseLong(count.toString()));
                    }
                }
            }

            log.debug("Retrieved event type counts: {}", eventCounts);

        } catch (Exception e) {
            log.error("Error retrieving event type counts from Redis", e);
            // Return empty map in case of error
        }

        return eventCounts;
    }

    public Long getUniqueUsersToday() {
        try {
            String dailyUsersKey = "users:unique:" + LocalDate.now().format(DATE_FORMATTER);
            Long count = setOps.size(dailyUsersKey);
            return count != null ? count : 0L;
        } catch (Exception e) {
            log.error("Error getting unique users count for today", e);
            return 0L;
        }
    }

    public Long getUniqueUsersForDate(LocalDate date) {
        try {
            String usersKey = "users:unique:" + date.format(DATE_FORMATTER);
            Long count = setOps.size(usersKey);
            return count != null ? count : 0L;
        } catch (Exception e) {
            log.error("Error getting unique users count for date: {}", date, e);
            return 0L;
        }
    }

    public Map<String, Long> getHourlyEventsForToday() {
        Map<String, Long> hourlyEvents = new HashMap<>();

        try {
            LocalDate today = LocalDate.now();
            for (int hour = 0; hour < 24; hour++) {
                String hourKey = "events:hour:" + today.format(DateTimeFormatter.ofPattern("yyyy-MM-dd")) +
                        ":" + String.format("%02d", hour);
                Object count = valueOps.get(hourKey);
                if (count != null) {
                    hourlyEvents.put(String.format("%02d:00", hour), Long.parseLong(count.toString()));
                } else {
                    hourlyEvents.put(String.format("%02d:00", hour), 0L);
                }
            }

        } catch (Exception e) {
            log.error("Error retrieving hourly events from Redis", e);
            // Return empty map in case of error
        }

        return hourlyEvents;
    }

    public void incrementCustomCounter(String counterName) {
        try {
            String key = "custom:counter:" + counterName;
            valueOps.increment(key);
            // Set expiration to 30 days for custom counters
            redisTemplate.expire(key, 30, TimeUnit.DAYS);
        } catch (Exception e) {
            log.error("Error incrementing custom counter: {}", counterName, e);
        }
    }

    public Long getCustomCounter(String counterName) {
        try {
            String key = "custom:counter:" + counterName;
            Object value = valueOps.get(key);
            return value != null ? Long.parseLong(value.toString()) : 0L;
        } catch (Exception e) {
            log.error("Error getting custom counter: {}", counterName, e);
            return 0L;
        }
    }

    public Map<String, Object> getSystemHealth() {
        Map<String, Object> health = new HashMap<>();

        try {
            // Check Redis connection
            redisTemplate.getConnectionFactory().getConnection().ping();
            health.put("redis", "OK");

            // Add timestamp
            health.put("timestamp", java.time.LocalDateTime.now().toString());

            // Add memory usage (simulated)
            health.put("memoryUsage", "Normal");

            log.debug("System health check completed");

        } catch (Exception e) {
            log.error("Error in system health check", e);
            health.put("redis", "ERROR");
            health.put("error", e.getMessage());
            health.put("timestamp", java.time.LocalDateTime.now().toString());
        }

        return health;
    }
}