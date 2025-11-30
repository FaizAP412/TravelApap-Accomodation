package apap.ti._5.accomodation_2306221352_be.repository;

import apap.ti._5.accomodation_2306221352_be.model.SupportProgress;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Repository interface for SupportProgress entity database operations.
 * <p>
 * Provides CRUD operations and custom queries for progress entry management.
 * Uses soft delete pattern - entries are marked as deleted rather than removed.
 * </p>
 * 
 * @author APAP Team 5
 * @version 1.0.0
 * @see SupportProgress
 */
@Repository
public interface SupportProgressRepository extends JpaRepository<SupportProgress, UUID> {
    
    /**
     * Finds all non-deleted progress entries for a ticket ordered by creation date.
     * 
     * @param ticketId the ticket UUID
     * @return list of progress entries, oldest first
     */
    List<SupportProgress> findBySupportTicketTicketIdAndDeletedAtIsNullOrderByCreatedAtAsc(UUID ticketId);
    
    /**
     * Finds a non-deleted progress entry by its ID.
     * 
     * @param progressId the progress entry UUID
     * @return the progress entry if found and not deleted
     */
    Optional<SupportProgress> findByProgressIdAndDeletedAtIsNull(UUID progressId);
    
    /**
     * Finds a non-deleted progress entry by ID and user ID.
     * Used to verify ownership before deletion.
     * 
     * @param progressId the progress entry UUID
     * @param userId the user UUID
     * @return the progress entry if found, not deleted, and owned by user
     */
    Optional<SupportProgress> findByProgressIdAndUserIdAndDeletedAtIsNull(UUID progressId, UUID userId);
}
