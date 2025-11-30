package apap.ti._5.accomodation_2306221352_be.restdto.response.supportticket;

import apap.ti._5.accomodation_2306221352_be.restdto.external.rental.RentalBookingDTO;
import apap.ti._5.accomodation_2306221352_be.restdto.response.accomodationbooking.AccommodationBookingResponseDTO;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SupportTicketDetailResponseDTO {
    
    private UUID ticketId;
    private UUID userId;
    private String userName;
    private String subject;
    private String description;
    private int status;
    private String statusLabel;
    private String externalServiceSource;
    private String externalBookingId;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    
    // Related booking info
    private AccommodationBookingResponseDTO accommodationBookingInfo;
    private RentalBookingDTO rentalBookingInfo;
    private apap.ti._5.accomodation_2306221352_be.restdto.external.TourPackageDTO tourPackageInfo;
    private apap.ti._5.accomodation_2306221352_be.restdto.external.FlightBookingDTO flightBookingInfo;
    private apap.ti._5.accomodation_2306221352_be.restdto.external.InsurancePolicyDTO insurancePolicyInfo;
    private String bookingInfoMessage;
    
    // Messages and progress
    private List<TicketMessageResponseDTO> messages;
    private List<SupportProgressResponseDTO> progressList;
}
