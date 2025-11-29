package apap.ti._5.accomodation_2306221352_be.restdto.request.review;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CreateAccommodationReviewRequestDTO {
    
    @NotBlank(message = "Accommodation booking ID is required")
    private UUID accommodationBookingId;
    
    @Min(value = 1, message = "Cleanliness rating must be between 1 and 5")
    @Max(value = 5, message = "Cleanliness rating must be between 1 and 5")
    private int cleanlinessRating;
    
    @Min(value = 1, message = "Location rating must be between 1 and 5")
    @Max(value = 5, message = "Location rating must be between 1 and 5")
    private int locationRating;
    
    @Min(value = 1, message = "Accuracy rating must be between 1 and 5")
    @Max(value = 5, message = "Accuracy rating must be between 1 and 5")
    private int accuracyRating;
    
    @Min(value = 1, message = "Value rating must be between 1 and 5")
    @Max(value = 5, message = "Value rating must be between 1 and 5")
    private int valueRating;
    
    private String comment;
}
