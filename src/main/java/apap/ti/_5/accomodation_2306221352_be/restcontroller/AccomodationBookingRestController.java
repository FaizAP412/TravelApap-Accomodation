package apap.ti._5.accomodation_2306221352_be.restcontroller;

import java.util.Date;
import java.util.List;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import apap.ti._5.accomodation_2306221352_be.model.Room;
import apap.ti._5.accomodation_2306221352_be.repository.RoomRepository;
import apap.ti._5.accomodation_2306221352_be.restdto.request.accomodationbooking.CreateAccomodationBookingRequestDTO;
import apap.ti._5.accomodation_2306221352_be.restdto.request.accomodationbooking.UpdateAccomodationBookingRequestDTO;
import apap.ti._5.accomodation_2306221352_be.restdto.request.accomodationbooking.UpdateBookingStatusRequestDTO;
import apap.ti._5.accomodation_2306221352_be.restdto.response.BaseResponseDTO;
import apap.ti._5.accomodation_2306221352_be.restdto.response.accomodationbooking.AccommodationBookingResponseDTO;
import apap.ti._5.accomodation_2306221352_be.restdto.response.accomodationbooking.BookingChartResponseDTO;
import apap.ti._5.accomodation_2306221352_be.restservice.AccommodationBookingRestService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

/**
 * REST Controller for managing accommodation bookings.
 * <p>
 * Provides endpoints for CRUD operations on bookings, payment processing,
 * cancellation, refund handling, and revenue analytics.
 * </p>
 * 
 * <h2>Booking Status Flow:</h2>
 * <ol>
 *   <li>0 - Waiting for Payment (initial state after creation)</li>
 *   <li>1 - Payment Confirmed (after successful payment)</li>
 *   <li>2 - Cancelled (customer cancellation)</li>
 *   <li>3 - Request Refund (refund in progress)</li>
 *   <li>4 - Done (completed stay)</li>
 * </ol>
 * 
 * <h2>Authentication:</h2>
 * <p>All endpoints require JWT authentication. Create booking requires
 * Customer role, admin operations require SUPERADMIN or ACCOMMODATION_OWNER.</p>
 * 
 * <h2>Base URL:</h2>
 * <p>/api/bookings</p>
 * 
 * @author APAP Team 5
 * @version 1.0.0
 * @see AccommodationBookingRestService
 */
@RestController
@RequestMapping("/api")
@Tag(name = "Booking", description = "Accommodation booking management APIs")
public class AccomodationBookingRestController {
    @Autowired
    private AccommodationBookingRestService bookingRestService;
    @Autowired
    private RoomRepository roomRepository;

    /** Base path for booking endpoints */
    public static final String BASE_URL = "/bookings";
    /** Path for getting booking detail */
    public static final String DETAIL_BOOKING = BASE_URL + "/{id}";
    /** Path for creating new booking */
    public static final String CREATE_BOOKING = BASE_URL + "/create";
    /** Path for creating booking with pre-selected room */
    public static final String CREATE_BOOKING_WITH_ROOM = BASE_URL + "/create/{roomId}";
    /** Path for updating booking */
    public static final String UPDATE_BOOKING = BASE_URL + "/update";
    /** Path for payment processing */
    public static final String PAY_BOOKING = BASE_URL + "/status/pay";
    /** Path for payment confirmation */
    public static final String UPDATE_PAYMENT_STATUS = BASE_URL + "/payment/confirm";
    /** Path for cancelling booking */
    public static final String CANCEL_BOOKING = BASE_URL + "/status/cancel";
    /** Path for processing refund */
    public static final String REFUND_BOOKING = BASE_URL + "/status/refund";
    /** Path for revenue chart data */
    public static final String CHART_URL = BASE_URL + "/chart";

    @Operation(summary = "Get all bookings", description = "Retrieve list of all bookings with optional filters")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Bookings retrieved successfully"),
        @ApiResponse(responseCode = "401", description = "Unauthorized")
    })
    @GetMapping(BASE_URL)
    public ResponseEntity<BaseResponseDTO<List<AccommodationBookingResponseDTO>>> getAllBookings(
            @Parameter(description = "Filter by booking status") @RequestParam(required = false) Integer status,
            @Parameter(description = "Search by property name or booking ID") @RequestParam(required = false) String search) {

        var baseResponseDTO = new BaseResponseDTO<List<AccommodationBookingResponseDTO>>();

        try {
            List<AccommodationBookingResponseDTO> bookings;

            if (status != null || (search != null && !search.trim().isEmpty())) {
                bookings = bookingRestService.getAllBookingsWithFilter(status, search);
            } else {
                bookings = bookingRestService.getAllBookings();
            }

            baseResponseDTO.setStatus(HttpStatus.OK.value());
            baseResponseDTO.setMessage("Success get all bookings");
            baseResponseDTO.setTimestamp(new Date());
            baseResponseDTO.setData(bookings);
            
            return new ResponseEntity<>(baseResponseDTO, HttpStatus.OK);
        } catch (Exception e) {
            baseResponseDTO.setStatus(HttpStatus.INTERNAL_SERVER_ERROR.value());
            baseResponseDTO.setMessage("Error retrieving bookings: " + e.getMessage());
            baseResponseDTO.setTimestamp(new Date());
            
            return new ResponseEntity<>(baseResponseDTO, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @Operation(summary = "Get booking by ID", description = "Retrieve booking details by ID")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Booking retrieved successfully"),
        @ApiResponse(responseCode = "404", description = "Booking not found"),
        @ApiResponse(responseCode = "401", description = "Unauthorized")
    })
    @GetMapping(DETAIL_BOOKING)
    public ResponseEntity<BaseResponseDTO<AccommodationBookingResponseDTO>> getBookingByID(
            @Parameter(description = "Booking ID") @PathVariable UUID id) {
        var baseResponseDTO = new BaseResponseDTO<AccommodationBookingResponseDTO>();

        try {
            AccommodationBookingResponseDTO booking = bookingRestService.getBookingByID(id);
            if (booking != null) {
                baseResponseDTO.setStatus(HttpStatus.OK.value());
                baseResponseDTO.setMessage("Success get booking by ID");
                baseResponseDTO.setTimestamp(new Date());
                baseResponseDTO.setData(booking);
            } else {
                baseResponseDTO.setStatus(HttpStatus.NOT_FOUND.value());
                baseResponseDTO.setMessage("Booking not found or you don't have permission to view it");
                baseResponseDTO.setTimestamp(new Date());
            }
        } catch (Exception e) {
            baseResponseDTO.setStatus(HttpStatus.INTERNAL_SERVER_ERROR.value());
            baseResponseDTO.setMessage("Error retrieving booking: " + e.getMessage());
            baseResponseDTO.setTimestamp(new Date());
        }

        return new ResponseEntity<>(baseResponseDTO, HttpStatus.OK);
    }

    @Operation(summary = "Create booking", description = "Create a new accommodation booking")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "201", description = "Booking created successfully"),
        @ApiResponse(responseCode = "400", description = "Invalid request data"),
        @ApiResponse(responseCode = "401", description = "Unauthorized"),
        @ApiResponse(responseCode = "403", description = "Forbidden - requires Customer role")
    })
    @PostMapping(CREATE_BOOKING)
    public ResponseEntity<BaseResponseDTO<AccommodationBookingResponseDTO>> createBooking(
            @Valid @RequestBody CreateAccomodationBookingRequestDTO request,
            BindingResult bindingResult) {
        
        var baseResponseDTO = new BaseResponseDTO<AccommodationBookingResponseDTO>();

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
            AccommodationBookingResponseDTO booking = bookingRestService.createNewBooking(request);
            
            baseResponseDTO.setStatus(HttpStatus.CREATED.value());
            baseResponseDTO.setMessage("Booking created successfully");
            baseResponseDTO.setTimestamp(new Date());
            baseResponseDTO.setData(booking);
            return new ResponseEntity<>(baseResponseDTO, HttpStatus.CREATED);
        } catch (IllegalArgumentException e) {
            baseResponseDTO.setStatus(HttpStatus.BAD_REQUEST.value());
            baseResponseDTO.setMessage(e.getMessage());
            baseResponseDTO.setTimestamp(new Date());
            return new ResponseEntity<>(baseResponseDTO, HttpStatus.BAD_REQUEST);
        } catch (Exception e) {
            baseResponseDTO.setStatus(HttpStatus.INTERNAL_SERVER_ERROR.value());
            baseResponseDTO.setMessage("Error creating booking: " + e.getMessage());
            baseResponseDTO.setTimestamp(new Date());
            return new ResponseEntity<>(baseResponseDTO, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @GetMapping(CREATE_BOOKING_WITH_ROOM)
    public ResponseEntity<BaseResponseDTO<Object>> getBookingCreateFormWithRoom(
            @PathVariable UUID roomId) {
        
        var baseResponseDTO = new BaseResponseDTO<Object>();
        
        try {
            Room room = roomRepository.findById(roomId).orElse(null);
            if (room == null) {
                baseResponseDTO.setStatus(HttpStatus.NOT_FOUND.value());
                baseResponseDTO.setMessage("Room not found");
                baseResponseDTO.setTimestamp(new Date());
                return new ResponseEntity<>(baseResponseDTO, HttpStatus.NOT_FOUND);
            }
            
            // Return prefilled data
            baseResponseDTO.setStatus(HttpStatus.OK.value());
            baseResponseDTO.setMessage("Booking form data retrieved");
            baseResponseDTO.setTimestamp(new Date());
            baseResponseDTO.setData(room);
            return new ResponseEntity<>(baseResponseDTO, HttpStatus.OK);
        } catch (Exception e) {
            baseResponseDTO.setStatus(HttpStatus.INTERNAL_SERVER_ERROR.value());
            baseResponseDTO.setMessage("Error: " + e.getMessage());
            baseResponseDTO.setTimestamp(new Date());
            return new ResponseEntity<>(baseResponseDTO, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @PutMapping(UPDATE_BOOKING)
    public ResponseEntity<BaseResponseDTO<AccommodationBookingResponseDTO>> updateBooking(
            @Valid @RequestBody UpdateAccomodationBookingRequestDTO request,
            BindingResult bindingResult) {
        
        var baseResponseDTO = new BaseResponseDTO<AccommodationBookingResponseDTO>();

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
            AccommodationBookingResponseDTO booking = bookingRestService.updateBooking(request);
            
            baseResponseDTO.setStatus(HttpStatus.OK.value());
            baseResponseDTO.setMessage("Booking updated successfully");
            baseResponseDTO.setTimestamp(new Date());
            baseResponseDTO.setData(booking);
            return new ResponseEntity<>(baseResponseDTO, HttpStatus.OK);
        } catch (IllegalArgumentException e) {
            baseResponseDTO.setStatus(HttpStatus.BAD_REQUEST.value());
            baseResponseDTO.setMessage(e.getMessage());
            baseResponseDTO.setTimestamp(new Date());
            return new ResponseEntity<>(baseResponseDTO, HttpStatus.BAD_REQUEST);
        } catch (Exception e) {
            baseResponseDTO.setStatus(HttpStatus.INTERNAL_SERVER_ERROR.value());
            baseResponseDTO.setMessage("Error updating booking: " + e.getMessage());
            baseResponseDTO.setTimestamp(new Date());
            return new ResponseEntity<>(baseResponseDTO, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    // @PostMapping(PAY_BOOKING)
    // public ResponseEntity<BaseResponseDTO<AccommodationBookingResponseDTO>> payBooking(
    //         @Valid @RequestBody UpdateBookingStatusRequestDTO request,
    //         BindingResult bindingResult) {
        
    //     var baseResponseDTO = new BaseResponseDTO<AccommodationBookingResponseDTO>();

    //     if (bindingResult.hasErrors()) {
    //         StringBuilder errorMessages = new StringBuilder();
    //         bindingResult.getAllErrors().forEach(error -> 
    //             errorMessages.append(error.getDefaultMessage()).append("; ")
    //         );
            
    //         baseResponseDTO.setStatus(HttpStatus.BAD_REQUEST.value());
    //         baseResponseDTO.setMessage(errorMessages.toString());
    //         baseResponseDTO.setTimestamp(new Date());
    //         return new ResponseEntity<>(baseResponseDTO, HttpStatus.BAD_REQUEST);
    //     }

    //     try {
    //         AccommodationBookingResponseDTO booking = bookingRestService.payBooking(request);
            
    //         baseResponseDTO.setStatus(HttpStatus.OK.value());
    //         baseResponseDTO.setMessage("Payment confirmed successfully");
    //         baseResponseDTO.setTimestamp(new Date());
    //         baseResponseDTO.setData(booking);
    //         return new ResponseEntity<>(baseResponseDTO, HttpStatus.OK);
    //     } catch (IllegalArgumentException e) {
    //         baseResponseDTO.setStatus(HttpStatus.BAD_REQUEST.value());
    //         baseResponseDTO.setMessage(e.getMessage());
    //         baseResponseDTO.setTimestamp(new Date());
    //         return new ResponseEntity<>(baseResponseDTO, HttpStatus.BAD_REQUEST);
    //     } catch (Exception e) {
    //         baseResponseDTO.setStatus(HttpStatus.INTERNAL_SERVER_ERROR.value());
    //         baseResponseDTO.setMessage("Error processing payment: " + e.getMessage());
    //         baseResponseDTO.setTimestamp(new Date());
    //         return new ResponseEntity<>(baseResponseDTO, HttpStatus.INTERNAL_SERVER_ERROR);
    //     }
    // }

    @PutMapping(PAY_BOOKING)
    public ResponseEntity<BaseResponseDTO<AccommodationBookingResponseDTO>> updatePaymentStatus(
            @Valid @RequestBody UpdateBookingStatusRequestDTO request,
            BindingResult bindingResult) {
        
        var baseResponseDTO = new BaseResponseDTO<AccommodationBookingResponseDTO>();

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
            AccommodationBookingResponseDTO booking = bookingRestService.updatePaymentStatus(request);
            
            baseResponseDTO.setStatus(HttpStatus.OK.value());
            baseResponseDTO.setMessage("Payment status updated successfully");
            baseResponseDTO.setTimestamp(new Date());
            baseResponseDTO.setData(booking);
            return new ResponseEntity<>(baseResponseDTO, HttpStatus.OK);
        } catch (IllegalArgumentException e) {
            baseResponseDTO.setStatus(HttpStatus.BAD_REQUEST.value());
            baseResponseDTO.setMessage(e.getMessage());
            baseResponseDTO.setTimestamp(new Date());
            return new ResponseEntity<>(baseResponseDTO, HttpStatus.BAD_REQUEST);
        } catch (Exception e) {
            baseResponseDTO.setStatus(HttpStatus.INTERNAL_SERVER_ERROR.value());
            baseResponseDTO.setMessage("Error updating payment status: " + e.getMessage());
            baseResponseDTO.setTimestamp(new Date());
            return new ResponseEntity<>(baseResponseDTO, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @PostMapping(CANCEL_BOOKING)
    public ResponseEntity<BaseResponseDTO<AccommodationBookingResponseDTO>> cancelBooking(
            @Valid @RequestBody UpdateBookingStatusRequestDTO request,
            BindingResult bindingResult) {
        
        var baseResponseDTO = new BaseResponseDTO<AccommodationBookingResponseDTO>();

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
            AccommodationBookingResponseDTO booking = bookingRestService.cancelBooking(request);
            
            baseResponseDTO.setStatus(HttpStatus.OK.value());
            baseResponseDTO.setMessage("Booking cancelled successfully");
            baseResponseDTO.setTimestamp(new Date());
            baseResponseDTO.setData(booking);
            return new ResponseEntity<>(baseResponseDTO, HttpStatus.OK);
        } catch (IllegalArgumentException e) {
            baseResponseDTO.setStatus(HttpStatus.BAD_REQUEST.value());
            baseResponseDTO.setMessage(e.getMessage());
            baseResponseDTO.setTimestamp(new Date());
            return new ResponseEntity<>(baseResponseDTO, HttpStatus.BAD_REQUEST);
        } catch (Exception e) {
            baseResponseDTO.setStatus(HttpStatus.INTERNAL_SERVER_ERROR.value());
            baseResponseDTO.setMessage("Error cancelling booking: " + e.getMessage());
            baseResponseDTO.setTimestamp(new Date());
            return new ResponseEntity<>(baseResponseDTO, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @PostMapping(REFUND_BOOKING)
    public ResponseEntity<BaseResponseDTO<AccommodationBookingResponseDTO>> refundBooking(
            @Valid @RequestBody UpdateBookingStatusRequestDTO request,
            BindingResult bindingResult) {
        
        var baseResponseDTO = new BaseResponseDTO<AccommodationBookingResponseDTO>();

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
            AccommodationBookingResponseDTO booking = bookingRestService.refundBooking(request);
            
            baseResponseDTO.setStatus(HttpStatus.OK.value());
            baseResponseDTO.setMessage("Refund processed successfully");
            baseResponseDTO.setTimestamp(new Date());
            baseResponseDTO.setData(booking);
            return new ResponseEntity<>(baseResponseDTO, HttpStatus.OK);
        } catch (IllegalArgumentException e) {
            baseResponseDTO.setStatus(HttpStatus.BAD_REQUEST.value());
            baseResponseDTO.setMessage(e.getMessage());
            baseResponseDTO.setTimestamp(new Date());
            return new ResponseEntity<>(baseResponseDTO, HttpStatus.BAD_REQUEST);
        } catch (Exception e) {
            baseResponseDTO.setStatus(HttpStatus.INTERNAL_SERVER_ERROR.value());
            baseResponseDTO.setMessage("Error processing refund: " + e.getMessage());
            baseResponseDTO.setTimestamp(new Date());
            return new ResponseEntity<>(baseResponseDTO, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @GetMapping(CHART_URL)
    public ResponseEntity<BaseResponseDTO<BookingChartResponseDTO>> getRevenueChart(
            @RequestParam(required = false) Integer month,
            @RequestParam(required = false) Integer year) {
        
        var baseResponseDTO = new BaseResponseDTO<BookingChartResponseDTO>();

        try {
            BookingChartResponseDTO chartData = bookingRestService.getRevenueChart(month, year);
            
            baseResponseDTO.setStatus(HttpStatus.OK.value());
            baseResponseDTO.setMessage("Chart data retrieved successfully");
            baseResponseDTO.setTimestamp(new Date());
            baseResponseDTO.setData(chartData);
            return new ResponseEntity<>(baseResponseDTO, HttpStatus.OK);
        } catch (Exception e) {
            baseResponseDTO.setStatus(HttpStatus.INTERNAL_SERVER_ERROR.value());
            baseResponseDTO.setMessage("Error retrieving chart data: " + e.getMessage());
            baseResponseDTO.setTimestamp(new Date());
            return new ResponseEntity<>(baseResponseDTO, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
}
