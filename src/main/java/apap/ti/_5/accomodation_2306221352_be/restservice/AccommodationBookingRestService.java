package apap.ti._5.accomodation_2306221352_be.restservice;

import java.util.List;
import java.util.UUID;

import apap.ti._5.accomodation_2306221352_be.restdto.request.accomodationbooking.CreateAccomodationBookingRequestDTO;
import apap.ti._5.accomodation_2306221352_be.restdto.request.accomodationbooking.UpdateAccomodationBookingRequestDTO;
import apap.ti._5.accomodation_2306221352_be.restdto.request.accomodationbooking.UpdateBookingStatusRequestDTO;
import apap.ti._5.accomodation_2306221352_be.restdto.response.accomodationbooking.AccommodationBookingResponseDTO;
import apap.ti._5.accomodation_2306221352_be.restdto.response.accomodationbooking.BookingChartResponseDTO;

public interface AccommodationBookingRestService {
    long countAllBookings();
    List<AccommodationBookingResponseDTO> getAllBookings();
    List<AccommodationBookingResponseDTO> getAllBookingsWithFilter(Integer status, String searchTerm);
    AccommodationBookingResponseDTO getBookingByID(UUID id);
    AccommodationBookingResponseDTO createNewBooking(CreateAccomodationBookingRequestDTO booking);
    AccommodationBookingResponseDTO updateBooking(UpdateAccomodationBookingRequestDTO booking);
    AccommodationBookingResponseDTO payBooking(UpdateBookingStatusRequestDTO request);
    AccommodationBookingResponseDTO updatePaymentStatus(UpdateBookingStatusRequestDTO request);
    AccommodationBookingResponseDTO cancelBooking(UpdateBookingStatusRequestDTO request);
    AccommodationBookingResponseDTO refundBooking(UpdateBookingStatusRequestDTO request);
    BookingChartResponseDTO getRevenueChart(Integer month, Integer year);
    void updateBookingStatuses();
}
