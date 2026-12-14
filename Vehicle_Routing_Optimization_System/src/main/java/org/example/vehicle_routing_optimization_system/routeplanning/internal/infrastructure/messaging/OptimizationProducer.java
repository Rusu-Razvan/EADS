package org.example.vehicle_routing_optimization_system.routeplanning.internal.infrastructure.messaging;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Service
public class OptimizationProducer {

    private static final Logger logger = LoggerFactory.getLogger(OptimizationProducer.class);

    private final KafkaTemplate<String, String> kafkaTemplate;
    private final ObjectMapper objectMapper;

    public OptimizationProducer(
            KafkaTemplate<String, String> kafkaTemplate,
            ObjectMapper objectMapper
    ) {
        this.kafkaTemplate = kafkaTemplate;
        this.objectMapper = objectMapper;
    }

    public void sendOptimizationRequest(
            OptimizationRequestEvent event
    ) {
        try {
            String json = objectMapper.writeValueAsString(event);

            kafkaTemplate.send(
                    KafkaTopicConfig.REQUEST_TOPIC,
                    event.jobId().toString(),
                    json
            ).whenComplete((result, exception) -> {
                if (exception != null) {
                    logger.error("Failed to publish optimization request for job {}", event.jobId(), exception);
                } else {
                    logger.info("Published optimization request for job {}", event.jobId());
                }
            });
        } catch (JsonProcessingException e) {
            logger.error("Failed to serialize optimization request for job {}", event.jobId(), e);
            throw new RuntimeException(
                    "Could not serialize optimization request", e
            );
        }
    }
}