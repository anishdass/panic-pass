package org.panicpass.main.models;

import jakarta.persistence.*;
import lombok.Getter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "ticket_listings")
@Getter
public class TicketListing {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String externalListingId;

    @Column(nullable = false)
    private Long eventId;

    @Column(nullable = false)
    private String platform;

    @Column(nullable = false)
    private String section;

    @Column(nullable = false)
    private String rowInfo;

    @Column(nullable = false)
    private BigDecimal currentPrice;

    @Column(nullable = false)
    private BigDecimal originalPrice;

    @Column(nullable = false)
    private LocalDateTime updatedAt;

    public TicketListing() {
    }

    public TicketListing(String externalListingId, Long eventId, String platform, String section,
                         String rowInfo, BigDecimal currentPrice, BigDecimal originalPrice) {
        this.externalListingId = externalListingId;
        this.eventId = eventId;
        this.platform = platform;
        this.section = section;
        this.rowInfo = rowInfo;
        this.currentPrice = currentPrice;
        this.originalPrice = originalPrice;
        this.updatedAt = LocalDateTime.now();
    }

    public void setCurrentPrice(BigDecimal currentPrice) {
        this.currentPrice = currentPrice;
        this.updatedAt = LocalDateTime.now();
    }
}
