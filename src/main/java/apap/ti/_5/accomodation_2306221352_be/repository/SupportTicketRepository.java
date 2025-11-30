package apap.ti._5.accomodation_2306221352_be.repository;

import apap.ti._5.accomodation_2306221352_be.model.SupportTicket;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Repository interface for SupportTicket entity database operations.
 * <p>
 * Provides CRUD operations and custom queries for support ticket management.
 * Uses soft delete pattern - tickets are marked as deleted (deleted_at timestamp)
 * rather than physically removed.
 * </p>
 * 
 * <h2>Ticket Status Codes:</h2>
 * <ul>
 *   <li>0 - Open</li>
 *   <li>1 - In Progress</li>
 *   <li>2 - Closed</li>
 * </ul>
 * 
 * @author APAP Team 5
 * @version 1.0.0
 * @see SupportTicket
 */
@Repository
public interface SupportTicketRepository extends JpaRepository<SupportTicket, UUID> {
    
    /**
     * Finds all tickets ordered by creation date descending.
     * 
     * @return list of all tickets, newest first
     */
    List<SupportTicket> findAllByOrderByCreatedAtDesc();
    
    /**
     * Finds tickets for a specific user ordered by creation date descending.
     * 
     * @param userId the user UUID
     * @return list of user's tickets
     */
    List<SupportTicket> findByUserIdOrderByCreatedAtDesc(UUID userId);
    
    /**
     * Finds tickets by status ordered by creation date descending.
     * 
     * @param status the ticket status (0=Open, 1=InProgress, 2=Closed)
     * @return list of tickets with the specified status
     */
    List<SupportTicket> findByStatusOrderByCreatedAtDesc(int status);
    
    /**
     * Finds tickets by external service source ordered by creation date descending.
     * 
     * @param serviceSource the service source (e.g., "Accommodation", "Flight")
     * @return list of tickets from the specified service
     */
    List<SupportTicket> findByExternalServiceSourceOrderByCreatedAtDesc(String serviceSource);
    
    /**
     * Finds tickets by user and status.
     * 
     * @param userId the user UUID
     * @param status the ticket status
     * @return list of matching tickets
     */
    List<SupportTicket> findByUserIdAndStatusOrderByCreatedAtDesc(UUID userId, int status);
    
    /**
     * Finds tickets by user and service source.
     * 
     * @param userId the user UUID
     * @param serviceSource the service source
     * @return list of matching tickets
     */
    List<SupportTicket> findByUserIdAndExternalServiceSourceOrderByCreatedAtDesc(UUID userId, String serviceSource);
    
    /**
     * Finds tickets by status and service source.
     * 
     * @param status the ticket status
     * @param serviceSource the service source
     * @return list of matching tickets
     */
    List<SupportTicket> findByStatusAndExternalServiceSourceOrderByCreatedAtDesc(int status, String serviceSource);
    
    /**
     * Finds tickets with optional filters for user, status, and service source.
     * All parameters are optional - pass null to skip that filter.
     * 
     * @param userId filter by user UUID (optional)
     * @param status filter by status (optional)
     * @param serviceSource filter by service source (optional)
     * @return list of matching tickets
     */
    @Query("SELECT st FROM SupportTicket st WHERE " +
           "(:userId IS NULL OR st.userId = :userId) AND " +
           "(:status IS NULL OR st.status = :status) AND " +
           "(:serviceSource IS NULL OR st.externalServiceSource = :serviceSource) " +
           "ORDER BY st.createdAt DESC")
    List<SupportTicket> findWithFilters(
        @Param("userId") UUID userId,
        @Param("status") Integer status,
        @Param("serviceSource") String serviceSource
    );
    
    /**
     * Finds a non-deleted ticket by its ID.
     * 
     * @param ticketId the ticket UUID
     * @return the ticket if found and not deleted
     */
    Optional<SupportTicket> findByTicketIdAndDeletedAtIsNull(UUID ticketId);
}
