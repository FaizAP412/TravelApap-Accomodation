package apap.ti._5.accomodation_2306221352_be.restdto.response.property;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PropertyRevenueResponseDTO {
    private UUID propertyID;
    private String propertyName;
    private Long revenue;
}
