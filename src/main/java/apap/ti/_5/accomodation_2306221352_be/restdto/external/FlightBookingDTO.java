package apap.ti._5.accomodation_2306221352_be.restdto.external;

import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * DTO untuk menerima response dari Flight-App GET /api/bookings/{id}
 * Struktur ini menyesuaikan dengan BookingDetailDTO dari flight-app
 */
@Setter
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FlightBookingDTO {
    // ===== BOOKING FIELDS =====
    private String id;
    private String contactEmail;
    private String contactPhone;
    private Integer passengerCount;

    /** 0=Unpaid, 1=Paid, 2=Cancelled */
    private Integer status;

    private Boolean isDeleted;
    private BigDecimal totalPrice;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    // ===== NESTED OBJECTS =====
    private FlightDTO flight;
    private ClassFlightDTO classFlight;
    private List<BookingPassengerDTO> bookingPassengers;

    // ==========================
    // ===== INNER DTOs =========
    // ==========================

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class FlightDTO {
        private String id;
        private String originAirportCode;
        private String destinationAirportCode;
        private LocalDateTime departureTime;
        private LocalDateTime arrivalTime;
        private String terminal;
        private String gate;
        private Integer baggageAllowance;
        private String status;
        private Boolean isDeleted;

        private AirlineDTO airline;
        private AirplaneDTO airplane;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class AirlineDTO {
        private String id;
        private String name;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class AirplaneDTO {
        private String id;
        private String model;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ClassFlightDTO {
        private Integer id;
        private String classType;
        private Integer seatCapacity;
        private Integer availableSeats;
        private BigDecimal price;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class BookingPassengerDTO {
        private PassengerDTO passenger;
        private SeatDTO seat;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class PassengerDTO {
        private String id;
        private String fullName;
        private LocalDateTime birthDate;
        private Integer gender;
        private String idPassport;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class SeatDTO {
        private Integer id;
        private String seatCode;
    }

    // ===== HELPER METHODS untuk Support Ticket =====
    
    /**
     * Get booking ID for support ticket
     */
    public String getBookingId() {
        return this.id;
    }

    /**
     * Get status as String for display
     */
    public String getStatusString() {
        if (status == null) return "Unknown";
        return switch (status) {
            case 0 -> "Unpaid";
            case 1 -> "Paid";
            case 2 -> "Cancelled";
            default -> "Unknown";
        };
    }

    /**
     * Get airline name from nested object
     */
    public String getAirlineName() {
        if (flight != null && flight.getAirline() != null) {
            return flight.getAirline().getName();
        }
        return null;
    }

    /**
     * Get flight route description
     */
    public String getFlightRoute() {
        if (flight != null) {
            return flight.getOriginAirportCode() + " → " + flight.getDestinationAirportCode();
        }
        return null;
    }

    /**
     * Get first passenger name (for display purposes)
     */
    public String getFirstPassengerName() {
        if (bookingPassengers != null && !bookingPassengers.isEmpty()) {
            BookingPassengerDTO first = bookingPassengers.get(0);
            if (first.getPassenger() != null) {
                return first.getPassenger().getFullName();
            }
        }
        return null;
    }
}
