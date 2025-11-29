package apap.ti._5.accomodation_2306221352_be.restservice;

import apap.ti._5.accomodation_2306221352_be.model.AccommodationBooking;
import apap.ti._5.accomodation_2306221352_be.model.AccommodationReview;
import apap.ti._5.accomodation_2306221352_be.model.Property;
import apap.ti._5.accomodation_2306221352_be.repository.AccommodationBookingRepository;
import apap.ti._5.accomodation_2306221352_be.repository.AccommodationReviewRepository;
import apap.ti._5.accomodation_2306221352_be.repository.PropertyRepository;
import apap.ti._5.accomodation_2306221352_be.restdto.request.review.CreateAccommodationReviewRequestDTO;
import apap.ti._5.accomodation_2306221352_be.restdto.response.review.AccommodationReviewResponseDTO;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AccommodationReviewRestServiceImpl implements AccommodationReviewRestService {

    private final AccommodationReviewRepository reviewRepository;
    private final AccommodationBookingRepository bookingRepository;
    private final PropertyRepository propertyRepository;

    // Helper methods to extract user info from SecurityContext
    private String getCurrentUserRole() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && authentication.getAuthorities() != null) {
            return authentication.getAuthorities().stream()
                    .findFirst()
                    .map(authority -> authority.getAuthority())
                    .orElse(null);
        }
        return null;
    }

    private UUID getCurrentUserId() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && authentication.getPrincipal() instanceof org.springframework.security.core.userdetails.User) {
            org.springframework.security.core.userdetails.User user = 
                (org.springframework.security.core.userdetails.User) authentication.getPrincipal();
            return UUID.fromString(user.getUsername());
        }
        return null;
    }

    @Override
    public List<AccommodationReviewResponseDTO> getReviewsByPropertyId(UUID propertyId) {
        String userRole = getCurrentUserRole();
        UUID ownerId = getCurrentUserId();
        // If Accommodation Owner, validate that the property belongs to them
        if ("Accommodation Owner".equalsIgnoreCase(userRole)) {
            Property property = propertyRepository.findById(propertyId)
                    .orElseThrow(() -> new IllegalArgumentException("Property not found"));
            
            if (!property.getOwnerID().equals(ownerId)) {
                throw new IllegalArgumentException("You are not authorized to view reviews for this property");
            }
        }

        List<AccommodationReview> reviews = reviewRepository.findByPropertyIdOrderByCreatedAtDesc(propertyId);
        return reviews.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Override
    public List<AccommodationReviewResponseDTO> getReviewsByCustomerId(UUID customerId) {
        // Validate customer can only view their own reviews
        UUID currentUserId = getCurrentUserId();
        if (!customerId.equals(currentUserId)) {
            throw new IllegalArgumentException("You can only view your own reviews");
        }

        List<AccommodationReview> reviews = reviewRepository.findByCustomerIdOrderByCreatedAtDesc(customerId);
        return reviews.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Override
    public AccommodationReviewResponseDTO getReviewDetail(UUID reviewId) {
        String userRole = getCurrentUserRole();
        UUID userId = getCurrentUserId();

        AccommodationReview review = reviewRepository.findById(reviewId)
                .orElseThrow(() -> new IllegalArgumentException("Review not found with ID: " + reviewId));

        // If Accommodation Owner, validate that the property belongs to them
        if ("Accommodation Owner".equalsIgnoreCase(userRole)) {
            Property property = propertyRepository.findById(review.getPropertyId())
                    .orElseThrow(() -> new IllegalArgumentException("Property not found"));
            
            if (!property.getOwnerID().equals(userId)) {
                throw new IllegalArgumentException("You are not authorized to view this review");
            }
        }

        return convertToDTO(review);
    }

    @Override
    @Transactional
    public AccommodationReviewResponseDTO createReview(CreateAccommodationReviewRequestDTO request) {
        UUID customerId = getCurrentUserId();

        // Validate booking exists
        AccommodationBooking booking = bookingRepository.findById(request.getAccommodationBookingId())
                .orElseThrow(() -> new IllegalArgumentException("Accommodation booking not found with ID: " + request.getAccommodationBookingId()));

        // Validate booking belongs to customer
        if (!booking.getCustomerID().equals(customerId)) {
            throw new IllegalArgumentException("You can only review your own bookings");
        }

        // Validate booking status is Payment Confirmed (status = 1)
        if (booking.getStatus() != 1) {
            throw new IllegalArgumentException("You can only review bookings with Payment Confirmed status");
        }

        // Validate current date >= checkout date
        LocalDateTime now = LocalDateTime.now();
        if (now.isBefore(booking.getCheckOutDate())) {
            throw new IllegalArgumentException("You can only review after checkout date");
        }

        // Validate booking has not been reviewed yet
        if (reviewRepository.existsByAccommodationBookingBookingID(request.getAccommodationBookingId())) {
            throw new IllegalArgumentException("This booking has already been reviewed");
        }

        // Calculate overall rating (average of all ratings)
        double overallRating = (request.getCleanlinessRating() + 
                               request.getLocationRating() + 
                               request.getAccuracyRating() + 
                               request.getValueRating()) / 4.0;

        // Get property ID from booking
        UUID propertyId = booking.getRoom().getRoomType().getProperty().getPropertyID();

        // Create review
        AccommodationReview review = AccommodationReview.builder()
                .accommodationBooking(booking)
                .customerId(booking.getCustomerID())
                .propertyId(propertyId)
                .overallRating(overallRating)
                .cleanlinessRating(request.getCleanlinessRating())
                .locationRating(request.getLocationRating())
                .accuracyRating(request.getAccuracyRating())
                .valueRating(request.getValueRating())
                .comment(request.getComment())
                .build();

        AccommodationReview savedReview = reviewRepository.save(review);
        return convertToDTO(savedReview);
    }

    private AccommodationReviewResponseDTO convertToDTO(AccommodationReview review) {
        AccommodationBooking booking = review.getAccommodationBooking();
        String propertyName = booking.getRoom().getRoomType().getProperty().getPropertyName();
        
        return AccommodationReviewResponseDTO.builder()
                .reviewId(review.getReviewId())
                .accommodationBookingId(booking.getBookingID())
                .customerId(review.getCustomerId())
                .customerName(booking.getCustomerName())
                .propertyId(review.getPropertyId())
                .propertyName(propertyName)
                .overallRating(review.getOverallRating())
                .cleanlinessRating(review.getCleanlinessRating())
                .locationRating(review.getLocationRating())
                .accuracyRating(review.getAccuracyRating())
                .valueRating(review.getValueRating())
                .comment(review.getComment())
                .createdAt(review.getCreatedAt())
                .updatedAt(review.getUpdatedAt())
                .build();
    }
}
