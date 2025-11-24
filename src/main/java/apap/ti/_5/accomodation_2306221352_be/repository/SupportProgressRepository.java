package apap.ti._5.accomodation_2306221352_be.repository;

import apap.ti._5.accomodation_2306221352_be.model.SupportProgress;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface SupportProgressRepository extends JpaRepository<SupportProgress, UUID> {
    
    List<SupportProgress> findBySupportTicketTicketIdAndDeletedAtIsNullOrderByCreatedAtAsc(UUID ticketId);
    
    Optional<SupportProgress> findByProgressIdAndDeletedAtIsNull(UUID progressId);
    
    Optional<SupportProgress> findByProgressIdAndUserIdAndDeletedAtIsNull(UUID progressId, UUID userId);
}
