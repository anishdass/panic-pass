package org.panicpass.main.repositories;

import org.panicpass.main.models.TicketListing;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface TicketListingRepository extends JpaRepository<TicketListing, Long> {
    Optional<TicketListing> findByExternalListingId(String externalListingId);

    List<TicketListing> findByEventId(Long eventId);
}
