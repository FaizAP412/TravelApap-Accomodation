package apap.ti._5.accomodation_2306221352_be.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Entity class representing a customer review for an accommodation booking.
 * <p>
 * Each review is linked to a single booking (one-to-one relationship).
 * Reviews include overall rating and category-specific ratings for
 * cleanliness, location, accuracy, and value.
 * </p>
 * 
 * <h2>Rating Scale:</h2>
 * <ul>
 *   <li>Category ratings (cleanliness, location, accuracy, value): 1-5 (integer)</li>
 *   <li>Overall rating: 1.0-5.0 (calculated average, double)</li>
 * </ul>
 * 
 * @author APAP Team 5
 * @version 1.0.0
 * @see AccommodationBooking
 * @see Property
 */
@Data
@Builder(toBuilder = true)
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "accommodation_review")
public class AccommodationReview {

    /**
     * Unique identifier for the review (UUID).
     */
    @Id
    @Column(name = "review_id")
    private UUID reviewId;

    /**
     * The booking associated with this review.
     * One-to-one relationship: each booking can have only one review.
     * Lazy-loaded to optimize performance.
     */
    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "booking_id", nullable = false, unique = true)
    @JsonIgnore
    private AccommodationBooking accommodationBooking;

    /**
     * The ID of the customer who wrote the review.
     */
    @Column(name = "customer_id", nullable = false)
    private UUID customerId;

    /**
     * The ID of the property being reviewed.
     */
    @Column(name = "property_id", nullable = false)
    private UUID propertyId;

    /**
     * Overall rating score (1.0 to 5.0).
     * Typically calculated as average of category ratings.
     */
    @Column(name = "overall_rating", nullable = false)
    private double overallRating;

    /**
     * Rating for cleanliness of the property (1-5).
     */
    @Column(name = "cleanliness_rating", nullable = false)
    private int cleanlinessRating;

    /**
     * Rating for location of the property (1-5).
     */
    @Column(name = "location_rating", nullable = false)
    private int locationRating;

    /**
     * Rating for accuracy of property description (1-5).
     */
    @Column(name = "accuracy_rating", nullable = false)
    private int accuracyRating;

    /**
     * Rating for value for money (1-5).
     */
    @Column(name = "value_rating", nullable = false)
    private int valueRating;

    /**
     * Optional text comment from the customer.
     * Stored as TEXT type for longer reviews.
     */
    @Column(name = "comment", columnDefinition = "TEXT")
    private String comment;

    /**
     * Timestamp when the review was created.
     */
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    /**
     * Timestamp when the review was last updated.
     */
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    /**
     * Lifecycle callback invoked before persisting a new review.
     * Generates UUID and sets creation/update timestamps.
     */
    @PrePersist
    protected void onCreate() {
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
        this.reviewId = UUID.randomUUID();
    }

    /**
     * Lifecycle callback invoked before updating an existing review.
     * Updates the updatedAt timestamp.
     */
    @PreUpdate
    protected void onUpdate() {
        this.updatedAt = LocalDateTime.now();
    }
}
