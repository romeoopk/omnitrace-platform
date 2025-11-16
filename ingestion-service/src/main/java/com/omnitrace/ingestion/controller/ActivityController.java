package com.omnitrace.ingestion.controller;

import com.omnitrace.common.dto.UserActivityEvent;
import com.omnitrace.ingestion.service.EventProducerService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/v1/events")
@Tag(name = "Activity Ingestion", description = "API for ingesting user activity events")
public class ActivityController {

    private final EventProducerService eventProducerService;

    public ActivityController(EventProducerService eventProducerService) {
        this.eventProducerService = eventProducerService;
    }

    @PostMapping
    @Operation(summary = "Ingest a user activity event")
    public ResponseEntity<String> ingestEvent(@Valid @RequestBody UserActivityEvent event) {
        try {
            eventProducerService.sendEvent(event);
            return ResponseEntity.accepted().body("Event accepted for processing");
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Failed to process event: " + e.getMessage());
        }
    }

    @PostMapping("/batch")
    @Operation(summary = "Ingest multiple user activity events")
    public ResponseEntity<String> ingestEvents(@Valid @RequestBody java.util.List<UserActivityEvent> events) {
        try {
            eventProducerService.sendEvents(events);
            return ResponseEntity.accepted().body("Events accepted for processing");
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Failed to process events: " + e.getMessage());
        }
    }
}