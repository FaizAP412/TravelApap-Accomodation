package apap.ti._5.accomodation_2306221352_be.restservice;

import apap.ti._5.accomodation_2306221352_be.model.AccommodationBooking;
import apap.ti._5.accomodation_2306221352_be.repository.AccommodationBookingRepository;
import apap.ti._5.accomodation_2306221352_be.restdto.response.accomodationbooking.AccommodationBookingResponseDTO;
import lombok.RequiredArgsConstructor;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AccommodationBookingRestServiceImpl implements AccommodationBookingRestService {

    @Autowired
    private AccommodationBookingRepository bookingRepository;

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