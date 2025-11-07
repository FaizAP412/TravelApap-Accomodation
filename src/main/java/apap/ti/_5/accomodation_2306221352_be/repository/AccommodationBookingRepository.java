package apap.ti._5.accomodation_2306221352_be.repository;

import apap.ti._5.accomodation_2306221352_be.model.AccommodationBooking;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface AccommodationBookingRepository extends JpaRepository<AccommodationBooking, String> {
    
    
       @Query("SELECT COUNT(ab) FROM AccommodationBooking ab " +
              "WHERE ab.room.roomType.property.propertyID = :propertyID " +
              "AND ab.checkOutDate > :fromDate " +
              "AND ab.status != 2")
       long countActiveBookings(@Param("propertyID") String propertyID, @Param("fromDate") LocalDateTime fromDate);
    
       @Query("SELECT ab FROM AccommodationBooking ab " +
           "WHERE ab.room.roomType.property.propertyID = :propertyID " +
           "AND ab.checkOutDate > :fromDate " +
           "AND ab.status != 2")
       List<AccommodationBooking> findActiveBookings(@Param("propertyID") String propertyID, @Param("fromDate") LocalDateTime fromDate);

       @Query("SELECT COUNT(b) FROM AccommodationBooking b WHERE b.room.roomID = :roomID " +
              "AND b.checkInDate < :checkOutDate AND b.checkOutDate > :checkInDate " +
              "AND b.status != 3")
       long countOverlappingBookings(@Param("roomID") String roomID, 
                                @Param("checkInDate") LocalDateTime checkInDate,
                                @Param("checkOutDate") LocalDateTime checkOutDate);
       List<AccommodationBooking> findAllByDeletedAtIsNullOrderByBookingIDDesc();
    
       List<AccommodationBooking> findAllByStatusAndDeletedAtIsNullOrderByBookingIDDesc(Integer status);
    
       // Find bookings by property name or room number
       @Query("SELECT ab FROM AccommodationBooking ab " +
           "JOIN ab.room r " +
           "JOIN r.roomType rt " +
           "JOIN rt.property p " +
           "WHERE ab.deletedAt IS NULL " +
           "AND (LOWER(p.propertyName) LIKE LOWER(CONCAT('%', :searchTerm, '%')) " +
           "OR LOWER(r.roomNumber) LIKE LOWER(CONCAT('%', :searchTerm, '%'))) " +
           "ORDER BY ab.bookingID DESC")
       List<AccommodationBooking> findByPropertyNameOrRoomNumber(@Param("searchTerm") String searchTerm);
    
       @Query("SELECT ab FROM AccommodationBooking ab " +
           "JOIN ab.room r " +
           "JOIN r.roomType rt " +
           "JOIN rt.property p " +
           "WHERE ab.deletedAt IS NULL " +
           "AND ab.status = :status " +
           "AND (LOWER(p.propertyName) LIKE LOWER(CONCAT('%', :searchTerm, '%')) " +
           "OR LOWER(r.roomNumber) LIKE LOWER(CONCAT('%', :searchTerm, '%'))) " +
           "ORDER BY ab.bookingID DESC")
       List<AccommodationBooking> findByStatusAndSearchTerm(@Param("status") Integer status, 
                                                          @Param("searchTerm") String searchTerm);
    
       @Query("SELECT ab FROM AccommodationBooking ab " +
           "WHERE ab.deletedAt IS NULL " +
           "AND ab.status IN (0, 1) " +
           "AND ab.checkInDate <= :currentDate")
       List<AccommodationBooking> findBookingsNeedingStatusUpdate(@Param("currentDate") LocalDateTime currentDate);
    
       // Find bookings that should be auto-cancelled
       @Query("SELECT ab FROM AccommodationBooking ab " +
           "WHERE ab.deletedAt IS NULL " +
           "AND ab.status IN (0, 3) " +
           "AND ab.checkInDate <= :currentDate")
       List<AccommodationBooking> findBookingsToCancel(@Param("currentDate") LocalDateTime currentDate);

       @Query("SELECT ab FROM AccommodationBooking ab " +
           "WHERE ab.room.roomID = :roomID " +
           "AND ab.checkInDate < :checkOutDate " +
           "AND ab.checkOutDate > :checkInDate " +
           "AND ab.status IN (0, 1, 4) " +
           "AND ab.deletedAt IS NULL")
       List<AccommodationBooking> findConflictingBookings(@Param("roomID") String roomID,
                                                        @Param("checkInDate") LocalDateTime checkInDate,
                                                        @Param("checkOutDate") LocalDateTime checkOutDate);
       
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
              "AND ab.deleted_at IS NULL " +
              "GROUP BY p.property_id, p.property_name " +
              "ORDER BY revenue DESC",
              nativeQuery = true)
       List<Object[]> getRevenueByPropertyPerMonth(@Param("month") Integer month, @Param("year") Integer year);  
       
       @Query("SELECT b FROM AccommodationBooking b WHERE b.status = :status AND b.checkInDate < :now AND b.deletedAt IS NULL")
       List<AccommodationBooking> findByStatusAndCheckInDateBefore(@Param("status") Integer status, @Param("now") LocalDateTime now);
}