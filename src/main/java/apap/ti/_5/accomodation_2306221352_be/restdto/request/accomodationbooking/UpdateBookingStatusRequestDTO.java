package apap.ti._5.accomodation_2306221352_be.restdto.request.accomodationbooking;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UpdateBookingStatusRequestDTO {
    @NotBlank(message = "Booking ID is required")
    private String bookingID;
    
    @NotBlank(message = "Action is required (pay, cancel, refund)")
    private String action; // pay, cancel, refund
}