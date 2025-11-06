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
}