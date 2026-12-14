package org.example.optimizationworker.messaging;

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

    public void sendAcknowledgment(
            OptimizationAcknowledgmentEvent event
    ) {
        send("optimization-acknowledgments", event.jobId(), event);
    }

    public void sendResult(OptimizationResultEvent event) {
        send("optimization-results", event.jobId(), event);
    }

    private void send(String topic, Long jobId, Object event) {
        try {
            String json = objectMapper.writeValueAsString(event);

            kafkaTemplate.send(
                    topic,
                    jobId.toString(),
                    json
            ).whenComplete((result, exception) -> {
                if (exception != null) {
                    logger.error("Failed to publish Kafka event to topic {} for job {}",
                            topic, jobId, exception);
                } else {
                    logger.info("Published Kafka event to topic {} for job {}", topic, jobId);
                }
            });
        } catch (JsonProcessingException e) {
            logger.error("Failed to serialize Kafka event for topic {} and job {}", topic, jobId, e);
            throw new RuntimeException("Could not serialize event", e);
        }
    }
}