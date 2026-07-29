package org.panicpass.main.services;

import com.fasterxml.jackson.core.JsonProcessingException;
import org.panicpass.main.models.PanicEvent;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import tools.jackson.databind.ObjectMapper;

@Service
public class PanicProducer {
    private static final String TOPIC = "panic-alerts";
    private final KafkaTemplate<String, String> kafkaTemplate;
    private final ObjectMapper objectMapper;

    public PanicProducer(KafkaTemplate<String, String> kafkaTemplate,
                         ObjectMapper objectMapper) {
        this.kafkaTemplate = kafkaTemplate;
        this.objectMapper = objectMapper;
    }

    public void publishPanicEvent(PanicEvent event) throws JsonProcessingException {
        String jsonPayload = objectMapper.writeValueAsString(event);
        kafkaTemplate.send(TOPIC, event.getListingId(), jsonPayload);
        System.out.println("[KAFKA PRODUCED] Published event to topic '" + TOPIC + "': " + event.getListingId());
    }
}