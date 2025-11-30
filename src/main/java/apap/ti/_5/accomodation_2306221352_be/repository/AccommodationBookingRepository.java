package apap.ti._5.accomodation_2306221352_be.repository;

import apap.ti._5.accomodation_2306221352_be.model.AccommodationBooking;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

/**
 * Repository interface for AccommodationBooking entity database operations.
 * <p>
 * Provides CRUD operations and custom queries for booking management,
 * including availability checks, revenue analytics, and status updates.
 * </p>
 * 
 * <h2>Booking Status Codes:</h2>
 * <ul>
 *   <li>0 - Waiting for Payment</li>
 *   <li>1 - Payment Confirmed</li>
 *   <li>2 - Cancelled</li>
 *   <li>3 - Request Refund</li>
 *   <li>4 - Done (Completed)</li>
 * </ul>
 * 
 * @author APAP Team 5
 * @version 1.0.0
 * @see AccommodationBooking
 */
@Repository
public interface AccommodationBookingRepository extends JpaRepository<AccommodationBooking, UUID> {
    
    /**
     * Counts active bookings for a property after a given date.
     * Excludes cancelled bookings (status = 2).
     * 
     * @param propertyID the property UUID
     * @param fromDate the date to check from
     * @return count of active bookings
     */
    @Query("SELECT COUNT(ab) FROM AccommodationBooking ab " +
           "WHERE ab.room.roomType.property.propertyID = :propertyID " +
           "AND ab.checkOutDate > :fromDate " +
           "AND ab.status != 2")
    long countActiveBookings(@Param("propertyID") UUID propertyID, @Param("fromDate") LocalDateTime fromDate);

    /**
     * Finds active bookings for a property after a given date.
     * Excludes cancelled bookings (status = 2).
     * 
     * @param propertyID the property UUID
     * @param fromDate the date to check from
     * @return list of active bookings
     */
    @Query("SELECT ab FROM AccommodationBooking ab " +
        "WHERE ab.room.roomType.property.propertyID = :propertyID " +
        "AND ab.checkOutDate > :fromDate " +
        "AND ab.status != 2")
    List<AccommodationBooking> findActiveBookings(@Param("propertyID") UUID propertyID, @Param("fromDate") LocalDateTime fromDate);

    /**
     * Counts overlapping bookings for a room within a date range.
     * Excludes refund requests (status = 3).
     * Used for availability checking.
     * 
     * @param roomID the room UUID
     * @param checkInDate the check-in date
     * @param checkOutDate the check-out date
     * @return count of overlapping bookings
     */
    @Query("SELECT COUNT(b) FROM AccommodationBooking b WHERE b.room.roomID = :roomID " +
           "AND b.checkInDate < :checkOutDate AND b.checkOutDate > :checkInDate " +
           "AND b.status != 3")
    long countOverlappingBookings(@Param("roomID") UUID roomID, 
                             @Param("checkInDate") LocalDateTime checkInDate,
                             @Param("checkOutDate") LocalDateTime checkOutDate);
    
    /**
     * Finds all bookings ordered by booking ID descending.
     * 
     * @return list of all bookings
     */
    @Query("SELECT ab FROM AccommodationBooking ab ORDER BY ab.bookingID DESC")
    List<AccommodationBooking> findAllByOrderByBookingIDDesc();

    /**
     * Finds bookings by status ordered by booking ID descending.
     * 
     * @param status the booking status
     * @return list of bookings with the specified status
     */
    @Query("SELECT ab FROM AccommodationBooking ab WHERE ab.status = :status ORDER BY ab.bookingID DESC")
    List<AccommodationBooking> findAllByStatusOrderByBookingIDDesc(@Param("status") Integer status);

    /**
     * Finds bookings by property name or room number.
     * Case-insensitive partial match.
     * 
     * @param searchTerm the search term
     * @return list of matching bookings
     */
    @Query("SELECT ab FROM AccommodationBooking ab " +
        "JOIN ab.room r " +
        "JOIN r.roomType rt " +
        "JOIN rt.property p " +
        "WHERE LOWER(p.propertyName) LIKE LOWER(CONCAT('%', :searchTerm, '%')) " +
        "OR LOWER(r.roomNumber) LIKE LOWER(CONCAT('%', :searchTerm, '%')) " +
        "ORDER BY ab.bookingID DESC")
    List<AccommodationBooking> findByPropertyNameOrRoomNumber(@Param("searchTerm") String searchTerm);

    /**
     * Finds bookings by status and property name or room number.
     * 
     * @param status the booking status
     * @param searchTerm the search term
     * @return list of matching bookings
     */
    @Query("SELECT ab FROM AccommodationBooking ab " +
        "JOIN ab.room r " +
        "JOIN r.roomType rt " +
        "JOIN rt.property p " +
        "WHERE ab.status = :status " +
        "AND (LOWER(p.propertyName) LIKE LOWER(CONCAT('%', :searchTerm, '%')) " +
        "OR LOWER(r.roomNumber) LIKE LOWER(CONCAT('%', :searchTerm, '%'))) " +
        "ORDER BY ab.bookingID DESC")
    List<AccommodationBooking> findByStatusAndSearchTerm(@Param("status") Integer status, 
                                                       @Param("searchTerm") String searchTerm);

    /**
     * Finds bookings that need status updates (waiting/confirmed with past check-in).
     * Used by scheduler to update booking statuses.
     * 
     * @param currentDate the current date/time
     * @return list of bookings needing status update
     */
    @Query("SELECT ab FROM AccommodationBooking ab " +
        "WHERE ab.status IN (0, 1) " +
        "AND ab.checkInDate <= :currentDate")
    List<AccommodationBooking> findBookingsNeedingStatusUpdate(@Param("currentDate") LocalDateTime currentDate);

    /**
     * Finds bookings to cancel (waiting/refund with past check-in).
     * 
     * @param currentDate the current date/time
     * @return list of bookings to cancel
     */
    @Query("SELECT ab FROM AccommodationBooking ab " +
        "WHERE ab.status IN (0, 3) " +
        "AND ab.checkInDate <= :currentDate")
    List<AccommodationBooking> findBookingsToCancel(@Param("currentDate") LocalDateTime currentDate);

    /**
     * Finds conflicting bookings for a room within a date range.
     * Checks against waiting, confirmed, and done statuses.
     * 
     * @param roomID the room UUID
     * @param checkInDate the check-in date
     * @param checkOutDate the check-out date
     * @return list of conflicting bookings
     */
    @Query("SELECT ab FROM AccommodationBooking ab " +
        "WHERE ab.room.roomID = :roomID " +
        "AND ab.checkInDate < :checkOutDate " +
        "AND ab.checkOutDate > :checkInDate " +
        "AND ab.status IN (0, 1, 4)")
    List<AccommodationBooking> findConflictingBookings(@Param("roomID") UUID roomID,
                                                     @Param("checkInDate") LocalDateTime checkInDate,
                                                     @Param("checkOutDate") LocalDateTime checkOutDate);
    
    /**
     * Gets revenue by property for a specific month and year.
     * Only includes completed bookings (status = 4).
     * 
     * @param month the target month (1-12)
     * @param year the target year
     * @return list of [propertyId, propertyName, revenue] arrays
     */
    @Query(value = "SELECT " +
        "p.property_id, " +
        "p.property_name, " +
        "SUM(ab.total_price) as revenue " +
        "FROM accommodation_booking ab " +
        "JOIN room r ON ab.room_id = r.room_id " +
        "JOIN room_type rt ON r.room_type_id = rt.room_type_id " +
        "JOIN property p ON rt.property_id = p.property_id " +
        "WHERE EXTRACT(MONTH FROM ab.check_in_date) = :month " +
        "AND EXTRACT(YEAR FROM ab.check_in_date) = :year " +
        "AND ab.status = 4 " +
        "GROUP BY p.property_id, p.property_name " +
        "ORDER BY revenue DESC",
        nativeQuery = true)
    List<Object[]> getRevenueByPropertyPerMonth(@Param("month") Integer month, @Param("year") Integer year);
    
    /**
     * Finds bookings by status with check-in date before the given time.
     * 
     * @param status the booking status
     * @param now the current date/time
     * @return list of matching bookings
     */
    @Query("SELECT b FROM AccommodationBooking b WHERE b.status = :status AND b.checkInDate < :now")
    List<AccommodationBooking> findByStatusAndCheckInDateBefore(@Param("status") Integer status, @Param("now") LocalDateTime now);

    /**
     * Finds all bookings by property name or room number (no status filter).
     * 
     * @param searchTerm the search term
     * @return list of matching bookings
     */
    @Query("SELECT ab FROM AccommodationBooking ab " +
        "JOIN ab.room r " +
        "JOIN r.roomType rt " +
        "JOIN rt.property p " +
        "WHERE LOWER(p.propertyName) LIKE LOWER(CONCAT('%', :searchTerm, '%')) " +
        "OR LOWER(r.roomNumber) LIKE LOWER(CONCAT('%', :searchTerm, '%')) " +
        "ORDER BY ab.bookingID DESC")
    List<AccommodationBooking> findByPropertyNameOrRoomNumberAllBookings(@Param("searchTerm") String searchTerm);

    /**
     * Finds all bookings by status and search term (no ownership filter).
     * 
     * @param status the booking status
     * @param searchTerm the search term
     * @return list of matching bookings
     */
    @Query("SELECT ab FROM AccommodationBooking ab " +
        "JOIN ab.room r " +
        "JOIN r.roomType rt " +
        "JOIN rt.property p " +
        "WHERE ab.status = :status " +
        "AND (LOWER(p.propertyName) LIKE LOWER(CONCAT('%', :searchTerm, '%')) " +
        "OR LOWER(r.roomNumber) LIKE LOWER(CONCAT('%', :searchTerm, '%'))) " +
        "ORDER BY ab.bookingID DESC")
    List<AccommodationBooking> findByStatusAndSearchTermAllBookings(@Param("status") Integer status, 
                                                                @Param("searchTerm") String searchTerm);
}