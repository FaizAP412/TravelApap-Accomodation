package apap.ti._5.accomodation_2306221352_be.restcontroller;

import apap.ti._5.accomodation_2306221352_be.restdto.request.review.CreateAccommodationReviewRequestDTO;
import apap.ti._5.accomodation_2306221352_be.restdto.response.review.AccommodationReviewResponseDTO;
import apap.ti._5.accomodation_2306221352_be.restservice.AccommodationReviewRestService;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc(addFilters = false)
@ActiveProfiles("test")
@DisplayName("Accommodation Review REST Controller Tests")
class AccommodationReviewRestControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private AccommodationReviewRestService reviewService;
    private CreateAccommodationReviewRequestDTO createRequest;
    private AccommodationReviewResponseDTO reviewResponse;
    private UUID propertyId;
    private UUID customerId;
    private UUID reviewId;

    @BeforeEach
    void setUp() {
        propertyId = UUID.randomUUID();
        customerId = UUID.randomUUID();
        reviewId = UUID.randomUUID();

        // Initialize Create Request
        createRequest = new CreateAccommodationReviewRequestDTO();
        createRequest.setAccommodationBookingId(UUID.randomUUID());
        createRequest.setCleanlinessRating(5);
        createRequest.setLocationRating(4);
        createRequest.setAccuracyRating(4);
        createRequest.setValueRating(5);
        createRequest.setComment("Great stay!");

        // Initialize Review Response
        reviewResponse = AccommodationReviewResponseDTO.builder()
                .reviewId(reviewId)
                .accommodationBookingId(createRequest.getAccommodationBookingId())
                .customerId(customerId)
                .customerName("John Doe")
                .propertyId(propertyId)
                .propertyName("Test Hotel")
                .overallRating(4.5)
                .cleanlinessRating(5)
                .locationRating(4)
                .accuracyRating(4)
                .valueRating(5)
                .comment("Great stay!")
                .createdAt(LocalDateTime.now())
                .build();
    }

    @Test
    @DisplayName("Test Get Reviews By Property ID - Success")
    void testGetReviewsByPropertyIdSuccess() throws Exception {
        // Arrange
        List<AccommodationReviewResponseDTO> reviews = Arrays.asList(reviewResponse);
        when(reviewService.getReviewsByPropertyId(propertyId)).thenReturn(reviews);

        // Act & Assert
        mockMvc.perform(get("/api/reviews/property/{propertyId}", propertyId)
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value(200))
                .andExpect(jsonPath("$.message").value("Success get reviews by property ID"))
                .andExpect(jsonPath("$.data[0].reviewId").value(reviewId.toString()))
                .andExpect(jsonPath("$.data[0].overallRating").value(4.5));

        verify(reviewService).getReviewsByPropertyId(propertyId);
    }

    @Test
    @DisplayName("Test Get Reviews By Customer ID - Success")
    void testGetReviewsByCustomerIdSuccess() throws Exception {
        // Arrange
        List<AccommodationReviewResponseDTO> reviews = Arrays.asList(reviewResponse);
        when(reviewService.getReviewsByCustomerId(customerId)).thenReturn(reviews);

        // Act & Assert
        mockMvc.perform(get("/api/reviews/customer/{customerId}", customerId)
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value(200))
                .andExpect(jsonPath("$.message").value("Success get reviews by customer ID"))
                .andExpect(jsonPath("$.data[0].reviewId").value(reviewId.toString()));

        verify(reviewService).getReviewsByCustomerId(customerId);
    }

    @Test
    @DisplayName("Test Get Review Detail - Success")
    void testGetReviewDetailSuccess() throws Exception {
        // Arrange
        when(reviewService.getReviewDetail(reviewId)).thenReturn(reviewResponse);

        // Act & Assert
        mockMvc.perform(get("/api/reviews/{reviewId}", reviewId)
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value(200))
                .andExpect(jsonPath("$.message").value("Success get review detail"))
                .andExpect(jsonPath("$.data.reviewId").value(reviewId.toString()))
                .andExpect(jsonPath("$.data.comment").value("Great stay!"));

        verify(reviewService).getReviewDetail(reviewId);
    }

    @Test
    @DisplayName("Test Get Review Detail - Not Found")
    void testGetReviewDetailNotFound() throws Exception {
        // Arrange
        when(reviewService.getReviewDetail(reviewId))
                .thenThrow(new IllegalArgumentException("Review not found"));

        // Act & Assert
        mockMvc.perform(get("/api/reviews/{reviewId}", reviewId)
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));

        verify(reviewService).getReviewDetail(reviewId);
    }

    @Test
    @DisplayName("Test Create Review - Success")
    void testCreateReviewSuccess() throws Exception {
        // Arrange
        when(reviewService.createReview(any(CreateAccommodationReviewRequestDTO.class)))
                .thenReturn(reviewResponse);

        // Act & Assert
        mockMvc.perform(post("/api/reviews")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(createRequest)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value(201))
                .andExpect(jsonPath("$.message").value("Review created successfully"))
                .andExpect(jsonPath("$.data.reviewId").value(reviewId.toString()));

        verify(reviewService).createReview(any(CreateAccommodationReviewRequestDTO.class));
    }

    @Test
    @DisplayName("Test Create Review - Business Logic Error")
    void testCreateReviewBusinessLogicError() throws Exception {
        // Arrange
        when(reviewService.createReview(any(CreateAccommodationReviewRequestDTO.class)))
                .thenThrow(new IllegalArgumentException("Booking not found"));

        // Act & Assert
        mockMvc.perform(post("/api/reviews")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(createRequest)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));

        verify(reviewService).createReview(any(CreateAccommodationReviewRequestDTO.class));
    }

    @Test
    @DisplayName("Test Create Review - Internal Server Error")
    void testCreateReviewInternalServerError() throws Exception {
        // Arrange
        when(reviewService.createReview(any(CreateAccommodationReviewRequestDTO.class)))
                .thenThrow(new RuntimeException("Unexpected error"));

        // Act & Assert
        mockMvc.perform(post("/api/reviews")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(createRequest)))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.status").value(500))
                .andExpect(jsonPath("$.message").value("Error creating review: Unexpected error"));

        verify(reviewService).createReview(any(CreateAccommodationReviewRequestDTO.class));
    }

    @Test
    @DisplayName("Test Create Review - Validation Error")
    void testCreateReviewValidationError() throws Exception {
        // Arrange - Create invalid request (missing required fields or invalid values)
        CreateAccommodationReviewRequestDTO invalidRequest = new CreateAccommodationReviewRequestDTO();
        // Not setting required fields to trigger validation errors

        // Act & Assert
        mockMvc.perform(post("/api/reviews")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(invalidRequest)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));
    }

    @Test
    @DisplayName("Test Get Reviews By Property ID - Bad Request")
    void testGetReviewsByPropertyIdBadRequest() throws Exception {
        // Arrange
        when(reviewService.getReviewsByPropertyId(propertyId))
                .thenThrow(new IllegalArgumentException("Property not found"));

        // Act & Assert
        mockMvc.perform(get("/api/reviews/property/{propertyId}", propertyId)
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.message").value("Property not found"));

        verify(reviewService).getReviewsByPropertyId(propertyId);
    }

    @Test
    @DisplayName("Test Get Reviews By Property ID - Internal Server Error")
    void testGetReviewsByPropertyIdInternalServerError() throws Exception {
        // Arrange
        when(reviewService.getReviewsByPropertyId(propertyId))
                .thenThrow(new RuntimeException("Database error"));

        // Act & Assert
        mockMvc.perform(get("/api/reviews/property/{propertyId}", propertyId)
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.status").value(500))
                .andExpect(jsonPath("$.message").value("Error retrieving reviews: Database error"));

        verify(reviewService).getReviewsByPropertyId(propertyId);
    }

    @Test
    @DisplayName("Test Get Reviews By Customer ID - Internal Server Error")
    void testGetReviewsByCustomerIdInternalServerError() throws Exception {
        // Arrange
        when(reviewService.getReviewsByCustomerId(customerId))
                .thenThrow(new RuntimeException("Database connection failed"));

        // Act & Assert
        mockMvc.perform(get("/api/reviews/customer/{customerId}", customerId)
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.status").value(500))
                .andExpect(jsonPath("$.message").value("Error retrieving reviews: Database connection failed"));

        verify(reviewService).getReviewsByCustomerId(customerId);
    }

    @Test
    @DisplayName("Test Get Review Detail - Internal Server Error")
    void testGetReviewDetailInternalServerError() throws Exception {
        // Arrange
        when(reviewService.getReviewDetail(reviewId))
                .thenThrow(new RuntimeException("Unexpected database error"));

        // Act & Assert
        mockMvc.perform(get("/api/reviews/{reviewId}", reviewId)
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.status").value(500))
                .andExpect(jsonPath("$.message").value("Error retrieving review detail: Unexpected database error"));

        verify(reviewService).getReviewDetail(reviewId);
    }

    @Test
    @DisplayName("Test Get Reviews By Property ID - Empty List")
    void testGetReviewsByPropertyIdEmptyList() throws Exception {
        // Arrange
        when(reviewService.getReviewsByPropertyId(propertyId)).thenReturn(List.of());

        // Act & Assert
        mockMvc.perform(get("/api/reviews/property/{propertyId}", propertyId)
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value(200))
                .andExpect(jsonPath("$.message").value("Success get reviews by property ID"))
                .andExpect(jsonPath("$.data").isArray())
                .andExpect(jsonPath("$.data").isEmpty());

        verify(reviewService).getReviewsByPropertyId(propertyId);
    }

    @Test
    @DisplayName("Test Get Reviews By Customer ID - Empty List")
    void testGetReviewsByCustomerIdEmptyList() throws Exception {
        // Arrange
        when(reviewService.getReviewsByCustomerId(customerId)).thenReturn(List.of());

        // Act & Assert
        mockMvc.perform(get("/api/reviews/customer/{customerId}", customerId)
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value(200))
                .andExpect(jsonPath("$.message").value("Success get reviews by customer ID"))
                .andExpect(jsonPath("$.data").isArray())
                .andExpect(jsonPath("$.data").isEmpty());

        verify(reviewService).getReviewsByCustomerId(customerId);
    }
}
