package org.panicpass.main.configs;

import lombok.RequiredArgsConstructor;
import org.panicpass.main.models.PanicEvent;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import tools.jackson.databind.ObjectMapper;

@Component
@RequiredArgsConstructor
public class FreeNotificationConsumer {
    private final ObjectMapper objectMapper;

    @KafkaListener(topics = "panic-alerts", groupId = "free-notification-group")
    public void handleFreeAlert(String messageJson) {
        try {
            PanicEvent event = objectMapper.readValue(messageJson, PanicEvent.class);
            System.out.printf("[FREE TIER BUFFER]Queued notification for free users for listing %s. Holding 30s buffer... %n", event.getListingId());
            Thread.sleep(3000);
            System.out.printf("[FREE TIER DELAYED ALERT]Sent delayed notification for listing %s! Price: %s%n", event.getListingId(), event.getCurrentPrice());
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        } catch (Exception e) {
            System.err.println("Error processing free notification: " + e.getMessage());
        }
    }
}
