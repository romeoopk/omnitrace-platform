package com.omnitrace.query.service;

import com.omnitrace.common.dto.EnrichedUserActivityEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.elasticsearch.core.ElasticsearchOperations;
import org.springframework.data.elasticsearch.core.SearchHit;
import org.springframework.data.elasticsearch.core.SearchHits;
import org.springframework.data.elasticsearch.core.mapping.IndexCoordinates;
import org.springframework.data.elasticsearch.core.query.Criteria;
import org.springframework.data.elasticsearch.core.query.CriteriaQuery;
import org.springframework.data.elasticsearch.core.query.Query;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class ElasticsearchQueryService {

    private static final Logger log = LoggerFactory.getLogger(ElasticsearchQueryService.class);
    private static final DateTimeFormatter INDEX_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    private final ElasticsearchOperations elasticsearchOperations;

    public ElasticsearchQueryService(ElasticsearchOperations elasticsearchOperations) {
        this.elasticsearchOperations = elasticsearchOperations;
    }

    public List<EnrichedUserActivityEvent> searchEvents(String userId, String eventType,
                                                        LocalDateTime startTime, LocalDateTime endTime,
                                                        int page, int size) {
        try {
            Criteria criteria = new Criteria();

            // Add filters if provided
            if (userId != null && !userId.isEmpty()) {
                criteria = criteria.and(new Criteria("userId").is(userId));
            }

            if (eventType != null && !eventType.isEmpty()) {
                criteria = criteria.and(new Criteria("eventType").is(eventType));
            }

            if (startTime != null && endTime != null) {
                criteria = criteria.and(new Criteria("timestamp").between(startTime, endTime));
            } else if (startTime != null) {
                criteria = criteria.and(new Criteria("timestamp").greaterThanEqual(startTime));
            } else if (endTime != null) {
                criteria = criteria.and(new Criteria("timestamp").lessThanEqual(endTime));
            }

            Pageable pageable = PageRequest.of(page, size);
            Query query = new CriteriaQuery(criteria).setPageable(pageable);

            // Search in recent indices (last 7 days for demo purposes)
            String[] indices = getRecentIndices();
            IndexCoordinates indexCoordinates = IndexCoordinates.of(indices);
            SearchHits<EnrichedUserActivityEvent> searchHits =
                    elasticsearchOperations.search(query, EnrichedUserActivityEvent.class, indexCoordinates);

            log.info("Found {} events matching search criteria", searchHits.getTotalHits());

            return searchHits.stream()
                    .map(SearchHit::getContent)
                    .collect(Collectors.toList());

        } catch (Exception e) {
            log.error("Error searching events in Elasticsearch", e);
            throw new RuntimeException("Search failed", e);
        }
    }

    public long getEventCount(String userId, String eventType, LocalDateTime startTime, LocalDateTime endTime) {
        try {
            Criteria criteria = new Criteria();

            if (userId != null && !userId.isEmpty()) {
                criteria = criteria.and(new Criteria("userId").is(userId));
            }

            if (eventType != null && !eventType.isEmpty()) {
                criteria = criteria.and(new Criteria("eventType").is(eventType));
            }

            if (startTime != null && endTime != null) {
                criteria = criteria.and(new Criteria("timestamp").between(startTime, endTime));
            }

            Query query = new CriteriaQuery(criteria);

            String[] indices = getRecentIndices();
            IndexCoordinates indexCoordinates = IndexCoordinates.of(indices);

            SearchHits<EnrichedUserActivityEvent> searchHits =
                    elasticsearchOperations.search(query, EnrichedUserActivityEvent.class, indexCoordinates);

            return searchHits.getTotalHits();

        } catch (Exception e) {
            log.error("Error counting events in Elasticsearch", e);
            throw new RuntimeException("Count failed", e);
        }
    }

    public List<String> getTopEventTypes(LocalDateTime startTime, LocalDateTime endTime, int limit) {
        try {
            Criteria criteria = new Criteria();

            if (startTime != null && endTime != null) {
                criteria = criteria.and(new Criteria("timestamp").between(startTime, endTime));
            }

            Query query = new CriteriaQuery(criteria);
            query.setPageable(PageRequest.of(0, 1000)); // Limit for demo

            String[] indices = getRecentIndices();
            IndexCoordinates indexCoordinates = IndexCoordinates.of(indices);

            SearchHits<EnrichedUserActivityEvent> searchHits =
                    elasticsearchOperations.search(query, EnrichedUserActivityEvent.class, indexCoordinates);

            return searchHits.stream()
                    .map(hit -> hit.getContent().getEventType())
                    .distinct()
                    .limit(limit)
                    .collect(Collectors.toList());

        } catch (Exception e) {
            log.error("Error getting top event types from Elasticsearch", e);
            throw new RuntimeException("Top event types query failed", e);
        }
    }

    public List<EnrichedUserActivityEvent> getEventsByUser(String userId, int limit) {
        try {
            Criteria criteria = new Criteria("userId").is(userId);

            Query query = new CriteriaQuery(criteria);
            query.setPageable(PageRequest.of(0, limit));

            String[] indices = getRecentIndices();
            IndexCoordinates indexCoordinates = IndexCoordinates.of(indices);

            SearchHits<EnrichedUserActivityEvent> searchHits =
                    elasticsearchOperations.search(query, EnrichedUserActivityEvent.class, indexCoordinates);

            return searchHits.stream()
                    .map(SearchHit::getContent)
                    .collect(Collectors.toList());

        } catch (Exception e) {
            log.error("Error getting events for user: {}", userId, e);
            throw new RuntimeException("User events query failed", e);
        }
    }

    public List<EnrichedUserActivityEvent> getRecentEvents(int limit) {
        try {
            // Sort by timestamp descending to get most recent events
            Criteria criteria = new Criteria();
            Query query = new CriteriaQuery(criteria);
            query.setPageable(PageRequest.of(0, limit));

            String[] indices = getRecentIndices();
            IndexCoordinates indexCoordinates = IndexCoordinates.of(indices);

            SearchHits<EnrichedUserActivityEvent> searchHits =
                    elasticsearchOperations.search(query, EnrichedUserActivityEvent.class, indexCoordinates);

            return searchHits.stream()
                    .map(SearchHit::getContent)
                    .sorted((e1, e2) -> e2.getTimestamp().compareTo(e1.getTimestamp())) // Recent first
                    .collect(Collectors.toList());

        } catch (Exception e) {
            log.error("Error getting recent events", e);
            throw new RuntimeException("Recent events query failed", e);
        }
    }

    public List<EnrichedUserActivityEvent> getEventsByType(String eventType, int limit) {
        try {
            Criteria criteria = new Criteria("eventType").is(eventType);

            Query query = new CriteriaQuery(criteria);
            query.setPageable(PageRequest.of(0, limit));

            String[] indices = getRecentIndices();
            IndexCoordinates indexCoordinates = IndexCoordinates.of(indices);

            SearchHits<EnrichedUserActivityEvent> searchHits =
                    elasticsearchOperations.search(query, EnrichedUserActivityEvent.class, indexCoordinates);

            return searchHits.stream()
                    .map(SearchHit::getContent)
                    .collect(Collectors.toList());

        } catch (Exception e) {
            log.error("Error getting events by type: {}", eventType, e);
            throw new RuntimeException("Events by type query failed", e);
        }
    }

    // Alternative method if you need to search specific indices
    public List<EnrichedUserActivityEvent> searchInSpecificIndices(String userId, String eventType,
                                                                   LocalDateTime startTime, LocalDateTime endTime,
                                                                   String[] indices, int page, int size) {
        try {
            Criteria criteria = new Criteria();

            if (userId != null && !userId.isEmpty()) {
                criteria = criteria.and(new Criteria("userId").is(userId));
            }

            if (eventType != null && !eventType.isEmpty()) {
                criteria = criteria.and(new Criteria("eventType").is(eventType));
            }

            if (startTime != null && endTime != null) {
                criteria = criteria.and(new Criteria("timestamp").between(startTime, endTime));
            }

            Pageable pageable = PageRequest.of(page, size);
            Query query = new CriteriaQuery(criteria).setPageable(pageable);

            String[] indices = getRecentIndices();
            IndexCoordinates indexCoordinates = IndexCoordinates.of(indices);

            // For multiple indices, you might need to use a different approach
            // This is a simplified version - in production you might use index patterns
            SearchHits<EnrichedUserActivityEvent> searchHits =
                    elasticsearchOperations.search(query, EnrichedUserActivityEvent.class, indexCoordinates);

            return searchHits.stream()
                    .map(SearchHit::getContent)
                    .collect(Collectors.toList());

        } catch (Exception e) {
            log.error("Error searching in specific indices", e);
            throw new RuntimeException("Search in specific indices failed", e);
        }
    }

    private String getCurrentIndexName() {
        return "user-activity-" + LocalDateTime.now().format(INDEX_FORMATTER);
    }

    private String[] getRecentIndices() {
        // For multi-index search, you might need a different approach
        // This method is kept for reference but not used in the current implementation
        LocalDateTime now = LocalDateTime.now();
        String[] indices = new String[7];
        for (int i = 0; i < 7; i++) {
            String date = now.minusDays(i).format(INDEX_FORMATTER);
            indices[i] = "user-activity-" + date;
        }
        return indices;
    }
}