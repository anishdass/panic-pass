package org.panicpass.main.configs;

import lombok.RequiredArgsConstructor;
import org.panicpass.main.models.PanicEvent;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import tools.jackson.databind.ObjectMapper;

@Component
@RequiredArgsConstructor
public class VipNotificationConsumer {
    private final ObjectMapper objectMapper;

    @KafkaListener(topics = "panic-alerts", groupId = "vip-notification-group")
    public void handleVipAlert(String messageJson) {
        try {
            PanicEvent event = objectMapper.readValue(messageJson, PanicEvent.class);
            System.out.printf("[VIP INSTANT PUSH ALERT] Sending Telegram/Webpush to VIP users for listing %s! Price: $%s (Dropped %.1f%%)%n",
                    event.getListingId(), event.getCurrentPrice(), event.getDropPercentage());
        } catch (Exception e) {
            System.err.println("Error processing VIP notification: " + e.getMessage());
        }
    }
}
