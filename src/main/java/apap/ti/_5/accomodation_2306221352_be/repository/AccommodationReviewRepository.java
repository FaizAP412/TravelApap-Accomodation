package apap.ti._5.accomodation_2306221352_be.repository;

import apap.ti._5.accomodation_2306221352_be.model.AccommodationReview;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Repository interface for AccommodationReview entity database operations.
 * <p>
 * Provides CRUD operations and custom queries for review management,
 * including rating calculations and property review statistics.
 * </p>
 * 
 * <h2>Review Constraints:</h2>
 * <ul>
 *   <li>One review per booking (unique constraint on booking_id)</li>
 *   <li>Reviews can only be created for completed bookings (status = 4)</li>
 * </ul>
 * 
 * @author APAP Team 5
 * @version 1.0.0
 * @see AccommodationReview
 */
@Repository
public interface AccommodationReviewRepository extends JpaRepository<AccommodationReview, UUID> {
    
    /**
     * Finds all reviews for a property ordered by creation date descending.
     * 
     * @param propertyId the property UUID
     * @return list of reviews for the property, newest first
     */
    List<AccommodationReview> findByPropertyIdOrderByCreatedAtDesc(UUID propertyId);
    
    /**
     * Finds all reviews by a customer ordered by creation date descending.
     * 
     * @param customerId the customer UUID
     * @return list of reviews by the customer, newest first
     */
    List<AccommodationReview> findByCustomerIdOrderByCreatedAtDesc(UUID customerId);
    
    /**
     * Finds a review by its associated booking ID.
     * 
     * @param bookingId the booking UUID
     * @return the review if found
     */
    Optional<AccommodationReview> findByAccommodationBookingBookingID(UUID bookingId);
    
    /**
     * Checks if a review exists for a booking.
     * 
     * @param bookingId the booking UUID
     * @return true if a review exists, false otherwise
     */
    boolean existsByAccommodationBookingBookingID(UUID bookingId);
    
    /**
     * Calculates the average overall rating for a property.
     * 
     * @param propertyId the property UUID
     * @return average rating (1.0 to 5.0), or null if no reviews
     */
    @Query("SELECT AVG(ar.overallRating) FROM AccommodationReview ar WHERE ar.propertyId = :propertyId")
    Double getAverageRatingByPropertyId(@Param("propertyId") UUID propertyId);
    
    /**
     * Counts the total number of reviews for a property.
     * 
     * @param propertyId the property UUID
     * @return count of reviews
     */
    @Query("SELECT COUNT(ar) FROM AccommodationReview ar WHERE ar.propertyId = :propertyId")
    Long countReviewsByPropertyId(@Param("propertyId") UUID propertyId);
}
