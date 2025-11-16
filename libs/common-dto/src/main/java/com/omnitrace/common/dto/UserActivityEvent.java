package com.omnitrace.common.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDateTime;
import java.util.Map;

@Schema(description = "User activity event data")
public class UserActivityEvent {

    @Schema(description = "Unique event ID", example = "evt_123456")
    private String eventId;

    @Schema(description = "User ID", example = "user_789")
    private String userId;

    @Schema(description = "Session ID", example = "sess_abc123")
    private String sessionId;

    @Schema(description = "Event type", example = "page_view")
    private String eventType;

    @Schema(description = "Event source", example = "web_app")
    private String source;

    @Schema(description = "Event timestamp")
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss.SSS'Z'")
    private LocalDateTime timestamp;

    @Schema(description = "User IP address", example = "192.168.1.1")
    private String ipAddress;

    @Schema(description = "User agent", example = "Mozilla/5.0...")
    private String userAgent;

    @Schema(description = "Page URL", example = "/products/123")
    private String pageUrl;

    @Schema(description = "Additional event properties")
    private Map<String, Object> properties;

    // Constructors
    public UserActivityEvent() {}

    public UserActivityEvent(String eventId, String userId, String eventType,
                             String source, LocalDateTime timestamp) {
        this.eventId = eventId;
        this.userId = userId;
        this.eventType = eventType;
        this.source = source;
        this.timestamp = timestamp;
    }

    // Getters and Setters
    public String getEventId() { return eventId; }
    public void setEventId(String eventId) { this.eventId = eventId; }

    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }

    public String getSessionId() { return sessionId; }
    public void setSessionId(String sessionId) { this.sessionId = sessionId; }

    public String getEventType() { return eventType; }
    public void setEventType(String eventType) { this.eventType = eventType; }

    public String getSource() { return source; }
    public void setSource(String source) { this.source = source; }

    public LocalDateTime getTimestamp() { return timestamp; }
    public void setTimestamp(LocalDateTime timestamp) { this.timestamp = timestamp; }

    public String getIpAddress() { return ipAddress; }
    public void setIpAddress(String ipAddress) { this.ipAddress = ipAddress; }

    public String getUserAgent() { return userAgent; }
    public void setUserAgent(String userAgent) { this.userAgent = userAgent; }

    public String getPageUrl() { return pageUrl; }
    public void setPageUrl(String pageUrl) { this.pageUrl = pageUrl; }

    public Map<String, Object> getProperties() { return properties; }
    public void setProperties(Map<String, Object> properties) { this.properties = properties; }
}