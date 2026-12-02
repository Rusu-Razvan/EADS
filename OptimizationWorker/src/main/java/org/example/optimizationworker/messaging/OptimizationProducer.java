package org.example.optimizationworker.messaging;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Service
public class OptimizationProducer {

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
            );
        } catch (JsonProcessingException e) {
            throw new RuntimeException("Could not serialize event", e);
        }
    }
}