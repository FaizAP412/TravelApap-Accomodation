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
public class AddProgressRequestDTO {
    
    @NotBlank(message = "Progress text is required")
    private String text;
    
    @NotBlank(message = "Role is required")
    private String role;
    
    @NotNull(message = "User ID is required")
    private UUID userId;
    
    @NotBlank(message = "User name is required")
    private String userName;
}
