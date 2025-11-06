package apap.ti._5.accomodation_2306221352_be.restdto.response.accomodationbooking;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AccommodationBookingResponseDTO {
    private String bookingID;
    
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    private LocalDateTime checkInDate;
    
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    private LocalDateTime checkOutDate;
    
    private Integer totalDays;
    private Long totalPrice;
    private Integer status;
    
    private UUID customerID;
    private String customerName;
    private String customerEmail;
    private String customerPhone;
    
    private Boolean isBreakfast;
    private Long refund;
    private Long extraPay;
    private Integer capacity;
    
    private String roomID;
    private String roomNumber;
    private String roomTypeName;
    private String propertyID;
    private String propertyName;
    
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    private LocalDateTime createdDate;
    
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    private LocalDateTime updatedAt;
}