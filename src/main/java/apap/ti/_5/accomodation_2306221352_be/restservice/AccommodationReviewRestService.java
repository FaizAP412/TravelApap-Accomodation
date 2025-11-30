package apap.ti._5.accomodation_2306221352_be.restservice;

import apap.ti._5.accomodation_2306221352_be.restdto.request.review.CreateAccommodationReviewRequestDTO;
import apap.ti._5.accomodation_2306221352_be.restdto.response.review.AccommodationReviewResponseDTO;

import java.util.List;
import java.util.UUID;

/**
 * Service interface for managing accommodation review operations.
 * <p>
 * Provides methods for creating and retrieving customer reviews
 * for accommodation bookings. Each review includes category ratings
 * for cleanliness, location, accuracy, and value.
 * </p>
 * 
 * <h2>Review Rating Scale:</h2>
 * <ul>
 *   <li>Category ratings (1-5 scale)</li>
 *   <li>Overall rating calculated as average</li>
 * </ul>
 * 
 * @author APAP Team 5
 * @version 1.0.0
 * @see AccommodationReviewRestServiceImpl
 */
public interface AccommodationReviewRestService {
    
    /**
     * Retrieves all reviews for a specific property.
     * 
     * @param propertyId the property UUID
     * @return list of reviews for the property
     */
    List<AccommodationReviewResponseDTO> getReviewsByPropertyId(UUID propertyId);
    
    /**
     * Retrieves all reviews written by a specific customer.
     * 
     * @param customerId the customer UUID
     * @return list of reviews by the customer
     */
    List<AccommodationReviewResponseDTO> getReviewsByCustomerId(UUID customerId);
    
    /**
     * Retrieves detailed information for a specific review.
     * 
     * @param reviewId the review UUID
     * @return review details or null if not found
     */
    AccommodationReviewResponseDTO getReviewDetail(UUID reviewId);
    
    /**
     * Creates a new review for a completed booking.
     * Only completed bookings (status=4) can be reviewed.
     * 
     * @param request the review creation request data
     * @return the created review details
     */
    AccommodationReviewResponseDTO createReview(CreateAccommodationReviewRequestDTO request);
}
