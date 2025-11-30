package apap.ti._5.accomodation_2306221352_be.restcontroller;

import apap.ti._5.accomodation_2306221352_be.restdto.request.review.CreateAccommodationReviewRequestDTO;
import apap.ti._5.accomodation_2306221352_be.restdto.response.BaseResponseDTO;
import apap.ti._5.accomodation_2306221352_be.restdto.response.review.AccommodationReviewResponseDTO;
import apap.ti._5.accomodation_2306221352_be.restservice.AccommodationReviewRestService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

import java.util.Date;
import java.util.List;
import java.util.UUID;

/**
 * REST Controller for managing accommodation reviews.
 * <p>
 * Provides endpoints for creating and retrieving customer reviews
 * for accommodation bookings. Reviews can be queried by property ID,
 * customer ID, or review ID.
 * </p>
 * 
 * <h2>Review Rating System:</h2>
 * <ul>
 *   <li>Cleanliness Rating (1-5)</li>
 *   <li>Location Rating (1-5)</li>
 *   <li>Accuracy Rating (1-5)</li>
 *   <li>Value Rating (1-5)</li>
 *   <li>Overall Rating (average of above)</li>
 * </ul>
 * 
 * <h2>Review Requirements:</h2>
 * <p>Reviews can only be created for completed bookings (status = 4).
 * Each booking can have only one review.</p>
 * 
 * <h2>Base URL:</h2>
 * <p>/api/reviews</p>
 * 
 * @author APAP Team 5
 * @version 1.0.0
 * @see AccommodationReviewRestService
 */
@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
@Tag(name = "Review", description = "Accommodation review management APIs")
public class AccommodationReviewRestController {

    private final AccommodationReviewRestService reviewService;

    /** Base path for review endpoints */
    public static final String BASE_URL = "/reviews";
    /** Path for reviews by property */
    public static final String BY_PROPERTY_URL = BASE_URL + "/property/{propertyId}";
    /** Path for reviews by customer */
    public static final String BY_CUSTOMER_URL = BASE_URL + "/customer/{customerId}";
    /** Path for review detail */
    public static final String DETAIL_URL = BASE_URL + "/{reviewId}";

    @GetMapping(BY_PROPERTY_URL)
    public ResponseEntity<BaseResponseDTO<List<AccommodationReviewResponseDTO>>> getReviewsByPropertyId(
            @PathVariable UUID propertyId) {

        var baseResponseDTO = new BaseResponseDTO<List<AccommodationReviewResponseDTO>>();

        try {
            List<AccommodationReviewResponseDTO> reviews = reviewService.getReviewsByPropertyId(propertyId);

            baseResponseDTO.setStatus(HttpStatus.OK.value());
            baseResponseDTO.setMessage("Success get reviews by property ID");
            baseResponseDTO.setTimestamp(new Date());
            baseResponseDTO.setData(reviews);
            return new ResponseEntity<>(baseResponseDTO, HttpStatus.OK);
        } catch (IllegalArgumentException e) {
            baseResponseDTO.setStatus(HttpStatus.BAD_REQUEST.value());
            baseResponseDTO.setMessage(e.getMessage());
            baseResponseDTO.setTimestamp(new Date());
            return new ResponseEntity<>(baseResponseDTO, HttpStatus.BAD_REQUEST);
        } catch (Exception e) {
            baseResponseDTO.setStatus(HttpStatus.INTERNAL_SERVER_ERROR.value());
            baseResponseDTO.setMessage("Error retrieving reviews: " + e.getMessage());
            baseResponseDTO.setTimestamp(new Date());
            return new ResponseEntity<>(baseResponseDTO, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @GetMapping(BY_CUSTOMER_URL)
    public ResponseEntity<BaseResponseDTO<List<AccommodationReviewResponseDTO>>> getReviewsByCustomerId(
            @PathVariable UUID customerId) {

        var baseResponseDTO = new BaseResponseDTO<List<AccommodationReviewResponseDTO>>();

        try {
            List<AccommodationReviewResponseDTO> reviews = reviewService.getReviewsByCustomerId(customerId);

            baseResponseDTO.setStatus(HttpStatus.OK.value());
            baseResponseDTO.setMessage("Success get reviews by customer ID");
            baseResponseDTO.setTimestamp(new Date());
            baseResponseDTO.setData(reviews);
            return new ResponseEntity<>(baseResponseDTO, HttpStatus.OK);
        } catch (Exception e) {
            baseResponseDTO.setStatus(HttpStatus.INTERNAL_SERVER_ERROR.value());
            baseResponseDTO.setMessage("Error retrieving reviews: " + e.getMessage());
            baseResponseDTO.setTimestamp(new Date());
            return new ResponseEntity<>(baseResponseDTO, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @GetMapping(DETAIL_URL)
    public ResponseEntity<BaseResponseDTO<AccommodationReviewResponseDTO>> getReviewDetail(
            @PathVariable UUID reviewId) {

        var baseResponseDTO = new BaseResponseDTO<AccommodationReviewResponseDTO>();

        try {
            AccommodationReviewResponseDTO review = reviewService.getReviewDetail(reviewId);

            baseResponseDTO.setStatus(HttpStatus.OK.value());
            baseResponseDTO.setMessage("Success get review detail");
            baseResponseDTO.setTimestamp(new Date());
            baseResponseDTO.setData(review);
            return new ResponseEntity<>(baseResponseDTO, HttpStatus.OK);
        } catch (IllegalArgumentException e) {
            baseResponseDTO.setStatus(HttpStatus.NOT_FOUND.value());
            baseResponseDTO.setMessage(e.getMessage());
            baseResponseDTO.setTimestamp(new Date());
            return new ResponseEntity<>(baseResponseDTO, HttpStatus.NOT_FOUND);
        } catch (Exception e) {
            baseResponseDTO.setStatus(HttpStatus.INTERNAL_SERVER_ERROR.value());
            baseResponseDTO.setMessage("Error retrieving review detail: " + e.getMessage());
            baseResponseDTO.setTimestamp(new Date());
            return new ResponseEntity<>(baseResponseDTO, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @PostMapping(BASE_URL)
    public ResponseEntity<BaseResponseDTO<AccommodationReviewResponseDTO>> createReview(
            @Valid @RequestBody CreateAccommodationReviewRequestDTO request,
            BindingResult bindingResult) {

        var baseResponseDTO = new BaseResponseDTO<AccommodationReviewResponseDTO>();

        if (bindingResult.hasErrors()) {
            StringBuilder errorMessages = new StringBuilder();
            bindingResult.getAllErrors().forEach(error ->
                    errorMessages.append(error.getDefaultMessage()).append("; ")
            );

            baseResponseDTO.setStatus(HttpStatus.BAD_REQUEST.value());
            baseResponseDTO.setMessage(errorMessages.toString());
            baseResponseDTO.setTimestamp(new Date());
            return new ResponseEntity<>(baseResponseDTO, HttpStatus.BAD_REQUEST);
        }

        try {
            AccommodationReviewResponseDTO review = reviewService.createReview(request);

            baseResponseDTO.setStatus(HttpStatus.CREATED.value());
            baseResponseDTO.setMessage("Review created successfully");
            baseResponseDTO.setTimestamp(new Date());
            baseResponseDTO.setData(review);
            return new ResponseEntity<>(baseResponseDTO, HttpStatus.CREATED);
        } catch (IllegalArgumentException e) {
            baseResponseDTO.setStatus(HttpStatus.BAD_REQUEST.value());
            baseResponseDTO.setMessage(e.getMessage());
            baseResponseDTO.setTimestamp(new Date());
            return new ResponseEntity<>(baseResponseDTO, HttpStatus.BAD_REQUEST);
        } catch (Exception e) {
            baseResponseDTO.setStatus(HttpStatus.INTERNAL_SERVER_ERROR.value());
            baseResponseDTO.setMessage("Error creating review: " + e.getMessage());
            baseResponseDTO.setTimestamp(new Date());
            return new ResponseEntity<>(baseResponseDTO, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
}
