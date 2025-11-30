package apap.ti._5.accomodation_2306221352_be.repository;

import apap.ti._5.accomodation_2306221352_be.model.Property;

import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

/**
 * Repository interface for Property entity database operations.
 * <p>
 * Provides CRUD operations and custom queries for property management.
 * Uses soft delete pattern - properties are marked as deleted rather than removed.
 * </p>
 * 
 * @author APAP Team 5
 * @version 1.0.0
 * @see Property
 */
@Repository
public interface PropertyRepository extends JpaRepository<Property, UUID> {

    /**
     * Finds properties with optional filtering by name, type, and status.
     * 
     * @param name partial match on property name (case-insensitive), null to skip filter
     * @param type property type (1=Hotel, 2=Resort, 3=Apartment), null to skip filter
     * @param status active status (0=Inactive, 1=Active), null to skip filter
     * @param sort sorting specification
     * @return list of matching properties
     */
    @Query("SELECT p FROM Property p WHERE " +
           "(:name IS NULL OR LOWER(p.propertyName) LIKE :name) AND " +
           "(:type IS NULL OR p.type = :type) AND " +
           "(:status IS NULL OR p.activeStatus = :status)")
    List<Property> findByNameTypeAndStatus(
            @Param("name") String name,
            @Param("type") Integer type,
            @Param("status") Integer status,
            Sort sort);

    /**
     * Finds all properties owned by a specific user.
     * Used for Accommodation Owner role access control.
     * 
     * @param ownerID the owner's UUID
     * @return list of properties owned by the specified user
     */
    List<Property> findByOwnerID(UUID ownerID);
}