package apap.ti._5.accomodation_2306221352_be.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.UUID;

@Data
@Builder(toBuilder = true)
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "accommodation_review")
public class AccommodationReview {

    @Id
    @Column(name = "review_id")
    private UUID reviewId;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "booking_id", nullable = false, unique = true)
    @JsonIgnore
    private AccommodationBooking accommodationBooking;

    @Column(name = "customer_id", nullable = false)
    private UUID customerId;

    @Column(name = "property_id", nullable = false)
    private String propertyId;

    @Column(name = "overall_rating", nullable = false)
    private double overallRating;

    @Column(name = "cleanliness_rating", nullable = false)
    private int cleanlinessRating;

    @Column(name = "location_rating", nullable = false)
    private int locationRating;

    @Column(name = "accuracy_rating", nullable = false)
    private int accuracyRating;

    @Column(name = "value_rating", nullable = false)
    private int valueRating;

    @Column(name = "comment", columnDefinition = "TEXT")
    private String comment;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
        this.reviewId = UUID.randomUUID();
    }

    @PreUpdate
    protected void onUpdate() {
        this.updatedAt = LocalDateTime.now();
    }
}
