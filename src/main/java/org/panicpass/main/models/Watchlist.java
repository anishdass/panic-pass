package org.panicpass.main.models;

import jakarta.persistence.*;
import lombok.Getter;

import java.math.BigDecimal;

@Entity
@Table(name = "watchlist")
@Getter
public class Watchlist {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String userEmail;

    @Column(nullable = false)
    private Long eventId;

    @Column(nullable = false)
    private BigDecimal targetMaxPrice;

    @Column(nullable = false)
    private String userTier;

    public Watchlist() {
    }

    public Watchlist(String userEmail, Long eventId, BigDecimal targetMaxPrice, String userTier) {
        this.userEmail = userEmail;
        this.eventId = eventId;
        this.targetMaxPrice = targetMaxPrice;
        this.userTier = userTier;
    }
}
