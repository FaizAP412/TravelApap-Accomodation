package apap.ti._5.accomodation_2306221352_be.restdto.external;

import lombok.Data;
import java.time.LocalDateTime;
import java.util.UUID;

@Data
public class RentalBookingDTO {
    private UUID bookingId;
    private UUID customerId;
    private String customerName;
    private UUID vehicleId;
    private String vehicleName;
    private LocalDateTime startDate;
    private LocalDateTime endDate;
    private Integer totalPrice;
    private Integer status;
    private String statusLabel;
}
