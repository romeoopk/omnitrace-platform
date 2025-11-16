package com.omnitrace.processor.service;

import com.omnitrace.common.dto.UserActivityEvent;
import com.omnitrace.common.dto.EnrichedUserActivityEvent;
import org.springframework.stereotype.Service;

import java.util.Map;

@Service
public class EventEnrichmentService {

    public EnrichedUserActivityEvent enrichEvent(UserActivityEvent event) {
        EnrichedUserActivityEvent enrichedEvent = new EnrichedUserActivityEvent();

        // Copy basic fields
        enrichedEvent.setEventId(event.getEventId());
        enrichedEvent.setUserId(event.getUserId());
        enrichedEvent.setSessionId(event.getSessionId());
        enrichedEvent.setEventType(event.getEventType());
        enrichedEvent.setSource(event.getSource());
        enrichedEvent.setTimestamp(event.getTimestamp());
        enrichedEvent.setIpAddress(event.getIpAddress());
        enrichedEvent.setUserAgent(event.getUserAgent());
        enrichedEvent.setPageUrl(event.getPageUrl());
        enrichedEvent.setProperties(event.getProperties());

        // Enrich with geolocation (simplified - in production use MaxMind DB)
        if (event.getIpAddress() != null) {
            Map<String, String> location = geolocateIp(event.getIpAddress());
            enrichedEvent.setCountry(location.get("country"));
            enrichedEvent.setCity(location.get("city"));
        }

        // Enrich with device type
        enrichedEvent.setDeviceType(detectDeviceType(event.getUserAgent()));

        return enrichedEvent;
    }

    private Map<String, String> geolocateIp(String ipAddress) {
        // Simplified - in production, use MaxMind GeoIP2 database
        return Map.of(
                "country", "United States",
                "city", "San Francisco"
        );
    }

    private String detectDeviceType(String userAgent) {
        if (userAgent == null) return "unknown";

        userAgent = userAgent.toLowerCase();
        if (userAgent.contains("mobile")) return "mobile";
        if (userAgent.contains("tablet")) return "tablet";
        return "desktop";
    }
}