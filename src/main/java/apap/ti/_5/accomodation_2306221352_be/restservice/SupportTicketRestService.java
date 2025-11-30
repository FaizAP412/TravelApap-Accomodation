package apap.ti._5.accomodation_2306221352_be.restservice;

import apap.ti._5.accomodation_2306221352_be.restdto.request.supportticket.AddMessageRequestDTO;
import apap.ti._5.accomodation_2306221352_be.restdto.request.supportticket.AddProgressRequestDTO;
import apap.ti._5.accomodation_2306221352_be.restdto.request.supportticket.CreateSupportTicketRequestDTO;
import apap.ti._5.accomodation_2306221352_be.restdto.request.supportticket.UpdateTicketStatusRequestDTO;
import apap.ti._5.accomodation_2306221352_be.restdto.response.supportticket.SupportProgressResponseDTO;
import apap.ti._5.accomodation_2306221352_be.restdto.response.supportticket.SupportTicketDetailResponseDTO;
import apap.ti._5.accomodation_2306221352_be.restdto.response.supportticket.SupportTicketResponseDTO;
import apap.ti._5.accomodation_2306221352_be.restdto.response.supportticket.TicketMessageResponseDTO;

import java.util.List;
import java.util.UUID;

/**
 * Service interface for managing support ticket operations.
 * <p>
 * Provides methods for CRUD operations on support tickets,
 * message handling, and progress tracking. Supports integration
 * with external booking services (Accommodation, Flight, Vehicle Rental,
 * Insurance, Package).
 * </p>
 * 
 * <h2>Ticket Status Workflow:</h2>
 * <ol>
 *   <li>0 - Open (initial state)</li>
 *   <li>1 - In Progress (being handled)</li>
 *   <li>2 - Closed (resolved)</li>
 * </ol>
 * 
 * @author APAP Team 5
 * @version 1.0.0
 * @see SupportTicketRestServiceImpl
 */
public interface SupportTicketRestService {
    
    /**
     * Retrieves all tickets with optional filtering.
     * 
     * @param userId filter by user ID (null for all users, admin only)
     * @param status filter by ticket status (0=Open, 1=InProgress, 2=Closed)
     * @param serviceSource filter by external service source
     * @param userRole the role of the requesting user
     * @return filtered list of support tickets
     */
    List<SupportTicketResponseDTO> getAllTickets(UUID userId, Integer status, String serviceSource, String userRole);
    
    /**
     * Retrieves detailed information for a specific ticket.
     * Includes messages and progress history.
     * 
     * @param ticketId the ticket UUID
     * @return detailed ticket information
     */
    SupportTicketDetailResponseDTO getTicketDetail(UUID ticketId);
    
    /**
     * Creates a new support ticket.
     * 
     * @param request the ticket creation request data
     * @return the created ticket details
     */
    SupportTicketResponseDTO createTicket(CreateSupportTicketRequestDTO request);
    
    /**
     * Updates the status of a support ticket.
     * 
     * @param ticketId the ticket UUID to update
     * @param request the status update request
     * @return the updated ticket details
     */
    SupportTicketResponseDTO updateTicketStatus(UUID ticketId, UpdateTicketStatusRequestDTO request);
    
    /**
     * Soft-deletes a support ticket.
     * Only the ticket owner or admin can delete tickets.
     * 
     * @param ticketId the ticket UUID to delete
     * @param userId the requesting user's ID
     * @param userRole the requesting user's role
     */
    void deleteTicket(UUID ticketId, UUID userId, String userRole);
    
    /**
     * Adds a progress entry to a support ticket.
     * 
     * @param ticketId the ticket UUID
     * @param request the progress entry data
     * @return the created progress entry
     */
    SupportProgressResponseDTO addProgress(UUID ticketId, AddProgressRequestDTO request);
    
    /**
     * Deletes a progress entry from a ticket.
     * Only the progress creator can delete their entries.
     * 
     * @param ticketId the ticket UUID
     * @param progressId the progress entry UUID to delete
     * @param userId the requesting user's ID
     */
    void deleteProgress(UUID ticketId, UUID progressId, UUID userId);
    
    /**
     * Adds a message to a support ticket conversation.
     * 
     * @param ticketId the ticket UUID
     * @param request the message data
     * @return the created message
     */
    TicketMessageResponseDTO addMessage(UUID ticketId, AddMessageRequestDTO request);
    
    /**
     * Retrieves all messages for a specific ticket.
     * 
     * @param ticketId the ticket UUID
     * @return list of messages in chronological order
     */
    List<TicketMessageResponseDTO> getMessages(UUID ticketId);
}
