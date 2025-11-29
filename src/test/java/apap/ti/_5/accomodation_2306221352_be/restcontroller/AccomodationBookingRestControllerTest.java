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
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.hamcrest.Matchers.containsString;

@SpringBootTest
@AutoConfigureMockMvc
@ExtendWith(MockitoExtension.class)
class AccomodationBookingRestControllerTest {

    private MockMvc mockMvc;

    @Mock
    private AccommodationBookingRestService bookingRestService;

    @Mock
    private RoomRepository roomRepository;

    @InjectMocks
    private AccomodationBookingRestController controller;

    private ObjectMapper objectMapper;
    private CreateAccomodationBookingRequestDTO createBookingRequest;
    private UpdateAccomodationBookingRequestDTO updateBookingRequest;
    private UpdateBookingStatusRequestDTO updateStatusRequest;
    private AccommodationBookingResponseDTO bookingResponseDTO;
    private BookingChartResponseDTO chartResponseDTO;
    private Room testRoom;
    private UUID customerId;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(controller).build();
        
        objectMapper = new ObjectMapper();
        objectMapper.registerModule(new JavaTimeModule());

        customerId = UUID.fromString("00000000-0000-0000-0000-000000000001");

        // Initialize CreateBookingRequest
        createBookingRequest = new CreateAccomodationBookingRequestDTO();
        createBookingRequest.setRoomID(UUID.randomUUID());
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
                .bookingID(UUID.randomUUID())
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
        testRoom.setRoomID(UUID.randomUUID());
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
                .andExpect(jsonPath("$.data").isArray())
                .andExpect(jsonPath("$.data[0].bookingID").exists());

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
        UUID testBookingId = UUID.randomUUID();
        when(bookingRestService.getBookingByID(any(UUID.class)))
                .thenReturn(bookingResponseDTO);

        mockMvc.perform(get("/api/bookings/" + testBookingId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value(200))
                .andExpect(jsonPath("$.message").value("Success get booking by ID"))
                .andExpect(jsonPath("$.data.bookingID").exists())
                .andExpect(jsonPath("$.data.customerName").value("John Doe"));

        verify(bookingRestService, times(1))
                .getBookingByID(any(UUID.class));
    }

    @Test
    @DisplayName("Should return 404 when booking not found")
    void testGetBookingByID_NotFound() throws Exception {
        UUID invalidId = UUID.randomUUID();
        when(bookingRestService.getBookingByID(any(UUID.class))).thenReturn(null);

        mockMvc.perform(get("/api/bookings/" + invalidId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.message").value("Booking not found"));

        verify(bookingRestService, times(1)).getBookingByID(any(UUID.class));
    }

    @Test
    @DisplayName("Should handle exception when retrieving booking by ID")
    void testGetBookingByID_Exception() throws Exception {
        UUID testBookingId = UUID.randomUUID();
        when(bookingRestService.getBookingByID(any(UUID.class)))
                .thenThrow(new RuntimeException("Database error"));

        mockMvc.perform(get("/api/bookings/" + testBookingId))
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

    // ==================== GET BOOKING FORM WITH ROOM TESTS ====================

//     @Test
//     @DisplayName("Should get booking form data with room successfully")
//     void testGetBookingCreateFormWithRoom_Success() throws Exception {
//         when(roomRepository.findById("APT-0000-001-101"))
//                 .thenReturn(Optional.of(testRoom));

//         mockMvc.perform(get("/api/bookings/create/APT-0000-001-101"))
//                 .andExpect(status().isOk())
//                 .andExpect(jsonPath("$.status").value(200))
//                 .andExpect(jsonPath("$.message").value("Booking form data retrieved"));

//         verify(roomRepository, times(1)).findById("APT-0000-001-101");
//     }

//     @Test
//     @DisplayName("Should return not found when room does not exist")
//     void testGetBookingCreateFormWithRoom_NotFound() throws Exception {
//         when(roomRepository.findById("INVALID_ROOM"))
//                 .thenReturn(Optional.empty());

//         mockMvc.perform(get("/api/bookings/create/INVALID_ROOM"))
//                 .andExpect(status().isNotFound())
//                 .andExpect(jsonPath("$.status").value(404))
//                 .andExpect(jsonPath("$.message").value("Room not found"));

//         verify(roomRepository, times(1)).findById("INVALID_ROOM");
//     }

//     @Test
//     @DisplayName("Should handle exception when fetching room data")
//     void testGetBookingCreateFormWithRoom_Exception() throws Exception {
//         when(roomRepository.findById("APT-0000-001-101"))
//                 .thenThrow(new RuntimeException("DB Error"));

//         mockMvc.perform(get("/api/bookings/create/APT-0000-001-101"))
//                 .andExpect(status().isInternalServerError())
//                 .andExpect(jsonPath("$.status").value(500))
//                 .andExpect(jsonPath("$.message").value(containsString("Error")));

//         verify(roomRepository, times(1)).findById("APT-0000-001-101");
//     }

    // ==================== UPDATE BOOKING TESTS ====================

    @Test
    @DisplayName("Should update booking successfully")
    void testUpdateBooking_Success() throws Exception {
        updateBookingRequest = new UpdateAccomodationBookingRequestDTO();
        updateBookingRequest.setBookingID(UUID.randomUUID());
        updateBookingRequest.setRoomID(UUID.randomUUID());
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

//     @Test
//     @DisplayName("Should return bad request when updating non-existent booking")
//     void testUpdateBooking_NotFound() throws Exception {
//         updateBookingRequest = new UpdateAccomodationBookingRequestDTO();
//         updateBookingRequest.setBookingID("INVALID");
//         updateBookingRequest.setRoomID("APT-0000-001-102");
//         updateBookingRequest.setCheckInDate(LocalDate.of(2025, 12, 2));
//         updateBookingRequest.setCheckOutDate(LocalDate.of(2025, 12, 4));
//         updateBookingRequest.setCapacity(2);
//         updateBookingRequest.setCustomerID(customerId);

//         when(bookingRestService.updateBooking(any()))
//                 .thenThrow(new IllegalArgumentException("Booking not found"));

//         mockMvc.perform(put("/api/bookings/update")
//                 .contentType(MediaType.APPLICATION_JSON)
//                 .content(objectMapper.writeValueAsString(updateBookingRequest)))
//                 .andExpect(status().isBadRequest())
//                 .andExpect(jsonPath("$.status").value(400))
//                 .andExpect(jsonPath("$.message").value("Booking not found"));

//         verify(bookingRestService, times(1)).updateBooking(any());
//     }

//     @Test
//     @DisplayName("Should handle exception when updating booking")
//     void testUpdateBooking_Exception() throws Exception {
//         updateBookingRequest = new UpdateAccomodationBookingRequestDTO();
//         updateBookingRequest.setBookingID("BOOK-001-101-2025-12-01-14:00:00");
//         updateBookingRequest.setRoomID("APT-0000-001-102");
//         updateBookingRequest.setCheckInDate(LocalDate.of(2025, 12, 2));
//         updateBookingRequest.setCheckOutDate(LocalDate.of(2025, 12, 4));
//         updateBookingRequest.setCapacity(2);
//         updateBookingRequest.setCustomerID(customerId);

//         when(bookingRestService.updateBooking(any()))
//                 .thenThrow(new RuntimeException("Database error"));

//         mockMvc.perform(put("/api/bookings/update")
//                 .contentType(MediaType.APPLICATION_JSON)
//                 .content(objectMapper.writeValueAsString(updateBookingRequest)))
//                 .andExpect(status().isInternalServerError())
//                 .andExpect(jsonPath("$.status").value(500))
//                 .andExpect(jsonPath("$.message").value(containsString("Error updating booking")));

//         verify(bookingRestService, times(1)).updateBooking(any());
//     }

    // ==================== PAY BOOKING TESTS ====================

    @Test
    @DisplayName("Should pay booking successfully")
    void testPayBooking_Success() throws Exception {
        updateStatusRequest = new UpdateBookingStatusRequestDTO();
        updateStatusRequest.setBookingID(UUID.randomUUID());

        when(bookingRestService.payBooking(any()))
                .thenReturn(bookingResponseDTO);

        mockMvc.perform(post("/api/bookings/status/pay")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(updateStatusRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value(200))
                .andExpect(jsonPath("$.message").value("Payment confirmed successfully"));

        verify(bookingRestService, times(1)).payBooking(any());
    }

    @Test
    @DisplayName("Should return bad request when paying invalid booking")
    void testPayBooking_BadRequest() throws Exception {
        updateStatusRequest = new UpdateBookingStatusRequestDTO();
        updateStatusRequest.setBookingID(UUID.randomUUID());

        when(bookingRestService.payBooking(any()))
                .thenThrow(new IllegalArgumentException("Cannot pay booking"));

        mockMvc.perform(post("/api/bookings/status/pay")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(updateStatusRequest)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.message").value("Cannot pay booking"));

        verify(bookingRestService, times(1)).payBooking(any());
    }

    @Test
    @DisplayName("Should handle exception when paying booking")
    void testPayBooking_Exception() throws Exception {
        updateStatusRequest = new UpdateBookingStatusRequestDTO();
        updateStatusRequest.setBookingID(UUID.randomUUID());

        when(bookingRestService.payBooking(any()))
                .thenThrow(new RuntimeException("Payment service unavailable"));

        mockMvc.perform(post("/api/bookings/status/pay")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(updateStatusRequest)))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.status").value(500))
                .andExpect(jsonPath("$.message").value(containsString("Error processing payment")));

        verify(bookingRestService, times(1)).payBooking(any());
    }

    // ==================== CANCEL BOOKING TESTS ====================

    @Test
    @DisplayName("Should cancel booking successfully")
    void testCancelBooking_Success() throws Exception {
        updateStatusRequest = new UpdateBookingStatusRequestDTO();
        updateStatusRequest.setBookingID(UUID.randomUUID());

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
        updateStatusRequest.setBookingID(UUID.randomUUID());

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
        updateStatusRequest.setBookingID(UUID.randomUUID());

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
        updateStatusRequest.setBookingID(UUID.randomUUID());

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
        updateStatusRequest.setBookingID(UUID.randomUUID());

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
        updateStatusRequest.setBookingID(UUID.randomUUID());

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
}