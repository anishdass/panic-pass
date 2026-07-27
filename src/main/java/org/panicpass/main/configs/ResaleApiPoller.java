package org.panicpass.main.configs;

import lombok.RequiredArgsConstructor;
import org.panicpass.main.services.TicketMarketService;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

@Component
@EnableScheduling
@RequiredArgsConstructor
public class ResaleApiPoller {

    private final TicketMarketService ticketMarketService;

    //    Dedicated virtual thread executor
    private final ExecutorService virtualThreadExecutor = Executors.newVirtualThreadPerTaskExecutor();

    //    Scheduled live market polling every 5 seconds
    @Scheduled(fixedRate = 5000)
    public void pollExternalMarketsConcurrently() {
        virtualThreadExecutor.submit(() -> {
            try {
                ticketMarketService.simulatePriceFluctuations();
            } catch (Exception e) {
                System.out.println("Error during virtual thread market-polling" + e.getMessage());
            }
        });
    }
}
