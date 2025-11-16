package com.omnitrace.ingestion.service;

import com.omnitrace.common.dto.UserActivityEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.SendResult;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.concurrent.CompletableFuture;

@Service
public class EventProducerService {

    private static final Logger log = LoggerFactory.getLogger(EventProducerService.class);
    private static final String TOPIC = "user-activity-events";

    private final KafkaTemplate<String, UserActivityEvent> kafkaTemplate;

    public EventProducerService(KafkaTemplate<String, UserActivityEvent> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

    public void sendEvent(UserActivityEvent event) {
        String key = event.getUserId() != null ? event.getUserId() : "anonymous";

        CompletableFuture<SendResult<String, UserActivityEvent>> future =
                kafkaTemplate.send(TOPIC, key, event);

        future.whenComplete((result, ex) -> {
            if (ex == null) {
                log.info("Sent event with key [{}] to partition [{}] with offset [{}]",
                        key, result.getRecordMetadata().partition(),
                        result.getRecordMetadata().offset());
            } else {
                log.error("Unable to send event with key [{}] due to: {}", key, ex.getMessage());
            }
        });
    }

    public void sendEvents(List<UserActivityEvent> events) {
        events.forEach(this::sendEvent);
    }
}