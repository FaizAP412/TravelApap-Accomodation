package apap.ti._5.accomodation_2306221352_be.restdto.external.rental;
import java.util.Date;
import java.util.UUID;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RentalAddOnResponseDTO {
    private UUID id;
    private String name;
    private double price;
    private Date createdAt;
    private Date updatedAt;
}