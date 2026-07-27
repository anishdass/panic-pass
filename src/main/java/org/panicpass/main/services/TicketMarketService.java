package org.panicpass.main.services;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.panicpass.main.models.Ticket;
import org.panicpass.main.repositories.TicketRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.Random;

@Service
@RequiredArgsConstructor
public class TicketMarketService {
    private final TicketRepository ticketRepository;
    private final Random random = new Random();

    @Transactional
    public void simulatePriceFluctuations() {
        List<Ticket> listings = ticketRepository.findAll();

        for (Ticket listing : listings) {
            BigDecimal currentPrice = listing.getCurrentPrice();

            boolean isPanicCrash = random.nextDouble() < .25;

            BigDecimal newPrice;

            if (isPanicCrash) {
                double discountFactor = .4 + (.2 * random.nextDouble());
                newPrice = currentPrice
                        .multiply(BigDecimal.valueOf(discountFactor))
                        .setScale(2, RoundingMode.HALF_UP);
            } else {
                double variance = .95 + (.07 * random.nextDouble());
                newPrice = currentPrice
                        .multiply(BigDecimal.valueOf(variance))
                        .setScale(2, RoundingMode.HALF_UP);
            }

//            Update database record
            listing.setCurrentPrice(newPrice);
            ticketRepository.save(listing);
        }
    }
}
