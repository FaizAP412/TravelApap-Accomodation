package apap.ti._5.accomodation_2306221352_be.restservice;

import apap.ti._5.accomodation_2306221352_be.model.AccommodationBooking;
import apap.ti._5.accomodation_2306221352_be.model.AccommodationReview;
import apap.ti._5.accomodation_2306221352_be.model.Property;
import apap.ti._5.accomodation_2306221352_be.model.Room;
import apap.ti._5.accomodation_2306221352_be.model.RoomType;
import apap.ti._5.accomodation_2306221352_be.repository.AccommodationBookingRepository;
import apap.ti._5.accomodation_2306221352_be.repository.AccommodationReviewRepository;
import apap.ti._5.accomodation_2306221352_be.repository.PropertyRepository;
import apap.ti._5.accomodation_2306221352_be.restdto.request.review.CreateAccommodationReviewRequestDTO;
import apap.ti._5.accomodation_2306221352_be.restdto.response.review.AccommodationReviewResponseDTO;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("Accommodation Review REST Service Tests")
class AccommodationReviewRestServiceTest {

    @Mock
    private AccommodationReviewRepository reviewRepository;

    @Mock
    private AccommodationBookingRepository bookingRepository;

    @Mock
    private PropertyRepository propertyRepository;

    @Mock
    private SecurityContext securityContext;

    @Mock
    private Authentication authentication;

    @InjectMocks
    private AccommodationReviewRestServiceImpl reviewService;

    private Property property;
    private RoomType roomType;
    private Room room;
    private AccommodationBooking booking;
    private AccommodationReview review;
    private CreateAccommodationReviewRequestDTO createReviewRequest;
    private UUID customerId;
    private UUID propertyId;
    private UUID bookingId;

    @BeforeEach
    void setUp() {
        customerId = UUID.randomUUID();
        propertyId = UUID.randomUUID();
        bookingId = UUID.randomUUID();

        // Setup Property
        property = Property.builder()
                .propertyID(propertyId)
                .propertyName("Test Hotel")
                .ownerID(UUID.randomUUID())
                .build();

        // Setup RoomType
        roomType = RoomType.builder()
                .roomTypeID(UUID.randomUUID())
                .name("Deluxe")
                .property(property)
                .build();

        // Setup Room
        room = Room.builder()
                .roomID(UUID.randomUUID())
                .roomNumber("101")
                .roomType(roomType)
                .build();

        // Setup Booking
        booking = AccommodationBooking.builder()
                .bookingID(bookingId)
                .customerID(customerId)
                .customerName("John Doe")
                .room(room)
                .checkInDate(LocalDateTime.now().minusDays(7))
                .checkOutDate(LocalDateTime.now().minusDays(5))
                .status(1) // Payment Confirmed
                .build();

        // Setup Review
        review = AccommodationReview.builder()
                .reviewId(UUID.randomUUID())
                .accommodationBooking(booking)
                .customerId(customerId)
                .propertyId(propertyId)
                .overallRating(4.5)
                .cleanlinessRating(5)
                .locationRating(4)
                .accuracyRating(4)
                .valueRating(5)
                .comment("Great stay!")
                .createdAt(LocalDateTime.now())
                .build();

        // Setup Create Review Request
        createReviewRequest = new CreateAccommodationReviewRequestDTO();
        createReviewRequest.setAccommodationBookingId(bookingId);
        createReviewRequest.setCleanlinessRating(5);
        createReviewRequest.setLocationRating(4);
        createReviewRequest.setAccuracyRating(4);
        createReviewRequest.setValueRating(5);
        createReviewRequest.setComment("Great stay!");
    }

    @Test
    @DisplayName("Test Get Reviews By Property ID - Success")
    void testGetReviewsByPropertyIdSuccess() {
        // Arrange
        List<AccommodationReview> reviews = Arrays.asList(review);
        when(reviewRepository.findByPropertyIdOrderByCreatedAtDesc(propertyId))
                .thenReturn(reviews);

        // Act
        List<AccommodationReviewResponseDTO> result = reviewService.getReviewsByPropertyId(propertyId);

        // Assert
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(review.getReviewId(), result.get(0).getReviewId());
        assertEquals(4.5, result.get(0).getOverallRating());
        verify(reviewRepository).findByPropertyIdOrderByCreatedAtDesc(propertyId);
    }

    @Test
    @DisplayName("Test Get Reviews By Customer ID - Success")
    void testGetReviewsByCustomerIdSuccess() {
        // Arrange
        List<AccommodationReview> reviews = Arrays.asList(review);
        when(reviewRepository.findByCustomerIdOrderByCreatedAtDesc(customerId))
                .thenReturn(reviews);
        
        // Mock SecurityContext - getCurrentUserId() extracts from principal's username
        SecurityContextHolder.setContext(securityContext);
        when(securityContext.getAuthentication()).thenReturn(authentication);
        when(authentication.getPrincipal()).thenReturn(new org.springframework.security.core.userdetails.User(
                customerId.toString(), "", Collections.emptyList()));

        // Act
        List<AccommodationReviewResponseDTO> result = reviewService.getReviewsByCustomerId(customerId);

        // Assert
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(review.getReviewId(), result.get(0).getReviewId());
        verify(reviewRepository).findByCustomerIdOrderByCreatedAtDesc(customerId);
        
        // Cleanup
        SecurityContextHolder.clearContext();
    }

    @Test
    @DisplayName("Test Get Review Detail - Success")
    void testGetReviewDetailSuccess() {
        // Arrange
        UUID reviewId = review.getReviewId();
        when(reviewRepository.findById(reviewId)).thenReturn(Optional.of(review));

        // Act
        AccommodationReviewResponseDTO result = reviewService.getReviewDetail(reviewId);

        // Assert
        assertNotNull(result);
        assertEquals(reviewId, result.getReviewId());
        assertEquals(4.5, result.getOverallRating());
        assertEquals("Great stay!", result.getComment());
        verify(reviewRepository).findById(reviewId);
    }

    @Test
    @DisplayName("Test Get Review Detail - Not Found")
    void testGetReviewDetailNotFound() {
        // Arrange
        UUID reviewId = UUID.randomUUID();
        when(reviewRepository.findById(reviewId)).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(IllegalArgumentException.class, () -> {
            reviewService.getReviewDetail(reviewId);
        });
        verify(reviewRepository).findById(reviewId);
    }

    @Test
    @DisplayName("Test Create Review - Success")
    void testCreateReviewSuccess() {
        // Arrange
        when(bookingRepository.findById(bookingId)).thenReturn(Optional.of(booking));
        when(reviewRepository.existsByAccommodationBookingBookingID(bookingId)).thenReturn(false);
        when(reviewRepository.save(any(AccommodationReview.class))).thenReturn(review);
        
        // Mock SecurityContext - getCurrentUserId() extracts from principal's username
        SecurityContextHolder.setContext(securityContext);
        when(securityContext.getAuthentication()).thenReturn(authentication);
        when(authentication.getPrincipal()).thenReturn(new org.springframework.security.core.userdetails.User(
                customerId.toString(), "", Collections.emptyList()));

        // Act
        AccommodationReviewResponseDTO result = reviewService.createReview(createReviewRequest);

        // Assert
        assertNotNull(result);
        assertEquals(review.getReviewId(), result.getReviewId());
        assertEquals(4.5, result.getOverallRating());
        verify(bookingRepository).findById(bookingId);
        verify(reviewRepository).existsByAccommodationBookingBookingID(bookingId);
        verify(reviewRepository).save(any(AccommodationReview.class));
        
        // Cleanup
        SecurityContextHolder.clearContext();
    }

    @Test
    @DisplayName("Test Create Review - Booking Not Found")
    void testCreateReviewBookingNotFound() {
        // Arrange
        when(bookingRepository.findById(bookingId)).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(IllegalArgumentException.class, () -> {
            reviewService.createReview(createReviewRequest);
        });
        verify(bookingRepository).findById(bookingId);
        verify(reviewRepository, never()).save(any(AccommodationReview.class));
    }

    @Test
    @DisplayName("Test Create Review - Booking Status Not Confirmed")
    void testCreateReviewBookingStatusNotConfirmed() {
        // Arrange
        booking.setStatus(0); // Waiting for Payment
        when(bookingRepository.findById(bookingId)).thenReturn(Optional.of(booking));

        // Act & Assert
        assertThrows(IllegalArgumentException.class, () -> {
            reviewService.createReview(createReviewRequest);
        });
        verify(bookingRepository).findById(bookingId);
        verify(reviewRepository, never()).save(any(AccommodationReview.class));
    }

    @Test
    @DisplayName("Test Create Review - Before Checkout Date")
    void testCreateReviewBeforeCheckoutDate() {
        // Arrange
        booking.setCheckOutDate(LocalDateTime.now().plusDays(1)); // Future checkout
        when(bookingRepository.findById(bookingId)).thenReturn(Optional.of(booking));

        // Act & Assert
        assertThrows(IllegalArgumentException.class, () -> {
            reviewService.createReview(createReviewRequest);
        });
        verify(bookingRepository).findById(bookingId);
        verify(reviewRepository, never()).save(any(AccommodationReview.class));
    }

    @Test
    @DisplayName("Test Create Review - Already Reviewed")
    void testCreateReviewAlreadyReviewed() {
        // Arrange
        when(bookingRepository.findById(bookingId)).thenReturn(Optional.of(booking));
        when(reviewRepository.existsByAccommodationBookingBookingID(bookingId)).thenReturn(true);
        
        // Mock SecurityContext - getCurrentUserId() extracts from principal's username
        SecurityContextHolder.setContext(securityContext);
        when(securityContext.getAuthentication()).thenReturn(authentication);
        when(authentication.getPrincipal()).thenReturn(new org.springframework.security.core.userdetails.User(
                customerId.toString(), "", Collections.emptyList()));

        // Act & Assert
        assertThrows(IllegalArgumentException.class, () -> {
            reviewService.createReview(createReviewRequest);
        });
        verify(bookingRepository).findById(bookingId);
        verify(reviewRepository).existsByAccommodationBookingBookingID(bookingId);
        
        // Cleanup
        SecurityContextHolder.clearContext();
    }
}
