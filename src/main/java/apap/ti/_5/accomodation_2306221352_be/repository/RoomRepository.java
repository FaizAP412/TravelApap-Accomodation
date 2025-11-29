package apap.ti._5.accomodation_2306221352_be.repository;

import apap.ti._5.accomodation_2306221352_be.model.Room;

import java.time.LocalDateTime;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.UUID;

@Repository
public interface RoomRepository extends JpaRepository<Room, UUID> {
    
    @Query("SELECT COUNT(ab) FROM AccommodationBooking ab " +
           "WHERE ab.room.roomID = :roomID " +
           "AND ab.checkInDate < :endDate " +
           "AND ab.checkOutDate > :startDate ")
    long countOverlappingBookingsForRoom(@Param("roomID") UUID roomID,
                                          @Param("startDate") LocalDateTime startDate,
                                          @Param("endDate") LocalDateTime endDate);
}
