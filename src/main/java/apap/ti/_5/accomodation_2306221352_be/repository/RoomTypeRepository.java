package apap.ti._5.accomodation_2306221352_be.repository;

import apap.ti._5.accomodation_2306221352_be.model.RoomType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.UUID;

/**
 * Repository interface for RoomType entity database operations.
 * <p>
 * Provides standard CRUD operations for room type management.
 * Room types define categories of rooms with shared attributes
 * like pricing, capacity, and facilities.
 * </p>
 * 
 * @author APAP Team 5
 * @version 1.0.0
 * @see RoomType
 */
@Repository
public interface RoomTypeRepository extends JpaRepository<RoomType, UUID> {
}
