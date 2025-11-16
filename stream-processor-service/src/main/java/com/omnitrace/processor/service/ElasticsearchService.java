package com.omnitrace.processor.service;

import com.omnitrace.common.dto.EnrichedUserActivityEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.elasticsearch.core.ElasticsearchOperations;
import org.springframework.data.elasticsearch.core.IndexedObjectInformation;
import org.springframework.data.elasticsearch.core.mapping.IndexCoordinates;
import org.springframework.data.elasticsearch.core.query.IndexQuery;
import org.springframework.data.elasticsearch.core.query.IndexQueryBuilder;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ElasticsearchService {

    private static final Logger log = LoggerFactory.getLogger(ElasticsearchService.class);
    private static final String INDEX_PREFIX = "user-activity";

    private final ElasticsearchOperations elasticsearchOperations;

    public ElasticsearchService(ElasticsearchOperations elasticsearchOperations) {
        this.elasticsearchOperations = elasticsearchOperations;
    }

    public void indexEvent(EnrichedUserActivityEvent event) {
        try {
            String indexName = getIndexName();

            // Method 1: Using save() method (simpler)
            EnrichedUserActivityEvent savedEvent = elasticsearchOperations.save(event, IndexCoordinates.of(indexName));
            log.info("Indexed event {} with id: {}", event.getEventId(), savedEvent.getEventId());

        } catch (Exception e) {
            log.error("Failed to index event: {}", event.getEventId(), e);
            throw new RuntimeException("Elasticsearch indexing failed", e);
        }
    }

    // Alternative method using IndexQuery (if you need more control)
    public void indexEventWithIndexQuery(EnrichedUserActivityEvent event) {
        try {
            String indexName = getIndexName();

            IndexQuery indexQuery = new IndexQueryBuilder()
                    .withId(event.getEventId()) // Use eventId as document ID
                    .withObject(event)
                    .build();

            String documentId = elasticsearchOperations.index(indexQuery, IndexCoordinates.of(indexName));
            log.info("Indexed event {} with document id: {}", event.getEventId(), documentId);

        } catch (Exception e) {
            log.error("Failed to index event: {}", event.getEventId(), e);
            throw new RuntimeException("Elasticsearch indexing failed", e);
        }
    }

    // Batch indexing for better performance
    public void indexEventsBatch(List<EnrichedUserActivityEvent> events) {
        try {
            String indexName = getIndexName();

            List<IndexQuery> indexQueries = events.stream()
                    .map(event -> new IndexQueryBuilder()
                            .withId(event.getEventId())
                            .withObject(event)
                            .build())
                    .toList();

            List<IndexedObjectInformation> results = elasticsearchOperations.bulkIndex(
                    indexQueries, IndexCoordinates.of(indexName));

            log.info("Bulk indexed {} events", results.size());

        } catch (Exception e) {
            log.error("Failed to bulk index events", e);
            throw new RuntimeException("Elasticsearch bulk indexing failed", e);
        }
    }

    private String getIndexName() {
        return INDEX_PREFIX + "-" + java.time.LocalDate.now().toString();
    }
}