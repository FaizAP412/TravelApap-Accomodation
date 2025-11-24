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

public interface SupportTicketRestService {
    
    List<SupportTicketResponseDTO> getAllTickets(UUID userId, Integer status, String serviceSource, String userRole);
    SupportTicketDetailResponseDTO getTicketDetail(UUID ticketId);
    SupportTicketResponseDTO createTicket(CreateSupportTicketRequestDTO request);
    SupportTicketResponseDTO updateTicketStatus(UUID ticketId, UpdateTicketStatusRequestDTO request);
    
    void deleteTicket(UUID ticketId, UUID userId, String userRole);
    
    SupportProgressResponseDTO addProgress(UUID ticketId, AddProgressRequestDTO request);
    
    void deleteProgress(UUID ticketId, UUID progressId, UUID userId);
    
    TicketMessageResponseDTO addMessage(UUID ticketId, AddMessageRequestDTO request);
    
    List<TicketMessageResponseDTO> getMessages(UUID ticketId);
}
