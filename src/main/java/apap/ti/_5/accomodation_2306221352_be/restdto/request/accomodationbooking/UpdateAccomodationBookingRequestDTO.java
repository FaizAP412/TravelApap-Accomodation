package apap.ti._5.accomodation_2306221352_be.restdto.request.accomodationbooking;

import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UpdateAccomodationBookingRequestDTO {
    // Booking ID (immutable)
    @NotBlank(message = "Booking ID is required")
    private String bookingID;
    
    // Room Info (can change)
    @NotBlank(message = "Room ID is required")
    private String roomID;
    
    // Check-in and Check-out dates
    @NotNull(message = "Check-in date is required")
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate checkInDate;
    
    @NotNull(message = "Check-out date is required")
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate checkOutDate;

    // Customer Info (can change)
    @NotNull(message = "Customer ID is required")
    private UUID customerID;
    
    // Booking Details (can change)
    @NotNull(message = "Breakfast option is required")
    private Boolean isBreakfast;
    
    @NotNull(message = "Capacity is required")
    @Min(value = 1, message = "Capacity must be at least 1")
    private Integer capacity;
}