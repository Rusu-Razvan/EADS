package org.example.optimizationworker.messaging;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.example.optimizationworker.config.KafkaTopicConfig;
import org.example.optimizationworker.service.VrpSolver;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
public class OptimizationConsumer {

    private static final Logger logger = LoggerFactory.getLogger(OptimizationConsumer.class);

    private final ObjectMapper objectMapper;
    private final VrpSolver solver;
    private final OptimizationProducer producer;

    public OptimizationConsumer(
            ObjectMapper objectMapper,
            VrpSolver solver,
            OptimizationProducer producer
    ) {
        this.objectMapper = objectMapper;
        this.solver = solver;
        this.producer = producer;
    }

    @KafkaListener(
            topics = "optimization-requests",
            groupId = "optimization-worker-group"
    )
    public void consume(String message) throws Exception {
        try {
            OptimizationRequestEvent request =
                    objectMapper.readValue(
                            message,
                            OptimizationRequestEvent.class
                    );
            logger.info("Received optimization request for job {}", request.jobId());

            producer.sendAcknowledgment(
                    new OptimizationAcknowledgmentEvent(
                            request.jobId(),
                            "PROCESSING",
                            "Optimization request received"
                    )
            );

            OptimizationResultEvent result = solver.solve(request);
            producer.sendResult(result);
            logger.info("Completed optimization job {} with status {}",
                    request.jobId(), result.status());
        } catch (Exception exception) {
            logger.warn("Failed to process optimization request from Kafka", exception);
            throw exception;
        }
    }

    @KafkaListener(
            topics = KafkaTopicConfig.DLT_TOPIC,
            groupId = "optimization-worker-dlt-group"
    )
    public void consumeDeadLetter(String message) throws Exception {
        try {
            OptimizationRequestEvent request =
                    objectMapper.readValue(
                            message,
                            OptimizationRequestEvent.class
                    );

            logger.warn("Handling dead-lettered optimization request for job {}", request.jobId());
            producer.sendResult(
                    new OptimizationResultEvent(
                            request.jobId(),
                            "FAILED",
                            java.util.List.of(),
                            java.util.List.of(),
                            0,
                            "Message processing failed after retries"
                    )
            );
        } catch (com.fasterxml.jackson.core.JsonProcessingException exception) {
            logger.error("Invalid message received in the optimization dead-letter topic", exception);
        }
    }
}