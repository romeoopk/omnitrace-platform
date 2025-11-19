package com.omnitrace.query.controller;

import com.omnitrace.common.dto.EnrichedUserActivityEvent;
import com.omnitrace.query.service.ElasticsearchQueryService;
import com.omnitrace.query.service.RedisQueryService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/analytics")
@Tag(name = "Analytics Query", description = "API for querying user activity analytics")
public class AnalyticsController {

    private final ElasticsearchQueryService elasticsearchService;
    private final RedisQueryService redisService;

    public AnalyticsController(ElasticsearchQueryService elasticsearchService,
                               RedisQueryService redisService) {
        this.elasticsearchService = elasticsearchService;
        this.redisService = redisService;
    }

    @GetMapping("/events/search")
    @Operation(summary = "Search events with filters")
    public ResponseEntity<List<EnrichedUserActivityEvent>> searchEvents(
            @RequestParam(required = false) String userId,
            @RequestParam(required = false) String eventType,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startTime,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endTime,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "50") int size) {

        List<EnrichedUserActivityEvent> events = elasticsearchService.searchEvents(
                userId, eventType, startTime, endTime, page, size);

        return ResponseEntity.ok(events);
    }

    @GetMapping("/metrics/summary")
    @Operation(summary = "Get real-time metrics summary")
    public ResponseEntity<Map<String, Object>> getMetricsSummary() {
        Map<String, Object> metrics = redisService.getRealTimeMetrics();
        return ResponseEntity.ok(metrics);
    }

    @GetMapping("/metrics/event-types")
    @Operation(summary = "Get event type counts")
    public ResponseEntity<Map<String, Long>> getEventTypeCounts() {
        Map<String, Long> counts = redisService.getEventTypeCounts();
        return ResponseEntity.ok(counts);
    }

    @GetMapping("/metrics/unique-users")
    @Operation(summary = "Get unique user count for today")
    public ResponseEntity<Long> getUniqueUsersToday() {
        Long count = redisService.getUniqueUsersToday();
        return ResponseEntity.ok(count);
    }
}