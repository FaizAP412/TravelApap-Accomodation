package apap.ti._5.accomodation_2306221352_be.repository;

import apap.ti._5.accomodation_2306221352_be.model.AccommodationReview;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface AccommodationReviewRepository extends JpaRepository<AccommodationReview, UUID> {
    
    List<AccommodationReview> findByPropertyIdOrderByCreatedAtDesc(String propertyId);
    
    List<AccommodationReview> findByCustomerIdOrderByCreatedAtDesc(UUID customerId);
    
    Optional<AccommodationReview> findByAccommodationBookingBookingID(String bookingId);
    
    boolean existsByAccommodationBookingBookingID(String bookingId);
    
    @Query("SELECT AVG(ar.overallRating) FROM AccommodationReview ar WHERE ar.propertyId = :propertyId")
    Double getAverageRatingByPropertyId(@Param("propertyId") String propertyId);
    
    @Query("SELECT COUNT(ar) FROM AccommodationReview ar WHERE ar.propertyId = :propertyId")
    Long countReviewsByPropertyId(@Param("propertyId") String propertyId);
}
