package apap.ti._5.accomodation_2306221352_be.restdto.external.rental;

import java.time.LocalDateTime;
import java.util.Date;
import java.util.List;


import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RentalBookingDTO {
    
    private String id;
    private VehicleResponseDTO vehicle;
    private EndUserResponseDTO customer;
    private LocalDateTime pickUpTime;
    private LocalDateTime dropOffTime;
    private String pickUpLocation;
    private String dropOffLocation;
    private int capacityNeeded;
    private TransmissionType transmissionNeeded;
    private double totalPrice;
    private boolean includeDriver;
    private BookingStatusType status;
    private List<RentalAddOnResponseDTO> listOfAddOns;
    private Date createdAt;
    private Date updatedAt;

}
