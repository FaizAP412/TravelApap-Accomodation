package apap.ti._5.accomodation_2306221352_be.restservice;

import apap.ti._5.accomodation_2306221352_be.restdto.request.review.CreateAccommodationReviewRequestDTO;
import apap.ti._5.accomodation_2306221352_be.restdto.response.review.AccommodationReviewResponseDTO;

import java.util.List;
import java.util.UUID;

public interface AccommodationReviewRestService {
    
    List<AccommodationReviewResponseDTO> getReviewsByPropertyId(UUID propertyId);
    
    List<AccommodationReviewResponseDTO> getReviewsByCustomerId(UUID customerId);
    
    AccommodationReviewResponseDTO getReviewDetail(UUID reviewId);
    
    AccommodationReviewResponseDTO createReview(CreateAccommodationReviewRequestDTO request);
}
