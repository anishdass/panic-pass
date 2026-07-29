package org.panicpass.main.services;

import lombok.RequiredArgsConstructor;
import org.panicpass.main.models.PanicEvent;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class LiveTickerPublisher {
    private final SimpMessagingTemplate messagingTemplate;

    public void broadcastPanicUpdate(PanicEvent event) {
        String eventTopic = "/topic/events" + event.getEventId();
        messagingTemplate.convertAndSend(eventTopic, event);
        messagingTemplate.convertAndSend("/topic/global-panic", event);
        System.out.println("[WEBSOCKET BROADCAST] Pushed PanicEvent to " + eventTopic + " & /topic/global-panic");
    }

}
