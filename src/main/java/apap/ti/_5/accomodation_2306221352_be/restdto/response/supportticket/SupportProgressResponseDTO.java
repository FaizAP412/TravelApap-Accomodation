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
public class SupportProgressResponseDTO {
    
    private UUID progressId;
    private UUID ticketId;
    private String text;
    private String role;
    private UUID userId;
    private String userName;
    private LocalDateTime createdAt;
}
