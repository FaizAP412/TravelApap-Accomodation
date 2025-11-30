package apap.ti._5.accomodation_2306221352_be.restservice;

import java.util.List;
import java.util.UUID;

import apap.ti._5.accomodation_2306221352_be.restdto.request.accomodationbooking.CreateAccomodationBookingRequestDTO;
import apap.ti._5.accomodation_2306221352_be.restdto.request.accomodationbooking.UpdateAccomodationBookingRequestDTO;
import apap.ti._5.accomodation_2306221352_be.restdto.request.accomodationbooking.UpdateBookingStatusRequestDTO;
import apap.ti._5.accomodation_2306221352_be.restdto.response.accomodationbooking.AccommodationBookingResponseDTO;
import apap.ti._5.accomodation_2306221352_be.restdto.response.accomodationbooking.BookingChartResponseDTO;

/**
 * Service interface for managing accommodation booking operations.
 * <p>
 * Provides methods for CRUD operations on bookings, payment processing,
 * cancellation, refund handling, and revenue analytics.
 * </p>
 * 
 * <h2>Booking Status Workflow:</h2>
 * <ol>
 *   <li>0 - Waiting for Payment (initial state)</li>
 *   <li>1 - Payment Confirmed (after payment)</li>
 *   <li>2 - Cancelled (customer cancellation)</li>
 *   <li>3 - Request Refund (refund in progress)</li>
 *   <li>4 - Done (completed stay)</li>
 * </ol>
 * 
 * @author APAP Team 5
 * @version 1.0.0
 * @see AccommodationBookingRestServiceImpl
 */
public interface AccommodationBookingRestService {
    
    /**
     * Counts the total number of bookings in the system.
     * 
     * @return total count of bookings
     */
    long countAllBookings();
    
    /**
     * Retrieves all bookings without any filtering.
     * 
     * @return list of all bookings
     */
    List<AccommodationBookingResponseDTO> getAllBookings();
    
    /**
     * Retrieves bookings with optional filtering.
     * 
     * @param status booking status filter (0-4)
     * @param searchTerm search term for customer name or booking ID
     * @return filtered list of bookings
     */
    List<AccommodationBookingResponseDTO> getAllBookingsWithFilter(Integer status, String searchTerm);
    
    /**
     * Retrieves a booking by its unique identifier.
     * 
     * @param id the booking UUID
     * @return booking details or null if not found
     */
    AccommodationBookingResponseDTO getBookingByID(UUID id);
    
    /**
     * Creates a new accommodation booking.
     * Also creates a bill in the external billing service.
     * 
     * @param booking the booking creation request data
     * @return the created booking details
     */
    AccommodationBookingResponseDTO createNewBooking(CreateAccomodationBookingRequestDTO booking);
    
    /**
     * Updates an existing booking's details.
     * 
     * @param booking the booking update request data
     * @return the updated booking details
     */
    AccommodationBookingResponseDTO updateBooking(UpdateAccomodationBookingRequestDTO booking);
    
    /**
     * Processes payment for a booking.
     * Changes status from Waiting (0) to Confirmed (1).
     * 
     * @param request the payment status update request
     * @return the updated booking details
     */
    AccommodationBookingResponseDTO payBooking(UpdateBookingStatusRequestDTO request);
    
    /**
     * Updates the payment status of a booking.
     * 
     * @param request the status update request
     * @return the updated booking details
     */
    AccommodationBookingResponseDTO updatePaymentStatus(UpdateBookingStatusRequestDTO request);
    
    /**
     * Cancels a booking.
     * Changes status to Cancelled (2).
     * 
     * @param request the cancellation request
     * @return the updated booking details
     */
    AccommodationBookingResponseDTO cancelBooking(UpdateBookingStatusRequestDTO request);
    
    /**
     * Processes a refund for a booking.
     * Changes status to Refund (3).
     * 
     * @param request the refund request
     * @return the updated booking details with refund amount
     */
    AccommodationBookingResponseDTO refundBooking(UpdateBookingStatusRequestDTO request);
    
    /**
     * Retrieves revenue chart data for a specific month and year.
     * 
     * @param month the target month (1-12)
     * @param year the target year
     * @return revenue chart data with daily breakdown
     */
    BookingChartResponseDTO getRevenueChart(Integer month, Integer year);
    
    /**
     * Updates booking statuses automatically.
     * Called by scheduler to mark completed stays as Done (4).
     */
    void updateBookingStatuses();
}
