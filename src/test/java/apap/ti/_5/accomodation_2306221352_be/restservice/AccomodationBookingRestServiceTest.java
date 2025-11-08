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
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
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

    @InjectMocks
    private AccommodationBookingRestServiceImpl bookingService;

    private Property property;
    private RoomType roomType;
    private Room room;
    private AccommodationBooking booking;
    private CreateAccomodationBookingRequestDTO createBookingRequest;
    private UpdateAccomodationBookingRequestDTO updateBookingRequest;
    private UpdateBookingStatusRequestDTO updateStatusRequest;
    private UUID customerId;

    @BeforeEach
    void setUp() {
        customerId = UUID.randomUUID();

        // Setup Property
        property = Property.builder()
                .propertyID("APT-1234-001")
                .propertyName("Test Apartment")
                .income(0)
                .build();

        // Setup RoomType
        roomType = RoomType.builder()
                .roomTypeID("RT-001")
                .name("Deluxe")
                .price(500000)
                .capacity(2)
                .property(property)
                .build();

        // Setup Room
        room = Room.builder()
                .roomID("APT-1234-001-101")
                .roomNumber("101")
                .roomType(roomType)
                .maintenanceStart(null)
                .maintenanceEnd(null)
                .build();

        // Setup AccommodationBooking
        booking = AccommodationBooking.builder()
                .bookingID("BOOK-001-101-2025-12-01-14:00:00")
                .checkInDate(LocalDateTime.of(2025, 12, 1, 14, 0))
                .checkOutDate(LocalDateTime.of(2025, 12, 2, 12, 0))
                .totalDays(1)
                .totalPrice(500000)
                .status(0)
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

        // Setup CreateAccomodationBookingRequestDTO
        createBookingRequest = CreateAccomodationBookingRequestDTO.builder()
                .roomID("APT-1234-001-101")
                .checkInDate("2025-12-01")
                .checkOutDate("2025-12-02")
                .customerID(customerId)
                .customerName("John Doe")
                .customerEmail("john@example.com")
                .customerPhone("08123456789")
                .isBreakfast(false)
                .capacity(2)
                .build();

        // Setup UpdateAccomodationBookingRequestDTO
        updateBookingRequest = UpdateAccomodationBookingRequestDTO.builder()
                .bookingID("BOOK-001-101-2025-12-01-14:00:00")
                .roomID("APT-1234-001-101")
                .checkInDate(LocalDate.of(2025, 12, 1))
                .checkOutDate(LocalDate.of(2025, 12, 3))
                .customerID(customerId)
                .isBreakfast(true)
                .capacity(2)
                .build();

        // Setup UpdateBookingStatusRequestDTO
        updateStatusRequest = UpdateBookingStatusRequestDTO.builder()
                .bookingID("BOOK-001-101-2025-12-01-14:00:00")
                .build();
    }

    @Test
    @DisplayName("Should retrieve all bookings successfully")
    void testGetAllBookings_Success() {
        // Arrange
        List<AccommodationBooking> bookings = new ArrayList<>();
        bookings.add(booking);
        when(bookingRepository.findAllByOrderByBookingIDDesc()).thenReturn(bookings);

        // Act
        List<AccommodationBookingResponseDTO> result = bookingService.getAllBookings();

        // Assert
        assertNotNull(result);
        assertEquals(1, result.size());
        verify(bookingRepository, times(1)).findAllByOrderByBookingIDDesc();
    }

    @Test
    @DisplayName("Should retrieve all bookings with status filter")
    void testGetAllBookingsWithFilter_StatusOnly() {
        // Arrange
        List<AccommodationBooking> bookings = new ArrayList<>();
        bookings.add(booking);
        when(bookingRepository.findAllByStatusOrderByBookingIDDesc(0)).thenReturn(bookings);

        // Act
        List<AccommodationBookingResponseDTO> result = bookingService.getAllBookingsWithFilter(0, null);

        // Assert
        assertNotNull(result);
        assertEquals(1, result.size());
        verify(bookingRepository, times(1)).findAllByStatusOrderByBookingIDDesc(0);
    }

    @Test
    @DisplayName("Should retrieve all bookings with search term filter")
    void testGetAllBookingsWithFilter_SearchTermOnly() {
        // Arrange
        List<AccommodationBooking> bookings = new ArrayList<>();
        bookings.add(booking);
        when(bookingRepository.findByPropertyNameOrRoomNumberAllBookings("Test")).thenReturn(bookings);

        // Act
        List<AccommodationBookingResponseDTO> result = bookingService.getAllBookingsWithFilter(null, "Test");

        // Assert
        assertNotNull(result);
        assertEquals(1, result.size());
        verify(bookingRepository, times(1)).findByPropertyNameOrRoomNumberAllBookings("Test");
    }

    @Test
    @DisplayName("Should retrieve booking by ID successfully")
    void testGetBookingByID_Success() {
        // Arrange
        when(bookingRepository.findById("BOOK-001-101-2025-12-01-14:00:00"))
                .thenReturn(Optional.of(booking));

        // Act
        AccommodationBookingResponseDTO result = bookingService.getBookingByID("BOOK-001-101-2025-12-01-14:00:00");

        // Assert
        assertNotNull(result);
        assertEquals("BOOK-001-101-2025-12-01-14:00:00", result.getBookingID());
        verify(bookingRepository, times(1)).findById("BOOK-001-101-2025-12-01-14:00:00");
    }

    @Test
    @DisplayName("Should return null when booking not found")
    void testGetBookingByID_NotFound() {
        // Arrange
        when(bookingRepository.findById("INVALID")).thenReturn(Optional.empty());

        // Act
        AccommodationBookingResponseDTO result = bookingService.getBookingByID("INVALID");

        // Assert
        assertNull(result);
        verify(bookingRepository, times(1)).findById("INVALID");
    }

    @Test
    @DisplayName("Should create booking successfully")
    void testCreateBooking_Success() {
        // Arrange
        when(roomRepository.findById("APT-1234-001-101")).thenReturn(Optional.of(room));
        when(bookingRepository.findConflictingBookings(anyString(), any(), any())).thenReturn(new ArrayList<>());
        when(bookingRepository.save(any())).thenReturn(booking);

        // Act
        AccommodationBookingResponseDTO result = bookingService.createNewBooking(createBookingRequest);

        // Assert
        assertNotNull(result);
        assertEquals("BOOK-001-101-2025-12-01-14:00:00", result.getBookingID());
        verify(roomRepository, times(1)).findById("APT-1234-001-101");
        verify(bookingRepository, times(1)).save(any());
    }

    @Test
    @DisplayName("Should throw exception when room not found")
    void testCreateBooking_RoomNotFound() {
        // Arrange
        when(roomRepository.findById("INVALID")).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(IllegalArgumentException.class, () -> {
            createBookingRequest.setRoomID("INVALID");
            bookingService.createNewBooking(createBookingRequest);
        });

        verify(roomRepository, times(1)).findById("INVALID");
    }

    @Test
    @DisplayName("Should throw exception when check-out date is before check-in date")
    void testCreateBooking_InvalidDates() {
        // Arrange
        when(roomRepository.findById("APT-1234-001-101")).thenReturn(Optional.of(room));
        createBookingRequest.setCheckInDate("2025-12-02");
        createBookingRequest.setCheckOutDate("2025-12-01");

        // Act & Assert
        assertThrows(IllegalArgumentException.class, () -> 
            bookingService.createNewBooking(createBookingRequest)
        );

        verify(roomRepository, times(1)).findById("APT-1234-001-101");
    }

    @Test
    @DisplayName("Should throw exception when room is already booked")
    void testCreateBooking_RoomAlreadyBooked() {
        // Arrange
        when(roomRepository.findById("APT-1234-001-101")).thenReturn(Optional.of(room));
        List<AccommodationBooking> conflicts = new ArrayList<>();
        conflicts.add(booking);
        when(bookingRepository.findConflictingBookings(anyString(), any(), any())).thenReturn(conflicts);

        // Act & Assert
        assertThrows(IllegalArgumentException.class, () -> 
            bookingService.createNewBooking(createBookingRequest)
        );

        verify(bookingRepository, times(1)).findConflictingBookings(anyString(), any(), any());
    }

    @Test
    @DisplayName("Should throw exception when capacity exceeds room type capacity")
    void testCreateBooking_ExceedsCapacity() {
        // Arrange
        when(roomRepository.findById("APT-1234-001-101")).thenReturn(Optional.of(room));
        createBookingRequest.setCapacity(5);
        when(bookingRepository.findConflictingBookings(anyString(), any(), any())).thenReturn(new ArrayList<>());

        // Act & Assert
        assertThrows(IllegalArgumentException.class, () -> 
            bookingService.createNewBooking(createBookingRequest)
        );

        verify(roomRepository, times(1)).findById("APT-1234-001-101");
    }

    @Test
    @DisplayName("Should update booking successfully")
    void testUpdateBooking_Success() {
        // Arrange
        when(bookingRepository.findById("BOOK-001-101-2025-12-01-14:00:00")).thenReturn(Optional.of(booking));
        when(roomRepository.findById("APT-1234-001-101")).thenReturn(Optional.of(room));
        when(bookingRepository.findConflictingBookings(anyString(), any(), any())).thenReturn(new ArrayList<>());
        when(bookingRepository.save(any())).thenReturn(booking);

        // Act
        AccommodationBookingResponseDTO result = bookingService.updateBooking(updateBookingRequest);

        // Assert
        assertNotNull(result);
        verify(bookingRepository, times(1)).findById("BOOK-001-101-2025-12-01-14:00:00");
        verify(bookingRepository, times(1)).save(any());
    }

    @Test
    @DisplayName("Should throw exception when updating non-existent booking")
    void testUpdateBooking_BookingNotFound() {
        // Arrange
        when(bookingRepository.findById("INVALID")).thenReturn(Optional.empty());

        // Act & Assert
        updateBookingRequest.setBookingID("INVALID");
        assertThrows(IllegalArgumentException.class, () -> 
            bookingService.updateBooking(updateBookingRequest)
        );

        verify(bookingRepository, times(1)).findById("INVALID");
    }

    @Test
    @DisplayName("Should pay booking successfully")
    void testPayBooking_Success() {
        // Arrange
        booking.setStatus(0);
        booking.setTotalPrice(500000);
        property.setIncome(0);
        when(bookingRepository.findById("BOOK-001-101-2025-12-01-14:00:00")).thenReturn(Optional.of(booking));
        when(bookingRepository.save(any())).thenReturn(booking);
        when(propertyRepository.save(any())).thenReturn(property);

        // Act
        AccommodationBookingResponseDTO result = bookingService.payBooking(updateStatusRequest);

        // Assert
        assertNotNull(result);
        assertEquals(1, booking.getStatus()); // Status should be changed to 1
        verify(bookingRepository, times(1)).findById("BOOK-001-101-2025-12-01-14:00:00");
        verify(bookingRepository, times(1)).save(any());
        verify(propertyRepository, times(1)).save(any());
    }

    @Test
    @DisplayName("Should throw exception when paying non-existent booking")
    void testPayBooking_BookingNotFound() {
        // Arrange
        when(bookingRepository.findById("INVALID")).thenReturn(Optional.empty());

        // Act & Assert
        updateStatusRequest.setBookingID("INVALID");
        assertThrows(IllegalArgumentException.class, () -> 
            bookingService.payBooking(updateStatusRequest)
        );

        verify(bookingRepository, times(1)).findById("INVALID");
    }

    @Test
    @DisplayName("Should cancel booking successfully")
    void testCancelBooking_Success() {
        // Arrange
        booking.setStatus(0);
        property.setIncome(0);
        when(bookingRepository.findById("BOOK-001-101-2025-12-01-14:00:00")).thenReturn(Optional.of(booking));
        when(bookingRepository.save(any())).thenReturn(booking);
        when(propertyRepository.save(any())).thenReturn(property);

        // Act
        AccommodationBookingResponseDTO result = bookingService.cancelBooking(updateStatusRequest);

        // Assert
        assertNotNull(result);
        assertEquals(2, booking.getStatus()); // Status should be changed to 2 (Cancelled)
        verify(bookingRepository, times(1)).findById("BOOK-001-101-2025-12-01-14:00:00");
        verify(bookingRepository, times(1)).save(any());
    }

    @Test
    @DisplayName("Should throw exception when cancelling non-existent booking")
    void testCancelBooking_BookingNotFound() {
        // Arrange
        when(bookingRepository.findById("INVALID")).thenReturn(Optional.empty());

        // Act & Assert
        updateStatusRequest.setBookingID("INVALID");
        assertThrows(IllegalArgumentException.class, () -> 
            bookingService.cancelBooking(updateStatusRequest)
        );

        verify(bookingRepository, times(1)).findById("INVALID");
    }

    @Test
    @DisplayName("Should refund booking successfully")
    void testRefundBooking_Success() {
        // Arrange
        booking.setStatus(3);
        booking.setRefund(100000);
        property.setIncome(500000);
        when(bookingRepository.findById("BOOK-001-101-2025-12-01-14:00:00")).thenReturn(Optional.of(booking));
        when(bookingRepository.save(any())).thenReturn(booking);
        when(propertyRepository.save(any())).thenReturn(property);

        // Act
        AccommodationBookingResponseDTO result = bookingService.refundBooking(updateStatusRequest);

        // Assert
        assertNotNull(result);
        assertEquals(4, booking.getStatus()); // Status should be changed to 4 (Done)
        assertEquals(0, booking.getRefund()); // Refund should be reset
        verify(bookingRepository, times(1)).findById("BOOK-001-101-2025-12-01-14:00:00");
        verify(bookingRepository, times(1)).save(any());
        verify(propertyRepository, times(1)).save(any());
    }

    @Test
    @DisplayName("Should throw exception when refunding non-existent booking")
    void testRefundBooking_BookingNotFound() {
        // Arrange
        when(bookingRepository.findById("INVALID")).thenReturn(Optional.empty());

        // Act & Assert
        updateStatusRequest.setBookingID("INVALID");
        assertThrows(IllegalArgumentException.class, () -> 
            bookingService.refundBooking(updateStatusRequest)
        );

        verify(bookingRepository, times(1)).findById("INVALID");
    }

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