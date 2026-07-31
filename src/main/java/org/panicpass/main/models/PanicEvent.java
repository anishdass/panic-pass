package org.panicpass.main.models;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Getter
@NoArgsConstructor
public class PanicEvent {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)

    @Column(nullable = false)
    private String listingId;

    @Column(nullable = false)
    private long eventId;

    @Column(nullable = false)
    private String section;

    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal previousPrice;

    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal currentPrice;

    @Column(nullable = false)
    private double dropPercentage;

    @Column(nullable = false)
    private int panicScore;

    @Column(nullable = false)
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
