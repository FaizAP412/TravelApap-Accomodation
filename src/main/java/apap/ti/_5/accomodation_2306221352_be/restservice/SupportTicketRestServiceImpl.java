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
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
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
    private final ExternalApiService externalApiService;

    // Helper methods to extract user info from SecurityContext
    private String getCurrentUserRole() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.getDetails() instanceof Map) {
            Map<String, Object> details = (Map<String, Object>) auth.getDetails();
            return (String) details.get("role");
        }
        return null;
    }

    private UUID getCurrentUserId() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.getDetails() instanceof Map) {
            Map<String, Object> details = (Map<String, Object>) auth.getDetails();
            String userId = (String) details.get("userId");
            return userId != null ? UUID.fromString(userId) : null;
        }
        return null;
    }

    private String getCurrentUserName() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.getDetails() instanceof Map) {
            Map<String, Object> details = (Map<String, Object>) auth.getDetails();
            return (String) details.get("username");
        }
        return null;
    }

    private boolean isSuperadmin() {
        String role = getCurrentUserRole();
        return "Superadmin".equalsIgnoreCase(role);
    }

    private boolean isVendorRole(String role) {
        return role != null && (
                role.equalsIgnoreCase("Accomodation Owner") ||
                role.equalsIgnoreCase("Flight Airline") ||
                role.equalsIgnoreCase("Rental Vendor") ||
                role.equalsIgnoreCase("Insurance Provider") ||
                role.equalsIgnoreCase("Tour Package Vendor")
        );
    }

    private String mapRoleToServiceSource(String role) {
        if (role == null) return null;
        
        if (role.equalsIgnoreCase("Accomodation Owner")) return "Accommodation";
        if (role.equalsIgnoreCase("Flight Airline")) return "Flight";
        if (role.equalsIgnoreCase("Rental Vendor")) return "Vehicle Rental";
        if (role.equalsIgnoreCase("Insurance Provider")) return "Insurance";
        if (role.equalsIgnoreCase("Tour Package Vendor")) return "Package";
        
        return null;
    }

    @Override
    public List<SupportTicketResponseDTO> getAllTickets(UUID userId, Integer status, String serviceSource, String userRole) {
        // Get current user info from SecurityContext
        String currentUserRole = getCurrentUserRole();
        UUID currentUserId = getCurrentUserId();
        
        List<SupportTicket> tickets;

        // RBAC: Superadmin can see all tickets
        if (isSuperadmin()) {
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
        // RBAC: Vendors can only see tickets related to their service
        else if (isVendorRole(currentUserRole)) {
            String mappedServiceSource = serviceSource != null ? serviceSource : mapRoleToServiceSource(currentUserRole);
            if (status != null) {
                tickets = ticketRepository.findByStatusAndExternalServiceSourceOrderByCreatedAtDesc(status, mappedServiceSource);
            } else {
                tickets = ticketRepository.findByExternalServiceSourceOrderByCreatedAtDesc(mappedServiceSource);
            }
        }
        // RBAC: Customers can only see their own tickets
        else {
            if (status != null && serviceSource != null) {
                tickets = ticketRepository.findWithFilters(currentUserId, status, serviceSource);
            } else if (status != null) {
                tickets = ticketRepository.findByUserIdAndStatusOrderByCreatedAtDesc(currentUserId, status);
            } else if (serviceSource != null) {
                tickets = ticketRepository.findByUserIdAndExternalServiceSourceOrderByCreatedAtDesc(currentUserId, serviceSource);
            } else {
                tickets = ticketRepository.findByUserIdOrderByCreatedAtDesc(currentUserId);
            }
        }

        return tickets.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Override
    public SupportTicketDetailResponseDTO getTicketDetail(UUID ticketId) {
        SupportTicket ticket = ticketRepository.findByTicketIdAndDeletedAtIsNull(ticketId)
                .orElseThrow(() -> new IllegalArgumentException("Support ticket not found with ID: " + ticketId));

        // RBAC: Verify user has access to this ticket
        String currentUserRole = getCurrentUserRole();
        UUID currentUserId = getCurrentUserId();
        
        if (!isSuperadmin()) {
            // Customer can only view their own tickets
            if (!isVendorRole(currentUserRole) && !ticket.getUserId().equals(currentUserId)) {
                throw new IllegalArgumentException("You are not authorized to view this ticket");
            }
            // Vendor can only view tickets for their service
            if (isVendorRole(currentUserRole)) {
                String vendorServiceSource = mapRoleToServiceSource(currentUserRole);
                if (!ticket.getExternalServiceSource().equalsIgnoreCase(vendorServiceSource)) {
                    throw new IllegalArgumentException("You are not authorized to view this ticket");
                }
            }
        }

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
        AccommodationBookingResponseDTO accommodationBookingInfo = null;
        apap.ti._5.accomodation_2306221352_be.restdto.external.rental.RentalBookingDTO rentalBookingInfo = null;
        apap.ti._5.accomodation_2306221352_be.restdto.external.TourPackageDTO tourPackageInfo = null;
        apap.ti._5.accomodation_2306221352_be.restdto.external.FlightBookingDTO flightBookingInfo = null;
        apap.ti._5.accomodation_2306221352_be.restdto.external.InsurancePolicyDTO insurancePolicyInfo = null;
        String bookingInfoMessage = null;

        if ("Accommodation".equalsIgnoreCase(ticket.getExternalServiceSource())) {
            try {
                accommodationBookingInfo = bookingService.getBookingByID(UUID.fromString(ticket.getExternalBookingId()));
                if (accommodationBookingInfo == null) {
                    bookingInfoMessage = "Accommodation booking data not found";
                }
            } catch (Exception e) {
                bookingInfoMessage = "Error fetching accommodation booking data: " + e.getMessage();
            }
        } else if ("Vehicle Rental".equalsIgnoreCase(ticket.getExternalServiceSource())) {
            try {
                rentalBookingInfo = externalApiService.getRentalBooking(ticket.getExternalBookingId());
                if (rentalBookingInfo == null) {
                    bookingInfoMessage = "Rental booking data not found";
                }
            } catch (Exception e) {
                bookingInfoMessage = "Error fetching rental booking data: " + e.getMessage();
            }
        } else if ("Package".equalsIgnoreCase(ticket.getExternalServiceSource())) {
            try {
                tourPackageInfo = externalApiService.getTourPackage(ticket.getExternalBookingId());
                if (tourPackageInfo == null) {
                    bookingInfoMessage = "Tour package data not found";
                }
            } catch (Exception e) {
                bookingInfoMessage = "Error fetching tour package data: " + e.getMessage();
            }
        } else if ("Flight".equalsIgnoreCase(ticket.getExternalServiceSource())) {
            try {
                flightBookingInfo = externalApiService.getFlightBooking(ticket.getExternalBookingId());
                if (flightBookingInfo == null) {
                    bookingInfoMessage = "Flight booking data not found";
                }
            } catch (Exception e) {
                bookingInfoMessage = "Error fetching flight booking data: " + e.getMessage();
            }
        } else if ("Insurance".equalsIgnoreCase(ticket.getExternalServiceSource())) {
            try {
                insurancePolicyInfo = externalApiService.getInsurancePolicy(ticket.getExternalBookingId());
                if (insurancePolicyInfo == null) {
                    bookingInfoMessage = "Insurance policy data not found";
                }
            } catch (Exception e) {
                bookingInfoMessage = "Error fetching insurance policy data: " + e.getMessage();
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
                .accommodationBookingInfo(accommodationBookingInfo)
                .rentalBookingInfo(rentalBookingInfo)
                .tourPackageInfo(tourPackageInfo)
                .flightBookingInfo(flightBookingInfo)
                .insurancePolicyInfo(insurancePolicyInfo)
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

        // RBAC: Only Superadmin or relevant vendor can update status
        String currentUserRole = getCurrentUserRole();
        if (!isSuperadmin() && isVendorRole(currentUserRole)) {
            String vendorServiceSource = mapRoleToServiceSource(currentUserRole);
            if (!ticket.getExternalServiceSource().equalsIgnoreCase(vendorServiceSource)) {
                throw new IllegalArgumentException("You are not authorized to update this ticket status");
            }
        } else if (!isSuperadmin() && !isVendorRole(currentUserRole)) {
            throw new IllegalArgumentException("Only admin or vendors can update ticket status");
        }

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

        // RBAC: Validate only ticket owner or superadmin can delete
        UUID currentUserId = getCurrentUserId();
        if (!isSuperadmin() && !ticket.getUserId().equals(currentUserId)) {
            throw new IllegalArgumentException("You are not authorized to delete this ticket");
        }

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

        // RBAC: Only Superadmin or relevant vendor can add progress
        String currentUserRole = getCurrentUserRole();
        if (!isSuperadmin() && isVendorRole(currentUserRole)) {
            String vendorServiceSource = mapRoleToServiceSource(currentUserRole);
            if (!ticket.getExternalServiceSource().equalsIgnoreCase(vendorServiceSource)) {
                throw new IllegalArgumentException("You are not authorized to add progress to this ticket");
            }
        } else if (!isSuperadmin() && !isVendorRole(currentUserRole)) {
            throw new IllegalArgumentException("Only admin or vendors can add progress");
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
        SupportTicket ticket = ticketRepository.findByTicketIdAndDeletedAtIsNull(ticketId)
                .orElseThrow(() -> new IllegalArgumentException("Support ticket not found with ID: " + ticketId));

        // Validate: cannot delete progress if ticket is closed
        if (ticket.getStatus() == 2) {
            throw new IllegalArgumentException("Cannot delete progress from a closed ticket");
        }

        // RBAC: User can only delete their own progress, or Superadmin can delete any
        UUID currentUserId = getCurrentUserId();
        SupportProgress progress;
        
        if (isSuperadmin()) {
            progress = progressRepository.findById(progressId)
                    .orElseThrow(() -> new IllegalArgumentException("Progress not found with ID: " + progressId));
        } else {
            progress = progressRepository.findByProgressIdAndUserIdAndDeletedAtIsNull(progressId, currentUserId)
                    .orElseThrow(() -> new IllegalArgumentException("Progress not found or you are not authorized to delete it"));
        }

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
            if (!bookingRepository.existsById(UUID.fromString(bookingId))) {
                throw new IllegalArgumentException("Accommodation booking not found with ID: " + bookingId);
            }
        } else if ("Vehicle Rental".equalsIgnoreCase(serviceSource)) {
            // Validate rental booking using ExternalApiService
            if (!externalApiService.checkRentalBookingExists(bookingId)) {
                throw new IllegalArgumentException("Vehicle rental booking not found with ID: " + bookingId);
            }
        } else if ("Package".equalsIgnoreCase(serviceSource)) {
            // Validate tour package using ExternalApiService
            if (!externalApiService.checkTourPackageExists(bookingId)) {
                throw new IllegalArgumentException("Tour package not found with ID: " + bookingId);
            }
        } else if ("Flight".equalsIgnoreCase(serviceSource)) {
            // Validate flight booking using ExternalApiService
            if (!externalApiService.checkFlightBookingExists(bookingId)) {
                throw new IllegalArgumentException("Flight booking not found with ID: " + bookingId);
            }
        } else if ("Insurance".equalsIgnoreCase(serviceSource)) {
            // Validate insurance policy using ExternalApiService
            if (!externalApiService.checkInsurancePolicyExists(bookingId)) {
                throw new IllegalArgumentException("Insurance policy not found with ID: " + bookingId);
            }
        }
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
