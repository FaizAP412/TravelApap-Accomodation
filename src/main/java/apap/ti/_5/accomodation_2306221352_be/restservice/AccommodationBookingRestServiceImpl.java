package apap.ti._5.accomodation_2306221352_be.restservice;

import apap.ti._5.accomodation_2306221352_be.model.AccommodationBooking;
import apap.ti._5.accomodation_2306221352_be.repository.AccommodationBookingRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class AccommodationBookingRestServiceImpl {

    private final AccommodationBookingRepository bookingRepository;

    public long countAllBookings() {
        return bookingRepository.count();
    }

    public List<AccommodationBooking> getAllBookings() {
        return bookingRepository.findAll();
    }

    public AccommodationBooking getBookingByID(String id) {
        return bookingRepository.findById(id).orElse(null);
    }
}