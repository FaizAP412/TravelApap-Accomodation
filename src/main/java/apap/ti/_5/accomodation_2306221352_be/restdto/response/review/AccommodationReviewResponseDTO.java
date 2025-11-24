package apap.ti._5.accomodation_2306221352_be.restdto.response.review;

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
public class AccommodationReviewResponseDTO {
    
    private UUID reviewId;
    private String accommodationBookingId;
    private UUID customerId;
    private String customerName;
    private String propertyId;
    private String propertyName;
    private double overallRating;
    private int cleanlinessRating;
    private int locationRating;
    private int accuracyRating;
    private int valueRating;
    private String comment;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
