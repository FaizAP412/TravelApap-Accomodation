package apap.ti._5.accomodation_2306221352_be.restdto.response.supportticket;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SupportTicketResponseDTO {
    
    private UUID ticketId;
    private UUID userId;
    private String userName;
    private String subject;
    private String description;
    private int status;
    private String statusLabel;
    private String externalServiceSource;
    private String externalBookingId;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
