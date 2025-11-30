package apap.ti._5.accomodation_2306221352_be.restcontroller;

import apap.ti._5.accomodation_2306221352_be.model.Room;
import apap.ti._5.accomodation_2306221352_be.repository.RoomRepository;
import apap.ti._5.accomodation_2306221352_be.restdto.request.accomodationbooking.CreateAccomodationBookingRequestDTO;
import apap.ti._5.accomodation_2306221352_be.restdto.request.accomodationbooking.UpdateAccomodationBookingRequestDTO;
import apap.ti._5.accomodation_2306221352_be.restdto.request.accomodationbooking.UpdateBookingStatusRequestDTO;
import apap.ti._5.accomodation_2306221352_be.restdto.response.accomodationbooking.AccommodationBookingResponseDTO;
import apap.ti._5.accomodation_2306221352_be.restdto.response.accomodationbooking.BookingChartResponseDTO;
import apap.ti._5.accomodation_2306221352_be.restservice.AccommodationBookingRestService;
import com.fasterxml.jackson.databind.ObjectMapper;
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

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.hasSize;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc(addFilters = false)
@ActiveProfiles("test")
@DisplayName("Accommodation Booking REST Controller Tests")
class AccomodationBookingRestControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private AccommodationBookingRestService bookingRestService;

    @MockBean
    private RoomRepository roomRepository;

    private CreateAccomodationBookingRequestDTO createBookingRequest;
    private UpdateAccomodationBookingRequestDTO updateBookingRequest;
    private UpdateBookingStatusRequestDTO updateStatusRequest;
    private AccommodationBookingResponseDTO bookingResponseDTO;
    private BookingChartResponseDTO chartResponseDTO;
    private Room testRoom;
    private UUID customerId;
    private UUID bookingId;
    private UUID roomId;

    @BeforeEach
    void setUp() {
        customerId = UUID.fromString("00000000-0000-0000-0000-000000000001");
        bookingId = UUID.randomUUID();
        roomId = UUID.randomUUID();

        // Initialize CreateBookingRequest
        createBookingRequest = new CreateAccomodationBookingRequestDTO();
        createBookingRequest.setRoomID(roomId);
        createBookingRequest.setCheckInDate("2025-12-01");
        createBookingRequest.setCheckOutDate("2025-12-03");
        createBookingRequest.setCustomerID(customerId);
        createBookingRequest.setCustomerName("John Doe");
        createBookingRequest.setCustomerEmail("john@example.com");
        createBookingRequest.setCustomerPhone("08123456789");
        createBookingRequest.setIsBreakfast(true);
        createBookingRequest.setCapacity(2);

        // Initialize BookingResponseDTO
        bookingResponseDTO = AccommodationBookingResponseDTO.builder()
                .bookingID(bookingId)
                .checkInDate(LocalDateTime.of(2025, 12, 1, 14, 0))
                .checkOutDate(LocalDateTime.of(2025, 12, 3, 12, 0))
                .totalDays(2)
                .totalPrice(500000L)
                .status(0)
                .customerName("John Doe")
                .customerEmail("john@example.com")
                .customerPhone("08123456789")
                .build();

        // Initialize TestRoom
        testRoom = new Room();
        testRoom.setRoomID(roomId);
        testRoom.setRoomNumber("101");
        testRoom.setActiveRoom(1);

        // Initialize ChartResponseDTO
        chartResponseDTO = new BookingChartResponseDTO();
    }

    // ==================== GET ALL BOOKINGS TESTS ====================
    
    @Test
    @DisplayName("Should retrieve all bookings successfully")
    void testGetAllBookings_Success() throws Exception {
        List<AccommodationBookingResponseDTO> bookings = new ArrayList<>();
        bookings.add(bookingResponseDTO);

        when(bookingRestService.getAllBookings()).thenReturn(bookings);

        mockMvc.perform(get("/api/bookings"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value(200))
                .andExpect(jsonPath("$.message").value("Success get all bookings"))
                .andExpect(jsonPath("$.data", hasSize(1)))
                .andExpect(jsonPath("$.data[0].bookingID").exists())
                .andExpect(jsonPath("$.timestamp").exists());

        verify(bookingRestService, times(1)).getAllBookings();
        verify(bookingRestService, never()).getAllBookingsWithFilter(anyInt(), anyString());
    }

    @Test
    @DisplayName("Should retrieve bookings with status filter")
    void testGetAllBookingsWithStatusFilter_Success() throws Exception {
        List<AccommodationBookingResponseDTO> bookings = new ArrayList<>();
        bookings.add(bookingResponseDTO);

        when(bookingRestService.getAllBookingsWithFilter(any(), any())).thenReturn(bookings);

        mockMvc.perform(get("/api/bookings?status=0"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value(200))
                .andExpect(jsonPath("$.data").isArray());

        verify(bookingRestService, times(1)).getAllBookingsWithFilter(any(), any());
        verify(bookingRestService, never()).getAllBookings();
    }

    @Test
    @DisplayName("Should retrieve bookings with search filter")
    void testGetAllBookingsWithSearchFilter_Success() throws Exception {
        List<AccommodationBookingResponseDTO> bookings = new ArrayList<>();
        bookings.add(bookingResponseDTO);

        when(bookingRestService.getAllBookingsWithFilter(any(), any())).thenReturn(bookings);

        mockMvc.perform(get("/api/bookings?search=John"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value(200))
                .andExpect(jsonPath("$.data").isArray());

        verify(bookingRestService, times(1)).getAllBookingsWithFilter(any(), any());
    }

    @Test
    @DisplayName("Should retrieve bookings with both status and search filters")
    void testGetAllBookingsWithBothFilters_Success() throws Exception {
        List<AccommodationBookingResponseDTO> bookings = new ArrayList<>();
        bookings.add(bookingResponseDTO);

        when(bookingRestService.getAllBookingsWithFilter(any(), any())).thenReturn(bookings);

        mockMvc.perform(get("/api/bookings?status=0&search=test"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value(200))
                .andExpect(jsonPath("$.data").isArray());

        verify(bookingRestService, times(1)).getAllBookingsWithFilter(any(), any());
    }

    @Test
    @DisplayName("Should ignore empty search parameter")
    void testGetAllBookingsWithEmptySearch_Success() throws Exception {
        List<AccommodationBookingResponseDTO> bookings = new ArrayList<>();
        bookings.add(bookingResponseDTO);

        when(bookingRestService.getAllBookings()).thenReturn(bookings);

        mockMvc.perform(get("/api/bookings?search=   "))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value(200));

        verify(bookingRestService, times(1)).getAllBookings();
        verify(bookingRestService, never()).getAllBookingsWithFilter(anyInt(), anyString());
    }

    @Test
    @DisplayName("Should handle exception when retrieving all bookings")
    void testGetAllBookings_Exception() throws Exception {
        when(bookingRestService.getAllBookings())
                .thenThrow(new RuntimeException("Database error"));

        mockMvc.perform(get("/api/bookings"))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.status").value(500))
                .andExpect(jsonPath("$.message").value(containsString("Error retrieving bookings")));

        verify(bookingRestService, times(1)).getAllBookings();
    }

    // ==================== GET BOOKING BY ID TESTS ====================

    @Test
    @DisplayName("Should retrieve booking by ID successfully")
    void testGetBookingByID_Success() throws Exception {
        when(bookingRestService.getBookingByID(any(UUID.class)))
                .thenReturn(bookingResponseDTO);

        mockMvc.perform(get("/api/bookings/" + bookingId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value(200))
                .andExpect(jsonPath("$.message").value("Success get booking by ID"))
                .andExpect(jsonPath("$.data.bookingID").exists())
                .andExpect(jsonPath("$.data.customerName").value("John Doe"));

        verify(bookingRestService, times(1)).getBookingByID(any(UUID.class));
    }

    @Test
    @DisplayName("Should return 404 when booking not found")
    void testGetBookingByID_NotFound() throws Exception {
        UUID invalidId = UUID.randomUUID();
        when(bookingRestService.getBookingByID(any(UUID.class))).thenReturn(null);

        mockMvc.perform(get("/api/bookings/" + invalidId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.message").value(containsString("not found")));

        verify(bookingRestService, times(1)).getBookingByID(any(UUID.class));
    }

    @Test
    @DisplayName("Should handle exception when retrieving booking by ID")
    void testGetBookingByID_Exception() throws Exception {
        when(bookingRestService.getBookingByID(any(UUID.class)))
                .thenThrow(new RuntimeException("Database error"));

        mockMvc.perform(get("/api/bookings/" + bookingId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value(500))
                .andExpect(jsonPath("$.message").value(containsString("Error retrieving booking")));

        verify(bookingRestService, times(1)).getBookingByID(any(UUID.class));
    }

    // ==================== CREATE BOOKING TESTS ====================

    @Test
    @DisplayName("Should create booking successfully")
    void testCreateBooking_Success() throws Exception {
        when(bookingRestService.createNewBooking(any()))
                .thenReturn(bookingResponseDTO);

        mockMvc.perform(post("/api/bookings/create")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(createBookingRequest)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value(201))
                .andExpect(jsonPath("$.message").value("Booking created successfully"))
                .andExpect(jsonPath("$.data.bookingID").exists());

        verify(bookingRestService, times(1)).createNewBooking(any());
    }

    @Test
    @DisplayName("Should return bad request when creating booking with invalid data")
    void testCreateBooking_IllegalArgumentException() throws Exception {
        when(bookingRestService.createNewBooking(any()))
                .thenThrow(new IllegalArgumentException("Invalid booking data"));

        mockMvc.perform(post("/api/bookings/create")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(createBookingRequest)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.message").value("Invalid booking data"));

        verify(bookingRestService, times(1)).createNewBooking(any());
    }

    @Test
    @DisplayName("Should handle exception when creating booking")
    void testCreateBooking_Exception() throws Exception {
        when(bookingRestService.createNewBooking(any()))
                .thenThrow(new RuntimeException("Unexpected error"));

        mockMvc.perform(post("/api/bookings/create")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(createBookingRequest)))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.status").value(500))
                .andExpect(jsonPath("$.message").value(containsString("Error creating booking")));

        verify(bookingRestService, times(1)).createNewBooking(any());
    }

    // ==================== GET BOOKING CREATE FORM WITH ROOM TESTS ====================

    @Test
    @DisplayName("Should get booking form with room successfully")
    void testGetBookingCreateFormWithRoom_Success() throws Exception {
        when(roomRepository.findById(roomId)).thenReturn(Optional.of(testRoom));

        mockMvc.perform(get("/api/bookings/create/" + roomId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value(200))
                .andExpect(jsonPath("$.message").value("Booking form data retrieved"))
                .andExpect(jsonPath("$.data.roomID").exists());

        verify(roomRepository, times(1)).findById(roomId);
    }

    @Test
    @DisplayName("Should return 404 when room not found for booking form")
    void testGetBookingCreateFormWithRoom_RoomNotFound() throws Exception {
        when(roomRepository.findById(roomId)).thenReturn(Optional.empty());

        mockMvc.perform(get("/api/bookings/create/" + roomId))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.message").value("Room not found"));

        verify(roomRepository, times(1)).findById(roomId);
    }

    @Test
    @DisplayName("Should handle exception when getting booking form with room")
    void testGetBookingCreateFormWithRoom_Exception() throws Exception {
        when(roomRepository.findById(roomId))
                .thenThrow(new RuntimeException("Database error"));

        mockMvc.perform(get("/api/bookings/create/" + roomId))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.status").value(500))
                .andExpect(jsonPath("$.message").value(containsString("Error")));

        verify(roomRepository, times(1)).findById(roomId);
    }

    // ==================== UPDATE BOOKING TESTS ====================

    @Test
    @DisplayName("Should update booking successfully")
    void testUpdateBooking_Success() throws Exception {
        updateBookingRequest = new UpdateAccomodationBookingRequestDTO();
        updateBookingRequest.setBookingID(bookingId);
        updateBookingRequest.setRoomID(roomId);
        updateBookingRequest.setCheckInDate(LocalDate.of(2025, 12, 2));
        updateBookingRequest.setCheckOutDate(LocalDate.of(2025, 12, 4));
        updateBookingRequest.setCapacity(2);
        updateBookingRequest.setIsBreakfast(false);
        updateBookingRequest.setCustomerID(customerId);

        when(bookingRestService.updateBooking(any()))
                .thenReturn(bookingResponseDTO);

        mockMvc.perform(put("/api/bookings/update")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(updateBookingRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value(200))
                .andExpect(jsonPath("$.message").value("Booking updated successfully"));

        verify(bookingRestService, times(1)).updateBooking(any());
    }

    @Test
    @DisplayName("Should return bad request when updating with invalid data")
    void testUpdateBooking_IllegalArgumentException() throws Exception {
        updateBookingRequest = new UpdateAccomodationBookingRequestDTO();
        updateBookingRequest.setBookingID(bookingId);
        updateBookingRequest.setRoomID(roomId);
        updateBookingRequest.setCheckInDate(LocalDate.of(2025, 12, 2));
        updateBookingRequest.setCheckOutDate(LocalDate.of(2025, 12, 4));
        updateBookingRequest.setCapacity(2);
        updateBookingRequest.setIsBreakfast(false);
        updateBookingRequest.setCustomerID(customerId);

        when(bookingRestService.updateBooking(any()))
                .thenThrow(new IllegalArgumentException("Invalid update data"));

        mockMvc.perform(put("/api/bookings/update")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(updateBookingRequest)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.message").value("Invalid update data"));

        verify(bookingRestService, times(1)).updateBooking(any());
    }

    @Test
    @DisplayName("Should handle exception when updating booking")
    void testUpdateBooking_Exception() throws Exception {
        updateBookingRequest = new UpdateAccomodationBookingRequestDTO();
        updateBookingRequest.setBookingID(bookingId);
        updateBookingRequest.setRoomID(roomId);
        updateBookingRequest.setCheckInDate(LocalDate.of(2025, 12, 2));
        updateBookingRequest.setCheckOutDate(LocalDate.of(2025, 12, 4));
        updateBookingRequest.setCapacity(2);
        updateBookingRequest.setIsBreakfast(false);
        updateBookingRequest.setCustomerID(customerId);

        when(bookingRestService.updateBooking(any()))
                .thenThrow(new RuntimeException("Database error"));

        mockMvc.perform(put("/api/bookings/update")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(updateBookingRequest)))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.status").value(500))
                .andExpect(jsonPath("$.message").value(containsString("Error updating booking")));

        verify(bookingRestService, times(1)).updateBooking(any());
    }

    // ==================== UPDATE PAYMENT STATUS TESTS ====================

    @Test
    @DisplayName("Should update payment status successfully")
    void testUpdatePaymentStatus_Success() throws Exception {
        updateStatusRequest = new UpdateBookingStatusRequestDTO();
        updateStatusRequest.setBookingID(bookingId);

        when(bookingRestService.updatePaymentStatus(any()))
                .thenReturn(bookingResponseDTO);

        mockMvc.perform(put("/api/bookings/status/pay")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(updateStatusRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value(200))
                .andExpect(jsonPath("$.message").value("Payment status updated successfully"));

        verify(bookingRestService, times(1)).updatePaymentStatus(any());
    }

    @Test
    @DisplayName("Should return bad request when updating payment status with invalid data")
    void testUpdatePaymentStatus_IllegalArgumentException() throws Exception {
        updateStatusRequest = new UpdateBookingStatusRequestDTO();
        updateStatusRequest.setBookingID(bookingId);

        when(bookingRestService.updatePaymentStatus(any()))
                .thenThrow(new IllegalArgumentException("Cannot update payment status"));

        mockMvc.perform(put("/api/bookings/status/pay")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(updateStatusRequest)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.message").value("Cannot update payment status"));

        verify(bookingRestService, times(1)).updatePaymentStatus(any());
    }

    @Test
    @DisplayName("Should handle exception when updating payment status")
    void testUpdatePaymentStatus_Exception() throws Exception {
        updateStatusRequest = new UpdateBookingStatusRequestDTO();
        updateStatusRequest.setBookingID(bookingId);

        when(bookingRestService.updatePaymentStatus(any()))
                .thenThrow(new RuntimeException("Payment service unavailable"));

        mockMvc.perform(put("/api/bookings/status/pay")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(updateStatusRequest)))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.status").value(500))
                .andExpect(jsonPath("$.message").value(containsString("Error updating payment status")));

        verify(bookingRestService, times(1)).updatePaymentStatus(any());
    }

    // ==================== CANCEL BOOKING TESTS ====================

    @Test
    @DisplayName("Should cancel booking successfully")
    void testCancelBooking_Success() throws Exception {
        updateStatusRequest = new UpdateBookingStatusRequestDTO();
        updateStatusRequest.setBookingID(bookingId);

        when(bookingRestService.cancelBooking(any()))
                .thenReturn(bookingResponseDTO);

        mockMvc.perform(post("/api/bookings/status/cancel")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(updateStatusRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value(200))
                .andExpect(jsonPath("$.message").value("Booking cancelled successfully"));

        verify(bookingRestService, times(1)).cancelBooking(any());
    }

    @Test
    @DisplayName("Should return bad request when cancelling invalid booking")
    void testCancelBooking_BadRequest() throws Exception {
        updateStatusRequest = new UpdateBookingStatusRequestDTO();
        updateStatusRequest.setBookingID(bookingId);

        when(bookingRestService.cancelBooking(any()))
                .thenThrow(new IllegalArgumentException("Cannot cancel booking"));

        mockMvc.perform(post("/api/bookings/status/cancel")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(updateStatusRequest)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.message").value("Cannot cancel booking"));

        verify(bookingRestService, times(1)).cancelBooking(any());
    }

    @Test
    @DisplayName("Should handle exception when cancelling booking")
    void testCancelBooking_Exception() throws Exception {
        updateStatusRequest = new UpdateBookingStatusRequestDTO();
        updateStatusRequest.setBookingID(bookingId);

        when(bookingRestService.cancelBooking(any()))
                .thenThrow(new RuntimeException("Service error"));

        mockMvc.perform(post("/api/bookings/status/cancel")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(updateStatusRequest)))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.status").value(500))
                .andExpect(jsonPath("$.message").value(containsString("Error cancelling booking")));

        verify(bookingRestService, times(1)).cancelBooking(any());
    }

    // ==================== REFUND BOOKING TESTS ====================

    @Test
    @DisplayName("Should refund booking successfully")
    void testRefundBooking_Success() throws Exception {
        updateStatusRequest = new UpdateBookingStatusRequestDTO();
        updateStatusRequest.setBookingID(bookingId);

        when(bookingRestService.refundBooking(any()))
                .thenReturn(bookingResponseDTO);

        mockMvc.perform(post("/api/bookings/status/refund")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(updateStatusRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value(200))
                .andExpect(jsonPath("$.message").value("Refund processed successfully"));

        verify(bookingRestService, times(1)).refundBooking(any());
    }

    @Test
    @DisplayName("Should return bad request when refunding invalid booking")
    void testRefundBooking_BadRequest() throws Exception {
        updateStatusRequest = new UpdateBookingStatusRequestDTO();
        updateStatusRequest.setBookingID(bookingId);

        when(bookingRestService.refundBooking(any()))
                .thenThrow(new IllegalArgumentException("Cannot refund booking"));

        mockMvc.perform(post("/api/bookings/status/refund")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(updateStatusRequest)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.message").value("Cannot refund booking"));

        verify(bookingRestService, times(1)).refundBooking(any());
    }

    @Test
    @DisplayName("Should handle exception when refunding booking")
    void testRefundBooking_Exception() throws Exception {
        updateStatusRequest = new UpdateBookingStatusRequestDTO();
        updateStatusRequest.setBookingID(bookingId);

        when(bookingRestService.refundBooking(any()))
                .thenThrow(new RuntimeException("Refund service error"));

        mockMvc.perform(post("/api/bookings/status/refund")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(updateStatusRequest)))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.status").value(500))
                .andExpect(jsonPath("$.message").value(containsString("Error processing refund")));

        verify(bookingRestService, times(1)).refundBooking(any());
    }

    // ==================== CHART TESTS ====================

    @Test
    @DisplayName("Should retrieve revenue chart successfully")
    void testGetRevenueChart_Success() throws Exception {
        when(bookingRestService.getRevenueChart(12, 2025))
                .thenReturn(chartResponseDTO);

        mockMvc.perform(get("/api/bookings/chart?month=12&year=2025"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value(200))
                .andExpect(jsonPath("$.message").value("Chart data retrieved successfully"));

        verify(bookingRestService, times(1)).getRevenueChart(12, 2025);
    }

    @Test
    @DisplayName("Should retrieve revenue chart without parameters")
    void testGetRevenueChart_NoParams_Success() throws Exception {
        when(bookingRestService.getRevenueChart(null, null))
                .thenReturn(chartResponseDTO);

        mockMvc.perform(get("/api/bookings/chart"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value(200))
                .andExpect(jsonPath("$.message").value("Chart data retrieved successfully"));

        verify(bookingRestService, times(1)).getRevenueChart(null, null);
    }

    @Test
    @DisplayName("Should handle exception when retrieving revenue chart")
    void testGetRevenueChart_Exception() throws Exception {
        when(bookingRestService.getRevenueChart(12, 2025))
                .thenThrow(new RuntimeException("Database error"));

        mockMvc.perform(get("/api/bookings/chart?month=12&year=2025"))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.status").value(500))
                .andExpect(jsonPath("$.message").value(containsString("Error retrieving chart data")));

        verify(bookingRestService, times(1)).getRevenueChart(12, 2025);
    }

    // ==================== VALIDATION ERROR TESTS ====================

    @Test
    @DisplayName("Should return bad request when creating booking with missing customer name")
    void testCreateBooking_ValidationError_MissingCustomerName() throws Exception {
        CreateAccomodationBookingRequestDTO invalidRequest = new CreateAccomodationBookingRequestDTO();
        invalidRequest.setRoomID(roomId);
        invalidRequest.setCheckInDate("2025-12-01");
        invalidRequest.setCheckOutDate("2025-12-03");
        invalidRequest.setCustomerID(customerId);
        invalidRequest.setCustomerName(""); // Empty - should fail @NotBlank
        invalidRequest.setCustomerEmail("john@example.com");
        invalidRequest.setCustomerPhone("08123456789");
        invalidRequest.setIsBreakfast(true);
        invalidRequest.setCapacity(2);

        mockMvc.perform(post("/api/bookings/create")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(invalidRequest)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.message").value(containsString("Customer name is required")));

        verify(bookingRestService, never()).createNewBooking(any());
    }

    @Test
    @DisplayName("Should return bad request when creating booking with invalid email")
    void testCreateBooking_ValidationError_InvalidEmail() throws Exception {
        CreateAccomodationBookingRequestDTO invalidRequest = new CreateAccomodationBookingRequestDTO();
        invalidRequest.setRoomID(roomId);
        invalidRequest.setCheckInDate("2025-12-01");
        invalidRequest.setCheckOutDate("2025-12-03");
        invalidRequest.setCustomerID(customerId);
        invalidRequest.setCustomerName("John Doe");
        invalidRequest.setCustomerEmail("invalid-email"); // Invalid email format
        invalidRequest.setCustomerPhone("08123456789");
        invalidRequest.setIsBreakfast(true);
        invalidRequest.setCapacity(2);

        mockMvc.perform(post("/api/bookings/create")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(invalidRequest)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.message").value(containsString("Email should be valid")));

        verify(bookingRestService, never()).createNewBooking(any());
    }

    @Test
    @DisplayName("Should return bad request when creating booking with capacity less than 1")
    void testCreateBooking_ValidationError_InvalidCapacity() throws Exception {
        CreateAccomodationBookingRequestDTO invalidRequest = new CreateAccomodationBookingRequestDTO();
        invalidRequest.setRoomID(roomId);
        invalidRequest.setCheckInDate("2025-12-01");
        invalidRequest.setCheckOutDate("2025-12-03");
        invalidRequest.setCustomerID(customerId);
        invalidRequest.setCustomerName("John Doe");
        invalidRequest.setCustomerEmail("john@example.com");
        invalidRequest.setCustomerPhone("08123456789");
        invalidRequest.setIsBreakfast(true);
        invalidRequest.setCapacity(0); // Less than 1 - should fail @Min

        mockMvc.perform(post("/api/bookings/create")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(invalidRequest)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.message").value(containsString("Capacity must be at least 1")));

        verify(bookingRestService, never()).createNewBooking(any());
    }

    @Test
    @DisplayName("Should return bad request when creating booking with null check-in date")
    void testCreateBooking_ValidationError_NullCheckInDate() throws Exception {
        CreateAccomodationBookingRequestDTO invalidRequest = new CreateAccomodationBookingRequestDTO();
        invalidRequest.setRoomID(roomId);
        invalidRequest.setCheckInDate(null); // null - should fail @NotNull
        invalidRequest.setCheckOutDate("2025-12-03");
        invalidRequest.setCustomerID(customerId);
        invalidRequest.setCustomerName("John Doe");
        invalidRequest.setCustomerEmail("john@example.com");
        invalidRequest.setCustomerPhone("08123456789");
        invalidRequest.setIsBreakfast(true);
        invalidRequest.setCapacity(2);

        mockMvc.perform(post("/api/bookings/create")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(invalidRequest)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.message").value(containsString("Check-in date is required")));

        verify(bookingRestService, never()).createNewBooking(any());
    }

    @Test
    @DisplayName("Should return bad request when creating booking with missing phone")
    void testCreateBooking_ValidationError_MissingPhone() throws Exception {
        CreateAccomodationBookingRequestDTO invalidRequest = new CreateAccomodationBookingRequestDTO();
        invalidRequest.setRoomID(roomId);
        invalidRequest.setCheckInDate("2025-12-01");
        invalidRequest.setCheckOutDate("2025-12-03");
        invalidRequest.setCustomerID(customerId);
        invalidRequest.setCustomerName("John Doe");
        invalidRequest.setCustomerEmail("john@example.com");
        invalidRequest.setCustomerPhone(""); // Empty - should fail @NotBlank
        invalidRequest.setIsBreakfast(true);
        invalidRequest.setCapacity(2);

        mockMvc.perform(post("/api/bookings/create")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(invalidRequest)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.message").value(containsString("Customer phone is required")));

        verify(bookingRestService, never()).createNewBooking(any());
    }

    @Test
    @DisplayName("Should return bad request when updating booking with missing booking ID")
    void testUpdateBooking_ValidationError_MissingBookingID() throws Exception {
        UpdateAccomodationBookingRequestDTO invalidRequest = new UpdateAccomodationBookingRequestDTO();
        invalidRequest.setBookingID(null); // null - should fail @NotNull
        invalidRequest.setRoomID(roomId);
        invalidRequest.setCheckInDate(LocalDate.of(2025, 12, 2));
        invalidRequest.setCheckOutDate(LocalDate.of(2025, 12, 4));
        invalidRequest.setCapacity(2);
        invalidRequest.setIsBreakfast(false);
        invalidRequest.setCustomerID(customerId);

        mockMvc.perform(put("/api/bookings/update")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(invalidRequest)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.message").value(containsString("Booking ID is required")));

        verify(bookingRestService, never()).updateBooking(any());
    }

    @Test
    @DisplayName("Should return bad request when updating booking with missing room ID")
    void testUpdateBooking_ValidationError_MissingRoomID() throws Exception {
        UpdateAccomodationBookingRequestDTO invalidRequest = new UpdateAccomodationBookingRequestDTO();
        invalidRequest.setBookingID(bookingId);
        invalidRequest.setRoomID(null); // null - should fail @NotNull
        invalidRequest.setCheckInDate(LocalDate.of(2025, 12, 2));
        invalidRequest.setCheckOutDate(LocalDate.of(2025, 12, 4));
        invalidRequest.setCapacity(2);
        invalidRequest.setIsBreakfast(false);
        invalidRequest.setCustomerID(customerId);

        mockMvc.perform(put("/api/bookings/update")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(invalidRequest)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.message").value(containsString("Room ID is required")));

        verify(bookingRestService, never()).updateBooking(any());
    }

    @Test
    @DisplayName("Should return bad request when updating booking with invalid capacity")
    void testUpdateBooking_ValidationError_InvalidCapacity() throws Exception {
        UpdateAccomodationBookingRequestDTO invalidRequest = new UpdateAccomodationBookingRequestDTO();
        invalidRequest.setBookingID(bookingId);
        invalidRequest.setRoomID(roomId);
        invalidRequest.setCheckInDate(LocalDate.of(2025, 12, 2));
        invalidRequest.setCheckOutDate(LocalDate.of(2025, 12, 4));
        invalidRequest.setCapacity(0); // Less than 1 - should fail @Min
        invalidRequest.setIsBreakfast(false);
        invalidRequest.setCustomerID(customerId);

        mockMvc.perform(put("/api/bookings/update")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(invalidRequest)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.message").value(containsString("Capacity must be at least 1")));

        verify(bookingRestService, never()).updateBooking(any());
    }

    @Test
    @DisplayName("Should return bad request when updating payment status with missing booking ID")
    void testUpdatePaymentStatus_ValidationError_MissingBookingID() throws Exception {
        UpdateBookingStatusRequestDTO invalidRequest = new UpdateBookingStatusRequestDTO();
        invalidRequest.setBookingID(null); // null - should fail @NotNull

        mockMvc.perform(put("/api/bookings/status/pay")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(invalidRequest)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.message").value(containsString("Booking ID is required")));

        verify(bookingRestService, never()).updatePaymentStatus(any());
    }

    @Test
    @DisplayName("Should return bad request when cancelling booking with missing booking ID")
    void testCancelBooking_ValidationError_MissingBookingID() throws Exception {
        UpdateBookingStatusRequestDTO invalidRequest = new UpdateBookingStatusRequestDTO();
        invalidRequest.setBookingID(null); // null - should fail @NotNull

        mockMvc.perform(post("/api/bookings/status/cancel")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(invalidRequest)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.message").value(containsString("Booking ID is required")));

        verify(bookingRestService, never()).cancelBooking(any());
    }

    @Test
    @DisplayName("Should return bad request when refunding booking with missing booking ID")
    void testRefundBooking_ValidationError_MissingBookingID() throws Exception {
        UpdateBookingStatusRequestDTO invalidRequest = new UpdateBookingStatusRequestDTO();
        invalidRequest.setBookingID(null); // null - should fail @NotNull

        mockMvc.perform(post("/api/bookings/status/refund")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(invalidRequest)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.message").value(containsString("Booking ID is required")));

        verify(bookingRestService, never()).refundBooking(any());
    }

    @Test
    @DisplayName("Should return bad request when creating booking with multiple validation errors")
    void testCreateBooking_ValidationError_MultipleErrors() throws Exception {
        CreateAccomodationBookingRequestDTO invalidRequest = new CreateAccomodationBookingRequestDTO();
        invalidRequest.setRoomID(roomId);
        invalidRequest.setCheckInDate("2025-12-01");
        invalidRequest.setCheckOutDate("2025-12-03");
        invalidRequest.setCustomerID(null); // null - @NotNull violation
        invalidRequest.setCustomerName(""); // empty - @NotBlank violation
        invalidRequest.setCustomerEmail("invalid"); // invalid format - @Email violation
        invalidRequest.setCustomerPhone(""); // empty - @NotBlank violation
        invalidRequest.setIsBreakfast(null); // null - @NotNull violation
        invalidRequest.setCapacity(0); // less than 1 - @Min violation

        mockMvc.perform(post("/api/bookings/create")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(invalidRequest)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.message").exists());

        verify(bookingRestService, never()).createNewBooking(any());
    }

    @Test
    @DisplayName("Should return bad request when updating booking with null check-in date")
    void testUpdateBooking_ValidationError_NullCheckInDate() throws Exception {
        UpdateAccomodationBookingRequestDTO invalidRequest = new UpdateAccomodationBookingRequestDTO();
        invalidRequest.setBookingID(bookingId);
        invalidRequest.setRoomID(roomId);
        invalidRequest.setCheckInDate(null); // null - should fail @NotNull
        invalidRequest.setCheckOutDate(LocalDate.of(2025, 12, 4));
        invalidRequest.setCapacity(2);
        invalidRequest.setIsBreakfast(false);
        invalidRequest.setCustomerID(customerId);

        mockMvc.perform(put("/api/bookings/update")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(invalidRequest)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.message").value(containsString("Check-in date is required")));

        verify(bookingRestService, never()).updateBooking(any());
    }

    @Test
    @DisplayName("Should return bad request when updating booking with null check-out date")
    void testUpdateBooking_ValidationError_NullCheckOutDate() throws Exception {
        UpdateAccomodationBookingRequestDTO invalidRequest = new UpdateAccomodationBookingRequestDTO();
        invalidRequest.setBookingID(bookingId);
        invalidRequest.setRoomID(roomId);
        invalidRequest.setCheckInDate(LocalDate.of(2025, 12, 2));
        invalidRequest.setCheckOutDate(null); // null - should fail @NotNull
        invalidRequest.setCapacity(2);
        invalidRequest.setIsBreakfast(false);
        invalidRequest.setCustomerID(customerId);

        mockMvc.perform(put("/api/bookings/update")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(invalidRequest)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.message").value(containsString("Check-out date is required")));

        verify(bookingRestService, never()).updateBooking(any());
    }
}