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
public class TicketMessageResponseDTO {
    
    private UUID messageId;
    private UUID ticketId;
    private UUID senderId;
    private String senderName;
    private String senderRole;
    private String messageBody;
    private LocalDateTime createdAt;
}
