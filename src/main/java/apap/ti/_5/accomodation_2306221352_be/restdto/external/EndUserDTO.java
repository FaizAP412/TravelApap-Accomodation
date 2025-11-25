package apap.ti._5.accomodation_2306221352_be.restdto.external;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EndUserDTO {
    private UUID id;
    private String username;
    private String name;
    private String email;
    private Boolean gender;
    private String roleName;
    private Boolean isDeleted;
}
