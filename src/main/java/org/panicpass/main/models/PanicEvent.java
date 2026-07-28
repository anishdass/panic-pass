package org.panicpass.main.models;

import jakarta.persistence.Entity;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Getter
@NoArgsConstructor
public class PanicEvent {
    private String listingId;
    private long eventId;
    private String section;
    private BigDecimal previousPrice;
    private BigDecimal currentPrice;
    private double dropPercentage;
    private int panicScore;
    private LocalDateTime detectedAt;

    public PanicEvent(String listingId,
                      long eventId,
                      String section,
                      BigDecimal previousPrice,
                      BigDecimal currentPrice,
                      double dropPercentage,
                      int panicScore) {
        this.listingId = listingId;
        this.eventId = eventId;
        this.section = section;
        this.previousPrice = previousPrice;
        this.currentPrice = currentPrice;
        this.dropPercentage = dropPercentage;
        this.panicScore = panicScore;
        this.detectedAt = LocalDateTime.now();
    }

    @Override
    public String toString() {
        return String.format("PanicEvent[Listing: %s, EventId: %s, Section:%s, Dropped:%.1f%% ($%s -> $%s), PanicScore:%d%%]",
                listingId, eventId, section, dropPercentage, previousPrice, currentPrice, panicScore);
    }
}
