package apap.ti._5.accomodation_2306221352_be.restcontroller;

import java.util.Date;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import apap.ti._5.accomodation_2306221352_be.restdto.response.BaseResponseDTO;
import apap.ti._5.accomodation_2306221352_be.restdto.response.accomodationbooking.AccommodationBookingResponseDTO;
import apap.ti._5.accomodation_2306221352_be.restservice.AccommodationBookingRestService;

@RestController
@RequestMapping("/api")
public class AccomodationBookingRestController {
    @Autowired
    private AccommodationBookingRestService bookingRestService;

    public static final String BASE_URL = "/bookings";
    public static final String DETAIL_BOOKING = BASE_URL + "/{id}";

    @GetMapping(BASE_URL)
    public ResponseEntity<BaseResponseDTO<List<AccommodationBookingResponseDTO>>> getAllBookings(
            @RequestParam(required = false) Integer status,
            @RequestParam(required = false) String search) {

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

    @GetMapping(DETAIL_BOOKING)
    public ResponseEntity<BaseResponseDTO<AccommodationBookingResponseDTO>> getBookingByID(
            @PathVariable String id) {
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
                baseResponseDTO.setMessage("Booking not found");
                baseResponseDTO.setTimestamp(new Date());
            }
        } catch (Exception e) {
            baseResponseDTO.setStatus(HttpStatus.INTERNAL_SERVER_ERROR.value());
            baseResponseDTO.setMessage("Error retrieving booking: " + e.getMessage());
            baseResponseDTO.setTimestamp(new Date());
        }

        return new ResponseEntity<>(baseResponseDTO, HttpStatus.OK);
    }
}
