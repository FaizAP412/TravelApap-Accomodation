package apap.ti._5.accomodation_2306221352_be.repository;

import apap.ti._5.accomodation_2306221352_be.model.TicketMessage;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

/**
 * Repository interface for TicketMessage entity database operations.
 * <p>
 * Provides CRUD operations and custom queries for ticket message management.
 * Messages are stored permanently and not soft-deleted.
 * </p>
 * 
 * @author APAP Team 5
 * @version 1.0.0
 * @see TicketMessage
 */
@Repository
public interface TicketMessageRepository extends JpaRepository<TicketMessage, UUID> {
    
    /**
     * Finds all messages for a ticket ordered by creation date.
     * Returns messages in chronological order for conversation display.
     * 
     * @param ticketId the ticket UUID
     * @return list of messages, oldest first
     */
    List<TicketMessage> findBySupportTicketTicketIdOrderByCreatedAtAsc(UUID ticketId);
}
