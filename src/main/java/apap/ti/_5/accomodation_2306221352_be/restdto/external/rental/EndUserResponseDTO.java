package apap.ti._5.accomodation_2306221352_be.restdto.external.rental;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.UUID;

@AllArgsConstructor
@NoArgsConstructor
@Builder
@Data
public class EndUserResponseDTO {
    private UUID id;
    private String username;
    private String roleName;
    private String name;
    private String email;
    private Boolean gender;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private Boolean isDeleted;

    private Double saldo;
}