package apap.ti._5.accomodation_2306221352_be.restservice;

import apap.ti._5.accomodation_2306221352_be.model.AccommodationBooking;
import apap.ti._5.accomodation_2306221352_be.model.Room;
import apap.ti._5.accomodation_2306221352_be.repository.AccommodationBookingRepository;
import apap.ti._5.accomodation_2306221352_be.repository.RoomRepository;
import apap.ti._5.accomodation_2306221352_be.restdto.request.accomodationbooking.CreateAccomodationBookingRequestDTO;
import apap.ti._5.accomodation_2306221352_be.restdto.response.accomodationbooking.AccommodationBookingResponseDTO;
import lombok.RequiredArgsConstructor;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AccommodationBookingRestServiceImpl implements AccommodationBookingRestService {

    @Autowired
    private AccommodationBookingRepository bookingRepository;

    @Autowired
    private RoomRepository roomRepository;

    public long countAllBookings() {
        return bookingRepository.count();
    }

    @Override
    public List<AccommodationBookingResponseDTO> getAllBookings() {
        // Update statuses before fetching
        updateBookingStatuses();
        
        List<AccommodationBooking> bookings = bookingRepository.findAllByDeletedAtIsNullOrderByBookingIDDesc();
        return bookings.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Override
    public List<AccommodationBookingResponseDTO> getAllBookingsWithFilter(Integer status, String searchTerm) {
        // Update statuses before fetching
        updateBookingStatuses();
        
        List<AccommodationBooking> bookings;
        
        if (status != null && searchTerm != null && !searchTerm.trim().isEmpty()) {
            // Both filters applied
            bookings = bookingRepository.findByStatusAndSearchTerm(status, searchTerm.trim());
        } else if (status != null) {
            // Only status filter
            bookings = bookingRepository.findAllByStatusAndDeletedAtIsNullOrderByBookingIDDesc(status);
        } else if (searchTerm != null && !searchTerm.trim().isEmpty()) {
            // Only search term filter
            bookings = bookingRepository.findByPropertyNameOrRoomNumber(searchTerm.trim());
        } else {
            // No filters
            bookings = bookingRepository.findAllByDeletedAtIsNullOrderByBookingIDDesc();
        }
        
        return bookings.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Override
    public AccommodationBookingResponseDTO getBookingByID(String id) {
        AccommodationBooking booking = bookingRepository.findById(id)
                .orElse(null);
        return booking != null ? convertToDetailDTO(booking) : null;
    }

    @Override
    public AccommodationBookingResponseDTO createNewBooking(CreateAccomodationBookingRequestDTO bookingRequest) {
        Room room = roomRepository.findById(bookingRequest.getRoomID()).orElse(null);
        if (room == null) {
            throw new IllegalArgumentException("Room not found with ID: " + bookingRequest.getRoomID());
        }

        // Parse dates dengan format constant
        LocalDate checkInDateParsed = LocalDate.parse(bookingRequest.getCheckInDate());
        LocalDate checkOutDateParsed = LocalDate.parse(bookingRequest.getCheckOutDate());
        LocalDateTime checkInDateTime = checkInDateParsed.atTime(14, 0, 0); // 14:00
        LocalDateTime checkOutDateTime = checkOutDateParsed.atTime(12, 0, 0); // 12:00

        // Validasi check-out tidak boleh lebih awal dari check-in
        if (checkOutDateTime.isBefore(checkInDateTime) || checkOutDateTime.isEqual(checkInDateTime)) {
            throw new IllegalArgumentException("Check-out date must be after check-in date. Minimum 1 day booking required");
        }

        // Validasi check-in tidak boleh sebelum hari ini
        LocalDateTime now = LocalDateTime.now();
        if (checkInDateTime.isBefore(now)) {
            throw new IllegalArgumentException("Check-in date cannot be in the past");
        }

        // Validasi tidak ada conflict dengan booking lain
        List<AccommodationBooking> conflicts = bookingRepository.findConflictingBookings(
            bookingRequest.getRoomID(),
            checkInDateTime,
            checkOutDateTime
        );
        if (!conflicts.isEmpty()) {
            throw new IllegalArgumentException("Room is already booked during this period");
        }

        // Validasi tidak ada conflict dengan jadwal maintenance
        if (room.getMaintenanceStart() != null && room.getMaintenanceEnd() != null) {
            if ((checkInDateTime.isBefore(room.getMaintenanceEnd()) && checkOutDateTime.isAfter(room.getMaintenanceStart()))) {
                throw new IllegalArgumentException("Room is under maintenance during this period");
            }
        }

        // Validasi capacity tidak boleh melebihi room type capacity
        if (bookingRequest.getCapacity() > room.getRoomType().getCapacity()) {
            throw new IllegalArgumentException("Capacity exceeds room type maximum capacity of " + room.getRoomType().getCapacity());
        }

        // Hitung total days
        int totalDays = (int) java.time.temporal.ChronoUnit.DAYS.between(checkInDateParsed, checkOutDateParsed);

        // Hitung total price
        long pricePerDay = room.getRoomType().getPrice();
        long totalPrice = pricePerDay * totalDays;
        if (bookingRequest.getIsBreakfast()) {
            totalPrice += 50000L * totalDays; // Add Rp50.000 per day for breakfast
        }

        // Generate booking ID
        String bookingID = generateBookingID(bookingRequest.getRoomID(), checkInDateTime);

        // Create booking
        AccommodationBooking booking = AccommodationBooking.builder()
                .bookingID(bookingID)
                .checkInDate(checkInDateTime)
                .checkOutDate(checkOutDateTime)
                .totalDays(totalDays)
                .totalPrice(totalPrice)
                .status(0) // Waiting for Payment
                .customerID(bookingRequest.getCustomerID())
                .customerName(bookingRequest.getCustomerName())
                .customerEmail(bookingRequest.getCustomerEmail())
                .customerPhone(bookingRequest.getCustomerPhone())
                .isBreakfast(bookingRequest.getIsBreakfast())
                .capacity(bookingRequest.getCapacity())
                .room(room)
                .build();

        AccommodationBooking savedBooking = bookingRepository.save(booking);

        return convertToDetailDTO(savedBooking);
    }

    @Override
    public void updateBookingStatuses() {
        LocalDateTime now = LocalDateTime.now();
        
        // 1. Update Confirmed bookings (status=1) to Done (status=2) if check-in date has passed
        List<AccommodationBooking> confirmedBookings = bookingRepository.findBookingsNeedingStatusUpdate(now);
        for (AccommodationBooking booking : confirmedBookings) {
            if (booking.getStatus() == 1) {
                booking.setStatus(2); // Set to Done
                booking.setUpdatedAt(LocalDateTime.now());
                bookingRepository.save(booking);
            }
        }
        
        // 2. Cancel bookings with status 0 (Pending) or 3 (already cancelled but not processed)
        //    if check-in date has passed
        List<AccommodationBooking> bookingsToCancel = bookingRepository.findBookingsToCancel(now);
        for (AccommodationBooking booking : bookingsToCancel) {
            if (booking.getStatus() == 0 || booking.getStatus() == 3) {
                booking.setStatus(3); // Set to Cancelled
                booking.setUpdatedAt(LocalDateTime.now());
                booking.setDeletedAt(LocalDateTime.now()); // Soft delete
                bookingRepository.save(booking);
            }
        }
    }

    private String generateBookingID(String roomID, LocalDateTime bookingDateTime) {
        // Extract last 7 digits from room ID
        // Example: APT-0000-004-101 -> 004-101
        String roomIDPart = roomID.substring(Math.max(0, roomID.length() - 7));
        
        // Format: BOOK-004-101-2025-10-24-10:38:12
        String dateTimePart = String.format(
            "%d-%02d-%02d-%02d:%02d:%02d",
            bookingDateTime.getYear(),
            bookingDateTime.getMonthValue(),
            bookingDateTime.getDayOfMonth(),
            bookingDateTime.getHour(),
            bookingDateTime.getMinute(),
            bookingDateTime.getSecond()
        );
        
        return "BOOK-" + roomIDPart + "-" + dateTimePart;
    }

    private AccommodationBookingResponseDTO convertToDTO(AccommodationBooking booking) {
        String propertyName = booking.getRoom().getRoomType().getProperty().getPropertyName();
        String propertyID = booking.getRoom().getRoomType().getProperty().getPropertyID();
        String roomNumber = booking.getRoom().getRoomNumber();
        String roomID = booking.getRoom().getRoomID();
        
        return AccommodationBookingResponseDTO.builder()
                .bookingID(booking.getBookingID())
                .propertyName(propertyName)
                .propertyID(propertyID)
                .roomNumber(roomNumber)
                .roomID(roomID)
                .checkInDate(booking.getCheckInDate())
                .checkOutDate(booking.getCheckOutDate())
                .totalPrice(booking.getTotalPrice())
                .status(booking.getStatus())
                .createdDate(booking.getCreatedDate())
                .build();
    }

    private AccommodationBookingResponseDTO convertToDetailDTO(AccommodationBooking booking) {
        return AccommodationBookingResponseDTO.builder()
                .bookingID(booking.getBookingID())
                .checkInDate(booking.getCheckInDate())
                .checkOutDate(booking.getCheckOutDate())
                .totalDays(booking.getTotalDays())
                .totalPrice(booking.getTotalPrice())
                .status(booking.getStatus())
                .customerID(booking.getCustomerID())
                .customerName(booking.getCustomerName())
                .customerEmail(booking.getCustomerEmail())
                .customerPhone(booking.getCustomerPhone())
                .isBreakfast(booking.isBreakfast())
                .refund(booking.getRefund())
                .extraPay(booking.getExtraPay())
                .capacity(booking.getCapacity())
                .roomID(booking.getRoom().getRoomID())
                .roomNumber(booking.getRoom().getRoomNumber())
                .roomTypeName(booking.getRoom().getRoomType().getName())
                .propertyID(booking.getRoom().getRoomType().getProperty().getPropertyID())
                .propertyName(booking.getRoom().getRoomType().getProperty().getPropertyName())
                .createdDate(booking.getCreatedDate())
                .updatedAt(booking.getUpdatedAt())
                .build();
    }
}