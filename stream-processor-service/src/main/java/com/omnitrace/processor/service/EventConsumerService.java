package com.omnitrace.processor.service;

import com.omnitrace.common.dto.UserActivityEvent;
import com.omnitrace.common.dto.EnrichedUserActivityEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
public class EventConsumerService {

    private static final Logger log = LoggerFactory.getLogger(EventConsumerService.class);

    private final EventEnrichmentService enrichmentService;
    private final ElasticsearchService elasticsearchService;
    private final RedisService redisService;

    public EventConsumerService(EventEnrichmentService enrichmentService,
                                ElasticsearchService elasticsearchService,
                                RedisService redisService) {
        this.enrichmentService = enrichmentService;
        this.elasticsearchService = elasticsearchService;
        this.redisService = redisService;
    }

    @KafkaListener(topics = "user-activity-events", groupId = "stream-processor")
    public void consume(UserActivityEvent event) {
        try {
            log.info("Processing event: {} from user: {}", event.getEventId(), event.getUserId());

            // Enrich the event
            EnrichedUserActivityEvent enrichedEvent = enrichmentService.enrichEvent(event);
            enrichedEvent.setProcessedAt(LocalDateTime.now());

            // Persist to Elasticsearch
            elasticsearchService.indexEvent(enrichedEvent);

            // Update Redis counters
            redisService.updateCounters(enrichedEvent);

            log.info("Successfully processed event: {}", event.getEventId());

        } catch (Exception e) {
            log.error("Error processing event: {}", event.getEventId(), e);
            // In production, you might want to send to a dead-letter topic
        }
    }
}