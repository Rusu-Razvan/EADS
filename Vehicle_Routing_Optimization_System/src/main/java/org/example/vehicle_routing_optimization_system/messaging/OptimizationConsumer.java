package org.example.vehicle_routing_optimization_system.messaging;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.example.vehicle_routing_optimization_system.service.OptimizationService;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
public class OptimizationConsumer {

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
        OptimizationAcknowledgmentEvent event =
                objectMapper.readValue(
                        message,
                        OptimizationAcknowledgmentEvent.class
                );

        optimizationService.updateAcknowledgment(event);
    }

    @KafkaListener(
            topics = KafkaTopicConfig.RESULT_TOPIC,
            groupId = "vros-api-group"
    )
    public void consumeResult(String message) throws Exception {
        OptimizationResultEvent event =
                objectMapper.readValue(
                        message,
                        OptimizationResultEvent.class
                );

        optimizationService.updateResult(event);
    }
}