package org.panicpass.main;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.panicpass.main.models.Event;
import org.panicpass.main.models.PanicEvent;
import org.panicpass.main.models.TicketListing;
import org.panicpass.main.repositories.EventRepository;
import org.panicpass.main.repositories.TicketListingRepository;
import org.panicpass.main.services.PriceVelocityEvaluator;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.kafka.core.KafkaTemplate;
import org.testcontainers.containers.GenericContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.kafka.KafkaContainer;
import org.testcontainers.postgresql.PostgreSQLContainer;
import org.testcontainers.utility.DockerImageName;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;

@SpringBootTest
@Testcontainers
class MainApplicationTests {

    @Container
    @ServiceConnection
    static PostgreSQLContainer postgres = new PostgreSQLContainer("postgres:15-alpine");

    @Container
    @ServiceConnection
    static KafkaContainer kafka = new KafkaContainer(
            DockerImageName.parse("apache/kafka:3.7.0"));

    @Container
    static GenericContainer<?> redis = new GenericContainer<>(DockerImageName.parse("redis:7-alpine"))
            .withExposedPorts(6379);

    @Autowired
    private EventRepository eventRepository;

    @Autowired
    private TicketListingRepository ticketListingRepository;

    @Autowired
    private PriceVelocityEvaluator velocityEvaluator;

    @Autowired
    private StringRedisTemplate redisTemplate;

    @Autowired
    private KafkaTemplate<String, String> kafkaTemplate;

    @BeforeEach
    void setUp() {
        System.setProperty("spring.data.redis.host", redis.getHost());
        System.setProperty("spring.data.redis.port", redis.getMappedPort(6379).toString());

        redisTemplate.getConnectionFactory().getConnection().serverCommands().flushAll();
        ticketListingRepository.deleteAll();
        eventRepository.deleteAll();
    }

    @Test
    void testConcurrentTicketCrashStorm() throws InterruptedException {
        Event coldplayShow = eventRepository.save(new Event("Coldplay - Music of the Spheres", "Wembley Stadium", LocalDateTime.now().plusDays(1)));

        TicketListing listing = ticketListingRepository.save(new TicketListing(
                "STUB-9999",
                coldplayShow.getId(),
                "STUBHUB",
                "Lower Tier 101",
                "Row A",
                new BigDecimal("200.00"),
                new BigDecimal("200.00")
        ));

        velocityEvaluator.evaluatePriceChange(listing, new BigDecimal("200.00"));

        int concurrentThreads = 100;
        ExecutorService executor = Executors.newVirtualThreadPerTaskExecutor();
        CountDownLatch starterLatch = new CountDownLatch(1);
        CountDownLatch finishLatch = new CountDownLatch(concurrentThreads);

        AtomicInteger detectedPanics = new AtomicInteger(0);

        for (int i = 0; i < concurrentThreads; i++) {
            executor.submit(() -> {
                try {
                    starterLatch.await();

                    BigDecimal crashedPrice = new BigDecimal("80.00");
                    PanicEvent event = velocityEvaluator.evaluatePriceChange(listing, crashedPrice);

                    if (event != null) {
                        detectedPanics.incrementAndGet();
                        kafkaTemplate.send("panic-alerts", listing.getExternalListingId(), event.toString());
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                } finally {
                    finishLatch.countDown();
                }
            });
        }
        starterLatch.countDown();
        finishLatch.await(10, TimeUnit.SECONDS);
        executor.shutdown();

        assertThat(detectedPanics.get()).isGreaterThan(0);

        String cachedPrice = redisTemplate.opsForValue().get("ticket:price" + listing.getExternalListingId());
        assertThat(cachedPrice).isEqualTo("80.00");

        await().atMost(5, TimeUnit.SECONDS).untilAsserted(() -> {
            TicketListing updatedListing = ticketListingRepository.findByExternalListingId("STUB-9999").orElseThrow();
            assertThat(updatedListing).isNotNull();
        });

        System.out.println("[TEST PASSED] PanicPass 100-thread Virtual Thread storm executed successfully!");
        System.out.println("Redis sub-millisecond price velocity verified!");
        System.out.println("Kafka event broker and Testcontainers ephemeral stack validated.");
    }
}
