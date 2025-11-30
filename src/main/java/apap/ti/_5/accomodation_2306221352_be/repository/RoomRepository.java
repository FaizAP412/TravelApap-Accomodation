package apap.ti._5.accomodation_2306221352_be.repository;

import apap.ti._5.accomodation_2306221352_be.model.Room;

import java.time.LocalDateTime;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.UUID;

/**
 * Repository interface for Room entity database operations.
 * <p>
 * Provides CRUD operations and custom queries for room management,
 * including availability checking for maintenance scheduling.
 * </p>
 * 
 * @author APAP Team 5
 * @version 1.0.0
 * @see Room
 */
@Repository
public interface RoomRepository extends JpaRepository<Room, UUID> {
    
    /**
     * Counts overlapping bookings for a room within a date range.
     * Used to check if a room is available for maintenance scheduling.
     * 
     * @param roomID the room UUID
     * @param startDate the start date of the range
     * @param endDate the end date of the range
     * @return count of overlapping bookings
     */
    @Query("SELECT COUNT(ab) FROM AccommodationBooking ab " +
           "WHERE ab.room.roomID = :roomID " +
           "AND ab.checkInDate < :endDate " +
           "AND ab.checkOutDate > :startDate ")
    long countOverlappingBookingsForRoom(@Param("roomID") UUID roomID,
                                          @Param("startDate") LocalDateTime startDate,
                                          @Param("endDate") LocalDateTime endDate);
}
