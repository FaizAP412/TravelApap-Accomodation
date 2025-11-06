package apap.ti._5.accomodation_2306221352_be.restdto.request.accomodationbooking;

import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CreateAccomodationBookingRequestDTO {
    // Room Info
    private String roomID;
    
    // Check-in and Check-out dates
    @NotNull(message = "Check-in date is required")
    @JsonFormat(pattern = "yyyy-MM-dd")
    private String checkInDate; // Will be converted to LocalDateTime with 14:00
    
    @NotNull(message = "Check-out date is required")
    @JsonFormat(pattern = "yyyy-MM-dd")
    private String checkOutDate; // Will be converted to LocalDateTime with 12:00
    
    // Customer Info
    @NotNull(message = "Customer ID is required")
    private UUID customerID;
    
    @NotBlank(message = "Customer name is required")
    private String customerName;
    
    @NotBlank(message = "Customer email is required")
    @Email(message = "Email should be valid")
    private String customerEmail;
    
    @NotBlank(message = "Customer phone is required")
    private String customerPhone;
    
    // Booking Details
    @NotNull(message = "Breakfast option is required")
    private Boolean isBreakfast;
    
    @NotNull(message = "Capacity is required")
    @Min(value = 1, message = "Capacity must be at least 1")
    private Integer capacity;
}