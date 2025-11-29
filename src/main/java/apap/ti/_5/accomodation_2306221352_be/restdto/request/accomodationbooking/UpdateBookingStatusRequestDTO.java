package apap.ti._5.accomodation_2306221352_be.restdto.request.accomodationbooking;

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
public class UpdateBookingStatusRequestDTO {
    @NotNull(message = "Booking ID is required")
    private UUID bookingID;
}