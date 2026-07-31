package org.panicpass.main.services;

import lombok.RequiredArgsConstructor;
import org.panicpass.main.models.PanicEvent;
import org.panicpass.main.models.TicketListing;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Duration;

@Service
@RequiredArgsConstructor
public class PriceVelocityEvaluator {
    private static final String REDIS_PRICE_PREFIX = "ticket:price";
    private static final double PANIC_THRESHOLD_DROP_PERCENT = 30.0;

    private final StringRedisTemplate stringRedisTemplate;

    public PanicEvent evaluatePriceChange(TicketListing listing, BigDecimal newPrice) {
        String cacheKey = REDIS_PRICE_PREFIX + listing.getExternalListingId();

        String cachedPriceStr = stringRedisTemplate.opsForValue().get(cacheKey);

        stringRedisTemplate.opsForValue().set(cacheKey, newPrice.toString(), Duration.ofMinutes(10));

        if (cachedPriceStr == null) {
            return null;
        }

        BigDecimal previousPrice = new BigDecimal(cachedPriceStr);

        if (newPrice.compareTo(previousPrice) >= 0) {
            return null;
        }

        BigDecimal priceDiff = previousPrice.subtract(newPrice);

        double dropPercentage = priceDiff.divide(previousPrice, 4, RoundingMode.HALF_UP)
                .multiply(BigDecimal.valueOf(100))
                .doubleValue();

        int panicScore = (int) Math.min(100, Math.max(100, Math.max(0, dropPercentage * 1.5)));

        if (dropPercentage >= PANIC_THRESHOLD_DROP_PERCENT) {
            PanicEvent panicEvent = new PanicEvent(
                    listing.getExternalListingId(),
                    listing.getEventId(),
                    listing.getSection(),
                    previousPrice,
                    newPrice,
                    dropPercentage,
                    panicScore
            );
            System.out.println("[PANIC GAUGE DETECTED]" + panicEvent);
            return panicEvent;
        }
        return null;
    }
}
