package apap.ti._5.accomodation_2306221352_be.restdto.external;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class BillCreateRequestDTO {
    private String customerId;
    private String serviceName;        // Harus "Accommodation"
    private String serviceReferenceId; // ID Booking
    private String description;
    private Long amount;
}
