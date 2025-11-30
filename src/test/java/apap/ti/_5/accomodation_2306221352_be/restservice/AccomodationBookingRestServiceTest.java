package apap.ti._5.accomodation_2306221352_be.restservice;

import apap.ti._5.accomodation_2306221352_be.model.AccommodationBooking;
import apap.ti._5.accomodation_2306221352_be.model.Property;
import apap.ti._5.accomodation_2306221352_be.model.Room;
import apap.ti._5.accomodation_2306221352_be.model.RoomType;
import apap.ti._5.accomodation_2306221352_be.repository.AccommodationBookingRepository;
import apap.ti._5.accomodation_2306221352_be.repository.PropertyRepository;
import apap.ti._5.accomodation_2306221352_be.repository.RoomRepository;
import apap.ti._5.accomodation_2306221352_be.restdto.request.accomodationbooking.CreateAccomodationBookingRequestDTO;
import apap.ti._5.accomodation_2306221352_be.restdto.request.accomodationbooking.UpdateAccomodationBookingRequestDTO;
import apap.ti._5.accomodation_2306221352_be.restdto.request.accomodationbooking.UpdateBookingStatusRequestDTO;
import apap.ti._5.accomodation_2306221352_be.restdto.response.accomodationbooking.AccommodationBookingResponseDTO;
import apap.ti._5.accomodation_2306221352_be.restdto.response.accomodationbooking.BookingChartResponseDTO;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
// <-- PERBAIKAN 2 (Import): Menambahkan import 'eq'
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("Accommodation Booking REST Service Tests")
class AccommodationBookingRestServiceTest {

    @Mock
    private AccommodationBookingRepository bookingRepository;

    @Mock
    private RoomRepository roomRepository;

    @Mock
    private PropertyRepository propertyRepository;

    @Mock
    private ExternalApiService externalApiService;

    @InjectMocks
    private AccommodationBookingRestServiceImpl bookingService;

    private Property property;
    private RoomType roomType;
    private Room room;
    private Room room2; // For update tests
    private RoomType roomType2;
    private AccommodationBooking booking;
    private CreateAccomodationBookingRequestDTO createBookingRequest;
    private UpdateAccomodationBookingRequestDTO updateBookingRequest;
    private UpdateBookingStatusRequestDTO updateStatusRequest;
    private UUID customerId;
    private LocalDate today;
    private LocalDate tomorrow;
    private LocalDate yesterday;

    @BeforeEach
    void setUp() {
        customerId = UUID.randomUUID();
        
        // <-- PERBAIKAN 1: Mengubah 'today' agar selalu di masa depan (H+1)
        // Ini untuk menghindari race condition dengan validasi "Check-in date cannot be in the past"
        today = LocalDate.now().plusDays(1); 
        
        tomorrow = today.plusDays(1);
        yesterday = LocalDate.now().minusDays(1); // 'yesterday' tetap kemarin, untuk tes validasi

        // Setup Property
        property = Property.builder()
                .propertyID(UUID.randomUUID())
                .propertyName("Test Apartment")
                .income(0)
                .build();

        // Setup RoomType
        roomType = RoomType.builder()
                .roomTypeID(UUID.randomUUID())
                .name("Deluxe")
                .price(500000) // 500k per day
                .capacity(2)
                .property(property)
                .build();
        
        // Setup RoomType 2 (More expensive)
        roomType2 = RoomType.builder()
                .roomTypeID(UUID.randomUUID())
                .name("Suite")
                .price(1000000) // 1M per day
                .capacity(4)
                .property(property)
                .build();

        // Setup Room
        room = Room.builder()
                .roomID(UUID.randomUUID())
                .roomNumber("101")
                .roomType(roomType)
                .maintenanceStart(null)
                .maintenanceEnd(null)
                .build();

        // Setup Room 2
        room2 = Room.builder()
                .roomID(UUID.randomUUID())
                .roomNumber("201")
                .roomType(roomType2)
                .maintenanceStart(null)
                .maintenanceEnd(null)
                .build();

        // Setup AccommodationBooking (1 day booking)
        booking = AccommodationBooking.builder()
                .bookingID(UUID.randomUUID())
                .checkInDate(today.atTime(14, 0))
                .checkOutDate(tomorrow.atTime(12, 0))
                .totalDays(1)
                .totalPrice(500000)
                .status(0) // Waiting for Payment
                .customerID(customerId)
                .customerName("John Doe")
                .customerEmail("john@example.com")
                .customerPhone("08123456789")
                .isBreakfast(false)
                .capacity(2)
                .room(room)
                .extraPay(0)
                .refund(0)
                .build();

        // Setup CreateAccomodationBookingRequestDTO (1 day booking)
        createBookingRequest = CreateAccomodationBookingRequestDTO.builder()
                .roomID(room.getRoomID())
                .checkInDate(today.toString())
                .checkOutDate(tomorrow.toString())
                .customerID(customerId)
                .customerName("John Doe")
                .customerEmail("john@example.com")
                .customerPhone("08123456789")
                .isBreakfast(false)
                .capacity(2)
                .build();

        // Setup UpdateAccomodationBookingRequestDTO (changing to 2 days)
        updateBookingRequest = UpdateAccomodationBookingRequestDTO.builder()
                .bookingID(booking.getBookingID())
                .roomID(room.getRoomID())
                .checkInDate(today)
                .checkOutDate(today.plusDays(2)) // 2 days
                .customerID(customerId)
                .isBreakfast(false)
                .capacity(2)
                .build();

        // Setup UpdateBookingStatusRequestDTO
        updateStatusRequest = UpdateBookingStatusRequestDTO.builder()
                .bookingID(booking.getBookingID())
                .build();
    }

    // --- Test Get All Bookings ---

    @Test
    @DisplayName("Should retrieve all bookings successfully")
    void testGetAllBookings_Success() {
        // Arrange
        List<AccommodationBooking> bookings = new ArrayList<>();
        bookings.add(booking);
        // Mock the cron job calls
        when(bookingRepository.findBookingsNeedingStatusUpdate(any())).thenReturn(Collections.emptyList());
        when(bookingRepository.findByStatusAndCheckInDateBefore(anyInt(), any())).thenReturn(Collections.emptyList());
        when(bookingRepository.findBookingsToCancel(any())).thenReturn(Collections.emptyList());
        
        when(bookingRepository.findAllByOrderByBookingIDDesc()).thenReturn(bookings);

        // Act
        List<AccommodationBookingResponseDTO> result = bookingService.getAllBookings();

        // Assert
        assertNotNull(result);
        assertEquals(1, result.size());
        verify(bookingRepository, times(1)).findAllByOrderByBookingIDDesc();
        // Verify cron job was triggered
        verify(bookingRepository, times(1)).findBookingsNeedingStatusUpdate(any());
    }

    @Test
    @DisplayName("Should retrieve all bookings with status filter")
    void testGetAllBookingsWithFilter_StatusOnly() {
        // Arrange
        List<AccommodationBooking> bookings = new ArrayList<>();
        bookings.add(booking);
        when(bookingRepository.findAllByStatusOrderByBookingIDDesc(0)).thenReturn(bookings);
        // Mock cron
        when(bookingRepository.findBookingsNeedingStatusUpdate(any())).thenReturn(Collections.emptyList());
        when(bookingRepository.findByStatusAndCheckInDateBefore(anyInt(), any())).thenReturn(Collections.emptyList());
        when(bookingRepository.findBookingsToCancel(any())).thenReturn(Collections.emptyList());

        // Act
        List<AccommodationBookingResponseDTO> result = bookingService.getAllBookingsWithFilter(0, null);

        // Assert
        assertNotNull(result);
        assertEquals(1, result.size());
        verify(bookingRepository, times(1)).findAllByStatusOrderByBookingIDDesc(0);
        verify(bookingRepository, never()).findByPropertyNameOrRoomNumberAllBookings(anyString());
    }

    @Test
    @DisplayName("Should retrieve all bookings with search term filter")
    void testGetAllBookingsWithFilter_SearchTermOnly() {
        // Arrange
        List<AccommodationBooking> bookings = new ArrayList<>();
        bookings.add(booking);
        when(bookingRepository.findByPropertyNameOrRoomNumberAllBookings("Test")).thenReturn(bookings);
        // Mock cron
        when(bookingRepository.findBookingsNeedingStatusUpdate(any())).thenReturn(Collections.emptyList());
        when(bookingRepository.findByStatusAndCheckInDateBefore(anyInt(), any())).thenReturn(Collections.emptyList());
        when(bookingRepository.findBookingsToCancel(any())).thenReturn(Collections.emptyList());

        // Act
        List<AccommodationBookingResponseDTO> result = bookingService.getAllBookingsWithFilter(null, "Test");

        // Assert
        assertNotNull(result);
        assertEquals(1, result.size());
        verify(bookingRepository, times(1)).findByPropertyNameOrRoomNumberAllBookings("Test");
        verify(bookingRepository, never()).findAllByStatusOrderByBookingIDDesc(anyInt());
    }

    @Test
    @DisplayName("Should retrieve all bookings with both filters")
    void testGetAllBookingsWithFilter_BothFilters() {
        // Arrange
        List<AccommodationBooking> bookings = new ArrayList<>();
        bookings.add(booking);
        when(bookingRepository.findByStatusAndSearchTermAllBookings(0, "Test")).thenReturn(bookings);
        // Mock cron
        when(bookingRepository.findBookingsNeedingStatusUpdate(any())).thenReturn(Collections.emptyList());
        when(bookingRepository.findByStatusAndCheckInDateBefore(anyInt(), any())).thenReturn(Collections.emptyList());
        when(bookingRepository.findBookingsToCancel(any())).thenReturn(Collections.emptyList());

        // Act
        List<AccommodationBookingResponseDTO> result = bookingService.getAllBookingsWithFilter(0, "Test");

        // Assert
        assertNotNull(result);
        assertEquals(1, result.size());
        verify(bookingRepository, times(1)).findByStatusAndSearchTermAllBookings(0, "Test");
        verify(bookingRepository, never()).findAllByOrderByBookingIDDesc();
    }

    @Test
    @DisplayName("Should retrieve all bookings with no filters")
    void testGetAllBookingsWithFilter_NoFilters() {
        // Arrange
        List<AccommodationBooking> bookings = new ArrayList<>();
        bookings.add(booking);
        when(bookingRepository.findAllByOrderByBookingIDDesc()).thenReturn(bookings);
        // Mock cron
        when(bookingRepository.findBookingsNeedingStatusUpdate(any())).thenReturn(Collections.emptyList());
        when(bookingRepository.findByStatusAndCheckInDateBefore(anyInt(), any())).thenReturn(Collections.emptyList());
        when(bookingRepository.findBookingsToCancel(any())).thenReturn(Collections.emptyList());

        // Act
        List<AccommodationBookingResponseDTO> result = bookingService.getAllBookingsWithFilter(null, null);

        // Assert
        assertNotNull(result);
        assertEquals(1, result.size());
        verify(bookingRepository, times(1)).findAllByOrderByBookingIDDesc();
    }


    // --- Test Get Booking By ID ---

    @Test
    @DisplayName("Should retrieve booking by ID successfully")
    void testGetBookingByID_Success() {
        // Arrange
        when(bookingRepository.findById(booking.getBookingID())).thenReturn(Optional.of(booking));

        // Act
        AccommodationBookingResponseDTO result = bookingService.getBookingByID(booking.getBookingID());

        // Assert
        assertNotNull(result);
        assertEquals(booking.getBookingID(), result.getBookingID());
        verify(bookingRepository, times(1)).findById(booking.getBookingID());
    }

    @Test
    @DisplayName("Should return null when booking not found")
    void testGetBookingByID_NotFound() {
        // Arrange
        UUID invalidId = UUID.randomUUID();
        when(bookingRepository.findById(invalidId)).thenReturn(Optional.empty());

        // Act
        AccommodationBookingResponseDTO result = bookingService.getBookingByID(invalidId);

        // Assert
        assertNull(result);
        verify(bookingRepository, times(1)).findById(invalidId);
    }

    // --- Test Create New Booking ---

    @Test
    @DisplayName("Should create booking successfully")
    void testCreateBooking_Success() {
        // Arrange
        when(roomRepository.findById(room.getRoomID())).thenReturn(Optional.of(room));
        when(bookingRepository.findConflictingBookings(any(UUID.class), any(), any())).thenReturn(new ArrayList<>());
        when(bookingRepository.save(any(AccommodationBooking.class))).thenReturn(booking);
        // Mock external API untuk createBill (void method)
        doNothing().when(externalApiService).createBill(anyString(), anyString(), any(Long.class), anyString());

        // Act
        AccommodationBookingResponseDTO result = bookingService.createNewBooking(createBookingRequest);

        // Assert
        assertNotNull(result);
        assertEquals(500000, result.getTotalPrice());
        verify(roomRepository, times(1)).findById(room.getRoomID());
        verify(bookingRepository, times(1)).save(any(AccommodationBooking.class));
    }

    @Test
    @DisplayName("Should create booking with breakfast successfully")
    void testCreateBooking_WithBreakfast() {
        // Arrange
        // Create a new DTO for this specific test case
        CreateAccomodationBookingRequestDTO breakfastRequest = CreateAccomodationBookingRequestDTO.builder()
                .roomID(room.getRoomID())
                .checkInDate(today.toString())
                .checkOutDate(tomorrow.toString())
                .customerID(customerId)
                .customerName("John Doe")
                .customerEmail("john@example.com")
                .customerPhone("08123456789")
                .isBreakfast(true) // <-- Set to true using the builder
                .capacity(2)
                .build();
        
        // 1 day booking (500k) + 1 day breakfast (50k) = 550k
        booking.setTotalPrice(550000); 
        booking.setBreakfast(true); // Ensure the mock response object also has breakfast

        when(roomRepository.findById(room.getRoomID())).thenReturn(Optional.of(room));
        when(bookingRepository.findConflictingBookings(any(UUID.class), any(), any())).thenReturn(new ArrayList<>());
        // Mock external API untuk createBill (void method)
        doNothing().when(externalApiService).createBill(anyString(), anyString(), any(Long.class), anyString());
        // We need to make sure the booking returned by save() reflects the breakfast
        when(bookingRepository.save(any(AccommodationBooking.class))).thenAnswer(invocation -> {
            AccommodationBooking savedBooking = invocation.getArgument(0);
            assertEquals(550000, savedBooking.getTotalPrice()); // Check price calculation
            assertTrue(savedBooking.isBreakfast()); // Check breakfast flag
            
            // Return the pre-built 'booking' object which we've already configured
            return booking; 
        });

        // Act
        AccommodationBookingResponseDTO result = bookingService.createNewBooking(breakfastRequest); // Use the new DTO

        // Assert
        assertNotNull(result);
        assertEquals(550000, result.getTotalPrice());
        verify(bookingRepository, times(1)).save(any(AccommodationBooking.class));
    }


    @Test
    @DisplayName("Should throw exception when room not found")
    void testCreateBooking_RoomNotFound() {
        // Arrange
        UUID invalidId = UUID.randomUUID();
        when(roomRepository.findById(invalidId)).thenReturn(Optional.empty());
        createBookingRequest.setRoomID(invalidId);

        // Act & Assert
        assertThrows(IllegalArgumentException.class, () -> {
            bookingService.createNewBooking(createBookingRequest);
        });
        verify(roomRepository, times(1)).findById(invalidId);
    }

    @Test
    @DisplayName("Should throw exception when check-out date is before check-in date")
    void testCreateBooking_InvalidDates() {
        // Arrange
        when(roomRepository.findById(room.getRoomID())).thenReturn(Optional.of(room));
        createBookingRequest.setCheckInDate(tomorrow.toString());
        createBookingRequest.setCheckOutDate(today.toString());

        // Act & Assert
        assertThrows(IllegalArgumentException.class, () -> 
            bookingService.createNewBooking(createBookingRequest)
        );
        verify(roomRepository, times(1)).findById(room.getRoomID());
    }

    @Test
    @DisplayName("Should throw exception when check-in date is in the past")
    void testCreateBooking_CheckInInPast() {
        // Arrange
        when(roomRepository.findById(room.getRoomID())).thenReturn(Optional.of(room));
        
        // Gunakan 'yesterday' yang sudah didefinisikan di setUp
        createBookingRequest.setCheckInDate(yesterday.toString());
        createBookingRequest.setCheckOutDate(today.toString());

        // Act & Assert
        Exception exception = assertThrows(IllegalArgumentException.class, () -> 
            bookingService.createNewBooking(createBookingRequest)
        );
        assertTrue(exception.getMessage().contains("in the past"));
    }

    @Test
    @DisplayName("Should throw exception when room is already booked")
    void testCreateBooking_RoomAlreadyBooked() {
        // Arrange
        when(roomRepository.findById(room.getRoomID())).thenReturn(Optional.of(room));
        List<AccommodationBooking> conflicts = new ArrayList<>();
        conflicts.add(booking);
        when(bookingRepository.findConflictingBookings(any(UUID.class), any(), any())).thenReturn(conflicts);

        // Act & Assert
        Exception exception = assertThrows(IllegalArgumentException.class, () -> 
            bookingService.createNewBooking(createBookingRequest)
        );

        // Assert
        assertTrue(exception.getMessage().contains("already booked"));
        verify(bookingRepository, times(1)).findConflictingBookings(any(UUID.class), any(), any());
    }

    @Test
    @DisplayName("Should throw exception when room is under maintenance")
    void testCreateBooking_ConflictWithMaintenance() {
        // Arrange
        room.setMaintenanceStart(today.atStartOfDay());
        room.setMaintenanceEnd(tomorrow.plusDays(1).atStartOfDay());
        when(roomRepository.findById(room.getRoomID())).thenReturn(Optional.of(room));
        when(bookingRepository.findConflictingBookings(any(UUID.class), any(), any())).thenReturn(new ArrayList<>());

        // Act & Assert
        Exception exception = assertThrows(IllegalArgumentException.class, () -> 
            bookingService.createNewBooking(createBookingRequest)
        );
        assertTrue(exception.getMessage().contains("maintenance"));
    }


    @Test
    @DisplayName("Should throw exception when capacity exceeds room type capacity")
    void testCreateBooking_ExceedsCapacity() {
        // Arrange
        when(roomRepository.findById(room.getRoomID())).thenReturn(Optional.of(room));
        createBookingRequest.setCapacity(5); // Room capacity is 2
        when(bookingRepository.findConflictingBookings(any(UUID.class), any(), any())).thenReturn(new ArrayList<>());

        // Act & Assert
        Exception exception = assertThrows(IllegalArgumentException.class, () -> 
            bookingService.createNewBooking(createBookingRequest)
        );
        
        // Assert
        assertTrue(exception.getMessage().contains("exceeds room type maximum capacity"));
        // Verifikasi bahwa validasi konflik booking *sudah* dilewati
        verify(bookingRepository, times(1)).findConflictingBookings(any(UUID.class), any(), any());
    }

    // --- Test Update Booking ---

    @Test
    @DisplayName("Should update booking successfully (Price Increase)")
    void testUpdateBooking_Success_PriceIncrease() {
        // Arrange
        // Original price 500k (1 day). New price 1M (2 days).
        // extraPay = 500k. Status should reset to 0.
        booking.setStatus(1); // Start from "Payment Confirmed"
        when(bookingRepository.findById(booking.getBookingID())).thenReturn(Optional.of(booking));
        when(roomRepository.findById(room.getRoomID())).thenReturn(Optional.of(room));
        when(bookingRepository.findConflictingBookings(any(UUID.class), any(), any())).thenReturn(new ArrayList<>());
        
        // Mock the save operation to capture the argument
        when(bookingRepository.save(any(AccommodationBooking.class))).thenAnswer(invocation -> {
            AccommodationBooking savedBooking = invocation.getArgument(0);
            assertEquals(1000000, savedBooking.getTotalPrice());
            assertEquals(500000, savedBooking.getExtraPay());
            assertEquals(0, savedBooking.getRefund());
            assertEquals(0, savedBooking.getStatus()); // Status resets to 0
            return savedBooking;
        });

        // Act
        AccommodationBookingResponseDTO result = bookingService.updateBooking(updateBookingRequest);

        // Assert
        assertNotNull(result);
        assertEquals(1000000, result.getTotalPrice());
        assertEquals(500000, result.getExtraPay());
        assertEquals(0, result.getStatus());
        verify(bookingRepository, times(1)).save(any(AccommodationBooking.class));
    }

    @Test
    @DisplayName("Should update booking successfully (Price Decrease)")
    void testUpdateBooking_Success_PriceDecrease() {
        // Arrange
        // Start with a 2-day booking (1M)
        booking.setTotalDays(2);
        booking.setTotalPrice(1000000);
        booking.setCheckOutDate(today.plusDays(2).atTime(12, 0));
        booking.setStatus(1); // Payment Confirmed
        
        // Update request is for 1 day (500k)
        updateBookingRequest.setCheckOutDate(today.plusDays(1)); // 1 day
        
        when(bookingRepository.findById(booking.getBookingID())).thenReturn(Optional.of(booking));
        when(roomRepository.findById(room.getRoomID())).thenReturn(Optional.of(room));
        when(bookingRepository.findConflictingBookings(any(UUID.class), any(), any())).thenReturn(new ArrayList<>());
        
        // Mock save
        when(bookingRepository.save(any(AccommodationBooking.class))).thenAnswer(invocation -> {
            AccommodationBooking savedBooking = invocation.getArgument(0);
            assertEquals(500000, savedBooking.getTotalPrice());
            assertEquals(0, savedBooking.getExtraPay());
            assertEquals(500000, savedBooking.getRefund());
            assertEquals(3, savedBooking.getStatus()); // Status changes to Request Refund
            return savedBooking;
        });

        // Act
        AccommodationBookingResponseDTO result = bookingService.updateBooking(updateBookingRequest);

        // Assert
        assertNotNull(result);
        assertEquals(500000, result.getTotalPrice());
        assertEquals(500000, result.getRefund());
        assertEquals(3, result.getStatus());
        verify(bookingRepository, times(1)).save(any(AccommodationBooking.class));
    }

    @Test
    @DisplayName("Should update booking successfully (Price Same)")
    void testUpdateBooking_Success_PriceSame() {
        // Arrange
        booking.setStatus(1); // Payment Confirmed
        // Update request (from setup) is 2 days (1M)
        // We set booking to 2 days but different room (room2) which costs 1M (same price)
        booking.setRoom(room2);
        booking.setTotalPrice(1000000);
        booking.setTotalDays(2);
        booking.setCheckOutDate(today.plusDays(2).atTime(12, 0));
        
        // Update request is for 2 days in room 1 (1M)
        updateBookingRequest.setRoomID(room.getRoomID());
        updateBookingRequest.setCheckOutDate(today.plusDays(2)); // 2 days
        
        when(bookingRepository.findById(booking.getBookingID())).thenReturn(Optional.of(booking));
        when(roomRepository.findById(room.getRoomID())).thenReturn(Optional.of(room));
        when(bookingRepository.findConflictingBookings(any(UUID.class), any(), any())).thenReturn(new ArrayList<>());
        
        // Mock save
        when(bookingRepository.save(any(AccommodationBooking.class))).thenAnswer(invocation -> {
            AccommodationBooking savedBooking = invocation.getArgument(0);
            assertEquals(1000000, savedBooking.getTotalPrice());
            assertEquals(0, savedBooking.getExtraPay());
            assertEquals(0, savedBooking.getRefund());
            assertEquals(1, savedBooking.getStatus()); // Status remains 1
            return savedBooking;
        });

        // Act
        AccommodationBookingResponseDTO result = bookingService.updateBooking(updateBookingRequest);

        // Assert
        assertNotNull(result);
        assertEquals(1, result.getStatus());
        verify(bookingRepository, times(1)).save(any(AccommodationBooking.class));
    }


    @Test
    @DisplayName("Should throw exception when updating non-existent booking")
    void testUpdateBooking_BookingNotFound() {
        // Arrange
        UUID invalidId = UUID.randomUUID();
        when(bookingRepository.findById(invalidId)).thenReturn(Optional.empty());
        updateBookingRequest.setBookingID(invalidId);

        // Act & Assert
        assertThrows(IllegalArgumentException.class, () -> 
            bookingService.updateBooking(updateBookingRequest)
        );
        verify(bookingRepository, times(1)).findById(invalidId);
    }

    @Test
    @DisplayName("Should throw exception when updating booking with invalid status")
    void testUpdateBooking_InvalidStatus() {
        // Arrange
        booking.setStatus(2); // Cancelled
        when(bookingRepository.findById(booking.getBookingID())).thenReturn(Optional.of(booking));

        // Act & Assert
        Exception exception = assertThrows(IllegalArgumentException.class, () -> 
            bookingService.updateBooking(updateBookingRequest)
        );
        assertTrue(exception.getMessage().contains("can be updated"));
    }

    @Test
    @DisplayName("Should throw exception when updating booking with extra pay")
    void testUpdateBooking_HasExtraPay() {
        // Arrange
        booking.setStatus(0);
        booking.setExtraPay(10000); // Has extra pay
        when(bookingRepository.findById(booking.getBookingID())).thenReturn(Optional.of(booking));

        // Act & Assert
        Exception exception = assertThrows(IllegalArgumentException.class, () -> 
            bookingService.updateBooking(updateBookingRequest)
        );
        assertTrue(exception.getMessage().contains("extra payment or refund"));
    }

    @Test
    @DisplayName("Should throw exception when updating to a non-existent room")
    void testUpdateBooking_NewRoomNotFound() {
        // Arrange
        booking.setStatus(0);
        UUID invalidRoomId = UUID.randomUUID();
        updateBookingRequest.setRoomID(invalidRoomId);
        when(bookingRepository.findById(booking.getBookingID())).thenReturn(Optional.of(booking));
        when(roomRepository.findById(invalidRoomId)).thenReturn(Optional.empty());

        // Act & Assert
        Exception exception = assertThrows(IllegalArgumentException.class, () -> 
            bookingService.updateBooking(updateBookingRequest)
        );
        assertTrue(exception.getMessage().contains("Room not found"));
    }

    @Test
    @DisplayName("Should throw exception when updating with conflicting dates")
    void testUpdateBooking_ConflictWithOtherBooking() {
        // Arrange
        booking.setStatus(0);
        
        // A separate booking that conflicts
        AccommodationBooking conflictingBooking = AccommodationBooking.builder()
            .bookingID(UUID.randomUUID())
            .build();
        
        when(bookingRepository.findById(booking.getBookingID())).thenReturn(Optional.of(booking));
        when(roomRepository.findById(room.getRoomID())).thenReturn(Optional.of(room));
        // Find conflicts (and it's NOT the current booking)
        when(bookingRepository.findConflictingBookings(any(UUID.class), any(), any()))
            .thenReturn(Collections.singletonList(conflictingBooking));

        // Act & Assert
        Exception exception = assertThrows(IllegalArgumentException.class, () -> 
            bookingService.updateBooking(updateBookingRequest)
        );
        assertTrue(exception.getMessage().contains("already booked"));
    }


    // --- Test Pay Booking ---

    @Test
    @DisplayName("Should pay booking (status 0) successfully")
    void testPayBooking_Success_FromStatus0() {
        // Arrange
        booking.setStatus(0); // Waiting for Payment
        booking.setTotalPrice(500000);
        property.setIncome(0);
        when(bookingRepository.findById(booking.getBookingID())).thenReturn(Optional.of(booking));
        when(bookingRepository.save(any(AccommodationBooking.class))).thenReturn(booking);
        when(propertyRepository.save(any(Property.class))).thenReturn(property);

        // Act
        AccommodationBookingResponseDTO result = bookingService.payBooking(updateStatusRequest);

        // Assert
        assertNotNull(result);
        assertEquals(1, booking.getStatus()); // Status should be changed to 1
        assertEquals(500000, property.getIncome()); // Income should be added
        verify(bookingRepository, times(1)).findById(booking.getBookingID());
        verify(bookingRepository, times(1)).save(any(AccommodationBooking.class));
        verify(propertyRepository, times(1)).save(any(Property.class));
    }

    @Test
    @DisplayName("Should pay extra pay (status 1) successfully")
    void testPayBooking_Success_FromStatus1_WithExtraPay() {
        // Arrange
        booking.setStatus(1); // Payment Confirmed
        booking.setExtraPay(100000);
        booking.setTotalPrice(600000);
        property.setIncome(500000); // Already paid 500k
        
        when(bookingRepository.findById(booking.getBookingID())).thenReturn(Optional.of(booking));
        when(bookingRepository.save(any(AccommodationBooking.class))).thenReturn(booking);
        when(propertyRepository.save(any(Property.class))).thenReturn(property);

        // Act
        AccommodationBookingResponseDTO result = bookingService.payBooking(updateStatusRequest);

        // Assert
        assertNotNull(result);
        assertEquals(1, booking.getStatus()); // Status remains 1
        assertEquals(0, booking.getExtraPay()); // Extra pay is reset
        assertEquals(600000, property.getIncome()); // Income adds extra pay (500k + 100k)
        verify(bookingRepository, times(1)).save(any(AccommodationBooking.class));
        verify(propertyRepository, times(1)).save(any(Property.class));
    }

    @Test
    @DisplayName("Should throw exception when paying booking with invalid status")
    void testPayBooking_InvalidStatus() {
        // Arrange
        booking.setStatus(2); // Cancelled
        when(bookingRepository.findById(booking.getBookingID())).thenReturn(Optional.of(booking));

        // Act & Assert
        Exception exception = assertThrows(IllegalArgumentException.class, () -> 
            bookingService.payBooking(updateStatusRequest)
        );
        assertTrue(exception.getMessage().contains("cannot be paid"));
    }

    // --- Test Cancel Booking ---

    @Test
    @DisplayName("Should cancel booking (status 0) successfully")
    void testCancelBooking_Success_FromStatus0() {
        // Arrange
        booking.setStatus(0);
        property.setIncome(0);
        when(bookingRepository.findById(booking.getBookingID())).thenReturn(Optional.of(booking));
        when(bookingRepository.save(any())).thenReturn(booking);
        when(propertyRepository.save(any())).thenReturn(property);

        // Act
        AccommodationBookingResponseDTO result = bookingService.cancelBooking(updateStatusRequest);

        // Assert
        assertNotNull(result);
        assertEquals(2, booking.getStatus()); // Status changed to 2 (Cancelled)
        assertEquals(0, property.getIncome()); // Income remains 0
        verify(bookingRepository, times(1)).save(any());
        verify(propertyRepository, times(1)).save(any());
    }

    @Test
    @DisplayName("Should cancel booking (status 1) successfully")
    void testCancelBooking_Success_FromStatus1() {
        // Arrange
        booking.setStatus(1); // Payment Confirmed
        booking.setTotalPrice(500000);
        property.setIncome(500000); // Has income
        when(bookingRepository.findById(booking.getBookingID())).thenReturn(Optional.of(booking));
        when(bookingRepository.save(any())).thenReturn(booking);
        when(propertyRepository.save(any())).thenReturn(property);

        // Act
        AccommodationBookingResponseDTO result = bookingService.cancelBooking(updateStatusRequest);

        // Assert
        assertNotNull(result);
        assertEquals(2, booking.getStatus());
        assertEquals(0, property.getIncome()); // Income deducted
        verify(bookingRepository, times(1)).save(any());
        verify(propertyRepository, times(1)).save(any());
    }

    @Test
    @DisplayName("Should throw exception when cancelling booking with invalid status")
    void testCancelBooking_InvalidStatus() {
        // Arrange
        booking.setStatus(4); // Done
        when(bookingRepository.findById(booking.getBookingID())).thenReturn(Optional.of(booking));

        // Act & Assert
        Exception exception = assertThrows(IllegalArgumentException.class, () -> 
            bookingService.cancelBooking(updateStatusRequest)
        );
        assertTrue(exception.getMessage().contains("can be cancelled"));
    }

    // --- Test Refund Booking ---

    @Test
    @DisplayName("Should refund booking successfully")
    void testRefundBooking_Success() {
        // Arrange
        booking.setStatus(3); // Request Refund
        booking.setRefund(100000);
        property.setIncome(500000);
        when(bookingRepository.findById(booking.getBookingID())).thenReturn(Optional.of(booking));
        when(bookingRepository.save(any())).thenReturn(booking);
        when(propertyRepository.save(any())).thenReturn(property);

        // Act
        AccommodationBookingResponseDTO result = bookingService.refundBooking(updateStatusRequest);

        // Assert
        assertNotNull(result);
        assertEquals(4, booking.getStatus()); // Status changed to 4 (Done)
        assertEquals(0, booking.getRefund()); // Refund reset
        assertEquals(400000, property.getIncome()); // Income deducted by refund
        verify(bookingRepository, times(1)).save(any());
        verify(propertyRepository, times(1)).save(any());
    }

    @Test
    @DisplayName("Should throw exception when refunding booking with invalid status")
    void testRefundBooking_InvalidStatus() {
        // Arrange
        booking.setStatus(1); // Payment Confirmed
        booking.setRefund(100000);
        when(bookingRepository.findById(booking.getBookingID())).thenReturn(Optional.of(booking));

        // Act & Assert
        Exception exception = assertThrows(IllegalArgumentException.class, () -> 
            bookingService.refundBooking(updateStatusRequest)
        );
        assertTrue(exception.getMessage().contains("Request Refund"));
    }

    @Test
    @DisplayName("Should throw exception when refunding booking with no refund amount")
    void testRefundBooking_NoRefundAmount() {
        // Arrange
        booking.setStatus(3);
        booking.setRefund(0); // No refund
        when(bookingRepository.findById(booking.getBookingID())).thenReturn(Optional.of(booking));

        // Act & Assert
        Exception exception = assertThrows(IllegalArgumentException.class, () -> 
            bookingService.refundBooking(updateStatusRequest)
        );
        assertTrue(exception.getMessage().contains("No refund amount"));
    }

    // --- Test updateBookingStatuses (Cron Job) ---
    // We test this by calling getAllBookings, which triggers the update

    @Test
    @DisplayName("Should update status 1 (Confirmed) to 4 (Done) if check-in passed")
    void testUpdateBookingStatuses_ConfirmedToDone() {
        // Arrange
        booking.setStatus(1);
        booking.setCheckInDate(LocalDateTime.now().minusDays(2)); // Check-in was 2 days ago
        
        List<AccommodationBooking> bookingsToUpdate = Collections.singletonList(booking);
        when(bookingRepository.findBookingsNeedingStatusUpdate(any())).thenReturn(bookingsToUpdate);
        when(bookingRepository.findByStatusAndCheckInDateBefore(anyInt(), any())).thenReturn(Collections.emptyList());
        when(bookingRepository.findBookingsToCancel(any())).thenReturn(Collections.emptyList());
        when(bookingRepository.findAllByOrderByBookingIDDesc()).thenReturn(Collections.emptyList());

        // Act
        bookingService.getAllBookings(); // This triggers updateBookingStatuses

        // Assert
        assertEquals(4, booking.getStatus()); // Status should be updated to Done
        verify(bookingRepository, times(1)).save(booking);
    }

    @Test
    @DisplayName("Should update status 3 (Refund) to 4 (Done) if check-in passed")
    void testUpdateBookingStatuses_RefundToDone() {
        // Arrange
        booking.setStatus(3);
        booking.setRefund(100000);
        booking.setCheckInDate(LocalDateTime.now().minusDays(2));
        property.setIncome(500000);
        
        List<AccommodationBooking> bookingsToUpdate = Collections.singletonList(booking);
        when(bookingRepository.findBookingsNeedingStatusUpdate(any())).thenReturn(Collections.emptyList());
        
        // <-- PERBAIKAN 2: Menggunakan eq(3) dan any()
        when(bookingRepository.findByStatusAndCheckInDateBefore(eq(3), any(LocalDateTime.class))).thenReturn(bookingsToUpdate);
        
        when(bookingRepository.findBookingsToCancel(any())).thenReturn(Collections.emptyList());
        when(bookingRepository.findAllByOrderByBookingIDDesc()).thenReturn(Collections.emptyList());

        // Act
        bookingService.getAllBookings(); // Triggers update

        // Assert
        assertEquals(4, booking.getStatus()); // Status updated to Done
        assertEquals(0, booking.getRefund()); // Refund reset
        assertEquals(400000, property.getIncome()); // Income deducted
        verify(bookingRepository, times(1)).save(booking);
        verify(propertyRepository, times(1)).save(property);
    }

    @Test
    @DisplayName("Should update status 0 (Pending) to 2 (Cancelled) if check-in passed")
    void testUpdateBookingStatuses_PendingToCancelled() {
        // Arrange
        booking.setStatus(0);
        booking.setCheckInDate(LocalDateTime.now().minusDays(1)); // Check-in was yesterday
        
        List<AccommodationBooking> bookingsToCancel = Collections.singletonList(booking);
        when(bookingRepository.findBookingsNeedingStatusUpdate(any())).thenReturn(Collections.emptyList());
        when(bookingRepository.findByStatusAndCheckInDateBefore(anyInt(), any())).thenReturn(Collections.emptyList());
        when(bookingRepository.findBookingsToCancel(any())).thenReturn(bookingsToCancel);
        when(bookingRepository.findAllByOrderByBookingIDDesc()).thenReturn(Collections.emptyList());

        // Act
        bookingService.getAllBookings(); // Triggers update

        // Assert
        assertEquals(2, booking.getStatus()); // Status updated to Cancelled
        verify(bookingRepository, times(1)).save(booking);
        verify(propertyRepository, never()).save(any()); // No income change
    }

    // --- Test Revenue Chart ---

    @Test
    @DisplayName("Should get revenue chart successfully")
    void testGetRevenueChart_Success() {
        // Arrange
        int month = 10;
        int year = 2025;
        
        List<Property> properties = Collections.singletonList(property);
        when(propertyRepository.findAll()).thenReturn(properties);
        
        // Mock revenue data: [propertyID (UUID), propertyName, totalRevenue]
        Object[] revenueRow = new Object[]{property.getPropertyID(), property.getPropertyName(), 500000L};
        List<Object[]> revenueData = Collections.singletonList(revenueRow);
        when(bookingRepository.getRevenueByPropertyPerMonth(month, year)).thenReturn(revenueData);

        // Act
        BookingChartResponseDTO result = bookingService.getRevenueChart(month, year);

        // Assert
        assertNotNull(result);
        assertEquals(month, result.getMonth());
        assertEquals(year, result.getYear());
        assertEquals(500000L, result.getTotalRevenue());
        assertEquals(1, result.getPropertyRevenues().size());
        assertEquals(property.getPropertyName(), result.getPropertyRevenues().get(0).getPropertyName());
        assertEquals(500000L, result.getPropertyRevenues().get(0).getRevenue());
    }

    @Test
    @DisplayName("Should get revenue chart with null dates (defaulting to current)")
    void testGetRevenueChart_NullDates_DefaultsToCurrent() {
        // Arrange
        int currentMonth = LocalDateTime.now().getMonthValue();
        int currentYear = LocalDateTime.now().getYear();

        when(propertyRepository.findAll()).thenReturn(Collections.emptyList());
        when(bookingRepository.getRevenueByPropertyPerMonth(currentMonth, currentYear)).thenReturn(Collections.emptyList());

        // Act
        BookingChartResponseDTO result = bookingService.getRevenueChart(null, null);

        // Assert
        assertNotNull(result);
        assertEquals(currentMonth, result.getMonth());
        assertEquals(currentYear, result.getYear());
        assertEquals(0L, result.getTotalRevenue());
        verify(bookingRepository, times(1)).getRevenueByPropertyPerMonth(currentMonth, currentYear);
    }


    // --- Test Count All Bookings ---

    @Test
    @DisplayName("Should count all bookings successfully")
    void testCountAllBookings() {
        // Arrange
        when(bookingRepository.count()).thenReturn(5L);

        // Act
        long result = bookingService.countAllBookings();

        // Assert
        assertEquals(5L, result);
        verify(bookingRepository, times(1)).count();
    }
}