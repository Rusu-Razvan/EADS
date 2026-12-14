package org.example.vehicle_routing_optimization_system.routeplanning.internal.infrastructure.messaging;

import com.fasterxml.jackson.databind.ObjectMapper;
import java.nio.charset.StandardCharsets;

import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.example.vehicle_routing_optimization_system.routeplanning.internal.application.OptimizationService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.KafkaHeaders;
import org.springframework.stereotype.Component;

@Component
public class OptimizationConsumer {

    private static final Logger logger =
            LoggerFactory.getLogger(OptimizationConsumer.class);

    private final ObjectMapper objectMapper;
    private final OptimizationService optimizationService;

    public OptimizationConsumer(
            ObjectMapper objectMapper,
            OptimizationService optimizationService
    ) {
        this.objectMapper = objectMapper;
        this.optimizationService = optimizationService;
    }

    @KafkaListener(
            topics = KafkaTopicConfig.ACK_TOPIC,
            groupId = "vros-api-group"
    )
    public void consumeAcknowledgment(String message) throws Exception {
        try {
            OptimizationAcknowledgmentEvent event =
                    objectMapper.readValue(
                            message,
                            OptimizationAcknowledgmentEvent.class
                    );
            optimizationService.updateAcknowledgment(event);
            logger.info("Processed optimization acknowledgment for job {} with status {}",
                    event.jobId(), event.status());
        } catch (Exception exception) {
            logger.warn("Failed to process optimization acknowledgment message", exception);
            throw exception;
        }
    }

    @KafkaListener(
            topics = KafkaTopicConfig.RESULT_TOPIC,
            groupId = "vros-api-group"
    )
    public void consumeResult(String message) throws Exception {
        try {
            OptimizationResultEvent event =
                    objectMapper.readValue(
                            message,
                            OptimizationResultEvent.class
                    );
            optimizationService.updateResult(event);
            logger.info("Processed optimization result for job {} with status {}",
                    event.jobId(), event.status());
        } catch (Exception exception) {
            logger.warn("Failed to process optimization result message", exception);
            throw exception;
        }
    }

    @KafkaListener(
            topics = KafkaTopicConfig.DLT_TOPIC,
            groupId = "vros-dlt-group"
    )
    public void consumeDeadLetter(ConsumerRecord<String, String> record) {
        var originalTopicHeader =
                record.headers().lastHeader(KafkaHeaders.DLT_ORIGINAL_TOPIC);
        String originalTopic = originalTopicHeader == null
                ? "unknown"
                : new String(originalTopicHeader.value(), StandardCharsets.UTF_8);

        logger.error(
                "Dead-lettered Kafka message: originalTopic={}, partition={}, offset={}, key={}",
                originalTopic,
                record.partition(),
                record.offset(),
                record.key()
        );
    }
}
