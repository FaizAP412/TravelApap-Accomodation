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
import apap.ti._5.accomodation_2306221352_be.restdto.external.TourPackageDTO;
import apap.ti._5.accomodation_2306221352_be.restdto.external.rental.RentalBookingDTO;
import apap.ti._5.accomodation_2306221352_be.restdto.external.FlightBookingDTO;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;

import java.time.LocalDateTime;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
@DisplayName("Support Ticket REST Service Tests")
class SupportTicketRestServiceTest {

    @Mock
    private SupportTicketRepository ticketRepository;

    @Mock
    private TicketMessageRepository messageRepository;

    @Mock
    private SupportProgressRepository progressRepository;

    @Mock
    private AccommodationBookingRepository bookingRepository;

    @Mock
    private AccommodationBookingRestService bookingService;

    @Mock
    private ExternalApiService externalApiService;

    @InjectMocks
    private SupportTicketRestServiceImpl ticketService;

    private SupportTicket ticket;
    private TicketMessage message;
    private SupportProgress progress;
    private CreateSupportTicketRequestDTO createRequest;
    private UpdateTicketStatusRequestDTO updateStatusRequest;
    private AddMessageRequestDTO addMessageRequest;
    private AddProgressRequestDTO addProgressRequest;
    private UUID ticketId;
    private UUID userId;
    private UUID bookingId;

    @BeforeEach
    void setUp() {
        ticketId = UUID.randomUUID();
        userId = UUID.randomUUID();
        bookingId = UUID.randomUUID();

        // Setup Ticket
        ticket = SupportTicket.builder()
                .ticketId(ticketId)
                .userId(userId)
                .userName("John Doe")
                .subject("Payment Issue")
                .description("Cannot complete payment")
                .status(0) // Open
                .externalServiceSource("Accommodation")
                .externalBookingId(bookingId.toString())
                .createdAt(LocalDateTime.now())
                .build();

        // Setup Message
        message = TicketMessage.builder()
                .messageId(UUID.randomUUID())
                .supportTicket(ticket)
                .senderId(userId)
                .senderName("John Doe")
                .senderRole("Customer")
                .messageBody("I need help with payment")
                .createdAt(LocalDateTime.now())
                .build();

        // Setup Progress
        progress = SupportProgress.builder()
                .progressId(UUID.randomUUID())
                .supportTicket(ticket)
                .text("Investigating issue")
                .role("Superadmin")
                .userId(UUID.randomUUID())
                .userName("Admin")
                .createdAt(LocalDateTime.now())
                .build();

        // Setup Create Request
        createRequest = new CreateSupportTicketRequestDTO();
        createRequest.setUserId(userId);
        createRequest.setUserName("John Doe");
        createRequest.setSubject("Payment Issue");
        createRequest.setDescription("Cannot complete payment");
        createRequest.setExternalServiceSource("Accommodation");
        createRequest.setExternalBookingId(bookingId.toString());

        // Setup Update Status Request
        updateStatusRequest = new UpdateTicketStatusRequestDTO();
        updateStatusRequest.setStatus(1); // In Progress

        // Setup Add Message Request
        addMessageRequest = new AddMessageRequestDTO();
        addMessageRequest.setSenderId(userId);
        addMessageRequest.setSenderName("John Doe");
        addMessageRequest.setSenderRole("Customer");
        addMessageRequest.setMessageBody("I need help");

        // Setup Add Progress Request
        addProgressRequest = new AddProgressRequestDTO();
        addProgressRequest.setUserId(UUID.randomUUID());
        addProgressRequest.setUserName("Admin");
        addProgressRequest.setRole("Superadmin");
        addProgressRequest.setText("Investigating");
    }

    @Test
    @DisplayName("Test Get All Tickets - Success")
    void testGetAllTicketsSuccess() {
        // Arrange
        List<SupportTicket> tickets = Arrays.asList(ticket);
        when(ticketRepository.findAllByOrderByCreatedAtDesc()).thenReturn(tickets);
        
        // Mock SecurityContext - getCurrentUserRole() extracts from authentication details Map
        Authentication mockAuth = mock(Authentication.class);
        SecurityContext mockSecurityContext = mock(SecurityContext.class);
        SecurityContextHolder.setContext(mockSecurityContext);
        when(mockSecurityContext.getAuthentication()).thenReturn(mockAuth);
        
        // Mock as Superadmin to see all tickets
        java.util.Map<String, Object> details = new java.util.HashMap<>();
        details.put("userId", userId.toString());
        details.put("role", "Superadmin");
        details.put("username", "Admin User");
        when(mockAuth.getDetails()).thenReturn(details);

        // Act
        List<SupportTicketResponseDTO> result = ticketService.getAllTickets(null, null, null, null);

        // Assert
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(ticketId, result.get(0).getTicketId());
        
        // Cleanup
        SecurityContextHolder.clearContext();
    }

    @Test
    @DisplayName("Test Get Ticket Detail - Success")
    void testGetTicketDetailSuccess() {
        // Arrange
        when(ticketRepository.findByTicketIdAndDeletedAtIsNull(ticketId))
                .thenReturn(Optional.of(ticket));
        when(messageRepository.findBySupportTicketTicketIdOrderByCreatedAtAsc(ticketId))
                .thenReturn(Arrays.asList(message));
        when(progressRepository.findBySupportTicketTicketIdAndDeletedAtIsNullOrderByCreatedAtAsc(ticketId))
                .thenReturn(Arrays.asList(progress));
        when(bookingService.getBookingByID(any(UUID.class))).thenReturn(null);
        
        // Mock SecurityContext for RBAC
        Authentication mockAuth = mock(Authentication.class);
        SecurityContext mockSecurityContext = mock(SecurityContext.class);
        SecurityContextHolder.setContext(mockSecurityContext);
        when(mockSecurityContext.getAuthentication()).thenReturn(mockAuth);
        
        java.util.Map<String, Object> details = new java.util.HashMap<>();
        details.put("userId", userId.toString());
        details.put("role", "Customer");
        details.put("username", "John Doe");
        when(mockAuth.getDetails()).thenReturn(details);

        // Act
        SupportTicketDetailResponseDTO result = ticketService.getTicketDetail(ticketId);

        // Assert
        assertNotNull(result);
        assertEquals(ticketId, result.getTicketId());
        assertEquals("Payment Issue", result.getSubject());
        assertEquals(1, result.getMessages().size());
        assertEquals(1, result.getProgressList().size());
        verify(ticketRepository).findByTicketIdAndDeletedAtIsNull(ticketId);
        
        // Cleanup
        SecurityContextHolder.clearContext();
    }

    @Test
    @DisplayName("Test Get Ticket Detail - Not Found")
    void testGetTicketDetailNotFound() {
        // Arrange
        when(ticketRepository.findByTicketIdAndDeletedAtIsNull(ticketId))
                .thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(IllegalArgumentException.class, () -> {
            ticketService.getTicketDetail(ticketId);
        });
        verify(ticketRepository).findByTicketIdAndDeletedAtIsNull(ticketId);
    }

    @Test
    @DisplayName("Test Create Ticket - Accommodation Success")
    void testCreateTicketAccommodationSuccess() {
        // Arrange
        when(bookingRepository.existsById(bookingId)).thenReturn(true);
        when(ticketRepository.save(any(SupportTicket.class))).thenReturn(ticket);

        // Act
        SupportTicketResponseDTO result = ticketService.createTicket(createRequest);

        // Assert
        assertNotNull(result);
        assertEquals(ticketId, result.getTicketId());
        assertEquals("Payment Issue", result.getSubject());
        verify(bookingRepository).existsById(bookingId);
        verify(ticketRepository).save(any(SupportTicket.class));
    }

    @Test
    @DisplayName("Test Create Ticket - Booking Not Found")
    void testCreateTicketBookingNotFound() {
        // Arrange
        when(bookingRepository.existsById(bookingId)).thenReturn(false);

        // Act & Assert
        assertThrows(IllegalArgumentException.class, () -> {
            ticketService.createTicket(createRequest);
        });
        verify(bookingRepository).existsById(bookingId);
        verify(ticketRepository, never()).save(any(SupportTicket.class));
    }

    @Test
    @DisplayName("Test Update Ticket Status - Success")
    void testUpdateTicketStatusSuccess() {
        // Arrange
        when(ticketRepository.findByTicketIdAndDeletedAtIsNull(ticketId))
                .thenReturn(Optional.of(ticket));
        ticket.setStatus(1); // Update status
        when(ticketRepository.save(any(SupportTicket.class))).thenReturn(ticket);
        
        // Mock SecurityContext - as Superadmin to allow status update
        Authentication mockAuth = mock(Authentication.class);
        SecurityContext mockSecurityContext = mock(SecurityContext.class);
        SecurityContextHolder.setContext(mockSecurityContext);
        when(mockSecurityContext.getAuthentication()).thenReturn(mockAuth);
        
        java.util.Map<String, Object> details = new java.util.HashMap<>();
        details.put("userId", UUID.randomUUID().toString());
        details.put("role", "Superadmin");
        details.put("username", "Admin User");
        when(mockAuth.getDetails()).thenReturn(details);

        // Act
        SupportTicketResponseDTO result = ticketService.updateTicketStatus(ticketId, updateStatusRequest);

        // Assert
        assertNotNull(result);
        assertEquals(ticketId, result.getTicketId());
        verify(ticketRepository).findByTicketIdAndDeletedAtIsNull(ticketId);
        verify(ticketRepository).save(any(SupportTicket.class));
        
        // Cleanup
        SecurityContextHolder.clearContext();
    }

    @Test
    @DisplayName("Test Delete Ticket - Success")
    void testDeleteTicketSuccess() {
        // Arrange
        ticket.setStatus(0); // Ensure status is Open
        when(ticketRepository.findByTicketIdAndDeletedAtIsNull(ticketId))
                .thenReturn(Optional.of(ticket));
        doNothing().when(ticketRepository).delete(ticket);
        
        // Mock SecurityContext - use same userId as ticket owner
        Authentication mockAuth = mock(Authentication.class);
        SecurityContext mockSecurityContext = mock(SecurityContext.class);
        SecurityContextHolder.setContext(mockSecurityContext);
        when(mockSecurityContext.getAuthentication()).thenReturn(mockAuth);
        
        java.util.Map<String, Object> details = new java.util.HashMap<>();
        details.put("userId", userId.toString()); // Same as ticket.getUserId()
        details.put("role", "Customer");
        details.put("username", "John Doe");
        when(mockAuth.getDetails()).thenReturn(details);

        // Act
        assertDoesNotThrow(() -> {
            ticketService.deleteTicket(ticketId, userId, "Customer");
        });

        // Assert
        verify(ticketRepository).findByTicketIdAndDeletedAtIsNull(ticketId);
        verify(ticketRepository).delete(ticket);
        
        // Cleanup
        SecurityContextHolder.clearContext();
    }

    @Test
    @DisplayName("Test Delete Ticket - Not Open Status")
    void testDeleteTicketNotOpenStatus() {
        // Arrange
        ticket.setStatus(1); // In Progress
        when(ticketRepository.findByTicketIdAndDeletedAtIsNull(ticketId))
                .thenReturn(Optional.of(ticket));

        // Act & Assert
        assertThrows(IllegalArgumentException.class, () -> {
            ticketService.deleteTicket(ticketId, userId, "Customer");
        });
        verify(ticketRepository).findByTicketIdAndDeletedAtIsNull(ticketId);
        verify(ticketRepository, never()).delete(any(SupportTicket.class));
    }

    @Test
    @DisplayName("Test Add Progress - Success")
    void testAddProgressSuccess() {
        // Arrange
        ticket.setStatus(0); // Open status
        when(ticketRepository.findByTicketIdAndDeletedAtIsNull(ticketId))
                .thenReturn(Optional.of(ticket));
        when(progressRepository.save(any(SupportProgress.class))).thenReturn(progress);
        when(ticketRepository.save(any(SupportTicket.class))).thenReturn(ticket);
        
        // Mock SecurityContext - as Superadmin to allow adding progress
        Authentication mockAuth = mock(Authentication.class);
        SecurityContext mockSecurityContext = mock(SecurityContext.class);
        SecurityContextHolder.setContext(mockSecurityContext);
        when(mockSecurityContext.getAuthentication()).thenReturn(mockAuth);
        
        java.util.Map<String, Object> details = new java.util.HashMap<>();
        details.put("userId", UUID.randomUUID().toString());
        details.put("role", "Superadmin");
        details.put("username", "Admin User");
        when(mockAuth.getDetails()).thenReturn(details);

        // Act
        SupportProgressResponseDTO result = ticketService.addProgress(ticketId, addProgressRequest);

        // Assert
        assertNotNull(result);
        // The result will use the mocked progress object which has "Investigating issue" as text
        assertEquals("Investigating issue", result.getText());
        verify(ticketRepository).findByTicketIdAndDeletedAtIsNull(ticketId);
        verify(progressRepository).save(any(SupportProgress.class));
        
        // Cleanup
        SecurityContextHolder.clearContext();
    }

    @Test
    @DisplayName("Test Add Progress - Ticket Closed")
    void testAddProgressTicketClosed() {
        // Arrange
        ticket.setStatus(2); // Closed
        when(ticketRepository.findByTicketIdAndDeletedAtIsNull(ticketId))
                .thenReturn(Optional.of(ticket));

        // Act & Assert
        assertThrows(IllegalArgumentException.class, () -> {
            ticketService.addProgress(ticketId, addProgressRequest);
        });
        verify(ticketRepository).findByTicketIdAndDeletedAtIsNull(ticketId);
        verify(progressRepository, never()).save(any(SupportProgress.class));
    }

    @Test
    @DisplayName("Test Add Message - Success")
    void testAddMessageSuccess() {
        // Arrange
        when(ticketRepository.findByTicketIdAndDeletedAtIsNull(ticketId))
                .thenReturn(Optional.of(ticket));
        when(messageRepository.save(any(TicketMessage.class))).thenReturn(message);

        // Act
        TicketMessageResponseDTO result = ticketService.addMessage(ticketId, addMessageRequest);

        // Assert
        assertNotNull(result);
        assertEquals("I need help with payment", result.getMessageBody());
        verify(ticketRepository).findByTicketIdAndDeletedAtIsNull(ticketId);
        verify(messageRepository).save(any(TicketMessage.class));
    }

    @Test
    @DisplayName("Test Get Messages - Success")
    void testGetMessagesSuccess() {
        // Arrange
        when(ticketRepository.findByTicketIdAndDeletedAtIsNull(ticketId))
                .thenReturn(Optional.of(ticket));
        when(messageRepository.findBySupportTicketTicketIdOrderByCreatedAtAsc(ticketId))
                .thenReturn(Arrays.asList(message));

        // Act
        List<TicketMessageResponseDTO> result = ticketService.getMessages(ticketId);

        // Assert
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("I need help with payment", result.get(0).getMessageBody());
        verify(messageRepository).findBySupportTicketTicketIdOrderByCreatedAtAsc(ticketId);
    }

    // ==================== ADDITIONAL TESTS FOR COVERAGE ====================

    private void setupSecurityContext(String role, UUID userId, String username) {
        Authentication mockAuth = mock(Authentication.class);
        SecurityContext mockSecurityContext = mock(SecurityContext.class);
        SecurityContextHolder.setContext(mockSecurityContext);
        when(mockSecurityContext.getAuthentication()).thenReturn(mockAuth);
        
        Map<String, Object> details = new HashMap<>();
        details.put("userId", userId != null ? userId.toString() : null);
        details.put("role", role);
        details.put("username", username);
        when(mockAuth.getDetails()).thenReturn(details);
    }

    private void clearSecurityContext() {
        SecurityContextHolder.clearContext();
    }

    // ==================== getAllTickets TESTS ====================

    @Test
    @DisplayName("Test Get All Tickets - Superadmin with Status Filter")
    void testGetAllTicketsSuperadminWithStatusFilter() {
        setupSecurityContext("Superadmin", UUID.randomUUID(), "Admin");
        when(ticketRepository.findByStatusOrderByCreatedAtDesc(0))
                .thenReturn(Arrays.asList(ticket));

        List<SupportTicketResponseDTO> result = ticketService.getAllTickets(null, 0, null, null);

        assertNotNull(result);
        assertEquals(1, result.size());
        verify(ticketRepository).findByStatusOrderByCreatedAtDesc(0);
        clearSecurityContext();
    }

    @Test
    @DisplayName("Test Get All Tickets - Superadmin with ServiceSource Filter")
    void testGetAllTicketsSuperadminWithServiceSourceFilter() {
        setupSecurityContext("Superadmin", UUID.randomUUID(), "Admin");
        when(ticketRepository.findByExternalServiceSourceOrderByCreatedAtDesc("Accommodation"))
                .thenReturn(Arrays.asList(ticket));

        List<SupportTicketResponseDTO> result = ticketService.getAllTickets(null, null, "Accommodation", null);

        assertNotNull(result);
        assertEquals(1, result.size());
        verify(ticketRepository).findByExternalServiceSourceOrderByCreatedAtDesc("Accommodation");
        clearSecurityContext();
    }

    @Test
    @DisplayName("Test Get All Tickets - Superadmin with Both Filters")
    void testGetAllTicketsSuperadminWithBothFilters() {
        setupSecurityContext("Superadmin", UUID.randomUUID(), "Admin");
        when(ticketRepository.findByStatusAndExternalServiceSourceOrderByCreatedAtDesc(0, "Accommodation"))
                .thenReturn(Arrays.asList(ticket));

        List<SupportTicketResponseDTO> result = ticketService.getAllTickets(null, 0, "Accommodation", null);

        assertNotNull(result);
        assertEquals(1, result.size());
        verify(ticketRepository).findByStatusAndExternalServiceSourceOrderByCreatedAtDesc(0, "Accommodation");
        clearSecurityContext();
    }

    @Test
    @DisplayName("Test Get All Tickets - Vendor Role Accomodation Owner")
    void testGetAllTicketsVendorAccommodationOwner() {
        setupSecurityContext("Accomodation Owner", UUID.randomUUID(), "Owner");
        when(ticketRepository.findByExternalServiceSourceOrderByCreatedAtDesc("Accommodation"))
                .thenReturn(Arrays.asList(ticket));

        List<SupportTicketResponseDTO> result = ticketService.getAllTickets(null, null, null, null);

        assertNotNull(result);
        verify(ticketRepository).findByExternalServiceSourceOrderByCreatedAtDesc("Accommodation");
        clearSecurityContext();
    }

    @Test
    @DisplayName("Test Get All Tickets - Vendor Role Flight Airline with Status")
    void testGetAllTicketsVendorFlightAirlineWithStatus() {
        setupSecurityContext("Flight Airline", UUID.randomUUID(), "Airline");
        when(ticketRepository.findByStatusAndExternalServiceSourceOrderByCreatedAtDesc(0, "Flight"))
                .thenReturn(Arrays.asList());

        List<SupportTicketResponseDTO> result = ticketService.getAllTickets(null, 0, null, null);

        assertNotNull(result);
        verify(ticketRepository).findByStatusAndExternalServiceSourceOrderByCreatedAtDesc(0, "Flight");
        clearSecurityContext();
    }

    @Test
    @DisplayName("Test Get All Tickets - Vendor Role Rental Vendor")
    void testGetAllTicketsVendorRentalVendor() {
        setupSecurityContext("Rental Vendor", UUID.randomUUID(), "Rental");
        when(ticketRepository.findByExternalServiceSourceOrderByCreatedAtDesc("Vehicle Rental"))
                .thenReturn(Arrays.asList());

        List<SupportTicketResponseDTO> result = ticketService.getAllTickets(null, null, null, null);

        assertNotNull(result);
        verify(ticketRepository).findByExternalServiceSourceOrderByCreatedAtDesc("Vehicle Rental");
        clearSecurityContext();
    }

    @Test
    @DisplayName("Test Get All Tickets - Vendor Role Insurance Provider")
    void testGetAllTicketsVendorInsuranceProvider() {
        setupSecurityContext("Insurance Provider", UUID.randomUUID(), "Insurance");
        when(ticketRepository.findByExternalServiceSourceOrderByCreatedAtDesc("Insurance"))
                .thenReturn(Arrays.asList());

        List<SupportTicketResponseDTO> result = ticketService.getAllTickets(null, null, null, null);

        assertNotNull(result);
        verify(ticketRepository).findByExternalServiceSourceOrderByCreatedAtDesc("Insurance");
        clearSecurityContext();
    }

    @Test
    @DisplayName("Test Get All Tickets - Vendor Role Tour Package Vendor")
    void testGetAllTicketsVendorTourPackageVendor() {
        setupSecurityContext("Tour Package Vendor", UUID.randomUUID(), "Tour");
        when(ticketRepository.findByExternalServiceSourceOrderByCreatedAtDesc("Package"))
                .thenReturn(Arrays.asList());

        List<SupportTicketResponseDTO> result = ticketService.getAllTickets(null, null, null, null);

        assertNotNull(result);
        verify(ticketRepository).findByExternalServiceSourceOrderByCreatedAtDesc("Package");
        clearSecurityContext();
    }

    @Test
    @DisplayName("Test Get All Tickets - Customer with Status Filter")
    void testGetAllTicketsCustomerWithStatusFilter() {
        setupSecurityContext("Customer", userId, "John");
        when(ticketRepository.findByUserIdAndStatusOrderByCreatedAtDesc(userId, 0))
                .thenReturn(Arrays.asList(ticket));

        List<SupportTicketResponseDTO> result = ticketService.getAllTickets(userId, 0, null, null);

        assertNotNull(result);
        verify(ticketRepository).findByUserIdAndStatusOrderByCreatedAtDesc(userId, 0);
        clearSecurityContext();
    }

    @Test
    @DisplayName("Test Get All Tickets - Customer with ServiceSource Filter")
    void testGetAllTicketsCustomerWithServiceSourceFilter() {
        setupSecurityContext("Customer", userId, "John");
        when(ticketRepository.findByUserIdAndExternalServiceSourceOrderByCreatedAtDesc(userId, "Accommodation"))
                .thenReturn(Arrays.asList(ticket));

        List<SupportTicketResponseDTO> result = ticketService.getAllTickets(userId, null, "Accommodation", null);

        assertNotNull(result);
        verify(ticketRepository).findByUserIdAndExternalServiceSourceOrderByCreatedAtDesc(userId, "Accommodation");
        clearSecurityContext();
    }

    @Test
    @DisplayName("Test Get All Tickets - Customer with Both Filters")
    void testGetAllTicketsCustomerWithBothFilters() {
        setupSecurityContext("Customer", userId, "John");
        when(ticketRepository.findWithFilters(userId, 0, "Accommodation"))
                .thenReturn(Arrays.asList(ticket));

        List<SupportTicketResponseDTO> result = ticketService.getAllTickets(userId, 0, "Accommodation", null);

        assertNotNull(result);
        verify(ticketRepository).findWithFilters(userId, 0, "Accommodation");
        clearSecurityContext();
    }

    @Test
    @DisplayName("Test Get All Tickets - Customer No Filters")
    void testGetAllTicketsCustomerNoFilters() {
        setupSecurityContext("Customer", userId, "John");
        when(ticketRepository.findByUserIdOrderByCreatedAtDesc(userId))
                .thenReturn(Arrays.asList(ticket));

        List<SupportTicketResponseDTO> result = ticketService.getAllTickets(userId, null, null, null);

        assertNotNull(result);
        verify(ticketRepository).findByUserIdOrderByCreatedAtDesc(userId);
        clearSecurityContext();
    }

    // ==================== getTicketDetail TESTS ====================

    @Test
    @DisplayName("Test Get Ticket Detail - Superadmin Access")
    void testGetTicketDetailSuperadminAccess() {
        setupSecurityContext("Superadmin", UUID.randomUUID(), "Admin");
        when(ticketRepository.findByTicketIdAndDeletedAtIsNull(ticketId))
                .thenReturn(Optional.of(ticket));
        when(messageRepository.findBySupportTicketTicketIdOrderByCreatedAtAsc(ticketId))
                .thenReturn(Arrays.asList(message));
        when(progressRepository.findBySupportTicketTicketIdAndDeletedAtIsNullOrderByCreatedAtAsc(ticketId))
                .thenReturn(Arrays.asList(progress));
        when(bookingService.getBookingByID(any(UUID.class))).thenReturn(null);

        SupportTicketDetailResponseDTO result = ticketService.getTicketDetail(ticketId);

        assertNotNull(result);
        assertEquals(ticketId, result.getTicketId());
        clearSecurityContext();
    }

    @Test
    @DisplayName("Test Get Ticket Detail - Vendor Authorized")
    void testGetTicketDetailVendorAuthorized() {
        setupSecurityContext("Accomodation Owner", UUID.randomUUID(), "Owner");
        when(ticketRepository.findByTicketIdAndDeletedAtIsNull(ticketId))
                .thenReturn(Optional.of(ticket));
        when(messageRepository.findBySupportTicketTicketIdOrderByCreatedAtAsc(ticketId))
                .thenReturn(Arrays.asList());
        when(progressRepository.findBySupportTicketTicketIdAndDeletedAtIsNullOrderByCreatedAtAsc(ticketId))
                .thenReturn(Arrays.asList());
        when(bookingService.getBookingByID(any(UUID.class))).thenReturn(null);

        SupportTicketDetailResponseDTO result = ticketService.getTicketDetail(ticketId);

        assertNotNull(result);
        clearSecurityContext();
    }

    @Test
    @DisplayName("Test Get Ticket Detail - Vendor Unauthorized")
    void testGetTicketDetailVendorUnauthorized() {
        setupSecurityContext("Flight Airline", UUID.randomUUID(), "Airline");
        when(ticketRepository.findByTicketIdAndDeletedAtIsNull(ticketId))
                .thenReturn(Optional.of(ticket)); // ticket is Accommodation

        assertThrows(IllegalArgumentException.class, () -> {
            ticketService.getTicketDetail(ticketId);
        });
        clearSecurityContext();
    }

    @Test
    @DisplayName("Test Get Ticket Detail - Customer Unauthorized")
    void testGetTicketDetailCustomerUnauthorized() {
        UUID differentUserId = UUID.randomUUID();
        setupSecurityContext("Customer", differentUserId, "Other User");
        when(ticketRepository.findByTicketIdAndDeletedAtIsNull(ticketId))
                .thenReturn(Optional.of(ticket));

        assertThrows(IllegalArgumentException.class, () -> {
            ticketService.getTicketDetail(ticketId);
        });
        clearSecurityContext();
    }

    @Test
    @DisplayName("Test Get Ticket Detail - Vehicle Rental Service Source")
    void testGetTicketDetailVehicleRentalService() {
        ticket.setExternalServiceSource("Vehicle Rental");
        ticket.setExternalBookingId("rental-123");
        
        setupSecurityContext("Superadmin", UUID.randomUUID(), "Admin");
        when(ticketRepository.findByTicketIdAndDeletedAtIsNull(ticketId))
                .thenReturn(Optional.of(ticket));
        when(messageRepository.findBySupportTicketTicketIdOrderByCreatedAtAsc(ticketId))
                .thenReturn(Arrays.asList());
        when(progressRepository.findBySupportTicketTicketIdAndDeletedAtIsNullOrderByCreatedAtAsc(ticketId))
                .thenReturn(Arrays.asList());
        when(externalApiService.getRentalBooking("rental-123")).thenReturn(null);

        SupportTicketDetailResponseDTO result = ticketService.getTicketDetail(ticketId);

        assertNotNull(result);
        assertEquals("Rental booking data not found", result.getBookingInfoMessage());
        clearSecurityContext();
    }

    @Test
    @DisplayName("Test Get Ticket Detail - Package Service Source")
    void testGetTicketDetailPackageService() {
        ticket.setExternalServiceSource("Package");
        ticket.setExternalBookingId("tour-123");
        
        setupSecurityContext("Superadmin", UUID.randomUUID(), "Admin");
        when(ticketRepository.findByTicketIdAndDeletedAtIsNull(ticketId))
                .thenReturn(Optional.of(ticket));
        when(messageRepository.findBySupportTicketTicketIdOrderByCreatedAtAsc(ticketId))
                .thenReturn(Arrays.asList());
        when(progressRepository.findBySupportTicketTicketIdAndDeletedAtIsNullOrderByCreatedAtAsc(ticketId))
                .thenReturn(Arrays.asList());
        when(externalApiService.getTourPackage("tour-123")).thenReturn(null);

        SupportTicketDetailResponseDTO result = ticketService.getTicketDetail(ticketId);

        assertNotNull(result);
        assertEquals("Tour package data not found", result.getBookingInfoMessage());
        clearSecurityContext();
    }

    @Test
    @DisplayName("Test Get Ticket Detail - Flight Service Source")
    void testGetTicketDetailFlightService() {
        ticket.setExternalServiceSource("Flight");
        ticket.setExternalBookingId("flight-123");
        
        setupSecurityContext("Superadmin", UUID.randomUUID(), "Admin");
        when(ticketRepository.findByTicketIdAndDeletedAtIsNull(ticketId))
                .thenReturn(Optional.of(ticket));
        when(messageRepository.findBySupportTicketTicketIdOrderByCreatedAtAsc(ticketId))
                .thenReturn(Arrays.asList());
        when(progressRepository.findBySupportTicketTicketIdAndDeletedAtIsNullOrderByCreatedAtAsc(ticketId))
                .thenReturn(Arrays.asList());
        when(externalApiService.getFlightBooking("flight-123")).thenReturn(null);

        SupportTicketDetailResponseDTO result = ticketService.getTicketDetail(ticketId);

        assertNotNull(result);
        assertEquals("Flight booking data not found", result.getBookingInfoMessage());
        clearSecurityContext();
    }

    @Test
    @DisplayName("Test Get Ticket Detail - Unknown Service Source")
    void testGetTicketDetailUnknownServiceSource() {
        ticket.setExternalServiceSource("Unknown");
        
        setupSecurityContext("Superadmin", UUID.randomUUID(), "Admin");
        when(ticketRepository.findByTicketIdAndDeletedAtIsNull(ticketId))
                .thenReturn(Optional.of(ticket));
        when(messageRepository.findBySupportTicketTicketIdOrderByCreatedAtAsc(ticketId))
                .thenReturn(Arrays.asList());
        when(progressRepository.findBySupportTicketTicketIdAndDeletedAtIsNullOrderByCreatedAtAsc(ticketId))
                .thenReturn(Arrays.asList());

        SupportTicketDetailResponseDTO result = ticketService.getTicketDetail(ticketId);

        assertNotNull(result);
        assertEquals("Booking info not available for this service source", result.getBookingInfoMessage());
        clearSecurityContext();
    }

    @Test
    @DisplayName("Test Get Ticket Detail - Accommodation Booking Exception")
    void testGetTicketDetailAccommodationBookingException() {
        setupSecurityContext("Superadmin", UUID.randomUUID(), "Admin");
        when(ticketRepository.findByTicketIdAndDeletedAtIsNull(ticketId))
                .thenReturn(Optional.of(ticket));
        when(messageRepository.findBySupportTicketTicketIdOrderByCreatedAtAsc(ticketId))
                .thenReturn(Arrays.asList());
        when(progressRepository.findBySupportTicketTicketIdAndDeletedAtIsNullOrderByCreatedAtAsc(ticketId))
                .thenReturn(Arrays.asList());
        when(bookingService.getBookingByID(any(UUID.class)))
                .thenThrow(new RuntimeException("Service unavailable"));

        SupportTicketDetailResponseDTO result = ticketService.getTicketDetail(ticketId);

        assertNotNull(result);
        assertTrue(result.getBookingInfoMessage().contains("Error fetching accommodation booking data"));
        clearSecurityContext();
    }

    @Test
    @DisplayName("Test Get Ticket Detail - Vehicle Rental Exception")
    void testGetTicketDetailVehicleRentalException() {
        ticket.setExternalServiceSource("Vehicle Rental");
        ticket.setExternalBookingId("rental-123");
        
        setupSecurityContext("Superadmin", UUID.randomUUID(), "Admin");
        when(ticketRepository.findByTicketIdAndDeletedAtIsNull(ticketId))
                .thenReturn(Optional.of(ticket));
        when(messageRepository.findBySupportTicketTicketIdOrderByCreatedAtAsc(ticketId))
                .thenReturn(Arrays.asList());
        when(progressRepository.findBySupportTicketTicketIdAndDeletedAtIsNullOrderByCreatedAtAsc(ticketId))
                .thenReturn(Arrays.asList());
        when(externalApiService.getRentalBooking("rental-123"))
                .thenThrow(new RuntimeException("Service unavailable"));

        SupportTicketDetailResponseDTO result = ticketService.getTicketDetail(ticketId);

        assertNotNull(result);
        assertTrue(result.getBookingInfoMessage().contains("Error fetching rental booking data"));
        clearSecurityContext();
    }

    @Test
    @DisplayName("Test Get Ticket Detail - Tour Package Exception")
    void testGetTicketDetailTourPackageException() {
        ticket.setExternalServiceSource("Package");
        ticket.setExternalBookingId("tour-123");
        
        setupSecurityContext("Superadmin", UUID.randomUUID(), "Admin");
        when(ticketRepository.findByTicketIdAndDeletedAtIsNull(ticketId))
                .thenReturn(Optional.of(ticket));
        when(messageRepository.findBySupportTicketTicketIdOrderByCreatedAtAsc(ticketId))
                .thenReturn(Arrays.asList());
        when(progressRepository.findBySupportTicketTicketIdAndDeletedAtIsNullOrderByCreatedAtAsc(ticketId))
                .thenReturn(Arrays.asList());
        when(externalApiService.getTourPackage("tour-123"))
                .thenThrow(new RuntimeException("Service unavailable"));

        SupportTicketDetailResponseDTO result = ticketService.getTicketDetail(ticketId);

        assertNotNull(result);
        assertTrue(result.getBookingInfoMessage().contains("Error fetching tour package data"));
        clearSecurityContext();
    }

    @Test
    @DisplayName("Test Get Ticket Detail - Flight Booking Exception")
    void testGetTicketDetailFlightBookingException() {
        ticket.setExternalServiceSource("Flight");
        ticket.setExternalBookingId("flight-123");
        
        setupSecurityContext("Superadmin", UUID.randomUUID(), "Admin");
        when(ticketRepository.findByTicketIdAndDeletedAtIsNull(ticketId))
                .thenReturn(Optional.of(ticket));
        when(messageRepository.findBySupportTicketTicketIdOrderByCreatedAtAsc(ticketId))
                .thenReturn(Arrays.asList());
        when(progressRepository.findBySupportTicketTicketIdAndDeletedAtIsNullOrderByCreatedAtAsc(ticketId))
                .thenReturn(Arrays.asList());
        when(externalApiService.getFlightBooking("flight-123"))
                .thenThrow(new RuntimeException("Service unavailable"));

        SupportTicketDetailResponseDTO result = ticketService.getTicketDetail(ticketId);

        assertNotNull(result);
        assertTrue(result.getBookingInfoMessage().contains("Error fetching flight booking data"));
        clearSecurityContext();
    }

    // ==================== createTicket TESTS ====================

    @Test
    @DisplayName("Test Create Ticket - Vehicle Rental Success")
    void testCreateTicketVehicleRentalSuccess() {
        createRequest.setExternalServiceSource("Vehicle Rental");
        createRequest.setExternalBookingId("rental-123");
        
        when(externalApiService.checkRentalBookingExists("rental-123")).thenReturn(true);
        when(ticketRepository.save(any(SupportTicket.class))).thenReturn(ticket);

        SupportTicketResponseDTO result = ticketService.createTicket(createRequest);

        assertNotNull(result);
        verify(externalApiService).checkRentalBookingExists("rental-123");
    }

    @Test
    @DisplayName("Test Create Ticket - Vehicle Rental Not Found")
    void testCreateTicketVehicleRentalNotFound() {
        createRequest.setExternalServiceSource("Vehicle Rental");
        createRequest.setExternalBookingId("rental-123");
        
        when(externalApiService.checkRentalBookingExists("rental-123")).thenReturn(false);

        assertThrows(IllegalArgumentException.class, () -> {
            ticketService.createTicket(createRequest);
        });
    }

    @Test
    @DisplayName("Test Create Ticket - Package Success")
    void testCreateTicketPackageSuccess() {
        createRequest.setExternalServiceSource("Package");
        createRequest.setExternalBookingId("tour-123");
        
        when(externalApiService.checkTourPackageExists("tour-123")).thenReturn(true);
        when(ticketRepository.save(any(SupportTicket.class))).thenReturn(ticket);

        SupportTicketResponseDTO result = ticketService.createTicket(createRequest);

        assertNotNull(result);
        verify(externalApiService).checkTourPackageExists("tour-123");
    }

    @Test
    @DisplayName("Test Create Ticket - Package Not Found")
    void testCreateTicketPackageNotFound() {
        createRequest.setExternalServiceSource("Package");
        createRequest.setExternalBookingId("tour-123");
        
        when(externalApiService.checkTourPackageExists("tour-123")).thenReturn(false);

        assertThrows(IllegalArgumentException.class, () -> {
            ticketService.createTicket(createRequest);
        });
    }

    @Test
    @DisplayName("Test Create Ticket - Flight Success")
    void testCreateTicketFlightSuccess() {
        createRequest.setExternalServiceSource("Flight");
        createRequest.setExternalBookingId("flight-123");
        
        when(externalApiService.checkFlightBookingExists("flight-123")).thenReturn(true);
        when(ticketRepository.save(any(SupportTicket.class))).thenReturn(ticket);

        SupportTicketResponseDTO result = ticketService.createTicket(createRequest);

        assertNotNull(result);
        verify(externalApiService).checkFlightBookingExists("flight-123");
    }

    @Test
    @DisplayName("Test Create Ticket - Flight Not Found")
    void testCreateTicketFlightNotFound() {
        createRequest.setExternalServiceSource("Flight");
        createRequest.setExternalBookingId("flight-123");
        
        when(externalApiService.checkFlightBookingExists("flight-123")).thenReturn(false);

        assertThrows(IllegalArgumentException.class, () -> {
            ticketService.createTicket(createRequest);
        });
    }

    // ==================== updateTicketStatus TESTS ====================

    @Test
    @DisplayName("Test Update Ticket Status - Vendor Authorized")
    void testUpdateTicketStatusVendorAuthorized() {
        setupSecurityContext("Accomodation Owner", UUID.randomUUID(), "Owner");
        when(ticketRepository.findByTicketIdAndDeletedAtIsNull(ticketId))
                .thenReturn(Optional.of(ticket));
        when(ticketRepository.save(any(SupportTicket.class))).thenReturn(ticket);

        SupportTicketResponseDTO result = ticketService.updateTicketStatus(ticketId, updateStatusRequest);

        assertNotNull(result);
        clearSecurityContext();
    }

    @Test
    @DisplayName("Test Update Ticket Status - Vendor Unauthorized")
    void testUpdateTicketStatusVendorUnauthorized() {
        setupSecurityContext("Flight Airline", UUID.randomUUID(), "Airline");
        when(ticketRepository.findByTicketIdAndDeletedAtIsNull(ticketId))
                .thenReturn(Optional.of(ticket)); // ticket is Accommodation

        assertThrows(IllegalArgumentException.class, () -> {
            ticketService.updateTicketStatus(ticketId, updateStatusRequest);
        });
        clearSecurityContext();
    }

    @Test
    @DisplayName("Test Update Ticket Status - Customer Not Allowed")
    void testUpdateTicketStatusCustomerNotAllowed() {
        setupSecurityContext("Customer", userId, "John");
        when(ticketRepository.findByTicketIdAndDeletedAtIsNull(ticketId))
                .thenReturn(Optional.of(ticket));

        assertThrows(IllegalArgumentException.class, () -> {
            ticketService.updateTicketStatus(ticketId, updateStatusRequest);
        });
        clearSecurityContext();
    }

    @Test
    @DisplayName("Test Update Ticket Status - Not Found")
    void testUpdateTicketStatusNotFound() {
        when(ticketRepository.findByTicketIdAndDeletedAtIsNull(ticketId))
                .thenReturn(Optional.empty());

        assertThrows(IllegalArgumentException.class, () -> {
            ticketService.updateTicketStatus(ticketId, updateStatusRequest);
        });
    }

    // ==================== deleteTicket TESTS ====================

    @Test
    @DisplayName("Test Delete Ticket - Superadmin Success")
    void testDeleteTicketSuperadminSuccess() {
        ticket.setStatus(0);
        setupSecurityContext("Superadmin", UUID.randomUUID(), "Admin");
        when(ticketRepository.findByTicketIdAndDeletedAtIsNull(ticketId))
                .thenReturn(Optional.of(ticket));
        doNothing().when(ticketRepository).delete(ticket);

        assertDoesNotThrow(() -> {
            ticketService.deleteTicket(ticketId, userId, "Superadmin");
        });

        verify(ticketRepository).delete(ticket);
        clearSecurityContext();
    }

    @Test
    @DisplayName("Test Delete Ticket - Customer Unauthorized")
    void testDeleteTicketCustomerUnauthorized() {
        ticket.setStatus(0);
        UUID differentUserId = UUID.randomUUID();
        setupSecurityContext("Customer", differentUserId, "Other User");
        when(ticketRepository.findByTicketIdAndDeletedAtIsNull(ticketId))
                .thenReturn(Optional.of(ticket));

        assertThrows(IllegalArgumentException.class, () -> {
            ticketService.deleteTicket(ticketId, userId, "Customer");
        });
        clearSecurityContext();
    }

    @Test
    @DisplayName("Test Delete Ticket - Not Found")
    void testDeleteTicketNotFound() {
        when(ticketRepository.findByTicketIdAndDeletedAtIsNull(ticketId))
                .thenReturn(Optional.empty());

        assertThrows(IllegalArgumentException.class, () -> {
            ticketService.deleteTicket(ticketId, userId, "Customer");
        });
    }

    // ==================== addProgress TESTS ====================

    @Test
    @DisplayName("Test Add Progress - Vendor Authorized")
    void testAddProgressVendorAuthorized() {
        ticket.setStatus(0);
        setupSecurityContext("Accomodation Owner", UUID.randomUUID(), "Owner");
        when(ticketRepository.findByTicketIdAndDeletedAtIsNull(ticketId))
                .thenReturn(Optional.of(ticket));
        when(progressRepository.save(any(SupportProgress.class))).thenReturn(progress);
        when(ticketRepository.save(any(SupportTicket.class))).thenReturn(ticket);

        SupportProgressResponseDTO result = ticketService.addProgress(ticketId, addProgressRequest);

        assertNotNull(result);
        clearSecurityContext();
    }

    @Test
    @DisplayName("Test Add Progress - Vendor Unauthorized")
    void testAddProgressVendorUnauthorized() {
        ticket.setStatus(0);
        setupSecurityContext("Flight Airline", UUID.randomUUID(), "Airline");
        when(ticketRepository.findByTicketIdAndDeletedAtIsNull(ticketId))
                .thenReturn(Optional.of(ticket));

        assertThrows(IllegalArgumentException.class, () -> {
            ticketService.addProgress(ticketId, addProgressRequest);
        });
        clearSecurityContext();
    }

    @Test
    @DisplayName("Test Add Progress - Customer Not Allowed")
    void testAddProgressCustomerNotAllowed() {
        ticket.setStatus(0);
        setupSecurityContext("Customer", userId, "John");
        when(ticketRepository.findByTicketIdAndDeletedAtIsNull(ticketId))
                .thenReturn(Optional.of(ticket));

        assertThrows(IllegalArgumentException.class, () -> {
            ticketService.addProgress(ticketId, addProgressRequest);
        });
        clearSecurityContext();
    }

    @Test
    @DisplayName("Test Add Progress - Not Found")
    void testAddProgressNotFound() {
        when(ticketRepository.findByTicketIdAndDeletedAtIsNull(ticketId))
                .thenReturn(Optional.empty());

        assertThrows(IllegalArgumentException.class, () -> {
            ticketService.addProgress(ticketId, addProgressRequest);
        });
    }

    @Test
    @DisplayName("Test Add Progress - Ticket In Progress No Status Change")
    void testAddProgressTicketInProgressNoStatusChange() {
        ticket.setStatus(1); // Already In Progress
        setupSecurityContext("Superadmin", UUID.randomUUID(), "Admin");
        when(ticketRepository.findByTicketIdAndDeletedAtIsNull(ticketId))
                .thenReturn(Optional.of(ticket));
        when(progressRepository.save(any(SupportProgress.class))).thenReturn(progress);

        SupportProgressResponseDTO result = ticketService.addProgress(ticketId, addProgressRequest);

        assertNotNull(result);
        verify(ticketRepository, never()).save(any(SupportTicket.class));
        clearSecurityContext();
    }

    // ==================== deleteProgress TESTS ====================

    @Test
    @DisplayName("Test Delete Progress - Superadmin Success")
    void testDeleteProgressSuperadminSuccess() {
        ticket.setStatus(0);
        UUID progressId = progress.getProgressId();
        setupSecurityContext("Superadmin", UUID.randomUUID(), "Admin");
        when(ticketRepository.findByTicketIdAndDeletedAtIsNull(ticketId))
                .thenReturn(Optional.of(ticket));
        when(progressRepository.findById(progressId)).thenReturn(Optional.of(progress));
        doNothing().when(progressRepository).delete(progress);

        assertDoesNotThrow(() -> {
            ticketService.deleteProgress(ticketId, progressId, userId);
        });

        verify(progressRepository).delete(progress);
        clearSecurityContext();
    }

    @Test
    @DisplayName("Test Delete Progress - User Own Progress")
    void testDeleteProgressUserOwnProgress() {
        ticket.setStatus(0);
        UUID progressId = progress.getProgressId();
        UUID progressOwnerId = progress.getUserId();
        setupSecurityContext("Customer", progressOwnerId, "User");
        when(ticketRepository.findByTicketIdAndDeletedAtIsNull(ticketId))
                .thenReturn(Optional.of(ticket));
        when(progressRepository.findByProgressIdAndUserIdAndDeletedAtIsNull(progressId, progressOwnerId))
                .thenReturn(Optional.of(progress));
        doNothing().when(progressRepository).delete(progress);

        assertDoesNotThrow(() -> {
            ticketService.deleteProgress(ticketId, progressId, progressOwnerId);
        });
        clearSecurityContext();
    }

    @Test
    @DisplayName("Test Delete Progress - Ticket Closed")
    void testDeleteProgressTicketClosed() {
        ticket.setStatus(2); // Closed
        UUID progressId = progress.getProgressId();
        when(ticketRepository.findByTicketIdAndDeletedAtIsNull(ticketId))
                .thenReturn(Optional.of(ticket));

        assertThrows(IllegalArgumentException.class, () -> {
            ticketService.deleteProgress(ticketId, progressId, userId);
        });
    }

    @Test
    @DisplayName("Test Delete Progress - Progress Not Found")
    void testDeleteProgressNotFoundSuperadmin() {
        ticket.setStatus(0);
        UUID progressId = UUID.randomUUID();
        setupSecurityContext("Superadmin", UUID.randomUUID(), "Admin");
        when(ticketRepository.findByTicketIdAndDeletedAtIsNull(ticketId))
                .thenReturn(Optional.of(ticket));
        when(progressRepository.findById(progressId)).thenReturn(Optional.empty());

        assertThrows(IllegalArgumentException.class, () -> {
            ticketService.deleteProgress(ticketId, progressId, userId);
        });
        clearSecurityContext();
    }

    @Test
    @DisplayName("Test Delete Progress - User Not Authorized")
    void testDeleteProgressUserNotAuthorized() {
        ticket.setStatus(0);
        UUID progressId = progress.getProgressId();
        UUID differentUserId = UUID.randomUUID();
        setupSecurityContext("Customer", differentUserId, "Other User");
        when(ticketRepository.findByTicketIdAndDeletedAtIsNull(ticketId))
                .thenReturn(Optional.of(ticket));
        when(progressRepository.findByProgressIdAndUserIdAndDeletedAtIsNull(progressId, differentUserId))
                .thenReturn(Optional.empty());

        assertThrows(IllegalArgumentException.class, () -> {
            ticketService.deleteProgress(ticketId, progressId, differentUserId);
        });
        clearSecurityContext();
    }

    @Test
    @DisplayName("Test Delete Progress - Ticket Not Found")
    void testDeleteProgressTicketNotFound() {
        UUID progressId = UUID.randomUUID();
        when(ticketRepository.findByTicketIdAndDeletedAtIsNull(ticketId))
                .thenReturn(Optional.empty());

        assertThrows(IllegalArgumentException.class, () -> {
            ticketService.deleteProgress(ticketId, progressId, userId);
        });
    }

    // ==================== addMessage TESTS ====================

    @Test
    @DisplayName("Test Add Message - Ticket Not Found")
    void testAddMessageTicketNotFound() {
        when(ticketRepository.findByTicketIdAndDeletedAtIsNull(ticketId))
                .thenReturn(Optional.empty());

        assertThrows(IllegalArgumentException.class, () -> {
            ticketService.addMessage(ticketId, addMessageRequest);
        });
    }

    // ==================== getMessages TESTS ====================

    @Test
    @DisplayName("Test Get Messages - Ticket Not Found")
    void testGetMessagesTicketNotFound() {
        when(ticketRepository.findByTicketIdAndDeletedAtIsNull(ticketId))
                .thenReturn(Optional.empty());

        assertThrows(IllegalArgumentException.class, () -> {
            ticketService.getMessages(ticketId);
        });
    }

    // ==================== getStatusLabel TESTS ====================

    @Test
    @DisplayName("Test Status Label - Open")
    void testStatusLabelOpen() {
        ticket.setStatus(0);
        setupSecurityContext("Superadmin", UUID.randomUUID(), "Admin");
        when(ticketRepository.findAllByOrderByCreatedAtDesc()).thenReturn(Arrays.asList(ticket));

        List<SupportTicketResponseDTO> result = ticketService.getAllTickets(null, null, null, null);

        assertEquals("Open", result.get(0).getStatusLabel());
        clearSecurityContext();
    }

    @Test
    @DisplayName("Test Status Label - In Progress")
    void testStatusLabelInProgress() {
        ticket.setStatus(1);
        setupSecurityContext("Superadmin", UUID.randomUUID(), "Admin");
        when(ticketRepository.findAllByOrderByCreatedAtDesc()).thenReturn(Arrays.asList(ticket));

        List<SupportTicketResponseDTO> result = ticketService.getAllTickets(null, null, null, null);

        assertEquals("In Progress", result.get(0).getStatusLabel());
        clearSecurityContext();
    }

    @Test
    @DisplayName("Test Status Label - Closed")
    void testStatusLabelClosed() {
        ticket.setStatus(2);
        setupSecurityContext("Superadmin", UUID.randomUUID(), "Admin");
        when(ticketRepository.findAllByOrderByCreatedAtDesc()).thenReturn(Arrays.asList(ticket));

        List<SupportTicketResponseDTO> result = ticketService.getAllTickets(null, null, null, null);

        assertEquals("Closed", result.get(0).getStatusLabel());
        clearSecurityContext();
    }

    @Test
    @DisplayName("Test Status Label - Unknown")
    void testStatusLabelUnknown() {
        ticket.setStatus(99); // Unknown status
        setupSecurityContext("Superadmin", UUID.randomUUID(), "Admin");
        when(ticketRepository.findAllByOrderByCreatedAtDesc()).thenReturn(Arrays.asList(ticket));

        List<SupportTicketResponseDTO> result = ticketService.getAllTickets(null, null, null, null);

        assertEquals("Unknown", result.get(0).getStatusLabel());
        clearSecurityContext();
    }

    // ==================== mapRoleToServiceSource TESTS ====================

    @Test
    @DisplayName("Test Vendor with custom service source filter")
    void testVendorWithCustomServiceSourceFilter() {
        setupSecurityContext("Accomodation Owner", UUID.randomUUID(), "Owner");
        when(ticketRepository.findByStatusAndExternalServiceSourceOrderByCreatedAtDesc(0, "Accommodation"))
                .thenReturn(Arrays.asList(ticket));

        // Vendor passing custom service source should use mapped source
        List<SupportTicketResponseDTO> result = ticketService.getAllTickets(null, 0, "Accommodation", null);

        assertNotNull(result);
        verify(ticketRepository).findByStatusAndExternalServiceSourceOrderByCreatedAtDesc(0, "Accommodation");
        clearSecurityContext();
    }

    // ==================== Null Authentication Tests ====================

    @Test
    @DisplayName("Test Get All Tickets - Null Authentication")
    void testGetAllTicketsNullAuthentication() {
        SecurityContext mockSecurityContext = mock(SecurityContext.class);
        SecurityContextHolder.setContext(mockSecurityContext);
        when(mockSecurityContext.getAuthentication()).thenReturn(null);

        when(ticketRepository.findByUserIdOrderByCreatedAtDesc(null))
                .thenReturn(Arrays.asList());

        List<SupportTicketResponseDTO> result = ticketService.getAllTickets(null, null, null, null);

        assertNotNull(result);
        clearSecurityContext();
    }

    @Test
    @DisplayName("Test Get All Tickets - Authentication Details Not Map")
    void testGetAllTicketsAuthDetailsNotMap() {
        Authentication mockAuth = mock(Authentication.class);
        SecurityContext mockSecurityContext = mock(SecurityContext.class);
        SecurityContextHolder.setContext(mockSecurityContext);
        when(mockSecurityContext.getAuthentication()).thenReturn(mockAuth);
        when(mockAuth.getDetails()).thenReturn("Not a Map"); // Return String instead of Map

        when(ticketRepository.findByUserIdOrderByCreatedAtDesc(null))
                .thenReturn(Arrays.asList());

        List<SupportTicketResponseDTO> result = ticketService.getAllTickets(null, null, null, null);

        assertNotNull(result);
        clearSecurityContext();
    }
}
