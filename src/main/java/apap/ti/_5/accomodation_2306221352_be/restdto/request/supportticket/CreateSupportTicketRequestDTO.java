package apap.ti._5.accomodation_2306221352_be.restdto.request.supportticket;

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
public class CreateSupportTicketRequestDTO {
    
    @NotNull(message = "User ID is required")
    private UUID userId;
    
    @NotBlank(message = "User name is required")
    private String userName;
    
    @NotBlank(message = "Subject is required")
    private String subject;
    
    private String description;
    
    @NotBlank(message = "External service source is required")
    private String externalServiceSource;
    
    @NotBlank(message = "External booking ID is required")
    private String externalBookingId;
}
