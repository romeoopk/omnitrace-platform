package com.omnitrace.common.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDateTime;

@Schema(description = "Enriched user activity event with additional data")
public class EnrichedUserActivityEvent extends UserActivityEvent {

    @Schema(description = "Server-side processing timestamp")
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss.SSS'Z'")
    private LocalDateTime processedAt;

    @Schema(description = "Geolocation country", example = "United States")
    private String country;

    @Schema(description = "Geolocation city", example = "San Francisco")
    private String city;

    @Schema(description = "Device type", example = "desktop")
    private String deviceType;

    public EnrichedUserActivityEvent() {}

    public LocalDateTime getProcessedAt() { return processedAt; }
    public void setProcessedAt(LocalDateTime processedAt) { this.processedAt = processedAt; }

    public String getCountry() { return country; }
    public void setCountry(String country) { this.country = country; }

    public String getCity() { return city; }
    public void setCity(String city) { this.city = city; }

    public String getDeviceType() { return deviceType; }
    public void setDeviceType(String deviceType) { this.deviceType = deviceType; }
}