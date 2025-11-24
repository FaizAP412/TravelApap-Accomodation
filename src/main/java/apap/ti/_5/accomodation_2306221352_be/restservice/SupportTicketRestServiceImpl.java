package apap.ti._5.accomodation_2306221352_be.restservice;

import apap.ti._5.accomodation_2306221352_be.model.SupportProgress;
import apap.ti._5.accomodation_2306221352_be.model.SupportTicket;
import apap.ti._5.accomodation_2306221352_be.model.TicketMessage;
import apap.ti._5.accomodation_2306221352_be.repository.AccommodationBookingRepository;
import apap.ti._5.accomodation_2306221352_be.repository.SupportProgressRepository;
import apap.ti._5.accomodation_2306221352_be.repository.SupportTicketRepository;
import apap.ti._5.accomodation_2306221352_be.repository.TicketMessageRepository;
import apap.ti._5.accomodation_2306221352_be.restdto.request.supportticket.AddMessageRequestDTO;
import apap.ti._5.accomodation_2306221352_be.restdto.request.supportticket.AddProgressRequestDTO;
import apap.ti._5.accomodation_2306221352_be.restdto.request.supportticket.CreateSupportTicketRequestDTO;
import apap.ti._5.accomodation_2306221352_be.restdto.request.supportticket.UpdateTicketStatusRequestDTO;
import apap.ti._5.accomodation_2306221352_be.restdto.response.accomodationbooking.AccommodationBookingResponseDTO;
import apap.ti._5.accomodation_2306221352_be.restdto.response.supportticket.SupportProgressResponseDTO;
import apap.ti._5.accomodation_2306221352_be.restdto.response.supportticket.SupportTicketDetailResponseDTO;
import apap.ti._5.accomodation_2306221352_be.restdto.response.supportticket.SupportTicketResponseDTO;
import apap.ti._5.accomodation_2306221352_be.restdto.response.supportticket.TicketMessageResponseDTO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class SupportTicketRestServiceImpl implements SupportTicketRestService {

    private final SupportTicketRepository ticketRepository;
    private final TicketMessageRepository messageRepository;
    private final SupportProgressRepository progressRepository;
    private final AccommodationBookingRepository bookingRepository;
    private final AccommodationBookingRestService bookingService;

    @Override
    public List<SupportTicketResponseDTO> getAllTickets(UUID userId, Integer status, String serviceSource, String userRole) {
        List<SupportTicket> tickets;

        // TODO: Uncomment when role-based authorization is ready
        /*
        // Superadmin can see all tickets
        if ("Superadmin".equalsIgnoreCase(userRole)) {
            if (status != null && serviceSource != null) {
                tickets = ticketRepository.findByStatusAndExternalServiceSourceOrderByCreatedAtDesc(status, serviceSource);
            } else if (status != null) {
                tickets = ticketRepository.findByStatusOrderByCreatedAtDesc(status);
            } else if (serviceSource != null) {
                tickets = ticketRepository.findByExternalServiceSourceOrderByCreatedAtDesc(serviceSource);
            } else {
                tickets = ticketRepository.findAllByOrderByCreatedAtDesc();
            }
        }
        // Vendors can only see tickets related to their service
        else if (isVendorRole(userRole)) {
            String mappedServiceSource = mapRoleToServiceSource(userRole);
            if (status != null) {
                tickets = ticketRepository.findByStatusAndExternalServiceSourceOrderByCreatedAtDesc(status, mappedServiceSource);
            } else {
                tickets = ticketRepository.findByExternalServiceSourceOrderByCreatedAtDesc(mappedServiceSource);
            }
        }
        // Customers can only see their own tickets
        else {
            if (status != null && serviceSource != null) {
                tickets = ticketRepository.findWithFilters(userId, status, serviceSource);
            } else if (status != null) {
                tickets = ticketRepository.findByUserIdAndStatusOrderByCreatedAtDesc(userId, status);
            } else if (serviceSource != null) {
                tickets = ticketRepository.findByUserIdAndExternalServiceSourceOrderByCreatedAtDesc(userId, serviceSource);
            } else {
                tickets = ticketRepository.findByUserIdOrderByCreatedAtDesc(userId);
            }
        }
        */

        // Temporary: Return all tickets without role checking
        if (status != null && serviceSource != null) {
            tickets = ticketRepository.findByStatusAndExternalServiceSourceOrderByCreatedAtDesc(status, serviceSource);
        } else if (status != null) {
            tickets = ticketRepository.findByStatusOrderByCreatedAtDesc(status);
        } else if (serviceSource != null) {
            tickets = ticketRepository.findByExternalServiceSourceOrderByCreatedAtDesc(serviceSource);
        } else {
            tickets = ticketRepository.findAllByOrderByCreatedAtDesc();
        }

        return tickets.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Override
    public SupportTicketDetailResponseDTO getTicketDetail(UUID ticketId) {
        SupportTicket ticket = ticketRepository.findByTicketIdAndDeletedAtIsNull(ticketId)
                .orElseThrow(() -> new IllegalArgumentException("Support ticket not found with ID: " + ticketId));

        // Get messages
        List<TicketMessageResponseDTO> messages = messageRepository
                .findBySupportTicketTicketIdOrderByCreatedAtAsc(ticketId)
                .stream()
                .map(this::convertMessageToDTO)
                .collect(Collectors.toList());

        // Get progress list
        List<SupportProgressResponseDTO> progressList = progressRepository
                .findBySupportTicketTicketIdAndDeletedAtIsNullOrderByCreatedAtAsc(ticketId)
                .stream()
                .map(this::convertProgressToDTO)
                .collect(Collectors.toList());

        // Get booking info based on service source
        AccommodationBookingResponseDTO bookingInfo = null;
        String bookingInfoMessage = null;

        if ("Accommodation".equalsIgnoreCase(ticket.getExternalServiceSource())) {
            try {
                bookingInfo = bookingService.getBookingByID(ticket.getExternalBookingId());
                if (bookingInfo == null) {
                    bookingInfoMessage = "Booking data not found";
                }
            } catch (Exception e) {
                bookingInfoMessage = "Error fetching booking data: " + e.getMessage();
            }
        } else {
            bookingInfoMessage = "Booking info not available for this service source";
        }

        return SupportTicketDetailResponseDTO.builder()
                .ticketId(ticket.getTicketId())
                .userId(ticket.getUserId())
                .userName(ticket.getUserName())
                .subject(ticket.getSubject())
                .description(ticket.getDescription())
                .status(ticket.getStatus())
                .statusLabel(getStatusLabel(ticket.getStatus()))
                .externalServiceSource(ticket.getExternalServiceSource())
                .externalBookingId(ticket.getExternalBookingId())
                .createdAt(ticket.getCreatedAt())
                .updatedAt(ticket.getUpdatedAt())
                .bookingInfo(bookingInfo)
                .bookingInfoMessage(bookingInfoMessage)
                .messages(messages)
                .progressList(progressList)
                .build();
    }

    @Override
    @Transactional
    public SupportTicketResponseDTO createTicket(CreateSupportTicketRequestDTO request) {
        // Validate booking exists based on service source
        validateBookingExists(request.getExternalServiceSource(), request.getExternalBookingId());

        SupportTicket ticket = SupportTicket.builder()
                .userId(request.getUserId())
                .userName(request.getUserName())
                .subject(request.getSubject())
                .description(request.getDescription())
                .status(0) // Open
                .externalServiceSource(request.getExternalServiceSource())
                .externalBookingId(request.getExternalBookingId())
                .build();

        SupportTicket savedTicket = ticketRepository.save(ticket);
        return convertToDTO(savedTicket);
    }

    @Override
    @Transactional
    public SupportTicketResponseDTO updateTicketStatus(UUID ticketId, UpdateTicketStatusRequestDTO request) {
        SupportTicket ticket = ticketRepository.findByTicketIdAndDeletedAtIsNull(ticketId)
                .orElseThrow(() -> new IllegalArgumentException("Support ticket not found with ID: " + ticketId));

        ticket.setStatus(request.getStatus());
        ticket.setUpdatedAt(LocalDateTime.now());

        SupportTicket updatedTicket = ticketRepository.save(ticket);
        return convertToDTO(updatedTicket);
    }

    @Override
    @Transactional
    public void deleteTicket(UUID ticketId, UUID userId, String userRole) {
        SupportTicket ticket = ticketRepository.findByTicketIdAndDeletedAtIsNull(ticketId)
                .orElseThrow(() -> new IllegalArgumentException("Support ticket not found with ID: " + ticketId));

        // Validate: ticket can only be deleted if status is Open
        if (ticket.getStatus() != 0) {
            throw new IllegalArgumentException("Only tickets with Open status can be deleted");
        }

        // TODO: Uncomment when role-based authorization is ready
        /*
        // Validate: only ticket owner or superadmin can delete
        if (!"Superadmin".equalsIgnoreCase(userRole) && !ticket.getUserId().equals(userId)) {
            throw new IllegalArgumentException("You are not authorized to delete this ticket");
        }
        */

        ticketRepository.delete(ticket);
    }

    @Override
    @Transactional
    public SupportProgressResponseDTO addProgress(UUID ticketId, AddProgressRequestDTO request) {
        SupportTicket ticket = ticketRepository.findByTicketIdAndDeletedAtIsNull(ticketId)
                .orElseThrow(() -> new IllegalArgumentException("Support ticket not found with ID: " + ticketId));

        // Validate: cannot add progress if ticket is closed
        if (ticket.getStatus() == 2) {
            throw new IllegalArgumentException("Cannot add progress to a closed ticket");
        }

        SupportProgress progress = SupportProgress.builder()
                .supportTicket(ticket)
                .text(request.getText())
                .role(request.getRole())
                .userId(request.getUserId())
                .userName(request.getUserName())
                .build();

        SupportProgress savedProgress = progressRepository.save(progress);

        // If ticket status is Open, change to In Progress
        if (ticket.getStatus() == 0) {
            ticket.setStatus(1);
            ticket.setUpdatedAt(LocalDateTime.now());
            ticketRepository.save(ticket);
        }

        return convertProgressToDTO(savedProgress);
    }

    @Override
    @Transactional
    public void deleteProgress(UUID ticketId, UUID progressId, UUID userId) {
        ticketRepository.findByTicketIdAndDeletedAtIsNull(ticketId)
                .orElseThrow(() -> new IllegalArgumentException("Support ticket not found with ID: " + ticketId));

        SupportProgress progress = progressRepository.findByProgressIdAndUserIdAndDeletedAtIsNull(progressId, userId)
                .orElseThrow(() -> new IllegalArgumentException("Progress not found or you are not authorized to delete it"));

        progressRepository.delete(progress);
    }

    @Override
    @Transactional
    public TicketMessageResponseDTO addMessage(UUID ticketId, AddMessageRequestDTO request) {
        SupportTicket ticket = ticketRepository.findByTicketIdAndDeletedAtIsNull(ticketId)
                .orElseThrow(() -> new IllegalArgumentException("Support ticket not found with ID: " + ticketId));

        TicketMessage message = TicketMessage.builder()
                .supportTicket(ticket)
                .senderId(request.getSenderId())
                .senderName(request.getSenderName())
                .senderRole(request.getSenderRole())
                .messageBody(request.getMessageBody())
                .build();

        TicketMessage savedMessage = messageRepository.save(message);
        return convertMessageToDTO(savedMessage);
    }

    @Override
    public List<TicketMessageResponseDTO> getMessages(UUID ticketId) {
        // Validate ticket exists
        ticketRepository.findByTicketIdAndDeletedAtIsNull(ticketId)
                .orElseThrow(() -> new IllegalArgumentException("Support ticket not found with ID: " + ticketId));

        return messageRepository.findBySupportTicketTicketIdOrderByCreatedAtAsc(ticketId)
                .stream()
                .map(this::convertMessageToDTO)
                .collect(Collectors.toList());
    }

    // Helper methods
    private void validateBookingExists(String serviceSource, String bookingId) {
        if ("Accommodation".equalsIgnoreCase(serviceSource)) {
            if (!bookingRepository.existsById(bookingId)) {
                throw new IllegalArgumentException("Accommodation booking not found with ID: " + bookingId);
            }
        }
        // Add validation for other service sources when available
    }

    // TODO: Uncomment when role-based authorization is ready
    /*
    private boolean isVendorRole(String role) {
        return role != null && (
                role.equalsIgnoreCase("Accommodation Owner") ||
                role.equalsIgnoreCase("Flight Airline") ||
                role.equalsIgnoreCase("Rental Vendor") ||
                role.equalsIgnoreCase("Insurance Provider") ||
                role.equalsIgnoreCase("Tour Package Vendor")
        );
    }

    private String mapRoleToServiceSource(String role) {
        if (role == null) return null;
        
        if (role.equalsIgnoreCase("Accommodation Owner")) return "Accommodation";
        if (role.equalsIgnoreCase("Flight Airline")) return "Flight";
        if (role.equalsIgnoreCase("Rental Vendor")) return "Vehicle Rental";
        if (role.equalsIgnoreCase("Insurance Provider")) return "Insurance";
        if (role.equalsIgnoreCase("Tour Package Vendor")) return "Package";
        
        return null;
    }
    */

    private String getStatusLabel(int status) {
        switch (status) {
            case 0: return "Open";
            case 1: return "In Progress";
            case 2: return "Closed";
            default: return "Unknown";
        }
    }

    private SupportTicketResponseDTO convertToDTO(SupportTicket ticket) {
        return SupportTicketResponseDTO.builder()
                .ticketId(ticket.getTicketId())
                .userId(ticket.getUserId())
                .userName(ticket.getUserName())
                .subject(ticket.getSubject())
                .description(ticket.getDescription())
                .status(ticket.getStatus())
                .statusLabel(getStatusLabel(ticket.getStatus()))
                .externalServiceSource(ticket.getExternalServiceSource())
                .externalBookingId(ticket.getExternalBookingId())
                .createdAt(ticket.getCreatedAt())
                .updatedAt(ticket.getUpdatedAt())
                .build();
    }

    private TicketMessageResponseDTO convertMessageToDTO(TicketMessage message) {
        return TicketMessageResponseDTO.builder()
                .messageId(message.getMessageId())
                .ticketId(message.getSupportTicket().getTicketId())
                .senderId(message.getSenderId())
                .senderName(message.getSenderName())
                .senderRole(message.getSenderRole())
                .messageBody(message.getMessageBody())
                .createdAt(message.getCreatedAt())
                .build();
    }

    private SupportProgressResponseDTO convertProgressToDTO(SupportProgress progress) {
        return SupportProgressResponseDTO.builder()
                .progressId(progress.getProgressId())
                .ticketId(progress.getSupportTicket().getTicketId())
                .text(progress.getText())
                .role(progress.getRole())
                .userId(progress.getUserId())
                .userName(progress.getUserName())
                .createdAt(progress.getCreatedAt())
                .build();
    }
}
