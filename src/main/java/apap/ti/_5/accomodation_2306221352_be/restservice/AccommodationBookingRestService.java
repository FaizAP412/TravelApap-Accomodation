package apap.ti._5.accomodation_2306221352_be.restservice;

import java.util.List;

import apap.ti._5.accomodation_2306221352_be.restdto.response.accomodationbooking.AccommodationBookingResponseDTO;

public interface AccommodationBookingRestService {
    long countAllBookings();
    List<AccommodationBookingResponseDTO> getAllBookings();
    List<AccommodationBookingResponseDTO> getAllBookingsWithFilter(Integer status, String searchTerm);
    AccommodationBookingResponseDTO getBookingByID(String id);
    void updateBookingStatuses();
}
