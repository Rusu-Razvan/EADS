package org.example.optimizationworker.messaging;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.example.optimizationworker.config.KafkaTopicConfig;
import org.example.optimizationworker.service.VrpSolver;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
public class OptimizationConsumer {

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

        OptimizationRequestEvent request =
                objectMapper.readValue(
                        message,
                        OptimizationRequestEvent.class
                );

        //Acknowledge that the request was received.
        producer.sendAcknowledgment(
                new OptimizationAcknowledgmentEvent(
                        request.jobId(),
                        "PROCESSING",
                        "Optimization request received"
                )
        );

        //Solve the VRP.
        OptimizationResultEvent result = solver.solve(request);

        //Publish the solution.
        producer.sendResult(result);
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
            System.err.println("Invalid message received in DLQ: " + exception.getOriginalMessage());
        }
    }
}