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
public class AddMessageRequestDTO {
    
    @NotNull(message = "Sender ID is required")
    private UUID senderId;
    
    @NotBlank(message = "Sender name is required")
    private String senderName;
    
    @NotBlank(message = "Sender role is required")
    private String senderRole;
    
    @NotBlank(message = "Message body is required")
    private String messageBody;
}
