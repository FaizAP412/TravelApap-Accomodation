package apap.ti._5.accomodation_2306221352_be.restcontroller;

import apap.ti._5.accomodation_2306221352_be.restdto.request.supportticket.AddMessageRequestDTO;
import apap.ti._5.accomodation_2306221352_be.restdto.request.supportticket.AddProgressRequestDTO;
import apap.ti._5.accomodation_2306221352_be.restdto.request.supportticket.CreateSupportTicketRequestDTO;
import apap.ti._5.accomodation_2306221352_be.restdto.request.supportticket.UpdateTicketStatusRequestDTO;
import apap.ti._5.accomodation_2306221352_be.restdto.response.supportticket.SupportProgressResponseDTO;
import apap.ti._5.accomodation_2306221352_be.restdto.response.supportticket.SupportTicketDetailResponseDTO;
import apap.ti._5.accomodation_2306221352_be.restdto.response.supportticket.SupportTicketResponseDTO;
import apap.ti._5.accomodation_2306221352_be.restdto.response.supportticket.TicketMessageResponseDTO;
import apap.ti._5.accomodation_2306221352_be.restservice.SupportTicketRestService;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc(addFilters = false)
@ActiveProfiles("test")
@DisplayName("Support Ticket REST Controller Tests")
class SupportTicketRestControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private SupportTicketRestService ticketService;
    private CreateSupportTicketRequestDTO createRequest;
    private UpdateTicketStatusRequestDTO updateStatusRequest;
    private AddMessageRequestDTO addMessageRequest;
    private AddProgressRequestDTO addProgressRequest;
    private SupportTicketResponseDTO ticketResponse;
    private SupportTicketDetailResponseDTO ticketDetailResponse;
    private TicketMessageResponseDTO messageResponse;
    private SupportProgressResponseDTO progressResponse;
    private UUID ticketId;
    private UUID userId;

    @BeforeEach
    void setUp() {
        ticketId = UUID.randomUUID();
        userId = UUID.randomUUID();

        // Initialize Create Request
        createRequest = new CreateSupportTicketRequestDTO();
        createRequest.setUserId(userId);
        createRequest.setUserName("John Doe");
        createRequest.setSubject("Payment Issue");
        createRequest.setDescription("Cannot complete payment");
        createRequest.setExternalServiceSource("Accommodation");
        createRequest.setExternalBookingId(UUID.randomUUID().toString());

        // Initialize Update Status Request
        updateStatusRequest = new UpdateTicketStatusRequestDTO();
        updateStatusRequest.setStatus(1);

        // Initialize Add Message Request
        addMessageRequest = new AddMessageRequestDTO();
        addMessageRequest.setSenderId(userId);
        addMessageRequest.setSenderName("John Doe");
        addMessageRequest.setSenderRole("Customer");
        addMessageRequest.setMessageBody("I need help");

        // Initialize Add Progress Request
        addProgressRequest = new AddProgressRequestDTO();
        addProgressRequest.setUserId(UUID.randomUUID());
        addProgressRequest.setUserName("Admin");
        addProgressRequest.setRole("Superadmin");
        addProgressRequest.setText("Investigating");

        // Initialize Responses
        ticketResponse = SupportTicketResponseDTO.builder()
                .ticketId(ticketId)
                .userId(userId)
                .userName("John Doe")
                .subject("Payment Issue")
                .description("Cannot complete payment")
                .status(0)
                .statusLabel("Open")
                .externalServiceSource("Accommodation")
                .externalBookingId(UUID.randomUUID().toString())
                .createdAt(LocalDateTime.now())
                .build();

        ticketDetailResponse = SupportTicketDetailResponseDTO.builder()
                .ticketId(ticketId)
                .userId(userId)
                .userName("John Doe")
                .subject("Payment Issue")
                .status(0)
                .statusLabel("Open")
                .messages(Collections.emptyList())
                .progressList(Collections.emptyList())
                .build();

        messageResponse = TicketMessageResponseDTO.builder()
                .messageId(UUID.randomUUID())
                .ticketId(ticketId)
                .senderId(userId)
                .senderName("John Doe")
                .senderRole("Customer")
                .messageBody("I need help")
                .createdAt(LocalDateTime.now())
                .build();

        progressResponse = SupportProgressResponseDTO.builder()
                .progressId(UUID.randomUUID())
                .ticketId(ticketId)
                .userId(UUID.randomUUID())
                .userName("Admin")
                .role("Superadmin")
                .text("Investigating")
                .createdAt(LocalDateTime.now())
                .build();
    }

    @Test
    @DisplayName("Test Get All Tickets - Success")
    void testGetAllTicketsSuccess() throws Exception {
        // Arrange
        List<SupportTicketResponseDTO> tickets = Arrays.asList(ticketResponse);
        when(ticketService.getAllTickets(null, null, null, null)).thenReturn(tickets);

        // Act & Assert
        mockMvc.perform(get("/api/support-tickets")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value(200))
                .andExpect(jsonPath("$.message").value("Success get all support tickets"))
                .andExpect(jsonPath("$.data[0].ticketId").value(ticketId.toString()));

        verify(ticketService).getAllTickets(null, null, null, null);
    }

    @Test
    @DisplayName("Test Get Ticket Detail - Success")
    void testGetTicketDetailSuccess() throws Exception {
        // Arrange
        when(ticketService.getTicketDetail(ticketId)).thenReturn(ticketDetailResponse);

        // Act & Assert
        mockMvc.perform(get("/api/support-tickets/{id}", ticketId)
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value(200))
                .andExpect(jsonPath("$.data.ticketId").value(ticketId.toString()));

        verify(ticketService).getTicketDetail(ticketId);
    }

    @Test
    @DisplayName("Test Create Ticket - Success")
    void testCreateTicketSuccess() throws Exception {
        // Arrange
        when(ticketService.createTicket(any(CreateSupportTicketRequestDTO.class)))
                .thenReturn(ticketResponse);

        // Act & Assert
        mockMvc.perform(post("/api/support-tickets")
                .header("Authorization", "Bearer mock-jwt-token")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(createRequest)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value(201))
                .andExpect(jsonPath("$.message").value("Support ticket created successfully"))
                .andExpect(jsonPath("$.data.ticketId").value(ticketId.toString()));

        verify(ticketService).createTicket(any(CreateSupportTicketRequestDTO.class));
    }

    @Test
    @DisplayName("Test Create Ticket - Validation Error")
    void testCreateTicketValidationError() throws Exception {
        // Arrange - Invalid request
        CreateSupportTicketRequestDTO invalidRequest = new CreateSupportTicketRequestDTO();
        // Missing required fields

        // Act & Assert
        mockMvc.perform(post("/api/support-tickets")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(invalidRequest)))
                .andExpect(status().isBadRequest());

        verify(ticketService, never()).createTicket(any(CreateSupportTicketRequestDTO.class));
    }

    @Test
    @DisplayName("Test Update Ticket Status - Success")
    void testUpdateTicketStatusSuccess() throws Exception {
        // Arrange
        when(ticketService.updateTicketStatus(eq(ticketId), any(UpdateTicketStatusRequestDTO.class)))
                .thenReturn(ticketResponse);

        // Act & Assert
        mockMvc.perform(patch("/api/support-tickets/{id}/status", ticketId)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(updateStatusRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value(200))
                .andExpect(jsonPath("$.data.ticketId").value(ticketId.toString()));

        verify(ticketService).updateTicketStatus(eq(ticketId), any(UpdateTicketStatusRequestDTO.class));
    }

    @Test
    @DisplayName("Test Delete Ticket - Success")
    void testDeleteTicketSuccess() throws Exception {
        // Arrange
        doNothing().when(ticketService).deleteTicket(eq(ticketId), any(UUID.class), anyString());

        // Act & Assert
        mockMvc.perform(delete("/api/support-tickets/{id}", ticketId)
                .param("userId", userId.toString())
                .param("userRole", "Customer")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value(200))
                .andExpect(jsonPath("$.message").value("Support ticket deleted successfully"));

        verify(ticketService).deleteTicket(eq(ticketId), any(UUID.class), anyString());
    }

    @Test
    @DisplayName("Test Add Progress - Success")
    void testAddProgressSuccess() throws Exception {
        // Arrange
        when(ticketService.addProgress(eq(ticketId), any(AddProgressRequestDTO.class)))
                .thenReturn(progressResponse);

        // Act & Assert
        mockMvc.perform(post("/api/support-tickets/{id}/progress", ticketId)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(addProgressRequest)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value(201))
                .andExpect(jsonPath("$.data.text").value("Investigating"));

        verify(ticketService).addProgress(eq(ticketId), any(AddProgressRequestDTO.class));
    }

    @Test
    @DisplayName("Test Delete Progress - Success")
    void testDeleteProgressSuccess() throws Exception {
        // Arrange
        UUID progressId = UUID.randomUUID();
        doNothing().when(ticketService).deleteProgress(eq(ticketId), eq(progressId), any(UUID.class));

        // Act & Assert
        mockMvc.perform(delete("/api/support-tickets/{ticketId}/progress/{progressId}", ticketId, progressId)
                .param("userId", userId.toString())
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value(200));

        verify(ticketService).deleteProgress(eq(ticketId), eq(progressId), any(UUID.class));
    }

    @Test
    @DisplayName("Test Add Message - Success")
    void testAddMessageSuccess() throws Exception {
        // Arrange
        when(ticketService.addMessage(eq(ticketId), any(AddMessageRequestDTO.class)))
                .thenReturn(messageResponse);

        // Act & Assert
        mockMvc.perform(post("/api/support-tickets/{id}/messages", ticketId)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(addMessageRequest)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value(201))
                .andExpect(jsonPath("$.data.messageBody").value("I need help"));

        verify(ticketService).addMessage(eq(ticketId), any(AddMessageRequestDTO.class));
    }

    @Test
    @DisplayName("Test Get Messages - Success")
    void testGetMessagesSuccess() throws Exception {
        // Arrange
        List<TicketMessageResponseDTO> messages = Arrays.asList(messageResponse);
        when(ticketService.getMessages(ticketId)).thenReturn(messages);

        // Act & Assert
        mockMvc.perform(get("/api/support-tickets/{id}/messages", ticketId)
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value(200))
                .andExpect(jsonPath("$.data[0].messageBody").value("I need help"));

        verify(ticketService).getMessages(ticketId);
    }

    // ==================== Exception Handling Tests ====================

    @Test
    @DisplayName("Test Get All Tickets - Internal Server Error")
    void testGetAllTicketsInternalServerError() throws Exception {
        // Arrange
        when(ticketService.getAllTickets(any(), any(), any(), any()))
                .thenThrow(new RuntimeException("Database error"));

        // Act & Assert
        mockMvc.perform(get("/api/support-tickets")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.status").value(500))
                .andExpect(jsonPath("$.message").value("Error retrieving support tickets: Database error"));

        verify(ticketService).getAllTickets(any(), any(), any(), any());
    }

    @Test
    @DisplayName("Test Get All Tickets - With Filters")
    void testGetAllTicketsWithFilters() throws Exception {
        // Arrange
        List<SupportTicketResponseDTO> tickets = Arrays.asList(ticketResponse);
        when(ticketService.getAllTickets(eq(userId), eq(0), eq("Accommodation"), eq("Customer")))
                .thenReturn(tickets);

        // Act & Assert
        mockMvc.perform(get("/api/support-tickets")
                .param("userId", userId.toString())
                .param("status", "0")
                .param("serviceSource", "Accommodation")
                .param("userRole", "Customer")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value(200))
                .andExpect(jsonPath("$.data[0].ticketId").value(ticketId.toString()));

        verify(ticketService).getAllTickets(eq(userId), eq(0), eq("Accommodation"), eq("Customer"));
    }

    @Test
    @DisplayName("Test Get Ticket Detail - Not Found")
    void testGetTicketDetailNotFound() throws Exception {
        // Arrange
        when(ticketService.getTicketDetail(ticketId))
                .thenThrow(new IllegalArgumentException("Ticket not found"));

        // Act & Assert
        mockMvc.perform(get("/api/support-tickets/{id}", ticketId)
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.message").value("Ticket not found"));

        verify(ticketService).getTicketDetail(ticketId);
    }

    @Test
    @DisplayName("Test Get Ticket Detail - Internal Server Error")
    void testGetTicketDetailInternalServerError() throws Exception {
        // Arrange
        when(ticketService.getTicketDetail(ticketId))
                .thenThrow(new RuntimeException("Database connection failed"));

        // Act & Assert
        mockMvc.perform(get("/api/support-tickets/{id}", ticketId)
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.status").value(500))
                .andExpect(jsonPath("$.message").value("Error retrieving ticket detail: Database connection failed"));

        verify(ticketService).getTicketDetail(ticketId);
    }

    @Test
    @DisplayName("Test Create Ticket - Business Logic Error")
    void testCreateTicketBusinessLogicError() throws Exception {
        // Arrange
        when(ticketService.createTicket(any(CreateSupportTicketRequestDTO.class)))
                .thenThrow(new IllegalArgumentException("Invalid booking ID"));

        // Act & Assert
        mockMvc.perform(post("/api/support-tickets")
                .header("Authorization", "Bearer mock-jwt-token")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(createRequest)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.message").value("Invalid booking ID"));

        verify(ticketService).createTicket(any(CreateSupportTicketRequestDTO.class));
    }

    @Test
    @DisplayName("Test Create Ticket - Internal Server Error")
    void testCreateTicketInternalServerError() throws Exception {
        // Arrange
        when(ticketService.createTicket(any(CreateSupportTicketRequestDTO.class)))
                .thenThrow(new RuntimeException("Unexpected error"));

        // Act & Assert
        mockMvc.perform(post("/api/support-tickets")
                .header("Authorization", "Bearer mock-jwt-token")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(createRequest)))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.status").value(500))
                .andExpect(jsonPath("$.message").value("Error creating support ticket: Unexpected error"));

        verify(ticketService).createTicket(any(CreateSupportTicketRequestDTO.class));
    }

    @Test
    @DisplayName("Test Update Ticket Status - Bad Request")
    void testUpdateTicketStatusBadRequest() throws Exception {
        // Arrange
        when(ticketService.updateTicketStatus(eq(ticketId), any(UpdateTicketStatusRequestDTO.class)))
                .thenThrow(new IllegalArgumentException("Invalid status"));

        // Act & Assert
        mockMvc.perform(patch("/api/support-tickets/{id}/status", ticketId)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(updateStatusRequest)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.message").value("Invalid status"));

        verify(ticketService).updateTicketStatus(eq(ticketId), any(UpdateTicketStatusRequestDTO.class));
    }

    @Test
    @DisplayName("Test Update Ticket Status - Internal Server Error")
    void testUpdateTicketStatusInternalServerError() throws Exception {
        // Arrange
        when(ticketService.updateTicketStatus(eq(ticketId), any(UpdateTicketStatusRequestDTO.class)))
                .thenThrow(new RuntimeException("Database error"));

        // Act & Assert
        mockMvc.perform(patch("/api/support-tickets/{id}/status", ticketId)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(updateStatusRequest)))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.status").value(500))
                .andExpect(jsonPath("$.message").value("Error updating ticket status: Database error"));

        verify(ticketService).updateTicketStatus(eq(ticketId), any(UpdateTicketStatusRequestDTO.class));
    }

    @Test
    @DisplayName("Test Update Ticket Status - Validation Error")
    void testUpdateTicketStatusValidationError() throws Exception {
        // Arrange - Invalid request (null status)
        UpdateTicketStatusRequestDTO invalidRequest = new UpdateTicketStatusRequestDTO();

        // Act & Assert
        mockMvc.perform(patch("/api/support-tickets/{id}/status", ticketId)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(invalidRequest)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));
    }

    @Test
    @DisplayName("Test Delete Ticket - Bad Request")
    void testDeleteTicketBadRequest() throws Exception {
        // Arrange
        doThrow(new IllegalArgumentException("Cannot delete ticket"))
                .when(ticketService).deleteTicket(eq(ticketId), any(UUID.class), anyString());

        // Act & Assert
        mockMvc.perform(delete("/api/support-tickets/{id}", ticketId)
                .param("userId", userId.toString())
                .param("userRole", "Customer")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.message").value("Cannot delete ticket"));

        verify(ticketService).deleteTicket(eq(ticketId), any(UUID.class), anyString());
    }

    @Test
    @DisplayName("Test Delete Ticket - Internal Server Error")
    void testDeleteTicketInternalServerError() throws Exception {
        // Arrange
        doThrow(new RuntimeException("Database error"))
                .when(ticketService).deleteTicket(eq(ticketId), any(UUID.class), anyString());

        // Act & Assert
        mockMvc.perform(delete("/api/support-tickets/{id}", ticketId)
                .param("userId", userId.toString())
                .param("userRole", "Customer")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.status").value(500))
                .andExpect(jsonPath("$.message").value("Error deleting support ticket: Database error"));

        verify(ticketService).deleteTicket(eq(ticketId), any(UUID.class), anyString());
    }

    @Test
    @DisplayName("Test Add Progress - Bad Request")
    void testAddProgressBadRequest() throws Exception {
        // Arrange
        when(ticketService.addProgress(eq(ticketId), any(AddProgressRequestDTO.class)))
                .thenThrow(new IllegalArgumentException("Ticket not found"));

        // Act & Assert
        mockMvc.perform(post("/api/support-tickets/{id}/progress", ticketId)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(addProgressRequest)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.message").value("Ticket not found"));

        verify(ticketService).addProgress(eq(ticketId), any(AddProgressRequestDTO.class));
    }

    @Test
    @DisplayName("Test Add Progress - Internal Server Error")
    void testAddProgressInternalServerError() throws Exception {
        // Arrange
        when(ticketService.addProgress(eq(ticketId), any(AddProgressRequestDTO.class)))
                .thenThrow(new RuntimeException("Database error"));

        // Act & Assert
        mockMvc.perform(post("/api/support-tickets/{id}/progress", ticketId)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(addProgressRequest)))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.status").value(500))
                .andExpect(jsonPath("$.message").value("Error adding progress: Database error"));

        verify(ticketService).addProgress(eq(ticketId), any(AddProgressRequestDTO.class));
    }

    @Test
    @DisplayName("Test Add Progress - Validation Error")
    void testAddProgressValidationError() throws Exception {
        // Arrange - Invalid request
        AddProgressRequestDTO invalidRequest = new AddProgressRequestDTO();

        // Act & Assert
        mockMvc.perform(post("/api/support-tickets/{id}/progress", ticketId)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(invalidRequest)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));
    }

    @Test
    @DisplayName("Test Delete Progress - Bad Request")
    void testDeleteProgressBadRequest() throws Exception {
        // Arrange
        UUID progressId = UUID.randomUUID();
        doThrow(new IllegalArgumentException("Progress not found"))
                .when(ticketService).deleteProgress(eq(ticketId), eq(progressId), any(UUID.class));

        // Act & Assert
        mockMvc.perform(delete("/api/support-tickets/{ticketId}/progress/{progressId}", ticketId, progressId)
                .param("userId", userId.toString())
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.message").value("Progress not found"));

        verify(ticketService).deleteProgress(eq(ticketId), eq(progressId), any(UUID.class));
    }

    @Test
    @DisplayName("Test Delete Progress - Internal Server Error")
    void testDeleteProgressInternalServerError() throws Exception {
        // Arrange
        UUID progressId = UUID.randomUUID();
        doThrow(new RuntimeException("Database error"))
                .when(ticketService).deleteProgress(eq(ticketId), eq(progressId), any(UUID.class));

        // Act & Assert
        mockMvc.perform(delete("/api/support-tickets/{ticketId}/progress/{progressId}", ticketId, progressId)
                .param("userId", userId.toString())
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.status").value(500))
                .andExpect(jsonPath("$.message").value("Error deleting progress: Database error"));

        verify(ticketService).deleteProgress(eq(ticketId), eq(progressId), any(UUID.class));
    }

    @Test
    @DisplayName("Test Add Message - Bad Request")
    void testAddMessageBadRequest() throws Exception {
        // Arrange
        when(ticketService.addMessage(eq(ticketId), any(AddMessageRequestDTO.class)))
                .thenThrow(new IllegalArgumentException("Ticket not found"));

        // Act & Assert
        mockMvc.perform(post("/api/support-tickets/{id}/messages", ticketId)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(addMessageRequest)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.message").value("Ticket not found"));

        verify(ticketService).addMessage(eq(ticketId), any(AddMessageRequestDTO.class));
    }

    @Test
    @DisplayName("Test Add Message - Internal Server Error")
    void testAddMessageInternalServerError() throws Exception {
        // Arrange
        when(ticketService.addMessage(eq(ticketId), any(AddMessageRequestDTO.class)))
                .thenThrow(new RuntimeException("Database error"));

        // Act & Assert
        mockMvc.perform(post("/api/support-tickets/{id}/messages", ticketId)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(addMessageRequest)))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.status").value(500))
                .andExpect(jsonPath("$.message").value("Error adding message: Database error"));

        verify(ticketService).addMessage(eq(ticketId), any(AddMessageRequestDTO.class));
    }

    @Test
    @DisplayName("Test Add Message - Validation Error")
    void testAddMessageValidationError() throws Exception {
        // Arrange - Invalid request
        AddMessageRequestDTO invalidRequest = new AddMessageRequestDTO();

        // Act & Assert
        mockMvc.perform(post("/api/support-tickets/{id}/messages", ticketId)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(invalidRequest)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));
    }

    @Test
    @DisplayName("Test Get Messages - Bad Request")
    void testGetMessagesBadRequest() throws Exception {
        // Arrange
        when(ticketService.getMessages(ticketId))
                .thenThrow(new IllegalArgumentException("Ticket not found"));

        // Act & Assert
        mockMvc.perform(get("/api/support-tickets/{id}/messages", ticketId)
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.message").value("Ticket not found"));

        verify(ticketService).getMessages(ticketId);
    }

    @Test
    @DisplayName("Test Get Messages - Internal Server Error")
    void testGetMessagesInternalServerError() throws Exception {
        // Arrange
        when(ticketService.getMessages(ticketId))
                .thenThrow(new RuntimeException("Database error"));

        // Act & Assert
        mockMvc.perform(get("/api/support-tickets/{id}/messages", ticketId)
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.status").value(500))
                .andExpect(jsonPath("$.message").value("Error retrieving messages: Database error"));

        verify(ticketService).getMessages(ticketId);
    }
}
