package apap.ti._5.accomodation_2306221352_be.restcontroller;

import apap.ti._5.accomodation_2306221352_be.restdto.request.review.CreateAccommodationReviewRequestDTO;
import apap.ti._5.accomodation_2306221352_be.restdto.response.BaseResponseDTO;
import apap.ti._5.accomodation_2306221352_be.restdto.response.review.AccommodationReviewResponseDTO;
import apap.ti._5.accomodation_2306221352_be.restservice.AccommodationReviewRestService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

import java.util.Date;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class AccommodationReviewRestController {

    private final AccommodationReviewRestService reviewService;

    public static final String BASE_URL = "/reviews";
    public static final String BY_PROPERTY_URL = BASE_URL + "/property/{propertyId}";
    public static final String BY_CUSTOMER_URL = BASE_URL + "/customer/{customerId}";
    public static final String DETAIL_URL = BASE_URL + "/{reviewId}";

    @GetMapping(BY_PROPERTY_URL)
    public ResponseEntity<BaseResponseDTO<List<AccommodationReviewResponseDTO>>> getReviewsByPropertyId(
            @PathVariable String propertyId,
            @RequestParam(required = false) UUID ownerId,
            @RequestParam(required = false) String userRole) {

        var baseResponseDTO = new BaseResponseDTO<List<AccommodationReviewResponseDTO>>();

        try {
            List<AccommodationReviewResponseDTO> reviews = reviewService.getReviewsByPropertyId(
                    propertyId, ownerId, userRole);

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
            @PathVariable UUID reviewId,
            @RequestParam(required = false) UUID userId,
            @RequestParam(required = false) String userRole) {

        var baseResponseDTO = new BaseResponseDTO<AccommodationReviewResponseDTO>();

        try {
            AccommodationReviewResponseDTO review = reviewService.getReviewDetail(reviewId, userId, userRole);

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
            @RequestParam UUID customerId,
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
            AccommodationReviewResponseDTO review = reviewService.createReview(request, customerId);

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
